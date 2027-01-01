/**
 * Bimwarp Unity Sample: Multi-Touch Pinch-Zoom, 1:1 Coupled Pan, & Pivot-Anchored Orbit Camera.
 *
 * Parity with `@bimwarp/engine` camera navigation invariants:
 * - Coordinate system: Unity left-handed meters (Y-up).
 * - Orbit pivot anchoring: raycasts hit 3D surface under cursor / touch; when dragging over empty
 *   sky, intersects the camera-parallel plane passing through the previous `_orbitPivot` so the
 *   pivot never snaps unexpectedly to world origin.
 * - Coupled 2-finger gesture (iOS / Android): runs 1:1 screen-space pan and simultaneous
 *   midpoint-anchored pinch-zoom in a single step WITHOUT shifting `_zoomPivotWorld` by pan delta,
 *   recomputes live perpendicular depth `(zoomPivot - camPos) · camForward` every frame, cleanly
 *   re-seeds on `3 -> 2` finger palm-graze handoffs, re-syncs `_zoomPivotWorld` on close-surface
 *   push-through, and guards 1-finger orbit for 180 ms after pinch release so lifting fingers never
 *   spins the camera.
 * - Supports world-upright `constrainedOrbit` (`±88.5°`) as well as unconstrained orbit.
 */
using UnityEngine;

namespace Bimwarp.Unity.Samples
{
    [RequireComponent(typeof(Camera))]
    public sealed class BimwarpOrbitCamera : MonoBehaviour
    {
        /// <summary>Maximum elevation angle (degrees) enforced when constrainedOrbit is enabled.</summary>
        private const float CONSTRAINED_MAX_PITCH_DEG = 88.5f;

        /// <summary>Maximum elevation angle (degrees) in standard Euler orbit to avoid gimbal flip.</summary>
        private const float FREE_MAX_PITCH_DEG = 89.9f;

        /// <summary>Minimum camera-to-pivot orbit distance (meters) for macro part inspection.</summary>
        private const float MIN_ORBIT_DIST_METERS = 0.005f;

        /// <summary>Maximum camera-to-pivot orbit distance (meters) for kilometer-scale corridors.</summary>
        private const float MAX_ORBIT_DIST_METERS = 50000f;

        /// <summary>Minimum perpendicular depth (meters) used for 1:1 screen-space pan scaling.</summary>
        private const float PAN_MIN_DEPTH_METERS = 0.05f;

        /// <summary>Bounding sphere radius multiplier used by FitBounds to fill ~75% of viewport.</summary>
        private const float FIT_BOUNDS_DIST_MULTIPLIER = 2.4f;

        /// <summary>Minimum bounding sphere radius (meters) when framing degenerate empty bounds.</summary>
        private const float MIN_FIT_RADIUS_METERS = 0.5f;

        /// <summary>Minimum 2-finger pinch separation (px) before computing a zoom ratio.</summary>
        private const float TOUCH_MIN_PINCH_DIST_PX = 6f;

        /// <summary>Lower per-frame pinch scale clamp to absorb OS touch jitter spikes.</summary>
        private const float TOUCH_PINCH_MIN_FACTOR = 0.72f;

        /// <summary>Upper per-frame pinch scale clamp to absorb OS touch jitter spikes.</summary>
        private const float TOUCH_PINCH_MAX_FACTOR = 1.42f;

        /// <summary>Minimum fractional pinch delta treated as intentional zoom vs pure 2-finger pan.</summary>
        private const float TOUCH_PINCH_FACTOR_EPSILON = 0.001f;

        /// <summary>Guard window (seconds) after 2 -> 1 finger lift so releasing pinch never spins camera.</summary>
        private const float TOUCH_PINCH_RELEASE_GUARD_SEC = 0.18f;

        /// <summary>Forward distance threshold (meters) triggering close-surface push-through re-sync.</summary>
        private const float PUSH_THROUGH_MIN_DIST_METERS = 0.12f;

        /// <summary>Degrees of orbit rotation per normalized screen height pixel drag.</summary>
        private const float ORBIT_DEG_PER_SCREEN_HEIGHT = 240f;

        /// <summary>
        /// Concentric 1–2 px touch-forgiveness offsets matching `@bimwarp/engine` `GpuDepthPicker`
        /// so finger taps near thin structural members hit real geometry instead of sky.
        /// </summary>
        private static readonly Vector2[] TOUCH_CONCENTRIC_PICK_OFFSETS_PX =
        {
            new Vector2(0f, 0f),
            new Vector2(0f, 1f), new Vector2(0f, -1f), new Vector2(-1f, 0f), new Vector2(1f, 0f),
            new Vector2(-1f, 1f), new Vector2(1f, 1f), new Vector2(-1f, -1f), new Vector2(1f, -1f),
            new Vector2(0f, 2f), new Vector2(0f, -2f), new Vector2(-2f, 0f), new Vector2(2f, 0f),
        };

        public float orbitSpeed = 1.0f;
        public float zoomSpeed = 0.18f;
        public bool constrainedOrbit = true;
        public LayerMask pickLayerMask = Physics.DefaultRaycastLayers;

        private Camera _cam;
        private Vector3 _target = Vector3.zero;
        private Vector3 _orbitPivot = Vector3.zero;
        private Vector3 _zoomPivotWorld = Vector3.zero;
        private bool _hasZoomPivot;
        private float _distance = 12f;
        private float _yawDeg = 35f;
        private float _pitchDeg = 25f;

        // Mouse drag tracking
        private bool _mouseOrbiting;
        private bool _mousePanning;
        private Vector2 _lastMousePosPx;
        private float _panDepthMeters = 12f;

        // Multi-touch tracking (iPhone / iPad / Android)
        private int _prevTouchCount;
        private Vector2 _lastSingleTouchPx;
        private Vector2 _lastPinchMidPx;
        private float _lastPinchDistPx;
        private float _pinchReleaseGuardUntilSec;

        private void Awake()
        {
            _cam = GetComponent<Camera>();
        }

        public void FitBounds(Bounds b)
        {
            _target = b.center;
            _orbitPivot = b.center;
            _zoomPivotWorld = b.center;
            _hasZoomPivot = true;
            float radius = Mathf.Max(b.extents.magnitude, MIN_FIT_RADIUS_METERS);
            _distance = Mathf.Clamp(radius * FIT_BOUNDS_DIST_MULTIPLIER, MIN_ORBIT_DIST_METERS, MAX_ORBIT_DIST_METERS);
            _panDepthMeters = _distance;
            ApplyPose();
        }

        private void LateUpdate()
        {
            if (_cam == null) _cam = GetComponent<Camera>();

            if (Input.touchCount > 0)
            {
                HandleTouchInput();
            }
            else
            {
                if (_prevTouchCount >= 2)
                {
                    _pinchReleaseGuardUntilSec = Time.unscaledTime + TOUCH_PINCH_RELEASE_GUARD_SEC;
                }
                _prevTouchCount = 0;
                HandleMouseInput();
            }
        }

        private void HandleMouseInput()
        {
            Vector2 mousePos = Input.mousePosition;

            if (Input.GetMouseButtonDown(0))
            {
                _mouseOrbiting = true;
                _lastMousePosPx = mousePos;
                _orbitPivot = ResolveAnchorWorldPoint(mousePos);
            }
            else if (Input.GetMouseButtonUp(0))
            {
                _mouseOrbiting = false;
            }

            bool panDown = Input.GetMouseButtonDown(1) || Input.GetMouseButtonDown(2);
            bool panHeld = Input.GetMouseButton(1) || Input.GetMouseButton(2);
            if (panDown)
            {
                _mousePanning = true;
                _lastMousePosPx = mousePos;
                Vector3 panAnchor = ResolveAnchorWorldPoint(mousePos);
                _panDepthMeters = ComputePerpendicularDepth(panAnchor);
            }
            else if (!panHeld)
            {
                _mousePanning = false;
            }

            if (_mouseOrbiting && Input.GetMouseButton(0))
            {
                Vector2 delta = mousePos - _lastMousePosPx;
                _lastMousePosPx = mousePos;
                ApplyOrbitDeltaPx(delta);
            }
            else if (_mousePanning && panHeld)
            {
                Vector2 delta = mousePos - _lastMousePosPx;
                _lastMousePosPx = mousePos;
                ApplyScreenSpacePanPx(delta, _panDepthMeters);
            }

            float scroll = Input.mouseScrollDelta.y;
            if (Mathf.Abs(scroll) > 1e-4f)
            {
                _zoomPivotWorld = ResolveAnchorWorldPoint(mousePos);
                _hasZoomPivot = true;
                float factor = Mathf.Exp(-scroll * zoomSpeed);
                if (ApplyZoomAroundPivot(_zoomPivotWorld, factor))
                {
                    _zoomPivotWorld = _orbitPivot;
                }
            }
        }

        private void HandleTouchInput()
        {
            int count = Input.touchCount;

            if (count == 1)
            {
                Touch t = Input.GetTouch(0);
                if (_prevTouchCount >= 2)
                {
                    _pinchReleaseGuardUntilSec = Time.unscaledTime + TOUCH_PINCH_RELEASE_GUARD_SEC;
                    _lastSingleTouchPx = t.position;
                    _prevTouchCount = 1;
                    return;
                }

                if (Time.unscaledTime < _pinchReleaseGuardUntilSec)
                {
                    _lastSingleTouchPx = t.position;
                    _prevTouchCount = 1;
                    return;
                }

                if (_prevTouchCount != 1 || t.phase == TouchPhase.Began)
                {
                    _orbitPivot = ResolveAnchorWorldPoint(t.position, allowTouchNeighborhood: true);
                    _lastSingleTouchPx = t.position;
                }
                else if (t.phase == TouchPhase.Moved)
                {
                    Vector2 delta = t.position - _lastSingleTouchPx;
                    _lastSingleTouchPx = t.position;
                    ApplyOrbitDeltaPx(delta);
                }

                _prevTouchCount = 1;
                return;
            }

            if (count == 2)
            {
                Touch t0 = Input.GetTouch(0);
                Touch t1 = Input.GetTouch(1);
                Vector2 mid = 0.5f * (t0.position + t1.position);
                float dist = Vector2.Distance(t0.position, t1.position);

                // Cleanly seed (or re-seed on 1 -> 2 or 3 -> 2 palm-graze handoff) using ONE shared
                // 3D anchor for both pan tracking depth and midpoint pinch-zoom.
                if (_prevTouchCount != 2 || t0.phase == TouchPhase.Began || t1.phase == TouchPhase.Began)
                {
                    _zoomPivotWorld = ResolveAnchorWorldPoint(mid, allowTouchNeighborhood: true);
                    _hasZoomPivot = true;
                    _panDepthMeters = ComputePerpendicularDepth(_zoomPivotWorld);
                    _lastPinchMidPx = mid;
                    _lastPinchDistPx = dist;
                    _prevTouchCount = 2;
                    return;
                }

                Vector2 deltaMid = mid - _lastPinchMidPx;
                float prevDist = _lastPinchDistPx;
                _lastPinchMidPx = mid;
                _lastPinchDistPx = dist;

                // 1. Exact 1:1 screen-space pan at live perpendicular depth.
                //    Do NOT shift `_zoomPivotWorld`: translating the camera by panDelta already
                //    keeps the fixed 3D world point 1:1 under the moving two-finger midpoint.
                if (deltaMid.sqrMagnitude > 1e-4f)
                {
                    ApplyScreenSpacePanPx(deltaMid, _panDepthMeters);
                }

                // 2. Simultaneous midpoint-anchored pinch-zoom with immediate depth re-sync.
                if (prevDist > TOUCH_MIN_PINCH_DIST_PX && dist > TOUCH_MIN_PINCH_DIST_PX)
                {
                    float rawFactor = prevDist / dist;
                    if (Mathf.Abs(rawFactor - 1f) > TOUCH_PINCH_FACTOR_EPSILON)
                    {
                        float clampedFactor = Mathf.Clamp(rawFactor, TOUCH_PINCH_MIN_FACTOR, TOUCH_PINCH_MAX_FACTOR);
                        bool pushedThrough = ApplyZoomAroundPivot(_zoomPivotWorld, clampedFactor);
                        if (pushedThrough)
                        {
                            _zoomPivotWorld = _orbitPivot;
                        }
                        _panDepthMeters = (_hasZoomPivot || pushedThrough)
                            ? ComputePerpendicularDepth(_zoomPivotWorld)
                            : Mathf.Max(PAN_MIN_DEPTH_METERS, _panDepthMeters * clampedFactor);
                    }
                }

                _prevTouchCount = 2;
                return;
            }

            // 3+ fingers (e.g. accidental palm graze): pause gesture without corrupting pinch anchors
            // so the subsequent `3 -> 2` transition re-seeds smoothly.
            _prevTouchCount = count;
        }

        private Vector3 ResolveAnchorWorldPoint(Vector2 screenPosPx, bool allowTouchNeighborhood = false)
        {
            int sampleCount = allowTouchNeighborhood ? TOUCH_CONCENTRIC_PICK_OFFSETS_PX.Length : 1;
            for (int i = 0; i < sampleCount; i++)
            {
                Ray sampleRay = _cam.ScreenPointToRay(screenPosPx + TOUCH_CONCENTRIC_PICK_OFFSETS_PX[i]);
                if (Physics.Raycast(sampleRay, out RaycastHit hit, MAX_ORBIT_DIST_METERS, pickLayerMask))
                {
                    return hit.point;
                }
            }

            // Empty-sky fallback: intersect exact center ray with camera-parallel plane through
            // previous `_orbitPivot` (strictly WYSIWYG — never hits unloaded AABBs).
            Ray centerRay = _cam.ScreenPointToRay(screenPosPx);
            Plane pivotPlane = new Plane(transform.forward, _orbitPivot);
            if (pivotPlane.Raycast(centerRay, out float enter) && enter > PAN_MIN_DEPTH_METERS)
            {
                return centerRay.GetPoint(enter);
            }
            return _orbitPivot;
        }

        private float ComputePerpendicularDepth(Vector3 worldPoint)
        {
            float depth = Vector3.Dot(worldPoint - transform.position, transform.forward);
            return Mathf.Max(PAN_MIN_DEPTH_METERS, depth);
        }

        private void ApplyOrbitDeltaPx(Vector2 deltaPx)
        {
            float denom = Mathf.Max(1f, Screen.height);
            float maxPitch = constrainedOrbit ? CONSTRAINED_MAX_PITCH_DEG : FREE_MAX_PITCH_DEG;
            float dYaw = (deltaPx.x / denom) * ORBIT_DEG_PER_SCREEN_HEIGHT * orbitSpeed;
            float dPitch = -(deltaPx.y / denom) * ORBIT_DEG_PER_SCREEN_HEIGHT * orbitSpeed;

            float nextYaw = _yawDeg + dYaw;
            float nextPitch = Mathf.Clamp(_pitchDeg + dPitch, -maxPitch, maxPitch);

            Quaternion prevRot = Quaternion.Euler(_pitchDeg, _yawDeg, 0f);
            Quaternion nextRot = Quaternion.Euler(nextPitch, nextYaw, 0f);
            Quaternion deltaRot = nextRot * Quaternion.Inverse(prevRot);

            // Rotate both camera position and look target around the anchored 3D `_orbitPivot`.
            Vector3 nextCamPos = _orbitPivot + deltaRot * (transform.position - _orbitPivot);
            _target = _orbitPivot + deltaRot * (_target - _orbitPivot);
            _yawDeg = nextYaw;
            _pitchDeg = nextPitch;
            _distance = Mathf.Clamp(Vector3.Distance(nextCamPos, _target), MIN_ORBIT_DIST_METERS, MAX_ORBIT_DIST_METERS);
            transform.rotation = nextRot;
            transform.position = nextCamPos;
        }

        private void ApplyScreenSpacePanPx(Vector2 deltaPx, float depthMeters)
        {
            float viewH = Mathf.Max(1f, Screen.height);
            float worldPerPx = _cam.orthographic
                ? (2f * _cam.orthographicSize) / viewH
                : (2f * Mathf.Max(PAN_MIN_DEPTH_METERS, depthMeters) * Mathf.Tan(0.5f * _cam.fieldOfView * Mathf.Deg2Rad)) / viewH;

            // Pan camera & look target while keeping `_orbitPivot` world-anchored on its surface.
            Vector3 panDelta = (-transform.right * deltaPx.x + -transform.up * deltaPx.y) * worldPerPx;
            transform.position += panDelta;
            _target += panDelta;
        }

        /// <summary>
        /// Scales camera offset relative to `pivotWorld`. Returns true when pushing through a close
        /// surface so callers re-sync `_zoomPivotWorld` ahead of the lens.
        /// </summary>
        private bool ApplyZoomAroundPivot(Vector3 pivotWorld, float factor)
        {
            if (_cam.orthographic)
            {
                _cam.orthographicSize = Mathf.Clamp(_cam.orthographicSize * factor, MIN_ORBIT_DIST_METERS, MAX_ORBIT_DIST_METERS);
                return false;
            }

            Vector3 camOffset = transform.position - pivotWorld;
            float currDist = camOffset.magnitude;
            if (factor < 1f && currDist < PUSH_THROUGH_MIN_DIST_METERS)
            {
                // Push cleanly past a close foreground surface along view forward instead of stalling.
                float step = Mathf.Max(PAN_MIN_DEPTH_METERS, _distance * (1f - factor));
                Vector3 advance = transform.forward * step;
                transform.position += advance;
                _target += advance;
                _orbitPivot = _target;
                return true;
            }

            float nextCamDist = Mathf.Clamp(currDist * factor, MIN_ORBIT_DIST_METERS, MAX_ORBIT_DIST_METERS);
            float appliedScale = currDist > 1e-6f ? (nextCamDist / currDist) : 1f;
            transform.position = pivotWorld + camOffset * appliedScale;
            _target = pivotWorld + (_target - pivotWorld) * appliedScale;
            _distance = Mathf.Clamp(Vector3.Distance(transform.position, _target), MIN_ORBIT_DIST_METERS, MAX_ORBIT_DIST_METERS);
            return false;
        }

        private void ApplyPose()
        {
            Quaternion rot = Quaternion.Euler(_pitchDeg, _yawDeg, 0f);
            transform.rotation = rot;
            transform.position = _target - rot * Vector3.forward * _distance;
        }
    }
}

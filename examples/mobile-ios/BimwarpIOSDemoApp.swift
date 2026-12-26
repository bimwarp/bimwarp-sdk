import SceneKit
import SwiftUI

/// Native Metal/SceneKit 3D Viewport with:
/// - Architectural B-Rep crease edges (`BimwarpCadEdges`) + smooth per-pixel Metal Section-Z clip
/// - Exact 1:1 finger-coupled holonomic zero-roll orbit + simultaneous 2-finger pan/pinch-zoom
/// - Zero-jump 2->1 finger release guard (180ms) + long-press Context Menu + live ViewCube sync
struct BimSceneViewRepresentable: UIViewRepresentable {
    let report: BimLoadedReport
    let selectedNodeKey: String?
    let hiddenNodeKeys: Set<String>
    let sectionFraction: Float
    let ghostMode: Bool
    let smartColorize: Bool
    let showEdges: Bool
    let measureMode: Bool
    let measurePointA: SCNVector3?
    let measurePointB: SCNVector3?
    let walkMode: Bool
    let autoWalk: Bool
    let walkSpeedMps: Float
    let cameraCommand: (id: Int, kind: String, arg: String)
    let onSelectNode: (String?) -> Void
    let onLongPressNode: (String?) -> Void
    let onMeasurePoint: (SCNVector3) -> Void
    let onCameraChanged: (Float, Float) -> Void

    func makeCoordinator() -> Coordinator {
        Coordinator(
            report: report,
            onSelectNode: onSelectNode,
            onLongPressNode: onLongPressNode,
            onMeasurePoint: onMeasurePoint,
            onCameraChanged: onCameraChanged
        )
    }

    func makeUIView(context: Context) -> SCNView {
        let view = SCNView()
        view.scene = report.scene
        view.pointOfView = report.cameraNode
        view.allowsCameraControl = false
        view.autoenablesDefaultLighting = false
        view.antialiasingMode = .multisampling4X
        view.backgroundColor = UIColor(red: 0.949, green: 0.961, blue: 0.976, alpha: 1.0)

        let coord = context.coordinator
        coord.scnView = view
        coord.applyCamera()

        let orbitPan = UIPanGestureRecognizer(target: coord, action: #selector(Coordinator.handleOneFingerOrbit(_:)))
        orbitPan.minimumNumberOfTouches = 1
        orbitPan.maximumNumberOfTouches = 1
        orbitPan.delegate = coord
        view.addGestureRecognizer(orbitPan)

        let twoFingerPan = UIPanGestureRecognizer(target: coord, action: #selector(Coordinator.handleTwoFingerPan(_:)))
        twoFingerPan.minimumNumberOfTouches = 2
        twoFingerPan.maximumNumberOfTouches = 2
        twoFingerPan.delegate = coord
        view.addGestureRecognizer(twoFingerPan)

        let pinch = UIPinchGestureRecognizer(target: coord, action: #selector(Coordinator.handlePinch(_:)))
        pinch.delegate = coord
        view.addGestureRecognizer(pinch)

        let tap = UITapGestureRecognizer(target: coord, action: #selector(Coordinator.handleTap(_:)))
        view.addGestureRecognizer(tap)

        let longPress = UILongPressGestureRecognizer(target: coord, action: #selector(Coordinator.handleLongPress(_:)))
        longPress.minimumPressDuration = 0.42
        view.addGestureRecognizer(longPress)

        return view
    }

    func updateUIView(_ uiView: SCNView, context: Context) {
        let coord = context.coordinator
        coord.measureMode = measureMode
        coord.syncWalkState(walkMode: walkMode, autoWalk: autoWalk, speedMps: walkSpeedMps)
        coord.updateMeasureNodes(pointA: measurePointA, pointB: measurePointB)
        if coord.lastCommandId != cameraCommand.id {
            coord.lastCommandId = cameraCommand.id
            if cameraCommand.kind == "preset" {
                coord.applyPreset(cameraCommand.arg)
            } else if cameraCommand.kind == "zoomNode" {
                coord.zoomToNode(cameraCommand.arg)
            } else if cameraCommand.kind == "orbitDelta" {
                let parts = cameraCommand.arg.split(separator: ",")
                if parts.count == 2, let dx = Float(parts[0]), let dy = Float(parts[1]) {
                    coord.applyOrbitDelta(dx: dx, dy: dy)
                }
            } else if cameraCommand.kind == "walkStepZ", let dz = Float(cameraCommand.arg) {
                coord.walkEyePos.y += dz
                coord.applyCamera()
            }
        }
        coord.updateVisuals(
            selectedNodeKey: selectedNodeKey,
            hiddenNodeKeys: hiddenNodeKeys,
            sectionFraction: sectionFraction,
            ghostMode: ghostMode,
            smartColorize: smartColorize,
            showEdges: showEdges
        )
    }

    final class Coordinator: NSObject, UIGestureRecognizerDelegate {
        weak var scnView: SCNView?
        let report: BimLoadedReport
        let onSelectNode: (String?) -> Void
        let onLongPressNode: (String?) -> Void
        let onMeasurePoint: (SCNVector3) -> Void
        let onCameraChanged: (Float, Float) -> Void

        var yawRad: Float = Float(36.0 * .pi / 180.0)
        var pitchRad: Float = Float(24.0 * .pi / 180.0)
        var distScale: Float = 2.05
        var target = SCNVector3(0, 0, 0)
        var dragSurfaceRadius: Float
        var panAnchorDepth: Float
        var pinchReleaseGuardUntil: TimeInterval = 0
        var lastCommandId: Int = 0
        var measureMode: Bool = false
        var appliedSelectedKey: String? = nil
        var appliedHiddenKeys: Set<String> = []
        var appliedGhost: Bool = false
        var appliedSmartColor: Bool = false
        var appliedShowEdges: Bool = true
        var appliedSectionFrac: Float = 1.0
        var lastSentYaw: Float = .nan
        var lastSentPitch: Float = .nan
        var walkMode: Bool = false
        var autoWalk: Bool = false
        var walkSpeedMps: Float = 2.5
        var walkEyePos = SCNVector3(0, 1.68, 6.0)
        var displayLink: CADisplayLink?
        var lastLinkTime: CFTimeInterval = 0
        var measureRootNode: SCNNode?

        deinit {
            displayLink?.invalidate()
        }

        func syncWalkState(walkMode nextWalk: Bool, autoWalk nextAuto: Bool, speedMps: Float) {
            self.walkSpeedMps = speedMps
            let entering = nextWalk && !self.walkMode
            self.walkMode = nextWalk
            self.autoWalk = nextWalk && nextAuto
            if entering {
                walkEyePos = SCNVector3(0, report.boundsMinY + 1.68, max(1.5, report.radius * 0.85))
                yawRad = 0
                pitchRad = 0
                applyCamera()
            }
            if self.autoWalk {
                if displayLink == nil {
                    lastLinkTime = CACurrentMediaTime()
                    let link = CADisplayLink(target: self, selector: #selector(stepAutoWalkFrame(_:)))
                    link.add(to: .main, forMode: .common)
                    displayLink = link
                }
            } else {
                displayLink?.invalidate()
                displayLink = nil
            }
        }

        @objc private func stepAutoWalkFrame(_ link: CADisplayLink) {
            guard walkMode && autoWalk else { return }
            let now = link.timestamp
            let dt = Float(min(0.05, max(0.001, lastLinkTime > 0 ? (now - lastLinkTime) : 0.016)))
            lastLinkTime = now
            let fx = -cos(pitchRad) * sin(yawRad)
            let fy = sin(pitchRad)
            let fz = -cos(pitchRad) * cos(yawRad)
            let step = walkSpeedMps * dt
            walkEyePos = SCNVector3(walkEyePos.x + fx * step, walkEyePos.y + fy * step, walkEyePos.z + fz * step)
            applyCamera()
        }

        func applyOrbitDelta(dx: Float, dy: Float) {
            let radPerPt: Float = 0.0085
            yawRad -= dx * radPerPt
            pitchRad = max(Float(-84.0 * .pi / 180.0), min(Float(84.0 * .pi / 180.0), pitchRad + dy * radPerPt))
            applyCamera()
        }

        func updateMeasureNodes(pointA: SCNVector3?, pointB: SCNVector3?) {
            measureRootNode?.removeFromParentNode()
            measureRootNode = nil
            guard pointA != nil || pointB != nil else { return }
            let root = SCNNode()
            root.name = "__bw_measure__"
            let pinR = CGFloat(max(0.05, min(0.18, report.radius * 0.014)))
            if let a = pointA {
                let s = SCNSphere(radius: pinR)
                s.firstMaterial?.lightingModel = .constant
                s.firstMaterial?.diffuse.contents = UIColor(red: 0, green: 113/255, blue: 227/255, alpha: 1)
                let n = SCNNode(geometry: s); n.name = "__bw_measure__"; n.position = a
                root.addChildNode(n)
            }
            if let b = pointB {
                let s = SCNSphere(radius: pinR)
                s.firstMaterial?.lightingModel = .constant
                s.firstMaterial?.diffuse.contents = UIColor(red: 16/255, green: 185/255, blue: 129/255, alpha: 1)
                let n = SCNNode(geometry: s); n.name = "__bw_measure__"; n.position = b
                root.addChildNode(n)
            }
            if let a = pointA, let b = pointB {
                let dx = b.x - a.x, dy = b.y - a.y, dz = b.z - a.z
                let len = sqrt(dx * dx + dy * dy + dz * dz)
                if len > 1e-4 {
                    let cyl = SCNCylinder(radius: pinR * 0.32, height: CGFloat(len))
                    cyl.firstMaterial?.lightingModel = .constant
                    cyl.firstMaterial?.diffuse.contents = UIColor(red: 0, green: 113/255, blue: 227/255, alpha: 1)
                    let lineNode = SCNNode(geometry: cyl)
                    lineNode.name = "__bw_measure__"
                    lineNode.position = SCNVector3((a.x + b.x) * 0.5, (a.y + b.y) * 0.5, (a.z + b.z) * 0.5)
                    lineNode.look(at: b, up: SCNVector3(0, 1, 0), localFront: SCNVector3(0, 1, 0))
                    root.addChildNode(lineNode)
                }
            }
            report.scene.rootNode.addChildNode(root)
            measureRootNode = root
        }

        let selectionMaterial: SCNMaterial = {
            let m = SCNMaterial()
            m.lightingModel = .physicallyBased
            m.diffuse.contents = UIColor(red: 0.0, green: 0.443, blue: 0.890, alpha: 1.0)
            m.roughness.contents = 0.34
            m.isDoubleSided = true
            m.shaderModifiers = [.fragment: BimwarpCadEdges.sectionClipFragmentModifier]
            m.setValue(Float(1e6), forKey: "u_sectionY")
            return m
        }()
        var smartMaterialsByCat: [String: SCNMaterial] = [:]

        init(
            report: BimLoadedReport,
            onSelectNode: @escaping (String?) -> Void,
            onLongPressNode: @escaping (String?) -> Void,
            onMeasurePoint: @escaping (SCNVector3) -> Void,
            onCameraChanged: @escaping (Float, Float) -> Void
        ) {
            self.report = report
            self.onSelectNode = onSelectNode
            self.onLongPressNode = onLongPressNode
            self.onMeasurePoint = onMeasurePoint
            self.onCameraChanged = onCameraChanged
            self.dragSurfaceRadius = max(0.5, report.radius * 0.72)
            self.panAnchorDepth = max(1.0, report.radius * 2.05)
        }

        func gestureRecognizer(_ g: UIGestureRecognizer, shouldRecognizeSimultaneouslyWith other: UIGestureRecognizer) -> Bool {
            let aPinch = (g is UIPinchGestureRecognizer) || (other is UIPinchGestureRecognizer)
            let aTwoPan = ((g as? UIPanGestureRecognizer)?.minimumNumberOfTouches == 2)
                || ((other as? UIPanGestureRecognizer)?.minimumNumberOfTouches == 2)
            return aPinch && aTwoPan
        }

        func applyPreset(_ preset: String) {
            switch preset {
            case "top": yawRad = 0; pitchRad = Float(82.0 * .pi / 180.0)
            case "btm": yawRad = 0; pitchRad = Float(-82.0 * .pi / 180.0)
            case "front": yawRad = 0; pitchRad = Float(6.0 * .pi / 180.0)
            case "back": yawRad = .pi; pitchRad = Float(6.0 * .pi / 180.0)
            case "left": yawRad = Float(-90.0 * .pi / 180.0); pitchRad = Float(6.0 * .pi / 180.0)
            case "right": yawRad = Float(90.0 * .pi / 180.0); pitchRad = Float(6.0 * .pi / 180.0)
            default: yawRad = Float(36.0 * .pi / 180.0); pitchRad = Float(24.0 * .pi / 180.0)
            }
            distScale = 2.05
            target = SCNVector3(0, 0, 0)
            applyCamera()
        }

        func zoomToNode(_ nodeKey: String) {
            guard let node = report.modelRoot.childNode(withName: nodeKey, recursively: false) else { return }
            let (mn, mx) = node.boundingBox
            let wMin = node.convertPosition(mn, to: nil)
            let wMax = node.convertPosition(mx, to: nil)
            target = SCNVector3((wMin.x + wMax.x) * 0.5, (wMin.y + wMax.y) * 0.5, (wMin.z + wMax.z) * 0.5)
            let dx = wMax.x - wMin.x, dy = wMax.y - wMin.y, dz = wMax.z - wMin.z
            let elemR = max(0.5, sqrt(dx * dx + dy * dy + dz * dz) * 0.5)
            distScale = max(0.32, min(4.0, (elemR * 3.1) / max(0.5, report.radius)))
            applyCamera()
        }

        func applyCamera() {
            if walkMode {
                let fx = -cos(pitchRad) * sin(yawRad)
                let fy = sin(pitchRad)
                let fz = -cos(pitchRad) * cos(yawRad)
                let lookPt = SCNVector3(walkEyePos.x + fx * 4.0, walkEyePos.y + fy * 4.0, walkEyePos.z + fz * 4.0)
                report.cameraNode.position = walkEyePos
                report.cameraNode.look(at: lookPt, up: SCNVector3(0, 1, 0), localFront: SCNVector3(0, 0, -1))
            } else {
                let d = report.radius * distScale
                let cx = target.x + d * cos(pitchRad) * sin(yawRad)
                let cy = target.y + d * sin(pitchRad)
                let cz = target.z + d * cos(pitchRad) * cos(yawRad)
                report.cameraNode.position = SCNVector3(cx, cy, cz)
                report.cameraNode.look(at: target, up: SCNVector3(0, 1, 0), localFront: SCNVector3(0, 0, -1))
            }
            if lastSentYaw.isNaN || abs(yawRad - lastSentYaw) > 0.008 || abs(pitchRad - lastSentPitch) > 0.008 {
                lastSentYaw = yawRad
                lastSentPitch = pitchRad
                DispatchQueue.main.async { [weak self] in
                    guard let self = self else { return }
                    self.onCameraChanged(self.yawRad, self.pitchRad)
                }
            }
        }

        private func updateAnchorDepth(at pt: CGPoint, in view: SCNView) {
            let d = report.radius * distScale
            if let hit = view.hitTest(pt, options: [.searchMode: SCNHitTestSearchMode.closest.rawValue]).first {
                let p = hit.worldCoordinates
                let cam = report.cameraNode.position
                let fx = (target.x - cam.x) / max(1e-4, d)
                let fy = (target.y - cam.y) / max(1e-4, d)
                let fz = (target.z - cam.z) / max(1e-4, d)
                let zProj = (p.x - cam.x) * fx + (p.y - cam.y) * fy + (p.z - cam.z) * fz
                panAnchorDepth = max(d * 0.15, min(d * 2.5, zProj))
            } else {
                panAnchorDepth = max(0.25, d)
            }
        }

        @objc func handleOneFingerOrbit(_ g: UIPanGestureRecognizer) {
            guard let v = scnView else { return }
            if CACurrentMediaTime() < pinchReleaseGuardUntil {
                g.setTranslation(.zero, in: v)
                return
            }
            if g.state == .began {
                let pt = g.location(in: v)
                if let hit = v.hitTest(pt, options: [.searchMode: SCNHitTestSearchMode.closest.rawValue]).first {
                    let p = hit.worldCoordinates
                    let dx = p.x - target.x, dy = p.y - target.y, dz = p.z - target.z
                    dragSurfaceRadius = max(report.radius * 0.28, min(report.radius * 1.45, sqrt(dx * dx + dy * dy + dz * dz)))
                } else {
                    dragSurfaceRadius = max(0.5, report.radius * 0.72)
                }
            }
            let delta = g.translation(in: v)
            g.setTranslation(.zero, in: v)
            if walkMode {
                let lookRadPerPt: Float = 0.0045
                yawRad -= Float(delta.x) * lookRadPerPt
                pitchRad = max(Float(-80.0 * .pi / 180.0), min(Float(80.0 * .pi / 180.0), pitchRad - Float(delta.y) * lookRadPerPt))
                applyCamera()
                return
            }
            let h = max(1.0, Float(v.bounds.height))
            let dist = report.radius * distScale
            let zSurface = max(0.25, dist - dragSurfaceRadius)
            let worldPerPt = (2.0 * zSurface * tan(Float(21.0 * .pi / 180.0))) / h
            let radPerPt = worldPerPt / max(0.25, dragSurfaceRadius)
            yawRad -= Float(delta.x) * radPerPt
            pitchRad = max(Float(-84.0 * .pi / 180.0), min(Float(84.0 * .pi / 180.0), pitchRad + Float(delta.y) * radPerPt))
            applyCamera()
        }

        @objc func handleTwoFingerPan(_ g: UIPanGestureRecognizer) {
            guard let v = scnView else { return }
            if g.state == .began {
                updateAnchorDepth(at: g.location(in: v), in: v)
            } else if g.state == .ended || g.state == .cancelled {
                pinchReleaseGuardUntil = CACurrentMediaTime() + 0.18
            }
            let delta = g.translation(in: v)
            g.setTranslation(.zero, in: v)
            if walkMode {
                let lookRadPerPt: Float = 0.0045
                yawRad -= Float(delta.x) * lookRadPerPt
                pitchRad = max(Float(-80.0 * .pi / 180.0), min(Float(80.0 * .pi / 180.0), pitchRad - Float(delta.y) * lookRadPerPt))
                applyCamera()
                return
            }
            let h = max(1.0, Float(v.bounds.height))
            let worldPerPt = (2.0 * max(0.25, panAnchorDepth) * tan(Float(21.0 * .pi / 180.0))) / h
            let rightX = cos(yawRad), rightZ = -sin(yawRad)
            let upX = -sin(pitchRad) * sin(yawRad), upY = cos(pitchRad), upZ = -sin(pitchRad) * cos(yawRad)
            let dx = Float(delta.x), dy = Float(delta.y)
            target = SCNVector3(
                target.x - dx * worldPerPt * rightX + dy * worldPerPt * upX,
                target.y + dy * worldPerPt * upY,
                target.z - dx * worldPerPt * rightZ + dy * worldPerPt * upZ
            )
            applyCamera()
        }

        @objc func handlePinch(_ g: UIPinchGestureRecognizer) {
            guard let v = scnView else { return }
            if g.state == .began {
                updateAnchorDepth(at: g.location(in: v), in: v)
            } else if g.state == .ended || g.state == .cancelled {
                pinchReleaseGuardUntil = CACurrentMediaTime() + 0.18
            }
            let s = Float(g.scale)
            g.scale = 1.0
            if s > 0.5 && s < 2.0 {
                distScale = max(0.32, min(6.0, distScale / s))
                panAnchorDepth = max(0.25, panAnchorDepth / s)
                applyCamera()
            }
        }

        @objc func handleTap(_ g: UITapGestureRecognizer) {
            guard let v = scnView else { return }
            let hits = v.hitTest(g.location(in: v), options: [.searchMode: SCNHitTestSearchMode.all.rawValue])
            let picked = hits.first(where: {
                let n = $0.node.name ?? ""
                return n != "__edge__" && n != "__bw_studio_grid__" && n != "__bw_measure__"
            })
            if measureMode, let hit = picked {
                onMeasurePoint(hit.worldCoordinates)
                return
            }
            onSelectNode(picked?.node.name)
        }

        @objc func handleLongPress(_ g: UILongPressGestureRecognizer) {
            guard g.state == .began, let v = scnView else { return }
            let hits = v.hitTest(g.location(in: v), options: [.searchMode: SCNHitTestSearchMode.all.rawValue])
            let picked = hits.first(where: {
                let n = $0.node.name ?? ""
                return n != "__edge__" && n != "__bw_studio_grid__" && n != "__bw_measure__"
            })
            onLongPressNode(picked?.node.name)
        }

        private func smartMaterial(for category: String, cutY: Float) -> SCNMaterial {
            let key = category.uppercased()
            if let cached = smartMaterialsByCat[key] {
                cached.setValue(cutY, forKey: "u_sectionY")
                return cached
            }
            let m = SCNMaterial()
            m.lightingModel = .physicallyBased
            m.roughness.contents = 0.45
            m.isDoubleSided = true
            m.shaderModifiers = [.fragment: BimwarpCadEdges.sectionClipFragmentModifier]
            m.setValue(cutY, forKey: "u_sectionY")
            if key.contains("WALL") { m.diffuse.contents = UIColor(red: 0.14, green: 0.39, blue: 0.92, alpha: 1) }
            else if key.contains("SLAB") || key.contains("FLOOR") { m.diffuse.contents = UIColor(red: 0.06, green: 0.72, blue: 0.50, alpha: 1) }
            else if key.contains("ROOF") { m.diffuse.contents = UIColor(red: 0.96, green: 0.62, blue: 0.04, alpha: 1) }
            else if key.contains("WINDOW") || key.contains("GLAZ") { m.diffuse.contents = UIColor(red: 0.02, green: 0.71, blue: 0.83, alpha: 0.55) }
            else if key.contains("DOOR") { m.diffuse.contents = UIColor(red: 0.85, green: 0.47, blue: 0.02, alpha: 1) }
            else if key.contains("STAIR") || key.contains("COLUMN") || key.contains("BEAM") { m.diffuse.contents = UIColor(red: 0.49, green: 0.23, blue: 0.93, alpha: 1) }
            else { m.diffuse.contents = UIColor(red: 0.93, green: 0.28, blue: 0.60, alpha: 1) }
            smartMaterialsByCat[key] = m
            return m
        }

        func updateVisuals(
            selectedNodeKey: String?,
            hiddenNodeKeys: Set<String>,
            sectionFraction: Float,
            ghostMode: Bool,
            smartColorize: Bool,
            showEdges: Bool
        ) {
            let cutY = sectionFraction >= 0.99
                ? Float(1e6)
                : report.boundsMinY + (report.boundsMaxY - report.boundsMinY) * sectionFraction
            let needsMatUpdate = appliedSelectedKey != selectedNodeKey || appliedGhost != ghostMode
                || appliedSmartColor != smartColorize || appliedHiddenKeys != hiddenNodeKeys
                || appliedShowEdges != showEdges || abs(appliedSectionFrac - sectionFraction) > 0.004

            guard needsMatUpdate else { return }
            appliedSelectedKey = selectedNodeKey
            appliedHiddenKeys = hiddenNodeKeys
            appliedGhost = ghostMode
            appliedSmartColor = smartColorize
            appliedShowEdges = showEdges
            appliedSectionFrac = sectionFraction
            selectionMaterial.setValue(cutY, forKey: "u_sectionY")

            for child in report.modelRoot.childNodes {
                guard let key = child.name, let geom = child.geometry else { continue }
                child.isHidden = hiddenNodeKeys.contains(key)
                if key == selectedNodeKey {
                    geom.materials = [selectionMaterial]
                    child.opacity = 1.0
                } else if smartColorize {
                    let cat = report.metadataByNode[key]?.category ?? "Element"
                    geom.materials = [smartMaterial(for: cat, cutY: cutY)]
                    child.opacity = ghostMode ? 0.22 : 1.0
                } else if let orig = report.originalMaterialsByNode[key] {
                    for mat in orig { mat.setValue(cutY, forKey: "u_sectionY") }
                    geom.materials = orig
                    child.opacity = ghostMode ? 0.22 : 1.0
                }
                if let edgeNode = child.childNode(withName: "__edge__", recursively: false) {
                    edgeNode.isHidden = !showEdges
                    edgeNode.geometry?.firstMaterial?.setValue(cutY, forKey: "u_sectionY")
                }
            }
        }
    }
}

enum MobileSheetMode {
    case none, tree, params
}

/// Production-Grade Apple / Antigravity / Bwarp Viewer iOS Studio Shell powered by `BimwarpUIConfig`.
struct ContentView: View {
    @State private var uiMode: BimwarpUIMode = .studio
    @State private var visibility = BimwarpUIVisibility()
    private let localization = BimwarpLocalization(locale: "en")
    private let contextRegistry = BimwarpContextMenuRegistry()

    @State private var report: BimLoadedReport?
    @State private var errorText: String?
    @State private var selectedMeta: BimElementMetadata?
    @State private var hiddenNodeKeys: Set<String> = []
    @State private var sheetMode: MobileSheetMode = .none
    @State private var levelsVisible = false
    @State private var sectionVisible = false
    @State private var sectionFraction: Float = 1.0
    @State private var settingsOpen = false
    @State private var moreMenuVisible = false
    @State private var walkMode = false
    @State private var autoWalk = false
    @State private var walkSpeedMps: Float = 2.5
    @State private var measureMode = false
    @State private var measurePointA: SCNVector3? = nil
    @State private var measurePointB: SCNVector3? = nil
    @State private var measureLabel = "Tap point A on 3D model"
    @State private var smartColorize = false
    @State private var ghostMode = false
    @State private var showEdges = true
    @State private var showViewCube = true
    @State private var showAxisTriad = true
    @State private var showTopBar = false
    @State private var camYawRad: Float = Float(36.0 * .pi / 180.0)
    @State private var camPitchRad: Float = Float(24.0 * .pi / 180.0)
    @State private var cameraCommand: (id: Int, kind: String, arg: String) = (0, "preset", "iso")
    @State private var contextTargetNodeKey: String? = nil
    @State private var showContextSheet = false

    var body: some View {
        ZStack {
            if let rep = report {
                BimSceneViewRepresentable(
                    report: rep,
                    selectedNodeKey: selectedMeta?.nodeKey,
                    hiddenNodeKeys: hiddenNodeKeys,
                    sectionFraction: sectionFraction,
                    ghostMode: ghostMode,
                    smartColorize: smartColorize,
                    showEdges: showEdges,
                    measureMode: measureMode,
                    measurePointA: measurePointA,
                    measurePointB: measurePointB,
                    walkMode: walkMode,
                    autoWalk: autoWalk,
                    walkSpeedMps: walkSpeedMps,
                    cameraCommand: cameraCommand,
                    onSelectNode: { nodeKey in
                        if let key = nodeKey, let meta = rep.metadataByNode[key] {
                            selectedMeta = meta
                            sheetMode = .params
                        } else {
                            selectedMeta = nil
                            if sheetMode == .params { sheetMode = .none }
                        }
                    },
                    onLongPressNode: { nodeKey in
                        guard visibility.contextMenu else { return }
                        contextTargetNodeKey = nodeKey
                        if let key = nodeKey, let meta = rep.metadataByNode[key] {
                            selectedMeta = meta
                        }
                        showContextSheet = true
                    },
                    onMeasurePoint: { pt in
                        handleMeasureTap(pt)
                    },
                    onCameraChanged: { yaw, pitch in
                        camYawRad = yaw
                        camPitchRad = pitch
                    }
                )
                .ignoresSafeArea()
            } else {
                Color(red: 0.949, green: 0.961, blue: 0.976).ignoresSafeArea()
                VStack(spacing: 14) {
                    BimwarpFlatLogoView(size: 40)
                    if let err = errorText {
                        Text("Bimwarp SDK").font(.headline).foregroundColor(.red)
                        Text(err).font(.caption).multilineTextAlignment(.center).padding(.horizontal)
                    } else {
                        ProgressView().tint(BimwarpTheme.brandBlue)
                        Text("Loading Duplex_Apartment.ifc...").font(.system(size: 13.5, weight: .medium)).foregroundColor(BimwarpTheme.inkSecondary)
                    }
                }
            }

            if let rep = report, uiMode == .studio {
                VStack(spacing: 0) {
                    // Optional Top Header Bar — HIDDEN BY DEFAULT (`showTopBar == false`) so 100% viewport goes to 3D.
                    // When explicitly enabled, brand logo is flat transparent `#0071E3` with ZERO circular frame!
                    if showTopBar {
                        HStack(spacing: 10) {
                            BimwarpFlatLogoView(size: 24)
                                .padding(.leading, 4)

                            HStack(spacing: 8) {
                                Text("Duplex_Apartment.ifc")
                                    .font(.system(size: 12.5, weight: .semibold))
                                    .foregroundColor(BimwarpTheme.inkPrimary)
                                    .lineLimit(1)
                                Spacer(minLength: 4)
                                Text("\(rep.meshCount)")
                                    .font(.system(size: 10.5, weight: .medium))
                                    .foregroundColor(BimwarpTheme.inkSecondary)
                                    .padding(.horizontal, 6).padding(.vertical, 2)
                                    .background(BimwarpTheme.surfaceSubtle)
                                    .cornerRadius(6)
                            }
                            .frame(height: 34)
                            .padding(.horizontal, 11)
                            .background(Color.white)
                            .overlay(Capsule().stroke(Color(red: 226/255, green: 230/255, blue: 237/255), lineWidth: 1))
                            .clipShape(Capsule())
                        }
                        .padding(.horizontal, 12)
                        .padding(.top, 6)
                    }

                    // Contextual Top-Left HUD (Show All / Measure) + Verbatim Native Viewer 3D ViewCube (top-right)
                    HStack(alignment: .top) {
                        VStack(alignment: .leading, spacing: 6) {
                            if !hiddenNodeKeys.isEmpty {
                                Button(localization.t("ctx.showAll")) {
                                    hiddenNodeKeys.removeAll()
                                }
                                .font(.system(size: 11.5, weight: .semibold))
                                .foregroundColor(BimwarpTheme.brandBlue)
                                .padding(.horizontal, 11).padding(.vertical, 6)
                                .background(Color.white)
                                .overlay(Capsule().stroke(Color(red: 226/255, green: 230/255, blue: 237/255), lineWidth: 1))
                                .clipShape(Capsule())
                            }
                            if measureMode {
                                Text(measureLabel)
                                    .font(.system(size: 12, weight: .semibold))
                                    .foregroundColor(.white)
                                    .padding(.horizontal, 12).padding(.vertical, 6)
                                    .background(BimwarpTheme.inkPrimary.opacity(0.92))
                                    .clipShape(Capsule())
                            }
                        }
                        Spacer()
                        if showViewCube {
                            BimwarpViewCubeOverlay(
                                yawRad: camYawRad,
                                pitchRad: camPitchRad,
                                onOrbitDelta: { dx, dy in
                                    cameraCommand = (cameraCommand.id + 1, "orbitDelta", "\(dx),\(dy)")
                                },
                                onSelectPreset: { preset in
                                    walkMode = false; autoWalk = false
                                    cameraCommand = (cameraCommand.id + 1, "preset", preset)
                                }
                            )
                        }
                    }
                    .padding(.horizontal, 10)
                    .padding(.top, 4)

                    Spacer()

                    // Verbatim Native Viewer Bottom-Left XYZ Axis Triad (hidden while sheet/settings open)
                    if showAxisTriad && sheetMode == .none && !settingsOpen {
                        HStack {
                            BimwarpAxisTriadOverlay(yawRad: camYawRad, pitchRad: camPitchRad) { preset in
                                cameraCommand = (cameraCommand.id + 1, "preset", preset)
                            }
                            Spacer()
                        }
                        .padding(.horizontal, 6)
                        .padding(.bottom, 2)
                    }

                    // Levels Elevation Bar (opened from More popover)
                    if levelsVisible {
                        HStack(spacing: 6) {
                            ForEach([("All", Float(1.0)), ("Roof", 0.86), ("L2", 0.56), ("L1", 0.28)], id: \.0) { lbl, frac in
                                Button(lbl) { sectionFraction = frac }
                                    .font(.system(size: 11.5, weight: .semibold))
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 6)
                                    .background(abs(sectionFraction - frac) < 0.03 ? BimwarpTheme.brandBlue : BimwarpTheme.surfaceSubtle)
                                    .foregroundColor(abs(sectionFraction - frac) < 0.03 ? .white : BimwarpTheme.inkPrimary)
                                    .cornerRadius(9)
                            }
                        }
                        .padding(6)
                        .background(Color.white)
                        .overlay(RoundedRectangle(cornerRadius: 14).stroke(Color(red: 226/255, green: 230/255, blue: 237/255), lineWidth: 1))
                        .cornerRadius(14)
                        .padding(.horizontal, 12)
                        .padding(.bottom, 8)
                    }

                    // Smooth Per-Pixel Section-Z Slider
                    if sectionVisible {
                        HStack(spacing: 10) {
                            BimwarpGlyphView(.sectionCut, size: 18, color: BimwarpTheme.brandBlue)
                            Slider(value: $sectionFraction, in: 0.08...1.0)
                                .tint(BimwarpTheme.brandBlue)
                            Text("\(Int(sectionFraction * 100))%")
                                .font(.system(size: 11.5, weight: .semibold, design: .monospaced))
                                .foregroundColor(BimwarpTheme.inkSecondary)
                                .frame(width: 36, alignment: .trailing)
                        }
                        .padding(.horizontal, 12).padding(.vertical, 6)
                        .background(Color.white)
                        .overlay(RoundedRectangle(cornerRadius: 14).stroke(Color(red: 226/255, green: 230/255, blue: 237/255), lineWidth: 1))
                        .cornerRadius(14)
                        .padding(.horizontal, 12)
                        .padding(.bottom, 8)
                    }

                    // First-Person Walk + Auto Walk + Speed Selector HUD
                    if walkMode {
                        walkHudView
                            .padding(.horizontal, 12)
                            .padding(.bottom, 8)
                    }

                    // Flat-Hairline More Tools Popover
                    if moreMenuVisible {
                        HStack(spacing: 6) {
                            moreTile(.walk3d, title: "Walk", active: walkMode) {
                                walkMode.toggle()
                                if !walkMode { autoWalk = false }
                                moreMenuVisible = false
                            }
                            moreTile(.levels, title: "Levels", active: levelsVisible) {
                                levelsVisible.toggle()
                                if !levelsVisible && !sectionVisible { sectionFraction = 1.0 }
                                moreMenuVisible = false
                            }
                            moreTile(.xrayGhost, title: "X-Ray", active: ghostMode) {
                                ghostMode.toggle()
                                moreMenuVisible = false
                            }
                            moreTile(.colorize, title: "Colorize", active: smartColorize) {
                                smartColorize.toggle()
                                moreMenuVisible = false
                            }
                            moreTile(.resetView, title: "Reset", active: false) {
                                resetAllViewerState()
                                moreMenuVisible = false
                            }
                        }
                        .padding(7)
                        .background(Color.white)
                        .overlay(RoundedRectangle(cornerRadius: 14).stroke(Color(red: 226/255, green: 230/255, blue: 237/255), lineWidth: 1))
                        .cornerRadius(14)
                        .padding(.horizontal, 12)
                        .padding(.bottom, 8)
                    }

                    // Antigravity Flat-Hairline Settings Sheet
                    if settingsOpen {
                        BimwarpSettingsSheet(
                            showEdges: $showEdges,
                            ghostMode: $ghostMode,
                            smartColorize: $smartColorize,
                            showViewCube: $showViewCube,
                            showAxisTriad: $showAxisTriad,
                            showTopBar: $showTopBar,
                            onSelectPreset: { preset in
                                cameraCommand = (cameraCommand.id + 1, "preset", preset)
                            },
                            onRestoreDefaults: { resetAllViewerState() },
                            onClose: { settingsOpen = false }
                        )
                        .padding(.horizontal, 12)
                        .padding(.bottom, 10)
                    }

                    // Antigravity Flat-Hairline Inspector Sheet
                    if sheetMode != .none {
                        BimwarpInspectorSheet(
                            mode: sheetMode,
                            elements: rep.allElements,
                            selectedMeta: selectedMeta,
                            hiddenNodeKeys: hiddenNodeKeys,
                            localization: localization,
                            onSelectElement: { meta in
                                selectedMeta = meta
                                sheetMode = .params
                                cameraCommand = (cameraCommand.id + 1, "zoomNode", meta.nodeKey)
                            },
                            onToggleHideElement: { key in
                                if hiddenNodeKeys.contains(key) { hiddenNodeKeys.remove(key) }
                                else { hiddenNodeKeys.insert(key) }
                            },
                            onIsolateElement: { key in
                                hiddenNodeKeys = Set(rep.allElements.map(\.nodeKey).filter { $0 != key })
                                cameraCommand = (cameraCommand.id + 1, "zoomNode", key)
                            },
                            onShowAllElements: { hiddenNodeKeys.removeAll() },
                            onZoomElement: { key in
                                cameraCommand = (cameraCommand.id + 1, "zoomNode", key)
                            },
                            onClose: { sheetMode = .none }
                        )
                        .padding(.horizontal, 12)
                        .padding(.bottom, 10)
                    }

                    // Exact Viewer Mobile Flat-Hairline Bottom Dock (WITH Settings!)
                    if visibility.bottomDock {
                        HStack(spacing: 2) {
                            dockIcon(.modelTree, active: sheetMode == .tree) {
                                moreMenuVisible = false
                                settingsOpen = false
                                sheetMode = (sheetMode == .tree) ? .none : .tree
                            }
                            dockIcon(.properties, active: sheetMode == .params) {
                                moreMenuVisible = false
                                settingsOpen = false
                                sheetMode = (sheetMode == .params) ? .none : .params
                            }
                            dockDivider()
                            dockIcon(.fitView, active: false) {
                                moreMenuVisible = false
                                cameraCommand = (cameraCommand.id + 1, "preset", "iso")
                            }
                            dockIcon(.measure, active: measureMode) {
                                moreMenuVisible = false
                                measureMode.toggle()
                                measurePointA = nil
                                measurePointB = nil
                                measureLabel = "Tap point A on 3D model"
                            }
                            dockIcon(.sectionCut, active: sectionVisible) {
                                moreMenuVisible = false
                                sectionVisible.toggle()
                                sectionFraction = sectionVisible ? 0.62 : 1.0
                            }
                            dockDivider()
                            dockIcon(.settings, active: settingsOpen) {
                                moreMenuVisible = false
                                sheetMode = .none
                                settingsOpen.toggle()
                            }
                            dockIcon(.moreDots, active: moreMenuVisible || walkMode || levelsVisible || ghostMode || smartColorize) {
                                moreMenuVisible.toggle()
                            }
                        }
                        .padding(.horizontal, 5)
                        .padding(.vertical, 4)
                        .background(Color.white)
                        .overlay(Capsule().stroke(Color(red: 226/255, green: 230/255, blue: 237/255), lineWidth: 1))
                        .clipShape(Capsule())
                        .padding(.bottom, 8)
                    }
                }
            }
        }
        .confirmationDialog(
            selectedMeta?.name ?? "Bimwarp 3D",
            isPresented: $showContextSheet,
            titleVisibility: .visible
        ) {
            ForEach(contextRegistry.resolve(i18n: localization), id: \.id) { item in
                if !item.isSeparator {
                    let title = item.label ?? localization.t(item.labelKey ?? item.id)
                    Button(title, role: item.danger ? .destructive : nil) {
                        handleContextAction(item.id, customHandler: item.onClick)
                    }
                }
            }
        }
        .task {
            if report == nil && errorText == nil {
                do {
                    let loaded = try await Task.detached(priority: .userInitiated) {
                        try BimwarpNativeLoader.loadBundledModel()
                    }.value
                    await MainActor.run { self.report = loaded }
                } catch {
                    await MainActor.run { self.errorText = error.localizedDescription }
                }
            }
        }
    }

    private func handleMeasureTap(_ pt: SCNVector3) {
        if let a = measurePointA, measurePointB == nil {
            measurePointB = pt
            let dx: Float = pt.x - a.x
            let dy: Float = pt.y - a.y
            let dz: Float = pt.z - a.z
            let d: Float = sqrt(dx * dx + dy * dy + dz * dz)
            measureLabel = String(format: "%.2f m   dZ %.2f m  (Tap for new)", d, abs(dy))
        } else {
            measurePointA = pt
            measurePointB = nil
            measureLabel = "Point A set / Tap point B"
        }
    }

    private var walkHudView: some View {
        HStack(spacing: 5) {
            Button {
                autoWalk.toggle()
            } label: {
                HStack(spacing: 5) {
                    BimwarpGlyphView(autoWalk ? .pause : .play, size: 13, color: autoWalk ? .white : BimwarpTheme.inkPrimary)
                    Text(autoWalk ? "Walking" : "Auto Walk")
                        .font(.system(size: 11.5, weight: .semibold))
                        .foregroundColor(autoWalk ? .white : BimwarpTheme.inkPrimary)
                }
                .padding(.horizontal, 10).padding(.vertical, 6)
                .background(autoWalk ? BimwarpTheme.brandBlue : BimwarpTheme.surfaceSubtle)
                .cornerRadius(11)
            }

            ForEach([("0.5x", Float(1.2)), ("1x", 2.5), ("2x", 5.0), ("4x", 10.0)], id: \.0) { lbl, sp in
                let active = abs(walkSpeedMps - sp) < 0.25
                Button(lbl) { walkSpeedMps = sp }
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundColor(active ? .white : BimwarpTheme.inkSecondary)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 5)
                    .background(active ? BimwarpTheme.brandBlue : BimwarpTheme.surfaceSubtle)
                    .cornerRadius(8)
            }

            Button("-Z") { cameraCommand = (cameraCommand.id + 1, "walkStepZ", "-0.6") }
                .font(.system(size: 10.5, weight: .semibold))
                .foregroundColor(BimwarpTheme.inkPrimary)
                .padding(.horizontal, 7).padding(.vertical, 5)
                .background(BimwarpTheme.surfaceSubtle)
                .cornerRadius(8)
            Button("+Z") { cameraCommand = (cameraCommand.id + 1, "walkStepZ", "0.6") }
                .font(.system(size: 10.5, weight: .semibold))
                .foregroundColor(BimwarpTheme.inkPrimary)
                .padding(.horizontal, 7).padding(.vertical, 5)
                .background(BimwarpTheme.surfaceSubtle)
                .cornerRadius(8)

            Button {
                walkMode = false; autoWalk = false
            } label: {
                BimwarpGlyphView(.close, size: 14, color: BimwarpTheme.inkSecondary)
                    .frame(width: 24, height: 24)
            }
        }
        .padding(6)
        .background(Color.white)
        .overlay(RoundedRectangle(cornerRadius: 14).stroke(Color(red: 226/255, green: 230/255, blue: 237/255), lineWidth: 1))
        .cornerRadius(14)
    }

    private func dockIcon(_ glyph: BimwarpToolGlyph, active: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            BimwarpGlyphView(glyph, size: 21, color: active ? .white : BimwarpTheme.inkPrimary)
                .frame(width: 37, height: 37)
                .background(active ? BimwarpTheme.brandBlue : Color.clear)
                .clipShape(Circle())
        }
    }

    private func dockDivider() -> some View {
        Rectangle()
            .fill(BimwarpTheme.hairlineBorder)
            .frame(width: 1, height: 20)
            .padding(.horizontal, 3)
    }

    private func moreTile(_ glyph: BimwarpToolGlyph, title: String, active: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(spacing: 4) {
                BimwarpGlyphView(glyph, size: 19, color: active ? .white : BimwarpTheme.inkPrimary)
                Text(title)
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundColor(active ? .white : BimwarpTheme.inkPrimary)
            }
            .frame(maxWidth: .infinity)
            .padding(.vertical, 9)
            .background(active ? BimwarpTheme.brandBlue : BimwarpTheme.surfaceSubtle)
            .cornerRadius(13)
        }
    }

    private func resetAllViewerState() {
        selectedMeta = nil
        hiddenNodeKeys.removeAll()
        sectionVisible = false
        levelsVisible = false
        walkMode = false
        autoWalk = false
        sectionFraction = 1.0
        measureMode = false
        measurePointA = nil
        measurePointB = nil
        smartColorize = false
        ghostMode = false
        showEdges = true
        sheetMode = .none
        cameraCommand = (cameraCommand.id + 1, "preset", "iso")
    }

    private func handleContextAction(_ id: String, customHandler: ((Int?) -> Void)?) {
        let key = contextTargetNodeKey ?? selectedMeta?.nodeKey
        let elemId = key.flatMap { report?.metadataByNode[$0]?.elementId }.map { Int($0) }
        if let custom = customHandler { custom(elemId); return }
        switch id {
        case "zoom-to":
            if let k = key { cameraCommand = (cameraCommand.id + 1, "zoomNode", k) }
        case "properties":
            if key != nil { sheetMode = .params }
        case "hide-object":
            if let k = key { hiddenNodeKeys.insert(k); selectedMeta = nil }
        case "isolate-object":
            if let k = key, let rep = report {
                hiddenNodeKeys = Set(rep.allElements.map(\.nodeKey).filter { $0 != k })
                cameraCommand = (cameraCommand.id + 1, "zoomNode", k)
            }
        case "show-all":
            hiddenNodeKeys.removeAll()
        case "reset-view":
            resetAllViewerState()
        default: break
        }
    }
}

@main
struct BimwarpIOSDemoApp: App {
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

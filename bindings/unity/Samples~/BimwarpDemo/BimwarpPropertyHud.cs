// Bimwarp Unity Sample: Click-to-Pick Element Property Inspector HUD
using UnityEngine;

namespace Bimwarp.Unity.Samples
{
    public sealed class BimwarpPropertyHud : MonoBehaviour
    {
        public Camera pickCamera;
        private BimwarpElementRef _selected;
        private string _selectedPropsJson;
        private Vector2 _scroll;

        private void Update()
        {
            if (!Input.GetMouseButtonDown(0)) return;
            var cam = pickCamera != null ? pickCamera : Camera.main;
            if (cam == null) return;

            var ray = cam.ScreenPointToRay(Input.mousePosition);
            if (Physics.Raycast(ray, out var hit) && hit.collider.TryGetComponent<BimwarpElementRef>(out var elem))
            {
                _selected = elem;
                _selectedPropsJson = elem.loader != null ? elem.loader.GetElementPropertiesJson(elem.elementId) : null;
            }
        }

        private void OnGUI()
        {
            if (_selected == null) return;
            GUILayout.BeginArea(new Rect(16, 16, 360, 280), GUI.skin.box);
            GUILayout.Label($"Element #{_selected.elementId}: {_selected.elementName}");
            GUILayout.Label($"Category: {_selected.category}");
            _scroll = GUILayout.BeginScrollView(_scroll, GUILayout.Height(200));
            GUILayout.Label(string.IsNullOrEmpty(_selectedPropsJson) ? "(No property groups)" : _selectedPropsJson);
            GUILayout.EndScrollView();
            if (GUILayout.Button("Close")) _selected = null;
            GUILayout.EndArea();
        }
    }
}

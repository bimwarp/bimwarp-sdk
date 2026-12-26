using UnityEngine;
using Bimwarp.Unity;

namespace Bimwarp.Examples
{
    public class BimwarpLoaderBehaviour : MonoBehaviour
    {
        [Tooltip("Path to .rvt, .nwd, .ifc, .dwg, .step, or .bwpack model")]
        public string modelPath = "StreamingAssets/sample.rvt";

        private void Start()
        {
            uint abi = BimwarpNativePlugin.bw_sdk_abi_version();
            uint ver = BimwarpNativePlugin.bw_sdk_version();
            Debug.Log($"[Bimwarp Unity SDK] Loaded native plugin v{ver} (C-ABI v{abi}) for {modelPath}");
        }
    }
}

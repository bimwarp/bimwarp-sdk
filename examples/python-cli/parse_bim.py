"""Bimwarp SDK Python Sample: Convert BIM/CAD & Stream Zero-Copy Meshes."""
import os
import sys
from pathlib import Path

# Allow running directly from a cloned bimwarp-sdk repo
sys.path.insert(0, str(Path(__file__).resolve().parents[2] / "bindings" / "python"))

from bimwarp_sdk import BW_EXPORT_BWPACK, BW_EXPORT_GLB, BimwarpSdk


def main() -> None:
    if len(sys.argv) < 2:
        print("Usage: python3 parse_bim.py <model.rvt|nwd|ifc|dwg|step> [out_dir]")
        sys.exit(1)

    input_path = sys.argv[1]
    out_dir = sys.argv[2] if len(sys.argv) > 2 else "./out_bwpack"
    lib_path = os.environ.get("BIMWARP_LIB_PATH")

    sdk = BimwarpSdk(lib_path=lib_path)
    try:
        # 1. Zero-copy mesh streaming straight from Rust memory pointers
        mesh_count = 0
        total_verts = 0
        total_tris = 0

        def on_mesh(mesh) -> None:
            nonlocal mesh_count, total_verts, total_tris
            mesh_count += 1
            total_verts += mesh.vertex_count
            total_tris += mesh.index_count // 3

        sdk.stream_meshes(input_path, on_mesh)
        print(f"Streamed {mesh_count} meshes ({total_verts:,} vertices, {total_tris:,} triangles)")

        # 2. Convert to canonical .bwpack + search BIM properties
        sdk.convert_file(input_path, out_dir, export_format=BW_EXPORT_BWPACK)
        matches = sdk.search_package_props(out_dir, "Wall", limit=10)
        print(f"Found {len(matches)} elements matching 'Wall'")

        # 3. Export binary glTF 2.0 (.glb)
        sdk.convert_file(input_path, f"{out_dir}.glb", export_format=BW_EXPORT_GLB)
        print(f"Exported {out_dir}.glb")
    finally:
        sdk.close()


if __name__ == "__main__":
    main()

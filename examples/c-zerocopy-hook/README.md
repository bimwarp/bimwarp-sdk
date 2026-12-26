# C99 Zero-Copy Output Sink Hook Sample

Streams raw `float*` positions, normals, UVs, B-Rep edge polylines, `uint32_t*` triangle indices, PBR materials, and BIM properties directly into your custom engine or storage backend with zero intermediate files.

```bash
make BIMWARP_SDK="$HOME/.bimwarp-sdk"
BIMWARP_LICENSE_KEY="BWLIC-v2...." ./bimwarp_hook_demo ./sample.rvt
```

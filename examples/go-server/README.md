# Go Air-Gapped Conversion Worker (`cgo`)

```bash
export BIMWARP_LICENSE_KEY="BWLIC-v2...."
export CGO_LDFLAGS="-L$HOME/.bimwarp-sdk/lib -lbimwarp_sdk"
export DYLD_LIBRARY_PATH="$HOME/.bimwarp-sdk/lib" # Linux: LD_LIBRARY_PATH
go run . ./model.ifc ./model.glb
```

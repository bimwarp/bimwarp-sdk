// Bimwarp Commercial SDK — Go cgo Binding (`sdk/bindings/go/bimwarp.go`)
package bimwarp

/*
#cgo CFLAGS: -I../../include
#cgo LDFLAGS: -lbimwarp_sdk
#include "bimwarp.h"
#include <stdlib.h>
*/
import "C"
import (
	"fmt"
	"unsafe"
)

const (
	ExportBwPack       uint32 = C.BW_EXPORT_FORMAT_BWPACK
	ExportGlb          uint32 = C.BW_EXPORT_FORMAT_GLB
	ExportObj          uint32 = C.BW_EXPORT_FORMAT_OBJ
	ExportStl          uint32 = C.BW_EXPORT_FORMAT_STL
	ExportJsonManifest uint32 = C.BW_EXPORT_FORMAT_JSON_MANIFEST
)

type Session struct{ ptr *C.BwSession }

func NewSession(licenseKeyOrPath string, airGapped bool) (*Session, error) {
	var cfg C.BwSessionConfigV1
	cfg.struct_size = C.uint32_t(unsafe.Sizeof(cfg))
	cfg.abi_version = C.BW_SDK_ABI_VERSION
	if airGapped {
		cfg.strict_air_gapped = 1
	}
	var cKey *C.char
	if licenseKeyOrPath != "" {
		cKey = C.CString(licenseKeyOrPath)
		defer C.free(unsafe.Pointer(cKey))
		cfg.license_key_or_path_utf8 = cKey
	}
	var sess *C.BwSession
	if rc := C.bw_session_create(&cfg, &sess); rc != C.BW_STATUS_OK {
		return nil, fmt.Errorf("bw_session_create failed (%d)", int(rc))
	}
	return &Session{ptr: sess}, nil
}

func (s *Session) Close() {
	if s.ptr != nil {
		C.bw_session_destroy(s.ptr)
		s.ptr = nil
	}
}

func GenerateOfflineRequest() string {
	raw := C.bw_license_generate_request()
	defer C.bw_string_free(raw)
	return C.GoString(raw)
}

func (s *Session) ConvertFile(inputPath, outputPath string, exportFormat uint32) error {
	cIn := C.CString(inputPath)
	cOut := C.CString(outputPath)
	defer C.free(unsafe.Pointer(cIn))
	defer C.free(unsafe.Pointer(cOut))
	if rc := C.bw_convert_file(s.ptr, cIn, cOut, C.uint32_t(exportFormat)); rc != C.BW_STATUS_OK {
		return fmt.Errorf("bw_convert_file failed (%d)", int(rc))
	}
	return nil
}

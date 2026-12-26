/**
 * Bimwarp Native SDK — Borland C / Embarcadero C++Builder Compatibility Header.
 *
 * Designed for BCC32 / BCC32C / BCC64 / RAD Studio VCL & FireMonkey desktop CAD apps:
 * - Enforces explicit 8-byte packing (`#pragma pack(push, 8)`) matching the Rust C-ABI.
 * - Explicitly declares `__cdecl` calling convention for OMF/COFF import libraries
 *   generated via `implib -a bimwarp_sdk_borland.lib bimwarp_sdk.dll`.
 */
#ifndef BIMWARP_BORLAND_H
#define BIMWARP_BORLAND_H

#if defined(__BORLANDC__) || defined(__CODEGEARC__)
  #pragma pack(push, 8)
  #define BW_CALL __cdecl
  #ifndef BW_API
    #define BW_API __declspec(dllimport) BW_CALL
  #endif
#else
  #define BW_CALL
#endif

#include "../../include/bimwarp.h"

#if defined(__BORLANDC__) || defined(__CODEGEARC__)
  #pragma pack(pop)
#endif

/*
 * Example (C++Builder VCL):
 *   static int32_t __cdecl OnProgress(void* ud, const BwProgressEventV1* ev) {
 *       TProgressBar* bar = static_cast<TProgressBar*>(ud);
 *       bar->Position = static_cast<int>(ev->progress_0_to_1 * 100.0f);
 *       return BW_STATUS_OK; // Return non-zero to cancel conversion
 *   }
 *
 *   BwSession* sess = NULL;
 *   bw_session_create(&cfg, &sess);
 *   bw_session_set_locale(sess, "vi", "custom_i18n.json", "C:\\ProgramData\\Bimwarp\\cache");
 *   bw_convert_file_with_progress(sess, "bridge.rvt", "out.bwpack", 0, OnProgress, ProgressBar1);
 */

#endif /* BIMWARP_BORLAND_H */

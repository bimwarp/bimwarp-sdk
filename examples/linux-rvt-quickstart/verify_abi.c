/*
 * Minimal C99 ABI verification for Bimwarp Commercial SDK on Linux x86_64.
 * Proves include/bimwarp.h compiles cleanly under strict C99 flags and links
 * dynamically against libbimwarp_sdk.so with zero external dependencies.
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "bimwarp.h"

int main(void) {
    uint32_t ver = bw_sdk_version();
    uint32_t abi = bw_sdk_abi_version();
    uint32_t build = bw_sdk_build_number();

    if (abi != BW_SDK_ABI_VERSION) {
        fprintf(stderr, "Unexpected ABI version: %u (expected %u)\n", abi, BW_SDK_ABI_VERSION);
        return 1;
    }

    BwSessionConfigV1 cfg;
    memset(&cfg, 0, sizeof(cfg));
    cfg.struct_size = (uint32_t)sizeof(BwSessionConfigV1);
    cfg.abi_version = BW_SDK_ABI_VERSION;
    cfg.strict_air_gapped = 1u;

    BwSession* session = NULL;
    int32_t rc = bw_session_create(&cfg, &session);
    if (rc != BW_STATUS_OK || session == NULL) {
        fprintf(stderr, "bw_session_create failed with status %d\n", rc);
        return 1;
    }

    BwLicenseInfoV1 info;
    memset(&info, 0, sizeof(info));
    info.struct_size = (uint32_t)sizeof(BwLicenseInfoV1);
    info.abi_version = BW_SDK_ABI_VERSION;
    rc = bw_session_license_info(session, &info);
    if (rc != BW_STATUS_OK && rc != BW_STATUS_LICENSE_REQUIRED) {
        fprintf(stderr, "bw_session_license_info returned unexpected status %d\n", rc);
        bw_session_destroy(session);
        return 1;
    }

    printf(
        "C99 ABI OK: version=%u.%u.%u build=%u abi=%u license_rc=%d permitted=%u\n",
        (ver >> 16) & 0xFFu,
        (ver >> 8) & 0xFFu,
        ver & 0xFFu,
        build,
        abi,
        rc,
        info.permitted
    );

    bw_session_destroy(session);
    return 0;
}

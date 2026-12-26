/* Bimwarp C99 Sample: Zero-Copy Output Sink Hook (`BwOutputSinkV1`). */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "bimwarp.h"

typedef struct Stats {
    uint64_t meshes;
    uint64_t vertices;
    uint64_t triangles;
    uint64_t instances;
    uint64_t materials;
} Stats;

static int32_t on_doc_begin(void* ud, const BwDocInfoV1* info) {
    (void)ud;
    printf("Format: %s (%s) | Elements: %u | Sheets 2D: %u\n",
           info->format_id_utf8, info->detected_version_utf8,
           info->element_count, info->sheet_2d_count);
    return 0;
}

static int32_t on_material(void* ud, const BwMaterialViewV1* mat) {
    ((Stats*)ud)->materials++;
    (void)mat;
    return 0;
}

static int32_t on_mesh(void* ud, const BwMeshViewV1* mesh) {
    Stats* st = (Stats*)ud;
    st->meshes++;
    st->vertices += mesh->vertex_count;
    st->triangles += mesh->index_count / 3;
    return 0;
}

static int32_t on_instance(void* ud, const BwInstanceViewV1* inst) {
    ((Stats*)ud)->instances++;
    (void)inst;
    return 0;
}

int main(int argc, char** argv) {
    if (argc < 2) {
        fprintf(stderr, "Usage: %s <model.rvt|nwd|ifc|dwg|step>\n", argv[0]);
        return 1;
    }

    BwSessionConfigV1 cfg;
    memset(&cfg, 0, sizeof(cfg));
    cfg.struct_size = (uint32_t)sizeof(cfg);
    cfg.abi_version = BW_SDK_ABI_VERSION;
    cfg.strict_air_gapped = 1;
    cfg.license_key_or_path_utf8 = getenv("BIMWARP_LICENSE_KEY");

    BwSession* session = NULL;
    int32_t rc = bw_session_create(&cfg, &session);
    if (rc != BW_STATUS_OK) {
        fprintf(stderr, "bw_session_create failed (%d)\n", rc);
        return 2;
    }

    Stats stats;
    memset(&stats, 0, sizeof(stats));

    BwOutputSinkV1 sink;
    memset(&sink, 0, sizeof(sink));
    sink.struct_size = (uint32_t)sizeof(sink);
    sink.abi_version = BW_SDK_ABI_VERSION;
    sink.user_data = &stats;
    sink.on_document_begin = on_doc_begin;
    sink.on_material = on_material;
    sink.on_geometry_chunk = on_mesh;
    sink.on_instance = on_instance;

    rc = bw_convert_with_sink(session, argv[1], &sink);
    bw_session_destroy(session);

    if (rc != BW_STATUS_OK) {
        fprintf(stderr, "bw_convert_with_sink failed (%d)\n", rc);
        return 3;
    }

    printf("Streamed %llu meshes, %llu vertices, %llu triangles, %llu instances, %llu materials\n",
           (unsigned long long)stats.meshes, (unsigned long long)stats.vertices,
           (unsigned long long)stats.triangles, (unsigned long long)stats.instances,
           (unsigned long long)stats.materials);
    return 0;
}

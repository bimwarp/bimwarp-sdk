// Bimwarp Commercial SDK — Header-Only C++17 RAII Wrapper (`sdk/include/bimwarp.hpp`)
#pragma once

#include "bimwarp.h"
#include <stdexcept>
#include <string>
#include <vector>

namespace bimwarp {

class OutputSink {
public:
    virtual ~OutputSink() = default;
    virtual int32_t onDocumentBegin(const BwDocInfoV1&) { return BW_STATUS_OK; }
    virtual int32_t onMaterial(const BwMaterialViewV1&) { return BW_STATUS_OK; }
    virtual int32_t onGeometryChunk(const BwMeshViewV1&) { return BW_STATUS_OK; }
    virtual int32_t onInstance(const BwInstanceViewV1&) { return BW_STATUS_OK; }
    virtual int32_t onSheet2D(const BwSheet2DViewV1&) { return BW_STATUS_OK; }
    virtual int32_t onElementProperties(const BwElementPropsViewV1&) { return BW_STATUS_OK; }
    virtual int32_t onProgress(float, const char*) { return BW_STATUS_OK; }
    virtual int32_t onDocumentEnd() { return BW_STATUS_OK; }
};

class Session {
public:
    explicit Session(const std::string& licenseKeyOrPath = "", bool strictAirGapped = false,
                     const std::string& stateDir = "") {
        BwSessionConfigV1 cfg{};
        cfg.struct_size = sizeof(BwSessionConfigV1);
        cfg.abi_version = BW_SDK_ABI_VERSION;
        cfg.strict_air_gapped = strictAirGapped ? 1u : 0u;
        cfg.state_dir_utf8 = stateDir.empty() ? nullptr : stateDir.c_str();
        cfg.license_key_or_path_utf8 = licenseKeyOrPath.empty() ? nullptr : licenseKeyOrPath.c_str();
        int32_t rc = bw_session_create(&cfg, &handle_);
        if (rc != BW_STATUS_OK) {
            throw std::runtime_error("bw_session_create failed with code " + std::to_string(rc));
        }
    }

    ~Session() { bw_session_destroy(handle_); }
    Session(const Session&) = delete;
    Session& operator=(const Session&) = delete;

    static std::string generateOfflineRequest() {
        char* raw = bw_license_generate_request();
        std::string out = raw ? raw : "";
        bw_string_free(raw);
        return out;
    }

    int32_t convertFile(const std::string& inputPath, const std::string& outputPath,
                        uint32_t format = BW_EXPORT_FORMAT_BWPACK) const {
        return bw_convert_file(handle_, inputPath.c_str(), outputPath.c_str(), format);
    }

    int32_t convertWithSink(const std::string& inputPath, OutputSink& sink) const {
        BwOutputSinkV1 vtable{};
        vtable.struct_size = sizeof(BwOutputSinkV1);
        vtable.abi_version = BW_SDK_ABI_VERSION;
        vtable.user_data = &sink;
        vtable.on_document_begin = [](void* u, const BwDocInfoV1* i) { return static_cast<OutputSink*>(u)->onDocumentBegin(*i); };
        vtable.on_material = [](void* u, const BwMaterialViewV1* m) { return static_cast<OutputSink*>(u)->onMaterial(*m); };
        vtable.on_geometry_chunk = [](void* u, const BwMeshViewV1* g) { return static_cast<OutputSink*>(u)->onGeometryChunk(*g); };
        vtable.on_instance = [](void* u, const BwInstanceViewV1* i) { return static_cast<OutputSink*>(u)->onInstance(*i); };
        vtable.on_sheet_2d = [](void* u, const BwSheet2DViewV1* s) { return static_cast<OutputSink*>(u)->onSheet2D(*s); };
        vtable.on_element_properties = [](void* u, const BwElementPropsViewV1* p) { return static_cast<OutputSink*>(u)->onElementProperties(*p); };
        vtable.on_progress = [](void* u, float r, const char* s) { return static_cast<OutputSink*>(u)->onProgress(r, s); };
        vtable.on_document_end = [](void* u) { return static_cast<OutputSink*>(u)->onDocumentEnd(); };
        return bw_convert_with_sink(handle_, inputPath.c_str(), &vtable);
    }

private:
    BwSession* handle_{nullptr};
};

class PackageReader {
public:
    explicit PackageReader(const std::string& pkgDir) {
        int32_t rc = bw_pkg_open(pkgDir.c_str(), &reader_);
        if (rc != BW_STATUS_OK) {
            throw std::runtime_error("bw_pkg_open failed with code " + std::to_string(rc));
        }
    }
    ~PackageReader() { bw_pkg_close(reader_); }

    BwPackageStatsV1 stats() const {
        BwPackageStatsV1 st{};
        bw_pkg_get_stats(reader_, &st);
        return st;
    }

    std::vector<uint32_t> queryAabb(const BwAabb3& box, uint32_t maxOut = 4096) const {
        std::vector<uint32_t> out(maxOut);
        uint32_t written = 0;
        bw_pkg_query_aabb(reader_, &box, out.data(), maxOut, &written);
        out.resize(written);
        return out;
    }

    std::string searchPropertiesJson(const std::string& query, uint32_t limit = 50) const {
        char* raw = bw_pkg_search_props_json(reader_, query.c_str(), limit);
        std::string res = raw ? raw : "[]";
        bw_string_free(raw);
        return res;
    }

private:
    BwPackageReader* reader_{nullptr};
};

} // namespace bimwarp

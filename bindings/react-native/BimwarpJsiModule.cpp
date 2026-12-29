/**
 * Bimwarp Native SDK — React Native Zero-Copy JSI Direct-Call Implementation.
 *
 * Zero JSON serialization: uses `jsi::MutableBuffer` + `jsi::ArrayBuffer` to hand
 * Hermes / JSI typed arrays directly to Three.js / Filament / Skia / Metal / Vulkan renderers.
 */
#include "BimwarpJsiModule.h"

#include <cstring>
#include <vector>

namespace bimwarp::rn {

using namespace facebook::jsi;

namespace {

/// Read-only zero-copy buffer view over an aligned mesh slice during `on_geometry_chunk`.
class BorrowedSliceBuffer final : public MutableBuffer {
public:
    BorrowedSliceBuffer(const void* data, size_t bytes) : data_(data), bytes_(bytes) {}
    size_t size() const override { return bytes_; }
    uint8_t* data() override { return const_cast<uint8_t*>(static_cast<const uint8_t*>(data_)); }
private:
    const void* data_;
    size_t bytes_;
};

struct ProgressBridgeCtx {
    Runtime* rt;
    Function* jsCb;
};

int32_t jsiProgressTrampoline(void* ud, const BwProgressEventV1* ev) {
    auto* ctx = static_cast<ProgressBridgeCtx*>(ud);
    if (!ctx || !ctx->rt || !ctx->jsCb || !ev) return BW_STATUS_OK;
    Runtime& rt = *ctx->rt;
    Object obj(rt);
    obj.setProperty(rt, "stage", static_cast<double>(ev->stage));
    obj.setProperty(rt, "progress", static_cast<double>(ev->progress_0_to_1));
    obj.setProperty(rt, "currentItem", static_cast<double>(ev->current_item));
    obj.setProperty(rt, "totalItems", static_cast<double>(ev->total_items));
    obj.setProperty(rt, "status", String::createFromUtf8(rt, ev->status_utf8 ? ev->status_utf8 : ""));
    obj.setProperty(rt, "locale", String::createFromUtf8(rt, ev->locale_utf8 ? ev->locale_utf8 : "en"));
    Value ret = ctx->jsCb->call(rt, obj);
    if (ret.isBool() && !ret.getBool()) {
        return BW_STATUS_CALLBACK_ABORTED;
    }
    return BW_STATUS_OK;
}

struct MeshHookCtx {
    Runtime* rt;
    Function* onMesh;
};

int32_t jsiMeshTrampoline(void* ud, const BwMeshViewV1* mesh) {
    auto* ctx = static_cast<MeshHookCtx*>(ud);
    if (!ctx || !ctx->rt || !ctx->onMesh || !mesh) return BW_STATUS_OK;
    Runtime& rt = *ctx->rt;

    // Zero-copy ArrayBuffer views directly over Rust-owned aligned memory
    auto posBuf = std::make_shared<BorrowedSliceBuffer>(
        mesh->positions_ptr, static_cast<size_t>(mesh->vertex_count) * 3 * sizeof(float));
    auto idxBuf = std::make_shared<BorrowedSliceBuffer>(
        mesh->indices_ptr, static_cast<size_t>(mesh->index_count) * sizeof(uint32_t));

    Object jsMesh(rt);
    jsMesh.setProperty(rt, "geometryId", static_cast<double>(mesh->geometry_id));
    jsMesh.setProperty(rt, "vertexCount", static_cast<double>(mesh->vertex_count));
    jsMesh.setProperty(rt, "indexCount", static_cast<double>(mesh->index_count));
    jsMesh.setProperty(rt, "positionsBuffer", ArrayBuffer(rt, posBuf));
    jsMesh.setProperty(rt, "indicesBuffer", ArrayBuffer(rt, idxBuf));

    Value ret = ctx->onMesh->call(rt, jsMesh);
    return (ret.isBool() && !ret.getBool()) ? BW_STATUS_CALLBACK_ABORTED : BW_STATUS_OK;
}

} // namespace

BimwarpJsiHostObject::BimwarpJsiHostObject(const std::string& licensePath,
                                           const std::string& stateDir,
                                           bool airGapped) {
    BwSessionConfigV1 cfg{};
    cfg.struct_size = sizeof(BwSessionConfigV1);
    cfg.abi_version = BW_SDK_ABI_VERSION;
    cfg.max_threads = 0;
    cfg.strict_air_gapped = airGapped ? 1 : 0;
    cfg.state_dir_utf8 = stateDir.empty() ? nullptr : stateDir.c_str();
    cfg.license_key_or_path_utf8 = licensePath.empty() ? nullptr : licensePath.c_str();
    bw_session_create(&cfg, &session_);
}

BimwarpJsiHostObject::~BimwarpJsiHostObject() {
    if (session_) {
        bw_session_destroy(session_);
        session_ = nullptr;
    }
}

std::vector<PropNameID> BimwarpJsiHostObject::getPropertyNames(Runtime& rt) {
    return PropNameID::names(
        rt, "abiVersion", "setLocale", "generateOfflineRequest",
        "convertFile", "streamMeshesZeroCopy", "checkUpgradeEntitlement");
}

Value BimwarpJsiHostObject::get(Runtime& rt, const PropNameID& name) {
    const std::string key = name.utf8(rt);

    if (key == "abiVersion") {
        return static_cast<double>(bw_sdk_abi_version());
    }

    if (key == "generateOfflineRequest") {
        return Function::createFromHostFunction(
            rt, name, 0, [](Runtime& r, const Value&, const Value*, size_t) -> Value {
                char* raw = bw_license_generate_request();
                std::string out = raw ? raw : "";
                bw_string_free(raw);
                return String::createFromUtf8(r, out);
            });
    }

    if (key == "setLocale") {
        return Function::createFromHostFunction(
            rt, name, 3, [this](Runtime& r, const Value&, const Value* args, size_t count) -> Value {
                std::string locale = count > 0 && args[0].isString() ? args[0].asString(r).utf8(r) : "en";
                std::string jsonPath = count > 1 && args[1].isString() ? args[1].asString(r).utf8(r) : "";
                std::string cacheDir = count > 2 && args[2].isString() ? args[2].asString(r).utf8(r) : "";
                int32_t rc = bw_session_set_locale(
                    session_,
                    locale.c_str(),
                    jsonPath.empty() ? nullptr : jsonPath.c_str(),
                    cacheDir.empty() ? nullptr : cacheDir.c_str());
                return static_cast<double>(rc);
            });
    }

    if (key == "convertFile") {
        return Function::createFromHostFunction(
            rt, name, 4, [this](Runtime& r, const Value&, const Value* args, size_t count) -> Value {
                if (count < 3) return static_cast<double>(BW_STATUS_INVALID_ARG);
                std::string inPath = args[0].asString(r).utf8(r);
                std::string outPath = args[1].asString(r).utf8(r);
                uint32_t fmt = static_cast<uint32_t>(args[2].asNumber());
                if (count >= 4 && args[3].isObject() && args[3].asObject(r).isFunction(r)) {
                    Function cb = args[3].asObject(r).asFunction(r);
                    ProgressBridgeCtx ctx{&r, &cb};
                    return static_cast<double>(bw_convert_file_with_progress(
                        session_, inPath.c_str(), outPath.c_str(), fmt, jsiProgressTrampoline, &ctx));
                }
                return static_cast<double>(bw_convert_file(session_, inPath.c_str(), outPath.c_str(), fmt));
            });
    }

    if (key == "streamMeshesZeroCopy") {
        return Function::createFromHostFunction(
            rt, name, 2, [this](Runtime& r, const Value&, const Value* args, size_t count) -> Value {
                if (count < 2 || !args[1].isObject() || !args[1].asObject(r).isFunction(r)) {
                    return static_cast<double>(BW_STATUS_INVALID_ARG);
                }
                std::string inPath = args[0].asString(r).utf8(r);
                Function onMesh = args[1].asObject(r).asFunction(r);
                MeshHookCtx ctx{&r, &onMesh};
                BwOutputSinkV1 sink{};
                sink.struct_size = sizeof(BwOutputSinkV1);
                sink.abi_version = BW_SDK_ABI_VERSION;
                sink.user_data = &ctx;
                sink.on_geometry_chunk = jsiMeshTrampoline;
                return static_cast<double>(bw_convert_with_sink(session_, inPath.c_str(), &sink));
            });
    }

    if (key == "checkUpgradeEntitlement") {
        return Function::createFromHostFunction(
            rt, name, 1, [this](Runtime&, const Value&, const Value* args, size_t count) -> Value {
                int64_t ts = count > 0 && args[0].isNumber() ? static_cast<int64_t>(args[0].asNumber()) : 0;
                return static_cast<double>(bw_license_check_upgrade(session_, ts));
            });
    }

    return Value::undefined();
}

void installBimwarpJsi(Runtime& runtime,
                       const std::string& licensePath,
                       const std::string& stateDir,
                       bool airGapped) {
    auto hostObj = std::make_shared<BimwarpJsiHostObject>(licensePath, stateDir, airGapped);
    runtime.global().setProperty(
        runtime, "__BimwarpJSI", Object::createFromHostObject(runtime, std::move(hostObj)));
}

} // namespace bimwarp::rn

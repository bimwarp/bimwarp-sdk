/**
 * Bimwarp Native SDK — React Native Zero-Copy JSI Direct-Call C++ Module Header.
 *
 * Bypasses the legacy React Native JSON Bridge completely:
 * - Exposes a `facebook::jsi::HostObject` directly on `global.__BimwarpJSI`.
 * - Streams decoded mesh vertices (`Float32Array`) and indices (`Uint32Array`) via zero-copy
 *   `jsi::ArrayBuffer` views backed directly by Rust C-ABI pointers (`BwMeshViewV1`).
 * - Delivers localized O(1) progress events synchronously/on worklet threads with zero JSON overhead.
 */
#pragma once

#include <jsi/jsi.h>
#include <memory>
#include <string>

#include "../../include/bimwarp.h"

namespace bimwarp::rn {

class BimwarpJsiHostObject : public facebook::jsi::HostObject {
public:
    explicit BimwarpJsiHostObject(const std::string& licensePath,
                                  const std::string& stateDir,
                                  bool airGapped);
    ~BimwarpJsiHostObject() override;

    facebook::jsi::Value get(facebook::jsi::Runtime& rt,
                             const facebook::jsi::PropNameID& name) override;
    std::vector<facebook::jsi::PropNameID> getPropertyNames(facebook::jsi::Runtime& rt) override;

private:
    BwSession* session_{nullptr};
};

/// Installs `global.__BimwarpJSI` onto the active Hermes / JSI runtime (call from TurboModule).
void installBimwarpJsi(facebook::jsi::Runtime& runtime,
                       const std::string& licensePath,
                       const std::string& stateDir,
                       bool airGapped);

} // namespace bimwarp::rn

# Bimwarp Third-Party Open-Source Software Notices & Attributions

Copyright (c) 2026-present Bimwarp. All rights reserved.

Bimwarp (Bimwarp SDK, Bimwarp Web Viewer, and Bwarp Native Viewer) is built on original clean-room
Rust & TypeScript code together with permissively licensed open-source components listed below.

## Copyleft & License Compliance Summary
- **0 GPL / 0 AGPL / 0 SSPL runtime dependencies** across all Rust crates and Web bundles.
- Dual/triple-licensed crates (`MIT OR Apache-2.0 OR LGPL-2.1-or-later`, e.g. `r-efi`) are used strictly under their permissive **MIT / Apache-2.0** election.
- `lightningcss` (MPL-2.0) is used strictly as a build-time CSS compiler during frontend bundling and is NOT redistributed inside Bimwarp SDK binaries or runtime bundles.
- **Bwarp Native Desktop Viewer (`473` audited Rust crates, 0 GPL / 0 AGPL / 0 MPL-2.0 / 0 pure LGPL):**
  - Longbridge NSH UI Framework (`nsh-core`, `nsh-base`, `nsh-gpu`, `nsh-engine`, `nsh-macros`, `nsh-platform-*` v0.11.0): `Apache-2.0` (NOTICE preserved).
  - `wgpu` 30 & `naga`: `MIT OR Apache-2.0`.
  - `ring`: `ISC / OpenSSL-style` (copyright notice preserved).
  - `webpki-roots`: `CDLA-Permissive-2.0` (attribution preserved).
  - Native OS frameworks: Apple Metal, AppKit, CoreText (no third-party commercial or GPL fonts bundled).
- **Fonts (Web):** Inter (SIL Open Font License 1.1) and JetBrains Mono (SIL Open Font License 1.1).
- **SQLite:** Public Domain (embedded via `rusqlite` / `libsqlite3-sys`, MIT).
- **Web Runtime:** 100% permissive MIT / Apache-2.0 / ISC / BSD dependencies (zero proprietary animation runtimes).

## Rust Runtime & Server Dependencies (287 crates)

| Crate | Version | License |
| :--- | :--- | :--- |
| `adler2` | `2.0.1` | 0BSD OR MIT OR Apache-2.0 |
| `aead` | `0.5.2` | MIT OR Apache-2.0 |
| `aes` | `0.8.4` | MIT OR Apache-2.0 |
| `aes-gcm` | `0.10.3` | Apache-2.0 OR MIT |
| `ahash` | `0.8.17` | MIT OR Apache-2.0 |
| `aho-corasick` | `1.1.5` | Unlicense OR MIT |
| `android_system_properties` | `0.1.7` | MIT OR Apache-2.0 |
| `anstream` | `1.0.1` | MIT OR Apache-2.0 |
| `anstyle` | `1.0.15` | MIT OR Apache-2.0 |
| `anstyle-parse` | `1.0.1` | MIT OR Apache-2.0 |
| `anstyle-query` | `1.1.6` | MIT OR Apache-2.0 |
| `anstyle-wincon` | `3.0.12` | MIT OR Apache-2.0 |
| `arrayvec` | `0.7.9` | MIT OR Apache-2.0 |
| `async-compression` | `0.4.54` | MIT OR Apache-2.0 |
| `async-trait` | `0.1.92` | MIT OR Apache-2.0 |
| `atomic-waker` | `1.1.2` | Apache-2.0 OR MIT |
| `autocfg` | `1.5.2` | Apache-2.0 OR MIT |
| `axum` | `0.8.9` | MIT |
| `axum-core` | `0.5.6` | MIT |
| `axum-macros` | `0.5.1` | MIT |
| `base16ct` | `0.2.0` | Apache-2.0 OR MIT |
| `base64` | `0.23.1` | MIT OR Apache-2.0 |
| `base64ct` | `1.8.3` | Apache-2.0 OR MIT |
| `bitflags` | `2.13.2` | MIT OR Apache-2.0 |
| `blake3` | `1.8.9` | CC0-1.0 OR Apache-2.0 OR Apache-2.0 WITH LLVM-exception |
| `block-buffer` | `0.10.4` | MIT OR Apache-2.0 |
| `bumpalo` | `3.20.4` | MIT OR Apache-2.0 |
| `bytemuck` | `1.25.2` | Zlib OR Apache-2.0 OR MIT |
| `byteorder-lite` | `0.1.0` | Unlicense OR MIT |
| `bytes` | `1.12.2` | MIT |
| `cc` | `1.14.0` | MIT OR Apache-2.0 |
| `cfg-if` | `1.0.5` | MIT OR Apache-2.0 |
| `cfg_aliases` | `0.2.2` | MIT |
| `chacha20` | `0.10.2` | MIT OR Apache-2.0 |
| `chrono` | `0.4.46` | MIT OR Apache-2.0 |
| `cipher` | `0.4.4` | MIT OR Apache-2.0 |
| `clap` | `4.6.10` | MIT OR Apache-2.0 |
| `clap_builder` | `4.6.10` | MIT OR Apache-2.0 |
| `clap_derive` | `4.6.9` | MIT OR Apache-2.0 |
| `clap_lex` | `1.1.2` | MIT OR Apache-2.0 |
| `colorchoice` | `1.0.6` | MIT OR Apache-2.0 |
| `compression-codecs` | `0.4.49` | MIT OR Apache-2.0 |
| `compression-core` | `0.4.34` | MIT OR Apache-2.0 |
| `const-oid` | `0.9.6` | Apache-2.0 OR MIT |
| `constant_time_eq` | `0.6.2` | CC0-1.0 OR MIT-0 OR Apache-2.0 |
| `core-foundation-sys` | `0.8.7` | MIT OR Apache-2.0 |
| `cpufeatures` | `0.3.2` | MIT OR Apache-2.0 |
| `crc32fast` | `1.5.6` | MIT OR Apache-2.0 |
| `crossbeam-deque` | `0.8.8` | MIT OR Apache-2.0 |
| `crossbeam-epoch` | `0.9.21` | MIT OR Apache-2.0 |
| `crossbeam-utils` | `0.8.23` | MIT OR Apache-2.0 |
| `crypto-bigint` | `0.5.5` | Apache-2.0 OR MIT |
| `crypto-common` | `0.1.7` | MIT OR Apache-2.0 |
| `ctr` | `0.9.2` | MIT OR Apache-2.0 |
| `curve25519-dalek` | `4.1.3` | BSD-3-Clause |
| `curve25519-dalek-derive` | `0.1.1` | MIT/Apache-2.0 |
| `data-encoding` | `2.11.1` | MIT |
| `der` | `0.7.10` | Apache-2.0 OR MIT |
| `digest` | `0.10.7` | MIT OR Apache-2.0 |
| `displaydoc` | `0.2.7` | MIT OR Apache-2.0 |
| `ecdsa` | `0.16.9` | Apache-2.0 OR MIT |
| `ed25519` | `2.2.3` | Apache-2.0 OR MIT |
| `ed25519-dalek` | `2.2.0` | BSD-3-Clause |
| `either` | `1.19.0` | MIT OR Apache-2.0 |
| `elliptic-curve` | `0.13.8` | Apache-2.0 OR MIT |
| `equivalent` | `1.0.3` | Apache-2.0 OR MIT |
| `errno` | `0.3.15` | MIT OR Apache-2.0 |
| `fallible-iterator` | `0.3.0` | MIT/Apache-2.0 |
| `fallible-streaming-iterator` | `0.1.9` | MIT/Apache-2.0 |
| `fastrand` | `2.5.0` | Apache-2.0 OR MIT |
| `fdeflate` | `0.3.7` | MIT OR Apache-2.0 |
| `ff` | `0.13.1` | MIT/Apache-2.0 |
| `fiat-crypto` | `0.2.9` | MIT OR Apache-2.0 OR BSD-1-Clause |
| `find-msvc-tools` | `0.1.18` | MIT OR Apache-2.0 |
| `flate2` | `1.1.11` | MIT OR Apache-2.0 |
| `fnv` | `1.0.7` | Apache-2.0 / MIT |
| `form_urlencoded` | `1.2.3` | MIT OR Apache-2.0 |
| `futures-channel` | `0.3.34` | MIT OR Apache-2.0 |
| `futures-core` | `0.3.34` | MIT OR Apache-2.0 |
| `futures-macro` | `0.3.34` | MIT OR Apache-2.0 |
| `futures-sink` | `0.3.34` | MIT OR Apache-2.0 |
| `futures-task` | `0.3.34` | MIT OR Apache-2.0 |
| `futures-util` | `0.3.34` | MIT OR Apache-2.0 |
| `generic-array` | `0.14.7` | MIT |
| `getrandom` | `0.4.4` | MIT OR Apache-2.0 |
| `ghash` | `0.5.1` | Apache-2.0 OR MIT |
| `group` | `0.13.0` | MIT/Apache-2.0 |
| `h2` | `0.4.21` | MIT |
| `hashbrown` | `0.17.2` | MIT OR Apache-2.0 |
| `hashlink` | `0.9.1` | MIT OR Apache-2.0 |
| `heck` | `0.5.0` | MIT OR Apache-2.0 |
| `hmac` | `0.12.1` | MIT OR Apache-2.0 |
| `http` | `1.6.0` | MIT OR Apache-2.0 |
| `http-body` | `1.1.0` | MIT |
| `http-body-util` | `0.1.5` | MIT |
| `httparse` | `1.10.1` | MIT OR Apache-2.0 |
| `httpdate` | `1.0.4` | MIT OR Apache-2.0 |
| `hyper` | `1.13.1` | MIT |
| `hyper-rustls` | `0.27.11` | Apache-2.0 OR ISC OR MIT |
| `hyper-util` | `0.1.22` | MIT |
| `iana-time-zone` | `0.1.65` | MIT OR Apache-2.0 |
| `iana-time-zone-haiku` | `0.1.2` | MIT OR Apache-2.0 |
| `icu_collections` | `2.4.0` | Unicode-3.0 |
| `icu_locale_core` | `2.4.0` | Unicode-3.0 |
| `icu_normalizer` | `2.4.0` | Unicode-3.0 |
| `icu_normalizer_data` | `2.4.0` | Unicode-3.0 |
| `icu_properties` | `2.4.0` | Unicode-3.0 |
| `icu_properties_data` | `2.4.0` | Unicode-3.0 |
| `icu_provider` | `2.4.0` | Unicode-3.0 |
| `idna` | `1.1.0` | MIT OR Apache-2.0 |
| `idna_adapter` | `1.2.2` | Apache-2.0 OR MIT |
| `image` | `0.25.10` | MIT OR Apache-2.0 |
| `indexmap` | `2.15.0` | Apache-2.0 OR MIT |
| `inout` | `0.1.4` | MIT OR Apache-2.0 |
| `ipnet` | `2.12.3` | MIT OR Apache-2.0 |
| `is_terminal_polyfill` | `1.70.2` | MIT OR Apache-2.0 |
| `itoa` | `1.0.19` | MIT OR Apache-2.0 |
| `js-sys` | `0.3.107` | MIT OR Apache-2.0 |
| `lazy_static` | `1.5.1` | MIT OR Apache-2.0 |
| `libc` | `0.2.191` | MIT OR Apache-2.0 |
| `libsqlite3-sys` | `0.30.1` | MIT |
| `linux-raw-sys` | `0.12.1` | Apache-2.0 WITH LLVM-exception OR Apache-2.0 OR MIT |
| `litemap` | `0.8.3` | Unicode-3.0 |
| `log` | `0.4.35` | MIT OR Apache-2.0 |
| `lru-slab` | `0.1.3` | MIT OR Apache-2.0 OR Zlib |
| `lz4_flex` | `0.11.7` | MIT |
| `matchers` | `0.2.0` | MIT |
| `matchit` | `0.8.4` | MIT AND BSD-3-Clause |
| `memchr` | `2.8.4` | Unlicense OR MIT |
| `memmap2` | `0.9.12` | MIT OR Apache-2.0 |
| `mime` | `0.3.18` | MIT OR Apache-2.0 |
| `mime_guess` | `2.0.5` | MIT |
| `miniz_oxide` | `0.9.1` | MIT OR Zlib OR Apache-2.0 |
| `mio` | `1.2.6` | MIT |
| `moxcms` | `0.8.2` | BSD-3-Clause OR Apache-2.0 |
| `nu-ansi-term` | `0.50.3` | MIT |
| `num-traits` | `0.2.19` | MIT OR Apache-2.0 |
| `once_cell` | `1.21.4` | MIT OR Apache-2.0 |
| `once_cell_polyfill` | `1.70.2` | MIT OR Apache-2.0 |
| `opaque-debug` | `0.3.1` | MIT OR Apache-2.0 |
| `p256` | `0.13.2` | Apache-2.0 OR MIT |
| `password-hash` | `0.5.0` | MIT OR Apache-2.0 |
| `pbkdf2` | `0.12.2` | MIT OR Apache-2.0 |
| `pem-rfc7468` | `0.7.0` | Apache-2.0 OR MIT |
| `percent-encoding` | `2.3.2` | MIT OR Apache-2.0 |
| `pin-project-lite` | `0.2.19` | Apache-2.0 OR MIT |
| `pkcs8` | `0.10.2` | Apache-2.0 OR MIT |
| `pkg-config` | `0.3.34` | MIT OR Apache-2.0 |
| `png` | `0.18.1` | MIT OR Apache-2.0 |
| `polyval` | `0.6.2` | Apache-2.0 OR MIT |
| `potential_utf` | `0.1.6` | Unicode-3.0 |
| `ppv-lite86` | `0.2.21` | MIT OR Apache-2.0 |
| `primeorder` | `0.13.6` | Apache-2.0 OR MIT |
| `proc-macro2` | `1.0.107` | MIT OR Apache-2.0 |
| `pxfm` | `0.2.3` | BSD-3-Clause OR Apache-2.0 |
| `quinn` | `0.11.12` | MIT OR Apache-2.0 |
| `quinn-proto` | `0.11.19` | MIT OR Apache-2.0 |
| `quinn-udp` | `0.5.16` | MIT OR Apache-2.0 |
| `quote` | `1.0.47` | MIT OR Apache-2.0 |
| `r-efi` | `7.2.0` | MIT OR Apache-2.0 OR LGPL-2.1-or-later (Bimwarp elects MIT / Apache-2.0) |
| `rand` | `0.10.5` | MIT OR Apache-2.0 |
| `rand_chacha` | `0.9.0` | MIT OR Apache-2.0 |
| `rand_core` | `0.10.1` | MIT OR Apache-2.0 |
| `rand_pcg` | `0.10.3` | MIT OR Apache-2.0 |
| `rayon` | `1.12.0` | MIT OR Apache-2.0 |
| `rayon-core` | `1.13.0` | MIT OR Apache-2.0 |
| `regex-automata` | `0.4.19` | MIT OR Apache-2.0 |
| `regex-syntax` | `0.8.12` | MIT OR Apache-2.0 |
| `reqwest` | `0.12.28` | MIT OR Apache-2.0 |
| `rfc6979` | `0.4.0` | Apache-2.0 OR MIT |
| `ring` | `0.17.14` | Apache-2.0 AND ISC |
| `rusqlite` | `0.32.1` | MIT |
| `rustc-hash` | `2.1.5` | Apache-2.0 OR MIT |
| `rustc_version` | `0.4.1` | MIT OR Apache-2.0 |
| `rustix` | `1.1.6` | Apache-2.0 WITH LLVM-exception OR Apache-2.0 OR MIT |
| `rustls` | `0.23.49` | Apache-2.0 OR ISC OR MIT |
| `rustls-pki-types` | `1.16.0` | MIT OR Apache-2.0 |
| `rustls-webpki` | `0.103.17` | ISC |
| `rustversion` | `1.0.23` | MIT OR Apache-2.0 |
| `ryu` | `1.0.23` | Apache-2.0 OR BSL-1.0 |
| `sec1` | `0.7.3` | Apache-2.0 OR MIT |
| `semver` | `1.0.28` | MIT OR Apache-2.0 |
| `serde` | `1.0.230` | MIT OR Apache-2.0 |
| `serde_core` | `1.0.230` | MIT OR Apache-2.0 |
| `serde_derive` | `1.0.230` | MIT OR Apache-2.0 |
| `serde_json` | `1.0.157` | MIT OR Apache-2.0 |
| `serde_path_to_error` | `0.1.20` | MIT OR Apache-2.0 |
| `serde_urlencoded` | `0.7.1` | MIT/Apache-2.0 |
| `sha1` | `0.10.7` | MIT OR Apache-2.0 |
| `sha2` | `0.10.9` | MIT OR Apache-2.0 |
| `sharded-slab` | `0.1.7` | MIT |
| `shlex` | `2.0.1` | MIT OR Apache-2.0 |
| `signal-hook-registry` | `1.4.9` | MIT OR Apache-2.0 |
| `signature` | `2.2.0` | Apache-2.0 OR MIT |
| `simd-adler32` | `0.3.10` | MIT |
| `slab` | `0.4.12` | MIT |
| `smallvec` | `1.16.6` | MIT OR Apache-2.0 |
| `socket2` | `0.6.7` | MIT OR Apache-2.0 |
| `spki` | `0.7.3` | Apache-2.0 OR MIT |
| `stable_deref_trait` | `1.2.1` | MIT OR Apache-2.0 |
| `strsim` | `0.11.1` | MIT |
| `subtle` | `2.6.1` | BSD-3-Clause |
| `syn` | `3.0.10` | MIT OR Apache-2.0 |
| `sync_wrapper` | `1.0.3` | Apache-2.0 |
| `synstructure` | `0.14.0` | MIT |
| `tempfile` | `3.27.0` | MIT OR Apache-2.0 |
| `thiserror` | `2.0.21` | MIT OR Apache-2.0 |
| `thiserror-impl` | `2.0.21` | MIT OR Apache-2.0 |
| `thread_local` | `1.1.10` | MIT OR Apache-2.0 |
| `tinystr` | `0.8.5` | Unicode-3.0 |
| `tinyvec` | `1.13.3` | Zlib OR Apache-2.0 OR MIT |
| `tokio` | `1.54.2` | MIT |
| `tokio-macros` | `2.7.2` | MIT |
| `tokio-rustls` | `0.26.6` | MIT OR Apache-2.0 |
| `tokio-tungstenite` | `0.29.0` | MIT |
| `tokio-util` | `0.7.20` | MIT |
| `tower` | `0.5.3` | MIT |
| `tower-http` | `0.6.11` | MIT |
| `tower-layer` | `0.3.3` | MIT |
| `tower-service` | `0.3.3` | MIT |
| `tracing` | `0.1.45` | MIT |
| `tracing-attributes` | `0.1.32` | MIT |
| `tracing-core` | `0.1.37` | MIT |
| `tracing-log` | `0.2.0` | MIT |
| `tracing-subscriber` | `0.3.24` | MIT |
| `try-lock` | `0.2.5` | MIT |
| `tungstenite` | `0.29.0` | MIT OR Apache-2.0 |
| `twox-hash` | `2.1.5` | MIT |
| `typenum` | `1.20.1` | MIT OR Apache-2.0 |
| `unicase` | `2.10.0` | MIT OR Apache-2.0 |
| `unicode-ident` | `1.0.27` | (MIT OR Apache-2.0) AND Unicode-3.0 |
| `universal-hash` | `0.5.1` | MIT OR Apache-2.0 |
| `untrusted` | `0.9.0` | ISC |
| `url` | `2.5.9` | MIT OR Apache-2.0 |
| `utf-8` | `0.7.6` | MIT OR Apache-2.0 |
| `utf8_iter` | `1.1.0` | Apache-2.0 OR MIT |
| `utf8parse` | `0.2.2` | Apache-2.0 OR MIT |
| `utf_types` | `1.0.0` | Apache-2.0 OR MIT |
| `uuid` | `1.29.3` | Apache-2.0 OR MIT |
| `valuable` | `0.1.1` | MIT |
| `vcpkg` | `0.2.15` | MIT/Apache-2.0 |
| `version_check` | `0.9.5` | MIT/Apache-2.0 |
| `want` | `0.3.2` | MIT |
| `wasi` | `0.11.1+wasi-snapshot-preview1` | Apache-2.0 WITH LLVM-exception OR Apache-2.0 OR MIT |
| `wasip2` | `1.0.4+wasi-0.2.12` | Apache-2.0 WITH LLVM-exception OR Apache-2.0 OR MIT |
| `wasm-bindgen` | `0.2.130` | MIT OR Apache-2.0 |
| `wasm-bindgen-futures` | `0.4.80` | MIT OR Apache-2.0 |
| `wasm-bindgen-macro` | `0.2.130` | MIT OR Apache-2.0 |
| `wasm-bindgen-macro-support` | `0.2.130` | MIT OR Apache-2.0 |
| `wasm-bindgen-shared` | `0.2.130` | MIT OR Apache-2.0 |
| `web-sys` | `0.3.107` | MIT OR Apache-2.0 |
| `web-time` | `1.1.0` | MIT OR Apache-2.0 |
| `webpki-roots` | `1.0.12` | CDLA-Permissive-2.0 |
| `windows-core` | `0.62.2` | MIT OR Apache-2.0 |
| `windows-implement` | `0.60.2` | MIT OR Apache-2.0 |
| `windows-interface` | `0.59.3` | MIT OR Apache-2.0 |
| `windows-link` | `0.101.0` | MIT OR Apache-2.0 |
| `windows-result` | `0.4.1` | MIT OR Apache-2.0 |
| `windows-strings` | `0.5.1` | MIT OR Apache-2.0 |
| `windows-sys` | `0.101.0` | MIT OR Apache-2.0 |
| `windows-targets` | `0.52.6` | MIT OR Apache-2.0 |
| `windows_aarch64_gnullvm` | `0.52.6` | MIT OR Apache-2.0 |
| `windows_aarch64_msvc` | `0.52.6` | MIT OR Apache-2.0 |
| `windows_i686_gnu` | `0.52.6` | MIT OR Apache-2.0 |
| `windows_i686_gnullvm` | `0.52.6` | MIT OR Apache-2.0 |
| `windows_i686_msvc` | `0.52.6` | MIT OR Apache-2.0 |
| `windows_x86_64_gnu` | `0.52.6` | MIT OR Apache-2.0 |
| `windows_x86_64_gnullvm` | `0.52.6` | MIT OR Apache-2.0 |
| `windows_x86_64_msvc` | `0.52.6` | MIT OR Apache-2.0 |
| `wit-bindgen` | `0.57.1` | Apache-2.0 WITH LLVM-exception OR Apache-2.0 OR MIT |
| `writeable` | `0.6.4` | Unicode-3.0 |
| `x25519-dalek` | `2.0.1` | BSD-3-Clause |
| `yoke` | `0.8.4` | Unicode-3.0 |
| `yoke-derive` | `0.8.4` | Unicode-3.0 |
| `zerocopy` | `0.8.66` | BSD-2-Clause OR Apache-2.0 OR MIT |
| `zerocopy-derive` | `0.8.66` | BSD-2-Clause OR Apache-2.0 OR MIT |
| `zerofrom` | `0.1.8` | Unicode-3.0 |
| `zerofrom-derive` | `0.1.8` | Unicode-3.0 |
| `zeroize` | `1.9.2` | Apache-2.0 OR MIT |
| `zeroize_derive` | `1.5.0` | Apache-2.0 OR MIT |
| `zerotrie` | `0.2.5` | Unicode-3.0 |
| `zerovec` | `0.11.9` | Unicode-3.0 |
| `zerovec-derive` | `0.11.7` | Unicode-3.0 |
| `zlib-rs` | `0.6.10` | Zlib |
| `zmij` | `1.0.23` | MIT |
| `zune-core` | `0.5.5` | MIT OR Apache-2.0 OR Zlib |
| `zune-jpeg` | `0.5.17` | MIT OR Apache-2.0 OR Zlib |

## Web & Frontend Dependencies (225 packages)

| Package | Version | License |
| :--- | :--- | :--- |
| `@babel/code-frame` | `7.29.20` | MIT |
| `@babel/compat-data` | `7.29.17` | MIT |
| `@babel/core` | `7.29.20` | MIT |
| `@babel/generator` | `7.29.20` | MIT |
| `@babel/helper-compilation-targets` | `7.29.17` | MIT |
| `@babel/helper-globals` | `7.29.17` | MIT |
| `@babel/helper-module-imports` | `7.29.17` | MIT |
| `@babel/helper-module-transforms` | `7.29.20` | MIT |
| `@babel/helper-plugin-utils` | `7.29.17` | MIT |
| `@babel/helper-string-parser` | `7.29.20` | MIT |
| `@babel/helper-validator-identifier` | `7.29.20` | MIT |
| `@babel/helper-validator-option` | `7.29.17` | MIT |
| `@babel/helpers` | `7.29.20` | MIT |
| `@babel/parser` | `7.29.20` | MIT |
| `@babel/plugin-transform-react-jsx-self` | `7.29.7` | MIT |
| `@babel/plugin-transform-react-jsx-source` | `7.29.7` | MIT |
| `@babel/template` | `7.29.17` | MIT |
| `@babel/traverse` | `7.29.20` | MIT |
| `@babel/types` | `7.29.20` | MIT |
| `@esbuild/darwin-arm64` | `0.25.12` | MIT |
| `@firebase/ai` | `3.2.0` | Apache-2.0 |
| `@firebase/analytics` | `0.10.27` | Apache-2.0 |
| `@firebase/analytics-compat` | `0.2.33` | Apache-2.0 |
| `@firebase/analytics-types` | `0.8.5` | Apache-2.0 |
| `@firebase/app` | `0.16.8` | Apache-2.0 |
| `@firebase/app-check` | `0.14.0` | Apache-2.0 |
| `@firebase/app-check-compat` | `0.5.0` | Apache-2.0 |
| `@firebase/app-check-interop-types` | `0.3.6` | Apache-2.0 |
| `@firebase/app-check-types` | `0.6.0` | Apache-2.0 |
| `@firebase/app-compat` | `0.5.24` | Apache-2.0 |
| `@firebase/app-types` | `0.9.6` | Apache-2.0 |
| `@firebase/auth` | `1.13.13` | Apache-2.0 |
| `@firebase/auth-compat` | `0.6.18` | Apache-2.0 |
| `@firebase/auth-interop-types` | `0.2.6` | Apache-2.0 |
| `@firebase/auth-types` | `0.13.2` | Apache-2.0 |
| `@firebase/component` | `0.7.6` | Apache-2.0 |
| `@firebase/crashlytics` | `0.2.1` | Apache-2.0 |
| `@firebase/data-connect` | `0.7.5` | Apache-2.0 |
| `@firebase/database` | `1.1.8` | Apache-2.0 |
| `@firebase/database-compat` | `2.1.10` | Apache-2.0 |
| `@firebase/database-types` | `1.0.23` | Apache-2.0 |
| `@firebase/firestore` | `4.21.0` | Apache-2.0 |
| `@firebase/firestore-compat` | `0.4.19` | Apache-2.0 |
| `@firebase/firestore-types` | `3.0.5` | Apache-2.0 |
| `@firebase/functions` | `0.15.0` | Apache-2.0 |
| `@firebase/functions-compat` | `0.5.1` | Apache-2.0 |
| `@firebase/functions-types` | `0.6.5` | Apache-2.0 |
| `@firebase/installations` | `0.6.25` | Apache-2.0 |
| `@firebase/installations-compat` | `0.2.25` | Apache-2.0 |
| `@firebase/installations-types` | `0.5.5` | Apache-2.0 |
| `@firebase/logger` | `0.5.2` | Apache-2.0 |
| `@firebase/messaging` | `0.13.4` | Apache-2.0 |
| `@firebase/messaging-compat` | `0.2.31` | Apache-2.0 |
| `@firebase/messaging-interop-types` | `0.2.6` | Apache-2.0 |
| `@firebase/performance` | `0.7.15` | Apache-2.0 |
| `@firebase/performance-compat` | `0.2.28` | Apache-2.0 |
| `@firebase/performance-types` | `0.2.5` | Apache-2.0 |
| `@firebase/remote-config` | `0.10.1` | Apache-2.0 |
| `@firebase/remote-config-compat` | `0.2.32` | Apache-2.0 |
| `@firebase/remote-config-types` | `0.5.2` | Apache-2.0 |
| `@firebase/storage` | `0.14.7` | Apache-2.0 |
| `@firebase/storage-compat` | `0.4.7` | Apache-2.0 |
| `@firebase/storage-types` | `0.8.5` | Apache-2.0 |
| `@firebase/util` | `1.15.4` | Apache-2.0 |
| `@firebase/webchannel-wrapper` | `1.0.7` | Apache-2.0 |
| `@grpc/grpc-js` | `1.14.7` | Apache-2.0 |
| `@grpc/proto-loader` | `0.8.1` | Apache-2.0 |
| `@jridgewell/gen-mapping` | `0.3.13` | MIT |
| `@jridgewell/remapping` | `2.3.5` | MIT |
| `@jridgewell/resolve-uri` | `3.1.3` | MIT |
| `@jridgewell/source-map` | `0.3.11` | MIT |
| `@jridgewell/sourcemap-codec` | `1.6.0` | MIT |
| `@jridgewell/trace-mapping` | `0.3.31` | MIT |
| `@js-sdsl/ordered-map` | `4.4.2` | MIT |
| `@opentelemetry/api` | `1.10.0` | Apache-2.0 |
| `@opentelemetry/api-logs` | `0.223.0` | Apache-2.0 |
| `@opentelemetry/browser-api` | `0.1.0` | Apache-2.0 |
| `@opentelemetry/browser-instrumentation` | `0.11.0` | Apache-2.0 |
| `@opentelemetry/core` | `3.2.0` | Apache-2.0 |
| `@opentelemetry/instrumentation` | `0.301.2` | Apache-2.0 |
| `@opentelemetry/instrumentation-document-load` | `0.70.1` | Apache-2.0 |
| `@opentelemetry/instrumentation-fetch` | `0.301.2` | Apache-2.0 |
| `@opentelemetry/instrumentation-xml-http-request` | `0.301.2` | Apache-2.0 |
| `@opentelemetry/otlp-exporter-base` | `0.301.2` | Apache-2.0 |
| `@opentelemetry/otlp-transformer` | `0.301.2` | Apache-2.0 |
| `@opentelemetry/resources` | `3.2.0` | Apache-2.0 |
| `@opentelemetry/sdk-logs` | `3.2.0` | Apache-2.0 |
| `@opentelemetry/sdk-metrics` | `3.1.1` | Apache-2.0 |
| `@opentelemetry/sdk-trace` | `3.2.0` | Apache-2.0 |
| `@opentelemetry/semantic-conventions` | `1.45.0` | Apache-2.0 |
| `@opentelemetry/web-common` | `0.301.2` | Apache-2.0 |
| `@protobufjs/aspromise` | `1.1.2` | BSD-3-Clause |
| `@protobufjs/base64` | `1.1.2` | BSD-3-Clause |
| `@protobufjs/codegen` | `2.0.5` | BSD-3-Clause |
| `@protobufjs/eventemitter` | `1.1.1` | BSD-3-Clause |
| `@protobufjs/fetch` | `1.1.1` | BSD-3-Clause |
| `@protobufjs/float` | `1.0.2` | BSD-3-Clause |
| `@protobufjs/path` | `1.1.2` | BSD-3-Clause |
| `@protobufjs/pool` | `1.1.0` | BSD-3-Clause |
| `@protobufjs/utf8` | `1.1.2` | BSD-3-Clause |
| `@rolldown/pluginutils` | `1.0.0-beta.27` | MIT |
| `@rollup/rollup-darwin-arm64` | `4.71.1` | MIT |
| `@tailwindcss/node` | `4.3.5` | MIT |
| `@tailwindcss/oxide` | `4.3.5` | MIT |
| `@tailwindcss/oxide-darwin-arm64` | `4.3.5` | MIT |
| `@tailwindcss/oxide-wasm32-wasi` | `4.3.5` | MIT |
| `@tailwindcss/vite` | `4.3.5` | MIT |
| `@tweenjs/tween.js` | `23.1.3` | MIT |
| `@types/babel__core` | `7.20.5` | MIT |
| `@types/babel__generator` | `7.27.1` | MIT |
| `@types/babel__template` | `7.4.4` | MIT |
| `@types/babel__traverse` | `7.28.0` | MIT |
| `@types/estree` | `1.0.11` | MIT |
| `@types/node` | `26.6.12` | MIT |
| `@types/qrcode` | `1.5.6` | MIT |
| `@types/react` | `19.3.4` | MIT |
| `@types/react-dom` | `19.3.0` | MIT |
| `@types/stats.js` | `0.17.4` | MIT |
| `@types/three` | `0.174.0` | MIT |
| `@types/webxr` | `0.5.24` | MIT |
| `@vitejs/plugin-react` | `4.7.0` | MIT |
| `@webgpu/types` | `0.1.74` | BSD-3-Clause |
| `acorn` | `8.19.2` | MIT |
| `ansi-regex` | `5.0.1` | MIT |
| `ansi-styles` | `4.3.0` | MIT |
| `baseline-browser-mapping` | `2.11.45` | Apache-2.0 |
| `bin` | `1.0.0` | BSD-2-Clause |
| `browserslist` | `4.29.6` | MIT |
| `buffer-from` | `1.1.2` | MIT |
| `camelcase` | `5.3.1` | MIT |
| `caniuse-lite` | `1.0.30001835` | CC-BY-4.0 |
| `cjs-module-lexer` | `2.3.0` | MIT |
| `cliui` | `6.0.0` | ISC |
| `color-convert` | `2.0.1` | MIT |
| `color-name` | `1.1.4` | MIT |
| `commander` | `2.20.3` | MIT |
| `convert-source-map` | `2.0.0` | MIT |
| `csstype` | `3.2.4` | MIT |
| `debug` | `4.4.3` | MIT |
| `decamelize` | `1.2.0` | MIT |
| `detect-libc` | `2.1.2` | Apache-2.0 |
| `dijkstrajs` | `1.0.3` | MIT |
| `dist` | `1.0.0` | BSD-2-Clause |
| `electron-to-chromium` | `1.5.512` | ISC |
| `emoji-regex` | `8.0.0` | MIT |
| `enhanced-resolve` | `5.27.3` | MIT |
| `es-module-lexer` | `3.0.6` | MIT |
| `esbuild` | `0.25.12` | MIT |
| `escalade` | `3.2.0` | MIT |
| `faye-websocket` | `0.11.4` | Apache-2.0 |
| `fdir` | `6.5.0` | MIT |
| `fflate` | `0.8.4` | MIT |
| `find-up` | `4.1.0` | MIT |
| `firebase` | `13.5.1` | Apache-2.0 |
| `fsevents` | `2.3.3` | MIT |
| `gensync` | `1.0.0-beta.2` | MIT |
| `get-caller-file` | `2.0.5` | ISC |
| `graceful-fs` | `4.2.12` | BlueOak-1.0.0 |
| `http-parser-js` | `0.5.10` | MIT |
| `idb` | `7.1.1` | ISC |
| `import-in-the-middle` | `3.7.2` | Apache-2.0 |
| `is-fullwidth-code-point` | `3.0.0` | MIT |
| `jiti` | `2.7.0` | MIT |
| `js-tokens` | `4.0.0` | MIT |
| `jsesc` | `3.1.0` | MIT |
| `json5` | `2.2.3` | MIT |
| `lightningcss` | `1.33.0` | MPL-2.0 |
| `lightningcss-darwin-arm64` | `1.33.0` | MPL-2.0 |
| `locate-path` | `5.0.0` | MIT |
| `lodash.camelcase` | `4.3.0` | MIT |
| `long` | `5.3.2` | Apache-2.0 |
| `lru-cache` | `5.1.1` | ISC |
| `lucide-react` | `0.475.0` | ISC |
| `magic-string` | `1.5.1` | MIT |
| `meshoptimizer` | `0.18.1` | MIT |
| `module-details-from-path` | `1.0.4` | MIT |
| `ms` | `2.1.3` | MIT |
| `nanoid` | `3.3.20` | MIT |
| `node-releases` | `2.0.69` | MIT |
| `p-limit` | `2.3.0` | MIT |
| `p-locate` | `4.1.0` | MIT |
| `p-try` | `2.2.0` | MIT |
| `path-exists` | `4.0.0` | MIT |
| `picocolors` | `1.1.1` | ISC |
| `picomatch` | `4.0.7` | MIT |
| `pngjs` | `5.0.0` | MIT |
| `postcss` | `8.5.35` | MIT |
| `protobufjs` | `7.6.6` | BSD-3-Clause |
| `qrcode` | `1.5.4` | MIT |
| `re2js` | `2.11.0` | MIT |
| `react` | `19.3.1` | MIT |
| `react-dom` | `19.3.1` | MIT |
| `react-refresh` | `0.17.0` | MIT |
| `require-directory` | `2.1.1` | MIT |
| `require-in-the-middle` | `8.0.1` | MIT |
| `require-main-filename` | `2.0.0` | ISC |
| `rollup` | `4.71.1` | MIT |
| `safe-buffer` | `5.2.1` | MIT |
| `scheduler` | `0.28.0` | MIT |
| `semver` | `6.3.2` | ISC |
| `set-blocking` | `2.0.0` | ISC |
| `source-map` | `0.6.1` | BSD-3-Clause |
| `source-map-js` | `1.3.0` | BSD-3-Clause |
| `source-map-support` | `0.5.21` | MIT |
| `string-width` | `4.2.3` | MIT |
| `strip-ansi` | `6.0.1` | MIT |
| `tailwindcss` | `4.3.5` | MIT |
| `tapable` | `2.3.6` | MIT |
| `terser` | `5.51.4` | BSD-2-Clause |
| `three` | `0.174.0` | MIT |
| `tinyglobby` | `0.2.17` | MIT |
| `tslib` | `2.9.1` | 0BSD |
| `typescript` | `5.9.3` | Apache-2.0 |
| `undici-types` | `8.9.0` | MIT |
| `update-browserslist-db` | `1.4.0` | MIT |
| `vite` | `6.4.6` | MIT |
| `web-vitals` | `4.2.4` | Apache-2.0 |
| `websocket-driver` | `0.8.3` | Apache-2.0 |
| `websocket-extensions` | `0.3.0` | Apache-2.0 |
| `which-module` | `2.0.1` | ISC |
| `wrap-ansi` | `7.0.0` | MIT |
| `y18n` | `5.0.8` | ISC |
| `yallist` | `3.1.1` | ISC |
| `yargs` | `17.7.3` | MIT |
| `yargs-parser` | `21.1.1` | ISC |

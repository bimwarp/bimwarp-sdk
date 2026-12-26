# Native Android OpenGL ES + JNI Demo App

Tested on physical ARM64 Android devices (`arm64-v8a`). Demonstrates native Bimwarp JNI parsing, hardware-accelerated OpenGL ES 3.0 rendering, smooth 2-finger pan/pinch/orbit touch gestures, 3D ViewCube, Element Inspector, and live UI visibility settings.

1. Download `bimwarp-sdk-v1.0.0-android-multiabi-gradle.tar.gz` from [GitHub Releases](https://github.com/bimwarp/bimwarp-sdk/releases/tag/v1.0.0).
2. Place `libbimwarp_sdk.so` into `jniLibs/arm64-v8a/`.
3. Provide your `BWLIC-v2` key from [https://bimwarp.com/portal](https://bimwarp.com/portal) and build with Gradle / Android Studio.

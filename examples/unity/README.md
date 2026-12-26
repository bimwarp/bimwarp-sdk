# Unity Native Plugin Sample (Mono & IL2CPP)

1. Copy `bindings/unity` into your Unity project's `Packages/` folder (or install via Git URL in Package Manager).
2. Drop the platform native binary (`libbimwarp_sdk.dylib`, `bimwarp_sdk.dll`, `libbimwarp_sdk.so`, or `libbimwarp_sdk.a` for iOS) into `Assets/Plugins/<Platform>/`.
3. Attach `BimwarpLoaderBehaviour.cs` to any GameObject and press Play.

// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "BimwarpSDK",
    platforms: [.macOS(.v13), .iOS(.v15), .visionOS(.v1)],
    products: [
        .library(name: "BimwarpSDK", targets: ["BimwarpSDK", "BimwarpNativeBinary"]),
    ],
    targets: [
        .binaryTarget(
            name: "BimwarpNativeBinary",
            path: "Frameworks/BimwarpSDK.xcframework"
        ),
        .target(
            name: "BimwarpSDK",
            dependencies: ["BimwarpNativeBinary"],
            path: ".",
            sources: [
                "BimwarpSDK.swift",
                "BimwarpUIConfig.swift",
                "BimwarpVectorIcons.swift",
                "BimwarpViewCube.swift",
            ]
        ),
    ]
)

import Foundation
import SceneKit
import UIKit

struct BimParamRow: Identifiable {
    let id = UUID()
    let name: String
    let value: String
}

struct BimParamGroup: Identifiable {
    let id = UUID()
    let name: String
    let rows: [BimParamRow]
}

struct BimElementMetadata: Identifiable {
    var id: String { nodeKey }
    let nodeKey: String
    let elementId: UInt32
    let name: String
    let category: String
    let guid: String
    let groups: [BimParamGroup]
}

struct BimLoadedReport {
    let scene: SCNScene
    let modelRoot: SCNNode
    let cameraNode: SCNNode
    let boundsMinY: Float
    let boundsMaxY: Float
    let radius: Float
    let sdkVersion: String
    let abiVersion: UInt32
    let licenseOk: Bool
    let parseMs: Int
    let meshCount: Int
    let triangleCount: Int
    let materialCount: Int
    let metadataByNode: [String: BimElementMetadata]
    let allElements: [BimElementMetadata]
    let originalMaterialsByNode: [String: [SCNMaterial]]
}

final class SinkCollector {
    var materials: [UInt32: SCNMaterial] = [:]
    var geometries: [UInt32: SCNGeometry] = [:]
    var edgeGeometries: [UInt32: SCNGeometry] = [:]
    var triCounts: [UInt32: Int] = [:]
    var instances: [(elemId: UInt32, geomId: UInt32, matId: UInt32, transform: SCNMatrix4, name: String, category: String, guid: String)] = []
    var rawGroupsByElem: [UInt32: String] = [:]
}

private func cStr(_ ptr: UnsafePointer<CChar>?) -> String {
    guard let p = ptr else { return "" }
    return String(cString: p)
}

private let cbOnMaterial: @convention(c) (UnsafeMutableRawPointer?, UnsafePointer<BwMaterialViewV1>?) -> Int32 = { ud, matPtr in
    guard let ud = ud, let m = matPtr?.pointee else { return BW_STATUS_OK }
    let col = Unmanaged<SinkCollector>.fromOpaque(ud).takeUnretainedValue()
    let mat = SCNMaterial()
    let r = CGFloat(max(0, min(1, m.base_color_rgba.0)))
    let g = CGFloat(max(0, min(1, m.base_color_rgba.1)))
    let b = CGFloat(max(0, min(1, m.base_color_rgba.2)))
    let a = CGFloat(max(0.15, min(1, m.base_color_rgba.3)))
    mat.lightingModel = .physicallyBased
    mat.diffuse.contents = UIColor(red: r, green: g, blue: b, alpha: a)
    mat.metalness.contents = NSNumber(value: max(0.0, min(1.0, m.metallic)))
    mat.roughness.contents = NSNumber(value: max(0.18, min(1.0, m.roughness)))
    mat.isDoubleSided = (m.double_sided != 0) || (a < 0.98)
    if a < 0.98 {
        mat.transparency = a
        mat.writesToDepthBuffer = false
    }
    mat.shaderModifiers = [.fragment: BimwarpCadEdges.sectionClipFragmentModifier]
    mat.setValue(Float(1e6), forKey: "u_sectionY")
    col.materials[m.material_id] = mat
    return BW_STATUS_OK
}

private let cbOnGeometry: @convention(c) (UnsafeMutableRawPointer?, UnsafePointer<BwMeshViewV1>?) -> Int32 = { ud, meshPtr in
    guard let ud = ud, let mesh = meshPtr?.pointee else { return BW_STATUS_OK }
    guard mesh.vertex_count > 0, mesh.index_count >= 3, let posPtr = mesh.positions_ptr, let idxPtr = mesh.indices_ptr else {
        return BW_STATUS_OK
    }
    let col = Unmanaged<SinkCollector>.fromOpaque(ud).takeUnretainedValue()
    let vCount = Int(mesh.vertex_count)
    let iCount = Int(mesh.index_count)

    var verts = [SCNVector3]()
    verts.reserveCapacity(vCount)
    for i in 0..<vCount {
        verts.append(SCNVector3(posPtr[i * 3], posPtr[i * 3 + 2], -posPtr[i * 3 + 1]))
    }
    var sources = [SCNGeometrySource(vertices: verts)]
    if mesh.normal_count == mesh.vertex_count, let nPtr = mesh.normals_ptr {
        var norms = [SCNVector3]()
        norms.reserveCapacity(vCount)
        for i in 0..<vCount {
            norms.append(SCNVector3(nPtr[i * 3], nPtr[i * 3 + 2], -nPtr[i * 3 + 1]))
        }
        sources.append(SCNGeometrySource(normals: norms))
    }
    let idxData = Data(bytes: idxPtr, count: iCount * MemoryLayout<UInt32>.size)
    let elem = SCNGeometryElement(
        data: idxData,
        primitiveType: .triangles,
        primitiveCount: iCount / 3,
        bytesPerIndex: MemoryLayout<UInt32>.size
    )
    col.geometries[mesh.geometry_id] = SCNGeometry(sources: sources, elements: [elem])
    if let edgeGeom = BimwarpCadEdges.buildCreaseEdgeGeometry(vertices: verts, indices: idxPtr, indexCount: iCount) {
        col.edgeGeometries[mesh.geometry_id] = edgeGeom
    }
    col.triCounts[mesh.geometry_id] = iCount / 3
    return BW_STATUS_OK
}

private let cbOnInstance: @convention(c) (UnsafeMutableRawPointer?, UnsafePointer<BwInstanceViewV1>?) -> Int32 = { ud, instPtr in
    guard let ud = ud, let inst = instPtr?.pointee else { return BW_STATUS_OK }
    let col = Unmanaged<SinkCollector>.fromOpaque(ud).takeUnretainedValue()
    let m = inst.world_transform_col_major
    let c0 = (Float(m.0), Float(m.1), Float(m.2), Float(m.3))
    let c1 = (Float(m.4), Float(m.5), Float(m.6), Float(m.7))
    let c2 = (Float(m.8), Float(m.9), Float(m.10), Float(m.11))
    let c3 = (Float(m.12), Float(m.13), Float(m.14), Float(m.15))

    let t = SCNMatrix4(
        m11: c0.0,  m12: c0.2,  m13: -c0.1, m14: 0,
        m21: c2.0,  m22: c2.2,  m23: -c2.1, m24: 0,
        m31: -c1.0, m32: -c1.2, m33: c1.1,  m34: 0,
        m41: c3.0,  m42: c3.2,  m43: -c3.1, m44: 1
    )
    col.instances.append((
        elemId: inst.element_id,
        geomId: inst.geometry_id,
        matId: inst.material_id,
        transform: t,
        name: cStr(inst.name_utf8),
        category: cStr(inst.category_utf8),
        guid: cStr(inst.external_guid_utf8)
    ))
    return BW_STATUS_OK
}

private let cbOnProps: @convention(c) (UnsafeMutableRawPointer?, UnsafePointer<BwElementPropsViewV1>?) -> Int32 = { ud, pPtr in
    guard let ud = ud, let p = pPtr?.pointee else { return BW_STATUS_OK }
    let col = Unmanaged<SinkCollector>.fromOpaque(ud).takeUnretainedValue()
    let json = cStr(p.groups_json_utf8)
    if !json.isEmpty {
        col.rawGroupsByElem[p.element_id] = json
    }
    return BW_STATUS_OK
}

private func unwrapPropVal(_ raw: Any?) -> String {
    guard let raw = raw else { return "" }
    if let s = raw as? String { return s }
    if let b = raw as? Bool { return b ? "Yes" : "No" }
    if let n = raw as? NSNumber { return n.stringValue }
    if let dict = raw as? [String: Any] {
        for tag in ["String", "Text", "Number", "Float", "Integer", "Int", "Bool", "Boolean"] {
            if let inner = dict[tag] { return unwrapPropVal(inner) }
        }
        if let first = dict.values.first { return unwrapPropVal(first) }
    }
    return "\(raw)"
}

private func parseGroupsJson(_ raw: String?) -> [BimParamGroup] {
    guard let raw = raw, let data = raw.data(using: .utf8),
          let arr = try? JSONSerialization.jsonObject(with: data) as? [[String: Any]] else {
        return []
    }
    var out: [BimParamGroup] = []
    for item in arr {
        let gName = (item["group"] as? String) ?? (item["name"] as? String) ?? "Parameters"
        guard let props = item["properties"] as? [[String: Any]], !props.isEmpty else { continue }
        var rows: [BimParamRow] = []
        for p in props {
            let k = (p["name"] as? String) ?? ""
            var v = unwrapPropVal(p["value"])
            if let unit = p["unit"] as? String, !unit.isEmpty {
                v += " \(unit)"
            }
            if !k.isEmpty {
                rows.append(BimParamRow(name: k, value: v))
            }
        }
        if !rows.isEmpty {
            out.append(BimParamGroup(name: gName, rows: rows))
        }
    }
    return out
}

enum BimwarpNativeLoader {
    static func loadBundledModel() throws -> BimLoadedReport {
        let ver = bw_sdk_version()
        let major = (ver >> 16) & 0xFF
        let minor = (ver >> 8) & 0xFF
        let patch = ver & 0xFF
        let abi = bw_sdk_abi_version()

        guard let modelURL = Bundle.main.url(forResource: "Duplex_Apartment", withExtension: "ifc"),
              let licURL = Bundle.main.url(forResource: "demo_mobile", withExtension: "bwlic") else {
            throw NSError(domain: "Bimwarp", code: 1, userInfo: [NSLocalizedDescriptionKey: "Missing bundled IFC or .bwlic"])
        }
        let stateDir = FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)[0]
            .appendingPathComponent("bw_state", isDirectory: true)
        try? FileManager.default.createDirectory(at: stateDir, withIntermediateDirectories: true)

        var session: OpaquePointer?
        let rc: Int32 = licURL.path.withCString { cLic in
            stateDir.path.withCString { cState in
                var cfg = BwSessionConfigV1()
                cfg.struct_size = UInt32(MemoryLayout<BwSessionConfigV1>.size)
                cfg.abi_version = BW_SDK_ABI_VERSION
                cfg.strict_air_gapped = 1
                cfg.state_dir_utf8 = cState
                cfg.license_key_or_path_utf8 = cLic
                return bw_session_create(&cfg, &session)
            }
        }
        guard rc == BW_STATUS_OK, let sess = session else {
            throw NSError(domain: "Bimwarp", code: Int(rc), userInfo: [NSLocalizedDescriptionKey: "bw_session_create failed rc=\(rc)"])
        }
        defer { bw_session_destroy(sess) }

        var licInfo = BwLicenseInfoV1()
        licInfo.struct_size = UInt32(MemoryLayout<BwLicenseInfoV1>.size)
        licInfo.abi_version = BW_SDK_ABI_VERSION
        let licRc = bw_session_license_info(sess, &licInfo)

        let collector = SinkCollector()
        let ud = Unmanaged.passUnretained(collector).toOpaque()
        var sink = BwOutputSinkV1()
        sink.struct_size = UInt32(MemoryLayout<BwOutputSinkV1>.size)
        sink.abi_version = BW_SDK_ABI_VERSION
        sink.user_data = ud
        sink.on_material = cbOnMaterial
        sink.on_geometry_chunk = cbOnGeometry
        sink.on_instance = cbOnInstance
        sink.on_element_properties = cbOnProps

        let t0 = CFAbsoluteTimeGetCurrent()
        let convRc = modelURL.path.withCString { cIn in
            bw_convert_with_sink(sess, cIn, &sink)
        }
        let parseMs = Int((CFAbsoluteTimeGetCurrent() - t0) * 1000.0)
        guard convRc == BW_STATUS_OK else {
            throw NSError(domain: "Bimwarp", code: Int(convRc), userInfo: [NSLocalizedDescriptionKey: "bw_convert_with_sink failed rc=\(convRc)"])
        }

        let scene = SCNScene()
        scene.background.contents = UIColor(red: 0.949, green: 0.961, blue: 0.976, alpha: 1.0)

        let defaultMat = SCNMaterial()
        defaultMat.lightingModel = .physicallyBased
        defaultMat.diffuse.contents = UIColor(red: 0.80, green: 0.82, blue: 0.86, alpha: 1.0)
        defaultMat.roughness.contents = 0.72
        defaultMat.shaderModifiers = [.fragment: BimwarpCadEdges.sectionClipFragmentModifier]
        defaultMat.setValue(Float(1e6), forKey: "u_sectionY")

        let modelRoot = SCNNode()
        var metadataByNode: [String: BimElementMetadata] = [:]
        var originalMaterialsByNode: [String: [SCNMaterial]] = [:]
        var allElements: [BimElementMetadata] = []
        var totalTris = 0

        for (idx, inst) in collector.instances.enumerated() {
            guard let baseGeom = collector.geometries[inst.geomId] else { continue }
            let geomCopy = baseGeom.copy() as! SCNGeometry
            let matCopy = (collector.materials[inst.matId] ?? defaultMat).copy() as! SCNMaterial
            geomCopy.materials = [matCopy]

            let node = SCNNode(geometry: geomCopy)
            node.transform = inst.transform
            let nodeKey = "el_\(inst.elemId)_\(idx)"
            node.name = nodeKey
            if let baseEdge = collector.edgeGeometries[inst.geomId] {
                let edgeCopy = baseEdge.copy() as! SCNGeometry
                if let em = baseEdge.firstMaterial?.copy() as? SCNMaterial {
                    edgeCopy.materials = [em]
                }
                let edgeNode = SCNNode(geometry: edgeCopy)
                edgeNode.name = "__edge__"
                node.addChildNode(edgeNode)
            }
            modelRoot.addChildNode(node)
            totalTris += collector.triCounts[inst.geomId] ?? 0
            originalMaterialsByNode[nodeKey] = [matCopy]

            let groups = parseGroupsJson(collector.rawGroupsByElem[inst.elemId])
            let meta = BimElementMetadata(
                nodeKey: nodeKey,
                elementId: inst.elemId,
                name: inst.name.isEmpty ? "Element #\(inst.elemId)" : inst.name,
                category: inst.category.isEmpty ? "IFC" : inst.category,
                guid: inst.guid,
                groups: groups
            )
            metadataByNode[nodeKey] = meta
            allElements.append(meta)
        }

        let (bMin, bMax) = modelRoot.boundingBox
        let cx = (bMin.x + bMax.x) * 0.5
        let cy = (bMin.y + bMax.y) * 0.5
        let cz = (bMin.z + bMax.z) * 0.5
        modelRoot.position = SCNVector3(-cx, -cy, -cz)
        scene.rootNode.addChildNode(modelRoot)

        let dx = bMax.x - bMin.x
        let dy = bMax.y - bMin.y
        let dz = bMax.z - bMin.z
        let radius = max(2.0, sqrt(dx * dx + dy * dy + dz * dz) * 0.5)

        let gridNode = BimwarpCadEdges.buildStudioGroundGrid(minY: bMin.y - cy, radius: radius)
        scene.rootNode.addChildNode(gridNode)

        let camNode = SCNNode()
        camNode.camera = SCNCamera()
        camNode.camera?.zNear = 0.1
        camNode.camera?.zFar = Double(radius * 40)
        camNode.camera?.fieldOfView = 42
        scene.rootNode.addChildNode(camNode)

        let sunNode = SCNNode()
        sunNode.light = SCNLight()
        sunNode.light?.type = .directional
        sunNode.light?.intensity = 1150
        sunNode.light?.color = UIColor(red: 1.0, green: 0.985, blue: 0.96, alpha: 1.0)
        sunNode.eulerAngles = SCNVector3(-Float.pi / 3.2, Float.pi / 4.0, 0)
        scene.rootNode.addChildNode(sunNode)

        let fillNode = SCNNode()
        fillNode.light = SCNLight()
        fillNode.light?.type = .directional
        fillNode.light?.intensity = 420
        fillNode.light?.color = UIColor(red: 0.88, green: 0.93, blue: 1.0, alpha: 1.0)
        fillNode.eulerAngles = SCNVector3(-Float.pi / 5.0, -Float.pi * 0.72, 0)
        scene.rootNode.addChildNode(fillNode)

        let ambNode = SCNNode()
        ambNode.light = SCNLight()
        ambNode.light?.type = .ambient
        ambNode.light?.intensity = 460
        ambNode.light?.color = UIColor(white: 0.96, alpha: 1.0)
        scene.rootNode.addChildNode(ambNode)

        return BimLoadedReport(
            scene: scene,
            modelRoot: modelRoot,
            cameraNode: camNode,
            boundsMinY: bMin.y - cy,
            boundsMaxY: bMax.y - cy,
            radius: radius,
            sdkVersion: "\(major).\(minor).\(patch)",
            abiVersion: abi,
            licenseOk: licRc == BW_STATUS_OK && licInfo.permitted != 0,
            parseMs: parseMs,
            meshCount: allElements.count,
            triangleCount: totalTris,
            materialCount: collector.materials.count,
            metadataByNode: metadataByNode,
            allElements: allElements,
            originalMaterialsByNode: originalMaterialsByNode
        )
    }
}

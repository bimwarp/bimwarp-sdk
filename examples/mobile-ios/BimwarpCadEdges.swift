import Foundation
import SceneKit
import UIKit

/// Architectural B-Rep Crease Edge Extractor, Studio Ground Grid & Smooth Metal Section-Z Shader
/// for Bimwarp iOS ViewerKit (matching Bwarp Viewer desktop visual fidelity).
enum BimwarpCadEdges {
    /// Minimum dihedral angle (degrees) between adjacent triangles to render an architectural outline.
    static let creaseAngleDeg: Float = 24.0
    static let creaseCosThreshold: Float = cos(creaseAngleDeg * .pi / 180.0)
    /// Spatial weld scale (1 mm) so split-normal vertex seams weld cleanly without false diagonals.
    static let posQuantizeMm: Float = 1000.0
    /// Bound line indices per mesh to keep Metal frame times locked at 60/120 FPS on mobile GPUs.
    static let maxEdgeIndicesPerMesh: Int = 24_000
    /// Subtle studio ground grid extent multiplier relative to model bounding radius.
    static let studioGridHalfSpanMultiplier: Float = 2.4
    static let studioGridStepMeters: Float = 2.0

    /// Metal fragment shader modifier performing smooth per-pixel Y-elevation section clipping
    /// across both solid PBR surfaces and architectural crease edge lines.
    static let sectionClipFragmentModifier: String = """
    uniform float u_sectionY;
    #pragma body
    float4 bwWorldPos = scn_frame.inverseViewTransform * float4(_surface.position, 1.0);
    if (bwWorldPos.y > u_sectionY) {
        discard_fragment();
    }
    """

    /// Metal geometry shader modifier pulling CAD edge lines microscopically toward the camera
    /// so architectural outlines remain crisp with zero z-fighting on coplanar walls.
    static let edgeDepthBiasGeometryModifier: String = """
    #pragma body
    _geometry.position.xyz += normalize(scn_node.inverseModelViewTransform[3].xyz - _geometry.position.xyz) * 0.0025;
    """

    private struct EdgeKey: Hashable {
        let lo: Int
        let hi: Int
    }

    private struct PosKey: Hashable {
        let qx: Int
        let qy: Int
        let qz: Int
    }

    private struct EdgeAccum {
        let v0: UInt32
        let v1: UInt32
        let nx: Float
        let ny: Float
        let nz: Float
        var count: Int
        var sharp: Bool
    }

    /// Extracts crisp architectural boundary + dihedral crease lines from triangle geometry.
    static func buildCreaseEdgeGeometry(vertices: [SCNVector3], indices: UnsafePointer<UInt32>, indexCount: Int) -> SCNGeometry? {
        guard !vertices.isEmpty, indexCount >= 3 else { return nil }
        let vCount = vertices.count
        var weldIds = [Int](repeating: 0, count: vCount)
        var posMap = [PosKey: Int](minimumCapacity: vCount)
        var nextId = 0
        for i in 0..<vCount {
            let v = vertices[i]
            let pk = PosKey(
                qx: Int((v.x * posQuantizeMm).rounded()),
                qy: Int((v.y * posQuantizeMm).rounded()),
                qz: Int((v.z * posQuantizeMm).rounded())
            )
            if let existing = posMap[pk] {
                weldIds[i] = existing
            } else {
                posMap[pk] = nextId
                weldIds[i] = nextId
                nextId += 1
            }
        }

        var edges = [EdgeKey: EdgeAccum](minimumCapacity: min(indexCount, 8192))
        var i = 0
        while i + 2 < indexCount {
            let ia = Int(indices[i])
            let ib = Int(indices[i + 1])
            let ic = Int(indices[i + 2])
            i += 3
            guard ia < vCount, ib < vCount, ic < vCount else { continue }
            let a = vertices[ia], b = vertices[ib], c = vertices[ic]
            let ux = b.x - a.x, uy = b.y - a.y, uz = b.z - a.z
            let vx = c.x - a.x, vy = c.y - a.y, vz = c.z - a.z
            var nx = uy * vz - uz * vy
            var ny = uz * vx - ux * vz
            var nz = ux * vy - uy * vx
            let len = sqrt(nx * nx + ny * ny + nz * nz)
            if len < 1e-7 { continue }
            nx /= len; ny /= len; nz /= len

            recordEdge(&edges, weldIds, ia, ib, nx, ny, nz)
            recordEdge(&edges, weldIds, ib, ic, nx, ny, nz)
            recordEdge(&edges, weldIds, ic, ia, nx, ny, nz)
        }

        var lineIndices = [UInt32]()
        lineIndices.reserveCapacity(min(edges.count * 2, maxEdgeIndicesPerMesh))
        for (_, rec) in edges where rec.count == 1 || rec.sharp {
            lineIndices.append(rec.v0)
            lineIndices.append(rec.v1)
            if lineIndices.count >= maxEdgeIndicesPerMesh { break }
        }
        guard !lineIndices.isEmpty else { return nil }

        let src = SCNGeometrySource(vertices: vertices)
        let data = lineIndices.withUnsafeBytes { Data($0) }
        let elem = SCNGeometryElement(
            data: data,
            primitiveType: .line,
            primitiveCount: lineIndices.count / 2,
            bytesPerIndex: MemoryLayout<UInt32>.size
        )
        let geom = SCNGeometry(sources: [src], elements: [elem])
        let mat = SCNMaterial()
        mat.lightingModel = .constant
        mat.diffuse.contents = UIColor(red: 0.12, green: 0.16, blue: 0.23, alpha: 0.72)
        mat.writesToDepthBuffer = false
        mat.readsFromDepthBuffer = true
        mat.shaderModifiers = [
            .geometry: edgeDepthBiasGeometryModifier,
            .fragment: sectionClipFragmentModifier,
        ]
        mat.setValue(Float(1e6), forKey: "u_sectionY")
        geom.materials = [mat]
        return geom
    }

    private static func recordEdge(
        _ edges: inout [EdgeKey: EdgeAccum],
        _ weldIds: [Int],
        _ a: Int,
        _ b: Int,
        _ nx: Float,
        _ ny: Float,
        _ nz: Float
    ) {
        let wa = weldIds[a], wb = weldIds[b]
        if wa == wb { return }
        let key = EdgeKey(lo: min(wa, wb), hi: max(wa, wb))
        if var existing = edges[key] {
            existing.count += 1
            let dot = existing.nx * nx + existing.ny * ny + existing.nz * nz
            if dot < creaseCosThreshold { existing.sharp = true }
            edges[key] = existing
        } else {
            edges[key] = EdgeAccum(v0: UInt32(a), v1: UInt32(b), nx: nx, ny: ny, nz: nz, count: 1, sharp: false)
        }
    }

    /// Creates a subtle architectural studio reference grid seated right below `minY`.
    static func buildStudioGroundGrid(minY: Float, radius: Float) -> SCNNode {
        let halfSpan = max(12.0, (radius * studioGridHalfSpanMultiplier / studioGridStepMeters).rounded(.up) * studioGridStepMeters)
        let steps = Int(halfSpan / studioGridStepMeters)
        let y = minY - 0.02
        var verts = [SCNVector3]()
        var idxs = [UInt32]()
        for s in -steps...steps {
            let offset = Float(s) * studioGridStepMeters
            let base = UInt32(verts.count)
            verts.append(SCNVector3(-halfSpan, y, offset))
            verts.append(SCNVector3(halfSpan, y, offset))
            idxs.append(base); idxs.append(base + 1)
            let base2 = UInt32(verts.count)
            verts.append(SCNVector3(offset, y, -halfSpan))
            verts.append(SCNVector3(offset, y, halfSpan))
            idxs.append(base2); idxs.append(base2 + 1)
        }
        let src = SCNGeometrySource(vertices: verts)
        let data = idxs.withUnsafeBytes { Data($0) }
        let elem = SCNGeometryElement(data: data, primitiveType: .line, primitiveCount: idxs.count / 2, bytesPerIndex: MemoryLayout<UInt32>.size)
        let geom = SCNGeometry(sources: [src], elements: [elem])
        let mat = SCNMaterial()
        mat.lightingModel = .constant
        mat.diffuse.contents = UIColor(red: 0.78, green: 0.82, blue: 0.87, alpha: 0.55)
        mat.writesToDepthBuffer = false
        geom.materials = [mat]
        let node = SCNNode(geometry: geom)
        node.name = "__bw_studio_grid__"
        return node
    }
}

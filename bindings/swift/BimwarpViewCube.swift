// Verbatim SwiftUI port of Bimwarp Native Viewer's `viewcube.rs` & `axis_triad.rs`.
//
// - ViewCube: Thick matte architectural compass ring band, grounded square contact shadow,
//   true 3D perspective-skewed planar `N / E / S / W` letters (depth-occluded behind cube),
//   luminous pearl-white to soft cool-grey vertical gradients, affine 3D face typography,
//   ZERO harsh solid borders, ONLY crisp 3D dashed wireframe edges drawn on top, idle opacity 0.68.
// - AxisTriad: Exact Native Viewer `+X` Blue `#2563EB`, `+Y` Green `#16A34A`, `+Z` Red `#EF4444`,
//   slate origin hub `#475569`, cylindrical rods + conical arrowheads, inverted white circular
//   badges with colored rings & bold colored letters, subtle `-X/-Y/-Z` caps, and tap-to-snap.

import SwiftUI
import simd

private func computeBimCameraBasis(yawRad: Float, pitchRad: Float) -> (right: SIMD3<Float>, up: SIMD3<Float>, fwd: SIMD3<Float>) {
    let cp = cos(pitchRad), sp = sin(pitchRad)
    let sy = sin(yawRad), cy = cos(yawRad)
    let fwd = SIMD3<Float>(-cp * sy, cp * cy, -sp)
    let right = SIMD3<Float>(cy, sy, 0)
    let up = simd_cross(right, fwd)
    return (right, up, fwd)
}

private func projectCubePt(
    _ p: SIMD3<Float>,
    right: SIMD3<Float>,
    up: SIMD3<Float>,
    fwd: SIMD3<Float>,
    cx: CGFloat,
    cy: CGFloat,
    scale: CGFloat
) -> (x: CGFloat, y: CGFloat, depth: Float) {
    let x = simd_dot(p, right)
    let y = simd_dot(p, up)
    let depth = -simd_dot(p, fwd)
    let persp = 1.0 / max(0.55, 1.0 - depth * 0.118)
    return (cx + CGFloat(x * persp) * scale, cy - CGFloat(y * persp) * scale, depth)
}

/// Interactive Native-Viewer-parity 3D ViewCube with Compass Ring & Planar N/E/S/W.
public struct BimwarpViewCubeOverlay: View {
    public let yawRad: Float
    public let pitchRad: Float
    public var onOrbitDelta: ((Float, Float) -> Void)? = nil
    public let onSelectPreset: (String) -> Void

    @State private var lastDrag: CGSize = .zero
    @State private var isDragging = false
    @State private var isPinchYielding = false

    private static let cubeSizePt: CGFloat = 104
    private static let ringZ: Float = -1.03
    private static let ringMidR: Float = 2.15
    private static let dragTapThresholdPt: CGFloat = 6
    private static let idleOpacity: Double = 0.68
    private static let activeOpacity: Double = 1.0

    public init(
        yawRad: Float,
        pitchRad: Float,
        onOrbitDelta: ((Float, Float) -> Void)? = nil,
        onSelectPreset: @escaping (String) -> Void
    ) {
        self.yawRad = yawRad
        self.pitchRad = pitchRad
        self.onOrbitDelta = onOrbitDelta
        self.onSelectPreset = onSelectPreset
    }

    private struct CubeFace {
        let label: String
        let preset: String
        let normal: SIMD3<Float>
        let uVec: SIMD3<Float>
        let vVec: SIMD3<Float>
        let shade: Double
    }

    private static let faces: [CubeFace] = [
        CubeFace(label: "TOP",   preset: "top",   normal: SIMD3(0, 0, 1),  uVec: SIMD3(1, 0, 0),  vVec: SIMD3(0, 1, 0),  shade: 1.000),
        CubeFace(label: "BTM",   preset: "btm",   normal: SIMD3(0, 0, -1), uVec: SIMD3(1, 0, 0),  vVec: SIMD3(0, -1, 0), shade: 0.885),
        CubeFace(label: "FRONT", preset: "front", normal: SIMD3(0, -1, 0), uVec: SIMD3(1, 0, 0),  vVec: SIMD3(0, 0, 1),  shade: 0.975),
        CubeFace(label: "BACK",  preset: "back",  normal: SIMD3(0, 1, 0),  uVec: SIMD3(-1, 0, 0), vVec: SIMD3(0, 0, 1),  shade: 0.935),
        CubeFace(label: "RIGHT", preset: "right", normal: SIMD3(1, 0, 0),  uVec: SIMD3(0, 1, 0),  vVec: SIMD3(0, 0, 1),  shade: 0.925),
        CubeFace(label: "LEFT",  preset: "left",  normal: SIMD3(-1, 0, 0), uVec: SIMD3(0, -1, 0), vVec: SIMD3(0, 0, 1),  shade: 0.955),
    ]

    private static let edges: [(SIMD3<Float>, SIMD3<Float>)] = [
        (SIMD3(-1, -1, -1), SIMD3(1, -1, -1)), (SIMD3(1, -1, -1), SIMD3(1, 1, -1)),
        (SIMD3(1, 1, -1), SIMD3(-1, 1, -1)),   (SIMD3(-1, 1, -1), SIMD3(-1, -1, -1)),
        (SIMD3(-1, -1, 1), SIMD3(1, -1, 1)),   (SIMD3(1, -1, 1), SIMD3(1, 1, 1)),
        (SIMD3(1, 1, 1), SIMD3(-1, 1, 1)),     (SIMD3(-1, 1, 1), SIMD3(-1, -1, 1)),
        (SIMD3(-1, -1, -1), SIMD3(-1, -1, 1)), (SIMD3(1, -1, -1), SIMD3(1, -1, 1)),
        (SIMD3(1, 1, -1), SIMD3(1, 1, 1)),     (SIMD3(-1, 1, -1), SIMD3(-1, 1, 1)),
    ]

    private struct Cardinal {
        let letter: String
        let preset: String
        let pos: SIMD3<Float>
        let uTan: SIMD3<Float>
        let vTan: SIMD3<Float>
    }

    private static let cardinals: [Cardinal] = [
        Cardinal(letter: "N", preset: "back",  pos: SIMD3(0, ringMidR, ringZ + 0.01),  uTan: SIMD3(-1, 0, 0), vTan: SIMD3(0, 1, 0)),
        Cardinal(letter: "S", preset: "front", pos: SIMD3(0, -ringMidR, ringZ + 0.01), uTan: SIMD3(1, 0, 0),  vTan: SIMD3(0, -1, 0)),
        Cardinal(letter: "E", preset: "right", pos: SIMD3(ringMidR, 0, ringZ + 0.01),  uTan: SIMD3(0, 1, 0),  vTan: SIMD3(1, 0, 0)),
        Cardinal(letter: "W", preset: "left",  pos: SIMD3(-ringMidR, 0, ringZ + 0.01), uTan: SIMD3(0, -1, 0), vTan: SIMD3(-1, 0, 0)),
    ]

    public var body: some View {
        Canvas { ctx, sz in
            let side = min(sz.width, sz.height)
            let cx = sz.width * 0.5
            let cy = sz.height * 0.48
            let scale = side * 0.172
            let (right, up, fwd) = computeBimCameraBasis(yawRad: yawRad, pitchRad: pitchRad)

            // 1. Thick matte compass ring band
            var ringPath = Path()
            let steps = 56
            for i in 0..<steps {
                let ang = Float(i) / Float(steps) * Float.pi * 2.0
                let pt = projectCubePt(SIMD3(cos(ang) * Self.ringMidR, sin(ang) * Self.ringMidR, Self.ringZ),
                                       right: right, up: up, fwd: fwd, cx: cx, cy: cy, scale: scale)
                if i == 0 { ringPath.move(to: CGPoint(x: pt.x, y: pt.y)) }
                else { ringPath.addLine(to: CGPoint(x: pt.x, y: pt.y)) }
            }
            ringPath.closeSubpath()
            ctx.stroke(ringPath, with: .color(Color(red: 178/255, green: 186/255, blue: 196/255, opacity: 0.57)),
                       style: StrokeStyle(lineWidth: side * 0.10, lineJoin: .round))

            // Grounded cube contact shadow
            let shPts: [SIMD3<Float>] = [
                SIMD3(-1.05, -1.05, Self.ringZ + 0.02), SIMD3(1.05, -1.05, Self.ringZ + 0.02),
                SIMD3(1.05, 1.05, Self.ringZ + 0.02),   SIMD3(-1.05, 1.05, Self.ringZ + 0.02),
            ]
            var shPath = Path()
            for (i, sp) in shPts.enumerated() {
                let p = projectCubePt(sp, right: right, up: up, fwd: fwd, cx: cx, cy: cy, scale: scale)
                if i == 0 { shPath.move(to: CGPoint(x: p.x, y: p.y)) }
                else { shPath.addLine(to: CGPoint(x: p.x, y: p.y)) }
            }
            shPath.closeSubpath()
            ctx.fill(shPath, with: .color(Color(red: 62/255, green: 72/255, blue: 86/255, opacity: 0.29)))

            func drawCardinal(_ cd: Cardinal) {
                let c = projectCubePt(cd.pos, right: right, up: up, fwd: fwd, cx: cx, cy: cy, scale: scale)
                let pu = projectCubePt(cd.pos + cd.uTan * 0.42, right: right, up: up, fwd: fwd, cx: cx, cy: cy, scale: scale)
                let pv = projectCubePt(cd.pos + cd.vTan * 0.42, right: right, up: up, fwd: fwd, cx: cx, cy: cy, scale: scale)
                let ux = pu.x - c.x, uy = pu.y - c.y
                let vx = pv.x - c.x, vy = pv.y - c.y
                guard abs(ux * vy - uy * vx) >= 0.8 else { return }
                let unit: CGFloat = 12.0
                var sub = ctx
                sub.concatenate(CGAffineTransform(a: ux / unit, b: uy / unit, c: vx / unit, d: vy / unit, tx: c.x, ty: c.y))
                let txt = Text(cd.letter).font(.system(size: 16, weight: .heavy)).foregroundColor(Color(red: 75/255, green: 85/255, blue: 99/255))
                sub.draw(txt, at: .zero, anchor: .center)
            }

            // Back-half cardinals
            for cd in Self.cardinals {
                let c = projectCubePt(cd.pos, right: right, up: up, fwd: fwd, cx: cx, cy: cy, scale: scale)
                if c.depth < 0 { drawCardinal(cd) }
            }

            // 2. Luminous Pearl-Silver Cube Faces + 3D Perspective Face Typography
            let visible: [(CubeFace, Float, [CGPoint])] = Self.faces.compactMap { face in
                guard simd_dot(face.normal, -fwd) > 0.015 else { return nil }
                let corners: [(Float, Float)] = [(-1, -1), (1, -1), (1, 1), (-1, 1)]
                var pts: [CGPoint] = []
                var depthSum: Float = 0
                for (su, sv) in corners {
                    let v = face.normal + face.uVec * su + face.vVec * sv
                    let p = projectCubePt(v, right: right, up: up, fwd: fwd, cx: cx, cy: cy, scale: scale)
                    pts.append(CGPoint(x: p.x, y: p.y))
                    depthSum += p.depth
                }
                return (face, depthSum * 0.25, pts)
            }.sorted { $0.1 < $1.1 }

            for (face, _, pts) in visible {
                var path = Path()
                path.move(to: pts[0]); path.addLine(to: pts[1]); path.addLine(to: pts[2]); path.addLine(to: pts[3]); path.closeSubpath()
                let minY = pts.map(\.y).min() ?? 0
                let maxY = max(minY + 1, pts.map(\.y).max() ?? 1)
                let hi = min(1.0, (252.0 / 255.0) * face.shade)
                let lo = min(1.0, (220.0 / 255.0) * face.shade)
                let grad = Gradient(colors: [
                    Color(red: hi, green: min(1.0, hi + 1/255), blue: min(1.0, hi + 2/255)),
                    Color(red: lo, green: min(1.0, lo + 2/255), blue: min(1.0, lo + 5/255)),
                ])
                ctx.fill(path, with: .linearGradient(grad, startPoint: CGPoint(x: cx, y: minY), endPoint: CGPoint(x: cx, y: maxY)))

                let pC = projectCubePt(face.normal, right: right, up: up, fwd: fwd, cx: cx, cy: cy, scale: scale)
                let pU = projectCubePt(face.normal + face.uVec, right: right, up: up, fwd: fwd, cx: cx, cy: cy, scale: scale)
                let pV = projectCubePt(face.normal - face.vVec, right: right, up: up, fwd: fwd, cx: cx, cy: cy, scale: scale)
                let ux = pU.x - pC.x, uy = pU.y - pC.y
                let vx = pV.x - pC.x, vy = pV.y - pC.y
                if abs(ux * vy - uy * vx) > 2.0 {
                    let halfTex: CGFloat = 256.0
                    let fontPx: CGFloat = face.label.count >= 5 ? 134 : (face.label.count == 4 ? 152 : 158)
                    let sxCond: CGFloat = face.label.count >= 5 ? 0.84 : (face.label.count == 4 ? 0.90 : 1.0)
                    var sub = ctx
                    sub.concatenate(CGAffineTransform(
                        a: (ux / halfTex) * sxCond, b: (uy / halfTex) * sxCond,
                        c: vx / halfTex, d: vy / halfTex, tx: pC.x, ty: pC.y))
                    let txt = Text(face.label).font(.system(size: fontPx, weight: .bold))
                        .foregroundColor(Color(red: 82/255, green: 92/255, blue: 104/255))
                    sub.draw(txt, at: .zero, anchor: .center)
                }
            }

            // 3. Crisp 3D Dashed Cube Edges (ZERO solid borders)
            let dashStyle = StrokeStyle(lineWidth: 1.05, lineCap: .round, dash: [3.8, 2.5])
            let dashCol = Color(red: 92/255, green: 102/255, blue: 114/255, opacity: 0.88)
            for (va, vb) in Self.edges {
                let mid = (va + vb) * 0.5
                var vis = false
                if abs(mid.x) > 0.5 && (mid.x * -fwd.x) > -0.05 { vis = true }
                if abs(mid.y) > 0.5 && (mid.y * -fwd.y) > -0.05 { vis = true }
                if abs(mid.z) > 0.5 && (mid.z * -fwd.z) > -0.05 { vis = true }
                if !vis { continue }
                let pa = projectCubePt(va, right: right, up: up, fwd: fwd, cx: cx, cy: cy, scale: scale)
                let pb = projectCubePt(vb, right: right, up: up, fwd: fwd, cx: cx, cy: cy, scale: scale)
                var ep = Path()
                ep.move(to: CGPoint(x: pa.x, y: pa.y))
                ep.addLine(to: CGPoint(x: pb.x, y: pb.y))
                ctx.stroke(ep, with: .color(dashCol), style: dashStyle)
            }

            // Front-half cardinals
            for cd in Self.cardinals {
                let c = projectCubePt(cd.pos, right: right, up: up, fwd: fwd, cx: cx, cy: cy, scale: scale)
                if c.depth >= 0 { drawCardinal(cd) }
            }
        }
        .frame(width: Self.cubeSizePt, height: Self.cubeSizePt)
        .opacity(isDragging ? Self.activeOpacity : Self.idleOpacity)
        .contentShape(Circle())
        // Use simultaneous gestures so 2-finger pinch-zoom on iPhone/iPad is NEVER swallowed
        // when one finger touches near the top-right ViewCube overlay.
        .simultaneousGesture(
            MagnificationGesture()
                .onChanged { _ in
                    isPinchYielding = true
                    isDragging = false
                    lastDrag = .zero
                }
                .onEnded { _ in
                    isPinchYielding = false
                    isDragging = false
                    lastDrag = .zero
                }
        )
        .simultaneousGesture(
            DragGesture(minimumDistance: 0)
                .onChanged { val in
                    guard !isPinchYielding else { return }
                    let travel = hypot(val.translation.width, val.translation.height)
                    if travel > Self.dragTapThresholdPt {
                        isDragging = true
                        let dx = Float(val.translation.width - lastDrag.width)
                        let dy = Float(val.translation.height - lastDrag.height)
                        onOrbitDelta?(dx, dy)
                    }
                    lastDrag = val.translation
                }
                .onEnded { val in
                    let yielded = isPinchYielding
                    let travel = hypot(val.translation.width, val.translation.height)
                    lastDrag = .zero
                    isDragging = false
                    guard !yielded else { return }
                    if travel <= Self.dragTapThresholdPt {
                        let normYaw = abs(yawRad.truncatingRemainder(dividingBy: .pi * 2))
                        if pitchRad > 1.15 {
                            onSelectPreset("iso")
                        } else if normYaw < 0.25 {
                            onSelectPreset("right")
                        } else if abs(normYaw - .pi * 0.5) < 0.25 {
                            onSelectPreset("top")
                        } else {
                            onSelectPreset("front")
                        }
                    }
                }
        )
    }
}

/// Verbatim Native Viewer Bottom-Left 3D Coordinate Axis Triad (`axis_triad.rs`).
public struct BimwarpAxisTriadOverlay: View {
    public let yawRad: Float
    public let pitchRad: Float
    public var onSelectPreset: ((String) -> Void)? = nil

    private static let triadSizePt: CGFloat = 92

    public init(yawRad: Float, pitchRad: Float, onSelectPreset: ((String) -> Void)? = nil) {
        self.yawRad = yawRad
        self.pitchRad = pitchRad
        self.onSelectPreset = onSelectPreset
    }

    private struct AxisTip {
        let label: String
        let preset: String
        let dir: SIMD3<Float>
        let positive: Bool
        let color: Color
    }

    private static let tips: [AxisTip] = [
        AxisTip(label: "X",  preset: "right", dir: SIMD3(1, 0, 0),  positive: true,  color: Color(red: 37/255, green: 99/255, blue: 235/255)),
        AxisTip(label: "Y",  preset: "back",  dir: SIMD3(0, 1, 0),  positive: true,  color: Color(red: 22/255, green: 163/255, blue: 74/255)),
        AxisTip(label: "Z",  preset: "top",   dir: SIMD3(0, 0, 1),  positive: true,  color: Color(red: 239/255, green: 68/255, blue: 68/255)),
        AxisTip(label: "-X", preset: "left",  dir: SIMD3(-1, 0, 0), positive: false, color: Color(red: 37/255, green: 99/255, blue: 235/255)),
        AxisTip(label: "-Y", preset: "front", dir: SIMD3(0, -1, 0), positive: false, color: Color(red: 22/255, green: 163/255, blue: 74/255)),
        AxisTip(label: "-Z", preset: "btm",   dir: SIMD3(0, 0, -1), positive: false, color: Color(red: 239/255, green: 68/255, blue: 68/255)),
    ]

    public var body: some View {
        Canvas { ctx, sz in
            let side = min(sz.width, sz.height)
            let cx = sz.width * 0.5
            let cy = sz.height * 0.5
            let posArm = side * 0.34
            let negArm = posArm * (0.78 / 1.16)
            let rodRatio: CGFloat = 0.82 / 1.16
            let tipRatio: CGFloat = (0.82 + 0.20 * 0.65) / 1.16
            let (right, up, fwd) = computeBimCameraBasis(yawRad: yawRad, pitchRad: pitchRad)

            let sorted: [(AxisTip, CGFloat, CGFloat, Float)] = Self.tips.map { t in
                let rScale = t.positive ? posArm : negArm
                let sx = cx + CGFloat(simd_dot(t.dir, right)) * rScale
                let sy = cy - CGFloat(simd_dot(t.dir, up)) * rScale
                let depth = -simd_dot(t.dir, fwd)
                return (t, sx, sy, depth)
            }.sorted { $0.3 < $1.3 }

            let hubCol = Color(red: 71/255, green: 85/255, blue: 105/255)
            var hubDrawn = false

            for (tip, sx, sy, depth) in sorted {
                if !hubDrawn && depth >= 0 {
                    ctx.fill(Path(ellipseIn: CGRect(x: cx - 2.8, y: cy - 2.8, width: 5.6, height: 5.6)), with: .color(hubCol))
                    hubDrawn = true
                }
                if tip.positive {
                    let dx = sx - cx, dy = sy - cy
                    let len = hypot(dx, dy)
                    if len > 2.5 {
                        let ux = dx / len, uy = dy / len
                        let sEndX = cx + dx * rodRatio, sEndY = cy + dy * rodRatio
                        let tEndX = cx + dx * tipRatio, tEndY = cy + dy * tipRatio
                        var rod = Path()
                        rod.move(to: CGPoint(x: cx + ux * 2.0, y: cy + uy * 2.0))
                        rod.addLine(to: CGPoint(x: sEndX, y: sEndY))
                        ctx.stroke(rod, with: .color(tip.color), style: StrokeStyle(lineWidth: 2.4, lineCap: .round))

                        if len > 9.0 {
                            let pxn = -uy, pyn = ux
                            let hw: CGFloat = 3.0
                            var cone = Path()
                            cone.move(to: CGPoint(x: tEndX, y: tEndY))
                            cone.addLine(to: CGPoint(x: sEndX + pxn * hw, y: sEndY + pyn * hw))
                            cone.addLine(to: CGPoint(x: sEndX - pxn * hw, y: sEndY - pyn * hw))
                            cone.closeSubpath()
                            ctx.fill(cone, with: .color(tip.color))
                        }
                    }
                    let rad: CGFloat = 9.5
                    let rect = CGRect(x: sx - rad, y: sy - rad, width: rad * 2, height: rad * 2)
                    ctx.fill(Path(ellipseIn: rect), with: .color(.white))
                    ctx.stroke(Path(ellipseIn: rect), with: .color(tip.color), lineWidth: 1.9)
                    ctx.draw(Text(tip.label).font(.system(size: 10.5, weight: .heavy)).foregroundColor(tip.color),
                             at: CGPoint(x: sx, y: sy), anchor: .center)
                } else {
                    let rad: CGFloat = 4.6
                    let rect = CGRect(x: sx - rad, y: sy - rad, width: rad * 2, height: rad * 2)
                    ctx.fill(Path(ellipseIn: rect), with: .color(Color.white.opacity(0.82)))
                    ctx.stroke(Path(ellipseIn: rect), with: .color(tip.color.opacity(0.84)), lineWidth: 1.5)
                }
            }
            if !hubDrawn {
                ctx.fill(Path(ellipseIn: CGRect(x: cx - 2.8, y: cy - 2.8, width: 5.6, height: 5.6)), with: .color(hubCol))
            }
        }
        .frame(width: Self.triadSizePt, height: Self.triadSizePt)
        .allowsHitTesting(false)
    }
}

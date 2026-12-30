// Exact 1:1 SwiftUI port of Bimwarp Viewer's `CadDockIcons.tsx` & `SectionCutawayGlyph`.
//
// Uses the exact 24x24 viewBox coordinates, 1.55 primary stroke weight, 1.30 fine-detail
// stroke weight, round caps/joins, and dashed hidden-line conventions used by Bimwarp Web
// and Native Viewers (Antigravity / Apple SF Symbols hairline standard).
// Brand mark is strictly flat `#0071E3` (zero gradients, zero drop shadows).

import SwiftUI

/// Exact Bimwarp Viewer Daylight palette tokens (synced with `cde-web/src/index.css`).
public enum BimwarpTheme {
    public static let brandBlue = Color(red: 0, green: 113.0 / 255.0, blue: 227.0 / 255.0)
    public static let inkPrimary = Color(red: 15.0 / 255.0, green: 23.0 / 255.0, blue: 42.0 / 255.0)
    public static let inkSecondary = Color(red: 90.0 / 255.0, green: 96.0 / 255.0, blue: 108.0 / 255.0)
    public static let hairlineBorder = Color(red: 15.0 / 255.0, green: 23.0 / 255.0, blue: 42.0 / 255.0).opacity(0.11)
    public static let surfaceWhite = Color.white
    public static let surfaceSubtle = Color(red: 15.0 / 255.0, green: 23.0 / 255.0, blue: 42.0 / 255.0).opacity(0.055)
    public static let canvasBg = Color(red: 242.0 / 255.0, green: 245.0 / 255.0, blue: 249.0 / 255.0)
}

public enum BimwarpToolGlyph: String, Sendable {
    case modelTree      // IconCadLayers
    case properties     // IconPropertiesInspector
    case levels         // IconFloorSlice
    case fitView        // IconFitToView
    case sectionCut     // SectionCutawayGlyph
    case measure        // IconMeasureRuler
    case xrayGhost      // IconGhost3D
    case explode        // IconExplode3D
    case orbit3d        // IconOrbit3D
    case resetView      // IconResetView
    case settings       // IconSettingsSliders
    case moreDots       // IconMoreDots
    case projection     // IconProjectionCube
    case colorize       // Hairline Palette
    case search         // Optical lens
    case close          // Hairline X
    case eyeOff         // Hairline eye-off
    case walk3d         // IconWalk3D
    case play           // Auto Walk play
    case pause          // Auto Walk pause
}

/// Flat `#0071E3` seamless 2-path Bimwarp brand mark (zero gradient, zero drop shadow).
public struct BimwarpFlatLogoView: View {
    public var size: CGFloat = 22

    public init(size: CGFloat = 22) {
        self.size = size
    }

    public var body: some View {
        Canvas { ctx, sz in
            let s = min(sz.width, sz.height) / 64.0
            let ox = (sz.width - 64.0 * s) * 0.5
            let oy = (sz.height - 64.0 * s) * 0.5
            let pt: (CGFloat, CGFloat) -> CGPoint = { x, y in CGPoint(x: ox + x * s, y: oy + y * s) }
            let brand = Color(red: 0, green: 113.0 / 255.0, blue: 227.0 / 255.0)

            var p1 = Path()
            p1.move(to: pt(15, 10))
            p1.addLine(to: pt(41.5, 10))
            p1.addCurve(to: pt(51.3, 21.8), control1: pt(48.8, 10), control2: pt(52.8, 14.5))
            p1.addCurve(to: pt(42.3, 31.3), control1: pt(50.3, 26.8), control2: pt(47.0, 30.1))
            p1.addLine(to: pt(42.3, 31.7))
            p1.addCurve(to: pt(48.5, 43.3), control1: pt(47.3, 33.1), control2: pt(49.8, 37.2))
            p1.addCurve(to: pt(33.0, 55), control1: pt(46.9, 50.8), control2: pt(41.2, 55))
            p1.addLine(to: pt(6.5, 55))
            p1.addLine(to: pt(8.5, 45.4))
            p1.addLine(to: pt(31.5, 45.4))
            p1.addCurve(to: pt(37.9, 40.9), control1: pt(35.0, 45.4), control2: pt(37.3, 43.8))
            p1.addCurve(to: pt(33.3, 36.4), control1: pt(38.5, 38.0), control2: pt(36.8, 36.4))
            p1.addLine(to: pt(20.2, 36.4))
            p1.addLine(to: pt(22.1, 27.6))
            p1.addLine(to: pt(35.0, 27.6))
            p1.addCurve(to: pt(41.0, 23.4), control1: pt(38.3, 27.6), control2: pt(40.4, 26.1))
            p1.addCurve(to: pt(36.7, 19.3), control1: pt(41.5, 20.8), control2: pt(39.9, 19.3))
            p1.addLine(to: pt(13.1, 19.3))
            p1.closeSubpath()
            ctx.fill(p1, with: .color(brand))

            var p2 = Path()
            p2.move(to: pt(11.3, 27.6))
            p2.addLine(to: pt(19.6, 27.6))
            p2.addLine(to: pt(16.0, 44.0))
            p2.addLine(to: pt(7.7, 44.0))
            p2.closeSubpath()
            ctx.fill(p2, with: .color(brand))
        }
        .frame(width: size, height: size)
    }
}

/// Exact 24x24 viewer vector icon matching `CadDockIcons.tsx` (`1.55` / `1.30` engineering stroke).
public struct BimwarpGlyphView: View {
    public let glyph: BimwarpToolGlyph
    public var size: CGFloat = 21
    public var color: Color = Color(red: 15.0 / 255.0, green: 23.0 / 255.0, blue: 42.0 / 255.0)

    public init(_ glyph: BimwarpToolGlyph, size: CGFloat = 21, color: Color = Color(red: 15.0 / 255.0, green: 23.0 / 255.0, blue: 42.0 / 255.0)) {
        self.glyph = glyph
        self.size = size
        self.color = color
    }

    public var body: some View {
        Canvas { ctx, sz in
            let side = min(sz.width, sz.height)
            let s = side / 24.0
            let ox = (sz.width - side) * 0.5
            let oy = (sz.height - side) * 0.5
            let p: (CGFloat, CGFloat) -> CGPoint = { x, y in CGPoint(x: ox + x * s, y: oy + y * s) }
            let r: (CGFloat, CGFloat, CGFloat, CGFloat) -> CGRect = { x, y, w, h in
                CGRect(x: ox + x * s, y: oy + y * s, width: w * s, height: h * s)
            }
            let primary = StrokeStyle(lineWidth: 1.55 * s, lineCap: .round, lineJoin: .round)
            let fine = StrokeStyle(lineWidth: 1.30 * s, lineCap: .round, lineJoin: .round)
            let dashed = StrokeStyle(lineWidth: 1.30 * s, lineCap: .round, lineJoin: .round, dash: [2.0 * s, 2.2 * s])

            func strokeLine(_ x1: CGFloat, _ y1: CGFloat, _ x2: CGFloat, _ y2: CGFloat, style: StrokeStyle = primary, opacity: Double = 1.0) {
                var path = Path()
                path.move(to: p(x1, y1))
                path.addLine(to: p(x2, y2))
                ctx.stroke(path, with: .color(color.opacity(opacity)), style: style)
            }

            switch glyph {
            case .modelTree:
                // Exact IconCadLayers
                var top = Path()
                top.move(to: p(12, 4)); top.addLine(to: p(20, 8.2)); top.addLine(to: p(12, 12.4)); top.addLine(to: p(4, 8.2)); top.closeSubpath()
                ctx.stroke(top, with: .color(color), style: primary)
                var mid = Path()
                mid.move(to: p(4, 12.2)); mid.addLine(to: p(12, 16.4)); mid.addLine(to: p(20, 12.2))
                ctx.stroke(mid, with: .color(color), style: primary)
                var bot = Path()
                bot.move(to: p(4, 16)); bot.addLine(to: p(12, 20.2)); bot.addLine(to: p(20, 16))
                ctx.stroke(bot, with: .color(color), style: primary)

            case .properties:
                // Exact IconPropertiesInspector
                ctx.stroke(Path(roundedRect: r(3.8, 4.2, 16.4, 15.6), cornerRadius: 2.4 * s), with: .color(color), style: primary)
                strokeLine(3.8, 9, 20.2, 9)
                strokeLine(10.2, 9, 10.2, 19.8)
                strokeLine(6.8, 12.8, 7.8, 12.8)
                strokeLine(13, 12.8, 17.2, 12.8)
                strokeLine(6.8, 16, 7.8, 16)
                strokeLine(13, 16, 16.4, 16)

            case .levels:
                // Exact IconFloorSlice
                strokeLine(5.2, 4.5, 5.2, 19.5, opacity: 0.6)
                strokeLine(3.8, 7, 6.6, 7, style: fine)
                strokeLine(3.8, 12, 6.6, 12, style: fine)
                strokeLine(3.8, 17, 6.6, 17, style: fine)
                strokeLine(9.4, 7, 19.6, 7)
                strokeLine(9.4, 12, 19.6, 12)
                strokeLine(9.4, 17, 19.6, 17)
                var arrow = Path()
                arrow.move(to: p(16.6, 10.2)); arrow.addLine(to: p(18.4, 12)); arrow.addLine(to: p(16.6, 13.8))
                ctx.stroke(arrow, with: .color(color), style: fine)

            case .fitView:
                // Exact IconFitToView
                for pts in [
                    (p(4, 8.5), p(4, 4), p(8.5, 4)),
                    (p(15.5, 4), p(20, 4), p(20, 8.5)),
                    (p(20, 15.5), p(20, 20), p(15.5, 20)),
                    (p(8.5, 20), p(4, 20), p(4, 15.5)),
                ] {
                    var br = Path()
                    br.move(to: pts.0)
                    br.addQuadCurve(to: pts.2, control: pts.1)
                    ctx.stroke(br, with: .color(color), style: primary)
                }
                ctx.stroke(Path(roundedRect: r(8.2, 8.8, 7.6, 6.4), cornerRadius: 1.0 * s), with: .color(color), style: primary)

            case .sectionCut:
                // Exact SectionCutawayGlyph
                var upper = Path()
                upper.move(to: p(6.2, 8.2)); upper.addLine(to: p(12, 4.8)); upper.addLine(to: p(17.8, 8.2))
                ctx.stroke(upper, with: .color(color.opacity(0.6)), style: dashed)
                var plane = Path()
                plane.move(to: p(3.4, 11.4)); plane.addLine(to: p(12, 15.8)); plane.addLine(to: p(20.6, 11.4)); plane.addLine(to: p(12, 7)); plane.closeSubpath()
                ctx.stroke(plane, with: .color(color), style: primary)
                var lower = Path()
                lower.move(to: p(5.8, 12.9)); lower.addLine(to: p(5.8, 16.8)); lower.addLine(to: p(12, 20.3)); lower.addLine(to: p(18.2, 16.8)); lower.addLine(to: p(18.2, 12.9))
                ctx.stroke(lower, with: .color(color), style: primary)
                strokeLine(12, 15.8, 12, 20.3)

            case .measure:
                // Exact IconMeasureRuler
                var ruler = Path()
                ruler.move(to: p(16.2, 3.8)); ruler.addLine(to: p(20.2, 7.8)); ruler.addLine(to: p(7.8, 20.2)); ruler.addLine(to: p(3.8, 16.2)); ruler.closeSubpath()
                ctx.stroke(ruler, with: .color(color), style: primary)
                strokeLine(13.6, 6.4, 15.4, 8.2, style: fine)
                strokeLine(11.1, 8.9, 12.6, 10.4, style: fine)
                strokeLine(8.6, 11.4, 10.4, 13.2, style: fine)
                strokeLine(6.1, 13.9, 7.6, 15.4, style: fine)

            case .xrayGhost:
                // Exact IconGhost3D
                ctx.stroke(Path(roundedRect: r(4.5, 8.8, 10.7, 10.7), cornerRadius: 0.9 * s), with: .color(color), style: primary)
                var outer = Path()
                outer.move(to: p(4.8, 9)); outer.addLine(to: p(8.9, 4.5)); outer.addLine(to: p(19.5, 4.5)); outer.addLine(to: p(19.5, 15.1)); outer.addLine(to: p(15, 19.3))
                ctx.stroke(outer, with: .color(color), style: primary)
                strokeLine(15, 9, 19.5, 4.5)
                var hidden = Path()
                hidden.move(to: p(8.9, 4.5)); hidden.addLine(to: p(8.9, 15.1)); hidden.addLine(to: p(19.5, 15.1))
                ctx.stroke(hidden, with: .color(color.opacity(0.7)), style: dashed)
                strokeLine(8.9, 15.1, 4.7, 19.3, style: dashed, opacity: 0.7)

            case .explode:
                // Exact IconExplode3D
                for y in [CGFloat(3.1), 9.6, 16.1] {
                    var slab = Path()
                    slab.move(to: p(12, y)); slab.addLine(to: p(19.4, y + 2.4)); slab.addLine(to: p(12, y + 4.8)); slab.addLine(to: p(4.6, y + 2.4)); slab.closeSubpath()
                    ctx.stroke(slab, with: .color(color), style: primary)
                }

            case .orbit3d:
                // Exact IconOrbit3D
                ctx.stroke(Path(ellipseIn: r(8.6, 8.6, 6.8, 6.8)), with: .color(color), style: primary)
                let ring = Path(ellipseIn: r(3, 7.8, 18, 8.4))
                let center = p(12, 12)
                let tf = CGAffineTransform(translationX: center.x, y: center.y)
                    .rotated(by: -24.0 * .pi / 180.0)
                    .translatedBy(x: -center.x, y: -center.y)
                ctx.stroke(ring.applying(tf), with: .color(color), style: primary)
                ctx.fill(Path(ellipseIn: r(17.8, 7.2, 3.0, 3.0)), with: .color(color))

            case .resetView:
                // Exact IconResetView
                var arc = Path()
                arc.addArc(center: p(12, 12), radius: 7.4 * s, startAngle: .degrees(192), endAngle: .degrees(482), clockwise: false)
                ctx.stroke(arc, with: .color(color), style: primary)
                var head = Path()
                head.move(to: p(4.5, 6.2)); head.addLine(to: p(4.5, 10.8)); head.addLine(to: p(9.1, 10.8))
                ctx.stroke(head, with: .color(color), style: primary)
                ctx.fill(Path(ellipseIn: r(10.5, 10.5, 3.0, 3.0)), with: .color(color))

            case .settings:
                // Exact IconSettingsSliders
                strokeLine(4, 7, 8.8, 7); strokeLine(13.2, 7, 20, 7)
                ctx.stroke(Path(ellipseIn: r(8.8, 4.8, 4.4, 4.4)), with: .color(color), style: primary)
                strokeLine(4, 12, 14.8, 12); strokeLine(19.2, 12, 20, 12)
                ctx.stroke(Path(ellipseIn: r(14.8, 9.8, 4.4, 4.4)), with: .color(color), style: primary)
                strokeLine(4, 17, 6.8, 17); strokeLine(11.2, 17, 20, 17)
                ctx.stroke(Path(ellipseIn: r(6.8, 14.8, 4.4, 4.4)), with: .color(color), style: primary)

            case .moreDots:
                // Exact IconMoreDots
                for cx in [CGFloat(6.2), 12.0, 17.8] {
                    ctx.fill(Path(ellipseIn: r(cx - 1.45, 12 - 1.45, 2.9, 2.9)), with: .color(color))
                }

            case .projection:
                // Exact IconProjectionCube
                var hex = Path()
                hex.move(to: p(12, 4)); hex.addLine(to: p(19, 7.8)); hex.addLine(to: p(19, 16.2)); hex.addLine(to: p(12, 20)); hex.addLine(to: p(5, 16.2)); hex.addLine(to: p(5, 7.8)); hex.closeSubpath()
                ctx.stroke(hex, with: .color(color), style: primary)
                strokeLine(12, 12, 19, 7.8); strokeLine(12, 12, 5, 7.8); strokeLine(12, 12, 12, 20)

            case .colorize:
                ctx.stroke(Path(ellipseIn: r(4.2, 4.2, 15.6, 15.6)), with: .color(color), style: primary)
                for dot in [(CGFloat(9.2), CGFloat(9.5)), (13.8, 8.8), (15.6, 12.6), (10.0, 14.5)] {
                    ctx.fill(Path(ellipseIn: r(dot.0 - 1.1, dot.1 - 1.1, 2.2, 2.2)), with: .color(color))
                }

            case .search:
                ctx.stroke(Path(ellipseIn: r(4.3, 4.3, 13.0, 13.0)), with: .color(color), style: primary)
                strokeLine(15.6, 15.6, 19.8, 19.8)

            case .close:
                strokeLine(6.5, 6.5, 17.5, 17.5)
                strokeLine(17.5, 6.5, 6.5, 17.5)

            case .eyeOff:
                var eye = Path()
                eye.move(to: p(3.5, 12))
                eye.addQuadCurve(to: p(20.5, 12), control: p(12, 5.2))
                eye.addQuadCurve(to: p(3.5, 12), control: p(12, 18.8))
                ctx.stroke(eye, with: .color(color), style: fine)
                strokeLine(4.5, 4.5, 19.5, 19.5, style: fine)

            case .walk3d:
                ctx.stroke(Path(ellipseIn: r(5.5, 4.0, 4.6, 7.2)), with: .color(color), style: primary)
                ctx.stroke(Path(roundedRect: r(6.3, 13.4, 2.8, 2.4), cornerRadius: 1.1 * s), with: .color(color), style: primary)
                ctx.stroke(Path(ellipseIn: r(13.9, 8.2, 4.6, 7.2)), with: .color(color), style: primary)
                ctx.stroke(Path(roundedRect: r(14.7, 17.6, 2.8, 2.4), cornerRadius: 1.1 * s), with: .color(color), style: primary)

            case .play:
                var tri = Path()
                tri.move(to: p(8, 5.8)); tri.addLine(to: p(18.5, 12)); tri.addLine(to: p(8, 18.2)); tri.closeSubpath()
                ctx.fill(tri, with: .color(color))

            case .pause:
                ctx.fill(Path(roundedRect: r(6.8, 5.8, 3.4, 12.4), cornerRadius: 1.0 * s), with: .color(color))
                ctx.fill(Path(roundedRect: r(13.8, 5.8, 3.4, 12.4), cornerRadius: 1.0 * s), with: .color(color))
            }
        }
        .frame(width: size, height: size)
    }
}

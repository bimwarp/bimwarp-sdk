import SwiftUI

/// Verbatim SwiftUI port of Bimwarp Native Viewer's Antigravity Flat-Hairline Settings Panel
/// (`settings_display.rs` + `StudioSettingsPanel.tsx`).
/// Pure `#FFFFFF` surface, `1pt #E2E6ED` hairline border, ZERO drop shadow, 3-way segmented control
/// (`Visuals` | `Navigation` | `Display`), and real live toggles wired to the 3D Metal/SceneKit renderer.
struct BimwarpSettingsSheet: View {
    @Binding var showEdges: Bool
    @Binding var ghostMode: Bool
    @Binding var smartColorize: Bool
    @Binding var showViewCube: Bool
    @Binding var showAxisTriad: Bool
    @Binding var showTopBar: Bool

    let onSelectPreset: (String) -> Void
    let onRestoreDefaults: () -> Void
    let onClose: () -> Void

    @State private var activeTab = 0 // 0 = Visuals, 1 = Navigation, 2 = Display

    private static let borderColor = Color(red: 226/255, green: 230/255, blue: 237/255)
    private static let dividerColor = Color(red: 232/255, green: 235/255, blue: 240/255)
    private static let subtleBg = Color(red: 243/255, green: 245/255, blue: 248/255)
    private static let accentBlue = Color(red: 37/255, green: 115/255, blue: 235/255)

    var body: some View {
        VStack(spacing: 0) {
            // Flat-hairline Header
            HStack(spacing: 8) {
                BimwarpGlyphView(.settings, size: 17, color: Self.accentBlue)
                Text("Viewer Settings")
                    .font(.system(size: 13.5, weight: .semibold))
                    .foregroundColor(BimwarpTheme.inkPrimary)
                Spacer()
                Button("Defaults") { onRestoreDefaults() }
                    .font(.system(size: 11.5, weight: .semibold))
                    .foregroundColor(Self.accentBlue)
                    .padding(.horizontal, 9).padding(.vertical, 4)
                    .background(Self.accentBlue.opacity(0.09))
                    .clipShape(Capsule())
                Button(action: onClose) {
                    BimwarpGlyphView(.close, size: 15, color: BimwarpTheme.inkSecondary)
                        .frame(width: 28, height: 28)
                }
            }
            .padding(.horizontal, 14)
            .padding(.top, 11)
            .padding(.bottom, 9)

            // 3-Way Segmented Control
            HStack(spacing: 3) {
                segItem("Visuals", idx: 0)
                segItem("Navigation", idx: 1)
                segItem("Display", idx: 2)
            }
            .padding(3)
            .background(Self.subtleBg)
            .cornerRadius(9)
            .padding(.horizontal, 12)
            .padding(.bottom, 10)

            Rectangle().fill(Self.dividerColor).frame(height: 1)

            ScrollView {
                VStack(alignment: .leading, spacing: 10) {
                    if activeTab == 0 {
                        sectionCaption("VISUAL STYLE")
                        let shadedEdges = showEdges && !ghostMode && !smartColorize
                        let shadedOnly = !showEdges && !ghostMode && !smartColorize
                        HStack(spacing: 6) {
                            styleCard("Shaded + Edges", desc: "Crisp B-Rep creases", active: shadedEdges) {
                                showEdges = true; ghostMode = false; smartColorize = false
                            }
                            styleCard("Shaded", desc: "Smooth architectural", active: shadedOnly) {
                                showEdges = false; ghostMode = false; smartColorize = false
                            }
                        }
                        HStack(spacing: 6) {
                            styleCard("X-Ray Ghost", desc: "Translucent structure", active: ghostMode) {
                                ghostMode.toggle()
                            }
                            styleCard("Category Color", desc: "Color by IFC class", active: smartColorize) {
                                smartColorize.toggle()
                            }
                        }
                        groupedCard {
                            toggleRow("CAD Crease Edges", hint: "24 deg B-Rep technical outlines", isOn: $showEdges)
                        }
                    } else if activeTab == 1 {
                        sectionCaption("CAMERA PRESETS")
                        HStack(spacing: 6) {
                            ForEach([("ISO", "iso"), ("Top", "top"), ("Front", "front"), ("Right", "right")], id: \.0) { lbl, key in
                                Button(lbl) { onSelectPreset(key) }
                                    .font(.system(size: 12, weight: .semibold))
                                    .foregroundColor(BimwarpTheme.inkPrimary)
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 7)
                                    .background(Self.subtleBg)
                                    .overlay(RoundedRectangle(cornerRadius: 8).stroke(Self.dividerColor, lineWidth: 1))
                                    .cornerRadius(8)
                            }
                        }
                        sectionCaption("VIEWPORT GIZMOS")
                        groupedCard {
                            toggleRow("3D ViewCube & Compass", hint: "Top-right orientation cube", isOn: $showViewCube)
                            Rectangle().fill(Self.dividerColor).frame(height: 1)
                            toggleRow("XYZ Axis Triad", hint: "Bottom-left coordinate gizmo", isOn: $showAxisTriad)
                        }
                    } else {
                        sectionCaption("SDK OVERLAY CHROME")
                        groupedCard {
                            toggleRow("Top Header Bar", hint: "Optional model bar (hidden by default)", isOn: $showTopBar)
                            Rectangle().fill(Self.dividerColor).frame(height: 1)
                            toggleRow("CAD Crease Edges", hint: "Technical edge lines over geometry", isOn: $showEdges)
                            Rectangle().fill(Self.dividerColor).frame(height: 1)
                            toggleRow("X-Ray Ghost Mode", hint: "See interior MEP & structure", isOn: $ghostMode)
                        }
                    }
                }
                .padding(.horizontal, 12)
                .padding(.vertical, 10)
            }
            .frame(maxHeight: 225)
            .padding(.bottom, 10)
        }
        .background(Color.white)
        .overlay(RoundedRectangle(cornerRadius: 14).stroke(Self.borderColor, lineWidth: 1))
        .cornerRadius(14)
    }

    private func segItem(_ title: String, idx: Int) -> some View {
        let active = activeTab == idx
        return Button(title) { activeTab = idx }
            .font(.system(size: 11.5, weight: active ? .semibold : .medium))
            .foregroundColor(active ? BimwarpTheme.inkPrimary : BimwarpTheme.inkSecondary)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 5)
            .background(active ? Color.white : Color.clear)
            .overlay(RoundedRectangle(cornerRadius: 7).stroke(active ? Self.borderColor : Color.clear, lineWidth: 1))
            .cornerRadius(7)
    }

    private func sectionCaption(_ text: String) -> some View {
        Text(text)
            .font(.system(size: 10, weight: .bold))
            .foregroundColor(BimwarpTheme.inkSecondary)
            .padding(.leading, 2)
    }

    private func styleCard(_ title: String, desc: String, active: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundColor(active ? Self.accentBlue : BimwarpTheme.inkPrimary)
                Text(desc)
                    .font(.system(size: 10.5))
                    .foregroundColor(BimwarpTheme.inkSecondary)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, 10).padding(.vertical, 8)
            .background(active ? Self.accentBlue.opacity(0.09) : Self.subtleBg)
            .overlay(RoundedRectangle(cornerRadius: 9).stroke(active ? Self.accentBlue : Self.dividerColor, lineWidth: 1))
            .cornerRadius(9)
        }
    }

    private func groupedCard<Content: View>(@ViewBuilder content: () -> Content) -> some View {
        VStack(spacing: 0) { content() }
            .background(Color.white)
            .overlay(RoundedRectangle(cornerRadius: 10).stroke(Self.borderColor, lineWidth: 1))
            .cornerRadius(10)
    }

    private func toggleRow(_ title: String, hint: String, isOn: Binding<Bool>) -> some View {
        HStack {
            VStack(alignment: .leading, spacing: 1) {
                Text(title).font(.system(size: 12.5, weight: .semibold)).foregroundColor(BimwarpTheme.inkPrimary)
                Text(hint).font(.system(size: 10.5)).foregroundColor(BimwarpTheme.inkSecondary)
            }
            Spacer()
            Toggle("", isOn: isOn)
                .labelsHidden()
                .tint(Self.accentBlue)
        }
        .padding(.horizontal, 11)
        .padding(.vertical, 7)
    }
}

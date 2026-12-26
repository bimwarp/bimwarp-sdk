import SwiftUI

/// Verbatim SwiftUI port of Bimwarp Native Viewer's Antigravity Flat-Hairline Inspector Panel
/// (`panels/properties.rs` + `panels/model_browser.rs` + `theme.rs`).
/// Pure `#FFFFFF` surface, `1pt #E2E6ED` hairline border, `14pt` radius, ZERO drop shadow,
/// compact element strip (`Name` + muted `#ID`), 4-action bar (`Isolate`, `Hide`, `Fit`, `Show All`),
/// collapsible hairline search, and clean hairline grouped key-value tables.
struct BimwarpInspectorSheet: View {
    let mode: MobileSheetMode
    let elements: [BimElementMetadata]
    let selectedMeta: BimElementMetadata?
    let hiddenNodeKeys: Set<String>
    let localization: BimwarpLocalization
    let onSelectElement: (BimElementMetadata) -> Void
    let onToggleHideElement: (String) -> Void
    let onIsolateElement: (String) -> Void
    let onShowAllElements: () -> Void
    let onZoomElement: (String) -> Void
    let onClose: () -> Void

    @State private var searchOpen = false
    @State private var searchQuery = ""

    private static let borderColor = Color(red: 226/255, green: 230/255, blue: 237/255)
    private static let dividerColor = Color(red: 232/255, green: 235/255, blue: 240/255)
    private static let subtleBg = Color(red: 243/255, green: 245/255, blue: 248/255)
    private static let accentBlue = Color(red: 37/255, green: 115/255, blue: 235/255)

    private var filteredElements: [BimElementMetadata] {
        let q = searchQuery.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        guard !q.isEmpty else { return elements }
        return elements.filter {
            $0.name.lowercased().contains(q)
                || $0.category.lowercased().contains(q)
                || $0.guid.lowercased().contains(q)
        }
    }

    private var groupedByCategory: [(String, [BimElementMetadata])] {
        var map: [String: [BimElementMetadata]] = [:]
        for el in filteredElements {
            map[el.category, default: []].append(el)
        }
        return map.sorted { $0.value.count > $1.value.count }
    }

    var body: some View {
        VStack(spacing: 0) {
            // Flat-hairline Header
            HStack(spacing: 8) {
                BimwarpGlyphView(mode == .tree ? .modelTree : .properties, size: 17, color: Self.accentBlue)
                Text(mode == .tree
                     ? "\(localization.t("dock.tree")) (\(filteredElements.count))"
                     : localization.t("dock.params"))
                    .font(.system(size: 13.5, weight: .semibold))
                    .foregroundColor(BimwarpTheme.inkPrimary)
                    .lineLimit(1)

                Spacer(minLength: 4)

                Button {
                    withAnimation(.easeInOut(duration: 0.14)) {
                        searchOpen.toggle()
                        if !searchOpen { searchQuery = "" }
                    }
                } label: {
                    BimwarpGlyphView(.search, size: 16, color: searchOpen ? Self.accentBlue : BimwarpTheme.inkSecondary)
                        .frame(width: 28, height: 28)
                }

                Button(action: onClose) {
                    BimwarpGlyphView(.close, size: 15, color: BimwarpTheme.inkSecondary)
                        .frame(width: 28, height: 28)
                }
            }
            .padding(.horizontal, 14)
            .padding(.top, 10)
            .padding(.bottom, 9)

            if searchOpen {
                HStack(spacing: 8) {
                    BimwarpGlyphView(.search, size: 14, color: BimwarpTheme.inkSecondary)
                    TextField("Filter...", text: $searchQuery)
                        .font(.system(size: 12.5))
                        .textFieldStyle(.plain)
                }
                .padding(.horizontal, 10)
                .padding(.vertical, 6)
                .background(Self.subtleBg)
                .overlay(RoundedRectangle(cornerRadius: 8).stroke(Self.dividerColor, lineWidth: 1))
                .cornerRadius(8)
                .padding(.horizontal, 12)
                .padding(.bottom, 8)
            }

            Rectangle().fill(Self.dividerColor).frame(height: 1)

            ScrollView {
                if mode == .tree {
                    treeContent
                } else {
                    propertiesContent
                }
            }
            .frame(maxHeight: 240)
            .padding(.bottom, 10)
        }
        .background(Color.white)
        .overlay(RoundedRectangle(cornerRadius: 14).stroke(Self.borderColor, lineWidth: 1))
        .cornerRadius(14)
    }

    private var treeContent: some View {
        LazyVStack(alignment: .leading, spacing: 6) {
            ForEach(groupedByCategory, id: \.0) { cat, items in
                HStack {
                    Text(cat.uppercased())
                        .font(.system(size: 10, weight: .bold))
                        .foregroundColor(BimwarpTheme.inkSecondary)
                    Spacer()
                    Text("\(items.count)")
                        .font(.system(size: 10, weight: .semibold, design: .monospaced))
                        .foregroundColor(BimwarpTheme.inkSecondary)
                        .padding(.horizontal, 6).padding(.vertical, 1)
                        .background(Self.subtleBg)
                        .cornerRadius(6)
                }
                .padding(.top, 4)

                VStack(spacing: 0) {
                    ForEach(Array(items.enumerated()), id: \.element.id) { idx, el in
                        let isSel = selectedMeta?.nodeKey == el.nodeKey
                        let isHidden = hiddenNodeKeys.contains(el.nodeKey)
                        HStack(spacing: 8) {
                            Button { onSelectElement(el) } label: {
                                HStack(spacing: 6) {
                                    Text(el.name)
                                        .font(.system(size: 12.5, weight: isSel ? .semibold : .regular))
                                        .foregroundColor(isHidden ? BimwarpTheme.inkSecondary : (isSel ? Self.accentBlue : BimwarpTheme.inkPrimary))
                                        .lineLimit(1)
                                    Spacer()
                                    Text("#\(el.elementId)")
                                        .font(.system(size: 10.5, design: .monospaced))
                                        .foregroundColor(BimwarpTheme.inkSecondary)
                                }
                            }
                            Button { onToggleHideElement(el.nodeKey) } label: {
                                BimwarpGlyphView(.eyeOff, size: 15, color: isHidden ? Self.accentBlue : BimwarpTheme.inkSecondary)
                                    .frame(width: 26, height: 26)
                            }
                        }
                        .padding(.horizontal, 10)
                        .padding(.vertical, 7)
                        .background(isSel ? Self.accentBlue.opacity(0.08) : Color.clear)
                        if idx < items.count - 1 {
                            Rectangle().fill(Self.dividerColor).frame(height: 1)
                        }
                    }
                }
                .background(Color.white)
                .overlay(RoundedRectangle(cornerRadius: 9).stroke(Self.borderColor, lineWidth: 1))
                .cornerRadius(9)
            }
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 9)
    }

    private var propertiesContent: some View {
        VStack(alignment: .leading, spacing: 8) {
            if let meta = selectedMeta {
                // 1. Compact single-row element strip (Name + muted #ID)
                HStack(spacing: 8) {
                    Text(meta.name)
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundColor(BimwarpTheme.inkPrimary)
                        .lineLimit(1)
                    Spacer()
                    Text("#\(meta.elementId)")
                        .font(.system(size: 11, design: .monospaced))
                        .foregroundColor(BimwarpTheme.inkSecondary)
                }
                .padding(.horizontal, 10).padding(.vertical, 6)
                .background(Self.subtleBg)
                .overlay(RoundedRectangle(cornerRadius: 8).stroke(Self.dividerColor, lineWidth: 1))
                .cornerRadius(8)

                // 2. Single-row 4-action bar (`Isolate`, `Hide`, `Fit`, `Show All`)
                HStack(spacing: 5) {
                    actionChip("Isolate") { onIsolateElement(meta.nodeKey) }
                    actionChip("Hide") { onToggleHideElement(meta.nodeKey) }
                    actionChip("Fit") { onZoomElement(meta.nodeKey) }
                    actionChip("Show All") { onShowAllElements() }
                }

                // 3. Flat hairline grouped key-value tables
                let q = searchQuery.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
                let groups: [(String, [(String, String)])] = meta.groups.isEmpty
                    ? [("Identity", [("Category", meta.category), ("Element ID", "\(meta.elementId)"), ("GlobalId", meta.guid)])]
                    : meta.groups.map { ($0.name, $0.rows.map { ($0.name, $0.value) }) }

                ForEach(groups, id: \.0) { groupName, rows in
                    let filtered = q.isEmpty ? rows : rows.filter {
                        $0.0.lowercased().contains(q) || $0.1.lowercased().contains(q)
                    }
                    if !filtered.isEmpty {
                        VStack(alignment: .leading, spacing: 4) {
                            Text(groupName.uppercased())
                                .font(.system(size: 10, weight: .bold))
                                .foregroundColor(BimwarpTheme.inkSecondary)
                                .padding(.leading, 2)
                            VStack(spacing: 0) {
                                ForEach(Array(filtered.enumerated()), id: \.offset) { idx, kv in
                                    HStack(alignment: .top, spacing: 8) {
                                        Text(kv.0)
                                            .font(.system(size: 11.5))
                                            .foregroundColor(BimwarpTheme.inkSecondary)
                                            .frame(maxWidth: .infinity, alignment: .leading)
                                        Text(kv.1)
                                            .font(.system(size: 11.5, weight: .semibold))
                                            .foregroundColor(BimwarpTheme.inkPrimary)
                                            .multilineTextAlignment(.trailing)
                                            .frame(maxWidth: .infinity, alignment: .trailing)
                                    }
                                    .padding(.horizontal, 10)
                                    .padding(.vertical, 6)
                                    if idx < filtered.count - 1 {
                                        Rectangle().fill(Self.dividerColor).frame(height: 1)
                                    }
                                }
                            }
                            .background(Color.white)
                            .overlay(RoundedRectangle(cornerRadius: 9).stroke(Self.borderColor, lineWidth: 1))
                            .cornerRadius(9)
                        }
                    }
                }
            } else {
                Text("Tap any 3D element to inspect its BIM properties.")
                    .font(.system(size: 12))
                    .foregroundColor(BimwarpTheme.inkSecondary)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(11)
                    .background(Self.subtleBg)
                    .overlay(RoundedRectangle(cornerRadius: 8).stroke(Self.dividerColor, lineWidth: 1))
                    .cornerRadius(8)
            }
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 9)
    }

    private func actionChip(_ label: String, action: @escaping () -> Void) -> some View {
        Button(label, action: action)
            .font(.system(size: 11, weight: .semibold))
            .foregroundColor(BimwarpTheme.inkPrimary)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 6)
            .background(Self.subtleBg)
            .overlay(RoundedRectangle(cornerRadius: 7).stroke(Self.dividerColor, lineWidth: 1))
            .cornerRadius(7)
    }
}

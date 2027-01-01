// Bimwarp SwiftUI / UIKit SDK UI Kit Configuration: Toggleable Studio/Headless UI, Custom i18n,
// Custom Context Menu CRUD + Positional Insertion, and Complete Delegate Callbacks.
import Foundation

public enum BimwarpUIMode: String, Sendable {
    case studio
    case headless
}

/// Granular visibility flags so iOS/macOS integrators can toggle any built-in component.
public struct BimwarpUIVisibility: Sendable {
    /// Hidden by default in embeddable SDK UI so the 3D canvas occupies 100% of the viewport.
    public var topHud: Bool = false
    public var bottomDock: Bool = true
    public var viewCube: Bool = true
    public var axisTriad: Bool = true
    public var modelTree: Bool = true
    public var properties: Bool = true
    public var settingsPanel: Bool = true
    public var sectionSlider: Bool = true
    public var xrayToggle: Bool = true
    public var resetButton: Bool = true
    public var contextMenu: Bool = true
    public var feedbackButton: Bool = true
    public var updateBanner: Bool = true
    /// Live Share is disabled by default in the embeddable SDK UI so SDK integrations do not
    /// expose or cannibalize the commercial Bwarp Viewer PRO tunnel-relay tier.
    public var liveShare: Bool = false

    public init() {}
}

/// Thorough custom localization manager supporting built-in EN/VI + arbitrary overrides/locales.
public final class BimwarpLocalization {
    public private(set) var locale: String
    private var overrides: [String: [String: String]] = [:]

    private let defaultsEn: [String: String] = [
        "dock.tree": "Tree",
        "dock.params": "Params",
        "dock.section": "Section",
        "dock.xray": "X-Ray",
        "dock.reset": "Reset",
        "ctx.zoomTo": "Zoom to Object",
        "ctx.properties": "Properties",
        "ctx.hideObject": "Hide Object",
        "ctx.isolateObject": "Isolate Object",
        "ctx.showAll": "Show All",
        "ctx.resetView": "Reset View",
    ]

    private let defaultsVi: [String: String] = [
        "dock.tree": "Cây mô hình",
        "dock.params": "Thông số",
        "dock.section": "Mặt cắt",
        "dock.xray": "X-Ray",
        "dock.reset": "Đặt lại",
        "ctx.zoomTo": "Phóng tới cấu kiện",
        "ctx.properties": "Thuộc tính",
        "ctx.hideObject": "Ẩn cấu kiện",
        "ctx.isolateObject": "Cô lập cấu kiện",
        "ctx.showAll": "Hiện tất cả",
        "ctx.resetView": "Đặt lại góc nhìn",
    ]

    public init(locale: String = "en") {
        self.locale = locale.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
    }

    public func setLocale(_ code: String) {
        self.locale = code.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
    }

    public func mergeStrings(locale: String, strings: [String: String]) {
        let norm = locale.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        var current = overrides[norm] ?? [:]
        for (k, v) in strings { current[k] = v }
        overrides[norm] = current
    }

    public func t(_ key: String, fallback: String? = nil) -> String {
        let base = locale.split(separator: "-").first.map(String.init) ?? "en"
        if let hit = overrides[locale]?[key] { return hit }
        if let hit = overrides[base]?[key] { return hit }
        if base == "vi", let hit = defaultsVi[key] { return hit }
        return defaultsEn[key] ?? fallback ?? key
    }
}

public enum BimwarpContextMenuPosition: Sendable {
    case start
    case end
    case index(Int)
    case before(String)
    case after(String)
}

public struct BimwarpContextMenuItem {
    public let id: String
    public var label: String?
    public var labelKey: String?
    public var isSeparator: Bool
    public var danger: Bool
    public var enabled: Bool
    public var onClick: ((_ elementId: Int?) -> Void)?

    public init(
        id: String,
        label: String? = nil,
        labelKey: String? = nil,
        isSeparator: Bool = false,
        danger: Bool = false,
        enabled: Bool = true,
        onClick: ((_ elementId: Int?) -> Void)? = nil
    ) {
        self.id = id
        self.label = label
        self.labelKey = labelKey
        self.isSeparator = isSeparator
        self.danger = danger
        self.enabled = enabled
        self.onClick = onClick
    }
}

/// Custom Context Menu registry supporting add-at-position, edit, remove, and 100% replacement.
public final class BimwarpContextMenuRegistry {
    private var added: [(BimwarpContextMenuItem, BimwarpContextMenuPosition)] = []
    private var updates: [String: (BimwarpContextMenuItem) -> BimwarpContextMenuItem] = [:]
    private var removed: Set<String> = []
    private var replacement: [BimwarpContextMenuItem]?

    public init() {}

    @discardableResult
    public func addItem(_ item: BimwarpContextMenuItem, at position: BimwarpContextMenuPosition = .end) -> Self {
        removed.remove(item.id)
        added.removeAll { $0.0.id == item.id }
        added.append((item, position))
        return self
    }

    @discardableResult
    public func updateItem(id: String, _ transform: @escaping (BimwarpContextMenuItem) -> BimwarpContextMenuItem) -> Self {
        updates[id] = transform
        return self
    }

    @discardableResult
    public func removeItem(id: String) -> Self {
        removed.insert(id)
        added.removeAll { $0.0.id == id }
        return self
    }

    @discardableResult
    public func replaceAll(_ items: [BimwarpContextMenuItem]?) -> Self {
        replacement = items
        return self
    }

    public static let defaultItems: [BimwarpContextMenuItem] = [
        BimwarpContextMenuItem(id: "zoom-to", labelKey: "ctx.zoomTo"),
        BimwarpContextMenuItem(id: "properties", labelKey: "ctx.properties"),
        BimwarpContextMenuItem(id: "hide-object", labelKey: "ctx.hideObject"),
        BimwarpContextMenuItem(id: "isolate-object", labelKey: "ctx.isolateObject"),
        BimwarpContextMenuItem(id: "show-all", labelKey: "ctx.showAll"),
        BimwarpContextMenuItem(id: "reset-view", labelKey: "ctx.resetView"),
    ]

    public func resolve(i18n: BimwarpLocalization) -> [BimwarpContextMenuItem] {
        resolve(baseItems: Self.defaultItems, i18n: i18n)
    }

    public func resolve(baseItems: [BimwarpContextMenuItem], i18n: BimwarpLocalization) -> [BimwarpContextMenuItem] {
        var list = (replacement ?? baseItems)
            .filter { !removed.contains($0.id) }
            .map { updates[$0.id]?($0) ?? $0 }

        for (raw, pos) in added {
            if removed.contains(raw.id) { continue }
            let item = updates[raw.id]?(raw) ?? raw
            switch pos {
            case .start:
                list.insert(item, at: 0)
            case .end:
                list.append(item)
            case .index(let idx):
                list.insert(item, at: max(0, min(list.count, idx)))
            case .before(let targetId):
                if let idx = list.firstIndex(where: { $0.id == targetId }) {
                    list.insert(item, at: idx)
                } else {
                    list.append(item)
                }
            case .after(let targetId):
                if let idx = list.firstIndex(where: { $0.id == targetId }) {
                    list.insert(item, at: idx + 1)
                } else {
                    list.append(item)
                }
            }
        }
        return list.map { item in
            var copy = item
            if let key = item.labelKey { copy.label = i18n.t(key, fallback: item.label ?? key) }
            return copy
        }
    }
}

/// Camera-frustum-scoped streaming progress matching `@bimwarp/engine` `ViewStreamProgress`.
public struct BimwarpViewStreamProgress: Sendable, Equatable {
    public let active: Bool
    public let indeterminate: Bool
    public let progress: Float
    public let pendingInView: Int
    public let viewGeometryComplete: Bool

    public init(
        active: Bool,
        indeterminate: Bool,
        progress: Float,
        pendingInView: Int,
        viewGeometryComplete: Bool
    ) {
        self.active = active
        self.indeterminate = indeterminate
        self.progress = progress
        self.pendingInView = pendingInView
        self.viewGeometryComplete = viewGeometryComplete
    }
}

/// Complete viewer event delegate for building 100% custom iOS/macOS SwiftUI interfaces.
public protocol BimwarpViewerDelegate: AnyObject {
    func bimwarpViewerDidBecomeReady()
    func bimwarpViewerDidLoadModel(elementCount: Int, triangleCount: Int, parseMs: Int)
    func bimwarpViewerDidSelectElement(elementId: Int?, name: String?, category: String?, propertiesJson: String?)
    func bimwarpViewerDidChangeSection(enabled: Bool, normalizedZ: Float)
    func bimwarpViewerDidToggleXray(enabled: Bool)
    func bimwarpViewerDidTriggerContextMenu(itemId: String, elementId: Int?)
    func bimwarpViewerDidUpdateViewStreamProgress(_ progress: BimwarpViewStreamProgress)
    func bimwarpViewerDidUpdateLicenseNotice(_ notice: BimwarpLicenseNotice)
}

public extension BimwarpViewerDelegate {
    func bimwarpViewerDidBecomeReady() {}
    func bimwarpViewerDidLoadModel(elementCount: Int, triangleCount: Int, parseMs: Int) {}
    func bimwarpViewerDidSelectElement(elementId: Int?, name: String?, category: String?, propertiesJson: String?) {}
    func bimwarpViewerDidChangeSection(enabled: Bool, normalizedZ: Float) {}
    func bimwarpViewerDidToggleXray(enabled: Bool) {}
    func bimwarpViewerDidTriggerContextMenu(itemId: String, elementId: Int?) {}
    func bimwarpViewerDidUpdateViewStreamProgress(_ progress: BimwarpViewStreamProgress) {}
    func bimwarpViewerDidUpdateLicenseNotice(_ notice: BimwarpLicenseNotice) {}
}

public struct BimwarpUIConfig {
    public var mode: BimwarpUIMode = .studio
    public var visibility = BimwarpUIVisibility()
    public var localization = BimwarpLocalization(locale: "en")
    public var contextMenu = BimwarpContextMenuRegistry()
    /// Keep camera world-upright (+/-88.5 deg pitch clamp) when enabled.
    public var constrainedOrbit: Bool = false
    public weak var delegate: BimwarpViewerDelegate?

    public init() {}
}

// Bimwarp Android SDK UI Kit Configuration: Toggleable Studio/Headless UI, Custom i18n,
// Custom Context Menu CRUD + Positional Insertion, and Complete Viewer Event Listener.
package com.bimwarp.sdk

enum class BimwarpUIMode { STUDIO, HEADLESS }

/** Granular visibility toggles so Android teams can keep or replace any UI component. */
data class BimwarpUIVisibility(
    /** Hidden by default in embeddable SDK UI so the 3D canvas occupies 100% of the viewport. */
    val topHud: Boolean = false,
    val bottomDock: Boolean = true,
    val modelTree: Boolean = true,
    val properties: Boolean = true,
    val settingsPanel: Boolean = true,
    val sectionSlider: Boolean = true,
    val xrayToggle: Boolean = true,
    val resetButton: Boolean = true,
    val contextMenu: Boolean = true,
    val feedbackButton: Boolean = true,
    val updateBanner: Boolean = true,
    /** Disabled by default in the embeddable SDK UI to protect Bwarp Viewer PRO commercial Live Share. */
    val liveShare: Boolean = false,
)

/** Thorough custom localization registry supporting overrides and arbitrary custom locales. */
class BimwarpLocalization(initialLocale: String = "en") {
    var locale: String = initialLocale
        private set
    private val overrides = mutableMapOf<String, MutableMap<String, String>>()

    private val defaultsEn = mapOf(
        "dock.tree" to "Tree",
        "dock.params" to "Params",
        "dock.section" to "Section",
        "dock.xray" to "X-Ray",
        "dock.reset" to "Reset",
        "ctx.zoomTo" to "Zoom to Object",
        "ctx.properties" to "Properties",
        "ctx.hideObject" to "Hide Object",
        "ctx.isolateObject" to "Isolate Object",
        "ctx.showAll" to "Show All",
        "ctx.resetView" to "Reset View",
    )

    private val defaultsVi = mapOf(
        "dock.tree" to "Cây mô hình",
        "dock.params" to "Thông số",
        "dock.section" to "Mặt cắt",
        "dock.xray" to "X-Ray",
        "dock.reset" to "Đặt lại",
        "ctx.zoomTo" to "Phóng tới cấu kiện",
        "ctx.properties" to "Thuộc tính",
        "ctx.hideObject" to "Ẩn cấu kiện",
        "ctx.isolateObject" to "Cô lập cấu kiện",
        "ctx.showAll" to "Hiện tất cả",
        "ctx.resetView" to "Đặt lại góc nhìn",
    )

    fun setLocale(code: String) {
        locale = code.trim().lowercase().ifEmpty { "en" }
    }

    fun mergeStrings(localeCode: String, strings: Map<String, String>) {
        val norm = localeCode.trim().lowercase()
        overrides.getOrPut(norm) { mutableMapOf() }.putAll(strings)
    }

    fun t(key: String, fallback: String = key): String {
        val base = locale.substringBefore('-').substringBefore('_')
        return overrides[locale]?.get(key)
            ?: overrides[base]?.get(key)
            ?: (if (base == "vi") defaultsVi[key] else null)
            ?: defaultsEn[key]
            ?: fallback
    }
}

sealed class ContextMenuPosition {
    data object Start : ContextMenuPosition()
    data object End : ContextMenuPosition()
    data class Index(val index: Int) : ContextMenuPosition()
    data class Before(val targetId: String) : ContextMenuPosition()
    data class After(val targetId: String) : ContextMenuPosition()
}

data class BimwarpContextMenuItem(
    val id: String,
    val label: String? = null,
    val labelKey: String? = null,
    val isSeparator: Boolean = false,
    val danger: Boolean = false,
    val enabled: Boolean = true,
    val onClick: ((elementId: Int?) -> Unit)? = null,
)

/** Supports adding at exact position, editing, removing, or 100% replacing context menu items. */
class BimwarpContextMenuRegistry {
    private val added = mutableListOf<Pair<BimwarpContextMenuItem, ContextMenuPosition>>()
    private val updates = mutableMapOf<String, (BimwarpContextMenuItem) -> BimwarpContextMenuItem>()
    private val removed = mutableSetOf<String>()
    private var replacement: List<BimwarpContextMenuItem>? = null

    fun addItem(item: BimwarpContextMenuItem, position: ContextMenuPosition = ContextMenuPosition.End) = apply {
        removed.remove(item.id)
        added.removeAll { it.first.id == item.id }
        added.add(item to position)
    }

    fun updateItem(id: String, transform: (BimwarpContextMenuItem) -> BimwarpContextMenuItem) = apply {
        updates[id] = transform
    }

    fun removeItem(id: String) = apply {
        removed.add(id)
        added.removeAll { it.first.id == id }
    }

    fun replaceAll(items: List<BimwarpContextMenuItem>?) = apply {
        replacement = items?.toList()
    }

    fun resolve(
        baseItems: List<BimwarpContextMenuItem>,
        i18n: BimwarpLocalization,
    ): List<BimwarpContextMenuItem> {
        val list = (replacement ?: baseItems)
            .filterNot { removed.contains(it.id) }
            .map { updates[it.id]?.invoke(it) ?: it }
            .toMutableList()
        for ((raw, pos) in added) {
            if (removed.contains(raw.id)) continue
            val item = updates[raw.id]?.invoke(raw) ?: raw
            when (pos) {
                ContextMenuPosition.Start -> list.add(0, item)
                ContextMenuPosition.End -> list.add(item)
                is ContextMenuPosition.Index -> list.add(pos.index.coerceIn(0, list.size), item)
                is ContextMenuPosition.Before -> {
                    val idx = list.indexOfFirst { it.id == pos.targetId }
                    if (idx >= 0) list.add(idx, item) else list.add(item)
                }
                is ContextMenuPosition.After -> {
                    val idx = list.indexOfFirst { it.id == pos.targetId }
                    if (idx >= 0) list.add(idx + 1, item) else list.add(item)
                }
            }
        }
        return list.map { it.copy(label = it.labelKey?.let { k -> i18n.t(k, it.label ?: k) } ?: it.label) }
    }
}

/** Camera-frustum-scoped streaming progress matching `@bimwarp/engine` `ViewStreamProgress`. */
data class BimwarpViewStreamProgress(
    val active: Boolean,
    val indeterminate: Boolean,
    val progress: Float,
    val pendingInView: Int,
    val viewGeometryComplete: Boolean,
)

/** Complete viewer lifecycle & interaction callbacks for building 100% custom Android UIs. */
interface BimwarpViewerListener {
    fun onReady() {}
    fun onModelLoaded(elementCount: Int, triangleCount: Int, parseMs: Long) {}
    fun onSelectionChanged(elementId: Int?, name: String?, category: String?, propertiesJson: String?) {}
    fun onSectionChanged(enabled: Boolean, normalizedZ: Float) {}
    fun onXrayChanged(enabled: Boolean) {}
    fun onContextMenuAction(itemId: String, elementId: Int?) {}
    fun onViewStreamProgress(progress: BimwarpViewStreamProgress) {}
    fun onLicenseStatusChanged(notice: BimwarpLicenseNotice) {}
}

data class BimwarpUIConfig(
    val mode: BimwarpUIMode = BimwarpUIMode.STUDIO,
    val visibility: BimwarpUIVisibility = BimwarpUIVisibility(),
    val localization: BimwarpLocalization = BimwarpLocalization("en"),
    val contextMenu: BimwarpContextMenuRegistry = BimwarpContextMenuRegistry(),
    /** Keep camera world-upright (+/-88.5 deg elevation clamp) when enabled. */
    val constrainedOrbit: Boolean = false,
    val listener: BimwarpViewerListener? = null,
)

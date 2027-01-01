package com.bimwarp.sdk.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Bimwarp Android SDK UI Kit Configuration:
 * - Toggleable `STUDIO` (built-in Apple/Antigravity UI) vs `HEADLESS` (zero-chrome 3D canvas)
 * - Granular `UiVisibility` flags to toggle any toolbar, HUD, ViewCube, Triad, or sheet
 * - Custom multi-locale string overrides (`Localization`)
 * - Full Custom Context Menu CRUD with exact positional insertion (`ContextMenuRegistry`).
 */
public final class BimwarpUIConfig {

    public enum UiMode { STUDIO, HEADLESS }

    public static final class UiVisibility {
        /** Hidden by default in embeddable SDK UI so the 3D canvas occupies 100% of the viewport. */
        public boolean topBar = false;
        public boolean viewCube = true;
        public boolean axisTriad = true;
        public boolean bottomDock = true;
        public boolean modelTree = true;
        public boolean properties = true;
        public boolean settings = true;
        public boolean levels = true;
        public boolean section = true;
        public boolean measure = true;
        public boolean colorize = true;
        public boolean xray = true;
        public boolean contextMenu = true;
        /**
         * Disabled by default in the embeddable SDK UI so SDK integrations do not expose
         * or cannibalize the commercial Bwarp Viewer PRO Live Share tunnel service.
         */
        public boolean liveShare = false;
    }

    public static final class Localization {
        private String locale;
        private final Map<String, Map<String, String>> overrides = new HashMap<>();
        private static final Map<String, String> DEFAULTS_EN = new LinkedHashMap<>();
        private static final Map<String, String> DEFAULTS_VI = new LinkedHashMap<>();

        static {
            DEFAULTS_EN.put("dock.tree", "Model Tree");
            DEFAULTS_EN.put("dock.params", "Properties");
            DEFAULTS_EN.put("dock.levels", "Levels");
            DEFAULTS_EN.put("dock.section", "Section");
            DEFAULTS_EN.put("dock.measure", "Measure");
            DEFAULTS_EN.put("dock.colorize", "Colorize");
            DEFAULTS_EN.put("dock.xray", "X-Ray");
            DEFAULTS_EN.put("dock.reset", "Reset");
            DEFAULTS_EN.put("ctx.zoomTo", "Zoom to Object");
            DEFAULTS_EN.put("ctx.properties", "Properties");
            DEFAULTS_EN.put("ctx.hideObject", "Hide Object");
            DEFAULTS_EN.put("ctx.isolateObject", "Isolate Object");
            DEFAULTS_EN.put("ctx.showAll", "Show All");
            DEFAULTS_EN.put("ctx.resetView", "Reset View");

            DEFAULTS_VI.put("dock.tree", "Cây mô hình");
            DEFAULTS_VI.put("dock.params", "Thuộc tính");
            DEFAULTS_VI.put("dock.levels", "Tầng");
            DEFAULTS_VI.put("dock.section", "Mặt cắt");
            DEFAULTS_VI.put("dock.measure", "Đo kích thước");
            DEFAULTS_VI.put("dock.colorize", "Tô màu nhóm");
            DEFAULTS_VI.put("dock.xray", "X-Ray");
            DEFAULTS_VI.put("dock.reset", "Đặt lại");
            DEFAULTS_VI.put("ctx.zoomTo", "Phóng tới cấu kiện");
            DEFAULTS_VI.put("ctx.properties", "Thuộc tính");
            DEFAULTS_VI.put("ctx.hideObject", "Ẩn cấu kiện");
            DEFAULTS_VI.put("ctx.isolateObject", "Cô lập cấu kiện");
            DEFAULTS_VI.put("ctx.showAll", "Hiện tất cả");
            DEFAULTS_VI.put("ctx.resetView", "Đặt lại góc nhìn");
        }

        public Localization(String locale) {
            setLocale(locale);
        }

        public void setLocale(String code) {
            this.locale = (code == null || code.trim().isEmpty())
                    ? "en"
                    : code.trim().toLowerCase(Locale.ROOT);
        }

        public void mergeStrings(String localeCode, Map<String, String> strings) {
            if (localeCode == null || strings == null) return;
            String norm = localeCode.trim().toLowerCase(Locale.ROOT);
            Map<String, String> bucket = overrides.get(norm);
            if (bucket == null) {
                bucket = new HashMap<>();
                overrides.put(norm, bucket);
            }
            bucket.putAll(strings);
        }

        public String t(String key) {
            String base = locale.contains("-") ? locale.substring(0, locale.indexOf('-')) : locale;
            Map<String, String> exact = overrides.get(locale);
            if (exact != null && exact.containsKey(key)) return exact.get(key);
            Map<String, String> baseMap = overrides.get(base);
            if (baseMap != null && baseMap.containsKey(key)) return baseMap.get(key);
            if ("vi".equals(base) && DEFAULTS_VI.containsKey(key)) return DEFAULTS_VI.get(key);
            String en = DEFAULTS_EN.get(key);
            return en != null ? en : key;
        }
    }

    public enum MenuPositionKind { START, END, INDEX, BEFORE, AFTER }

    public static final class MenuPosition {
        public final MenuPositionKind kind;
        public final int index;
        public final String targetId;

        private MenuPosition(MenuPositionKind kind, int index, String targetId) {
            this.kind = kind;
            this.index = index;
            this.targetId = targetId;
        }

        public static MenuPosition start() { return new MenuPosition(MenuPositionKind.START, 0, null); }
        public static MenuPosition end() { return new MenuPosition(MenuPositionKind.END, 0, null); }
        public static MenuPosition atIndex(int idx) { return new MenuPosition(MenuPositionKind.INDEX, idx, null); }
        public static MenuPosition before(String id) { return new MenuPosition(MenuPositionKind.BEFORE, 0, id); }
        public static MenuPosition after(String id) { return new MenuPosition(MenuPositionKind.AFTER, 0, id); }
    }

    public interface OnMenuClickListener {
        void onClick(int elementId);
    }

    public static final class ContextMenuItem {
        public final String id;
        public String label;
        public String labelKey;
        public boolean danger;
        public OnMenuClickListener onClick;

        public ContextMenuItem(String id, String label, String labelKey, boolean danger, OnMenuClickListener onClick) {
            this.id = id;
            this.label = label;
            this.labelKey = labelKey;
            this.danger = danger;
            this.onClick = onClick;
        }
    }

    public static final class ContextMenuRegistry {
        private final List<ContextMenuItem> items = new ArrayList<>();

        public ContextMenuRegistry() {
            resetDefaults();
        }

        public void resetDefaults() {
            items.clear();
            items.add(new ContextMenuItem("zoom-to", null, "ctx.zoomTo", false, null));
            items.add(new ContextMenuItem("properties", null, "ctx.properties", false, null));
            items.add(new ContextMenuItem("hide-object", null, "ctx.hideObject", false, null));
            items.add(new ContextMenuItem("isolate-object", null, "ctx.isolateObject", false, null));
            items.add(new ContextMenuItem("show-all", null, "ctx.showAll", false, null));
            items.add(new ContextMenuItem("reset-view", null, "ctx.resetView", false, null));
        }

        public void add(ContextMenuItem item, MenuPosition pos) {
            remove(item.id);
            if (pos == null || pos.kind == MenuPositionKind.END) {
                items.add(item);
                return;
            }
            if (pos.kind == MenuPositionKind.START) {
                items.add(0, item);
                return;
            }
            if (pos.kind == MenuPositionKind.INDEX) {
                int idx = Math.max(0, Math.min(items.size(), pos.index));
                items.add(idx, item);
                return;
            }
            int found = -1;
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).id.equals(pos.targetId)) { found = i; break; }
            }
            if (found < 0) {
                items.add(item);
            } else if (pos.kind == MenuPositionKind.BEFORE) {
                items.add(found, item);
            } else {
                items.add(found + 1, item);
            }
        }

        public void remove(String id) {
            for (int i = items.size() - 1; i >= 0; i--) {
                if (items.get(i).id.equals(id)) items.remove(i);
            }
        }

        public void replaceAll(List<ContextMenuItem> replacement) {
            items.clear();
            if (replacement != null) items.addAll(replacement);
        }

        public List<ContextMenuItem> resolve() {
            return Collections.unmodifiableList(new ArrayList<>(items));
        }
    }

    /** Camera-frustum-scoped streaming progress matching `@bimwarp/engine` `ViewStreamProgress`. */
    public static final class ViewStreamProgress {
        public final boolean active;
        public final boolean indeterminate;
        public final float progress;
        public final int pendingInView;
        public final boolean viewGeometryComplete;

        public ViewStreamProgress(
                boolean active,
                boolean indeterminate,
                float progress,
                int pendingInView,
                boolean viewGeometryComplete) {
            this.active = active;
            this.indeterminate = indeterminate;
            this.progress = progress;
            this.pendingInView = pendingInView;
            this.viewGeometryComplete = viewGeometryComplete;
        }
    }

    public interface OnViewStreamProgressListener {
        void onViewStreamProgress(ViewStreamProgress progress);
    }

    public UiMode uiMode = UiMode.STUDIO;
    public final UiVisibility visibility = new UiVisibility();
    public final Localization localization = new Localization("en");
    public final ContextMenuRegistry contextMenu = new ContextMenuRegistry();
    /** Keep camera world-upright (+/-88.5 deg elevation clamp) when enabled. */
    public boolean constrainedOrbit = false;
    public OnViewStreamProgressListener viewStreamProgressListener;
}

package com.bimwarp.demo;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.bimwarp.sdk.ui.BimwarpUIConfig;
import com.bimwarp.sdk.ui.BimwarpVectorIcons;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Verbatim Android port of Bimwarp Native Viewer's Antigravity Flat-Hairline Inspector Panel
 * (`panels/properties.rs` + `panels/model_browser.rs` + `theme.rs`).
 *
 * - Pure `#FFFFFF` elevated surface, `1dp #E2E6ED` hairline border, `14dp` continuous radius, ZERO shadow
 * - Header icon + title + collapsible hairline Search icon + Close icon
 * - Properties mode: compact single-row element strip (`Name` + muted `#ID`) + single-row 4-action bar
 *   (`Isolate`, `Hide`, `Fit`, `Show All`) + pure flat hairline grouped key-value tables
 */
public final class BimwarpInspectorPanel {

    public interface Listener {
        void onSelectElement(GlbMeshLoader.DrawPrimitive prim);
        void onToggleHideElement(int elementId);
        void onIsolateElement(int elementId);
        void onShowAllElements();
        void onZoomElement(int elementId);
        void onClose();
    }

    private static final int SURFACE_WHITE = 0xFFFFFFFF;
    private static final int BORDER_HAIRLINE = 0xFFE2E6ED;
    private static final int DIVIDER_HAIRLINE = 0xFFE8EBF0;
    private static final int SUBTLE_BG = 0xFFF3F5F8;
    private static final int TEXT_PRIMARY = 0xFF14181F;
    private static final int TEXT_SECONDARY = 0xFF5C6676;
    private static final int TEXT_MUTED = 0xFF828C9C;
    private static final int ACCENT = 0xFF2573EB;
    private static final int ACCENT_SOFT = 0x162573EB;

    private final Context ctx;
    private final float d;
    private final BimwarpUIConfig config;
    private final Listener listener;
    private final LinearLayout rootCard;
    private final ImageView headerGlyph;
    private final TextView headerTitle;
    private final ImageView searchToggleBtn;
    private final LinearLayout searchBoxWrap;
    private final EditText searchInput;
    private final LinearLayout bodyList;

    private String activeMode = "none";
    private GlbMeshLoader.LoadedScene scene;
    private GlbMeshLoader.DrawPrimitive selectedPrim;
    private String selectedPropsJson;
    private String filterQuery = "";
    private boolean searchOpen = false;

    public BimwarpInspectorPanel(Context ctx, BimwarpUIConfig config, Listener listener) {
        this.ctx = ctx;
        this.d = ctx.getResources().getDisplayMetrics().density;
        this.config = config;
        this.listener = listener;

        rootCard = new LinearLayout(ctx);
        rootCard.setOrientation(LinearLayout.VERTICAL);
        rootCard.setVisibility(View.GONE);
        rootCard.setPadding(0, 0, 0, dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(SURFACE_WHITE);
        bg.setCornerRadius(dp(14));
        bg.setStroke(Math.max(1, dp(1)), BORDER_HAIRLINE);
        rootCard.setBackground(bg);

        // Flat hairline panel header matching Native Viewer `dock_manager.rs`
        LinearLayout hdr = new LinearLayout(ctx);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(dp(14), dp(10), dp(10), dp(9));

        headerGlyph = new ImageView(ctx);
        headerGlyph.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(dp(17), dp(17));
        glp.setMargins(0, 0, dp(8), 0);
        hdr.addView(headerGlyph, glp);

        headerTitle = new TextView(ctx);
        headerTitle.setTextColor(TEXT_PRIMARY);
        headerTitle.setTextSize(13.5f);
        headerTitle.setTypeface(Typeface.DEFAULT_BOLD);
        headerTitle.setSingleLine(true);
        headerTitle.setEllipsize(TextUtils.TruncateAt.END);
        hdr.addView(headerTitle, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        searchToggleBtn = new ImageView(ctx);
        searchToggleBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        searchToggleBtn.setPadding(dp(6), dp(6), dp(6), dp(6));
        searchToggleBtn.setImageDrawable(BimwarpVectorIcons.createGlyph(ctx, BimwarpVectorIcons.Glyph.SEARCH, 16, TEXT_SECONDARY));
        searchToggleBtn.setOnClickListener(v -> toggleSearch());
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(28), dp(28));
        slp.setMargins(dp(2), 0, dp(4), 0);
        hdr.addView(searchToggleBtn, slp);

        ImageView closeBtn = new ImageView(ctx);
        closeBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        closeBtn.setPadding(dp(6), dp(6), dp(6), dp(6));
        closeBtn.setImageDrawable(BimwarpVectorIcons.createGlyph(ctx, BimwarpVectorIcons.Glyph.CLOSE, 15, TEXT_SECONDARY));
        closeBtn.setOnClickListener(v -> {
            hide();
            if (listener != null) listener.onClose();
        });
        hdr.addView(closeBtn, new LinearLayout.LayoutParams(dp(28), dp(28)));
        rootCard.addView(hdr);

        // Collapsible search input (hidden until magnifying-glass icon tapped)
        searchBoxWrap = new LinearLayout(ctx);
        searchBoxWrap.setOrientation(LinearLayout.HORIZONTAL);
        searchBoxWrap.setGravity(Gravity.CENTER_VERTICAL);
        searchBoxWrap.setVisibility(View.GONE);
        searchBoxWrap.setPadding(dp(10), dp(5), dp(10), dp(5));
        GradientDrawable sbBg = new GradientDrawable();
        sbBg.setColor(SUBTLE_BG);
        sbBg.setCornerRadius(dp(8));
        sbBg.setStroke(Math.max(1, dp(1)), DIVIDER_HAIRLINE);
        searchBoxWrap.setBackground(sbBg);
        searchInput = new EditText(ctx);
        searchInput.setHint("Filter...");
        searchInput.setTextSize(12.5f);
        searchInput.setTextColor(TEXT_PRIMARY);
        searchInput.setHintTextColor(TEXT_MUTED);
        searchInput.setBackground(null);
        searchInput.setSingleLine(true);
        searchInput.setPadding(dp(2), dp(2), dp(2), dp(2));
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                filterQuery = s != null ? s.toString().trim().toLowerCase(Locale.ROOT) : "";
                if ("tree".equals(activeMode)) renderTree();
                else if ("params".equals(activeMode)) renderProperties();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        searchBoxWrap.addView(searchInput, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        swLp.setMargins(dp(12), 0, dp(12), dp(8));
        rootCard.addView(searchBoxWrap, swLp);

        View div = new View(ctx);
        div.setBackgroundColor(DIVIDER_HAIRLINE);
        rootCard.addView(div, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));

        ScrollView scroll = new ScrollView(ctx);
        bodyList = new LinearLayout(ctx);
        bodyList.setOrientation(LinearLayout.VERTICAL);
        bodyList.setPadding(dp(12), dp(9), dp(12), dp(11));
        scroll.addView(bodyList);
        rootCard.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(235)));
    }

    public View getView() { return rootCard; }
    public String getActiveMode() { return activeMode; }
    public void setScene(GlbMeshLoader.LoadedScene scene) { this.scene = scene; }

    public void showTree() {
        activeMode = "tree";
        headerGlyph.setImageDrawable(BimwarpVectorIcons.createGlyph(ctx, BimwarpVectorIcons.Glyph.MODEL_TREE, 17, ACCENT));
        rootCard.setVisibility(View.VISIBLE);
        renderTree();
    }

    public void showProperties(GlbMeshLoader.DrawPrimitive prim, String propsJson) {
        this.selectedPrim = prim;
        this.selectedPropsJson = propsJson;
        activeMode = "params";
        headerGlyph.setImageDrawable(BimwarpVectorIcons.createGlyph(ctx, BimwarpVectorIcons.Glyph.PROPERTIES, 17, ACCENT));
        rootCard.setVisibility(View.VISIBLE);
        renderProperties();
    }

    public void hide() {
        activeMode = "none";
        searchOpen = false;
        searchBoxWrap.setVisibility(View.GONE);
        rootCard.setVisibility(View.GONE);
    }

    private void toggleSearch() {
        searchOpen = !searchOpen;
        searchBoxWrap.setVisibility(searchOpen ? View.VISIBLE : View.GONE);
        searchToggleBtn.setImageDrawable(BimwarpVectorIcons.createGlyph(
                ctx, BimwarpVectorIcons.Glyph.SEARCH, 16, searchOpen ? ACCENT : TEXT_SECONDARY));
        if (!searchOpen) {
            filterQuery = "";
            searchInput.setText("");
            if ("tree".equals(activeMode)) renderTree();
            else if ("params".equals(activeMode)) renderProperties();
        }
    }

    private void renderTree() {
        bodyList.removeAllViews();
        if (scene == null) {
            headerTitle.setText(config.localization.t("dock.tree"));
            return;
        }
        Map<String, List<GlbMeshLoader.DrawPrimitive>> byCat = new LinkedHashMap<>();
        int count = 0;
        for (GlbMeshLoader.DrawPrimitive p : scene.primitives) {
            String cat = p.category != null && !p.category.isEmpty() ? p.category : "Element";
            String nm = p.name != null ? p.name : ("Element #" + p.elementId);
            if (!filterQuery.isEmpty()
                    && !nm.toLowerCase(Locale.ROOT).contains(filterQuery)
                    && !cat.toLowerCase(Locale.ROOT).contains(filterQuery)) {
                continue;
            }
            byCat.computeIfAbsent(cat, k -> new ArrayList<>()).add(p);
            count++;
        }
        headerTitle.setText(config.localization.t("dock.tree") + " (" + count + ")");

        for (Map.Entry<String, List<GlbMeshLoader.DrawPrimitive>> e : byCat.entrySet()) {
            LinearLayout catRow = new LinearLayout(ctx);
            catRow.setOrientation(LinearLayout.HORIZONTAL);
            catRow.setGravity(Gravity.CENTER_VERTICAL);
            catRow.setPadding(dp(2), dp(6), dp(2), dp(4));
            TextView catLbl = new TextView(ctx);
            catLbl.setText(e.getKey().toUpperCase(Locale.ROOT));
            catLbl.setTextSize(10f);
            catLbl.setTypeface(Typeface.DEFAULT_BOLD);
            catLbl.setTextColor(TEXT_MUTED);
            catRow.addView(catLbl, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView badge = new TextView(ctx);
            badge.setText(String.valueOf(e.getValue().size()));
            badge.setTextSize(10f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setTextColor(TEXT_SECONDARY);
            badge.setPadding(dp(6), dp(1), dp(6), dp(1));
            GradientDrawable bBg = new GradientDrawable();
            bBg.setColor(SUBTLE_BG);
            bBg.setCornerRadius(dp(6));
            badge.setBackground(bBg);
            catRow.addView(badge);
            bodyList.addView(catRow);

            LinearLayout groupCard = makeHairlineCard();
            List<GlbMeshLoader.DrawPrimitive> items = e.getValue();
            for (int i = 0; i < items.size(); i++) {
                GlbMeshLoader.DrawPrimitive prim = items.get(i);
                boolean isSel = selectedPrim != null && selectedPrim.elementId == prim.elementId;
                LinearLayout row = new LinearLayout(ctx);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(10), dp(7), dp(6), dp(7));
                if (isSel) row.setBackgroundColor(ACCENT_SOFT);

                TextView nm = new TextView(ctx);
                nm.setText(prim.name != null ? prim.name : ("Element #" + prim.elementId));
                nm.setTextSize(12.5f);
                nm.setSingleLine(true);
                nm.setEllipsize(TextUtils.TruncateAt.END);
                nm.setTextColor(isSel ? ACCENT : TEXT_PRIMARY);
                nm.setTypeface(isSel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                row.addView(nm, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                TextView idTv = new TextView(ctx);
                idTv.setText("#" + prim.elementId);
                idTv.setTextSize(10.5f);
                idTv.setTypeface(Typeface.MONOSPACE);
                idTv.setTextColor(TEXT_MUTED);
                idTv.setPadding(dp(6), 0, dp(4), 0);
                row.addView(idTv);

                ImageView eyeBtn = new ImageView(ctx);
                eyeBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
                eyeBtn.setPadding(dp(5), dp(5), dp(5), dp(5));
                eyeBtn.setImageDrawable(BimwarpVectorIcons.createGlyph(ctx, BimwarpVectorIcons.Glyph.EYE_OFF, 15, TEXT_MUTED));
                eyeBtn.setOnClickListener(v -> {
                    if (listener != null) listener.onToggleHideElement(prim.elementId);
                });
                row.addView(eyeBtn, new LinearLayout.LayoutParams(dp(26), dp(26)));

                row.setOnClickListener(v -> {
                    if (listener != null) listener.onSelectElement(prim);
                });
                groupCard.addView(row);
                if (i < items.size() - 1) {
                    View rowDiv = new View(ctx);
                    rowDiv.setBackgroundColor(DIVIDER_HAIRLINE);
                    groupCard.addView(rowDiv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));
                }
            }
            LinearLayout.LayoutParams gcLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            gcLp.setMargins(0, 0, 0, dp(6));
            bodyList.addView(groupCard, gcLp);
        }
    }

    private void renderProperties() {
        bodyList.removeAllViews();
        headerTitle.setText(config.localization.t("dock.params"));
        if (selectedPrim == null) {
            LinearLayout emptyBox = new LinearLayout(ctx);
            emptyBox.setPadding(dp(11), dp(10), dp(11), dp(10));
            GradientDrawable eb = new GradientDrawable();
            eb.setColor(SUBTLE_BG);
            eb.setCornerRadius(dp(8));
            eb.setStroke(Math.max(1, dp(1)), DIVIDER_HAIRLINE);
            emptyBox.setBackground(eb);
            TextView empty = new TextView(ctx);
            empty.setText("Tap any 3D element to inspect its BIM properties.");
            empty.setTextSize(12f);
            empty.setTextColor(TEXT_SECONDARY);
            emptyBox.addView(empty);
            bodyList.addView(emptyBox);
            return;
        }

        // 1. Native Viewer `properties.rs` ultra-compact single-row element strip (`Name` + muted `#ID`)
        LinearLayout strip = new LinearLayout(ctx);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setGravity(Gravity.CENTER_VERTICAL);
        strip.setPadding(dp(10), dp(6), dp(10), dp(6));
        GradientDrawable sBg = new GradientDrawable();
        sBg.setColor(SUBTLE_BG);
        sBg.setCornerRadius(dp(8));
        sBg.setStroke(Math.max(1, dp(1)), DIVIDER_HAIRLINE);
        strip.setBackground(sBg);

        TextView nameTv = new TextView(ctx);
        nameTv.setText(selectedPrim.name != null ? selectedPrim.name : ("Element #" + selectedPrim.elementId));
        nameTv.setTextSize(12f);
        nameTv.setTypeface(Typeface.DEFAULT_BOLD);
        nameTv.setTextColor(TEXT_PRIMARY);
        nameTv.setSingleLine(true);
        nameTv.setEllipsize(TextUtils.TruncateAt.END);
        strip.addView(nameTv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView idTv = new TextView(ctx);
        idTv.setText("#" + selectedPrim.elementId);
        idTv.setTextSize(11f);
        idTv.setTypeface(Typeface.MONOSPACE);
        idTv.setTextColor(TEXT_MUTED);
        idTv.setPadding(dp(8), 0, 0, 0);
        strip.addView(idTv);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        stLp.setMargins(0, 0, 0, dp(6));
        bodyList.addView(strip, stLp);

        // 2. Single-row 4-action bar (`Isolate`, `Hide`, `Fit`, `Show All`) matching `properties.rs`
        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        addActionChip(actions, "Isolate", () -> { if (listener != null) listener.onIsolateElement(selectedPrim.elementId); });
        addActionChip(actions, "Hide", () -> { if (listener != null) listener.onToggleHideElement(selectedPrim.elementId); });
        addActionChip(actions, "Fit", () -> { if (listener != null) listener.onZoomElement(selectedPrim.elementId); });
        addActionChip(actions, "Show All", () -> { if (listener != null) listener.onShowAllElements(); });
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        actLp.setMargins(0, 0, 0, dp(10));
        bodyList.addView(actions, actLp);

        // 3. Flat hairline grouped key-value tables
        try {
            if (selectedPropsJson != null && !selectedPropsJson.isEmpty()) {
                JSONObject obj = new JSONObject(selectedPropsJson);
                JSONArray groups = obj.optJSONArray("groups");
                if (groups != null && groups.length() > 0) {
                    for (int g = 0; g < groups.length(); g++) {
                        JSONObject grp = groups.getJSONObject(g);
                        String cat = grp.optString("category", "Parameters");
                        JSONArray props = grp.optJSONArray("properties");
                        if (props == null || props.length() == 0) continue;
                        List<String[]> rows = new ArrayList<>();
                        for (int i = 0; i < props.length(); i++) {
                            JSONObject pr = props.getJSONObject(i);
                            String k = (!pr.isNull("display_name") && !pr.optString("display_name", "").isEmpty())
                                    ? pr.optString("display_name", "")
                                    : (pr.isNull("name") ? "" : pr.optString("name", ""));
                            String v = formatTaggedJsonValue(pr.opt("value"));
                            String u = pr.isNull("unit") ? "" : pr.optString("unit", "");
                            if ("null".equalsIgnoreCase(u)) u = "";
                            String val = u.isEmpty() ? v : (v + " " + u);
                            if (!filterQuery.isEmpty()
                                    && !k.toLowerCase(Locale.ROOT).contains(filterQuery)
                                    && !val.toLowerCase(Locale.ROOT).contains(filterQuery)) {
                                continue;
                            }
                            if (!k.isEmpty()) rows.add(new String[]{k, val});
                        }
                        if (!rows.isEmpty()) addPropertyGroupCard(cat, rows);
                    }
                    return;
                }
            }
        } catch (Throwable ignored) {}

        List<String[]> fallback = new ArrayList<>();
        fallback.add(new String[]{"Category", selectedPrim.category != null ? selectedPrim.category : "IFC"});
        fallback.add(new String[]{"Element ID", String.valueOf(selectedPrim.elementId)});
        if (selectedPrim.guid != null && !selectedPrim.guid.isEmpty()) {
            fallback.add(new String[]{"GlobalId", selectedPrim.guid});
        }
        addPropertyGroupCard("Identity", fallback);
    }

    private void addActionChip(LinearLayout row, String label, Runnable cb) {
        TextView btn = new TextView(ctx);
        btn.setText(label);
        btn.setTextSize(11f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(TEXT_PRIMARY);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(4), dp(6), dp(4), dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(SUBTLE_BG);
        bg.setCornerRadius(dp(7));
        bg.setStroke(Math.max(1, dp(1)), DIVIDER_HAIRLINE);
        btn.setBackground(bg);
        btn.setOnClickListener(v -> cb.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(2), 0, dp(2), 0);
        row.addView(btn, lp);
    }

    private void addPropertyGroupCard(String category, List<String[]> rows) {
        TextView cap = new TextView(ctx);
        cap.setText(category.toUpperCase(Locale.ROOT));
        cap.setTextSize(10f);
        cap.setTypeface(Typeface.DEFAULT_BOLD);
        cap.setTextColor(TEXT_MUTED);
        cap.setPadding(dp(2), dp(2), 0, dp(4));
        bodyList.addView(cap);

        LinearLayout card = makeHairlineCard();
        for (int i = 0; i < rows.size(); i++) {
            String[] kv = rows.get(i);
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(6), dp(10), dp(6));

            TextView kTv = new TextView(ctx);
            kTv.setText(kv[0]);
            kTv.setTextSize(11.5f);
            kTv.setTextColor(TEXT_SECONDARY);
            kTv.setSingleLine(true);
            kTv.setEllipsize(TextUtils.TruncateAt.END);
            row.addView(kTv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.40f));

            TextView vTv = new TextView(ctx);
            vTv.setText(kv[1]);
            vTv.setTextSize(11.5f);
            vTv.setTypeface(Typeface.DEFAULT_BOLD);
            vTv.setTextColor(TEXT_PRIMARY);
            vTv.setGravity(Gravity.END);
            vTv.setMaxLines(2);
            vTv.setEllipsize(TextUtils.TruncateAt.END);
            row.addView(vTv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.60f));

            card.addView(row);
            if (i < rows.size() - 1) {
                View sep = new View(ctx);
                sep.setBackgroundColor(DIVIDER_HAIRLINE);
                card.addView(sep, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));
            }
        }
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.setMargins(0, 0, 0, dp(8));
        bodyList.addView(card, clp);
    }

    private LinearLayout makeHairlineCard() {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(SURFACE_WHITE);
        bg.setCornerRadius(dp(9));
        bg.setStroke(Math.max(1, dp(1)), BORDER_HAIRLINE);
        card.setBackground(bg);
        return card;
    }

    private static String formatTaggedJsonValue(Object raw) {
        if (raw == null || raw == JSONObject.NULL) return "";
        if (raw instanceof JSONObject) {
            JSONObject obj = (JSONObject) raw;
            if (obj.has("String") && !obj.isNull("String")) return obj.optString("String", "");
            if (obj.has("Float") && !obj.isNull("Float")) return String.format(Locale.US, "%.3f", obj.optDouble("Float", 0.0)).replaceAll("0+$", "").replaceAll("\\.$", "");
            if (obj.has("Double") && !obj.isNull("Double")) return String.format(Locale.US, "%.3f", obj.optDouble("Double", 0.0)).replaceAll("0+$", "").replaceAll("\\.$", "");
            if (obj.has("Integer") && !obj.isNull("Integer")) return String.valueOf(obj.optLong("Integer", 0L));
            if (obj.has("Int") && !obj.isNull("Int")) return String.valueOf(obj.optLong("Int", 0L));
            if (obj.has("Boolean") && !obj.isNull("Boolean")) return obj.optBoolean("Boolean") ? "Yes" : "No";
            if (obj.has("Bool") && !obj.isNull("Bool")) return obj.optBoolean("Bool") ? "Yes" : "No";
        }
        String s = String.valueOf(raw);
        return "null".equalsIgnoreCase(s) ? "" : s;
    }

    private int dp(int v) { return Math.round(v * d); }
}

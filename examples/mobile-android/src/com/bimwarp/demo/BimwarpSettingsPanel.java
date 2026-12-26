package com.bimwarp.demo;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import com.bimwarp.sdk.ui.BimwarpVectorIcons;

/**
 * Verbatim Android port of Bimwarp Native Viewer's Antigravity Flat-Hairline Settings Panel
 * (`settings_display.rs` + `StudioSettingsPanel.tsx`).
 *
 * Strict flat-hairline craft: pure `#FFFFFF` surface, `1dp #E2E6ED` hairline border, ZERO drop
 * shadow, `#F3F5F8` segmented control (`Visuals` | `Navigation` | `Display`), live visual style
 * toggles, CAD edges, ViewCube / Triad / Header visibility switches, and camera preset buttons.
 */
public final class BimwarpSettingsPanel {

    public interface Listener {
        void onToggleEdges(boolean enabled);
        void onToggleGhost(boolean enabled);
        void onToggleColorize(boolean enabled);
        void onToggleViewCube(boolean visible);
        void onToggleAxisTriad(boolean visible);
        void onToggleTopBar(boolean visible);
        void onSelectPreset(String preset);
        void onRestoreDefaults();
        void onClose();
    }

    public static final class State {
        public boolean edgesEnabled = true;
        public boolean ghostEnabled = false;
        public boolean colorizeEnabled = false;
        public boolean viewCubeVisible = true;
        public boolean axisTriadVisible = true;
        public boolean topBarVisible = false;
    }

    private static final int SURFACE_WHITE = 0xFFFFFFFF;
    private static final int BORDER_HAIRLINE = 0xFFE2E6ED;
    private static final int DIVIDER_HAIRLINE = 0xFFE8EBF0;
    private static final int SUBTLE_BG = 0xFFF3F5F8;
    private static final int TEXT_PRIMARY = 0xFF14181F;
    private static final int TEXT_SECONDARY = 0xFF5C6676;
    private static final int ACCENT = 0xFF2573EB;
    private static final int ACCENT_SOFT = 0x162573EB;

    private final Context ctx;
    private final float d;
    private final Listener listener;
    private final LinearLayout rootCard;
    private final LinearLayout segTrack;
    private final LinearLayout bodyCol;
    private final TextView[] segButtons = new TextView[3];

    private int activeTab = 0; // 0 = Visuals, 1 = Navigation, 2 = Display
    private State currentState = new State();

    public BimwarpSettingsPanel(Context ctx, Listener listener) {
        this.ctx = ctx;
        this.d = ctx.getResources().getDisplayMetrics().density;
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

        // Header row: Settings glyph + title + Defaults pill + Close X
        LinearLayout hdr = new LinearLayout(ctx);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(dp(14), dp(11), dp(10), dp(9));

        ImageView icon = new ImageView(ctx);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setImageDrawable(BimwarpVectorIcons.createGlyph(ctx, BimwarpVectorIcons.Glyph.SETTINGS, 17, ACCENT));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(17), dp(17));
        ilp.setMargins(0, 0, dp(8), 0);
        hdr.addView(icon, ilp);

        TextView title = new TextView(ctx);
        title.setText("Viewer Settings");
        title.setTextColor(TEXT_PRIMARY);
        title.setTextSize(13.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView defaultsBtn = new TextView(ctx);
        defaultsBtn.setText("Defaults");
        defaultsBtn.setTextColor(ACCENT);
        defaultsBtn.setTextSize(11.5f);
        defaultsBtn.setTypeface(Typeface.DEFAULT_BOLD);
        defaultsBtn.setPadding(dp(9), dp(4), dp(9), dp(4));
        GradientDrawable defBg = new GradientDrawable();
        defBg.setColor(ACCENT_SOFT);
        defBg.setCornerRadius(dp(12));
        defaultsBtn.setBackground(defBg);
        defaultsBtn.setOnClickListener(v -> {
            if (listener != null) listener.onRestoreDefaults();
        });
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dlp.setMargins(0, 0, dp(6), 0);
        hdr.addView(defaultsBtn, dlp);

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

        // Antigravity 3-way segmented control
        segTrack = new LinearLayout(ctx);
        segTrack.setOrientation(LinearLayout.HORIZONTAL);
        segTrack.setPadding(dp(3), dp(3), dp(3), dp(3));
        GradientDrawable stBg = new GradientDrawable();
        stBg.setColor(SUBTLE_BG);
        stBg.setCornerRadius(dp(9));
        segTrack.setBackground(stBg);
        String[] tabNames = { "Visuals", "Navigation", "Display" };
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView tb = new TextView(ctx);
            tb.setText(tabNames[i]);
            tb.setTextSize(11.5f);
            tb.setGravity(Gravity.CENTER);
            tb.setPadding(dp(6), dp(5), dp(6), dp(5));
            tb.setOnClickListener(v -> {
                activeTab = idx;
                renderBody();
            });
            segButtons[i] = tb;
            segTrack.addView(tb, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        }
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        stLp.setMargins(dp(12), 0, dp(12), dp(10));
        rootCard.addView(segTrack, stLp);

        View div = new View(ctx);
        div.setBackgroundColor(DIVIDER_HAIRLINE);
        rootCard.addView(div, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));

        ScrollView scroll = new ScrollView(ctx);
        bodyCol = new LinearLayout(ctx);
        bodyCol.setOrientation(LinearLayout.VERTICAL);
        bodyCol.setPadding(dp(12), dp(10), dp(12), dp(12));
        scroll.addView(bodyCol);
        rootCard.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(220)));
    }

    public View getView() { return rootCard; }
    public boolean isVisible() { return rootCard.getVisibility() == View.VISIBLE; }

    public void show(State st) {
        this.currentState = st;
        rootCard.setVisibility(View.VISIBLE);
        renderBody();
    }

    public void syncState(State st) {
        this.currentState = st;
        if (isVisible()) renderBody();
    }

    public void hide() {
        rootCard.setVisibility(View.GONE);
    }

    private void renderBody() {
        for (int i = 0; i < 3; i++) {
            boolean active = (i == activeTab);
            GradientDrawable b = new GradientDrawable();
            b.setCornerRadius(dp(7));
            b.setColor(active ? SURFACE_WHITE : Color.TRANSPARENT);
            if (active) b.setStroke(Math.max(1, dp(1)), BORDER_HAIRLINE);
            segButtons[i].setBackground(b);
            segButtons[i].setTextColor(active ? TEXT_PRIMARY : TEXT_SECONDARY);
            segButtons[i].setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        }

        bodyCol.removeAllViews();
        if (activeTab == 0) {
            // Visuals: Visual Style 2x2 grid + Edge / X-Ray switches
            addSectionCaption("VISUAL STYLE");
            LinearLayout row1 = new LinearLayout(ctx);
            row1.setOrientation(LinearLayout.HORIZONTAL);
            boolean shadedEdges = currentState.edgesEnabled && !currentState.ghostEnabled && !currentState.colorizeEnabled;
            boolean shadedOnly = !currentState.edgesEnabled && !currentState.ghostEnabled && !currentState.colorizeEnabled;
            addStyleCard(row1, "Shaded + Edges", "Crisp B-Rep creases", shadedEdges, () -> {
                if (listener != null) {
                    listener.onToggleEdges(true);
                    listener.onToggleGhost(false);
                    listener.onToggleColorize(false);
                }
            });
            addStyleCard(row1, "Shaded", "Smooth architectural", shadedOnly, () -> {
                if (listener != null) {
                    listener.onToggleEdges(false);
                    listener.onToggleGhost(false);
                    listener.onToggleColorize(false);
                }
            });
            bodyCol.addView(row1);

            LinearLayout row2 = new LinearLayout(ctx);
            row2.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams r2Lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            r2Lp.setMargins(0, dp(6), 0, dp(10));
            addStyleCard(row2, "X-Ray Ghost", "Translucent structure", currentState.ghostEnabled, () -> {
                if (listener != null) listener.onToggleGhost(!currentState.ghostEnabled);
            });
            addStyleCard(row2, "Category Color", "Color by IFC class", currentState.colorizeEnabled, () -> {
                if (listener != null) listener.onToggleColorize(!currentState.colorizeEnabled);
            });
            bodyCol.addView(row2, r2Lp);

            LinearLayout card = makeGroupedCard();
            addToggleRow(card, "CAD Crease Edges", "24 deg B-Rep technical outlines", currentState.edgesEnabled,
                    checked -> { if (listener != null) listener.onToggleEdges(checked); }, false);
            bodyCol.addView(card);
        } else if (activeTab == 1) {
            // Navigation: Camera Presets + Gizmo toggles
            addSectionCaption("CAMERA PRESETS");
            LinearLayout pRow = new LinearLayout(ctx);
            pRow.setOrientation(LinearLayout.HORIZONTAL);
            String[][] presets = {{"ISO", "iso"}, {"Top", "top"}, {"Front", "front"}, {"Right", "right"}};
            for (String[] p : presets) {
                TextView btn = new TextView(ctx);
                btn.setText(p[0]);
                btn.setTextSize(12f);
                btn.setTypeface(Typeface.DEFAULT_BOLD);
                btn.setTextColor(TEXT_PRIMARY);
                btn.setGravity(Gravity.CENTER);
                btn.setPadding(dp(6), dp(7), dp(6), dp(7));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(SUBTLE_BG);
                bg.setCornerRadius(dp(8));
                bg.setStroke(Math.max(1, dp(1)), DIVIDER_HAIRLINE);
                btn.setBackground(bg);
                final String presetKey = p[1];
                btn.setOnClickListener(v -> { if (listener != null) listener.onSelectPreset(presetKey); });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(dp(2), 0, dp(2), 0);
                pRow.addView(btn, lp);
            }
            LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            prLp.setMargins(0, 0, 0, dp(10));
            bodyCol.addView(pRow, prLp);

            addSectionCaption("VIEWPORT GIZMOS");
            LinearLayout card = makeGroupedCard();
            addToggleRow(card, "3D ViewCube & Compass", "Top-right orientation cube", currentState.viewCubeVisible,
                    checked -> { if (listener != null) listener.onToggleViewCube(checked); }, true);
            addToggleRow(card, "XYZ Axis Triad", "Bottom-left coordinate gizmo", currentState.axisTriadVisible,
                    checked -> { if (listener != null) listener.onToggleAxisTriad(checked); }, false);
            bodyCol.addView(card);
        } else {
            // Display / SDK Chrome Controls
            addSectionCaption("SDK OVERLAY CHROME");
            LinearLayout card = makeGroupedCard();
            addToggleRow(card, "Top Header Bar", "Optional model title bar (hidden by default)", currentState.topBarVisible,
                    checked -> { if (listener != null) listener.onToggleTopBar(checked); }, true);
            addToggleRow(card, "CAD Crease Edges", "Technical edge lines over geometry", currentState.edgesEnabled,
                    checked -> { if (listener != null) listener.onToggleEdges(checked); }, true);
            addToggleRow(card, "X-Ray Ghost Mode", "See interior MEP & structural elements", currentState.ghostEnabled,
                    checked -> { if (listener != null) listener.onToggleGhost(checked); }, false);
            bodyCol.addView(card);
        }
    }

    private void addSectionCaption(String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(10f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(TEXT_SECONDARY);
        tv.setPadding(dp(2), 0, 0, dp(5));
        bodyCol.addView(tv);
    }

    private void addStyleCard(LinearLayout row, String title, String desc, boolean active, Runnable onClick) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(10), dp(8), dp(10), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(9));
        bg.setColor(active ? ACCENT_SOFT : SUBTLE_BG);
        bg.setStroke(Math.max(1, dp(1)), active ? ACCENT : DIVIDER_HAIRLINE);
        box.setBackground(bg);

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextSize(12f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(active ? ACCENT : TEXT_PRIMARY);
        box.addView(t);

        TextView s = new TextView(ctx);
        s.setText(desc);
        s.setTextSize(10.5f);
        s.setTextColor(TEXT_SECONDARY);
        box.addView(s);

        box.setOnClickListener(v -> onClick.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(3), 0, dp(3), 0);
        row.addView(box, lp);
    }

    private LinearLayout makeGroupedCard() {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(SURFACE_WHITE);
        bg.setCornerRadius(dp(10));
        bg.setStroke(Math.max(1, dp(1)), BORDER_HAIRLINE);
        card.setBackground(bg);
        return card;
    }

    private interface BoolCallback { void onChanged(boolean value); }

    private void addToggleRow(LinearLayout card, String label, String hint, boolean checked,
                              BoolCallback cb, boolean dividerBelow) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(11), dp(8), dp(10), dp(8));

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(ctx);
        t.setText(label);
        t.setTextSize(12.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(TEXT_PRIMARY);
        col.addView(t);
        TextView h = new TextView(ctx);
        h.setText(hint);
        h.setTextSize(10.5f);
        h.setTextColor(TEXT_SECONDARY);
        col.addView(h);
        row.addView(col, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Switch sw = new Switch(ctx);
        sw.setChecked(checked);
        sw.setThumbTintList(ColorStateList.valueOf(Color.WHITE));
        sw.setTrackTintList(new ColorStateList(
                new int[][]{ new int[]{ android.R.attr.state_checked }, new int[]{} },
                new int[]{ ACCENT, 0xFFCBD5E1 }
        ));
        sw.setOnCheckedChangeListener((btn, val) -> cb.onChanged(val));
        row.addView(sw);
        card.addView(row);

        if (dividerBelow) {
            View div = new View(ctx);
            div.setBackgroundColor(DIVIDER_HAIRLINE);
            card.addView(div, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));
        }
    }

    private int dp(int v) { return Math.round(v * d); }
}

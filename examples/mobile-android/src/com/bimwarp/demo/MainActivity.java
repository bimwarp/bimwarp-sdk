package com.bimwarp.demo;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import com.bimwarp.sdk.BimwarpNative;
import com.bimwarp.sdk.ui.BimwarpUIConfig;
import com.bimwarp.sdk.ui.BimwarpVectorIcons;
import com.bimwarp.sdk.ui.BimwarpViewCubeView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;

/**
 * Bimwarp Android Native SDK Viewer Host (`MainActivity`).
 * Matches Bimwarp Native Viewer (`studio-native`) responsive flat-hairline UI:
 * - Default top header HIDDEN (`uiConfig.visibility.topBar == false`) for 100% viewport space;
 *   when toggled ON, brand logo renders flat transparent `#0071E3` with ZERO circular frame.
 * - Verbatim Native Viewer 3D ViewCube (with compass ring, N/E/S/W, pearl faces, dashed edges)
 *   and Bottom-Left interactive XYZ Axis Triad (inverted white rings + conical arrowheads).
 * - Antigravity flat-hairline Panels (Model Tree, Properties with 4-action bar, full Settings panel)
 *   with ZERO drop shadows, and exact Viewer Mobile Dock (`[Tree][Props] | [Fit][Measure][Section] | [Settings][More]`).
 * - Commercial Live Share strictly hidden by default (`uiConfig.visibility.liveShare == false`).
 */
public final class MainActivity extends Activity {

    private static final long PINCH_RELEASE_GUARD_MS = 180L;
    private static final long LONG_PRESS_DELAY_MS = 430L;
    private static final int STUDIO_CANVAS_BG = 0xFFF2F5F9;
    private static final int BORDER_HAIRLINE = 0xFFE2E6ED;
    private static final int DIVIDER_HAIRLINE = 0xFFE8EBF0;
    private static final int SUBTLE_BG = 0xFFF3F5F8;

    private final BimwarpUIConfig uiConfig = new BimwarpUIConfig();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private float density;

    private GLSurfaceView glView;
    private BimGlRenderer renderer;
    private LinearLayout optionalTopBar;
    private BimwarpViewCubeView viewCube;
    private BimwarpViewCubeView.AxisTriadView axisTriad;
    private BimMeasureOverlayView measureOverlay;
    private BimwarpInspectorPanel inspectorPanel;
    private BimwarpSettingsPanel settingsPanel;

    private TextView modelCountBadge;
    private TextView showAllChip;
    private TextView measureBanner;
    private LinearLayout walkHudBar;
    private LinearLayout walkAutoBtn;
    private ImageView walkAutoIcon;
    private TextView walkAutoLabel;
    private final TextView[] walkSpeedChips = new TextView[4];
    private LinearLayout levelsBar;
    private LinearLayout sectionBar;
    private LinearLayout morePopover;
    private TextView sectionPctLabel;

    private ImageView btnTree, btnProps, btnFit, btnMeasure, btnSection, btnSettings, btnMore;
    private LinearLayout tileWalk, tileLevels, tileGhost, tileColorize, tileReset;

    private GlbMeshLoader.LoadedScene currentScene;
    private File pkgDirRef;
    private long nativeSessionHandle = 0L;
    private GlbMeshLoader.DrawPrimitive selectedPrim;

    private boolean walkMode = false;
    private boolean autoWalk = false;
    private float walkSpeedMps = 2.5f;
    private boolean levelsVisible = false;
    private boolean sectionVisible = false;
    private boolean moreMenuVisible = false;
    private boolean measureMode = false;
    private boolean colorizeEnabled = false;
    private boolean ghostEnabled = false;
    private boolean edgesEnabled = true;
    private float[] measurePointA = null;
    private float[] measurePointB = null;

    private float downX, downY, prevX, prevY;
    private float prevMidX, prevMidY, prevPinchDist;
    private boolean movedDuringTouch = false;
    private boolean twoFingerActive = false;
    private boolean longPressTriggered = false;
    private long pinchReleaseGuardUntilMs = 0L;

    private final Runnable longPressRunnable = () -> {
        if (!movedDuringTouch && !twoFingerActive && uiConfig.visibility.contextMenu) {
            longPressTriggered = true;
            openContextMenuAt(downX, downY);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        density = getResources().getDisplayMetrics().density;
        getWindow().setStatusBarColor(STUDIO_CANVAS_BG);
        getWindow().setNavigationBarColor(STUDIO_CANVAS_BG);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        FrameLayout root = new FrameLayout(this);
        root.setFitsSystemWindows(true);
        root.setBackgroundColor(STUDIO_CANVAS_BG);

        glView = new GLSurfaceView(this);
        glView.setEGLContextClientVersion(3);
        renderer = new BimGlRenderer();
        glView.setRenderer(renderer);
        glView.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        setupViewportTouchHandling();
        root.addView(glView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        measureOverlay = new BimMeasureOverlayView(this);
        root.addView(measureOverlay, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        if (uiConfig.uiMode == BimwarpUIConfig.UiMode.STUDIO) {
            buildNativeParityOverlay(root);
        }

        setContentView(root);
        startNativeSdkLoad();
    }

    private void setupViewportTouchHandling() {
        glView.setOnTouchListener((v, ev) -> {
            int act = ev.getActionMasked();
            int ptrs = ev.getPointerCount();
            long now = SystemClock.uptimeMillis();

            if (act == MotionEvent.ACTION_DOWN) {
                downX = prevX = ev.getX();
                downY = prevY = ev.getY();
                movedDuringTouch = false;
                twoFingerActive = false;
                longPressTriggered = false;
                renderer.beginOrbitAt(downX, downY);
                mainHandler.removeCallbacks(longPressRunnable);
                mainHandler.postDelayed(longPressRunnable, LONG_PRESS_DELAY_MS);
            } else if (act == MotionEvent.ACTION_POINTER_DOWN && ptrs == 2) {
                mainHandler.removeCallbacks(longPressRunnable);
                float x0 = ev.getX(0), y0 = ev.getY(0);
                float x1 = ev.getX(1), y1 = ev.getY(1);
                prevMidX = 0.5f * (x0 + x1);
                prevMidY = 0.5f * (y0 + y1);
                prevPinchDist = (float) Math.hypot(x1 - x0, y1 - y0);
                twoFingerActive = true;
                movedDuringTouch = true;
                renderer.beginTwoFingerPan(prevMidX, prevMidY);
            } else if (act == MotionEvent.ACTION_MOVE) {
                if (ptrs >= 2) {
                    float x0 = ev.getX(0), y0 = ev.getY(0);
                    float x1 = ev.getX(1), y1 = ev.getY(1);
                    float midX = 0.5f * (x0 + x1);
                    float midY = 0.5f * (y0 + y1);
                    float dist = (float) Math.hypot(x1 - x0, y1 - y0);
                    if (!twoFingerActive) {
                        twoFingerActive = true;
                        prevMidX = midX; prevMidY = midY; prevPinchDist = dist;
                        renderer.beginTwoFingerPan(midX, midY);
                    } else {
                        float scale = (prevPinchDist > 8f && dist > 8f) ? (dist / prevPinchDist) : 1.0f;
                        renderer.applyTwoFingerPanAndZoom(midX - prevMidX, midY - prevMidY, scale);
                        prevMidX = midX; prevMidY = midY; prevPinchDist = dist;
                    }
                    movedDuringTouch = true;
                } else if (ptrs == 1 && !twoFingerActive && now >= pinchReleaseGuardUntilMs) {
                    float dx = ev.getX() - prevX;
                    float dy = ev.getY() - prevY;
                    if (Math.hypot(ev.getX() - downX, ev.getY() - downY) > dp(6)) {
                        movedDuringTouch = true;
                        mainHandler.removeCallbacks(longPressRunnable);
                    }
                    if (movedDuringTouch) renderer.orbitByPixels(dx, dy);
                    prevX = ev.getX(); prevY = ev.getY();
                } else if (ptrs == 1) {
                    prevX = ev.getX(); prevY = ev.getY();
                }
            } else if (act == MotionEvent.ACTION_POINTER_UP && ptrs == 2) {
                int keepIdx = (ev.getActionIndex() == 0) ? 1 : 0;
                prevX = ev.getX(keepIdx);
                prevY = ev.getY(keepIdx);
                twoFingerActive = false;
                movedDuringTouch = true;
                pinchReleaseGuardUntilMs = now + PINCH_RELEASE_GUARD_MS;
            } else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                mainHandler.removeCallbacks(longPressRunnable);
                twoFingerActive = false;
                if (act == MotionEvent.ACTION_UP && !movedDuringTouch && !longPressTriggered
                        && now >= pinchReleaseGuardUntilMs) {
                    handleTapPick(ev.getX(), ev.getY());
                }
            }
            return true;
        });
    }

    private void buildNativeParityOverlay(FrameLayout root) {
        // 1. Optional Top Header Bar — HIDDEN BY DEFAULT (`uiConfig.visibility.topBar == false`)
        //    When explicitly enabled, logo is flat transparent `#0071E3` with ZERO circular frame!
        optionalTopBar = new LinearLayout(this);
        optionalTopBar.setOrientation(LinearLayout.HORIZONTAL);
        optionalTopBar.setGravity(Gravity.CENTER_VERTICAL);
        optionalTopBar.setVisibility(uiConfig.visibility.topBar ? View.VISIBLE : View.GONE);

        ImageView flatLogo = new ImageView(this);
        flatLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        flatLogo.setImageDrawable(BimwarpVectorIcons.createBrandMark(this, 24));
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(24), dp(24));
        logoLp.setMargins(dp(4), 0, dp(10), 0);
        optionalTopBar.addView(flatLogo, logoLp);

        LinearLayout modelPill = makeFlatPill(18);
        modelPill.setOrientation(LinearLayout.HORIZONTAL);
        modelPill.setGravity(Gravity.CENTER_VERTICAL);
        modelPill.setPadding(dp(11), 0, dp(9), 0);
        TextView title = new TextView(this);
        title.setText("Duplex_Apartment.ifc");
        title.setTextColor(BimwarpVectorIcons.COLOR_INK_PRIMARY);
        title.setTextSize(12.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        modelPill.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        modelCountBadge = new TextView(this);
        modelCountBadge.setText("...");
        modelCountBadge.setTextColor(BimwarpVectorIcons.COLOR_INK_SECONDARY);
        modelCountBadge.setTextSize(10.5f);
        modelCountBadge.setPadding(dp(6), dp(2), dp(6), dp(2));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(SUBTLE_BG);
        badgeBg.setCornerRadius(dp(6));
        modelCountBadge.setBackground(badgeBg);
        modelPill.addView(modelCountBadge);
        optionalTopBar.addView(modelPill, new LinearLayout.LayoutParams(0, dp(34), 1f));

        FrameLayout.LayoutParams topLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        topLp.gravity = Gravity.TOP;
        topLp.setMargins(dp(12), dp(10), dp(12), 0);
        root.addView(optionalTopBar, topLp);

        // 2. Verbatim Native Viewer 3D ViewCube (top-right, 104dp with drag-to-orbit + corner passthrough!)
        viewCube = new BimwarpViewCubeView(this, preset -> renderer.setCameraPreset(preset));
        viewCube.setOrbitListener((dx, dy) -> renderer.orbitByPixels(dx, dy));
        viewCube.setVisibility(uiConfig.visibility.viewCube ? View.VISIBLE : View.GONE);
        FrameLayout.LayoutParams cubeLp = new FrameLayout.LayoutParams(dp(104), dp(104));
        cubeLp.gravity = Gravity.TOP | Gravity.END;
        cubeLp.setMargins(0, dp(10), dp(8), 0);
        root.addView(viewCube, cubeLp);

        // Contextual top-left stack (Show All when hidden + Measure readout when active)
        LinearLayout topLeftHud = new LinearLayout(this);
        topLeftHud.setOrientation(LinearLayout.VERTICAL);

        showAllChip = new TextView(this);
        showAllChip.setText(uiConfig.localization.t("ctx.showAll"));
        showAllChip.setTextSize(11.5f);
        showAllChip.setTypeface(Typeface.DEFAULT_BOLD);
        showAllChip.setTextColor(BimwarpVectorIcons.COLOR_BRAND_BLUE);
        showAllChip.setPadding(dp(11), dp(6), dp(11), dp(6));
        GradientDrawable saBg = new GradientDrawable();
        saBg.setColor(Color.WHITE);
        saBg.setCornerRadius(dp(16));
        saBg.setStroke(Math.max(1, dp(1)), BORDER_HAIRLINE);
        showAllChip.setBackground(saBg);
        showAllChip.setVisibility(View.GONE);
        showAllChip.setOnClickListener(v -> {
            renderer.showAllElements();
            showAllChip.setVisibility(View.GONE);
        });
        topLeftHud.addView(showAllChip);

        measureBanner = new TextView(this);
        measureBanner.setVisibility(View.GONE);
        measureBanner.setTextColor(Color.WHITE);
        measureBanner.setTextSize(12f);
        measureBanner.setTypeface(Typeface.DEFAULT_BOLD);
        measureBanner.setPadding(dp(12), dp(6), dp(12), dp(6));
        GradientDrawable mBg = new GradientDrawable();
        mBg.setColor(0xEB14181F);
        mBg.setCornerRadius(dp(16));
        measureBanner.setBackground(mBg);
        LinearLayout.LayoutParams mbLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        mbLp.setMargins(0, dp(6), 0, 0);
        topLeftHud.addView(measureBanner, mbLp);

        FrameLayout.LayoutParams tlLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        tlLp.gravity = Gravity.TOP | Gravity.START;
        tlLp.setMargins(dp(12), dp(14), dp(120), 0);
        root.addView(topLeftHud, tlLp);

        // 3. Bottom Stack: Verbatim Native Viewer Axis Triad + Sliders + Flat-Hairline Panels + Dock
        LinearLayout bottomStack = new LinearLayout(this);
        bottomStack.setOrientation(LinearLayout.VERTICAL);
        bottomStack.setGravity(Gravity.CENTER_HORIZONTAL);

        axisTriad = new BimwarpViewCubeView.AxisTriadView(this, preset -> renderer.setCameraPreset(preset));
        axisTriad.setVisibility(uiConfig.visibility.axisTriad ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(dp(92), dp(92));
        tlp.gravity = Gravity.START;
        tlp.setMargins(dp(0), 0, 0, dp(2));
        bottomStack.addView(axisTriad, tlp);

        // Levels Bar
        levelsBar = makeFlatPill(14);
        levelsBar.setOrientation(LinearLayout.HORIZONTAL);
        levelsBar.setVisibility(View.GONE);
        levelsBar.setPadding(dp(6), dp(6), dp(6), dp(6));
        String[] lvlNames = { "All", "Roof", "L2", "L1" };
        float[] lvlFracs = { 1.0f, 0.86f, 0.56f, 0.28f };
        for (int i = 0; i < lvlNames.length; i++) {
            final float frac = lvlFracs[i];
            TextView lb = new TextView(this);
            lb.setText(lvlNames[i]);
            lb.setTextSize(11.5f);
            lb.setTypeface(Typeface.DEFAULT_BOLD);
            lb.setTextColor(BimwarpVectorIcons.COLOR_INK_PRIMARY);
            lb.setGravity(Gravity.CENTER);
            lb.setPadding(dp(8), dp(6), dp(8), dp(6));
            GradientDrawable lBg = new GradientDrawable();
            lBg.setColor(SUBTLE_BG);
            lBg.setCornerRadius(dp(9));
            lb.setBackground(lBg);
            lb.setOnClickListener(v -> renderer.setSectionFraction(frac));
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            llp.setMargins(dp(3), 0, dp(3), 0);
            levelsBar.addView(lb, llp);
        }
        LinearLayout.LayoutParams lvLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lvLp.setMargins(0, 0, 0, dp(8));
        bottomStack.addView(levelsBar, lvLp);

        // Smooth Section-Z Slider Pill (Apple blue)
        sectionBar = makeFlatPill(14);
        sectionBar.setOrientation(LinearLayout.HORIZONTAL);
        sectionBar.setGravity(Gravity.CENTER_VERTICAL);
        sectionBar.setVisibility(View.GONE);
        sectionBar.setPadding(dp(12), dp(6), dp(12), dp(6));
        ImageView secIcon = new ImageView(this);
        secIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        secIcon.setImageDrawable(BimwarpVectorIcons.createGlyph(
                this, BimwarpVectorIcons.Glyph.SECTION_CUT, 18, BimwarpVectorIcons.COLOR_BRAND_BLUE));
        sectionBar.addView(secIcon, new LinearLayout.LayoutParams(dp(18), dp(18)));

        SeekBar slider = new SeekBar(this);
        slider.setMax(100);
        slider.setProgress(62);
        slider.setThumbTintList(ColorStateList.valueOf(BimwarpVectorIcons.COLOR_BRAND_BLUE));
        slider.setProgressTintList(ColorStateList.valueOf(BimwarpVectorIcons.COLOR_BRAND_BLUE));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                float frac = 0.08f + 0.92f * (p / 100f);
                renderer.setSectionFraction(frac);
                sectionPctLabel.setText(Math.round(frac * 100f) + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        LinearLayout.LayoutParams sllp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        sllp.setMargins(dp(8), 0, dp(8), 0);
        sectionBar.addView(slider, sllp);

        sectionPctLabel = new TextView(this);
        sectionPctLabel.setText("62%");
        sectionPctLabel.setTextSize(11.5f);
        sectionPctLabel.setTypeface(Typeface.MONOSPACE);
        sectionPctLabel.setTextColor(BimwarpVectorIcons.COLOR_INK_SECONDARY);
        sectionBar.addView(sectionPctLabel);
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sbLp.setMargins(0, 0, 0, dp(8));
        bottomStack.addView(sectionBar, sbLp);

        // First-Person Walk + Auto Walk + Speed Selector HUD (flat-hairline Antigravity bar)
        walkHudBar = makeFlatPill(14);
        walkHudBar.setOrientation(LinearLayout.HORIZONTAL);
        walkHudBar.setGravity(Gravity.CENTER_VERTICAL);
        walkHudBar.setVisibility(View.GONE);
        walkHudBar.setPadding(dp(6), dp(6), dp(6), dp(6));

        walkAutoBtn = new LinearLayout(this);
        walkAutoBtn.setOrientation(LinearLayout.HORIZONTAL);
        walkAutoBtn.setGravity(Gravity.CENTER_VERTICAL);
        walkAutoBtn.setPadding(dp(10), dp(6), dp(11), dp(6));
        walkAutoIcon = new ImageView(this);
        walkAutoIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams waiLp = new LinearLayout.LayoutParams(dp(14), dp(14));
        waiLp.setMargins(0, 0, dp(5), 0);
        walkAutoBtn.addView(walkAutoIcon, waiLp);
        walkAutoLabel = new TextView(this);
        walkAutoLabel.setText("Auto Walk");
        walkAutoLabel.setTextSize(11.5f);
        walkAutoLabel.setTypeface(Typeface.DEFAULT_BOLD);
        walkAutoBtn.addView(walkAutoLabel);
        walkAutoBtn.setOnClickListener(v -> {
            autoWalk = !autoWalk;
            renderer.setAutoWalk(autoWalk);
            refreshWalkHud();
        });
        LinearLayout.LayoutParams waLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        waLp.setMargins(0, 0, dp(6), 0);
        walkHudBar.addView(walkAutoBtn, waLp);

        float[] speedValues = { 1.2f, 2.5f, 5.0f, 10.0f };
        String[] speedLabels = { "0.5x", "1x", "2x", "4x" };
        for (int i = 0; i < 4; i++) {
            final float sp = speedValues[i];
            TextView sc = new TextView(this);
            sc.setText(speedLabels[i]);
            sc.setSingleLine(true);
            sc.setTextSize(10.5f);
            sc.setTypeface(Typeface.DEFAULT_BOLD);
            sc.setGravity(Gravity.CENTER);
            sc.setPadding(dp(4), dp(5), dp(4), dp(5));
            sc.setOnClickListener(v -> {
                walkSpeedMps = sp;
                renderer.setWalkSpeed(sp);
                refreshWalkHud();
            });
            walkSpeedChips[i] = sc;
            LinearLayout.LayoutParams sclp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            sclp.setMargins(dp(2), 0, dp(2), 0);
            walkHudBar.addView(sc, sclp);
        }

        TextView zDown = makeTinyHudBtn("-Z", v -> renderer.stepWalkElevation(-0.6f));
        TextView zUp = makeTinyHudBtn("+Z", v -> renderer.stepWalkElevation(0.6f));
        LinearLayout.LayoutParams zLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        zLp.setMargins(dp(4), 0, 0, 0);
        walkHudBar.addView(zDown, zLp);
        walkHudBar.addView(zUp, zLp);

        ImageView exitWalk = new ImageView(this);
        exitWalk.setScaleType(ImageView.ScaleType.FIT_CENTER);
        exitWalk.setPadding(dp(6), dp(6), dp(6), dp(6));
        exitWalk.setImageDrawable(BimwarpVectorIcons.createGlyph(this, BimwarpVectorIcons.Glyph.CLOSE, 14, BimwarpVectorIcons.COLOR_INK_SECONDARY));
        exitWalk.setOnClickListener(v -> setWalkModeActive(false));
        LinearLayout.LayoutParams ewLp = new LinearLayout.LayoutParams(dp(26), dp(26));
        ewLp.setMargins(dp(4), 0, 0, 0);
        walkHudBar.addView(exitWalk, ewLp);

        LinearLayout.LayoutParams whLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        whLp.setMargins(0, 0, 0, dp(8));
        bottomStack.addView(walkHudBar, whLp);
        refreshWalkHud();

        // Flat-Hairline More Tools Popover (Walk, Levels, X-Ray, Colorize, Reset)
        morePopover = makeFlatPill(14);
        morePopover.setOrientation(LinearLayout.HORIZONTAL);
        morePopover.setVisibility(View.GONE);
        morePopover.setPadding(dp(7), dp(7), dp(7), dp(7));
        tileWalk = addMoreTile(morePopover, BimwarpVectorIcons.Glyph.WALK_3D, "Walk", v -> {
            setWalkModeActive(!walkMode);
            closeMoreMenu();
        });
        tileLevels = addMoreTile(morePopover, BimwarpVectorIcons.Glyph.LEVELS, "Levels", v -> {
            levelsVisible = !levelsVisible;
            levelsBar.setVisibility(levelsVisible ? View.VISIBLE : View.GONE);
            if (!levelsVisible && !sectionVisible) renderer.setSectionFraction(1.0f);
            closeMoreMenu();
            refreshDockIcons();
        });
        tileGhost = addMoreTile(morePopover, BimwarpVectorIcons.Glyph.XRAY_GHOST, "X-Ray", v -> {
            ghostEnabled = !ghostEnabled;
            renderer.setGhostMode(ghostEnabled);
            closeMoreMenu();
            syncSettingsState();
            refreshDockIcons();
        });
        tileColorize = addMoreTile(morePopover, BimwarpVectorIcons.Glyph.COLORIZE, "Colorize", v -> {
            colorizeEnabled = !colorizeEnabled;
            renderer.setSmartColorize(colorizeEnabled);
            closeMoreMenu();
            syncSettingsState();
            refreshDockIcons();
        });
        tileReset = addMoreTile(morePopover, BimwarpVectorIcons.Glyph.RESET_VIEW, "Reset", v -> {
            resetAllViewerState();
            closeMoreMenu();
        });
        LinearLayout.LayoutParams moreLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        moreLp.setMargins(0, 0, 0, dp(8));
        bottomStack.addView(morePopover, moreLp);

        // Antigravity Flat-Hairline Settings Panel
        settingsPanel = new BimwarpSettingsPanel(this, new BimwarpSettingsPanel.Listener() {
            @Override public void onToggleEdges(boolean enabled) {
                edgesEnabled = enabled;
                renderer.setShowEdges(enabled);
                syncSettingsState();
                refreshDockIcons();
            }
            @Override public void onToggleGhost(boolean enabled) {
                ghostEnabled = enabled;
                renderer.setGhostMode(enabled);
                syncSettingsState();
                refreshDockIcons();
            }
            @Override public void onToggleColorize(boolean enabled) {
                colorizeEnabled = enabled;
                renderer.setSmartColorize(enabled);
                syncSettingsState();
                refreshDockIcons();
            }
            @Override public void onToggleViewCube(boolean visible) {
                uiConfig.visibility.viewCube = visible;
                if (viewCube != null) viewCube.setVisibility(visible ? View.VISIBLE : View.GONE);
                syncSettingsState();
            }
            @Override public void onToggleAxisTriad(boolean visible) {
                uiConfig.visibility.axisTriad = visible;
                updateTriadVisibility();
                syncSettingsState();
            }
            @Override public void onToggleTopBar(boolean visible) {
                uiConfig.visibility.topBar = visible;
                if (optionalTopBar != null) optionalTopBar.setVisibility(visible ? View.VISIBLE : View.GONE);
                // Shift ViewCube down slightly if optional header is turned on
                if (viewCube != null) {
                    FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) viewCube.getLayoutParams();
                    lp.topMargin = visible ? dp(50) : dp(10);
                    viewCube.setLayoutParams(lp);
                }
                syncSettingsState();
            }
            @Override public void onSelectPreset(String preset) {
                renderer.setCameraPreset(preset);
            }
            @Override public void onRestoreDefaults() {
                resetAllViewerState();
                syncSettingsState();
            }
            @Override public void onClose() {
                updateTriadVisibility();
                refreshDockIcons();
            }
        });
        LinearLayout.LayoutParams setLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        setLp.setMargins(0, 0, 0, dp(10));
        bottomStack.addView(settingsPanel.getView(), setLp);

        // Antigravity Flat-Hairline Inspector Panel (Model Tree & Properties)
        inspectorPanel = new BimwarpInspectorPanel(this, uiConfig, new BimwarpInspectorPanel.Listener() {
            @Override public void onSelectElement(GlbMeshLoader.DrawPrimitive prim) {
                selectElementAndInspect(prim, true);
            }
            @Override public void onToggleHideElement(int elementId) {
                renderer.hideElement(elementId);
                selectedPrim = null;
                if (showAllChip != null) showAllChip.setVisibility(View.VISIBLE);
                inspectorPanel.hide();
                updateTriadVisibility();
                refreshDockIcons();
            }
            @Override public void onIsolateElement(int elementId) {
                renderer.isolateElement(elementId);
                if (showAllChip != null) showAllChip.setVisibility(View.VISIBLE);
            }
            @Override public void onShowAllElements() {
                renderer.showAllElements();
                if (showAllChip != null) showAllChip.setVisibility(View.GONE);
            }
            @Override public void onZoomElement(int elementId) {
                renderer.zoomToElement(elementId);
            }
            @Override public void onClose() {
                updateTriadVisibility();
                refreshDockIcons();
            }
        });
        LinearLayout.LayoutParams inspLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        inspLp.setMargins(0, 0, 0, dp(10));
        bottomStack.addView(inspectorPanel.getView(), inspLp);

        // 4. Exact Viewer Mobile Flat-Hairline Bottom Dock (WITH Settings!)
        if (uiConfig.visibility.bottomDock) {
            LinearLayout dock = makeFlatPill(22);
            dock.setOrientation(LinearLayout.HORIZONTAL);
            dock.setGravity(Gravity.CENTER_VERTICAL);
            dock.setPadding(dp(5), dp(4), dp(5), dp(4));

            // Group 1: Model Tree | Properties
            btnTree = addDockButton(dock, v -> {
                closeMoreMenu();
                settingsPanel.hide();
                if ("tree".equals(inspectorPanel.getActiveMode())) inspectorPanel.hide();
                else inspectorPanel.showTree();
                updateTriadVisibility();
                refreshDockIcons();
            });
            btnProps = addDockButton(dock, v -> {
                closeMoreMenu();
                settingsPanel.hide();
                if ("params".equals(inspectorPanel.getActiveMode())) inspectorPanel.hide();
                else openPropertiesForCurrent();
                updateTriadVisibility();
                refreshDockIcons();
            });
            addDockDivider(dock);

            // Group 2: Fit View | Measure | Section
            btnFit = addDockButton(dock, v -> {
                closeMoreMenu();
                renderer.resetCamera();
            });
            btnMeasure = addDockButton(dock, v -> {
                closeMoreMenu();
                measureMode = !measureMode;
                measurePointA = null;
                measurePointB = null;
                if (measureOverlay != null) measureOverlay.clear();
                measureBanner.setVisibility(measureMode ? View.VISIBLE : View.GONE);
                measureBanner.setText("Tap point A on 3D model");
                refreshDockIcons();
            });
            btnSection = addDockButton(dock, v -> {
                closeMoreMenu();
                sectionVisible = !sectionVisible;
                sectionBar.setVisibility(sectionVisible ? View.VISIBLE : View.GONE);
                renderer.setSectionFraction(sectionVisible ? 0.62f : 1.0f);
                refreshDockIcons();
            });
            addDockDivider(dock);

            // Group 3: Settings | More Tools
            btnSettings = addDockButton(dock, v -> {
                closeMoreMenu();
                inspectorPanel.hide();
                if (settingsPanel.isVisible()) settingsPanel.hide();
                else settingsPanel.show(buildSettingsState());
                updateTriadVisibility();
                refreshDockIcons();
            });
            btnMore = addDockButton(dock, v -> {
                moreMenuVisible = !moreMenuVisible;
                morePopover.setVisibility(moreMenuVisible ? View.VISIBLE : View.GONE);
                refreshDockIcons();
            });

            LinearLayout.LayoutParams dockLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, dp(44));
            dockLp.gravity = Gravity.CENTER_HORIZONTAL;
            bottomStack.addView(dock, dockLp);
            refreshDockIcons();
        }

        FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        bLp.gravity = Gravity.BOTTOM;
        bLp.setMargins(dp(12), 0, dp(12), dp(12));
        root.addView(bottomStack, bLp);

        renderer.setOnCameraChangedListener((yaw, pitch) -> {
            if (viewCube != null) viewCube.updateCamera(yaw, pitch);
            if (axisTriad != null) axisTriad.updateCamera(yaw, pitch);
        });
        renderer.setOnFrameRenderedListener(() -> {
            float[] a = measurePointA;
            float[] b = measurePointB;
            if (measureOverlay != null && (a != null || b != null)) {
                float[] sA = (a != null) ? renderer.projectWorldToScreen(a) : null;
                float[] sB = (b != null) ? renderer.projectWorldToScreen(b) : null;
                measureOverlay.updatePoints(sA, sB, a, b);
            }
        });
    }

    private void setWalkModeActive(boolean active) {
        walkMode = active;
        if (!active) autoWalk = false;
        renderer.setWalkMode(active);
        renderer.setAutoWalk(autoWalk);
        renderer.setWalkSpeed(walkSpeedMps);
        if (walkHudBar != null) walkHudBar.setVisibility(active ? View.VISIBLE : View.GONE);
        refreshWalkHud();
        refreshDockIcons();
    }

    private void refreshWalkHud() {
        if (walkAutoBtn == null) return;
        GradientDrawable abg = new GradientDrawable();
        abg.setCornerRadius(dp(12));
        abg.setColor(autoWalk ? BimwarpVectorIcons.COLOR_BRAND_BLUE : SUBTLE_BG);
        if (!autoWalk) abg.setStroke(Math.max(1, dp(1)), DIVIDER_HAIRLINE);
        walkAutoBtn.setBackground(abg);
        int fg = autoWalk ? Color.WHITE : BimwarpVectorIcons.COLOR_INK_PRIMARY;
        walkAutoIcon.setImageDrawable(BimwarpVectorIcons.createGlyph(
                this, autoWalk ? BimwarpVectorIcons.Glyph.PAUSE : BimwarpVectorIcons.Glyph.PLAY, 14, fg));
        walkAutoLabel.setTextColor(fg);
        walkAutoLabel.setText(autoWalk ? "Walking" : "Auto Walk");

        float[] speedValues = { 1.2f, 2.5f, 5.0f, 10.0f };
        for (int i = 0; i < 4; i++) {
            boolean active = Math.abs(walkSpeedMps - speedValues[i]) < 0.25f;
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(9));
            bg.setColor(active ? BimwarpVectorIcons.COLOR_BRAND_BLUE : SUBTLE_BG);
            walkSpeedChips[i].setBackground(bg);
            walkSpeedChips[i].setTextColor(active ? Color.WHITE : BimwarpVectorIcons.COLOR_INK_SECONDARY);
        }
    }

    private TextView makeTinyHudBtn(String text, View.OnClickListener cb) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(10.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(BimwarpVectorIcons.COLOR_INK_PRIMARY);
        tv.setPadding(dp(7), dp(5), dp(7), dp(5));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(8));
        bg.setColor(SUBTLE_BG);
        bg.setStroke(Math.max(1, dp(1)), DIVIDER_HAIRLINE);
        tv.setBackground(bg);
        tv.setOnClickListener(cb);
        return tv;
    }

    private BimwarpSettingsPanel.State buildSettingsState() {
        BimwarpSettingsPanel.State s = new BimwarpSettingsPanel.State();
        s.edgesEnabled = edgesEnabled;
        s.ghostEnabled = ghostEnabled;
        s.colorizeEnabled = colorizeEnabled;
        s.viewCubeVisible = uiConfig.visibility.viewCube;
        s.axisTriadVisible = uiConfig.visibility.axisTriad;
        s.topBarVisible = uiConfig.visibility.topBar;
        return s;
    }

    private void syncSettingsState() {
        if (settingsPanel != null) settingsPanel.syncState(buildSettingsState());
    }

    private void updateTriadVisibility() {
        if (axisTriad == null) return;
        boolean sheetOpen = (inspectorPanel != null && !"none".equals(inspectorPanel.getActiveMode()))
                || (settingsPanel != null && settingsPanel.isVisible());
        axisTriad.setVisibility((uiConfig.visibility.axisTriad && !sheetOpen) ? View.VISIBLE : View.GONE);
    }

    private void closeMoreMenu() {
        moreMenuVisible = false;
        if (morePopover != null) morePopover.setVisibility(View.GONE);
    }

    private void resetAllViewerState() {
        selectedPrim = null;
        renderer.setSelectedElementId(-1);
        renderer.showAllElements();
        if (showAllChip != null) showAllChip.setVisibility(View.GONE);
        levelsVisible = false;
        levelsBar.setVisibility(View.GONE);
        sectionVisible = false;
        sectionBar.setVisibility(View.GONE);
        setWalkModeActive(false);
        measureMode = false;
        measurePointA = null;
        measurePointB = null;
        if (measureOverlay != null) measureOverlay.clear();
        measureBanner.setVisibility(View.GONE);
        colorizeEnabled = false;
        renderer.setSmartColorize(false);
        ghostEnabled = false;
        renderer.setGhostMode(false);
        edgesEnabled = true;
        renderer.setShowEdges(true);
        inspectorPanel.hide();
        settingsPanel.hide();
        updateTriadVisibility();
        renderer.setSectionFraction(1.0f);
        renderer.resetCamera();
        refreshDockIcons();
    }

    private void handleTapPick(float x, float y) {
        closeMoreMenu();
        if (measureMode) {
            float[] pt = renderer.raycastSurfacePoint(x, y);
            if (pt == null) {
                measureBanner.setText("Tap directly on a 3D surface");
                return;
            }
            if (measurePointA == null || measurePointB != null) {
                measurePointA = pt;
                measurePointB = null;
                measureBanner.setText("Point A set / Tap point B");
                if (measureOverlay != null) {
                    measureOverlay.updatePoints(renderer.projectWorldToScreen(pt), null, pt, null);
                }
            } else {
                measurePointB = pt;
                float dx = pt[0] - measurePointA[0], dy = pt[1] - measurePointA[1], dz = pt[2] - measurePointA[2];
                float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                measureBanner.setText(String.format(Locale.US, "%.2f m   dZ %.2f m  (Tap for new)", dist, Math.abs(dy)));
                if (measureOverlay != null) {
                    measureOverlay.updatePoints(
                            renderer.projectWorldToScreen(measurePointA),
                            renderer.projectWorldToScreen(measurePointB),
                            measurePointA, measurePointB);
                }
            }
            return;
        }
        GlbMeshLoader.DrawPrimitive hit = renderer.pickElementAt(x, y);
        if (hit != null) {
            selectElementAndInspect(hit, false);
        } else {
            selectedPrim = null;
            renderer.setSelectedElementId(-1);
            if (inspectorPanel != null && "params".equals(inspectorPanel.getActiveMode())) {
                inspectorPanel.hide();
                updateTriadVisibility();
                refreshDockIcons();
            }
        }
    }

    private void selectElementAndInspect(GlbMeshLoader.DrawPrimitive prim, boolean zoomTo) {
        selectedPrim = prim;
        renderer.setSelectedElementId(prim.elementId);
        if (zoomTo) renderer.zoomToElement(prim.elementId);
        if (settingsPanel != null) settingsPanel.hide();
        openPropertiesForCurrent();
        updateTriadVisibility();
        refreshDockIcons();
    }

    private void openPropertiesForCurrent() {
        if (inspectorPanel == null) return;
        String propsJson = null;
        if (selectedPrim != null && pkgDirRef != null) {
            try { propsJson = BimwarpNative.pkgGetElementPropsJson(pkgDirRef.getAbsolutePath(), selectedPrim.elementId); }
            catch (Throwable ignored) {}
        }
        inspectorPanel.showProperties(selectedPrim, propsJson);
    }

    private void openContextMenuAt(float x, float y) {
        GlbMeshLoader.DrawPrimitive hit = renderer.pickElementAt(x, y);
        if (hit != null) {
            selectedPrim = hit;
            renderer.setSelectedElementId(hit.elementId);
        }
        List<BimwarpUIConfig.ContextMenuItem> items = uiConfig.contextMenu.resolve();
        String[] labels = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            BimwarpUIConfig.ContextMenuItem it = items.get(i);
            labels[i] = it.label != null ? it.label : uiConfig.localization.t(it.labelKey != null ? it.labelKey : it.id);
        }
        String title = selectedPrim != null && selectedPrim.name != null ? selectedPrim.name : "Bimwarp 3D";
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(labels, (dlg, which) -> {
                    BimwarpUIConfig.ContextMenuItem chosen = items.get(which);
                    int elemId = selectedPrim != null ? selectedPrim.elementId : -1;
                    if (chosen.onClick != null) { chosen.onClick.onClick(elemId); return; }
                    if ("zoom-to".equals(chosen.id) && elemId >= 0) renderer.zoomToElement(elemId);
                    else if ("properties".equals(chosen.id)) { openPropertiesForCurrent(); updateTriadVisibility(); refreshDockIcons(); }
                    else if ("hide-object".equals(chosen.id) && elemId >= 0) {
                        renderer.hideElement(elemId);
                        selectedPrim = null;
                        if (showAllChip != null) showAllChip.setVisibility(View.VISIBLE);
                    } else if ("isolate-object".equals(chosen.id) && elemId >= 0) {
                        renderer.isolateElement(elemId);
                        if (showAllChip != null) showAllChip.setVisibility(View.VISIBLE);
                    } else if ("show-all".equals(chosen.id)) {
                        renderer.showAllElements();
                        if (showAllChip != null) showAllChip.setVisibility(View.GONE);
                    } else if ("reset-view".equals(chosen.id)) {
                        resetAllViewerState();
                    }
                })
                .show();
    }

    private void startNativeSdkLoad() {
        new Thread(() -> {
            try {
                File cache = getCacheDir();
                File ifcFile = extractAsset("Duplex_Apartment.ifc", new File(cache, "Duplex_Apartment.ifc"));
                File licFile = extractAsset("demo_mobile.bwlic", new File(cache, "demo_mobile.bwlic"));
                File stateDir = new File(cache, "bw_state");
                stateDir.mkdirs();
                File glbFile = new File(cache, "Duplex_Apartment.glb");
                File pkgDir = new File(cache, "duplex_pkg");
                pkgDir.mkdirs();

                long handle = BimwarpNative.sessionCreate(licFile.getAbsolutePath(), stateDir.getAbsolutePath(), true);
                if (handle == 0L) throw new IllegalStateException("License verification failed");
                nativeSessionHandle = handle;

                int rcGlb = BimwarpNative.convertFile(handle, ifcFile.getAbsolutePath(), glbFile.getAbsolutePath(), 1);
                if (rcGlb != 0) throw new IllegalStateException("GLB export failed rc=" + rcGlb);
                BimwarpNative.convertFile(handle, ifcFile.getAbsolutePath(), pkgDir.getAbsolutePath(), 0);

                GlbMeshLoader.LoadedScene scene = GlbMeshLoader.load(glbFile);
                currentScene = scene;
                pkgDirRef = pkgDir;
                renderer.setScene(scene);

                runOnUiThread(() -> {
                    if (inspectorPanel != null) inspectorPanel.setScene(scene);
                    if (modelCountBadge != null) modelCountBadge.setText(String.valueOf(scene.primitives.size()));
                });
            } catch (Throwable t) {
                runOnUiThread(() -> {
                    if (modelCountBadge != null) modelCountBadge.setText("ERR");
                });
            }
        }).start();
    }

    private File extractAsset(String assetName, File dest) throws Exception {
        try (InputStream is = getAssets().open(assetName); FileOutputStream fos = new FileOutputStream(dest)) {
            byte[] buf = new byte[16384];
            int n;
            while ((n = is.read(buf)) > 0) fos.write(buf, 0, n);
        }
        return dest;
    }

    /** Strictly flat Antigravity hairline surface: pure `#FFFFFF`, `1dp #E2E6ED`, ZERO drop shadow. */
    private LinearLayout makeFlatPill(int radiusDp) {
        LinearLayout ll = new LinearLayout(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(dp(radiusDp));
        bg.setStroke(Math.max(1, dp(1)), BORDER_HAIRLINE);
        ll.setBackground(bg);
        return ll;
    }

    private ImageView addDockButton(LinearLayout dock, View.OnClickListener cb) {
        ImageView iv = new ImageView(this);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int pad = dp(8);
        iv.setPadding(pad, pad, pad, pad);
        iv.setOnClickListener(cb);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(36), dp(36));
        lp.setMargins(dp(1), 0, dp(1), 0);
        dock.addView(iv, lp);
        return iv;
    }

    private void addDockDivider(LinearLayout dock) {
        View div = new View(this);
        div.setBackgroundColor(DIVIDER_HAIRLINE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Math.max(1, dp(1)), dp(18));
        lp.setMargins(dp(3), 0, dp(3), 0);
        dock.addView(div, lp);
    }

    private LinearLayout addMoreTile(LinearLayout row, BimwarpVectorIcons.Glyph glyph, String label, View.OnClickListener cb) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(6), dp(8), dp(6), dp(8));
        tile.setTag(glyph);
        tile.setOnClickListener(cb);

        ImageView iv = new ImageView(this);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        tile.addView(iv, new LinearLayout.LayoutParams(dp(18), dp(18)));

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(10.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tlp.setMargins(0, dp(4), 0, 0);
        tile.addView(tv, tlp);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(3), 0, dp(3), 0);
        row.addView(tile, lp);
        return tile;
    }

    private void styleMoreTile(LinearLayout tile, boolean active) {
        if (tile == null) return;
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(9));
        bg.setColor(active ? BimwarpVectorIcons.COLOR_BRAND_BLUE : SUBTLE_BG);
        if (!active) bg.setStroke(Math.max(1, dp(1)), DIVIDER_HAIRLINE);
        tile.setBackground(bg);
        int fg = active ? Color.WHITE : BimwarpVectorIcons.COLOR_INK_PRIMARY;
        ((ImageView) tile.getChildAt(0)).setImageDrawable(
                BimwarpVectorIcons.createGlyph(this, (BimwarpVectorIcons.Glyph) tile.getTag(), 18, fg));
        ((TextView) tile.getChildAt(1)).setTextColor(fg);
    }

    private void styleDockButton(ImageView iv, BimwarpVectorIcons.Glyph glyph, boolean active) {
        if (iv == null) return;
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(active ? BimwarpVectorIcons.COLOR_BRAND_BLUE : Color.TRANSPARENT);
        iv.setBackground(bg);
        iv.setImageDrawable(BimwarpVectorIcons.createGlyph(
                this, glyph, 20, active ? Color.WHITE : BimwarpVectorIcons.COLOR_INK_PRIMARY));
    }

    private void refreshDockIcons() {
        String mode = inspectorPanel != null ? inspectorPanel.getActiveMode() : "none";
        styleDockButton(btnTree, BimwarpVectorIcons.Glyph.MODEL_TREE, "tree".equals(mode));
        styleDockButton(btnProps, BimwarpVectorIcons.Glyph.PROPERTIES, "params".equals(mode));
        styleDockButton(btnFit, BimwarpVectorIcons.Glyph.FIT_VIEW, false);
        styleDockButton(btnMeasure, BimwarpVectorIcons.Glyph.MEASURE, measureMode);
        styleDockButton(btnSection, BimwarpVectorIcons.Glyph.SECTION_CUT, sectionVisible);
        styleDockButton(btnSettings, BimwarpVectorIcons.Glyph.SETTINGS, settingsPanel != null && settingsPanel.isVisible());
        styleDockButton(btnMore, BimwarpVectorIcons.Glyph.MORE_DOTS,
                moreMenuVisible || walkMode || levelsVisible || ghostEnabled || colorizeEnabled);

        styleMoreTile(tileWalk, walkMode);
        styleMoreTile(tileLevels, levelsVisible);
        styleMoreTile(tileGhost, ghostEnabled);
        styleMoreTile(tileColorize, colorizeEnabled);
        styleMoreTile(tileReset, false);
    }

    private int dp(int v) { return Math.round(v * density); }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mainHandler.removeCallbacks(longPressRunnable);
        if (nativeSessionHandle != 0L) {
            BimwarpNative.sessionDestroy(nativeSessionHandle);
            nativeSessionHandle = 0L;
        }
    }
}

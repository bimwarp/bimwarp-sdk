/**
 * Bimwarp Official React Web Component (`@bimwarp/react`).
 *
 * Mounts an authenticated, origin-locked Bimwarp 2D/3D Viewer iframe with:
 * - Toggleable responsive Studio UI (`uiMode: "studio"`) or zero-chrome Headless mode (`"headless"`)
 * - Granular `uiVisibility` flags so teams can keep or replace any panel/toolbar/HUD component
 * - Thorough custom localization (`locale` + `customStrings`)
 * - Declarative Custom Context Menu CRUD + exact insertion position (`before`, `after`, `index`, `start`, `end`)
 * - Complete typed events (`onReady`, `onModelLoaded`, `onSelectionChange`, `onCameraChange`,
 *   `onContextMenuAction`, `onLicenseStatusChange`, `onProgress`, `onError`)
 */

import React, { useEffect, useImperativeHandle, useRef } from "react";

const BIMWARP_SDK_CHANNEL = "bimwarp-sdk";

/** iOS Safari gesture events blocked on the viewer iframe so 2-finger pinch never zooms the host page. */
const IOS_GESTURE_EVENTS = ["gesturestart", "gesturechange", "gestureend"] as const;

/** Default touch-locked iframe styling guaranteeing responsive mobile pinch-zoom & pan forwarding. */
const DEFAULT_IFRAME_STYLE: React.CSSProperties = {
  border: 0,
  display: "block",
  width: "100%",
  height: "100%",
  touchAction: "none",
  overscrollBehavior: "none",
  userSelect: "none",
  WebkitUserSelect: "none",
  WebkitTouchCallout: "none",
};

export type BimwarpContextMenuPosition =
  | { at: "start" }
  | { at: "end" }
  | { at: "index"; index: number }
  | { at: "before"; targetId: string }
  | { at: "after"; targetId: string };

export interface BimwarpCustomMenuItem {
  id: string;
  kind?: "action" | "separator";
  label?: string;
  labelKey?: string;
  shortcut?: string;
  danger?: boolean;
}

export interface BimwarpUIVisibilityConfig {
  topBar?: boolean;
  leftRail?: boolean;
  bottomDock?: boolean;
  modelTree?: boolean;
  properties?: boolean;
  levels?: boolean;
  section?: boolean;
  viewCube?: boolean;
  axisTriad?: boolean;
  contextMenu?: boolean;
  feedbackButton?: boolean;
  updateBanner?: boolean;
}

export interface BimwarpLicenseNoticeEvent {
  status: "active" | "suspended" | "revoked" | "expired" | "invalid";
  permitted: boolean;
  title: string;
  message: string;
  supportUrl: string;
  supportEmail: string;
  licenseId?: string;
}

/** Camera-frustum-scoped streaming progress emitted as the user orbits or zooms into regions. */
export interface BimwarpViewStreamProgress {
  /** True while the current camera view still has geometry, close-up details, or edges loading. */
  active: boolean;
  /** True during initial boot/manifest discovery before concrete view units are known. */
  indeterminate: boolean;
  /** Completion fraction `[0, 1]` scoped strictly to the currently visible camera region. */
  progress: number;
  /** Remaining pending streaming waves and close-up detail cells intersecting the current view. */
  pendingInView: number;
  /** True once all geometry needed by the current camera view has landed on the GPU. */
  viewGeometryComplete: boolean;
}

export interface BimwarpViewerHandle {
  sendCommand(command: string, params?: Record<string, unknown>): void;
  setUIMode(mode: "studio" | "headless"): void;
  setUIVisibility(visibility: BimwarpUIVisibilityConfig): void;
  setLocale(locale: string): void;
  mergeStrings(locale: string, strings: Record<string, string>): void;
  addContextMenuItem(item: BimwarpCustomMenuItem, position?: BimwarpContextMenuPosition): void;
  updateContextMenuItem(id: string, patch: Partial<BimwarpCustomMenuItem>): void;
  removeContextMenuItem(id: string): void;
  replaceContextMenu(items: BimwarpCustomMenuItem[] | null): void;
  flyToPreset(preset: "iso" | "top" | "front" | "back" | "left" | "right"): void;
  fitAll(): void;
  setConstrainedOrbit(enabled: boolean): void;
}

export interface BimwarpViewerProps {
  /** Base URL of your Bimwarp CDE / Cloud server (e.g. "https://bimwarp.com" or self-hosted). */
  serverUrl?: string;
  /** Short-lived, origin-locked Embed Token issued by `POST /api/v1/embed/token`. */
  embedToken: string;
  /** Model ID to open immediately. */
  modelId?: string;
  /** `"studio"` (responsive full UI) or `"headless"` (zero-chrome canvas for 100% custom host UI). */
  uiMode?: "studio" | "headless";
  /** Granular toggles for individual built-in components. */
  uiVisibility?: BimwarpUIVisibilityConfig;
  /** Initial locale (`en`, `vi`, `ko`, `ja`, `zh`, `de`, `fr`, `es`, `pt`, `ar`, or custom). */
  locale?: string;
  /** Custom localization overrides keyed by locale code. */
  customStrings?: Record<string, Record<string, string>>;
  /** Declarative Context Menu customizations (add at position, edit, remove, or replace all). */
  contextMenu?: {
    enabled?: boolean;
    add?: Array<{ item: BimwarpCustomMenuItem; position?: BimwarpContextMenuPosition }>;
    update?: Array<{ id: string; patch: Partial<BimwarpCustomMenuItem> }>;
    remove?: string[];
    replaceAll?: BimwarpCustomMenuItem[] | null;
  };
  theme?: "daylight" | "obsidian";
  /** Keep camera world-upright (clamped at +/-88.5 deg elevation) instead of free 360-degree tumble. */
  constrainedOrbit?: boolean;
  className?: string;
  style?: React.CSSProperties;
  onReady?: () => void;
  onModelLoaded?: (ev: { modelId: string; elementCount: number; loadMs: number }) => void;
  onSelectionChange?: (element: { elementId: number; category?: string; name?: string } | null) => void;
  onCameraChange?: (camera: { eye: number[]; target: number[]; fovDeg: number }) => void;
  onContextMenuAction?: (ev: { itemId: string; elementId?: number | null }) => void;
  onLicenseStatusChange?: (notice: BimwarpLicenseNoticeEvent) => void;
  onProgress?: (ev: { progress: number; status: string }) => void;
  onViewStreamProgress?: (progress: BimwarpViewStreamProgress) => void;
  onError?: (message: string) => void;
}

export const BimwarpViewer = React.forwardRef<BimwarpViewerHandle, BimwarpViewerProps>(
  function BimwarpViewer(
    {
      serverUrl = "https://bimwarp.com",
      embedToken,
      modelId,
      uiMode = "studio",
      uiVisibility,
      locale = "en",
      customStrings,
      contextMenu,
      theme,
      constrainedOrbit,
      className,
      style,
      onReady,
      onModelLoaded,
      onSelectionChange,
      onCameraChange,
      onContextMenuAction,
      onLicenseStatusChange,
      onProgress,
      onViewStreamProgress,
      onError,
    },
    ref,
  ) {
    const iframeRef = useRef<HTMLIFrameElement | null>(null);
    const seqRef = useRef(1);
    const targetOrigin = new URL(serverUrl).origin;

    const sendCommand = (command: string, params: Record<string, unknown> = {}) => {
      iframeRef.current?.contentWindow?.postMessage(
        { channel: BIMWARP_SDK_CHANNEL, requestId: `react_${seqRef.current++}`, command, params },
        targetOrigin,
      );
    };

    useImperativeHandle(ref, () => ({
      sendCommand,
      setUIMode: (mode) => sendCommand("ui.setMode", { mode }),
      setUIVisibility: (vis) => sendCommand("ui.setVisibility", vis as Record<string, unknown>),
      setLocale: (loc) => sendCommand("i18n.setLocale", { locale: loc }),
      mergeStrings: (loc, strings) => sendCommand("i18n.mergeStrings", { [loc]: strings }),
      addContextMenuItem: (item, position) =>
        sendCommand("contextMenu.add", { item, position: position ?? { at: "end" } }),
      updateContextMenuItem: (id, patch) => sendCommand("contextMenu.update", { id, patch }),
      removeContextMenuItem: (id) => sendCommand("contextMenu.remove", { id }),
      replaceContextMenu: (items) => sendCommand("contextMenu.replaceAll", { items }),
      flyToPreset: (preset) => sendCommand("camera.flyToPreset", { preset }),
      fitAll: () => sendCommand("camera.fitAll", {}),
      setConstrainedOrbit: (enabled) =>
        sendCommand("camera.setConstrainedOrbit", { enabled: Boolean(enabled) }),
    }));

    const qs = new URLSearchParams({
      embed_token: embedToken,
      ui: uiMode,
      lang: locale,
    });
    if (modelId) qs.set("model", modelId);
    if (theme) qs.set("theme", theme);
    if (typeof constrainedOrbit === "boolean") {
      qs.set("constrained_orbit", constrainedOrbit ? "1" : "0");
    }
    const src = `${targetOrigin}/viewer?${qs.toString()}`;

    useEffect(() => {
      const iframeEl = iframeRef.current;
      if (!iframeEl) return;
      const preventHostPinchZoom = (event: Event) => {
        event.preventDefault();
      };
      for (const evName of IOS_GESTURE_EVENTS) {
        iframeEl.addEventListener(evName, preventHostPinchZoom, { passive: false });
      }
      return () => {
        for (const evName of IOS_GESTURE_EVENTS) {
          iframeEl.removeEventListener(evName, preventHostPinchZoom);
        }
      };
    }, []);

    useEffect(() => {
      const onMessage = (event: MessageEvent) => {
        if (event.origin !== targetOrigin) return;
        const msg = event.data;
        if (!msg || msg.channel !== BIMWARP_SDK_CHANNEL) return;
        if (msg.event === "viewer:ready") {
          if (uiVisibility) sendCommand("ui.setVisibility", uiVisibility as Record<string, unknown>);
          if (customStrings) sendCommand("i18n.mergeStrings", customStrings);
          if (contextMenu) sendCommand("contextMenu.configure", contextMenu as Record<string, unknown>);
          if (typeof constrainedOrbit === "boolean") {
            sendCommand("camera.setConstrainedOrbit", { enabled: constrainedOrbit });
          }
          onReady?.();
        }
        if (msg.event === "model:loaded") onModelLoaded?.(msg.payload);
        if (msg.event === "selection:change") onSelectionChange?.(msg.payload?.selection ?? null);
        if (msg.event === "camera:change") onCameraChange?.(msg.payload);
        if (msg.event === "contextMenu:action") onContextMenuAction?.(msg.payload);
        if (msg.event === "license:statusChange") onLicenseStatusChange?.(msg.payload);
        if (msg.event === "conversion:progress") onProgress?.(msg.payload);
        if (msg.event === "stream:viewProgress") onViewStreamProgress?.(msg.payload);
        if (msg.event === "viewer:error") onError?.(String(msg.payload?.message ?? "Embed error"));
      };
      window.addEventListener("message", onMessage);
      return () => window.removeEventListener("message", onMessage);
    }, [
      targetOrigin,
      uiVisibility,
      customStrings,
      contextMenu,
      constrainedOrbit,
      onReady,
      onModelLoaded,
      onSelectionChange,
      onCameraChange,
      onContextMenuAction,
      onLicenseStatusChange,
      onProgress,
      onViewStreamProgress,
      onError,
    ]);

    return (
      <iframe
        ref={iframeRef}
        src={src}
        title="Bimwarp Authenticated 3D/2D Viewer"
        allow="fullscreen; clipboard-write"
        className={className}
        style={{ ...DEFAULT_IFRAME_STYLE, ...style }}
      />
    );
  },
);

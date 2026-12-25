/**
 * Bimwarp Official React Web Component (`@bimwarp/react`).
 *
 * Mounts an authenticated, origin-locked Bimwarp 2D/3D Viewer iframe (Studio or Headless mode)
 * with typed `postMessage` RPC events (`selection`, `progress`, `ready`, `error`).
 */

import React, { useEffect, useRef } from "react";

export interface BimwarpViewerProps {
  /** Base URL of your Bimwarp CDE / Cloud server (e.g. "https://bimwarp.com" or self-hosted). */
  serverUrl?: string;
  /** Short-lived, origin-locked Embed Token issued by `POST /api/v1/embed/token`. */
  embedToken: string;
  /** Model ID to open immediately. */
  modelId?: string;
  /** `"studio"` (full UI) or `"headless"` (zero-chrome canvas for custom host UI). */
  uiMode?: "studio" | "headless";
  /** Initial locale (`en`, `vi`, `ko`, `ja`, `zh`, `de`, `fr`, `es`, `pt`, `ar`). */
  locale?: string;
  className?: string;
  style?: React.CSSProperties;
  onReady?: () => void;
  onSelectionChange?: (element: { elementId: number; category?: string; name?: string } | null) => void;
  onProgress?: (ev: { progress: number; status: string }) => void;
  onError?: (message: string) => void;
}

export const BimwarpViewer: React.FC<BimwarpViewerProps> = ({
  serverUrl = "https://bimwarp.com",
  embedToken,
  modelId,
  uiMode = "studio",
  locale = "en",
  className,
  style,
  onReady,
  onSelectionChange,
  onProgress,
  onError,
}) => {
  const iframeRef = useRef<HTMLIFrameElement | null>(null);
  const targetOrigin = new URL(serverUrl).origin;

  const qs = new URLSearchParams({
    embed_token: embedToken,
    ui: uiMode,
    lang: locale,
  });
  if (modelId) qs.set("model", modelId);
  const src = `${targetOrigin}/demo?${qs.toString()}`;

  useEffect(() => {
    const onMessage = (event: MessageEvent) => {
      if (event.origin !== targetOrigin) return;
      const msg = event.data;
      if (!msg || msg.channel !== "bimwarp-sdk") return;
      if (msg.event === "viewer:ready") onReady?.();
      if (msg.event === "selection:change") onSelectionChange?.(msg.payload?.selection ?? null);
      if (msg.event === "conversion:progress") onProgress?.(msg.payload);
      if (msg.event === "viewer:error") onError?.(String(msg.payload?.message ?? "Embed error"));
    };
    window.addEventListener("message", onMessage);
    return () => window.removeEventListener("message", onMessage);
  }, [targetOrigin, onReady, onSelectionChange, onProgress, onError]);

  return (
    <iframe
      ref={iframeRef}
      src={src}
      title="Bimwarp Authenticated 3D/2D Viewer"
      allow="fullscreen; clipboard-write"
      className={className}
      style={{ border: 0, width: "100%", height: "100%", ...style }}
    />
  );
};

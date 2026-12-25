/**
 * Bimwarp Vanilla JS / Direct CDN Embed SDK (`v1.0.0`).
 *
 * Load directly without any bundler from GitHub Pages or GitHub Releases:
 *   <script src="https://bimwarp.github.io/bimwarp-sdk/v1.0.0/web-cdn/bimwarp-cdn.js"></script>
 *   <script>
 *     const viewer = Bimwarp.mount("#viewer", {
 *       serverUrl: "https://your-bimwarp-server.com",
 *       embedToken: "<signed_token_from_POST_/api/v1/embed/token>",
 *       modelId: "STEP-DEMO-CAXIF-AS1",
 *       uiMode: "headless",
 *       onSelection: (sel) => console.log("Selected:", sel),
 *     });
 *   </script>
 */
(function (globalScope) {
  "use strict";

  const CHANNEL = "bimwarp-sdk";

  function mount(target, options) {
    const el = typeof target === "string" ? document.querySelector(target) : target;
    if (!el) throw new Error("Bimwarp.mount: target container not found");
    if (!options || !options.embedToken) {
      throw new Error("Bimwarp.mount: authenticated embedToken is required");
    }

    const base = (options.serverUrl || "https://bimwarp.com").replace(/\/+$/, "");
    const origin = new URL(base).origin;
    const qs = new URLSearchParams({
      embed_token: options.embedToken,
      ui: options.uiMode || "studio",
      lang: options.locale || "en",
    });
    if (options.modelId) qs.set("model", options.modelId);

    const iframe = document.createElement("iframe");
    iframe.src = `${origin}/demo?${qs.toString()}`;
    iframe.style.width = "100%";
    iframe.style.height = "100%";
    iframe.style.border = "0";
    iframe.allow = "fullscreen; clipboard-write";
    el.innerHTML = "";
    el.appendChild(iframe);

    let reqSeq = 1;
    const onMessage = function (event) {
      if (event.origin !== origin) return;
      const data = event.data;
      if (!data || data.channel !== CHANNEL) return;
      if (data.event === "viewer:ready" && options.onReady) options.onReady(data.payload);
      if (data.event === "selection:change" && options.onSelection) {
        options.onSelection(data.payload ? data.payload.selection : null);
      }
      if (data.event === "conversion:progress" && options.onProgress) {
        options.onProgress(data.payload);
      }
      if (data.event === "viewer:error" && options.onError) {
        options.onError(data.payload);
      }
    };
    window.addEventListener("message", onMessage);

    return {
      iframe,
      sendCommand: function (command, params) {
        if (!iframe.contentWindow) return;
        iframe.contentWindow.postMessage(
          { channel: CHANNEL, requestId: "cdn_" + reqSeq++, command: command, params: params || {} },
          origin,
        );
      },
      setUIMode: function (mode) {
        this.sendCommand("ui.setMode", { mode: mode });
      },
      flyToPreset: function (preset) {
        this.sendCommand("camera.flyToPreset", { preset: preset });
      },
      destroy: function () {
        window.removeEventListener("message", onMessage);
        if (iframe.parentNode) iframe.parentNode.removeChild(iframe);
      },
    };
  }

  const BimwarpExport = { version: "1.0.0", abiVersion: 1, mount: mount };
  if (typeof module !== "undefined" && module.exports) {
    module.exports = BimwarpExport;
  } else {
    globalScope.Bimwarp = BimwarpExport;
  }
})(typeof window !== "undefined" ? window : globalThis);

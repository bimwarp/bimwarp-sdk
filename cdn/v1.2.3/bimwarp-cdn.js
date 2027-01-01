/**
 * Bimwarp Vanilla JS / Direct CDN Embed SDK (`v1.2.3`).
 *
 * Zero-bundler Web SDK supporting:
 * - Toggleable responsive Studio UI (`uiMode: "studio"`) OR 100% Headless canvas (`uiMode: "headless"`)
 * - Granular component visibility (`uiVisibility`) so integrators can keep or replace any UI part
 * - Thorough custom localization (`locale` + `customStrings` dictionary overrides)
 * - Full Custom Context Menu CRUD + exact insertion position (`before`, `after`, `index`, `start`, `end`)
 * - Complete typed events (`ready`, `model:loaded`, `selection:change`, `camera:change`,
 *   `stream:viewProgress`, `license:statusChange`, etc.)
 * - Graceful branded License Suspension notice when an account/license is paused by admin
 *
 * Usage:
 *   <script src="https://dl.bimwarp.com/latest/bimwarp-cdn.js"></script>
 *   <!-- Or pinned release: https://dl.bimwarp.com/v1.2.3/bimwarp-cdn.js -->
 *   <script>
 *     const viewer = Bimwarp.mount("#viewer", {
 *       serverUrl: "https://bimwarp.com",
 *       embedToken: "<signed_token_from_POST_/api/v1/embed/token>",
 *       uiMode: "studio",
 *       locale: "en",
 *       customStrings: { en: { "ctx.zoomTo": "Focus Element" } },
 *       contextMenu: {
 *         add: [{ item: { id: "create-rfi", label: "Create RFI" }, position: { at: "before", targetId: "hide-object" } }],
 *         remove: ["toggle-ghost"],
 *       },
 *       onSelection: (sel) => console.log("Selected:", sel),
 *       onContextMenuAction: (ev) => console.log("Custom menu:", ev),
 *       onLicenseStatusChange: (notice) => console.log("License:", notice),
 *     });
 *   </script>
 */
(function (globalScope) {
  "use strict";

  const CHANNEL = "bimwarp-sdk";

  /** iOS Safari non-standard pinch gesture events that hijack 2-finger zoom on embedded iframes. */
  const IOS_GESTURE_EVENTS = ["gesturestart", "gesturechange", "gestureend"];

  /**
   * Touch & overscroll lock styles applied to both host container and embedded viewer iframe so
   * iPhone / iPad Safari forwards 2-finger pinch-zoom & pan into the 3D canvas instead of zooming
   * the outer host document.
   */
  const TOUCH_LOCK_STYLE_ENTRIES = [
    ["touchAction", "none"],
    ["overscrollBehavior", "none"],
    ["userSelect", "none"],
    ["webkitUserSelect", "none"],
    ["webkitTouchCallout", "none"],
  ];

  function applyTouchLockStyles(node) {
    const previous = [];
    for (let i = 0; i < TOUCH_LOCK_STYLE_ENTRIES.length; i++) {
      const prop = TOUCH_LOCK_STYLE_ENTRIES[i][0];
      const value = TOUCH_LOCK_STYLE_ENTRIES[i][1];
      previous.push([prop, node.style[prop]]);
      node.style[prop] = value;
    }
    return function restoreTouchLockStyles() {
      for (let i = 0; i < previous.length; i++) {
        node.style[previous[i][0]] = previous[i][1];
      }
    };
  }

  function preventHostPinchZoom(event) {
    event.preventDefault();
  }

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
    if (options.theme) qs.set("theme", options.theme);
    if (typeof options.constrainedOrbit === "boolean") {
      qs.set("constrained_orbit", options.constrainedOrbit ? "1" : "0");
    }

    const restoreContainerStyles = applyTouchLockStyles(el);
    for (let i = 0; i < IOS_GESTURE_EVENTS.length; i++) {
      el.addEventListener(IOS_GESTURE_EVENTS[i], preventHostPinchZoom, { passive: false });
    }

    const iframe = document.createElement("iframe");
    iframe.src = `${origin}/viewer?${qs.toString()}`;
    iframe.style.display = "block";
    iframe.style.width = "100%";
    iframe.style.height = "100%";
    iframe.style.border = "0";
    applyTouchLockStyles(iframe);
    iframe.allow = "fullscreen; clipboard-write";
    el.innerHTML = "";
    el.appendChild(iframe);

    let reqSeq = 1;
    const listeners = new Map();

    function sendCommand(command, params) {
      if (!iframe.contentWindow) return;
      iframe.contentWindow.postMessage(
        { channel: CHANNEL, requestId: "cdn_" + reqSeq++, command: command, params: params || {} },
        origin,
      );
    }

    function dispatchCustom(eventName, payload) {
      const set = listeners.get(eventName);
      if (set) {
        set.forEach(function (fn) {
          try { fn(payload); } catch (_err) {}
        });
      }
    }

    const onMessage = function (event) {
      if (event.origin !== origin) return;
      const data = event.data;
      if (!data || data.channel !== CHANNEL) return;
      dispatchCustom(data.event, data.payload);

      if (data.event === "viewer:ready") {
        // Push initial custom UI visibility, localization overrides, camera constraints, and context menu rules
        if (options.uiVisibility) sendCommand("ui.setVisibility", options.uiVisibility);
        if (options.customStrings) sendCommand("i18n.mergeStrings", options.customStrings);
        if (options.contextMenu) sendCommand("contextMenu.configure", options.contextMenu);
        if (typeof options.constrainedOrbit === "boolean") {
          sendCommand("camera.setConstrainedOrbit", { enabled: options.constrainedOrbit });
        }
        if (options.onReady) options.onReady(data.payload);
      }
      if (data.event === "model:loaded" && options.onModelLoaded) options.onModelLoaded(data.payload);
      if (data.event === "selection:change" && options.onSelection) {
        options.onSelection(data.payload ? data.payload.selection : null);
      }
      if (data.event === "hover:change" && options.onHover) options.onHover(data.payload);
      if (data.event === "camera:change" && options.onCameraChange) options.onCameraChange(data.payload);
      if (data.event === "visibility:change" && options.onVisibilityChange) options.onVisibilityChange(data.payload);
      if (data.event === "section:change" && options.onSectionChange) options.onSectionChange(data.payload);
      if (data.event === "contextMenu:action" && options.onContextMenuAction) {
        options.onContextMenuAction(data.payload);
      }
      if (data.event === "license:statusChange" && options.onLicenseStatusChange) {
        options.onLicenseStatusChange(data.payload);
      }
      if (data.event === "conversion:progress" && options.onProgress) {
        options.onProgress(data.payload);
      }
      if (data.event === "stream:viewProgress" && options.onViewStreamProgress) {
        options.onViewStreamProgress(data.payload);
      }
      if (data.event === "viewer:error" && options.onError) {
        options.onError(data.payload);
      }
    };
    window.addEventListener("message", onMessage);

    return {
      iframe,
      sendCommand,
      on: function (eventName, handler) {
        if (!listeners.has(eventName)) listeners.set(eventName, new Set());
        listeners.get(eventName).add(handler);
        return function () {
          const set = listeners.get(eventName);
          if (set) set.delete(handler);
        };
      },
      setUIMode: function (mode) {
        sendCommand("ui.setMode", { mode: mode });
      },
      setUIVisibility: function (visibility) {
        sendCommand("ui.setVisibility", visibility);
      },
      setLocale: function (locale) {
        sendCommand("i18n.setLocale", { locale: locale });
      },
      mergeStrings: function (locale, dict) {
        const map = {};
        map[locale] = dict;
        sendCommand("i18n.mergeStrings", map);
      },
      addContextMenuItem: function (item, position) {
        sendCommand("contextMenu.add", { item: item, position: position || { at: "end" } });
      },
      updateContextMenuItem: function (id, patch) {
        sendCommand("contextMenu.update", { id: id, patch: patch });
      },
      removeContextMenuItem: function (id) {
        sendCommand("contextMenu.remove", { id: id });
      },
      replaceContextMenu: function (items) {
        sendCommand("contextMenu.replaceAll", { items: items });
      },
      flyToPreset: function (preset) {
        sendCommand("camera.flyToPreset", { preset: preset });
      },
      fitAll: function () {
        sendCommand("camera.fitAll", {});
      },
      setConstrainedOrbit: function (enabled) {
        sendCommand("camera.setConstrainedOrbit", { enabled: Boolean(enabled) });
      },
      isolateElements: function (ids) {
        sendCommand("scene.isolate", { elementIds: ids });
      },
      hideElements: function (ids) {
        sendCommand("scene.hide", { elementIds: ids });
      },
      showAllElements: function () {
        sendCommand("scene.showAll", {});
      },
      destroy: function () {
        window.removeEventListener("message", onMessage);
        for (let i = 0; i < IOS_GESTURE_EVENTS.length; i++) {
          el.removeEventListener(IOS_GESTURE_EVENTS[i], preventHostPinchZoom);
        }
        restoreContainerStyles();
        listeners.clear();
        if (iframe.parentNode) iframe.parentNode.removeChild(iframe);
      },
    };
  }

  const BimwarpExport = { version: "1.2.3", abiVersion: 1, mount: mount };
  if (typeof module !== "undefined" && module.exports) {
    module.exports = BimwarpExport;
  } else {
    globalScope.Bimwarp = BimwarpExport;
  }
})(typeof window !== "undefined" ? window : globalThis);

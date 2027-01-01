/**
 * Bimwarp Smart Auto-Fallback Bootstrap Loader (`latest` -> `v1.2.3`).
 *
 * Automatically fails over across global & non-Cloudflare mirrors if a regional firewall
 * or corporate proxy blocks the primary URL:
 *   1. window.BIMWARP_SELF_HOSTED_MIRROR (optional intranet mirror)
 *   2. https://dl.bimwarp.com/latest/bimwarp-cdn.js          (Primary Edge CDN)
 *   3. https://dl-direct.bimwarp.com/latest/bimwarp-cdn.js   (Direct non-Cloudflare origin)
 *   4. https://cdn.jsdelivr.net/gh/bimwarp/bimwarp-sdk@v1.2.3/cdn/v1.2.3/bimwarp-cdn.js
 *   5. https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.3/bimwarp-cdn.js
 */
(function (w, d) {
  "use strict";
  if (w.Bimwarp && w.Bimwarp.mount) return;

  var SCRIPT_TIMEOUT_MS = 4000;
  var sources = [];
  if (w.BIMWARP_SELF_HOSTED_MIRROR) {
    sources.push(String(w.BIMWARP_SELF_HOSTED_MIRROR).replace(/\/+$/, "") + "/bimwarp-cdn.js");
  }
  sources.push(
    "https://dl.bimwarp.com/latest/bimwarp-cdn.js",
    "https://dl-direct.bimwarp.com/latest/bimwarp-cdn.js",
    "https://cdn.jsdelivr.net/gh/bimwarp/bimwarp-sdk@v1.2.3/cdn/v1.2.3/bimwarp-cdn.js",
    "https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.3/bimwarp-cdn.js",
  );

  var queue = [];
  var ready = false;
  var failedErr = null;

  w.BimwarpReady = function (cb) {
    if (ready) return cb(null, w.Bimwarp);
    if (failedErr) return cb(failedErr, null);
    queue.push(cb);
  };

  function flush(err) {
    if (err) failedErr = err;
    else ready = true;
    while (queue.length) {
      try {
        queue.shift()(err, err ? null : w.Bimwarp);
      } catch (_) {
        // Isolate user callback errors.
      }
    }
  }

  function loadIndex(i) {
    if (i >= sources.length) {
      return flush(new Error("Bimwarp loader: all CDN mirrors failed or blocked by firewall"));
    }
    var script = d.createElement("script");
    var settled = false;
    var timer = setTimeout(function () {
      if (settled) return;
      settled = true;
      script.remove();
      loadIndex(i + 1);
    }, SCRIPT_TIMEOUT_MS);

    script.async = true;
    script.crossOrigin = "anonymous";
    script.src = sources[i];
    script.onload = function () {
      if (settled) return;
      settled = true;
      clearTimeout(timer);
      if (w.Bimwarp && w.Bimwarp.mount) {
        w.Bimwarp.activeMirror = sources[i];
        flush(null);
      } else {
        loadIndex(i + 1);
      }
    };
    script.onerror = function () {
      if (settled) return;
      settled = true;
      clearTimeout(timer);
      script.remove();
      loadIndex(i + 1);
    };
    (d.head || d.documentElement).appendChild(script);
  }

  loadIndex(0);
})(window, document);

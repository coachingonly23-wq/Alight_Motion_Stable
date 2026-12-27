<p align="center">
  <img src="docs/logo.png" alt="AbsentMotion" width="128" height="128">
</p>

# AbsentMotion

<p align="center">
  <a href="https://github.com/Comett1225/AbsentMotion/releases/latest"><img alt="Latest version" src="https://img.shields.io/github/v/release/Comett1225/AbsentMotion?label=latest%20version&style=for-the-badge&color=f07850"></a>
  <a href="https://github.com/Comett1225/AbsentMotion/releases"><img alt="Downloads" src="https://img.shields.io/github/downloads/Comett1225/AbsentMotion/total?label=downloads&style=for-the-badge&color=2b2b33"></a>
  <a href="LICENSE"><img alt="Licence: Apache-2.0" src="https://img.shields.io/badge/licence-Apache--2.0-2b2b33?style=for-the-badge"></a>
  <a href="#requirements"><img alt="Android 8 and newer" src="https://img.shields.io/badge/Android-8%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white"></a>
</p>
<p align="center">
  <a href="https://absentmotion.com/"><img alt="Download for your phone" src="https://img.shields.io/badge/Download-for%20your%20phone-f07850?style=for-the-badge"></a>
  <a href="https://absentmotion.com/roadmap.html"><img alt="Roadmap" src="https://img.shields.io/badge/Roadmap-what%27s%20next-7b61ff?style=for-the-badge"></a>
  <a href="https://absentmotion.com/guide.html"><img alt="Guide and docs" src="https://img.shields.io/badge/Guide-and%20docs-2b2b33?style=for-the-badge"></a>
  <a href="https://forms.gle/6bY8KBPMKc2iUypV6"><img alt="Report a bug" src="https://img.shields.io/badge/Report-a%20bug-2b2b33?style=for-the-badge"></a>
  <a href="https://forms.gle/5ZohVpB2eBPvzhu4A"><img alt="Suggest a feature" src="https://img.shields.io/badge/Suggest-a%20feature-2b2b33?style=for-the-badge"></a>
  <a href="https://absentmotion.com/effects/index.html"><img alt="All effects" src="https://img.shields.io/badge/All-effects-2b2b33?style=for-the-badge"></a>
  <a href="https://github.com/Comett1225/AbsentMotion/releases"><img alt="All versions" src="https://img.shields.io/badge/All-versions-2b2b33?style=for-the-badge"></a>
</p>
<p align="center">
  <a href="https://discord.gg/xXEHj8Sx8X"><img alt="Join the Discord" src="https://img.shields.io/badge/Discord-Join%20the%20AbsentMotion%20community-5865F2?style=for-the-badge&logo=discord&logoColor=white"></a>
  <br>
  <sub>Found a bug or have an idea? Come tell us on Discord.</sub>
</p>

AbsentMotion is a free, open-source alternative to CapCut and Alight Motion: a motion graphics, animation and video
editor for Android phones, tablets and Chromebooks, iPhone and iPad, and Mac, Windows and Linux computers. Everything runs on your device and it works without
an internet connection. There is no subscription, no account and no advertising, and your projects never leave your device.

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" alt="The editor: a photo with a title on the timeline, keyframes shown as diamonds" width="280">
  &nbsp;&nbsp;
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" alt="Effect parameters on a layer" width="280">
</p>
<p align="center"><sub>Photo: Ruby Mountain reflected in Diablo Lake, public domain (CC0), Wikimedia Commons.</sub></p>

## `Alight_Motion_Stable` Fork Changelog & Roadmap

This fork targets **Android 8–12+ (`compat` build only)** compiled on **GitHub Actions cloud runners** (no local Android/Skia compilation required).

### Added
- **One-tap Adjustment Layer in Add → Object / Asset:**
  - Added **Adjustment** tile next to Camera, Light, and Null in `shared/kotlin/app/absentmotion/ui/editor/StructureUi.kt` (made the Object grid vertically scrollable so nothing clips on small screens).
  - Added `EditorState.addAdjustmentLayer()` in `shared/kotlin/app/absentmotion/editor/StructureActions.kt`, creating a full-canvas `.rect` layer pre-configured with `absent.backdrop` (`mix=0`, `mask=true`, `spill=false`). Any effect stacked after it applies to all layers beneath it, similar to After Effects, Premiere Pro, and DaVinci Resolve.
  - Added `structure_adjustment_layer` and `model_layer_adjustment` strings in `shared/res/values/strings.xml`.

- **Added `Clear Preview Cache` setting (64GB storage helper):**
  - Added `previewCacheBytes()` and `clearPreviewCache()` in `shared/kotlin/app/absentmotion/editor/PreviewCache.kt` (safely deletes only `preview-cache-*.bin` files in `cacheDir` without touching user projects or media).
  - Added `ClearPreviewCacheRow()` right below **Delete proxies** in `shared/kotlin/app/absentmotion/ui/home/SettingsDrawer.kt` (runs disk I/O off the main thread on `Dispatchers.IO`).
  - Added `settings_clear_preview_cache` and `settings_clear_preview_cache_title` strings in `shared/res/values/strings.xml`.
- **CI i18n check fix (`tools/i18n_source.json` + all 25 `shared/res/values-*/strings.xml`):**
  - Recorded all 4 new keys (`structure_adjustment_layer`, `model_layer_adjustment`, `settings_clear_preview_cache`, `settings_clear_preview_cache_title`) in `tools/i18n_source.json` and added English fallback entries across all 25 localized `strings.xml` files so `tools/i18n_extract.py check` and `AppLanguageTest` pass in GitHub Actions.

### Changed
- **Compat-only GitHub Actions CI + Skia cache + side-by-side package ID (`.github/workflows/build.yml`, `tools/apk_check.py`):**
  - Removed default `foss-apk` and `x86_64-apk` jobs to build **only `compat` (`arm64-v8a`, Android 8+)** by default (32-bit `compat32` is kept as an optional manual `include_compat32` checkbox input).
  - Enabled the repo's built-in `-PamTest=true` flag so the built APK uses package ID `app.absentmotion.test` (label `AbsentMotion Test`, suffix `-test`) and installs **side-by-side** with official AbsentMotion for easy comparison. Updated `tools/apk_check.py` line 146 to accept `app.absentmotion.test`.
  - Added Skia build caching using the repo's pinned `actions/cache` SHA (`windows.yml`) and removed `obj/` before saving so repeat cloud builds are much faster.
- **Disabled in-app auto-updater safely:**
  - `shared/kotlin/app/absentmotion/library/AppSettings.kt`: Forced `checkUpdates = false`, `updatesAsked = true`, and `autoUpdateCheck = false` so no background update checks, update popups, or pack update checks run (kept `Updater.online()` intact so editor checks never break).
  - `android/src/main/AndroidManifest.xml`: Removed `REQUEST_INSTALL_PACKAGES` and `UPDATE_PACKAGES_WITHOUT_USER_ACTION` permissions.

### Removed (Safe — Unused by Android Compat Build)
- Removed `ios/`, `macos/`, `linux/`, `windows/`, `.github/workflows/pages.yml`, and `.github/workflows/windows.yml` after verifying zero references from `android/`, `shared/`, Gradle, or `tools/check.sh`.
- **Kept** `site/`, `pc/`, and `fastlane/` because `tools/check.sh` explicitly checks them during CI verification.

### Verified (Not Removed — Needed by App)
- **No analytics/telemetry SDKs found:** No Firebase Analytics, Sentry, Crashlytics, Mixpanel, PostHog, Matomo, or Plausible in the codebase.
- **Video tracking kept intact:** `tracker/`, `faces/`, and motion/object tracking are editing features, not telemetry.
- **Project link import kept intact:** `firebasestorage.googleapis.com` in `ProjectLink.kt` is only for importing shared Alight Motion project links.

### Fixed (Crash, Thread-Safety & Memory Stability)
- **`shared/cpp/engine.cpp`:**
  - Added `fSemaphoreMutex` to protect `fSpareSemaphores` and `fFailedSemaphores` across render thread pop, Graphite `fFinishedProc` async callback push, and destructor cleanup.
  - Added `fDeadTextureMutex` to protect `fDeadTextures` across texture release callbacks, cache eviction, and `deleteDeadTextures()` (swapping out under lock before deleting to avoid deadlocks).
  - Added bounded eviction limits in `setVideoFrame()` (max 16 frames per video layer, evicting farthest PTS) and `flowFor()` (max 16 cached flow entries) to reduce OOM crashes on heavy video projects.
- **`shared/cpp/jni.cpp`:**
  - Added null checks for `engine`, `target`, `surface`, `xml`, `path`, `uri`, and `hardwareBuffer` across `nativeInfo`, `nativeAttach`, `nativeDetach`, `nativeTiming`, `nativeSetScene`, `nativeSetSceneFile`, `nativeLoadEffect`, `nativeForgetHeld`, `nativeMaxPictureSize`, `nativeSetPicture`, and `nativeSetVideoFrame`.

### Fixed (Null Layer & Custom Effects Support)
- **`shared/kotlin/app/absentmotion/model/Effects.kt`:**
  - Updated `Layer.addEffect()` so any visual or custom (`user.*`) effect added to a Null Layer (`nullobj`, except `absent.backdrop`) automatically enables `applyToChildren="true"`.
- **`shared/kotlin/app/absentmotion/ui/editor/panels/EffectSettings.kt`:**
  - Always show the **Apply to Children** switch on Null Layers even before child layers are attached.
  - Allowed custom (`user.*`) effects with `addedMoves` (e.g. custom dissolve/shader packs tagged under `move`) to display and toggle **Apply to Children** since the C++ engine already applies non-native shader effects via `InheritEffects`.
- **Verified (`shared/cpp/styles.cpp`):** Native `MotionEffect` (Auto-Shake, Oscillate, Swing, Spin, Pulse, etc.) already transforms the Null Layer's own `Placement` (`OwnAt`), which moves all attached children automatically — so keeping `!MotionEffect(e.id)` in `Shared()` prevents 2x double-transform bugs.

### Optimized (4GB RAM / Adreno 610 & 612 Tuning)
- **`android/src/main/kotlin/app/absentmotion/engine/GpuCheck.kt`:** Added `Adreno 610` (Snapdragon 680 / Realme 9i 4G) and `Adreno 612` (Snapdragon 675 / Redmi Note 7 Pro) to `GlitchyAdreno` so both devices default to stable, mature OpenGL ES instead of Vulkan/Graphite (no extra feature loss in `compat`, since `Tier.has()` already gates those features in `compat` builds).
- **`shared/cpp/engine.cpp`:**
  - Reverted single-target `offscreen` surface reuse in Graphite (`SkSurfaces::AsImage` does not copy-on-write in Graphite, so clearing on the next frame could race with async GPU submissions; Graphite's `ResourceProvider` already pools textures internally).
  - Added `LowMemoryDevice()` using existing `kSmallMemoryBytes` (`5 GB`) and `MemoryTight()`: caps video frames at `8` (and optical flows at `6`, evicting only the single farthest entry instead of clearing the whole map) on 4GB phones, keeping `16` / `16` on 6GB+ phones.
- **`shared/cpp/styles.cpp`:** Added a zero-allocation read-only pre-check in `InheritEffects()` so it skips deep-copying `std::vector<Layer>` when no child layer actually inherits a shared parent effect.

### Build v2 Updates (Real-Device Feedback — Realme 9i 4G & Redmi Note 7 Pro)
- **Auto-proxy for 720p & 1080p + Lighter Preview default (`AppSettings.kt`, `VideoProxies.kt`):**
  - Defaulted `lighterPreview` to `true` on Android (switches audio resampling to `LOW` and enables automatic video proxies).
  - Lowered `VideoProxies.kt` `lighter` auto-proxy threshold from `1080` to `720` (without changing `ProxyRules.needed()`, keeping `ProxyRulesTest` passing). Kept `FFamp` as default (`true`) after real-device testing showed `FFamp` 1–3% smoother than `Standard`.
- **OpenGL ES default + cleaner Graphics setting (`AppSettings.kt`, `SettingsDrawer.kt`):**
  - Defaulted `graphicsOpenGl` to `true` and removed the `Automatic / OpenGL` choice UI (shows active backend cleanly while keeping internal fallback logic safe).
- **Adjustment Layer v2 (`StructureUi.kt`, `StructureActions.kt`, `EffectsPanel.kt`):**
  - Moved **Adjustment** tile to **1st place** in **Add → Object / Asset**.
  - Added `adjustment="true"` flag and kept `Copy Background` visible (so users can still toggle `Effects Reach Outside` / `spill`, `Mask To Layer`, and `Fill`), **locked at index 0** (disabled delete, swipe-delete, hover-delete, duplicate, and reorder above index 0).
- **Cleaner Settings UI (`SettingsPage.kt`, `SettingsDrawer.kt`):**
  - Removed visible `Check for updates`, `Check on open`, `What's New`, `Report issue`, `Suggest a feature`, and `Join Discord` buttons from `SettingsPage.kt`, and removed `"report"` / `"discord"` from `QuickDefault` (kept in `QuickAll` / `QuickItem` in `SettingsDrawer.kt`). Kept `Crash logs`, `About`, `Delete proxies`, and `Clear preview cache`.
- **Automatic V2+V3 APK Signing (`.github/workflows/build.yml`):**
  - Uses GitHub Secrets (`SIGNING_KEY_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`) when configured. If secrets are not set, automatically generates a standard throwaway Android debug keystore (`androiddebugkey`) so the built APK installs directly with zero password setup (note: uninstall older test build first when the key changes). Verifies signature with `tools/apk_check.py --any-signer` and deletes temp signing files with `if: always()`.

### Build v3 Updates (Clean About Screen & No What's New Popup)
- **`shared/kotlin/app/absentmotion/ui/home/AboutScreen.kt`:** Removed **What's New** button, **Discord** button, **Project Home Page** (GitHub), and **Website** links from About. Kept **Open-source licences** and Apache-2.0 legal notices intact.
- **`android/src/main/kotlin/app/absentmotion/MainActivity.kt`:** Disabled the startup **What's New / Improvements** popup (`whatsNew = null`).

### Build v4 Updates (Small-Clip Lag, Thermal & Proxy Fixes)
- **`android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt`:**
  - Stopped adding `leadMs` to warmed future clips (changed fallback rate `1.0 → 0.0` in `show()` and `trail()`) to eliminate unnecessary backward `flush()` + `seekTo()` right at cut boundaries.
  - Skipped redundant `engine.videoFrameReady()` calls when `publishedPts == pts` and `installed[id]` already matches the current clip/state (cuts duplicate CPU/GPU renders and heat).
  - Enabled decoder pooling during scrubbing (`reconcile(request, pool = true)`) while keeping `pool = false` on `trim()` / `suspendPreview()` / `close()`.
  - Raised `SHARP_AFTER_MS` from `200L` to `700L` so short pauses on proxy clips stop spawning unpooled full-resolution decoders.
  - Guarded automatic proxy queueing with `VideoProxies.used(context)`.
- **`shared/kotlin/app/absentmotion/media/VideoDecoder.kt`:**
  - Added real-time preview hints (`KEY_PRIORITY = 0` and safe `KEY_OPERATING_RATE` capped to clip FPS `30..60`, never `Short.MAX_VALUE`) on a separate `previewFormat` copy, using `numberOf()` for safe `Float`/`Int` parsing (Android 8+ compatible). Keeps clean `format` as fallback on `CodecException` (`KEY_PRIORITY = 1`, no `removeKey` API 29 requirement). Export and proxy decoders remain untouched.
- **`shared/kotlin/app/absentmotion/media/VideoProxies.kt` & `shared/kotlin/app/absentmotion/library/AppSettings.kt`:**
  - Checked `VideoProxies.used(context)` inside `VideoProxies.request()` so turning **Use Proxies** OFF stops background proxy encoding (manual **Create Proxy** still works).
  - Changed Android default **Proxy Size** from `540p` to **`360p`** (kept `ProxyRules.SHORT_SIDE = 540` untouched for `ProxyRulesTest`, and kept Desktop default at `540p`). `AppSettings.proxySizeState` now reads `VideoProxies.shortSide(context)`.
- **Includes Build v3 cleanups** (`AboutScreen.kt` & `MainActivity.kt`).

### Build v4 Deep Audit Fixes (3-Agent Loop)
- **`shared/kotlin/app/absentmotion/media/VideoDecoder.kt`:** Passed unmodified `baseFormat` to `decoderNames()` (prevents `findDecoderForFormat()` returning `null` due to `KEY_OPERATING_RATE`/`KEY_PRIORITY`); switched `fallback` to a fresh factory so `this.format` is never mutated; added `IllegalArgumentException` and `IllegalStateException` fallback retries for Android 8–12 codecs that reject preview hints.
- **`android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt`:** Extracted `openDecoderReclaimingSpares()` to clear spare decoders and retry once on `codecBusy` (`ERROR_INSUFFICIENT_RESOURCE`) for both normal clips and `sharp` decoders; cancelled `sharpRest` in `Session.close()`.
- **`shared/kotlin/app/absentmotion/media/VideoProxies.kt`:** Guarded `enqueueLocked()`'s `cancelled` lambda and `resume()` with `used(app)` so turning **Use Proxies** OFF stops in-flight and paused auto-proxy jobs too.
- **`shared/kotlin/app/absentmotion/ui/home/SettingsDrawer.kt`:** `ClearPreviewCacheRow` now calls `PreviewCache.remove()` on the main thread before deleting files on `Dispatchers.IO` (frees active open file handles + in-memory frames) and eliminates the double `LaunchedEffect(clearing)` scan.
- **`shared/kotlin/app/absentmotion/ui/home/SettingsPage.kt`:** Replaced hardcoded `"AbsentMotion Test"` with `packageName.endsWith(".test")` check (Desktop standin safe).
- **`shared/kotlin/app/absentmotion/ui/editor/panels/EffectsPanel.kt`:** Hid the visibility eye toggle on locked index 0 (`Copy Background`) on Adjustment Layers so users don't accidentally turn the layer into an opaque white rectangle.
- **`shared/cpp/engine.cpp`:** Guarded `else if (fGraphite)` in `deleteDeadTextures()` to prevent a null deref if `makeRecorder()` fails during shutdown; removed duplicate `#include "include/core/SkString.h"`.
- **`.github/workflows/build.yml`:** Escaped Java `.properties` special characters (`\`, `=`, `:`, `#`, `!`, `\r`, `\n`, leading space/tab) when writing `signing.properties` from GitHub Secrets.

### Build v5 Updates (Remove Improvements/Changelog Button & Revert v4 Regressions)
- **`shared/kotlin/app/absentmotion/ui/home/HomeScreen.kt`, `DeskHome.kt`, `WhatsNew.kt`:** Removed the top-bar document/changelog icon call sites, stubbed `ChangelogButton` to return early (removed in Build v7), and disabled `CurrentWhatsNew` (immediately calls `onClose()`). Kept `WhatsNew.parse` / `WhatsNewNotes` intact for `WhatsNewTest.kt`.
- **`shared/kotlin/app/absentmotion/media/VideoDecoder.kt`:** Reverted Build v4's unmeasured `KEY_PRIORITY = 0` + `KEY_OPERATING_RATE` preview format overrides back to upstream `configureFitting(format, surface)` / `openDecoder(format, surface)` after user reported v4 lagged worse than original.
- **`android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt`:** Reverted `reconcile()` back to `pool = request.playing` (reduces live graphic-buffer pressure on 4 GB RAM while scrubbing); switched `timeAt(request.timeMs.toDouble(), false)` to `activeOnly = true` in `trail()`, `futureWarm`, and `show()` so future warmed clips neither add `leadMs` overshoot nor fire `engine.videoFrameReady()` before becoming active (matches `videoSamples(warm = false)` exactly).
- **`shared/kotlin/app/absentmotion/library/AppSettings.kt`:** Kept `useProxiesState` in sync when `previewCopies` changes and `VideoProxies.USE` has not been explicitly stored.
- **`shared/cpp/gl_yuv.h` & `shared/cpp/gl_yuv.cpp`:** Cached `fFrame = glGetUniformLocation(fProgram, "frame")` once in `setUp()` instead of querying per video frame.

### Build v6 Updates (OpenGL, Effect Cache & Cut-Latency Fixes)
- **`shared/cpp/gl_yuv.cpp`:** Added `glGetError()` OOM guard after `glTexStorage2D` (fails cleanly instead of attaching an unallocated texture); replaced `context->resetContext()` (`kALL_GrBackendState`) with explicit `kDirtyGlState` flags matching the GL state `GlYuv::convert` actually touches.
- **`shared/cpp/engine.cpp`, `shared/cpp/effects.h`, `shared/cpp/effects.cpp`:**
  - Switched Ganesh `copyFrame()` render target from `skgpu::Budgeted::kNo` to `skgpu::Budgeted::kYes` so cropped/scaled video frames reuse Skia's scratch pool.
  - Added `EffectRuntime::forgetHeldLayer(int64_t layerId)` and called it in `setPicture()` when `!fPictures.count(key)` and `layerId != 0` instead of clearing all cached layers in `fHeld`.
- **`android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt`:** Moved outgoing `session.close()` outside `VideoLibrary.lock` during preview `reconcile()` (keeps `withExact()` synchronous) and guarded `installed.remove` / `engine.setPicture(uri, null, id)` against overwriting a reopened replacement session with the same `(id, uri)`.
- **`shared/kotlin/app/absentmotion/media/PreviewVideoStamp.kt`:** Warmed up to `2` distinct upcoming clips during forward playback (`playing && step > 0`) instead of stopping at `firstOrNull`; kept `limit = 1` when paused so `VideoSamplesTest` stays unchanged.
- **Cumulative:** `_PATCH_FOR_GITHUB_V6.zip` includes all Build v5 changes on top of `e4bf4f7ac`.

### Build v7 Updates (Real OpenGL Video Texture Pool & Review Fixes)
- **`shared/cpp/gl_yuv.h` & `shared/cpp/gl_yuv.cpp`:** Replaced per-frame `glGenTextures` + `glTexStorage2D` + `SkImages::AdoptTextureFrom` with a pooled `GL_TEXTURE_2D` cache (`GlYuv::TexPool`, max 8 free textures) via `SkImages::BorrowTextureFrom` + `ReturnPooledTexture` release callback and `if (target == 0)` guard. Added `clearPool()` for `EngineImpl::trim()` and full GL object cleanup in `release()`. Removed the 2 synchronous `glGetError()` round-trips around `glTexStorage2D`, and reset GL state on poisoned `EGL_NO_IMAGE_KHR` early return.
- **`shared/cpp/engine.cpp`:** Fixed Graphite teardown order (`deleteDeadTextures(cleanup.get())` + snap/submit/sync before `fGraphite.reset()`); guarded `fYuv.release()` and `fYuv.clearPool()` with `eglGetCurrentContext() == fContext`; drained `fYuv` pool in `EngineImpl::trim()`.
- **`android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt`:** Fixed TOCTOU race in `parkSpareDecoder()` by re-checking `closed || holds.held || generation != engine.generation` inside `synchronized(spareLock)`; cleaned up `sharpRest` cancellation/indentation.
- **`shared/kotlin/app/absentmotion/media/PreviewVideoStamp.kt`:** Reverted Build v6's 2-clip forward lookahead back to upstream `1` clip (`firstOrNull`).
- **`shared/kotlin/app/absentmotion/media/VideoProxies.kt`:** Logged `src`/`proxy` frame counts and `maxDiffUs` when `sameFrames()` rejects a proxy (keeps `sameFrames()` validation strict).
- **`android/src/main/kotlin/app/absentmotion/ffamp/Ffamp.kt`:** Kept upstream `findDecoderForFormat(format(track)) != null` in `systemDecodes()` (audit found `decoderNames()` was too loose for audio tracks and 10-bit H.264/HEVC).
- **`shared/kotlin/app/absentmotion/ui/home/DeskHome.kt` & `WhatsNew.kt`:** Removed duplicate `CircleShape` import, dead `ChangelogButton`/`ChangelogIcon`, and unused `LocalContext`/`HoldName` imports.
- **`android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt` & `engine/EngineThread.kt`:** Added single-pass `previewState()` (`PREVIEW_VIDEO_WAIT`/`SHOWN`/`READY`) so `renderNow()` computes `scene.videoSamples()` once per frame instead of twice; exposed `isPlaying` on `EngineThread`.
- **`android/src/main/kotlin/app/absentmotion/platform/AndroidPlatform.kt`:** Skipped `SceneStillCapture` `PixelCopy` readbacks while `engine.isPlaying` is `true` (stops full-screen GPU readback piling onto >300ms lag spikes).
- **`shared/kotlin/app/absentmotion/ui/editor/Preview.kt`:** Changed `blurSettled` `snapshotFlow` to emit `null` while playing instead of `state.timeMs to state.playing`, avoiding 30–60 coroutine cancels/sec during playback.
- **Cumulative:** `_PATCH_FOR_GITHUB_V7.zip` includes all Build v5 + v6 + v7 changes.

### Build v8 Updates (Eliminate Per-Frame `GrSyncCpu::kYes` Stall on OpenGL)
- **`shared/cpp/gl_yuv.h`, `shared/cpp/gl_yuv.cpp`, `shared/cpp/engine.cpp`:** Replaced the hard per-frame `fGanesh->flushAndSubmit(GrSyncCpu::kYes)` stall in `copyFrame()`'s OpenGL fast path with double-buffered OpenGL ES 3.0 `glFenceSync` + `glFlush()` (`GlYuv::waitFence()` before `glDrawArrays` and inside `syncGpu()`; `GlYuv::queueFence()` after `convert()`; bounded 250 ms wait with `glFinish()` fallback; `glDeleteSync()` in `release()`).
- **`shared/kotlin/app/absentmotion/media/VideoDecoder.kt`:** Held 1 extra `previous: DecodedFrame?` so the previous `ImageReader` buffer stays pinned until Frame `N+1` waits on `fPrevFence` (`current + previous + behind <= 2 + behindCount < 3 + behindCount`, always leaving 1 slot spare in `ImageReader`). Closed cleanly in `drainImages()` and `close()`.
- **Cumulative:** `_PATCH_FOR_GITHUB_V8.zip` includes all Build v5 + v6 + v7 + v8 changes.

### Build v9 Updates (v8 Safety Fixes, Buffer Margin, Audit Loop & OpenGL Timing Log)
- **`android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt` & `shared/cpp/engine.cpp`:**
  - In `Session.close()`, cleared `engine.setPicture(uri, null, id)` **before** calling `toClose?.close()` when `sessions[id]?.uri != uri` and not pooling the decoder, and added `!fGpuFailed && fYuv.waitFence()` inside `EngineImpl::setPicture()` when `!buffer && !pixels` on OpenGL so pending GPU reads complete before closing the underlying `ImageReader`/`MediaCodec`.
  - Tracked detached async `session.close()` jobs in `closingJobs` and awaited them via `joinClosing()` in `withExact()`, `trim()`, `settle()`, `suspendPreview()`, `retry()`, and `close()` before clearing spares or cancelling `scope`; wrapped `Session.close()` teardown in `try / finally`.
  - Guarded `ready()` with `if (exact || stopped || obsolete() || sessions[id]?.uri != uri) return` and moved `installed.remove` in `Session.close()` after `worker.join()`.
- **`shared/cpp/engine.cpp`, `effects.h`, `effects.cpp`:**
  - Replaced `forgetHeldLayer(layerId)` with `fEffects.forgetHeld()` when a new picture arrives (and removed unused `forgetHeldLayer`) so stepped `absent.backdrop` layers above a newly loaded picture never keep stale snapshots.
  - Returned `nullptr` from `copyFrame()` when `this->gl() && !glCurrent`; added `fGpuFailed` guards in `copyFrame()`, `setPicture()` (`buffer || pixels`), and `setVideoFrame()`.
  - Removed dead `Finish::device` field.
- **`shared/cpp/gl_yuv.h` & `shared/cpp/gl_yuv.cpp`:**
  - Added `bool* isNew` to `GlYuv::takeTexture()` and skipped redundant `glCheckFramebufferStatus(GL_FRAMEBUFFER)` on pooled `GL_RGBA8` textures that already passed validation on creation.
  - Bounded `fPool->free` to `kMaxFreeTextures = 6` and `kMaxFreeBytes = 48 MiB` using `uint64_t` (32-bit `compat32` safe) with positive-dimension checks; reassigned `fPool = std::make_shared<TexPool>()` in `release()`; capped `glGetError()` drain loop to 16 iterations.
- **`shared/kotlin/app/absentmotion/media/VideoDecoder.kt`:**
  - Bumped `MAX_IMAGES` from `3` to `4`; in `show()`, trimmed oldest `behind` entries when needed so `2` free `ImageReader` slots remain during playback.
  - Deferred `decodedFrames()` allocation until `soft == null` (and closed/cleared `previous`, `current`, `behind`, and `currentPts`/`positioned`/`skipped` before closing `frames` in `rescued()`); stopped retaining `previous` RGBA8888 buffers in `softFrame()`.
- **`android/src/main/kotlin/app/absentmotion/engine/NativeEngine.kt` & `EngineThread.kt`:**
  - Cached `displayTiming` and `openGl` once at `NativeEngine` construction (eliminates per-frame JNI + `JSONObject` allocation).
  - Added primitive OpenGL playback timing stats (`gl frames=... meanMs=... maxMs=... slow16=... slow33=...`) logged under `AMPlay` when pausing playback or closing while playing (upstream `EngineImpl::timing()` returns `samples: 0` on OpenGL or Vulkan devices without `VK_GOOGLE_display_timing`).
  - Synchronized `playing` + `glStats` reads/writes under `glStatsLock` and marked `view` `@Volatile`.
- **`android/src/main/kotlin/app/absentmotion/platform/AndroidPlatform.kt`, `shared/kotlin/app/absentmotion/ui/editor/EditorScreen.kt`, `Preview.kt`, `DeskHome.kt`, `WhatsNew.kt`:**
  - Made `SceneStillCapture` use `suspendCancellableCoroutine` + `AtomicBoolean` and recycle failed/cancelled bitmaps.
  - Added `DisposableEffect(state.engine) { onDispose { state.engine.setPlaying(false) } }` in `EditorScreen.kt`.
  - Skipped `blurSettled` timer in `Preview.kt` when `fullMotionBlur` is enabled or `!blurred`.
  - Removed unused imports in `DeskHome.kt` (6) and `WhatsNew.kt` (1).
- **Cumulative:** `_PATCH_FOR_GITHUB_V9.zip` includes all Build v5 + v6 + v7 + v8 + v9 changes (`21` files).

### Build v10 Updates (Real-Device Proven Double-Render Fix + Audit Loop)
- **`shared/kotlin/app/absentmotion/media/PreviewVideoStamp.kt` & `android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt`:**
  - Added `PreviewVideoStamp.matchesTime(scene, timeMs)` (leaves `matches()` intact for `PreviewVideoStampTest`).
  - Switched `VideoLibrary.previewState()` and the `publishedPts == pts` fast path in `show()` to `matchesTime()` so steady-state playback actually enters `PREVIEW_VIDEO_SHOWN` instead of matching any `timeMs` when `playing == true`.
- **`android/src/main/kotlin/app/absentmotion/engine/EngineThread.kt`:**
  - Real `adb logcat` on Build v7 (`30 fps`) showed Realme 9i 4G (`PID 23206`): `1.42x` (`407/286`) and `1.92x` (`1368/713`, `56.7 renders/sec`), and Redmi Note 7 Pro (`PID 24583`): `1.84x` (`530/288`, `53.1 renders/sec`).
  - Added a bounded grace window (`(750L / fps).coerceIn(8L, 25L)` — `25 ms` at `30 fps`, `12 ms` at `60 fps`) in `renderNow()` when `playing && !sceneChanged && videoState == PREVIEW_VIDEO_SHOWN` so the engine waits briefly for `VideoLibrary.ready()` (`PREVIEW_VIDEO_READY`) instead of double-rendering stale + fresh frames.
  - Uses `staleSinceNs` + `staleForce` so slow/hung decoders never starve; cancels `staleRender` on `PREVIEW_VIDEO_WAIT`, `capturing`, `mediaJob?.isActive`, actual render, `setPlaying(false)` (flushing if a deferred frame was pending), and `close()`.
  - Replaced `renderPosted` with atomic `renderKind` (`0/1/2` max-coalescing) + `pictureVersion`/`renderedPictureVersion`/`renderedSerial`/`renderedTarget` to skip redundant `videoFrameReady()` renders (still updating `renderedView.value` when `exact`); incremented `pictureVersion` on all engine mutation sites (`setVideoPicture`, `setPicture`, `setModel`, `updateAddedEffects`, `moshStart`/`moshFrame`, `videoTrailFrame`, `setEngineScene`, `prepareTextTime`) and removed premature `requestRender()` in `moshStart`/`moshFrame`.
- **`android/src/main/kotlin/app/absentmotion/platform/AndroidPlatform.kt` & `shared/kotlin/app/absentmotion/ui/editor/Preview.kt`:**
  - Returned early in `SceneStillOverlay` when `still == null || presented === mine` before calling `engine.requested.collectAsState()` (stops 30 Hz empty recomposition during playback).
  - Returned early in `ColliderOverlay` when no collider effect exists before reading `state.sampleMs` (stops 30 Hz list allocations during playback).
- **Cumulative:** `_PATCH_FOR_GITHUB_V10.zip` includes all Build v5 + v6 + v7 + v8 + v9 + v10 changes (`21` files).

### Build v11 Updates (Project Import Hang & Proxy Toggle Fixes)
- **`shared/kotlin/app/absentmotion/media/VideoProxies.kt` & `android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt`:**
  - In `VideoProxies.request()` and `create()`, saved `app = context.applicationContext` and queued `interrupted += uri` when `paused == true` instead of silently dropping requests during `hold()` / thumbnail capture.
  - Guarded `proxiesFor` / `proxySettings` latching in `VideoLibrary` with `!VideoProxies.paused`.
  - Observed `VideoProxies.revision.drop(1)` in `VideoLibrary.init` to trigger `requests.trySend(it)` when a proxy finishes, clears, or settings change while paused on the timeline.
- **`shared/kotlin/app/absentmotion/library/Importer.kt`:**
  - Cached small `.xml` and `effects/*.json` entries during Pass 1 (capped at `4 MiB` RAM for XML via `MaxRawXmlCache` and `AddedEffectBundleLimit` for effects, falling back to Pass 2 on duplicate entry names or if exceeded) so `.amproj` / `.absproj` packages are no longer decompressed a second time just to read scene XMLs.
  - Reused `parsedRoots` from the move loop instead of calling `check(scenes[i], ours)` (full XML re-parse) twice per scene.
  - Switched `Importer.forApp()`'s `googleFont` lookup to `fonts.cachedGoogleFonts()` so offline/slow networks never block project import for up to 20 s per missing font.
- **`shared/kotlin/app/absentmotion/fonts/FontLibrary.kt`:**
  - Added `@Volatile private var googleCache` in-memory cache (`GoogleFonts.MAX_AGE`), marked `googleListFailed` `@Volatile`, and added `cachedGoogleFonts()` (keeping zero-arg `googleFonts()` signature unchanged for `FontBrowser.kt`'s `library::googleFonts` reference).
- **`android/src/main/kotlin/app/absentmotion/MainActivity.kt`:**
  - For normal file/home imports (`!fromLink && !quiet`), moved post-import `fetchMissing()` (font downloads) and `saveThumbnail()` (`stillPng()` exact video decode, skipped if the user already opened an editor) into `lifecycleScope.launch(Dispatchers.IO)` (updating `projectsChanged++` on `Dispatchers.Main`) so import completes immediately after the project is saved. Kept `fromLink` and `quiet` synchronous.
- **`android/src/test/kotlin/app/absentmotion/library/ImporterTest.kt`:** Updated `opened` expectation from `4` (`1` peek + `3` passes) to `3` (`1` peek + `2` passes) to match the eliminated Pass 2 decompression.
- **Cumulative:** `_PATCH_FOR_GITHUB_V11.zip` includes all Build v5–v11 changes (`25` files).

### Build v12 Updates (Layer Motion Blur Toggle + Auto 2D/3D Transform + `app.absentmotion.v12`)
- **`android/build.gradle.kts`, `tools/apk_check.py`, `shared/kotlin/app/absentmotion/ui/home/SettingsPage.kt`:**
  - Changed side-by-side `amTest` package ID from `app.absentmotion.test` to **`app.absentmotion.v12`** (`versionNameSuffix = "-v12"`, launcher/settings label **`AbsentMotion v12`**) so it installs alongside both official `app.absentmotion` and older `app.absentmotion.test` without uninstalling either.
  - Updated `tools/apk_check.py` to accept `app.absentmotion.v12` alongside `app.absentmotion` and `app.absentmotion.test`.
- **`shared/kotlin/app/absentmotion/editor/StructureActions.kt` & `shared/kotlin/app/absentmotion/ui/editor/EditorMenus.kt`:**
  - Added `Layer.hasMotionBlur`, `EditorState.canMotionBlur`, and `EditorState.toggleMotionBlur()`.
  - Added a one-tap **Motion Blur** (`On`/`Off`) row in Layer Menu (`⋮`), default **OFF** (`0` extra load when off).
  - Enabling inserts `absent.motionblur` (`gen="layerblur"`, `tune="1"` matching `camera.cpp` default); disabling removes `gen="layerblur"` or hides user-added `absent.motionblur` without deleting keyframes. Reuses existing localized strings (`export_motion_blur`, `camera_on`, `camera_off` — zero new i18n keys).
- **`shared/kotlin/app/absentmotion/ui/editor/LayerTools.kt`:**
  - Added `is3dLayer` detection (`model`, `light`, `camera` when `depthOrder` is enabled, `threeD == "true"`, or `layer.hasTilt()`).
  - Automatically shows **3D Transform** (`X/Y/Z` position + `ROT X/Y/Z` + 3D `AxesTab`) on 3D layers and keeps **2D Transform** on 2D layers (manual override toggles remain available on 2D layers and show checked/locked on 3D layers).

### Build v13 Updates (3D Light Preview Gizmo + Roto Brush UI + Panel Additions + `app.absentmotion.v13`)
- **`android/build.gradle.kts`, `tools/apk_check.py`, `shared/kotlin/app/absentmotion/ui/home/SettingsPage.kt`:**
  - Renamed side-by-side `amTest` package ID from `app.absentmotion.v12` to **`app.absentmotion.v13`** (`versionNameSuffix = "-v13"`, label **`AbsentMotion v13`**).
  - Kept `app.absentmotion.v12` in `tools/apk_check.py` allowed package list.
- **`shared/kotlin/app/absentmotion/library/AppSettings.kt`:**
  - Added `showLightGizmos` (default `true`), `showZOn2d` (default `false`), and `showPositionPresets` (default `true`).
- **`shared/kotlin/app/absentmotion/ui/editor/Preview.kt` & `shared/kotlin/app/absentmotion/ui/editor/panels/LightPanel.kt`:**
  - Added preview-only `LightOverlay` in `Preview.kt` so active `light` layers (`ambient`, `point`, `directional`) render visible color-tinted gizmos/icons/direction arrows in 2D/3D preview (zero export/render overhead).
  - Added **Show in preview** switch, **Center light** quick button, and explicit 3D shading hint inside `LightPanel` (lights shade 3D models & 3D piece effects, not flat 2D layers).
- **`shared/kotlin/app/absentmotion/ai/MatteRefine.kt`, `VideoBackground.kt`, `AiTools.kt`, `ui/editor/effects/AiBrowser.kt`:**
  - Upgraded `pickedParts()` and `PartFollower` with backward-compatible `exclude: List<Tap>` and `MAX_ROTO_TAPS = 24`.
  - Added interactive **Roto Brush** (`All` / `+ Keep` / `- Remove` / `Clear` drag-to-brush picker) inside `AiVideoDialog`, reusing existing `VideoBackground`, `PartFollower`, and `MatteSmoother`.
- **`shared/kotlin/app/absentmotion/ui/editor/LayerTools.kt`, `panels/MoveTransformPanel.kt`, `shared/res/values/strings.xml`:**
  - Kept existing panel structure; added **Roto Brush** (video layers) and **Motion Blur** tiles to the `LayerTools` `more` page and wired `AiVideoDialog`.
  - Added `Show Z on 2D layers` and `Position grid` toggles inside `TransformMenu` (`⋮`).
  - Hid `Z` on flat 2D layers by default (kept visible on 3D layers, layers with non-zero `Z`/keyframes, or when toggled ON); added collapsible `3×3` **Position Quick-Select grid** and 1-tap **Pivot** shortcut inside Move tab.
  - Added 10 new English string keys in `shared/res/values/strings.xml`.
- **`shared/cpp/styles.cpp` & `shared/kotlin/app/absentmotion/editor/StructureActions.kt`:**
  - Enabled **Motion Blur** on `nullobj` layers: allowed `absent.motionblur` through `Shared()` in `InheritEffects()` (child's own motion blur still takes priority) and auto-set `applyToChildren="true"` when toggling Motion Blur on a `nullobj`.
- **Cumulative (frozen Option 1):** `_PATCH_FOR_GITHUB_V13.zip` includes all Build v5–v13 changes (`39` files).

### Build v14 Prep (Option 2: 2.5D Camera Follow + Option 3 Step 1: OpenCV/Eigen CI Probe)
- **`shared/kotlin/app/absentmotion/editor/MotionTrack.kt`, `TrackActions.kt`, `ui/editor/TrackEditor.kt`, `shared/res/values/strings.xml`:**
  - Added **`New Camera (2.5D)`** target option inside existing `Track Motion` UI (and enabled existing `camera` layers in `trackTargets`).
  - Reuses existing C++ `motion::Tracker` (1–2 point 2D similarity) with exact inverse `camera.cpp:Look()` math to keyframe `location X/Y/Z` (pan + clamped zoom `0.25x–4.0x`) and `rotation Z` (roll). *Note: 2.5D pan/zoom/roll follow only, not true 3D depth parallax.*
- **`.github/workflows/probe-3d-tracker-deps.yml`:**
  - Standalone manual `workflow_dispatch` probe workflow (`build.yml` untouched) to test compiling **Eigen 3.4.0** + minimal static **OpenCV 4.10.0** (`core,imgproc,video,calib3d`) for `arm64-v8a` (`NDK 30.0.16248370`, `CMake 3.31.6`) and print exact `.a` sizes before implementing any true 3D SfM solver.
- **Cumulative:** `_PATCH_FOR_GITHUB_V14_CAMERA_FOLLOW.zip` includes all Build v5–v13 changes plus Option 2 + Option 3 Step 1.

### Planned Next (One Step at a Time)
1. **Option 1 — Verify v13 first:** Push `_PATCH_FOR_GITHUB_V13.zip` to GitHub repository `Alight_Motion_Stable` and run GitHub Actions (`compat-apk` + `verify`).
2. **Option 2 — Verify v14 2.5D Camera Follow:** After v13 passes, push `_PATCH_FOR_GITHUB_V14_CAMERA_FOLLOW.zip` (note: keep v13 `applicationId` or bump to `.v14` when ready).
3. **Option 3 Step 1 — Run probe:** Manually trigger `probe-3d-tracker-deps` in GitHub Actions to measure real Eigen + OpenCV `arm64-v8a` compile pass/fail and exact `.a` sizes before writing any 3D SfM solver.
4. **Device testing:** Test on Realme 9i 4G & Redmi Note 7 Pro:
   - Verify Layer Menu / `more` page → **Motion Blur** toggles cleanly (`Off` by default, incl. Null Layer `applyToChildren`).
   - Verify Light gizmo visibility in preview + `Roto Brush` `+ Keep` / `- Remove` drag-to-brush.
   - Verify `3×3` Position grid, 1-tap `Pivot`, and clean 2D `X|Y` (`Show Z on 2D` default OFF).
   - Import the lagging `.amproj` / `.absproj` / `.xml` project and verify it finishes without hanging.
   - Verify Proxy toggle no longer needs OFF → ON.
   - Play 10–20 s on the exact same 1 video and collect `AMCache` + `AMPlay` + `gfxinfo`.
3. **Needs sample before touching C++:** Share 1 failing custom `user.*` effect JSON/name + built-in effect name + copy method for the Null/Adjustment effect bug.
4. **Full changelog:** See `readme2.txt` for a line-by-line log of every change, addition, and removal.

## What it does

<details>
<summary><strong>Layers and a timeline</strong></summary>

Shapes, text, images, video, audio, freehand drawings, groups, reusable elements, 3D models, lights and null objects, with trimming, splitting, moving and stretching several clips at once, parenting, groups you can open and ungroup, clipping masks, label colours, bookmarks, slide-to-select and frame-accurate snapping.

</details>

<details>
<summary><strong>Keyframes with easing</strong></summary>

Any value (position, size, rotation, 3D tilt, skew, opacity, colour, shape and effect parameters) can be keyframed. Easing is a cubic Bezier, bounce, elastic, cyclic, random or stepped curve, edited with handles on a graph.

</details>

<details>
<summary><strong>251 effects</strong></summary>

Colour, blur, distort, stylize, noise, keying, Move (Auto-Shake, Oscillate, Swing, Spin, Random Displacement, Random Jitter, Pulse, Echo, Offset, Move Along Path, true motion blur, Parenting Helper, Scale Assist), Repeat (linear, radial, grid, along a path, scatter, with a delay and random variation per copy), 3D objects (cube, sphere, torus, prisms, raster extrude and more), Text (typewriter reveal, per-letter transforms, shaking letters, talking blips, font weight, scramble, count up, timecode), ASCII art, Copy Background (an adjustment layer), VHS, Datamosh, Glass, Displacement Map and many more, with animated previews, presets and a "New" category. More effects come in packs from **More Effects** and the **Community**, made by creators and signed by AbsentMotion. [Check out all the effects](https://absentmotion.com/effects/index.html).

</details>

<details>
<summary><strong>Transitions and animations</strong></summary>

One-tap transitions between clips (sorted into Basic, Slide, Wipe, Zoom & Spin, Blur, Light & Colour, Shake and Glitch) and dozens of In / Out / Loop animations for any layer, written as ordinary keyframes you can edit. **Loops** repeat or ping-pong any keyframed setting, and **Bone Dynamics** makes hair, tails and clothes on rigged models trail behind their bones.

</details>

<details>
<summary><strong>Shapes and drawing</strong></summary>

Parametric shapes, vector paths with point editing and animated (rotoscoping) masks, SVG import, freehand pen, brush, fill and eraser, borders, shadows, gradients and blend modes. **Colour palettes** in every colour picker: make them from a picture or a palette file (.gpl, .ase, .act, .pal or hex), sort and lock them, and export them as PNG, .gpl or .ase.

</details>

<details>
<summary><strong>Text</strong></summary>

Text layers with spacing and alignment, 50 fonts built in and 100 more to download from Google Fonts. Letters can shake on their own, type out with a blip for each letter like game dialogue, and change weight with variable fonts.

</details>

<details>
<summary><strong>Video tools</strong></summary>

Speed ramps with presets and freeze frames, motion tracking, Face Tracking and Object Tracking (keeps a person, character or car in frame), background removal for photos and videos, **Split into layers** (AI puts each part of a picture on its own layer), **Smooth Slowmo** (AI slow motion down to 0.1x), frame blending and optical-flow slow motion, preview copies for heavy 4K videos, and an in-app camera.

</details>

<details>
<summary><strong>Camera layers</strong></summary>

A 3D camera that works like Alight Motion's, showing the world around the frame, with perspective or orthographic projection, focus blur, fog, motion blur and one-tap Camera Moves (push in, pull out, orbit, pan, dolly zoom, handheld). Layers in 3D sort by their distance from the camera, the camera tilts and orbits around the scene, and Ambient, Directional and Point lights shade 3D models and 3D effects. With **Sort by piece**, the pieces of 3D Scatter and 3D Fracture, the faces of 3D models and 3D particles sort one by one with other layers, so objects pass through each other. 3D objects turn with your fingers.

</details>

<details>
<summary><strong>Adobe Animate import</strong></summary>

Open `.fla` files from Flash CS5 and later: shapes, symbols, pictures, classic tweens, masks and sounds become layers and keyframes, and a report lists what came over and what was left out.

</details>

<details>
<summary><strong>Audio</strong></summary>

Audio layers and the sound of video clips, a waveform view, volume, audio effects (EQ, filters, reverb, echo, compressor, noise gate, limiter, bass boost, with presets and keyframes), volume up to 500%, **Beat Markers** with a live waveform and BPM, **Beat Link** (beats drive a layer's size, shake, rotation or flash) and AI noise reduction.

</details>

<details>
<summary><strong>Offline text to speech and auto captions</strong></summary>

**Offline text to speech** with the voices already on the device, and **auto captions** with on-device speech recognition in 31 languages (whisper.cpp; the speech model is downloaded once, after the app tells you its size).

</details>

<details>
<summary><strong>Export</strong></summary>

MP4, MOV, MKV or WebM video (H.264, HEVC, AV1, VP9 or APV, as the phone supports, and ProRes on computers), transparent WebM and MOV videos, audio settings, audio only (WAV, FLAC, M4A, OGG or MP3), animated GIF, image sequences and single frames, with a time estimate, a storage check, protection when the phone is hot and a check of every finished video and audio file.

</details>

<details>
<summary><strong>Tools: Compress, Trim, Extract Audio, Make a GIF and Video Downloader</strong></summary>

**Compress** makes videos and pictures smaller (Low, Medium, High, Custom, or a Discord size), shows the size before and after, and lets you watch the result before saving. **Trim** cuts a video fast without re-encoding, or exactly. **Extract Audio** saves the sound of a video as M4A or MP3. **Make a GIF** turns up to 30 seconds of a video into a GIF. **Video Downloader** saves videos, sounds and pictures from links (YouTube, Instagram, TikTok and more) straight to your gallery or into a project.

</details>

<details>
<summary><strong>Tablets, Chromebooks and computers</strong></summary>

Layouts for big tablet screens in portrait and landscape, with panels beside the preview. Chromebooks run the Android app, with their own files for Intel and AMD chips. There is a desktop version for Macs (Apple silicon and Intel), Windows and Linux (`.deb`, AppImage and `.tar.gz` for x86_64): the same editor, effects and export with a mouse timeline, right-click menus, keyboard shortcuts, Quick Effects search (Shift+Space) and drag and drop. The iPhone and iPad app is the same editor too, with iOS's own bars, Photos, Files and the camera.

</details>

<details>
<summary><strong>Safe projects</strong></summary>

Automatic version history, crash recovery, crash logs that say in one sentence what happened, imported media copied into the project and one-tap backup of every project to a folder that survives reinstalling, or to a WebDAV server (Nextcloud, ownCloud and others).

</details>

<details>
<summary><strong>26 languages</strong></summary>

English, Indonesian, Hindi, Portuguese (Brazil), Spanish (Latin America), Spanish (Spain), Filipino, Vietnamese, Thai, Malay, Arabic, Persian, Urdu, Turkish, Russian, Bengali, Japanese, Korean, Chinese (Traditional), Chinese (Simplified), French, German, Italian, Polish, Dutch and Ukrainian, chosen on first start.

</details>


## Offline use

AbsentMotion works fully offline and nothing in it depends on the internet. It only goes online for optional things you choose: the font library (you can also add your own fonts), downloading the background removal and captions models, checking for updates, and the Video Downloader.

## Requirements

Android 13 (API level 33) or newer (tested on Android 16 and 17 and on emulators from Android 13), a 64-bit ARM device (`arm64-v8a`), Vulkan 1.1 or OpenGL ES 3.0 (with OpenGL the heaviest AI tools are left out). The Compatible build runs on Android 8 to 12, and its 32-bit file (`armeabi-v7a`) on phones with a 32-bit system from Android 8. Chromebooks with Intel or AMD chips have `x86_64` files of both builds (`-foss-x86_64.apk`, `-compatible-x86_64.apk`, the latter for Android 9 to 12), without the Video Downloader; the in-app update picks the right one.

For Android 8 to 12 there is the **Compatible** build (`-compatible.apk`, tested on Android 11). It is the same app
without Optical flow High, AI Smooth, AI Enhance and AI background removal 2.0.

There are two builds: `foss`, which contains no Google libraries at all, and `compat`, the Compatible build of `foss`
(with a 32-bit file). The `play` build ended with 4.4; Play installs move to `foss` when they update.

The desktop version runs on Macs with Apple silicon (`-macos-arm64.dmg`) or an Intel chip (`-macos-x64.dmg`) from macOS 11, on 64-bit Windows 10 and 11 with an Intel or AMD chip (`-windows-x64-setup.exe`), and on Linux (`.deb`, AppImage and `.tar.gz`, `x86_64`) with glibc 2.35 or newer: Ubuntu 22.04, Debian 12 and later. iPhones and iPads need iOS or iPadOS 17 or newer.

## Install on a Mac

Download `AbsentMotion-*-macos-arm64.dmg` for a Mac with Apple silicon (M1 or newer) or `AbsentMotion-*-macos-x64.dmg` for
a Mac with an Intel chip, open it and drag AbsentMotion into Applications.

The app is not notarised by Apple, so the first time macOS says it cannot check it. Click **Done**, open **System
Settings** > **Privacy & Security**, scroll down to the message about AbsentMotion, click **Open Anyway** and confirm.
Or, after moving the app into Applications, run this once in Terminal instead of going through Settings:

```sh
sudo xattr -dr com.apple.quarantine "/Applications/AbsentMotion.app"
```

After that it starts like any other app. Updates are offered inside the app: **Settings** > **Updates** > **Download update** > **Install and restart** replaces the app in place and opens it again (the app has to sit in a folder you can write to, such as Applications; otherwise the disk image opens as before).

## Install on Windows

Download `AbsentMotion-*-windows-x64-setup.exe` and open it. If your browser says the file isn't commonly downloaded, choose to
keep it. It installs for your user only, without administrator rights, and adds AbsentMotion to the Start menu and the
desktop. The installer is not signed, so Windows may say it protected your PC: click **More info**, then **Run anyway**. The first start after installing can take a little longer while Windows checks
the new files. Remove it in **Settings** > **Apps**; your projects stay. Updates are offered inside the app: **Settings** > **Updates** > **Download update** > **Install and restart** saves your project, installs the new version for your user and opens it again.

## Install on iPhone and iPad

Download `AbsentMotion-*-ios.ipa` on an iPhone or iPad with iOS or iPadOS 17 or newer. It is the same app. The file is not
from the App Store, so install it with a sideloading app such as AltStore, SideStore, Sideloadly or Feather.

## Install on Linux

Every release has three Linux files, for `x86_64`. They need glibc 2.35 or newer: Ubuntu 22.04, Debian 12,
Linux Mint 21, Fedora 36 or newer, and current Arch, Manjaro, EndeavourOS and openSUSE Tumbleweed. Pick one:

**AppImage** (any distribution, nothing to install):

    chmod +x AbsentMotion-*-linux-x86_64.AppImage
    ./AbsentMotion-*-linux-x86_64.AppImage

AppImages need FUSE 2. On Ubuntu 22.04 and Debian install it with `sudo apt install libfuse2` (Ubuntu 24.04 and later:
`libfuse2t64`). Without FUSE, start it with `./AbsentMotion-*.AppImage --appimage-extract-and-run`.

**`.deb`** (Ubuntu, Debian, Linux Mint, Pop!_OS, Zorin OS):

    sudo apt install ./AbsentMotion-*-linux-x86_64.deb

It adds AbsentMotion to the app menu. Remove it with `sudo apt remove absentmotion`. The app updates itself from **Settings** > **Updates** > **Install and restart**; the system asks for your password once.

**`.tar.gz`** (Arch, Manjaro, EndeavourOS, Fedora, openSUSE and any other distribution). It installs for your user only,
without root:

    tar -xzf AbsentMotion-*-linux-x86_64.tar.gz
    ./AbsentMotion/install.sh

This copies the app to `~/.local/opt/absentmotion` and adds a menu entry, the icon, the `.absproj` file type and the
command `absentmotion` (in `~/.local/bin`). Remove it with `~/.local/opt/absentmotion/install.sh --uninstall`; your projects
stay. The app updates itself from **Settings** > **Updates** > **Install and restart**; or unpack the new version and run its `install.sh` again. An AppImage also replaces itself in place when its folder is writable.

Almost every desktop already has the libraries AbsentMotion needs. If it does not start, install them:

- Arch, Manjaro, EndeavourOS: `sudo pacman -S --needed alsa-lib fontconfig freetype2 libglvnd libx11 libxext libxi libxrender libxtst zlib`
- Fedora: `sudo dnf install alsa-lib fontconfig freetype libglvnd-glx libX11 libXext libXi libXrender libXtst zlib`
- openSUSE: `sudo zypper install libasound2 fontconfig libfreetype6 libGL1 libX11-6 libXext6 libXi6 libXrender1 libXtst6 libz1`
- Debian, Ubuntu, Mint: `sudo apt install libasound2 libfontconfig1 libfreetype6 libgl1 libx11-6 libxext6 libxi6 libxrender1 libxtst6 zlib1g` (on Ubuntu 24.04 and later and Mint 22, write `libasound2t64` instead of `libasound2`)

Optional, for speed: a Vulkan driver for your graphics card (Mesa's, or NVIDIA's own driver) makes previews and exports
faster; without one AbsentMotion draws on the processor. A VA-API driver (Intel: `intel-media-driver`, AMD: Mesa's VA-API
driver) lets it decode and export video on the graphics card. Sound plays through ALSA, PulseAudio or PipeWire.

On another chip or an older system, build it from source ([`docs/BUILD.md`](docs/BUILD.md), section 9).

**If something goes wrong**

- *The window is blank or grey on Wayland.* AbsentMotion runs through XWayland, which GNOME, KDE Plasma and most Wayland
  desktops start by themselves; install `xwayland` if yours does not. On tiling window managers (sway, Hyprland, i3) the
  menu entry and the `absentmotion` command already set `_JAVA_AWT_WM_NONREPARENTING=1`; set it yourself if you start
  `bin/AbsentMotion` directly.
- *Everything is too small or too big.* AbsentMotion follows `GDK_SCALE` and your desktop's `Xft.dpi` font setting. To pick
  a size yourself: `JAVA_TOOL_OPTIONS=-Dsun.java2d.uiScale=1.5 absentmotion`.
- *Previews are slow, or AbsentMotion says the graphics card could not be used.* Install or update the Vulkan driver
  (`vulkaninfo --summary` shows whether one works). If the graphics driver crashes the app, start it with
  `AM_SOFTWARE_RENDER=1 absentmotion` to draw on the processor.
- *Exports say they use the software encoder.* Install the VA-API driver; `vainfo` should list `VAEntrypointEncSlice`. With
  two graphics cards, choose one with `AM_VAAPI_DEVICE=/dev/dri/renderD129 absentmotion`.
- *Open and save dialogs do not appear.* They use the desktop portal (`xdg-desktop-portal` with the GNOME, KDE or GTK
  part), or `zenity` or `kdialog`. Install one of them.
- *No sound.* Without a sound device, playback is silent; exports still contain the sound.

## Roadmap

[Go here for the full roadmap.](https://absentmotion.com/roadmap.html)

- **6.0:** the iPhone and iPad app rewritten natively in Swift on top of the shared C++ engine, a 16-bit or 24-bit choice for FLAC audio export, voiceover recording while the video plays, loudness normalisation on export, more physics effects, proxy files for 4K editing, a pre-render that updates itself after changes, and a documented Tools API.

## Updates to AbsentMotion

There will be weekly updates at minimum, whether it's bug patches, improvement to the engine or new features.

## Limits / Problems

AbsentMotion is a young project. Please know these before you rely on it:

- **Some Alight Motion effects are still missing.** - Please if you're able to, make sure to make an issue for anything that isn't implemented correctly or is broken. If you can't or don't want to use GitHub issues, use the [bug report form](https://forms.gle/6bY8KBPMKc2iUypV6) instead.
- **It's a new project, so it needs lots of feedback.** Tell us what breaks, what is confusing and what is missing: [GitHub issues](https://github.com/Comett1225/AbsentMotion/issues), the [bug report form](https://forms.gle/6bY8KBPMKc2iUypV6) or the [feature request form](https://forms.gle/5ZohVpB2eBPvzhu4A). Check the [roadmap](https://absentmotion.com/roadmap.html) before suggesting something, it might already be planned.

## Why?

Why did I decide to create this when Alight Motion and CapCut already exist? Just in general I see those companies, specifically Alight Motion as very predatory towards their user base. Shoving ads into your face when you open or press any button for an editor is not something that should happen. Especially not an editor as good as Alight Motion. After, comes the subscriptions on both the CapCut side, and the Alight Motion, offering 'amazing features' if you pay a monthly or sometimes weekly fee. What happens when you can't pay any more or forget to pay, or you're unable to restore your subscription? your project is locked and you can't export it with those PREMIUM features. I do understand that only CapCut has some right to making a subscription as a lot of effects send your videos or images to their servers to process from there quicker, though Alight Motion has no excuse for doing this for some basic features, and even screen resolutions. Why spend money, or watch hundreds of ads, or be in pain from not being able to use a feature on those other platforms, when you're able to download an editor for mobile that contains NONE of those things. 

Everything in this app is completely free, you will pay for NOTHING. You will have NO trackers, NO ads, no subscriptions, NO cloud services or anything. I might add a feature to let you add it to your own cloud storage system of your choice in the future, but for now It's kept just like this.

## File compatibility

AbsentMotion can open scene XML files and `.amproj` packages exported from Alight Motion, and it exports scene XML in the same format. Effects that AbsentMotion does not include are kept in the file and are not drawn. AbsentMotion saves its own packages as `.absproj`. It also imports Adobe Animate `.fla` files from Flash CS5 and later. AbsentMotion is an independent project. It is not affiliated with, endorsed by or sponsored by Adobe, Alight Creative, Alight Motion, ByteDance or CapCut. Adobe Animate, Alight Motion and CapCut are trademarks of their owners. [Alight Motion compatibility](docs/ALIGHT_COMPATIBILITY.md) lists every Alight effect and how it comes across.

## Building

The code has one folder per platform: `shared/` (the code every platform runs: the Kotlin and Compose UI, the C++ engine on top
of Skia, effects and texts), `android/` (the phone app, built with Gradle from the root), `pc/` (the desktop app, built with
`cd pc && ./gradlew createDistributable`), and `macos/`, `windows/` and `linux/` for each desktop system. Skia is built from
source. See [`docs/BUILD.md`](docs/BUILD.md).

## Code signing policy

Free code signing provided by [SignPath.io](https://about.signpath.io/), certificate by
[SignPath Foundation](https://signpath.org/).

- **Status:** releases are not signed yet. Signing starts with the first release after SignPath Foundation has issued the
  project's certificate.
- **What is signed:** the Windows files built from this repository by its
  [GitHub Actions workflow](.github/workflows/windows.yml): the app launcher
  `AbsentMotion.exe`, the engine `amdesktop.dll`, the updater `AbsentMotionSetup.exe` and the setup program
  (`-windows-x64-setup.exe`). Files made by other projects that ship inside the app are not signed with this certificate:
  the Java runtime's files are signed by JetBrains and Microsoft, and Skiko's `skiko-windows-x64.dll` (JetBrains) comes
  unsigned from its project.
- **Committers and reviewers:** the [repository](https://github.com/Comett1225/AbsentMotion) owner. Changes from anyone else
  come as pull requests and are reviewed by the owner before they are merged.
- **Approvers:** the repository owner approves every release signing request by hand.
- **Privacy:** see the [privacy policy](PRIVACY.md) and the [code signing page](https://absentmotion.com/code-signing.html).

## Contributing and security

Read [`CONTRIBUTING.md`](CONTRIBUTING.md) before opening a pull request. To report a security problem, see
[`SECURITY.md`](SECURITY.md).

## Credits

Thanks to [TrueMotion](https://github.com/Mushroom65/TrueMotion) by Mushroom65, a project based on AbsentMotion, for feature
ideas, including the Particles effect.

Thanks to [Absent Motion Pro](https://github.com/duplexspy/AbsentMotion-pro) by duplexspy, a project based on AbsentMotion,
for suggesting online font search.

Thanks to [AbsentMotion](https://github.com/skybord32222/AbsentMotion) by skybord32222, a project based on AbsentMotion, for the
physics code that Text Physics is built on.

Thanks to [dexkaua](https://github.com/dexkaua/AbsentMotionteste/tree/codex/font-library-desktop) for the desktop font library
work that informed the font import fixes, and for the [selective Paste Style](https://github.com/dexkaua/AbsentMotion/tree/codex/selective-paste-style)
work that Paste Style options are based on.

Thanks to [krutkrutaya](https://github.com/krutkrutaya), [sanzydev](https://github.com/sanzydev) and [Hada45](https://github.com/Hada45)
for the features and fixes they contributed, listed in each release's notes.

Thanks to platinumcm ([discord.gg/devizon](https://discord.gg/devizon)) for the preview cache and editing speed-ups they measured
and shared, and for the ideas behind the sharp paused frame, the Smart Edge mask brush and the proxy storage limit.

## Licence

AbsentMotion 5.5 and later is released under the [Apache License 2.0](LICENSE). You may use, change and share it, also in
closed-source apps, as long as you keep [`NOTICE`](NOTICE) and show its credit, "Based on AbsentMotion by the AbsentMotion
authors, https://github.com/Comett1225/AbsentMotion", where your app lists licences or credits. Versions 5.0 to 5.4.6 were
released under the GNU General Public License v3.0 (GPL-3.0) and stay under it; 4.x and earlier were released under the
Apache License 2.0. Some media decoders in FFamp are based on FFmpeg and stay under the LGPL (listed in FFamp's
`LGPL_FILES.md`). See [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) for the third-party software it uses (Skia,
whisper.cpp, RNNoise, AndroidX Compose and others) and their licences.

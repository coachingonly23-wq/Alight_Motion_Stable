========================================================================
ALIGHT_MOTION_STABLE (AbsentMotion Compat Fork) - COMPLETE CHANGE LOG
========================================================================
Target Build : Android 8-12+ (compat APK only, arm64-v8a)
Build Method : GitHub Actions Cloud Builds ONLY (no local heavy builds)
Companion    : README.md

Note: Line numbers refer to the repository state at the time each edit
was applied. Every change below is listed line by line in simple terms.

------------------------------------------------------------------------
1. CHANGED - .github/workflows/build.yml (Compat-Only Cloud Build + Cache)
------------------------------------------------------------------------
- Removed job: foss-apk (Android 13+ build removed to save cloud minutes).
- Removed job: x86_64-apk (x86_64 emulator build removed to save cloud minutes).
- Added workflow_dispatch input: include_compat32 (boolean, default: false).
- Updated job: compat-apk to build ONLY compatRelease (arm64-v8a, Android 8+) by default.
- Made compat32Release (32-bit armeabi-v7a) build only when include_compat32 is set to true.
- Added Skia cache restore step using actions/cache/restore@55cc8345863c7cc4c66a329aec7e433d2d1c52a9 (same pinned SHA used by original windows.yml).
- Cache path: ${subdir}/third_party/skia
- Cache key: android-skia-compat-${{ inputs.include_compat32 || false }}-${hash of tools/build_skia.sh, tools/build_gn.sh, tools/skia_sync.py, tools/skia-patches/*.patch, tools/skia-args.gn} (separate cache for 64-bit vs 64+32-bit builds).
- Skipped tools/build_skia.sh compat when cache-hit is true.
- Added cleanup command `rm -rf third_party/skia/out/android-arm64-compat/obj` (and compat32 obj/ when built) before caching to keep cache smaller.
- Added Skia cache save step using actions/cache/save@55cc8345863c7cc4c66a329aec7e433d2d1c52a9.
- Updated apk_check.py and api_floor.py commands to check compat32 only when include_compat32 is true.
- Kept verify job intact.

------------------------------------------------------------------------
2. ADDED - One-Tap Adjustment Layer (After Effects / Premiere / DaVinci style)
------------------------------------------------------------------------
File: shared/res/values/strings.xml
- Added string: structure_adjustment_layer = "Adjustment" (next to structure_null).
- Added string: model_layer_adjustment = "Adjustment Layer" (next to model_layer_null).

File: shared/kotlin/app/absentmotion/editor/StructureActions.kt
- Added function: EditorState.addAdjustmentLayer() right after EditorState.addNull().
- Computes halfW = scene.width / 2f and halfH = scene.height / 2f.
- Creates a .rect shape layer covering the full canvas (size = halfW, halfH; location = halfW, halfH, 0).
- Sets fillType = "color", mediaFillMode = "fill", fillColor = "#ffffffff".
- Pre-attaches effect id = "absent.backdrop" (Copy Background / Adjustment Layer) with:
  * mix = 0 (hides white rectangle fill so only underlying scene pixels show)
  * mask = true (allows scaling/masking the Adjustment Layer like AE/Premiere/DaVinci)
  * spill = false (default safe bounds)
- Calls addAndSelect() so the new Adjustment Layer is selected immediately.

File: shared/kotlin/app/absentmotion/ui/editor/StructureUi.kt
- Added import: app.absentmotion.editor.addAdjustmentLayer.
- Updated ObjectTiles Column modifier to include .verticalScroll(rememberScrollState()) so tiles never clip on small screens.
- Added Row 3 containing ObjectTile labeled R.string.structure_adjustment_layer with icon PanelIcons.Effects calling state.addAdjustmentLayer().

------------------------------------------------------------------------
3. CHANGED - Disabled In-App Auto-Updater & Install Permissions
------------------------------------------------------------------------
File: shared/kotlin/app/absentmotion/library/AppSettings.kt
- Removed mutable checkUpdatesState (previously defaulted to true).
- Removed mutable updatesAskedState (previously defaulted to false).
- Changed val checkUpdates to always return false.
- Changed val updatesAsked to always return true (stops first-run update prompt dialog).
- Changed val autoUpdateCheck to always return false (stops background app & pack update checks).
- Changed fun chooseUpdates(@Suppress("UNUSED_PARAMETER") on: Boolean) to always persist checkUpdates=false, updatesAsked=true.
- Kept Updater.online() untouched so editor checks keep working cleanly.

File: android/src/main/AndroidManifest.xml
- Removed permission: android.permission.REQUEST_INSTALL_PACKAGES.
- Removed permission: android.permission.UPDATE_PACKAGES_WITHOUT_USER_ACTION.

------------------------------------------------------------------------
4. REMOVED - Unused Non-Android Folders & Workflows (Zero References)
------------------------------------------------------------------------
Verified via search across android/, shared/, Gradle files, and tools/check.sh before deleting:
- Removed folder: ios/ (0.87 MB)
- Removed folder: macos/ (0.20 MB)
- Removed folder: linux/ (0.07 MB)
- Removed folder: windows/ (0.36 MB)
- Removed file: .github/workflows/pages.yml
- Removed file: .github/workflows/windows.yml

------------------------------------------------------------------------
5. KEPT INTACT (Do NOT Remove - Required by App or CI)
------------------------------------------------------------------------
- fastlane/ : Checked by tools/check.sh line 41 (changelog file check).
- site/     : Checked by tools/check.sh line 74 (tools/site_build.py --check).
- pc/       : Checked by tools/check.sh line 87 (tools/parity_check.py & desktop compile).
- shared/   : Kotlin UI, C++ engine, SkSL shaders, fonts, assets, translations.
- android/  : Android app code, manifest, Gradle config.
- third_party/ : Skia patches, whisper.cpp, ncnn, FFamp, rnnoise, quickjs, lame.
- testdata/ : Used by unit tests in android/build.gradle.kts.
- tools/    : build_skia.sh, apk_check.py, api_floor.py, check.sh, etc.
- tracker/ & faces/ (in shared/cpp/): Video Motion/Face/Object Tracking editing tools (NOT telemetry).
- ProjectLink.kt firebasestorage.googleapis.com: Used only to import shared Alight Motion project links (NOT analytics).
- Telemetry check result: Zero analytics/telemetry SDKs found in the repo (no Firebase Analytics, Sentry, Crashlytics, Mixpanel, PostHog, Matomo, Plausible).
- LICENSE, NOTICE, THIRD_PARTY_NOTICES.md: Required Apache-2.0 legal notices.

------------------------------------------------------------------------
6. FIXED - Crash, Thread-Safety & Memory Stability (C++ Core)
------------------------------------------------------------------------
File: shared/cpp/engine.cpp
- Added member: std::mutex fSemaphoreMutex (protects fFailedSemaphores and fSpareSemaphores).
- Added member: std::mutex fDeadTextureMutex (protects fDeadTextures).
- Updated ~EngineImpl() destructor to swap fFailedSemaphores and fSpareSemaphores under fSemaphoreMutex before calling vkDestroySemaphore.
- Updated EngineImpl::deleteDeadTextures() to swap fDeadTextures into a local vector under fDeadTextureMutex before deleting textures and releasing AHardwareBuffers (prevents race conditions and deadlocks).
- Protected fDeadTextures.push_back() with std::lock_guard<std::mutex> in all 5 push sites:
  * forgetImported()
  * importFrame() stale texture eviction
  * importFrame() kImportedPerMedia oldest eviction
  * importFrame() SkImages::WrapTexture release callback
  * bufferSurface() SkSurfaces::WrapBackendTexture release callback
- Protected fSpareSemaphores pop in EngineImpl::frame() with std::lock_guard<std::mutex>.
- Protected fSpareSemaphores / fFailedSemaphores push in Graphite info.fFinishedProc async callback with std::lock_guard<std::mutex>.
- Added safe video frame cache eviction in EngineImpl::setVideoFrame(): keeps up to 16 frames per video layer, evicting the frame farthest in PTS from the newly inserted frame (uses unsigned difference to avoid integer overflow).
- Added safe optical flow cache limit in EngineImpl::flowFor(): clears video.flows when size reaches 16 entries before adding a new entry.

File: shared/cpp/jni.cpp
- Added null checks in nativeInfo() (if !engine return "").
- Added null checks in nativeAttach() (if !engine || !surface return 0).
- Added null checks in nativeDetach() (if !engine || !target return).
- Added null checks in nativeTiming() (if !engine || !target return "").
- Added null checks in nativeSetScene() (if !engine || !xml return "engine missing").
- Added null checks in nativeSetSceneFile() (if !engine || !path return "engine missing").
- Added null checks in nativeLoadEffect() (if !engine || !xml return "engine missing").
- Added null checks in nativeForgetHeld() (if !engine return).
- Added null checks in nativeMaxPictureSize() (if !engine return 0).
- Added null checks in nativeSetPicture() (if !engine || !uri return false).
- Added null checks in nativeSetVideoFrame() (if !engine || !uri || !hardwareBuffer return false).

------------------------------------------------------------------------
7. FIXED - Null Layer & Custom (user.*) Effects Support
------------------------------------------------------------------------
File: shared/kotlin/app/absentmotion/model/Effects.kt
- Updated fun Layer.addEffect(effect: XmlNode) to automatically call applyingToChildren(true) when:
  * layer.kind == "nullobj"
  * effect id is not "absent.backdrop"
  * effect does not already specify an applyToChildren attribute
- Covers ALL built-in visual effects AND custom user.* effects added via EffectBrowser, QuickEffectsPalette, Copy/Paste, or EditorActions.

File: shared/kotlin/app/absentmotion/ui/editor/panels/EffectSettings.kt
- Changed val moves check from `if (definition.isAdded) definition.addedMoves else definition.key in MovesTheLayer` to `!definition.isAdded && definition.key in MovesTheLayer`.
  * Why: Custom user.* shader effects tagged under category "move" (like dissolve/warp packs) are pixel shaders, not native Move transforms. Previously the Apply to Children switch was hidden on them.
- Changed visibility condition from `state.scene.hasChildren(layer)` to `(state.scene.hasChildren(layer) || layer.kind == "nullobj")`.
  * Why: Lets users control Apply to Children on a Null Layer even before attaching child layers.

Verified (No Change Needed - Avoided Double-Transform Bug):
- File: shared/cpp/styles.cpp (OwnAt + Effective + Shared)
  * Native MotionEffect (autoshake, oscillate, swing, spin, pulsesize, randomdisplace, randomjitter, scaleassist) already modifies the Null Layer's own transform (OwnAt), which automatically moves all child layers via Effective().
  * Keeping !MotionEffect(e.id) in Shared() prevents 2x double-transform bugs on children.
- File: shared/cpp/effects.cpp (absent.backdrop / Adjustment Layer)
  * Already snapshots GPU framebuffer below the layer (snapSpecial) and runs all built-in and custom user.* shader effects stacked after absent.backdrop.
  * Tip: For Shake/Stretch/Warp effects on an Adjustment Layer that need to pull pixels outside the edge, toggle "Effects Reach Outside" (spill) ON inside the Copy Background effect.
- Tests safety: EffectParentingTest tests shape layers (not nullobj); AddedEffectsTest tests definition.addedMoves directly (not EffectSettings.kt). Both remain intact.

------------------------------------------------------------------------
8. REVERTED & OPTIMIZED - 4GB RAM / Adreno 610 & 612 Verified Tuning
------------------------------------------------------------------------
File: shared/cpp/engine.cpp
- REVERTED previous single-target offscreen reuse (target->offscreen) in struct Target, detach(), failGpu(), and frame().
  * Why: Official Skia Graphite docs confirm SkSurfaces::AsImage() does NOT perform copy-on-write; reusing and clearing the same offscreen surface across async SyncToCpu::kNo frames can cause flickering/corrupt frames. Graphite's ResourceProvider already pools and recycles textures internally.
- Added static bool LowMemoryDevice() using existing kSmallMemoryBytes (5 GB, scene.h) and MemoryTight().
- Updated setVideoFrame() cache cap from fixed 16 to `LowMemoryDevice() ? 8u : 16u` (cuts video GPU/RAM spikes in half on 4GB phones like Realme 9i 4G and Redmi Note 7 Pro).
- Updated flowFor() cache cap from fixed 16 to `LowMemoryDevice() ? 6u : 16u`, evicting only the single entry farthest in PTS from (a, b) (using overflow-safe unsigned std::max(da, db)) instead of calling video.flows.clear(). Avoids optical flow micro-stutters during playback.

File: android/src/main/kotlin/app/absentmotion/engine/GpuCheck.kt
- Updated GlitchyAdreno regex from `Adreno\s*(?:\(TM\)\s*)?735\b` to `Adreno\s*(?:\(TM\)\s*)?(610|612|735)\b`.
  * Why: Snapdragon 680 (Adreno 610) and Snapdragon 675 (Adreno 612) have older Vulkan 1.1 drivers where Skia Graphite/Vulkan can stutter or trigger VK_ERROR_DEVICE_LOST. OpenGL ES (glFrame) is smoother and more mature on both chips, with zero extra feature loss in compat builds (Tier.kt already gates all 4 non-compat features).
  * Note: \b word boundary keeps 6100/6120/7350 unaffected; GpuCheckTest.kt remains passing.

File: shared/cpp/styles.cpp
- Updated InheritEffects() to run a zero-allocation read-only pre-check before `*out = layers;`.
  * Why: Avoids deep-copying the entire std::vector<Layer> every frame when a Null Layer has applyToChildren="true" but no child actually inherits a shared effect.

------------------------------------------------------------------------
9. ADDED - Clear Preview Cache Button (64GB Storage Cleanup)
------------------------------------------------------------------------
File: shared/kotlin/app/absentmotion/editor/PreviewCache.kt
- Added top-level fun previewCacheBytes(context: Context): Long (sums preview-cache-* temp files in context.cacheDir).
- Added top-level fun clearPreviewCache(context: Context): Long (deletes only preview-cache-* temp files in context.cacheDir and returns bytes freed; never touches projects, media, fonts, or shaders).
- Did NOT change MAX_BUDGET (keeps PreviewCacheTest.kt passing).

File: shared/res/values/strings.xml
- Added string: settings_clear_preview_cache = "Clear preview cache"
- Added string: settings_clear_preview_cache_title = "Clear preview cache?"

File: shared/kotlin/app/absentmotion/ui/home/SettingsDrawer.kt
- Added ClearPreviewCacheRow() right below PreviewCopiesRow() inside PreviewCopyRows() (shows live preview cache size, confirms via AppDialog, deletes off main thread on Dispatchers.IO, updates displayed size immediately).
- Zero duplicate settings added (GPU, Preview Quality, Lighter Preview, Proxies, Proxy Size/Limit, Delete Proxies already existed).

------------------------------------------------------------------------
10. FIXED - CI Translation Snapshot & Locale Strings (i18n_extract.py)
------------------------------------------------------------------------
Caught during full project verification loop (would have failed GitHub Actions verify job!):
File: tools/i18n_source.json
- Added 4 keys matching shared/res/values/strings.xml:
  * "model_layer_adjustment": "Adjustment Layer"
  * "settings_clear_preview_cache": "Clear preview cache"
  * "settings_clear_preview_cache_title": "Clear preview cache?"
  * "structure_adjustment_layer": "Adjustment"

Files: All 25 localized shared/res/values-*/strings.xml folders
- Appended all 4 keys (English fallback, UTF-8 without BOM) to prevent tools/i18n_extract.py check from failing with "missing translations".
- Validated XML parsing on all 25/25 localized files and JSON parsing on tools/i18n_source.json.

------------------------------------------------------------------------
11. CHANGED - Side-by-Side Package ID (-PamTest=true)
------------------------------------------------------------------------
File: .github/workflows/build.yml
- Added -PamTest=true to both ./gradlew :app:assembleCompatRelease commands.
  * Uses the repo's built-in android/build.gradle.kts testCopy configuration:
    - applicationId = "app.absentmotion.test" (installs side-by-side next to official app.absentmotion)
    - versionNameSuffix = "-test"
    - appLabel = "AbsentMotion Test"
    - FileProvider uses ${applicationId}.files automatically (no conflict).

File: tools/apk_check.py
- Updated line 146 package check from `package[1] != "app.absentmotion"` to `package[1] not in ("app.absentmotion", "app.absentmotion.test")`.
  * Keeps all other APK integrity checks (16 KB alignment, minSdk, non-debuggable, slow assets, packaging) active.

------------------------------------------------------------------------
12. BUILD V2 UPDATES (REAL-DEVICE FEEDBACK & SIGNING)
------------------------------------------------------------------------
File: shared/kotlin/app/absentmotion/library/AppSettings.kt
- Changed openGlState default from prefs.getBoolean("graphicsOpenGl", false) to prefs.getBoolean("graphicsOpenGl", true).
- Changed lighterPreview default on Android to true (weakComputer || !PlatformFeatures.desktop) in both property getter and companion helper AppSettings.lighterPreview(context).
  * Benefit: Automatically enables LOW audio resampling and 720p/1080p auto-proxies on Android while keeping export quality 100% untouched.

File: shared/kotlin/app/absentmotion/media/VideoProxies.kt
- Changed lighter auto-proxy threshold in line 383 from min(width, height) >= ProxyRules.MAX_SHORT_SIDE (1080) to min(width, height) >= 720.
  * Did NOT modify ProxyRules.needed() or ProxyRules.MAX_SHORT_SIDE so ProxyRulesTest.kt remains 100% passing.
- Kept FFamp as default media engine (true) after real-device testing showed FFamp 1-3% smoother than Standard.

File: shared/kotlin/app/absentmotion/editor/StructureActions.kt
- Added attrs["adjustment"] = "true" inside addAdjustmentLayer() (100% backward-compatible with original AbsentMotion XML).

File: shared/kotlin/app/absentmotion/ui/editor/StructureUi.kt
- Moved Adjustment ObjectTile to Row 1, Position 1 (before Camera, Light, Null).

File: shared/kotlin/app/absentmotion/ui/editor/panels/EffectsPanel.kt
- Kept Copy Background (absent.backdrop) visible at index 0 on adjustment="true" layers so users can still tap it and toggle spill (Effects Reach Outside), mask, and mix.
- Locked index 0 (locked = true): disabled delete button, swipe-to-delete, hover-delete, duplicate menu row, and reorder grip; guarded move() lambdas with (!lockFirst || (from > 0 && to > 0)) in both rail and mobile layouts.

File: shared/kotlin/app/absentmotion/ui/home/SettingsDrawer.kt
- Removed "report" and "discord" from QuickDefault (kept in QuickAll so saved preferences never break).
- Simplified AppCard() to show only AbsentMotion title + version (removed Check for updates, What's New, Auto check pill).
- Replaced Graphics Automatic/OpenGL picker with clean active backend readout ("Now using OpenGL").
- Removed UpdateSettings() switch/button rows (kept version text).

File: shared/kotlin/app/absentmotion/ui/home/SettingsPage.kt
- Removed Check for updates and What's New buttons from AppCard (updated header label to "AbsentMotion Test").
- Removed Report issue, Suggest a feature, and Join Discord from SupportCard (kept Crash logs and About).
- Removed update_check_on_open switch card from SettingsSection.Advanced.
- Cleaned up unused imports (CircularProgressIndicator, alpha, LocalUriHandler) and kept LocalContext (used by Language summary).

File: .github/workflows/build.yml
- Added V2+V3 signing step reading GitHub Secrets (SIGNING_KEY_BASE64, SIGNING_STORE_PASSWORD, SIGNING_KEY_ALIAS, SIGNING_KEY_PASSWORD).
- If GitHub Secrets are NOT set, automatically generates a temporary standard Android test keystore (androiddebugkey / android) so the APK installs directly with zero password setup. (Note: uninstall previous AbsentMotion Test before installing a build signed with a new temp key, and back up projects first.)
- Always removes temporary release.jks and signing.properties after build (if: always()).
- Runs tools/apk_check.py --any-signer when signed (keeps full apksigner V2+V3 verification across SDK 26-37, accepts our fork/test certificate instead of upstream's private release key).

File: shared/kotlin/app/absentmotion/ui/editor/panels/EffectSettings.kt
- Replaced java.util.Locale.getDefault() with java.util.Locale.ROOT on line 653 to resolve Compose lint NonObservableLocale error in CI verify job (Android + Desktop safe).

------------------------------------------------------------------------
13. BUILD V3 UPDATES (CLEAN ABOUT SCREEN & NO WHAT'S NEW POPUP)
------------------------------------------------------------------------
File: shared/kotlin/app/absentmotion/ui/home/AboutScreen.kt
- Removed "What's New" button, CurrentWhatsNew dialog call, and unused notes/whatsNew/onWhatsNew state.
- Removed DiscordButton() call from AboutPage().
- Removed "Project Home Page" (GitHub) and "Website" Link() calls and unused private fun Link() + TextDecoration import.
- Kept legally required Apache-2.0 notice text and "Open-source licences" row intact.
- Kept HOME_PAGE, UPDATE_HOME, WEBSITE constants and internal fun DiscordButton() intact so no external references break.

File: android/src/main/kotlin/app/absentmotion/MainActivity.kt
- Set whatsNew = null on startup and after onboarding instead of calling WhatsNewNotes.pending(this, settings) so the What's New / Improvements dialog never pops up.

------------------------------------------------------------------------
14. BUILD V4 UPDATES (SMALL-CLIP PLAYBACK LAG, HEAT & PROXY FIXES)
------------------------------------------------------------------------
File: android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt
- Fix #1 (Cut-boundary backward seek): Changed fallback rate from 1.0 to 0.0 in show() and trail() when sample.track.timeAt(request.timeMs, false) is null (warmed future clips), preventing leadMs from seeking past the clip start and causing an unnecessary flush()/seekTo() right at the cut.
- Fix #2 (Duplicate render stop): When publishedPts == pts && (publishedSharp || !full), only call ready() if !exact and installed[id] does not already match uri/scene/timeMs/playing, cutting redundant videoFrameReady() renders and heat.
- Fix #4 (Scrub pooling + sharp delay): Changed reconcile(request, pool = request.playing) to pool = true (trim/settle/suspendPreview/retry/close still close decoders cleanly with pool = false). Raised SHARP_AFTER_MS from 200L to 700L to avoid thrashing the unpooled full-res sharp decoder during brief pauses.
- Fix #5 (Use Proxies guard): Wrapped automatic requestBackward/request calls in if (VideoProxies.used(context)).

File: shared/kotlin/app/absentmotion/media/VideoDecoder.kt
- Fix #3 (Preview real-time hints, safe cap): Imported app.absentmotion.platform.numberOf. Added optional fallback: MediaFormat? = null parameter to configureFitting() and openDecoder().
- Only in VideoDecoder preview init (when soft == null), created a separate previewFormat copy with KEY_ROTATION = 0, requestSdr(), KEY_PRIORITY = 0, and KEY_OPERATING_RATE clamped to clip FPS in 30..60 (NOT Short.MAX_VALUE) using numberOf() so Float FPS like 29.97 never crashes.
- Kept original clean format untouched as fallback on MediaCodec.CodecException (sets KEY_PRIORITY = 1) and for reposition() non-flushable reconfigures (Android 8 / API 26 safe without MediaFormat.removeKey). FrameReader, ExportVerify, and VideoProxies callers remain unchanged.

File: shared/kotlin/app/absentmotion/media/VideoProxies.kt
- Fix #5 (Use Proxies guard): Added !used(context) check inside request() so disabling Use Proxies stops automatic background proxy encoding (manual create() still works).
- Fix #6 (Android 360p proxy default): Changed shortSide(context) default fallback to 360 on Android (kept Desktop fallback at ProxyRules.SHORT_SIDE = 540 and kept ProxyRules.SHORT_SIDE constant unchanged so ProxyRulesTest passes).

File: shared/kotlin/app/absentmotion/library/AppSettings.kt
- Fix #6 (Single source of truth): Changed proxySizeState initializer to app.absentmotion.media.VideoProxies.shortSide(context) so UI and VideoProxies share the 360p Android default.

Note: Build v4 also bundles Build v3 cleanups (AboutScreen.kt and MainActivity.kt).

------------------------------------------------------------------------
15. BUILD V4 MULTI-AGENT AUDIT FIXES
------------------------------------------------------------------------
File: shared/kotlin/app/absentmotion/media/VideoDecoder.kt
- Added baseFormat parameter to openDecoder() so decoderNames() never sees KEY_OPERATING_RATE / KEY_PRIORITY hints.
- Switched fallback to a fresh () -> MediaFormat factory so this.format is never mutated on CodecException.
- Added IllegalArgumentException and IllegalStateException catch/retry fallback in configureFitting() when fallback != null (Android 8-12 codec safety).

File: android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt
- Added openDecoderReclaimingSpares() to clear spare decoders and retry once on codecBusy() for both normal clips and sharp decoder opens.
- Cancelled sharpRest in Session.close() to release closed Session memory immediately.

File: shared/kotlin/app/absentmotion/media/VideoProxies.kt
- Guarded enqueueLocked() cancelled lambda and resume() with used(app) so turning Use Proxies OFF cancels/stops in-flight and paused auto-proxy jobs too.

File: shared/kotlin/app/absentmotion/ui/home/SettingsDrawer.kt
- Fixed ClearPreviewCacheRow to call PreviewCache.remove() on main thread before clearPreviewCache() on Dispatchers.IO (frees open file handles + in-memory cache), and replaced boolean toggling LaunchedEffect with rememberCoroutineScope().launch to avoid double scanning.

File: shared/kotlin/app/absentmotion/ui/home/SettingsPage.kt
- Replaced hardcoded "AbsentMotion Test" with context.applicationInfo.packageName.endsWith(".test") check (safe on both Android and Desktop standin ApplicationInfo).

File: shared/kotlin/app/absentmotion/ui/editor/panels/EffectsPanel.kt
- Hid visibility eye toggle when locked == true (index 0 Copy Background on Adjustment Layer) so hiding Copy Background cannot turn the layer solid white.

File: shared/cpp/engine.cpp
- Guarded else if (fGraphite) in deleteDeadTextures() to prevent null dereference if makeRecorder() fails during shutdown.
- Removed duplicate #include "include/core/SkString.h".

File: .github/workflows/build.yml
- Escaped Java .properties special characters (\, =, :, #, !, CR, LF, leading space/tab) via a single-line python3 call (no multi-line YAML indentation risk, no # comment characters) when writing signing.properties from GitHub Secrets.

Known non-CI note:
- pc/src/test/kotlin/app/absentmotion/pc/DeskChangelogTest.kt (desktop-only tests, not run by CI verify check.sh --quick) still expects removed update/report/What's New UI controls.

------------------------------------------------------------------------
16. BUILD V5 UPDATES (REMOVE IMPROVEMENTS/CHANGELOG UI & REVERT V4 REGRESSIONS)
------------------------------------------------------------------------
File: shared/kotlin/app/absentmotion/ui/home/HomeScreen.kt
- Removed the AnimatedVisibility block rendering ChangelogButton(settings) from the top bar (the document icon opening "What's new in 5.7.1 / Improvements").
- Marked unused settings parameter in private fun TopBar() with @Suppress("UNUSED_PARAMETER").

File: shared/kotlin/app/absentmotion/ui/home/DeskHome.kt
- Removed notes/changelog state, ChangelogIcon button, and CurrentWhatsNew call from DeskHeader (marked settings @Suppress("UNUSED_PARAMETER") and removed unused notes width offset).

File: shared/kotlin/app/absentmotion/ui/home/WhatsNew.kt
- Disabled CurrentWhatsNew() (immediately invokes onClose() via LaunchedEffect) and ChangelogButton() (early return) so no caller (including SettingsDrawer) can open the Improvements/What's New dialog. Kept WhatsNew/WhatsNewNotes for WhatsNewTest.kt.

File: shared/kotlin/app/absentmotion/media/VideoDecoder.kt
- Reverted Build v4 previewFormat KEY_PRIORITY = 0 / KEY_OPERATING_RATE / baseFormat / fallback changes back to upstream configureFitting(format, surface) and openDecoder(format, surface) after user reported v4 lagged worse than original on SD675/SD680.

File: android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt
- Reverted reconcile(request, pool = true) back to pool = request.playing to stop holding up to 4 live spare decoders while scrubbing on 4 GB RAM.
- Fixed activeOnly bug from v4/v5: NestedScenes.kt LayerTrack.timeAt(rootMs, false) never returns null, so activeOnly = false made both the v4 leadMs rate ?: 0.0 guard and v5 futureWarm check dead code. Switched all three calls (trail(), ready() futureWarm, show()) to activeOnly = true. In ready(), futureWarm evaluates against latest.timeMs (when same scene & playing) so if the playhead crosses onto the clip during decode, engine.videoFrameReady() still fires immediately instead of risking a missed wakeup.

File: shared/kotlin/app/absentmotion/library/AppSettings.kt
- In previewCopies setter, update useProxiesState = value when VideoProxies.USE has not been explicitly saved (fixes in-memory desync when toggling "Make proxies of large videos").

File: shared/cpp/gl_yuv.h & shared/cpp/gl_yuv.cpp
- Cached GL uniform location fFrame = glGetUniformLocation(fProgram, "frame") once in GlYuv::setUp() and replaced per-frame glGetUniformLocation call with if (fFrame >= 0) glUniform1i(fFrame, 0).

------------------------------------------------------------------------
17. BUILD V6 UPDATES (OPENGL, EFFECT CACHE & CUT-LATENCY FIXES)
------------------------------------------------------------------------
File: shared/cpp/gl_yuv.cpp
- Added glGetError() guard around glTexStorage2D(GL_TEXTURE_2D, 1, GL_RGBA8, width, height) to abort cleanly on GPU OOM (deletes target texture, destroys EGLImage, resets kTextureBinding | kVertex state, returns nullptr).
- Replaced full context->resetContext() (kALL_GrBackendState) with explicit kDirtyGlState bitmask: kRenderTarget | kTextureBinding | kView | kBlend | kVertex | kStencil | kProgram | kMisc (excludes untouched kMSAAEnable, kPixelStore, kFixedFunction).

File: shared/cpp/effects.h & shared/cpp/effects.cpp
- Added EffectRuntime::forgetHeldLayer(int64_t layerId) to erase only fHeld entries matching std::get<0>(it->first) == layerId.

File: shared/cpp/engine.cpp
- In copyFrame(), changed Ganesh SkSurfaces::RenderTarget budget from skgpu::Budgeted::kNo to skgpu::Budgeted::kYes so cropped/scaled video frames reuse Skia's scratch texture pool.
- In setPicture(), when !fPictures.count(key), call fEffects.forgetHeldLayer(layerId) if layerId != 0 instead of clearing all layers in fHeld (kept full forgetHeld() for layerId == 0).

File: android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt
- Changed reconcile(request) to return List<Session> closing instead of calling session.close() sequentially inside VideoLibrary.lock.
- In the preview request loop, launch each closing session separately with withContext(NonCancellable) { session.close(pool = request.playing) } so a cancelled scope during shutdown can never leak a pooled MediaCodec/ImageReader/HandlerThread (and one slow outgoing decoder never delays another).
- Added !closed && !holds.held to Session.close() reusable check and holds.held to parkSpareDecoder() so closing preview sessions cannot park spare decoders during export/shutdown.
- In Session.close(), guarded installed.remove(id, it) and engine.setPicture(uri, null, id) against wiping a reopened replacement session with the same (id, uri).

File: shared/kotlin/app/absentmotion/media/PreviewVideoStamp.kt
- Changed videoSamples(warm = true) lookahead limit to 2 distinct upcoming clips during forward playback (playing && step > 0) instead of stopping at firstOrNull { it.isNotEmpty() }. Kept limit = 1 when paused/backward so VideoSamplesTest assertions remain unchanged.

Note: _PATCH_FOR_GITHUB_V6.zip is cumulative (contains all Build v5 + Build v6 files for applying directly on top of Build v4 commit e4bf4f7ac).

------------------------------------------------------------------------
18. BUILD V7 UPDATES (REAL OPENGL TEXTURE POOL & V6 REGRESSION REVERTS)
------------------------------------------------------------------------
File: shared/cpp/gl_yuv.h & shared/cpp/gl_yuv.cpp
- Added GlYuv::TexPool (mutex-protected free list of up to kMaxFreeTextures = 8 GL_TEXTURE_2D objects keyed by width/height, held via std::shared_ptr so late release procs never touch a dangling this pointer).
- Replaced per-frame glGenTextures + glTexStorage2D + SkImages::AdoptTextureFrom with takeTexture(width, height) + if (target == 0) guard + SkImages::BorrowTextureFrom(..., ReturnPooledTexture, new BorrowedRelease{...}) + trimPool().
- Removed the 2 synchronous glGetError() calls added around glTexStorage2D in Build v6 (glCheckFramebufferStatus still guards FBO completeness).
- Added GlYuv::release() to set alive = false and glDeleteTextures all pooled free textures while GL context is current.

File: shared/cpp/engine.cpp
- Called fYuv.release() inside ~EngineImpl() inside if (fGanesh) right after syncGpu() and before fGanesh.reset().

File: shared/kotlin/app/absentmotion/media/PreviewVideoStamp.kt
- Reverted Build v6 forward lookahead limit = 2 back to upstream 1 (firstOrNull { it.isNotEmpty() }) to avoid concurrent MediaCodec VPU/RAM contention on 4 GB phones.

File: android/src/main/kotlin/app/absentmotion/ffamp/Ffamp.kt
- Reviewed and reverted systemDecodes(track) back to MediaCodecList(MediaCodecList.REGULAR_CODECS).findDecoderForFormat(format(track)) != null because decoderNames() bypassed audio format checks and allowed 10-bit H.264/HEVC / SW codecs to skip FFamp.

File: shared/kotlin/app/absentmotion/media/VideoProxies.kt
- Kept ProxyRules.sameFrames() validation strict, and added src/proxy frame count + maxDiffUs to the AMProxy rejection warning log for diagnosis.

------------------------------------------------------------------------
18B. BUILD V7 3-AGENT REVIEW FIXES
------------------------------------------------------------------------
File: shared/cpp/engine.cpp
- Simplified Graphite teardown in ~EngineImpl() to fRecorder.reset(); syncGpu(); deleteDeadTextures(); fGraphite.reset(); (Skia 95ee33d7 deletes backend textures directly inside deleteBackendTexture without queueing a task, avoiding an unguarded insertRecording when fGpuFailed == true).
- Guarded fYuv.release() in ~EngineImpl() and fYuv.clearPool() in EngineImpl::trim() with eglGetCurrentContext() == fContext (prevents wrong-context GL calls and frees VRAM on trim).

File: shared/cpp/gl_yuv.h & shared/cpp/gl_yuv.cpp
- Added GlYuv::clearPool() (deletes free pooled textures while keeping alive = true).
- Added if (target == 0) return 0; in takeTexture() right after glGenTextures() to avoid binding/allocating texture 0 on failure.
- Updated GlYuv::release() to also delete/zero fProgram, fExternal, fFramebuffer, fPoison and reset fFrame/fMatrix/fOffset/fDriver/fState.
- Reset kTextureBinding | kVertex state if gFrameDebug.poison & 15 ran before EGL_NO_IMAGE_KHR early return.

File: android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt
- Fixed TOCTOU race in parkSpareDecoder() by re-checking closed || holds.held || generation != engine.generation inside synchronized(spareLock).
- Fixed previewState() early return (if (stamp?.uri != uri) return PREVIEW_VIDEO_WAIT) so a mismatched URI with matches == true never returns PREVIEW_VIDEO_READY.
- Marked sharpRest @Volatile; fixed sharpRest?.cancel() indentation, cancelled sharpRest when request.playing == true, and skipped scheduling sharpRest inside the full-frame catch block.

File: shared/kotlin/app/absentmotion/ui/home/DeskHome.kt & WhatsNew.kt
- Removed duplicate CircleShape import in DeskHome.kt.
- Removed unreferenced ChangelogButton / ChangelogIcon stubs and unused LocalContext / HoldName imports in WhatsNew.kt.

File: android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt & engine/EngineThread.kt
- Added internal top-level constants PREVIEW_VIDEO_WAIT / PREVIEW_VIDEO_SHOWN / PREVIEW_VIDEO_READY and VideoLibrary.previewState(scene, timeMs, playing) to evaluate scene.videoSamples() once per renderNow() instead of twice (kept previewReady()/previewShown() delegating to it).
- Exposed EngineThread.isPlaying (backed by @Volatile private var playing).

File: android/src/main/kotlin/app/absentmotion/platform/AndroidPlatform.kt
- Updated SceneStillCapture to delay(300) then wait while engine.isPlaying (delay(250)) before taking PixelCopy, so playback lag spikes never trigger GPU readbacks AND paused stills still refresh after playback stops.

File: shared/kotlin/app/absentmotion/ui/editor/Preview.kt
- Changed blurSettled snapshotFlow from state.timeMs to state.playing to if (state.playing) null else state.timeMs to stop cancelling/relaunching a coroutine every frame during playback.

Note: _PATCH_FOR_GITHUB_V7.zip is cumulative (all Build v5 + v6 + v7 files; can be applied directly over e4bf4f7ac or Build v6).

------------------------------------------------------------------------
19. BUILD V8 UPDATES (GLES 3.0 glFenceSync DOUBLE-BUFFERED VIDEO UPLOAD)
------------------------------------------------------------------------
File: shared/cpp/gl_yuv.h & shared/cpp/gl_yuv.cpp
- Added GLsync fPrevFence = nullptr member plus waitFence() and queueFence() (core OpenGL ES 3.0, API 18+, safe with minSdk = 26 and -Werror=unguarded-availability).
- waitFence(): waits up to 250 ms via glClientWaitSync(GL_SYNC_FLUSH_COMMANDS_BIT, 250000000ULL), falls back to glFinish() on GL_TIMEOUT_EXPIRED, deletes fence, resets to nullptr.
- queueFence(): waits any prior fence, calls glFenceSync(GL_SYNC_GPU_COMMANDS_COMPLETE, 0), then glFlush() without stalling CPU on previous glFrame().
- Called waitFence() before glDrawArrays() inside GlYuv::convert() and deleted fPrevFence in GlYuv::release().

File: shared/cpp/engine.cpp
- In copyFrame() fast path (converted && fit == 1 && full bounds), replaced fGanesh->flushAndSubmit(GrSyncCpu::kYes) with fYuv.queueFence().
- In syncGpu() Ganesh GL path, called fYuv.waitFence() (when GL context is current) before flushAndSubmit(GrSyncCpu::kYes).

File: shared/kotlin/app/absentmotion/media/VideoDecoder.kt
- Added private var previous: DecodedFrame? = null and rotated previous?.close(); previous = current; current = image in show(), takeBehind(), and softFrame().
- Total held ImageReader frames <= 1 + 1 + behindCount < MAX_IMAGES (3) + behindCount (always 1 spare slot).
- Closed previous cleanly in drainImages() and close().

Note: _PATCH_FOR_GITHUB_V8.zip is cumulative (all Build v5 + v6 + v7 + v8 files; can be applied directly over e4bf4f7ac or Build v7).

------------------------------------------------------------------------
20. BUILD V9 UPDATES (V8 SAFETY FIXES, AUDIT LOOP & OPENGL AMPLAY LOG)
------------------------------------------------------------------------
File: android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt
- In Session.close(), extracted unpooled decoder into toClose inside decoderLock and called toClose?.close() after engine.setPicture(uri, null, id) (when sessions[id]?.uri != uri).
- Tracked detached async session.close() jobs in closingJobs and awaited them via joinClosing() in withExact(), trim(), settle(), suspendPreview(), retry(), and close() before clearing spares or cancelling scope; wrapped Session.close() teardown in try/finally.
- Guarded ready() with if (exact || stopped || obsolete() || sessions[id]?.uri != uri) return and moved installed.remove in Session.close() after worker.join().

File: shared/cpp/engine.cpp, shared/cpp/effects.h & shared/cpp/effects.cpp
- In EngineImpl::setPicture(), when !buffer && !pixels on Ganesh GL with !fGpuFailed and current context, called fYuv.waitFence() before erasing fPictures.
- Replaced forgetHeldLayer(layerId) with fEffects.forgetHeld() when a new picture arrives (and removed unused forgetHeldLayer) so stepped absent.backdrop layers above a newly loaded picture never keep stale snapshots.
- Returned nullptr from copyFrame() when this->gl() && !glCurrent; added fGpuFailed guards in copyFrame(), setPicture() (buffer || pixels), and setVideoFrame().
- Removed unused Finish::device field.

File: shared/kotlin/app/absentmotion/media/VideoDecoder.kt
- Raised MAX_IMAGES from 3 to 4; in show(), dropped oldest behind entries while previous != null && behind.size + 5 > MAX_IMAGES + behindCount so 2 free ImageReader slots remain guaranteed.
- Deferred decodedFrames() allocation until soft == null; in rescued(), closed/cleared previous, current, behind and reset currentPts/positioned/skipped before closing frames.
- Stopped retaining previous RGBA8888 buffers in softFrame().

File: shared/cpp/gl_yuv.h & shared/cpp/gl_yuv.cpp
- Added bool* isNew output parameter to GlYuv::takeTexture() and skipped redundant per-frame glCheckFramebufferStatus(GL_FRAMEBUFFER) on reused pooled GL_RGBA8 textures (still runs for newly allocated textures).
- Bounded fPool->free to kMaxFreeTextures = 6 and kMaxFreeBytes = 48 MiB via uint64_t PoolBytes() with positive-dimension checks (32-bit compat32 safe).
- Reassigned fPool = std::make_shared<TexPool>() in GlYuv::release() so it is never permanently poisoned.
- Capped glGetError() drain loop to 16 iterations.

File: android/src/main/kotlin/app/absentmotion/engine/NativeEngine.kt & EngineThread.kt
- Cached displayTiming and openGl once on NativeEngine construction (removes per-frame JNI + JSONObject allocation).
- Added primitive OpenGL playback timing accumulator (glStatsLock, glFrames, glSumMs, glMaxMs, glSlow16, glSlow33) recorded during renderNow() when playing && native.openGl, logged on Play->Pause and close() under AMPlay (upstream engine.timing() returns samples: 0 on OpenGL or Vulkan devices without VK_GOOGLE_display_timing).
- Synchronized playing reads/writes with glStatsLock and marked view @Volatile.

File: android/src/main/kotlin/app/absentmotion/platform/AndroidPlatform.kt
- Updated SceneStillCapture to use suspendCancellableCoroutine + AtomicBoolean and recycle bitmaps on cancel, failure, or non-SUCCESS.

File: shared/kotlin/app/absentmotion/ui/editor/EditorScreen.kt & Preview.kt
- Added DisposableEffect(state.engine) { onDispose { state.engine.setPlaying(false) } } in EditorScreen.kt.
- Guarded blurSettled timer in Preview.kt to exit immediately when fullMotionBlur is enabled or !blurred.

File: shared/kotlin/app/absentmotion/ui/home/DeskHome.kt & WhatsNew.kt
- Removed 6 unused imports in DeskHome.kt and 1 unused import in WhatsNew.kt.

Note: _PATCH_FOR_GITHUB_V9.zip is cumulative (all Build v5 + v6 + v7 + v8 + v9 files, 21 entries; can be applied directly over e4bf4f7ac, v6, v7, or v8).

------------------------------------------------------------------------
21. BUILD V10 UPDATES (DOUBLE-RENDER COALESCING FROM REAL ADB LOGS + AUDIT LOOP)
------------------------------------------------------------------------
Evidence (Build v7, 30 fps):
- Realme 9i 4G (PID 23206) Run 1: frames=286 renders=407 cachedShows=0 ms=9862 (1.42x)
- Realme 9i 4G (PID 23206) Run 2: frames=713 renders=1368 cachedShows=0 ms=24141 (1.92x, 56.7 renders/sec)
- Redmi Note 7 Pro (PID 24583): frames=288 renders=530 cachedShows=0 ms=9980 (1.84x, 53.1 renders/sec)

File: shared/kotlin/app/absentmotion/media/PreviewVideoStamp.kt & android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt
- Added matchesTime(scene, timeMs) on PreviewVideoStamp (kept matches() untouched for PreviewVideoStampTest).
- Updated VideoLibrary.previewState() and show() publishedPts==pts fast path to use matchesTime() so steady-state playback actually enters PREVIEW_VIDEO_SHOWN instead of matching any timeMs while playing.

File: android/src/main/kotlin/app/absentmotion/engine/EngineThread.kt
- Added staleSinceNs, staleForce, staleRender, and cancelStaleRender().
- In renderNow(), when !sceneChanged && playing && videoState == PREVIEW_VIDEO_SHOWN && !staleForce, defer rendering by up to (750L / fps).coerceIn(8L, 25L) ms (25 ms at 30 fps, 12 ms at 60 fps) so VideoLibrary.ready() can trigger a single PREVIEW_VIDEO_READY render instead of double-rendering stale + fresh frames.
- Replaced renderPosted with atomic renderKind (0/1/2 max-coalescing) and tracked pictureVersion/renderedPictureVersion/renderedSerial/renderedTarget to skip redundant videoFrameReady() renders while still updating renderedView.value when exact.
- Bumped pictureVersion on setVideoPicture, setPicture, setModel, updateAddedEffects, moshStart/moshFrame, videoTrailFrame, setEngineScene, and prepareTextTime; removed premature requestRender() in moshStart/moshFrame.
- Cancelled staleRender on PREVIEW_VIDEO_WAIT, capturing, mediaJob?.isActive, actual render, setPlaying(false) (flushing if staleSinceNs != 0L), and close().

File: android/src/main/kotlin/app/absentmotion/platform/AndroidPlatform.kt & shared/kotlin/app/absentmotion/ui/editor/Preview.kt
- SceneStillOverlay returns early when still == null || presented === mine before collectAsState().
- ColliderOverlay checks hasColliders before reading state.sampleMs.

Note: _PATCH_FOR_GITHUB_V10.zip is cumulative (all Build v5 + v6 + v7 + v8 + v9 + v10 files, 21 entries; can be applied directly over e4bf4f7ac, v6, v7, v8, or v9).

------------------------------------------------------------------------
22. BUILD V11 UPDATES (PROJECT IMPORT HANG & PROXY TOGGLE FIXES)
------------------------------------------------------------------------
File: shared/kotlin/app/absentmotion/media/VideoProxies.kt
- In request() and create(), saved app = context.applicationContext and added uri to interrupted when paused == true instead of silently dropping requests (so resume() starts queued proxies after hold()/capture finishes).

File: android/src/main/kotlin/app/absentmotion/media/VideoLibrary.kt
- Guarded proxiesFor / proxySettings latching with !VideoProxies.paused.
- Collected VideoProxies.revision.drop(1) in init (imported kotlinx.coroutines.flow.drop) to re-send latest request when a proxy finishes or settings change while paused.
File: shared/kotlin/app/absentmotion/library/Importer.kt
- Cached .xml (except DOMDocument.xml) and effects/*.json entries in Pass 1 within MaxRawXmlCache (4 MiB) and AddedEffectBundleLimit, eliminating Pass 2 full-ZIP decompression for normal .amproj / .absproj packages (falls back to Pass 2 on duplicate entry names or if limits are exceeded). Cleared caches before Pass 3 and before fromFla().
- Reused parsedRoots from the media move loop instead of calling check(scenes[i], ours) twice per scene.
- Called fonts.cachedGoogleFonts() in Importer.forApp() so offline/slow networks cannot block import with 10s connect + 10s read timeouts.

File: shared/kotlin/app/absentmotion/fonts/FontLibrary.kt
- Added @Volatile googleCache in-memory cache and marked googleListFailed @Volatile.
- Added cachedGoogleFonts() and kept zero-arg googleFonts() signature intact so FontBrowser.kt library::googleFonts compiles cleanly.

File: android/src/main/kotlin/app/absentmotion/MainActivity.kt
- Extracted post-import fetchMissing() + saveThumbnail() into finishReports; for !fromLink && !quiet, launched it asynchronously on lifecycleScope.launch(Dispatchers.IO) (skipping thumbnail capture if editor != null, posting projectsChanged++ on Dispatchers.Main, and logging errors instead of swallowing CancellationException) so import returns immediately after save without interrupting an opened editor. Kept fromLink and quiet synchronous.

File: android/src/test/kotlin/app/absentmotion/library/ImporterTest.kt
- Updated opened assertion from 4 (1 header peek + 3 ZIP passes) to 3 (1 header peek + 2 ZIP passes) after eliminating Pass 2 decompression (all other 2900/2901 unit tests passed in CI).

Note: _PATCH_FOR_GITHUB_V11.zip is cumulative (all Build v5–v11 files, 25 entries; supersedes v10 and can be applied directly over e4bf4f7ac, v6, v7, v8, v9, or v10).

------------------------------------------------------------------------
23. BUILD V12 UPDATES (LAYER MOTION BLUR TOGGLE + AUTO 2D/3D TRANSFORM)
------------------------------------------------------------------------
File: shared/kotlin/app/absentmotion/editor/StructureActions.kt
- Added Layer.hasMotionBlur, EditorState.canMotionBlur (excludes audio, light, nullobj), and EditorState.toggleMotionBlur() (lookup runs inside editSelected lambda to avoid stale indices).
- Enabling inserts absent.motionblur (gen="layerblur", tune="1" matching camera.cpp default) or unhides an existing hidden absent.motionblur; disabling removes gen="layerblur" or hides user-added absent.motionblur so custom keyframes are never lost.

File: shared/kotlin/app/absentmotion/ui/editor/EditorMenus.kt
- Added one-tap Motion Blur row (On/Off subText) in LayerMenu when state.canMotionBlur && !MultiSelect.active, reusing existing localized strings (R.string.export_motion_blur, R.string.camera_on, R.string.camera_off). Zero new i18n keys, zero extra load when Off.

File: shared/kotlin/app/absentmotion/ui/editor/LayerTools.kt
- Added is3dLayer check (model, light, camera with depthOrder, threeD=="true", or hasTilt()) so 3D layers automatically open 3D Transform (X/Y/Z + ROT X/Y/Z + 3D AxesTab) and 2D layers keep 2D Transform.
- Marked transform_enable_xyz_rotation and transform_3d_rotation menu rows checked and disabled while is3dLayer is true (still toggleable on 2D layers).

File: android/build.gradle.kts, tools/apk_check.py & shared/kotlin/app/absentmotion/ui/home/SettingsPage.kt
- Changed amTest package ID to app.absentmotion.v12, versionNameSuffix to -v12, and appLabel to AbsentMotion v12 (installs side-by-side with both app.absentmotion and app.absentmotion.test).
- Updated tools/apk_check.py line 146 to accept app.absentmotion.v12.
- Updated SettingsPage.kt appTitle check to display "AbsentMotion v12" for .v12, "AbsentMotion Test" for .test, else "AbsentMotion".

Note: _PATCH_FOR_GITHUB_V12.zip is cumulative (all Build v5–v12 files, 31 entries; supersedes v11).

------------------------------------------------------------------------
24. BUILD V13 UPDATES (3D LIGHT GIZMO + ROTO BRUSH + PANEL ADDITIONS)
------------------------------------------------------------------------
- Renamed amTest APK package ID to app.absentmotion.v13 (-v13, "AbsentMotion v13") in android/build.gradle.kts, tools/apk_check.py (retaining .v12), and SettingsPage.kt.
- AppSettings.kt: added showLightGizmos (default true), showZOn2d (default false), showPositionPresets (default true).
- Preview.kt: added preview-only LightOverlay rendering ambient/point/directional light gizmos via engine.layerMatrix(id, timeMs). Zero export/render impact.
- LightPanel.kt: added Show in preview switch, Center light reset button, and 3D shading hint (lights only shade 3D models and 3D piece effects, not flat 2D layers). Imported cameraZoom.
- MatteRefine.kt / VideoBackground.kt / AiTools.kt / AiBrowser.kt: added MAX_ROTO_TAPS = 24, backward-compatible exclude: List<Tap> in pickedParts/PartFollower/VideoBackground.run, and drag-to-brush RotoBrushPicker (All / + Keep / - Remove / Clear) in AiVideoDialog.
- LayerTools.kt: added Roto Brush and Motion Blur tiles on more page, wired AiVideoDialog(ai, state.scene), added Show Z on 2D layers & Position grid rows to TransformMenu, passed is3dLayer to MoveTransformPanel.
- MoveTransformPanel.kt: hides Z box on flat 2D layers when showZOn2d is false and Z==0 with no keyframes; added collapsible 3x3 Position Quick-Select grid (via withWorldLocation) and 1-tap Pivot shortcut button inside PositionTab.
- shared/res/values/strings.xml: added 10 English keys for light gizmo, roto brush, and transform controls.
- shared/cpp/styles.cpp (Shared line 2619) & StructureActions.kt (canMotionBlur/toggleMotionBlur): allowed absent.motionblur to inherit via applyToChildren="true" from parent/nullobj layers (child's own blur still takes precedence); enabled Motion Blur toggle on nullobj with auto applyToChildren="true".

Note: _PATCH_FOR_GITHUB_V13.zip is cumulative (all Build v5-v13 files; supersedes v12).

------------------------------------------------------------------------
25. BUILD V14 PREP (OPTION 2: 2.5D CAMERA FOLLOW + OPTION 3 STEP 1 PROBE)
------------------------------------------------------------------------
- MotionTrack.kt / TrackActions.kt / TrackEditor.kt / strings.xml:
  - Added "New Camera (2.5D)" target in Track Motion UI and allowed existing camera layers in trackTargets.
  - Added trackCamera() and inverse camera.cpp:Look() keyframe solve in Scene.withTrack() for location X/Y/Z (clamped scale 0.25..4.0) and rotation Z (no scale keyframes on camera).
  - Limit: 2.5D pan/zoom/roll follow only using existing 2D motion::Tracker, not true 3D depth parallax.
- .github/workflows/probe-3d-tracker-deps.yml:
  - Standalone manual workflow_dispatch job (build.yml untouched) that builds Eigen 3.4.0 + minimal static OpenCV 4.10.0 (core,imgproc,video,calib3d) for arm64-v8a and reports static library sizes.

Note: _PATCH_FOR_GITHUB_V13.zip stays frozen for Option 1; _PATCH_FOR_GITHUB_V14_CAMERA_FOLLOW.zip adds Option 2 + Option 3 Step 1 on top.
CI fix: Fixed MoveTransformPanel.kt:372 PanelIcon package prefix (removed wrong app.absentmotion.ui.editor. prefix); synced all 11 new string keys to all 25 non-English shared/res/values-*/strings.xml files and tools/i18n_source.json.
CI fix 2: Removed redundant .toFloat() on DrawScope size.width/size.height at AiBrowser.kt:348 (-Werror).
Audit fixes: Fixed inverted LightOverlay directional rotation sign in Preview.kt:1028 (-light.rotation to match scene.cpp/camera.cpp); added NaN/Inf guards on s.scale and turns[i] in MotionTrack.kt:275-276; fixed hasDepth false positive on Z=0 2D location keyframes in MoveTransformPanel.kt:166.
Audit fixes 2:
- TrackActions.kt: auto-set ignoreCamera="true" on the tracked video layer when creating a New Camera (2.5D) so overlays and video stay aligned instead of double-moving.
- Preview.kt (LightOverlay): evaluated animated color/intensity/falloff/tilt via light.at(time, fps) and projected the real 3D directional vector RotateZ(-placed.rot) * RotateY(-ty) * RotateX(-tx) * (0,0,-1) matching styles.cpp:264 and camera.cpp:206-207 (shows small center circle when tilt == 0 / facing Z).
- LayerTools.kt: switched Roto Brush AiTools scope to LocalEditorScope.current so panel/layout changes do not cancel running jobs; guarded Roto Brush tile with AiAction.Video.offered.
- AiBrowser.kt (RotoBrushPicker): stopped silently dropping earlier brush dots past MAX_ROTO_TAPS (24); kept only the All pill background highlighted when allOn is true while showing active brush text color.
- MoveTransformPanel.kt: compared 3x3 position grid `here` indicator against world `state.scene.place(layer, state.sampleMs)` instead of local `at[0], at[1]`.
- AiBrowser.kt (RotoBrushPicker): added Undo last dot button (reusing `R.string.draw_undo`) and live `count/24` badge on the canvas when active brush has dots.
- Preview.kt (`effectiveLightDirXy`): accumulated parent chain tilt matching `styles.cpp:264,318` + `camera.cpp:206-207`.
- MotionTrackTest.kt / MatteRefineTest.kt: added unit tests for 2.5D camera track (`trackCamera` + `withTrack`) and Roto Brush `exclude` taps.
- .gitignore: added `/*.zip` so root patch zip archives do not get committed to Git.
- Deleted stale `_PATCH_FOR_GITHUB_V14_CAMERA_FOLLOW.zip` from repo root.
- StorageSweep.kt / SettingsDrawer.kt: added optional `minAgeMs` parameter to `sweepStorage()`, added `sweepStorageNow(context)`, and added manual "Clean unused AI files" row below "Clear preview cache" (with 2 new i18n keys synced across all 25 localized `strings.xml` files and `tools/i18n_source.json`).
- Modernized UI theme & surfaces (zero extra GPU cost): refreshed `Palette.AbsentMotion` and `Palette.Dark` in `Am.kt` with sleek obsidian-slate editor surfaces, vibrant coral-orange accent, crisp light Home palette, rounded `12.dp` tool tiles with subtle `Am.Line` borders in `LayerTools.kt`, rounded `10.dp`/`12.dp` borders on `MoveTransformPanel.kt` pivot/grid controls, and polished `RotoBrushPicker` pills/frame in `AiBrowser.kt`.
- iOS-style smoothness & optimization:
  * `android/proguard-rules.pro`: removed `-dontoptimize` (kept `-dontobfuscate`) so R8 applies bytecode inlining, unboxing, and dead-code optimization for Compose/runtime speed and smaller DEX/RAM footprint (verified zero app-class reflection; only framework `AudioTrack.getLatency`).
  * `Motion.kt`: upgraded to crisp exponential deceleration curve (`0.22, 1, 0.36, 1`) and snappier timings (`FastMs = 120`, `EnterMs = 180`, `ExitMs = 125`).
  * `Preview.kt` (`LightOverlay`): hoisted `lights`, `ids`, `CachedLight` (animated color/intensity/falloff/3D dir), and `PathEffect.dashPathEffect` into `remember(...)` outside `Canvas` draw to eliminate per-frame GC allocations.
- Center Lock-On Tracker + Interactive Light Gizmo + Hindi i18n:
  * `MotionTrack.kt` / `TrackActions.kt` / `TrackEditor.kt`: added `New Camera (Center Lock)` mode (`centerLock = true`) that pins the tracked subject (or midpoint of 2 points) to screen center while moving/counter-rotating/counter-scaling the rest of the screen via `camera.cpp:Look()` (`eye = at`, `rot = o.rot + deg`, `z = zBase * sc`; keeps `ignoreCamera` OFF on the video).
  * `Preview.kt` (`LightOverlay`): added per-gizmo `44.dp` interactive touch targets for tap-to-select and drag-to-move without blocking preview gestures elsewhere.
  * `shared/res/values-hi/strings.xml`: translated all 18 fork string keys into Hindi; synced `track_center_lock` across all 26 `strings.xml` files and `tools/i18n_source.json`.
  * `MotionTrackTest.kt`: added `centerLockCameraPinsOffCenterSubjectAtScreenCenter()` test.
- Deep C++/JNI/Security/Concurrency Audit fixes:
  * `shared/cpp/gl_yuv.cpp`: moved `waitFence()` before `glBindTexture(GL_TEXTURE_EXTERNAL_OES, fExternal)` / `fTargetTexture()` so the shared external texture is never rebound while the previous async `glDrawArrays` is still sampling it.
  * `shared/cpp/jni.cpp`: added null guards for `engine`, `target`, `buffer`, `uri`, `frames`, `pts`, `mosh`, `tags`, and `params` in `interpolationParams`, `nativeInterpolateVideo`, `nativeMoshStart`, `nativeMoshFrame`, `nativeSetTrailBudget`, `nativeVideoTrail`, `nativeVideoTrailFrame`, `nativeRenderFrame`, `nativeRenderBuffer`, `nativeReleaseBuffers`, and `nativeTrim`.
  * `shared/cpp/engine.cpp`: replaced `video.frames[a]`/`[b]` with `find()` + null checks in `flowFor()` to avoid inserting null entries or null dereferencing.
  * `shared/cpp/jni.cpp`: added remaining null guards (`engine`, `target`, `name`, `uri`, `xml`, `guides`, `us`, `scene`, `data`, `text`) across all JNI entrypoints (`nativeRenderScene` through `nativeSetModel`).
  * `android/src/main/AndroidManifest.xml`: unregistered dead auto-updater components (`UpdateReceiver`, `UpdatedReceiver`, `UpdateService`) to eliminate unused `MY_PACKAGE_REPLACED` wakeup and shrink attack surface.
  * Verified `android/src/compat/res/xml/backup_rules.xml` already matches `data_extraction_rules.xml` excludes.

------------------------------------------------------------------------
26. DOCUMENTATION UPDATED
------------------------------------------------------------------------
- README.md : Updated "Alight_Motion_Stable Fork Changelog & Roadmap" with Build v13 updates.
- readme2.txt : Updated this detailed line-by-line change log file (including Build v14 prep and Audit fixes 2).

------------------------------------------------------------------------
27. NEXT PLANNED STEPS
------------------------------------------------------------------------
- Upload/push this repository to GitHub as Alight_Motion_Stable (remember to check/fork FFamp submodule!).
- Run GitHub Actions workflow: build (compat-apk + verify).
- Download compat release APK artifact and test on Realme 9i 4G & Redmi Note 7 Pro:
  1. Cold start 3 times (confirm OpenGL ES starts cleanly, no crash).
  2. Heavy project (10+ layers, 1080p video, multiple effects) playback 5 minutes.
  3. Add -> Object / Asset -> Adjustment Layer with Blur/Color/Custom effects.
  4. Null Layer with child layers + built-in and custom user.* effects (confirm Apply to Children is auto-ON and visible).
  5. Timeline scroll/zoom/split for 2 minutes.
  6. Background app 30 seconds -> reopen (GPU recovery check).
  7. Export short 1080p 30fps video and verify audio/video sync.
========================================================================

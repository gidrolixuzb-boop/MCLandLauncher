# MCLand Launcher

Original Android Minecraft Java Edition launcher built with **Kotlin + Jetpack Compose** in an aggressive **CM Client Red & Black** landscape aesthetic.

## Key Architecture Rules
- **Zero External Redirection:** Clicking **PLAY** launches directly into the internal, isolated `:game` process activity (`com.mcland.launcher.game.MinecraftGameActivity`). No external launcher app (Zalith, Pojav, etc.) is referenced or invoked.
- **Auto-Optimize for 60 FPS (ON by default):** Automatically detects RAM, CPU cores, SoC, GPU family, and Vulkan support via `HardwareDetector` and configures optimal RAM allocation, resolution scale, renderer backend (`Holy GL4ES` / `Zink` / `ANGLE` / `Vulkan`), and JVM GC flags (`G1GC` / `ZGC` / `Serial`).
- **Self-Contained Engine Layout:** Embedded OpenJDK (`Java 8`, `Java 17`, `Java 21`) & LWJGL3 native pack manager (`EmbeddedRuntimeManager`), JNI bridge contract (`NativeEngineBridge`), and optional NDK C++ bridge (`/native`).

## Screens Included
1. **Home Hub** — 3D stealth-red Minecraft character showcase (drag to rotate), player badge, floating 6-icon dock, live telemetry pills, version selector dropdown, glowing **PLAY** button.
2. **Versions & Downloads** — Filter chips (`Release`, `Snapshot`, `OptiFine / Sodium`, `Forge / Fabric`, `Old Versions`), search bar, live inline progress bars.
3. **Performance & Auto-Tune** — One-tap **Auto-Optimize for 60 FPS** (ON by default), renderer selector, RAM slider, resolution scale slider, JVM GC preview, touch/KBM toggles.
4. **Mods & Resource Packs** — Instant ON/OFF toggle cards for optimization mods.
5. **Embedded Engine / Runtime Extraction** — Split-screen OpenJDK 8/17/21 + LWJGL3 checklist, live monospace log console, glowing linear progress bar.
6. **Settings & Google Drive Mirror** — Microsoft/Offline profile switcher, Google Drive manifest URL checker, utility shortcuts.
7. **Visual Touch Control Editor** — Drag-to-move buttons, resize & opacity sliders, snap-to-grid, preset profiles (`PvP Claw`, `Standard`), auto-hide when external keyboard/mouse is active.
8. **Crash & JVM Log Viewer** — Level filters, live search, automated crash diagnosis hints, stack trace highlighting, copy-all, clear.
9. **In-Game `MinecraftGameActivity`** — Fullscreen `GLSurfaceView` + live FPS/frame-time telemetry + customizable touch HUD + raw external keyboard & mouse dispatch.

## GitHub Actions CI (`.github/workflows/build-apk.yml`)
- Runs unit tests (`gradle testDebugUnitTest`)
- Compiles **Debug** (`MCLandLauncher-debug.apk`) and **Release** (`MCLandLauncher.apk`)
- Uploads APK artifacts automatically on every push/PR/dispatch
- Optional Google Drive upload via `GDRIVE_SERVICE_ACCOUNT_JSON` & `GDRIVE_FOLDER_ID` secrets (see [`drive/README.md`](drive/README.md))

## Local Build Commands
```bash
gradle testDebugUnitTest
gradle assembleDebug assembleRelease
```
Outputs:
- `app/build/outputs/apk/debug/MCLandLauncher-debug.apk`
- `app/build/outputs/apk/release/MCLandLauncher.apk`

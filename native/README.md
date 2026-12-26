# Native C/C++ Bridge (`libmcland_bridge.so`)

Optional NDK module compiled directly into `MCLandLauncher.apk` when enabling `externalNativeBuild` with Android NDK (r26+ / CMake 3.22+).

- `nativeBindSurface`: binds `MinecraftGameActivity`'s `ANativeWindow` for GL4ES/Zink/ANGLE rendering.
- `nativeStartJvm`: `dlopen`s embedded `libjvm.so` from `filesDir/runtimes/jre<8|17|21>/lib/server/libjvm.so`.
- `nativeForwardKey` / `nativeForwardPointer`: forwards touch HUD buttons and raw external keyboard/mouse input into LWJGL3/GLFW without launching any external app.

To keep Gradle builds fast and dependency-free in environments without Android NDK installed, the APK builds cleanly out of the box without enabling `externalNativeBuild` and safely checks `NativeEngineBridge.isNativeLibraryLoaded` at runtime.

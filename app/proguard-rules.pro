# Keep self-contained engine & JNI bridge classes intact
-keep class com.mcland.launcher.engine.** { *; }
-keep class com.mcland.launcher.game.** { *; }
-keepclassmembers class com.mcland.launcher.engine.NativeEngineBridge {
    native <methods>;
}

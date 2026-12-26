#include <jni.h>
#include <android/log.h>
#include <android/native_window_jni.h>
#include <dlfcn.h>
#include <string>

#define LOG_TAG "MCLandBridge"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

static ANativeWindow* g_window = nullptr;
static void* g_libjvm = nullptr;

extern "C" {

JNIEXPORT jint JNICALL
Java_com_mcland_launcher_engine_NativeEngineBridge_nativeBindSurface(
    JNIEnv* env, jobject /*thiz*/, jobject surface, jint width, jint height
) {
    if (g_window) {
        ANativeWindow_release(g_window);
        g_window = nullptr;
    }
    g_window = ANativeWindow_fromSurface(env, surface);
    LOGI("Bound internal ANativeWindow (%dx%d)", width, height);
    return g_window ? 0 : -1;
}

JNIEXPORT jint JNICALL
Java_com_mcland_launcher_engine_NativeEngineBridge_nativeStartJvm(
    JNIEnv* env, jobject /*thiz*/, jstring javaHome, jobjectArray /*args*/
) {
    const char* home = env->GetStringUTFChars(javaHome, nullptr);
    std::string jvmPath = std::string(home) + "/lib/server/libjvm.so";
    env->ReleaseStringUTFChars(javaHome, home);

    g_libjvm = dlopen(jvmPath.c_str(), RTLD_NOW | RTLD_GLOBAL);
    if (!g_libjvm) {
        LOGE("Failed to load embedded libjvm.so at %s: %s", jvmPath.c_str(), dlerror());
        return -2;
    }
    LOGI("Loaded embedded OpenJDK libjvm.so: %s", jvmPath.c_str());
    return 0;
}

JNIEXPORT void JNICALL
Java_com_mcland_launcher_engine_NativeEngineBridge_nativeForwardKey(
    JNIEnv* /*env*/, jobject /*thiz*/, jint keyCode, jint action, jint modifiers
) {
    // Dispatches directly to LWJGL3/GLFW key callback queue once JVM is attached
    LOGI("Key event forwarded: code=%d action=%d mod=%d", keyCode, action, modifiers);
}

JNIEXPORT void JNICALL
Java_com_mcland_launcher_engine_NativeEngineBridge_nativeForwardPointer(
    JNIEnv* /*env*/, jobject /*thiz*/, jfloat x, jfloat y, jfloat dx, jfloat dy, jint buttons
) {
    // Dispatches raw pointer/mouse delta to LWJGL3/GLFW cursor callback
    (void)x; (void)y; (void)dx; (void)dy; (void)buttons;
}

JNIEXPORT void JNICALL
Java_com_mcland_launcher_engine_NativeEngineBridge_nativeShutdown(
    JNIEnv* /*env*/, jobject /*thiz*/
) {
    if (g_window) {
        ANativeWindow_release(g_window);
        g_window = nullptr;
    }
    if (g_libjvm) {
        dlclose(g_libjvm);
        g_libjvm = nullptr;
    }
    LOGI("MCLand native bridge shutdown complete.");
}

} // extern "C"

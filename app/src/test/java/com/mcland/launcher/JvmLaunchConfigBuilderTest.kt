package com.mcland.launcher

import com.mcland.launcher.data.GcMode
import com.mcland.launcher.data.LauncherSettings
import com.mcland.launcher.data.RendererBackend
import com.mcland.launcher.engine.JvmLaunchConfigBuilder
import org.junit.Assert.assertTrue
import org.junit.Test

class JvmLaunchConfigBuilderTest {

    @Test
    fun generatesG1gcAndGl4esFlags() {
        val settings = LauncherSettings(
            allocatedRamMb = 3072,
            renderer = RendererBackend.HOLY_GL4ES,
            gcMode = GcMode.G1GC
        )
        val flags = JvmLaunchConfigBuilder.buildJvmFlags(settings, javaMajor = 17)
        assertTrue(flags.contains("-Xmx3072M"))
        assertTrue(flags.contains("-XX:+UseG1GC"))
        assertTrue(flags.any { it.contains("libgl4es_114.so") })
    }

    @Test
    fun generatesGenerationalZgcOnJava21() {
        val settings = LauncherSettings(
            allocatedRamMb = 4096,
            renderer = RendererBackend.ZINK,
            gcMode = GcMode.ZGC
        )
        val flags = JvmLaunchConfigBuilder.buildJvmFlags(settings, javaMajor = 21)
        assertTrue(flags.contains("-XX:+UseZGC"))
        assertTrue(flags.contains("-XX:+ZGenerational"))
        val env = JvmLaunchConfigBuilder.buildEnvironmentVars(settings)
        assertTrue(env["GALLIUM_DRIVER"] == "zink")
    }
}

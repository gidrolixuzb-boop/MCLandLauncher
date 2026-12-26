package com.mcland.launcher.engine

import com.mcland.launcher.data.MinecraftVersionItem
import com.mcland.launcher.data.ModPackItem
import com.mcland.launcher.data.VersionCategory
import com.mcland.launcher.data.VersionInstallState

object VersionCatalogRepository {

    fun defaultVersions(): List<MinecraftVersionItem> = listOf(
        MinecraftVersionItem(
            id = "1.21.4",
            displayTitle = "1.21.4 • Fabric 0.16.9",
            category = VersionCategory.RELEASE,
            loaderBadge = "Fabric Ready",
            requiredJava = 21,
            sizeMb = 482,
            installState = VersionInstallState.INSTALLED
        ),
        MinecraftVersionItem(
            id = "1.21.1",
            displayTitle = "1.21.1 • Vanilla",
            category = VersionCategory.RELEASE,
            loaderBadge = "Stable Release",
            requiredJava = 21,
            sizeMb = 476,
            installState = VersionInstallState.INSTALLED
        ),
        MinecraftVersionItem(
            id = "1.21.5-rc1",
            displayTitle = "1.21.5-rc1 • Snapshot",
            category = VersionCategory.SNAPSHOT,
            loaderBadge = "Preview Build",
            requiredJava = 21,
            sizeMb = 489,
            installState = VersionInstallState.AVAILABLE
        ),
        MinecraftVersionItem(
            id = "1.20.4-sodium",
            displayTitle = "1.20.4 • Sodium 0.5.8",
            category = VersionCategory.OPTIMIZED,
            loaderBadge = "60 FPS Pack",
            requiredJava = 17,
            sizeMb = 209,
            installState = VersionInstallState.AVAILABLE
        ),
        MinecraftVersionItem(
            id = "1.19.4-forge",
            displayTitle = "1.19.4 • Forge 45.2",
            category = VersionCategory.MODDED,
            loaderBadge = "Forge Ready",
            requiredJava = 17,
            sizeMb = 458,
            installState = VersionInstallState.AVAILABLE
        ),
        MinecraftVersionItem(
            id = "1.16.5-optifine",
            displayTitle = "1.16.5 • OptiFine HD",
            category = VersionCategory.OPTIMIZED,
            loaderBadge = "OptiFine Ready",
            requiredJava = 8,
            sizeMb = 384,
            installState = VersionInstallState.AVAILABLE
        ),
        MinecraftVersionItem(
            id = "1.8.9",
            displayTitle = "1.8.9 • PvP Classic",
            category = VersionCategory.LEGACY,
            loaderBadge = "PvP Classic",
            requiredJava = 8,
            sizeMb = 182,
            installState = VersionInstallState.INSTALLED
        )
    )

    fun defaultMods(): List<ModPackItem> = listOf(
        ModPackItem("sodium", "Sodium", "0.6.5+mc1.21.4", "Performance", true, "Modern chunk rendering engine tuned for high mobile FPS."),
        ModPackItem("lithium", "Lithium", "0.14.6+mc1.21.4", "Optimization", true, "Server/tick optimization without altering vanilla mechanics."),
        ModPackItem("immediatelyfast", "ImmediatelyFast", "1.3.4", "Rendering", true, "Batches immediate-mode HUD, entity, and font draw calls."),
        ModPackItem("entityculling", "Entity Culling", "1.7.2", "FPS Boost", false, "Skips rendering hidden mobs/tile entities behind walls.")
    )
}

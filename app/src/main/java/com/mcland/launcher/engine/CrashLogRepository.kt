package com.mcland.launcher.engine

import android.content.Context
import com.mcland.launcher.data.CrashLogEntry
import com.mcland.launcher.data.CrashLogLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

class CrashLogRepository(context: Context) {
    private val logDir = File(context.filesDir, "logs").apply { mkdirs() }
    private val sessionLogFile = File(logDir, "mcland_latest.log")
    private val idCounter = AtomicLong(1L)
    private val timeFmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    private val _entries = MutableStateFlow<List<CrashLogEntry>>(emptyList())
    val entries: StateFlow<List<CrashLogEntry>> = _entries.asStateFlow()

    init {
        if (sessionLogFile.exists()) {
            loadPersistedPreview()
        } else {
            append(CrashLogLevel.INFO, "BOOT", "MCLand Launcher self-contained engine initialized.")
            append(CrashLogLevel.INFO, "ENGINE", "External launcher redirection disabled — direct MinecraftGameActivity routing active.")
        }
    }

    fun installUncaughtHandler() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            append(
                level = CrashLogLevel.FATAL,
                source = "CRASH/${thread.name}",
                message = "${throwable::class.java.simpleName}: ${throwable.message ?: "Unhandled exception"}",
                stackTrace = throwable.stackTraceToString()
            )
            previous?.uncaughtException(thread, throwable)
        }
    }

    fun append(
        level: CrashLogLevel,
        source: String,
        message: String,
        stackTrace: String? = null
    ) {
        val entry = CrashLogEntry(
            id = idCounter.getAndIncrement(),
            timestamp = timeFmt.format(Date()),
            level = level,
            source = source,
            message = message,
            stackTrace = stackTrace
        )
        val updated = (_entries.value + entry).takeLast(MAX_ENTRIES)
        _entries.value = updated
        runCatching {
            val line = buildString {
                append("[${entry.timestamp}] [${entry.level.name}] [${entry.source}] ${entry.message}\n")
                if (!stackTrace.isNullOrBlank()) {
                    append(stackTrace)
                    if (!stackTrace.endsWith("\n")) append("\n")
                }
            }
            sessionLogFile.appendText(line)
        }
    }

    fun diagnose(entries: List<CrashLogEntry>): List<String> {
        val joined = entries.joinToString("\n") { "${it.message}\n${it.stackTrace.orEmpty()}" }.lowercase()
        val hints = mutableListOf<String>()
        if (joined.contains("outofmemoryerror") || joined.contains("gc overhead")) {
            hints += "OutOfMemoryError detected — increase Allocated RAM or lower Resolution Scale to 70%."
        }
        if (joined.contains("zink") || joined.contains("vulkan") || joined.contains("vkerror")) {
            hints += "Vulkan/Zink error detected — switch Renderer Pipeline to Holy GL4ES in Performance."
        }
        if (joined.contains("unsupportedclassversionerror")) {
            hints += "Java version mismatch — ensure Java 21 is selected for Minecraft 1.20.5+ or Java 17 for 1.17–1.20.4."
        }
        if (joined.contains("libjvm.so") || joined.contains("unsatisfiedlinkerror")) {
            hints += "Native runtime library missing — run Runtime Extraction or sync packs from Google Drive."
        }
        if (hints.isEmpty() && entries.any { it.level == CrashLogLevel.ERROR || it.level == CrashLogLevel.FATAL }) {
            hints += "Review highlighted stack traces below or export the log file for debugging."
        }
        return hints
    }

    fun exportAllText(): String = _entries.value.joinToString("\n") { entry ->
        buildString {
            append("[${entry.timestamp}] [${entry.level.name}] [${entry.source}] ${entry.message}")
            if (!entry.stackTrace.isNullOrBlank()) {
                append("\n")
                append(entry.stackTrace)
            }
        }
    }

    fun clear() {
        _entries.value = emptyList()
        runCatching { sessionLogFile.writeText("") }
        append(CrashLogLevel.INFO, "LOG", "Crash log buffer cleared by user.")
    }

    private fun loadPersistedPreview() {
        runCatching {
            val lines = sessionLogFile.readLines().takeLast(60)
            lines.forEach { raw ->
                val level = when {
                    raw.contains("[FATAL]") -> CrashLogLevel.FATAL
                    raw.contains("[ERROR]") -> CrashLogLevel.ERROR
                    raw.contains("[WARN]") -> CrashLogLevel.WARN
                    else -> CrashLogLevel.INFO
                }
                _entries.value = _entries.value + CrashLogEntry(
                    id = idCounter.getAndIncrement(),
                    timestamp = timeFmt.format(Date()),
                    level = level,
                    source = "LOG",
                    message = raw.take(240)
                )
            }
        }
    }

    companion object {
        private const val MAX_ENTRIES = 500
    }
}

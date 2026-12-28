package com.piprapay.companionplus.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * In-app ring-buffer log (500 entries, newest first). Visible in Settings → Advanced options.
 * Levels: 0 = info, 1 = success, 2 = error.
 * On an uncaught crash the buffer is dumped to clipboard + a file so a report
 * survives even though the process dies.
 */
object AppLog {

    data class Entry(val time: Long, val tag: String, val message: String, val level: Int)

    private const val MAX = 500
    private val buffer = ArrayDeque<Entry>()
    private val _entries = MutableStateFlow<List<Entry>>(emptyList())
    val entries: StateFlow<List<Entry>> = _entries

    @Volatile private var appContext: Context? = null

    private val fmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())
    private val fileFmt = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.getDefault())

    /** Capture the context (for clipboard/crash dumps) without installing anything. */
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private var defaultHandler: Thread.UncaughtExceptionHandler? = null

    fun installCrashHandler() {
        defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                log("CRASH", "${throwable::class.java.simpleName}: ${throwable.message}", LEVEL_ERROR)
                dumpToDisk(throwable)
                copyToClipboard()
            } catch (_: Exception) { /* dying anyway */ }
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    fun log(tag: String, message: String, level: Int = LEVEL_INFO) {
        synchronized(buffer) {
            buffer.addFirst(Entry(System.currentTimeMillis(), tag, message, level))
            while (buffer.size > MAX) buffer.removeLast()
            _entries.value = buffer.toList()
        }
    }

    fun clear() {
        synchronized(buffer) {
            buffer.clear()
            _entries.value = emptyList()
        }
    }

    fun formatTime(entry: Entry): String = fmt.format(Date(entry.time))

    /** Full log as plain text (for the copy button). */
    fun asText(): String = synchronized(buffer) {
        buffer.toList().joinToString("\n") { entry ->
            val lvl = when (entry.level) { LEVEL_OK -> "OK  "; LEVEL_ERROR -> "ERR "; else -> "INFO" }
            "${fmt.format(Date(entry.time))} $lvl ${entry.tag}: ${entry.message}"
        }
    }

    fun copyToClipboard(): Boolean {
        val context = appContext ?: return false
        val text = asText().ifEmpty { return false }
        return try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("CompanionPlus log", text))
            true
        } catch (_: Exception) { false }
    }

    private fun dumpToDisk(throwable: Throwable) {
        val context = appContext ?: return
        val dir = File(context.filesDir, "crash").apply { mkdirs() }
        val file = File(dir, "crash-${fileFmt.format(Date())}.txt")
        file.writeText(
            buildString {
                appendLine("CompanionPlus crash ${fileFmt.format(Date())}")
                appendLine(throwable.stackTraceToString())
                appendLine("--- LOG ---")
                append(asText())
            }
        )
    }

    const val LEVEL_INFO = 0
    const val LEVEL_OK = 1
    const val LEVEL_ERROR = 2
}

package com.piprapay.companionplus.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * In-app ring-buffer log (500 entries, newest first). Visible in Settings → Advanced options.
 * Levels: 0 = info, 1 = success, 2 = error.
 */
object AppLog {

    data class Entry(val time: Long, val tag: String, val message: String, val level: Int)

    private const val MAX = 500
    private val buffer = ArrayDeque<Entry>()
    private val _entries = MutableStateFlow<List<Entry>>(emptyList())
    val entries: StateFlow<List<Entry>> = _entries

    private val fmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())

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

    const val LEVEL_INFO = 0
    const val LEVEL_OK = 1
    const val LEVEL_ERROR = 2
}

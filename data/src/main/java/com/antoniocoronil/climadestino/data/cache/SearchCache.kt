package com.antoniocoronil.climadestino.data.cache

import com.antoniocoronil.climadestino.domain.model.Location
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeMark
import kotlin.time.TimeSource

class SearchCache(
    private val timeSource: TimeSource = TimeSource.Monotonic,
    private val maxEntries: Int = DEFAULT_MAX_ENTRIES,
) {

    private data class Entry(val data: List<Location>, val timestamp: TimeMark)

    private val entries =
        LinkedHashMap<String, Entry>((maxEntries / LOAD_FACTOR).toInt() + 1, LOAD_FACTOR, true)

    private val mutex = Mutex()

    suspend fun get(key: String): List<Location>? = mutex.withLock {
        val entry = entries[key] ?: return null
        if (entry.timestamp.elapsedNow() < maxAge) {
            entry.data
        } else {
            entries.remove(key)
            null
        }
    }

    suspend fun put(key: String, data: List<Location>) = mutex.withLock {
        entries[key] = Entry(data, timeSource.markNow())
        if (entries.size > maxEntries) {
            entries.remove(entries.keys.first())
        }
    }

    private companion object {
        val maxAge = 3.minutes
        const val DEFAULT_MAX_ENTRIES = 60
        const val LOAD_FACTOR = 0.75f
    }
}

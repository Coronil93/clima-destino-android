package com.antoniocoronil.climadestino.data.cache

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/** In-memory cache with time-based expiration (TTL) and LRU eviction. Coroutine-safe via [Mutex]. */
class MemoryCache<K, V>(
    private val maxEntries: Int,
    private val maxAge: Duration = 3.minutes,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) {

    init {
        require(maxEntries > 0)
        require(maxAge.isPositive())
    }

    private data class Entry<V>(val data: V, val createdAt: TimeMark)

    private val entries =
        LinkedHashMap<K, Entry<V>>((maxEntries / LOAD_FACTOR).toInt() + 1, LOAD_FACTOR, true)

    private val mutex = Mutex()

    suspend fun get(key: K): V? = mutex.withLock {
        val entry = entries[key] ?: return null
        if (entry.createdAt.elapsedNow() < maxAge) {
            entry.data
        } else {
            entries.remove(key)
            null
        }
    }

    suspend fun put(key: K, data: V): Unit = mutex.withLock {
        entries[key] = Entry(data, timeSource.markNow())
        if (entries.size > maxEntries) {
            entries.remove(entries.keys.first())
        }
    }

    private companion object {
        const val LOAD_FACTOR = 0.75f
    }
}

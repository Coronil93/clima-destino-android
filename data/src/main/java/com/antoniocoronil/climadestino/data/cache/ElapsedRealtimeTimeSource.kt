package com.antoniocoronil.climadestino.data.cache

import android.os.SystemClock
import kotlin.time.AbstractLongTimeSource
import kotlin.time.DurationUnit

/**
 * Clock that keeps running while the device sleeps.
 * TimeSource.Monotonic pauses in deep sleep on Android, so cache entries
 * would not expire while the phone is locked.
 */
internal object ElapsedRealtimeTimeSource : AbstractLongTimeSource(DurationUnit.NANOSECONDS) {
    override fun read(): Long = SystemClock.elapsedRealtimeNanos()
}

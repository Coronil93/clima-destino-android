package com.antoniocoronil.climadestino.data.repository

import kotlin.coroutines.cancellation.CancellationException

internal inline fun <T> resultOf(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

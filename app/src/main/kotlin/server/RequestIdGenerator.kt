package com.github.frederikpietzko.app.server

import com.sun.net.httpserver.Headers
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.incrementAndFetch

@OptIn(ExperimentalAtomicApi::class)
class RequestIdGenerator {
    val prefix = (0xFFFF * Math.random().toInt()).toString(16)

    private val counter = AtomicLong(0)
    operator fun invoke(header: Headers) = "$prefix-${counter.incrementAndFetch()}"
}
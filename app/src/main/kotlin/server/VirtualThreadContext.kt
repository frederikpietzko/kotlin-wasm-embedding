package com.github.frederikpietzko.app.server

import kotlinx.coroutines.ThreadContextElement
import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext

class VirtualThreadContext(private val requestId: String) : ThreadContextElement<String>, AbstractCoroutineContextElement(Key) {
    companion object Key : CoroutineContext.Key<VirtualThreadContext>

    override fun updateThreadContext(context: CoroutineContext): String = Thread.currentThread().also { it.name = requestId }.name

    override fun restoreThreadContext(context: CoroutineContext, oldState: String) {
        Thread.currentThread().name = oldState
    }
}
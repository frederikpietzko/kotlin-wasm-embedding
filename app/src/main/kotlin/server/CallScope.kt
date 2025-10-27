package com.github.frederikpietzko.app.server

import com.sun.net.httpserver.HttpExchange
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class CallScope(
    val scope: CoroutineScope,
    val call: HttpExchange,
) : CoroutineScope by scope {

    suspend fun send(status: Int = 200) {
        withContext(scope.coroutineContext) {
            call.sendResponseHeaders(status, 0)
            call.close()
        }
    }

    suspend inline fun <reified T : Any> send(status: Int = 200, body: T) {
        withContext(scope.coroutineContext) {
            val response = Json.Default.encodeToString(body)
            val json = Json.Default.encodeToString(body)
            call.responseHeaders.add("Content-Type", "application/json; charset=utf-8")
            call.sendResponseHeaders(status, response.length.toLong())
            call.responseBody.write(json.toByteArray())
            call.close()
        }
    }
}
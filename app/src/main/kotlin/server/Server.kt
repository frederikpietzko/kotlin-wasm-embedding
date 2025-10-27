package com.github.frederikpietzko.app.server

import com.github.frederikpietzko.utils.LOOM
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.net.InetSocketAddress
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

class Server(
    private val extraContext: CoroutineContext = EmptyCoroutineContext,
    private val port: Int = 8080,
    private val server: HttpServer = HttpServer.create(InetSocketAddress(port), 0),
    private val requestScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.LOOM),
    private val requestIdGenerator: RequestIdGenerator = RequestIdGenerator(),
) {
    companion object {
        private val logger: Logger = LoggerFactory.getLogger(Server::class.java)
        operator fun invoke(block: Server.() -> Unit) = Server().apply(block)
    }

    fun start() {
        server.start()
        logger.info("Server started on :${port}")
    }

    fun route(route: String, handler: suspend CallScope.() -> Unit) {
        server.createContext(route) { exchange ->
            requestScope.launch(VirtualThreadContext(requestIdGenerator(exchange.requestHeaders)) + extraContext) {
                CallScope(this, exchange).handler()
            }
        }
    }
}
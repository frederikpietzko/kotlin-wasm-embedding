package com.github.frederikpietzko.app

import com.github.frederikpietzko.app.server.Server
import org.graalvm.polyglot.Context
import org.graalvm.polyglot.Source
import java.net.URL

fun main() {
    val file = WasmLoader().load()
    WasmExecutor().execute(file!!)
//    val server = Server {
//        route("/testing") {
//            send()
//        }
//    }
//    server.start()
}

class WasmLoader {
    fun load(): URL? =
        WasmLoader::class.java.getResource("embedding-wasm.wasm")
}

class WasmExecutor {
    fun execute(url: URL) {
        Context
            .newBuilder("wasm")
            .option("wasm.Builtins", "wasi_snapshot_preview1")
            .allowExperimentalOptions(true)
            .build()
            .use { context ->
            val mainModule = context.eval(Source.newBuilder("wasm", url).build())
            val mainInstance = mainModule.newInstance()
            val test = mainInstance.getMember("exports").getMember("test")
            println("calling test fun")
            test.execute()
        }
    }
}

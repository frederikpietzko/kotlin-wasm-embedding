package buildsrc.convention

plugins {
    kotlin("multiplatform")
}


kotlin {
    compilerOptions.freeCompilerArgs.addAll(listOf("-opt-in=kotlin.wasm.ExperimentalWasmInterop"))
    wasmWasi {
        nodejs()
        binaries.executable()
    }
}
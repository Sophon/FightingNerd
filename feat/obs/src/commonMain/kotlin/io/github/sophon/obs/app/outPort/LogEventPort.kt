package io.github.sophon.obs.app.outPort

internal interface LogEventPort {
    fun log(line: String)
}

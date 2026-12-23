package io.github.sophon.obs.app.service

import io.github.sophon.obs.app.outPort.LogEventPort

internal class FakeLogEventPort : LogEventPort {
    val loggedLineList = mutableListOf<String>()

    override fun log(line: String) {
        loggedLineList.add(line)
    }
}

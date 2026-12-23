package io.github.sophon

import io.github.sophon.app.outPort.AdminLogPort

internal class FakeAdminLogPort : AdminLogPort {
    override fun d(tag: String, throwable: Throwable?, message: () -> String): Unit = Unit
    override fun i(tag: String, throwable: Throwable?, message: () -> String): Unit = Unit
    override fun w(tag: String, throwable: Throwable?, message: () -> String): Unit = Unit
    override fun e(tag: String, throwable: Throwable?, message: () -> String): Unit = Unit
}

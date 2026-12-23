package io.github.sophon.app.outPort

internal interface AdminLogPort {
    fun d(tag: String, throwable: Throwable? = null, message: () -> String)
    fun i(tag: String, throwable: Throwable? = null, message: () -> String)
    fun w(tag: String, throwable: Throwable? = null, message: () -> String)
    fun e(tag: String, throwable: Throwable? = null, message: () -> String)
}

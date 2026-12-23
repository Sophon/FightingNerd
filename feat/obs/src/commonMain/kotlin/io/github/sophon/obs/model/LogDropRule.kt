package io.github.sophon.obs.model

fun interface LogDropRule {
    fun shouldDrop(record: LogRecord): Boolean
}

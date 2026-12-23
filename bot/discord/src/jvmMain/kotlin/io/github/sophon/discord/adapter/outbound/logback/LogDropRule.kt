package io.github.sophon.discord.adapter.outbound.logback

internal fun interface LogDropRule {
    fun shouldDrop(record: LogRecord): Boolean
}

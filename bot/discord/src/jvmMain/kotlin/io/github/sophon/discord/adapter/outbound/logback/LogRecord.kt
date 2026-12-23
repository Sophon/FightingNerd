package io.github.sophon.discord.adapter.outbound.logback

internal data class LogRecord(
    val loggerName: String,
    val message: String,
    val throwable: Throwable?,
)

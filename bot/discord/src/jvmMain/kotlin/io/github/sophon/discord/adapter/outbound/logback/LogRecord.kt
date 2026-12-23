package io.github.sophon.discord.adapter.outbound.logback

/**
 * A log line as the logging backend sees it, including logs from libraries, not only our own
 */
internal data class LogRecord(
    val loggerName: String,
    val message: String,
    val throwable: Throwable?,
)

package io.github.sophon.obs.model

/**
 * A log line as the logging backend sees it, including logs from libraries, not only our own
 */
data class LogRecord(
    val loggerName: String,
    val message: String,
    val throwable: Throwable?,
)

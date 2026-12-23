package io.github.sophon.obs.adapter.outbound.slf4j

import io.github.sophon.obs.app.model.LogLevel
import io.github.sophon.obs.app.outPort.WriteLogPort
import org.slf4j.LoggerFactory
import org.slf4j.event.Level

internal class Slf4jLogAdapter : WriteLogPort {

    override fun write(level: LogLevel, tag: String, throwable: Throwable?, message: () -> String) {
        val logger = LoggerFactory.getLogger(tag)
        val slf4jLevel = level.toSlf4j()
        if (logger.isEnabledForLevel(slf4jLevel)) {
            logger.atLevel(slf4jLevel)
                .setCause(throwable)
                .log(message())
        }
    }
}


private fun LogLevel.toSlf4j(): Level {
    val level = when (this) {
        LogLevel.DEBUG -> Level.DEBUG
        LogLevel.INFO -> Level.INFO
        LogLevel.WARN -> Level.WARN
        LogLevel.ERROR -> Level.ERROR
    }
    return level
}

package io.github.sophon.obs.adapter.outbound.logback

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.turbo.TurboFilter
import ch.qos.logback.core.spi.FilterReply
import io.github.sophon.obs.model.LogDropRule
import io.github.sophon.obs.model.LogRecord
import org.slf4j.Marker
import org.slf4j.helpers.MessageFormatter

// turbo, not an appender filter, so it covers every appender - console and Loki
internal class LogDropTurboFilter(
    private val ruleList: List<LogDropRule>,
) : TurboFilter() {

    override fun decide(
        marker: Marker?,
        logger: Logger?,
        level: Level?,
        format: String?,
        params: Array<out Any?>?,
        t: Throwable?,
    ): FilterReply {
        val record = LogRecord(
            loggerName = logger?.name.orEmpty(),
            message = format(format = format, params = params),
            throwable = t,
        )
        val isDropped = ruleList.any { rule -> rule.shouldDrop(record) }

        val reply = if (isDropped) FilterReply.DENY else FilterReply.NEUTRAL
        return reply
    }

    private fun format(format: String?, params: Array<out Any?>?): String {
        val message = if (params.isNullOrEmpty()) {
            format.orEmpty()
        } else {
            MessageFormatter.basicArrayFormat(format, params)
        }
        return message
    }
}

package io.github.sophon.botdiscord.adapter.outbound.logback

import assertk.assertThat
import assertk.assertions.isEqualTo
import ch.qos.logback.classic.Level
import ch.qos.logback.classic.LoggerContext
import ch.qos.logback.core.spi.FilterReply
import io.github.sophon.discord.adapter.outbound.logback.LogDropRule
import io.github.sophon.discord.adapter.outbound.logback.LogDropTurboFilter
import io.github.sophon.discord.adapter.outbound.logback.LogRecord
import kotlin.test.Test

internal class LogDropTurboFilterTest {
    @Test
    fun `matching log is denied`() {
        // given
        val filter = LogDropTurboFilter(listOf(LogDropRule { it.message == MESSAGE }))

        // when
        val reply = filter.decide(null, logger, Level.ERROR, MESSAGE, null, null)

        // then
        assertThat(reply).isEqualTo(FilterReply.DENY)
    }

    @Test
    fun `other log is left to the rest of the chain`() {
        // given
        val filter = LogDropTurboFilter(listOf(LogDropRule { it.message == MESSAGE }))

        // when
        val reply = filter.decide(null, logger, Level.ERROR, "Gateway resumed successfully", null, null)

        // then
        assertThat(reply).isEqualTo(FilterReply.NEUTRAL)
    }

    @Test
    fun `rule sees the logger, the formatted message and the throwable`() {
        // given
        var record: LogRecord? = null
        val rule = LogDropRule { seen ->
            record = seen
            false
        }
        val filter = LogDropTurboFilter(listOf(rule))
        val throwable = IllegalStateException("boom")
        val expected = LogRecord(loggerName = LOGGER_NAME, message = "Shard 0 closed", throwable = throwable)

        // when
        filter.decide(null, logger, Level.ERROR, "Shard {} closed", arrayOf(0), throwable)

        // then
        assertThat(record).isEqualTo(expected)
    }
}


private val logger = LoggerContext().getLogger(LOGGER_NAME)

private const val LOGGER_NAME = "dev.kord.gateway.DefaultGateway"
private const val MESSAGE = "Gateway closed"

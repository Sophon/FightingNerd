package io.github.sophon.botdiscord.adapter.outbound.logback

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import io.github.sophon.discord.adapter.outbound.logback.KordMessageSnapshotDropRule
import io.github.sophon.discord.adapter.outbound.logback.LogRecord
import kotlin.test.Test

class KordMessageSnapshotDropRuleTest {
    @Test
    fun `event payload with message snapshots is dropped`() {
        // given
        val record = LogRecord(loggerName = EVENT_LOGGER, message = SNAPSHOT_PAYLOAD, throwable = null)

        // when
        val isDropped = KordMessageSnapshotDropRule.shouldDrop(record)

        // then
        assertThat(isDropped).isTrue()
    }

    @Test
    fun `gateway snapshot decoding failure is dropped`() {
        // given
        val cause = IllegalArgumentException("Missing field")
        cause.stackTrace = arrayOf(StackTraceElement(SNAPSHOT_SERIALIZER, "deserialize", null, 0))
        val record = LogRecord(loggerName = GATEWAY_LOGGER, message = "", throwable = RuntimeException(cause))

        // when
        val isDropped = KordMessageSnapshotDropRule.shouldDrop(record)

        // then
        assertThat(isDropped).isTrue()
    }

    @Test
    fun `other gateway failure is kept`() {
        // given
        val record = LogRecord(loggerName = GATEWAY_LOGGER, message = "", throwable = IllegalStateException("Shard closed"))

        // when
        val isDropped = KordMessageSnapshotDropRule.shouldDrop(record)

        // then
        assertThat(isDropped).isFalse()
    }

    @Test
    fun `snapshot payload from another logger is kept`() {
        // given
        val record = LogRecord(loggerName = "DiscordBot", message = SNAPSHOT_PAYLOAD, throwable = null)

        // when
        val isDropped = KordMessageSnapshotDropRule.shouldDrop(record)

        // then
        assertThat(isDropped).isFalse()
    }
}


private const val EVENT_LOGGER = "dev.kord.gateway.Event"
private const val GATEWAY_LOGGER = "dev.kord.gateway.DefaultGateway"
private const val SNAPSHOT_SERIALIZER = "dev.kord.common.entity.DiscordMessageSnapshot\$\$serializer"
private const val SNAPSHOT_PAYLOAD = """{"t":"MESSAGE_CREATE","d":{"message_snapshots":[{"message":{}}]}}"""

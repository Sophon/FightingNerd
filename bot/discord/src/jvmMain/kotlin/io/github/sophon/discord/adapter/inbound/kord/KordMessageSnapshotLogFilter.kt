package io.github.sophon.discord.adapter.inbound.kord

import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.classic.spi.IThrowableProxy
import ch.qos.logback.core.filter.Filter
import ch.qos.logback.core.spi.FilterReply

/**
 * TODO: temporary - Kord message_snapshots workaround
 * Kord fails on every forwarded message and floods the logs with the payload + stack trace
 */
internal class KordMessageSnapshotLogFilter : Filter<ILoggingEvent>() {
    override fun decide(event: ILoggingEvent): FilterReply {
        val isSnapshotFailure = when (event.loggerName) {
            EVENT_LOGGER -> event.formattedMessage.orEmpty().contains(SNAPSHOT_JSON_KEY)
            GATEWAY_LOGGER -> event.throwableProxy.isSnapshotDecodingFailure()
            else -> false
        }

        val reply = if (isSnapshotFailure) FilterReply.DENY else FilterReply.NEUTRAL
        return reply
    }

    private fun IThrowableProxy?.isSnapshotDecodingFailure(): Boolean {
        val isFailure = generateSequence(this) { it.cause }.any { proxy ->
            proxy.stackTraceElementProxyArray.any { it.steAsString.contains(SNAPSHOT_SERIALIZER) }
        }
        return isFailure
    }
}


private const val EVENT_LOGGER = "dev.kord.gateway.Event"
private const val GATEWAY_LOGGER = "dev.kord.gateway.DefaultGateway"
private const val SNAPSHOT_JSON_KEY = "\"message_snapshots\""
private const val SNAPSHOT_SERIALIZER = "dev.kord.common.entity.DiscordMessageSnapshot"

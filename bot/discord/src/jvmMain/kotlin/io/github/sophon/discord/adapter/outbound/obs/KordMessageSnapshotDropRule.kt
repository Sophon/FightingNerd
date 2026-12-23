package io.github.sophon.discord.adapter.outbound.obs

import io.github.sophon.obs.model.LogDropRule
import io.github.sophon.obs.model.LogRecord

/**
 * TODO: temporary - Kord message_snapshots workaround
 * Kord fails on every forwarded message and floods the logs with the payload + stack trace
 */
internal object KordMessageSnapshotDropRule : LogDropRule {
    override fun shouldDrop(record: LogRecord): Boolean {
        val isSnapshotFailure = when (record.loggerName) {
            EVENT_LOGGER -> record.message.contains(SNAPSHOT_JSON_KEY)
            GATEWAY_LOGGER -> record.throwable.isSnapshotDecodingFailure()
            else -> false
        }
        return isSnapshotFailure
    }

    private fun Throwable?.isSnapshotDecodingFailure(): Boolean {
        val isFailure = generateSequence(this) { it.cause }.any { throwable ->
            throwable.stackTrace.any { it.className.contains(SNAPSHOT_SERIALIZER) }
        }
        return isFailure
    }
}


private const val EVENT_LOGGER = "dev.kord.gateway.Event"
private const val GATEWAY_LOGGER = "dev.kord.gateway.DefaultGateway"
private const val SNAPSHOT_JSON_KEY = "\"message_snapshots\""
private const val SNAPSHOT_SERIALIZER = "dev.kord.common.entity.DiscordMessageSnapshot"

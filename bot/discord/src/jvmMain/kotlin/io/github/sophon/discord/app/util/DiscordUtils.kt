package io.github.sophon.discord.app.util

import dev.kord.core.exception.EntityNotFoundException
import dev.kord.rest.request.KtorRequestException
import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.model.Source

internal suspend fun kordRestCall(
    source: Source? = null,
    onForbidden: suspend (errorMessage: String?) -> Unit = {},
    block: suspend () -> Unit,
) {
    val prefix = source?.serverName
        ?.takeIf { it.isNotBlank() }
        ?: "(Unknown server)"
    try {
        block()
    } catch (e: KtorRequestException) {
        when (e.status.code) {
            HTTP_FORBIDDEN -> {
                logger.warn { "⚠️ ${prefix}: Missing permissions: ${e.message}" }
                whisper(
                    prefix = prefix,
                    errorMessage = e.message,
                    onForbidden = onForbidden,
                )
            }

            HTTP_NOT_FOUND -> logger.warn { "⚠️ ${prefix}: Resource already gone (deleted message?)" }
            else -> logger.error { "💥 ${prefix}: Unexpected REST error: ${e.message}" }
        }
    } catch (_: EntityNotFoundException) {
        logger.warn { "️ ${prefix}: Initial interaction response for interaction was not found" }
    }
}

private suspend fun whisper(
    prefix: String,
    errorMessage: String?,
    onForbidden: suspend (errorMessage: String?) -> Unit,
) {
    try {
        onForbidden(errorMessage)
    } catch (e: KtorRequestException) {
        logger.warn { "⚠️ ${prefix}: Whisper failed: ${e.message}" }
    }
}


private const val HTTP_FORBIDDEN = 403
private const val HTTP_NOT_FOUND = 404
private val logger = KotlinLogging.logger {}

package io.github.sophon.wiki.app.service

import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.core.architecture.Result
import io.github.sophon.core.architecture.flatMap
import io.github.sophon.core.architecture.mapError
import io.github.sophon.core.architecture.onError
import io.github.sophon.core.architecture.onSuccess
import io.github.sophon.wiki.ConfigureWikiUseCase
import io.github.sophon.wiki.app.model.toWikiError
import io.github.sophon.wiki.app.outPort.DeleteCharacterListPort
import io.github.sophon.wiki.app.outPort.DeleteMoveListPort
import io.github.sophon.wiki.app.outPort.SaveWikiConfigPort
import io.github.sophon.wiki.model.WikiConfig
import io.github.sophon.wiki.model.WikiError
import io.github.sophon.wiki.model.wiki.Game

internal class ConfigureWikiService(
    private val saveWikiConfigPort: SaveWikiConfigPort,
    private val deleteMoveListPort: DeleteMoveListPort,
    private val deleteCharacterListPort: DeleteCharacterListPort,
) : ConfigureWikiUseCase {
    private val logger = KotlinLogging.logger {}

    override suspend fun invoke(wikiConfig: WikiConfig): EmptyResult<WikiError> {
        val disabledGameSet = (Game.entries.toSet() - wikiConfig.enabledGameSet)

        val result = saveWikiConfigPort.save(wikiConfig)
            .flatMap { deleteDataFor(disabledGameSet) }
            .onSuccess {
                val enabledGames = wikiConfig.enabledGameSet.map { it.id }
                logger.info { "${enabledGames.size}: $enabledGames" }
            }
            .onError { error ->
                logger.error { error.toString() }
            }

        return result
    }

    private suspend fun deleteDataFor(gameSet: Set<Game>): EmptyResult<WikiError> {
        val resultList = gameSet.map { game -> deleteDataFor(game) }
        val result = resultList.firstOrNull { it is Result.Error } ?: Result.Success(Unit)
        return result
    }

    private suspend fun deleteDataFor(game: Game): EmptyResult<WikiError> {
        val result = deleteMoveListPort.delete(game)
            .flatMap { deleteCharacterListPort.delete(game) }
            .mapError { error -> error.toWikiError() }
            .onSuccess {
                logger.info { "Deleted data for ${game.id}" }
            }
            .onError { error ->
                logger.warn { "Failed to delete data for ${game.id}: $error" }
            }

        return result
    }
}

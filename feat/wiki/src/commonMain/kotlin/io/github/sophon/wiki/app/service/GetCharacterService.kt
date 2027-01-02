package io.github.sophon.wiki.app.service

import io.github.sophon.core.architecture.Result
import io.github.sophon.wiki.GetCharacterUseCase
import io.github.sophon.wiki.app.outPort.GetCharacterPort
import io.github.sophon.wiki.app.outPort.LoadWikiConfigPort
import io.github.sophon.wiki.model.Character
import io.github.sophon.wiki.model.CharacterId
import io.github.sophon.wiki.model.WikiError
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

internal class GetCharacterService(
    private val loadWikiConfigPort: LoadWikiConfigPort,
    private val getCharacterPort: GetCharacterPort,
) : GetCharacterUseCase {
    override suspend fun invoke(characterId: CharacterId): Result<Character, WikiError> {
        val character = getCharacterPort.getCharacter(characterId)
        val result = if (character == null) {
            Result.Error(WikiError.UnknownCharacter(characterId.naturalId))
        } else {
            Result.Success(character)
        }
        return result
    }

    override suspend fun invoke(query: String): Result<Character, WikiError> {
        val normalizedQuery = query.lowercase()
        val enabledGameSet = loadWikiConfigPort
            .subscribe()
            .filterNotNull()
            .first()
            .enabledGameSet
        // games share characters (Jin is in T8 and TTT2), so the config order decides which one wins
        val result = enabledGameSet
            .firstNotNullOfOrNull { game -> getCharacterPort.getCharacter(game, normalizedQuery) }
            ?.let { Result.Success(it) }
            ?: Result.Error(WikiError.UnknownCharacter(query))
        return result
    }
}

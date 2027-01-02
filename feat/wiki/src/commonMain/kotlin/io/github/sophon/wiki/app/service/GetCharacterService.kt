package io.github.sophon.wiki.app.service

import io.github.sophon.core.architecture.Result
import io.github.sophon.wiki.GetCharacterUseCase
import io.github.sophon.wiki.app.outPort.GetCharacterPort
import io.github.sophon.wiki.model.Character
import io.github.sophon.wiki.model.CharacterId
import io.github.sophon.wiki.model.WikiError

internal class GetCharacterService(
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
        val result = getCharacterPort.getCharacter(query.lowercase())
            ?.let { Result.Success(it) }
            ?: Result.Error(WikiError.UnknownCharacter(query))
        return result
    }
}

package io.github.sophon.discord.app.outPort

import io.github.sophon.core.architecture.Result
import io.github.sophon.discord.app.model.BotError
import io.github.sophon.discord.app.model.frameData.CharacterId
import io.github.sophon.discord.app.model.response.CharacterResponse
import io.github.sophon.wiki.model.Game

internal interface CharactersPort {
    suspend fun getCharacters(game: Game? = null): List<CharacterResponse>

    suspend fun findCharacter(characterId: CharacterId): Result<CharacterResponse, BotError>

    suspend fun findCharacter(characterQuery: String): Result<CharacterResponse, BotError>
}

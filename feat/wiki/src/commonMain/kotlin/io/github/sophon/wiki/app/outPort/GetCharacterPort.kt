package io.github.sophon.wiki.app.outPort

import io.github.sophon.wiki.model.Character
import io.github.sophon.wiki.model.CharacterId

internal interface GetCharacterPort {
    suspend fun getCharacter(characterId: CharacterId): Character?
    suspend fun getCharacter(query: String): Character?
}

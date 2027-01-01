package io.github.sophon.wiki.app.service

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.prop
import io.github.sophon.core.architecture.Result
import io.github.sophon.wiki.model.Character
import io.github.sophon.wiki.model.CharacterId
import io.github.sophon.wiki.model.WikiError
import io.github.sophon.wiki.model.Game
import io.github.sophon.wiki.app.outPort.GetCharacterPort
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

internal class GetCharacterServiceTest {
    //region by ID
    @Test
    fun `a stored character is returned`() = runTest {
        // given
        val service = getCharacterService(jin)
        val expected = Result.Success(jin)

        // when
        val result = service(jin.id)

        // then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `a missing character is an unknown character`() = runTest {
        // given
        val service = getCharacterService()
        val expected = listOf("jin")

        // when
        val result = service(jin.id)

        // then
        assertThat(result)
            .isInstanceOf(Result.Error::class)
            .prop(Result.Error<*>::error)
            .isInstanceOf(WikiError.UnknownCharacter::class)
            .transform { error -> error.inputs.toList() }
            .isEqualTo(expected)
    }
    //endregion

    //region by query
    @Test
    fun `a query matches regardless of case`() = runTest {
        // given
        val service = getCharacterService(jin)
        val expected = Result.Success(jin)

        // when
        val result = service("JIN")

        // then
        assertThat(result).isEqualTo(expected)
    }
    //endregion


    private fun getCharacterService(vararg storedCharacters: Character): GetCharacterService {
        val service = GetCharacterService(FakeGetCharacterPort(*storedCharacters))
        return service
    }
}


private val jin = Character(
    id = CharacterId(Game.Tekken8, "jin"),
    displayName = "Jin",
    remoteQueryId = "Jin",
    wikiUrl = "https://wavu.wiki/t/Jin",
)

// case-sensitive on purpose - otherwise the case test passes even if the service doesn't lowercase
private class FakeGetCharacterPort(vararg storedCharacters: Character) : GetCharacterPort {
    private val storedCharacterList = storedCharacters.toList()

    override suspend fun getCharacter(characterId: CharacterId): Character? {
        val character = storedCharacterList.firstOrNull { character -> character.id == characterId }
        return character
    }

    override suspend fun getCharacter(query: String): Character? {
        val character = storedCharacterList.firstOrNull { character ->
            val isMatch = (character.id.naturalId == query) || (query in character.aliasList)
            isMatch
        }
        return character
    }
}

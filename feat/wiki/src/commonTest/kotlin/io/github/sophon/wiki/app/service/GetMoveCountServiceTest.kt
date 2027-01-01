package io.github.sophon.wiki.app.service

import assertk.assertThat
import assertk.assertions.isEqualTo
import io.github.sophon.wiki.app.outPort.LoadMoveCountPort
import io.github.sophon.wiki.model.CharacterId
import io.github.sophon.wiki.model.Game
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

internal class GetMoveCountServiceTest {
    @Test
    fun `the stored move count of the character is returned`() = runTest {
        // given
        val service = GetMoveCountService(FakeLoadMoveCountPort(mapOf(jinId to 2, kazuyaId to 3)))
        val expected = 2

        // when
        val result = service(jinId).first()

        // then
        assertThat(result).isEqualTo(expected)
    }
}


private val jinId = CharacterId(Game.Tekken8, "jin")

private val kazuyaId = CharacterId(Game.Tekken8, "kazuya")

private class FakeLoadMoveCountPort(private val countByCharacter: Map<CharacterId, Int>) : LoadMoveCountPort {
    override fun subscribeToCount(characterId: CharacterId): Flow<Int> = flowOf(countByCharacter.getValue(characterId))
}

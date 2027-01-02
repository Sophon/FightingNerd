package io.github.sophon.fightingnerd.app.service

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import io.github.sophon.fightingnerd.app.model.game.Game
import io.github.sophon.fightingnerd.app.model.Wiki
import io.github.sophon.fightingnerd.app.outPort.MoveCountPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

internal class CheckCharacterHasMovesServiceTest {
    private val tekken8 = Game(
        id = "Tekken_8",
        displayName = "Tekken 8",
        iconUrl = "https://i.imgur.com/Yl6j809.png",
        wiki = Wiki(name = "Wavu Wiki", url = "https://wavu.wiki/", iconUrl = "https://wavu.wiki/android-chrome-512x512.png"),
    )

    @Test
    fun `character without moves has no moves`() = runTest {
        // given
        val service = CheckCharacterHasMovesService(FakeMoveCountPort(moveCount = 0))
        val expected = false

        // when
        val result = service(tekken8, "jin").first()

        // then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `character with moves has moves`() = runTest {
        // given
        val service = CheckCharacterHasMovesService(FakeMoveCountPort(moveCount = 2))
        val expected = true

        // when
        val result = service(tekken8, "jin").first()

        // then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `downloaded moves are emitted`() = runTest {
        // given
        val moveCountPort = FakeMoveCountPort(moveCount = 0)
        val service = CheckCharacterHasMovesService(moveCountPort)
        val expected = true

        service(tekken8, "jin").test {
            awaitItem()

            // when
            moveCountPort.moveCount.value = 2

            // then
            assertThat(awaitItem()).isEqualTo(expected)
        }
    }

    @Test
    fun `move count changes don't re-emit`() = runTest {
        // given
        val moveCountPort = FakeMoveCountPort(moveCount = 2)
        val service = CheckCharacterHasMovesService(moveCountPort)

        service(tekken8, "jin").test {
            awaitItem()

            // when
            moveCountPort.moveCount.value = 3

            // then
            expectNoEvents()
        }
    }


    private class FakeMoveCountPort(moveCount: Int): MoveCountPort {
        val moveCount = MutableStateFlow(moveCount)

        override fun subscribeToMoveCount(gameId: String, characterId: String): Flow<Int> {
            return moveCount
        }
    }
}

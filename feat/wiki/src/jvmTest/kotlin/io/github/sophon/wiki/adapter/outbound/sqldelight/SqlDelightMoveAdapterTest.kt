package io.github.sophon.wiki.adapter.outbound.sqldelight

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import io.github.sophon.wiki.model.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

internal class SqlDelightMoveAdapterTest {
    @Test
    fun `saved moves are loaded in wiki order with their game properties`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = listOf(windHookFist, demonsPaw, midLeftPunch, spinningSidekick)

        // when
        database.save(jin, expected)

        // then
        val moveList = database.moveAdapter.subscribe(jin.id).first()
        assertThat(moveList).isEqualTo(expected)
    }

    @Test
    fun `saving another character's moves doesn't re-emit the move list`() = runTest {
        // given
        val database = TestWikiDatabase()
        database.save(jin, listOf(demonsPaw))
        database.save(asuka)

        database.moveAdapter.subscribe(jin.id).test {
            awaitItem()

            // when
            database.save(asuka, listOf(spinningSidekick))
            // real time - the reload runs on IO, which the test scheduler doesn't wait for
            withContext(Dispatchers.Default) { delay(500.milliseconds) }

            // then
            expectNoEvents()
        }
    }

    @Test
    fun `only the character's own moves are counted`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = 2

        // when
        database.save(jin, listOf(demonsPaw, midLeftPunch))
        database.save(asuka, listOf(spinningSidekick))

        // then
        val moveCount = database.moveAdapter.subscribeToCount(jin.id).first()
        assertThat(moveCount).isEqualTo(expected)
    }

    @Test
    fun `an unknown character has a move count of zero`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = 0

        // when
        val moveCount = database.moveAdapter.subscribeToCount(jin.id).first()

        // then
        assertThat(moveCount).isEqualTo(expected)
    }

    @Test
    fun `saving moves re-emits the move count`() = runTest {
        // given
        val database = TestWikiDatabase()
        database.save(jin)
        val expected = 2

        database.moveAdapter.subscribeToCount(jin.id).test {
            assertThat(awaitItem()).isEqualTo(0)

            // when
            database.save(jin, listOf(demonsPaw, midLeftPunch))

            // then
            assertThat(awaitItem()).isEqualTo(expected)
        }
    }

    @Test
    fun `a saved move is loaded by its input with aliases and game properties`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = windHookFist

        // when
        database.save(jin, listOf(demonsPaw, windHookFist, electricWindHookFist))

        // then
        val move = database.moveAdapter.get(jin.id, windHookFist.input)
        assertThat(move).isEqualTo(expected)
    }

    @Test
    fun `an unknown input loads nothing`() = runTest {
        // given
        val database = TestWikiDatabase()

        // when
        database.save(jin, listOf(demonsPaw))

        // then
        val move = database.moveAdapter.get(jin.id, windHookFist.input)
        assertThat(move).isNull()
    }

    @Test
    fun `an input is loaded only for its own character`() = runTest {
        // given
        val database = TestWikiDatabase()

        // when
        database.save(jin, listOf(demonsPaw))
        database.save(asuka)

        // then
        val move = database.moveAdapter.get(asuka.id, demonsPaw.input)
        assertThat(move).isNull()
    }

    @Test
    fun `a move missing from four saves is kept`() = runTest {
        // given
        val database = TestWikiDatabase()
        database.save(jin, listOf(midLeftPunch, spinningSidekick))
        val expected = listOf(midLeftPunch.input, spinningSidekick.input)

        // when
        repeat(4) { database.save(jin, listOf(midLeftPunch)) }

        // then
        val inputList = database.moveAdapter.subscribe(jin.id).first().map { move -> move.input }
        assertThat(inputList).isEqualTo(expected)
    }

    @Test
    fun `a move missing from five saves is deleted`() = runTest {
        // given
        val database = TestWikiDatabase()
        database.save(jin, listOf(midLeftPunch, spinningSidekick))
        val expected = listOf(midLeftPunch.input)

        // when
        repeat(5) { database.save(jin, listOf(midLeftPunch)) }

        // then
        val inputList = database.moveAdapter.subscribe(jin.id).first().map { move -> move.input }
        assertThat(inputList).isEqualTo(expected)
    }

    @Test
    fun `an input beats another move's alias`() = runTest {
        // given
        val database = TestWikiDatabase()
        val sidekickAliasingMidLeftPunch = spinningSidekick.copy(aliases = listOf("sidekick", midLeftPunch.input))
        val expected = listOf("sidekick")

        // when
        database.save(jin, listOf(sidekickAliasingMidLeftPunch, midLeftPunch))

        // then
        val loadedSidekick = database.moveAdapter.subscribe(jin.id).first()
            .single { move -> move.input == spinningSidekick.input }
        assertThat(loadedSidekick.aliases).isEqualTo(expected)
    }

    @Test
    fun `an alias shared by two moves stays with the first in wiki order`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = listOf("ewhf")

        // when
        database.save(jin, listOf(windHookFist, electricWindHookFist))

        // then
        val loadedElectric = database.moveAdapter.subscribe(jin.id).first()
            .single { move -> move.input == electricWindHookFist.input }
        assertThat(loadedElectric.aliases).isEqualTo(expected)
    }

    @Test
    fun `delete removes only that game's moves`() = runTest {
        // given
        val database = TestWikiDatabase()
        database.save(jin, listOf(demonsPaw))
        database.save(solBadguy, listOf(solFarSlash))
        val expected = listOf(solFarSlash)

        // when
        database.moveAdapter.delete(Game.Tekken8)

        // then
        val jinMoveList = database.moveAdapter.subscribe(jin.id).first()
        val solMoveList = database.moveAdapter.subscribe(solBadguy.id).first()
        assertThat(jinMoveList).isEmpty()
        assertThat(solMoveList).isEqualTo(expected)
    }

    @Test
    fun `last update is empty before the first save`() = runTest {
        // given
        val database = TestWikiDatabase()

        // when
        val lastUpdate = database.moveAdapter.subscribe(Game.Tekken8).first()

        // then
        assertThat(lastUpdate).isNull()
    }

    @Test
    fun `last update is the game's latest save`() = runTest {
        // given
        val clock = FakeClock()
        val database = TestWikiDatabase(clock)
        val expected = Instant.fromEpochMilliseconds(1_759_107_600_000)

        // when
        database.save(jin)
        clock.now = expected
        database.save(asuka)
        clock.now = (expected + 1.hours)
        database.save(solBadguy)

        // then
        val lastUpdate = database.moveAdapter.subscribe(Game.Tekken8).first()
        assertThat(lastUpdate).isEqualTo(expected)
    }
}

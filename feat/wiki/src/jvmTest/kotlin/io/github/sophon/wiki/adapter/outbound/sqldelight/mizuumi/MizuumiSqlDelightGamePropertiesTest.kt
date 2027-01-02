package io.github.sophon.wiki.adapter.outbound.sqldelight.mizuumi

import assertk.assertThat
import assertk.assertions.isEqualTo
import io.github.sophon.wiki.adapter.outbound.sqldelight.TestWikiDatabase
import io.github.sophon.wiki.model.Game
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

internal class MizuumiSqlDelightGamePropertiesTest {
    @Test
    fun `MBTL move properties are loaded back`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = listOf(arcueidStandingA)

        // when
        database.save(arcueid, expected)

        // then
        val moveList = database.moveAdapter.subscribe(arcueid.id).first()
        assertThat(moveList).isEqualTo(expected)
    }

    @Test
    fun `UNI2 character properties are loaded back`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = listOf(hyde)

        // when
        database.save(hyde)

        // then
        val characterList = database.characterAdapter.subscribe(Game.Uni2).first()
        assertThat(characterList).isEqualTo(expected)
    }

    @Test
    fun `UNI2 character properties are loaded by ID`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = hyde

        // when
        database.save(hyde)

        // then
        val character = database.characterAdapter.getCharacter(hyde.id)
        assertThat(character).isEqualTo(expected)
    }

    @Test
    fun `UNI2 move properties are loaded back`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = listOf(hydeStandingA)

        // when
        database.save(hyde, expected)

        // then
        val moveList = database.moveAdapter.subscribe(hyde.id).first()
        assertThat(moveList).isEqualTo(expected)
    }

    @Test
    fun `VSAV move properties are loaded back`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = listOf(morriganStandingJab)

        // when
        database.save(morrigan, expected)

        // then
        val moveList = database.moveAdapter.subscribe(morrigan.id).first()
        assertThat(moveList).isEqualTo(expected)
    }

    @Test
    fun `move properties are loaded by input in every game`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = listOf(arcueidStandingA, hydeStandingA, morriganStandingJab)

        // when
        database.save(arcueid, listOf(arcueidStandingA))
        database.save(hyde, listOf(hydeStandingA))
        database.save(morrigan, listOf(morriganStandingJab))

        // then
        val moveList = listOf(
            database.moveAdapter.get(arcueid.id, arcueidStandingA.input),
            database.moveAdapter.get(hyde.id, hydeStandingA.input),
            database.moveAdapter.get(morrigan.id, morriganStandingJab.input),
        )
        assertThat(moveList).isEqualTo(expected)
    }
}

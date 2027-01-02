package io.github.sophon.wiki.adapter.outbound.sqldelight.dragDown

import assertk.assertThat
import assertk.assertions.isEqualTo
import io.github.sophon.wiki.adapter.outbound.sqldelight.TestWikiDatabase
import io.github.sophon.wiki.model.Game
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

internal class DragDownSqlDelightGamePropertiesTest {
    @Test
    fun `RoA2 character properties are loaded back`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = listOf(clairen)

        // when
        database.save(clairen)

        // then
        val characterList = database.characterAdapter.subscribe(Game.ROA2).first()
        assertThat(characterList).isEqualTo(expected)
    }

    @Test
    fun `RoA2 character properties are loaded by ID`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = clairen

        // when
        database.save(clairen)

        // then
        val character = database.characterAdapter.getCharacter(clairen.id)
        assertThat(character).isEqualTo(expected)
    }

    @Test
    fun `RoA2 move properties are loaded back`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = listOf(clairenJab)

        // when
        database.save(clairen, expected)

        // then
        val moveList = database.moveAdapter.subscribe(clairen.id).first()
        assertThat(moveList).isEqualTo(expected)
    }

    @Test
    fun `RoA2 move properties are loaded by input`() = runTest {
        // given
        val database = TestWikiDatabase()
        val expected = clairenJab

        // when
        database.save(clairen, listOf(clairenJab))

        // then
        val move = database.moveAdapter.get(clairen.id, clairenJab.input)
        assertThat(move).isEqualTo(expected)
    }
}

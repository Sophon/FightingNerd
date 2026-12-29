package io.github.sophon.wiki.adapter.outbound.ktor.dreamCancel

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import io.github.sophon.wiki.model.Move
import io.github.sophon.wiki.model.Game
import kotlin.test.Test

class DreamCancelMoveRemoteMapperTest {

    @Test
    fun `wiki url is the game url and the chara page`() {
        //given
        val dto = DreamCancelMoveSource.aurora
        val expected = "https://dreamcancel.com/wiki/The_King_of_Fighters_XV/B.Jenet"

        //when
        val result = dto.toMove()

        //then
        assertThat(result.urls.wikiUrl).isEqualTo(expected)
    }

    //region input
    @Test
    fun `input is the move ID without the character prefix`() {
        //given
        val dtoList = listOf(DreamCancelMoveSource.aurora, DreamCancelMoveSource.byeByeBoo)
        val expected = listOf("236236k", "cthrow")

        //when
        val result = dtoList.toMoveList()

        //then
        assertThat(result.map { it.input }).isEqualTo(expected)
    }

    @Test
    fun `remote ID is the move ID`() {
        //given
        val dtoList = listOf(DreamCancelMoveSource.aurora, DreamCancelMoveSource.byeByeBoo)
        val expected = listOf("bjenet_236236k", "bjenet_cthrow")

        //when
        val result = dtoList.toMoveList()

        //then
        assertThat(result.map { it.remoteId }).isEqualTo(expected)
    }

    @Test
    fun `wiki input is normalized into aliases`() {
        //given
        val dtoList = listOf(DreamCancelMoveSource.aurora, DreamCancelMoveSource.byeByeBoo)
        val expected = listOf(
            listOf("236236b/d", "236236b", "236236d"),
            listOf("cl4/6c", "cl4c", "cl6c", "cl.4c", "c.4c", "c4c", "cl.6c", "c.6c", "c6c"),
        )

        //when
        val result = dtoList.toMoveList()

        //then
        assertThat(result.map { it.aliases }).isEqualTo(expected)
    }
    //endregion

    //region throw
    @Test
    fun `detects throw from name`() {
        //given
        val dto = DreamCancelMoveSource.herculesThrow

        //when
        val result = dto.toMove(Game.COTW)

        //then
        assertThat(result.isThrow).isTrue()
    }
    //endregion
}

private fun List<MoveDto>.toResponseDto(): DreamCancelMoveListResponseDto {
    val responseDto = DreamCancelMoveListResponseDto(cargoQuery = map { Title(it) })
    return responseDto
}

private fun List<MoveDto>.toMoveList(game: Game = Game.KoFXV): List<Move> {
    val moveList = toResponseDto().toDomain(game, hitboxUrlMap = emptyMap())
    return moveList
}

private fun MoveDto.toMove(game: Game = Game.KoFXV): Move {
    val move = listOf(this).toMoveList(game).single()
    return move
}

private object DreamCancelMoveSource {
    val aurora = MoveDto(
        chara = "B.Jenet",
        moveId = "bjenet_236236k",
        name = "Aurora",
        input = "236236B/D",
        damage = "206 ([20+10*8+40]+70)",
        guard = "Mid",
        startup = "5",
        active = "7 (1) 1 (1) 1 (6) 1 (1) 1 (1) 1 (9) 1 (1) 1 (1) 1",
        recovery = "59 (27 on ground)",
        hitAdv = "HKD (43)",
        blockAdv = "-66",
        invul = "Full Body: 1 to 11 (11 Frames)",
        cancel = "advanced, climax",
        images = "XV_bjenet_236236b_ima.png",
        hitboxes = "XV_bjenet_236236k.png, XV_bjenet_236236k2.png, XV_bjenet_236236k3.png, XV_bjenet_236236k4.png",
        guardDamage = "0",
    )
    val byeByeBoo = MoveDto(
        chara = "B.Jenet",
        moveId = "bjenet_cthrow",
        name = "Bye-Bye Boo",
        idle = "",
        rank = "",
        input = "(close) 4/6C",
        images = "XV_bjenet_cthrow_ima.png",
        hitboxes = "XV_bjenet_cthrow.png",
        damage = "100 (50+50)",
        guard = "N/A",
        cancel = "",
        startup = "1",
        active = "1",
        recovery = "0",
        hitAdv = "HKD (52)",
        blockAdv = "Unblockable",
        invul = "",
        guardDamage = "0",
    )
    val herculesThrow = MoveDto(
        chara = "Tizoc",
        moveId = "tizoc_236AC",
        name = "Hercules Throw",
        idle = "",
        rank = "",
        input = "236AC",
        images = "COTW_Tizoc_236A.png",
        hitboxes = "",
        damage = "60",
        guard = "Unblockable",
        cancel = "rev",
        startup = "7",
        active = "2",
        recovery = "36",
        hitAdv = "HKD (+103 ~ +111 : Opponent in the corner)",
        blockAdv = "",
        invul = "",
        guardDamage = "",
    )
}

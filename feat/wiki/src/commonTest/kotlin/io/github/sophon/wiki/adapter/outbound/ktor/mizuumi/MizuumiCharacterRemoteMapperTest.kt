package io.github.sophon.wiki.adapter.outbound.ktor.mizuumi

import assertk.assertThat
import assertk.assertions.isEqualTo
import io.github.sophon.wiki.model.Character
import io.github.sophon.wiki.model.CharacterId
import io.github.sophon.wiki.model.game.Uni2CharProperties
import io.github.sophon.wiki.model.wiki.Game
import kotlin.test.Test

class MizuumiCharacterRemoteMapperTest {
    @Test
    fun `json character uses its display name as the remote query id`() {
        //given
        val characterList = MizuumiCharacterJsonResponseDto(
            characters = listOf(
                MizuumiCharacterJsonDto(
                    id = "akiha-tohno",
                    displayName = "Akiha Tohno",
                    aliasList = listOf("akiha", "ak"),
                    images = MizuumiCharacterJsonDto.Images(
                        portrait = "https://mizuumi.wiki/images/b/ba/MBTL_akiha_icon.png",
                        full = "https://mizuumi.wiki/images/b/ba/MBTL_akiha_icon.png",
                    ),
                ),
            ),
        )
        val expected = listOf(
            Character(
                id = CharacterId(Game.MBTL, "Akiha Tohno"),
                displayName = "Akiha Tohno",
                remoteQueryId = "Akiha Tohno",
                wikiUrl = "https://mizuumi.wiki/w/Melty_Blood/MBTL/Akiha_Tohno",
                aliasList = listOf("akiha", "ak"),
                images = Character.Images(
                    portraitId = "MBTL_akiha_icon.png",
                    portrait = "https://mizuumi.wiki/images/b/ba/MBTL_akiha_icon.png",
                    full = "https://mizuumi.wiki/images/b/ba/MBTL_akiha_icon.png",
                ),
            ),
        )

        //when
        val result = characterList.toDomain(Game.MBTL)

        //then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `json character without images has no icon`() {
        //given
        val characterList = MizuumiCharacterJsonResponseDto(
            characters = listOf(
                MizuumiCharacterJsonDto(
                    id = "shiki-tohno",
                    displayName = "Shiki Tohno",
                    aliasList = listOf("shiki", "sh", "tony"),
                ),
            ),
        )

        //when
        val result = characterList.toDomain(Game.MBTL)

        //then
        assertThat(result.single().images).isEqualTo(Character.Images())
    }

    @Test
    fun `uni traits are clickable`() {
        //given
        val characterList = MizuumiCharacterListResponseDto(
            cargoquery = listOf(
                CharacterTitle(
                    title = UniCharacterDto(
                        chara = "Ogre",
                        trait = "*Ogre can set a bomb with [[Under_Night_In-Birth/UNI2/Ogre#632146X|632146X]] " +
                                "and then detonate it with [[Under_Night_In-Birth/UNI2/Ogre#22X|22X]].\n" +
                                "*The bomb will also detonate automatically after ~5 seconds.",
                        vorpalTrait = "*Force Function recovery reduced by 3 frames." +
                                "\n*[[Under_Night_In-Birth/UNI2/Ogre#22B+C|22BC]] refunds an additional 5% meter on use.",
                    ),
                ),
            ),
        )
        val expected = Uni2CharProperties(
            trait = "- Ogre can set a bomb with [632146X](https://mizuumi.wiki/w/Under_Night_In-Birth/UNI2/Ogre#632146X) " +
                    "and then detonate it with [22X](https://mizuumi.wiki/w/Under_Night_In-Birth/UNI2/Ogre#22X).\n" +
                    "- The bomb will also detonate automatically after ~5 seconds.",
            vorpalTrait = "- Force Function recovery reduced by 3 frames." +
                    "\n- [22BC](https://mizuumi.wiki/w/Under_Night_In-Birth/UNI2/Ogre#22B+C) refunds an additional 5% meter on use.",
        )

        //when
        val result = characterList.toDomain(Game.Uni2, iconUrlMap = emptyMap())

        //then
        assertThat(result.single().gameProperties).isEqualTo(expected)
    }
}

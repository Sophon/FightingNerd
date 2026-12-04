package io.github.sophon.botdiscord.app.service

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import io.github.sophon.core.architecture.Result
import io.github.sophon.discord.EMBED_BUTTON_DURATION_INF
import io.github.sophon.discord.app.model.BotError
import io.github.sophon.discord.app.model.FrameRange
import io.github.sophon.discord.app.model.GameList
import io.github.sophon.discord.app.model.discord.Command
import io.github.sophon.discord.app.model.discord.Emoji
import io.github.sophon.discord.app.model.frameData.CharacterId
import io.github.sophon.discord.app.model.frameData.MoveId
import io.github.sophon.discord.app.model.frameData.MoveType
import io.github.sophon.discord.app.model.response.BotResponse
import io.github.sophon.discord.app.model.response.ListResponse
import io.github.sophon.discord.app.model.response.MoveResponse
import io.github.sophon.discord.app.service.CharacterServiceImpl
import io.github.sophon.discord.app.service.MoveServiceImpl
import io.github.sophon.wiki.model.wiki.Game
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.seconds

class MoveServiceTest {
    @Test
    fun `move is found by its input`() = runTest {
        val expected = Result.Success(MoveSource.df1)
        val service = moveService()

        val result = service.findMove("jin df+1")

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `input of a different case is a accepted if there's match move`() = runTest {
        val service = moveService()
        val expected = Result.Success(MoveSource.df1)

        val result = service.findMove("jin DF+1")

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `held direction input is distinguished from its tapped counterpart`() = runTest {
        val expectedTapped = Result.Success(MoveSource.devilJinB14)
        val expectedHeld = Result.Success(MoveSource.devilJinHeldB14)
        val service = moveService(frameDataPort = FakeFrameDataPort(mapOf(CharacterSource.devilJinId to MoveSource.devilJinMoveList)))

        val resultTapped = service.findMove("dvj b1+4")
        val resultHeld = service.findMove("dvj B1+4")

        assertThat(resultTapped).isEqualTo(expectedTapped)
        assertThat(resultHeld).isEqualTo(expectedHeld)
    }

    @Test
    fun `move is found by its multi-word name`() = runTest {
        val expected = Result.Success(MoveSource.ewgf)
        val service = moveService()

        val result = service.findMove("jin electric wind god fist")

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `move is found by alias`() = runTest {
        val expected = Result.Success(MoveSource.ewgf)
        val service = moveService()

        val result = service.findMove("jin EWGF")

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `move is found by its normalized input`() = runTest {
        val expected = Result.Success(MoveSource.stored112)
        val service = moveService(
            frameDataPort = FakeFrameDataPort(mapOf(CharacterSource.jinId to MoveSource.storedJinMoveList)),
            normalizeMoveInputPort = FakeNormalizeMoveInputPort(mapOf("1,1,2" to "112")),
        )

        val result = service.findMove("jin 1,1,2")

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `move is found by its normalized input with spaces`() = runTest {
        val expected = Result.Success(MoveSource.reina112)
        val service = moveService(
            frameDataPort = FakeFrameDataPort(mapOf(CharacterSource.reinaId to listOf(MoveSource.reina112))),
            normalizeMoveInputPort = FakeNormalizeMoveInputPort(mapOf("1 1 2" to "112")),
        )

        val result = service.findMove("rei 1 1 2")

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `move is found by its name as typed`() = runTest {
        val expected = Result.Success(MoveSource.ewgf)
        val service = moveService(
            normalizeMoveInputPort = FakeNormalizeMoveInputPort(mapOf("electric wind god fist" to "electricwindgodfist")),
        )

        val result = service.findMove("jin electric wind god fist")

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `unknown move is an error`() = runTest {
        val service = moveService()

        val result = service.findMove("jin d+5")

        val error = (result as Result.Error).error
        assertThat(error).isInstanceOf(BotError.UnknownMove::class)
    }

    @Test
    fun `unknown character is an error`() = runTest {
        val service = moveService()

        val result = service.findMove("jni df+1")

        val error = (result as Result.Error).error
        assertThat(error).isInstanceOf(BotError.UnknownCharacter::class)
    }

    @Test
    fun `move is found for a character picked from autocomplete`() = runTest {
        val expected = Result.Success(MoveSource.df1)
        val service = moveService()

        val result = service.findMove("jin::Tekken_8 df+1")

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `autocompleted character of an unavailable game is an error`() = runTest {
        val service = moveService()

        val result = service.findMove("jin::Tekken_9 df+1")

        val error = (result as Result.Error).error
        assertThat(error).isInstanceOf(BotError.UnsupportedGame::class)
    }

    @Test
    fun `failed move load is returned`() = runTest {
        val expected = BotError.WikiError("DatabaseError(wiki.db)")
        val service = moveService(frameDataPort = FakeFrameDataPort(moveMap = emptyMap(), error = expected))

        val result = service.findMove("jin df+1")

        val error = (result as Result.Error).error
        assertThat(error).isEqualTo(expected)
    }

    @Test
    fun `moves of type are requested for the character`() = runTest {
        val expected = (CharacterSource.jinId to MoveType.HEAT)
        val getMovesOfTypePort = FakeGetMovesOfTypePort()
        val service = moveService(getMovesOfTypePort = getMovesOfTypePort)

        service.findMovesOfType(characterQuery = "jin", moveType = MoveType.HEAT)

        assertThat(getMovesOfTypePort.requestList).containsExactly(expected)
    }

    @Test
    fun `moves of type are listed with a query button each`() = runTest {
        val expected = Result.Success(
            ListResponse(
                game = Game.Tekken8,
                title = "${Emoji.TK_HEAT}JIN Heat moves",
                values = listOf("df+1", "f,n,d,df+2"),
                dataSource = wavuDataSource,
                buttonSet = queryButtonSet("df+1", "f,n,d,df+2"),
            ),
        )
        val service = moveService(getMovesOfTypePort = FakeGetMovesOfTypePort(Result.Success(listOf(MoveSource.df1, MoveSource.ewgf))))

        val result = service.findMovesOfType(characterQuery = "jin", moveType = MoveType.HEAT)

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `no moves of type have no buttons`() = runTest {
        val expected = Result.Success(
            ListResponse(
                game = Game.Tekken8,
                title = "${Emoji.TK_PC}JIN Power Crush moves",
                values = emptyList(),
                dataSource = wavuDataSource,
                buttonSet = null,
            ),
        )
        val service = moveService()

        val result = service.findMovesOfType(characterQuery = "jin", moveType = MoveType.PC)

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `moves of type for an unknown character aren't requested`() = runTest {
        val getMovesOfTypePort = FakeGetMovesOfTypePort()
        val service = moveService(getMovesOfTypePort = getMovesOfTypePort)

        service.findMovesOfType(characterQuery = "jni", moveType = MoveType.HOMING)

        assertThat(getMovesOfTypePort.requestList).isEmpty()
    }

    @Test
    fun `two bounds are sorted into a range`() = runTest {
        val expected = (CharacterSource.jinId to FrameRange(type = FrameRange.Type.ON_BLOCK, from = -12, to = -10))
        val getMovesInRangePort = FakeGetMovesInRangePort()
        val service = moveService(getMovesInRangePort = getMovesInRangePort)

        service.findMovesInRange(query = "jin -10 -12", command = Command.OnBlock)

        assertThat(getMovesInRangePort.requestList).containsExactly(expected)
    }

    @Test
    fun `one bound is an exact range`() = runTest {
        val expected = (CharacterSource.jinId to FrameRange(type = FrameRange.Type.STARTUP, from = 10, to = 10))
        val getMovesInRangePort = FakeGetMovesInRangePort()
        val service = moveService(getMovesInRangePort = getMovesInRangePort)

        service.findMovesInRange(query = "jin 10", command = Command.Startup)

        assertThat(getMovesInRangePort.requestList).containsExactly(expected)
    }

    @Test
    fun `infinite bounds are open ends`() = runTest {
        val expected = (CharacterSource.jinId to FrameRange(type = FrameRange.Type.ON_HIT, from = Int.MIN_VALUE, to = Int.MAX_VALUE))
        val getMovesInRangePort = FakeGetMovesInRangePort()
        val service = moveService(getMovesInRangePort = getMovesInRangePort)

        service.findMovesInRange(query = "jin +INF -inf", command = Command.OnHit)

        assertThat(getMovesInRangePort.requestList).containsExactly(expected)
    }

    @Test
    fun `only the first two bounds count`() = runTest {
        val expected = (CharacterSource.jinId to FrameRange(type = FrameRange.Type.ON_COUNTER, from = 5, to = 15))
        val getMovesInRangePort = FakeGetMovesInRangePort()
        val service = moveService(getMovesInRangePort = getMovesInRangePort)

        service.findMovesInRange(query = "jin 15 5 30", command = Command.OnCounter)

        assertThat(getMovesInRangePort.requestList).containsExactly(expected)
    }

    @Test
    fun `moves in range are listed once per input with a range title`() = runTest {
        val expected = Result.Success(
            ListResponse(
                game = Game.Tekken8,
                title = "Jin On Block [-INF ; -10] moves",
                values = listOf("df+1", "f,n,d,df+2"),
                dataSource = wavuDataSource,
                buttonSet = queryButtonSet("df+1", "f,n,d,df+2"),
            ),
        )
        val service = moveService(
            getMovesInRangePort = FakeGetMovesInRangePort(Result.Success(listOf(MoveSource.df1, MoveSource.df1, MoveSource.ewgf))),
        )

        val result = service.findMovesInRange(query = "jin -inf -10", command = Command.OnBlock)

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `range without a number is an invalid query`() = runTest {
        val service = moveService()

        val result = service.findMovesInRange(query = "jin fast", command = Command.Startup)

        val error = (result as Result.Error).error
        assertThat(error).isInstanceOf(BotError.InvalidQuery::class)
    }

    @Test
    fun `non-range command is an invalid command`() = runTest {
        val service = moveService()

        val result = service.findMovesInRange(query = "jin 10", command = Command.Fd)

        val error = (result as Result.Error).error
        assertThat(error).isInstanceOf(BotError.InvalidCommand::class)
    }

    @Test
    fun `character alone lists its stances with a command button each`() = runTest {
        val expected = Result.Success(
            ListResponse(
                game = Game.Tekken8,
                title = "JIN stances",
                values = listOf("ZEN", "BT"),
                dataSource = wavuDataSource,
                buttonSet = BotResponse.ButtonSet(
                    buttonList = listOf(
                        BotResponse.EmbedButton(
                            label = "1",
                            action = BotResponse.EmbedButton.Action.Command(command = Command.Stance, query = "jin ZEN"),
                        ),
                        BotResponse.EmbedButton(
                            label = "2",
                            action = BotResponse.EmbedButton.Action.Command(command = Command.Stance, query = "jin BT"),
                        ),
                    ),
                    duration = EMBED_BUTTON_DURATION_INF.seconds,
                ),
            ),
        )
        val service = moveService()

        val result = service.findStanceOrMove("jin")

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `character without stances has no buttons`() = runTest {
        val expected = Result.Success(
            ListResponse(
                game = Game.Tekken8,
                title = "JIN stances",
                values = emptyList(),
                dataSource = wavuDataSource,
                buttonSet = null,
            ),
        )
        val service = moveService(frameDataPort = FakeFrameDataPort(mapOf(CharacterSource.jinId to listOf(MoveSource.df1, MoveSource.ewgf))))

        val result = service.findStanceOrMove("jin")

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `stance lists its moves regardless of case`() = runTest {
        val expected = Result.Success(
            ListResponse(
                game = Game.Tekken8,
                title = "zen moves",
                values = listOf("ZEN.1", "ZEN.3"),
                dataSource = wavuDataSource,
                buttonSet = queryButtonSet("ZEN.1", "ZEN.3"),
            ),
        )
        val service = moveService()

        val result = service.findStanceOrMove("jin zen")

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `followups start with the prefix`() = runTest {
        val expected = Result.Success(
            ListResponse(
                game = Game.Tekken8,
                title = "Jin followups to 1 moves",
                values = listOf("1", "1,2", "1,1,2"),
                dataSource = wavuDataSource,
                buttonSet = queryButtonSet("1", "1,2", "1,1,2"),
            ),
        )
        val service = moveService()

        val result = service.findStrings("jin 1")

        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `followups start with the normalized prefix`() = runTest {
        val expected = listOf("11", "112")
        val service = moveService(
            frameDataPort = FakeFrameDataPort(mapOf(CharacterSource.jinId to MoveSource.storedJinMoveList)),
            normalizeMoveInputPort = FakeNormalizeMoveInputPort(mapOf("1,1" to "11")),
        )

        val result = service.findStrings("jin 1,1")

        val values = (result as Result.Success).data.values
        assertThat(values).isEqualTo(expected)
    }

    @Test
    fun `followups match the prefix regardless of case`() = runTest {
        val expected = listOf("ZEN.1", "ZEN.3")
        val service = moveService()

        val result = service.findStrings("jin zen")

        val values = (result as Result.Success).data.values
        assertThat(values).isEqualTo(expected)
    }

    @Test
    fun `followups include the heat-prefixed variants`() = runTest {
        val expected = listOf("f2", "f21", "H.f21")
        val service = moveService(
            frameDataPort = FakeFrameDataPort(
                mapOf(
                    CharacterSource.jinId to MoveSource.heatJinMoveList,
                ),
            ),
        )

        val result = service.findStrings("jin f2")

        val values = (result as Result.Success).data.values
        assertThat(values).isEqualTo(expected)
    }

    @Test
    fun `moves are the character's frame data`() = runTest {
        val expected = Result.Success(MoveSource.jinMoveList)
        val service = moveService()

        val result = service.getMoves(CharacterSource.jinId)

        assertThat(result).isEqualTo(expected)
    }


    private fun moveService(
        frameDataPort: FakeFrameDataPort = FakeFrameDataPort(mapOf(CharacterSource.jinId to MoveSource.jinMoveList)),
        getMovesOfTypePort: FakeGetMovesOfTypePort = FakeGetMovesOfTypePort(),
        getMovesInRangePort: FakeGetMovesInRangePort = FakeGetMovesInRangePort(),
        normalizeMoveInputPort: FakeNormalizeMoveInputPort = FakeNormalizeMoveInputPort(),
    ): MoveServiceImpl {
        val characterService = CharacterServiceImpl(
            charactersPort = FakeCharactersPort(listOf(CharacterSource.jin, CharacterSource.reina, CharacterSource.devilJin)),
            gamePort = FakeGamePort(GameList(gameList = listOf(Game.Tekken8), dataSource = wavuDataSource)),
        )
        val service = MoveServiceImpl(
            characterService = characterService,
            frameDataPort = frameDataPort,
            getMovesOfTypePort = getMovesOfTypePort,
            getMovesInRangePort = getMovesInRangePort,
            normalizeMoveInputPort = normalizeMoveInputPort,
        )
        return service
    }
}

private fun queryButtonSet(vararg inputs: String): BotResponse.ButtonSet {
    val buttonSet = BotResponse.ButtonSet(
        buttonList = inputs.mapIndexed { index, input ->
            BotResponse.EmbedButton(
                label = (index + 1).toString(),
                action = BotResponse.EmbedButton.Action.Query(
                    moveId = MoveId(game = Game.Tekken8, characterId = "jin", input = input),
                ),
            )
        },
        duration = EMBED_BUTTON_DURATION_INF.seconds,
    )
    return buttonSet
}


private object MoveSource {
    val df1 = moveResponse(input = "df+1", moveName = "Mid check")
    val ewgf = moveResponse(
        input = "f,n,d,df+2",
        moveName = "Electric Wind God Fist",
        aliasList = listOf("ewgf"),
    )
    val jinMoveList: List<MoveResponse> = listOf(
        moveResponse(input = "1", moveName = "Jab"),
        moveResponse(input = "1,2"),
        moveResponse(input = "1,1,2"),
        moveResponse(input = "1+2", moveName = "Corpse Thrust"),
        df1,
        ewgf,
        moveResponse(input = "ZEN.1", stance = "ZEN"),
        moveResponse(input = "ZEN.3", stance = "ZEN"),
        moveResponse(input = "b+1+2", stance = "BT"),
    )

    // "H." marks a Heat-only version of the move - a prefix, not part of the input
    val heatJinMoveList: List<MoveResponse> = listOf(
        moveResponse(input = "f2"),
        moveResponse(input = "f21"),
        moveResponse(input = "H.f21"),
        moveResponse(input = "b21"),
    )

    // inputs as the wiki stores them - Tekken strings lose their commas and spaces
    val stored112 = moveResponse(input = "112")
    val storedJinMoveList: List<MoveResponse> = listOf(
        moveResponse(input = "1", moveName = "Jab"),
        moveResponse(input = "11"),
        stored112,
        moveResponse(input = "12"),
    )

    val reina112 = moveResponse(input = "112", characterName = "Reina")

    // the tapped one comes first, so a case-insensitive match would wrongly return it for the held query
    val devilJinB14 = moveResponse(input = "b1+4", characterName = "Devil Jin")
    val devilJinHeldB14 = moveResponse(input = "B1+4", characterName = "Devil Jin")
    val devilJinMoveList: List<MoveResponse> = listOf(devilJinB14, devilJinHeldB14)
}

private object CharacterSource {
    val jin = characterResponse(id = "jin", displayName = "Jin", aliasList = listOf("jim"))
    val jinId = CharacterId(game = Game.Tekken8, characterId = "jin")
    val reina = characterResponse(id = "reina", displayName = "Reina", aliasList = listOf("rei"))
    val reinaId = CharacterId(game = Game.Tekken8, characterId = "reina")
    val devilJin = characterResponse(id = "devil-jin", displayName = "Devil Jin", aliasList = listOf("dvj"))
    val devilJinId = CharacterId(game = Game.Tekken8, characterId = "devil-jin")
}

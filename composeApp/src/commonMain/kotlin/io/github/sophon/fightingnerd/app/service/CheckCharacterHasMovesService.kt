package io.github.sophon.fightingnerd.app.service

import io.github.sophon.fightingnerd.app.model.game.Game
import io.github.sophon.fightingnerd.app.outPort.MoveCountPort
import io.github.sophon.fightingnerd.inPort.CheckCharacterHasMovesUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class CheckCharacterHasMovesService(
    private val moveCountPort: MoveCountPort,
): CheckCharacterHasMovesUseCase {
    override fun invoke(
        game: Game,
        characterId: String,
    ): Flow<Boolean> {
        val flow = moveCountPort.subscribeToMoveCount(game.id, characterId)
            .map { moveCount -> (moveCount > 0) }
            .distinctUntilChanged()
        return flow
    }
}

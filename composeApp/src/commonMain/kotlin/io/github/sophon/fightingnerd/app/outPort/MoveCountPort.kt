package io.github.sophon.fightingnerd.app.outPort

import kotlinx.coroutines.flow.Flow

internal interface MoveCountPort {
    fun subscribeToMoveCount(gameId: String, characterId: String): Flow<Int>
}

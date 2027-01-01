package io.github.sophon.wiki.app.outPort

import io.github.sophon.wiki.model.CharacterId
import kotlinx.coroutines.flow.Flow

internal interface LoadMoveCountPort {
    fun subscribeToCount(characterId: CharacterId): Flow<Int>
}

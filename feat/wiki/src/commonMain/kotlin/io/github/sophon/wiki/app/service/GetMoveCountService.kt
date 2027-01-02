package io.github.sophon.wiki.app.service

import io.github.sophon.wiki.GetMoveCountUseCase
import io.github.sophon.wiki.app.outPort.LoadMoveCountPort
import io.github.sophon.wiki.model.CharacterId
import kotlinx.coroutines.flow.Flow

internal class GetMoveCountService(
    private val loadMoveCountPort: LoadMoveCountPort,
) : GetMoveCountUseCase {
    override fun invoke(characterId: CharacterId): Flow<Int> = loadMoveCountPort.subscribeToCount(characterId)
}

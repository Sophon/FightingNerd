package io.github.sophon.discord.app.outPort

import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.discord.app.model.BotError
import io.github.sophon.discord.app.model.ServerCount

internal interface PostObsServerCountPort {
    suspend fun post(serverCount: ServerCount): EmptyResult<BotError>
}

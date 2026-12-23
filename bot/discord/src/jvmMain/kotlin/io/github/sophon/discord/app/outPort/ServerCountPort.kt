package io.github.sophon.discord.app.outPort

import io.github.sophon.core.architecture.Result
import io.github.sophon.discord.app.model.BotError
import io.github.sophon.discord.app.model.ServerCount

internal interface ServerCountPort {
    suspend fun getServerCount(): Result<ServerCount, BotError>
}

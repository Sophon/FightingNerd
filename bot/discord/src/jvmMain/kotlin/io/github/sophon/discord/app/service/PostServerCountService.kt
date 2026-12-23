package io.github.sophon.discord.app.service

import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.core.architecture.flatMap
import io.github.sophon.discord.app.model.BotError
import io.github.sophon.discord.app.outPort.PostObsServerCountPort
import io.github.sophon.discord.app.outPort.ServerCountPort
import io.github.sophon.discord.inPort.PostServerCountUseCase

internal class PostServerCountService(
    private val serverCountPort: ServerCountPort,
    private val postObsServerCountPort: PostObsServerCountPort,
): PostServerCountUseCase {
    override suspend fun invoke(): EmptyResult<BotError> {
        val result = serverCountPort.getServerCount()
            .flatMap { serverCount -> postObsServerCountPort.post(serverCount) }
        return result
    }
}

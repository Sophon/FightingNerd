package io.github.sophon.discord.adapter.outbound.kord

import dev.kord.core.Kord
import dev.kord.rest.request.RestRequestException
import io.github.sophon.core.architecture.ExcludeFromCoverage
import io.github.sophon.core.architecture.Result
import io.github.sophon.discord.app.model.BotError
import io.github.sophon.discord.app.model.ServerCount
import io.github.sophon.discord.app.outPort.ServerCountPort
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

@ExcludeFromCoverage("Kord")
internal class KordServerCountAdapter(
    private val kord: Kord,
): ServerCountPort {
    override suspend fun getServerCount(): Result<ServerCount, BotError> {
        val result = try {
            val application = kord.rest.application.getCurrentApplicationInfo()
            val serverCount = ServerCount(
                date = Clock.System.todayIn(TimeZone.UTC),
                serverCount = application.approximateGuildCount.orElse(0),
                userCount = application.approximateUserInstallCount.orElse(0),
            )
            Result.Success(serverCount)
        } catch (e: RestRequestException) {
            Result.Error(BotError.Kord(e.toString()))
        }
        return result
    }
}

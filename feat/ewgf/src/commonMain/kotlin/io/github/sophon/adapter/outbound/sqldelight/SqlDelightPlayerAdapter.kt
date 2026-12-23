package io.github.sophon.adapter.outbound.sqldelight

import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.app.outPort.DeletePlayerPort
import io.github.sophon.app.outPort.LoadPlayerPort
import io.github.sophon.app.outPort.SavePlayerPort
import io.github.sophon.app.outPort.UpdatePolarisIdPort
import io.github.sophon.core.architecture.DataError
import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.core.architecture.Result
import io.github.sophon.ewgf.data.EwgfDatabase
import io.github.sophon.model.Player
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class SqlDelightPlayerAdapter(
    driverFactory: EwgfDatabaseDriverFactory,
): LoadPlayerPort, SavePlayerPort, UpdatePolarisIdPort, DeletePlayerPort {
    private val logger = KotlinLogging.logger {}

    private val queries = EwgfDatabase(driverFactory.createDriver()).playerQueries

    override suspend fun get(discordId: String): Result<Player?, DataError> {
        val result = withContext(Dispatchers.IO) {
            try {
                val player = queries.getPlayerByDiscordId(discordId, ::toPlayer).executeAsOneOrNull()
                Result.Success(player)
            } catch (e: Exception) {
                logger.error(e) { "get($discordId) failed" }
                Result.Error(DataError.Local.UNKNOWN)
            }
        }
        return result
    }

    override suspend fun save(player: Player): EmptyResult<DataError> {
        val result = withContext(Dispatchers.IO) {
            try {
                queries.upsertPlayer(
                    discordId = player.discordId,
                    polarisId = player.polarisId,
                    name = player.name,
                )
                Result.Success(Unit)
            } catch (e: Exception) {
                logger.error(e) { "save(${player.discordId}) failed" }
                Result.Error(DataError.Local.UNKNOWN)
            }
        }
        return result
    }

    override suspend fun update(discordId: String, polarisId: String): EmptyResult<DataError> {
        val result = withContext(Dispatchers.IO) {
            try {
                queries.updatePolarisId(discordId = discordId, polarisId = polarisId)
                Result.Success(Unit)
            } catch (e: Exception) {
                logger.error(e) { "update($discordId) failed" }
                Result.Error(DataError.Local.UNKNOWN)
            }
        }
        return result
    }

    override suspend fun delete(discordId: String): EmptyResult<DataError> {
        val result = withContext(Dispatchers.IO) {
            try {
                queries.delete(discordId)
                Result.Success(Unit)
            } catch (e: Exception) {
                logger.error(e) { "delete($discordId) failed" }
                Result.Error(DataError.Local.UNKNOWN)
            }
        }
        return result
    }


    private fun toPlayer(
        discordId: String,
        polarisId: String,
        name: String?,
    ): Player {
        val player = Player(
            polarisId = polarisId,
            discordId = discordId,
            name = name,
        )
        return player
    }
}

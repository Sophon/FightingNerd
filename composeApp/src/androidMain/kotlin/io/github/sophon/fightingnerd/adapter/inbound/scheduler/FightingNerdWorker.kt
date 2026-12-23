package io.github.sophon.fightingnerd.adapter.inbound.scheduler

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker.Result as WorkResult
import androidx.work.WorkerParameters
import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.fightingnerd.app.model.RefreshEvent
import io.github.sophon.fightingnerd.inPort.RefreshDataUseCase
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.getValue

internal class FightingNerdRefreshWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params), KoinComponent {
    private val logger = KotlinLogging.logger {}

    private val refreshDataUseCase: RefreshDataUseCase by inject()

    override suspend fun doWork(): WorkResult {
        logger.info { "doWork: refreshing" }
        refreshDataUseCase().collect { event ->
            when (event) {
                is RefreshEvent.Failure -> logger.error { "doWork: ${event.error}" }
                is RefreshEvent.Finished -> logger.info { "doWork: $event" }
                is RefreshEvent.Started, is RefreshEvent.Progress -> {}
            }
        }

        return WorkResult.success()
    }
}

package io.github.sophon.obs.model

import kotlinx.datetime.LocalDate

data class DailyUsage(
    val date: LocalDate,
    val usageList: List<Usage>,
    val errorCount: Long,
) {
    data class Usage(
        val game: String?,
        val command: String,
        val count: Long,
    )
}

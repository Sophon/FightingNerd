package io.github.sophon.obs.model

import kotlinx.datetime.LocalDate

data class ServerCount(
    val date: LocalDate,
    val serverCount: Int,
    val userCount: Int,
)

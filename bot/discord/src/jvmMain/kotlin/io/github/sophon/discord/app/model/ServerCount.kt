package io.github.sophon.discord.app.model

import kotlinx.datetime.LocalDate

internal data class ServerCount(
    val date: LocalDate,
    val serverCount: Int,
    val userCount: Int,
)

package io.github.sophon.obs

import io.github.sophon.obs.app.service.LogService
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

fun obsModule(): Module = module {
    includes(platformModule)

    singleOf(::LogService).bind<LogUseCase>()
}

internal expect val platformModule: Module

package io.github.sophon.obs

import io.github.sophon.obs.adapter.outbound.oslog.OsLogAdapter
import io.github.sophon.obs.app.outPort.WriteLogPort
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal actual val platformModule = module {
    singleOf(::OsLogAdapter).bind<WriteLogPort>()
}

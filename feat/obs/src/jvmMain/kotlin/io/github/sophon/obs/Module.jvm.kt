package io.github.sophon.obs

import io.github.sophon.obs.adapter.outbound.logback.LogDropping
import io.github.sophon.obs.adapter.outbound.loki.LokiSettings
import io.github.sophon.obs.adapter.outbound.loki.LokiShipping
import io.github.sophon.obs.adapter.outbound.slf4j.Slf4jLogAdapter
import io.github.sophon.obs.app.model.LogDropRuleList
import io.github.sophon.obs.app.outPort.WriteLogPort
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal actual val platformModule = module {
    singleOf(::Slf4jLogAdapter).bind<WriteLogPort>()

    // eager, so library logs are shipped from startup
    single(createdAtStart = true) {
        val shipping = LokiShipping(settings = LokiSettings.fromEnvironment(System.getenv()))
        shipping.start()
        shipping
    }

    // eager, so library logs are dropped from startup
    single(createdAtStart = true) {
        val dropping = LogDropping(ruleList = getOrNull<LogDropRuleList>()?.ruleList.orEmpty())
        dropping.start()
        dropping
    }
}

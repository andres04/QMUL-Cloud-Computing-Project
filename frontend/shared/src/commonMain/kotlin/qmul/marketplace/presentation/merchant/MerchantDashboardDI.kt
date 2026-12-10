package qmul.marketplace.presentation.merchant

import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val merchantDashboardModule = module {
    factoryOf(::MerchantDashboardViewModel)
}

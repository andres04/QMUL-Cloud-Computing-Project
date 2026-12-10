package qmul.marketplace.presentation.basket

import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val basketModule = module {
    factoryOf(::BasketViewModel)
}

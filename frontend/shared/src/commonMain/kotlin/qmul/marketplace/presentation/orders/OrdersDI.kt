package qmul.marketplace.presentation.orders

import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val ordersModule = module {
    factoryOf(::OrdersViewModel)
    factoryOf(::OrderDetailViewModel)
}

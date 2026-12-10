package qmul.marketplace.presentation.checkout

import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val checkoutModule = module {
    factoryOf(::CheckoutViewModel)
}

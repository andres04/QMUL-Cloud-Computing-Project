package qmul.marketplace.presentation.productdetail

import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val productDetailModule = module {
    factoryOf(::ProductDetailViewModel)
}

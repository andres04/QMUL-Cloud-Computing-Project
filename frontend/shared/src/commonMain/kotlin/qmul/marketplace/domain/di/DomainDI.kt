package qmul.marketplace.domain.di

import org.koin.dsl.module
import qmul.marketplace.domain.repository.AuthRepository
import qmul.marketplace.domain.repository.CartRepository
import qmul.marketplace.domain.repository.CheckoutRepository
import qmul.marketplace.domain.repository.MerchantRepository
import qmul.marketplace.domain.repository.OrderRepository
import qmul.marketplace.domain.repository.ProductRepository
import qmul.marketplace.domain.usecase.AddToCartUseCase
import qmul.marketplace.domain.usecase.CheckAuthStatusUseCase
import qmul.marketplace.domain.usecase.ClearCartUseCase
import qmul.marketplace.domain.usecase.CreateProductUseCase
import qmul.marketplace.domain.usecase.DeleteProductUseCase
import qmul.marketplace.domain.usecase.GetCartUseCase
import qmul.marketplace.domain.usecase.GetCurrentUserUseCase
import qmul.marketplace.domain.usecase.GetMerchantProductDetailUseCase
import qmul.marketplace.domain.usecase.GetMerchantProductsUseCase
import qmul.marketplace.domain.usecase.GetOrderDetailUseCase
import qmul.marketplace.domain.usecase.GetOrdersUseCase
import qmul.marketplace.domain.usecase.GetProductDetailUseCase
import qmul.marketplace.domain.usecase.GetProductsUseCase
import qmul.marketplace.domain.usecase.LoginUseCase
import qmul.marketplace.domain.usecase.LogoutUseCase
import qmul.marketplace.domain.usecase.ProcessPaymentUseCase
import qmul.marketplace.domain.usecase.RemoveFromCartUseCase
import qmul.marketplace.domain.usecase.SignUpUseCase
import qmul.marketplace.domain.usecase.SyncCartUseCase
import qmul.marketplace.domain.usecase.UpdateCartQuantityUseCase
import qmul.marketplace.domain.usecase.UpdateProductUseCase
import qmul.marketplace.domain.usecase.ValidateAddressUseCase
import qmul.marketplace.domain.usecase.ValidateCreditCardUseCase

object DomainDI {
    fun provideGetProductsUseCase(productRepository: ProductRepository): GetProductsUseCase {
        return GetProductsUseCase(productRepository)
    }

    fun provideGetProductDetailUseCase(productRepository: ProductRepository): GetProductDetailUseCase {
        return GetProductDetailUseCase(productRepository)
    }

    fun provideLoginUseCase(authRepository: AuthRepository): LoginUseCase {
        return LoginUseCase(authRepository)
    }

    fun provideSignUpUseCase(authRepository: AuthRepository): SignUpUseCase {
        return SignUpUseCase(authRepository)
    }

    fun provideLogoutUseCase(authRepository: AuthRepository): LogoutUseCase {
        return LogoutUseCase(authRepository)
    }

    fun provideGetCurrentUserUseCase(authRepository: AuthRepository): GetCurrentUserUseCase {
        return GetCurrentUserUseCase(authRepository)
    }

    fun provideGetCartUseCase(cartRepository: CartRepository) = GetCartUseCase(cartRepository)
    fun provideAddToCartUseCase(cartRepository: CartRepository) = AddToCartUseCase(cartRepository)
    fun provideUpdateCartQuantityUseCase(cartRepository: CartRepository) = UpdateCartQuantityUseCase(cartRepository)
    fun provideRemoveFromCartUseCase(cartRepository: CartRepository) = RemoveFromCartUseCase(cartRepository)
    fun provideClearCartUseCase(cartRepository: CartRepository) = ClearCartUseCase(cartRepository)
    fun provideSyncCartUseCase(cartRepository: CartRepository) = SyncCartUseCase(cartRepository)
    fun provideValidateCreditCardUseCase(checkoutRepository: CheckoutRepository) = ValidateCreditCardUseCase(checkoutRepository)
    fun provideValidateAddressUseCase(checkoutRepository: CheckoutRepository) = ValidateAddressUseCase(checkoutRepository)
    fun provideProcessPaymentUseCase(checkoutRepository: CheckoutRepository) = ProcessPaymentUseCase(checkoutRepository)
    fun provideCheckAuthStatusUseCase(authRepository: AuthRepository) = CheckAuthStatusUseCase(authRepository)
    fun provideGetOrdersUseCase(orderRepository: OrderRepository) = GetOrdersUseCase(orderRepository)
    fun provideGetOrderDetailUseCase(orderRepository: OrderRepository) = GetOrderDetailUseCase(orderRepository)

    fun provideGetMerchantProductsUseCase(merchantRepository: MerchantRepository) = GetMerchantProductsUseCase(merchantRepository)
    fun provideGetMerchantProductDetailUseCase(merchantRepository: MerchantRepository) = GetMerchantProductDetailUseCase(merchantRepository)
    fun provideCreateProductUseCase(merchantRepository: MerchantRepository) = CreateProductUseCase(merchantRepository)
    fun provideUpdateProductUseCase(merchantRepository: MerchantRepository) = UpdateProductUseCase(merchantRepository)
    fun provideDeleteProductUseCase(merchantRepository: MerchantRepository) = DeleteProductUseCase(merchantRepository)
    fun provideGetProductSalesHistoryUseCase(orderRepository: OrderRepository) = qmul.marketplace.domain.usecase.GetProductSalesHistoryUseCase(orderRepository)
}

val domainModule = module {
    factory { DomainDI.provideGetProductsUseCase(get()) }
    factory { DomainDI.provideGetProductDetailUseCase(get()) }
    factory { DomainDI.provideLoginUseCase(get()) }
    factory { DomainDI.provideSignUpUseCase(get()) }
    factory { DomainDI.provideLogoutUseCase(get()) }
    factory { DomainDI.provideGetCurrentUserUseCase(get()) }
    factory { DomainDI.provideGetCartUseCase(get()) }
    factory { DomainDI.provideAddToCartUseCase(get()) }
    factory { DomainDI.provideUpdateCartQuantityUseCase(get()) }
    factory { DomainDI.provideRemoveFromCartUseCase(get()) }
    factory { DomainDI.provideClearCartUseCase(get()) }
    factory { DomainDI.provideSyncCartUseCase(get()) }
    factory { DomainDI.provideValidateCreditCardUseCase(get()) }
    factory { DomainDI.provideValidateAddressUseCase(get()) }
    factory { DomainDI.provideProcessPaymentUseCase(get()) }
    factory { DomainDI.provideCheckAuthStatusUseCase(get()) }
    factory { DomainDI.provideGetOrdersUseCase(get()) }
    factory { DomainDI.provideGetOrderDetailUseCase(get()) }
    factory { DomainDI.provideGetMerchantProductsUseCase(get()) }
    factory { DomainDI.provideGetMerchantProductDetailUseCase(get()) }
    factory { DomainDI.provideCreateProductUseCase(get()) }
    factory { DomainDI.provideUpdateProductUseCase(get()) }
    factory { DomainDI.provideDeleteProductUseCase(get()) }
    factory { DomainDI.provideGetProductSalesHistoryUseCase(get()) }
}

package qmul.marketplace.data

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import qmul.marketplace.data.network.AuthApi
import qmul.marketplace.data.network.CartApi
import qmul.marketplace.data.network.OrderApi
import qmul.marketplace.data.network.ProductApi
import qmul.marketplace.data.repositories.AuthRepositoryImpl
import qmul.marketplace.data.repositories.CartRepositoryImpl
import qmul.marketplace.data.repositories.CheckoutRepoImpl
import qmul.marketplace.data.repositories.MerchantRepoImpl
import qmul.marketplace.data.repositories.OrderRepoImpl
import qmul.marketplace.data.storage.SessionStorage
import qmul.marketplace.data.storage.createSessionStorage
import qmul.marketplace.domain.repository.AuthRepository
import qmul.marketplace.domain.repository.CartRepository
import qmul.marketplace.domain.repository.CheckoutRepository
import qmul.marketplace.domain.repository.MerchantRepository
import qmul.marketplace.domain.repository.OrderRepository

val dataModule = module {
    // Ktor Client
    single {
        HttpClient {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        prettyPrint = true
                        isLenient = true
                    }
                )
            }
        }
    }

    // Session Storage
    single<SessionStorage> { createSessionStorage() }

    // Network APIs
    single { ProductApi(get()) }
    single { AuthApi(get()) }
    single { CartApi(get()) }
    single { OrderApi(get()) }

    // Repositories
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<CartRepository> { CartRepositoryImpl(get(), get(), get()) }
    single<CheckoutRepository> { CheckoutRepoImpl(get(), get(), get()) }
    single<OrderRepository> { OrderRepoImpl(get(), get()) }
    single<MerchantRepository> { MerchantRepoImpl(get(), get()) }
}

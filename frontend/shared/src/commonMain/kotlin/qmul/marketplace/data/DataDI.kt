package qmul.marketplace.data

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.qualifier.named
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

    // Central Base URL for REST APIs
    single(named("baseUrl")) { "https://34-95-105-139.sslip.io" }

    // Session Storage
    single<SessionStorage> { createSessionStorage() }

    // Network APIs with injected Base URL
    single { ProductApi(get(), get(named("baseUrl"))) }
    single { AuthApi(get(), get(named("baseUrl"))) }
    single { CartApi(get(), get(named("baseUrl"))) }
    single { OrderApi(get(), get(named("baseUrl"))) }

    // Repositories
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<CartRepository> { CartRepositoryImpl(get(), get(), get()) }
    single<CheckoutRepository> { CheckoutRepoImpl(get(), get(), get()) }
    single<OrderRepository> { OrderRepoImpl(get(), get()) }
    single<MerchantRepository> { MerchantRepoImpl(get(), get()) }
}

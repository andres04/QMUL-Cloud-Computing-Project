package qmul.marketplace.data.repositories

import qmul.marketplace.data.network.OrderApi
import qmul.marketplace.domain.model.OrderDetail
import qmul.marketplace.domain.repository.AuthRepository
import qmul.marketplace.domain.repository.OrderRepository

/**
 * Implementation of OrderRepository fetching real customer orders and receipts from Django REST API endpoints.
 */
class OrderRepoImpl(
    private val authRepository: AuthRepository,
    private val orderApi: OrderApi
) : OrderRepository {

    override suspend fun getOrders(): Result<List<OrderDetail>> {
        return runCatching {
            val token = authRepository.getCurrentUser()?.token
            if (!token.isNullOrBlank()) {
                val response = orderApi.getOrders(token)
                response.results.map { it.toDomain() }
            } else {
                emptyList()
            }
        }
    }

    override suspend fun getOrderById(orderId: String): Result<OrderDetail> {
        return runCatching {
            val token = authRepository.getCurrentUser()?.token
            if (!token.isNullOrBlank()) {
                val orderDto = orderApi.getOrderById(orderId, token)
                orderDto.toDomain()
            } else {
                throw IllegalStateException("User not authenticated")
            }
        }
    }
}

package qmul.marketplace.domain.repository

import qmul.marketplace.domain.model.OrderDetail

interface OrderRepository {
    suspend fun getOrders(): Result<List<OrderDetail>>
    suspend fun getOrderById(orderId: String): Result<OrderDetail>
}

package qmul.marketplace.domain.usecase

import qmul.marketplace.domain.model.OrderDetail
import qmul.marketplace.domain.repository.OrderRepository

class GetOrdersUseCase(
    private val orderRepository: OrderRepository
) {
    suspend operator fun invoke(): Result<List<OrderDetail>> {
        return orderRepository.getOrders()
    }
}

class GetOrderDetailUseCase(
    private val orderRepository: OrderRepository
) {
    suspend operator fun invoke(orderId: String): Result<OrderDetail> {
        return orderRepository.getOrderById(orderId)
    }
}

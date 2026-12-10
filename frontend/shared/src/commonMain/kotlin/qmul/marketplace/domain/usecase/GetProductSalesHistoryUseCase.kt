package qmul.marketplace.domain.usecase

import qmul.marketplace.domain.model.ProductSaleItem
import qmul.marketplace.domain.repository.OrderRepository

class GetProductSalesHistoryUseCase(
    private val orderRepository: OrderRepository
) {
    suspend operator fun invoke(productId: String, productTitle: String = ""): Result<List<ProductSaleItem>> {
        return runCatching {
            val orders = orderRepository.getOrders().getOrNull() ?: emptyList()
            val salesHistory = mutableListOf<ProductSaleItem>()

            orders.forEach { order ->
                order.items.forEach { item ->
                    val cleanTitle = productTitle.trim().lowercase()
                    val cleanItemTitle = item.title.trim().lowercase()

                    val isMatchingProduct = item.productId == productId ||
                        (cleanTitle.isNotBlank() && (
                            cleanItemTitle == cleanTitle ||
                            cleanItemTitle.contains(cleanTitle) ||
                            cleanTitle.contains(cleanItemTitle)
                        ))

                    if (isMatchingProduct) {
                        salesHistory.add(
                            ProductSaleItem(
                                orderId = order.orderId,
                                buyerUsername = order.buyerUsername,
                                date = order.date,
                                quantity = item.quantity,
                                priceAtPurchase = item.price,
                                subtotal = item.price * item.quantity,
                                shippingAddress = "${order.shippingAddress.addressLine1}, ${order.shippingAddress.city}",
                                status = order.status
                            )
                        )
                    }
                }
            }

            salesHistory
        }
    }
}

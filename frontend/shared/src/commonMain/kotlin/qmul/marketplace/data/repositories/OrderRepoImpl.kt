package qmul.marketplace.data.repositories

import qmul.marketplace.domain.model.OrderDetail
import qmul.marketplace.domain.model.OrderItem
import qmul.marketplace.domain.model.ShippingAddress
import qmul.marketplace.domain.repository.OrderRepository

/**
 * Implementation of OrderRepository providing mock dataset for completed customer orders and detailed receipts.
 */
class OrderRepoImpl : OrderRepository {

    private val mockOrders = listOf(
        OrderDetail(
            orderId = "UK-849201",
            date = "Yesterday, 14:32 GMT",
            status = "Completed",
            items = listOf(
                OrderItem(
                    productId = "1",
                    title = "Aria 2 Wireless Headphones",
                    quantity = 1,
                    price = 249.00,
                    imageUrl = "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=600&auto=format&fit=crop"
                ),
                OrderItem(
                    productId = "2",
                    title = "Speckled Stoneware Mug",
                    quantity = 1,
                    price = 28.00,
                    imageUrl = "https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?w=600&auto=format&fit=crop"
                )
            ),
            subtotal = 277.00,
            deliveryFee = 0.00,
            estimatedTax = 22.16,
            total = 299.16,
            shippingAddress = ShippingAddress(
                addressLine1 = "10 Downing Street",
                addressLine2 = "Westminster",
                city = "London",
                postcode = "SW1A 2AA",
                country = "United Kingdom"
            ),
            paymentMethod = "Credit Card (Visa ending in 1121)"
        ),
        OrderDetail(
            orderId = "UK-723109",
            date = "Mar 05, 2025",
            status = "Completed",
            items = listOf(
                OrderItem(
                    productId = "3",
                    title = "Riso Print — Coastal Fog",
                    quantity = 2,
                    price = 42.00,
                    imageUrl = "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=600&auto=format&fit=crop"
                )
            ),
            subtotal = 84.00,
            deliveryFee = 0.00,
            estimatedTax = 6.72,
            total = 90.72,
            shippingAddress = ShippingAddress(
                addressLine1 = " Mile End Road",
                addressLine2 = "QMUL Campus",
                city = "London",
                postcode = "E1 4NS",
                country = "United Kingdom"
            ),
            paymentMethod = "Credit Card (Mastercard ending in 5543)"
        )
    )

    override suspend fun getOrders(): Result<List<OrderDetail>> {
        return runCatching { mockOrders }
    }

    override suspend fun getOrderById(orderId: String): Result<OrderDetail> {
        return runCatching {
            mockOrders.find { it.orderId.equals(orderId, ignoreCase = true) }
                ?: mockOrders.first().copy(orderId = orderId)
        }
    }
}

package qmul.marketplace.domain.model

data class CartSummary(
    val subtotal: Double = 0.0,
    val deliveryFee: Double = 0.0,
    val estimatedTax: Double = 0.0,
    val total: Double = 0.0,
    val totalItems: Int = 0
) {
    companion object {
        fun calculate(items: List<CartItem>): CartSummary {
            val subtotal = items.sumOf { it.totalPrice }
            val totalItems = items.sumOf { it.quantity }
            val deliveryFee = if (subtotal > 75.0 || items.isEmpty()) 0.0 else 10.0
            val estimatedTax = subtotal * 0.08
            val total = subtotal + deliveryFee + estimatedTax

            return CartSummary(
                subtotal = subtotal,
                deliveryFee = deliveryFee,
                estimatedTax = estimatedTax,
                total = total,
                totalItems = totalItems
            )
        }
    }
}

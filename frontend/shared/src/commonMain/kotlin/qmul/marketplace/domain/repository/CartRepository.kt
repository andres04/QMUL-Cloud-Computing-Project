package qmul.marketplace.domain.repository

import kotlinx.coroutines.flow.Flow
import qmul.marketplace.domain.model.CartItem
import qmul.marketplace.domain.model.Product

interface CartRepository {
    fun getCartItems(): Flow<List<CartItem>>
    suspend fun addToCart(product: Product)
    suspend fun updateQuantity(productId: String, quantity: Int)
    suspend fun removeFromCart(productId: String)
    suspend fun clearCart()
}

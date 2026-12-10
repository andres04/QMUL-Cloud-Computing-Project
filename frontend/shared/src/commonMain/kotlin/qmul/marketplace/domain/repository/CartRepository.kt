package qmul.marketplace.domain.repository

import kotlinx.coroutines.flow.Flow
import qmul.marketplace.domain.model.CartItem
import qmul.marketplace.domain.model.Product

interface CartRepository {
    fun getCartItems(): Flow<List<CartItem>>
    suspend fun addToCart(product: Product, quantity: Int = 1)
    suspend fun updateQuantity(productId: String, quantity: Int)
    suspend fun removeFromCart(productId: String)
    suspend fun clearCart()
    suspend fun syncOnlineCart()
}

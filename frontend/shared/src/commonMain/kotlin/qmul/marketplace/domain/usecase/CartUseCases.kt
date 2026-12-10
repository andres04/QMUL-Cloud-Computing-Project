package qmul.marketplace.domain.usecase

import kotlinx.coroutines.flow.Flow
import qmul.marketplace.domain.model.CartItem
import qmul.marketplace.domain.model.Product
import qmul.marketplace.domain.repository.CartRepository

class GetCartUseCase(private val cartRepository: CartRepository) {
    operator fun invoke(): Flow<List<CartItem>> = cartRepository.getCartItems()
}

class AddToCartUseCase(private val cartRepository: CartRepository) {
    suspend operator fun invoke(product: Product, quantity: Int = 1) = cartRepository.addToCart(product, quantity)
}

class UpdateCartQuantityUseCase(private val cartRepository: CartRepository) {
    suspend operator fun invoke(productId: String, quantity: Int) = cartRepository.updateQuantity(productId, quantity)
}

class RemoveFromCartUseCase(private val cartRepository: CartRepository) {
    suspend operator fun invoke(productId: String) = cartRepository.removeFromCart(productId)
}

class ClearCartUseCase(private val cartRepository: CartRepository) {
    suspend operator fun invoke() = cartRepository.clearCart()
}

class SyncCartUseCase(private val cartRepository: CartRepository) {
    suspend operator fun invoke() = cartRepository.syncOnlineCart()
}

package qmul.marketplace.data.repositories

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import qmul.marketplace.data.network.CartApi
import qmul.marketplace.data.storage.SessionStorage
import qmul.marketplace.domain.model.CartItem
import qmul.marketplace.domain.model.Product
import qmul.marketplace.domain.repository.AuthRepository
import qmul.marketplace.domain.repository.CartRepository

class CartRepositoryImpl(
    private val authRepository: AuthRepository,
    private val cartApi: CartApi,
    private val sessionStorage: SessionStorage
) : CartRepository {

    private val jsonFormatter = Json { ignoreUnknownKeys = true }
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())

    init {
        loadLocalCart()
    }

    private fun loadLocalCart() {
        try {
            val savedJson = sessionStorage.getCartJson()
            if (!savedJson.isNullOrBlank()) {
                val restoredItems: List<CartItem> = jsonFormatter.decodeFromString(savedJson)
                _cartItems.value = restoredItems
            }
        } catch (e: Throwable) {
            _cartItems.value = emptyList()
        }
    }

    private fun persistLocalCart(items: List<CartItem>) {
        try {
            if (items.isEmpty()) {
                sessionStorage.clearCartJson()
            } else {
                val encoded = jsonFormatter.encodeToString(items)
                sessionStorage.saveCartJson(encoded)
            }
        } catch (e: Throwable) {
            // Ignore storage save errors
        }
    }

    private fun syncWithBackendIfAuthenticated(): String? {
        val user = authRepository.getCurrentUser() ?: return null
        val token = user.token.takeIf { it.isNotBlank() } ?: return null
        return token
    }

    override fun getCartItems(): Flow<List<CartItem>> = _cartItems.asStateFlow()

    override suspend fun addToCart(product: Product) {
        val token = syncWithBackendIfAuthenticated()
        if (token != null) {
            val productIdLong = product.id.toLongOrNull()
            if (productIdLong != null) {
                try {
                    val cartDto = cartApi.addToCart(productIdLong, 1, token)
                    val onlineItems = cartDto.items.map { it.toDomain() }
                    _cartItems.value = onlineItems
                    persistLocalCart(onlineItems)
                    return
                } catch (e: Throwable) {
                    // Fallback to local on error
                }
            }
        }

        // Local cart fallback (Unauthenticated or network error)
        _cartItems.update { currentList ->
            val existing = currentList.find { it.product.id == product.id }
            val newList = if (existing != null) {
                currentList.map {
                    if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it
                }
            } else {
                currentList + CartItem(product = product, quantity = 1)
            }
            persistLocalCart(newList)
            newList
        }
    }

    override suspend fun updateQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(productId)
            return
        }

        val token = syncWithBackendIfAuthenticated()
        if (token != null) {
            val productIdLong = productId.toLongOrNull()
            if (productIdLong != null) {
                try {
                    val cartDto = cartApi.updateCartItem(productIdLong, quantity, token)
                    val onlineItems = cartDto.items.map { it.toDomain() }
                    _cartItems.value = onlineItems
                    persistLocalCart(onlineItems)
                    return
                } catch (e: Throwable) {
                    // Fallback to local on error
                }
            }
        }

        // Local cart fallback
        _cartItems.update { currentList ->
            val newList = currentList.map {
                if (it.product.id == productId) it.copy(quantity = quantity) else it
            }
            persistLocalCart(newList)
            newList
        }
    }

    override suspend fun removeFromCart(productId: String) {
        val token = syncWithBackendIfAuthenticated()
        if (token != null) {
            try {
                val cartDto = cartApi.removeCartItem(productId, token)
                val onlineItems = cartDto.items.map { it.toDomain() }
                _cartItems.value = onlineItems
                persistLocalCart(onlineItems)
                return
            } catch (e: Throwable) {
                // Fallback to local on error
            }
        }

        // Local cart fallback
        _cartItems.update { currentList ->
            val newList = currentList.filter { it.product.id != productId }
            persistLocalCart(newList)
            newList
        }
    }

    override suspend fun clearCart() {
        val token = syncWithBackendIfAuthenticated()
        if (token != null) {
            try {
                cartApi.clearCart(token)
            } catch (e: Throwable) {
                // Ignore backend clear errors
            }
        }
        _cartItems.value = emptyList()
        sessionStorage.clearCartJson()
    }
}

package qmul.marketplace.data.repositories

import io.ktor.client.plugins.ClientRequestException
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

    private fun getAuthToken(): String? {
        val user = authRepository.getCurrentUser() ?: return null
        return user.token.takeIf { it.isNotBlank() }
    }

    private suspend fun handle401AndRetry(e: Throwable): String? {
        if (e is ClientRequestException && e.response.status.value == 401) {
            val refreshed = authRepository.refreshTokenSilently()
            if (refreshed) {
                return getAuthToken()
            }
        }
        return null
    }

    override suspend fun syncOnlineCart() {
        val token = getAuthToken() ?: return
        try {
            val cartDto = cartApi.getCart(token)
            val onlineItems = cartDto.items.map { it.toDomain() }
            _cartItems.value = onlineItems
            persistLocalCart(onlineItems)
        } catch (e: Throwable) {
            val newToken = handle401AndRetry(e)
            if (newToken != null) {
                try {
                    val cartDto = cartApi.getCart(newToken)
                    val onlineItems = cartDto.items.map { it.toDomain() }
                    _cartItems.value = onlineItems
                    persistLocalCart(onlineItems)
                    return
                } catch (retryErr: Throwable) {
                    loadLocalCart()
                }
            } else {
                loadLocalCart()
            }
        }
    }

    override fun getCartItems(): Flow<List<CartItem>> = _cartItems.asStateFlow()

    override suspend fun addToCart(product: Product, quantity: Int) {
        val token = getAuthToken()
        if (token != null) {
            val productIdLong = product.id.toLongOrNull()
            if (productIdLong != null) {
                try {
                    val cartDto = cartApi.addToCart(productIdLong, quantity, token)
                    val onlineItems = cartDto.items.map { it.toDomain() }
                    _cartItems.value = onlineItems
                    persistLocalCart(onlineItems)
                    return
                } catch (e: Throwable) {
                    val newToken = handle401AndRetry(e)
                    if (newToken != null) {
                        try {
                            val cartDto = cartApi.addToCart(productIdLong, quantity, newToken)
                            val onlineItems = cartDto.items.map { it.toDomain() }
                            _cartItems.value = onlineItems
                            persistLocalCart(onlineItems)
                            return
                        } catch (retryErr: Throwable) {
                            // Fallback to local
                        }
                    }
                }
            }
        }

        // Local cart fallback (Unauthenticated or network error)
        _cartItems.update { currentList ->
            val existing = currentList.find { it.product.id == product.id }
            val newList = if (existing != null) {
                currentList.map {
                    if (it.product.id == product.id) it.copy(quantity = it.quantity + quantity) else it
                }
            } else {
                currentList + CartItem(product = product, quantity = quantity)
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

        val token = getAuthToken()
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
                    val newToken = handle401AndRetry(e)
                    if (newToken != null) {
                        try {
                            val cartDto = cartApi.updateCartItem(productIdLong, quantity, newToken)
                            val onlineItems = cartDto.items.map { it.toDomain() }
                            _cartItems.value = onlineItems
                            persistLocalCart(onlineItems)
                            return
                        } catch (retryErr: Throwable) {
                            // Fallback to local
                        }
                    }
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
        val token = getAuthToken()
        if (token != null) {
            try {
                val cartDto = cartApi.removeCartItem(productId, token)
                val onlineItems = cartDto.items.map { it.toDomain() }
                _cartItems.value = onlineItems
                persistLocalCart(onlineItems)
                return
            } catch (e: Throwable) {
                val newToken = handle401AndRetry(e)
                if (newToken != null) {
                    try {
                        val cartDto = cartApi.removeCartItem(productId, newToken)
                        val onlineItems = cartDto.items.map { it.toDomain() }
                        _cartItems.value = onlineItems
                        persistLocalCart(onlineItems)
                        return
                    } catch (retryErr: Throwable) {
                        // Fallback to local
                    }
                }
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
        val token = getAuthToken()
        if (token != null) {
            try {
                cartApi.clearCart(token)
            } catch (e: Throwable) {
                val newToken = handle401AndRetry(e)
                if (newToken != null) {
                    try {
                        cartApi.clearCart(newToken)
                    } catch (retryErr: Throwable) {
                        // Ignore
                    }
                }
            }
        }
        _cartItems.value = emptyList()
        sessionStorage.clearCartJson()
    }
}

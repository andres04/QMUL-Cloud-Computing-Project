package qmul.marketplace.presentation.basket

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import qmul.marketplace.domain.model.AuthCredentials
import qmul.marketplace.domain.model.CartItem
import qmul.marketplace.domain.model.Product
import qmul.marketplace.domain.model.SignUpData
import qmul.marketplace.domain.model.User
import qmul.marketplace.domain.repository.AuthRepository
import qmul.marketplace.domain.repository.CartRepository
import qmul.marketplace.domain.usecase.ClearCartUseCase
import qmul.marketplace.domain.usecase.GetCartUseCase
import qmul.marketplace.domain.usecase.GetCurrentUserUseCase
import qmul.marketplace.domain.usecase.LogoutUseCase
import qmul.marketplace.domain.usecase.RemoveFromCartUseCase
import qmul.marketplace.domain.usecase.UpdateCartQuantityUseCase

class FakeCartRepository : CartRepository {
    private val _items = MutableStateFlow(
        listOf(
            CartItem(Product("1", "Speckled Stoneware Mug", 129.00, 5.0, "", "Ceramics"), quantity = 1),
            CartItem(Product("2", "Linen Throw Blanket", 48.00, 4.0, "", "Home & living"), quantity = 2)
        )
    )

    override fun getCartItems(): Flow<List<CartItem>> = _items.asStateFlow()

    override suspend fun addToCart(product: Product, quantity: Int) {}

    override suspend fun syncOnlineCart() {}

    override suspend fun updateQuantity(productId: String, quantity: Int) {
        _items.update { list ->
            list.map { if (it.product.id == productId) it.copy(quantity = quantity) else it }
        }
    }

    override suspend fun removeFromCart(productId: String) {
        _items.update { list -> list.filter { it.product.id != productId } }
    }

    override suspend fun clearCart() {
        _items.value = emptyList()
    }
}

class FakeBasketAuthRepository : AuthRepository {
    override val currentUserFlow: StateFlow<User?> = MutableStateFlow<User?>(null).asStateFlow()
    override suspend fun login(credentials: AuthCredentials): Result<User> = Result.success(User("1", "alice", "token"))
    override suspend fun signUp(data: SignUpData): Result<User> = Result.success(User("1", "alice", "token"))
    override fun isLoggedIn(): Boolean = false
    override fun getCurrentUser(): User? = null
    override suspend fun logout() {}
    override fun setReturnDestination(destination: qmul.marketplace.navigation.Destination?) {}
    override fun getReturnDestination(): qmul.marketplace.navigation.Destination? = null
    override suspend fun refreshTokenSilently(): Boolean = false
}

class BasketViewModelTest {

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun basket_initializes_with_items_and_calculates_summary() = runTest {
        val testDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(testDispatcher)

        try {
            val fakeRepo = FakeCartRepository()
            val fakeAuthRepo = FakeBasketAuthRepository()
            val getCartUseCase = GetCartUseCase(fakeRepo)
            val updateQuantityUseCase = UpdateCartQuantityUseCase(fakeRepo)
            val removeItemUseCase = RemoveFromCartUseCase(fakeRepo)
            val clearCartUseCase = ClearCartUseCase(fakeRepo)
            val getCurrentUserUseCase = GetCurrentUserUseCase(fakeAuthRepo)
            val logoutUseCase = LogoutUseCase(fakeAuthRepo)
            val syncCartUseCase = qmul.marketplace.domain.usecase.SyncCartUseCase(fakeRepo)

            val viewModel = BasketViewModel(
                getCartUseCase,
                updateQuantityUseCase,
                removeItemUseCase,
                clearCartUseCase,
                getCurrentUserUseCase,
                logoutUseCase,
                syncCartUseCase
            )

            testDispatcher.scheduler.advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(2, state.cartItems.size)
            assertEquals(225.0, state.summary.subtotal) // 129 + (48*2) = 225
            assertEquals(3, state.summary.totalItems)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun toggling_summary_expand_updates_isSummaryExpanded_state() = runTest {
        val testDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(testDispatcher)

        try {
            val fakeRepo = FakeCartRepository()
            val fakeAuthRepo = FakeBasketAuthRepository()
            val viewModel = BasketViewModel(
                GetCartUseCase(fakeRepo),
                UpdateCartQuantityUseCase(fakeRepo),
                RemoveFromCartUseCase(fakeRepo),
                ClearCartUseCase(fakeRepo),
                GetCurrentUserUseCase(fakeAuthRepo),
                LogoutUseCase(fakeAuthRepo),
                qmul.marketplace.domain.usecase.SyncCartUseCase(fakeRepo)
            )

            testDispatcher.scheduler.advanceUntilIdle()

            assertEquals(false, viewModel.uiState.value.isSummaryExpanded)

            viewModel.onEvent(BasketEvents.OnToggleSummaryExpand)

            assertEquals(true, viewModel.uiState.value.isSummaryExpanded)
        } finally {
            Dispatchers.resetMain()
        }
    }
}

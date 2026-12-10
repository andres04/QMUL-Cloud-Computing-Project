package qmul.marketplace

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import qmul.marketplace.data.dataModule
import qmul.marketplace.data.platformModule
import qmul.marketplace.domain.di.domainModule
import qmul.marketplace.domain.repository.AuthRepository
import qmul.marketplace.navigation.Destination
import qmul.marketplace.navigation.NavGraph
import qmul.marketplace.navigation.components.MobileBottomBar
import qmul.marketplace.presentation.basket.BasketView
import qmul.marketplace.presentation.basket.basketModule
import qmul.marketplace.presentation.catalog.CatalogView
import qmul.marketplace.presentation.catalog.catalogModule
import qmul.marketplace.presentation.checkout.CheckoutView
import qmul.marketplace.presentation.checkout.PaymentSuccessView
import qmul.marketplace.presentation.checkout.checkoutModule
import qmul.marketplace.presentation.login.LoginView
import qmul.marketplace.presentation.login.loginModule
import qmul.marketplace.presentation.merchant.MerchantDashboardView
import qmul.marketplace.presentation.merchant.merchantDashboardModule
import qmul.marketplace.presentation.orders.OrderDetailView
import qmul.marketplace.presentation.orders.OrdersView
import qmul.marketplace.presentation.orders.ordersModule
import qmul.marketplace.presentation.productdetail.ProductDetailView
import qmul.marketplace.presentation.productdetail.productDetailModule
import qmul.marketplace.presentation.signup.SignUpView
import qmul.marketplace.presentation.signup.signUpModule

/**
 * Consolidated list of Koin modules for global application dependency injection.
 */
val appModules = listOf(
    domainModule,
    dataModule,
    platformModule,
    catalogModule,
    loginModule,
    signUpModule,
    basketModule,
    productDetailModule,
    checkoutModule,
    ordersModule,
    merchantDashboardModule
)

/**
 * Root entry point of the multiplatform application initializing Koin, Navigation orchestration, and single Material 3 NavigationBar on Mobile.
 */
@Composable
fun App() {
    KoinApplication(application = {
        modules(appModules)
    }) {
        MaterialTheme {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8FAFC)),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 1200.dp)
                        .fillMaxSize()
                ) {
                    NavGraph(
                        initialDestination = Destination.Catalog
                    ) { destination, onNavigate, onBack ->
                        val authRepository: AuthRepository = koinInject()
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val isMobile = maxWidth < 600.dp
                            val isTopLevelTab = destination is Destination.Catalog ||
                                    destination is Destination.Search ||
                                    destination is Destination.Basket ||
                                    destination is Destination.Login ||
                                    destination is Destination.Orders

                            if (isMobile && isTopLevelTab) {
                                Scaffold(
                                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                                    bottomBar = {
                                        MobileBottomBar(
                                            currentDestination = destination,
                                            onNavigate = onNavigate,
                                            isLoggedIn = authRepository.isLoggedIn()
                                        )
                                    }
                                ) { paddingValues ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(paddingValues)
                                    ) {
                                        RenderDestination(destination, onNavigate, onBack)
                                    }
                                }
                            } else {
                                RenderDestination(destination, onNavigate, onBack)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderDestination(
    destination: Destination,
    onNavigate: (Destination) -> Unit,
    onBack: () -> Unit
) {
    when (destination) {
        is Destination.Catalog,
        is Destination.Search -> {
            CatalogView(
                onNavigate = onNavigate,
                currentDestination = destination
            )
        }
        is Destination.Basket -> {
            BasketView(
                onNavigate = onNavigate,
                onBack = onBack,
                currentDestination = destination
            )
        }
        is Destination.Login -> {
            LoginView(
                onNavigate = onNavigate,
                onBack = onBack,
                currentDestination = destination
            )
        }
        is Destination.SignUp -> {
            SignUpView(
                onNavigate = onNavigate,
                onBack = onBack
            )
        }
        is Destination.ProductDetail -> {
            ProductDetailView(
                productId = destination.productId,
                onNavigate = onNavigate,
                onBack = onBack
            )
        }
        is Destination.Checkout -> {
            CheckoutView(
                onNavigate = onNavigate,
                onBack = onBack
            )
        }
        is Destination.PaymentSuccess -> {
            PaymentSuccessView(
                orderId = destination.orderId,
                totalAmount = destination.totalAmount,
                itemCount = destination.itemCount,
                date = destination.date,
                onNavigate = onNavigate,
                onBack = onBack
            )
        }
        is Destination.Orders -> {
            OrdersView(
                onNavigate = onNavigate,
                onBack = onBack
            )
        }
        is Destination.OrderDetail -> {
            OrderDetailView(
                orderId = destination.orderId,
                onNavigate = onNavigate,
                onBack = onBack
            )
        }
        is Destination.MerchantDashboard -> {
            MerchantDashboardView(
                onNavigate = onNavigate,
                onBack = onBack
            )
        }
    }
}

package qmul.marketplace.presentation.productdetail

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import qmul.marketplace.domain.model.ProductDetail
import qmul.marketplace.navigation.Destination

/**
 * Main Stateless screen for Product Detail evaluating screen size (<600dp for Mobile vs Desktop) and offering Snackbar feedback.
 */
@Composable
fun ProductDetailScreen(
    state: ProductDetailState,
    onEvent: (ProductDetailEvents) -> Unit,
    onNavigate: (Destination) -> Unit = {},
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.userMessage) {
        state.userMessage?.let { message ->
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = if (message.startsWith("Added")) "View Basket" else null,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onNavigate(Destination.Basket)
            }
            onEvent(ProductDetailEvents.OnUserMessageConsumed)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFF0F172A),
                    contentColor = Color.White,
                    actionColor = Color(0xFF38BDF8),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    ) { _ ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            if (maxWidth < 600.dp) {
                ProductDetailMobileContent(
                    state = state,
                    onEvent = onEvent,
                    onBackClick = onBackClick,
                    onNavigate = onNavigate
                )
            } else {
                ProductDetailDesktopContent(
                    state = state,
                    onEvent = onEvent,
                    onBackClick = onBackClick,
                    onNavigate = onNavigate
                )
            }
        }
    }
}

@Preview
@Composable
private fun ProductDetailScreenPreview() {
    MaterialTheme {
        ProductDetailScreen(
            state = ProductDetailState(
                productDetail = ProductDetail(
                    id = "1",
                    title = "Aria 2 Wireless Headphones",
                    brand = "Northwind Audio",
                    price = 249.00,
                    rating = 4.6,
                    reviewCount = 1284,
                    description = "Adaptive noise cancelling...",
                    category = "Electronics"
                )
            ),
            onEvent = {}
        )
    }
}

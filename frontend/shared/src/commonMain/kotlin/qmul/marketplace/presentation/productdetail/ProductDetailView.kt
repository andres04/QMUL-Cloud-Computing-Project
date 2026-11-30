package qmul.marketplace.presentation.productdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import qmul.marketplace.navigation.Destination

/**
 * Stateful bridge obtaining ProductDetailViewModel via Koin and passing parameters/state to ProductDetailScreen.
 */
@Composable
fun ProductDetailView(
    productId: String,
    modifier: Modifier = Modifier,
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {},
    viewModel: ProductDetailViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(productId) {
        viewModel.onEvent(ProductDetailEvents.LoadProduct(productId))
    }

    ProductDetailScreen(
        state = uiState,
        onEvent = viewModel::onEvent,
        onNavigate = onNavigate,
        onBackClick = onBack,
        modifier = modifier
    )
}

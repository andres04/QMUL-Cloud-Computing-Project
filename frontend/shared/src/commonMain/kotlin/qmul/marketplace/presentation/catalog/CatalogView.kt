package qmul.marketplace.presentation.catalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import qmul.marketplace.navigation.Destination

/**
 * Stateful bridge obtaining ViewModel via Koin and binding state/events to CatalogScreen.
 */
@Composable
fun CatalogView(
    onNavigate: (Destination) -> Unit = {},
    currentDestination: Destination = Destination.Catalog,
    modifier: Modifier = Modifier,
    viewModel: CatalogViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.redirectToLogin) {
        if (uiState.redirectToLogin) {
            onNavigate(Destination.Login)
        }
    }

    LaunchedEffect(currentDestination) {
        viewModel.onEvent(CatalogEvents.OnSyncSession)
        viewModel.onEvent(CatalogEvents.OnTabChanged(isSearchTab = currentDestination is Destination.Search))
    }

    CatalogScreen(
        state = uiState,
        onEvent = viewModel::onEvent,
        onNavigate = onNavigate,
        currentDestination = currentDestination,
        modifier = modifier
    )
}

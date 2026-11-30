package qmul.marketplace.presentation.basket

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import qmul.marketplace.navigation.Destination

/**
 * Main Stateless Basket screen selecting Mobile or Desktop layout at breakpoint 600.dp.
 */
@Composable
fun BasketScreen(
    modifier: Modifier = Modifier,
    state: BasketState,
    onEvent: (BasketEvents) -> Unit,
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {},
    currentDestination: Destination = Destination.Basket
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        if (maxWidth < 600.dp) {
            BasketMobileContent(
                state = state,
                onEvent = onEvent,
                onNavigate = onNavigate,
                onBack = onBack,
                currentDestination = currentDestination
            )
        } else {
            BasketDesktopContent(
                state = state,
                onEvent = onEvent,
                onNavigate = onNavigate,
                onBack = onBack
            )
        }
    }
}

@Preview
@Composable
private fun BasketScreenPreview() {
    MaterialTheme {
        BasketScreen(
            state = BasketState(),
            onEvent = {}
        )
    }
}

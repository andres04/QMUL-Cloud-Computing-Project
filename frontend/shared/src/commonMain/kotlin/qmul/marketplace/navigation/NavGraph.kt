package qmul.marketplace.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Type-safe Navigation graph orchestrator for Compose Multiplatform with backstack history.
 */
@Composable
fun NavGraph(
    initialDestination: Destination = Destination.Catalog,
    content: @Composable (
        destination: Destination,
        onNavigate: (Destination) -> Unit,
        onBack: () -> Unit
    ) -> Unit
) {
    var backStack by remember { mutableStateOf(listOf(initialDestination)) }
    val currentDestination = backStack.lastOrNull() ?: initialDestination

    content(
        currentDestination,
        { newDestination ->
            if (newDestination == Destination.Catalog) {
                backStack = listOf(Destination.Catalog)
            } else {
                backStack = backStack + newDestination
            }
        },
        {
            if (currentDestination is Destination.PaymentSuccess) {
                backStack = listOf(Destination.Catalog)
            } else if (backStack.size > 1) {
                backStack = backStack.dropLast(1)
            } else {
                backStack = listOf(Destination.Catalog)
            }
        }
    )
}

package qmul.marketplace.navigation.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import qmul.marketplace.navigation.Destination

/**
 * Standard Material 3 NavigationBar component shared across top-level mobile destinations without extra bottom insets padding.
 */
@Composable
fun MobileBottomBar(
    currentDestination: Destination,
    onNavigate: (Destination) -> Unit,
    isLoggedIn: Boolean = false,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier
    ) {
        val isHome = currentDestination is Destination.Catalog
        NavigationBarItem(
            selected = isHome,
            onClick = { onNavigate(Destination.Catalog) },
            icon = {
                Icon(
                    imageVector = if (isHome) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = "Home",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = {
                Text(
                    text = "Home",
                    fontSize = 10.sp,
                    fontWeight = if (isHome) FontWeight.Bold else FontWeight.Medium
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF0F172A),
                selectedTextColor = Color(0xFF0F172A),
                indicatorColor = Color(0xFFF1F5F9),
                unselectedIconColor = Color(0xFF94A3B8),
                unselectedTextColor = Color(0xFF94A3B8)
            )
        )

        val isSearch = currentDestination is Destination.Search
        NavigationBarItem(
            selected = isSearch,
            onClick = { onNavigate(Destination.Search) },
            icon = {
                Icon(
                    imageVector = if (isSearch) Icons.Filled.Search else Icons.Outlined.Search,
                    contentDescription = "Search",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = {
                Text(
                    text = "Search",
                    fontSize = 10.sp,
                    fontWeight = if (isSearch) FontWeight.Bold else FontWeight.Medium
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF0F172A),
                selectedTextColor = Color(0xFF0F172A),
                indicatorColor = Color(0xFFF1F5F9),
                unselectedIconColor = Color(0xFF94A3B8),
                unselectedTextColor = Color(0xFF94A3B8)
            )
        )

        val isBasket = currentDestination is Destination.Basket
        NavigationBarItem(
            selected = isBasket,
            onClick = { onNavigate(Destination.Basket) },
            icon = {
                Icon(
                    imageVector = if (isBasket) Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart,
                    contentDescription = "Basket",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = {
                Text(
                    text = "Basket",
                    fontSize = 10.sp,
                    fontWeight = if (isBasket) FontWeight.Bold else FontWeight.Medium
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF0F172A),
                selectedTextColor = Color(0xFF0F172A),
                indicatorColor = Color(0xFFF1F5F9),
                unselectedIconColor = Color(0xFF94A3B8),
                unselectedTextColor = Color(0xFF94A3B8)
            )
        )

        if (isLoggedIn) {
            val isOrders = currentDestination is Destination.Orders
            NavigationBarItem(
                selected = isOrders,
                onClick = { onNavigate(Destination.Orders) },
                icon = {
                    Icon(
                        imageVector = if (isOrders) Icons.Filled.Person else Icons.Outlined.Person,
                        contentDescription = "My Orders",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = "My Orders",
                        fontSize = 10.sp,
                        fontWeight = if (isOrders) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF0F172A),
                    selectedTextColor = Color(0xFF0F172A),
                    indicatorColor = Color(0xFFF1F5F9),
                    unselectedIconColor = Color(0xFF94A3B8),
                    unselectedTextColor = Color(0xFF94A3B8)
                )
            )
        } else {
            val isLogin = currentDestination is Destination.Login
            NavigationBarItem(
                selected = isLogin,
                onClick = { onNavigate(Destination.Login) },
                icon = {
                    Icon(
                        imageVector = if (isLogin) Icons.Filled.Person else Icons.Outlined.Person,
                        contentDescription = "Log In",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = "Log In",
                        fontSize = 10.sp,
                        fontWeight = if (isLogin) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF0F172A),
                    selectedTextColor = Color(0xFF0F172A),
                    indicatorColor = Color(0xFFF1F5F9),
                    unselectedIconColor = Color(0xFF94A3B8),
                    unselectedTextColor = Color(0xFF94A3B8)
                )
            )
        }
    }
}

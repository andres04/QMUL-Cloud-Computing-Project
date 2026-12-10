package qmul.marketplace.presentation.catalog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import qmul.marketplace.domain.model.Role
import qmul.marketplace.domain.model.User

private val SortIconVector: ImageVector
    get() = ImageVector.Builder(
        name = "SortIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color(0xFF0F172A))) {
            moveTo(3f, 18f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-2f)
            lineTo(3f, 16f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 6f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(18f)
            lineTo(21f, 6f)
            lineTo(3f, 6f)
            close()
            moveTo(3f, 13f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(-2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            close()
        }
    }.build()

private val FilterIconVector: ImageVector
    get() = ImageVector.Builder(
        name = "FilterIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color(0xFF0F172A))) {
            moveTo(10f, 18f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 6f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(18f)
            lineTo(21f, 6f)
            lineTo(3f, 6f)
            close()
            moveTo(6f, 13f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(-2f)
            lineTo(6f, 11f)
            verticalLineToRelative(2f)
            close()
        }
    }.build()

/**
 * Universal Top Navigation Bar for Web and Mobile with statusBarsPadding on mobile, back arrow option, and unified basket/session controls.
 */
@Composable
fun CatalogTopBar(
    searchQuery: String = "",
    onSearchQueryChanged: (String) -> Unit = {},
    cartItemCount: Int = 0,
    isMobile: Boolean = false,
    showSearch: Boolean = true,
    showLoginButton: Boolean = true,
    showBackArrow: Boolean = false,
    isBasketScreen: Boolean = false,
    isDashboardScreen: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    currentUser: User? = null,
    onLoginClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onMyOrdersClick: () -> Unit = {},
    onDashboardClick: () -> Unit = {},
    onCatalogClick: () -> Unit = {},
    onBasketClick: () -> Unit = {},
    onContinueShoppingClick: () -> Unit = {},
    onMobileSortClick: (() -> Unit)? = null,
    onMobileFilterClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .then(if (isMobile) Modifier.statusBarsPadding() else Modifier)
            .padding(horizontal = if (isMobile) 12.dp else 24.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackArrow && onBackClick != null) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFF0F172A)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }

            // App Logo Icon
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF0F172A)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.ShoppingCart,
                    contentDescription = "Logo",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // App Name
            Text(
                text = "Cartera Marketplace",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.weight(1f))

            if (isMobile) {
                // Keep Filter / Sort buttons directly on the mobile top bar
                if (onMobileFilterClick != null) {
                    IconButton(
                        onClick = onMobileFilterClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = FilterIconVector,
                            contentDescription = "Filter",
                            tint = Color(0xFF0F172A),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (onMobileSortClick != null) {
                    IconButton(
                        onClick = onMobileSortClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = SortIconVector,
                            contentDescription = "Sort",
                            tint = Color(0xFF0F172A),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // 3 Vertical Dots Overflow Menu for Mobile
                var showMobileMenu by remember { mutableStateOf(false) }

                Box {
                    IconButton(
                        onClick = { showMobileMenu = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu",
                            tint = Color(0xFF0F172A),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showMobileMenu,
                        onDismissRequest = { showMobileMenu = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        if (currentUser != null) {
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Person,
                                            contentDescription = "User",
                                            tint = Color(0xFF0F172A),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = currentUser.username,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color(0xFF0F172A)
                                        )
                                    }
                                },
                                onClick = {},
                                enabled = false
                            )

                            HorizontalDivider(color = Color(0xFFF1F5F9))

                            if (currentUser.role == Role.MERCHANT) {
                                if (isDashboardScreen) {
                                    DropdownMenuItem(
                                        text = { Text("Catalog", fontSize = 13.sp, color = Color(0xFF0F172A)) },
                                        onClick = {
                                            showMobileMenu = false
                                            onCatalogClick()
                                        }
                                    )
                                } else {
                                    DropdownMenuItem(
                                        text = { Text("Merchant Dashboard", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0891B2)) },
                                        onClick = {
                                            showMobileMenu = false
                                            onDashboardClick()
                                        }
                                    )
                                }
                            }

                            DropdownMenuItem(
                                text = { Text("My Orders", fontSize = 13.sp, color = Color(0xFF0F172A)) },
                                onClick = {
                                    showMobileMenu = false
                                    onMyOrdersClick()
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Basket ($cartItemCount)", fontSize = 13.sp, color = Color(0xFF0F172A)) },
                                onClick = {
                                    showMobileMenu = false
                                    onBasketClick()
                                }
                            )

                            HorizontalDivider(color = Color(0xFFF1F5F9))

                            DropdownMenuItem(
                                text = { Text("Log out", fontSize = 13.sp, color = Color.Red, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    showMobileMenu = false
                                    onLogoutClick()
                                }
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text("Basket ($cartItemCount)", fontSize = 13.sp, color = Color(0xFF0F172A)) },
                                onClick = {
                                    showMobileMenu = false
                                    onBasketClick()
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Log in", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A)) },
                                onClick = {
                                    showMobileMenu = false
                                    onLoginClick()
                                }
                            )
                        }
                    }
                }
            } else {
                // Desktop Basket / Continue Shopping Button
                if (isBasketScreen) {
                    OutlinedButton(
                        onClick = onContinueShoppingClick,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text(
                            text = "Continue shopping",
                            color = Color(0xFF0F172A),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onBasketClick,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingCart,
                            contentDescription = "Basket",
                            tint = Color(0xFF0F172A),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (cartItemCount > 0) "Basket ($cartItemCount)" else "Basket",
                            color = Color(0xFF0F172A),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Desktop User Session Button / Dropdown Controls
                if (currentUser != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFF1F5F9))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "User Profile",
                                tint = Color(0xFF0F172A),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = currentUser.username,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color(0xFF0F172A)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (currentUser.role == Role.MERCHANT) {
                        if (isDashboardScreen) {
                            OutlinedButton(
                                onClick = onCatalogClick,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text(
                                    text = "Catalog",
                                    color = Color(0xFF0F172A),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Button(
                                onClick = onDashboardClick,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0891B2)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text(
                                    text = "Dashboard",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    OutlinedButton(
                        onClick = onMyOrdersClick,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text(
                            text = "My orders",
                            color = Color(0xFF0F172A),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = onLogoutClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text(
                            text = "Log out",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (showLoginButton) {
                    Button(
                        onClick = onLoginClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text(
                            text = "Log in",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Optional Search Bar Below Logo Bar
        if (showSearch) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                placeholder = {
                    Text(
                        text = "Search ceramics, prints, vintage denim...",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search Icon",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF8FAFC),
                    unfocusedContainerColor = Color(0xFFF8FAFC),
                    focusedBorderColor = Color(0xFFCBD5E1),
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            )
        }
    }
}

@Preview
@Composable
private fun CatalogTopBarPreview() {
    MaterialTheme {
        CatalogTopBar(
            searchQuery = "",
            cartItemCount = 3,
            isMobile = false,
            currentUser = User("1", "bob", "token", Role.MERCHANT)
        )
    }
}

package qmul.marketplace.presentation.catalog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import qmul.marketplace.domain.model.ProductFilter

/**
 * Filter sidebar component with Category, Autocomplete Colors Chips, RangeSlider, and Rating.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSidebar(
    modifier: Modifier = Modifier,
    filter: ProductFilter = ProductFilter(),
    maxAvailablePrice: Double = 50000.0,
    availableColors: List<String> = emptyList(),
    onApplyFilter: (ProductFilter) -> Unit
) {
    val maxPriceFloat = maxAvailablePrice.toFloat().coerceAtLeast(100f)

    var selectedCategories by remember(filter) {
        mutableStateOf(
            when {
                filter.categories.isNotEmpty() -> filter.categories
                !filter.category.isNullOrBlank() -> setOf(filter.category)
                else -> emptySet()
            }
        )
    }

    var selectedColors by remember(filter) { mutableStateOf(filter.colors) }
    var colorInputText by remember { mutableStateOf("") }
    var isDropdownExpanded by remember { mutableStateOf(false) }

    val fallbackColors = listOf(
        "Gold", "Gris Perle", "Black", "Bleu du Nord", "Chocolat",
        "Etoupe", "Rose Tea", "Chai", "Swift", "Togo", "Clemence", "Ostrich", "Lizard"
    )

    val dbColors = remember(availableColors) {
        (availableColors + fallbackColors).distinct().sorted()
    }

    val colorSuggestions = remember(colorInputText, selectedColors, dbColors) {
        if (colorInputText.isBlank()) {
            dbColors.filterNot { it in selectedColors }
        } else {
            dbColors.filter {
                it.contains(colorInputText, ignoreCase = true) && it !in selectedColors
            }
        }
    }

    var priceRange by remember(filter, maxPriceFloat) {
        mutableStateOf(
            (filter.minPrice?.toFloat() ?: 0f)..(filter.maxPrice?.toFloat() ?: maxPriceFloat)
        )
    }
    var selectedRating by remember(filter) { mutableStateOf(filter.rating ?: 1.0) }

    Column(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        // Title
        Text(
            text = "Filters",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color(0xFF0F172A)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Category / Material Section
        Text(
            text = "Leather / Material",
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(8.dp))

        listOf("Togo", "Swift", "Clemence", "Ostrich", "Lizard").forEach { cat ->
            val isChecked = cat in selectedCategories
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedCategories = if (isChecked) {
                            selectedCategories - cat
                        } else {
                            selectedCategories + cat
                        }
                    }
                    .padding(vertical = 2.dp)
            ) {
                Checkbox(
                    checked = isChecked,
                    onCheckedChange = { checked ->
                        selectedCategories = if (checked) {
                            selectedCategories + cat
                        } else {
                            selectedCategories - cat
                        }
                    },
                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFF1E293B))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = cat,
                    fontSize = 12.sp,
                    color = Color(0xFF1E293B)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 1.dp)
        Spacer(modifier = Modifier.height(12.dp))

        // Color Section (Autocomplete & Chips with X button)
        Text(
            text = "Colors",
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Autocomplete Color Input
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = colorInputText,
                onValueChange = {
                    colorInputText = it
                    isDropdownExpanded = true
                },
                placeholder = { Text("Search color...", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                singleLine = true,
                textStyle = TextStyle(fontSize = 12.sp, color = Color(0xFF0F172A)),
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    if (colorInputText.isNotEmpty()) {
                        IconButton(
                            onClick = { colorInputText = "" },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color(0xFF64748B))
                        }
                    }
                }
            )

            DropdownMenu(
                expanded = isDropdownExpanded && colorSuggestions.isNotEmpty(),
                onDismissRequest = { isDropdownExpanded = false },
                modifier = Modifier
                    .width(220.dp)
                    .background(Color.White)
            ) {
                colorSuggestions.forEach { colorSuggestion ->
                    DropdownMenuItem(
                        text = { Text(colorSuggestion, fontSize = 12.sp, color = Color(0xFF0F172A)) },
                        onClick = {
                            selectedColors = selectedColors + colorSuggestion
                            colorInputText = ""
                            isDropdownExpanded = false
                        }
                    )
                }
            }
        }

        // Color Chips list with 'X' button
        if (selectedColors.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                selectedColors.forEach { colorName ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF1F5F9))
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(16.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = colorName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0F172A)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove $colorName",
                                tint = Color(0xFF64748B),
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable {
                                        selectedColors = selectedColors - colorName
                                    }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 1.dp)
        Spacer(modifier = Modifier.height(12.dp))

        // Price Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Price range",
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = Color(0xFF64748B)
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "£${priceRange.start.toInt()} – £${priceRange.endInclusive.toInt()}",
                fontSize = 11.sp,
                color = Color(0xFF64748B)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        RangeSlider(
            value = priceRange,
            onValueChange = { priceRange = it },
            valueRange = 0f..maxPriceFloat,
            startThumb = {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .background(Color.White, CircleShape)
                        .border(2.dp, Color(0xFF1E293B), CircleShape)
                )
            },
            endThumb = {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .background(Color.White, CircleShape)
                        .border(2.dp, Color(0xFF1E293B), CircleShape)
                )
            },
            track = { rangeSliderState ->
                SliderDefaults.Track(
                    rangeSliderState = rangeSliderState,
                    colors = SliderDefaults.colors(
                        activeTrackColor = Color(0xFF1E293B),
                        inactiveTrackColor = Color(0xFFE2E8F0),
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent
                    ),
                    thumbTrackGapSize = 0.dp,
                    trackInsideCornerSize = 0.dp,
                    drawStopIndicator = null,
                    modifier = Modifier.height(3.dp)
                )
            }
        )

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 1.dp)
        Spacer(modifier = Modifier.height(12.dp))

        // Rating Section
        Text(
            text = "Min Rating",
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 1..5) {
                Icon(
                    imageVector = if (i <= selectedRating) Icons.Filled.Star else Icons.Outlined.Star,
                    contentDescription = "Rating Filter Star",
                    tint = if (i <= selectedRating) Color(0xFF0F172A) else Color(0xFF94A3B8),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { selectedRating = i.toDouble() }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Apply filters Button
        Button(
            onClick = {
                onApplyFilter(
                    ProductFilter(
                        category = selectedCategories.firstOrNull(),
                        categories = selectedCategories,
                        colors = selectedColors,
                        minPrice = priceRange.start.toDouble(),
                        maxPrice = priceRange.endInclusive.toDouble(),
                        rating = selectedRating
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = "Apply filters",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview
@Composable
private fun FilterSidebarPreview() {
    MaterialTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            FilterSidebar(onApplyFilter = {})
        }
    }
}

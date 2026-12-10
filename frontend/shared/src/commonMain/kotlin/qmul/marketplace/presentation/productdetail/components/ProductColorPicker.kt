package qmul.marketplace.presentation.productdetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import qmul.marketplace.domain.model.ProductColor

/**
 * Interactive color selector widget matching wireframe: "Colour — [SelectedColor]" title and circle swatches.
 */
@Composable
fun ProductColorPicker(
    colors: List<ProductColor>,
    selectedColor: String,
    onColorSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (colors.isEmpty()) return

    val activeColorName = if (selectedColor.isNotBlank()) selectedColor else colors.first().name

    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Colour — ",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF64748B)
            )
            Text(
                text = activeColorName,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            colors.forEach { color ->
                val isSelected = color.name.equals(activeColorName, ignoreCase = true)
                val parsedColor = parseHexColor(color.hexColor)

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(parsedColor)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) Color(0xFF0F172A) else Color(0xFFCBD5E1),
                            shape = CircleShape
                        )
                        .clickable { onColorSelected(color.name) }
                )
            }
        }
    }
}

private fun parseHexColor(hex: String): Color {
    val cleanHex = hex.removePrefix("#")
    return try {
        val colorInt = cleanHex.toLong(16)
        if (cleanHex.length == 6) {
            Color(colorInt or 0xFF000000)
        } else {
            Color(colorInt)
        }
    } catch (_: Exception) {
        Color(0xFF0F172A)
    }
}

@Preview
@Composable
private fun ProductColorPickerPreview() {
    MaterialTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ProductColorPicker(
                colors = listOf(
                    ProductColor("Midnight Black", "#0F172A"),
                    ProductColor("Chalk White", "#F1F5F9"),
                    ProductColor("Teal Blue", "#0E7490"),
                    ProductColor("Deep Purple", "#6B21A8")
                ),
                selectedColor = "Midnight Black",
                onColorSelected = {}
            )
        }
    }
}

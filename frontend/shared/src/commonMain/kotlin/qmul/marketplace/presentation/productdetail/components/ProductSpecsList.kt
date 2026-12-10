package qmul.marketplace.presentation.productdetail.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Specifications list component rendering key product details matching wireframe (Colour, Size, Delivery, Returns, Warranty, Financing).
 */
@Composable
fun ProductSpecsList(
    colorName: String? = null,
    sizeInfo: String? = null,
    deliveryInfo: String = "",
    returnPolicy: String = "",
    warranty: String = "",
    financing: String = "",
    modifier: Modifier = Modifier
) {
    val items = buildList {
        colorName?.takeIf { it.isNotBlank() }?.let { add("Colour" to it) }
        sizeInfo?.takeIf { it.isNotBlank() }?.let { add("Size" to it) }
        if (deliveryInfo.isNotBlank()) add("Delivery" to deliveryInfo)
        if (returnPolicy.isNotBlank()) add("Returns" to returnPolicy)
        if (warranty.isNotBlank()) add("Warranty" to warranty)
        if (financing.isNotBlank()) add("Financing" to financing)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        items.forEach { (label, value) ->
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF64748B)
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = value,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            }
        }
    }
}

@Preview
@Composable
private fun ProductSpecsListPreview() {
    MaterialTheme {
        ProductSpecsList(
            colorName = "Gold",
            sizeInfo = "35 cm",
            deliveryInfo = "Free 2-day, arrives Thu, Mar 12",
            returnPolicy = "30-day, no questions asked",
            warranty = "2-year limited",
            financing = "4 × £62.25 interest-free"
        )
    }
}

package qmul.marketplace.domain.model

/**
 * Domain model representing comprehensive details of a marketplace product.
 */
data class ProductColor(
    val name: String,
    val hexColor: String
)

data class ProductDetail(
    val id: String,
    val title: String,
    val brand: String,
    val price: Double,
    val originalPrice: Double? = null,
    val discountPercentage: Int? = null,
    val rating: Double,
    val reviewCount: Int,
    val description: String,
    val colorName: String? = null,
    val sizeInfo: String? = null,
    val colors: List<ProductColor> = emptyList(),
    val images: List<String> = emptyList(),
    val category: String,
    val merchantName: String = "Northwind Audio",
    val stock: Int = 10,
    val stockStatus: String = "In stock — ships today",
    val deliveryInfo: String = "Free 2-day, arrives Thu, Mar 12",
    val returnPolicy: String = "30-day, no questions asked",
    val warranty: String = "2-year limited",
    val financing: String = "4 × £62.25 interest-free"
) {
    fun toProduct(): Product {
        return Product(
            id = id,
            title = title,
            price = price,
            rating = rating,
            imageUrl = images.firstOrNull() ?: "",
            category = category,
            merchantName = merchantName,
            stock = stock
        )
    }
}

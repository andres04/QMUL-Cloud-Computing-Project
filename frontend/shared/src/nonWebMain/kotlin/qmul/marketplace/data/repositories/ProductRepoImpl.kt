package qmul.marketplace.data.repositories

import qmul.marketplace.data.db.ProductDao
import qmul.marketplace.data.db.ProductEntity
import qmul.marketplace.data.network.ProductApi
import qmul.marketplace.domain.model.Product
import qmul.marketplace.domain.model.ProductColor
import qmul.marketplace.domain.model.ProductDetail
import qmul.marketplace.domain.model.ProductFilter
import qmul.marketplace.domain.model.ProductPage
import qmul.marketplace.domain.repository.ProductRepository

private val sampleImages = listOf(
    "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=600&auto=format&fit=crop",
    "https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?w=600&auto=format&fit=crop",
    "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=600&auto=format&fit=crop",
    "https://images.unsplash.com/photo-1535632066927-ab7c9ab60908?w=600&auto=format&fit=crop",
    "https://images.unsplash.com/photo-1615865417491-9941019fbc00?w=600&auto=format&fit=crop"
)

class ProductRepoImpl(
    private val productApi: ProductApi,
    private val productDao: ProductDao
) : ProductRepository {

    private val fallbackMockProducts = listOf(
        Product("1", "Speckled Stoneware Mug", 28.00, 5.0, sampleImages[0], "Ceramics"),
        Product("2", "Linen Throw Blanket", 74.00, 4.0, sampleImages[1], "Home & living"),
        Product("3", "Riso Print — Coastal Fog", 42.00, 5.0, sampleImages[2], "Prints"),
        Product("4", "Brass Hoop Earrings", 36.00, 4.0, sampleImages[3], "Jewellery"),
        Product("5", "Walnut Serving Board", 58.00, 5.0, sampleImages[4], "Ceramics")
    )

    override suspend fun getProducts(
        query: String?,
        filter: ProductFilter?,
        sortBy: String?,
        page: Int,
        pageSize: Int
    ): Result<ProductPage> {
        return runCatching {
            try {
                val apiResponse = productApi.fetchProducts(
                    query = query,
                    category = filter?.category,
                    minPrice = filter?.minPrice,
                    maxPrice = filter?.maxPrice,
                    rating = filter?.rating,
                    sortBy = sortBy,
                    page = page,
                    pageSize = pageSize
                )

                val domainProducts = apiResponse.results.map { it.toDomain() }

                val filteredProducts = domainProducts.filter { product ->
                    val matchesMinPrice = filter?.minPrice == null || product.price >= filter.minPrice
                    val matchesMaxPrice = filter?.maxPrice == null || product.price <= filter.maxPrice
                    val matchesRating = filter?.rating == null || product.rating >= filter.rating
                    val matchesColor = when {
                        filter?.colors?.isNotEmpty() == true -> {
                            filter.colors.any { col ->
                                product.title.contains(col, ignoreCase = true) ||
                                product.category.equals(col, ignoreCase = true)
                            }
                        }
                        else -> true
                    }
                    val matchesCategory = when {
                        filter?.categories?.isNotEmpty() == true -> {
                            filter.categories.any { cat ->
                                product.category.equals(cat, ignoreCase = true) ||
                                product.title.contains(cat, ignoreCase = true)
                            }
                        }
                        !filter?.category.isNullOrBlank() -> {
                            product.category.equals(filter.category, ignoreCase = true) ||
                            product.title.contains(filter.category, ignoreCase = true)
                        }
                        else -> true
                    }

                    matchesMinPrice && matchesMaxPrice && matchesRating && matchesColor && matchesCategory
                }

                val totalItems = apiResponse.count
                val effectivePageSize = if (pageSize <= 0) 8 else pageSize
                val totalPages = maxOf(1, (totalItems + effectivePageSize - 1) / effectivePageSize)
                val maxPriceInData = filteredProducts.maxOfOrNull { it.price } ?: 50000.0

                if (filteredProducts.isNotEmpty()) {
                    productDao.insertProducts(filteredProducts.map { ProductEntity.fromDomain(it) })
                }

                ProductPage(
                    products = filteredProducts,
                    currentPage = page,
                    totalPages = totalPages,
                    totalItems = totalItems,
                    maxAvailablePrice = maxPriceInData
                )
            } catch (e: Exception) {
                val cachedEntities = productDao.getAllProducts()
                val products = if (cachedEntities.isNotEmpty()) {
                    cachedEntities.map { it.toDomain() }
                } else {
                    fallbackMockProducts
                }
                ProductPage(
                    products = products,
                    currentPage = 1,
                    totalPages = 1,
                    totalItems = products.size,
                    maxAvailablePrice = 300.0
                )
            }
        }
    }

    override suspend fun getProductById(id: String): Result<ProductDetail> {
        return runCatching {
            val dto = try {
                productApi.fetchProductById(id)
            } catch (e: Exception) {
                null
            }

            if (dto != null) {
                val product = dto.toDomain()
                val originalPrice = (product.price * 1.2).let { (it * 100).toInt() / 100.0 }
                ProductDetail(
                    id = product.id,
                    title = product.title,
                    brand = "Hermès",
                    price = product.price,
                    originalPrice = originalPrice,
                    discountPercentage = 15,
                    rating = 3.0,
                    reviewCount = 120,
                    description = "Authentic luxury item. Condition: ${dto.condition ?: "Pre-owned"}, Leather: ${dto.leather ?: "Leather"}.",
                    colorName = dto.color ?: "Gold",
                    sizeInfo = dto.size?.let { "$it cm" } ?: "35 cm",
                    colors = listOf(
                        ProductColor(dto.color ?: "Gold", "#D4AF37"),
                        ProductColor("Noir", "#000000")
                    ),
                    images = listOf(product.imageUrl),
                    category = product.category,
                    stockStatus = "In stock — ships today",
                    deliveryInfo = "Free 2-day express shipping",
                    returnPolicy = "30-day return policy",
                    warranty = "100% Authenticity Guarantee",
                    financing = "4 interest-free payments available"
                )
            } else {
                val mock = fallbackMockProducts.find { it.id == id } ?: fallbackMockProducts.first()
                ProductDetail(
                    id = mock.id,
                    title = mock.title,
                    brand = "QMUL Merchant",
                    price = mock.price,
                    originalPrice = mock.price * 1.2,
                    discountPercentage = 17,
                    rating = 3.0,
                    reviewCount = 50,
                    description = "Luxury craft product from QMUL Marketplace.",
                    colorName = "Gold",
                    sizeInfo = "35 cm",
                    colors = listOf(ProductColor("Default", "#000000")),
                    images = listOf(mock.imageUrl),
                    category = mock.category,
                    stockStatus = "In stock",
                    deliveryInfo = "Standard delivery",
                    returnPolicy = "30-day return policy",
                    warranty = "1-year warranty",
                    financing = "Interest-free financing available"
                )
            }
        }
    }
}

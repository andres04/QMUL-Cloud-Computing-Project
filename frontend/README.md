# Cartera Marketplace — Frontend (Kotlin Multiplatform & Compose Multiplatform)

**Cartera Marketplace** is a cross-platform luxury handbag e-commerce and marketplace application. This project is built using **Kotlin Multiplatform (KMP)** and **Compose Multiplatform**, sharing 100% of business logic and UI code across **Android**, **Web (Kotlin/Wasm)**, **Desktop (JVM)**, and **iOS**.

---

## 🚀 Key Features

### 1. Catalog & Inventory
- **Dynamic Pagination**: Smooth product catalog loading connected to the Django REST API with 8 products per page and full support for 13+ pages.
- **Advanced Filters**: Filtering by leather/material (*Togo*, *Swift*, *Clemence*, *Ostrich*, *Lizard*), interactive color autocomplete, price range slider, and sorting (*Price: Low to High*, *Price: High to Low*, *Newest arrivals*).
- **Shimmer Loading Animation**: Skeleton loading brush animations powered by Coil 3 during asynchronous product image downloads.

### 2. Hybrid Shopping Basket (Online & Offline)
- **Anonymous Mode (Offline)**: Persistent local storage using `localStorage` / `SessionStorage`.
- **Authenticated Mode (Online)**: Real-time synchronization with PostgreSQL database via Django REST API (`/inventory/cart/`).
- **Quantity Controls & Loading Indicators**: Dynamic quantity adjustments, live total price recalculations, and circular progress spinners on action buttons.

### 3. Checkout & Receipts
- Real-time credit card validation (16 digits, MM/YY expiry, CVV) and UK shipping address validation.
- Atomic cart conversion into an **Official Order** in PostgreSQL with financial breakdown and order receipt assignment (`#UK-X`).

### 4. Order History (`My Orders`)
- Comprehensive purchase history per user.
- Detailed breakdown of purchased items, unit prices, delivery addresses, and product thumbnail images.

### 5. Merchant Dashboard
- **List View Layout**: Structured list of products managed by the merchant's store.
- **Product CRUD**: Creation and editing modal (`ProductEditorDialog`) to update title, price, category, image URL, and real stock quantity.
- **Sales History (`Purchased Items`)**: Informative modal displaying cumulative sales metrics (Total Units Sold & Total Revenue) and a list of customer transactions (`@username`, order ID, date, quantity, and total).
- **History Protection**: Automatic product deactivation (`stock = 0`) instead of hard deletion when a product has existing purchase records.

### 6. Authentication & Session Management
- Authentication powered by **JWT (SimpleJWT)**.
- **Long-Lived Tokens**: 7-day Access Token and 30-day Refresh Token.
- **Silent Token Refresh**: Automatic background session renewal upon 401 Unauthorized responses.
- **Smart Navigation Redirection**: Automatic redirection to Login upon session expiration and return to the previous destination after logging in.

---

## 🏗️ Frontend Architecture

The project follows **Clean Architecture** principles structured under the **MVI (Model-View-Intent)** pattern:

```text
shared/src/commonMain/kotlin/qmul/marketplace/
├── domain/                      # Core Layer (Pure Kotlin, framework-agnostic)
│   ├── model/                   # Domain models (Product, CartItem, OrderDetail, User, ProductSaleItem)
│   ├── repository/              # Repository interfaces & contracts
│   ├── usecase/                 # Atomic use cases (AddToCartUseCase, GetOrdersUseCase, etc.)
│   └── di/                      # Domain Koin Module (DomainDI.kt)
├── data/                        # Data Layer & External Integration
│   ├── network/                 # Ktor Client API Services (AuthApi, CartApi, OrderApi, ProductApi) & DTOs
│   ├── storage/                 # Cross-platform local persistence (SessionStorage)
│   ├── repositories/            # Repository implementations (AuthRepositoryImpl, CartRepositoryImpl, etc.)
│   └── DataDI.kt                # Data Koin Module with central baseUrl injection
├── presentation/                # MVI Presentation Layer
│   ├── catalog/                 # Catalog feature (State, Events, ViewModel, Screens & Components)
│   ├── basket/                  # Basket feature (State, Events, ViewModel, Screens)
│   ├── checkout/                # Checkout & Payment Success feature
│   ├── login/ & signup/         # Authentication features
│   ├── merchant/                # Merchant Dashboard feature & Dialogs
│   └── orders/                  # Orders & Order Detail feature
└── navigation/                  # Type-safe navigation (Destinations.kt, NavGraph.kt)
```

---

## 👥 Test Roles & Users

To test the application workflows, use the following pre-configured user credentials:

| Role | Username | Password | Access & Permissions |
| :--- | :--- | :--- | :--- |
| **Customer (`CUSTOMER`)** | `alice` | `123456` | Browse catalog, add items to online cart, complete checkout, and view purchase history. |
| **Merchant (`MERCHANT`)** | `bob` | `123456` | Full access to **Merchant Dashboard**, product CRUD operations, stock management, and customer purchase history (`Purchased Items`). |

---

## 🌐 Deployed Services & Centralized URLs

All REST API network requests are centralized through Koin DI (`named("baseUrl")`) in `DataDI.kt`:

- **Centralized REST API (GCP - HTTPS)**: `https://34-95-105-139.sslip.io`
  - **Product Catalog**: `https://34-95-105-139.sslip.io/inventory/`
  - **Authentication / Login**: `https://34-95-105-139.sslip.io/accounts/login/`
  - **Shopping Cart**: `https://34-95-105-139.sslip.io/inventory/cart/`
  - **Order History**: `https://34-95-105-139.sslip.io/inventory/orders/`

- **Local Web Frontend (Nginx)**: `http://localhost:8080/`

---

## 💻 Running the Project Locally

### Prerequisites
- **JDK 17** or higher.
- **Android Studio (2024.1+)** with Kotlin Multiplatform plugin.
- **Node.js** (managed automatically by Gradle for Kotlin/Wasm).

### Platform Execution Commands

#### 1. WebAssembly (`wasmJs`)
```bash
# Start WebAssembly development server (Hot Reload):
./gradlew :webApp:wasmJsBrowserDevelopmentRun

# Generate Binaryen-optimized production distribution:
./gradlew :webApp:wasmJsBrowserDistribution
```

#### 2. Desktop (`JVM`)
```bash
# Run desktop application:
./gradlew :desktopApp:run

# Run desktop with Hot Reload:
./gradlew :desktopApp:hotRun --auto
```

#### 3. Android Application
```bash
# Assemble debug APK:
./gradlew :androidApp:assembleDebug
```

#### 4. iOS Application
Open the `/iosApp` directory in **Xcode** and click **Run** selecting an iOS simulator or connected device.

---

## 🧪 Running Unit Tests

To verify domain use cases, repositories, and ViewModels:

```bash
# WebAssembly tests:
./gradlew :shared:wasmJsTest

# Android tests:
./gradlew :shared:testAndroidHostTest

# Desktop JVM tests:
./gradlew :shared:jvmTest
```

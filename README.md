# QMUL CloudComputing Luxury Bag Inventory

A Django REST Framework (DRF) backend service that ingests luxury bag inventory data from the [BirkinBagStock Public API](https://birkinbagstock.com/api/v1/inventory) into PostgreSQL, enforces role-based CRUD permissions across **Superusers**, **Merchants**, and **Customers**, provides persistent **Shopping Basket / Cart** and **Checkout / Order** endpoints, and includes a superuser-only admin dashboard for visualizing users, baskets, orders, and catalog ownership.

---

## Table of Contents
- [Architecture & Project Structure](#architecture--project-structure)
- [User Roles & Permissions](#user-roles--permissions)
- [Tech Stack](#tech-stack)
- [Local Setup & Installation](#local-setup--installation)
- [Running Inventory and Accounts Tests](#running-inventory-and-accounts-tests)
- [Data Ingestion & Merchant Distribution](#data-ingestion--merchant-distribution)
- [API Endpoints Reference](#api-endpoints-reference)
  - [1. Authentication & User Management (`/accounts/`)](#1-authentication--user-management-accounts)
  - [2. Product Inventory (`/inventory/`)](#2-product-inventory-inventory)
  - [3. Shopping Basket / Cart (`/inventory/cart/`)](#3-shopping-basket--cart-inventorycart)
  - [4. Checkout & Orders (`/inventory/orders/`)](#4-checkout--orders-inventoryorders)
- [Testing with `curl`](#testing-with-curl)
- [Superuser Admin Dashboard](#superuser-admin-dashboard)
- [Cloud Database Migration (PostgreSQL Dump & Restore)](#cloud-database-migration-postgresql-dump--restore)

---

## Architecture & Project Structure

```text
QMUL-Cloud-Computing-Project/
├── manage.py
├── requirements.txt            # Python project dependencies
├── ecommerce/                  # Main project configuration (settings.py, urls.py)
├── accounts/                   # Custom User model, role groups, JWT auth & user management API
│   ├── models.py               # User model with role choices & automatic Django Group sync
│   ├── serializers.py          # Registration & user profile serializers
│   ├── views.py                # Public registration & superuser user management endpoints
│   ├── urls.py                 # /accounts/* routes
│   └── admin.py                # Role-badged UserAdmin with owned product counts
└── inventory/                  # Product catalog, shopping cart, checkout/orders, API sync & Admin
    ├── models.py               # Product, Cart, CartItem, Order, and OrderItem models
    ├── permissions.py          # Object-level role permissions (Superuser, Merchant, Customer)
    ├── serializers.py          # Product, Cart, CartItem, Order, and OrderItem serializers
    ├── views.py                # ProductViewSet, CartViewSet (including checkout), & OrderViewSet
    ├── urls.py                 # /inventory/*, /inventory/cart/*, and /inventory/orders/* routes
    ├── admin.py                # Visual ProductAdmin, CartAdmin & OrderAdmin for superusers
    └── management/
        └── commands/
            └── sync_inventory.py  # Custom command to pull & upsert external API data into PostgreSQL
```

---

## User Roles & Permissions

All users are automatically assigned to a matching Django `Group` (`customer`, `merchant`, or `superuser`) upon creation or update.

| Role | Product Read (`GET`) | Product Create (`POST`) | Product Update/Delete (`PATCH`/`PUT`/`DELETE`) | Shopping Cart & Checkout | Orders | User Management | Django Admin (`/admin/`) |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Unauthenticated** | All products | No | No | No | No | Register (`customer`/`merchant` only) | No |
| **Customer** | All products | Own products | Own products only | Own cart & checkout | View own orders | No | No |
| **Merchant** | All products | Own products | Own products only | Own cart & checkout | View own orders | No | No |
| **Superuser** | All products | All products | **All products** | Own cart & checkout | **View all & update status** | Full CRUD on all users | **Full visual access** |

---

## Tech Stack

- **Framework:** Django & Django REST Framework (DRF)
- **Authentication:** JSON Web Tokens (`djangorestframework-simplejwt`) + Session Auth
- **Database:** PostgreSQL (`psycopg`)
- **Filtering & Search:** `django-filter`, DRF `SearchFilter`, DRF `OrderingFilter`
- **External Data Source:** `https://birkinbagstock.com/api/v1/inventory`

---

## Local Setup & Installation

### 1. Clone & Activate Virtual Environment
```bash
git clone <your-repo-url>
cd QMUL-Cloud-Computing-Project
python3 -m venv env
source env/bin/activate
```

### 2. Install Dependencies
```bash
pip install -r requirements.txt
```

### 3. Configure PostgreSQL
Create a local PostgreSQL database (default `ecommerce_db`) and ensure `DATABASES` in `ecommerce/settings.py` matches your credentials:

```python
DATABASES = {
    'default': {
        'ENGINE': 'django.db.backends.postgresql',
        'NAME': 'ecommerce_db',
        'USER': 'postgres',
        'PASSWORD': 'your_password',
        'HOST': 'localhost',
        'PORT': '5432',
    }
}
```

### 4. Apply Migrations & Create Superuser
```bash
python manage.py makemigrations
python manage.py migrate
python manage.py createsuperuser
```

### 5. Start Development Server
```bash
python manage.py runserver
```
The API will be available at `http://127.0.0.1:8000/`.

---

## Running Inventory and Accounts Tests

1. **Start PostgreSQL on Windows.** Press `Win + R`, enter `services.msc`, and press Enter. Find the installed PostgreSQL service (its name is usually similar to `postgresql-x64-16`; the version may differ), right-click it, and select **Start**. If it is already running, leave it running. If no PostgreSQL service is listed, install PostgreSQL first.

2. **Check the local connection settings.** In `ecommerce/settings.py`, confirm that `DATABASES['default']` points to your local PostgreSQL instance.

   | Setting | Current value |
   | --- | --- |
   | `HOST` | `localhost` |
   | `PORT` | `5432` |
   | `NAME` | `postgres` |
   | `USER` | `postgres` |
   | `PASSWORD` | Use the password configured locally; do not share or publish it. |

   These are defaults and may need to match the credentials configured on your machine. Use a local development database, not a production database.

3. **Allow Django to create its test database.** The PostgreSQL role configured by `USER` must have the `CREATEDB` permission. If needed, connect as a PostgreSQL administrator using `psql` or the PostgreSQL SQL Shell and grant it (replace `postgres` if you changed `USER`):

   ```sql
   ALTER ROLE postgres CREATEDB;
   ```

   Django creates a temporary database (normally named `test_<database_name>`), applies the migrations there, and removes it when the test run finishes.

4. **Activate your virtual environment.** Open PowerShell in the project directory and activate the environment where the project requirements are installed. If you created the `env` environment shown above, run:

   ```powershell
   .\env\Scripts\Activate.ps1
   ```

5. **Run both test suites.** From PowerShell in the project directory, run:

   ```powershell
   python manage.py test inventory.tests accounts.tests
   ```

   This runs the `inventory.tests` and `accounts.tests` suites (`inventory/tests.py` and `accounts/tests.py`). Django applies migrations to its temporary test database, so you do not need to migrate the development database before running these tests. You do not need a separate `.bat` file.

6. **Troubleshoot common errors.** If the connection is refused at `localhost:5432`, check that the PostgreSQL service is running and that `HOST` and `PORT` in `ecommerce/settings.py` match your local server. If Django reports that it cannot create the test database, grant `CREATEDB` to the role configured by `USER` as described above.

---

## Data Ingestion & Merchant Distribution

### Pull Inventory from External API
Run the custom management command to fetch listings (`title`, `size`, `color`, `leather`, `condition`, `price`, `image`) and upsert them into PostgreSQL using `external_id`:

```bash
python manage.py sync_inventory
```

### Split Products Across 3 Merchants
Once 3 merchant accounts exist in the database, distribute the synced catalog evenly (e.g., 99 products split 33 per merchant):

```bash
python manage.py shell -c "
from accounts.models import User
from inventory.models import Product

merchants = list(User.objects.filter(role='merchant').order_by('id')[:3])
products = list(Product.objects.all().order_by('id'))

for i, product in enumerate(products):
    product.owner = merchants[i % len(merchants)]

Product.objects.bulk_update(products, ['owner'])
for m in merchants:
    print(f'{m.username}: {Product.objects.filter(owner=m).count()} products')
"
```

---

## API Endpoints Reference

### 1. Authentication & User Management (`/accounts/`)

| Method | Endpoint | Auth Required | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/accounts/register/` | Public | Register a new `customer` or `merchant` account (`superuser` self-registration is blocked). |
| `POST` | `/accounts/login/` | Public | Exchange `username` and `password` for JWT `access` and `refresh` tokens. |
| `POST` | `/accounts/token/refresh/` | Public | Obtain a new `access` token using a valid `refresh` token. |
| `GET` | `/accounts/users/` | Superuser | List all registered users across all roles. |
| `POST` | `/accounts/users/` | Superuser | Create a new user account. |
| `GET` | `/accounts/users/<id>/` | Superuser | Retrieve details for a specific user. |
| `PATCH` / `PUT` | `/accounts/users/<id>/` | Superuser | Update a user's profile, active status, or role. |
| `DELETE` | `/accounts/users/<id>/` | Superuser | Delete a user account. |

---

### 2. Product Inventory (`/inventory/`)

| Method | Endpoint | Auth / Role Required | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/inventory/` | Public | Paginated list of all products (25 per page). |
| `POST` | `/inventory/` | Authenticated (`Customer`, `Merchant`, `Superuser`) | Create a new product; automatically assigns `owner` to the authenticated user. |
| `GET` | `/inventory/<id>/` | Public | Retrieve full details for a single product by database ID. |
| `PATCH` / `PUT` | `/inventory/<id>/` | Owner or Superuser | Update product fields (or reassign `owner` if Superuser). |
| `DELETE` | `/inventory/<id>/` | Owner or Superuser | Delete a product. |
| `POST` | `/inventory/sync/` | Superuser (`IsAdminUser`) | Trigger `sync_inventory` via API to pull fresh data from BirkinBagStock. |
| `POST` | `/inventory/split-merchants/` | Superuser (`IsAdminUser`) | Evenly distribute products across the 3 registered merchants. |

#### Query Parameters for `GET /inventory/`
- **Exact Filtering:** `?size=30`, `?color=Black`, `?leather=Togo`, `?condition=Pre-owned`
- **Keyword Search:** `?search=Birkin` (searches `title`, `color`, and `leather`)
- **Ordering:** `?ordering=price`, `?ordering=-price`, `?ordering=size`, `?ordering=-created_at`
- **Pagination:** `?page=2`

---

### 3. Shopping Basket / Cart (`/inventory/cart/`)

All cart endpoints require a valid JWT `Authorization: Bearer <ACCESS_TOKEN>` header and operate on the authenticated user's persistent cart.

| Method | Endpoint | Auth Required | Request Body | Description |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/inventory/cart/` | Authenticated | — | View current user's basket, items, `total_items`, and `total_price`. |
| `POST` | `/inventory/cart/add/` | Authenticated | `{"product_id": 1, "quantity": 1}` | Add a product to the basket (increments quantity if already present). |
| `PATCH` | `/inventory/cart/update-item/` | Authenticated | `{"product_id": 1, "quantity": 2}` | Set exact item quantity (`0` removes the item from the basket). |
| `DELETE` | `/inventory/cart/remove/<product_id>/` | Authenticated | — | Remove a specific product from the basket. |
| `DELETE` | `/inventory/cart/clear/` | Authenticated | — | Remove all items and empty the basket. |
| `POST` | `/inventory/cart/checkout/` | Authenticated | `{"shipping_address": "London"}` | Atomically converts cart items into an `Order` (`status="pending"`), snapshots purchase prices, and clears the cart. |

---

### 4. Checkout & Orders (`/inventory/orders/`)

Orders are created via `POST /inventory/cart/checkout/` with a default status of `pending` (`pending`, `paid`, `shipped`, `delivered`, `cancelled`).

| Method | Endpoint | Auth / Role Required | Request Body | Description |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/inventory/orders/` | Authenticated | — | List all orders belonging to the current user (Superusers see all orders). |
| `GET` | `/inventory/orders/<id>/` | Owner or Superuser | — | Retrieve itemized receipt (`product_title`, `price_at_purchase`, `quantity`, `subtotal`) for a specific order. |
| `PATCH` | `/inventory/orders/<id>/` | Superuser | `{"status": "paid"}` | Update order fulfillment status (`pending`, `paid`, `shipped`, `delivered`, `cancelled`). |

---

## Testing with `curl`

### 1. Register a Merchant or Customer
```bash
curl -X POST [http://127.0.0.1:8000/accounts/register/](http://127.0.0.1:8000/accounts/register/) \
  -H "Content-Type: application/json" \
  -d '{
    "username": "merchant1",
    "email": "merchant1@example.com",
    "password": "Password123!",
    "role": "merchant"
  }'
```

### 2. Login & Get JWT Access Token
```bash
curl -X POST [http://127.0.0.1:8000/accounts/login/](http://127.0.0.1:8000/accounts/login/) \
  -H "Content-Type: application/json" \
  -d '{
    "username": "merchant1",
    "password": "Password123!"
  }'
```

### 3. List & Filter Products
```bash
curl -s "[http://127.0.0.1:8000/inventory/?color=Black&size=30](http://127.0.0.1:8000/inventory/?color=Black&size=30)" | python -m json.tool
```

### 4. Create a Product (`POST`)
```bash
curl -X POST [http://127.0.0.1:8000/inventory/](http://127.0.0.1:8000/inventory/) \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Hermes Birkin 25",
    "size": 25,
    "color": "Etoupe",
    "leather": "Togo",
    "condition": "New",
    "price": "24500.00",
    "image": ""
  }'
```

### 5. Update a Product (`PATCH`)
```bash
curl -X PATCH [http://127.0.0.1:8000/inventory/1/](http://127.0.0.1:8000/inventory/1/) \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"price": "25900.00"}'
```

### 6. Delete a Product (`DELETE`)
```bash
curl -X DELETE [http://127.0.0.1:8000/inventory/1/](http://127.0.0.1:8000/inventory/1/) \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

### 7. Add Item to Basket (`POST`)
```bash
curl -X POST [http://127.0.0.1:8000/inventory/cart/add/](http://127.0.0.1:8000/inventory/cart/add/) \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "product_id": 1,
    "quantity": 1
  }'
```

### 8. View Basket (`GET`)
```bash
curl -s [http://127.0.0.1:8000/inventory/cart/](http://127.0.0.1:8000/inventory/cart/) \
  -H "Authorization: Bearer <ACCESS_TOKEN>" | python -m json.tool
```

### 9. Update Basket Item Quantity (`PATCH`)
```bash
curl -X PATCH [http://127.0.0.1:8000/inventory/cart/update-item/](http://127.0.0.1:8000/inventory/cart/update-item/) \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "product_id": 1,
    "quantity": 3
  }'
```

### 10. Remove Item or Clear Basket (`DELETE`)
```bash
# Remove single product
curl -X DELETE [http://127.0.0.1:8000/inventory/cart/remove/1/](http://127.0.0.1:8000/inventory/cart/remove/1/) \
  -H "Authorization: Bearer <ACCESS_TOKEN>"

# Clear entire basket
curl -X DELETE [http://127.0.0.1:8000/inventory/cart/clear/](http://127.0.0.1:8000/inventory/cart/clear/) \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

### 11. Checkout Cart (`POST`)
```bash
curl -X POST [http://127.0.0.1:8000/inventory/cart/checkout/](http://127.0.0.1:8000/inventory/cart/checkout/) \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "shipping_address": "Pokhara"
  }'
```

### 12. View Order History & Update Order Status
```bash
# View user's orders
curl -s [http://127.0.0.1:8000/inventory/orders/](http://127.0.0.1:8000/inventory/orders/) \
  -H "Authorization: Bearer <ACCESS_TOKEN>" | python -m json.tool

# Superuser: update order status from pending to paid/shipped
curl -X PATCH [http://127.0.0.1:8000/inventory/orders/1/](http://127.0.0.1:8000/inventory/orders/1/) \
  -H "Authorization: Bearer <SUPERUSER_ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"status": "paid"}'
```

---

## Superuser Admin Dashboard

Django Admin is locked exclusively to `is_superuser=True` accounts and is accessible in the browser at:

```text
[http://127.0.0.1:8000/admin/](http://127.0.0.1:8000/admin/)
```

Features included:
- **Users View:** Color-coded role badges (`Superuser`, `Merchant`, `Customer`), role filters, and live **Products Owned** counters per user.
- **Products View:** Inline image thumbnails, formatted currency pricing, sidebar filters (`owner`, `size`, `color`, `leather`, `condition`), and inline dropdowns to reassign product ownership between merchants.
- **Carts View:** Inspect active customer/user shopping carts, item quantities, and computed subtotals.
- **Orders View:** Inspect submitted customer orders, itemized `OrderItem` purchase snapshots, shipping addresses, and inline status dropdowns (`pending` → `paid` → `shipped` → `delivered`).

---

## Cloud Deployment (Google Kubernetes Engine)

**Live application:** https://34-95-105-139.sslip.io

| Path | Served by |
|---|---|
| `/` | Web frontend (Nginx serving the Kotlin/Compose web build) |
| `/inventory/`, `/accounts/`, `/admin/`, `/static/` | Django REST API |

### Architecture

```
Browser ──HTTPS──▶ Google Cloud HTTPS Load Balancer (Ingress, managed TLS cert)
                      ├── /            ▶ bag-web pods (Nginx frontend)
                      └── /inventory…  ▶ bag-app pods (Django + gunicorn)
                                              └── Cloud SQL Auth Proxy sidecar ──▶ Cloud SQL (PostgreSQL 16)
```

- **Cluster:** `bag-cluster`, GKE in `europe-west2-a`, with Workload Identity enabled.
- **Images:** built with Cloud Build and stored in Artifact Registry (`europe-west2-docker.pkg.dev/bag-inventory-23235/bag-repo`).
- **Backend container:** `python:3.12-slim`, served by gunicorn (2 workers × 2 threads) rather than Django's development server. Static files are collected at build time and served by WhiteNoise.

### Infrastructure files

| File | Purpose |
|---|---|
| `Dockerfile` | Backend image: dependencies, `collectstatic`, gunicorn |
| `frontend-nginx/Dockerfile` | Frontend image: Nginx serving the compiled web app |
| `infra/setup_cluster.sh` | Creates the GKE cluster, Artifact Registry and service accounts |
| `k8s/deployment.yaml` | `bag-app` Deployment with the Cloud SQL Auth Proxy sidecar and readiness probe |
| `k8s/service.yaml` | Internal ClusterIP Service for the backend (container-native load balancing via NEG) |
| `k8s/frontend.yaml` | `bag-web` Deployment (2 replicas) and its Service |
| `k8s/hpa.yaml` | Horizontal Pod Autoscaler for the backend |
| `k8s/ingress.yaml` | HTTPS load balancer routing `/` to the frontend and the API paths to Django |
| `k8s/https.yaml` | Managed TLS certificate, HTTP→HTTPS redirect and health-check config |
| `loadtest/run_load_test.sh` | Load test used to demonstrate autoscaling |

### Load balancing and autoscaling

Traffic enters through a single global HTTPS load balancer, which spreads requests across all healthy backend pods. Pods are only added to the pool once their readiness probe passes.

The Horizontal Pod Autoscaler keeps **between 2 and 5 backend pods**, adding pods when average CPU goes over **50%** and removing them when load drops. The upper limit is deliberate: the Cloud SQL tier allows only about 25 connections, and an early test with 10 pods exhausted them ("remaining connection slots are reserved" errors). Capping at 5 pods × 4 threads keeps the app within that limit.

**Load test:** `loadtest/run_load_test.sh` runs `hey` with 50 concurrent clients for 3 minutes against `/inventory/`. During the test the autoscaler scales the backend up, and with the connection cap in place **all 3,378 requests succeeded** (the first run, before the cap, had around 15,000 failures). Watch the scaling with:

```bash
kubectl get hpa bag-app --watch
kubectl get pods -l app=bag-app --watch
```

### HTTPS (Task 2.1)

- A reserved global static IP (`bag-api-ip`) is published as `34-95-105-139.sslip.io`, which gives the app a real hostname without buying a domain.
- A Google-managed certificate (`bag-cert`) provides TLS and renews automatically.
- Non-secure requests are handled with a **301 redirect** to HTTPS, configured in a FrontendConfig:

```bash
$ curl -sI http://34-95-105-139.sslip.io/ | head -3
HTTP/1.1 301 Moved Permanently
Location: https://34-95-105-139.sslip.io:443/
```

- The backend Service is ClusterIP only, so there is no plain-HTTP route into the app that bypasses the load balancer.

### Redeploying a new version

```bash
IMG=europe-west2-docker.pkg.dev/bag-inventory-23235/bag-repo/bag-app:<tag>
gcloud builds submit --tag $IMG .
kubectl set image deploy/bag-app app=$IMG
kubectl rollout status deploy/bag-app
```

Pods are replaced one at a time (rolling update), so the site stays up during a deploy. `kubectl rollout undo deploy/bag-app` rolls back.

## Cloud Database (Google Cloud SQL for PostgreSQL)

In development the app uses a local PostgreSQL database. In production, the data layer runs on **Google Cloud SQL**, so every pod on GKE shares a single managed database rather than keeping its own copy.

### Configuration

- **Instance:** `bag-db`, PostgreSQL 16, region `europe-west2` (London), project `bag-inventory-23235`.
- **Private, secure access:** the instance accepts SSL connections only and is never exposed to the app directly. Each `bag-app` pod runs the **Cloud SQL Auth Proxy** as a sidecar container, and Django connects to it on `127.0.0.1:5432` inside the pod. The proxy authenticates through **Workload Identity** using the `bag-sql-client` service account, so no database keys are stored in the image or the repository.
- **Credentials:** the database name, user and password are injected as environment variables from the Kubernetes Secret `bag-db-secret`. `settings.py` falls back to local defaults, so the project still runs on a developer machine with no changes.

### Schema and data

The cloud database is built from the codebase itself, which keeps it reproducible:

1. Django migrations (`python manage.py migrate`) create the full schema, including later migrations such as `0008_stock`.
2. The `sync_inventory` management command populates the catalogue from the external API (100 products).
3. Test accounts (customer, merchant and superuser) are created through Django's `set_password`, so all passwords are stored as PBKDF2 hashes, never in plain text.

### Role-based access control (Task 2.4)

The application does not connect as the `postgres` superuser. Separate database roles are defined in `database/db_roles.sql`:

| Role | Used by | Permissions |
|---|---|---|
| `postgres` | migrations only | create and alter tables |
| `ecommerce_app` | the running Django pods | read and write data, **no** schema changes |
| `ecommerce_readonly` | reporting and debugging | `SELECT` only |

These policies have been verified. The read-only role is denied on `INSERT`, and the app role is denied when attempting a migration, so a compromised pod cannot drop or alter tables. Grants are re-applied after each new migration so the app role can access new tables.

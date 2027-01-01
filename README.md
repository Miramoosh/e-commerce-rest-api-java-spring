# E-Commerce REST API

A Java 21 and Spring Boot REST API for a small online store. It includes stateless JWT authentication, customer and admin roles, product catalog management, shopping carts, checkout, inventory updates, and order tracking.

## Features

- Customer registration and login with BCrypt password hashing.
- Signed HS256 access tokens validated by Spring Security Resource Server.
- Role based access control: public catalog, customer cart and orders, admin product and order operations.
- Product search and pagination, with admin create, update, and soft-delete operations.
- Per-customer cart, stock validation at checkout, and order line snapshots.
- Admin order status transitions: `PLACED` → `PROCESSING` → `SHIPPED` → `DELIVERED`; `PLACED` and `PROCESSING` orders can also be cancelled.
- Bean validation and JSON Problem Details error responses.
- H2 in-memory database by default; PostgreSQL support and Docker Compose for local use.
- Health endpoint at `/actuator/health`.
- A responsive storefront at `/` and public API overview at `/api`.

## Requirements

- Java 21+
- Maven 3.9+

## Run locally

The default profile uses an in-memory H2 database and seeds three example products.

```bash
mvn spring-boot:run
```

The storefront is available at `http://localhost:8080`; the API overview is at `http://localhost:8080/api`. The H2 database is reset whenever the application restarts.

To enable an admin account, set both bootstrap values before starting the app. Public registration always creates a `CUSTOMER`; clients cannot choose their own role.

PowerShell:

```powershell
$env:BOOTSTRAP_ADMIN_EMAIL = "admin@example.com"
$env:BOOTSTRAP_ADMIN_PASSWORD = "use-a-long-unique-password"
mvn spring-boot:run
```

Bash:

```bash
export BOOTSTRAP_ADMIN_EMAIL=admin@example.com
export BOOTSTRAP_ADMIN_PASSWORD='use-a-long-unique-password'
mvn spring-boot:run
```

The local JWT key in `application.yml` is only for development. Set `JWT_SECRET` to a private Base64 encoded value of at least 32 bytes anywhere beyond local development. Generate one with `openssl rand -base64 32`.

## Docker Compose

Docker Compose runs the API with PostgreSQL. Set the admin account and a private token key in your environment first.

```bash
export JWT_SECRET="$(openssl rand -base64 32)"
export BOOTSTRAP_ADMIN_EMAIL=admin@example.com
export BOOTSTRAP_ADMIN_PASSWORD='use-a-long-unique-password'
docker compose up --build
```

On PowerShell, set the same environment variables with `$env:NAME = "value"`. The API listens on port `8080`, and PostgreSQL data persists in the `postgres-data` volume.

## Free demo deployment

The repository includes a Render Blueprint in `render.yaml`. Connect the GitHub repository in Render and deploy the Blueprint using the Free web service plan. Render generates the JWT signing key and a bootstrap admin password; the admin email is `admin@example.com`, and the generated password is available in the service's environment settings.

Render's free web service sleeps after 15 minutes without traffic and can take about a minute to wake. This deployment uses the default in-memory H2 database, so demo users, orders, and cart contents are cleared when the service restarts or sleeps. Use PostgreSQL and a persistent hosting plan for data that must survive restarts.

## Authentication

Register a customer:

```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "customer@example.com",
  "password": "a-long-unique-password"
}
```

Log in with `POST /api/auth/login` and the same fields. Both endpoints return an access token, token type, role, and expiry timestamp. Send the token on protected requests:

```http
Authorization: Bearer <accessToken>
```

## API overview

| Method | Endpoint | Access | Purpose |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Public | Create a customer account |
| `POST` | `/api/auth/login` | Public | Issue a JWT |
| `GET` | `/api/products?q=keyboard&page=0&size=20` | Public | Search active products |
| `GET` | `/api/products/{id}` | Public | Get an active product |
| `GET` | `/api/cart` | Customer or admin token | View the signed-in account's cart |
| `POST` | `/api/cart/items` | Customer or admin token | Add `{ "productId": 1, "quantity": 2 }` |
| `PUT` | `/api/cart/items/{productId}` | Customer or admin token | Set `{ "quantity": 3 }` |
| `DELETE` | `/api/cart/items/{productId}` | Customer or admin token | Remove an item |
| `POST` | `/api/orders` | Customer or admin token | Checkout with `{ "shippingAddress": "..." }` |
| `GET` | `/api/orders` | Customer or admin token | List own orders; admins see all orders |
| `GET` | `/api/orders/{id}` | Customer or admin token | Get own order; admins can get any order |
| `POST` | `/api/admin/products` | Admin | Create a product |
| `PUT` | `/api/admin/products/{id}` | Admin | Update a product |
| `DELETE` | `/api/admin/products/{id}` | Admin | Deactivate a product |
| `PATCH` | `/api/admin/orders/{id}/status` | Admin | Update an order status |

Product create/update request:

```json
{
  "sku": "MUG-101",
  "name": "Ceramic Mug",
  "description": "A sturdy everyday mug.",
  "price": 14.95,
  "inventoryQuantity": 40
}
```

Admin status request:

```json
{ "status": "PROCESSING" }
```

## Configuration

| Variable | Default | Description |
| --- | --- | --- |
| `JWT_SECRET` | Local development key | Base64 encoded signing secret; must decode to at least 32 bytes |
| `BOOTSTRAP_ADMIN_EMAIL` | Empty | Optional email for a startup-created admin |
| `BOOTSTRAP_ADMIN_PASSWORD` | Empty | Optional password paired with the admin email |
| `SEED_DEMO_PRODUCTS` | `true` | Seed example products when the catalog is empty |
| `SPRING_DATASOURCE_URL` | H2 in-memory URL | JDBC URL, for example `jdbc:postgresql://localhost:5432/ecommerce` |
| `SPRING_DATASOURCE_USERNAME` | `sa` | Database username |
| `SPRING_DATASOURCE_PASSWORD` | Empty | Database password |
| `APP_CORS_ALLOWED_ORIGINS` | `http://localhost:3000` | Comma separated browser origins |

## Example customer flow

1. Register or log in and copy `accessToken` from the response.
2. Read the catalog with `GET /api/products`.
3. Add an item with `POST /api/cart/items` and a Bearer token.
4. Place an order with `POST /api/orders` and a shipping address.
5. Read order status with `GET /api/orders/{id}`.

## Notes

- The application stores order item names, SKUs, and prices as snapshots, so later product edits do not change past orders.
- Checkout validates stock and reduces inventory in the same database transaction.
- The project uses Hibernate schema update for a convenient demo setup. Use managed database migrations before production deployment.

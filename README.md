# 🍰 Cake Shop Backend API

A comprehensive Spring Boot backend for an online cake shop with support for **regular catalog cakes** and **custom cake builder** functionality.

## 📋 Table of Contents

- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Entity Relationships](#entity-relationships)
- [API Workflow](#api-workflow)
  - [Customer Journey](#customer-journey)
  - [Custom Cake Builder](#custom-cake-builder)
  - [Admin Journey](#admin-journey)
- [API Endpoints](#api-endpoints)
- [Getting Started](#getting-started)
- [Default Credentials](#default-credentials)

---

## Overview

This backend provides a complete e-commerce solution for a cake shop, featuring:

- **User Authentication** (JWT-based)
- **Regular Cake Catalog** with categories, flavors, and variants
- **Custom Cake Builder** for personalized cake design
- **Unified Cart & Order System** (supports mixed orders)
- **Payment Integration** (Razorpay-ready)
- **Shipment Tracking**
- **Reviews & Ratings**
- **Wishlist**
- **Admin Dashboard** functionality

---

## Tech Stack

| Technology | Purpose |
|------------|---------|
| Java 17+ | Runtime |
| Spring Boot 3.x | Framework |
| Spring Security | Authentication & Authorization |
| Spring Data JPA | Database Access |
| MySQL/H2 | Database |
| MapStruct | DTO Mapping |
| Lombok | Boilerplate Reduction |
| Swagger/OpenAPI | API Documentation |

---

## Entity Relationships

```mermaid
erDiagram
    USER ||--o{ ORDER : places
    USER ||--o| SHOPPING_CART : has
    USER ||--o{ REVIEW : writes
    USER ||--o{ WISHLIST : has
    
    SHOPPING_CART ||--o{ CART_ITEM : contains
    CART_ITEM ||--o| CAKE : references
    CART_ITEM ||--o| CAKE_VARIANT : references
    CART_ITEM ||--o| CUSTOM_CAKE_CONFIG : has
    CART_ITEM }o--o{ ADDON : includes
    
    ORDER ||--o{ ORDER_ITEM : contains
    ORDER ||--o| PAYMENT : has
    ORDER ||--o| SHIPMENT : has
    
    CAKE ||--o{ CAKE_VARIANT : has
    CAKE }o--o| CATEGORY : belongs_to
    CAKE }o--o| FLAVOR : has_primary
    CAKE }o--o{ OCCASION : suitable_for
    CAKE }o--o{ ADDON : available
    
    CUSTOM_CAKE_CONFIG }o--o| FLAVOR : has_flavor
    CUSTOM_CAKE_CONFIG }o--o| FLAVOR : has_filling
    CUSTOM_CAKE_CONFIG }o--o{ ADDON : includes
    
    REVIEW }o--o| CAKE : reviews
```

### Key Entities

| Entity | Description |
|--------|-------------|
| `User` | Customer/Admin accounts |
| `Cake` | Catalog cake products |
| `CakeVariant` | Size/price variants (500g, 1kg, etc.) |
| `Category` | Cake categories (Birthday, Wedding, etc.) |
| `Flavor` | Available flavors (Chocolate, Vanilla, etc.) |
| `Occasion` | Target occasions (Birthday, Anniversary, etc.) |
| `Addon` | Additional items (candles, flowers, etc.) |
| `CustomCakeConfig` | Custom cake design configuration |
| `CartItem` | Shopping cart items (REGULAR or CUSTOM type) |
| `OrderItem` | Order items with snapshot data |
| `Payment` | Payment transaction details |
| `Shipment` | Delivery tracking |

---

## API Workflow

### Customer Journey

The complete customer flow from browsing to order completion:

```mermaid
sequenceDiagram
    participant C as Customer
    participant Auth as Auth API
    participant Catalog as Catalog API
    participant Cart as Cart API
    participant Order as Order API
    participant Payment as Payment API
    
    %% Authentication
    C->>Auth: POST /api/auth/register
    Auth-->>C: 201 Created
    C->>Auth: POST /api/auth/login
    Auth-->>C: JWT Token
    
    %% Browsing
    C->>Catalog: GET /api/cakes
    Catalog-->>C: Cake List
    C->>Catalog: GET /api/cakes/{id}
    Catalog-->>C: Cake Details
    
    %% Add to Cart (Regular Cake)
    C->>Cart: POST /api/cart/items
    Note over C,Cart: {itemType: "REGULAR", cakeId, variantId, quantity}
    Cart-->>C: Updated Cart
    
    %% Add to Cart (Custom Cake)
    C->>Cart: POST /api/cart/items
    Note over C,Cart: {itemType: "CUSTOM", customCakeConfig: {...}}
    Cart-->>C: Updated Cart with Mixed Items
    
    %% Checkout
    C->>Order: POST /api/orders
    Note over C,Order: {deliveryAddress, paymentMethod}
    Order-->>C: Order Created (PENDING)
    
    %% Payment
    C->>Payment: POST /api/payments/{orderId}/verify
    Payment-->>C: Payment Confirmed
    
    %% Track Order
    C->>Order: GET /api/orders/{id}
    Order-->>C: Order Status
```

#### Step-by-Step Flow

1. **Register/Login**
   ```http
   POST /api/auth/register
   {
     "email": "user@example.com",
     "password": "password123",
     "firstName": "John",
     "lastName": "Doe",
     "phone": "9876543210"
   }
   ```

2. **Browse Cakes**
   ```http
   GET /api/cakes?categoryId=1&flavorId=2&page=0&size=12
   ```

3. **Add Regular Cake to Cart**
   ```http
   POST /api/cart/items
   Authorization: Bearer <token>
   {
     "itemType": "REGULAR",
     "cakeId": 1,
     "variantId": 2,
     "quantity": 1,
     "eggless": false,
     "addonIds": [1, 3]
   }
   ```

4. **Place Order**
   ```http
   POST /api/orders
   Authorization: Bearer <token>
   {
     "deliveryAddress": "123 Main St",
     "deliveryCity": "Mumbai",
     "deliveryState": "Maharashtra",
     "deliveryPincode": "400001",
     "deliveryPhone": "9876543210",
     "recipientName": "Jane Doe",
     "paymentMethod": "RAZORPAY"
   }
   ```

---

### Custom Cake Builder

The custom cake builder allows customers to design their own cakes:

```mermaid
flowchart TD
    A[Start Custom Cake] --> B[Get Options]
    B --> C[Select Shape]
    C --> D[Select Size]
    D --> E[Select Layers]
    E --> F[Choose Flavor]
    F --> G[Choose Filling Flavor]
    G --> H[Select Frosting Type]
    H --> I[Choose Frosting Color]
    I --> J[Add Custom Message]
    J --> K[Upload Reference Photo]
    K --> L[Select Add-ons]
    L --> M[Preview Price]
    M --> N{Satisfied?}
    N -->|Yes| O[Add to Cart]
    N -->|No| C
    O --> P[Checkout]
```

#### Custom Cake API Flow

1. **Get Available Options**
   ```http
   GET /api/custom-cakes/options
   ```
   Returns:
   - Available shapes (ROUND, SQUARE, HEART, etc.)
   - Available sizes (500g, 1kg, 1.5kg, 2kg, 3kg)
   - Layer options (1-5)
   - Available flavors
   - Frosting types
   - Available add-ons
   - Pricing information

2. **Preview Price**
   ```http
   POST /api/custom-cakes/preview-price
   {
     "shape": "HEART",
     "size": "1kg",
     "layers": 2,
     "flavorId": 1,
     "fillingFlavorId": 2,
     "frostingType": "BUTTERCREAM",
     "frostingColor": "#FF5733",
     "customMessage": "Happy Birthday!",
     "addonIds": [1, 5],
     "eggless": true
   }
   ```
   Returns detailed price breakdown:
   ```json
   {
     "basePrice": 699,
     "layerPrice": 150,
     "frostingPrice": 0,
     "messagePrice": 50,
     "addonsTotal": 148,
     "totalPrice": 1047,
     "lineItems": [...]
   }
   ```

3. **Add Custom Cake to Cart**
   ```http
   POST /api/cart/items
   Authorization: Bearer <token>
   {
     "itemType": "CUSTOM",
     "quantity": 1,
     "customCakeConfig": {
       "shape": "HEART",
       "size": "1kg",
       "layers": 2,
       "flavorId": 1,
       "fillingFlavorId": 2,
       "frostingType": "BUTTERCREAM",
       "frostingColor": "#FF5733",
       "customMessage": "Happy Birthday!",
       "messageColor": "#FFFFFF",
       "specialInstructions": "Please add extra cherries",
       "addonIds": [1, 5],
       "eggless": true,
       "vegan": false,
       "glutenFree": false,
       "sugarFree": false
     }
   }
   ```

#### Mixed Cart Example

A customer can have both regular and custom cakes in the same cart:

```json
{
  "id": 1,
  "items": [
    {
      "id": 1,
      "itemType": "REGULAR",
      "cakeId": 5,
      "cakeName": "Red Velvet Romance",
      "variantSize": "1 KG",
      "variantPrice": 1258.20,
      "quantity": 1,
      "itemTotal": 1258.20
    },
    {
      "id": 2,
      "itemType": "CUSTOM",
      "customCakeConfig": {
        "shape": "HEART",
        "size": "1kg",
        "flavorName": "Chocolate",
        "frostingType": "FONDANT",
        "customMessage": "Happy Anniversary!",
        "totalPrice": 1049
      },
      "quantity": 1,
      "itemTotal": 1049.00
    }
  ],
  "itemCount": 2,
  "subtotal": 2307.20
}
```

---

### Admin Journey

Admin users can manage orders, update statuses, and track shipments:

```mermaid
sequenceDiagram
    participant A as Admin
    participant Order as Order API
    participant Ship as Shipment API
    
    %% View Orders
    A->>Order: GET /api/orders?status=PENDING
    Order-->>A: Pending Orders List
    
    %% View Order Details
    A->>Order: GET /api/orders/{id}
    Order-->>A: Order with Items (Regular + Custom)
    
    %% Update Order Status
    A->>Order: PATCH /api/orders/{id}/status
    Note over A,Order: {status: "CONFIRMED"}
    Order-->>A: Updated Order
    
    %% Prepare Shipment
    A->>Ship: PATCH /api/shipments/{id}
    Note over A,Ship: {status: "DISPATCHED", trackingNumber: "TRK123"}
    Ship-->>A: Shipment Updated
    
    %% Complete Delivery
    A->>Ship: PATCH /api/shipments/{id}
    Note over A,Ship: {status: "DELIVERED"}
    Ship-->>A: Delivery Confirmed
```

#### Admin Order Management

1. **View All Orders**
   ```http
   GET /api/orders?page=0&size=20
   Authorization: Bearer <admin-token>
   ```

2. **Filter Orders by Status**
   ```http
   GET /api/orders?status=PENDING&startDate=2024-01-01&endDate=2024-12-31
   ```

3. **View Order Details (Including Custom Cakes)**
   ```http
   GET /api/orders/{id}
   ```
   For custom cake items, admin sees:
   - Shape, size, layers
   - Flavor and filling flavor
   - Frosting type and color
   - Custom message
   - Reference photo URL
   - Special instructions
   - Dietary requirements

4. **Update Order Status**
   ```http
   PATCH /api/orders/{id}/status?status=CONFIRMED
   ```
   Status flow: `PENDING` → `CONFIRMED` → `PREPARING` → `OUT_FOR_DELIVERY` → `DELIVERED`

5. **Update Shipment**
   ```http
   PATCH /api/shipments/{id}
   {
     "status": "DISPATCHED",
     "trackingNumber": "TRK123456",
     "carrierName": "Express Delivery",
     "estimatedDelivery": "2024-12-28T10:00:00"
   }
   ```

---

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login and get JWT |

### Catalog (Public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/cakes` | List all cakes |
| GET | `/api/cakes/{id}` | Get cake details |
| GET | `/api/categories` | List categories |
| GET | `/api/flavors` | List flavors |
| GET | `/api/occasions` | List occasions |
| GET | `/api/addons` | List add-ons |

### Custom Cake Builder (Public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/custom-cakes/options` | Get all customization options |
| POST | `/api/custom-cakes/preview-price` | Calculate price for config |
| POST | `/api/custom-cakes/validate` | Validate configuration |

### Cart (Authenticated)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/cart` | Get current cart |
| POST | `/api/cart/items` | Add item (regular or custom) |
| PUT | `/api/cart/items/{id}` | Update item quantity |
| DELETE | `/api/cart/items/{id}` | Remove item |
| DELETE | `/api/cart` | Clear cart |

### Orders (Authenticated)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create order from cart |
| GET | `/api/orders` | List user's orders |
| GET | `/api/orders/{id}` | Get order details |
| PATCH | `/api/orders/{id}/status` | Update status (Admin) |
| POST | `/api/orders/{id}/cancel` | Cancel order |

### Payment (Authenticated)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments/{orderId}/initiate` | Initiate payment |
| POST | `/api/payments/{orderId}/verify` | Verify payment |
| GET | `/api/payments/{orderId}` | Get payment status |

### Shipment (Admin)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/shipments` | List all shipments |
| GET | `/api/shipments/{id}` | Get shipment details |
| PATCH | `/api/shipments/{id}` | Update shipment |

### Reviews (Authenticated)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reviews` | Create review |
| GET | `/api/reviews/cake/{cakeId}` | Get cake reviews |

---

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0+ (optional, H2 for development)

### Run Locally

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd cakeshop
   ```

2. **Configure database** (optional)
   Edit `src/main/resources/application.yaml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/cakeshop
       username: root
       password: yourpassword
   ```

3. **Build and run**
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Access Swagger UI**
   Open: http://localhost:8080/swagger-ui.html

---

## Default Credentials

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@cakeshop.com | admin123 |
| Customer | customer@example.com | customer123 |

---

## Seed Data

The application auto-seeds the following data on first run:

| Entity | Count | Examples |
|--------|-------|----------|
| Categories | 9 | Birthday, Wedding, Anniversary, Cupcakes, etc. |
| Flavors | 12 | Chocolate, Vanilla, Red Velvet, Mango, etc. |
| Occasions | 10 | Birthday, Wedding, Diwali, Christmas, etc. |
| Add-ons | 18 | Candles, Flowers, Balloons, Chocolates, etc. |
| Cakes | 21 | Various cakes with 4 size variants each |

---

## Custom Cake Pricing Structure

| Component | Price/Surcharge |
|-----------|-----------------|
| Base (500g) | ₹399 |
| Base (1kg) | ₹699 |
| Base (1.5kg) | ₹999 |
| Base (2kg) | ₹1299 |
| Base (3kg) | ₹1899 |
| Heart shape | +₹100 |
| Tier shape | +₹500 |
| Per extra layer | +₹150 |
| Fondant frosting | +₹250 |
| Mirror glaze | +₹200 |
| Custom message | +₹50 |
| Photo printing | +₹150 |
| Vegan option | +₹100 |
| Gluten-free | +₹75 |
| Sugar-free | +₹50 |

---

## Architecture

```
src/main/java/com/cakeshop/
├── config/          # Configuration classes
├── controller/      # REST Controllers
├── dto/
│   ├── request/     # Request DTOs
│   └── response/    # Response DTOs
├── entity/          # JPA Entities
├── enums/           # Enumerations
├── exception/       # Exception handling
├── mapper/          # MapStruct mappers
├── repository/      # Spring Data repositories
├── security/        # JWT & Security
├── service/
│   └── impl/        # Service implementations
└── specification/   # JPA Specifications
```

---

## License

MIT License - feel free to use this project for learning and development.

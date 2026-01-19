# E-Commerce Backend API Documentation

## Base URL
```
http://localhost:8080
```

---

## 1. Product Management

### 1.1 Create Product

**Endpoint:** `POST /api/products`

**Description:** Create a new product in the catalog

**Request Body:**
```json
{
  "name": "string",
  "description": "string (optional)",
  "price": "number",
  "stock": "number"
}
```

**Response:** `200 OK`
```json
{
  "id": "string",
  "name": "string",
  "description": "string",
  "price": "number",
  "stock": "number"
}
```

**Example:**
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "description": "Gaming Laptop",
    "price": 50000.0,
    "stock": 10
  }'
```

---

### 1.2 Get All Products

**Endpoint:** `GET /api/products`

**Description:** Retrieve all products in the catalog

**Response:** `200 OK`
```json
[
  {
    "id": "string",
    "name": "string",
    "description": "string",
    "price": "number",
    "stock": "number"
  }
]
```

**Example:**
```bash
curl http://localhost:8080/api/products
```

---

## 2. Shopping Cart Management

### 2.1 Add Item to Cart

**Endpoint:** `POST /api/cart/add`

**Description:** Add a product to user's shopping cart

**Request Body:**
```json
{
  "userId": "string",
  "productId": "string",
  "quantity": "number"
}
```

**Response:** `200 OK`
```json
{
  "id": "string",
  "userId": "string",
  "productId": "string",
  "quantity": "number"
}
```

**Business Rules:**
- Product must exist
- Stock must be sufficient
- If item exists in cart, quantity is incremented

**Example:**
```bash
curl -X POST http://localhost:8080/api/cart/add \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "productId": "prod123",
    "quantity": 2
  }'
```

---

### 2.2 Get User's Cart

**Endpoint:** `GET /api/cart/{userId}`

**Description:** Retrieve all items in a user's cart with product details

**Path Parameters:**
- `userId` (string) - User identifier

**Response:** `200 OK`
```json
[
  {
    "id": "string",
    "productId": "string",
    "quantity": "number",
    "product": {
      "id": "string",
      "name": "string",
      "price": "number",
      "description": "string",
      "stock": "number"
    }
  }
]
```

**Example:**
```bash
curl http://localhost:8080/api/cart/user123
```

---

### 2.3 Clear Cart

**Endpoint:** `DELETE /api/cart/{userId}/clear`

**Description:** Remove all items from a user's cart

**Path Parameters:**
- `userId` (string) - User identifier

**Response:** `200 OK`
```json
{
  "message": "Cart cleared successfully"
}
```

**Example:**
```bash
curl -X DELETE http://localhost:8080/api/cart/user123/clear
```

---

## 3. Order Management

### 3.1 Create Order

**Endpoint:** `POST /api/orders`

**Description:** Create an order from user's cart items

**Request Body:**
```json
{
  "userId": "string"
}
```

**Response:** `200 OK`
```json
{
  "id": "string",
  "userId": "string",
  "totalAmount": "number",
  "status": "CREATED",
  "items": [
    {
      "id": "string",
      "orderId": "string",
      "productId": "string",
      "quantity": "number",
      "price": "number"
    }
  ]
}
```

**Business Rules:**
- Cart must not be empty
- All products must have sufficient stock
- Stock is decremented immediately
- Cart is cleared after successful order creation
- Order status is set to "CREATED"

**Errors:**
- `400 Bad Request` - Cart is empty
- `400 Bad Request` - Insufficient stock for product

**Example:**
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123"
  }'
```

---

### 3.2 Get Order Details

**Endpoint:** `GET /api/orders/{orderId}`

**Description:** Retrieve detailed information about a specific order

**Path Parameters:**
- `orderId` (string) - Order identifier

**Response:** `200 OK`
```json
{
  "id": "string",
  "userId": "string",
  "totalAmount": "number",
  "status": "string",
  "payment": {
    "id": "string",
    "orderId": "string",
    "amount": "number",
    "status": "string",
    "paymentId": "string",
    "createdAt": "timestamp"
  },
  "items": [
    {
      "id": "string",
      "orderId": "string",
      "productId": "string",
      "quantity": "number",
      "price": "number"
    }
  ]
}
```

**Order Status Values:**
- `CREATED` - Order created, awaiting payment
- `PAID` - Payment successful
- `FAILED` - Payment failed
- `CANCELLED` - Order cancelled

**Example:**
```bash
curl http://localhost:8080/api/orders/order123
```

---

## 4. Payment Processing

### 4.1 Create Payment

**Endpoint:** `POST /api/payments/create`

**Description:** Initiate payment for an order

**Request Body:**
```json
{
  "orderId": "string",
  "amount": "number"
}
```

**Response:** `200 OK`
```json
{
  "id": "string",
  "orderId": "string",
  "amount": "number",
  "status": "PENDING",
  "paymentId": "string",
  "createdAt": "timestamp"
}
```

**Business Rules:**
- Order must exist
- Order status must be "CREATED"
- Payment status is initially "PENDING"
- Generates a unique payment ID

**Payment Status Values:**
- `PENDING` - Payment initiated, awaiting confirmation
- `SUCCESS` - Payment completed successfully
- `FAILED` - Payment failed

**Example:**
```bash
curl -X POST http://localhost:8080/api/payments/create \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "order123",
    "amount": 100000.0
  }'
```

---

## 5. Webhook Integration

### 5.1 Payment Webhook

**Endpoint:** `POST /api/webhooks/payment`

**Description:** Receive payment status updates from payment gateway

**Request Body:**
```json
{
  "orderId": "string",
  "status": "string",
  "paymentId": "string"
}
```

**Status Values:**
- `SUCCESS` - Payment successful
- `FAILED` - Payment failed

**Response:** `200 OK`
```json
{
  "message": "Webhook processed successfully"
}
```

**Business Logic:**
- Updates payment status
- Updates order status based on payment status:
  - Payment SUCCESS → Order PAID
  - Payment FAILED → Order FAILED

**Example:**
```bash
curl -X POST http://localhost:8080/api/webhooks/payment \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "order123",
    "status": "SUCCESS",
    "paymentId": "pay_12345"
  }'
```

---

## Complete Purchase Flow

### Flow Diagram
```
1. Create Products
   ↓
2. Add Items to Cart
   ↓
3. View Cart
   ↓
4. Create Order (cart → order, stock updated, cart cleared)
   ↓
5. Create Payment (status: PENDING)
   ↓
6. Payment Gateway Processing (simulated by webhook)
   ↓
7. Webhook Callback (update payment & order status)
   ↓
8. Verify Order Status (PAID)
```

### Step-by-Step Example

**Step 1: Create Product**
```bash
POST /api/products
{
  "name": "Laptop",
  "price": 50000.0,
  "stock": 10
}
# Response: {"id": "prod123", ...}
```

**Step 2: Add to Cart**
```bash
POST /api/cart/add
{
  "userId": "user123",
  "productId": "prod123",
  "quantity": 2
}
```

**Step 3: Create Order**
```bash
POST /api/orders
{
  "userId": "user123"
}
# Response: {"id": "order123", "totalAmount": 100000, "status": "CREATED"}
```

**Step 4: Create Payment**
```bash
POST /api/payments/create
{
  "orderId": "order123",
  "amount": 100000.0
}
# Response: {"paymentId": "pay_12345", "status": "PENDING"}
```

**Step 5: Webhook (Simulate Payment Success)**
```bash
POST /api/webhooks/payment
{
  "orderId": "order123",
  "status": "SUCCESS",
  "paymentId": "pay_12345"
}
```

**Step 6: Verify Order**
```bash
GET /api/orders/order123
# Response: {"status": "PAID", "payment": {"status": "SUCCESS"}}
```

---

## Error Responses

### Common Error Format
```json
{
  "error": "Error message description"
}
```

### HTTP Status Codes
- `200 OK` - Request successful
- `400 Bad Request` - Invalid request or business rule violation
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

### Common Error Scenarios

**Product Not Found**
```json
{
  "error": "Product not found with id: prod123"
}
```

**Insufficient Stock**
```json
{
  "error": "Insufficient stock for product: Laptop"
}
```

**Empty Cart**
```json
{
  "error": "Cart is empty"
}
```

**Invalid Order Status**
```json
{
  "error": "Order is not in CREATED status"
}
```

---

## Data Models

### Product
```typescript
{
  id: string,
  name: string,
  description?: string,
  price: number,
  stock: number
}
```

### CartItem
```typescript
{
  id: string,
  userId: string,
  productId: string,
  quantity: number
}
```

### Order
```typescript
{
  id: string,
  userId: string,
  totalAmount: number,
  status: "CREATED" | "PAID" | "FAILED" | "CANCELLED",
  createdAt: timestamp
}
```

### OrderItem
```typescript
{
  id: string,
  orderId: string,
  productId: string,
  quantity: number,
  price: number  // Price at time of order
}
```

### Payment
```typescript
{
  id: string,
  orderId: string,
  amount: number,
  status: "PENDING" | "SUCCESS" | "FAILED",
  paymentId: string,
  createdAt: timestamp
}
```

---

## Testing with Postman

1. Import the collection: `E-Commerce-API-Collection.postman_collection.json`
2. Set environment variables:
   - `baseUrl`: http://localhost:8080
   - `userId`: user123
   - `productId`: (from create product response)
   - `orderId`: (from create order response)
   - `paymentId`: (from create payment response)
3. Run requests in order following the purchase flow

---

## Database Collections

- `products` - Product catalog
- `cart_items` - Shopping cart items
- `orders` - Order records
- `order_items` - Line items for each order
- `payments` - Payment transactions
- `users` - User information (optional)

---

## Authentication

**Current Implementation:** No authentication required (for development/testing)

**Production Recommendation:** 
- Add Spring Security
- Implement JWT tokens
- Secure all endpoints
- Add user roles and permissions

---

## Rate Limiting

**Current Implementation:** No rate limiting

**Production Recommendation:**
- Implement rate limiting per user/IP
- Add API key authentication
- Monitor and log API usage

---

## Monitoring & Logging

**Recommended:**
- Enable Spring Boot Actuator
- Add health check endpoint
- Implement structured logging
- Monitor MongoDB performance
- Track API response times

---

## Version

**API Version:** 1.0.0  
**Last Updated:** January 19, 2026  
**Spring Boot Version:** 4.0.1  
**Java Version:** 25

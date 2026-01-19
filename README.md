# E-Commerce Backend API

A minimal e-commerce backend system built with Spring Boot featuring product management, shopping cart, order processing, and payment integration.

## Features

✅ Product listing and management  
✅ Shopping cart functionality  
✅ Order creation and management  
✅ Payment processing (Mock/Razorpay)  
✅ Webhook-based payment status updates  
✅ RESTful API design  

## Technology Stack

- **Framework**: Spring Boot 4.0.1
- **Database**: MongoDB
- **Build Tool**: Maven
- **Java Version**: 25

## Prerequisites

Before running this application, make sure you have:

- Java 25 installed
- MongoDB installed and running on `localhost:27017`
- Maven installed
- Postman (for API testing)

## Installation & Setup

### 1. Clone the repository

```bash
cd /Users/saptakbanerjee/Documents/Documents/2nd\ Year/Spring\ Boot/Bonus\ Marks/ecommerce
```

### 2. Start MongoDB

```bash
# Start MongoDB service
mongod
```

### 3. Configure Application

The application is pre-configured in `src/main/resources/application.properties`:

```properties
spring.application.name=ecommerce
server.port=8080
spring.data.mongodb.uri=mongodb://localhost:27017/ecommerce
spring.data.mongodb.database=ecommerce
```

### 4. Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### 1. Product APIs

#### Create Product
```http
POST /api/products
Content-Type: application/json

{
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 50000.0,
  "stock": 10
}
```

#### Get All Products
```http
GET /api/products
```

### 2. Cart APIs

#### Add to Cart
```http
POST /api/cart/add
Content-Type: application/json

{
  "userId": "user123",
  "productId": "prod123",
  "quantity": 2
}
```

#### Get User Cart
```http
GET /api/cart/{userId}
```

#### Clear Cart
```http
DELETE /api/cart/{userId}/clear
```

### 3. Order APIs

#### Create Order
```http
POST /api/orders
Content-Type: application/json

{
  "userId": "user123"
}
```

#### Get Order Details
```http
GET /api/orders/{orderId}
```

### 4. Payment APIs

#### Create Payment
```http
POST /api/payments/create
Content-Type: application/json

{
  "orderId": "order123",
  "amount": 100000.0
}
```

### 5. Webhook API

#### Payment Webhook
```http
POST /api/webhooks/payment
Content-Type: application/json

{
  "orderId": "order123",
  "status": "SUCCESS",
  "paymentId": "pay_12345"
}
```

## Complete Purchase Flow

### Step 1: Create Products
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

### Step 2: Add to Cart
```bash
curl -X POST http://localhost:8080/api/cart/add \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "productId": "{productId from step 1}",
    "quantity": 2
  }'
```

### Step 3: View Cart
```bash
curl http://localhost:8080/api/cart/user123
```

### Step 4: Create Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123"
  }'
```

### Step 5: Create Payment
```bash
curl -X POST http://localhost:8080/api/payments/create \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "{orderId from step 4}",
    "amount": 100000.0
  }'
```

### Step 6: Simulate Payment Success (Webhook)
```bash
curl -X POST http://localhost:8080/api/webhooks/payment \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "{orderId from step 4}",
    "status": "SUCCESS",
    "paymentId": "{paymentId from step 5}"
  }'
```

### Step 7: Verify Order Status
```bash
curl http://localhost:8080/api/orders/{orderId}
```

## Database Schema

### Collections

1. **users** - User information
2. **products** - Product catalog
3. **cart_items** - Shopping cart items
4. **orders** - Order records
5. **order_items** - Order line items
6. **payments** - Payment records

### Relationships

- User → CartItem (1:N)
- User → Order (1:N)
- Product → CartItem (1:N)
- Product → OrderItem (1:N)
- Order → OrderItem (1:N)
- Order → Payment (1:1)

## Order Status Flow

```
CREATED → (payment initiated) → PENDING → (webhook received) → PAID
                                        ↘ (payment failed) → FAILED
```

## Payment Status Flow

```
PENDING → (webhook: success) → SUCCESS
        ↘ (webhook: failed) → FAILED
```

## Project Structure

```
src/main/java/com/example/ecommerce/ecommerce/
├── config/
│   └── RestTemplateConfig.java
├── controller/
│   ├── CartController.java
│   ├── OrderController.java
│   ├── PaymentController.java
│   └── ProductController.java
├── dto/
│   ├── AddToCartRequest.java
│   ├── CartItemResponse.java
│   ├── CreateOrderRequest.java
│   ├── OrderDetailResponse.java
│   ├── OrderResponse.java
│   ├── PaymentRequest.java
│   └── PaymentWebhookRequest.java
├── model/
│   ├── CartItem.java
│   ├── Order.java
│   ├── OrderItem.java
│   ├── Payment.java
│   ├── Product.java
│   └── User.java
├── repository/
│   ├── CartItemRepository.java
│   ├── OrderItemRepository.java
│   ├── OrderRepository.java
│   ├── PaymentRepository.java
│   ├── ProductRepository.java
│   └── UserRepository.java
├── service/
│   ├── CartService.java
│   ├── OrderService.java
│   ├── PaymentService.java
│   └── ProductService.java
├── webhook/
│   └── PaymentWebhookController.java
└── EcommerceApplication.java
```

## Testing with Postman

1. Import the API endpoints into Postman
2. Create environment variables:
   - `baseUrl`: http://localhost:8080
   - `userId`: user123
   - `productId`: (saved from create product response)
   - `orderId`: (saved from create order response)
   - `paymentId`: (saved from create payment response)

3. Test the complete flow:
   - Create products
   - Add to cart
   - View cart
   - Create order
   - Create payment
   - Simulate webhook
   - Verify order status

## Razorpay Integration (Bonus)

To integrate with Razorpay (for +10 bonus points):

1. Sign up at https://razorpay.com
2. Get your API keys from the dashboard
3. Update `application.properties`:
   ```properties
   razorpay.key.id=your_actual_key_id
   razorpay.key.secret=your_actual_key_secret
   ```
4. Implement Razorpay SDK calls in `PaymentService.java`

## Error Handling

The application handles common errors:

- Product not found
- Insufficient stock
- Empty cart
- Order not found
- Invalid order status for payment

## Contributing

This is an academic project for Spring Boot coursework.

## License

Educational Use Only

## Author

Saptak Banerjee  
2nd Year Spring Boot - Bonus Marks Assignment

## Support

For issues or questions, please refer to the assignment documentation.

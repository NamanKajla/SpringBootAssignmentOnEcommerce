# Postman Testing Guide - E-Commerce Backend with Stripe

This guide will walk you through testing your e-commerce backend API using Postman with Stripe integration.

## 📋 Prerequisites

- ✅ Application running on http://localhost:8080
- ✅ MongoDB running on localhost:27017
- ✅ Postman installed ([Download here](https://www.postman.com/downloads/))
- ✅ Stripe account (optional for full testing)

---

## 🚀 Step 1: Import Postman Collection

### Option A: Use Existing Collection
1. Open Postman
2. Click **Import** button (top left)
3. Navigate to your project folder
4. Select `E-Commerce-API-Collection.postman_collection.json`
5. Click **Import**

### Option B: Create New Collection Manually
1. Click **New** → **Collection**
2. Name it "E-Commerce Backend - Stripe"
3. Add requests manually following steps below

---

## ⚙️ Step 2: Setup Postman Variables

### Create Environment
1. Click **Environments** (left sidebar)
2. Click **+** to create new environment
3. Name it "E-Commerce Local"

### Add Variables
Add these variables (Initial Value and Current Value):

| Variable | Initial Value | Description |
|----------|---------------|-------------|
| baseUrl | http://localhost:8080 | API base URL |
| userId | user123 | Test user ID |
| productId | (leave empty) | Will be set from response |
| orderId | (leave empty) | Will be set from response |
| paymentId | (leave empty) | Will be set from response |
| clientSecret | (leave empty) | Stripe client secret |

**Important:** Select this environment from dropdown (top right)

---

## 🧪 Step 3: Testing Flow - Complete Purchase Journey

### Test 1: Create Products

**Endpoint:** `POST /api/products`

**Request:**
```
POST {{baseUrl}}/api/products
Content-Type: application/json

{
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 50000.0,
  "stock": 10
}
```

**Expected Response (200 OK):**
```json
{
  "id": "65abc123def456789",
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 50000.0,
  "stock": 10
}
```

**Action:**
- Copy the `id` from response
- Go to Environment variables
- Set `productId` = copied ID

**Repeat for more products:**

**Mouse:**
```json
{
  "name": "Mouse",
  "description": "Wireless Mouse",
  "price": 1000.0,
  "stock": 50
}
```

**Keyboard:**
```json
{
  "name": "Keyboard",
  "description": "Mechanical Keyboard",
  "price": 3000.0,
  "stock": 30
}
```

---

### Test 2: View All Products

**Endpoint:** `GET /api/products`

**Request:**
```
GET {{baseUrl}}/api/products
```

**Expected Response (200 OK):**
```json
[
  {
    "id": "65abc123...",
    "name": "Laptop",
    "price": 50000.0,
    "stock": 10
  },
  {
    "id": "65xyz789...",
    "name": "Mouse",
    "price": 1000.0,
    "stock": 50
  }
]
```

---

### Test 3: Add Items to Cart

**Endpoint:** `POST /api/cart/add`

**Request:**
```
POST {{baseUrl}}/api/cart/add
Content-Type: application/json

{
  "userId": "{{userId}}",
  "productId": "{{productId}}",
  "quantity": 2
}
```

**Expected Response (200 OK):**
```json
{
  "id": "cart123",
  "userId": "user123",
  "productId": "65abc123...",
  "quantity": 2
}
```

**Tips:**
- Make sure `productId` variable is set
- Add multiple items by changing productId and quantity
- If you add same product again, quantity will increase

---

### Test 4: View Cart

**Endpoint:** `GET /api/cart/{userId}`

**Request:**
```
GET {{baseUrl}}/api/cart/{{userId}}
```

**Expected Response (200 OK):**
```json
[
  {
    "id": "cart123",
    "productId": "65abc123...",
    "quantity": 2,
    "product": {
      "id": "65abc123...",
      "name": "Laptop",
      "price": 50000.0,
      "stock": 10,
      "description": "Gaming Laptop"
    }
  }
]
```

**Verify:**
- All items you added are listed
- Product details are populated
- Quantities are correct

---

### Test 5: Create Order from Cart

**Endpoint:** `POST /api/orders`

**Request:**
```
POST {{baseUrl}}/api/orders
Content-Type: application/json

{
  "userId": "{{userId}}"
}
```

**Expected Response (200 OK):**
```json
{
  "id": "order123",
  "userId": "user123",
  "totalAmount": 100000.0,
  "status": "CREATED",
  "items": [
    {
      "id": "orderItem1",
      "orderId": "order123",
      "productId": "65abc123...",
      "quantity": 2,
      "price": 50000.0
    }
  ]
}
```

**Action:**
- Copy the `id` from response
- Set `orderId` variable = copied ID

**Verify:**
- Total amount is calculated correctly (quantity × price)
- Status is "CREATED"
- Cart is now empty (test step 4 again)
- Product stock is reduced

---

### Test 6: Verify Cart is Cleared

**Request:**
```
GET {{baseUrl}}/api/cart/{{userId}}
```

**Expected Response (200 OK):**
```json
[]
```

**Note:** Cart should be empty after order creation

---

### Test 7: Get Order Details

**Endpoint:** `GET /api/orders/{orderId}`

**Request:**
```
GET {{baseUrl}}/api/orders/{{orderId}}
```

**Expected Response (200 OK):**
```json
{
  "id": "order123",
  "userId": "user123",
  "totalAmount": 100000.0,
  "status": "CREATED",
  "payment": null,
  "items": [...]
}
```

---

### Test 8: Create Payment (Stripe Integration)

**Endpoint:** `POST /api/payments/create`

**Request:**
```
POST {{baseUrl}}/api/payments/create
Content-Type: application/json

{
  "orderId": "{{orderId}}",
  "amount": 100000.0,
  "currency": "inr"
}
```

**Expected Response (200 OK):**
```json
{
  "id": "payment123",
  "orderId": "order123",
  "amount": 100000.0,
  "currency": "inr",
  "status": "PENDING",
  "paymentId": "pi_3abc123stripe456",
  "stripePaymentIntentId": "pi_3abc123stripe456",
  "clientSecret": "pi_3abc123stripe456_secret_xyz",
  "createdAt": "2026-01-19T..."
}
```

**Action:**
- Copy `paymentId` and set it in environment variables
- Copy `clientSecret` for frontend integration (optional)

**Note:** This creates a Stripe PaymentIntent. The amount is automatically converted to cents (100000.0 → 10000000 cents)

---

### Test 9: Simulate Payment Webhook (Manual Testing)

**Endpoint:** `POST /api/webhooks/payment`

**Request:**
```
POST {{baseUrl}}/api/webhooks/payment
Content-Type: application/json

{
  "orderId": "{{orderId}}",
  "status": "SUCCESS",
  "paymentId": "{{paymentId}}"
}
```

**Expected Response (200 OK):**
```json
{
  "message": "Webhook processed successfully"
}
```

**This simulates a successful payment callback**

---

### Test 10: Verify Order Status Updated

**Request:**
```
GET {{baseUrl}}/api/orders/{{orderId}}
```

**Expected Response (200 OK):**
```json
{
  "id": "order123",
  "userId": "user123",
  "totalAmount": 100000.0,
  "status": "PAID",
  "payment": {
    "id": "payment123",
    "orderId": "order123",
    "amount": 100000.0,
    "status": "SUCCESS",
    "paymentId": "pi_3abc123stripe456",
    "createdAt": "2026-01-19T..."
  },
  "items": [...]
}
```

**Verify:**
- ✅ Order status changed from "CREATED" to "PAID"
- ✅ Payment object is populated
- ✅ Payment status is "SUCCESS"

---

## 🔄 Test 11: Test Failed Payment Scenario

### Create New Order
Repeat steps 3-7 to create a new order

### Simulate Failed Payment Webhook

**Request:**
```
POST {{baseUrl}}/api/webhooks/payment
Content-Type: application/json

{
  "orderId": "{{orderId}}",
  "status": "FAILED",
  "paymentId": "{{paymentId}}"
}
```

### Verify Order Status

**Request:**
```
GET {{baseUrl}}/api/orders/{{orderId}}
```

**Expected:**
- Order status = "FAILED"
- Payment status = "FAILED"

---

## 🧹 Test 12: Clear Cart (Manual)

**Endpoint:** `DELETE /api/cart/{userId}/clear`

**Request:**
```
DELETE {{baseUrl}}/api/cart/{{userId}}/clear
```

**Expected Response (200 OK):**
```json
{
  "message": "Cart cleared successfully"
}
```

---

## 🎯 Testing with Real Stripe (Optional)

### Setup:
1. Get Stripe Test API keys from https://dashboard.stripe.com/test/apikeys
2. Update `application.properties`:
   ```properties
   stripe.api.key=sk_test_YOUR_SECRET_KEY
   stripe.webhook.secret=whsec_YOUR_WEBHOOK_SECRET
   ```
3. Restart application

### Test Real Stripe Flow:
1. Create order (steps 1-5)
2. Create payment (step 8)
3. Use the `clientSecret` from response
4. Go to Stripe Dashboard → Payments
5. Find your PaymentIntent
6. Complete payment using Stripe's test card: `4242 4242 4242 4242`
7. Stripe will automatically call your webhook

### Setup Stripe Webhook (for real testing):
1. Use **ngrok** to expose local server:
   ```bash
   ngrok http 8080
   ```
2. Copy the ngrok URL (e.g., https://abc123.ngrok.io)
3. In Stripe Dashboard → Webhooks:
   - Add endpoint: `https://abc123.ngrok.io/api/webhooks/stripe`
   - Select events: `payment_intent.succeeded`, `payment_intent.payment_failed`
   - Copy webhook signing secret
4. Update `stripe.webhook.secret` in application.properties
5. Restart application

---

## 📊 Auto-Save Variables in Postman

To automatically save IDs from responses, add this to **Tests** tab:

### For Create Product Request:
```javascript
var jsonData = pm.response.json();
if (jsonData.id) {
    pm.environment.set("productId", jsonData.id);
    console.log("Product ID saved: " + jsonData.id);
}
```

### For Create Order Request:
```javascript
var jsonData = pm.response.json();
if (jsonData.id) {
    pm.environment.set("orderId", jsonData.id);
    console.log("Order ID saved: " + jsonData.id);
}
```

### For Create Payment Request:
```javascript
var jsonData = pm.response.json();
if (jsonData.paymentId) {
    pm.environment.set("paymentId", jsonData.paymentId);
    console.log("Payment ID saved: " + jsonData.paymentId);
}
if (jsonData.clientSecret) {
    pm.environment.set("clientSecret", jsonData.clientSecret);
}
```

---

## ❌ Common Errors & Solutions

### Error: "Cart is empty"
**Solution:** Add items to cart first (Test 3)

### Error: "Insufficient stock for product"
**Solution:** Check product stock, create new product with more stock

### Error: "Product not found"
**Solution:** Make sure `productId` variable is set correctly

### Error: "Order is not in CREATED status"
**Solution:** Cannot create payment for already paid/failed orders. Create new order.

### Error: Connection refused (MongoDB)
**Solution:** 
```bash
brew services start mongodb-community
```

### Error: Port 8080 already in use
**Solution:**
```bash
lsof -i :8080
kill -9 <PID>
```

---

## 📋 Complete Test Checklist

Use this checklist to ensure all APIs work:

- [ ] Create 3 products successfully
- [ ] Get all products returns list
- [ ] Add items to cart (2-3 different products)
- [ ] View cart shows all items with product details
- [ ] Create order from cart succeeds
- [ ] Verify cart is cleared after order
- [ ] Verify product stock is reduced
- [ ] Get order details shows order with items
- [ ] Create payment returns Stripe PaymentIntent
- [ ] Send success webhook updates order to PAID
- [ ] Send failed webhook updates order to FAILED
- [ ] Clear cart manually works

---

## 🎨 Postman Collection Organization

Organize your requests in folders:

```
📁 E-Commerce Backend - Stripe
  📁 1. Products
    ├─ Create Product - Laptop
    ├─ Create Product - Mouse
    ├─ Create Product - Keyboard
    └─ Get All Products
  📁 2. Cart
    ├─ Add to Cart
    ├─ View Cart
    └─ Clear Cart
  📁 3. Orders
    ├─ Create Order
    └─ Get Order Details
  📁 4. Payments
    ├─ Create Payment (Stripe)
    └─ Get Payment Status
  📁 5. Webhooks
    ├─ Payment Webhook - Success
    └─ Payment Webhook - Failed
```

---

## 🎓 Testing Best Practices

1. **Always test in order:** Products → Cart → Order → Payment → Webhook
2. **Use variables:** Never hardcode IDs, use environment variables
3. **Save responses:** Keep track of created IDs
4. **Test edge cases:** Empty cart, insufficient stock, duplicate payments
5. **Clean data:** Clear cart between test runs
6. **Check MongoDB:** Verify data is persisted
7. **Monitor logs:** Watch application console for errors

---

## 🔍 Verify in MongoDB

After testing, check your data:

```bash
# Connect to MongoDB
mongo

# Switch to ecommerce database
use ecommerce

# View all products
db.products.find().pretty()

# View cart items
db.cart_items.find().pretty()

# View orders
db.orders.find().pretty()

# View payments
db.payments.find().pretty()

# View order items
db.order_items.find().pretty()
```

---

## 📝 Quick Test Script

Here's a quick curl script to test all endpoints:

```bash
#!/bin/bash

BASE_URL="http://localhost:8080"
USER_ID="user123"

# 1. Create Product
PRODUCT=$(curl -s -X POST $BASE_URL/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop","price":50000.0,"stock":10}')
PRODUCT_ID=$(echo $PRODUCT | jq -r '.id')
echo "Created Product: $PRODUCT_ID"

# 2. Add to Cart
curl -X POST $BASE_URL/api/cart/add \
  -H "Content-Type: application/json" \
  -d "{\"userId\":\"$USER_ID\",\"productId\":\"$PRODUCT_ID\",\"quantity\":2}"

# 3. Create Order
ORDER=$(curl -s -X POST $BASE_URL/api/orders \
  -H "Content-Type: application/json" \
  -d "{\"userId\":\"$USER_ID\"}")
ORDER_ID=$(echo $ORDER | jq -r '.id')
echo "Created Order: $ORDER_ID"

# 4. Create Payment
PAYMENT=$(curl -s -X POST $BASE_URL/api/payments/create \
  -H "Content-Type: application/json" \
  -d "{\"orderId\":\"$ORDER_ID\",\"amount\":100000.0,\"currency\":\"inr\"}")
PAYMENT_ID=$(echo $PAYMENT | jq -r '.paymentId')
echo "Created Payment: $PAYMENT_ID"

# 5. Webhook Success
curl -X POST $BASE_URL/api/webhooks/payment \
  -H "Content-Type: application/json" \
  -d "{\"orderId\":\"$ORDER_ID\",\"status\":\"SUCCESS\",\"paymentId\":\"$PAYMENT_ID\"}"

# 6. Verify Order
curl -s $BASE_URL/api/orders/$ORDER_ID | jq
```

---

## 🎯 Success Indicators

Your testing is successful when:

✅ All products created with unique IDs  
✅ Cart operations work smoothly  
✅ Order creation clears cart automatically  
✅ Stock updates correctly after order  
✅ Payment creation returns Stripe PaymentIntent  
✅ Webhook updates order status to PAID/FAILED  
✅ All data persists in MongoDB  
✅ No 500 errors in responses  
✅ Response times are acceptable (<1 second)

---

## 🚀 Ready to Test!

You're now ready to comprehensively test your e-commerce backend with Stripe integration!

**Start with:** Create a few products, add them to cart, and complete a full purchase flow.

Good luck! 🎉

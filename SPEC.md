# FoodBook - Food Booking Application Specification

## 1. Project Overview

**Project Name:** FoodBook  
**Project Type:** Full-stack Food Delivery Platform (Swiggy Clone)  
**Core Functionality:** A food ordering and delivery platform connecting customers with local restaurants, featuring restaurant discovery, menu browsing, cart management, order placement, and order tracking.  
**Target Users:** Hungry customers, restaurant owners, delivery partners, and admin operators.

## 2. Technology Stack

### Backend
- **Framework:** Spring Boot 3.2.x
- **Language:** Java 17+
- **Build Tool:** Maven
- **Database:** H2 (In-memory for development)
- **ORM:** Spring Data JPA / Hibernate
- **Security:** Spring Security with JWT Authentication
- **API Documentation:** SpringDoc OpenAPI (Swagger)
- **Validation:** Jakarta Validation

### Frontend
- **Framework:** React 18 with Vite
- **UI Library:** Material UI (MUI) v5
- **State Management:** React Context + useReducer
- **HTTP Client:** Axios
- **Routing:** React Router v6
- **Form Handling:** React Hook Form

### Architecture
- **Pattern:** RESTful API + Microservices-ready architecture
- **Layers:** Controller → Service → Repository

## 3. Feature List

### Customer Features
1. **User Authentication**
   - Registration with email/password
   - Login with JWT tokens
   - Profile management
   - Address management (multiple addresses)

2. **Restaurant Discovery**
   - Browse restaurants by category
   - Search restaurants by name or cuisine
   - Filter by rating, delivery time, cuisine type
   - Sort by popularity, rating, delivery time

3. **Menu Browsing**
   - View restaurant details and info
   - Browse menu categories
   - View dish details with images
   - View prices and ratings

4. **Cart Management**
   - Add/remove items to cart
   - Update item quantities
   - Apply promo codes
   - View cart summary

5. **Order Management**
   - Place order with delivery address
   - Multiple payment options (COD, Online)
   - Order confirmation
   - Order history
   - Order status tracking (Pending, Confirmed, Preparing, Out for Delivery, Delivered)

6. **Reviews & Ratings**
   - Rate restaurants (1-5 stars)
   - Rate individual dishes
   - Write reviews

### Restaurant Owner Features (API-based)
1. Restaurant profile management
2. Menu management (add/update/delete items)
3. Order management (view and update status)
4. View analytics dashboard

### Admin Features (API-based)
1. Manage all restaurants
2. Manage users
3. View all orders
4. System configuration

## 4. UI/UX Design Direction

### Overall Visual Style
- **Design System:** Material Design 3 (MUI)
- **Theme:** Modern, clean, food-centric
- **Typography:** Roboto font family
- **Iconography:** MUI Icons

### Color Scheme
- **Primary:** Deep Orange (#FF5722) - Food-inspired, appetizing
- **Secondary:** Teal (#009688) - Fresh, complementary
- **Background:** Light gray (#FAFAFA) for main, White (#FFFFFF) for cards
- **Text:** Dark gray (#212121) for primary, Medium gray (#757575) for secondary
- **Accent:** Amber (#FFC107) for ratings/stars

### Layout Approach
- **Navigation:** Top navbar with logo, search, location, user menu
- **Main Layout:** 
  - Homepage: Hero banner + restaurant grid
  - Restaurant page: Sticky header with restaurant info, tabbed content (Menu, Reviews, Info)
  - Cart: Slide-out drawer from right
  - Checkout: Multi-step wizard
- **Responsive:** Mobile-first design, breakpoints at 600px, 900px, 1200px

### Key UI Components
- Restaurant cards with image, name, cuisine, rating, delivery time, price range
- Food item cards with image, name, description, price, add button
- Cart icon with item count badge
- Order status tracker with timeline
- Star rating component

## 5. Database Schema

### Core Entities

```
User
├── id (Long, PK)
├── email (String, unique)
├── password (String, hashed)
├── firstName (String)
├── lastName (String)
├── phone (String)
├── role (Enum: CUSTOMER, RESTAURANT_OWNER, ADMIN)
├── createdAt (Timestamp)
└── updatedAt (Timestamp)

Address
├── id (Long, PK)
├── userId (Long, FK)
├── label (String) - Home, Work, Other
├── streetAddress (String)
├── city (String)
├── state (String)
├── zipCode (String)
├── latitude (Double)
├── longitude (Double)
├── isDefault (Boolean)
└── createdAt (Timestamp)

Restaurant
├── id (Long, PK)
├── ownerId (Long, FK to User)
├── name (String)
├── description (String)
├── cuisineType (String)
├── address (String)
├── city (String)
├── latitude (Double)
├── longitude (Double)
├── phone (String)
├── email (String)
├── rating (Double)
├── ratingCount (Integer)
├── priceRange (Enum: BUDGET, MODERATE, EXPENSIVE)
├── deliveryTimeMinutes (Integer)
├── deliveryFee (Double)
├── minOrderAmount (Double)
├── isActive (Boolean)
├── imageUrl (String)
├── openingTime (String)
├── closingTime (String)
└── createdAt (Timestamp)

Category
├── id (Long, PK)
├── restaurantId (Long, FK)
├── name (String)
├── description (String)
├── displayOrder (Integer)
└── isActive (Boolean)

MenuItem
├── id (Long, PK)
├── categoryId (Long, FK)
├── name (String)
├── description (String)
├── price (Double)
├── imageUrl (String)
├── isVeg (Boolean)
├── isAvailable (Boolean)
├── rating (Double)
├── ratingCount (Integer)
├── prepTimeMinutes (Integer)
└── createdAt (Timestamp)

Cart
├── id (Long, PK)
├── userId (Long, FK)
├── restaurantId (Long, FK)
├── createdAt (Timestamp)
└── updatedAt (Timestamp)

CartItem
├── id (Long, PK)
├── cartId (Long, FK)
├── menuItemId (Long, FK)
├── quantity (Integer)
├── price (Double) - Snapshot of price at add time
└── specialInstructions (String)

Order
├── id (Long, PK)
├── userId (Long, FK)
├── restaurantId (Long, FK)
├── orderNumber (String, unique)
├── status (Enum: PENDING, CONFIRMED, PREPARING, OUT_FOR_DELIVERY, DELIVERED, CANCELLED)
├── subtotal (Double)
├── deliveryFee (Double)
├── tax (Double)
├── discount (Double)
├── total (Double)
├── deliveryAddressId (Long, FK)
├── paymentMethod (Enum: COD, ONLINE)
├── paymentStatus (Enum: PENDING, PAID, REFUNDED)
├── promoCode (String)
├── estimatedDeliveryTime (Timestamp)
├── placedAt (Timestamp)
├── confirmedAt (Timestamp)
├── deliveredAt (Timestamp)
└── cancelledAt (Timestamp)

OrderItem
├── id (Long, PK)
├── orderId (Long, FK)
├── menuItemId (Long, FK)
├── itemName (String) - Snapshot
├── quantity (Integer)
├── price (Double) - Snapshot
├── specialInstructions (String)
└── rating (Integer)

Review
├── id (Long, PK)
├── userId (Long, FK)
├── restaurantId (Long, FK)
├── orderId (Long, FK)
├── rating (Integer, 1-5)
├── comment (String)
├── createdAt (Timestamp)
└── isVisible (Boolean)

PromoCode
├── id (Long, PK)
├── code (String, unique)
├── description (String)
├── discountType (Enum: PERCENTAGE, FIXED)
├── discountValue (Double)
├── minOrderAmount (Double)
├── maxDiscount (Double)
├── usageLimit (Integer)
├── usedCount (Integer)
├── validFrom (Timestamp)
├── validTo (Timestamp)
└── isActive (Boolean)
```

## 6. API Endpoints

### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `POST /api/auth/refresh` - Refresh token
- `GET /api/auth/profile` - Get current user profile
- `PUT /api/auth/profile` - Update profile

### Restaurants
- `GET /api/restaurants` - List restaurants (with filters)
- `GET /api/restaurants/{id}` - Get restaurant details
- `GET /api/restaurants/{id}/menu` - Get restaurant menu
- `GET /api/restaurants/search?q={query}` - Search restaurants
- `GET /api/restaurants/categories` - List categories

### Cart
- `GET /api/cart` - Get user's cart
- `POST /api/cart/items` - Add item to cart
- `PUT /api/cart/items/{id}` - Update cart item
- `DELETE /api/cart/items/{id}` - Remove from cart
- `DELETE /api/cart` - Clear cart

### Orders
- `POST /api/orders` - Create order
- `GET /api/orders` - List user's orders
- `GET /api/orders/{id}` - Get order details
- `PUT /api/orders/{id}/cancel` - Cancel order
- `PUT /api/orders/{id}/status` - Update order status (restaurant owner)

### Reviews
- `POST /api/reviews` - Add review
- `GET /api/restaurants/{id}/reviews` - Get restaurant reviews

### Address
- `GET /api/addresses` - List user addresses
- `POST /api/addresses` - Add address
- `PUT /api/addresses/{id}` - Update address
- `DELETE /api/addresses/{id}` - Delete address

### Promo Codes
- `POST /api/promo/validate` - Validate promo code

## 7. Project Structure

```
foodbook/
├── backend/                 # Spring Boot Backend
│   ├── pom.xml
│   ├── src/main/java/com/foodbook/
│   │   ├── FoodBookApplication.java
│   │   ├── config/
│   │   │   ├── SecurityConfig.java
│   │   │   └── JwtConfig.java
│   │   ├── controller/
│   │   │   ├── AuthController.java
│   │   │   ├── RestaurantController.java
│   │   │   ├── CartController.java
│   │   │   ├── OrderController.java
│   │   │   └── ...
│   │   ├── service/
│   │   │   ├── AuthService.java
│   │   │   ├── RestaurantService.java
│   │   │   ├── CartService.java
│   │   │   ├── OrderService.java
│   │   │   └── ...
│   │   ├── repository/
│   │   ├── model/
│   │   │   ├── entity/
│   │   │   ├── dto/
│   │   │   └── enums/
│   │   ├── security/
│   │   │   ├── JwtTokenProvider.java
│   │   │   └── JwtAuthenticationFilter.java
│   │   └── exception/
│   └── src/main/resources/
│       ├── application.properties
│       └── data.sql
│
├── frontend/                # React Frontend
│   ├── package.json
│   ├── vite.config.js
│   ├── src/
│   │   ├── main.jsx
│   │   ├── App.jsx
│   │   ├── api/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── context/
│   │   ├── hooks/
│   │   ├── theme/
│   │   └── utils/
│   └── index.html
│
└── README.md
```

## 8. Implementation Phases

### Phase 1: Backend Setup & Core Entities
- Initialize Spring Boot project
- Configure H2 database
- Create all entity classes
- Set up JPA repositories
- Add sample data

### Phase 2: Authentication & Security
- Implement JWT authentication
- Create auth endpoints
- Secure API endpoints
- User registration/login flow

### Phase 3: Restaurant & Menu APIs
- CRUD for restaurants
- Menu management
- Search and filtering
- Category management

### Phase 4: Cart & Order APIs
- Cart operations
- Order placement
- Order status management
- Promo code validation

### Phase 5: Frontend Setup
- Initialize React + Vite project
- Set up MUI theme
- Create layout components
- Set up routing

### Phase 6: Frontend Features
- Authentication pages
- Home page with restaurant listing
- Restaurant detail page
- Cart functionality
- Checkout flow
- Order tracking

### Phase 7: Integration & Polish
- Connect frontend to backend
- Add animations and transitions
- Error handling
- Responsive design polish

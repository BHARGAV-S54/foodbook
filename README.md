# FoodBook - Swiggy Clone

A full-stack food delivery application built with Java Spring Boot backend and React frontend.

## Features

- **User Authentication**: Register, login with JWT tokens
- **Restaurant Discovery**: Browse, search, and filter restaurants
- **Menu Browsing**: View restaurant menus with categories
- **Cart Management**: Add, update, remove items
- **Order Placement**: Checkout with address selection and payment
- **Order Tracking**: Real-time order status updates
- **Reviews & Ratings**: Rate restaurants and dishes

## Tech Stack

### Backend
- Java 17
- Spring Boot 3.2
- Spring Security with JWT
- Spring Data JPA
- H2 Database
- Lombok

### Frontend
- React 18
- Vite
- Material UI v5
- React Router v6
- React Hook Form
- Axios

## Getting Started

### Prerequisites
- JDK 17+
- Node.js 18+
- Maven

### Backend Setup

1. Navigate to the backend directory:
```bash
cd backend
```

2. Build the project:
```bash
mvn clean install
```

3. Run the application:
```bash
mvn spring-boot:run
```

The backend will start at `http://localhost:8080`

### Frontend Setup

1. Navigate to the frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm run dev
```

The frontend will start at `http://localhost:5173`

## Demo Credentials

- **Email**: john@example.com
- **Password**: password123

## API Documentation

When the backend is running, access Swagger UI at:
- http://localhost:8080/swagger-ui.html

H2 Console is available at:
- http://localhost:8080/h2-console

## Project Structure

```
foodbook/
├── backend/                 # Spring Boot Backend
│   ├── src/main/java/com/foodbook/
│   │   ├── config/        # Configuration classes
│   │   ├── controller/     # REST Controllers
│   │   ├── service/        # Business logic
│   │   ├── repository/     # JPA Repositories
│   │   ├── model/          # Entities, DTOs, Enums
│   │   ├── security/       # JWT Security
│   │   └── exception/      # Exception handlers
│   └── src/main/resources/
│       └── application.properties
│
├── frontend/               # React Frontend
│   ├── src/
│   │   ├── api/           # API endpoints
│   │   ├── components/    # Reusable components
│   │   ├── context/        # React Context
│   │   ├── pages/         # Page components
│   │   ├── theme/         # MUI theme
│   │   └── utils/         # Utility functions
│   └── package.json
│
└── SPEC.md                 # Project specification
```

## Sample Data

The application comes pre-loaded with sample data including:
- 5 restaurants (Italian, Chinese, Indian, Japanese, American)
- Multiple menu categories and items
- Demo user account
- Sample promo codes (WELCOME20, FLAT50, FREEDELIVERY)

## License

MIT License

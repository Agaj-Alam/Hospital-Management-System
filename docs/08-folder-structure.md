# 8. Folder Structure Documentation

## Backend Structure
```
backend/
├── pom.xml                           # Maven dependencies and build config
└── src/main/
    ├── java/com/hospital/
    │   ├── HospitalApplication.java  # Spring Boot entry point
    │   ├── config/
    │   │   ├── SecurityConfig.java   # Spring Security rules (URL auth, filters)
    │   │   ├── CorsConfig.java       # Cross-origin config for React frontend
    │   │   └── DataSeeder.java       # Seeds initial data on startup
    │   ├── controller/
    │   │   ├── AuthController.java   # Login/register endpoints
    │   │   ├── PatientController.java # Patient-only endpoints
    │   │   ├── DoctorController.java # Doctor-only endpoints
    │   │   ├── AdminController.java  # Admin-only endpoints
    │   │   └── PublicController.java # Public endpoints (no auth)
    │   ├── dto/                      # Request/response data shapes
    │   ├── entity/                   # JPA entities (database tables)
    │   ├── enums/                    # Role, Status enums
    │   ├── exception/                # Custom exceptions + global handler
    │   ├── repository/               # Spring Data JPA interfaces
    │   ├── security/
    │   │   ├── JwtTokenProvider.java         # Token create/validate
    │   │   ├── JwtAuthenticationFilter.java  # Intercepts every request
    │   │   ├── JwtAuthenticationEntryPoint.java # Handles 401 errors
    │   │   └── CustomUserDetailsService.java # Loads users for Spring Security
    │   └── service/                  # Business logic layer
    └── resources/
        └── application.properties    # Database, JWT, CORS config

## Frontend Structure
frontend/
├── index.html                    # HTML entry point
├── package.json                  # NPM dependencies
├── tailwind.config.js            # Tailwind color palette + fonts
└── src/
    ├── main.jsx                  # React DOM render
    ├── App.jsx                   # Routes + Redux Provider + menus
    ├── index.css                 # Tailwind directives + custom classes
    ├── api/
    │   ├── axios.js              # Axios instance with JWT interceptors
    │   └── endpoints.js          # All API functions by role
    ├── store/
    │   ├── index.js              # Redux store configuration
    │   └── slices/               # Feature slices (auth, appointments, etc.)
    ├── routes/
    │   └── ProtectedRoute.jsx    # Role-based route guard
    ├── layouts/
    │   └── DashboardLayout.jsx   # Sidebar + Navbar + content layout
    ├── components/               # Reusable UI components
    │   ├── Sidebar.jsx
    │   ├── Navbar.jsx
    │   ├── StatsCard.jsx
    │   ├── DataTable.jsx
    │   ├── Modal.jsx
    │   ├── StatusBadge.jsx
    │   └── LoadingSpinner.jsx
    └── pages/
        ├── auth/                 # Login, Register
        ├── patient/              # Patient dashboard pages
        ├── doctor/               # Doctor dashboard pages
        └── admin/                # Admin dashboard pages
```

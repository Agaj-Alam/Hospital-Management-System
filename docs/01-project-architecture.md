# 1. Project Architecture

## Overview
MedCare HMS follows a **3-tier architecture**: Frontend (React) → Backend (Spring Boot) → Database (H2).

## Request Flow
```
User Browser
    │
    ▼
React Frontend (port 5173)
    │ Axios HTTP requests
    ▼
Spring Boot Backend (port 8080)
    │
    ├── Controller Layer → receives HTTP requests, validates input
    ├── Service Layer    → business logic, data transformation
    ├── Repository Layer → database queries via Spring Data JPA
    │
    ▼
H2 Database (in-memory)
```

## Backend Architecture (Layered Pattern)
- **Controller**: REST endpoints, request/response handling, `@RestController`
- **Service**: Business logic, validations, DTO conversions, `@Service`
- **Repository**: Database operations, auto-generated queries, `@Repository`
- **Entity**: JPA entities mapping to database tables, `@Entity`
- **DTO**: Data Transfer Objects for API request/response shaping
- **Security**: JWT filter chain, token provider, auth entry point
- **Config**: Security, CORS, data seeder configurations
- **Exception**: Global exception handler for consistent error responses

## Frontend Architecture (Component-Based)
- **Redux Store**: Centralized state management with slices per feature
- **API Layer**: Axios instance with JWT interceptors
- **Routes**: React Router with ProtectedRoute for RBAC
- **Layouts**: DashboardLayout wrapping role-specific pages
- **Components**: Reusable UI components (Sidebar, Navbar, DataTable, Modal)
- **Pages**: Feature pages organized by role (admin, doctor, patient)

## State Management Flow
```
User Action → dispatch(asyncThunk) → API call via Axios → 
Backend Response → Redux reducer updates state → 
React re-renders component with new data
```

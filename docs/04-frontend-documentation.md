# 4. Frontend Documentation

## Routing Structure
- `/login` → LoginPage (public)
- `/register` → RegisterPage (public)
- `/patient/*` → Patient dashboard (ROLE_PATIENT only)
- `/doctor/*` → Doctor dashboard (ROLE_DOCTOR only)
- `/admin/*` → Admin dashboard (ROLE_ADMIN only)

## Protected Routes
`ProtectedRoute` component wraps role-specific layouts:
1. Checks `token` and `user` from Redux auth state
2. No token → redirect to `/login`
3. Wrong role → redirect to user's own dashboard
4. Correct role → render children

## Redux State Management
Each feature has a "slice" with: state, reducers, async thunks.
- `authSlice` — login/register/logout, persists to localStorage
- `appointmentSlice` — CRUD for patient/doctor/admin views
- `doctorSlice` — doctor list and management
- `departmentSlice` — department CRUD
- `patientSlice` — admin patient management
- `paymentSlice` — payment queries

## API Integration
- `src/api/axios.js` — centralized Axios instance with JWT interceptors
- `src/api/endpoints.js` — all API functions grouped by role
- Request interceptor adds `Bearer <token>` to every request
- Response interceptor handles 401 by clearing auth and redirecting

## Component Structure
- `Sidebar` — role-specific navigation with active state highlighting
- `Navbar` — user info display and logout button
- `DashboardLayout` — responsive layout wrapping sidebar + navbar + content
- `StatsCard` — gradient metric cards for dashboards
- `DataTable` — searchable table with custom cell rendering
- `Modal` — backdrop blur overlay for forms
- `StatusBadge` — color-coded status pills
- `LoadingSpinner` — animated loading indicator

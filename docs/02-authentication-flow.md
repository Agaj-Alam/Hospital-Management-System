# 2. Authentication Flow

## JWT Authentication Step-by-Step

### Registration Flow
1. User fills registration form (name, email, password, phone)
2. React dispatches `registerUser` async thunk
3. Axios sends `POST /api/auth/register` with form data
4. **AuthController** receives the request, validates with `@Valid`
5. **AuthService.register()** runs:
   - Checks if email exists in database
   - Hashes password using BCrypt: `passwordEncoder.encode(password)`
   - Creates User entity with `ROLE_PATIENT`
   - Creates Patient profile entity
   - Generates JWT token via `JwtTokenProvider.generateTokenFromEmail()`
6. Returns `AuthResponse` with token + user data
7. Frontend stores token in `localStorage` and user in Redux store
8. User is redirected to `/patient` dashboard

### Login Flow
1. User enters email + password
2. React dispatches `loginUser` async thunk
3. Axios sends `POST /api/auth/login`
4. **AuthService.login()** runs:
   - `AuthenticationManager.authenticate()` is called
   - This triggers `CustomUserDetailsService.loadUserByUsername(email)`
   - User is loaded from DB, password is verified via BCrypt
   - If valid, `Authentication` object is created
5. JWT token is generated from the Authentication object
6. Token + user data returned to frontend
7. Stored in localStorage + Redux

### Token Validation (Every Request)
1. Frontend sends request with `Authorization: Bearer <token>` header
2. `JwtAuthenticationFilter.doFilterInternal()` runs:
   - Extracts token from header (strips "Bearer " prefix)
   - Calls `JwtTokenProvider.validateToken(token)` to verify signature + expiry
   - Calls `JwtTokenProvider.getUsernameFromToken(token)` to get email
   - Loads user via `CustomUserDetailsService`
   - Sets `SecurityContextHolder` with authenticated user
3. Request continues to controller if role matches

### Spring Security Filter Chain
```
Request → CorsFilter → JwtAuthenticationFilter → AuthorizationFilter → Controller
```

### Login Persistence
- Token stored in `localStorage` (survives page refresh)
- On app load, `authSlice` initialState reads from localStorage
- If token exists but is expired, 401 response triggers logout via Axios interceptor

### Role-Based Authorization
- Backend: URL patterns in SecurityConfig (`/api/admin/**` → `hasRole("ADMIN")`)
- Frontend: `ProtectedRoute` component checks `user.role` from Redux store

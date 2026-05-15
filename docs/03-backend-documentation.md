# 3. Backend Documentation

## Layers Explained

### Controller Layer
Controllers receive HTTP requests and return responses. They don't contain business logic.
- `AuthController` — `/api/auth/**` (public)
- `PatientController` — `/api/patient/**` (ROLE_PATIENT)
- `DoctorController` — `/api/doctor/**` (ROLE_DOCTOR)
- `AdminController` — `/api/admin/**` (ROLE_ADMIN)
- `PublicController` — `/api/public/**` (public)

### Service Layer
Services contain all business logic, validation, and entity-to-DTO conversion.
- `AuthService` — registration, login, password change
- `DoctorService` — CRUD, search, department filtering
- `PatientService` — profile management, status toggle
- `AppointmentService` — booking, cancellation, status updates
- `DepartmentService` — CRUD operations
- `AvailabilityService` — time slot management
- `PrescriptionService` — add/query prescriptions
- `PaymentService` — payment queries, revenue calculation

### Repository Layer
Spring Data JPA repositories auto-generate SQL from method names.
- `findByEmail(String email)` → `SELECT * FROM users WHERE email = ?`
- Custom queries use `@Query` for complex SQL (e.g., revenue calculation)

## Entity Relationships Summary
| Relationship | Type | Description |
|---|---|---|
| User ↔ Doctor | OneToOne | Doctor IS a user |
| User ↔ Patient | OneToOne | Patient IS a user |
| Department → Doctor | OneToMany | Dept has many doctors |
| Doctor → Appointment | OneToMany | Doctor has many appointments |
| Patient → Appointment | OneToMany | Patient has many appointments |
| Appointment → Payment | OneToOne | Each apt has one payment |
| Appointment → Prescription | OneToMany | Apt can have many prescriptions |
| Doctor → Availability | OneToMany | Doctor has many time slots |

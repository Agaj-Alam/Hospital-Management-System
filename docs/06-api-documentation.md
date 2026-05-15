# 6. API Documentation

## Auth APIs (Public)

### POST /api/auth/register
```json
Request: { "name": "John", "email": "john@mail.com", "password": "123456", "phone": "9876543210" }
Response: { "token": "eyJ...", "tokenType": "Bearer", "userId": 1, "name": "John", "email": "john@mail.com", "role": "ROLE_PATIENT" }
```

### POST /api/auth/login
```json
Request: { "email": "admin@hospital.com", "password": "admin123" }
Response: { "token": "eyJ...", "tokenType": "Bearer", "userId": 1, "name": "System Admin", "email": "admin@hospital.com", "role": "ROLE_ADMIN" }
```

## Patient APIs (ROLE_PATIENT)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/patient/dashboard | Dashboard data with upcoming appointments |
| GET | /api/patient/profile | Get patient profile |
| PUT | /api/patient/profile | Update profile |
| POST | /api/patient/appointments | Book appointment |
| GET | /api/patient/appointments | List all appointments |
| PUT | /api/patient/appointments/{id}/cancel | Cancel appointment |
| GET | /api/patient/payments | Payment history |
| GET | /api/patient/prescriptions | View prescriptions |

## Doctor APIs (ROLE_DOCTOR)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/doctor/dashboard | Dashboard with today's appointments |
| GET | /api/doctor/appointments | All appointments |
| PUT | /api/doctor/appointments/{id}/status | Accept/reject/complete |
| GET/POST | /api/doctor/availability | Manage time slots |
| PUT/DELETE | /api/doctor/availability/{id} | Update/delete slot |
| POST | /api/doctor/prescriptions | Add prescription |
| GET | /api/doctor/patients/{id}/history | Patient history |

## Admin APIs (ROLE_ADMIN)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/admin/dashboard | Statistics overview |
| CRUD | /api/admin/doctors | Doctor management |
| CRUD | /api/admin/departments | Department management |
| GET | /api/admin/patients | List patients |
| PUT | /api/admin/patients/{id}/status | Block/unblock |
| GET | /api/admin/appointments | All appointments |
| GET | /api/admin/payments | All payments |
| GET | /api/admin/reports | Revenue and statistics |

## Public APIs (No Auth)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/public/doctors | Search/filter doctors |
| GET | /api/public/doctors/{id} | Get doctor details |
| GET | /api/public/departments | List departments |
| GET | /api/public/doctors/{id}/availability | Doctor's schedule |

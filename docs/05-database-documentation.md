# 5. Database Documentation

## Tables

| Table | Description | Key Columns |
|-------|-------------|-------------|
| users | All system users | id, name, email, password (BCrypt), role, active |
| doctors | Doctor profiles | id, user_id (FK), specialization, consultation_fee, department_id (FK) |
| patients | Patient profiles | id, user_id (FK), date_of_birth, gender, blood_group |
| departments | Hospital departments | id, name, description, active |
| appointments | Patient-doctor visits | id, doctor_id (FK), patient_id (FK), date, time, status |
| payments | Transaction records | id, appointment_id (FK), amount, method, status |
| prescriptions | Medication records | id, appointment_id (FK), medication, dosage, duration |
| availability | Doctor time slots | id, doctor_id (FK), day_of_week, start_time, end_time |

## Relationships
- `users.id` → `doctors.user_id` (1:1)
- `users.id` → `patients.user_id` (1:1)
- `departments.id` → `doctors.department_id` (1:N)
- `doctors.id` → `appointments.doctor_id` (1:N)
- `patients.id` → `appointments.patient_id` (1:N)
- `appointments.id` → `payments.appointment_id` (1:1)
- `appointments.id` → `prescriptions.appointment_id` (1:N)
- `doctors.id` → `availability.doctor_id` (1:N)

## H2 Console Access
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:hospital_db`
- Username: `sa`
- Password: (empty)

## Seeded Data
On first startup, DataSeeder creates:
- 1 Admin user
- 5 Departments (Cardiology, Neurology, Orthopedic, Dermatology, Pediatrics)
- 5 Doctors with availability slots (Mon-Fri, 9AM-5PM, 30-min slots)

# 7. Project Setup Guide

## Prerequisites
- **Java 17+** (JDK) — [Download](https://adoptium.net/)
- **Maven 3.8+** — [Download](https://maven.apache.org/)
- **Node.js 18+** — [Download](https://nodejs.org/)
- **npm** (comes with Node.js)

## Running the Backend

```bash
# Navigate to backend directory
cd hospital-management-system/backend

# Install dependencies and run
mvn spring-boot:run
```

The backend starts on **http://localhost:8080**.
Database is auto-created and seeded with initial data.

### Default Credentials
| Role | Email | Password |
|------|-------|----------|
| Admin | admin@hospital.com | admin123 |
| Doctor | arun@hospital.com | doctor123 |
| Doctor | priya@hospital.com | doctor123 |
| Patient | Register via UI | — |

### H2 Database Console
1. Open **http://localhost:8080/h2-console**
2. JDBC URL: `jdbc:h2:mem:hospital_db`
3. Username: `sa`, Password: (leave empty)
4. Click "Connect" to browse tables

## Running the Frontend

```bash
# Navigate to frontend directory
cd hospital-management-system/frontend

# Install dependencies
npm install

# Start development server
npm run dev
```

The frontend starts on **http://localhost:5173**.

## Full Workflow Test
1. Start backend first (`mvn spring-boot:run`)
2. Start frontend (`npm run dev`)
3. Open http://localhost:5173
4. Login as admin (admin@hospital.com / admin123)
5. Explore the admin dashboard
6. Register a new patient account
7. Book an appointment
8. Login as a doctor and manage appointments

## Future: Migrate from H2 to MySQL
1. Add MySQL dependency to pom.xml:
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```
2. Update application.properties:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hospital_db
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.h2.console.enabled=false
```
3. Create the MySQL database: `CREATE DATABASE hospital_db;`
4. Restart the application — tables are auto-created by Hibernate

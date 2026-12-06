# RetailFlow – E-Commerce Product Catalogue and Order Administration System

A full-stack college project using Angular, Spring Boot, Spring Data JPA and MySQL.

## Technology
- Frontend: Angular 19, TypeScript, Bootstrap 5
- Backend: Java 17, Spring Boot 3.4.5, Spring Data JPA
- Database: MySQL 8+
- API testing: Postman

## Project structure
- `backend/` Spring Boot REST API
- `frontend/` Angular application
- `database/` MySQL schema and sample data
- `postman/` Postman collection
- `docs/` ER diagram and test cases

## 1. Database setup
1. Open MySQL Workbench.
2. Execute `database/ecommerce_db.sql`.
3. The script creates `ecommerce_admin` and inserts sample data.
4. Configure your MySQL username in `backend/src/main/resources/application.properties`.

The database password is read from the `DB_PASSWORD` environment variable.

## 2. Run the backend

Requirements: JDK 17+, Maven 3.8+, MySQL 8+.

Open PowerShell in the backend folder and run:

```powershell
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
mvn spring-boot:run
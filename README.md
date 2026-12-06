# E-Commerce Product Catalogue and Order Administration System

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
2. Open and execute `database/ecommerce_db.sql`.
3. The script creates `ecommerce_admin` and inserts sample categories, products and customers.
4. Update the MySQL username/password in `backend/src/main/resources/application.properties`.

Default local configuration:
- database: `ecommerce_admin`
- username: `root`
- password: change `YOUR_MYSQL_PASSWORD` to your local MySQL password

## 2. Run the backend
Requirements: JDK 17+, Maven 3.8+, MySQL 8+.

```bash
cd backend
mvn spring-boot:run
```

Backend URL: `http://localhost:8080`

## 3. Run the Angular frontend
Requirements: Node.js 20.11+ and npm.

```bash
cd frontend
npm install
npm start
```

Frontend URL: `http://localhost:4200`

The Angular app calls the Spring Boot API at `http://localhost:8080`.

## 4. Main API endpoints
| Resource | Endpoints |
|---|---|
| Categories | GET/POST `/api/categories`, GET/PUT/DELETE `/api/categories/{id}` |
| Products | GET/POST `/api/products`, GET/PUT/DELETE `/api/products/{id}` |
| Customers | GET/POST `/api/customers`, GET/PUT/DELETE `/api/customers/{id}` |
| Orders | GET/POST `/api/orders`, GET `/api/orders/{id}`, PUT `/api/orders/{id}/status`, DELETE `/api/orders/{id}` |
| Order items | POST `/api/orders/{orderId}/items`, PUT/DELETE `/api/order-items/{itemId}` |

Order creation and item changes recalculate subtotal, 5% tax and grand total on the server. Confirming an order checks and deducts stock. Cancelling a confirmed order restores stock. Product deletion is rejected when the product appears in order history.

## 5. Important notes
- This is an academic administration system, not a customer-facing checkout website.
- No payment gateway, login, shipping carrier or customer storefront is included, as required by the brief.
- Replace the sample database password before running.
- Verify all operations locally and capture your own screenshots. The supplied project cannot truthfully include screenshots of your own running environment.
- Add your team/student details to the project report before submission.

## 6. Build checks
Backend: `mvn test` or `mvn package` from `backend/`.
Frontend: `npm install` then `npm run build` from `frontend/`.

## 7. Suggested demonstration
1. Open dashboard and show product/customer/order counts.
2. Add a category, product and customer.
3. Create an order with two products.
4. Show backend-calculated subtotal, tax and grand total.
5. Change an item quantity and show recalculation.
6. Confirm the order and show stock reduction.
7. Cancel the order and show stock restoration.
8. Use Postman to demonstrate GET, POST, PUT and rejected DELETE.
9. Show the MySQL tables and foreign-key relationships in Workbench.

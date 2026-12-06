# Testing and Results Template

Fill the Actual Result and Pass/Fail columns after running the project.

| Test | Steps | Expected result | Actual result |
|---|---|---|---|
| Create category | POST a valid category | 201 Created; record appears in list | Pending |
| Create product | POST product with valid category | 201 Created | Pending |
| Create customer | POST valid customer | 201 Created | Pending |
| Create order | POST order with two product lines | Server calculates subtotal, 5% tax and total | Pending |
| Update item | Change quantity using PUT | Totals recalculate | Pending |
| Invalid quantity | Submit quantity 0 | 400 Bad Request | Pending |
| Confirm order | Set status to CONFIRMED | Stock is checked and deducted | Pending |
| Cancel order | Set confirmed order to CANCELLED | Stock is restored | Pending |
| Delete used product | DELETE product referenced by an order item | 409 Conflict | Pending |
| Persistence | Restart backend and reload records | Data remains in MySQL | Pending |

## Screenshot checklist
1. Angular and Spring Boot project structure.
2. Dashboard.
3. Successful create form and saved record.
4. Search/list and detail view.
5. Update operation.
6. Delete rejection or order cancellation.
7. Postman GET, POST, PUT and DELETE/status evidence.
8. MySQL tables, sample rows and foreign keys.

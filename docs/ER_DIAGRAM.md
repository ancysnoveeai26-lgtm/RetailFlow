# Entity Relationship Diagram

```mermaid
erDiagram
    CATEGORY ||--o{ PRODUCT : contains
    CUSTOMER ||--o{ SALES_ORDER : places
    SALES_ORDER ||--|{ ORDER_ITEM : contains
    PRODUCT ||--o{ ORDER_ITEM : referenced_by

    CATEGORY {
      bigint category_id PK
      varchar category_name UK
      varchar description
      boolean active
    }
    PRODUCT {
      bigint product_id PK
      varchar sku UK
      varchar product_name
      bigint category_id FK
      decimal unit_price
      int stock_quantity
      boolean active
    }
    CUSTOMER {
      bigint customer_id PK
      varchar customer_code UK
      varchar full_name
      varchar email
      varchar phone
      varchar billing_address
      varchar shipping_address
    }
    SALES_ORDER {
      bigint order_id PK
      varchar order_number UK
      bigint customer_id FK
      datetime order_date
      varchar order_status
      decimal subtotal
      decimal tax_amount
      decimal grand_total
    }
    ORDER_ITEM {
      bigint order_item_id PK
      bigint order_id FK
      bigint product_id FK
      int quantity
      decimal unit_price
      decimal line_total
    }
```

A category may contain zero or many products. A customer may place zero or many orders. Each order belongs to one customer and contains one or more order items after order creation. Each order item refers to one product. Product references are retained for historical order records, so products used in orders cannot be deleted.

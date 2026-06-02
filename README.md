# vantiq-ecomerce

Backend BFF Spring Boot para Vantiq E-Commerce.

## Stack

- Java 17
- Spring Boot 3.5.7
- Gradle Wrapper 9.5.1
- PostgreSQL
- Flyway

## Comandos

```powershell
.\gradlew clean build
.\gradlew test
```

## Endpoints

```text
GET /api/health
GET /api/catalog/categories
GET /api/catalog/products
GET /api/catalog/products/{id}
GET /api/tenants/current
POST /api/auth/login
GET /api/auth/me
GET /api/admin/categories
POST /api/admin/categories
PUT /api/admin/categories/{id}
DELETE /api/admin/categories/{id}
GET /api/admin/products/{productId}/variants
POST /api/admin/products/{productId}/variants
PUT /api/admin/products/variants/{variantId}
DELETE /api/admin/products/variants/{variantId}
GET /api/admin/inventory/movements
POST /api/admin/inventory/adjustments
```

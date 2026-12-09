# Book Store E-Commerce API - Modular Task Specifications

This directory contains the split, self-contained OpenAPI 3.0 specification files for the Book Store E-Commerce application. Each file represents an independent domain service / task that can be passed directly as input context to AI agents, developer tasks, or microservices.

---

## 1. Task Breakdown & Files

| Task # | Domain / Module | Spec File | Key Endpoints | Dependencies |
| :--- | :--- | :--- | :--- | :--- |
| **Task 1** | **Authentication & User Management** | [`specs/01-auth-users.yaml`](specs/01-auth-users.yaml) | `/auth/register`, `/auth/login`, `/users/me`, `/users`, `/users/{id}` | None (Foundation) |
| **Task 2** | **Category & Book Catalog** | [`specs/02-catalog-books.yaml`](specs/02-catalog-books.yaml) | `/categories`, `/categories/{id}`, `/categories/{id}/books`, `/books`, `/books/{id}` | None (Foundation) |
| **Task 3** | **Shopping Cart & Items** | [`specs/03-cart.yaml`](specs/03-cart.yaml) | `/cart`, `/cart/items`, `/cart/items/{itemId}` | User ID (Task 1), Book ID (Task 2) |
| **Task 4** | **Orders & Checkout** | [`specs/04-orders.yaml`](specs/04-orders.yaml) | `/orders/checkout`, `/orders`, `/orders/{id}`, `/orders/{id}/cancel` | User ID (Task 1), Cart (Task 3), Book ID (Task 2) |
| **Task 5** | **Payment Processing** | [`specs/05-payments.yaml`](specs/05-payments.yaml) | `/payments`, `/payments/{id}`, `/orders/{orderId}/payments` | Order ID (Task 4) |

---

## 2. Independent Task Details

### Task 1: Authentication & User Management (`01-auth-users.yaml`)
- **Scope**: User registration, credential authentication (JWT issuance), profile retrieval/update for self, and admin user CRUD & pagination.
- **Entities**: `User`, `UserRegistrationRequest`, `UserLoginRequest`, `UserUpdateRequest`, `AuthResponse`.

### Task 2: Category & Book Catalog (`02-catalog-books.yaml`)
- **Scope**: Book category taxonomy management, full-text / multi-attribute book search (title, author, publisher, category, price range, in-stock, sorting), and catalog CRUD.
- **Entities**: `Category`, `CategoryCreateRequest`, `Book`, `BookCreateRequest`, `BookListResponse`.

### Task 3: Shopping Cart Operations (`03-cart.yaml`)
- **Scope**: Managing active user cart, adding books to cart with stock validation, updating quantities, removing items, calculating totals, and clearing cart.
- **Entities**: `Cart`, `CartItem`, `CartResponse`, `AddToCartRequest`, `UpdateCartItemRequest`.

### Task 4: Checkout & Order Management (`04-orders.yaml`)
- **Scope**: Transforming cart into confirmed orders, direct order creation, order tracking, paginated order history by status, order status updates, and order cancellation.
- **Entities**: `Order`, `OrderItem`, `Address`, `CheckoutRequest`, `DirectOrderCreateRequest`, `OrderStatusUpdateRequest`, `OrderListResponse`.

### Task 5: Payments & Transaction Verification (`05-payments.yaml`)
- **Scope**: Processing payments across methods (UPI, Card, NetBanking, COD), querying payment receipt by transaction ID, and order payment history.
- **Entities**: `Payment`, `PaymentRequest`.

---

## 3. How to Use as Input Context
- **Self-contained**: Each YAML file contains its own `openapi: 3.0.3` header, tags, paths, parameters, responses, and schema components without external file references.
- **AI Prompting**: Pass the individual YAML file into your prompt or agent context for focused implementation, testing, mocking, or code generation without exceeding token limits or leaking unrelated domain logic.

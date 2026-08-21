<<<<<<< HEAD
# Online Book Store - Spring Boot Company Test Assignment

A simple, clean implementation of the supplied Online Book Store assignment UI using Spring Boot, Spring Data JPA, Hibernate, MySQL, Thymeleaf, HTML and CSS.

## Main screens
1. Home Page
2. Book Details
3. Shopping Cart
4. Place Order / Payment Method
5. My Orders / Order Details

## Stack
- Java 17
- Spring Boot 3.3.5
- Spring MVC
- Spring Data JPA / Hibernate
- MySQL
- Thymeleaf
- Bean Validation
- Spring Security PasswordEncoder + simple JWT login API
- Maven

## Run
1. Create/start MySQL.
2. Check `src/main/resources/application.properties` and change the MySQL username/password if needed.
3. From the project root:

```bash
mvn clean spring-boot:run
```

4. Open `http://localhost:8080/login`.

The application creates the `bookstore` database automatically when the MySQL user has permission to create databases.

## Demo user
- Email: `john@example.com`
- Password: `john123`

## Payment
The assignment has a simple payment section. This implementation supports:
- Cash on Delivery
- UPI (simulated)
- Credit / Debit Card (simulated)

No real card number, CVV, or payment gateway is used. The selected payment method is saved with the order.

## REST endpoints
### Auth
- POST `/api/auth/register`
- POST `/api/auth/login`

### Books
- GET `/api/books`
- GET `/api/books/{id}`
- GET `/api/categories`

### Cart
- GET `/api/cart`
- POST `/api/cart/add?bookId=1&quantity=1`
- PUT `/api/cart/update/{id}?quantity=2`
- DELETE `/api/cart/remove/{id}`
- DELETE `/api/cart/clear`

### Orders
- POST `/api/orders?address=...&paymentMethod=UPI`
- GET `/api/orders`

### Admin
- POST `/api/admin/books`
- PUT `/api/admin/books/{id}`
- DELETE `/api/admin/books/{id}`
- POST `/api/admin/categories`
- PUT `/api/admin/categories/{id}`
- DELETE `/api/admin/categories/{id}`
- GET `/api/admin/orders`
- PUT `/api/admin/orders/{id}/status?status=Shipped`

## Important
This is intentionally a simple company-test assignment. Payment is simulated rather than connected to a real payment provider.
=======
# online-book-store-assignment
assignment
>>>>>>> 13cae82ecf2406b5fda72361afc2346946943619

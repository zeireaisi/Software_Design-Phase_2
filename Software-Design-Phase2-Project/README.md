# Online Shop Management System — Phase 2

Course project for Software Design Principles. The application is a Java 17 command-line shop with in-memory data storage.

## Main features
- Customer and administrator registration and login
- Product listing and stock management
- Shopping cart operations
- Checkout, order listing, payment-status update, and cancellation

## Phase 2 design changes
- Extracted cart responsibilities into `CartService`.
- Added `UserRepository`, `ProductRepository`, and `OrderRepository` contracts.
- Added map-based implementations under `repository/memory`.
- Added focused service contracts: `UserAccess`, `ProductCatalog`, and `PaymentProcessor`.
- Added `StatusOnlyPaymentProcessor` as the current demonstration payment implementation. It does not connect to a bank or payment gateway.
- Added JUnit tests for checkout, empty-cart validation, cancellation, and payment status.

## Requirements
- Java 17 or later
- Maven 3.8 or later

## Build and test
```bash
mvn clean test
mvn package
```

## Run
```bash
java -jar target/shop-1.0-SNAPSHOT.jar
```

## Repository
Add the group's GitHub repository URL here before submission.

## Scope and limitations
The current version stores data in memory. Data is lost when the application stops. It does not include a database, a real payment gateway, or production-grade password hashing. These are outside the current course prototype.

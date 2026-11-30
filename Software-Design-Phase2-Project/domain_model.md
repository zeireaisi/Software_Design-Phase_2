# Domain Model

Lightweight in-memory shop. Packages under `org.example`. The **model** layer has no dependencies on **service** or **cli**.

```
org.example
 ├── Main
 ├── model     entities, value objects, enums
 ├── service   in-memory UserService, ProductService, OrderService
 └── cli       Scanner console menu
```

## Layering

```mermaid
flowchart LR
    Main --> CLI[cli.ConsoleApp]
    Main --> US[service.UserService]
    Main --> PS[service.ProductService]
    Main --> OS[service.OrderService]
    CLI --> US
    CLI --> PS
    CLI --> OS
    OS --> US
    OS --> PS
    US --> Model[model]
    PS --> Model
    OS --> Model
```

## Enums and value objects

```mermaid
classDiagram
    class UserRole {
        <<enumeration>>
        CUSTOMER
        ADMIN
    }

    class OrderStatus {
        <<enumeration>>
        PENDING
        PAID
        CANCELLED
    }

    class Address {
        -String street
        -String city
        -String zipCode
        -String country
        +Address(String street, String city, String zipCode, String country)
        +String getStreet()
        +String getCity()
        +String getZipCode()
        +String getCountry()
        +String format()
        +boolean equals(Object o)
        +int hashCode()
        +String toString()
    }

    class OrderItem {
        -String productId
        -String productName
        -double unitPrice
        -int quantity
        +OrderItem(String productId, String productName, double unitPrice, int quantity)
        +String getProductId()
        +String getProductName()
        +double getUnitPrice()
        +int getQuantity()
        +double getSubtotal()
        +OrderItem withQuantity(int newQuantity)
        +boolean equals(Object o)
        +int hashCode()
        +String toString()
    }
```

## Entities

```mermaid
classDiagram
    class User {
        -String id
        -String username
        -String password
        -String email
        -UserRole role
        -Address address
        +User(String id, String username, String password, String email, UserRole role, Address address)
        +String getId()
        +String getUsername()
        +String getEmail()
        +UserRole getRole()
        +Address getAddress()
        +boolean matchesPassword(String rawPassword)
        +boolean isAdmin()
        +boolean hasAddress()
        +void changeAddress(Address newAddress)
    }

    class Product {
        -String id
        -String name
        -String description
        -double price
        -int stock
        +Product(String id, String name, String description, double price, int stock)
        +String getId()
        +String getName()
        +String getDescription()
        +double getPrice()
        +int getStock()
        +boolean isAvailable()
        +boolean hasStock(int quantity)
        +void decreaseStock(int quantity)
        +void increaseStock(int quantity)
    }

    class Cart {
        -String id
        -String userId
        -List~OrderItem~ items
        +Cart(String id, String userId)
        +String getId()
        +String getUserId()
        +List~OrderItem~ getItems()
        +void addItem(Product product, int quantity)
        +void removeItem(String productId)
        +void updateQuantity(String productId, int quantity)
        +void clear()
        +double calculateTotal()
        +boolean isEmpty()
        +int itemCount()
    }

    class Order {
        -String id
        -String userId
        -List~OrderItem~ items
        -Address shippingAddress
        -double total
        -LocalDateTime createdAt
        -OrderStatus status
        +Order(String id, String userId, List~OrderItem~ items, Address shippingAddress)
        +String getId()
        +String getUserId()
        +List~OrderItem~ getItems()
        +Address getShippingAddress()
        +double getTotal()
        +LocalDateTime getCreatedAt()
        +OrderStatus getStatus()
        +boolean isPending()
        +boolean belongsTo(String otherUserId)
        +void markPaid()
        +void cancel()
    }

    User "1" --> "1" UserRole : role
    User "1" --> "0..1" Address : address
    Cart "1" --> "*" OrderItem : items
    Order "1" --> "1" OrderStatus : status
    Order "1" --> "1" Address : shippingAddress
    Order "1" --> "*" OrderItem : items
    Cart ..> Product : addItem
```

## Services (in-memory maps only)

```mermaid
classDiagram
    class UserService {
        -Map~String,User~ usersById
        -Map~String,User~ usersByUsername
        -int nextId
        +User register(String username, String password, String email, Address address)
        +User registerAdmin(String username, String password, String email, Address address)
        +User login(String username, String password)
        +User findById(String id)
        +User findByUsername(String username)
    }

    class ProductService {
        -Map~String,Product~ products
        -int nextId
        +Product addProduct(String name, String description, double price, int stock)
        +List~Product~ listProducts()
        +Product findById(String id)
    }

    class OrderService {
        -UserService userService
        -ProductService productService
        -Map~String,Cart~ cartsByUserId
        -Map~String,Order~ orders
        -int nextCartId
        -int nextOrderId
        +OrderService(UserService userService, ProductService productService)
        +Cart viewCart(String userId)
        +void addToCart(String userId, String productId, int quantity)
        +void removeFromCart(String userId, String productId)
        +void updateCartItem(String userId, String productId, int quantity)
        +void clearCart(String userId)
        +Order checkout(String userId)
        +void payOrder(String userId, String orderId)
        +void cancelOrder(String userId, String orderId)
        +List~Order~ listOrdersByUser(String userId)
        +List~Order~ listAllOrders()
        +Order findOrder(String orderId)
    }

    OrderService --> UserService
    OrderService --> ProductService
    UserService --> User
    ProductService --> Product
    OrderService --> Cart
    OrderService --> Order
```

## CLI and entry point

```mermaid
classDiagram
    class ConsoleApp {
        -Scanner scanner
        -UserService userService
        -ProductService productService
        -OrderService orderService
        -User currentUser
        +ConsoleApp(UserService userService, ProductService productService, OrderService orderService)
        +void start()
        -boolean showAuthMenu()
        -void showMainMenu()
        -void login()
        -void register()
        -void browseProducts()
        -void viewCart()
        -void addToCart()
        -void removeFromCart()
        -void checkout()
        -void myOrders()
        -void payOrder()
        -void cancelOrder()
        -void updateAddress()
        -void addProductAdmin()
        -void allOrdersAdmin()
        -Address readAddress()
        -void printCart(Cart cart)
        -void printOrders(List~Order~ orders)
        -void requireAdmin()
        -String readLine(String prompt)
        -int readInt(String prompt)
        -double readDouble(String prompt)
        -String money(double amount)
    }

    class Main {
        +void main(String[] args)$
        -void seed(UserService userService, ProductService productService)$
    }

    Main --> ConsoleApp
    Main --> UserService
    Main --> ProductService
    Main --> OrderService
    ConsoleApp --> UserService
    ConsoleApp --> ProductService
    ConsoleApp --> OrderService
```

## Seeded demo accounts

| Username | Password | Role     |
|----------|----------|----------|
| admin    | admin    | ADMIN    |
| alice    | alice    | CUSTOMER |

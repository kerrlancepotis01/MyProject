# ThisIslance! - Musical Instrument Parts Store

A JavaFX desktop e-commerce application for browsing and purchasing musical instrument parts. Built with Java 17, JavaFX 21, MySQL, and Maven.

## Major Features

- **User Authentication**: Login and registration system with role-based access (Admin/Customer)
- **Product Catalog**: Browse, search, and filter products with image previews and hover descriptions
- **Shopping Cart**: Add items, adjust quantities, and checkout with order confirmation
- **Order Management**: Place orders, view order history with status tracking (On The Way / Delivered / Cancelled)
- **Admin Dashboard**: Full product CRUD management with a sortable table view
- **User Profile**: Edit account details and activate discount types (Student, Senior Citizen, PDW) for 10% off all orders
- **Session Persistence**: Serialized session file allows users to resume where they left off on app restart
- **Animated UI**: Smooth fade-in, slide-up, and scale-in transitions throughout the application

## Serialization Mechanism

Session management uses **Java Object Serialization** to persist the logged-in user's session across application restarts.

**How it works:**

1. **Session Creation (Login)**: Upon successful login, `Session.login(User)` serializes the entire `User` object to a binary file (`session.dat`) in the user's home directory using `ObjectOutputStream`.

2. **Session Validation (Startup)**: When the application launches, `LanceApplication.start()` calls `Session.restoreSession()`, which reads the serialized `User` object from `session.dat` using `ObjectInputStream` and restores it into memory. If the file is missing or corrupted, the user is redirected to the login screen.

3. **Session Destruction (Logout)**: When the user logs out, `Session.logout()` clears the in-memory user and deletes the `session.dat` file, ending the session.

**Key classes:**
- `Session.java` - Singleton session manager handling serialization/deserialization of the `User` object
- `User.java` - Implements `Serializable` with `serialVersionUID` for safe serialization; password field is marked `transient` to avoid persisting credentials

## SOLID Design Principles

### 1. Dependency Inversion Principle (DIP)

**Where**: `IUserDAO`, `IProductDAO`, and `IOrderDAO` interfaces define data access contracts. The concrete implementations (`UserDAO`, `ProductDAO`, `OrderDAO`) implement these interfaces.

**Classes involved:**
- Interfaces: `IUserDAO.java`, `IProductDAO.java`, `IOrderDAO.java`
- Implementations: `UserDAO.java`, `ProductDAO.java`, `OrderDAO.java`
- Consumers: All controllers (`LoginController`, `AdminDashboardController`, `CustomerDashboardController`, `CartController`, `OrdersController`, `AccountController`)

**How controllers use it:**
```java
// Before (concrete dependency):
private final ProductDAO productDAO = new ProductDAO();

// After (depends on abstraction):
private final IProductDAO productDAO = new ProductDAO();
```

**Benefit**: Controllers depend on abstractions (interfaces) rather than concrete implementations. If the database layer needs to change (e.g., switching from MySQL to PostgreSQL, or using an in-memory implementation for testing), only the instantiation line needs to change -- no controller logic is affected. This reduces coupling and makes the system easier to test and maintain.

### 2. Single Responsibility Principle (SRP)

**Where**: Authentication business logic was extracted from UI controllers into a dedicated `AuthService` class. Each class now has one clear responsibility.

**Classes involved:**
- `AuthService.java` - Handles all authentication business logic: credential validation, user registration validation, session creation/cleanup
- `LoginController.java` - Only handles UI events and navigation (delegates auth to `AuthService`)
- `RegisterController.java` - Only handles UI events and navigation (delegates auth to `AuthService`)

**How it works:**
```java
// LoginController now delegates to AuthService:
String error = authService.login(username, password);
if (error != null) {
    showError(error);
} else {
    navigateToDashboard();
}
```

**Benefit**: Previously, `LoginController` was responsible for UI handling, input validation, authentication, session management, and navigation. Now it only manages UI and navigation, while `AuthService` owns all business logic. This separation makes `AuthService` independently testable, reusable across different UI contexts (e.g., a CLI interface), and easier to modify without touching UI code. Similarly, `RegisterController` no longer contains validation rules -- those live in `AuthService` where they can be consistently enforced.

## Project Structure

```
src/main/java/com/example/lance/
├── LanceApplication.java          # Entry point, session restore on startup
├── Session.java                   # Singleton, Java Serialization session management
├── User.java                      # User model (Serializable)
├── Product.java                   # Product model
├── Order.java                     # Order model
├── CartItem.java                  # Cart item model
├── AuthService.java               # Authentication business logic (SRP)
├── IUserDAO.java                  # User data access interface (DIP)
├── IProductDAO.java               # Product data access interface (DIP)
├── IOrderDAO.java                 # Order data access interface (DIP)
├── UserDAO.java                   # MySQL user operations
├── ProductDAO.java                # MySQL product operations
├── OrderDAO.java                  # MySQL order operations
├── DatabaseConnector.java         # JDBC connection and DB initialization
├── LoginController.java           # Login view
├── RegisterController.java        # Registration view
├── AdminDashboardController.java  # Admin product management
├── CustomerDashboardController.java # Customer product browsing
├── CartController.java            # Shopping cart and checkout
├── OrdersController.java          # Order history display
├── AccountController.java         # User profile management
├── NavigationHelper.java          # Screen navigation utility
├── Animations.java                # Reusable JavaFX animations
└── ProductDetailPopup.java        # Product detail modal
```

## Setup

1. Ensure MySQL is running on `localhost:3306`
2. Run `mvnw compile javafx:run` from the project root
3. The application auto-creates the database, tables, and sample data on first launch
4. Default admin credentials: **admin** / **admin123**

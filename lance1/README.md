ThisIsLance! - Musical Instrument Parts Store

ThisIsLance! is a JavaFX desktop e-commerce application where users can browse and buy musical instrument parts. It was developed using Java 17, JavaFX 21, MySQL, and Maven.

Features

• Login and registration for Admin and Customer accounts.
• Browse, search, and view products
• Shopping cart with checkout
•Order history with order status
• Admin product management (Add, Edit, Delete)
•User profile with discount options (Student, • Senior Citizen, PWD – 10% off) note, this discount is valid for Students, Senior and PWD that has ID number
• Session saving using Java Serialization
• Simple animations for a better user interface


Serialization

• The project uses Java Object Serialization to keep the user logged in even after closing the application.

• When a user logs in, the user information is saved to a file called session.dat.

• When the application starts, it checks if session.dat exists. If it does, the user is logged in automatically.

• When the user logs out, the session file is deleted.


Files used:

Session.java – Saves, loads, and deletes the session.

User.java – Implements Serializable so the user object can be saved. The password is marked as transient so it is not stored.


SOLID Principles

1. Dependency Inversion Principle (DIP)

The project uses interfaces such as:
• IUserDAO
• IProductDAO
• IOrderDAO

The controllers use these interfaces instead of directly depending on the actual DAO classes. This makes the project easier to maintain and update if the database implementation changes.

2. Single Responsibility Principle (SRP)
•Authentication is handled by AuthService.java.
• LoginController only handles the login screen.
• RegisterController only handles the registration screen.
•AuthService performs login, registration, validation, and session management.


This keeps each class focused on one responsibility and makes the code easier to understand.

Project Structure

LanceApplication.java
Session.java
User.java
Product.java
Order.java
CartItem.java
AuthService.java
IUserDAO.java
IProductDAO.java
IOrderDAO.java
UserDAO.java
ProductDAO.java
OrderDAO.java
DatabaseConnector.java
LoginController.java
RegisterController.java
AdminDashboardController.java
CustomerDashboardController.java
CartController.java
OrdersController.java
AccountController.java
NavigationHelper.java
Animations.java
ProductDetailPopup.java

How to Run

1. Make sure MySQL is running on localhost:3306
2. Open the project and run:
mvnw compile javafx:run
4. The database and sample data will be created automatically on the first run.


ACCOUNTS INSIDE MY DATABASE

For admin acc
Username: admin
Password: admin123

for test acc
Username: test1
Password: twst1

Username: test2
Password: test2

Username: kerr
Password: kerr

Username: mary
Password: mary



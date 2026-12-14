# 🍔 Smart Food Delivery Management System

<p align="center">

**A Smart, Layered & Strategy-Based Food Delivery Platform**

*Making food ordering, delivery, and management smarter!*

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-007396?style=for-the-badge&logo=java&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit5-25A162?style=for-the-badge&logo=junit5&logoColor=white)

</p>

---

## 🌟 01. About The Project

**Smart Food Delivery Management System** is a Java-based application designed to simplify and automate the food ordering and delivery process.

Built with **Java, JavaFX, and Object-Oriented Programming**, the system provides an integrated platform connecting customers, restaurant managers, and delivery drivers.

The project follows a layered architecture and applies important software design patterns to ensure flexibility, maintainability, and scalability.

### 🎯 Our Mission

To provide a smart and reliable food delivery experience through efficient order management, intelligent driver assignment, dynamic pricing, and automated notifications.

---

## 👥 02. User Roles

The system supports three main types of users:

| User Role | Main Responsibilities |
|---|---|
| 🛒 Customer | Browse restaurants, explore menus, place orders, and track deliveries. |
| 👨‍💼 Manager | Manage restaurant operations and oversee orders. |
| 🛵 Delivery Driver | Receive assigned orders and manage delivery operations. |

---

## 🚀 03. Key Features

### 🍽️ Restaurant & Menu Management
- Browse available restaurants.
- View restaurant opening and closing status.
- Explore food categories and menu items.
- Check item availability and prices.
- Prevent mixing items from different restaurants in one order.

### 📦 Smart Order Management
- Create three different order types:
    - Standard Order
    - Express Order
    - Scheduled Order
- Validate order information and item availability.
- Enforce a minimum order value of **$20.00**.
- Validate delivery distance and scheduled order times.
- Cancel pending orders only.

### 💰 Dynamic Pricing System

The system supports four pricing strategies:

| Strategy | Description |
|---|---|
| Normal | Standard delivery pricing. |
| Peak Hour | Applies a 1.3 multiplier to delivery cost. |
| Express | Applies a 1.20 multiplier to the final price. |
| Promotional | Supports promotional discounts. |

Additional pricing rules:
- Normal delivery starts at $2.50 + $1.50 per kilometer.
- Free delivery for orders of $30.00 or more under the normal strategy.
- Promotional discounts through a discount strategy.

### 🛵 Intelligent Driver Assignment
- Assign eligible drivers to orders.
- Support different vehicle types.
- Select drivers based on distance or estimated arrival time (ETA).
- Check driver availability, delivery distance, order capacity, and electric vehicle battery level.
- Update driver status during delivery operations.

### 🔔 Notifications & Order Tracking
- Automatic customer notifications.
- Track order status changes.
- Maintain an order event log.
- Use an Observer-based notification mechanism.

### 💳 Payment Management
- Support cash payments.
- Process payment through the Payment Service.
- Update payment status and confirm transactions.

---

## 🏗️ 04. System Architecture

The project follows a **Layered Architecture** consisting of four main layers under the `pk1` package.

```text
                 SMART FOOD DELIVERY SYSTEM
                            |
          +-----------------+-----------------+
          |                 |                 |
   Presentation       Application         Domain
      Layer            / Service           Layer
          |               Layer               |
          |                 |                 |
          +-----------------+-----------------+
                            |
                     Persistence Layer
```

### 📂 Project Structure

| Layer | Package | Responsibility |
|---|---|---|
| 🖥️ Presentation | `pk1.PresentationLayer` | JavaFX user interfaces. |
| ⚙️ Service | `pk1.ServiceLayer` | Business logic and application services. |
| 🧩 Domain | `pk1.DomainLayer` | Business entities, rules, and models. |
| 💾 Persistence | `pk1.PersistenceLayer` | Order storage and repository operations. |

### Main Components

**Presentation Layer**
- LoginFrame
- DashBoard
- OrdersPage
- ProfilePage
- ManagerDashboard
- DeliveryDriverDashboard
- StyledAlert

**Service Layer**
- OrderService
- DeliveryService
- PaymentService
- AuthService
- NotificationService
- OrderEventLog

**Domain Layer**
- Customer
- Manager
- Restaurant
- Order
- StandardOrder
- ExpressOrder
- ScheduledOrder
- MenuItem
- OrderItem
- Driver

**Persistence Layer**
- OrderRepository

---

## 🧠 05. Design Patterns

The project uses software design patterns to improve code organization and flexibility.

### 🔄 Strategy Pattern

Allows the system to switch between different algorithms without changing the main business logic.

**Pricing Strategies**
- PricingStrategy
- NormalPricingStrategy
- PeakHourPricingStrategy
- ExpressPricingStrategy
- PromotionalPricingStrategy

**Driver Selection Strategies**
- DriverSelectionStrategy
- NearestDriverStrategy
- FastestDriverStrategy

**Discount Strategies**
- DiscountStrategy
- PercentageDiscountStrategy

### 👀 Observer Pattern

Allows multiple observers to receive automatic notifications when an order changes its state.

Main components:
- OrderSubject
- OrderObserver
- CustomerNotificationObserver
- OrderEventLog

---

## 🛠️ 06. Technologies & Tools

| Technology | Purpose |
|---|---|
| Java | Main programming language |
| JavaFX | Graphical User Interface |
| Apache Maven | Project build and dependency management |
| JUnit 5 | Unit testing |
| Mockito | Mocking and testing dependencies |
| JaCoCo | Code coverage analysis |
| Git & GitHub | Version control and collaboration |
| GitHub Actions | Continuous Integration |
| SonarCloud | Code quality and static analysis |
| IntelliJ IDEA | Development environment |

---

## ▶️ 07. Installation & Running

### Prerequisites

Make sure you have installed:

- Java JDK (compatible JDK 8+ / JDK 17 configuration).
- IntelliJ IDEA.
- Apache Maven.
- JavaFX dependencies configured in `pom.xml`.

### Getting Started

**1. Clone the project**

```bash
git clone <YOUR_REPOSITORY_URL>
```

**2. Open the project**

Open the project folder in IntelliJ IDEA.

**3. Configure the JDK**

Make sure the correct JDK is selected in Project Structure.

**4. Load Maven Dependencies**

Open the Maven panel and click Reload All Maven Projects.

**5. Run the Application**

Run the main application class configured for JavaFX.

---

## 🧪 08. Testing & Code Coverage

The project uses JUnit 5 and Mockito to test application functionality and business logic.

### Run Tests

```bash
mvn clean test
```

### Generate JaCoCo Coverage Report

```bash
mvn clean jacoco:prepare-agent install jacoco:report
```

The project targets more than **80% code coverage**, including instruction, line, branch, and method coverage.

### Continuous Integration

GitHub Actions is configured through:

```text
.github/workflows/build.yml
```

SonarCloud is used to analyze code quality and identify:
- Bugs
- Code Smells
- Security Vulnerabilities

---

## 📚 09. Documentation

Project documentation includes:

| Documentation | Description |
|---|---|
| 📖 Javadoc | Documentation of classe(OrderService), attributes, constructors, and methods. |
| 🧩 UML Class Diagram | Visual representation of classes, relationships, and architecture. |
| 📄 README | Project overview, features, technologies, and setup instructions. |

---

## 👨‍💻 10. Team Members

| # | Team Member | Student ID |
|---|---|---|
| 1 | Noor Shakhsher | 12325283 |
| 2 | Lamees Obaid | 12324673 |


---

<p align="center">

**❤️ Smart Food Delivery Management System**

*Designed with Java. Powered by Smart Ideas.*

**Thank you for exploring our project! 🚀**

</p>
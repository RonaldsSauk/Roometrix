# Roometrix - Smart Room Monitoring System

<p align="center">
  <img src="src/main/resources/static/img/roometrix.png" alt="Roometrix Logo" width="200"/>
</p>

## 📋 Overview

**Roometrix** is a comprehensive IoT-based smart room monitoring platform built with Spring Boot. It provides real-time environmental monitoring, analytics, and alerting for indoor spaces, making it ideal for offices, schools, hospitals, and smart buildings.

### Key Features

- 🌡️ **Real-time Sensor Monitoring** - Temperature, humidity, CO₂, noise, TVOC, and occupancy
- 📊 **Advanced Analytics** - Time-series trends, distribution analysis, correlation matrices
- 🚨 **Smart Alerting** - Threshold-based alerts with severity levels
- 🏢 **Multi-room Support** - Monitor multiple rooms and locations
- 👥 **User Management** - Role-based access (Admin/User)
- 🛒 **E-commerce Integration** - Device store and subscription plans
- 🌍 **Multi-language Support** - English, Dutch, French, German

---

## 🛠️ Technology Stack

| Layer | Technology |
|-------|------------|
| **Backend** | Java 21, Spring Boot 3.x |
| **Database** | PostgreSQL with JPA/Hibernate |
| **Frontend** | Thymeleaf, Bootstrap 5, Chart.js |
| **Security** | Spring Security, BCrypt |
| **Build** | Gradle 8.x |
| **Other** | Lombok, OpenPDF |

---

## 📁 Project Structure

```
springboot/
├── src/main/java/be/kdg/programming3/int3t15/
│   ├── configuration/     # Spring configuration classes
│   ├── domain/           # JPA entities
│   ├── dto/              # Data transfer objects
│   ├── exception/        # Custom exceptions
│   ├── presentation/     # Controllers (MVC & REST)
│   │   ├── admin/        # Admin controllers
│   │   ├── sensor/       # Sensor data API controllers
│   │   └── store/        # E-commerce controllers
│   ├── repository/       # JPA repositories
│   └── service/          # Business logic services
├── src/main/resources/
│   ├── templates/        # Thymeleaf templates
│   │   ├── admin/        # Admin pages
│   │   ├── dashboard/    # Monitoring dashboards
│   │   ├── public/       # Public pages
│   │   ├── shop/         # Store pages
│   │   └── user/         # User pages
│   ├── static/           # Static assets (CSS, JS, images)
│   └── i18n/             # Internationalization files
└── docs/                 # Documentation
    ├── pages/            # Page documentation
    ├── api/              # API documentation
    └── diagrams/         # Sequence diagrams
```

---

## 🚀 Getting Started

### Prerequisites

- Java 21 or higher
- PostgreSQL 14+
- Gradle 8.x

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/your-org/roometrix.git
   cd roometrix/springboot
   ```

2. **Configure database**
   
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/roometrix
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

3. **Build the project**
   ```bash
   ./gradlew build
   ```

4. **Run the application**
   ```bash
   ./gradlew bootRun
   ```

5. **Access the application**
   - Web UI: http://localhost:8081
   - Login: Use registered credentials or create an account

---

## 📖 Documentation

| Document | Description |
|----------|-------------|
| [Page Documentation](docs/pages/PAGES.md) | All webpage descriptions |
| [API Reference](docs/api/API_REFERENCE.md) | REST API endpoints |
| [Sequence Diagrams](docs/diagrams/SEQUENCE_DIAGRAMS.md) | System flow diagrams |

---

## 🏗️ Architecture

### Application Layers

```
┌─────────────────────────────────────────────────────────┐
│                    Presentation Layer                    │
│  (Controllers, Thymeleaf Templates, REST APIs)          │
├─────────────────────────────────────────────────────────┤
│                     Service Layer                        │
│  (Business Logic, Validation, Transactions)             │
├─────────────────────────────────────────────────────────┤
│                    Repository Layer                      │
│  (JPA Repositories, Database Access)                    │
├─────────────────────────────────────────────────────────┤
│                     Domain Layer                         │
│  (Entities, Value Objects, Enums)                       │
└─────────────────────────────────────────────────────────┘
```

### Key Domain Entities

- **User** - System users with roles
- **Device** - IoT sensor devices
- **Room** - Monitored rooms/spaces
- **SensorData** - Sensor readings
- **Alert** - Threshold violation alerts
- **Subscription** - User subscription plans

---

## 🔐 Security

- Password hashing with BCrypt
- Session-based authentication
- Role-based authorization (ADMIN, USER)
- CSRF protection enabled
- Input validation and sanitization

---

## 🌐 Internationalization

Supported languages:
- 🇬🇧 English (en)
- 🇳🇱 Dutch (nl)
- 🇫🇷 French (fr)
- 🇩🇪 German (de)

Language files are organized in `src/main/resources/i18n/{lang}/` folders.

---

## 📊 Monitoring Features

| Feature | Description |
|---------|-------------|
| Real-time Panel | Live sensor readings with auto-refresh |
| Time Trends | Historical data visualization |
| Combined Metrics | Multi-metric overlay charts |
| Distribution | Statistical histograms |
| Correlation | Metric relationship analysis |
| Occupancy Heatmap | Room usage patterns |
| Alerts Dashboard | Active and historical alerts |
| Predictive Analytics | Comfort and safety forecasting |

---

## 🛒 E-commerce Features

- Product catalog with filtering
- Shopping cart functionality
- Subscription plan management
- Checkout with order processing
- Invoice generation (PDF)

---

## 👥 Team

**Team T15** - Karel de Grote Hogeschool



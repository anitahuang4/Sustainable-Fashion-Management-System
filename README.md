# Sustainable Fashion Management System

A JavaFX desktop application for managing sustainable clothing resale and rental transactions. The system allows users to browse listings, create orders, manage rentals, process returns, submit reviews, and record payments.

## Technologies

- Java 21
- JavaFX 21.0.9
- MySQL
- JDBC
- Maven
- JUnit 5
- VS Code

## Project Structure

```text
Sustainable-Fashion-Management-System/
├── database/
│   ├── create_schema.sql
│   └── initialize_data.sql
├── src/
│   ├── main/
│   │   ├── java/com/sustainablefashion/
│   │   │   ├── controller/
│   │   │   ├── dao/
│   │   │   ├── database/
│   │   │   ├── model/
│   │   │   ├── service/
│   │   │   ├── session/
│   │   │   └── App.java
│   │   └── resources/
│   │       ├── db.properties.example
│   │       └── styles.css
│   └── test/
│       └── java/com/sustainablefashion/
├── pom.xml
└── README.md
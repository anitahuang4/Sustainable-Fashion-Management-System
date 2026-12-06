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
```

## Project Overview

The Sustainable Fashion Management System supports the resale and short-term rental of clothing. Users can browse available listings, create orders, rent clothing, process returns, submit reviews, and manage payment records.

The application uses a three-tier architecture:

1. Presentation layer: JavaFX screens and controllers
2. Application layer: service classes and DAO classes
3. Data layer: MySQL relational database

## Database Schema

The MySQL database is named `sustainable_fashion`.

The database contains the following tables:

- `Users`
- `Categories`
- `ClothingItems`
- `Listings`
- `Orders`
- `Rentals`
- `Returns`
- `Reviews`
- `Payments`

The schema uses:

- Primary keys
- Foreign keys
- Unique constraints
- Check constraints
- One-to-many relationships
- One-to-zero-or-one relationships
- Non-null fields

## Setup Requirements

Install the following software before running the project:

- Java 21
- Maven
- MySQL
- VS Code

All commands should be run from the project root directory:

```text
Sustainable-Fashion-Management-System/
```

## Database Setup

Create the database and tables:

```bash
mysql -u root < database/create_schema.sql
```

If your MySQL account requires a password, use:

```bash
mysql -u root -p < database/create_schema.sql
```

Insert the sample data:

```bash
mysql -u root < database/initialize_data.sql
```

If your MySQL account requires a password, use:

```bash
mysql -u root -p < database/initialize_data.sql
```

The initialization script provides at least 15 records for every table.

## Database Configuration

Create the following local file:

```text
src/main/resources/db.properties
```

Use `db.properties.example` as a template:

```properties
db.url=jdbc:mysql://localhost:3306/sustainable_fashion
db.username=root
db.password=
```

If your MySQL account has a password, add it after `db.password=`.

The `db.properties` file is ignored by Git because it contains local database settings. Do not commit this file.

## Running the Application

Compile the project and run the tests:

```bash
mvn clean test
```

Start the JavaFX application:

```bash
mvn javafx:run
```

The application opens with an email-based login screen. After entering a valid user email, the application displays the following tabs:

- Listings
- Browse
- Orders
- Rentals
- Returns
- Reviews
- Payments

Users can log out and return to the login screen.

## Three-Tier Architecture

### Presentation Layer

The presentation layer is implemented using JavaFX. It includes:

- Login screen
- Listings screen
- Browse screen
- Orders screen
- Rentals screen
- Returns screen
- Reviews screen
- Payments screen

JavaFX controllers process user actions and display database information in forms and tables.

### Application Layer

The application layer contains:

- Service classes for validation and business rules
- DAO classes for database operations
- Session classes for tracking the current user

The application uses JDBC to connect directly to MySQL and execute SQL statements.

### Data Layer

The data layer is the MySQL database. It stores the tables, records, relationships, keys, and constraints defined in:

```text
database/create_schema.sql
```

## JDBC Implementation

The project uses JDBC through the MySQL Connector/J driver.

DAO classes use:

- `Connection`
- `PreparedStatement`
- `ResultSet`
- `SQLException`

Database resources are managed using try-with-resources. Prepared statements are used to execute SQL commands safely.

## CRUD Operations

The application and DAO layers support the following database operations:

- `INSERT`: create listings, orders, rentals, returns, reviews, and payments
- `SELECT`: retrieve and display database records
- `UPDATE`: update listing, order, rental, review, and payment information
- `DELETE`: remove eligible records

The SQL statements are contained in the DAO classes and database scripts.

## Testing

Run all JUnit tests with:

```bash
mvn clean test
```

The tests cover DAO and service-layer operations for:

- Listings
- Orders
- Rentals
- Reviews
- Payments

The tests verify database operations, input validation, relationships, and error conditions.

## Error Handling

The application includes error handling for database and user-input problems.

Examples include:

- `SQLException` handling
- JavaFX error alerts
- Validation of required fields
- Validation of dates and numeric values
- Validation of ratings and statuses
- Foreign-key constraints
- Duplicate-record prevention
- Try-with-resources for database connections and statements

## Login Information

The current version uses email-based user identification. Password authentication was not implemented.

Example login email:

```text
user1@example.com
```

## Sample Data

The database initialization script contains at least 15 records for each table:

- Users: 15 records
- Categories: 15 records
- ClothingItems: 15 or more records
- Listings: 15 or more records
- Orders: 15 records
- Rentals: 15 records
- Returns: 15 records
- Reviews: 15 records
- Payments: 15 records

## Git and Collaboration

To download the latest version of the project:

```bash
git pull origin main
```

To check the current project status:

```bash
git status
```

To commit and push changes:

```bash
git add -A
git commit -m "Describe your changes"
git push origin main
```

## Important Files

- `database/create_schema.sql`: creates the database tables and constraints
- `database/initialize_data.sql`: inserts the sample records
- `src/main/resources/db.properties.example`: database configuration template
- `src/main/java/com/sustainablefashion/database/DatabaseConnection.java`: manages JDBC connections
- `src/main/java/com/sustainablefashion/App.java`: starts the JavaFX application
- `pom.xml`: manages Java, JavaFX, JDBC, Maven, and JUnit dependencies

## Security and Local Configuration

The following files should remain local and should not be committed:

```text
src/main/resources/db.properties
target/
.vscode/
*.class
```

The project should be run using the relative paths documented in this README. No absolute file paths are required.
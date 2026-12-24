# Library Management System — Java

A console-based library management application that models real-world borrowing, returns, book reservations, and inventory management through object-oriented design and automated software testing.

**Java 25 · Maven · JUnit Jupiter 6**

## Project Overview

This project simulates the core operations of a library, supporting both borrowers and librarians. Its purpose is to turn library workflows and business rules into a structured, testable software system.

The Java implementation established the original domain model and business logic. A companion JavaScript implementation adapts that logic into an interactive web application.

## Related Repository

**[Library Management System — JavaScript (Web Application)](https://github.com/Samir0420/Library-Management-System-javascript)**

Visit the companion repository to explore the browser-based interface, Express REST API, and Cypress end-to-end tests.

| Implementation | Focus |
| --- | --- |
| Java (this repository) | Object-oriented domain model, business rules, console application, unit and acceptance testing |
| [JavaScript](https://github.com/Samir0420/Library-Management-System-javascript) | Web interface, JavaScript implementation of the business logic, REST API, browser-based acceptance testing |

Both implementations run independently. The web application does not require a running Java backend.

## Features

### Borrower
- Log in and log out with role-specific menu options.
- Browse the library catalog and check book availability.
- Borrow and return books, with a maximum of three active loans.
- Place holds on unavailable titles and receive notifications when held books become available.
- View currently borrowed books and transaction confirmations.

### Librarian
- Add new book titles or additional physical copies.
- View inventory and the status of individual copies.
- Remove eligible copies from the collection.
- Validate inventory changes against duplicate copy numbers, active holds, and checked-out books.

## Architecture

The application separates the core domain objects from the console interface.

| Class | Responsibility |
| --- | --- |
| `LibrarySystem` | Coordinates library operations and business rules. |
| `User`, `Borrower`, `Librarian` | Models user accounts, roles, and borrower behavior. |
| `BookTitle`, `BookCopy`, `BookStatus` | Represents titles, individual physical copies, and availability. |
| `BorrowTransaction` | Records borrowing transactions. |
| `Main` | Provides interactive console menus and handles user input. |

The code uses a standard Maven structure:

```text
src/
├── main/java/org/example/   # Domain classes and console entry point
└── test/java/org/example/   # JUnit unit and acceptance tests
pom.xml                      # Build and dependency configuration
```

## Getting Started

### Prerequisites

- JDK 25 (as configured in `pom.xml`)
- Apache Maven
- Git

### Run the application

Clone the repository and navigate into it:

```bash
git clone https://github.com/Samir0420/Library-Management-System-java.git
cd Library-Management-System-java
```

Compile and launch the console application:

```bash
mvn compile
java -cp target/classes org.example.Main
```

Alternatively, open the Maven project in IntelliJ IDEA, select JDK 25, and run the `Main` class.

The application starts with a predefined collection of books and demonstration user accounts. Refer to the initialization logic in `LibrarySystem.java` for the local demo login details. No external database is required.

## Automated Testing

The project uses JUnit Jupiter to validate individual responsibilities, business constraints, and complete user workflows.

Run the test suite:

```bash
mvn test
```

- `LibrarySystemTest.java` — tests for system behavior and individual business rules.
- `LibrarySystemAcceptanceTest.java` — tests that exercise multi-step library workflows.

## Skills & Practices Developed

- Object-oriented programming: encapsulation, inheritance, and responsibility-driven design.
- Domain modeling and implementation of business rules.
- Test-driven development (TDD) and acceptance testing with JUnit.
- Input validation, edge-case handling, and regression testing.
- Dependency management and repeatable builds using Maven.
- Incremental development, refactoring, and version control with Git.

## Scope

This is a local demonstration of library workflows using in-memory state, not a production library platform. The predefined credentials are for demonstration only.

**Developed by [Samir Patel](https://github.com/Samir0420).**

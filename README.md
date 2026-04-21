# Fabrick Technical Tasks

Technical assignment implementation built with **Java 17** and **Spring Boot WebFlux**.

## Overview

This repository contains my solution for the Fabrick technical task.

The project is implemented using a reactive stack with Spring Boot WebFlux and includes validation, caching support, and automated tests. A report file is also included in the repository to document the solution and design choices.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring WebFlux
- Spring Validation
- Caffeine Cache
- JUnit 5
- Mockito
- MockWebServer
- Maven Wrapper

## Project Structure

```text
.
├── src/
├── .mvn/
├── mvnw
├── mvnw.cmd
├── pom.xml
└── fabrick_report.pdf
```

## Features

- Reactive REST implementation using Spring WebFlux
- Input validation
- Caching with Caffeine
- Unit and integration-style testing support
- Maven-based build and execution

## Requirements

- Java 17
- Maven 3.9+ or the included Maven Wrapper

## How to Run

Using Maven Wrapper on Linux/macOS:

```bash
./mvnw spring-boot:run
```

Using Maven Wrapper on Windows:

```bash
mvnw.cmd spring-boot:run
```

## How to Test

Linux/macOS:

```bash
./mvnw test
```

Windows:

```bash
mvnw.cmd test
```

## Build

```bash
./mvnw clean package
```

## API Endpoints

The exact endpoints depend on the task requirements and the implemented controllers. Typical endpoints in this kind of solution may include operations such as:

- retrieving account balance
- listing transactions
- creating money transfers

You can document the concrete endpoints here in this format:

```text
GET    /api/...
POST   /api/...
PUT    /api/...
DELETE /api/...
```

Example layout:

```text
GET    /api/accounts/{accountId}/balance
GET    /api/accounts/{accountId}/transactions
POST   /api/accounts/{accountId}/payments
```

## Assumptions

The following assumptions were made while implementing the solution:

- external Fabrick services may return errors or partial data, so defensive validation and error handling are important
- the application should keep the implementation clean, readable, and easy to test
- caching is used only where it provides a practical benefit and does not compromise correctness
- input validation is required to avoid invalid requests reaching the service layer
- this repository is intended as a technical task submission, so clarity and maintainability are prioritized over unnecessary complexity

## Design Decisions

A few key design decisions guided the implementation:

- Spring WebFlux was used to provide a reactive and modern backend structure
- Caffeine was selected for lightweight in-memory caching
- validation was added to improve request safety and robustness
- automated testing was included to keep the code verifiable and easier to maintain
- the project was kept modular and concise to align with the scope of a technical assignment
- a separate PDF report was included to explain the solution and relevant engineering choices

## Report

The repository includes the following report:

- `fabrick_report.pdf`

## Notes

This repository was developed as a technical task submission.  
It is intended to demonstrate code structure, reactive service design, validation, testing approach, and general backend engineering practices.

## License

This project is licensed under the MIT License.

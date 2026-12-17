# Spring Boot Learning 🚀

A hands-on Java backend development project focused on learning and implementing **Spring Boot, REST APIs, database management, authentication, authorization, and software testing**.

The project is built incrementally, following a practical, real-world backend development approach.

## 👨‍💻 About Me

Hi, I'm **Yashpal Gevhare**, a Computer Science Engineering student passionate about Java Backend Development.

I'm currently strengthening my skills in Java, Spring Boot, REST API development, database design, security, and testing.

## 🛠️ Tech Stack

| Technology | Usage |
|---|---|
| Java 21 | Programming Language |
| Spring Boot | Backend Framework |
| Spring Data JPA | Database Operations |
| Hibernate | ORM |
| MySQL | Primary Database |
| H2 Database | Testing Database |
| Spring Security | Application Security |
| JWT | Token-Based Authentication |
| JUnit 5 | Testing |
| Mockito | Unit Testing and Mocking |
| MockMvc | MVC Testing |
| Swagger / OpenAPI | API Documentation |
| Postman | API Testing |
| Gradle | Build Automation |
| Git & GitHub | Version Control |

## 📚 Learning & Implementation Progress

### 1. Spring Boot Fundamentals
- Spring Boot Basics
- Inversion of Control (IoC)
- Dependency Injection
- Constructor Injection
- Layered Architecture
- REST API Development
- CRUD Operations

### 2. Database & Persistence
- Spring Data JPA
- Hibernate ORM
- Entity Mapping
- Entity Relationships
- Derived Query Methods
- JPQL and `@Query`
- Custom Database Queries
- Transactions
- Pagination and Sorting

### 3. REST API Development
- Request Mapping
- `@PathVariable` and `@RequestParam`
- DTO Pattern
- Request and Response DTOs
- Bean Validation
- Global Exception Handling
- Custom Exceptions
- Search, Filtering and Sorting

### 4. Spring Security & JWT
- Spring Security Fundamentals
- Authentication and Authorization
- SecurityFilterChain
- Roles and Authorities
- `hasRole()` and `hasAuthority()`
- Method-Level Security
- `@PreAuthorize`
- JWT Generation and Validation
- JWT Authentication Filter
- Bearer Token Authorization
- Custom Authentication Entry Point
- Custom Access Denied Handler

### 5. Testing
- JUnit 5
- Mockito
- Service Layer Unit Testing
- Repository Testing
- Spring MVC Testing with MockMvc
- Spring Boot Integration Testing
- H2 In-Memory Database for Tests

## 🏗️ Current Project: Student Management System

The application provides backend REST APIs for managing students and courses.

**Implemented capabilities:**
- Student and Course CRUD operations
- Entity relationships
- DTO-based API responses
- Input validation
- Global exception handling
- Custom JPQL queries
- Pagination, sorting and filtering
- Spring Security
- JWT Authentication and Authorization
- Role/Authority-based endpoint protection
- Swagger API documentation

## 🧪 Running the Project

**Prerequisites**
- Java 21
- MySQL
- Git

**Clone the repository**

```bash
git clone https://github.com/Yashpalgurjar/SpringBoot-Learning.git
```

```bash
cd SpringBoot-Learning
```

**Run the application**

Windows:

```powershell
.\gradlew.bat bootRun
```

**Run tests**

```powershell
.\gradlew.bat clean test
```

Configure your MySQL database credentials in the application's configuration before starting the application.

## 📁 Project Structure

```text
SpringBoot-Learning/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/demo/
│   │   │       ├── controller/
│   │   │       ├── service/
│   │   │       ├── repository/
│   │   │       ├── dto/
│   │   │       ├── exception/
│   │   │       └── config/
│   │   │
│   │   └── resources/
│   │
│   └── test/
│       ├── java/
│       └── resources/
│
├── gradle/
├── build.gradle
├── settings.gradle
└── README.md
```

*Note: Package names and folders may evolve as the project grows.*

## 🎯 Learning Goals

- Build production-oriented backend applications.
- Improve Java and Spring Boot expertise.
- Understand secure REST API architecture.
- Write maintainable and testable code.
- Learn industry-standard backend development practices.
- Prepare for Java Backend Developer internships.

## 📈 Continuous Learning

This repository is continuously updated as I learn new concepts, implement features, write tests, and improve the application.

**Learning by building. Improving with every commit.**

---

⭐ if you want work or invite me to do some project togethere please message me.

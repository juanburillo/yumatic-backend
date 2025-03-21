# Recipy Backend

---

## Introduction

Recipy Backend is the core of **Recipy**, a web application that leverages AI to generate custom recipes based on user
preferences and available ingredients.

Users can specify:
- The ingredients they have on hand
- The type of meal they want to prepare
- Their dietary preferences
- The desired calorie intake

Using the **OpenAI API**, Recipy creates personalized recipes tailored to user needs.

---

## Technologies

Recipy Backend is built using modern and efficient technologies to ensure scalability and performance:

### Backend Framework
- **Spring Boot 3**
    - Spring Data JPA (for database management)
    - Spring Web (for REST API development)
    - Spring Validation (for request validation)
    - Lombok (to reduce boilerplate code)
    - SpringDoc OpenAPI (for API documentation)

### Programming Language
- **Java 17** (latest LTS version for performance and maintainability)

### Database
- **MySQL** (relational database for storing useful information)

### AI Integration
- **OpenAI API** (for generating AI-powered recipes based on user input)

---

## API Documentation

The API is documented using **SpringDoc OpenAPI**. Once the backend is running, you can access the API documentation at:
```
http://localhost:8080/swagger-ui/index.html
```

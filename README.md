# Tier List Maker – Backend

A Java-based backend service for a Tier List Maker web application.  
The backend provides REST APIs for user authentication, tier list templates, items, and image uploads.

The project is built using **Spring Boot**, **Spring Security**, **JPA**, and **MySQL**, and is containerized with **Docker**.  
Multi-service deployment (frontend, database, reverse proxy) is set up with **Docker Compose** in a separate deployment repository.


---

## Author

**Nathanon C.**  
Computer Science Student

This project demonstrates backend web development, REST API design, database integration, and containerization using modern Java and Spring Boot.

---

## Features

* User registration and authentication
* CRUD operations for tier list templates and items
* Image upload and file storage support
* RESTful API design
* Layered architecture (Controller → Service → Repository)
* Persistent MySQL database
* Dockerized backend service for consistent deployment

---

## Tech Stack

**Backend**

* Java 21
* Spring Boot
* Spring Data JPA
* Hibernate
* Maven

**Database**

* MySQL 8

**DevOps / Tooling**

* Docker
* Docker Compose (deployment repository)

---

## Project Structure
```
├── Dockerfile
├── pom.xml
├── src
│   └─ main
│      ├────── java
│      │       └── com/taro5453
│      │           ├── controller
│      │           ├── entity
│      │           ├── repository
│      │           ├── security
│      │           ├── service
│      │           └── TierMakerApplication.java
│      └────── resources
│              └── application.properties
└── target
    └── tier-list-maker-backend.jar
```

## Getting Started

### Prerequisites

* Java 21
* Maven
* MySQL 8

---


Create a MySQL database:

```sql
CREATE DATABASE tierlist_maker;
```
From the project root directory:

```bash
mvn clean package
mvn spring-boot:run
```
The backend will be available at http://localhost:8080

## API Overview

Example endpoints exposed by the backend:

* GET /api/health – Health check
* POST /api/users/register – User registration
* POST /api/users/login – User authentication
* POST /api/templates – Create a new template
* GET /api/templates/all – Get all templates (filtered)
* GET /api/templates/my - Get my templates
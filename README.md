# 🌿 JungleInEnglish

## Overview

**JungleInEnglish** is a scalable educational platform designed to help users improve their English through interactive learning, communication, collaboration, and community-driven features.

The project follows a **microservices architecture** built with **Spring Boot** and **Spring Cloud**, while the frontend is developed using **Angular**.

This project was developed at **Esprit School of Engineering (Tunisia)** during the **2025–2026 academic year**.

---

# Architecture

The backend is composed of independent microservices communicating through REST APIs.

## Core Infrastructure

* Config Server
* Eureka Discovery Service
* API Gateway
* Keycloak (Authentication & Authorization)

## Business Microservices

### User & Security

* Auth Service
* User Service

### Learning

* Course Service
* Quiz Service
* Feedback Service

### Communication

* Forum Service
* Chat Service
* Event Service

### Management

* Planning Service
* Group Service
* To-Do Service

### Platform

* Complaint Service
* Recruitment Service

### Marketplace

* English Book Store Service

---

# Project Structure

```text
JungleInEnglish/
│
├── backend/
│   ├── config-server
│   ├── discovery-service
│   ├── api-gateway
│   ├── auth-service
│   ├── user-service
│   ├── course-service
│   ├── quiz-service
│   ├── feedback-service
│   ├── forum-service
│   ├── chat-service
│   ├── planning-service
│   ├── group-service
│   ├── todo-service
│   ├── complaint-service
│   ├── recruitment-service
│   └── store-service
│
├── frontend/
│
└── README.md
```

---

# Technologies

## Backend

* Java
* Spring Boot
* Spring Cloud
* Spring Security
* REST APIs
* MySQL
* Eureka Server
* Spring Cloud Gateway
* Config Server
* Keycloak

## Frontend

* Angular 18
* TypeScript
* SCSS
* Tailwind CSS
* RxJS
* Keycloak JS
* Chart.js
* ApexCharts
* STOMP + SockJS
* ZXing QR Scanner
* Progressive Web App (PWA)

## DevOps

* Docker
* Git
* GitHub
* sonarqube
* grafana

---

# Prerequisites

Before running the project, install:

* Java 17+
* Maven
* Node.js 18+ (Node 20 LTS recommended)
* npm
* MySQL
* Docker (optional)
* Keycloak

---

# Running the Backend

Start the services in the following order:

1. Config Server
2. Eureka Discovery Service
3. Required Microservices
4. API Gateway

Example:

```bash
cd config-server
mvn spring-boot:run

cd discovery-service
mvn spring-boot:run

cd user-service
mvn spring-boot:run

cd api-gateway
mvn spring-boot:run
```

---

# Running the Frontend

Install dependencies:

```bash
npm install
```

Start the Angular application:

```bash
npm start
```

or

```bash
ng serve
```

The application will be available at:

```
http://localhost:4200
```

---

# Default Local Configuration

| Service     | URL                   |
| ----------- | --------------------- |
| Frontend    | http://localhost:4200 |
| API Gateway | http://localhost:8222 |
| Keycloak    | http://localhost:8085 |

Keycloak configuration:

* Realm: `jungleinenglish-realm`
* Client ID: `jungleinenglish-frontend`

---

# Available Frontend Commands

```bash
# Install dependencies
npm install

# Start development server
npm start

# Angular development server
ng serve

# Production build
npm run build

# Watch mode
npm run watch

# Unit tests
npm run test
```

---

# Features

* User Authentication (Keycloak)
* English Courses
* Quizzes
* Feedback System
* Discussion Forum
* Real-Time Chat
* Event Management
* Planning System
* Groups
* To-Do Management
* Complaint Management
* Recruitment Module
* English Book Store
* Dashboard & Analytics

---

# Troubleshooting

### API or CORS Errors

Ensure the API Gateway and required backend services are running on **http://localhost:8222**.

### Authentication Issues

Verify that Keycloak is running on **http://localhost:8085** and that the configured realm and client exist.

### Frontend Cannot Connect

Check the values in:

```text
src/environments/environment.ts
```

Ensure `apiBaseUrl` points to the API Gateway.

### Blank Screen

Inspect the browser console for routing or Keycloak initialization errors.

---

# Authors

Developed by the **JungleInEnglish Team**

**Esprit School of Engineering – Tunisia**

Academic Year **2025–2026**

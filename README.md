# Banking Application

A bank and account management system, built first in Java and then extended with Spring Boot.

## core-java
A console application.
- Create, list, update and delete banks and accounts
- Transfer money between accounts
- Load sample data from JSON and CSV files
- Tech: Java 17, JDBC, PostgreSQL, HikariCP, Maven
- Tests: JUnit 5, Mockito

## spring-boot
A REST API for selected banking services.
- Create, list (with pagination), update and delete banks
- Create a bank together with its first account in one transaction
- Tech: Spring Boot, Spring Data JPA, PostgreSQL, Liquibase, Docker

## How to run

### core-java
1. Create a PostgreSQL database and run `core-java/schema.sql` on it.
2. Set the `DB_URL`, `DB_USER` and `DB_PASSWORD` environment variables.
3. Open `core-java` in IntelliJ IDEA and run `bankapp.Main`.

### spring-boot
1. In `spring-boot`, copy `.env.example` to `.env` and set a password.
2. Run `docker compose up --build`.
3. The API is available at `http://localhost:8080/banks`.

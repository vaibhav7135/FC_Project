# MetroPulse: Smart Urban Metro Transit, QR Ticketing, Smart Card & Crowd Analytics System

A full-stack city metro commuter, Automated Fare Collection (AFC), and station crowd analytics platform built with **Spring Boot 3**, **Spring Data JPA / Hibernate**, **Spring Security 6 + JWT**, **MySQL 8**, and **React.js (Vite)**.

---

## Architecture & Tech Stack

- **Backend**: Java 17+, Spring Boot 3.3.5, Spring Data JPA/Hibernate, Spring Security 6 + JWT (RBAC), Bean Validation (`@Valid`), `@RestControllerAdvice`, Swagger/OpenAPI (`springdoc-openapi`)
- **Database**: MySQL 8 (`@Version` optimistic locking on `MetroSmartCard`, custom JPQL ridership aggregations)
- **Frontend**: React 18 (Vite), React Router v6, Axios (JWT interceptors), `qrcode.react`, `lucide-react`
- **Testing**: JUnit 5 & Mockito unit tests, exported Postman collection

---

## Entity-Relationship Diagram

```mermaid
erDiagram
    User ||--o| MetroSmartCard : "owns (1:1)"
    User ||--o{ JourneyTicket : "books (1:N)"
    User ||--o{ ServiceAlert : "publishes (1:N)"
    MetroStation ||--o{ JourneyTicket : "origin / destination"
    MetroStation ||--o{ CardTapLog : "entry / exit"
    MetroSmartCard ||--o{ CardTapLog : "logs taps (1:N)"
    MetroSmartCard ||--o{ WalletTransaction : "wallet ledger (1:N)"
```

---

## Quick Start

### 1. Database Setup (MySQL 8)
Ensure MySQL 8 is running on `localhost:3306`. The backend automatically creates the `metropulse` database (`createDatabaseIfNotExist=true`).
Default credentials in `backend/src/main/resources/application.yml`:
- `DB_USERNAME`: `root`
- `DB_PASSWORD`: `root`

### 2. Run the Spring Boot Backend
```bash
cd backend
mvn spring-boot:run
```
- Backend runs on `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### 3. Run the React Frontend
```bash
cd frontend
npm install
npm run dev
```
- Frontend runs on `http://localhost:5173` (proxying `/api` to `http://localhost:8080`)

---

## Demo Accounts (Seeded Automatically)

| Role | Email | Password |
|------|-------|----------|
| `METRO_ADMIN` (OCC) | `admin@metropulse.in` | `admin123` |
| `STATION_CONTROLLER` (AFC) | `controller@metropulse.in` | `gate123` |
| `COMMUTER` | `commuter@metropulse.in` | `commuter123` |

The seeded commuter comes with a linked Smart Card (`MP-CARD-1001`) loaded with **₹500.00**.

---

## Key Features & API Endpoints

| Method | Endpoint | Access Role | Description |
|--------|----------|-------------|-------------|
| `POST` | `/api/auth/register` & `/login` | Public | Register commuter or login any role via JWT |
| `GET` | `/api/metro/fare?from=PCMC&to=SWARGATE` | Public | Distance-slab & interchange fare calculation |
| `POST` | `/api/tickets/book` | `COMMUTER` | Book single/return QR journey ticket |
| `POST` | `/api/smartcard/recharge` | `COMMUTER` | Atomic Smart Card top-up with `@Version` locking |
| `POST` | `/api/gate/scan` | `STATION_CONTROLLER` | Entry/Exit QR & Smart Card gate validation (`409 Conflict` on duplicate/expired/insufficient balance) |
| `POST` | `/api/admin/alerts` & `GET /api/alerts` | `METRO_ADMIN` / Public | Publish or fetch live metro line advisories |
| `GET` | `/api/admin/dashboard/ridership` | `METRO_ADMIN` | Station-wise ridership, QR vs. Smart Card trips, and revenue |

# VanguardERP

VanguardERP is a modern, multi-tenant SaaS application backend designed for the Retail and Commerce sector. It provides an isolated, highly secure environment for multiple companies to manage their **Products**, **Inventory**, and **Sales** operations without data mixing.

The project is built on a **Schema-per-Tenant** architecture using Spring Boot, Hibernate, Flyway, and PostgreSQL. Every time a new company registers, a dedicated database schema is provisioned in milliseconds.

## Features
- **Instant Tenant Provisioning**: Automated schema creation and Flyway migration.
- **Strict Data Isolation**: Multi-tenant database routing using Hibernate `MultiTenantConnectionProvider`.
- **Role-Based Access Control (RBAC)**: Admins have full read/write capabilities, while Users have read-only access.
- **JWT Stateless Authentication**: Secure, token-based API access.
- **Self-Healing Ledger**: Automatic verification of the global public ledger upon provisioning.
- **Dynamic Frontend**: A responsive, color-coded Glassmorphism UI built with Vanilla JS/CSS.

## Prerequisites
To run this project locally, you will need:
- **Java 17** or higher
- **Maven** (optional, you can use the included `mvnw` wrapper)
- **PostgreSQL** (Installed natively or via Docker)
- **Git**

## Step-by-Step Local Execution

### 1. Database Setup (Native PostgreSQL)
If you do not have Docker installed, you can run PostgreSQL natively on your machine:

1. **Download PostgreSQL**: Download the installer for your OS from [PostgreSQL.org](https://www.postgresql.org/download/) and install it.
2. **Open pgAdmin** (or `psql` in your terminal) and connect to your local server.
3. **Run the following SQL commands** to create the required database and user:
```sql
CREATE DATABASE vanguard_erp;
CREATE USER vanguard_admin WITH PASSWORD 'vanguard_secure_pwd';
GRANT ALL PRIVILEGES ON DATABASE vanguard_erp TO vanguard_admin;
ALTER DATABASE vanguard_erp OWNER TO vanguard_admin;
```
*(Note: If you prefer Docker, you can simply run `docker-compose up -d` in the project root instead).*

### 2. Run the Spring Boot Backend
You can launch the backend using the Maven wrapper.
```bash
./mvnw spring-boot:run
```
*(On Windows, use `mvnw.cmd spring-boot:run`)*

The server will start on `http://localhost:8080`.

### 3. Access the Application
Open your browser and navigate to:
```
http://localhost:8080
```

### 4. Test the Onboarding Engine
1. On the landing page, enter a company name (e.g., "Global Retail") and create an Admin user.
2. Click **Provision Tenant**.
3. The system will automatically create a private schema (e.g., `globalretail_xyz123`) and migrate the Products, Inventory, and Sales tables into it.
4. You will be automatically logged in to your new Dashboard!

## Tech Stack
* **Java 17**
* **Spring Boot 3.2**
* **PostgreSQL 15**
* **Hibernate / Spring Data JPA**
* **Flyway**
* **JSON Web Tokens (JJWT)**
* **Vanilla HTML/CSS/JS**

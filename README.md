# Bank Management System

A Java-based desktop banking application developed as a group project for the **Advanced Programming** course.

The system uses **Java Swing** for the graphical user interface, **MySQL** for database management, and **JDBC** for communication between Java and MySQL. It is developed collaboratively by six group members using **Git** and **GitHub**.

## Table of Contents

1. [Project Objectives](#1-project-objectives)
2. [Technologies Used](#2-technologies-used)
3. [Project Structure](#3-project-structure)
4. [Database Design](#4-database-design)
5. [Application Architecture](#5-application-architecture)
6. [Group Members and Responsibilities](#6-group-members-and-responsibilities)
7. [Shared Foundation: Completed Work](#7-shared-foundation-completed-work)
8. [Remaining Development Tasks](#8-remaining-development-tasks)
9. [GitHub Collaboration Workflow](#9-github-collaboration-workflow)
10. [Local Database Configuration](#10-local-database-configuration)
11. [Project Development Requirements](#11-project-development-requirements)
12. [Project Status](#12-project-status)

---

## 1. Project Objectives

The main objective is to develop a banking application that allows customers and bank administrators to manage banking operations through a desktop application.

The system aims to:

- Manage customer registration and authentication.
- Allow customers to request bank accounts.
- Allow administrators to approve or reject account requests.
- Manage Savings and Current accounts.
- Perform deposits, withdrawals, and transfers.
- Generate account statements and reports.
- Manage administrators and staff members.
- Maintain accurate financial records and database consistency.

## 2. Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application programming language |
| Java Swing | Graphical user interface |
| MySQL | Relational database |
| JDBC | Database connectivity |
| MySQL Connector/J | MySQL JDBC driver |
| IntelliJ IDEA | Development environment |
| Git | Version control |
| GitHub | Collaborative development and source code hosting |

## 3. Project Structure

```text
BankManagementSystem/
│
├── lib/
│   └── mysql-connector-j-26.10.0.jar
│
├── src/
│   └── bankmanagement/
│       ├── config/
│       │   └── DatabaseConnection.java
│       │
│       ├── controller/
│       │
│       ├── dao/
│       │   ├── UserDAO.java
│       │   ├── CustomerDAO.java
│       │   ├── AccountDAO.java
│       │   ├── AccountRequestDAO.java
│       │   ├── AccountTypeDAO.java
│       │   ├── TransactionDAO.java
│       │   └── TransactionTypeDAO.java
│       │
│       ├── model/
│       │   ├── User.java
│       │   ├── UserRole.java
│       │   ├── Customer.java
│       │   ├── Account.java
│       │   ├── AccountRequest.java
│       │   ├── AccountType.java
│       │   ├── Transaction.java
│       │   └── TransactionType.java
│       │
│       ├── service/
│       ├── utils/
│       ├── view/
│       └── Main.java
│
├── README.md
└── .gitignore
```

> The `controller`, `service`, and `view` packages are reserved for the implementation of the remaining application features.

## 4. Database Design

**Database name:** `bank_management_system`

The database contains ten tables:

| Table | Purpose |
|---|---|
| `users` | Stores login credentials and user roles |
| `admin_authorizations` | Controls authorized administrator registration |
| `customers` | Stores customer profile information |
| `staff` | Stores staff information |
| `account_types` | Stores Savings and Current account types |
| `account_requests` | Stores customer account requests |
| `accounts` | Stores bank account information and balances |
| `transaction_types` | Stores transaction categories |
| `transactions` | Stores financial transaction records |
| `audit_logs` | Maintains records of important system activities |

### Important Database Rules

- A customer can own multiple bank accounts.
- Customers can request Savings or Current accounts.
- An account becomes active only after administrator approval.
- Savings accounts have a minimum opening deposit of **500 ETB**.
- Current accounts have a minimum opening deposit of **0 ETB**.
- Financial amounts use MySQL `DECIMAL(15,2)` and Java `BigDecimal`.
- Transfers generate corresponding outgoing and incoming transaction records.
- Financial operations must maintain database consistency using JDBC transactions.

## 5. Application Architecture

The project follows a layered structure.

### Model Layer

Contains Java classes representing database entities, such as `User`, `Customer`, `Account`, and `Transaction`.

### DAO (Data Access Object) Layer

Responsible for communicating with the database:

- Inserting records.
- Retrieving records.
- Updating records.
- Executing database queries using JDBC.

### Service Layer

Responsible for implementing business rules and coordinating DAO operations. Examples:

- Authentication and authorization.
- Account request approval.
- Deposit and withdrawal validation.
- Transfer processing.
- Balance management.

### Controller Layer

Connects the user interface with the service layer and handles application actions.

### View Layer

Contains Java Swing screens and graphical components.

## 6. Group Members and Responsibilities

The project is divided into six independent modules.

| No. | Member | Assigned Module |
|---|---|---|
| 1 | Yeabsira Tasfaye | Bank Account Management |
| 2 | Yeabsira Kassa | Authentication and Login |
| 3 | Yared | Financial Transaction Management |
| 4 | Dinor | Account Statements and Reports |
| 5 | Gebramedin | Admin and Staff Management |
| 6 | Yitbarek Zeleke | Customer Profile Management |

Each member is responsible for implementing, testing, and integrating their assigned module.

### Module 1: Bank Account Management

- Viewing customer accounts.
- Managing account information.
- Handling account creation after approval.
- Managing account status.
- Supporting Savings and Current account operations.
- Implementing account management screens.

### Module 2: Authentication and Login

- Customer registration.
- User login and logout.
- Password hashing and verification.
- Role-based access.
- Administrator authorization during registration.
- Authentication screens.

### Module 3: Financial Transaction Management

- Deposits.
- Withdrawals.
- Account-to-account transfers.
- Transaction validation.
- Balance updates.
- Transaction history.
- Maintaining consistency during financial operations.

### Module 4: Account Statements and Reports

- Viewing transaction history.
- Generating account statements.
- Filtering transactions.
- Displaying account activity.
- Generating relevant banking reports.

### Module 5: Admin and Staff Management

- Administrator management.
- Staff registration and management.
- Staff account management.
- Role-based permissions.
- Administrative operations.

### Module 6: Customer Profile Management

- Creating customer profiles.
- Viewing customer information.
- Updating customer profiles.
- Validating customer information.
- Implementing customer profile screens.

## 7. Shared Foundation: Completed Work

The following shared components have already been created. They represent the data structures and database access used throughout the application.

### Configuration

- `DatabaseConnection.java`: provides JDBC database connectivity.

### Model Classes

- `User.java`
- `UserRole.java`
- `Customer.java`
- `Account.java`
- `Transaction.java`
- `AccountRequest.java`
- `AccountType.java`
- `TransactionType.java`

### DAO Classes

- `UserDAO.java`
- `CustomerDAO.java`
- `AccountDAO.java`
- `TransactionDAO.java`
- `AccountRequestDAO.java`
- `AccountTypeDAO.java`
- `TransactionTypeDAO.java`

### Initial Testing

- [x] Database connection tested successfully.
- [x] Project compilation and rebuilding successful.
- [x] DAO read operations tested.
- [x] Account type retrieval tested.
- [x] Transaction type retrieval tested.
- [x] User retrieval tested.
- [x] Customer, account, transaction, and account request retrieval tested.

> **Note:** The DAO read tests have been performed. Full testing of creation, update, and complete business workflows is still required.

## 8. Remaining Development Tasks

- [ ] Implement the Service layer and business logic.
- [ ] Implement the Controller layer.
- [ ] Develop the Java Swing user interfaces.
- [ ] Complete the six assigned modules.
- [ ] Integrate all modules.
- [ ] Test CRUD operations and business rules.
- [ ] Test financial transactions and database consistency.
- [ ] Handle exceptions and invalid inputs.
- [ ] Test role-based access and permissions.
- [ ] Perform final system testing and prepare the project for presentation.

## 9. GitHub Collaboration Workflow

GitHub is used to coordinate development and maintain the project history.

**Repository:** https://github.com/Yared-software/BankManagementSystem

### Branch Structure

The project uses two main branches:

- `main`: stable version of the application.
- `develop`: integration branch for combining members' work.

Each member works on an individual feature branch.

| Member | Branch |
|---|---|
| Yeabsira Tasfaye | `feature/accounts` |
| Yeabsira Kassa | `feature/authentication` |
| Yared | `feature/transactions` |
| Dinor | `feature/reports` |
| Gebramedin | `feature/admin-staff` |
| Yitbarek Zeleke | `feature/customers` |

### Getting Started

1. Clone the shared repository:

   ```bash
   git clone https://github.com/Yared-software/BankManagementSystem.git
   cd BankManagementSystem
   ```

2. Switch to the integration branch:

   ```bash
   git checkout develop
   git pull origin develop
   ```

3. Create your assigned feature branch:

   ```bash
   git checkout -b feature/your-module
   ```

### Saving and Uploading Your Work

After implementing your assigned feature:

```bash
git add .
git commit -m "Describe your implementation"
git push -u origin feature/your-module
```

### Pull Request Process

1. Open the repository on GitHub.
2. Create a Pull Request.
3. Select `develop` as the **base** branch.
4. Select your feature branch as the **compare** branch.
5. Describe your completed work.
6. Wait for review.
7. The repository maintainer reviews and merges the changes.

### Collaboration Rules

- Do not push directly to `main` or `develop`.
- Each member should work on their assigned feature branch.
- Do not modify another member's assigned module without agreement.
- Pull the latest `develop` branch before starting new work.
- Discuss changes to shared models and DAO classes before modifying them.
- Do not commit personal database passwords.
- Test your changes before opening a Pull Request.
- Keep commits meaningful and descriptive.

## 10. Local Database Configuration

Each member should have MySQL installed and import the official project database SQL script.

**Database name:** `bank_management_system`

Open the following file and configure your own local MySQL username and password:

```text
src/bankmanagement/config/DatabaseConnection.java
```

> **Important:** Never commit actual database passwords to GitHub. Keep personal credentials out of shared commits.

All members must use the same database structure and initial reference data.

## 11. Project Development Requirements

The implementation should demonstrate the following Advanced Programming concepts:

- Object-Oriented Programming.
- Encapsulation and inheritance where appropriate.
- Java Swing GUI development.
- JDBC database connectivity.
- CRUD operations.
- Exception handling.
- Input validation.
- Multithreading where applicable.
- Database transactions.
- Data consistency.
- Role-based access control.
- Collaborative software development using Git and GitHub.

## 12. Project Status

**Current stage:** Shared foundation completed; individual module development and integration are next.

The database structure, initial Java project structure, shared models, shared DAOs, and GitHub collaboration foundation have been established. The six members can now proceed with their assigned modules using the agreed shared classes and repository workflow.

---

**Developed by:** Bank Management System Group (6 Members)\
**Course:** Advanced Programming\
**Language:** Java\
**Database:** MySQL\
**Repository:** https://github.com/Yared-software/BankManagementSystem

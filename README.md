# Bank Account & Transaction Management System

A console-based Java application for managing bank accounts and transactions, built using **JDBC** and **MySQL**. Demonstrates core database programming concepts including transaction management, prepared statements, and layered application architecture.

## Features

- Add and manage customers
- Create bank accounts linked to customers
- Deposit and withdraw funds
- Transfer funds between accounts with full transaction safety (commit/rollback)
- View account balance
- View transaction history per account
- Custom exception handling for insufficient funds
- Input validation on all user entries

## Tech Stack

- **Language:** Java (JDK 23)
- **Database:** MySQL
- **Connectivity:** JDBC (MySQL Connector/J)
- **IDE:** Eclipse

## Project Structure

    src/
    ├── com.bank.model       -> Customer, Account, Transaction (POJOs)
    ├── com.bank.dao         -> CustomerDAO, AccountDAO, TransactionDAO (JDBC logic)
    ├── com.bank.util        -> DBConnection (reads config from db.properties)
    ├── com.bank.exception   -> InsufficientFundsException (custom checked exception)
    └── com.bank.main        -> Main (console menu, application entry point)

## Database Schema

**customers**

| Column | Type |
|---|---|
| customer_id | INT (PK, AUTO_INCREMENT) |
| name | VARCHAR(100) |
| email | VARCHAR(100), UNIQUE |
| phone | VARCHAR(15) |

**accounts**

| Column | Type |
|---|---|
| account_id | INT (PK, AUTO_INCREMENT) |
| customer_id | INT (FK -> customers) |
| account_type | VARCHAR(20) |
| balance | DECIMAL(15,2) |
| created_at | TIMESTAMP |

**transactions**

| Column | Type |
|---|---|
| transaction_id | INT (PK, AUTO_INCREMENT) |
| account_id | INT (FK -> accounts) |
| transaction_type | VARCHAR(20) |
| amount | DECIMAL(15,2) |
| transaction_date | TIMESTAMP |

## Key JDBC Concepts Demonstrated

- **PreparedStatement** for all queries, preventing SQL injection by separating SQL structure from data
- **Transaction management** using setAutoCommit(false), commit(), and rollback() in fund transfers, guaranteeing that both balance updates succeed together or not at all
- **try-with-resources** for automatic connection and statement cleanup
- **Custom checked exceptions** for business rule violations such as insufficient funds
- **Externalized configuration**, with DB credentials loaded from db.properties instead of being hardcoded

## Setup Instructions

1. Clone the repository

       git clone https://github.com/sharanyareddymaturi/bank-transaction-management-system.git

2. Create the MySQL database

       CREATE DATABASE bank_system;

   Then run the table creation SQL from the Database Schema section above.

3. Configure your database credentials
   Create a file named `db.properties` in the project root with the following content, replacing the password with your own:

       db.url=jdbc:mysql://localhost:3306/bank_system
       db.user=root
       db.password=your_mysql_password_here

4. Add the MySQL Connector/J JAR to your project's build path
   In Eclipse: Right-click project -> Build Path -> Configure Build Path -> Libraries -> Add External JARs

5. Run Main.java as a Java Application

## Sample Menu

    ===== BANK MANAGEMENT SYSTEM =====
    1. Add Customer
    2. Create Account
    3. Deposit
    4. Withdraw
    5. Transfer
    6. View Balance
    7. View Transaction History
    8. View All Customers
    9. Exit

## Author

Sharanya Reddy Maturi

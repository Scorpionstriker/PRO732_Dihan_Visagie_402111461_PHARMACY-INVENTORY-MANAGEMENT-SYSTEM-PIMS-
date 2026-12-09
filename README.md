# Pharmacy Inventory Management System (PIMS)

PIMS is a Java desktop application for managing pharmacy medicines, suppliers, sales, stock levels, and reports. It uses Java Swing for the interface and MySQL with JDBC for persistent data storage.

The application has separate Administrator and Cashier areas:

- **Administrators** can manage medicines, suppliers, and users, and generate reports.
- **Cashiers** can check stock and process point-of-sale transactions.

## Features

- Role-based login and SHA-256 password hashing
- Medicine management with stock and expiry information
- Supplier management
- User account management
- Point-of-sale cart and checkout
- Printable and saveable text bills
- Sales, item-wise, low-stock, and expiry reports
- Transaction-safe sales that update stock and records together

## Technology

- Java 11 or newer
- Java Swing
- JDBC
- MySQL
- MySQL Connector/J

## Project Structure

```text
PIMS/
|-- src/
|   |-- PimsMainLayer/       Application entry point
|   |-- UILayer/             Login and role-specific screens
|   |-- DAOLayer/            Database operations
|   |-- DBLayer/             MySQL connection
|   |-- ModelLayer/          Application data models
|   `-- UtilLayer/           Password, session, and UI helpers
|-- lib/                     MySQL Connector/J JDBC driver
|-- MySQL_Database/          MySQL schema and sample data script
|-- out/production/PIMS/     Existing compiled application classes
|-- image/                   Login screen image
`-- PIMS.iml                 IntelliJ project configuration
```

The main project directory is `DihanVisagie_402111461_PRO732/PIMS`.

## Database Setup

1. Install and start MySQL Server.
2. Open MySQL Workbench and connect to the server.
3. Open:

   ```text
   DihanVisagie_402111461_PRO732/PIMS/MySQL_Database/Healthfirst_pims_database.sql
   ```

4. Run the complete script once. It creates the `Healthfirst_pims` database, its tables, and sample data.

The script recreates the database and is intended to reset the application to its sample state. Running it repeatedly removes existing PIMS data.

## Configure the Database Connection

Update `src/DBLayer/DBConnection.java` if your MySQL credentials or host differ:

```java
private static final String URL =
        "jdbc:mysql://localhost:3306/healthfirst_pims"
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
private static final String USER = "root";
private static final String PASSWORD = "your_mysql_password";
```

Do not commit a real database password.

## Run with IntelliJ IDEA

1. Open the `PIMS` folder as an IntelliJ project.
2. Set the project SDK to JDK 11 or newer.
3. Mark `src` as the Sources Root.
4. Add `lib/mysql-connector-j-26.7.0.jar` as a project library.
5. Run `src/PimsMainLayer/Main.java`.

The application will open the login screen if MySQL is running and the database script has been imported.

## Default Accounts

| Role | Username | Password |
|---|---|---|
| Administrator | `Admin` | `admin123` |
| Cashier | `Cashier` | `cash123` |

Re-run the database script to restore these accounts and the sample data.

## Using the Application

### Administrator

- **Manage Medicines:** add, edit, delete, search, and filter medicines.
- **Manage Suppliers:** maintain supplier contact and address details.
- **Manage Users:** create and manage Administrator and Cashier accounts.
- **Reports:** view and print sales, item-wise, low-stock, and expiry reports.

Expired medicines are highlighted in red. Medicines at or below their reorder level are highlighted in yellow.

### Cashier

- **Point of Sale:** search medicines, build a cart, checkout, and create a bill.
- **Stock Check:** view stock, pricing, expiry, and availability information in read-only mode.

Checkout updates the sale, sale items, and medicine stock in one database transaction.

## Database Schema

The database contains five main tables:

- `users` - accounts and roles
- `suppliers` - medicine suppliers
- `medicines` - inventory, pricing, reorder levels, and expiry dates
- `sales` - transaction headers
- `sale_items` - medicine quantities and prices for each sale

## Troubleshooting

### Could not connect to the database

- Confirm that MySQL Server is running.
- Confirm that `Healthfirst_pims` was created by the SQL script.
- Check the URL, username, and password in `DBConnection.java`.

### MySQL JDBC driver not found

- Confirm that `lib/mysql-connector-j-26.7.0.jar` is listed under the project's libraries.
- If it is missing, add it through IntelliJ's Project Structure settings.

### Invalid default login

Run `Healthfirst_pims_database.sql` again to recreate the default accounts.

### Login background is missing

The application reads `src/image/login_bg.jpg` for the login background. A missing image falls back to the standard grey background.

## Author

Dihan Visagie  
Student number: 402111461

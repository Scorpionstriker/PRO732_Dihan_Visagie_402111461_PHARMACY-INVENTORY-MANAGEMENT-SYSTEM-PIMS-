
PHARMACY INVENTORY MANAGEMENT SYSTEM (PIMS)  -  USER MANUAL
HealthFirst Pharmacy  |  PROGRAMMING 732  |  Question 1

Student        : Dihan Visagie
Student number : 402111461

1. WHAT THIS PROGRAM DOES

PIMS is a Java desktop application (Swing GUI + JDBC + MySQL) that replaces
the manual record-keeping of a local pharmacy. It lets the pharmacy:

- keep track of medicines, quantities, expiry dates and suppliers
- sell medicines to customers and print or save a bill
- view reports on sales, stock levels and expiring medicines
- control access with two roles: Administrator and Cashier

2. DEFAULT LOGIN DETAILS

Role      -      Username   -  Password

Administrator -  Admin      -  admin123

Cashier    -     Cashier    -  cash123

Passwords are stored in the database as SHA-256 hashes, never as plain text.

3. REQUIREMENTS

- Java JDK/JRE 11 or newer
- MySQL Server (running on localhost, port 3306)
- MySQL Connector/J (JDBC driver) - included in the project's lib folder
- MySQL Workbench (optional, for running database.sql)

4. HOW TO SET UP AND RUN

STEP 1 - Create the database
a) Make sure the MySQL server is running.
b) Open database.sql in MySQL Workbench.
c) Press Ctrl+A to select everything, then click the lightning bolt button
(Execute). Do NOT use the magnifying glass (Explain) button, and do not
run single statements on their own.
d) Refresh the SCHEMAS panel. You should see the database
"Healthfirst_pims" with 5 tables: users, suppliers, medicines, sales,
sale_items.

The script deletes and recreates the database each time it runs, so it is
safe to run again if you want to reset the sample data.

STEP 2 - Check the database connection settings
The connection is set in src/DBLayer/DBConnection.java:

      URL       jdbc:mysql://localhost:3306/healthfirst_pims
      USER      root
      PASSWORD  the password of your MySQL "root" user

If your MySQL user name or password is different, change USER and PASSWORD
in that file and rebuild the project.

STEP 3 - Start the program
Option A: Double-click  dihanvisagie_pims.exe
Option B: Open the project in IntelliJ IDEA and run the class
PimsMainLayer.Main  (see "Running from IntelliJ" below).

If the program shows "Could not connect to the database", MySQL is not
running, database.sql has not been run, or the USER/PASSWORD in
DBConnection are wrong (see Troubleshooting).

RUNNING FROM INTELLIJ
1. Open the PIMS project folder.
2. Right-click the "src" folder > Mark Directory as > Sources Root.
3. File > Project Structure > Libraries > + > Java, and choose the
   Connector/J .jar from the "lib" folder.
4. File > Project Structure > Project: set the SDK to JDK 11 or newer.
5. Open src/PimsMainLayer/Main.java and click the green Run arrow beside
   the main method.

5. HOW TO USE THE PROGRAM

LOGIN
Enter a username and password and press Login (or press Enter). Tick
"Show password" to see what you typed. A wrong username or password shows
a red error message. After a successful login the program checks the
user's role and opens the matching screen: Administrators see the Admin
Dashboard, Cashiers see the Cashier screen. Use the Logout button (top
right) to return to the login screen.

ADMINISTRATOR - four tabs

1. Manage Medicines
    - The table lists all medicines. Type in the search box and press
      Search to filter by name, company or type. Click a column heading
      to sort.
    - Red rows are expired medicines. Yellow rows are at or below their
      reorder level.
    - To ADD: fill in the form on the right and click Add.
    - To UPDATE: click a row in the table, change the form, click Update.
    - To DELETE: click a row, then Delete, and confirm.
    - Clear empties the form.
    - Rules: price must be greater than 0, and a medicine that has already
      expired cannot be added. A medicine that appears in past sales
      cannot be deleted (set its stock to 0 instead).

2. Manage Suppliers
    - Same layout: Add, Update, Delete, Clear.
    - A supplier that still has medicines linked to it cannot be deleted.
    - Phone and email are checked for a valid format.

3. Manage Users
    - Create, edit and delete user accounts (Cashier or Admin role).
    - A new user needs a password of at least 4 characters. When editing a
      user, leave the password blank to keep the current one.
    - You cannot delete the account you are logged in with, or remove your
      own Admin role.
    - A user who has processed sales cannot be deleted, so the sales
      history is kept.

4. Reports
    - Choose a report from the dropdown; it loads automatically.
      Sales Report       all sales with cashier, items sold and total.
      Tick "Filter by date" to choose a From/To range.
      Item-Wise Report   units sold and revenue for each medicine.
      Low Stock Report   medicines at or below their reorder level.
      Expiry Report      medicines expiring within the next month.
    - The line at the bottom shows the record count and, for the sales
      reports, the total revenue.
    - The Print button prints the report shown.

CASHIER - two tabs (cashiers cannot add, edit or delete medicines)

1. Point of Sale
    - The left table lists medicines that are in stock and not expired.
      Use the search box to find one.
    - Select a medicine, set the Quantity and click Add to Cart
      (or double-click a medicine to add one unit).
    - The right side is the cart. Use Remove Selected to remove a line or
      Clear Cart to empty it. The running total is shown below the cart.
    - You cannot add more units than are in stock.
    - Click Checkout and confirm. The sale is saved, stock is reduced, and
      the Bill window opens.

2. Stock Check
    - Search for a medicine to see its price, quantity, expiry date and
      status (In stock, Low stock, Out of stock or Expired).
    - This tab is read-only. It never changes any data.

BILL WINDOW
Shows the bill number, date, cashier, each item with quantity and price,
and the total. Print sends it to a printer. Save as Text File saves it
as a .txt file. Close returns to the POS.

6. HOW THE PROGRAM IS BUILT

The source code (in the src folder) is split into layers, so each class has
one job:

PimsMainLayer/  Main.java     
Starts the program: sets the look and feel, checks the database connection,
then opens the login screen.

DBLayer/       DBConnection
Opens the connection to MySQL.

ModelLayer/     User, Supplier, Medicine, Sale, SaleItem, CartItem
Plain data classes that match the tables.

DAOLayer/       UserDAO, SupplierDAO, MedicineDAO, SaleDAO, ReportDAO
All SQL lives here (PreparedStatements).

UtilLayer/      PasswordUtil     
SHA-256 password hashing.

Session          
Remembers who is logged in.

UIStyle         
Shared colours, fonts and styling.

BackgroundPanel 
Draws the login background image.

UILayer/        LoginFrame       
Login screen and role-based redirect.

UILayer/admin/  AdminDashboard, MedicinePanel, SupplierPanel, UserPanel,
ReportPanel

UILayer/cashier/ CashierDashboard, PosPanel, StockCheckPanel, BillDialog

image/          login_bg.jpg    
Background picture for the login screen.

How the parts connect:

LoginFrame -> UserDAO -> AdminDashboard (Admin) or CashierDashboard
(Cashier) -> panels -> DAO classes -> DBConnection -> MySQL

The screens only draw the interface and react to clicks. They never contain
SQL. The DAO classes talk to the database and return model objects.

Checkout (SaleDAO.saveSale) runs as ONE database transaction:
1. insert the sale header,
2. insert each line item with the price at the time of sale,
3. reduce the stock (only if enough stock exists and the medicine has not
   expired),
4. commit. If anything fails, everything is rolled back, so a sale is
   never half saved and stock can never go negative.

7. DATABASE DESIGN (MySQL: Healthfirst_pims)

users       user_id (PK), username (UNIQUE), password, role, full_name

suppliers   supplier_id (PK), name, contact_person, phone, email, address

medicines   medicine_id (PK), name, company, medicine_type, price,
quantity_in_stock, reorder_level, expiry_date,
supplier_id (FK -> suppliers)

sales       sale_id (PK), sale_date, total_amount,
user_id (FK -> users)

sale_items  sale_item_id (PK), sale_id (FK -> sales),
medicine_id (FK -> medicines), quantity_sold, price_at_sale

Relationships: one supplier has many medicines; one user processes many
sales; one sale has many sale items; each sale item refers to one medicine.

The sample data in database.sql includes the two default users, three
suppliers, seven medicines and two sales. The expiry dates are set relative
to the day the script is run, so the Expiry report always has data, and two
medicines are below their reorder level so the Low Stock report has data.

8. TROUBLESHOOTING

"Could not connect to the database"
- Check that the MySQL server is running.
- Check that database.sql has been run (the schema Healthfirst_pims must
  exist).
- Check USER and PASSWORD in src/DBLayer/DBConnection.java.

"MySQL JDBC driver not found"
- The MySQL Connector/J .jar is missing. In IntelliJ: File > Project
  Structure > Libraries > + > Java and choose the jar in the lib folder.

"Invalid username or password" for the default accounts
- Run database.sql again to restore the default users. Passwords must be
  the SHA-256 hashes created by the script.

MySQL Workbench errors when running database.sql
- Run the whole script (Ctrl+A, then the lightning bolt). Running a single
  statement gives "No database selected", and the Explain (magnifying
  glass) button gives a syntax error.

The login background picture does not show
- The picture is loaded from the project (image/login_bg.jpg). If it is
  missing the login screen simply uses a plain grey background.

"This record is in use and cannot be deleted"
- The record is referenced by other data (for example a medicine that was
  sold). This protects the sales history and is expected.

9. SUBMISSION CONTENTS

DihanVisagie_402111461_PRO732.zip

dihanvisagie_pims.exe   Executable version of the program

src/                    All .java source files

database.sql            Creates the database, tables and sample data

screenshots/            Login, admin dashboard, Manage Medicines, cashier
POS with a cart, bill window, and the four reports

README.txt              This user manual

Assigment document

Github url:
https://github.com/Scorpionstriker/PRO732_Dihan_Visagie_402111461_PHARMACY-INVENTORY-MANAGEMENT-SYSTEM-PIMS-.git

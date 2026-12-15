# RevUP CarStore

A JavaFX-based Car Dealership Management System developed as an academic Object-Oriented Programming project.

## Technologies

- Java
- JavaFX (FXML and CSS)
- JDBC
- PostgreSQL
- Maven
- jBCrypt for password hashing

## Main Features

- Vehicle management
- Customer management
- Sales and transaction handling
- Role-based access for Managers and Sales Employees
- Inventory and sales reports
- JavaFX graphical user interface

## Project Structure

```text
RevUp-CarStore/
├── RevUP-JDBC/                 # Maven Java application
│   ├── src/main/java/          # Application source code
│   ├── src/main/resources/     # FXML, CSS, images and intro video
│   └── pom.xml
├── revup_jdbc_Schema.sql       # PostgreSQL database schema
├── add_vehicle_image_column.sql
├── Milestone1_Uml_Digram.pdf
└── Milestone2_Implementation_Documentation.pdf
```

## Requirements

- JDK 27 (or the Java version configured in `RevUP-JDBC/pom.xml`)
- PostgreSQL
- Maven (or an IDE with Maven support)

## Database Setup

1. Create a PostgreSQL database named `revup_jdbc`.
2. Run `revup_jdbc_Schema.sql` against that database.
3. Configure the database connection using environment variables.

The application reads these environment variables:

| Variable | Description | Example |
|---|---|---|
| `DB_URL` | JDBC connection URL | `jdbc:postgresql://localhost:5432/revup_jdbc` |
| `DB_USER` | PostgreSQL username | `postgres` |
| `DB_PASSWORD` | PostgreSQL password | Set your own local password |

Do not commit your real database password or other credentials.

### Windows PowerShell

Set the variables in the same PowerShell window before running the application:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/revup_jdbc"
$env:DB_USER = "postgres"
$env:DB_PASSWORD = "YOUR_LOCAL_POSTGRES_PASSWORD"
```

Replace the example password with your own PostgreSQL password. Do not put your real password in source code, README files, screenshots, or Git commits.

## Run the Application

Open a terminal in the `RevUP-JDBC` directory and run:

```bash
mvn clean javafx:run
```

You can also open `RevUP-JDBC/pom.xml` in IntelliJ IDEA and run the Maven goal `javafx:run` after configuring the environment variables in the Run Configuration.

## Security Notes

- No database password is stored in the source code.
- Database credentials are supplied through environment variables.
- Do not upload real customer records, database backups, `.env` files, API keys, or passwords.
- The SQL schema creates the required tables; it does not contain real customer records.

## Academic Documentation

The UML design and implementation documentation are included as PDF files in the repository.

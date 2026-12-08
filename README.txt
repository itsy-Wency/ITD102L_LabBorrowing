# Simple Java JDBC Project: Lab Equipment Borrowing

## Folder structure
```text
ITD102L_Simple_LabBorrowing/
├── lib/
│   └── mysql-connector-j-9.5.0.jar
├── src/
│   └── Main.java
└── database.sql
```

## 1. Add MySQL Connector/J
The `lib` folder is provided for the JDBC driver. Download the Platform Independent ZIP from:
https://dev.mysql.com/downloads/connector/j/

Extract it and copy `mysql-connector-j-9.5.0.jar` into the project's `lib` folder.

## 2. Create the database
Start MySQL in Laragon. Open HeidiSQL/phpMyAdmin and run `database.sql`.

## 3. Configure connection
At the top of `src/Main.java`, update:
```java
static final String URL = "jdbc:mysql://localhost:3306/lab_borrowing";
static final String USER = "root";
static final String PASSWORD = "";
```

## 4. Compile and run (Windows Command Prompt)
Run these commands from the project folder:
```bat
javac -cp "lib\mysql-connector-j-26.10.0.jar" -d out src\Main.java
java -cp "out;lib\mysql-connector-j-26.10.0.jar" Main
```
If you downloaded a different Connector/J version, change the JAR filename in both commands.

## Features
- Borrower CRUD
- Equipment loan CRUD
- PreparedStatement
- JOIN to display borrower names with loans
- Total charge = quantity × daily rate × number of days
- Basic input validation and SQLException handling


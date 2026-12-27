# Library Management System
Console app in Java and MySQL: books, users, issue/return and records.

## Run
1. Install JDK 17+ and MySQL. Download MySQL Connector/J (jar) into this folder.
2. `mysql -u root -p < schema.sql`
3. Set your MySQL password: `export DB_PASSWORD=yourpassword` (PowerShell: `$env:DB_PASSWORD="yourpassword"`)
4. `javac Library.java`
5. `java -cp ".:mysql-connector-j-VERSION.jar" Library` (on Windows use `;` instead of `:`)

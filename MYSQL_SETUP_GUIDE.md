# MySQL Setup Guide for Banking System

## Quick Setup Steps

### Option 1: Using MySQL Command Line Client
1. **Open MySQL Command Line Client** (search for it in Start menu)
2. **Enter your root password** when prompted
3. **Copy and paste these commands** one by one:

```sql
CREATE DATABASE IF NOT EXISTS banking_system;
USE banking_system;

CREATE TABLE IF NOT EXISTS admin (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL
);

INSERT INTO admin (username, password) VALUES ('admin', 'admin123');

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    balance DOUBLE DEFAULT 0,
    status ENUM('Pending','Approved','Rejected') DEFAULT 'Pending'
);

CREATE TABLE IF NOT EXISTS transactions (
    txn_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    type ENUM('Deposit','Withdraw') NOT NULL,
    amount DOUBLE NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS loans (
    loan_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    amount DOUBLE NOT NULL,
    status ENUM('Pending','Approved','Rejected') DEFAULT 'Pending',
    request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

SHOW TABLES;
```

4. **Verify** you see 4 tables: admin, users, transactions, loans
5. Type `exit` to close MySQL

### Option 2: Using MySQL Workbench
1. Open MySQL Workbench
2. Connect to your local MySQL server
3. Open the `database_setup.sql` file
4. Execute the script

### Option 3: Import SQL File
If you have MySQL in your PATH:
```bash
mysql -u root -p < database_setup.sql
```

## Update Database Password
1. Open `src/DBConnection.java`
2. Change the PASSWORD field to match your MySQL root password:
```java
private static final String PASSWORD = "your_actual_password";
```

## Test the Setup
1. Run `setup_database.bat` for guided setup
2. Or run `run.bat` to compile and start the application
3. Try logging in with:
   - **Admin**: username=`admin`, password=`admin123`

## Troubleshooting

### Common Issues:
- **"Access denied"**: Check your MySQL root password
- **"Unknown database"**: Make sure you created the `banking_system` database
- **"Table doesn't exist"**: Run the CREATE TABLE commands again
- **Connection timeout**: Ensure MySQL service is running

### Check MySQL Service:
```powershell
Get-Service -Name "*mysql*"
```

The service should show as "Running".

## Default Credentials
- **Admin Login**: username=`admin`, password=`admin123`
- **Database**: `banking_system`
- **MySQL User**: `root` (change in DBConnection.java if different)
# MySQL Authentication Fix

## Problem
You're getting `CLIENT_PLUGIN_AUTH is required` error because MySQL 8.0+ uses a different authentication method by default.

## Solution Options

### Option 1: Fix MySQL Authentication (Recommended)
1. **Open MySQL Command Line Client**
2. **Enter your root password**
3. **Run these commands**:
```sql
ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY '';
FLUSH PRIVILEGES;
```

If you have a password for root, use:
```sql
ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'your_password';
FLUSH PRIVILEGES;
```

### Option 2: Update Java Application Password
1. **Find out your MySQL root password**
2. **Open `src/DBConnection.java`**
3. **Update the PASSWORD field**:
```java
private static final String PASSWORD = "your_actual_mysql_password";
```

### Option 3: Create New MySQL User
1. **Open MySQL Command Line Client**
2. **Create a new user**:
```sql
CREATE USER 'bankuser'@'localhost' IDENTIFIED WITH mysql_native_password BY 'bank123';
GRANT ALL PRIVILEGES ON banking_system.* TO 'bankuser'@'localhost';
FLUSH PRIVILEGES;
```

3. **Update `src/DBConnection.java`**:
```java
private static final String USERNAME = "bankuser";
private static final String PASSWORD = "bank123";
```

## Test the Fix
After applying any solution:
1. **Recompile**: `javac -cp "lib/mysql-connector-j-9.4.0.jar" src/*.java`
2. **Run**: `java -cp "src;lib/mysql-connector-j-9.4.0.jar" Main`
3. **Try logging in** with admin credentials: username=`admin`, password=`admin123`

## Quick Test Commands
```sql
-- Check current authentication method
SELECT user, host, plugin FROM mysql.user WHERE user = 'root';

-- Should show 'mysql_native_password' after fix
```

## Alternative: Use MySQL Workbench
If command line is difficult:
1. Open MySQL Workbench
2. Connect to your local server
3. Run the ALTER USER command in a new SQL tab
4. Execute and restart the Java application
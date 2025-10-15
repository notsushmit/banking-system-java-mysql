-- Fix MySQL Authentication Issue
-- Run these commands in MySQL Command Line Client

-- Change the authentication plugin for root user
ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY '';

-- If you have a password, use this instead:
-- ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'your_password';

-- Flush privileges to apply changes
FLUSH PRIVILEGES;

-- Verify the change
SELECT user, host, plugin FROM mysql.user WHERE user = 'root';
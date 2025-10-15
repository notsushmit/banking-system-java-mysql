@echo off
echo Banking System - Database Setup
echo ================================

echo.
echo This script will help you set up the MySQL database for the Banking System.
echo.
echo Please follow these steps:
echo.
echo 1. Open MySQL Command Line Client (or navigate to your MySQL bin directory)
echo 2. Enter your MySQL root password when prompted
echo 3. Copy and paste the following commands one by one:
echo.
echo ----------------------------------------
echo CREATE DATABASE IF NOT EXISTS banking_system;
echo USE banking_system;
echo.
echo CREATE TABLE IF NOT EXISTS admin (
echo     admin_id INT AUTO_INCREMENT PRIMARY KEY,
echo     username VARCHAR(50) NOT NULL,
echo     password VARCHAR(100) NOT NULL
echo );
echo.
echo INSERT INTO admin (username, password) VALUES ('admin', 'admin123');
echo.
echo CREATE TABLE IF NOT EXISTS users (
echo     user_id INT AUTO_INCREMENT PRIMARY KEY,
echo     name VARCHAR(100) NOT NULL,
echo     email VARCHAR(100) UNIQUE NOT NULL,
echo     password VARCHAR(100) NOT NULL,
echo     balance DOUBLE DEFAULT 0,
echo     status ENUM('Pending','Approved','Rejected') DEFAULT 'Pending'
echo );
echo.
echo CREATE TABLE IF NOT EXISTS transactions (
echo     txn_id INT AUTO_INCREMENT PRIMARY KEY,
echo     user_id INT NOT NULL,
echo     type ENUM('Deposit','Withdraw') NOT NULL,
echo     amount DOUBLE NOT NULL,
echo     timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
echo     FOREIGN KEY (user_id) REFERENCES users(user_id)
echo );
echo.
echo CREATE TABLE IF NOT EXISTS loans (
echo     loan_id INT AUTO_INCREMENT PRIMARY KEY,
echo     user_id INT NOT NULL,
echo     amount DOUBLE NOT NULL,
echo     status ENUM('Pending','Approved','Rejected') DEFAULT 'Pending',
echo     request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
echo     FOREIGN KEY (user_id) REFERENCES users(user_id)
echo );
echo.
echo SHOW TABLES;
echo ----------------------------------------
echo.
echo 4. After running these commands, you should see 4 tables listed.
echo 5. Type 'exit' to close MySQL command line.
echo 6. Then run the Java application using run.bat
echo.
echo Default login credentials:
echo Admin - Username: admin, Password: admin123
echo.
pause
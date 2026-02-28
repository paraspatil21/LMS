@echo off
title Laptop Selling System

REM ─────────────────────────────────────────────────────────────────────────────
REM  run.bat  —  Compiles and launches the Laptop Selling System
REM  Prerequisites:
REM    1. JDK installed (java + javac on PATH)
REM    2. MySQL JDBC driver jar placed in lib\
REM       e.g. lib\mysql-connector-j-8.x.x.jar
REM ─────────────────────────────────────────────────────────────────────────────

SET BASE=%~dp0
SET SRC=%BASE%frontend;%BASE%backend;%BASE%backend\dao;%BASE%backend\models
SET LIB=%BASE%lib\*
SET OUT=%BASE%out

echo.
echo  =========================================
echo   Laptop Selling System  —  Build ^& Run
echo  =========================================

REM ── Create output folder ───────────────────────────────────────────────────
if not exist "%OUT%" mkdir "%OUT%"

REM ── Compile all Java source files ─────────────────────────────────────────
echo  [1/2] Compiling sources...
javac -cp "%LIB%" -d "%OUT%" ^
  "%BASE%frontend\LoginFrame.java" ^
  "%BASE%frontend\RegisterFrame.java" ^
  "%BASE%frontend\CustomerDashboard.java" ^
  "%BASE%frontend\AdminDashboard.java" ^
  "%BASE%frontend\BuyNowFrame.java" ^
  "%BASE%frontend\UpiPaymentFrame.java" ^
  "%BASE%frontend\CartFrame.java" ^
  "%BASE%frontend\WishlistFrame.java" ^
  "%BASE%frontend\MyOrdersFrame.java" ^
  "%BASE%backend\DBConnection.java" ^
  "%BASE%backend\models\User.java" ^
  "%BASE%backend\models\Laptop.java" ^
  "%BASE%backend\models\Order.java" ^
  "%BASE%backend\dao\UserDAO.java" ^
  "%BASE%backend\dao\LaptopDAO.java" ^
  "%BASE%backend\dao\CartDAO.java" ^
  "%BASE%backend\dao\WishlistDAO.java" ^
  "%BASE%backend\dao\OrderDAO.java"

IF ERRORLEVEL 1 (
    echo.
    echo  [ERROR] Compilation failed. Check above for details.
    pause
    exit /b 1
)

echo  [2/2] Launching application...
java -cp "%OUT%;%LIB%" frontend.LoginFrame

pause

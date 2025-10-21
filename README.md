# Spending Tracker with Carbon Emission Estimator

A Java Swing desktop application for personal expense tracking with automatic carbon footprint calculation.

## Features

- **User Authentication**: Login and signup with secure password hashing
- **Expense Tracking**: Add, view, and delete spending records
- **Carbon Emission Calculation**: Automatic CO₂e estimation based on spending categories
- **Categories**: Pre-defined categories (Food, Transport, Electronics, Other) with customizable emission factors
- **Date Selection**: JDateChooser for easy date input
- **Data Persistence**: SQLite database for local storage
- **Real-time Updates**: Dynamic table and summary calculations

## Demo Account

For testing purposes, use these credentials:
- **Username**: demo
- **Password**: demo123

## Requirements

- Java 8 or higher
- SQLite JDBC driver
- JCalendar library

## Installation

1. Clone or download the project
2. Ensure Java is installed
3. Run the application:
   ```bash
   ./run.sh
   ```
   Or manually:
   ```bash
   javac -cp "lib/*:src" -d out $(find src -name "*.java")
   java -cp "lib/*:out" Gui.Login
   ```

## Project Structure

```
src/
├── db/
│   └── DbConnect.java          # Database connection and operations
└── Gui/
    ├── Login.java              # Login interface
    ├── Signup.java             # User registration
    ├── spendingTrackerr.java   # Main spending tracker GUI
    ├── Category.java           # Category management
    └── ViewSpending.java       # View all spending records
lib/
├── sqlite-jdbc.jar
└── jcalendar-1.4.jar
```

## Database Schema

- **users**: User accounts with hashed passwords
- **categories**: Spending categories
- **spendings**: Expense records with emission calculations

## Carbon Emission Factors

- Food: 0.0005 kg CO₂e per INR
- Transport: 0.0012 kg CO₂e per INR
- Electronics: 0.0015 kg CO₂e per INR
- Other: 0.0007 kg CO₂e per INR

## Technologies Used

- Java Swing for GUI
- SQLite for database
- JCalendar for date selection
- SHA-256 for password hashing

## License

This project is for educational purposes.

# Spending Tracker with Carbon Emission Estimator

A comprehensive Java Swing desktop application for personal expense tracking with integrated carbon footprint calculation and visualization. Track your spending habits while monitoring your environmental impact through automatic CO₂e emissions estimation.

## 🌟 Features

### Core Functionality
- **🔐 User Authentication**: Secure login and signup system with SHA-256 password hashing
- **💰 Expense Management**: Add, view, edit, and delete spending records with ease
- **📊 Real-time Dashboard**: Dynamic table updates and summary calculations
- **📅 Date Selection**: Intuitive JDateChooser for precise date input
- **💾 Data Persistence**: Robust SQLite database for reliable local storage

### Carbon Emission Tracking
- **🌱 Automatic Calculation**: Real-time CO₂e estimation based on spending categories
- **📈 Visual Analytics**: Interactive bar charts showing emissions by category
- **🏆 Impact Insights**: Identify categories with highest environmental impact
- **⚙️ Customizable Factors**: Pre-defined emission factors per category

### Advanced Features
- **🎯 Custom Categories**: Add unlimited custom spending categories
- **🔄 Smart Dropdown**: Clean category selection without cluttering the interface
- **📱 Tabbed Interface**: Organized layout with Spending Tracker and Dashboard tabs
- **🔍 Data Filtering**: View and manage all spending records efficiently

## 🚀 Quick Start

### Prerequisites
- **Java JDK**: Version 8 or higher
- **Libraries**: All required JARs are included in the `lib/` directory

### Demo Account
For immediate testing, use these credentials:
- **Username**: `demo`
- **Password**: `demo123`

### Installation & Running

1. **Clone or Download** the project to your local machine

2. **Navigate to Project Directory**:
   ```bash
   cd /path/to/SpendingTracker-java
   ```

3. **Run the Application**:
   ```bash
   # Option 1: Using the provided script
   ./run.sh

   # Option 2: Manual compilation and execution
   javac -cp "lib/*" src/db/DbConnect.java src/Gui/Login.java src/Gui/Signup.java src/Gui/SpendingTracker.java
   java -cp "lib/*:src" Gui.Login
   ```

## 📁 Project Structure

```
SpendingTracker-java/
├── src/
│   ├── db/
│   │   └── DbConnect.java          # Database connection, queries, and operations
│   └── Gui/
│       ├── Login.java              # Authentication interface
│       ├── Signup.java             # User registration form
│       ├── SpendingTracker.java    # Main application with tabbed interface
│       ├── Category.java           # Category management (legacy)
│       ├── ViewSpending.java       # Spending records viewer (legacy)
│       └── spendingTrackerr.java   # Alternative spending tracker (legacy)
├── lib/
│   ├── sqlite-jdbc.jar             # SQLite database driver
│   ├── jcalendar-1.4.jar           # Date picker component
│   ├── jfreechart-1.5.3.jar        # Charting library
│   └── jcommon-1.0.24.jar          # JFreeChart dependencies
├── build.xml                       # Ant build configuration
├── run.sh                          # Convenience run script
├── spendingtracker.db              # SQLite database file (auto-generated)
└── README.md                       # This file
```

## 🗄️ Database Schema

### Tables Overview

#### `users`
- **Purpose**: User account management
- **Fields**:
  - `id` (INTEGER PRIMARY KEY): Unique user identifier
  - `username` (TEXT UNIQUE): Login username
  - `password` (TEXT): SHA-256 hashed password
  - `email` (TEXT UNIQUE): User email address

#### `categories`
- **Purpose**: Spending category definitions
- **Fields**:
  - `id` (INTEGER PRIMARY KEY): Category identifier
  - `name` (TEXT UNIQUE): Category name

#### `spendings`
- **Purpose**: Individual expense records with emission data
- **Fields**:
  - `id` (INTEGER PRIMARY KEY): Spending record ID
  - `user_id` (INTEGER): Associated user (foreign key)
  - `category_id` (INTEGER): Spending category (foreign key)
  - `date` (TEXT): Transaction date (YYYY-MM-DD format)
  - `amount` (REAL): Spending amount in INR
  - `kg_co2e` (REAL): Calculated carbon emissions
  - `factor` (REAL): Emission factor used for calculation

## 🌍 Carbon Emission Methodology

### Emission Factors (kg CO₂e per INR)
- **🍎 Food**: 0.0005
- **🚗 Transport**: 0.0012
- **💻 Electronics**: 0.0015
- **📦 Other**: 0.0007

### Calculation Formula
```
Carbon Emissions = Spending Amount × Emission Factor
```

### Dashboard Features
- **Bar Chart Visualization**: Clear representation of emissions by category
- **Highest Impact Category**: Automatic identification of largest contributor
- **Real-time Updates**: Chart refreshes with new spending data

## 🛠️ Technologies & Libraries

### Core Technologies
- **Java Swing**: GUI framework for desktop application
- **SQLite**: Lightweight, file-based database
- **JFreeChart**: Professional charting and visualization

### Libraries
- **SQLite JDBC**: Database connectivity
- **JCalendar**: Enhanced date selection component
- **JCommon**: Utility classes for JFreeChart

### Development Tools
- **Ant**: Build automation (build.xml)
- **Bash**: Shell scripting for convenience (run.sh)

## 🔧 Configuration & Customization

### Adding New Emission Factors
Modify the `getFactor()` method in `DbConnect.java`:

```java
public static double getFactor(String category) {
    Map<String, Double> factors = Map.of(
        "Food", 0.0005,
        "Transport", 0.0012,
        "Electronics", 0.0015,
        "CustomCategory", 0.0010,  // Add your custom factor
        "Other", 0.0007
    );
    return factors.getOrDefault(category, 0.0);
}
```

### Database Backup
The SQLite database file (`spendingtracker.db`) contains all user data. Back up this file to preserve your spending history.

## 🐛 Troubleshooting

### Common Issues

**Application won't start:**
- Ensure Java JDK is installed: `java -version`
- Check library files in `lib/` directory
- Verify compilation: `javac -cp "lib/*" src/**/*.java`

**Database errors:**
- Check file permissions on `spendingtracker.db`
- Ensure no other application is using the database file

**Chart not displaying:**
- Verify JFreeChart and JCommon JARs are present
- Check console for any library loading errors

### Performance Tips
- Keep database file in the project directory
- Regular backups of `spendingtracker.db`
- Close application properly to ensure data integrity

## 🤝 Contributing

This project serves as an educational example of Java Swing applications with database integration and environmental impact tracking. For educational or personal use:

1. Fork the repository
2. Create a feature branch
3. Make your improvements
4. Test thoroughly
5. Submit a pull request

## 📄 License

This project is developed for educational purposes and demonstration of Java desktop application development with environmental impact tracking.

## 🙏 Acknowledgments

- **JFreeChart**: For excellent charting capabilities
- **SQLite**: For reliable embedded database functionality
- **Java Community**: For comprehensive documentation and resources

---

**Note**: This application is designed for personal expense tracking and environmental awareness. Always backup your data and use strong passwords for account security.

# Nurture Smart Spending

A clean and intuitive Android mobile application to help users track, manage, and nurture their spending habits with budget management, expense categorization, and savings insights.

## Features

### 🏠 User Dashboard
- Display total expenses for the current month
- Show remaining budget
- Real-time spending insights
- Budget alerts when approaching limit

### ➕ Add Expense
- Quick expense entry with date picker
- Categorize expenses (Food, Transportation, Shopping, etc.)
- Add optional descriptions
- Save data to SQLite database

### 📋 View & Manage Expenses
- List all expenses in a clean RecyclerView
- Filter expenses by category
- Edit expense by clicking on any item
- Delete expense with long press
- Sort by date (newest first)

### 💵 Budget Management
- Set monthly budget goals
- Track spending against budget
- Visual indicators (green/yellow/red) based on usage
- Automatic budget alerts at 90% usage

### 📊 Insights & Reports
- Beautiful spending breakdown by category
- Visual charts using HTML/CSS/JavaScript in WebView
- Percentage-based category analysis
- Total spending summary

## Technology Stack

- **Frontend**: Java (Android), XML Layouts
- **Backend**: SQLite (Local Database)
- **IDE**: Android Studio
- **Language**: Java
- **Architecture**: Activity-based with MVC pattern

## Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/nurturesmartspending/
│   │   │   ├── MainActivity.java          # Dashboard
│   │   │   ├── AddExpenseActivity.java    # Add new expense
│   │   │   ├── ViewExpensesActivity.java  # View and manage expenses
│   │   │   ├── EditExpenseActivity.java   # Edit expense
│   │   │   ├── BudgetActivity.java        # Budget management
│   │   │   ├── InsightsActivity.java      # Spending insights
│   │   │   ├── DatabaseHelper.java        # SQLite operations
│   │   │   ├── Expense.java               # Data model
│   │   │   └── ExpenseAdapter.java        # RecyclerView adapter
│   │   ├── res/
│   │   │   ├── layout/                    # XML layouts
│   │   │   ├── values/                    # Strings, styles
│   │   │   └── menu/                      # Menu resources
│   │   └── AndroidManifest.xml
│   └── build.gradle
└── build.gradle
```

## Database Schema

### Expenses Table
- `id` (INTEGER PRIMARY KEY)
- `date` (TEXT)
- `amount` (REAL)
- `category` (TEXT)
- `description` (TEXT)

### Budget Table
- `id` (INTEGER PRIMARY KEY)
- `amount` (REAL)
- `date` (TEXT) - Month (YYYY-MM format)

## Installation & Setup

### Important: First-Time Setup
**This project requires the Gradle wrapper JAR file to be generated.**

1. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an existing Android Studio project"
   - Navigate to the project folder

2. **Generate Gradle Wrapper (Required)**
   - Android Studio will prompt you to sync Gradle
   - If you see "Gradle wrapper not found", click "OK" to let Android Studio generate it
   - Or manually: `File > Project Structure > Project`, set Gradle version to 7.6.1

3. **Sync Gradle**
   - Android Studio will automatically sync the project
   - Wait for Gradle sync to complete

4. **Run the Application**
   - Connect an Android device or start an emulator
   - Click the "Run" button (green play icon)
   - The app will install and launch on your device

> **Note:** See `SETUP_INSTRUCTIONS.md` for detailed setup instructions and troubleshooting.

## Requirements

- Android Studio 2021.1 or later
- Android SDK 21 (Android 5.0 Lollipop) or higher
- Target SDK: 34
- Java 8 or higher

## How to Use

1. **Set a Budget**: Go to "Set Budget" and enter your monthly budget
2. **Add Expenses**: Click "Add Expense" to record new spending
3. **View Expenses**: Use "View Expenses" to see all your transactions
4. **Edit/Delete**: Click on an expense to edit, long press to delete
5. **Filter**: Use the category filter to view specific expense types
6. **Insights**: View spending breakdown by category with visual charts

## Features Highlights

- ✅ Clean, modern UI with Material Design
- ✅ Local SQLite database (no internet required)
- ✅ Category-based expense tracking
- ✅ Monthly budget management
- ✅ Visual spending insights
- ✅ Edit and delete expenses
- ✅ Filter expenses by category
- ✅ Budget alerts

## License

This project is open source and available for educational purposes.

## Contributing

Contributions, issues, and feature requests are welcome!

---

**Developed with ❤️ for smart spending habits**

# Expense Tracker CLI (Java)

A lightweight, zero-dependency Command Line Interface (CLI) application built in pure Java to manage personal finances. It allows users to track expenses, categorize spending, set monthly budgets with automatic threshold warnings, and export financial records to CSV—all persisted locally in JSON format.

This project is a solution to the [Expense Tracker](https://roadmap.sh/projects/expense-tracker) challenge on roadmap.sh.

## Features

- **Core Expense Management:** Add, update, delete, and list expenses with unique IDs and automatic timestamps (`YYYY-MM-DD`).
- **Financial Summaries:** View total expenses overall or filter the summary for a specific month of the current year.
- **Category Filtering:** Assign categories to expenses (defaults to `General`) and filter the expense list by category.
- **Monthly Budgets:** Set spending limits per month and receive automatic warnings when expenses exceed the configured budget.
- **CSV Export:** Export all recorded expenses into a standard `.csv` file.
- **Zero External Dependencies:** Built entirely with standard Java (`java.nio.file`, `java.time`) including custom JSON serialization and parsing.
- **Input Validation:** Handles invalid numeric inputs, negative or zero amounts, missing flags, invalid months, and non-existent IDs.

## Tech Stack

- **Language:** Java
- **Storage:** Local file persistence (`expenses.json` and `budgets.txt`)
- **Build Tools:** Apache NetBeans / `javac`

## Project Structure

```text
MainExpenseTracker/
├── src/main/java/com/mycompany/mainexpensetracker/
│   ├── MainExpenseTracker.java      # CLI entry point and flag parser
│   ├── ExpenseTrackerManger.java    # Core business logic, persistence, and CSV export
│   └── ExpenseTracker.java          # Expense data model and JSON/CSV serialization
├── expenses.json                    # Auto-generated local storage for expenses
├── budgets.txt                      # Auto-generated storage for monthly budgets
└── README.md
```

## Getting Started

### Prerequisites

- Java Development Kit (JDK 17 or higher)

### 1. Clone the Repository

```bash
git clone https://github.com/karim17-xd/ExpenseTrackerManger.git
cd MainExpenseTracker
```

### 2. Compile the Project

```bash
javac -d target/classes src/main/java/com/mycompany/mainexpensetracker/*.java
```

### 3. Set Up a CLI Alias (Optional)

To run the tool using `tracker` instead of the full `java -cp` command, add an alias to your shell configuration (`~/.bashrc` or `~/.zshrc`):

```bash
alias tracker='java -cp "$HOME/NetBeansProjects/MainExpenseTracker/target/classes" com.mycompany.mainexpensetracker.MainExpenseTracker'
```

Reload your shell:

```bash
source ~/.bashrc
```

## Usage

### Add an Expense

```bash
tracker add --description "Lunch" --amount 20 --category "Food"
# Expense added successfully (ID: 1)
```

### Update an Expense

```bash
tracker update --id 1 --description "Dinner" --amount 25 --category "Food"
# Expense updated successfully (ID: 1)
```

### Delete an Expense

```bash
tracker delete --id 1
# Expense deleted successfully
```

### List Expenses

View all expenses or filter by category:

```bash
tracker list
# ID   Date         Description          Category     Amount
# 1    2026-12-23   Lunch                Food         $20
# 2    2026-12-23   Bus Ticket           Transport    $10

tracker list --category "Food"
```

### View Summary

View total expenses overall or for a specific month (1-12) of the current year:

```bash
tracker summary
# Total expenses: $30

tracker summary --month 12
# Total expenses for December: $30
```

### Set a Monthly Budget

```bash
tracker budget --month 12 --amount 100
# Budget for December set to $100
```

If an added or updated expense pushes the monthly total over the limit, a warning is displayed automatically:

```text
Warning: You have exceeded your December budget of $100 (Current total: $120)
```

### Export to CSV

```bash
tracker export --file my_expenses.csv
# Expenses exported to /path/to/my_expenses.csv
```

## Roadmap.sh Project URL

[https://roadmap.sh/projects/expense-tracker](https://roadmap.sh/projects/expense-tracker)

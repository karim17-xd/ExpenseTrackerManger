package com.mycompany.mainexpensetracker;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ExpenseTrackerManger {
    private static final Path FILE_PATH = Path.of("expenses.json");
    private static final Path BUDGET_PATH = Path.of("budgets.txt");

    private final List<ExpenseTracker> expenses;
    private final Map<Integer, Double> monthlyBudgets;

    public ExpenseTrackerManger() {
        this.expenses = loadExpenses();
        this.monthlyBudgets = loadBudgets();
    }

    public void addExpense(String description, double amount, String category) {
        if (description == null || description.isBlank()) {
            System.out.println("Error: Description cannot be empty.");
            return;
        }
        if (amount <= 0) {
            System.out.println("Error: Amount must be greater than 0.");
            return;
        }

        int newId = expenses.isEmpty() ? 1 : expenses.get(expenses.size() - 1).getId() + 1;
        ExpenseTracker expense = new ExpenseTracker(newId, description, amount, category);
        expenses.add(expense);
        saveExpenses();
        System.out.println("Expense added successfully (ID: " + newId + ")");

        checkBudgetWarning(LocalDate.now().getMonthValue());
    }

    public void updateExpense(int id, String newDescription, Double newAmount, String newCategory) {
        ExpenseTracker expense = findById(id);
        if (expense == null) {
            System.out.println("Error: Expense with ID " + id + " not found.");
            return;
        }
        if (newAmount != null && newAmount <= 0) {
            System.out.println("Error: Amount must be greater than 0.");
            return;
        }

        if (newDescription != null && !newDescription.isBlank()) {
            expense.setDescription(newDescription);
        }
        if (newAmount != null) {
            expense.setAmount(newAmount);
        }
        if (newCategory != null && !newCategory.isBlank()) {
            expense.setCategory(newCategory);
        }

        saveExpenses();
        System.out.println("Expense updated successfully (ID: " + id + ")");
        checkBudgetWarning(LocalDate.parse(expense.getDate()).getMonthValue());
    }

    public void deleteExpense(int id) {
        ExpenseTracker expense = findById(id);
        if (expense == null) {
            System.out.println("Error: Expense with ID " + id + " not found.");
            return;
        }
        expenses.remove(expense);
        saveExpenses();
        System.out.println("Expense deleted successfully");
    }

    public void listExpenses(String categoryFilter) {
        List<ExpenseTracker> filtered = new ArrayList<>();
        for (ExpenseTracker e : expenses) {
            if (categoryFilter == null || e.getCategory().equalsIgnoreCase(categoryFilter)) {
                filtered.add(e);
            }
        }

        if (filtered.isEmpty()) {
            System.out.println(categoryFilter == null
                    ? "No expenses found."
                    : "No expenses found in category: " + categoryFilter);
            return;
        }

        System.out.printf("%-4s %-12s %-20s %-12s %s%n", "ID", "Date", "Description", "Category", "Amount");
        for (ExpenseTracker e : filtered) {
            System.out.printf("%-4d %-12s %-20s %-12s %s%n",
                    e.getId(), e.getDate(), e.getDescription(), e.getCategory(), formatAmount(e.getAmount()));
        }
    }

    public void showSummary(Integer month) {
        if (month != null && (month < 1 || month > 12)) {
            System.out.println("Error: Month must be between 1 and 12.");
            return;
        }

        int currentYear = LocalDate.now().getYear();
        double total = 0;

        for (ExpenseTracker e : expenses) {
            LocalDate date = LocalDate.parse(e.getDate());
            if (month == null || (date.getYear() == currentYear && date.getMonthValue() == month)) {
                total += e.getAmount();
            }
        }

        if (month == null) {
            System.out.println("Total expenses: " + formatAmount(total));
        } else {
            String monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            System.out.println("Total expenses for " + monthName + ": " + formatAmount(total));
        }
    }

    public void setBudget(int month, double limit) {
        if (month < 1 || month > 12) {
            System.out.println("Error: Month must be between 1 and 12.");
            return;
        }
        if (limit <= 0) {
            System.out.println("Error: Budget must be greater than 0.");
            return;
        }
        monthlyBudgets.put(month, limit);
        saveBudgets();
        String monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        System.out.println("Budget for " + monthName + " set to " + formatAmount(limit));
        checkBudgetWarning(month);
    }

    public void exportToCsv(String fileName) {
        Path exportPath = Path.of((fileName == null || fileName.isBlank()) ? "expenses.csv" : fileName);
        StringBuilder sb = new StringBuilder("ID,Date,Description,Amount,Category\n");
        for (ExpenseTracker e : expenses) {
            sb.append(e.toCsvRow()).append("\n");
        }
        try {
            Files.writeString(exportPath, sb.toString());
            System.out.println("Expenses exported to " + exportPath.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("Error exporting CSV: " + e.getMessage());
        }
    }

    private void checkBudgetWarning(int month) {
        Double budget = monthlyBudgets.get(month);
        if (budget == null) return;

        int currentYear = LocalDate.now().getYear();
        double monthTotal = 0;
        for (ExpenseTracker e : expenses) {
            LocalDate d = LocalDate.parse(e.getDate());
            if (d.getYear() == currentYear && d.getMonthValue() == month) {
                monthTotal += e.getAmount();
            }
        }

        if (monthTotal > budget) {
            String monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            System.out.println("Warning: You have exceeded your " + monthName + " budget of "
                    + formatAmount(budget) + " (Current total: " + formatAmount(monthTotal) + ")");
        }
    }

    private ExpenseTracker findById(int id) {
        for (ExpenseTracker e : expenses) {
            if (e.getId() == id) return e;
        }
        return null;
    }

    private String formatAmount(double amount) {
        if (amount == Math.floor(amount)) {
            return String.format("$%.0f", amount);
        }
        return String.format("$%.2f", amount);
    }

    // --- File Persistence ---

    private void saveExpenses() {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < expenses.size(); i++) {
            sb.append("  ").append(expenses.get(i).toJson());
            if (i < expenses.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");

        try {
            Files.writeString(FILE_PATH, sb.toString());
        } catch (IOException e) {
            System.out.println("Error saving expenses: " + e.getMessage());
        }
    }

    private List<ExpenseTracker> loadExpenses() {
        List<ExpenseTracker> loaded = new ArrayList<>();
        if (!Files.exists(FILE_PATH)) return loaded;

        try {
            String content = Files.readString(FILE_PATH).trim();
            if (content.isEmpty() || content.equals("[]")) return loaded;

            content = content.substring(1, content.length() - 1).trim();
            String[] objects = content.split("(?<=\\}),\\s*(?=\\{)");
            for (String obj : objects) {
                ExpenseTracker expense = parseExpense(obj.trim());
                if (expense != null) loaded.add(expense);
            }
        } catch (IOException e) {
            System.out.println("Error loading expenses: " + e.getMessage());
        }
        return loaded;
    }

    private ExpenseTracker parseExpense(String json) {
        try {
            int id = Integer.parseInt(extractValue(json, "id"));
            String date = extractValue(json, "date");
            String description = extractValue(json, "description").replace("\\\"", "\"").replace("\\\\", "\\");
            double amount = Double.parseDouble(extractValue(json, "amount"));
            String category = extractValue(json, "category").replace("\\\"", "\"").replace("\\\\", "\\");
            return new ExpenseTracker(id, date, description, amount, category);
        } catch (Exception e) {
            return null;
        }
    }

    private String extractValue(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return "";

        int startIndex = keyIndex + searchKey.length();
        while (startIndex < json.length() && Character.isWhitespace(json.charAt(startIndex))) {
            startIndex++;
        }

        if (json.charAt(startIndex) == '"') {
            startIndex++;
            int endIndex = startIndex;
            while (endIndex < json.length()) {
                if (json.charAt(endIndex) == '"' && json.charAt(endIndex - 1) != '\\') {
                    break;
                }
                endIndex++;
            }
            return json.substring(startIndex, endIndex);
        } else {
            int endIndex = json.indexOf(",", startIndex);
            if (endIndex == -1) endIndex = json.indexOf("}", startIndex);
            return json.substring(startIndex, endIndex).trim();
        }
    }

    private void saveBudgets() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, Double> entry : monthlyBudgets.entrySet()) {
            sb.append(entry.getKey()).append("=").append(entry.getValue()).append("\n");
        }
        try {
            Files.writeString(BUDGET_PATH, sb.toString());
        } catch (IOException e) {
            System.out.println("Error saving budgets: " + e.getMessage());
        }
    }

    private Map<Integer, Double> loadBudgets() {
        Map<Integer, Double> budgets = new HashMap<>();
        if (!Files.exists(BUDGET_PATH)) return budgets;

        try {
            for (String line : Files.readAllLines(BUDGET_PATH)) {
                String[] parts = line.split("=");
                if (parts.length == 2) {
                    budgets.put(Integer.parseInt(parts[0].trim()), Double.parseDouble(parts[1].trim()));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading budgets: " + e.getMessage());
        }
        return budgets;
    }
}
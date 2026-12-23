package com.mycompany.mainexpensetracker;

import java.util.HashMap;
import java.util.Map;

public class MainExpenseTracker {

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        ExpenseTrackerManger manager = new ExpenseTrackerManger();
        String command = args[0];
        Map<String, String> flags = parseFlags(args);

        try {
            switch (command) {
                case "add":
                    String desc = flags.get("--description");
                    String amtStr = flags.get("--amount");
                    if (desc == null || amtStr == null) {
                        System.out.println("Error: --description and --amount are required.");
                        return;
                    }
                    manager.addExpense(desc, Double.parseDouble(amtStr), flags.get("--category"));
                    break;

                case "update":
                    String updateIdStr = flags.get("--id");
                    if (updateIdStr == null) {
                        System.out.println("Error: --id is required.");
                        return;
                    }
                    Double newAmount = flags.containsKey("--amount")
                            ? Double.parseDouble(flags.get("--amount"))
                            : null;
                    manager.updateExpense(
                            Integer.parseInt(updateIdStr),
                            flags.get("--description"),
                            newAmount,
                            flags.get("--category")
                    );
                    break;

                case "delete":
                    String deleteIdStr = flags.get("--id");
                    if (deleteIdStr == null) {
                        System.out.println("Error: --id is required.");
                        return;
                    }
                    manager.deleteExpense(Integer.parseInt(deleteIdStr));
                    break;

                case "list":
                    manager.listExpenses(flags.get("--category"));
                    break;

                case "summary":
                    Integer month = flags.containsKey("--month")
                            ? Integer.parseInt(flags.get("--month"))
                            : null;
                    manager.showSummary(month);
                    break;

                case "budget":
                    if (!flags.containsKey("--month") || !flags.containsKey("--amount")) {
                        System.out.println("Error: --month and --amount are required.");
                        return;
                    }
                    manager.setBudget(
                            Integer.parseInt(flags.get("--month")),
                            Double.parseDouble(flags.get("--amount"))
                    );
                    break;

                case "export":
                    manager.exportToCsv(flags.get("--file"));
                    break;

                default:
                    System.out.println("Unknown command: " + command);
                    printUsage();
                    break;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Numeric arguments (ID, amount, month) must be valid numbers.");
        }
    }

    private static Map<String, String> parseFlags(String[] args) {
        Map<String, String> flags = new HashMap<>();
        for (int i = 1; i < args.length; i++) {
            if (args[i].startsWith("--") && i + 1 < args.length) {
                flags.put(args[i], args[i + 1]);
                i++;
            }
        }
        return flags;
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  add --description \"<desc>\" --amount <num> [--category \"<cat>\"]");
        System.out.println("  update --id <id> [--description \"<desc>\"] [--amount <num>] [--category \"<cat>\"]");
        System.out.println("  delete --id <id>");
        System.out.println("  list [--category \"<cat>\"]");
        System.out.println("  summary [--month <1-12>]");
        System.out.println("  budget --month <1-12> --amount <num>");
        System.out.println("  export [--file <filename.csv>]");
    }
}
package app.expenses;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ExpenseApp {
    public static void main(String[] args) {
        Path input = (args.length > 0) ? Path.of(args[0]) : Path.of("data", "expenses.csv");
        Path report = Path.of("out", "expenses-sorted.csv");

        ExpenseService service = new ExpenseService();

        try {
            Repository<Expense> repo = service.loadFromCsv(input);
            List<Expense> all = repo.all();

            Set<String> categories = service.uniqueCategories(all);
            Map<String, Double> totals = service.totalsByCategory(all);
            List<Expense> sorted = service.sortedByAmountDesc(all);
            Optional<Expense> top = service.highestExpense(all);

            System.out.println("Categories: " + categories);
            System.out.println("Totals by category: " + totals);
            top.ifPresent(e -> System.out.printf("Highest expense: %s (%.2f)%n", e.getId(), e.getAmount()));

            System.out.println("Sorted (amount desc):");
            sorted.forEach(e -> System.out.printf("  %s | %-10s | %7.2f | %s%n",
                    e.getId(), e.getCategory(), e.getAmount(), e.getDate()));

            service.exportSortedCsv(report, sorted);
            System.out.println("Exported: " + report);

            service.loadFromCsv(Path.of("data", "missing.csv"));
        } catch (IllegalArgumentException | IOException e) {
            System.out.println("Handled error: " + e.getMessage());
        }
    }
}
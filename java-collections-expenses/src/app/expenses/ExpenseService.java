package app.expenses;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class ExpenseService {

    public Repository<Expense> loadFromCsv(Path csvPath) throws IOException {
        if (csvPath == null || !Files.exists(csvPath)) {
            throw new IllegalArgumentException("CSV file not found: " + csvPath);
        }

        Repository<Expense> repo = new Repository<>();
        List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            if (i == 0 && line.toLowerCase().startsWith("id,")) continue;

            String[] parts = line.split(",");
            if (parts.length != 4) {
                throw new IllegalArgumentException("Invalid CSV row at line " + (i + 1) + ": " + line);
            }

            try {
                String id = parts[0].trim();
                String category = parts[1].trim();
                double amount = Double.parseDouble(parts[2].trim());
                LocalDate date = LocalDate.parse(parts[3].trim());
                repo.add(new Expense(id, category, amount, date));
            } catch (NumberFormatException | DateTimeParseException ex) {
                throw new IllegalArgumentException("Malformed value at line " + (i + 1) + ": " + line, ex);
            }
        }
        return repo;
    }

    public Set<String> uniqueCategories(List<Expense> expenses) {
        return expenses.stream()
                .map(Expense::getCategory)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public Map<String, Double> totalsByCategory(List<Expense> expenses) {
        return expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        TreeMap::new,
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    public List<Expense> sortedByAmountDesc(List<Expense> expenses) {
        return expenses.stream()
                .sorted(Comparator.comparingDouble(Expense::getAmount).reversed()
                        .thenComparing(Expense::getId))
                .toList();
    }

    public Optional<Expense> highestExpense(List<Expense> expenses) {
        return expenses.stream()
                .max(Comparator.comparingDouble(Expense::getAmount));
    }

    public void exportSortedCsv(Path outPath, List<Expense> expenses) throws IOException {
        List<String> rows = expenses.stream()
                .map(Expense::toCsv)
                .collect(Collectors.toList());
        rows.add(0, "id,category,amount,date");
        Files.write(outPath, rows, StandardCharsets.UTF_8);
    }
}
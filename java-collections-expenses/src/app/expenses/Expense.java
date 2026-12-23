package app.expenses;

import java.time.LocalDate;
import java.util.Objects;

public final class Expense {
    private final String id;
    private final String category;
    private final double amount;
    private final LocalDate date;

    public Expense(String id, String category, double amount, LocalDate date) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Expense id is required.");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category is required.");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive: " + amount);
        }
        if (date == null) {
            throw new IllegalArgumentException("Date is required.");
        }
        this.id = id.trim();
        this.category = category.trim();
        this.amount = amount;
        this.date = date;
    }

    public String getId() { return id; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }

    public String toCsv() {
        return String.join(",", id, category, String.format("%.2f", amount), date.toString());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Expense e)) return false;
        return id.equals(e.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
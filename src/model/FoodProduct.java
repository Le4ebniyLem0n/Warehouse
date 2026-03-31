package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FoodProduct extends AbstractProduct {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private LocalDate expiryDate;

    public FoodProduct(String name, double price, int quantity, String expiryDate) {
        super(name, price, quantity);
        this.expiryDate = LocalDate.parse(expiryDate, FORMATTER);
    }

    public FoodProduct(String id, String name, double price, int quantity, String expiryDate) {
        super(id, name, price, quantity);
        this.expiryDate = LocalDate.parse(expiryDate, FORMATTER);
    }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) {
        this.expiryDate = LocalDate.parse(expiryDate, FORMATTER);
    }

    @Override
    public String getSpecialProperty() {
        return String.format("Срок годности: %s %s",
                expiryDate.format(FORMATTER),
                isExpired() ? "(ПРОСРОЧЕН!)" : "");
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(expiryDate);
    }

    @Override
    public boolean isValid() {
        return !isExpired();
    }

    public int getDaysUntilExpiry() {
        return (int) LocalDate.now().until(expiryDate).getDays();
    }
}
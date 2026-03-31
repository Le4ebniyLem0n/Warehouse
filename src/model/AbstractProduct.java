package model;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public abstract class AbstractProduct implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private double price;
    private int quantity;

    public AbstractProduct(String name, double price, int quantity) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public AbstractProduct(String id, String name, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public abstract String getSpecialProperty();
    public abstract boolean isValid();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AbstractProduct that = (AbstractProduct) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return String.format("ID: %s | %s | Цена: %.2f | Кол-во: %d | %s",
                id.substring(0, 8), name, price, quantity, getSpecialProperty());
    }
}
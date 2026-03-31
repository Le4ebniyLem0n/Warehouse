package storage;

import model.AbstractProduct;
import model.FoodProduct;
import java.util.*;
import java.util.stream.Collectors;

public class Warehouse {
    private static Warehouse instance;
    private final Map<String, AbstractProduct> products;
    private StorageStrategy storageStrategy;
    private String currentFilePath;

    private Warehouse() {
        this.products = new LinkedHashMap<>();
        this.storageStrategy = new CsvStorageStrategy();
    }

    public static synchronized Warehouse getInstance() {
        if (instance == null) {
            instance = new Warehouse();
        }
        return instance;
    }

    public void setStorageStrategy(StorageStrategy strategy) {
        this.storageStrategy = strategy;
    }

    public void addProduct(AbstractProduct product) {
        if (products.containsKey(product.getId())) {
            throw new IllegalArgumentException("Товар с таким ID уже существует");
        }
        products.put(product.getId(), product);
    }

    public void removeProduct(String id) {
        if (!products.containsKey(id)) {
            throw new IllegalArgumentException("Товар не найден");
        }
        products.remove(id);
    }

    public void updateQuantity(String id, int newQuantity) {
        AbstractProduct product = products.get(id);
        if (product == null) {
            throw new IllegalArgumentException("Товар не найден");
        }
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Количество не может быть отрицательным");
        }
        product.setQuantity(newQuantity);
    }

    public Optional<AbstractProduct> findProduct(String id) {
        return Optional.ofNullable(products.get(id));
    }

    public List<AbstractProduct> getAllProducts() {
        return new ArrayList<>(products.values());
    }

    // Streams API methods
    public List<AbstractProduct> findProductsByName(String name) {
        return products.values().stream()
                .filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<AbstractProduct> findProductsByPriceRange(double min, double max) {
        return products.values().stream()
                .filter(p -> p.getPrice() >= min && p.getPrice() <= max)
                .sorted(Comparator.comparingDouble(AbstractProduct::getPrice))
                .collect(Collectors.toList());
    }

    public List<FoodProduct> findExpiredProducts() {
        return products.values().stream()
                .filter(p -> p instanceof FoodProduct)
                .map(p -> (FoodProduct) p)
                .filter(FoodProduct::isExpired)
                .collect(Collectors.toList());
    }

    public List<FoodProduct> findProductsExpiringInDays(int days) {
        return products.values().stream()
                .filter(p -> p instanceof FoodProduct)
                .map(p -> (FoodProduct) p)
                .filter(p -> !p.isExpired() && p.getDaysUntilExpiry() <= days)
                .sorted(Comparator.comparingInt(FoodProduct::getDaysUntilExpiry))
                .collect(Collectors.toList());
    }

    public double getTotalValue() {
        return products.values().stream()
                .mapToDouble(p -> p.getPrice() * p.getQuantity())
                .sum();
    }

    public Map<String, Long> getProductTypeStatistics() {
        return products.values().stream()
                .collect(Collectors.groupingBy(
                        p -> p instanceof FoodProduct ? "Продовольственные" : "Электроника",
                        Collectors.counting()
                ));
    }

    public void saveToFile(String filePath) throws Exception {
        storageStrategy.save(getAllProducts(), filePath);
        this.currentFilePath = filePath;
    }

    public void loadFromFile(String filePath) throws Exception {
        List<AbstractProduct> loadedProducts = storageStrategy.load(filePath);
        products.clear();
        for (AbstractProduct p : loadedProducts) {
            products.put(p.getId(), p);
        }
        this.currentFilePath = filePath;
    }

    public boolean hasUnsavedChanges() {
        return currentFilePath == null;
    }

    public int size() { return products.size(); }
    public boolean isEmpty() { return products.isEmpty(); }
}
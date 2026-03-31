package ui;

import model.*;
import storage.*;
import service.*;
import java.util.*;

public class ConsoleUI {
    private final Warehouse warehouse;
    private final Scanner scanner;
    private final ExpiryMonitorService monitorService;
    private final AnalyticsService analyticsService;

    public ConsoleUI() {
        this.warehouse = Warehouse.getInstance();
        this.scanner = new Scanner(System.in);
        this.monitorService = new ExpiryMonitorService(warehouse);
        this.analyticsService = new AnalyticsService(warehouse);
    }

    public void start() {
        monitorService.start();
        Runtime.getRuntime().addShutdownHook(new Thread(monitorService::stop));

        while (true) {
            printMenu();
            String choice = safeReadLine("Выберите действие: ");

            switch (choice) {
                case "1" -> addProduct();
                case "2" -> removeProduct();
                case "3" -> updateQuantity();
                case "4" -> listAllProducts();
                case "5" -> searchProducts();
                case "6" -> analyticsService.printFullReport();
                case "7" -> saveToFile();
                case "8" -> loadFromFile();
                case "9" -> changeStorageStrategy();
                case "0" -> {
                    monitorService.stop();
                    System.out.println("До свидания!");
                    System.exit(0);
                }
                default -> System.out.println("Неверный выбор. Попробуйте снова.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("Наш склад");
        System.out.println("=".repeat(50));
        System.out.println("1. Добавить товар");
        System.out.println("2. Удалить товар");
        System.out.println("3. Обновить количество");
        System.out.println("4. Список всех товаров");
        System.out.println("5. Поиск товаров");
        System.out.println("6. Аналитика и отчеты");
        System.out.println("7. Сохранить в файл");
        System.out.println("8. Загрузить из файла");
        System.out.println("9. Сменить стратегию хранения");
        System.out.println("0. Выход");
        System.out.println("=".repeat(50));
    }

    private void addProduct() {
        System.out.println("\n- Добавление товара -");
        System.out.println("1. Продовольственный товар");
        System.out.println("2. Электроника");
        String type = safeReadLine("Выберите тип: ");

        String name = safeReadLine("Название: ");
        double price = safeReadDouble("Цена: ");
        int quantity = safeReadInt("Количество: ");

        try {
            if (type.equals("1")) {
                String expiryDate = safeReadLine("Срок годности (ГГГГ-ММ-ДД): ");
                FoodProduct product = new FoodProduct(name, price, quantity, expiryDate);
                warehouse.addProduct(product);
                System.out.println("✓ Продовольственный товар добавлен. ID: " + product.getId().substring(0, 8));
            } else if (type.equals("2")) {
                int warranty = safeReadInt("Гарантия (месяцев): ");
                ElectronicsProduct product = new ElectronicsProduct(name, price, quantity, warranty);
                warehouse.addProduct(product);
                System.out.println("✓ Электроника добавлена. ID: " + product.getId().substring(0, 8));
            } else {
                System.out.println("Неверный тип товара");
            }
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void removeProduct() {
        System.out.println("\n- Удаление товара -");
        String id = safeReadLine("Введите ID товара: ");
        try {
            warehouse.removeProduct(id);
            System.out.println("✓ Товар удален");
        } catch (Exception e) {
            System.out.println("" + e.getMessage());
        }
    }

    private void updateQuantity() {
        System.out.println("\n- Обновление количества -");
        String id = safeReadLine("Введите ID товара: ");
        int newQuantity = safeReadInt("Новое количество: ");
        try {
            warehouse.updateQuantity(id, newQuantity);
            System.out.println("Количество обновлено");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void listAllProducts() {
        List<AbstractProduct> products = warehouse.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("Склад пуст");
            return;
        }
        System.out.println("\n--- Все товары на складе ---");
        products.forEach(System.out::println);
        System.out.printf("\nИтого: %d товаров, общая стоимость: %.2f руб.%n",
                products.size(), warehouse.getTotalValue());
    }

    private void searchProducts() {
        System.out.println("\n- Поиск товаров -");
        System.out.println("1. Поиск по названию");
        System.out.println("2. Поиск по ценовому диапазону");
        System.out.println("3. Просроченные товары");
        System.out.println("4. Товары с истекающим сроком");

        String choice = safeReadLine("Выберите: ");

        switch (choice) {
            case "1" -> {
                String name = safeReadLine("Название (или часть): ");
                warehouse.findProductsByName(name).forEach(System.out::println);
            }
            case "2" -> {
                double min = safeReadDouble("Мин. цена: ");
                double max = safeReadDouble("Макс. цена: ");
                warehouse.findProductsByPriceRange(min, max).forEach(System.out::println);
            }
            case "3" -> {
                warehouse.findExpiredProducts().forEach(System.out::println);
            }
            case "4" -> {
                int days = safeReadInt("Количество дней: ");
                warehouse.findProductsExpiringInDays(days).forEach(System.out::println);
            }
            default -> System.out.println("Неверный выбор");
        }
    }

    private void saveToFile() {
        String path = safeReadLine("Путь к файлу (например, warehouse.csv): ");
        try {
            warehouse.saveToFile(path);
            System.out.println("Данные сохранены в " + path);
        } catch (Exception e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        String path = safeReadLine("Путь к файлу: ");
        try {
            warehouse.loadFromFile(path);
            System.out.println("Загружено " + warehouse.size() + " товаров");
        } catch (Exception e) {
            System.out.println("Ошибка загрузки: " + e.getMessage());
        }
    }

    private void changeStorageStrategy() {
        System.out.println("\n--- Стратегии хранения ---");
        System.out.println("1. CSV (простой текст)");
        System.out.println("2. JSON (требуется Gson библиотека)");
        String choice = safeReadLine("Выберите: ");

        if (choice.equals("1")) {
            warehouse.setStorageStrategy(new CsvStorageStrategy());
            System.out.println("Стратегия: CSV");
        } else if (choice.equals("2")) {
            try {
                warehouse.setStorageStrategy(new JsonStorageStrategy());
                System.out.println("Стратегия: JSON");
            } catch (NoClassDefFoundError e) {
                System.out.println("Библиотека Gson не найдена. Для JSON добавьте зависимость:");
            }
        } else {
            System.out.println("Неверный выбор");
        }
    }

    private String safeReadLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int safeReadInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите целое число");
            }
        }
    }

    private double safeReadDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите число");
            }
        }
    }
}
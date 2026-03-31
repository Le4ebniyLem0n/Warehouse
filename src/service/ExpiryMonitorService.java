package service;

import model.AbstractProduct;
import model.FoodProduct;
import storage.Warehouse;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;


public class ExpiryMonitorService {
    private final Warehouse warehouse;
    private ScheduledExecutorService scheduler;
    private final AtomicBoolean running;

    public ExpiryMonitorService(Warehouse warehouse) {
        this.warehouse = warehouse;
        this.running = new AtomicBoolean(false);
    }

    public void start() {
        if (running.get()) return;

        running.set(true);
        scheduler = Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleAtFixedRate(() -> {
            try {
                checkExpiredProducts();
                checkLowStockProducts();
            } catch (Exception e) {
                System.err.println("Ошибка: " + e.getMessage());
                System.out.print("> ");
            }
        }, 5, 30, TimeUnit.SECONDS);

    }

    private void checkExpiredProducts() {
        List<FoodProduct> expired = warehouse.findExpiredProducts();
        if (!expired.isEmpty()) {
            System.out.println("\nОбнаружены просроченные товары:");
            expired.forEach(p -> System.out.printf("   - %s (просрочен на %d дней)%n",
                    p.getName(), Math.abs(p.getDaysUntilExpiry())));
            System.out.print("> ");
        }

        List<FoodProduct> expiringSoon = warehouse.findProductsExpiringInDays(3);
        if (!expiringSoon.isEmpty()) {
            System.out.println("\nТовары с истекающим сроком годности (≤3 дней):");
            expiringSoon.forEach(p -> System.out.printf("   - %s (осталось %d дней)%n",
                    p.getName(), p.getDaysUntilExpiry()));
            System.out.print("> ");
        }
    }

    private void checkLowStockProducts() {
        List<AbstractProduct> lowStock = warehouse.getAllProducts().stream()
                .filter(p -> p.getQuantity() > 0 && p.getQuantity() <= 5)
                .toList();

        if (!lowStock.isEmpty()) {
            System.out.println("Товары с низким остатком (≤5 шт):");
            lowStock.forEach(p -> System.out.printf("   - %s: %d шт.%n", p.getName(), p.getQuantity()));
            System.out.print("> ");
        }
    }

    public void stop() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
            running.set(false);
            System.out.println("Фоновый мониторинг остановлен");
        }
    }
}

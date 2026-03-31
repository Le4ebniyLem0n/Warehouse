package service;

import model.AbstractProduct;
import model.FoodProduct;
import storage.Warehouse;
import java.util.*;
import java.util.stream.Collectors;

public class AnalyticsService {
    private final Warehouse warehouse;

    public AnalyticsService(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public void printFullReport() {
        List<AbstractProduct> products = warehouse.getAllProducts();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("АНАЛИТИЧЕСКИЙ ОТЧЕТ");
        System.out.println("=".repeat(60));

        System.out.printf("\nОбщая стоимость запасов: %.2f руб.%n", warehouse.getTotalValue());
        System.out.printf("Всего наименований: %d%n", products.size());
        System.out.printf("Всего единиц товара: %d%n",
                products.stream().mapToInt(AbstractProduct::getQuantity).sum());

        System.out.println("\nСтатистика по категориям:");
        warehouse.getProductTypeStatistics().forEach((type, count) ->
                System.out.printf("   %s: %d наименований%n", type, count));

        System.out.println("\nТоп-5 самых дорогих товаров:");
        products.stream()
                .sorted(Comparator.comparingDouble(AbstractProduct::getPrice).reversed())
                .limit(5)
                .forEach(p -> System.out.printf("   %s - %.2f руб. (в наличии: %d)%n",
                        p.getName(), p.getPrice(), p.getQuantity()));

        List<FoodProduct> expired = warehouse.findExpiredProducts();
        if (!expired.isEmpty()) {
            System.out.println("\nПросроченные товары:");
            expired.forEach(p -> System.out.printf("   %s (просрочен на %d дней)%n",
                    p.getName(), Math.abs(p.getDaysUntilExpiry())));
        }

        List<FoodProduct> expiringSoon = warehouse.findProductsExpiringInDays(7);
        if (!expiringSoon.isEmpty()) {
            System.out.println("\nТовары с истекающим сроком (≤7 дней):");
            expiringSoon.forEach(p -> System.out.printf("   %s - осталось %d дней%n",
                    p.getName(), p.getDaysUntilExpiry()));
        }

        System.out.println("\nСредняя цена по категориям:");
        Map<String, Double> avgPriceByType = products.stream()
                .collect(Collectors.groupingBy(
                        p -> p instanceof FoodProduct ? "Продовольственные" : "Электроника",
                        Collectors.averagingDouble(AbstractProduct::getPrice)
                ));
        avgPriceByType.forEach((type, avg) ->
                System.out.printf("   %s: %.2f руб.%n", type, avg));

        System.out.println("\n" + "=".repeat(60));
    }
}
package test.java.com.warehouse;

import model.*;
import storage.Warehouse;
import org.junit.jupiter.api.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class WarehouseTest {
    private Warehouse warehouse;

    @BeforeEach
    void setUp() {
        warehouse = Warehouse.getInstance();
        // Очищаем склад через рефлексию или добавляем метод очистки
        warehouse.getAllProducts().clear();
    }

    @Test
    void testAddAndFindProduct() {
        FoodProduct product = new FoodProduct("Молоко", 89.90, 10, "2026-04-15");
        warehouse.addProduct(product);

        var found = warehouse.findProduct(product.getId());
        assertTrue(found.isPresent());
        assertEquals("Молоко", found.get().getName());
    }

    @Test
    void testUpdateQuantity() {
        ElectronicsProduct product = new ElectronicsProduct("Ноутбук", 50000, 5, 24);
        warehouse.addProduct(product);

        warehouse.updateQuantity(product.getId(), 3);
        var found = warehouse.findProduct(product.getId());
        assertEquals(3, found.get().getQuantity());

        assertThrows(IllegalArgumentException.class,
                () -> warehouse.updateQuantity(product.getId(), -1));
    }

    @Test
    void testFindExpiredProducts() {
        String yesterday = LocalDate.now().minusDays(1).toString();
        String tomorrow = LocalDate.now().plusDays(1).toString();

        FoodProduct expired = new FoodProduct("Просрочка", 100, 5, yesterday);
        FoodProduct fresh = new FoodProduct("Свежий", 100, 5, tomorrow);

        warehouse.addProduct(expired);
        warehouse.addProduct(fresh);

        var expiredList = warehouse.findExpiredProducts();
        assertEquals(1, expiredList.size());
        assertEquals("Просрочка", expiredList.get(0).getName());
    }


    @Test
    void testFindProductsByPriceRange() {
        warehouse.addProduct(new FoodProduct("Дешевый", 10, 1, "2026-05-01"));
        warehouse.addProduct(new FoodProduct("Средний", 50, 1, "2026-05-01"));
        warehouse.addProduct(new FoodProduct("Дорогой", 100, 1, "2026-05-01"));

        var result = warehouse.findProductsByPriceRange(30, 70);
        assertEquals(1, result.size());
        assertEquals("Средний", result.get(0).getName());
    }

    @Test
    void testFoodProductExpiryValidation() {
        String expiredDate = LocalDate.now().minusDays(1).toString();
        String futureDate = LocalDate.now().plusDays(10).toString();

        FoodProduct expired = new FoodProduct("Просрочка", 100, 1, expiredDate);
        FoodProduct fresh = new FoodProduct("Свежий", 100, 1, futureDate);

        assertFalse(expired.isValid());
        assertTrue(fresh.isValid());
    }
}
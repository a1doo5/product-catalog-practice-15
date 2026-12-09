import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {
    private ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService();
    }

    @Test
    void addsProductSuccessfully() {
        service.addProduct(new Product("P1", "Tea", "Food", 150, 10));

        Product found = service.findByCode("P1");
        assertNotNull(found);
        assertEquals("Tea", found.getName());
        assertEquals(1, service.size());
    }

    @Test
    void rejectsDuplicateCode() {
        service.addProduct(new Product("P1", "Tea", "Food", 100, 5));

        assertThrows(IllegalArgumentException.class, () ->
                service.addProduct(new Product("P1", "Milk", "Food", 150, 3)));
        assertEquals("Tea", service.findByCode("P1").getName());
    }

    @Test
    void rejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product("P2", "Bread", "Food", -1, 5));
    }

    @Test
    void rejectsEmptyCodeAndNegativeStock() {
        assertThrows(IllegalArgumentException.class, () -> new Product(" ", "Tea", "Food", 10, 1));
        assertThrows(IllegalArgumentException.class, () -> new Product("P3", "Tea", "Food", 10, -2));
    }

    @Test
    void sortsByPriceDescending() {
        service.addProduct(new Product("P1", "Tea", "Food", 150, 10));
        service.addProduct(new Product("P2", "Phone", "Tech", 90000, 2));
        service.addProduct(new Product("P3", "Milk", "Food", 450, 0));

        List<Product> sorted = service.sortByPriceDesc();
        assertEquals("P2", sorted.get(0).getCode());
        assertEquals("P1", sorted.get(2).getCode());
    }

    @Test
    void calculatesStreamResults() {
        service.addProduct(new Product("P1", "Tea", "Food", 150, 10));
        service.addProduct(new Product("P2", "Milk", "Food", 450, 0));
        service.addProduct(new Product("P3", "Mouse", "Tech", 5000, 2));

        assertEquals(11500, service.totalValue(), 0.001);
        assertEquals(2, service.inStockByPrice().size());

        Map<String, Long> groups = service.countByCategory();
        assertEquals(2L, groups.get("Food"));
        assertEquals(1L, groups.get("Tech"));
    }

    @Test
    void savesAndLoadsCsv(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("products.csv");
        CsvStorage storage = new CsvStorage(file);
        service.addProduct(new Product("P1", "Чай", "Продукты", 150, 10));
        storage.save(service.listAll());

        ProductService loaded = new ProductService();
        assertEquals(1, storage.load(loaded));
        assertEquals("Чай", loaded.findByCode("P1").getName());
    }

    @Test
    void reportsBadCsvLineWithNumber(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("products.csv");
        Files.write(file, List.of("P1;Tea;Food;150;10", "P2;Bad;Food;abc;5"), StandardCharsets.UTF_8);
        CsvStorage storage = new CsvStorage(file);

        assertEquals(1, storage.load(service));
        assertEquals(1, storage.getErrors().size());
        assertTrue(storage.getErrors().get(0).startsWith("Строка 2"));
    }
}

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvStorage {
    private final Path file;
    private final List<String> errors = new ArrayList<>();

    public CsvStorage(Path file) {
        this.file = file;
    }

    public Path getFile() {
        return file;
    }

    public List<String> getErrors() {
        return errors;
    }

    public static Product parseLine(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length != 5) {
            throw new IllegalArgumentException("Ожидается 5 полей: code;name;category;price;stock");
        }

        double price;
        int stock;
        try {
            price = Double.parseDouble(parts[3].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Цена должна быть числом: " + parts[3]);
        }
        try {
            stock = Integer.parseInt(parts[4].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Остаток должен быть целым числом: " + parts[4]);
        }

        return new Product(parts[0], parts[1], parts[2], price, stock);
    }

    public static String toLine(Product p) {
        return p.getCode() + ";" + p.getName() + ";" + p.getCategory() + ";"
                + p.getPrice() + ";" + p.getStock();
    }

    public void save(List<Product> products) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Product p : products) {
            lines.add(toLine(p));
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    public int load(ProductService service) throws IOException {
        errors.clear();
        if (!Files.exists(file)) {
            return 0;
        }

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        int loaded = 0;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) {
                continue;
            }
            try {
                service.addProduct(parseLine(line));
                loaded++;
            } catch (IllegalArgumentException e) {
                errors.add("Строка " + (i + 1) + ": " + e.getMessage());
            }
        }
        return loaded;
    }
}

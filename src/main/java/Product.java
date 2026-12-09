public class Product {
    private final String code;
    private String name;
    private String category;
    private double price;
    private int stock;

    public Product(String code, String name, String category, double price, int stock) {
        this.code = checkText(code, "Код товара");
        setName(name);
        setCategory(category);
        setPrice(price);
        setStock(stock);
    }

    private static String checkText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " не может быть пустым");
        }
        if (value.contains(";") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException(field + " не должен содержать ';' или перенос строки");
        }
        return value.trim();
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public void setName(String name) {
        this.name = checkText(name, "Название");
    }

    public void setCategory(String category) {
        this.category = checkText(category, "Категория");
    }

    public void setPrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Цена должна быть числом не меньше 0");
        }
        this.price = price;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Остаток не может быть отрицательным");
        }
        this.stock = stock;
    }

    @Override
    public String toString() {
        return String.format("%-6s %-15s %-12s %10.2f %5d", code, name, category, price, stock);
    }
}

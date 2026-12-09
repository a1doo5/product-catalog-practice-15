import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class ProductService {
    private final Map<String, Product> byCode = new HashMap<>();

    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Товар не может быть null");
        }
        if (byCode.containsKey(product.getCode())) {
            throw new IllegalArgumentException("Товар с кодом " + product.getCode() + " уже существует");
        }
        byCode.put(product.getCode(), product);
    }

    public Product findByCode(String code) {
        if (code == null) {
            return null;
        }
        return byCode.get(code.trim());
    }

    public List<Product> listAll() {
        return new ArrayList<>(byCode.values());
    }

    public int size() {
        return byCode.size();
    }

    public void clear() {
        byCode.clear();
    }

    public List<Product> sortByPriceDesc() {
        Comparator<Product> byPrice = Comparator.comparingDouble(Product::getPrice).reversed();
        List<Product> list = listAll();
        list.sort(byPrice.thenComparing(Product::getName));
        return list;
    }

    public List<Product> sortByName() {
        List<Product> list = listAll();
        list.sort(Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    public List<Product> inStockByPrice() {
        return byCode.values().stream()
                .filter(p -> p.getStock() > 0)
                .sorted(Comparator.comparingDouble(Product::getPrice))
                .collect(Collectors.toList());
    }

    public double totalValue() {
        return byCode.values().stream()
                .mapToDouble(p -> p.getPrice() * p.getStock())
                .sum();
    }

    public Map<String, Long> countByCategory() {
        return byCode.values().stream()
                .collect(Collectors.groupingBy(Product::getCategory, TreeMap::new, Collectors.counting()));
    }
}

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final ProductService service = new ProductService();
    private static final CsvStorage storage = new CsvStorage(Path.of("products.csv"));

    public static void main(String[] args) {
        loadFromFile();

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Выберите пункт: ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addProduct(scanner);
                    break;
                case "2":
                    findProduct(scanner);
                    break;
                case "3":
                    printList("Все товары", service.listAll());
                    break;
                case "4":
                    printList("По цене (убывание)", service.sortByPriceDesc());
                    break;
                case "5":
                    printList("По названию", service.sortByName());
                    break;
                case "6":
                    printList("В наличии (по цене)", service.inStockByPrice());
                    break;
                case "7":
                    System.out.printf("Общая стоимость остатков: %.2f%n", service.totalValue());
                    break;
                case "8":
                    printCategories();
                    break;
                case "9":
                    saveToFile();
                    break;
                case "10":
                    service.clear();
                    loadFromFile();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Нет такого пункта меню, введите число от 0 до 10");
            }
        }

        scanner.close();
        System.out.println("Программа завершена");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("===== КАТАЛОГ ТОВАРОВ =====");
        System.out.println("1. Добавить товар");
        System.out.println("2. Найти товар по коду");
        System.out.println("3. Показать все товары");
        System.out.println("4. Сортировка по цене (убывание)");
        System.out.println("5. Сортировка по названию");
        System.out.println("6. Товары в наличии");
        System.out.println("7. Общая стоимость остатков");
        System.out.println("8. Количество товаров по категориям");
        System.out.println("9. Сохранить в products.csv");
        System.out.println("10. Загрузить из products.csv");
        System.out.println("0. Выход");
    }

    private static void addProduct(Scanner scanner) {
        System.out.print("Введите товар (code;name;category;price;stock): ");
        String line = scanner.nextLine();
        try {
            Product product = CsvStorage.parseLine(line);
            service.addProduct(product);
            System.out.println("Товар добавлен: " + product.getCode());
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private static void findProduct(Scanner scanner) {
        System.out.print("Введите код: ");
        Product product = service.findByCode(scanner.nextLine());
        if (product == null) {
            System.out.println("Товар не найден");
        } else {
            printHeader();
            System.out.println(product);
        }
    }

    private static void printHeader() {
        System.out.printf("%-6s %-15s %-12s %10s %5s%n", "Код", "Название", "Категория", "Цена", "Кол.");
    }

    private static void printList(String title, List<Product> products) {
        System.out.println(title + ":");
        if (products.isEmpty()) {
            System.out.println("Список пуст");
            return;
        }
        printHeader();
        for (Product p : products) {
            System.out.println(p);
        }
    }

    private static void printCategories() {
        Map<String, Long> counts = service.countByCategory();
        if (counts.isEmpty()) {
            System.out.println("Список пуст");
            return;
        }
        for (Map.Entry<String, Long> entry : counts.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
    }

    private static void saveToFile() {
        try {
            storage.save(service.listAll());
            System.out.println("Сохранено товаров: " + service.size() + " в " + storage.getFile());
        } catch (IOException e) {
            System.out.println("Не удалось сохранить файл: " + e.getMessage());
        }
    }

    private static void loadFromFile() {
        try {
            int count = storage.load(service);
            System.out.println("Загружено товаров из " + storage.getFile() + ": " + count);
            for (String error : storage.getErrors()) {
                System.out.println("Ошибка при загрузке. " + error);
            }
        } catch (IOException e) {
            System.out.println("Не удалось прочитать файл: " + e.getMessage());
        }
    }
}

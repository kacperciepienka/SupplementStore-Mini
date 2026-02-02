package pl.kacper;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Method;
import java.util.*;

@Getter
public class StoreService {
    private Map<String, Product> inventory = new HashMap<>();
    private List<Order> orders = new ArrayList<>();
    private Map<String, Customer> customerAccounts = new HashMap<>();

    // METHODS FOR Warehouse //Admin can use this method
    // Method1
    public void addProduct(Product product) {
        if (product.getPrice() <= 0 || product.getStock() < 0 || product.getCategory() == null) {
            throw new IncorrectProductException("Podano złe dane\n");
        }

        Product existing = inventory.get(product.getName());
        if (existing == null) {                              // If we don't have product in our store
            inventory.put(product.getName(), product);
        } else {                                             // If we have product in our store
            inventory.get(existing.getName()).setStock(existing.getStock() + product.getStock());
        }
    }

    // Method 2
    public void deliveryToWarehouse(Map<String, Product> delivery) {
        delivery.forEach((name, product) -> {
            if (product.getPrice() <= 0 || product.getStock() < 0 || product.getCategory() == null) {
                throw new IncorrectProductException("Podano złe dane\n");
            }

            Product existing = inventory.get(name);
            if (existing == null) {
                inventory.put(name, product);
            } else {
                inventory.get(existing.getName()).setStock(existing.getStock() + product.getStock());
            }
        });
    }

    // Method 3
    public void setNewPrice(String productName, double price) {
        if (inventory.isEmpty()) {
            throw new ProductNotFoundException("Nie znaleziono żadnego produktu w twoim magazynie!\n");
        }

        if (inventory.get(productName) == null) {
            throw new ProductNotFoundException("Nie udało się odnaleźć takiego produktu\n");
        }

        if (price <= 0) {
            throw new IncorrectPriceException("Podana cena jest za niska!\n");
        }

        inventory.get(productName).setPrice(price);
    }

    // Method 4
    public void removeProductFromWarehouse(String productName) {
        if (inventory.isEmpty()) {
            throw new ProductNotFoundException("Nie znaleziono żadnego produktu w twoim magazynie!\n");
        }

        if (inventory.get(productName) == null) {
            throw new ProductNotFoundException("Nie produktu o tej nazwie w twoim magazynie!\n");
        }

        inventory.remove(productName);
    }

    // Method 5
    public void removeAllProductsFromWarehouse() {
        inventory.clear();
    }

    // Method 6
    public void setNewCategory(String productName, String newCategory) {
        if (inventory.isEmpty()) {
            throw new ProductNotFoundException("Nie znaleziono żadnego produktu w twoim magazynie!\n");
        }

        if (inventory.get(productName) == null) {
            throw new ProductNotFoundException("Nie produktu o tej nazwie w twoim magazynie!\n");
        }

        inventory.get(productName).setCategory(newCategory);
    }

    // Method 7
    public List<Product> findProductsByCategory(String category) {
        if (inventory.isEmpty()) {
            throw new ProductNotFoundException("Nie znaleziono żadnego produktu w twoim magazynie!\n");
        }

        List<Product> productsByCategory = inventory.values().stream()
                .filter(product -> product.getCategory().equalsIgnoreCase(category))
                .toList();

        if (productsByCategory.isEmpty()) {
            throw new CantFindThisCategoryException("W twoim magazynie nie ma kategorii " + category + ".\n");
        }

        return productsByCategory;
    }

    // Method 8
    public double getTotalWarehouseValue() {
        if (inventory.isEmpty()) {
            throw new ProductNotFoundException("Nie znaleziono żadnego produktu w twoim magazynie!\n");
        }

        return this.inventory.values().stream()
                .mapToDouble(product -> product.getPrice() * product.getStock()).sum();

    }


    // METHODS FOR Shop //Customer can use this methods
    // Method 9
    public void placeOrder(String productName, String customerLogin, int quantity, boolean isPaid) {
        if (this.inventory.isEmpty()) {
            throw new ProductNotFoundException("Przepraszamy! Magazyn jest pusty");
        }

        if (this.inventory.get(productName) == null) {
            throw new ProductNotFoundException("Przepraszamy! Nie mamy takiego produktu");
        }

        if (this.customerAccounts.isEmpty() || this.customerAccounts.get(customerLogin) == null) {
            throw new LoginNotFoundException("Podany login nie istnieje w bazie");
        }

        Product toBuy = this.inventory.get(productName);
        if (toBuy.getStock() < quantity) {
            throw new InsufficientQuantityInStockException("Na magazynie nie ma tyle " + toBuy.getName() + ".");
        }

        Map<Product, Integer> map = new HashMap<>();
        map.put(toBuy, quantity);

        // Adding order to orders
        Order order = new Order(customerLogin, map, isPaid);
        this.orders.add(order);

        // Subtracting product quantity from the warehouse
        toBuy.setStock(toBuy.getStock() - quantity);
    }

    // Method 10
    public Product findProductByName(String productName) {
        if (this.inventory.isEmpty()) {
            throw new ProductNotFoundException("Przepraszamy! Magazyn jest pusty");
        }

        if (this.inventory.get(productName) == null) {
            throw new ProductNotFoundException("Przepraszamy! Nie mamy takiego produktu");
        }

        return this.inventory.get(productName);
    }

    // Method 11
    public Product getCheapestProductInCategory(String category) {
        if (this.inventory.isEmpty()) {
            throw new ProductNotFoundException("Przepraszamy! Magazyn jest pusty");
        }

        return this.inventory.values().stream()
                .filter(product -> product.getCategory().equalsIgnoreCase(category))
                .min(Comparator.comparingDouble(Product::getPrice))
                .orElseThrow(() -> new CantFindThisCategoryException("W magazynie nie ma klasy o kategorii: " + category));
    }

    // Method 12
    public List<Product> searchProductsByPriceRange(double budget) {
        if (this.inventory.isEmpty()) {
            throw new ProductNotFoundException("Przepraszamy! Magazyn jest pusty");
        }

        if (budget <= 0) {
            throw new PurchaseException("Twój budżet musi być większy niż 0.00 zł");
        }

        List<Product> listOfProductsCustomerCanBuyInBudget = inventory.values().stream()
                .filter(product -> product.getPrice() <= budget)
                .toList();

        if (listOfProductsCustomerCanBuyInBudget.isEmpty()) {
            throw new ProductNotFoundException("W magazynie nie ma żadnego produktu w budżecie: " + budget + "PLN");
        }

        return listOfProductsCustomerCanBuyInBudget;
    }

    // Method 13
    public void payForOrder(int orderId) {
        if (this.orders.isEmpty()) {
            throw new EmptyOrdersException("W bazie nie ma żadnego zamówienia");
        }

        Order order = this.orders.stream()
                .filter(o -> o.getOrderId() == orderId)
                .findFirst()
                .orElseThrow(() -> new CantFindOrderException("W bazie nie ma zamówienia z numerem: " + orderId));

        order.setPaid(true);
    }

    // Method 14
    public void addCustomerAccount(String login, String name, String sureName, String password) {
        if (customerAccounts.containsKey(login)) {
            throw new CantUseThisLoginException("Użytkownik o podanym loginie już istnieje");
        }

        this.customerAccounts.put(login, new Customer(login, name, sureName, password));
    }

    // Method 15
    public void customerLoginToWarehouse(String login, String password) {
        if (!this.customerAccounts.containsKey(login)){
            throw new LoginNotFoundException("Podano błędny login\n");
        }

        Customer toLogin = this.customerAccounts.get(login);
        if (login.equals(toLogin.getLogin())) {
            if (password.equals(toLogin.getPassword())) {
                System.out.println("Udało się zalogować!\n");
            }else {
                throw new PasswordException("Wprowadzono błędne hasło\n");
            }
        }else {
            throw new LoginNotFoundException("Podano błędny login\n");
        }
    }

    // METHODS FOR Everyone //Customer and Admin can use this methods
    //Method 16
    public void showAllWarehouse() {
        if (inventory.isEmpty()) {
            throw new ProductNotFoundException("Magazyn jest pusty!\n");
        }

        this.inventory.values().forEach(System.out::println);
    }

    // METHODS FOR Admin
    // Method 17
    public void addAdminToBase() {
        this.customerAccounts.put("Admin", new Customer("Admin", "Admin", "Admin", "Admin123!"));
    }

    public void adminLoginToWarehouse(String login, String password) {
        if (!this.customerAccounts.containsKey(login)){
            throw new LoginNotFoundException("Podanego loginu nie ma w bazie\n");
        }

        if (login.equals(this.customerAccounts.get(login).getLogin())) {
            if (password.equals(this.customerAccounts.get(login).getPassword())) {
                System.out.println("Udało się zalogować do magazynu\n");
            }else {
                throw new PasswordException("Wprowadzono błędne hasło\n");
            }
        }else {
            throw new LoginNotFoundException("Nie ma w bazie loginu: " + login + "\n");
        }
    }
}

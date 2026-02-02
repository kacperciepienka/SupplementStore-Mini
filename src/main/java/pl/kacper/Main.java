package pl.kacper;

import lombok.extern.slf4j.Slf4j;

import java.util.*;

@Slf4j
public class Main {
    public static void main(String[] args) {
        StoreService storeService = new StoreService();
        // Adding admin account to warehouse
        storeService.addAdminToBase();
        System.out.println("=== Suplement Store Mini v1.0-SNAPSHOT ===");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                try {
                    // Choosing account
                    System.out.println("Wybierz rodzaj konta:");
                    System.out.println("1 - Klient");
                    System.out.println("2 - Administrator");
                    System.out.println("0 - Wyjście");

                    System.out.print("Wybór: ");
                    int accType = scanner.nextInt();
                    scanner.nextLine();

                    // Checking choice
                    try {
                        if (accType < 0 || accType > 2) {
                            throw new IllegalArgumentException("Podano liczbę wykraczającą poza zakres\n");
                        }
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }

                    if (accType == 0) {
                        break;
                    }
                    // Admin Login
                    try {
                        if (accType == 1) {
                            System.out.println("1 - Rejestracja do nowego konta");
                            System.out.println("2 - Logowanie do istniejącego konta");
                            System.out.print("Wybór: ");
                            int customerLoginOptions = scanner.nextInt();
                            scanner.nextLine();
                            System.out.println();

                            try {
                                if (customerLoginOptions < 1 || customerLoginOptions > 2) {
                                    throw new IllegalArgumentException("Podano liczbę wykraczającą poza zakres\n");
                                }
                            } catch (IllegalArgumentException e) {
                                System.out.println(e.getMessage());
                            }

                            try {
                                try {
                                    if (customerLoginOptions == 1) {
                                        System.out.print("Podaj Login: ");
                                        String newAccCustomerLogin = scanner.nextLine();
                                        System.out.print("Podaj Imię: ");
                                        String newAccCustomerName = scanner.nextLine();
                                        System.out.print("Podaj Nazwisko: ");
                                        String newAccCustomerSurname = scanner.nextLine();
                                        System.out.print("Podaj Hasło (min 8 znaków): ");
                                        String newAccCustomerPassword = scanner.nextLine();

                                        storeService.addCustomerAccount(newAccCustomerLogin, newAccCustomerName, newAccCustomerSurname, newAccCustomerPassword);
                                        System.out.println("Witamy!" + newAccCustomerLogin);
                                    }
                                } catch (CantUseThisLoginException | PasswordException e) {
                                    System.out.println(e.getMessage());
                                }


                                System.out.println("\nZaloguj się");
                                System.out.print("Podaj login: ");
                                String oldAccCustomerLogin = scanner.nextLine();
                                System.out.print("Podaj hasło: ");
                                String oldAccCustomerPassword = scanner.nextLine();

                                storeService.customerLoginToWarehouse(oldAccCustomerLogin, oldAccCustomerPassword);
                                System.out.println("Witaj " + storeService.getCustomerAccounts().get(oldAccCustomerLogin).getName() + "!\n");
                                while (true) {
                                    try {
                                        // Customer Menu
                                        System.out.println("===== MENU ====");
                                        System.out.println("1 - Wyświetl zawartość magazynu");
                                        System.out.println("2 - Złóż zamówienie na produkt");
                                        System.out.println("3 - Znajdź produkt po nazwie");
                                        System.out.println("4 - Znajdź najtańszy produkt z kategorii");
                                        System.out.println("5 - Znajdź produkty w podanym budżecie");
                                        System.out.println("0 - Wyjdź");

                                        // Choosing option
                                        System.out.print("\nWybierz operację: ");
                                        int customerMenuOperation = scanner.nextInt();
                                        scanner.nextLine();

                                        try {
                                            if (customerMenuOperation < 0 || customerMenuOperation > 6) {
                                                throw new IllegalArgumentException("liczbę wykraczającą poza zakres\n");
                                            }
                                        } catch (IllegalArgumentException e) {
                                            System.out.println(e.getMessage());
                                        }

                                        if (customerMenuOperation == 0) {
                                            break;
                                        }

                                        switch (customerMenuOperation) {
                                            case 1:
                                                try {
                                                    storeService.showAllWarehouse();
                                                    System.out.println();
                                                    break;
                                                } catch (ProductNotFoundException e) {
                                                    System.out.println(e.getMessage());
                                                }
                                                break;

                                            case 2:
                                                try {
                                                    System.out.print("Podaj nazwę produktu który chcesz kupić: ");
                                                    String nameOfProductToBuy = scanner.nextLine();
                                                    System.out.print("Podaj ilość, którą chcesz kupić");
                                                    int quantityOfProductToBuy = scanner.nextInt();
                                                    scanner.nextLine();
                                                    System.out.print("Czy chcesz opłacić zamówienie? (T/N)");
                                                    String isPaidProductToBuyString = scanner.nextLine().toUpperCase();
                                                    boolean isPaidProductToBuyBoolean = true;

                                                    while (!isPaidProductToBuyString.equals("T") && !isPaidProductToBuyString.equals("N")) {
                                                        System.out.println("Wprowadzono błędne dane\nSpróbuj ponownie\n");
                                                        System.out.print("Czy na pewno chcesz usunąć wszytko z magazynu?: (T/N): ");
                                                        isPaidProductToBuyString = scanner.nextLine().toUpperCase();
                                                    }

                                                    if (isPaidProductToBuyString.equals("N")) {
                                                        isPaidProductToBuyBoolean = false;
                                                    }

                                                    storeService.placeOrder(nameOfProductToBuy, oldAccCustomerLogin, quantityOfProductToBuy, isPaidProductToBuyBoolean);
                                                    System.out.println("Twoje zamówienie otrzymało numer: " + storeService.getOrders().getLast().getOrderId());
                                                    System.out.println(isPaidProductToBuyBoolean ? "Niedługo dostaniesz potwierdzenie nadania" : "Po opłacie zamówienia otrzymasz potwierdzenie nadania");

                                                    break;
                                                } catch (ProductNotFoundException |
                                                         InsufficientQuantityInStockException |
                                                         InputMismatchException e) {
                                                    System.out.println(e.getMessage());
                                                }
                                                break;

                                            case 3:
                                                try {
                                                    System.out.print("Podaj nazwę produktu, którego szukasz: ");
                                                    String findProductName = scanner.nextLine();

                                                    Product findProduct = storeService.findProductByName(findProductName);
                                                    System.out.println(findProduct);
                                                    break;
                                                } catch (ProductNotFoundException e) {
                                                    System.out.println(e.getMessage());
                                                }
                                                break;

                                            case 4:
                                                try {
                                                    System.out.print("Podaj kategorie: ");
                                                    String categoryToFind = scanner.nextLine();

                                                    Product cheapestProduct = storeService.getCheapestProductInCategory(categoryToFind);
                                                    System.out.println("To najtańszy produkt z tej kategorii");
                                                    System.out.println(cheapestProduct);
                                                    break;

                                                } catch (ProductNotFoundException | CantFindThisCategoryException e) {
                                                    System.out.println(e.getMessage());
                                                }
                                                break;

                                            case 5:
                                                try {
                                                    System.out.println("Podaj budżet (PLN): ");
                                                    double budget = scanner.nextDouble();
                                                    scanner.nextLine();


                                                    List<Product> productList = storeService.searchProductsByPriceRange(budget);
                                                    System.out.println("W podanym budżecie znajduje się " + productList.size() + " produktów");
                                                    productList.forEach(System.out::println);

                                                } catch (ProductNotFoundException | PurchaseException e) {
                                                    System.out.println(e.getMessage());
                                                }
                                                break;
                                        }

                                    } catch (CantUseThisLoginException | PasswordException e) {
                                        System.out.println(e.getMessage());
                                    }
                                }

                            } catch (CantUseThisLoginException | PasswordException e) {
                                System.out.println(e.getMessage());
                            }

                        }
                        if (accType == 2) {
                            try {
                                System.out.println("\nZaloguj się");
                                System.out.print("Podaj login: ");
                                String adminLogin = scanner.nextLine();
                                System.out.print("Podaj hasło: ");
                                String adminPassword = scanner.nextLine();

                                storeService.adminLoginToWarehouse(adminLogin, adminPassword);

                                while (true) {
                                    try {
                                        // Admin Menu
                                        System.out.println("===== MENU ====");
                                        System.out.println("1 - Wyświetl zawartość magazynu");
                                        System.out.println("2 - Dodaj produkt do magazynu");
                                        System.out.println("3 - Dodaj wiele produktów do magazynu");
                                        System.out.println("4 - Zmień cenę produktu");
                                        System.out.println("5 - Zmień kategorię produktu");
                                        System.out.println("6 - Znajdź produkty po kategorii");
                                        System.out.println("7 - Zobacz łączną wartość magazynu");
                                        System.out.println("8 - Usuń produkt z magazynu");
                                        System.out.println("9 - Usuń wszystkie produkty z magazynu");
                                        System.out.println("0 - Wyjdź");

                                        // Choosing option
                                        System.out.print("\nWybierz operację: ");
                                        int adminMenuOperation = scanner.nextInt();
                                        scanner.nextLine();

                                        if (adminMenuOperation < 0 || adminMenuOperation > 9) {
                                            throw new IllegalArgumentException("Podano liczbę wykraczającą poza zakres\n");
                                        }

                                        if (adminMenuOperation == 0) {
                                            System.out.println("Wyjście...\n");
                                            break;
                                        }

                                        switch (adminMenuOperation) {
                                            case 1:
                                                try {
                                                    storeService.showAllWarehouse();
                                                    System.out.println();
                                                    break;
                                                } catch (ProductNotFoundException e) {
                                                    System.out.println(e.getMessage());
                                                }
                                                break;

                                            case 2:
                                                try {
                                                    System.out.print("Podaj nazwę produktu: ");
                                                    String addProductName = scanner.nextLine();
                                                    System.out.print("Podaj cene produktu(x,xx PLN): ");
                                                    double addProductPrice = scanner.nextDouble();
                                                    scanner.nextLine();
                                                    System.out.print("Podaj ilość produktu: ");
                                                    int addProductStock = scanner.nextInt();
                                                    scanner.nextLine();
                                                    System.out.print("Podaj kategorie produktu: ");
                                                    String addProductCategory = scanner.nextLine();

                                                    Product newProduct = Product.builder()
                                                            .name(addProductName)
                                                            .price(addProductPrice)
                                                            .stock(addProductStock)
                                                            .category(addProductCategory)
                                                            .build();
                                                    storeService.addProduct(newProduct);
                                                    System.out.println("Dodano " + addProductName + " do magazynu!\n");
                                                    break;
                                                } catch (InputMismatchException | IncorrectProductException e) {
                                                    System.out.println(e.getMessage());
                                                }
                                                break;

                                            case 3:
                                                try {
                                                    Map<String, Product> delivery = new HashMap<>();

                                                    System.out.print("Ile produktów chcesz dodać?: ");
                                                    int amoundOfProduct = scanner.nextInt();
                                                    scanner.nextLine();

                                                    for (int i = 0; i < amoundOfProduct; i++) {
                                                        System.out.print("Podaj nazwę produktu: ");
                                                        String addProductName = scanner.nextLine();
                                                        System.out.print("Podaj cene produktu(x,xx PLN): ");
                                                        double addProductPrice = scanner.nextDouble();
                                                        scanner.nextLine();
                                                        System.out.print("Podaj ilość produktu: ");
                                                        int addProductStock = scanner.nextInt();
                                                        scanner.nextLine();
                                                        System.out.print("Podaj kategorie produktu: ");
                                                        String addProductCategory = scanner.nextLine();

                                                        System.out.println();

                                                        Product newProduct = Product.builder()
                                                                .name(addProductName)
                                                                .price(addProductPrice)
                                                                .stock(addProductStock)
                                                                .category(addProductCategory)
                                                                .build();
                                                        delivery.put(newProduct.getName(), newProduct);
                                                    }

                                                    storeService.deliveryToWarehouse(delivery);
                                                    System.out.println("Dodano " + amoundOfProduct + " produktów do magazynu!\n");
                                                    break;
                                                } catch (InputMismatchException | IncorrectProductException e) {
                                                    System.out.println(e.getMessage());
                                                }
                                                break;

                                            case 4:
                                                try {
                                                    System.out.print("Podaj nazwę produktu którego cenę chcesz zmienić: ");
                                                    String nameOfProductToChangePrice = scanner.nextLine();
                                                    System.out.print("Podaj nową cenę produktu: ");
                                                    double newPriceOfProduct = scanner.nextDouble();
                                                    scanner.nextLine();

                                                    storeService.setNewPrice(nameOfProductToChangePrice, newPriceOfProduct);
                                                    System.out.println("Nowa cena produktu: " + nameOfProductToChangePrice + " wynosi: " + newPriceOfProduct + " PLN.\n");
                                                    break;
                                                } catch (ProductNotFoundException | IncorrectPriceException e) {
                                                    System.out.println(e.getMessage());
                                                }
                                                break;

                                            case 5:
                                                try {
                                                    System.out.print("Podaj nazwę produktu którego kategorię chcesz zmienić: ");
                                                    String nameOfProductToChangeCategory = scanner.nextLine();
                                                    System.out.print("Podaj nową cenę produktu: ");
                                                    String newCategoryOfProduct = scanner.nextLine();

                                                    storeService.setNewCategory(nameOfProductToChangeCategory, newCategoryOfProduct);
                                                    System.out.println("Nowa kategoria produktu: " + nameOfProductToChangeCategory + " to: " + newCategoryOfProduct + "\n");
                                                    break;
                                                } catch (ProductNotFoundException e) {
                                                    System.out.println(e.getMessage());
                                                }
                                                break;

                                            case 6:
                                                try {
                                                    System.out.print("Podaj kategorię z której chcesz sprawdzić produkty: ");
                                                    String showAllProductsFromCategory = scanner.nextLine();

                                                    List<Product> productsFromCategory = storeService.findProductsByCategory(showAllProductsFromCategory);
                                                    System.out.println("Produkty z kategorii: " + showAllProductsFromCategory);
                                                    productsFromCategory.forEach(System.out::println);
                                                    System.out.println();
                                                    break;
                                                } catch (ProductNotFoundException | CantFindThisCategoryException e) {
                                                    System.out.println(e.getMessage());
                                                }
                                                break;

                                            case 7:
                                                try {
                                                    System.out.printf("Łączna wartość magazynu to: %.2f PLN\n\n", storeService.getTotalWarehouseValue());
                                                    break;
                                                } catch (ProductNotFoundException e) {
                                                    System.out.println(e.getMessage());
                                                }
                                                break;

                                            case 8:
                                                try {
                                                    System.out.print("Podaj nazwę produktu który chcesz usunąć: ");
                                                    String nameOfProductToRemove = scanner.nextLine();

                                                    storeService.removeProductFromWarehouse(nameOfProductToRemove);
                                                    System.out.println("Produkt: " + nameOfProductToRemove + " został usunięty\n");
                                                } catch (ProductNotFoundException e) {
                                                    System.out.println(e.getMessage());
                                                }
                                                break;

                                            case 9:
                                                System.out.print("Czy na pewno chcesz usunąć wszytko z magazynu?: (T/N): ");
                                                String secureBeforeAccident = scanner.nextLine().toUpperCase();

                                                while (!secureBeforeAccident.equals("T") && !secureBeforeAccident.equals("N")) {
                                                    System.out.println("Wprowadzono błędne dane\nSpróbuj ponownie\n");
                                                    System.out.print("Czy na pewno chcesz usunąć wszytko z magazynu?: (T/N): ");
                                                    secureBeforeAccident = scanner.nextLine().toUpperCase();
                                                }

                                                if (secureBeforeAccident.equals("N")) {
                                                    System.out.println("Powrót\n");
                                                    break;
                                                }

                                                storeService.removeAllProductsFromWarehouse();
                                                System.out.println("Twój magazyn jest teraz pusty!\n");
                                                break;
                                        }

                                    } catch (InputMismatchException e) {
                                        System.out.println("Błąd w tym miejscu podaj liczbę\n");
                                        scanner.nextLine();
                                    } catch (IllegalArgumentException e) {
                                        System.out.println(e.getMessage());
                                    }
                                }
                            } catch (NullPointerException | PasswordException | LoginNotFoundException e) {
                                System.out.println(e.getMessage());
                            }
                        }
                    } catch (NullPointerException | PasswordException | LoginNotFoundException e) {
                        System.out.println(e.getMessage());
                    }
                } catch (InputMismatchException e) {
                    System.out.println("Błąd w tym miejscu podaj liczbę\n");
                    scanner.nextLine();
                }
            }
        } catch (NullPointerException e) {
            System.out.println("Błąd\n");
        }
    }
}
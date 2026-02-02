import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import pl.kacper.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
public class StoreServiceTest {

    StoreService storeService;

    @BeforeAll
    static void start() {
        log.info("Rozpoczynanie Testów");
    }

    @AfterAll
    static void end() {
        log.info("Koniec Testów");
    }

    @BeforeEach
    void startSingleTest() {
        log.info("Start Testu");
    }

    @BeforeEach
    void endSingleTest() {
        log.info("Koniec Testu");
    }


    // Group for Warehouse
    @DisplayName("Testy dla metod moderatora magazynu")
    @Nested
    class warehouseMethods {
        @BeforeEach
        void setUp() {
            storeService = new StoreService();
        }


        // TEST 1
        @DisplayName("Test: Dodawanie produktu do magazynu")
        @ParameterizedTest
        @CsvSource({
                "Kreatyna, 50.60, 50, Suplementy",
                "Białko Czekolada, 70.00, 30, Białko",
                "Omega-3, 30.30, 100, Suplementy",
                "Omega-3, 25.35, 0, Suplementy"
        })
        void shouldAddNewProduct(String name, double price, int stock, String category) {
            assertAll("Test",
                    () -> assertDoesNotThrow(() ->
                            storeService.addProduct(new Product(name, price, stock, category))),
                    () -> assertEquals(1, storeService.getInventory().size()),
                    () -> assertEquals(name, storeService.getInventory().get(name).getName()),
                    () -> assertEquals(price, storeService.getInventory().get(name).getPrice()),
                    () -> assertEquals(stock, storeService.getInventory().get(name).getStock()),
                    () -> assertEquals(category, storeService.getInventory().get(name).getCategory()));
        }

        // TEST 2
        @DisplayName("Test: Dodawanie dwóch identycznych produktów")
        @Test
        void shouldAddQuantity() {
            Product p1 = Product.builder()
                    .name("Kreatyna")
                    .price(50.00)
                    .stock(50)
                    .category("Suplementy")
                    .build();
            Product p2 = Product.builder()
                    .name("Kreatyna")
                    .price(50.00)
                    .stock(20)
                    .category("Suplementy")
                    .build();

            storeService.addProduct(p1);
            storeService.addProduct(p2);

            assertEquals(70, storeService.getInventory().get("Kreatyna").getStock());
        }

        // Test 3
        @DisplayName("Test: Usunięcie jednego lub kilku produktów z magazynu")
        @Test
        void shouldRemoveOneItemFromWarehouse() {
            // For single item remove
            storeService.addProduct(Product.builder()
                    .name("Kreatyna")
                    .price(46.99)
                    .stock(48)
                    .category("Suplementy")
                    .build());

            assertEquals(1, storeService.getInventory().size());
            storeService.removeProductFromWarehouse("Kreatyna");
            assertEquals(0, storeService.getInventory().size());


            // For multiple items remove
            storeService.addProduct(Product.builder()
                    .name("Kreatyna")
                    .price(46.99)
                    .stock(48)
                    .category("Suplementy")
                    .build());
            storeService.addProduct(Product.builder()
                    .name("Magnez")
                    .price(16.59)
                    .stock(12)
                    .category("Suplementy")
                    .build());

            assertEquals(2, storeService.getInventory().size());
            storeService.removeAllProductsFromWarehouse();
            assertEquals(0, storeService.getInventory().size());

        }

        // Test 4
        @DisplayName("Test: Zmiana ceny produktu")
        @Test
        void shouldChangePrice() {
            storeService.addProduct(Product.builder()
                    .name("Kreatyna")
                    .price(46.99)
                    .stock(48)
                    .category("Suplementy")
                    .build());

            // Before
            assertEquals(46.99, storeService.getInventory().get("Kreatyna").getPrice());

            storeService.setNewPrice("Kreatyna", 50.00);
            // After
            assertEquals(50.00, storeService.getInventory().get("Kreatyna").getPrice());
        }

        // Test 4
        @DisplayName("Test: Łączna wartość magazynu + dostawa do magazynu")
        @Test
        void shouldCalculateTotalWarehouseValueAndMakeDelivery() {
            Product p1 = Product.builder().name("Białko Wanilia").price(78.00).stock(10).category("Białka").build();
            Product p2 = Product.builder().name("Kreatyna").price(38.00).stock(10).category("Suplementy").build();
            Product p3 = Product.builder().name("Izotonik").price(8.00).stock(10).category("Żywność").build();

            storeService.deliveryToWarehouse(Map.of(
                    p1.getName(), p1,
                    p2.getName(), p2,
                    p3.getName(), p3
            ));

            assertAll("Test",
                    () -> assertEquals(3, storeService.getInventory().size()),
                    () -> assertEquals(1240, storeService.getTotalWarehouseValue())
            );

        }

    }

    // Group for Client
    @DisplayName("Testy dla metod klienta")
    @Nested
    class ClientMethods {

        @BeforeEach
        void setUp() {
            storeService = new StoreService();
        }

        // Test 1
        @DisplayName("Test: Zamówienie produktu i dodanie do do listy zamówień")
        @Test
        void shouldAddOrderAndSubtractQuantityFromWarehouse() {
            storeService.addProduct(Product.builder()
                    .name("Kreatyna")
                    .price(46.99)
                    .stock(100)
                    .category("Suplementy")
                    .build());

            storeService.addCustomerAccount("Jan123", "Jan", "Testowy", "testoweHasło123");
            storeService.placeOrder("Kreatyna", "Jan123", 10, true);

            assertAll("Test",
                    () -> assertEquals(90, storeService.getInventory().get("Kreatyna").getStock()),
                    () -> assertEquals(1, storeService.getOrders().size()),
                    () -> assertEquals(1039, storeService.getOrders().getFirst().getOrderId()));
        }

        // Test 2
        @DisplayName("Test: Wyszukiwanie produktów w danym budżecie")
        @ParameterizedTest
        @ValueSource(ints = {1, 10, 50, 100, 200})
        void shouldSearchProductsByPriceRange(double budget) {
            Product p1 = Product.builder().name("Baton").price(4.99).stock(42).category("Żywność").build();
            Product p2 = Product.builder().name("Kreatyna").price(49.99).stock(87).category("Suplementy").build();
            Product p3 = Product.builder().name("Gainer").price(99.99).stock(42).category("Żywność").build();
            Product p4 = Product.builder().name("Białko 2kg").price(199.99).stock(84).category("Białko").build();

            storeService.deliveryToWarehouse(Map.of(
                    p1.getName(), p1,
                    p2.getName(), p2,
                    p3.getName(), p3,
                    p4.getName(), p4
            ));

            if (budget == 1) {
                assertThrows(ProductNotFoundException.class, () ->
                        storeService.searchProductsByPriceRange(budget).size());
            } else if (budget == 10) {
                assertEquals(1, storeService.searchProductsByPriceRange(budget).size());
            } else if (budget == 50) {
                assertEquals(2, storeService.searchProductsByPriceRange(budget).size());
            } else if (budget == 100) {
                assertEquals(3, storeService.searchProductsByPriceRange(budget).size());
            } else if (budget == 200) {
                assertEquals(4, storeService.searchProductsByPriceRange(budget).size());
            }
        }

        // Test 3
        @DisplayName("Test: Szukamy najtańszego produktu w kategorii")
        @Test
        void shouldReturnCheapestProductInCategory() {
            Product p1 = Product.builder().name("Witamina D3").price(19.99).stock(25).category("Witaminy").build();
            Product p2 = Product.builder().name("Witamina K2").price(15.29).stock(35).category("Witaminy").build();
            Product p3 = Product.builder().name("WitaminaB12").price(18.39).stock(50).category("witaminy").build();

            storeService.deliveryToWarehouse(Map.of(
                    p1.getName(), p1,
                    p2.getName(), p2,
                    p3.getName(), p3
            ));

            //checking lowerCase in "witaminy"
            assertEquals("Witamina K2",
                    storeService.getCheapestProductInCategory("witaminy").getName());
        }

        // Test 4
        @DisplayName("Test: Opłacanie nieopłaconego zamówienia")
        @Test
        void shouldPayForOrder() {
            storeService.addProduct(Product.builder()
                    .name("Kreatyna")
                    .price(49.99)
                    .stock(87)
                    .category("Suplementy")
                    .build());

            storeService.addCustomerAccount("Jan123", "Jan", "Testowy", "testoweHasło123");
            storeService.placeOrder("Kreatyna", "Jan123", 10, false);

            assertFalse(storeService.getOrders().getFirst().isPaid());
            storeService.payForOrder(1026);
            assertTrue(storeService.getOrders().getFirst().isPaid());
        }

        // Test 5
        @DisplayName("Test: Dodawanie konta użytkownika")
        @ParameterizedTest
        @CsvSource({
                "Pablo23, Paweł, Janowicz, hasło123",
                "Michu82, Michał, Pawlak, hasło123",
                "Kamik992, Kamil, Nowak, hasło123"
        })
        void shouldAdd(String login, String name, String sureName, String password) {
            assertAll("Test",
                    () -> assertDoesNotThrow(() -> storeService.addCustomerAccount(login, name, sureName, password)),
                    () -> assertEquals(1, storeService.getCustomerAccounts().size()),
                    () -> assertEquals(login, storeService.getCustomerAccounts().get(login).getLogin()),
                    () -> assertEquals(name, storeService.getCustomerAccounts().get(login).getName()),
                    () -> assertEquals(sureName, storeService.getCustomerAccounts().get(login).getSureName()),
                    () -> assertEquals(password, storeService.getCustomerAccounts().get(login).getPassword())
            );
        }
    }


    // Group for Exceptions
    @DisplayName("Testy dla wyjątków/błędów")
    @Nested
    class ExceptionTest {

        @BeforeEach
        void setUp() {
            storeService = new StoreService();
        }

        /*
                EXCEPTIONS ID
        1 - Can't Find Order
        2 - Can't Find This Category Exception
        3 - Empty Orders Exception
        4 - Incorrect Price Exception
        5 - Incorrect Product Exception
        6 - Insufficient Quantity In Stock Exception
        7 - Product Not Found Exception
        8 - Purchase Exception
        9 - Can't Use This Login Exception
        10 - Password Exception
        11 - Login Not Found Exception
         */

        // Test 1
        @DisplayName("Test: Incorrect Product Exception")
        @ParameterizedTest
        @CsvSource({
                "Białko, -33.40, -1, Białko",
                "Kreatyna, 0.00, -32, Suplementy",
                "Witamina B12, 12.39, -54, Witaminy",
                "Witamina A, -33.99, 29, Witaminy"
        })
        void shouldThrowIncorrectProductException(String name, double price, int stock, String category) {
            Product incorrectProduct = Product.builder()
                    .name(name)
                    .price(price)
                    .stock(stock)
                    .category(category)
                    .build();

            assertThrows(IncorrectProductException.class, () -> storeService.addProduct(incorrectProduct));
            assertThrows(IncorrectProductException.class, () -> storeService.deliveryToWarehouse
                    (Map.of(incorrectProduct.getName(), incorrectProduct)));
        }

        // Test 2
        @DisplayName("Test: Product Not Found Exception")
        @Test
        void shouldThrowProductNotFoundException() {
            // When warehouse is empty
            assertThrows(ProductNotFoundException.class, () -> storeService.removeProductFromWarehouse("Białko"));

            // When warehouse isn't empty
            storeService.addProduct(Product.builder()
                    .name("Kreatyna")
                    .price(46.99)
                    .stock(48)
                    .category("Suplementy")
                    .build());
            assertThrows(ProductNotFoundException.class, () -> storeService.findProductByName("Baton"));
        }

        // Test 3
        @DisplayName("Test: Incorrect Price Exception")
        @ParameterizedTest
        @ValueSource(doubles = {-99.99, 0.00})
        void shouldThrowIncorrectPriceException(double price) {
            storeService.addProduct(Product.builder()
                    .name("Kreatyna")
                    .price(46.99)
                    .stock(48)
                    .category("Suplementy")
                    .build());

            assertThrows(IncorrectPriceException.class, () -> storeService.setNewPrice("Kreatyna", price));
        }

        // Test 4
        @DisplayName("Test: Can't Find This Category Exception")
        @Test
        void shouldThrowCantFindThisCategoryException() {
            storeService.addProduct(Product.builder()
                    .name("Białko Czekoladowe")
                    .price(79.99)
                    .stock(43)
                    .category("Białko")
                    .build());

            assertThrows(CantFindThisCategoryException.class, () -> storeService.findProductsByCategory("Suplementy"));
        }

        // Test 5
        @DisplayName("Test: Insufficient Quantity In Stock Exception")
        @ParameterizedTest
        @ValueSource(ints = {100, 300})
        void shouldThrowInsufficientQuantityInStockException(int quantity) {
            storeService.addProduct(Product.builder()
                    .name("Białko Czekoladowe")
                    .price(79.99)
                    .stock(43)
                    .category("Białko")
                    .build());

            storeService.addCustomerAccount("Jan123", "Jan", "Testowy", "testoweHasło123");

            assertThrows(InsufficientQuantityInStockException.class, () -> storeService.placeOrder(
                    "Białko Czekoladowe", "Jan123", quantity, true
            ));
        }

        // Test 6
        @DisplayName("Test: Purchase Exception")
        @ParameterizedTest
        @ValueSource(doubles = {-30.00, 0.00})
        void shouldThrowPurchaseException(double budget) {
            storeService.addProduct(Product.builder().
                    name("Białko 2kg")
                    .price(199.99)
                    .stock(84)
                    .category("Białko")
                    .build());

            assertThrows(PurchaseException.class, () -> storeService.searchProductsByPriceRange(budget));
        }

        // Test 7
        @DisplayName("Test: Empty Orders Exception")
        @Test
        void shouldThrowEmptyOrdersException() {
            assertThrows(EmptyOrdersException.class, () -> storeService.payForOrder(1000));
        }

        // Test 8
        @DisplayName("Test: Can't Find Order Exception")
        @ParameterizedTest
        @ValueSource(ints = {31243, -233})
        void shouldCantFindOrderException(int orderId) {
            storeService.addProduct(Product.builder()
                    .name("Kreatyna")
                    .price(46.99)
                    .stock(48)
                    .category("Suplementy")
                    .build());

            storeService.addCustomerAccount("Jan123", "Jan", "Testowy", "testoweHasło123");
            storeService.placeOrder("Kreatyna", "Jan123", 12, true);
            assertThrows(CantFindOrderException.class, () -> storeService.payForOrder(orderId));
        }

        // Test 9
        @DisplayName("Test: Cant Use This Login Exception")
        @Test
        void shouldThrowCantUseThisLoginException() {
            storeService.addCustomerAccount("Paulo123", "Paweł", "Nowak", "hasło123");

            assertThrows(CantUseThisLoginException.class, () -> storeService.addCustomerAccount
                    ("Paulo123", "Paweł", "Nowak", "Masło123"));
        }

        // Test 10
        @DisplayName("Test: Password Exception")
        @ParameterizedTest
        @ValueSource(strings = {"aaMale", "  3", ""})
        void shouldThrowPasswordException(String password) {
            assertThrows(PasswordException.class, () -> storeService.addCustomerAccount("TestowyLogin", "Testowy", "Test", password));
        }


        // Test 11
        @DisplayName("Test: Login Not Found Exception")
        @Test
        void shouldThrowsLoginNotFoundException() {
            Product product = Product.builder()
                    .name("Kreatyna")
                    .price(51.99)
                    .stock(999)
                    .category("Suplementy")
                    .build();


            assertAll("Test",
                    () -> assertDoesNotThrow(() -> storeService.addProduct(product)),
                    () -> assertThrows(LoginNotFoundException.class, () ->
                            storeService.placeOrder(product.getName(), "BrakUżytkowników", 2, true)),
                    () -> assertDoesNotThrow(() -> storeService.addCustomerAccount
                            ("Paulo123", "Paweł", "Nowak", "hasło123")),
                    () -> assertThrows(LoginNotFoundException.class, () ->
                            storeService.placeOrder(product.getName(), "NieMaMnie", 1, true))
            );
        }
    }
}

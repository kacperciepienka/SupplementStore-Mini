# SupplementStore-Mini v1.0

Konsolowy system zarządzania sklepem z suplementami diety

## 🚀 O projekcie
Projekt symuluje działanie sklepu e-commerce z podziałem na role Administratora i Klienta. Głównym celem było stworzenie stabilnej logiki biznesowej, która jest odporna na błędne dane wejściowe.

### Kluczowe funkcjonalności:
* **Panel Administratora:** Zarządzanie asortymentem (dodawanie/usuwanie produktów, zmiana cen i kategorii, przyjmowanie dostaw).
* **Panel Klienta:** Rejestracja konta, wyszukiwanie produktów według budżetu lub kategorii, składanie zamówień oraz system opłacania transakcji.
* **Walidacja:** Zaawansowana obsługa haseł i stanów magazynowych za pomocą własnych wyjątków (Custom Exceptions).

## 🛠️ Technologie
* **Java 21** (LTS)
* **Maven** – zarządzanie zależnościami i cyklem życia projektu.
* **JUnit 5** – kompleksowe testy jednostkowe (wykorzystanie `@Nested`, `@ParameterizedTest`, `@CsvSource`).
* **Lombok** – zwiększenie czytelności kodu poprzez automatyzację boilerplate'u.
* **Logback (SLF4J)** – profesjonalne logowanie zdarzeń systemu.

## 🧪 Testy
Jakość kodu jest potwierdzona przez **39 testów jednostkowych**, które pokrywają:
* Logikę biznesową magazynu i koszyka.
* Walidację bezpieczeństwa (hasła, loginy).
* Przypadki brzegowe i obsługę błędów (Exception handling).

## 📈 Planowany rozwój (v1.1)
* Wprowadzenie systemu wirtualnego portfela dla Klienta.
* Persystencja danych – zapis stanu magazynu i użytkowników do plików JSON/CSV.
* Zmiana systemu generowania ID zamówień na UUID.

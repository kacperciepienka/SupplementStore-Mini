# SupplementStore-Mini v1.0

Konsolowy system zarządzania sklepem z suplementami diety

## O projekcie
Projekt ma za zadanie symulować działanie sklepu z podziałem na role Adminiistratora i Klientów.
Głównym celem projektu było solidne zabezpieczenie testami JUnit5 logiki biznesowej projektu, oraz sama logika. 

### Kluczowe funkcjonalności:
* **Panel Administratora:** Zarządzanie asortymentem (dodawanie/usuwanie produktów, zmiana cen i kategorii, przyjmowanie dostaw).
* **Panel Klienta:** Rejestracja konta, wyszukiwanie produktów według budżetu lub kategorii, składanie zamówień oraz system opłacania transakcji.
* **Walidacja:** Zaawansowana obsługa haseł i stanów magazynowych za pomocą własnych wyjątków.

## Technologie wykożystane w projekcie
* **Java 21**
* **Maven** – zarządzanie zależnościami i cyklem życia projektu.
* **JUnit 5** – kompleksowe testy jednostkowe (wykorzystanie `@Nested`, `@ParameterizedTest`, `@CsvSource`, `@ValuesSource`).
* **Lombok** – zwiększenie czytelności kodu poprzez automatyzację boilerplate'u.
* **Logback (SLF4J)** – profesjonalne logowanie zdarzeń systemu.

## Testy
Kod jest sprawdzony przez **39 testów jednostkowych**, które pokrywają:
* Logikę biznesową magazynu i koszyka.
* Walidację bezpieczeństwa (hasła, loginy).
* Przypadki brzegowe i obsługę błędów (Exception handling).

## Planowany rozwój (v1.1)
* Wprowadzenie systemu wirtualnego portfela dla Klienta (opłaty za zamówienia).
* Zmiana systemu generowania ID zamówień.

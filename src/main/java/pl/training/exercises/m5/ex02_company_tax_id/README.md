# m5/ex02 – NIP firmy, który osoba prywatna dziedziczy i odrzuca

**Do sceny:** m5/s02 · **Slajdy:** 5.2
**Technika:** Push Down Field, Push Down Method (Fowler), zapach Refused Bequest
**Kod:** `start/Customer.java`, `start/IndividualCustomer.java`, `start/CustomerRegistration.java`, `start/InvoiceHeaderPrinter.java`, `start/CustomerDesk.java` · kontrakt (nie zmieniaj): `CustomerView`, `TaxIdentified`, `DeskOperations`, `RegistrationForm`; konstruktor `CustomerDesk()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m5.ex02_company_tax_id.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`Customer` ma pole `companyTaxId` i metodę `setCompanyTaxId`, choć NIP firmy ma tylko klient firmowy. U osób prywatnych pole jest puste, a `IndividualCustomer` odrzuca setter wyjątkiem `UnsupportedOperationException`. Skutki:

- `CustomerRegistration` sprawdza `instanceof BusinessCustomer` i woła setter na referencji `Customer`;
- `InvoiceHeaderPrinter` i `CustomerDesk.businessNames()` rozpoznają firmę po `companyTaxId() != null`.

Dział prawny chce dodać dla firm numer KRS. Dziś oznacza to kolejne pole w `Customer`, puste u osób prywatnych, i kolejny wyjątek w `IndividualCustomer`.

## Zadanie

NIP ma być tylko w `BusinessCustomer`. `IndividualCustomer` nie może mieć żadnej metody, która rzuca `UnsupportedOperationException`.

Nie zmieniaj kontraktu ani konstruktora `CustomerDesk`.

## Kroki

1. **Znajdź klientów, którzy wołają `setCompanyTaxId` i `companyTaxId()` przez typ `Customer`.** Są trzy.
   **Dlaczego:** po przeniesieniu w dół wywołanie przez typ bazowy przestanie się kompilować.
2. **Przełącz rejestrację na typ podklasy.** Utwórz `BusinessCustomer` w zmiennej typu `BusinessCustomer` i ustaw NIP na niej. `instanceof` znika.
3. **Zmień projekt klientów, którzy nie znają podklasy.** Nagłówek faktury zależy od rodzaju klienta – zapisz go jako metodę nadpisywaną `Customer.invoiceHeader()`, a nie jako przeciążenie `header(BusinessCustomer)` (m5/s00b: przeciążenie wybiera kompilator według typu zmiennej). Lista firm niech trzyma klientów firmowych w typie podklasy.
   **Dlaczego:** krok 2 mechaniki: klient, który nie zna podklasy, musi zacząć dostawać jej obiekty albo pytać o zachowanie, a nie o dane.
4. **Przenieś pole, setter i getter (z `implements TaxIdentified`) do `BusinessCustomer`.** Usuń nadpisanie w `IndividualCustomer`.

## Na co uważać

- **„Uproszczenie” rejestracji przed przeniesieniem.** Wołanie `setCompanyTaxId(form.taxId())` dla każdego formularza wywali rejestrację osoby prywatnej, która wpisała NIP. Łapie to `individualWithTaxIdInFormRegisters`.
- **Zmiana reguły przy okazji.** Start rozpoznaje firmę po niepustym NIP. Lista „wszystkich `BusinessCustomer`” dodałaby firmę zarejestrowaną bez NIP. Łapie to `businessNamesOnlyWithTaxId`. Jeśli taka zmiana jest potrzebna, to osobny commit i osobny test.
- **Przeciążenie zamiast nadpisania.** `header(Customer)` i `header(BusinessCustomer)` w drukarce wybrałyby wersję po typie zmiennej. `CustomerDesk` wyszukuje klienta jako `Customer`, więc firma dostałaby nagłówek bez NIP (`businessHeaderHasTaxId`).

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `Customer` nie ma pola ani metod NIP; w kodzie nie ma `UnsupportedOperationException` ani `instanceof BusinessCustomer`.

## Rozwiązanie

`solution/`: `BusinessCustomer` ma NIP, `hasTaxId()` i nadpisane `invoiceHeader()`. `CustomerRegistration.toBusiness(form)` zwraca typ podklasy, a `CustomerDesk` trzyma firmy w `List<BusinessCustomer>` i zachowuje regułę „tylko z NIP”. `InvoiceHeaderPrinter` zniknął – jego jedyna decyzja zależała od rodzaju klienta. Numer KRS to teraz jedno pole w `BusinessCustomer`.

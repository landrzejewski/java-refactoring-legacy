# m5/ex04 – Klient firmowy ukryty w znaczniku `isBusiness`

**Do sceny:** m5/s04 · **Slajdy:** 5.4 (Extract Subclass, mechanika, ograniczenia)
**Technika:** Replace Constructor with Factory Function, Extract Subclass / Replace Type Code with Subclasses, Push Down Field / Method
**Kod:** `start/Customer.java`, `start/CustomerRegistration.java`, `start/Checkout.java` · kontrakt (nie zmieniaj): `CustomerInfo`, `CustomerRegistrationOperations`, `ReceiptPrinter`; konstruktory `CustomerRegistration()`, `Checkout(ReceiptPrinter)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m5.ex04_business_customer.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`Customer(name, isBusiness, taxId, creditLimit)` obsługuje osoby prywatne i firmy. Dla osoby prywatnej `taxId` i `creditLimit` są `null`. Nagłówek faktury, termin płatności i kredyt kupiecki sprawdzają znacznik, a kasa pyta `isBusiness()`, żeby wybrać fakturę VAT albo paragon.

Dział sprzedaży chce dla firm dodać osobę kontaktową i limit faktur zbiorczych. Każda taka reguła to kolejny `if (business)` i kolejne pole `null` u osób prywatnych.

## Zadanie

Wyodrębnij podklasę `BusinessCustomer` z danymi i regułami firmy. Kasa ma pytać o potrzebę (np. `needsVatInvoice()`), a nie o wariant. Status VIP zostaje taki, jaki jest. Nie zmieniaj kontraktu ani konstruktorów `CustomerRegistration` i `Checkout`.

## Kroki

1. **Metody fabrykujące** `Customer.individual(name)` i `Customer.business(name, taxId, creditLimit)`; `CustomerRegistration` przechodzi na nie, konstruktor przestaje być publiczny.
   **Dlaczego:** konstruktor nie zwróci obiektu podklasy, fabryka tak.
2. **`BusinessCustomer extends Customer`** zwracany przez `Customer.business(...)`, na razie bez własnego kodu.
   **Dlaczego:** nowy typ pojawia się bez zmiany zachowania.
3. **Przenieś w dół `taxId`, `creditLimit` i gałęzie znacznika** (`invoiceHeader`, termin płatności, `canBuyOnCredit`). W klasie bazowej zostają wersje dla osoby prywatnej.
   **Dlaczego:** dane firmy istnieją tylko w obiektach firm, więc nie mogą być `null`.
4. **`needsVatInvoice()` zamiast `isBusiness()` w `Checkout`; usuń znacznik.**
   **Dlaczego:** kasa pyta o to, czego potrzebuje. `instanceof BusinessCustomer` przeniósłby wiedzę o wariantach do kasy.

## Na co uważać

- **NPE dla osoby prywatnej.** `amount.compareTo(creditLimit) <= 0 && business` albo brak `canBuyOnCredit` w klasie bazowej po przeniesieniu: `individualNeverAndNoNpe`.
- **Granica limitu.** Zakup równy limitowi jest dozwolony (`<=`): `businessUpToLimitInclusive`.
- **VIP to nie podklasa.** Kusi „skoro firma jest podklasą, to VIP też”. Status VIP nadaje program lojalnościowy w trakcie życia klienta, a klasy obiektu nie da się zmienić. `VipCustomer` wymagałby tworzenia nowego obiektu przy awansie (i kopiowania wszystkiego, co o nim wiadomo), a „firma VIP” dałaby kolejną podklasę – eksplozja podklas. VIP zostaje polem (albo strategią, gdy reguł przybędzie). Pilnuje tego `promotionChangesSameObject`.
- **Termin płatności łączy obie osie.** Część firmowa (30 dni) jest w podklasie, część VIP (+14) w klasie bazowej – nie kopiuj dodawania VIP do podklasy.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `Customer` nie ma pól `business`, `taxId` ani `creditLimit`; nie ma metody `isBusiness()`.
- `BusinessCustomer` jest `final`, a klienci tworzą klientów wyłącznie przez metody fabrykujące.

## Rozwiązanie

`solution/`: `Customer` z fabrykami, polem `vip` i `final paymentTermDays()`, który dodaje dni VIP do `baseTermDays()` nadpisanego w `BusinessCustomer`. `Checkout` woła `needsVatInvoice()`.

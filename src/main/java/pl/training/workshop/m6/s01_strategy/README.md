# m6/s01 – Koszt dostawy: zastąpienie warunku wybierającego algorytm Strategią

**Slajdy:** 6.1 (Warunek wybierający algorytm · Wzorzec Strategia · Zastąpienie logiki warunkowej Strategią · Dane strategii, moment wyboru i koszty wzorca) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Replace Conditional Logic with Strategy (Kerievsky), Move Method (Fowler)
**Kod:** `start/CheckoutService.java` · kontrakt (nie zmieniaj): `Checkout`, `Order`, konstruktor `CheckoutService()`
**Test:** `scripts/warsztat.sh test m6/s01` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Gdy metoda wybiera jeden z kilku sposobów obliczenia na podstawie wartości od klienta, Kerievsky mówi o złożoności warunkowej (Conditional Complexity). Każdy nowy wariant to edycja tej samej metody, a dane wariantów (progi, stawki) leżą w jednej klasie, choć każdy wariant używa tylko części z nich.

Strategia (Strategy) zamyka każdy wariant algorytmu w osobnym obiekcie o wspólnym interfejsie:

- **Kontekst** (`CheckoutService`) potrzebuje wyniku i woła strategię przez interfejs;
- **Strategia** (`ShippingPolicy`) to interfejs algorytmu;
- **Strategie konkretne** (`ParcelLockerShipping`, lambdy kuriera i odbioru) to warianty.

Mechanika Kerievsky'ego: (1) przenieś metodę z warunkiem do klasy strategii, (2) ustal, jak strategia dostanie dane, (3) pozwól przekazać strategię z zewnątrz, (4) każda gałąź staje się strategią konkretną, (5) wybór strategii w jednym miejscu.

Slajd o kosztach dodaje cztery uwagi. Dane jako parametry zachowują niezależność strategii od kontekstu. Strategie bez pól albo z polami niezmiennymi można współdzielić. **Wybór przeniesiony do konstruktora zmienia moment błędu i ustala wariant na całe życie obiektu.** Dla dwóch stabilnych wariantów czytelny `switch` jest tańszy niż wzorzec.

## Sytuacja

Start to dokładnie kod ze slajdu 6.1:

```java
public BigDecimal shippingCost(Order order, String method) {
    if (method.equals("COURIER")) {
        return COURIER_FEE;
    } else if (method.equals("PARCEL_LOCKER")) {
        return order.total().compareTo(FREE_LIMIT) >= 0 ? BigDecimal.ZERO : LOCKER_FEE;
    } else if (method.equals("PICKUP")) {
        return BigDecimal.ZERO;
    }
    throw new IllegalArgumentException("unknown method: " + method);
}
```

Biznes chce dodać dostawę kurierem wieczornym i paczkomat z innym progiem dla klientów firmowych. Dziś każdy taki wariant to kolejna gałąź i kolejne pola w kasie.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s01 0 1` (0 = start).

0. **Najpierw testy charakteryzujące.** `CheckoutContractTest` opisuje każdą metodę, próg paczkomatu, wartości nieznane (`DRONE`, `courier`, `null`) i rodzaj błędu. To krok 1 slajdu „Przebieg refaktoryzacji do wzorca”: bez wartości nieznanych łatwo zgubić to, co warunek robi „przy okazji”.
1. **Move Method do `ShippingCostCalculator` (`step1`).** Warunek przenosimy bez zmian. Dane dostaje jako parametry (`order`, `method`), a nie przez referencję do kasy.
   **Dlaczego:** strategia nie zależy od interfejsu kontekstu i nie wymaga wystawiania danych kasy (slajd „Dane strategii…”). Ruch jest mechaniczny, więc testy muszą przejść bez zmian.
2. **Interfejs `ShippingPolicy`, kalkulator jako pierwsza implementacja (`step2`).** Interfejs przyjmuje tylko zamówienie, więc metoda dostawy staje się polem rekordu `ShippingCostCalculator(method)`. Kasa wybiera strategię w jednej metodzie `policyFor(method)`, wołanej przy liczeniu kosztu.
   **Dlaczego:** to najmniejszy element wzorca, którego implementacja wywołuje dotychczasowy kod (slajd 6, punkt 2). Kasa przestaje znać warunek.
3. **Gałęzie jako strategie konkretne (`step3`).** Paczkomat dostaje rekord `ParcelLockerShipping(freeLimit, fee)` z własnymi danymi. Kurier i odbiór to lambdy. Warunek w kalkulatorze już tylko wybiera strategię. W praktyce przenosimy gałęzie po jednej i uruchamiamy testy po każdej.
   **Dlaczego:** dane paczkomatu trafiają do jedynego wariantu, który ich używa. Interfejs z jedną metodą pozwala zapisać proste warianty lambdą.
4. **Wybór w jednym miejscu: `ShippingPolicies.forMethod` (`step4`).** `switch` ze slajdu zastępuje kalkulator, który znika. Kasa woła `forMethod(method)` w `shippingCost`, czyli dalej przy liczeniu kosztu.
   **Dlaczego:** nowa metoda dostawy to nowa strategia i jedna gałąź w `ShippingPolicies`. Strategie są bezstanowe albo niezmienne, więc `forMethod` zwraca współdzielone instancje.

**Krok 3 mechaniki (strategia w konstruktorze kontekstu) świadomie pomijamy.** Metoda dostawy przychodzi z każdym zamówieniem, a jedna kasa obsługuje wszystkie metody. Wybór w konstruktorze zmieniłby moment błędu i ustalił wariant na całe życie kasy, a slajd mówi wprost: jeżeli któreś z tych następstw jest niepożądane, wybór pozostaje w metodzie. Konstruktor z wstrzykniętą strategią pasuje do kontekstu, który ma jeden wariant na całe życie, np. `Checkout(ShippingPolicy)` ze slajdu, tworzony osobno dla każdego koszyka.

## Na co uważać

- **Moment wyboru.** Gdyby kasa zapamiętała strategię przy pierwszym wywołaniu (albo dostała ją w konstruktorze), druga metoda dostawy liczyłaby się jak pierwsza. Test `sameCheckoutServesDifferentMethods` wykrywa taki ruch. `unknownMethodFailsWhenCostIsCalculated` sprawdza, że błąd dla `DRONE` pojawia się przy liczeniu kosztu i nie psuje kasy na kolejne wywołania.
- **Granica progu.** Przepisanie `>= 0` na `> 0` przy przenoszeniu gałęzi do `ParcelLockerShipping` zmienia koszt zamówienia za dokładnie 200.00. Łapie to `parcelLockerIsFreeExactlyAtLimit`.
- **Rodzaj błędu.** Start woła `method.equals(...)`, więc `null` daje `NullPointerException`. „Bezpieczniejsze” `"COURIER".equals(method)` zamienia go na `IllegalArgumentException`. To zmiana zachowania, którą wykrywa `missingMethodFailsWithNullPointerException`. `switch` na `String` zachowuje NPE.
- **Wielkość liter i komunikat.** `equalsIgnoreCase`, `toUpperCase()` albo `Enum.valueOf` zmieniają wynik dla `courier` albo treść komunikatu. Łapie to `methodNameIsCaseSensitive`.
- **Koszt wzorca.** Dla dwóch stabilnych metod dostawy `switch` byłby tańszy. Wzorzec ma sens, bo metod przybywa, a warianty mają własne dane.

## Testy

- `CheckoutContractTest` (abstrakcyjny) ma dwie grupy `@Nested`: znane metody (koszty, próg, suma, kilka metod w jednej kasie) i nieznane metody (`DRONE`, `courier`, `null`). Każda podklasa (`StartTest` … `Step4Test`) podaje tylko, jak utworzyć kasę.
- `Step4Test` ma dodatkowy test struktury: nazwa `"PARCEL_LOCKER"` występuje tylko w `ShippingPolicies.java`, czyli wybór jest w jednym miejscu.

## Efekt

Nowa metoda dostawy to nowa strategia i jedna gałąź w `ShippingPolicies`. Kasa się nie zmienia, a każdą strategię można przetestować osobno, bez przechodzenia przez warunki innych wariantów.

## Pytanie kontrolne

Kasa obsługuje wiele zamówień z różnymi metodami dostawy. Dlaczego nie przekazujemy jej strategii w konstruktorze, skoro mechanika Kerievsky'ego to zaleca? Co zmieniłoby się dla metody `DRONE`?

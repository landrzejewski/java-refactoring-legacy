# m4/s11 – Składanie zamówienia: sześć podstawowych technik w kolejności ze slajdu

**Slajdy:** 4 (bez numeru) – Kolejność stosowania podstawowych technik
**Technika:** test charakteryzujący (2.7), zmiana nazwy i nazwane stałe (4.4, 4.10), wyodrębnienie zmiennej i metody (4.2, 4.1), wklejenie (4.3), przeniesienie i wyodrębnienie klasy (4.5, 4.6), hermetyzacja (4.7–4.9)
**Kod:** `start/CheckoutService.java`, `start/Product.java`, `start/Customer.java` · kontrakt (nie zmieniaj): `ShopCheckout`, `PaymentGateway`, `Mailer`, konstruktor `CheckoutService(PaymentGateway, Mailer)`, plik `src/test/resources/approved/m4-s11-checkout-day.txt`
**Test:** `scripts/warsztat.sh test m4/s11` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Techniki tej części rzadko stosuje się pojedynczo. Porządkowanie długiej metody przebiega zwykle tak:

1. zabezpieczenie zachowania testem charakteryzującym (2.7);
2. nazwy zmiennych lokalnych i nazwane stałe (4.4, 4.10), żeby kod zaczął mówić językiem dziedziny;
3. wyodrębnienie zmiennych i metod (4.2, 4.1), które ujawnia kroki algorytmu;
4. wklejenie zmiennych i metod, które utrudniają kolejne kroki (4.3);
5. przeniesienie metod i pól, wyodrębnienie klas (4.5, 4.6), które przydziela zachowanie klasom z danymi;
6. hermetyzacja pól, kolekcji i warunków (4.7–4.9), po której nowe klasy chronią swoje reguły.

Każdy krok kończy się działającym programem i zielonymi testami, więc pracę można przerwać po dowolnym z nich. Kolejność jest orientacyjna: wklejenie bywa potrzebne przed wyodrębnieniem, a nazwy poprawia się na każdym etapie.

## Sytuacja

`CheckoutService.placeOrder(cid, skus, qs, c)` to wycinek `ShopManager.placeOrder`: 52 linie, w których mieszczą się:

- walidacja;
- suma z rabatem ilościowym;
- kupon powitalny przez pomocnika `check(cu, c)`;
- dostawa;
- płatność;
- zdjęcie ze stanu z mailem do magazynu;
- numer i potwierdzenie.

Produkt i klient mają pola dostępne z zewnątrz (`p.stock = p.stock - qs.get(i)`, `cu.orders = cu.orders + 1`). Zmienne nazywają się `t`, `n`, `s` i `ok`.

Marketing chce drugi kupon (np. dla stałych klientów). Dziś trzeba by go wpleść w środek metody, między rabat a dostawę, bez pewności, że nic się nie przesunie.

## Kroki

0. **Przeczytaj `CheckoutCharacterizationTest` i plik `approved/m4-s11-checkout-day.txt`.** Wynik wzorcowy utrwala także zachowania dyskusyjne: „dostawa 0 zł” bez groszy, kupon liczony przed progiem darmowej dostawy, numer zamówienia nadawany dopiero po płatności.
1. **Test charakteryzujący (`step1`).** Kod produkcyjny bez zmian. Testy grupują sumy, magazyn i błędy, a golden master opisuje jeden dzień sklepu.
   **Dlaczego:** bez siatki asekuracyjnej żaden z następnych kroków nie jest refaktoryzacją. `step1` istnieje po to, żeby `diff 0 1` pokazał: kod się nie zmienia, zmienia się nasza wiedza o nim.
2. **Nazwy i stałe (`step2`).** ⇧F6:
   - `cid` → `customerId`, `qs` → `quantities`, `c` → `couponCode`;
   - `cu` → `customer`, `t` → `total`, `n` → `itemCount`, `s` → `shipping`, `seq` → `orderSequence`.

   ⌥⌘C: `WHOLESALE_MIN_ITEMS`, `WHOLESALE_PRICE_FACTOR`, `WELCOME_COUPON`, `WELCOME_DISCOUNT`, `FREE_SHIPPING_THRESHOLD`, `SHIPPING_FEE`, `LOW_STOCK_LEVEL`, `WAREHOUSE_EMAIL`. Komentarze, które tłumaczyły skróty, znikają.
   **Dlaczego:** łatwe i bezpieczne, a każdy następny krok czyta się już w języku sklepu. `check` zostawiamy, bo nim zajmie się krok 4.
3. **Wyodrębnienie (`step3`).** ⌥⌘M: `validate`, `discountedSubtotal`, `subtotal`, `itemCount`, `shippingFor`, `charge`, `releaseStock`, `confirm`. `placeOrder` ma 11 linii.
   **Dlaczego:** pierwsza pętla liczyła dwie zmienne naraz, więc została podzielona (slajd 4.1, „dwie lub więcej → podział”). Wolno, bo sumowanie nie rzuca wyjątków i nie ma skutków. Kolejność skutków (płatność → magazyn → potwierdzenie) zostaje.
4. **Wklejenie (`step4`).** ⌥⌘N na `ok`, potem na `check`. Warunek kuponu stoi w `placeOrder` w całości, w tej samej kolejności części.
   **Dlaczego:** `check(cu, c)` mieszał dwa pojęcia, kupon i historię klienta, więc nie pasował do żadnej klasy. Wklejenie pozwala w kroku 5 rozdzielić go według właścicieli danych (slajd 4.3: „łatwiej skleić i podzielić na nowo”).
5. **Przeniesienie i wyodrębnienie klasy (`step5`).**
   - `Product.priceFor` i `Product.isLowStock` (razem ze stałą);
   - `Customer.isFirstOrder`;
   - nowa klasa `WelcomeCoupon` z kodem, kwotą i regułą `appliesTo`.

   **Dlaczego:** zachowanie trafia do klas, które mają dane (Information Expert). `CheckoutService` zostaje koordynatorem. Drugi kupon to teraz druga klasa obok `WelcomeCoupon`.
6. **Hermetyzacja (`step6`).** Pola `Product` i `Customer` prywatne. Stan zmieniają `take` i `registerOrder`, a pytania to `hasAtLeast`, `isLowStock` i `isFirstOrder`.
   **Dlaczego:** nowe klasy chronią swoje reguły. Nikt poza produktem nie odejmuje sztuk od stanu.

Różnice: `scripts/warsztat.sh diff m4/s11 2 3` (największy krok) albo `... 5 6`.

## Na co uważać

- **Kolejność skutków przy wyodrębnianiu.** `releaseStock` przed `charge` „bo tak logiczniej” zdejmuje towar przy odmowie płatności i wysyła mail do magazynu przed obciążeniem. Łapią to `declinedPayment`, `lowStockMailBetweenPaymentAndConfirmation` i golden master (próba w `step3`: 5 testów czerwonych).
- **Kolejność obliczeń przy przenoszeniu kuponu.** Kupon zastosowany po policzeniu dostawy daje 190,00 zamiast 204,99. Łapią to `couponCanCostFreeShipping` i golden master (próba w `step5`).
- **„Poprawki przy okazji”.** „Dostawa 0 zł” zamiast „0.00 zł” i kupon liczony przed progiem dostawy wyglądają na błędy. Ich zmiana to osobna decyzja, osobny commit i zmiana wyniku wzorcowego po przeczytaniu różnic (slajd 2.7).
- **Za duży krok.** Krok 3 jest największy. W praktyce każda metoda to osobne ⌥⌘M i osobny przebieg testów, a snapshot `step3` pokazuje tylko stan po całej serii.

## Testy

`CheckoutCharacterizationTest` (abstrakcyjny, 15 testów) przechodzi dla `start` i wszystkich sześciu kroków:

- 7 testów sum: dostawa, próg 200 zł, rabat od 10 sztuk i jego brak przy 9, kupon na pierwsze zamówienie, kupon a próg dostawy, kupon na drugie zamówienie;
- 2 testy magazynu: mail o niskim stanie między płatnością a potwierdzeniem, granica 5 sztuk;
- 5 testów błędów: dokładne komunikaty, brak maili, brak obciążenia, skutki odmowy płatności;
- golden master dnia sklepu (`Approvals.verify("m4-s11-checkout-day.txt", ...)`), jeden plik dla wszystkich wariantów.

## Efekt

`placeOrder` czyta się jak lista etapów. Reguły mają nazwy i właścicieli: rabat, kupon, dostawa i stan magazynu. Nowy kupon, inny próg dostawy albo rezerwacja zamiast zdejmowania ze stanu to zmiana w jednej, małej klasie. Każdy z sześciu kroków był osobno bezpieczny, więc pracę można było przerwać w dowolnym momencie.

## Pytanie kontrolne

Dlaczego test charakteryzujący nie potwierdza zgodności z wymaganiami? (Pytania kontrolne części 1–3, pytanie 5.) Wskaż w wyniku wzorcowym tej sceny jedno zachowanie, które utrwalamy, choć prawdopodobnie jest błędem.

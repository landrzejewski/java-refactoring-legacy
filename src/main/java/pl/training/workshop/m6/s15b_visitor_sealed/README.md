# m6/s15b – Paragon z łańcuchami instanceof: Odwiedzający, a potem sealed i switch

**Slajdy:** 6.15 (Operacje zależne od rodzaju elementu · Wzorzec Odwiedzający (Visitor) · Odwiedzający a hierarchia `sealed` i `switch`) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Move Accumulation to Visitor (Kerievsky), następnie refaktoryzacja od wzorca: Odwiedzający → `sealed` + wyczerpujący `switch` (Java 17/21)
**Kod:** `start/ReceiptService.java` · kontrakt (nie zmieniaj): `Checkout`, `CartLine`, `ItemKind`, konstruktor `ReceiptService()`
**Test:** `scripts/warsztat.sh test m6/s15b` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Gdy wynik powstaje z elementów różnych klas, łatwo o operacje, które zaczynają się od pytania „jakiej klasy jest ten element?”. Każda taka operacja to łańcuch `instanceof`. Nowy rodzaj elementu trzeba dopisać do każdego łańcucha, a pominięcie wychodzi dopiero w czasie działania.

Są dwie drogi i każda ma swoją cenę. To **problem wyrażenia** (expression problem, Wadler):

- **Metody polimorficzne w klasach elementów** (punkt 6.2) ułatwiają dodawanie rodzajów, ale każda nowa operacja zmienia wszystkie klasy.
- **Operacja poza elementami** ułatwia dodawanie operacji, ale nowy rodzaj zmienia wszystkie operacje.

**Odwiedzający** (Visitor) wybiera drugą drogę i dodaje kontrolę kompilatora:

- interfejs odwiedzającego ma metodę `visitX` dla każdej klasy elementu;
- każdy element ma `accept(visitor)`, które woła „swoją” metodę `visitX(this)`.

To **podwójne przekazanie** (double dispatch): `item.accept(v)` wybiera metodę według klasy elementu, a `v.visitBook(this)` według klasy odwiedzającego. Nowa klasa elementu wymaga nowej metody w interfejsie, więc kompilator wskaże każdego odwiedzającego, który jej nie obsłużył.

Od Javy 21 tę samą kontrolę daje **hierarchia `sealed` i wyrażenie `switch` z dopasowaniem wzorców bez `default`**. `permits` wymienia wszystkie klasy, a niekompletny `switch` nie kompiluje się. Nie trzeba ani `accept`, ani podwójnego przekazania. Klasyczny Odwiedzający zostaje uzasadniony na Javie starszej niż 21 i dla hierarchii, których nie da się zapieczętować (np. klasy w różnych pakietach bez modułów).

## Sytuacja

Kasa liczy podatek i linię paragonu dla trzech rodzajów pozycji. Każda operacja sprawdza klasę pozycji osobno:

```java
BigDecimal tax(Item item) {
    if (item instanceof Book book) {
        return book.net().multiply(REDUCED_RATE).setScale(2, RoundingMode.HALF_UP);
    }
    if (item instanceof Food food) { ... }
    if (item instanceof GiftCard) {
        return BigDecimal.ZERO;
    }
    throw new IllegalArgumentException("unknown item: " + item);
}
```

`receiptLine` ma identyczny łańcuch. Sklep chce sprzedawać bilety na wydarzenia (inna stawka, inna linia). Trzeba dopisać gałąź w dwóch miejscach. Jeśli zabraknie jednej z nich, kasa rzuci wyjątek dopiero przy kliencie.

Pozycje przychodzą z API jako `CartLine` (rodzaj, nazwa, kwota netto). Tłumaczy je metoda `toItem`, która jest jedynym miejscem znającym `ItemKind`. Zostaje bez zmian we wszystkich krokach.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę między krokami pokazuje `scripts/warsztat.sh diff m6/s15b 0 1` (0 = start).

0. **Najpierw testy.** `CheckoutContractTest` zapisuje podatek, linie i paragon. Ma też dwa przypadki, które łatwo „poprawić” przy okazji: zaokrąglenie HALF_UP i podatek karty podarunkowej jako `BigDecimal.ZERO` o skali 0. Paragon mieszany jest wynikiem wzorcowym (`src/test/resources/approved/m6-s15b-receipt.txt`).
1. **Interfejs odwiedzającego i `accept` (`step1`).** Powstaje `ItemVisitor<R>` z `visitBook`, `visitFood` i `visitGiftCard`, a `Item` dostaje `accept`. Każdy rekord implementuje je jedną linią. Kasa jeszcze z nich nie korzysta.
   **Dlaczego:** to najmniejszy element wzorca. Nikt go nie woła, więc zachowanie na pewno się nie zmieniło („Przebieg refaktoryzacji do wzorca”, krok 2).
2. **Podatek do `TaxVisitor` (`step2`).** Gałęzie `tax` trafiają do metod odwiedzającego, a stawki idą razem z regułą. `tax(Item)` to teraz `item.accept(new TaxVisitor())`. Linia paragonu nadal używa `instanceof`.
   **Dlaczego:** jedna operacja to jedno przeniesienie i jeden przebieg testów. Rzut `unknown item` znika, bo klasa bez `accept` się nie skompiluje.
3. **Linia paragonu do `ReceiptLineVisitor` (`step3`).** Druga operacja jest odwiedzającym, a podatek bierze z `TaxVisitor`. W kasie nie ma już `instanceof` i Odwiedzający jest kompletny.
   **Dlaczego:** od teraz bilet na wydarzenie to nowa klasa i nowa metoda `visitTicket`. Kompilator wskaże obu odwiedzających.
4. **Od wzorca: `sealed` i `switch` (`step4`).** `Item` staje się `sealed interface Item permits Book, Food, GiftCard`. Znikają `accept`, `ItemVisitor` i obaj odwiedzający, a operacje wracają do kasy jako wyrażenia `switch` bez `default`.
   **Dlaczego:** na Javie 21+ ta sama kontrola kompletności nie wymaga podwójnego przekazania ani klasy na operację. To refaktoryzacja od wzorca (slajd „Refaktoryzacja do wzorca, w kierunku wzorca i od wzorca”), wykonana tymi samymi małymi krokami.

Krok 3 to pełny wzorzec i dobre miejsce na zatrzymanie, jeśli projekt jest na Javie starszej niż 21. Krok 4 wybiera się świadomie.

## Na co uważać

- **Skala `BigDecimal` jest częścią wyniku.** Start zwraca dla karty `BigDecimal.ZERO` (skala 0). Gdy z paragonu znikną książki i żywność, suma VAT to `0`, a nie `0.00`. „Ujednolicenie” w odwiedzającym do `new BigDecimal("0.00")` zmienia paragon. Łapią to testy `giftCardTaxIsExactlyZero` i `onlyGiftCardsKeepZeroScale` (próba: test pada w `step2`).
- **Zaokrąglenie przenosi się razem z regułą.** `10.10 × 5% = 0.505`: HALF_UP daje `0.51`, HALF_EVEN dałoby `0.50`. Łapie to test `roundsHalfUp`.
- **`default` w `switch` po hierarchii `sealed` odbiera całą korzyść.** Kod się kompiluje, ale nowa klasa pozycji trafi po cichu do gałęzi domyślnej. Łapie to test struktury `sealedAndExhaustive` (próba: dopisanie `default -> throw ...` w `step4` daje czerwony test).
- **`sealed` bez modułów wymaga jednego pakietu.** Dlatego klasy pozycji są w każdym wariancie osobno, a testy opisują pozycje rekordem `CartLine`.
- **Odwiedzający utrudnia dodawanie rodzajów.** Każdy nowy rodzaj zmienia interfejs i wszystkich odwiedzających. Jeśli częściej dochodzą rodzaje niż operacje, lepsze są metody polimorficzne (punkt 6.2).
- **Odwiedzający potrzebuje dostępu do danych elementów.** Rekordy wystawiają je za darmo. W zwykłych klasach trzeba czasem dodać gettery, co osłabia hermetyzację.

## Testy

- `CheckoutContractTest` (abstrakcyjny), grupy `@Nested`:
  - podatek od każdego rodzaju, z zaokrągleniem i skalą zera;
  - linie paragonu;
  - paragon: wynik wzorcowy koszyka mieszanego, suma, same karty i pusty koszyk.
- Grupa „struktura wariantu” czyta źródła wariantu (bez komentarzy) przez `Sources`:
  - `noInstanceofChains` działa od `step3` (hook `dispatchesWithoutInstanceof`);
  - `sealedAndExhaustive` działa tylko w `step4` (hook `sealedHierarchy`).

  We wcześniejszych wariantach te testy są pomijane (`assumeTrue`), a nie czerwone.
- `StartTest` … `Step4Test`: każda podklasa podaje tylko konstruktor kasy i włącza hooki struktury.

## Efekt

Kompilator pilnuje kompletności operacji. W `step3` robi to przez interfejs odwiedzającego, w `step4` przez `permits` i `switch` bez `default`. Bilet na wydarzenie to nowy rekord w `permits`, a błędy kompilacji wskażą każdą operację do uzupełnienia. Nic nie ujawni się dopiero przy kasie.

## Pytanie kontrolne

Dlaczego gałąź `default` w wyrażeniu `switch` po zapieczętowanej hierarchii jest gorsza niż jej brak, skoro „obsługuje wszystko”? Co traci zespół, gdy za rok ktoś doda nowy rodzaj pozycji?

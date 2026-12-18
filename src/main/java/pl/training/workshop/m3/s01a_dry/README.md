# m3/s01a – Rabat stałego klienta zapisany dwa razy w różnej postaci: jeden właściciel reguły

**Slajdy:** 3.1 (Zasada DRY · Powtórzenie wiedzy w różnej postaci)
**Technika:** Extract Class (Fowler), Substitute Algorithm (Fowler) dla kolejnych kopii; usuwanie powtórzeń wiedzy (punkt 7.4)
**Kod:** `start/OrderConfirmation.java`, `start/InvoiceIssuer.java`, `start/Customer.java` · kontrakt (nie zmieniaj): `CheckoutDocuments`, konstruktor `Shop()`
**Test:** `scripts/warsztat.sh test m3/s01a` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Hunt i Thomas: każdy element wiedzy musi mieć w systemie **jedną, jednoznaczną i autorytatywną reprezentację**. Wiedza to każda reguła albo decyzja, którą system realizuje: stawka podatku, sposób zaokrąglania, warunek rabatu, format numeru faktury. Reprezentacja autorytatywna rozstrzyga o regule, a reszta systemu tylko się do niej odwołuje. DRY obejmuje też schematy baz danych, konfigurację, dokumentację i testy.

Powtórzenie wiedzy nie musi wyglądać jak skopiowany fragment. Ta sama reguła bywa zapisana innymi konstrukcjami, z innymi nazwami i w innej kolejności działań. Narzędzia do wykrywania duplikatów porównują tekst albo drzewa składniowe, więc jej nie znajdą. Rozpoznaje się ją po skutkach: jedna decyzja biznesowa wymaga zgodnych poprawek w kilku plikach. Pominięcie jednej kopii nie psuje kompilacji, a często także żadnego testu. Faktura zaczyna wtedy podawać inną kwotę niż potwierdzenie zamówienia.

## Sytuacja

Kod jest dokładnie taki jak na slajdzie:

```java
// OrderConfirmation (moduł zamówień)
if (customer.ordersCount() >= 10) total = total.multiply(new BigDecimal("0.95"));

// InvoiceIssuer (moduł faktur): ta sama reguła rabatu dla stałego klienta
BigDecimal discount = customer.isRegular() ? total.multiply(FIVE_PERCENT) : ZERO;
```

Próg „10 zamówień” jest zapisany dwa razy: jako `>= 10` w potwierdzeniu i jako `ordersCount > 9` w `Customer.isRegular()`. Rabat „5%” też dwa razy: jako mnożnik `0.95` i jako odjęcie `0.05`. Dział lojalności chce zmienić próg na 8 zamówień. Dziś to dwie zgodne poprawki w dwóch różnych postaciach, a do tego trzecie miejsce: oznaczenie „(stały klient)” na fakturze.

## Kroki

Różnice między krokami: `scripts/warsztat.sh diff m3/s01a 0 1` (0 = start).

0. **Przeczytaj `invoiceAmountEqualsConfirmation`.** To test, który mówi, co jest jedną wiedzą: kwota na fakturze musi być równa kwocie w potwierdzeniu, także na granicy 9/10 zamówień i przy kwocie 10,10 zł, gdzie kolejność zaokrąglenia ma znaczenie.
1. **Extract Class `LoyaltyDiscount` z `OrderConfirmation` (`step1`).** Wybieramy właściciela reguły i przenosimy do niego pierwszą kopię bez zmiany postaci. Potwierdzenie woła `loyalty.apply(customer, total)`.
   **Dlaczego:** najpierw jedno miejsce, które rozstrzyga o regule. Przeniesienie bez zmiany postaci gwarantuje, że potwierdzenie liczy dokładnie tak jak wcześniej.
2. **Druga kopia na odwołanie (`step2`).** `InvoiceIssuer` przestaje liczyć `total * FIVE_PERCENT` i woła `LoyaltyDiscount`. Rabat na fakturze to teraz różnica między wartością a kwotą do zapłaty.
   **Dlaczego:** kopie podmieniamy po jednej. Jeśli test padnie, wiadomo, która podmiana zmieniła wynik. Postać `0.05` nie jest już potrzebna.
3. **Próg do właściciela (`step3`).** `Customer.isRegular()` to też ta reguła, tylko w trzeciej postaci (`> 9`). Przenosimy próg do `LoyaltyDiscount.isRegular(customer)` jako nazwaną stałą `REGULAR_FROM_ORDERS`, a `Customer` zostaje samym nośnikiem danych.
   **Dlaczego:** reguła to próg i stawka razem. Dopóki próg żyje w `Customer`, zmiana „od 8 zamówień” nadal wymaga dwóch poprawek.

## Na co uważać

- **Zmiana granicy przy przenoszeniu.** Kusi zapisać `ordersCount() > 10` albo ujednolicić z `> 9` na `> 10`. Test `invoiceAmountEqualsConfirmation` (przypadek 10 zamówień) i `regularMarkFollowsSameThreshold` wykryją taki ruch.
- **Zaokrąglenie należy do reguły.** Gdy `LoyaltyDiscount` najpierw zaokrągli rabat (0,505 → 0,51), a dopiero potem go odejmie, dla 10,10 zł wyjdzie 9,59 zamiast 9,60. Wykrywa to przypadek `9.60, 10, 10.10`.
- **Podwójny rabat.** Jeśli faktura po podmianie odejmie jeszcze `discount` od wyniku `apply`, klient dostanie rabat dwa razy. Wykrywa to `invoiceForRegularCustomer`.
- **Nie każde podobieństwo to powtórzenie.** Tu wiadomo, że to ta sama reguła biznesowa, więc łączymy od razu, bez czekania na trzecie wystąpienie. Odwrotny przypadek, czyli identyczny kod i różna wiedza, pokazuje scena m3/s01b.

## Testy

- `CheckoutDocumentsContractTest` sprawdza:
  - rabat od 10 zamówień w potwierdzeniu;
  - pełną kwotę przy 9 zamówieniach;
  - dokładny tekst faktury;
  - równość kwot na fakturze i w potwierdzeniu (tabela przypadków);
  - oznaczenie stałego klienta.
- Miara `filesThatKnowTheRule` liczy pliki wariantu, w których jest próg albo stawka reguły: 3 → 3 → 2 → 1. Wartość podaje hook w każdej podklasie. Po `step1` miara jeszcze nie spada, bo reguła tylko zmieniła miejsce. Spada dopiero wtedy, gdy znika kopia.

## Efekt

Zmiana progu na 8 zamówień albo rabatu na 7% to jedna linia w `LoyaltyDiscount`. Potwierdzenie, faktura i oznaczenie klienta zmieniają się razem, bez szukania kopii.

## Pytanie kontrolne

Jak rozpoznać powtórzenie wiedzy, którego nie widzi narzędzie do wykrywania duplikatów? Co w historii repozytorium zdradza, że dwa pliki zawierają tę samą regułę?

# Część 4. Podstawowe refaktoryzacje – zadania dla uczestników

Sceny prowadzącego: `src/main/java/pl/training/workshop/m4/` ([README modułu](../../java/pl/training/workshop/m4/README.md), tam też tabela skrótów IntelliJ). Każde ćwiczenie ma kod `start/` (Twój), rozwiązanie wzorcowe `solution/` i wspólny test kontraktowy. Pracuj w `start/` i po każdym kroku uruchamiaj `StartTest`.

Zasady na całą część:

- **Każdy ruch wykonuj narzędziem IDE, jeśli się da** (⌥⌘M, ⌥⌘V, ⌥⌘C, ⌥⌘N, ⇧F6, F6, ⌃T). Potem sprawdź, czego narzędzie nie widziało: nazw w tekście, refleksji, formatu danych.
- **Każda pułapka ze slajdów ma w testach swój test.** Jeśli po kroku test jest czerwony, nie poprawiaj testu. Cofnij ruch i przeczytaj Javadoc testu: mówi, jaki naiwny ruch łapie.
- **Zmiana zachowania to nie refaktoryzacja.** Nowa walidacja, niemodyfikowalna kolekcja albo jeden odczyt zegara zamiast dwóch to osobny commit z osobnym testem.

## Zadania do scen

### s01 – Wyodrębnienie metody

**Ćwiczenie:** podziel `ShippingLabelPrinter.print` na metody nazwane według celu. `try/finally` zamykające zadanie drukarki ma zostać w całości, a pętla z dwoma licznikami wymaga podziału ([ex01_shipping_label](../../java/pl/training/exercises/m4/ex01_shipping_label/README.md)).

1. Dlaczego w scenie decyzję o anulowaniu wyodrębniamy jako `isCancelled()`, a `return "CANCELLED"` zostaje w `print`? Co by się stało z audytem, gdyby cały `if` trafił do metody `void`?
2. `outstanding` jest modyfikowana w pętli i używana po niej. Co pokaże test, jeśli przekażesz ją jako parametr i przypiszesz w nowej metodzie, i dlaczego Java tak się zachowuje?
3. Dlaczego nie wolno przesunąć `audit.record(...)` za szczegóły, „żeby wyodrębnić jeden większy fragment”?

### s02 – Wyodrębnienie zmiennej i stałej

**Ćwiczenie:** nazwij części formuły kosztu paczki i jej liczby. Zachowaj ochronę `address != null` i podejmij świadomą decyzję o dwóch odczytach zegara ([ex02_parcel_cost](../../java/pl/training/exercises/m4/ex02_parcel_cost/README.md)).

1. Dlaczego do zmiennej `loyal` trafia całe wyrażenie `customer != null && customer.loyaltyPoints() > 1000`, a nie sam odczyt punktów?
2. Zmienna `number = "Q-" + numbers.next()` wygląda na kandydata do Replace Temp with Query. Co pokaże test `quoteNumberIsDrawnOnce` po takiej zmianie?
3. Dlaczego zamiana `ArrayList` na `List.of` w stałej `EU_COUNTRIES` jest osobnym krokiem z osobnym testem, a nie częścią wyodrębniania stałych?

### s03 – Wklejenie zmiennej i metody

**Ćwiczenie:** wklej pośredników w rezerwacjach magazynowych, ale nie te, których wkleić nie wolno. Uważaj na typ parametru `Integer sku` ([ex03_reservations](../../java/pl/training/exercises/m4/ex03_reservations/README.md)).

1. Koszyk `[5, 2, 7]`, usuwamy produkt 2. Co zostanie po wklejeniu `remove(line.productId())` i dlaczego kompilator nic nie powie?
2. Dlaczego wklejamy prywatne `isLate`, a chronionego `tooManyLateDeliveries` nie?
3. `isSettled` ma jedną linię `return order.isPaid();`. Dlaczego zostaje jako metoda?

### s04 – Zmiana nazwy

**Ćwiczenie:** popraw nazwy w `WhInvSvc` w kolejności lokalne → prywatne → publiczne. `chk` dostaje okres przejściowy, a kolumna CSV `qty` zostaje ([ex04_inventory_names](../../java/pl/training/exercises/m4/ex04_inventory_names/README.md)).

1. Dlaczego `calc` nie zmienia nazwy przez ⇧F6, tylko dostaje następcę `pointsFor` i `@Deprecated`? Kiedy wolno ją usunąć?
2. W kroku 4 sceny najpierw dodajemy `@JsonName("cst_nm")`, a dopiero potem zmieniamy nazwę pola. Co by się stało przy odwrotnej kolejności?
3. Klasa `StdPtsRule` ma złą nazwę, a zostaje. Jakie zmiany poza kodem byłyby potrzebne, żeby ją zmienić?

### s05 – Przeniesienie metody i pola

**Ćwiczenie:** przenieś ocenę spóźnienia do `Shipment`, a czas doręczenia z pola `int` do warunków usługi przewoźnika. Zachowaj terminy przesyłek w drodze ([ex05_delivery_sla](../../java/pl/training/exercises/m4/ex05_delivery_sla/README.md)).

1. Serwis zwracał `false` dla `invoice == null`. Co się zmienia po przeniesieniu metody do `Invoice` i gdzie trzeba teraz pilnować `null`?
2. Dlaczego `paymentTermDays()` czyta `agreement`, zapamiętane przy wystawieniu, a nie `customer.agreement()`? Który test to rozstrzyga?
3. Dlaczego `remindAll` zostaje w serwisie, choć korzysta z danych faktury?

### s06 – Wyodrębnienie klasy

**Ćwiczenie:** wyodrębnij `Address` z czterech pól `recipient...` przesyłki razem z regułami kraju krajowego i strefy sortowni ([ex06_shipment_address](../../java/pl/training/exercises/m4/ex06_shipment_address/README.md)).

1. Co by było nie tak, gdybyśmy zatrzymali się po kroku 2 sceny (same pola w `ContactDetails`)?
2. Dlaczego `Order.contact()` pojawia się dopiero razem z rekordem, a nie w kroku 3, gdy `ContactDetails` miało `setEmail`?
3. Gdyby `ContactDetails` potrzebowało numeru zamówienia, co by to mówiło o podziale metod?

### s07 – Hermetyzacja pola

**Ćwiczenie:** ukryj `LoyaltyAccount.points` i zastąp zapisy z zewnątrz operacjami `earn`, `spend` i `revoke`. Każda ma zachować regułę swojego serwisu ([ex07_loyalty_points](../../java/pl/training/exercises/m4/ex07_loyalty_points/README.md)).

1. Po kroku 2 sceny pola są prywatne, a karta nadal niczego nie chroni. Dlaczego i co to zmienia w kroku 3?
2. Test `overspendingStillPassesAndGoesNegative` utrwala coś, co wygląda na błąd. Dlaczego nie dodajemy reguły w `redeem` od razu?
3. Dlaczego getter nazywa się `getBalance()`, a nie `balance()`, choć reszta projektu używa stylu rekordów?

### s08 – Hermetyzacja kolekcji

**Ćwiczenie:** przenieś zmiany listy paczek i limit wagi do `Shipment`. Getter ma być tylko do odczytu, ale dopiero po przełączeniu obu klientów ([ex08_shipment_parcels](../../java/pl/training/exercises/m4/ex08_shipment_parcels/README.md)).

1. Co się stanie z promocją „kubek gratis”, jeśli getter zwróci `List.copyOf`, zanim `PromotionService` przejdzie na `addLine`? A co, jeśli zwróci `new ArrayList<>(lines)`?
2. Czym różni się `Collections.unmodifiableList(lines)` od `List.copyOf(lines)` dla klienta, który pobrał listę i za chwilę dodaje pozycję przez koszyk?
3. Dlaczego przed przełączeniem promocji trzeba sprawdzić (⌥F7), skąd jest wołana?

### s09 – Hermetyzacja warunku

**Ćwiczenie:** nadaj regule zwrotu nazwę `isReturnable(now)`, umieść ją w `ReturnItem` i zastąp obie kopie warunku. Najpierw sprawdź, że kopie są naprawdę identyczne ([ex09_return_eligibility](../../java/pl/training/exercises/m4/ex09_return_eligibility/README.md)).

1. Dlaczego w kroku 1 sceny części warunku są metodami, a nie zmiennymi `final boolean`?
2. Dokładnie 14 dni po płatności: dlaczego anulowanie jest zabronione, a zwrot dozwolony? Co by się stało po „ujednoliceniu” obu reguł?
3. Dlaczego `isCancellable` nie może zapisywać decyzji ani niczego logować jako skutku?

### s10 – Nazwane stałe

**Ćwiczenie:** nadaj nazwy decyzjom w `ShippingFees`: dwóm trójkom, limitowi 30 kg i stawce VAT. Zostaw literały, które decyzji nie wyrażają ([ex10_shipping_fees](../../java/pl/training/exercises/m4/ex10_shipping_fees/README.md)).

1. Obie dziesiątki w scenie mają dziś tę samą wartość. Dlaczego dostają dwie stałe i dlaczego test tego nie wymusza?
2. Ile wyniesie suma za 10 × 19,99 zł z rabatem, gdy stała to `new BigDecimal(0.95)`, i skąd ta różnica?
3. Które literały z tabeli w kroku 1 zostają i dlaczego `ONE_HUNDRED` byłoby złą stałą?

### s11 – Kolejność stosowania podstawowych technik

**Ćwiczenie:** uporządkuj `ReturnsService.processReturn` w sześciu krokach ze slajdu, najlepiej sześcioma commitami, z zielonym `StartTest` po każdym ([ex11_returns_sequence](../../java/pl/training/exercises/m4/ex11_returns_sequence/README.md)).

1. Krok 1 sceny nie zmienia ani linii kodu produkcyjnego. Po co jest osobnym krokiem?
2. Dlaczego w kroku 4 wklejamy `check(cu, c)`, który przecież był już wyodrębnioną metodą?
3. Co by się stało z wynikiem wzorcowym, gdyby w kroku 3 `releaseStock` stanął przed `charge`? Który przypadek z dnia sklepu to pokaże?

## Quiz „objaw → technika”

Dopasuj technikę z części 4 do objawu. Odpowiedzi są pod tabelą.

| # | objaw | technika |
| --- | --- | --- |
| 1 | komentarz `// policz zaległości` nad blokiem pętli | ? |
| 2 | wyrażenie na trzy linie, którego części trzeba rozpisywać na kartce | ? |
| 3 | `if (cart.size() > 10)` i `if (itemCount >= 10)` w tej samej klasie | ? |
| 4 | `boolean paid = order.isPaid(); return paid;` | ? |
| 5 | zmienne `d`, `x`, `l`, a klient nazywa się raz `buyer`, raz `client` | ? |
| 6 | metoda serwisu używa tylko danych faktury | ? |
| 7 | pola `customerName`, `customerEmail`, `customerPhone` w klasie zamówienia | ? |
| 8 | `card.balance = card.balance.subtract(amount)` w dwóch serwisach | ? |
| 9 | `order.lines().add(line); order.recalculateTotal();` u klientów | ? |
| 10 | `status == PAID && shippedAt == null && paidAt.plusDays(14).isAfter(now)` w kontrolerze | ? |
| 11 | dwie metody podzielone tak, że żadnej nie da się przenieść do jednej klasy | ? |
| 12 | termin płatności kopiowany do każdej faktury z umowy klienta | ? |
| 13 | publiczna metoda o złej nazwie, wołana przez inne zespoły | ? |
| 14 | długa metoda bez testów, którą trzeba uporządkować | ? |

<details>
<summary>Odpowiedzi</summary>

1. 4.1 wyodrębnienie metody (komentarz przed blokiem to sygnał).
2. 4.2 wyodrębnienie zmiennej.
3. 4.10 nazwane stałe: dwie stałe, bo dwie decyzje.
4. 4.3 wklejenie zmiennej (sama metoda, jeśli nazywa regułę, zostaje).
5. 4.4 zmiana nazwy: lokalne, potem jedno pojęcie w kodzie prywatnym.
6. 4.5 przeniesienie metody (Feature Envy → Information Expert).
7. 4.6 wyodrębnienie klasy (wspólny przedrostek pól).
8. 4.7 hermetyzacja pola i operacje zamiast settera.
9. 4.8 hermetyzacja kolekcji.
10. 4.9 hermetyzacja warunku (rozkład, scalenie, przeniesienie do `Order`).
11. 4.3 wklejenie metody, a potem 4.1 wyodrębnienie według lepszych granic.
12. 4.5 przeniesienie pola (z pytaniem o znaczenie danych współdzielonych).
13. 4.4 Change Function Declaration w wariancie migracyjnym (`@Deprecated`, klienci po jednym).
14. 4 (kolejność): najpierw test charakteryzujący (2.7), potem techniki 4.4/4.10 → 4.1/4.2 → 4.3 → 4.5/4.6 → 4.7–4.9.

</details>

## Pytania kontrolne części 10 dotyczące tego modułu

1. Kiedy wklejenie zmiennej zmienia zachowanie programu? (Części 4–6, pytanie 1; sceny s02, s03.)
2. Czym różni się widok kolekcji od jej kopii? (Części 4–6, pytanie 2; scena s08.)
3. Kiedy nie należy łączyć dwóch identycznych fragmentów kodu? (Części 1–3, pytanie 6; sceny s09, s10.)
4. Czy test charakteryzujący potwierdza zgodność z wymaganiami? (Części 1–3, pytanie 5; scena s11.)
5. Kiedy zamiast wyodrębnienia metody stosuje się obiekt metody? (Części 7–9, pytanie 1; scena s01, wiersz „dwie lub więcej zmiennych” w tabeli przepływu danych.)

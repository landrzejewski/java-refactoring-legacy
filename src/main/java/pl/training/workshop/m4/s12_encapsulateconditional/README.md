# Moduł 4, scena s12. Encapsulate Conditional - czy przysługuje zwrot

**Technika:** Encapsulate Conditional (Decompose Conditional, Consolidate Conditional Expression), Extract Method · **Slajd:** 4.9
**Kod:** `start/RefundCalculator.java` · **Test:** `scripts/warsztat.sh test m4/s12` (albo ⌃R w IntelliJ na `S12EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/04-podstawowe-refaktoryzacje.md`, sekcja „Scena s12”

## Teoria

Warunek w `if` często zapisuje regułę biznesową w języku implementacji: porównań napisów, dodawania godzin, prefiksów. Czytelnik musi odtworzyć regułę z wyrażenia. Encapsulate Conditional to wspólna nazwa ruchów, które dają takim warunkom nazwy: Decompose Conditional wydziela warunek i gałęzie do metod nazwanych według znaczenia, a Consolidate Conditional Expression łączy kilka sprawdzeń z tym samym wynikiem w jedno.

Mechanika: wydzielaj od najmniejszych części, bez zmiany ich kolejności, potem cały warunek do metody nazwanej według reguły (`isRefundable`), a jeśli metoda korzysta głównie z danych jednego obiektu, rozważ przeniesienie jej do jego klasy.

Logika musi zostać ta sama. `&&` liczy prawą stronę tylko wtedy, gdy lewa jest prawdziwa, więc osłona `!= null` idzie zawsze razem z tym, co chroni. Zaprzeczenie porównania obejmuje równość: zaprzeczeniem `a.isAfter(b)` jest „wcześniej albo w tej samej chwili”, a nie `a.isBefore(b)`. Metoda nazwana jak pytanie (`is...`, `has...`) powinna tylko odpowiadać i nie zmieniać stanu.

## Sytuacja

`RefundCalculator.refund` liczy zwrot: 100% przy anulowaniu co najmniej 24 h przed seansem, 50% później, nic od chwili startu, darmowe bilety bez zwrotu, a od każdego zwrotu potrącenie 3.00 (nie poniżej zera):

```java
if (b.status().equals("PAID") && now.isBefore(b.screeningStart())
        && !(b.promo() != null && b.promo().startsWith("FREE"))) {
    if (!now.plusHours(24).isAfter(b.screeningStart())) {
        amount = b.tickets();
    } else {
        amount = b.tickets().percent(50);
    }
}
```

Żeby odpowiedzieć na pytanie „czy anulowanie dokładnie 24 godziny przed daje pełny zwrot?”, trzeba rozpisać podwójne zaprzeczenie.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m4/s12 0 1` (0 = start).

1. **Extract Method dla najmniejszego fragmentu (`step1`).** Sprawdzenie promocji trafia do `hasFreeTicketPromo(b)`. Zaznaczamy całe wyrażenie w nawiasie razem z osłoną `!= null`, ale bez negacji.
   **Dlaczego:** najmniejsza część z nazwą z regulaminu. Osłona idzie razem z testem prefiksu, bo krótkie spięcie jest zachowaniem (przypadek `promo = null`).
2. **Encapsulate Conditional dla całego warunku (`step2`).** Warunek zewnętrznego `if` trafia do `isRefundable(b, now)`.
   **Dlaczego:** `if` pyta o regułę, a nie o szczegóły. Kolejność trzech sprawdzeń zostaje ta sama.
3. **Encapsulate Conditional dla warunku gałęzi (`step3`).** `!now.plusHours(24).isAfter(b.screeningStart())` trafia bez zmian do `cancelledAtLeast24hBefore(b, now)`.
   **Dlaczego:** podwójne zaprzeczenie jest schowane za nazwą, a granica „dokładnie 24 h daje pełny zwrot” zostaje, bo wyrażenia nie upraszczamy.

## Na co uważać

- Uproszczenie `!now.plusHours(24).isAfter(start)` do `now.plusHours(24).isBefore(start)` gubi przypadek „dokładnie 24 h”.
- Obliczenie prawej strony osłony wcześniej, np. `boolean free = b.promo().startsWith("FREE")` przed sprawdzeniem `null`.
- Nazwa `is` albo `has` nie gwarantuje czystości. Predykat z efektem ubocznym (log, licznik, zapytanie do bazy) po wydzieleniu może zostać wywołany w innym miejscu albo inną liczbę razy.
- Przeniesienie `isRefundable` do `Booking` ma sens, ale wymaga `now` jako parametru albo zegara, bo rekord nie zna bieżącej chwili.

## Testy

- `S12EquivalenceTest` - ta sama kwota zwrotu dla start i trzech kroków w siedmiu przypadkach: dokładnie 24 h przed (100%), 24 h bez minuty (50%), w chwili startu (0), rezerwacja nieopłacona, darmowy bilet z promocji, inna promocja i tani bilet, przy którym potrącenie nie schodzi poniżej zera. Osłonę przed `null` sprawdzają przypadki bez promocji (`promo = null`), np. „dokładnie 24 h przed” daje 67.00.

## Efekt

W `step3` `refund` czyta się jak regulamin (`isRefundable`, `cancelledAtLeast24hBefore`), a predykaty mają nazwy z dziedziny. Granice czasu są opisane testem, więc nikt ich nie „poprawi” przy okazji uproszczenia wyrażenia.

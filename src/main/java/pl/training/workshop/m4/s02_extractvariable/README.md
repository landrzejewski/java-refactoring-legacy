# Moduł 4, scena s02. Extract Variable dla złożonego wyrażenia ceny

**Technika:** Extract Variable · **Slajd:** 4.2
**Kod:** `start/TicketPrice.java` · **Test:** `scripts/warsztat.sh test m4/s02` (albo ⌃R w IntelliJ na `S02EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/04-podstawowe-refaktoryzacje.md`, sekcja „Scena s02”

## Teoria

Złożone wyrażenie trudno zrozumieć, bo czytelnik musi sam ustalić znaczenie każdej jego części. Extract Variable (⌥⌘V) przypisuje część wyrażenia do zmiennej lokalnej, której nazwa mówi, co ta część znaczy w dziedzinie: `basePrice`, `vipSeat`, `glassesFee`. Wartość pośrednią widać też w debugerze.

Ruch ma jedną cenę: zmienna jest liczona raz, w miejscu deklaracji. W pierwotnym wyrażeniu ten sam fragment mógł być liczony później, kilka razy albo wcale. Operatory `&&`, `||` i `?:` liczą prawą stronę tylko wtedy, gdy jest potrzebna, i na tym opiera się każda osłona przed `null`. Dla wyrażeń czystych (bez efektów ubocznych, bez czytania czasu) przesunięcie obliczenia niczego nie zmienia. Dla reszty trzeba patrzeć, co dokładnie się zaznacza.

Jeśli to samo wyrażenie ma znaczenie w kilku metodach, lepszym ruchem jest Extract Method (Replace Temp with Query), a nie zmienna.

## Sytuacja

`TicketPrice.price` to jedna instrukcja `return` z ośmioma operatorami `?:`. Cena bazowa zależy od formatu, zniżka od typu biletu, a do tego dochodzą obniżka poranna, dopłata VIP i opłata za okulary 3D:

```java
return (r.format() == 3 ? new BigDecimal("40.00")
                : r.format() == 2 ? new BigDecimal("32.00") : new BigDecimal("25.00"))
        .multiply(BigDecimal.valueOf(100 - (r.type().equals("S") ? 25 : ...)))
        ...
        .add(r.row() != null && r.row() >= 10 ? new BigDecimal("10.00") : BigDecimal.ZERO)
```

Pytanie „skąd 32.00 dla studenta rano na miejscu VIP?” wymaga policzenia całości w głowie. `row` to `Integer`, a `null` oznacza wolną widownię.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m4/s02 0 1` (0 = start).

1. **Extract Variable dla ceny bazowej i zniżki (`step1`).** Powstają `basePrice`, `discountPercent` i `discountedPrice` (mnożenie, dzielenie i zaokrąglenie razem).
   **Dlaczego:** to są pojęcia z cennika, a ich wyrażenia są czyste. Zaokrąglenie zostaje dokładnie w tym samym miejscu obliczeń, więc wynik się nie zmienia.
2. **Extract Variable dla warunków (`step2`).** Powstają `morning`, `vipSeat` i `needsGlasses`. Przy `vipSeat` zaznaczamy całe `r.row() != null && r.row() >= 10`.
   **Dlaczego:** `return` pokazuje teraz, za co jest każda dopłata. Wydzielenie samego `r.row() >= 10` policzyłoby porównanie przed osłoną i przy wolnej widowni rzuciło `NullPointerException`. Krótkie spięcie jest częścią zachowania.
3. **Extract Variable dla kwot (`step3`).** Każde „warunek ? kwota : zero” dostaje nazwę: `morningReduction`, `vipSurcharge`, `glassesFee`.
   **Dlaczego:** ostatnia linia czyta się jak paragon, a kolejność dodawania i odejmowania jest taka sama jak w start.

## Na co uważać

- Wydzielenie jednej strony `&&` albo `||` przed osłoną (`!= null`, `instanceof`, `isEmpty()`). Kod się kompiluje, a wyjątek pojawia się dopiero przy rzadkim przypadku.
- Scalenie dwóch identycznych wyrażeń w jedną zmienną, gdy wyrażenie ma efekt uboczny albo czyta czas. Zmienia się wtedy liczba obliczeń (więcej w scenie s05).
- Nazwa opisująca składnię (`ternary1`, `tmp`) zamiast znaczenia. Taka zmienna nic nie wyjaśnia.

## Testy

- `S02EquivalenceTest.everyStepPricesTicketsTheSameWay` - sześć biletów dla start i trzech kroków: oba boki progów (11:59 i 12:00, rząd 9 i 10), wszystkie formaty i typy oraz dwa przypadki `row = null`.
- `S02EquivalenceTest.extractingTheComparisonWithoutTheNullGuardThrows` - dokumentuje pułapkę z kroku 2: porównanie wydzielone przed osłoną rzuca `NullPointerException`.

## Efekt

Każda część ceny ma nazwę, a kolejność działań i zaokrąglenie są takie same jak w `start`. Liczby nadal są literałami: to temat sceny s03. Wybór ceny bazowej i zniżki mógłby trafić do osobnych metod (scena s04).

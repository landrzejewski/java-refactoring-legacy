# Moduł 3, scena s07. SRP - raport dla dwóch aktorów

**Technika:** Extract Method, rozdzielenie wspólnego helpera, Extract Class · **Slajd:** 3.2 (Zasada jednej odpowiedzialności, SRP: wspólny kod dwóch aktorów)
**Kod:** `start/DailyReport.java` (dane: `Sale.java`) · **Test:** `scripts/warsztat.sh test m3/s07` (albo ⌃R w IntelliJ na `S07EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/03-zasady-dobrego-projektowania.md`, sekcja „Scena s07”

## Teoria

Zasada jednej odpowiedzialności w wersji z „Czystej architektury” brzmi: moduł odpowiada przed jednym i tylko jednym aktorem. Aktor to grupa osób, która może zażądać zmiany, na przykład księgowość albo marketing. Liczba metod nie ma znaczenia. Klasa z dziesięcioma metodami spełnia SRP, jeśli wszystkie zmiany zgłasza jeden aktor, a klasa z dwiema metodami może ją łamać.

Główny mechanizm szkody opisuje Martin: dwaj aktorzy korzystają ze wspólnej metody pomocniczej. Jeden prosi o zmianę, programista poprawia helper, testy tego aktora przechodzą, a liczby drugiego aktora zmieniają się bez jego wiedzy. Do tego zgłoszenia obu działów trafiają do tego samego pliku i kończą się konfliktami przy scalaniu.

Dwie identyczne dziś formuły dwóch aktorów nie są powtórzeniem wiedzy (scena s02). Każda należy do kogoś innego, więc każda może mieć własną kopię.

## Sytuacja

`DailyReport.render` składa raport dla księgowości (przychód brutto i netto według VAT 8% i 23%, „Razem brutto”) i dla marketingu (hit dnia, liczba sprzedanych biletów). Obie części korzystają z jednego helpera:

```java
private BigDecimal revenue(Sale sale) {
    return sale.ticketRevenue().add(sale.barRevenue());
}
...
total = total.add(revenue(sale));                              // księgowość
byTitle.merge(sale.title(), revenue(sale), BigDecimal::add);   // marketing
```

Gdy marketing poprosi „hit dnia licz bez baru”, poprawka `revenue` po cichu zmieni też „Razem brutto” dla księgowości.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m3/s07 0 1` (0 = start).

1. **Extract Method według aktora (`step1`).** Blok „księgowość” trafia do `accountingSection`, blok „marketing” do `marketingSection`, a `render` skleja ich wyniki.
   **Dlaczego:** komentarze nazywały aktorów, teraz nazywają ich metody. Helper `revenue` nadal łączy oba światy.
2. **Rozdzielenie helpera (`step2`).** Kopia `revenue` dostaje nazwę `popularity` i trafia do `marketingSection`. Obie metody mają Javadoc z nazwą aktora.
   **Dlaczego:** świadomie powtarzamy kod, a nie wiedzę. Helper trzeba rozdzielić przed wydzieleniem klas, inaczej skończyłby we wspólnej klasie pomocniczej.
3. **Extract Class (`step3`).** `AccountingSection` dostaje sekcję księgowości z `revenue` i `net`, `MarketingSection` sekcję marketingu z `popularity`. `DailyReport` trzyma obie sekcje i tylko skleja wynik.
   **Dlaczego:** każda klasa ma jednego aktora i jeden powód zmiany. `DailyReport` koordynuje, ale nie zna żadnej polityki.

## Na co uważać

- Dzielenie „po jednej metodzie na klasę” zamiast według aktora. `AccountingSection` ma trzy metody i to jest poprawne.
- Wspólny helper przeniesiony do klasy `ReportUtils` to powrót do problemu.
- Dokument musi być identyczny co do znaku, łącznie z rozstrzyganiem remisu: przy równych kwotach wygrywa pierwszy tytuł alfabetycznie, bo `TreeMap` jest posortowana, a zamiana następuje tylko przy kwocie ściśle większej.

## Testy

- `S07EquivalenceTest` - start i trzy kroki renderują ten sam dokument dla trzech dni: trzy seanse (jeden tytuł dwa razy, sumowanie po tytule), remis dwóch tytułów i dzień bez sprzedaży (zera i „Hit dnia: brak”).

## Efekt

Zmiana definicji hitu dotyka tylko `MarketingSection`, zmiana stawki VAT tylko `AccountingSection`. Koszt to dwie identyczne dziś formuły, powtórzone świadomie, bo należą do różnych aktorów.

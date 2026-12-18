# Moduł 6, scena s16. Form Template Method - raporty CSV i HTML

**Technika:** Form Template Method (Extract Method, Extract Superclass, Pull Up Method) · **Slajd:** 6.12
**Kod:** `start/CsvSalesReport.java`, `start/HtmlSalesReport.java` · **Test:** `scripts/warsztat.sh test m6/s16` (albo ⌃R w IntelliJ na `S16EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s16”

## Teoria

Metoda szablonowa (Template Method) to wzorzec, w którym klasa bazowa zapisuje raz przebieg algorytmu, a podklasy dostarczają tylko kroki, które się różnią. Metoda z przebiegiem to **metoda szablonowa**. Kroki obowiązkowe to **operacje pierwotne** (metody abstrakcyjne). Kroki z domyślną implementacją, które podklasa może nadpisać, to **punkty zaczepienia** (hooki). Baza woła podklasy, a nie odwrotnie.

Refaktoryzacja Form Template Method (Fowler, Kerievsky) prowadzi do tego wzorca od kilku kopii tego samego algorytmu. Najpierw różnice wydziela się do metod o tych samych nazwach, aż metody główne są identyczne. Dopiero identyczną metodę podciąga się do nadklasy. Najtrudniejszy jest pierwszy krok: trzeba ocenić każdą różnicę między kopiami, czy jest przypadkowa, czy celowa.

Kiedy to przesada: gdy kopie są dwie, krótkie i nikt ich nie zmienia, wspólna nadklasa tylko dokłada plik i dziedziczenie. Gdy warianty różnią się w dwóch niezależnych osiach (format i okres rozliczeniowy), podklasa na każdą kombinację mnoży klasy, a lepsza jest Strategia dla każdej osi (slajd 6.12, „Metoda szablonowa a Strategia”). Gdy kolejność kroków się zmienia albo hooków robi się wiele, szkielet przestaje być stały i wzorzec traci sens.

## Sytuacja

`CsvSalesReport.render` i `HtmlSalesReport.render` robią to samo w tej samej kolejności: kopia listy, sortowanie po godzinie, nagłówek, wiersze z sumowaniem biletów i kwot, stopka z sumą. Kod jest zapisany inaczej (w HTML strumień zamiast `sort`, `sum` i `count` zamiast `total` i `tickets`), więc duplikacja nie rzuca się w oczy.

```java
for (Sale sale : sales.stream().sorted(Comparator.comparing(Sale::time)).toList()) {   // HTML
...
sorted.sort(Comparator.comparing(Sale::time));                                          // CSV
```

Naprawdę różne są tylko trzy fragmenty: nagłówek, format wiersza (CSV bierze tytuł z `;` w cudzysłów, HTML zamienia `&` i `<`) i stopka. Każda zmiana wspólnej reguły, np. pominięcie zwrotów przy sumie, wymaga dziś dwóch identycznych poprawek.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s16 0 1` (0 = start).

1. **Extract Method na różnicach (`step1`).** W obu raportach różnice trafiają do prywatnych metod `header()`, `row(Sale)` i `footer(int, Money)` o tych samych nazwach i sygnaturach. `render` w HTML przepisujemy na ten sam kształt co w CSV: kopia listy i `sort` zamiast strumienia (mały Substitute Algorithm), te same nazwy zmiennych.
   **Dlaczego:** Pull Up Method wolno zrobić tylko dla metod identycznych. Po tym kroku `render` obu klas jest taki sam znak w znak. Zamiana strumienia na `sort` jest bezpieczna, bo oba sposoby sortują stabilnie. Wynik raportów się nie zmienia.
2. **Extract Superclass i Pull Up Method (`step2`).** Powstaje abstrakcyjna `SalesReport` z `public final String render(List<Sale>)` i trzema metodami `protected abstract`. Raporty dziedziczą po niej, tracą własny `render`, a ich metody formatujące dostają `@Override` i widoczność `protected`.
   **Dlaczego:** sortowanie i sumowanie są teraz w jednym miejscu. `final` chroni kolejność kroków przed podklasą. Nowy format to nowa podklasa z trzema metodami.

## Na co uważać

- Różnice między kopiami oceniaj po kolei. Tu wszystkie poza tekstami formatu są przypadkowe. W prawdziwym kodzie jedna kopia może np. pomijać pozycje zerowe i to bywa celowe.
- Nie wołaj metod przeznaczonych do nadpisania z konstruktora bazy: wykonają się, zanim podklasa ustawi swoje pola.
- `final` na metodzie szablonowej jest tu darmowe, bo wcześniej nie było hierarchii. W opublikowanej bibliotece dodanie `final` do metody, którą klienci już nadpisują, łamie ich kod.
- Escapowanie tytułu należy do formatu (`row`), a nie do szkieletu. CSV nie podwaja cudzysłowów w tytule - to istniejące zachowanie i zostaje, bo zmieniamy strukturę, nie wynik.

## Testy

- `S16EquivalenceTest` - `start`, `step1` i `step2` dają ten sam tekst CSV i HTML (sklejone) dla nieposortowanej sprzedaży z tytułem zawierającym `&` i `;` oraz dla pustej sprzedaży (sam nagłówek i suma 0.00).
- `S16SolutionTest` - `render` w `SalesReport` jest `final`, a nowy format (Markdown, klasa anonimowa w teście) powstaje z trzech metod i korzysta z gotowego szkieletu.

## Efekt

Szkielet raportu jest w `SalesReport`, a `CsvSalesReport` i `HtmlSalesReport` to tylko formatowanie. Zmiana reguły sortowania lub sumowania to jedna zmiana w jednym miejscu, a nowy format to jedna klasa. Ceną jest dziedziczenie: format wybiera się raz, przy tworzeniu obiektu, a nowa operacja pierwotna wymaga zmiany wszystkich podklas.

# m6/s03 – Status zamówienia jako liczba: klasa zamiast kodu typu

**Slajdy:** 6.3 (Kod typu i obsesja typów prostych · Klasa zamiast kodu typu · Trwały zapis kodu i odmiany tej refaktoryzacji) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Replace Type Code with Class (Fowler, wyd. 1; Kerievsky)
**Kod:** `start/Order.java`, `start/OrderRowMapper.java`, `start/OrderCsvExport.java`, `start/PaymentService.java` · kontrakt (nie zmieniaj): `OrderRecords`, konstruktor `BackOffice()`
**Test:** `scripts/warsztat.sh test m6/s03` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Kod typu (type code) to liczba albo napis, którego dopuszczalne wartości oznaczają kategorie z dziedziny, np. status zamówienia `1`, `2`, `3`. To szczególny przypadek obsesji typów prostych. Kompilator nie odróżnia statusu od innej liczby, więc `setStatus(42)` się kompiluje, a zamiana miejscami dwóch argumentów `int` przejdzie bez błędu. Wiedza o kodach jest rozproszona po metodach, które je sprawdzają.

Refaktoryzacja zastępuje kod własnym typem, którego wartościami są tylko dopuszczalne kategorie. Dla zamkniętego zbioru jest nim `enum`. Mechanika:

1. typ, którego wartości przechowują dotychczasowe numery;
2. zmiana typu pola, a liczby tłumaczone na granicy klasy;
3. klienci przełączani pojedynczo;
4. reguły zależne wyłącznie od kodu (etykieta) przeniesione do typu.

Trwały zapis: wartość zapisuje się przez jawnie nadany kod (`code`). `ordinal()` zmienia znaczenie danych po dodaniu wartości w środku listy, a `name()` wiąże format danych z nazwą w kodzie. Kod tłumaczy się na typ **raz, przy odczycie z zewnątrz**. Nowy typ może zmienić zachowanie dla błędnych danych, a taka zmiana wymaga osobnej decyzji i testu.

Odmiany: gdy wartości pochodzą z bazy albo konfiguracji, stosuje się klasę z kontrolowanym tworzeniem instancji. Gdy od kodu zależy zachowanie, a nie tylko dane, kolejnym krokiem są podklasy (6.2), Stan (6.7) albo Strategia (6.1).

## Sytuacja

```java
public static final int NEW = 1, PAID = 2, SHIPPED = 3;
public void setStatus(int status) { this.status = status; }      // przyjmie także 42 i -1

public static String label(int status) {
    return switch (status) { case 1 -> "Nowe"; case 2 -> "Opłacone"; default -> "Wysłane"; };
}
```

Liczbę zapisują trzy klasy: `OrderRowMapper` (kolumna `status` w bazie), `OrderCsvExport` (plik dla księgowości) i `PaymentService` (porównanie ze stałą). Biznes chce dodać status „W kompletacji” między opłaconym a wysłanym. Dziś trzeba odszukać każde miejsce, które porównuje liczby, a etykieta po cichu nazwie nowy status „Wysłane”.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s03 0 1`.

0. **Najpierw granice.** `OrderRecordsContractTest` sprawdza dokładny CSV dla kodów 1, 2, 3, liczbę zapisaną w wierszu po opłaceniu i zachowanie dla kodu 42.
1. **Typ z kodami legacy (`step1`).** `OrderStatus` ma wartości `NEW(1)`, `PAID(2)`, `SHIPPED(3)`, metodę `code()` i `fromCode(int)`. Nikt go jeszcze nie używa.
   **Dlaczego:** najmniejszy element wzorca, który na pewno nie zmienia zachowania. Tu zapada decyzja o trwałym formacie: jawny kod zamiast `ordinal()`.
2. **Typ pola z tłumaczeniem na granicy klasy (`step2`).** `Order` przechowuje `OrderStatus`, ale konstruktor i setter dalej przyjmują `int`, a getter zwraca `int`. Klienci się nie zmieniają.
   **Dlaczego:** zmiana typu pola jest ukryta za dotychczasowym interfejsem klasy. Jeśli coś pęknie, wiadomo, że winna jest translacja.
3. **Klienci na nowy typ (`step3`).** Mapper tłumaczy kod przy odczycie (`fromCode`) i zapisuje `code()`. Eksport pisze `code()`, a `PaymentService` porównuje wartości typu. Stałe `int` i setter z `int` znikają, więc `setStatus(42)` już się nie kompiluje.
   **Dlaczego:** kod tłumaczy się raz, na granicy systemu. W środku krąży już tylko typ.
4. **Etykieta do typu (`step4`).** `OrderStatus(code, label)` jak na slajdzie, a `switch` po liczbach znika z `Order`.
   **Dlaczego:** reguła zależna wyłącznie od kodu należy do typu. Nowy status to jedna linia w `enum`, z kodem i etykietą.

## Na co uważać

- **`ordinal()` albo `name()` w zapisie.** Eksport z `ordinal()` napisze 0, 1, 2, a `name()` w wierszu bazy zapisze `PAID` zamiast 2. Kompilator nie protestuje, bo oba są „jakimś” kodem. Łapią to `exportWritesLegacyCodesAndLabels` i `markPaidWritesCodeTwo` (próba: `name()` w `step3/OrderRowMapper` daje `status=PAID`).
- **Rzucanie wyjątku dla nieznanego kodu to zmiana zachowania.** Slajd pokazuje `fromCode` z `orElseThrow`. W start kod 42 ma etykietę „Wysłane” i tak zostaje we wszystkich wariantach (`unknownCodeIsLabelledShipped`). Decyzja, czy odrzucać takie wiersze, należy do właściciela danych i wymaga osobnego commitu z testem.
- **Krok 2 zmienia jednak zachowanie dla błędnych danych. To już nie refaktoryzacja.** `enum` nie przechowa wartości 42, więc od kroku 2 wiersz z kodem 42 wraca z eksportu jako `3`. Test `unknownCodeInExport` opisuje to hookiem `keepsUnknownCodeAsIs()`, nadpisanym w `Step2Test`…`Step4Test`. W projekcie zrobilibyśmy to osobnym commitem **przed** zmianą typu pola: najpierw decyzja „nieznany kod = 3”, z testem, potem czysta refaktoryzacja. Alternatywy: odrzucić wiersz (`orElseThrow`) albo najpierw naprawić dane w bazie. Uwaga: jeśli po `scripts/warsztat.sh jump m6/s03 2` uruchomisz `StartTest` (np. w IntelliJ), pokaże on ten jeden test na czerwono, i dobrze, bo to sygnał zmiany zachowania. `scripts/warsztat.sh test m6/s03` pomija wtedy `StartTest` i sprawdza `start` testem `Step2Test`.
- **Klienci po jednym.** Krok 2 jest bezpieczny tylko dlatego, że interfejs `Order` się nie zmienia. Zmiana typu pola i wszystkich klientów naraz daje duży, trudny do przejrzenia diff.
- **Gdy wartości przychodzą z bazy** (np. statusy definiowane przez administratora), `enum` nie wystarczy. Wtedy stosuje się klasę z kontrolowanym tworzeniem instancji.

## Testy

- `OrderRecordsContractTest` (abstrakcyjny) ma dwie grupy `@Nested`:
  - kody legacy na granicach: dokładny CSV i dokładny wiersz po opłaceniu;
  - nieznany kod: etykieta we wszystkich wariantach oraz zapis z hookiem `keepsUnknownCodeAsIs()`.
- `StartTest` i `Step1Test` używają domyślnego hooka (`true`). `Step2Test`…`Step4Test` nadpisują go (`false`), bo od kroku 2 pole ma typ wyliczeniowy.

## Efekt

Status „W kompletacji” to jedna wartość `OrderStatus` z kodem 4 i etykietą. Kompilator pilnuje, żeby do statusu trafił status, a format w bazie i w CSV zostaje taki, jakiego oczekują baza i księgowość.

## Pytanie kontrolne

Dlaczego wartości `enum` nie zapisuje się w bazie przez `ordinal()`? Co się stanie z danymi, gdy ktoś doda `PACKING` między `PAID` a `SHIPPED`?

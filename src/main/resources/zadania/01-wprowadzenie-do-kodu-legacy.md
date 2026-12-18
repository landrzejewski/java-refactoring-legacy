# Część 1. Wprowadzenie do pracy z kodem legacy – zadania dla uczestników

Sceny prowadzącego: `src/main/java/pl/training/workshop/m1/` ([README modułu](../../java/pl/training/workshop/m1/README.md)). Każde ćwiczenie ma kod `start/` (Twój), rozwiązanie wzorcowe `solution/` i wspólny test kontraktowy. Pracuj w `start/`, po każdym kroku uruchamiaj `StartTest`.

Zasady na całą część:

- **Test pominięty (skipped) to nie błąd.** Oznacza „jeszcze nie sprawdzone”, bo w `start` brakuje Twojej części (ustaleń, decyzji, wyodrębnionej funkcji). Ćwiczenie jest gotowe, gdy `StartTest` nie ma testów pominiętych ani czerwonych.
- **Defekt, który znajdziesz, utrwalasz testem, a nie naprawiasz.** Naprawa to zmiana zachowania: osobna decyzja, osobny test, osobny commit.

## Zadania do scen

### s01 – Definicja kodu legacy, defekt, zapach, dług, ryzyko, ograniczenie

**Ćwiczenie:** dopisz testy charakteryzujące granic 14/15 i 30/31 dni dla `ReturnsDesk`. Pięć obserwacji z przeglądu działu zwrotów zamień na `Finding` z rodzajem i dowodem ([ex01_returns_findings](../../java/pl/training/exercises/m1/ex01_returns_findings/README.md)).

1. Dlaczego test charakteryzujący musi przechodzić na `start`, nawet jeśli opisuje błąd? Co by znaczył test, który na `start` jest czerwony?
2. Co by się stało, gdyby w kroku 2 sceny dopisać dostawę do podstawy VAT „przy okazji”? Kto powinien o tym zdecydować i które testy by się zmieniły?
3. Dlaczego skopiowana reguła rabatu jest zapachem, a nie defektem? Co musiałoby się stać, żeby stała się defektem, a co, żeby stała się długiem?

### s02 – Koszt zmiany i pętla informacji zwrotnej

**Ćwiczenie:** wyodrębnij opłatę za kompletację z `DispatchJob.run()` do statycznej czystej funkcji i podaj ją w hooku `fee()`. Pięć pominiętych testów ma się uruchomić ([ex02_picking_fee](../../java/pl/training/exercises/m1/ex02_picking_fee/README.md)).

1. Dlaczego po kroku 1 sceny (Extract Method do metody prywatnej) testy reguły nadal są pominięte? Co dokładnie zmienił krok 2?
2. Co by się stało, gdyby przy nazywaniu stałej `BULK_THRESHOLD` zmienić `>` na `>=`, „bo regulamin mówi o 10”? Który test to wykryje i dlaczego to dobrze?
3. Zapisy „`lineTotal × 0,95` zaokrąglone do grosza” i „`lineTotal` minus zaokrąglone do grosza `lineTotal × 0,05`” wyglądają na równoważne. Dla jakiej kwoty dają różne wyniki i dlaczego?

### s03 – Dług techniczny i rejestr długu

**Ćwiczenie:** uzupełnij pozycję rejestru dla progu darmowej dostawy zapisanego w dwóch miejscach, sprawdź decyzję `decide()`, a potem spłać dług, podmieniając kopie po jednej ([ex03_free_shipping_debt](../../java/pl/training/exercises/m1/ex03_free_shipping_debt/README.md)).

1. Dlaczego pozycja z odsetkami 10 dni na zmianę, ale bez planowanych zmian, dostaje `TOLERATE`? Co na tej podstawie wiadomo o długu w nieużywanej części systemu?
2. Po co test zgodności kopii (ograniczenie), skoro zaraz kopie zostaną połączone (spłata)?
3. Dlaczego `10 - paidOrders` w banerze to czwarta kopia reguły, choć nie zawiera ani `0.05`, ani porównania?

### s04 – Zapachy kodu

**Ćwiczenie:** wypisz zapachy `ShipmentDesk.createShipment(street, city, zip, fragile, express, weight)` w tabeli z grupą Mäntyli i zmianą, którą utrudniają. Wprowadź obiekt parametru `Address` ([ex04_shipment_address](../../java/pl/training/exercises/m1/ex04_shipment_address/README.md)).

1. Dlaczego VIP z koszykiem 485 zł i dostawą express dostaje rabat? Jaki naiwny ruch przy wyodrębnianiu wyceny to zepsuje?
2. Dlaczego zmiana `double` na `BigDecimal` nie jest refaktoryzacją, choć usuwa zapach „obsesja typów prostych”?
3. Co by się stało, gdyby walidację kodu pocztowego przenieść do konstruktora `Address`? Kiedy taka zmiana jest uzasadniona?

### s05 – Metryki

**Ćwiczenie:** policz LCOM klasy zaplecza sklepu, znajdź grupy metod na wspólnych polach i wybierz cel refaktoryzacji z rankingu punktów zapalnych. Uzasadnij wybór liczbami ([ex05_choose_target](../../java/pl/training/exercises/m1/ex05_choose_target/README.md)).

1. Dlaczego klauzula strażnicza w kroku 1 obniża złożoność poznawczą, ale nie zmienia V(G)? Ile testów potrzeba przed krokiem i po nim?
2. Dlaczego ścieżki bazowe (poza drugą) używają kwoty dokładnie 100,00, a nie 50,00, skoro pokrycie byłoby takie samo? Czy wystarczyłoby zmienić kwotę tylko w ścieżce 1?
3. Dlaczego najbardziej złożony plik w repozytorium nie jest punktem zapalnym? Kiedy powinien nim zostać?

### s06 – Przyczyny pogarszania się jakości kodu

**Ćwiczenie:** w `NotificationComposer` przenieś regułę przedsprzedaży do właściciela, scal dwie kopie limitu 160 znaków w regułę z własnym testem i opisz mechanizm, który wytworzył kopię ([ex06_notification_patches](../../java/pl/training/exercises/m1/ex06_notification_patches/README.md)).

1. Dlaczego zespół koszyka racjonalnie skopiował dopłatę świąteczną zamiast jej użyć? Co w kroku 3 zmienia ten rachunek?
2. Co by się stało, gdyby po przeniesieniu reguły B2B do `CustomerPricingPolicy` ryczałt tylko podstawiał koszt bazowy, a dopłaty liczyły się dalej?
3. Dlaczego rozjazd „szacunek w koszyku aplikacji pokazuje 14,99 zł, a kasa 0,00 zł” zostaje utrwalony, a nie naprawiony w tej scenie?

### s07 – Refaktoryzacja, przepisanie, strategie pośrednie

**Ćwiczenie:** napisz test luki między starą drukarką etykiet a dostarczonym przepisaniem i zapisz decyzję-hipotezę: trzy strategie, eksperyment z limitem czasu, warunki przerwania. Wykonaj refaktoryzację lokalną ([ex07_label_printer](../../java/pl/training/exercises/m1/ex07_label_printer/README.md)).

1. Dlaczego na zwykłej fakturze obie implementacje są zgodne i co z tego wynika dla szacunku „przepisanie zajmie weekend”?
2. Jakie ryzyko niesie opakowanie interfejsem (krok 3) i co w `LegacyInvoiceCalculation` przed nim chroni?
3. Co musi się stać z listą `LOST_RULES`, zanim zespół przełączy `InvoiceCalculation` na nową implementację? Jaki warunek przerwania byś ustalił?

## Quiz: obserwacja → rodzaj ustalenia i postępowanie

Dla każdej obserwacji wskaż rodzaj (defekt, zapach, dług, ryzyko, ograniczenie) i postępowanie ze slajdu 1.1.

| Obserwacja | Rodzaj | Postępowanie |
| --- | --- | --- |
| Rabat naliczany od 11 sztuk, regulamin mówi o 10. | | |
| Metoda ma sześć parametrów, w tym trzy `String` obok siebie. | | |
| Stawka VAT 23% wynika z ustawy. | | |
| Reguła rabatu w trzech klasach; dwie ostatnie zmiany rabatu spowodowały błędy. | | |
| Rozliczenia z dostawcami zna jeden programista, który odchodzi za kwartał. | | |
| Biblioteka w wersji sprzed trzech lat, wspierana i wystarczająca. | | |
| Klasa ma złożoność 90 i od roku nikt jej nie zmienił. | | |

<details>
<summary>Odpowiedzi</summary>

1. defekt, bo kod narusza regulamin (naprawa i test, osobna decyzja właściciela cennika); slajd 1.2 podaje ten sam przykład jako ryzyko funkcjonalne, bo regułę zna tylko kod;
2. zapach (zbadać w kontekście planowanych zmian);
3. ograniczenie (izolacja);
4. dług z dowodem odsetek (spłata, jeśli zmiany są częste);
5. ryzyko wiedzy (ocena prawdopodobieństwa i skutków, testy jako zapis wiedzy);
6. nie jest długiem (sam wiek nie wystarcza);
7. zapach albo dług bez odsetek (tolerowanie lub obserwacja, nie hotspot).

</details>

## Pytania kontrolne (część 10, „Pytania kontrolne: części 1-3”)

1. Dlaczego wiek kodu nie decyduje o tym, czy jest to kod legacy? (s01)
2. Czym różnią się kapitał i odsetki długu technicznego? (s03)
3. Czy pełne pokrycie linii oznacza dobre testy? (s05)
4. Czy test charakteryzujący potwierdza zgodność z wymaganiami? (s01, s02, s04)
5. Kiedy nie należy łączyć dwóch identycznych fragmentów kodu? (s03, s06)

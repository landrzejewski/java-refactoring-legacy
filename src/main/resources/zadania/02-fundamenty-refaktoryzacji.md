# Część 2. Fundamenty refaktoryzacji – zadania dla uczestników

Sceny prowadzącego: `src/main/java/pl/training/workshop/m2/` ([README modułu](../../java/pl/training/workshop/m2/README.md)). Każde ćwiczenie ma:

- kod `start/`, nad którym pracujesz;
- rozwiązanie wzorcowe `solution/`;
- wspólny test kontraktowy.

Pracuj w `start/` i po każdym kroku uruchamiaj `StartTest`.

Zasady na całą część:

- **Zielony zestaw nie znaczy „chroniony”.** Po napisaniu testu zepsuj na chwilę kod (np. `>` na `>=`) i sprawdź, że test pada. Przywróć kod.
- **Błąd, który znajdziesz, utrwalasz testem z nazwą mówiącą o rozbieżności, a nie naprawiasz.** Naprawa to zmiana zachowania: osobna decyzja, osobny test, osobny commit.
- **Test pominięty (skipped) to nie błąd.** Oznacza, że wariant nie ma jeszcze szwu, przez który test mógłby go sprawdzić.
- **Część ćwiczeń zawiera testy wzorcowe** (np. grupa `DueDate`, `EnrollmentContractTest`, `ShippingFeeCases.FULL`). Napisz najpierw własne, a dopiero potem porównaj.

## Zadania do scen

### s01 – Definicja refaktoryzacji i zachowanie obserwowalne

**Ćwiczenie:** wypełnij tabelę skutków obserwowalnych `RefundService.refund()`, znajdź test dla każdego wiersza (dopisz brakujący), potem podziel metodę przez Extract Method ([ex01_refund_effects](../../java/pl/training/exercises/m2/ex01_refund_effects/README.md)).

1. IDE uznaje zmianę nazwy pola `totalGross` na `grossTotal` za bezpieczną. Dlaczego nie jest refaktoryzacją? Który test to wykrywa i co zobaczyłby system księgowy?
2. Co by się stało, gdyby w kroku 3 `ReceiptMailer` sam szukał adresu klienta w `OrderBook`? Typ i komunikat wyjątku byłyby te same. Co by się zmieniło?
3. Ujednolicenie `String.format("%.2f", …)` na `Locale.ROOT` wygląda na porządek. Dlaczego to nie jest część refaktoryzacji i jak wprowadzić je poprawnie?

### s02 – Dwa kapelusze i małe kroki

**Ćwiczenie:** przeprowadź regułę „podwójne punkty w weekend” przez pełny cykl: refaktoryzacja przygotowawcza, czerwony test, funkcja, porządki. Każdy etap to osobny commit ([ex02_loyalty_weekend](../../java/pl/training/exercises/m2/ex02_loyalty_weekend/README.md)).

1. Dlaczego test `knownBug_weightTruncated` oczekuje 16.99, skoro regulamin mówi o 18.99? Co musi się wydarzyć, żeby ten test się zmienił, i w którym commicie?
2. Co by się stało, gdyby w kroku 1 sceny zmienić nazwę klasy `CourierTracking` poleceniem „Rename” w IDE? Dlaczego kompilator tego nie wykryje?
3. Dlaczego w kroku 3 nie wolno „ujednolicić” progu paczkomatu (`> 200`) z progami pozostałych przewoźników (`>=`)? Który test to wykryje?

### s03 – Miejsce zmiany, miejsce testowania, test zachowania

**Ćwiczenie:** zastąp test terminu płatności wołający prywatne `dueDate` przez refleksję testami przez wystawioną fakturę, sprawdź ich czułość, potem wyodrębnij `PaymentTerms` ([ex03_invoice_due_date](../../java/pl/training/exercises/m2/ex03_invoice_due_date/README.md)).

1. Po kroku 2 sceny test liczący wywołania `VatRates` pęka, a wszystkie testy zachowania przechodzą. Czy to regresja? Co z tym testem zrobić?
2. Bez przypadku „dokładnie 200.00” zestaw jest zielony także dla mutanta `>=`. Jakie przypadki dobrać, żeby chronić każdą granicę w kodzie?
3. Kiedy liczba wywołań współpracownika należy do zachowania obserwowalnego? Podaj przykład, w którym test liczący wywołania jest właściwy.

### s04 – Piramida testów i strategia dla kodu legacy

**Ćwiczenie:** dla punktu końcowego rezerwacji magazynowej wyodrębnij regułę (testy jednostkowe) i plik stanów (test integracyjny), a potem odchudź testy szerokie do okablowania i walidacji żądania ([ex04_stock_reservation](../../java/pl/training/exercises/m2/ex04_stock_reservation/README.md)).

1. Test „zapisz i odczytaj” na repozytorium CSV przechodzi, a księgowość zgłasza zamienione kolumny. Dlaczego ten test nie mógł tego wykryć i jaki test by wykrył?
2. Co by się stało, gdyby w kroku 4 usunąć testy systemowe przed powstaniem `Step4ComponentTest`? Których zachowań nic by wtedy nie chroniło?
3. Dlaczego jeden test okablowania zostaje, choć wszystkie części mają węższe testy?

### s05 – Obiekty zastępcze

**Ćwiczenie:** zastąp przemockowany test zapisu do programu lojalnościowego testami w rolach (fake bazy, szpieg SMS), napisz test kontraktowy bazy dla fake'a i pliku, uporządkuj `enroll` ([ex05_loyalty_enrollment](../../java/pl/training/exercises/m2/ex05_loyalty_enrollment/README.md)).

1. Przemockowany test jest zielony dla serwisu, który zapisuje kwotę netto zamiast brutto. Dlaczego? Który test w rolach to wykrywa i jakim rodzajem weryfikacji?
2. Dlaczego bramka płatności jest jedynym mockiem w teście ze slajdu, a repozytorium jest fake'iem? Jaka reguła za tym stoi?
3. Krok 2 sceny usuwa ponowny odczyt zamówienia z repozytorium. Dlaczego ten ruch jest bezpieczny dopiero po teście kontraktowym repozytorium?

### s06 – Pokrycie kodu i testy mutacyjne

**Ćwiczenie:** zabij pięć mutantów `ShippingFeePolicy` (trzy z nich przeżywają przypadki startowe, choć te dają 100% pokrycia linii i gałęzi), wskaż mutanta równoważnego, potem przeprowadź Decompose Conditional ([ex06_shipping_fee_mutants](../../java/pl/training/exercises/m2/ex06_shipping_fee_mutants/README.md)).

1. Test `refund(40, 100.00)` bez asercji daje 100% pokrycia linii. Ile mutantów zabija i dlaczego?
2. Co by się stało, gdyby w kroku 1 sceny guard clause `> 30` postawić przed `requireNonNull`? Który test to wykryje?
3. Zespół ustala próg 80% pokrycia dla całego systemu. Jakie zachowanie zespołu ten próg nagradza i co zaproponować zamiast niego?

### s07 – Testy charakteryzujące i wynik wzorcowy

**Ćwiczenie:** zabezpiecz eksport manifestu wysyłek wynikiem wzorcowym z maską znacznika czasu i ustalonym `Locale`, przeczytaj plik przed zatwierdzeniem, potem wprowadź szwy `Clock` i `Locale` i zdejmij maskę ([ex07_manifest_golden_master](../../java/pl/training/exercises/m2/ex07_manifest_golden_master/README.md)).

1. Dlaczego `Pricing` w kroku 2 nadal daje rabat od 11 sztuk, skoro regulamin mówi o 10? Które trzy testy by to wykryły?
2. Dlaczego test równoważności porównuje obie implementacje z literałami, a nie tylko ze sobą nawzajem?
3. Co by się stało, gdyby stary konstruktor raportu odczytywał `Locale.getDefault()` raz, w konstruktorze? Który test to wykrywa?

### s08 – Szwy i rozrywanie zależności

**Ćwiczenie:** wprowadź trzy szwy do `NightlyStockReorder` (baza, zegar, wysyłka EDI) tymi samymi ruchami co w scenie, zachowując konstruktor bezargumentowy i czas życia połączenia ([ex08_stock_reorder](../../java/pl/training/exercises/m2/ex08_stock_reorder/README.md)).

1. Dlaczego w kroku 1 wyodrębniamy całe `new SalesDatabase().salesOf(day)`, a nie samo `new SalesDatabase()`?
2. Co by się stało, gdyby konstruktor przyjmował gotowe `SalesSource` zamiast `Supplier<SalesSource>`? Który test to wykryje?
3. Dlaczego podklasa testowa z kroku 1 to rozwiązanie przejściowe, a nie docelowe? Co ją zastępuje i kiedy wolno ją usunąć?

## Quiz: czy to jest refaktoryzacja?

Na podstawie slajdu 2.1 („Refaktoryzacja a inne rodzaje zmian”) wskaż, czy zmiana jest refaktoryzacją, i podaj powód.

| Zmiana | Refaktoryzacja? | Powód |
| --- | --- | --- |
| Zmiana nazwy zmiennej lokalnej `t` na `gross`. | | |
| Zmiana nazwy pola, z którego refleksja buduje nagłówek CSV. | | |
| Zamiana `(int) weightKg` na `Math.ceil(weightKg)` zgodnie z regulaminem. | | |
| Wyodrębnienie obliczenia brutto do metody `computeGross`. | | |
| Zamiana kwot z `double` na `BigDecimal`. | | |
| Pamięć podręczna stawek VAT na 24 godziny. | | |
| Przeniesienie wysyłki maila przed obciążenie karty. | | |
| Liczenie brutto na pozycję zamiast od sumy netto (bez zaokrąglania pozycji). | | |
| Usunięcie publicznego konstruktora bezargumentowego używanego przez harmonogram przez refleksję. | | |

Odpowiedzi:

1. tak, struktura wewnętrzna;
2. nie, nazwa jest częścią formatu danych;
3. nie, celowo zmienia wynik;
4. tak;
5. zwykle nie, część wyników różni się o grosz;
6. nie, to optymalizacja, która może zwracać nieaktualne dane;
7. nie, kolejność skutków należy do zachowania;
8. tak, ale tylko dlatego, że mnożenie `BigDecimal` jest dokładne. Liczba wywołań `TaxRates` się zmienia, a wynik nie;
9. nie, konstruktor należy do kontraktu z harmonogramem, który sięga po niego przez refleksję. Kompilator tego użycia nie widzi.

## Pytania kontrolne (część 10, pytania 3–5)

1. Czy pełne pokrycie linii oznacza dobre testy? (s06, ex06)
2. Czym stub różni się od mocka? (s05, ex05)
3. Czy test charakteryzujący potwierdza zgodność z wymaganiami? (s07, ex07; także `knownBug_*` w s02)

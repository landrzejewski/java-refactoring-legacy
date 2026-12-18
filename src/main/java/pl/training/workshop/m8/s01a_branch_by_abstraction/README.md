# m8/s01a – Nowy cennik dostawy bez długiej gałęzi: gałąź w kodzie

**Slajdy:** 8.1 (Zmiana przyrostowa a przepisanie systemu · Wdrożenie, wydanie i ciągła integracja · Elementy wspólne technik migracji · Gałąź w kodzie (Branch by Abstraction) · Przebieg i ograniczenia gałęzi w kodzie)
**Technika:** gałąź w kodzie / Branch by Abstraction (P. Hammant, M. Fowler), odwrócenie zależności rozłożone w czasie (punkt 3.2)
**Kod:** `start/CheckoutService.java` · kontrakt (nie zmieniaj): `Checkout`, `Cart`, `CartLine`, `Quote`, konstruktor `CheckoutService(Properties config)`
**Test:** `scripts/warsztat.sh test m8/s01a` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Przepisanie systemu przez cały okres budowy nie daje użytkownikom żadnej korzyści. Do tego ukryte reguły wychodzą na jaw dopiero po przełączeniu. Zmiana przyrostowa wymienia system po kawałku, a każdy kawałek trafia na produkcję.

Wdrożenie (deployment) to umieszczenie kodu na produkcji. Wydanie (release) to udostępnienie zmiany użytkownikom. Gdy je rozdzielimy, niedokończony kod może leżeć w głównej gałęzi w stanie wyłączonym. Na tym opiera się ciągła integracja i praca na głównej gałęzi (trunk-based development). Długo żyjąca gałąź w gicie kosztuje tym więcej, im dłużej istnieje.

Każda migracja przyrostowa ma pięć elementów, które ustala się przed startem:

- **szew:** gdzie kod wybiera ścieżkę;
- **przełącznik:** jak zmienia się wybór i kto o nim decyduje;
- **sygnał poprawności:** po czym poznamy, że nowa ścieżka działa;
- **okno wycofania:** do kiedy powrót jest bezpieczny;
- **usunięcie elementów przejściowych:** ten element pomija się najczęściej.

Gałąź w kodzie (Branch by Abstraction) przebiega w czterech krokach:

1. Abstrakcja, a za nią stary kod przeniesiony bez poprawek.
2. Wszyscy klienci przełączeni na abstrakcję. Zachowanie się nie zmienia.
3. Nowa implementacja i przełącznik ustawiony domyślnie na starą.
4. Przełączenie, obserwacja, a po zamknięciu okna wycofania usunięcie starej implementacji i przełącznika.

Abstrakcję projektuje się w typach docelowych. Interfejs w typach starego kodu przenosi jego problemy do nowej implementacji.

## Sytuacja

`CheckoutService.quote(cart)` liczy koszt dostawy w środku metody, na `double`, według cennika przewoźnika z 2019 roku:

```java
double kg = grams / 1000.0;
double fee;
if (items.doubleValue() >= 200) {
    fee = 0;
} else if (kg <= 1) {
    fee = 9.99;
} ...
fee = Math.round(fee * 100) / 100.0;
```

Od nowego roku obowiązuje nowy cennik:

- darmowa dostawa od 250 zł;
- inne progi wagi;
- droższy ekspres.

Nie ma gdzie postawić drugiego cennika obok pierwszego. Jedyne wyjścia to długa gałąź w gicie albo „wielki dzień przełączenia”.

## Kroki

Różnicę między krokami pokazuje `scripts/warsztat.sh diff m8/s01a 0 1` (0 = start).

0. **Przeczytaj `ShippingEngineContractTest`.** Każdy przypadek ma dwa oczekiwane koszty: LEGACY i RULES. Tabela w Javadoc mówi, który cennik obowiązuje w danym wariancie i ustawieniu. Przypadki graniczne (200,00 zł, 1000/1001 g, 5000/5001 g, ekspres 29,89) to zachowanie starego kodu, którego nie wolno „poprawić” przy przenoszeniu.
1. **Abstrakcja i stary kod za nią (`step1`).** Powstają interfejs `ShippingFeeCalculator.feeFor(Shipment)` w `BigDecimal` i rekord `Shipment` (wartość towarów, gramy, ekspres). Obliczenie przechodzi bez zmian do `LegacyShippingFee`, razem z `double`, progiem `>= 200` i `Math.round`. `CheckoutService` (jedyny klient) woła już interfejs.
   **Dlaczego:** to kroki 1 i 2 ze slajdu. Klient przestaje zależeć od konkretnej implementacji, a zachowanie zostaje to samo. Typy docelowe są tylko na granicy, a `double` zostaje w środku starej implementacji.
2. **Nowa implementacja i przełącznik domyślnie LEGACY (`step2`).** Powstaje `RulesShippingFee`: tabela progów w `BigDecimal`. Enum `ShippingEngine {LEGACY, RULES}` i `switch` w konstruktorze czytają `shipping.engine` z konfiguracji. Brak klucza oznacza `LEGACY`.
   **Dlaczego:** nowy kod jest wdrożony, ale nie wydany. Integruje się z główną gałęzią codziennie, a klienci go nie widzą, dopóki ktoś nie zmieni konfiguracji. Komentarz przy enumie podaje właściciela i warunek usunięcia.
3. **Przełączenie (`step3`).** Domyślną wartością jest `RULES`. Ustawienie `LEGACY` zostaje jako okno wycofania: powrót do starych cen wymaga jednej wartości w konfiguracji, bez scalania i ponownego wdrażania.
   **Dlaczego:** to już nie refaktoryzacja, tylko świadoma zmiana zachowania: osobny commit i osobny test. Testy sprawdzają oba tryby.
4. **Usunięcie elementów przejściowych (`step4`).** Znikają `LegacyShippingFee`, `ShippingEngine` i odczyt `shipping.engine`. Abstrakcja zostaje jako szew dla testów i przyszłych zmian.
   **Dlaczego:** migracja kończy się dopiero wtedy, gdy z kodu zniknie wszystko, co służyło okresowi przejściowemu. Przełącznik bez właściciela zostałby na zawsze.

## Na co uważać

- **„Poprawka przy okazji” podczas przenoszenia.** Ktoś zmienia w `LegacyShippingFee` `>= 200` na `> 200`, `kg <= 1` na `kg < 1` albo „upraszcza” dopłatę za rozpoczęty kilogram (`Math.ceil`). Padną odpowiednio `freeShippingBoundary`, `oneKilogramBoundary` i `fiveKilogramBoundary`. Zamiana `double` na `BigDecimal` to też poprawka, ale wykonana wiernie nie zmienia wyników tych przypadków, więc testy jej nie złapią. Tu chroni przegląd: diff kroku 1 ma być samym przeniesieniem. Poprawki stary kod dostaje w osobnym commicie, z decyzją właściciela reguły.
- **Interfejs w typach starego kodu**, np. `double fee(double kg, double total)`. Nowa implementacja odziedziczyłaby wtedy `double`. Łapie to `abstractionUsesTargetTypes`: interfejs i jego parametr nie mogą zawierać `double`.
- **Przełącznik domyślnie na nową ścieżkę już w kroku 3 slajdu (`step2`).** Wdrożenie stałoby się wydaniem. W `step2` test bez klucza oczekuje cennika LEGACY.
- **Brak okna wycofania.** Gdy `step3` usunie `LEGACY` razem z przełączeniem, powrót wymaga nowego wdrożenia. Testy `step3` z `shipping.engine=LEGACY` oczekują starych cen.
- **Pominięte sprzątanie.** Jeśli po przełączeniu zostanie `LegacyShippingFee` albo odczyt klucza, `transitionalElementsRemoved` w `Step4Test` padnie.
- **Zmiany reguł w okresie przejściowym.** Trzeba z góry ustalić, czy trafiają do obu implementacji, czy czekają na koniec migracji (slajd „Przebieg i ograniczenia”). Ta scena tego nie automatyzuje. To decyzja zespołu.

## Testy

- `ShippingEngineContractTest` (abstrakcyjny) zawiera przypadki według wagi, progu i ekspresu. Każdy przypadek wycenia koszyk trzy razy:
  - bez klucza;
  - z `LEGACY`;
  - z `RULES`.

  Oczekiwanie wybiera hook `engineFor(setting)`. Tylko tym hookiem różnią się podklasy, a różnica odpowiada tabeli „wdrożone / wydane / usunięte”.
- `abstractionUsesTargetTypes` działa od `step1`, bo w start nie ma jeszcze abstrakcji. Czyta źródło interfejsu bez komentarzy.
- `Step4Test.transitionalElementsRemoved` to dodatkowy test tylko ostatniego kroku. Sprawdza, czy zniknęły stara implementacja, enum przełącznika i odczyt klucza.

## Efekt

Kolejną zmianę cennika robi się w jednej klasie za interfejsem `ShippingFeeCalculator`. Można ją też poprowadzić tą samą drogą: nowa implementacja obok, przełącznik, okno wycofania i sprzątanie. Klient, czyli `CheckoutService`, nie zmieni się ani razu.

## Pytanie kontrolne

Którego z pięciu elementów migracji (szew, przełącznik, sygnał poprawności, okno wycofania, usunięcie elementów przejściowych) brakuje w tej scenie w kodzie, a który trzeba ustalić poza nim? Co byłoby sygnałem poprawności dla nowego cennika?

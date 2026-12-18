# m6/ex01 – Rabaty kampanii wybierane łańcuchem warunków

**Do sceny:** m6/s01 · **Slajdy:** 6.1 i 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Replace Conditional Logic with Strategy (Kerievsky), Move Method
**Kod:** `start/PromotionService.java` · kontrakt (nie zmieniaj): `Promotions`, `Order`, konstruktor `PromotionService()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex01_promotion_strategy.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Dział marketingu prowadzi trzy kampanie: Black Friday (20% z limitem 200 zł), rabat za zapis do newslettera (15 zł od koszyka 100 zł) i rabat na pierwsze zamówienie (10%). Klient wpisuje kod kampanii w koszyku albo zostawia pole puste.

`PromotionService.discount(order, campaignCode)` wybiera regułę łańcuchem `if/else if`, a stałe wszystkich kampanii leżą w jednej klasie. Marketing chce co miesiąc dodawać nowe kampanie, np. „druga sztuka za pół ceny”. Dziś każda z nich to kolejna gałąź w tej samej metodzie i kolejne pola, których reszta kampanii nie używa.

## Zadanie

Wprowadź Strategię: każda kampania to osobna strategia konkretna, a wybór strategii jest w jednym miejscu.

Nie zmieniaj:

- wyników dla znanych kodów, także zaokrągleń i skali `BigDecimal`;
- zachowania dla braku kodu i dla kodów nieznanych (rodzaj wyjątku i komunikat);
- konstruktora `PromotionService()`.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Przeczytaj tabelę w Javadoc `PromotionsContractTest`.** Zaznacz w start, która gałąź realizuje który wiersz, i znajdź, co dzieje się z `null` i z pustym kodem.
   **Dlaczego:** testy charakteryzujące muszą obejmować wartości nieznane i błędy (slajd 6, „Przebieg refaktoryzacji do wzorca”, punkt 1).
2. **Przenieś metodę `discount` do nowej klasy (Move Method).** `PromotionService` tylko deleguje. Dane przekaż parametrami.
   **Dlaczego:** strategia nie powinna zależeć od serwisu ani wymagać wystawiania jego danych (slajd „Dane strategii, moment wyboru…”).
3. **Wprowadź interfejs `CampaignPolicy` z metodą `discount(Order)`.** Pierwszą implementacją niech będzie przeniesiona klasa z warunkiem, z kodem kampanii w polu.
   **Dlaczego:** to najmniejszy element wzorca, który wywołuje stary kod.
4. **Zamieniaj gałęzie na strategie konkretne po jednej:** Black Friday (rekord z `rate` i `cap`), newsletter (rekord z `minimum` i `amount`), pierwsze zamówienie (lambda albo rekord).
   **Dlaczego:** dane każdej kampanii trafiają do jedynej strategii, która ich używa. Jedno przeniesienie to jeden przebieg testów.
5. **Umieść wybór w jednym miejscu,** np. `Campaigns.forCode(code)`, i usuń klasę z warunkiem. Serwis woła `forCode` przy liczeniu rabatu.
   **Dlaczego:** nowa kampania to nowa strategia i jedna gałąź wyboru.

## Na co uważać

- **`switch` na `null`.** Start zwraca zero dla `null` i pustego kodu. `switch (campaignCode)` bez wcześniejszego sprawdzenia zgłasza `NullPointerException`, a pusty napis trafia do `default`. Wykrywają to `missingCodeMeansNoDiscount` i `blankCodeMeansNoDiscount`. Brak kampanii to osobna strategia, np. `NO_CAMPAIGN`.
- **Moment wyboru.** Kod kampanii przychodzi z każdym koszykiem. Strategia wybrana w konstruktorze albo zapamiętana przy pierwszym wywołaniu ustaliłaby jedną kampanię na całe życie serwisu. Łapie to `sameServiceHandlesDifferentCampaigns`.
- **Granice i zaokrąglenia.** Newsletter działa od 100.00 włącznie (`newsletterAppliesExactlyAtMinimum`). Black Friday najpierw zaokrągla, potem ogranicza do 200.00 (`blackFridayIsCapped`).
- **Komunikat wyjątku** to zachowanie obserwowalne: `unknown campaign: SUMMER`.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `PromotionService` nie zawiera nazw kampanii ani warunku po kodzie.
- Nazwy kampanii (`"BLACK_FRIDAY"` …) występują w jednym pliku: tam, gdzie wybierasz strategię.
- Stałe Black Friday są w jednej strategii, a nie w serwisie.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`. Zwróć uwagę na dwie rzeczy:

- `Campaigns.forCode` najpierw obsługuje brak kodu, a dopiero potem wchodzi do `switch`. Strategie są niezmienne, więc `forCode` zwraca współdzielone instancje.
- Serwis woła `forCode` w `discount`, a nie w konstruktorze. Tak samo jak w scenie m6/s01, wybór zostaje w metodzie, bo wariant zmienia się z każdym wywołaniem.

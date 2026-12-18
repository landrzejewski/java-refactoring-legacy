# Moduł 6, scena s01. Replace Conditional Logic with Strategy - programy zniżek

**Technika:** Replace Conditional Logic with Strategy (Extract Interface, Extract Method, Replace Conditional with Polymorphism, Extract Class, Change Signature) · **Slajd:** 6.1
**Kod:** `start/TicketPricer.java`, `start/PriceBoard.java` · **Test:** `scripts/warsztat.sh test m6/s01` (albo ⌃R w IntelliJ na `S01EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s01”

## Teoria

Strategia (Strategy) zamyka każdy wariant jednego obliczenia w osobnym obiekcie o wspólnym interfejsie. Role są trzy: **kontekst** (Context) to klasa, która potrzebuje wyniku i trzyma referencję do strategii (tu `TicketPricer`), **strategia** to interfejs algorytmu (`DiscountPolicy`), a **strategie konkretne** to jego implementacje (`StandardDiscount`, `StudentWeekDiscount`, `PremiereDiscount`). Kontekst woła metodę interfejsu i nie wie, która implementacja ją wykona.

Wzorzec pasuje, gdy wariant algorytmu wybiera klient albo konfiguracja, niezależnie od tego, czym jest obiekt. Program zniżek jest właśnie taki: kino ustawia go w konfiguracji, a bilet ani seans się od tego nie zmieniają. Gdyby zachowanie zależało od trwałego rodzaju obiektu, właściwy byłby polimorfizm (scena s02), a gdyby zmieniało się w czasie życia obiektu - Stan (scena s08).

Kerievsky nie każe przepisywać kodu na wzorzec w jednym ruchu. Najpierw powstaje najmniejszy element wzorca (interfejs), którego pierwsza implementacja woła stary kod. Potem warianty przechodzą do strategii po jednym, z testem po każdym przeniesieniu. Na końcu wybór wariantu trafia w jedno miejsce.

Cena: interfejs i kilka klas zamiast jednej metody. Przy dwóch stabilnych programach użytych w jednym miejscu czytelny `switch` jest tańszy. Strategia opłaca się, gdy programy przybywają, trzeba je testować osobno albo dostarczać z zewnątrz.

## Sytuacja

`TicketPricer.price(base, ticketType, program)` w jednej metodzie sprawdza cenę i program, a potem łańcuchem `if` po napisie wybiera sposób liczenia zniżki:

```java
if (program.equals("PREMIERE")) {
    discount = Money.ZERO;
} else if (program.equals("STUDENT_WEEK") && ticketType.equals("S")) {
    discount = base.percent(50);
} else if (program.equals("STANDARD") || program.equals("STUDENT_WEEK")) {
    int percent = switch (ticketType) { ... };
```

Programy przeplatają się: tydzień studenta ma własną gałąź tylko dla studenta, a pozostałe typy biletów „przeciekają” do gałęzi STANDARD przez `||`. Nowy program (np. „tani wtorek”) to kolejna gałąź w środku metody, obok walidacji. Jednego programu nie da się przetestować ani użyć osobno.

Dwie rzeczy są obserwowalne i muszą przetrwać: ujemna cena zgłasza się przed nieznanym programem, a PREMIERE w ogóle nie sprawdza typu biletu (typ `X` przechodzi bez błędu).

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s01 0 1` (0 = start).

1. **Extract Interface i strategia przejściowa (`step1`).** Powstaje interfejs `DiscountPolicy` z metodą `discount(base, ticketType)`. Łańcuch `if` przechodzi bez zmian do prywatnej metody `legacyDiscount` (Extract Method), a `price` woła ją przez lambdę `DiscountPolicy policy = (b, type) -> legacyDiscount(b, type, program)`.
   **Dlaczego:** kontrakt strategii istnieje i jest używany, a zachowanie jest identyczne. To mały, odwracalny commit. Strategia zwraca wysokość zniżki, a nie cenę, więc odejmowanie i walidacja zostają w kontekście.
2. **Gałęzie do strategii konkretnych (`step2`).** Każda gałąź staje się klasą: `StandardDiscount` (switch po typie biletu), `PremiereDiscount` (zero, bez sprawdzania typu), `StudentWeekDiscount` (student 50%, reszta przez strategię `fallback`). Test po każdej klasie. `legacyDiscount` znika, a w `TicketPricer` zostaje `policyFor(program)` ze `switch` zwracającym strategię.
   **Dlaczego:** to Replace Conditional with Polymorphism zastosowane do strategii. `switch` nie zniknął, tylko skurczył się do jednego miejsca wyboru bez arytmetyki. Strategia jest nadal wybierana po walidacji ceny, więc kolejność błędów jest ta sama.
3. **Jedno miejsce wyboru i strategia w konstruktorze (`step3`).** `policyFor` przechodzi do nowej klasy `DiscountPrograms.forName` (Extract Class) razem ze sprawdzeniem `null`; strategie są tam współdzielonymi stałymi. `TicketPricer` dostaje strategię w konstruktorze, a `price` traci parametr `program` (Change Signature). `PriceBoard` składa kontekst: `new TicketPricer(DiscountPrograms.forName(...)).price(...)`.
   **Dlaczego:** kontekst nie zna już nazw programów. Nowy program to nowa strategia (nawet lambda) i jeden wpis w `forName`. Ten krok **świadomie zmienia zachowanie**: wybór zapada przed sprawdzeniem ceny, więc nieznany program zgłasza się teraz przed ujemną ceną.

## Na co uważać

- Moment wyboru strategii jest częścią zachowania. Wybór w konstruktorze zmienia kolejność błędów i ustala strategię na cały czas życia kontekstu. Taka zmiana wymaga zgody, nie przychodzi „za darmo”.
- `DiscountPrograms` to prosta fabryka strategii, a nie korzeń kompozycji. W aplikacji kod startowy wywołałby `forName` raz, z nazwą z konfiguracji. W scenie `PriceBoard` robi to przy każdym żądaniu, bo test podaje program w `PriceRequest`.
- Strategie są współdzielone, bo nie mają pól. Strategia z polami zmienianymi podczas liczenia musiałaby powstawać osobno dla każdego użycia.
- `BiFunction<Money, String, Money>` zamiast własnego interfejsu działa, ale gubi nazwę pojęcia i nazwy parametrów.
- Interfejs strategii nie jest `sealed`: interfejs zapieczętowany nie może być funkcyjny, a punkt rozszerzeń ma być otwarty.
- PREMIERE nie sprawdza typu biletu. „Poprawienie” tego przy okazji byłoby zmianą zachowania.

## Testy

- `S01EquivalenceTest` - tabela decyzji przez `PriceBoard.priceFor` dla `start` i trzech kroków: każdy program i typ biletu, nieznany typ, nieznany program, `null`, ujemna cena przy znanym programie, PREMIERE z typem `X`.
- `S01SolutionTest` - strategie są współdzielone (`assertSame`), nowy program to lambda podana do `TicketPricer` bez zmiany kontekstu, a para testów `beforeStep3BaseIsValidatedBeforeTheProgram` i `choosingInConstructorMovesTheUnknownProgramErrorEarlier` dokumentuje zmianę kolejności błędów między krokiem 2 i 3.

## Efekt

`TicketPricer` zna tylko `DiscountPolicy` i wspólną walidację ceny. Nazwy programów zna jedno miejsce, `DiscountPrograms`. Każdy program to osobna, bezstanowa klasa, którą można przetestować samodzielnie, a nowy program nie wymaga zmiany kontekstu.

# Moduł 7, ćwiczenie 2. Zgłoszenie szkody na dnie strzałki

**Techniki:** Remove Arrowhead Antipattern, Return ASAP (Replace Nested Conditional with Guard Clauses), Remove Double Negative, Introduce Design by Contract Checks · **Slajdy:** 7.7, 7.8, 7.9, 7.13
**Kod:** `start/ClaimHandler.java` · **Test:** `mvn test -Dtest=ClaimTest` (albo ⌃R w IntelliJ na klasie `ClaimTest`)

## Sytuacja

`ClaimHandler.submit` ocenia zgłoszenie szkody: szuka polisy, sprawdza zawieszenie, okres ochrony, termin zgłoszenia (30 dni), rodzaj szkody, raport policji przy kradzieży i udział własny. Na końcu liczy wypłatę, ogranicza ją do sumy ubezpieczenia i kieruje duże kwoty do ręcznej weryfikacji. Każdą decyzję zapisuje w dzienniku.

Kod działa, ale wygląda tak:

```java
if (!(policy == null)) {
    boolean isNotSuspended = !policy.suspended();
    if (isNotSuspended) {
        if (!isNotWithinPeriod(policy, request.incidentDate())) {
            long days = ChronoUnit.DAYS.between(request.incidentDate(), request.reportedOn());
            if (!(days > 30)) {
                if (!isNotCovered(policy, request.damageType())) {
                    ...                                   // osiem poziomów niżej: ACCEPTED
```

- główna ścieżka („przyjmij szkodę”) leży na dnie ośmiu poziomów zagnieżdżenia, a powody odmowy są w `else` na samym dole, w odwrotnej kolejności niż warunki. Żeby wiedzieć, który `else` należy do którego `if`, trzeba liczyć nawiasy;
- prawie każdy warunek trzeba odwracać w głowie: `!(policy == null)`, `!isNotWithinPeriod(...)`, `!isNotCovered(...)`, `!(days > 30)`, `!(... && noPoliceReport)`;
- wynik krąży w zmiennej `result` aż do końca metody, a `isNotCovered` szuka w pętli `while` z flagą `found`;
- `submit` przyjmuje bez słowa zgłoszenie z datą zgłoszenia **wcześniejszą** niż data zdarzenia: liczba dni wychodzi ujemna, więc termin „jest dotrzymany”, a szkoda zostaje przyjęta. Ujemna kwota trafia do dziennika jako `BELOW_DEDUCTIBLE`.

## Zadanie

Spłaszcz `submit` tak, żeby każdy powód odmowy był jedną linią w kolejności sprawdzania, a warunki czytały się wprost. Decyzje, kolejność reguł i wpisy w dzienniku mają pozostać identyczne dla wszystkich poprawnych zgłoszeń. Nie zmieniaj `ClaimDesk`, `ClaimRequest`, `ClaimDecision` ani `Policy`: to kontrakt, z którego korzystają testy.

Wyjątek: ostatni krok (kontrole kontraktu) **świadomie zmienia zachowanie** dla błędnych danych. Testy tej zmiany są tylko w grupie `Solution` klasy `ClaimTest`. Po wykonaniu kroku skopiujesz je do grupy `Start`.

## Kroki

Po każdym kroku uruchom `ClaimTest`. Grupa `Start` ma być zielona.

1. **Extract Method (⌥⌘M) `decide(ClaimRequest request)`:** zaznacz w `submit` wszystko od `Policy policy = ...` do końca zewnętrznego `if/else` i wyodrębnij do metody, która zwraca `ClaimDecision`. `submit` ma wtedy trzy linie: decyzja, wpis do dziennika, `return`.
   **Dlaczego:** dziennik jest zapisywany po strzałce, dla każdej ścieżki. Gdyby od razu wstawić wczesne `return` w `submit`, ominęłyby wpis i odmowy zniknęłyby z dziennika (pilnuje tego `journalRecordsEveryDecisionInOrder`). Najpierw oddzielamy decyzję bez skutków od zapisu, dopiero potem spłaszczamy (slajd 7.7).

2. **Remove Double Negative, warunek po warunku:**
   - `!(policy == null)` → `policy != null` (⌥⏎ na warunku);
   - `isNotSuspended`: Inline Variable (⌥⌘N), a potem `!policy.suspended()`;
   - `isNotWithinPeriod`: dodaj `isWithinPeriod`, która na razie zwraca `!isNotWithinPeriod(...)`, przełącz jedyne użycie, wstaw starą metodę do nowej (⌥⌘N) i uprość: `!date.isBefore(from) && !date.isAfter(to)`;
   - `isNotCovered` → `isCovered` tak samo;
   - `!(days > 30)` → `days <= 30`, `!(payout.compareTo(LIMIT) <= 0)` → `payout.compareTo(LIMIT) > 0`;
   - `noPoliceReport`: Inline Variable.

   **Dlaczego:** każdą z tych linii czyta się dziś dwa razy: raz słowa, raz odwrócenie. Nowa nazwa musi być **dokładnym** przeciwieństwem starej, także na granicy (slajd 7.9). Zaprzeczeniem `> 30` jest `<= 30`, a nie `< 30`. Zaprzeczeniem `isBefore(from) || isAfter(to)` jest `!isBefore(from) && !isAfter(to)`, a nie `isAfter(from) && isBefore(to)`, bo ta wersja wyrzuci pierwszy i ostatni dzień ochrony. Granice pilnują `claimMustBeReportedWithinThirtyDays` i `coveragePeriodIncludesBothEnds`.

3. **Remove Arrowhead Antipattern (Replace Nested Conditional with Guard Clauses) w `decide`:**
   - najpierw wyodrębnij (⌥⌘M) `rejected(String status)` dla powtarzanego `new ClaimDecision(..., BigDecimal.ZERO.setScale(2))`;
   - weź **najbardziej zewnętrzny** `if`, odwróć go (⌥⏎ → Invert 'if' condition), tak żeby krótka gałąź z odmową była pierwsza, zamień przypisanie na `return rejected("UNKNOWN_POLICY")` i usuń `else` (⌥⏎ → Remove redundant 'else');
   - uruchom test i powtórz dla następnego poziomu.

   **Dlaczego:** po każdym obrocie główna ścieżka przesuwa się o jeden poziom w lewo, a jedna odmowa wędruje z dołu metody na górę, obok swojego warunku. Kolejność warunków to kolejność, w jakiej klient dowiaduje się o błędzie. Nie zamieniaj ich miejscami, bo `firstFailedRuleDecides` pokaże, kto zobaczy inny komunikat. Kolejność obliczeń na końcu też jest ważna: najpierw ograniczenie do sumy ubezpieczenia, potem próg ręcznej weryfikacji (`payoutIsCappedAtSumInsuredBeforeReviewThreshold`).

4. **Return ASAP:**
   - w `decide` usuń zmienną `result`: każda gałąź od razu zwraca wynik;
   - w `isCovered` zamień `while (!found && ...)` z flagą na pętlę `for`, która robi `return true` przy pierwszym trafieniu, i `return false` za pętlą.

   **Dlaczego:** wynik wraca tam, gdzie jest już znany. Znika flaga `found` i zmienna, którą trzeba śledzić do końca metody (slajd 7.13). Krok 1 sprawił, że wczesny `return` nie omija wpisu do dziennika. Zostaw `equalsIgnoreCase`. Zamiana pętli na `coveredDamages().contains(...)` „przy okazji” zmieniłaby zachowanie dla `"fire"` (`damageTypeMustBeCoveredIgnoringCase`).

5. **Introduce Design by Contract Checks. To zmiana zachowania: zrób ją w osobnym commicie.**
   - dodaj małą klasę `Contracts` z metodami `require(boolean, String)` (rzuca `IllegalArgumentException`) i `ensure(boolean, String)` (rzuca `IllegalStateException`);
   - na początku `submit`, **przed** `decide` i przed wpisem do dziennika, sprawdź warunki wstępne: zgłoszenie nie jest `null`, obie daty są podane, data zgłoszenia nie jest wcześniejsza niż data zdarzenia, kwota jest podana i większa od zera;
   - w miejscu liczenia wypłaty dodaj warunek końcowy: wypłata jest większa od zera i nie większa niż suma ubezpieczenia;
   - skopiuj testy z grupy `Solution` w `ClaimTest` (`missingRequestIsRejectedWithException` i kolejne) do grupy `Start`.

   **Dlaczego:** dziś zgłoszenie „sprzed zdarzenia” zostaje przyjęte, a błąd wychodzi miesiąc później w raporcie. Po zmianie wychodzi od razu u sprawcy (slajd 7.8). To jest zmiana kontraktu: kto dziś wysyła kwotę 0 i dostaje `BELOW_DEDUCTIBLE`, dostanie wyjątek. Dlatego robimy ją osobno, świadomie i z nowymi testami. Sprawdzaj przed pierwszą zmianą stanu, żeby odrzucone zgłoszenie nie zostawiło śladu w dzienniku. Nie używaj `assert`: w Javie jest domyślnie wyłączony i nie chroni publicznego API.

## Gotowe, gdy

- `ClaimTest` jest zielony (grupy `Start` i `Solution`), a grupa `Start` zawiera też testy warunków wstępnych.
- `decide` ma najwyżej jeden poziom zagnieżdżenia: każda odmowa to `if` z `return` w jednej linii, w tej samej kolejności co dawniej.
- W `ClaimHandler` nie ma nazw zaprzeczonych (`isNot...`, `noPoliceReport`) ani zaprzeczeń typu `!(...)` obejmujących całe wyrażenie.
- Nie ma zmiennej `result` ani flagi `found`.
- Liczby 30 i 20000 mają nazwy.

## Rozwiązanie

`solution/ClaimHandler.java` i `solution/Contracts.java`. Zwróć uwagę, że `submit` najpierw sprawdza warunki wstępne, potem woła `decide` bez skutków ubocznych, a dopiero na końcu pisze do dziennika.

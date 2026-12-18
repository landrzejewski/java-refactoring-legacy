# m8/s05 – Strefy dostaw z ostrzeżeniami: bramka jakości ze stanem bazowym i zapadką

**Slajdy:** 8.5 (Zakres działania narzędzi kontroli jakości · Ostrzeżenia kompilatora · Bramki jakości w starym kodzie: stan bazowy i zapadka · Wykonywalne kryteria jakości · Zmiany masowe i codemody)
**Technika:** bramka jakości ze stanem bazowym i zapadką (ratchet), ostrzeżenia kompilatora `-Xlint:all` traktowane jak błędy, usuwanie przyczyny ostrzeżenia (wspólna etykieta `case A, B ->`)
**Kod:** `start/DeliveryZones.java` · kontrakt (nie zmieniaj): `DeliveryFees`, konstruktor `DeliveryZones()`
**Test:** `scripts/warsztat.sh test m8/s05` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Żadne narzędzie nie wystarcza samo:

| Narzędzie | Czego nie widzi |
| --- | --- |
| refaktoryzacja w IDE | refleksji ani konfiguracji |
| kompilator | reguł biznesowych |
| linter | logiki |
| analiza statyczna | intencji autora; zgłasza też fałszywe alarmy |
| testy | przypadków, których nie obejmują |
| codemod | skutków dla dziedziny |

Pewność daje kilka niezależnych sygnałów.

Ostrzeżenia kompilatora pokazują konstrukcje poprawne, ale ryzykowne:

- surowe typy (`ClassCastException` daleko od przyczyny);
- przestarzałe API;
- przejście między gałęziami `case`.

Kilkaset ostrzeżeń nikt nie czyta, dlatego traktuje się je jak błędy (`-Xlint:all -Werror`). Ostrzeżenie usuwa się przez usunięcie przyczyny. Zamierzone przejście zapisuje się wprost: `case A, B ->`. `@SuppressWarnings` stosuje się wąsko i z uzasadnieniem.

Włączona w starym systemie bramka ujawnia setki naruszeń. Dlatego działa jak zapadka:

1. Zapisz stan bazowy.
2. Blokuj tylko nowe naruszenia.
3. Usuwaj pozycje w miarę poprawek. Lista nie może rosnąć.

Wyłączenie ostrzeżeń dla całej klasy unieważnia bramkę bez śladu.

Kryterium jakości, którego nic nie sprawdza, daje fałszywe poczucie bezpieczeństwa. Dobra bramka:

- zwraca naruszenia z miejscem;
- ma dla każdej reguły test, że reguła wykrywa naruszenie;
- jest szybka i deterministyczna.

Codemody (osobny temat slajdu, ćwiczenie ex05) muszą znać typy, a nie tylko tekst. Muszą też być idempotentne, trafiać do osobnego commitu i zgłaszać przypadki niejednoznaczne.

## Sytuacja

```java
switch (country) {
    case "PL":
    case "CZ":
        zone = "Z1";
        break;
    case "SK":
        zone = "Z2";          // przejście do DE - zamierzone czy pomyłka?
    case "DE":
        zone = "Z2";
        break;
```

Do tego w kodzie są:

- `System.out.println` w kodzie dziedziny;
- komentarz `// TODO strefa Z4 dla Skandynawii`;
- `new Locale("pl", "PL")` (przestarzałe);
- surowa `List countries = new ArrayList()`.

Lista kontrolna zespołu mówi „bez ostrzeżeń, bez `System.out`, bez TODO”, ale nic tego nie sprawdza. Włączenie `-Werror` dziś zatrzymałoby build, więc nikt go nie włącza.

## Kroki

0. **Przeczytaj `QualityGate` (pakiet testów sceny) i `QualityRulesTest`.** Bramka ma reguły tekstowe (`SYSTEM_OUT`, `TODO`, `SUPPRESS_WITHOUT_REASON`, `SUPPRESS_ALL`) oraz kompilator `-Xlint:all` uruchamiany w teście przez `javax.tools`. Każde naruszenie ma miejsce `plik:linia reguła` i klucz stanu bazowego `plik reguła treść-linii`, bez numeru linii, więc poprawka wyżej w pliku nie unieważnia listy. `QualityRulesTest` pokazuje, że każda reguła wykrywa podrzucony fragment.
1. **Stan bazowy (`step1`).** Plik `quality-baseline.txt` w katalogu wariantu zawiera wszystkie dzisiejsze naruszenia. Kod się nie zmienia. Bramka (`Ratchet.check`) przechodzi, a nowe naruszenie albo niewykreślone naprawione ją zatrzymuje.
   **Dlaczego:** bramkę da się włączyć od razu, bez tygodni poprawek. Jakość nie może się już pogorszyć.
2. **Przyczyny ostrzeżeń (`step2`).** Trzy zmiany:
   - `switch` staje się wyrażeniem ze wspólnymi etykietami `case "PL", "CZ" ->` i `case "SK", "DE" ->`;
   - `Locale.of("pl", "PL")` zastępuje przestarzały konstruktor;
   - surowy typ zamienia się w `List<String> countries = new ArrayList<>()`.

   Pozycje `javac[...]` znikają ze stanu bazowego w tym samym kroku.
   **Dlaczego:** usuwamy przyczynę, nie objaw. Zapadka wymusza wykreślenie: naprawione, a niewykreślone naruszenie zatrzymuje bramkę, bo zostawiłoby miejsce na nowe.
3. **Kod dziedziny bez wydruku i bez TODO (`step3`).** Wydruk diagnostyczny znika, a zadanie trafia do systemu zgłoszeń. Stan bazowy jest pusty.
   **Dlaczego:** to porządki przy okazji (8.2). Bramka blokuje teraz każde naruszenie.

## Na co uważać

- **Wyciszenie zamiast naprawy**, np. `@SuppressWarnings({"rawtypes", "unchecked", "deprecation", "fallthrough"})` na całej klasie. Kompilator milknie, a bramka traci sens. `@SuppressWarnings("all")` wycisza IDE i część narzędzi analizy, ale `javac` tej nazwy nie rozpoznaje. Reguła `SUPPRESS_ALL` łapie `"all"` nawet z komentarzem. `SUPPRESS_WITHOUT_REASON` łapie każde wyciszenie bez `// powód:`. Szerokiego wyciszenia z dopisanym powodem reguła tekstowa nie odróżni od wąskiego, więc to zostaje dla przeglądu. Testy: `QualityRulesTest.detectsSuppressions`.
- **Naprawa ostrzeżenia, która zmienia zachowanie:**
  - `Locale.ROOT` zamiast `Locale.of("pl", "PL")` daje `24.99` zamiast `24,99` (`labelKeepsPolishNumberFormat`);
  - `List.of(...)` zamiast `new ArrayList<>()` daje niemodyfikowalną listę (`supportedCountriesStayModifiable`);
  - zgubiona strefa SK przy przepisaniu `switch` (`feeByZone`).
- **Niewykreślona pozycja stanu bazowego.** Łapią to `gatePassesAgainstBaseline` i `staleBaselineEntryFailsGate`.
- **Rosnąca lista.** Dopisanie nowego naruszenia do stanu bazowego „bo się spieszę” łapie `BaselineHistoryTest`: każdy krok może tylko usuwać wpisy.
- **Numer linii w kluczu stanu bazowego.** Każda zmiana wyżej w pliku dawałaby fałszywe „nowe” i „naprawione” naruszenia, a bramka z fałszywymi alarmami zostaje wyłączona.
- **Niedeterministyczna bramka.** Kolejność diagnostyk kompilatora nie jest gwarantowana, więc bramka sortuje wynik. Sprawdza to `gateIsDeterministic`.

## Testy

- `QualityGateContractTest` (abstrakcyjny) ma dwie grupy:
  - „strefy dostaw”: identyczne opłaty i etykiety we wszystkich krokach;
  - „bramka jakości”: od `step1` zapadka względem `quality-baseline.txt` wariantu. W start test sprawdza, że bez stanu bazowego bramka zablokowałaby wszystko.
- `QualityRulesTest` to samotesty reguł na podrzuconych fragmentach, także kompilacja fragmentu w `@TempDir`.
- `BaselineHistoryTest` pilnuje zapadki w historii: stan bazowy `step1` ⊇ `step2` ⊇ `step3`.

## Efekt

Kryteria z listy kontrolnej są wykonywalne i działają przy każdym buildzie. Nowe ostrzeżenie kompilatora albo `System.out` w dziedzinie zatrzymuje zmianę. Komunikat zapadki wymienia nowe naruszenie kluczem stanu bazowego (`+ DeliveryZones.java SYSTEM_OUT System.out.println(...)`), czyli plikiem, regułą i treścią linii. Kod jest gotowy na `-Xlint:all -Werror` w pomie.

## Pytanie kontrolne

Dlaczego stan bazowy musi być listą, która może tylko maleć, i co się dzieje, gdy ktoś naprawi naruszenie, ale nie usunie go z listy?

# m8/ex05 – Migracja z przestarzałego `billing.charge(..., true, false)` i bramka na `LocalDate.now()`

**Do sceny:** m8/s05 · **Slajdy:** 8.5 (Zmiany masowe i codemody · Bramki jakości w starym kodzie: stan bazowy i zapadka · Wykonywalne kryteria jakości)
**Technika:** codemod na drzewie składni z typami (OpenRewrite, w IntelliJ: Structural Search & Replace z ograniczeniem typu), bramka jakości ze stanem bazowym
**Kod:** `start/ShopBilling.java`, `start/pricing/PromoCalendar.java` · kontrakt (nie zmieniaj): `Checkout`, `Billing`, `Loyalty`, `ShopBilling.create(Billing, Loyalty, Clock)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m8.ex05_codemod_billing.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`Billing.charge(account, amount, capture, recurring)` jest przestarzałe. Wywołanie `charge(a, m, true, false)` ma zastąpić `chargeCaptured(a, m)`. W prawdziwym systemie takich miejsc są setki. W `start` są cztery pułapki zebrane w jednej klasie:

- `loyalty.charge(account, points, true, false)`: inna klasa, ta sama nazwa i ten sam kształt argumentów;
- `billing.charge(account, amount, false, false)`: inna kombinacja flag, czyli inne znaczenie;
- wywołanie rozbite na dwie linie;
- komentarz, który zawiera tekst `billing.charge(account, amount, true, false)`.

Drugi problem: w module `pricing` część kodu bierze datę z bezargumentowego `LocalDate.now`. Zespół chce bramki, która tego zabrania, ale nie wszystkie naruszenia da się naprawić od ręki.

## Zadanie

1. **Commit 1 (codemod):** zamień wszystkie i tylko te wywołania `Billing.charge(a, m, true, false)` na `chargeCaptured(a, m)`. Użyj narzędzia, które zna typy (Structural Search & Replace z filtrem typu `Billing`, recepta OpenRewrite). Wynik idzie do osobnego commitu, bez ręcznych poprawek.
2. **Commit 2 (bramka):** reguła „brak bezargumentowego `LocalDate.now` w `pricing`” z samotestem i stanem bazowym `pricing-baseline.txt`. Napraw jedno naruszenie (`isPromoDay` przez zegar), a drugie zostaw w stanie bazowym.

## Kroki

1. **Wyszukaj wywołania z typem odbiorcy `Billing`, nie tekst `.charge(`.**
   **Dlaczego:** wyrażenie regularne nie zna typów ani składni, więc nie odróżni `billing` od `loyalty` ani kodu od komentarza. Łatwo też pominie wywołanie w dwóch liniach.
2. **Zamieniaj tylko kombinację `true, false`.** Pozostałe kombinacje zgłoś do ręcznej analizy.
   **Dlaczego:** codemod oznacza przypadki niejednoznaczne zamiast zgadywać.
3. **Uruchom codemod drugi raz.** Nic nie może się zmienić.
   **Dlaczego:** codemod ma być idempotentny, bo przerwane i wznowione uruchomienie nie może psuć kodu.
4. **Bramka:** reguła z kluczem bez numeru linii, samotest na podrzuconym fragmencie, stan bazowy, `Ratchet.check`.
   **Dlaczego:** bramkę włącza się od razu, a lista znanych naruszeń może tylko maleć.

## Na co uważać

- **`sed 's/\.charge(\(.*\), true, false)/.chargeCaptured(\1)/'` zmienia też `loyalty.charge`** i komentarz, a pomija wywołanie w dwóch liniach. Łapią to:
  - `SolutionTest.loyaltyCallsUntouched`;
  - `commentsUntouched`;
  - `noDeprecatedCapturedCallsLeft`;
  - w kontrakcie `buyCapturesThenAddsPoints` (dubler `Loyalty` nie ma `chargeCaptured`, więc kod by się nie skompilował).
- **Zamiana `charge(..., false, false)` na `chargeCaptured`** zmieniłaby rezerwację w pobranie pieniędzy. Łapią to `reserveOnlyAuthorizes` i `otherFlagCombinationsUntouched`.
- **Ręczne poprawki „przy okazji” w commicie codemoda** utrudniają przegląd. Wynik narzędzia ma być powtarzalny.
- **Stan bazowy z numerami linii** po każdej zmianie wyżej w pliku daje fałszywe alarmy. Klucz to `plik reguła treść-linii`.
- **Bramka bez samotestu** może niczego nie wykrywać. Łapie to `ruleDetectsPlantedFragment`.

## Gotowe, gdy

- `StartTest` (zachowanie) przechodzi na twoim kodzie po każdym commicie.
- W kodzie nie ma `billing.charge(..., true, false)`. Wywołania `loyalty.charge`, `billing.charge(..., false, false)` i komentarze są identyczne jak w start.
- Bramka `pricing` przechodzi z jednym wpisem w stanie bazowym i pada po dopisaniu nowego `LocalDate.now()` albo po naprawie bez wykreślenia wpisu.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/` (`ShopBilling.java`, `pricing/PromoCalendar.java`, `pricing-baseline.txt`). Testy wyniku codemoda i bramki są w `SolutionTest`, reguła w `NowWithoutClockRule`. Sprawdzenia porównują rozwiązanie ze start, więc są dowodem „zmieniło się tylko to, co miało”.

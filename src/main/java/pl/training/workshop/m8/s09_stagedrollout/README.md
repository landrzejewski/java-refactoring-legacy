# Moduł 8, scena s09. Jawna polityka wdrożenia etapowego

**Technika:** wdrożenie etapowe, flaga funkcji jako polityka (Extract Class, Change Signature), wyłącznik awaryjny · **Slajd:** 8.6
**Kod:** `start/CheckoutRouter.java` · **Test:** `scripts/warsztat.sh test m8/s09` (albo ⌃R w IntelliJ na `S09SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/08-strategie-i-dobre-praktyki.md`, sekcja „Scena s09”

## Teoria

Wdrożenie etapowe udostępnia zmianę rosnącej części użytkowników: najpierw testerom, potem 1%, 5%, 25% i 100% ruchu. O tym, kto dostaje nową ścieżkę, decyduje polityka wdrożenia: odsetek ruchu, lista osób objętych zmianą niezależnie od odsetka i wyłącznik awaryjny. Polityka podawana z zewnątrz da się przetestować, przejrzeć i zmienić bez wdrażania kodu. Stała w kodzie nie jest flagą funkcji, bo jej zmiana wymaga nowego wydania.

Przydział do ścieżki musi być stabilny. Klient dostaje koszyk 0-99 ze stałej funkcji skrótu swojego identyfikatora (tu CRC32 z adresu e-mail), więc trafia do tej samej ścieżki na każdym serwerze i po każdym restarcie. Losowanie przy każdym żądaniu przerzucałoby go między ścieżkami. Przy stabilnym przydziale zwiększenie odsetka dokłada nowych klientów i nikogo nie wyrzuca.

Wyłącznik awaryjny ma pierwszeństwo przed wszystkimi regułami, bo służy do natychmiastowego wycofania. Decyzję o przejściu do kolejnego etapu podejmuje się na podstawie metryk i progów ustalonych z góry, a nie wewnątrz tej klasy.

## Sytuacja

`start.CheckoutRouter` wdraża nowy proces płatności "na flagę":

```java
static final boolean NEW_CHECKOUT = false;

public boolean useNewCheckout(String email) {
    if (NEW_CHECKOUT) {
        return true;
    }
    return email.equals("anna@kino.pl") || email.equals("jan@kino.pl");
}
```

Zmiana flagi to nowe wydanie, testerzy są wpisani w warunek, są tylko dwa stany ("nikt" albo "wszyscy") i nie ma wyłącznika. Adresy są porównywane dosłownie, więc `Anna@kino.pl` nie jest testerką.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m8/s09 0 1` (0 = start).

1. **Polityka jako wartość (`step1`).** Rekord `RolloutPolicy(boolean enabled, Set<String> allowList)` z metodą `allows` i fabryką `current()` z dotychczasowymi ustawieniami. `CheckoutRouter` dostaje politykę w konstruktorze i tylko ją pyta (Extract Class, wydzielona ręcznie, bo flaga i adresy były stałymi, a nie parametrami).
   **Dlaczego:** politykę da się podać z zewnątrz, przetestować i obejrzeć w przeglądzie. Z ustawieniami `current()` router działa jak start.
2. **Deterministyczny podział (`step2`).** Flagę zastępuje `percent` 0-100 (Change Signature), a `bucket(email)` liczy koszyk z CRC32 znormalizowanego adresu. `allows` wpuszcza testerów i klientów z koszykiem mniejszym niż procent. Adresy i wpisy listy testerów są normalizowane (`strip`, małe litery).
   **Dlaczego:** ten sam klient zawsze trafia na tę samą ścieżkę, a zwiększenie procentu nikogo nie wyrzuca. Normalizacja to świadoma zmiana zachowania względem start (`startComparesEmailLiterally`).
3. **Wyłącznik awaryjny (`step3`).** Trzecia wartość `killSwitch` (Change Signature). `allows` sprawdza ją jako pierwszą i zwraca `false`.
   **Dlaczego:** wyłącznik wygrywa z procentem i z listą testerów, więc wycofanie nie wymaga nowego wydania, pod warunkiem że polityka przychodzi z konfiguracji.

## Na co uważać

- Losowanie przy każdym żądaniu: klient przeskakuje między ścieżkami.
- `String.hashCode()` z ujemnym wynikiem i `%` daje ujemne koszyki. `CRC32.getValue()` jest zawsze nieujemny.
- Normalizacja tylko po jednej stronie: gdyby adres klienta był normalizowany, a wpisy listy testerów nie, wpis `Anna@Kino.pl` z konfiguracji nigdy by nie zadziałał. Pilnuje tego `allowListEntriesAreNormalizedLikeTheEmail`.
- Flaga bez właściciela i terminu usunięcia staje się długiem flag.
- `current()` to zastępstwo konfiguracji. Dopóki polityka siedzi w kodzie, wyłącznik i tak wymaga wydania.

## Testy

- `S09EquivalenceTest` - z dotychczasowymi ustawieniami start i każdy krok kierują tak samo dwoje testerów i dwoje zwykłych klientów.
- `S09SolutionTest` - polityka z kroku 3: stabilny przydział, około 20% z 1000 klientów przy 20%, 0 przy 0% i wszyscy przy 100%, zwiększenie procentu nikogo nie usuwa, lista testerów działa przy 0% i jest normalizowana, wyłącznik wygrywa ze wszystkim, procent spoza 0-100 jest odrzucany. `startComparesEmailLiterally` dokumentuje zachowanie startu.

## Efekt

Wdrożenie jest jawną, przetestowaną polityką: kto, jaka część ruchu i jak to natychmiast wyłączyć. Router z ustawieniami `current()` działa jak start, a każdą zmianę ekspozycji robi się zmianą wartości, a nie kodu.

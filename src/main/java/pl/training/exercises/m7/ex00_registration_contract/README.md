# m7/ex00 – Walidator rejestracji: porządki, które nie mogą zmienić kontraktu

**Do sceny:** m7/s00 · **Slajdy:** 7 (bez numeru) – „Zachowanie obserwowalne i kontrakt”, „Wielkość kroku w trudnym kodzie”, „Zmiany zachowania ukryte w porządkowaniu”
**Technika:** Rename, Extract Method; testy kontraktu przed porządkami
**Kod:** `start/CustomerRegistrationValidator.java` · kontrakt (nie zmieniaj): `RegistrationValidation`, `Registration`, konstruktor `CustomerRegistrationValidator()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m7.ex00_registration_contract.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`CustomerRegistrationValidator` sprawdza formularz rejestracji w sklepie: e-mail, wiek i opcjonalny telefon. Zwraca też zgody marketingowe i liczy premię powitalną od doładowania portfela. Kod ma jednoliterowe nazwy (`r`, `e`, `a`, `p`, `d`, `x`, `c`, `b`), a `validate` miesza trzy reguły w jednej metodzie.

Zespół chce dodać regułę „e-mail z domeny jednorazowej jest odrzucany”. Zanim to zrobi, chce uporządkować walidator. W przeglądzie kodu padły już propozycje „przy okazji”: `List.copyOf` zamiast pętli, `Objects.requireNonNull` na wszystkich polach, kwoty w `BigDecimal` i reguła wieku na początku, „bo jest najtańsza”. Każda z nich zmienia coś, na czym polegają klienci walidatora.

## Zadanie

1. Ustal, który test w `RegistrationContractTest` łapie każdą z czterech „kosmetycznych” zmian ze slajdu.
2. Uporządkuj `start/CustomerRegistrationValidator` wyłącznie refaktoryzacjami: Rename i Extract Method.

Nie zmieniaj:

- komunikatów i kolejności reguł,
- typu `double` w premii,
- sposobu kopiowania zgód,
- konstruktora.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Sprawdź kontrakt pułapka po pułapce.** Wprowadź tymczasowo każdą z czterech zmian (tabela niżej) i zobacz, który test pada. Potem cofnij zmianę.
   **Dlaczego:** test, którego nie widziałeś czerwonego, może niczego nie sprawdzać. Porządki zaczyna się dopiero wtedy, gdy wiadomo, że siatka trzyma.
2. **Rename.** Użyj Rename w IDE (⇧F6): `r` → `registration`, `e` → `email`, `a` → `at`, `p` → `phone`, `d` → `digits`, `x` → `consents`, `c` → `consent`, `b` → `bonus`.
   **Dlaczego:** automatyczna zmiana nazwy nie zmienia zachowania. To najtańszy pierwszy krok w kodzie, którego nie rozumiesz.
3. **Extract Method dla każdej reguły.** Wyodrębnij `requireValidEmail`, `requireAdult` i `requireValidPhoneIfGiven`. `validate` ma wołać je w tej samej kolejności co start.
   **Dlaczego:** nowa reguła domeny jednorazowej będzie miała swoje miejsce obok `requireValidEmail`. Kolejność wywołań to kolejność komunikatów.
4. **Stałe zamiast liczb.** Dodaj `ADULT_AGE` i `WELCOME_BONUS_RATE`. Zostaw `double` i `Math.round`.
   **Dlaczego:** nazwa stałej mówi, co znaczy liczba. Zmiana typu to osobna decyzja właściciela premii.

## Na co uważać

| „Porządek” | Co psuje u klienta | Test, który go łapie |
| --- | --- | --- |
| `requireNonNull(registration.phone())` na początku | formularz bez telefonu przestaje przechodzić | `formWithoutPhoneAndConsentsPasses` |
| `List.copyOf(registration.consents())` | NPE na pustym polu; moduł powitalny nie dopisze TERMS | `nullConsentIsSkipped`, `resultIsModifiable` |
| reguła wieku przed regułą e-maila | inny komunikat dla formularza łamiącego obie | `brokenEmailAndAgeReportsEmail` |
| premia w `BigDecimal` z `HALF_UP` | 20,70 zł daje 1,04 zł zamiast 1,03 zł | `doubleRoundingIsPinned` |

Jeśli któraś z tych zmian jest naprawdę potrzebna, to już nie refaktoryzacja – osobny commit i osobny test, który opisuje nowe oczekiwanie.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- Dla każdej z czterech pułapek wiesz, który test ją łapie, i widziałeś go czerwonego.
- `validate` składa się z trzech wywołań, a w klasie nie ma jednoliterowych nazw.
- Żaden test nie zmienił oczekiwania.

## Rozwiązanie

Rozwiązanie jest w pliku `solution/CustomerRegistrationValidator.java`. Zwróć uwagę na komentarze przy pętli kopiującej i przy `double`. Mówią, dlaczego ten kod **nie** został „uproszczony”. Bez nich następna osoba zrobi to przy kolejnych porządkach.

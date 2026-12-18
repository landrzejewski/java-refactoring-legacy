# m9/ex07 – Konto lojalnościowe, które kasa i infolinia pilnują każda inaczej

**Do sceny:** m9/s07 · **Slajdy:** 9.7
**Technika:** agregat z korzeniem jako jedynym wejściem, blokada optymistyczna z ograniczonym ponowieniem
**Kod:** `start/LoyaltyApp.java`, `start/CheckoutRedemption.java`, `start/HotlineRedemption.java` · kontrakt (nie zmieniaj): `LoyaltyAccounts`, `BeforeSave`, wyjątki `InsufficientPoints`, `DailyLimitExceeded`, `ConcurrentModification`; konstruktor `LoyaltyApp(clock, beforeSave)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m9.ex07_loyalty_account.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Klient wykorzystuje punkty na dwa sposoby: płaci nimi w kasie albo prosi infolinię o bon. Dział lojalności ma dwie reguły:

- saldo nigdy nie jest ujemne;
- klient wykorzystuje najwyżej 200 punktów dziennie, łącznie we wszystkich kanałach.

`LoyaltyAccount` ma same gettery i settery. Kasa (`CheckoutRedemption`) sprawdza saldo, ale nie limit. Infolinia (`HotlineRedemption`) sprawdza limit, ale nie saldo: konsultant może wydać bon na punkty, których klient nie ma. Repozytorium zapisuje bez wersji. Gdy klient płaci punktami w kasie, a w tej samej chwili konsultant wystawia bon, jedno wykorzystanie po cichu znika.

Dział lojalności chce dodać trzeci kanał: wymianę punktów w aplikacji mobilnej. Dziś oznaczałoby to trzecią wersję reguł.

## Zadanie

Zrób z `LoyaltyAccount` agregat, który sam pilnuje obu niezmienników, i zabezpiecz zapis blokadą optymistyczną. Oba kanały mają wołać tę samą operację konta. Przypadek użycia ponawia ją po konflikcie najwyżej 3 razy, za każdym razem wczytując konto od nowa.

Nie zmieniaj kontraktu, komunikatów wyjątków ani konstruktora `LoyaltyApp`.

## Kroki

1. **Przeczytaj `LoyaltyAccountContractTest`.** Grupa „luki ścieżek wejścia” i grupa „dwie sesje” w start charakteryzują błędy.
   **Dlaczego:** zamknięcie luk i wykrywanie konfliktów to świadome zmiany zachowania. W `SolutionTest` włączają je hooki, a w projekcie byłyby to osobne commity z akceptacją działu lojalności.
2. **Przenieś reguły do `LoyaltyAccount.redeem(points, today)`.** Najpierw saldo, potem limit dzienny, a zmiana pól dopiero po obu sprawdzeniach. Dodaj `earn(points)`. Usuń settery.
   **Dlaczego:** niezmiennik pilnowany w dwóch miejscach w końcu zostanie pominięty. Korzeń agregatu jest jedynym wejściem.
3. **Przełącz oba kanały na `account.redeem`.** Testy luk w `StartTest` padną, i tak ma być. Nadpisz w `StartTest` hook `everyPathEnforcesInvariants()`, żeby zwracał `true`. To świadoma zmiana zachowania: osobny commit.
   **Dlaczego:** trzeci kanał dostanie reguły za darmo.
4. **Dodaj wersję do konta i sprawdzanie wersji w `AccountRepository.save`.** Inna wersja w „bazie” to `ConcurrentModification`, a nie nadpisanie.
   **Dlaczego:** sprawdzenie salda ma sens tylko na stanie, którego nikt w międzyczasie nie zmienił.
5. **Dodaj ponawianie: najwyżej 3 próby, każda z ponownym wczytaniem konta.** Potem nadpisz w `StartTest` hook `detectsConcurrentModification()`, żeby zwracał `true`.
   **Dlaczego:** po przeładowaniu reguła widzi cudzą zmianę i może podjąć inną decyzję, np. odrzucić wykorzystanie, na które nie starcza już punktów.

## Na co uważać

- **Kolejność strażników.** Przy braku punktów i przekroczonym limicie naraz błędem jest `InsufficientPoints`. Łapie to `balanceCheckComesFirst`.
- **„Zmień, potem sprawdź”.** Odrzucone wykorzystanie nie może zużyć części limitu. Łapie to `rejectedRedemptionDoesNotUseLimit`.
- **Granice.** Wolno wykorzystać dokładnie całe saldo i dokładnie 200 punktów. Łapią to `redeemWholeBalance` i `limitBoundary`.
- **Ponowienie bez przeładowania.** Ponowny zapis tego samego, nieaktualnego obiektu daje kolejny konflikt zamiast nowej decyzji. Łapie to `concurrentRedemptionsRespectBalance`.
- **Ponawianie bez końca.** Łapie to `retriesAreBounded`.
- **Data „dziś”.** Data pochodzi z wstrzykniętego zegara, a nie z `LocalDate.now()`. Test `limitResetsNextDay` przesuwa zegar o dobę.

## Gotowe, gdy

- `StartTest` z oboma hookami ustawionymi na `true` i `SolutionTest` są zielone.
- `LoyaltyAccount` nie ma setterów, a reguły salda i limitu występują w kodzie dokładnie raz.
- Zapis konta sprawdza wersję, a ponowienie wczytuje konto od nowa w każdej próbie.

## Rozwiązanie

Rozwiązanie jest w `solution/`. Zwróć uwagę na dwie rzeczy:

- Oba kanały w `LoyaltyApp` wołają jedną prywatną metodę `redeem`. Klasy kanałów zniknęły, bo nie miały już własnej logiki. Gdy kanał dostanie własne reguły, np. opłatę za bon na infolinii, wróci jako osobna klasa poza agregatem.
- `today` liczymy raz, przed pętlą ponowień. Wszystkie próby dotyczą tej samej chwili żądania.

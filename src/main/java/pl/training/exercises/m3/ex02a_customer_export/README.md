# m3/ex02a – Eksport klientów dla marketingu i dla inspektora ochrony danych

**Do sceny:** m3/s02a · **Slajdy:** 3.2 (Zasada jednej odpowiedzialności · SRP: wspólny kod dwóch aktorów)
**Technika:** Extract Class według aktora, Rename; potem zmiana funkcjonalna w osobnym kroku
**Kod:** `start/CustomerExport.java` · kontrakt (nie zmieniaj): `MarketingExport`, `GdprReport`, `Customer`, `Exports.forMarketing()`, `Exports.forGdpr()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m3.ex02a_customer_export.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`CustomerExport` tworzy dwa zestawienia:

- **listę wysyłkową dla marketingu**, czyli klientów ze zgodą marketingową;
- **rejestr osób dla inspektora ochrony danych (RODO)**, czyli wszystkich klientów w formacie `NAZWISKO, Imię; e-mail`, uzgodnionym z działem prawnym.

Oba korzystają z prywatnej metody `displayName`.

Marketing zgłasza: „w newsletterze chcemy »Anna Nowak«, a nie »NOWAK, Anna«”. Zmiana w `displayName` to jedna linia i testy marketingu przejdą. Zmieni się jednak także rejestr RODO, a jego format zmienia tylko dział prawny.

## Zadanie

1. Rozdziel eksport według aktorów, bez zmiany zachowania.
2. Potem, jako osobny krok, wykonaj zmianę dla marketingu.

Nie zmieniaj kontraktu ani formatu rejestru RODO.

## Kroki

1. **Wypisz aktorów i ich oczekiwania.** Kto może zażądać zmiany każdej z metod? Czy `displayName` należy do obu?
   **Dlaczego:** SRP to „jeden aktor”, a nie „jedna metoda”. Bez nazwania aktorów nie wiadomo, gdzie ciąć.
2. **Extract Class dla każdego aktora,** np. `MailingListExport` i `DataSubjectRegister`, każda z **własną** metodą formatu nazwy. `Exports` zwraca nowe klasy.
   **Dlaczego:** dwie identyczne dziś metody formatu nie są powtórzeniem wiedzy. Należą do różnych aktorów i za chwilę będą różne.
3. **Nazwij metody językiem aktora,** np. `greetingName` i `legalName`.
   **Dlaczego:** kolejny programista nie użyje „nazwy do powitania” w dokumencie prawnym.
4. **Zmiana dla marketingu (to już nie refaktoryzacja).** `greetingName` zwraca `Imię Nazwisko`. W `StartTest` nadpisz hook `marketingGreetsByFirstName()` na `true`, jak w `SolutionTest`.
   **Dlaczego:** osobny commit i osobny test. Testy RODO nie zmieniają się i dalej przechodzą.

## Na co uważać

- **Zmiana we wspólnej metodzie.** Jeśli od razu zmienisz `displayName` i przestawisz hook, test marketingu przejdzie, a `gdprRegisterListsEveryone` padnie. To mechanizm ze slajdu.
- **Wspólny „formatter” po podziale.** Klasa `NameFormatter` z metodą `format(customer, boolean legal)` przywraca sprzężenie aktorów i dodaje flagę (zła abstrakcja ze sceny m3/s01b).
- **Filtr zgody należy do marketingu.** Rejestr RODO obejmuje także osoby bez zgody (test `consentDoesNotMatterForGdpr`).

## Gotowe, gdy

- `StartTest` jest zielony z hookiem `marketingGreetsByFirstName()` ustawionym na `true`.
- Lista wysyłkowa i rejestr RODO są w osobnych klasach, które nie mają wspólnej metody formatu.

## Rozwiązanie

`solution/MailingListExport.java` i `solution/DataSubjectRegister.java`. Przed zmianą dla marketingu obie klasy miały identyczną metodę formatu. Teraz mają różne, a zmiana dotknęła jednego pliku.

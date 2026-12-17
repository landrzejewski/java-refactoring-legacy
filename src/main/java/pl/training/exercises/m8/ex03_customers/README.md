# Moduł 8, ćwiczenie 3. Imię i nazwisko w osobnych kolumnach, bez przerwy w działaniu

**Techniki:** rozszerz i zwęź (Expand and Contract), wdrożenie etapowe, Extract Method, Safe Delete · **Slajdy:** 8.6, 8.3
**Kod:** `start/CustomerService.java` · **Test:** `mvn test -Dtest=CustomersTest` (albo ⌃R w IntelliJ na klasie `CustomersTest`)

## Sytuacja

`CustomerService` prowadzi katalog klientów sklepu: rejestruje klienta, wyświetla go jako „Nazwisko, Imię <e-mail>”, wita po imieniu, szuka po nazwisku i układa listę alfabetycznie. Dane leżą w tabeli `CustomerTable`, a imię i nazwisko zajmują w niej jedną kolumnę `name`. Każda metoda dzieli tę kolumnę sama, na pierwszej spacji:

```java
String name = row.get("name");
int space = name.indexOf(' ');
String last = space < 0 ? "" : name.substring(space + 1);
```

Ta sama reguła występuje pięć razy: w `format`, `greeting`, `findByLastName` i dwa razy w komparatorze `alphabetical`. Wyszukiwanie po nazwisku dzieli przy tym każdy wiersz tabeli. Dział obsługi klienta chce poprawiać imię i nazwisko osobno (np. `Jan Maria` + `Rokita`), a tego nie da się zapisać w jednej kolumnie.

Trzeba więc przejść na kolumny `firstName` i `lastName`. Sklep działa jednak bez przerwy. Podczas wdrożenia stara i nowa wersja aplikacji pracują przez chwilę na tej samej tabeli, a każde wydanie musi dać się wycofać. Zmiana „wszystko naraz” (nowe kolumny, przepisanie danych, nowy odczyt, usunięcie `name`) psuje starą wersję w chwili wdrożenia i zamyka drogę powrotu.

## Zadanie

Przeprowadź zmianę danych techniką rozszerz i zwęź (Expand and Contract), w krokach, z których każdy jest osobnym, bezpiecznym wydaniem. Na końcu tabela ma tylko kolumny `id`, `firstName`, `lastName` i `email`, a usługa zachowuje się na zewnątrz dokładnie tak jak dziś: dla wierszy starych i nowych. Nie zmieniaj `CustomerDirectory` ani `CustomerTable` (to kontrakt). Klienci usługi dalej podają pełne imię i nazwisko w jednym tekście.

## Kroki

Po każdym kroku uruchom `CustomersTest`. Grupa `Start` ma być zielona. Konstruktor `CustomerService(CustomerTable)` to „start aplikacji na produkcyjnej bazie”, a test zaczyna od tabeli z wierszami w starym formacie.

1. **Jedna reguła podziału.** Wydziel podział pełnego imienia i nazwiska do jednego miejsca (Extract Method, ⌥⌘M), np. do rekordu `PersonName(String firstName, String lastName)` z metodą `static PersonName parse(String fullName)`. Zastąp nim wszystkie pięć kopii. Reguła się nie zmienia: imię to pierwsze słowo, nazwisko to cała reszta, a jedno słowo to samo imię.
   **Dlaczego:** w kolejnych krokach tę samą regułę zastosują zapis (krok 2), odczyt starych wierszy (krok 3) i migracja (krok 4). Gdyby każde miejsce dzieliło po swojemu, „Maria Sklodowska Curie” mogłaby dostać w bazie inne nazwisko, niż pokazuje ekran. To czysta refaktoryzacja, więc jest osobnym wydaniem bez ryzyka.

2. **Rozszerz: zapisuj obie postaci.** `register` zapisuje dalej `name`, a obok niego `firstName` i `lastName` (z `PersonName.parse`). Odczyt się nie zmienia: wszystkie metody czytają `name`.
   **Dlaczego:** nowe dane od razu mają nowe kolumny, a stara wersja aplikacji ich nie zauważa, bo czyta tylko `name`. Wycofanie tego wydania jest bezpieczne. Nie łącz tego kroku z przełączeniem odczytu (slajd 8.3: nie łącz zmiany schematu z przełączeniem odczytu). Gdyby po wdrożeniu coś poszło źle, nie byłoby wiadomo, która połowa zawiodła.

3. **Przełącz odczyt, z powrotem do starej kolumny.** Wprowadź jedną metodę `nameOf(Map<String, String> row)`. Gdy wiersz ma `firstName`, bierze `firstName`/`lastName`. Gdy nie ma, wraca do `PersonName.parse(row.get("name"))`. Niech `display`, `greeting`, `findByLastName` i `alphabetical` korzystają tylko z niej.
   **Dlaczego:** wiersze sprzed kroku 2 (w teście `C1`-`C4`) nie mają nowych kolumn. Co ważniejsze, podczas wdrożenia stara wersja, działająca obok nowej, wciąż dopisuje wiersze z samym `name`. Bez powrotu do starej kolumny nowa wersja zgubiłaby tych klientów. `name` jest dalej zapisywane, więc wycofanie jest bezpieczne.

4. **Uzupełnij stare wiersze.** Napisz migrację, np. `NameMigration.backfill(CustomerTable)`. Dla wierszy bez `firstName` dzieli `name` i dopisuje nowe kolumny, a wierszy już wypełnionych nie rusza. Uruchamiaj ją w konstruktorze usługi, czyli przy starcie, tak jak migracje Flyway albo Liquibase. Powrót do `name` w `nameOf` zostaje.
   **Dlaczego:** po tym kroku prawie wszystkie wiersze czyta się z nowych kolumn. Migracja musi być idempotentna (drugie uruchomienie niczego nie zmienia), bo uruchomi ją każda instancja przy każdym starcie. Nie nadpisuje też wypełnionych kolumn, bo ktoś mógł je już poprawić ręcznie (np. `Jan Maria` + `Rokita`). Powrót do `name` musi zostać, dopóki gdziekolwiek działa poprzednia wersja i dopisuje wiersze po migracji.

5. **Zwęź, dopiero po okresie obserwacji.** Gdy żadna instancja starej wersji już nie działa, a nowe kolumny sprawdziły się w produkcji: `register` przestaje zapisywać `name`, a start aplikacji uruchamia najpierw `backfill` (dla ostatnich wierszy zapisanych przez starą wersję), potem usunięcie kolumny `name` ze wszystkich wierszy. Usuń powrót do `name` w `nameOf` i nieużywany kod (Safe Delete, ⌘⌦).
   **Dlaczego:** to jedyny krok, którego nie da się wycofać zmianą wersji. Stara aplikacja nie odczyta już tabeli bez `name`, a flaga w konfiguracji nie przywróci usuniętych danych (slajd 8.6). Dlatego jest osobny, ostatni i poprzedzony kopią danych. Migracja kończy się dopiero teraz, gdy znika stara kolumna i kod przejściowy.

## Gotowe, gdy

- `CustomersTest` jest zielony (wszystkie grupy).
- Reguła podziału imienia i nazwiska występuje w kodzie tylko raz.
- Po uruchomieniu usługi żaden wiersz tabeli nie ma kolumny `name`, a nowe wiersze dostają tylko `firstName` i `lastName`.
- Potrafisz powiedzieć dla każdego z kroków 2-5, czy da się go wycofać i dlaczego.

## Rozwiązanie

`solution/` zawiera stan po kroku 5 (`CustomerService`, `PersonName`, `NameMigration`). `solution/step4/CustomerService.java` pokazuje wersję sprzed zwężenia: zapis do obu postaci i odczyt z powrotem do `name`. W `CustomersTest` dodatkowe grupy dotyczą tylko rozwiązania. `SolutionStep4` uruchamia kontrakt na wersji sprzed zwężenia. `SolutionMigration` sprawdza podział przy migracji (nazwisko dwuczłonowe z łącznikiem i ze spacją, jedno słowo), idempotentność i usunięcie kolumny. `SolutionRollingDeploy` uruchamia starą (`start`) i nową wersję na jednej tabeli: obie widzą to samo, a po zwężeniu stara wersja już nie działa.

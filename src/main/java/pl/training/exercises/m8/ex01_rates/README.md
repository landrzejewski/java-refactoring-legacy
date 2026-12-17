# Moduł 8, ćwiczenie 1. Nowy dostawca kursów bez dnia przerwy

**Techniki:** gałąź w kodzie (Branch by Abstraction), Extract Method, Move, Extract Interface, przełącznik w konfiguracji · **Slajdy:** 8.1
**Kod:** `start/ExchangeService.java` · **Test:** `mvn test -Dtest=RatesTest` (albo ⌃R w IntelliJ na klasie `RatesTest`)

## Sytuacja

`ExchangeService` to kantor internetowy: przelicza kwoty (`convert`), podaje kurs krzyżowy (`quote`) i drukuje tabelę kursów (`board`). Kursy bierze od starego dostawcy `supplier/LegacyRateFeed`, który zwraca tekst w swoim formacie: nagłówek z datą, średniki, przecinek dziesiętny i kurs JPY oraz HUF za 100 jednostek.

Umowa ze starym dostawcą wygasa. Nowy dostawca `supplier/RatesApiClient` jest już w projekcie, ale nikt go nie używa. Kłopot w tym, że stary format zna każda metoda usługi i każda czyta go po swojemu:

- `convert` dzieli wiersz `split(";")` i pomija nagłówek przez `p.length != 3`;
- `quote` sprawdza wiersze wyrażeniem regularnym i buduje `HashMap`;
- `board` zaczyna pętlę od trzeciej linii i wyjmuje datę z pierwszej.

```java
for (String line : feed.split("\n")) {
    String[] p = line.split(";");
    if (p.length != 3 || p[0].equals("WALUTA")) {
        continue;
    }
    BigDecimal rate = new BigDecimal(p[2].replace(",", ".")).divide(new BigDecimal(p[1]));
```

Wymiana „na raz” oznacza przepisanie trzech metod w jednej długiej gałęzi i wdrożenie bez drogi powrotu. Wystarczy jedna pomyłka w dzieleniu przez jednostkę, a klienci JPY dostaną kwoty sto razy za duże.

## Zadanie

Wymień dostawcę kursów techniką gałęzi w kodzie (Branch by Abstraction): najpierw schowaj stary kod za abstrakcją, potem dopisz obok nową implementację i przełącznik w konfiguracji, a na końcu przełącz i usuń starą wersję. Każdy krok ma się nadawać do wdrożenia: `RatesTest` jest po nim zielony. Nie zmieniaj `CurrencyDesk` ani klas z `supplier/`: to kontrakt i zewnętrzne biblioteki.

## Kroki

Po każdym kroku uruchom `RatesTest`. Grupa `Start` ma być zielona.

1. **Wydziel stary kod do osobnej klasy, bez poprawiania.** W `quote` zaznacz pętlę, która buduje mapę kursów, i zrób z niej metodę (Extract Method, ⌥⌘M). Dołóż do niej odczyt daty z nagłówka (dziś robi to `board`) i przenieś ją do nowej klasy `LegacyExchangeRates` (Move, F6). Potem zastąp pętle w `convert` i `board` wywołaniem tej samej metody.
   **Dlaczego:** przełącznik w kroku 3 ma podmieniać jedną rzecz, a nie trzy kopie parsowania. Zielony test po tym kroku dowodzi, że trzy pętle w `ExchangeService` rzeczywiście robiły to samo. Nie poprawiaj przy tym reguł starego formatu. Ten krok to czysta refaktoryzacja, więc gdyby coś się zmieniło, nie byłoby wiadomo, czy winne jest przeniesienie, czy poprawka.

2. **Postaw przed starym kodem kontrakt w języku usługi.** Niech `LegacyExchangeRates` zwraca obiekt `RateTable` (data i kurs w PLN za 1 jednostkę, z metodą `plnPer(String currency)`, która zna PLN i rzuca wyjątek dla nieznanej waluty). Z klasy wyodrębnij interfejs `ExchangeRates` z jedną metodą `RateTable current()` (⌃T → Extract Interface). `ExchangeService` dostaje `ExchangeRates` w konstruktorze (Introduce Field, ⌥⌘F), a konstruktor bezargumentowy tworzy `LegacyExchangeRates`.
   **Dlaczego:** abstrakcja ma mówić językiem kantoru („ile złotych za jednostkę”), a nie językiem starego dostawcy. Gdyby interfejs zwracał surowy tekst albo liczbę jednostek, nowa implementacja musiałaby udawać stary format. Po tym kroku `ExchangeService` nie wie już, skąd pochodzą kursy. Kroki 1 i 2 to refaktoryzacja, więc mogą trafić do głównej gałęzi od razu.

3. **Dopisz nową implementację i przełącznik, domyślnie ustawiony na starą.** Napisz `ApiExchangeRates implements ExchangeRates`, która tłumaczy `RatesApiClient.latest()` na `RateTable`. Dodaj przełącznik, np. `enum RatesProvider { LEGACY, API }` z metodą `from(Map<String, String> config)`, która czyta klucz `rates.provider` (`legacy` albo `api`). Gdy klucza nie ma, wybiera `LEGACY`. Nieznana wartość ma zatrzymać start aplikacji wyjątkiem i nie wolno jej po cichu zamieniać na wartość domyślną. Konstruktor bezargumentowy `ExchangeService` wybiera implementację przez przełącznik z pustą konfiguracją. Uruchom ten sam kontrakt na nowej implementacji. Dopisz w `RatesTest` grupę (z importem `pl.training.exercises.m8.ex01_rates.supplier.RatesApiClient`):

   ```java
   @Nested
   class StartApi extends RatesContract {
       @Override
       protected CurrencyDesk desk() {
           return new pl.training.exercises.m8.ex01_rates.start.ExchangeService(
                   new pl.training.exercises.m8.ex01_rates.start.ApiExchangeRates(new RatesApiClient()));
       }
   }
   ```

   **Dlaczego:** nowy kod trafia do produkcji wyłączony, więc samo wdrożenie niczego nie zmienia dla klientów. Ten sam kontrakt zielony dla `Start` (stary dostawca) i `StartApi` (nowy) to dowód, że wymiana jest przezroczysta. Tu wychodzi na jaw różnica formatów: nowy dostawca podaje kurs JPY za 1 jednostkę, stary za 100. Bez kontraktu na obu implementacjach przepisanie tej reguły „na ślepo” byłoby najłatwiejszym miejscem na błąd.

4. **Przełącz na nową implementację i obserwuj.** Zmień wartość domyślną przełącznika na `API`. W prawdziwym systemie robi się to w konfiguracji środowiska, a nie w kodzie.
   **Dlaczego:** wycofanie to zmiana jednej wartości, bez nowego wydania. Dopóki stara implementacja żyje, droga powrotu jest otwarta. Zanim przejdziesz dalej, ustal, jak długo obserwujesz i po czym poznasz, że nowa wersja działa (slajd 8.1: przełącznik bez właściciela i terminu usunięcia sam staje się nowym legacy).

5. **Usuń starą wersję i przełącznik.** Usuń `LegacyExchangeRates` i `RatesProvider` (Safe Delete, ⌘⌦), a konstruktor bezargumentowy `ExchangeService` niech tworzy od razu `ApiExchangeRates`. Grupa `StartApi` w teście jest teraz zbędna, bo `Start` sprawdza już nową implementację. Usuń ją. W prawdziwym projekcie usunąłbyś też zależność od biblioteki starego dostawcy. Tutaj `LegacyRateFeed` zostaje, bo korzysta z niego rozwiązanie wzorcowe kroku 3.
   **Dlaczego:** migracja kończy się wtedy, gdy znika kod przejściowy, a nie wtedy, gdy ruszy nowa wersja. Martwa gałąź za przełącznikiem kusi, żeby kiedyś znów ją włączyć, a nikt już nie wie, czy nadal działa.

## Gotowe, gdy

- `RatesTest` jest zielony (wszystkie grupy).
- `ExchangeService` nie importuje niczego z `supplier/` poza miejscem, w którym tworzy implementację domyślną, i nie zawiera żadnego parsowania tekstu.
- W kodzie startowym nie ma `LegacyExchangeRates` ani przełącznika, a `convert`, `quote` i `board` korzystają z `RateTable`.
- Każdy z kroków 1-5 dałoby się wdrożyć osobno: po każdym test był zielony.

## Rozwiązanie

`solution/` zawiera stan końcowy (`ExchangeRates`, `RateTable`, `ApiExchangeRates`, `ExchangeService`). `solution/step3/` pokazuje, co dochodzi w kroku 3 i znika w kroku 5: `LegacyExchangeRates` oraz przełącznik `RatesProvider`. W `RatesTest` ten sam kontrakt działa na obu implementacjach (`SolutionStep3Legacy`, `SolutionStep3Api`), a grupa `SolutionSwitch` sprawdza sam przełącznik: wartość domyślną, wybór z konfiguracji i błąd dla nieznanej wartości. Takie testy przydadzą się również w Twoim kodzie.

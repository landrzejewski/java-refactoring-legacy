# Moduł 8, ćwiczenie 2. Cennik przesyłek przejmowany typ po typie

**Techniki:** figowiec dusiciel (Strangler Fig), weryfikacja w cieniu (Parallel Run), Extract Method, Extract Delegate · **Slajdy:** 8.1
**Kod:** `start/QuoteDesk.java`, `start/LegacyQuoteEngine.java` · **Test:** `mvn test -Dtest=QuotesTest` (albo ⌃R w IntelliJ na klasie `QuotesTest`)

## Sytuacja

`QuoteDesk` to wejście do wycen, z którego korzystają sklep internetowy i aplikacja kuriera. Sama wycena dzieje się w `LegacyQuoteEngine`, silniku ze starego systemu spedycyjnego. Ten silnik obsługuje listy, paczki i palety w jednej metodzie `calc` z parametrami `t`, `g`, `l`, `w`, `h`, `dv`. Typy przesyłek zna jako kody `"L"`, `"P"`, `"PL"`, a błąd zwraca jako tekst `"ERR:..."`.

```java
} else if (t.equals("P")) {
    if (g > 30000) {
        return "ERR:Paczka moze wazyc najwyzej 30 kg";
    }
    p = new BigDecimal("14.00");
    if (g > 5000) {
        int kg = (g - 5000 + 999) / 1000;
```

Zespół napisze wycenę od nowa, ale nie chce przełączać wszystkiego jednego dnia. Reguły starego silnika są nieoczywiste: liczy się każdy rozpoczęty kilogram, gabaryt to zarówno najdłuższy bok, jak i suma boków, a ubezpieczenie paczki i palety liczy się według różnych stawek. Gdyby nowa wycena pomyliła się w którejś z nich, klienci od razu dostaliby złe ceny, a po zmianie nikt nie umiałby szybko wrócić do starej.

## Zadanie

Postaw w `QuoteDesk` fasadę, która dla każdego typu przesyłki decyduje, kto liczy cenę: stary system, nowa wycena w cieniu czy już sama nowa wycena. Przejmij listy (aż do pełnego przełączenia) i paczki (do etapu weryfikacji w cieniu). Palety zostają w starym systemie. Po każdym kroku klient dostaje te same ceny i `QuotesTest` jest zielony. Nie zmieniaj `QuoteService` ani `Shipment` (to kontrakt). Nie poprawiaj też `LegacyQuoteEngine`: ten kod ma zniknąć, a nie wyładnieć.

## Kroki

Po każdym kroku uruchom `QuotesTest`. Grupa `Start` ma być zielona.

1. **Fasada zamiast bezpośredniego wywołania.** Wydziel całe ciało `QuoteDesk.quote` (mapowanie typu na kod, wywołanie `calc`, zamianę `"ERR:"` na wyjątek) do nowej klasy `LegacyQuotes implements QuoteService`. Możesz użyć Extract Method (⌥⌘M), a potem Move (F6), albo od razu ⌃T → Extract Delegate. `QuoteDesk` ma pole `QuoteService legacy`, tabelę tras `Map<String, Route>` (np. `enum Route { LEGACY, SHADOW, MODERN }`) i dla każdego typu woła `legacy`.
   **Dlaczego:** fasada to jedyne miejsce, w którym zapada decyzja, kto odpowiada. Klienci wołają `QuoteDesk` jak dotąd i nie zauważą zmiany. Tłumaczenie `"ERR:"` i kodów `"L"`/`"P"`/`"PL"` trafia do `LegacyQuotes`, bo dotyczy starego systemu. Gdy stary system zniknie, zniknie razem z nim. Ten krok nie zmienia zachowania, więc można go wdrożyć od razu.

2. **Nowa wycena pierwszego typu, obok starej.** Napisz `ModernQuotes implements QuoteService`, która na razie umie tylko listy (`"LETTER"`). Dla innych typów rzuca `UnsupportedOperationException`. Pisz ją od zera, z nazwanymi stałymi, na podstawie reguł wyczytanych ze starego kodu i z `QuotesContract`. Nie kopiuj metody `calc`. Na razie żadna trasa nie prowadzi do `ModernQuotes`.
   **Dlaczego:** nowy kod może trafić do głównej gałęzi i do produkcji, zanim obsłuży choć jedno żądanie. Skoro i tak jest pisany od nowa, niech od początku mówi językiem cennika (`LETTER_MAX_GRAMS`), a nie językiem `t`, `g`, `dv`.

3. **Weryfikacja w cieniu dla listów.** Ustaw trasę `LETTER → SHADOW`. Dla takiej trasy fasada liczy cenę starym systemem i to ją zwraca, a obok liczy ją nową wyceną i porównuje. Różnicę albo wyjątek z nowej wyceny zapisuje w raporcie, np. w klasie `DiscrepancyReport` z listą wpisów. Wywołanie nowej wyceny obejmij `try`/`catch`. Porównuj przez `equals`, a nie `compareTo`, bo klient widzi także liczbę miejsc po przecinku.
   **Dlaczego:** tak nowa wycena liczy na prawdziwym ruchu, ale klient nadal dostaje sprawdzoną odpowiedź. Jej błąd, a nawet awaria, trafia tylko do raportu (slajd 8.1: awaria cienia jest izolowana). Cień działa tu bezpiecznie, bo wycena nie ma skutków ubocznych. Gdyby fasada wysyłała maile albo obciążała kartę, nie wolno by jej było liczyć dwa razy.

4. **Przełącz listy na nową wycenę.** Gdy raport dla listów jest pusty, zmień trasę na `LETTER → MODERN`. Od tej chwili kontrakt w grupie `Start` sprawdza listy liczone przez `ModernQuotes`.
   **Dlaczego:** dopiero teraz klient dostaje odpowiedź z nowego kodu. Wycofanie to zmiana jednego wpisu w tabeli tras. Zgodność w cieniu nie dowodzi poprawności, bo obie wersje mogą mieć ten sam błąd. Dlatego kontrakt z granicami (500/501 g, 1000/1001 g) dalej pilnuje wyniku.

5. **Paczki: powtórz kroki 2 i 3.** Dopisz w `ModernQuotes` paczki (rozpoczęte kilogramy ponad 5 kg, gabaryt, ubezpieczenie 1% powyżej 500) i ustaw `PARCEL → SHADOW`. Sprawdź, czy cień działa. Na chwilę zrób w `ModernQuotes` błąd w progu ubezpieczenia, np. tak, żeby ubezpieczenie obejmowało też wartość równą dokładnie 500. Grupa `Start` zostaje zielona, bo odpowiada stary system, ale wpis pojawia się w raporcie. Napisz test, który przepuszcza przez fasadę zestaw paczek i oczekuje pustego raportu (wzór: `SolutionParallelRun`). Cofnij błąd.
   **Dlaczego:** w trybie cienia kontrakt z definicji nie widzi błędów nowej wyceny. Sygnałem jest raport rozbieżności, więc ktoś musi go czytać, a w produkcji powinien mieć alert. Palety zostają w `LEGACY`. Typ, którego nie ma w tabeli tras, obsługuje stary system, więc nowe typy też trafiają domyślnie tam.

6. **Plan zakończenia (bez kodu w tym ćwiczeniu).** Zapisz w opisie zmiany, co dalej: `PARCEL → MODERN` po okresie obserwacji, potem palety tą samą drogą, a na końcu usunięcie `LegacyQuotes`, `LegacyQuoteEngine` i tabeli tras. Wtedy `QuoteDesk` po prostu deleguje do nowej wyceny.
   **Dlaczego:** figowiec kończy pracę dopiero wtedy, gdy stary kod znika. Fasada ma tylko kierować ruch. Jeśli zaczną do niej trafiać reguły cennika, powstanie trzeci system do utrzymania.

## Gotowe, gdy

- `QuotesTest` jest zielony (wszystkie grupy).
- `QuoteDesk` nie zawiera żadnej reguły cennika, tylko tabelę tras i delegowanie.
- Listy liczy `ModernQuotes` (`MODERN`), paczki są weryfikowane w cieniu (`SHADOW`), a palety obsługuje stary system.
- Wyjątek albo inna cena z nowej wyceny w trybie cienia nie zmienia odpowiedzi dla klienta, tylko trafia do raportu.
- Masz test, który przepuszcza paczki przez cień i sprawdza, że raport jest pusty.

## Rozwiązanie

`solution/QuoteDesk.java` (fasada z tabelą tras i cieniem), `solution/legacy/LegacyQuotes.java` (stare wywołanie, bez zmian), `solution/modern/ModernQuotes.java` (nowa wycena listów i paczek). W `QuotesTest` dodatkowe grupy dotyczą tylko rozwiązania. `SolutionRouting` sprawdza na sztucznych implementacjach, kto odpowiada przy każdej trasie oraz że różnica, inna skala i awaria trafiają do raportu, a klient dostaje starą cenę. `SolutionParallelRun` sprawdza, że nowa wycena paczek zgadza się ze starą.

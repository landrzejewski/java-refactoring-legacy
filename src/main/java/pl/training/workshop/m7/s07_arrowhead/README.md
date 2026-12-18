# Moduł 7, scena s07. Remove Arrowhead Antipattern - bramka rezerwacji

**Technika:** Extract Method, Replace Nested Conditional with Guard Clauses (Invert If Condition) · **Slajd:** 7.7
**Kod:** `start/BookingGate.java` · **Test:** `scripts/warsztat.sh test m7/s07` (albo ⌃R w IntelliJ na `S07EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s07”

## Teoria

**Antywzorzec strzałki (Arrowhead)** to metoda, w której warunki są zagnieżdżone w sobie, a właściwe działanie leży na najgłębszym poziomie wcięcia. Często wynika z zasady jednego punktu wyjścia, sensownej w językach bez automatycznego zwalniania zasobów. W Javie, z `finally` i try-with-resources, uzasadnienie zniknęło, a koszt został: żeby wiedzieć, kiedy wykona się instrukcja, trzeba złożyć warunki z kilku poziomów.

**Klauzula strażnicza (guard clause)** sprawdza przypadek szczególny na początku i od razu kończy metodę. Fowler: Replace Nested Conditional with Guard Clauses. Każdy przypadek szczególny ma własną linię, a główna ścieżka stoi na końcu, bez wcięć. Warunki odwraca się pojedynczo, od zewnętrznego, operacją IDE (Invert If Condition), z testem po każdym.

Dwie pułapki. Kolejność strażników to priorytet błędów: dla danych łamiących dwie reguły klient dostaje komunikat pierwszej. Instrukcje na końcu metody pierwotnej wykonywały się dla każdej ścieżki, więc wczesny `return` w tej samej metodzie by je pominął. Dlatego najpierw wydziela się decyzję do osobnej metody.

## Sytuacja

`BookingGate.book` ma pięć zagnieżdżonych `if`, a `BOOKED` leży na piątym poziomie. Wynik jest niesiony w zmiennej `result`, a po drzewie warunków stoi wpis do audytu:

```java
        } else {
            result = "NO_SCREENING";
        }
        audit.add(attempt.email() + " -> " + result); // dla KAŻDEJ ścieżki
        return result;
```

Żeby ustalić, kiedy wychodzi `SOLD_OUT`, trzeba przeczytać cztery poziomy warunków. Kto wstawi pierwszy wczesny `return` w `book()`, ten zgubi wpis do audytu.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s07 0 1` (0 = start).

1. **Extract Method - decyzja oddzielona od efektu (`step1`).** Całe drzewo trafia dosłownie do prywatnej `decide()`. `book()` woła ją, zapisuje audyt i zwraca wynik.
   **Dlaczego:** od teraz wczesne `return` w `decide()` nie ominą audytu. Bez tego kroku spłaszczanie byłoby niebezpieczne.
2. **Odwrócenie zewnętrznego warunku (`step2`).** "Brak seansu" zwracamy od razu na początku `decide()`, znika jeden poziom i jeden `else`.
   **Dlaczego:** jeden poziom na raz, test po każdym. Czerwony test wskazuje dokładnie, który ruch coś zepsuł.
3. **Spłaszczenie pozostałych poziomów (`step3`).** Każdy przypadek szczególny to strażnik z `return`, zmienna `result` znika z `decide()`, `BOOKED` stoi na końcu.
   **Dlaczego:** warunki czyta się z góry na dół w tej samej kolejności co w start, więc priorytet błędów jest zachowany.

## Na co uważać

- Guard clause wstawiona w `book()` zamiast w `decide()`: test zobaczy brak wpisu w audycie.
- Zmiana kolejności strażników: np. zablokowany klient z zerową liczbą miejsc musi dostać `CUSTOMER_BLOCKED`, a nie `NO_SEATS_REQUESTED`.
- Ręczne odwracanie warunków na granicy: zaprzeczeniem `requestedSeats() <= freeSeats()` jest `>`, a nie `>=`. Pomyłka przesuwa przypadek "dokładnie tyle wolnych" do `SOLD_OUT`.
- Przy wielu warunkach z różnymi wynikami lepsza bywa tabela reguł albo polimorfizm (moduł 6).

## Testy

- `S07EquivalenceTest` - macierz gałęzi dla start i trzech kroków: ścieżka główna, granica "dokładnie tyle wolnych", każdy błąd osobno i kombinacje sprawdzające priorytet warunków. Każdy przypadek porównuje wynik ORAZ zawartość audytu.

## Efekt

`step3/BookingGate.decide()` to pięć strażników i jeden `return "BOOKED"`, bez zagnieżdżeń i bez zmiennej wyniku. Audyt jest zapisywany w jednym miejscu dla każdego wyniku. Nowa reguła (np. limit miejsc na klienta) to jedna nowa linia w odpowiednim miejscu kolejności.

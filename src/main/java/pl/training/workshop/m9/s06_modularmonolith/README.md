# Moduł 9, scena s06. Kampania: CineLegacy jako modularny monolit

**Techniki:** Move Class, Move Method, Replace Array with Object, Replace Nested Conditional with Guard Clauses, zdarzenia domenowe, test architektury · **Slajdy:** 9.9, 7.10
**Kod:** `start/CinemaManager.java`, `start/LegacyDb.java` · **Test:** `scripts/warsztat.sh test m9/s06` (albo ⌃R w IntelliJ na `S06GoldenMasterTest` i `S06ArchitectureTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/09-od-monolitu-do-modulow.md`, sekcja „Scena s06”

## Teoria

Podział klasy i podział systemu to dwa różne zadania. Klasę dzieli się według odpowiedzialności (to zrobiła kampania m7/s13), a system według obszarów biznesu i własności danych. Etapy mają stałą kolejność:

1. **pakiety** - klasy trafiają do modułów, dawna klasa główna zostaje fasadą; zależności stają się widoczne w importach (scena s01);
2. **dane** - każda tabela dostaje właściciela, inni korzystają z jego API (scena s02);
3. **komunikacja** - cykle zastępuje się zdarzeniami (scena s05);
4. **ochrona granic** - wnętrza modułów zostają ukryte, a dozwolone zależności zapisuje test architektury (scena s01, krok 3).

Kolejność nie jest dowolna. Przeniesienie klas jest tanie i ujawnia prawdziwe zależności. Właściciel danych musi być znany, zanim powstaną zdarzenia, bo dopiero wtedy wiadomo, kto je publikuje. Ochrona granic na końcu utrwala osiągnięty stan. Po każdym etapie golden master musi dawać wynik identyczny ze starym systemem, a poprawki reguł (np. `double` w cenach) robi się osobno.

W dużym systemie nie robi się czterech etapów naraz dla wszystkich modułów. Wybiera się jeden obszar, który często się zmienia, i przeprowadza przez wszystkie etapy tylko jego (wycinek pionowy).

## Sytuacja

`start` to stan po m7/s13 (kod jest ten sam co `m7/s13_godclass/step4`). `CinemaManager` deleguje cennik, powiadomienia i raporty, ale wszystkie klasy leżą w jednym pakiecie, a dane w globalnej klasie `LegacyDb` z trzema mapami. Metody `book`, `pay` i `cancel` nadal mieszają cztery obszary. Płatność zmienia punkty wprost w globalnej mapie:

```java
b.markPaid(card);
String email = b.email();
int points = (int) (b.ticketsSum() / 10);
LegacyDb.LOYALTY.put(email, LegacyDb.LOYALTY.getOrDefault(email, 0) + points);
```

Anulowanie rzutuje kolumny seansu z tablicy `Object[]`, zwalnia miejsca, liczy zwrot i odbiera punkty. Raporty czytają seanse z tej samej tablicy co sprzedaż. Publiczne API `CinemaManager` jest kontraktem: musi zostać takie samo przez całą kampanię.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m9/s06 0 1` (0 = start).

1. **Moduły jako pakiety, CinemaManager jako fasada (`step1`).** Klasy trafiają do `repertoire`, `sales`, `payments`, `loyalty`, `notifications` i `reporting` (Move Class). Metody `book`, `pay`, `cancel`, `expireOld` i `use` przechodzą do `sales.BookingService`, a `addScreening` i `freeSeats` do `repertoire.Screenings` (Move Method, ciała bez zmian). `LegacyDb` zostaje poza modułami.
   **Dlaczego:** klienci starego API nie zauważają niczego. Test architektury pokazuje stan bez upiększeń: sprzedaż zna wszystkie trzy mapy, mapę seansów znają trzy moduły, a sprzedaż jest w cyklu z powiadomieniami, bo one korzystają z jej klasy `Formats`.
2. **Dane dostają właścicieli, LegacyDb znika (`step2`).** Tablica `Object[]` staje się klasą `Screening`, która sama sprawdza i zajmuje miejsca (Replace Array with Object), a mapa seansów prywatnym polem `Screenings`. `Loyalty` przejmuje punkty i regułę (`award`, `takeBack`, `pointsFor`). Rezerwacje i numeracja przechodzą do `BookingRepository`, a raporty czytają opublikowany rekord `SoldTickets`. Przy okazji `book` dostaje klauzule strażnicze zamiast trzech zagnieżdżonych `if`.
   **Dlaczego:** to ruch ze sceny s02 na prawdziwym bałaganie. Znika globalny stan, więc każdy test dostaje świeży system bez czyszczenia map. `double` w cenach zostaje, bo jego poprawka zmieniłaby zachowanie.
3. **Zdarzenia zamiast wywołań (`step3`).** Sprzedaż ogłasza pięć zdarzeń zebranych w zapieczętowanym typie `SalesEvent` i nie zna już powiadomień ani programu lojalnościowego. `Loyalty` i `NotificationService` reagują w metodzie `on`. `Formats` przechodzi do małego wspólnego jądra `shared`. Lista odbiorców jest jawna w `CinemaManager.publish`.
   **Dlaczego:** cykl znika. Zdarzenia są synchroniczne, więc golden master się nie zmienia. Kolejność maili wynika z kolejności zdarzeń, a nie odbiorców: dziś wysyła je tylko jeden odbiorca. Zależność powiadomień od programu lojalnościowego jest uczciwa, bo treść maila zawiera liczbę punktów.
4. **Wąskie API i bramka architektury (`step4`).** `Screening` staje się wnętrzem repertuaru, na zewnątrz wychodzi rekord `ScreeningInfo`, a miejsca zajmuje się przez `Screenings.takeSeats`. `Booking` traci `public`. Z modułu sprzedaży widać tylko `BookingService`, `SoldTickets` i `SalesEvent`. `S06ArchitectureTest` zapisuje dziesięć dozwolonych zależności.
   **Dlaczego:** bez tego kroku struktura rozpadnie się w kilka miesięcy, bo pierwszy pośpieszny import będzie wyglądał niewinnie. Test zamienia umowę zespołu w regułę sprawdzaną przy każdym budowaniu.

## Na co uważać

- Zdarzenia w kroku 3 są synchroniczne. Wyjątek odbiorcy przerwie płatność po obciążeniu karty, jak w scenie s05 w start. Skrzynkę nadawczą dokłada się, gdy skutek ma prawo zawieść niezależnie.
- `Screenings.refusal` i `Screenings.takeSeats` to dwa wywołania, a `takeSeats` nie sprawdza reguł ponownie. W jednym wątku to bezpieczne. Przy równoległej sprzedaży sprawdzenie i zmiana muszą być jedną operacją agregatu seansu z kontrolą wersji (scena s04).
- Świadomie zostały: `double` w cenach, statusy jako liczby, statyczna bramka płatności i poczta. Każda z tych zmian to osobna, mała refaktoryzacja z modułów 4, 6 i 7.
- Rozpoczęcie od mikroserwisów. Błędną granicę modułu poprawia się w IDE w godzinę, a błędną granicę serwisu miesiącami.
- Wszystko przez zdarzenia. Przepływu nie da się wtedy przeczytać, a proste pytanie wymaga korelacji dwóch wiadomości.

## Testy

- `S06GoldenMasterTest` - „jeden dzień kina” (`S06Script`, ten sam scenariusz co golden master starego systemu) uruchomiony na `start` i każdym kroku. Wynik, łącznie z mailami, SMS-ami i operacjami bramki w kolejności, musi być identyczny z `workshop/cinema-manager.approved.txt`. Każdy wariant ma adapter `Driver` we własnym pakiecie testowym.
- `S06ArchitectureTest` - postęp kampanii w liczbach. Po kroku 1 moduły dzielą tabele i mają cykl, po kroku 2 nie ma wspólnych tabel, ale cykl zostaje, po kroku 3 nie ma ani wspólnych tabel, ani cykli. Dla kroku 4 test zapisuje dziesięć dozwolonych zależności i listę typów, których moduły używają nawzajem.

## Efekt

Sześć modułów biznesowych i małe wspólne jądro, żadnych wspólnych tabel, żadnych cykli i lista dozwolonych zależności w teście. System nadal jest jedną aplikacją z jednym wdrożeniem, ale zespół może zmieniać jeden moduł bez czytania pozostałych. Gdyby któryś moduł naprawdę wymagał osobnego skalowania, dałoby się go wydzielić: ma już API, własne dane i zdarzenia.

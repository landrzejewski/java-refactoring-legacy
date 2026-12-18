# Moduł 7, scena s13. Remove God Class - kampania na kopii CinemaManager

**Technika:** Remove God Classes: Extract Class, Move Method, Replace Array with Object (typ `Booking`), repozytorium jako jedyny dostęp do danych · **Slajd:** 7.10
**Kod:** `start/CinemaManager.java` (kopia `pl.training.workshop.legacy.CinemaManager`) · **Test:** `scripts/warsztat.sh test m7/s13` (albo ⌃R w IntelliJ na `S13GoldenMasterTest` i `S13StatusPathsTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s13”

## Teoria

Klasa Bóg (Arthur Riel) skupia większość logiki obszaru, a inne klasy są przy niej pojemnikami na dane. Lanza i Marinescu rozpoznają ją po trzech metrykach naraz: wysoka złożoność metod (WMC), niska spójność (TCC poniżej jednej trzeciej) i intensywne korzystanie z cudzych danych (ATFD). Długość pliku jest objawem, nie definicją. Taka klasa zmienia się przy prawie każdym zgłoszeniu i nie da się jej przetestować bez budowania dużej części systemu.

Odruch "napiszmy ją od nowa" jest ryzykowny: stara klasa zawiera reguły i poprawki, których nikt nie spisał, a korzyść pojawia się dopiero po zakończeniu całości. Alternatywą jest **kampania pionowych wycinków**. Każdy krok wydziela jedną spójną część (cały cennik, całe powiadomienia), przenosi kod bez zmian, a stara klasa zostaje fasadą o tym samym publicznym API. Po każdym kroku test charakteryzujący (golden master) musi dać identyczny wynik.

Zasady kampanii: dane bez typu (`Object[]`, mapy z kluczami tekstowymi) zamieniamy na klasy wcześnie, bo od tej chwili pilnuje ich kompilator. Kroków nie łączymy z poprawkami ani z nowymi funkcjami. Kampania kończy się, gdy kolejne wycinki przestają ułatwiać planowane zmiany.

## Sytuacja

`start/CinemaManager` to kopia starego systemu: 300 linii, w których żyją rezerwacje i miejsca, cennik, płatności, zwroty, lojalność, maile i SMS-y, raporty i rozliczenia. Dane leżą w globalnych mapach `LegacyDb` jako tablice z magicznymi indeksami:

```java
LegacyDb.BOOKINGS.put(id, new Object[] {screeningId, email, phone,
        seats, types, web, total, 0, clock.get(), null, sum});
...
int points = (int) (((Double) b[10]) / 10);
```

Kwoty są na `double`, statusy i formaty to liczby. Każde zgłoszenie, z każdego działu, zmienia tę klasę, a pomyłki w indeksie kompilator nie wyłapie. Oryginał w pakiecie `legacy` i jego golden master zostają nietknięte.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s13 0 1` (0 = start).

1. **Wycinek "cennik" - `PricingService` (`step1`).** Pętla cen z rabatem grupowym i zaokrągleniem trafia do `ticketsSum()`, opłata online do `bookingFee()`. Metody dostają nazwane wartości, a nie wiersz `Object[]`.
   **Dlaczego:** cennik to czyste obliczenie, bez stanu i efektów, więc najbezpieczniejszy pierwszy wycinek. `double` przeniesione dosłownie, kwoty identyczne co do bitu.
2. **Wycinek "powiadomienia" - `NotificationService` (`step2`).** Wszystkie maile i SMS-y przez jedną klasę, format kwot w `Formats`.
   **Dlaczego:** `CinemaManager` decyduje, kiedy powiadomić, a `NotificationService`, co napisać. Kolejność efektów (mail przed SMS-em, powiadomienie po zapisie) bez zmian.
3. **Wycinek "rezerwacje" - `Booking` i `BookingRepository` zamiast `Object[]` (`step3`).** Każdy indeks dostaje nazwę (`b[7]` to `status()`, `b[10]` to `ticketsSum()`), dostęp do mapy ma jednego właściciela.
   **Dlaczego:** od teraz pomyłkę w polu wyłapie kompilator. Magazyn nadal jest globalny i status nadal jest liczbą: to osobne decyzje.
4. **Wycinek "raporty" - `ReportService` (`step4`).** `dailyReport` i `settlement` przeniesione dosłownie, czytają rezerwacje przez repozytorium. W `CinemaManager` zostają metody, które tylko delegują.
   **Dlaczego:** zmiana magazynu rezerwacji nie dotknie raportów. `CinemaManager` jest fasadą o niezmienionym API.

## Na co uważać

- "Przepiszmy to od nowa" zamiast pionowych wycinków: brak punktu, w którym system jest zielony i gotowy do wdrożenia.
- Poprawianie błędów "przy okazji" (np. `double` na `BigDecimal`) w kroku strukturalnym: golden master nie powie, która zmiana dała inny wynik (patrz scena s14).
- Zmiana kolejności efektów przy wydzielaniu (np. SMS przed mailem, mail przed zapisem rezerwacji).
- Przeniesienie stanu z `LegacyDb` do pól usług: zmienia współdzielenie stanu między instancjami `CinemaManager`.
- Brak atomowości: wyjątek przy wysyłce po zapisie rezerwacji zostawia rezerwację bez maila. Tak było w start, ale po podziale łatwiej to przeoczyć.

## Testy

- `S13GoldenMasterTest` - scenariusz "jednego dnia kina" (`S13Script`, ten sam co golden master legacy) dla start i czterech kroków. Porównuje pełny wektor: wyniki wywołań, maile, SMS-y, operacje bramki, raport dzienny i rozliczenia. Oczekiwany tekst to kopia `src/test/resources/workshop/cinema-manager.approved.txt`.
- `S13StatusPathsTest` - krótki scenariusz rzadkich ścieżek statusu, których dzień kina nie odwiedza: płatność za wykorzystaną i anulowaną rezerwację, anulowanie nieopłaconej (zwrot 0.00, bez operacji bramki), nieznany identyfikator. Krok 3 przepisuje każdy odczyt statusu, więc te gałęzie też muszą być pilnowane.
- Każdy wariant ma adapter `Driver` w pakiecie testowym (dostęp do haka `clock` i globalnego stanu).

## Efekt

W `step4` `CinemaManager` jest fasadą o niezmienionym publicznym API, a cennik, powiadomienia, dostęp do rezerwacji i raporty mają po jednym właścicielu. Świadomie zostają: `double` w kwotach, globalny `LegacyDb`, seanse jako `Object[]`, statusy jako liczby. Następny wycinek wybieramy pod najbliższą zmianę, np. nowa zasada zwrotów to dobry powód, żeby wydzielić zwroty i typ `Screening`.

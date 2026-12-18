# Moduł 9, scena s02. Jedna baza danych, jeden właściciel tabeli

**Techniki:** Move Method, opublikowany odczyt (model opublikowany), schemat na moduł · **Slajdy:** 9.6
**Kod:** `start/sales/Sales.java`, `start/loyalty/Loyalty.java`, `start/reporting/Reports.java` · **Test:** `scripts/warsztat.sh test m9/s02` (albo ⌃R w IntelliJ na `S02EquivalenceTest` i `S02TableOwnershipTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/09-od-monolitu-do-modulow.md`, sekcja „Scena s02”

## Teoria

Moduły bez wspólnych importów mogą być mocno sprzężone przez wspólne tabele. Fowler nazywa bazę używaną jako punkt integracji kilku modułów bazą integracyjną. Zmiana kolumny może wtedy zepsuć moduł, który w kodzie wyglądał na niezależny, a żadne narzędzie oparte na importach tego nie pokaże.

We wspólnej bazie granicą modułu jest **własność tabeli**. Dokładnie jeden moduł zmienia tabelę i zna jej kolumny. Pozostałe proszą go o operację albo czytają dane, które opublikował. Nie trzeba do tego dzielić bazy na kilka serwerów.

Kolejność ma znaczenie: najpierw zapis (to on psuje dane), potem odczyt, na końcu uprawnienia w bazie. Jedna baza zachowuje przy tym zalety: wspólną kopię zapasową i transakcję obejmującą kilka tabel.

## Sytuacja

`start` ma trzy moduły i zero importów między nimi. Wszystkie dostają jednak tę samą `Database`:

| Moduł | `bookings` | `loyalty_points` |
| --- | --- | --- |
| sales | odczyt i zapis | **odczyt i zapis** |
| loyalty | **odczyt i zapis** | odczyt i zapis |
| reporting | **odczyt** | - |

`Sales.pay` sama nalicza punkty w tabeli programu lojalnościowego. `Loyalty.payWithPoints` sama sprawdza status rezerwacji i oznacza ją jako opłaconą. Reguła „opłacić można tylko nową rezerwację” istnieje więc w dwóch modułach. `Reports.revenue` zna kolumnę `status` i wartość `"PAID"`, więc nowy status opłaconej rezerwacji po cichu zepsuje raport.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m9/s02 0 1` (0 = start).

1. **Do tabeli pisze tylko właściciel (`step1`).** `Loyalty` dostaje operacje `award` i `spendForFreeTicket`, które jako jedyne zmieniają `loyalty_points`. `payWithPoints` przechodzi do sprzedaży (Move Method), bo to sprzedaż odpowiada za status rezerwacji. `Sales` dostaje `Loyalty` w konstruktorze.
   **Dlaczego:** ukryta zależność przez bazę zamienia się w jawny import. Liczba zależności w kodzie rośnie z zera do jednej i to jest postęp: wcześniej też istniała, tylko nikt jej nie widział. Kolejność sprawdzeń zostaje: najpierw status, potem punkty, więc „za mało punktów” niczego nie zmienia.
2. **Odczyt przez właściciela (`step2`).** Sprzedaż publikuje `paidBookings()` z rekordami `PaidBooking(bookingId, amount)`. `Reports` korzysta z tego odczytu zamiast z tabeli. Przy okazji `book` zapisuje kolumnę `id`, bo rekord potrzebuje identyfikatora.
   **Dlaczego:** `PaidBooking` to kontrakt, a tabela to szczegół. Kształt danych obiecuje właściciel, a nie ten, kto czyta. Przy dużych raportach właściciel może zamiast metody opublikować widok SQL albo tabelę odczytową. Zasada zostaje ta sama.
3. **Schemat na moduł (`step3`).** Powstaje `Schema`: część wspólnej bazy z listą tabel jednego modułu, z przedrostkiem modułu w nazwie (`sales.bookings`). Moduły dostają `Schema` zamiast `Database`, a uprawnienia przydziela `CinemaApp`.
   **Dlaczego:** granica przestaje być umową. Próba użycia cudzej tabeli rzuca wyjątek przy pierwszym uruchomieniu, a nie dopiero na przeglądzie kodu. W prawdziwej bazie to osobny schemat i użytkownik dla każdego modułu.

## Na co uważać

- Klucze obce między schematami modułów. Pilnują spójności, ale wiążą migracje i kolejność usuwania danych. Na granicy modułu zwykle wystarcza identyfikator.
- Zapytanie z `JOIN` przez tabele kilku modułów, ukryte w raporcie albo narzędziu analitycznym. Test architektury kodu go nie zobaczy, uprawnienia w bazie tak.
- Wyzwalacze i procedury składowane, które piszą do cudzych tabel.
- Zakaz odczytu bez alternatywy. Jeśli właściciel nie publikuje potrzebnych danych, ktoś obejdzie regułę.

## Testy

- `S02EquivalenceTest` - te same polecenia w czterech wariantach: płatność z punktami, nieopłacona rezerwacja poza raportem, darmowy bilet za punkty (kwota 0), za mało punktów i podwójna płatność. Na końcu raport i stan punktów.
- `S02TableOwnershipTest` - druga mapa z `ModuleMap`: kto zna którą tabelę. `startHasNoImportsBetweenModulesButSharesTables` dokumentuje stan wyjściowy (zero importów, wspólne tabele) i jest pomijany, gdy start zawiera już późniejszy krok. Po kroku 1 cudzą tabelę czyta już tylko raport, od kroku 2 każda tabela ma jednego właściciela i nie ma cykli. `step3SchemaRefusesForeignTables` sprawdza komunikat odmowy.

## Efekt

Każdą tabelę zna jeden moduł, a użycie cudzej kończy się błędem. Zmiana kolumny w `bookings` przestaje zagrażać raportom i programowi lojalnościowemu. Gdyby kiedyś moduł miał dostać własną bazę, najtrudniejsza część byłaby już zrobiona.

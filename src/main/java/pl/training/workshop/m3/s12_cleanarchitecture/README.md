# Moduł 3, scena s12. Clean Architecture - use case, dane na granicy, composition root

**Technika:** Extract Class, Move Method, porty i adaptery (Extract Interface z potrzeby), Move Class, Introduce Parameter, Change Signature · **Slajd:** 3.4 (Reguła zależności, Korzeń kompozycji, Wydzielenie przypadku użycia z kontrolera), 9.4
**Kod:** `start/ReservationController.java` (świat zewnętrzny: `RowStore.java`, `Outbox.java`; punkt wejścia: `start/CinemaApplication.java`) · **Test:** `scripts/warsztat.sh test m3/s12` (albo ⌃R w IntelliJ na `S12EquivalenceTest`, `S12UseCaseTest`, `S12DependencyRuleTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/03-zasady-dobrego-projektowania.md`, sekcja „Scena s12”

## Teoria

Czysta architektura (Martin), architektura heksagonalna (Cockburn) i cebulowa (Palermo) różnią się nazwami i liczbą warstw, ale opierają się na jednej regule zależności: kod polityki (przypadki użycia, reguły biznesowe) nie zależy od kodu mechanizmów (HTTP, baza, broker). Gdy przypadek użycia musi coś zapisać albo wysłać, korzysta z portu, czyli interfejsu zdefiniowanego po swojej stronie i nazwanego swoim językiem. Adapter implementuje port przy użyciu konkretnej techniki. To jest DIP ze sceny s11 zastosowany do całej aplikacji.

Przez granicę przechodzą proste struktury danych: rekordy, a nie `Map` z parametrami HTTP ani wiersze `Object[]`. Całość składa jedno miejsce blisko startu, composition root (Seemann). Tylko ono zna wszystkie konkretne klasy, a reguł biznesowych nie zawiera.

Architekturę wyznacza kierunek importów, a nie nazwy katalogów. Granica, której nikt nie sprawdza, z czasem przestaje obowiązywać, dlatego warto ją sprawdzać testem. Cena: dodatkowe typy. Opłaca się, gdy aplikacja ma realne reguły i efekty zewnętrzne, które trzeba testować osobno. W prostym CRUD-zie warstwy dodają kod bez zysku.

## Sytuacja

`ReservationController.handle` przyjmuje żądanie „HTTP” (`Map<String, String>`) i robi wszystko: parsuje parametry, liczy cenę (format plus 10.00 za każde miejsce od rzędu 10), zapisuje wiersz `Object[]` w `RowStore`, publikuje komunikat w `Outbox` i buduje odpowiedź.

```java
String id;
try {
    id = db.insert(new Object[] {email, format, rows.size(), total});
} catch (IllegalStateException e) {
    return "503 " + e.getMessage();
}
outbox.publish("reservation-created", id + ";" + email + ";" + total);
return "201 " + id + " " + total;
```

Reguła ceny i kolejność „najpierw zapis, potem powiadomienie” są splecione z formatem żądania, kolumnami tabeli i tematem komunikatu. Przypadku użycia nie da się wywołać bez HTTP i bazy. Test wchodzi przez `CinemaApplication.reservationController(db, outbox)`, więc zmiany konstruktorów go nie psują.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m3/s12 0 1` (0 = start).

1. **Extract Class: przypadek użycia (`step1`).** Wycena, zapis i publikacja trafiają do `BookSeats.execute`, z rekordami `BookSeatsCommand` (wejście) i `Booking` (wynik). Walidacja „brak miejsc” przechodzi do przypadku użycia jako `IllegalArgumentException`. Kontroler tylko tłumaczy: parametry na komendę, wynik na „201”, wyjątki na 400 i 503.
   **Dlaczego:** przypadek użycia czyta się jak scenariusz: sprawdź, wyceń, zapisz, powiadom. Wciąż jednak zna kolumny tabeli i temat komunikatu.
2. **Porty i adaptery (`step2`).** Rekord `NewReservation`, porty `ReservationStore.save` i `BookingNotifier.reservationCreated`, adaptery `RowStoreReservationStore` i `OutboxBookingNotifier`. `BookSeats` przyjmuje porty, adaptery składa na razie kontroler.
   **Dlaczego:** porty nazywają potrzebę przypadku użycia, a mapowanie na `Object[]` i temat komunikatu żyją w adapterach. Kolejność „zapis, potem powiadomienie” jest jawną decyzją w `execute`.
3. **Move Class: granica w pakietach (`step3`).** Przypadek użycia, rekordy i porty idą do pakietu `app`, kontroler i adaptery do `adapter`. Zmieniają się tylko pakiety i importy.
   **Dlaczego:** granica staje się widoczna w strukturze kodu. `app` nie importuje niczego z `adapter`, adaptery importują `app`. Kompilator tego nie pilnuje (to jeden moduł), więc pilnuje test `S12DependencyRuleTest`.
4. **Composition root (`step4`).** Kontroler dostaje gotowy `BookSeats` przez konstruktor (Introduce Parameter) i traci parametry `db`, `outbox` (Change Signature). `CinemaApplication.reservationController` składa cały graf.
   **Dlaczego:** tylko composition root zna wszystkie konkrety. Podmiana bazy to zmiana tylko tam. Kontener DI nie jest potrzebny.

## Na co uważać

- Kopiowanie szablonu czterech folderów bez sprawdzenia kierunku importów. Katalogi `app` i `adapter` nic nie znaczą, jeśli `app` importuje bazę.
- Osobny model na każdej granicy „bo tak trzeba”. `NewReservation` ma sens, bo oddziela znaczenie pól od kolejności kolumn w `Object[]`.
- Reguły biznesowe w composition root albo w kontrolerze, np. walidacja miejsc w kontrolerze.
- Kolejność „zapis, potem powiadomienie” nie daje atomowości. Gdy zapis się udał, a powiadomienie nie, zapis zostaje. W systemie rozproszonym potrzebny byłby outbox transakcyjny.
- Mapowanie wyjątków: kontroler zamienia każdy `IllegalArgumentException` z przypadku użycia na 400, a każdy `IllegalStateException` na 503. Port zapisu musi więc zgłaszać niedostępność bazy właśnie jako `IllegalStateException`, co zapisano w jego kontrakcie.

## Testy

- `S12EquivalenceTest` - z zewnątrz (odpowiedź, zapisane wiersze, komunikaty) start i cztery kroki zachowują się tak samo: IMAX z jednym miejscem VIP, brak e-maila, brak miejsc, baza niedostępna (503 i brak powiadomienia).
- `S12UseCaseTest` - przypadek użycia z kroku 4 na lambdach zamiast adapterów, bez HTTP, `RowStore` i `Outbox`: `savesThenNotifies` (cena 3D z miejscem VIP, zapis, potem powiadomienie) i `doesNotNotifyWhenSavingFails`.
- `S12DependencyRuleTest` - reguła zależności sprawdzana na importach plików: w kroku 1 `BookSeats` jeszcze importuje `RowStore` i `Outbox` (punkt odniesienia), od kroku 2 już nie, a w krokach 3 i 4 żaden plik w `app` nie importuje `adapter`, `RowStore` ani `Outbox`.

## Efekt

Przypadek użycia działa i daje się przetestować bez HTTP i bazy, adaptery są wymienialne w jednym miejscu, a granicę przekraczają rekordy. Koszt to osiem typów więcej, uzasadniony dwoma realnymi efektami zewnętrznymi i protokołem ich kolejności. Kierunek zależności pilnuje test, a nie dobra wola.

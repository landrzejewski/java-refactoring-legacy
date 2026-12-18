# m9/ex00 – Wysyłka i powiadomienia: ile naprawdę łączy dwa moduły z jednym importem

**Do sceny:** m9/s00 · **Slajdy:** 9 (bez numeru) – Postacie sprzężenia, Sprzężenie i spójność
**Technika:** macierz dostępu do tabel i lista sprzężeń jako żywa dokumentacja (slajdy 8.4 i 9.9, krok 2)
**Kod:** `start/` (`ShopApp`, moduły `customers`, `orders`, `shipping`, `notifications`), do uzupełnienia: `start/CouplingMap.java` · kontrakt (nie zmieniaj): `Shop`, `Database`, `Coupling`, `CouplingDocumentation`, konstruktor `ShopApp(Database)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m9.ex00_coupling_map.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Zespół wysyłki chce zmienić kod statusu „wysłane” z `S` na `SHIPPED` i dodać drugiego przewoźnika. Według grafu importów moduł wysyłki zależy tylko od powiadomień, a z modułem zamówień nie ma nic wspólnego:

```
shipping -> notifications   (NotificationService)
```

Zanim ktokolwiek zacznie zmieniać kod, trzeba ustalić, kogo ta zmiana dotknie. `ShippingService` i `NotificationService` czytają i piszą tabele w `Database`, a analiza importów tego nie widzi.

## Zadanie

Uzupełnij `start/CouplingMap.java` tak, żeby opisywała wszystkie sprzężenia modułów `shipping` i `notifications`:

- `tableOwners()`: właściciel każdej z czterech tabel;
- `tableAccess()`: macierz „moduł × tabela × odczyt/zapis” we wpisach `"<moduł> reads|writes <tabela>"`;
- `couplings()`: sprzężenia przez kod, przez bazę i czasowe, każde z dowodem w polu `evidence`.

Nie zmieniaj kodu modułów: to ćwiczenie diagnostyczne, nie przebudowa. Testy dokumentacji są pomijane, dopóki `couplings()` jest puste. Pierwszy wpis je włącza i od tej chwili mapa musi być kompletna.

## Kroki

1. **Przeczytaj `ShippingService.ship` i `NotificationService.shipmentSent`.** Wypisz na kartce każde wywołanie `db.select`, `db.selectAll`, `db.insert` i `db.update` z nazwą tabeli.
   **Dlaczego:** sprzężenie przez bazę widać tylko w treści metod, nie w importach.
2. **Ustal właściciela każdej tabeli.** Właściciel to moduł, który tworzy wiersze i powinien jako jedyny znać strukturę tabeli.
   **Dlaczego:** dopiero właściciel pozwala odróżnić dostęp do własnej tabeli od dostępu do cudzej (slajd 9.6).
3. **Wpisz macierz (`tableAccess`) i właścicieli (`tableOwners`).** Dodaj jedno sprzężenie przez kod, żeby włączyć testy. Uruchom testy: `tableAccessMatchesObservedAccess` porówna Twoją macierz z dziennikiem bazy.
   **Dlaczego:** dziennik bazy jest obiektywny. Jeśli pominiesz odczyt, test pokaże różnicę.
4. **Dopisz sprzężenia przez bazę:** każdy dostęp do cudzej tabeli to wpis `DATABASE` od modułu czytającego lub piszącego do właściciela tabeli.
   **Dlaczego:** to lista par, które według grafu importów są niezależne.
5. **Dopisz sprzężenie czasowe.** Uruchom demonstrację `notificationFailureLeavesShipmentWithoutStatus` i opisz w `evidence`, co zostaje po błędzie.
   **Dlaczego:** sprzężenia czasowego nie wyliczy żadne narzędzie. Trzeba je znaleźć, czytając kolejność wywołań.

## Na co uważać

- **Odczyt też jest sprzężeniem.** Moduł, który tylko czyta cudzą tabelę, psuje się przy zmianie jej kolumn albo kodów. Pominięty odczyt wykryje test `tableAccessMatchesObservedAccess`.
- **Cykl niewidoczny w importach.** Wysyłka woła powiadomienia (kod), a powiadomienia czytają tabelę przesyłek (baza). Graf importów nie ma cyklu, a moduły zależą od siebie w obie strony. Wykrywa to test `hiddenCycleIsDocumented`.
- **Częściowe skutki.** Błąd powiadomienia przerywa nadanie po zapisaniu przesyłki. Przesyłka istnieje, a zamówienie nadal ma status `P`. Wpis `TEMPORAL` sprawdza test `temporalCouplingIsDocumented`.
- **Dziennik widzi tylko przebyte ścieżki.** Macierz porównujemy z dziennikiem po scenariuszach z SMS-em i e-mailem. Ścieżka bez testu nie pojawi się w dzienniku.

## Gotowe, gdy

- `StartTest` jest zielony i **nic nie jest pominięte** (11 testów).
- Każdy wpis w `couplings()` ma dowód w `evidence`, zrozumiały bez czytania kodu.
- Umiesz odpowiedzieć: które zmiany w module zamówień (kolumna, kod statusu) zepsułyby wysyłkę albo powiadomienia?

## Rozwiązanie

Rozwiązanie jest w pliku `solution/CouplingMap.java`, a kod modułów jest taki sam jak w start. Zwróć uwagę na dwie rzeczy:

- Powiadomienia czytają **trzy** cudze tabele (`orders`, `customers`, `shipments`). To najbardziej sprzężony moduł, choć nie importuje niczego.
- Para `notifications -> shipping` (odczyt `shipments`) razem z wywołaniem `shipping -> notifications` tworzy cykl. Naprawa to zdarzenie `ShipmentDispatched` niosące numer przesyłki (ćwiczenie m9/ex08).

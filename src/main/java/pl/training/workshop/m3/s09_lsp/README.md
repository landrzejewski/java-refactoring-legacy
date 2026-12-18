# Moduł 3, scena s09. LSP i test kontraktowy

**Technika:** Extract Interface, Replace Inheritance with Delegation · **Slajd:** 3.2 (Zasada podstawienia Liskov, warunki wstępne i końcowe, przykład naruszenia kontraktu)
**Kod:** `start/Hall.java`, `start/ReadOnlyHall.java` (klienci: `BoxOffice`, `OccupancyReport`) · **Test:** `scripts/warsztat.sh test m3/s09` (albo ⌃R w IntelliJ na `S09ContractTest` i `S09EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/03-zasady-dobrego-projektowania.md`, sekcja „Scena s09”

## Teoria

Zasada podstawienia Liskov: program napisany dla typu T ma działać tak samo poprawnie, gdy dostanie obiekt podtypu S. Kompilator sprawdza tylko nazwy i typy metod. Nie sprawdza, czy podtyp dotrzymuje obietnic typu bazowego, czyli jego kontraktu.

Kontrakt opisują warunki wstępne (co musi być prawdą przed wywołaniem), warunki końcowe (co metoda gwarantuje po wywołaniu) i niezmienniki. Podtyp dotrzymuje kontraktu, jeśli nie wzmacnia warunków wstępnych (nie odrzuca tego, co typ bazowy przyjmował), nie osłabia warunków końcowych i zachowuje niezmienniki. Może przyjmować więcej i gwarantować więcej, ale nie mniej.

`UnsupportedOperationException` nie jest sam w sobie ani dobry, ani zły. Ocenia się go względem kontraktu typu bazowego. Jeśli kontrakt nie przewiduje odmowy, podtyp, który odmawia, łamie LSP. Zgodność sprawdza test kontraktowy: ten sam zestaw sprawdzeń uruchamiany dla każdej implementacji. Daje on dowody dla sprawdzonych stanów, a nie formalny dowód.

## Sytuacja

`Hall` ma udokumentowany kontrakt `reserve`: wolne miejsce zostaje zajęte, `freeSeats()` maleje o 1, zajęte miejsce daje `IllegalStateException`. Kontrakt nie przewiduje odmowy. `ReadOnlyHall extends Hall` (plan zamkniętego seansu, potrzebny raportom) nadpisuje `reserve`:

```java
public class ReadOnlyHall extends Hall {
    @Override
    public void reserve(int seat) {
        throw new UnsupportedOperationException("sala archiwalna - tylko do odczytu");
    }
}
```

Podtyp wzmacnia warunek wstępny do „nigdy”. Kasa (`BoxOffice.sell(Hall, int)`), która dostanie salę archiwalną, wybucha w czasie działania programu, choć wszystko się kompiluje. Raport obłożenia przyjmuje całą `Hall`, choć potrzebuje tylko odczytu.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m3/s09 0 1` (0 = start).

1. **Extract Interface (`step1`).** Z `Hall` wydzielamy rolę odczytu `SeatMap` (`isFree`, `freeSeats`, `capacity`), bez `reserve`. `OccupancyReport.describe` przyjmuje `SeatMap`. `ReadOnlyHall` na razie się nie zmienia.
   **Dlaczego:** nazywamy dwie różne obietnice: odczyt planu i rezerwację. Sala archiwalna spełnia pierwszą doskonale, problemem jest tylko to, że dziedziczy drugą.
2. **Replace Inheritance with Delegation (`step2`).** `ReadOnlyHall` implementuje tylko `SeatMap` i deleguje do prywatnej `Hall`. Nadpisana `reserve` znika, `Hall` staje się `final` i traci chroniony konstruktor.
   **Dlaczego:** zamiast wyjątku w czasie działania mamy błąd kompilacji. Spróbuj przekazać `ReadOnlyHall` do `BoxOffice.sell`: kompilator odmówi. Kontraktu `Hall` nie łamie już żadna klasa.

## Na co uważać

- „Kompiluje się, więc jest podstawialne”: kompilator nie sprawdza kontraktów domenowych.
- Test kontraktowy uruchamiany tylko dla jednej implementacji niczego nie dowodzi o pozostałych.
- `instanceof ReadOnlyHall` w kasie jako „naprawa” przenosi koszt naruszenia na każdego klienta.
- Delegacja zmienia moment wykrycia złych danych. Konstruktor sali archiwalnej wpisuje zajęte miejsca przez `Hall.reserve`, więc miejsce spoza sali rzuca wyjątek już przy tworzeniu obiektu. W `start` takie dane przechodziły i po cichu psuły `freeSeats()`. Dla poprawnych danych zachowanie jest takie samo.
- Równie poprawna alternatywa: osłabić kontrakt bazowy (np. dodać `canReserve()`). Wtedy odmowa przestaje łamać LSP, ale każdy klient musi ją obsłużyć.

## Testy

- `S09ContractTest` - testy kontraktowe:
  - `everyHallObeysTheReserveContract` - `obeysReserveContract` dla `Hall` z start i obu kroków (wolne miejsce zostaje zajęte, licznik maleje, druga rezerwacja to `IllegalStateException`). `ReadOnlyHall` z kroku 2 nie jest już `Hall`, więc kompilator nie pozwala dodać go do tej listy;
  - `everySeatMapObeysTheReadContract` - kontrakt odczytu dla `ReadOnlyHall` z obu kroków i `Hall` z kroku 2;
  - `readOnlyHallAsSubclassBreaksTheReserveContract` - ten sam test kontraktowy uruchomiony dla `ReadOnlyHall` jako `Hall` kończy się `UnsupportedOperationException`. To dowód naruszenia. Sprawdzamy go na kopii z kroku 1, bo `start` jest edytowany na żywo.
- `S09EquivalenceTest` - kasa na zwykłej sali i raport na sali archiwalnej dają te same wyniki we wszystkich wariantach.

## Efekt

Dwie role, dwa kontrakty, dwa testy kontraktowe. Sala archiwalna obiecuje tylko odczyt i tę obietnicę dotrzymuje. Przekazanie jej do kasy to błąd kompilacji, a nie wyjątek u klienta.

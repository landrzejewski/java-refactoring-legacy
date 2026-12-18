# Moduł 3, scena s10. ISP z perspektywy klienta

**Technika:** Extract Interface (interfejsy ról), Change Signature, Safe Delete · **Slajd:** 3.2 (Zasada segregacji interfejsów, ISP: interfejsy ról)
**Kod:** `start/CinemaAdminService.java` (klienci: `CashDesk`, `RevenueReport`, `ScheduleBoard`; implementacja: `InMemoryBackOffice`) · **Test:** `scripts/warsztat.sh test m3/s10` (albo ⌃R w IntelliJ na `S10ClientFakeTest` i `S10EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/03-zasady-dobrego-projektowania.md`, sekcja „Scena s10”

## Teoria

Zasada segregacji interfejsów: klient nie powinien zależeć od metod, których nie używa. Klientem jest kod, który korzysta z interfejsu, a nie klasa, która go implementuje. Dlatego interfejsy projektuje się z perspektywy klientów.

Zależność od nieużywanych metod ma konkretne koszty. Zmiana sygnatury potrzebnej jednemu klientowi dotyka pozostałych (rekompilacja, przegląd, wdrożenie). Obiekt zastępczy w teście musi implementować wszystkie metody, także te, których test nie dotyczy. Druga implementacja grubego interfejsu często kończy się `UnsupportedOperationException` w połowie metod, czyli naruszeniem LSP.

Rozwiązaniem są interfejsy ról. Każdy klient dostaje zestaw metod potrzebnych do jednej roli, a jedna klasa może implementować kilka ról. Rola może mieć kilka metod, jeśli klient używa ich razem. ISP nie znaczy „jedna metoda na interfejs”.

## Sytuacja

`CinemaAdminService` ma osiem metod. Kasa używa dwóch (`sellTicket`, `refundTicket`), raport dwóch (`dailyRevenue`, `ticketsSold`), tablica seansów trzech, a `updateTicketPrice` woła tylko konfiguracja.

```java
public interface CinemaAdminService {
    String sellTicket(String title, int seat);
    String refundTicket(String ticketId);
    BigDecimal dailyRevenue();
    int ticketsSold(String title);
    void scheduleScreening(String title, LocalTime start);
    void cancelScreening(String title);
    List<String> screenings();
    void updateTicketPrice(BigDecimal price);
}
```

Fake w teście kasy musi implementować wszystkie osiem metod, z czego sześć rzuca „nie dotyczy”. Zmiana harmonogramu dotyka kasy, choć kasa harmonogramu nie używa.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m3/s10 0 1` (0 = start).

1. **Extract Interface, po jednej roli na klienta (`step1`).** Powstają `TicketSales` (kasa), `SalesFigures` (raport) i `ScreeningSchedule` (tablica). Gruby interfejs rozszerza wszystkie trzy i sam deklaruje już tylko `updateTicketPrice`. Konstruktory klientów przyjmują swoją rolę (Change Signature).
   **Dlaczego:** role nazywamy z perspektywy klienta, nie implementacji. Gruby interfejs zostaje jako suma ról, więc `InMemoryBackOffice` w tym kroku się nie zmienia, a klientów da się przełączać pojedynczo.
2. **Safe Delete grubego interfejsu (`step2`).** `InMemoryBackOffice` implementuje wprost trzy role, `updateTicketPrice` traci `@Override`, a `CinemaAdminService` znika.
   **Dlaczego:** nikt już od niego nie zależy. Zmiana ceny nie dostaje interfejsu, bo jej jedynym klientem jest konfiguracja i interfejs niczego by nie chronił.

## Na co uważać

- ISP jako „jedna metoda na interfejs”. `TicketSales` ma dwie metody, bo to jedna spójna rola.
- Interfejs dla każdej klasy „bo mock”. Łatwość mockowania nie dowodzi dobrego projektu.
- Sprzężenie nie znika. Kasa nadal zależy od zaplecza, tylko przez węższy, stabilniejszy kontrakt.
- Kolejność: najpierw role i przełączenie klientów, dopiero potem usunięcie grubego interfejsu. Odwrotnie trzeba by zmienić wszystko naraz.

## Testy

- `S10EquivalenceTest` - ten sam dzień pracy kasy, raportu i tablicy seansów (planowanie, odwołanie, sprzedaż, zwrot) daje ten sam wynik w start i obu krokach.
- `S10ClientFakeTest` - ISP widziany z testu klienta:
  - `fatInterfaceForcesAFakeOfTheWholeBackOffice` - fake grubego interfejsu (jak w start, tu z kroku 1, bo start jest edytowany na żywo) ma osiem metod, sześć z nich „nie dotyczy”;
  - `step2CashDeskNeedsOnlyItsRole` - fake roli `TicketSales` ma dwie metody i wystarcza kasie.

## Efekt

Każdy klient zależy tylko od swojej roli, a fake kasy ma dwie metody zamiast ośmiu. Zmiana harmonogramu nie dotyka już kasy ani raportu. Implementacja zaplecza jest nadal jedna, bo ISP dotyczy klientów, a nie liczby klas.

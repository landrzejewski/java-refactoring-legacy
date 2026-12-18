# Moduł 4, scena s11. Encapsulate Collection - trzy kontrakty listy miejsc

**Technika:** Encapsulate Collection · **Slajd:** 4.8
**Kod:** `start/Booking.java`, `start/SeatDesk.java` · **Test:** `scripts/warsztat.sh test m4/s11` (albo ⌃R w IntelliJ na `S11EquivalenceTest` i `S11CollectionContractTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/04-podstawowe-refaktoryzacje.md`, sekcja „Scena s11”

## Teoria

Ukrycie pola z kolekcją za getterem nie wystarcza, jeśli getter zwraca samą kolekcję. Klient, który dostał referencję do wewnętrznej listy, może dodawać i usuwać elementy bez wiedzy właściciela. Właściciel traci wtedy kontrolę nad regułami o zawartości: limitem, zakazem powtórzeń, aktualizacją sumy czy blokadą zmian po opłaceniu.

Encapsulate Collection oddaje właścicielowi kontrolę nad członkostwem: zmiany idą przez jego metody (`addSeat`, `removeSeat`), a getter daje tylko odczyt. Mechanika: ukryj pole, dodaj metody dodawania i usuwania, przepisz klientów, którzy zmieniali listę z gettera, i dopiero wtedy zmień getter na wersję tylko do odczytu. Kolejność jest ważna, bo klient, który zmienia listę z gettera, po zmianie dalej się kompiluje, a błąd wychodzi w działaniu.

To, co zwraca getter, jest osobnym kontraktem:

| Wynik gettera | Klient zmienia listę | Widzi późniejsze zmiany właściciela |
| --- | --- | --- |
| ta sama lista (alias) | tak | tak |
| `Collections.unmodifiableList(seats)`, widok | nie (`UnsupportedOperationException`) | tak |
| `List.copyOf(seats)`, migawka | nie (`UnsupportedOperationException`) | nie |

## Sytuacja

```java
public final class Booking {
    public final List<Seat> seats = new ArrayList<>();
    ...
}
// SeatDesk
booking.seats.add(seat);
booking.seats.remove(seat);
```

`final` blokuje tylko przypisanie nowej listy. Każdy może dodać, usunąć albo wyczyścić miejsca z pominięciem rezerwacji.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m4/s11 0 1` (0 = start).

1. **Operacje w właścicielu, getter bez zmiany kontraktu (`step1`).** Pole staje się prywatne, `seats()` zwraca tę samą listę, a `addSeat` i `removeSeat` powstają z kodu `SeatDesk` (Extract Method, potem Move Method). `SeatDesk` woła tylko te operacje.
   **Dlaczego:** to wciąż czysta refaktoryzacja: kontrakt odczytu jest taki sam jak przy publicznym polu, więc klienci, których jeszcze nie przepisaliśmy, działają dalej.
2. **Niemodyfikowalny widok (`step2`).** `seats()` zwraca `Collections.unmodifiableList(seats)`.
   **Dlaczego:** to pierwsza zmiana kontraktu: klient nie zmieni już listy, ale dalej widzi bieżący stan. Bezpieczna dopiero wtedy, gdy żaden klient nie zmienia listy przez getter.
3. **Migawka (`step3`).** `seats()` zwraca `List.copyOf(seats)`.
   **Dlaczego:** drugi, inny kontrakt: lista pobrana wcześniej nie pokaże miejsc dodanych później. Pokazujemy obie wersje, bo wybór zależy od klientów.

## Na co uważać

- Niemodyfikowalność chroni członkostwo, a nie wnętrze elementów. Tu `Seat` to niezmienny rekord, więc to wystarcza. Przy mutowalnych elementach nie wystarczy.
- `List.copyOf` odrzuca `null` i dla listy już niemodyfikowalnej może zwrócić ten sam obiekt, więc nie opieraj kontraktu na tożsamości.
- Widok przeglądany w pętli, gdy właściciel zmienia listę, rzuca `ConcurrentModificationException`.
- Konstruktor albo setter, który przyjmuje listę z zewnątrz bez kopii, zostawia klientowi alias do stanu właściciela.
- Zmiana `List` na `Set` „przy okazji” zmienia zachowanie duplikatów. Test ma przypadek z tym samym miejscem dwa razy.

## Testy

- `S11EquivalenceTest` - te same miejsca i ta sama kwota po operacjach kasy dla wszystkich wariantów: wybór, zwolnienie i duplikat, pusta rezerwacja, zwolnienie miejsca, którego nie ma.
- `S11CollectionContractTest` - tabela z sekcji „Teoria” jako test. Dla każdego wariantu sprawdza, czy klient może zmienić listę z gettera i czy wcześniej pobrana lista widzi późniejsze zmiany. Tu celowo nie ma równoważności: `step2` i `step3` zmieniają kontrakt gettera.

## Efekt

Kasa działa tak samo na każdym etapie, a lista jest pod kontrolą `Booking`. Który getter jest rozwiązaniem, zależy od klientów: widok dla ekranu sali, który pokazuje bieżący stan, migawka dla potwierdzenia wysyłanego e-mailem.

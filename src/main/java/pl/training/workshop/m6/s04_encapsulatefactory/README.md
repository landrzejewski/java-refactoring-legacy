# Moduł 6, scena s04. Encapsulate Classes with Factory - bilety

**Technika:** Encapsulate Classes with Factory (Creation Method, Move Method, ograniczenie widoczności) · **Slajd:** 6.5
**Kod:** `start/BoxOffice.java`, `start/tickets/*` · **Test:** `scripts/warsztat.sh test m6/s04` (albo ⌃R w IntelliJ na `S04EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s04”

## Teoria

Kerievsky nazywa nieprzyzwoitym ujawnieniem (Indecent Exposure) sytuację, w której klienci tworzą obiekty klas konkretnych przez `new`, choć do pracy potrzebują tylko wspólnego interfejsu. Każdy klient zna wtedy wszystkie klasy i regułę wyboru między nimi, więc nowy wariant zmienia każdego klienta.

Encapsulate Classes with Factory chowa klasy konkretne za fabryką. **Fabryka** w ujęciu Kerievsky'ego to zwykła klasa z metodami tworzącymi (Creation Method), czyli metodami, które zwracają nowy obiekt i mają nazwę mówiącą, co tworzą. To nie to samo co Metoda wytwórcza (Factory Method) ani Fabryka abstrakcyjna z katalogu Bandy Czworga. Klient zna tylko interfejs (`Ticket`) i fabrykę (`Tickets`).

Mechanika: najpierw metoda tworząca dla każdej klasy i przełączenie na nią klientów, potem przeniesienie reguły wyboru do fabryki, a na końcu ograniczenie widoczności klas konkretnych do pakietu. Widoczność zmienia się ostatnia, bo dopiero wtedy kompilator może potwierdzić, że nikt spoza pakietu ich nie używa.

Cena: jeszcze jedna klasa i obowiązek przechodzenia przez nią. Przy jednej klasie i jednym kliencie fabryka nic nie ukrywa. Uwaga na kod, który tworzy obiekty z pominięciem kompilatora (refleksja, kontenery DI, deserializacja) - po odebraniu `public` może przestać działać.

## Sytuacja

`BoxOffice` (inny pakiet niż bilety) tworzy `StandardTicket` i `VipTicket` przez `new` i sam zna regułę „rząd 10 i dalej to VIP”. Reguła jest zapisana dwa razy:

```java
if (row >= 10) {
    return new VipTicket(title, base, row);
}
...
tickets.add(row >= 10
        ? new VipTicket(title, base, row)
        : new StandardTicket(title, base, row));
```

Klasy biletów są publiczne, choć klient potrzebuje tylko interfejsu `Ticket`. Zmiana progu VIP albo nowy rodzaj biletu (np. miejsce dla osoby na wózku) to zmiany u każdego klienta.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s04 0 1` (0 = start).

1. **Metody tworzące (`step1`).** W pakiecie `tickets` powstaje `Tickets` z metodami `standard(...)` i `vip(...)`, które zwracają typ `Ticket`. W `BoxOffice` każde `new` zastępuje wywołanie tych metod; importy klas konkretnych znikają.
   **Dlaczego:** klient przestaje zależeć od klas konkretnych. Reguła VIP zostaje na razie u klienta - jeden ruch naraz.
2. **Decyzja do fabryki (`step2`).** `standard` i `vip` zastępuje jedna metoda `Tickets.forSeat(title, base, row)` z warunkiem `row >= VIP_FROM_ROW` (Move Method). `BoxOffice.sell` woła `forSeat`, a `sellAll` woła `sell` zamiast powtarzać warunek.
   **Dlaczego:** reguła „który bilet dla którego rzędu” to wiedza o tworzeniu, więc należy do fabryki. Teraz istnieje w jednym miejscu.
3. **Ograniczenie widoczności (`step3`).** `StandardTicket` i `VipTicket` tracą `public` przy klasie i przy konstruktorze. Nic więcej się nie zmienia.
   **Dlaczego:** poza pakietem `tickets` nie da się już utworzyć ani zaimportować klas konkretnych. Gdyby gdzieś zostało `new VipTicket(...)`, kompilator by to wskazał - to inwentaryzacja klientów za darmo.

## Na co uważać

- Widoczność ograniczaj na końcu, gdy wszyscy klienci już przeszli. W bibliotece używanej przez innych potrzebny byłby okres przejściowy z `@Deprecated`.
- Nie zmieniaj przy okazji klas na rekordy: rekord zmienia `equals` (porównanie po wartości) i to osobny ruch z osobnym testem.
- Miejsca tworzenia niewidoczne dla kompilatora: refleksja, DI, ORM, deserializacja JSON wymagająca publicznego konstruktora.
- Fabryka, która z czasem udostępnia dowolne obiekty po nazwie, staje się lokalizatorem usług (Service Locator) i ukrywa zależności.
- Granica progu: rząd 9 to zwykłe miejsce, rząd 10 to już VIP.

## Testy

- `S04EquivalenceTest` - dla `start` i trzech kroków sprzedaje pierwszy rząd przez `sell` i całą listę przez `sellAll`: granica VIP (rzędy 9, 10, 12) i pierwsze miejsce VIP (rzędy 11, 1). Sprawdza oba miejsca tworzenia biletów.
- `S04SolutionTest` - refleksją sprawdza, że w kroku 3 `StandardTicket` i `VipTicket` nie są publiczne, a `Ticket` i `Tickets` są.

## Efekt

Publiczne są tylko `Ticket` i `Tickets`. Reguła VIP istnieje w jednym miejscu, a nowy rodzaj biletu to zmiana wyłącznie w pakiecie `tickets`, bez dotykania `BoxOffice` ani innych klientów.

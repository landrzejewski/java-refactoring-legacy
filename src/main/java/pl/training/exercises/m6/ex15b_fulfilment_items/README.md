# m6/ex15b – Planer realizacji koszyka z łańcuchami instanceof w każdej operacji

**Do sceny:** m6/s15b · **Slajdy:** 6.15 (Operacje zależne od rodzaju elementu · Odwiedzający · Odwiedzający a hierarchia `sealed` i `switch`)
**Technika:** zastąpienie łańcuchów `instanceof` hierarchią `sealed` i wyczerpującym `switch` (alternatywnie: Move Accumulation to Visitor)
**Kod:** `start/FulfilmentPlanner.java` · kontrakt (nie zmieniaj): `Fulfilment`, `CartEntry`, `EntryKind`, konstruktor `FulfilmentPlanner()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex15b_fulfilment_items.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Koszyk sklepu ma trzy rodzaje pozycji:

- `PhysicalProduct` – towar z magazynu;
- `DigitalDownload` – plik do pobrania, np. e-book;
- `ServiceBooking` – usługa, np. montaż telewizora u klienta albo konsultacja w salonie.

`FulfilmentPlanner` liczy wagę do wysyłki i wybiera kanał realizacji. Obie operacje zaczynają się od łańcucha `instanceof`. W kanale realizacji o wyniku decyduje kolejność sprawdzeń: usługa u klienta (`atCustomerAddress`) jest sprawdzana przed wszystkimi innymi i trafia do technika.

Sklep wprowadza subskrypcje (comiesięczna paczka kawy). Dziś trzeba dopisać gałąź w obu operacjach i liczyć na to, że nikt nie zapomni o jednej z nich.

## Zadanie

Zamknij hierarchię pozycji (`sealed`) i zastąp łańcuchy `instanceof` wyrażeniami `switch` bez gałęzi `default`, tak żeby nowy rodzaj pozycji był błędem kompilacji w każdej operacji, która go nie obsłuży.

Nie zmieniaj:

- kontraktu ani konstruktora `FulfilmentPlanner`;
- wyników, także dziwnych (opakowanie liczone przy zerowej ilości);
- metody `toItem`, czyli tłumaczenia formatu koszyka na obiekty pozycji.

## Kroki

Po każdym kroku uruchom testy.

1. **Przeczytaj `FulfilmentContractTest`.** Znajdź w start gałąź, od której zależy test `serviceAtCustomerAddressNeedsTechnician`.
   **Dlaczego:** w łańcuchu `instanceof` kolejność jest częścią reguły. W `switch` tę rolę przejmie strażnik `when`, więc trzeba wiedzieć, co przenieść.
2. **Zapieczętuj `CartItem`:** `sealed interface CartItem permits PhysicalProduct, DigitalDownload, ServiceBooking`.
   **Dlaczego:** to najmniejszy krok. Nic się nie zmienia w działaniu, a kompilator zna teraz pełną listę rodzajów.
3. **Przepisz `shippingWeight` na wyrażenie `switch` bez `default`.**
   **Dlaczego:** jedna operacja to jedno przeniesienie. Rzut `unknown cart item` znika, bo kompilator sprawdza kompletność.
4. **Przepisz `fulfilmentChannel`.** Usługa u klienta to `case ServiceBooking booking when booking.atCustomerAddress()`, umieszczony przed zwykłym `case ServiceBooking`.
   **Dlaczego:** kompilator nie przepuści ogólnego przypadku przed szczególnym (dominacja wzorców), ale nie zauważy, że strażnik w ogóle zniknął. Tego pilnuje test.

## Na co uważać

- **Zgubiony strażnik.** Jeden `case ServiceBooking booking -> "CALENDAR"` kompiluje się i wygląda kompletnie, ale montaż u klienta trafia do kalendarza. Łapie to test `serviceAtCustomerAddressNeedsTechnician`.
- **`default` w `switch`.** Odbiera kontrolę kompletności: subskrypcja trafiłaby po cichu do gałęzi domyślnej. Łapie to test struktury `sealedWithoutInstanceofAndDefault` (uruchamiany tylko dla `solution`).
- **Opakowanie przy zerowej ilości.** Start dolicza 50 g także dla `quantity == 0`. To może być błąd, ale jego poprawka to decyzja magazynu, osobny commit i osobny test. Łapie to test `zeroQuantityStillCountsPackaging`.
- **Java starsza niż 21.** Ten sam efekt da Odwiedzający: `accept` w pozycjach, `CartItemVisitor<R>` i jeden odwiedzający na operację. Kosztuje więcej klas i podwójne przekazanie.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- W `FulfilmentPlanner` nie ma `instanceof` ani `default`.
- Dodanie `Subscription` do `permits` daje błąd kompilacji w obu operacjach (sprawdź i cofnij).

## Rozwiązanie

Rozwiązanie jest w plikach `solution/CartItem.java` i `solution/FulfilmentPlanner.java`. Zwróć uwagę na dwie rzeczy:

- przypadek ze strażnikiem stoi przed ogólnym `case ServiceBooking`;
- `toItem` dalej używa `switch` po `EntryKind`, czyli po formacie wejścia. Formatu API się nie zmienia, a tłumaczenie z niego zostaje w jednym miejscu.

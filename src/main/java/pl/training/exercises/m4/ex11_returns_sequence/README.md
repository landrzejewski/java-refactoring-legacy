# m4/ex11 – Dział zwrotów: `processReturn` uporządkowane w sześciu krokach

**Do sceny:** m4/s11 · **Slajdy:** 4 (bez numeru) – Kolejność stosowania podstawowych technik
**Technika:** sekwencja technik części 4: test charakteryzujący → nazwy i stałe → wyodrębnienie → wklejenie → przeniesienie i wyodrębnienie klasy → hermetyzacja
**Kod:** `start/ReturnsService.java`, `start/OrderLine.java` · kontrakt (nie zmieniaj): `ReturnsDesk`, `RefundGateway`, `Mailer`, konstruktor `ReturnsService(RefundGateway, Mailer)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m4.ex11_returns_sequence.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`processReturn(oid, s, q, r, d)` obsługuje zwrot pozycji zamówienia:

- sprawdza pozycję, liczbę sztuk i termin 14 dni (reklamacja `"WADA"` jest bez terminu);
- liczy kwotę z opłatą 9,99 zł za odesłanie (bez opłaty przy reklamacji);
- zwraca pieniądze przez bramkę i zapisuje zwrot;
- odkłada towar na stan (wadliwy nie wraca);
- wysyła mail i nadaje numer.

`OrderLine` ma pola dostępne dla całego pakietu. `"WADA"` występuje trzy razy.

Prawnik zapowiada wydłużenie terminu do 30 dni dla zakupów online, a magazyn chce osobnej ścieżki dla towaru uszkodzonego w transporcie. Dziś obie zmiany trafiają w środek jednej metody.

## Zadanie

Uporządkuj `processReturn`, przechodząc po kolei przez sześć kroków ze slajdu. Po każdym kroku `StartTest` ma być zielony. Zachowaj kolejność skutków i komunikaty.

## Kroki

1. **Testy charakteryzujące.** Przeczytaj `ReturnsCharacterizationTest`. Dopisz brakujący przypadek, który uważasz za ryzykowny, np. zwrot dwóch sztuk z opłatą albo kwotę poniżej opłaty.
   **Dlaczego:** testy są siatką asekuracyjną dla pięciu następnych kroków.
2. **Nazwy i stałe.** ⇧F6: `oid`, `s`, `q`, `r`, `d`, `l`, `a`, `seq`. ⌥⌘C: okres zwrotu, opłata za odesłanie, powód `"WADA"`.
   **Dlaczego:** trzy `"WADA"` to jedna decyzja i jedno miejsce (4.10).
3. **Wyodrębnienie.** Szukanie pozycji z walidacją, kwota zwrotu, odłożenie na stan.
   **Dlaczego:** `processReturn` ma czytać się jak lista etapów. Kolejność skutków (bramka → zapis → stan → mail → numer) zostaje.
4. **Wklejenie.** Zmienne, które po kroku 3 nic nie dodają albo blokują przeniesienie (np. lokalna kopia pola).
   **Dlaczego:** krok przygotowuje przeniesienie reguł do `OrderLine`.
5. **Przeniesienie.** Reguły używające tylko danych pozycji (ile można zwrócić, czy w terminie, wartość zwracanej części, zapis zwrotu) idą do `OrderLine`. Powód zwrotu może dostać własną klasę.
   **Dlaczego:** Information Expert (4.5). Termin 30 dni to potem zmiana w jednym miejscu.
6. **Hermetyzacja.** Pola `OrderLine` prywatne, licznik zwróconych zmienia tylko `registerReturn`.
   **Dlaczego:** pozycja pilnuje, żeby nie zwrócić więcej, niż kupiono.

## Na co uważać

- **Zaprzeczenie przy porządkowaniu terminu.** `!deliveredAt.plusDays(14).isAfter(today)` to „termin minął”. Przepisanie na `isWithinReturnPeriod` jako `!...isBefore(today)` przesuwa granicę o dzień. Łapie to `returnPeriodBoundary` (sprawdzone na kopii rozwiązania).
- **Kolejność skutków.** Zapis zwrotu albo odłożenie na stan przed bramką sprawia, że odmowa zostawia ślad. Łapie to `declinedRefundChangesNothing`.
- **Trzy `"WADA"` mają zostać jedną decyzją.** Nie rozdzielaj ich na różne stałe: to ta sama reguła (reklamacja) w trzech skutkach.

## Gotowe, gdy

- `StartTest` jest zielony po każdym z sześciu kroków (najlepiej sześć commitów).
- `processReturn` ma kilkanaście linii i nie zawiera literałów poza komunikatami.
- `OrderLine` nie ma pól dostępnych z zewnątrz.

## Rozwiązanie

`solution/`. `ReturnsService` koordynuje, `OrderLine` zna swoje reguły, a `ReturnReason` tłumaczy tekst `"WADA"` w jednym miejscu. Javadoc klasy wymienia kolejność skutków, której nie wolno było zmienić.

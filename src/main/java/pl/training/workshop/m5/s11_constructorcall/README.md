# Moduł 5, scena s11. Konstruktor wołający metodę nadpisywalną

**Technika:** prolog konstruktora (Java 25, JEP 513) jako naprawa lokalna, Replace Field with Query jako naprawa strukturalna · **Slajd:** 5. Wywołania metod nadpisywanych w konstruktorze
**Kod:** `start/Ticket.java`, `start/VipTicket.java` · **Test:** `scripts/warsztat.sh test m5/s11` (albo ⌃R w IntelliJ na `S11SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s11”

## Teoria

Obiekt podklasy powstaje w ustalonej kolejności: najpierw konstruktor klasy bazowej, potem inicjalizatory pól i treść konstruktora podklasy. Wiązanie dynamiczne działa od początku, więc metoda nadpisana, wywołana w konstruktorze bazy, wykona się w wersji podklasy, zanim pola podklasy dostaną wartości. Widzi obiekt zbudowany w połowie.

Taki błąd pojawia się zwykle po Extract Superclass albo Pull Up: ktoś przenosi do bazy kod, który "dla wygody" woła metodę w konstruktorze. Kompilator ostrzega przed tym tylko z opcją `javac -Xlint:this-escape`, domyślnie wyłączoną.

Reguła: konstruktor tylko przypisuje pola i woła wyłącznie metody prywatne, statyczne albo `final`. Wartości zależne od podklasy liczymy przy pierwszym użyciu, przekazujemy parametrem albo wyliczamy w fabryce po `new`. Java 25 pozwala przypisać pola podklasy przed `super(...)`, ale to naprawa lokalna, o której musi pamiętać każda podklasa.

## Sytuacja

Konstruktor `Ticket` zapamiętuje etykietę:

```java
public Ticket(String seat) {
    this.seat = seat;
    this.label = describe();       // javac -Xlint:this-escape ostrzega
}
```

`VipTicket` nadpisuje `describe()` i używa pola `lounge`, które w tej chwili jest jeszcze `null`. `new VipTicket("K12", "Salonik A").label()` zwraca `"Miejsce K12 (VIP: null)"`, i to na zawsze, bo wynik leży w polu `final`.

Żeby zobaczyć ostrzeżenie, skompiluj klasy sceny z opcją `-Xlint:this-escape` (w IntelliJ: Settings > Build, Execution, Deployment > Compiler > Java Compiler > Additional command line parameters). Domyślny build projektu go nie pokazuje.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s11 0 1` (0 = start).

1. **Szybka naprawa: prolog konstruktora (`step1`).** W `VipTicket` przypisanie `this.lounge = lounge` stoi przed `super(seat)`. `Ticket` się nie zmienia.
   **Dlaczego:** pole ma wartość, zanim baza zawoła `describe()`, więc etykieta zawiera salonik. Naprawa jest krucha: każda następna podklasa musi pamiętać o kolejności, a baza nadal woła metodę nadpisywalną.
2. **Konstruktor bez wywołań nadpisywalnych (`step2`).** `Ticket` traci pole `label`, a `label()` woła `describe()` na żądanie. `VipTicket` wraca do zwykłej kolejności: najpierw `super(seat)`, potem pole.
   **Dlaczego:** etykieta jest liczona, gdy obiekt jest w pełni zbudowany, więc poprawność nie zależy od kolejności inicjalizacji. Ostrzeżenie `this-escape` znika.

## Na co uważać

- Zachowanie świadomie się zmienia: etykieta VIP zawiera salonik.
- Koszt kroku 2: etykieta liczona przy każdym wywołaniu zamiast raz. Przy kosztownym `describe()` lepsza byłaby fabryka albo parametr konstruktora.
- Pole z inicjalizatorem (`private final String lounge = ...`) też jest przypisywane po `super(...)`. Wyjątkiem są stałe kompilacji, które "przypadkiem" działają.
- Podklasa nie może przypisać odziedziczonego pola `final`. Trzeba je przekazać przez konstruktor bazy.

## Testy

- `S11EquivalenceTest` - zwykły bilet (bez podklasy) ma tę samą etykietę w każdym wariancie.
- `S11SolutionTest` - `startSubclassSeesUninitializedField` dokumentuje `"VIP: null"` w start i zrobi się czerwony, gdy naprawisz start na żywo; pozostałe sprawdzają poprawną etykietę po naprawie lokalnej (krok 1) i strukturalnej (krok 2).

## Efekt

Konstruktor bazy tylko przypisuje pola. Wszystko, co może być nadpisane, wykonuje się po zakończeniu konstrukcji, więc nowa podklasa nie musi znać kolejności inicjalizacji.

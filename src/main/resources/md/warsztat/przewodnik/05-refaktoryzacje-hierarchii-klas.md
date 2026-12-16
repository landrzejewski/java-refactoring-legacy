# Moduł 5. Refaktoryzacje hierarchii klas - warsztat CineLegacy: przewodnik prowadzącego

Szesnaście małych scen w domenie kina CineLegacy pokazuje każdy ruch z modułu 5: Pull Up / Push Down, Extract Superclass / Subclass / Interface, Collapse Hierarchy, kompozycję zamiast dziedziczenia, a także semantykę Javy, która sprawia, że te ruchy bywają niebezpieczne (przeciążenia, ukrywanie pól, konstruktory, bridge methods, `sealed`, zgodność binarna, serializacja, proxy). Każda scena ma pakiet `start` (na nim pracujesz na żywo), kompletne snapshoty `stepN` i testy, które po każdym kroku mają być zielone.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh list m5              # sceny i kroki modułu 5
scripts/warsztat.sh test m5/s01          # testy jednej sceny (albo całego modułu: m5)
scripts/warsztat.sh diff m5/s01 0 1      # co zmienia krok 1 względem start
scripts/warsztat.sh diff m5/s01 0 1 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh jump m5/s01 2        # nie zdążyłeś? start = snapshot step2
scripts/warsztat.sh next m5/s01          # następny krok do start + podsumowanie zmian
scripts/warsztat.sh next                 # kolejny krok tej samej sceny (scena zapamiętana)
scripts/warsztat.sh prev                 # krok wstecz
scripts/warsztat.sh status               # który krok jest teraz w start
scripts/warsztat.sh reset m5/s01         # przywraca start z repozytorium
```

- Zasada: **jeden krok - jeden test - jedno zdanie komentarza**. Po każdym ruchu w IDE uruchamiasz test sceny, zanim cokolwiek powiesz.
- **Krok po kroku bez numerów:** `scripts/warsztat.sh next` wstawia do `start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `start`. Skrypt pamięta ostatnią scenę, więc po pierwszym `next m5/sNN` wystarczy samo `next`. Ręczne zmiany w `start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- Test `SNNEquivalenceTest` sprawdza, że start i wszystkie kroki zachowują się tak samo. `SNNSolutionTest` pokazuje to, czego równoważność nie widzi: typ deklarujący członka, klasę runtime, pułapkę semantyki, zgodność binarną.
- Sceny o pułapkach (s08-s11, s13) mają w `SNNSolutionTest` testy o nazwie `start...`, które **dokumentują pułapkę w start**. Gdy naprawisz start na żywo, te testy zrobią się czerwone - to jest dowód, że pułapka zniknęła. Powiedz to sali przed pierwszym krokiem. `reset` przywraca stan wyjściowy.
- Pozostałe testy strukturalne sprawdzają snapshoty `stepN`, więc praca na `start` ich nie psuje.
- Scena s11 celowo kompiluje się z ostrzeżeniem `[this-escape]` w `start` i `step1` - pokaż je w oknie Build.

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Pakiet | Czas |
| --- | --- | --- | --- | --- |
| s01 | 5.1. Przeniesienie metody w górę (Pull Up Method) | 3 | `m5.s01_pullupmethod` | ~12 min |
| s02 | 5.1. Przeniesienie pola w górę (Pull Up Field) | 3 | `m5.s02_pullupfield` | ~10 min |
| s03 | 5.2. Przeniesienie w dół (Push Down Method / Field) | 3 | `m5.s03_pushdown` | ~12 min |
| s04 | 5.3. Wyodrębnienie klasy bazowej (Extract Superclass) | 3 | `m5.s04_extractsuperclass` | ~15 min |
| s05 | 5.4. Wyodrębnienie podklasy (Extract Subclass) | 4 | `m5.s05_extractsubclass` | ~15 min |
| s06 | 5.5. Wyodrębnienie interfejsu (Extract Interface) | 3 | `m5.s06_extractinterface` | ~12 min |
| s07 | 5.6. Spłaszczenie hierarchii (Collapse Hierarchy) | 3 | `m5.s07_collapsehierarchy` | ~8 min |
| s08 | 5.7. Kompozycja zamiast dziedziczenia (Replace Inheritance with Composition) | 2 | `m5.s08_composition` | ~12 min |
| s09 | 5. Pułapki języka: kto wybiera metodę i kiedy | 2 | `m5.s09_overloading` | ~10 min |
| s10 | 5. Pułapki języka: kto wybiera metodę i kiedy | 2 | `m5.s10_fieldhiding` | ~8 min |
| s11 | 5. Pułapki języka: konstruktor i zamknięta hierarchia | 2 | `m5.s11_constructorcall` | ~8 min |
| s12 | 5. Pułapki języka: konstruktor i zamknięta hierarchia | 2 | `m5.s12_bridgemethods` | ~10 min |
| s13 | 5. Pułapki języka: konstruktor i zamknięta hierarchia | 3 | `m5.s13_sealed` | ~12 min |
| s14 | 5. Dziedziczenie to obietnica, a nie sposób na wspólny kod; 5.7. Kompozycja: co się przy tym zmienia | 2 | `m5.s14_reuse` | ~10 min |
| s15 | 5. Hierarchia bywa formatem danych i publicznym API | 4 | `m5.s15_compatibility` | ~15 min |
| s16 | 5. Hierarchia bywa formatem danych i publicznym API | 3 | `m5.s16_serializationproxy` | ~12 min |

## Scena s01. Pull Up Method - najpierw ujednolicić ciała

**Temat ze slajdów:** 5.1. Przeniesienie metody w górę (Pull Up Method)
**Pakiet:** `pl.training.workshop.m5.s01_pullupmethod` · **Test:** `scripts/warsztat.sh test m5/s01`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Trzy podklasy `Ticket` mają własne `label()`, różne tekstem, a robiące to samo. Najpierw ujednolicamy ciała, potem wciągamy do bazy abstrakcyjne `price()` jako punkt rozszerzenia, a na końcu jedno finalne `label()`.

**Zasada:** Pull Up Method przenosi metodę na najniższy poziom hierarchii, na którym jest prawdziwa dla wszystkich potomków. Porównujemy kontrakty, a nie tekst: identyczne ciało nie gwarantuje tego samego zachowania, a różny tekst może kodować ten sam kontrakt.

**Efekt:** Podklasy zawierają tylko regułę ceny, a `BoxOffice` pracuje na typie bazowym. Kosztem jest `final` na `label()`: bilet z innym formatem etykiety będzie wymagał świadomej zmiany kontraktu bazy.

### Co widzimy

Trzy bilety (`StandardTicket`, `StudentTicket`, `VipTicket`) mają wspólną nadklasę `Ticket`, ale każdy deklaruje własne `label()`. Ciała różnią się tekstem, a robią to samo:

```java
return title() + ": " + price();                                  // StandardTicket
return String.format("%s: %s", title(), price());                 // StudentTicket
return new StringBuilder(title()).append(": ").append(price()).toString(); // VipTicket
```

IntelliJ nie zaproponuje Pull Up dla metod, które nie są identyczne. Do tego `label()` woła `price()`, którego baza nie zna. Klient `BoxOffice` musi znać konkretne klasy.

### Krok 1: Ujednolicenie ciał metod

**Zmiany:**

1. W klasie `StudentTicket` ciało metody `label()` z `String.format("%s: %s", ...)` zastępujemy sklejaniem operatorem `+`, dokładnie takim jak w `StandardTicket`.
2. W klasie `VipTicket` tak samo znika `StringBuilder`, a `label()` dostaje to samo ciało.
3. `StandardTicket`, `Ticket` i `BoxOffice` zostają bez zmian. IDE nie ma na ten ruch automatu: ciało kopiujemy ręcznie i sprawdzamy, że wynik jest ten sam. Tak jest, bo `%s`, `append` i operator `+` zamieniają `Money` na tekst przez `toString()`.

**Przed (`StudentTicket.java`):**

```java
public String label() {
    return String.format("%s: %s", title(), price());
}
```

**Przed (`VipTicket.java`):**

```java
public String label() {
    return new StringBuilder(title()).append(": ").append(price()).toString();
}
```

**Po (`StudentTicket.java` i `VipTicket.java` - to samo ciało):**

```java
public String label() {
    return title() + ": " + price();
}
```

**Uruchom:** `scripts/warsztat.sh test m5/s01` - 15 testów zielonych.
**Co powiedzieć:** Pull Up wymaga identycznego ciała, więc najpierw robimy z trzech wersji jedną. To osobny, bezpieczny krok, a test pilnuje, że format się nie zmienił.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s01 0 1`

### Krok 2: Pull Up price() jako metoda abstrakcyjna

**Zmiany:**

1. Do klasy `Ticket` dodajemy deklarację `public abstract Money price()` (Pull Members Up na `price()` w `StandardTicket` z opcją **Make abstract**; menu Refactor This ⌃T). Baza obiecuje teraz cenę, ale jej nie liczy.
2. W `StandardTicket`, `StudentTicket` i `VipTicket` metoda `price()` dostaje adnotację `@Override`, bo nadpisuje metodę z bazy. Jeśli IntelliJ jej nie doda, zrób to przez ⌥⏎. Ciała, czyli reguły ceny, się nie zmieniają.
3. Metoda `label()` zostaje jeszcze w podklasach, a `BoxOffice` się nie zmienia.

**Przed (`Ticket.java`):**

```java
public abstract class Ticket {
    private final String title;
    private final Money basePrice;

    protected Ticket(String title, Money basePrice) {
        this.title = Objects.requireNonNull(title, "title");
        this.basePrice = Objects.requireNonNull(basePrice, "basePrice");
    }

    public String title() {
        return title;
    }

    public Money basePrice() {
        return basePrice;
    }
}
```

**Przed (`StandardTicket.java`):**

```java
public Money price() {
    return basePrice();
}
```

**Po (`Ticket.java`):**

```java
public abstract class Ticket {
    private final String title;
    private final Money basePrice;

    protected Ticket(String title, Money basePrice) {
        this.title = Objects.requireNonNull(title, "title");
        this.basePrice = Objects.requireNonNull(basePrice, "basePrice");
    }

    public String title() {
        return title;
    }

    public Money basePrice() {
        return basePrice;
    }

    public abstract Money price();
}
```

**Po (`StandardTicket.java`):**

```java
@Override
public Money price() {
    return basePrice();
}
```

(w `StudentTicket` i `VipTicket` zmiana jest taka sama: dochodzi tylko `@Override` nad `price()`)

**Uruchom:** test zielony.
**Co powiedzieć:** ciała `price()` są różne, więc do bazy idzie tylko deklaracja. To punkt rozszerzenia, dzięki któremu wspólne `label()` będzie mogło zamieszkać w bazie.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s01 1 2`

### Krok 3: Pull Up label() i klient na typie bazowym

**Zmiany:**

1. Metodę `label()` przenosimy z `StandardTicket` do `Ticket` (Pull Members Up). IntelliJ wykryje identyczne metody w `StudentTicket` i `VipTicket` i zaproponuje ich usunięcie - zgódź się.
2. W `Ticket` dopisujemy do `label()` słowo `final`, żeby żadna podklasa nie mogła zmienić formatu etykiety.
3. W `BoxOffice` wyrażenie `switch` zwraca teraz obiekt typu `Ticket`, a nie gotowy tekst. Wynik trafia do zmiennej `ticket` (Extract Variable, ⌥⌘V), a `label()` wołamy raz, na typie bazowym.

**Przed (`Ticket.java`):**

```java
public abstract Money price();
```

**Przed (`StandardTicket.java`):**

```java
public final class StandardTicket extends Ticket {
    public StandardTicket(String title, Money basePrice) {
        super(title, basePrice);
    }

    @Override
    public Money price() {
        return basePrice();
    }

    public String label() {
        return title() + ": " + price();
    }
}
```

**Przed (`BoxOffice.java`):**

```java
public String label(String kind, String title, Money basePrice) {
    return switch (kind) {
        case "STUDENT" -> new StudentTicket(title, basePrice).label();
        case "VIP" -> new VipTicket(title, basePrice).label();
        default -> new StandardTicket(title, basePrice).label();
    };
}
```

**Po (`Ticket.java`):**

```java
public abstract Money price();

public final String label() {
    return title() + ": " + price();
}
```

**Po (`StandardTicket.java`):**

```java
public final class StandardTicket extends Ticket {
    public StandardTicket(String title, Money basePrice) {
        super(title, basePrice);
    }

    @Override
    public Money price() {
        return basePrice();
    }
}
```

**Po (`BoxOffice.java`):**

```java
public String label(String kind, String title, Money basePrice) {
    Ticket ticket = switch (kind) {
        case "STUDENT" -> new StudentTicket(title, basePrice);
        case "VIP" -> new VipTicket(title, basePrice);
        default -> new StandardTicket(title, basePrice);
    };
    return ticket.label();
}
```

(`StudentTicket` i `VipTicket` tak samo tracą metodę `label()` i zachowują tylko konstruktor i `price()`)

**Uruchom:** test zielony. `S01SolutionTest` sprawdza, że `label()` jest zadeklarowane tylko w `Ticket` i jest `final`.
**Co powiedzieć:** metoda trafiła na najniższy poziom, na którym jest prawdziwa dla wszystkich potomków. `final` chroni przed przypadkowym nadpisaniem przez podklasę spoza repozytorium, która miała własne `label()` - jej kompilacja się wywróci, zamiast po cichu zmienić zachowanie.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m5/s01 2 3`

### Rozwiązanie i uzasadnienie

`step3/Ticket` ma abstrakcyjne `price()` i finalne `label()`. Podklasy zawierają tylko to, co naprawdę różne: regułę ceny. Klient tworzy konkretny bilet w jednym miejscu, a dalej pracuje na typie bazowym.

### Pułapki

- Pull Up metody o tej samej sygnaturze, ale innym kontrakcie (np. `label()` jednej podklasy dodaje walutę). Tekst to nie kontrakt.
- Metoda wciągnięta do bazy, która korzysta z pola dostępnego tylko w jednej podklasie - IDE zaproponuje wtedy `protected` pole albo getter "na zapas".
- Zewnętrzna podklasa z metodą o tej samej nazwie staje się nieplanowanym override. `final` zamienia to w błąd kompilacji.
- Refleksja: `StudentTicket.class.getDeclaredMethod("label")` przestaje działać po Pull Up (scena s15).

### Pytanie do sali

Czy `label()` powinno być `final`, jeśli za rok pojawi się bilet z etykietą w innym formacie? Co wtedy zrobicie?

## Scena s02. Pull Up Field - to samo znaczenie, typ i cykl życia

**Temat ze slajdów:** 5.1. Przeniesienie pola w górę (Pull Up Field)
**Pakiet:** `pl.training.workshop.m5.s02_pullupfield` · **Test:** `scripts/warsztat.sh test m5/s02`
**Czas:** ~10 min

### W skrócie

**Co robimy:** Każdy bilet trzyma miejsce na sali po swojemu: inna nazwa pola, setter zamiast konstruktora, normalizacja w VIP. Wyrównujemy nazwę i cykl życia pól, a dopiero potem przenosimy jedno pole `seat` do `Ticket`.

**Zasada:** Pull Up Field łączy pola tylko wtedy, gdy mają to samo znaczenie, typ, cykl życia, walidację i moment inicjalizacji. Pole w bazie jest `private` i ustawiane przez `super(...)`, a nie surowe `protected`. Ten sam typ i podobna nazwa to za mało - dlatego `studentId` zostaje.

**Efekt:** Stan miejsca ma jedno źródło, a normalizacja VIP została w podklasie, która przekazuje bazie gotową wartość. Znika setter, więc miejsce biletu normalnego jest teraz niemutowalne.

### Co widzimy

Każdy bilet przechowuje miejsce na sali, ale każdy po swojemu: `StandardTicket` ma mutowalne `seat` ustawiane setterem, `StudentTicket` ma `seatCode`, a `VipTicket` normalizuje wartość do wielkich liter. `studentId` to zupełnie inne pojęcie.

```java
StandardTicket ticket = new StandardTicket();   // klient w BoxOffice
ticket.setSeat(seat);
```

### Krok 1: Rename seatCode na seat

**Zmiany:**

1. W klasie `StudentTicket` pole `seatCode` dostaje nazwę `seat` (Rename, ⇧F6). IntelliJ zapyta o parametr konstruktora i akcesor - zaznacz oba.
2. Akcesor `seatCode()` nazywa się teraz `seat()`, tak samo jak w dwóch pozostałych biletach (Rename, ⇧F6). Metoda `describe()` czyta pole pod nową nazwą.
3. Pole `studentId` zostaje bez zmian, bo oznacza numer legitymacji, a nie miejsce na sali.

**Przed (`StudentTicket.java`):**

```java
public final class StudentTicket extends Ticket {
    private final String seatCode;
    private final String studentId;

    public StudentTicket(String seatCode, String studentId) {
        this.seatCode = seatCode;
        this.studentId = studentId;
    }

    public String seatCode() {
        return seatCode;
    }

    @Override
    public String describe() {
        return "STUDENT " + seatCode + " (legitymacja " + studentId + ")";
    }
}
```

**Po (`StudentTicket.java`):**

```java
public final class StudentTicket extends Ticket {
    private final String seat;
    private final String studentId;

    public StudentTicket(String seat, String studentId) {
        this.seat = seat;
        this.studentId = studentId;
    }

    public String seat() {
        return seat;
    }

    @Override
    public String describe() {
        return "STUDENT " + seat + " (legitymacja " + studentId + ")";
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m5/s02` - 15 testów zielonych.
**Co powiedzieć:** to samo znaczenie musi mieć tę samą nazwę, inaczej IDE nie połączy pól. Rename jest bezpieczny, bo nikt spoza klasy nie używał `seatCode()`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s02 0 1`

### Krok 2: Ujednolicenie cyklu życia (konstruktor zamiast settera)

**Zmiany:**

1. W klasie `StandardTicket` dodajemy konstruktor `StandardTicket(String seat)`, a pole `seat` oznaczamy jako `final`. Robimy to ręcznie, bo Introduce Parameter (⌥⌘P) nie pomoże przy setterze.
2. Usuwamy metodę `setSeat(...)` (Safe Delete, ⌘⌦). IDE pokaże jej jedyne użycie: w `BoxOffice`.
3. W `BoxOffice` blok z trzema instrukcjami (utwórz, ustaw miejsce, opisz) zastępujemy jednym wywołaniem `new StandardTicket(seat).describe()`.

**Przed (`StandardTicket.java`):**

```java
public final class StandardTicket extends Ticket {
    private String seat;

    public void setSeat(String seat) {
        this.seat = seat;
    }

    public String seat() {
        return seat;
    }

    @Override
    public String describe() {
        return "NORMAL " + seat;
    }
}
```

**Przed (`BoxOffice.java`):**

```java
public String describe(String kind, String seat, String studentId) {
    return switch (kind) {
        case "STUDENT" -> new StudentTicket(seat, studentId).describe();
        case "VIP" -> new VipTicket(seat).describe();
        default -> {
            StandardTicket ticket = new StandardTicket();
            ticket.setSeat(seat);
            yield ticket.describe();
        }
    };
}
```

**Po (`StandardTicket.java`):**

```java
public final class StandardTicket extends Ticket {
    private final String seat;

    public StandardTicket(String seat) {
        this.seat = seat;
    }

    public String seat() {
        return seat;
    }

    @Override
    public String describe() {
        return "NORMAL " + seat;
    }
}
```

**Po (`BoxOffice.java`):**

```java
public String describe(String kind, String seat, String studentId) {
    return switch (kind) {
        case "STUDENT" -> new StudentTicket(seat, studentId).describe();
        case "VIP" -> new VipTicket(seat).describe();
        default -> new StandardTicket(seat).describe();
    };
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** pole mutowalne i pole final to dwa różne cykle życia. Gdybyśmy wciągnęli je do bazy teraz, jeden z biletów zmieniłby semantykę. Dopiero po tym kroku trzy pola mają ten sam typ, znaczenie, walidację i moment inicjalizacji.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s02 1 2`

### Krok 3: Pull Up Field seat i akcesora seat()

**Zmiany:**

1. Pole `seat` i akcesor `seat()` przenosimy ze `StandardTicket` do `Ticket` (Pull Members Up). IntelliJ usunie ich duplikaty ze `StudentTicket` i `VipTicket`.
2. W `Ticket` dodajemy konstruktor `protected Ticket(String seat)` (Generate > Constructor, ⌘N), a pole zostawiamy jako `private final`.
3. Konstruktory podklas zamiast przypisywać pole wołają `super(seat)`. `VipTicket` woła `super(seat.toUpperCase(Locale.ROOT))`, więc normalizacja do wielkich liter zostaje w podklasie.
4. Metody `describe()` czytają miejsce przez odziedziczony akcesor `seat()`, bo prywatnego pola bazy nie widzą. Pole `studentId` zostaje w `StudentTicket`.

**Przed (`Ticket.java`):**

```java
public abstract class Ticket {
    public abstract String describe();
}
```

**Przed (`StandardTicket.java`):**

```java
public final class StandardTicket extends Ticket {
    private final String seat;

    public StandardTicket(String seat) {
        this.seat = seat;
    }

    public String seat() {
        return seat;
    }

    @Override
    public String describe() {
        return "NORMAL " + seat;
    }
}
```

**Przed (`StudentTicket.java`):**

```java
public final class StudentTicket extends Ticket {
    private final String seat;
    private final String studentId;

    public StudentTicket(String seat, String studentId) {
        this.seat = seat;
        this.studentId = studentId;
    }

    public String seat() {
        return seat;
    }

    @Override
    public String describe() {
        return "STUDENT " + seat + " (legitymacja " + studentId + ")";
    }
}
```

**Przed (`VipTicket.java`):**

```java
public final class VipTicket extends Ticket {
    private final String seat;

    public VipTicket(String seat) {
        this.seat = seat.toUpperCase(Locale.ROOT);
    }

    public String seat() {
        return seat;
    }

    @Override
    public String describe() {
        return "VIP " + seat;
    }
}
```

**Po (`Ticket.java`):**

```java
public abstract class Ticket {
    private final String seat;

    protected Ticket(String seat) {
        this.seat = seat;
    }

    public String seat() {
        return seat;
    }

    public abstract String describe();
}
```

**Po (`StandardTicket.java`):**

```java
public final class StandardTicket extends Ticket {
    public StandardTicket(String seat) {
        super(seat);
    }

    @Override
    public String describe() {
        return "NORMAL " + seat();
    }
}
```

**Po (`StudentTicket.java`):**

```java
public final class StudentTicket extends Ticket {
    private final String studentId;

    public StudentTicket(String seat, String studentId) {
        super(seat);
        this.studentId = studentId;
    }

    @Override
    public String describe() {
        return "STUDENT " + seat() + " (legitymacja " + studentId + ")";
    }
}
```

**Po (`VipTicket.java`):**

```java
public final class VipTicket extends Ticket {
    public VipTicket(String seat) {
        super(seat.toUpperCase(Locale.ROOT));
    }

    @Override
    public String describe() {
        return "VIP " + seat();
    }
}
```

**Uruchom:** test zielony. `S02SolutionTest` sprawdza, że pole jest `private final` w `Ticket`, a `studentId` zostało w `StudentTicket`.
**Co powiedzieć:** pole w bazie jest prywatne i ustawiane przez `super(...)`, nie `protected`. Reguła normalizacji VIP została w podklasie - baza dostaje już gotową wartość.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m5/s02 2 3`

### Rozwiązanie i uzasadnienie

Jedno źródło stanu miejsca, bez surowego `protected`. Pola o innym znaczeniu (`studentId`) nie są przenoszone tylko dlatego, że mają ten sam typ.

### Pułapki

- IntelliJ domyślnie proponuje `protected` dla pola przeniesionego w górę. Zmień na `private` + akcesor.
- Pola `static` o tej samej nazwie po Pull Up scalają dwa niezależne stany (np. liczniki numerów biletów).
- Refleksja i haki serializacji zobaczą inny typ deklarujący pola (scena s16).
- Pole wciągnięte w górę, choć w bazie i podklasie zostawiono deklaracje, to dwa sloty (scena s10).

### Pytanie do sali

Gdyby `VipTicket` normalizował miejsce w getterze, a nie w konstruktorze, czy Pull Up Field nadal byłby bezpieczny?

## Scena s03. Push Down Method/Field i asymetria przesunięć

**Temat ze slajdów:** 5.2. Przeniesienie w dół (Push Down Method / Field)
**Pakiet:** `pl.training.workshop.m5.s03_pushdown` · **Test:** `scripts/warsztat.sh test m5/s03`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `Ticket` obiecuje `upgradeToVip()` wszystkim biletom, a bilet studencki odmawia wyjątkiem. Przestawiamy klientów na podtyp, przenosimy zachowanie za hak `surcharge()`, a na końcu spychamy pole i operację VIP do `StandardTicket`.

**Zasada:** Push Down zawęża zbyt szeroki kontrakt bazy do gałęzi, która naprawdę potrzebuje członka. Sygnały to `UnsupportedOperationException`, flagi bez znaczenia i wywołania po `instanceof`. Kolejność: klienci, potem zachowanie korzystające z pola, na końcu pole.

**Efekt:** Baza obiecuje tylko to, co prawdziwe dla wszystkich biletów, a `StudentTicket` nie musi niczego odmawiać. W bibliotece to zmiana łamiąca: stare binaria wołające `Ticket.upgradeToVip` dostaną `NoSuchMethodError`, bo Pull Up i Push Down nie są symetryczne.

### Co widzimy

`Ticket` obiecuje `upgradeToVip()` wszystkim biletom, ale bilet studencki odrzuca dopłatę wyjątkiem. Klient sprawdza `instanceof`, zanim wywoła metodę. Klasyczne sygnały zbyt szerokiego kontraktu.

```java
@Override
public void upgradeToVip() {
    throw new UnsupportedOperationException("bilet ulgowy nie ma dopłaty VIP");
}
```

### Krok 1: Klienci na podtyp

**Zmiany:**

1. W metodzie `BoxOffice.sell(...)` rozdzielamy obsługę biletów: dla "STUDENT" od razu zwracamy `new StudentTicket(basePrice).price()`.
2. Dla biletu normalnego deklarujemy zmienną typu `StandardTicket`, a nie `Ticket`, więc `upgradeToVip()` wołamy już na podtypie.
3. Znika sprawdzenie `ticket instanceof StandardTicket`, bo typ zmiennej mówi to samo. Zmianę robimy ręcznie; klasy biletów zostają bez zmian.

**Przed (`BoxOffice.java`):**

```java
public Money sell(String kind, Money basePrice, boolean vip) {
    Ticket ticket = "STUDENT".equals(kind)
            ? new StudentTicket(basePrice)
            : new StandardTicket(basePrice);
    if (vip && ticket instanceof StandardTicket) {
        ticket.upgradeToVip();
    }
    return ticket.price();
}
```

**Po (`BoxOffice.java`):**

```java
public Money sell(String kind, Money basePrice, boolean vip) {
    if ("STUDENT".equals(kind)) {
        return new StudentTicket(basePrice).price();
    }
    StandardTicket ticket = new StandardTicket(basePrice);
    if (vip) {
        ticket.upgradeToVip();
    }
    return ticket.price();
}
```

**Uruchom:** `scripts/warsztat.sh test m5/s03` - 19 testów zielonych.
**Co powiedzieć:** zanim przesuniemy metodę w dół, nikt nie może jej wołać przez typ bazowy. Find Usages ⌥F7 na `Ticket.upgradeToVip` ma pokazać tylko wywołania na `StandardTicket`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s03 0 1`

### Krok 2: Najpierw zachowanie - hak surcharge()

**Zmiany:**

1. W `Ticket.price()` wydzielamy dopłatę do metody `protected Money surcharge()` (Extract Method, ⌥⌘M). W bazie zwraca ona `Money.ZERO`, czyli brak dopłaty.
2. `StandardTicket` nadpisuje `surcharge()` (Generate > Override Methods, ⌘N): po podniesieniu do VIP zwraca 10.00, w przeciwnym razie zero.
3. Pole `vipUpgraded` oraz metody `upgradeToVip()` i `isVipUpgraded()` są jeszcze w `Ticket`, ale `price()` już z nich nie korzysta.

**Przed (`Ticket.java`):**

```java
public Money price() {
    Money price = basePrice.minus(basePrice.percent(discountPercent()));
    return isVipUpgraded() ? price.plus(Money.of("10.00")) : price;
}
```

**Przed (`StandardTicket.java`):**

```java
public final class StandardTicket extends Ticket {
    public StandardTicket(Money basePrice) {
        super(basePrice);
    }

    @Override
    protected int discountPercent() {
        return 0;
    }
}
```

**Po (`Ticket.java`):**

```java
public Money price() {
    return basePrice.minus(basePrice.percent(discountPercent())).plus(surcharge());
}

protected Money surcharge() {
    return Money.ZERO;
}
```

**Po (`StandardTicket.java`):**

```java
public final class StandardTicket extends Ticket {
    public StandardTicket(Money basePrice) {
        super(basePrice);
    }

    @Override
    protected int discountPercent() {
        return 0;
    }

    @Override
    protected Money surcharge() {
        return isVipUpgraded() ? Money.of("10.00") : Money.ZERO;
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** metoda `price()` w bazie nie korzysta już z pola `vipUpgraded`. Najpierw przenosimy zachowanie, które korzysta z pola, a potem samo pole. W odwrotnej kolejności Push Down się nie skompiluje albo zostawi dwa niezależne pola: jedno w bazie i jedno w podklasie.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s03 1 2`

### Krok 3: Push Members Down

**Zmiany:**

1. Pole `vipUpgraded` oraz metody `upgradeToVip()` i `isVipUpgraded()` przenosimy z `Ticket` do `StandardTicket` (Push Members Down, cel: tylko `StandardTicket`).
2. W `StudentTicket` usuwamy nadpisane `upgradeToVip()`, które rzucało `UnsupportedOperationException` (Safe Delete, ⌘⌦; IDE może usunąć je samo). Bilet studencki nie ma już czego odmawiać.
3. W `Ticket` zostają cena bazowa, `price()` oraz punkty rozszerzenia `surcharge()` i `discountPercent()`. `BoxOffice` się nie zmienia, bo przygotowaliśmy go w kroku 1.

**Przed (`Ticket.java`):**

```java
public abstract class Ticket {
    private final Money basePrice;
    private boolean vipUpgraded;

    protected Ticket(Money basePrice) {
        this.basePrice = basePrice;
    }

    public void upgradeToVip() {
        vipUpgraded = true;
    }

    public boolean isVipUpgraded() {
        return vipUpgraded;
    }

    public Money price() {
        return basePrice.minus(basePrice.percent(discountPercent())).plus(surcharge());
    }

    protected Money surcharge() {
        return Money.ZERO;
    }

    protected abstract int discountPercent();
}
```

**Przed (`StandardTicket.java`):**

```java
public final class StandardTicket extends Ticket {
    public StandardTicket(Money basePrice) {
        super(basePrice);
    }

    @Override
    protected int discountPercent() {
        return 0;
    }

    @Override
    protected Money surcharge() {
        return isVipUpgraded() ? Money.of("10.00") : Money.ZERO;
    }
}
```

**Przed (`StudentTicket.java`):**

```java
public final class StudentTicket extends Ticket {
    public StudentTicket(Money basePrice) {
        super(basePrice);
    }

    @Override
    public void upgradeToVip() {
        throw new UnsupportedOperationException("bilet ulgowy nie ma dopłaty VIP");
    }

    @Override
    protected int discountPercent() {
        return 25;
    }
}
```

**Po (`Ticket.java`):**

```java
public abstract class Ticket {
    private final Money basePrice;

    protected Ticket(Money basePrice) {
        this.basePrice = basePrice;
    }

    public Money price() {
        return basePrice.minus(basePrice.percent(discountPercent())).plus(surcharge());
    }

    protected Money surcharge() {
        return Money.ZERO;
    }

    protected abstract int discountPercent();
}
```

**Po (`StandardTicket.java`):**

```java
public final class StandardTicket extends Ticket {
    private boolean vipUpgraded;

    public StandardTicket(Money basePrice) {
        super(basePrice);
    }

    public void upgradeToVip() {
        vipUpgraded = true;
    }

    public boolean isVipUpgraded() {
        return vipUpgraded;
    }

    @Override
    protected int discountPercent() {
        return 0;
    }

    @Override
    protected Money surcharge() {
        return isVipUpgraded() ? Money.of("10.00") : Money.ZERO;
    }
}
```

**Po (`StudentTicket.java`):**

```java
public final class StudentTicket extends Ticket {
    public StudentTicket(Money basePrice) {
        super(basePrice);
    }

    @Override
    protected int discountPercent() {
        return 25;
    }
}
```

**Uruchom:** test zielony. `S03SolutionTest` pokazuje, że `Ticket.class.getMethod("upgradeToVip")` rzuca `NoSuchMethodException`.
**Co powiedzieć:** baza obiecuje tylko to, co prawdziwe dla wszystkich biletów. W bibliotece to zmiana łamiąca: stary `.class` klienta ma w sobie `invokevirtual Ticket.upgradeToVip` i dostanie `NoSuchMethodError`.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m5/s03 2 3`

### Rozwiązanie i uzasadnienie

Stan i operacja VIP żyją w `StandardTicket`. `StudentTicket` nie musi niczego odmawiać. Kontrakt bazy jest węższy, ale uczciwy.

### Pułapki

- **Asymetria:** Pull Up jest zgodny binarnie dla wywołań (JVM szuka metody w nadklasach, test `beforePushDownSubclassFindsMethodInSuperclass`), Push Down nie jest (JVM nie szuka w podklasach).
- Kilka podklas potrzebuje metody - przesuwamy do najbliższego wspólnego przodka, nie kopiujemy do liści.
- Zostawienie pola w bazie i skopiowanie go do podklasy daje dwa niezależne sloty.

### Pytanie do sali

Jak przeprowadzić ten Push Down w opublikowanej bibliotece, której klientów nie możecie przekompilować?

## Scena s04. Extract Superclass - seans i wynajem sali

**Temat ze slajdów:** 5.3. Wyodrębnienie klasy bazowej (Extract Superclass)
**Pakiet:** `pl.training.workshop.m5.s04_extractsuperclass` · **Test:** `scripts/warsztat.sh test m5/s04`
**Czas:** ~15 min

### W skrócie

**Co robimy:** Seans i wynajem sali nie mają wspólnego typu, więc `HallPlanner` ma trzy kopie warunku kolizji. Wydzielamy abstrakcyjną nadklasę `HallBooking`, dołączamy do niej klasy pojedynczo i przenosimy tam jeden algorytm `overlaps`.

**Zasada:** Extract Superclass ma sens, gdy klasy są wariantami jednego pojęcia ze wspólnym kontraktem - samo podobieństwo linii kodu to za mało. Nazwa nadklasy opisuje pojęcie domenowe, a nie `Base` czy `Common`. Konstruktory nie są dziedziczone, więc publiczne sygnatury i fabryki zachowujemy świadomie.

**Efekt:** `HallPlanner` ma jedną pętlę, a klienci nie zauważyli zmiany, bo `conflicts(...)`, konstruktory i `rental(...)` zostały. Nowy poziom zmienia jednak `getSuperclass()` i typ deklarujący akcesorów, co może mieć znaczenie dla refleksji i mapperów.

### Co widzimy

`Screening` (seans) i `PrivateEvent` (wynajem sali na firmową imprezę) mają te same pojęcia: sala, początek, czas trwania, koniec. Nie mają wspólnego typu, więc `HallPlanner` szuka kolizji w trzech pętlach z trzema kopiami warunku.

```java
if (a.hall().equals(b.hall())
        && a.start().isBefore(b.end()) && b.start().isBefore(a.end())) {
```

Oba typy są wariantami jednego pojęcia - rezerwacji sali. To jest właściwy sygnał do Extract Superclass, a nie samo podobieństwo linii kodu.

### Krok 1: Extract Superclass z Screening

**Zmiany:**

1. Z klasy `Screening` wydzielamy abstrakcyjną nadklasę `HallBooking` (Extract Superclass). Przechodzą do niej pola `hall`, `start`, `minutes` i metody `hall()`, `start()`, `end()`.
2. `HallBooking` dostaje konstruktor `protected`, a pola zostają `private final`. Jeśli IDE zrobi z nich `protected`, popraw to ręcznie.
3. `Screening` dziedziczy po `HallBooking`, a jej konstruktor woła `super(hall, start, minutes)`. Jego publiczna sygnatura się nie zmienia, więc kod tworzący seanse zostaje bez zmian.
4. `PrivateEvent` i `HallPlanner` na razie zostają nietknięte.

**Przed (`Screening.java`):**

```java
public final class Screening {
    private final String title;
    private final String hall;
    private final LocalDateTime start;
    private final int minutes;

    public Screening(String title, String hall, LocalDateTime start, int minutes) {
        this.title = title;
        this.hall = hall;
        this.start = start;
        this.minutes = minutes;
    }

    public String title() {
        return title;
    }

    public String hall() {
        return hall;
    }

    public LocalDateTime start() {
        return start;
    }

    public LocalDateTime end() {
        return start.plusMinutes(minutes);
    }
}
```

**Po (`HallBooking.java`, nowy plik):**

```java
public abstract class HallBooking {
    private final String hall;
    private final LocalDateTime start;
    private final int minutes;

    protected HallBooking(String hall, LocalDateTime start, int minutes) {
        this.hall = hall;
        this.start = start;
        this.minutes = minutes;
    }

    public String hall() {
        return hall;
    }

    public LocalDateTime start() {
        return start;
    }

    public LocalDateTime end() {
        return start.plusMinutes(minutes);
    }
}
```

**Po (`Screening.java`):**

```java
public final class Screening extends HallBooking {
    private final String title;

    public Screening(String title, String hall, LocalDateTime start, int minutes) {
        super(hall, start, minutes);
        this.title = title;
    }

    public String title() {
        return title;
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m5/s04` - 19 testów zielonych.
**Co powiedzieć:** nazwa opisuje pojęcie domenowe. `BaseScreening` albo `AbstractCommon` zdradzałyby, że wydzielamy tylko z powodu duplikacji. Publiczny konstruktor `Screening` się nie zmienił.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s04 0 1`

### Krok 2: PrivateEvent dołącza do hierarchii

**Zmiany:**

1. Klasa `PrivateEvent` dostaje `extends HallBooking`, a jej konstruktor woła `super(hall, start, minutes)` zamiast przypisywać trzy pola.
2. Usuwamy zduplikowane pola `hall`, `start`, `minutes` i metody `hall()`, `start()`, `end()` (Safe Delete, ⌘⌦). IntelliJ oznaczy te metody jako nadpisujące `HallBooking`, więc łatwo je znaleźć.
3. Publiczny konstruktor i fabryka `rental(...)` zostają z tymi samymi sygnaturami. `HallPlanner` kompiluje się bez zmian, bo akcesory są teraz odziedziczone.

**Przed (`PrivateEvent.java`):**

```java
public final class PrivateEvent {
    private final String client;
    private final String hall;
    private final LocalDateTime start;
    private final int minutes;

    public PrivateEvent(String client, String hall, LocalDateTime start, int minutes) {
        this.client = client;
        this.hall = hall;
        this.start = start;
        this.minutes = minutes;
    }

    /** Fabryka: standardowy wynajem trwa 2 godziny. */
    public static PrivateEvent rental(String client, String hall, LocalDateTime start) {
        return new PrivateEvent(client, hall, start, 120);
    }

    public String client() {
        return client;
    }

    public String hall() {
        return hall;
    }

    public LocalDateTime start() {
        return start;
    }

    public LocalDateTime end() {
        return start.plusMinutes(minutes);
    }
}
```

**Po (`PrivateEvent.java`):**

```java
public final class PrivateEvent extends HallBooking {
    private final String client;

    public PrivateEvent(String client, String hall, LocalDateTime start, int minutes) {
        super(hall, start, minutes);
        this.client = client;
    }

    /** Fabryka: standardowy wynajem trwa 2 godziny. */
    public static PrivateEvent rental(String client, String hall, LocalDateTime start) {
        return new PrivateEvent(client, hall, start, 120);
    }

    public String client() {
        return client;
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** dołączamy klasy pojedynczo, z testem po każdej. Konstruktory nie są dziedziczone, więc każdą publiczną sygnaturę i fabrykę `rental(...)` zachowujemy świadomie.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s04 1 2`

### Krok 3: Wspólny algorytm w nadklasie

**Zmiany:**

1. Warunek kolizji z `HallPlanner` wydzielamy do metody (Extract Method, ⌥⌘M) i przenosimy do `HallBooking` jako `overlaps(HallBooking other)` (Move, F6). Metoda jest `final`, bo algorytm ma być jeden dla wszystkich rezerwacji.
2. `HallBooking` dostaje abstrakcyjną metodę `name()`. `Screening` zwraca w niej tytuł, a `PrivateEvent` tekst "Wynajem: " i nazwę klienta. Najpierw dodajemy `name()` w podklasach, a potem deklarację w bazie (Pull Members Up z opcją **Make abstract**).
3. W `HallPlanner.conflicts(...)` łączymy seanse i wynajmy w jedną listę `List<HallBooking>`. Trzy pętle z trzema kopiami warunku zastępuje jedna pętla, która woła `a.overlaps(b)`.
4. Sygnatura `conflicts(...)` się nie zmienia, więc klienci planera nie wymagają poprawek.

**Przed (`HallPlanner.java`):**

```java
public List<String> conflicts(List<Screening> screenings, List<PrivateEvent> events) {
    List<String> result = new ArrayList<>();
    for (int i = 0; i < screenings.size(); i++) {
        for (int j = i + 1; j < screenings.size(); j++) {
            Screening a = screenings.get(i);
            Screening b = screenings.get(j);
            if (a.hall().equals(b.hall())
                    && a.start().isBefore(b.end()) && b.start().isBefore(a.end())) {
                result.add(a.title() + " x " + b.title());
            }
        }
    }
    for (Screening a : screenings) {
        for (PrivateEvent b : events) {
            if (a.hall().equals(b.hall())
                    && a.start().isBefore(b.end()) && b.start().isBefore(a.end())) {
                result.add(a.title() + " x Wynajem: " + b.client());
            }
        }
    }
    for (int i = 0; i < events.size(); i++) {
        for (int j = i + 1; j < events.size(); j++) {
            PrivateEvent a = events.get(i);
            PrivateEvent b = events.get(j);
            if (a.hall().equals(b.hall())
                    && a.start().isBefore(b.end()) && b.start().isBefore(a.end())) {
                result.add("Wynajem: " + a.client() + " x Wynajem: " + b.client());
            }
        }
    }
    Collections.sort(result);
    return result;
}
```

**Po (`HallPlanner.java`):**

```java
public List<String> conflicts(List<Screening> screenings, List<PrivateEvent> events) {
    List<HallBooking> bookings = new ArrayList<>(screenings);
    bookings.addAll(events);
    List<String> result = new ArrayList<>();
    for (int i = 0; i < bookings.size(); i++) {
        for (int j = i + 1; j < bookings.size(); j++) {
            HallBooking a = bookings.get(i);
            HallBooking b = bookings.get(j);
            if (a.overlaps(b)) {
                result.add(a.name() + " x " + b.name());
            }
        }
    }
    Collections.sort(result);
    return result;
}
```

**Po (`HallBooking.java` - nowe metody):**

```java
public abstract String name();

public final boolean overlaps(HallBooking other) {
    return hall.equals(other.hall) && start.isBefore(other.end()) && other.start.isBefore(end());
}
```

**Po (`Screening.java` - nowa metoda):**

```java
@Override
public String name() {
    return title;
}
```

**Po (`PrivateEvent.java` - nowa metoda):**

```java
@Override
public String name() {
    return "Wynajem: " + client;
}
```

**Uruchom:** test zielony, w tym przypadek graniczny "koniec 20:00 i start 20:00 to nie konflikt".
**Co powiedzieć:** dopiero wspólny typ pozwolił usunąć trzy kopie algorytmu. Publiczna sygnatura `conflicts(List<Screening>, List<PrivateEvent>)` została - klienci niczego nie zauważyli.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m5/s04 2 3`

### Rozwiązanie i uzasadnienie

`HallBooking` jest abstrakcyjna, ma prywatny stan i finalne `overlaps`. Podklasy dostarczają tylko nazwę. `S04SolutionTest` sprawdza nowy nadtyp i symetrię `overlaps` między seansem a wynajmem.

### Pułapki

- Nowy poziom zmienia `getSuperclass()`, typ deklarujący akcesorów i założenia mapperów (ORM, JSON). Encja z nową nadklasą to migracja modelu, nie refaktoryzacja.
- IntelliJ przy Extract Superclass potrafi zrobić pola `protected` - to zaproszenie do omijania walidacji.
- Przeniesienie całego `Screening` naraz zamiast dołączania klas pojedynczo utrudnia znalezienie błędu.

### Pytanie do sali

Czy `HallBooking` powinna być klasą abstrakcyjną, czy interfejsem z `default overlaps`? Co przemawia za każdą opcją?

## Scena s05. Extract Subclass - premiera z gościem

**Temat ze slajdów:** 5.4. Wyodrębnienie podklasy (Extract Subclass)
**Pakiet:** `pl.training.workshop.m5.s05_extractsubclass` · **Test:** `scripts/warsztat.sh test m5/s05`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `Screening` ma flagę `premiere` i pole `guest`, które dla zwykłego seansu jest zawsze `null`, a cena i opis powtarzają `if (premiere)`. Najpierw wprowadzamy fabryki, potem podklasę `PremiereScreening`, przenosimy do niej zachowanie i stan, a na końcu usuwamy flagę.

**Zasada:** Extract Subclass tworzy podklasę dla stabilnego podzbioru instancji, który ma dodatkowy stan lub zachowanie. Wariant musi być stały przez całe życie obiektu - rola zmienna w czasie to State lub Strategy, a wiele niezależnych osi to kompozycja.

**Efekt:** Nie ma już `if (premiere)` ani pola `null`, a `Programme` nie zmienił się od kroku 1, bo tworzy obiekty przez fabryki. Ruch celowo zmienia klasę runtime premier, co widzą `getClass()`, `equals`, ORM i serializacja.

### Co widzimy

`Screening` ma flagę `premiere` i pole `guest`, które ma sens tylko dla premier (dla zwykłego seansu jest `null`). Cena i opis powtarzają `if (premiere)`. Premiera to stały wariant w całym życiu obiektu - kandydat na podklasę, nie na State.

```java
public Screening(String title, String format, boolean premiere, String guest)
...
return premiere ? base.plus(Money.of("15.00")) : base;
```

Reguła sceny: premiera kosztuje 15.00 więcej niż zwykły seans w tym samym formacie.

### Krok 1: Replace Constructor with Factory Method

**Zmiany:**

1. W klasie `Screening` dodajemy fabrykę `regular(title, format)` (Replace Constructor with Factory Method), która sama przekazuje do konstruktora `false` i `null`.
2. Ręcznie dopisujemy drugą fabrykę, `premiere(title, format, guest)`, która przekazuje `true` i gościa.
3. Konstruktor staje się `private`, więc seans da się utworzyć tylko przez jedną z nazwanych fabryk.
4. W `Programme.line(...)` klient wybiera fabrykę zależnie od tego, czy `guest` jest równe `null`. Nie przekazuje już flagi.

**Przed (`Screening.java` - konstruktor):**

```java
public Screening(String title, String format, boolean premiere, String guest) {
    this.title = title;
    this.format = format;
    this.premiere = premiere;
    this.guest = guest;
}
```

**Przed (`Programme.java`):**

```java
public String line(String title, String format, String guest) {
    Screening screening = new Screening(title, format, guest != null, guest);
    return screening.describe() + " | " + screening.price();
}
```

**Po (`Screening.java` - konstruktor i fabryki):**

```java
private Screening(String title, String format, boolean premiere, String guest) {
    this.title = title;
    this.format = format;
    this.premiere = premiere;
    this.guest = guest;
}

public static Screening regular(String title, String format) {
    return new Screening(title, format, false, null);
}

public static Screening premiere(String title, String format, String guest) {
    return new Screening(title, format, true, guest);
}
```

**Po (`Programme.java`):**

```java
public String line(String title, String format, String guest) {
    Screening screening = guest == null
            ? Screening.regular(title, format)
            : Screening.premiere(title, format, guest);
    return screening.describe() + " | " + screening.price();
}
```

(metody `price()` i `describe()` w `Screening` bez zmian)

**Uruchom:** `scripts/warsztat.sh test m5/s05` - 18 testów zielonych.
**Co powiedzieć:** najpierw punkty tworzenia. Fabryka to jedyne miejsce, które za chwilę wybierze klasę runtime, a klient już nie przekazuje flagi i `null`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s05 0 1`

### Krok 2: Extract Subclass

**Zmiany:**

1. Tworzymy nową klasę `PremiereScreening extends Screening`. Jej konstruktor ma dostęp pakietowy i tylko woła `super(title, format, true, guest)`. IntelliJ nie ma automatu Extract Subclass, więc robimy to ręcznie.
2. `Screening` przestaje być `final` i staje się `sealed ... permits PremiereScreening`: wolno po niej dziedziczyć, ale tylko tej jednej klasie. Konstruktor zmienia dostęp z `private` na `protected`, żeby podklasa mogła go wywołać.
3. Fabryka `premiere(...)` zwraca teraz `new PremiereScreening(...)`. `Programme` nie wymaga zmian.

**Przed (`Screening.java`):**

```java
public final class Screening {
    private final String title;
    private final String format;
    private final boolean premiere;
    private final String guest;

    private Screening(String title, String format, boolean premiere, String guest) {
        this.title = title;
        this.format = format;
        this.premiere = premiere;
        this.guest = guest;
    }

    public static Screening regular(String title, String format) {
        return new Screening(title, format, false, null);
    }

    public static Screening premiere(String title, String format, String guest) {
        return new Screening(title, format, true, guest);
    }
}
```

**Po (`Screening.java`):**

```java
public sealed class Screening permits PremiereScreening {
    private final String title;
    private final String format;
    private final boolean premiere;
    private final String guest;

    protected Screening(String title, String format, boolean premiere, String guest) {
        this.title = title;
        this.format = format;
        this.premiere = premiere;
        this.guest = guest;
    }

    public static Screening regular(String title, String format) {
        return new Screening(title, format, false, null);
    }

    public static Screening premiere(String title, String format, String guest) {
        return new PremiereScreening(title, format, guest);
    }
}
```

**Po (`PremiereScreening.java`, nowy plik):**

```java
public final class PremiereScreening extends Screening {
    PremiereScreening(String title, String format, String guest) {
        super(title, format, true, guest);
    }
}
```

(metody `price()` i `describe()` pominięto, bo się nie zmieniły)

**Uruchom:** test zielony.
**Co powiedzieć:** podklasa jest pusta, logika się nie zmieniła - zmieniła się tylko klasa runtime obiektów premierowych. `sealed` mówi wprost, że innych wariantów nie ma.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s05 1 2`

### Krok 3: Push Down - opis i pole guest

**Zmiany:**

1. `PremiereScreening` nadpisuje `describe()` (Generate > Override Methods, ⌘N): bierze opis z `super.describe()` i dopisuje do niego informację o premierze i gościu.
2. W `Screening.describe()` znika gałąź `if (premiere)`, więc baza opisuje tylko zwykły seans.
3. Pole `guest` przenosimy ze `Screening` do `PremiereScreening` (Push Members Down), a z konstruktora bazy usuwamy parametr `guest` (Change Signature, ⌘F6). Fabryka `regular(...)` nie przekazuje już `null`.

**Przed (`Screening.java`):**

```java
public sealed class Screening permits PremiereScreening {
    private final String title;
    private final String format;
    private final boolean premiere;
    private final String guest;

    protected Screening(String title, String format, boolean premiere, String guest) {
        this.title = title;
        this.format = format;
        this.premiere = premiere;
        this.guest = guest;
    }

    public static Screening regular(String title, String format) {
        return new Screening(title, format, false, null);
    }

    public static Screening premiere(String title, String format, String guest) {
        return new PremiereScreening(title, format, guest);
    }

    public String describe() {
        String text = title + " (" + format + ")";
        if (premiere) {
            text += " - premiera, gość: " + guest;
        }
        return text;
    }
}
```

**Przed (`PremiereScreening.java`):**

```java
public final class PremiereScreening extends Screening {
    PremiereScreening(String title, String format, String guest) {
        super(title, format, true, guest);
    }
}
```

**Po (`Screening.java`):**

```java
public sealed class Screening permits PremiereScreening {
    private final String title;
    private final String format;
    private final boolean premiere;

    protected Screening(String title, String format, boolean premiere) {
        this.title = title;
        this.format = format;
        this.premiere = premiere;
    }

    public static Screening regular(String title, String format) {
        return new Screening(title, format, false);
    }

    public static Screening premiere(String title, String format, String guest) {
        return new PremiereScreening(title, format, guest);
    }

    public String describe() {
        return title + " (" + format + ")";
    }
}
```

**Po (`PremiereScreening.java`):**

```java
public final class PremiereScreening extends Screening {
    private final String guest;

    PremiereScreening(String title, String format, String guest) {
        super(title, format, true);
        this.guest = guest;
    }

    @Override
    public String describe() {
        return super.describe() + " - premiera, gość: " + guest;
    }
}
```

(metoda `price()` w `Screening` pominięta, bo się nie zmieniła)

**Uruchom:** test zielony.
**Co powiedzieć:** najpierw przenosimy zachowanie, potem stan - tak samo jak w Push Down ze sceny s03. Zwykły seans nie ma już pola, które zawsze było `null`.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m5/s05 2 3`

### Krok 4: Usunięcie flagi premiere

**Zmiany:**

1. `PremiereScreening` nadpisuje `price()`: bierze cenę z `super.price()` i dodaje stałą `PREMIERE_SURCHARGE` równą 15.00.
2. Z `Screening.price()` znika dopłata i zmienna `base`; metoda zwraca od razu wynik `switch` po formacie.
3. Nikt nie czyta już pola `premiere`, więc je usuwamy (Safe Delete, ⌘⌦), a z konstruktora bazy znika parametr flagi (Change Signature, ⌘F6).

**Przed (`Screening.java`):**

```java
public sealed class Screening permits PremiereScreening {
    private final String title;
    private final String format;
    private final boolean premiere;

    protected Screening(String title, String format, boolean premiere) {
        this.title = title;
        this.format = format;
        this.premiere = premiere;
    }

    public static Screening regular(String title, String format) {
        return new Screening(title, format, false);
    }

    public static Screening premiere(String title, String format, String guest) {
        return new PremiereScreening(title, format, guest);
    }

    public Money price() {
        Money base = switch (format) {
            case "IMAX" -> Money.of("40.00");
            case "3D" -> Money.of("32.00");
            default -> Money.of("25.00");
        };
        return premiere ? base.plus(Money.of("15.00")) : base;
    }
}
```

**Przed (`PremiereScreening.java`):**

```java
public final class PremiereScreening extends Screening {
    private final String guest;

    PremiereScreening(String title, String format, String guest) {
        super(title, format, true);
        this.guest = guest;
    }

    @Override
    public String describe() {
        return super.describe() + " - premiera, gość: " + guest;
    }
}
```

**Po (`Screening.java`):**

```java
public sealed class Screening permits PremiereScreening {
    private final String title;
    private final String format;

    protected Screening(String title, String format) {
        this.title = title;
        this.format = format;
    }

    public static Screening regular(String title, String format) {
        return new Screening(title, format);
    }

    public static Screening premiere(String title, String format, String guest) {
        return new PremiereScreening(title, format, guest);
    }

    public Money price() {
        return switch (format) {
            case "IMAX" -> Money.of("40.00");
            case "3D" -> Money.of("32.00");
            default -> Money.of("25.00");
        };
    }
}
```

**Po (`PremiereScreening.java`):**

```java
public final class PremiereScreening extends Screening {
    private static final Money PREMIERE_SURCHARGE = Money.of("15.00");

    private final String guest;

    PremiereScreening(String title, String format, String guest) {
        super(title, format);
        this.guest = guest;
    }

    @Override
    public Money price() {
        return super.price().plus(PREMIERE_SURCHARGE);
    }

    @Override
    public String describe() {
        return super.describe() + " - premiera, gość: " + guest;
    }
}
```

(metoda `describe()` w `Screening` pominięta, bo się nie zmieniła)

**Uruchom:** test zielony. `S05SolutionTest` sprawdza klasę runtime zwracaną przez fabryki i brak pól `guest`/`premiere` w bazie.
**Co powiedzieć:** w kodzie nie ma już żadnego `if (premiere)`. Klient `Programme` nie zmienił się od kroku 1 - dzięki fabrykom cała ekstrakcja była dla niego niewidoczna.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh diff m5/s05 3 4`

### Rozwiązanie i uzasadnienie

`Screening` zna tylko zwykły seans, `PremiereScreening` dodaje gościa i dopłatę. Hierarchia jest `sealed`, więc wyczerpujący `switch` po seansach jest możliwy.

### Pułapki

- Extract Subclass **celowo zmienia klasę runtime**: `getClass()`, `equals` oparte na `getClass()`, dyskryminator ORM, JSON z polem typu, serializacja.
- Rola zmienna w czasie życia (seans, który "staje się" premierą po ogłoszeniu gościa) to State albo Strategy, nie podklasa.
- Kilka niezależnych osi (premiera, maraton, seans dla szkół) daje eksplozję podklas - wtedy kompozycja.

### Pytanie do sali

Kino zaczyna ogłaszać gości tydzień po dodaniu seansu do repertuaru. Czy podklasa nadal jest dobrym modelem?

## Scena s06. Extract Interface - rola koszyka i metoda domyślna

**Temat ze slajdów:** 5.5. Wyodrębnienie interfejsu (Extract Interface)
**Pakiet:** `pl.training.workshop.m5.s06_extractinterface` · **Test:** `scripts/warsztat.sh test m5/s06`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `Cart` ma dwie listy, dwa `add(...)` i dwie kopie liczenia VAT dla biletów i przekąsek. Wydzielamy interfejs roli `Priceable` tylko z tym, czego używa koszyk, przestawiamy na niego klienta i dodajemy metodę domyślną `vatAmount()`.

**Zasada:** Extract Interface wydziela rolę określonej grupy klientów, a nie kopię całego publicznego API klasy. `implements` wymusza sygnatury, nie zachowanie. Metoda `default` musi być poprawna dla każdej implementacji i korzystać wyłącznie z operacji kontraktu.

**Efekt:** Nowy rodzaj pozycji to nowa implementacja bez zmian w koszyku, a VAT liczy się w jednym miejscu. Zmiana parametru z klasy na interfejs jest zgodna źródłowo, ale nie binarnie - w bibliotece zostawilibyśmy stare przeciążenie.

### Co widzimy

`Cart` przyjmuje bilety i przekąski z baru, ma dla nich dwie listy, dwa przeciążenia `add(...)` i dwie kopie liczenia VAT (bilety 8%, bar 23%). Koszyk używa z obu klas tylko `price()` i `vatPercent()`.

```java
public void add(Ticket ticket) { tickets.add(ticket); }
public void add(Snack snack) { snacks.add(snack); }
```

### Krok 1: Extract Interface z perspektywy klienta

**Zmiany:**

1. Tworzymy interfejs `Priceable` z dwiema metodami: `price()` i `vatPercent()` (Extract Interface na klasie `Ticket`, zaznacz **tylko** te dwie metody). To jedyne operacje, których używa koszyk.
2. `Ticket` dostaje `implements Priceable`, a obie metody adnotację `@Override`.
3. W `Snack` dopisujemy to samo ręcznie (⌥⏎ podpowie `@Override`). Sygnatury już pasują do interfejsu.
4. W oknie refaktoryzacji nie zaznaczaj "Use interface where possible". `Cart` przestawimy na interfejs osobno, w następnym kroku.

**Przed (`Ticket.java`):**

```java
public final class Ticket {
    public Money price() {
        return price;
    }

    /** Bilety: VAT 8%. */
    public int vatPercent() {
        return 8;
    }
}
```

**Przed (`Snack.java`):**

```java
public final class Snack {
    public Money price() {
        return price;
    }

    /** Bar (popcorn, napoje): VAT 23%. */
    public int vatPercent() {
        return 23;
    }
}
```

**Po (`Priceable.java`, nowy plik):**

```java
public interface Priceable {
    Money price();

    int vatPercent();
}
```

**Po (`Ticket.java`):**

```java
public final class Ticket implements Priceable {
    @Override
    public Money price() {
        return price;
    }

    /** Bilety: VAT 8%. */
    @Override
    public int vatPercent() {
        return 8;
    }
}
```

**Po (`Snack.java`):**

```java
public final class Snack implements Priceable {
    @Override
    public Money price() {
        return price;
    }

    /** Bar (popcorn, napoje): VAT 23%. */
    @Override
    public int vatPercent() {
        return 23;
    }
}
```

(pola, konstruktory i pozostałe akcesory obu klas pominięto, bo się nie zmieniły)

**Uruchom:** `scripts/warsztat.sh test m5/s06` - 19 testów zielonych.
**Co powiedzieć:** interfejs to rola jednej grupy klientów, a nie kopia publicznego API. `title()`, `seat()` i `name()` koszyka nie obchodzą.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s06 0 1`

### Krok 2: Klient na rolę

**Zmiany:**

1. W klasie `Cart` dwie listy `tickets` i `snacks` zastępuje jedna lista `items` typu `List<Priceable>`.
2. Dwa przeciążenia `add(Ticket)` i `add(Snack)` zastępuje jedno `add(Priceable item)` (zmień typ parametru w pierwszym, a drugie usuń przez Safe Delete, ⌘⌦).
3. W `summary()` zostaje jedna pętla i jedna kopia liczenia VAT. Przy typach zmiennych pomoże Use Interface Where Possible.

**Przed (`Cart.java`):**

```java
public final class Cart {
    private final List<Ticket> tickets = new ArrayList<>();
    private final List<Snack> snacks = new ArrayList<>();

    public void add(Ticket ticket) {
        tickets.add(ticket);
    }

    public void add(Snack snack) {
        snacks.add(snack);
    }

    public String summary() {
        Money total = Money.ZERO;
        Money vat = Money.ZERO;
        for (Ticket ticket : tickets) {
            total = total.plus(ticket.price());
            BigDecimal rate = BigDecimal.valueOf(ticket.vatPercent());
            vat = vat.plus(new Money(ticket.price().amount().multiply(rate)
                    .divide(rate.add(BigDecimal.valueOf(100)), 2, RoundingMode.HALF_UP)));
        }
        for (Snack snack : snacks) {
            total = total.plus(snack.price());
            BigDecimal rate = BigDecimal.valueOf(snack.vatPercent());
            vat = vat.plus(new Money(snack.price().amount().multiply(rate)
                    .divide(rate.add(BigDecimal.valueOf(100)), 2, RoundingMode.HALF_UP)));
        }
        return "Razem: " + total + ", VAT: " + vat;
    }
}
```

**Po (`Cart.java`):**

```java
public final class Cart {
    private final List<Priceable> items = new ArrayList<>();

    public void add(Priceable item) {
        items.add(item);
    }

    public String summary() {
        Money total = Money.ZERO;
        Money vat = Money.ZERO;
        for (Priceable item : items) {
            total = total.plus(item.price());
            BigDecimal rate = BigDecimal.valueOf(item.vatPercent());
            vat = vat.plus(new Money(item.price().amount().multiply(rate)
                    .divide(rate.add(BigDecimal.valueOf(100)), 2, RoundingMode.HALF_UP)));
        }
        return "Razem: " + total + ", VAT: " + vat;
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** kod klienta `cart.add(ticket)` kompiluje się dalej, więc zmiana jest zgodna źródłowo. Nie jest zgodna binarnie, bo z klasy zniknęła metoda o deskryptorze `add(LTicket;)V`, której szuka wcześniej skompilowany klient. W bibliotece zostawilibyśmy stare przeciążenie, które deleguje do nowej metody.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s06 1 2`

### Krok 3: Metoda domyślna vatAmount()

**Zmiany:**

1. Wyrażenie liczące VAT jednej pozycji wydzielamy z `Cart.summary()` do metody `vatAmount()` (Extract Method, ⌥⌘M).
2. Metodę przenosimy do interfejsu `Priceable` jako `default` (Move, F6). Korzysta tylko z `price()` i `vatPercent()`, czyli z operacji, które każda implementacja musi mieć.
3. `Cart.summary()` pyta teraz pozycję o kwotę VAT przez `item.vatAmount()` i tylko sumuje wyniki. Klasy `Ticket` i `Snack` nie wymagają żadnej zmiany.

**Przed (`Priceable.java`):**

```java
public interface Priceable {
    Money price();

    int vatPercent();
}
```

**Przed (`Cart.java`):**

```java
public String summary() {
    Money total = Money.ZERO;
    Money vat = Money.ZERO;
    for (Priceable item : items) {
        total = total.plus(item.price());
        BigDecimal rate = BigDecimal.valueOf(item.vatPercent());
        vat = vat.plus(new Money(item.price().amount().multiply(rate)
                .divide(rate.add(BigDecimal.valueOf(100)), 2, RoundingMode.HALF_UP)));
    }
    return "Razem: " + total + ", VAT: " + vat;
}
```

**Po (`Priceable.java`):**

```java
public interface Priceable {
    Money price();

    int vatPercent();

    /** Kwota VAT zawarta w cenie brutto: brutto * stawka / (100 + stawka). */
    default Money vatAmount() {
        BigDecimal rate = BigDecimal.valueOf(vatPercent());
        return new Money(price().amount().multiply(rate)
                .divide(rate.add(BigDecimal.valueOf(100)), 2, RoundingMode.HALF_UP));
    }
}
```

**Po (`Cart.java`):**

```java
public String summary() {
    Money total = Money.ZERO;
    Money vat = Money.ZERO;
    for (Priceable item : items) {
        total = total.plus(item.price());
        vat = vat.plus(item.vatAmount());
    }
    return "Razem: " + total + ", VAT: " + vat;
}
```

**Uruchom:** test zielony. `S06SolutionTest` dodaje nową implementację (okulary 3D) spoza pierwotnej hierarchii, która dostaje `vatAmount()` za darmo.
**Co powiedzieć:** metoda domyślna używa wyłącznie operacji kontraktu, więc jest poprawna dla każdej implementacji. Nowa metoda abstrakcyjna w opublikowanym interfejsie złamałaby każdą istniejącą implementację (`AbstractMethodError` w starych binariach).
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m5/s06 2 3`

### Rozwiązanie i uzasadnienie

`Cart` zależy tylko od `Priceable`. Nowy rodzaj pozycji (okulary 3D, voucher) to nowa implementacja bez zmian w koszyku.

### Pułapki

- `implements` wymusza sygnatury, nie zachowanie. Wszystkie implementacje powinny przejść ten sam test kontraktowy.
- Metoda klasy wygrywa z `default`. Konflikt dwóch niespokrewnionych interfejsów z tą samą metodą domyślną trzeba rozstrzygnąć jawnie.
- `default` nie zastąpi `equals`/`hashCode` i nie robi sekwencji wywołań atomowej.
- Zmiana parametru z klasy na interfejs zmienia deskryptor JVM (scena s15).

### Pytanie do sali

Czy `vatPercent()` w ogóle powinno być częścią roli, skoro stawka zależy od kategorii towaru, a nie od obiektu?

## Scena s07. Collapse Hierarchy - sala IMAX

**Temat ze slajdów:** 5.6. Spłaszczenie hierarchii (Collapse Hierarchy)
**Pakiet:** `pl.training.workshop.m5.s07_collapsehierarchy` · **Test:** `scripts/warsztat.sh test m5/s07`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `ImaxHall` nie ma własnego stanu, jej override'y tylko wołają `super`, a jedyna różnica to reguła VIP w konstruktorze. Usuwamy puste override'y, przenosimy regułę do fabryki `Hall.imax(...)` i kasujemy podklasę.

**Zasada:** Collapse Hierarchy scala poziomy, gdy rozróżnienie nie jest już kontraktem, wariantem ani punktem rozszerzenia. Przed usunięciem typu trzeba sprawdzić, czy nie jest markerem, typem w konfiguracji albo kontraktem DI.

**Efekt:** Zostaje jedna finalna klasa `Hall` z nazwaną fabryką, a wiedza o sali IMAX nie ginie. Usunięcie publicznej klasy łamie klientów, więc w bibliotece `ImaxHall` zostałaby na jedno wydanie jako przestarzały typ zgodności.

### Co widzimy

`ImaxHall extends Hall` nie ma własnego stanu. Jej override'y tylko wołają `super`, a jedyna różnica to reguła w konstruktorze: VIP w dwóch ostatnich rzędach. Nikt nie sprawdza `instanceof ImaxHall`.

```java
public ImaxHall(String name, int rows, int seatsPerRow) {
    super(name, rows, seatsPerRow, rows - 1);
}
@Override
public String describe() {
    return super.describe();
}
```

### Krok 1: Usunięcie override'ów wołających tylko super

**Zmiany:**

1. W klasie `ImaxHall` usuwamy nadpisane `capacity()` i `describe()`, bo obie metody tylko wołały `super`, czyli niczego nie zmieniały.
2. IntelliJ podkreśla takie metody inspekcją "Method is identical to its super method". Usuń je przez ⌥⏎ > Delete method albo Safe Delete (⌘⌦).
3. Zostaje sam konstruktor z regułą, że strefa VIP zaczyna się od przedostatniego rzędu (`rows - 1`).

**Przed (`ImaxHall.java`):**

```java
public class ImaxHall extends Hall {
    public ImaxHall(String name, int rows, int seatsPerRow) {
        super(name, rows, seatsPerRow, rows - 1);
    }

    @Override
    public int capacity() {
        return super.capacity();
    }

    @Override
    public String describe() {
        return super.describe();
    }
}
```

**Po (`ImaxHall.java`):**

```java
public class ImaxHall extends Hall {
    public ImaxHall(String name, int rows, int seatsPerRow) {
        super(name, rows, seatsPerRow, rows - 1);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m5/s07` - 22 testy zielone.
**Co powiedzieć:** w klasie została jedna rzecz: reguła tworzenia sali. To nie jest kontrakt, wariant zachowania ani punkt rozszerzenia.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s07 0 1`

### Krok 2: Reguła tworzenia do fabryki w Hall

**Zmiany:**

1. W klasie `Hall` dodajemy statyczną fabrykę `imax(name, rows, seatsPerRow)`, która przejmuje regułę `rows - 1` z konstruktora `ImaxHall` i tworzy zwykłą `Hall`.
2. Fabrykę można napisać ręcznie albo wygenerować w `ImaxHall` (Replace Constructor with Factory Method), a potem przenieść do `Hall` (Move, F6) i zmienić typ zwracany oraz tworzoną klasę.
3. W `HallCatalog` wywołanie `new ImaxHall(...)` zastępujemy przez `Hall.imax(...)`. Klasa `ImaxHall` zostaje w projekcie, ale nikt jej już nie używa.

**Przed (`ImaxHall.java` - stąd pochodzi reguła):**

```java
public class ImaxHall extends Hall {
    public ImaxHall(String name, int rows, int seatsPerRow) {
        super(name, rows, seatsPerRow, rows - 1);
    }
}
```

**Przed (`HallCatalog.java`):**

```java
private final List<Hall> halls = List.of(
        new Hall("Sala 1", 12, 15, 10),
        new Hall("Sala 2", 10, 12, 9),
        new ImaxHall("Sala IMAX", 14, 22));
```

**Po (`Hall.java` - nowa fabryka):**

```java
/** Sala IMAX: VIP zawsze w dwóch ostatnich rzędach (wiedza przeniesiona z konstruktora ImaxHall). */
public static Hall imax(String name, int rows, int seatsPerRow) {
    return new Hall(name, rows, seatsPerRow, rows - 1);
}
```

**Po (`HallCatalog.java`):**

```java
private final List<Hall> halls = List.of(
        new Hall("Sala 1", 12, 15, 10),
        new Hall("Sala 2", 10, 12, 9),
        Hall.imax("Sala IMAX", 14, 22));
```

**Uruchom:** test zielony.
**Co powiedzieć:** wiedza z konstruktora podklasy ma teraz nazwę w klasie bazowej. `ImaxHall` nie ma już użyć.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s07 1 2`

### Krok 3: Safe Delete ImaxHall

**Zmiany:**

1. Usuwamy plik `ImaxHall.java` (Safe Delete, ⌘⌦). Ruch przejdzie bez ostrzeżeń, bo klasa nie ma użyć.
2. Klasę `Hall` oznaczamy jako `final`, bo nie ma już podklas i nie planujemy nowych.
3. Nie używamy tu automatu Inline Superclass (⌥⌘N na nadklasie), bo scala on w drugą stronę i zostawia nazwę podklasy. Klienci używają nazwy `Hall`, więc ona ma zostać.

**Przed (`ImaxHall.java` - plik do usunięcia):**

```java
public class ImaxHall extends Hall {
    public ImaxHall(String name, int rows, int seatsPerRow) {
        super(name, rows, seatsPerRow, rows - 1);
    }
}
```

**Przed (`Hall.java`):**

```java
public class Hall {
    private final String name;
    private final int rows;
    private final int seatsPerRow;
    private final int vipFromRow;

    public Hall(String name, int rows, int seatsPerRow, int vipFromRow) {
        this.name = name;
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
        this.vipFromRow = vipFromRow;
    }

    /** Sala IMAX: VIP zawsze w dwóch ostatnich rzędach (wiedza przeniesiona z konstruktora ImaxHall). */
    public static Hall imax(String name, int rows, int seatsPerRow) {
        return new Hall(name, rows, seatsPerRow, rows - 1);
    }
}
```

**Po (`Hall.java`):**

```java
public final class Hall {
    private final String name;
    private final int rows;
    private final int seatsPerRow;
    private final int vipFromRow;

    public Hall(String name, int rows, int seatsPerRow, int vipFromRow) {
        this.name = name;
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
        this.vipFromRow = vipFromRow;
    }

    /** Sala IMAX: VIP zawsze w dwóch ostatnich rzędach (wiedza przeniesiona z konstruktora ImaxHall). */
    public static Hall imax(String name, int rows, int seatsPerRow) {
        return new Hall(name, rows, seatsPerRow, rows - 1);
    }
}
```

(metody `name()`, `capacity()`, `isVip(...)` i `describe()` w `Hall` pominięto, bo się nie zmieniły)

**Uruchom:** test zielony. `S07SolutionTest` sprawdza, że klasy `ImaxHall` nie ma, a `Hall` jest `final`.
**Co powiedzieć:** zostaje nazwa, której używają klienci. W bibliotece `ImaxHall` zostałaby na jedno wydanie jako `@Deprecated(forRemoval = true)` typ zgodności.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m5/s07 2 3`

### Rozwiązanie i uzasadnienie

Jedna finalna klasa `Hall` z nazwaną fabryką. Rozróżnienie IMAX nie było kontraktem, tylko regułą tworzenia.

### Pułapki

- Pusty typ bywa **markerem** (np. `instanceof ImaxHall` w konfiguracji projektora), punktem rozszerzenia albo kontraktem DI. Przed Collapse szukaj też w konfiguracji, adnotacjach i `ServiceLoader`.
- Usunięcie publicznej klasy łamie klientów - źródłowo i binarnie.
- Inline Superclass w IntelliJ zachowuje nazwę podklasy - sprawdź kierunek przed kliknięciem.

### Pytanie do sali

Za pół roku sale IMAX dostaną inną politykę zwrotów. Czy wtedy przywrócicie podklasę, czy dodacie pole?

## Scena s08. Replace Inheritance with Composition - licznik kliknięć

**Temat ze slajdów:** 5.7. Kompozycja zamiast dziedziczenia (Replace Inheritance with Composition)
**Pakiet:** `pl.training.workshop.m5.s08_composition` · **Test:** `scripts/warsztat.sh test m5/s08`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `SeatSelection` dziedziczy po `LinkedHashSet` tylko dla wygody i liczy kliknięcia, a odziedziczone `addAll()` woła nasze `add()`, więc dwa miejsca dają cztery kliknięcia. Zastępujemy dziedziczenie delegatem i zamykamy go za wąską finalną fasadą.

**Zasada:** Replace Inheritance with Composition stosujemy, gdy `extends` służy tylko do ponownego użycia kodu, a podklasa nie jest zastępowalnym wariantem. Pułapka self-use polega na tym, że metody nadklasy wołają inne metody na `this`, czego kontrakt JDK nie gwarantuje. Delegowanie ma własne pułapki: wyciek delegata, inny monitor i utrata `equals`/`hashCode`.

**Efekt:** Zachowanie świadomie się zmienia: hurtowy wybór liczy każde miejsce raz, a klient dostaje niemodyfikowalną kopię listy. Kosztem jest utrata przypisywalności do `Set` oraz operacji `remove`, `clear` i `retainAll` - to nie jest zgodny zamiennik.

### Co widzimy

`SeatSelection extends LinkedHashSet<String>` tylko po to, by mieć `add`/`contains` za darmo, i liczy kliknięcia klienta do analityki. Pułapka self-use: odziedziczone `addAll()` woła `add()` na `this`, więc miejsca dodane hurtem liczą się podwójnie.

```java
@Override
public boolean addAll(Collection<? extends String> seats) {
    clicks += seats.size();
    return super.addAll(seats);   // wewnątrz woła nasze add(), więc clicks rośnie drugi raz
}
```

`S08SolutionTest.startCountsBulkSelectionTwiceBecauseAddAllCallsAdd` dokumentuje: 2 miejsca, 4 kliknięcia. Drugi test `start...` pokazuje, że odziedziczone `clear()` omija licznik.

### Krok 1: Replace Inheritance with Delegation

**Zmiany:**

1. Klasa `SeatSelection` przestaje dziedziczyć po `LinkedHashSet<String>`. Zamiast tego trzyma zbiór w prywatnym polu `seats` (Replace Inheritance with Delegation). Po refaktoryzacji zmień typ pola na interfejs `Set<String>`.
2. Metody `add(...)` i `addAll(...)` wołają teraz metody pola `seats`, a nie `super`. `LinkedHashSet.addAll` dalej woła wewnątrz `add`, ale na delegacie, więc nie trafia do naszego licznika.
3. Klasa nie dziedziczy już metod zbioru, dlatego IDE generuje metody delegujące `contains(...)` i `size()`. Zaznacz je w oknie refaktoryzacji.
4. Zaznacz też **Generate getter for delegated component**. Powstanie `getSeats()`, które wydaje wewnętrzny zbiór na zewnątrz. Robimy to celowo, żeby pokazać pułapkę usuwaną w kroku 2.

**Przed (`SeatSelection.java`):**

```java
public class SeatSelection extends LinkedHashSet<String> {
    @Serial
    private static final long serialVersionUID = 1L;

    private int clicks;

    @Override
    public boolean add(String seat) {
        clicks++;
        return super.add(seat);
    }

    @Override
    public boolean addAll(Collection<? extends String> seats) {
        clicks += seats.size();
        return super.addAll(seats);
    }

    public int clicks() {
        return clicks;
    }
}
```

**Po (`SeatSelection.java`):**

```java
public class SeatSelection {
    private final Set<String> seats = new LinkedHashSet<>();
    private int clicks;

    public boolean add(String seat) {
        clicks++;
        return seats.add(seat);
    }

    public boolean addAll(Collection<? extends String> more) {
        clicks += more.size();
        return seats.addAll(more);
    }

    public boolean contains(String seat) {
        return seats.contains(seat);
    }

    public int size() {
        return seats.size();
    }

    public int clicks() {
        return clicks;
    }

    public Set<String> getSeats() {
        return seats;
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m5/s08` - testy `start...` robią się czerwone (pułapka usunięta), pozostałe zielone. Na snapshotach: 14 zielonych.
**Co powiedzieć:** odziedziczone `addAll()` trafiało w nasze `add()`, bo wołało je na `this`. Teraz `this` wewnątrz `addAll()` to delegat, więc podwójne liczenie znika. Wygenerowany getter wydaje jednak delegata na zewnątrz: `getSeats().add("Z1")` omija licznik (test `generatedGetterLeaksTheDelegate`).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s08 0 1`

### Krok 2: Encapsulate Collection i wąska fasada

**Zmiany:**

1. Usuwamy `getSeats()` (Safe Delete, ⌘⌦), a zamiast niego dodajemy `seats()`, które zwraca niemodyfikowalną kopię `List.copyOf(seats)` w kolejności wyboru (Encapsulate Collection).
2. Klasę oznaczamy jako `final`, żeby nikt nie mógł nadpisać `add(...)` i wprowadzić z powrotem błędu z licznikiem.
3. `addAll(...)` zapisujemy jako pętlę po własnej metodzie `add(...)`, więc kliknięcia są liczone w jednym miejscu. Wywoływanie własnej metody na `this` jest teraz bezpieczne, bo klasa jest finalna i obie metody należą do nas.

**Przed (`SeatSelection.java`):**

```java
public class SeatSelection {
    private final Set<String> seats = new LinkedHashSet<>();
    private int clicks;

    public boolean add(String seat) {
        clicks++;
        return seats.add(seat);
    }

    public boolean addAll(Collection<? extends String> more) {
        clicks += more.size();
        return seats.addAll(more);
    }

    public boolean contains(String seat) {
        return seats.contains(seat);
    }

    public int size() {
        return seats.size();
    }

    public int clicks() {
        return clicks;
    }

    public Set<String> getSeats() {
        return seats;
    }
}
```

**Po (`SeatSelection.java`):**

```java
public final class SeatSelection {
    private final Set<String> seats = new LinkedHashSet<>();
    private int clicks;

    public boolean add(String seat) {
        clicks++;
        return seats.add(seat);
    }

    public boolean addAll(Collection<? extends String> more) {
        boolean changed = false;
        for (String seat : more) {
            changed |= add(seat);
        }
        return changed;
    }

    public boolean contains(String seat) {
        return seats.contains(seat);
    }

    public int size() {
        return seats.size();
    }

    public int clicks() {
        return clicks;
    }

    public List<String> seats() {
        return List.copyOf(seats);
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** świadomie tracimy przypisywalność do `Set`, `remove`/`clear`/`retainAll` i `equals`/`hashCode` zbioru. Tę listę trzeba wypisać i uzgodnić z klientami - to nie jest zgodny zamiennik publicznego `Set`.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s08 1 2`

### Rozwiązanie i uzasadnienie

Finalna klasa z prywatnym zbiorem, jawnym API i defensywną kopią. Licznik nie zależy od szczegółów implementacji `LinkedHashSet`.

### Pułapki

- Self-use w JDK nie jest częścią kontraktu - wynik start zależy od tego, czy `HashSet.addAll` akurat woła `add`.
- Metoda fluent delegata (np. `stream()`, `subList()`) zwraca obiekt delegata, nie wrappera - zmiany omijają logikę.
- `synchronized` w wrapperze blokuje inny monitor niż delegat.
- Znikają odziedziczone `equals`/`hashCode` - zmienia się zachowanie w `HashSet<SeatSelection>`.

### Pytanie do sali

Które testy wykryłyby, że wrapper przypadkiem zwraca delegata? Spy, callback, a może test tożsamości `this`?

## Scena s09. Overriding a overloading - pułapka po Extract Superclass

**Temat ze slajdów:** 5. Pułapki języka: kto wybiera metodę i kiedy
**Pakiet:** `pl.training.workshop.m5.s09_overloading` · **Test:** `scripts/warsztat.sh test m5/s09`
**Czas:** ~10 min

### W skrócie

**Co robimy:** Po Extract Superclass `PriceList` ma przeciążenia `price(Ticket)` i `price(StudentTicket)`, a klient z `List<Ticket>` zawsze trafia w wersję bazową, więc student płaci pełną cenę. Zamieniamy przeciążenie na nadpisywane `discountPercent()` i poprawiamy `equals(Ticket)` na prawdziwe `equals(Object)`.

**Zasada:** Overriding działa dynamicznie: JVM wybiera implementację według klasy obiektu i rzutowanie tego nie wyłącza. Overloading wybiera kompilator według typu deklarowanego, a decyzja zostaje zapisana w `.class` klienta. Reguła bezpieczeństwa: zachowanie zależne od typu umieszczamy w override, a każde nadpisanie oznaczamy `@Override`.

**Efekt:** Zachowanie świadomie się zmienia: student dostaje zniżkę niezależnie od typu referencji, a `List.contains` znajduje równy bilet. Test równoważności tego nie wykrył, bo testował przez typ konkretny - dlatego testy przez typ bazowy są obowiązkowe.

### Co widzimy

Stan po Extract Superclass: `StudentTicket extends Ticket`. `PriceList` ma dwa przeciążenia `price(Ticket)` i `price(StudentTicket)`. Dopóki klient miał `List<StudentTicket>`, działało. Po migracji na `List<Ticket>` ten sam tekst `priceList.price(ticket)` wybiera `price(Ticket)`, bo przeciążenie wybiera kompilator po typie deklarowanym. Student płaci pełną cenę.

```java
public Money total(List<Ticket> tickets) {
    ...
    total = total.plus(priceList.price(ticket));   // zawsze price(Ticket)
```

Druga pułapka: `public boolean equals(Ticket other)` to przeciążenie, nie override - `List.contains` go nie widzi.

### Krok 1: Replace Overloading with Overriding

**Zmiany:**

1. W klasie `Ticket` dodajemy metodę `discountPercent()`, która zwraca 0. Od tej chwili każdy bilet sam podaje swoją zniżkę.
2. W klasie `StudentTicket` nadpisujemy `discountPercent()` i zwracamy 25 (Generate > Override Methods, ⌘N). JVM wybierze tę wersję według klasy obiektu, nawet gdy zmienna ma typ `Ticket`.
3. Metoda `PriceList.price(Ticket)` liczy teraz cenę ze zniżką odczytaną z `ticket.discountPercent()`, zamiast zwracać samą cenę bazową.
4. Przeciążenie `price(StudentTicket)` usuwamy, bo nie jest już potrzebne (Safe Delete, ⌘⌦). Klasa `Checkout` się nie zmienia: ten sam kod klienta zaczyna liczyć poprawnie.

**Przed (`PriceList.java`):**

```java
public final class PriceList {
    public Money price(Ticket ticket) {
        return ticket.basePrice();
    }

    public Money price(StudentTicket ticket) {
        return ticket.basePrice().minus(ticket.basePrice().percent(25));
    }
}
```

**Po (`PriceList.java`):**

```java
public final class PriceList {
    public Money price(Ticket ticket) {
        return ticket.basePrice().minus(ticket.basePrice().percent(ticket.discountPercent()));
    }
}
```

**Przed (`StudentTicket.java`):**

```java
public class StudentTicket extends Ticket {
    public StudentTicket(String title, Money basePrice) {
        super(title, basePrice);
    }
}
```

**Po (`StudentTicket.java`):**

```java
public class StudentTicket extends Ticket {
    public StudentTicket(String title, Money basePrice) {
        super(title, basePrice);
    }

    @Override
    public int discountPercent() {
        return 25;
    }
}
```

**Po (`Ticket.java`, nowa metoda):**

```java
public int discountPercent() {
    return 0;
}
```

(pozostałe metody klasy `Ticket` bez zmian, także błędne `equals(Ticket)`, którym zajmuje się krok 2)

**Uruchom:** `scripts/warsztat.sh test m5/s09` - `startPicksOverloadByDeclaredType` czerwony (pułapka usunięta), `overridingDispatchesOnRuntimeClass` zielony: 58.75 zamiast 65.00.
**Co powiedzieć:** dyspozycja dynamiczna wybiera implementację według klasy obiektu, a rzutowanie na nadtyp tego nie wyłącza. Przeciążenie to decyzja kompilatora, zapisana na stałe w `.class` klienta.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s09 0 1`

### Krok 2: equals(Object) z @Override

**Zmiany:**

1. W klasie `Ticket` usuwamy metodę `equals(Ticket other)`. Miała inny typ parametru niż `Object.equals(Object)`, więc była przeciążeniem i kolekcje jej nie wywoływały.
2. W jej miejsce wstawiamy `equals(Object other)` z adnotacją `@Override`, które porównuje `getClass()` oraz pola `title` i `basePrice` (Generate > equals() and hashCode(), ⌘N, szablon z `getClass()`).
3. Dodajemy `hashCode()` liczone z tych samych pól, żeby równe bilety miały ten sam skrót i działały w `HashMap` oraz `HashSet`.
4. Metoda `Checkout.alreadyInCart` się nie zmienia: `cart.contains(ticket)` samo wywołuje `equals(Object)`.

**Przed (`Ticket.java`):**

```java
public boolean equals(Ticket other) {
    return title.equals(other.title) && basePrice.equals(other.basePrice);
}
```

**Po (`Ticket.java`):**

```java
@Override
public boolean equals(Object other) {
    return other != null && getClass() == other.getClass()
            && title.equals(((Ticket) other).title) && basePrice.equals(((Ticket) other).basePrice);
}

@Override
public int hashCode() {
    return Objects.hash(title, basePrice);
}
```

(pozostałe metody klasy `Ticket` oraz klasy `PriceList`, `StudentTicket` i `Checkout` bez zmian)

**Uruchom:** test zielony - `alreadyInCart` znajduje równy bilet.
**Co powiedzieć:** `@Override` zamienia cichy błąd przeciążenia w błąd kompilacji. Warto umieszczać ją na każdym nadpisaniu. Po Pull Up metoda w podklasie może nagle zacząć nadpisywać metodę z bazy albo przestać to robić, a adnotacja to ujawni.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s09 1 2`

### Rozwiązanie i uzasadnienie

Zniżka jest zachowaniem biletu (override), a nie decyzją kalkulatora (overload). Jedno `price(Ticket)` działa poprawnie dla każdego typu deklarowanego.

### Pułapki

- Po Pull Up / Extract Superclass ten sam kod źródłowy może wybrać inne przeciążenie - testy przez typ bazowy to wykrywają, testy przez typ konkretny nie (`S09EquivalenceTest` jest zielony nawet dla start!).
- Stary `.class` klienta woła dawną sygnaturę przeciążenia, nawet gdy dodamy nowe, "lepsze".
- `equals` porównujące `instanceof` zamiast `getClass()` łamie symetrię między bazą a podklasą.

### Pytanie do sali

Dlaczego test równoważności tej sceny przechodzi dla start, mimo że start liczy źle?

## Scena s10. Ukrywanie pól i metod static

**Temat ze slajdów:** 5. Pułapki języka: kto wybiera metodę i kiedy
**Pakiet:** `pl.training.workshop.m5.s10_fieldhiding` · **Test:** `scripts/warsztat.sh test m5/s10`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `StudentTicket` redeklaruje pole `type` i statyczne `category()` z `Ticket`, więc `label()` dla studenta zwraca `"BILET: NORMAL"`. Zastępujemy dwa sloty jednym prywatnym polem ustawianym przez konstruktor bazy, a `category()` robimy metodą instancji.

**Zasada:** Pola i metody `static` nie są polimorficzne: są wiązane w czasie kompilacji według typu, w którym stoi odwołanie. Ukryte pole to dwa niezależne sloty w jednym obiekcie. Reguła: stan przekazujemy przez `super(...)`, a zachowanie zależne od obiektu musi być metodą instancji.

**Efekt:** Zachowanie świadomie się zmienia: `label()` studenta zwraca `"BILET ULGOWY: STUDENT"` bez względu na typ referencji. Znika też ryzyko, że Pull Up Field bez usunięcia deklaracji w podklasie po cichu stworzy ukrycie.

### Co widzimy

`StudentTicket` deklaruje pole `type` i statyczne `category()` o tych samych nazwach co `Ticket`. Wygląda na nadpisanie, ale to ukrycie. `label()` jest skompilowane w `Ticket`, więc dla studenta zwraca `"BILET: NORMAL"`.

```java
StudentTicket student = new StudentTicket();
Ticket sameObject = student;
student.type      // "STUDENT"
sameObject.type   // "NORMAL" - drugi slot w tym samym obiekcie
```

Testy `start...` czytają oba sloty refleksją, żeby moduł kompilował się także po naprawie na żywo.

### Krok 1: Jedno pole zamiast dwóch slotów

**Zmiany:**

1. W klasie `Ticket` publiczne pole `type` zamieniamy na prywatne i `final`, a do odczytu dodajemy metodę `type()` (Encapsulate Fields).
2. Wartość pola ustawia teraz konstruktor `protected Ticket(String type)`. Publiczny konstruktor bez parametrów przekazuje mu `"NORMAL"`, więc zwykłe `new Ticket()` działa jak dotąd.
3. W klasie `StudentTicket` usuwamy drugie pole `type` (Safe Delete, ⌘⌦), a wartość `"STUDENT"` przekazujemy do bazy przez `super("STUDENT")`. W obiekcie zostaje jedno pole zamiast dwóch.

**Przed (`Ticket.java`):**

```java
public class Ticket {
    public String type = "NORMAL";

    public static String category() {
        return "BILET";
    }

    public String label() {
        return category() + ": " + type;
    }
}
```

**Po (`Ticket.java`):**

```java
public class Ticket {
    private final String type;

    public Ticket() {
        this("NORMAL");
    }

    protected Ticket(String type) {
        this.type = type;
    }

    public String type() {
        return type;
    }

    public static String category() {
        return "BILET";
    }

    public String label() {
        return category() + ": " + type;
    }
}
```

**Przed (`StudentTicket.java`):**

```java
public class StudentTicket extends Ticket {
    public String type = "STUDENT";

    public static String category() {
        return "BILET ULGOWY";
    }
}
```

**Po (`StudentTicket.java`):**

```java
public class StudentTicket extends Ticket {
    public StudentTicket() {
        super("STUDENT");
    }

    public static String category() {
        return "BILET ULGOWY";
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m5/s10` - testy `start...` czerwone po naprawie start, `step1FixesFieldButStaticIsStillHidden` zielony: `"BILET: STUDENT"`.
**Co powiedzieć:** pole ukryte to dwa niezależne sloty. Który zobaczysz, zależy od typu referencji. Stan przekazujemy przez konstruktor, a nie redeklarujemy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s10 0 1`

### Krok 2: category() jako metoda instancji

**Zmiany:**

1. W klasie `Ticket` usuwamy słowo `static` z metody `category()`. Staje się ona metodą instancji, którą podklasa może nadpisać (IntelliJ podpowiada też "Make not static", ⌥⏎).
2. W klasie `StudentTicket` robimy to samo i dodajemy `@Override`, żeby kompilator potwierdził, że metoda naprawdę coś nadpisuje.
3. Treść `label()` się nie zmienia, ale wywołanie `category()` w jej wnętrzu wybiera teraz wersję według klasy obiektu.

**Przed (`Ticket.java`):**

```java
public static String category() {
    return "BILET";
}

public String label() {
    return category() + ": " + type;
}
```

**Po (`Ticket.java`):**

```java
public String category() {
    return "BILET";
}

public String label() {
    return category() + ": " + type;
}
```

**Przed (`StudentTicket.java`):**

```java
public static String category() {
    return "BILET ULGOWY";
}
```

**Po (`StudentTicket.java`):**

```java
@Override
public String category() {
    return "BILET ULGOWY";
}
```

(pole `type`, konstruktory i metoda `type()` bez zmian)

**Uruchom:** test zielony: `"BILET ULGOWY: STUDENT"` bez względu na typ referencji.
**Co powiedzieć:** metody statyczne są wiązane w czasie kompilacji według typu, w którym stoi wywołanie. Jeśli zachowanie ma zależeć od obiektu, musi być metodą instancji.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s10 1 2`

### Rozwiązanie i uzasadnienie

Jedno prywatne pole, jedna polimorficzna metoda. `label()` daje ten sam wynik dla `Ticket t = new StudentTicket()` i `StudentTicket s`.

### Pułapki

- Pull Up Field bez usunięcia deklaracji w podklasie tworzy ukrycie zamiast przeniesienia.
- `static synchronized` blokuje obiekt `Class` typu deklarującego - Pull Up takiej metody zmienia monitor (dwie podklasy zaczynają dzielić jedną blokadę).
- Wywołanie statycznej metody przez instancję (`ticket.category()`) kompiluje się z ostrzeżeniem i myli czytelnika.

### Pytanie do sali

Gdzie w waszym kodzie są stałe `public static final` redeklarowane w podklasach? Czy ktoś czyta je przez typ bazowy?

## Scena s11. Konstruktor wołający metodę nadpisywalną

**Temat ze slajdów:** 5. Pułapki języka: konstruktor i zamknięta hierarchia
**Pakiet:** `pl.training.workshop.m5.s11_constructorcall` · **Test:** `scripts/warsztat.sh test m5/s11`
**Czas:** ~8 min

### W skrócie

**Co robimy:** Konstruktor `Ticket` woła nadpisywalne `describe()`, a `VipTicket` czyta w nim pole, które nie jest jeszcze przypisane, więc etykieta na zawsze zawiera `null`. Najpierw naprawiamy lokalnie prologiem konstruktora z Javy 25, potem strukturalnie: etykieta liczona na żądanie.

**Zasada:** Konstruktor bazy wykonuje się przed przypisaniem pól podklasy, więc wywołany z niego override widzi obiekt w połowie zbudowany. Java 25 pozwala przypisać pola przed `super(...)`, ale to naprawa lokalna, o której każda podklasa musi pamiętać. Reguła: konstruktor tylko przypisuje pola i nie woła metod nadpisywalnych.

**Efekt:** Zachowanie świadomie się zmienia: etykieta VIP zawiera salonik, a poprawność nie zależy od kolejności inicjalizacji. Ostrzeżenie `this-escape` znika, a kosztem jest liczenie etykiety przy każdym wywołaniu zamiast raz w konstruktorze.

### Co widzimy

Konstruktor `Ticket` zapamiętuje etykietę, wołając `describe()`. `VipTicket` nadpisuje `describe()` i używa pola `lounge`, które w tym momencie jest jeszcze `null` - konstruktor bazy kończy się, zanim podklasa przypisze swoje pola.

```java
public Ticket(String seat) {
    this.seat = seat;
    this.label = describe();       // javac -Xlint:this-escape ostrzega
}
```

`new VipTicket("K12", "Salonik A").label()` zwraca `"Miejsce K12 (VIP: null)"` - na zawsze, bo wynik jest w polu `final`.

### Krok 1: Szybka naprawa - prolog konstruktora (Java 25)

**Zmiany:**

1. W konstruktorze `VipTicket` przenosimy przypisanie `this.lounge = lounge` przed wywołanie `super(seat)`. Robimy to ręcznie; Java 25 (JEP 513) pozwala przypisać własne pola w prologu konstruktora.
2. Dzięki temu pole `lounge` ma już wartość, gdy konstruktor `Ticket` woła `describe()`, i etykieta zawiera nazwę saloniku.
3. Klasy `Ticket` nie zmieniamy, więc jej konstruktor nadal woła metodę nadpisywalną.

**Przed (`VipTicket.java`):**

```java
public class VipTicket extends Ticket {
    private final String lounge;

    public VipTicket(String seat, String lounge) {
        super(seat);
        this.lounge = lounge;
    }

    @Override
    protected String describe() {
        return super.describe() + " (VIP: " + lounge + ")";
    }
}
```

**Po (`VipTicket.java`):**

```java
public class VipTicket extends Ticket {
    private final String lounge;

    public VipTicket(String seat, String lounge) {
        this.lounge = lounge;
        super(seat);
    }

    @Override
    protected String describe() {
        return super.describe() + " (VIP: " + lounge + ")";
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m5/s11` - `startSubclassSeesUninitializedField` czerwony (pułapka usunięta), pozostałe zielone.
**Co powiedzieć:** naprawa działa, ale jest lokalna i krucha: każda następna podklasa musi pamiętać o kolejności. Ostrzeżenie `this-escape` w `Ticket` zostaje.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s11 0 1`

### Krok 2: Konstruktor bez wywołań nadpisywalnych

**Zmiany:**

1. W klasie `Ticket` usuwamy pole `label` i jego przypisanie w konstruktorze (Replace Field with Query; w IntelliJ: Inline na polu, ⌥⌘N). Konstruktor tylko zapisuje `seat`.
2. Metoda `label()` wywołuje teraz `describe()` w chwili, gdy ktoś prosi o etykietę, czyli po zakończeniu budowania obiektu.
3. W klasie `VipTicket` przywracamy zwykłą kolejność: najpierw `super(seat)`, potem przypisanie pola. Kolejność nie ma już wpływu na wynik.

**Przed (`Ticket.java`):**

```java
public class Ticket {
    private final String seat;
    private final String label;

    public Ticket(String seat) {
        this.seat = seat;
        this.label = describe();
    }

    protected String describe() {
        return "Miejsce " + seat;
    }

    public final String label() {
        return label;
    }
}
```

**Po (`Ticket.java`):**

```java
public class Ticket {
    private final String seat;

    public Ticket(String seat) {
        this.seat = seat;
    }

    protected String describe() {
        return "Miejsce " + seat;
    }

    public final String label() {
        return describe();
    }
}
```

**Przed (`VipTicket.java`):**

```java
public VipTicket(String seat, String lounge) {
    this.lounge = lounge;
    super(seat);
}
```

**Po (`VipTicket.java`):**

```java
public VipTicket(String seat, String lounge) {
    super(seat);
    this.lounge = lounge;
}
```

**Uruchom:** test zielony. Ostrzeżenie `this-escape` znika z Build.
**Co powiedzieć:** etykieta jest liczona na żądanie, gdy obiekt jest w pełni zbudowany. Poprawność nie zależy od kolejności inicjalizacji. Inne naprawy: przekazanie wyliczonej wartości przez parametr konstruktora albo fabryka, która woła metodę po `new`.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s11 1 2`

### Rozwiązanie i uzasadnienie

Konstruktor bazy tylko przypisuje pola. Wszystko, co może być nadpisane, wykonuje się po zakończeniu konstrukcji.

### Pułapki

- Pull Up metody, którą ktoś potem wywoła z konstruktora bazy "bo tak wygodnie".
- Pole z inicjalizatorem (`private final String lounge = ...`) też jest przypisywane po `super(...)` - chyba że to stała kompilacji, wtedy działa "przypadkiem".
- Podklasa nie może przypisać odziedziczonego pola `final` - trzeba je przekazać przez konstruktor bazy.

### Pytanie do sali

Czy włączylibyście `-Xlint:this-escape -Werror` w buildzie legacy? Ile ostrzeżeń byście dostali?

## Scena s12. Generyki i metody bridge

**Temat ze slajdów:** 5. Pułapki języka: konstruktor i zamknięta hierarchia
**Pakiet:** `pl.training.workshop.m5.s12_bridgemethods` · **Test:** `scripts/warsztat.sh test m5/s12`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `RuleRegistry` rejestruje reguły cenowe refleksją, po typie parametru każdej metody `apply`. Po wydzieleniu generycznego `PriceRule<T>` kompilator dodaje syntetyczną metodę bridge i rejestr się psuje, więc najpierw ją filtrujemy, a potem zastępujemy refleksję jawnym `ticketType()`.

**Zasada:** Po erasure `apply(T)` staje się `apply(Ticket)`, więc dla implementacji z konkretnym `T` kompilator generuje metodę bridge z rzutowaniem. Źródło jej nie pokazuje, ale widzą ją refleksja, `javap` i stack trace. Reguła: kod iterujący po `getDeclaredMethods()` musi filtrować `isBridge()`, a najlepiej zastąpić go jawnym kontraktem.

**Efekt:** Rejestr nie używa refleksji, więc metody syntetyczne przestają mieć znaczenie, a brak reguły kończy się czytelnym `IllegalStateException`. Każda reguła musi teraz dodatkowo deklarować swój typ biletu.

### Co widzimy

Reguły cenowe `StandardRule` i `StudentRule` nie mają wspólnego typu. `RuleRegistry` znajduje je refleksją: każda metoda o nazwie `apply` rejestruje regułę pod typem swojego parametru.

```java
for (Method method : rule.getClass().getDeclaredMethods()) {
    if (method.getName().equals("apply")) {
        this.rules.put(method.getParameterTypes()[0], rule);
    }
}
```

Działa, dopóki w klasie reguły jest dokładnie jedna metoda `apply`. Typy biletów (`Ticket`, `StandardTicket`, `StudentTicket`) są stabilnym kontraktem sceny.

### Krok 1: Extract Interface generycznej roli (i naprawa refleksji)

**Zmiany:**

1. Z klasy `StudentRule` wydzielamy interfejs `PriceRule` z metodą `apply` (Extract Interface), a potem ręcznie dodajemy mu parametr typu: `PriceRule<T extends Ticket>`.
2. `StudentRule` implementuje `PriceRule<StudentTicket>`, a `StandardRule` implementuje `PriceRule<StandardTicket>`. Treść metod `apply` się nie zmienia.
3. Uruchamiamy test i widzimy, że jest czerwony: `supportedTypes()` zwraca także `"Ticket"`. Kompilator dodał do każdej reguły syntetyczną metodę `apply(Ticket)`. Widać ją w wyniku `javap -p` i w teście `genericInterfaceAddsSyntheticBridgeMethod`.
4. W konstruktorze `RuleRegistry` dopisujemy warunek `&& !method.isBridge()`, żeby rejestr pomijał metody dodane przez kompilator.

**Po (`PriceRule.java`, nowy plik):**

```java
public interface PriceRule<T extends Ticket> {
    Money apply(T ticket);
}
```

**Przed (`StudentRule.java`):**

```java
public final class StudentRule {
    public Money apply(StudentTicket ticket) {
        return ticket.basePrice().minus(ticket.basePrice().percent(25));
    }
}
```

**Po (`StudentRule.java`):**

```java
public final class StudentRule implements PriceRule<StudentTicket> {
    @Override
    public Money apply(StudentTicket ticket) {
        return ticket.basePrice().minus(ticket.basePrice().percent(25));
    }
}
```

**Przed (`StandardRule.java`):**

```java
public final class StandardRule {
    public Money apply(StandardTicket ticket) {
        return ticket.basePrice();
    }
}
```

**Po (`StandardRule.java`):**

```java
public final class StandardRule implements PriceRule<StandardTicket> {
    @Override
    public Money apply(StandardTicket ticket) {
        return ticket.basePrice();
    }
}
```

**Przed (`RuleRegistry.java`):**

```java
public RuleRegistry(Object... rules) {
    for (Object rule : rules) {
        for (Method method : rule.getClass().getDeclaredMethods()) {
            if (method.getName().equals("apply")) {
                this.rules.put(method.getParameterTypes()[0], rule);
            }
        }
    }
}
```

**Po (`RuleRegistry.java`):**

```java
public RuleRegistry(Object... rules) {
    for (Object rule : rules) {
        for (Method method : rule.getClass().getDeclaredMethods()) {
            if (method.getName().equals("apply") && !method.isBridge()) {
                this.rules.put(method.getParameterTypes()[0], rule);
            }
        }
    }
}
```

(pozostałe metody `RuleRegistry` bez zmian)

**Uruchom:** `scripts/warsztat.sh test m5/s12` - 10 testów zielonych.
**Co powiedzieć:** po erasure `apply(T)` to `apply(Ticket)`, więc JVM potrzebuje mostu z rzutowaniem. W kodzie źródłowym go nie widać, ale pokazują go refleksja i stack trace. Surowe wywołanie mostu z niewłaściwym biletem kończy się `ClassCastException`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s12 0 1`

### Krok 2: Jawny kontrakt zamiast refleksji

**Zmiany:**

1. Do interfejsu `PriceRule` dodajemy metodę `Class<T> ticketType()`, w której reguła wprost podaje obsługiwany typ biletu.
2. Implementujemy ją w obu regułach (Implement methods, ⌥⏎): `StandardRule` zwraca `StandardTicket.class`, a `StudentRule` zwraca `StudentTicket.class`.
3. `RuleRegistry` przyjmuje teraz `PriceRule<?>...` zamiast `Object...` i rejestruje regułę pod typem z `ticketType()`. Przeglądanie metod refleksją znika.
4. Metoda `price` zgłasza czytelny `IllegalStateException`, gdy nie ma reguły dla biletu. Regułę wywołuje prywatna metoda generyczna `apply`, która rzutuje bilet przez `ticketType().cast(ticket)`.

**Przed (`PriceRule.java`):**

```java
public interface PriceRule<T extends Ticket> {
    Money apply(T ticket);
}
```

**Po (`PriceRule.java`):**

```java
public interface PriceRule<T extends Ticket> {
    Class<T> ticketType();

    Money apply(T ticket);
}
```

**Przed (`StudentRule.java`):**

```java
public final class StudentRule implements PriceRule<StudentTicket> {
    @Override
    public Money apply(StudentTicket ticket) {
        return ticket.basePrice().minus(ticket.basePrice().percent(25));
    }
}
```

**Po (`StudentRule.java`):**

```java
public final class StudentRule implements PriceRule<StudentTicket> {
    @Override
    public Class<StudentTicket> ticketType() {
        return StudentTicket.class;
    }

    @Override
    public Money apply(StudentTicket ticket) {
        return ticket.basePrice().minus(ticket.basePrice().percent(25));
    }
}
```

**Przed (`StandardRule.java`):**

```java
public final class StandardRule implements PriceRule<StandardTicket> {
    @Override
    public Money apply(StandardTicket ticket) {
        return ticket.basePrice();
    }
}
```

**Po (`StandardRule.java`):**

```java
public final class StandardRule implements PriceRule<StandardTicket> {
    @Override
    public Class<StandardTicket> ticketType() {
        return StandardTicket.class;
    }

    @Override
    public Money apply(StandardTicket ticket) {
        return ticket.basePrice();
    }
}
```

**Przed (`RuleRegistry.java`):**

```java
private final Map<Class<?>, Object> rules = new HashMap<>();

public RuleRegistry(Object... rules) {
    for (Object rule : rules) {
        for (Method method : rule.getClass().getDeclaredMethods()) {
            if (method.getName().equals("apply") && !method.isBridge()) {
                this.rules.put(method.getParameterTypes()[0], rule);
            }
        }
    }
}

public Money price(Ticket ticket) {
    Object rule = rules.get(ticket.getClass());
    try {
        return (Money) rule.getClass().getMethod("apply", ticket.getClass()).invoke(rule, ticket);
    } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
        throw new IllegalStateException("brak reguły dla " + ticket.getClass().getSimpleName(), e);
    }
}
```

**Po (`RuleRegistry.java`):**

```java
private final Map<Class<?>, PriceRule<?>> rules = new HashMap<>();

public RuleRegistry(PriceRule<?>... rules) {
    for (PriceRule<?> rule : rules) {
        this.rules.put(rule.ticketType(), rule);
    }
}

public Money price(Ticket ticket) {
    PriceRule<?> rule = rules.get(ticket.getClass());
    if (rule == null) {
        throw new IllegalStateException("brak reguły dla " + ticket.getClass().getSimpleName());
    }
    return apply(rule, ticket);
}

private static <T extends Ticket> Money apply(PriceRule<T> rule, Ticket ticket) {
    return rule.apply(rule.ticketType().cast(ticket));
}
```

(metody `supportedTypes()` i `standard()` bez zmian)

**Uruchom:** test zielony, brak ostrzeżeń `unchecked`.
**Co powiedzieć:** zgadywanie typu z sygnatury metody zastąpiliśmy jawnym kontraktem. Brak reguły to czytelny `IllegalStateException`, a nie `NullPointerException` z refleksji.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s12 1 2`

### Rozwiązanie i uzasadnienie

`PriceRule<T>` z `ticketType()`. Rejestr nie używa refleksji, więc metody syntetyczne nie mają znaczenia.

### Pułapki

- Metody bridge pojawiają się też przy kowariantnym typie zwracanym i przy `Comparable<Ticket>` (`compareTo(Object)`).
- Przeniesienie metody w hierarchii generycznej (Pull Up do bazy z innym parametrem typu) zmienia, gdzie i czy powstaje bridge - kod szukający metod po nazwie widzi co innego.
- Frameworki (AOP, walidacja, mapowanie) zwykle filtrują `isBridge()`/`isSynthetic()` - własny kod legacy często nie.

### Pytanie do sali

Gdzie w waszym systemie ktoś iteruje po `getDeclaredMethods()` i czy filtruje metody syntetyczne?

## Scena s13. Hierarchie sealed i wyczerpujący switch

**Temat ze slajdów:** 5. Pułapki języka: konstruktor i zamknięta hierarchia
**Pakiet:** `pl.training.workshop.m5.s13_sealed` · **Test:** `scripts/warsztat.sh test m5/s13`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Otwarta hierarchia biletów i łańcuch `instanceof` z cichym `return 0` sprawiają, że nowy typ biletu nie dostaje zniżki bez żadnego ostrzeżenia. Zamykamy hierarchię przez `sealed`, zamieniamy łańcuch na wyczerpujący `switch` bez `default` i dodajemy bilet dziecięcy.

**Zasada:** `sealed` z `permits` zamyka listę bezpośrednich podtypów w jednym miejscu, a `switch` bez `default` pozwala kompilatorowi sprawdzić, czy obsłużono wszystkie warianty. Działa to tylko przy rekompilacji: stary skompilowany `switch` z nowym wariantem rzuci `MatchException`. `default` wyłącza sprawdzanie wyczerpania.

**Efekt:** Zachowanie świadomie się zmienia: obce typy biletów nie przejdą, a nowy wariant bez obsługi to błąd kompilacji zamiast cichego zera. Kosztem jest zamknięcie hierarchii dla implementacji spoza repozytorium i ryzyko `MatchException` w osobno budowanych modułach.

### Co widzimy

Otwarta hierarchia `Ticket` z rekordami `StandardTicket`, `StudentTicket`, `SeniorTicket` i kalkulator z łańcuchem `instanceof` zakończonym cichym `return 0`.

```java
if (ticket instanceof StudentTicket) {
    return 25;
} else if (ticket instanceof SeniorTicket) {
    return 30;
}
return 0;
```

`startSilentlyGivesUnknownTicketNoDiscount` dopisuje w runtime nowy typ biletu (dziecięcy, 40%) - dostaje 0% zniżki bez żadnego ostrzeżenia.

### Krok 1: sealed permits

**Zmiany:**

1. Interfejs `Ticket` dostaje słowo `sealed` i listę `permits` z trzema rekordami: `StandardTicket`, `StudentTicket`, `SeniorTicket` (Seal class, ⌥⏎; IntelliJ sam wypełnia listę znalezionymi implementacjami).
2. Rekordów nie zmieniamy. Są z natury `final`, więc spełniają wymaganie, by podtyp typu `sealed` był `final`, `sealed` albo `non-sealed`.
3. Kalkulator `PriceCalculator` zostaje z łańcuchem `instanceof`; poprawimy go w kroku 2.

**Przed (`Ticket.java`):**

```java
public interface Ticket {
    Money basePrice();
}
```

**Po (`Ticket.java`):**

```java
public sealed interface Ticket permits StandardTicket, StudentTicket, SeniorTicket {
    Money basePrice();
}
```

**Uruchom:** `scripts/warsztat.sh test m5/s13` - `startSilently...` czerwony po naprawie start (obcy typ nie przejdzie), reszta zielona.
**Co powiedzieć:** lista wariantów jest teraz zamknięta i zapisana w jednym miejscu. Samo `sealed` nie naprawia kalkulatora - łańcuch `if` nie jest wyczerpujący.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s13 0 1`

### Krok 2: Wyczerpujący switch z pattern matching

**Zmiany:**

1. W metodzie `PriceCalculator.discountPercent` zamieniamy łańcuch `instanceof` na wyrażenie `switch` po typie biletu (Replace 'if' with 'switch', ⌥⏎).
2. Usuwamy gałąź `default` i wymieniamy jawnie każdy wariant, także `case StandardTicket _` ze zniżką 0. Dzięki temu kompilator sprawdza, czy obsłużyliśmy wszystkie typy biletów.

**Przed (`PriceCalculator.java`):**

```java
public int discountPercent(Ticket ticket) {
    if (ticket instanceof StudentTicket) {
        return 25;
    } else if (ticket instanceof SeniorTicket) {
        return 30;
    }
    return 0;
}
```

**Po (`PriceCalculator.java`):**

```java
public int discountPercent(Ticket ticket) {
    return switch (ticket) {
        case StandardTicket _ -> 0;
        case StudentTicket _ -> 25;
        case SeniorTicket _ -> 30;
    };
}
```

(metoda `price` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** bez `default` kompilator sprawdza wyczerpanie. Każdy wariant jest wymieniony jawnie, także ten z zerową zniżką.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s13 1 2`

### Krok 3: Nowy typ biletu wymusza obsługę

**Zmiany:**

1. Tworzymy rekord `ChildTicket` (bilet dziecięcy) i dopisujemy go do listy `permits` w interfejsie `Ticket`.
2. `PriceCalculator` przestaje się kompilować z komunikatem "the switch expression does not cover all possible input values". Kompilator sam wskazuje miejsce, które trzeba uzupełnić.
3. W `switch` dodajemy gałąź `case ChildTicket _` ze zniżką 40 (Create missing branch, ⌥⏎).

**Po (`ChildTicket.java`, nowy plik):**

```java
public record ChildTicket(Money basePrice) implements Ticket {
}
```

**Przed (`Ticket.java`):**

```java
public sealed interface Ticket permits StandardTicket, StudentTicket, SeniorTicket {
    Money basePrice();
}
```

**Po (`Ticket.java`):**

```java
public sealed interface Ticket permits StandardTicket, StudentTicket, SeniorTicket, ChildTicket {
    Money basePrice();
}
```

**Przed (`PriceCalculator.java`):**

```java
public int discountPercent(Ticket ticket) {
    return switch (ticket) {
        case StandardTicket _ -> 0;
        case StudentTicket _ -> 25;
        case SeniorTicket _ -> 30;
    };
}
```

**Po (`PriceCalculator.java`):**

```java
public int discountPercent(Ticket ticket) {
    return switch (ticket) {
        case StandardTicket _ -> 0;
        case StudentTicket _ -> 25;
        case SeniorTicket _ -> 30;
        case ChildTicket _ -> 40;
    };
}
```

**Uruchom:** test zielony: bilet dziecięcy z ceną bazową 25.00 kosztuje 15.00.
**Co powiedzieć:** to jest cała wartość `sealed`: nowy wariant zamienia ciche błędy w błędy kompilacji. Ale tylko przy rekompilacji - test `oldExhaustiveSwitchThrowsMatchExceptionForNewVariant` uruchamia `PriceCalculator` skompilowany ze step2 z hierarchią ze step3. Klasy łączą się bez błędu, a `switch` rzuca `MatchException` dopiero przy nowym bilecie.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m5/s13 2 3`

### Rozwiązanie i uzasadnienie

`sealed` + wyczerpujący `switch` bez `default`. Wariant dodany w źródle jest obsłużony, bo inaczej build się nie uda.

### Pułapki

- `default` w `switch` po typie `sealed` wyłącza sprawdzanie wyczerpania - wracamy do cichego błędu.
- `permits` obejmuje tylko bezpośrednie podtypy. Pośrednia nadklasa (Extract Superclass w środku hierarchii) zmienia oba poziomy.
- Nowy wariant jest zgodny binarnie, ale stare skompilowane `switch`e rzucą `MatchException` - dotyczy wtyczek i modułów budowanych osobno.

### Pytanie do sali

Kiedy otwarta hierarchia jest lepsza niż `sealed`? Kto w waszym systemie dopisuje implementacje spoza repozytorium?

## Scena s14. Współdzielenie implementacji a podtypowanie

**Temat ze slajdów:** 5. Dziedziczenie to obietnica, a nie sposób na wspólny kod; 5.7. Kompozycja: co się przy tym zmienia
**Pakiet:** `pl.training.workshop.m5.s14_reuse` · **Test:** `scripts/warsztat.sh test m5/s14`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `CorporateAccount` dziedziczy po `LoyaltyAccount` tylko po to, by nie pisać drugi raz naliczania punktów, i blokuje wyjątkiem wymianę punktów na bilet. Wydzielamy logikę punktów do `PointsLedger`, zrywamy dziedziczenie, a raportowi dajemy wspólną rolę `PointsHolder`.

**Zasada:** Wspólny kod uzasadnia współpracownika, a dziedziczenie dopiero wspólny kontrakt. Podtyp musi móc wystąpić wszędzie tam, gdzie nadtyp, więc override rzucający `UnsupportedOperationException` to podręcznikowy sygnał złamanej substytucji. Zgodna sygnatura nie dowodzi zastępowalności.

**Efekt:** Implementację współdzieli kompozycja, a kontrakt - interfejs, więc operacji, której nie da się wykonać, po prostu nie ma. Klienci, którzy przyjmowali `LoyaltyAccount` i dostawali konto firmowe, przestaną się kompilować i każdego trzeba przejrzeć.

### Co widzimy

`CorporateAccount extends LoyaltyAccount` tylko po to, by nie pisać drugi raz naliczania punktów (1 pkt za pełne 10.00). Firma zbiera punkty do rocznego rabatu i nie wymienia ich na bilety, więc odziedziczoną operację blokuje wyjątkiem.

```java
@Override
public boolean redeemFreeTicket() {
    throw new UnsupportedOperationException("konto firmowe nie wymienia punktów na bilety");
}
```

Zgodna sygnatura nie dowodzi zastępowalności: każdy klient `LoyaltyAccount` może dostać ten obiekt i wybuchnąć.

### Krok 1: Extract Delegate - współdzielona implementacja

**Zmiany:**

1. Z klasy `LoyaltyAccount` wydzielamy klasę `PointsLedger`, która przechowuje liczbę punktów (Extract > Delegate). Przechodzi do niej pole `points` i naliczanie punktów w `earn`.
2. Sprawdzenie salda i odjęcie punktów z `redeemFreeTicket()` trafia do metody `spend(int amount)`. Liczba 100 jest teraz argumentem, więc `PointsLedger` nie wie nic o darmowych biletach.
3. `LoyaltyAccount` dostaje pole `ledger` i przekazuje do niego wywołania `earn`, `redeemFreeTicket` i `points`. Publiczne metody klasy zostają takie same, dlatego `CorporateAccount` i `LoyaltyReport` się nie zmieniają.

**Po (`PointsLedger.java`, nowy plik):**

```java
public final class PointsLedger {
    private int points;

    public void earn(Money paidForTickets) {
        points += paidForTickets.amount().divideToIntegralValue(BigDecimal.TEN).intValue();
    }

    public boolean spend(int amount) {
        if (points < amount) {
            return false;
        }
        points -= amount;
        return true;
    }

    public int points() {
        return points;
    }
}
```

**Przed (`LoyaltyAccount.java`):**

```java
public class LoyaltyAccount {
    private final String owner;
    private int points;

    public LoyaltyAccount(String owner) {
        this.owner = owner;
    }

    public void earn(Money paidForTickets) {
        points += paidForTickets.amount().divideToIntegralValue(BigDecimal.TEN).intValue();
    }

    public boolean redeemFreeTicket() {
        if (points < 100) {
            return false;
        }
        points -= 100;
        return true;
    }

    public String owner() {
        return owner;
    }

    public int points() {
        return points;
    }
}
```

**Po (`LoyaltyAccount.java`):**

```java
public class LoyaltyAccount {
    private final String owner;
    private final PointsLedger ledger = new PointsLedger();

    public LoyaltyAccount(String owner) {
        this.owner = owner;
    }

    public void earn(Money paidForTickets) {
        ledger.earn(paidForTickets);
    }

    public boolean redeemFreeTicket() {
        return ledger.spend(100);
    }

    public String owner() {
        return owner;
    }

    public int points() {
        return ledger.points();
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m5/s14` - 12 testów zielonych.
**Co powiedzieć:** kod, który chcieliśmy współdzielić, ma teraz własną klasę. Reużycie nie wymaga już dziedziczenia - można go użyć z dowolnego miejsca.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s14 0 1`

### Krok 2: Konto firmowe przez kompozycję + rola dla raportu

**Zmiany:**

1. Z klasy `LoyaltyAccount` wydzielamy interfejs `PointsHolder` z metodami `owner()` i `points()` (Extract Interface). To jedyna część kontraktu, która jest prawdziwa dla obu kont.
2. `CorporateAccount` przestaje dziedziczyć po `LoyaltyAccount` i implementuje `PointsHolder`. Dostaje własne pola `company` i `ledger` oraz metody `earn`, `owner` i `points` (w IntelliJ można zacząć od Replace Inheritance with Delegation).
3. Metoda `redeemFreeTicket()` znika z `CorporateAccount`, więc nie ma już operacji, która tylko rzuca wyjątek.
4. `LoyaltyReport.line` przyjmuje `PointsHolder`, dzięki czemu raport obsługuje oba rodzaje kont. Obie klasy kont oznaczamy jako `final`, bo nikt już po nich nie dziedziczy.

**Po (`PointsHolder.java`, nowy plik):**

```java
public interface PointsHolder {
    String owner();

    int points();
}
```

**Przed (`CorporateAccount.java`):**

```java
public class CorporateAccount extends LoyaltyAccount {
    public CorporateAccount(String company) {
        super(company);
    }

    @Override
    public boolean redeemFreeTicket() {
        throw new UnsupportedOperationException("konto firmowe nie wymienia punktów na bilety");
    }
}
```

**Po (`CorporateAccount.java`):**

```java
public final class CorporateAccount implements PointsHolder {
    private final String company;
    private final PointsLedger ledger = new PointsLedger();

    public CorporateAccount(String company) {
        this.company = company;
    }

    public void earn(Money paidForTickets) {
        ledger.earn(paidForTickets);
    }

    @Override
    public String owner() {
        return company;
    }

    @Override
    public int points() {
        return ledger.points();
    }
}
```

**Przed (`LoyaltyAccount.java`):**

```java
public class LoyaltyAccount {
    private final String owner;

    public String owner() {
        return owner;
    }

    public int points() {
        return ledger.points();
    }
```

**Po (`LoyaltyAccount.java`):**

```java
public final class LoyaltyAccount implements PointsHolder {
    private final String owner;

    @Override
    public String owner() {
        return owner;
    }

    @Override
    public int points() {
        return ledger.points();
    }
```

**Przed (`LoyaltyReport.java`):**

```java
public String line(LoyaltyAccount account) {
    return account.owner() + ": " + account.points() + " pkt";
}
```

**Po (`LoyaltyReport.java`):**

```java
public String line(PointsHolder account) {
    return account.owner() + ": " + account.points() + " pkt";
}
```

(w `LoyaltyAccount` pominięto pole `ledger`, konstruktor oraz metody `earn` i `redeemFreeTicket`, które się nie zmieniły)

**Uruchom:** test zielony. `S14SolutionTest` sprawdza, że `CorporateAccount` nie jest `LoyaltyAccount` i nie ma `redeemFreeTicket`.
**Co powiedzieć:** wspólny kontrakt (właściciel i saldo) jest prawdziwy dla obu kont, więc tu podtypowanie jest uczciwe. Operacji, której nie da się wykonać, po prostu nie ma - nie trzeba jej blokować.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s14 1 2`

### Rozwiązanie i uzasadnienie

Implementację współdzieli `PointsLedger` (kompozycja), kontrakt - `PointsHolder` (interfejs). Dziedziczenia po klasie nie ma już w tej scenie, bo nie było potrzebne.

### Pułapki

- `UnsupportedOperationException` w override to podręcznikowy sygnał złamanej substytucji (tak samo `ReadOnlyAccount.withdraw`).
- Klienci, którzy przyjmowali `LoyaltyAccount` i dostawali konto firmowe, przestaną się kompilować - dobrze, każdy z nich trzeba przejrzeć.
- Wydzielony współpracownik nie powinien wiedzieć, kto go używa (żadnych `if (owner instanceof ...)`).

### Pytanie do sali

Pytania ze slajdów o hierarchii jako części zachowania: czy te klasy mają ten sam kod, czy są wariantami jednego pojęcia? Jaka jest odpowiedź dla każdej pary w tej scenie?

## Scena s15. Zgodność binarna, refleksja i adnotacje

**Temat ze slajdów:** 5. Hierarchia bywa formatem danych i publicznym API
**Pakiet:** `pl.training.workshop.m5.s15_compatibility` · **Test:** `scripts/warsztat.sh test m5/s15`
**Czas:** ~15 min

### W skrócie

**Co robimy:** Biblioteka kasowa ma eksporter szukający adnotacji `@Column` przez `getDeclaredMethods()` i API używane przez skompilowane wtyczki partnerów. Zabezpieczamy refleksję, wciągamy `price()` do bazy, uogólniamy parametr `quote` i przywracamy stary deskryptor przestarzałym przeciążeniem.

**Zasada:** Zgodność ma kilka warstw: zachowanie, źródło, binaria, refleksja, serializacja i integracje - i każda wymaga osobnego sprawdzenia. Pull Up jest zwykle zgodny binarnie dla wywołań, ale zmienia typ deklarujący widoczny dla refleksji, a zmiana typu parametru zmienia deskryptor JVM. Pełny build sprawdza tylko zgodność źródłową.

**Efekt:** Eksport działa po przesunięciu metody, `quote` przyjmuje każdy bilet, a stare wtyczki działają dzięki przeciążeniu delegującemu. Przestarzała metoda zostaje na okres przejściowy, a jej usunięcie to osobna, zapowiedziana zmiana łamiąca.

### Co widzimy

Biblioteka kasowa: `StandardTicket` i `StudentTicket` deklarują własne `price()` z adnotacją `@Column("cena")`. `TicketExporter` szuka kolumn przez `getDeclaredMethods()` klasy runtime. `BoxOfficeApi.quote(StudentTicket)` jest używane przez **skompilowane** wtyczki partnerów. Ta scena jest nietypowa: główną demonstracją jest `S15SolutionTest`, który przez `javax.tools` kompiluje wtyczkę przeciw jednej wersji API (pliki wariantu z pakietem podmienionym na `api`) i uruchamia ją z inną - jak podmiana JAR-a na serwerze.

```java
for (Method m : ticket.getClass().getDeclaredMethods())   // tylko klasa runtime
```

### Krok 1: Przygotowanie refleksji przed ruchem w hierarchii

**Zmiany:**

1. W metodzie `TicketExporter.export` zamieniamy `getDeclaredMethods()` na `getMethods()`. Pierwsza zwraca tylko metody zadeklarowane w klasie obiektu, druga wszystkie metody publiczne, także odziedziczone.
2. Wynik eksportu się nie zmienia, bo `price()` jest jeszcze w podklasach. Przygotowujemy eksporter na krok 2, w którym ta metoda przejdzie do klasy bazowej.

**Przed (`TicketExporter.java`):**

```java
public String export(Ticket ticket) {
    StringBuilder row = new StringBuilder(ticket.title());
    Method[] candidates = ticket.getClass().getDeclaredMethods();
    Arrays.stream(candidates)
            .filter(method -> method.isAnnotationPresent(Column.class))
            .sorted(Comparator.comparing((Method m) -> m.getAnnotation(Column.class).value()))
            .forEach(method -> row.append(';')
                    .append(method.getAnnotation(Column.class).value())
                    .append('=')
                    .append(read(method, ticket)));
    return row.toString();
}
```

**Po (`TicketExporter.java`):**

```java
public String export(Ticket ticket) {
    StringBuilder row = new StringBuilder(ticket.title());
    Method[] candidates = ticket.getClass().getMethods();
    Arrays.stream(candidates)
            .filter(method -> method.isAnnotationPresent(Column.class))
            .sorted(Comparator.comparing((Method m) -> m.getAnnotation(Column.class).value()))
            .forEach(method -> row.append(';')
                    .append(method.getAnnotation(Column.class).value())
                    .append('=')
                    .append(read(method, ticket)));
    return row.toString();
}
```

**Uruchom:** `scripts/warsztat.sh test m5/s15` - 20 testów zielonych.
**Co powiedzieć:** kod szukający metod po nazwie albo adnotacji to ukryty kontrakt na typ deklarujący. Zabezpieczamy go przed ruchem, a nie po awarii.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s15 0 1`

### Krok 2: Pull Up price() z adnotacją

**Zmiany:**

1. Ciała `price()` w `StandardTicket` i `StudentTicket` są różne, więc najpierw wydzielamy z nich procent zniżki do metody `discountPercent()` (Extract Method, ⌥⌘M).
2. Metodę `price()` razem z adnotacją `@Column("cena")` przenosimy do klasy `Ticket` (Pull Members Up) i oznaczamy jako `final`, żeby podklasy nie mogły zmienić wzoru.
3. `discountPercent()` zostaje w `Ticket` metodą abstrakcyjną. `StandardTicket` zwraca w niej 0, a `StudentTicket` 25.

**Przed (`StandardTicket.java`):**

```java
@Column("cena")
public Money price() {
    return basePrice();
}
```

**Przed (`StudentTicket.java`):**

```java
@Column("cena")
public Money price() {
    return basePrice().minus(basePrice().percent(25));
}
```

**Po (`Ticket.java`, nowe metody):**

```java
@Column("cena")
public final Money price() {
    return basePrice.minus(basePrice.percent(discountPercent()));
}

protected abstract int discountPercent();
```

**Po (`StandardTicket.java`):**

```java
@Override
protected int discountPercent() {
    return 0;
}
```

**Po (`StudentTicket.java`):**

```java
@Override
protected int discountPercent() {
    return 25;
}
```

(konstruktory, pola i pozostałe metody bez zmian)

**Uruchom:** test zielony. `pullUpIsBinaryCompatibleForCallers`: wtyczka skompilowana przeciw step1 działa z API ze step2 (JVM znajduje `StudentTicket.price()` w nadklasie). `pullUpHidesAnnotatedMethodFromDeclaredMethodsLookup`: `getDeclaredMethods()` na podklasie już nie widzi kolumny - eksporter ze start by ją zgubił.
**Co powiedzieć:** zgodność binarna dla wywołań nie oznacza zgodności refleksyjnej. `@Inherited` tu nie pomoże - działa tylko dla adnotacji klas.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s15 1 2`

### Krok 3: Generalize Parameter Type - zmiana łamiąca binarnie

**Zmiany:**

1. W metodzie `BoxOfficeApi.quote` zmieniamy typ parametru ze `StudentTicket` na `Ticket` (Change Signature, ⌘F6). API wyceni teraz każdy bilet, nie tylko studencki.
2. Cały projekt nadal się kompiluje, ale w pliku `.class` metoda ma inną sygnaturę. Wtyczki partnerów skompilowane wcześniej szukają starej.

**Przed (`BoxOfficeApi.java`):**

```java
public Money quote(StudentTicket ticket) {
    return ticket.price();
}
```

**Po (`BoxOfficeApi.java`):**

```java
public Money quote(Ticket ticket) {
    return ticket.price();
}
```

**Uruchom:** test zielony. `generalizedParameterBreaksOldBinary`: stara wtyczka dostaje `NoSuchMethodError` (deskryptor `quote(Lapi/StudentTicket;)` zniknął). `generalizedParameterIsSourceCompatible`: po rekompilacji ta sama wtyczka działa.
**Co powiedzieć:** pełny build sprawdza zgodność źródłową. Stara wtyczka, której nie przebudujemy, widzi zmianę deskryptora JVM - IDE tego nie zgłosi.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m5/s15 2 3`

### Krok 4: Przestarzałe przeciążenie delegujące

**Zmiany:**

1. Do `BoxOfficeApi` wraca metoda `quote(StudentTicket)`. Skompilowane wtyczki znów znajdują sygnaturę, której szukają.
2. Oznaczamy ją `@Deprecated(since = "2.0")`, żeby autorzy wtyczek dostali ostrzeżenie przy najbliższej kompilacji.
3. Jej ciało tylko przekazuje wywołanie do `quote((Ticket) ticket)`. Rzutowanie jest konieczne: bez niego metoda wywołałaby samą siebie.

**Przed (`BoxOfficeApi.java`):**

```java
public Money quote(Ticket ticket) {
    return ticket.price();
}
```

**Po (`BoxOfficeApi.java`):**

```java
public Money quote(Ticket ticket) {
    return ticket.price();
}

@Deprecated(since = "2.0")
public Money quote(StudentTicket ticket) {
    return quote((Ticket) ticket);
}
```

**Uruchom:** test zielony. `delegatingOverloadRestoresBinaryCompatibility`: stara wtyczka działa z API ze step4.
**Co powiedzieć:** stary deskryptor zostaje na okres przejściowy, a usunięcie to osobna, zapowiedziana zmiana łamiąca. Uwaga na przeciążenia: nowi klienci z typem `StudentTicket` wybiorą przestarzałą metodę (scena s09).
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh diff m5/s15 3 4`

### Rozwiązanie i uzasadnienie

Eksporter odporny na przesunięcia metod, `price()` w bazie, API przyjmujące `Ticket` z przejściowym przeciążeniem. Każda warstwa zgodności jest sprawdzona osobnym testem.

### Pułapki

- Zgodność binarna nie dowodzi zgodności źródłowej ani zachowania - i odwrotnie.
- Push Down, zmiana typu parametru lub wyniku, usunięcie klasy - łamią stare binaria. Pull Up, dodanie metody do klasy - zwykle nie.
- `getDeclaringClass()`, `getDeclaredMethods()`, adnotacje metod i metody bridge zmieniają się przy każdym ruchu członka.
- Narzędzia typu japicmp / revapi w CI sprawdzają zgodność binarną automatycznie.

### Pytanie do sali

Którą warstwę zgodności z tabeli na slajdzie o warstwach zgodności sprawdza wasz obecny pipeline, a której nie sprawdza żadna automatyzacja?

## Scena s16. Serializacja i proxy - hierarchia jako format danych

**Temat ze slajdów:** 5. Hierarchia bywa formatem danych i publicznym API
**Pakiet:** `pl.training.workshop.m5.s16_serializationproxy` · **Test:** `scripts/warsztat.sh test m5/s16`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Wydzielenie nadklasy z polami `title` i `seat` w serializowalnym `StudentTicket` sprawia, że stare dane czytają się bez wyjątku, ale z `null` w tych polach. Wprowadzamy Serialization Proxy z nowym UID, a dla `final` serwisu cenowego wydzielamy interfejs, żeby dało się go opakować proxy JDK.

**Zasada:** Serializacja Javy zapisuje osobny segment dla każdego poziomu hierarchii, więc przeniesienie pola zmienia format danych, a stały `serialVersionUID` nie przenosi stanu między segmentami. Serialization Proxy oddziela format od struktury klas. Dynamiczne proxy JDK opakowuje tylko interfejsy, a proxy klasowe nie ruszy klas i metod `final`.

**Efekt:** Przyszłe Pull Up i Push Down nie zmienią strumienia, a proxy audytowe działa bez usuwania `final`. Zachowanie świadomie się zmienia: stare dane są odrzucane głośno zamiast czytane z utratą pól, a ich migracja to osobne zadanie.

### Co widzimy

`StudentTicket implements Serializable` (UID 1L) z polami `title`, `seat`, `studentId`. Postać strumienia zawiera nazwę klasy i pola każdego poziomu hierarchii osobno. `TicketPricing` to klasa `final` bez interfejsu. Scena nietypowa: główną demonstracją jest `S16SolutionTest` z "plikiem .ser z v1" zamrożonym jako stała Base64 (bilet zapisany przez klasę ze start).

```java
public final class TicketPricing {
    public Money studentPrice(Money basePrice) { ... }
}
```

### Krok 1: Extract Superclass + Pull Up Field - ciche zgubienie danych

**Zmiany:**

1. Z klasy `StudentTicket` wydzielamy abstrakcyjną nadklasę `Ticket` (Extract Superclass). Przechodzą do niej pola `title` i `seat` oraz nowe metody dostępowe o tych samych nazwach.
2. `Ticket` implementuje `Serializable` i ma własne `serialVersionUID = 1L`. W `StudentTicket` zostaje pole `studentId` i dotychczasowe `serialVersionUID = 1L`.
3. Konstruktor `StudentTicket` przekazuje tytuł i miejsce przez `super(title, seat)`, a `describe()` czyta je metodami `title()` i `seat()`.

**Przed (`StudentTicket.java`):**

```java
public final class StudentTicket implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String title;
    private final String seat;
    private final String studentId;

    public StudentTicket(String title, String seat, String studentId) {
        this.title = title;
        this.seat = seat;
        this.studentId = studentId;
    }

    public String describe() {
        return title + " " + seat + " (legitymacja " + studentId + ")";
    }
}
```

**Po (`Ticket.java`, nowy plik):**

```java
public abstract class Ticket implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String title;
    private final String seat;

    protected Ticket(String title, String seat) {
        this.title = title;
        this.seat = seat;
    }

    public String title() {
        return title;
    }

    public String seat() {
        return seat;
    }
}
```

**Po (`StudentTicket.java`):**

```java
public final class StudentTicket extends Ticket {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String studentId;

    public StudentTicket(String title, String seat, String studentId) {
        super(title, seat);
        this.studentId = studentId;
    }

    public String describe() {
        return title() + " " + seat() + " (legitymacja " + studentId + ")";
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m5/s16` - 13 testów zielonych. `pulledUpFieldsAreSilentlyLostWhenReadingOldData`: stare dane odczytane przez step1 dają `"null null (legitymacja S-123)"`. Bez wyjątku.
**Co powiedzieć:** pola przeszły do segmentu poziomu `Ticket`, którego w starym strumieniu nie ma. Stały `serialVersionUID` zapobiega wyjątkowi, ale nie migruje stanu - to najgorsza możliwa kombinacja.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m5/s16 0 1`

### Krok 2: Serialization Proxy

**Zmiany:**

1. W klasie `StudentTicket` dodajemy prywatny rekord `SerializedForm` z trzema polami tekstowymi. To on trafia do strumienia. Całą zmianę robimy ręcznie, bo IDE nie ma takiej refaktoryzacji.
2. Metoda `writeReplace()` podstawia `SerializedForm` przy zapisie, a `readResolve()` w rekordzie odtwarza bilet przez publiczny konstruktor przy odczycie.
3. Metoda `readObject(...)` rzuca `InvalidObjectException`, żeby nikt nie odczytał biletu z pominięciem `SerializedForm`.
4. `Ticket` przestaje implementować `Serializable`, bo hierarchia nie jest już częścią formatu. Interfejs deklaruje teraz bezpośrednio `StudentTicket`, a jego `serialVersionUID` rośnie do `2L`.

**Przed (`Ticket.java`):**

```java
public abstract class Ticket implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String title;
    private final String seat;

    protected Ticket(String title, String seat) {
        this.title = title;
        this.seat = seat;
    }
```

**Po (`Ticket.java`):**

```java
public abstract class Ticket {
    private final String title;
    private final String seat;

    protected Ticket(String title, String seat) {
        this.title = title;
        this.seat = seat;
    }
```

**Przed (`StudentTicket.java`):**

```java
public final class StudentTicket extends Ticket {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String studentId;

    public StudentTicket(String title, String seat, String studentId) {
        super(title, seat);
        this.studentId = studentId;
    }
```

**Po (`StudentTicket.java`):**

```java
public final class StudentTicket extends Ticket implements Serializable {
    @Serial
    private static final long serialVersionUID = 2L;

    private final String studentId;

    public StudentTicket(String title, String seat, String studentId) {
        super(title, seat);
        this.studentId = studentId;
    }

    @Serial
    private Object writeReplace() {
        return new SerializedForm(title(), seat(), studentId);
    }

    @Serial
    private void readObject(ObjectInputStream in) throws InvalidObjectException {
        throw new InvalidObjectException("StudentTicket czytamy tylko przez SerializedForm");
    }

    private record SerializedForm(String title, String seat, String studentId) implements Serializable {
        @Serial
        private Object readResolve() {
            return new StudentTicket(title, seat, studentId);
        }
    }
}
```

(metody `title()`, `seat()` i `describe()` bez zmian)

**Uruchom:** test zielony. `serializationProxyRejectsOldDataLoudly`: stare dane odrzucone `InvalidClassException`. `serializationProxyWritesFlatFormIndependentOfHierarchy`: poziom `Ticket` nie występuje w strumieniu.
**Co powiedzieć:** hierarchia klasy przestaje być formatem danych - przyszłe ruchy Pull Up i Push Down nie zmienią strumienia. Podniesiony UID to świadoma deklaracja nowego formatu: zamiast cichej utraty danych dostajemy głośny błąd. Migracja starych danych to osobne zadanie (czytnik v1 albo konwersja offline).
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m5/s16 1 2`

### Krok 3: Extract Interface dla dynamicznego proxy

**Zmiany:**

1. Z klasy `TicketPricing` wydzielamy interfejs `Pricing` z metodą `studentPrice` (Extract Interface).
2. `TicketPricing` implementuje `Pricing` i może pozostać klasą `final`. Proxy JDK opakowuje interfejs, więc nie musi tworzyć podklasy.

**Po (`Pricing.java`, nowy plik):**

```java
public interface Pricing {
    Money studentPrice(Money basePrice);
}
```

**Przed (`TicketPricing.java`):**

```java
public final class TicketPricing {
    public Money studentPrice(Money basePrice) {
        return basePrice.minus(basePrice.percent(25));
    }
}
```

**Po (`TicketPricing.java`):**

```java
public final class TicketPricing implements Pricing {
    @Override
    public Money studentPrice(Money basePrice) {
        return basePrice.minus(basePrice.percent(25));
    }
}
```

(klasy `Ticket` i `StudentTicket` bez zmian)

**Uruchom:** test zielony. `jdkProxyCannotWrapFinalClassWithoutInterface`: `Proxy.newProxyInstance` dla klasy rzuca `IllegalArgumentException`. `extractedInterfaceAllowsDynamicProxy`: proxy audytowe liczy wywołania.
**Co powiedzieć:** `java.lang.reflect.Proxy` opakowuje tylko interfejsy. Proxy klasowe (CGLIB/ByteBuddy w Spring AOP, lazy loading Hibernate) robi podklasę, więc nie ruszy klasy `final` ani metod `final` - a `@Transactional` na metodzie `final` po cichu nie działa.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m5/s16 2 3`

### Rozwiązanie i uzasadnienie

Serializowana postać to płaski record niezależny od hierarchii. Serwis ma interfejs roli, który kontener DI może opakować bez dziedziczenia.

### Pułapki

- `final` dodane "dla bezpieczeństwa" przy refaktoryzacji potrafi wyłączyć transakcje, cache i lazy loading.
- Self-invocation: `this.innaMetoda()` wewnątrz serwisu omija proxy (także po Extract Interface).
- Hierarchia encji JPA to migracja modelu: strategia dziedziczenia, dyskryminator, tabele, zapytania polimorficzne. Test z prawdziwym dostawcą: `flush`, `clear`, ponowny odczyt.
- DI po Extract Interface: dwie implementacje tej samej roli to niejednoznaczne wstrzykiwanie - uruchom kontekst aplikacji w teście.

### Pytanie do sali

Gdzie wasz system trzyma obiekty zserializowane Javą (sesje, cache, kolejki)? Czy macie choć jeden plik `.ser` z poprzedniej wersji w testach?

## Proponowana kolejność pokazu

**Ścieżka krótka (~80 min)** - rdzeń katalogu refaktoryzacji plus dwie najgroźniejsze pułapki:

1. s01 Pull Up Method (12 min)
2. s03 Push Down i asymetria (12 min)
3. s04 Extract Superclass (15 min)
4. s06 Extract Interface i `default` (12 min)
5. s08 Kompozycja i self-use (12 min)
6. s09 Overloading po Extract Superclass (10 min)
7. s15 tylko kroki 3-4 z `jump m5/s15 2` (7 min)

**Ścieżka pełna (~3 h 10 min, z przerwą)** - według agendy slajdów:

1. Semantyka Javy: s09, s10, s11, s12, s13 (~48 min)
2. Pull Up / Push Down: s01, s02, s03 (~34 min)
3. Ekstrakcje: s04, s05, s06 (~42 min)
4. Collapse i kompozycja: s07, s14, s08 (~30 min)
5. Zgodność i integracje: s15, s16 (~27 min)

Jeśli brakuje czasu, sceny s02, s07 i s10 dobrze działają jako praca własna uczestników (treść zadań: katalog `zadania`, plik modułu 5).

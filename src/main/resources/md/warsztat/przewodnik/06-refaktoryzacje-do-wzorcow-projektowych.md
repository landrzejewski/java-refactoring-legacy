# Moduł 6. Refaktoryzacje do wzorców projektowych - warsztat CineLegacy: przewodnik prowadzącego

Dwadzieścia małych scen w domenie kina CineLegacy. Każda pokazuje jedną refaktoryzację do wzorca (albo od wzorca) ze slajdów modułu 6: od Strategy i State, przez Factory, Builder, Decorator i Observer, po rodzinę Composite, Visitor i mapę decyzji. Każda scena ma kod wyjściowy `start` z zapachem lub pułapką i gotowe snapshoty `stepN` po każdym ruchu, więc w dowolnym momencie można przeskoczyć do kolejnego kroku. Test równoważności pilnuje, że wzorzec wprowadzamy bez zmiany obserwowalnego zachowania, a tam, gdzie zachowanie celowo się zmienia (moment wyboru strategii, nowy niezmiennik buildera), osobny test to dokumentuje.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh list m6              # sceny i kroki modułu 6
scripts/warsztat.sh test m6/s08          # testy jednej sceny
scripts/warsztat.sh test m6              # wszystkie sceny modułu (473 testy)
scripts/warsztat.sh diff m6/s08 1 2      # co zmienia krok 2 względem kroku 1 (0 = start)
scripts/warsztat.sh diff m6/s08 1 2 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh jump m6/s08 2        # kopiuje step2 do start (przeskok, gdy brakuje czasu)
scripts/warsztat.sh next m6/s08          # następny krok do start + podsumowanie zmian
scripts/warsztat.sh next                 # kolejny krok tej samej sceny (scena zapamiętana)
scripts/warsztat.sh prev                 # krok wstecz
scripts/warsztat.sh status               # który krok jest teraz w start
scripts/warsztat.sh reset m6/s08         # przywraca start z repozytorium
```

- Zasada: **jeden krok - jeden test - jedno zdanie komentarza**. Po każdym ruchu w IDE uruchamiamy test sceny; zielony pasek jest dowodem, że wzorzec nie zmienił kontraktu.
- **Krok po kroku bez numerów:** `scripts/warsztat.sh next` wstawia do `start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `start`. Skrypt pamięta ostatnią scenę, więc po pierwszym `next m6/sNN` wystarczy samo `next`. Ręczne zmiany w `start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- Pracujemy na pakiecie `start`. Gdy coś pójdzie nie tak, `next` (albo `jump` do właściwego kroku), a po scenie `reset`.
- Test równoważności przechodzi przez `start` i wszystkie kroki. Jeśli uczestnicy pracują równolegle, to ten sam test jest ich kryterium ukończenia.
- Testy wołają sceny przez stabilne punkty wejścia (klient w rodzaju `PriceBoard`, `CancellationDesk`, `PaymentServices` albo zachowany konstruktor), dzięki czemu `jump` do dowolnego kroku kompiluje się i przechodzi. Testy dokumentujące pułapkę samego `start` (s11, s17) po `jump` są pomijane (JUnit pokazuje je jako "aborted") - to zamierzone.
- Motyw przewodni modułu: **najpierw kontrakt, potem diagram klas**. W każdej scenie zaczynamy od pytania "co jest obserwowalne?" (wyjątek, kolejność efektów, moment wyboru, format trwały).

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Pakiet | Czas |
| --- | --- | --- | --- | --- |
| s01 | 6.1. Strategia (Replace Conditional Logic with Strategy): sygnał w kodzie | 3 | `m6.s01_strategy` | ~12 min |
| s02 | 6.2. Polimorfizm zamiast instrukcji warunkowej (Replace Conditional with Polymorphism) | 3 | `m6.s02_polymorphism` | ~12 min |
| s03 | 6.3. Klasa zamiast kodu typu (Replace Type Code with Class) | 3 | `m6.s03_typecode` | ~12 min |
| s04 | 6.5. Ukrycie klas za Fabryką (Encapsulate Classes with Factory) | 3 | `m6.s04_encapsulatefactory` | ~10 min |
| s05 | 6.5. Wyodrębnienie klasy fabryki (Extract Factory Class) | 3 | `m6.s05_extractfactory` | ~10 min |
| s06 | 6.4. Budowniczy dla struktury złożonej (Encapsulate Composite with Builder) | 3 | `m6.s06_builder` | ~12 min |
| s07 | 6.6. Dekorator dla dodatków (Move Embellishment to Decorator) | 3 | `m6.s07_decorator` | ~12 min |
| s08 | 6.7. Stan: wynik | 3 | `m6.s08_state` | ~15 min |
| s09 | 6.8. Obserwator (Replace Hard-coded Notifications with Observer) | 3 | `m6.s09_observer` | ~15 min |
| s10 | 6.9. Kompozyt zamiast ukrytego drzewa (Replace Implicit Tree with Composite) | 3 | `m6.s10_implicittree` | ~15 min |
| s11 | 6.9. Kompozyt przezroczysty czy bezpieczny | 2 | `m6.s11_safecomposite` | ~8 min |
| s12 | 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite) | 3 | `m6.s12_onemany` | ~10 min |
| s13 | 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite) | 2 | `m6.s13_extractcomposite` | ~8 min |
| s14 | 6.10. Adapter (Unify Interfaces with Adapter) | 3 | `m6.s14_adapter` | ~12 min |
| s15 | 6.11. Polecenie (Replace Conditional Dispatcher with Command) | 3 | `m6.s15_command` | ~12 min |
| s16 | 6.12. Metoda szablonowa (Apply Template Method) | 2 | `m6.s16_templatemethod` | ~8 min |
| s17 | 6.14. Ograniczenie liczby instancji (Limit Instantiation with Singleton); 6.14. Usunięcie Singletona (Inline Singleton) | 3 | `m6.s17_singleton` | ~10 min |
| s18 | 6.15. Parametr zbierający (Move Accumulation to Collecting Parameter) | 3 | `m6.s18_collectingparameter` | ~8 min |
| s19 | 6.15. Odwiedzający albo hierarchia `sealed` i `switch` | 3 | `m6.s19_visitor` | ~12 min |
| s20 | 6. Najpierw rodzaj zmienności, potem wzorzec | 3 | `m6.s20_decisionmap` | ~12 min |

Liczby domeny (ceny formatów, zniżki, VIP, okulary, opłata online, punkty lojalnościowe, zwroty, VAT) są wspólne dla całego warsztatu. Wartości spoza wspólnej listy (program "tydzień studenta" 50%, ubezpieczenie biletu 4.00, "tani wtorek" -30%, weekend +2.00, ceny premier i maratonów) są przykładowe i opisane w Javadoc sceny.

## Scena s01. Replace Conditional Logic with Strategy - polityka zniżek

**Temat ze slajdów:** 6.1. Strategia (Replace Conditional Logic with Strategy): sygnał w kodzie
**Pakiet:** `pl.training.workshop.m6.s01_strategy` · **Test:** `scripts/warsztat.sh test m6/s01`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `TicketPricer` wybiera zniżkę łańcuchem `if` po nazwie programu kina, wymieszanym z walidacją ceny. Wprowadzamy interfejs `DiscountPolicy` najpierw jako strategię przejściową, przenosimy każdy program do osobnej klasy, a wybór programu trafia do `DiscountPrograms` i konstruktora.

**Zasada:** Strategy zamyka wymienne warianty tego samego obliczenia za wspólnym interfejsem, gdy wariant wybiera się niezależnie od klasy obiektu. Wspólna walidacja zostaje w kontekście, a strategie są bezstanowe. Samo `if` nie uzasadnia wzorca - przy prostym, stabilnym warunku interfejs pogarsza czytelność.

**Efekt:** Nowy program zniżek to nowa strategia (nawet lambda) i jeden wpis w `switch`, bez zmiany `TicketPricer`. Zachowanie świadomie się zmienia: wybór w konstruktorze zamraża decyzję, więc nieznany program zgłasza się teraz przed ujemną ceną.

### Co widzimy

`TicketPricer.price(base, ticketType, program)` wybiera algorytm zniżki łańcuchem `if` po nazwie programu skonfigurowanego w kinie (STANDARD, STUDENT_WEEK, PREMIERE). W tej samej metodzie jest walidacja ceny i programu. Algorytm jest wybierany niezależnie od klasy obiektu - to klasyczny kandydat na Strategy.

```java
if (program.equals("PREMIERE")) {
    discount = Money.ZERO;
} else if (program.equals("STUDENT_WEEK") && ticketType.equals("S")) {
    discount = base.percent(50);
} else if (program.equals("STANDARD") || program.equals("STUDENT_WEEK")) {
    int percent = switch (ticketType) { case "N" -> 0; case "S" -> 25; ... };
    discount = base.percent(percent);
} else {
    throw new IllegalArgumentException("unknown program: " + program);
}
```

Klientem jest `PriceBoard.priceFor(request)` - przez niego woła test. Test równoważności to **tabela decyzji**: każda gałąź, typ nieznany, program nieznany i `null`. Zwróć uwagę na przypadek "PREMIERE nie sprawdza typu" - start przyjmuje typ `X` bez błędu i refaktoryzacja musi to zachować.

### Krok 1: Extract Interface + strategia przejściowa

**Zmiany:**

1. Powstaje nowy plik `DiscountPolicy.java`: interfejs funkcyjny z jedną metodą `Money discount(Money base, String ticketType)` (Extract Interface).
2. W `TicketPricer` wydzielamy cały łańcuch `if` do nowej prywatnej metody statycznej `legacyDiscount(Money base, String ticketType, String program)` (Extract Method); gałęzie zamiast przypisywać zmienną `discount` zwracają wynik.
3. W `price` tworzymy lambdę `DiscountPolicy policy = (b, type) -> legacyDiscount(b, type, program);` i liczymy cenę przez `policy.discount(base, ticketType)`.

**Przed (`TicketPricer.java`):**

```java
public Money price(Money base, String ticketType, String program) {
    if (base.compareTo(Money.ZERO) < 0) {
        throw new IllegalArgumentException("base price must not be negative");
    }
    if (program == null) {
        throw new IllegalArgumentException("program must not be null");
    }
    Money discount;
    if (program.equals("PREMIERE")) {
        discount = Money.ZERO;
    } else if (program.equals("STUDENT_WEEK") && ticketType.equals("S")) {
        discount = base.percent(50);
    } else if (program.equals("STANDARD") || program.equals("STUDENT_WEEK")) {
        int percent = switch (ticketType) {
            case "N" -> 0;
            case "S" -> 25;
            case "E" -> 30;
            case "C" -> 40;
            default -> throw new IllegalArgumentException("unknown ticket type: " + ticketType);
        };
        discount = base.percent(percent);
    } else {
        throw new IllegalArgumentException("unknown program: " + program);
    }
    return base.minus(discount);
}
```

**Po (`DiscountPolicy.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Kontrakt strategii - wysokość zniżki dla ceny bazowej i typu biletu. */
@FunctionalInterface
public interface DiscountPolicy {
    Money discount(Money base, String ticketType);
}
```

**Po (`TicketPricer.java`):**

```java
public Money price(Money base, String ticketType, String program) {
    if (base.compareTo(Money.ZERO) < 0) {
        throw new IllegalArgumentException("base price must not be negative");
    }
    if (program == null) {
        throw new IllegalArgumentException("program must not be null");
    }
    DiscountPolicy policy = (b, type) -> legacyDiscount(b, type, program);
    return base.minus(policy.discount(base, ticketType));
}

private static Money legacyDiscount(Money base, String ticketType, String program) {
    if (program.equals("PREMIERE")) {
        return Money.ZERO;
    } else if (program.equals("STUDENT_WEEK") && ticketType.equals("S")) {
        return base.percent(50);
    } else if (program.equals("STANDARD") || program.equals("STUDENT_WEEK")) {
        int percent = switch (ticketType) {
            case "N" -> 0;
            case "S" -> 25;
            case "E" -> 30;
            case "C" -> 40;
            default -> throw new IllegalArgumentException("unknown ticket type: " + ticketType);
        };
        return base.percent(percent);
    }
    throw new IllegalArgumentException("unknown program: " + program);
}
```

**Uruchom:** `scripts/warsztat.sh test m6/s01` - zielone.
**Co powiedzieć:** pierwszy commit jest mały i odwracalny: kontrakt strategii istnieje, ale deleguje do starego kodu. Nie zaczynamy od tworzenia wszystkich klas wzorca.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s01 0 1`

### Krok 2: przeniesienie gałęzi do strategii

**Zmiany:**

1. Powstaje nowy plik `StandardDiscount.java`: klasa implementuje `DiscountPolicy`, a jej metoda `discount` dostaje ciało gałęzi STANDARD (`switch` po typie biletu). Po przeniesieniu gałęzi uruchamiamy test.
2. Powstaje nowy plik `PremiereDiscount.java`: `discount` zwraca `Money.ZERO` i celowo nie sprawdza typu biletu, tak jak start. Test.
3. Powstaje nowy plik `StudentWeekDiscount.java`: student dostaje 50%, pozostałe typy klasa deleguje do strategii `fallback` przekazanej w konstruktorze (będzie nią `StandardDiscount`). Test.
4. W `TicketPricer` metoda `legacyDiscount` znika; w jej miejsce powstaje prywatna metoda `policyFor(String program)` ze `switch`, która zwraca strategię. `price` woła `policyFor(program).discount(base, ticketType)`.

**Przed (`TicketPricer.java`):**

```java
public Money price(Money base, String ticketType, String program) {
    if (base.compareTo(Money.ZERO) < 0) {
        throw new IllegalArgumentException("base price must not be negative");
    }
    if (program == null) {
        throw new IllegalArgumentException("program must not be null");
    }
    DiscountPolicy policy = (b, type) -> legacyDiscount(b, type, program);
    return base.minus(policy.discount(base, ticketType));
}

private static Money legacyDiscount(Money base, String ticketType, String program) {
    if (program.equals("PREMIERE")) {
        return Money.ZERO;
    } else if (program.equals("STUDENT_WEEK") && ticketType.equals("S")) {
        return base.percent(50);
    } else if (program.equals("STANDARD") || program.equals("STUDENT_WEEK")) {
        int percent = switch (ticketType) {
            case "N" -> 0;
            case "S" -> 25;
            case "E" -> 30;
            case "C" -> 40;
            default -> throw new IllegalArgumentException("unknown ticket type: " + ticketType);
        };
        return base.percent(percent);
    }
    throw new IllegalArgumentException("unknown program: " + program);
}
```

**Po (`StandardDiscount.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Gałąź STANDARD przeniesiona do strategii. Bezstanowa - można ją współdzielić. */
public final class StandardDiscount implements DiscountPolicy {
    @Override
    public Money discount(Money base, String ticketType) {
        int percent = switch (ticketType) {
            case "N" -> 0;
            case "S" -> 25;
            case "E" -> 30;
            case "C" -> 40;
            default -> throw new IllegalArgumentException("unknown ticket type: " + ticketType);
        };
        return base.percent(percent);
    }
}
```

**Po (`PremiereDiscount.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Premiera - brak zniżek (typ biletu nie jest nawet sprawdzany, jak w start). */
public final class PremiereDiscount implements DiscountPolicy {
    @Override
    public Money discount(Money base, String ticketType) {
        return Money.ZERO;
    }
}
```

**Po (`StudentWeekDiscount.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Tydzień studenta - student 50%, pozostali jak w programie standardowym. */
public final class StudentWeekDiscount implements DiscountPolicy {
    private final DiscountPolicy fallback;

    public StudentWeekDiscount(DiscountPolicy fallback) {
        this.fallback = fallback;
    }

    @Override
    public Money discount(Money base, String ticketType) {
        return ticketType.equals("S") ? base.percent(50) : fallback.discount(base, ticketType);
    }
}
```

**Po (`TicketPricer.java`):**

```java
public Money price(Money base, String ticketType, String program) {
    if (base.compareTo(Money.ZERO) < 0) {
        throw new IllegalArgumentException("base price must not be negative");
    }
    if (program == null) {
        throw new IllegalArgumentException("program must not be null");
    }
    return base.minus(policyFor(program).discount(base, ticketType));
}

private static DiscountPolicy policyFor(String program) {
    return switch (program) {
        case "STANDARD" -> new StandardDiscount();
        case "STUDENT_WEEK" -> new StudentWeekDiscount(new StandardDiscount());
        case "PREMIERE" -> new PremiereDiscount();
        default -> throw new IllegalArgumentException("unknown program: " + program);
    };
}
```

**Uruchom:** test po każdej przeniesionej gałęzi.
**Co powiedzieć:** walidacja zostaje w kontekście, strategie są bezstanowe. `switch` nie zniknął - przeniósł się w jedno miejsce wyboru, a to jest w porządku.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s01 1 2`

### Krok 3: wybór strategii w korzeniu kompozycji

**Zmiany:**

1. Powstaje nowy plik `DiscountPrograms.java` (Extract Class): przenosimy tam `policyFor` jako publiczną metodę statyczną `forName(String program)`. Strategie są bezstanowe, więc trzymamy je jako współdzielone stałe `STANDARD`, `STUDENT_WEEK`, `PREMIERE`. Trafia tu też walidacja `program == null`.
2. `TicketPricer` dostaje pole `DiscountPolicy policy` i konstruktor `TicketPricer(DiscountPolicy policy)`. Metoda `price` traci parametr `program` - nowa sygnatura to `price(Money base, String ticketType)` (Change Signature). Metoda `policyFor` znika z tej klasy.
3. W `PriceBoard.priceFor` składamy kontekst na nowo: strategia z `DiscountPrograms.forName(request.program())` idzie do konstruktora `TicketPricer`. Pole `pricer` znika.

**Przed (`TicketPricer.java`):**

```java
public final class TicketPricer {
    public Money price(Money base, String ticketType, String program) {
        if (base.compareTo(Money.ZERO) < 0) {
            throw new IllegalArgumentException("base price must not be negative");
        }
        if (program == null) {
            throw new IllegalArgumentException("program must not be null");
        }
        return base.minus(policyFor(program).discount(base, ticketType));
    }

    private static DiscountPolicy policyFor(String program) {
        return switch (program) {
            case "STANDARD" -> new StandardDiscount();
            case "STUDENT_WEEK" -> new StudentWeekDiscount(new StandardDiscount());
            case "PREMIERE" -> new PremiereDiscount();
            default -> throw new IllegalArgumentException("unknown program: " + program);
        };
    }
}
```

**Przed (`PriceBoard.java`):**

```java
public final class PriceBoard {
    private final TicketPricer pricer = new TicketPricer();

    public Money priceFor(PriceRequest request) {
        return pricer.price(request.base(), request.ticketType(), request.program());
    }
}
```

**Po (`DiscountPrograms.java`, nowy plik):**

```java
/**
 * Wybór strategii przeniesiony do korzenia kompozycji (konfiguracja kina).
 * Strategie są bezstanowe, więc współdzielimy jedne instancje.
 */
public final class DiscountPrograms {
    private static final DiscountPolicy STANDARD = new StandardDiscount();
    private static final DiscountPolicy STUDENT_WEEK = new StudentWeekDiscount(STANDARD);
    private static final DiscountPolicy PREMIERE = new PremiereDiscount();

    private DiscountPrograms() {
    }

    public static DiscountPolicy forName(String program) {
        if (program == null) {
            throw new IllegalArgumentException("program must not be null");
        }
        return switch (program) {
            case "STANDARD" -> STANDARD;
            case "STUDENT_WEEK" -> STUDENT_WEEK;
            case "PREMIERE" -> PREMIERE;
            default -> throw new IllegalArgumentException("unknown program: " + program);
        };
    }
}
```

**Po (`TicketPricer.java`):**

```java
import java.util.Objects;

import pl.training.workshop.shared.Money;

public final class TicketPricer {
    private final DiscountPolicy policy;

    public TicketPricer(DiscountPolicy policy) {
        this.policy = Objects.requireNonNull(policy, "policy");
    }

    public Money price(Money base, String ticketType) {
        if (base.compareTo(Money.ZERO) < 0) {
            throw new IllegalArgumentException("base price must not be negative");
        }
        return base.minus(policy.discount(base, ticketType));
    }
}
```

**Po (`PriceBoard.java`):**

```java
import pl.training.workshop.m6.s01_strategy.PriceRequest;
import pl.training.workshop.shared.Money;

public final class PriceBoard {
    public Money priceFor(PriceRequest request) {
        return new TicketPricer(DiscountPrograms.forName(request.program()))
                .price(request.base(), request.ticketType());
    }
}
```

**Uruchom:** test zielony; `S01SolutionTest` pokazuje nowy program zniżek jako lambdę bez zmiany kontekstu.
**Co powiedzieć:** wybór w konstruktorze **zamraża decyzję** i przesuwa moment błędu: w start ujemna cena zgłaszała się przed nieznanym programem, teraz jest odwrotnie. To dokumentuje test `choosingInConstructorMovesTheUnknownProgramErrorEarlier` - taka zmiana wymaga świadomej zgody, nie jest "za darmo".
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s01 2 3`

### Rozwiązanie i uzasadnienie

`step3`: `TicketPricer` zna tylko `DiscountPolicy`, a nazwy programów zna `DiscountPrograms`. Nowy program zniżek to nowa strategia i wpis w jednym `switch`. Kontekst trzyma wspólną walidację.

### Pułapki

- `Function<Money, Money>` zamiast własnego interfejsu - działa, ale gubi nazwę pojęcia i nie może deklarować wyjątków kontrolowanych.
- Strategia z polami zmienianymi podczas liczenia, a potem współdzielona między wątkami.
- Porównywanie lambd przez `==` - lambda nie ma stabilnej tożsamości.
- Interfejs strategii `sealed` - interfejs funkcyjny nie może być `sealed`, a punkt rozszerzeń ma być otwarty.

### Pytanie do sali

Czy przy dwóch programach i jednym `if` Strategy nadal byłaby uzasadniona? Co musiałoby się zmieniać, żeby tak?

## Scena s02. Replace Conditional with Polymorphism - rodzaj seansu

**Temat ze slajdów:** 6.2. Polimorfizm zamiast instrukcji warunkowej (Replace Conditional with Polymorphism)
**Pakiet:** `pl.training.workshop.m6.s02_polymorphism` · **Test:** `scripts/warsztat.sh test m6/s02`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `Screening` ma pole `kind` i ten sam `switch` w trzech metodach, a pole `value` znaczy raz minuty filmu, raz liczbę filmów. Wydzielamy podtyp dla każdego rodzaju seansu po kolei, aż zostaje zamknięta hierarchia rekordów z nazwanymi danymi.

**Zasada:** Replace Conditional with Polymorphism przenosi zachowanie zależne od rodzaju do podtypów, gdy selektor opisuje trwały rodzaj obiektu. Jeśli rodzaj zmienia się w czasie życia obiektu, to State, a jeśli algorytm wybiera klient - Strategy. Zaczynamy od znalezienia wszystkich miejsc tworzenia i deserializacji.

**Efekt:** Switche w zachowaniu znikają, zostaje jeden w `fromRow`, gdzie należy wiedza o konstrukcji, a dane mają jednoznaczne nazwy. Kosztem zamkniętej hierarchii `sealed` jest to, że nowy rodzaj psuje kompilację każdego wyczerpującego `switch`, także poza modułem.

### Co widzimy

`Screening` ma pole `kind` (REGULAR, PREMIERE, MARATHON) i ten sam `switch` w trzech metodach: `label()`, `durationMinutes()`, `price()`. Pole `value` znaczy raz "minuty filmu", raz "liczba filmów". Rodzaj seansu jest **trwałą cechą obiektu** - nie zmienia się w czasie życia, więc to nie State, a klient go nie wybiera, więc to nie Strategy.

```java
public int durationMinutes() {
    return switch (kind) {
        case REGULAR -> 20 + value;
        case PREMIERE -> 30 + value;
        case MARATHON -> value * 120 + (value - 1) * 15;
    };
}
```

Tworzenie jest w jednym miejscu: `Screening.fromRow(ScreeningRow)` (mapowanie wiersza z bazy). Zawsze najpierw szukamy miejsc tworzenia i deserializacji.

### Krok 1: Extract Subclass dla jednej gałęzi

**Zmiany:**

1. W `Screening` usuwamy `final` i deklarujemy klasę jako `sealed ... permits MarathonScreening`. Konstruktor przestaje być prywatny (dostęp pakietowy), dochodzi chroniony akcesor `title()`.
2. Powstaje nowy plik `MarathonScreening.java` (Extract Subclass): podklasa `extends Screening` z własnym polem `films`, nadpisuje `label()`, `durationMinutes()` i `price()` ciałami gałęzi MARATHON.
3. W `fromRow` gałąź `"MARATHON"` tworzy `new MarathonScreening(row.title(), row.value())` zamiast bazowego `Screening`.
4. W klasie bazowej gałęzie MARATHON trzech switchy stają się martwe - rzucają `IllegalStateException("handled by MarathonScreening")`.

**Przed (`Screening.java`):**

```java
import pl.training.workshop.m6.s02_polymorphism.ScreeningRow;
import pl.training.workshop.shared.Money;

public final class Screening {
    public enum Kind { REGULAR, PREMIERE, MARATHON }

    private final Kind kind;
    private final String title;
    private final int value;

    private Screening(Kind kind, String title, int value) {
        this.kind = kind;
        this.title = title;
        this.value = value;
    }

    public static Screening fromRow(ScreeningRow row) {
        Kind kind = switch (row.kind()) {
            case "REGULAR" -> Kind.REGULAR;
            case "PREMIERE" -> Kind.PREMIERE;
            case "MARATHON" -> Kind.MARATHON;
            default -> throw new IllegalArgumentException("unknown screening kind: " + row.kind());
        };
        return new Screening(kind, row.title(), row.value());
    }

    public String label() {
        return switch (kind) {
            case REGULAR -> title;
            case PREMIERE -> "Premiera: " + title;
            case MARATHON -> "Maraton: " + title + " (" + value + " filmy)";
        };
    }

    public int durationMinutes() {
        return switch (kind) {
            case REGULAR -> 20 + value;
            case PREMIERE -> 30 + value;
            case MARATHON -> value * 120 + (value - 1) * 15;
        };
    }

    public Money price() {
        return switch (kind) {
            case REGULAR -> Money.of("25.00");
            case PREMIERE -> Money.of("35.00");
            case MARATHON -> Money.of("20.00").times(value);
        };
    }
}
```

**Po (`MarathonScreening.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Pierwsza podklasa - maraton ma własne, nazwane dane (films zamiast value). */
public final class MarathonScreening extends Screening {
    private final int films;

    MarathonScreening(String title, int films) {
        super(Kind.MARATHON, title, films);
        this.films = films;
    }

    @Override
    public String label() {
        return "Maraton: " + title() + " (" + films + " filmy)";
    }

    @Override
    public int durationMinutes() {
        return films * 120 + (films - 1) * 15;
    }

    @Override
    public Money price() {
        return Money.of("20.00").times(films);
    }
}
```

**Po (`Screening.java`):**

```java
import pl.training.workshop.m6.s02_polymorphism.ScreeningRow;
import pl.training.workshop.shared.Money;

public sealed class Screening permits MarathonScreening {
    public enum Kind { REGULAR, PREMIERE, MARATHON }

    private final Kind kind;
    private final String title;
    private final int value;

    Screening(Kind kind, String title, int value) {
        this.kind = kind;
        this.title = title;
        this.value = value;
    }

    public static Screening fromRow(ScreeningRow row) {
        return switch (row.kind()) {
            case "REGULAR" -> new Screening(Kind.REGULAR, row.title(), row.value());
            case "PREMIERE" -> new Screening(Kind.PREMIERE, row.title(), row.value());
            case "MARATHON" -> new MarathonScreening(row.title(), row.value());
            default -> throw new IllegalArgumentException("unknown screening kind: " + row.kind());
        };
    }

    protected final String title() {
        return title;
    }

    public String label() {
        return switch (kind) {
            case REGULAR -> title;
            case PREMIERE -> "Premiera: " + title;
            case MARATHON -> throw new IllegalStateException("handled by MarathonScreening");
        };
    }

    public int durationMinutes() {
        return switch (kind) {
            case REGULAR -> 20 + value;
            case PREMIERE -> 30 + value;
            case MARATHON -> throw new IllegalStateException("handled by MarathonScreening");
        };
    }

    public Money price() {
        return switch (kind) {
            case REGULAR -> Money.of("25.00");
            case PREMIERE -> Money.of("35.00");
            case MARATHON -> throw new IllegalStateException("handled by MarathonScreening");
        };
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m6/s02` - zielone.
**Co powiedzieć:** jedna gałąź naraz, jeden test kontraktowy dla wszystkich rodzajów. Martwa gałąź rzuca wyjątek zamiast po cichu liczyć bzdury.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s02 0 1`

### Krok 2: pozostałe podklasy, baza abstrakcyjna

**Zmiany:**

1. Powstają nowe pliki `RegularScreening.java` i `PremiereScreening.java` - ten sam ruch co dla maratonu: pole `runtime`, nadpisane trzy metody, a w `fromRow` gałęzie `"REGULAR"` i `"PREMIERE"` tworzą podklasy.
2. Metody `label()`, `durationMinutes()` i `price()` w bazie stają się `abstract`; klasa to teraz `abstract sealed class Screening permits RegularScreening, PremiereScreening, MarathonScreening`.
3. Pole `kind`, pole `value` i enum `Kind` znikają (bezpieczne usunięcie nieużywanych elementów). Konstruktor bazy przyjmuje tylko `title`, podklasy wołają `super(title)`. Jedynym `switch` zostaje `fromRow`.

**Przed (`Screening.java`):**

```java
public int durationMinutes() {
    return switch (kind) {
        case REGULAR -> 20 + value;
        case PREMIERE -> 30 + value;
        case MARATHON -> throw new IllegalStateException("handled by MarathonScreening");
    };
}
```

(analogiczne martwe gałęzie w `label()` i `price()` - wersja z kroku 1)

**Po (`RegularScreening.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Zwykły seans - 20 minut reklam przed filmem. */
public final class RegularScreening extends Screening {
    private final int runtime;

    RegularScreening(String title, int runtime) {
        super(title);
        this.runtime = runtime;
    }

    @Override
    public String label() {
        return title();
    }

    @Override
    public int durationMinutes() {
        return 20 + runtime;
    }

    @Override
    public Money price() {
        return Money.of("25.00");
    }
}
```

**Po (`PremiereScreening.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Premiera - 30 minut spotkania z twórcami zamiast reklam. */
public final class PremiereScreening extends Screening {
    private final int runtime;

    PremiereScreening(String title, int runtime) {
        super(title);
        this.runtime = runtime;
    }

    @Override
    public String label() {
        return "Premiera: " + title();
    }

    @Override
    public int durationMinutes() {
        return 30 + runtime;
    }

    @Override
    public Money price() {
        return Money.of("35.00");
    }
}
```

**Po (`Screening.java`):**

```java
import pl.training.workshop.m6.s02_polymorphism.ScreeningRow;
import pl.training.workshop.shared.Money;

public abstract sealed class Screening permits RegularScreening, PremiereScreening, MarathonScreening {
    private final String title;

    Screening(String title) {
        this.title = title;
    }

    public static Screening fromRow(ScreeningRow row) {
        return switch (row.kind()) {
            case "REGULAR" -> new RegularScreening(row.title(), row.value());
            case "PREMIERE" -> new PremiereScreening(row.title(), row.value());
            case "MARATHON" -> new MarathonScreening(row.title(), row.value());
            default -> throw new IllegalArgumentException("unknown screening kind: " + row.kind());
        };
    }

    protected final String title() {
        return title;
    }

    public abstract String label();

    public abstract int durationMinutes();

    public abstract Money price();
}
```

**Po (`MarathonScreening.java`):**

```java
MarathonScreening(String title, int films) {
    super(title);
    this.films = films;
}
```

(reszta klasy bez zmian względem kroku 1)

**Uruchom:** test zielony.
**Co powiedzieć:** `switch` w miejscu tworzenia jest właściwy - to jest wiedza o konstrukcji. Znikają za to switche w zachowaniu.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s02 1 2`

### Krok 3: forma Java 25 - sealed interface i rekordy

**Zmiany:**

1. Klasę bazową `Screening` zamieniamy na `sealed interface` ze statyczną metodą `fromRow` i deklaracjami `title()`, `label()`, `durationMinutes()`, `price()`.
2. Podklasy zamieniamy na rekordy: `RegularScreening(String title, int runtime)`, `PremiereScreening(String title, int runtime)`, `MarathonScreening(String title, int films)`.
3. Pola prywatne i akcesor `title()` w bazie znikają - każdy rekord ma nazwane dane (`runtime`, `films`), a komponent `title` realizuje metodę interfejsu.

**Przed (`MarathonScreening.java`):**

```java
import pl.training.workshop.shared.Money;

public final class MarathonScreening extends Screening {
    private final int films;

    MarathonScreening(String title, int films) {
        super(title);
        this.films = films;
    }

    @Override
    public String label() {
        return "Maraton: " + title() + " (" + films + " filmy)";
    }

    @Override
    public int durationMinutes() {
        return films * 120 + (films - 1) * 15;
    }

    @Override
    public Money price() {
        return Money.of("20.00").times(films);
    }
}
```

(`RegularScreening` i `PremiereScreening` wyglądają jak w kroku 2)

**Po (`Screening.java`):**

```java
import pl.training.workshop.m6.s02_polymorphism.ScreeningRow;
import pl.training.workshop.shared.Money;

public sealed interface Screening permits RegularScreening, PremiereScreening, MarathonScreening {
    static Screening fromRow(ScreeningRow row) {
        return switch (row.kind()) {
            case "REGULAR" -> new RegularScreening(row.title(), row.value());
            case "PREMIERE" -> new PremiereScreening(row.title(), row.value());
            case "MARATHON" -> new MarathonScreening(row.title(), row.value());
            default -> throw new IllegalArgumentException("unknown screening kind: " + row.kind());
        };
    }

    String title();

    String label();

    int durationMinutes();

    Money price();
}
```

**Po (`MarathonScreening.java`):**

```java
import pl.training.workshop.shared.Money;

public record MarathonScreening(String title, int films) implements Screening {
    @Override
    public String label() {
        return "Maraton: " + title + " (" + films + " filmy)";
    }

    @Override
    public int durationMinutes() {
        return films * 120 + (films - 1) * 15;
    }

    @Override
    public Money price() {
        return Money.of("20.00").times(films);
    }
}
```

**Po (`RegularScreening.java`):**

```java
import pl.training.workshop.shared.Money;

public record RegularScreening(String title, int runtime) implements Screening {
    @Override
    public String label() {
        return title;
    }

    @Override
    public int durationMinutes() {
        return 20 + runtime;
    }

    @Override
    public Money price() {
        return Money.of("25.00");
    }
}
```

**Po (`PremiereScreening.java`):**

```java
import pl.training.workshop.shared.Money;

public record PremiereScreening(String title, int runtime) implements Screening {
    @Override
    public String label() {
        return "Premiera: " + title;
    }

    @Override
    public int durationMinutes() {
        return 30 + runtime;
    }

    @Override
    public Money price() {
        return Money.of("35.00");
    }
}
```

**Uruchom:** test zielony; `S02SolutionTest` zawiera `switch` klienta bez `default`.
**Co powiedzieć:** zamknięty zestaw rodzajów daje kontrolę kompilatora, ale też koszt: nowy rodzaj psuje kompilację każdego wyczerpującego `switch`, także poza modułem.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s02 2 3`

### Rozwiązanie i uzasadnienie

Trzy rekordy z własnymi danymi i zachowaniem. Znaczenie pól jest jednoznaczne, a test kontraktowy przechodzi przez wszystkie rodzaje, łącznie z nieznanym rodzajem w danych.

### Pułapki

- Pominięcie miejsc tworzenia (ORM, deserializator JSON, fabryka w innym module) - obiekt powstanie jako zły podtyp albo wcale.
- Wywołanie metody nadpisywanej z konstruktora bazy - podklasa widzi niezainicjalizowane pola.
- Pola i metody `static` nie są polimorficzne - "nadpisanie" stałej w podklasie nic nie daje.

### Pytanie do sali

Seans może zmienić się z "premiery" w "zwykły" po tygodniu. Czy to nadal polimorfizm, czy już State?

## Scena s03. Replace Type Code with Class - format jako typ

**Temat ze slajdów:** 6.3. Klasa zamiast kodu typu (Replace Type Code with Class)
**Pakiet:** `pl.training.workshop.m6.s03_typecode` · **Test:** `scripts/warsztat.sh test m6/s03`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Format seansu jest surowym `int` z CSV, a wiedza o kodach jest rozsiana po trzech metodach. Zamieniamy liczbę na enum `Format` tuż po odczycie, przenosimy do niego etykietę, cenę i okulary, a tłumaczenie kodu trwałego zamykamy w mapperze `FormatCodes`.

**Zasada:** Replace Type Code with Class zastępuje prymitywny kod typem, który przejmuje walidację, normalizację i operacje pojęcia - co nie oznacza automatycznie hierarchii podklas. Enum wystarcza dla małego, zamkniętego zestawu, klasa jest lepsza przy aliasach i kodach zewnętrznych. Na granicy trwałości zostaje stabilny kod, nigdy `ordinal()` ani `toString()`.

**Efekt:** Poza mapperem żaden kod nie operuje na liczbach 1, 2, 3, a zapis CSV jest bez zmian. Zmiana formatu trwałego (np. na kody tekstowe) dotknie tylko mappera, ale to osobna decyzja, nie część tej refaktoryzacji.

### Co widzimy

Format seansu jest surowym `int` (1=2D, 2=3D, 3=IMAX) czytanym z CSV `Diuna;3`. Wiedza o kodzie jest w trzech metodach, a `needsGlasses` w ogóle nie waliduje kodu. Plik CSV musi nadal przechowywać `int` - to jest **granica trwałości**.

```java
private Money basePrice(int formatCode) {
    return switch (formatCode) {
        case FORMAT_2D -> Money.of("25.00");
        ...
        default -> throw new IllegalArgumentException("unknown format code: " + formatCode);
    };
}
```

### Krok 1: nowy typ i konwersja na granicy

**Zmiany:**

1. Powstaje nowy plik `Format.java`: enum `Format { TWO_D(1), THREE_D(2), IMAX(3) }` z polem `code`, akcesorem `code()` i statyczną metodą `fromCode(int)`, która dla nieznanego kodu rzuca ten sam wyjątek co start.
2. W `ScreeningCsv.describe` zaraz po odczycie zamieniamy `int formatCode` na `Format format = Format.fromCode(...)`.
3. Metody prywatne `label`, `basePrice`, `needsGlasses` i `toCsv` zmieniają sygnaturę: zamiast `int` przyjmują `Format` (Change Signature). Ich switche przechodzą na stałe enuma i tracą gałąź `default`. Stałe `FORMAT_2D`, `FORMAT_3D`, `FORMAT_IMAX` znikają.
4. Do CSV nadal trafia ten sam int: `toCsv` zapisuje `format.code()`.

**Przed (`ScreeningCsv.java`):**

```java
import pl.training.workshop.shared.Money;

public final class ScreeningCsv {
    public static final int FORMAT_2D = 1;
    public static final int FORMAT_3D = 2;
    public static final int FORMAT_IMAX = 3;

    /** Wiersz "tytuł;kod" - np. "Diuna;3". */
    public String describe(String line) {
        String[] parts = line.split(";");
        String title = parts[0];
        int formatCode = Integer.parseInt(parts[1].trim());
        return title + "|" + label(formatCode) + "|" + basePrice(formatCode)
                + "|okulary:" + (needsGlasses(formatCode) ? "tak" : "nie")
                + "|csv=" + toCsv(title, formatCode);
    }

    private String label(int formatCode) {
        return switch (formatCode) {
            case FORMAT_2D -> "2D";
            case FORMAT_3D -> "3D";
            case FORMAT_IMAX -> "IMAX";
            default -> throw new IllegalArgumentException("unknown format code: " + formatCode);
        };
    }

    private Money basePrice(int formatCode) {
        return switch (formatCode) {
            case FORMAT_2D -> Money.of("25.00");
            case FORMAT_3D -> Money.of("32.00");
            case FORMAT_IMAX -> Money.of("40.00");
            default -> throw new IllegalArgumentException("unknown format code: " + formatCode);
        };
    }

    private boolean needsGlasses(int formatCode) {
        return formatCode == FORMAT_3D;
    }

    private String toCsv(String title, int formatCode) {
        return title + ";" + formatCode;
    }
}
```

**Po (`Format.java`, nowy plik):**

```java
/**
 * Nowy typ dla kodu. Enum wystarcza - zestaw formatów jest mały i zamknięty.
 * Trwały kod int jest jawnym polem, nie ordinal().
 */
public enum Format {
    TWO_D(1),
    THREE_D(2),
    IMAX(3);

    private final int code;

    Format(int code) {
        this.code = code;
    }

    public int code() {
        return code;
    }

    public static Format fromCode(int code) {
        for (Format format : values()) {
            if (format.code == code) {
                return format;
            }
        }
        throw new IllegalArgumentException("unknown format code: " + code);
    }
}
```

**Po (`ScreeningCsv.java`):**

```java
import pl.training.workshop.shared.Money;

public final class ScreeningCsv {
    /** Wiersz "tytuł;kod" - np. "Diuna;3". */
    public String describe(String line) {
        String[] parts = line.split(";");
        String title = parts[0];
        Format format = Format.fromCode(Integer.parseInt(parts[1].trim()));
        return title + "|" + label(format) + "|" + basePrice(format)
                + "|okulary:" + (needsGlasses(format) ? "tak" : "nie")
                + "|csv=" + toCsv(title, format);
    }

    private String label(Format format) {
        return switch (format) {
            case TWO_D -> "2D";
            case THREE_D -> "3D";
            case IMAX -> "IMAX";
        };
    }

    private Money basePrice(Format format) {
        return switch (format) {
            case TWO_D -> Money.of("25.00");
            case THREE_D -> Money.of("32.00");
            case IMAX -> Money.of("40.00");
        };
    }

    private boolean needsGlasses(Format format) {
        return format == Format.THREE_D;
    }

    private String toCsv(String title, Format format) {
        return title + ";" + format.code();
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m6/s03` - zielone, łącznie z "nieznany kod" i "kod nie jest liczbą".
**Co powiedzieć:** enum wystarcza, bo zestaw jest mały i zamknięty. Trwały kod to jawne pole, nigdy `ordinal()` ani `name()`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s03 0 1`

### Krok 2: Move Method do typu

**Zmiany:**

1. Zachowanie zależne od formatu przenosimy do enuma (Move Method): każda stała dostaje w konstruktorze `label`, `basePrice` i `requiresGlasses`, a `Format` publiczne akcesory `label()`, `basePrice()`, `requiresGlasses()`.
2. Z `ScreeningCsv` znikają metody prywatne `label`, `basePrice`, `needsGlasses` i `toCsv` - `describe` pyta obiekt formatu: `format.label()`, `format.basePrice()`, `format.requiresGlasses()`, `format.code()`.

**Przed (`ScreeningCsv.java`):**

```java
private Money basePrice(Format format) {
    return switch (format) {
        case TWO_D -> Money.of("25.00");
        case THREE_D -> Money.of("32.00");
        case IMAX -> Money.of("40.00");
    };
}

private boolean needsGlasses(Format format) {
    return format == Format.THREE_D;
}
```

(analogicznie `label` i `toCsv` - wersja z kroku 1)

**Po (`Format.java`):**

```java
import pl.training.workshop.shared.Money;

/** Move Method - zachowanie zależne od formatu przeniesione do typu Format. */
public enum Format {
    TWO_D(1, "2D", "25.00", false),
    THREE_D(2, "3D", "32.00", true),
    IMAX(3, "IMAX", "40.00", false);

    private final int code;
    private final String label;
    private final Money basePrice;
    private final boolean requiresGlasses;

    Format(int code, String label, String basePrice, boolean requiresGlasses) {
        this.code = code;
        this.label = label;
        this.basePrice = Money.of(basePrice);
        this.requiresGlasses = requiresGlasses;
    }

    public int code() {
        return code;
    }

    public String label() {
        return label;
    }

    public Money basePrice() {
        return basePrice;
    }

    public boolean requiresGlasses() {
        return requiresGlasses;
    }

    public static Format fromCode(int code) {
        for (Format format : values()) {
            if (format.code == code) {
                return format;
            }
        }
        throw new IllegalArgumentException("unknown format code: " + code);
    }
}
```

**Po (`ScreeningCsv.java`):**

```java
/** Klient pyta obiekt formatu zamiast wykonywać switch. */
public final class ScreeningCsv {
    /** Wiersz "tytuł;kod" - np. "Diuna;3". */
    public String describe(String line) {
        String[] parts = line.split(";");
        String title = parts[0];
        Format format = Format.fromCode(Integer.parseInt(parts[1].trim()));
        return title + "|" + format.label() + "|" + format.basePrice()
                + "|okulary:" + (format.requiresGlasses() ? "tak" : "nie")
                + "|csv=" + title + ";" + format.code();
    }
}
```

(import `Money` w `ScreeningCsv` przestaje być potrzebny)

**Uruchom:** test zielony.
**Co powiedzieć:** nowy typ przejmuje walidację, normalizację i operacje pojęcia. Nie oznacza to automatycznie hierarchii klas.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s03 1 2`

### Krok 3: mapper migracyjny na granicy trwałości

**Zmiany:**

1. Powstaje nowy plik `FormatCodes.java` (Extract Class): mapa `EnumMap<Format, Integer>` z kodami 1, 2, 3 oraz statyczne `fromCode(int)` i `toCode(Format)`. Wyjątek dla nieznanego kodu bez zmian.
2. Z enuma `Format` znikają pole `code`, akcesor `code()` i metoda `fromCode` - typ domenowy nie wie już nic o kodach trwałych.
3. `ScreeningCsv.describe` czyta przez `FormatCodes.fromCode(...)` i zapisuje przez `FormatCodes.toCode(format)`; reszta kodu rozmawia wyłącznie z `Format`.

**Przed (`Format.java`):**

```java
public enum Format {
    TWO_D(1, "2D", "25.00", false),
    THREE_D(2, "3D", "32.00", true),
    IMAX(3, "IMAX", "40.00", false);

    private final int code;

    public int code() {
        return code;
    }

    public static Format fromCode(int code) {
        for (Format format : values()) {
            if (format.code == code) {
                return format;
            }
        }
        throw new IllegalArgumentException("unknown format code: " + code);
    }
}
```

(pokazane tylko elementy do usunięcia; pola `label`, `basePrice`, `requiresGlasses` i ich akcesory jak w kroku 2)

**Po (`FormatCodes.java`, nowy plik):**

```java
import java.util.EnumMap;
import java.util.Map;

/**
 * Mapper migracyjny int - Format. Baza i CSV zostają przy kodzie int;
 * gdy kiedyś przejdziemy na kody tekstowe, zmieni się tylko ta klasa.
 */
public final class FormatCodes {
    private static final Map<Format, Integer> CODES = new EnumMap<>(Map.of(
            Format.TWO_D, 1,
            Format.THREE_D, 2,
            Format.IMAX, 3));

    private FormatCodes() {
    }

    public static Format fromCode(int code) {
        for (Map.Entry<Format, Integer> entry : CODES.entrySet()) {
            if (entry.getValue() == code) {
                return entry.getKey();
            }
        }
        throw new IllegalArgumentException("unknown format code: " + code);
    }

    public static int toCode(Format format) {
        return CODES.get(format);
    }
}
```

**Po (`Format.java`):**

```java
import pl.training.workshop.shared.Money;

/** Typ domenowy bez wiedzy o kodach trwałych. */
public enum Format {
    TWO_D("2D", "25.00", false),
    THREE_D("3D", "32.00", true),
    IMAX("IMAX", "40.00", false);

    private final String label;
    private final Money basePrice;
    private final boolean requiresGlasses;

    Format(String label, String basePrice, boolean requiresGlasses) {
        this.label = label;
        this.basePrice = Money.of(basePrice);
        this.requiresGlasses = requiresGlasses;
    }

    public String label() {
        return label;
    }

    public Money basePrice() {
        return basePrice;
    }

    public boolean requiresGlasses() {
        return requiresGlasses;
    }
}
```

**Po (`ScreeningCsv.java`):**

```java
public String describe(String line) {
    String[] parts = line.split(";");
    String title = parts[0];
    Format format = FormatCodes.fromCode(Integer.parseInt(parts[1].trim()));
    return title + "|" + format.label() + "|" + format.basePrice()
            + "|okulary:" + (format.requiresGlasses() ? "tak" : "nie")
            + "|csv=" + title + ";" + FormatCodes.toCode(format);
}
```

**Uruchom:** test zielony; `S03SolutionTest` sprawdza, że `ordinal()` IMAX to 2, a kod trwały to 3.
**Co powiedzieć:** gdy kiedyś przejdziemy na kody tekstowe ("IMAX" w bazie), zmieni się tylko mapper - może przez pewien czas czytać oba formaty. Zmiana formatu trwałego to osobna decyzja, nie część tej refaktoryzacji.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s03 2 3`

### Rozwiązanie i uzasadnienie

Typ domenowy bez wiedzy o bazie plus mapper na granicy. Enum, bo zestaw jest zamknięty. Klasę z prywatnym konstruktorem i fabryką wybralibyśmy przy aliasach, kodach zewnętrznych albo gdy lista wartości pochodzi z konfiguracji.

### Pułapki

- Zapis `ordinal()` do bazy - dodanie stałej w środku enuma przestawia dane.
- Zapis `toString()` - ktoś go "upiększy" i CSV przestanie się wczytywać.
- Zmiana komunikatu wyjątku przy nieznanym kodzie - to też obserwowalne zachowanie (logi, monitoring).

### Pytanie do sali

Kiedy wybralibyście klasę zamiast enuma dla formatu? Co w domenie kina mogłoby to wymusić?

## Scena s04. Encapsulate Classes with Factory - bilety

**Temat ze slajdów:** 6.5. Ukrycie klas za Fabryką (Encapsulate Classes with Factory)
**Pakiet:** `pl.training.workshop.m6.s04_encapsulatefactory` · **Test:** `scripts/warsztat.sh test m6/s04`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `BoxOffice` tworzy `StandardTicket` i `VipTicket` przez `new` i sam zna regułę VIP (rząd 10+). Przekierowujemy tworzenie do metod fabryki `Tickets`, przenosimy tam regułę wyboru biletu, a na końcu odbieramy klasom konkretnym `public`.

**Zasada:** Encapsulate Classes with Factory ukrywa klasy konkretne za publiczną granicą tworzenia, gdy klient potrzebuje tylko wspólnego interfejsu. Tworzenie przekierowujemy pojedynczo, a widoczność ograniczamy dopiero na końcu. Nie mylić z Extract Factory Class, która wydziela tworzenie z klasy o innej odpowiedzialności.

**Efekt:** Publiczne zostają tylko `Ticket` i `Tickets`, więc nowy rodzaj biletu nie zmienia żadnego klienta. Ryzykiem zostają miejsca tworzenia, których kompilator nie widzi (refleksja, DI, deserializacja), a w bibliotece publicznej potrzebny byłby etap `@Deprecated`.

### Co widzimy

`BoxOffice` (inny pakiet niż bilety) tworzy `StandardTicket` i `VipTicket` przez `new` w dwóch miejscach i zna regułę VIP (rząd 10+). Klasy biletów są publiczne, choć klient potrzebuje tylko interfejsu `Ticket`.

```java
tickets.add(row >= 10
        ? new VipTicket(title, base, row)
        : new StandardTicket(title, base, row));
```

### Krok 1: metody tworzące

**Zmiany:**

1. W pakiecie `tickets` powstaje nowy plik `Tickets.java`: klasa z prywatnym konstruktorem i statycznymi metodami tworzącymi `standard(title, base, row)` i `vip(title, base, row)`; obie zwracają typ `Ticket` (Replace Constructor with Factory Method).
2. W `BoxOffice` każde `new StandardTicket(...)` i `new VipTicket(...)` zastępujemy wywołaniem `Tickets.standard(...)` / `Tickets.vip(...)` - w `sell` i w `sellAll`. Importy klas konkretnych znikają z klienta.

**Przed (`BoxOffice.java`):**

```java
public Ticket sell(String title, Money base, int row) {
    if (row >= 10) {
        return new VipTicket(title, base, row);
    }
    return new StandardTicket(title, base, row);
}

public List<Ticket> sellAll(String title, Money base, List<Integer> rows) {
    List<Ticket> tickets = new ArrayList<>();
    for (int row : rows) {
        tickets.add(row >= 10
                ? new VipTicket(title, base, row)
                : new StandardTicket(title, base, row));
    }
    return tickets;
}
```

**Po (`Tickets.java`, nowy plik w pakiecie `tickets`):**

```java
import pl.training.workshop.shared.Money;

/** Metody tworzące (Creation Method) obok klas biletów - zwracają typ Ticket. */
public final class Tickets {
    private Tickets() {
    }

    public static Ticket standard(String title, Money base, int row) {
        return new StandardTicket(title, base, row);
    }

    public static Ticket vip(String title, Money base, int row) {
        return new VipTicket(title, base, row);
    }
}
```

**Po (`BoxOffice.java`):**

```java
public Ticket sell(String title, Money base, int row) {
    if (row >= 10) {
        return Tickets.vip(title, base, row);
    }
    return Tickets.standard(title, base, row);
}

public List<Ticket> sellAll(String title, Money base, List<Integer> rows) {
    List<Ticket> tickets = new ArrayList<>();
    for (int row : rows) {
        tickets.add(row >= 10 ? Tickets.vip(title, base, row) : Tickets.standard(title, base, row));
    }
    return tickets;
}
```

(w importach `BoxOffice` klasy `StandardTicket` i `VipTicket` zastępuje `Tickets`)

**Uruchom:** `scripts/warsztat.sh test m6/s04` - zielone.
**Co powiedzieć:** przekierowujemy tworzenie pojedynczo; klient nie importuje już klas konkretnych.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s04 0 1`

### Krok 2: decyzja do fabryki

**Zmiany:**

1. W `Tickets` metody `standard` i `vip` zastępujemy jedną metodą `forSeat(String title, Money base, int row)`, do której przenosimy warunek `row >= 10` (Move Method). Liczbę 10 zapisujemy jako stałą `VIP_FROM_ROW`.
2. `BoxOffice.sell` woła tylko `Tickets.forSeat(title, base, row)`; `sellAll` przestaje powielać warunek i woła `sell`.

**Przed (`BoxOffice.java`):**

```java
public Ticket sell(String title, Money base, int row) {
    if (row >= 10) {
        return Tickets.vip(title, base, row);
    }
    return Tickets.standard(title, base, row);
}

public List<Ticket> sellAll(String title, Money base, List<Integer> rows) {
    List<Ticket> tickets = new ArrayList<>();
    for (int row : rows) {
        tickets.add(row >= 10 ? Tickets.vip(title, base, row) : Tickets.standard(title, base, row));
    }
    return tickets;
}
```

**Po (`Tickets.java`):**

```java
import pl.training.workshop.shared.Money;

/** Move Method - decyzja "który bilet" należy do fabryki, nie do klienta. */
public final class Tickets {
    private static final int VIP_FROM_ROW = 10;

    private Tickets() {
    }

    public static Ticket forSeat(String title, Money base, int row) {
        if (row >= VIP_FROM_ROW) {
            return new VipTicket(title, base, row);
        }
        return new StandardTicket(title, base, row);
    }
}
```

**Po (`BoxOffice.java`):**

```java
public Ticket sell(String title, Money base, int row) {
    return Tickets.forSeat(title, base, row);
}

public List<Ticket> sellAll(String title, Money base, List<Integer> rows) {
    List<Ticket> tickets = new ArrayList<>();
    for (int row : rows) {
        tickets.add(sell(title, base, row));
    }
    return tickets;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** reguła "który bilet" jest teraz w jednym miejscu - to właściwy dom dla `if` o konstrukcji.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s04 1 2`

### Krok 3: ograniczenie widoczności

**Zmiany:**

1. `StandardTicket` i `VipTicket` tracą modyfikator `public` - stają się pakietowe, więc poza pakietem `tickets` nie da się ich utworzyć ani zaimportować. Każde pozostałe użycie spoza pakietu zgłosi kompilator - to inwentaryzacja, którą robi za nas.
2. Przy okazji obie klasy zamieniamy na rekordy pakietowe: `record StandardTicket(String title, Money base, int row) implements Ticket` i analogicznie `VipTicket`. Ręcznie pisane pola i konstruktory znikają.

**Przed (`VipTicket.java`):**

```java
import pl.training.workshop.shared.Money;

public final class VipTicket implements Ticket {
    private final String title;
    private final Money base;
    private final int row;

    public VipTicket(String title, Money base, int row) {
        this.title = title;
        this.base = base;
        this.row = row;
    }

    @Override
    public Money price() {
        return base.plus(Money.of("10.00"));
    }

    @Override
    public String describe() {
        return title + " r" + row + " VIP " + price();
    }
}
```

(`StandardTicket` analogicznie: `price()` zwraca `base`, `describe()` bez członu "VIP")

**Po (`VipTicket.java`):**

```java
import pl.training.workshop.shared.Money;

/** Klasa pakietowa, miejsce VIP: +10.00. */
record VipTicket(String title, Money base, int row) implements Ticket {
    @Override
    public Money price() {
        return base.plus(Money.of("10.00"));
    }

    @Override
    public String describe() {
        return title + " r" + row + " VIP " + price();
    }
}
```

**Po (`StandardTicket.java`):**

```java
import pl.training.workshop.shared.Money;

/** Klasa pakietowa - poza pakietem tickets nie da się jej utworzyć ani zaimportować. */
record StandardTicket(String title, Money base, int row) implements Ticket {
    @Override
    public Money price() {
        return base;
    }

    @Override
    public String describe() {
        return title + " r" + row + " " + price();
    }
}
```

**Uruchom:** test zielony; `S04SolutionTest` sprawdza widoczność refleksją.
**Co powiedzieć:** widoczność ograniczamy na końcu, gdy wszyscy klienci już przeszli. W bibliotece publicznej potrzebny byłby etap `@Deprecated`.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s04 2 3`

### Rozwiązanie i uzasadnienie

Publiczne są tylko `Ticket` i `Tickets`. Nowy rodzaj biletu (np. miejsce dla osoby na wózku) nie zmienia żadnego klienta.

### Pułapki

- Zapomniane miejsca tworzenia: refleksja, DI, deserializacja JSON wymagająca publicznego konstruktora.
- Fabryka rosnąca w globalny rejestr wszystkiego ("ServiceLocator").
- Fabryka tworząca warianty z wyprzedzeniem - kosztowne efekty uruchamiane wcześniej niż w starej gałęzi.

### Pytanie do sali

Co się zmienia, jeśli klasy biletów są używane przez framework ORM?

## Scena s05. Extract Factory Class - tworzenie rezerwacji

**Temat ze slajdów:** 6.5. Wyodrębnienie klasy fabryki (Extract Factory Class)
**Pakiet:** `pl.training.workshop.m6.s05_extractfactory` · **Test:** `scripts/warsztat.sh test m6/s05`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `ReservationService` pilnuje zajętości miejsc, ale też buduje rezerwacje (numer, opłata online, termin ważności), i to w dwóch kopiach. Wyciągamy tworzenie do metody, potem do klasy `ReservationFactory`, a na końcu przekazujemy fabrykę do serwisu przez konstruktor.

**Zasada:** Extract Factory Class wydziela wiedzę o tworzeniu obiektów z klasy, która ma inną główną odpowiedzialność. Fabryka to zwykła zależność wstrzykiwana konstruktorem, a nie globalny rejestr ani zestaw metod statycznych. Kolejność efektów przy tworzeniu (tu: numer pobierany przed walidacją kanału) jest częścią kontraktu.

**Efekt:** Fabryka wie, jak powstaje rezerwacja, serwis wie, kiedy wolno ją utworzyć, i każdą da się testować osobno. "Spalanie" numeru przy błędnym kanale zostaje celowo - jego naprawa byłaby zmianą zachowania.

### Co widzimy

`ReservationService` pilnuje zajętości miejsc, ale też buduje rezerwację: numer z licznika, opłata online 2.00 za bilet, termin ważności 15 minut. Ta wiedza jest skopiowana w `reserve` i `reserveGroup`. Subtelność: numer jest pobierany **przed** walidacją kanału - błędny kanał "spala" numer.

```java
sequence++;
String id = "R" + sequence;
if (!channel.equals("ONLINE") && !channel.equals("BOX_OFFICE")) {
    throw new IllegalArgumentException("unknown channel: " + channel);
}
```

Test to scenariusz kilku rezerwacji na jednym serwisie: zajęte miejsce nie zużywa numeru, nieznany kanał zużywa.

### Krok 1: Extract Method dla tworzenia

**Zmiany:**

1. W `ReservationService` wydzielamy pętlę sprawdzania zajętości miejsc do prywatnej metody `requireFree(List<String> seats)` (Extract Method).
2. Blok tworzenia rezerwacji w `reserve` - od `sequence++` do `new Reservation(...)` - wydzielamy do prywatnej metody `newReservation(String channel, String email, List<String> seats)` (Extract Method). `takenSeats.addAll(seats)` zostaje w `reserve`.
3. W `reserveGroup` usuwamy skopiowany blok: metoda woła teraz `requireFree(seats)` i `newReservation("ONLINE", email, seats)`.

**Przed:**

```java
public Reservation reserve(String channel, String email, List<String> seats) {
    for (String seat : seats) {
        if (takenSeats.contains(seat)) {
            throw new IllegalStateException("seat taken: " + seat);
        }
    }
    sequence++;
    String id = "R" + sequence;
    if (!channel.equals("ONLINE") && !channel.equals("BOX_OFFICE")) {
        throw new IllegalArgumentException("unknown channel: " + channel);
    }
    Money fee = channel.equals("ONLINE") ? Money.of("2.00").times(seats.size()) : Money.ZERO;
    LocalDateTime expiresAt = channel.equals("ONLINE")
            ? LocalDateTime.now(clock).plusMinutes(15)
            : null;
    takenSeats.addAll(seats);
    return new Reservation(id, channel, email, List.copyOf(seats), fee, expiresAt);
}

public Reservation reserveGroup(String email, List<String> seats) {
    if (seats.size() < 10) {
        throw new IllegalArgumentException("group needs 10+ seats");
    }
    for (String seat : seats) {
        if (takenSeats.contains(seat)) {
            throw new IllegalStateException("seat taken: " + seat);
        }
    }
    sequence++;
    String id = "R" + sequence;
    Money fee = Money.of("2.00").times(seats.size());
    LocalDateTime expiresAt = LocalDateTime.now(clock).plusMinutes(15);
    takenSeats.addAll(seats);
    return new Reservation(id, "ONLINE", email, List.copyOf(seats), fee, expiresAt);
}
```

**Po:**

```java
public Reservation reserve(String channel, String email, List<String> seats) {
    requireFree(seats);
    Reservation reservation = newReservation(channel, email, seats);
    takenSeats.addAll(seats);
    return reservation;
}

public Reservation reserveGroup(String email, List<String> seats) {
    if (seats.size() < 10) {
        throw new IllegalArgumentException("group needs 10+ seats");
    }
    requireFree(seats);
    Reservation reservation = newReservation("ONLINE", email, seats);
    takenSeats.addAll(seats);
    return reservation;
}

private void requireFree(List<String> seats) {
    for (String seat : seats) {
        if (takenSeats.contains(seat)) {
            throw new IllegalStateException("seat taken: " + seat);
        }
    }
}

private Reservation newReservation(String channel, String email, List<String> seats) {
    sequence++;
    String id = "R" + sequence;
    if (!channel.equals("ONLINE") && !channel.equals("BOX_OFFICE")) {
        throw new IllegalArgumentException("unknown channel: " + channel);
    }
    Money fee = channel.equals("ONLINE") ? Money.of("2.00").times(seats.size()) : Money.ZERO;
    LocalDateTime expiresAt = channel.equals("ONLINE")
            ? LocalDateTime.now(clock).plusMinutes(15)
            : null;
    return new Reservation(id, channel, email, List.copyOf(seats), fee, expiresAt);
}
```

**Uruchom:** `scripts/warsztat.sh test m6/s05` - zielone.
**Co powiedzieć:** kolejność efektów zostaje: najpierw sprawdzenie miejsc, potem numer, potem walidacja kanału. Gdybyśmy przy okazji "poprawili" kolejność, test to wychwyci.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s05 0 1`

### Krok 2: Extract Class - ReservationFactory

**Zmiany:**

1. Powstaje nowy plik `ReservationFactory.java` (Extract Class): przenosimy do niego `newReservation` jako publiczną metodę `create(channel, email, seats)` razem z polami `clock` i `sequence`.
2. Z `ReservationService` znikają pola `clock` i `sequence`; w ich miejsce pojawia się pole `factory`. Konstruktor `ReservationService(Clock clock)` sam tworzy fabrykę, więc jego sygnatura się nie zmienia.
3. `reserve` i `reserveGroup` wołają `factory.create(...)` zamiast `newReservation(...)`.

**Przed (`ReservationService.java`):**

```java
private final Clock clock;
private final Set<String> takenSeats = new HashSet<>();
private int sequence;

public ReservationService(Clock clock) {
    this.clock = clock;
}
```

(oraz metoda `newReservation` w wersji z kroku 1 - cała przechodzi do fabryki)

**Po (`ReservationFactory.java`, nowy plik):**

```java
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import pl.training.workshop.m6.s05_extractfactory.Reservation;
import pl.training.workshop.shared.Money;

/**
 * Extract Factory Class - cała wiedza o budowie rezerwacji (numeracja, opłata,
 * termin ważności) w jednej klasie. Pole sequence i zegar przeniesione razem z metodą.
 */
public final class ReservationFactory {
    private final Clock clock;
    private int sequence;

    public ReservationFactory(Clock clock) {
        this.clock = clock;
    }

    public Reservation create(String channel, String email, List<String> seats) {
        sequence++;
        String id = "R" + sequence;
        if (!channel.equals("ONLINE") && !channel.equals("BOX_OFFICE")) {
            throw new IllegalArgumentException("unknown channel: " + channel);
        }
        Money fee = channel.equals("ONLINE") ? Money.of("2.00").times(seats.size()) : Money.ZERO;
        LocalDateTime expiresAt = channel.equals("ONLINE")
                ? LocalDateTime.now(clock).plusMinutes(15)
                : null;
        return new Reservation(id, channel, email, List.copyOf(seats), fee, expiresAt);
    }
}
```

**Po (`ReservationService.java`):**

```java
private final ReservationFactory factory;
private final Set<String> takenSeats = new HashSet<>();

public ReservationService(Clock clock) {
    this.factory = new ReservationFactory(clock);
}

public Reservation reserve(String channel, String email, List<String> seats) {
    requireFree(seats);
    Reservation reservation = factory.create(channel, email, seats);
    takenSeats.addAll(seats);
    return reservation;
}

public Reservation reserveGroup(String email, List<String> seats) {
    if (seats.size() < 10) {
        throw new IllegalArgumentException("group needs 10+ seats");
    }
    requireFree(seats);
    Reservation reservation = factory.create("ONLINE", email, seats);
    takenSeats.addAll(seats);
    return reservation;
}
```

(metoda `requireFree` bez zmian; metoda `newReservation` znika, a wraz z nią importy `LocalDateTime` i `Money`)

**Uruchom:** test zielony.
**Co powiedzieć:** klienci serwisu niczego nie zauważyli. Serwis ma jedną odpowiedzialność: dostępność miejsc.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s05 1 2`

### Krok 3: fabryka jako zależność

**Zmiany:**

1. `ReservationService` dostaje drugi konstruktor `ReservationService(ReservationFactory factory)`, który zapisuje fabrykę w polu (z `Objects.requireNonNull`).
2. Dotychczasowy konstruktor `ReservationService(Clock clock)` zamieniamy na delegację `this(new ReservationFactory(clock))` - klienci serwisu nie muszą się zmieniać.

**Przed:**

```java
public ReservationService(Clock clock) {
    this.factory = new ReservationFactory(clock);
}
```

**Po:**

```java
/** Dotychczasowy konstruktor zostaje jako wygodny skrót - klienci nie muszą się zmieniać. */
public ReservationService(Clock clock) {
    this(new ReservationFactory(clock));
}

public ReservationService(ReservationFactory factory) {
    this.factory = Objects.requireNonNull(factory, "factory");
}
```

(dochodzi import `java.util.Objects`)

**Uruchom:** test zielony; `S05SolutionTest` testuje fabrykę osobno i pokazuje współdzieloną numerację.
**Co powiedzieć:** fabryka to zwykła zależność wstrzykiwana konstruktorem, nie globalny rejestr. Dwie usługi z jedną fabryką dzielą numerację - to decyzja korzenia kompozycji.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s05 2 3`

### Rozwiązanie i uzasadnienie

`ReservationFactory` wie, jak powstaje rezerwacja (numer, opłata, termin), `ReservationService` wie, kiedy wolno ją utworzyć. Każdą da się testować osobno.

### Pułapki

- "Naprawienie" spalania numerów w ramach refaktoryzacji - to zmiana zachowania (luki w numeracji mogą być wymagane przez księgowość albo przez nią zabronione).
- Zegar pobierany przez `LocalDateTime.now()` bez `Clock` - fabryka staje się nietestowalna.
- Fabryka ze statycznymi metodami i statycznym licznikiem - wraca globalny stan.

### Pytanie do sali

Czy numeracja rezerwacji powinna należeć do fabryki, czy do repozytorium? Co przemawia za każdą opcją?

## Scena s06. Encapsulate Composite with Builder - repertuar dnia

**Temat ze slajdów:** 6.4. Budowniczy dla struktury złożonej (Encapsulate Composite with Builder)
**Pakiet:** `pl.training.workshop.m6.s06_builder` · **Test:** `scripts/warsztat.sh test m6/s06`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `WeekendPlanner` składa drzewo dzień - sala - seans ręcznie z `new` i `add`, a węzły są mutowalne. Wprowadzamy `ScheduleBuilder`: najpierw z bieżącą salą, potem z niemutowalnymi rekordami i jednorazowym `build()`, na końcu z zagnieżdżoną lambdą dla każdej sali.

**Zasada:** Encapsulate Composite with Builder ukrywa budowę drzewa za API, które mówi "co" zbudować, a nie "jak". Jest uzasadniony, gdy budowa jest wieloetapowa i ma własne niezmienniki (kolejność, pusta grupa, unikalność nazw). Builder jest jednorazowy, a lambda gałęzi wykonuje się synchronicznie dokładnie raz.

**Efekt:** Wcięcia kodu planera odpowiadają poziomom repertuaru, a gotowego drzewa nie da się zmodyfikować. Unikalność nazw sal to świadomie dodany nowy niezmiennik - start pozwalał na duplikaty, więc dla błędnych danych zachowanie się zmienia.

### Co widzimy

`WeekendPlanner.plan(date)` buduje drzewo dzień - sala - seans ręcznie: dużo `new` i `add`, a o `day.add(hall2)` łatwo zapomnieć. Kod nie przypomina kształtu repertuaru, a węzły są mutowalne.

```java
Hall hall2 = new Hall("Sala 2");
if (weekend) {
    hall2.add(new Screening("Kraina Lodu", LocalTime.of(10, 0)));
}
hall2.add(new Screening("Amator", LocalTime.of(17, 30)));
day.add(hall2);
```

### Krok 1: klasyczny Builder z bieżącym węzłem

**Zmiany:**

1. Powstaje nowy plik `ScheduleBuilder.java`: builder trzyma budowany `DaySchedule` i pole `current` z bieżącą salą. Metoda `hall(name)` tworzy salę, dodaje ją do dnia i zapamiętuje jako bieżącą; `screening(title, hour, minute)` dodaje seans do bieżącej sali, a bez sali rzuca `IllegalStateException("screening without hall")`; `build()` zwraca dzień. Metody zwracają `this`, więc wywołania można łączyć w łańcuch.
2. `WeekendPlanner.plan` przepisujemy na wywołania buildera: znikają zmienne `hall1`-`hall3` oraz ręczne `new Hall`, `new Screening` i `day.add(...)`. Warunki `weekend` zostają jako zwykłe `if` wokół wywołań `screening`.
3. Węzły drzewa (`DaySchedule`, `Hall`, `Screening`) na razie bez zmian.

**Przed (`WeekendPlanner.java`):**

```java
public DaySchedule plan(LocalDate date) {
    DayOfWeek dayOfWeek = date.getDayOfWeek();
    boolean weekend = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    DaySchedule day = new DaySchedule(date);
    Hall hall1 = new Hall("Sala 1");
    hall1.add(new Screening("Diuna", LocalTime.of(18, 0)));
    hall1.add(new Screening("Diuna", LocalTime.of(21, 0)));
    day.add(hall1);
    Hall hall2 = new Hall("Sala 2");
    if (weekend) {
        hall2.add(new Screening("Kraina Lodu", LocalTime.of(10, 0)));
    }
    hall2.add(new Screening("Amator", LocalTime.of(17, 30)));
    day.add(hall2);
    Hall hall3 = new Hall("Sala 3 VIP");
    if (weekend) {
        hall3.add(new Screening("Amator", LocalTime.of(20, 0)));
    }
    day.add(hall3);
    return day;
}
```

**Po (`ScheduleBuilder.java`, nowy plik):**

```java
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Klasyczny Builder (Encapsulate Composite with Builder) - pamięta bieżącą salę,
 * więc klient nie operuje węzłami ani add. Drzewo pod spodem bez zmian.
 */
public final class ScheduleBuilder {
    private final DaySchedule day;
    private Hall current;

    public ScheduleBuilder(LocalDate date) {
        this.day = new DaySchedule(date);
    }

    public ScheduleBuilder hall(String name) {
        current = new Hall(name);
        day.add(current);
        return this;
    }

    public ScheduleBuilder screening(String title, int hour, int minute) {
        if (current == null) {
            throw new IllegalStateException("screening without hall");
        }
        current.add(new Screening(title, LocalTime.of(hour, minute)));
        return this;
    }

    public DaySchedule build() {
        return day;
    }
}
```

**Po (`WeekendPlanner.java`):**

```java
public DaySchedule plan(LocalDate date) {
    DayOfWeek dayOfWeek = date.getDayOfWeek();
    boolean weekend = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    ScheduleBuilder builder = new ScheduleBuilder(date)
            .hall("Sala 1")
            .screening("Diuna", 18, 0)
            .screening("Diuna", 21, 0)
            .hall("Sala 2");
    if (weekend) {
        builder.screening("Kraina Lodu", 10, 0);
    }
    builder.screening("Amator", 17, 30)
            .hall("Sala 3 VIP");
    if (weekend) {
        builder.screening("Amator", 20, 0);
    }
    return builder.build();
}
```

(import `LocalTime` znika z `WeekendPlanner`)

**Uruchom:** `scripts/warsztat.sh test m6/s06` - zielone (sobota i piątek z pustą salą VIP).
**Co powiedzieć:** klient mówi "co" zbudować. Seans przed salą to teraz jawny błąd (`screening without hall`).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s06 0 1`

### Krok 2: niemutowalne drzewo, builder jednorazowy

**Zmiany:**

1. Węzły drzewa zamieniamy na rekordy: `Screening(String title, LocalTime start)`, `Hall(String name, List<Screening> screenings)`, `DaySchedule(LocalDate date, List<Hall> halls)`. Metody `add` znikają, a kompaktowe konstruktory kopiują listy przez `List.copyOf` - gotowego drzewa nie da się zmienić.
2. `ScheduleBuilder` przestaje budować drzewo na bieżąco: zbiera dane w `LinkedHashMap<String, List<Screening>>`, a rekordy tworzy dopiero w `build()`.
3. Builder staje się jednorazowy: pole `built` i pomocnicza metoda `requireNotBuilt()` sprawiają, że drugie `build()` (i każde wywołanie po nim) rzuca `IllegalStateException("builder already used")`.
4. `hall(name)` odrzuca powtórzoną nazwę sali wyjątkiem `IllegalStateException("duplicate hall: ...")` - to świadomie dodany nowy niezmiennik.

**Przed (`Hall.java`):**

```java
import java.util.ArrayList;
import java.util.List;

public final class Hall {
    private final String name;
    private final List<Screening> screenings = new ArrayList<>();

    public Hall(String name) {
        this.name = name;
    }

    public void add(Screening screening) {
        screenings.add(screening);
    }

    public int size() {
        return screenings.size();
    }

    public String render() {
        StringBuilder text = new StringBuilder(name).append('\n');
        if (screenings.isEmpty()) {
            text.append("  (brak seansow)\n");
        }
        screenings.forEach(screening -> text.append(screening.render()));
        return text.toString();
    }
}
```

(`DaySchedule` i `Screening` analogicznie - mutowalne klasy z kroku 1)

**Po (`Screening.java`):**

```java
import java.time.LocalTime;

/** Liść jako rekord. */
public record Screening(String title, LocalTime start) {
    public String render() {
        return "  " + start + " " + title + "\n";
    }
}
```

**Po (`Hall.java`):**

```java
import java.util.List;

/** Niemutowalny węzeł - lista kopiowana w konstruktorze, bez add. */
public record Hall(String name, List<Screening> screenings) {
    public Hall {
        screenings = List.copyOf(screenings);
    }

    public String render() {
        StringBuilder text = new StringBuilder(name).append('\n');
        if (screenings.isEmpty()) {
            text.append("  (brak seansow)\n");
        }
        screenings.forEach(screening -> text.append(screening.render()));
        return text.toString();
    }
}
```

**Po (`DaySchedule.java`):**

```java
import java.time.LocalDate;
import java.util.List;

/** Niemutowalny korzeń - builder jest jedyną wygodną drogą budowy. */
public record DaySchedule(LocalDate date, List<Hall> halls) {
    public DaySchedule {
        halls = List.copyOf(halls);
    }

    public String render() {
        StringBuilder text = new StringBuilder()
                .append(date).append(' ').append(date.getDayOfWeek()).append('\n');
        int count = 0;
        for (Hall hall : halls) {
            text.append(hall.render());
            count += hall.screenings().size();
        }
        return text.append("Seansow: ").append(count).append('\n').toString();
    }
}
```

**Po (`ScheduleBuilder.java`):**

```java
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builder zbiera dane, a drzewo (rekordy) powstaje w build(). Builder jest jednorazowy -
 * drugie build() rzuca wyjątek, bo wynik nie może zależeć od późniejszych wywołań.
 */
public final class ScheduleBuilder {
    private final LocalDate date;
    private final Map<String, List<Screening>> halls = new LinkedHashMap<>();
    private List<Screening> current;
    private boolean built;

    public ScheduleBuilder(LocalDate date) {
        this.date = date;
    }

    public ScheduleBuilder hall(String name) {
        requireNotBuilt();
        if (halls.containsKey(name)) {
            throw new IllegalStateException("duplicate hall: " + name);
        }
        current = new ArrayList<>();
        halls.put(name, current);
        return this;
    }

    public ScheduleBuilder screening(String title, int hour, int minute) {
        requireNotBuilt();
        if (current == null) {
            throw new IllegalStateException("screening without hall");
        }
        current.add(new Screening(title, LocalTime.of(hour, minute)));
        return this;
    }

    public DaySchedule build() {
        requireNotBuilt();
        built = true;
        List<Hall> result = new ArrayList<>();
        halls.forEach((name, screenings) -> result.add(new Hall(name, screenings)));
        return new DaySchedule(date, result);
    }

    private void requireNotBuilt() {
        if (built) {
            throw new IllegalStateException("builder already used");
        }
    }
}
```

**Uruchom:** test zielony; `S06SolutionTest` sprawdza jednorazowość i niemutowalność.
**Co powiedzieć:** gdy builder jest jedyną drogą budowy, drzewo może stać się niemutowalne. Unikalność nazw sal to **nowy niezmiennik** - start pozwalał na duplikaty. Taką regułę zatwierdzamy świadomie, bo zmienia zachowanie dla błędnych danych.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s06 1 2`

### Krok 3: zagnieżdżony builder z lambdą

**Zmiany:**

1. W `ScheduleBuilder` metodę `hall(String name)` zastępujemy metodą `hall(String name, Consumer<HallBuilder> content)`: builder tworzy `HallBuilder`, wykonuje lambdę synchronicznie dokładnie raz i od razu dodaje gotową salę. Ukryty stan "bieżąca sala" znika.
2. Powstaje zagnieżdżona klasa statyczna `HallBuilder` z prywatnym konstruktorem i metodą `screening(title, hour, minute)`.
3. Konstruktor `ScheduleBuilder` staje się prywatny; wejściem jest statyczna metoda `ScheduleBuilder.day(date)`.
4. `WeekendPlanner.plan` przepisujemy na zagnieżdżone lambdy - wcięcia kodu odpowiadają poziomom drzewa.

**Przed (`ScheduleBuilder.java`):**

```java
public ScheduleBuilder hall(String name) {
    requireNotBuilt();
    if (halls.containsKey(name)) {
        throw new IllegalStateException("duplicate hall: " + name);
    }
    current = new ArrayList<>();
    halls.put(name, current);
    return this;
}
```

(reszta buildera - wersja z kroku 2)

**Po (`ScheduleBuilder.java`):**

```java
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Zagnieżdżony builder - sala konfigurowana lambdą, więc znika ukryty stan
 * "bieżąca sala". Lambda jest wywoływana synchronicznie, dokładnie raz.
 */
public final class ScheduleBuilder {
    private final LocalDate date;
    private final List<Hall> halls = new ArrayList<>();
    private boolean built;

    private ScheduleBuilder(LocalDate date) {
        this.date = date;
    }

    public static ScheduleBuilder day(LocalDate date) {
        return new ScheduleBuilder(date);
    }

    public ScheduleBuilder hall(String name, Consumer<HallBuilder> content) {
        requireNotBuilt();
        if (halls.stream().anyMatch(hall -> hall.name().equals(name))) {
            throw new IllegalStateException("duplicate hall: " + name);
        }
        HallBuilder hall = new HallBuilder();
        content.accept(hall);
        halls.add(new Hall(name, hall.screenings));
        return this;
    }

    public DaySchedule build() {
        requireNotBuilt();
        built = true;
        return new DaySchedule(date, halls);
    }

    private void requireNotBuilt() {
        if (built) {
            throw new IllegalStateException("builder already used");
        }
    }

    public static final class HallBuilder {
        private final List<Screening> screenings = new ArrayList<>();

        private HallBuilder() {
        }

        public HallBuilder screening(String title, int hour, int minute) {
            screenings.add(new Screening(title, LocalTime.of(hour, minute)));
            return this;
        }
    }
}
```

**Po (`WeekendPlanner.java`):**

```java
public DaySchedule plan(LocalDate date) {
    DayOfWeek dayOfWeek = date.getDayOfWeek();
    boolean weekend = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    return ScheduleBuilder.day(date)
            .hall("Sala 1", hall -> hall
                    .screening("Diuna", 18, 0)
                    .screening("Diuna", 21, 0))
            .hall("Sala 2", hall -> {
                if (weekend) {
                    hall.screening("Kraina Lodu", 10, 0);
                }
                hall.screening("Amator", 17, 30);
            })
            .hall("Sala 3 VIP", hall -> {
                if (weekend) {
                    hall.screening("Amator", 20, 0);
                }
            })
            .build();
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** wcięcia kodu odpowiadają poziomom drzewa, a ukryty stan "bieżąca sala" zniknął. Kontrakt lambdy: synchroniczna, wywołana dokładnie raz.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s06 2 3`

### Rozwiązanie i uzasadnienie

Builder jest uzasadniony, bo budowa drzewa jest wieloetapowa i ma niezmienniki (kolejność sal, pusta sala dozwolona, unikalne nazwy). Wynik jest niemutowalny.

### Pułapki

- Builder wielokrotnego użytku, którego `build()` zwraca wewnętrzną listę - kolejne wywołania zmieniają już zwrócone drzewo.
- Lambda zapamiętana i wywołana później (odroczenie) - zmienia kolejność i wynik.
- Współdzielone poddrzewo (DAG) - liczy się tyle razy, ile ścieżek do niego prowadzi.

### Pytanie do sali

Czy pusta sala w repertuarze to poprawny stan, czy błąd? Kto powinien o tym zdecydować - builder czy model?

## Scena s07. Move Embellishment to Decorator - dodatki do biletu

**Temat ze slajdów:** 6.6. Dekorator dla dodatków (Move Embellishment to Decorator)
**Pakiet:** `pl.training.workshop.m6.s07_decorator` · **Test:** `scripts/warsztat.sh test m6/s07`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `Ticket` ma flagi `vip`, `glasses`, `insurance` i te same `if` w `price()` i `description()`. Wydzielamy interfejs `PricedTicket` i przenosimy każdy dodatek do dekoratora, zaczynając od ubezpieczenia, a łańcuch składamy w `TicketAssembler`.

**Zasada:** Move Embellishment to Decorator przenosi opcjonalny dodatek wokół rdzenia do obiektu, który ma ten sam kontrakt i deleguje do środka. Kolejność owijania jest zachowaniem, więc składa się ją w jednym miejscu. Dekorator nie jest przezroczysty dla `instanceof`, `getClass`, tożsamości i `equals`.

**Efekt:** Rdzeń biletu nie ma flag, a nowy dodatek to nowa klasa i linia w assemblerze. Kosztem jest utrata pytania o typ: kto chce wiedzieć, czy bilet jest VIP, potrzebuje osobnego API zamiast `instanceof VipSeat`.

### Co widzimy

`Ticket` ma flagi `vip`, `glasses`, `insurance` i te same `if` w `price()` i `description()`. Większość biletów nie ma żadnego dodatku, a każdy nowy dodatek to kolejne pole. Opis ma ustaloną kolejność: VIP, okulary, ubezpieczenie.

```java
return title + " " + format
        + (vip ? " +VIP" : "")
        + (glasses ? " +okulary 3D" : "")
        + (insurance ? " +ubezpieczenie" : "");
```

### Krok 1: Extract Interface

**Zmiany:**

1. Powstaje nowy plik `PricedTicket.java` (Extract Interface): interfejs z metodami `Money price()` i `String description()`.
2. `Ticket` deklaruje `implements PricedTicket` - ciało bez zmian, flagi na razie zostają.
3. `TicketAssembler.assemble` zmienia typ zwracany z `Ticket` na `PricedTicket`.

**Przed (`TicketAssembler.java`):**

```java
public final class TicketAssembler {
    public Ticket assemble(TicketOrder order) {
        return new Ticket(order);
    }
}
```

**Po (`PricedTicket.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Wąski kontrakt wspólny dla rdzenia i przyszłych dekoratorów. */
public interface PricedTicket {
    Money price();

    String description();
}
```

**Po (`Ticket.java`):**

```java
public final class Ticket implements PricedTicket {
```

(tylko deklaracja klasy; ciało bez zmian)

**Po (`TicketAssembler.java`):**

```java
public PricedTicket assemble(TicketOrder order) {
    return new Ticket(order);
}
```

**Uruchom:** `scripts/warsztat.sh test m6/s07` - zielone.
**Co powiedzieć:** wąski kontrakt, który spełnią i rdzeń, i dekoratory. Składanie w jednym miejscu (assembler).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s07 0 1`

### Krok 2: pierwszy dodatek jako dekorator

**Zmiany:**

1. Powstaje nowy plik `Insurance.java`: rekord `Insurance(PricedTicket inner) implements PricedTicket` - `price()` dodaje 4.00 do `inner.price()`, a `description()` dokleja " +ubezpieczenie" do `inner.description()`.
2. Z `Ticket` znika pole `insurance` razem z jego `if` w `price()` i członem w `description()` (bezpieczne usunięcie).
3. W `TicketAssembler.assemble` rdzeń owijamy dekoratorem, gdy `order.insurance()`.

**Przed (`Ticket.java`):**

```java
private final boolean insurance;

public Ticket(TicketOrder order) {
    this.title = order.title();
    this.format = order.format();
    this.base = order.base();
    this.vip = order.vip();
    this.glasses = order.format().equals("3D") && !order.ownGlasses();
    this.insurance = order.insurance();
}

public Money price() {
    Money price = base;
    if (vip) {
        price = price.plus(Money.of("10.00"));
    }
    if (glasses) {
        price = price.plus(Money.of("3.00"));
    }
    if (insurance) {
        price = price.plus(Money.of("4.00"));
    }
    return price;
}

public String description() {
    return title + " " + format
            + (vip ? " +VIP" : "")
            + (glasses ? " +okulary 3D" : "")
            + (insurance ? " +ubezpieczenie" : "");
}
```

**Po (`Insurance.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/**
 * Pierwszy dodatek jako dekorator. Zaczynamy od ubezpieczenia, bo w opisie jest
 * ostatnie - dekorator dopisuje się na końcu opisu obiektu, który owija.
 */
public record Insurance(PricedTicket inner) implements PricedTicket {
    @Override
    public Money price() {
        return inner.price().plus(Money.of("4.00"));
    }

    @Override
    public String description() {
        return inner.description() + " +ubezpieczenie";
    }
}
```

**Po (`Ticket.java`):**

```java
public Ticket(TicketOrder order) {
    this.title = order.title();
    this.format = order.format();
    this.base = order.base();
    this.vip = order.vip();
    this.glasses = order.format().equals("3D") && !order.ownGlasses();
}

@Override
public Money price() {
    Money price = base;
    if (vip) {
        price = price.plus(Money.of("10.00"));
    }
    if (glasses) {
        price = price.plus(Money.of("3.00"));
    }
    return price;
}

@Override
public String description() {
    return title + " " + format
            + (vip ? " +VIP" : "")
            + (glasses ? " +okulary 3D" : "");
}
```

**Po (`TicketAssembler.java`):**

```java
public PricedTicket assemble(TicketOrder order) {
    PricedTicket ticket = new Ticket(order);
    if (order.insurance()) {
        ticket = new Insurance(ticket);
    }
    return ticket;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** zaczynamy od ubezpieczenia, bo w opisie jest **ostatnie** - dekorator dopisuje się na końcu. Gdybyśmy zaczęli od VIP, opis zmieniłby kolejność i test "wszystkie dodatki" by to złapał. Kolejność dekoratorów jest kontraktem.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s07 1 2`

### Krok 3: pozostałe dodatki, czysty rdzeń

**Zmiany:**

1. Powstają nowe pliki `VipSeat.java` i `Glasses3D.java`: dekoratory zbudowane tak samo jak `Insurance` (+10.00 i " +VIP"; +3.00 i " +okulary 3D").
2. Rdzeń `Ticket` staje się rekordem `Ticket(String title, String format, Money base)`: `price()` zwraca `base`, a `description()` to `title + " " + format`. Flagi `vip` i `glasses` oraz konstruktor przyjmujący `TicketOrder` znikają.
3. `TicketAssembler.assemble` składa cały łańcuch w ustalonej kolejności: rdzeń, potem `VipSeat`, `Glasses3D`, `Insurance`. Decyzja "czy okulary potrzebne" (format 3D i brak własnych) zostaje w assemblerze.

**Przed (`Ticket.java`):** wersja z kroku 2 - klasa z polami `title`, `format`, `base`, `vip`, `glasses`, konstruktorem z `TicketOrder` oraz warunkami w `price()` i `description()`.

**Po (`VipSeat.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Dopłata za miejsce VIP jako dekorator. */
public record VipSeat(PricedTicket inner) implements PricedTicket {
    @Override
    public Money price() {
        return inner.price().plus(Money.of("10.00"));
    }

    @Override
    public String description() {
        return inner.description() + " +VIP";
    }
}
```

**Po (`Glasses3D.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Okulary 3D jako dekorator; decyzja "czy potrzebne" została w fabryce. */
public record Glasses3D(PricedTicket inner) implements PricedTicket {
    @Override
    public Money price() {
        return inner.price().plus(Money.of("3.00"));
    }

    @Override
    public String description() {
        return inner.description() + " +okulary 3D";
    }
}
```

**Po (`Ticket.java`):**

```java
import pl.training.workshop.shared.Money;

/** Czysty rdzeń - tylko to, co ma każdy bilet. Bez flag. */
public record Ticket(String title, String format, Money base) implements PricedTicket {
    @Override
    public Money price() {
        return base;
    }

    @Override
    public String description() {
        return title + " " + format;
    }
}
```

(import `TicketOrder` znika z `Ticket`)

**Po (`TicketAssembler.java`):**

```java
public PricedTicket assemble(TicketOrder order) {
    PricedTicket ticket = new Ticket(order.title(), order.format(), order.base());
    if (order.vip()) {
        ticket = new VipSeat(ticket);
    }
    if (order.format().equals("3D") && !order.ownGlasses()) {
        ticket = new Glasses3D(ticket);
    }
    if (order.insurance()) {
        ticket = new Insurance(ticket);
    }
    return ticket;
}
```

**Uruchom:** test zielony; `S07SolutionTest` dokumentuje granice przezroczystości.
**Co powiedzieć:** `ticket instanceof VipSeat` zwraca `false`, gdy VIP jest owinięty ubezpieczeniem. `equals` rdzenia i udekorowanego biletu też się różni. Kto pyta o typ albo tożsamość, potrzebuje innego API (np. `features()`).
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s07 2 3`

### Rozwiązanie i uzasadnienie

Rdzeń bez flag, trzy dekoratory z tym samym kontraktem, łańcuch składany w jednej fabryce w ustalonej kolejności.

### Pułapki

- Ślepe delegowanie `equals` do `inner` - łamie symetrię (`core.equals(vip)` różne od `vip.equals(core)`).
- Kod sprawdzający `getClass()`, `instanceof`, synchronizujący na obiekcie albo serializujący go - dekorator nie jest przezroczysty.
- Dekorator z efektem ubocznym (audyt), którego błąd zasłania błąd rdzenia.

### Pytanie do sali

Kasa chce wydrukować "Miejsce VIP" na bilecie. Jak to zrobić, nie używając `instanceof VipSeat`?

## Scena s08. Replace State-Altering Conditionals with State - status rezerwacji

**Temat ze slajdów:** 6.7. Stan: wynik
**Pakiet:** `pl.training.workshop.m6.s08_state` · **Test:** `scripts/warsztat.sh test m6/s08`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `Reservation` w każdej operacji sprawdza i zmienia pole `status`, więc reguły przejść są rozsiane po metodach. Zaczynamy od tabeli przejść w teście, zastępujemy pole obiektem stanu i przenosimy `pay`, `use`, `expire`, `cancel` do stanów po jednej akcji.

**Zasada:** State pasuje, gdy zachowanie operacji zależy od bieżącego stanu obiektu i zmienia się razem z przejściami. Kontekst deleguje do obiektu stanu, a niedozwolone przejście domyślnie rzuca wyjątek - pusta metoda po cichu zmieniłaby zachowanie. Od Strategy różni się tym, że stan zmienia się w czasie życia obiektu, zwykle na skutek jego własnych operacji.

**Efekt:** Tabelę przejść da się przeczytać z kodu stanów, a `Reservation` tylko deleguje i przechowuje dane. Kolejność "obciążenie - zmiana stanu - efekt" zostaje jak w start, więc awaria bramki nadal zostawia rezerwację w stanie NEW.

### Co widzimy

`Reservation` ma pole `status` i w każdej operacji (`pay`, `use`, `expire`, `cancel`) warunki sprawdzające i zmieniające status. Reguły przejść NEW -> PAID -> USED, NEW -> EXPIRED, NEW/PAID -> CANCELLED są rozsiane po metodach. `pay` najpierw obciąża bramkę, potem zmienia stan: gdy bramka rzuci wyjątek, rezerwacja zostaje NEW.

```java
public void cancel() {
    if (status == Status.NEW) {
        status = Status.CANCELLED;
        effects.add("seats released");
    } else if (status == Status.PAID) {
        status = Status.CANCELLED;
        effects.add("refund");
        effects.add("seats released");
    } else {
        throw new IllegalStateException("cannot cancel in " + status);
    }
}
```

**Najpierw tabela przejść.** `S08EquivalenceTest` zawiera tabelę 5 stanów x 4 akcje (20 wierszy) plus przypadek awarii bramki. Każdy wiersz sprawdza status końcowy, efekty w kolejności i komunikat wyjątku. Pokaż ją na rzutniku przed pierwszym ruchem.

### Krok 1: obiekt stanu zamiast pola status

**Zmiany:**

1. Wewnątrz `Reservation` powstaje prywatny `sealed interface ReservationState` z jedyną metodą `status()` oraz stany jako enumy: `NewState.INSTANCE`, `PaidState.INSTANCE` i wspólny `ClosedState` ze stałymi `USED`, `EXPIRED`, `CANCELLED`.
2. Pole `Status status` zastępujemy polem `ReservationState state = NewState.INSTANCE`; warunki w operacjach porównują teraz `state.status()`.
3. Powtarzalne fragmenty wydzielamy do prywatnych metod (Extract Method): `charge()` obciąża bramkę, `moveTo(next)` zmienia stan, `record(effect)` dopisuje efekt.

**Przed:**

```java
private Status status = Status.NEW;

@Override
public void pay() {
    if (status != Status.NEW) {
        throw new IllegalStateException("cannot pay in " + status);
    }
    payments.charge(id);
    status = Status.PAID;
    effects.add("charged");
}

@Override
public void use() {
    if (status != Status.PAID) {
        throw new IllegalStateException("cannot use in " + status);
    }
    status = Status.USED;
    effects.add("gate opened");
}

@Override
public void expire() {
    if (status != Status.NEW) {
        throw new IllegalStateException("cannot expire in " + status);
    }
    status = Status.EXPIRED;
    effects.add("seats released");
}

@Override
public void cancel() {
    if (status == Status.NEW) {
        status = Status.CANCELLED;
        effects.add("seats released");
    } else if (status == Status.PAID) {
        status = Status.CANCELLED;
        effects.add("refund");
        effects.add("seats released");
    } else {
        throw new IllegalStateException("cannot cancel in " + status);
    }
}

@Override
public Status status() {
    return status;
}
```

**Po:**

```java
private ReservationState state = NewState.INSTANCE;

@Override
public void pay() {
    if (state.status() != Status.NEW) {
        throw new IllegalStateException("cannot pay in " + state.status());
    }
    charge();
    moveTo(PaidState.INSTANCE);
    record("charged");
}

@Override
public void use() {
    if (state.status() != Status.PAID) {
        throw new IllegalStateException("cannot use in " + state.status());
    }
    moveTo(ClosedState.USED);
    record("gate opened");
}

@Override
public void expire() {
    if (state.status() != Status.NEW) {
        throw new IllegalStateException("cannot expire in " + state.status());
    }
    moveTo(ClosedState.EXPIRED);
    record("seats released");
}

@Override
public void cancel() {
    if (state.status() == Status.NEW) {
        moveTo(ClosedState.CANCELLED);
        record("seats released");
    } else if (state.status() == Status.PAID) {
        moveTo(ClosedState.CANCELLED);
        record("refund");
        record("seats released");
    } else {
        throw new IllegalStateException("cannot cancel in " + state.status());
    }
}

@Override
public Status status() {
    return state.status();
}

private void charge() {
    payments.charge(id);
}

private void moveTo(ReservationState next) {
    state = next;
}

private void record(String effect) {
    effects.add(effect);
}

private sealed interface ReservationState permits NewState, PaidState, ClosedState {
    Status status();
}

private enum NewState implements ReservationState {
    INSTANCE;

    @Override
    public Status status() {
        return Status.NEW;
    }
}

private enum PaidState implements ReservationState {
    INSTANCE;

    @Override
    public Status status() {
        return Status.PAID;
    }
}

/** Stany końcowe - żadne przejście nie jest dozwolone. */
private enum ClosedState implements ReservationState {
    USED(Status.USED), EXPIRED(Status.EXPIRED), CANCELLED(Status.CANCELLED);

    private final Status status;

    ClosedState(Status status) {
        this.status = status;
    }

    @Override
    public Status status() {
        return status;
    }
}
```

(pola `id`, `payments`, `effects`, konstruktor i metoda `effects()` bez zmian)

**Uruchom:** `scripts/warsztat.sh test m6/s08` - 84 testy zielone.
**Co powiedzieć:** stany końcowe to jeden enum z trzema stałymi - wszystkie zachowują się tak samo (każde przejście jest błędem).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s08 0 1`

### Krok 2: pay i use do stanów

**Zmiany:**

1. Interfejs stanu dostaje metody domyślne `pay(Reservation reservation)` i `use(Reservation reservation)`, które rzucają wyjątek przez prywatną metodę `invalid(action)` - komunikat identyczny jak w start.
2. `NewState` nadpisuje `pay`: obciążenie (`reservation.charge()`), przejście do `PaidState.INSTANCE`, efekt "charged". `PaidState` nadpisuje `use`: przejście do `ClosedState.USED`, efekt "gate opened".
3. W kontekście metody `pay()` i `use()` tylko delegują: `state.pay(this)` i `state.use(this)`; ich warunki `if` znikają.

**Przed:**

```java
@Override
public void pay() {
    if (state.status() != Status.NEW) {
        throw new IllegalStateException("cannot pay in " + state.status());
    }
    charge();
    moveTo(PaidState.INSTANCE);
    record("charged");
}

@Override
public void use() {
    if (state.status() != Status.PAID) {
        throw new IllegalStateException("cannot use in " + state.status());
    }
    moveTo(ClosedState.USED);
    record("gate opened");
}
```

**Po (kontekst):**

```java
@Override
public void pay() {
    state.pay(this);
}

@Override
public void use() {
    state.use(this);
}
```

**Po (interfejs stanu):**

```java
private sealed interface ReservationState permits NewState, PaidState, ClosedState {
    Status status();

    default void pay(Reservation reservation) {
        throw invalid("pay");
    }

    default void use(Reservation reservation) {
        throw invalid("use");
    }

    private IllegalStateException invalid(String action) {
        return new IllegalStateException("cannot " + action + " in " + status());
    }
}
```

**Po (nadpisania w stanach):**

```java
private enum NewState implements ReservationState {
    INSTANCE;

    @Override
    public Status status() {
        return Status.NEW;
    }

    @Override
    public void pay(Reservation reservation) {
        reservation.charge();
        reservation.moveTo(PaidState.INSTANCE);
        reservation.record("charged");
    }
}

private enum PaidState implements ReservationState {
    INSTANCE;

    @Override
    public Status status() {
        return Status.PAID;
    }

    @Override
    public void use(Reservation reservation) {
        reservation.moveTo(ClosedState.USED);
        reservation.record("gate opened");
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** domyślna metoda **rzuca wyjątek**, nie jest pusta - pusta metoda po cichu zmieniłaby zachowanie niedozwolonych przejść. Kolejność "obciążenie - zmiana stanu - efekt" zostaje dokładnie jak w start; test awarii bramki to pilnuje.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s08 1 2`

### Krok 3: expire i cancel do stanów

**Zmiany:**

1. Interfejs stanu dostaje domyślne metody `expire(Reservation)` i `cancel(Reservation)` rzucające `invalid(...)`.
2. `NewState` nadpisuje `expire` (przejście do `ClosedState.EXPIRED`, efekt "seats released") i `cancel` (przejście do `ClosedState.CANCELLED`, efekt "seats released"). `PaidState` nadpisuje `cancel` (CANCELLED, efekty "refund" i "seats released"). Warunek `if/else if` z kontekstu rozkłada się na dwa stany.
3. W kontekście `expire()` i `cancel()` tylko delegują: `state.expire(this)` i `state.cancel(this)`.

**Przed:**

```java
@Override
public void expire() {
    if (state.status() != Status.NEW) {
        throw new IllegalStateException("cannot expire in " + state.status());
    }
    moveTo(ClosedState.EXPIRED);
    record("seats released");
}

@Override
public void cancel() {
    if (state.status() == Status.NEW) {
        moveTo(ClosedState.CANCELLED);
        record("seats released");
    } else if (state.status() == Status.PAID) {
        moveTo(ClosedState.CANCELLED);
        record("refund");
        record("seats released");
    } else {
        throw new IllegalStateException("cannot cancel in " + state.status());
    }
}
```

**Po (kontekst):**

```java
@Override
public void expire() {
    state.expire(this);
}

@Override
public void cancel() {
    state.cancel(this);
}
```

**Po (interfejs stanu - nowe metody domyślne obok `pay` i `use`):**

```java
default void expire(Reservation reservation) {
    throw invalid("expire");
}

default void cancel(Reservation reservation) {
    throw invalid("cancel");
}
```

**Po (nadpisania w `NewState`):**

```java
@Override
public void expire(Reservation reservation) {
    reservation.moveTo(ClosedState.EXPIRED);
    reservation.record("seats released");
}

@Override
public void cancel(Reservation reservation) {
    reservation.moveTo(ClosedState.CANCELLED);
    reservation.record("seats released");
}
```

**Po (nadpisanie w `PaidState`):**

```java
@Override
public void cancel(Reservation reservation) {
    reservation.moveTo(ClosedState.CANCELLED);
    reservation.record("refund");
    reservation.record("seats released");
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** tabelę przejść da się teraz przeczytać z kodu stanów. Stany są bezstanowymi stałymi, dane zostają w `Reservation`.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s08 2 3`

### Rozwiązanie i uzasadnienie

Kontekst tylko deleguje. Każdy stan nadpisuje wyłącznie dozwolone przejścia, reszta rzuca wyjątek z tym samym komunikatem co start, a stan po błędzie się nie zmienia.

### Pułapki

- Zmiana stanu przed efektem zewnętrznym (albo odwrotnie) "przy okazji" - to inna semantyka przy awarii.
- `volatile` na polu stanu nie daje atomowości przejścia przy współbieżnych `pay` i `cancel`.
- Przy dwóch stanach i jednej akcji `switch` bywa czytelniejszy niż hierarchia.
- Kilka niezależnych osi stanu (płatność, obecność) w jednej hierarchii - eksplozja klas.

### Pytanie do sali

Czym różni się State od Strategy, skoro oba to "obiekt, któremu delegujemy"?

## Scena s09. Replace Hard-coded Notifications with Observer - po opłaceniu

**Temat ze slajdów:** 6.8. Obserwator (Replace Hard-coded Notifications with Observer)
**Pakiet:** `pl.training.workshop.m6.s09_observer` · **Test:** `scripts/warsztat.sh test m6/s09`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `PaymentService.confirm` po zapisaniu opłaty na sztywno wysyła mail, SMS i nalicza punkty lojalnościowe. Wprowadzamy zdarzenie `ReservationPaid`, zamieniamy trzech odbiorców na implementacje `PaymentListener`, a subskrypcje przenosimy do korzenia kompozycji `PaymentServices`.

**Zasada:** Observer odwraca zależność: publikujący zna tylko interfejs odbiorcy, a odbiorcy są do niego rejestrowani z zewnątrz. Kontrakt musi być jawny - synchroniczność, kolejność, polityka błędów (tu fail-fast) i wyrejestrowanie. Dodanie nowych odbiorców to rozszerzenie zachowania, a nie część refaktoryzacji.

**Efekt:** Serwis nie importuje `Mailer`, `SmsGateway` ani `LoyaltyProgram`, a odbiorcy są wołani w kolejności subskrypcji jak w start. Zostaje ta sama semantyka błędów: awaria SMS przerywa naliczanie punktów, a jej zmiana byłaby osobną decyzją.

### Co widzimy

Serwis powstaje w korzeniu kompozycji `PaymentServices.standard(mailer, sms, loyalty)`. `PaymentService.confirm` zapisuje opłatę, a potem na sztywno wysyła mail, SMS i nalicza punkty lojalnościowe (1 pkt za pełne 10.00). Semantyka do zachowania: **kolejność** mail - SMS - punkty i **fail-fast**: wyjątek w SMS przerywa, punkty nie są naliczone, ale opłata jest już zapisana.

```java
paid.add(payment.reservationId());
mailer.send(payment.email(), "Potwierdzenie platnosci " + ...);
sms.send(payment.phone(), "Oplacono " + payment.reservationId());
loyalty.addPoints(payment.email(), payment.amount().amount().intValue() / 10);
```

Test używa fake'ów zapisujących do wspólnego logu i sprawdza kolejność oraz awarie w mailu i SMS.

### Krok 1: zdarzenie i Extract Method

**Zmiany:**

1. Powstaje nowy plik `ReservationPaid.java`: rekord zdarzenia z danymi potrzebnymi odbiorcom (`reservationId`, `email`, `phone`, `amount`).
2. Trzy powiadomienia z `confirm` wydzielamy do prywatnej metody `notifyPaid(ReservationPaid event)` (Extract Method); w jej ciele dane pochodzą ze zdarzenia (`event.email()` itd.), nie z `payment`.
3. `confirm` po zapisaniu opłaty tworzy zdarzenie i woła `notifyPaid(...)`.

**Przed (`PaymentService.java`):**

```java
paid.add(payment.reservationId());
mailer.send(payment.email(),
        "Potwierdzenie platnosci " + payment.reservationId() + ": " + payment.amount());
sms.send(payment.phone(), "Oplacono " + payment.reservationId());
loyalty.addPoints(payment.email(), payment.amount().amount().intValue() / 10);
```

**Po (`ReservationPaid.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Zdarzenie - fakt "rezerwacja opłacona" z danymi potrzebnymi odbiorcom. */
public record ReservationPaid(String reservationId, String email, String phone, Money amount) {
}
```

**Po (`PaymentService.java`):**

```java
paid.add(payment.reservationId());
notifyPaid(new ReservationPaid(
        payment.reservationId(), payment.email(), payment.phone(), payment.amount()));
```

```java
private void notifyPaid(ReservationPaid event) {
    mailer.send(event.email(),
            "Potwierdzenie platnosci " + event.reservationId() + ": " + event.amount());
    sms.send(event.phone(), "Oplacono " + event.reservationId());
    loyalty.addPoints(event.email(), event.amount().amount().intValue() / 10);
}
```

**Uruchom:** `scripts/warsztat.sh test m6/s09` - zielone.
**Co powiedzieć:** zdarzenie to fakt z danymi potrzebnymi odbiorcom. Jeszcze nic nie jest dynamiczne.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s09 0 1`

### Krok 2: odbiorcy jako obserwatorzy

**Zmiany:**

1. Powstaje nowy plik `PaymentListener.java`: interfejs funkcyjny z metodą `onPaid(ReservationPaid event)`.
2. Powstają trzy nowe pliki obserwatorów: rekordy `MailConfirmation(Mailer mailer)`, `SmsConfirmation(SmsGateway sms)` i `LoyaltyPoints(LoyaltyProgram loyalty)`; każdy przejmuje jedną linię z `notifyPaid`.
3. `PaymentService` zamiast pól `mailer`, `sms`, `loyalty` trzyma pole `List<PaymentListener> listeners`; konstruktor (sygnatura bez zmian) buduje `List.of(...)` z trzech obserwatorów w starej kolejności.
4. `notifyPaid` staje się pętlą po słuchaczach, celowo bez `try/catch` - fail-fast jak w start.

**Przed (`PaymentService.java`):**

```java
private final Mailer mailer;
private final SmsGateway sms;
private final LoyaltyProgram loyalty;
private final List<String> paid = new ArrayList<>();

public PaymentService(Mailer mailer, SmsGateway sms, LoyaltyProgram loyalty) {
    this.mailer = mailer;
    this.sms = sms;
    this.loyalty = loyalty;
}
```

```java
private void notifyPaid(ReservationPaid event) {
    mailer.send(event.email(),
            "Potwierdzenie platnosci " + event.reservationId() + ": " + event.amount());
    sms.send(event.phone(), "Oplacono " + event.reservationId());
    loyalty.addPoints(event.email(), event.amount().amount().intValue() / 10);
}
```

**Po (`PaymentListener.java`, nowy plik):**

```java
/** Kontrakt obserwatora - subject zna tylko ten interfejs. Wywołanie synchroniczne. */
@FunctionalInterface
public interface PaymentListener {
    void onPaid(ReservationPaid event);
}
```

**Po (`MailConfirmation.java`, nowy plik):**

```java
import pl.training.workshop.m6.s09_observer.Mailer;

/** Obserwator - potwierdzenie mailem. */
public record MailConfirmation(Mailer mailer) implements PaymentListener {
    @Override
    public void onPaid(ReservationPaid event) {
        mailer.send(event.email(),
                "Potwierdzenie platnosci " + event.reservationId() + ": " + event.amount());
    }
}
```

**Po (`SmsConfirmation.java`, nowy plik):**

```java
import pl.training.workshop.m6.s09_observer.SmsGateway;

/** Obserwator - potwierdzenie SMS. */
public record SmsConfirmation(SmsGateway sms) implements PaymentListener {
    @Override
    public void onPaid(ReservationPaid event) {
        sms.send(event.phone(), "Oplacono " + event.reservationId());
    }
}
```

**Po (`LoyaltyPoints.java`, nowy plik):**

```java
import pl.training.workshop.m6.s09_observer.LoyaltyProgram;

/** Obserwator - 1 punkt za każde pełne 10.00. */
public record LoyaltyPoints(LoyaltyProgram loyalty) implements PaymentListener {
    @Override
    public void onPaid(ReservationPaid event) {
        loyalty.addPoints(event.email(), event.amount().amount().intValue() / 10);
    }
}
```

**Po (`PaymentService.java`):**

```java
private final List<PaymentListener> listeners;
private final List<String> paid = new ArrayList<>();

public PaymentService(Mailer mailer, SmsGateway sms, LoyaltyProgram loyalty) {
    this.listeners = List.of(
            new MailConfirmation(mailer), new SmsConfirmation(sms), new LoyaltyPoints(loyalty));
}
```

```java
private void notifyPaid(ReservationPaid event) {
    for (PaymentListener listener : listeners) {
        listener.onPaid(event);
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** konstruktor bez zmian, relacja wciąż "ci sami trzej odbiorcy" - to nadal czysta refaktoryzacja.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s09 1 2`

### Krok 3: subscribe i korzeń kompozycji

**Zmiany:**

1. Powstaje nowy plik `Subscription.java`: interfejs funkcyjny rozszerzający `AutoCloseable`, z `close()` bez deklarowanych wyjątków.
2. `PaymentService` dostaje metodę `subscribe(PaymentListener)`: opakowuje słuchacza w prywatną klasę `Registration`, dodaje go do listy `CopyOnWriteArrayList` i zwraca `Subscription`, którego `close()` wyrejestrowuje idempotentnie (flaga `AtomicBoolean`).
3. Konstruktor serwisu staje się bezargumentowy - importy `Mailer`, `SmsGateway`, `LoyaltyProgram` znikają z serwisu. `confirm` publikuje zdarzenie pętlą po rejestracjach; prywatna metoda `notifyPaid` znika.
4. Subskrypcje przenosimy do istniejącego `PaymentServices.standard(...)`: korzeń kompozycji tworzy serwis i rejestruje trzech odbiorców w starej kolejności.

**Przed (`PaymentService.java`):**

```java
public PaymentService(Mailer mailer, SmsGateway sms, LoyaltyProgram loyalty) {
    this.listeners = List.of(
            new MailConfirmation(mailer), new SmsConfirmation(sms), new LoyaltyPoints(loyalty));
}
```

**Po (`Subscription.java`, nowy plik):**

```java
/** Uchwyt subskrypcji - close() wyrejestrowuje, idempotentnie. */
@FunctionalInterface
public interface Subscription extends AutoCloseable {
    @Override
    void close();
}
```

**Po (`PaymentService.java`):**

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import pl.training.workshop.m6.s09_observer.Payment;

public final class PaymentService {
    private final List<Registration> listeners = new CopyOnWriteArrayList<>();
    private final List<String> paid = new ArrayList<>();

    public Subscription subscribe(PaymentListener listener) {
        Registration registration = new Registration(Objects.requireNonNull(listener, "listener"));
        listeners.add(registration);
        AtomicBoolean active = new AtomicBoolean(true);
        return () -> {
            if (active.compareAndSet(true, false)) {
                listeners.remove(registration);
            }
        };
    }

    public void confirm(Payment payment) {
        if (payment.amount().amount().signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        paid.add(payment.reservationId());
        ReservationPaid event = new ReservationPaid(
                payment.reservationId(), payment.email(), payment.phone(), payment.amount());
        for (Registration registration : listeners) {
            registration.listener().onPaid(event);
        }
    }

    public List<String> paid() {
        return List.copyOf(paid);
    }

    /** Osobny obiekt na każde subscribe - ta sama lambda zapisana dwa razy to dwie rejestracje. */
    private static final class Registration {
        private final PaymentListener listener;

        private Registration(PaymentListener listener) {
            this.listener = listener;
        }

        PaymentListener listener() {
            return listener;
        }
    }
}
```

**Po (`PaymentServices.java`):**

```java
public static PaymentService standard(Mailer mailer, SmsGateway sms, LoyaltyProgram loyalty) {
    PaymentService service = new PaymentService();
    service.subscribe(new MailConfirmation(mailer));
    service.subscribe(new SmsConfirmation(sms));
    service.subscribe(new LoyaltyPoints(loyalty));
    return service;
}
```

**Uruchom:** test zielony; `S09SolutionTest` pokazuje podwójną subskrypcję, idempotentne wyrejestrowanie i nowego odbiorcę.
**Co powiedzieć:** `Registration` jest klasą, nie rekordem - rekord z tą samą lambdą byłby `equals` i `remove` usunąłby cudzą rejestrację. Dodanie czwartego odbiorcy (push) to już **rozszerzenie** zachowania, zatwierdzane osobno.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s09 2 3`

### Rozwiązanie i uzasadnienie

Serwis zna tylko `PaymentListener`. Kontrakt jest jawny: synchronicznie, w kolejności subskrypcji, fail-fast, iteracja po migawce.

### Pułapki

- "Przy okazji" dodany `try/catch` wokół każdego odbiorcy - zmienia politykę błędów (punkty naliczone mimo awarii SMS).
- Asynchroniczne powiadamianie (Executor) - inny wątek, inna transakcja, inna kolejność.
- Odbiorca usunięty w trakcie publikacji może być jeszcze wywołany w bieżącej (migawka).
- Niezamknięta subskrypcja trzyma przy życiu graf obiektów.

### Pytanie do sali

Czy błąd wysyłki SMS powinien przerywać naliczanie punktów? Kto o tym decyduje i gdzie to zapisać?

## Scena s10. Replace Implicit Tree with Composite - zestawy baru

**Temat ze slajdów:** 6.9. Kompozyt zamiast ukrytego drzewa (Replace Implicit Tree with Composite)
**Pakiet:** `pl.training.workshop.m6.s10_implicittree` · **Test:** `scripts/warsztat.sh test m6/s10`
**Czas:** ~15 min

### W skrócie

**Co robimy:** Zestaw combo to zagnieżdżona lista, w której pierwszy element jest nazwą, a `BarMenu` powtarza `instanceof` i rzutowania. Budujemy obok jawny Composite (`Product`, `Combo`) z mapperem ze starego formatu, a potem przenosimy na niego `price` i `render` po jednej operacji.

**Zasada:** Replace Implicit Tree with Composite zamienia drzewo ukryte w konwencji danych na jawne typy liścia i węzła. Mapper tłumaczy stary format i zgłasza błąd dla danych, których nie da się wiernie odwzorować. Stara i nowa reprezentacja żyją obok siebie, a test różnicowy potwierdza zgodność, ale nie zastępuje niezależnych oczekiwań.

**Efekt:** `BarMenu` nie ma `instanceof` ani rzutowań, a komunikaty błędów zostają jak w start. Format trwały (zagnieżdżone listy) się nie zmienia - jego zmiana to osobna decyzja z osobnym testem.

### Co widzimy

Zestaw combo to zagnieżdżona lista: pierwszy element to nazwa, kolejne to `"nazwa=cena"` albo podlisty. `BarMenu.price` i `BarMenu.render` powtarzają `instanceof` i rzutowania, a `render` dla każdego węzła liczy cenę od nowa.

```java
List.of("Zestaw Duo", "Popcorn L=18.00",
        List.of("Napoje", "Cola 0.5=9.00", "Cola 0.5=9.00"), "Nachos=14.00")
```

Testy: `S10EquivalenceTest` (niezależne oczekiwania policzone ręcznie, także błędy) i `S10DifferentialTest` (500 losowych drzew ze stałym ziarnem - stara reprezentacja kontra nowa).

### Krok 1: Composite i mapper obok starego kodu

**Zmiany:**

1. Powstają nowe pliki `MenuItem.java`, `Product.java` i `Combo.java`: `sealed interface MenuItem` z metodami `name()`, `price()` i `render(depth, text)`, liść `Product(String name, Money price)` oraz niemutowalny węzeł `Combo(String name, List<MenuItem> items)`, którego cena to suma elementów.
2. Powstaje nowy plik `MenuMapper.java`: statyczna metoda `fromNested(List<?>)` tłumaczy stary format na drzewo i zachowuje komunikaty błędów starego kodu ("combo needs a name", "product needs a price: ...", "unsupported element: ...").
3. `BarMenu` zostaje bez zmian - obie reprezentacje żyją obok siebie, porównuje je test różnicowy.

**Przed:** brak - nowe pliki `MenuItem.java`, `Product.java`, `Combo.java`, `MenuMapper.java`; stary kod nietknięty.

**Po (`MenuItem.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Jawny Composite - produkt (liść) albo zestaw (węzeł). */
public sealed interface MenuItem permits Product, Combo {
    String name();

    Money price();

    void render(int depth, StringBuilder text);
}
```

**Po (`Product.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Liść - produkt baru z ceną. */
public record Product(String name, Money price) implements MenuItem {
    @Override
    public void render(int depth, StringBuilder text) {
        text.append("  ".repeat(depth)).append(name).append(' ').append(price).append('\n');
    }
}
```

**Po (`Combo.java`, nowy plik):**

```java
import java.util.List;

import pl.training.workshop.shared.Money;

/** Węzeł - zestaw, którego cena to suma elementów. Niemutowalny. */
public record Combo(String name, List<MenuItem> items) implements MenuItem {
    public Combo {
        items = List.copyOf(items);
    }

    @Override
    public Money price() {
        Money total = Money.ZERO;
        for (MenuItem item : items) {
            total = total.plus(item.price());
        }
        return total;
    }

    @Override
    public void render(int depth, StringBuilder text) {
        text.append("  ".repeat(depth)).append(name).append(' ').append(price()).append('\n');
        items.forEach(item -> item.render(depth + 1, text));
    }
}
```

**Po (`MenuMapper.java`, nowy plik):**

```java
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Mapper starego formatu (zagnieżdżone listy) na Composite. Zachowuje komunikaty
 * błędów starego kodu - to też jest obserwowalne zachowanie.
 */
public final class MenuMapper {
    private MenuMapper() {
    }

    public static Combo fromNested(List<?> combo) {
        if (combo.isEmpty() || !(combo.getFirst() instanceof String name)) {
            throw new IllegalArgumentException("combo needs a name");
        }
        List<MenuItem> items = new ArrayList<>();
        for (Object element : combo.subList(1, combo.size())) {
            items.add(switch (element) {
                case String product -> product(product);
                case List<?> nested -> fromNested(nested);
                default -> throw new IllegalArgumentException("unsupported element: " + element);
            });
        }
        return new Combo(name, items);
    }

    private static Product product(String text) {
        if (!text.contains("=")) {
            throw new IllegalArgumentException("product needs a price: " + text);
        }
        int separator = text.indexOf('=');
        return new Product(text.substring(0, separator), Money.of(text.substring(separator + 1)));
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m6/s10` - zielone, w tym `compositeFromMapperMatchesLegacyAlready`.
**Co powiedzieć:** obie reprezentacje żyją obok siebie. Mapper zachowuje komunikaty błędów starego kodu - to też obserwowalne zachowanie.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s10 0 1`

### Krok 2: price na Composite

**Zmiany:**

1. Ciało `BarMenu.price` zastępujemy jedną linią: mapujemy stary format i liczymy cenę na drzewie. Rekurencyjna pętla z `instanceof` znika z tej metody.
2. Usuwamy nieużywaną już metodę `requireName` - walidację nazwy przejął mapper.
3. `render` zostaje stare i nadal działa, bo woła nowe `price`.

**Przed:**

```java
public Money price(List<?> combo) {
    requireName(combo);
    Money total = Money.ZERO;
    for (Object element : combo.subList(1, combo.size())) {
        if (element instanceof String product) {
            total = total.plus(productPrice(product));
        } else if (element instanceof List<?> nested) {
            total = total.plus(price(nested));
        } else {
            throw new IllegalArgumentException("unsupported element: " + element);
        }
    }
    return total;
}
```

**Po:**

```java
public Money price(List<?> combo) {
    return MenuMapper.fromNested(combo).price();
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** jedna operacja naraz; `render` wciąż jest stary i działa, bo woła nowe `price`.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s10 1 2`

### Krok 3: render na Composite

**Zmiany:**

1. Publiczne `BarMenu.render` deleguje do drzewa: mapujemy combo i wołamy `render(0, text)` na wyniku.
2. Prywatna rekurencyjna metoda `render(List<?>, int, StringBuilder)` i metoda `productPrice` znikają (bezpieczne usunięcie) - w `BarMenu` nie ma już `instanceof` ani rzutowań.

**Przed:**

```java
private void render(List<?> combo, int depth, StringBuilder text) {
    text.append("  ".repeat(depth)).append(combo.get(0))
            .append(' ').append(price(combo)).append('\n');
    for (Object element : combo.subList(1, combo.size())) {
        if (element instanceof String product) {
            text.append("  ".repeat(depth + 1)).append(product, 0, product.indexOf('='))
                    .append(' ').append(productPrice(product)).append('\n');
        } else if (element instanceof List<?> nested) {
            render(nested, depth + 1, text);
        } else {
            throw new IllegalArgumentException("unsupported element: " + element);
        }
    }
}
```

**Po:**

```java
public String render(List<?> combo) {
    StringBuilder text = new StringBuilder();
    MenuMapper.fromNested(combo).render(0, text);
    return text.toString();
}
```

(w `BarMenu` zostają tylko `price` i `render` - dwie delegacje do drzewa)

**Uruchom:** test zielony, test różnicowy `finalBarMenuMatchesLegacy` zielony.
**Co powiedzieć:** format trwały (zagnieżdżone listy) zostaje. Jego zmiana na JSON czy tabelę w bazie to osobna decyzja z osobnym testem.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s10 2 3`

### Rozwiązanie i uzasadnienie

Jawne drzewo z typami zamiast konwencji "pierwszy element to nazwa". Test różnicowy daje szerokie pokrycie, a niezależne oczekiwania chronią przed sytuacją, w której oba warianty mylą się tak samo.

### Pułapki

- Test różnicowy jako jedyny test - jeśli stary kod ma błąd, nowy go wiernie powtórzy.
- Brak limitu głębokości dla danych niezaufanych - `StackOverflowError`.
- Cykl w danych (lista zawierająca samą siebie) - nieskończona rekurencja w obu wersjach.

### Pytanie do sali

Co zrobić, gdy mapper natrafi na dane, których nie da się wiernie odwzorować w drzewie?

## Scena s11. Transparent vs Safe Composite - add() na liściu

**Temat ze slajdów:** 6.9. Kompozyt przezroczysty czy bezpieczny
**Pakiet:** `pl.training.workshop.m6.s11_safecomposite` · **Test:** `scripts/warsztat.sh test m6/s11`
**Czas:** ~8 min

### W skrócie

**Co robimy:** W Transparent Composite `add()` jest we wspólnym `MenuComponent`, więc wywołanie go na produkcie kompiluje się i wybucha dopiero w runtime. Przesuwamy `add` i `children` w dół do `Combo` (Safe Composite), a potem pokazujemy niemutowalne drzewo z rekordów bez `add`.

**Zasada:** Transparent Composite trzyma zarządzanie dziećmi we wspólnym interfejsie, więc liść musi rzucić wyjątek albo nic nie robić. Safe Composite trzyma je tylko w węźle, dzięki czemu błąd przenosi się do kompilacji, ale klient musi wiedzieć, czy ma w ręku węzeł. Gdy drzewo powstaje raz, dylemat znika, bo `add` nie jest potrzebne nigdzie.

**Efekt:** Dodanie dziecka do produktu przestaje się kompilować, a `MenuComponent` nie ma już `add` ani `children`. Kosztem jest dokładniejsze typowanie zmiennych w katalogu - rzutowanie `(Combo)` w kliencie oznaczałoby powrót do problemu.

### Co widzimy

Transparent Composite: `add()` i `children()` są we wspólnym `MenuComponent`, liść `Product` dziedziczy `add()`, które rzuca `UnsupportedOperationException`. Klient typuje wszystko jako `MenuComponent` i nic go nie chroni przed `nachos.add(sos)`.

```java
public void add(MenuComponent child) {
    throw new UnsupportedOperationException("cannot add to " + name());
}
```

### Krok 1: Safe Composite - Push Members Down

**Zmiany:**

1. Metody `add(MenuComponent)` i `children()` przenosimy z `MenuComponent` w dół, do `Combo` (Push Members Down). Bazowe `add()` rzucające `UnsupportedOperationException` i `children()` zwracające pustą listę znikają - `Product` nie ma już czego odziedziczyć.
2. `describe()` w bazie opisuje odtąd tylko liścia (`name() + " " + price()`); `Combo` nadpisuje je i rozszerza opis o dzieci.
3. W `ComboCatalog` zmieniamy typ zmiennych z `MenuComponent` na `Combo` tam, gdzie dodajemy dzieci - każde pozostałe wywołanie `add` na liściu zgłosi kompilator.

**Przed:**

```java
import java.util.List;

import pl.training.workshop.shared.Money;

public abstract class MenuComponent {
    public abstract String name();

    public abstract Money price();

    public void add(MenuComponent child) {
        throw new UnsupportedOperationException("cannot add to " + name());
    }

    public List<MenuComponent> children() {
        return List.of();
    }

    public String describe() {
        String text = name() + " " + price();
        if (children().isEmpty()) {
            return text;
        }
        return text + " " + children().stream().map(MenuComponent::describe).toList();
    }
}
```

**Po (`MenuComponent.java`):**

```java
import pl.training.workshop.shared.Money;

public abstract class MenuComponent {
    public abstract String name();

    public abstract Money price();

    public String describe() {
        return name() + " " + price();
    }
}
```

**Po (`Combo.java`):**

```java
public void add(MenuComponent child) {
    children.add(child);
}

public List<MenuComponent> children() {
    return List.copyOf(children);
}

@Override
public String describe() {
    if (children.isEmpty()) {
        return super.describe();
    }
    return super.describe() + " " + children.stream().map(MenuComponent::describe).toList();
}
```

(`add` i `children` tracą adnotację `@Override` - w bazie już ich nie ma; `describe` to nowe nadpisanie; reszta `Combo` bez zmian)

**Po (`ComboCatalog.java`):**

```java
private MenuComponent family() {
    Combo combo = new Combo("Zestaw Rodzinny");
    combo.add(new Product("Popcorn XL", "24.00"));
    Combo drinks = new Combo("Napoje");
    drinks.add(new Product("Cola", "9.00"));
    drinks.add(new Product("Cola", "9.00"));
    drinks.add(new Product("Woda", "7.00"));
    combo.add(drinks);
    return combo;
}

private MenuComponent duo() {
    Combo combo = new Combo("Zestaw Duo");
    combo.add(new Product("Popcorn L", "18.00"));
    combo.add(new Product("Cola", "9.00"));
    combo.add(new Product("Cola", "9.00"));
    return combo;
}
```

(jedyna zmiana: zmienne `combo` i `drinks` mają typ `Combo` zamiast `MenuComponent`; `Product` zmienia się tylko w komentarzu)

**Uruchom:** `scripts/warsztat.sh test m6/s11` - zielone; `S11SolutionTest` pokazuje, że `Product` nie ma już `add`.
**Co powiedzieć:** błąd przeniósł się z runtime do kompilacji. Ceną jest to, że klient musi wiedzieć, czy ma w ręku węzeł.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s11 0 1`

### Krok 2: niemutowalny Composite w Javie 25

**Zmiany:**

1. `MenuComponent` zamieniamy na `sealed interface ... permits Product, Combo` z metodami `name()`, `price()`, `describe()`.
2. `Product` staje się rekordem `Product(String name, Money price)` z dodatkowym konstruktorem przyjmującym cenę jako `String`.
3. `Combo` staje się rekordem `Combo(String name, List<MenuComponent> children)`: konstruktor kopiuje listę przez `List.copyOf`, dochodzi statyczna metoda `Combo.of(name, children...)`, a metoda `add` znika zupełnie.
4. `ComboCatalog` zapisuje drzewa deklaratywnie zagnieżdżonymi wywołaniami `Combo.of(...)`; prywatne metody `family()` i `duo()` znikają.

**Przed (`ComboCatalog.java`):**

```java
private MenuComponent duo() {
    Combo combo = new Combo("Zestaw Duo");
    combo.add(new Product("Popcorn L", "18.00"));
    combo.add(new Product("Cola", "9.00"));
    combo.add(new Product("Cola", "9.00"));
    return combo;
}
```

(pozostałe pliki - wersje z kroku 1)

**Po (`MenuComponent.java`):**

```java
import pl.training.workshop.shared.Money;

/** Forma Java 25 - zamknięty zestaw węzłów, rekordy, brak mutacji po zbudowaniu. */
public sealed interface MenuComponent permits Product, Combo {
    String name();

    Money price();

    String describe();
}
```

**Po (`Product.java`):**

```java
import pl.training.workshop.shared.Money;

/** Liść jako rekord. */
public record Product(String name, Money price) implements MenuComponent {
    public Product(String name, String price) {
        this(name, Money.of(price));
    }

    @Override
    public String describe() {
        return name + " " + price;
    }
}
```

**Po (`Combo.java`):**

```java
import java.util.List;

import pl.training.workshop.shared.Money;

/** Węzeł z dziećmi podanymi przy tworzeniu - add() nie istnieje nigdzie. */
public record Combo(String name, List<MenuComponent> children) implements MenuComponent {
    public Combo {
        children = List.copyOf(children);
    }

    public static Combo of(String name, MenuComponent... children) {
        return new Combo(name, List.of(children));
    }

    @Override
    public Money price() {
        Money total = Money.ZERO;
        for (MenuComponent child : children) {
            total = total.plus(child.price());
        }
        return total;
    }

    @Override
    public String describe() {
        String text = name + " " + price();
        if (children.isEmpty()) {
            return text;
        }
        return text + " " + children.stream().map(MenuComponent::describe).toList();
    }
}
```

**Po (`ComboCatalog.java`):**

```java
/** Drzewo zapisane deklaratywnie - kształt kodu to kształt zestawu. */
public final class ComboCatalog {
    public MenuComponent find(String code) {
        return switch (code) {
            case "family" -> Combo.of("Zestaw Rodzinny",
                    new Product("Popcorn XL", "24.00"),
                    Combo.of("Napoje",
                            new Product("Cola", "9.00"),
                            new Product("Cola", "9.00"),
                            new Product("Woda", "7.00")));
            case "duo" -> Combo.of("Zestaw Duo",
                    new Product("Popcorn L", "18.00"),
                    new Product("Cola", "9.00"),
                    new Product("Cola", "9.00"));
            case "nachos" -> new Product("Nachos", "14.00");
            default -> throw new IllegalArgumentException("unknown combo: " + code);
        };
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** gdy drzewo powstaje raz, `add()` nie jest potrzebne nigdzie - dylemat Safe/Transparent znika.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s11 1 2`

### Rozwiązanie i uzasadnienie

Safe Composite, gdy drzewo jest modyfikowane; niemutowalny Composite, gdy jest budowane raz (wtedy budowę przejmuje Builder albo fabryka - scena s06).

### Pułapki

- Transparent Composite z domyślnym pustym `add()` (bez wyjątku) - dziecko po cichu ginie.
- Rzutowanie `(Combo) component` w kliencie zamiast poprawienia typów - Safe Composite w przebraniu Transparent.

### Pytanie do sali

Kiedy Transparent Composite jest lepszym wyborem mimo ryzyka błędu w runtime?

## Scena s12. Replace One/Many Distinctions with Composite - zwroty

**Temat ze slajdów:** 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite)
**Pakiet:** `pl.training.workshop.m6.s12_onemany` · **Test:** `scripts/warsztat.sh test m6/s12`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `RefundService` ma osobne `refund` i `refundAll` z regułą zwrotu zapisaną dwa razy, a `CancellationDesk` sam wybiera między nimi. Najpierw usuwamy duplikację reguły, potem wprowadzamy wspólny kontrakt `Refundable` z liściem i grupą, a stare metody usuwamy po etapie `@Deprecated`.

**Zasada:** Replace One/Many Distinctions with Composite zastępuje dwie ścieżki API - dla jednego elementu i dla wielu - jednym kontraktem, w którym grupa też jest elementem. Nie wolno przy tym zmienić kolejności przetwarzania, wyniku dla pustej grupy ani liczby efektów naliczanych raz na wywołanie.

**Efekt:** Jest jedna metoda `refund(Refundable)`, reguła biletu żyje w liściu, suma w węźle, a klient nie ma już `if`. Potrącenie 3.00 zostaje w serwisie i nadal jest naliczane raz na zwrot, a nie raz na bilet.

### Co widzimy

`RefundService` ma `refund(ticket, now)` i `refundAll(tickets, now)`, a klient `CancellationDesk` sam wybiera jedną z nich (`if (tickets.size() == 1)`). Reguła zwrotu (>= 24h 100%, < 24h 50%, po starcie 0) jest napisana dwa razy, trochę inaczej. Potrącenie 3.00 jest naliczane raz na zwrot i nie schodzi poniżej 0.

```java
for (TicketData ticket : tickets) {
    if (now.isBefore(ticket.showStart())) {
        long hours = Duration.between(now, ticket.showStart()).toHours();
        total = total.plus(hours >= 24 ? ticket.price() : ticket.price().percent(50));
    }
}
```

Test obejmuje granicę dokładnie 24h, 23h59m, bilet po starcie, listę i pustą listę.

### Krok 1: Extract Method na wspólnej regule

**Zmiany:**

1. Wyliczenie kwoty zwrotu jednego biletu z `refund` wydzielamy do prywatnej statycznej metody `ticketShare(TicketData ticket, LocalDateTime now)` (Extract Method): po starcie seansu 0, co najmniej 24h przed - pełna cena, inaczej 50%.
2. W `refundAll` ciało pętli zastępujemy wywołaniem `ticketShare` - druga, nieco inaczej zapisana kopia reguły znika.
3. Potrącenie `FEE` i `max(Money.ZERO)` zostają w obu metodach publicznych, naliczane raz na wywołanie.

**Przed:**

```java
public Money refund(TicketData ticket, LocalDateTime now) {
    Money amount;
    if (!now.isBefore(ticket.showStart())) {
        amount = Money.ZERO;
    } else if (Duration.between(now, ticket.showStart()).toHours() >= 24) {
        amount = ticket.price();
    } else {
        amount = ticket.price().percent(50);
    }
    return amount.minus(FEE).max(Money.ZERO);
}

public Money refundAll(List<TicketData> tickets, LocalDateTime now) {
    Money total = Money.ZERO;
    for (TicketData ticket : tickets) {
        if (now.isBefore(ticket.showStart())) {
            long hours = Duration.between(now, ticket.showStart()).toHours();
            total = total.plus(hours >= 24 ? ticket.price() : ticket.price().percent(50));
        }
    }
    return total.minus(FEE).max(Money.ZERO);
}
```

**Po:**

```java
public Money refund(TicketData ticket, LocalDateTime now) {
    return ticketShare(ticket, now).minus(FEE).max(Money.ZERO);
}

public Money refundAll(List<TicketData> tickets, LocalDateTime now) {
    Money total = Money.ZERO;
    for (TicketData ticket : tickets) {
        total = total.plus(ticketShare(ticket, now));
    }
    return total.minus(FEE).max(Money.ZERO);
}

private static Money ticketShare(TicketData ticket, LocalDateTime now) {
    if (!now.isBefore(ticket.showStart())) {
        return Money.ZERO;
    }
    if (Duration.between(now, ticket.showStart()).toHours() >= 24) {
        return ticket.price();
    }
    return ticket.price().percent(50);
}
```

**Uruchom:** `scripts/warsztat.sh test m6/s12` - zielone.
**Co powiedzieć:** zanim wprowadzimy wzorzec, usuwamy duplikację reguły. Test granicy 24h potwierdza, że obie wersje były równoważne.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s12 0 1`

### Krok 2: Composite i jeden kontrakt

**Zmiany:**

1. Powstają nowe pliki `Refundable.java`, `SingleTicket.java` i `TicketGroup.java`: `sealed interface Refundable` z metodą `refundableAmount(now)`, liść - rekord `SingleTicket(TicketData ticket)` z regułą przeniesioną z `ticketShare`, węzeł - rekord `TicketGroup(List<Refundable> items)` sumujący elementy, z pomocniczą metodą `TicketGroup.of(tickets)`.
2. `RefundService` dostaje nową metodę `refund(Refundable, now)`. Stare `refund(TicketData, ...)` i `refundAll` zostają jako cienkie delegacje oznaczone `@Deprecated`; metoda `ticketShare` znika z serwisu.
3. `CancellationDesk` przechodzi na nowy kontrakt - na razie nadal wybiera `SingleTicket` albo `TicketGroup` w zależności od rozmiaru listy.

**Przed (`RefundService.java`):**

```java
public Money refund(TicketData ticket, LocalDateTime now) {
    return ticketShare(ticket, now).minus(FEE).max(Money.ZERO);
}

public Money refundAll(List<TicketData> tickets, LocalDateTime now) {
    Money total = Money.ZERO;
    for (TicketData ticket : tickets) {
        total = total.plus(ticketShare(ticket, now));
    }
    return total.minus(FEE).max(Money.ZERO);
}
```

**Przed (`CancellationDesk.java`):**

```java
public Money refund(List<TicketData> tickets, LocalDateTime now) {
    if (tickets.size() == 1) {
        return service.refund(tickets.getFirst(), now);
    }
    return service.refundAll(tickets, now);
}
```

**Po (`Refundable.java`, nowy plik):**

```java
import java.time.LocalDateTime;

import pl.training.workshop.shared.Money;

/** Wspólny kontrakt "jednego" i "wielu" - kwota do zwrotu przed potrąceniem. */
public sealed interface Refundable permits SingleTicket, TicketGroup {
    Money refundableAmount(LocalDateTime now);
}
```

**Po (`SingleTicket.java`, nowy plik):**

```java
import java.time.Duration;
import java.time.LocalDateTime;

import pl.training.workshop.m6.s12_onemany.TicketData;
import pl.training.workshop.shared.Money;

/** Liść - reguła zwrotu jednego biletu (przeniesiona z ticketShare). */
public record SingleTicket(TicketData ticket) implements Refundable {
    @Override
    public Money refundableAmount(LocalDateTime now) {
        if (!now.isBefore(ticket.showStart())) {
            return Money.ZERO;
        }
        if (Duration.between(now, ticket.showStart()).toHours() >= 24) {
            return ticket.price();
        }
        return ticket.price().percent(50);
    }
}
```

**Po (`TicketGroup.java`, nowy plik):**

```java
import java.time.LocalDateTime;
import java.util.List;

import pl.training.workshop.m6.s12_onemany.TicketData;
import pl.training.workshop.shared.Money;

/** Węzeł - suma zwrotów elementów; pusta grupa daje 0.00. */
public record TicketGroup(List<Refundable> items) implements Refundable {
    public TicketGroup {
        items = List.copyOf(items);
    }

    public static TicketGroup of(List<TicketData> tickets) {
        return new TicketGroup(tickets.stream().<Refundable>map(SingleTicket::new).toList());
    }

    @Override
    public Money refundableAmount(LocalDateTime now) {
        Money total = Money.ZERO;
        for (Refundable item : items) {
            total = total.plus(item.refundableAmount(now));
        }
        return total;
    }
}
```

**Po (`RefundService.java`):**

```java
public Money refund(Refundable refundable, LocalDateTime now) {
    return refundable.refundableAmount(now).minus(FEE).max(Money.ZERO);
}

/** @deprecated użyj {@link #refund(Refundable, LocalDateTime)} z {@link SingleTicket}. */
@Deprecated
public Money refund(TicketData ticket, LocalDateTime now) {
    return refund(new SingleTicket(ticket), now);
}

/** @deprecated użyj {@link #refund(Refundable, LocalDateTime)} z {@link TicketGroup}. */
@Deprecated
public Money refundAll(List<TicketData> tickets, LocalDateTime now) {
    return refund(TicketGroup.of(tickets), now);
}
```

(metoda `ticketShare` i import `Duration` znikają z serwisu)

**Po (`CancellationDesk.java`):**

```java
public Money refund(List<TicketData> tickets, LocalDateTime now) {
    Refundable refundable = tickets.size() == 1
            ? new SingleTicket(tickets.getFirst())
            : TicketGroup.of(tickets);
    return service.refund(refundable, now);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** potrącenie jest w jednym miejscu i naliczane raz na wywołanie - tak jak w obu starych metodach.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s12 1 2`

### Krok 3: usunięcie starych metod

**Zmiany:**

1. Po migracji klientów usuwamy z `RefundService` przestarzałe metody `refund(TicketData, ...)` i `refundAll` (bezpieczne usunięcie) - zostaje tylko `refund(Refundable, now)`.
2. W `CancellationDesk` znika warunek `tickets.size() == 1` - klient zawsze buduje `TicketGroup.of(tickets)`, także z jednego biletu.

**Przed:**

```java
public Money refund(List<TicketData> tickets, LocalDateTime now) {
    Refundable refundable = tickets.size() == 1
            ? new SingleTicket(tickets.getFirst())
            : TicketGroup.of(tickets);
    return service.refund(refundable, now);
}
```

**Po (`CancellationDesk.java`):**

```java
public Money refund(List<TicketData> tickets, LocalDateTime now) {
    return service.refund(TicketGroup.of(tickets), now);
}
```

**Po (`RefundService.java`):**

```java
import java.time.LocalDateTime;

import pl.training.workshop.shared.Money;

/** Po migracji klientów stare metody usunięte - został jeden kontrakt. */
public final class RefundService {
    private static final Money FEE = Money.of("3.00");

    public Money refund(Refundable refundable, LocalDateTime now) {
        return refundable.refundableAmount(now).minus(FEE).max(Money.ZERO);
    }
}
```

**Uruchom:** test zielony; `S12SolutionTest` pokazuje zagnieżdżone grupy.
**Co powiedzieć:** rozróżnienie "jeden/wiele" zniknęło z API. Grupa jednego biletu daje ten sam wynik co bilet.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s12 2 3`

### Rozwiązanie i uzasadnienie

Jeden kontrakt `refund(Refundable)`, reguła biletu w liściu, suma w węźle. Stare API usunięte dopiero po etapie `@Deprecated`.

### Pułapki

- Potrącenie przeniesione do liścia - wtedy lista biletów płaci 3.00 za każdy bilet (zmiana zachowania).
- Zmiana kolejności przetwarzania albo liczby transakcji przy przejściu na Composite.
- Pusta grupa - trzeba jawnie ustalić wynik (tu 0.00, jak w start).

### Pytanie do sali

Co, jeśli biznes chce potrącenia za każdą rezerwację, a jedna grupa obejmuje kilka rezerwacji?

## Scena s13. Extract Composite - kontenery programu

**Temat ze slajdów:** 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite)
**Pakiet:** `pl.training.workshop.m6.s13_extractcomposite` · **Test:** `scripts/warsztat.sh test m6/s13`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `Marathon` i `ShortsBlock` powielają obsługę dzieci - listę, `add`, kopię `children()`, sumę minut i opis. Wydzielamy nadklasę `CompositeProgramItem` i podciągamy do niej to, co naprawdę wspólne, a regułę czasu zostawiamy w podklasach.

**Zasada:** Extract Composite wydziela wspólną nadklasę dla kilku kontenerów, które powielają zarządzanie dziećmi. Podobne pętle mogą znaczyć co innego, więc przed podciągnięciem porównujemy kontrakty, a nie tekst. Nowe reguły, np. wykrywanie cykli, to osobna zmiana zachowania.

**Efekt:** Lista dzieci, `add` i szkielet opisu są w jednym miejscu, a podklasy mają po kilkanaście linii. `minutes()` zostaje w podklasach, bo tylko maraton dolicza przerwy - podciągnięcie go do bazy zmieniłoby wynik.

### Co widzimy

`Marathon` i `ShortsBlock` powielają obsługę dzieci: lista, `add` z kontrolą `null`, `children()` jako kopia, suma minut, opis. Różnią się tylko regułą czasu: maraton dodaje 15 minut przerwy między pozycjami.

```java
return children.isEmpty() ? 0 : total + 15 * (children.size() - 1);
```

### Krok 1: Extract Superclass

**Zmiany:**

1. Powstaje nowy plik `CompositeProgramItem.java` (Extract Superclass): klasa abstrakcyjna implementująca `ProgramItem`, do której z `Marathon` przenosimy pole `children`, metodę `add` z kontrolą `null` i `children()` zwracające kopię listy. Obie metody są `final`.
2. `Marathon` deklaruje `extends CompositeProgramItem`; jego własne kopie pola i obu metod znikają, a `minutes()` i `describe()` korzystają z odziedziczonego `children()`.
3. `ShortsBlock` deklaruje `extends CompositeProgramItem` i również traci zduplikowaną obsługę dzieci.

**Przed (`Marathon.java`):**

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Marathon implements ProgramItem {
    private final String name;
    private final List<ProgramItem> children = new ArrayList<>();

    public Marathon(String name) {
        this.name = name;
    }

    public void add(ProgramItem child) {
        children.add(Objects.requireNonNull(child, "child"));
    }

    public List<ProgramItem> children() {
        return List.copyOf(children);
    }

    @Override
    public int minutes() {
        int total = 0;
        for (ProgramItem child : children) {
            total += child.minutes();
        }
        return children.isEmpty() ? 0 : total + 15 * (children.size() - 1);
    }

    @Override
    public String describe() {
        return "Maraton " + name + " (" + minutes() + " min) "
                + children.stream().map(ProgramItem::describe).toList();
    }
}
```

(`ShortsBlock` analogicznie, z sumą bez przerw i etykietą "Blok")

**Po (`CompositeProgramItem.java`, nowy plik):**

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Extract Superclass - wspólna obsługa dzieci (pole, add, children) w jednym miejscu. */
public abstract class CompositeProgramItem implements ProgramItem {
    private final List<ProgramItem> children = new ArrayList<>();

    public final void add(ProgramItem child) {
        children.add(Objects.requireNonNull(child, "child"));
    }

    public final List<ProgramItem> children() {
        return List.copyOf(children);
    }
}
```

**Po (`Marathon.java`):**

```java
import java.util.List;

public final class Marathon extends CompositeProgramItem {
    private final String name;

    public Marathon(String name) {
        this.name = name;
    }

    @Override
    public int minutes() {
        List<ProgramItem> children = children();
        int total = 0;
        for (ProgramItem child : children) {
            total += child.minutes();
        }
        return children.isEmpty() ? 0 : total + 15 * (children.size() - 1);
    }

    @Override
    public String describe() {
        return "Maraton " + name + " (" + minutes() + " min) "
                + children().stream().map(ProgramItem::describe).toList();
    }
}
```

**Po (`ShortsBlock.java`):**

```java
public final class ShortsBlock extends CompositeProgramItem {
    private final String name;

    public ShortsBlock(String name) {
        this.name = name;
    }

    @Override
    public int minutes() {
        int total = 0;
        for (ProgramItem child : children()) {
            total += child.minutes();
        }
        return total;
    }

    @Override
    public String describe() {
        return "Blok " + name + " (" + minutes() + " min) "
                + children().stream().map(ProgramItem::describe).toList();
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m6/s13` - zielone.
**Co powiedzieć:** kontrakt dzieci (brak `null`, kopia listy) jest teraz w jednym miejscu dla wszystkich kontenerów.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s13 0 1`

### Krok 2: Pull Up sumy i opisu

**Zmiany:**

1. Do nadklasy podciągamy to, co wspólne (Pull Up Method): pole `name` z chronionym konstruktorem, metodę `protected final childrenMinutes()` sumującą minuty dzieci oraz finalne `describe()` jako szkielet opisu z abstrakcyjnym hookiem `label()`.
2. `Marathon` zostaje z `minutes()` (suma dzieci plus 15 minut przerwy między pozycjami) i `label()` zwracającym "Maraton"; `ShortsBlock` z `minutes()` bez przerw i `label()` zwracającym "Blok".

**Przed (`ShortsBlock.java`):** wersja z kroku 1 - własne pole `name`, pętla sumująca w `minutes()` i pełne `describe()` (analogicznie `Marathon`).

**Po (`CompositeProgramItem.java`):**

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Pull Up Method - suma czasu dzieci i szkielet opisu też w nadklasie. Podklasy
 * dostarczają tylko to, czym naprawdę się różnią: etykietę i regułę przerw.
 */
public abstract class CompositeProgramItem implements ProgramItem {
    private final String name;
    private final List<ProgramItem> children = new ArrayList<>();

    protected CompositeProgramItem(String name) {
        this.name = name;
    }

    public final void add(ProgramItem child) {
        children.add(Objects.requireNonNull(child, "child"));
    }

    public final List<ProgramItem> children() {
        return List.copyOf(children);
    }

    protected final int childrenMinutes() {
        int total = 0;
        for (ProgramItem child : children) {
            total += child.minutes();
        }
        return total;
    }

    @Override
    public final String describe() {
        return label() + " " + name + " (" + minutes() + " min) "
                + children.stream().map(ProgramItem::describe).toList();
    }

    protected abstract String label();
}
```

**Po (`Marathon.java`):**

```java
/** Maraton = suma dzieci + 15 minut przerwy między pozycjami. */
public final class Marathon extends CompositeProgramItem {
    public Marathon(String name) {
        super(name);
    }

    @Override
    public int minutes() {
        int count = children().size();
        return count == 0 ? 0 : childrenMinutes() + 15 * (count - 1);
    }

    @Override
    protected String label() {
        return "Maraton";
    }
}
```

**Po (`ShortsBlock.java`):**

```java
/** Blok krótkich metraży = suma dzieci, bez przerw. */
public final class ShortsBlock extends CompositeProgramItem {
    public ShortsBlock(String name) {
        super(name);
    }

    @Override
    public int minutes() {
        return childrenMinutes();
    }

    @Override
    protected String label() {
        return "Blok";
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** podobne pętle mogą znaczyć co innego. Tu suma jest wspólna, ale przerwy nie - dlatego `minutes()` zostaje w podklasach.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s13 1 2`

### Rozwiązanie i uzasadnienie

`CompositeProgramItem` z pełną obsługą dzieci i szkieletem opisu; `Marathon` i `ShortsBlock` po kilkanaście linii.

### Pułapki

- Podciągnięcie całego `minutes()` do bazy - maraton traci przerwy.
- Wykrywanie cykli (maraton zawierający sam siebie) to osobna zmiana zachowania, nie część Extract Composite.

### Pytanie do sali

Trzeci kontener "blok z przerwą na reklamy co drugi film" - czy nadal pasuje do tej nadklasy?

## Scena s14. Unify Interfaces with Adapter - dwie bramki płatności

**Temat ze slajdów:** 6.10. Adapter (Unify Interfaces with Adapter)
**Pakiet:** `pl.training.workshop.m6.s14_adapter` · **Test:** `scripts/warsztat.sh test m6/s14`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `CheckoutService.pay` mówi dwoma językami: dla starej bramki składa XML w groszach, dla nowej woła REST w złotych i łapie wyjątek odmowy. Wydzielamy obie gałęzie do metod o jednej sygnaturze, przenosimy je do adapterów interfejsu `PaymentGateway`, a serwis wybiera bramkę z mapy.

**Zasada:** Unify Interfaces with Adapter tłumaczy obcy interfejs na preferowany kontrakt klienta, tak żeby klient zależał tylko od niego. Adapter tłumaczy nazwy, jednostki, format i sposób zgłaszania błędów, ale nie udaje, że semantyka jest identyczna. Jeśli wystarczy Rename Method, adapter jest zbędny.

**Efekt:** Logika serwisu zna tylko `PaymentGateway` i da się ją testować fake'iem, a trzeci dostawca to nowy adapter i wpis w mapie. Stary konstruktor zostaje jako jedyne miejsce znające biblioteki bramek - docelowo do przeniesienia do korzenia kompozycji.

### Co widzimy

`CheckoutService.pay(provider, reservationId, amount)` mówi dwoma językami: dla starej bramki składa XML z kwotą w **groszach** i parsuje atrybuty odpowiedzi, dla nowej woła API REST w **złotych** i łapie wyjątek odmowy. "Biblioteki" bramek (`XmlPayGateway`, `RestPayClient`) są w pakiecie sceny i ich nie zmieniamy.

```java
long grosze = amount.amount().movePointRight(2).longValueExact();
String request = "<charge ref='" + reservationId + "' amount='" + grosze + "'/>";
```

### Krok 1: Extract Method z jednolitą sygnaturą

**Zmiany:**

1. Gałąź XML wydzielamy do prywatnej metody `payWithXml(String reservationId, Money amount)` (Extract Method); zmienna `request` znika, bo złożony XML idzie wprost do `xml.submit(...)`.
2. Gałąź REST wydzielamy do prywatnej metody `payWithRest(String reservationId, Money amount)` (Extract Method).
3. Obie metody mają identyczną sygnaturę i zwracają `PaymentResult` - `pay` już tylko wybiera jedną z nich.

**Przed:**

```java
public PaymentResult pay(String provider, String reservationId, Money amount) {
    if (provider.equals("XML")) {
        long grosze = amount.amount().movePointRight(2).longValueExact();
        String request = "<charge ref='" + reservationId + "' amount='" + grosze + "'/>";
        String response = xml.submit(request);
        if (response.contains("status='OK'")) {
            return PaymentResult.accepted(attribute(response, "id"));
        }
        return PaymentResult.declined(attribute(response, "code"));
    } else if (provider.equals("REST")) {
        try {
            return PaymentResult.accepted(
                    rest.charge(new ChargeRequest(amount.amount(), "PLN", reservationId))
                        .transactionId());
        } catch (RestPayException exception) {
            return PaymentResult.declined(exception.code());
        }
    }
    throw new IllegalArgumentException("unknown provider: " + provider);
}
```

**Po:**

```java
public PaymentResult pay(String provider, String reservationId, Money amount) {
    if (provider.equals("XML")) {
        return payWithXml(reservationId, amount);
    } else if (provider.equals("REST")) {
        return payWithRest(reservationId, amount);
    }
    throw new IllegalArgumentException("unknown provider: " + provider);
}

private PaymentResult payWithXml(String reservationId, Money amount) {
    long grosze = amount.amount().movePointRight(2).longValueExact();
    String response = xml.submit("<charge ref='" + reservationId + "' amount='" + grosze + "'/>");
    if (response.contains("status='OK'")) {
        return PaymentResult.accepted(attribute(response, "id"));
    }
    return PaymentResult.declined(attribute(response, "code"));
}

private PaymentResult payWithRest(String reservationId, Money amount) {
    try {
        return PaymentResult.accepted(
                rest.charge(new ChargeRequest(amount.amount(), "PLN", reservationId))
                        .transactionId());
    } catch (RestPayException exception) {
        return PaymentResult.declined(exception.code());
    }
}
```

(metoda `attribute` bez zmian)

**Uruchom:** `scripts/warsztat.sh test m6/s14` - zielone.
**Co powiedzieć:** identyczna sygnatura dwóch metod to gotowy kontrakt adaptera.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s14 0 1`

### Krok 2: interfejs i dwa adaptery

**Zmiany:**

1. Powstaje nowy plik `PaymentGateway.java`: interfejs z metodą `PaymentResult pay(String reservationId, Money amount)` - preferowany kontrakt kina.
2. Powstaje nowy plik `XmlPayAdapter.java`: klasa implementuje `PaymentGateway`, dostaje `XmlPayGateway` w konstruktorze i przejmuje ciało `payWithXml` razem z pomocniczą metodą `attribute` (Move Method).
3. Powstaje nowy plik `RestPayAdapter.java`: analogiczna implementacja dla `RestPayClient` z ciałem `payWithRest` - wyjątek odmowy staje się wynikiem `declined`.
4. W `CheckoutService` pola `xml` i `rest` zmieniają typ na `PaymentGateway`; konstruktor (sygnatura bez zmian) tworzy adaptery. Metody `payWithXml`, `payWithRest` i `attribute` znikają z serwisu.

**Przed (`CheckoutService.java`):**

```java
private final XmlPayGateway xml;
private final RestPayClient rest;

public CheckoutService(XmlPayGateway xml, RestPayClient rest) {
    this.xml = xml;
    this.rest = rest;
}
```

(oraz metody `payWithXml`, `payWithRest` i `attribute` z kroku 1 - całe przechodzą do adapterów)

**Po (`PaymentGateway.java`, nowy plik):**

```java
import pl.training.workshop.m6.s14_adapter.PaymentResult;
import pl.training.workshop.shared.Money;

/** Preferowany interfejs kina - kwota jako Money, odmowa jako wynik, nie wyjątek. */
public interface PaymentGateway {
    PaymentResult pay(String reservationId, Money amount);
}
```

**Po (`XmlPayAdapter.java`, nowy plik):**

```java
import pl.training.workshop.m6.s14_adapter.PaymentResult;
import pl.training.workshop.m6.s14_adapter.XmlPayGateway;
import pl.training.workshop.shared.Money;

/**
 * Adapter starej bramki - tłumaczy jednostki (złote na grosze), format (XML)
 * i wynik (atrybuty status/id/code). Nie jest właścicielem bramki.
 */
public final class XmlPayAdapter implements PaymentGateway {
    private final XmlPayGateway xml;

    public XmlPayAdapter(XmlPayGateway xml) {
        this.xml = xml;
    }

    @Override
    public PaymentResult pay(String reservationId, Money amount) {
        long grosze = amount.amount().movePointRight(2).longValueExact();
        String response = xml.submit("<charge ref='" + reservationId + "' amount='" + grosze + "'/>");
        if (response.contains("status='OK'")) {
            return PaymentResult.accepted(attribute(response, "id"));
        }
        return PaymentResult.declined(attribute(response, "code"));
    }

    private static String attribute(String xml, String name) {
        int start = xml.indexOf(name + "='") + name.length() + 2;
        return xml.substring(start, xml.indexOf('\'', start));
    }
}
```

**Po (`RestPayAdapter.java`, nowy plik):**

```java
import pl.training.workshop.m6.s14_adapter.PaymentResult;
import pl.training.workshop.m6.s14_adapter.RestPayClient;
import pl.training.workshop.m6.s14_adapter.RestPayClient.ChargeRequest;
import pl.training.workshop.m6.s14_adapter.RestPayClient.RestPayException;
import pl.training.workshop.shared.Money;

/** Adapter nowej bramki - odmowa zgłaszana wyjątkiem staje się wynikiem declined. */
public final class RestPayAdapter implements PaymentGateway {
    private final RestPayClient rest;

    public RestPayAdapter(RestPayClient rest) {
        this.rest = rest;
    }

    @Override
    public PaymentResult pay(String reservationId, Money amount) {
        try {
            return PaymentResult.accepted(
                    rest.charge(new ChargeRequest(amount.amount(), "PLN", reservationId))
                            .transactionId());
        } catch (RestPayException exception) {
            return PaymentResult.declined(exception.code());
        }
    }
}
```

**Po (`CheckoutService.java`):**

```java
private final PaymentGateway xml;
private final PaymentGateway rest;

public CheckoutService(XmlPayGateway xml, RestPayClient rest) {
    this.xml = new XmlPayAdapter(xml);
    this.rest = new RestPayAdapter(rest);
}

public PaymentResult pay(String provider, String reservationId, Money amount) {
    if (provider.equals("XML")) {
        return xml.pay(reservationId, amount);
    } else if (provider.equals("REST")) {
        return rest.pay(reservationId, amount);
    }
    throw new IllegalArgumentException("unknown provider: " + provider);
}
```

(z serwisu znikają metody `payWithXml`, `payWithRest`, `attribute` oraz importy `ChargeRequest` i `RestPayException`)

**Uruchom:** test zielony; `S14SolutionTest` sprawdza, że do starej bramki idzie `amount='4000'`.
**Co powiedzieć:** adapter tłumaczy jednostki (złote - grosze), format i sposób zgłaszania odmowy (atrybut kontra wyjątek). Nie udaje, że semantyka jest taka sama.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s14 1 2`

### Krok 3: serwis zależy tylko od interfejsu

**Zmiany:**

1. `CheckoutService` dostaje konstruktor `CheckoutService(Map<String, PaymentGateway> gateways)` z kopią `Map.copyOf`; pola `xml` i `rest` zastępuje jedno pole `gateways`.
2. Stary konstruktor `CheckoutService(XmlPayGateway, RestPayClient)` deleguje do nowego ze standardowym zestawem dwóch adapterów pod kluczami "XML" i "REST".
3. W `pay` łańcuch `if` zastępujemy wyszukaniem w mapie; dla nieznanego dostawcy rzucamy ten sam wyjątek co start.

**Przed:**

```java
public PaymentResult pay(String provider, String reservationId, Money amount) {
    if (provider.equals("XML")) {
        return xml.pay(reservationId, amount);
    } else if (provider.equals("REST")) {
        return rest.pay(reservationId, amount);
    }
    throw new IllegalArgumentException("unknown provider: " + provider);
}
```

**Po:**

```java
import java.util.Map;

import pl.training.workshop.m6.s14_adapter.PaymentResult;
import pl.training.workshop.m6.s14_adapter.RestPayClient;
import pl.training.workshop.m6.s14_adapter.XmlPayGateway;
import pl.training.workshop.shared.Money;

public final class CheckoutService {
    private final Map<String, PaymentGateway> gateways;

    /** Dotychczasowy konstruktor jako skrót: standardowy zestaw dwóch adapterów. */
    public CheckoutService(XmlPayGateway xml, RestPayClient rest) {
        this(Map.of("XML", new XmlPayAdapter(xml), "REST", new RestPayAdapter(rest)));
    }

    public CheckoutService(Map<String, PaymentGateway> gateways) {
        this.gateways = Map.copyOf(gateways);
    }

    public PaymentResult pay(String provider, String reservationId, Money amount) {
        PaymentGateway gateway = gateways.get(provider);
        if (gateway == null) {
            throw new IllegalArgumentException("unknown provider: " + provider);
        }
        return gateway.pay(reservationId, amount);
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** logika serwisu zna tylko `PaymentGateway` i da się ją testować fake'iem. Stary konstruktor to jedyne miejsce, które jeszcze zna biblioteki bramek - docelowo przeniesiemy go do korzenia kompozycji. Trzeci dostawca to nowy adapter i wpis w mapie.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s14 2 3`

### Rozwiązanie i uzasadnienie

Preferowany kontrakt kina (`PaymentGateway`, `PaymentResult`) i dwa adaptery. Granica 500.00 włącznie działa tak samo w obu bramkach - test to sprawdza.

### Pułapki

- Podobna sygnatura, inny kontrakt: jednostki, zaokrąglenia, strefa czasowa, kodowanie znaków.
- Mapowanie wyjątku bez zachowania przyczyny (`cause`) - trudna diagnoza w produkcji.
- Adapter zamykający zasób, którego nie jest właścicielem.
- Adapter tam, gdzie wystarczyłby Rename Method.

### Pytanie do sali

Stara bramka zwraca `status='ERROR'` przy błędnym XML. Jak to zamapować - na odmowę czy wyjątek? Kto decyduje?

## Scena s15. Replace Conditional Dispatcher with Command - konsola kasjera

**Temat ze slajdów:** 6.11. Polecenie (Replace Conditional Dispatcher with Command)
**Pakiet:** `pl.training.workshop.m6.s15_command` · **Test:** `scripts/warsztat.sh test m6/s15`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `CashierConsole.handle` to łańcuch `if` po nazwie komendy z pełną logiką i zmianą stanu kasy w każdej gałęzi. Wydzielamy gałęzie do metod o wspólnej sygnaturze, zamieniamy je na bezstanowe komendy działające na `Till`, a łańcuch `if` zastępujemy mapą komend.

**Zasada:** Replace Conditional Dispatcher with Command zamienia każdą gałąź dyspozytora w obiekt komendy, a wybór gałęzi w wyszukanie w rejestrze. Mapa jest równoważna warunkom tylko wtedy, gdy klucze są rozłączne i zachowana jest normalizacja. Command nie daje automatycznie asynchroniczności, retry ani undo.

**Efekt:** Dodanie komendy to nowa klasa i wpis w mapie, bez zmiany `handle`. Komendy nie trzymają danych żądania, więc można je bezpiecznie współdzielić, a `sell` i `SELL` nadal działają tak samo.

### Co widzimy

`CashierConsole.handle(line)` to łańcuch `if (command.equals("SELL"))` z pełną logiką i modyfikacją stanu kasy w każdej gałęzi. Nazwa komendy jest normalizowana `toUpperCase(Locale.ROOT)` - `sell` i `SELL` działają tak samo.

```java
if (command.equals("SELL")) {
    String[] sell = args.split(" ", 2);
    ...
} else if (command.equals("REFUND")) {
    ...
} else if (command.equals("REPORT")) {
```

Test to sesja poleceń: sprzedaż, zwrot, raport oraz błędne polecenia, które nie zmieniają stanu.

### Krok 1: Extract Method dla gałęzi

**Zmiany:**

1. Ciało gałęzi SELL wydzielamy do prywatnej metody `sell(String args)` (Extract Method); tak samo REFUND do `refund(String args)` i REPORT do `report(String args)`.
2. Wszystkie trzy metody dostają tę samą sygnaturę - także `report`, które z `args` nie korzysta. `handle` już tylko wybiera metodę.

**Przed:**

```java
public String handle(String line) {
    String[] parts = line.strip().split(" ", 2);
    String command = parts[0].toUpperCase(Locale.ROOT);
    String args = parts.length > 1 ? parts[1] : "";
    if (command.equals("SELL")) {
        String[] sell = args.split(" ", 2);
        if (sell.length < 2 || !sell[0].matches("\\d+")) {
            return "Blad: SELL <liczba> <tytul>";
        }
        int quantity = Integer.parseInt(sell[0]);
        Money price = PRICES.get(sell[1]);
        if (price == null) {
            return "Blad: nieznany film " + sell[1];
        }
        Money total = price.times(quantity);
        cash = cash.plus(total);
        tickets += quantity;
        return "Sprzedano " + quantity + " x " + sell[1] + " = " + total;
    } else if (command.equals("REFUND")) {
        Money price = PRICES.get(args);
        if (price == null) {
            return "Blad: nieznany film " + args;
        }
        if (tickets == 0) {
            return "Blad: brak biletow do zwrotu";
        }
        cash = cash.minus(price);
        tickets--;
        return "Zwrot 1 x " + args + " = " + price;
    } else if (command.equals("REPORT")) {
        return "Kasa: " + cash + ", biletow: " + tickets;
    }
    return "Nieznana komenda: " + parts[0];
}
```

**Po:**

```java
public String handle(String line) {
    String[] parts = line.strip().split(" ", 2);
    String command = parts[0].toUpperCase(Locale.ROOT);
    String args = parts.length > 1 ? parts[1] : "";
    if (command.equals("SELL")) {
        return sell(args);
    } else if (command.equals("REFUND")) {
        return refund(args);
    } else if (command.equals("REPORT")) {
        return report(args);
    }
    return "Nieznana komenda: " + parts[0];
}

private String sell(String args) {
    String[] sell = args.split(" ", 2);
    if (sell.length < 2 || !sell[0].matches("\\d+")) {
        return "Blad: SELL <liczba> <tytul>";
    }
    int quantity = Integer.parseInt(sell[0]);
    Money price = PRICES.get(sell[1]);
    if (price == null) {
        return "Blad: nieznany film " + sell[1];
    }
    Money total = price.times(quantity);
    cash = cash.plus(total);
    tickets += quantity;
    return "Sprzedano " + quantity + " x " + sell[1] + " = " + total;
}

private String refund(String args) {
    Money price = PRICES.get(args);
    if (price == null) {
        return "Blad: nieznany film " + args;
    }
    if (tickets == 0) {
        return "Blad: brak biletow do zwrotu";
    }
    cash = cash.minus(price);
    tickets--;
    return "Zwrot 1 x " + args + " = " + price;
}

private String report(String args) {
    return "Kasa: " + cash + ", biletow: " + tickets;
}
```

**Uruchom:** `scripts/warsztat.sh test m6/s15` - zielone.
**Co powiedzieć:** jednolita sygnatura przygotowuje interfejs komendy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s15 0 1`

### Krok 2: komendy jako obiekty, stan w Till

**Zmiany:**

1. Powstaje nowy plik `Till.java` (Extract Class): przejmuje stan kasy - pola `cash`, `tickets` i cennik `PRICES` - oraz operacje `priceOf`, `sold`, `refunded`, `cash()`, `tickets()`.
2. Powstaje nowy plik `ConsoleCommand.java`: interfejs funkcyjny `String execute(String args, Till till)`.
3. Powstają nowe pliki `SellCommand.java`, `RefundCommand.java`, `ReportCommand.java`: każda klasa dostaje ciało jednej z metod `sell`/`refund`/`report`, a na stanie operuje przez `Till`.
4. `CashierConsole` trzyma pole `till` i trzy komendy; gałęzie `if` wołają `sell.execute(args, till)` itd. Prywatne metody `sell`, `refund`, `report` oraz stare pola stanu i cennik znikają z konsoli.

**Przed (`CashierConsole.java`):** wersja z kroku 1 - pola `PRICES`, `cash`, `tickets` i prywatne metody `sell`, `refund`, `report` (całe przechodzą do komend i `Till`).

**Po (`Till.java`, nowy plik):**

```java
import java.util.Map;

import pl.training.workshop.shared.Money;

/** Stan kasy wydzielony z konsoli - komendy dostają go jako argument i same są bezstanowe. */
public final class Till {
    private static final Map<String, Money> PRICES = Map.of(
            "Diuna", Money.of("40.00"),
            "Kraina Lodu", Money.of("32.00"),
            "Amator", Money.of("25.00"));

    private Money cash = Money.ZERO;
    private int tickets;

    Money priceOf(String title) {
        return PRICES.get(title);
    }

    void sold(int quantity, Money total) {
        cash = cash.plus(total);
        tickets += quantity;
    }

    void refunded(Money price) {
        cash = cash.minus(price);
        tickets--;
    }

    Money cash() {
        return cash;
    }

    int tickets() {
        return tickets;
    }
}
```

**Po (`ConsoleCommand.java`, nowy plik):**

```java
/** Kontrakt komendy - dane żądania (args) i stan (till) przychodzą jako argumenty. */
@FunctionalInterface
public interface ConsoleCommand {
    String execute(String args, Till till);
}
```

**Po (`SellCommand.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Gałąź SELL jako obiekt komendy. */
public final class SellCommand implements ConsoleCommand {
    @Override
    public String execute(String args, Till till) {
        String[] sell = args.split(" ", 2);
        if (sell.length < 2 || !sell[0].matches("\\d+")) {
            return "Blad: SELL <liczba> <tytul>";
        }
        int quantity = Integer.parseInt(sell[0]);
        Money price = till.priceOf(sell[1]);
        if (price == null) {
            return "Blad: nieznany film " + sell[1];
        }
        Money total = price.times(quantity);
        till.sold(quantity, total);
        return "Sprzedano " + quantity + " x " + sell[1] + " = " + total;
    }
}
```

**Po (`RefundCommand.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Gałąź REFUND jako obiekt komendy. */
public final class RefundCommand implements ConsoleCommand {
    @Override
    public String execute(String args, Till till) {
        Money price = till.priceOf(args);
        if (price == null) {
            return "Blad: nieznany film " + args;
        }
        if (till.tickets() == 0) {
            return "Blad: brak biletow do zwrotu";
        }
        till.refunded(price);
        return "Zwrot 1 x " + args + " = " + price;
    }
}
```

**Po (`ReportCommand.java`, nowy plik):**

```java
/** Gałąź REPORT jako obiekt komendy. */
public final class ReportCommand implements ConsoleCommand {
    @Override
    public String execute(String args, Till till) {
        return "Kasa: " + till.cash() + ", biletow: " + till.tickets();
    }
}
```

**Po (`CashierConsole.java`):**

```java
import java.util.Locale;

public final class CashierConsole {
    private final Till till = new Till();
    private final ConsoleCommand sell = new SellCommand();
    private final ConsoleCommand refund = new RefundCommand();
    private final ConsoleCommand report = new ReportCommand();

    public String handle(String line) {
        String[] parts = line.strip().split(" ", 2);
        String command = parts[0].toUpperCase(Locale.ROOT);
        String args = parts.length > 1 ? parts[1] : "";
        if (command.equals("SELL")) {
            return sell.execute(args, till);
        } else if (command.equals("REFUND")) {
            return refund.execute(args, till);
        } else if (command.equals("REPORT")) {
            return report.execute(args, till);
        }
        return "Nieznana komenda: " + parts[0];
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** komendy są bezstanowe - dane żądania to argument, stan kasy to argument. Współdzielona komenda ze stanem poprzedniego żądania to błąd czekający na drugi wątek.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s15 1 2`

### Krok 3: rejestr zamiast warunku

**Zmiany:**

1. `CashierConsole` trzyma pole `Map<String, ConsoleCommand> commands`: konstruktor domyślny rejestruje "SELL", "REFUND" i "REPORT", a drugi konstruktor przyjmuje mapę z zewnątrz (kopia `Map.copyOf`). Pola `sell`, `refund`, `report` znikają.
2. W `handle` łańcuch `if` zastępujemy wyszukaniem w mapie po znormalizowanym kluczu (`toUpperCase(Locale.ROOT)` zostaje); brak komendy daje ten sam komunikat "Nieznana komenda: ...".

**Przed:**

```java
if (command.equals("SELL")) {
    return sell.execute(args, till);
} else if (command.equals("REFUND")) {
    return refund.execute(args, till);
} else if (command.equals("REPORT")) {
    return report.execute(args, till);
}
return "Nieznana komenda: " + parts[0];
```

**Po:**

```java
import java.util.Locale;
import java.util.Map;

public final class CashierConsole {
    private final Till till = new Till();
    private final Map<String, ConsoleCommand> commands;

    public CashierConsole() {
        this(Map.of(
                "SELL", new SellCommand(),
                "REFUND", new RefundCommand(),
                "REPORT", new ReportCommand()));
    }

    public CashierConsole(Map<String, ConsoleCommand> commands) {
        this.commands = Map.copyOf(commands);
    }

    public String handle(String line) {
        String[] parts = line.strip().split(" ", 2);
        ConsoleCommand command = commands.get(parts[0].toUpperCase(Locale.ROOT));
        if (command == null) {
            return "Nieznana komenda: " + parts[0];
        }
        return command.execute(parts.length > 1 ? parts[1] : "", till);
    }
}
```

**Uruchom:** test zielony; `S15SolutionTest` dodaje komendę bez zmiany dyspozytora.
**Co powiedzieć:** mapa jest równoważna warunkom, bo klucze są **rozłączne** i normalizacja została zachowana. Przy nakładających się predykatach (`startsWith`) kolejność `if` byłaby częścią kontraktu i mapa by go zgubiła.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s15 2 3`

### Rozwiązanie i uzasadnienie

Dyspozytor bez wiedzy o komendach, komendy bezstanowe, stan w `Till`. Nowa komenda to nowa klasa i wpis w mapie.

### Pułapki

- Zgubiona normalizacja klucza - `sell 1 Diuna` nagle "nieznana komenda".
- Command traktowany jako darmowa asynchroniczność, retry albo undo - to osobne decyzje (idempotencja, kompensacja).
- Brak sprawdzenia kompletności rejestru przy starcie aplikacji.

### Pytanie do sali

Jak dodalibyście `UNDO` dla ostatniej sprzedaży? Czego wymaga to od komend?

## Scena s16. Form Template Method - raporty CSV i HTML

**Temat ze slajdów:** 6.12. Metoda szablonowa (Apply Template Method)
**Pakiet:** `pl.training.workshop.m6.s16_templatemethod` · **Test:** `scripts/warsztat.sh test m6/s16`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `CsvSalesReport` i `HtmlSalesReport` mają ten sam szkielet (sortowanie, nagłówek, wiersze z sumą, stopka), ale napisany trochę inaczej. Wydzielamy różnice do metod `header`, `row`, `footer`, doprowadzamy `render` do identycznej postaci i podciągamy go do nadklasy `SalesReport` jako `final`.

**Zasada:** Form Template Method umieszcza wspólną sekwencję kroków w metodzie bazowej, a zmienne kroki w metodach nadpisywanych przez podklasy. Stosuje się ją, gdy kolejność kroków jest stała i różnią się tylko szczegóły. Przy wielu hookach albo zmiennej kolejności lepsza jest kompozycja lub Strategy.

**Efekt:** Sortowanie i sumowanie są w jednym miejscu, a nowy format (np. Markdown) to trzy metody. `final` chroni kolejność kroków, ale w opublikowanej bibliotece dodanie go do nadpisywanej metody złamałoby klientów.

### Co widzimy

`CsvSalesReport` i `HtmlSalesReport` mają ten sam szkielet: kopia listy, sortowanie po godzinie, nagłówek, wiersze z sumowaniem, stopka. Napisane trochę inaczej (stream kontra `sort`, inne nazwy zmiennych), więc duplikacja nie rzuca się w oczy. Różnice to formatowanie i escapowanie (`;` w CSV, `&` w HTML).

### Krok 1: Extract Method na różnicach

**Zmiany:**

1. W `CsvSalesReport` wydzielamy różnice do prywatnych metod (Extract Method): `header()`, `row(Sale sale)` i `footer(int tickets, Money total)`.
2. W `HtmlSalesReport` robimy to samo, z tymi samymi nazwami i sygnaturami; escapowanie `&` i `<` trafia do `row`.
3. `render` w HTML przepisujemy na dokładnie ten sam kształt co w CSV: kopia listy i `sort` zamiast streama, te same nazwy zmiennych (`sorted`, `text`, `tickets`, `total`). Po tym kroku `render` obu klas jest identyczny znak w znak.

**Przed (`CsvSalesReport.java`):**

```java
public String render(List<Sale> sales) {
    List<Sale> sorted = new ArrayList<>(sales);
    sorted.sort(Comparator.comparing(Sale::time));
    StringBuilder csv = new StringBuilder("godzina;film;bilety;kwota\n");
    int tickets = 0;
    Money total = Money.ZERO;
    for (Sale sale : sorted) {
        String title = sale.title().contains(";") ? "\"" + sale.title() + "\"" : sale.title();
        csv.append(sale.time()).append(';').append(title).append(';')
                .append(sale.tickets()).append(';').append(sale.amount()).append('\n');
        tickets += sale.tickets();
        total = total.plus(sale.amount());
    }
    csv.append("SUMA;;").append(tickets).append(';').append(total).append('\n');
    return csv.toString();
}
```

**Przed (`HtmlSalesReport.java`):**

```java
public String render(List<Sale> sales) {
    StringBuilder html = new StringBuilder();
    html.append("<table>\n<tr><th>Godzina</th><th>Film</th><th>Bilety</th><th>Kwota</th></tr>\n");
    Money sum = Money.ZERO;
    int count = 0;
    for (Sale sale : sales.stream().sorted(Comparator.comparing(Sale::time)).toList()) {
        String title = sale.title().replace("&", "&amp;").replace("<", "&lt;");
        html.append("<tr><td>").append(sale.time()).append("</td><td>").append(title)
                .append("</td><td>").append(sale.tickets()).append("</td><td>").append(sale.amount())
                .append("</td></tr>\n");
        sum = sum.plus(sale.amount());
        count += sale.tickets();
    }
    html.append("<tr><td colspan=\"2\">Suma</td><td>").append(count).append("</td><td>").append(sum)
            .append("</td></tr>\n</table>\n");
    return html.toString();
}
```

**Po (`CsvSalesReport.java`):**

```java
public String render(List<Sale> sales) {
    List<Sale> sorted = new ArrayList<>(sales);
    sorted.sort(Comparator.comparing(Sale::time));
    StringBuilder text = new StringBuilder(header());
    int tickets = 0;
    Money total = Money.ZERO;
    for (Sale sale : sorted) {
        text.append(row(sale));
        tickets += sale.tickets();
        total = total.plus(sale.amount());
    }
    return text.append(footer(tickets, total)).toString();
}

private String header() {
    return "godzina;film;bilety;kwota\n";
}

private String row(Sale sale) {
    String title = sale.title().contains(";") ? "\"" + sale.title() + "\"" : sale.title();
    return sale.time() + ";" + title + ";" + sale.tickets() + ";" + sale.amount() + "\n";
}

private String footer(int tickets, Money total) {
    return "SUMA;;" + tickets + ";" + total + "\n";
}
```

**Po (`HtmlSalesReport.java`):**

```java
public String render(List<Sale> sales) {
    List<Sale> sorted = new ArrayList<>(sales);
    sorted.sort(Comparator.comparing(Sale::time));
    StringBuilder text = new StringBuilder(header());
    int tickets = 0;
    Money total = Money.ZERO;
    for (Sale sale : sorted) {
        text.append(row(sale));
        tickets += sale.tickets();
        total = total.plus(sale.amount());
    }
    return text.append(footer(tickets, total)).toString();
}

private String header() {
    return "<table>\n<tr><th>Godzina</th><th>Film</th><th>Bilety</th><th>Kwota</th></tr>\n";
}

private String row(Sale sale) {
    String title = sale.title().replace("&", "&amp;").replace("<", "&lt;");
    return "<tr><td>" + sale.time() + "</td><td>" + title + "</td><td>" + sale.tickets()
            + "</td><td>" + sale.amount() + "</td></tr>\n";
}

private String footer(int tickets, Money total) {
    return "<tr><td colspan=\"2\">Suma</td><td>" + tickets + "</td><td>" + total + "</td></tr>\n"
            + "</table>\n";
}
```

(w `HtmlSalesReport` dochodzi import `java.util.ArrayList`)

**Uruchom:** `scripts/warsztat.sh test m6/s16` - zielone.
**Co powiedzieć:** ujednolicamy sygnatury po kroku, aż `render` obu klas będzie identyczny znak w znak.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s16 0 1`

### Krok 2: Extract Superclass + Pull Up render

**Zmiany:**

1. Powstaje nowy plik `SalesReport.java` (Extract Superclass): klasa abstrakcyjna z podciągniętym z CSV `render(List<Sale>)` (Pull Up Method) oraz abstrakcyjnymi, chronionymi `header()`, `row(Sale)` i `footer(int, Money)`.
2. `render` w bazie oznaczamy `final` - kolejność kroków i liczenie sumy należą do szkieletu.
3. `CsvSalesReport` i `HtmlSalesReport` deklarują `extends SalesReport`: obie tracą własną kopię `render`, a ich metody formatujące dostają `@Override` i widoczność `protected`.

**Przed (`CsvSalesReport.java`):**

```java
public final class CsvSalesReport {
    public String render(List<Sale> sales) {
        List<Sale> sorted = new ArrayList<>(sales);
        sorted.sort(Comparator.comparing(Sale::time));
        StringBuilder text = new StringBuilder(header());
        int tickets = 0;
        Money total = Money.ZERO;
        for (Sale sale : sorted) {
            text.append(row(sale));
            tickets += sale.tickets();
            total = total.plus(sale.amount());
        }
        return text.append(footer(tickets, total)).toString();
    }
```

(dalej prywatne `header`, `row`, `footer` z kroku 1; `HtmlSalesReport` analogicznie)

**Po (`SalesReport.java`, nowy plik):**

```java
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m6.s16_templatemethod.Sale;
import pl.training.workshop.shared.Money;

/**
 * Form Template Method - Extract Superclass + Pull Up render(). Szkielet jest final:
 * kolejność kroków i liczenie sumy należą do bazy, podklasy dostarczają tylko formatowanie.
 */
public abstract class SalesReport {
    public final String render(List<Sale> sales) {
        List<Sale> sorted = new ArrayList<>(sales);
        sorted.sort(Comparator.comparing(Sale::time));
        StringBuilder text = new StringBuilder(header());
        int tickets = 0;
        Money total = Money.ZERO;
        for (Sale sale : sorted) {
            text.append(row(sale));
            tickets += sale.tickets();
            total = total.plus(sale.amount());
        }
        return text.append(footer(tickets, total)).toString();
    }

    protected abstract String header();

    protected abstract String row(Sale sale);

    protected abstract String footer(int tickets, Money total);
}
```

**Po (`CsvSalesReport.java`):**

```java
import pl.training.workshop.m6.s16_templatemethod.Sale;
import pl.training.workshop.shared.Money;

/** Raport CSV to już tylko trzy metody formatujące. */
public final class CsvSalesReport extends SalesReport {
    @Override
    protected String header() {
        return "godzina;film;bilety;kwota\n";
    }

    @Override
    protected String row(Sale sale) {
        String title = sale.title().contains(";") ? "\"" + sale.title() + "\"" : sale.title();
        return sale.time() + ";" + title + ";" + sale.tickets() + ";" + sale.amount() + "\n";
    }

    @Override
    protected String footer(int tickets, Money total) {
        return "SUMA;;" + tickets + ";" + total + "\n";
    }
}
```

**Po (`HtmlSalesReport.java`):**

```java
import pl.training.workshop.m6.s16_templatemethod.Sale;
import pl.training.workshop.shared.Money;

/** Raport HTML to już tylko trzy metody formatujące. */
public final class HtmlSalesReport extends SalesReport {
    @Override
    protected String header() {
        return "<table>\n<tr><th>Godzina</th><th>Film</th><th>Bilety</th><th>Kwota</th></tr>\n";
    }

    @Override
    protected String row(Sale sale) {
        String title = sale.title().replace("&", "&amp;").replace("<", "&lt;");
        return "<tr><td>" + sale.time() + "</td><td>" + title + "</td><td>" + sale.tickets()
                + "</td><td>" + sale.amount() + "</td></tr>\n";
    }

    @Override
    protected String footer(int tickets, Money total) {
        return "<tr><td colspan=\"2\">Suma</td><td>" + tickets + "</td><td>" + total + "</td></tr>\n"
                + "</table>\n";
    }
}
```

**Uruchom:** test zielony; `S16SolutionTest` sprawdza `final` i dodaje format Markdown trzema metodami.
**Co powiedzieć:** `final` chroni kolejność kroków. W opublikowanej bibliotece dodanie `final` do nadpisywanej metody łamie klientów.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s16 1 2`

### Rozwiązanie i uzasadnienie

Szkielet raz, w bazie; podklasy to czyste formatowanie. Pusta sprzedaż daje nagłówek i sumę 0.00 w obu formatach.

### Pułapki

- Hook opcjonalny z domyślną implementacją, która nie pasuje do wszystkich podklas.
- Wywołanie hooka z konstruktora bazy - podklasa widzi niezainicjalizowane pola.
- Wiele hooków i zmienna kolejność - wtedy lepsza kompozycja lub Strategy.

### Pytanie do sali

Raport PDF potrzebuje stronicowania co 30 wierszy. Czy to jeszcze Template Method?

## Scena s17. Limit Instantiation with Singleton - cennik

**Temat ze slajdów:** 6.14. Ograniczenie liczby instancji (Limit Instantiation with Singleton); 6.14. Usunięcie Singletona (Inline Singleton)
**Pakiet:** `pl.training.workshop.m6.s17_singleton` · **Test:** `scripts/warsztat.sh test m6/s17`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `TicketDesk` przy każdej wycenie tworzy nowy `PriceList` i parsuje taryfę, choć cennik jest niemutowalny. Po pomiarze ograniczamy go do jednej instancji (najpierw `getInstance()`, potem enum), a na końcu ukrywamy za interfejsem `Tariff` wstrzykiwanym do `TicketDesk`.

**Zasada:** Limit Instantiation with Singleton to decyzja o cyklu życia: jedna instancja jest bezpieczna tylko wtedy, gdy obiekt jest niemutowalny, a instancje równoważne. Enum daje bezpieczną publikację, ale oznacza jedną instancję na loader klas, nie na JVM. Odwrotny ruch, Inline Singleton, jest równie ważny, gdy globalny dostęp szkodzi testom.

**Efekt:** Cennik powstaje raz, a `TicketDesk` zależy od kontraktu i da się go przetestować z innym cennikiem bez globalnego stanu. Globalna instancja zostaje tylko w domyślnym konstruktorze, a dodanie do niej mutowalnego stanu byłoby najgorszym wariantem.

### Co widzimy

`TicketDesk.quote` przy każdym wywołaniu robi `new PriceList()`, a konstruktor parsuje taryfę. Cennik jest niemutowalny, więc instancje są równoważne. `S17SolutionTest` najpierw **mierzy**: trzy wyceny to trzy utworzone cenniki.

```java
Money price = new PriceList().basePrice(format);
```

### Krok 1: klasyczny Singleton

**Zmiany:**

1. Konstruktor `PriceList` staje się prywatny; powstaje pole `private static final PriceList INSTANCE = new PriceList()` i statyczna metoda `getInstance()`, która je zwraca.
2. Licznik pomiarowy `CREATED` (`AtomicInteger`) i metoda `created()` znikają z `PriceList`.
3. W `TicketDesk.quote` zamieniamy `new PriceList()` na `PriceList.getInstance()`.

**Przed (`PriceList.java`):**

```java
public final class PriceList {
    private static final String TARIFF = "2D=25.00;3D=32.00;IMAX=40.00";
    private static final AtomicInteger CREATED = new AtomicInteger();

    private final Map<String, Money> prices = new HashMap<>();

    public PriceList() {
        for (String entry : TARIFF.split(";")) {
            String[] pair = entry.split("=");
            prices.put(pair[0], Money.of(pair[1]));
        }
        CREATED.incrementAndGet();
    }

    public static int created() {
        return CREATED.get();
    }
```

**Po (`PriceList.java`):**

```java
public final class PriceList {
    private static final String TARIFF = "2D=25.00;3D=32.00;IMAX=40.00";
    private static final PriceList INSTANCE = new PriceList();

    private final Map<String, Money> prices = new HashMap<>();

    private PriceList() {
        for (String entry : TARIFF.split(";")) {
            String[] pair = entry.split("=");
            prices.put(pair[0], Money.of(pair[1]));
        }
    }

    public static PriceList getInstance() {
        return INSTANCE;
    }
```

(metoda `basePrice` bez zmian; znika import `java.util.concurrent.atomic.AtomicInteger`)

**Po (`TicketDesk.quote`):**

```java
Money price = PriceList.getInstance().basePrice(format);
```

**Uruchom:** `scripts/warsztat.sh test m6/s17` - zielone.
**Co powiedzieć:** Singleton to decyzja o cyklu życia - bezpieczna tylko dlatego, że obiekt jest niemutowalny i udowodniliśmy równoważność instancji.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s17 0 1`

### Krok 2: Singleton jako enum

**Zmiany:**

1. Klasa `PriceList` staje się enumem z jedyną wartością `INSTANCE`; pole `INSTANCE`, prywatny konstruktor klasy i metoda `getInstance()` znikają.
2. Konstruktor enumu parsuje taryfę do lokalnej mapy i zapisuje ją w polu `prices` przez `Map.copyOf` - mapa jest niemodyfikowalna po zbudowaniu.
3. W `TicketDesk.quote` zamieniamy `PriceList.getInstance()` na `PriceList.INSTANCE`.

**Przed (`PriceList.java`):**

```java
public final class PriceList {
    private static final String TARIFF = "2D=25.00;3D=32.00;IMAX=40.00";
    private static final PriceList INSTANCE = new PriceList();

    private final Map<String, Money> prices = new HashMap<>();

    private PriceList() {
        for (String entry : TARIFF.split(";")) {
            String[] pair = entry.split("=");
            prices.put(pair[0], Money.of(pair[1]));
        }
    }

    public static PriceList getInstance() {
        return INSTANCE;
    }
```

**Po (`PriceList.java`):**

```java
public enum PriceList {
    INSTANCE;

    private static final String TARIFF = "2D=25.00;3D=32.00;IMAX=40.00";

    private final Map<String, Money> prices;

    PriceList() {
        Map<String, Money> parsed = new HashMap<>();
        for (String entry : TARIFF.split(";")) {
            String[] pair = entry.split("=");
            parsed.put(pair[0], Money.of(pair[1]));
        }
        prices = Map.copyOf(parsed);
    }
```

(metoda `basePrice` bez zmian)

**Po (`TicketDesk.quote`):**

```java
Money price = PriceList.INSTANCE.basePrice(format);
```

**Uruchom:** test zielony.
**Co powiedzieć:** enum daje bezpieczną publikację i odporność na serializację oraz refleksję. Ale to **jedna instancja na loader klas**, nie "jedna na JVM".
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s17 1 2`

### Krok 3: wstrzyknięcie zamiast globalnego dostępu

**Zmiany:**

1. Powstaje nowy plik `Tariff.java`: interfejs funkcyjny z metodą `Money basePrice(String format)`, wydzielony z enumu (Extract Interface).
2. `PriceList` implementuje `Tariff`; `basePrice` dostaje `@Override`, reszta enumu bez zmian.
3. `TicketDesk` dostaje pole `private final Tariff tariff` i konstruktor `TicketDesk(Tariff tariff)`; `quote` woła `tariff.basePrice(format)`.
4. Dochodzi konstruktor bezargumentowy delegujący `this(PriceList.INSTANCE)` - dotychczasowi klienci działają bez zmian.

**Przed (`TicketDesk.java`):**

```java
public final class TicketDesk {
    public Money quote(String format, boolean online) {
        Money price = PriceList.INSTANCE.basePrice(format);
        return online ? price.plus(Money.of("2.00")) : price;
    }
}
```

**Po (`Tariff.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Kontrakt cennika - klient zależy od niego, nie od singletona. */
@FunctionalInterface
public interface Tariff {
    Money basePrice(String format);
}
```

**Po (`PriceList.java`, deklaracja enumu):**

```java
public enum PriceList implements Tariff {
```

(oraz `@Override` nad `basePrice` - reszta enumu bez zmian)

**Po (`TicketDesk.java`):**

```java
import java.util.Objects;

import pl.training.workshop.shared.Money;

public final class TicketDesk {
    private final Tariff tariff;

    public TicketDesk() {
        this(PriceList.INSTANCE);
    }

    public TicketDesk(Tariff tariff) {
        this.tariff = Objects.requireNonNull(tariff, "tariff");
    }

    public Money quote(String format, boolean online) {
        Money price = tariff.basePrice(format);
        return online ? price.plus(Money.of("2.00")) : price;
    }
}
```

**Uruchom:** test zielony; `injectedTariffNeedsNoGlobalState` używa cennika promocyjnego jako lambdy.
**Co powiedzieć:** o jednej instancji decyduje korzeń kompozycji, a klient zależy od kontraktu. Gdyby ktoś dodał do singletona `setPromo(...)`, testy zaczęłyby wpływać na siebie nawzajem - mutowalny globalny stan to najgorszy wariant.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s17 2 3`

### Rozwiązanie i uzasadnienie

Jedna instancja cennika (enum), ale ukryta za interfejsem i wstrzykiwana. Odwrotna transformacja (Inline Singleton) jest równie ważna - gdy globalny dostęp szkodzi testom, wracamy do jawnej zależności.

### Pułapki

- Singleton z mutowalnym stanem (promocje, cache) - testy zależne od kolejności.
- Leniwy singleton z podwójnym sprawdzaniem bez `volatile`.
- Singleton "bo tak wygodniej" bez pomiaru kosztu tworzenia.

### Pytanie do sali

Cennik ma się zmieniać o północy bez restartu. Co wtedy z singletonem?

## Scena s18. Move Accumulation to Collecting Parameter - ostrzeżenia walidacji

**Temat ze slajdów:** 6.15. Parametr zbierający (Move Accumulation to Collecting Parameter)
**Pakiet:** `pl.training.workshop.m6.s18_collectingparameter` · **Test:** `scripts/warsztat.sh test m6/s18`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `ReservationValidator` skleja ostrzeżenia w `String`, a każda metoda pomocnicza dopisuje własny separator. Zamieniamy sklejanie na listę, potem przekazujemy akumulator do metod `check...`, a na końcu zawężamy go do klasy `Warnings`.

**Zasada:** Collecting Parameter polega na tym, że metody dopisują wyniki do przekazanego akumulatora, zamiast zwracać fragmenty do sklejenia. Właścicielem kolekcji jest wywołujący, trzeba ustalić, czy metoda czyści, czy dopisuje, a wynik częściowy po wyjątku jest częścią kontraktu. Dobry akumulator ma wąski typ, a nie ogólną mutowalną kolekcję.

**Efekt:** Separator i format wyniku są w jednym miejscu, a metody pomocnicze mogą tylko dopisać ostrzeżenie. Treść, kolejność i separator ostrzeżeń są dokładnie takie jak w start.

### Co widzimy

`ReservationValidator.validate` skleja ostrzeżenia w `String`: każda metoda pomocnicza zwraca fragment zakończony `"; "`, a na końcu obcinamy dwa znaki. Łatwo zgubić separator.

```java
warnings += checkEmail(draft.email());
warnings += checkSeats(draft.seats());
...
return warnings.isEmpty() ? "OK" : warnings.substring(0, warnings.length() - 2);
```

Test sprawdza treść, kolejność i separator, w tym duplikaty miejsc zgłaszane jeden raz.

### Krok 1: lista zamiast sklejania

**Zmiany:**

1. `checkEmail` i `checkSeats` zmieniają zwracany typ ze `String` na `List<String>`; fragmenty tracą separator `"; "` (`List.of("brak e-maila")` zamiast `"brak e-maila; "`), pusta lista zamiast pustego napisu.
2. W `validate` zmienna `warnings` staje się `List<String>` (`ArrayList`); sklejanie `+=` zamieniamy na `addAll`, a ostrzeżenie o rozpoczętym seansie na `warnings.add(...)`.
3. Wynik składa `String.join("; ", warnings)`; obcinanie dwóch ostatnich znaków znika.

**Przed:**

```java
public String validate(ReservationDraft draft) {
    String warnings = "";
    warnings += checkEmail(draft.email());
    warnings += checkSeats(draft.seats());
    if (!draft.now().isBefore(draft.showStart())) {
        warnings += "seans juz sie rozpoczal; ";
    }
    return warnings.isEmpty() ? "OK" : warnings.substring(0, warnings.length() - 2);
}

private String checkEmail(String email) {
    if (email == null || email.isBlank()) {
        return "brak e-maila; ";
    }
    if (!email.contains("@")) {
        return "niepoprawny e-mail: " + email + "; ";
    }
    return "";
}

private String checkSeats(List<String> seats) {
    if (seats.isEmpty()) {
        return "brak miejsc; ";
    }
    String result = "";
    Set<String> seen = new HashSet<>();
    Set<String> reported = new HashSet<>();
    for (String seat : seats) {
        if (!seen.add(seat) && reported.add(seat)) {
            result += "miejsce " + seat + " zdublowane; ";
        }
    }
    if (seats.size() >= 10) {
        result += "grupa 10+: zastosuj rabat grupowy; ";
    }
    return result;
}
```

**Po:**

```java
public String validate(ReservationDraft draft) {
    List<String> warnings = new ArrayList<>();
    warnings.addAll(checkEmail(draft.email()));
    warnings.addAll(checkSeats(draft.seats()));
    if (!draft.now().isBefore(draft.showStart())) {
        warnings.add("seans juz sie rozpoczal");
    }
    return warnings.isEmpty() ? "OK" : String.join("; ", warnings);
}

private List<String> checkEmail(String email) {
    if (email == null || email.isBlank()) {
        return List.of("brak e-maila");
    }
    if (!email.contains("@")) {
        return List.of("niepoprawny e-mail: " + email);
    }
    return List.of();
}

private List<String> checkSeats(List<String> seats) {
    if (seats.isEmpty()) {
        return List.of("brak miejsc");
    }
    List<String> result = new ArrayList<>();
    Set<String> seen = new HashSet<>();
    Set<String> reported = new HashSet<>();
    for (String seat : seats) {
        if (!seen.add(seat) && reported.add(seat)) {
            result.add("miejsce " + seat + " zdublowane");
        }
    }
    if (seats.size() >= 10) {
        result.add("grupa 10+: zastosuj rabat grupowy");
    }
    return result;
}
```

(dochodzi import `java.util.ArrayList`)

**Uruchom:** `scripts/warsztat.sh test m6/s18` - zielone.
**Co powiedzieć:** separator dokłada teraz jedno miejsce. Metody wciąż tworzą własne listy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s18 0 1`

### Krok 2: Collecting Parameter

**Zmiany:**

1. `checkEmail` i `checkSeats` dostają w sygnaturze dodatkowy parametr `List<String> warnings`, a zwracany typ zmienia się na `void`; każde `return List.of(x)` zamieniamy na `warnings.add(x)`. W `checkEmail` dwa niezależne `if ... return` stają się `if / else if`; w `checkSeats` lokalna lista `result` znika (dopisujemy wprost do `warnings`), a po "brak miejsc" metoda kończy się pustym `return;`.
2. W `validate` wywołania `warnings.addAll(checkEmail(...))` stają się `checkEmail(draft.email(), warnings)` - metody dopisują do przekazanego akumulatora.
3. Warunek czasu seansu wydzielamy do nowej metody `checkShowTime(ReservationDraft draft, List<String> warnings)`.

**Przed:**

```java
warnings.addAll(checkEmail(draft.email()));
warnings.addAll(checkSeats(draft.seats()));
if (!draft.now().isBefore(draft.showStart())) {
    warnings.add("seans juz sie rozpoczal");
}
```

(metody `checkEmail` i `checkSeats` jak w Po kroku 1)

**Po:**

```java
public String validate(ReservationDraft draft) {
    List<String> warnings = new ArrayList<>();
    checkEmail(draft.email(), warnings);
    checkSeats(draft.seats(), warnings);
    checkShowTime(draft, warnings);
    return warnings.isEmpty() ? "OK" : String.join("; ", warnings);
}

private void checkEmail(String email, List<String> warnings) {
    if (email == null || email.isBlank()) {
        warnings.add("brak e-maila");
    } else if (!email.contains("@")) {
        warnings.add("niepoprawny e-mail: " + email);
    }
}

private void checkSeats(List<String> seats, List<String> warnings) {
    if (seats.isEmpty()) {
        warnings.add("brak miejsc");
        return;
    }
    Set<String> seen = new HashSet<>();
    Set<String> reported = new HashSet<>();
    for (String seat : seats) {
        if (!seen.add(seat) && reported.add(seat)) {
            warnings.add("miejsce " + seat + " zdublowane");
        }
    }
    if (seats.size() >= 10) {
        warnings.add("grupa 10+: zastosuj rabat grupowy");
    }
}

private void checkShowTime(ReservationDraft draft, List<String> warnings) {
    if (!draft.now().isBefore(draft.showStart())) {
        warnings.add("seans juz sie rozpoczal");
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** metody dopisują do przekazanego akumulatora. Właścicielem kolekcji jest `validate` - tworzy ją i decyduje o formacie.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s18 1 2`

### Krok 3: wąski typ parametru

**Zmiany:**

1. Powstaje nowy plik `Warnings.java`: klasa z prywatną listą `items` i tylko dwiema metodami - `add(String warning)` i `summary()` (zwraca `"OK"` albo `String.join("; ", items)`).
2. W `validate` i we wszystkich metodach `check...` typ parametru zbierającego zmieniamy z `List<String>` na `Warnings`.
3. Składanie wyniku w `validate` zastępuje `return warnings.summary()` - format jest w jednym miejscu, w `Warnings`.

**Przed:**

```java
public String validate(ReservationDraft draft) {
    List<String> warnings = new ArrayList<>();
    checkEmail(draft.email(), warnings);
    checkSeats(draft.seats(), warnings);
    checkShowTime(draft, warnings);
    return warnings.isEmpty() ? "OK" : String.join("; ", warnings);
}
```

**Po (`Warnings.java`, nowy plik):**

```java
import java.util.ArrayList;
import java.util.List;

/** Wąski parametr zbierający - można tylko dopisać ostrzeżenie. */
public final class Warnings {
    private final List<String> items = new ArrayList<>();

    public void add(String warning) {
        items.add(warning);
    }

    public String summary() {
        return items.isEmpty() ? "OK" : String.join("; ", items);
    }
}
```

**Po (`ReservationValidator.java`, metoda `validate`):**

```java
public String validate(ReservationDraft draft) {
    Warnings warnings = new Warnings();
    checkEmail(draft.email(), warnings);
    checkSeats(draft.seats(), warnings);
    checkShowTime(draft, warnings);
    return warnings.summary();
}
```

(w `checkEmail`, `checkSeats` i `checkShowTime` zmienia się wyłącznie typ parametru - `List<String> warnings` na `Warnings warnings`; z walidatora znika import `java.util.ArrayList`)

**Uruchom:** test zielony.
**Co powiedzieć:** metoda pomocnicza może tylko dopisać - nie wyczyści ani nie przestawi cudzych ostrzeżeń.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s18 2 3`

### Rozwiązanie i uzasadnienie

Każda reguła to metoda `check...(..., Warnings)`, format wyniku w jednym miejscu, akumulator o wąskim API.

### Pułapki

- Ogólna mutowalna mapa jako parametr zbierający - ukrywa, kto co zapisuje.
- Niejasne, czy metoda czyści akumulator, czy dopisuje.
- Wyjątek w połowie zbierania zostawia wynik częściowy - to część kontraktu, trzeba go ustalić.

### Pytanie do sali

Czy `Warnings` powinno pozwalać na poziomy (błąd kontra ostrzeżenie)? Jak to zmieni kontrakt?

## Scena s19. Visitor i macierz zmian - pozycje zamówienia

**Temat ze slajdów:** 6.15. Odwiedzający albo hierarchia `sealed` i `switch`
**Pakiet:** `pl.training.workshop.m6.s19_visitor` · **Test:** `scripts/warsztat.sh test m6/s19`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `ReceiptPrinter` ma trzy operacje na pozycjach zamówienia, każda z łańcuchem `instanceof` zakończonym wyjątkiem w runtime. Zamieniamy je na klasyczne Visitory, a potem pokazujemy alternatywę z Javy 25: zamkniętą hierarchię `sealed` i `switch` po typach bez `default`.

**Zasada:** Visitor przenosi operacje na strukturze do osobnych klas, a element wybiera właściwą metodę przez double dispatch. Macierz zmian mówi, kiedy go stosować: nowa operacja jest tania, nowy rodzaj elementu wymaga zmiany wszystkich Visitorów. W Javie 25 tę samą kontrolę kompilatora daje wyczerpujący `switch` po `sealed`, a Visitor ma sens, gdy hierarchii nie da się zamknąć.

**Efekt:** W kodzie nie ma `instanceof`, a pozycja bez obsługi to błąd kompilacji zamiast awarii na kasie. Obie formy są poprawne - wybór zależy od tego, czy częściej dochodzą operacje, czy rodzaje pozycji.

### Co widzimy

Pozycje zamówienia: bilet (VAT 8%), produkt baru (VAT 23%), voucher (pomniejsza kwotę, bez VAT). `ReceiptPrinter` ma trzy operacje - linia paragonu, kwota, VAT - każda z łańcuchem `instanceof` zakończonym wyjątkiem w runtime. Nowy rodzaj pozycji kompiluje się bez błędu i wybucha na kasie.

```java
if (item instanceof TicketItem ticket) {
    return vatOf(ticket.price(), 8);
} else if (item instanceof SnackItem snack) {
    return vatOf(snack.price(), 23);
} else if (item instanceof VoucherItem) {
    return Money.ZERO;
}
throw new IllegalArgumentException("unknown item: " + item);
```

### Krok 1: accept + pierwszy Visitor

**Zmiany:**

1. Powstaje nowy plik `OrderItemVisitor.java`: generyczny interfejs `OrderItemVisitor<R>` z metodami `visitTicket(TicketItem)`, `visitSnack(SnackItem)`, `visitVoucher(VoucherItem)`.
2. `OrderItem` przestaje być pustym znacznikiem: dostaje metodę `<R> R accept(OrderItemVisitor<R> visitor)`; rekordy `TicketItem`, `SnackItem` i `VoucherItem` implementują ją wywołaniem swojej metody `visit...` (double dispatch).
3. Powstaje nowy plik `ReceiptLineVisitor.java`: implementacja `OrderItemVisitor<String>`, do której trafiają trzy gałęzie z metody `line`.
4. Metoda `line` znika z `ReceiptPrinter`; drukarka trzyma pole `lines = new ReceiptLineVisitor()` i w pętli woła `item.accept(lines)`.

**Przed (`ReceiptPrinter.java`, metoda `line` - znika):**

```java
private String line(OrderItem item) {
    if (item instanceof TicketItem ticket) {
        return "Bilet " + ticket.title() + " " + ticket.format() + " " + ticket.price();
    } else if (item instanceof SnackItem snack) {
        return snack.name() + " " + snack.price();
    } else if (item instanceof VoucherItem voucher) {
        return "Voucher " + voucher.code() + " -" + voucher.value();
    }
    throw new IllegalArgumentException("unknown item: " + item);
}
```

**Po (`OrderItemVisitor.java`, nowy plik):**

```java
/** Klasyczny Visitor - jedna metoda na rodzaj pozycji; brak metody = błąd kompilacji. */
public interface OrderItemVisitor<R> {
    R visitTicket(TicketItem ticket);

    R visitSnack(SnackItem snack);

    R visitVoucher(VoucherItem voucher);
}
```

**Po (`OrderItem.java`):**

```java
public interface OrderItem {
    <R> R accept(OrderItemVisitor<R> visitor);
}
```

**Po (`TicketItem.java`):**

```java
public record TicketItem(String title, String format, Money price) implements OrderItem {
    @Override
    public <R> R accept(OrderItemVisitor<R> visitor) {
        return visitor.visitTicket(this);
    }
}
```

(analogicznie `SnackItem` woła `visitor.visitSnack(this)`, a `VoucherItem` - `visitor.visitVoucher(this)`)

**Po (`ReceiptLineVisitor.java`, nowy plik):**

```java
/** Operacja "linia paragonu" jako Visitor. */
public final class ReceiptLineVisitor implements OrderItemVisitor<String> {
    @Override
    public String visitTicket(TicketItem ticket) {
        return "Bilet " + ticket.title() + " " + ticket.format() + " " + ticket.price();
    }

    @Override
    public String visitSnack(SnackItem snack) {
        return snack.name() + " " + snack.price();
    }

    @Override
    public String visitVoucher(VoucherItem voucher) {
        return "Voucher " + voucher.code() + " -" + voucher.value();
    }
}
```

**Po (`ReceiptPrinter.java`):**

```java
public final class ReceiptPrinter {
    private final ReceiptLineVisitor lines = new ReceiptLineVisitor();

    public String print(List<OrderItem> items) {
        StringBuilder text = new StringBuilder();
        Money total = Money.ZERO;
        Money vat = Money.ZERO;
        for (OrderItem item : items) {
            text.append(item.accept(lines)).append('\n');
            total = total.plus(amount(item));
            vat = vat.plus(vat(item));
        }
        return text.append("Razem: ").append(total.max(Money.ZERO)).append('\n')
                .append("VAT: ").append(vat).append('\n').toString();
    }
```

(metody `amount`, `vat` i `vatOf` zostają bez zmian; metoda `line` znika)

**Uruchom:** `scripts/warsztat.sh test m6/s19` - zielone.
**Co powiedzieć:** double dispatch - element wybiera metodę odwiedzającego. Brak metody dla typu to błąd kompilacji.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s19 0 1`

### Krok 2: pozostałe operacje jako Visitory

**Zmiany:**

1. Powstaje nowy plik `AmountVisitor.java`: implementacja `OrderItemVisitor<Money>`, która przejmuje gałęzie metody `amount` (cena biletu, cena produktu, voucher jako kwota ujemna).
2. Powstaje nowy plik `VatVisitor.java`: implementacja `OrderItemVisitor<Money>`, która przejmuje gałęzie metody `vat` razem z pomocniczą metodą `vatOf`.
3. Metody `amount`, `vat` i `vatOf` znikają z `ReceiptPrinter`; drukarka trzyma pola `amounts` i `vats`, a w pętli sumuje `item.accept(amounts)` i `item.accept(vats)`. Ostatnie łańcuchy `instanceof` znikają.

**Przed (`ReceiptPrinter.java`, metody przenoszone do Visitorów):**

```java
private Money amount(OrderItem item) {
    if (item instanceof TicketItem ticket) {
        return ticket.price();
    } else if (item instanceof SnackItem snack) {
        return snack.price();
    } else if (item instanceof VoucherItem voucher) {
        return Money.ZERO.minus(voucher.value());
    }
    throw new IllegalArgumentException("unknown item: " + item);
}

private Money vat(OrderItem item) {
    if (item instanceof TicketItem ticket) {
        return vatOf(ticket.price(), 8);
    } else if (item instanceof SnackItem snack) {
        return vatOf(snack.price(), 23);
    } else if (item instanceof VoucherItem) {
        return Money.ZERO;
    }
    throw new IllegalArgumentException("unknown item: " + item);
}

/** VAT zawarty w cenie brutto: brutto * stawka / (100 + stawka). */
private static Money vatOf(Money gross, int rate) {
    return new Money(gross.amount().multiply(BigDecimal.valueOf(rate))
            .divide(BigDecimal.valueOf(100L + rate), 2, RoundingMode.HALF_UP));
}
```

**Po (`AmountVisitor.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Operacja "kwota do zapłaty" jako Visitor. */
public final class AmountVisitor implements OrderItemVisitor<Money> {
    @Override
    public Money visitTicket(TicketItem ticket) {
        return ticket.price();
    }

    @Override
    public Money visitSnack(SnackItem snack) {
        return snack.price();
    }

    @Override
    public Money visitVoucher(VoucherItem voucher) {
        return Money.ZERO.minus(voucher.value());
    }
}
```

**Po (`VatVisitor.java`, nowy plik):**

```java
import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.shared.Money;

/** Operacja "VAT zawarty w cenie" jako Visitor (bilety 8%, bar 23%, voucher 0). */
public final class VatVisitor implements OrderItemVisitor<Money> {
    @Override
    public Money visitTicket(TicketItem ticket) {
        return vatOf(ticket.price(), 8);
    }

    @Override
    public Money visitSnack(SnackItem snack) {
        return vatOf(snack.price(), 23);
    }

    @Override
    public Money visitVoucher(VoucherItem voucher) {
        return Money.ZERO;
    }

    private static Money vatOf(Money gross, int rate) {
        return new Money(gross.amount().multiply(BigDecimal.valueOf(rate))
                .divide(BigDecimal.valueOf(100L + rate), 2, RoundingMode.HALF_UP));
    }
}
```

**Po (`ReceiptPrinter.java`, cały plik):**

```java
import java.util.List;

import pl.training.workshop.shared.Money;

public final class ReceiptPrinter {
    private final ReceiptLineVisitor lines = new ReceiptLineVisitor();
    private final AmountVisitor amounts = new AmountVisitor();
    private final VatVisitor vats = new VatVisitor();

    public String print(List<OrderItem> items) {
        StringBuilder text = new StringBuilder();
        Money total = Money.ZERO;
        Money vat = Money.ZERO;
        for (OrderItem item : items) {
            text.append(item.accept(lines)).append('\n');
            total = total.plus(item.accept(amounts));
            vat = vat.plus(item.accept(vats));
        }
        return text.append("Razem: ").append(total.max(Money.ZERO)).append('\n')
                .append("VAT: ").append(vat).append('\n').toString();
    }
}
```

**Uruchom:** test zielony; `S19SolutionTest` dodaje operację "grupa VAT" jako nowy Visitor.
**Co powiedzieć:** macierz zmian: nowa operacja - nowa klasa, tanio; nowy rodzaj pozycji - zmiana interfejsu i **wszystkich** Visitorów.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s19 1 2`

### Krok 3: alternatywa Java 25 - sealed + switch

**Zmiany:**

1. `OrderItem` staje się `sealed interface OrderItem permits TicketItem, SnackItem, VoucherItem` i traci metodę `accept`; rekordy tracą swoje implementacje `accept`.
2. Pliki `OrderItemVisitor.java`, `ReceiptLineVisitor.java`, `AmountVisitor.java` i `VatVisitor.java` znikają.
3. Operacje wracają do `ReceiptPrinter` jako statyczne metody `line`, `amount` i `vat` - każda to wyczerpujący `switch` po typach bez `default` (w `line` z record patterns); `vatOf` też wraca do drukarki.

**Przed:**

```java
public final class ReceiptPrinter {
    private final ReceiptLineVisitor lines = new ReceiptLineVisitor();
    private final AmountVisitor amounts = new AmountVisitor();
    private final VatVisitor vats = new VatVisitor();

    public String print(List<OrderItem> items) {
        ...
        for (OrderItem item : items) {
            text.append(item.accept(lines)).append('\n');
            total = total.plus(item.accept(amounts));
            vat = vat.plus(item.accept(vats));
        }
```

**Po (`OrderItem.java`):**

```java
public sealed interface OrderItem permits TicketItem, SnackItem, VoucherItem {
}
```

(rekordy `TicketItem`, `SnackItem` i `VoucherItem` tracą metodę `accept` - zostają czyste dane)

**Po (`ReceiptPrinter.java`, cały plik):**

```java
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.shared.Money;

public final class ReceiptPrinter {
    public String print(List<OrderItem> items) {
        StringBuilder text = new StringBuilder();
        Money total = Money.ZERO;
        Money vat = Money.ZERO;
        for (OrderItem item : items) {
            text.append(line(item)).append('\n');
            total = total.plus(amount(item));
            vat = vat.plus(vat(item));
        }
        return text.append("Razem: ").append(total.max(Money.ZERO)).append('\n')
                .append("VAT: ").append(vat).append('\n').toString();
    }

    static String line(OrderItem item) {
        return switch (item) {
            case TicketItem(String title, String format, Money price) ->
                    "Bilet " + title + " " + format + " " + price;
            case SnackItem(String name, Money price) -> name + " " + price;
            case VoucherItem(String code, Money value) -> "Voucher " + code + " -" + value;
        };
    }

    static Money amount(OrderItem item) {
        return switch (item) {
            case TicketItem ticket -> ticket.price();
            case SnackItem snack -> snack.price();
            case VoucherItem voucher -> Money.ZERO.minus(voucher.value());
        };
    }

    static Money vat(OrderItem item) {
        return switch (item) {
            case TicketItem ticket -> vatOf(ticket.price(), 8);
            case SnackItem snack -> vatOf(snack.price(), 23);
            case VoucherItem voucher -> Money.ZERO;
        };
    }

    private static Money vatOf(Money gross, int rate) {
        return new Money(gross.amount().multiply(BigDecimal.valueOf(rate))
                .divide(BigDecimal.valueOf(100L + rate), 2, RoundingMode.HALF_UP));
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** ta sama kontrola kompilatora co w Visitorze, bez ceremonii `accept/visit`. Visitor ma sens, gdy hierarchia nie może być `sealed` (inny moduł, biblioteka) albo gdy odwiedzający ma stan i logikę przejścia struktury.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s19 2 3`

### Rozwiązanie i uzasadnienie

Dwie poprawne formy docelowe: klasyczny Visitor (`step2`) i wyczerpujący `switch` po zamkniętej hierarchii (`step3`). Macierz zmian:

| Częsta zmiana | Naturalniejszy kierunek |
| --- | --- |
| nowe operacje, stabilne rodzaje pozycji | Visitor albo switch po sealed |
| nowe rodzaje pozycji, stabilne operacje | metody polimorficzne w pozycjach |
| jedna prosta akumulacja | Collecting Parameter (scena s18) |

### Pułapki

- `default` w `switch` po sealed - wyłącza kontrolę kompilatora dla nowych typów.
- VAT zaokrąglany per pozycja kontra od sumy - różne wyniki, trzeba zachować sposób ze start.
- Visitor dla hierarchii, do której ciągle dochodzą typy - każdy nowy typ dotyka wszystkich Visitorów.

### Pytanie do sali

Dochodzi pozycja "karta podarunkowa" i operacja "eksport do księgowości". Która forma przyjmie te zmiany taniej?

## Scena s20. Mapa decyzji - jedna tabela, dwie struktury docelowe

**Temat ze slajdów:** 6. Najpierw rodzaj zmienności, potem wzorzec
**Pakiet:** `pl.training.workshop.m6.s20_decisionmap` · **Test:** `scripts/warsztat.sh test m6/s20`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `ShowPricing` ma tabelę cen 3x3 wpisaną w zagnieżdżone warunki, w których splecione są format i reguła dnia. Najpierw rozplatamy dwie osie, a potem z tego samego punktu budujemy dwie alternatywy: Strategy dla reguły dnia albo typ formatu z zachowaniem.

**Zasada:** Wzorzec wybieramy według rodzaju zmienności, a nie kształtu kodu - ten sam `switch` może sygnalizować różne problemy. Pytamy, która oś zmienia się częściej, i tam budujemy punkt rozszerzenia. Gdy tego nie wiemy, zostajemy przy prostej strukturze bez nowych typów.

**Efekt:** Obie ścieżki są behawioralnie równoważne, a różnią się kosztem przyszłej zmiany: A tanio przyjmuje nowe akcje dniowe, B nowe formaty. Reguła zależna od obu osi naraz łamie założenie niezależności i wtedy tabela może być lepsza niż wzorzec.

### Co widzimy

`ShowPricing.price(day, format)` ma tabelę cen 3x3 wpisaną w zagnieżdżone warunki. Dwie osie zmienności - format i reguła dnia ("tani wtorek" -30%, weekend +2.00) - są splecione.

```java
if (format.equals("2D")) {
    return Money.of(day == DayOfWeek.TUESDAY ? "17.50" : weekend ? "27.00" : "25.00");
} else if (format.equals("3D")) {
    return Money.of(day == DayOfWeek.TUESDAY ? "22.40" : weekend ? "34.00" : "32.00");
} ...
```

Ta scena ma **dwie ścieżki**: krok 1 jest wspólny, krok 2 to ścieżka A (Strategy dla reguły dnia), krok 3 to ścieżka B (typ formatu z zachowaniem) - budowana od kroku 1, nie od kroku 2. Test równoważności sprawdza pełną tabelę dla obu ścieżek.

### Krok 1: rozplecenie osi (wspólny)

**Zmiany:**

1. Tabela to w rzeczywistości dwie niezależne reguły. Wydzielamy (Extract Method) prywatną statyczną metodę `basePrice(String format)`: `switch` po formacie zwraca 25.00 / 32.00 / 40.00, dla nieznanego formatu ten sam wyjątek co start.
2. Wydzielamy drugą metodę `adjustForDay(DayOfWeek day, Money base)`: `switch` po dniu - wtorek to `base.minus(base.percent(30))`, weekend `base.plus(Money.of("2.00"))`, pozostałe dni `base`. Zmienna lokalna `weekend` znika.
3. `price` staje się złożeniem obu metod.

**Przed:**

```java
public Money price(DayOfWeek day, String format) {
    boolean weekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    if (format.equals("2D")) {
        return Money.of(day == DayOfWeek.TUESDAY ? "17.50" : weekend ? "27.00" : "25.00");
    } else if (format.equals("3D")) {
        return Money.of(day == DayOfWeek.TUESDAY ? "22.40" : weekend ? "34.00" : "32.00");
    } else if (format.equals("IMAX")) {
        return Money.of(day == DayOfWeek.TUESDAY ? "28.00" : weekend ? "42.00" : "40.00");
    }
    throw new IllegalArgumentException("unknown format: " + format);
}
```

**Po:**

```java
public Money price(DayOfWeek day, String format) {
    return adjustForDay(day, basePrice(format));
}

private static Money basePrice(String format) {
    return switch (format) {
        case "2D" -> Money.of("25.00");
        case "3D" -> Money.of("32.00");
        case "IMAX" -> Money.of("40.00");
        default -> throw new IllegalArgumentException("unknown format: " + format);
    };
}

private static Money adjustForDay(DayOfWeek day, Money base) {
    return switch (day) {
        case TUESDAY -> base.minus(base.percent(30));
        case SATURDAY, SUNDAY -> base.plus(Money.of("2.00"));
        default -> base;
    };
}
```

**Uruchom:** `scripts/warsztat.sh test m6/s20` - zielone (9 cen i nieznany format).
**Co powiedzieć:** to jest moment decyzji. Ten sam `switch` może sygnalizować różne problemy - pytamy, **która oś zmienia się częściej**.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m6/s20 0 1`

### Krok 2: ścieżka A - zmienia się reguła dnia (Strategy)

**Zmiany:**

1. Powstaje nowy plik `DayPolicy.java`: interfejs funkcyjny z metodą `Money apply(Money base)` - korekta dnia jako wymienny algorytm (Strategy).
2. Powstaje nowy plik `DayPolicies.java`: stałe `CHEAP_TUESDAY`, `WEEKEND`, `REGULAR` jako lambdy oraz kalendarz `standard(DayOfWeek day)`, który przejmuje `switch` z `adjustForDay`.
3. `ShowPricing` dostaje pole `Function<DayOfWeek, DayPolicy> calendar` i dwa konstruktory: wstrzykujący kalendarz oraz bezargumentowy delegujący do `DayPolicies::standard`. Metoda `adjustForDay` znika, a format zostaje prostym `switch` w `basePrice`.

**Przed:**

```java
public Money price(DayOfWeek day, String format) {
    return adjustForDay(day, basePrice(format));
}
...
private static Money adjustForDay(DayOfWeek day, Money base) {
    return switch (day) {
        case TUESDAY -> base.minus(base.percent(30));
        case SATURDAY, SUNDAY -> base.plus(Money.of("2.00"));
        default -> base;
    };
}
```

**Po (`DayPolicy.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Korekta ceny za dzień jako wymienny algorytm - Strategy. */
@FunctionalInterface
public interface DayPolicy {
    Money apply(Money base);
}
```

**Po (`DayPolicies.java`, nowy plik):**

```java
import java.time.DayOfWeek;

import pl.training.workshop.shared.Money;

/** Kalendarz polityk - nowa akcja dniowa zmienia tylko ten plik. */
public final class DayPolicies {
    public static final DayPolicy CHEAP_TUESDAY = base -> base.minus(base.percent(30));
    public static final DayPolicy WEEKEND = base -> base.plus(Money.of("2.00"));
    public static final DayPolicy REGULAR = base -> base;

    private DayPolicies() {
    }

    public static DayPolicy standard(DayOfWeek day) {
        return switch (day) {
            case TUESDAY -> CHEAP_TUESDAY;
            case SATURDAY, SUNDAY -> WEEKEND;
            default -> REGULAR;
        };
    }
}
```

**Po (`ShowPricing.java`):**

```java
import java.time.DayOfWeek;
import java.util.Objects;
import java.util.function.Function;

import pl.training.workshop.shared.Money;

public final class ShowPricing {
    private final Function<DayOfWeek, DayPolicy> calendar;

    public ShowPricing() {
        this(DayPolicies::standard);
    }

    public ShowPricing(Function<DayOfWeek, DayPolicy> calendar) {
        this.calendar = Objects.requireNonNull(calendar, "calendar");
    }

    public Money price(DayOfWeek day, String format) {
        return calendar.apply(day).apply(basePrice(format));
    }
```

(metoda `basePrice` bez zmian; metoda `adjustForDay` znika)

**Uruchom:** test zielony; `pathAMakesANewDayCampaignCheap` dodaje "środę seniora" bez dotykania formatów.
**Co powiedzieć:** wybierz tę ścieżkę, gdy marketing co miesiąc zmienia akcje dniowe, a formaty są stabilne. Zestaw polityk jest otwarty i wstrzykiwany.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m6/s20 1 2`

### Krok 3: ścieżka B - zmienia się zestaw formatów (typ z zachowaniem)

**Zmiany:**

1. Ścieżka B jest alternatywą budowaną od kroku 1, nie kontynuacją kroku 2 - punktem wyjścia jest `step1`, bez `DayPolicy` i `DayPolicies`.
2. Powstaje nowy plik `Format.java`: enum ze stałymi `TWO_D("2D", "25.00")`, `THREE_D("3D", "32.00")`, `IMAX("IMAX", "40.00")`, fabryką `Format.of(code)` rzucającą ten sam wyjątek `unknown format` oraz metodą `priceOn(DayOfWeek day)`, do której trafia `switch` reguły dnia.
3. `ShowPricing` kurczy się do delegacji do typu; metody `basePrice` i `adjustForDay` znikają.

**Przed:**

```java
private static Money basePrice(String format) {
    return switch (format) {
        case "2D" -> Money.of("25.00");
        case "3D" -> Money.of("32.00");
        case "IMAX" -> Money.of("40.00");
        default -> throw new IllegalArgumentException("unknown format: " + format);
    };
}
```

**Po (`Format.java`, nowy plik):**

```java
import java.time.DayOfWeek;

import pl.training.workshop.shared.Money;

/** Format jako typ z zachowaniem - nowy format to jedna stała. */
public enum Format {
    TWO_D("2D", "25.00"),
    THREE_D("3D", "32.00"),
    IMAX("IMAX", "40.00");

    private final String code;
    private final Money base;

    Format(String code, String base) {
        this.code = code;
        this.base = Money.of(base);
    }

    public static Format of(String code) {
        for (Format format : values()) {
            if (format.code.equals(code)) {
                return format;
            }
        }
        throw new IllegalArgumentException("unknown format: " + code);
    }

    public Money priceOn(DayOfWeek day) {
        return switch (day) {
            case TUESDAY -> base.minus(base.percent(30));
            case SATURDAY, SUNDAY -> base.plus(Money.of("2.00"));
            default -> base;
        };
    }
}
```

**Po (`ShowPricing.java`, cały plik):**

```java
import java.time.DayOfWeek;

import pl.training.workshop.shared.Money;

public final class ShowPricing {
    public Money price(DayOfWeek day, String format) {
        return Format.of(format).priceOn(day);
    }
}
```

(w tej ścieżce nie ma plików `DayPolicy.java` i `DayPolicies.java` - punktem wyjścia jest krok 1)

**Uruchom:** test zielony.
**Co powiedzieć:** wybierz tę ścieżkę, gdy dochodzą formaty (4DX, ScreenX) z własnymi wyjątkami od reguł, a kalendarz jest stabilny. Porównaj `scripts/warsztat.sh diff m6/s20 1 3` z `diff m6/s20 1 2`.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m6/s20 1 3` (alternatywa dla kroku 2; `diff 2 3` pokazuje zamianę ścieżki)

### Rozwiązanie i uzasadnienie

Kryterium wyboru: **rodzaj zmienności, nie kształt kodu**.

| Co zmienia się często | Struktura | Co jest tanie |
| --- | --- | --- |
| reguły dnia, kampanie, kalendarz | Strategy (ścieżka A) | nowa polityka, wymiana kalendarza w teście |
| formaty i ich wyjątki | typ z zachowaniem (ścieżka B) | nowy format w jednym miejscu |
| nic, tabela stabilna | krok 1 wystarczy | czytelność bez nowych typów |

Obie ścieżki są równoważne behawioralnie - test to potwierdza. Różnią się kosztem **przyszłej** zmiany. Gdy nie wiemy, która oś będzie się zmieniać, zostajemy na kroku 1.

### Pułapki

- Wybór wzorca "bo ładniej" bez historii zmian (git log, backlog) - zgadujemy przyszłość.
- Obie ścieżki naraz (Strategy dnia w typie formatu) - podwójna ceremonia dla dwóch stabilnych osi.
- Reguła zależna od obu osi naraz ("IMAX we wtorek bez zniżki") - łamie założenie niezależności z kroku 1; wtedy tabela może być lepsza niż wzorzec.

### Pytanie do sali

Biznes zapowiada "IMAX we wtorek bez zniżki". Która ścieżka przyjmie to łatwiej i dlaczego?

## Proponowana kolejność pokazu

**Ścieżka krótka (~75 min)** - po jednej scenie z każdej grupy slajdów, z naciskiem na kontrakt:

1. s20 mapa decyzji (12 min) - ustawia pytanie "jaki rodzaj zmienności?" na cały moduł.
2. s01 Strategy (12 min) - pułapka momentu wyboru.
3. s08 State (15 min) - tabela przejść przed hierarchią, kolejność efektów.
4. s07 Decorator (12 min) - kolejność jest kontraktem, granice przezroczystości.
5. s09 Observer (12 min, kroki 1-2, krok 3 omówić z `diff`) - fail-fast i rozszerzenie kontra refaktoryzacja.
6. s10 Implicit Tree (12 min) - test różnicowy i mapper.

**Ścieżka pełna (~4 h z przerwami)** - kolejność zgodna z agendą slajdów:

1. Strategy, polimorfizm, typ: s20 (wprowadzenie), s01, s02, s03.
2. Builder, Factory, Decorator: s04, s05, s06, s07.
3. State, Observer, Composite: s08, s09, s10.
4. Adapter, Command, Template Method: s14, s15, s16.
5. Jeden/wiele, Singleton: s12, s11, s17.
6. Collecting Parameter, Visitor, Extract Composite: s18, s19, s13.
7. Podsumowanie: wróć do s20 i poproś salę o przypisanie każdej sceny do wiersza mapy decyzji.

Sceny s11 i s13 (po 2 kroki) dobrze sprawdzają się jako samodzielna praca uczestników w parach, a s04 i s05 jako jeden blok "Factory" z porównaniem obu refaktoryzacji.

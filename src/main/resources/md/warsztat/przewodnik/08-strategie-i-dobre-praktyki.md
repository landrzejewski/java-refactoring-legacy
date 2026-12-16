# Moduł 8. Strategie i dobre praktyki - warsztat CineLegacy: przewodnik prowadzącego

Trzynaście małych scen pokazuje strategie z modułu 8 na kodzie kina CineLegacy: przyrostową wymianę implementacji (Branch by Abstraction, Strangler Fig, shadow), Boy Scout Rule, serię zmian gotowych do przeglądu, ADR i dokumentację żywą, bramki kompilatora i jakości, codemod na AST, wdrożenie etapowe oraz migrację danych expand and contract. Każda scena to pakiet `start` (stan wyjściowy) i kompletne snapshoty `stepN` po każdym ruchu; test sceny uruchamiasz po każdym kroku.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh list m8                 # sceny i kroki modułu 8
scripts/warsztat.sh test m8/s01             # testy jednej sceny (albo całego modułu: m8)
scripts/warsztat.sh diff m8/s03 1 2         # co zmienia krok 2 względem kroku 1 (0 = start)
scripts/warsztat.sh diff m8/s03 1 2 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh jump m8/s03 2           # start = step2, gdy trzeba przeskoczyć krok
scripts/warsztat.sh next m8/s03             # następny krok do start + podsumowanie zmian
scripts/warsztat.sh next                    # kolejny krok tej samej sceny (scena zapamiętana)
scripts/warsztat.sh prev                    # krok wstecz
scripts/warsztat.sh status                  # który krok jest teraz w start
scripts/warsztat.sh reset m8/s03            # przywraca start z repozytorium
```

- Zasada: **jeden krok - jeden test - jedno zdanie komentarza**. Zanim ruszysz kod, powiedz, jaki dowód da test po kroku.
- **Krok po kroku bez numerów:** `scripts/warsztat.sh next` wstawia do `start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `start`. Skrypt pamięta ostatnią scenę, więc po pierwszym `next m8/sNN` wystarczy samo `next`. Ręczne zmiany w `start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- W tym module część testów to nie tylko równoważność (`SNNEquivalenceTest`), ale też dowody strategii (`SNNSolutionTest`): raport rozbieżności, dziennik efektów ubocznych, wynik bramki, lista naruszeń ADR. Testy, które **dokumentują stan startowy** (np. "start wysyła dwa maile", "start narusza ADR"), zmienią kolor na czerwony, gdy wykonasz kroki na pakiecie `start` - to znak, że start jest już naprawiony. Po pokazie: `scripts/warsztat.sh reset`.
- Sceny s07, s08, s10, s12 i s13 czytają pliki źródłowe sceny. Testy uruchamiaj z katalogu głównego repozytorium (tak działa `warsztat.sh` i `mvn test`).
- Sceny s08 i s10 celowo zawierają kod z ostrzeżeniami kompilatora (`start` i `sample/dirty`) - to materiał dla bramek, nie niedoróbka.

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Pakiet | Czas |
| --- | --- | --- | --- | --- |
| s01 | 8.1. Gałąź w kodzie (Branch by Abstraction) | 4 | `m8.s01_branchbyabstraction` | ~15 min |
| s02 | 8.1. Figowiec dusiciel (Strangler Fig) | 4 | `m8.s02_stranglerfig` | ~12 min |
| s03 | 8.1. Weryfikacja w cieniu (Parallel Run) | 4 | `m8.s03_parallelrun` | ~15 min |
| s04 | 8.1. Weryfikacja w cieniu (Parallel Run) | 3 | `m8.s04_shadowlimits` | ~12 min |
| s05 | 8.2. Zasada harcerza (Boy Scout Rule) | 2 | `m8.s05_boyscout` | ~8 min |
| s06 | 8.3. Małe zestawy zmian: jedna intencja | 3 | `m8.s06_reviewableseries` | ~10 min |
| s07 | 8.4. Zapis decyzji (ADR) i dokumentacja, która nie kłamie | 2 | `m8.s07_adr` | ~10 min |
| s08 | 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka | 3 | `m8.s08_compilergate` | ~10 min |
| s09 | 8.5. Każde narzędzie dowodzi czegoś innego | 3 | `m8.s09_codemod` | ~15 min |
| s10 | 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka | 4 | `m8.s10_qualitygate` | ~12 min |
| s11 | 8.6. Wdrożenie etapowe to jawna polityka | 3 | `m8.s11_stagedrollout` | ~10 min |
| s12 | 8.6. Zmiana danych: rozszerz i zwęź (Expand and Contract) | 4 | `m8.s12_expandcontract` | ~15 min |
| s13 | 8.4. Zapis decyzji (ADR) i dokumentacja, która nie kłamie | 2 | `m8.s13_livingdocs` | ~8 min |

## Scena s01. Branch by Abstraction na cenniku z CinemaManager

**Temat ze slajdów:** 8.1. Gałąź w kodzie (Branch by Abstraction)
**Pakiet:** `pl.training.workshop.m8.s01_branchbyabstraction` · **Test:** `scripts/warsztat.sh test m8/s01`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `BookingService.confirm` ma wklejony stary cennik z `CinemaManager` (`double`, kody formatu, typy "S"/"E"/"C") i nie ma szwu, przez który dałoby się go wymienić. Izolujemy stary cennik w osobnej klasie, chowamy go za abstrakcją `TicketPricing` zwracającą `Money`, dokładamy obok `ModernTicketPricing` z przełącznikiem, a na końcu usuwamy starą ścieżkę.

**Zasada:** Branch by Abstraction to "gałąź" zrobiona w kodzie, a nie w Git: stabilny kontrakt wewnątrz aplikacji, za nim stara i nowa implementacja, a każdy krok trafia od razu do głównej gałęzi. Wydzielenie abstrakcji i adaptera to jeszcze refaktoryzacja, a nowa implementacja i przełączenie to już migracja. Nie mylić ze Strangler Fig, który działa na granicy systemu, a nie wewnątrz aplikacji.

**Efekt:** `BookingService` zależy tylko od `TicketPricing` i liczy w `Money`, a starego cennika i przełącznika `PricingMode` już nie ma - migracja jest zamknięta. Do pilnowania zostaje moment zaokrąglenia: nowy kod zaokrągla każdy procent osobno, a legacy dopiero sumę.

### Co widzimy

`start.BookingService.confirm` to kopia cennika z `CinemaManager.book()`: `double`, kody formatu `1/2/3`, typy biletu `"S"/"E"/"C"` i formatowanie potwierdzenia w jednej metodzie. Chcemy wymienić cennik na nową implementację, ale nie ma szwu, a długa gałąź w Git na czas przepisywania to antywzorzec.

```java
double sum = 0;
for (int i = 0; i < request.seats().size(); i++) {
    double p = 0;
    int f = s.format();
    if (f == 1) {
        p = 25.00;
    } ...
}
if (request.seats().size() >= 10) {
    sum = sum - sum * 0.10;
}
```

### Krok 1: Extract Method + Move - stary cennik w osobnej klasie

**Zmiany:**

1. Cały blok liczący cenę w `confirm`, od odczytu seansu do wyliczenia `total`, wydzielamy do metody `total`, która zwraca `double` (Extract Method, ⌥⌘M).
2. Metodę `total` przenosimy do nowej klasy `LegacyTicketPricing` (Move, F6). Treści obliczeń nie zmieniamy ani o jeden znak.
3. `BookingService` dostaje pole `pricing` typu `LegacyTicketPricing`. Metoda `confirm` pyta je o kwotę i sama zajmuje się już tylko złożeniem tekstu potwierdzenia.

**Przed (`BookingService.java`):**

```java
public String confirm(BookingRequest request) {
    Screening s = request.screening();
    double sum = 0;
    for (int i = 0; i < request.seats().size(); i++) {
        double p = 0;
        int f = s.format();
        if (f == 1) {
            p = 25.00;
        } else if (f == 2) {
            p = 32.00;
        } else if (f == 3) {
            p = 40.00;
        }
        String type = request.types().get(i);
        if (type.equals("S")) {
            p = p - p * 0.25;
        } else if (type.equals("E")) {
            p = p - p * 0.30;
        } else if (type.equals("C")) {
            p = p - p * 0.40;
        }
        if (s.start().getHour() < 12) {
            p = p - 5;
        }
        if (Integer.parseInt(request.seats().get(i).substring(1)) >= s.vipFromRow()) {
            p = p + 10;
        }
        if (f == 2 && !request.ownGlasses()) {
            p = p + 3;
        }
        sum = sum + p;
    }
    if (request.seats().size() >= 10) {
        sum = sum - sum * 0.10;
    }
    sum = Math.round(sum * 100) / 100.0;
    double total = sum;
    if (request.web()) {
        total = total + 2.00 * request.seats().size();
    }
    return s.title() + ": " + String.join(",", request.seats())
            + " - do zaplaty " + String.format(Locale.ROOT, "%.2f", total);
}
```

**Po (`BookingService.java`):**

```java
private final LegacyTicketPricing pricing = new LegacyTicketPricing();

public String confirm(BookingRequest request) {
    double total = pricing.total(request);
    return request.screening().title() + ": " + String.join(",", request.seats())
            + " - do zaplaty " + String.format(Locale.ROOT, "%.2f", total);
}
```

**Po (`LegacyTicketPricing.java` - nowa klasa):**

```java
public final class LegacyTicketPricing {
    public double total(BookingRequest request) {
        Screening s = request.screening();
        double sum = 0;
        for (int i = 0; i < request.seats().size(); i++) {
            double p = 0;
            int f = s.format();
            if (f == 1) {
                p = 25.00;
            } else if (f == 2) {
                p = 32.00;
            } else if (f == 3) {
                p = 40.00;
            }
            String type = request.types().get(i);
            if (type.equals("S")) {
                p = p - p * 0.25;
            } else if (type.equals("E")) {
                p = p - p * 0.30;
            } else if (type.equals("C")) {
                p = p - p * 0.40;
            }
            if (s.start().getHour() < 12) {
                p = p - 5;
            }
            if (Integer.parseInt(request.seats().get(i).substring(1)) >= s.vipFromRow()) {
                p = p + 10;
            }
            if (f == 2 && !request.ownGlasses()) {
                p = p + 3;
            }
            sum = sum + p;
        }
        if (request.seats().size() >= 10) {
            sum = sum - sum * 0.10;
        }
        sum = Math.round(sum * 100) / 100.0;
        double total = sum;
        if (request.web()) {
            total = total + 2.00 * request.seats().size();
        }
        return total;
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m8/s01` - równoważność zielona dla wszystkich wariantów.
**Co powiedzieć:** starego kodu nie poprawiamy, tylko go izolujemy. Nadal jest brzydki, ale ma już jedno wejście i jedno wyjście, więc będzie go czym zastąpić.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m8/s01 0 1`

### Krok 2: abstrakcja TicketPricing, stary cennik za nią

**Zmiany:**

1. Powstaje interfejs `TicketPricing` z jedną metodą `total` (Extract Interface na `LegacyTicketPricing`). Kontrakt zwraca `Money`, a nie `double`, bo projektujemy go pod przyszłą implementację (Change Signature, ⌘F6).
2. `LegacyTicketPricing` implementuje ten interfejs. Wnętrze obliczeń zostaje bez zmian, a dopiero ostatnia linia zamienia wynik na `Money`: `new Money(BigDecimal.valueOf(total))`.
3. `BookingService` dostaje cennik w konstruktorze i zna już tylko typ `TicketPricing`. Konstruktor bez parametrów nadal podstawia starą implementację, więc zachowanie się nie zmienia.
4. Formatowanie kwoty do dwóch miejsc po przecinku znika z `confirm`, bo robi to `Money.toString()`.

**Przed (`BookingService.java`):**

```java
private final LegacyTicketPricing pricing = new LegacyTicketPricing();

public String confirm(BookingRequest request) {
    double total = pricing.total(request);
    return request.screening().title() + ": " + String.join(",", request.seats())
            + " - do zaplaty " + String.format(Locale.ROOT, "%.2f", total);
}
```

**Przed (`LegacyTicketPricing.java` - początek i koniec):**

```java
public final class LegacyTicketPricing {
    public double total(BookingRequest request) {
        Screening s = request.screening();
        double sum = 0;

        sum = Math.round(sum * 100) / 100.0;
        double total = sum;
        if (request.web()) {
            total = total + 2.00 * request.seats().size();
        }
        return total;
    }
}
```

**Po (`TicketPricing.java` - nowy interfejs):**

```java
public interface TicketPricing {
    Money total(BookingRequest request);
}
```

**Po (`LegacyTicketPricing.java` - początek i koniec):**

```java
public final class LegacyTicketPricing implements TicketPricing {
    @Override
    public Money total(BookingRequest request) {
        Screening s = request.screening();
        double sum = 0;

        sum = Math.round(sum * 100) / 100.0;
        double total = sum;
        if (request.web()) {
            total = total + 2.00 * request.seats().size();
        }
        return new Money(BigDecimal.valueOf(total));
    }
}
```

**Po (`BookingService.java`):**

```java
private final TicketPricing pricing;

public BookingService() {
    this(new LegacyTicketPricing());
}

public BookingService(TicketPricing pricing) {
    this.pricing = pricing;
}

public String confirm(BookingRequest request) {
    return request.screening().title() + ": " + String.join(",", request.seats())
            + " - do zaplaty " + pricing.total(request);
}
```

(w `LegacyTicketPricing` pominięto środek metody `total`, czyli pętlę po miejscach i rabat grupowy, bo jest identyczny jak w kroku 1)

**Uruchom:** test zielony.
**Co powiedzieć:** abstrakcję projektujemy pod przyszłość, dlatego zwraca `Money`, a stary kod dostaje mały adapter na wyjściu. Do tego momentu to czysta refaktoryzacja, więc można ją od razu zintegrować z główną gałęzią.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m8/s01 1 2`

### Krok 3: nowa implementacja obok i przełącznik

**Zmiany:**

1. Obok starej klasy powstaje `ModernTicketPricing`, druga implementacja `TicketPricing`. Liczy w `Money`, kody formatu i typu biletu tłumaczy instrukcją `switch`, a kwoty i próg grupy trzyma w nazwanych stałych.
2. Powstaje wyliczenie `PricingMode` z wartościami `LEGACY` i `MODERN`. To jawny przełącznik zamiast flagi logicznej.
3. `BookingService` dostaje konstruktor `BookingService(PricingMode)`, który wybiera właściwą implementację. To jedyne miejsce w kodzie, które zna obie.
4. Domyślny tryb to `LEGACY`, więc samo wdrożenie nowego kodu niczego jeszcze nie przełącza.

**Przed (`BookingService.java`):**

```java
private final TicketPricing pricing;

public BookingService() {
    this(new LegacyTicketPricing());
}

public BookingService(TicketPricing pricing) {
    this.pricing = pricing;
}
```

**Po (`BookingService.java`):**

```java
private final TicketPricing pricing;

public BookingService() {
    this(PricingMode.LEGACY);
}

public BookingService(PricingMode mode) {
    this(switch (mode) {
        case LEGACY -> new LegacyTicketPricing();
        case MODERN -> new ModernTicketPricing();
    });
}

public BookingService(TicketPricing pricing) {
    this.pricing = pricing;
}
```

**Po (`PricingMode.java` - nowe wyliczenie):**

```java
public enum PricingMode {
    LEGACY,
    MODERN
}
```

**Po (`ModernTicketPricing.java` - nowa klasa):**

```java
public final class ModernTicketPricing implements TicketPricing {
    private static final Money MORNING_DISCOUNT = Money.of("5.00");
    private static final Money VIP_SURCHARGE = Money.of("10.00");
    private static final Money GLASSES_3D = Money.of("3.00");
    private static final Money ONLINE_FEE = Money.of("2.00");
    private static final int GROUP_SIZE = 10;

    @Override
    public Money total(BookingRequest request) {
        Money tickets = Money.ZERO;
        for (int i = 0; i < request.seats().size(); i++) {
            tickets = tickets.plus(ticket(request, request.seats().get(i), request.types().get(i)));
        }
        int count = request.seats().size();
        if (count >= GROUP_SIZE) {
            tickets = tickets.minus(tickets.percent(10));
        }
        Money fees = request.web() ? ONLINE_FEE.times(count) : Money.ZERO;
        return tickets.plus(fees);
    }

    private Money ticket(BookingRequest request, String seat, String type) {
        Screening screening = request.screening();
        Money base = basePrice(screening.format());
        Money price = base.minus(base.percent(discountPercent(type)));
        if (screening.start().getHour() < 12) {
            price = price.minus(MORNING_DISCOUNT);
        }
        if (Integer.parseInt(seat.substring(1)) >= screening.vipFromRow()) {
            price = price.plus(VIP_SURCHARGE);
        }
        if (screening.format() == 2 && !request.ownGlasses()) {
            price = price.plus(GLASSES_3D);
        }
        return price;
    }

    private static Money basePrice(int format) {
        return switch (format) {
            case 1 -> Money.of("25.00");
            case 2 -> Money.of("32.00");
            case 3 -> Money.of("40.00");
            default -> throw new IllegalArgumentException("Nieznany format: " + format);
        };
    }

    private static int discountPercent(String type) {
        return switch (type) {
            case "S" -> 25;
            case "E" -> 30;
            case "C" -> 40;
            default -> 0;
        };
    }
}
```

(metoda `confirm`, interfejs i `LegacyTicketPricing` bez zmian)

**Uruchom:** test zielony; `S01SolutionTest.legacyAndModernPricingFulfilTheSameContract` porównuje obie implementacje na tych samych żądaniach.
**Co powiedzieć:** wdrożenie nowego kodu nie zmienia zachowania, zmienia je dopiero konfiguracja. To już migracja, a nie refaktoryzacja, więc przełącznik musi mieć właściciela i termin usunięcia.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m8/s01 2 3`

### Krok 4: usunięcie starej implementacji i przełącznika

**Zmiany:**

1. Konstruktor bez parametrów tworzy teraz `ModernTicketPricing`, a konstruktor z `PricingMode` znika.
2. Usuwamy `LegacyTicketPricing` i `PricingMode`, bo nikt już z nich nie korzysta (Safe Delete, ⌘⌦).
3. Interfejs `TicketPricing` i konstruktor, który go przyjmuje, zostają. Dzięki nim w testach nadal można podstawić inny cennik.

**Przed (`BookingService.java`):**

```java
private final TicketPricing pricing;

public BookingService() {
    this(PricingMode.LEGACY);
}

public BookingService(PricingMode mode) {
    this(switch (mode) {
        case LEGACY -> new LegacyTicketPricing();
        case MODERN -> new ModernTicketPricing();
    });
}

public BookingService(TicketPricing pricing) {
    this.pricing = pricing;
}
```

**Przed (`PricingMode.java` - usuwany plik):**

```java
public enum PricingMode {
    LEGACY,
    MODERN
}
```

**Po (`BookingService.java`):**

```java
private final TicketPricing pricing;

public BookingService() {
    this(new ModernTicketPricing());
}

public BookingService(TicketPricing pricing) {
    this.pricing = pricing;
}
```

(usuwany jest też plik `LegacyTicketPricing.java`, pokazany w krokach 1 i 2; `ModernTicketPricing` i metoda `confirm` bez zmian)

**Uruchom:** test zielony; `migrationIsClosedOnlyWhenTheOldPathIsGone` sprawdza, że klas już nie ma.
**Co powiedzieć:** migracja kończy się dopiero po usunięciu starej ścieżki. Abstrakcja może zostać, bo jest wygodnym szwem dla testów.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh diff m8/s01 3 4`

### Rozwiązanie i uzasadnienie

Cztery kroki, każdy z zielonym buildem i możliwy do zintegrowania osobno. Gałąź istnieje w kodzie (abstrakcja + przełącznik), a nie w systemie kontroli wersji. Test równoważności obejmuje obie gałęzie przełącznika w kroku 3.

### Pułapki

- Moment zaokrąglenia: legacy sumuje `double` i zaokrągla na końcu, nowy kod zaokrągla każdy procent. Dla kwot z "połową grosza" (np. 10% z 245.25) wyniki mogą się różnić - dopisz taki przypadek do testu kontraktu, zanim przełączysz.
- Nieznany kod formatu: stary cennik przyjmuje wtedy cenę bazową 0, a `ModernTicketPricing` rzuca wyjątek. To różnica w zachowaniu, której test równoważności nie obejmuje, więc przed przełączeniem trzeba ją uzgodnić.
- Abstrakcja skopiowana 1:1 ze starej sygnatury (`double total(...)`) utrwala stary model.
- Przełącznik bez terminu usunięcia staje się nowym legacy.

### Pytanie do sali

Który z czterech kroków jest refaktoryzacją, a który migracją? Jakie dowody są potrzebne dla każdego z nich?

## Scena s02. Strangler Fig - fasada, która przejmuje ścieżki

**Temat ze slajdów:** 8.1. Figowiec dusiciel (Strangler Fig)
**Pakiet:** `pl.training.workshop.m8.s02_stranglerfig` · **Test:** `scripts/warsztat.sh test m8/s02`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `LegacyCinema` jest wystawiony klientom wprost jako `CinemaApi`, więc nie da się przenieść rezerwacji bez raportu. Stawiamy przed nim `CinemaFacade`, która najpierw deleguje 1:1, potem kieruje rezerwację do `BookingModule`, raport do `ReportModule`, a na końcu legacy znika.

**Zasada:** Strangler Fig to przejmowanie systemu operacja po operacji: brama, proxy lub fasada na granicy systemu kieruje część ruchu do nowego komponentu, a reszta dalej trafia do starego. Każdy element przejściowy, tu fasada i jej routing, potrzebuje właściciela i kryterium usunięcia. Fasada tylko kieruje ruch - nie powinna mieć własnej logiki biznesowej.

**Efekt:** Klienci rozmawiają z fasadą, która opisuje routing w `routes()`, a `LegacyCinema` zostało usunięte po przejęciu obu ścieżek. Przez okres hybrydy obie strony musiały pisać do `BookingLedger` w tym samym formacie - zgodność danych to osobny kontrakt migracji.

### Co widzimy

`start.LegacyCinema` implementuje publiczne API `CinemaApi` (rezerwacja i raport) i jest wystawiony klientom wprost. Obie operacje korzystają ze wspólnej bazy `BookingLedger`. Nie da się przenieść jednej operacji bez drugiej.

```java
public final class LegacyCinema implements CinemaApi {
    public String book(String email, String title, int format, int tickets, boolean web) { ... }
    public String report() { ... }
}
```

### Krok 1: fasada 1:1

**Zmiany:**

1. Powstaje klasa `CinemaFacade`, która implementuje to samo publiczne API `CinemaApi` co stary system. W środku trzyma `LegacyCinema` w polu `legacy`.
2. Metody `book` i `report` przekazują wywołanie do starego systemu bez żadnej własnej logiki (Delegate Methods, ⌘N).
3. Dodatkowa metoda `routes` opisuje, kto obsługuje którą operację. Na razie obie obsługuje `legacy`.
4. Klienci tworzą teraz `CinemaFacade` zamiast `LegacyCinema`. Sam stary system się nie zmienia.

**Przed (`LegacyCinema.java` - klienci używają tej klasy wprost):**

```java
public final class LegacyCinema implements CinemaApi {
    private final BookingLedger ledger;

    public LegacyCinema(BookingLedger ledger) {
        this.ledger = ledger;
    }

}
```

**Po (`CinemaFacade.java` - nowa klasa, której używają klienci):**

```java
public final class CinemaFacade implements CinemaApi {
    private final LegacyCinema legacy;

    public CinemaFacade(BookingLedger ledger) {
        this.legacy = new LegacyCinema(ledger);
    }

    @Override
    public String book(String email, String title, int format, int tickets, boolean web) {
        return legacy.book(email, title, format, tickets, web);
    }

    @Override
    public String report() {
        return legacy.report();
    }

    /** Żywa dokumentacja routingu: kto obsługuje którą operację. */
    public Map<String, String> routes() {
        return Map.of("book", "legacy", "report", "legacy");
    }
}
```

(w `LegacyCinema` pominięto metody `book` i `report`; pokazują je kroki 2 i 3, w których są przejmowane)

**Uruchom:** `scripts/warsztat.sh test m8/s02` - scenariusz klienta (rezerwacje + raport) daje identyczny zapis.
**Co powiedzieć:** fasada niczego nie zmienia, ale daje jedno miejsce, w którym można przekierować pojedynczą operację. Od teraz klienci rozmawiają z fasadą.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m8/s02 0 1`

### Krok 2: przejęcie pierwszej ścieżki - rezerwacja

**Zmiany:**

1. Powstaje klasa `BookingModule` z metodą `book`. Reguły są te same co w `LegacyCinema.book`, ale kwoty liczy `Money`, a opłata internetowa i próg grupy mają nazwane stałe `ONLINE_FEE` i `GROUP_SIZE`.
2. Nowy moduł zapisuje rezerwacje do tej samej bazy `BookingLedger` i w tym samym formacie co stary system.
3. `CinemaFacade` tworzy oba komponenty na wspólnej bazie i kieruje `book` do pola `bookings`. Metoda `report` nadal trafia do `LegacyCinema`.
4. `routes` pokazuje nowy stan: `book` obsługuje `new`, a `report` nadal `legacy`.

**Przed (`CinemaFacade.java`):**

```java
private final LegacyCinema legacy;

public CinemaFacade(BookingLedger ledger) {
    this.legacy = new LegacyCinema(ledger);
}

@Override
public String book(String email, String title, int format, int tickets, boolean web) {
    return legacy.book(email, title, format, tickets, web);
}

/** Żywa dokumentacja routingu: kto obsługuje którą operację. */
public Map<String, String> routes() {
    return Map.of("book", "legacy", "report", "legacy");
}
```

**Przed (`LegacyCinema.java` - przejmowana operacja):**

```java
@Override
public String book(String email, String title, int format, int tickets, boolean web) {
    if (tickets <= 0) {
        return "ERROR: no seats";
    }
    double p = format == 1 ? 25.00 : format == 2 ? 32.00 : 40.00;
    double sum = p * tickets;
    if (tickets >= 10) {
        sum = sum - sum * 0.10;
    }
    double fees = web ? 2.00 * tickets : 0;
    String id = ledger.nextId();
    ledger.add(new BookingLedger.Booking(id, email, title, tickets,
            new Money(BigDecimal.valueOf(sum)), new Money(BigDecimal.valueOf(fees))));
    return id;
}
```

**Po (`CinemaFacade.java`):**

```java
private final LegacyCinema legacy;
private final BookingModule bookings;

public CinemaFacade(BookingLedger ledger) {
    this.legacy = new LegacyCinema(ledger);
    this.bookings = new BookingModule(ledger);
}

@Override
public String book(String email, String title, int format, int tickets, boolean web) {
    return bookings.book(email, title, format, tickets, web);
}

/** Żywa dokumentacja routingu: kto obsługuje którą operację. */
public Map<String, String> routes() {
    return Map.of("book", "new", "report", "legacy");
}
```

**Po (`BookingModule.java` - nowa klasa):**

```java
public final class BookingModule {
    private static final Money ONLINE_FEE = Money.of("2.00");
    private static final int GROUP_SIZE = 10;

    private final BookingLedger ledger;

    public BookingModule(BookingLedger ledger) {
        this.ledger = ledger;
    }

    public String book(String email, String title, int format, int tickets, boolean web) {
        if (tickets <= 0) {
            return "ERROR: no seats";
        }
        Money value = basePrice(format).times(tickets);
        if (tickets >= GROUP_SIZE) {
            value = value.minus(value.percent(10));
        }
        Money fees = web ? ONLINE_FEE.times(tickets) : Money.ZERO;
        String id = ledger.nextId();
        ledger.add(new BookingLedger.Booking(id, email, title, tickets, value, fees));
        return id;
    }

    private static Money basePrice(int format) {
        return switch (format) {
            case 1 -> Money.of("25.00");
            case 2 -> Money.of("32.00");
            default -> Money.of("40.00");
        };
    }
}
```

(metoda `report` fasady bez zmian; `LegacyCinema` zostaje w całości, tylko jego `book` nie dostaje już ruchu)

**Uruchom:** test zielony; `legacyReportSeesBookingsTakenByTheNewModule` - raport legacy widzi rezerwacje nowego modułu, bo baza jest wspólna.
**Co powiedzieć:** przez jakiś czas system jest hybrydą starego i nowego kodu. Działa to tylko dlatego, że obie strony zapisują dane w tym samym formacie. Zgodność danych to osobny kontrakt, którego trzeba pilnować.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m8/s02 1 2`

### Krok 3: przejęcie kolejnej ścieżki - raport

**Zmiany:**

1. Powstaje klasa `ReportModule` z metodą `report`. Format wyjścia jest taki sam, ale sumy liczy `Money`, a zamiast dwuelementowej tablicy liczb wyniki dla tytułu trzyma mały typ `TitleSales`.
2. `CinemaFacade` kieruje `report` do pola `reports`. Pole `legacy` znika z fasady, bo nie ma już operacji, którą obsługiwałby stary system.
3. `routes` zwraca `new` dla obu operacji.
4. Klasa `LegacyCinema` zostaje w repozytorium bez ruchu, na czas okna wycofania.

**Przed (`CinemaFacade.java`):**

```java
private final LegacyCinema legacy;
private final BookingModule bookings;

public CinemaFacade(BookingLedger ledger) {
    this.legacy = new LegacyCinema(ledger);
    this.bookings = new BookingModule(ledger);
}

@Override
public String report() {
    return legacy.report();
}

/** Żywa dokumentacja routingu: kto obsługuje którą operację. */
public Map<String, String> routes() {
    return Map.of("book", "new", "report", "legacy");
}
```

**Przed (`LegacyCinema.java` - przejmowana operacja):**

```java
@Override
public String report() {
    Map<String, double[]> byTitle = new TreeMap<>();
    double fees = 0;
    int count = 0;
    for (BookingLedger.Booking b : ledger.all()) {
        double[] row = byTitle.computeIfAbsent(b.title(), k -> new double[2]);
        row[0] = row[0] + b.tickets();
        row[1] = row[1] + b.ticketsValue().amount().doubleValue();
        fees = fees + b.fees().amount().doubleValue();
        count = count + b.tickets();
    }
    StringBuilder sb = new StringBuilder("RAPORT\n");
    double revenue = 0;
    for (Map.Entry<String, double[]> e : byTitle.entrySet()) {
        sb.append(e.getKey()).append(": ").append((int) e.getValue()[0]).append(" bil., ")
                .append(String.format(Locale.ROOT, "%.2f", e.getValue()[1])).append("\n");
        revenue = revenue + e.getValue()[1];
    }
    sb.append("Biletow: ").append(count).append("\n");
    sb.append("Przychod z biletow: ").append(String.format(Locale.ROOT, "%.2f", revenue)).append("\n");
    sb.append("Oplaty rezerwacyjne: ").append(String.format(Locale.ROOT, "%.2f", fees)).append("\n");
    return sb.toString();
}
```

**Po (`CinemaFacade.java`):**

```java
private final BookingModule bookings;
private final ReportModule reports;

public CinemaFacade(BookingLedger ledger) {
    this.bookings = new BookingModule(ledger);
    this.reports = new ReportModule(ledger);
}

@Override
public String report() {
    return reports.report();
}

/** Żywa dokumentacja routingu: kto obsługuje którą operację. */
public Map<String, String> routes() {
    return Map.of("book", "new", "report", "new");
}
```

**Po (`ReportModule.java` - nowa klasa):**

```java
public final class ReportModule {
    private final BookingLedger ledger;

    public ReportModule(BookingLedger ledger) {
        this.ledger = ledger;
    }

    public String report() {
        Map<String, TitleSales> byTitle = new TreeMap<>();
        for (BookingLedger.Booking booking : ledger.all()) {
            byTitle.merge(booking.title(), new TitleSales(booking.tickets(), booking.ticketsValue()),
                    TitleSales::plus);
        }
        TitleSales total = byTitle.values().stream().reduce(TitleSales.NONE, TitleSales::plus);
        Money fees = ledger.all().stream().map(BookingLedger.Booking::fees).reduce(Money.ZERO, Money::plus);
        StringBuilder text = new StringBuilder("RAPORT\n");
        byTitle.forEach((title, sales) -> text.append(title).append(": ").append(sales.tickets())
                .append(" bil., ").append(sales.value()).append('\n'));
        return text.append("Biletow: ").append(total.tickets()).append('\n')
                .append("Przychod z biletow: ").append(total.value()).append('\n')
                .append("Oplaty rezerwacyjne: ").append(fees).append('\n')
                .toString();
    }

    private record TitleSales(int tickets, Money value) {
        static final TitleSales NONE = new TitleSales(0, Money.ZERO);

        TitleSales plus(TitleSales other) {
            return new TitleSales(tickets + other.tickets, value.plus(other.value));
        }
    }
}
```

(metoda `book` fasady i `BookingModule` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** stary kod zostaje na czas okna wycofania. Gdyby nowy raport zawiódł, wystarczy przywrócić w fasadzie pole `legacy` i skierować do niego `report` - to kilka linii w jednym pliku.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m8/s02 2 3`

### Krok 4: usunięcie legacy

**Zmiany:**

1. Sprawdzamy, że nikt już nie używa `LegacyCinema`. Fasada przestała się do niego odwoływać w kroku 3.
2. Usuwamy `LegacyCinema` (Safe Delete, ⌘⌦, potwierdza brak użyć).
3. `CinemaFacade`, `BookingModule` i `ReportModule` pozostają bez zmian. Fasada jest teraz zwykłą granicą publicznego API i można ją uprościć, gdy routing przestanie być potrzebny.

**Przed (`LegacyCinema.java` - usuwany plik):**

```java
public final class LegacyCinema implements CinemaApi {
    private final BookingLedger ledger;

    public LegacyCinema(BookingLedger ledger) {
        this.ledger = ledger;
    }

}
```

**Po (`CinemaFacade.java` - kod taki sam jak w kroku 3, bez starego systemu obok):**

```java
public final class CinemaFacade implements CinemaApi {
    private final BookingModule bookings;
    private final ReportModule reports;

    public CinemaFacade(BookingLedger ledger) {
        this.bookings = new BookingModule(ledger);
        this.reports = new ReportModule(ledger);
    }

    @Override
    public String book(String email, String title, int format, int tickets, boolean web) {
        return bookings.book(email, title, format, tickets, web);
    }

    @Override
    public String report() {
        return reports.report();
    }

    /** Żywa dokumentacja routingu: kto obsługuje którą operację. */
    public Map<String, String> routes() {
        return Map.of("book", "new", "report", "new");
    }
}
```

(w `LegacyCinema` pominięto metody `book` i `report`, pokazane w krokach 2 i 3)

**Uruchom:** test zielony; `legacyCinemaIsDeletedInTheLastStep`.
**Co powiedzieć:** kryterium usunięcia było znane od kroku 1: do starego systemu nie trafia żaden ruch, a okno wycofania jest zamknięte.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh diff m8/s02 3 4`

### Rozwiązanie i uzasadnienie

Strangler Fig działa na granicy systemu (publiczne API), Branch by Abstraction (s01) wewnątrz aplikacji. Test równoważności uruchamia ten sam scenariusz klienta na każdym etapie hybrydy.

### Pułapki

- Nowy moduł z innym formatem danych niż legacy - raport legacy przestaje się zgadzać w kroku 2.
- Fasada, która zaczyna mieć własną logikę biznesową.
- Brak `routes()` albo innego jawnego opisu routingu - po miesiącu nikt nie wie, co gdzie działa (patrz s13).

### Pytanie do sali

Którą operację przenieślibyście jako pierwszą w prawdziwym CinemaManager i dlaczego: najprostszą, najczęściej zmienianą czy najbardziej ryzykowną?

## Scena s03. Równoległa weryfikacja (shadow) kalkulatora cen

**Temat ze slajdów:** 8.1. Weryfikacja w cieniu (Parallel Run)
**Pakiet:** `pl.training.workshop.m8.s03_parallelrun` · **Test:** `scripts/warsztat.sh test m8/s03`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `PriceService` woła tylko stary kalkulator w `double`, a gotowy `CandidatePriceCalculator` nigdy nie był porównany z produkcją. Uruchamiamy kandydata w cieniu, zbieramy typowany raport rozbieżności, poprawiamy znaleziony błąd i wprowadzamy jawny tryb `MigrationMode`.

**Zasada:** Równoległa weryfikacja (shadow) liczy wynik obiema implementacjami na prawdziwym ruchu, ale klient dostaje wynik legacy, a awaria kandydata jest izolowana. Nadaje się dla czystych obliczeń bez efektów ubocznych. Zgodność obu implementacji nie dowodzi poprawności - obie mogą mieć ten sam błąd.

**Efekt:** Raport wskazał złą kolejność rabatu porannego i zniżki procentowej, a po poprawce zostaje tylko awaria dla 4DX. W trybie `CANDIDATE` zachowanie dla 4DX świadomie się zmienia (odrzucenie zamiast wyceny 0.00), a `LEGACY` służy za natychmiastowe wycofanie, dopóki stary kod istnieje.

### Co widzimy

`start.PriceService` woła tylko `LegacyPriceCalculator` (double). Obok leży `CandidatePriceCalculator` (Money), napisany przez zespół, ale nigdy nieporównany z produkcją. Jedyne opcje: "włączyć i zobaczyć" albo wieczne testy ręczne.

```java
public Money price(TicketQuery query) {
    return legacy.price(query);
}
```

### Krok 1: dodanie cienia

**Zmiany:**

1. W `PriceService` dodajemy pole `CandidatePriceCalculator candidate` oraz licznik `int mismatches` z metodą odczytu `mismatches()`.
2. W `price` po wyliczeniu wyniku legacy wywołujemy kandydata w bloku `try/catch (RuntimeException)`: inny wynik albo wyjątek zwiększa licznik, a awaria kandydata nie przerywa sprzedaży.
3. Klient nadal dostaje wynik legacy (`return result`).

**Przed:**

```java
public final class PriceService {
    private final LegacyPriceCalculator legacy = new LegacyPriceCalculator();

    public Money price(TicketQuery query) {
        return legacy.price(query);
    }
}
```

**Po:**

```java
public final class PriceService {
    private final LegacyPriceCalculator legacy = new LegacyPriceCalculator();
    private final CandidatePriceCalculator candidate = new CandidatePriceCalculator();
    private int mismatches;

    public Money price(TicketQuery query) {
        Money result = legacy.price(query);
        try {
            if (!candidate.price(query).equals(result)) {
                mismatches++;
            }
        } catch (RuntimeException candidateFailure) {
            mismatches++;
        }
        return result;
    }

    /** Wiemy, ŻE coś się różni, ale nie wiemy CO - licznik to za mało do decyzji. */
    public int mismatches() {
        return mismatches;
    }
}
```

**Uruchom:** test zielony; `step1ShadowSurvivesCandidateFailureButOnlyCountsMismatches` - wyjątek kandydata dla formatu 4DX nie przerywa sprzedaży.
**Co powiedzieć:** klient zawsze dostaje wynik legacy. Ale licznik mówi tylko, ŻE coś się różni - nie wiemy co.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m8/s03 0 1`

### Krok 2: raport rozbieżności

**Zmiany:**

1. Powstaje nowy plik `VerificationReport.java`: `sealed interface Verification` z rekordami `Agreement`, `Divergence` i `CandidateFailure`, lista zdarzeń z metodami `record` i `entries` oraz metoda `problems()` zwracająca czytelne wiersze.
2. W `PriceService` licznik `mismatches` i jego metoda odczytu znikają; w ich miejsce pole `VerificationReport report` - konstruktor przyjmuje raport, a bezargumentowy tworzy `new VerificationReport()`.
3. Porównanie wydzielamy z `price` do prywatnej metody `verify(TicketQuery, Money)`, która zwraca typowane zdarzenie; `price` tylko je zapisuje przez `report.record(verify(query, result))` (Extract Method).

**Po (`VerificationReport.java`, nowy plik):**

```java
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m8.s03_parallelrun.TicketQuery;
import pl.training.workshop.shared.Money;

public final class VerificationReport {
    public sealed interface Verification {
    }

    public record Agreement(TicketQuery query, Money price) implements Verification {
    }

    public record Divergence(TicketQuery query, Money legacy, Money candidate) implements Verification {
    }

    public record CandidateFailure(TicketQuery query, Money legacy, String error) implements Verification {
    }

    private final List<Verification> entries = new ArrayList<>();

    public void record(Verification verification) {
        entries.add(verification);
    }

    public List<Verification> entries() {
        return List.copyOf(entries);
    }

    /** Czytelne wiersze raportu - tylko to, co wymaga uwagi zespołu. */
    public List<String> problems() {
        List<String> lines = new ArrayList<>();
        for (Verification entry : entries) {
            switch (entry) {
                case Agreement agreement -> { }
                case Divergence d -> lines.add("ROZBIEZNOSC " + d.query()
                        + ": legacy " + d.legacy() + ", kandydat " + d.candidate());
                case CandidateFailure f -> lines.add("BLAD KANDYDATA " + f.query() + ": " + f.error());
            }
        }
        return lines;
    }
}
```

**Przed (`PriceService.java`):**

```java
private final LegacyPriceCalculator legacy = new LegacyPriceCalculator();
private final CandidatePriceCalculator candidate = new CandidatePriceCalculator();
private int mismatches;

public Money price(TicketQuery query) {
    Money result = legacy.price(query);
    try {
        if (!candidate.price(query).equals(result)) {
            mismatches++;
        }
    } catch (RuntimeException candidateFailure) {
        mismatches++;
    }
    return result;
}

public int mismatches() {
    return mismatches;
}
```

**Po (`PriceService.java`):**

```java
private final LegacyPriceCalculator legacy = new LegacyPriceCalculator();
private final CandidatePriceCalculator candidate = new CandidatePriceCalculator();
private final VerificationReport report;

public PriceService() {
    this(new VerificationReport());
}

public PriceService(VerificationReport report) {
    this.report = report;
}

public Money price(TicketQuery query) {
    Money result = legacy.price(query);
    report.record(verify(query, result));
    return result;
}

private VerificationReport.Verification verify(TicketQuery query, Money legacyPrice) {
    try {
        Money candidatePrice = candidate.price(query);
        return legacyPrice.equals(candidatePrice)
                ? new VerificationReport.Agreement(query, legacyPrice)
                : new VerificationReport.Divergence(query, legacyPrice, candidatePrice);
    } catch (RuntimeException failure) {
        return new VerificationReport.CandidateFailure(query, legacyPrice,
                failure.getClass().getSimpleName() + ": " + failure.getMessage());
    }
}
```

**Uruchom:** test zielony; `step2ReportShowsWhatDivergedAndWhy` - raport pokazuje dwie rozbieżności (3D dziecko rano: 17.20 vs 19.20, 2D student rano: 13.75 vs 15.00) i awarię dla 4DX.
**Co powiedzieć:** z raportu widać wzorzec: rozbieżności tylko rano i tylko przy zniżce procentowej. Kandydat odejmuje rabat poranny przed procentem.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m8/s03 1 2`

### Krok 3: poprawka znaleziona przez raport

**Zmiany:**

1. W `CandidatePriceCalculator.price` przenosimy blok rabatu porannego (`if (query.start().getHour() < 12) ...`) za wyliczenie zniżki procentowej: rabat odejmujemy od `price`, a nie od `base` - tak jak liczy legacy.
2. `PriceService` i raport bez zmian - poprawność ruchu potwierdza znikająca rozbieżność w raporcie.

**Przed:**

```java
public Money price(TicketQuery query) {
    Money base = basePrice(query.format());
    if (query.start().getHour() < 12) {
        base = base.minus(MORNING_DISCOUNT);
    }
    Money price = base.minus(base.percent(discountPercent(query.type())));
    if (query.row() >= 10) {
        price = price.plus(VIP_SURCHARGE);
    }
    if (query.format().equals("3D")) {
        price = price.plus(GLASSES_3D);
    }
    return price;
}
```

**Po:**

```java
public Money price(TicketQuery query) {
    Money base = basePrice(query.format());
    Money price = base.minus(base.percent(discountPercent(query.type())));
    if (query.start().getHour() < 12) {
        price = price.minus(MORNING_DISCOUNT);
    }
    if (query.row() >= 10) {
        price = price.plus(VIP_SURCHARGE);
    }
    if (query.format().equals("3D")) {
        price = price.plus(GLASSES_3D);
    }
    return price;
}
```

**Uruchom:** test zielony; w raporcie zostaje tylko awaria 4DX.
**Co powiedzieć:** odrzucenie nieznanego formatu to świadoma decyzja (legacy wyceniało 4DX na 0.00!), a nie błąd. Zapisujemy ją jako zaakceptowaną różnicę.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m8/s03 2 3`

### Krok 4: przełączenie

**Zmiany:**

1. Powstaje nowy plik `MigrationMode.java`: enum z wartościami `LEGACY`, `SHADOW` i `CANDIDATE`.
2. W `PriceService` dodajemy pole `MigrationMode mode`; konstruktor przyjmuje teraz `(MigrationMode, VerificationReport)`, a bezargumentowy przekazuje `MigrationMode.SHADOW`.
3. Dotychczasową ścieżkę porównania przenosimy do prywatnej metody `shadow(TicketQuery)`; metoda `verify` znika, a zapis do raportu dzieje się wprost w `shadow`.
4. `price` wybiera ścieżkę przez `switch` po trybie: `LEGACY` woła stary kalkulator, `SHADOW` metodę `shadow`, `CANDIDATE` kandydata.

**Po (`MigrationMode.java`, nowy plik):**

```java
/** Jawny tryb migracji zamiast flagi boolean. */
public enum MigrationMode {
    LEGACY,
    SHADOW,
    CANDIDATE
}
```

**Przed (`PriceService.java`):**

```java
public PriceService() {
    this(new VerificationReport());
}
...
public Money price(TicketQuery query) {
    Money result = legacy.price(query);
    report.record(verify(query, result));
    return result;
}

private VerificationReport.Verification verify(TicketQuery query, Money legacyPrice) { ... }
```

**Po (`PriceService.java`):**

```java
public final class PriceService {
    private final LegacyPriceCalculator legacy = new LegacyPriceCalculator();
    private final CandidatePriceCalculator candidate = new CandidatePriceCalculator();
    private final MigrationMode mode;
    private final VerificationReport report;

    public PriceService() {
        this(MigrationMode.SHADOW, new VerificationReport());
    }

    public PriceService(MigrationMode mode, VerificationReport report) {
        this.mode = mode;
        this.report = report;
    }

    public Money price(TicketQuery query) {
        return switch (mode) {
            case LEGACY -> legacy.price(query);
            case SHADOW -> shadow(query);
            case CANDIDATE -> candidate.price(query);
        };
    }

    private Money shadow(TicketQuery query) {
        Money result = legacy.price(query);
        try {
            Money candidatePrice = candidate.price(query);
            report.record(result.equals(candidatePrice)
                    ? new VerificationReport.Agreement(query, result)
                    : new VerificationReport.Divergence(query, result, candidatePrice));
        } catch (RuntimeException failure) {
            report.record(new VerificationReport.CandidateFailure(query, result,
                    failure.getClass().getSimpleName() + ": " + failure.getMessage()));
        }
        return result;
    }
}
```

**Uruchom:** test zielony; równoważność obejmuje wszystkie trzy tryby, `step4CandidateModeIsAuthoritativeAndRejectsUnknownFormat` pokazuje świadomą zmianę dla 4DX.
**Co powiedzieć:** tryb zamiast flagi boolean, wybór w jednym miejscu. `LEGACY` to natychmiastowe wycofanie, dopóki nie usuniemy starego kodu.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh diff m8/s03 3 4`

### Rozwiązanie i uzasadnienie

Shadow daje dowód na prawdziwym ruchu, zanim nowa implementacja stanie się autorytatywna. Typowane zdarzenia raportu pozwalają podjąć decyzję bez parsowania logów.

### Pułapki

- Brak izolacji awarii kandydata - wyjątek w cieniu zatrzymuje sprzedaż.
- Zgodność obu implementacji nie dowodzi poprawności: obie mogą mieć ten sam błąd (np. wycena 4DX na 0.00 w legacy).
- Produkcyjny cień kosztuje: latencja, timeout, limit ruchu.

### Pytanie do sali

Ile dni ruchu i ile zgodnych porównań wystarczy, żeby przełączyć tryb na CANDIDATE? Kto o tym decyduje?

## Scena s04. Granice trybu shadow - efekty uboczne

**Temat ze slajdów:** 8.1. Weryfikacja w cieniu (Parallel Run)
**Pakiet:** `pl.training.workshop.m8.s04_shadowlimits` · **Test:** `scripts/warsztat.sh test m8/s04`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `ShadowBooking` stosuje shadow do rezerwacji z efektami ubocznymi, więc klient dostaje dwa maile i dwa obciążenia karty, a cień niczego nie zgłasza. Wprowadzamy port `Effects`, w cieniu nagrywamy efekty zamiast je wykonywać, a na końcu wydzielamy czysty `BookingPlanner`, który zwraca plan jako dane.

**Zasada:** Podwójne wykonanie w trybie shadow jest bezpieczne tylko dla czystych obliczeń - płatności, maili, zapisów ani zdarzeń nie wolno powielać. Efekty zamieniamy w dane (Separate Query from Modifier): opis "co zrobić" można porównać, a wykonuje się go tylko raz. Zgodność zwracanego wyniku nie dowodzi zgodności efektów.

**Efekt:** Po rezerwacji klient dostaje jeden mail i jedno obciążenie, a cień porównuje zaplanowane efekty z efektami legacy i wyłapuje błędną kwotę w mailu kandydata. Bezpieczeństwo gwarantuje typ, bo `BookingPlanner` nie ma dostępu do portu efektów; kosztem jest rozdzielenie planu od wykonania i dodatkowy typ `BookingPlan`.

### Co widzimy

`start.ShadowBooking` stosuje shadow "jak dla kalkulatora" do rezerwacji z efektami ubocznymi. `NewBookingFlow` sam obciąża kartę, zapisuje wiersz i wysyła mail. Test pokazuje: klient dostaje **dwa maile i dwa obciążenia**, a cień niczego nie zgłasza, bo porównuje tylko zwracany tekst.

```java
String result = legacy.book(request);
try {
    String shadow = candidate.book(request); // też obciąża kartę i wysyła mail
```

### Krok 1: port efektów (Parameterize Constructor)

**Zmiany:**

1. Powstaje nowy plik `Effects.java`: interfejs z trzema operacjami `Infrastructure`, których używa nowy przepływ - `sendMail`, `charge` i `save` (Extract Interface).
2. Powstaje nowy plik `RealEffects.java`: adapter implementujący `Effects` i delegujący każdą operację do `Infrastructure`.
3. W konstruktorze `NewBookingFlow` zmieniamy typ parametru z `Infrastructure` na `Effects` (pole `infra` staje się polem `effects`); w `book` wszystkie trzy wywołania `infra.*` stają się `effects.*`. Import `...s05_shadowlimits.Infrastructure` znika z tego pliku.
4. W `ShadowBooking` kandydat powstaje teraz przez `new NewBookingFlow(new RealEffects(infra))` - zachowanie (także błędne) bez zmian.

**Po (`Effects.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Port efektów ubocznych - nowa ścieżka nie sięga już bezpośrednio do infrastruktury. */
public interface Effects {
    void sendMail(String to, String text);

    void charge(String card, Money amount);

    void save(String row);
}
```

**Po (`RealEffects.java`, nowy plik):**

```java
import pl.training.workshop.m8.s04_shadowlimits.Infrastructure;
import pl.training.workshop.shared.Money;

/** Adapter portu na prawdziwą infrastrukturę (poczta, płatności, baza). */
public final class RealEffects implements Effects {
    private final Infrastructure infra;

    public RealEffects(Infrastructure infra) {
        this.infra = infra;
    }

    @Override
    public void sendMail(String to, String text) {
        infra.sendMail(to, text);
    }

    @Override
    public void charge(String card, Money amount) {
        infra.charge(card, amount);
    }

    @Override
    public void save(String row) {
        infra.save(row);
    }
}
```

**Przed (`NewBookingFlow.java`):**

```java
private final Infrastructure infra;

public NewBookingFlow(Infrastructure infra) {
    this.infra = infra;
}

public String book(BookingRequest request) {
    Money tickets = TICKET_2D.times(request.tickets());
    Money total = tickets.plus(ONLINE_FEE.times(request.tickets()));
    infra.charge(request.card(), total);
    infra.save(request.title() + ";" + request.email() + ";" + request.tickets() + ";" + total);
    infra.sendMail(request.email(),
            "Bilety " + request.title() + " x" + request.tickets() + ", zaplacono " + tickets);
    return "OK " + total;
}
```

**Po (`NewBookingFlow.java`):**

```java
private final Effects effects;

public NewBookingFlow(Effects effects) {
    this.effects = effects;
}

public String book(BookingRequest request) {
    Money tickets = TICKET_2D.times(request.tickets());
    Money total = tickets.plus(ONLINE_FEE.times(request.tickets()));
    effects.charge(request.card(), total);
    effects.save(request.title() + ";" + request.email() + ";" + request.tickets() + ";" + total);
    effects.sendMail(request.email(),
            "Bilety " + request.title() + " x" + request.tickets() + ", zaplacono " + tickets);
    return "OK " + total;
}
```

**Przed (`ShadowBooking.java`):**

```java
public ShadowBooking(Infrastructure infra) {
    this.legacy = new LegacyBookingFlow(infra);
    this.candidate = new NewBookingFlow(infra);
}
```

**Po (`ShadowBooking.java`):**

```java
public ShadowBooking(Infrastructure infra) {
    this.legacy = new LegacyBookingFlow(infra);
    this.candidate = new NewBookingFlow(new RealEffects(infra));
}
```

**Uruchom:** test zielony; `step1PreparatoryRefactoringKeepsTheBugOnPurpose` - nadal dwa maile.
**Co powiedzieć:** refaktoryzacja przygotowawcza zachowuje zachowanie, także błędne. Mamy szew, który w następnym kroku zmieni wszystko.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m8/s04 0 1`

### Krok 2: przechwycenie efektów w cieniu

**Zmiany:**

1. Powstaje nowy plik `RecordingEffects.java`: implementacja `Effects`, która zapisuje zamiary w formacie dziennika infrastruktury (`MAIL ...`, `CHARGE ...`, `SAVE ...`), niczego nie wykonuje, a nagrania udostępnia przez `recorded()`.
2. W `ShadowBooking` pole `candidate` znika; dochodzi pole `Infrastructure infra`. Kandydata tworzymy w `book` z nagrywarką: `new NewBookingFlow(recorder)`.
3. W `book` przed wywołaniem legacy zapamiętujemy rozmiar dziennika, a po nim wycinamy z dziennika efekty wykonane przez legacy (`legacyEffects`).
4. Porównanie przenosimy do pomocniczej metody `compare(String, List, List)` i wołamy ją dwa razy: dla wyniku i dla efektów; różnice trafiają do `divergences`. Metoda `divergences()` bez zmian.

**Po (`RecordingEffects.java`, nowy plik):**

```java
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.shared.Money;

/** Nagrywa zamiary kandydata w formacie dziennika infrastruktury; niczego nie wykonuje. */
public final class RecordingEffects implements Effects {
    private final List<String> recorded = new ArrayList<>();

    @Override
    public void sendMail(String to, String text) {
        recorded.add("MAIL " + to + ": " + text);
    }

    @Override
    public void charge(String card, Money amount) {
        recorded.add("CHARGE " + card + ": " + amount);
    }

    @Override
    public void save(String row) {
        recorded.add("SAVE " + row);
    }

    public List<String> recorded() {
        return List.copyOf(recorded);
    }
}
```

**Przed (`ShadowBooking.java`):**

```java
private final LegacyBookingFlow legacy;
private final NewBookingFlow candidate;
private final List<String> divergences = new ArrayList<>();

public ShadowBooking(Infrastructure infra) {
    this.legacy = new LegacyBookingFlow(infra);
    this.candidate = new NewBookingFlow(new RealEffects(infra));
}

public String book(BookingRequest request) {
    String result = legacy.book(request);
    try {
        String shadow = candidate.book(request);
        if (!shadow.equals(result)) {
            divergences.add("legacy: " + result + " | kandydat: " + shadow);
        }
    } catch (RuntimeException failure) {
        divergences.add("kandydat: " + failure.getMessage());
    }
    return result;
}
```

**Po (`ShadowBooking.java`):**

```java
private final Infrastructure infra;
private final LegacyBookingFlow legacy;
private final List<String> divergences = new ArrayList<>();

public ShadowBooking(Infrastructure infra) {
    this.infra = infra;
    this.legacy = new LegacyBookingFlow(infra);
}

public String book(BookingRequest request) {
    int before = infra.log().size();
    String result = legacy.book(request);
    List<String> legacyEffects = infra.log().subList(before, infra.log().size());
    try {
        RecordingEffects recorder = new RecordingEffects();
        String shadow = new NewBookingFlow(recorder).book(request);
        compare("wynik", List.of(result), List.of(shadow));
        compare("efekty", legacyEffects, recorder.recorded());
    } catch (RuntimeException failure) {
        divergences.add("kandydat: " + failure.getMessage());
    }
    return result;
}

private void compare(String what, List<String> legacyValues, List<String> candidateValues) {
    for (int i = 0; i < Math.max(legacyValues.size(), candidateValues.size()); i++) {
        String legacyValue = i < legacyValues.size() ? legacyValues.get(i) : "-";
        String candidateValue = i < candidateValues.size() ? candidateValues.get(i) : "-";
        if (!legacyValue.equals(candidateValue)) {
            divergences.add(what + " legacy: " + legacyValue + " | kandydat: " + candidateValue);
        }
    }
}
```

**Uruchom:** test zielony; `step2RecordsCandidateEffectsInsteadOfExecutingThem` - jeden mail, jedno obciążenie, a raport pokazuje rozbieżność w treści maila (kandydat pisze 50.00 zamiast 54.00).
**Co powiedzieć:** porównanie efektów znalazło błąd, którego porównanie wyniku nie widziało.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m8/s04 1 2`

### Krok 3: Separate Query from Modifier - czysty plan

**Zmiany:**

1. Powstaje nowy plik `BookingPlan.java`: rekord `BookingPlan(String result, List<Effect> effects)` z zapieczętowanym interfejsem `Effect` i rekordami `Charge`, `Save`, `SendMail`; każdy efekt umie się opisać (`describe`) i wykonać na porcie (`applyTo`).
2. Powstaje nowy plik `BookingPlanner.java`: czysta część wyliczeń wydzielona z `NewBookingFlow.book` - metoda `plan(BookingRequest)` liczy kwoty i zwraca plan jako dane; klasa nie ma dostępu do portu efektów (Separate Query from Modifier). Stałe `TICKET_2D` i `ONLINE_FEE` przenoszą się z `NewBookingFlow` do `BookingPlanner`.
3. `NewBookingFlow.book` chudnie: pobiera plan z `BookingPlanner` (nowe pole `planner`), wykonuje `plan.effects()` na porcie `Effects` i zwraca `plan.result()`.
4. W `ShadowBooking` kandydatem jest teraz pole `BookingPlanner candidate`: cień porównuje wynik planu oraz opisy zaplanowanych efektów z efektami legacy. Konstruktor, metody `compare` i `divergences()` bez zmian.
5. Plik `RecordingEffects.java` znika - nagrywarka nie jest już potrzebna.

**Po (`BookingPlan.java`, nowy plik):**

```java
import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Wynik czystego obliczenia - odpowiedź dla klienta i lista efektów DO wykonania.
 * Efekty to dane: można je porównać, zalogować albo wykonać, ale plan sam niczego nie robi.
 */
public record BookingPlan(String result, List<Effect> effects) {
    public sealed interface Effect {
        String describe();

        void applyTo(Effects port);
    }

    public record Charge(String card, Money amount) implements Effect {
        public String describe() {
            return "CHARGE " + card + ": " + amount;
        }

        public void applyTo(Effects port) {
            port.charge(card, amount);
        }
    }

    public record Save(String row) implements Effect {
        public String describe() {
            return "SAVE " + row;
        }

        public void applyTo(Effects port) {
            port.save(row);
        }
    }

    public record SendMail(String to, String text) implements Effect {
        public String describe() {
            return "MAIL " + to + ": " + text;
        }

        public void applyTo(Effects port) {
            port.sendMail(to, text);
        }
    }
}
```

**Po (`BookingPlanner.java`, nowy plik):**

```java
import java.util.List;

import pl.training.workshop.m8.s04_shadowlimits.BookingRequest;
import pl.training.workshop.shared.Money;

/** Czysta część nowej ścieżki - nie ma dostępu do żadnego portu efektów. */
public final class BookingPlanner {
    private static final Money TICKET_2D = Money.of("25.00");
    private static final Money ONLINE_FEE = Money.of("2.00");

    public BookingPlan plan(BookingRequest request) {
        Money tickets = TICKET_2D.times(request.tickets());
        Money total = tickets.plus(ONLINE_FEE.times(request.tickets()));
        return new BookingPlan("OK " + total, List.of(
                new BookingPlan.Charge(request.card(), total),
                new BookingPlan.Save(request.title() + ";" + request.email() + ";"
                        + request.tickets() + ";" + total),
                new BookingPlan.SendMail(request.email(),
                        "Bilety " + request.title() + " x" + request.tickets() + ", zaplacono " + tickets)));
    }
}
```

**Przed (`NewBookingFlow.java`):**

```java
public final class NewBookingFlow {
    private static final Money TICKET_2D = Money.of("25.00");
    private static final Money ONLINE_FEE = Money.of("2.00");

    private final Effects effects;

    public NewBookingFlow(Effects effects) {
        this.effects = effects;
    }

    public String book(BookingRequest request) {
        Money tickets = TICKET_2D.times(request.tickets());
        Money total = tickets.plus(ONLINE_FEE.times(request.tickets()));
        effects.charge(request.card(), total);
        effects.save(request.title() + ";" + request.email() + ";" + request.tickets() + ";" + total);
        effects.sendMail(request.email(),
                "Bilety " + request.title() + " x" + request.tickets() + ", zaplacono " + tickets);
        return "OK " + total;
    }
}
```

**Po (`NewBookingFlow.java`):**

```java
public final class NewBookingFlow {
    private final BookingPlanner planner = new BookingPlanner();
    private final Effects effects;

    public NewBookingFlow(Effects effects) {
        this.effects = effects;
    }

    public String book(BookingRequest request) {
        BookingPlan plan = planner.plan(request);
        plan.effects().forEach(effect -> effect.applyTo(effects));
        return plan.result();
    }
}
```

**Przed (`ShadowBooking.java`):**

```java
private final Infrastructure infra;
private final LegacyBookingFlow legacy;
private final List<String> divergences = new ArrayList<>();
...
try {
    RecordingEffects recorder = new RecordingEffects();
    String shadow = new NewBookingFlow(recorder).book(request);
    compare("wynik", List.of(result), List.of(shadow));
    compare("efekty", legacyEffects, recorder.recorded());
} catch (RuntimeException failure) {
    divergences.add("kandydat: " + failure.getMessage());
}
```

**Po (`ShadowBooking.java`):**

```java
private final Infrastructure infra;
private final LegacyBookingFlow legacy;
private final BookingPlanner candidate = new BookingPlanner();
private final List<String> divergences = new ArrayList<>();
...
try {
    BookingPlan plan = candidate.plan(request);
    compare("wynik", List.of(result), List.of(plan.result()));
    List<String> planned = plan.effects().stream().map(BookingPlan.Effect::describe).toList();
    compare("efekty", legacyEffects, planned);
} catch (RuntimeException failure) {
    divergences.add("kandydat: " + failure.getMessage());
}
```

**Uruchom:** test zielony; `step3ComparesAPurePlanAndNeverTouchesInfrastructure`.
**Co powiedzieć:** typ gwarantuje bezpieczeństwo: `BookingPlanner` nie ma dostępu do portu efektów, więc w cieniu nie da się go użyć "za mocno".
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m8/s04 2 3`

### Rozwiązanie i uzasadnienie

Podwójne wykonanie tylko dla czystych obliczeń. Efekty (płatność, mail, zapis, zdarzenia) w cieniu są danymi do porównania, a nie akcjami.

### Pułapki

- Nagrywarka podpięta tylko w części miejsc - jeden zapomniany efekt i klient dostaje drugi SMS.
- Efekty ukryte w obliczeniu: sekwencja numerów rezerwacji, cache, licznik - też są efektami.
- Zgodność odpowiedzi API to nie dowód zgodności danych i transakcji.

### Pytanie do sali

Jakie efekty uboczne ma wasz "czysty" kod, o których zwykle nie myślicie (logi audytowe, metryki, sekwencje)?

## Scena s05. Boy Scout Rule - mała poprawa i jej nadużycie

**Temat ze slajdów:** 8.2. Zasada harcerza (Boy Scout Rule)
**Pakiet:** `pl.training.workshop.m8.s05_boyscout` · **Test:** `scripts/warsztat.sh test m8/s05`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `TicketPrinter.print` i tak otwieramy dla nowej linii "Sala", a kod ma nazwy `s`, `d`, `x` i ręczne sklejanie listy miejsc. Najpierw pokazujemy antyprzykład "skoro już tu jestem", który po cichu zmienia wydruk, a potem robimy małą poprawę tylko w tej metodzie.

**Zasada:** Boy Scout Rule mówi: dotykany kod zostaw w nieco lepszym stanie - to heurystyka, nie licencja na przebudowę. Poprawa jest mała, lokalna, dotyczy kodu bieżącej zmiany i nie zmienia zachowania; zmiana reguły biznesowej pod etykietą sprzątania to nadużycie.

**Efekt:** Metoda ma czytelne nazwy, `String.join`, `StringBuilder` i `phoneLine`, a test równoważności potwierdza identyczny wydruk. Sortowanie miejsc czy małe litery w e-mailu mogą być dobrymi pomysłami, ale trafiają do osobnego commita jako świadoma zmiana zachowania.

### Co widzimy

`start.TicketPrinter.print` trzeba i tak otworzyć, bo w sprincie dochodzi linia "Sala". Kod ma nazwy `s`, `d`, `x`, konkatenację w pętli i ręczne sklejanie listy miejsc. Kusi, żeby "posprzątać wszystko".

```java
String x = "";
for (int i = 0; i < t.seats().size(); i++) {
    if (i > 0) {
        x = x + ", ";
    }
    x = x + t.seats().get(i);
}
```

### Krok 1: nadużycie - "skoro już tu jestem"

**Zmiany:**

1. Nie rób tego kroku ręcznie - wczytaj gotowy antyprzykład: `scripts/warsztat.sh jump m8/s05 1`.
2. W antyprzykładzie obok dobrych ruchów (nazwy, `StringBuilder`, `String.join`) przemycono trzy zmiany zachowania: miejsca są sortowane, e-mail przechodzi na małe litery, a linia "Tel" znika, gdy telefonu brak; dodatkowo kwotę formatuje `Money` zamiast `String.format` (dochodzą importy `java.math.BigDecimal`, `java.util.List` i `pl.training.workshop.shared.Money`).

**Przed:**

```java
s = s + "Miejsca: " + x + "\n";
s = s + "Klient: " + t.email().trim() + "\n";
if (t.phone() != null) {
    s = s + "Tel: " + t.phone() + "\n";
} else {
    s = s + "Tel: -\n";
}
```

**Po (cała metoda `print` antyprzykładu):**

```java
public String print(Ticket ticket) {
    StringBuilder text = new StringBuilder();
    text.append("Film: ").append(ticket.title()).append('\n');
    text.append("Seans: ").append(ticket.start().toLocalDate()).append(' ')
            .append(ticket.start().toLocalTime()).append('\n');
    List<String> sortedSeats = ticket.seats().stream().sorted().toList();
    text.append("Miejsca: ").append(String.join(", ", sortedSeats)).append('\n');
    text.append("Klient: ").append(ticket.email().trim().toLowerCase(Locale.ROOT)).append('\n');
    if (ticket.phone() != null) {
        text.append("Tel: ").append(ticket.phone()).append('\n');
    }
    text.append("Do zaplaty: ").append(new Money(BigDecimal.valueOf(ticket.total()))).append('\n');
    return text.toString();
}
```

**Uruchom:** `scripts/warsztat.sh test m8/s05` - równoważność czerwona w trzech przypadkach (m.in. `A9, A10` staje się `A10, A9`). `S05SolutionTest.abusiveCleanupChangesBehaviourInThreeCases` dokumentuje, które.
**Co powiedzieć:** każda z tych zmian może być dobrym pomysłem, ale to decyzje biznesowe, nie sprzątanie. Cofamy: `scripts/warsztat.sh reset m8/s05`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m8/s05 0 1`

### Krok 2: poprawna, mała poprawa

**Zmiany:**

1. Zacznij od stanu wyjściowego (`scripts/warsztat.sh reset m8/s05`) - krok 2 wychodzi ze `start`, nie z antyprzykładu.
2. Zmień nazwę parametru `t` na `ticket`; pomocnicze `s`, `d`, `x` znikają przy przebudowie (Rename).
3. Ręczną pętlę sklejającą miejsca zastąp `String.join(", ", ticket.seats())`.
4. Konkatenację w zmiennej `s` zastąp jednym łańcuchem wywołań `StringBuilder.append(...)`.
5. Warunek na telefon wydziel do metody `phoneLine(ticket)` zwracającej "Tel: ..." albo "Tel: -" (Extract Method).

**Przed:**

```java
public String print(Ticket t) {
    String s = "";
    s = s + "Film: " + t.title() + "\n";
    String d = t.start().toLocalDate() + " " + t.start().toLocalTime();
    s = s + "Seans: " + d + "\n";
    String x = "";
    for (int i = 0; i < t.seats().size(); i++) {
        if (i > 0) {
            x = x + ", ";
        }
        x = x + t.seats().get(i);
    }
    s = s + "Miejsca: " + x + "\n";
    s = s + "Klient: " + t.email().trim() + "\n";
    if (t.phone() != null) {
        s = s + "Tel: " + t.phone() + "\n";
    } else {
        s = s + "Tel: -\n";
    }
    s = s + "Do zaplaty: " + String.format(Locale.ROOT, "%.2f", t.total()) + "\n";
    return s;
}
```

**Po (cała metoda `print` i nowa metoda; importy bez zmian):**

```java
public String print(Ticket ticket) {
    return new StringBuilder()
            .append("Film: ").append(ticket.title()).append('\n')
            .append("Seans: ").append(ticket.start().toLocalDate()).append(' ')
            .append(ticket.start().toLocalTime()).append('\n')
            .append("Miejsca: ").append(String.join(", ", ticket.seats())).append('\n')
            .append("Klient: ").append(ticket.email().trim()).append('\n')
            .append(phoneLine(ticket)).append('\n')
            .append("Do zaplaty: ").append(String.format(Locale.ROOT, "%.2f", ticket.total()))
            .append('\n')
            .toString();
}

private static String phoneLine(Ticket ticket) {
    return "Tel: " + (ticket.phone() != null ? ticket.phone() : "-");
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** tylko dotykana metoda, bez zmiany kontraktu, diff do przejrzenia w minutę. Nowa linia "Sala" to osobny commit (patrz s06).
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m8/s05 0 2`

### Rozwiązanie i uzasadnienie

Boy Scout Rule to heurystyka: mała, lokalna, weryfikowalna poprawa w kodzie bieżącej zmiany. Test różnicowy (start kontra krok) jest bezstronnym arbitrem, czy "sprzątanie" nie zmieniło zachowania.

### Pułapki

- Zmiana zachowania pod etykietą refaktoryzacji.
- Masowe formatowanie całego pliku razem z poprawką - recenzent nie znajdzie zmiany merytorycznej.
- "Sprzątanie" cudzego modułu bez uzgodnienia.

### Pytanie do sali

Posortowane miejsca są czytelniejsze. Jak wprowadzić tę zmianę uczciwie?

## Scena s06. Seria małych zmian gotowych do przeglądu

**Temat ze slajdów:** 8.3. Małe zestawy zmian: jedna intencja
**Pakiet:** `pl.training.workshop.m8.s06_reviewableseries` · **Test:** `scripts/warsztat.sh test m8/s06`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `PriceList.price` ma dostać "Tani wtorek" (NORMAL -20% we wtorek), a zniżki są wplecione w jedną metodę i nie widzą daty. Zamiast jednego commita "porządki + tani wtorek" robimy serię: Extract Method, Change Signature, a dopiero potem nowa reguła.

**Zasada:** Dobry zestaw zmian ma jedną intencję, własny dowód i zielony build po integracji. Refaktoryzację oddziela się od zmiany funkcjonalnej, formatowanie od logiki, a diff automatyczny od ręcznego - najpierw ułatw zmianę, potem zrób łatwą zmianę.

**Efekt:** Dwa pierwsze commity dowodzi test równoważności, a trzeci świadomie zmienia zachowanie: test różnicowy pokazuje, że zmieniło się dokładnie 12 przypadków, wszystkie NORMAL we wtorek. Kosztem jest więcej commitów, ale recenzent sprawdza w każdym tylko jedną rzecz.

### Co widzimy

`start.PriceList.price` ma dostać promocję "Tani wtorek": bilet NORMAL -20% ceny bazowej we wtorek. Zniżki są wplecione w jedną metodę i zależą tylko od typu biletu, a nowa reguła potrzebuje daty. Pokusa: jeden commit "porządki + tani wtorek".

```java
BigDecimal d;
if (q.type().equals("STUDENT")) {
    d = p.multiply(new BigDecimal("0.25"));
} else if ...
```

### Krok 1: commit 1 - refaktoryzacja (Extract Method)

**Zmiany:**

1. Wybór ceny bazowej wydziel do metody `basePrice(String format)` (Extract Method).
2. Wybór zniżki wydziel do metody `discountPercent(String type)`, która zwraca procent zamiast kwoty (Extract Method).
3. Kwoty przejdź z `BigDecimal` na `Money`: `base.minus(base.percent(...))`, `Money.of("5.00")`, `Money.of("10.00")`; przy okazji zmień nazwę parametru `q` na `query` (Rename). Znika import `java.math.BigDecimal`.

**Przed (cała metoda `price`):**

```java
public Money price(TicketQuery q) {
    BigDecimal p;
    if (q.format().equals("IMAX")) {
        p = new BigDecimal("40.00");
    } else if (q.format().equals("3D")) {
        p = new BigDecimal("32.00");
    } else {
        p = new BigDecimal("25.00");
    }
    BigDecimal d;
    if (q.type().equals("STUDENT")) {
        d = p.multiply(new BigDecimal("0.25"));
    } else if (q.type().equals("SENIOR")) {
        d = p.multiply(new BigDecimal("0.30"));
    } else if (q.type().equals("CHILD")) {
        d = p.multiply(new BigDecimal("0.40"));
    } else {
        d = BigDecimal.ZERO;
    }
    p = p.subtract(d);
    if (q.start().getHour() < 12) {
        p = p.subtract(new BigDecimal("5.00"));
    }
    if (q.row() >= 10) {
        p = p.add(new BigDecimal("10.00"));
    }
    return new Money(p);
}
```

**Po (cała treść klasy):**

```java
public Money price(TicketQuery query) {
    Money base = basePrice(query.format());
    Money price = base.minus(base.percent(discountPercent(query.type())));
    if (query.start().getHour() < 12) {
        price = price.minus(Money.of("5.00"));
    }
    if (query.row() >= 10) {
        price = price.plus(Money.of("10.00"));
    }
    return price;
}

private static Money basePrice(String format) {
    return switch (format) {
        case "IMAX" -> Money.of("40.00");
        case "3D" -> Money.of("32.00");
        default -> Money.of("25.00");
    };
}

private static int discountPercent(String type) {
    return switch (type) {
        case "STUDENT" -> 25;
        case "SENIOR" -> 30;
        case "CHILD" -> 40;
        default -> 0;
    };
}
```

**Uruchom:** test zielony - równoważność na przypadkach, w tym wtorkowych.
**Co powiedzieć:** opis commita: "refaktoryzacja, bez zmiany zachowania, dowód: S06EquivalenceTest". Recenzent sprawdza tylko mechanikę.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m8/s06 0 1`

### Krok 2: commit 2 - refaktoryzacja przygotowawcza (Change Signature)

**Zmiany:**

1. Zmień sygnaturę `discountPercent`: zamiast `String type` metoda przyjmuje całe `TicketQuery query`, bo następna reguła potrzebuje daty (Change Signature).
2. W ciele metody dopasowuj `switch (query.type())`; wywołanie w `price` podaje `query` zamiast `query.type()`.

**Przed:**

```java
Money price = base.minus(base.percent(discountPercent(query.type())));
...
private static int discountPercent(String type) {
    return switch (type) {
        case "STUDENT" -> 25;
        case "SENIOR" -> 30;
        case "CHILD" -> 40;
        default -> 0;
    };
}
```

**Po:**

```java
Money price = base.minus(base.percent(discountPercent(query)));
...
private static int discountPercent(TicketQuery query) {
    return switch (query.type()) {
        case "STUDENT" -> 25;
        case "SENIOR" -> 30;
        case "CHILD" -> 40;
        default -> 0;
    };
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** "make the change easy, then make the easy change". Ten commit nadal nie zmienia zachowania.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m8/s06 1 2`

### Krok 3: commit 3 - zmiana zachowania

**Zmiany:**

1. Dodaj stałą `CHEAP_TUESDAY_PERCENT = 20` i metodę pomocniczą `isCheapTuesday(query)` sprawdzającą `DayOfWeek.TUESDAY` (dochodzi import `java.time.DayOfWeek`).
2. W gałęzi `default` metody `discountPercent` zwracaj `isCheapTuesday(query) ? CHEAP_TUESDAY_PERCENT : 0`.

**Przed:**

```java
private static int discountPercent(TicketQuery query) {
    return switch (query.type()) {
        case "STUDENT" -> 25;
        case "SENIOR" -> 30;
        case "CHILD" -> 40;
        default -> 0;
    };
}
```

**Po (stała, `discountPercent` i nowa metoda; `price` i `basePrice` bez zmian):**

```java
private static final int CHEAP_TUESDAY_PERCENT = 20;

private static int discountPercent(TicketQuery query) {
    return switch (query.type()) {
        case "STUDENT" -> 25;
        case "SENIOR" -> 30;
        case "CHILD" -> 40;
        default -> isCheapTuesday(query) ? CHEAP_TUESDAY_PERCENT : 0;
    };
}

private static boolean isCheapTuesday(TicketQuery query) {
    return query.start().getDayOfWeek() == DayOfWeek.TUESDAY;
}
```

**Uruchom:** test zielony; `S06SolutionTest.cheapTuesdayGivesNormalTicketTwentyPercentOff` (2D wtorek 20.00) i `behaviourChangeIsLimitedToNormalTicketsOnTuesday` - na siatce 336 przypadków zmieniło się dokładnie 12, wszystkie NORMAL we wtorek.
**Co powiedzieć:** diff to kilka linii. Test różnicowy commitu 2 kontra 3 mówi recenzentowi dokładnie, gdzie zmieniło się zachowanie.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m8/s06 2 3`

### Rozwiązanie i uzasadnienie

Trzy zestawy zmian, każdy z jedną intencją i zielonym buildem. Refaktoryzacje dowodzi test równoważności, zmianę zachowania - test nowej reguły i test różnicowy ograniczający jej zasięg.

### Pułapki

- Łączenie refaktoryzacji ze zmianą zachowania: recenzent nie odróżni ruchu mechanicznego od nowej reguły.
- Łączenie formatowania z logiką, diffu automatycznego z ręcznym.
- Commit przygotowawczy, który "przy okazji" poprawia regułę.

### Pytanie do sali

Jak opisalibyście commit 3 według pięciu pytań (dlaczego, co i czego nie, kontrakt, dowody, wdrożenie i wycofanie)?

## Scena s07. ADR i wykonywalny model decyzji

**Temat ze slajdów:** 8.4. Zapis decyzji (ADR) i dokumentacja, która nie kłamie
**Pakiet:** `pl.training.workshop.m8.s07_adr` · **Test:** `scripts/warsztat.sh test m8/s07`
**Czas:** ~10 min

### W skrócie

**Co robimy:** ADR-0007 mówi, że cennik nie zależy od `notification` i nie używa `double`, a cennik w `start` sam wysyła mail o rabacie grupowym i liczy w `double`. Cennik zaczyna zwracać `Quote` z informacją o rabacie, mail wysyła `BookingService`, a kwoty przechodzą na `Money`.

**Zasada:** ADR zapisuje decyzję o trwałym wpływie: kontekst, opcje, decyzję i konsekwencje - to dokument historyczny, którego się nie edytuje, tylko zastępuje nowym. Regułę z ADR warto uczynić wykonywalną, żeby build pilnował jej na co dzień. Nie pisze się ADR dla każdego Rename.

**Efekt:** `ArchitectureRules` zwraca pustą listę naruszeń, a maile i odpowiedzi są takie same jak przed zmianą. Reguła tekstowa ma swoje granice (pełna nazwa klasy bez importu albo refleksja ją ominą) i ADR opisuje to w konsekwencjach.

### Co widzimy

Obok kodu sceny leży `ADR-0007-cennik-jako-czysty-modul.md` (status: Zaakceptowana) z dwiema regułami: **R1** pakiet `pricing` nie zależy od `notification`, **R2** `pricing` nie używa `double`. `ArchitectureRules` to wykonywalny model tych reguł. W `start` cennik sam wysyła mail o rabacie grupowym i liczy w `double`:

```java
import pl.training.workshop.m8.s07_adr.start.notification.GroupMailer;
...
public double total(String organizer, int tickets, double unitPrice) {
    ...
    mailer.groupDiscountGranted(organizer, tickets);
```

### Krok 1: spełnienie R1 - wynik zamiast efektu

**Zmiany:**

1. W pakiecie `pricing` dodaj rekord `Quote(double total, boolean groupDiscount)` - wynik cennika niesie informację o rabacie zamiast efektu ubocznego.
2. Zmień sygnaturę `TicketPricing.total`: usuń parametr `organizer`, metoda zwraca `Quote` zamiast `double` (Change Signature).
3. Usuń z `TicketPricing` pole `mailer`, konstruktor i wywołanie `mailer.groupDiscountGranted(...)` - razem z importem pakietu `notification`.
4. W `BookingService` odbierz `Quote` i wyślij mail tam, gdy `quote.groupDiscount()` jest prawdą; pole `pricing` tworzone jest teraz przez `new TicketPricing()` bez argumentu, dochodzi import `pricing.Quote`.

**Po (`pricing/Quote.java`, nowy plik):**

```java
/** Wynik cennika niesie informację o rabacie - zamiast efektu ubocznego mamy daną. */
public record Quote(double total, boolean groupDiscount) {
}
```

**Przed (`pricing/TicketPricing.java`):**

```java
import pl.training.workshop.m8.s07_adr.start.notification.GroupMailer;

public final class TicketPricing {
    private final GroupMailer mailer;

    public TicketPricing(GroupMailer mailer) {
        this.mailer = mailer;
    }

    public double total(String organizer, int tickets, double unitPrice) {
        double sum = unitPrice * tickets;
        if (tickets >= 10) {
            sum = sum - sum * 0.10;
            mailer.groupDiscountGranted(organizer, tickets);
        }
        return Math.round(sum * 100) / 100.0;
    }
}
```

**Po (`pricing/TicketPricing.java`):**

```java
public final class TicketPricing {
    public Quote total(int tickets, double unitPrice) {
        double sum = unitPrice * tickets;
        boolean groupDiscount = tickets >= 10;
        if (groupDiscount) {
            sum = sum - sum * 0.10;
        }
        return new Quote(Math.round(sum * 100) / 100.0, groupDiscount);
    }
}
```

**Przed (`BookingService.java`, pola i metoda `book`):**

```java
private final GroupMailer mailer = new GroupMailer();
private final TicketPricing pricing = new TicketPricing(mailer);

public String book(String organizer, int tickets, String format) {
    double unitPrice = switch (format) {
        case "IMAX" -> 40.00;
        case "3D" -> 32.00;
        default -> 25.00;
    };
    double total = pricing.total(organizer, tickets, unitPrice);
    return "DO ZAPLATY " + String.format(Locale.ROOT, "%.2f", total);
}
```

**Po (`BookingService.java`, pola i metoda `book`; `sentMails` bez zmian):**

```java
private final GroupMailer mailer = new GroupMailer();
private final TicketPricing pricing = new TicketPricing();

public String book(String organizer, int tickets, String format) {
    double unitPrice = switch (format) {
        case "IMAX" -> 40.00;
        case "3D" -> 32.00;
        default -> 25.00;
    };
    Quote quote = pricing.total(tickets, unitPrice);
    if (quote.groupDiscount()) {
        mailer.groupDiscountGranted(organizer, tickets);
    }
    return "DO ZAPLATY " + String.format(Locale.ROOT, "%.2f", quote.total());
}
```

**Uruchom:** test zielony; `step1RemovesDependencyOnNotification` - zostało tylko naruszenie `ADR-0007/R2`.
**Co powiedzieć:** naruszenie w teście prowadzi wprost do identyfikatora decyzji i jej uzasadnienia.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m8/s07 0 1`

### Krok 2: spełnienie R2 - Money

**Zmiany:**

1. W `Quote` i `TicketPricing` zamień typ kwot `double` na `Money` (import `pl.training.workshop.shared.Money`); arytmetyka przechodzi na `times`, `minus` i `percent`.
2. Próg i procent rabatu grupowego zapisz jako stałe `GROUP_SIZE` i `GROUP_DISCOUNT_PERCENT`.
3. W `BookingService` podawaj cenę jednostkową jako `Money.of("25.00")` itd. i wypisuj `quote.total()` bez `String.format`; dochodzi import `Money`, znika import `java.util.Locale`.

**Po (`pricing/Quote.java`, cały plik):**

```java
import pl.training.workshop.shared.Money;

public record Quote(Money total, boolean groupDiscount) {
}
```

**Przed (`pricing/TicketPricing.java`):**

```java
public Quote total(int tickets, double unitPrice) {
    double sum = unitPrice * tickets;
    boolean groupDiscount = tickets >= 10;
    if (groupDiscount) {
        sum = sum - sum * 0.10;
    }
    return new Quote(Math.round(sum * 100) / 100.0, groupDiscount);
}
```

**Po (`pricing/TicketPricing.java`):**

```java
import pl.training.workshop.shared.Money;

public final class TicketPricing {
    private static final int GROUP_SIZE = 10;
    private static final int GROUP_DISCOUNT_PERCENT = 10;

    public Quote total(int tickets, Money unitPrice) {
        Money sum = unitPrice.times(tickets);
        boolean groupDiscount = tickets >= GROUP_SIZE;
        if (groupDiscount) {
            sum = sum.minus(sum.percent(GROUP_DISCOUNT_PERCENT));
        }
        return new Quote(sum, groupDiscount);
    }
}
```

**Przed (`BookingService.java`, metoda `book`):**

```java
public String book(String organizer, int tickets, String format) {
    double unitPrice = switch (format) {
        case "IMAX" -> 40.00;
        case "3D" -> 32.00;
        default -> 25.00;
    };
    Quote quote = pricing.total(tickets, unitPrice);
    if (quote.groupDiscount()) {
        mailer.groupDiscountGranted(organizer, tickets);
    }
    return "DO ZAPLATY " + String.format(Locale.ROOT, "%.2f", quote.total());
}
```

**Po (`BookingService.java`, metoda `book`; pola i `sentMails` bez zmian):**

```java
public String book(String organizer, int tickets, String format) {
    Money unitPrice = switch (format) {
        case "IMAX" -> Money.of("40.00");
        case "3D" -> Money.of("32.00");
        default -> Money.of("25.00");
    };
    Quote quote = pricing.total(tickets, unitPrice);
    if (quote.groupDiscount()) {
        mailer.groupDiscountGranted(organizer, tickets);
    }
    return "DO ZAPLATY " + quote.total();
}
```

**Uruchom:** test zielony; `step2CompliesWithTheDecision` - pusta lista naruszeń.
**Co powiedzieć:** moduł jest zgodny z decyzją, a test pilnuje, żeby tak zostało.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m8/s07 1 2`

### Rozwiązanie i uzasadnienie

ADR opisuje kontekst, opcje i konsekwencje (historia), a `ArchitectureRules` sprawdza regułę w każdym buildzie. `adrDocumentsEveryExecutableRule` pilnuje, żeby każda reguła w kodzie miała opis w ADR.

### Pułapki

- ADR dla każdego Rename - dokumentuje się decyzje o trwałym wpływie.
- Edycja zaakceptowanego ADR zamiast nowego zapisu, który go zastępuje.
- Reguła tekstowa ma granice: pełna nazwa klasy bez importu albo refleksja ją ominą (opisane w "Konsekwencjach").

### Pytanie do sali

Co zrobić, gdy zespół chce złamać R2 dla jednego przypadku (np. statystyk)? Wyjątek w teście czy nowy ADR?

## Scena s08. Bramka kompilatora -Xlint:all -Werror

**Temat ze slajdów:** 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka
**Pakiet:** `pl.training.workshop.m8.s08_compilergate` · **Test:** `scripts/warsztat.sh test m8/s08`
**Czas:** ~10 min

### W skrócie

**Co robimy:** Kod `start` nie przechodzi bramki `--release 25 -Xlint:all -Werror`: surowe typy w `SeatMap`, przestarzałe `PriceTable.basePrice(int)` i celowy przelot w `switch`. Usuwamy ostrzeżenia po jednej kategorii na krok: typy generyczne, nowe przeciążenie, switch expression.

**Zasada:** Bramka kompilatora traktuje ostrzeżenia `-Xlint` jak błędy i zwraca strukturalną diagnostykę, więc test może wymagać zera ostrzeżeń albo braku nowych. W dużym legacy nie włącza się jej nagle: najpierw stan bazowy, potem "brak nowych naruszeń" i stopniowa redukcja, a tłumienie tylko wąskie i uzasadnione.

**Efekt:** Bramka przechodzi z zerem ostrzeżeń, a raport działa tak samo, z intencją "IMAX ma też Dolby" zapisaną wprost w `switch`. Przestarzała metoda zostaje w `PriceTable`, dopóki ktoś może ją wołać spoza repozytorium.

### Co widzimy

`CompilerGate` kompiluje wszystkie pliki wariantu przez `javax.tools` z `--release 25 -Xlint:all -Werror` i zwraca strukturalną diagnostykę (kategoria, plik, linia). Kod `start` nie przechodzi: `SeatMap` na surowych typach (rawtypes, unchecked), `OccupancyReport` woła przestarzałe `PriceTable.basePrice(int)` (deprecation) i celowo przelatuje z IMAX do 3D w `switch` (fallthrough).

```java
private final Map seatsByRow = new TreeMap();
...
case 3:
    features = features + "duzy ekran, ";
case 2:
    features = features + "dzwiek Dolby";
    break;
```

### Krok 1: typy generyczne

**Zmiany:**

1. W polu `seatsByRow` dodaj parametry typowe: `Map<Integer, List<String>>` i `new TreeMap<>()`.
2. W `take` zastąp parę `get`/`put` z rzutowaniem jednym wywołaniem `computeIfAbsent(row, r -> new ArrayList<>()).add(seat)`.
3. W `takenPerRow` usuń rzutowania - iteracja `seatsByRow.forEach((row, seats) -> result.put(row, seats.size()))`.

**Przed:**

```java
private final Map seatsByRow = new TreeMap();

public void take(String seat) {
    Integer row = Integer.valueOf(seat.substring(1));
    List seats = (List) seatsByRow.get(row);
    if (seats == null) {
        seats = new ArrayList();
        seatsByRow.put(row, seats);
    }
    seats.add(seat);
}

public Map<Integer, Integer> takenPerRow() {
    Map<Integer, Integer> result = new TreeMap<>();
    for (Object row : seatsByRow.keySet()) {
        result.put((Integer) row, ((List) seatsByRow.get(row)).size());
    }
    return result;
}
```

**Po:**

```java
private final Map<Integer, List<String>> seatsByRow = new TreeMap<>();

public void take(String seat) {
    Integer row = Integer.valueOf(seat.substring(1));
    seatsByRow.computeIfAbsent(row, r -> new ArrayList<>()).add(seat);
}

public Map<Integer, Integer> takenPerRow() {
    Map<Integer, Integer> result = new TreeMap<>();
    seatsByRow.forEach((row, seats) -> result.put(row, seats.size()));
    return result;
}
```

**Uruchom:** `scripts/warsztat.sh test m8/s08` - zostają kategorie `deprecation`, `fallthrough`.
**Co powiedzieć:** jedna kategoria ostrzeżeń na krok - łatwy przegląd, łatwe wycofanie.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m8/s08 0 1`

### Krok 2: nowe API zamiast przestarzałego

**Zmiany:**

1. W `OccupancyReport.describe` w instrukcji `return` zamień argument `PriceTable.basePrice(format)` na istniejącą już zmienną `name` - wywołanie trafia do nowego przeciążenia `basePrice(String)`.
2. `PriceTable` zostaje bez zmian: przestarzałe `basePrice(int)` dalej istnieje, bo mogą je wołać klienci spoza repozytorium.

**Przed:**

```java
String name = format == 3 ? "IMAX" : format == 2 ? "3D" : "2D";
return name + " [" + features + "], cena " + PriceTable.basePrice(format)
        + " zl, zajete: " + map.takenPerRow();
```

**Po:**

```java
return name + " [" + features + "], cena " + PriceTable.basePrice(name)
        + " zl, zajete: " + map.takenPerRow();
```

**Uruchom:** test zielony; zostaje tylko `[fallthrough] OccupancyReport.java:13`.
**Co powiedzieć:** przestarzałą metodę usuniemy dopiero, gdy nikt jej nie woła - także poza repozytorium.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m8/s08 1 2`

### Krok 3: switch expression

**Zmiany:**

1. Zamień instrukcję `switch` z przelotem na wyrażenie `switch` z gałęziami strzałkowymi, przypisane do `features`; puste `features = ""` i `break` znikają.
2. Przelot zapisz wprost: gałąź `case 3 -> "duzy ekran, dzwiek Dolby"` zawiera pełny tekst dla IMAX.

**Przed:**

```java
String features = "";
switch (format) {
    case 3:
        features = features + "duzy ekran, ";
    case 2:
        features = features + "dzwiek Dolby";
        break;
    default:
        features = "standard";
}
```

**Po:**

```java
String features = switch (format) {
    case 3 -> "duzy ekran, dzwiek Dolby";
    case 2 -> "dzwiek Dolby";
    default -> "standard";
};
```

**Uruchom:** test zielony; `step3PassesTheGate` - zero ostrzeżeń, `-Werror` przechodzi.
**Co powiedzieć:** intencja "IMAX ma też Dolby" jest teraz w kodzie, a nie w kolejności `case`.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m8/s08 2 3`

### Rozwiązanie i uzasadnienie

Bramka zwraca strukturalne wyniki, więc test może wymagać "zero ostrzeżeń" albo "nie więcej niż stan bazowy". Ciekawostka z implementacji: z `-Werror` javac przerywa po fazie z pierwszym ostrzeżeniem (fallthrough z analizy przepływu by się nie pokazał), więc pełną listę zbieramy drugim przebiegiem bez `-Werror`.

### Pułapki

- Nagłe włączenie `-Werror` w dużym legacy blokuje zespół - najpierw stan bazowy i "brak nowych naruszeń".
- `@SuppressWarnings("all")` na klasie zamiast wąskiego wyłączenia z uzasadnieniem.
- `--release 25` nie kontroluje, którym JDK uruchamiany jest Maven w CI.

### Pytanie do sali

Jak wprowadzić tę bramkę w projekcie z 3000 ostrzeżeń, nie blokując nikogo od jutra?

## Scena s09. Codemod na Compiler Tree API

**Temat ze slajdów:** 8.5. Każde narzędzie dowodzi czegoś innego
**Pakiet:** `pl.training.workshop.m8.s09_codemod` · **Test:** `scripts/warsztat.sh test m8/s09`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `BookCallCodemod` migruje wywołania przestarzałego `book(..., boolean, boolean)` wyrażeniem regularnym, które trafia w komentarz i w `HotelService`, a gubi wywołanie rozbite na trzy linie. Zastępujemy regex wyszukiwaniem po AST, przepisujemy argumenty według pozycji z drzewa, a na końcu dopasowujemy wywołania po typach.

**Zasada:** Codemod (receptura automatyczna) to powtarzalna transformacja wielu miejsc naraz; oparty na składni i typach jest bezpieczniejszy od regexa, ale automatyzacja zwiększa też zasięg błędu receptury. Recepturę sprawdzają testy `before`/`after`, kompilacja wyniku i test idempotencji.

**Efekt:** Codemod migruje tylko wywołania rozwiązane do przestarzałej `cinema.BookingService.book`, wynik kompiluje się bez ostrzeżeń, a drugie uruchomienie niczego nie zmienia. Kosztem jest sporo kodu narzędziowego, więc przy kilku miejscach szybsze bywa Change Signature w IDE.

### Co widzimy

`SampleProject` zawiera API kina z przestarzałym `book(..., boolean web, boolean ownGlasses)` i nowym `book(..., Channel, Glasses)`, łudząco podobne `HotelService.book(..., boolean, boolean)` oraz klienta `TicketDesk` z trzema wywołaniami: w jednej linii (11), rozbite na trzy linie (16-18) i hotelowe (22), plus komentarz ze starym przykładem (15). `start.BookCallCodemod` to "grep i zamień":

```java
private static final Pattern OLD_CALL =
        Pattern.compile("\\bbook\\(.*,\\s*(true|false)\\s*,\\s*\\w+\\s*\\)");
```

Test pokazuje: regex znajduje linie 11, 15, 22 - trafia w komentarz i hotel, a gubi wywołanie wielolinijkowe.

### Krok 1: wyszukiwanie przez AST

**Zmiany:**

1. Metoda `findLines` przestaje dzielić tekst na linie. Zamiast tego parsuje źródło kompilatorem (`JavacTask.parse()`) i przechodzi drzewo składni klasą `TreeScanner`, która odwiedza każde wywołanie metody.
2. Warunek z wyrażenia regularnego zastępuje metoda `looksLikeOldBook`: wywołanie na obiekcie, nazwa `book`, dokładnie sześć argumentów.
3. Numer linii bierze się z pozycji węzła w drzewie (`SourcePositions` i `LineMap`), więc wywołanie rozbite na kilka linii ma jeden numer - linię, w której się zaczyna.
4. Metody `task` i `parse` ukrywają przygotowanie kompilatora i pliku w pamięci. Metoda `rewrite` na razie się nie zmienia i nadal podmienia tekst.

**Przed (`BookCallCodemod.java`):**

```java
private static final Pattern OLD_CALL =
        Pattern.compile("\\bbook\\(.*,\\s*(true|false)\\s*,\\s*\\w+\\s*\\)");

public List<Integer> findLines(String source) {
    List<Integer> lines = new ArrayList<>();
    String[] text = source.split("\n", -1);
    for (int i = 0; i < text.length; i++) {
        if (OLD_CALL.matcher(text[i]).find()) {
            lines.add(i + 1);
        }
    }
    return lines;
}
```

**Po (`BookCallCodemod.java`):**

```java
public List<Integer> findLines(String source) {
    JavacTask task = task(source);
    CompilationUnitTree unit = parse(task);
    SourcePositions positions = Trees.instance(task).getSourcePositions();
    List<Integer> lines = new ArrayList<>();
    new TreeScanner<Void, Void>() {
        @Override
        public Void visitMethodInvocation(MethodInvocationTree call, Void unused) {
            if (looksLikeOldBook(call)) {
                long start = positions.getStartPosition(unit, call);
                lines.add((int) unit.getLineMap().getLineNumber(start));
            }
            return super.visitMethodInvocation(call, unused);
        }
    }.scan(unit, null);
    return lines;
}

/** Składnia: metoda o nazwie book z sześcioma argumentami. Typu odbiorcy nie znamy. */
private static boolean looksLikeOldBook(MethodInvocationTree call) {
    return call.getMethodSelect() instanceof MemberSelectTree select
            && select.getIdentifier().contentEquals("book")
            && call.getArguments().size() == 6;
}

private static JavacTask task(String source) {
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    URI uri = URI.create("string:///Source.java");
    JavaFileObject file = new SimpleJavaFileObject(uri, JavaFileObject.Kind.SOURCE) {
        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return source;
        }
    };
    return (JavacTask) compiler.getTask(null, null, diagnostic -> { }, List.of("-proc:none"),
            null, List.of(file));
}

private static CompilationUnitTree parse(JavacTask task) {
    try {
        return task.parse().iterator().next();
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
}
```

(konstruktor i metoda `rewrite` bez zmian)

**Uruchom:** test zielony; `step1AstSearchFindsRealCallsIncludingMultilineOne` - linie 11, 16, 22.
**Co powiedzieć:** parser widzi wywołania metod, a nie tekst. Linia 22 to jednak nadal hotel, bo sama składnia nie mówi, jakiego typu jest obiekt, na którym wołamy `book`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m8/s09 0 1`

### Krok 2: przepisanie według pozycji z AST

**Zmiany:**

1. Wyszukiwanie wywołań przenosimy do metody `parse`, która zwraca rekord `Parsed` z drzewem, pozycjami i listą wywołań. Korzystają z niej `findLines` i `rewrite`.
2. `rewrite` nie podmienia już tekstu wzorcem. Dla każdego znalezionego wywołania tworzy dwie edycje (`Edit`), które obejmują dokładnie piąty i szósty argument.
3. Metoda `replace` zamienia literał `true` albo `false` na stałą wyliczenia, a każde inne wyrażenie na operator warunkowy, na przykład `own ? Glasses.OWN : Glasses.RENTED`.
4. Metoda `imports` dopisuje brakujące importy `Channel` i `Glasses` za ostatnim importem. Edycje stosujemy od końca pliku, żeby wcześniejsze pozycje pozostały poprawne.

**Przed (`BookCallCodemod.java`):**

```java
public List<Integer> findLines(String source) {
    JavacTask task = task(source);
    CompilationUnitTree unit = parse(task);
    SourcePositions positions = Trees.instance(task).getSourcePositions();
    List<Integer> lines = new ArrayList<>();
    new TreeScanner<Void, Void>() {
        @Override
        public Void visitMethodInvocation(MethodInvocationTree call, Void unused) {
            if (looksLikeOldBook(call)) {
                long start = positions.getStartPosition(unit, call);
                lines.add((int) unit.getLineMap().getLineNumber(start));
            }
            return super.visitMethodInvocation(call, unused);
        }
    }.scan(unit, null);
    return lines;
}

public String rewrite(String source) {
    return source
            .replace(", true, true)", ", Channel.WEB, Glasses.OWN)")
            .replace(", true, false)", ", Channel.WEB, Glasses.RENTED)")
            .replace(", false, true)", ", Channel.BOX_OFFICE, Glasses.OWN)")
            .replace(", false, false)", ", Channel.BOX_OFFICE, Glasses.RENTED)")
            .replace("import cinema.BookingService;",
                    "import cinema.BookingService;\nimport cinema.Channel;\nimport cinema.Glasses;");
}

private static JavacTask task(String source) {
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    URI uri = URI.create("string:///Source.java");
    JavaFileObject file = new SimpleJavaFileObject(uri, JavaFileObject.Kind.SOURCE) {
        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return source;
        }
    };
    return (JavacTask) compiler.getTask(null, null, diagnostic -> { }, List.of("-proc:none"),
            null, List.of(file));
}

private static CompilationUnitTree parse(JavacTask task) {
    try {
        return task.parse().iterator().next();
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
}
```

**Po (`BookCallCodemod.java` - typy pomocnicze):**

```java
private record Edit(int start, int end, String text) {
}

private record Parsed(CompilationUnitTree unit, SourcePositions positions,
        List<MethodInvocationTree> calls) {
}
```

**Po (`BookCallCodemod.java` - metody publiczne):**

```java
public List<Integer> findLines(String source) {
    Parsed parsed = parse(source);
    return parsed.calls().stream()
            .map(call -> (int) parsed.unit().getLineMap()
                    .getLineNumber(parsed.positions().getStartPosition(parsed.unit(), call)))
            .toList();
}

public String rewrite(String source) {
    Parsed parsed = parse(source);
    List<Edit> edits = new ArrayList<>();
    for (MethodInvocationTree call : parsed.calls()) {
        List<? extends ExpressionTree> args = call.getArguments();
        edits.add(replace(parsed, source, args.get(4), "Channel.WEB", "Channel.BOX_OFFICE"));
        edits.add(replace(parsed, source, args.get(5), "Glasses.OWN", "Glasses.RENTED"));
    }
    if (edits.isEmpty()) {
        return source;
    }
    edits.add(imports(parsed, source));
    StringBuilder result = new StringBuilder(source);
    edits.stream().sorted(Comparator.comparingInt(Edit::start).reversed())
            .forEach(edit -> result.replace(edit.start(), edit.end(), edit.text()));
    return result.toString();
}
```

**Po (`BookCallCodemod.java` - przepisanie argumentów i importów):**

```java
private static Edit replace(Parsed parsed, String source, ExpressionTree arg,
        String ifTrue, String ifFalse) {
    int start = (int) parsed.positions().getStartPosition(parsed.unit(), arg);
    int end = (int) parsed.positions().getEndPosition(parsed.unit(), arg);
    if (arg instanceof LiteralTree literal && literal.getValue() instanceof Boolean value) {
        return new Edit(start, end, value ? ifTrue : ifFalse);
    }
    String text = source.substring(start, end);
    boolean simple = arg instanceof IdentifierTree || arg instanceof MemberSelectTree
            || arg instanceof MethodInvocationTree;
    return new Edit(start, end, (simple ? text : "(" + text + ")") + " ? " + ifTrue + " : " + ifFalse);
}

private static Edit imports(Parsed parsed, String source) {
    StringBuilder missing = new StringBuilder();
    for (String type : List.of("cinema.Channel", "cinema.Glasses")) {
        if (!source.contains("import " + type + ";")) {
            missing.append("\nimport ").append(type).append(';');
        }
    }
    List<? extends ImportTree> imports = parsed.unit().getImports();
    int at = (int) parsed.positions().getEndPosition(parsed.unit(), imports.getLast());
    return new Edit(at, at, missing.toString());
}
```

**Po (`BookCallCodemod.java` - wyszukiwanie wywołań):**

```java
private static Parsed parse(String source) {
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    URI uri = URI.create("string:///Source.java");
    JavaFileObject file = new SimpleJavaFileObject(uri, JavaFileObject.Kind.SOURCE) {
        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return source;
        }
    };
    JavacTask task = (JavacTask) compiler.getTask(null, null, diagnostic -> { }, List.of("-proc:none"),
            null, List.of(file));
    try {
        CompilationUnitTree unit = task.parse().iterator().next();
        List<MethodInvocationTree> calls = new ArrayList<>();
        new TreeScanner<Void, Void>() {
            @Override
            public Void visitMethodInvocation(MethodInvocationTree call, Void unused) {
                if (looksLikeOldBook(call)) {
                    calls.add(call);
                }
                return super.visitMethodInvocation(call, unused);
            }
        }.scan(unit, null);
        return new Parsed(unit, Trees.instance(task).getSourcePositions(), calls);
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
}
```

(konstruktor i metoda `looksLikeOldBook` bez zmian)

**Uruchom:** test zielony; `step2SyntacticRewriteBreaksTheHotelCallAndIsNotIdempotent` - wywołanie hotelowe zostało "zmigrowane" i kod się nie kompiluje, a drugie uruchomienie psuje już zmigrowane wywołania.
**Co powiedzieć:** automatyzacja zwiększa zasięg zmiany, a więc także zasięg błędu w recepturze. Jeden zły warunek psuje od razu wszystkie pasujące miejsca, tutaj wywołanie hotelu.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m8/s09 1 2`

### Krok 3: dopasowanie po typach

**Zmiany:**

1. Konstruktor zapamiętuje źródła projektu (`projectSources`), które wcześniej ignorował. Bez nich kompilator nie zna typów `BookingService` i `HotelService`.
2. Metodę `parse` zastępuje `analyze`. Kompiluje migrowany plik razem ze źródłami projektu (`task.analyze()`) i dla każdego wywołania pyta kompilator, do której metody ono prowadzi (`TreePathScanner` i `Trees.getElement`).
3. Warunek składniowy `looksLikeOldBook` zastępuje `isOldBook`: metoda nazywa się `book`, jest oznaczona jako przestarzała i należy do `cinema.BookingService`. Hotel nie spełnia tego warunku, podobnie jak wywołania już zmigrowane.
4. Metoda `file` zamienia tekst źródła na plik w pamięci z nazwą zgodną z nazwą klasy publicznej.

**Przed (`BookCallCodemod.java`):**

```java
/** Źródła projektu (API) - samo parsowanie składni ich nie potrzebuje. */
public BookCallCodemod(List<String> projectSources) {
}

private static Parsed parse(String source) {
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    URI uri = URI.create("string:///Source.java");
    JavaFileObject file = new SimpleJavaFileObject(uri, JavaFileObject.Kind.SOURCE) {
        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return source;
        }
    };
    JavacTask task = (JavacTask) compiler.getTask(null, null, diagnostic -> { }, List.of("-proc:none"),
            null, List.of(file));
    try {
        CompilationUnitTree unit = task.parse().iterator().next();
        List<MethodInvocationTree> calls = new ArrayList<>();
        new TreeScanner<Void, Void>() {
            @Override
            public Void visitMethodInvocation(MethodInvocationTree call, Void unused) {
                if (looksLikeOldBook(call)) {
                    calls.add(call);
                }
                return super.visitMethodInvocation(call, unused);
            }
        }.scan(unit, null);
        return new Parsed(unit, Trees.instance(task).getSourcePositions(), calls);
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
}

/** Składnia: metoda o nazwie book z sześcioma argumentami. Typu odbiorcy nie znamy. */
private static boolean looksLikeOldBook(MethodInvocationTree call) {
    return call.getMethodSelect() instanceof MemberSelectTree select
            && select.getIdentifier().contentEquals("book")
            && call.getArguments().size() == 6;
}
```

**Po (`BookCallCodemod.java` - pola i konstruktor):**

```java
private static final String OLD_API_OWNER = "cinema.BookingService";

private record Edit(int start, int end, String text) {
}

private record Analyzed(CompilationUnitTree unit, SourcePositions positions,
        List<MethodInvocationTree> calls) {
}

private final List<String> projectSources;

public BookCallCodemod(List<String> projectSources) {
    this.projectSources = List.copyOf(projectSources);
}
```

**Po (`BookCallCodemod.java` - analiza i dopasowanie po typach):**

```java
private Analyzed analyze(String source) {
    List<JavaFileObject> files = new ArrayList<>();
    projectSources.forEach(api -> files.add(file(api)));
    files.add(file(source));
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    JavacTask task = (JavacTask) compiler.getTask(null, null, diagnostic -> { }, List.of("-proc:none"),
            null, files);
    try {
        CompilationUnitTree unit = null;
        for (CompilationUnitTree parsed : task.parse()) {
            unit = parsed; // jednostki w kolejności plików - migrowany plik jest ostatni
        }
        task.analyze();
        Trees trees = Trees.instance(task);
        Elements elements = task.getElements();
        List<MethodInvocationTree> calls = new ArrayList<>();
        new TreePathScanner<Void, Void>() {
            @Override
            public Void visitMethodInvocation(MethodInvocationTree call, Void unused) {
                if (trees.getElement(getCurrentPath()) instanceof ExecutableElement method
                        && isOldBook(method, elements)) {
                    calls.add(call);
                }
                return super.visitMethodInvocation(call, unused);
            }
        }.scan(new TreePath(unit), null);
        return new Analyzed(unit, trees.getSourcePositions(), calls);
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
}

/** Typy: przestarzała metoda book zadeklarowana w cinema.BookingService. */
private static boolean isOldBook(ExecutableElement method, Elements elements) {
    return method.getSimpleName().contentEquals("book")
            && elements.isDeprecated(method)
            && method.getEnclosingElement() instanceof TypeElement owner
            && owner.getQualifiedName().contentEquals(OLD_API_OWNER);
}
```

**Po (`BookCallCodemod.java` - metody pomocnicze):**

```java
private static JavaFileObject file(String source) {
    Matcher name = Pattern.compile("public\\s+(?:class|enum|interface|record)\\s+(\\w+)").matcher(source);
    String fileName = (name.find() ? name.group(1) : "Source") + ".java";
    return new SimpleJavaFileObject(URI.create("string:///" + fileName), JavaFileObject.Kind.SOURCE) {
        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return source;
        }
    };
}
```

(przepisywanie argumentów i importów jest takie samo jak w kroku 2, tylko dostaje wynik `analyze` zamiast `parse`)

**Uruchom:** test zielony; wynik identyczny z oczekiwanym `MIGRATED`, kompiluje się bez ostrzeżeń (`-Xlint:all`), a drugie uruchomienie niczego nie zmienia.
**Co powiedzieć:** receptura opiera się na typach, ma test `before/after` na próbce i test idempotencji. Tak działają narzędzia typu OpenRewrite.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m8/s09 2 3`

### Rozwiązanie i uzasadnienie

Codemod ma trzy dowody: znajduje dokładnie właściwe miejsca, wynik się kompiluje bez użycia przestarzałego API, a ponowne uruchomienie jest bezpieczne. Diff z codemodu idzie do osobnego commita niż zmiany ręczne.

### Pułapki

- Regex na kodzie źródłowym: komentarze, stringi, wywołania wielolinijkowe, przeciążenia.
- Brak testu idempotencji - receptura uruchomiona drugi raz w CI psuje kod.
- Importy dopisane "gdzieś" - kolejność poprawi formatter, ale w osobnym commicie.

### Pytanie do sali

Kiedy codemod się opłaca, a kiedy szybciej jest poprawić 12 miejsc ręcznie z pomocą Change Signature w IDE?

## Scena s10. Minimalna bramka jakości jako kod

**Temat ze slajdów:** 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka
**Pakiet:** `pl.training.workshop.m8.s10_qualitygate` · **Test:** `scripts/warsztat.sh test m8/s10`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `QualityGate` w `start` to lista kontrolna w Javadocu i metoda, która zawsze zwraca pustą listę, więc przepuszcza brudną próbkę. Zamieniamy listę na cztery wykonywalne sprawdzenia: skan TODO i `System.out`, ostrzeżenia kompilatora, przybliżenie pokrycia i uruchomienie testów.

**Zasada:** Minimalna bramka jakości łączy kilka niezależnych sygnałów, bo każde narzędzie dowodzi czegoś innego. Wynik ma być deterministyczny i wskazywać miejsce, a bramka potrzebuje właściciela i nie może dawać fałszywych alarmów - inaczej zespół ją wyłączy.

**Efekt:** Bramka zgłasza problemy `sample/dirty`, zatrzymuje nieprzechodzący test z `sample/broken` i przepuszcza `sample/clean`. Sprawdzenie pokrycia to tylko przybliżenie ("czy jakiś test w ogóle woła metodę") i nie zastępuje pomiaru JaCoCo.

### Co widzimy

`start.QualityGate` to lista kontrolna w Javadocu i metoda `evaluate`, która zawsze zwraca pustą listę - przepuszcza próbkę `sample/dirty` (TODO, `System.out`, surowy typ, metody bez testu). Bramka działa na `GateInput`: katalog źródeł domeny, plik testu, kluczowa klasa i klasa testowa.

```java
public List<String> evaluate(GateInput input) {
    return List.of();
}
```

### Krok 1: skan źródeł - TODO i System.out

**Zmiany:**

1. W `QualityGate` dodaj prywatną metodę `scanSources(GateInput, List<String>)`: dla każdego pliku `.java` w katalogu źródeł czyta linie, a linię z `TODO`/`FIXME` albo `System.out`/`System.err` zamienia na wynik z nazwą pliku i numerem linii.
2. Dodaj pomocnicze metody `javaFiles(Path)` i `read(Path)` (lista plików `.java` i odczyt linii).
3. `evaluate` zbiera wyniki do listy `findings` i zwraca ją zamiast pustego `List.of()`; metoda `passes` bez zmian. Dochodzą importy: `java.io.IOException`, `java.io.UncheckedIOException`, `java.nio.file.Files`, `java.nio.file.Path`, `java.util.ArrayList`, `java.util.stream.Stream`.

**Przed:**

```java
public List<String> evaluate(GateInput input) {
    return List.of();
}
```

**Po:**

```java
public List<String> evaluate(GateInput input) {
    List<String> findings = new ArrayList<>();
    scanSources(input, findings);
    return findings;
}

/** TODO/FIXME i wydruki na konsolę w źródłach domeny. */
private static void scanSources(GateInput input, List<String> findings) {
    for (Path file : javaFiles(input.sources())) {
        List<String> lines = read(file);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String where = file.getFileName() + ":" + (i + 1);
            if (line.contains("TODO") || line.contains("FIXME")) {
                findings.add("TODO " + where);
            }
            if (line.contains("System.out") || line.contains("System.err")) {
                findings.add("System.out " + where);
            }
        }
    }
}

private static List<Path> javaFiles(Path dir) {
    try (Stream<Path> files = Files.list(dir)) {
        return files.filter(f -> f.toString().endsWith(".java")).sorted().toList();
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
}

private static List<String> read(Path file) {
    try {
        return Files.readAllLines(file);
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m8/s10` - `TODO PriceTable.java:14`, `System.out PriceTable.java:23`.
**Co powiedzieć:** tanie, deterministyczne, z pozycją - od tego zaczynamy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m8/s10 0 1`

### Krok 2: ostrzeżenia kompilatora

**Zmiany:**

1. Dodaj metodę `compileSources(GateInput, List<String>)`: kompiluje źródła domeny przez `javax.tools` z opcjami `--release 25 -Xlint:all`, a każdą diagnostykę inną niż NOTE zamienia na wynik z plikiem, linią i kodem ostrzeżenia.
2. Dodaj pomocnicze `tempDir()` i `delete(Path)` - kompilacja pisze do katalogu tymczasowego, sprzątanego po zakończeniu.
3. W `evaluate` wywołaj `compileSources` przed `scanSources`. Dochodzą importy: `java.nio.charset.StandardCharsets`, `java.util.Comparator`, `java.util.Locale` oraz z pakietu `javax.tools`: `Diagnostic`, `DiagnosticCollector`, `JavaCompiler`, `JavaFileObject`, `StandardJavaFileManager`, `ToolProvider`.

**Przed:**

```java
public List<String> evaluate(GateInput input) {
    List<String> findings = new ArrayList<>();
    scanSources(input, findings);
    return findings;
}
```

**Po (`evaluate` i nowe metody; reszta klasy bez zmian):**

```java
public List<String> evaluate(GateInput input) {
    List<String> findings = new ArrayList<>();
    compileSources(input, findings);
    scanSources(input, findings);
    return findings;
}

/** Kompilacja źródeł domeny z -Xlint:all; każde ostrzeżenie to wynik bramki. */
private static void compileSources(GateInput input, List<String> findings) {
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
    Path output = tempDir();
    try (StandardJavaFileManager files =
            compiler.getStandardFileManager(diagnostics, Locale.ROOT, StandardCharsets.UTF_8)) {
        compiler.getTask(null, files, diagnostics,
                List.of("--release", "25", "-proc:none", "-Xlint:all", "-d", output.toString()), null,
                files.getJavaFileObjectsFromPaths(javaFiles(input.sources()))).call();
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    } finally {
        delete(output);
    }
    for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
        if (d.getKind() != Diagnostic.Kind.NOTE && d.getSource() != null) {
            findings.add("kompilator " + Path.of(d.getSource().toUri()).getFileName() + ":"
                    + d.getLineNumber() + " " + d.getCode());
        }
    }
}

private static Path tempDir() {
    try {
        return Files.createTempDirectory("quality-gate");
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
}

private static void delete(Path dir) {
    try (Stream<Path> paths = Files.walk(dir)) {
        for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
            Files.deleteIfExists(path);
        }
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
}
```

**Uruchom:** test zielony; dochodzą dwa wyniki `compiler.warn.raw.class.use`.
**Co powiedzieć:** to ta sama idea co w s08, tu jako jeden z kilku sygnałów bramki.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m8/s10 1 2`

### Krok 3: pokrycie kluczowej klasy (przybliżenie)

**Zmiany:**

1. Dodaj stałą `PUBLIC_METHOD` - wyrażenie regularne wyłapujące nazwy publicznych metod.
2. Dodaj metodę `checkCoverage(GateInput, List<String>)`: dla każdej publicznej metody kluczowej klasy sprawdza, czy źródło testu zawiera wywołanie `.nazwa(`; brak wywołania to wynik "pokrycie ... bez testu".
3. W `evaluate` dołóż `checkCoverage` po `scanSources`. Dochodzą importy `java.util.regex.Matcher` i `java.util.regex.Pattern`.

**Przed:**

```java
public List<String> evaluate(GateInput input) {
    List<String> findings = new ArrayList<>();
    compileSources(input, findings);
    scanSources(input, findings);
    return findings;
}
```

**Po (stała, `evaluate` i nowa metoda; reszta klasy bez zmian):**

```java
private static final Pattern PUBLIC_METHOD =
        Pattern.compile("public\\s+(?:static\\s+)?[\\w<>\\[\\],]+\\s+(\\w+)\\s*\\(");

/** Lista wyników bramki; pusta lista = bramka przepuszcza zmianę. */
public List<String> evaluate(GateInput input) {
    List<String> findings = new ArrayList<>();
    compileSources(input, findings);
    scanSources(input, findings);
    checkCoverage(input, findings);
    return findings;
}

/** Przybliżenie pokrycia: publiczna metoda kluczowej klasy musi być wywołana w jej teście. */
private static void checkCoverage(GateInput input, List<String> findings) {
    String source = String.join("\n", read(input.sources().resolve(input.keyClass() + ".java")));
    String test = String.join("\n", read(input.testSource()));
    Matcher method = PUBLIC_METHOD.matcher(source);
    while (method.find()) {
        if (!test.contains("." + method.group(1) + "(")) {
            findings.add("pokrycie " + input.keyClass() + "." + method.group(1) + " bez testu");
        }
    }
}
```

**Uruchom:** test zielony; `vipSurcharge` i `lookupCount` bez testu.
**Co powiedzieć:** to nie zastępuje JaCoCo (`mvn verify` - plugin jest w pom.xml), ale łapie metodę, której żaden test nawet nie woła.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m8/s10 2 3`

### Krok 4: testy zielone

**Zmiany:**

1. Dodaj metodę `runTests(GateInput, List<String>)`: refleksją ładuje klasę testową, wybiera metody z adnotacją o prostej nazwie `Test` (JUnit albo dowolna inna), uruchamia każdą na świeżej instancji i porażkę (`InvocationTargetException`) zamienia na wynik z nazwą testu i typem wyjątku.
2. Gdy klasy testowej nie da się uruchomić, bramka zgłasza to jako wynik zamiast przepuszczać zmianę.
3. W `evaluate` wywołaj `runTests` jako pierwsze sprawdzenie. Dochodzą importy: `java.lang.reflect.InvocationTargetException`, `java.lang.reflect.Method`, `java.util.Arrays`.

**Przed:**

```java
public List<String> evaluate(GateInput input) {
    List<String> findings = new ArrayList<>();
    compileSources(input, findings);
    scanSources(input, findings);
    checkCoverage(input, findings);
    return findings;
}
```

**Po (`evaluate` i nowa metoda; reszta klasy bez zmian):**

```java
public List<String> evaluate(GateInput input) {
    List<String> findings = new ArrayList<>();
    runTests(input, findings);
    compileSources(input, findings);
    scanSources(input, findings);
    checkCoverage(input, findings);
    return findings;
}

/** Uruchamia metody oznaczone adnotacją o nazwie Test (JUnit albo dowolna inna). */
private static void runTests(GateInput input, List<String> findings) {
    try {
        Class<?> type = Class.forName(input.testClass());
        List<Method> tests = Arrays.stream(type.getDeclaredMethods())
                .filter(m -> Arrays.stream(m.getAnnotations())
                        .anyMatch(a -> a.annotationType().getSimpleName().equals("Test")))
                .sorted((a, b) -> a.getName().compareTo(b.getName()))
                .toList();
        for (Method test : tests) {
            var constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            test.setAccessible(true);
            try {
                test.invoke(constructor.newInstance());
            } catch (InvocationTargetException failure) {
                findings.add("test " + type.getSimpleName() + "." + test.getName() + " nie przechodzi: "
                        + failure.getCause().getClass().getSimpleName());
            }
        }
    } catch (ReflectiveOperationException e) {
        findings.add("test " + input.testClass() + " nie da się uruchomić: " + e);
    }
}
```

**Uruchom:** test zielony; `step4AddsGreenTestsAndCatchesAFailingOne` - fikstura `sample/broken` (celowo nie JUnit, żeby nie psuć buildu) daje wynik `test PriceTableTest.vipSurchargeStartsAtRowNine nie przechodzi: AssertionError`.
**Co powiedzieć:** lista kontrolna jest w całości wykonywalna i ma ten sam wynik u każdego.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh diff m8/s10 3 4`

### Rozwiązanie i uzasadnienie

Bramka łączy kilka niezależnych sygnałów. `S10EquivalenceTest` pilnuje drugiej strony: czysta próbka przechodzi każdą wersję bramki (brak fałszywych alarmów).

### Pułapki

- Bramka, która nic nie sprawdza, a daje zielony znaczek.
- Przybliżenie pokrycia potraktowane jak pomiar.
- Bramka bez właściciela - każdy fałszywy alarm kończy się jej wyłączeniem.

### Pytanie do sali

Które z tych czterech sprawdzeń uruchomilibyście lokalnie przed commitem, a które tylko w CI?

## Scena s11. Jawna polityka wdrożenia etapowego

**Temat ze slajdów:** 8.6. Wdrożenie etapowe to jawna polityka
**Pakiet:** `pl.training.workshop.m8.s11_stagedrollout` · **Test:** `scripts/warsztat.sh test m8/s11`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `CheckoutRouter` wdraża nowy proces płatności przez stałą w kodzie i testerów wpisanych w `if`, bez etapów i bez wyłącznika. Zamieniamy to na rekord `RolloutPolicy` z procentem ruchu, deterministycznym koszykiem klienta i wyłącznikiem awaryjnym.

**Zasada:** Wdrożenie etapowe to jawna, testowana polityka: populacja, deterministyczny podział klientów, wyjątki i wyłącznik, a o zwiększeniu ekspozycji decydują z góry ustalone kryteria. Podział ma być stabilny - ten sam klient zawsze na tej samej ścieżce - więc bez losowania i bez `hashCode` obiektu.

**Efekt:** Z dotychczasowymi ustawieniami router kieruje klientów tak samo jak `start`, procent da się zwiększać bez wyrzucania nikogo, a kill switch wycofuje zmianę bez nowego wydania. Świadomie zmienia się jedno zachowanie: e-mail jest normalizowany, a start porównywał go dosłownie.

### Co widzimy

`start.CheckoutRouter` wdraża nowy proces płatności "na flagę": stała w kodzie (zmiana = nowe wydanie), testerzy wpisani w `if`, brak etapów i wyłącznika awaryjnego.

```java
static final boolean NEW_CHECKOUT = false;

public boolean useNewCheckout(String email) {
    if (NEW_CHECKOUT) {
        return true;
    }
    return email.equals("anna@kino.pl") || email.equals("jan@kino.pl");
}
```

### Krok 1: polityka jako wartość

**Zmiany:**

1. Powstaje rekord `RolloutPolicy` z dwiema wartościami: flagą `enabled` i listą testerów `allowList`. Wydzielamy ten typ ręcznie, bo flaga i adresy są stałymi w kodzie, a nie parametrami metody, więc automatyczne Introduce Parameter Object tu nie zadziała.
2. Warunek z `useNewCheckout` przenosi się do metody `allows` polityki.
3. Fabryka `current` tworzy politykę z dotychczasowymi ustawieniami: flaga wyłączona i ci sami dwaj testerzy.
4. `CheckoutRouter` dostaje politykę w konstruktorze i tylko ją pyta. Konstruktor bez parametrów używa `RolloutPolicy.current()`, więc zachowanie się nie zmienia.

**Przed (`CheckoutRouter.java`):**

```java
static final boolean NEW_CHECKOUT = false;

public boolean useNewCheckout(String email) {
    if (NEW_CHECKOUT) {
        return true;
    }
    return email.equals("anna@kino.pl") || email.equals("jan@kino.pl");
}
```

**Po (`CheckoutRouter.java`):**

```java
private final RolloutPolicy policy;

public CheckoutRouter() {
    this(RolloutPolicy.current());
}

public CheckoutRouter(RolloutPolicy policy) {
    this.policy = policy;
}

public boolean useNewCheckout(String email) {
    return policy.allows(email);
}
```

**Po (`RolloutPolicy.java` - nowy typ):**

```java
public record RolloutPolicy(boolean enabled, Set<String> allowList) {
    public RolloutPolicy {
        allowList = Set.copyOf(allowList);
    }

    /** Dotychczasowe ustawienia produkcyjne - te same, co stała i if w starym kodzie. */
    public static RolloutPolicy current() {
        return new RolloutPolicy(false, Set.of("anna@kino.pl", "jan@kino.pl"));
    }

    public boolean allows(String email) {
        return enabled || allowList.contains(email);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m8/s11` - równoważność dla dotychczasowych ustawień.
**Co powiedzieć:** politykę da się teraz podać z zewnątrz, przetestować i obejrzeć w przeglądzie kodu. Wartości domyślne nadal siedzą w `current`, a odczyt z pliku czy serwera konfiguracji to osobny krok.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m8/s11 0 1`

### Krok 2: deterministyczny podział klientów

**Zmiany:**

1. W `RolloutPolicy` flagę `enabled` zastępuje liczba `percent` (Change Signature, ⌘F6). Dawne `false` to teraz 0, a konstruktor odrzuca wartości spoza zakresu 0-100.
2. Nowa metoda `bucket` przypisuje klientowi stały koszyk od 0 do 99: liczy CRC32 z adresu e-mail i bierze resztę z dzielenia przez 100.
3. `allows` wpuszcza testerów z listy oraz klientów, których koszyk jest mniejszy niż `percent`.
4. Metoda `normalize` usuwa spacje z brzegów adresu i zamienia go na małe litery, żeby różne zapisy tego samego adresu dawały ten sam wynik.

**Przed (`RolloutPolicy.java`):**

```java
public record RolloutPolicy(boolean enabled, Set<String> allowList) {
    public RolloutPolicy {
        allowList = Set.copyOf(allowList);
    }

    /** Dotychczasowe ustawienia produkcyjne - te same, co stała i if w starym kodzie. */
    public static RolloutPolicy current() {
        return new RolloutPolicy(false, Set.of("anna@kino.pl", "jan@kino.pl"));
    }

    public boolean allows(String email) {
        return enabled || allowList.contains(email);
    }
}
```

**Po (`RolloutPolicy.java`):**

```java
public record RolloutPolicy(int percent, Set<String> allowList) {
    public RolloutPolicy {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Procent spoza 0-100: " + percent);
        }
        allowList = Set.copyOf(allowList);
    }

    /** Dotychczasowe ustawienia produkcyjne: 0% ruchu + testerzy. */
    public static RolloutPolicy current() {
        return new RolloutPolicy(0, Set.of("anna@kino.pl", "jan@kino.pl"));
    }

    public boolean allows(String email) {
        return allowList.contains(normalize(email)) || bucket(email) < percent;
    }

    /** Koszyk 0-99 - stabilny między restartami i maszynami (nie hashCode obiektu, nie losowanie). */
    public static int bucket(String email) {
        CRC32 crc = new CRC32();
        crc.update(normalize(email).getBytes(StandardCharsets.UTF_8));
        return (int) (crc.getValue() % 100);
    }

    private static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
```

(`CheckoutRouter` bez zmian)

**Uruchom:** test zielony; `sameCustomerAlwaysGetsTheSamePath`, `percentOfCustomersIsRoughlyRespected`, `increasingPercentNeverRemovesAnyone`.
**Co powiedzieć:** skrót jest stabilny: to nie jest `hashCode` obiektu ani losowanie. Ten sam klient zawsze trafia na tę samą ścieżkę, a zwiększenie procentu nikogo z nowej ścieżki nie wyrzuca. Uwaga: normalizacja adresu to świadoma zmiana zachowania, bo start porównywał adresy dosłownie (`startComparesEmailLiterally`).
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m8/s11 1 2`

### Krok 3: wyłącznik awaryjny

**Zmiany:**

1. `RolloutPolicy` dostaje trzecią wartość, `killSwitch` (Change Signature, ⌘F6).
2. `allows` sprawdza wyłącznik jako pierwszy i od razu zwraca `false`. Wyłącznik wygrywa więc i z procentem, i z listą testerów.
3. W `current` wyłącznik jest nieaktywny, więc dotychczasowe ustawienia działają bez zmian.

**Przed (`RolloutPolicy.java`):**

```java
public record RolloutPolicy(int percent, Set<String> allowList) {
    public RolloutPolicy {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Procent spoza 0-100: " + percent);
        }
        allowList = Set.copyOf(allowList);
    }

    /** Dotychczasowe ustawienia produkcyjne: 0% ruchu + testerzy. */
    public static RolloutPolicy current() {
        return new RolloutPolicy(0, Set.of("anna@kino.pl", "jan@kino.pl"));
    }

    public boolean allows(String email) {
        return allowList.contains(normalize(email)) || bucket(email) < percent;
    }

}
```

**Po (`RolloutPolicy.java`):**

```java
public record RolloutPolicy(int percent, Set<String> allowList, boolean killSwitch) {
    public RolloutPolicy {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Procent spoza 0-100: " + percent);
        }
        allowList = Set.copyOf(allowList);
    }

    /** Dotychczasowe ustawienia produkcyjne: 0% ruchu + testerzy, wyłącznik nieaktywny. */
    public static RolloutPolicy current() {
        return new RolloutPolicy(0, Set.of("anna@kino.pl", "jan@kino.pl"), false);
    }

    public boolean allows(String email) {
        if (killSwitch) {
            return false;
        }
        return allowList.contains(normalize(email)) || bucket(email) < percent;
    }

}
```

(metody `bucket` i `normalize` oraz `CheckoutRouter` bez zmian)

**Uruchom:** test zielony; `killSwitchOverridesPercentAndAllowList`.
**Co powiedzieć:** wyłącznik awaryjny (kill switch) ma pierwszeństwo nawet przed testerami, bo służy do natychmiastowego wycofania zmiany bez nowego wydania. Warunkiem jest to, że jego wartość przychodzi z konfiguracji, a nie z kodu.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m8/s11 2 3`

### Rozwiązanie i uzasadnienie

Polityka wdrożenia to kod z testami: populacja, deterministyczny podział, wyjątki i wyłącznik. Decyzję o zwiększeniu procentu (ADVANCE / HOLD / ROLLBACK) podejmuje się na podstawie metryk i z góry ustalonych kryteriów, a nie wewnątrz tej klasy.

### Pułapki

- Losowanie przy każdym żądaniu - klient przeskakuje między ścieżkami.
- `String.hashCode()` z ujemnym wynikiem i `%` - ujemne koszyki.
- Flaga bez właściciela i terminu usunięcia.

### Pytanie do sali

Kill switch wyłącza nowy proces płatności. Co z zamówieniami, które są w trakcie płatności w nowym procesie?

## Scena s12. Expand and contract - format danych rezerwacji

**Temat ze slajdów:** 8.6. Zmiana danych: rozszerz i zwęź (Expand and Contract)
**Pakiet:** `pl.training.workshop.m8.s12_expandcontract` · **Test:** `scripts/warsztat.sh test m8/s12`
**Czas:** ~15 min

### W skrócie

**Co robimy:** Repozytorium rezerwacji zna tylko format csv, a zapis nowego formatu w tej samej kolumnie uniemożliwiłby wycofanie wydania. Przechodzimy na kolumnę `payload` w czterech krokach: podwójny zapis, odczyt z fallbackiem, backfill starych wierszy i contract.

**Zasada:** Expand and contract migruje dane tak, żeby w oknie wycofania stara wersja kodu czytała to, co zapisała nowa: najpierw rozszerzamy (nowe pole, podwójny zapis), potem przełączamy odczyt i uzupełniamy stare dane, a stary format usuwamy na końcu. Flaga ani wycofanie `.jar` nie cofną danych zapisanych w niezgodnym formacie.

**Efekt:** Repozytorium pisze i czyta tylko wersjonowany `payload`, a w kodzie nie ma już odwołań do starego formatu - migracja jest zamknięta. Ceną jest zamknięcie okna wycofania: po contract stara wersja nie widzi nowych danych, więc ten krok robi się dopiero, gdy powrót nie będzie potrzebny.

### Co widzimy

`BookingTable` ma starą kolumnę `csv` i nową, pustą kolumnę `payload` (migracja schematu "expand" już zrobiona). `start.BookingRepository` zna tylko csv: `B1;anna@kino.pl;A5,A10;84.00`. Zapisanie nowego formatu "w miejscu" do tej samej kolumny uniemożliwiłoby wycofanie wydania.

```java
public void save(Booking booking) {
    table.put(booking.id(), new BookingTable.Row(CsvBookingFormat.write(booking), null));
}
```

### Krok 1: expand + dual write

**Zmiany:**

1. Powstaje klasa `BookingPayloadFormat` z nowym, wersjonowanym formatem, na przykład `v2|id=B1|email=anna@kino.pl|seats=A5 A10|total=84.00`. Każde pole ma nazwę, a nieznana wersja kończy się wyjątkiem.
2. Metoda `save` w `BookingRepository` zapisuje teraz obie kolumny (dual write): `csv` w starym formacie i `payload` w nowym.
3. Metoda `find` się nie zmienia i nadal czyta `csv`. Stara wersja aplikacji odczyta więc wszystko, co zapisze nowa.

**Przed (`BookingRepository.java`):**

```java
public void save(Booking booking) {
    table.put(booking.id(), new BookingTable.Row(CsvBookingFormat.write(booking), null));
}

public Optional<Booking> find(String id) {
    return table.get(id).map(BookingTable.Row::csv).map(CsvBookingFormat::read);
}
```

**Po (`BookingRepository.java`):**

```java
public void save(Booking booking) {
    table.put(booking.id(), new BookingTable.Row(CsvBookingFormat.write(booking),
            BookingPayloadFormat.write(booking)));
}

public Optional<Booking> find(String id) {
    return table.get(id).map(BookingTable.Row::csv).map(CsvBookingFormat::read);
}
```

**Po (`BookingPayloadFormat.java` - nowa klasa):**

```java
public final class BookingPayloadFormat {
    private static final String VERSION = "v2";

    private BookingPayloadFormat() {
    }

    public static String write(Booking booking) {
        return VERSION + "|id=" + booking.id() + "|email=" + booking.email()
                + "|seats=" + String.join(" ", booking.seats()) + "|total=" + booking.total();
    }

    public static Booking read(String payload) {
        String[] parts = payload.split("\\|");
        if (!parts[0].equals(VERSION)) {
            throw new IllegalArgumentException("Nieznana wersja formatu: " + parts[0]);
        }
        Map<String, String> fields = new HashMap<>();
        for (int i = 1; i < parts.length; i++) {
            String[] field = parts[i].split("=", 2);
            fields.put(field[0], field[1]);
        }
        return new Booking(fields.get("id"), fields.get("email"),
                Arrays.asList(fields.get("seats").split(" ")),
                new Money(new BigDecimal(fields.get("total"))));
    }
}
```

(`CsvBookingFormat` bez zmian)

**Uruchom:** `scripts/warsztat.sh test m8/s12` - `step1DualWriteKeepsRollbackToTheOldVersionSafe`: repozytorium ze startu czyta dane zapisane przez krok 1.
**Co powiedzieć:** wycofanie kodu jest bezpieczne, bo stary format wciąż powstaje przy każdym zapisie.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m8/s12 0 1`

### Krok 2: odczyt nowego formatu z fallbackiem

**Zmiany:**

1. Zamianę wiersza na rezerwację wydzielamy z `find` do prywatnej metody `read` (Extract Method, ⌥⌘M).
2. `read` czyta kolumnę `payload`, a gdy jest pusta, wraca do `csv`. Ten powrót (fallback) jest potrzebny dla wierszy zapisanych przed krokiem 1.
3. Metoda `save` się nie zmienia i nadal zapisuje obie kolumny, więc wycofanie wydania wciąż jest możliwe.

**Przed (`BookingRepository.java`):**

```java
public Optional<Booking> find(String id) {
    return table.get(id).map(BookingTable.Row::csv).map(CsvBookingFormat::read);
}
```

**Po (`BookingRepository.java`):**

```java
public Optional<Booking> find(String id) {
    return table.get(id).map(BookingRepository::read);
}

private static Booking read(BookingTable.Row row) {
    return row.payload() != null
            ? BookingPayloadFormat.read(row.payload())
            : CsvBookingFormat.read(row.csv());
}
```

(klasy obu formatów bez zmian)

**Uruchom:** test zielony; `step2ReadsNewFormatAndFallsBackForOldRows`.
**Co powiedzieć:** stare wiersze, zapisane przed krokiem 1, nadal są czytelne. Zapis pozostaje podwójny, więc nie zamykamy sobie drogi powrotu.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m8/s12 1 2`

### Krok 3: backfill

**Zmiany:**

1. `BookingRepository` dostaje metodę `migrateAll`, która przegląda wszystkie wiersze tabeli.
2. W wierszu bez `payload` odczytuje rezerwację ze starego formatu i dopisuje nowy, zachowując kolumnę `csv`. Takie uzupełnienie starych danych to backfill.
3. Wiersze, które mają już `payload`, są pomijane, dlatego metodę można bezpiecznie uruchomić ponownie. Zwraca ona liczbę zmigrowanych wierszy.

**Przed (`BookingRepository.java` - jest tylko odczyt, stare wiersze nigdy nie dostają nowego formatu):**

```java
public Optional<Booking> find(String id) {
    return table.get(id).map(BookingRepository::read);
}

private static Booking read(BookingTable.Row row) {
    return row.payload() != null
            ? BookingPayloadFormat.read(row.payload())
            : CsvBookingFormat.read(row.csv());
}
```

**Po (`BookingRepository.java`):**

```java
public Optional<Booking> find(String id) {
    return table.get(id).map(BookingRepository::read);
}

/** Uzupełnia payload tam, gdzie go brakuje; zwraca liczbę zmigrowanych wierszy. */
public int migrateAll() {
    int migrated = 0;
    for (String id : table.ids()) {
        BookingTable.Row row = table.get(id).orElseThrow();
        if (row.payload() == null) {
            table.put(id, new BookingTable.Row(row.csv(),
                    BookingPayloadFormat.write(CsvBookingFormat.read(row.csv()))));
            migrated++;
        }
    }
    return migrated;
}

private static Booking read(BookingTable.Row row) {
    return row.payload() != null
            ? BookingPayloadFormat.read(row.payload())
            : CsvBookingFormat.read(row.csv());
}
```

(metoda `save` i klasy obu formatów bez zmian)

**Uruchom:** test zielony; `step3BackfillIsIdempotentAndPreparesTheContract` - przed backfillem wersja po contract gubi stary wiersz, po backfillu go widzi; drugie uruchomienie migruje 0 wierszy.
**Co powiedzieć:** kolejność ma znaczenie: najpierw backfill, potem contract. Licznik zwrócony przez `migrateAll` to dowód, który warto zapisać w logu wdrożenia.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m8/s12 2 3`

### Krok 4: contract - usunięcie starego formatu

**Zmiany:**

1. `save` zapisuje już tylko nowy format, przez `Row.withPayload`. Kolumna `csv` w nowych wierszach zostaje pusta.
2. `find` czyta wyłącznie `payload`, więc metoda `read` z powrotem do starego formatu znika.
3. Metoda `migrateAll` też znika, bo wykonała swoje zadanie w kroku 3.
4. Usuwamy klasę `CsvBookingFormat`, której nikt już nie używa (Safe Delete, ⌘⌦).

**Przed (`BookingRepository.java`):**

```java
public void save(Booking booking) {
    table.put(booking.id(), new BookingTable.Row(CsvBookingFormat.write(booking),
            BookingPayloadFormat.write(booking)));
}

public Optional<Booking> find(String id) {
    return table.get(id).map(BookingRepository::read);
}

/** Uzupełnia payload tam, gdzie go brakuje; zwraca liczbę zmigrowanych wierszy. */
public int migrateAll() {
    int migrated = 0;
    for (String id : table.ids()) {
        BookingTable.Row row = table.get(id).orElseThrow();
        if (row.payload() == null) {
            table.put(id, new BookingTable.Row(row.csv(),
                    BookingPayloadFormat.write(CsvBookingFormat.read(row.csv()))));
            migrated++;
        }
    }
    return migrated;
}

private static Booking read(BookingTable.Row row) {
    return row.payload() != null
            ? BookingPayloadFormat.read(row.payload())
            : CsvBookingFormat.read(row.csv());
}
```

**Przed (`CsvBookingFormat.java` - usuwany plik):**

```java
public final class CsvBookingFormat {
    private CsvBookingFormat() {
    }

    public static String write(Booking booking) {
        return booking.id() + ";" + booking.email() + ";" + String.join(",", booking.seats())
                + ";" + booking.total();
    }

    public static Booking read(String line) {
        String[] parts = line.split(";");
        return new Booking(parts[0], parts[1], Arrays.asList(parts[2].split(",")),
                new Money(new BigDecimal(parts[3])));
    }
}
```

**Po (`BookingRepository.java`):**

```java
public void save(Booking booking) {
    table.put(booking.id(), BookingTable.Row.withPayload(BookingPayloadFormat.write(booking)));
}

public Optional<Booking> find(String id) {
    return table.get(id).map(BookingTable.Row::payload).map(BookingPayloadFormat::read);
}
```

(`BookingPayloadFormat` bez zmian)

**Uruchom:** test zielony; `step4HasNoReferenceToTheOldFormat` (żaden plik kroku nie wspomina starego formatu) i `step4ClosesTheRollbackWindow` (stara wersja nie widzi nowych danych).
**Co powiedzieć:** migracja kończy się dopiero po usunięciu starego formatu z kodu. Od tego momentu samo wycofanie kodu już nie wystarczy, dlatego contract robimy po zamknięciu okna wycofania. Usunięcie kolumny z tabeli to kolejna, osobna migracja schematu.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh diff m8/s12 3 4`

### Rozwiązanie i uzasadnienie

Każdy krok jest wdrażalny i odwracalny do poprzedniego, aż do contract. Test "brak referencji do starego kodu" zamienia "zamknięcie migracji" z deklaracji w sprawdzalny warunek.

### Pułapki

- Contract przed backfillem - utrata starych wierszy.
- Dual write bez strategii rekoncyliacji (co, jeśli zapis jednej kolumny się nie uda?).
- Flaga "czytaj nowy format" przełączona bez sprawdzenia, że stara wersja nadal czyta dane.

### Pytanie do sali

Jak długo trzymać okno wycofania dla danych i kto decyduje o jego zamknięciu?

## Scena s13. Dokumentacja żywa kontra historyczna

**Temat ze slajdów:** 8.4. Zapis decyzji (ADR) i dokumentacja, która nie kłamie
**Pakiet:** `pl.training.workshop.m8.s13_livingdocs` · **Test:** `scripts/warsztat.sh test m8/s13`
**Czas:** ~8 min

### W skrócie

**Co robimy:** Ręcznie pisany `ROUTING.md` rozjechał się z `Routing.routes()`: twierdzi, że raport obsługuje legacy, i nie zna operacji `cancel`. Generujemy dokument z kodu przez `RoutingDoc`, pilnujemy go testem i dopisujemy właściciela oraz kryterium usunięcia każdej trasy.

**Zasada:** Dokumentacja żywa opisuje stan obecny, więc powinna powstawać z systemu albo być z nim sprawdzana, a historyczna (ADR, zamknięty opis zmian) jest niezmienna. Mieszanie tych ról kończy się dokumentem, który opisuje nieistniejący system albo gubi historię.

**Efekt:** Test porównuje zapisany `ROUTING.md` z wygenerowanym przy każdym buildzie, a każda trasa pokazuje właściciela i warunek usunięcia. Uzasadnienia decyzji nie wpisujemy do tego pliku, bo zniknęłyby przy regeneracji - ich miejsce jest w ADR.

### Co widzimy

`start.Routing.routes()` to routing fasady Strangler Fig jako kod - źródło prawdy. Obok leży ręcznie pisany `start/ROUTING.md`, który twierdzi, że raport obsługuje legacy, i nie zna operacji `cancel`. Test `startDocumentationHasDriftedFromCode` wypisuje rozjazd: `report: dokument mowi legacy, kod mowi new` i `cancel: brak w dokumencie`.

```text
| Operacja | Obsługuje |
| --- | --- |
| book | new |
| report | legacy |
```

### Krok 1: dokument generowany z kodu

**Zmiany:**

1. Powstaje klasa `RoutingDoc`. Metoda `render` buduje tabelę w formacie Markdown z listy zwróconej przez `Routing.routes()`.
2. Metoda `location` wylicza ścieżkę pliku `ROUTING.md` leżącego obok kodu (z nazwy pakietu), a `main` zapisuje tam wygenerowany dokument.
3. Uruchamiamy `RoutingDoc.main` z głównego katalogu repozytorium (Run, ⌃⇧R). Powstały plik zastępuje dokument pisany ręcznie.
4. Klasa `Routing` się nie zmienia. Jest źródłem prawdy, z którego powstaje dokument.

**Przed (`start/ROUTING.md`):**

```text
# Routing CineLegacy

Aktualizowane ręcznie przy każdej zmianie routingu.

| Operacja | Obsługuje |
| --- | --- |
| book | new |
| report | legacy |
```

**Przed (`Routing.java` - źródło prawdy, w tym kroku bez zmian):**

```java
public static List<Route> routes() {
    return List.of(
            new Route("book", "new"),
            new Route("report", "new"),
            new Route("cancel", "legacy"));
}
```

**Po (`RoutingDoc.java` - nowa klasa):**

```java
public final class RoutingDoc {
    private RoutingDoc() {
    }

    public static String render(List<Routing.Route> routes) {
        StringBuilder md = new StringBuilder("# Routing CineLegacy\n\n")
                .append("Plik generowany z Routing.routes() przez RoutingDoc - nie edytuj ręcznie.\n\n")
                .append("| Operacja | Obsługuje |\n")
                .append("| --- | --- |\n");
        for (Routing.Route route : routes) {
            md.append("| " + route.operation() + " | " + route.target() + " |").append('\n');
        }
        return md.toString();
    }

    /** Ścieżka dokumentu obok kodu - liczona z pakietu, więc działa też po "jump" do start. */
    public static Path location() {
        return Path.of("src/main/java", RoutingDoc.class.getPackageName().replace('.', '/'), "ROUTING.md");
    }

    /** Regeneracja dokumentu - uruchom z katalogu głównego repozytorium. */
    public static void main(String[] args) throws IOException {
        Files.writeString(location(), render(Routing.routes()));
    }
}
```

**Po (`step1/ROUTING.md`):**

```text
# Routing CineLegacy

Plik generowany z Routing.routes() przez RoutingDoc - nie edytuj ręcznie.

| Operacja | Obsługuje |
| --- | --- |
| book | new |
| report | new |
| cancel | legacy |
```

**Uruchom:** `scripts/warsztat.sh test m8/s13` - `step1DocumentIsGeneratedFromCode`: zapisany plik równa się wygenerowanemu.
**Co powiedzieć:** dokument żywy nie może się po cichu rozjechać z kodem, bo przy każdym buildzie test porównuje zapisany plik z wygenerowanym.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m8/s13 0 1`

### Krok 2: architektura przejściowa w dokumencie

**Zmiany:**

1. Rekord `Route` dostaje pola `owner` i `removeWhen` (Change Signature, ⌘F6): kto odpowiada za trasę i kiedy można ją usunąć.
2. W `routes` uzupełniamy te dane dla każdej trasy. Warunek usunięcia ma tylko `cancel`, bo tylko ją obsługuje jeszcze stary system. Sam routing się nie zmienia.
3. `RoutingDoc.render` dopisuje dwie nowe kolumny.
4. Ponownie uruchamiamy `RoutingDoc.main`, żeby odświeżyć `ROUTING.md`. Bez tego test zgodności zgłosi nieaktualny plik.

**Przed (`Routing.java`):**

```java
public record Route(String operation, String target) {
}

public static List<Route> routes() {
    return List.of(
            new Route("book", "new"),
            new Route("report", "new"),
            new Route("cancel", "legacy"));
}
```

**Przed (`RoutingDoc.java`):**

```java
public static String render(List<Routing.Route> routes) {
    StringBuilder md = new StringBuilder("# Routing CineLegacy\n\n")
            .append("Plik generowany z Routing.routes() przez RoutingDoc - nie edytuj ręcznie.\n\n")
            .append("| Operacja | Obsługuje |\n")
            .append("| --- | --- |\n");
    for (Routing.Route route : routes) {
        md.append("| " + route.operation() + " | " + route.target() + " |").append('\n');
    }
    return md.toString();
}
```

**Po (`Routing.java`):**

```java
public record Route(String operation, String target, String owner, String removeWhen) {
}

public static List<Route> routes() {
    return List.of(
            new Route("book", "new", "zespol Sprzedaz", "-"),
            new Route("report", "new", "zespol Raporty", "-"),
            new Route("cancel", "legacy", "zespol Sprzedaz",
                    "CancelModule w trybie CANDIDATE przez 14 dni"));
}
```

**Po (`RoutingDoc.java`):**

```java
public static String render(List<Routing.Route> routes) {
    StringBuilder md = new StringBuilder("# Routing CineLegacy\n\n")
            .append("Plik generowany z Routing.routes() przez RoutingDoc - nie edytuj ręcznie.\n\n")
            .append("| Operacja | Obsługuje | Właściciel | Usunąć, gdy |\n")
            .append("| --- | --- | --- | --- |\n");
    for (Routing.Route route : routes) {
        md.append("| " + route.operation() + " | " + route.target() + " | " + route.owner()
                + " | " + route.removeWhen() + " |").append('\n');
    }
    return md.toString();
}
```

**Po (`step2/ROUTING.md`):**

```text
# Routing CineLegacy

Plik generowany z Routing.routes() przez RoutingDoc - nie edytuj ręcznie.

| Operacja | Obsługuje | Właściciel | Usunąć, gdy |
| --- | --- | --- | --- |
| book | new | zespol Sprzedaz | - |
| report | new | zespol Raporty | - |
| cancel | legacy | zespol Sprzedaz | CancelModule w trybie CANDIDATE przez 14 dni |
```

(metody `location` i `main` bez zmian)

**Uruchom:** test zielony; `step2EveryTransitionalRouteHasOwnerAndRemovalCriterion`.
**Co powiedzieć:** żywa dokumentacja operacyjna mówi, co działa dziś i kiedy to zniknie. Odpowiedź na pytanie, dlaczego tak zdecydowaliśmy, należy do ADR, czyli do historii (scena s07).
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m8/s13 1 2`

### Rozwiązanie i uzasadnienie

Dokument żywy powstaje z kodu i jest sprawdzany testem, historyczny (ADR, zamknięty opis zestawu zmian) jest niezmienny. Mieszanie ról kończy się dokumentem, który opisuje nieistniejący system albo gubi historię.

### Pułapki

- Ręczna edycja wygenerowanego pliku.
- Generator bez testu zgodności - plik i tak się zestarzeje.
- Uzasadnienia decyzji wpisywane do dokumentu żywego (znikną przy następnej regeneracji).

### Pytanie do sali

Które dokumenty w waszym projekcie powinny być generowane z kodu, a które świadomie zamrożone?

## Proponowana kolejność pokazu

**Ścieżka krótka (~75 min):** s01 (Branch by Abstraction, 15) → s03 (shadow, 15) → s04 (granice shadow, 12) → s06 (seria zmian, 10) → s08 (bramka kompilatora, 10) → s12 (expand and contract, 15). Pokazuje pełny łuk: szew, weryfikacja, bezpieczeństwo efektów, przegląd, narzędzia i dane.

**Ścieżka pełna (~150 min):** s01 → s02 → s03 → s04 (strategie migracji) → s05 → s06 (Boy Scout i przegląd) → s07 → s13 (dokumentacja) → s08 → s09 → s10 (narzędzia i bramki) → s11 → s12 (ryzyko, wdrożenie i dane). Między blokami krótkie pytanie do sali ze scen.

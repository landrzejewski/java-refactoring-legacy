# Moduł 3. Zasady dobrego projektowania - warsztat CineLegacy: przewodnik prowadzącego

Szesnaście małych scen w domenie kina CineLegacy pokazuje zasady z modułu 3 jako serie bezpiecznych zmian: DRY, KISS, YAGNI, SOLID, spójność i sprzężenie, granice Clean Architecture, wzorzec jako decyzja odwracalna oraz inwarianty modelu. Każda scena ma kod wyjściowy (`start`) z zapachem lub pułapką i kompletne snapshoty po każdym kroku (`step1`, `step2`, ...). Prowadzący pracuje na żywo w `start`, po każdym kroku uruchamia test sceny i porównuje wynik ze snapshotem.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh list m3              # lista scen i kroków modułu 3
scripts/warsztat.sh test m3/s01          # testy jednej sceny (krótka nazwa wystarczy)
scripts/warsztat.sh test m3              # wszystkie sceny modułu (238 testów)
scripts/warsztat.sh diff m3/s01 0 1      # co zmienia krok 1 względem start (0 = start)
scripts/warsztat.sh diff m3/s01 0 1 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh jump m3/s12 3        # przeskok: start = snapshot kroku 3
scripts/warsztat.sh next m3/s12          # następny krok do start + podsumowanie zmian
scripts/warsztat.sh next                 # kolejny krok tej samej sceny (scena zapamiętana)
scripts/warsztat.sh prev                 # krok wstecz
scripts/warsztat.sh status               # który krok jest teraz w start
scripts/warsztat.sh reset m3/s12         # przywrócenie start z repozytorium
```

- Zasada pokazu: **jeden krok - jeden test - jedno zdanie komentarza**. Nie łącz kroków, nawet jeśli IDE pozwala.
- **Krok po kroku bez numerów:** `scripts/warsztat.sh next` wstawia do `start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `start`. Skrypt pamięta ostatnią scenę, więc po pierwszym `next m3/sNN` wystarczy samo `next`. Ręczne zmiany w `start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- Jeśli krok na żywo się nie uda albo brakuje czasu: `next` (albo `jump` do konkretnego snapshotu) i kontynuuj od następnego kroku. Po pokazie zawsze `reset`.
- Testy dotykają `start` wyłącznie przez API wspólne dla wszystkich kroków, więc kompilują się w każdym stanie pośrednim. Tam, gdzie refaktoryzacja zmienia konstruktory, scena ma punkt wejścia pełniący rolę composition root: `Main` (s11), `CinemaApplication` (s12), `CinemaApp` (s13), `TicketDesk` (s16). Refaktoryzacje IntelliJ (Introduce Parameter, Move Class) same aktualizują te miejsca.
- Pułapki, których nie da się sprawdzić na edytowanym `start` (bo znikają po naprawie), testy dokumentują na kopii w kroku, który jeszcze ją ma (np. s04 krok 1, s09 krok 1, s15 krok 1).
- Test s13 czyta pliki źródłowe względem katalogu projektu - uruchamiaj go z katalogu głównego repozytorium (tak działa Maven i skrypt).

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Pakiet | Czas |
| --- | --- | --- | --- | --- |
| s01 | 3.1. DRY dotyczy wiedzy, a nie tekstu | 4 | `m3.s01_dryknowledge` | ~12 min |
| s02 | 3.1. Podobny kod to jeszcze nie ta sama wiedza | 3 | `m3.s02_similarity` | ~10 min |
| s03 | 3.1. Podobny kod to jeszcze nie ta sama wiedza | 2 | `m3.s03_falseabstraction` | ~8 min |
| s04 | 3.1. DRY dotyczy wiedzy, a nie tekstu | 2 | `m3.s04_drytests` | ~10 min |
| s05 | 3.1. KISS: najprostsze rozwiązanie, które jest poprawne | 2 | `m3.s05_kiss` | ~8 min |
| s06 | 3.1. YAGNI: buduj dla dzisiejszej potrzeby | 3 | `m3.s06_yagni` | ~12 min |
| s07 | 3.2. SRP: jeden aktor, jeden powód zmiany | 3 | `m3.s07_srp` | ~12 min |
| s08 | 3.2. OCP: zamknij kod na jedną, wybraną oś zmian | 3 | `m3.s08_ocp` | ~10 min |
| s09 | 3.2. LSP: podtyp dotrzymuje obietnic typu bazowego | 2 | `m3.s09_lsp` | ~12 min |
| s10 | 3.2. ISP: interfejs według roli klienta | 2 | `m3.s10_isp` | ~8 min |
| s11 | 3.2. DIP: reguły biznesowe nie importują techniki | 3 | `m3.s11_dip` | ~12 min |
| s12 | 3.4. Przykład: kontroler, który robił wszystko; 9.4. Dwa typowe błędy w podziale na warstwy | 4 | `m3.s12_cleanarchitecture` | ~18 min |
| s13 | 3.3. Ukryj decyzję, która może się zmienić; 3.4. Popularne podejścia mają ten sam rdzeń | 2 | `m3.s13_boundarycheck` | ~12 min |
| s14 | 3.5. Wzorzec jako kierunek refaktoryzacji; 6. Kiedy wzorzec się nie opłaca | 3 | `m3.s14_reversiblepattern` | ~12 min |
| s15 | 3.3. Ukryj decyzję, która może się zmienić; 9.4. Dwa typowe błędy w podziale na warstwy | 2 | `m3.s15_invariants` | ~8 min |
| s16 | 3.3. Ukryj decyzję, która może się zmienić | 2 | `m3.s16_temporalcoupling` | ~6 min |

## Scena s01. DRY - jedna wiedza, dwie reprezentacje

**Temat ze slajdów:** 3.1. DRY dotyczy wiedzy, a nie tekstu
**Pakiet:** `pl.training.workshop.m3.s01_dryknowledge` · **Test:** `scripts/warsztat.sh test m3/s01`
**Czas:** ~12 min

### W skrócie

**Co robimy:** W `BoxOffice` reguła ceny biletu jest zapisana dwa razy - raz przy sprzedaży, raz przy zwrocie - różnym kodem. Nazywamy obie kopie, sprawdzamy testem, że liczą to samo, zostawiamy jedną i przenosimy ją do klasy `TicketPrice`.

**Zasada:** DRY mówi, że każda wiedza w systemie powinna mieć jedną autorytatywną reprezentację. Chodzi o wiedzę (regułę biznesową), a nie o podobny tekst: dwa różne fragmenty mogą kodować tę samą regułę, a dwa identyczne mogą być przypadkowo podobne.

**Efekt:** Zmiana zniżki studenckiej to teraz edycja jednego miejsca, a zwrot automatycznie używa aktualnego cennika. Reguły samego zwrotu zostają w `BoxOffice`, bo mają innego właściciela.

### Co widzimy

`BoxOffice` sprzedaje bilety i przyjmuje zwroty. Reguła ceny biletu (cena formatu, zniżka typu, seans poranny) jest zapisana dwa razy: w `sell` jako dwa `switch` i procent, w `refund` jako łańcuch `if` i mnożniki. Tekst jest inny, więc detektor duplikatów IDE nic nie znajdzie, ale wiedza jest ta sama. Zmiana zniżki studenckiej wymaga zgodnej edycji dwóch miejsc.

```java
// ile kosztował bilet
BigDecimal paid = new BigDecimal("25.00");
if (ticket.format().equals("3D")) {
    paid = new BigDecimal("32.00");
} else if (ticket.format().equals("IMAX")) {
    paid = new BigDecimal("40.00");
}
if (ticket.type().equals("STUDENT")) {
    paid = paid.multiply(new BigDecimal("0.75"));
} // ...SENIOR 0.70, CHILD 0.60, poranek -5.00
```

### Krok 1: Extract Method - nazwij drugą kopię wiedzy

**Zmiany:**

1. W metodzie `refund` zaznaczamy blok od komentarza `// ile kosztował bilet` do końca warunku z porannym seansem i wydzielamy go do nowej metody prywatnej `paidFor` (Extract Method, ⌥⌘M).
2. W `refund` zostaje w tym miejscu samo wywołanie `paidFor(ticket)`. Komentarz usuwamy, bo jego rolę przejęła nazwa metody.
3. Metody `sell` nie ruszamy. Celem kroku jest pokazanie, że `sell` i `paidFor` odpowiadają na to samo pytanie, choć są zapisane inaczej.

**Przed (`BoxOffice.java`, metoda `refund`):**

```java
public BigDecimal refund(Ticket ticket, long hoursBeforeStart) {
    // ile kosztował bilet
    BigDecimal paid = new BigDecimal("25.00");
    if (ticket.format().equals("3D")) {
        paid = new BigDecimal("32.00");
    } else if (ticket.format().equals("IMAX")) {
        paid = new BigDecimal("40.00");
    }
    if (ticket.type().equals("STUDENT")) {
        paid = paid.multiply(new BigDecimal("0.75"));
    } else if (ticket.type().equals("SENIOR")) {
        paid = paid.multiply(new BigDecimal("0.70"));
    } else if (ticket.type().equals("CHILD")) {
        paid = paid.multiply(new BigDecimal("0.60"));
    }
    if (ticket.start().isBefore(LocalTime.NOON)) {
        paid = paid.subtract(new BigDecimal("5.00"));
    }
    // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
    int percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
    BigDecimal refund = paid.multiply(BigDecimal.valueOf(percent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
            .subtract(new BigDecimal("3.00"));
    return refund.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
}
```

**Po (`BoxOffice.java`, metody `refund` i `paidFor`):**

```java
public BigDecimal refund(Ticket ticket, long hoursBeforeStart) {
    BigDecimal paid = paidFor(ticket);
    // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
    int percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
    BigDecimal refund = paid.multiply(BigDecimal.valueOf(percent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
            .subtract(new BigDecimal("3.00"));
    return refund.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
}

private BigDecimal paidFor(Ticket ticket) {
    BigDecimal paid = new BigDecimal("25.00");
    if (ticket.format().equals("3D")) {
        paid = new BigDecimal("32.00");
    } else if (ticket.format().equals("IMAX")) {
        paid = new BigDecimal("40.00");
    }
    if (ticket.type().equals("STUDENT")) {
        paid = paid.multiply(new BigDecimal("0.75"));
    } else if (ticket.type().equals("SENIOR")) {
        paid = paid.multiply(new BigDecimal("0.70"));
    } else if (ticket.type().equals("CHILD")) {
        paid = paid.multiply(new BigDecimal("0.60"));
    }
    if (ticket.start().isBefore(LocalTime.NOON)) {
        paid = paid.subtract(new BigDecimal("5.00"));
    }
    return paid;
}
```

(metoda `sell` bez zmian)

**Uruchom:** `scripts/warsztat.sh test m3/s01` - 25 testów zielonych (5 przypadków x 5 wariantów).
**Co powiedzieć:** zanim scalimy wiedzę, musimy ją zobaczyć. Nazwa `paidFor` odpowiada na to samo pytanie co `sell`: ile kosztuje ten bilet?
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s01 0 1`

### Krok 2: Extract Method po stronie sprzedaży

**Zmiany:**

1. Całe ciało metody `sell` wydzielamy do nowej metody prywatnej `ticketPrice` (Extract Method, ⌥⌘M).
2. Metoda `sell` tylko zwraca wynik `ticketPrice`, więc sprzedaż ma teraz regułę ceny pod osobną nazwą.
3. Po tym ruchu `ticketPrice` i `paidFor` mają ten sam parametr `Ticket ticket` i ten sam typ wyniku, więc jedną można podstawić za drugą.

**Przed (`BoxOffice.java`, metoda `sell`):**

```java
public BigDecimal sell(Ticket ticket) {
    BigDecimal base = switch (ticket.format()) {
        case "IMAX" -> new BigDecimal("40.00");
        case "3D" -> new BigDecimal("32.00");
        default -> new BigDecimal("25.00");
    };
    int discount = switch (ticket.type()) {
        case "STUDENT" -> 25;
        case "SENIOR" -> 30;
        case "CHILD" -> 40;
        default -> 0;
    };
    BigDecimal price = base.subtract(base.multiply(BigDecimal.valueOf(discount))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
    if (ticket.start().getHour() < 12) {
        price = price.subtract(new BigDecimal("5.00"));
    }
    return price.setScale(2, RoundingMode.HALF_UP);
}
```

**Po (`BoxOffice.java`, metody `sell` i `ticketPrice`):**

```java
public BigDecimal sell(Ticket ticket) {
    return ticketPrice(ticket);
}

private BigDecimal ticketPrice(Ticket ticket) {
    BigDecimal base = switch (ticket.format()) {
        case "IMAX" -> new BigDecimal("40.00");
        case "3D" -> new BigDecimal("32.00");
        default -> new BigDecimal("25.00");
    };
    int discount = switch (ticket.type()) {
        case "STUDENT" -> 25;
        case "SENIOR" -> 30;
        case "CHILD" -> 40;
        default -> 0;
    };
    BigDecimal price = base.subtract(base.multiply(BigDecimal.valueOf(discount))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
    if (ticket.start().getHour() < 12) {
        price = price.subtract(new BigDecimal("5.00"));
    }
    return price.setScale(2, RoundingMode.HALF_UP);
}
```

(metody `refund` i `paidFor` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** teraz obie kopie reguły to dwie prywatne metody o identycznej sygnaturze. Widać, że jedna jest zbędna.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s01 1 2`

### Krok 3: Substitute Algorithm - zwrot korzysta z jednej reguły

**Zmiany:**

1. W metodzie `refund` ręcznie zamieniamy wywołanie `paidFor` na `ticketPrice` i uruchamiamy test. Dopiero zielony test pozwala uznać drugą kopię za zbędną.
2. Usuwamy metodę `paidFor`, bo nikt jej już nie wywołuje (Safe Delete, ⌘⌦).

**Przed (`BoxOffice.java`, metody `refund` i `paidFor`):**

```java
public BigDecimal refund(Ticket ticket, long hoursBeforeStart) {
    BigDecimal paid = paidFor(ticket);
    // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
    int percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
    BigDecimal refund = paid.multiply(BigDecimal.valueOf(percent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
            .subtract(new BigDecimal("3.00"));
    return refund.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
}

private BigDecimal paidFor(Ticket ticket) {
    BigDecimal paid = new BigDecimal("25.00");
    if (ticket.format().equals("3D")) {
        paid = new BigDecimal("32.00");
    } else if (ticket.format().equals("IMAX")) {
        paid = new BigDecimal("40.00");
    }
    if (ticket.type().equals("STUDENT")) {
        paid = paid.multiply(new BigDecimal("0.75"));
    } else if (ticket.type().equals("SENIOR")) {
        paid = paid.multiply(new BigDecimal("0.70"));
    } else if (ticket.type().equals("CHILD")) {
        paid = paid.multiply(new BigDecimal("0.60"));
    }
    if (ticket.start().isBefore(LocalTime.NOON)) {
        paid = paid.subtract(new BigDecimal("5.00"));
    }
    return paid;
}
```

**Po (`BoxOffice.java`, metoda `refund`, metoda `paidFor` usunięta):**

```java
public BigDecimal refund(Ticket ticket, long hoursBeforeStart) {
    BigDecimal paid = ticketPrice(ticket);
    // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
    int percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
    BigDecimal refund = paid.multiply(BigDecimal.valueOf(percent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
            .subtract(new BigDecimal("3.00"));
    return refund.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
}
```

(metody `sell` i `ticketPrice` bez zmian)

**Uruchom:** test zielony - to dowód, że obie kopie liczyły to samo dla wszystkich przypadków (w tym zniżki, poranek i zwrot po starcie).
**Co powiedzieć:** Substitute Algorithm jest bezpieczny tylko pod testem równoważności. Gdyby kopie się rozjechały, test pokazałby różnicę. Ustalenie, która wersja reguły jest "prawdziwa", to już rozmowa z biznesem, a nie decyzja programisty.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m3/s01 2 3`

### Krok 4: Extract Class - autorytatywne źródło wiedzy

**Zmiany:**

1. Metodę `ticketPrice` przenosimy z `BoxOffice` do nowej klasy `TicketPrice` i nazywamy `of` (Refactor > Extract > Delegate).
2. W `TicketPrice` wydzielamy dwie metody prywatne: `basePrice` zwraca cenę formatu, a `discountPercent` procent zniżki dla typu biletu (Extract Method, ⌥⌘M). Kwota 5.00 za seans poranny staje się stałą `MORNING_DISCOUNT` (Extract Constant, ⌥⌘C).
3. `BoxOffice` dostaje pole `ticketPrice` z obiektem nowej klasy, a `sell` i `refund` wołają `ticketPrice.of(ticket)`.
4. Potrącenie 3.00 zostaje w `BoxOffice` jako stała `REFUND_DEDUCTION`, bo należy do regulaminu zwrotów, a nie do cennika. Komentarz z progami zwrotu usuwamy, bo powtarzał to, co mówi kod.

**Przed (`BoxOffice.java`, cała klasa):**

```java
public final class BoxOffice {
    public BigDecimal sell(Ticket ticket) {
        return ticketPrice(ticket);
    }

    public BigDecimal refund(Ticket ticket, long hoursBeforeStart) {
        BigDecimal paid = ticketPrice(ticket);
        // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
        int percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
        BigDecimal refund = paid.multiply(BigDecimal.valueOf(percent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                .subtract(new BigDecimal("3.00"));
        return refund.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal ticketPrice(Ticket ticket) {
        BigDecimal base = switch (ticket.format()) {
            case "IMAX" -> new BigDecimal("40.00");
            case "3D" -> new BigDecimal("32.00");
            default -> new BigDecimal("25.00");
        };
        int discount = switch (ticket.type()) {
            case "STUDENT" -> 25;
            case "SENIOR" -> 30;
            case "CHILD" -> 40;
            default -> 0;
        };
        BigDecimal price = base.subtract(base.multiply(BigDecimal.valueOf(discount))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        if (ticket.start().getHour() < 12) {
            price = price.subtract(new BigDecimal("5.00"));
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Po (`BoxOffice.java`, cała klasa):**

```java
public final class BoxOffice {
    private static final BigDecimal REFUND_DEDUCTION = new BigDecimal("3.00");

    private final TicketPrice ticketPrice = new TicketPrice();

    public BigDecimal sell(Ticket ticket) {
        return ticketPrice.of(ticket);
    }

    public BigDecimal refund(Ticket ticket, long hoursBeforeStart) {
        BigDecimal paid = ticketPrice.of(ticket);
        int percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
        BigDecimal refund = paid.multiply(BigDecimal.valueOf(percent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                .subtract(REFUND_DEDUCTION);
        return refund.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Po (`TicketPrice.java`, nowa klasa):**

```java
public final class TicketPrice {
    private static final BigDecimal MORNING_DISCOUNT = new BigDecimal("5.00");

    public BigDecimal of(Ticket ticket) {
        BigDecimal base = basePrice(ticket.format());
        BigDecimal price = base.subtract(base.multiply(BigDecimal.valueOf(discountPercent(ticket.type())))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        if (ticket.start().getHour() < 12) {
            price = price.subtract(MORNING_DISCOUNT);
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal basePrice(String format) {
        return switch (format) {
            case "IMAX" -> new BigDecimal("40.00");
            case "3D" -> new BigDecimal("32.00");
            default -> new BigDecimal("25.00");
        };
    }

    private int discountPercent(String type) {
        return switch (type) {
            case "STUDENT" -> 25;
            case "SENIOR" -> 30;
            case "CHILD" -> 40;
            default -> 0;
        };
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** reguła ceny ma nazwę w języku problemu i jednego właściciela (cennik). `BoxOffice` zna już tylko własną wiedzę: regulamin zwrotów.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh diff m3/s01 3 4`

### Rozwiązanie i uzasadnienie

`step4/TicketPrice` to jedyna reprezentacja wiedzy "ile kosztuje bilet". Scalenie było uzasadnione od razu, bez czekania na trzecią kopię: dwie kopie tej samej reguły to już ryzyko niezgodnej zmiany. Reguła trzech pomaga poczekać na właściwy kształt abstrakcji, ale nie definiuje DRY.

### Pułapki

- Szukanie duplikacji po tekście: IDE nie znalazło tej kopii, bo była inaczej napisana.
- Scalanie bez testu równoważności - jeśli kopie już się różniły, "cicho" zmieniamy zachowanie.
- Przeniesienie do `TicketPrice` także reguł zwrotu - to inna wiedza z innym właścicielem.

### Pytanie do sali

Gdzie w waszym systemie ta sama reguła żyje w SQL, w kodzie i w dokumentacji jednocześnie? Co jest jej autorytatywnym źródłem?

## Scena s02. Podobieństwo to nie duplikacja

**Temat ze slajdów:** 3.1. Podobny kod to jeszcze nie ta sama wiedza
**Pakiet:** `pl.training.workshop.m3.s02_similarity` · **Test:** `scripts/warsztat.sh test m3/s02`
**Czas:** ~10 min

### W skrócie

**Co robimy:** Klasa `ServiceFee` scala opłatę rezerwacyjną online i potrącenie przy zwrocie tylko dlatego, że obie wyglądają jak "kwota razy liczba sztuk". Wklejamy wspólny kod z powrotem do obu wywołujących, usuwamy martwe gałęzie i dajemy każdej kwocie stałą u jej właściciela.

**Zasada:** Podobny kod to jeszcze nie ta sama wiedza - rozstrzyga pytanie, czy dwie reguły zmieniają się razem i z tego samego powodu. Wspólna metoda dla niezależnych reguł tworzy fałszywą zależność, a chwilowe powtórzenie kodu jest bezpiecznym etapem ich rozdzielania.

**Efekt:** Marketing może zmienić opłatę rezerwacyjną bez ryzyka dla regulaminu zwrotów, a parametr `units = 1` znika. Płacimy za to dwiema podobnie wyglądającymi linijkami, co jest w porządku, bo kodują różną wiedzę.

### Co widzimy

Ktoś "zDRYował" dwie reguły, bo wyglądały tak samo ("stała kwota razy liczba sztuk"): opłatę rezerwacyjną online (2.00 za bilet, właściciel: sprzedaż online i marketing) i potrącenie przy zwrocie (3.00 za zwrot, właściciel: regulamin zwrotów). Powstała wspólna metoda z przełącznikiem, a `RefundDesk` musi podać `units = 1`, choć ten parametr pasuje tylko drugiej regule.

```java
public static BigDecimal of(Kind kind, int units) {
    BigDecimal perUnit = kind == Kind.ONLINE_BOOKING ? new BigDecimal("2.00") : new BigDecimal("3.00");
    return perUnit.multiply(BigDecimal.valueOf(units)).setScale(2, RoundingMode.HALF_UP);
}
```

### Krok 1: Inline Method - wspólny kod wraca do wywołujących

**Zmiany:**

1. Ciało metody `ServiceFee.of` wklejamy w oba miejsca, które ją wołają, i usuwamy samą metodę (Inline Method, ⌥⌘N, opcja "Inline all and remove the method").
2. W `OnlineCheckout` za parametr `kind` podstawiamy `ServiceFee.Kind.ONLINE_BOOKING`, a za `units` liczbę biletów. Warunek porównuje teraz stałą z nią samą, więc jest zawsze prawdziwy.
3. W `RefundDesk` za `kind` podstawiamy `ServiceFee.Kind.REFUND`, a za `units` liczbę 1. Tu warunek jest zawsze fałszywy.
4. W klasie `ServiceFee` zostaje samo wyliczenie `Kind`, bo warunki jeszcze się do niego odwołują.

**Przed (`OnlineCheckout.java`, metoda `total`):**

```java
public BigDecimal total(List<BigDecimal> ticketPrices) {
    BigDecimal tickets = ticketPrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    return tickets.add(ServiceFee.of(ServiceFee.Kind.ONLINE_BOOKING, ticketPrices.size()));
}
```

**Po (`OnlineCheckout.java`, metoda `total`):**

```java
public BigDecimal total(List<BigDecimal> ticketPrices) {
    BigDecimal tickets = ticketPrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    BigDecimal perUnit = ServiceFee.Kind.ONLINE_BOOKING == ServiceFee.Kind.ONLINE_BOOKING
            ? new BigDecimal("2.00") : new BigDecimal("3.00");
    return tickets.add(perUnit.multiply(BigDecimal.valueOf(ticketPrices.size()))
            .setScale(2, RoundingMode.HALF_UP));
}
```

**Przed (`RefundDesk.java`, metoda `refund`):**

```java
public BigDecimal refund(BigDecimal paidForTickets, int percent) {
    BigDecimal share = paidForTickets.multiply(BigDecimal.valueOf(percent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    // "1", bo potrącenie jest za zwrot, a nie za bilet - parametr pasuje tylko drugiej regule
    return share.subtract(ServiceFee.of(ServiceFee.Kind.REFUND, 1)).max(BigDecimal.ZERO.setScale(2));
}
```

**Po (`RefundDesk.java`, metoda `refund`):**

```java
public BigDecimal refund(BigDecimal paidForTickets, int percent) {
    BigDecimal share = paidForTickets.multiply(BigDecimal.valueOf(percent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    BigDecimal perUnit = ServiceFee.Kind.REFUND == ServiceFee.Kind.ONLINE_BOOKING
            ? new BigDecimal("2.00") : new BigDecimal("3.00");
    BigDecimal fee = perUnit.multiply(BigDecimal.valueOf(1)).setScale(2, RoundingMode.HALF_UP);
    return share.subtract(fee).max(BigDecimal.ZERO.setScale(2));
}
```

**Przed (`ServiceFee.java`, wspólna metoda z przełącznikiem):**

```java
public final class ServiceFee {
    public enum Kind { ONLINE_BOOKING, REFUND }

    private ServiceFee() {
    }

    public static BigDecimal of(Kind kind, int units) {
        BigDecimal perUnit = kind == Kind.ONLINE_BOOKING ? new BigDecimal("2.00") : new BigDecimal("3.00");
        return perUnit.multiply(BigDecimal.valueOf(units)).setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Po (`ServiceFee.java`, zostało samo wyliczenie):**

```java
public final class ServiceFee {
    public enum Kind { ONLINE_BOOKING, REFUND }

    private ServiceFee() {
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m3/s02` - 16 testów zielonych.
**Co powiedzieć:** chwilowo mamy więcej powtórzonego kodu - i to jest w porządku. Powtórzenie kodu to bezpieczny etap rozdzielania fałszywie scalonej wiedzy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s02 0 1`

### Krok 2: Simplify - usuń martwe gałęzie

**Zmiany:**

1. W `OnlineCheckout` warunek jest zawsze prawdziwy, więc zostawiamy tylko kwotę 2.00 (⌥⏎ "Simplify").
2. W `RefundDesk` warunek jest zawsze fałszywy, więc zostawiamy tylko kwotę 3.00. Znika też mnożenie przez 1, które nie miało znaczenia dla zwrotu.
3. Usuwamy zaokrąglanie opłaty `setScale(2, ...)`, bo obie kwoty mają już dwa miejsca po przecinku. Zaokrąglanie procentu zwrotu w `share` zostaje.
4. Usuwamy klasę `ServiceFee`, bo nikt jej już nie używa (Safe Delete, ⌘⌦).

**Przed (`OnlineCheckout.java`, metoda `total`):**

```java
public BigDecimal total(List<BigDecimal> ticketPrices) {
    BigDecimal tickets = ticketPrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    BigDecimal perUnit = ServiceFee.Kind.ONLINE_BOOKING == ServiceFee.Kind.ONLINE_BOOKING
            ? new BigDecimal("2.00") : new BigDecimal("3.00");
    return tickets.add(perUnit.multiply(BigDecimal.valueOf(ticketPrices.size()))
            .setScale(2, RoundingMode.HALF_UP));
}
```

**Po (`OnlineCheckout.java`, metoda `total`):**

```java
public BigDecimal total(List<BigDecimal> ticketPrices) {
    BigDecimal tickets = ticketPrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    return tickets.add(new BigDecimal("2.00").multiply(BigDecimal.valueOf(ticketPrices.size())));
}
```

**Przed (`RefundDesk.java`, metoda `refund`):**

```java
public BigDecimal refund(BigDecimal paidForTickets, int percent) {
    BigDecimal share = paidForTickets.multiply(BigDecimal.valueOf(percent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    BigDecimal perUnit = ServiceFee.Kind.REFUND == ServiceFee.Kind.ONLINE_BOOKING
            ? new BigDecimal("2.00") : new BigDecimal("3.00");
    BigDecimal fee = perUnit.multiply(BigDecimal.valueOf(1)).setScale(2, RoundingMode.HALF_UP);
    return share.subtract(fee).max(BigDecimal.ZERO.setScale(2));
}
```

**Po (`RefundDesk.java`, metoda `refund`):**

```java
public BigDecimal refund(BigDecimal paidForTickets, int percent) {
    BigDecimal share = paidForTickets.multiply(BigDecimal.valueOf(percent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    return share.subtract(new BigDecimal("3.00")).max(BigDecimal.ZERO.setScale(2));
}
```

(plik `ServiceFee.java` usunięty)

**Uruchom:** test zielony.
**Co powiedzieć:** po uproszczeniu widać, że obie reguły nie miały ze sobą nic wspólnego poza kształtem wyrażenia.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s02 1 2`

### Krok 3: Extract Constant u właściciela reguły

**Zmiany:**

1. W `OnlineCheckout` kwota 2.00 staje się prywatną stałą `BOOKING_FEE_PER_TICKET` (Extract Constant, ⌥⌘C). Nazwa mówi, że opłata jest naliczana za każdy bilet.
2. W `RefundDesk` kwota 3.00 staje się prywatną stałą `REFUND_DEDUCTION` tym samym ruchem.
3. Stałe celowo nie trafiają do wspólnej klasy. Każda mieszka u właściciela swojej reguły i może zmienić się niezależnie od drugiej.

**Przed (`OnlineCheckout.java`, metoda `total`):**

```java
public BigDecimal total(List<BigDecimal> ticketPrices) {
    BigDecimal tickets = ticketPrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    return tickets.add(new BigDecimal("2.00").multiply(BigDecimal.valueOf(ticketPrices.size())));
}
```

**Po (`OnlineCheckout.java`, stała i metoda `total`):**

```java
private static final BigDecimal BOOKING_FEE_PER_TICKET = new BigDecimal("2.00");

public BigDecimal total(List<BigDecimal> ticketPrices) {
    BigDecimal tickets = ticketPrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    return tickets.add(BOOKING_FEE_PER_TICKET.multiply(BigDecimal.valueOf(ticketPrices.size())));
}
```

**Przed (`RefundDesk.java`, metoda `refund`):**

```java
public BigDecimal refund(BigDecimal paidForTickets, int percent) {
    BigDecimal share = paidForTickets.multiply(BigDecimal.valueOf(percent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    return share.subtract(new BigDecimal("3.00")).max(BigDecimal.ZERO.setScale(2));
}
```

**Po (`RefundDesk.java`, stała i metoda `refund`):**

```java
private static final BigDecimal REFUND_DEDUCTION = new BigDecimal("3.00");

public BigDecimal refund(BigDecimal paidForTickets, int percent) {
    BigDecimal share = paidForTickets.multiply(BigDecimal.valueOf(percent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    return share.subtract(REFUND_DEDUCTION).max(BigDecimal.ZERO.setScale(2));
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** każda stała ma nazwę w języku domeny i mieszka u swojego właściciela. Marketing może znieść opłatę rezerwacyjną w promocji, nie dotykając regulaminu zwrotów.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m3/s02 2 3`

### Rozwiązanie i uzasadnienie

Mamy dwie reguły, dwie stałe i dwóch właścicieli. Kod jest podobny, ale wiedza jest niezależna. Gdy dwa konteksty mają dziś podobną regułę, podobieństwo może być przypadkowe, dlatego najpierw trzeba ustalić relację między regułami, a dopiero potem decydować o wspólnym kodzie.

### Pułapki

- Wspólna metoda dla niezależnych reguł tworzy fałszywą zależność: zmiana jednej grozi zmianą drugiej.
- Parametr, który ma sens tylko dla jednego wywołującego (`units = 1`), to sygnał fałszywej abstrakcji.
- Odwrotny błąd: rozdzielenie reguły, która naprawdę jest jedna (s01).

### Pytanie do sali

Jakie pytanie zadać biznesowi, żeby rozstrzygnąć, czy dwie podobne reguły to jedna wiedza? (Podpowiedź: "czy zmieniają się razem i z tego samego powodu?")

## Scena s03. Fałszywa abstrakcja z flagami

**Temat ze slajdów:** 3.1. Podobny kod to jeszcze nie ta sama wiedza
**Pakiet:** `pl.training.workshop.m3.s03_falseabstraction` · **Test:** `scripts/warsztat.sh test m3/s03`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `Pricing.price` obsługuje bilety i karnety przez pięć parametrów, w tym flagi `boolean`, z których każdy wywołujący potrzebuje tylko części. Cofamy abstrakcję do obu kas, upraszczamy martwe gałęzie i sprawdzamy, czy zostało coś wspólnego.

**Zasada:** Fałszywa abstrakcja to wspólny kod, który łączy konteksty bez wspólnej wiedzy i rośnie przez kolejne flagi. Kolejność naprawy: zabezpiecz testami, przenieś kod z powrotem do kontekstów, a wydziel tylko tę wiedzę, która się potwierdzi.

**Efekt:** Zostają dwie proste klasy, a `PassCounter` nie wie nic o formatach i okularach. Wspólnej wiedzy nie było wcale, więc świadomie niczego nowego nie wydzielamy.

### Co widzimy

`Pricing.price` wycenia bilety i karnety (reguła sceny: karnet to 20.00 za wejście na seans 2D), sterowana flagami `boolean`. Kasa biletowa podaje `quantity = 1` i `pass = false`, kasa karnetów podaje format, poranek i okulary "na wszelki wypadek".

```java
public BigDecimal price(String format, int quantity, boolean pass,
                        boolean morning, boolean ownGlasses) {
    BigDecimal unit;
    if (pass) {
        unit = new BigDecimal("20.00");
    } else { /* format, poranek */ }
    if (format.equals("3D") && !ownGlasses && !pass) { /* okulary */ }
```

```java
return pricing.price("2D", entries, true, false, true);   // PassCounter
```

### Krok 1: Inline Method do obu wywołujących

**Zmiany:**

1. Ciało metody `Pricing.price` wklejamy do `TicketCounter.ticket` i `PassCounter.pass` (Inline Method, ⌥⌘N, opcja "Inline all and remove the method").
2. Argumenty, które w wywołaniu były stałymi, stają się zmiennymi lokalnymi na początku metody: w `TicketCounter` jest to `pass`, a w `PassCounter` `format`, `pass`, `morning` i `ownGlasses`. Dzięki temu widać, które parametry nigdy nie dotyczyły danego wywołującego.
3. Parametr `quantity` zastępuje liczba 1 w `TicketCounter` i parametr `entries` w `PassCounter`.
4. Usuwamy pustą klasę `Pricing` i pole `pricing` w obu kasach. Flagi na razie zostają, upraszczamy je w następnym kroku.

**Przed (`Pricing.java`, cała klasa, po kroku usunięta):**

```java
public final class Pricing {
    public BigDecimal price(String format, int quantity, boolean pass,
                            boolean morning, boolean ownGlasses) {
        BigDecimal unit;
        if (pass) {
            unit = new BigDecimal("20.00");
        } else {
            unit = switch (format) {
                case "IMAX" -> new BigDecimal("40.00");
                case "3D" -> new BigDecimal("32.00");
                default -> new BigDecimal("25.00");
            };
            if (morning) {
                unit = unit.subtract(new BigDecimal("5.00"));
            }
        }
        if (format.equals("3D") && !ownGlasses && !pass) {
            unit = unit.add(new BigDecimal("3.00"));
        }
        return unit.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Przed (`TicketCounter.java`, cała klasa):**

```java
public final class TicketCounter {
    private final Pricing pricing = new Pricing();

    public BigDecimal ticket(String format, boolean morning, boolean ownGlasses) {
        return pricing.price(format, 1, false, morning, ownGlasses);
    }
}
```

**Po (`TicketCounter.java`, cała klasa):**

```java
public final class TicketCounter {
    public BigDecimal ticket(String format, boolean morning, boolean ownGlasses) {
        boolean pass = false;
        BigDecimal unit;
        if (pass) {
            unit = new BigDecimal("20.00");
        } else {
            unit = switch (format) {
                case "IMAX" -> new BigDecimal("40.00");
                case "3D" -> new BigDecimal("32.00");
                default -> new BigDecimal("25.00");
            };
            if (morning) {
                unit = unit.subtract(new BigDecimal("5.00"));
            }
        }
        if (format.equals("3D") && !ownGlasses && !pass) {
            unit = unit.add(new BigDecimal("3.00"));
        }
        return unit.multiply(BigDecimal.valueOf(1)).setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Przed (`PassCounter.java`, cała klasa):**

```java
public final class PassCounter {
    private final Pricing pricing = new Pricing();

    public BigDecimal pass(int entries) {
        return pricing.price("2D", entries, true, false, true);
    }
}
```

**Po (`PassCounter.java`, cała klasa):**

```java
public final class PassCounter {
    public BigDecimal pass(int entries) {
        String format = "2D";
        boolean pass = true;
        boolean morning = false;
        boolean ownGlasses = true;
        BigDecimal unit;
        if (pass) {
            unit = new BigDecimal("20.00");
        } else {
            unit = switch (format) {
                case "IMAX" -> new BigDecimal("40.00");
                case "3D" -> new BigDecimal("32.00");
                default -> new BigDecimal("25.00");
            };
            if (morning) {
                unit = unit.subtract(new BigDecimal("5.00"));
            }
        }
        if (format.equals("3D") && !ownGlasses && !pass) {
            unit = unit.add(new BigDecimal("3.00"));
        }
        return unit.multiply(BigDecimal.valueOf(entries)).setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m3/s03` - 18 testów zielonych.
**Co powiedzieć:** najpierw cofamy abstrakcję, dopiero potem myślimy, czy jest w tym kodzie coś naprawdę wspólnego.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s03 0 1`

### Krok 2: Inline Variable i Simplify - martwe gałęzie znikają

**Zmiany:**

1. W `TicketCounter` wstawiamy wartość zmiennej `pass` w miejsca użycia (Inline Variable, ⌥⌘N). Gałąź karnetu i warunek `!pass` okazują się zbędne i znikają (⌥⏎ "Simplify"). Zmienna `unit` zmienia nazwę na `price`.
2. W `PassCounter` robimy to samo z `format`, `pass`, `morning` i `ownGlasses`. Zostaje tylko cena wejścia pomnożona przez liczbę wejść.
3. Stałym kwotom nadajemy nazwy (Extract Constant, ⌥⌘C): `MORNING_DISCOUNT` i `GLASSES_3D` w `TicketCounter` oraz `PRICE_PER_ENTRY` w `PassCounter`.
4. Usuwamy mnożenie przez 1 i końcowe zaokrąglanie, bo wszystkie kwoty mają już dwa miejsca po przecinku, a liczby wejść są całkowite.

**Przed (`TicketCounter.java`, cała klasa):**

```java
public final class TicketCounter {
    public BigDecimal ticket(String format, boolean morning, boolean ownGlasses) {
        boolean pass = false;
        BigDecimal unit;
        if (pass) {
            unit = new BigDecimal("20.00");
        } else {
            unit = switch (format) {
                case "IMAX" -> new BigDecimal("40.00");
                case "3D" -> new BigDecimal("32.00");
                default -> new BigDecimal("25.00");
            };
            if (morning) {
                unit = unit.subtract(new BigDecimal("5.00"));
            }
        }
        if (format.equals("3D") && !ownGlasses && !pass) {
            unit = unit.add(new BigDecimal("3.00"));
        }
        return unit.multiply(BigDecimal.valueOf(1)).setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Po (`TicketCounter.java`, cała klasa):**

```java
public final class TicketCounter {
    private static final BigDecimal MORNING_DISCOUNT = new BigDecimal("5.00");
    private static final BigDecimal GLASSES_3D = new BigDecimal("3.00");

    public BigDecimal ticket(String format, boolean morning, boolean ownGlasses) {
        BigDecimal price = switch (format) {
            case "IMAX" -> new BigDecimal("40.00");
            case "3D" -> new BigDecimal("32.00");
            default -> new BigDecimal("25.00");
        };
        if (morning) {
            price = price.subtract(MORNING_DISCOUNT);
        }
        if (format.equals("3D") && !ownGlasses) {
            price = price.add(GLASSES_3D);
        }
        return price;
    }
}
```

**Przed (`PassCounter.java`, cała klasa):**

```java
public final class PassCounter {
    public BigDecimal pass(int entries) {
        String format = "2D";
        boolean pass = true;
        boolean morning = false;
        boolean ownGlasses = true;
        BigDecimal unit;
        if (pass) {
            unit = new BigDecimal("20.00");
        } else {
            unit = switch (format) {
                case "IMAX" -> new BigDecimal("40.00");
                case "3D" -> new BigDecimal("32.00");
                default -> new BigDecimal("25.00");
            };
            if (morning) {
                unit = unit.subtract(new BigDecimal("5.00"));
            }
        }
        if (format.equals("3D") && !ownGlasses && !pass) {
            unit = unit.add(new BigDecimal("3.00"));
        }
        return unit.multiply(BigDecimal.valueOf(entries)).setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Po (`PassCounter.java`, cała klasa):**

```java
public final class PassCounter {
    private static final BigDecimal PRICE_PER_ENTRY = new BigDecimal("20.00");

    public BigDecimal pass(int entries) {
        return PRICE_PER_ENTRY.multiply(BigDecimal.valueOf(entries));
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** po rozdzieleniu okazuje się, że wspólnej wiedzy nie ma wcale - karnet nie wie nic o formatach i okularach. Nie wydzielamy nic nowego.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s03 1 2`

### Rozwiązanie i uzasadnienie

Zamiast jednej metody z pięcioma parametrami mamy dwie proste klasy. Kolejność naprawy była taka: najpierw testy (tutaj test równoważności), potem przeniesienie kodu z powrotem do obu kontekstów, a na końcu wydzielenie tylko potwierdzonej wspólnej wiedzy. W tej scenie takiej wiedzy nie było.

### Pułapki

- Dokładanie kolejnej flagi do fałszywej abstrakcji "bo już jest wspólna metoda".
- Rozdzielanie bez testów: przy flagach łatwo pomylić kolejność argumentów `boolean`.

### Pytanie do sali

Ile flag `boolean` ma najdłuższa metoda w waszym projekcie? Ilu wywołujących używa każdej kombinacji?

## Scena s04. DRY w testach i niezależna wyrocznia

**Temat ze slajdów:** 3.1. DRY dotyczy wiedzy, a nie tekstu
**Pakiet:** `pl.training.workshop.m3.s04_drytests` · **Test:** `scripts/warsztat.sh test m3/s04`
**Czas:** ~10 min

### W skrócie

**Co robimy:** Specyfikacja cen `TicketPriceSpecs` ma przypadki zaszyfrowane w napisach i liczy oczekiwaną cenę tym samym wzorem co produkcja. Najpierw nadajemy przypadkom czytelne nazwy, potem zastępujemy wyliczanie oczekiwania kwotami policzonymi ręcznie z regulaminu.

**Zasada:** DRY w testach obejmuje fabryki danych i wspólne helpery, ale nie oczekiwaną wartość: test liczący ją algorytmem produkcyjnym traci niezależną wyrocznię. DAMP oznacza, że każdy przypadek czyta się jak zdanie z regulaminu, nawet kosztem pewnego powtórzenia.

**Efekt:** Specyfikacja łapie błędną zniżkę studencką i mówi, który przypadek, jaka kwota oczekiwana i jaka faktyczna. Koszt: przy zmianie cennika kwoty w przykładach trzeba przeliczyć ręcznie - i to jest zamierzone.

### Co widzimy

Kod produkcyjny sceny (`Tariff`, `TicketPrice`) jest stabilny. Refaktoryzujemy specyfikację cen `TicketPriceSpecs` - w projekcie byłaby to klasa testowa JUnit, tu leży w `main`, żeby działał mechanizm start/stepN. Metoda `run` zwraca listę niespełnionych przypadków. Start jest "maksymalnie DRY": przypadki zaszyfrowane w stringach, a oczekiwana cena liczona z tej samej taryfy i tym samym wzorem co produkcja.

```java
private static final List<String> SPECS = List.of("IMAX N 20", "3D S 11", "2D E 18", "2D C 10");
...
BigDecimal base = price.tariff().basePrices().get(p[0]);
BigDecimal expected = base.subtract(discount)
        .subtract(start.getHour() < 12 ? new BigDecimal("5.00") : BigDecimal.ZERO);
```

### Krok 1: DAMP - nazwane przykłady zamiast szyfru

**Zmiany:**

1. Pętlę po zaszyfrowanych napisach `SPECS` zastępujemy w metodzie `run` czterema wywołaniami `check`. Każde podaje nazwę przypadku oraz jawny format, typ biletu i godzinę (zmiana ręczna).
2. Z metody `check` znika rozbijanie napisu i tłumaczenie liter na typy biletów, bo dane przychodzą wprost w parametrach.
3. Wyliczenie oczekiwanej ceny wydzielamy do metody `expectedFromTariff` (Extract Method, ⌥⌘M). Dzięki temu widać wprost, że test powtarza algorytm produkcyjny.
4. Metoda `check` nie zwraca już wartości logicznej. Sama dopisuje do listy `failures` komunikat z nazwą przypadku, ceną oczekiwaną i faktyczną.

**Przed (`TicketPriceSpecs.java`, cała klasa):**

```java
public final class TicketPriceSpecs {
    private static final List<String> SPECS = List.of("IMAX N 20", "3D S 11", "2D E 18", "2D C 10");

    public List<String> run(TicketPrice price) {
        List<String> failures = new ArrayList<>();
        for (String spec : SPECS) {
            if (!check(price, spec)) {
                failures.add(spec);
            }
        }
        return failures;
    }

    private boolean check(TicketPrice price, String spec) {
        String[] p = spec.split(" ");
        String type = switch (p[1]) {
            case "S" -> "STUDENT";
            case "E" -> "SENIOR";
            case "C" -> "CHILD";
            default -> "NORMAL";
        };
        LocalTime start = LocalTime.of(Integer.parseInt(p[2]), 0);
        BigDecimal base = price.tariff().basePrices().get(p[0]);
        BigDecimal discount = base.multiply(BigDecimal.valueOf(price.tariff().discountPercents().get(type)))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal expected = base.subtract(discount)
                .subtract(start.getHour() < 12 ? new BigDecimal("5.00") : BigDecimal.ZERO);
        return price.of(p[0], type, start).compareTo(expected) == 0;
    }
}
```

**Po (`TicketPriceSpecs.java`, cała klasa):**

```java
public final class TicketPriceSpecs {
    public List<String> run(TicketPrice price) {
        List<String> failures = new ArrayList<>();
        check(price, "normalny na wieczornym IMAX", "IMAX", "NORMAL", LocalTime.of(20, 0), failures);
        check(price, "student na porannym 3D", "3D", "STUDENT", LocalTime.of(11, 0), failures);
        check(price, "senior na wieczornym 2D", "2D", "SENIOR", LocalTime.of(18, 0), failures);
        check(price, "dziecko na porannym 2D", "2D", "CHILD", LocalTime.of(10, 0), failures);
        return failures;
    }

    private void check(TicketPrice price, String example, String format, String type, LocalTime start,
                       List<String> failures) {
        BigDecimal expected = expectedFromTariff(price.tariff(), format, type, start);
        BigDecimal actual = price.of(format, type, start);
        if (actual.compareTo(expected) != 0) {
            failures.add(example + ": oczekiwano " + expected + ", jest " + actual);
        }
    }

    private BigDecimal expectedFromTariff(Tariff tariff, String format, String type, LocalTime start) {
        BigDecimal base = tariff.basePrices().get(format);
        BigDecimal discount = base.multiply(BigDecimal.valueOf(tariff.discountPercents().get(type)))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal morning = start.getHour() < 12 ? new BigDecimal("5.00") : BigDecimal.ZERO;
        return base.subtract(discount).subtract(morning);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m3/s04` - zielono; test `step1IsReadableButStillBlindToTheBug` pokazuje, że z błędną taryfą (zniżka studencka 20% zamiast 25%) krok 1 nadal nic nie zgłasza.
**Co powiedzieć:** czytelność poprawiona, ale test wciąż jest kopią algorytmu. Jeśli algorytm jest zły, test jest zły tak samo.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s04 0 1`

### Krok 2: Jawna oczekiwana wartość - niezależna wyrocznia

**Zmiany:**

1. Metoda `check` dostaje nowy parametr `String expected` (Change Signature, ⌘F6).
2. W czterech wywołaniach wpisujemy kwoty policzone ręcznie z regulaminu: 40.00, 19.00, 17.50 i 10.00. Teraz oczekiwanie nie zależy od sprawdzanego kodu.
3. Usuwamy metodę `expectedFromTariff`, czyli kopię algorytmu produkcyjnego (Safe Delete, ⌘⌦).

**Przed (`TicketPriceSpecs.java`, cała klasa):**

```java
public final class TicketPriceSpecs {
    public List<String> run(TicketPrice price) {
        List<String> failures = new ArrayList<>();
        check(price, "normalny na wieczornym IMAX", "IMAX", "NORMAL", LocalTime.of(20, 0), failures);
        check(price, "student na porannym 3D", "3D", "STUDENT", LocalTime.of(11, 0), failures);
        check(price, "senior na wieczornym 2D", "2D", "SENIOR", LocalTime.of(18, 0), failures);
        check(price, "dziecko na porannym 2D", "2D", "CHILD", LocalTime.of(10, 0), failures);
        return failures;
    }

    private void check(TicketPrice price, String example, String format, String type, LocalTime start,
                       List<String> failures) {
        BigDecimal expected = expectedFromTariff(price.tariff(), format, type, start);
        BigDecimal actual = price.of(format, type, start);
        if (actual.compareTo(expected) != 0) {
            failures.add(example + ": oczekiwano " + expected + ", jest " + actual);
        }
    }

    private BigDecimal expectedFromTariff(Tariff tariff, String format, String type, LocalTime start) {
        BigDecimal base = tariff.basePrices().get(format);
        BigDecimal discount = base.multiply(BigDecimal.valueOf(tariff.discountPercents().get(type)))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal morning = start.getHour() < 12 ? new BigDecimal("5.00") : BigDecimal.ZERO;
        return base.subtract(discount).subtract(morning);
    }
}
```

**Po (`TicketPriceSpecs.java`, cała klasa):**

```java
public final class TicketPriceSpecs {
    public List<String> run(TicketPrice price) {
        List<String> failures = new ArrayList<>();
        check(price, "normalny na wieczornym IMAX", "IMAX", "NORMAL", LocalTime.of(20, 0), "40.00", failures);
        check(price, "student na porannym 3D", "3D", "STUDENT", LocalTime.of(11, 0), "19.00", failures);
        check(price, "senior na wieczornym 2D", "2D", "SENIOR", LocalTime.of(18, 0), "17.50", failures);
        check(price, "dziecko na porannym 2D", "2D", "CHILD", LocalTime.of(10, 0), "10.00", failures);
        return failures;
    }

    private void check(TicketPrice price, String example, String format, String type, LocalTime start,
                       String expected, List<String> failures) {
        BigDecimal actual = price.of(format, type, start);
        if (actual.compareTo(new BigDecimal(expected)) != 0) {
            failures.add(example + ": oczekiwano " + expected + ", jest " + actual);
        }
    }
}
```

**Uruchom:** test zielony; `step2CatchesBrokenStudentDiscount` pokazuje komunikat `student na porannym 3D: oczekiwano 19.00, jest 20.60`.
**Co powiedzieć:** wspólny helper `check` zostaje - współdzielenie fabryki przypadku i formatu komunikatu to dobre DRY w testach. Wyrocznia musi być niezależna od kodu, który sprawdza.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s04 1 2`

### Rozwiązanie i uzasadnienie

DAMP (Descriptive And Meaningful Phrases): każdy przypadek czyta się jak zdanie z regulaminu, oczekiwanie pochodzi z regulaminu, nie z taryfy. Kwoty policz na sali: 32.00 - 25% = 24.00, rano -5.00 = 19.00.

### Pułapki

- "Test sprawdza, czy kod robi to, co robi" - oczekiwanie liczone kodem produkcyjnym lub jego kopią.
- Przesadne DRY w testach: jeden parametryzowany helper z szyfrem zamiast czytelnych przykładów.
- Odwrotna skrajność: kopiowanie całego przygotowania danych w każdym teście zamiast fabryki.

### Pytanie do sali

W którym waszym teście oczekiwana wartość jest wyliczana, a nie wpisana? Co by się stało, gdyby wzór był zły?

## Scena s05. KISS - złożoność wprowadzona kontra istotna

**Temat ze slajdów:** 3.1. KISS: najprostsze rozwiązanie, które jest poprawne
**Pakiet:** `pl.training.workshop.m3.s05_kiss` · **Test:** `scripts/warsztat.sh test m3/s05`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `SeatCounter` wybiera rodzaj miejsc napisem i refleksją, a wolne miejsca liczy wyrażeniem regularnym. Zastępujemy to dwiema jawnymi metodami i zwykłą pętlą po znakach.

**Zasada:** KISS to najmniej złożone rozwiązanie, które poprawnie realizuje aktualne wymagania. Celuje w złożoność wprowadzoną (refleksja, sprytne mechanizmy), a złożoność istotną zostawia, tylko ją nazywa - nie myl go z najmniejszą liczbą linii.

**Efekt:** Literówka w rodzaju miejsc nie przejdzie kompilacji, a Find Usages znów pokazuje przepływ. Reguły istotne, jak miejsce zablokowane czy początek strefy VIP, zostają i pilnuje ich test.

### Co widzimy

`SeatCounter` liczy wolne miejsca w sali (`'.'` wolne, `'X'` zajęte, `'B'` zablokowane, `' '` przejście) oraz wolne miejsca VIP. Rodzaj miejsc wybierany jest stringiem i refleksją, a liczenie idzie przez wyrażenie regularne z nazwaną grupą. Metody `allRows` i `vipRows` są wołane tylko refleksją, więc dla IntelliJ wyglądają na nieużywane. Dlatego kod ucisza to ostrzeżenie adnotacją `@SuppressWarnings("unused")`, a to już sygnał, że przepływ jest ukryty.

```java
Method rows = getClass().getDeclaredMethod(kind + "Rows", Hall.class);
@SuppressWarnings("unchecked")
Stream<String> selected = (Stream<String>) rows.invoke(this, hall);
return selected.flatMap(row -> FREE.matcher(row).results().map(m -> m.group("seat"))).count();
```

### Krok 1: Replace Parameter with Explicit Methods

**Zmiany:**

1. Wywołania `free(hall, "all")` i `free(hall, "vip")` zastępujemy dwiema jawnymi metodami: `freeSeats` dla całej sali i `freeVipSeats` dla strefy VIP (zmiana ręczna).
2. Wybór rzędów z metod `allRows` i `vipRows` przechodzi do nowych metod, a samo liczenie do wspólnej metody `countFree`.
3. Usuwamy metodę `free` z refleksją, obsługę `ReflectiveOperationException` i wszystkie adnotacje `@SuppressWarnings`. Wyrażenie regularne na razie zostaje.

**Przed (`SeatCounter.java`, cała klasa):**

```java
public final class SeatCounter {
    private static final Pattern FREE = Pattern.compile("(?<seat>\\.)");

    public String summary(Hall hall) {
        return "wolne: " + free(hall, "all") + ", wolne VIP: " + free(hall, "vip");
    }

    long free(Hall hall, String kind) {
        try {
            Method rows = getClass().getDeclaredMethod(kind + "Rows", Hall.class);
            @SuppressWarnings("unchecked")
            Stream<String> selected = (Stream<String>) rows.invoke(this, hall);
            return selected.flatMap(row -> FREE.matcher(row).results().map(m -> m.group("seat"))).count();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("nieznany rodzaj miejsc: " + kind, e);
        }
    }

    @SuppressWarnings("unused") // wołane refleksją
    private Stream<String> allRows(Hall hall) {
        return hall.rows().stream();
    }

    @SuppressWarnings("unused") // wołane refleksją
    private Stream<String> vipRows(Hall hall) {
        return IntStream.rangeClosed(1, hall.rows().size())
                .filter(n -> n >= hall.vipFromRow())
                .mapToObj(n -> hall.rows().get(n - 1));
    }
}
```

**Po (`SeatCounter.java`, cała klasa):**

```java
public final class SeatCounter {
    private static final Pattern FREE = Pattern.compile("(?<seat>\\.)");

    public String summary(Hall hall) {
        return "wolne: " + freeSeats(hall) + ", wolne VIP: " + freeVipSeats(hall);
    }

    private long freeSeats(Hall hall) {
        return countFree(hall.rows().stream());
    }

    private long freeVipSeats(Hall hall) {
        return countFree(IntStream.rangeClosed(1, hall.rows().size())
                .filter(n -> n >= hall.vipFromRow())
                .mapToObj(n -> hall.rows().get(n - 1)));
    }

    private long countFree(Stream<String> rows) {
        return rows.flatMap(row -> FREE.matcher(row).results().map(m -> m.group("seat"))).count();
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m3/s05` - 12 testów zielonych.
**Co powiedzieć:** literówka w `"vip"` wybuchała dopiero w czasie działania programu; teraz nie przejdzie kompilacji. Przepływ znów widać w IDE, bo działa Find Usages (⌥F7).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s05 0 1`

### Krok 2: Substitute Algorithm - zwykłe pętle

**Zmiany:**

1. Nowa metoda `vipRows` oblicza indeks pierwszego rzędu VIP i zwraca fragment listy przez `subList`. `Math.clamp` pilnuje, żeby indeks nie wyszedł poza zakres rzędów.
2. Nowa metoda `freeIn` liczy wolne miejsca dwiema zwykłymi pętlami: po rzędach i po znakach w rzędzie. Zastępuje wyrażenie regularne z `countFree`.
3. Stała `FREE` jest teraz znakiem `'.'`, a nie wzorcem, więc wprost mówi, co znaczy wolne miejsce.
4. Metoda `summary` woła `freeIn` dla wszystkich rzędów i dla rzędów VIP. Metody `freeSeats`, `freeVipSeats` i `countFree` nie są już potrzebne i znikają.

**Przed (`SeatCounter.java`, cała klasa):**

```java
public final class SeatCounter {
    private static final Pattern FREE = Pattern.compile("(?<seat>\\.)");

    public String summary(Hall hall) {
        return "wolne: " + freeSeats(hall) + ", wolne VIP: " + freeVipSeats(hall);
    }

    private long freeSeats(Hall hall) {
        return countFree(hall.rows().stream());
    }

    private long freeVipSeats(Hall hall) {
        return countFree(IntStream.rangeClosed(1, hall.rows().size())
                .filter(n -> n >= hall.vipFromRow())
                .mapToObj(n -> hall.rows().get(n - 1)));
    }

    private long countFree(Stream<String> rows) {
        return rows.flatMap(row -> FREE.matcher(row).results().map(m -> m.group("seat"))).count();
    }
}
```

**Po (`SeatCounter.java`, cała klasa):**

```java
public final class SeatCounter {
    private static final char FREE = '.';

    public String summary(Hall hall) {
        return "wolne: " + freeIn(hall.rows()) + ", wolne VIP: " + freeIn(vipRows(hall));
    }

    private List<String> vipRows(Hall hall) {
        int firstVipIndex = Math.clamp(hall.vipFromRow() - 1, 0, hall.rows().size());
        return hall.rows().subList(firstVipIndex, hall.rows().size());
    }

    private int freeIn(List<String> rows) {
        int free = 0;
        for (String row : rows) {
            for (char seat : row.toCharArray()) {
                if (seat == FREE) {
                    free++;
                }
            }
        }
        return free;
    }
}
```

**Uruchom:** test zielony, także dla rzędu z `'B'` i przejściem.
**Co powiedzieć:** złożoność istotna zostaje (co to jest wolne miejsce, od którego rzędu VIP, obcięcie `vipFromRow` do zakresu), ale jest nazwana. Zniknęła tylko złożoność wprowadzona.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s05 1 2`

### Rozwiązanie i uzasadnienie

KISS to najmniej złożone rozwiązanie, które **poprawnie** realizuje wymagania. Test z zablokowanym miejscem i przejściem pilnuje, że uproszczenie nie zgubiło przypadku.

### Pułapki

- Uproszczenie, które pomija przypadek brzegowy (np. `'B'` liczone jako wolne) - "prostsze, ale błędne".
- Mylenie KISS z najmniejszą liczbą linii: jednolinijkowy regex jest krótszy, ale trudniejszy.

### Pytanie do sali

Jaki "sprytny" mechanizm (refleksja, adnotacje, konwencje nazw) w waszym kodzie ukrywa przepływ sterowania? Czy daje coś, czego nie da zwykłe wywołanie?

## Scena s06. YAGNI - silnik reguł dla dwóch reguł

**Temat ze slajdów:** 3.1. YAGNI: buduj dla dzisiejszej potrzeby
**Pakiet:** `pl.training.workshop.m3.s06_yagni` · **Test:** `scripts/warsztat.sh test m3/s06`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `TicketPricer` to silnik z rejestrem pluginów, konfiguracją napisem i kontekstem `Map` - dla dokładnie dwóch reguł. W trzech krokach usuwamy rejestr, zastępujemy mapę typowanymi danymi i wklejamy reguły do jednej klasy.

**Zasada:** YAGNI mówi, żeby nie budować zdolności potrzebnej tylko dla przewidywanego wymagania. Nie zabrania testów, refaktoryzacji ani nazwanych metod - to one pozwalają bezpiecznie odłożyć abstrakcję do chwili, gdy pojawi się realna potrzeba. To praktyczna wersja ostatniego odpowiedzialnego momentu: decyzję o mechanizmie rozszerzeń odkładamy, dopóki nie znamy jego kształtu, a usunięcie spekulacji jest drzwiami dwukierunkowymi.

**Efekt:** Z pięciu klas zostaje jedna z dwiema nazwanymi regułami, a literówka w nazwie reguły nie skompiluje się. Gdy przyjdzie trzecia reguła z innym właścicielem, abstrakcję trzeba będzie wprowadzić ponownie.

### Co widzimy

`TicketPricer` to spekulatywny silnik: rejestr pluginów, konfiguracja napisem `"morning,vip"`, priorytety i kontekst `Map<String, Object>`. Obsługuje dokładnie dwie reguły (poranek -5.00, VIP +10.00), które nie zależą od kolejności.

```java
Map<String, Object> context = new HashMap<>();
context.put("start", quote.start());
context.put("row", quote.row());
...
for (PricingRule rule : registry.resolve(activeRules)) {
    if (rule.appliesTo(context)) {
        price = rule.apply(context, price);
    }
}
```

Na żywo: zmień w konstruktorze `"morning,vip"` na `"morning,vlp"` i uruchom test - błąd konfiguracji wychodzi dopiero w runtime (`IllegalArgumentException: brak reguly: vlp`). Cofnij zmianę.

### Krok 1: Inline Class - rejestr pluginów znika

**Zmiany:**

1. W `TicketPricer` usuń pola `registry` i `activeRules` oraz oba konstruktory; w ich miejsce dodaj pole `rules` z listą `List.of(new MorningRule(), new VipRule())` i iteruj w pętli po `rules` (Inline Class). Dochodzi import `java.util.List`.
2. Usuń klasę `RuleRegistry` - nikt jej już nie woła.
3. Usuń metodę `priority()` z interfejsu `PricingRule` i z obu reguł (`MorningRule` zwracała 10, `VipRule` 20) - była potrzebna tylko do sortowania w rejestrze. Reszta tych trzech plików bez zmian.

**Przed (`TicketPricer.java`):**

```java
private final RuleRegistry registry;
private final String activeRules;

public TicketPricer() {
    this(RuleRegistry.withDefaults(), "morning,vip");
}

public TicketPricer(RuleRegistry registry, String activeRules) {
    this.registry = registry;
    this.activeRules = activeRules;
}
...
for (PricingRule rule : registry.resolve(activeRules)) {
```

**Po (`TicketPricer.java`, pole i cała metoda `price`; `basePrice` bez zmian):**

```java
private final List<PricingRule> rules = List.of(new MorningRule(), new VipRule());

public BigDecimal price(TicketQuote quote) {
    Map<String, Object> context = new HashMap<>();
    context.put("format", quote.format());
    context.put("start", quote.start());
    context.put("row", quote.row());
    context.put("vipFromRow", quote.vipFromRow());
    BigDecimal price = basePrice(quote.format());
    for (PricingRule rule : rules) {
        if (rule.appliesTo(context)) {
            price = rule.apply(context, price);
        }
    }
    return price.setScale(2, RoundingMode.HALF_UP);
}
```

**Uruchom:** `scripts/warsztat.sh test m3/s06` - 16 testów zielonych.
**Co powiedzieć:** konfiguracja napisem nie miała żadnego klienta. Teraz literówka w nazwie reguły nie skompiluje się.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s06 0 1`

### Krok 2: Change Signature - typowane dane zamiast mapy

**Zmiany:**

1. W interfejsie `PricingRule` zmień typ parametru `appliesTo` z `Map<String, Object>` na `TicketQuote`, a z `apply` usuń parametr kontekstu - zostaje samo `apply(BigDecimal price)` (Change Signature).
2. Popraw obie implementacje: rzutowania z mapy zastąp odczytami pól rekordu (`quote.start().getHour() < 12`, `quote.row() >= quote.vipFromRow()`).
3. W `TicketPricer.price` usuń budowanie mapy kontekstu i przekazuj `quote` wprost do `appliesTo`; z importów znikają `HashMap` i `Map`.

**Przed (`PricingRule.java`, cały plik):**

```java
import java.math.BigDecimal;
import java.util.Map;

public interface PricingRule {
    boolean appliesTo(Map<String, Object> context);

    BigDecimal apply(Map<String, Object> context, BigDecimal price);
}
```

**Po (`PricingRule.java`, cały plik):**

```java
import java.math.BigDecimal;

import pl.training.workshop.m3.s06_yagni.TicketQuote;

public interface PricingRule {
    boolean appliesTo(TicketQuote quote);

    BigDecimal apply(BigDecimal price);
}
```

**Przed (`MorningRule.java`, cały plik):**

```java
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Map;

/** Seans poranny -5.00. */
public final class MorningRule implements PricingRule {
    @Override
    public boolean appliesTo(Map<String, Object> context) {
        return ((LocalTime) context.get("start")).getHour() < 12;
    }

    @Override
    public BigDecimal apply(Map<String, Object> context, BigDecimal price) {
        return price.subtract(new BigDecimal("5.00"));
    }
}
```

**Po (`MorningRule.java`, cały plik):**

```java
import java.math.BigDecimal;

import pl.training.workshop.m3.s06_yagni.TicketQuote;

/** Seans poranny -5.00. */
public final class MorningRule implements PricingRule {
    @Override
    public boolean appliesTo(TicketQuote quote) {
        return quote.start().getHour() < 12;
    }

    @Override
    public BigDecimal apply(BigDecimal price) {
        return price.subtract(new BigDecimal("5.00"));
    }
}
```

**Przed (`VipRule.java`, cały plik):**

```java
import java.math.BigDecimal;
import java.util.Map;

/** Miejsce VIP +10.00. */
public final class VipRule implements PricingRule {
    @Override
    public boolean appliesTo(Map<String, Object> context) {
        return (int) context.get("row") >= (int) context.get("vipFromRow");
    }

    @Override
    public BigDecimal apply(Map<String, Object> context, BigDecimal price) {
        return price.add(new BigDecimal("10.00"));
    }
}
```

**Po (`VipRule.java`, cały plik):**

```java
import java.math.BigDecimal;

import pl.training.workshop.m3.s06_yagni.TicketQuote;

/** Miejsce VIP +10.00. */
public final class VipRule implements PricingRule {
    @Override
    public boolean appliesTo(TicketQuote quote) {
        return quote.row() >= quote.vipFromRow();
    }

    @Override
    public BigDecimal apply(BigDecimal price) {
        return price.add(new BigDecimal("10.00"));
    }
}
```

**Po (`TicketPricer.java`, cała metoda `price`; `basePrice` i pole `rules` bez zmian):**

```java
public BigDecimal price(TicketQuote quote) {
    BigDecimal price = basePrice(quote.format());
    for (PricingRule rule : rules) {
        if (rule.appliesTo(quote)) {
            price = rule.apply(price);
        }
    }
    return price.setScale(2, RoundingMode.HALF_UP);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** generyczny kontekst to typowa spekulacja "reguła może potrzebować czegokolwiek". Kompilator znów pilnuje nazw pól.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s06 1 2`

### Krok 3: Inline Class dla reguł, Safe Delete interfejsu

**Zmiany:**

1. Wklej ciała obu reguł do `TicketPricer`: pętlę po `rules` zastąp dwoma `if` z prywatnymi metodami `isMorning(quote)` i `isVip(quote)` (Inline Class).
2. Usuń klasy `MorningRule` i `VipRule` oraz interfejs `PricingRule` - nie mają już klientów; znika też pole `rules` i import `java.util.List`.
3. Kwoty -5.00 i +10.00 wyciągnij do stałych `MORNING_DISCOUNT` i `VIP_SURCHARGE` (Extract Constant).
4. Usuń końcowe `setScale(2, RoundingMode.HALF_UP)` - wszystkie kwoty mają już dwa miejsca po przecinku; znika import `java.math.RoundingMode`.

**Przed:**

```java
private final List<PricingRule> rules = List.of(new MorningRule(), new VipRule());

public BigDecimal price(TicketQuote quote) {
    BigDecimal price = basePrice(quote.format());
    for (PricingRule rule : rules) {
        if (rule.appliesTo(quote)) {
            price = rule.apply(price);
        }
    }
    return price.setScale(2, RoundingMode.HALF_UP);
}
```

**Po (stałe, `price` i nowe metody prywatne; `basePrice` bez zmian):**

```java
private static final BigDecimal MORNING_DISCOUNT = new BigDecimal("5.00");
private static final BigDecimal VIP_SURCHARGE = new BigDecimal("10.00");

public BigDecimal price(TicketQuote quote) {
    BigDecimal price = basePrice(quote.format());
    if (isMorning(quote)) {
        price = price.subtract(MORNING_DISCOUNT);
    }
    if (isVip(quote)) {
        price = price.add(VIP_SURCHARGE);
    }
    return price;
}

private boolean isMorning(TicketQuote quote) {
    return quote.start().getHour() < 12;
}

private boolean isVip(TicketQuote quote) {
    return quote.row() >= quote.vipFromRow();
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** YAGNI nie zabrania testów, nazwanych metod ani szwu testowego - cena liczona jest z danych wejściowych, bez zegara i stanu statycznego, więc każdą regułę łatwo sprawdzić. Gdy pojawi się trzecia reguła z innym właścicielem, wydzielimy abstrakcję wtedy.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m3/s06 2 3`

### Rozwiązanie i uzasadnienie

Przejdź z salą pięć pytań ze slajdu o YAGNI (3.1): aktualne wymaganie (2 reguły), nazwa w języku problemu (brak: "plugin", "registry"), czy upraszcza aktualny przypadek (nie), koszt usunięcia (niski - pokazaliśmy). Z pięciu klas została jedna.

### Pułapki

- "YAGNI, więc bez testów" - odwrotnie: testy i małe kroki pozwalają bezpiecznie odraczać decyzje.
- Usunięcie abstrakcji, która chroni aktualną, realną granicę (np. port do bazy) - to nie spekulacja.

### Pytanie do sali

Który mechanizm rozszerzeń w waszym systemie ma dziś jedną albo dwie implementacje? Jaki sygnał powiedziałby, że czas go wprowadzić ponownie?

## Scena s07. SRP - raport dla dwóch aktorów

**Temat ze slajdów:** 3.2. SRP: jeden aktor, jeden powód zmiany
**Pakiet:** `pl.training.workshop.m3.s07_srp` · **Test:** `scripts/warsztat.sh test m3/s07`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `DailyReport` składa raport dla księgowości i marketingu, a wspólny helper `revenue` sprawia, że zmiana dla jednego aktora cicho zmienia kwoty drugiego. Wydzielamy sekcje, rozdzielamy helper i tworzymy klasę na każdego aktora.

**Zasada:** SRP mówi, że moduł powinien odpowiadać przed jednym aktorem, czyli mieć jeden powód zmiany. To nie jest "klasa robi jedną rzecz" ani jedna metoda na klasę - klasa może mieć kilka metod, jeśli wszystkie zmieniają się dla tego samego aktora.

**Efekt:** Zmiana definicji hitu dotyka tylko `MarketingSection`, a zmiana stawki VAT tylko `AccountingSection`. Koszt: dwie identyczne dziś formuły, powtórzone świadomie, bo to kod, a nie wspólna wiedza.

### Co widzimy

`DailyReport.render` składa raport dla księgowości (przychód brutto i netto wg VAT 8% i 23%) i dla marketingu (hit dnia, liczba biletów). Obie części korzystają ze wspólnego helpera `revenue`. Gdy marketing poprosi "hit dnia licz bez baru", poprawka helpera po cichu zmieni też "Razem brutto" dla księgowości.

```java
private BigDecimal revenue(Sale sale) {
    return sale.ticketRevenue().add(sale.barRevenue());
}
...
total = total.add(revenue(sale));                              // księgowość
byTitle.merge(sale.title(), revenue(sale), BigDecimal::add);   // marketing
```

### Krok 1: Extract Method według aktora

**Zmiany:**

1. Blok oznaczony komentarzem `// księgowość` wydziel do metody `accountingSection(List<Sale> sales)` zwracającej `String`, z własnym `StringBuilder` (Extract Method).
2. To samo dla bloku `// marketing`: metoda `marketingSection(List<Sale> sales)`.
3. `render` skleja wyniki obu metod; komentarze znikają - zastąpiły je nazwy metod.

**Przed:**

```java
public String render(List<Sale> sales) {
    StringBuilder out = new StringBuilder();
    // księgowość
    BigDecimal tickets = new BigDecimal("0.00");
    BigDecimal bar = new BigDecimal("0.00");
    ...
    out.append("Razem brutto ").append(total).append('\n');
    // marketing
    out.append("MARKETING\n");
    ...
    return out.toString();
}
```

**Po (`render` i obie nowe metody; `revenue` i `net` bez zmian):**

```java
public String render(List<Sale> sales) {
    return accountingSection(sales) + marketingSection(sales);
}

private String accountingSection(List<Sale> sales) {
    StringBuilder out = new StringBuilder();
    BigDecimal tickets = new BigDecimal("0.00");
    BigDecimal bar = new BigDecimal("0.00");
    for (Sale sale : sales) {
        tickets = tickets.add(sale.ticketRevenue());
        bar = bar.add(sale.barRevenue());
    }
    out.append("KSIEGOWOSC\n");
    out.append("Bilety brutto ").append(tickets)
            .append(", netto ").append(net(tickets, 8)).append('\n');
    out.append("Bar brutto ").append(bar).append(", netto ").append(net(bar, 23)).append('\n');
    BigDecimal total = new BigDecimal("0.00");
    for (Sale sale : sales) {
        total = total.add(revenue(sale));
    }
    out.append("Razem brutto ").append(total).append('\n');
    return out.toString();
}

private String marketingSection(List<Sale> sales) {
    StringBuilder out = new StringBuilder();
    out.append("MARKETING\n");
    Map<String, BigDecimal> byTitle = new TreeMap<>();
    int sold = 0;
    for (Sale sale : sales) {
        byTitle.merge(sale.title(), revenue(sale), BigDecimal::add);
        sold += sale.tickets();
    }
    String hit = "brak";
    BigDecimal best = BigDecimal.ZERO;
    for (Map.Entry<String, BigDecimal> entry : byTitle.entrySet()) {
        if (entry.getValue().compareTo(best) > 0) {
            hit = entry.getKey() + " (" + entry.getValue() + ")";
            best = entry.getValue();
        }
    }
    out.append("Hit dnia: ").append(hit).append('\n');
    out.append("Sprzedanych biletow: ").append(sold).append('\n');
    return out.toString();
}
```

**Uruchom:** `scripts/warsztat.sh test m3/s07` - 12 testów zielonych (w tym remis tytułów i dzień bez sprzedaży).
**Co powiedzieć:** komentarze nazywały aktorów - teraz nazywają je metody. Helper `revenue` nadal wiąże oba światy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s07 0 1`

### Krok 2: Rozdziel wspólny helper według aktora

**Zmiany:**

1. Skopiuj metodę `revenue` i nazwij kopię `popularity` - identyczne ciało, inny właściciel.
2. W `marketingSection` zamień wywołanie `revenue(sale)` na `popularity(sale)`.
3. Obu metodom dodaj Javadoc z nazwą aktora-właściciela.

**Przed:**

```java
byTitle.merge(sale.title(), revenue(sale), BigDecimal::add);
...
private BigDecimal revenue(Sale sale) {
    return sale.ticketRevenue().add(sale.barRevenue());
}
```

**Po (zmieniona linia w `marketingSection` i oba helpery):**

```java
byTitle.merge(sale.title(), popularity(sale), BigDecimal::add);
...
/** Księgowość: przychód brutto seansu. */
private BigDecimal revenue(Sale sale) {
    return sale.ticketRevenue().add(sale.barRevenue());
}

/** Marketing: miara popularności filmu (dziś: bilety + bar). */
private BigDecimal popularity(Sale sale) {
    return sale.ticketRevenue().add(sale.barRevenue());
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** świadomie powtarzamy kod, nie wiedzę - dziś formuły są równe przypadkiem. To lekcja z DRY (slajd 3.1: dwie identyczne dziś formuły to nie duplikacja wiedzy) w kontekście SRP.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s07 1 2`

### Krok 3: Extract Class - klasa na aktora

**Zmiany:**

1. Utwórz klasę `AccountingSection` i przenieś do niej `accountingSection` (pod nazwą `render`) oraz `revenue` i `net` (Extract Class).
2. Utwórz klasę `MarketingSection` i przenieś do niej `marketingSection` (pod nazwą `render`) oraz `popularity`. Obie nowe klasy i ich metody `render` mają widoczność pakietową; ciała metod przenosisz bez zmian.
3. W `DailyReport` zostają tylko pola `accounting` i `marketing` oraz `render`, który skleja wyniki obu sekcji; z importów zostają tylko `java.util.List` i `Sale`.

**Przed (`DailyReport.java`, szkielet - ciała metod jak w kroku 2):**

```java
public final class DailyReport {
    public String render(List<Sale> sales) {
        return accountingSection(sales) + marketingSection(sales);
    }

    private String accountingSection(List<Sale> sales) { ... }

    private String marketingSection(List<Sale> sales) { ... }

    private BigDecimal revenue(Sale sale) { ... }

    private BigDecimal popularity(Sale sale) { ... }

    private BigDecimal net(BigDecimal gross, int vatPercent) { ... }
}
```

**Po (`DailyReport.java`, cały plik):**

```java
import java.util.List;

import pl.training.workshop.m3.s07_srp.Sale;

public final class DailyReport {
    private final AccountingSection accounting = new AccountingSection();
    private final MarketingSection marketing = new MarketingSection();

    public String render(List<Sale> sales) {
        return accounting.render(sales) + marketing.render(sales);
    }
}
```

**Po (`AccountingSection.java`, nowy plik):**

```java
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m3.s07_srp.Sale;

/** Aktor - księgowość. Zmienia się, gdy zmieniają się stawki VAT lub wymogi sprawozdań. */
final class AccountingSection {
    String render(List<Sale> sales) {
        StringBuilder out = new StringBuilder();
        BigDecimal tickets = new BigDecimal("0.00");
        BigDecimal bar = new BigDecimal("0.00");
        for (Sale sale : sales) {
            tickets = tickets.add(sale.ticketRevenue());
            bar = bar.add(sale.barRevenue());
        }
        out.append("KSIEGOWOSC\n");
        out.append("Bilety brutto ").append(tickets)
                .append(", netto ").append(net(tickets, 8)).append('\n');
        out.append("Bar brutto ").append(bar).append(", netto ").append(net(bar, 23)).append('\n');
        BigDecimal total = new BigDecimal("0.00");
        for (Sale sale : sales) {
            total = total.add(revenue(sale));
        }
        out.append("Razem brutto ").append(total).append('\n');
        return out.toString();
    }

    private BigDecimal revenue(Sale sale) {
        return sale.ticketRevenue().add(sale.barRevenue());
    }

    private BigDecimal net(BigDecimal gross, int vatPercent) {
        return gross.multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(100 + vatPercent), 2, RoundingMode.HALF_UP);
    }
}
```

**Po (`MarketingSection.java`, nowy plik):**

```java
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import pl.training.workshop.m3.s07_srp.Sale;

/** Aktor - marketing. Zmienia się, gdy marketing zmienia definicję "hitu". */
final class MarketingSection {
    String render(List<Sale> sales) {
        StringBuilder out = new StringBuilder();
        out.append("MARKETING\n");
        Map<String, BigDecimal> byTitle = new TreeMap<>();
        int sold = 0;
        for (Sale sale : sales) {
            byTitle.merge(sale.title(), popularity(sale), BigDecimal::add);
            sold += sale.tickets();
        }
        String hit = "brak";
        BigDecimal best = BigDecimal.ZERO;
        for (Map.Entry<String, BigDecimal> entry : byTitle.entrySet()) {
            if (entry.getValue().compareTo(best) > 0) {
                hit = entry.getKey() + " (" + entry.getValue() + ")";
                best = entry.getValue();
            }
        }
        out.append("Hit dnia: ").append(hit).append('\n');
        out.append("Sprzedanych biletow: ").append(sold).append('\n');
        return out.toString();
    }

    private BigDecimal popularity(Sale sale) {
        return sale.ticketRevenue().add(sale.barRevenue());
    }
}
```

**Uruchom:** test zielony - dokument identyczny co do znaku.
**Co powiedzieć:** `DailyReport` koordynuje, ale nie zna polityk. Zmiana definicji hitu dotyka tylko `MarketingSection`, zmiana stawki VAT tylko `AccountingSection`.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m3/s07 2 3`

### Rozwiązanie i uzasadnienie

Odpowiedzialność = aktor i jego powód zmiany, nie "jedna rzecz". `AccountingSection` ma trzy metody i to jest w porządku: wszystkie zmieniają się dla księgowości.

### Pułapki

- Dzielenie na klasy "po jednej metodzie" zamiast według aktora.
- Zostawienie wspólnego helpera między nowymi klasami (np. w klasie `ReportUtils`) - powrót do problemu.

### Pytanie do sali

Kto w waszej organizacji zgłasza zmiany do największej klasy w systemie? Ilu to różnych aktorów?

## Scena s08. OCP na wybranej osi - formaty seansu

**Temat ze slajdów:** 3.2. OCP: zamknij kod na jedną, wybraną oś zmian
**Pakiet:** `pl.training.workshop.m3.s08_ocp` · **Test:** `scripts/warsztat.sh test m3/s08`
**Czas:** ~10 min

### W skrócie

**Co robimy:** Wiedza o formatach seansu jest rozsiana po trzech `switch` na napisach, więc nowy format wymaga edycji wielu miejsc. Zamieniamy napisy na enum, przenosimy do niego dane formatów i dodajemy 4DX jedną linią.

**Zasada:** OCP to możliwość rozszerzenia wybranego zachowania bez modyfikowania stabilnej części. Zamyka się kod na jedną, realnie rosnącą oś zmian, nie na wszystkie naraz, a nie każdy `switch` łamie OCP - na enumie bez `default` bywa dobrym modelem zamkniętego zbioru.

**Efekt:** Dodanie formatu to zmiana tylko w `Format`, a `ScreeningOffer` nie zmienia się ani o znak. Na inne osie, na przykład nową dopłatę, klasa nadal nie jest zamknięta - i nie musi.

### Co widzimy

Wiedza o formatach (2D, 3D, IMAX) jest rozsiana po trzech `switch` na stringu: cena bazowa, okulary 3D, etykieta. Kino kupuje salę 4DX - trzeba edytować każdy `switch`, a zapomniany trafi do `default`.

```java
BigDecimal glasses = switch (format) {
    case "3D" -> ownGlasses ? BigDecimal.ZERO : new BigDecimal("3.00");
    default -> BigDecimal.ZERO;
};
```

### Krok 1: Replace Type Code with Enum

**Zmiany:**

1. Tworzymy `enum Format` ze stałymi `TWO_D`, `THREE_D` i `IMAX`. Każda przechowuje swój kod tekstowy, a metoda `parse` zamienia kod na stałą. Nieznany kod jest teraz odrzucany w jednym miejscu.
2. W `ScreeningOffer` metody `price` i `label` najpierw zamieniają kod na `Format`, a potem wszystkie trzy `switch` działają na enumie zamiast na napisach.
3. Usuwamy gałęzie `default`. Dzięki temu kompilator zgłosi błąd w każdym `switch`, który nie obsłuży nowej stałej.

**Przed (`ScreeningOffer.java`, cała klasa):**

```java
public final class ScreeningOffer {
    public BigDecimal price(String format, boolean ownGlasses) {
        BigDecimal base = switch (format) {
            case "2D" -> new BigDecimal("25.00");
            case "3D" -> new BigDecimal("32.00");
            case "IMAX" -> new BigDecimal("40.00");
            default -> throw new IllegalArgumentException("nieznany format: " + format);
        };
        BigDecimal glasses = switch (format) {
            case "3D" -> ownGlasses ? BigDecimal.ZERO : new BigDecimal("3.00");
            default -> BigDecimal.ZERO;
        };
        return base.add(glasses);
    }

    public String label(String format) {
        return switch (format) {
            case "2D" -> "2D";
            case "3D" -> "3D - okulary";
            case "IMAX" -> "IMAX - ekran laserowy";
            default -> throw new IllegalArgumentException("nieznany format: " + format);
        };
    }
}
```

**Po (`Format.java`, nowy plik):**

```java
public enum Format {
    TWO_D("2D"), THREE_D("3D"), IMAX("IMAX");

    private final String code;

    Format(String code) {
        this.code = code;
    }

    public static Format parse(String code) {
        for (Format format : values()) {
            if (format.code.equals(code)) {
                return format;
            }
        }
        throw new IllegalArgumentException("nieznany format: " + code);
    }
}
```

**Po (`ScreeningOffer.java`, cała klasa):**

```java
public final class ScreeningOffer {
    public BigDecimal price(String code, boolean ownGlasses) {
        Format format = Format.parse(code);
        BigDecimal base = switch (format) {
            case TWO_D -> new BigDecimal("25.00");
            case THREE_D -> new BigDecimal("32.00");
            case IMAX -> new BigDecimal("40.00");
        };
        BigDecimal glasses = switch (format) {
            case THREE_D -> ownGlasses ? BigDecimal.ZERO : new BigDecimal("3.00");
            case TWO_D, IMAX -> BigDecimal.ZERO;
        };
        return base.add(glasses);
    }

    public String label(String code) {
        return switch (Format.parse(code)) {
            case TWO_D -> "2D";
            case THREE_D -> "3D - okulary";
            case IMAX -> "IMAX - ekran laserowy";
        };
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m3/s08` - zielono.
**Co powiedzieć:** to jeszcze nie OCP, ale już bezpieczny, zamknięty zbiór: nowa stała enuma to błąd kompilacji w każdym `switch` bez `default`. Dla małego, stabilnego zbioru to często wystarcza.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s08 0 1`

### Krok 2: Dane zamiast gałęzi - wiedza przeniesiona do enuma

**Zmiany:**

1. Enum `Format` dostaje pola `basePrice`, `needsGlasses` i `label` z akcesorami, a każda stała podaje swoje wartości w konstruktorze. Liczby i teksty przechodzą tu z gałęzi `switch`.
2. Metoda `parse` się nie zmienia.
3. W `ScreeningOffer` każdy `switch` zastępujemy odczytem danych z obiektu `Format` (ręcznie; to odmiana Replace Conditional with Polymorphism, w której różnią się dane, a nie metody).
4. Dopłata za okulary staje się stałą `GLASSES` w `ScreeningOffer` (Extract Constant, ⌥⌘C), bo jest taka sama dla każdego formatu, który wymaga okularów.

**Przed (`Format.java`, cały enum):**

```java
public enum Format {
    TWO_D("2D"), THREE_D("3D"), IMAX("IMAX");

    private final String code;

    Format(String code) {
        this.code = code;
    }

    public static Format parse(String code) {
        for (Format format : values()) {
            if (format.code.equals(code)) {
                return format;
            }
        }
        throw new IllegalArgumentException("nieznany format: " + code);
    }
}
```

**Po (`Format.java`, cały enum):**

```java
public enum Format {
    TWO_D("2D", new BigDecimal("25.00"), false, "2D"),
    THREE_D("3D", new BigDecimal("32.00"), true, "3D - okulary"),
    IMAX("IMAX", new BigDecimal("40.00"), false, "IMAX - ekran laserowy");

    private final String code;
    private final BigDecimal basePrice;
    private final boolean needsGlasses;
    private final String label;

    Format(String code, BigDecimal basePrice, boolean needsGlasses, String label) {
        this.code = code;
        this.basePrice = basePrice;
        this.needsGlasses = needsGlasses;
        this.label = label;
    }

    public static Format parse(String code) {
        for (Format format : values()) {
            if (format.code.equals(code)) {
                return format;
            }
        }
        throw new IllegalArgumentException("nieznany format: " + code);
    }

    public BigDecimal basePrice() {
        return basePrice;
    }

    public boolean needsGlasses() {
        return needsGlasses;
    }

    public String label() {
        return label;
    }
}
```

**Przed (`ScreeningOffer.java`, cała klasa):**

```java
public final class ScreeningOffer {
    public BigDecimal price(String code, boolean ownGlasses) {
        Format format = Format.parse(code);
        BigDecimal base = switch (format) {
            case TWO_D -> new BigDecimal("25.00");
            case THREE_D -> new BigDecimal("32.00");
            case IMAX -> new BigDecimal("40.00");
        };
        BigDecimal glasses = switch (format) {
            case THREE_D -> ownGlasses ? BigDecimal.ZERO : new BigDecimal("3.00");
            case TWO_D, IMAX -> BigDecimal.ZERO;
        };
        return base.add(glasses);
    }

    public String label(String code) {
        return switch (Format.parse(code)) {
            case TWO_D -> "2D";
            case THREE_D -> "3D - okulary";
            case IMAX -> "IMAX - ekran laserowy";
        };
    }
}
```

**Po (`ScreeningOffer.java`, cała klasa):**

```java
public final class ScreeningOffer {
    private static final BigDecimal GLASSES = new BigDecimal("3.00");

    public BigDecimal price(String code, boolean ownGlasses) {
        Format format = Format.parse(code);
        BigDecimal glasses = format.needsGlasses() && !ownGlasses ? GLASSES : BigDecimal.ZERO;
        return format.basePrice().add(glasses);
    }

    public String label(String code) {
        return Format.parse(code).label();
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** `ScreeningOffer` jest zamknięta na oś "format seansu". Nie jest zamknięta na inne osie (nowa dopłata za fotel premium ją zmieni) - i nie musi.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s08 1 2`

### Krok 3: Nowy format 4DX - jedna linia

**Zmiany:**

1. W `Format` dopisujemy jedną nową stałą `FOUR_DX` z kodem, ceną 45.00, informacją o okularach i etykietą.
2. Klasy `ScreeningOffer` nie otwieramy. Odczyta cenę, okulary i etykietę nowego formatu tym samym kodem co dla pozostałych.

**Przed (`Format.java`, stałe enuma):**

```java
TWO_D("2D", new BigDecimal("25.00"), false, "2D"),
THREE_D("3D", new BigDecimal("32.00"), true, "3D - okulary"),
IMAX("IMAX", new BigDecimal("40.00"), false, "IMAX - ekran laserowy");
```

**Po (`Format.java`, stałe enuma):**

```java
TWO_D("2D", new BigDecimal("25.00"), false, "2D"),
THREE_D("3D", new BigDecimal("32.00"), true, "3D - okulary"),
IMAX("IMAX", new BigDecimal("40.00"), false, "IMAX - ekran laserowy"),
FOUR_DX("4DX", new BigDecimal("45.00"), true, "4DX - ruchome fotele");
```

(reszta `Format` i cała klasa `ScreeningOffer` bez zmian)

**Uruchom:** test zielony; `S08NewFormatTest` sprawdza 4DX: 48.00 bez własnych okularów, 45.00 z własnymi.
**Co powiedzieć:** `scripts/warsztat.sh diff m3/s08 2 3` pokazuje zmianę tylko w enumie - `ScreeningOffer` nie zmieniła się ani o znak. To jest OCP: rozszerzenie wybranego zachowania bez modyfikacji stabilnej części.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m3/s08 2 3`

### Rozwiązanie i uzasadnienie

Formaty to dane, więc enum z polami jest prostszy niż hierarchia klas. Polimorfizm klas opłaciłby się, gdyby formaty miały różne algorytmy (np. dynamiczną cenę 4DX), a nie różne liczby.

### Pułapki

- "Każdy `switch` łamie OCP" - `switch` na enumie bez `default` to często dobry model zamkniętego zbioru.
- Próba zamknięcia klasy na wszystkie osie naraz: interfejsy dla dopłat, formatów, typów biletów "na zapas".

### Pytanie do sali

Która oś zmian w waszym systemie rośnie najszybciej? Czy kod jest zamknięty właśnie na nią?

## Scena s09. LSP i test kontraktowy

**Temat ze slajdów:** 3.2. LSP: podtyp dotrzymuje obietnic typu bazowego
**Pakiet:** `pl.training.workshop.m3.s09_lsp` · **Test:** `scripts/warsztat.sh test m3/s09`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `ReadOnlyHall` dziedziczy po `Hall`, ale na `reserve` rzuca wyjątek, więc łamie kontrakt sali bazowej. Wydzielamy interfejs odczytu `SeatMap` i zastępujemy dziedziczenie delegacją.

**Zasada:** LSP wymaga, by podtyp dało się podstawić za typ bazowy bez zmiany zachowania: nie może wzmacniać warunków wstępnych ani osłabiać końcowych. Kompilator tego nie sprawdzi, dlatego ten sam test kontraktowy uruchamia się dla każdej implementacji, a `UnsupportedOperationException` ocenia się względem kontraktu typu bazowego.

**Efekt:** Sala archiwalna spełnia tylko kontrakt odczytu, który naprawdę obiecuje, a przekazanie jej do kasy kończy się błędem kompilacji zamiast wyjątkiem w czasie działania programu. Test daje dowody zgodności dla sprawdzonych stanów, nie formalny dowód.

### Co widzimy

`Hall` ma udokumentowany kontrakt `reserve`: wolne miejsce zostaje zajęte, `freeSeats()` maleje o 1, zajęte miejsce daje `IllegalStateException`. Kontrakt nie przewiduje odmowy. `ReadOnlyHall extends Hall` (plan zamkniętego seansu dla raportów) nadpisuje `reserve` rzucając `UnsupportedOperationException` - wzmacnia warunek wstępny do "nigdy".

```java
public class ReadOnlyHall extends Hall {
    @Override
    public void reserve(int seat) {
        throw new UnsupportedOperationException("sala archiwalna - tylko do odczytu");
    }
}
```

Pokaż `S09ContractTest`: ten sam zestaw sprawdzeń (`obeysReserveContract`) uruchamiany dla każdej implementacji. `readOnlyHallAsSubclassBreaksTheReserveContract` dokumentuje, że sala archiwalna go łamie.

### Krok 1: Extract Interface - rola odczytu

**Zmiany:**

1. Z klasy `Hall` wydzielamy interfejs `SeatMap` z rolą odczytu: `isFree`, `freeSeats` i `capacity` (Extract Interface). Metoda `reserve` celowo do niego nie trafia.
2. `Hall` implementuje `SeatMap`. Metody odczytu dostają adnotację `@Override`.
3. Metoda `OccupancyReport.describe` przyjmuje `SeatMap` zamiast `Hall`, bo raport tylko czyta plan miejsc (opcja "Use interface where possible"). Parametr nazywa się teraz `seats`.
4. `ReadOnlyHall` na razie się nie zmienia, więc wciąż dziedziczy po `Hall` i wciąż łamie jego kontrakt.

**Przed (`Hall.java`, nagłówek klasy i metody odczytu):**

```java
public class Hall {
    private final int capacity;
    private final Set<Integer> taken = new TreeSet<>();

    public boolean isFree(int seat) {
        return seat >= 1 && seat <= capacity && !taken.contains(seat);
    }

    public int freeSeats() {
        return capacity - taken.size();
    }

    public int capacity() {
        return capacity;
    }
}
```

**Po (`Hall.java`, nagłówek klasy i metody odczytu):**

```java
public class Hall implements SeatMap {
    private final int capacity;
    private final Set<Integer> taken = new TreeSet<>();

    @Override
    public boolean isFree(int seat) {
        return seat >= 1 && seat <= capacity && !taken.contains(seat);
    }

    @Override
    public int freeSeats() {
        return capacity - taken.size();
    }

    @Override
    public int capacity() {
        return capacity;
    }
}
```

(konstruktory i metoda `reserve` bez zmian)

**Po (`SeatMap.java`, nowy interfejs):**

```java
public interface SeatMap {
    boolean isFree(int seat);

    int freeSeats();

    int capacity();
}
```

**Przed (`OccupancyReport.java`, cała klasa):**

```java
public final class OccupancyReport {
    public String describe(Hall hall) {
        return "zajete " + (hall.capacity() - hall.freeSeats()) + " z " + hall.capacity();
    }
}
```

**Po (`OccupancyReport.java`, cała klasa):**

```java
public final class OccupancyReport {
    public String describe(SeatMap seats) {
        return "zajete " + (seats.capacity() - seats.freeSeats()) + " z " + seats.capacity();
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m3/s09` - zielono; kontrakt odczytu (`everySeatMapObeysTheReadContract`) spełniają obie sale.
**Co powiedzieć:** sala archiwalna jest doskonałym `SeatMap` - problemem nie jest ona, tylko dziedziczenie po typie, którego kontraktu nie spełnia.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s09 0 1`

### Krok 2: Replace Inheritance with Delegation

**Zmiany:**

1. `ReadOnlyHall` nie dziedziczy już po `Hall`, tylko implementuje `SeatMap` (Replace Inheritance with Delegation).
2. Dostaje prywatne pole `snapshot` typu `Hall`. Konstruktor tworzy w nim własną salę i rezerwuje w niej zajęte miejsca.
3. `isFree`, `freeSeats` i `capacity` delegują do tego pola. Nadpisana metoda `reserve`, która rzucała wyjątek, znika.
4. W `Hall` usuwamy chroniony konstruktor i oznaczamy klasę jako `final`, bo nie ma już podklas.

**Przed (`ReadOnlyHall.java`, cała klasa):**

```java
public class ReadOnlyHall extends Hall {
    public ReadOnlyHall(int capacity, Set<Integer> taken) {
        super(capacity, taken);
    }

    @Override
    public void reserve(int seat) {
        throw new UnsupportedOperationException("sala archiwalna - tylko do odczytu");
    }
}
```

**Po (`ReadOnlyHall.java`, cała klasa):**

```java
public final class ReadOnlyHall implements SeatMap {
    private final Hall snapshot;

    public ReadOnlyHall(int capacity, Set<Integer> taken) {
        this.snapshot = new Hall(capacity);
        taken.forEach(snapshot::reserve);
    }

    @Override
    public boolean isFree(int seat) {
        return snapshot.isFree(seat);
    }

    @Override
    public int freeSeats() {
        return snapshot.freeSeats();
    }

    @Override
    public int capacity() {
        return snapshot.capacity();
    }
}
```

**Przed (`Hall.java`, nagłówek, pola i konstruktory):**

```java
public class Hall implements SeatMap {
    private final int capacity;
    private final Set<Integer> taken = new TreeSet<>();

    public Hall(int capacity) {
        this.capacity = capacity;
    }

    protected Hall(int capacity, Set<Integer> alreadyTaken) {
        this.capacity = capacity;
        this.taken.addAll(alreadyTaken);
    }

}
```

**Po (`Hall.java`, nagłówek, pola i konstruktor):**

```java
public final class Hall implements SeatMap {
    private final int capacity;
    private final Set<Integer> taken = new TreeSet<>();

    public Hall(int capacity) {
        this.capacity = capacity;
    }

}
```

(pozostałe metody `Hall` bez zmian)

**Uruchom:** test zielony. Spróbuj na żywo przekazać `ReadOnlyHall` do `BoxOffice.sell` - kompilator odmówi.
**Co powiedzieć:** zamiast wyjątku w czasie działania programu mamy błąd kompilacji. Kontraktu `Hall` nie łamie już żadna klasa, bo sala archiwalna nie obiecuje rezerwacji.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s09 1 2`

### Rozwiązanie i uzasadnienie

Mamy teraz dwie role, dwa kontrakty i dwa testy kontraktowe. Test daje dowody zgodności dla sprawdzonych stanów, nie formalny dowód LSP. Alternatywa równie poprawna: osłabić kontrakt bazowy (np. `boolean canReserve()` w kontrakcie) - wtedy `UnsupportedOperationException` przestaje łamać LSP, ale każdy klient musi obsłużyć odmowę.

### Pułapki

- "Kompiluje się, więc jest podstawialne" - kompilator nie sprawdza kontraktów domenowych.
- Test kontraktowy uruchamiany tylko dla jednej implementacji.
- `instanceof ReadOnlyHall` w kasie jako "naprawa".

### Pytanie do sali

Które wasze klasy nadpisują metodę bazową tylko po to, żeby rzucić wyjątek? Jaki jest kontrakt typu bazowego i gdzie jest zapisany?

## Scena s10. ISP z perspektywy klienta

**Temat ze slajdów:** 3.2. ISP: interfejs według roli klienta
**Pakiet:** `pl.training.workshop.m3.s10_isp` · **Test:** `scripts/warsztat.sh test m3/s10`
**Czas:** ~8 min

### W skrócie

**Co robimy:** Gruby `CinemaAdminService` ma osiem metod, a każdy klient używa dwóch lub trzech - fake kasy musi implementować wszystkie. Wydzielamy interfejsy ról według klientów i usuwamy gruby interfejs.

**Zasada:** ISP mówi, że klient nie powinien zależeć od metod, których nie używa, więc interfejsy projektuje się według ról klientów. To nie znaczy "jedna metoda na interfejs" - rola może mieć kilka metod, jeśli jest spójna.

**Efekt:** Kasa zależy tylko od `TicketSales`, a jej fake ma dwie metody zamiast ośmiu. Sprzężenie z zapleczem nie znika - staje się zależnością od węższego, stabilniejszego kontraktu.

### Co widzimy

Gruby `CinemaAdminService` ma osiem metod. Kasa używa dwóch (`sellTicket`, `refundTicket`), raport dwóch, tablica seansów trzech, zmianę ceny woła tylko konfiguracja. Fake do testu kasy musi implementować wszystkie osiem.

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

### Krok 1: Extract Interface - po jednej roli na klienta

**Zmiany:**

1. Z `CinemaAdminService` wydzielamy trzy interfejsy, po jednym na klienta: `TicketSales` dla kasy, `SalesFigures` dla raportu i `ScreeningSchedule` dla tablicy seansów (Extract Interface, trzy razy).
2. Gruby interfejs rozszerza wszystkie trzy role i sam deklaruje już tylko `updateTicketPrice`. Dzięki temu `InMemoryBackOffice` nie wymaga zmian w tym kroku.
3. `CashDesk`, `RevenueReport` i `ScheduleBoard` przyjmują w konstruktorze swoją rolę zamiast grubego interfejsu (Change Signature, ⌘F6). Ich metody się nie zmieniają.

**Przed (`CinemaAdminService.java`, cały interfejs):**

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

**Po (`CinemaAdminService.java`, cały interfejs):**

```java
public interface CinemaAdminService extends TicketSales, SalesFigures, ScreeningSchedule {
    void updateTicketPrice(BigDecimal price);
}
```

**Po (`TicketSales.java`, nowy interfejs):**

```java
public interface TicketSales {
    String sellTicket(String title, int seat);

    String refundTicket(String ticketId);
}
```

**Po (`SalesFigures.java`, nowy interfejs):**

```java
public interface SalesFigures {
    BigDecimal dailyRevenue();

    int ticketsSold(String title);
}
```

**Po (`ScreeningSchedule.java`, nowy interfejs):**

```java
public interface ScreeningSchedule {
    void scheduleScreening(String title, LocalTime start);

    void cancelScreening(String title);

    List<String> screenings();
}
```

**Przed (`CashDesk.java`, pole i konstruktor):**

```java
private final CinemaAdminService backOffice;

public CashDesk(CinemaAdminService backOffice) {
    this.backOffice = backOffice;
}
```

**Po (`CashDesk.java`, pole i konstruktor):**

```java
private final TicketSales backOffice;

public CashDesk(TicketSales backOffice) {
    this.backOffice = backOffice;
}
```

**Przed (`RevenueReport.java`, pole i konstruktor):**

```java
private final CinemaAdminService backOffice;

public RevenueReport(CinemaAdminService backOffice) {
    this.backOffice = backOffice;
}
```

**Po (`RevenueReport.java`, pole i konstruktor):**

```java
private final SalesFigures backOffice;

public RevenueReport(SalesFigures backOffice) {
    this.backOffice = backOffice;
}
```

**Przed (`ScheduleBoard.java`, pole i konstruktor):**

```java
private final CinemaAdminService backOffice;

public ScheduleBoard(CinemaAdminService backOffice) {
    this.backOffice = backOffice;
}
```

**Po (`ScheduleBoard.java`, pole i konstruktor):**

```java
private final ScreeningSchedule backOffice;

public ScheduleBoard(ScreeningSchedule backOffice) {
    this.backOffice = backOffice;
}
```

(metody klientów i `InMemoryBackOffice` bez zmian)

**Uruchom:** `scripts/warsztat.sh test m3/s10` - zielono; `S10ClientFakeTest` porównuje fake grubego interfejsu (8 metod) z fake roli (2 metody).
**Co powiedzieć:** role nazwaliśmy z perspektywy klienta, nie implementacji. Zmiana harmonogramu nie wymusza już rekompilacji kasy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s10 0 1`

### Krok 2: Safe Delete grubego interfejsu

**Zmiany:**

1. `InMemoryBackOffice` implementuje wprost trzy role: `TicketSales`, `SalesFigures` i `ScreeningSchedule`, zamiast grubego interfejsu.
2. Metoda `updateTicketPrice` zostaje zwykłą metodą publiczną klasy, więc usuwamy z niej adnotację `@Override`.
3. Usuwamy `CinemaAdminService`, bo nikt już od niego nie zależy (Safe Delete, ⌘⌦).

**Przed (`CinemaAdminService.java`, cały interfejs, po kroku usunięty):**

```java
public interface CinemaAdminService extends TicketSales, SalesFigures, ScreeningSchedule {
    void updateTicketPrice(BigDecimal price);
}
```

**Przed (`InMemoryBackOffice.java`, nagłówek klasy i `updateTicketPrice`):**

```java
public final class InMemoryBackOffice implements CinemaAdminService {

    @Override
    public void updateTicketPrice(BigDecimal price) {
        this.ticketPrice = price;
    }
}
```

**Po (`InMemoryBackOffice.java`, nagłówek klasy i `updateTicketPrice`):**

```java
public final class InMemoryBackOffice implements TicketSales, SalesFigures, ScreeningSchedule {

    public void updateTicketPrice(BigDecimal price) {
        this.ticketPrice = price;
    }
}
```

(pola i pozostałe metody `InMemoryBackOffice` oraz klasy klientów bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** zmiana ceny nie dostała interfejsu - jej jedynym klientem jest konfiguracja, więc interfejs niczego by nie chronił.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s10 1 2`

### Rozwiązanie i uzasadnienie

Powstały trzy spójne role, a implementacja jest nadal jedna. Interfejs nie usunął sprzężenia kasy z zapleczem - zastąpił je sprzężeniem z węższym, stabilniejszym kontraktem.

### Pułapki

- ISP jako "jedna metoda na interfejs" - `TicketSales` ma dwie metody, bo to jedna spójna rola.
- Interfejs dla każdej klasy "bo mock" - łatwość mockowania nie dowodzi dobrego projektu.

### Pytanie do sali

Który wasz przypadek użycia dostaje `CrudRepository` (albo podobny gruby typ), a używa jednej metody?

## Scena s11. DIP - kierunek zależności kontra przepływ sterowania

**Temat ze slajdów:** 3.2. DIP: reguły biznesowe nie importują techniki
**Pakiet:** `pl.training.workshop.m3.s11_dip` · **Test:** `scripts/warsztat.sh test m3/s11`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Przypadek użycia `ConfirmReservation` sam tworzy klienta SMTP i zna protokół, więc import i wywołania biegną `app -> infra`. Wstrzykujemy zależność, nazywamy potrzebę polityki i wprowadzamy port `CustomerNotifier` z adapterem w `infra`.

**Zasada:** DIP mówi, że zależności źródłowe mają wskazywać od szczegółów ku polityce i abstrakcjom, a port nazywa potrzebę klienta, nie kształt technologii. DIP to nie dependency injection: wstrzyknięcie konkretnej klasy przez konstruktor wciąż wiąże politykę ze szczegółem.

**Efekt:** Sterowanie nadal płynie do `infra`, ale import odwrócił się na `infra -> app`, a politykę da się przetestować lambdą. Wystarczył ręczny `Main` jako composition root, bez kontenera DI.

### Co widzimy

Przypadek użycia `app.ConfirmReservation` sam tworzy klienta `infra.SmtpMailSender`, składa nagłówki MIME i interpretuje kody SMTP. Import i przepływ sterowania biegną w tę samą stronę: `app -> infra`. `Main` to composition root wariantu - test woła tylko `Main.confirmReservation()`.

```java
private final SmtpMailSender mail = new SmtpMailSender("smtp.kino.pl", 25);
...
String mime = "To: " + reservation.email() + "\r\nSubject: Rezerwacja\r\n\r\n" + message;
String reply = mail.send(reservation.email(), mime);
if (!reply.startsWith("250")) {
    throw new IllegalStateException("SMTP odrzucil: " + reply);
}
```

### Krok 1: Introduce Parameter - dependency injection

**Zmiany:**

1. W `ConfirmReservation` usuń inicjalizator pola `mail` - klasa dostaje `SmtpMailSender` przez nowy konstruktor (Introduce Parameter); metoda `confirm` bez zmian.
2. Tworzenie `new SmtpMailSender("smtp.kino.pl", 25)` przenieś do `Main`, który składa graf obiektów; w `Main` dochodzi import `infra.SmtpMailSender`.

**Przed (`app/ConfirmReservation.java` i `Main.java`):**

```java
public final class ConfirmReservation {
    private final SmtpMailSender mail = new SmtpMailSender("smtp.kino.pl", 25);
...
public static ConfirmReservation confirmReservation() {    // Main
    return new ConfirmReservation();
}
```

**Po (`app/ConfirmReservation.java`, pole i nowy konstruktor):**

```java
private final SmtpMailSender mail;

public ConfirmReservation(SmtpMailSender mail) {
    this.mail = mail;
}
```

**Po (`Main.java`):**

```java
public static ConfirmReservation confirmReservation() {
    return new ConfirmReservation(new SmtpMailSender("smtp.kino.pl", 25));
}
```

**Uruchom:** `scripts/warsztat.sh test m3/s11` - zielono.
**Co powiedzieć:** to jest DI, ale jeszcze nie DIP - `import ...infra.SmtpMailSender` nadal stoi w polityce. Test `step1AndStep2PolicyDependsOnInfrastructure` to potwierdza.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s11 0 1`

### Krok 2: Extract Method - nazwij potrzebę polityki

**Zmiany:**

1. Składanie wiadomości MIME, wywołanie `mail.send` i sprawdzenie kodu odpowiedzi wydziel do prywatnej metody `notifyCustomer(String email, String message)` (Extract Method).
2. `confirm` woła już tylko `notifyCustomer(reservation.email(), message)` - cała technologia siedzi w jednej metodzie.

**Przed:**

```java
String mime = "To: " + reservation.email() + "\r\nSubject: Rezerwacja\r\n\r\n" + message;
String reply = mail.send(reservation.email(), mime);
if (!reply.startsWith("250")) {
    throw new IllegalStateException("SMTP odrzucil: " + reply);
}
return "potwierdzono: " + reservation.email();
```

**Po (cała metoda `confirm` i nowa metoda):**

```java
public String confirm(Reservation reservation) {
    if (reservation.seats() < 1) {
        throw new IllegalArgumentException("rezerwacja bez miejsc");
    }
    String message = "Rezerwacja: " + reservation.title() + ", " + reservation.start()
            + ", miejsc: " + reservation.seats() + ". Zaplac w ciagu 15 minut.";
    notifyCustomer(reservation.email(), message);
    return "potwierdzono: " + reservation.email();
}

private void notifyCustomer(String email, String message) {
    String mime = "To: " + email + "\r\nSubject: Rezerwacja\r\n\r\n" + message;
    String reply = mail.send(email, mime);
    if (!reply.startsWith("250")) {
        throw new IllegalStateException("SMTP odrzucil: " + reply);
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** tak wygląda port, zanim stanie się interfejsem: potrzeba nazwana w języku problemu ("powiadom klienta"), a cała technologia w jednym miejscu. Nie robimy Extract Interface z `SmtpMailSender` - dostalibyśmy port `send(to, mime)`, czyli kształt technologii, nie potrzeby.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s11 1 2`

### Krok 3: Port po stronie polityki, adapter w infra

**Zmiany:**

1. W pakiecie `app` utwórz interfejs `CustomerNotifier` z metodą `notifyCustomer(String email, String message)` (Extract Interface).
2. W `infra` utwórz klasę `SmtpCustomerNotifier implements CustomerNotifier` i przenieś do niej ciało `notifyCustomer` wraz z polem `mail` (Move Method).
3. W `ConfirmReservation` zmień typ pola i parametru konstruktora na `CustomerNotifier` (pole nazwij `notifier`), w `confirm` wołaj `notifier.notifyCustomer(...)`, a prywatną metodę `notifyCustomer` usuń - import `infra` znika z polityki.
4. W `Main` złóż graf: `new ConfirmReservation(new SmtpCustomerNotifier(new SmtpMailSender("smtp.kino.pl", 25)))`; dochodzi import `infra.SmtpCustomerNotifier`.

**Przed (`app/ConfirmReservation.java`):**

```java
import pl.training.workshop.m3.s11_dip.step2.infra.SmtpMailSender;
...
private final SmtpMailSender mail;
...
private void notifyCustomer(String email, String message) {
    String mime = "To: " + email + "\r\nSubject: Rezerwacja\r\n\r\n" + message;
    String reply = mail.send(email, mime);
    if (!reply.startsWith("250")) {
        throw new IllegalStateException("SMTP odrzucil: " + reply);
    }
}
```

**Po (`app/CustomerNotifier.java`, nowy plik):**

```java
/**
 * Port wyjściowy należy do polityki i nazywa JEJ potrzebę ("powiadom klienta"),
 * a nie możliwości technologii (brak MIME, hosta, kodów SMTP).
 * Niepowodzenie: IllegalStateException - bez szczegółów protokołu w kontrakcie.
 */
public interface CustomerNotifier {
    void notifyCustomer(String email, String message);
}
```

**Po (`infra/SmtpCustomerNotifier.java`, nowy plik):**

```java
import pl.training.workshop.m3.s11_dip.step3.app.CustomerNotifier;

/** Adapter: implementuje port polityki (import infra -> app) i tłumaczy go na protokół SMTP. */
public final class SmtpCustomerNotifier implements CustomerNotifier {
    private final SmtpMailSender mail;

    public SmtpCustomerNotifier(SmtpMailSender mail) {
        this.mail = mail;
    }

    @Override
    public void notifyCustomer(String email, String message) {
        String mime = "To: " + email + "\r\nSubject: Rezerwacja\r\n\r\n" + message;
        String reply = mail.send(email, mime);
        if (!reply.startsWith("250")) {
            throw new IllegalStateException("SMTP odrzucil: " + reply);
        }
    }
}
```

**Po (`app/ConfirmReservation.java`, cały plik):**

```java
import pl.training.workshop.m3.s11_dip.Reservation;

public final class ConfirmReservation {
    private final CustomerNotifier notifier;

    public ConfirmReservation(CustomerNotifier notifier) {
        this.notifier = notifier;
    }

    public String confirm(Reservation reservation) {
        if (reservation.seats() < 1) {
            throw new IllegalArgumentException("rezerwacja bez miejsc");
        }
        String message = "Rezerwacja: " + reservation.title() + ", " + reservation.start()
                + ", miejsc: " + reservation.seats() + ". Zaplac w ciagu 15 minut.";
        notifier.notifyCustomer(reservation.email(), message);
        return "potwierdzono: " + reservation.email();
    }
}
```

**Po (`Main.java`):**

```java
public static ConfirmReservation confirmReservation() {
    return new ConfirmReservation(new SmtpCustomerNotifier(new SmtpMailSender("smtp.kino.pl", 25)));
}
```

**Uruchom:** test zielony; `stepsSendTheSameMimeMessage` potwierdza identyczny MIME, `step3PolicyIsTestableWithAHandWrittenFake` testuje politykę lambdą.
**Co powiedzieć:** sterowanie nadal płynie `app -> infra` (confirm woła notifier), ale zależność źródłowa odwróciła się: `infra -> app`. To jest DIP.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m3/s11 2 3`

### Rozwiązanie i uzasadnienie

Port należy do strony formułującej potrzebę. Adapter tłumaczy kody SMTP na błąd kontraktu (`IllegalStateException`), więc polityka nie zna protokołu. Kontener DI nie był potrzebny - wystarczył ręczny `Main`.

### Pułapki

- "Mamy `@Autowired`, więc mamy DIP" - krok 1 pokazuje, że nie.
- Port odbijający API technologii (`send(host, port, mime)`) - wymiana kanału na SMS i tak zmieni politykę.
- Wyjątek technologii (np. `SQLException`) w sygnaturze portu.

### Pytanie do sali

Narysujcie strzałki importów i strzałki wywołań dla jednego waszego przypadku użycia. W którym miejscu biegną w tę samą stronę przez granicę?

## Scena s12. Clean Architecture - use case, dane na granicy, composition root

**Temat ze slajdów:** 3.4. Przykład: kontroler, który robił wszystko; 9.4. Dwa typowe błędy w podziale na warstwy
**Pakiet:** `pl.training.workshop.m3.s12_cleanarchitecture` · **Test:** `scripts/warsztat.sh test m3/s12`
**Czas:** ~18 min

### W skrócie

**Co robimy:** `ReservationController` parsuje żądanie, liczy cenę, zapisuje wiersz i publikuje komunikat w jednej metodzie. W czterech krokach wydzielamy przypadek użycia, porty z adapterami, pakiety `app` i `adapter` oraz composition root.

**Zasada:** Clean Architecture to zasada, że polityka (przypadki użycia) nie zależy od mechanizmów: porty należą do strony formułującej potrzebę, granicę przekraczają proste rekordy, a composition root składa graf bez reguł biznesowych. Liczy się kierunek importów, a nie nazwy czterech folderów.

**Efekt:** Przypadek użycia testujemy bez HTTP i bazy, a kolejność zapis-powiadomienie jest jawną decyzją protokołu. Koszt to osiem typów więcej, uzasadniony dwoma realnymi efektami zewnętrznymi.

### Co widzimy

`ReservationController` obsługuje żądanie "HTTP" (`Map<String, String>`) i robi wszystko: parsuje parametry, liczy cenę (format + VIP), zapisuje wiersz `Object[]` w `RowStore`, publikuje komunikat w `Outbox`, buduje odpowiedź. `RowStore` i `Outbox` to stabilny "świat zewnętrzny" sceny. Test wchodzi przez `CinemaApplication.reservationController(db, outbox)` i porównuje odpowiedź, zapisane wiersze i komunikaty.

```java
String id;
try {
    id = db.insert(new Object[] {email, format, rows.size(), total});
} catch (IllegalStateException e) {
    return "503 " + e.getMessage();
}
outbox.publish("reservation-created", id + ";" + email + ";" + total);
return "201 " + id + " " + total;
```

### Krok 1: Extract Class - przypadek użycia jako jawna orkiestracja

**Zmiany:**

1. Utwórz rekordy `BookSeatsCommand(email, format, rows)` i `Booking(id, total)` - proste dane przekraczające granicę.
2. Wycenę, zapis i publikację wydziel z kontrolera do metody `execute`, a metodę przenieś do nowej klasy `BookSeats` z polami `db` i `outbox` (Extract Method, Move Method).
3. Walidację "brak miejsc" przenieś do `BookSeats.execute` jako `IllegalArgumentException`.
4. Kontroler tylko tłumaczy: parametry na `BookSeatsCommand`, wynik na "201 ...", a wyjątki na kody: `IllegalArgumentException` -> 400, `IllegalStateException` -> 503. Pola `db` i `outbox` zastępuje pole `bookSeats` (konstruktor sam składa `new BookSeats(db, outbox)` - do kroku 4), z importów znika `java.math.BigDecimal`. `CinemaApplication` bez zmian.

**Przed (`ReservationController.java`, druga połowa metody `handle`):**

```java
BigDecimal total = new BigDecimal("0.00");
for (int row : rows) {
    total = total.add(base);
    if (row >= 10) {
        total = total.add(new BigDecimal("10.00"));
    }
}
String id;
try {
    id = db.insert(new Object[] {email, format, rows.size(), total});
} catch (IllegalStateException e) {
    return "503 " + e.getMessage();
}
outbox.publish("reservation-created", id + ";" + email + ";" + total);
return "201 " + id + " " + total;
```

**Po (`BookSeatsCommand.java`, nowy plik):**

```java
import java.util.List;

/** Dane wejściowe przypadku użycia - prosty rekord, bez Map z HTTP. */
public record BookSeatsCommand(String email, String format, List<Integer> rows) {
    public BookSeatsCommand {
        rows = List.copyOf(rows);
    }
}
```

**Po (`Booking.java`, nowy plik):**

```java
import java.math.BigDecimal;

/** Wynik przypadku użycia. */
public record Booking(String id, BigDecimal total) {
}
```

**Po (`BookSeats.java`, nowy plik):**

```java
import java.math.BigDecimal;

import pl.training.workshop.m3.s12_cleanarchitecture.Outbox;
import pl.training.workshop.m3.s12_cleanarchitecture.RowStore;

/**
 * Przypadek użycia jako jawna orkiestracja jednego celu: wyceń, zapisz, powiadom.
 * Wciąż zna jednak wiersz Object[] i temat komunikatu (szczegóły techniczne).
 */
public final class BookSeats {
    private final RowStore db;
    private final Outbox outbox;

    public BookSeats(RowStore db, Outbox outbox) {
        this.db = db;
        this.outbox = outbox;
    }

    public Booking execute(BookSeatsCommand command) {
        if (command.rows().isEmpty()) {
            throw new IllegalArgumentException("brak miejsc");
        }
        BigDecimal total = price(command);
        String id = db.insert(
                new Object[] {command.email(), command.format(), command.rows().size(), total});
        outbox.publish("reservation-created", id + ";" + command.email() + ";" + total);
        return new Booking(id, total);
    }

    private BigDecimal price(BookSeatsCommand command) {
        BigDecimal base = switch (command.format()) {
            case "IMAX" -> new BigDecimal("40.00");
            case "3D" -> new BigDecimal("32.00");
            default -> new BigDecimal("25.00");
        };
        BigDecimal total = new BigDecimal("0.00");
        for (int row : command.rows()) {
            total = total.add(base);
            if (row >= 10) {
                total = total.add(new BigDecimal("10.00"));
            }
        }
        return total;
    }
}
```

**Po (`ReservationController.java`, pole, konstruktor i cała metoda `handle`):**

```java
private final BookSeats bookSeats;

public ReservationController(RowStore db, Outbox outbox) {
    this.bookSeats = new BookSeats(db, outbox);
}

public String handle(Map<String, String> params) {
    String email = params.get("email");
    if (email == null || email.isBlank()) {
        return "400 brak email";
    }
    List<Integer> rows = Arrays.stream(params.getOrDefault("rows", "").split(","))
            .filter(s -> !s.isBlank()).map(Integer::parseInt).toList();
    try {
        Booking booking = bookSeats.execute(
                new BookSeatsCommand(email, params.getOrDefault("format", "2D"), rows));
        return "201 " + booking.id() + " " + booking.total();
    } catch (IllegalArgumentException e) {
        return "400 " + e.getMessage();
    } catch (IllegalStateException e) {
        return "503 " + e.getMessage();
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m3/s12` - 22 testy zielone.
**Co powiedzieć:** przypadek użycia czyta się jak scenariusz: wyceń, zapisz, powiadom. Granicę przekraczają proste rekordy, nie `Map` z HTTP. Wciąż zna jednak kolumny tabeli i temat komunikatu.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s12 0 1`

### Krok 2: Porty zdefiniowane przez potrzebę, adaptery

**Zmiany:**

1. Dodaj rekord `NewReservation(email, format, seats, total)` - dane przekraczające granicę do zapisu.
2. Dodaj porty: interfejs `ReservationStore` z metodą `save(NewReservation)` i interfejs `BookingNotifier` z metodą `reservationCreated(id, reservation)` - nazwane potrzebą przypadku użycia.
3. Mapowanie na `Object[]` przenieś do adaptera `RowStoreReservationStore`, a publikację komunikatu do `OutboxBookingNotifier`.
4. `BookSeats` przyjmuje w konstruktorze porty zamiast `RowStore` i `Outbox` (pola `store` i `notifier`; znikają importy `Outbox` i `RowStore`); adaptery składa na razie kontroler (do kroku 4) - w jego konstruktorze zamień `new BookSeats(db, outbox)` na `new BookSeats(new RowStoreReservationStore(db), new OutboxBookingNotifier(outbox))`.

**Przed (`BookSeats.java`, pola, konstruktor i `execute`):**

```java
private final RowStore db;
private final Outbox outbox;

public BookSeats(RowStore db, Outbox outbox) {
    this.db = db;
    this.outbox = outbox;
}

public Booking execute(BookSeatsCommand command) {
    if (command.rows().isEmpty()) {
        throw new IllegalArgumentException("brak miejsc");
    }
    BigDecimal total = price(command);
    String id = db.insert(
            new Object[] {command.email(), command.format(), command.rows().size(), total});
    outbox.publish("reservation-created", id + ";" + command.email() + ";" + total);
    return new Booking(id, total);
}
```

**Po (`NewReservation.java`, nowy plik):**

```java
import java.math.BigDecimal;

/** Dane przekraczające granicę do portu zapisu - rekord, nie Object[]. */
public record NewReservation(String email, String format, int seats, BigDecimal total) {
}
```

**Po (`ReservationStore.java`, nowy plik):**

```java
/**
 * Port wyjściowy zdefiniowany przez potrzebę przypadku użycia.
 * Zwraca identyfikator; gdy nie da się zapisać - IllegalStateException.
 */
public interface ReservationStore {
    String save(NewReservation reservation);
}
```

**Po (`BookingNotifier.java`, nowy plik):**

```java
/** Port wyjściowy - "daj znać, że rezerwacja powstała". */
public interface BookingNotifier {
    void reservationCreated(String id, NewReservation reservation);
}
```

**Po (`RowStoreReservationStore.java`, nowy plik):**

```java
import pl.training.workshop.m3.s12_cleanarchitecture.RowStore;

/** Adapter wyjściowy - mapuje rekord na kolumny tabeli. */
public final class RowStoreReservationStore implements ReservationStore {
    private final RowStore db;

    public RowStoreReservationStore(RowStore db) {
        this.db = db;
    }

    @Override
    public String save(NewReservation reservation) {
        return db.insert(new Object[] {
                reservation.email(), reservation.format(), reservation.seats(), reservation.total()});
    }
}
```

**Po (`OutboxBookingNotifier.java`, nowy plik):**

```java
import pl.training.workshop.m3.s12_cleanarchitecture.Outbox;

/** Adapter wyjściowy - zna temat i format komunikatu. */
public final class OutboxBookingNotifier implements BookingNotifier {
    private final Outbox outbox;

    public OutboxBookingNotifier(Outbox outbox) {
        this.outbox = outbox;
    }

    @Override
    public void reservationCreated(String id, NewReservation reservation) {
        outbox.publish("reservation-created", id + ";" + reservation.email() + ";" + reservation.total());
    }
}
```

**Po (`BookSeats.java`, pola, konstruktor i `execute`; `price` bez zmian):**

```java
private final ReservationStore store;
private final BookingNotifier notifier;

public BookSeats(ReservationStore store, BookingNotifier notifier) {
    this.store = store;
    this.notifier = notifier;
}

public Booking execute(BookSeatsCommand command) {
    if (command.rows().isEmpty()) {
        throw new IllegalArgumentException("brak miejsc");
    }
    NewReservation reservation = new NewReservation(
            command.email(), command.format(), command.rows().size(), price(command));
    String id = store.save(reservation);
    notifier.reservationCreated(id, reservation);
    return new Booking(id, reservation.total());
}
```

**Po (`ReservationController.java`, konstruktor; reszta bez zmian):**

```java
public ReservationController(RowStore db, Outbox outbox) {
    this.bookSeats = new BookSeats(
            new RowStoreReservationStore(db), new OutboxBookingNotifier(outbox));
}
```

**Uruchom:** test zielony, także przypadek "baza niedostępna - brak powiadomienia".
**Co powiedzieć:** kolejność zapis -> powiadomienie to decyzja protokołu: błąd zapisu oznacza brak powiadomienia. Kolejność nie daje atomowości - w systemie rozproszonym potrzebny byłby outbox transakcyjny.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s12 1 2`

### Krok 3: Move Class - granica widoczna w pakietach

**Zmiany:**

1. Przenieś `BookSeats`, `BookSeatsCommand`, `Booking`, `NewReservation`, `ReservationStore` i `BookingNotifier` do nowego pakietu `app` (Move Class).
2. Przenieś `ReservationController`, `RowStoreReservationStore` i `OutboxBookingNotifier` do nowego pakietu `adapter` (Move Class).
3. Popraw importy u wszystkich klientów, także w `CinemaApplication` - adaptery importują `app`, nigdy odwrotnie. Konkretnie: `CinemaApplication` importuje `adapter.ReservationController`; `ReservationController` dodatkowo `app.BookSeats`, `app.BookSeatsCommand` i `app.Booking`; `RowStoreReservationStore` - `app.NewReservation` i `app.ReservationStore`; `OutboxBookingNotifier` - `app.BookingNotifier` i `app.NewReservation`. Poza pakietami i importami treść klas się nie zmienia.

**Przed:**

```text
step2/   BookSeats, BookSeatsCommand, Booking, NewReservation, ReservationStore,
         BookingNotifier, ReservationController, RowStoreReservationStore,
         OutboxBookingNotifier, CinemaApplication   (wszystko w jednym pakiecie)
```

**Po:**

```text
step3/app/       BookSeats, BookSeatsCommand, Booking, NewReservation, ReservationStore, BookingNotifier
step3/adapter/   ReservationController, RowStoreReservationStore, OutboxBookingNotifier
```

**Uruchom:** test zielony.
**Co powiedzieć:** `app` nie importuje niczego z `adapter`; adaptery importują `app`. Nazwy pakietów są drugorzędne - liczy się kierunek importów.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m3/s12 2 3`

### Krok 4: Composition root

**Zmiany:**

1. W konstruktorze kontrolera zastąp składanie `new BookSeats(...)` parametrem `BookSeats bookSeats` - tworzenie grafu przenosi się do `CinemaApplication` (Introduce Parameter).
2. Usuń z konstruktora kontrolera nieużywane już parametry `db` i `outbox` wraz z importami `RowStore` i `Outbox` (Change Signature).
3. `CinemaApplication.reservationController` składa cały graf: oba adaptery wyjściowe, przypadek użycia i kontroler; dochodzą importy `adapter.OutboxBookingNotifier`, `adapter.RowStoreReservationStore` i `app.BookSeats`.

**Przed (`adapter/ReservationController.java` i `CinemaApplication.java`):**

```java
public ReservationController(RowStore db, Outbox outbox) {
    this.bookSeats = new BookSeats(
            new RowStoreReservationStore(db), new OutboxBookingNotifier(outbox));
}
...
public static ReservationController reservationController(RowStore db, Outbox outbox) {
    return new ReservationController(db, outbox);                // CinemaApplication
}
```

**Po (`adapter/ReservationController.java`, konstruktor; `handle` bez zmian):**

```java
public ReservationController(BookSeats bookSeats) {
    this.bookSeats = bookSeats;
}
```

**Po (`CinemaApplication.java`):**

```java
public static ReservationController reservationController(RowStore db, Outbox outbox) {
    BookSeats bookSeats = new BookSeats(
            new RowStoreReservationStore(db), new OutboxBookingNotifier(outbox));
    return new ReservationController(bookSeats);
}
```

**Uruchom:** test zielony; pokaż `S12UseCaseTest`: przypadek użycia z lambdami zamiast adapterów, w tym `doesNotNotifyWhenSavingFails`.
**Co powiedzieć:** composition root zna wszystkie konkrety i nie zawiera reguł biznesowych. Podmiana bazy to zmiana tylko tutaj. Kontener DI nie jest potrzebny.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh diff m3/s12 3 4`

### Rozwiązanie i uzasadnienie

Przypadek użycia testowany bez HTTP i bazy, adaptery wymienialne w jednym miejscu, dane na granicy jako rekordy. Koszt: osiem typów więcej. Uzasadnia go to, że dwa efekty zewnętrzne i protokół ich kolejności już istnieją (pięć pytań ze slajdu o YAGNI, 3.1).

### Pułapki

- Kopiowanie szablonu czterech folderów bez sprawdzenia kierunku importów.
- Osobny model na każdej granicy "bo tak trzeba" - `NewReservation` ma sens, bo oddziela semantykę od `Object[]`.
- Reguły biznesowe w composition root albo w kontrolerze (np. walidacja miejsc w kontrolerze).

### Pytanie do sali

Czy wasz przypadek użycia da się uruchomić w teście bez frameworka webowego i bazy? Co trzeba by przenieść, żeby się dało?

## Scena s13. Automatyczna ochrona granicy i diagnostyka spójności

**Temat ze slajdów:** 3.3. Ukryj decyzję, która może się zmienić; 3.4. Popularne podejścia mają ten sam rdzeń
**Pakiet:** `pl.training.workshop.m3.s13_boundarycheck` · **Test:** `scripts/warsztat.sh test m3/s13`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Klasa domeny `ScreeningService` miesza politykę cenową z mapowaniem na wiersz bazy i importuje adapter oraz `java.sql`. Wydzielamy maper, przenosimy go do adaptera, a narzędzia `BoundaryRule` i `CohesionProbe` mierzą efekt po każdym kroku.

**Zasada:** Spójny moduł zmienia się z jednego powodu, a reguła zależności mówi, że domena nie importuje technologii - to dwa niezależne wymiary. Regułę architektury warto sprawdzać automatycznie przy każdym buildzie, a metryki takie jak LCOM4 traktować jako sygnał do rozmowy, nie wyrocznię.

**Efekt:** Domena jest wolna od `java.sql` i typów adaptera, a każda klasa ma LCOM4 równe 1. Skan importów jest słabą bramką - pełna nazwa klasy w kodzie przejdzie, więc silniejsze są ArchUnit, moduły Maven lub JPMS.

### Co widzimy

Dwa narzędzia bez bibliotek w pakiecie sceny: `BoundaryRule` (skanuje pliki `.java` w katalogu i zgłasza zakazane importy) oraz `CohesionProbe` (LCOM4: liczba grup metod połączonych wspólnym polem lub wywołaniem). Klasa domeny `ScreeningService` miesza politykę cenową z mapowaniem na wiersz bazy - importuje adapter i `java.sql`.

```java
import java.sql.Timestamp;

import pl.training.workshop.m3.s13_boundarycheck.start.adapter.ScreeningRow;

public final class ScreeningService {
    private final BigDecimal basePrice;
    private final BigDecimal morningDiscount;
    private final String table;
```

Uruchom test i pokaż wyjście konsoli: `s13 start - naruszenia granicy: [...]` i `s13 start - LCOM4 ScreeningService: Result[lcom4=2, groups=[fromRow, toRow, isMorning, price]]`. Test startu działa jak "zamrożone naruszenia" (FreezingArchRule w ArchUnit): znane są tolerowane, każde nowe jest czerwone.

### Krok 1: Extract Class - spójność

**Zmiany:**

1. Utwórz w pakiecie `domain` klasę `ScreeningRowMapper` i przenieś do niej pole `table` oraz metody `toRow` i `fromRow` z `ScreeningService` (Extract Class).
2. W `ScreeningService` zostaje sama polityka cenowa: pola `basePrice` i `morningDiscount`, metody `price` i `isMorning`; konstruktor traci parametr `table`.
3. Popraw composition root `CinemaApp`: tworzy `ScreeningService` i osobno `ScreeningRowMapper("screenings")`, a `toRow`/`fromRow` woła na maperze; dochodzi import `domain.ScreeningRowMapper`.

**Przed (`domain/ScreeningService.java`, cały plik):**

```java
import java.math.BigDecimal;
import java.sql.Timestamp;

import pl.training.workshop.m3.s13_boundarycheck.start.adapter.ScreeningRow;

public final class ScreeningService {
    private final BigDecimal basePrice;
    private final BigDecimal morningDiscount;
    private final String table;

    public ScreeningService(BigDecimal basePrice, BigDecimal morningDiscount, String table) {
        this.basePrice = basePrice;
        this.morningDiscount = morningDiscount;
        this.table = table;
    }

    public BigDecimal price(Screening screening) {
        return isMorning(screening) ? basePrice.subtract(morningDiscount) : basePrice;
    }

    private boolean isMorning(Screening screening) {
        return screening.start().getHour() < 12;
    }

    public ScreeningRow toRow(Screening screening) {
        return new ScreeningRow(table, screening.title(), Timestamp.valueOf(screening.start()));
    }

    public Screening fromRow(ScreeningRow row) {
        if (!row.table().equals(table)) {
            throw new IllegalArgumentException("obca tabela: " + row.table());
        }
        return new Screening(row.title(), row.start().toLocalDateTime());
    }
}
```

**Po (`domain/ScreeningService.java`, cały plik):**

```java
import java.math.BigDecimal;

/** Po Extract Class zostaje sama polityka cenowa (LCOM4 = 1) i żadnego importu technologii. */
public final class ScreeningService {
    private final BigDecimal basePrice;
    private final BigDecimal morningDiscount;

    public ScreeningService(BigDecimal basePrice, BigDecimal morningDiscount) {
        this.basePrice = basePrice;
        this.morningDiscount = morningDiscount;
    }

    public BigDecimal price(Screening screening) {
        return isMorning(screening) ? basePrice.subtract(morningDiscount) : basePrice;
    }

    private boolean isMorning(Screening screening) {
        return screening.start().getHour() < 12;
    }
}
```

**Po (`domain/ScreeningRowMapper.java`, nowy plik - wciąż w `domain`):**

```java
import java.sql.Timestamp;

import pl.training.workshop.m3.s13_boundarycheck.step1.adapter.ScreeningRow;

/**
 * Mapowanie na wiersz jako osobna, spójna klasa (LCOM4 = 1). Wciąż leży w domain,
 * więc test granicy nadal jest czerwony: spójność poprawiona, kierunek zależności jeszcze nie.
 */
public final class ScreeningRowMapper {
    private final String table;

    public ScreeningRowMapper(String table) {
        this.table = table;
    }

    public ScreeningRow toRow(Screening screening) {
        return new ScreeningRow(table, screening.title(), Timestamp.valueOf(screening.start()));
    }

    public Screening fromRow(ScreeningRow row) {
        if (!row.table().equals(table)) {
            throw new IllegalArgumentException("obca tabela: " + row.table());
        }
        return new Screening(row.title(), row.start().toLocalDateTime());
    }
}
```

**Przed (`CinemaApp.java`, metoda `describe`):**

```java
public static String describe(String title, LocalDateTime start) {
    ScreeningService service = new ScreeningService(
            new BigDecimal("25.00"), new BigDecimal("5.00"), "screenings");
    Screening screening = new Screening(title, start);
    ScreeningRow row = service.toRow(screening);
    return service.price(screening) + " | " + row + " | " + service.fromRow(row).equals(screening);
}
```

**Po (`CinemaApp.java`, metoda `describe`):**

```java
public static String describe(String title, LocalDateTime start) {
    ScreeningService service = new ScreeningService(new BigDecimal("25.00"), new BigDecimal("5.00"));
    ScreeningRowMapper mapper = new ScreeningRowMapper("screenings");
    Screening screening = new Screening(title, start);
    ScreeningRow row = mapper.toRow(screening);
    return service.price(screening) + " | " + row + " | " + mapper.fromRow(row).equals(screening);
}
```

**Uruchom:** `scripts/warsztat.sh test m3/s13` - zielono; LCOM4 obu klas = 1, ale `step1StillViolatesTheBoundaryButOnlyInTheMapper` pokazuje, że naruszenie granicy tylko się przeniosło.
**Co powiedzieć:** spójność i kierunek zależności to dwa różne wymiary. Wydzielenie klasy nie naprawia granicy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s13 0 1`

### Krok 2: Move Class do adaptera

**Zmiany:**

1. Przenieś `ScreeningRowMapper` z pakietu `domain` do pakietu `adapter` (Move Class).
2. W maperze dochodzi import `domain.Screening`, a znika import `adapter.ScreeningRow` (mapper leży teraz obok tej klasy); pola i metody bez zmian. Popraw też import mapera w `CinemaApp` (z `domain.ScreeningRowMapper` na `adapter.ScreeningRowMapper`) - reszta `CinemaApp` bez zmian.

**Przed:**

```java
package pl.training.workshop.m3.s13_boundarycheck.step1.domain;

import java.sql.Timestamp;

import pl.training.workshop.m3.s13_boundarycheck.step1.adapter.ScreeningRow;

public final class ScreeningRowMapper {
```

**Po:**

```java
package pl.training.workshop.m3.s13_boundarycheck.step2.adapter;

import java.sql.Timestamp;

import pl.training.workshop.m3.s13_boundarycheck.step2.domain.Screening;
```

**Uruchom:** test zielony; `step2DomainIsFreeOfTechnology` - lista naruszeń pusta.
**Co powiedzieć:** zależność biegnie teraz `adapter -> domain`. Reguła jest sprawdzana automatycznie przy każdym buildzie, a nie tylko na code review.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s13 1 2`

### Rozwiązanie i uzasadnienie

Domena bez `java.sql` i bez typów adaptera, każda klasa opisuje jedno pojęcie. `S13ToolsTest` sprawdza same narzędzia na stałych próbkach kodu.

### Pułapki

- `BoundaryRule` widzi tylko importy - pełna nazwa klasy w kodzie przejdzie. Silniejsze bramki: ArchUnit, osobne moduły Maven, JPMS (`module-info`), reguły w CI. Porównajcie ich siłę.
- LCOM4 to heurystyka na źródle (pola `private`, typy bez spacji, wcięcie 4 spacje) - sygnał do rozmowy, nie wyrocznia. Mała klasa nie musi być spójna, duża może być nierozdzielnym pojęciem.
- Wydzielenie klasy dodaje współpracownika i kontrakt - porównuj koszt zmiany przed i po.

### Pytanie do sali

Która reguła architektury w waszym projekcie istnieje tylko w głowach lub na wiki? Jak najtaniej zamienić ją w test?

## Scena s14. Wzorzec jako decyzja odwracalna

**Temat ze slajdów:** 3.5. Wzorzec jako kierunek refaktoryzacji; 6. Kiedy wzorzec się nie opłaca
**Pakiet:** `pl.training.workshop.m3.s14_reversiblepattern` · **Test:** `scripts/warsztat.sh test m3/s14`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Rozliczenie z dystrybutorem ma dwa modele w jednym `switch`, w tym festiwalowy z obcego systemu w groszach. Wprowadzamy Strategy z Adapterem, a gdy umowy festiwalowe wygasają, usuwamy wariant i cały wzorzec.

**Zasada:** Wzorzec to odpowiedź na konkretne siły (tu: dwa istniejące warianty i obcy interfejs), a nie kod do skopiowania. Strategy opłaca się dla rodziny wymiennych algorytmów, Adapter dla realnego tłumaczenia obcego modelu, a usunięcie wzorca jest równie poprawną refaktoryzacją jak jego wprowadzenie.

**Efekt:** Zachowanie świadomie się zmienia: umowy FESTIVAL są teraz odrzucane, a model procentowy liczy tak samo na każdym etapie. Zostaje prosta metoda bez interfejsu i mapy, którą w razie potrzeby rozbudujemy tymi samymi krokami w przód.

### Co widzimy

Rozliczenie z dystrybutorem ma dwa istniejące modele: procentowy (tydzień 1: 50%, 2: 40%, dalej 35%, minimalna gwarancja 500.00) i festiwalowy (stawka z obcego systemu `FestivalTariffClient`, w groszach jako `long`). Oba siedzą w jednym `switch`, konwersja jednostek jest wpleciona w logikę rozliczeń.

```java
case "FESTIVAL" -> {
    long cents = festival.weeklyFeeInCents(deal.title(), week);
    return BigDecimal.valueOf(cents, 2);
}
```

### Krok 1: Replace Conditional with Strategy (i Adapter dla obcego klienta)

**Zmiany:**

1. Powstaje nowy plik `SettlementModel.java`: interfejs z metodą `BigDecimal payout(Deal deal, int week, BigDecimal ticketRevenue)` - wspólny kontrakt modeli rozliczeń.
2. Powstaje nowy plik `PercentageModel.java`: gałąź `"PERCENT"` przenosimy do metody `payout` tej klasy, a kwota 500.00 staje się stałą `MINIMUM_GUARANTEE`.
3. Powstaje nowy plik `FestivalFeeAdapter.java`: implementacja `SettlementModel`, która dostaje `FestivalTariffClient` w konstruktorze i przejmuje gałąź `"FESTIVAL"` razem z konwersją groszy (`BigDecimal.valueOf(cents, 2)`).
4. W `DistributorSettlement` pole `festival` i cały `switch` znikają; serwis trzyma mapę `models` i wybiera z niej model, a dla nieznanego modelu rzuca ten sam wyjątek co start.

**Przed:**

```java
public BigDecimal payout(Deal deal, int week, BigDecimal ticketRevenue) {
    switch (deal.model()) {
        case "PERCENT" -> {
            int percent = week == 1 ? 50 : week == 2 ? 40 : 35;
            BigDecimal share = ticketRevenue.multiply(BigDecimal.valueOf(percent))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            return share.max(new BigDecimal("500.00"));
        }
        case "FESTIVAL" -> {
            long cents = festival.weeklyFeeInCents(deal.title(), week);
            return BigDecimal.valueOf(cents, 2);
        }
        default -> throw new IllegalArgumentException("nieznany model: " + deal.model());
    }
}
```

**Po (`SettlementModel.java`, nowy plik):**

```java
import java.math.BigDecimal;

import pl.training.workshop.m3.s14_reversiblepattern.Deal;

/** Strategy - wspólny kontrakt modeli rozliczeń. */
public interface SettlementModel {
    BigDecimal payout(Deal deal, int week, BigDecimal ticketRevenue);
}
```

**Po (`PercentageModel.java`, nowy plik):**

```java
import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m3.s14_reversiblepattern.Deal;

/** Procent od przychodu - tydzień 1: 50%, 2: 40%, dalej 35%; minimalna gwarancja 500.00. */
public final class PercentageModel implements SettlementModel {
    private static final BigDecimal MINIMUM_GUARANTEE = new BigDecimal("500.00");

    @Override
    public BigDecimal payout(Deal deal, int week, BigDecimal ticketRevenue) {
        int percent = week == 1 ? 50 : week == 2 ? 40 : 35;
        BigDecimal share = ticketRevenue.multiply(BigDecimal.valueOf(percent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return share.max(MINIMUM_GUARANTEE);
    }
}
```

**Po (`FestivalFeeAdapter.java`, nowy plik):**

```java
import java.math.BigDecimal;

import pl.training.workshop.m3.s14_reversiblepattern.Deal;
import pl.training.workshop.m3.s14_reversiblepattern.FestivalTariffClient;

/** Adapter - tłumaczy obcy interfejs (grosze w long) na kontrakt SettlementModel. */
public final class FestivalFeeAdapter implements SettlementModel {
    private final FestivalTariffClient client;

    public FestivalFeeAdapter(FestivalTariffClient client) {
        this.client = client;
    }

    @Override
    public BigDecimal payout(Deal deal, int week, BigDecimal ticketRevenue) {
        return BigDecimal.valueOf(client.weeklyFeeInCents(deal.title(), week), 2);
    }
}
```

**Po (`DistributorSettlement.java`):**

```java
import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m3.s14_reversiblepattern.Deal;
import pl.training.workshop.m3.s14_reversiblepattern.FestivalTariffClient;

public final class DistributorSettlement {
    private final Map<String, SettlementModel> models = Map.of(
            "PERCENT", new PercentageModel(),
            "FESTIVAL", new FestivalFeeAdapter(new FestivalTariffClient()));

    public BigDecimal payout(Deal deal, int week, BigDecimal ticketRevenue) {
        SettlementModel model = models.get(deal.model());
        if (model == null) {
            throw new IllegalArgumentException("nieznany model: " + deal.model());
        }
        return model.payout(deal, week, ticketRevenue);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m3/s14` - zielono; `step1AdapterPaysTheFestivalFeeConvertedFromCents` sprawdza 300.00 i 150.00.
**Co powiedzieć:** uzasadnienie to dwa **istniejące** warianty z różnymi właścicielami i obcy interfejs. Adapter ma realną pracę (konwersja jednostek), nie jest pustym przekazaniem 1:1.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s14 0 1`

### Krok 2: Wariant znika - Safe Delete adaptera

**Zmiany:**

1. Umowy festiwalowe wygasły: wpis `"FESTIVAL"` znika z mapy `models`.
2. Plik `FestivalFeeAdapter.java` znika - przed usunięciem upewniamy się, że klasa nie ma już żadnych użyć (bezpieczne usunięcie).
3. `SettlementModel` i `PercentageModel` zostają bez zmian - Strategy z jedną implementacją.

**Przed:**

```java
private final Map<String, SettlementModel> models = Map.of(
        "PERCENT", new PercentageModel(),
        "FESTIVAL", new FestivalFeeAdapter(new FestivalTariffClient()));
```

**Po:**

```java
private final Map<String, SettlementModel> models = Map.of(
        "PERCENT", new PercentageModel());
```

**Uruchom:** test zielony; `afterTheVariantIsGoneFestivalDealsAreRejected` - to świadoma zmiana zachowania, dlatego sprawdzana osobno, a nie testem równoważności.
**Co powiedzieć:** zostaje Strategy z jedną implementacją i mapą z jednym wpisem - klasyczny sygnał nadmiaru wzorca ze slajdu 3.5.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s14 1 2`

### Krok 3: Usunięcie wzorca

**Zmiany:**

1. Ciało `PercentageModel.payout` wstawiamy w miejsce wywołania w `DistributorSettlement.payout` (Inline Method); mapa `models` znika, a na jej miejsce wchodzi warunek odrzucający model inny niż `"PERCENT"` tym samym wyjątkiem.
2. Stała `MINIMUM_GUARANTEE` przenosi się z `PercentageModel` do `DistributorSettlement`.
3. Pliki `PercentageModel.java` i `SettlementModel.java` znikają (bezpieczne usunięcie po upewnieniu się, że nie mają użyć).

**Przed:**

```java
private final Map<String, SettlementModel> models = Map.of(
        "PERCENT", new PercentageModel());

public BigDecimal payout(Deal deal, int week, BigDecimal ticketRevenue) {
    SettlementModel model = models.get(deal.model());
    if (model == null) {
        throw new IllegalArgumentException("nieznany model: " + deal.model());
    }
    return model.payout(deal, week, ticketRevenue);
}
```

**Po:**

```java
public final class DistributorSettlement {
    private static final BigDecimal MINIMUM_GUARANTEE = new BigDecimal("500.00");

    public BigDecimal payout(Deal deal, int week, BigDecimal ticketRevenue) {
        if (!deal.model().equals("PERCENT")) {
            throw new IllegalArgumentException("nieznany model: " + deal.model());
        }
        int percent = week == 1 ? 50 : week == 2 ? 40 : 35;
        BigDecimal share = ticketRevenue.multiply(BigDecimal.valueOf(percent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return share.max(MINIMUM_GUARANTEE);
    }
}
```

(w importach `java.math.RoundingMode` zastępuje `java.util.Map`)

**Uruchom:** test zielony - model procentowy rozlicza się tak samo przed wzorcem, ze wzorcem i po jego usunięciu.
**Co powiedzieć:** usunięcie wzorca jest równie poprawną refaktoryzacją jak jego wprowadzenie. Gdy wróci drugi model, przywrócimy Strategy tymi samymi krokami w przód.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m3/s14 2 3`

### Rozwiązanie i uzasadnienie

Wzorzec był odpowiedzią na konkretne siły (dwa warianty, obcy interfejs). Gdy siły zniknęły, zniknął też wzorzec. Test równoważności chroni oba kierunki.

### Pułapki

- Zostawienie interfejsu "bo może wróci" - to YAGNI w drugą stronę (scena s06).
- Adapter, który tylko przekazuje wywołania 1:1 bez tłumaczenia modelu, błędów czy jednostek.
- Dopasowanie obcego klienta na siłę do kontraktu, którego obietnic nie spełnia (np. determinizm przy wywołaniu sieciowym).

### Pytanie do sali

Który wzorzec w waszym kodzie przeżył powód, dla którego go wprowadzono? Co by kosztowało jego usunięcie?

## Scena s15. Inwarianty w modelu domeny

**Temat ze slajdów:** 3.3. Ukryj decyzję, która może się zmienić; 9.4. Dwa typowe błędy w podziale na warstwy
**Pakiet:** `pl.training.workshop.m3.s15_invariants` · **Test:** `scripts/warsztat.sh test m3/s15`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `Reservation` to anemiczny JavaBean, walidację robi tylko `BookingService`, więc import pliku partnera tworzy niepoprawne rezerwacje. Zamieniamy klasę na niezmienny rekord i przenosimy strażników do jego kompaktowego konstruktora.

**Zasada:** Inwariant to warunek, który obiekt spełnia przez całe życie, a jego naturalnym właścicielem jest sam model domeny. Pilnują go konstruktor i niezmienność, a nie każdy serwis z osobna; reguły wymagające danych spoza obiektu należą do przypadku użycia.

**Efekt:** Złej rezerwacji nie da się utworzyć żadną ścieżką - import stał się chroniony, choć go nie zmienialiśmy. Zachowanie importu świadomie się zmienia: błędny wiersz kończy się teraz wyjątkiem.

### Co widzimy

`Reservation` to anemiczny JavaBean z setterami. Walidację (e-mail z `@`, co najmniej jedno miejsce, kwota nieujemna) robi tylko `BookingService`. `ReservationImport` (plik partnera `email;miejsca;kwota`) tworzy model z pominięciem walidacji - i przepuszcza `jan-kino.pl;0;-5.00`.

```java
Reservation reservation = new Reservation();
reservation.setEmail(columns[0]);
reservation.setSeats(Integer.parseInt(columns[1]));
reservation.setTotal(new BigDecimal(columns[2]));
```

### Krok 1: Remove Setting Method i konwersja na record

**Zmiany:**

1. Klasę `Reservation` z getterami i setterami zamieniamy na rekord z tymi samymi trzema danymi (Convert to record class, ⌥⏎; jeśli IDE nie proponuje tej akcji przy klasie z setterami, przepisujemy klasę ręcznie).
2. W `BookingService.book` trzy wywołania setterów zastępujemy jednym wywołaniem konstruktora. Walidacja na razie zostaje w serwisie.
3. To samo robimy w `ReservationImport.importLine`. Import nadal niczego nie sprawdza.
4. Odczyt danych przechodzi z getterów na akcesory rekordu, na przykład z `getEmail()` na `email()`.

**Przed (`Reservation.java`, cała klasa):**

```java
public class Reservation {
    private String email;
    private int seats;
    private BigDecimal total;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}
```

**Po (`Reservation.java`, cały rekord):**

```java
public record Reservation(String email, int seats, BigDecimal total) {
}
```

**Przed (`BookingService.java`, metoda `book`):**

```java
public String book(String email, int seats, BigDecimal total) {
    if (email == null || !email.contains("@")) {
        throw new IllegalArgumentException("niepoprawny email: " + email);
    }
    if (seats < 1) {
        throw new IllegalArgumentException("liczba miejsc musi byc dodatnia: " + seats);
    }
    if (total.signum() < 0) {
        throw new IllegalArgumentException("kwota nie moze byc ujemna: " + total);
    }
    Reservation reservation = new Reservation();
    reservation.setEmail(email);
    reservation.setSeats(seats);
    reservation.setTotal(total);
    return "zarezerwowano: " + reservation.getEmail() + ", miejsc " + reservation.getSeats()
            + ", kwota " + reservation.getTotal();
}
```

**Po (`BookingService.java`, metoda `book`):**

```java
public String book(String email, int seats, BigDecimal total) {
    if (email == null || !email.contains("@")) {
        throw new IllegalArgumentException("niepoprawny email: " + email);
    }
    if (seats < 1) {
        throw new IllegalArgumentException("liczba miejsc musi byc dodatnia: " + seats);
    }
    if (total.signum() < 0) {
        throw new IllegalArgumentException("kwota nie moze byc ujemna: " + total);
    }
    Reservation reservation = new Reservation(email, seats, total);
    return "zarezerwowano: " + reservation.email() + ", miejsc " + reservation.seats()
            + ", kwota " + reservation.total();
}
```

**Przed (`ReservationImport.java`, metoda `importLine`):**

```java
public String importLine(String line) {
    String[] columns = line.split(";");
    Reservation reservation = new Reservation();
    reservation.setEmail(columns[0]);
    reservation.setSeats(Integer.parseInt(columns[1]));
    reservation.setTotal(new BigDecimal(columns[2]));
    return "zaimportowano: " + reservation.getEmail() + ", miejsc " + reservation.getSeats()
            + ", kwota " + reservation.getTotal();
}
```

**Po (`ReservationImport.java`, metoda `importLine`):**

```java
public String importLine(String line) {
    String[] columns = line.split(";");
    Reservation reservation =
            new Reservation(columns[0], Integer.parseInt(columns[1]), new BigDecimal(columns[2]));
    return "zaimportowano: " + reservation.email() + ", miejsc " + reservation.seats()
            + ", kwota " + reservation.total();
}
```

**Uruchom:** `scripts/warsztat.sh test m3/s15` - zielono; `importWithoutInvariantsCreatesInvalidReservation` pokazuje, że import wciąż tworzy złą rezerwację.
**Co powiedzieć:** obiekt jest niezmienny i powstaje w całości w jednym wywołaniu - to warunek, żeby w ogóle dało się pilnować inwariantów.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s15 0 1`

### Krok 2: Move - strażnicy do kompaktowego konstruktora

**Zmiany:**

1. Rekord `Reservation` dostaje kompaktowy konstruktor (⌥⏎ "Insert compact canonical constructor").
2. Trzy warunki walidacji wycinamy z `BookingService.book` i wklejamy do tego konstruktora. Treść warunków i komunikaty się nie zmieniają.
3. W `book` zostaje utworzenie rezerwacji i złożenie odpowiedzi.
4. `ReservationImport` się nie zmienia, ale od teraz i on nie utworzy niepoprawnej rezerwacji, bo korzysta z tego samego konstruktora.

**Przed (`Reservation.java`, cały rekord):**

```java
public record Reservation(String email, int seats, BigDecimal total) {
}
```

**Po (`Reservation.java`, cały rekord):**

```java
public record Reservation(String email, int seats, BigDecimal total) {
    public Reservation {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("niepoprawny email: " + email);
        }
        if (seats < 1) {
            throw new IllegalArgumentException("liczba miejsc musi byc dodatnia: " + seats);
        }
        if (total.signum() < 0) {
            throw new IllegalArgumentException("kwota nie moze byc ujemna: " + total);
        }
    }
}
```

**Przed (`BookingService.java`, metoda `book`):**

```java
public String book(String email, int seats, BigDecimal total) {
    if (email == null || !email.contains("@")) {
        throw new IllegalArgumentException("niepoprawny email: " + email);
    }
    if (seats < 1) {
        throw new IllegalArgumentException("liczba miejsc musi byc dodatnia: " + seats);
    }
    if (total.signum() < 0) {
        throw new IllegalArgumentException("kwota nie moze byc ujemna: " + total);
    }
    Reservation reservation = new Reservation(email, seats, total);
    return "zarezerwowano: " + reservation.email() + ", miejsc " + reservation.seats()
            + ", kwota " + reservation.total();
}
```

**Po (`BookingService.java`, metoda `book`):**

```java
public String book(String email, int seats, BigDecimal total) {
    Reservation reservation = new Reservation(email, seats, total);
    return "zarezerwowano: " + reservation.email() + ", miejsc " + reservation.seats()
            + ", kwota " + reservation.total();
}
```

(klasa `ReservationImport` bez zmian)

**Uruchom:** test zielony; ścieżka przez serwis daje te same komunikaty, a `step2ImportCannotCreateInvalidReservation` pokazuje, że import jest chroniony, choć go nie zmienialiśmy.
**Co powiedzieć:** inwariant ma jednego właściciela - model. To też DRY: reguła poprawności rezerwacji istnieje w jednym miejscu.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s15 1 2`

### Rozwiązanie i uzasadnienie

Nie da się utworzyć rezerwacji w złym stanie, niezależnie od ścieżki (kasa, online, import). Serwis tylko koordynuje.

### Pułapki

- Walidacja w adnotacjach frameworka na DTO zamiast w modelu - omija ją każda ścieżka bez frameworka.
- Inwarianty, które wymagają danych spoza obiektu (np. dostępność miejsca) - to reguła przypadku użycia, nie konstruktora.

### Pytanie do sali

Ile ścieżek tworzy wasz najważniejszy obiekt domeny? Czy wszystkie przechodzą przez tę samą walidację?

## Scena s16. Sprzężenie protokołu - ukryta kolejność wywołań

**Temat ze slajdów:** 3.3. Ukryj decyzję, która może się zmienić
**Pakiet:** `pl.training.workshop.m3.s16_temporalcoupling` · **Test:** `scripts/warsztat.sh test m3/s16`
**Czas:** ~6 min

### W skrócie

**Co robimy:** `TicketPrinter` wymaga wywołania trzech setterów przed `print`, czego nie widać w typach - pominięcie kończy się `NullPointerException`. Przenosimy dane do parametrów `print`, a potem do rekordu `TicketRequest` z walidacją.

**Zasada:** Sprzężenie czasowe (protokołu) to ukryte wymaganie kolejności wywołań, o którym klient musi wiedzieć poza typami. Naprawia się je, zamieniając stan i kolejność na jawne dane wejściowe, które kompilator i konstruktor mogą sprawdzić.

**Efekt:** Drukarka jest bezstanowa i bezpieczna współbieżnie, a niekompletne dane są odrzucane w chwili tworzenia żądania. Klient zamiast trzech wywołań buduje jeden obiekt.

### Co widzimy

`TicketPrinter` wymaga wywołania `selectScreening`, `selectSeat` i `forBuyer` przed `print`. Nic w typach tego nie mówi: zapomniane wywołanie to `NullPointerException` w `print`, a drukarka współdzielona przez dwie kasy miesza dane klientów. `TicketDesk` (klient) zna ten protokół.

```java
printer.selectScreening(screening);
printer.selectSeat(seat);
printer.forBuyer(buyer);
return printer.print();
```

Na żywo: w `TicketDesk` zakomentuj `selectSeat` i uruchom test - `NullPointerException`. Cofnij.

### Krok 1: Change Signature - wszystko, czego potrzeba, w parametrach

**Zmiany:**

1. Metoda `print` dostaje parametry `screening`, `seat` i `buyer` (Change Signature, ⌘F6) i korzysta z nich zamiast z pól.
2. Z `TicketPrinter` usuwamy trzy pola oraz metody `selectScreening`, `selectSeat` i `forBuyer` (Safe Delete, ⌘⌦). Drukarka nie przechowuje już żadnego stanu.
3. W `TicketDesk.issue` znikają trzy wywołania przygotowujące, a dane trafiają wprost do `print`.

**Przed (`TicketPrinter.java`, cała klasa):**

```java
public final class TicketPrinter {
    private Screening screening;
    private Integer seat;
    private String buyer;

    public void selectScreening(Screening screening) {
        this.screening = screening;
    }

    public void selectSeat(int seat) {
        this.seat = seat;
    }

    public void forBuyer(String email) {
        this.buyer = email;
    }

    public String print() {
        return "BILET " + screening.title() + " (" + screening.format() + ") " + screening.start()
                + ", miejsce " + seat.intValue() + ", dla " + buyer.toLowerCase();
    }
}
```

**Po (`TicketPrinter.java`, cała klasa):**

```java
public final class TicketPrinter {
    public String print(Screening screening, int seat, String buyer) {
        return "BILET " + screening.title() + " (" + screening.format() + ") " + screening.start()
                + ", miejsce " + seat + ", dla " + buyer.toLowerCase();
    }
}
```

**Przed (`TicketDesk.java`, metoda `issue`):**

```java
public String issue(Screening screening, int seat, String buyer) {
    printer.selectScreening(screening);
    printer.selectSeat(seat);
    printer.forBuyer(buyer);
    return printer.print();
}
```

**Po (`TicketDesk.java`, metoda `issue`):**

```java
public String issue(Screening screening, int seat, String buyer) {
    return printer.print(screening, seat, buyer);
}
```

**Uruchom:** `scripts/warsztat.sh test m3/s16` - zielono.
**Co powiedzieć:** protokół "najpierw ustaw, potem drukuj" stał się kontraktem sprawdzanym przez kompilator. Drukarka jest bezstanowa, więc bezpieczna współbieżnie.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m3/s16 0 1`

### Krok 2: Introduce Parameter Object

**Zmiany:**

1. Trzy parametry metody `print` łączymy w nowy typ `TicketRequest` (Introduce Parameter Object).
2. Konstruktor `TicketRequest` odrzuca brakujący seans i brakującego kupującego (`Objects.requireNonNull`), więc niekompletne żądanie w ogóle nie powstanie.
3. `print` przyjmuje `TicketRequest` i z niego odczytuje dane. Treść wydruku się nie zmienia.
4. `TicketDesk.issue` buduje żądanie i przekazuje je drukarce.

**Po (`TicketRequest.java`, nowy rekord):**

```java
public record TicketRequest(Screening screening, int seat, String buyer) {
    public TicketRequest {
        Objects.requireNonNull(screening, "screening");
        Objects.requireNonNull(buyer, "buyer");
    }
}
```

**Przed (`TicketPrinter.java`, cała klasa):**

```java
public final class TicketPrinter {
    public String print(Screening screening, int seat, String buyer) {
        return "BILET " + screening.title() + " (" + screening.format() + ") " + screening.start()
                + ", miejsce " + seat + ", dla " + buyer.toLowerCase();
    }
}
```

**Po (`TicketPrinter.java`, cała klasa):**

```java
public final class TicketPrinter {
    public String print(TicketRequest request) {
        Screening screening = request.screening();
        return "BILET " + screening.title() + " (" + screening.format() + ") " + screening.start()
                + ", miejsce " + request.seat() + ", dla " + request.buyer().toLowerCase();
    }
}
```

**Przed (`TicketDesk.java`, metoda `issue`):**

```java
public String issue(Screening screening, int seat, String buyer) {
    return printer.print(screening, seat, buyer);
}
```

**Po (`TicketDesk.java`, metoda `issue`):**

```java
public String issue(Screening screening, int seat, String buyer) {
    return printer.print(new TicketRequest(screening, seat, buyer));
}
```

**Uruchom:** test zielony; `step2RejectsIncompleteRequestAtCreation` - niekompletne żądanie jest odrzucane przy tworzeniu, a nie w `print`.
**Co powiedzieć:** błąd wychodzi tam, gdzie powstał, a nie trzy wywołania dalej.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m3/s16 1 2`

### Rozwiązanie i uzasadnienie

Sprzężenie czasowe zostało zamienione na zależność od danych. To samo dotyczy protokołów efektów (s12): kolejność, która ma znaczenie, powinna być jawna i przetestowana.

### Pułapki

- Metoda `init()` wymagana przed użyciem obiektu - ten sam zapach w innej formie.
- Builder bez walidacji w `build()` - przenosi problem, nie usuwa go.

### Pytanie do sali

Które API w waszym systemie wymaga "najpierw X, potem Y"? Jak klient ma się o tym dowiedzieć?

## Proponowana kolejność pokazu

**Ścieżka krótka (~85 min):** s01 (DRY) -> s02 (podobieństwo) -> s06 (YAGNI) -> s07 (SRP) -> s09 (LSP) -> s11 (DIP) -> s14 (wzorzec odwracalny). Z s12 pokaż tylko `diff m3/s12 3 4` i `S12UseCaseTest` (5 min), jeśli zostanie czas.

**Ścieżka pełna (~170 min, z przerwą):**

1. DRY, KISS, YAGNI: s01, s02, s03, s04, s05, s06 (~60 min) - na koniec pięć pytań ze slajdu o YAGNI (3.1) na przykładzie s06.
2. SOLID: s07, s08, s09, s10, s11 (~55 min).
3. Spójność, sprzężenie, granice: s15, s16, s13, s12 (~45 min).
4. Wzorce: s14 (~12 min) jako podsumowanie - wzorzec to kierunek serii refaktoryzacji, który można odwrócić.

Sceny s12 i s13 dobrze łączyć: po s12 zapytaj, jak upewnić się, że `app` nigdy nie zaimportuje `adapter`, i przejdź do s13.

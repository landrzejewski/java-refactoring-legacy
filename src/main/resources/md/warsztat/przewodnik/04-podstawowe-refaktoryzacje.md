# Moduł 4. Podstawowe refaktoryzacje - warsztat CineLegacy: przewodnik prowadzącego

Trzynaście krótkich scen w domenie kina pokazuje na żywo każdą technikę z modułu 4: od testu charakterystyki, przez Rename, Extract i Inline, Move Method i Move Field, Extract Class, aż po hermetyzację pól, kolekcji i warunków. Każda scena ma kod wyjściowy (`start`), gotowe snapshoty po każdym kroku (`stepN`) i test, który po każdym ruchu w IDE ma być zielony. Tam, gdzie tematem jest pułapka semantyki, test ją dokumentuje: pokazuje, co by się zepsuło, i dlaczego bezpieczny krok wygląda inaczej.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh list m4            # sceny modułu i ich kroki
scripts/warsztat.sh test m4/s05        # testy jednej sceny
scripts/warsztat.sh test m4            # wszystkie sceny modułu (230 testów)
scripts/warsztat.sh diff m4/s05 2 3    # co zmienia krok 3 względem kroku 2 (0 = start)
scripts/warsztat.sh diff m4/s05 2 3 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh jump m4/s05 2      # skopiuj step2 do start, gdy brakuje czasu
scripts/warsztat.sh next m4/s05        # następny krok do start + podsumowanie zmian
scripts/warsztat.sh next               # kolejny krok tej samej sceny (scena zapamiętana)
scripts/warsztat.sh prev               # krok wstecz
scripts/warsztat.sh status             # który krok jest teraz w start
scripts/warsztat.sh reset m4/s05       # przywróć start po pokazie
```

- Zasada: **jeden krok - jeden test - jedno zdanie komentarza.** Ruch w IDE, ⌃R na teście sceny, zdanie z sekcji "Co powiedzieć".
- **Krok po kroku bez numerów:** `scripts/warsztat.sh next` wstawia do `start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `start`. Skrypt pamięta ostatnią scenę, więc po pierwszym `next m4/sNN` wystarczy samo `next`. Ręczne zmiany w `start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- Pracujesz zawsze w pakiecie `start`. Snapshoty `stepN` są po to, żeby pokazać `diff` albo przeskoczyć (`next`, `jump`), gdy coś się rozjedzie.
- W scenach o pułapkach (s01, s02, s05, s06, s07) warto najpierw **zrobić naiwny ruch na żywo**, pokazać czerwony test, cofnąć (⌘Z) i dopiero wtedy wykonać krok z przewodnika.
- Sceny s10 i s11 zawierają kroki, które **świadomie zmieniają zachowanie**. Test ma dla nich osobne oczekiwania. Powiedz to na głos: to osobny commit, a nie refaktoryzacja.

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Pakiet | Czas |
| --- | --- | --- | --- | --- |
| s00 | 2.7. Test charakteryzujący zapisuje, co kod robi dziś; 2.7. Determinizm i dobór przypadków | 2 | `m4.s00_characterization` | ~15 min |
| s01 | 4.4. Zmiana nazwy (Rename) | 3 | `m4.s01_rename` | ~12 min |
| s02 | 4.2. Wyodrębnienie zmiennej (Extract Variable) | 3 | `m4.s02_extractvariable` | ~8 min |
| s03 | 4.2. Wyodrębnienie stałej (Extract Constant); 4.10. Nazwane stałe zamiast magicznych liczb (Replace Magic Numbers with Named Constants) | 3 | `m4.s03_magicnumbers` | ~10 min |
| s04 | 4.1. Wyodrębnienie metody (Extract Method) | 3 | `m4.s04_extractmethod` | ~15 min |
| s05 | 4.3. Wklejenie zmiennej (Inline Variable) | 3 | `m4.s05_inlinevariable` | ~12 min |
| s06 | 4.3. Wklejenie metody (Inline Method) | 2 | `m4.s06_inlinemethod` | ~8 min |
| s07 | 4.5. Przeniesienie metody (Move Method) | 2 | `m4.s07_movemethod` | ~10 min |
| s08 | 4.5. Przeniesienie pola (Move Field) | 3 | `m4.s08_movefield` | ~10 min |
| s09 | 4.6. Wyodrębnienie klasy (Extract Class); 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność | 3 | `m4.s09_extractclass` | ~15 min |
| s10 | 4.7. Hermetyzacja pola (Encapsulate Field) | 3 | `m4.s10_encapsulatefield` | ~10 min |
| s11 | 4.8. Hermetyzacja kolekcji (Encapsulate Collection) | 3 | `m4.s11_encapsulatecollection` | ~12 min |
| s12 | 4.9. Hermetyzacja warunku (Encapsulate Conditional) | 3 | `m4.s12_encapsulateconditional` | ~8 min |

## Scena s00. Test charakterystyki przed pierwszą zmianą

**Temat ze slajdów:** 2.7. Test charakteryzujący zapisuje, co kod robi dziś; 2.7. Determinizm i dobór przypadków
**Pakiet:** `pl.training.workshop.m4.s00_characterization` · **Test:** `scripts/warsztat.sh test m4/s00`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `BookingConfirmation.confirm` drukuje potwierdzenie bez żadnego testu, a w wydruku jest bieżący czas i kwoty zależne od `Locale`. Najpierw zapisujemy w teście pełny dokument, potem robimy szew na zegar i dopiero wtedy pierwszą ekstrakcję.

**Zasada:** Test charakterystyki zapisuje, co kod faktycznie robi, a nie co powinien robić - razem z dziwnymi regułami. Stosujemy go przed pierwszą zmianą kodu bez testów, a ten sam zestaw oczekiwań uruchamiamy na każdym etapie jako test równoważności. Nie mylić z testem, który liczy oczekiwania tym samym algorytmem co kod.

**Efekt:** Mamy deterministyczny test całego dokumentu, wstrzykiwany `Clock` i wydzieloną metodę `ticketPrice`, a stary konstruktor dalej działa. Znaleziska (rabat od 11 biletów, kwoty zależne od `Locale`) zostają zapisane, ale niepoprawione, bo to osobne decyzje.

### Co widzimy

`BookingConfirmation.confirm` drukuje potwierdzenie rezerwacji. Nie ma żadnego testu, a dokument czytają klienci i infolinia. Zanim cokolwiek zmienimy, zapisujemy, co kod **robi**. Na drodze stoją dwie rzeczy: bieżący czas w ostatniej linii i `String.format` bez `Locale`.

```java
if (b.ticketTypes().size() > 10) {
    sum = sum * 0.9;
}
...
+ "Do zaplaty: " + String.format("%.2f", sum + fee) + "\n"
+ "Wygenerowano: " + LocalDateTime.now().withNano(0) + "\n";
```

W tej scenie najważniejszy jest test `S00CharacterizationTest`. Powstaje w trzech ruchach (A, B, C), a kod `start/step1/step2` tylko za nim nadąża.

**Ruch A (na `start`, przed krokiem 1):** napisz `assertEquals("", new BookingConfirmation().confirm(booking))`, uruchom i skopiuj rzeczywisty wynik z komunikatu błędu do oczekiwań. Test dalej jest czerwony, bo zmienia się sekunda. Dodaj "scrubber", który maskuje linię z czasem (`replaceAll("Wygenerowano: .*\n", "Wygenerowano: <czas>\n")`), i ustaw `Locale` jawnie na czas wywołania (`inLocale(pl-PL, ...)`). Teraz test jest zielony i deterministyczny. Dopisz przypadki na obu bokach progów: 10 i 11 biletów, rano i wieczorem, kasa i online.

W trakcie wychodzą dwa znaleziska, które test zapisuje, a nie poprawia:

- rabat grupowy działa od **11** biletów (`> 10`), choć regulamin mówi "10+" - przypadek nazwany `ZASTANE: ...`,
- kwoty zależą od `Locale` serwera: na `pl-PL` jest `74,00`, na `en-US` `74.00` (test `foundDuringCharacterizationAmountsDependOnServerLocale`).

### Krok 1: Parameterize Constructor - wstrzyknięty Clock

**Zmiany:**

1. W klasie `BookingConfirmation` dodajemy prywatne finalne pole `Clock clock` (dochodzi import `java.time.Clock`).
2. Dodajemy konstruktor `BookingConfirmation(Clock clock)`, który przypisuje pole, oraz konstruktor bezargumentowy delegujący do `this(Clock.systemDefaultZone())` - dotychczasowi klienci niczego nie zmieniają (Parameterize Constructor).
3. W `confirm` zamieniamy `LocalDateTime.now()` na `LocalDateTime.now(clock)`.

**Przed:**

```java
public final class BookingConfirmation {
    public String confirm(Booking b) {
        ...
        return "POTWIERDZENIE REZERWACJI\n"
                ...
                + "Wygenerowano: " + LocalDateTime.now().withNano(0) + "\n";
    }
}
```

**Po:**

```java
public final class BookingConfirmation {
    private final Clock clock;

    public BookingConfirmation() {
        this(Clock.systemDefaultZone());
    }

    public BookingConfirmation(Clock clock) {
        this.clock = clock;
    }

    public String confirm(Booking b) {
        ...
                + "Wygenerowano: " + LocalDateTime.now(clock).withNano(0) + "\n";
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m4/s00` - 15 testów zielonych, w tym `fromStep1TheWholeDocumentIsDeterministic` (z `Clock.fixed` porównujemy także linię z czasem, bez scrubbera).
**Co powiedzieć:** to minimalna zmiana, która robi szew dla testu. Stary konstruktor zostaje, więc produkcyjni klienci nie widzą różnicy. Scrubber był rusztowaniem i od tego kroku jest potrzebny tylko dla `start`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m4/s00 0 1`

### Krok 2: pierwsza refaktoryzacja pod ochroną testu

**Zmiany:**

1. Z ciała pętli w `confirm` wydzielamy nową prywatną metodę `double ticketPrice(Booking b, String t)` - trafia do niej cały blok od `double p;` po rabat poranny; metoda ma dwa wejścia (`b`, `t`) i jedno wyjście (`p`) (Extract Method).
2. W pętli zostaje jedno wywołanie: `sum = sum + ticketPrice(b, t);`.

**Przed:**

```java
double sum = 0;
for (String t : b.ticketTypes()) {
    double p;
    if (b.format() == 3) {
        p = 40.00;
    } else if (b.format() == 2) {
        p = 32.00;
    } else {
        p = 25.00;
    }
    if (t.equals("S")) {
        p = p * 0.75;
    } else if (t.equals("E")) {
        p = p * 0.70;
    } else if (t.equals("C")) {
        p = p * 0.60;
    }
    if (b.start().getHour() < 12) {
        p = p - 5.00;
    }
    sum = sum + p;
}
```

**Po:**

```java
double sum = 0;
for (String t : b.ticketTypes()) {
    sum = sum + ticketPrice(b, t);
}
...
private double ticketPrice(Booking b, String t) {
    double p;
    if (b.format() == 3) {
        p = 40.00;
    } else if (b.format() == 2) {
        p = 32.00;
    } else {
        p = 25.00;
    }
    if (t.equals("S")) {
        p = p * 0.75;
    } else if (t.equals("E")) {
        p = p * 0.70;
    } else if (t.equals("C")) {
        p = p * 0.60;
    }
    if (b.start().getHour() < 12) {
        p = p - 5.00;
    }
    return p;
}
```

**Uruchom:** test zielony - ten sam dokument, znak w znak.
**Co powiedzieć:** kusi, żeby przy okazji zamienić `double` na `BigDecimal`, dodać `Locale.ROOT` i poprawić próg grupy. Każda z tych rzeczy zmienia wydruk, więc to trzy osobne decyzje z wymaganiem, a nie refaktoryzacja.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m4/s00 1 2`

### Rozwiązanie i uzasadnienie

Test charakterystyki porównuje **pełny dokument**, a nie wybrane liczby, dla przypadków po obu stronach progów. Ten sam zestaw oczekiwań uruchamiamy na `start`, `step1` i `step2`, co jest testem równoważności etapów. Oczekiwania zapisaliśmy raz, zatwierdzone przez człowieka, a nie liczone na nowo przez starą wersję kodu. Kod zmienia się minimalnie: szew na czas i jedna ekstrakcja.

### Pułapki

- Test, który wylicza oczekiwania tym samym algorytmem co kod ("drugi raz to samo"), niczego nie charakteryzuje.
- Test zależny od strefy czasowej, Locale albo bieżącej daty przejdzie na laptopie i padnie na CI. Tutaj `Locale` ustawiamy na czas wywołania i przywracamy w `finally`.
- "Poprawienie" znaleziska z charakterystyki w tym samym commicie co refaktoryzacja. Znalezisko zapisujemy (`ZASTANE: ...`), zgłaszamy i poprawiamy osobno.
- Brak sprawdzenia czułości testu. Zmień na chwilę `> 10` na `>= 10` w `start` i zobacz, że test padnie. Potem cofnij.

### Pytanie do sali

Znaleźliście w charakterystyce ewidentny błąd (rabat od 11 biletów). Kto decyduje, czy go poprawić, i jak powinien wyglądać commit z poprawką?

## Scena s01. Rename - nazwy, które żyją poza Javą

**Temat ze slajdów:** 4.4. Zmiana nazwy (Rename)
**Pakiet:** `pl.training.workshop.m4.s01_rename` · **Test:** `scripts/warsztat.sh test m4/s01`
**Czas:** ~12 min

### W skrócie

**Co robimy:** W `SalesReport` nazwy `calc2`, `s`, `m`, `t` nic nie mówią, ale nazwa metody żyje w konfiguracji, a nazwy komponentów rekordu trafiają refleksją do nagłówka CSV. Zmieniamy nazwy od najbezpieczniejszych lokalnych do tych, które są kontraktem zewnętrznym.

**Zasada:** Rename nadaje nazwę opisującą rolę w kontekście, a nie typ ani implementację. Dla zmiennych lokalnych IDE robi to bezpiecznie, ale nazwa użyta w konfiguracji, refleksji, JSON czy ORM jest częścią API i wymaga strategii migracji. Automatyczna zmiana nazwy nie widzi takich użyć, więc nie mylić jej z bezpieczną zmianą kontraktu.

**Efekt:** Kod czyta się po nazwach ról, a oba kontrakty zostają nietknięte: stara nazwa `calc2` jako przestarzały delegat, nagłówek CSV jako jawna stała. Koszt to delegat, którego nie wolno usunąć, dopóki ktoś nie zmieni konfiguracji na serwerach.

### Co widzimy

`SalesReport.calc2(List<Sale> s, boolean flag)` składa CSV dla dystrybutora: `m`, `x`, `l`, `b`, a wiersz to `Line(String t, int n, BigDecimal d)`. Dwie nazwy żyją poza Javą:

```java
// ReportJob - w produkcji plik report.properties na serwerze
static final String CONFIG = """
        report.method=calc2
        report.onlineOnly=true
        """;
...
Method method = SalesReport.class.getMethod(config.getProperty("report.method"), ...);

// SalesReport - nagłówek CSV liczony refleksją z nazw komponentów rekordu
Arrays.stream(Line.class.getRecordComponents()).map(RecordComponent::getName)...
```

### Krok 1: Rename zmiennych lokalnych i parametrów

**Zmiany:**

1. Zmieniamy nazwy parametrów (Rename): `s` na `sales`, `flag` na `onlineOnly`.
2. Zmieniamy nazwy zmiennych lokalnych: `m` na `linesByTitle`, `x` na `sale`, `l` na `previous` (w pętli agregującej) i `line` (w pętli drukującej), `b` na `csv`, `v` na `values`, `c` na `component`.
3. Nazwa metody `calc2` i komponenty rekordu `t`, `n`, `d` na razie zostają - żyją poza Javą.

**Przed:**

```java
public String calc2(List<Sale> s, boolean flag) {
    Map<String, Line> m = new TreeMap<>();
    for (Sale x : s) {
        if (flag && !x.online()) {
            continue;
        }
        Line l = m.get(x.title());
        ...
    }
    StringBuilder b = new StringBuilder(header()).append('\n');
```

**Po:**

```java
public String calc2(List<Sale> sales, boolean onlineOnly) {
    Map<String, Line> linesByTitle = new TreeMap<>();
    for (Sale sale : sales) {
        if (onlineOnly && !sale.online()) {
            continue;
        }
        Line previous = linesByTitle.get(sale.title());
        if (previous == null) {
            linesByTitle.put(sale.title(), new Line(sale.title(), sale.tickets(), sale.amount()));
        } else {
            linesByTitle.put(sale.title(), new Line(sale.title(),
                    previous.n() + sale.tickets(), previous.d().add(sale.amount())));
        }
    }
    StringBuilder csv = new StringBuilder(header()).append('\n');
    for (Line line : linesByTitle.values()) {
        csv.append(row(line)).append('\n');
    }
    return csv.toString();
}
```

(w `row` analogicznie: `row(Line line)`, lista `values`, pętla po `component`; metoda `header()` bez zmian)

**Uruchom:** `scripts/warsztat.sh test m4/s01` - 14 testów zielonych.
**Co powiedzieć:** zasięg lokalny, zero użyć poza metodą, więc IDE robi to w stu procentach bezpiecznie. Od tego zaczynamy każde porządkowanie, bo tanie nazwy ułatwiają następne kroki.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m4/s01 0 1`

### Krok 2: Rename metody z delegatem dla starej nazwy

**Zmiany:**

1. Najpierw na żywo naiwnie: zmieniamy nazwę metody `calc2` na `revenueCsv` w całym kodzie Javy. Test `everyStepRunsTheConfiguredJob` robi się czerwony (`NoSuchMethodException: calc2`) - zmiana nazwy poprawiła wywołania w Javie, ale tekst w konfiguracji nie jest dla niej nazwą metody. Wycofujemy zmianę.
2. Teraz poprawnie: kopiujemy metodę, kopia dostaje nazwę `revenueCsv`, a ciało `calc2` zamieniamy na delegowanie `return revenueCsv(sales, onlineOnly)`.
3. `calc2` dostaje `@Deprecated` i Javadoc z powodem: nazwa żyje w `report.properties`, usunąć wolno dopiero po zmianie konfiguracji na serwerach.

**Przed:**

```java
/** Wywoływana także refleksyjnie przez ReportJob - nazwa metody jest w konfiguracji. */
public String calc2(List<Sale> sales, boolean onlineOnly) {
    Map<String, Line> linesByTitle = new TreeMap<>();
    ...
}
```

**Po:**

```java
/** Stara nazwa z konfiguracji report.properties (report.method=calc2). */
@Deprecated
public String calc2(List<Sale> sales, boolean onlineOnly) {
    return revenueCsv(sales, onlineOnly);
}

public String revenueCsv(List<Sale> sales, boolean onlineOnly) {
```

**Uruchom:** test zielony, zadanie z konfiguracji działa.
**Co powiedzieć:** konfiguracja leży na serwerach, poza naszym repozytorium, więc nie zmienimy jej w tym samym commicie. Stara nazwa zostaje jako przestarzały delegat, dopóki ktoś nie zmieni konfiguracji wszędzie. To jest strategia migracji ze slajdu.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m4/s01 1 2`

### Krok 3: Rename komponentów rekordu po odcięciu kontraktu CSV

**Zmiany:**

1. Najpierw naiwnie: zmieniamy nazwę komponentu `t` w `Line` na `title`. Test pokaże nagłówek `title;n;d` zamiast `t;n;d` - plik dla dystrybutora właśnie się zmienił. Wycofujemy zmianę.
2. Odcinamy kontrakt od refleksji: refleksyjne `header()` zastępuje jawna stała `CSV_HEADER = "t;n;d"`, a `row(Line line)` jawnie skleja trzy pola; metoda `header()` i importy refleksji znikają. Test zielony.
3. Dopiero teraz zmieniamy nazwy komponentów rekordu (Rename): `t` na `title`, `n` na `tickets`, `d` na `revenue`.

**Przed:**

```java
public record Line(String t, int n, BigDecimal d) {
}
...
private static String header() {
    return Arrays.stream(Line.class.getRecordComponents())
            .map(RecordComponent::getName)
            .collect(Collectors.joining(";"));
}
```

**Po:**

```java
/** Nagłówek uzgodniony z dystrybutorem - kontrakt zewnętrzny, NIE nazwy pól w Javie. */
static final String CSV_HEADER = "t;n;d";

public record Line(String title, int tickets, BigDecimal revenue) {
}

private static String row(Line line) {
    return line.title() + ";" + line.tickets() + ";" + line.revenue();
}
```

(w `revenueCsv` dwie zmiany: agregacja używa `previous.tickets() + sale.tickets()` i `previous.revenue().add(sale.amount())`, a nagłówek to `new StringBuilder(CSV_HEADER)` zamiast `new StringBuilder(header())`; znikają importy `java.lang.reflect.RecordComponent`, `java.util.ArrayList`, `java.util.Arrays` i `java.util.stream.Collectors`)

**Uruchom:** test zielony, także `S01RenameLimitsTest.reflectionTurnsJavaNamesIntoTheCsvHeader`, który pokazuje, że refleksja na nowym rekordzie dałaby `title;tickets;revenue`.
**Co powiedzieć:** nazwa w Javie i nazwa w kontrakcie zewnętrznym to dwie różne rzeczy. Dopóki są sklejone refleksją, każdy Rename jest zmianą API.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m4/s01 2 3`

### Rozwiązanie i uzasadnienie

`step3`: wszystkie nazwy mówią o roli (`revenueCsv`, `onlineOnly`, `linesByTitle`, `Line.revenue`), a dwa kontrakty zewnętrzne (nazwa metody w konfiguracji i nagłówek CSV) są zachowane jawnie: przez delegat i przez stałą. Oba testy równoważności (wywołanie z Javy i zadanie z konfiguracji) są zielone na każdym etapie.

### Pułapki

- Poleganie na przeszukiwaniu komentarzy i tekstów przy zmianie nazwy. Czasem pomaga, ale nie widzi plików poza projektem ani nazw składanych dynamicznie (`"calc" + version`).
- Inne miejsca, w których nazwa jest kontraktem: JSON (Jackson), kolumny ORM, szablony, `Serializable`, nazwy beanów, logi parsowane przez monitoring.
- Usunięcie delegatu `calc2` "bo nikt go nie woła". Wyszukiwanie użyć go nie znajdzie, bo wołają go tylko refleksja i konfiguracja.

### Pytanie do sali

Jak w waszym systemie sprawdzić, czy nazwa klasy albo metody nie jest użyta w konfiguracji, bazie danych lub innym repozytorium?

## Scena s02. Extract Variable dla złożonego wyrażenia ceny

**Temat ze slajdów:** 4.2. Wyodrębnienie zmiennej (Extract Variable)
**Pakiet:** `pl.training.workshop.m4.s02_extractvariable` · **Test:** `scripts/warsztat.sh test m4/s02`
**Czas:** ~8 min

### W skrócie

**Co robimy:** Cena biletu w `TicketPrice` to jedno długie wyrażenie z pięcioma warunkami w środku, którego nie da się przeczytać bez liczenia w głowie. Rozbijamy je na zmienne z nazwami z cennika: najpierw kwoty bazowe, potem warunki, na końcu dopłaty.

**Zasada:** Extract Variable nazywa znaczenie fragmentu wyrażenia, a nie jego składnię. Może jednak zmienić moment ewaluacji, więc trzeba uważać na wyrażenia z efektem, odczytem czasu albo wyjątkiem. Krótkie spięcie `&&` jest zachowaniem - nie wolno wydzielić prawej strony przed osłoną `!= null`.

**Efekt:** Ostatnia linia czyta się jak paragon, a kolejność działań i miejsce zaokrąglenia są takie same jak w `start`. Liczby nadal są literałami, co zostawiamy na następną scenę.

### Co widzimy

Cała cena biletu to jedno wyrażenie z pięcioma wyborami zapisanymi operatorem `?:`, z których dwa są zagnieżdżone. Żeby odpowiedzieć na pytanie "skąd 32.00?", trzeba policzyć je w głowie. Uwaga na `row`: to `Integer`, a `null` oznacza wolną widownię.

```java
return (r.format() == 3 ? new BigDecimal("40.00")
                : r.format() == 2 ? new BigDecimal("32.00") : new BigDecimal("25.00"))
        .multiply(BigDecimal.valueOf(100 - (r.type().equals("S") ? 25
                : r.type().equals("E") ? 30 : r.type().equals("C") ? 40 : 0)))
        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
        .subtract(r.start().isBefore(LocalTime.NOON)
                ? new BigDecimal("5.00") : BigDecimal.ZERO)
        .add(r.row() != null && r.row() >= 10 ? new BigDecimal("10.00") : BigDecimal.ZERO)
        .add(r.format() == 2 && !r.ownGlasses() ? new BigDecimal("3.00") : BigDecimal.ZERO);
```

### Krok 1: Extract Variable dla ceny bazowej i zniżki

**Zmiany:**

1. Wyrażenie, które wybiera cenę według formatu seansu, dostaje nazwę `basePrice` (Extract Variable, ⌥⌘V).
2. Wyrażenie, które wybiera procent zniżki według typu biletu, dostaje nazwę `discountPercent`. Dzięki temu zagnieżdżone warunki znikają ze środka mnożenia.
3. Mnożenie, dzielenie i zaokrąglenie ceny bazowej dostają wspólną nazwę `discountedPrice`. Zaokrąglenie zostaje w tym samym miejscu obliczeń co wcześniej.
4. `return` zaczyna się teraz od `discountedPrice`, a obniżka poranna, dopłata VIP i okulary zostają na razie bez zmian.

**Przed (`TicketPrice.java`, metoda `price`):**

```java
public BigDecimal price(TicketRequest r) {
    return (r.format() == 3 ? new BigDecimal("40.00")
                    : r.format() == 2 ? new BigDecimal("32.00") : new BigDecimal("25.00"))
            .multiply(BigDecimal.valueOf(100 - (r.type().equals("S") ? 25
                    : r.type().equals("E") ? 30 : r.type().equals("C") ? 40 : 0)))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
            .subtract(r.start().isBefore(LocalTime.NOON)
                    ? new BigDecimal("5.00") : BigDecimal.ZERO)
            .add(r.row() != null && r.row() >= 10 ? new BigDecimal("10.00") : BigDecimal.ZERO)
            .add(r.format() == 2 && !r.ownGlasses() ? new BigDecimal("3.00") : BigDecimal.ZERO);
}
```

**Po (`TicketPrice.java`, metoda `price`):**

```java
public BigDecimal price(TicketRequest r) {
    BigDecimal basePrice = r.format() == 3 ? new BigDecimal("40.00")
            : r.format() == 2 ? new BigDecimal("32.00") : new BigDecimal("25.00");
    int discountPercent = r.type().equals("S") ? 25
            : r.type().equals("E") ? 30 : r.type().equals("C") ? 40 : 0;
    BigDecimal discountedPrice = basePrice
            .multiply(BigDecimal.valueOf(100 - discountPercent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    return discountedPrice
            .subtract(r.start().isBefore(LocalTime.NOON)
                    ? new BigDecimal("5.00") : BigDecimal.ZERO)
            .add(r.row() != null && r.row() >= 10 ? new BigDecimal("10.00") : BigDecimal.ZERO)
            .add(r.format() == 2 && !r.ownGlasses() ? new BigDecimal("3.00") : BigDecimal.ZERO);
}
```

**Uruchom:** `scripts/warsztat.sh test m4/s02` - 25 testów zielonych.
**Co powiedzieć:** zmienna nazywa pojęcie z cennika, a nie fragment składni. Wyrażenia są czyste, więc przesunięcie ich ewaluacji wcześniej niczego nie zmienia.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m4/s02 0 1`

### Krok 2: Extract Variable dla warunków

**Zmiany:**

1. Warunek "seans zaczyna się przed południem" dostaje nazwę `morning` (Extract Variable, ⌥⌘V).
2. Warunek miejsca VIP dostaje nazwę `vipSeat`. Zaznaczamy **całe** wyrażenie razem z osłoną przed `null`, czyli `r.row() != null && r.row() >= 10`.
3. Warunek "film 3D i brak własnych okularów" dostaje nazwę `needsGlasses`.
4. W `return` zostają same nazwy warunków i kwoty, więc widać, za co jest każda dopłata.

**Przed (`TicketPrice.java`, metoda `price`):**

```java
public BigDecimal price(TicketRequest r) {
    BigDecimal basePrice = r.format() == 3 ? new BigDecimal("40.00")
            : r.format() == 2 ? new BigDecimal("32.00") : new BigDecimal("25.00");
    int discountPercent = r.type().equals("S") ? 25
            : r.type().equals("E") ? 30 : r.type().equals("C") ? 40 : 0;
    BigDecimal discountedPrice = basePrice
            .multiply(BigDecimal.valueOf(100 - discountPercent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    return discountedPrice
            .subtract(r.start().isBefore(LocalTime.NOON)
                    ? new BigDecimal("5.00") : BigDecimal.ZERO)
            .add(r.row() != null && r.row() >= 10 ? new BigDecimal("10.00") : BigDecimal.ZERO)
            .add(r.format() == 2 && !r.ownGlasses() ? new BigDecimal("3.00") : BigDecimal.ZERO);
}
```

**Po (`TicketPrice.java`, metoda `price`):**

```java
public BigDecimal price(TicketRequest r) {
    BigDecimal basePrice = r.format() == 3 ? new BigDecimal("40.00")
            : r.format() == 2 ? new BigDecimal("32.00") : new BigDecimal("25.00");
    int discountPercent = r.type().equals("S") ? 25
            : r.type().equals("E") ? 30 : r.type().equals("C") ? 40 : 0;
    BigDecimal discountedPrice = basePrice
            .multiply(BigDecimal.valueOf(100 - discountPercent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    boolean morning = r.start().isBefore(LocalTime.NOON);
    boolean vipSeat = r.row() != null && r.row() >= 10;
    boolean needsGlasses = r.format() == 2 && !r.ownGlasses();
    return discountedPrice
            .subtract(morning ? new BigDecimal("5.00") : BigDecimal.ZERO)
            .add(vipSeat ? new BigDecimal("10.00") : BigDecimal.ZERO)
            .add(needsGlasses ? new BigDecimal("3.00") : BigDecimal.ZERO);
}
```

**Uruchom:** test zielony, także przypadki "wolna widownia (row = null)".
**Co powiedzieć:** gdybyśmy wydzielili samo `r.row() >= 10`, zmienna policzyłaby się **przed** osłoną `!= null` i przy wolnej widowni poleciałby `NullPointerException` z unboxingu. Krótkie spięcie jest zachowaniem. Pokazuje to test `extractingTheComparisonWithoutTheNullGuardThrows`.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m4/s02 1 2`

### Krok 3: Extract Variable dla kwot

**Zmiany:**

1. Każde wyrażenie w postaci "warunek, kwota albo zero" dostaje nazwę (Extract Variable, ⌥⌘V): `morningReduction` to obniżka poranna, `vipSurcharge` to dopłata VIP, a `glassesFee` to opłata za okulary.
2. `return` składa cenę z czterech nazwanych kwot w tej samej kolejności co wcześniej.

**Przed (`TicketPrice.java`, metoda `price`):**

```java
public BigDecimal price(TicketRequest r) {
    BigDecimal basePrice = r.format() == 3 ? new BigDecimal("40.00")
            : r.format() == 2 ? new BigDecimal("32.00") : new BigDecimal("25.00");
    int discountPercent = r.type().equals("S") ? 25
            : r.type().equals("E") ? 30 : r.type().equals("C") ? 40 : 0;
    BigDecimal discountedPrice = basePrice
            .multiply(BigDecimal.valueOf(100 - discountPercent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    boolean morning = r.start().isBefore(LocalTime.NOON);
    boolean vipSeat = r.row() != null && r.row() >= 10;
    boolean needsGlasses = r.format() == 2 && !r.ownGlasses();
    return discountedPrice
            .subtract(morning ? new BigDecimal("5.00") : BigDecimal.ZERO)
            .add(vipSeat ? new BigDecimal("10.00") : BigDecimal.ZERO)
            .add(needsGlasses ? new BigDecimal("3.00") : BigDecimal.ZERO);
}
```

**Po (`TicketPrice.java`, metoda `price`):**

```java
public BigDecimal price(TicketRequest r) {
    BigDecimal basePrice = r.format() == 3 ? new BigDecimal("40.00")
            : r.format() == 2 ? new BigDecimal("32.00") : new BigDecimal("25.00");
    int discountPercent = r.type().equals("S") ? 25
            : r.type().equals("E") ? 30 : r.type().equals("C") ? 40 : 0;
    BigDecimal discountedPrice = basePrice
            .multiply(BigDecimal.valueOf(100 - discountPercent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    boolean morning = r.start().isBefore(LocalTime.NOON);
    boolean vipSeat = r.row() != null && r.row() >= 10;
    boolean needsGlasses = r.format() == 2 && !r.ownGlasses();
    BigDecimal morningReduction = morning ? new BigDecimal("5.00") : BigDecimal.ZERO;
    BigDecimal vipSurcharge = vipSeat ? new BigDecimal("10.00") : BigDecimal.ZERO;
    BigDecimal glassesFee = needsGlasses ? new BigDecimal("3.00") : BigDecimal.ZERO;
    return discountedPrice.subtract(morningReduction).add(vipSurcharge).add(glassesFee);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** ostatnia linia czyta się jak paragon. Następny naturalny krok to Replace Magic Numbers (scena s03) albo Extract Method dla `basePrice` (scena s04).
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m4/s02 2 3`

### Rozwiązanie i uzasadnienie

`step3/TicketPrice`: każda część ceny ma nazwę, kolejność operacji arytmetycznych i miejsce zaokrąglenia są takie same jak w `start`. Test obejmuje obie strony progów (11:59 i 12:00, rząd 9 i 10) oraz `row = null`.

### Pułapki

- Wydzielenie jednej strony `&&` / `||` przed osłoną (null, `instanceof`, `isEmpty()`).
- Scalenie dwóch identycznych wyrażeń w jedną zmienną, gdy wyrażenie ma efekt uboczny albo czyta czas. Wtedy zmienia się **liczba** ewaluacji (patrz s05).
- Nazwa opisująca składnię (`ternary1`, `tmp`) zamiast znaczenia.

### Pytanie do sali

Kiedy jedna zmienna `now = clock.instant()` zamiast dwóch wywołań zegara jest poprawką, a kiedy zmianą kontraktu?

## Scena s03. Stałe z nazwą zamiast magicznych liczb

**Temat ze slajdów:** 4.2. Wyodrębnienie stałej (Extract Constant); 4.10. Nazwane stałe zamiast magicznych liczb (Replace Magic Numbers with Named Constants)
**Pakiet:** `pl.training.workshop.m4.s03_magicnumbers` · **Test:** `scripts/warsztat.sh test m4/s03`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `OrderPricer.summary` jest pełen liczb bez nazw, a cztery dziesiątki oznaczają cztery różne decyzje biznesowe. Zamieniamy każdą liczbę z cennika na prywatną stałą z nazwą roli, osobno dla każdej reguły.

**Zasada:** Replace Magic Numbers usuwa ukrytą decyzję, a Extract Constant to mechanika tej zmiany. Nazwa opisuje rolę (`GROUP_MIN_TICKETS`), nie wartość (`TEN`), a dwa identyczne literały nie zawsze są tą samą wiedzą. Stała nie jest miejscem na konfigurację zmienianą bez wdrożenia, a `final` blokuje tylko przypisanie, nie zawartość.

**Efekt:** Każda kwota, stawka i próg w metodzie ma nazwę, a zmiana progu grupy nie przesunie już rzędu VIP. Piętnaście stałych pokazuje przy okazji, że cennik to osobna odpowiedzialność, którą jeszcze trzeba będzie przenieść.

### Co widzimy

`OrderPricer.summary` liczy bilety, opłatę online i punkty lojalnościowe. Liczby: 25.00, 32.00, 40.00, 0.25, 0.30, 0.40, 5.00, 12, 10, 10.00, 10, 0.90, 2.00, 0.00 i `BigDecimal.TEN`. Cztery "dziesiątki" oznaczają cztery różne decyzje biznesowe.

```java
if (t.row() >= 10) {                                   // od którego rzędu VIP
    p = p.add(new BigDecimal("10.00"));                // dopłata VIP
}
...
if (o.tickets().size() >= 10) {                        // próg grupy
    tickets = tickets.multiply(new BigDecimal("0.90"));
}
int points = tickets.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue(); // zł za punkt
```

### Krok 1: Extract Constant dla kwot z cennika

**Zmiany:**

1. Trzy ceny bazowe zapisane w wyborze według formatu zamieniamy na stałe `BASE_PRICE_2D`, `BASE_PRICE_3D` i `BASE_PRICE_IMAX` (Extract Constant, ⌥⌘C).
2. Tak samo dostają nazwy obniżka poranna (`MORNING_REDUCTION`), dopłata VIP (`VIP_SURCHARGE`), opłata online za bilet (`ONLINE_FEE_PER_TICKET`) i brak opłaty w kasie (`NO_FEE`).
3. Wszystkie stałe są prywatne, bo używa ich tylko `OrderPricer`. Progi i stawki zniżek zostają na razie liczbami.

**Przed (`OrderPricer.java`, metoda `summary`):**

```java
public String summary(Order o) {
    BigDecimal tickets = BigDecimal.ZERO;
    for (Ticket t : o.tickets()) {
        BigDecimal p = o.format() == 3 ? new BigDecimal("40.00")
                : o.format() == 2 ? new BigDecimal("32.00") : new BigDecimal("25.00");
        if (t.type().equals("S")) {
            p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.25")));
        } else if (t.type().equals("E")) {
            p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.30")));
        } else if (t.type().equals("C")) {
            p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.40")));
        }
        if (o.start().getHour() < 12) {
            p = p.subtract(new BigDecimal("5.00"));
        }
        if (t.row() >= 10) {
            p = p.add(new BigDecimal("10.00"));
        }
        tickets = tickets.add(p);
    }
    if (o.tickets().size() >= 10) {
        tickets = tickets.multiply(new BigDecimal("0.90"));
    }
    tickets = tickets.setScale(2, RoundingMode.HALF_UP);
    BigDecimal fee = o.online()
            ? new BigDecimal("2.00").multiply(BigDecimal.valueOf(o.tickets().size()))
            : new BigDecimal("0.00");
    int points = tickets.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue();
    return "Bilety: " + tickets + ", oplata: " + fee + ", razem: " + tickets.add(fee)
            + ", punkty: " + points;
}
```

**Po (`OrderPricer.java`, nowe stałe):**

```java
private static final BigDecimal BASE_PRICE_2D = new BigDecimal("25.00");
private static final BigDecimal BASE_PRICE_3D = new BigDecimal("32.00");
private static final BigDecimal BASE_PRICE_IMAX = new BigDecimal("40.00");
private static final BigDecimal MORNING_REDUCTION = new BigDecimal("5.00");
private static final BigDecimal VIP_SURCHARGE = new BigDecimal("10.00");
private static final BigDecimal ONLINE_FEE_PER_TICKET = new BigDecimal("2.00");
private static final BigDecimal NO_FEE = new BigDecimal("0.00");
```

**Po (`OrderPricer.java`, metoda `summary`):**

```java
public String summary(Order o) {
    BigDecimal tickets = BigDecimal.ZERO;
    for (Ticket t : o.tickets()) {
        BigDecimal p = o.format() == 3 ? BASE_PRICE_IMAX
                : o.format() == 2 ? BASE_PRICE_3D : BASE_PRICE_2D;
        if (t.type().equals("S")) {
            p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.25")));
        } else if (t.type().equals("E")) {
            p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.30")));
        } else if (t.type().equals("C")) {
            p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.40")));
        }
        if (o.start().getHour() < 12) {
            p = p.subtract(MORNING_REDUCTION);
        }
        if (t.row() >= 10) {
            p = p.add(VIP_SURCHARGE);
        }
        tickets = tickets.add(p);
    }
    if (o.tickets().size() >= 10) {
        tickets = tickets.multiply(new BigDecimal("0.90"));
    }
    tickets = tickets.setScale(2, RoundingMode.HALF_UP);
    BigDecimal fee = o.online()
            ? ONLINE_FEE_PER_TICKET.multiply(BigDecimal.valueOf(o.tickets().size()))
            : NO_FEE;
    int points = tickets.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue();
    return "Bilety: " + tickets + ", oplata: " + fee + ", razem: " + tickets.add(fee)
            + ", punkty: " + points;
}
```

**Uruchom:** `scripts/warsztat.sh test m4/s03` - 17 testów zielonych.
**Co powiedzieć:** `BigDecimal` jest niezmienny, więc `static final` rzeczywiście jest stałą. Stała jest prywatna, bo ma jednego właściciela.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m4/s03 0 1`

### Krok 2: Replace Magic Numbers - progi reguł

**Zmiany:**

1. Liczba 10 w warunku miejsca VIP dostaje nazwę `VIP_FROM_ROW` (Extract Constant, ⌥⌘C). IntelliJ zapyta o zastąpienie wszystkich wystąpień liczby 10. Odmów, bo każda z nich oznacza inną regułę.
2. Próg zniżki grupowej dostaje własną stałą `GROUP_MIN_TICKETS`, a mnożnik 0.90 stałą `GROUP_PRICE_FACTOR`.
3. Dzielnik przy punktach lojalnościowych (`BigDecimal.TEN`) dostaje nazwę `AMOUNT_PER_LOYALTY_POINT`, czyli kwota, za którą klient dostaje jeden punkt.
4. Godzina 12 dostaje nazwę `MORNING_ENDS_AT_HOUR`.

**Przed (`OrderPricer.java`, metoda `summary`):**

```java
public String summary(Order o) {
    BigDecimal tickets = BigDecimal.ZERO;
    for (Ticket t : o.tickets()) {
        BigDecimal p = o.format() == 3 ? BASE_PRICE_IMAX
                : o.format() == 2 ? BASE_PRICE_3D : BASE_PRICE_2D;
        if (t.type().equals("S")) {
            p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.25")));
        } else if (t.type().equals("E")) {
            p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.30")));
        } else if (t.type().equals("C")) {
            p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.40")));
        }
        if (o.start().getHour() < 12) {
            p = p.subtract(MORNING_REDUCTION);
        }
        if (t.row() >= 10) {
            p = p.add(VIP_SURCHARGE);
        }
        tickets = tickets.add(p);
    }
    if (o.tickets().size() >= 10) {
        tickets = tickets.multiply(new BigDecimal("0.90"));
    }
    tickets = tickets.setScale(2, RoundingMode.HALF_UP);
    BigDecimal fee = o.online()
            ? ONLINE_FEE_PER_TICKET.multiply(BigDecimal.valueOf(o.tickets().size()))
            : NO_FEE;
    int points = tickets.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue();
    return "Bilety: " + tickets + ", oplata: " + fee + ", razem: " + tickets.add(fee)
            + ", punkty: " + points;
}
```

**Po (`OrderPricer.java`, nowe stałe):**

```java
private static final int MORNING_ENDS_AT_HOUR = 12;
private static final int VIP_FROM_ROW = 10;
private static final int GROUP_MIN_TICKETS = 10;
private static final BigDecimal GROUP_PRICE_FACTOR = new BigDecimal("0.90");
private static final BigDecimal AMOUNT_PER_LOYALTY_POINT = BigDecimal.TEN;
```

**Po (`OrderPricer.java`, metoda `summary`):**

```java
public String summary(Order o) {
    BigDecimal tickets = BigDecimal.ZERO;
    for (Ticket t : o.tickets()) {
        BigDecimal p = o.format() == 3 ? BASE_PRICE_IMAX
                : o.format() == 2 ? BASE_PRICE_3D : BASE_PRICE_2D;
        if (t.type().equals("S")) {
            p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.25")));
        } else if (t.type().equals("E")) {
            p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.30")));
        } else if (t.type().equals("C")) {
            p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.40")));
        }
        if (o.start().getHour() < MORNING_ENDS_AT_HOUR) {
            p = p.subtract(MORNING_REDUCTION);
        }
        if (t.row() >= VIP_FROM_ROW) {
            p = p.add(VIP_SURCHARGE);
        }
        tickets = tickets.add(p);
    }
    if (o.tickets().size() >= GROUP_MIN_TICKETS) {
        tickets = tickets.multiply(GROUP_PRICE_FACTOR);
    }
    tickets = tickets.setScale(2, RoundingMode.HALF_UP);
    BigDecimal fee = o.online()
            ? ONLINE_FEE_PER_TICKET.multiply(BigDecimal.valueOf(o.tickets().size()))
            : NO_FEE;
    int points = tickets.divide(AMOUNT_PER_LOYALTY_POINT, 0, RoundingMode.DOWN).intValue();
    return "Bilety: " + tickets + ", oplata: " + fee + ", razem: " + tickets.add(fee)
            + ", punkty: " + points;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** jeśli dyrekcja zmieni próg grupy na 8, rząd VIP nie może się przesunąć razem z nim. Nazwa opisuje rolę (`GROUP_MIN_TICKETS`), a nie wartość (`TEN`). Extract Constant to mechanika, a Replace Magic Number to powód.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m4/s03 1 2`

### Krok 3: Extract Constant dla stawek zniżek

**Zmiany:**

1. Stawka zniżki studenckiej 0.25 dostaje nazwę `STUDENT_DISCOUNT` (Extract Constant, ⌥⌘C).
2. Tak samo powstają `SENIOR_DISCOUNT` (0.30) i `CHILD_DISCOUNT` (0.40).
3. Obliczenie się nie zmienia: nadal mnożymy cenę przez "jeden minus zniżka".

**Przed (`OrderPricer.java`, fragment metody `summary`):**

```java
if (t.type().equals("S")) {
    p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.25")));
} else if (t.type().equals("E")) {
    p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.30")));
} else if (t.type().equals("C")) {
    p = p.multiply(BigDecimal.ONE.subtract(new BigDecimal("0.40")));
}
```

**Po (`OrderPricer.java`, nowe stałe):**

```java
private static final BigDecimal STUDENT_DISCOUNT = new BigDecimal("0.25");
private static final BigDecimal SENIOR_DISCOUNT = new BigDecimal("0.30");
private static final BigDecimal CHILD_DISCOUNT = new BigDecimal("0.40");
```

**Po (`OrderPricer.java`, ten sam fragment metody `summary`):**

```java
if (t.type().equals("S")) {
    p = p.multiply(BigDecimal.ONE.subtract(STUDENT_DISCOUNT));
} else if (t.type().equals("E")) {
    p = p.multiply(BigDecimal.ONE.subtract(SENIOR_DISCOUNT));
} else if (t.type().equals("C")) {
    p = p.multiply(BigDecimal.ONE.subtract(CHILD_DISCOUNT));
}
```

(reszta metody `summary` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** każda kwota, stawka i próg w metodzie ma już nazwę. Zostały tylko liczby 2 i 3 oznaczające format seansu. To kody typu, a nie pozycje cennika, i zajmuje się nimi osobna refaktoryzacja (Replace Type Code with Class, moduł 6). Następny ruch (już nie w tej scenie) to przeniesienie cennika do własnej klasy, bo stałe pokazują, że to osobna odpowiedzialność.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m4/s03 2 3`

### Rozwiązanie i uzasadnienie

`step3/OrderPricer`: piętnaście prywatnych stałych, każda z nazwą roli. Trzy progi o wartości 10 mają trzy różne nazwy, bo zmieniają się z różnych powodów. Test obejmuje 9 i 10 biletów, 12:00 i rano, kasę i online.

### Pułapki

- `final` blokuje tylko przypisanie. `static final List` z `new ArrayList<>()` każdy może zmodyfikować. Test `finalDoesNotMakeACollectionConstant` pokazuje to na liście typów zniżkowych, a `List.of` rzuca `UnsupportedOperationException`.
- Publiczne `static final int` / `String` to stała czasu kompilacji. Kompilator wkleja wartość do klas klienta, więc po zmianie `VIP_FROM_ROW` klient bez rekompilacji widzi starą wartość. `static final BigDecimal` nie jest wklejany.
- Stała dla czegoś, co jest konfiguracją (ceny zmieniane bez wdrożenia). Wtedy miejsce jest w konfiguracji albo w bazie, a nie w kodzie.
- Jedna stała `TEN` dla czterech reguł.

### Pytanie do sali

Które z tych stałych w prawdziwym kinie powinny być konfiguracją, a nie kodem? Po czym to poznać?

## Scena s04. Extract Method - przepływ danych i wiele wyjść

**Temat ze slajdów:** 4.1. Wyodrębnienie metody (Extract Method)
**Pakiet:** `pl.training.workshop.m4.s04_extractmethod` · **Test:** `scripts/warsztat.sh test m4/s04`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `TicketSummary.describe` liczy cenę, sumę i liczbę miejsc VIP, a potem składa dokument, i to wszystko w jednej metodzie z komentarzami zamiast nazw. Wydzielamy bloki do metod, a pętlę z dwoma wyjściami najpierw rozdzielamy przez Split Loop.

**Zasada:** Extract Method przenosi spójny fragment do metody, gdy nazwa wyrazi intencję lepiej niż szczegóły, a sama długość nie jest powodem. Kluczowa jest analiza przepływu danych: co wchodzi jako parametr, co wychodzi jako wynik. Gdy fragment ma kilka wyjść, dzielimy go albo tworzymy obiekt wyniku, a nie zwracamy tablicy czy mutowalnego holdera.

**Efekt:** Metoda publiczna czyta się jak spis treści, a obliczenia są oddzielone od renderowania, bez zmiany sygnatury ani formatu. Kosztem są dwa przejścia po liście rzędów, pomijalne wobec czytelności.

### Co widzimy

`TicketSummary.describe` liczy cenę bazową, sumę i liczbę miejsc VIP, a na końcu składa dokument. Komentarze `// cena bazowa`, `// suma i liczba miejsc VIP`, `// dokument` to naturalne granice metod. Pętla ma jednak **dwa wyjścia**: `subtotal` i `vipSeats`.

```java
BigDecimal subtotal = BigDecimal.ZERO;
int vipSeats = 0;
for (int row : order.rows()) {
    BigDecimal price = base;
    if (row >= 10) {
        price = price.add(new BigDecimal("10.00"));
        vipSeats++;
    }
    subtotal = subtotal.add(price);
}
```

### Krok 1: Extract Method dla bloku z jednym wyjściem

**Zmiany:**

1. Blok pod komentarzem `// cena bazowa` (od deklaracji `BigDecimal base;` do końca `if` z porankiem) wydzielamy (Extract Method) do prywatnej metody `basePrice(Order order)`.
2. Analiza przepływu danych: do bloku wchodzi tylko `order`, wychodzi tylko `base` - metoda przyjmuje `Order` i zwraca `BigDecimal`.
3. Komentarz `// cena bazowa formatu` znika - zastąpiła go nazwa metody.

**Przed:**

```java
// cena bazowa formatu
BigDecimal base;
if (order.format().equals("IMAX")) {
    base = new BigDecimal("40.00");
} else if (order.format().equals("3D")) {
    base = new BigDecimal("32.00");
} else {
    base = new BigDecimal("25.00");
}
if (order.start().getHour() < 12) {
    base = base.subtract(new BigDecimal("5.00"));
}
```

**Po:**

```java
BigDecimal base = basePrice(order);
```

(w miejscu całego bloku; reszta `describe` bez zmian; na końcu klasy dochodzi nowa metoda)

```java
private BigDecimal basePrice(Order order) {
    BigDecimal base;
    if (order.format().equals("IMAX")) {
        base = new BigDecimal("40.00");
    } else if (order.format().equals("3D")) {
        base = new BigDecimal("32.00");
    } else {
        base = new BigDecimal("25.00");
    }
    if (order.start().getHour() < 12) {
        base = base.subtract(new BigDecimal("5.00"));
    }
    return base;
}
```

**Uruchom:** `scripts/warsztat.sh test m4/s04` - 16 testów zielonych.
**Co powiedzieć:** blok z jednym wyjściem to najprostszy przypadek, IDE robi to bezpiecznie. Komentarz stał się nazwą metody.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m4/s04 0 1`

### Krok 2: Split Loop, potem dwa razy Extract Method

**Zmiany:**

1. Próba wydzielenia całej pętli w jedną metodę kończy się odmową: fragment ma dwa wyjścia, `subtotal` i `vipSeats`. To jest moment dydaktyczny.
2. Kopiujemy pętlę (Split Loop): z pierwszej kopii usuwamy wszystko, co dotyczy `vipSeats` (zostaje zliczanie `subtotal` z `setScale` na końcu), z drugiej wszystko, co dotyczy `subtotal` (zostaje licznik `vipSeats`). Uruchamiamy test.
3. Każdą pętlę wydzielamy (Extract Method) do prywatnej metody: `subtotal(Order order, BigDecimal base)` i `vipSeats(Order order)` - każda ma już jedno wyjście.

**Przed:**

```java
BigDecimal subtotal = BigDecimal.ZERO;
int vipSeats = 0;
for (int row : order.rows()) {
    BigDecimal price = base;
    if (row >= 10) {
        price = price.add(new BigDecimal("10.00"));
        vipSeats++;
    }
    subtotal = subtotal.add(price);
}
subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
```

**Po:**

```java
BigDecimal subtotal = subtotal(order, base);
int vipSeats = vipSeats(order);
```

(w miejscu pętli; nowe metody na końcu klasy)

```java
private BigDecimal subtotal(Order order, BigDecimal base) {
    BigDecimal subtotal = BigDecimal.ZERO;
    for (int row : order.rows()) {
        BigDecimal price = base;
        if (row >= 10) {
            price = price.add(new BigDecimal("10.00"));
        }
        subtotal = subtotal.add(price);
    }
    return subtotal.setScale(2, RoundingMode.HALF_UP);
}

private int vipSeats(Order order) {
    int vipSeats = 0;
    for (int row : order.rows()) {
        if (row >= 10) {
            vipSeats++;
        }
    }
    return vipSeats;
}
```

**Uruchom:** test po Split Loop i po każdej ekstrakcji.
**Co powiedzieć:** zamiast zwracać parę (record z dwoma polami) rozdzielamy odpowiedzialności. Dwa przejścia po liście to koszt pomijalny wobec czytelności. Jeśli wydajność miałaby znaczenie, mierzymy, a nie zgadujemy.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m4/s04 1 2`

### Krok 3: Extract Method dla renderowania

**Zmiany:**

1. Blok pod komentarzem `// dokument` wydzielamy (Extract Method) do prywatnej metody `render(Order order, BigDecimal subtotal, int vipSeats)`; komentarz znika.
2. Zmienną `base` wstawiamy w miejsce jedynego użycia (Inline Variable): `subtotal(order, basePrice(order))`.
3. `describe` to już tylko trzy linie: policz sumę, policz miejsca VIP, wyrenderuj dokument.

**Przed:**

```java
BigDecimal base = basePrice(order);
BigDecimal subtotal = subtotal(order, base);
int vipSeats = vipSeats(order);

// dokument
StringBuilder text = new StringBuilder();
text.append("BILETY: ").append(order.title()).append('\n');
...
return text.toString();
```

**Po:**

```java
public String describe(Order order) {
    BigDecimal subtotal = subtotal(order, basePrice(order));
    int vipSeats = vipSeats(order);
    return render(order, subtotal, vipSeats);
}
```

(nowa metoda na końcu klasy; `basePrice`, `subtotal` i `vipSeats` bez zmian)

```java
private String render(Order order, BigDecimal subtotal, int vipSeats) {
    StringBuilder text = new StringBuilder();
    text.append("BILETY: ").append(order.title()).append('\n');
    text.append("Format: ").append(order.format())
            .append(", start ").append(order.start()).append('\n');
    text.append("Miejsc: ").append(order.rows().size());
    if (vipSeats > 0) {
        text.append(" (w tym VIP: ").append(vipSeats).append(')');
    }
    text.append('\n');
    text.append("Razem: ").append(subtotal).append('\n');
    return text.toString();
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** metoda publiczna czyta się jak spis treści. Obliczenia są oddzielone od prezentacji, więc przygotowaliśmy grunt pod Extract Class.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m4/s04 2 3`

### Rozwiązanie i uzasadnienie

`step3/TicketSummary`: cztery prywatne metody, każda z jednym wyjściem. Nie zmieniliśmy sygnatury publicznej ani formatu dokumentu, co potwierdza test równoważności na czterech przypadkach (w tym zamówienie puste i same miejsca VIP).

### Pułapki

- Ekstrakcja bloku, który modyfikuje zmienną lokalną używaną dalej, bez zwrócenia jej wartości. IDE tego pilnuje, ręczne kopiowanie nie.
- Zwracanie tablicy `Object[]` albo mutowalnego "holdera" tylko po to, żeby wyciągnąć dwa wyniki.
- Nazwa metody opisująca "jak" (`loopRows`) zamiast "co" (`vipSeats`).

### Pytanie do sali

Kiedy zamiast Split Loop lepiej zwrócić record z dwoma polami?

## Scena s05. Inline Variable - liczba i moment ewaluacji

**Temat ze slajdów:** 4.3. Wklejenie zmiennej (Inline Variable)
**Pakiet:** `pl.training.workshop.m4.s05_inlinevariable` · **Test:** `scripts/warsztat.sh test m4/s05`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `TicketIssuer.issue` ma sześć zmiennych lokalnych, które wyglądają na zbędne, ale trzy z nich chronią pojedynczy efekt uboczny, pojedynczy odczyt zegara i wybór przeciążenia. Wklejamy tylko bezpieczne zmienne, a przy `price` najpierw usuwamy niejednoznaczność nazwą przeciążenia.

**Zasada:** Inline Variable usuwa zmienną, której nazwa nic nie wnosi, ale zmienia liczbę i moment ewaluacji inicjalizatora. Wyrażenie z efektem ubocznym albo odczytem czasu po wklejeniu wykona się tyle razy, ile jest użyć. Jawny typ zmiennej jest też typem docelowym, który wybiera przeciążenie - to nie jest ozdoba.

**Efekt:** Znikają `label`, `holdUntil` i `price`, a `number`, `issuedAt` i `code` zostają celowo i warto je opisać. Wynik jest identyczny, co potwierdza test z tykającym zegarem.

### Co widzimy

`TicketIssuer.issue` ma sześć zmiennych lokalnych. Wyglądają na zbędne, ale trzy z nich trzymają wynik, którego **nie wolno** obliczyć ponownie:

```java
int number = nextNumber();          // efekt uboczny: każde wywołanie zużywa numer
Instant issuedAt = clock.instant(); // odczyt czasu: każde wywołanie to inna chwila
String code = screeningCode + "-" + number;
double price = basePrice(format);   // int -> double: typ zmiennej wybiera przeciążenie money
String label = "Bilet " + code + ", cena " + money(price)
        + ", oplata " + money(ONLINE_FEE_GROSZE);
Instant holdUntil = issuedAt.plus(HOLD);
return new Ticket(code, label, issuedAt, holdUntil);
```

`money(double zloty)` i `money(int grosze)` to dwa przeciążenia o tej samej nazwie i różnych jednostkach.

**Pokaz pułapki (przed krokiem 1):** wklej po kolei wszystkie zmienne lokalne (Inline Variable, ⌥⌘N). Samo wklejenie `number` jeszcze nie szkodzi, bo używa jej tylko `code`. Numer zużywa się dwa razy dopiero wtedy, gdy wkleisz także `code`, które jest użyte w dwóch miejscach. Kod się kompiluje, IDE nie protestuje, bo nie wie, że `nextNumber()` ma efekt uboczny, a `clock.instant()` zależy od czasu. Test równoważności jest czerwony: etykieta ma numer 2, a kod numer 1, rezerwacja trzyma o sekundę za długo (fake zegar tyka przy każdym odczycie), a cena 40 zł to "0.40". Cofnij (⌘Z). Te same trzy objawy dokumentuje stale `S05InlineTrapTest`.

### Krok 1: Inline Variable dla czystego wyrażenia użytego raz

**Zmiany:**

1. Wyrażenie ze zmiennej `label` przenosimy wprost do wywołania konstruktora `Ticket` (Inline Variable, ⌥⌘N).
2. Deklaracja zmiennej `label` znika. Pozostałe pięć zmiennych zostaje bez zmian.

**Przed (`TicketIssuer.java`, metoda `issue`):**

```java
public Ticket issue(String screeningCode, int format) {
    int number = nextNumber();
    Instant issuedAt = clock.instant();
    String code = screeningCode + "-" + number;
    double price = basePrice(format);
    String label = "Bilet " + code + ", cena " + money(price)
            + ", oplata " + money(ONLINE_FEE_GROSZE);
    Instant holdUntil = issuedAt.plus(HOLD);
    return new Ticket(code, label, issuedAt, holdUntil);
}
```

**Po (`TicketIssuer.java`, metoda `issue`):**

```java
public Ticket issue(String screeningCode, int format) {
    int number = nextNumber();
    Instant issuedAt = clock.instant();
    String code = screeningCode + "-" + number;
    double price = basePrice(format);
    Instant holdUntil = issuedAt.plus(HOLD);
    return new Ticket(code,
            "Bilet " + code + ", cena " + money(price)
                    + ", oplata " + money(ONLINE_FEE_GROSZE),
            issuedAt, holdUntil);
}
```

**Uruchom:** `scripts/warsztat.sh test m4/s05` - 11 testów zielonych.
**Co powiedzieć:** wyrażenie jest czyste i użyte raz, a nazwa parametru rekordu (`label`) mówi to samo co zmienna. To podręcznikowy bezpieczny inline.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m4/s05 0 1`

### Krok 2: Inline Variable, który czyta zmienną, a nie zegar

**Zmiany:**

1. Wyrażenie `issuedAt.plus(HOLD)` przenosimy ze zmiennej `holdUntil` do wywołania konstruktora `Ticket` (Inline Variable, ⌥⌘N).
2. Zmienna `issuedAt` zostaje. Jest teraz użyta dwa razy, ale zegar nadal odczytujemy tylko raz.

**Przed (`TicketIssuer.java`, metoda `issue`):**

```java
public Ticket issue(String screeningCode, int format) {
    int number = nextNumber();
    Instant issuedAt = clock.instant();
    String code = screeningCode + "-" + number;
    double price = basePrice(format);
    Instant holdUntil = issuedAt.plus(HOLD);
    return new Ticket(code,
            "Bilet " + code + ", cena " + money(price)
                    + ", oplata " + money(ONLINE_FEE_GROSZE),
            issuedAt, holdUntil);
}
```

**Po (`TicketIssuer.java`, metoda `issue`):**

```java
public Ticket issue(String screeningCode, int format) {
    int number = nextNumber();
    Instant issuedAt = clock.instant();
    String code = screeningCode + "-" + number;
    double price = basePrice(format);
    return new Ticket(code,
            "Bilet " + code + ", cena " + money(price)
                    + ", oplata " + money(ONLINE_FEE_GROSZE),
            issuedAt, issuedAt.plus(HOLD));
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** ten inline jest bezpieczny, bo inicjalizator czyta **zmienną** `issuedAt`, która zamroziła jeden odczyt zegara. Gdybyśmy wcześniej zrobili inline `issuedAt`, ten sam ruch dałby dwa różne odczyty czasu.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m4/s05 1 2`

### Krok 3: najpierw Rename przeciążenia, potem Inline `price`

**Zmiany:**

1. Przeciążenie `money(int grosze)` dostaje własną nazwę `moneyFromGrosze` (Rename, ⇧F6). Wywołanie dla opłaty online zmienia się razem z nim.
2. Dopiero teraz wklejamy zmienną `price` (Inline Variable, ⌥⌘N). Została jedna metoda `money`, która przyjmuje `double`, więc liczba całkowita z `basePrice(format)` jest zamieniana na `double` tak samo jak wcześniej w zmiennej.
3. Zmienne `number`, `issuedAt` i `code` zostają.

**Przed (`TicketIssuer.java`, metoda `issue`):**

```java
public Ticket issue(String screeningCode, int format) {
    int number = nextNumber();
    Instant issuedAt = clock.instant();
    String code = screeningCode + "-" + number;
    double price = basePrice(format);
    return new Ticket(code,
            "Bilet " + code + ", cena " + money(price)
                    + ", oplata " + money(ONLINE_FEE_GROSZE),
            issuedAt, issuedAt.plus(HOLD));
}
```

**Przed (`TicketIssuer.java`, przeciążenia metody `money`):**

```java
/** Kwota w złotych. */
private static String money(double zloty) {
    return String.format(Locale.ROOT, "%.2f", zloty);
}

/** Kwota w groszach - ta sama nazwa, inna jednostka. */
private static String money(int grosze) {
    return String.format(Locale.ROOT, "%d.%02d", grosze / 100, grosze % 100);
}
```

**Po (`TicketIssuer.java`, metoda `issue`):**

```java
public Ticket issue(String screeningCode, int format) {
    int number = nextNumber();
    Instant issuedAt = clock.instant();
    String code = screeningCode + "-" + number;
    return new Ticket(code,
            "Bilet " + code + ", cena " + money(basePrice(format))
                    + ", oplata " + moneyFromGrosze(ONLINE_FEE_GROSZE),
            issuedAt, issuedAt.plus(HOLD));
}
```

**Po (`TicketIssuer.java`, dwie metody z osobnymi nazwami):**

```java
/** Kwota w złotych. */
private static String money(double zloty) {
    return String.format(Locale.ROOT, "%.2f", zloty);
}

/** Kwota w groszach - osobna nazwa, osobna jednostka. */
private static String moneyFromGrosze(int grosze) {
    return String.format(Locale.ROOT, "%d.%02d", grosze / 100, grosze % 100);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** typ zmiennej lokalnej to typ docelowy, który wybiera przeciążenie. Najpierw usuwamy niejednoznaczność nazwą, a dopiero potem inline. `number` i `issuedAt` zostają celowo, a powód można zapisać przy nich w komentarzu.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m4/s05 2 3`

### Rozwiązanie i uzasadnienie

`step3/TicketIssuer`: zostały trzy zmienne (`number`, `issuedAt`, `code`), bo każda chroni pojedynczą ewaluację albo nazywa pojęcie. Zniknęły te, które nic nie wnosiły. Test równoważności używa ręcznego `TickingClock` (każdy odczyt +1 s), więc wykryłby każde podwójne czytanie zegara.

### Pułapki

- Inline zmiennej z inicjalizatorem, który ma efekt uboczny (`nextSequence()`, `iterator.next()`, `queue.poll()`), zmienia **liczbę** wywołań.
- Inline odczytu czasu, losowości albo I/O zmienia **moment** i liczbę odczytów, a test z `Clock.fixed` tego nie wykryje. Dlatego zegar w teście tyka.
- Inline zmiennej o jawnym typie (`double`, `long`, `Integer`) może wybrać inne przeciążenie albo dodać/usunąć unboxing.
- Lambda wymaga typu docelowego: `var f = () -> ...` się nie skompiluje, a inline zmiennej z lambdą do `Object` też nie.

### Pytanie do sali

Jak w teście wykryć, że kod czyta zegar dwa razy, skoro `Clock.fixed` zawsze zwraca tę samą chwilę?

## Scena s06. Inline Method i nadpisanie w podklasie

**Temat ze slajdów:** 4.3. Wklejenie metody (Inline Method)
**Pakiet:** `pl.training.workshop.m4.s06_inlinemethod` · **Test:** `scripts/warsztat.sh test m4/s06`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `TicketPricing` ma trzy małe metody: dwa prywatne pośredniki i chroniony hak `bookingFee()`, nadpisany w wersji internetowej. Wklejamy pośredniki, ale hak zostaje, bo wklejenie jego ciała zabiłoby nadpisanie.

**Zasada:** Inline Method usuwa pośrednictwo, które nie dodaje znaczenia, a najbezpieczniejszy jest prywatny, niepolimorficzny delegat z jednym wywołaniem. Wklejenie ciała metody nadpisywanej usuwa dynamiczną dyspozycję, a przy `synchronized` albo proxy znika blokada lub transakcja. Liczba linii nie przesądza - metoda z nazwą z domeny zostaje.

**Efekt:** `total` wprost pokazuje "cena + opłata", a kasa i internet liczą tak jak wcześniej. Hak `bookingFee()` zostaje, bo zachowanie podklasy jest częścią kontraktu klasy bazowej.

### Co widzimy

`TicketPricing` ma trzy małe metody, które "wyglądają na trywialne": dwa prywatne pośredniki (`base`, `addFee`) i chroniony hak `bookingFee()`, nadpisany w `OnlineTicketPricing` (+2.00).

```java
public BigDecimal total(Ticket ticket) {
    return addFee(price(ticket));
}

protected BigDecimal bookingFee() {        // kasa: 0.00, OnlineTicketPricing: 2.00
    return new BigDecimal("0.00");
}

private BigDecimal base(Ticket ticket) {
    return basePrice(ticket.format());
}
```

### Krok 1: Inline Method trywialnego delegata

**Zmiany:**

1. W metodzie `price` zamiast `base(ticket)` wywołujemy od razu `basePrice(ticket.format())` (Inline Method, ⌥⌘N).
2. Prywatna metoda `base` znika, bo miała tylko to jedno wywołanie. W oknie IntelliJ wybierz "Inline all and remove the method".

**Przed (`TicketPricing.java`, metody `price` i `base`):**

```java
public BigDecimal price(Ticket ticket) {
    BigDecimal price = base(ticket);
    return ticket.start().isBefore(LocalTime.NOON) ? price.subtract(MORNING_REDUCTION) : price;
}
```

```java
private BigDecimal base(Ticket ticket) {
    return basePrice(ticket.format());
}
```

**Po (`TicketPricing.java`, metoda `price`):**

```java
public BigDecimal price(Ticket ticket) {
    BigDecimal price = basePrice(ticket.format());
    return ticket.start().isBefore(LocalTime.NOON) ? price.subtract(MORNING_REDUCTION) : price;
}
```

(metody `total`, `bookingFee`, `addFee` i `basePrice` oraz klasa `OnlineTicketPricing` bez zmian)

**Uruchom:** `scripts/warsztat.sh test m4/s06` - 19 testów zielonych (kasa i internet).
**Co powiedzieć:** prywatny, niepolimorficzny delegat z jednym wywołaniem to najbezpieczniejszy możliwy inline. Nazwa `base` nic nie dodawała do `basePrice`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m4/s06 0 1`

### Krok 2: Inline Method wywołującego hak, a nie samego haka

**Pokaz pułapki (przed właściwym ruchem):** ustaw kursor na `bookingFee()` w klasie bazowej i wybierz Inline Method (⌥⌘N). IntelliJ ostrzeże, że metoda jest nadpisywana, albo odmówi. Ręczne wklejenie ciała dałoby `price(ticket).add(new BigDecimal("0.00"))` i internet sprzedawałby bez opłaty. Test `S06InlineOverriddenMethodTrapTest` pokazuje dokładnie ten wynik: `40.00` zamiast `42.00`. Zamknij dialog.

**Zmiany:**

1. W metodzie `total` zamiast wywołania `addFee` zapisujemy wprost "cena plus opłata" (Inline Method, ⌥⌘N).
2. Prywatna metoda `addFee` znika.
3. Wywołanie `bookingFee()` zostaje wywołaniem. Nie wklejamy jego ciała, bo `OnlineTicketPricing` nadpisuje tę metodę i dolicza 2.00.

**Przed (`TicketPricing.java`, metody `total` i `addFee`):**

```java
public BigDecimal total(Ticket ticket) {
    return addFee(price(ticket));
}
```

```java
private BigDecimal addFee(BigDecimal price) {
    return price.add(bookingFee());
}
```

**Po (`TicketPricing.java`, metoda `total` oraz metoda `bookingFee`, która zostaje bez zmian):**

```java
public BigDecimal total(Ticket ticket) {
    return price(ticket).add(bookingFee());
}

/** Kasa nie pobiera opłaty rezerwacyjnej. Nadpisywane w OnlineTicketPricing. */
protected BigDecimal bookingFee() {
    return new BigDecimal("0.00");
}
```

(metody `price` i `basePrice` oraz klasa `OnlineTicketPricing` bez zmian)

**Uruchom:** test zielony, `onlineTotalsStayTheSame` nadal daje 42.00.
**Co powiedzieć:** wklejamy **wywołanie** metody polimorficznej, więc dynamiczna dyspozycja zostaje. Wklejenie **ciała** metody nadpisywanej zabija nadpisanie po cichu, a podklasa kompiluje się dalej, z poprawnym `@Override`.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m4/s06 1 2`

### Rozwiązanie i uzasadnienie

`step2/TicketPricing`: bez pośredników, `total` wprost pokazuje "cena + opłata", a `bookingFee()` zostaje hakiem dla podklasy. Test równoważności uruchamia **obie** klasy, bo zachowanie podklasy jest częścią kontraktu klasy bazowej.

### Pułapki

- Inline metody nadpisywanej albo implementującej interfejs usuwa dynamiczną dyspozycję.
- Inline metody `synchronized` usuwa blokadę. Inline metody wywoływanej przez proxy (`@Transactional`, `@PreAuthorize`) usuwa transakcję albo autoryzację.
- Parametr użyty w ciele dwa razy, a w wywołaniu argument z efektem ubocznym: po inline efekt wykona się dwa razy (IntelliJ zwykle wprowadza wtedy zmienną, a ręczne wklejanie tego nie zrobi).
- Liczba linii nie przesądza. Metoda o nazwie z domeny (`qualifiesForGroupDiscount`) zostaje, nawet jeśli ma jedną linię.

### Pytanie do sali

Jak test klasy bazowej ma "wiedzieć" o podklasach, które jeszcze nie istnieją albo są w innym module?

## Scena s07. Move Method - Feature Envy i pułapka przeciążenia

**Temat ze slajdów:** 4.5. Przeniesienie metody (Move Method)
**Pakiet:** `pl.training.workshop.m4.s07_movemethod` · **Test:** `scripts/warsztat.sh test m4/s07`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `BookingPrinter` ma dwie metody, które używają wyłącznie danych `Screening`. Przenosimy je do seansu i zmieniamy im nazwy, ale typ parametru `Integer` zostaje bez zmian.

**Zasada:** Move Method przenosi zachowanie do klasy, która ma jego dane i odpowiedzialność. Feature Envy to sygnał do analizy, a nie nakaz, bo metoda koordynująca kilka obiektów może zostać na miejscu. Przeniesienie zmienia kontekst typów, więc zmiana typu parametru przy okazji (`Integer` na `int`) może po cichu wybrać inne przeciążenie, tu `remove(int index)` zamiast `remove(Object)`.

**Efekt:** `Screening` ma `headline` i `freeSeatsWithout`, a `BookingPrinter` tylko składa wydruk, który jest identyczny. Parametr `Integer` wygląda na niekonsekwencję, więc jego powód zapisujemy w Javadoc.

### Co widzimy

`BookingPrinter` ma dwie metody, które używają **wyłącznie** danych `Screening`. `print` koordynuje `Booking` i `Screening`, więc zostaje.

```java
private String screeningLine(Screening s) {
    String format = switch (s.format()) { ... };
    return s.title() + " (" + format + "), sala " + s.hall() + ", "
            + s.start().toLocalDate() + " " + s.start().toLocalTime();
}

private List<Integer> remainingSeats(Screening s, Integer seat) {
    List<Integer> free = new ArrayList<>(s.freeSeats());
    free.remove(seat);          // Integer -> remove(Object): usuń MIEJSCE o tym numerze
    return free;
}
```

### Krok 1: Move Method - opis seansu

**Zmiany:**

1. Metodę `screeningLine` przenosimy z `BookingPrinter` do `Screening` (Move Method, F6). Parametr `s` znika, bo jego rolę przejmuje sam obiekt seansu.
2. Przeniesiona metoda dostaje nazwę `headline` (Rename, ⇧F6), a jej zmienna lokalna nazywa się teraz `formatName`, żeby nie myliła się z polem `format`.
3. `print` wywołuje `booking.screening().headline()` zamiast własnej metody pomocniczej.

**Przed (`BookingPrinter.java`, metody `print` i `screeningLine`):**

```java
public String print(Booking booking) {
    return "Rezerwacja " + booking.id() + "\n"
            + screeningLine(booking.screening()) + "\n"
            + "Miejsce: " + booking.seat() + "\n"
            + "Pozostale wolne: " + remainingSeats(booking.screening(), booking.seat()) + "\n";
}

private String screeningLine(Screening s) {
    String format = switch (s.format()) {
        case 3 -> "IMAX";
        case 2 -> "3D";
        default -> "2D";
    };
    return s.title() + " (" + format + "), sala " + s.hall() + ", "
            + s.start().toLocalDate() + " " + s.start().toLocalTime();
}
```

**Po (`Screening.java`, nowa metoda `headline`):**

```java
public String headline() {
    String formatName = switch (format) {
        case 3 -> "IMAX";
        case 2 -> "3D";
        default -> "2D";
    };
    return title + " (" + formatName + "), sala " + hall + ", "
            + start.toLocalDate() + " " + start.toLocalTime();
}
```

**Po (`BookingPrinter.java`, metoda `print`):**

```java
public String print(Booking booking) {
    return "Rezerwacja " + booking.id() + "\n"
            + booking.screening().headline() + "\n"
            + "Miejsce: " + booking.seat() + "\n"
            + "Pozostale wolne: " + remainingSeats(booking.screening(), booking.seat()) + "\n";
}
```

(metoda `remainingSeats` zostaje na razie w `BookingPrinter`)

**Uruchom:** `scripts/warsztat.sh test m4/s07` - 11 testów zielonych.
**Co powiedzieć:** metoda poszła tam, gdzie są jej dane. Wybór właściciela jest decyzją, a nie automatem: `print` też sięga do `Screening`, ale jej zadaniem jest złożenie wydruku z kilku obiektów.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m4/s07 0 1`

### Krok 2: Move Method - wolne miejsca, bez zmiany typu parametru

**Pokaz pułapki (przed właściwym ruchem):** przenieś `remainingSeats` (F6, cel `s`), a potem "posprzątaj" parametr `Integer seat` na `int seat`, bo pozostałe liczby w `Screening` (`format`, `hall`) też mają typ `int`. Kod się kompiluje, ale test jest czerwony. Przy miejscu 1 zostało `[1, 3, 4, 5]`, a przy miejscu 8 poleciał `IndexOutOfBoundsException`, bo teraz wołane jest `remove(int index)`. Cofnij zmianę.

**Zmiany:**

1. Metodę `remainingSeats` przenosimy z `BookingPrinter` do `Screening` (Move Method, F6) i nazywamy `freeSeatsWithout` (Rename, ⇧F6).
2. Typ parametru `Integer seat` zostaje bez zmian, dzięki czemu `free.remove(seat)` nadal usuwa miejsce o danym numerze, a nie element na danej pozycji.
3. Powód zapisujemy w Javadoc nad metodą, żeby nikt nie "uprościł" jej później.
4. `print` wywołuje `booking.screening().freeSeatsWithout(booking.seat())`.

**Przed (`BookingPrinter.java`, metody `print` i `remainingSeats`):**

```java
public String print(Booking booking) {
    return "Rezerwacja " + booking.id() + "\n"
            + booking.screening().headline() + "\n"
            + "Miejsce: " + booking.seat() + "\n"
            + "Pozostale wolne: " + remainingSeats(booking.screening(), booking.seat()) + "\n";
}

private List<Integer> remainingSeats(Screening s, Integer seat) {
    List<Integer> free = new ArrayList<>(s.freeSeats());
    free.remove(seat);
    return free;
}
```

**Po (`Screening.java`, nowa metoda `freeSeatsWithout`):**

```java
/**
 * Wolne miejsca bez wskazanego. Parametr MUSI zostać {@code Integer}: z {@code int}
 * wywołanie {@code remove} wybrałoby {@code remove(int index)} zamiast {@code remove(Object)}.
 */
public List<Integer> freeSeatsWithout(Integer seat) {
    List<Integer> free = new ArrayList<>(freeSeats);
    free.remove(seat);
    return free;
}
```

**Po (`BookingPrinter.java`, metoda `print`):**

```java
public String print(Booking booking) {
    return "Rezerwacja " + booking.id() + "\n"
            + booking.screening().headline() + "\n"
            + "Miejsce: " + booking.seat() + "\n"
            + "Pozostale wolne: " + booking.screening().freeSeatsWithout(booking.seat()) + "\n";
}
```

**Uruchom:** test zielony. `S07OverloadTrapTest` dokumentuje oba wyniki pułapki.
**Co powiedzieć:** przeniesienie metody zmienia kontekst typów: inne pola, inne typy, inne przeciążenia w zasięgu. Zwróć uwagę na trzeci przypadek testu: miejsce 2 na pozycji 2 **nie** odróżnia `remove(int)` od `remove(Object)`. Jeden przypadek testowy to za mało.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m4/s07 1 2`

### Rozwiązanie i uzasadnienie

`step2`: `Screening` ma zachowanie o seansie (`headline`, `freeSeatsWithout`), a `BookingPrinter` tylko składa wydruk. Wydruk jest identyczny dla trzech rezerwacji, w tym takich, gdzie numer miejsca różni się od indeksu.

### Pułapki

- Zmiana typu parametru "przy okazji" przenosin (`Integer` na `int`, `List` na `Collection`, `long` na `int`) wybiera inne przeciążenie.
- Metoda przenoszona z klasy, która ma podklasy nadpisujące tę metodę. Nadpisania zostają w starym miejscu i przestają działać.
- `synchronized` na metodzie po przeniesieniu blokuje **inny obiekt**.
- Publiczna metoda przeniesiona bez delegatu w starym miejscu psuje zewnętrznych klientów. Delegat może zostać jako fasada.

### Pytanie do sali

`print` też używa głównie danych `Booking` i `Screening`. Dlaczego nie przenosimy jej do `Booking`?

## Scena s08. Move Field - próg VIP należy do sali

**Temat ze slajdów:** 4.5. Przeniesienie pola (Move Field)
**Pakiet:** `pl.training.workshop.m4.s08_movefield` · **Test:** `scripts/warsztat.sh test m4/s08`
**Czas:** ~10 min

### W skrócie

**Co robimy:** Próg VIP `vipFromRow` siedzi w seansie, choć jest cechą sali, więc dwa seanse w tej samej sali mogą się różnić. Przenosimy pole do `Hall` przez getter, a potem zamieniamy odczyty surowego progu na pytanie o regułę.

**Zasada:** Move Field przenosi stan do właściciela, a zaczyna się od Self-Encapsulate Field, żeby mieć jedno miejsce odczytu. Najpierw migrujemy odczyty, potem zapisy, bez okresu z dwiema zapisywalnymi kopiami (dual write). Find Usages nie pokaże użyć przez refleksję, ORM ani serializację.

**Efekt:** Próg VIP ma jednego właściciela i jedną regułę `Hall.isVip`, a wycena miejsca się nie zmienia. Kosztem jest zmieniony konstruktor `Screening`, a w systemie z bazą danych także osobna migracja danych.

### Co widzimy

Od którego rzędu zaczynają się miejsca VIP, to cecha **sali**, a pole `vipFromRow` siedzi w **seansie**. Każdy seans w tej samej sali niesie własną kopię i nic nie pilnuje zgodności. `SeatPricer` czyta pole bezpośrednio (package-private).

```java
public final class Screening {
    private final Hall hall;
    private final int format;
    final int vipFromRow;
    ...
}
// SeatPricer
BigDecimal price = row >= screening.vipFromRow ? base.add(VIP_SURCHARGE) : base;
```

`S08SingleSourceOfTruthTest.startLetsScreeningsInOneHallDisagree` pokazuje, że w `start` ten sam fotel w tej samej sali bywa VIP albo nie, zależnie od seansu.

### Krok 1: Self-Encapsulate Field

**Zmiany:**

1. Pole `vipFromRow` w `Screening` staje się prywatne, a do odczytu powstaje metoda `vipFromRow()` (Refactor > Encapsulate Fields, tylko getter, z opcją "Use accessors even when field is accessible").
2. Metoda `isVip` w tej samej klasie czyta próg przez `vipFromRow()`, a nie wprost z pola.
3. `SeatPricer` też przechodzi na `screening.vipFromRow()`.

**Przed (`Screening.java`, pole, konstruktor i metoda `isVip`):**

```java
final int vipFromRow;

public Screening(Hall hall, int format, int vipFromRow) {
    this.hall = hall;
    this.format = format;
    this.vipFromRow = vipFromRow;
}

public boolean isVip(int row) {
    return row >= vipFromRow;
}
```

**Przed (`SeatPricer.java`, metoda `quote`):**

```java
public String quote(Screening screening, int row) {
    BigDecimal base = switch (screening.format()) {
        case 3 -> new BigDecimal("40.00");
        case 2 -> new BigDecimal("32.00");
        default -> new BigDecimal("25.00");
    };
    BigDecimal price = row >= screening.vipFromRow ? base.add(VIP_SURCHARGE) : base;
    return screening.hall().name() + ", rzad " + row
            + (screening.isVip(row) ? " (VIP)" : "") + ": " + price;
}
```

**Po (`Screening.java`, pole, konstruktor, akcesor i metoda `isVip`):**

```java
private final int vipFromRow;

public Screening(Hall hall, int format, int vipFromRow) {
    this.hall = hall;
    this.format = format;
    this.vipFromRow = vipFromRow;
}

public int vipFromRow() {
    return vipFromRow;
}

public boolean isVip(int row) {
    return row >= vipFromRow();
}
```

**Po (`SeatPricer.java`, metoda `quote`):**

```java
public String quote(Screening screening, int row) {
    BigDecimal base = switch (screening.format()) {
        case 3 -> new BigDecimal("40.00");
        case 2 -> new BigDecimal("32.00");
        default -> new BigDecimal("25.00");
    };
    BigDecimal price = row >= screening.vipFromRow() ? base.add(VIP_SURCHARGE) : base;
    return screening.hall().name() + ", rzad " + row
            + (screening.isVip(row) ? " (VIP)" : "") + ": " + price;
}
```

(klasa `Hall` bez zmian)

**Uruchom:** `scripts/warsztat.sh test m4/s08` - 14 testów zielonych.
**Co powiedzieć:** teraz jest dokładnie jedno miejsce, w którym zmienimy źródło wartości. Bez tego kroku przeniesienie oznaczałoby poprawianie każdego odczytu ręcznie.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m4/s08 0 1`

### Krok 2: Move Field do Hall

**Zmiany:**

1. `Hall` dostaje pole `vipFromRow`, parametr konstruktora (Change Signature, ⌘F6) i metodę `vipFromRow()`.
2. `Screening` traci pole `vipFromRow` i parametr konstruktora. Jego akcesor `vipFromRow()` zwraca teraz `hall.vipFromRow()`.
3. Wszystkie miejsca, które tworzą sale i seanse (tutaj adaptery w teście), przekazują próg do sali, a nie do seansu.

**Przed (`Hall.java`):**

```java
public final class Hall {
    private final String name;

    public Hall(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }
}
```

**Przed (`Screening.java`, pole, konstruktor i akcesor):**

```java
private final int vipFromRow;

public Screening(Hall hall, int format, int vipFromRow) {
    this.hall = hall;
    this.format = format;
    this.vipFromRow = vipFromRow;
}

public int vipFromRow() {
    return vipFromRow;
}
```

**Po (`Hall.java`):**

```java
public final class Hall {
    private final String name;
    private final int vipFromRow;

    public Hall(String name, int vipFromRow) {
        this.name = name;
        this.vipFromRow = vipFromRow;
    }

    public String name() {
        return name;
    }

    public int vipFromRow() {
        return vipFromRow;
    }
}
```

**Po (`Screening.java`, konstruktor i akcesor):**

```java
public Screening(Hall hall, int format) {
    this.hall = hall;
    this.format = format;
}

public int vipFromRow() {
    return hall.vipFromRow();
}
```

(metoda `isVip` w `Screening` i klasa `SeatPricer` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** przenosimy w jednym ruchu, bez okresu, w którym obie klasy mają zapisywalną kopię (dual write). Dwie kopie rozjadą się przy pierwszym wyjątku albo przy pierwszym zapomnianym zapisie.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m4/s08 1 2`

### Krok 3: aktualizacja odczytów i usunięcie akcesora przejściowego

**Zmiany:**

1. `Hall` dostaje metodę `isVip(row)` z regułą "rząd co najmniej równy progowi".
2. `isVip` w `Screening` pyta teraz salę, zamiast samo porównywać numer rzędu z progiem.
3. `SeatPricer` przestaje czytać próg. Pyta seans raz, zapisuje odpowiedź w zmiennej `vip` (Extract Variable, ⌥⌘V) i używa jej do ceny oraz do napisu `(VIP)`.
4. Metody `vipFromRow()` w `Screening` i w `Hall` nie mają już użyć, więc je usuwamy (Safe Delete, ⌘⌦).

**Przed (`Hall.java`):**

```java
public final class Hall {
    private final String name;
    private final int vipFromRow;

    public Hall(String name, int vipFromRow) {
        this.name = name;
        this.vipFromRow = vipFromRow;
    }

    public String name() {
        return name;
    }

    public int vipFromRow() {
        return vipFromRow;
    }
}
```

**Przed (`Screening.java`, akcesor i metoda `isVip`):**

```java
public int vipFromRow() {
    return hall.vipFromRow();
}

public boolean isVip(int row) {
    return row >= vipFromRow();
}
```

**Przed (`SeatPricer.java`, metoda `quote`):**

```java
public String quote(Screening screening, int row) {
    BigDecimal base = switch (screening.format()) {
        case 3 -> new BigDecimal("40.00");
        case 2 -> new BigDecimal("32.00");
        default -> new BigDecimal("25.00");
    };
    BigDecimal price = row >= screening.vipFromRow() ? base.add(VIP_SURCHARGE) : base;
    return screening.hall().name() + ", rzad " + row
            + (screening.isVip(row) ? " (VIP)" : "") + ": " + price;
}
```

**Po (`Hall.java`):**

```java
public final class Hall {
    private final String name;
    private final int vipFromRow;

    public Hall(String name, int vipFromRow) {
        this.name = name;
        this.vipFromRow = vipFromRow;
    }

    public String name() {
        return name;
    }

    public boolean isVip(int row) {
        return row >= vipFromRow;
    }
}
```

**Po (`Screening.java`, metoda `isVip`):**

```java
public boolean isVip(int row) {
    return hall.isVip(row);
}
```

**Po (`SeatPricer.java`, metoda `quote`):**

```java
public String quote(Screening screening, int row) {
    BigDecimal base = switch (screening.format()) {
        case 3 -> new BigDecimal("40.00");
        case 2 -> new BigDecimal("32.00");
        default -> new BigDecimal("25.00");
    };
    boolean vip = screening.isVip(row);
    BigDecimal price = vip ? base.add(VIP_SURCHARGE) : base;
    return screening.hall().name() + ", rzad " + row + (vip ? " (VIP)" : "") + ": " + price;
}
```

**Uruchom:** test zielony, także `afterMoveFieldTheHallDecidesForEveryScreening`.
**Co powiedzieć:** najpierw migrujemy odczyty, a stary akcesor usuwamy dopiero, gdy nikt go nie używa. Przy okazji klienci przestali porównywać surowy próg i pytają o regułę.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m4/s08 2 3`

### Rozwiązanie i uzasadnienie

`step3`: próg VIP ma jednego właściciela (`Hall`) i jedną regułę (`Hall.isVip`). Wycena miejsca jest identyczna na każdym etapie. Zmienił się sposób tworzenia seansu, bo konstruktor stracił parametr. W systemie z bazą danych to osobna migracja danych.

### Pułapki

- Pole używane przez refleksję, ORM (kolumna w tabeli seansów), serializację albo `equals`/`hashCode`. Find Usages tego nie pokaże.
- Utrata modyfikatorów przy przenoszeniu: `final`, `volatile`, `transient`.
- Migracja zapisów przed odczytami albo dwie zapisywalne kopie "na chwilę".
- Seanse, które naprawdę miały różny próg w tej samej sali (np. inna konfiguracja foteli). Wtedy Move Field jest zmianą zachowania i trzeba najpierw sprawdzić dane.

### Pytanie do sali

Jak przeprowadzić ten Move Field, gdy `vipFromRow` jest kolumną w tabeli `screening` z milionem wierszy?

## Scena s09. Extract Class - klient, płatność i klasa-worek

**Temat ze slajdów:** 4.6. Wyodrębnienie klasy (Extract Class); 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność
**Pakiet:** `pl.training.workshop.m4.s09_extractclass` · **Test:** `scripts/warsztat.sh test m4/s09`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `Booking` ma siedem pól i trzy powody zmiany: dane klienta, płatność i samą rezerwację. Wydzielamy `Customer` i `Payment`, przy czym pierwszy krok celowo daje zły wynik, który potem naprawiamy przeniesieniem zachowania.

**Zasada:** Extract Class wydziela spójne pola i operacje z odrębnym powodem zmiany, a Move Field i Move Method to tylko mechanika tej decyzji. Zły wynik to klasa-worek: dane przeniesione, a logika dalej w źródle przez gettery. Nowa klasa nie powinna trzymać referencji zwrotnej do źródła, bo powstaje cykl.

**Efekt:** `Booking` ma cztery pola i składa rezerwację z dwóch klas z własnym zachowaniem, a jego publiczne API działa jak wcześniej jako fasada. Delegaty `pay`, `isPaid` i `contact` zostają w `Booking`, dopóki klienci nie zechcą wołać nowych klas wprost.

### Co widzimy

`Booking` ma siedem pól i trzy powody zmiany: dane klienta i ich formatowanie (e-mail, telefon), płatność (karta, status, maskowanie) oraz samą rezerwację (id, kwota).

```java
private final String customerName;
private final String customerEmail;
private final String customerPhone;
private final BigDecimal amount;
private String cardNumber;
private String paymentStatus = "NEW";

public String contact() {
    return customerName + " <" + customerEmail.trim().toLowerCase(Locale.ROOT) + ">, tel. "
            + formattedPhone();
}
```

### Krok 1: Extract Class - tylko dane (zły wynik pośredni)

**Zmiany:**

1. Trzy pola klienta przenosimy z `Booking` do nowego typu `Customer` (Refactor > Extract > Delegate), który zamieniamy na rekord (⌥⏎, "Convert to record").
2. W `Booking` zostaje po nich jedno pole `customer`, a konstruktor tworzy w nim nowy obiekt `Customer`. Parametry konstruktora się nie zmieniają, więc klienci klasy niczego nie zauważą.
3. `contact` i `formattedPhone` zostają w `Booking` i sięgają po dane przez akcesory `customer.name()`, `customer.email()` i `customer.phone()`. To właśnie jest zły wynik pośredni, który naprawi krok 2.

**Przed (`Booking.java`, pola, konstruktor oraz metody `contact` i `formattedPhone`):**

```java
private final String id;
private final String customerName;
private final String customerEmail;
private final String customerPhone;
private final BigDecimal amount;

public Booking(String id, String customerName, String customerEmail, String customerPhone,
               BigDecimal amount) {
    this.id = id;
    this.customerName = customerName;
    this.customerEmail = customerEmail;
    this.customerPhone = customerPhone;
    this.amount = amount;
}

public String contact() {
    return customerName + " <" + customerEmail.trim().toLowerCase(Locale.ROOT) + ">, tel. "
            + formattedPhone();
}

private String formattedPhone() {
    String digits = customerPhone.replaceAll("\\D", "");
    String local = digits.substring(digits.length() - 9);
    return local.substring(0, 3) + "-" + local.substring(3, 6) + "-" + local.substring(6);
}
```

**Po (nowy plik `Customer.java`):**

```java
public record Customer(String name, String email, String phone) {
}
```

**Po (`Booking.java`, pola, konstruktor oraz metody `contact` i `formattedPhone`):**

```java
private final String id;
private final Customer customer;
private final BigDecimal amount;

public Booking(String id, String customerName, String customerEmail, String customerPhone,
               BigDecimal amount) {
    this.id = id;
    this.customer = new Customer(customerName, customerEmail, customerPhone);
    this.amount = amount;
}

public String contact() {
    return customer.name() + " <" + customer.email().trim().toLowerCase(Locale.ROOT) + ">, tel. "
            + formattedPhone();
}

private String formattedPhone() {
    String digits = customer.phone().replaceAll("\\D", "");
    String local = digits.substring(digits.length() - 9);
    return local.substring(0, 3) + "-" + local.substring(3, 6) + "-" + local.substring(6);
}
```

(pola i metody płatności oraz `summary` bez zmian)

**Uruchom:** `scripts/warsztat.sh test m4/s09` - 15 testów zielonych, także `step1CustomerIsADataBagWithoutBehaviour`.
**Co powiedzieć:** to jest **zły wynik**, jeśli się tu zatrzymamy. Mamy klasę-worek z getterami, a cała wiedza o kliencie nadal siedzi w `Booking`. Dane się przeniosły, odpowiedzialność nie. Test struktury to pokazuje: `Customer` nie ma ani jednej metody poza akcesorami.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m4/s09 0 1`

### Krok 2: Move Method - zachowanie idzie za danymi

**Zmiany:**

1. Treść `contact` wydzielamy z `Booking` do metody `contactLine` (Extract Method, ⌥⌘M) i przenosimy do `Customer` (Move Method, F6).
2. Za nią idzie metoda `formattedPhone`. W `Customer` może zostać prywatna, bo używa jej tylko `contactLine`.
3. Obie metody czytają teraz własne dane klienta, a nie dane pobrane z innego obiektu.
4. `contact` w `Booking` zostaje jako jedna linia, która deleguje do `Customer`, bo należy do publicznego API rezerwacji.

**Przed (`Booking.java`, metody `contact` i `formattedPhone`):**

```java
public String contact() {
    return customer.name() + " <" + customer.email().trim().toLowerCase(Locale.ROOT) + ">, tel. "
            + formattedPhone();
}
```

```java
private String formattedPhone() {
    String digits = customer.phone().replaceAll("\\D", "");
    String local = digits.substring(digits.length() - 9);
    return local.substring(0, 3) + "-" + local.substring(3, 6) + "-" + local.substring(6);
}
```

**Przed (`Customer.java`):**

```java
public record Customer(String name, String email, String phone) {
}
```

**Po (`Customer.java`):**

```java
public record Customer(String name, String email, String phone) {
    public String contactLine() {
        return name + " <" + email.trim().toLowerCase(Locale.ROOT) + ">, tel. " + formattedPhone();
    }

    private String formattedPhone() {
        String digits = phone.replaceAll("\\D", "");
        String local = digits.substring(digits.length() - 9);
        return local.substring(0, 3) + "-" + local.substring(3, 6) + "-" + local.substring(6);
    }
}
```

**Po (`Booking.java`, metoda `contact`):**

```java
public String contact() {
    return customer.contactLine();
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** teraz `Customer` ma własną odpowiedzialność. Extract Class to decyzja projektowa, a Move Field i Move Method to mechanika jej realizacji.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m4/s09 1 2`

### Krok 3: Extract Class - płatność od razu z zachowaniem

**Zmiany:**

1. Powstaje klasa `Payment`, która przejmuje z `Booking` numer karty i status płatności oraz metody `pay` (jako `payWith`), `isPaid` i `maskedCard`. Pola i metody przenosimy ruchem F6 albo ręcznie.
2. `payWith` dostaje numer rezerwacji jako zwykły tekst `bookingId`, potrzebny tylko do komunikatu błędu. `Payment` nie trzyma referencji do `Booking`.
3. Nowa metoda `description` zwraca tekst o płatności, który wcześniej składała metoda `summary`.
4. W `Booking` zostaje pole `payment`. Metody `pay` i `isPaid` delegują do niego, a `summary` wywołuje `description`.

**Przed (`Booking.java`, pola płatności oraz metody `pay`, `isPaid`, `summary` i `maskedCard`):**

```java
private String cardNumber;
private String paymentStatus = "NEW";

public void pay(String card) {
    if (!paymentStatus.equals("NEW")) {
        throw new IllegalStateException("Rezerwacja " + id + " jest juz oplacona");
    }
    cardNumber = card.replace(" ", "");
    paymentStatus = "PAID";
}

public boolean isPaid() {
    return paymentStatus.equals("PAID");
}

public String summary() {
    return "Rezerwacja " + id + "\n"
            + "Klient: " + contact() + "\n"
            + "Kwota: " + amount + "\n"
            + "Platnosc: " + (isPaid() ? "oplacona karta " + maskedCard() : "oczekuje") + "\n";
}

private String maskedCard() {
    return "**** " + cardNumber.substring(cardNumber.length() - 4);
}
```

**Po (nowy plik `Payment.java`):**

```java
public final class Payment {
    private String cardNumber;
    private String status = "NEW";

    public void payWith(String card, String bookingId) {
        if (!status.equals("NEW")) {
            throw new IllegalStateException("Rezerwacja " + bookingId + " jest juz oplacona");
        }
        cardNumber = card.replace(" ", "");
        status = "PAID";
    }

    public boolean isPaid() {
        return status.equals("PAID");
    }

    public String description() {
        return isPaid() ? "oplacona karta " + maskedCard() : "oczekuje";
    }

    private String maskedCard() {
        return "**** " + cardNumber.substring(cardNumber.length() - 4);
    }
}
```

**Po (`Booking.java`, pole `payment` oraz metody `pay`, `isPaid` i `summary`):**

```java
private final Payment payment = new Payment();

public void pay(String card) {
    payment.payWith(card, id);
}

public boolean isPaid() {
    return payment.isPaid();
}

public String summary() {
    return "Rezerwacja " + id + "\n"
            + "Klient: " + contact() + "\n"
            + "Kwota: " + amount + "\n"
            + "Platnosc: " + payment.description() + "\n";
}
```

(konstruktor, `contact` i typ `Customer` bez zmian)

**Uruchom:** test zielony, także druga płatność odrzucona z tym samym komunikatem i `step3BookingComposesCustomerAndPayment`.
**Co powiedzieć:** tym razem od razu przenosimy dane **i** zachowanie. `Payment` nie zna `Booking`, więc nie powstał cykl zależności. Publiczne API `Booking` się nie zmieniło, bo działa jako fasada.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m4/s09 2 3`

### Rozwiązanie i uzasadnienie

`step3`: `Booking` ma cztery pola (`id`, `customer`, `amount`, `payment`) i składa rezerwację z dwóch spójnych części. Każda z nich ma jeden powód zmiany: formaty kontaktu, płatność i PCI. Podsumowanie i komunikaty błędów są identyczne na każdym etapie.

### Pułapki

- **Klasa-worek:** przeniesione dane, logika w źródle przez gettery (krok 1). Drugi rodzaj worka to jedna klasa `BookingDetails` na "wszystko, co nie pasuje", bez spójności.
- Referencja zwrotna (`new Payment(this)`) tworzy cykl. Lepiej przekazać wartość albo wąski interfejs.
- Dwa źródła prawdy: pole zostawione w `Booking` "na wszelki wypadek" obok kopii w nowej klasie.
- Zmiana publicznego API przy okazji ekstrakcji (np. `booking.payment().payWith(...)` u klientów). To osobny krok.

### Pytanie do sali

Po czym na przeglądzie kodu rozpoznać, że wydzielona klasa jest workiem, a nie pojęciem?

## Scena s10. Encapsulate Field - status, który każdy może nadpisać

**Temat ze slajdów:** 4.7. Hermetyzacja pola (Encapsulate Field)
**Pakiet:** `pl.training.workshop.m4.s10_encapsulatefield` · **Test:** `scripts/warsztat.sh test m4/s10`
**Czas:** ~10 min

### W skrócie

**Co robimy:** Publiczne pole `Reservation.status` pozwala każdemu wpisać dowolny status, także gościa na anulowaną rezerwację. Najpierw ukrywamy pole i zastępujemy setter operacjami domenowymi, a na końcu osobnym krokiem dodajemy pilnowanie przejść.

**Zasada:** Encapsulate Field daje dostęp do stanu tylko przez operacje właściciela, więc można kontrolować zmiany i pilnować niezmiennika. Migracja idzie przez trywialne akcesory, migrację klientów i zwężenie widoczności. Walidacja to już zmiana zachowania, więc dodajemy ją osobno, nie razem z getterem i setterem.

**Efekt:** Po kroku 2 pole jest prywatne, nie ma settera, a zachowanie jest identyczne. Krok 3 świadomie zmienia zachowanie: niedozwolone przejścia rzucają `IllegalStateException` zamiast być cicho ignorowane, więc to osobny commit z decyzją biznesu.

### Co widzimy

`Reservation.status` to publiczne pole. Reguły przejść (NEW -> PAID -> USED, NEW -> EXPIRED, NEW/PAID -> CANCELLED) pilnuje kasa, a `guestEntry` po prostu przypisuje `"USED"`, także na rezerwację anulowaną.

```java
public final class Reservation {
    public String status = "NEW";
}
// BoxOffice
public void guestEntry(Reservation r) {
    r.status = "USED";
}
```

Test równoważności zapisuje dziwne zachowanie jako `ZASTANE: ...`: płatność po wygaśnięciu, druga płatność i wejście bez płatności są cicho ignorowane, a gość wchodzi na anulowaną rezerwację.

### Krok 1: Encapsulate Field

**Zmiany:**

1. Pole `status` w `Reservation` staje się prywatne, a IDE dodaje proste metody `getStatus()` i `setStatus(...)` (Refactor > Encapsulate Fields).
2. IDE przepisuje `BoxOffice`: każdy odczyt `r.status` zamienia na `r.getStatus()`, a każde przypisanie na `r.setStatus(...)`.
3. Setter przyjmuje dowolny tekst, tak jak wcześniej publiczne pole. Niczego jeszcze nie sprawdzamy.

**Przed (`Reservation.java`):**

```java
public final class Reservation {
    public String status = "NEW";
}
```

**Przed (`BoxOffice.java`):**

```java
public final class BoxOffice {
    public void pay(Reservation r) {
        if (r.status.equals("NEW")) {
            r.status = "PAID";
        }
    }

    public void checkIn(Reservation r) {
        if (r.status.equals("PAID")) {
            r.status = "USED";
        }
    }

    public void cancel(Reservation r) {
        if (r.status.equals("NEW") || r.status.equals("PAID")) {
            r.status = "CANCELLED";
        }
    }

    public void expire(Reservation r) {
        if (r.status.equals("NEW")) {
            r.status = "EXPIRED";
        }
    }

    /** Wejście gościa kierownika - "na skróty", bez płatności i bez sprawdzania statusu. */
    public void guestEntry(Reservation r) {
        r.status = "USED";
    }
}
```

**Po (`Reservation.java`):**

```java
public final class Reservation {
    private String status = "NEW";

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
```

**Po (`BoxOffice.java`):**

```java
public final class BoxOffice {
    public void pay(Reservation r) {
        if (r.getStatus().equals("NEW")) {
            r.setStatus("PAID");
        }
    }

    public void checkIn(Reservation r) {
        if (r.getStatus().equals("PAID")) {
            r.setStatus("USED");
        }
    }

    public void cancel(Reservation r) {
        if (r.getStatus().equals("NEW") || r.getStatus().equals("PAID")) {
            r.setStatus("CANCELLED");
        }
    }

    public void expire(Reservation r) {
        if (r.getStatus().equals("NEW")) {
            r.setStatus("EXPIRED");
        }
    }

    /** Wejście gościa kierownika - "na skróty", bez płatności i bez sprawdzania statusu. */
    public void guestEntry(Reservation r) {
        r.setStatus("USED");
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m4/s10` - 29 testów zielonych, także `startFieldIsPublicFromStep1ItIsNot`.
**Co powiedzieć:** trywialne akcesory na tym samym polu to czysta refaktoryzacja, bo setter przyjmuje wszystko jak wcześniej. Zysk jest taki, że każdy zapis przechodzi teraz przez jedną metodę.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m4/s10 0 1`

### Krok 2: operacje domenowe zamiast settera

**Zmiany:**

1. Warunek i zmianę statusu z `pay` w `BoxOffice` przenosimy do `Reservation` jako metodę `pay()` (Extract Method ⌥⌘M, potem Move Method F6). To samo robimy z `checkIn`, `cancel` i `expire`.
2. Zapis z `guestEntry` trafia do `Reservation` jako `admitGuestWithoutPayment()`. Nazwa mówi wprost, że gość wchodzi bez płatności.
3. `BoxOffice` tylko wywołuje operacje rezerwacji i nie zna już żadnego statusu.
4. Nikt nie używa settera, więc go usuwamy (Safe Delete, ⌘⌦), a `getStatus` zmienia nazwę na `status` (Rename, ⇧F6).
5. Warunki przepisujemy dokładnie, więc niedozwolona operacja nadal jest po cichu ignorowana.

**Przed (`BoxOffice.java`):**

```java
public final class BoxOffice {
    public void pay(Reservation r) {
        if (r.getStatus().equals("NEW")) {
            r.setStatus("PAID");
        }
    }

    public void checkIn(Reservation r) {
        if (r.getStatus().equals("PAID")) {
            r.setStatus("USED");
        }
    }

    public void cancel(Reservation r) {
        if (r.getStatus().equals("NEW") || r.getStatus().equals("PAID")) {
            r.setStatus("CANCELLED");
        }
    }

    public void expire(Reservation r) {
        if (r.getStatus().equals("NEW")) {
            r.setStatus("EXPIRED");
        }
    }

    /** Wejście gościa kierownika - "na skróty", bez płatności i bez sprawdzania statusu. */
    public void guestEntry(Reservation r) {
        r.setStatus("USED");
    }
}
```

**Przed (`Reservation.java`):**

```java
public final class Reservation {
    private String status = "NEW";

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
```

**Po (`Reservation.java`):**

```java
public final class Reservation {
    private String status = "NEW";

    public String status() {
        return status;
    }

    public void pay() {
        if (status.equals("NEW")) {
            status = "PAID";
        }
    }

    public void checkIn() {
        if (status.equals("PAID")) {
            status = "USED";
        }
    }

    public void cancel() {
        if (status.equals("NEW") || status.equals("PAID")) {
            status = "CANCELLED";
        }
    }

    public void expire() {
        if (status.equals("NEW")) {
            status = "EXPIRED";
        }
    }

    public void admitGuestWithoutPayment() {
        status = "USED";
    }
}
```

**Po (`BoxOffice.java`):**

```java
public final class BoxOffice {
    public void pay(Reservation r) {
        r.pay();
    }

    public void checkIn(Reservation r) {
        r.checkIn();
    }

    public void cancel(Reservation r) {
        r.cancel();
    }

    public void expire(Reservation r) {
        r.expire();
    }

    public void guestEntry(Reservation r) {
        r.admitGuestWithoutPayment();
    }
}
```

**Uruchom:** test zielony, bo warunki przepisaliśmy 1:1.
**Co powiedzieć:** `pay()` komunikuje dozwoloną zmianę lepiej niż `setStatus("PAID")`. Obejście z `guestEntry` ma teraz uczciwą nazwę i jest widoczne w API, a nie ukryte w przypisaniu.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m4/s10 1 2`

### Krok 3: niezmiennik w operacjach (świadoma zmiana zachowania)

**Zmiany:**

1. Powstaje prywatna metoda `moveTo`, która dostaje status docelowy i listę statusów, z których przejście jest dozwolone. Piszemy ją ręcznie.
2. Gdy bieżącego statusu nie ma na liście, `moveTo` rzuca `IllegalStateException`. Wcześniej taka operacja po prostu nic nie robiła.
3. Wszystkie operacje, od `pay` do `admitGuestWithoutPayment`, wywołują tylko `moveTo` ze swoją regułą.
4. `admitGuestWithoutPayment` wpuszcza teraz gościa tylko na rezerwację NEW albo PAID. Wcześniej wpuszczała na każdą, także anulowaną.

**Przed (`Reservation.java`, operacje):**

```java
public void pay() {
    if (status.equals("NEW")) {
        status = "PAID";
    }
}

public void checkIn() {
    if (status.equals("PAID")) {
        status = "USED";
    }
}

public void cancel() {
    if (status.equals("NEW") || status.equals("PAID")) {
        status = "CANCELLED";
    }
}

public void expire() {
    if (status.equals("NEW")) {
        status = "EXPIRED";
    }
}

public void admitGuestWithoutPayment() {
    status = "USED";
}
```

**Po (`Reservation.java`, operacje i nowa metoda `moveTo`):**

```java
public void pay() {
    moveTo("PAID", "NEW");
}

public void checkIn() {
    moveTo("USED", "PAID");
}

public void cancel() {
    moveTo("CANCELLED", "NEW", "PAID");
}

public void expire() {
    moveTo("EXPIRED", "NEW");
}

public void admitGuestWithoutPayment() {
    moveTo("USED", "NEW", "PAID");
}

private void moveTo(String target, String... allowedFrom) {
    for (String allowed : allowedFrom) {
        if (status.equals(allowed)) {
            status = target;
            return;
        }
    }
    throw new IllegalStateException("Niedozwolone przejscie " + status + " -> " + target);
}
```

(pole `status` i metoda `status()` oraz kod `BoxOffice` bez zmian)

**Uruchom:** test zielony, ale dla `step3` z **innymi oczekiwaniami** (`step3RejectsIllegalTransitions`): dozwolone ścieżki bez zmian, a przypadki `ZASTANE` kończą się `BLAD`.
**Co powiedzieć:** to już nie jest refaktoryzacja. Zmieniają się akceptowane operacje i wyjątki, więc to osobny commit z wymaganiem od biznesu. Hermetyzacja z kroków 1-2 sprawiła, że ta zmiana dotyczy jednej klasy.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m4/s10 2 3`

### Rozwiązanie i uzasadnienie

`step2` to koniec refaktoryzacji: pole prywatne, operacje domenowe i identyczne zachowanie. `step3` to zatwierdzona zmiana kontraktu, którą test opisuje osobno. Kolejność ma znaczenie: najpierw hermetyzacja bez zmiany zachowania, potem reguła.

### Pułapki

- Walidacja dodana razem z getterem i setterem w jednym commicie. Nie da się wtedy odróżnić refaktoryzacji od zmiany zachowania.
- Setter, który zostaje "na wszelki wypadek". Wtedy niezmiennik da się obejść tak samo jak przez publiczne pole.
- Pole `volatile` albo chronione blokadą. Semantyka pamięci nie przechodzi sama na metodę.
- Frameworki, które zapisują pole refleksją (ORM, deserializacja) i omijają operacje domenowe.

### Pytanie do sali

Kto w waszej organizacji decyduje, że "gość na anulowaną rezerwację" to błąd, a nie funkcja? Jak test ma to zapisać, zanim decyzja zapadnie?

## Scena s11. Encapsulate Collection - trzy kontrakty listy miejsc

**Temat ze slajdów:** 4.8. Hermetyzacja kolekcji (Encapsulate Collection)
**Pakiet:** `pl.training.workshop.m4.s11_encapsulatecollection` · **Test:** `scripts/warsztat.sh test m4/s11`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `Booking.seats` to publiczna, mutowalna lista i każdy może zmienić miejsca z pominięciem właściciela. Przenosimy dodawanie i usuwanie do `Booking`, a potem zmieniamy getter na niemodyfikowalny widok i wreszcie na migawkę.

**Zasada:** Encapsulate Collection oddaje właścicielowi kontrolę nad członkostwem: odczyt przez kontrakt, zmiana przez `add`/`remove` lub polecenia. Widok (`Collections.unmodifiableList`) i migawka (`List.copyOf`) to dwa różne kontrakty, bo tylko widok pokazuje późniejsze zmiany. Niemodyfikowalność nie chroni wnętrza elementów i nie daje bezpieczeństwa wątkowego.

**Efekt:** Kasa działa tak samo na każdym etapie, ale kroki 2 i 3 świadomie zmieniają kontrakt gettera: klient nie może już modyfikować listy, a po kroku 3 nie widzi późniejszych zmian. Wybór między widokiem a migawką zależy od tego, czego potrzebują klienci.

### Co widzimy

`Booking.seats` to publiczna, mutowalna lista. `final` blokuje tylko przypisanie, więc każdy może dodać, usunąć albo wyczyścić miejsca z pominięciem właściciela.

```java
public final List<Seat> seats = new ArrayList<>();
// SeatDesk
booking.seats.add(seat);
booking.seats.remove(seat);
```

### Krok 1: operacje w właścicielu, getter bez zmiany kontraktu

**Zmiany:**

1. Publiczne pole `seats` w `Booking` staje się prywatne, a do odczytu powstaje metoda `seats()` (Refactor > Encapsulate Fields, tylko getter). Zwraca **tę samą** listę, więc jej kontrakt jest taki jak publicznego pola.
2. `Booking` dostaje metody `addSeat` i `removeSeat`. Powstają z kodu `SeatDesk` (Extract Method ⌥⌘M, potem Move Method F6).
3. `SeatDesk` wywołuje te dwie operacje i nie dotyka już listy.

**Przed (`Booking.java`, pole `seats`):**

```java
public final List<Seat> seats = new ArrayList<>();
```

**Przed (`SeatDesk.java`):**

```java
public final class SeatDesk {
    public void select(Booking booking, Seat seat) {
        booking.seats.add(seat);
    }

    public void release(Booking booking, Seat seat) {
        booking.seats.remove(seat);
    }
}
```

**Po (`Booking.java`, pole, getter i nowe metody):**

```java
private final List<Seat> seats = new ArrayList<>();

/** Przejściowo: żywa, MODYFIKOWALNA lista - dokładnie to, co dawało publiczne pole. */
public List<Seat> seats() {
    return seats;
}

public void addSeat(Seat seat) {
    seats.add(seat);
}

public void removeSeat(Seat seat) {
    seats.remove(seat);
}
```

**Po (`SeatDesk.java`):**

```java
public final class SeatDesk {
    public void select(Booking booking, Seat seat) {
        booking.addSeat(seat);
    }

    public void release(Booking booking, Seat seat) {
        booking.removeSeat(seat);
    }
}
```

(metoda `total` bez zmian)

**Uruchom:** `scripts/warsztat.sh test m4/s11` - 16 testów zielonych, `step1GetterStillReturnsTheSameAlias`: klient zmienia tak, widzi zmiany tak.
**Co powiedzieć:** to faza przejściowa, która nadal jest czystą refaktoryzacją. Klient, który jeszcze modyfikuje listę przez getter, działa jak wcześniej, a my migrujemy klientów po kolei.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m4/s11 0 1`

### Krok 2: niemodyfikowalny widok

**Zmiany:**

1. Metoda `seats()` zwraca `Collections.unmodifiableList(seats)`, czyli widok tylko do odczytu na tę samą listę. Próba zmiany listy przez klienta rzuca `UnsupportedOperationException`.
2. Pole `seats` i metody `addSeat` oraz `removeSeat` zostają bez zmian, bo właściciel nadal modyfikuje swoją listę bezpośrednio.

**Przed (`Booking.java`, pole i getter):**

```java
private final List<Seat> seats = new ArrayList<>();

/** Przejściowo: żywa, MODYFIKOWALNA lista - dokładnie to, co dawało publiczne pole. */
public List<Seat> seats() {
    return seats;
}
```

**Po (`Booking.java`, pole i getter):**

```java
private final List<Seat> seats = new ArrayList<>();

/** Żywy widok tylko do odczytu. */
public List<Seat> seats() {
    return Collections.unmodifiableList(seats);
}
```

(reszta klasy `Booking` i klasa `SeatDesk` bez zmian)

**Uruchom:** test równoważności zielony (kasa używa już `addSeat`/`removeSeat`). `S11CollectionContractTest`: klient zmienia nie, widzi zmiany tak.
**Co powiedzieć:** to pierwsza **zmiana kontraktu** gettera. Jest bezpieczna dopiero wtedy, gdy żaden klient nie modyfikuje listy przez getter. Widok jest żywy, więc wcześniej pobrana lista pokaże miejsca dodane później.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m4/s11 1 2`

### Krok 3: migawka

**Zmiany:**

1. Metoda `seats()` zwraca `List.copyOf(seats)`, czyli niemodyfikowalną kopię listy z chwili wywołania.
2. Lista pobrana wcześniej nie pokaże miejsc dodanych później. W kroku 2 by je pokazała.

**Przed (`Booking.java`, pole i getter):**

```java
private final List<Seat> seats = new ArrayList<>();

/** Żywy widok tylko do odczytu. */
public List<Seat> seats() {
    return Collections.unmodifiableList(seats);
}
```

**Po (`Booking.java`, pole i getter):**

```java
private final List<Seat> seats = new ArrayList<>();

/** Niemodyfikowalna kopia z chwili wywołania. */
public List<Seat> seats() {
    return List.copyOf(seats);
}
```

(reszta klasy `Booking` i klasa `SeatDesk` bez zmian)

**Uruchom:** test równoważności zielony. `S11CollectionContractTest`: klient zmienia nie, widzi zmiany nie.
**Co powiedzieć:** widok czy migawka to decyzja o kontrakcie, a nie szczegół implementacji. Klient, który trzymał listę i liczył, że "sama się odświeży", po tym kroku widzi stare dane.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m4/s11 2 3`

### Rozwiązanie i uzasadnienie

Tabela ze slajdu jako test:

| Wariant | Klient zmienia | Widzi późniejsze zmiany |
|---|:---:|:---:|
| `start` (publiczne pole) | tak | tak |
| `step1` (getter na tym samym polu) | tak | tak |
| `step2` (`Collections.unmodifiableList`) | nie | tak |
| `step3` (`List.copyOf`) | nie | nie |

Wszystkie warianty dają ten sam wynik operacji kasy (`S11EquivalenceTest`), a różnią się kontraktem gettera (`S11CollectionContractTest`). Który wariant jest rozwiązaniem, zależy od klientów: widok, gdy ktoś potrzebuje bieżącego stanu, a migawka, gdy wynik idzie dalej (raport, inny wątek).

### Pułapki

- Niemodyfikowalność blokuje członkostwo, a nie wnętrze elementów. Tu `Seat` jest rekordem, więc to wystarcza. Przy mutowalnych elementach nie wystarczy.
- `List.copyOf` odrzuca `null` i może zwrócić ten sam obiekt dla już niemodyfikowalnej listy, więc nie opieraj kontraktu na tożsamości.
- Konstruktor przyjmujący listę z zewnątrz bez kopii zachowuje alias do listy klienta.
- Migawka nie daje bezpieczeństwa wątkowego samego właściciela.
- Zmiana na zbiór (`Set`) "przy okazji" zmienia zachowanie duplikatów. Test ma przypadek z tym samym miejscem dwa razy.

### Pytanie do sali

Który kontrakt wybierzecie dla listy miejsc, którą czyta ekran sali w kasie, a który dla listy wysyłanej w e-mailu z potwierdzeniem?

## Scena s12. Encapsulate Conditional - czy przysługuje zwrot

**Temat ze slajdów:** 4.9. Hermetyzacja warunku (Encapsulate Conditional)
**Pakiet:** `pl.training.workshop.m4.s12_encapsulateconditional` · **Test:** `scripts/warsztat.sh test m4/s12`
**Czas:** ~8 min

### W skrócie

**Co robimy:** Warunek zwrotu w `RefundCalculator.refund` pyta o status, czas i prefiks promocji zamiast o regułę z regulaminu. Zamykamy kolejne fragmenty w predykaty z nazwami domenowymi, od najmniejszego do warunku gałęzi.

**Zasada:** Encapsulate Conditional zamienia pytanie o implementację na pytanie o znaczenie, czyli wydziela predykat z nazwą z domeny. Krótkie spięcie jest zachowaniem, więc osłona `null` idzie razem z testem, a kolejność warunków się nie zmienia. Nazwa `is`/`has` nie gwarantuje, że predykat jest czysty.

**Efekt:** `refund` czyta się jak regulamin (`isRefundable`, `cancelledAtLeast24hBefore`), a granica "dokładnie 24 h" jest opisana testem. Wyrażeń celowo nie upraszczamy, bo prosta zamiana `!isAfter` na `isBefore` zgubiłaby ten przypadek.

### Co widzimy

`RefundCalculator.refund` liczy zwrot: 100% przy anulowaniu co najmniej 24 h przed seansem, 50% później, 0 po starcie, potrącenie 3.00 (nie poniżej zera). Warunek pyta o implementację, a nie o regułę:

```java
if (b.status().equals("PAID") && now.isBefore(b.screeningStart())
        && !(b.promo() != null && b.promo().startsWith("FREE"))) {
    if (!now.plusHours(24).isAfter(b.screeningStart())) {
        amount = b.tickets();
    } else {
        amount = b.tickets().percent(50);
    }
}
```

### Krok 1: Extract Method dla najmniejszego fragmentu

**Zmiany:**

1. Sprawdzenie kodu promocji wydzielamy z warunku w `refund` do prywatnej metody `hasFreeTicketPromo` (Extract Method, ⌥⌘M). Zaznaczamy całe wyrażenie w nawiasie, razem z osłoną przed `null`, ale bez negacji.
2. Negacja zostaje w warunku, więc czyta się on "i nie ma promocji na darmowy bilet".

**Przed (`RefundCalculator.java`, metoda `refund`):**

```java
public Money refund(Booking b, LocalDateTime now) {
    Money amount = Money.ZERO;
    if (b.status().equals("PAID") && now.isBefore(b.screeningStart())
            && !(b.promo() != null && b.promo().startsWith("FREE"))) {
        if (!now.plusHours(24).isAfter(b.screeningStart())) {
            amount = b.tickets();
        } else {
            amount = b.tickets().percent(50);
        }
    }
    return amount.minus(CANCELLATION_FEE).max(Money.ZERO);
}
```

**Po (`RefundCalculator.java`, metoda `refund`):**

```java
public Money refund(Booking b, LocalDateTime now) {
    Money amount = Money.ZERO;
    if (b.status().equals("PAID") && now.isBefore(b.screeningStart()) && !hasFreeTicketPromo(b)) {
        if (!now.plusHours(24).isAfter(b.screeningStart())) {
            amount = b.tickets();
        } else {
            amount = b.tickets().percent(50);
        }
    }
    return amount.minus(CANCELLATION_FEE).max(Money.ZERO);
}
```

**Po (`RefundCalculator.java`, nowa metoda `hasFreeTicketPromo`):**

```java
private static boolean hasFreeTicketPromo(Booking b) {
    return b.promo() != null && b.promo().startsWith("FREE");
}
```

**Uruchom:** `scripts/warsztat.sh test m4/s12` - 28 testów zielonych.
**Co powiedzieć:** osłona `!= null` idzie razem z testem prefiksu. Krótkie spięcie jest zachowaniem, co sprawdza przypadek z `promo = null`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m4/s12 0 1`

### Krok 2: Encapsulate Conditional - cały warunek

**Zmiany:**

1. Cały warunek zewnętrznego `if` wydzielamy do metody `isRefundable` (Extract Method, ⌥⌘M). Dostaje rezerwację i bieżący czas `now`.
2. Kolejność trzech sprawdzeń (status, czas, promocja) zostaje taka sama.

**Przed (`RefundCalculator.java`, metoda `refund`):**

```java
public Money refund(Booking b, LocalDateTime now) {
    Money amount = Money.ZERO;
    if (b.status().equals("PAID") && now.isBefore(b.screeningStart()) && !hasFreeTicketPromo(b)) {
        if (!now.plusHours(24).isAfter(b.screeningStart())) {
            amount = b.tickets();
        } else {
            amount = b.tickets().percent(50);
        }
    }
    return amount.minus(CANCELLATION_FEE).max(Money.ZERO);
}
```

**Po (`RefundCalculator.java`, metoda `refund`):**

```java
public Money refund(Booking b, LocalDateTime now) {
    Money amount = Money.ZERO;
    if (isRefundable(b, now)) {
        if (!now.plusHours(24).isAfter(b.screeningStart())) {
            amount = b.tickets();
        } else {
            amount = b.tickets().percent(50);
        }
    }
    return amount.minus(CANCELLATION_FEE).max(Money.ZERO);
}
```

**Po (`RefundCalculator.java`, nowa metoda `isRefundable`):**

```java
private static boolean isRefundable(Booking b, LocalDateTime now) {
    return b.status().equals("PAID") && now.isBefore(b.screeningStart()) && !hasFreeTicketPromo(b);
}
```

(metoda `hasFreeTicketPromo` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** `if` pyta teraz o regułę z regulaminu, a szczegóły (status, czas, promocja) mieszkają w jednym miejscu. Kolejność warunków w `&&` jest taka sama, więc wyjątki i krótkie spięcie też są te same.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m4/s12 1 2`

### Krok 3: Encapsulate Conditional dla gałęzi

**Zmiany:**

1. Warunek wewnętrznego `if`, czyli `!now.plusHours(24).isAfter(b.screeningStart())`, wydzielamy do metody `cancelledAtLeast24hBefore` (Extract Method, ⌥⌘M).
2. Wyrażenie przenosimy bez żadnego uproszczenia, razem z zaprzeczeniem, żeby przypadek "dokładnie 24 godziny" dalej dawał pełny zwrot.

**Przed (`RefundCalculator.java`, metoda `refund`):**

```java
public Money refund(Booking b, LocalDateTime now) {
    Money amount = Money.ZERO;
    if (isRefundable(b, now)) {
        if (!now.plusHours(24).isAfter(b.screeningStart())) {
            amount = b.tickets();
        } else {
            amount = b.tickets().percent(50);
        }
    }
    return amount.minus(CANCELLATION_FEE).max(Money.ZERO);
}
```

**Po (`RefundCalculator.java`, metoda `refund`):**

```java
public Money refund(Booking b, LocalDateTime now) {
    Money amount = Money.ZERO;
    if (isRefundable(b, now)) {
        if (cancelledAtLeast24hBefore(b, now)) {
            amount = b.tickets();
        } else {
            amount = b.tickets().percent(50);
        }
    }
    return amount.minus(CANCELLATION_FEE).max(Money.ZERO);
}
```

**Po (`RefundCalculator.java`, nowa metoda `cancelledAtLeast24hBefore`):**

```java
private static boolean cancelledAtLeast24hBefore(Booking b, LocalDateTime now) {
    return !now.plusHours(24).isAfter(b.screeningStart());
}
```

(metody `hasFreeTicketPromo` i `isRefundable` bez zmian)

**Uruchom:** test zielony, także przypadek "dokładnie 24 h przed" (100%) i "24 h minus minuta" (50%).
**Co powiedzieć:** podwójne zaprzeczenie zamknęliśmy w nazwie. Granicę (`>=` 24 h) opisuje test, więc nikt jej nie "poprawi" przy okazji uproszczenia wyrażenia.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m4/s12 2 3`

### Rozwiązanie i uzasadnienie

`step3/RefundCalculator`: metoda publiczna czyta się jak regulamin (czy przysługuje zwrot, czy anulowano co najmniej 24 h przed), a predykaty mają nazwy z domeny. Test obejmuje granice czasu, statusy, promocje, `null` i dolną granicę kwoty.

### Pułapki

- Uproszczenie `!now.plusHours(24).isAfter(start)` do `now.plusHours(24).isBefore(start)` gubi przypadek "dokładnie 24 h".
- Obliczenie prawej strony osłony wcześniej (np. `boolean free = b.promo().startsWith("FREE")` przed sprawdzeniem `null`).
- Nazwa `is`/`has` nie gwarantuje czystości. Predykat z efektem ubocznym (log, licznik, zapytanie do bazy) po ekstrakcji może zostać wywołany w innym miejscu albo inną liczbę razy.
- Przeniesienie predykatu do `Booking` jako następny krok ma sens, ale wymaga zegara albo `now` jako parametru, bo sam rekord nie zna bieżącej chwili.

### Pytanie do sali

Czy `isRefundable` powinno trafić do `Booking`? Co wtedy z parametrem `now`?

## Proponowana kolejność pokazu

**Ścieżka krótka (~75 min):** zasada "najpierw test, potem ruch" i pułapki semantyki.

1. s00 Test charakterystyki (ruch A i krok 1, ~12 min)
2. s01 Rename, tylko krok 2 i 3 z naiwnym ruchem na żywo (~8 min)
3. s02 Extract Variable, krok 2 z osłoną `null` (~5 min)
4. s04 Extract Method (~15 min)
5. s05 Inline Variable, pokaz pułapki i krok 3 (~8 min)
6. s06 Inline Method, krok 2 (~5 min)
7. s07 Move Method, krok 2 (~6 min)
8. s09 Extract Class, kroki 1 i 2 ze "złym wynikiem" (~10 min)
9. s11 Encapsulate Collection, tabela kontraktów (~6 min)

**Ścieżka pełna (~145 min):** wszystkie sceny w kolejności numerów, s00-s12. Po s04 i po s09 zrób przerwę na pytania. Sceny s03, s08, s10 i s12 dobrze nadają się do zadania dla uczestników, jeśli brakuje czasu na pokaz (treść zadań: katalog `zadania`, plik modułu 4).

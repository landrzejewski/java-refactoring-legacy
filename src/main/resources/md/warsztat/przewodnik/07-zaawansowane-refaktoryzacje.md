# Moduł 7. Zaawansowane refaktoryzacje - warsztat CineLegacy: przewodnik prowadzącego

Piętnaście scen w domenie kina pokazuje na żywo wszystkie trzynaście refaktoryzacji z modułu 7 oraz dwa tematy przekrojowe: granicę między refaktoryzacją a zmianą kontraktu i wektor obserwowalnego zachowania. Każda scena ma kod wyjściowy (`start`), kompletne snapshoty po każdym kroku (`stepN`) i test, który po każdym ruchu w IDE ma być zielony. Tam, gdzie krok świadomie zmienia zachowanie (s04, s06, s08, s14, s15), test ma osobne oczekiwania dla wariantów i pokazuje różnicę wprost.

Scena s13 pracuje na **kopii** starego `CinemaManager`, więc oryginał w `pl.training.workshop.legacy` i jego golden master pozostają nietknięte.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh list m7            # sceny modułu i ich kroki
scripts/warsztat.sh test m7/s02        # testy jednej sceny
scripts/warsztat.sh test m7            # wszystkie sceny modułu (286 testów)
scripts/warsztat.sh diff m7/s13 2 3    # co zmienia krok 3 względem kroku 2 (0 = start)
scripts/warsztat.sh diff m7/s13 2 3 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh jump m7/s13 2      # skopiuj step2 do start, gdy brakuje czasu
scripts/warsztat.sh next m7/s13        # następny krok do start + podsumowanie zmian
scripts/warsztat.sh next               # kolejny krok tej samej sceny (scena zapamiętana)
scripts/warsztat.sh prev               # krok wstecz
scripts/warsztat.sh status             # który krok jest teraz w start
scripts/warsztat.sh reset m7/s13       # przywróć start po pokazie
```

- Zasada: **jeden krok - jeden test - jedno zdanie komentarza.** Ruch w IDE, ⌃R na teście sceny, zdanie z sekcji "Co powiedzieć".
- **Krok po kroku bez numerów:** `scripts/warsztat.sh next` wstawia do `start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `start`. Skrypt pamięta ostatnią scenę, więc po pierwszym `next m7/sNN` wystarczy samo `next`. Ręczne zmiany w `start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- Pracujesz zawsze w pakiecie `start`. Snapshoty `stepN` służą do `diff` albo do przeskoku (`next`, `jump`), gdy coś się rozjedzie.
- Zanim zaczniesz, pokaż slajd 2.1 o zachowaniu widocznym z zewnątrz i wracaj do niego przy każdej scenie: *co tu obserwujemy - wynik, wyjątek, stan, efekty, kolejność?* Testy scen celowo obserwują więcej niż sam wynik (audyt w s07, licznik w s12, lista wejściowa w s05, skrzynka nadawcza w s03).
- W s01 start **nie ma testów** i to jest puenta: testy pojawiają się dopiero wtedy, gdy kod ma seam.
- W s10 kompilator zgłasza 4 ostrzeżenia `[deprecation]` (kroki 1 i 2). To celowe: lista ostrzeżeń jest listą klientów do migracji. Zniknie w kroku 3.
- Kroki, które zmieniają kontrakt (s04 krok 2, s06 krok 3, s08 kroki 1-2, s14 kroki 2-3, s15 krok 2), zapowiadaj na głos: "to jest osobny commit, nie refaktoryzacja".

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Pakiet | Czas |
| --- | --- | --- | --- | --- |
| s01 | 7.1. Rozerwanie zależności (Break Dependencies); 2.8. Rozrywanie zależności (Dependency Breaking): po zmianie | 4 | `m7.s01_breakdependencies` | ~20 min |
| s02 | 7.2. Obiekt metody (Extract Method Object) | 3 | `m7.s02_methodobject` | ~15 min |
| s03 | 7.3. Podział odpowiedzialności (Break Responsibilities); 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność | 3 | `m7.s03_breakresponsibilities` | ~12 min |
| s04 | 7.4. Usunięcie powtórzeń (Remove Duplication) | 3 | `m7.s04_removeduplication` | ~12 min |
| s05 | 7.5. Podział długiej metody (Break Method) | 3 | `m7.s05_breakmethod` | ~10 min |
| s06 | 7.6. Obiekt parametrów (Introduce Parameter Object) | 3 | `m7.s06_parameterobject` | ~12 min |
| s07 | 7.7. Spłaszczenie „strzałki” (Remove Arrowhead Antipattern) | 3 | `m7.s07_arrowhead` | ~10 min |
| s08 | 7.8. Kontrole kontraktu (Introduce Design by Contract Checks) | 2 | `m7.s08_designbycontract` | ~10 min |
| s09 | 7.9. Usunięcie podwójnego zaprzeczenia (Remove Double Negative) | 3 | `m7.s09_doublenegative` | ~8 min |
| s10 | 7.11. Koniec z flagami w parametrach (Remove Boolean Method Parameters) | 4 | `m7.s10_booleanparameter` | ~12 min |
| s11 | 7.12. Usunięcie pośrednika (Remove Middle Man) | 3 | `m7.s11_middleman` | ~8 min |
| s12 | 7.13. Natychmiastowy zwrot wyniku (Return ASAP) | 2 | `m7.s12_returnasap` | ~8 min |
| s13 | 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes) | 4 | `m7.s13_godclass` | ~30 min |
| s14 | 2.1. Refaktoryzacja a inne rodzaje zmian | 3 | `m7.s14_contractchange` | ~10 min |
| s15 | 2.1. Zachowanie widoczne z zewnątrz to więcej niż wynik metody | 3 | `m7.s15_behaviourvector` | ~12 min |

## Scena s01. Break Dependencies - seam dla zadania przypomnień

**Temat ze slajdów:** 7.1. Rozerwanie zależności (Break Dependencies); 2.8. Rozrywanie zależności (Dependency Breaking): po zmianie
**Pakiet:** `pl.training.workshop.m7.s01_breakdependencies` · **Test:** `scripts/warsztat.sh test m7/s01`
**Czas:** ~20 min

### W skrócie

**Co robimy:** `ShowtimeReminderJob` sam tworzy bazę, czyta zegar systemowy i woła statyczny mailer, więc nie da się go uruchomić w teście. Kolejnymi małymi ruchami wyciągamy trzy zależności do konstruktora, aż test może podstawić fałszywą bazę, stały zegar i lambdę zamiast maila.

**Zasada:** Break Dependencies tworzy seam - miejsce, w którym można podstawić inną implementację bez edycji algorytmu, żeby uruchomić kod bez kosztownego otoczenia i obserwować jego komunikację. Wybieramy najwęższy skuteczny seam: parametr, zależność konstruktora, `Clock` albo interfejs funkcyjny, a nie interfejs przed każdą klasą. To nie jest zmiana reguły biznesowej, tylko zmiana miejsca tworzenia zależności.

**Efekt:** Klasa ma pierwszy prawdziwy test z granicą 120/121 minut, a produkcyjny konstruktor składa te same implementacje co wcześniej, łącznie z bazą otwieraną przy każdym `run()`. Kosztem są trzy nowe małe typy i konstruktor z trzema parametrami.

### Co widzimy

`ShowtimeReminderJob.run` wysyła przypomnienia na 2 godziny przed seansem. Wszystkie zależności są zaszyte w środku: produkcyjna baza tworzona przez `new`, bieżący czas i statyczny mailer. Konstruktor `LegacyDatabase` rzuca wyjątek poza serwerownią, a `ReminderMailer.send` - poza produkcją. **Tej klasy nie da się uruchomić w teście** - test sceny dla `start` tylko to dokumentuje.

```java
public int run() {
    LegacyDatabase database = new LegacyDatabase();
    LocalDateTime now = LocalDateTime.now();
    ...
            ReminderMailer.send(booking.email(), "Przypomnienie: " + booking.title(), ...);
            database.markReminded(booking.id());
```

Sekwencja rozrywania zależności: nazwij zachowanie i punkt obserwacji, wprowadź najmniejszy szew bez zmiany logiki, zabezpiecz go testem z fake/spy, przenieś wybór do jawnego punktu aktywacji, usuń konstrukcję przejściową. Charakterystyki nie da się napisać przed pierwszym ruchem, więc pierwsze ruchy muszą być mechaniczne i wspierane przez IDE (slajd 2.8).

### Krok 1: Extract Interface + Parameterize Constructor

**Zmiany:**

1. Z klasy `LegacyDatabase` wydzielamy nowy interfejs `BookingStore` z dwiema metodami: `paidBookings()` i `markReminded(String bookingId)`; `LegacyDatabase` zaczyna go implementować, a obie jej metody dostają `@Override` (Extract Interface).
2. W `ShowtimeReminderJob` dodajemy pole `Supplier<BookingStore> stores` i konstruktor z tym parametrem (dochodzą importy `java.util.Objects` i `java.util.function.Supplier`).
3. Dodajemy konstruktor bezargumentowy delegujący do `this(LegacyDatabase::new)` - produkcja składa to samo co wcześniej (Parameterize Constructor).
4. W `run()` zamieniamy `new LegacyDatabase()` na `stores.get()`; zmienna lokalna `database` ma teraz typ `BookingStore`. Reszta metody `run()` bez zmian.

**Po (`BookingStore.java`, nowy plik):**

```java
import java.util.List;

import pl.training.workshop.m7.s01_breakdependencies.PaidBooking;

/** Najwęższy kontrakt, którego potrzebuje ShowtimeReminderJob (wydzielony z LegacyDatabase). */
public interface BookingStore {
    List<PaidBooking> paidBookings();

    void markReminded(String bookingId);
}
```

**Po (`LegacyDatabase.java`):**

```java
public final class LegacyDatabase implements BookingStore {
    public LegacyDatabase() {
        throw new IllegalStateException("brak polaczenia z jdbc:oracle:thin:@prod-db:1521/CINEMA");
    }

    @Override
    public List<PaidBooking> paidBookings() {
        return List.of();
    }

    @Override
    public void markReminded(String bookingId) {
        // UPDATE bookings SET reminded = 1 WHERE id = ?
    }
}
```

**Przed (`ShowtimeReminderJob.java`):**

```java
public final class ShowtimeReminderJob {
    public int run() {
        LegacyDatabase database = new LegacyDatabase();
        LocalDateTime now = LocalDateTime.now();
        int sent = 0;
        ...
    }
}
```

**Po (`ShowtimeReminderJob.java`):**

```java
public final class ShowtimeReminderJob {
    private final Supplier<BookingStore> stores;

    public ShowtimeReminderJob() {
        this(LegacyDatabase::new);
    }

    public ShowtimeReminderJob(Supplier<BookingStore> stores) {
        this.stores = Objects.requireNonNull(stores, "stores");
    }

    public int run() {
        BookingStore database = stores.get();
        LocalDateTime now = LocalDateTime.now();
        int sent = 0;
        ...
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m7/s01` - testy `step1...` zielone: z fałszywą bazą zadanie działa, gdy nic nie jest do wysłania.
**Co powiedzieć:** przekazujemy fabrykę, a nie gotową bazę, bo stary kod otwierał połączenie przy każdym `run()`. Gdybyśmy zrobili `this(new LegacyDatabase())`, wyjątek poleciałby już w konstruktorze - zmienilibyśmy czas życia zależności i moment błędu.
**Snapshot:** `step1/`  ·  **Różnica:** `scripts/warsztat.sh diff m7/s01 0 1`

### Krok 2: Clock jako zależność

**Zmiany:**

1. W `ShowtimeReminderJob` dodajemy pole `Clock clock` i drugi parametr konstruktora (import `java.time.Clock`) - celowo zależność konstruktora, a nie dodatkowy parametr metody `run()`.
2. Konstruktor bezargumentowy przekazuje `Clock.systemDefaultZone()`.
3. W `run()` zamieniamy `LocalDateTime.now()` na `LocalDateTime.now(clock)` - zegar czytamy w tym samym miejscu co wcześniej. Reszta metody `run()` bez zmian.

**Przed:**

```java
private final Supplier<BookingStore> stores;

public ShowtimeReminderJob() {
    this(LegacyDatabase::new);
}

public ShowtimeReminderJob(Supplier<BookingStore> stores) {
    this.stores = Objects.requireNonNull(stores, "stores");
}

public int run() {
    BookingStore database = stores.get();
    LocalDateTime now = LocalDateTime.now();
```

**Po:**

```java
private final Supplier<BookingStore> stores;
private final Clock clock;

public ShowtimeReminderJob() {
    this(LegacyDatabase::new, Clock.systemDefaultZone());
}

public ShowtimeReminderJob(Supplier<BookingStore> stores, Clock clock) {
    this.stores = Objects.requireNonNull(stores, "stores");
    this.clock = Objects.requireNonNull(clock, "clock");
}

public int run() {
    BookingStore database = stores.get();
    LocalDateTime now = LocalDateTime.now(clock);
```

**Uruchom:** test zielony. Test `step2...` pokazuje dwie rzeczy: przypadki bez wysyłki działają przy stałym zegarze, a przypadek "do wysłania" wciąż kończy się wyjątkiem SMTP.
**Co powiedzieć:** czas był ukrytym wejściem. Zegar czytamy w tym samym miejscu co wcześniej (po utworzeniu bazy), więc kolejność się nie zmienia. Następna przeszkoda jest widoczna w teście - statyczny mailer.
**Snapshot:** `step2/`  ·  **Różnica:** `scripts/warsztat.sh diff m7/s01 1 2`

### Krok 3: Subclass and Override Method i pierwszy test

**Zmiany:**

1. Wywołanie `ReminderMailer.send(...)` z `run()` wydzielamy do nowej metody `protected void sendReminder(String to, String subject, String body)` (Extract Method).
2. Usuwamy `final` z klasy, żeby dało się ją rozszerzyć.
3. W teście powstaje podklasa anonimowa, która nadpisuje `sendReminder` i zapisuje wiadomości do listy - to jest **pierwszy prawdziwy test** tej klasy (Subclass and Override Method).

**Przed:**

```java
public final class ShowtimeReminderJob {
    ...
    if (!booking.reminded() && minutes > 0 && minutes <= 120) {
        ReminderMailer.send(booking.email(),
                "Przypomnienie: " + booking.title(),
                "Seans zaczyna sie o " + booking.start().toLocalTime());
        database.markReminded(booking.id());
```

**Po:**

```java
public class ShowtimeReminderJob {
    ...
    if (!booking.reminded() && minutes > 0 && minutes <= 120) {
        sendReminder(booking.email(),
                "Przypomnienie: " + booking.title(),
                "Seans zaczyna sie o " + booking.start().toLocalTime());
        database.markReminded(booking.id());
    ...
    protected void sendReminder(String to, String subject, String body) {
        ReminderMailer.send(to, subject, body);
    }
}
```

**Uruchom:** test zielony: 3 przypadki z granicą 120/121 minut, już przypomniane i już rozpoczęte.
**Co powiedzieć:** to najtańszy seam, gdy nie możemy jeszcze zmienić konstruktora - ale ma cenę: klasa przestała być `final`, a test zależy od szczegółu implementacji (nazwy metody chronionej).
**Snapshot:** `step3/`  ·  **Różnica:** `scripts/warsztat.sh diff m7/s01 2 3`

### Krok 4: seam z dziedziczenia na interfejs funkcyjny

**Zmiany:**

1. Powstaje nowy plik `ReminderSender.java`: interfejs z adnotacją `@FunctionalInterface` i jedną metodą `void send(String to, String subject, String body)`.
2. W `ShowtimeReminderJob` dodajemy pole `ReminderSender sender` i trzeci parametr konstruktora; konstruktor bezargumentowy przekazuje `ReminderMailer::send`.
3. Ciało `sendReminder` zmieniamy na `sender.send(...)`, wstawiamy je w miejsce wywołania w `run()` i usuwamy metodę `sendReminder` (Inline Method).
4. Przywracamy `final` na klasie. W teście podklasę zastępuje lambda.

**Po (`ReminderSender.java`, nowy plik):**

```java
/** Najwęższy seam dla powiadomień: interfejs funkcyjny, w teście wystarczy lambda. */
@FunctionalInterface
public interface ReminderSender {
    void send(String to, String subject, String body);
}
```

**Przed (`ShowtimeReminderJob.java`):**

```java
public class ShowtimeReminderJob {
    private final Supplier<BookingStore> stores;
    private final Clock clock;

    public ShowtimeReminderJob() {
        this(LegacyDatabase::new, Clock.systemDefaultZone());
    }

    public ShowtimeReminderJob(Supplier<BookingStore> stores, Clock clock) {
        this.stores = Objects.requireNonNull(stores, "stores");
        this.clock = Objects.requireNonNull(clock, "clock");
    }
    ...
    sendReminder(booking.email(),
            "Przypomnienie: " + booking.title(),
            "Seans zaczyna sie o " + booking.start().toLocalTime());
    ...
    protected void sendReminder(String to, String subject, String body) {
        ReminderMailer.send(to, subject, body);
    }
}
```

**Po (`ShowtimeReminderJob.java`):**

```java
public final class ShowtimeReminderJob {
    private final Supplier<BookingStore> stores;
    private final Clock clock;
    private final ReminderSender sender;

    public ShowtimeReminderJob() {
        this(LegacyDatabase::new, Clock.systemDefaultZone(), ReminderMailer::send);
    }

    public ShowtimeReminderJob(Supplier<BookingStore> stores, Clock clock, ReminderSender sender) {
        this.stores = Objects.requireNonNull(stores, "stores");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.sender = Objects.requireNonNull(sender, "sender");
    }
    ...
    sender.send(booking.email(),
            "Przypomnienie: " + booking.title(),
            "Seans zaczyna sie o " + booking.start().toLocalTime());
    ...
}
```

**Uruchom:** test zielony - te same 3 przypadki dla `step3` (podklasa) i `step4` (lambda).
**Co powiedzieć:** pod ochroną testu z kroku 3 wymieniliśmy seam na najwęższy możliwy. Produkcja w domyślnym konstruktorze składa dokładnie te same implementacje co wcześniej - zmieniło się **miejsce tworzenia zależności**, nie reguła.
**Snapshot:** `step4/`  ·  **Różnica:** `scripts/warsztat.sh diff m7/s01 3 4`

### Rozwiązanie i uzasadnienie

`step4/ShowtimeReminderJob`: trzy zależności w konstruktorze, każda o najwęższym kontrakcie potrzebnym klientowi (`BookingStore` z dwiema metodami, `Clock`, `ReminderSender` z jedną). Reguła przypomnień nie zmieniła się ani o znak. Dopiero teraz można bezpiecznie dodać nową regułę biznesową (np. przypomnienie SMS), bo test widzi i czas, i wysyłki.

### Pułapki

- `this(new LegacyDatabase())` w domyślnym konstruktorze: zmiana czasu życia i momentu wyjątku (test `step1KeepsConnectionLifetimeOfProductionConstructor`).
- Interfejs "na zapas" z wszystkimi metodami `LegacyDatabase` zamiast dwóch potrzebnych.
- `sealed` na interfejsie seamu - test nie podstawi wtedy własnej implementacji.
- Zostawienie Subclass and Override na stałe: klasa otwarta do dziedziczenia tylko dla testu.

### Pytanie do sali

Kiedy Subclass and Override jest lepszym pierwszym ruchem niż Parameterize Constructor?

## Scena s02. Extract Method Object - wycena zamówienia grupowego

**Temat ze slajdów:** 7.2. Obiekt metody (Extract Method Object)
**Pakiet:** `pl.training.workshop.m7.s02_methodobject` · **Test:** `scripts/warsztat.sh test m7/s02`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `GroupPricing.quote` ma osiem splątanych zmiennych lokalnych i pętlę z dwoma wynikami, więc zwykły Extract Method się nie udaje. Przenosimy całe ciało dosłownie do obiektu `GroupQuoteCalculation`, zmienne robocze robimy polami i dopiero wtedy tniemy algorytm na nazwane kroki.

**Zasada:** Extract Method Object zamienia jedno wywołanie metody w krótko żyjący obiekt, którego pola niosą stan lokalny, dzięki czemu każdy blok może stać się metodą bez parametrów. Stosujemy go dopiero wtedy, gdy przepływ lokalnego stanu blokuje zwykłe ekstrakcje, w kolejności: skopiuj bez upraszczania, deleguj, porównaj, potem porządkuj.

**Efekt:** `calculate()` czyta się jak sześć kroków wyceny, a publiczne API `GroupPricing` i `Quote` się nie zmieniły. Kolejność wywołań kroków staje się kontraktem, a obiekt musi powstawać na każde wywołanie, bo inaczej wyceny zaczną współdzielić stan.

### Co widzimy

`GroupPricing.quote` liczy cenę zamówienia (także grupowego): cena formatu, zniżki, poranek, okulary 3D, VIP, rabat 10% od 10 biletów, opłaty online i punkty. Osiem zmiennych lokalnych karmi się nawzajem. Pętla ma dwa wyjścia (`tickets`, `count`) i trzy wejścia robocze.

```java
Money tickets = Money.ZERO;
int count = 0;
for (String type : order.ticketTypes()) {
    ...
    Money price = base.minus(base.percent(discount));
    if (morning) { price = price.minus(Money.of("5.00")); }
    if (glasses) { price = price.plus(Money.of("3.00")); }
    tickets = tickets.plus(price);
    count++;
}
```

Spróbuj ⌥⌘M na pętli: IntelliJ odmówi (wiele wartości wyjściowych). To jest moment na Method Object.

### Krok 1: Extract Method Object - kopia bez upraszczania

**Zmiany:**

1. Powstaje nowa klasa `GroupQuoteCalculation` z polem `order` ustawianym w konstruktorze i metodą `calculate()`. Jeden obiekt tej klasy to jedno wykonanie wyceny.
2. Ciało metody `GroupPricing.quote` kopiujemy do `calculate()` dosłownie, bez żadnych uproszczeń. Dzięki temu test porównuje tę samą logikę, tylko w innym miejscu.
3. W `GroupPricing.quote` zostaje jedna linia, która tworzy nowy obiekt i woła `calculate()`. Publiczne API się nie zmienia.
4. IntelliJ ma gotową refaktoryzację Replace Method with Method Object, ale tworzy ona klasę wewnętrzną (patrz Pułapki), dlatego tu robimy ten ruch ręcznie.

**Przed (`GroupPricing.java`):**

```java
public Quote quote(GroupOrder order) {
    Money base;
    switch (order.format()) {
        case "IMAX" -> base = Money.of("40.00");
        case "3D" -> base = Money.of("32.00");
        default -> base = Money.of("25.00");
    }
    boolean morning = order.start().isBefore(LocalTime.NOON);
    boolean glasses = order.format().equals("3D") && !order.ownGlasses();
    Money tickets = Money.ZERO;
    int count = 0;
    for (String type : order.ticketTypes()) {
        int discount = switch (type) {
            case "STUDENT" -> 25;
            case "SENIOR" -> 30;
            case "CHILD" -> 40;
            default -> 0;
        };
        Money price = base.minus(base.percent(discount));
        if (morning) {
            price = price.minus(Money.of("5.00"));
        }
        if (glasses) {
            price = price.plus(Money.of("3.00"));
        }
        tickets = tickets.plus(price);
        count++;
    }
    tickets = tickets.plus(Money.of("10.00").times(order.vipSeats()));
    if (count >= 10) {
        tickets = tickets.minus(tickets.percent(10));
    }
    Money fees = order.online() ? Money.of("2.00").times(count) : Money.ZERO;
    Money total = tickets.plus(fees);
    int points = tickets.amount().intValue() / 10;
    return new Quote(tickets, fees, total, points);
}
```

**Po (`GroupPricing.java`):**

```java
public Quote quote(GroupOrder order) {
    return new GroupQuoteCalculation(order).calculate();
}
```

**Po (`GroupQuoteCalculation.java`, nowa klasa):**

```java
final class GroupQuoteCalculation {
    private final GroupOrder order;

    GroupQuoteCalculation(GroupOrder order) {
        this.order = order;
    }

    Quote calculate() {
        Money base;
        switch (order.format()) {
            case "IMAX" -> base = Money.of("40.00");
            case "3D" -> base = Money.of("32.00");
            default -> base = Money.of("25.00");
        }
        boolean morning = order.start().isBefore(LocalTime.NOON);
        boolean glasses = order.format().equals("3D") && !order.ownGlasses();
        Money tickets = Money.ZERO;
        int count = 0;
        for (String type : order.ticketTypes()) {
            int discount = switch (type) {
                case "STUDENT" -> 25;
                case "SENIOR" -> 30;
                case "CHILD" -> 40;
                default -> 0;
            };
            Money price = base.minus(base.percent(discount));
            if (morning) {
                price = price.minus(Money.of("5.00"));
            }
            if (glasses) {
                price = price.plus(Money.of("3.00"));
            }
            tickets = tickets.plus(price);
            count++;
        }
        tickets = tickets.plus(Money.of("10.00").times(order.vipSeats()));
        if (count >= 10) {
            tickets = tickets.minus(tickets.percent(10));
        }
        Money fees = order.online() ? Money.of("2.00").times(count) : Money.ZERO;
        Money total = tickets.plus(fees);
        int points = tickets.amount().intValue() / 10;
        return new Quote(tickets, fees, total, points);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m7/s02` - 24 testy zielone.
**Co powiedzieć:** najpierw kopiujemy kod, delegujemy do kopii i porównujemy wyniki, a sprzątamy dopiero potem. Obiekt metody powstaje na każde wywołanie, więc nie ma współdzielonego stanu między wycenami.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m7/s02 0 1`

### Krok 2: zmienne lokalne jako pola

**Zmiany:**

1. Pięć zmiennych roboczych metody `calculate()` (`base`, `morning`, `glasses`, `tickets`, `count`) zamieniamy na prywatne pola klasy `GroupQuoteCalculation` (Convert Local to Field, ⌥⌘F).
2. W metodzie znikają deklaracje tych zmiennych, a zostają same przypisania. `tickets` i `count` dostają wartość początkową już przy deklaracji pola (`count` to domyślne 0).
3. Kolejność obliczeń zostaje taka sama. Zmienne używane tylko na końcu (`fees`, `total`, `points`) pozostają lokalne.

**Przed (`GroupQuoteCalculation.java`):**

```java
final class GroupQuoteCalculation {
    private final GroupOrder order;

    GroupQuoteCalculation(GroupOrder order) {
        this.order = order;
    }

    Quote calculate() {
        Money base;
        switch (order.format()) {
            case "IMAX" -> base = Money.of("40.00");
            case "3D" -> base = Money.of("32.00");
            default -> base = Money.of("25.00");
        }
        boolean morning = order.start().isBefore(LocalTime.NOON);
        boolean glasses = order.format().equals("3D") && !order.ownGlasses();
        Money tickets = Money.ZERO;
        int count = 0;
        for (String type : order.ticketTypes()) {
            int discount = switch (type) {
                case "STUDENT" -> 25;
                case "SENIOR" -> 30;
                case "CHILD" -> 40;
                default -> 0;
            };
            Money price = base.minus(base.percent(discount));
            if (morning) {
                price = price.minus(Money.of("5.00"));
            }
            if (glasses) {
                price = price.plus(Money.of("3.00"));
            }
            tickets = tickets.plus(price);
            count++;
        }
        tickets = tickets.plus(Money.of("10.00").times(order.vipSeats()));
        if (count >= 10) {
            tickets = tickets.minus(tickets.percent(10));
        }
        Money fees = order.online() ? Money.of("2.00").times(count) : Money.ZERO;
        Money total = tickets.plus(fees);
        int points = tickets.amount().intValue() / 10;
        return new Quote(tickets, fees, total, points);
    }
}
```

**Po (`GroupQuoteCalculation.java`):**

```java
final class GroupQuoteCalculation {
    private final GroupOrder order;
    private Money base;
    private boolean morning;
    private boolean glasses;
    private Money tickets = Money.ZERO;
    private int count;

    GroupQuoteCalculation(GroupOrder order) {
        this.order = order;
    }

    Quote calculate() {
        switch (order.format()) {
            case "IMAX" -> base = Money.of("40.00");
            case "3D" -> base = Money.of("32.00");
            default -> base = Money.of("25.00");
        }
        morning = order.start().isBefore(LocalTime.NOON);
        glasses = order.format().equals("3D") && !order.ownGlasses();
        for (String type : order.ticketTypes()) {
            int discount = switch (type) {
                case "STUDENT" -> 25;
                case "SENIOR" -> 30;
                case "CHILD" -> 40;
                default -> 0;
            };
            Money price = base.minus(base.percent(discount));
            if (morning) {
                price = price.minus(Money.of("5.00"));
            }
            if (glasses) {
                price = price.plus(Money.of("3.00"));
            }
            tickets = tickets.plus(price);
            count++;
        }
        tickets = tickets.plus(Money.of("10.00").times(order.vipSeats()));
        if (count >= 10) {
            tickets = tickets.minus(tickets.percent(10));
        }
        Money fees = order.online() ? Money.of("2.00").times(count) : Money.ZERO;
        Money total = tickets.plus(fees);
        int points = tickets.amount().intValue() / 10;
        return new Quote(tickets, fees, total, points);
    }
}
```

(klasa `GroupPricing` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** teraz każdy blok może zostać metodą bez parametrów i bez wielu wyjść - stan niosą pola. To działa tylko dlatego, że obiekt żyje jedno wywołanie.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m7/s02 1 2`

### Krok 3: Extract Method wewnątrz obiektu

**Zmiany:**

1. Z metody `calculate()` wydzielamy kolejno `readConditions`, `addTickets`, `addVipSeats`, `applyGroupDiscount`, `bookingFees` i `loyaltyPoints` (Extract Method, ⌥⌘M). Żadna z nich nie potrzebuje parametrów, bo stan niosą pola.
2. Z ciała pętli w `addTickets` wydzielamy jeszcze `ticketPrice(type)` z ceną jednego biletu i statyczną `discountPercent(type)` z procentem zniżki.
3. Zmienne `total` i `points` znikają: ich wyrażenia trafiają wprost do wywołania konstruktora `Quote` (Inline Variable, ⌥⌘N).
4. W `readConditions` instrukcja `switch` z przypisaniem w każdej gałęzi staje się wyrażeniem `switch` z jednym przypisaniem do `base`.

**Przed (`GroupQuoteCalculation.java`):**

```java
Quote calculate() {
    switch (order.format()) {
        case "IMAX" -> base = Money.of("40.00");
        case "3D" -> base = Money.of("32.00");
        default -> base = Money.of("25.00");
    }
    morning = order.start().isBefore(LocalTime.NOON);
    glasses = order.format().equals("3D") && !order.ownGlasses();
    for (String type : order.ticketTypes()) {
        int discount = switch (type) {
            case "STUDENT" -> 25;
            case "SENIOR" -> 30;
            case "CHILD" -> 40;
            default -> 0;
        };
        Money price = base.minus(base.percent(discount));
        if (morning) {
            price = price.minus(Money.of("5.00"));
        }
        if (glasses) {
            price = price.plus(Money.of("3.00"));
        }
        tickets = tickets.plus(price);
        count++;
    }
    tickets = tickets.plus(Money.of("10.00").times(order.vipSeats()));
    if (count >= 10) {
        tickets = tickets.minus(tickets.percent(10));
    }
    Money fees = order.online() ? Money.of("2.00").times(count) : Money.ZERO;
    Money total = tickets.plus(fees);
    int points = tickets.amount().intValue() / 10;
    return new Quote(tickets, fees, total, points);
}
```

**Po (`GroupQuoteCalculation.java`):**

```java
Quote calculate() {
    readConditions();
    addTickets();
    addVipSeats();
    applyGroupDiscount();
    Money fees = bookingFees();
    return new Quote(tickets, fees, tickets.plus(fees), loyaltyPoints());
}

private void readConditions() {
    base = switch (order.format()) {
        case "IMAX" -> Money.of("40.00");
        case "3D" -> Money.of("32.00");
        default -> Money.of("25.00");
    };
    morning = order.start().isBefore(LocalTime.NOON);
    glasses = order.format().equals("3D") && !order.ownGlasses();
}

private void addTickets() {
    for (String type : order.ticketTypes()) {
        tickets = tickets.plus(ticketPrice(type));
        count++;
    }
}

private Money ticketPrice(String type) {
    Money price = base.minus(base.percent(discountPercent(type)));
    if (morning) {
        price = price.minus(Money.of("5.00"));
    }
    if (glasses) {
        price = price.plus(Money.of("3.00"));
    }
    return price;
}

private static int discountPercent(String type) {
    return switch (type) {
        case "STUDENT" -> 25;
        case "SENIOR" -> 30;
        case "CHILD" -> 40;
        default -> 0;
    };
}

private void addVipSeats() {
    tickets = tickets.plus(Money.of("10.00").times(order.vipSeats()));
}

private void applyGroupDiscount() {
    if (count >= 10) {
        tickets = tickets.minus(tickets.percent(10));
    }
}

private Money bookingFees() {
    return order.online() ? Money.of("2.00").times(count) : Money.ZERO;
}

private int loyaltyPoints() {
    return tickets.amount().intValue() / 10;
}
```

(pola i konstruktor bez zmian)

**Uruchom:** test zielony - w tym przypadek z rabatem 23.125 zaokrąglonym do 23.13.
**Co powiedzieć:** kolejność wywołań jest kontraktem: rabat grupowy liczony po dodaniu VIP, punkty po rabacie. Metody z efektem na polach czytają się jak kroki algorytmu.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m7/s02 2 3`

### Rozwiązanie i uzasadnienie

`step3/GroupQuoteCalculation`: jedno wykonanie wyceny jako obiekt, sześć nazwanych kroków. Publiczne API `GroupPricing` i kontrakt `Quote` bez zmian. Porównaj ze sceną s05: tam dane łatwo przechodzą między etapami, więc Method Object byłby zbędny.

### Pułapki

- Obiekt metody jako pole usługi (`private final GroupQuoteCalculation calc`) - pola przeżyją wywołanie i wyceny zaczną się mieszać.
- Upraszczanie w trakcie kopiowania (np. `count` zastąpione `ticketTypes().size()` przed testem).
- Niestatyczna klasa wewnętrzna ukrywa referencję do obiektu zewnętrznego.
- Zmiana momentu odczytu danych (np. `order.start()` czytane w konstruktorze zamiast w `calculate()`).

### Pytanie do sali

Po co w ogóle Method Object, skoro można zwrócić record `(tickets, count)` z wydzielonej pętli?

## Scena s03. Break Responsibilities - walidacja, wycena, powiadomienie

**Temat ze slajdów:** 7.3. Podział odpowiedzialności (Break Responsibilities); 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność
**Pakiet:** `pl.training.workshop.m7.s03_breakresponsibilities` · **Test:** `scripts/warsztat.sh test m7/s03`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `BookingDesk.book` waliduje prośbę, wycenia miejsca i wysyła powiadomienie, czyli ma trzy powody zmiany od trzech różnych działów kina. Wydzielamy po jednej klasie na raz: `BookingValidator`, `TicketPricer` z rekordem `Pricing` i `BookingNotifier`.

**Zasada:** Break Responsibilities dzieli klasę według powodów zmiany, a nie według liczby linii czy metod. Wydzielamy spójny klaster, stara klasa zostaje delegującą fasadą, a każdy stan ma dokładnie jednego właściciela, bez dwóch kopii.

**Efekt:** `BookingDesk` tylko składa kroki w tej samej kolejności co wcześniej, a publiczny konstruktor i `book` są bez zmian, więc klienci niczego nie zauważają. `Outbox` należy wyłącznie do notifiera, a w prawdziwym systemie trzeba jeszcze pilnować granic transakcji między nowymi klasami.

### Co widzimy

`BookingDesk.book` waliduje prośbę, wycenia miejsca i wysyła powiadomienie do `Outbox`. Trzy powody zmiany: reguły walidacji (obsługa klienta), cennik (finanse), treść wiadomości (marketing). Komentarze `// walidacja`, `// wycena`, `// powiadomienie` wyznaczają klastry. Test obserwuje wynik i zawartość skrzynki nadawczej.

```java
BigDecimal total = BigDecimal.ZERO;
int vipSeats = 0;
for (String seat : request.seats()) { ... }
// powiadomienie
String text = "Rezerwacja " + request.seats().size() + " miejsc";
if (vipSeats > 0) { ... }
```

### Krok 1: Extract Class - walidacja

**Zmiany:**

1. Blok `// walidacja` z metody `BookingDesk.book` wydzielamy do metody `firstError(request)` (Extract Method, ⌥⌘M), a potem przenosimy do nowej klasy `BookingValidator` (Move, F6). Reguły walidacji mają odtąd własnego właściciela.
2. Metoda zwraca `Optional<String>`: każde `return "ERROR: ..."` zmienia się na `return Optional.of("ERROR: ...")`, a brak błędu to `Optional.empty()`. Kolejność kontroli się nie zmienia.
3. `BookingDesk` dostaje pole `validator`, a `book` zaczyna się od sprawdzenia wyniku `firstError` i zwraca błąd, jeśli jest.

**Przed (`BookingDesk.java`):**

```java
public String book(BookingRequest request) {
    // walidacja
    if (request.email() == null || !request.email().contains("@")) {
        return "ERROR: niepoprawny e-mail";
    }
    if (request.seats().isEmpty()) {
        return "ERROR: brak miejsc";
    }
    for (String seat : request.seats()) {
        if (!seat.matches("[A-L][0-9]{1,2}")) {
            return "ERROR: niepoprawne miejsce " + seat;
        }
    }

    // wycena
    BigDecimal base = switch (request.format()) {
        case "IMAX" -> new BigDecimal("40.00");
        case "3D" -> new BigDecimal("32.00");
        default -> new BigDecimal("25.00");
    };
    BigDecimal total = BigDecimal.ZERO;
    int vipSeats = 0;
    for (String seat : request.seats()) {
        total = total.add(base);
        if (Integer.parseInt(seat.substring(1)) >= 10) {
            total = total.add(new BigDecimal("10.00"));
            vipSeats++;
        }
    }

    // powiadomienie
    String text = "Rezerwacja " + request.seats().size() + " miejsc";
    if (vipSeats > 0) {
        text = text + " (VIP: " + vipSeats + ")";
    }
    outbox.send(request.email(), text + ", do zaplaty " + total);
    return "OK " + total;
}
```

**Po (`BookingValidator.java`, nowa klasa):**

```java
final class BookingValidator {
    Optional<String> firstError(BookingRequest request) {
        if (request.email() == null || !request.email().contains("@")) {
            return Optional.of("ERROR: niepoprawny e-mail");
        }
        if (request.seats().isEmpty()) {
            return Optional.of("ERROR: brak miejsc");
        }
        for (String seat : request.seats()) {
            if (!seat.matches("[A-L][0-9]{1,2}")) {
                return Optional.of("ERROR: niepoprawne miejsce " + seat);
            }
        }
        return Optional.empty();
    }
}
```

**Po (`BookingDesk.java`):**

```java
private final BookingValidator validator = new BookingValidator();

public String book(BookingRequest request) {
    Optional<String> error = validator.firstError(request);
    if (error.isPresent()) {
        return error.get();
    }

    // wycena
    BigDecimal base = switch (request.format()) {
        case "IMAX" -> new BigDecimal("40.00");
        case "3D" -> new BigDecimal("32.00");
        default -> new BigDecimal("25.00");
    };
    BigDecimal total = BigDecimal.ZERO;
    int vipSeats = 0;
    for (String seat : request.seats()) {
        total = total.add(base);
        if (Integer.parseInt(seat.substring(1)) >= 10) {
            total = total.add(new BigDecimal("10.00"));
            vipSeats++;
        }
    }

    // powiadomienie
    String text = "Rezerwacja " + request.seats().size() + " miejsc";
    if (vipSeats > 0) {
        text = text + " (VIP: " + vipSeats + ")";
    }
    outbox.send(request.email(), text + ", do zaplaty " + total);
    return "OK " + total;
}
```

**Uruchom:** `scripts/warsztat.sh test m7/s03` - 20 testów zielonych (w tym priorytet: zły e-mail przed brakiem miejsc).
**Co powiedzieć:** kolejność kontroli jest częścią kontraktu, bo klient dostaje tylko pierwszy znaleziony błąd.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m7/s03 0 1`

### Krok 2: Extract Class - wycena z wynikiem jako rekord

**Zmiany:**

1. Powstaje rekord `Pricing` z dwoma wynikami wyceny: `total` (suma) i `vipSeats` (liczba miejsc VIP potrzebna w powiadomieniu).
2. Blok `// wycena` z `BookingDesk.book` przenosimy do metody `price(request)` w nowej klasie `TicketPricer` (Extract Method, ⌥⌘M, potem Move, F6). Zamiast dwóch zmiennych lokalnych metoda zwraca jeden obiekt `Pricing`.
3. `BookingDesk` dostaje pole `pricer`, a powiadomienie i wynik metody czytają wartości z `pricing`.

**Przed (`BookingDesk.java`):**

```java
public String book(BookingRequest request) {
    Optional<String> error = validator.firstError(request);
    if (error.isPresent()) {
        return error.get();
    }

    // wycena
    BigDecimal base = switch (request.format()) {
        case "IMAX" -> new BigDecimal("40.00");
        case "3D" -> new BigDecimal("32.00");
        default -> new BigDecimal("25.00");
    };
    BigDecimal total = BigDecimal.ZERO;
    int vipSeats = 0;
    for (String seat : request.seats()) {
        total = total.add(base);
        if (Integer.parseInt(seat.substring(1)) >= 10) {
            total = total.add(new BigDecimal("10.00"));
            vipSeats++;
        }
    }

    // powiadomienie
    String text = "Rezerwacja " + request.seats().size() + " miejsc";
    if (vipSeats > 0) {
        text = text + " (VIP: " + vipSeats + ")";
    }
    outbox.send(request.email(), text + ", do zaplaty " + total);
    return "OK " + total;
}
```

**Po (`Pricing.java`, nowy rekord):**

```java
record Pricing(BigDecimal total, int vipSeats) {
}
```

**Po (`TicketPricer.java`, nowa klasa):**

```java
final class TicketPricer {
    Pricing price(BookingRequest request) {
        BigDecimal base = switch (request.format()) {
            case "IMAX" -> new BigDecimal("40.00");
            case "3D" -> new BigDecimal("32.00");
            default -> new BigDecimal("25.00");
        };
        BigDecimal total = BigDecimal.ZERO;
        int vipSeats = 0;
        for (String seat : request.seats()) {
            total = total.add(base);
            if (Integer.parseInt(seat.substring(1)) >= 10) {
                total = total.add(new BigDecimal("10.00"));
                vipSeats++;
            }
        }
        return new Pricing(total, vipSeats);
    }
}
```

**Po (`BookingDesk.java`):**

```java
private final TicketPricer pricer = new TicketPricer();

public String book(BookingRequest request) {
    Optional<String> error = validator.firstError(request);
    if (error.isPresent()) {
        return error.get();
    }
    Pricing pricing = pricer.price(request);

    // powiadomienie
    String text = "Rezerwacja " + request.seats().size() + " miejsc";
    if (pricing.vipSeats() > 0) {
        text = text + " (VIP: " + pricing.vipSeats() + ")";
    }
    outbox.send(request.email(), text + ", do zaplaty " + pricing.total());
    return "OK " + pricing.total();
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** `vipSeats` potrzebuje powiadomienie, a liczy cennik - rekord jawnie opisuje ten przepływ zamiast ukrytej zmiennej lokalnej.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m7/s03 1 2`

### Krok 3: Extract Class - powiadomienie, BookingDesk jako orkiestrator

**Zmiany:**

1. Blok `// powiadomienie` z `BookingDesk.book` przenosimy do metody `bookingConfirmed(request, pricing)` w nowej klasie `BookingNotifier` (Extract Method, ⌥⌘M, potem Move, F6).
2. Pole z `Outbox` przechodzi do `BookingNotifier`. `BookingDesk` już go nie przechowuje, więc skrzynka nadawcza ma jednego właściciela.
3. Publiczny konstruktor `BookingDesk(Outbox)` zostaje dla klientów, ale tylko składa współpracowników i przekazuje ich do nowego konstruktora pakietowego przez `this(...)`.
4. Metoda `book` składa trzy kroki w tej samej kolejności co wcześniej: walidacja, wycena, powiadomienie.

**Przed (`BookingDesk.java`):**

```java
public final class BookingDesk {
    private final Outbox outbox;
    private final BookingValidator validator = new BookingValidator();
    private final TicketPricer pricer = new TicketPricer();

    public BookingDesk(Outbox outbox) {
        this.outbox = Objects.requireNonNull(outbox, "outbox");
    }

    public String book(BookingRequest request) {
        Optional<String> error = validator.firstError(request);
        if (error.isPresent()) {
            return error.get();
        }
        Pricing pricing = pricer.price(request);

        // powiadomienie
        String text = "Rezerwacja " + request.seats().size() + " miejsc";
        if (pricing.vipSeats() > 0) {
            text = text + " (VIP: " + pricing.vipSeats() + ")";
        }
        outbox.send(request.email(), text + ", do zaplaty " + pricing.total());
        return "OK " + pricing.total();
    }
}
```

**Po (`BookingNotifier.java`, nowa klasa):**

```java
final class BookingNotifier {
    private final Outbox outbox;

    BookingNotifier(Outbox outbox) {
        this.outbox = Objects.requireNonNull(outbox, "outbox");
    }

    void bookingConfirmed(BookingRequest request, Pricing pricing) {
        String text = "Rezerwacja " + request.seats().size() + " miejsc";
        if (pricing.vipSeats() > 0) {
            text = text + " (VIP: " + pricing.vipSeats() + ")";
        }
        outbox.send(request.email(), text + ", do zaplaty " + pricing.total());
    }
}
```

**Po (`BookingDesk.java`):**

```java
public final class BookingDesk {
    private final BookingValidator validator;
    private final TicketPricer pricer;
    private final BookingNotifier notifier;

    public BookingDesk(Outbox outbox) {
        this(new BookingValidator(), new TicketPricer(), new BookingNotifier(outbox));
    }

    BookingDesk(BookingValidator validator, TicketPricer pricer, BookingNotifier notifier) {
        this.validator = Objects.requireNonNull(validator, "validator");
        this.pricer = Objects.requireNonNull(pricer, "pricer");
        this.notifier = Objects.requireNonNull(notifier, "notifier");
    }

    public String book(BookingRequest request) {
        Optional<String> error = validator.firstError(request);
        if (error.isPresent()) {
            return error.get();
        }
        Pricing pricing = pricer.price(request);
        notifier.bookingConfirmed(request, pricing);
        return "OK " + pricing.total();
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** klasa składa kroki, ale nie zna ich szczegółów. Stan (`Outbox`) ma jednego właściciela.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m7/s03 2 3`

### Rozwiązanie i uzasadnienie

`step3/BookingDesk` z trzema współpracownikami. Publiczne API bez zmian, więc klienci niczego nie zauważają. Kierunek zależności jest czytelny: orkiestrator zna usługi, usługi nie znają orkiestratora.

### Pułapki

- Podział według liczby linii, a nie powodu zmiany.
- Dwie kopie stanu (np. `Outbox` w `BookingDesk` i w `BookingNotifier`).
- Przeniesienie powiadomienia przed wycenę "bo tak ładniej" - zmiana kolejności efektów.
- W prawdziwym systemie: rozdzielenie transakcji (zapis i wysyłka w innych granicach).

### Pytanie do sali

Czy `TicketPricer` powinien dostać `BookingRequest`, czy tylko format i listę miejsc?

## Scena s04. Remove Duplication - rabat grupowy w kasie i w sklepie

**Temat ze slajdów:** 7.4. Usunięcie powtórzeń (Remove Duplication)
**Pakiet:** `pl.training.workshop.m7.s04_removeduplication` · **Test:** `scripts/warsztat.sh test m7/s04`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Reguła "10 i więcej biletów to 10% rabatu" żyje w `BoxOffice` i `WebShop`, zapisana zupełnie inaczej i z innym zaokrągleniem. Najpierw ujednolicamy zapis, żeby różnica stała się widoczna, potem świadomie decydujemy o zaokrągleniu i wydzielamy regułę do `GroupDiscount`.

**Zasada:** Remove Duplication łączy fragmenty reprezentujące tę samą wiedzę, czyli regułę, która zmienia się razem, a nie podobny tekst. Podobne reguły z niezależnych kontekstów mogą celowo żyć osobno, a wspólna metoda z flagą "żeby nic nie zmienić" zwykle utrwala przypadkową różnicę.

**Efekt:** Reguła rabatu ma jednego właściciela, a opłata online zostaje jawnie w `WebShop`. Zachowanie świadomie się zmienia: w przypadku brzegowym sklep zaokrągla teraz HALF_UP jak kasa i klient płaci grosz mniej, co trafia do osobnego commita jako zmiana kontraktu.

### Co widzimy

Reguła "10+ biletów = -10%" żyje w dwóch miejscach, zapisana inaczej: `BoxOffice` (pętla, `> 9`, `multiply(0.10)`, HALF_UP) i `WebShop` (stream, `>= 10`, `x * 10 / 100`, **HALF_EVEN**). Tekstowo niepodobne, ale to ta sama wiedza. Czy różnica w zaokrągleniu to decyzja, czy przypadek?

```java
// BoxOffice
BigDecimal discount = sum.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
// WebShop
tickets = tickets.subtract(tickets.multiply(BigDecimal.TEN)
        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_EVEN));
```

Test `S04RoundingDecisionTest` pokazuje przypadek brzegowy: 3 x student 2D (18.75) + 7 x normalny = 231.25, rabat 23.125. Kasa odejmuje 23.13, sklep 23.12.

### Krok 1: ujednolicenie zapisu (bez zmiany zachowania)

**Zmiany:**

1. W `BoxOffice` i `WebShop` liczby z reguły rabatu dostają nazwy `GROUP_SIZE` i `GROUP_DISCOUNT` (Extract Constant, ⌥⌘C).
2. W `BoxOffice` zmienna `sum` nazywa się teraz `tickets` (Rename, ⇧F6), a warunek `> 9` zmienia się na równoważny `>= GROUP_SIZE`.
3. W `WebShop` stream z `reduce` zamieniamy na taką samą pętlę jak w kasie, a parametr `prices` nazywa się `ticketPrices`.
4. W `WebShop` rabat liczony jako `x * 10 / 100` zapisujemy jako mnożenie przez stałą, ale zaokrąglenie `HALF_EVEN` celowo zostaje. Dzięki temu jedyna różnica w regule rabatu stoi w jednej, widocznej linii.

**Przed (`BoxOffice.java`):**

```java
public final class BoxOffice {
    public BigDecimal total(List<BigDecimal> ticketPrices) {
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal price : ticketPrices) {
            sum = sum.add(price);
        }
        if (ticketPrices.size() > 9) {
            BigDecimal discount = sum.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
            sum = sum.subtract(discount);
        }
        return sum.setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Po (`BoxOffice.java`):**

```java
public final class BoxOffice {
    private static final int GROUP_SIZE = 10;
    private static final BigDecimal GROUP_DISCOUNT = new BigDecimal("0.10");

    public BigDecimal total(List<BigDecimal> ticketPrices) {
        BigDecimal tickets = BigDecimal.ZERO;
        for (BigDecimal price : ticketPrices) {
            tickets = tickets.add(price);
        }
        if (ticketPrices.size() >= GROUP_SIZE) {
            BigDecimal discount = tickets.multiply(GROUP_DISCOUNT).setScale(2, RoundingMode.HALF_UP);
            tickets = tickets.subtract(discount);
        }
        return tickets.setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Przed (`WebShop.java`):**

```java
public final class WebShop {
    private static final BigDecimal FEE = new BigDecimal("2.00");

    public BigDecimal total(List<BigDecimal> prices) {
        BigDecimal tickets = prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (prices.size() >= 10) {
            tickets = tickets.subtract(tickets.multiply(BigDecimal.TEN)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_EVEN));
        }
        BigDecimal fees = FEE.multiply(BigDecimal.valueOf(prices.size()));
        return tickets.add(fees).setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Po (`WebShop.java`):**

```java
public final class WebShop {
    private static final int GROUP_SIZE = 10;
    private static final BigDecimal GROUP_DISCOUNT = new BigDecimal("0.10");
    private static final BigDecimal FEE = new BigDecimal("2.00");

    public BigDecimal total(List<BigDecimal> ticketPrices) {
        BigDecimal tickets = BigDecimal.ZERO;
        for (BigDecimal price : ticketPrices) {
            tickets = tickets.add(price);
        }
        if (ticketPrices.size() >= GROUP_SIZE) {
            BigDecimal discount = tickets.multiply(GROUP_DISCOUNT).setScale(2, RoundingMode.HALF_EVEN);
            tickets = tickets.subtract(discount);
        }
        BigDecimal fees = FEE.multiply(BigDecimal.valueOf(ticketPrices.size()));
        return tickets.add(fees).setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m7/s04` - wszystko zielone, sklep nadal daje 228.13 w przypadku brzegowym.
**Co powiedzieć:** po ujednoliceniu obie wersje różnią się jedną linią. Różnica przestała być ukryta w formie zapisu i można o niej rozmawiać z biznesem.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m7/s04 0 1`

### Krok 2: decyzja - HALF_UP także w sklepie (zmiana kontraktu)

**Zmiany:**

1. W metodzie `WebShop.total` tryb zaokrąglenia rabatu zmienia się z `HALF_EVEN` na `HALF_UP`, czyli na taki sam jak w kasie. Poprawiamy go ręcznie, bo żadna refaktoryzacja nie zmienia zachowania.
2. To jedyna zmiana w kroku. Trafia do osobnego commita z opisem decyzji, bo w przypadku brzegowym zmienia kwotę dla klienta.

**Przed (`WebShop.java`):**

```java
public BigDecimal total(List<BigDecimal> ticketPrices) {
    BigDecimal tickets = BigDecimal.ZERO;
    for (BigDecimal price : ticketPrices) {
        tickets = tickets.add(price);
    }
    if (ticketPrices.size() >= GROUP_SIZE) {
        BigDecimal discount = tickets.multiply(GROUP_DISCOUNT).setScale(2, RoundingMode.HALF_EVEN);
        tickets = tickets.subtract(discount);
    }
    BigDecimal fees = FEE.multiply(BigDecimal.valueOf(ticketPrices.size()));
    return tickets.add(fees).setScale(2, RoundingMode.HALF_UP);
}
```

**Po (`WebShop.java`):**

```java
public BigDecimal total(List<BigDecimal> ticketPrices) {
    BigDecimal tickets = BigDecimal.ZERO;
    for (BigDecimal price : ticketPrices) {
        tickets = tickets.add(price);
    }
    if (ticketPrices.size() >= GROUP_SIZE) {
        BigDecimal discount = tickets.multiply(GROUP_DISCOUNT).setScale(2, RoundingMode.HALF_UP);
        tickets = tickets.subtract(discount);
    }
    BigDecimal fees = FEE.multiply(BigDecimal.valueOf(ticketPrices.size()));
    return tickets.add(fees).setScale(2, RoundingMode.HALF_UP);
}
```

(`BoxOffice` bez zmian)

**Uruchom:** test zielony: `step2DeliberatelyAlignsWebWithBoxOffice` oczekuje 228.12, zwykłe koszyki bez zmian.
**Co powiedzieć:** to NIE jest refaktoryzacja - klient sklepu w przypadku brzegowym zapłaci grosz mniej. Robimy to świadomie, osobno i z testem, który mówi to wprost.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m7/s04 1 2`

### Krok 3: wydzielenie reguły

**Zmiany:**

1. W `BoxOffice` pętlę sumującą i rabat wydzielamy do statycznej metody `ticketsTotal` (Extract Method, ⌥⌘M), a następnie przenosimy razem ze stałymi do nowej klasy `GroupDiscount` (Move, F6).
2. `BoxOffice.total` woła `GroupDiscount.ticketsTotal` i zaokrągla wynik.
3. W `WebShop.total` identyczny fragment zastępujemy tym samym wywołaniem. Robimy to ręcznie, bo IntelliJ po ekstrakcji proponuje zastąpienie duplikatów tylko w tej samej klasie.
4. Opłata online (`FEE`) zostaje w `WebShop`, bo nie należy do reguły rabatu.

**Przed (`BoxOffice.java`):**

```java
public final class BoxOffice {
    private static final int GROUP_SIZE = 10;
    private static final BigDecimal GROUP_DISCOUNT = new BigDecimal("0.10");

    public BigDecimal total(List<BigDecimal> ticketPrices) {
        BigDecimal tickets = BigDecimal.ZERO;
        for (BigDecimal price : ticketPrices) {
            tickets = tickets.add(price);
        }
        if (ticketPrices.size() >= GROUP_SIZE) {
            BigDecimal discount = tickets.multiply(GROUP_DISCOUNT).setScale(2, RoundingMode.HALF_UP);
            tickets = tickets.subtract(discount);
        }
        return tickets.setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Po (`BoxOffice.java`):**

```java
public final class BoxOffice {
    public BigDecimal total(List<BigDecimal> ticketPrices) {
        return GroupDiscount.ticketsTotal(ticketPrices).setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Przed (`WebShop.java`):**

```java
public final class WebShop {
    private static final int GROUP_SIZE = 10;
    private static final BigDecimal GROUP_DISCOUNT = new BigDecimal("0.10");
    private static final BigDecimal FEE = new BigDecimal("2.00");

    public BigDecimal total(List<BigDecimal> ticketPrices) {
        BigDecimal tickets = BigDecimal.ZERO;
        for (BigDecimal price : ticketPrices) {
            tickets = tickets.add(price);
        }
        if (ticketPrices.size() >= GROUP_SIZE) {
            BigDecimal discount = tickets.multiply(GROUP_DISCOUNT).setScale(2, RoundingMode.HALF_UP);
            tickets = tickets.subtract(discount);
        }
        BigDecimal fees = FEE.multiply(BigDecimal.valueOf(ticketPrices.size()));
        return tickets.add(fees).setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Po (`WebShop.java`):**

```java
public final class WebShop {
    private static final BigDecimal FEE = new BigDecimal("2.00");

    public BigDecimal total(List<BigDecimal> ticketPrices) {
        BigDecimal fees = FEE.multiply(BigDecimal.valueOf(ticketPrices.size()));
        return GroupDiscount.ticketsTotal(ticketPrices).add(fees).setScale(2, RoundingMode.HALF_UP);
    }
}
```

**Po (`GroupDiscount.java`, nowa klasa):**

```java
final class GroupDiscount {
    private static final int GROUP_SIZE = 10;
    private static final BigDecimal GROUP_DISCOUNT = new BigDecimal("0.10");

    private GroupDiscount() {
    }

    static BigDecimal ticketsTotal(List<BigDecimal> ticketPrices) {
        BigDecimal tickets = BigDecimal.ZERO;
        for (BigDecimal price : ticketPrices) {
            tickets = tickets.add(price);
        }
        if (ticketPrices.size() >= GROUP_SIZE) {
            BigDecimal discount = tickets.multiply(GROUP_DISCOUNT).setScale(2, RoundingMode.HALF_UP);
            tickets = tickets.subtract(discount);
        }
        return tickets;
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** wspólna reguła ma jednego właściciela, a różnica (opłata online) zostaje jawna w `WebShop`. Przełączaj po jednej ścieżce: najpierw kasa, test, potem sklep.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m7/s04 2 3`

### Rozwiązanie i uzasadnienie

`step3/GroupDiscount`: reguła 10+/-10%/HALF_UP w jednym miejscu. Sekwencja ze slajdu zachowana: scharakteryzuj obie wersje osobno, porównaj brzegi, ujednolić, zdecyduj o różnicy, wydziel, przełącz po jednej ścieżce.

### Pułapki

- Wydzielenie wspólnej metody z parametrem `RoundingMode mode` "żeby nic nie zmieniać" - flaga utrwala przypadkową różnicę.
- Sklejanie podobnego tekstu, który jest inną wiedzą (np. opłata online wygląda jak rabat, ale ma innego właściciela).
- Test tylko na "ładnych" kwotach (250.00) - różnica w zaokrągleniu przechodzi niezauważona.

### Pytanie do sali

Kto w Waszej firmie może zdecydować, że HALF_EVEN w sklepie był błędem, a nie wymaganiem?

## Scena s05. Break Method - repertuar dnia

**Temat ze slajdów:** 7.5. Podział długiej metody (Break Method)
**Pakiet:** `pl.training.workshop.m7.s05_breakmethod` · **Test:** `scripts/warsztat.sh test m7/s05`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `RepertoireBuilder.build` miesza kontrolę wejścia, porządkowanie seansów i renderowanie tekstu w jednej metodzie. Serią zwykłych Extract Method dzielimy ją na `validateAndCopy`, `order` i `render`.

**Zasada:** Break Method to seria małych ekstrakcji, po której metoda opisuje algorytm na jednym poziomie abstrakcji - kryterium to nazwane, spójne kroki, a nie liczba wierszy. Zaczynamy od fragmentu z najmniejszą liczbą wejść i jednym wynikiem, przenosimy go dosłownie, a nazwę nadajemy po teście. Method Object jest potrzebny dopiero wtedy, gdy lokalny stan blokuje ekstrakcje.

**Efekt:** `build` ma trzy linie, a typ i komunikat wyjątku oraz nienaruszona lista klienta zostają bez zmian. Etapy nadal dzielą model `Screening`, więc gdyby potrzebne były osobne modele danych, następnym ruchem byłby Split Phase.

### Co widzimy

`RepertoireBuilder.build` miesza trzy poziomy abstrakcji: kontrolę wejścia (null w liście), porządkowanie (odwołane seanse, sortowanie po godzinie i tytule) i renderowanie tekstu. Test obserwuje tekst albo wyjątek (typ i komunikat) oraz to, czy lista klienta pozostała nietknięta.

```java
List<Screening> active = new ArrayList<>();
for (Screening screening : copy) { if (!screening.cancelled()) { active.add(screening); } }
active.sort(Comparator.comparing(Screening::start).thenComparing(Screening::title));
StringBuilder text = new StringBuilder("REPERTUAR\n");
```

### Krok 1: Extract Method - fragment z jednym wejściem i jednym wynikiem

**Zmiany:**

1. Pierwszą pętlę z `RepertoireBuilder.build`, razem z deklaracją listy `copy`, wydzielamy do prywatnej metody `validateAndCopy(screenings)` (Extract Method, ⌥⌘M). Fragment ma jedno wejście i jeden wynik, więc to najbezpieczniejszy początek.
2. Kod pętli przenosimy dosłownie, razem z typem i komunikatem wyjątku dla `null`.
3. W `build` zostaje jedna linia, która przypisuje wynik do zmiennej `copy`.

**Przed (`RepertoireBuilder.java`):**

```java
public String build(List<Screening> screenings) {
    List<Screening> copy = new ArrayList<>();
    for (Screening screening : screenings) {
        if (screening == null) {
            throw new IllegalArgumentException("screening must not be null");
        }
        copy.add(screening);
    }
    List<Screening> active = new ArrayList<>();
    for (Screening screening : copy) {
        if (!screening.cancelled()) {
            active.add(screening);
        }
    }
    active.sort(Comparator.comparing(Screening::start).thenComparing(Screening::title));
    StringBuilder text = new StringBuilder("REPERTUAR\n");
    for (Screening screening : active) {
        text.append(screening.start()).append(' ').append(screening.title())
                .append(" (").append(screening.format()).append("), sala ")
                .append(screening.hall()).append('\n');
    }
    if (active.isEmpty()) {
        text.append("brak seansow\n");
    }
    return text.toString();
}
```

**Po (`RepertoireBuilder.java`):**

```java
public String build(List<Screening> screenings) {
    List<Screening> copy = validateAndCopy(screenings);
    List<Screening> active = new ArrayList<>();
    for (Screening screening : copy) {
        if (!screening.cancelled()) {
            active.add(screening);
        }
    }
    active.sort(Comparator.comparing(Screening::start).thenComparing(Screening::title));
    StringBuilder text = new StringBuilder("REPERTUAR\n");
    for (Screening screening : active) {
        text.append(screening.start()).append(' ').append(screening.title())
                .append(" (").append(screening.format()).append("), sala ")
                .append(screening.hall()).append('\n');
    }
    if (active.isEmpty()) {
        text.append("brak seansow\n");
    }
    return text.toString();
}

private List<Screening> validateAndCopy(List<Screening> screenings) {
    List<Screening> copy = new ArrayList<>();
    for (Screening screening : screenings) {
        if (screening == null) {
            throw new IllegalArgumentException("screening must not be null");
        }
        copy.add(screening);
    }
    return copy;
}
```

**Uruchom:** `scripts/warsztat.sh test m7/s05` - 12 testów zielonych, w tym wyjątek dla `null`.
**Co powiedzieć:** zaczynamy od fragmentu z najmniejszą liczbą zależności i przenosimy go dosłownie. Nad ostateczną nazwą zastanawiamy się dopiero po zielonym teście.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m7/s05 0 1`

### Krok 2: Extract Method - porządkowanie

**Zmiany:**

1. Filtrowanie odwołanych seansów i sortowanie wydzielamy z `build` do prywatnej metody `order(screenings)` (Extract Method, ⌥⌘M). To drugi etap: porządkowanie.
2. `order` buduje nową listę `active` i sortuje właśnie ją, więc lista przekazana przez klienta pozostaje nietknięta.
3. W `build` zostaje wywołanie `order(copy)` i budowanie tekstu.

**Przed (`RepertoireBuilder.java`):**

```java
public String build(List<Screening> screenings) {
    List<Screening> copy = validateAndCopy(screenings);
    List<Screening> active = new ArrayList<>();
    for (Screening screening : copy) {
        if (!screening.cancelled()) {
            active.add(screening);
        }
    }
    active.sort(Comparator.comparing(Screening::start).thenComparing(Screening::title));
    StringBuilder text = new StringBuilder("REPERTUAR\n");
    for (Screening screening : active) {
        text.append(screening.start()).append(' ').append(screening.title())
                .append(" (").append(screening.format()).append("), sala ")
                .append(screening.hall()).append('\n');
    }
    if (active.isEmpty()) {
        text.append("brak seansow\n");
    }
    return text.toString();
}
```

**Po (`RepertoireBuilder.java`):**

```java
public String build(List<Screening> screenings) {
    List<Screening> copy = validateAndCopy(screenings);
    List<Screening> active = order(copy);
    StringBuilder text = new StringBuilder("REPERTUAR\n");
    for (Screening screening : active) {
        text.append(screening.start()).append(' ').append(screening.title())
                .append(" (").append(screening.format()).append("), sala ")
                .append(screening.hall()).append('\n');
    }
    if (active.isEmpty()) {
        text.append("brak seansow\n");
    }
    return text.toString();
}

private List<Screening> order(List<Screening> screenings) {
    List<Screening> active = new ArrayList<>();
    for (Screening screening : screenings) {
        if (!screening.cancelled()) {
            active.add(screening);
        }
    }
    active.sort(Comparator.comparing(Screening::start).thenComparing(Screening::title));
    return active;
}
```

(metoda `validateAndCopy` bez zmian)

**Uruchom:** test zielony - "wejście bez zmian: true".
**Co powiedzieć:** sortujemy kopię. Gdyby ktoś "uprościł" to do `screenings.sort(...)`, lista klienta zostałaby przestawiona - test to wykryje.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m7/s05 1 2`

### Krok 3: Extract Method - renderowanie i Inline Variable

**Zmiany:**

1. Budowanie tekstu repertuaru wydzielamy z `build` do prywatnej metody `render(screenings)` (Extract Method, ⌥⌘M). To trzeci etap: renderowanie.
2. Zmienne w `build` dostają nazwy mówiące o stanie danych: `copy` staje się `validated`, a `active` staje się `ordered` (Rename, ⇧F6).
3. `build` ma teraz trzy linie i zwraca od razu wynik `render(ordered)`, bez zmiennej na tekst.

**Przed (`RepertoireBuilder.java`):**

```java
public String build(List<Screening> screenings) {
    List<Screening> copy = validateAndCopy(screenings);
    List<Screening> active = order(copy);
    StringBuilder text = new StringBuilder("REPERTUAR\n");
    for (Screening screening : active) {
        text.append(screening.start()).append(' ').append(screening.title())
                .append(" (").append(screening.format()).append("), sala ")
                .append(screening.hall()).append('\n');
    }
    if (active.isEmpty()) {
        text.append("brak seansow\n");
    }
    return text.toString();
}
```

**Po (`RepertoireBuilder.java`):**

```java
public String build(List<Screening> screenings) {
    List<Screening> validated = validateAndCopy(screenings);
    List<Screening> ordered = order(validated);
    return render(ordered);
}

private String render(List<Screening> screenings) {
    StringBuilder text = new StringBuilder("REPERTUAR\n");
    for (Screening screening : screenings) {
        text.append(screening.start()).append(' ').append(screening.title())
                .append(" (").append(screening.format()).append("), sala ")
                .append(screening.hall()).append('\n');
    }
    if (screenings.isEmpty()) {
        text.append("brak seansow\n");
    }
    return text.toString();
}
```

(metody `validateAndCopy` i `order` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** metoda opisuje algorytm na jednym poziomie abstrakcji. Dane łatwo przechodzą między krokami (lista, lista, tekst), więc Method Object ze sceny s02 byłby tu przerostem formy.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m7/s05 2 3`

### Rozwiązanie i uzasadnienie

`step3/RepertoireBuilder`: trzy etapy, każdy z jednym wejściem i jednym wyjściem. Gdyby etapy miały osobne modele danych (np. wiersz raportu zamiast `Screening`), następnym ruchem byłby Split Phase.

### Pułapki

- Ekstrakcja pętli z `return`/`break`/`continue` w środku bez sprawdzenia, dokąd skacze sterowanie.
- Zastąpienie `validateAndCopy` przez `List.copyOf(screenings)` - dla `null` rzuca NPE zamiast `IllegalArgumentException` (inny typ i komunikat wyjątku).
- Sortowanie listy wejściowej zamiast kopii (aliasowanie).

### Pytanie do sali

Kiedy `order` i `render` zasługują na osobne klasy, a kiedy wystarczą prywatne metody?

## Scena s06. Introduce Parameter Object - termin seansu

**Temat ze slajdów:** 7.6. Obiekt parametrów (Introduce Parameter Object)
**Pakiet:** `pl.training.workshop.m7.s06_parameterobject` · **Test:** `scripts/warsztat.sh test m7/s06`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Dwie metody `ScreeningPlanner` przyjmują tę samą czwórkę parametrów, która w domenie znaczy "termin seansu w sali". Nazywamy ją rekordem `ScreeningSlot`, zostawiamy stare sygnatury na czas migracji, przenosimy do rekordu opis, a na końcu walidację.

**Zasada:** Introduce Parameter Object zamienia grupę parametrów, które zawsze chodzą razem (data clump), w typ nazywający jedno pojęcie z domeny - typ ogranicza pomyłki kolejności i przyciąga zachowanie. To nie jest worek `Parameters` na długą listę argumentów. Walidacja w konstruktorze rekordu przesuwa moment błędu, więc jest osobnym krokiem.

**Efekt:** `ScreeningSlot` jest poprawny z definicji, a walidacja jest w jednym miejscu. Zachowanie świadomie się zmienia: zła sala rzuca wyjątek już przy tworzeniu rekordu, więc `describe` dla sali 12 przestaje zwracać tekst, a stare sygnatury trzeba jeszcze usunąć po migracji klientów.

### Co widzimy

`ScreeningPlanner` ma dwie metody z tą samą czwórką parametrów: `screeningId, date, hall, format`. To pojęcie "termin seansu w sali", którego nikt nie nazwał. Walidacja sali i formatu siedzi tylko w `ticketPrice`, a `describe` przyjmuje wszystko.

```java
public String describe(String screeningId, LocalDate date, int hall, String format)
public BigDecimal ticketPrice(String screeningId, LocalDate date, int hall, String format)
```

### Krok 1: Introduce Parameter Object (stan przejściowy, bez walidacji)

**Zmiany:**

1. Powstaje rekord `ScreeningSlot` z czterema danymi, które zawsze podróżują razem: `screeningId`, `date`, `hall`, `format`. Na razie niczego nie sprawdza.
2. `ScreeningPlanner` dostaje nowe metody `describe(ScreeningSlot)` i `ticketPrice(ScreeningSlot)` z dotychczasowym kodem (Introduce Parameter Object z opcją pozostawienia starej metody jako delegata).
3. Stare sygnatury z czterema parametrami oznaczamy jako przestarzałe (`@Deprecated`). Tylko składają `ScreeningSlot` i delegują, więc klienci mogą migrować po jednym.
4. Walidacja sali i formatu zostaje w `ticketPrice`, dlatego zachowanie się nie zmienia.

**Przed (`ScreeningPlanner.java`):**

```java
public final class ScreeningPlanner {
    public String describe(String screeningId, LocalDate date, int hall, String format) {
        return screeningId + " " + date + " sala " + hall + " (" + format + ")";
    }

    public BigDecimal ticketPrice(String screeningId, LocalDate date, int hall, String format) {
        if (hall < 1 || hall > 8) {
            throw new IllegalArgumentException("nie ma sali " + hall + " (" + screeningId + ")");
        }
        return switch (format) {
            case "2D" -> new BigDecimal("25.00");
            case "3D" -> new BigDecimal("32.00");
            case "IMAX" -> new BigDecimal("40.00");
            default -> throw new IllegalArgumentException(
                    "nieznany format " + format + " (" + screeningId + ")");
        };
    }
}
```

**Po (`ScreeningSlot.java`, nowy rekord):**

```java
public record ScreeningSlot(String screeningId, LocalDate date, int hall, String format) {
}
```

**Po (`ScreeningPlanner.java`):**

```java
public final class ScreeningPlanner {
    /** @deprecated użyj {@link #describe(ScreeningSlot)} */
    @Deprecated
    public String describe(String screeningId, LocalDate date, int hall, String format) {
        return describe(new ScreeningSlot(screeningId, date, hall, format));
    }

    /** @deprecated użyj {@link #ticketPrice(ScreeningSlot)} */
    @Deprecated
    public BigDecimal ticketPrice(String screeningId, LocalDate date, int hall, String format) {
        return ticketPrice(new ScreeningSlot(screeningId, date, hall, format));
    }

    public String describe(ScreeningSlot slot) {
        return slot.screeningId() + " " + slot.date() + " sala " + slot.hall()
                + " (" + slot.format() + ")";
    }

    public BigDecimal ticketPrice(ScreeningSlot slot) {
        if (slot.hall() < 1 || slot.hall() > 8) {
            throw new IllegalArgumentException(
                    "nie ma sali " + slot.hall() + " (" + slot.screeningId() + ")");
        }
        return switch (slot.format()) {
            case "2D" -> new BigDecimal("25.00");
            case "3D" -> new BigDecimal("32.00");
            case "IMAX" -> new BigDecimal("40.00");
            default -> throw new IllegalArgumentException(
                    "nieznany format " + slot.format() + " (" + slot.screeningId() + ")");
        };
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m7/s06` - nowe API i stare sygnatury dają te same wyniki.
**Co powiedzieć:** rekord bez walidacji to celowy stan przejściowy - kontrole zostają tam, gdzie były. Stare sygnatury pozwalają migrować wywołania po jednym.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m7/s06 0 1`

### Krok 2: Move Method - typ przyciąga zachowanie

**Zmiany:**

1. Składanie opisu terminu przenosimy z `ScreeningPlanner.describe(ScreeningSlot)` do nowej metody `ScreeningSlot.label()` (Move Instance Method, F6). Metoda czyta teraz własne dane zamiast danych parametru `slot`.
2. `describe(ScreeningSlot)` w plannerze tylko deleguje do `slot.label()`, więc jego klienci nie widzą różnicy.

**Przed (`ScreeningPlanner.java`):**

```java
public String describe(ScreeningSlot slot) {
    return slot.screeningId() + " " + slot.date() + " sala " + slot.hall()
            + " (" + slot.format() + ")";
}
```

**Przed (`ScreeningSlot.java`):**

```java
public record ScreeningSlot(String screeningId, LocalDate date, int hall, String format) {
}
```

**Po (`ScreeningSlot.java`):**

```java
public record ScreeningSlot(String screeningId, LocalDate date, int hall, String format) {
    public String label() {
        return screeningId + " " + date + " sala " + hall + " (" + format + ")";
    }
}
```

**Po (`ScreeningPlanner.java`):**

```java
public String describe(ScreeningSlot slot) {
    return slot.label();
}
```

(przestarzałe sygnatury i `ticketPrice` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** po nazwaniu pojęcia pojawia się miejsce na zachowanie, które do niego należy.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m7/s06 1 2`

### Krok 3: walidacja w konstruktorze rekordu (zmiana kontraktu)

**Zmiany:**

1. Sprawdzanie numeru sali i formatu przenosimy z `ScreeningPlanner.ticketPrice` do kompaktowego konstruktora rekordu `ScreeningSlot`. Niepoprawny termin w ogóle nie powstanie, a komunikaty wyjątków zostają takie same.
2. Dozwolone formaty trafiają do statycznego zbioru `FORMATS` w `ScreeningSlot`.
3. Z `ticketPrice` znika kontrola sali i gałąź `default` z wyjątkiem. Ostatnia gałąź `switch` obsługuje teraz IMAX, bo inny format nie przejdzie przez konstruktor.
4. Wyjątek pojawia się wcześniej i także dla `describe`, więc to zmiana kontraktu, a nie refaktoryzacja.

**Przed (`ScreeningSlot.java`):**

```java
public record ScreeningSlot(String screeningId, LocalDate date, int hall, String format) {
    public String label() {
        return screeningId + " " + date + " sala " + hall + " (" + format + ")";
    }
}
```

**Po (`ScreeningSlot.java`):**

```java
public record ScreeningSlot(String screeningId, LocalDate date, int hall, String format) {
    private static final Set<String> FORMATS = Set.of("2D", "3D", "IMAX");

    public ScreeningSlot {
        if (hall < 1 || hall > 8) {
            throw new IllegalArgumentException("nie ma sali " + hall + " (" + screeningId + ")");
        }
        if (!FORMATS.contains(format)) {
            throw new IllegalArgumentException("nieznany format " + format + " (" + screeningId + ")");
        }
    }

    public String label() {
        return screeningId + " " + date + " sala " + hall + " (" + format + ")";
    }
}
```

**Przed (`ScreeningPlanner.java`):**

```java
public BigDecimal ticketPrice(ScreeningSlot slot) {
    if (slot.hall() < 1 || slot.hall() > 8) {
        throw new IllegalArgumentException(
                "nie ma sali " + slot.hall() + " (" + slot.screeningId() + ")");
    }
    return switch (slot.format()) {
        case "2D" -> new BigDecimal("25.00");
        case "3D" -> new BigDecimal("32.00");
        case "IMAX" -> new BigDecimal("40.00");
        default -> throw new IllegalArgumentException(
                "nieznany format " + slot.format() + " (" + slot.screeningId() + ")");
    };
}
```

**Po (`ScreeningPlanner.java`):**

```java
public BigDecimal ticketPrice(ScreeningSlot slot) {
    return switch (slot.format()) {
        case "2D" -> new BigDecimal("25.00");
        case "3D" -> new BigDecimal("32.00");
        default -> new BigDecimal("40.00");
    };
}
```

(przestarzałe sygnatury i `describe` bez zmian)

**Uruchom:** test zielony. `S06ValidationMomentTest` pokazuje różnicę: do kroku 2 `describe` dla sali 12 zwraca tekst, a `ticketPrice` rzuca. W kroku 3 wyjątek leci już przy `new ScreeningSlot(...)`.
**Co powiedzieć:** komunikat jest ten sam, ale wyjątek pojawia się w innym momencie. Klient, który logował opis przed wyceną, przestanie dostawać log. To zmiana kontraktu, dlatego robimy ją w osobnym kroku i osobnym commicie.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m7/s06 2 3`

### Rozwiązanie i uzasadnienie

`step3/ScreeningSlot` jest poprawny z definicji, planner nie musi niczego sprawdzać. Stare sygnatury zostają do końca migracji klientów, potem Safe Delete (⌘⌦).

### Pułapki

- Walidacja w rekordzie w tym samym kroku co wprowadzenie rekordu - nie wiadomo, który ruch zmienił zachowanie.
- Worek `Parameters` z flagami zamiast pojęcia z domeny.
- Rekord jest tylko płytko niemutowalny: komponent `List` bez kopii defensywnej. `List.copyOf` zmienia semantykę aliasowania i odrzuca `null`.
- Komponenty publicznego rekordu to API - zmiana nazwy komponentu łamie klientów i serializację.

### Pytanie do sali

Czy `date` naprawdę należy do tego pojęcia, skoro `ticketPrice` jej nie używa?

## Scena s07. Remove Arrowhead Antipattern - bramka rezerwacji

**Temat ze slajdów:** 7.7. Spłaszczenie „strzałki” (Remove Arrowhead Antipattern)
**Pakiet:** `pl.training.workshop.m7.s07_arrowhead` · **Test:** `scripts/warsztat.sh test m7/s07`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `BookingGate.book` ma pięć poziomów zagnieżdżenia, a główna ścieżka rezerwacji siedzi na dnie, pod którym jeszcze zapisuje się audyt. Najpierw wydzielamy decyzję do `decide`, żeby audyt został w jednym miejscu, a potem spłaszczamy warunki poziom po poziomie.

**Zasada:** Remove Arrowhead zamienia zagnieżdżone `if`/`else` na guard clauses, czyli wczesne wyjścia dla przypadków kończących przetwarzanie. Jest bezpieczne tylko przy zachowanym priorytecie warunków i wtedy, gdy wczesny `return` nie omija efektu na końcu metody, takiego jak log, zmiana stanu czy zwolnienie zasobu.

**Efekt:** `decide` to czysta funkcja z pięcioma guard clauses bez zmiennej `result`, a audyt nadal zapisuje się dla każdej ścieżki. Trzeba pilnować poprawnego zaprzeczenia warunków: `<=` odwraca się na `>`, a nie na `>=`.

### Co widzimy

`BookingGate.book` ma pięć poziomów zagnieżdżenia, a główna ścieżka (`BOOKED`) siedzi na samym dnie. Wynik zbiera zmienna `result`. Na końcu metoda zapisuje wpis do audytu - **dla każdej ścieżki**.

```java
if (attempt.screeningFound()) {
    if (attempt.salesOpen()) {
        if (!attempt.customerBlocked()) {
            if (attempt.requestedSeats() > 0) {
                if (attempt.requestedSeats() <= attempt.freeSeats()) {
...
audit.add(attempt.email() + " -> " + result);
return result;
```

Test to macierz gałęzi z kombinacjami sprawdzającymi priorytet (np. brak seansu i jednocześnie zamknięta sprzedaż) plus zawartość audytu.

### Krok 1: Extract Method - oddziel decyzję od efektu

**Zmiany:**

1. Cały blok zagnieżdżonych warunków z `BookingGate.book`, razem z deklaracją zmiennej `result`, wydzielamy do prywatnej metody `decide(attempt)` (Extract Method, ⌥⌘M). Metoda tylko wylicza decyzję i nie ma efektów ubocznych.
2. W `book` zostaje wywołanie `decide`, jeden wpis do audytu i zwrócenie wyniku. Wczesny `return` w `decide` nie będzie mógł ominąć audytu.
3. Samych warunków w tym kroku nie ruszamy.

**Przed (`BookingGate.java`):**

```java
public String book(BookingAttempt attempt) {
    String result;
    if (attempt.screeningFound()) {
        if (attempt.salesOpen()) {
            if (!attempt.customerBlocked()) {
                if (attempt.requestedSeats() > 0) {
                    if (attempt.requestedSeats() <= attempt.freeSeats()) {
                        result = "BOOKED";
                    } else {
                        result = "SOLD_OUT";
                    }
                } else {
                    result = "NO_SEATS_REQUESTED";
                }
            } else {
                result = "CUSTOMER_BLOCKED";
            }
        } else {
            result = "SALES_CLOSED";
        }
    } else {
        result = "NO_SCREENING";
    }
    audit.add(attempt.email() + " -> " + result);
    return result;
}
```

**Po (`BookingGate.java`):**

```java
public String book(BookingAttempt attempt) {
    String result = decide(attempt);
    audit.add(attempt.email() + " -> " + result);
    return result;
}

private String decide(BookingAttempt attempt) {
    String result;
    if (attempt.screeningFound()) {
        if (attempt.salesOpen()) {
            if (!attempt.customerBlocked()) {
                if (attempt.requestedSeats() > 0) {
                    if (attempt.requestedSeats() <= attempt.freeSeats()) {
                        result = "BOOKED";
                    } else {
                        result = "SOLD_OUT";
                    }
                } else {
                    result = "NO_SEATS_REQUESTED";
                }
            } else {
                result = "CUSTOMER_BLOCKED";
            }
        } else {
            result = "SALES_CLOSED";
        }
    } else {
        result = "NO_SCREENING";
    }
    return result;
}
```

**Uruchom:** `scripts/warsztat.sh test m7/s07` - 28 testów zielonych.
**Co powiedzieć:** najpierw chronimy efekt uboczny. Gdybyśmy wstawili guard clauses od razu w `book`, każde wczesne `return` ominęłoby audyt - test pokazałby puste listy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m7/s07 0 1`

### Krok 2: odwróć najbardziej zewnętrzny warunek

**Zmiany:**

1. W `decide` odwracamy najbardziej zewnętrzny warunek: `if (attempt.screeningFound())` staje się `if (!attempt.screeningFound())` (Invert 'if' condition, ⌥⏎).
2. Gałąź dla braku seansu zwraca od razu `"NO_SCREENING"` zamiast przypisywać wynik do zmiennej. To pierwsza guard clause, czyli wczesne wyjście dla przypadku kończącego przetwarzanie.
3. Po wczesnym wyjściu `else` jest zbędne, więc pozostałe warunki przesuwają się o jeden poziom w lewo. Ich kolejność się nie zmienia.

**Przed (`BookingGate.java`):**

```java
private String decide(BookingAttempt attempt) {
    String result;
    if (attempt.screeningFound()) {
        if (attempt.salesOpen()) {
            if (!attempt.customerBlocked()) {
                if (attempt.requestedSeats() > 0) {
                    if (attempt.requestedSeats() <= attempt.freeSeats()) {
                        result = "BOOKED";
                    } else {
                        result = "SOLD_OUT";
                    }
                } else {
                    result = "NO_SEATS_REQUESTED";
                }
            } else {
                result = "CUSTOMER_BLOCKED";
            }
        } else {
            result = "SALES_CLOSED";
        }
    } else {
        result = "NO_SCREENING";
    }
    return result;
}
```

**Po (`BookingGate.java`):**

```java
private String decide(BookingAttempt attempt) {
    if (!attempt.screeningFound()) {
        return "NO_SCREENING";
    }
    String result;
    if (attempt.salesOpen()) {
        if (!attempt.customerBlocked()) {
            if (attempt.requestedSeats() > 0) {
                if (attempt.requestedSeats() <= attempt.freeSeats()) {
                    result = "BOOKED";
                } else {
                    result = "SOLD_OUT";
                }
            } else {
                result = "NO_SEATS_REQUESTED";
            }
        } else {
            result = "CUSTOMER_BLOCKED";
        }
    } else {
        result = "SALES_CLOSED";
    }
    return result;
}
```

(metoda `book` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** odwracamy jeden poziom naraz i po każdym uruchamiamy test. Kolejność warunków się nie zmienia - to ona definiuje priorytet błędów.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m7/s07 1 2`

### Krok 3: spłaszcz pozostałe poziomy

**Zmiany:**

1. Ten sam ruch powtarzamy dla czterech kolejnych poziomów: zamknięta sprzedaż, zablokowany klient, brak żądanych miejsc, za mało wolnych miejsc. Każdy kończy się własnym `return`.
2. Warunki zapisujemy jako dokładne zaprzeczenia: `> 0` staje się `<= 0`, a `<=` przy wolnych miejscach staje się `>`.
3. Zmienna `result` nie jest już potrzebna i znika, a główna ścieżka to ostatnia linia metody: `return "BOOKED"`.

**Przed (`BookingGate.java`):**

```java
private String decide(BookingAttempt attempt) {
    if (!attempt.screeningFound()) {
        return "NO_SCREENING";
    }
    String result;
    if (attempt.salesOpen()) {
        if (!attempt.customerBlocked()) {
            if (attempt.requestedSeats() > 0) {
                if (attempt.requestedSeats() <= attempt.freeSeats()) {
                    result = "BOOKED";
                } else {
                    result = "SOLD_OUT";
                }
            } else {
                result = "NO_SEATS_REQUESTED";
            }
        } else {
            result = "CUSTOMER_BLOCKED";
        }
    } else {
        result = "SALES_CLOSED";
    }
    return result;
}
```

**Po (`BookingGate.java`):**

```java
private String decide(BookingAttempt attempt) {
    if (!attempt.screeningFound()) {
        return "NO_SCREENING";
    }
    if (!attempt.salesOpen()) {
        return "SALES_CLOSED";
    }
    if (attempt.customerBlocked()) {
        return "CUSTOMER_BLOCKED";
    }
    if (attempt.requestedSeats() <= 0) {
        return "NO_SEATS_REQUESTED";
    }
    if (attempt.requestedSeats() > attempt.freeSeats()) {
        return "SOLD_OUT";
    }
    return "BOOKED";
}
```

(metoda `book` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** zaprzeczenie `requestedSeats() <= freeSeats()` to `>`, nie `>=` - przypadek "dokładnie tyle wolnych" w teście tego pilnuje.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m7/s07 2 3`

### Rozwiązanie i uzasadnienie

`step3/BookingGate`: czysta funkcja decyzji z guard clauses i jedno miejsce efektu ubocznego. Priorytet warunków identyczny jak w start.

### Pułapki

- Guard clause w metodzie z efektem na końcu (audyt, log, zwolnienie zasobu) - wczesny `return` go omija. Zasoby: try-with-resources albo `finally`.
- Przestawienie warunków "od najczęstszego" - zmienia priorytet błędów.
- Błędne zaprzeczenie przy odwracaniu (`<=` na `>=`).

### Pytanie do sali

Gdyby `customerBlocked()` robił zapytanie do bazy, czy wolno przenieść go na początek?

## Scena s08. Introduce Design by Contract Checks - pula miejsc

**Temat ze slajdów:** 7.8. Kontrole kontraktu (Introduce Design by Contract Checks)
**Pakiet:** `pl.training.workshop.m7.s08_designbycontract` · **Test:** `scripts/warsztat.sh test m7/s08`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `SeatPool` przyjmuje każde wywołanie, więc `reserve(-2)` po cichu dodaje miejsca, a nadmiarowe `release` daje więcej wolnych miejsc, niż ma sala. Dodajemy jawne warunki wstępne przez `Contracts.require`, a potem warunki końcowe i niezmiennik.

**Zasada:** Design by Contract rozróżnia warunek wstępny (obowiązek klienta), warunek końcowy (gwarancję operacji) i niezmiennik (właściwość prawdziwą między operacjami). Kontrole piszemy jawnie, a nie przez `assert`, który działa tylko z `-ea`, i stawiamy je przed pierwszą mutacją. Odpowiedź `false` przy braku miejsc to poprawny wynik, a nie naruszenie kontraktu.

**Efekt:** Zachowanie świadomie się zmienia dla niepoprawnych wejść: zamiast psuć stan, `SeatPool` rzuca wyjątek i zostaje nietknięty, więc krok 1 nie jest refaktoryzacją. Dla poprawnych wywołań nic się nie zmienia, a warunki końcowe i niezmiennik chronią przyszłe zmiany.

### Co widzimy

`SeatPool` pilnuje liczby wolnych miejsc seansu. Nie ma żadnych kontraktów: `reserve(-2)` po cichu dodaje dwa miejsca, a `release(15)` po rezerwacji 10 daje 105 wolnych w sali na 100. Test `startSilentlyCorruptsStateForInvalidInput` dokumentuje te niemożliwe stany.

```java
public boolean reserve(int seats) {
    if (seats > remaining) {
        return false;
    }
    remaining = remaining - seats;
    return true;
}
```

Uwaga: `false` przy braku miejsc to **poprawna, udokumentowana odpowiedź**, nie naruszenie kontraktu.

### Krok 1: warunki wstępne (to nie jest refaktoryzacja)

**Zmiany:**

1. Powstaje klasa `Contracts` z dwiema metodami statycznymi: `require` sprawdza obowiązek klienta i rzuca `IllegalArgumentException`, a `ensure` sprawdza gwarancję operacji i rzuca `IllegalStateException`. W tym kroku używamy tylko `require`.
2. Konstruktor `SeatPool` wymaga dodatniej pojemności, a `reserve` i `release` wymagają dodatniej liczby miejsc.
3. `release` dodatkowo nie pozwala zwolnić więcej miejsc, niż zarezerwowano.
4. Wszystkie kontrole stoją przed pierwszą zmianą stanu, więc odrzucone wywołanie zostawia obiekt nietknięty. Odpowiedź `false` przy braku miejsc zostaje bez zmian.

**Przed (`SeatPool.java`):**

```java
public SeatPool(int capacity) {
    this.capacity = capacity;
    this.remaining = capacity;
}

/** Zwraca false, gdy wolnych miejsc jest za mało - to poprawna, udokumentowana odpowiedź. */
public boolean reserve(int seats) {
    if (seats > remaining) {
        return false;
    }
    remaining = remaining - seats;
    return true;
}

public void release(int seats) {
    remaining = remaining + seats;
}
```

**Po (`Contracts.java`, nowa klasa):**

```java
final class Contracts {
    private Contracts() {
    }

    static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    static void ensure(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
```

**Po (`SeatPool.java`):**

```java
public SeatPool(int capacity) {
    Contracts.require(capacity > 0, "capacity must be positive");
    this.capacity = capacity;
    this.remaining = capacity;
}

public boolean reserve(int seats) {
    Contracts.require(seats > 0, "seats must be positive");
    if (seats > remaining) {
        return false;
    }
    remaining = remaining - seats;
    return true;
}

public void release(int seats) {
    Contracts.require(seats > 0, "seats must be positive");
    Contracts.require(seats <= capacity - remaining, "cannot release more seats than reserved");
    remaining = remaining + seats;
}
```

**Uruchom:** `scripts/warsztat.sh test m7/s08` - poprawne użycia bez zmian, niepoprawne rzucają wyjątek i nie zmieniają stanu ("zostalo 100", "zostalo 90").
**Co powiedzieć:** dla niepoprawnych wejść zachowanie się zmieniło - dlatego test ma dla nich osobne oczekiwania. Nie zamieniamy `false` na wyjątek: to zmieniłoby kontrakt także dla poprawnych klientów.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m7/s08 0 1`

### Krok 2: warunki końcowe i niezmiennik

**Zmiany:**

1. Powstaje prywatna metoda `checkInvariant(candidate)`, która pilnuje niezmiennika: liczba wolnych miejsc mieści się między 0 a pojemnością sali.
2. W `reserve` i `release` zapamiętujemy poprzednią wartość w `previous`, a nową liczymy w `next`. Niezmiennik sprawdzamy dla `next`, zanim przypiszemy ją do pola, więc naruszenie nie zepsuje stanu.
3. Po przypisaniu `Contracts.ensure` potwierdza warunek końcowy, czyli zmianę dokładnie o `seats` miejsc.
4. Konstruktor także kończy się sprawdzeniem niezmiennika. Wszystkie te zmiany robimy ręcznie.

**Przed (`SeatPool.java`):**

```java
public SeatPool(int capacity) {
    Contracts.require(capacity > 0, "capacity must be positive");
    this.capacity = capacity;
    this.remaining = capacity;
}

public boolean reserve(int seats) {
    Contracts.require(seats > 0, "seats must be positive");
    if (seats > remaining) {
        return false;
    }
    remaining = remaining - seats;
    return true;
}

public void release(int seats) {
    Contracts.require(seats > 0, "seats must be positive");
    Contracts.require(seats <= capacity - remaining, "cannot release more seats than reserved");
    remaining = remaining + seats;
}
```

**Po (`SeatPool.java`):**

```java
public SeatPool(int capacity) {
    Contracts.require(capacity > 0, "capacity must be positive");
    this.capacity = capacity;
    this.remaining = capacity;
    checkInvariant(remaining);
}

public boolean reserve(int seats) {
    Contracts.require(seats > 0, "seats must be positive");
    if (seats > remaining) {
        return false;
    }
    int previous = remaining;
    int next = previous - seats;
    checkInvariant(next);
    remaining = next;
    Contracts.ensure(remaining == previous - seats, "reserve must reduce remaining by seats");
    return true;
}

public void release(int seats) {
    Contracts.require(seats > 0, "seats must be positive");
    Contracts.require(seats <= capacity - remaining, "cannot release more seats than reserved");
    int previous = remaining;
    int next = previous + seats;
    checkInvariant(next);
    remaining = next;
    Contracts.ensure(remaining == previous + seats, "release must increase remaining by seats");
}

private void checkInvariant(int candidate) {
    Contracts.ensure(candidate >= 0 && candidate <= capacity,
            "remaining must stay within 0.." + capacity);
}
```

(klasa `Contracts` i odczyty `remaining` oraz `capacity` bez zmian)

**Uruchom:** test zielony - dla poprawnych wejść nic się nie zmienia.
**Co powiedzieć:** przy obecnym kodzie te kontrole nie mogą się nie udać. Chronią przyszłe zmiany: ktoś dopisze rabat "2 za 1" i niezmiennik złapie błąd, zanim stan się zepsuje.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m7/s08 1 2`

### Rozwiązanie i uzasadnienie

`step2/SeatPool`: `require` przed mutacją, niezmiennik sprawdzany dla kandydata przed przypisaniem, `ensure` po operacji. Jawne kontrole zamiast `assert`.

### Pułapki

- `assert seats > 0` - domyślnie wyłączony (bez `-ea` nic nie sprawdza), a Maven Surefire włącza go w testach. Test zielony, produkcja bez ochrony.
- Kontrola po mutacji - wyjątek leci, ale stan już jest zepsuty.
- Zamiana historycznego `IllegalArgumentException` na własny wyjątek "przy okazji" - klienci mogą go łapać.
- Podklasa wzmacniająca warunek wstępny (np. "maks. 6 miejsc naraz") łamie LSP.

### Pytanie do sali

Czy "nie więcej miejsc, niż zostało" to warunek wstępny, czy zwykła odpowiedź `false`? Kto o tym decyduje?

## Scena s09. Remove Double Negative - wstęp do strefy VIP

**Temat ze slajdów:** 7.9. Usunięcie podwójnego zaprzeczenia (Remove Double Negative)
**Pakiet:** `pl.training.workshop.m7.s09_doublenegative` · **Test:** `scripts/warsztat.sh test m7/s09`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `LoungeAccess` sprawdza `!customer.notVip()` i `!voucher.isNotExpired(today)`, więc każdy warunek trzeba odwracać w głowie. Dodajemy pozytywne predykaty delegujące, migrujemy użycia po jednym i na końcu odwracamy delegację, zmieniając komponent rekordu na `vip`.

**Zasada:** Remove Double Negative zastępuje negatywną nazwę pozytywną, która musi być dokładnym logicznym dopełnieniem starej, także na granicy i dla `null`. Bezpieczna sekwencja to predykat pozytywny delegujący, migracja po jednym użyciu i odwrócenie delegacji. Negatywna nazwa w bazie, JSON-ie czy konfiguracji wymaga osobnej migracji granicy.

**Efekt:** Warunki czytają się wprost: `customer.vip()` i `voucher.isExpired(today)`. Kosztem jest zmiana komponentu rekordu `Customer` - każdy, kto go tworzy, musi odwrócić wartość, co widać w adapterze testu.

### Co widzimy

`LoungeAccess` decyduje, czy klient wejdzie do strefy VIP. `Customer` ma komponent `notVip`, a `Voucher` predykat `isNotExpired`. Każdy warunek trzeba odwracać w głowie.

```java
if (!customer.notVip()) {
    return true;
}
...
if (!voucher.isNotExpired(today)) {
    return false;
}
```

### Krok 1: pozytywne predykaty delegujące

**Zmiany:**

1. Rekord `Customer` dostaje metodę `vip()`, która zwraca `!notVip`. Pozytywna nazwa jest dokładnym dopełnieniem starej.
2. `Voucher` dostaje metodę `isExpired(today)`, która zwraca zaprzeczenie `isNotExpired(today)`.
3. `LoungeAccess` nadal używa starych nazw. Na razie tylko dodajemy nowe predykaty, które delegują do starych.

**Przed (`Customer.java`):**

```java
public record Customer(String email, boolean notVip) {
}
```

**Po (`Customer.java`):**

```java
public record Customer(String email, boolean notVip) {
    public boolean vip() {
        return !notVip;
    }
}
```

**Przed (`Voucher.java`):**

```java
public record Voucher(String code, LocalDate validUntil) {
    public boolean isNotExpired(LocalDate today) {
        return !today.isAfter(validUntil);
    }
}
```

**Po (`Voucher.java`):**

```java
public record Voucher(String code, LocalDate validUntil) {
    public boolean isNotExpired(LocalDate today) {
        return !today.isAfter(validUntil);
    }

    public boolean isExpired(LocalDate today) {
        return !isNotExpired(today);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m7/s09` - 20 testów zielonych.
**Co powiedzieć:** pozytywna nazwa musi być dokładnym dopełnieniem starej. Voucher jest ważny do podanego dnia włącznie i test ma osobny przypadek dla tej granicy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m7/s09 0 1`

### Krok 2: migracja użyć po jednym

**Zmiany:**

1. W `LoungeAccess.canEnter` warunek `!customer.notVip()` zamieniamy na `customer.vip()`.
2. W tej samej metodzie `!voucher.isNotExpired(today)` zamieniamy na `voucher.isExpired(today)`.
3. W `LoungeAccess.badge` robimy taką samą zamianę dla klienta VIP. Każde użycie zmieniamy osobno i po każdym uruchamiamy test.

**Przed (`LoungeAccess.java`):**

```java
public final class LoungeAccess {
    public boolean canEnter(Customer customer, Voucher voucher, LocalDate today) {
        if (!customer.notVip()) {
            return true;
        }
        if (voucher == null) {
            return false;
        }
        if (!voucher.isNotExpired(today)) {
            return false;
        }
        return true;
    }

    public String badge(Customer customer) {
        return !customer.notVip() ? "VIP" : "STANDARD";
    }
}
```

**Po (`LoungeAccess.java`):**

```java
public final class LoungeAccess {
    public boolean canEnter(Customer customer, Voucher voucher, LocalDate today) {
        if (customer.vip()) {
            return true;
        }
        if (voucher == null) {
            return false;
        }
        if (voucher.isExpired(today)) {
            return false;
        }
        return true;
    }

    public String badge(Customer customer) {
        return customer.vip() ? "VIP" : "STANDARD";
    }
}
```

(`Customer` i `Voucher` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** to mechaniczna zamiana `!negatyw()` na `pozytyw()`, więc nie wymyślamy logiki od nowa.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m7/s09 1 2`

### Krok 3: odwrócenie delegacji

**Zmiany:**

1. W `Voucher` regułę z `isNotExpired` wstawiamy do `isExpired` (Inline Method, ⌥⌘N) i skracamy podwójne zaprzeczenie. Metoda `isNotExpired` znika, bo nikt jej już nie używa.
2. W `Customer` komponent rekordu `notVip` zmieniamy na `vip`, a ręcznie dopisana metoda `vip()` znika, bo rekord sam tworzy taki akcesor.
3. Wszyscy, którzy tworzą `Customer`, muszą odwrócić przekazywaną wartość. Robimy to ręcznie, bo Rename (⇧F6) zmienia tylko nazwę, a nie znaczenie.
4. `LoungeAccess` nie wymaga zmian, bo już w kroku 2 przeszedł na pozytywne nazwy.

**Przed (`Voucher.java`):**

```java
public record Voucher(String code, LocalDate validUntil) {
    public boolean isNotExpired(LocalDate today) {
        return !today.isAfter(validUntil);
    }

    public boolean isExpired(LocalDate today) {
        return !isNotExpired(today);
    }
}
```

**Po (`Voucher.java`):**

```java
public record Voucher(String code, LocalDate validUntil) {
    public boolean isExpired(LocalDate today) {
        return today.isAfter(validUntil);
    }
}
```

**Przed (`Customer.java`):**

```java
public record Customer(String email, boolean notVip) {
    public boolean vip() {
        return !notVip;
    }
}
```

**Po (`Customer.java`):**

```java
public record Customer(String email, boolean vip) {
}
```

**Uruchom:** test zielony. Zwróć uwagę na adapter w teście: dla `step3` tworzy `new Customer(email, !notVip)`.
**Co powiedzieć:** to jest migracja granicy. Gdyby rekord trafiał do JSON-a albo bazy, pole `notVip` w danych trzeba by migrować osobno.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m7/s09 2 3`

### Rozwiązanie i uzasadnienie

`step3`: `customer.vip()` i `voucher.isExpired(today)`. Sekwencja ze slajdu: predykat pozytywny delegujący, migracja po jednym użyciu, odwrócenie delegacji.

### Pułapki

- `Boolean` z `null` nie jest dwustanowy: `!notVip` rzuca NPE, `!Boolean.TRUE.equals(notVip)` nie. Pozytywna wersja musi zachować, co znaczy `null`.
- Rename komponentu rekordu przez ⇧F6 bez odwrócenia wartości - kompiluje się, a znaczenie jest odwrotne.
- "Dopełnienie" z przesuniętą granicą (`isBefore` zamiast `!isAfter`).

### Pytanie do sali

Gdzie w Waszym kodzie negatywna nazwa żyje w kolumnie bazy albo w pliku konfiguracyjnym?

## Scena s10. Remove Boolean Method Parameters - migracja API

**Temat ze slajdów:** 7.11. Koniec z flagami w parametrach (Remove Boolean Method Parameters)
**Pakiet:** `pl.training.workshop.m7.s10_booleanparameter` · **Test:** `scripts/warsztat.sh test m7/s10`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `TicketService.book` ma dwie flagi, więc wywołanie `book(..., true, false)` nic nie mówi bez zaglądania do sygnatury. Kanał zamieniamy na jawne metody `bookOnline` i `bookAtBoxOffice`, okulary na enum `Glasses`, migrujemy klientów po jednym i dopiero na końcu usuwamy starą metodę.

**Zasada:** Remove Boolean Method Parameters zastępuje literał `true`/`false`, który steruje zachowaniem, jawną metodą albo typem. Nie każdy `boolean` jest flagą: dana z formularza zostaje daną, a przy wielu flagach zamiast metody na każdą kombinację robimy przegląd odpowiedzialności i obiekt polityki. Stara metoda zostaje jako `@Deprecated` i delegująca do końca migracji, bo jej usunięcie łamie zgodność binarną.

**Efekt:** Wywołania w `MobileApp` i `BoxOfficeTerminal` czytają się bez sygnatury, a ostrzeżenia `[deprecation]` znikają. Usunięcie starej metody w bibliotece publicznej to zmiana łamiąca zgodność, więc wymaga jawnego kryterium końca migracji.

### Co widzimy

`TicketService.book(title, format, seats, online, ownGlasses)` ma dwie flagi. Klienci: `MobileApp` woła `book(..., true, false)`, `BoxOfficeTerminal` woła `book(..., false, customerHasGlasses)`. Z miejsca wywołania nie widać, co znaczy `true`.

```java
return tickets.book(title, format, seats, true, false);
```

`customerHasGlasses` w terminalu to dana z formularza, a nie flaga sterująca. Nie każdy `boolean` jest zapachem.

### Krok 1: jawne metody dla kanału, stara metoda @Deprecated

**Zmiany:**

1. `TicketService` dostaje publiczne metody `bookOnline` i `bookAtBoxOffice`. Nazwa metody mówi o kanale sprzedaży, więc flaga `online` nie jest w nich potrzebna.
2. Dotychczasowe ciało `book` przenosimy do prywatnej metody `book(..., Channel, ...)`, a kanał opisuje prywatny enum `Channel`.
3. Stara publiczna metoda `book` z dwiema flagami dostaje `@Deprecated` i tylko wybiera jedną z nowych metod. Jej sygnatura i zachowanie się nie zmieniają.
4. Klienci `MobileApp` i `BoxOfficeTerminal` nadal wołają starą metodę. Kompilator wypisuje przy nich ostrzeżenia.

**Przed (`TicketService.java`):**

```java
public final class TicketService {
    private static final BigDecimal GLASSES = new BigDecimal("3.00");
    private static final BigDecimal FEE = new BigDecimal("2.00");

    public String book(String title, String format, int seats, boolean online, boolean ownGlasses) {
        BigDecimal base = switch (format) {
            case "IMAX" -> new BigDecimal("40.00");
            case "3D" -> new BigDecimal("32.00");
            default -> new BigDecimal("25.00");
        };
        BigDecimal count = BigDecimal.valueOf(seats);
        BigDecimal total = base.multiply(count);
        if (format.equals("3D") && !ownGlasses) {
            total = total.add(GLASSES.multiply(count));
        }
        if (online) {
            total = total.add(FEE.multiply(count));
        }
        return title + " " + format + " x" + seats + (online ? " online" : " kasa") + ": " + total;
    }
}
```

**Po (`TicketService.java`):**

```java
public final class TicketService {
    private static final BigDecimal GLASSES = new BigDecimal("3.00");
    private static final BigDecimal FEE = new BigDecimal("2.00");

    private enum Channel { ONLINE, BOX_OFFICE }

    /** @deprecated użyj {@link #bookOnline} albo {@link #bookAtBoxOffice} */
    @Deprecated
    public String book(String title, String format, int seats, boolean online, boolean ownGlasses) {
        return online
                ? bookOnline(title, format, seats, ownGlasses)
                : bookAtBoxOffice(title, format, seats, ownGlasses);
    }

    public String bookOnline(String title, String format, int seats, boolean ownGlasses) {
        return book(title, format, seats, Channel.ONLINE, ownGlasses);
    }

    public String bookAtBoxOffice(String title, String format, int seats, boolean ownGlasses) {
        return book(title, format, seats, Channel.BOX_OFFICE, ownGlasses);
    }

    private String book(String title, String format, int seats, Channel channel, boolean ownGlasses) {
        BigDecimal base = switch (format) {
            case "IMAX" -> new BigDecimal("40.00");
            case "3D" -> new BigDecimal("32.00");
            default -> new BigDecimal("25.00");
        };
        BigDecimal count = BigDecimal.valueOf(seats);
        BigDecimal total = base.multiply(count);
        if (format.equals("3D") && !ownGlasses) {
            total = total.add(GLASSES.multiply(count));
        }
        if (channel == Channel.ONLINE) {
            total = total.add(FEE.multiply(count));
        }
        return title + " " + format + " x" + seats
                + (channel == Channel.ONLINE ? " online" : " kasa") + ": " + total;
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m7/s10` - 31 testów zielonych. Kompilator zgłasza ostrzeżenia `[deprecation]` w obu klientach.
**Co powiedzieć:** ostrzeżenia kompilatora to lista klientów do migracji. Stara metoda zostaje, bo stary `.class` innego modułu oczekuje tej sygnatury (zgodność binarna).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m7/s10 0 1`

### Krok 2: druga flaga jako typ

**Zmiany:**

1. Powstaje enum `Glasses` z wartościami `OWN` i `RENTED`. W miejscu wywołania widać wprost, czy klient ma własne okulary, czy je wypożycza.
2. W `bookOnline`, `bookAtBoxOffice` i prywatnej metodzie `book` parametr `boolean ownGlasses` zmieniamy na `Glasses glasses` (Change Signature, ⌘F6).
3. Warunek dopłaty za okulary `!ownGlasses` zmienia się na `glasses == Glasses.RENTED`.
4. Stara metoda `book` zachowuje flagi i tłumaczy `ownGlasses` na `Glasses`, więc klienci się nie zmieniają.

**Przed (`TicketService.java`):**

```java
/** @deprecated użyj {@link #bookOnline} albo {@link #bookAtBoxOffice} */
@Deprecated
public String book(String title, String format, int seats, boolean online, boolean ownGlasses) {
    return online
            ? bookOnline(title, format, seats, ownGlasses)
            : bookAtBoxOffice(title, format, seats, ownGlasses);
}

public String bookOnline(String title, String format, int seats, boolean ownGlasses) {
    return book(title, format, seats, Channel.ONLINE, ownGlasses);
}

public String bookAtBoxOffice(String title, String format, int seats, boolean ownGlasses) {
    return book(title, format, seats, Channel.BOX_OFFICE, ownGlasses);
}

private String book(String title, String format, int seats, Channel channel, boolean ownGlasses) {
    BigDecimal base = switch (format) {
        case "IMAX" -> new BigDecimal("40.00");
        case "3D" -> new BigDecimal("32.00");
        default -> new BigDecimal("25.00");
    };
    BigDecimal count = BigDecimal.valueOf(seats);
    BigDecimal total = base.multiply(count);
    if (format.equals("3D") && !ownGlasses) {
        total = total.add(GLASSES.multiply(count));
    }
    if (channel == Channel.ONLINE) {
        total = total.add(FEE.multiply(count));
    }
    return title + " " + format + " x" + seats
            + (channel == Channel.ONLINE ? " online" : " kasa") + ": " + total;
}
```

**Po (`Glasses.java`, nowy enum):**

```java
public enum Glasses {
    OWN, RENTED
}
```

**Po (`TicketService.java`):**

```java
/** @deprecated użyj {@link #bookOnline} albo {@link #bookAtBoxOffice} */
@Deprecated
public String book(String title, String format, int seats, boolean online, boolean ownGlasses) {
    Glasses glasses = ownGlasses ? Glasses.OWN : Glasses.RENTED;
    return online
            ? bookOnline(title, format, seats, glasses)
            : bookAtBoxOffice(title, format, seats, glasses);
}

public String bookOnline(String title, String format, int seats, Glasses glasses) {
    return book(title, format, seats, Channel.ONLINE, glasses);
}

public String bookAtBoxOffice(String title, String format, int seats, Glasses glasses) {
    return book(title, format, seats, Channel.BOX_OFFICE, glasses);
}

private String book(String title, String format, int seats, Channel channel, Glasses glasses) {
    BigDecimal base = switch (format) {
        case "IMAX" -> new BigDecimal("40.00");
        case "3D" -> new BigDecimal("32.00");
        default -> new BigDecimal("25.00");
    };
    BigDecimal count = BigDecimal.valueOf(seats);
    BigDecimal total = base.multiply(count);
    if (format.equals("3D") && glasses == Glasses.RENTED) {
        total = total.add(GLASSES.multiply(count));
    }
    if (channel == Channel.ONLINE) {
        total = total.add(FEE.multiply(count));
    }
    return title + " " + format + " x" + seats
            + (channel == Channel.ONLINE ? " online" : " kasa") + ": " + total;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** nie robimy czterech metod na każdą kombinację (`bookOnlineWithOwnGlasses`...). Kanał jest metodą, okulary są wartością. Przy trzech i więcej flagach lepszy jest obiekt polityki i przegląd odpowiedzialności.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m7/s10 1 2`

### Krok 3: migracja klientów

**Zmiany:**

1. `MobileApp.buy` woła teraz `bookOnline(...)` z wartością `Glasses.RENTED` zamiast `book(..., true, false)`.
2. `BoxOfficeTerminal.sell` woła `bookAtBoxOffice(...)`. Parametr `customerHasGlasses` zostaje typem logicznym, bo to dana z formularza, i dopiero tu tłumaczymy go na `Glasses`.
3. `TicketService` się nie zmienia: stara metoda nadal istnieje, ale w tym kodzie nikt jej już nie woła.

**Przed (`MobileApp.java`):**

```java
public String buy(String title, String format, int seats) {
    return tickets.book(title, format, seats, true, false);
}
```

**Po (`MobileApp.java`):**

```java
public String buy(String title, String format, int seats) {
    return tickets.bookOnline(title, format, seats, Glasses.RENTED);
}
```

**Przed (`BoxOfficeTerminal.java`):**

```java
public String sell(String title, String format, int seats, boolean customerHasGlasses) {
    return tickets.book(title, format, seats, false, customerHasGlasses);
}
```

**Po (`BoxOfficeTerminal.java`):**

```java
public String sell(String title, String format, int seats, boolean customerHasGlasses) {
    Glasses glasses = customerHasGlasses ? Glasses.OWN : Glasses.RENTED;
    return tickets.bookAtBoxOffice(title, format, seats, glasses);
}
```

**Uruchom:** test zielony, ostrzeżeń `[deprecation]` już nie ma.
**Co powiedzieć:** migrujemy jednego klienta naraz i po każdym uruchamiamy test. Wywołanie czyta się bez zaglądania do sygnatury.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m7/s10 2 3`

### Krok 4: Safe Delete starej metody

**Zmiany:**

1. Z `TicketService` usuwamy przestarzałą publiczną metodę `book` z dwiema flagami (Safe Delete, ⌘⌦). IntelliJ potwierdza, że w kodzie produkcyjnym nikt jej nie używa.
2. Publiczne API tworzą teraz tylko `bookOnline` i `bookAtBoxOffice`. Ich kod się nie zmienia.

**Przed (`TicketService.java`):**

```java
/** @deprecated użyj {@link #bookOnline} albo {@link #bookAtBoxOffice} */
@Deprecated
public String book(String title, String format, int seats, boolean online, boolean ownGlasses) {
    Glasses glasses = ownGlasses ? Glasses.OWN : Glasses.RENTED;
    return online
            ? bookOnline(title, format, seats, glasses)
            : bookAtBoxOffice(title, format, seats, glasses);
}

public String bookOnline(String title, String format, int seats, Glasses glasses) {
    return book(title, format, seats, Channel.ONLINE, glasses);
}

public String bookAtBoxOffice(String title, String format, int seats, Glasses glasses) {
    return book(title, format, seats, Channel.BOX_OFFICE, glasses);
}
```

**Po (`TicketService.java`):**

```java
public String bookOnline(String title, String format, int seats, Glasses glasses) {
    return book(title, format, seats, Channel.ONLINE, glasses);
}

public String bookAtBoxOffice(String title, String format, int seats, Glasses glasses) {
    return book(title, format, seats, Channel.BOX_OFFICE, glasses);
}
```

(prywatna metoda `book(..., Channel, ...)` i klienci bez zmian)

**Uruchom:** test zielony (testy starego API obejmują tylko start..step3).
**Co powiedzieć:** koniec okresu przejściowego to decyzja z jawnym kryterium ("wszyscy klienci zmigrowani, wydanie X"). W bibliotece publicznej to zmiana łamiąca zgodność binarną.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh diff m7/s10 3 4`

### Rozwiązanie i uzasadnienie

`step4/TicketService`: dwie jawne metody i enum. Migracja przebiega tak jak na slajdzie: dodajemy jawne metody, klientów migrujemy pojedynczo, stara metoda deleguje do końca migracji i dopiero wtedy ją usuwamy.

### Pułapki

- Usunięcie starej metody w tym samym commicie co dodanie nowych.
- Zamiana każdego `boolean` na enum, także danych z formularza.
- Metoda na każdą kombinację flag zamiast przeglądu odpowiedzialności.

### Pytanie do sali

Jak długo trzymać `@Deprecated` w module używanym przez inne zespoły? Kto mierzy, czy ktoś go jeszcze woła?

## Scena s11. Remove Middle Man - fasada kina

**Temat ze slajdów:** 7.12. Usunięcie pośrednika (Remove Middle Man)
**Pakiet:** `pl.training.workshop.m7.s11_middleman` · **Test:** `scripts/warsztat.sh test m7/s11`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `CinemaFacade` prawie wszystko deleguje 1:1 do `ScreeningCatalog`, ale w `freeSeats` po cichu zamienia nieznany seans na 0 wolnych miejsc. Przenosimy to tłumaczenie do `SeatBadge`, migrujemy obu klientów do katalogu po jednym i usuwamy fasadę.

**Zasada:** Remove Middle Man usuwa pośrednika, który tylko przekazuje wywołania dalej, i pozwala klientom rozmawiać bezpośrednio z właściwym obiektem - ruch odwrotny to Hide Delegate. Najpierw sprawdzamy, czy pośrednik nie robi czegoś więcej (autoryzacja, transakcja, telemetria, retry, translacja błędów), bo fasada modułu czy seam testowy mogą być wartościowe.

**Efekt:** Klienci zależą bezpośrednio od `ScreeningCatalog`, a zachowanie "nieznany seans = WYPRZEDANE" zostało zachowane w jedynym miejscu, które go potrzebuje. To dziwne zachowanie jest teraz widoczne i czeka na osobną decyzję.

### Co widzimy

`CinemaFacade` deleguje 1:1 do `ScreeningCatalog` - prawie. `freeSeats` po cichu tłumaczy `NoSuchElementException` na 0, więc `SeatBadge` pokazuje "WYPRZEDANE" dla nieznanego seansu. Dwóch klientów: `SeatBadge` i `DailyBoard`.

```java
public int freeSeats(String id) {
    try {
        return catalog.freeSeats(id);
    } catch (NoSuchElementException e) {
        return 0;
    }
}
```

### Krok 1: pośrednik staje się czystym forwarderem

**Zmiany:**

1. `try/catch` z `CinemaFacade.freeSeats` przenosimy do nowej prywatnej metody `freeSeats(String id)` w `SeatBadge` - jedynym kliencie, który polega na tłumaczeniu "brak seansu" na 0; `badge` woła teraz własne `freeSeats(id)`.
2. `CinemaFacade.freeSeats` staje się zwykłą delegacją `return catalog.freeSeats(id)` - pośrednik jest od teraz czystym forwarderem.

**Przed:**

```java
// CinemaFacade
public int freeSeats(String id) {
    try {
        return catalog.freeSeats(id);
    } catch (NoSuchElementException e) {
        return 0;
    }
}
```

**Po:**

```java
// SeatBadge
private int freeSeats(String id) {
    try {
        return cinema.freeSeats(id);
    } catch (NoSuchElementException e) {
        return 0;
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m7/s11` - przypadek "nieznany seans wygląda jak wyprzedany" nadal zielony.
**Co powiedzieć:** najpierw sprawdź, co pośrednik naprawdę robi: autoryzacja, transakcja, telemetria, retry, translacja błędów. Tu była translacja - przenosimy ją do klienta, zanim usuniemy pośrednika.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m7/s11 0 1`

### Krok 2: pierwszy klient rozmawia z katalogiem

**Zmiany:**

1. Konstruktor `SeatBadge` zmienia sygnaturę: zamiast `CinemaFacade` przyjmuje `ScreeningCatalog`; pole `cinema` zmienia typ i nazwę na `catalog`.
2. Wywołania `cinema.freeSeats`, `cinema.title` i `cinema.format` stają się wywołaniami na `catalog` - plakietka rozmawia bezpośrednio z katalogiem.
3. `DailyBoard` i `CinemaFacade` bez zmian - migrujemy po jednym kliencie.

**Przed:**

```java
public final class SeatBadge {
    private final CinemaFacade cinema;

    public SeatBadge(CinemaFacade cinema) {
        this.cinema = Objects.requireNonNull(cinema, "cinema");
    }
```

**Po (`SeatBadge.java`, cały plik):**

```java
import java.util.NoSuchElementException;
import java.util.Objects;

import pl.training.workshop.m7.s11_middleman.ScreeningCatalog;

public final class SeatBadge {
    private final ScreeningCatalog catalog;

    public SeatBadge(ScreeningCatalog catalog) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
    }

    public String badge(String id) {
        int free = freeSeats(id);
        if (free == 0) {
            return id + ": WYPRZEDANE";
        }
        return catalog.title(id) + " (" + catalog.format(id) + "): " + free + " wolnych";
    }

    private int freeSeats(String id) {
        try {
            return catalog.freeSeats(id);
        } catch (NoSuchElementException e) {
            return 0;
        }
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** jeden klient naraz. `DailyBoard` wciąż używa fasady i działa.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m7/s11 1 2`

### Krok 3: ostatni klient i Safe Delete fasady

**Zmiany:**

1. Ten sam ruch w `DailyBoard`: konstruktor przyjmuje `ScreeningCatalog`, pole `cinema` staje się `catalog`, a wywołanie `cinema.screenings()` zamieniamy na `catalog.all()`.
2. Plik `CinemaFacade.java` znika - po migracji obu klientów nie ma już żadnych użyć (bezpieczne usunięcie).

**Przed:**

```java
private final CinemaFacade cinema;
...
public String render() {
    return cinema.screenings().stream()
            .map(screening -> screening.id() + " " + screening.title() + " " + screening.format())
            .collect(Collectors.joining("\n"));
}
```

**Po (`DailyBoard.java`, cały plik):**

```java
import java.util.Objects;
import java.util.stream.Collectors;

import pl.training.workshop.m7.s11_middleman.ScreeningCatalog;

public final class DailyBoard {
    private final ScreeningCatalog catalog;

    public DailyBoard(ScreeningCatalog catalog) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
    }

    public String render() {
        return catalog.all().stream()
                .map(screening -> screening.id() + " " + screening.title() + " " + screening.format())
                .collect(Collectors.joining("\n"));
    }
}
```

(plik `CinemaFacade.java` znika; `SeatBadge` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** odwrotny ruch to Hide Delegate. Fasada modułu albo seam testowy mogą być wartościowe - usuwamy pośrednika, który nic nie wnosi.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m7/s11 2 3`

### Rozwiązanie i uzasadnienie

`step3`: dwaj klienci zależą od `ScreeningCatalog`, zachowanie dla nieznanego seansu zachowane w jedynym miejscu, które go potrzebuje. Test `catalogItselfRejectsUnknownScreening` pokazuje, dlaczego krok 1 był konieczny.

### Pułapki

- Wstawienie wszystkich metod pośrednika do klientów za jednym zamachem, bez sprawdzenia, że któraś tłumaczy błędy.
- Usunięcie fasady, która jest granicą modułu (klienci z innych pakietów zaczną zależeć od szczegółów).
- Utrwalenie dziwnego zachowania ("nieznany = wyprzedany") bez notatki - to kandydat na osobną decyzję.

### Pytanie do sali

Czy "nieznany seans = WYPRZEDANE" to błąd? Kiedy wolno go poprawić?

## Scena s12. Return ASAP - wyszukiwanie wolnego miejsca

**Temat ze slajdów:** 7.13. Natychmiastowy zwrot wyniku (Return ASAP)
**Pakiet:** `pl.training.workshop.m7.s12_returnasap` · **Test:** `scripts/warsztat.sh test m7/s12`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `SeatFinder` trzyma się zasady jednego wyjścia: `seatClass` ma zagnieżdżone `if` ze zmienną `result`, a `firstFree` pętlę z flagą `found`. Zamieniamy je na guard clauses i `return` w miejscu, gdzie wynik jest już znany.

**Zasada:** Return ASAP każe zwracać wynik tam, gdzie jest ostateczny, zamiast nieść go w zmiennej i fladze do końca metody. Wczesny `return` nie może jednak ominąć wymaganej mutacji ani zmienić sposobu dostępu do danych, a `return` w `try` nadal uruchamia `finally`.

**Efekt:** Obie metody nie mają flag ani zmiennych wyniku, a licznik `inspected` jest taki sam, bo `return` stoi po inkrementacji. Celowo zostają `size()` i `get(index)`, bo iterator albo stream zmieniłby sposób czytania listy.

### Co widzimy

`SeatFinder` ma dwie metody w stylu "jeden punkt wyjścia": `seatClass` z zagnieżdżonymi `if` i zmienną `result`, oraz `firstFree` z pętlą `while (!found && index < size)`. Licznik `inspected` (metryka dla działu IT) jest efektem ubocznym, który musi przetrwać zmianę.

```java
while (!found && index < seats.size()) {
    Seat seat = seats.get(index);
    inspected++;
    if (seat.row() >= minRow && !seat.taken()) {
        result = seat.label();
        found = true;
    }
    index++;
}
```

### Krok 1: guard clauses

**Zmiany:**

1. W `SeatFinder.seatClass` odwracamy warunki dla braku miejsca i miejsca zajętego (Invert 'if' condition, ⌥⏎), dzięki czemu oba przypadki kończą metodę od razu.
2. Każde przypisanie do zmiennej `result` zamieniamy na `return` z tą wartością. Zmienna znika, a wynik domyślny `"STANDARD"` trafia na koniec metody.
3. W `firstFree` warunek otaczający całą pętlę zamieniamy na guard clause: dla `null` metoda od razu zwraca `Optional.empty()`. Sama pętla z flagą `found` jeszcze się nie zmienia.

**Przed (`SeatFinder.java`):**

```java
public String seatClass(Seat seat, int vipFromRow) {
    String result = "STANDARD";
    if (seat != null) {
        if (!seat.taken()) {
            if (seat.row() >= vipFromRow) {
                result = "VIP";
            }
        } else {
            result = "ZAJETE";
        }
    } else {
        result = "BRAK";
    }
    return result;
}

public Optional<String> firstFree(List<Seat> seats, int minRow) {
    String result = null;
    if (seats != null) {
        boolean found = false;
        int index = 0;
        while (!found && index < seats.size()) {
            Seat seat = seats.get(index);
            inspected++;
            if (seat.row() >= minRow && !seat.taken()) {
                result = seat.label();
                found = true;
            }
            index++;
        }
    }
    return Optional.ofNullable(result);
}
```

**Po (`SeatFinder.java`):**

```java
public String seatClass(Seat seat, int vipFromRow) {
    if (seat == null) {
        return "BRAK";
    }
    if (seat.taken()) {
        return "ZAJETE";
    }
    if (seat.row() >= vipFromRow) {
        return "VIP";
    }
    return "STANDARD";
}

public Optional<String> firstFree(List<Seat> seats, int minRow) {
    if (seats == null) {
        return Optional.empty();
    }
    String result = null;
    boolean found = false;
    int index = 0;
    while (!found && index < seats.size()) {
        Seat seat = seats.get(index);
        inspected++;
        if (seat.row() >= minRow && !seat.taken()) {
            result = seat.label();
            found = true;
        }
        index++;
    }
    return Optional.ofNullable(result);
}
```

**Uruchom:** `scripts/warsztat.sh test m7/s12` - 12 testów zielonych.
**Co powiedzieć:** kolejność sprawdzeń jest zachowana: miejsce zajęte w rzędzie VIP to nadal "ZAJETE".
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m7/s12 0 1`

### Krok 2: Return ASAP w pętli

**Zmiany:**

1. W `firstFree` miejsce, które spełnia warunek, zwracamy od razu: `return Optional.of(seat.label())` zastępuje przypisanie do `result` i ustawienie flagi `found`.
2. Zmienne `result` i `found` znikają, a po pętli stoi `return Optional.empty()`.
3. Pętlę `while` zamieniamy na `for` z licznikiem `index`. Nadal czytamy listę przez `size()` i `get(index)`.
4. Zwiększenie licznika `inspected` zostaje przed `return`, więc liczba sprawdzonych miejsc się nie zmienia.

**Przed (`SeatFinder.java`):**

```java
public Optional<String> firstFree(List<Seat> seats, int minRow) {
    if (seats == null) {
        return Optional.empty();
    }
    String result = null;
    boolean found = false;
    int index = 0;
    while (!found && index < seats.size()) {
        Seat seat = seats.get(index);
        inspected++;
        if (seat.row() >= minRow && !seat.taken()) {
            result = seat.label();
            found = true;
        }
        index++;
    }
    return Optional.ofNullable(result);
}
```

**Po (`SeatFinder.java`):**

```java
public Optional<String> firstFree(List<Seat> seats, int minRow) {
    if (seats == null) {
        return Optional.empty();
    }
    for (int index = 0; index < seats.size(); index++) {
        Seat seat = seats.get(index);
        inspected++;
        if (seat.row() >= minRow && !seat.taken()) {
            return Optional.of(seat.label());
        }
    }
    return Optional.empty();
}
```

(metoda `seatClass` bez zmian)

**Uruchom:** test zielony - "sprawdzono=3" dla pierwszego wolnego VIP.
**Co powiedzieć:** zwracamy tam, gdzie wynik jest ostateczny, ale **po** `inspected++`. Gdyby `return` trafił przed inkrementację, licznik różniłby się o jeden i test by to złapał.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m7/s12 1 2`

### Rozwiązanie i uzasadnienie

`step2/SeatFinder`: bez flag i zmiennych wyniku, `size()`/`get(index)` zachowane (iterator zmieniłby sposób dostępu do listy, np. dla listy leniwej albo z licznikiem wywołań).

### Pułapki

- `return` w `try` uruchamia `finally`, a nagłe zakończenie `finally` może zastąpić wynik.
- Wczesny `return` przed wymaganą mutacją (licznik, log, zwolnienie blokady).
- "Przy okazji" zamiana na stream z `findFirst` - inny sposób iteracji i inne zachowanie dla `null` w liście.

### Pytanie do sali

Czy reguła "jeden return na metodę" ma jeszcze sens w Javie z try-with-resources?

## Scena s13. Remove God Class - kampania na kopii CinemaManager

**Temat ze slajdów:** 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes)
**Pakiet:** `pl.training.workshop.m7.s13_godclass` · **Test:** `scripts/warsztat.sh test m7/s13`
**Czas:** ~30 min

### W skrócie

**Co robimy:** Kopia `CinemaManager` to 300 linii z cennikiem, powiadomieniami, rezerwacjami w `Object[]` i raportami w jednej klasie. Prowadzimy kampanię czterech pionowych wycinków: `PricingService`, `NotificationService`, `Booking` z `BookingRepository` i `ReportService`, z golden masterem po każdym kroku.

**Zasada:** God Class to klasa o niskiej spójności, wielu powodach zmiany i roli centralnego węzła zależności, a nie po prostu długi plik. Usuwamy ją kampanią małych Extract Class i Move Method w obszarze bieżącej zmiany: stara klasa zostaje fasadą, a stan dostaje jednego właściciela. To nie jest przepisanie od nowa.

**Efekt:** Publiczne API `CinemaManager` i pełny wektor zachowania (maile, SMS-y, bramka, raporty) są identyczne, a dane rezerwacji mają nazwany typ. Świadomie zostają `double` w cenach, globalny magazyn `LegacyDb` i brak atomowości - to osobne decyzje na kolejne kroki.

### Co widzimy

`start/CinemaManager` to kopia legacy (razem z `LegacyDb`, `LegacyMailer`, `LegacyPaymentGateway`) - 300 linii, dane w `Object[]` z magicznymi indeksami, cennik, płatności, zwroty, lojalność, powiadomienia, raporty i rozliczenia w jednej klasie. Zanim cokolwiek ruszysz, pokaż mapę: metody, pola `LegacyDb`, efekty (mail, SMS, bramka).

```java
LegacyDb.BOOKINGS.put(id, new Object[] {screeningId, email, phone,
        seats, types, web, total, 0, clock.get(), null, sum});
...
int points = (int) (((Double) b[10]) / 10);
```

Ochrona: `S13GoldenMasterTest` puszcza ten sam scenariusz "jednego dnia kina" co golden master legacy (`S13Script`) i porównuje **pełny wektor**: wyniki wywołań, maile, SMS-y, operacje bramki, raport dzienny i rozliczenia. Oczekiwany tekst to kopia `cinema-manager.approved.txt`. Każdy wariant ma adapter `Driver` w pakiecie testowym (dostęp do haka `clock`).

### Krok 1: wycinek "cennik" - PricingService

**Zmiany:**

1. Z metody `CinemaManager.book` wydzielamy pętlę liczącą ceny razem z rabatem grupowym i zaokrągleniem do metody `ticketsSum` (Extract Method, ⌥⌘M). Opłatę online wydzielamy do `bookingFee`.
2. Zamiast całego wiersza seansu `s` (`Object[]`) metoda dostaje trzy nazwane wartości: `format`, `start` i `vipFromRow` (Change Signature, ⌘F6). Cennik nie zna więc układu danych z `LegacyDb`.
3. Obie metody przenosimy do nowej klasy `PricingService` (Move, F6), a `CinemaManager` dostaje pole `pricing`.
4. Arytmetyka na typie `double` zostaje przeniesiona dosłownie, żeby kwoty były identyczne.

**Przed (`CinemaManager.java`, fragment metody `book`):**

```java
double sum = 0;
for (int i = 0; i < seats.length; i++) {
    double p = 0;
    int f = (Integer) s[1];
    if (f == 1) {
        p = 25.00;
    } else if (f == 2) {
        p = 32.00;
    } else if (f == 3) {
        p = 40.00;
    }
    if (types[i].equals("S")) {
        p = p - p * 0.25;
    } else if (types[i].equals("E")) {
        p = p - p * 0.30;
    } else if (types[i].equals("C")) {
        p = p - p * 0.40;
    }
    if (((LocalDateTime) s[2]).getHour() < 12) {
        p = p - 5;
    }
    if (Integer.parseInt(seats[i].substring(1)) >= (Integer) s[5]) {
        p = p + 10;
    }
    if (f == 2 && !ownGlasses) {
        p = p + 3;
    }
    sum = sum + p;
}
if (seats.length >= 10) {
    sum = sum - sum * 0.10;
}
sum = Math.round(sum * 100) / 100.0;
double total = sum;
if (web) {
    total = total + 2.00 * seats.length;
}
```

**Po (`PricingService.java`, nowa klasa):**

```java
final class PricingService {
    // format: 1 = 2D, 2 = 3D, 3 = IMAX; typ biletu: N, S, E, C

    double ticketsSum(int format, LocalDateTime start, int vipFromRow,
            String[] seats, String[] types, boolean ownGlasses) {
        double sum = 0;
        for (int i = 0; i < seats.length; i++) {
            double p = 0;
            if (format == 1) {
                p = 25.00;
            } else if (format == 2) {
                p = 32.00;
            } else if (format == 3) {
                p = 40.00;
            }
            if (types[i].equals("S")) {
                p = p - p * 0.25;
            } else if (types[i].equals("E")) {
                p = p - p * 0.30;
            } else if (types[i].equals("C")) {
                p = p - p * 0.40;
            }
            if (start.getHour() < 12) {
                p = p - 5;
            }
            if (Integer.parseInt(seats[i].substring(1)) >= vipFromRow) {
                p = p + 10;
            }
            if (format == 2 && !ownGlasses) {
                p = p + 3;
            }
            sum = sum + p;
        }
        if (seats.length >= 10) {
            sum = sum - sum * 0.10;
        }
        return Math.round(sum * 100) / 100.0;
    }

    double bookingFee(boolean web, int tickets) {
        return web ? 2.00 * tickets : 0;
    }
}
```

**Po (`CinemaManager.java`, pole i fragment metody `book`):**

```java
private final PricingService pricing = new PricingService();

double sum = pricing.ticketsSum((Integer) s[1], (LocalDateTime) s[2], (Integer) s[5],
        seats, types, ownGlasses);
double total = sum + pricing.bookingFee(web, seats.length);
```

(sprawdzanie miejsc, zapis rezerwacji i powiadomienie w `book` bez zmian)

**Uruchom:** `scripts/warsztat.sh test m7/s13` - golden master zielony dla start i step1.
**Co powiedzieć:** cennik ma jednego właściciela i nie zna układu `Object[]`. Arytmetyka `double` przeniesiona dosłownie - naprawa typu pieniędzy to osobna decyzja (scena s14).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m7/s13 0 1`

### Krok 2: wycinek "powiadomienia" - NotificationService

**Zmiany:**

1. Każde wywołanie `LegacyMailer` wydzielamy z `CinemaManager` do metody nazwanej od zdarzenia: `bookingCreated`, `paymentDeclined`, `ticketsPaid` (mail i SMS razem), `bookingExpired`, `bookingCancelled` (Extract Method, ⌥⌘M).
2. Metody przenosimy do nowej klasy `NotificationService` (Move, F6). Dostają zwykłe wartości, a nie wiersz `b` z magicznymi indeksami.
3. Formatowanie kwoty z metody `fmt` przenosimy do `Formats.amount`, bo potrzebują go teraz dwie klasy. `fmt` w `CinemaManager` tylko deleguje.
4. W `CinemaManager` powiadomienia są wołane w tych samych miejscach co wcześniej, więc kolejność maili i SMS-ów się nie zmienia.

**Przed (`CinemaManager.java`, metoda `pay`):**

```java
public String pay(String bookingId, String card) {
    Object[] b = LegacyDb.BOOKINGS.get(bookingId);
    if (b == null) {
        return "ERROR: no booking";
    }
    int status = (Integer) b[7];
    if (status == 1) {
        return "ERROR: already paid";
    } else if (status == 2) {
        return "ERROR: already used";
    } else if (status == 3) {
        return "ERROR: expired";
    } else if (status == 4) {
        return "ERROR: cancelled";
    }
    if (!LegacyPaymentGateway.charge(card, (Double) b[6])) {
        LegacyMailer.send((String) b[1], "Platnosc odrzucona", "Rezerwacja " + bookingId);
        return "ERROR: payment declined";
    }
    b[7] = 1;
    b[9] = card;
    String email = (String) b[1];
    int points = (int) (((Double) b[10]) / 10);
    LegacyDb.LOYALTY.put(email, LegacyDb.LOYALTY.getOrDefault(email, 0) + points);
    LegacyMailer.send(email, "Bilety " + bookingId, "Oplacono " + fmt((Double) b[6])
            + ", punkty: +" + points);
    if (b[2] != null) {
        LegacyMailer.sms((String) b[2], "CineLegacy: bilety " + bookingId + " oplacone");
    }
    return "OK";
}
```

**Przed (`CinemaManager.java`, fragmenty metod `book`, `cancel` i `expireOld` oraz `fmt`):**

```java
LegacyMailer.send(email, "Rezerwacja " + id,
        "Film: " + s[0] + ", miejsca: " + String.join(",", seats)
                + ", do zaplaty: " + fmt(total));

LegacyMailer.send((String) b[1], "Anulowano " + bookingId, "Zwrot: " + fmt(refund));

LegacyMailer.send((String) b[1], "Rezerwacja wygasla", e.getKey());

private static String fmt(double value) {
    return String.format(Locale.ROOT, "%.2f", value);
}
```

**Po (`NotificationService.java`, nowa klasa):**

```java
final class NotificationService {
    void bookingCreated(String email, String bookingId, String title, String[] seats, double total) {
        LegacyMailer.send(email, "Rezerwacja " + bookingId,
                "Film: " + title + ", miejsca: " + String.join(",", seats)
                        + ", do zaplaty: " + Formats.amount(total));
    }

    void paymentDeclined(String email, String bookingId) {
        LegacyMailer.send(email, "Platnosc odrzucona", "Rezerwacja " + bookingId);
    }

    void ticketsPaid(String email, String phone, String bookingId, double paid, int points) {
        LegacyMailer.send(email, "Bilety " + bookingId, "Oplacono " + Formats.amount(paid)
                + ", punkty: +" + points);
        if (phone != null) {
            LegacyMailer.sms(phone, "CineLegacy: bilety " + bookingId + " oplacone");
        }
    }

    void bookingExpired(String email, String bookingId) {
        LegacyMailer.send(email, "Rezerwacja wygasla", bookingId);
    }

    void bookingCancelled(String email, String bookingId, double refund) {
        LegacyMailer.send(email, "Anulowano " + bookingId, "Zwrot: " + Formats.amount(refund));
    }
}
```

**Po (`Formats.java`, nowa klasa):**

```java
final class Formats {
    private Formats() {
    }

    static String amount(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
```

**Po (`CinemaManager.java`, pole i metoda `pay`):**

```java
private final NotificationService notifications = new NotificationService();

public String pay(String bookingId, String card) {
    Object[] b = LegacyDb.BOOKINGS.get(bookingId);
    if (b == null) {
        return "ERROR: no booking";
    }
    int status = (Integer) b[7];
    if (status == 1) {
        return "ERROR: already paid";
    } else if (status == 2) {
        return "ERROR: already used";
    } else if (status == 3) {
        return "ERROR: expired";
    } else if (status == 4) {
        return "ERROR: cancelled";
    }
    if (!LegacyPaymentGateway.charge(card, (Double) b[6])) {
        notifications.paymentDeclined((String) b[1], bookingId);
        return "ERROR: payment declined";
    }
    b[7] = 1;
    b[9] = card;
    String email = (String) b[1];
    int points = (int) (((Double) b[10]) / 10);
    LegacyDb.LOYALTY.put(email, LegacyDb.LOYALTY.getOrDefault(email, 0) + points);
    notifications.ticketsPaid(email, (String) b[2], bookingId, (Double) b[6], points);
    return "OK";
}
```

**Po (`CinemaManager.java`, fragmenty metod `book`, `cancel` i `expireOld` oraz `fmt`):**

```java
notifications.bookingCreated(email, id, (String) s[0], seats, total);

notifications.bookingCancelled((String) b[1], bookingId, refund);

notifications.bookingExpired((String) b[1], e.getKey());

private static String fmt(double value) {
    return Formats.amount(value);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** `CinemaManager` decyduje KIEDY powiadomić, a `NotificationService` decyduje, CO i JAK wysłać. Kolejność efektów (mail przed SMS, powiadomienie po zapisie rezerwacji) jest częścią wektora - golden master pilnuje jej co do linii.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m7/s13 1 2`

### Krok 3: wycinek "rezerwacje" - Booking i BookingRepository zamiast Object[]

**Zmiany:**

1. Powstaje klasa `Booking` z nazwanymi polami zamiast jedenastu pozycji w `Object[]`. Status zostaje kodem `int`, a metoda `markPaid(card)` ustawia razem status opłacenia i kartę.
2. Powstaje klasa `BookingRepository` z metodami `nextId`, `save`, `find` i `all`. Tylko ona sięga do mapy `LegacyDb.BOOKINGS`.
3. Zmieniamy typ wartości w `LegacyDb.BOOKINGS` na `Booking`. Kompilator wskazuje wtedy każde miejsce z magicznym indeksem.
4. W `CinemaManager` poprawiamy te miejsca jedno po drugim, na przykład `b[7]` na `b.status()`, a `b[10]` na `b.ticketsSum()`. Identyfikator i zapis rezerwacji idą przez repozytorium.

**Przed (`LegacyDb.java`, pole z rezerwacjami):**

```java
public static final Map<String, Object[]> BOOKINGS = new LinkedHashMap<>();
```

**Po (`LegacyDb.java`, pole z rezerwacjami):**

```java
public static final Map<String, Booking> BOOKINGS = new LinkedHashMap<>();
```

**Przed (`CinemaManager.java`, fragment metody `book` oraz metody `pay`, `expireOld` i `use`):**

```java
String id = "B" + (LegacyDb.sequence++);
for (String seat : seats) {
    taken.add(seat);
}
LegacyDb.BOOKINGS.put(id, new Object[] {screeningId, email, phone,
        seats, types, web, total, 0, clock.get(), null, sum});

public String pay(String bookingId, String card) {
    Object[] b = LegacyDb.BOOKINGS.get(bookingId);
    if (b == null) {
        return "ERROR: no booking";
    }
    int status = (Integer) b[7];
    if (status == 1) {
        return "ERROR: already paid";
    } else if (status == 2) {
        return "ERROR: already used";
    } else if (status == 3) {
        return "ERROR: expired";
    } else if (status == 4) {
        return "ERROR: cancelled";
    }
    if (!LegacyPaymentGateway.charge(card, (Double) b[6])) {
        notifications.paymentDeclined((String) b[1], bookingId);
        return "ERROR: payment declined";
    }
    b[7] = 1;
    b[9] = card;
    String email = (String) b[1];
    int points = (int) (((Double) b[10]) / 10);
    LegacyDb.LOYALTY.put(email, LegacyDb.LOYALTY.getOrDefault(email, 0) + points);
    notifications.ticketsPaid(email, (String) b[2], bookingId, (Double) b[6], points);
    return "OK";
}

public void expireOld() {
    LocalDateTime now = clock.get();
    for (Map.Entry<String, Object[]> e : LegacyDb.BOOKINGS.entrySet()) {
        Object[] b = e.getValue();
        if ((Integer) b[7] == 0
                && Duration.between((LocalDateTime) b[8], now).toMinutes() >= 15) {
            b[7] = 3;
            Object[] s = LegacyDb.SCREENINGS.get((String) b[0]);
            @SuppressWarnings("unchecked")
            Set<String> taken = (Set<String>) s[6];
            for (String seat : (String[]) b[3]) {
                taken.remove(seat);
            }
            notifications.bookingExpired((String) b[1], e.getKey());
        }
    }
}

public String use(String bookingId) {
    Object[] b = LegacyDb.BOOKINGS.get(bookingId);
    if (b == null) {
        return "ERROR: no booking";
    }
    if ((Integer) b[7] != 1) {
        return "ERROR: not paid";
    }
    b[7] = 2;
    return "OK";
}
```

**Po (`Booking.java`, nowa klasa, bez prostych akcesorów):**

```java
// status: 0 = NEW, 1 = PAID, 2 = USED, 3 = EXPIRED, 4 = CANCELLED
private final String id;
private final String screeningId;
private final String email;
private final String phone;
private final String[] seats;
private final String[] types;
private final boolean web;
private final double total;
private final LocalDateTime createdAt;
private final double ticketsSum;
private int status;
private String card;

Booking(String id, String screeningId, String email, String phone, String[] seats, String[] types,
        boolean web, double total, LocalDateTime createdAt, double ticketsSum) {
    this.id = id;
    this.screeningId = screeningId;
    this.email = email;
    this.phone = phone;
    this.seats = seats;
    this.types = types;
    this.web = web;
    this.total = total;
    this.createdAt = createdAt;
    this.ticketsSum = ticketsSum;
}

int status() {
    return status;
}

void status(int status) {
    this.status = status;
}

String card() {
    return card;
}

void markPaid(String card) {
    this.status = 1;
    this.card = card;
}
```

**Po (`BookingRepository.java`, nowa klasa):**

```java
final class BookingRepository {
    String nextId() {
        return "B" + (LegacyDb.sequence++);
    }

    void save(Booking booking) {
        LegacyDb.BOOKINGS.put(booking.id(), booking);
    }

    /** Zwraca null, gdy rezerwacji nie ma - jak LegacyDb.BOOKINGS.get(); Optional to osobna zmiana. */
    Booking find(String id) {
        return LegacyDb.BOOKINGS.get(id);
    }

    Collection<Booking> all() {
        return LegacyDb.BOOKINGS.values();
    }
}
```

**Po (`CinemaManager.java`, pole, fragment metody `book` oraz metody `pay`, `expireOld` i `use`):**

```java
private final BookingRepository bookings = new BookingRepository();

String id = bookings.nextId();
for (String seat : seats) {
    taken.add(seat);
}
bookings.save(new Booking(id, screeningId, email, phone, seats, types, web,
        total, clock.get(), sum));

public String pay(String bookingId, String card) {
    Booking b = bookings.find(bookingId);
    if (b == null) {
        return "ERROR: no booking";
    }
    int status = b.status();
    if (status == 1) {
        return "ERROR: already paid";
    } else if (status == 2) {
        return "ERROR: already used";
    } else if (status == 3) {
        return "ERROR: expired";
    } else if (status == 4) {
        return "ERROR: cancelled";
    }
    if (!LegacyPaymentGateway.charge(card, b.total())) {
        notifications.paymentDeclined(b.email(), bookingId);
        return "ERROR: payment declined";
    }
    b.markPaid(card);
    String email = b.email();
    int points = (int) (b.ticketsSum() / 10);
    LegacyDb.LOYALTY.put(email, LegacyDb.LOYALTY.getOrDefault(email, 0) + points);
    notifications.ticketsPaid(email, b.phone(), bookingId, b.total(), points);
    return "OK";
}

public void expireOld() {
    LocalDateTime now = clock.get();
    for (Booking b : bookings.all()) {
        if (b.status() == 0
                && Duration.between(b.createdAt(), now).toMinutes() >= 15) {
            b.status(3);
            Object[] s = LegacyDb.SCREENINGS.get(b.screeningId());
            @SuppressWarnings("unchecked")
            Set<String> taken = (Set<String>) s[6];
            for (String seat : b.seats()) {
                taken.remove(seat);
            }
            notifications.bookingExpired(b.email(), b.id());
        }
    }
}

public String use(String bookingId) {
    Booking b = bookings.find(bookingId);
    if (b == null) {
        return "ERROR: no booking";
    }
    if (b.status() != 1) {
        return "ERROR: not paid";
    }
    b.status(2);
    return "OK";
}
```

(metody `cancel`, `dailyReport` i `settlement` zmieniają się tak samo: indeksy zastępują nazwy z `Booking`, a w `Booking` pominięto pozostałe akcesory, które zwracają pojedyncze pola)

**Uruchom:** test zielony.
**Co powiedzieć:** kompilator prowadzi tę migrację - każdy magiczny indeks staje się błędem do naprawy. Magazyn zostaje globalny (`LegacyDb`), więc współdzielenie stanu między instancjami się nie zmienia. Przeniesienie mapy do instancji repozytorium zmieniłoby semantykę - to osobny krok.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m7/s13 2 3`

### Krok 4: wycinek "raporty" - ReportService

**Zmiany:**

1. Metody `dailyReport` i `settlement` przenosimy z `CinemaManager` do nowej klasy `ReportService` (Move, F6). Kod przenosimy dosłownie, tylko kwoty formatuje teraz wprost `Formats.amount`.
2. `ReportService` dostaje `BookingRepository` w konstruktorze i czyta rezerwacje wyłącznie przez nie. `CinemaManager` tworzy go w inicjalizatorze pola `reports`.
3. W `CinemaManager` zostają metody `dailyReport` i `settlement` o tych samych sygnaturach, które tylko delegują. Klienci starego API niczego nie zauważą.

**Przed (`CinemaManager.java`, metody raportów):**

```java
public String dailyReport(LocalDate day) {
    StringBuilder sb = new StringBuilder();
    sb.append("RAPORT DZIENNY ").append(day).append("\n");
    Map<String, double[]> byTitle = new TreeMap<>();
    double fees = 0;
    int tickets = 0;
    for (Booking b : bookings.all()) {
        int status = b.status();
        if (status != 1 && status != 2) {
            continue;
        }
        Object[] s = LegacyDb.SCREENINGS.get(b.screeningId());
        if (!((LocalDateTime) s[2]).toLocalDate().equals(day)) {
            continue;
        }
        double[] row = byTitle.computeIfAbsent((String) s[0], k -> new double[2]);
        row[0] = row[0] + b.seats().length;
        row[1] = row[1] + b.ticketsSum();
        fees = fees + (b.total() - b.ticketsSum());
        tickets = tickets + b.seats().length;
    }
    double revenue = 0;
    for (Map.Entry<String, double[]> e : byTitle.entrySet()) {
        sb.append(e.getKey()).append(": ").append((int) e.getValue()[0])
                .append(" bil., ").append(fmt(e.getValue()[1])).append("\n");
        revenue = revenue + e.getValue()[1];
    }
    sb.append("Biletow: ").append(tickets).append("\n");
    sb.append("Przychod z biletow: ").append(fmt(revenue)).append("\n");
    sb.append("Oplaty rezerwacyjne: ").append(fmt(fees)).append("\n");
    sb.append("Netto (bez VAT 8%): ").append(fmt(revenue / 1.08)).append("\n");
    return sb.toString();
}

public String settlement(String title, int week) {
    double revenue = 0;
    for (Booking b : bookings.all()) {
        int status = b.status();
        Object[] s = LegacyDb.SCREENINGS.get(b.screeningId());
        if ((status == 1 || status == 2) && s[0].equals(title)) {
            revenue = revenue + b.ticketsSum();
        }
    }
    double share;
    if (week == 1) {
        share = revenue * 0.50;
    } else if (week == 2) {
        share = revenue * 0.40;
    } else {
        share = revenue * 0.35;
    }
    if (share < 500.00) {
        share = 500.00;
    }
    return "ROZLICZENIE " + title + " tydzien " + week + ": przychod "
            + fmt(revenue) + ", dla dystrybutora " + fmt(share);
}
```

**Po (`ReportService.java`, nowa klasa):**

```java
final class ReportService {
    private final BookingRepository bookings;

    ReportService(BookingRepository bookings) {
        this.bookings = Objects.requireNonNull(bookings, "bookings");
    }

    String dailyReport(LocalDate day) {
        StringBuilder sb = new StringBuilder();
        sb.append("RAPORT DZIENNY ").append(day).append("\n");
        Map<String, double[]> byTitle = new TreeMap<>();
        double fees = 0;
        int tickets = 0;
        for (Booking b : bookings.all()) {
            int status = b.status();
            if (status != 1 && status != 2) {
                continue;
            }
            Object[] s = LegacyDb.SCREENINGS.get(b.screeningId());
            if (!((LocalDateTime) s[2]).toLocalDate().equals(day)) {
                continue;
            }
            double[] row = byTitle.computeIfAbsent((String) s[0], k -> new double[2]);
            row[0] = row[0] + b.seats().length;
            row[1] = row[1] + b.ticketsSum();
            fees = fees + (b.total() - b.ticketsSum());
            tickets = tickets + b.seats().length;
        }
        double revenue = 0;
        for (Map.Entry<String, double[]> e : byTitle.entrySet()) {
            sb.append(e.getKey()).append(": ").append((int) e.getValue()[0])
                    .append(" bil., ").append(Formats.amount(e.getValue()[1])).append("\n");
            revenue = revenue + e.getValue()[1];
        }
        sb.append("Biletow: ").append(tickets).append("\n");
        sb.append("Przychod z biletow: ").append(Formats.amount(revenue)).append("\n");
        sb.append("Oplaty rezerwacyjne: ").append(Formats.amount(fees)).append("\n");
        sb.append("Netto (bez VAT 8%): ").append(Formats.amount(revenue / 1.08)).append("\n");
        return sb.toString();
    }

    String settlement(String title, int week) {
        double revenue = 0;
        for (Booking b : bookings.all()) {
            int status = b.status();
            Object[] s = LegacyDb.SCREENINGS.get(b.screeningId());
            if ((status == 1 || status == 2) && s[0].equals(title)) {
                revenue = revenue + b.ticketsSum();
            }
        }
        double share;
        if (week == 1) {
            share = revenue * 0.50;
        } else if (week == 2) {
            share = revenue * 0.40;
        } else {
            share = revenue * 0.35;
        }
        if (share < 500.00) {
            share = 500.00;
        }
        return "ROZLICZENIE " + title + " tydzien " + week + ": przychod "
                + Formats.amount(revenue) + ", dla dystrybutora " + Formats.amount(share);
    }
}
```

**Po (`CinemaManager.java`, pole i metody delegujące):**

```java
private final ReportService reports = new ReportService(bookings);

public String dailyReport(LocalDate day) {
    return reports.dailyReport(day);
}

public String settlement(String title, int week) {
    return reports.settlement(title, week);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** raporty czytają rezerwacje przez repozytorium, więc zmiana magazynu nie dotknie raportów. Kampanię kontynuujemy (zwroty, lojalność, repertuar), dopóki przynosi wartość dla planowanych zmian - nie przepisujemy wszystkiego.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh diff m7/s13 3 4`

### Rozwiązanie i uzasadnienie

`step4`: `CinemaManager` jest fasadą o niezmienionym publicznym API, cztery wydzielone klasy mają po jednym powodzie zmiany, a dane rezerwacji mają nazwany typ i jednego właściciela dostępu. Cztery kroki to cztery commity, a po każdym wektor zachowania jest identyczny.

### Pułapki

- "Przepiszmy to od nowa" zamiast pionowych wycinków - brak punktu, w którym system jest zielony.
- Zmiana kolejności efektów przy wydzielaniu (np. SMS przed mailem, mail przed zapisem rezerwacji) - golden master pokazuje różnicę w jednej linii.
- Poprawianie błędów "przy okazji" (np. `double` na `BigDecimal`) w kroku strukturalnym.
- Przeniesienie stanu do instancji usługi: zmiana współdzielenia i czasu życia.
- Transakcje: przykład nie zapewnia atomowości - wyjątek w `NotificationService` po zapisie rezerwacji zostawia rezerwację bez maila. To było tak samo przed zmianą, ale po wydzieleniu łatwiej to przeoczyć. Atomowość (transakcja, outbox, kompensacja) to osobna decyzja.

### Pytanie do sali

Który wycinek zrobilibyście jako następny, jeśli za tydzień dochodzi nowa zasada zwrotów?

## Scena s14. Refaktoryzacja a zmiana kontraktu - zwrot na BigDecimal

**Temat ze slajdów:** 2.1. Refaktoryzacja a inne rodzaje zmian
**Pakiet:** `pl.training.workshop.m7.s14_contractchange` · **Test:** `scripts/warsztat.sh test m7/s14`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `RefundCalculator.refund` liczy zwrot na `double`, a kontraktem jest też format z dwoma miejscami po przecinku. Robimy jedną czystą refaktoryzację, potem pokazujemy naiwne przejście na `BigDecimal`, które zmienia dwie rzeczy naraz, i na koniec zostawiamy tylko uzgodnioną zmianę.

**Zasada:** Refaktoryzacja zachowuje obserwowalne zachowanie w przyjętej granicy, a kryterium brzmi: klient nie dostrzega żadnej nieuzgodnionej różnicy. Zmiana typu, zaokrąglenia, formatu czy wyjątku to zmiana kontraktu, którą robimy i zatwierdzamy osobno od ruchów strukturalnych, a nie "przy okazji".

**Efekt:** Zachowanie świadomie się zmienia w jednym punkcie: 64.35 anulowane 2 godziny przed seansem daje 29.18 zamiast 29.17, zatwierdzone w osobnym commicie. Format "0.00" zostaje, a naiwny krok 2 nie powinien trafić do repozytorium.

### Co widzimy

`RefundCalculator.refund` liczy zwrot na `double` - dokładnie jak w legacy: 100%, 50% albo 0%, minus 3.00, nie poniżej zera, zaokrąglenie `Math.round(x * 100) / 100.0`, format `%.2f`. Kontraktem jest także **format**: zawsze dwa miejsca po przecinku.

```java
refund = refund - 3.00;
if (refund < 0) {
    refund = 0;
}
refund = Math.round(refund * 100) / 100.0;
return String.format(Locale.ROOT, "%.2f", refund);
```

### Krok 1: czysta refaktoryzacja

**Zmiany:**

1. Łańcuch `if/else` wyboru udziału wydzielamy (Extract Method) do prywatnej statycznej metody `share(long minutesBeforeStart)` zwracającej `double`: 0, 1.0 albo 0.5.
2. Początek `refund` zastępuje jedno wyrażenie `ticketsPaid * share(minutesBeforeStart) - 3.00`; zaokrąglenie i format zostają bez zmian.

**Przed:**

```java
double refund;
if (minutesBeforeStart <= 0) {
    refund = 0;
} else if (minutesBeforeStart >= 24 * 60) {
    refund = ticketsPaid;
} else {
    refund = ticketsPaid * 0.5;
}
refund = refund - 3.00;
```

**Po:**

```java
public String refund(double ticketsPaid, long minutesBeforeStart) {
    double refund = ticketsPaid * share(minutesBeforeStart) - 3.00;
    if (refund < 0) {
        refund = 0;
    }
    refund = Math.round(refund * 100) / 100.0;
    return String.format(Locale.ROOT, "%.2f", refund);
}

private static double share(long minutesBeforeStart) {
    if (minutesBeforeStart <= 0) {
        return 0;
    }
    if (minutesBeforeStart >= 24 * 60) {
        return 1.0;
    }
    return 0.5;
}
```

**Uruchom:** `scripts/warsztat.sh test m7/s14` - wszystko zielone, łącznie z przypadkami brzegowymi (29.17 i 0.00).
**Co powiedzieć:** `x * 1.0 == x` w `double` - arytmetyka jest identyczna co do bitu. To jest refaktoryzacja.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m7/s14 0 1`

### Krok 2: "przy okazji" double na BigDecimal

**Zmiany:**

1. Pokazujemy naiwny ruch: `share` zmienia zwracany typ na `BigDecimal` (`ZERO`, `ONE`, `new BigDecimal("0.5")`), a potrącenie staje się stałą `FEE = new BigDecimal("3.00")`.
2. `refund` liczy całość na `BigDecimal`: `valueOf`, `multiply`, `subtract(FEE)`, `setScale(2, HALF_UP)`, `max(BigDecimal.ZERO)` i zwraca `toPlainString()`.
3. `Math.round(...)` i `String.format("%.2f", ...)` znikają - to właśnie dwa zmienione "przy okazji" elementy kontraktu.

**Przed:**

```java
public String refund(double ticketsPaid, long minutesBeforeStart) {
    double refund = ticketsPaid * share(minutesBeforeStart) - 3.00;
    if (refund < 0) {
        refund = 0;
    }
    refund = Math.round(refund * 100) / 100.0;
    return String.format(Locale.ROOT, "%.2f", refund);
}
```

**Po:**

```java
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class RefundCalculator {
    private static final BigDecimal FEE = new BigDecimal("3.00");

    public String refund(double ticketsPaid, long minutesBeforeStart) {
        BigDecimal refund = BigDecimal.valueOf(ticketsPaid)
                .multiply(share(minutesBeforeStart))
                .subtract(FEE)
                .setScale(2, RoundingMode.HALF_UP)
                .max(BigDecimal.ZERO);
        return refund.toPlainString();
    }

    private static BigDecimal share(long minutesBeforeStart) {
        if (minutesBeforeStart <= 0) {
            return BigDecimal.ZERO;
        }
        if (minutesBeforeStart >= 24 * 60) {
            return BigDecimal.ONE;
        }
        return new BigDecimal("0.5");
    }
}
```

(import `java.util.Locale` znika)

**Uruchom:** test zwykłych zwrotów zielony, ale `byTheWayStepChangedTwoThingsAtOnce` dokumentuje dwie zmiany: 64.35 zapłacone, anulowanie 2 h przed seansem daje 29.18 zamiast 29.17, a zwrot po starcie to "0" zamiast "0.00".
**Co powiedzieć:** krok wyglądał na porządki, a zmienił dwa elementy kontraktu. Pierwszy (grosz) można uzasadnić regułą domeny, drugi (format) to czysta regresja - paragon i mail pokażą "Zwrot: 0".
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m7/s14 1 2`

### Krok 3: świadoma decyzja

**Zmiany:**

1. W łańcuchu wywołań przestawiamy kolejność: `max(BigDecimal.ZERO)` przed `setScale(2, RoundingMode.HALF_UP)` - zero znów drukuje się jako "0.00".
2. Różnicę groszową (HALF_UP na `BigDecimal`) zatwierdzamy jako zmianę kontraktu: Javadoc z decyzją, nowe oczekiwanie w teście, osobny commit.

**Przed:**

```java
BigDecimal refund = BigDecimal.valueOf(ticketsPaid)
        .multiply(share(minutesBeforeStart))
        .subtract(FEE)
        .setScale(2, RoundingMode.HALF_UP)
        .max(BigDecimal.ZERO);
return refund.toPlainString();
```

**Po:**

```java
BigDecimal refund = BigDecimal.valueOf(ticketsPaid)
        .multiply(share(minutesBeforeStart))
        .subtract(FEE)
        .max(BigDecimal.ZERO)
        .setScale(2, RoundingMode.HALF_UP);
```

**Uruchom:** test zielony: `deliberateStepChangesOnlyTheApprovedRounding`.
**Co powiedzieć:** kryterium refaktoryzacji to "klient nie dostrzega żadnej **nieuzgodnionej** różnicy". Różnicę w groszach uzgodniliśmy, różnicy w formacie nie.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m7/s14 2 3`

### Rozwiązanie i uzasadnienie

`step3/RefundCalculator`: `BigDecimal` i HALF_UP zgodnie z regułą domeny, format bez zmian. Historia commitów: refaktoryzacja (krok 1), zmiana typu i reguły zaokrąglenia jako jawna zmiana kontraktu (krok 3). Krok 2 nie powinien trafić do repozytorium.

### Pułapki

- Test tylko na "okrągłych" kwotach - `double` i `BigDecimal` dają ten sam wynik i zmiana przechodzi niezauważona.
- `new BigDecimal(double)` zamiast `BigDecimal.valueOf(double)` - binarne rozwinięcie (64.349999...) i inny wynik zaokrąglenia.
- `BigDecimal.equals` porównuje skalę ("0" różni się od "0.00"), `compareTo` nie.
- Zmiana typu wyjątku, kolejności efektów albo formatu "bo i tak ruszamy ten kod".

### Pytanie do sali

Kto zatwierdza zmianę kontraktu o 1 grosz: programista, księgowość czy klient API?

## Scena s15. Wektor obserwowalnego zachowania - płatność za bilety

**Temat ze slajdów:** 2.1. Zachowanie widoczne z zewnątrz to więcej niż wynik metody
**Pakiet:** `pl.training.workshop.m7.s15_behaviourvector` · **Test:** `scripts/warsztat.sh test m7/s15`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Po "porządkach" kolegi `TicketCheckout.pay` wysyła mail z potwierdzeniem także klientowi z odrzuconą kartą, a test sprawdzający tylko wynik tego nie widzi. Wprowadzamy seam dla maili, naprawiamy regresję i dodajemy seam dla płatności, żeby test widział pełny wektor.

**Zasada:** Wektor obserwowalnego zachowania to wszystko, co klient może zauważyć: wynik, wyjątki (typ, komunikat, moment), stan po sukcesie i po błędzie, wywołania współpracowników z ich kolejnością, czas i granice. Test sprawdzający jeden wymiar przepuści regresję w pozostałych, dlatego granica kontraktu ma być świadomą decyzją, a nie skutkiem słabego testu.

**Efekt:** Test widzi wynik, wyjątek, maile i obciążenia karty w jednym dzienniku oraz status rezerwacji. Zachowanie świadomie się zmienia w kroku 2: przy odrzuconej karcie znika błędny mail o opłaceniu - to naprawa błędu, a nie refaktoryzacja, choć wynik metody pozostaje ten sam.

### Co widzimy

`TicketCheckout.pay` to kod **po** "porządkach" kolegi (Consolidate Duplicate Conditional Fragments): mail potwierdzający wysunięto za `if`, więc dostaje go także klient z odrzuconą kartą. Mailer i terminal są statyczne - z testu widać tylko wynik. `S15ResultOnlyTest` jest zielony dla każdego wariantu. Regresja przeszła.

```java
if (charged) {
    booking.markPaid();
} else {
    CinemaMailer.send(booking.email(), "Platnosc odrzucona " + booking.id());
}
CinemaMailer.send(booking.email(), "Bilety " + booking.id() + " oplacone: " + booking.amount());
return charged ? "OK" : "DECLINED";
```

Pokaż tabelę ze slajdu 2.1: wynik, wyjątki, stan, współpracownicy, czas, granice. Które z nich ten test widzi?

### Krok 1: seam dla maili - regresja staje się widoczna

**Zmiany:**

1. Powstaje nowy plik `Mailer.java`: interfejs z adnotacją `@FunctionalInterface` i metodą `void send(String to, String text)`.
2. W `TicketCheckout` dodajemy pole `Mailer mailer`, konstruktor z tym parametrem i konstruktor bezargumentowy delegujący do `this(CinemaMailer::send)` (Parameterize Constructor).
3. Oba statyczne wywołania `CinemaMailer.send(...)` w `pay` zamieniamy na `mailer.send(...)`. Logika bez zmian.

**Po (`Mailer.java`, nowy plik):**

```java
/** Seam dla efektu ubocznego "wysłany mail" - w teście lambda zapisująca do dziennika. */
@FunctionalInterface
public interface Mailer {
    void send(String to, String text);
}
```

**Przed (`TicketCheckout.java`):**

```java
public final class TicketCheckout {
    public String pay(Booking booking, String card) {
        ...
        boolean charged = CardTerminal.charge(card, booking.amount());
        if (charged) {
            booking.markPaid();
        } else {
            CinemaMailer.send(booking.email(), "Platnosc odrzucona " + booking.id());
        }
        CinemaMailer.send(booking.email(), "Bilety " + booking.id() + " oplacone: " + booking.amount());
        return charged ? "OK" : "DECLINED";
    }
}
```

**Po (`TicketCheckout.java`):**

```java
public final class TicketCheckout {
    private final Mailer mailer;

    public TicketCheckout() {
        this(CinemaMailer::send);
    }

    public TicketCheckout(Mailer mailer) {
        this.mailer = Objects.requireNonNull(mailer, "mailer");
    }

    public String pay(Booking booking, String card) {
        ...
        boolean charged = CardTerminal.charge(card, booking.amount());
        if (charged) {
            booking.markPaid();
        } else {
            mailer.send(booking.email(), "Platnosc odrzucona " + booking.id());
        }
        mailer.send(booking.email(), "Bilety " + booking.id() + " oplacone: " + booking.amount());
        return charged ? "OK" : "DECLINED";
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m7/s15` - zielony. `step1SeesTheRegressionThatResultOnlyTestMissed` dokumentuje, że po odrzuceniu karty idą dwa maile: "Platnosc odrzucona" i "Bilety B1 oplacone".
**Co powiedzieć:** kod się nie zmienił, zmieniło się to, co widzimy. Test z samym wynikiem nie mógł tego wykryć.
**Snapshot:** `step1/`  ·  **Różnica:** `scripts/warsztat.sh diff m7/s15 0 1`

### Krok 2: naprawa regresji pod ochroną testu

**Zmiany:**

1. Wysyłkę maila potwierdzającego przenosimy do gałęzi sukcesu, za `booking.markPaid()`.
2. Zmienna `charged` znika: wywołanie `CardTerminal.charge(...)` ląduje wprost w warunku `if`, a `return charged ? "OK" : "DECLINED"` rozbijamy na `return "OK"` w gałęzi sukcesu i `return "DECLINED"` po wysyłce maila o odrzuceniu.

**Przed:**

```java
boolean charged = CardTerminal.charge(card, booking.amount());
if (charged) {
    booking.markPaid();
} else {
    mailer.send(booking.email(), "Platnosc odrzucona " + booking.id());
}
mailer.send(booking.email(), "Bilety " + booking.id() + " oplacone: " + booking.amount());
return charged ? "OK" : "DECLINED";
```

**Po:**

```java
if (CardTerminal.charge(card, booking.amount())) {
    booking.markPaid();
    mailer.send(booking.email(), "Bilety " + booking.id() + " oplacone: " + booking.amount());
    return "OK";
}
mailer.send(booking.email(), "Platnosc odrzucona " + booking.id());
return "DECLINED";
```

**Uruchom:** test zielony: `fromStep2MailsAreCorrect`.
**Co powiedzieć:** to naprawa błędu, nie refaktoryzacja - przywracamy kontrakt sprzed "porządków". Wynik metody się nie zmienia, zmienia się efekt uboczny.
**Snapshot:** `step2/`  ·  **Różnica:** `scripts/warsztat.sh diff m7/s15 1 2`

### Krok 3: seam dla płatności i pełny wektor

**Zmiany:**

1. Powstaje nowy plik `PaymentGateway.java`: interfejs z adnotacją `@FunctionalInterface` i metodą `boolean charge(String card, Money amount)`.
2. W `TicketCheckout` dodajemy pole `PaymentGateway gateway` i drugi parametr konstruktora; konstruktor bezargumentowy przekazuje `CardTerminal::charge`.
3. W `pay` zamieniamy `CardTerminal.charge(...)` na `gateway.charge(...)`.
4. W teście oba fałszywe obiekty (mailer i bramka płatności) zapisują do **jednego** dziennika zdarzeń.

**Po (`PaymentGateway.java`, nowy plik):**

```java
import pl.training.workshop.shared.Money;

/** Seam dla efektu ubocznego "obciążenie karty". */
@FunctionalInterface
public interface PaymentGateway {
    boolean charge(String card, Money amount);
}
```

**Przed (`TicketCheckout.java`):**

```java
private final Mailer mailer;

public TicketCheckout() {
    this(CinemaMailer::send);
}

public TicketCheckout(Mailer mailer) {
    this.mailer = Objects.requireNonNull(mailer, "mailer");
}
...
if (CardTerminal.charge(card, booking.amount())) {
    booking.markPaid();
```

**Po (`TicketCheckout.java`):**

```java
private final Mailer mailer;
private final PaymentGateway gateway;

public TicketCheckout() {
    this(CinemaMailer::send, CardTerminal::charge);
}

public TicketCheckout(Mailer mailer, PaymentGateway gateway) {
    this.mailer = Objects.requireNonNull(mailer, "mailer");
    this.gateway = Objects.requireNonNull(gateway, "gateway");
}
...
if (gateway.charge(card, booking.amount())) {
    booking.markPaid();
```

**Uruchom:** test zielony: `step3ObservesTheFullVector` sprawdza wynik albo wyjątek (typ i komunikat), obciążenia i maile w jednej kolejności oraz status rezerwacji po operacji.
**Co powiedzieć:** jeden dziennik dla wszystkich współpracowników pokazuje kolejność: najpierw obciążenie, potem mail. Stan po błędzie (`NEW` po odrzuceniu) i brak efektów przy wyjątku też są częścią kontraktu.
**Snapshot:** `step3/`  ·  **Różnica:** `scripts/warsztat.sh diff m7/s15 2 3`

### Rozwiązanie i uzasadnienie

`step3/TicketCheckout` z dwoma seamami i test, który obserwuje pięć wymiarów wektora: wynik, wyjątek, efekty, kolejność efektów i stan. Granica kontraktu jest świadomą decyzją, a nie skutkiem zbyt słabego testu.

### Pułapki

- Test "zielony, bo nic nie sprawdza" - pokrycie linii 100%, a efekty uboczne niewidoczne.
- Osobne listy dla maili i obciążeń - kolejność między współpracownikami ginie.
- Sprawdzanie komunikatu wyjątku bez sprawdzenia, że nie było efektów przed wyjątkiem.
- Logi: jeśli ktoś je parsuje (alerty, audyt), też należą do wektora - wtedy potrzebny kolejny seam.

### Pytanie do sali

Które elementy wektora sprawdzają testy w Waszym najważniejszym module? Czego nie widzą?

## Proponowana kolejność pokazu

**Ścieżka krótka (~85 min):** model bezpieczeństwa i najczęstsze ruchy.

1. s15 Wektor obserwowalnego zachowania, kroki 1 i 3 (~10 min) - ustawia język na cały moduł
2. s01 Break Dependencies, kroki 1, 3 i 4 (~15 min)
3. s02 Extract Method Object (~12 min)
4. s07 Remove Arrowhead, krok 1 i 3 z naiwnym ruchem na żywo (~8 min)
5. s06 Introduce Parameter Object, kroki 1 i 3 (~8 min)
6. s14 Refaktoryzacja a zmiana kontraktu (~10 min)
7. s13 Remove God Class, kroki 1 i 3 (~20 min)

**Ścieżka pełna (~200 min):** kolejność slajdów modułu.

1. Model bezpieczeństwa: s15, s14 (~22 min)
2. Zależności i struktura: s01, s02, s03, s04, s05 (~69 min)
3. Sygnatury i warunki: s06, s07, s08, s09 (~40 min)
4. Klasy i API: s13, s10, s11, s12 (~58 min)

Po s05 i po s09 zrób przerwę na pytania. Sceny s03, s05, s09, s11 i s12 dobrze nadają się na samodzielną pracę uczestników, jeśli brakuje czasu na pokaz (treść zadań: katalog `zadania`, plik modułu 7).

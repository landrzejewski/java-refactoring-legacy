# Moduł 9. Od monolitu spaghetti do modularnego monolitu - warsztat CineLegacy: przewodnik prowadzącego

Sześć scen pokazuje, jak podzielić istniejący system na moduły bez przepisywania go i bez rozbijania na mikroserwisy. Pracujemy w jednej aplikacji z jedną bazą danych. Pierwsze pięć scen ćwiczy po jednej decyzji: podział pakietów, własność tabel, granice modeli, granicę transakcji i komunikację przez zdarzenia. Szósta składa je w kampanię na całym CineLegacy, chronioną tym samym golden masterem co stary system.

Moduł korzysta z pojęć projektowania sterowanego dziedziną (DDD): kontekst ograniczony, język opublikowany, warstwa antykorupcyjna, agregat, zdarzenie domenowe. Każde z nich jest tu odpowiedzią na konkretny problem w kodzie, a nie celem samym w sobie.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh list m9              # sceny modułu i ich kroki
scripts/warsztat.sh test m9/s01          # testy jednej sceny
scripts/warsztat.sh test m9              # wszystkie sceny modułu
scripts/warsztat.sh diff m9/s02 0 1      # co zmienia krok 1 względem start
scripts/warsztat.sh next m9/s01          # następny krok do start + podsumowanie zmian
scripts/warsztat.sh prev                 # krok wstecz (scena zapamiętana)
scripts/warsztat.sh reset m9/s01         # przywraca start z repozytorium
```

- Każda scena ma dwa rodzaje testów. Test równoważności pilnuje, że klient widzi to samo. Test architektury pokazuje, co naprawdę się zmieniło: kto od kogo zależy i kto zna którą tabelę.
- Mapę zależności rysuje `m9/tools/ModuleMap`, około stu linii bez żadnej biblioteki. Moduł to podkatalog wariantu sceny. W projekcie produkcyjnym użyj gotowych narzędzi: ArchUnit, Spring Modulith, osobnych modułów Maven lub Gradle albo systemu modułów Javy (JPMS).
- Przed każdą sceną narysuj na tablicy moduły i strzałki z pierwszego testu architektury. Po ostatnim kroku narysuj je ponownie.
- Testy opisujące stan `start` są pomijane, gdy w `start` leży już późniejszy krok. To zamierzone.

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Pakiet | Czas |
| --- | --- | --- | --- | --- |
| s01 | 9.3. Pakiety według biznesu, a nie według techniki; 9.3. API modułu mówi, co zrobić, a nie jak zapisać | 3 | `m9.s01_packagebymodule` | ~15 min |
| s02 | 9.6. Jedna baza danych też potrzebuje granic; 9.6. Wzorce modularności przy jednej bazie | 3 | `m9.s02_tableownership` | ~18 min |
| s03 | 9.5. Kontekst ograniczony: gdzie słowo ma jedno znaczenie; 9.5. Mapa kontekstów: kto od kogo zależy | 3 | `m9.s03_boundedcontexts` | ~18 min |
| s04 | 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność; 9.7. Agregat wyznacza granicę transakcji | 3 | `m9.s04_aggregate` | ~20 min |
| s05 | 9.8. Zdarzenia odwracają zależność między modułami; 9.8. Skrzynka nadawcza: nie zgub zdarzenia i nie policz go dwa razy | 3 | `m9.s05_domainevents` | ~20 min |
| s06 | 9.9. CineLegacy krok po kroku; 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes) | 4 | `m9.s06_modularmonolith` | ~35 min |

## Scena s01. Pakiety według modułów zamiast warstw technicznych

**Temat ze slajdów:** 9.3. Pakiety według biznesu, a nie według techniki; 9.3. API modułu mówi, co zrobić, a nie jak zapisać
**Pakiet:** `pl.training.workshop.m9.s01_packagebymodule` · **Test:** `scripts/warsztat.sh test m9/s01`
**Czas:** ~15 min

### W skrócie

**Co robimy:** Mała aplikacja kina ma pakiety `model`, `repository` i `service`. Przenosimy te same klasy do pakietów `repertoire`, `sales` i `loyalty`, a potem nadajemy każdemu z nich publiczne API i ukrywamy resztę.

**Zasada:** Pakiet powinien grupować to, co zmienia się razem. Podział na warstwy grupuje klasy podobne technicznie, więc jedna zmiana biznesowa dotyka każdego pakietu, a niemal każda klasa musi być publiczna. Podział na moduły biznesowe pozwala ukryć wnętrze i zobaczyć prawdziwe zależności.

**Efekt:** Sprzedaż zna trzy typy sąsiadów zamiast ich repozytoriów, a kompilator nie pozwala sięgnąć głębiej. Wyniki dla klienta są takie same.

### Co widzimy

W `start` strzałki między pakietami wyglądają porządnie: `service -> repository -> model`. Nie mówią jednak nic o biznesie. Tymczasem `SalesService` zmienia liczbę wolnych miejsc i sama nalicza punkty:

```java
public String sell(String screeningId, String email, int tickets) {
    Screening screening = screenings.find(screeningId);
    if (screening == null) {
        return "ERROR: no screening " + screeningId;
    }
    if (screening.freeSeats() < tickets) {
        return "ERROR: only " + screening.freeSeats() + " seats left";
    }
    screenings.save(screening.withFreeSeats(screening.freeSeats() - tickets));
    Money total = screening.price().times(tickets);
    if (tickets >= 10) {
        total = total.minus(total.percent(10));
    }
    sales.add(new Sale(screeningId, email, tickets, total));
    int earned = total.amount().intValue() / 10;
    loyalty.save(email, loyalty.find(email) + earned);
    return "SOLD " + screening.title() + " x" + tickets + " " + total + ", points +" + earned;
}
```

Reguła „punkt za każde pełne 10 zł” należy do programu lojalnościowego, ale mieszka w sprzedaży. Nic przed tym nie chroni, bo repozytoria muszą być publiczne, skoro serwisy leżą w innym pakiecie.

### Krok 1: te same klasy w pakietach biznesowych

**Zmiany:**

1. Klasy przenosimy narzędziem IDE (Move Class, F6): `Screening`, `ScreeningRepository` i `RepertoireService` do `repertoire`; `Sale`, `SaleRepository` i `SalesService` do `sales`; `LoyaltyRepository` i `LoyaltyService` do `loyalty`.
2. Treść metod się nie zmienia. Zmieniają się tylko pakiety i importy, dlatego ten krok może być osobnym, łatwym do przejrzenia commitem.
3. Importy w `SalesService` zaczynają pokazywać problem: sprzedaż używa repozytoriów dwóch innych modułów.

**Przed (`service/SalesService.java`, importy):**

```java
import pl.training.workshop.m9.s01_packagebymodule.start.model.Sale;
import pl.training.workshop.m9.s01_packagebymodule.start.model.Screening;
import pl.training.workshop.m9.s01_packagebymodule.start.repository.LoyaltyRepository;
import pl.training.workshop.m9.s01_packagebymodule.start.repository.SaleRepository;
import pl.training.workshop.m9.s01_packagebymodule.start.repository.ScreeningRepository;
import pl.training.workshop.shared.Money;
```

**Po (`sales/SalesService.java`, importy):**

```java
import pl.training.workshop.m9.s01_packagebymodule.step1.loyalty.LoyaltyRepository;
import pl.training.workshop.m9.s01_packagebymodule.step1.repertoire.Screening;
import pl.training.workshop.m9.s01_packagebymodule.step1.repertoire.ScreeningRepository;
import pl.training.workshop.shared.Money;
```

**Uruchom:** `scripts/warsztat.sh test m9/s01` - 24 testy zielone.
**Co powiedzieć:** przeniesienie plików niczego jeszcze nie naprawia, ale ujawnia prawdę. W układzie warstwowym import repozytorium był normą, a w układzie modułowym jest sygnałem, że ktoś sięga do cudzego wnętrza.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m9/s01 0 1`

### Krok 2: każdy moduł dostaje publiczne API

**Zmiany:**

1. `RepertoireService` i `LoyaltyService` stają się klasami wejściowymi modułów: `Repertoire` i `Loyalty`. Dochodzą do nich operacje, których potrzebuje sprzedaż: `offer`, `takeSeats`, `award`.
2. Reguła naliczania punktów przechodzi do `Loyalty.award` (Move Method), czyli do modułu, który jest jej właścicielem.
3. Repertuar nie oddaje swojego `Screening`, tylko mały rekord `ScreeningOffer` z danymi potrzebnymi do sprzedaży.
4. `Sales` prosi sąsiadów o wykonanie operacji, zamiast zmieniać ich dane.

**Przed (`sales/SalesService.java`):**

```java
public String sell(String screeningId, String email, int tickets) {
    Screening screening = screenings.find(screeningId);
    if (screening == null) {
        return "ERROR: no screening " + screeningId;
    }
    if (screening.freeSeats() < tickets) {
        return "ERROR: only " + screening.freeSeats() + " seats left";
    }
    screenings.save(screening.withFreeSeats(screening.freeSeats() - tickets));
    Money total = screening.price().times(tickets);
    if (tickets >= 10) {
        total = total.minus(total.percent(10));
    }
    sales.add(new Sale(screeningId, email, tickets, total));
    int earned = total.amount().intValue() / 10;
    loyalty.save(email, loyalty.find(email) + earned);
    return "SOLD " + screening.title() + " x" + tickets + " " + total + ", points +" + earned;
}
```

**Po (`sales/Sales.java`):**

```java
public String sell(String screeningId, String email, int tickets) {
    ScreeningOffer offer = repertoire.offer(screeningId);
    if (offer == null) {
        return "ERROR: no screening " + screeningId;
    }
    if (offer.freeSeats() < tickets) {
        return "ERROR: only " + offer.freeSeats() + " seats left";
    }
    repertoire.takeSeats(screeningId, tickets);
    Money total = offer.price().times(tickets);
    if (tickets >= 10) {
        total = total.minus(total.percent(10));
    }
    sales.add(new Sale(screeningId, email, tickets, total));
    int earned = loyalty.award(email, total);
    return "SOLD " + offer.title() + " x" + tickets + " " + total + ", points +" + earned;
}
```

**Po (`repertoire/Repertoire.java`):**

```java
public ScreeningOffer offer(String screeningId) {
    Screening screening = screenings.find(screeningId);
    return screening == null ? null
            : new ScreeningOffer(screening.title(), screening.price(), screening.freeSeats());
}

public void takeSeats(String screeningId, int seats) {
    Screening screening = screenings.find(screeningId);
    screenings.save(screening.withFreeSeats(screening.freeSeats() - seats));
}
```

**Po (`loyalty/Loyalty.java`):**

```java
public int award(String email, Money spent) {
    int earned = spent.amount().intValue() / 10;
    points.save(email, points.find(email) + earned);
    return earned;
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s01`
**Co powiedzieć:** granica odpowiedzialności przebiega tam, gdzie podejmuje się decyzję. Sprzedaż decyduje o cenie, repertuar o miejscach, program lojalnościowy o punktach. Operacja `award` mówi, co ma się stać, a nie jak to zapisać.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m9/s01 1 2`

### Krok 3: wnętrze modułu znika z widoku

**Zmiany:**

1. Repozytoria i rekordy `Screening` oraz `Sale` tracą słowo `public`. Od tej chwili widzi je tylko własny pakiet.
2. Moduł sam tworzy swoje repozytorium, więc `CinemaApp` łączy już tylko trzy publiczne klasy.
3. `S01ArchitectureTest` zapisuje listę dozwolonych zależności. Każda nowa wymaga zmiany testu, czyli świadomej decyzji.

**Przed (`CinemaApp.java`):**

```java
private final Repertoire repertoire = new Repertoire(new ScreeningRepository());

private final Loyalty loyalty = new Loyalty(new LoyaltyRepository());

private final Sales sales = new Sales(repertoire, loyalty, new SaleRepository());
```

**Po (`CinemaApp.java`):**

```java
private final Repertoire repertoire = new Repertoire();

private final Loyalty loyalty = new Loyalty();

private final Sales sales = new Sales(repertoire, loyalty);
```

**Przed (`loyalty/LoyaltyRepository.java`):**

```java
public final class LoyaltyRepository {
    private final Map<String, Integer> points = new HashMap<>();

    public int find(String email) {
        return points.getOrDefault(email, 0);
    }

    public void save(String email, int value) {
        points.put(email, value);
    }
}
```

**Po (`loyalty/LoyaltyRepository.java`):**

```java
final class LoyaltyRepository {
    private final Map<String, Integer> points = new HashMap<>();

    int find(String email) {
        return points.getOrDefault(email, 0);
    }

    void save(String email, int value) {
        points.put(email, value);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s01`
**Co powiedzieć:** to najtańsza granica, jaką mamy. Nie wymaga frameworka ani osobnego wdrożenia, a kompilator pilnuje jej przy każdym budowaniu. Dopiero teraz można zmienić repozytorium bez pytania innych zespołów.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m9/s01 2 3`

### Rozwiązanie i uzasadnienie

Moduł ma jedno wejście, ukryte wnętrze i listę dozwolonych zależności. Warstwy nie znikają: w większym module `domain`, `application` i `infrastructure` mogą być jego podpakietami. Zmienia się kolejność podziału: najpierw biznes, potem technika.

### Pułapki

- Pakiet `common` albo `shared`, do którego trafia wszystko, co nie pasuje gdzie indziej. Po roku zależą od niego wszyscy.
- API modułu, które ma tyle metod, ile repozytorium. To nadal dostęp do tabeli, tylko pod inną nazwą.
- Podział według rzeczowników („moduł Klient”), a nie według obszarów decyzji. Klient występuje prawie w każdym module, w każdym z innego powodu.
- Widoczność pakietowa w Javie nie obejmuje podpakietów. Gdy moduł urośnie, potrzebny będzie test architektury, JPMS albo osobny moduł Maven.

### Pytanie do sali

Weźcie ostatnią zmianę biznesową z Waszego projektu. Ilu pakietów dotknęła? Ilu by dotknęła przy podziale na moduły?

## Scena s02. Jedna baza danych, jeden właściciel tabeli

**Temat ze slajdów:** 9.6. Jedna baza danych też potrzebuje granic; 9.6. Wzorce modularności przy jednej bazie
**Pakiet:** `pl.training.workshop.m9.s02_tableownership` · **Test:** `scripts/warsztat.sh test m9/s02`
**Czas:** ~18 min

### W skrócie

**Co robimy:** Trzy moduły nie mają między sobą ani jednego importu, a mimo to nie da się ich zmieniać osobno, bo piszą do tych samych tabel. Najpierw porządkujemy zapis, potem odczyt, a na końcu dzielimy bazę na schematy.

**Zasada:** We wspólnej bazie granicą modułu jest **własność tabeli**. Dokładnie jeden moduł może ją zmieniać i znać jej kolumny. Pozostałe proszą go o operację albo czytają dane, które opublikował. Nie trzeba do tego dzielić bazy na kilka serwerów.

**Efekt:** Każdą tabelę zna jeden moduł, a próba użycia cudzej kończy się błędem. Zmiana kolumny w `bookings` przestaje zagrażać raportom.

### Co widzimy

Test architektury pokazuje zero zależności między pakietami w `start`. Druga mapa, kto dotyka której tabeli, wygląda inaczej:

| Moduł | `bookings` | `loyalty_points` |
| --- | --- | --- |
| sales | odczyt i zapis | **zapis** |
| loyalty | **odczyt i zapis** | odczyt i zapis |
| reporting | **odczyt** | - |

Sprzedaż sama nalicza punkty w cudzej tabeli:

```java
public String pay(String bookingId) {
    Row booking = database.table("bookings").find(bookingId);
    if (!"NEW".equals(booking.text("status"))) {
        return "ERROR: " + booking.text("status");
    }
    booking.set("status", "PAID");
    // sprzedaż zna regułę naliczania punktów i pisze do tabeli programu lojalnościowego
    Row account = database.table("loyalty_points").findOrCreate(booking.text("email"));
    account.set("points", account.number("points") + booking.number("amount") / 10);
    return "PAID " + booking.number("amount");
}
```

Program lojalnościowy zmienia kwotę i status cudzej rezerwacji:

```java
public String payWithPoints(String bookingId) {
    Row booking = database.table("bookings").find(bookingId);
    if (!"NEW".equals(booking.text("status"))) {
        return "ERROR: " + booking.text("status");
    }
    Row account = database.table("loyalty_points").findOrCreate(booking.text("email"));
    if (account.number("points") < FREE_TICKET) {
        return "ERROR: not enough points";
    }
    account.set("points", account.number("points") - FREE_TICKET);
    // program lojalnościowy sam zmienia kwotę i status cudzej rezerwacji
    booking.set("amount", 0).set("status", "PAID");
    return "PAID WITH POINTS";
}
```

Reguła „opłacić można tylko nową rezerwację” istnieje więc w dwóch modułach, a żadne narzędzie nie pokaże, że są od siebie zależne.

### Krok 1: do tabeli pisze tylko właściciel

**Zmiany:**

1. `Loyalty` dostaje operacje `award` i `spendForFreeTicket`. Tylko one zmieniają tabelę `loyalty_points`.
2. `payWithPoints` przechodzi z programu lojalnościowego do sprzedaży (Move Method), bo to sprzedaż odpowiada za status rezerwacji.
3. `Sales` dostaje `Loyalty` w konstruktorze. Ukryta zależność przez bazę zamienia się w jawny import.

**Przed (`sales/Sales.java`):**

```java
public String pay(String bookingId) {
    Row booking = database.table("bookings").find(bookingId);
    if (!"NEW".equals(booking.text("status"))) {
        return "ERROR: " + booking.text("status");
    }
    booking.set("status", "PAID");
    // sprzedaż zna regułę naliczania punktów i pisze do tabeli programu lojalnościowego
    Row account = database.table("loyalty_points").findOrCreate(booking.text("email"));
    account.set("points", account.number("points") + booking.number("amount") / 10);
    return "PAID " + booking.number("amount");
}
```

**Po (`sales/Sales.java`):**

```java
public String pay(String bookingId) {
    Row booking = database.table("bookings").find(bookingId);
    if (!"NEW".equals(booking.text("status"))) {
        return "ERROR: " + booking.text("status");
    }
    booking.set("status", "PAID");
    loyalty.award(booking.text("email"), booking.number("amount"));
    return "PAID " + booking.number("amount");
}

public String payWithPoints(String bookingId) {
    Row booking = database.table("bookings").find(bookingId);
    if (!"NEW".equals(booking.text("status"))) {
        return "ERROR: " + booking.text("status");
    }
    if (!loyalty.spendForFreeTicket(booking.text("email"))) {
        return "ERROR: not enough points";
    }
    booking.set("amount", 0).set("status", "PAID");
    return "PAID WITH POINTS";
}
```

**Przed (`loyalty/Loyalty.java`):**

```java
public String payWithPoints(String bookingId) {
    Row booking = database.table("bookings").find(bookingId);
    if (!"NEW".equals(booking.text("status"))) {
        return "ERROR: " + booking.text("status");
    }
    Row account = database.table("loyalty_points").findOrCreate(booking.text("email"));
    if (account.number("points") < FREE_TICKET) {
        return "ERROR: not enough points";
    }
    account.set("points", account.number("points") - FREE_TICKET);
    // program lojalnościowy sam zmienia kwotę i status cudzej rezerwacji
    booking.set("amount", 0).set("status", "PAID");
    return "PAID WITH POINTS";
}
```

**Po (`loyalty/Loyalty.java`):**

```java
public void award(String email, int spent) {
    account(email).set("points", points(email) + spent / 10);
}

public boolean spendForFreeTicket(String email) {
    if (points(email) < FREE_TICKET) {
        return false;
    }
    account(email).set("points", points(email) - FREE_TICKET);
    return true;
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s02` - 24 testy zielone.
**Co powiedzieć:** liczba zależności w kodzie wzrosła z zera do jednej i to jest postęp. Wcześniej też istniała, tylko nikt jej nie widział. Zapis porządkujemy pierwszy, bo to on psuje dane.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m9/s02 0 1`

### Krok 2: także odczyt idzie przez właściciela

**Zmiany:**

1. Sprzedaż publikuje odczyt `paidBookings()`, który zwraca rekordy `PaidBooking` z dwoma polami.
2. `Reports` korzysta z tego odczytu zamiast z tabeli. Nie zna już nazw kolumn ani wartości statusu.

**Przed (`reporting/Reports.java`):**

```java
public String revenue() {
    int count = 0;
    int sum = 0;
    for (Row booking : database.table("bookings").all()) {
        if ("PAID".equals(booking.text("status"))) {
            count++;
            sum += booking.number("amount");
        }
    }
    return count + " paid, revenue " + sum;
}
```

**Po (`reporting/Reports.java`):**

```java
public String revenue() {
    List<PaidBooking> paid = sales.paidBookings();
    int sum = paid.stream().mapToInt(PaidBooking::amount).sum();
    return paid.size() + " paid, revenue " + sum;
}
```

**Po (`sales/Sales.java`, nowa metoda):**

```java
public List<PaidBooking> paidBookings() {
    List<PaidBooking> paid = new ArrayList<>();
    for (Row booking : database.table("bookings").all()) {
        if ("PAID".equals(booking.text("status"))) {
            paid.add(new PaidBooking(booking.text("id"), booking.number("amount")));
        }
    }
    return paid;
}
```

**Po (nowy plik `sales/PaidBooking.java`):**

```java
/** Opublikowany odczyt sprzedaży: tyle o opłaconej rezerwacji wolno wiedzieć innym modułom. */
public record PaidBooking(String bookingId, int amount) {
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s02`
**Co powiedzieć:** `PaidBooking` to kontrakt, a tabela to szczegół. Przy dużych raportach wołanie metody może być za wolne. Wtedy właściciel publikuje widok SQL albo osobną tabelę odczytową. Zasada się nie zmienia: kształt danych obiecuje właściciel, a nie ten, kto czyta.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m9/s02 1 2`

### Krok 3: schemat dla każdego modułu

**Zmiany:**

1. Powstaje `Schema`: fragment wspólnej bazy z listą tabel jednego modułu. Próba użycia innej tabeli rzuca wyjątek z czytelnym komunikatem.
2. Moduły dostają w konstruktorze `Schema` zamiast `Database`. Baza jest nadal jedna, a tabele mają przedrostek modułu.
3. Uprawnienia przydziela `CinemaApp`, czyli jedno miejsce składania aplikacji.

**Przed (`CinemaApp.java`):**

```java
private final Loyalty loyalty = new Loyalty(database);

private final Sales sales = new Sales(database, loyalty);
```

**Po (`CinemaApp.java`):**

```java
private final Loyalty loyalty = new Loyalty(new Schema(database, "loyalty", "loyalty_points"));

private final Sales sales = new Sales(new Schema(database, "sales", "bookings"), loyalty);
```

**Po (nowy plik `Schema.java`):**

```java
public final class Schema {
    private final Database database;
    private final String module;
    private final Set<String> tables;

    public Schema(Database database, String module, String... tables) {
        this.database = database;
        this.module = module;
        this.tables = Set.of(tables);
    }

    public Database.Table table(String name) {
        if (!tables.contains(name)) {
            throw new IllegalStateException("module " + module + " does not own table " + name);
        }
        return database.table(module + "." + name);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s02`
**Co powiedzieć:** w prawdziwej bazie to osobny schemat i osobny użytkownik dla każdego modułu. Jedna transakcja nadal może objąć kilka schematów, więc nie płacimy ceny systemu rozproszonego, a granica jest pilnowana przez samą bazę.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m9/s02 2 3`

### Rozwiązanie i uzasadnienie

Kolejność ma znaczenie: najpierw zapis, potem odczyt, na końcu uprawnienia. Po każdym kroku system działa i można przerwać pracę. Gdyby kiedyś moduł miał dostać własną bazę, najtrudniejsza część byłaby już zrobiona.

### Pułapki

- Klucze obce między schematami modułów. Pilnują spójności, ale wiążą migracje i kolejność usuwania danych. Na granicy modułu zwykle wystarcza identyfikator bez klucza obcego.
- Zapytanie z `JOIN` przez tabele kilku modułów, ukryte w raporcie albo w narzędziu analitycznym. Test architektury kodu go nie zobaczy, a uprawnienia w bazie tak.
- Wyzwalacze i procedury składowane, które piszą do cudzych tabel.
- Zakaz odczytu bez alternatywy. Jeśli właściciel nie publikuje potrzebnych danych, ktoś obejdzie regułę.

### Pytanie do sali

Którą tabelę w Waszym systemie zmienia najwięcej modułów? Kto powinien być jej właścicielem i skąd to wiecie?

## Scena s03. Konteksty ograniczone - trzy znaczenia słowa „seans”

**Temat ze slajdów:** 9.5. Kontekst ograniczony: gdzie słowo ma jedno znaczenie; 9.5. Mapa kontekstów: kto od kogo zależy
**Pakiet:** `pl.training.workshop.m9.s03_boundedcontexts` · **Test:** `scripts/warsztat.sh test m9/s03`
**Czas:** ~18 min

### W skrócie

**Co robimy:** Jedna klasa `Screening` służy repertuarowi, sprzedaży i rozliczeniom z dystrybutorem. Dajemy każdemu obszarowi własny model, a potem ustalamy, kto jest źródłem danych i jak inni je tłumaczą.

**Zasada:** **Kontekst ograniczony** to obszar, w którym słowa i modele mają jedno znaczenie. To samo słowo w innym kontekście może znaczyć co innego i wtedy zasługuje na osobny model. Na granicy kontekstów model się **tłumaczy**, a nie współdzieli.

**Efekt:** Sprzedaż mówi o cenie i dopłacie, rozliczenia o dystrybutorze i tytule z umowy, repertuar o plakacie. Zmiana w jednym obszarze nie wymaga uzgodnień z pozostałymi.

### Co widzimy

`start/model/Screening` ma pola trzech działów i dwie reguły, które nie mają ze sobą nic wspólnego. Najciekawsza jest flaga `special`:

```java
public boolean isSpecial() {
    return row.special();
}

public Money price(int seatRow) {
    Money price = switch (row.format()) {
        case "2D" -> Money.of("25.00");
        case "3D" -> Money.of("32.00");
        default -> Money.of("40.00");
    };
    if (seatRow >= row.vipFromRow()) {
        price = price.plus(Money.of("10.00"));
    }
    return isSpecial() ? price.plus(Money.of("5.00")) : price;
}

public int distributorPercent() {
    if (isSpecial() || row.week() == 1) {
        return 50;
    }
    return row.week() == 2 ? 40 : 35;
}
```

Dla repertuaru `special` oznacza spotkanie z gościem, dla sprzedaży dopłatę 5 zł, a dla rozliczeń stałą stawkę 50%. Gdy marketing zechce pokaz z gościem bez dopłaty, trzeba będzie rozplątać trzy znaczenia jednego słowa.

### Krok 1: własne modele sprzedaży i rozliczeń

**Zmiany:**

1. W sprzedaży powstaje `PricedScreening` z ceną bazową, progiem VIP i dopłatą. Reguła `price` przechodzi do niego ze wspólnej klasy.
2. W rozliczeniach powstaje `LicensedScreening` z dystrybutorem, tytułem z umowy i tygodniem licencji. Przechodzi do niego `distributorPercent`.
3. Każdy moduł ma małą metodę tłumaczącą (`priced`, `licensed`), która zamienia wspólny `Screening` na własny model. Wspólna klasa traci obie reguły.

**Przed (`sales/Sales.java`):**

```java
public String ticketPrice(String screeningId, int row) {
    Screening screening = new Screening(ScreeningTable.find(screeningId));
    return screening.price(row).toString();
}
```

**Po (`sales/Sales.java`):**

```java
public String ticketPrice(String screeningId, int row) {
    return priced(new Screening(ScreeningTable.find(screeningId))).priceFor(row).toString();
}

private static PricedScreening priced(Screening screening) {
    Money basePrice = switch (screening.format()) {
        case "2D" -> Money.of("25.00");
        case "3D" -> Money.of("32.00");
        default -> Money.of("40.00");
    };
    return new PricedScreening(basePrice, screening.vipFromRow(),
            screening.isSpecial() ? Money.of("5.00") : Money.ZERO);
}
```

**Po (nowy plik `sales/PricedScreening.java`):**

```java
/** Seans w języku sprzedaży: ma cenę, próg miejsc VIP i dopłatę za wydarzenie. */
record PricedScreening(Money basePrice, int vipFromRow, Money eventSurcharge) {
    Money priceFor(int seatRow) {
        Money price = seatRow >= vipFromRow ? basePrice.plus(Money.of("10.00")) : basePrice;
        return price.plus(eventSurcharge);
    }
}
```

**Przed (`settlement/Settlements.java`):**

```java
public String settle(String screeningId, Money revenue) {
    Screening screening = new Screening(ScreeningTable.find(screeningId));
    String title = screening.originalTitle() != null ? screening.originalTitle() : screening.title();
    return screening.distributor() + ": " + title + " " + revenue.percent(screening.distributorPercent());
}
```

**Po (`settlement/Settlements.java`):**

```java
public String settle(String screeningId, Money revenue) {
    LicensedScreening screening = licensed(new Screening(ScreeningTable.find(screeningId)));
    return screening.distributor() + ": " + screening.contractTitle() + " "
            + screening.distributorShare(revenue);
}

private static LicensedScreening licensed(Screening screening) {
    String contractTitle = screening.originalTitle() != null ? screening.originalTitle() : screening.title();
    return new LicensedScreening(screening.distributor(), contractTitle, screening.week(), screening.isSpecial());
}
```

**Po (nowy plik `settlement/LicensedScreening.java`):**

```java
/** Seans w języku rozliczeń: ma dystrybutora, tytuł z umowy i tydzień licencji. Nie wie nic o sali ani cenie. */
record LicensedScreening(String distributor, String contractTitle, int week, boolean flatRate) {
    Money distributorShare(Money revenue) {
        return revenue.percent(sharePercent());
    }

    private int sharePercent() {
        if (flatRate || week == 1) {
            return 50;
        }
        return week == 2 ? 40 : 35;
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s03` - 39 testów zielonych.
**Co powiedzieć:** nowe nazwy pochodzą z rozmów z ludźmi: księgowość mówi „tytuł z umowy”, kasa mówi „dopłata”. Wieloznaczne `special` zostaje tylko w metodach tłumaczących, gdzie dostaje właściwe znaczenie.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m9/s03 0 1`

### Krok 2: wspólna klasa znika

**Zmiany:**

1. Repertuar też dostaje swój model, `ProgrammeEntry`, który umie wypisać plakat.
2. Każdy moduł tworzy swój model bezpośrednio z wiersza tabeli. Nikt nie używa już wspólnej klasy `Screening`, więc usuwamy ją razem z pakietem `model`.

**Przed (`repertoire/Repertoire.java`):**

```java
public String poster(String screeningId) {
    Screening screening = new Screening(ScreeningTable.find(screeningId));
    return screening.title() + ", " + screening.hall() + ", " + screening.format()
            + (screening.isSpecial() ? ", spotkanie z gościem" : "");
}
```

**Po (`repertoire/Repertoire.java`):**

```java
public String poster(String screeningId) {
    return entry(ScreeningTable.find(screeningId)).poster();
}

private static ProgrammeEntry entry(ScreeningRow row) {
    return new ProgrammeEntry(row.title(), row.hall(), row.format(), row.special());
}
```

**Po (nowy plik `repertoire/ProgrammeEntry.java`):**

```java
/** Seans w języku repertuaru: pozycja programu, którą widać na plakacie. */
record ProgrammeEntry(String title, String hall, String format, boolean guestVisit) {
    String poster() {
        return title + ", " + hall + ", " + format + (guestVisit ? ", spotkanie z gościem" : "");
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s03`
**Co powiedzieć:** modele są niezależne, ale wszyscy czytają tę samą szeroką tabelę. To stan przejściowy i znamy już ten problem ze sceny s02: tabela nie ma właściciela.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m9/s03 1 2`

### Krok 3: język opublikowany i warstwa antykorupcyjna

**Zmiany:**

1. Repertuar zostaje właścicielem tabeli `screenings` i publikuje rekord `ScreeningDetails`. To **język opublikowany**: stabilny kontrakt dla innych kontekstów. Zamiast `special` jest w nim `guestVisit`.
2. Sprzedaż i rozliczenia dostają po jednej klasie tłumaczącej: `ScreeningTranslator` i `LicenceTranslator`. To ich **warstwy antykorupcyjne**, czyli jedyne miejsca, które znają kształt cudzych danych.
3. Decyzja „pokaz z gościem ma dopłatę” jest zapisana w sprzedaży, a „pokaz z gościem rozliczamy stałą stawką” w rozliczeniach.

**Przed (`sales/Sales.java`):**

```java
public String ticketPrice(String screeningId, int row) {
    return priced(ScreeningTable.find(screeningId)).priceFor(row).toString();
}

private static PricedScreening priced(ScreeningRow row) {
    Money basePrice = switch (row.format()) {
        case "2D" -> Money.of("25.00");
        case "3D" -> Money.of("32.00");
        default -> Money.of("40.00");
    };
    return new PricedScreening(basePrice, row.vipFromRow(), row.special() ? Money.of("5.00") : Money.ZERO);
}
```

**Po (`sales/Sales.java`):**

```java
public String ticketPrice(String screeningId, int row) {
    return ScreeningTranslator.toPriced(repertoire.details(screeningId)).priceFor(row).toString();
}
```

**Po (nowy plik `sales/ScreeningTranslator.java`):**

```java
/** Warstwa antykorupcyjna sprzedaży: jedyne miejsce, które zna kształt danych repertuaru. */
final class ScreeningTranslator {
    private ScreeningTranslator() {
    }

    static PricedScreening toPriced(ScreeningDetails details) {
        Money basePrice = switch (details.format()) {
            case "2D" -> Money.of("25.00");
            case "3D" -> Money.of("32.00");
            default -> Money.of("40.00");
        };
        return new PricedScreening(basePrice, details.vipFromRow(),
                details.guestVisit() ? Money.of("5.00") : Money.ZERO);
    }
}
```

**Po (nowy plik `settlement/LicenceTranslator.java`):**

```java
/** Warstwa antykorupcyjna rozliczeń: tu zapada decyzja, że pokaz z gościem rozliczamy stałą stawką. */
final class LicenceTranslator {
    private LicenceTranslator() {
    }

    static LicensedScreening toLicensed(ScreeningDetails details) {
        String contractTitle = details.originalTitle() != null ? details.originalTitle() : details.title();
        return new LicensedScreening(details.distributor(), contractTitle, details.week(), details.guestVisit());
    }
}
```

**Po (`repertoire/Repertoire.java`, nowa metoda):**

```java
public ScreeningDetails details(String screeningId) {
    ScreeningRow row = ScreeningTable.find(screeningId);
    return new ScreeningDetails(row.title(), row.originalTitle(), row.format(), row.vipFromRow(),
            row.distributor(), row.week(), row.special());
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s03`
**Co powiedzieć:** test `S03ContextMapTest` jest mapą kontekstów zapisaną w kodzie: repertuar jest dostawcą, a sprzedaż i rozliczenia odbiorcami. Jeśli repertuar zmieni nazwę pola, poprawiamy dwie klasy tłumaczące, a nie reguły cen.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m9/s03 2 3`

### Rozwiązanie i uzasadnienie

Zamiast jednej klasy z polami trzech działów mamy trzy małe modele i jeden kontrakt. Kodu jest trochę więcej, ale każda reguła ma właściciela. To podobna decyzja jak w m3/s02: dwie rzeczy wyglądają tak samo, ale zmieniają się z różnych powodów.

### Pułapki

- Osobny model dla każdej klasy. Kontekst jest duży: ma własny język, reguły i zwykle własnych ekspertów. Nie tworzymy go dla jednego pola.
- Kontekst utożsamiany z tabelą albo ekranem. Granicę wyznacza znaczenie słów i powód zmiany.
- Opublikowanie całego modelu wewnętrznego jako kontraktu. Wtedy każda zmiana wewnątrz znowu dotyczy wszystkich.
- Warstwa antykorupcyjna między kontekstami o prawie identycznym języku. Prosty rekord wystarczy.

### Pytanie do sali

Jakie słowo w Waszej firmie znaczy co innego w dwóch działach? Czy w kodzie ma jeden model, czy dwa?

## Scena s04. Agregat i granica transakcji - miejsce sprzedane raz

**Temat ze slajdów:** 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność; 9.7. Agregat wyznacza granicę transakcji
**Pakiet:** `pl.training.workshop.m9.s04_aggregate` · **Test:** `scripts/warsztat.sh test m9/s04`
**Czas:** ~20 min

### W skrócie

**Co robimy:** Trzech reguł o miejscach pilnują osobno kasa, sklep internetowy i anulowanie. Zbieramy je w jednym obiekcie, rozcinamy graf obiektów na dwa agregaty i zabezpieczamy zapis przed równoczesną zmianą.

**Zasada:** **Agregat** to grupa danych, która musi być spójna po każdej operacji. Zmienia się ją tylko przez jeden obiekt, zwany korzeniem. Jedna transakcja zmienia jeden agregat, a do innych agregatów odwołujemy się przez identyfikator. Wielkość agregatu wyznaczają niezmienniki, a nie relacje w bazie.

**Efekt:** Reguły są w jednym miejscu, a dwie osoby nie kupią tego samego miejsca, nawet jeśli klikną w tej samej chwili.

### Co widzimy

`Screening` w `start` oddaje swoje żywe kolekcje, więc każdy klient sam sprawdza reguły i sam zmienia dane. Kasa i sklep mają dwie różnie napisane kopie tego samego:

```java
String reserve(String id, String customer, List<String> seats) {
    for (String seat : seats) {
        boolean exists = seat.charAt(0) < 'A' + screening.getSeatsPerRow()
                && Integer.parseInt(seat.substring(1)) <= screening.getRows();
        if (!exists) {
            // miejsca dodane przed chwilą trzeba ręcznie wycofać
            screening.getTaken().removeAll(seats.subList(0, seats.indexOf(seat)));
            return "ERROR: no such seat " + seat;
        }
        if (!screening.getTaken().add(seat)) {
            screening.getTaken().removeAll(seats.subList(0, seats.indexOf(seat)));
            return "ERROR: seat taken " + seat;
        }
    }
    long already = screening.getReservations().stream()
            .filter(reservation -> reservation.customer().equals(customer))
            .mapToLong(reservation -> reservation.seats().size())
            .sum();
    if (already + seats.size() > 6) {
        screening.getTaken().removeAll(seats);
        return "ERROR: limit 6 seats";
    }
    screening.getReservations().add(new Reservation(id, screening, customer, seats));
    return id + " " + String.join(",", seats);
}
```

Sklep najpierw zajmuje miejsca, a gdy coś się nie uda, ręcznie je zwalnia. Wystarczy nowy kanał sprzedaży, który zapomni o wycofaniu, i miejsca znikną z puli.

### Krok 1: korzeń agregatu pilnuje reguł

**Zmiany:**

1. Reguły „miejsce istnieje”, „miejsce jest wolne” i „najwyżej 6 miejsc na klienta” trafiają do `Screening.reserve`. Najpierw sprawdzamy wszystko, potem zmieniamy, więc nie ma czego wycofywać.
2. Gettery zwracające żywe kolekcje znikają (Encapsulate Collection). Z zewnątrz można tylko zarezerwować, anulować i odczytać zajęte miejsca.
3. Odmowa jest wyjątkiem `ReservationRefused`. Klasy `BoxOffice` i `WebShop` znikają, a `CinemaApp` zamienia odmowę na komunikat.

**Przed (`WebShop.java`):**

```java
String reserve(String id, String customer, List<String> seats) {
    for (String seat : seats) {
        boolean exists = seat.charAt(0) < 'A' + screening.getSeatsPerRow()
                && Integer.parseInt(seat.substring(1)) <= screening.getRows();
        if (!exists) {
            // miejsca dodane przed chwilą trzeba ręcznie wycofać
            screening.getTaken().removeAll(seats.subList(0, seats.indexOf(seat)));
            return "ERROR: no such seat " + seat;
        }
        if (!screening.getTaken().add(seat)) {
            screening.getTaken().removeAll(seats.subList(0, seats.indexOf(seat)));
            return "ERROR: seat taken " + seat;
        }
    }
    long already = screening.getReservations().stream()
            .filter(reservation -> reservation.customer().equals(customer))
            .mapToLong(reservation -> reservation.seats().size())
            .sum();
    if (already + seats.size() > 6) {
        screening.getTaken().removeAll(seats);
        return "ERROR: limit 6 seats";
    }
    screening.getReservations().add(new Reservation(id, screening, customer, seats));
    return id + " " + String.join(",", seats);
}
```

**Po (`Screening.java`):**

```java
public Reservation reserve(String id, String customer, List<String> seats) {
    for (String seat : seats) {
        if (!exists(seat)) {
            throw new ReservationRefused("no such seat " + seat);
        }
        if (taken.contains(seat)) {
            throw new ReservationRefused("seat taken " + seat);
        }
    }
    if (seatsOf(customer) + seats.size() > LIMIT_PER_CUSTOMER) {
        throw new ReservationRefused("limit " + LIMIT_PER_CUSTOMER + " seats");
    }
    taken.addAll(seats);
    Reservation reservation = new Reservation(id, this, customer, List.copyOf(seats));
    reservations.add(reservation);
    return reservation;
}

public void cancel(String reservationId) {
    Reservation reservation = reservations.stream()
            .filter(candidate -> candidate.id().equals(reservationId))
            .findFirst()
            .orElseThrow(() -> new ReservationRefused("no reservation " + reservationId));
    taken.removeAll(reservation.seats());
    reservations.remove(reservation);
}
```

**Po (`CinemaApp.java`):**

```java
private String reserve(String customer, List<String> seats) {
    try {
        Reservation reservation = screening.reserve("R" + sequence++, customer, seats);
        return reservation.id() + " " + String.join(",", reservation.seats());
    } catch (ReservationRefused refused) {
        return "ERROR: " + refused.getMessage();
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s04` - 30 testów zielonych.
**Co powiedzieć:** teraz nie da się użyć seansu niepoprawnie, bo nie ma do tego metody. To różnica między obiektem a workiem na dane. Anemiczny model ma dane w jednym miejscu, a reguły wszędzie indziej.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m9/s04 0 1`

### Krok 2: dwa agregaty połączone identyfikatorem

**Zmiany:**

1. `Reservation` przechowuje `screeningId` zamiast całego obiektu `Screening`. Cykl obiektów znika.
2. `Screening` pamięta tylko to, czego wymagają jego reguły: kto zajmuje które miejsce. Lista rezerwacji nie jest mu potrzebna.
3. Każdy agregat ma własne repozytorium. Jak prawdziwa baza, oddaje ono kopię danych i zapisuje cały agregat.

**Przed (`Reservation.java`):**

```java
public record Reservation(String id, Screening screening, String customer, List<String> seats) {
}
```

**Po (`Reservation.java`):**

```java
public record Reservation(String id, String screeningId, String customer, List<String> seats) {
}
```

**Przed (`CinemaApp.java`):**

```java
private String reserve(String customer, List<String> seats) {
    try {
        Reservation reservation = screening.reserve("R" + sequence++, customer, seats);
        return reservation.id() + " " + String.join(",", reservation.seats());
    } catch (ReservationRefused refused) {
        return "ERROR: " + refused.getMessage();
    }
}
```

**Po (`CinemaApp.java`):**

```java
private String reserve(String customer, List<String> seats) {
    String id = "R" + sequence++;
    try {
        Screening screening = screenings.find(SCREENING);
        screening.occupy(customer, seats);
        screenings.save(screening);
    } catch (ReservationRefused refused) {
        return "ERROR: " + refused.getMessage();
    }
    reservations.save(new Reservation(id, SCREENING, customer, List.copyOf(seats)));
    return id + " " + String.join(",", seats);
}
```

**Po (`Screening.java`):**

```java
public void occupy(String customer, List<String> seats) {
    for (String seat : seats) {
        if (!exists(seat)) {
            throw new ReservationRefused("no such seat " + seat);
        }
        if (customerBySeat.containsKey(seat)) {
            throw new ReservationRefused("seat taken " + seat);
        }
    }
    long already = customerBySeat.values().stream().filter(customer::equals).count();
    if (already + seats.size() > LIMIT_PER_CUSTOMER) {
        throw new ReservationRefused("limit " + LIMIT_PER_CUSTOMER + " seats");
    }
    seats.forEach(seat -> customerBySeat.put(seat, customer));
}

public void release(List<String> seats) {
    seats.forEach(customerBySeat::remove);
}
```

**Po (nowy plik `ScreeningRepository.java`):**

```java
/** Jak baza danych: find oddaje kopię, a save zapisuje cały agregat. Wygrywa ostatni zapis. */
public final class ScreeningRepository {
    private final Map<String, Map<String, String>> rows = new HashMap<>();

    public Screening find(String id) {
        return new Screening(id, rows.getOrDefault(id, Map.of()));
    }

    public void save(Screening screening) {
        rows.put(screening.id(), screening.customerBySeat());
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s04`
**Co powiedzieć:** żeby sprawdzić wolne miejsca, nie trzeba już wczytywać wszystkich rezerwacji. Pokaż też test `step2LosesTheFirstReservation`: dwie osoby wczytały ten sam seans, obie zajęły A1 i wygrał ostatni zapis. Anna dostała potwierdzenie na miejsce, które należy do Jana.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m9/s04 1 2`

### Krok 3: optymistyczna blokada na granicy agregatu

**Zmiany:**

1. `Screening` niesie numer wersji, z którą został wczytany. `ScreeningRepository.save` odrzuca zapis, gdy wersja w bazie jest już inna.
2. `CinemaApp.changeScreening` jest jedną transakcją na jednym agregacie: odczyt, zmiana, zapis. Po konflikcie wczytuje seans ponownie, a reguły podejmują decyzję na świeżych danych.
3. Rezerwacja powstaje dopiero po zajęciu miejsc, jako osobny agregat.

**Przed (`ScreeningRepository.java`):**

```java
public Screening find(String id) {
    return new Screening(id, rows.getOrDefault(id, Map.of()));
}

public void save(Screening screening) {
    rows.put(screening.id(), screening.customerBySeat());
}
```

**Po (`ScreeningRepository.java`):**

```java
public Screening find(String id) {
    Row row = rows.getOrDefault(id, EMPTY);
    return new Screening(id, row.customerBySeat(), row.version());
}

public void save(Screening screening) {
    int current = rows.getOrDefault(screening.id(), EMPTY).version();
    if (current != screening.version()) {
        throw new ConcurrentChange(screening.id());
    }
    rows.put(screening.id(), new Row(screening.customerBySeat(), current + 1));
}
```

**Przed (`CinemaApp.java`):**

```java
private String reserve(String customer, List<String> seats) {
    String id = "R" + sequence++;
    try {
        Screening screening = screenings.find(SCREENING);
        screening.occupy(customer, seats);
        screenings.save(screening);
    } catch (ReservationRefused refused) {
        return "ERROR: " + refused.getMessage();
    }
    reservations.save(new Reservation(id, SCREENING, customer, List.copyOf(seats)));
    return id + " " + String.join(",", seats);
}
```

**Po (`CinemaApp.java`):**

```java
private String reserve(String customer, List<String> seats) {
    String id = "R" + sequence++;
    try {
        changeScreening(SCREENING, screening -> screening.occupy(customer, seats));
    } catch (ReservationRefused refused) {
        return "ERROR: " + refused.getMessage();
    }
    reservations.save(new Reservation(id, SCREENING, customer, List.copyOf(seats)));
    return id + " " + String.join(",", seats);
}

private void changeScreening(String screeningId, Consumer<Screening> change) {
    for (int attempt = 1; ; attempt++) {
        Screening screening = screenings.find(screeningId);
        change.accept(screening);
        try {
            screenings.save(screening);
            return;
        } catch (ConcurrentChange conflict) {
            if (attempt == MAX_ATTEMPTS) {
                throw conflict;
            }
        }
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s04` - test `step3RejectsTheSecondWrite` pokazuje odrzucony drugi zapis.
**Co powiedzieć:** w SQL to `UPDATE ... WHERE id = ? AND version = ?`, a w JPA pole z adnotacją `@Version`. Im mniejszy agregat, tym rzadsze konflikty. To powód, dla którego rezerwacje nie są częścią seansu.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m9/s04 2 3`

### Rozwiązanie i uzasadnienie

Granica agregatu odpowiada na jedno pytanie: co musi być spójne **natychmiast**? Miejsca i limit muszą, więc są razem. Dane rezerwacji mogą powstać chwilę później, więc są osobno. Jeśli proces padnie między dwoma zapisami, zostaną zajęte miejsca bez rezerwacji. W prawdziwym systemie zwalnia je zadanie czyszczące albo zdarzenie, tak jak w scenie s05.

### Pułapki

- Jeden wielki agregat „Kino” z seansami, rezerwacjami i klientami. Każdy zapis blokuje wszystkich.
- Agregat dopasowany do tabel: jedna tabela, jeden agregat. Wtedy reguły obejmujące dwie tabele nie mają właściciela.
- Ten sam fotel podany dwa razy w jednym zamówieniu. Kasa go przyjmuje, sklep odmawia, a test tego nie obejmuje. Zdecydujcie, jaka jest reguła, i dopiszcie przypadek jako osobną zmianę.
- Ponawianie zapisu bez ponownego wczytania danych. To zwykłe nadpisanie cudzej zmiany.
- Encja z ORM z publicznymi setterami nazywana agregatem.

### Pytanie do sali

Która reguła w Waszym systemie musi być spełniona natychmiast, a która może być spełniona za minutę? Kto to rozstrzyga?

## Scena s05. Zdarzenia domenowe i skrzynka nadawcza

**Temat ze slajdów:** 9.8. Zdarzenia odwracają zależność między modułami; 9.8. Skrzynka nadawcza: nie zgub zdarzenia i nie policz go dwa razy
**Pakiet:** `pl.training.workshop.m9.s05_domainevents` · **Test:** `scripts/warsztat.sh test m9/s05`
**Czas:** ~20 min

### W skrócie

**Co robimy:** Płatność za bilety wywołuje wprost program lojalnościowy i powiadomienia, a program lojalnościowy dopytuje sprzedaż o szczegóły. Odwracamy zależność zdarzeniem, a potem oddzielamy skutki w czasie za pomocą skrzynki nadawczej (outbox) w tej samej bazie.

**Zasada:** **Zdarzenie domenowe** to fakt z przeszłości nazwany językiem nadawcy: „opłacono bilety”. Nadawca nie wie, kto go słucha. Skrzynka nadawcza zapisuje zdarzenie w tej samej transakcji co zmianę stanu, więc nie można zgubić jednego z nich. Dostarczenie odbywa się **co najmniej raz**, dlatego odbiorca musi być idempotentny, czyli odporny na powtórzenia.

**Efekt:** Cykl między modułami znika, a awaria programu lojalnościowego nie psuje płatności. Ceną są punkty, które pojawiają się z opóźnieniem.

### Co widzimy

`Sales.pay` robi wszystko naraz i w ustalonej kolejności:

```java
public String pay(String bookingId) {
    Booking booking = bookings.get(bookingId);
    if (!booking.status.equals("NEW")) {
        return "ERROR: " + booking.status;
    }
    cardCharges.add(booking.id + " " + booking.amount);
    loyalty.awardFor(bookingId);
    notifications.ticketsPaid(booking.email, booking.id);
    booking.status = "PAID";
    return "PAID " + booking.amount;
}
```

Są tu dwa problemy. Pierwszy to cykl: sprzedaż zna program lojalnościowy, a on woła `sales.emailOf` i `sales.amountOf`. Dlatego `CinemaApp` musi łączyć je dwuetapowo, przez metodę `connect`. Drugi jest groźniejszy: gdy program lojalnościowy rzuci wyjątek, karta jest już obciążona, a rezerwacja ma nadal status `NEW`. Klient zapłaci drugi raz.

### Krok 1: zdarzenie odwraca zależność

**Zmiany:**

1. Powstaje rekord `TicketsPaid` w module sprzedaży. Zawiera identyfikator, adres i kwotę, więc odbiorcy o nic nie muszą dopytywać. Metody `emailOf` i `amountOf` znikają.
2. `Sales` publikuje zdarzenie na prostej szynie `EventBus`, zamiast wołać dwa moduły.
3. `Loyalty` i `Notifications` dostają metodę `on(TicketsPaid)`. Zapisuje je na szynę `CinemaApp`, w tej samej kolejności co dawne wywołania.

**Przed (`sales/Sales.java`):**

```java
public String pay(String bookingId) {
    Booking booking = bookings.get(bookingId);
    if (!booking.status.equals("NEW")) {
        return "ERROR: " + booking.status;
    }
    cardCharges.add(booking.id + " " + booking.amount);
    loyalty.awardFor(bookingId);
    notifications.ticketsPaid(booking.email, booking.id);
    booking.status = "PAID";
    return "PAID " + booking.amount;
}
```

**Po (`sales/Sales.java`):**

```java
public String pay(String bookingId) {
    Booking booking = bookings.get(bookingId);
    if (!booking.status.equals("NEW")) {
        return "ERROR: " + booking.status;
    }
    cardCharges.add(booking.id + " " + booking.amount);
    events.publish(new TicketsPaid(booking.id, booking.email, booking.amount));
    booking.status = "PAID";
    return "PAID " + booking.amount;
}
```

**Przed (`loyalty/Loyalty.java`):**

```java
public void connect(Sales sales) {
    this.sales = sales;
}

public void awardFor(String bookingId) {
    faults.checkLoyalty();
    points.merge(sales.emailOf(bookingId), sales.amountOf(bookingId) / 10, Integer::sum);
}
```

**Po (`loyalty/Loyalty.java`):**

```java
public void on(TicketsPaid event) {
    faults.checkLoyalty();
    points.merge(event.email(), event.amount() / 10, Integer::sum);
}
```

**Po (nowy plik `sales/TicketsPaid.java`):**

```java
/**
 * Zdarzenie domenowe: fakt z przeszłości, opisany językiem sprzedaży. Zawiera wszystko, czego potrzebują
 * odbiorcy, więc nikt nie musi wracać do Sales z pytaniami.
 */
public record TicketsPaid(String bookingId, String email, int amount) {
}
```

**Po (`CinemaApp.java`):**

```java
public CinemaApp(Faults faults) {
    loyalty = new Loyalty(faults);
    var events = new EventBus<TicketsPaid>();
    events.subscribe(loyalty::on);
    events.subscribe(notifications::on);
    sales = new Sales(events);
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s05` - 22 testy zielone.
**Co powiedzieć:** to nadal czysta refaktoryzacja. Szyna działa w tym samym wątku, więc nawet awaria wygląda tak samo: test `step1ChargesTheCardAndLosesThePayment` to dokumentuje. Zmienił się tylko kierunek strzałek.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m9/s05 0 1`

### Krok 2: skrzynka nadawcza w tej samej bazie

To jest **celowa zmiana zachowania**: odbiorcy dostają zdarzenie później.

**Zmiany:**

1. `Sales.pay` nie publikuje zdarzenia, tylko dopisuje je do `Outbox`. Zmiana statusu i wpis do skrzynki to w prawdziwej bazie jedna transakcja.
2. Powstaje `OutboxRelay`, czyli osobny proces, który pobiera zaległe zdarzenia, dostarcza je i oznacza jako dostarczone. Po błędzie zostawia zdarzenie w skrzynce do następnego uruchomienia.

**Przed (`sales/Sales.java`):**

```java
public String pay(String bookingId) {
    Booking booking = bookings.get(bookingId);
    if (!booking.status.equals("NEW")) {
        return "ERROR: " + booking.status;
    }
    cardCharges.add(booking.id + " " + booking.amount);
    events.publish(new TicketsPaid(booking.id, booking.email, booking.amount));
    booking.status = "PAID";
    return "PAID " + booking.amount;
}
```

**Po (`sales/Sales.java`):**

```java
public String pay(String bookingId) {
    Booking booking = bookings.get(bookingId);
    if (!booking.status.equals("NEW")) {
        return "ERROR: " + booking.status;
    }
    cardCharges.add(booking.id + " " + booking.amount);
    // te dwa zapisy to jedna transakcja w bazie
    booking.status = "PAID";
    outbox.add(new TicketsPaid(booking.id, booking.email, booking.amount));
    return "PAID " + booking.amount;
}
```

**Po (nowy plik `sales/Outbox.java`):**

```java
/**
 * Skrzynka nadawcza: tabela w tej samej bazie co rezerwacje. Wpis powstaje w tej samej transakcji,
 * co zmiana statusu, więc nie da się zapisać jednego bez drugiego.
 */
public final class Outbox {
    private final List<TicketsPaid> pending = new ArrayList<>();

    void add(TicketsPaid event) {
        pending.add(event);
    }

    /** Najstarsze niedostarczone zdarzenie albo null. */
    public TicketsPaid next() {
        return pending.isEmpty() ? null : pending.getFirst();
    }

    public void markDelivered(TicketsPaid event) {
        pending.remove(event);
    }
}
```

**Po (nowy plik `events/OutboxRelay.java`):**

```java
public void run() {
    for (TicketsPaid event = outbox.next(); event != null; event = outbox.next()) {
        try {
            events.publish(event);
        } catch (RuntimeException failure) {
            return;
        }
        if (faults.crashesNow()) {
            return;
        }
        outbox.markDelivered(event);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s05` - zobacz test `outboxSeparatesThePaymentFromTheLoyaltyFailure`.
**Co powiedzieć:** płatność kończy się sukcesem, nawet gdy program lojalnościowy nie działa. Punkty pojawią się po jego naprawie. Tę zmianę musi zaakceptować biznes, bo klient przez chwilę zobaczy stary stan konta.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m9/s05 1 2`

### Krok 3: odbiorca odporny na powtórzenia

**Zmiany:**

1. Powstaje `ProcessedEvents`, czyli pamięć obsłużonych zdarzeń. Każdy odbiorca ma własną.
2. `Loyalty` i `Notifications` sprawdzają ją na początku i dopisują identyfikator po wykonaniu pracy.

**Przed (`loyalty/Loyalty.java`):**

```java
public void on(TicketsPaid event) {
    faults.checkLoyalty();
    points.merge(event.email(), event.amount() / 10, Integer::sum);
}
```

**Po (`loyalty/Loyalty.java`):**

```java
public void on(TicketsPaid event) {
    if (processed.contains(event.bookingId())) {
        return;
    }
    faults.checkLoyalty();
    points.merge(event.email(), event.amount() / 10, Integer::sum);
    processed.add(event.bookingId());
}
```

**Przed (`notifications/Notifications.java`):**

```java
public void on(TicketsPaid event) {
    mails.add(event.email() + ": bilety " + event.bookingId());
}
```

**Po (`notifications/Notifications.java`):**

```java
public void on(TicketsPaid event) {
    if (processed.contains(event.bookingId())) {
        return;
    }
    mails.add(event.email() + ": bilety " + event.bookingId());
    processed.add(event.bookingId());
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s05` - po awarii procesu dostarczającego krok 2 nalicza 16 punktów, a krok 3 poprawnie 8.
**Co powiedzieć:** proces może paść po dostarczeniu zdarzenia, a przed zapisaniem, że je dostarczył. Dlatego „dokładnie raz” w praktyce oznacza „co najmniej raz i idempotentny odbiorca”.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m9/s05 2 3`

### Rozwiązanie i uzasadnienie

Zdarzenia mają trzy poziomy i nie zawsze potrzebujemy wszystkich. Zdarzenie w procesie (krok 1) wystarczy, gdy chodzi tylko o kierunek zależności. Skrzynka (krok 2) jest potrzebna, gdy skutek może zawieść niezależnie. Idempotentny odbiorca (krok 3) jest obowiązkowy zawsze, gdy jest skrzynka. Brokera wiadomości nie potrzebujemy, dopóki to jedna aplikacja.

Porównaj z m6/s09 (Obserwator): tam chodziło o rozdzielenie klas w jednym module, tutaj o granicę między modułami i o to, co się dzieje po awarii.

### Pułapki

- Zdarzenie nazwane jak polecenie, np. `AwardPoints`. Wtedy nadawca znowu decyduje za odbiorcę.
- Zdarzenie z samym identyfikatorem, po które odbiorca wraca do nadawcy. Cykl wraca tylnymi drzwiami.
- Wysłanie zdarzenia do brokera w środku transakcji bez skrzynki. Po wycofaniu transakcji wiadomość już jest w drodze.
- Zdarzenia tam, gdzie potrzebna jest odpowiedź. Jeśli sprzedaż musi wiedzieć, czy wystarczy punktów, właściwe jest zwykłe wywołanie (zobacz s02).

### Pytanie do sali

Które skutki uboczne w Waszym kodzie mogą zdarzyć się minutę później i nikt tego nie zauważy?

## Scena s06. Kampania: CineLegacy jako modularny monolit

**Temat ze slajdów:** 9.9. CineLegacy krok po kroku; 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes)
**Pakiet:** `pl.training.workshop.m9.s06_modularmonolith` · **Test:** `scripts/warsztat.sh test m9/s06`
**Czas:** ~35 min

### W skrócie

**Co robimy:** Zaczynamy tam, gdzie skończyła się scena m7/s13: God Class jest podzielona na klasy, ale wszystkie leżą w jednym pakiecie i sięgają do globalnej bazy `LegacyDb`. W czterech krokach zamieniamy ten system w modularny monolit.

**Zasada:** Podział klasy i podział systemu to dwa różne zadania. Klasa dzieli się według odpowiedzialności, a system według obszarów biznesu i własności danych. Kolejność jest stała: pakiety, dane, komunikacja, ochrona granic. Po każdym kroku system działa i można przerwać.

**Efekt:** Sześć modułów biznesowych i małe wspólne jądro, żadnych wspólnych tabel, żadnych cykli i lista dozwolonych zależności w teście. Golden master jest identyczny jak dla starego systemu.

### Co widzimy

`start` to stan po m7/s13. `CinemaManager` deleguje cennik, powiadomienia i raporty, ale metody `book`, `pay` i `cancel` nadal mieszają cztery obszary. Na przykład płatność zmienia punkty wprost w globalnej mapie:

```java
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
```

Anulowanie rzutuje kolumny seansu z tablicy `Object[]`, zwalnia miejsca, liczy zwrot i odbiera punkty. Narysuj na tablicy cztery kolumny: repertuar, sprzedaż, płatności, lojalność. Poproś salę o przypisanie do nich linii metody `cancel`.

| Po kroku | Wspólne tabele | Cykle między modułami |
| --- | --- | --- |
| 1 | `SCREENINGS` zna 3 moduły, `LOYALTY` zna 2 | powiadomienia i sprzedaż |
| 2 | brak | powiadomienia i sprzedaż |
| 3 | brak | brak |
| 4 | brak | brak, a wnętrza modułów są ukryte |

### Krok 1: moduły jako pakiety, CinemaManager jako fasada

**Zmiany:**

1. Klasy trafiają do modułów `repertoire`, `sales`, `payments`, `loyalty`, `notifications` i `reporting` (Move Class).
2. Metody `book`, `pay`, `cancel`, `expireOld` i `use` przechodzą do `sales.BookingService`, a `addScreening` i `freeSeats` do `repertoire.Screenings`. Ciała metod przenosimy bez zmian.
3. `CinemaManager` zostaje samą fasadą. Dzięki temu klienci starego API nie zauważają niczego.

**Przed (`CinemaManager.java`):**

```java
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
```

**Po (`CinemaManager.java`):**

```java
private final Screenings screenings = new Screenings();

private final BookingRepository repository = new BookingRepository();

private final BookingService bookings =
        new BookingService(repository, new NotificationService(), () -> clock.get());

public String pay(String bookingId, String card) {
    return bookings.pay(bookingId, card);
}
```

**Po (`sales/BookingService.java`):**

```java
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
```

**Uruchom:** `scripts/warsztat.sh test m9/s06` - 9 testów zielonych, w tym golden master dla każdego kroku.
**Co powiedzieć:** kod metody jest taki sam, zmieniło się tylko jego miejsce. Test architektury pokazuje stan wyjściowy bez upiększeń: sprzedaż zna wszystkie trzy tabele i jest w cyklu z powiadomieniami, bo korzystają z jej klasy `Formats`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m9/s06 0 1`

### Krok 2: dane dostają właścicieli, LegacyDb znika

**Zmiany:**

1. Tablica `Object[]` zamienia się w klasę `Screening`, która sama sprawdza i zajmuje miejsca. Mapa seansów staje się prywatnym polem `Screenings`.
2. `Loyalty` przejmuje punkty i regułę ich naliczania: `award`, `takeBack`, `pointsFor`.
3. Rezerwacje i numeracja przechodzą do `BookingRepository`, a raporty czytają opublikowany rekord `SoldTickets`.
4. Globalna klasa `LegacyDb` nie ma już użytkowników, więc ją usuwamy.

**Przed (`sales/BookingService.java`):**

```java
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
```

**Po (`sales/BookingService.java`):**

```java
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
    loyalty.award(b.email(), b.ticketsSum());
    notifications.ticketsPaid(b.email(), b.phone(), bookingId, b.total(), loyalty.pointsFor(b.ticketsSum()));
    return "OK";
}

public void expireOld() {
    LocalDateTime now = clock.get();
    for (Booking b : bookings.all()) {
        if (b.status() == 0
                && Duration.between(b.createdAt(), now).toMinutes() >= 15) {
            b.status(3);
            screenings.find(b.screeningId()).release(b.seats());
            notifications.bookingExpired(b.email(), b.id());
        }
    }
}

public List<SoldTickets> soldTickets() {
    return bookings.all().stream()
            .filter(b -> b.status() == 1 || b.status() == 2)
            .map(b -> new SoldTickets(b.screeningId(), b.seats().length, b.ticketsSum(), b.total()))
            .toList();
}
```

**Po (`loyalty/Loyalty.java`):**

```java
public final class Loyalty {
    private final Map<String, Integer> points = new HashMap<>();

    public int points(String email) {
        return points.getOrDefault(email, 0);
    }

    public int pointsFor(double ticketsSum) {
        return (int) (ticketsSum / 10);
    }

    public void award(String email, double ticketsSum) {
        points.put(email, points(email) + pointsFor(ticketsSum));
    }

    public void takeBack(String email, double ticketsSum) {
        points.put(email, Math.max(0, points(email) - pointsFor(ticketsSum)));
    }
}
```

**Po (`repertoire/Screening.java`):**

```java
public String refusal(String[] seats) {
    for (String seat : seats) {
        if (taken.contains(seat)) {
            return "seat taken " + seat;
        }
        if (Integer.parseInt(seat.substring(1)) > rows || seat.charAt(0) - 'A' >= seatsPerRow) {
            return "no such seat " + seat;
        }
    }
    return null;
}

public void take(String[] seats) {
    taken.addAll(List.of(seats));
}

public void release(String[] seats) {
    List.of(seats).forEach(taken::remove);
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s06`
**Co powiedzieć:** to ten sam ruch co w s02, tylko na prawdziwym bałaganie. Zniknął globalny stan, więc każdy test dostaje świeży system bez czyszczenia map. Przy okazji nie poprawiamy `double` w cenach, bo to zmiana zachowania i osobna decyzja.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m9/s06 1 2`

### Krok 3: zdarzenia zamiast wywołań, koniec cyklu

**Zmiany:**

1. Sprzedaż ogłasza pięć zdarzeń zebranych w typie `SalesEvent`. Nie zna już ani powiadomień, ani programu lojalnościowego.
2. `Loyalty` i `NotificationService` reagują w metodzie `on`. Powiadomienia obsługują wszystkie zdarzenia, a kompilator sprawdzi, czy żadnego nie pominięto.
3. `Formats` przechodzi do małego pakietu `shared`. To wspólne jądro: kod bez reguł biznesowych.
4. Kolejność odbiorców jest zapisana jawnie w `CinemaManager.publish`, bo golden master porównuje kolejność maili.

**Przed (`sales/BookingService.java`):**

```java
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
    loyalty.award(b.email(), b.ticketsSum());
    notifications.ticketsPaid(b.email(), b.phone(), bookingId, b.total(), loyalty.pointsFor(b.ticketsSum()));
    return "OK";
}
```

**Po (`sales/BookingService.java`):**

```java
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
        events.accept(new PaymentDeclined(bookingId, b.email()));
        return "ERROR: payment declined";
    }
    b.markPaid(card);
    events.accept(new TicketsPaid(bookingId, b.email(), b.phone(), b.total(), b.ticketsSum()));
    return "OK";
}
```

**Przed (`notifications/NotificationService.java`):**

```java
public void ticketsPaid(String email, String phone, String bookingId, double paid, int points) {
    LegacyMailer.send(email, "Bilety " + bookingId, "Oplacono " + Formats.amount(paid)
            + ", punkty: +" + points);
    if (phone != null) {
        LegacyMailer.sms(phone, "CineLegacy: bilety " + bookingId + " oplacone");
    }
}

public void bookingExpired(String email, String bookingId) {
    LegacyMailer.send(email, "Rezerwacja wygasla", bookingId);
}
```

**Po (`notifications/NotificationService.java`):**

```java
public void on(SalesEvent event) {
    switch (event) {
        case BookingCreated created -> LegacyMailer.send(created.email(), "Rezerwacja " + created.bookingId(),
                "Film: " + created.title() + ", miejsca: " + String.join(",", created.seats())
                        + ", do zaplaty: " + Formats.amount(created.total()));
        case PaymentDeclined declined -> LegacyMailer.send(declined.email(), "Platnosc odrzucona",
                "Rezerwacja " + declined.bookingId());
        case TicketsPaid paid -> ticketsPaid(paid);
        case BookingExpired expired -> LegacyMailer.send(expired.email(), "Rezerwacja wygasla",
                expired.bookingId());
        case BookingCancelled cancelled -> LegacyMailer.send(cancelled.email(),
                "Anulowano " + cancelled.bookingId(), "Zwrot: " + Formats.amount(cancelled.refund()));
    }
}

private void ticketsPaid(TicketsPaid paid) {
    LegacyMailer.send(paid.email(), "Bilety " + paid.bookingId(), "Oplacono " + Formats.amount(paid.total())
            + ", punkty: +" + loyalty.pointsFor(paid.ticketsSum()));
    if (paid.phone() != null) {
        LegacyMailer.sms(paid.phone(), "CineLegacy: bilety " + paid.bookingId() + " oplacone");
    }
}
```

**Po (`loyalty/Loyalty.java`):**

```java
public void on(SalesEvent event) {
    switch (event) {
        case TicketsPaid paid -> points.put(paid.email(), points(paid.email()) + pointsFor(paid.ticketsSum()));
        case BookingCancelled cancelled -> takeBack(cancelled.email(), pointsFor(cancelled.ticketsSum()));
        default -> {
            // pozostałe zdarzenia nie zmieniają punktów
        }
    }
}
```

**Po (`CinemaManager.java`):**

```java
private void publish(SalesEvent event) {
    loyalty.on(event);
    notifications.on(event);
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s06`
**Co powiedzieć:** zdarzenia są na razie synchroniczne, więc golden master pozostaje bez zmian. Skrzynkę nadawczą z s05 można dołożyć później, gdy pojawi się taka potrzeba. Zależność powiadomień od programu lojalnościowego jest uczciwa: treść maila zawiera liczbę punktów.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m9/s06 2 3`

### Krok 4: wąskie API i bramka architektury

**Zmiany:**

1. `Screening` staje się klasą wewnętrzną repertuaru. Na zewnątrz wychodzi rekord `ScreeningInfo` tylko do odczytu, a miejsca zajmuje się przez `Screenings.takeSeats`.
2. `Booking` traci słowo `public`. Z modułu sprzedaży widać tylko `BookingService`, `SoldTickets` i `SalesEvent`.
3. `S06ArchitectureTest` zapisuje dziesięć dozwolonych zależności. Nowa strzałka między modułami zatrzyma budowanie.

**Przed (`repertoire/Screenings.java`):**

```java
public Screening find(String screeningId) {
    return screenings.get(screeningId);
}
```

**Po (`repertoire/Screenings.java`):**

```java
public ScreeningInfo find(String screeningId) {
    Screening screening = screenings.get(screeningId);
    return screening == null ? null : screening.info();
}

public String refusal(String screeningId, String[] seats) {
    return screenings.get(screeningId).refusal(seats);
}

public void takeSeats(String screeningId, String[] seats) {
    screenings.get(screeningId).take(seats);
}

public void releaseSeats(String screeningId, String[] seats) {
    screenings.get(screeningId).release(seats);
}
```

**Przed (`sales/BookingService.java`):**

```java
public String book(String screeningId, String email, String phone,
        String[] seats, String[] types, boolean web, boolean ownGlasses) {
    Screening screening = screenings.find(screeningId);
    if (screening == null) {
        return "ERROR: no screening " + screeningId;
    }
    if (seats == null || seats.length == 0) {
        return "ERROR: no seats";
    }
    if (types == null || types.length != seats.length) {
        return "ERROR: types do not match seats";
    }
    String refusal = screening.refusal(seats);
    if (refusal != null) {
        return "ERROR: " + refusal;
    }
    double sum = pricing.ticketsSum(screening.format(), screening.start(), screening.vipFromRow(),
            seats, types, ownGlasses);
    double total = sum + pricing.bookingFee(web, seats.length);
    String id = bookings.nextId();
    screening.take(seats);
    bookings.save(new Booking(id, screeningId, email, phone, seats, types, web,
            total, clock.get(), sum));
    events.accept(new BookingCreated(id, email, screening.title(), seats, total));
    return id;
}
```

**Po (`sales/BookingService.java`):**

```java
public String book(String screeningId, String email, String phone,
        String[] seats, String[] types, boolean web, boolean ownGlasses) {
    ScreeningInfo screening = screenings.find(screeningId);
    if (screening == null) {
        return "ERROR: no screening " + screeningId;
    }
    if (seats == null || seats.length == 0) {
        return "ERROR: no seats";
    }
    if (types == null || types.length != seats.length) {
        return "ERROR: types do not match seats";
    }
    String refusal = screenings.refusal(screeningId, seats);
    if (refusal != null) {
        return "ERROR: " + refusal;
    }
    double sum = pricing.ticketsSum(screening.format(), screening.start(), screening.vipFromRow(),
            seats, types, ownGlasses);
    double total = sum + pricing.bookingFee(web, seats.length);
    String id = bookings.nextId();
    screenings.takeSeats(screeningId, seats);
    bookings.save(new Booking(id, screeningId, email, phone, seats, types, web,
            total, clock.get(), sum));
    events.accept(new BookingCreated(id, email, screening.title(), seats, total));
    return id;
}
```

**Uruchom:** `scripts/warsztat.sh test m9/s06`
**Co powiedzieć:** bez tego kroku struktura rozpadnie się w kilka miesięcy, bo pierwszy pośpieszny import będzie wyglądał niewinnie. Bramka zamienia umowę zespołu w regułę sprawdzaną przy każdym budowaniu.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh diff m9/s06 3 4`

### Rozwiązanie i uzasadnienie

System nadal jest jedną aplikacją, z jednym wdrożeniem i jedną transakcją, ale zespół może zmieniać jeden moduł bez czytania pozostałych. Gdyby któryś naprawdę wymagał osobnego skalowania albo cyklu wydań, dałoby się go wydzielić: ma już API, własne dane i zdarzenia. Świadomie zostały: `double` w cenach, statusy jako liczby oraz statyczna bramka i poczta. Każda z tych zmian jest osobną, małą refaktoryzacją z modułów 4, 6 i 7.

W dużym systemie nie robimy czterech kroków naraz dla wszystkich modułów. Wybieramy jeden obszar, który często się zmienia, i przeprowadzamy przez nie tylko jego (pionowy wycinek).

### Pułapki

- Rozpoczęcie od mikroserwisów. Błędną granicę modułu poprawia się w IDE w godzinę, a błędną granicę serwisu miesiącami.
- Moduły bez własności danych. Pakiety wyglądają ładnie, a sprzężenie zostaje w bazie.
- Wszystko przez zdarzenia. Przepływu nie da się wtedy przeczytać, a proste pytanie wymaga korelacji dwóch wiadomości.
- Podział przez cały system naraz, w długo żyjącej gałęzi. Użyj Branch by Abstraction i Strangler Fig z modułu 8.

### Pytanie do sali

Od którego modułu zaczęlibyście w swoim systemie? Wskażcie jedną zmianę z najbliższego kwartału, która dzięki temu będzie tańsza.

## Proponowana kolejność pokazu

**Ścieżka krótka (~70 min):** s01 (pakiety według modułów), s02 (własność tabel), s06 (kampania). Pokazuje podział monolitu od początku do końca.

**Ścieżka pełna (~2 h 10 min):** s01, s02, s03 (konteksty), s04 (agregat), s05 (zdarzenia), s06 (kampania jako podsumowanie).

Przed modułem warto przejść m7/s13 (podział God Class) i m8/s02 (Strangler Fig), bo s06 jest ich ciągiem dalszym.

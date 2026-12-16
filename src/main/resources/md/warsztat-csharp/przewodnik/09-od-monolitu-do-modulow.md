# Moduł 9. Od monolitu spaghetti do modularnego monolitu - warsztat CineLegacy (C#): przewodnik prowadzącego

Sześć scen pokazuje, jak podzielić istniejący system na moduły bez przepisywania go i bez rozbijania na mikroserwisy. Pracujemy w jednej aplikacji z jedną bazą danych. Pierwsze pięć scen ćwiczy po jednej decyzji: podział na przestrzenie nazw, własność tabel, granice modeli, granicę transakcji i komunikację przez zdarzenia. Szósta składa je w kampanię na całym CineLegacy, chronioną tym samym golden masterem co stary system.

Moduł korzysta z pojęć projektowania sterowanego dziedziną (DDD): kontekst ograniczony, język opublikowany, warstwa antykorupcyjna, agregat, zdarzenie domenowe. Każde z nich jest tu odpowiedzią na konkretny problem w kodzie, a nie celem samym w sobie.

Port C#: kod scen leży w `csharp/src/Training.Workshop/M9/SNN.../{Start,Step1,...}`, a testy xUnit w `csharp/tests/Training.Workshop.Tests/M9/SNN.../`. Trzy różnice dotyczą wszystkich scen:

- **Nazwy klas wejściowych.** Moduł to przestrzeń nazw, np. `Step1.Sales`, a jego klasa wejściowa nazywa się `SalesModule` (w Javie `Sales`). Gdyby typ nazywał się tak samo jak przestrzeń nazw, `CinemaApp` nie mógłby użyć go krótką nazwą: kompilator zgłosiłby błąd CS0118. Z tego samego powodu są `LoyaltyModule`, `RepertoireModule` i `NotificationsModule`.
- **Ukrywanie wnętrza.** C# nie ma widoczności pakietowej. Słowo `internal` oznacza „widoczne w całym projekcie”, a wszystkie moduły sceny leżą w jednym projekcie. Wnętrze modułu przenosimy więc do podprzestrzeni `Internal` i granicy pilnuje test architektury. Gdy moduł dostanie osobny projekt (csproj), tej samej granicy zacznie pilnować kompilator.
- **Zależności w kodzie.** Dyrektywa `using` wskazuje całą przestrzeń nazw, a nie typ, jak import w Javie. `ModuleMap` uznaje zależność dopiero wtedy, gdy jest `using` do modułu i w kodzie pada nazwa jego typu. Dlatego na granicach modułów sceny piszą typ wprost, a nie `var`.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh --lang cs list m9         # sceny modułu i ich kroki
scripts/warsztat.sh --lang cs test m9/s01     # testy jednej sceny
scripts/warsztat.sh --lang cs test m9         # wszystkie sceny modułu
scripts/warsztat.sh --lang cs diff m9/s02 0 1 # co zmienia krok 1 względem Start
scripts/warsztat.sh --lang cs next m9/s01     # następny krok do Start + podsumowanie zmian
scripts/warsztat.sh prev                      # krok wstecz (scena zapamiętana)
scripts/warsztat.sh --lang cs reset m9/s01    # przywraca Start z repozytorium
```

- Każda scena ma dwa rodzaje testów. Test równoważności pilnuje, że klient widzi to samo. Test architektury pokazuje, co naprawdę się zmieniło: kto od kogo zależy i kto zna którą tabelę.
- Mapę zależności rysuje `M9/Tools/ModuleMap`, około 160 linii bez żadnej biblioteki. Moduł to podkatalog wariantu sceny. W projekcie produkcyjnym użyj gotowych narzędzi: ArchUnitNET, NetArchTest albo osobnego projektu (csproj) dla każdego modułu z kontrolowanymi referencjami.
- Przed każdą sceną narysuj na tablicy moduły i strzałki z pierwszego testu architektury. Po ostatnim kroku narysuj je ponownie.
- Testy opisujące stan `Start` kończą się bez sprawdzeń, gdy w `Start` leży już późniejszy krok. Na liście są wtedy zielone, a nie pominięte, bo xUnit 2 nie ma odpowiednika `assumeTrue`. To zamierzone.

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Namespace | Czas |
| --- | --- | --- | --- | --- |
| s01 | 9.3. Pakiety według biznesu, a nie według techniki; 9.3. API modułu mówi, co zrobić, a nie jak zapisać | 3 | `M9.S01PackageByModule` | ~15 min |
| s02 | 9.6. Jedna baza danych też potrzebuje granic; 9.6. Wzorce modularności przy jednej bazie | 3 | `M9.S02TableOwnership` | ~18 min |
| s03 | 9.5. Kontekst ograniczony: gdzie słowo ma jedno znaczenie; 9.5. Mapa kontekstów: kto od kogo zależy | 3 | `M9.S03BoundedContexts` | ~18 min |
| s04 | 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność; 9.7. Agregat wyznacza granicę transakcji | 3 | `M9.S04Aggregate` | ~20 min |
| s05 | 9.8. Zdarzenia odwracają zależność między modułami; 9.8. Skrzynka nadawcza: nie zgub zdarzenia i nie policz go dwa razy | 3 | `M9.S05DomainEvents` | ~20 min |
| s06 | 9.9. CineLegacy krok po kroku; 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes) | 4 | `M9.S06ModularMonolith` | ~35 min |

## Scena s01. Pakiety według modułów zamiast warstw technicznych

**Temat ze slajdów:** 9.3. Pakiety według biznesu, a nie według techniki; 9.3. API modułu mówi, co zrobić, a nie jak zapisać
**Namespace:** `Training.Workshop.M9.S01PackageByModule` · **Test:** `scripts/warsztat.sh --lang cs test m9/s01` (`S01EquivalenceTest`, `S01ArchitectureTest`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** Mała aplikacja kina ma przestrzenie nazw `Model`, `Repository` i `Service`. Przenosimy te same klasy do przestrzeni `Repertoire`, `Sales` i `Loyalty`, a potem nadajemy każdej z nich publiczne API i ukrywamy resztę.

**Zasada:** Przestrzeń nazw (pakiet) powinna grupować to, co zmienia się razem. Podział na warstwy grupuje klasy podobne technicznie, więc jedna zmiana biznesowa dotyka każdej przestrzeni, a każda klasa jest dostępna dla wszystkich. Podział na moduły biznesowe pozwala ukryć wnętrze i zobaczyć prawdziwe zależności.

**Efekt:** Sprzedaż zna trzy typy sąsiadów zamiast ich repozytoriów, a test architektury nie pozwala sięgnąć głębiej. Wyniki dla klienta są takie same.

**Różnica względem Javy:** w Javie wnętrze modułu ukrywa widoczność pakietowa i pilnuje tego kompilator. W C# typy `internal` z jednego modułu są widoczne dla drugiego, dopóki oba leżą w tym samym projekcie. Dlatego krok 3 przenosi je do podprzestrzeni `Internal`, a `ModuleMap.InternalLeaks` zgłasza każde użycie cudzego wnętrza. Test z refleksją i `IllegalAccessException` zastąpiły dwa sprawdzenia: typy w `Internal` nie są publiczne i nikt spoza modułu ich nie używa.

### Co widzimy

W `Start` strzałki między przestrzeniami nazw wyglądają porządnie: `Service -> Repository -> Model`. Nie mówią jednak nic o biznesie. Tymczasem `SalesService` zmienia liczbę wolnych miejsc i sama nalicza punkty:

```csharp
public string Sell(string screeningId, string email, int tickets)
{
    Screening? screening = _screenings.Find(screeningId);
    if (screening == null)
    {
        return "ERROR: no screening " + screeningId;
    }
    if (screening.FreeSeats < tickets)
    {
        return "ERROR: only " + screening.FreeSeats + " seats left";
    }
    _screenings.Save(screening with { FreeSeats = screening.FreeSeats - tickets });
    Money total = screening.Price.Times(tickets);
    if (tickets >= 10)
    {
        total = total.Minus(total.Percent(10));
    }
    _sales.Add(new Sale(screeningId, email, tickets, total));
    int earned = (int)total.Amount / 10;
    _loyalty.Save(email, _loyalty.Find(email) + earned);
    return $"SOLD {screening.Title} x{tickets} {total}, points +{earned}";
}
```

Reguła „punkt za każde pełne 10 zł” należy do programu lojalnościowego, ale mieszka w sprzedaży. Nic przed tym nie chroni: repozytoria są publiczne, a zamiana `public` na `internal` niczego by nie dała, bo wszystko leży w jednym projekcie.

### Krok 1: te same klasy w przestrzeniach biznesowych

**Zmiany:**

1. Klasy przenosimy narzędziem IDE do nowych katalogów i przestrzeni nazw (Move, F6): `Screening`, `ScreeningRepository` i `RepertoireService` do `Repertoire`; `Sale`, `SaleRepository` i `SalesService` do `Sales`; `LoyaltyRepository` i `LoyaltyService` do `Loyalty`.
2. Treść metod się nie zmienia. Zmieniają się tylko przestrzenie nazw i dyrektywy `using`, dlatego ten krok może być osobnym, łatwym do przejrzenia commitem.
3. Dyrektywy `using` w `SalesService` zaczynają pokazywać problem: sprzedaż sięga do dwóch innych modułów, a test architektury wypisuje, że chodzi o ich repozytoria.

**Przed (`Service/SalesService.cs`, dyrektywy using):**

```csharp
using Training.Workshop.M9.S01PackageByModule.Start.Model;
using Training.Workshop.M9.S01PackageByModule.Start.Repository;
using Training.Workshop.Shared;
```

**Po (`Sales/SalesService.cs`, dyrektywy using):**

```csharp
using Training.Workshop.M9.S01PackageByModule.Step1.Loyalty;
using Training.Workshop.M9.S01PackageByModule.Step1.Repertoire;
using Training.Workshop.Shared;
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s01` - 25 testów zielonych.
**Co powiedzieć:** przeniesienie plików niczego jeszcze nie naprawia, ale ujawnia prawdę. W układzie warstwowym użycie repozytorium było normą, a w układzie modułowym użycie cudzego repozytorium jest sygnałem, że ktoś sięga do cudzego wnętrza.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s01 0 1`

### Krok 2: każdy moduł dostaje publiczne API

**Zmiany:**

1. `RepertoireService` i `LoyaltyService` stają się klasami wejściowymi modułów: `RepertoireModule` i `LoyaltyModule` (`SalesService` dostaje nazwę `SalesModule`). Repertuar i program lojalnościowy zyskują operacje, których potrzebuje sprzedaż: `Offer`, `TakeSeats`, `Award`.
2. Reguła naliczania punktów przechodzi do `LoyaltyModule.Award` (Move Method), czyli do modułu, który jest jej właścicielem.
3. Repertuar nie oddaje swojego `Screening`, tylko mały rekord `ScreeningOffer` z danymi potrzebnymi do sprzedaży.
4. `SalesModule` prosi sąsiadów o wykonanie operacji, zamiast zmieniać ich dane.

**Przed (`Sales/SalesService.cs`):**

```csharp
public string Sell(string screeningId, string email, int tickets)
{
    Screening? screening = _screenings.Find(screeningId);
    if (screening == null)
    {
        return "ERROR: no screening " + screeningId;
    }
    if (screening.FreeSeats < tickets)
    {
        return "ERROR: only " + screening.FreeSeats + " seats left";
    }
    _screenings.Save(screening with { FreeSeats = screening.FreeSeats - tickets });
    Money total = screening.Price.Times(tickets);
    if (tickets >= 10)
    {
        total = total.Minus(total.Percent(10));
    }
    _sales.Add(new Sale(screeningId, email, tickets, total));
    int earned = (int)total.Amount / 10;
    _loyalty.Save(email, _loyalty.Find(email) + earned);
    return $"SOLD {screening.Title} x{tickets} {total}, points +{earned}";
}
```

**Po (`Sales/SalesModule.cs`):**

```csharp
public string Sell(string screeningId, string email, int tickets)
{
    ScreeningOffer? offer = _repertoire.Offer(screeningId);
    if (offer == null)
    {
        return "ERROR: no screening " + screeningId;
    }
    if (offer.FreeSeats < tickets)
    {
        return "ERROR: only " + offer.FreeSeats + " seats left";
    }
    _repertoire.TakeSeats(screeningId, tickets);
    Money total = offer.Price.Times(tickets);
    if (tickets >= 10)
    {
        total = total.Minus(total.Percent(10));
    }
    _sales.Add(new Sale(screeningId, email, tickets, total));
    int earned = _loyalty.Award(email, total);
    return $"SOLD {offer.Title} x{tickets} {total}, points +{earned}";
}
```

**Po (`Repertoire/RepertoireModule.cs`):**

```csharp
public ScreeningOffer? Offer(string screeningId)
{
    return _screenings.Find(screeningId) is { } screening
        ? new ScreeningOffer(screening.Title, screening.Price, screening.FreeSeats)
        : null;
}

public void TakeSeats(string screeningId, int seats)
{
    if (_screenings.Find(screeningId) is not { } screening)
    {
        throw new ArgumentException("no screening " + screeningId);
    }
    _screenings.Save(screening with { FreeSeats = screening.FreeSeats - seats });
}
```

**Po (`Loyalty/LoyaltyModule.cs`):**

```csharp
public int Award(string email, Money spent)
{
    int earned = (int)spent.Amount / 10;
    _points.Save(email, _points.Find(email) + earned);
    return earned;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s01`
**Co powiedzieć:** granica odpowiedzialności przebiega tam, gdzie podejmuje się decyzję. Sprzedaż decyduje o cenie, repertuar o miejscach, program lojalnościowy o punktach. Operacja `Award` mówi, co ma się stać, a nie jak to zapisać.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s01 1 2`

### Krok 3: wnętrze modułu znika z widoku

**Zmiany:**

1. Repozytoria i rekordy `Screening` oraz `Sale` przechodzą do podprzestrzeni `Internal` swojego modułu i dostają widoczność `internal`. Od tej chwili używa ich tylko własny moduł.
2. Moduł sam tworzy swoje repozytorium, więc `CinemaApp` łączy już tylko trzy publiczne klasy.
3. `S01ArchitectureTest` zapisuje listę dozwolonych zależności i sprawdza, że nikt nie używa cudzego `Internal`. Każda nowa zależność wymaga zmiany testu, czyli świadomej decyzji.

**Przed (`CinemaApp.cs`):**

```csharp
private readonly RepertoireModule _repertoire;
private readonly LoyaltyModule _loyalty;
private readonly SalesModule _sales;

public CinemaApp()
{
    _repertoire = new RepertoireModule(new ScreeningRepository());
    _loyalty = new LoyaltyModule(new LoyaltyRepository());
    _sales = new SalesModule(_repertoire, _loyalty, new SaleRepository());
}
```

**Po (`CinemaApp.cs`):**

```csharp
private readonly RepertoireModule _repertoire = new();
private readonly LoyaltyModule _loyalty = new();
private readonly SalesModule _sales;

public CinemaApp()
{
    _sales = new SalesModule(_repertoire, _loyalty);
}
```

**Przed (`Loyalty/LoyaltyRepository.cs`):**

```csharp
public sealed class LoyaltyRepository
{
    private readonly Dictionary<string, int> _points = new();

    public int Find(string email) => _points.GetValueOrDefault(email, 0);

    public void Save(string email, int value) => _points[email] = value;
}
```

**Po (`Loyalty/Internal/LoyaltyRepository.cs`):**

```csharp
internal sealed class LoyaltyRepository
{
    private readonly Dictionary<string, int> _points = new();

    internal int Find(string email) => _points.GetValueOrDefault(email, 0);

    internal void Save(string email, int value) => _points[email] = value;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s01`
**Co powiedzieć:** to najtańsza granica, jaką mamy. Nie wymaga frameworka ani osobnego wdrożenia, a test pilnuje jej przy każdym uruchomieniu testów. Kompilator jeszcze nie pomaga: `internal` zacznie ukrywać wnętrze dopiero wtedy, gdy moduł dostanie osobny projekt, i ten krok będzie już łatwy. Dopiero teraz można zmienić repozytorium bez pytania innych zespołów.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s01 2 3`

### Rozwiązanie i uzasadnienie

Moduł ma jedno wejście, ukryte wnętrze i listę dozwolonych zależności. Warstwy nie znikają: w większym module `Domain`, `Application` i `Infrastructure` mogą być jego podprzestrzeniami nazw albo projektami. Zmienia się kolejność podziału: najpierw biznes, potem technika.

### Pułapki

- Projekt albo przestrzeń nazw `Common` lub `Shared`, do której trafia wszystko, co nie pasuje gdzie indziej. Po roku zależą od niego wszyscy.
- API modułu, które ma tyle metod, ile repozytorium. To nadal dostęp do tabeli, tylko pod inną nazwą.
- Podział według rzeczowników („moduł Klient”), a nie według obszarów decyzji. Klient występuje prawie w każdym module, w każdym z innego powodu.
- Wiara, że samo `internal` oddziela moduły. W jednym projekcie nie oddziela niczego. Co więcej, kod modułu widzi sąsiadów nawet bez dyrektywy `using`, np. jako `Loyalty.LoyaltyModule`, bo leżą w tej samej nadrzędnej przestrzeni nazw. Potrzebny jest test architektury albo osobne projekty.
- `InternalsVisibleTo` dodane dla innego modułu, a nie tylko dla testów. Wtedy granica między projektami znowu znika.

### Pytanie do sali

Weźcie ostatnią zmianę biznesową z Waszego projektu. Ilu przestrzeni nazw i projektów dotknęła? Ilu by dotknęła przy podziale na moduły?

## Scena s02. Jedna baza danych, jeden właściciel tabeli

**Temat ze slajdów:** 9.6. Jedna baza danych też potrzebuje granic; 9.6. Wzorce modularności przy jednej bazie
**Namespace:** `Training.Workshop.M9.S02TableOwnership` · **Test:** `scripts/warsztat.sh --lang cs test m9/s02` (`S02EquivalenceTest`, `S02TableOwnershipTest`)
**Czas:** ~18 min

### W skrócie

**Co robimy:** Trzy moduły nie mają do siebie nawzajem ani jednej dyrektywy `using`, a mimo to nie da się ich zmieniać osobno, bo piszą do tych samych tabel. Najpierw porządkujemy zapis, potem odczyt, a na końcu dzielimy bazę na schematy.

**Zasada:** We wspólnej bazie granicą modułu jest **własność tabeli**. Dokładnie jeden moduł może ją zmieniać i znać jej kolumny. Pozostałe proszą go o operację albo czytają dane, które opublikował. Nie trzeba do tego dzielić bazy na kilka serwerów.

**Efekt:** Każdą tabelę zna jeden moduł, a próba użycia cudzej kończy się błędem. Zmiana kolumny w `bookings` przestaje zagrażać raportom.

**Różnica względem Javy:** `Database`, `Table` i `Row` to trzy osobne typy w pliku `Database.cs` (w Javie `Row` i `Table` są zagnieżdżone), bo klasa C# nie może mieć jednocześnie metody i typu zagnieżdżonego o nazwie `Table`. Odczyt nieistniejącego wiersza przez `Find` kończy się wyjątkiem, a nie wartością null. Próba użycia cudzej tabeli rzuca `InvalidOperationException`.

### Co widzimy

Test architektury pokazuje zero zależności między modułami w `Start`. Druga mapa, kto dotyka której tabeli, wygląda inaczej:

| Moduł | `bookings` | `loyalty_points` |
| --- | --- | --- |
| Sales | odczyt i zapis | **zapis** |
| Loyalty | **odczyt i zapis** | odczyt i zapis |
| Reporting | **odczyt** | - |

Sprzedaż sama nalicza punkty w cudzej tabeli:

```csharp
public string Pay(string bookingId)
{
    var booking = _database.Table("bookings").Find(bookingId);
    if (booking.Text("status") != "NEW")
    {
        return "ERROR: " + booking.Text("status");
    }
    booking.Set("status", "PAID");
    // sprzedaż zna regułę naliczania punktów i pisze do tabeli programu lojalnościowego
    var account = _database.Table("loyalty_points").FindOrCreate(booking.Text("email"));
    account.Set("points", account.Number("points") + booking.Number("amount") / 10);
    return "PAID " + booking.Number("amount");
}
```

Program lojalnościowy zmienia kwotę i status cudzej rezerwacji:

```csharp
public string PayWithPoints(string bookingId)
{
    var booking = _database.Table("bookings").Find(bookingId);
    if (booking.Text("status") != "NEW")
    {
        return "ERROR: " + booking.Text("status");
    }
    var account = _database.Table("loyalty_points").FindOrCreate(booking.Text("email"));
    if (account.Number("points") < FreeTicket)
    {
        return "ERROR: not enough points";
    }
    account.Set("points", account.Number("points") - FreeTicket);
    // program lojalnościowy sam zmienia kwotę i status cudzej rezerwacji
    booking.Set("amount", 0).Set("status", "PAID");
    return "PAID WITH POINTS";
}
```

Reguła „opłacić można tylko nową rezerwację” istnieje więc w dwóch modułach, a żadne narzędzie nie pokaże, że są od siebie zależne.

### Krok 1: do tabeli pisze tylko właściciel

**Zmiany:**

1. `LoyaltyModule` dostaje operacje `Award` i `SpendForFreeTicket`. Tylko one zmieniają tabelę `loyalty_points`.
2. `PayWithPoints` przechodzi z programu lojalnościowego do sprzedaży (Move Method), bo to sprzedaż odpowiada za status rezerwacji.
3. `SalesModule` dostaje `LoyaltyModule` w konstruktorze. Ukryta zależność przez bazę zamienia się w jawną dyrektywę `using` i parametr konstruktora.

**Przed (`Sales/SalesModule.cs`):**

```csharp
public string Pay(string bookingId)
{
    var booking = _database.Table("bookings").Find(bookingId);
    if (booking.Text("status") != "NEW")
    {
        return "ERROR: " + booking.Text("status");
    }
    booking.Set("status", "PAID");
    // sprzedaż zna regułę naliczania punktów i pisze do tabeli programu lojalnościowego
    var account = _database.Table("loyalty_points").FindOrCreate(booking.Text("email"));
    account.Set("points", account.Number("points") + booking.Number("amount") / 10);
    return "PAID " + booking.Number("amount");
}
```

**Po (`Sales/SalesModule.cs`):**

```csharp
public string Pay(string bookingId)
{
    var booking = _database.Table("bookings").Find(bookingId);
    if (booking.Text("status") != "NEW")
    {
        return "ERROR: " + booking.Text("status");
    }
    booking.Set("status", "PAID");
    _loyalty.Award(booking.Text("email"), booking.Number("amount"));
    return "PAID " + booking.Number("amount");
}

public string PayWithPoints(string bookingId)
{
    var booking = _database.Table("bookings").Find(bookingId);
    if (booking.Text("status") != "NEW")
    {
        return "ERROR: " + booking.Text("status");
    }
    if (!_loyalty.SpendForFreeTicket(booking.Text("email")))
    {
        return "ERROR: not enough points";
    }
    booking.Set("amount", 0).Set("status", "PAID");
    return "PAID WITH POINTS";
}
```

**Przed (`Loyalty/LoyaltyModule.cs`):**

```csharp
public string PayWithPoints(string bookingId)
{
    var booking = _database.Table("bookings").Find(bookingId);
    if (booking.Text("status") != "NEW")
    {
        return "ERROR: " + booking.Text("status");
    }
    var account = _database.Table("loyalty_points").FindOrCreate(booking.Text("email"));
    if (account.Number("points") < FreeTicket)
    {
        return "ERROR: not enough points";
    }
    account.Set("points", account.Number("points") - FreeTicket);
    // program lojalnościowy sam zmienia kwotę i status cudzej rezerwacji
    booking.Set("amount", 0).Set("status", "PAID");
    return "PAID WITH POINTS";
}
```

**Po (`Loyalty/LoyaltyModule.cs`):**

```csharp
public void Award(string email, int spent) => Account(email).Set("points", Points(email) + spent / 10);

public bool SpendForFreeTicket(string email)
{
    if (Points(email) < FreeTicket)
    {
        return false;
    }
    Account(email).Set("points", Points(email) - FreeTicket);
    return true;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s02` - 25 testów zielonych.
**Co powiedzieć:** liczba zależności w kodzie wzrosła z zera do jednej i to jest postęp. Wcześniej też istniała, tylko nikt jej nie widział. Zapis porządkujemy pierwszy, bo to on psuje dane.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s02 0 1`

### Krok 2: także odczyt idzie przez właściciela

**Zmiany:**

1. Sprzedaż publikuje odczyt `PaidBookings()`, który zwraca rekordy `PaidBooking` z dwoma polami.
2. `Reports` korzysta z tego odczytu zamiast z tabeli. Nie zna już nazw kolumn ani wartości statusu.

**Przed (`Reporting/Reports.cs`):**

```csharp
public string Revenue()
{
    int count = 0;
    int sum = 0;
    foreach (var booking in _database.Table("bookings").All())
    {
        if (booking.Text("status") == "PAID")
        {
            count++;
            sum += booking.Number("amount");
        }
    }
    return count + " paid, revenue " + sum;
}
```

**Po (`Reporting/Reports.cs`):**

```csharp
public string Revenue()
{
    IReadOnlyList<PaidBooking> paid = _sales.PaidBookings();
    return paid.Count + " paid, revenue " + paid.Sum(booking => booking.Amount);
}
```

**Po (`Sales/SalesModule.cs`, nowa metoda):**

```csharp
public IReadOnlyList<PaidBooking> PaidBookings()
{
    return _database.Table("bookings").All()
        .Where(booking => booking.Text("status") == "PAID")
        .Select(booking => new PaidBooking(booking.Text("id"), booking.Number("amount")))
        .ToList();
}
```

**Po (nowy plik `Sales/PaidBooking.cs`):**

```csharp
/// <summary>Opublikowany odczyt sprzedaży: tyle o opłaconej rezerwacji wolno wiedzieć innym modułom.</summary>
public sealed record PaidBooking(string BookingId, int Amount);
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s02`
**Co powiedzieć:** `PaidBooking` to kontrakt, a tabela to szczegół. Przy dużych raportach wołanie metody może być za wolne. Wtedy właściciel publikuje widok SQL albo osobną tabelę odczytową. Zasada się nie zmienia: kształt danych obiecuje właściciel, a nie ten, kto czyta.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s02 1 2`

### Krok 3: schemat dla każdego modułu

**Zmiany:**

1. Powstaje `Schema`: fragment wspólnej bazy z listą tabel jednego modułu. Próba użycia innej tabeli rzuca wyjątek z czytelnym komunikatem.
2. Moduły dostają w konstruktorze `Schema` zamiast `Database`. Baza jest nadal jedna, a tabele mają przedrostek modułu.
3. Uprawnienia przydziela `CinemaApp`, czyli jedno miejsce składania aplikacji.

**Przed (`CinemaApp.cs`):**

```csharp
public CinemaApp()
{
    var database = new Database();
    _loyalty = new LoyaltyModule(database);
    _sales = new SalesModule(database, _loyalty);
    _reports = new Reports(_sales);
}
```

**Po (`CinemaApp.cs`):**

```csharp
public CinemaApp()
{
    var database = new Database();
    _loyalty = new LoyaltyModule(new Schema(database, "loyalty", "loyalty_points"));
    _sales = new SalesModule(new Schema(database, "sales", "bookings"), _loyalty);
    _reports = new Reports(_sales);
}
```

**Po (nowy plik `Schema.cs`):**

```csharp
public sealed class Schema
{
    private readonly Database _database;
    private readonly string _module;
    private readonly IReadOnlySet<string> _tables;

    public Schema(Database database, string module, params string[] tables)
    {
        _database = database;
        _module = module;
        _tables = tables.ToHashSet();
    }

    public Table Table(string name)
    {
        if (!_tables.Contains(name))
        {
            throw new InvalidOperationException("module " + _module + " does not own table " + name);
        }
        return _database.Table(_module + "." + name);
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s02`
**Co powiedzieć:** w prawdziwej bazie to osobny schemat i osobny użytkownik dla każdego modułu. W EF Core zwykle oznacza to osobny `DbContext` na moduł z własnym `HasDefaultSchema`; wspólną transakcję dają im wtedy wspólne połączenie i `UseTransaction`. Jedna transakcja nadal może objąć kilka schematów, więc nie płacimy ceny systemu rozproszonego, a granica jest pilnowana przez samą bazę.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s02 2 3`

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
**Namespace:** `Training.Workshop.M9.S03BoundedContexts` · **Test:** `scripts/warsztat.sh --lang cs test m9/s03` (`S03EquivalenceTest`, `S03ContextMapTest`)
**Czas:** ~18 min

### W skrócie

**Co robimy:** Jedna klasa `Screening` służy repertuarowi, sprzedaży i rozliczeniom z dystrybutorem. Dajemy każdemu obszarowi własny model, a potem ustalamy, kto jest źródłem danych i jak inni je tłumaczą.

**Zasada:** **Kontekst ograniczony** to obszar, w którym słowa i modele mają jedno znaczenie. To samo słowo w innym kontekście może znaczyć co innego i wtedy zasługuje na osobny model. Na granicy kontekstów model się **tłumaczy**, a nie współdzieli.

**Efekt:** Sprzedaż mówi o cenie i dopłacie, rozliczenia o dystrybutorze i tytule z umowy, repertuar o plakacie. Zmiana w jednym obszarze nie wymaga uzgodnień z pozostałymi.

**Różnica względem Javy:** modele kontekstów to rekordy `internal sealed record`, a klasy tłumaczące są statyczne. Brak tytułu oryginalnego wyraża typ `string?`, więc wybór tytułu z umowy to operator `??`. Cechy seansu są właściwościami, dlatego flaga nazywa się `IsSpecial`, a w wierszu tabeli `Special`.

### Co widzimy

`Start/Model/Screening` ma pola trzech działów i dwie reguły, które nie mają ze sobą nic wspólnego. Najciekawsza jest flaga `special`:

```csharp
public bool IsSpecial => _row.Special;

public Money Price(int seatRow)
{
    var price = _row.Format switch
    {
        "2D" => Money.Of("25.00"),
        "3D" => Money.Of("32.00"),
        _ => Money.Of("40.00"),
    };
    if (seatRow >= _row.VipFromRow)
    {
        price = price.Plus(Money.Of("10.00"));
    }
    return IsSpecial ? price.Plus(Money.Of("5.00")) : price;
}

public int DistributorPercent()
{
    if (IsSpecial || _row.Week == 1)
    {
        return 50;
    }
    return _row.Week == 2 ? 40 : 35;
}
```

Dla repertuaru `special` oznacza spotkanie z gościem, dla sprzedaży dopłatę 5 zł, a dla rozliczeń stałą stawkę 50%. Gdy marketing zechce pokaz z gościem bez dopłaty, trzeba będzie rozplątać trzy znaczenia jednego słowa.

### Krok 1: własne modele sprzedaży i rozliczeń

**Zmiany:**

1. W sprzedaży powstaje `PricedScreening` z ceną bazową, progiem VIP i dopłatą. Reguła `Price` przechodzi do niego ze wspólnej klasy.
2. W rozliczeniach powstaje `LicensedScreening` z dystrybutorem, tytułem z umowy i tygodniem licencji. Przechodzi do niego `DistributorPercent`.
3. Każdy moduł ma małą metodę tłumaczącą (`Priced`, `Licensed`), która zamienia wspólny `Screening` na własny model. Wspólna klasa traci obie reguły.

**Przed (`Sales/SalesModule.cs`):**

```csharp
public string TicketPrice(string screeningId, int row)
{
    var screening = new Screening(ScreeningTable.Find(screeningId));
    return screening.Price(row).ToString();
}
```

**Po (`Sales/SalesModule.cs`):**

```csharp
public string TicketPrice(string screeningId, int row)
{
    return Priced(new Screening(ScreeningTable.Find(screeningId))).PriceFor(row).ToString();
}

private static PricedScreening Priced(Screening screening)
{
    var basePrice = screening.Format switch
    {
        "2D" => Money.Of("25.00"),
        "3D" => Money.Of("32.00"),
        _ => Money.Of("40.00"),
    };
    return new PricedScreening(basePrice, screening.VipFromRow,
        screening.IsSpecial ? Money.Of("5.00") : Money.Zero);
}
```

**Po (nowy plik `Sales/PricedScreening.cs`):**

```csharp
/// <summary>Seans w języku sprzedaży: ma cenę, próg miejsc VIP i dopłatę za wydarzenie.</summary>
internal sealed record PricedScreening(Money BasePrice, int VipFromRow, Money EventSurcharge)
{
    internal Money PriceFor(int seatRow)
    {
        var price = seatRow >= VipFromRow ? BasePrice.Plus(Money.Of("10.00")) : BasePrice;
        return price.Plus(EventSurcharge);
    }
}
```

**Przed (`Settlement/Settlements.cs`):**

```csharp
public string Settle(string screeningId, Money revenue)
{
    var screening = new Screening(ScreeningTable.Find(screeningId));
    var title = screening.OriginalTitle ?? screening.Title;
    return screening.Distributor + ": " + title + " " + revenue.Percent(screening.DistributorPercent());
}
```

**Po (`Settlement/Settlements.cs`):**

```csharp
public string Settle(string screeningId, Money revenue)
{
    var screening = Licensed(new Screening(ScreeningTable.Find(screeningId)));
    return screening.Distributor + ": " + screening.ContractTitle + " " + screening.DistributorShare(revenue);
}

private static LicensedScreening Licensed(Screening screening)
{
    var contractTitle = screening.OriginalTitle ?? screening.Title;
    return new LicensedScreening(screening.Distributor, contractTitle, screening.Week, screening.IsSpecial);
}
```

**Po (nowy plik `Settlement/LicensedScreening.cs`):**

```csharp
/// <summary>Seans w języku rozliczeń: ma dystrybutora, tytuł z umowy i tydzień licencji. Nie wie nic o sali ani cenie.</summary>
internal sealed record LicensedScreening(string Distributor, string ContractTitle, int Week, bool FlatRate)
{
    internal Money DistributorShare(Money revenue) => revenue.Percent(SharePercent());

    private int SharePercent()
    {
        if (FlatRate || Week == 1)
        {
            return 50;
        }
        return Week == 2 ? 40 : 35;
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s03` - 39 testów zielonych.
**Co powiedzieć:** nowe nazwy pochodzą z rozmów z ludźmi: księgowość mówi „tytuł z umowy”, kasa mówi „dopłata”. Wieloznaczne `special` zostaje tylko w metodach tłumaczących, gdzie dostaje właściwe znaczenie.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s03 0 1`

### Krok 2: wspólna klasa znika

**Zmiany:**

1. Repertuar też dostaje swój model, `ProgrammeEntry`, który umie wypisać plakat.
2. Każdy moduł tworzy swój model bezpośrednio z wiersza tabeli. Nikt nie używa już wspólnej klasy `Screening`, więc usuwamy ją razem z przestrzenią nazw `Model`.

**Przed (`Repertoire/RepertoireModule.cs`):**

```csharp
public string Poster(string screeningId)
{
    var screening = new Screening(ScreeningTable.Find(screeningId));
    return screening.Title + ", " + screening.Hall + ", " + screening.Format
        + (screening.IsSpecial ? ", spotkanie z gościem" : "");
}
```

**Po (`Repertoire/RepertoireModule.cs`):**

```csharp
public string Poster(string screeningId) => Entry(ScreeningTable.Find(screeningId)).Poster();

private static ProgrammeEntry Entry(ScreeningRow row) => new(row.Title, row.Hall, row.Format, row.Special);
```

**Po (nowy plik `Repertoire/ProgrammeEntry.cs`):**

```csharp
/// <summary>Seans w języku repertuaru: pozycja programu, którą widać na plakacie.</summary>
internal sealed record ProgrammeEntry(string Title, string Hall, string Format, bool GuestVisit)
{
    internal string Poster() => Title + ", " + Hall + ", " + Format + (GuestVisit ? ", spotkanie z gościem" : "");
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s03`
**Co powiedzieć:** modele są niezależne, ale wszyscy czytają tę samą szeroką tabelę. To stan przejściowy i znamy już ten problem ze sceny s02: tabela nie ma właściciela.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s03 1 2`

### Krok 3: język opublikowany i warstwa antykorupcyjna

**Zmiany:**

1. Repertuar zostaje właścicielem tabeli `screenings` i publikuje rekord `ScreeningDetails`. To **język opublikowany**: stabilny kontrakt dla innych kontekstów. Zamiast `special` jest w nim `GuestVisit`.
2. Sprzedaż i rozliczenia dostają po jednej klasie tłumaczącej: `ScreeningTranslator` i `LicenceTranslator`. To ich **warstwy antykorupcyjne**, czyli jedyne miejsca, które znają kształt cudzych danych.
3. Decyzja „pokaz z gościem ma dopłatę” jest zapisana w sprzedaży, a „pokaz z gościem rozliczamy stałą stawką” w rozliczeniach.

**Przed (`Sales/SalesModule.cs`):**

```csharp
public string TicketPrice(string screeningId, int row)
{
    return Priced(ScreeningTable.Find(screeningId)).PriceFor(row).ToString();
}

private static PricedScreening Priced(ScreeningRow row)
{
    var basePrice = row.Format switch
    {
        "2D" => Money.Of("25.00"),
        "3D" => Money.Of("32.00"),
        _ => Money.Of("40.00"),
    };
    return new PricedScreening(basePrice, row.VipFromRow, row.Special ? Money.Of("5.00") : Money.Zero);
}
```

**Po (`Sales/SalesModule.cs`):**

```csharp
public string TicketPrice(string screeningId, int row)
{
    return ScreeningTranslator.ToPriced(_repertoire.Details(screeningId)).PriceFor(row).ToString();
}
```

**Po (nowy plik `Sales/ScreeningTranslator.cs`):**

```csharp
/// <summary>Warstwa antykorupcyjna sprzedaży: jedyne miejsce, które zna kształt danych repertuaru.</summary>
internal static class ScreeningTranslator
{
    internal static PricedScreening ToPriced(ScreeningDetails details)
    {
        var basePrice = details.Format switch
        {
            "2D" => Money.Of("25.00"),
            "3D" => Money.Of("32.00"),
            _ => Money.Of("40.00"),
        };
        return new PricedScreening(basePrice, details.VipFromRow,
            details.GuestVisit ? Money.Of("5.00") : Money.Zero);
    }
}
```

**Po (nowy plik `Settlement/LicenceTranslator.cs`):**

```csharp
/// <summary>Warstwa antykorupcyjna rozliczeń: tu zapada decyzja, że pokaz z gościem rozliczamy stałą stawką.</summary>
internal static class LicenceTranslator
{
    internal static LicensedScreening ToLicensed(ScreeningDetails details)
    {
        var contractTitle = details.OriginalTitle ?? details.Title;
        return new LicensedScreening(details.Distributor, contractTitle, details.Week, details.GuestVisit);
    }
}
```

**Po (`Repertoire/RepertoireModule.cs`, nowa metoda):**

```csharp
public ScreeningDetails Details(string screeningId)
{
    var row = ScreeningTable.Find(screeningId);
    return new ScreeningDetails(row.Title, row.OriginalTitle, row.Format, row.VipFromRow,
        row.Distributor, row.Week, row.Special);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s03`
**Co powiedzieć:** test `S03ContextMapTest` jest mapą kontekstów zapisaną w kodzie: repertuar jest dostawcą, a sprzedaż i rozliczenia odbiorcami. Jeśli repertuar zmieni nazwę pola, poprawiamy dwie klasy tłumaczące, a nie reguły cen.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s03 2 3`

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
**Namespace:** `Training.Workshop.M9.S04Aggregate` · **Test:** `scripts/warsztat.sh --lang cs test m9/s04` (`S04EquivalenceTest`, `S04ConcurrencyTest`)
**Czas:** ~20 min

### W skrócie

**Co robimy:** Trzech reguł o miejscach pilnują osobno kasa, sklep internetowy i anulowanie. Zbieramy je w jednym obiekcie, rozcinamy graf obiektów na dwa agregaty i zabezpieczamy zapis przed równoczesną zmianą.

**Zasada:** **Agregat** to grupa danych, która musi być spójna po każdej operacji. Zmienia się ją tylko przez jeden obiekt, zwany korzeniem. Jedna transakcja zmienia jeden agregat, a do innych agregatów odwołujemy się przez identyfikator. Wielkość agregatu wyznaczają niezmienniki, a nie relacje w bazie.

**Efekt:** Reguły są w jednym miejscu, a dwie osoby nie kupią tego samego miejsca, nawet jeśli klikną w tej samej chwili.

**Różnica względem Javy:** wyjątki mają przyrostek `Exception`: `ReservationRefusedException` i `ConcurrentChangeException`. Ponawianie zapisu w kroku 3 używa filtra `catch (...) when (attempt < MaxAttempts)`, więc po ostatniej nieudanej próbie wyjątek po prostu leci dalej, bez ponownego rzucania.

### Co widzimy

`Screening` w `Start` oddaje swoje żywe kolekcje, więc każdy klient sam sprawdza reguły i sam zmienia dane. Kasa i sklep mają dwie różnie napisane kopie tego samego:

```csharp
internal string Reserve(string id, string customer, IReadOnlyList<string> seats)
{
    foreach (var seat in seats)
    {
        bool exists = seat[0] < 'A' + _screening.SeatsPerRow
            && int.Parse(seat[1..], CultureInfo.InvariantCulture) <= _screening.Rows;
        if (!exists)
        {
            // miejsca dodane przed chwilą trzeba ręcznie wycofać
            _screening.Taken.ExceptWith(seats.TakeWhile(added => added != seat));
            return "ERROR: no such seat " + seat;
        }
        if (!_screening.Taken.Add(seat))
        {
            _screening.Taken.ExceptWith(seats.TakeWhile(added => added != seat));
            return "ERROR: seat taken " + seat;
        }
    }
    int already = _screening.Reservations
        .Where(reservation => reservation.Customer == customer)
        .Sum(reservation => reservation.Seats.Count);
    if (already + seats.Count > 6)
    {
        _screening.Taken.ExceptWith(seats);
        return "ERROR: limit 6 seats";
    }
    _screening.Reservations.Add(new Reservation(id, _screening, customer, seats));
    return id + " " + string.Join(",", seats);
}
```

Sklep najpierw zajmuje miejsca, a gdy coś się nie uda, ręcznie je zwalnia. Wystarczy nowy kanał sprzedaży, który zapomni o wycofaniu, i miejsca znikną z puli.

### Krok 1: korzeń agregatu pilnuje reguł

**Zmiany:**

1. Reguły „miejsce istnieje”, „miejsce jest wolne” i „najwyżej 6 miejsc na klienta” trafiają do `Screening.Reserve`. Najpierw sprawdzamy wszystko, potem zmieniamy, więc nie ma czego wycofywać.
2. Właściwości `Taken` i `Reservations`, które oddawały żywe kolekcje, znikają (Encapsulate Collection). Z zewnątrz można tylko zarezerwować, anulować i odczytać zajęte miejsca.
3. Odmowa jest wyjątkiem `ReservationRefusedException`. Klasy `BoxOffice` i `WebShop` znikają, a `CinemaApp` zamienia odmowę na komunikat.

**Przed (`WebShop.cs`):**

```csharp
internal string Reserve(string id, string customer, IReadOnlyList<string> seats)
{
    foreach (var seat in seats)
    {
        bool exists = seat[0] < 'A' + _screening.SeatsPerRow
            && int.Parse(seat[1..], CultureInfo.InvariantCulture) <= _screening.Rows;
        if (!exists)
        {
            // miejsca dodane przed chwilą trzeba ręcznie wycofać
            _screening.Taken.ExceptWith(seats.TakeWhile(added => added != seat));
            return "ERROR: no such seat " + seat;
        }
        if (!_screening.Taken.Add(seat))
        {
            _screening.Taken.ExceptWith(seats.TakeWhile(added => added != seat));
            return "ERROR: seat taken " + seat;
        }
    }
    int already = _screening.Reservations
        .Where(reservation => reservation.Customer == customer)
        .Sum(reservation => reservation.Seats.Count);
    if (already + seats.Count > 6)
    {
        _screening.Taken.ExceptWith(seats);
        return "ERROR: limit 6 seats";
    }
    _screening.Reservations.Add(new Reservation(id, _screening, customer, seats));
    return id + " " + string.Join(",", seats);
}
```

**Po (`Screening.cs`):**

```csharp
public Reservation Reserve(string id, string customer, IReadOnlyList<string> seats)
{
    foreach (var seat in seats)
    {
        if (!Exists(seat))
        {
            throw new ReservationRefusedException("no such seat " + seat);
        }
        if (_taken.Contains(seat))
        {
            throw new ReservationRefusedException("seat taken " + seat);
        }
    }
    if (SeatsOf(customer) + seats.Count > LimitPerCustomer)
    {
        throw new ReservationRefusedException("limit " + LimitPerCustomer + " seats");
    }
    _taken.UnionWith(seats);
    var reservation = new Reservation(id, this, customer, seats.ToList());
    _reservations.Add(reservation);
    return reservation;
}

public void Cancel(string reservationId)
{
    var reservation = _reservations.Find(candidate => candidate.Id == reservationId)
        ?? throw new ReservationRefusedException("no reservation " + reservationId);
    _taken.ExceptWith(reservation.Seats);
    _reservations.Remove(reservation);
}
```

**Po (`CinemaApp.cs`):**

```csharp
private string Reserve(string customer, IReadOnlyList<string> seats)
{
    try
    {
        var reservation = _screening.Reserve("R" + _sequence++, customer, seats);
        return reservation.Id + " " + string.Join(",", reservation.Seats);
    }
    catch (ReservationRefusedException refused)
    {
        return "ERROR: " + refused.Message;
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s04` - 30 testów zielonych.
**Co powiedzieć:** teraz nie da się użyć seansu niepoprawnie, bo nie ma do tego metody. To różnica między obiektem a workiem na dane. Anemiczny model ma dane w jednym miejscu, a reguły wszędzie indziej.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s04 0 1`

### Krok 2: dwa agregaty połączone identyfikatorem

**Zmiany:**

1. `Reservation` przechowuje `ScreeningId` zamiast całego obiektu `Screening`. Cykl obiektów znika.
2. `Screening` pamięta tylko to, czego wymagają jego reguły: kto zajmuje które miejsce. Lista rezerwacji nie jest mu potrzebna.
3. Każdy agregat ma własne repozytorium. Jak prawdziwa baza, oddaje ono kopię danych i zapisuje cały agregat.

**Przed (`Reservation.cs`):**

```csharp
public sealed record Reservation(string Id, Screening Screening, string Customer, IReadOnlyList<string> Seats);
```

**Po (`Reservation.cs`):**

```csharp
public sealed record Reservation(string Id, string ScreeningId, string Customer, IReadOnlyList<string> Seats);
```

**Przed (`CinemaApp.cs`):**

```csharp
private string Reserve(string customer, IReadOnlyList<string> seats)
{
    try
    {
        var reservation = _screening.Reserve("R" + _sequence++, customer, seats);
        return reservation.Id + " " + string.Join(",", reservation.Seats);
    }
    catch (ReservationRefusedException refused)
    {
        return "ERROR: " + refused.Message;
    }
}
```

**Po (`CinemaApp.cs`):**

```csharp
private string Reserve(string customer, IReadOnlyList<string> seats)
{
    var id = "R" + _sequence++;
    try
    {
        var screening = _screenings.Find(ScreeningId);
        screening.Occupy(customer, seats);
        _screenings.Save(screening);
    }
    catch (ReservationRefusedException refused)
    {
        return "ERROR: " + refused.Message;
    }
    _reservations.Save(new Reservation(id, ScreeningId, customer, seats.ToList()));
    return id + " " + string.Join(",", seats);
}
```

**Po (`Screening.cs`):**

```csharp
public void Occupy(string customer, IReadOnlyList<string> seats)
{
    foreach (var seat in seats)
    {
        if (!Exists(seat))
        {
            throw new ReservationRefusedException("no such seat " + seat);
        }
        if (_customerBySeat.ContainsKey(seat))
        {
            throw new ReservationRefusedException("seat taken " + seat);
        }
    }
    int already = _customerBySeat.Values.Count(owner => owner == customer);
    if (already + seats.Count > LimitPerCustomer)
    {
        throw new ReservationRefusedException("limit " + LimitPerCustomer + " seats");
    }
    foreach (var seat in seats)
    {
        _customerBySeat[seat] = customer;
    }
}

public void Release(IReadOnlyList<string> seats)
{
    foreach (var seat in seats)
    {
        _customerBySeat.Remove(seat);
    }
}
```

**Po (nowy plik `ScreeningRepository.cs`):**

```csharp
/// <summary>Jak baza danych: Find oddaje kopię, a Save zapisuje cały agregat. Wygrywa ostatni zapis.</summary>
public sealed class ScreeningRepository
{
    private static readonly IReadOnlyDictionary<string, string> Empty = new Dictionary<string, string>();

    private readonly Dictionary<string, IReadOnlyDictionary<string, string>> _rows = new();

    public Screening Find(string id) => new(id, _rows.GetValueOrDefault(id, Empty));

    public void Save(Screening screening) => _rows[screening.Id] = screening.CustomerBySeat();
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s04`
**Co powiedzieć:** żeby sprawdzić wolne miejsca, nie trzeba już wczytywać wszystkich rezerwacji. Pokaż też test `Step2LosesTheFirstReservation`: dwie osoby wczytały ten sam seans, obie zajęły A1 i wygrał ostatni zapis. Anna dostała potwierdzenie na miejsce, które należy do Jana.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s04 1 2`

### Krok 3: optymistyczna blokada na granicy agregatu

**Zmiany:**

1. `Screening` niesie numer wersji, z którą został wczytany. `ScreeningRepository.Save` odrzuca zapis, gdy wersja w bazie jest już inna.
2. `CinemaApp.ChangeScreening` jest jedną transakcją na jednym agregacie: odczyt, zmiana, zapis. Po konflikcie wczytuje seans ponownie, a reguły podejmują decyzję na świeżych danych.
3. Rezerwacja powstaje dopiero po zajęciu miejsc, jako osobny agregat.

**Przed (`ScreeningRepository.cs`):**

```csharp
public Screening Find(string id) => new(id, _rows.GetValueOrDefault(id, Empty));

public void Save(Screening screening) => _rows[screening.Id] = screening.CustomerBySeat();
```

**Po (`ScreeningRepository.cs`):**

```csharp
public Screening Find(string id)
{
    var row = _rows.GetValueOrDefault(id, Empty);
    return new Screening(id, row.CustomerBySeat, row.Version);
}

public void Save(Screening screening)
{
    int current = _rows.GetValueOrDefault(screening.Id, Empty).Version;
    if (current != screening.Version)
    {
        throw new ConcurrentChangeException(screening.Id);
    }
    _rows[screening.Id] = new Row(screening.CustomerBySeat(), current + 1);
}
```

**Przed (`CinemaApp.cs`):**

```csharp
private string Reserve(string customer, IReadOnlyList<string> seats)
{
    var id = "R" + _sequence++;
    try
    {
        var screening = _screenings.Find(ScreeningId);
        screening.Occupy(customer, seats);
        _screenings.Save(screening);
    }
    catch (ReservationRefusedException refused)
    {
        return "ERROR: " + refused.Message;
    }
    _reservations.Save(new Reservation(id, ScreeningId, customer, seats.ToList()));
    return id + " " + string.Join(",", seats);
}
```

**Po (`CinemaApp.cs`):**

```csharp
private string Reserve(string customer, IReadOnlyList<string> seats)
{
    var id = "R" + _sequence++;
    try
    {
        ChangeScreening(ScreeningId, screening => screening.Occupy(customer, seats));
    }
    catch (ReservationRefusedException refused)
    {
        return "ERROR: " + refused.Message;
    }
    _reservations.Save(new Reservation(id, ScreeningId, customer, seats.ToList()));
    return id + " " + string.Join(",", seats);
}

private void ChangeScreening(string screeningId, Action<Screening> change)
{
    for (int attempt = 1; ; attempt++)
    {
        var screening = _screenings.Find(screeningId);
        change(screening);
        try
        {
            _screenings.Save(screening);
            return;
        }
        catch (ConcurrentChangeException) when (attempt < MaxAttempts)
        {
            // ktoś nas wyprzedził: kolejna próba
        }
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s04` - test `Step3RejectsTheSecondWrite` pokazuje odrzucony drugi zapis.
**Co powiedzieć:** w SQL to `UPDATE ... WHERE id = ? AND version = ?`, a w EF Core token współbieżności: właściwość z atrybutem `[Timestamp]` (kolumna `rowversion` w SQL Server) albo `[ConcurrencyCheck]`. Gdy zapis nie trafi w żaden wiersz, `SaveChanges` rzuca `DbUpdateConcurrencyException`. Im mniejszy agregat, tym rzadsze konflikty. To powód, dla którego rezerwacje nie są częścią seansu.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s04 2 3`

### Rozwiązanie i uzasadnienie

Granica agregatu odpowiada na jedno pytanie: co musi być spójne **natychmiast**? Miejsca i limit muszą, więc są razem. Dane rezerwacji mogą powstać chwilę później, więc są osobno. Jeśli proces padnie między dwoma zapisami, zostaną zajęte miejsca bez rezerwacji. W prawdziwym systemie zwalnia je zadanie czyszczące albo zdarzenie, tak jak w scenie s05.

### Pułapki

- Jeden wielki agregat „Kino” z seansami, rezerwacjami i klientami. Każdy zapis blokuje wszystkich.
- Agregat dopasowany do tabel: jedna tabela, jeden agregat. Wtedy reguły obejmujące dwie tabele nie mają właściciela.
- Ten sam fotel podany dwa razy w jednym zamówieniu. Kasa go przyjmuje, sklep odmawia, a test tego nie obejmuje. Zdecydujcie, jaka jest reguła, i dopiszcie przypadek jako osobną zmianę.
- Ponawianie zapisu bez ponownego wczytania danych. To zwykłe nadpisanie cudzej zmiany.
- Encja EF Core z publicznymi setterami nazywana agregatem.

### Pytanie do sali

Która reguła w Waszym systemie musi być spełniona natychmiast, a która może być spełniona za minutę? Kto to rozstrzyga?

## Scena s05. Zdarzenia domenowe i skrzynka nadawcza

**Temat ze slajdów:** 9.8. Zdarzenia odwracają zależność między modułami; 9.8. Skrzynka nadawcza: nie zgub zdarzenia i nie policz go dwa razy
**Namespace:** `Training.Workshop.M9.S05DomainEvents` · **Test:** `scripts/warsztat.sh --lang cs test m9/s05` (`S05EquivalenceTest`, `S05DependencyTest`, `S05FailureTest`)
**Czas:** ~20 min

### W skrócie

**Co robimy:** Płatność za bilety wywołuje wprost program lojalnościowy i powiadomienia, a program lojalnościowy dopytuje sprzedaż o szczegóły. Odwracamy zależność zdarzeniem, a potem oddzielamy skutki w czasie za pomocą skrzynki nadawczej (outbox) w tej samej bazie.

**Zasada:** **Zdarzenie domenowe** to fakt z przeszłości nazwany językiem nadawcy: „opłacono bilety”. Nadawca nie wie, kto go słucha. Skrzynka nadawcza zapisuje zdarzenie w tej samej transakcji co zmianę stanu, więc nie można zgubić jednego z nich. Dostarczenie odbywa się **co najmniej raz**, dlatego odbiorca musi być idempotentny, czyli odporny na powtórzenia.

**Efekt:** Cykl między modułami znika, a awaria programu lojalnościowego nie psuje płatności. Ceną są punkty, które pojawiają się z opóźnieniem.

**Różnica względem Javy:** szyna `EventBus<TEvent>` przechowuje odbiorców jako `Action<TEvent>`, więc zapisujemy na nią wprost metodę `_loyalty.On`. Zdarzenia C# (słowo `event`) nie używamy celowo: własna szyna pokazuje, że kolejność i chwila dostarczenia to nasza decyzja. W `Start` pole `_sales` w `LoyaltyModule` może być puste do czasu wywołania `Connect`, co widać w typie `SalesModule?`.

### Co widzimy

`SalesModule.Pay` robi wszystko naraz i w ustalonej kolejności:

```csharp
public string Pay(string bookingId)
{
    var booking = _bookings[bookingId];
    if (booking.Status != "NEW")
    {
        return "ERROR: " + booking.Status;
    }
    _cardCharges.Add(booking.Id + " " + booking.Amount);
    _loyalty.AwardFor(bookingId);
    _notifications.TicketsPaid(booking.Email, booking.Id);
    booking.Status = "PAID";
    return "PAID " + booking.Amount;
}
```

Są tu dwa problemy. Pierwszy to cykl: sprzedaż zna program lojalnościowy, a on woła `SalesModule.EmailOf` i `SalesModule.AmountOf`. Dlatego `CinemaApp` musi łączyć je dwuetapowo, przez metodę `Connect`. Drugi jest groźniejszy: gdy program lojalnościowy rzuci wyjątek, karta jest już obciążona, a rezerwacja ma nadal status `NEW`. Klient zapłaci drugi raz.

### Krok 1: zdarzenie odwraca zależność

**Zmiany:**

1. Powstaje rekord `TicketsPaid` w module sprzedaży. Zawiera identyfikator, adres i kwotę, więc odbiorcy o nic nie muszą dopytywać. Metody `EmailOf` i `AmountOf` znikają.
2. `SalesModule` publikuje zdarzenie na prostej szynie `EventBus`, zamiast wołać dwa moduły.
3. `LoyaltyModule` i `NotificationsModule` dostają metodę `On(TicketsPaid)`. Zapisuje je na szynę `CinemaApp`, w tej samej kolejności co dawne wywołania.

**Przed (`Sales/SalesModule.cs`):**

```csharp
public string Pay(string bookingId)
{
    var booking = _bookings[bookingId];
    if (booking.Status != "NEW")
    {
        return "ERROR: " + booking.Status;
    }
    _cardCharges.Add(booking.Id + " " + booking.Amount);
    _loyalty.AwardFor(bookingId);
    _notifications.TicketsPaid(booking.Email, booking.Id);
    booking.Status = "PAID";
    return "PAID " + booking.Amount;
}
```

**Po (`Sales/SalesModule.cs`):**

```csharp
public string Pay(string bookingId)
{
    var booking = _bookings[bookingId];
    if (booking.Status != "NEW")
    {
        return "ERROR: " + booking.Status;
    }
    _cardCharges.Add(booking.Id + " " + booking.Amount);
    _events.Publish(new TicketsPaid(booking.Id, booking.Email, booking.Amount));
    booking.Status = "PAID";
    return "PAID " + booking.Amount;
}
```

**Przed (`Loyalty/LoyaltyModule.cs`):**

```csharp
public void Connect(SalesModule sales) => _sales = sales;

public void AwardFor(string bookingId)
{
    _faults.CheckLoyalty();
    var sales = _sales ?? throw new InvalidOperationException("loyalty is not connected to sales");
    var email = sales.EmailOf(bookingId);
    _points[email] = Points(email) + sales.AmountOf(bookingId) / 10;
}
```

**Po (`Loyalty/LoyaltyModule.cs`):**

```csharp
public void On(TicketsPaid @event)
{
    _faults.CheckLoyalty();
    _points[@event.Email] = Points(@event.Email) + @event.Amount / 10;
}
```

**Po (nowy plik `Sales/TicketsPaid.cs`):**

```csharp
/// <summary>
/// Zdarzenie domenowe: fakt z przeszłości, opisany językiem sprzedaży. Zawiera wszystko, czego potrzebują
/// odbiorcy, więc nikt nie musi wracać do SalesModule z pytaniami.
/// </summary>
public sealed record TicketsPaid(string BookingId, string Email, int Amount);
```

**Po (`CinemaApp.cs`):**

```csharp
public CinemaApp(Faults faults)
{
    _loyalty = new LoyaltyModule(faults);
    var events = new EventBus<TicketsPaid>();
    events.Subscribe(_loyalty.On);
    events.Subscribe(_notifications.On);
    _sales = new SalesModule(events);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s05` - 22 testy zielone.
**Co powiedzieć:** to nadal czysta refaktoryzacja. Szyna działa w tym samym wątku, więc nawet awaria wygląda tak samo: test `Step1ChargesTheCardAndLosesThePayment` to dokumentuje. Zmienił się tylko kierunek strzałek.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s05 0 1`

### Krok 2: skrzynka nadawcza w tej samej bazie

To jest **celowa zmiana zachowania**: odbiorcy dostają zdarzenie później.

**Zmiany:**

1. `SalesModule.Pay` nie publikuje zdarzenia, tylko dopisuje je do `Outbox`. Zmiana statusu i wpis do skrzynki to w prawdziwej bazie jedna transakcja.
2. Powstaje `OutboxRelay`, czyli osobny proces, który pobiera zaległe zdarzenia, dostarcza je i oznacza jako dostarczone. Po błędzie zostawia zdarzenie w skrzynce do następnego uruchomienia.

**Przed (`Sales/SalesModule.cs`):**

```csharp
public string Pay(string bookingId)
{
    var booking = _bookings[bookingId];
    if (booking.Status != "NEW")
    {
        return "ERROR: " + booking.Status;
    }
    _cardCharges.Add(booking.Id + " " + booking.Amount);
    _events.Publish(new TicketsPaid(booking.Id, booking.Email, booking.Amount));
    booking.Status = "PAID";
    return "PAID " + booking.Amount;
}
```

**Po (`Sales/SalesModule.cs`):**

```csharp
public string Pay(string bookingId)
{
    var booking = _bookings[bookingId];
    if (booking.Status != "NEW")
    {
        return "ERROR: " + booking.Status;
    }
    _cardCharges.Add(booking.Id + " " + booking.Amount);
    // te dwa zapisy to jedna transakcja w bazie
    booking.Status = "PAID";
    _outbox.Add(new TicketsPaid(booking.Id, booking.Email, booking.Amount));
    return "PAID " + booking.Amount;
}
```

**Po (nowy plik `Sales/Outbox.cs`):**

```csharp
/// <summary>
/// Skrzynka nadawcza: tabela w tej samej bazie co rezerwacje. Wpis powstaje w tej samej transakcji,
/// co zmiana statusu, więc nie da się zapisać jednego bez drugiego.
/// </summary>
public sealed class Outbox
{
    private readonly List<TicketsPaid> _pending = [];

    internal void Add(TicketsPaid @event) => _pending.Add(@event);

    /// <summary>Najstarsze niedostarczone zdarzenie albo null.</summary>
    public TicketsPaid? Next() => _pending.FirstOrDefault();

    public void MarkDelivered(TicketsPaid @event) => _pending.Remove(@event);
}
```

**Po (nowy plik `Events/OutboxRelay.cs`):**

```csharp
public void Run()
{
    while (_outbox.Next() is { } @event)
    {
        try
        {
            _events.Publish(@event);
        }
        catch (Exception)
        {
            return;
        }
        if (_faults.CrashesNow())
        {
            return;
        }
        _outbox.MarkDelivered(@event);
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s05` - zobacz test `OutboxSeparatesThePaymentFromTheLoyaltyFailure`.
**Co powiedzieć:** płatność kończy się sukcesem, nawet gdy program lojalnościowy nie działa. Punkty pojawią się po jego naprawie. Tę zmianę musi zaakceptować biznes, bo klient przez chwilę zobaczy stary stan konta.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s05 1 2`

### Krok 3: odbiorca odporny na powtórzenia

**Zmiany:**

1. Powstaje `ProcessedEvents`, czyli pamięć obsłużonych zdarzeń. Każdy odbiorca ma własną.
2. `LoyaltyModule` i `NotificationsModule` sprawdzają ją na początku i dopisują identyfikator po wykonaniu pracy.

**Przed (`Loyalty/LoyaltyModule.cs`):**

```csharp
public void On(TicketsPaid @event)
{
    _faults.CheckLoyalty();
    _points[@event.Email] = Points(@event.Email) + @event.Amount / 10;
}
```

**Po (`Loyalty/LoyaltyModule.cs`):**

```csharp
public void On(TicketsPaid @event)
{
    if (_processed.Contains(@event.BookingId))
    {
        return;
    }
    _faults.CheckLoyalty();
    _points[@event.Email] = Points(@event.Email) + @event.Amount / 10;
    _processed.Add(@event.BookingId);
}
```

**Przed (`Notifications/NotificationsModule.cs`):**

```csharp
public void On(TicketsPaid @event) => _mails.Add(@event.Email + ": bilety " + @event.BookingId);
```

**Po (`Notifications/NotificationsModule.cs`):**

```csharp
public void On(TicketsPaid @event)
{
    if (_processed.Contains(@event.BookingId))
    {
        return;
    }
    _mails.Add(@event.Email + ": bilety " + @event.BookingId);
    _processed.Add(@event.BookingId);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s05` - po awarii procesu dostarczającego krok 2 nalicza 16 punktów, a krok 3 poprawnie 8.
**Co powiedzieć:** proces może paść po dostarczeniu zdarzenia, a przed zapisaniem, że je dostarczył. Dlatego „dokładnie raz” w praktyce oznacza „co najmniej raz i idempotentny odbiorca”.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s05 2 3`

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
**Namespace:** `Training.Workshop.M9.S06ModularMonolith` · **Test:** `scripts/warsztat.sh --lang cs test m9/s06` (`S06GoldenMasterTest`, `S06ArchitectureTest`)
**Czas:** ~35 min

### W skrócie

**Co robimy:** Zaczynamy tam, gdzie skończyła się scena m7/s13: God Class jest podzielona na klasy, ale wszystkie leżą w jednej przestrzeni nazw i sięgają do globalnej bazy `LegacyDb`. W czterech krokach zamieniamy ten system w modularny monolit.

**Zasada:** Podział klasy i podział systemu to dwa różne zadania. Klasa dzieli się według odpowiedzialności, a system według obszarów biznesu i własności danych. Kolejność jest stała: przestrzenie nazw, dane, komunikacja, ochrona granic. Po każdym kroku system działa i można przerwać.

**Efekt:** Sześć modułów biznesowych i małe wspólne jądro, żadnych wspólnych tabel, żadnych cykli i lista dozwolonych zależności w teście. Golden master jest identyczny jak dla starego systemu.

**Różnica względem Javy:**

- Tablica seansu to `object?[]`, a w `LegacyDb` są słowniki `Screenings`, `Bookings` i `Loyalty`.
- `SalesEvent` to `abstract record` z prywatnym konstruktorem i zagnieżdżonymi rekordami zamiast `sealed interface`. Kompilator C# nie sprawdza, czy `switch` obsłużył wszystkie zdarzenia.
- Wnętrza modułów z kroku 4 leżą w podprzestrzeniach `Internal`, a granicy pilnuje test, tak jak w s01.
- `Screenings` ma od kroku 2 dwa odczyty: `Find` zwraca null, gdy seansu nie ma, a `Get` zakłada, że seans istnieje.
- Adapter testowy `Driver` dla `Start` szuka klas `LegacyDb`, `LegacyMailer` i `LegacyPaymentGateway` refleksją po nazwie, bo po `jump` leżą one w innych przestrzeniach nazw albo już ich nie ma.

### Co widzimy

`Start` to stan po m7/s13. `CinemaManager` deleguje cennik, powiadomienia i raporty, ale metody `Book`, `Pay` i `Cancel` nadal mieszają cztery obszary. Na przykład płatność zmienia punkty wprost w globalnym słowniku:

```csharp
public string Pay(string bookingId, string? card)
{
    var b = _bookings.Find(bookingId);
    if (b == null)
    {
        return "ERROR: no booking";
    }
    int status = b.Status;
    if (status == 1)
    {
        return "ERROR: already paid";
    }
    else if (status == 2)
    {
        return "ERROR: already used";
    }
    else if (status == 3)
    {
        return "ERROR: expired";
    }
    else if (status == 4)
    {
        return "ERROR: cancelled";
    }
    if (!LegacyPaymentGateway.Charge(card, b.Total))
    {
        _notifications.PaymentDeclined(b.Email, bookingId);
        return "ERROR: payment declined";
    }
    b.MarkPaid(card);
    string email = b.Email;
    int points = (int)(b.TicketsSum / 10);
    LegacyDb.Loyalty[email] = LegacyDb.Loyalty.GetValueOrDefault(email, 0) + points;
    _notifications.TicketsPaid(email, b.Phone, bookingId, b.Total, points);
    return "OK";
}
```

Anulowanie rzutuje kolumny seansu z tablicy `object?[]`, zwalnia miejsca, liczy zwrot i odbiera punkty. Narysuj na tablicy cztery kolumny: repertuar, sprzedaż, płatności, lojalność. Poproś salę o przypisanie do nich linii metody `Cancel`.

| Po kroku | Wspólne tabele | Cykle między modułami |
| --- | --- | --- |
| 1 | `Screenings` znają 3 moduły, `Loyalty` znają 2 | powiadomienia i sprzedaż |
| 2 | brak | powiadomienia i sprzedaż |
| 3 | brak | brak |
| 4 | brak | brak, a wnętrza modułów są ukryte |

### Krok 1: moduły jako przestrzenie nazw, CinemaManager jako fasada

**Zmiany:**

1. Klasy trafiają do modułów `Repertoire`, `Sales`, `Payments`, `Loyalty`, `Notifications` i `Reporting` (Move, F6). Klasy używane przez inne moduły dostają słowo `public`.
2. Metody `Book`, `Pay`, `Cancel`, `ExpireOld` i `Use` przechodzą do `Sales.BookingService`, a `AddScreening` i `FreeSeats` do `Repertoire.Screenings`. Ciała metod przenosimy bez zmian.
3. `CinemaManager` zostaje samą fasadą. Dzięki temu klienci starego API nie zauważają niczego.

**Przed (`CinemaManager.cs`):**

```csharp
public string Pay(string bookingId, string? card)
{
    var b = _bookings.Find(bookingId);
    if (b == null)
    {
        return "ERROR: no booking";
    }
    int status = b.Status;
    if (status == 1)
    {
        return "ERROR: already paid";
    }
    else if (status == 2)
    {
        return "ERROR: already used";
    }
    else if (status == 3)
    {
        return "ERROR: expired";
    }
    else if (status == 4)
    {
        return "ERROR: cancelled";
    }
    if (!LegacyPaymentGateway.Charge(card, b.Total))
    {
        _notifications.PaymentDeclined(b.Email, bookingId);
        return "ERROR: payment declined";
    }
    b.MarkPaid(card);
    string email = b.Email;
    int points = (int)(b.TicketsSum / 10);
    LegacyDb.Loyalty[email] = LegacyDb.Loyalty.GetValueOrDefault(email, 0) + points;
    _notifications.TicketsPaid(email, b.Phone, bookingId, b.Total, points);
    return "OK";
}
```

**Po (`CinemaManager.cs`):**

```csharp
private readonly Screenings _screenings = new();
private readonly LoyaltyModule _loyalty = new();
private readonly BookingService _bookings;
private readonly ReportService _reports;

public CinemaManager()
{
    var repository = new BookingRepository();
    _bookings = new BookingService(repository, new NotificationService(), () => Clock());
    _reports = new ReportService(repository);
}

public string Pay(string bookingId, string? card) => _bookings.Pay(bookingId, card);
```

**Po (`Sales/BookingService.cs`):**

```csharp
public string Pay(string bookingId, string? card)
{
    var b = _bookings.Find(bookingId);
    if (b == null)
    {
        return "ERROR: no booking";
    }
    int status = b.Status;
    if (status == 1)
    {
        return "ERROR: already paid";
    }
    else if (status == 2)
    {
        return "ERROR: already used";
    }
    else if (status == 3)
    {
        return "ERROR: expired";
    }
    else if (status == 4)
    {
        return "ERROR: cancelled";
    }
    if (!LegacyPaymentGateway.Charge(card, b.Total))
    {
        _notifications.PaymentDeclined(b.Email, bookingId);
        return "ERROR: payment declined";
    }
    b.MarkPaid(card);
    string email = b.Email;
    int points = (int)(b.TicketsSum / 10);
    LegacyDb.Loyalty[email] = LegacyDb.Loyalty.GetValueOrDefault(email, 0) + points;
    _notifications.TicketsPaid(email, b.Phone, bookingId, b.Total, points);
    return "OK";
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s06` - 9 testów zielonych, w tym golden master dla każdego kroku.
**Co powiedzieć:** kod metody jest taki sam, zmieniło się tylko jego miejsce. Test architektury pokazuje stan wyjściowy bez upiększeń: sprzedaż zna wszystkie trzy tabele i jest w cyklu z powiadomieniami, bo korzystają z jej klasy `Formats`.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s06 0 1`

### Krok 2: dane dostają właścicieli, LegacyDb znika

**Zmiany:**

1. Tablica `object?[]` zamienia się w klasę `Screening`, która sama sprawdza i zajmuje miejsca. Słownik seansów staje się prywatnym polem klasy `Screenings`.
2. `LoyaltyModule` przejmuje punkty i regułę ich naliczania: `Award`, `TakeBack`, `PointsFor`.
3. Rezerwacje i numeracja przechodzą do `BookingRepository`, a raporty czytają opublikowany rekord `SoldTickets`.
4. Globalna klasa `LegacyDb` nie ma już użytkowników, więc ją usuwamy.

**Przed (`Sales/BookingService.cs`):**

```csharp
public string Pay(string bookingId, string? card)
{
    var b = _bookings.Find(bookingId);
    if (b == null)
    {
        return "ERROR: no booking";
    }
    int status = b.Status;
    if (status == 1)
    {
        return "ERROR: already paid";
    }
    else if (status == 2)
    {
        return "ERROR: already used";
    }
    else if (status == 3)
    {
        return "ERROR: expired";
    }
    else if (status == 4)
    {
        return "ERROR: cancelled";
    }
    if (!LegacyPaymentGateway.Charge(card, b.Total))
    {
        _notifications.PaymentDeclined(b.Email, bookingId);
        return "ERROR: payment declined";
    }
    b.MarkPaid(card);
    string email = b.Email;
    int points = (int)(b.TicketsSum / 10);
    LegacyDb.Loyalty[email] = LegacyDb.Loyalty.GetValueOrDefault(email, 0) + points;
    _notifications.TicketsPaid(email, b.Phone, bookingId, b.Total, points);
    return "OK";
}

public void ExpireOld()
{
    DateTime now = _clock();
    foreach (var b in _bookings.All())
    {
        if (b.Status == 0
            && (long)(now - b.CreatedAt).TotalMinutes >= 15)
        {
            b.Status = 3;
            var s = LegacyDb.Screenings[b.ScreeningId];
            var taken = (HashSet<string>)s[6]!;
            foreach (var seat in b.Seats)
            {
                taken.Remove(seat);
            }
            _notifications.BookingExpired(b.Email, b.Id);
        }
    }
}
```

**Po (`Sales/BookingService.cs`):**

```csharp
public string Pay(string bookingId, string? card)
{
    var b = _bookings.Find(bookingId);
    if (b == null)
    {
        return "ERROR: no booking";
    }
    int status = b.Status;
    if (status == 1)
    {
        return "ERROR: already paid";
    }
    else if (status == 2)
    {
        return "ERROR: already used";
    }
    else if (status == 3)
    {
        return "ERROR: expired";
    }
    else if (status == 4)
    {
        return "ERROR: cancelled";
    }
    if (!LegacyPaymentGateway.Charge(card, b.Total))
    {
        _notifications.PaymentDeclined(b.Email, bookingId);
        return "ERROR: payment declined";
    }
    b.MarkPaid(card);
    _loyalty.Award(b.Email, b.TicketsSum);
    _notifications.TicketsPaid(b.Email, b.Phone, bookingId, b.Total, _loyalty.PointsFor(b.TicketsSum));
    return "OK";
}

public void ExpireOld()
{
    DateTime now = _clock();
    foreach (var b in _bookings.All())
    {
        if (b.Status == 0
            && (long)(now - b.CreatedAt).TotalMinutes >= 15)
        {
            b.Status = 3;
            _screenings.Get(b.ScreeningId).Release(b.Seats);
            _notifications.BookingExpired(b.Email, b.Id);
        }
    }
}

public IReadOnlyList<SoldTickets> SoldTickets()
{
    return _bookings.All()
        .Where(b => b.Status == 1 || b.Status == 2)
        .Select(b => new SoldTickets(b.ScreeningId, b.Seats.Length, b.TicketsSum, b.Total))
        .ToList();
}
```

**Po (`Loyalty/LoyaltyModule.cs`):**

```csharp
public sealed class LoyaltyModule
{
    private readonly Dictionary<string, int> _points = new();

    public int Points(string email) => _points.GetValueOrDefault(email, 0);

    public int PointsFor(double ticketsSum) => (int)(ticketsSum / 10);

    public void Award(string email, double ticketsSum)
    {
        _points[email] = Points(email) + PointsFor(ticketsSum);
    }

    public void TakeBack(string email, double ticketsSum)
    {
        _points[email] = Math.Max(0, Points(email) - PointsFor(ticketsSum));
    }
}
```

**Po (`Repertoire/Screening.cs`):**

```csharp
public string? Refusal(string[] seats)
{
    foreach (var seat in seats)
    {
        if (_taken.Contains(seat))
        {
            return "seat taken " + seat;
        }
        if (int.Parse(seat.Substring(1)) > _rows || seat[0] - 'A' >= _seatsPerRow)
        {
            return "no such seat " + seat;
        }
    }
    return null;
}

public void Take(string[] seats)
{
    _taken.UnionWith(seats);
}

public void Release(string[] seats)
{
    _taken.ExceptWith(seats);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s06`
**Co powiedzieć:** to ten sam ruch co w s02, tylko na prawdziwym bałaganie. Zniknął globalny stan, więc każdy test dostaje świeże seanse, rezerwacje i punkty bez czyszczenia słowników. Statyczne zostały tylko poczta, bramka i hak zegara. Przy okazji nie poprawiamy `double` w cenach, bo to zmiana zachowania i osobna decyzja.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s06 1 2`

### Krok 3: zdarzenia zamiast wywołań, koniec cyklu

**Zmiany:**

1. Sprzedaż ogłasza pięć zdarzeń zebranych w typie `SalesEvent`. Nie zna już ani powiadomień, ani programu lojalnościowego.
2. `LoyaltyModule` i `NotificationService` reagują w metodzie `On`. Powiadomienia obsługują wszystkie zdarzenia. Pominięcia nie wykryje kompilator, dlatego gałąź `default` rzuca `UnreachableException` i nowe, nieobsłużone zdarzenie ujawni się przy pierwszym uruchomieniu.
3. `Formats` przechodzi do małej przestrzeni nazw `Shared`. To wspólne jądro: kod bez reguł biznesowych.
4. Kolejność odbiorców jest zapisana jawnie w `CinemaManager.Publish`, bo golden master porównuje kolejność maili.

**Przed (`Sales/BookingService.cs`):**

```csharp
public string Pay(string bookingId, string? card)
{
    var b = _bookings.Find(bookingId);
    if (b == null)
    {
        return "ERROR: no booking";
    }
    int status = b.Status;
    if (status == 1)
    {
        return "ERROR: already paid";
    }
    else if (status == 2)
    {
        return "ERROR: already used";
    }
    else if (status == 3)
    {
        return "ERROR: expired";
    }
    else if (status == 4)
    {
        return "ERROR: cancelled";
    }
    if (!LegacyPaymentGateway.Charge(card, b.Total))
    {
        _notifications.PaymentDeclined(b.Email, bookingId);
        return "ERROR: payment declined";
    }
    b.MarkPaid(card);
    _loyalty.Award(b.Email, b.TicketsSum);
    _notifications.TicketsPaid(b.Email, b.Phone, bookingId, b.Total, _loyalty.PointsFor(b.TicketsSum));
    return "OK";
}
```

**Po (`Sales/BookingService.cs`):**

```csharp
public string Pay(string bookingId, string? card)
{
    var b = _bookings.Find(bookingId);
    if (b == null)
    {
        return "ERROR: no booking";
    }
    int status = b.Status;
    if (status == 1)
    {
        return "ERROR: already paid";
    }
    else if (status == 2)
    {
        return "ERROR: already used";
    }
    else if (status == 3)
    {
        return "ERROR: expired";
    }
    else if (status == 4)
    {
        return "ERROR: cancelled";
    }
    if (!LegacyPaymentGateway.Charge(card, b.Total))
    {
        _events(new SalesEvent.PaymentDeclined(bookingId, b.Email));
        return "ERROR: payment declined";
    }
    b.MarkPaid(card);
    _events(new SalesEvent.TicketsPaid(bookingId, b.Email, b.Phone, b.Total, b.TicketsSum));
    return "OK";
}
```

**Przed (`Notifications/NotificationService.cs`):**

```csharp
public void TicketsPaid(string email, string? phone, string bookingId, double paid, int points)
{
    LegacyMailer.Send(email, "Bilety " + bookingId, "Oplacono " + Formats.Amount(paid)
        + ", punkty: +" + points);
    if (phone != null)
    {
        LegacyMailer.Sms(phone, "CineLegacy: bilety " + bookingId + " oplacone");
    }
}

public void BookingExpired(string email, string bookingId)
{
    LegacyMailer.Send(email, "Rezerwacja wygasla", bookingId);
}
```

**Po (`Notifications/NotificationService.cs`):**

```csharp
public void On(SalesEvent @event)
{
    switch (@event)
    {
        case SalesEvent.BookingCreated created:
            LegacyMailer.Send(created.Email, "Rezerwacja " + created.BookingId,
                "Film: " + created.Title + ", miejsca: " + string.Join(",", created.Seats)
                + ", do zaplaty: " + Formats.Amount(created.Total));
            break;
        case SalesEvent.PaymentDeclined declined:
            LegacyMailer.Send(declined.Email, "Platnosc odrzucona", "Rezerwacja " + declined.BookingId);
            break;
        case SalesEvent.TicketsPaid paid:
            TicketsPaid(paid);
            break;
        case SalesEvent.BookingExpired expired:
            LegacyMailer.Send(expired.Email, "Rezerwacja wygasla", expired.BookingId);
            break;
        case SalesEvent.BookingCancelled cancelled:
            LegacyMailer.Send(cancelled.Email, "Anulowano " + cancelled.BookingId,
                "Zwrot: " + Formats.Amount(cancelled.Refund));
            break;
        default:
            // w Javie kompletność switcha sprawdza kompilator, w C# nowe zdarzenie wykryje dopiero wykonanie
            throw new UnreachableException("unknown event: " + @event);
    }
}

private void TicketsPaid(SalesEvent.TicketsPaid paid)
{
    LegacyMailer.Send(paid.Email, "Bilety " + paid.BookingId, "Oplacono " + Formats.Amount(paid.Total)
        + ", punkty: +" + _loyalty.PointsFor(paid.TicketsSum));
    if (paid.Phone != null)
    {
        LegacyMailer.Sms(paid.Phone, "CineLegacy: bilety " + paid.BookingId + " oplacone");
    }
}
```

**Po (`Loyalty/LoyaltyModule.cs`):**

```csharp
public void On(SalesEvent @event)
{
    switch (@event)
    {
        case SalesEvent.TicketsPaid paid:
            _points[paid.Email] = Points(paid.Email) + PointsFor(paid.TicketsSum);
            break;
        case SalesEvent.BookingCancelled cancelled:
            TakeBack(cancelled.Email, PointsFor(cancelled.TicketsSum));
            break;
        default:
            // pozostałe zdarzenia nie zmieniają punktów
            break;
    }
}
```

**Po (`CinemaManager.cs`):**

```csharp
private void Publish(SalesEvent @event)
{
    _loyalty.On(@event);
    _notifications.On(@event);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s06`
**Co powiedzieć:** zdarzenia są na razie synchroniczne, więc golden master pozostaje bez zmian. Skrzynkę nadawczą z s05 można dołożyć później, gdy pojawi się taka potrzeba. Zależność powiadomień od programu lojalnościowego jest uczciwa: treść maila zawiera liczbę punktów.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s06 2 3`

### Krok 4: wąskie API i bramka architektury

**Zmiany:**

1. `Screening` przechodzi do `Repertoire.Internal` i staje się klasą `internal`. Na zewnątrz wychodzi rekord `ScreeningInfo` tylko do odczytu, a miejsca zajmuje się przez `Screenings.TakeSeats`.
2. `Booking`, `BookingRepository` i `PricingService` przechodzą do `Sales.Internal`. Z modułu sprzedaży widać tylko `BookingService`, `SoldTickets` i `SalesEvent`.
3. `S06ArchitectureTest` zapisuje dziesięć dozwolonych zależności i sprawdza, że nikt nie używa cudzego `Internal`. Nowa strzałka między modułami zatrzyma budowanie na serwerze CI, bo test będzie czerwony.

**Przed (`Repertoire/Screenings.cs`):**

```csharp
public Screening? Find(string screeningId) => _screenings.GetValueOrDefault(screeningId);

public Screening Get(string screeningId) => _screenings[screeningId];
```

**Po (`Repertoire/Screenings.cs`):**

```csharp
public ScreeningInfo? Find(string screeningId) => _screenings.GetValueOrDefault(screeningId)?.Info();

public ScreeningInfo Get(string screeningId) => _screenings[screeningId].Info();

public string? Refusal(string screeningId, string[] seats) => _screenings[screeningId].Refusal(seats);

public void TakeSeats(string screeningId, string[] seats) => _screenings[screeningId].Take(seats);

public void ReleaseSeats(string screeningId, string[] seats) => _screenings[screeningId].Release(seats);
```

**Przed (`Sales/BookingService.cs`):**

```csharp
public string Book(string screeningId, string email, string? phone,
    string[]? seats, string[]? types, bool web, bool ownGlasses)
{
    Screening? screening = _screenings.Find(screeningId);
    if (screening == null)
    {
        return "ERROR: no screening " + screeningId;
    }
    if (seats == null || seats.Length == 0)
    {
        return "ERROR: no seats";
    }
    if (types == null || types.Length != seats.Length)
    {
        return "ERROR: types do not match seats";
    }
    string? refusal = screening.Refusal(seats);
    if (refusal != null)
    {
        return "ERROR: " + refusal;
    }
    double sum = _pricing.TicketsSum(screening.Format, screening.Start, screening.VipFromRow,
        seats, types, ownGlasses);
    double total = sum + _pricing.BookingFee(web, seats.Length);
    string id = _bookings.NextId();
    screening.Take(seats);
    _bookings.Save(new Booking(id, screeningId, email, phone, seats, types, web,
        total, _clock(), sum));
    _events(new SalesEvent.BookingCreated(id, email, screening.Title, seats, total));
    return id;
}
```

**Po (`Sales/BookingService.cs`):**

```csharp
public string Book(string screeningId, string email, string? phone,
    string[]? seats, string[]? types, bool web, bool ownGlasses)
{
    ScreeningInfo? screening = _screenings.Find(screeningId);
    if (screening == null)
    {
        return "ERROR: no screening " + screeningId;
    }
    if (seats == null || seats.Length == 0)
    {
        return "ERROR: no seats";
    }
    if (types == null || types.Length != seats.Length)
    {
        return "ERROR: types do not match seats";
    }
    string? refusal = _screenings.Refusal(screeningId, seats);
    if (refusal != null)
    {
        return "ERROR: " + refusal;
    }
    double sum = _pricing.TicketsSum(screening.Format, screening.Start, screening.VipFromRow,
        seats, types, ownGlasses);
    double total = sum + _pricing.BookingFee(web, seats.Length);
    string id = _bookings.NextId();
    _screenings.TakeSeats(screeningId, seats);
    _bookings.Save(new Booking(id, screeningId, email, phone, seats, types, web,
        total, _clock(), sum));
    _events(new SalesEvent.BookingCreated(id, email, screening.Title, seats, total));
    return id;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m9/s06`
**Co powiedzieć:** bez tego kroku struktura rozpadnie się w kilka miesięcy, bo pierwszy pośpieszny `using` będzie wyglądał niewinnie. Bramka zamienia umowę zespołu w regułę sprawdzaną przy każdym uruchomieniu testów. Następny krok w produkcji to osobny projekt dla każdego modułu: wtedy niedozwolona zależność nawet się nie skompiluje.
**Snapshot:** `Step4/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m9/s06 3 4`

### Rozwiązanie i uzasadnienie

System nadal jest jedną aplikacją, z jednym wdrożeniem i jedną transakcją, ale zespół może zmieniać jeden moduł bez czytania pozostałych. Gdyby któryś naprawdę wymagał osobnego skalowania albo cyklu wydań, dałoby się go wydzielić: ma już API, własne dane i zdarzenia. Świadomie zostały: `double` w cenach, statusy jako liczby oraz statyczna bramka i poczta. Każda z tych zmian jest osobną, małą refaktoryzacją z modułów 4, 6 i 7.

W dużym systemie nie robimy czterech kroków naraz dla wszystkich modułów. Wybieramy jeden obszar, który często się zmienia, i przeprowadzamy przez nie tylko jego (pionowy wycinek).

### Pułapki

- Rozpoczęcie od mikroserwisów. Błędną granicę modułu poprawia się w IDE w godzinę, a błędną granicę serwisu miesiącami.
- Moduły bez własności danych. Przestrzenie nazw wyglądają ładnie, a sprzężenie zostaje w bazie.
- Wszystko przez zdarzenia. Przepływu nie da się wtedy przeczytać, a proste pytanie wymaga korelacji dwóch wiadomości.
- Podział przez cały system naraz, w długo żyjącej gałęzi. Użyj Branch by Abstraction i Strangler Fig z modułu 8.

### Pytanie do sali

Od którego modułu zaczęlibyście w swoim systemie? Wskażcie jedną zmianę z najbliższego kwartału, która dzięki temu będzie tańsza.

## Proponowana kolejność pokazu

**Ścieżka krótka (~70 min):** s01 (podział na moduły), s02 (własność tabel), s06 (kampania). Pokazuje podział monolitu od początku do końca.

**Ścieżka pełna (~2 h 10 min):** s01, s02, s03 (konteksty), s04 (agregat), s05 (zdarzenia), s06 (kampania jako podsumowanie).

Przed modułem warto przejść m7/s13 (podział God Class) i m8/s02 (Strangler Fig), bo s06 jest ich ciągiem dalszym.

# Moduł 7. Zaawansowane refaktoryzacje - warsztat CineLegacy: przewodnik prowadzącego

Piętnaście scen w domenie kina pokazuje na żywo wszystkie trzynaście refaktoryzacji z modułu 7 oraz dwa tematy przekrojowe: granicę między refaktoryzacją a zmianą kontraktu i wektor obserwowalnego zachowania. Każda scena ma kod wyjściowy (`Start`), kompletne snapshoty po każdym kroku (`StepN`) i test, który po każdym ruchu w IDE ma być zielony. Tam, gdzie krok świadomie zmienia zachowanie (s04, s06, s08, s14, s15), test ma osobne oczekiwania dla wariantów i pokazuje różnicę wprost.

Scena s13 pracuje na **kopii** starego `CinemaManager`, więc oryginał w `Training.Workshop.Legacy` i jego golden master (`CinemaManagerGoldenMasterTest`) pozostają nietknięte.

Port C# trzyma się przebiegu scen z Javy. Mechanizmy języka są tłumaczone na odpowiedniki .NET: interfejsy funkcyjne (`ReminderSender`, `Mailer`, `PaymentGateway`) to delegaty, `Supplier<X>` to `Func<X>`, `Clock` to `TimeProvider` (w testach `FakeTimeProvider`), `BigDecimal` to `decimal`, `@Deprecated` to `[Obsolete]`, a gettery stanu (`Audit`, `Remaining`, `Inspected`) są właściwościami. Tam, gdzie scena odbiega od Javy, akapit **Różnica względem Javy** mówi co i dlaczego.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh --lang cs list m7            # sceny modułu i ich kroki
scripts/warsztat.sh --lang cs test m7/s02        # testy jednej sceny
scripts/warsztat.sh --lang cs test m7            # wszystkie sceny modułu (290 testów)
scripts/warsztat.sh --lang cs diff m7/s13 2 3    # co zmienia krok 3 względem kroku 2 (0 = start)
scripts/warsztat.sh --lang cs diff m7/s13 2 3 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh --lang cs jump m7/s13 2      # skopiuj Step2 do Start, gdy brakuje czasu
scripts/warsztat.sh --lang cs next m7/s13        # następny krok do Start + podsumowanie zmian
scripts/warsztat.sh next                         # kolejny krok tej samej sceny (język i scena zapamiętane)
scripts/warsztat.sh prev                         # krok wstecz
scripts/warsztat.sh status                       # który krok jest teraz w Start
scripts/warsztat.sh --lang cs reset m7/s13       # przywróć Start po pokazie
```

- Zasada: **jeden krok - jeden test - jedno zdanie komentarza.** Ruch w IDE, test sceny w Rider (ikona w gutter przy klasie testu albo okno Unit Tests), zdanie z sekcji "Co powiedzieć".
- **Krok po kroku bez numerów:** `scripts/warsztat.sh --lang cs next m7/sNN` wstawia do `Start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `Start`. Skrypt pamięta język i ostatnią scenę, więc po pierwszym `next` ze sceną wystarczy samo `next`. Ręczne zmiany w `Start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- Pracujesz zawsze w katalogu `Start` (namespace `...Start`). Snapshoty `StepN` służą do `diff` albo do przeskoku (`next`, `jump`), gdy coś się rozjedzie.
- Zanim zaczniesz, pokaż slajd 2.1 o zachowaniu widocznym z zewnątrz i wracaj do niego przy każdej scenie: *co tu obserwujemy - wynik, wyjątek, stan, efekty, kolejność?* Testy scen celowo obserwują więcej niż sam wynik (audyt w s07, licznik w s12, lista wejściowa w s05, skrzynka nadawcza w s03).
- W s01 start **nie ma prawdziwych testów** i to jest puenta: test `StartCannotEvenRunInATest` tylko dokumentuje, że kodu nie da się uruchomić. Testy pojawiają się dopiero wtedy, gdy kod ma seam.
- W s10 ostrzeżenie CS0618 (użycie API oznaczonego `[Obsolete]`) jest w tym projekcie błędem, bo `Directory.Build.props` ma `TreatWarningsAsErrors`. Dlatego niezmigrowani klienci w krokach 1 i 2 mają lokalne `#pragma warning disable CS0618` - 4 miejsca (`MobileApp` i `BoxOfficeTerminal` w `Step1` i `Step2`). To celowe: lista pragm jest listą klientów do migracji. Znikają w kroku 3.
- Kroki, które zmieniają kontrakt (s04 krok 2, s06 krok 3, s08 kroki 1-2, s14 kroki 2-3, s15 krok 2), zapowiadaj na głos: "to jest osobny commit, nie refaktoryzacja".

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Namespace | Czas |
| --- | --- | --- | --- | --- |
| s01 | 7.1. Rozerwanie zależności (Break Dependencies); 2.8. Rozrywanie zależności (Dependency Breaking): po zmianie | 4 | `M7.S01BreakDependencies` | ~20 min |
| s02 | 7.2. Obiekt metody (Extract Method Object) | 3 | `M7.S02MethodObject` | ~15 min |
| s03 | 7.3. Podział odpowiedzialności (Break Responsibilities); 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność | 3 | `M7.S03BreakResponsibilities` | ~12 min |
| s04 | 7.4. Usunięcie powtórzeń (Remove Duplication) | 3 | `M7.S04RemoveDuplication` | ~12 min |
| s05 | 7.5. Podział długiej metody (Break Method) | 3 | `M7.S05BreakMethod` | ~10 min |
| s06 | 7.6. Obiekt parametrów (Introduce Parameter Object) | 3 | `M7.S06ParameterObject` | ~12 min |
| s07 | 7.7. Spłaszczenie „strzałki” (Remove Arrowhead Antipattern) | 3 | `M7.S07Arrowhead` | ~10 min |
| s08 | 7.8. Kontrole kontraktu (Introduce Design by Contract Checks) | 2 | `M7.S08DesignByContract` | ~10 min |
| s09 | 7.9. Usunięcie podwójnego zaprzeczenia (Remove Double Negative) | 3 | `M7.S09DoubleNegative` | ~8 min |
| s10 | 7.11. Koniec z flagami w parametrach (Remove Boolean Method Parameters) | 4 | `M7.S10BooleanParameter` | ~12 min |
| s11 | 7.12. Usunięcie pośrednika (Remove Middle Man) | 3 | `M7.S11MiddleMan` | ~8 min |
| s12 | 7.13. Natychmiastowy zwrot wyniku (Return ASAP) | 2 | `M7.S12ReturnAsap` | ~8 min |
| s13 | 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes) | 4 | `M7.S13GodClass` | ~30 min |
| s14 | 2.1. Refaktoryzacja a inne rodzaje zmian | 3 | `M7.S14ContractChange` | ~10 min |
| s15 | 2.1. Zachowanie widoczne z zewnątrz to więcej niż wynik metody | 3 | `M7.S15BehaviourVector` | ~12 min |

Pełne przestrzenie nazw mają prefiks `Training.Workshop.`, katalogi leżą w `csharp/src/Training.Workshop/M7/`, a testy w `csharp/tests/Training.Workshop.Tests/M7/`.

## Scena s01. Break Dependencies - seam dla zadania przypomnień

**Temat ze slajdów:** 7.1. Rozerwanie zależności (Break Dependencies); 2.8. Rozrywanie zależności (Dependency Breaking): po zmianie
**Namespace:** `Training.Workshop.M7.S01BreakDependencies` · **Test:** `scripts/warsztat.sh --lang cs test m7/s01` (`S01SeamTest`)
**Czas:** ~20 min

### W skrócie

**Co robimy:** `ShowtimeReminderJob` sam tworzy bazę, czyta zegar systemowy i woła statyczny mailer, więc nie da się go uruchomić w teście. Kolejnymi małymi ruchami wyciągamy trzy zależności do konstruktora, aż test może podstawić fałszywą bazę, stały zegar (`FakeTimeProvider`) i lambdę zamiast maila.

**Zasada:** Break Dependencies tworzy seam - miejsce, w którym można podstawić inną implementację bez edycji algorytmu, żeby uruchomić kod bez kosztownego otoczenia i obserwować jego komunikację. Wybieramy najwęższy skuteczny seam: parametr, zależność konstruktora, `TimeProvider` albo delegat, a nie interfejs przed każdą klasą. To nie jest zmiana reguły biznesowej, tylko zmiana miejsca tworzenia zależności.

**Efekt:** Klasa ma pierwszy prawdziwy test z granicą 120/121 minut, a produkcyjny konstruktor składa te same implementacje co wcześniej, łącznie z bazą otwieraną przy każdym `Run()`. Kosztem są trzy nowe małe typy i konstruktor z trzema parametrami.

**Różnica względem Javy:** `Supplier<BookingStore>` to `Func<IBookingStore>`, `Clock` to `TimeProvider` (w teście `FakeTimeProvider`), a `@FunctionalInterface ReminderSender` to delegat. W kroku 3 klasa przestaje być `sealed`, a `SendReminder` jest `protected virtual` (w Javie "przestaje być final"). Podklasa testowa to prywatna klasa zagnieżdżona `RecordingStep3Job` zamiast klasy anonimowej, a `FakeStore` w teście implementuje `IBookingStore` wszystkich kroków naraz.

### Co widzimy

`ShowtimeReminderJob.Run` wysyła przypomnienia na 2 godziny przed seansem. Wszystkie zależności są zaszyte w środku: produkcyjna baza tworzona przez `new`, bieżący czas (`DateTime.Now`) i statyczny mailer. Konstruktor `LegacyDatabase` rzuca wyjątek poza serwerownią, a `ReminderMailer.Send` - poza produkcją. **Tej klasy nie da się uruchomić w teście** - test `StartCannotEvenRunInATest` tylko to dokumentuje.

```csharp
public int Run()
{
    var database = new LegacyDatabase();
    var now = DateTime.Now;
    ...
            ReminderMailer.Send(booking.Email, "Przypomnienie: " + booking.Title, ...);
            database.MarkReminded(booking.Id);
```

Sekwencja rozrywania zależności: nazwij zachowanie i punkt obserwacji, wprowadź najmniejszy szew bez zmiany logiki, zabezpiecz go testem z fake/spy, przenieś wybór do jawnego punktu aktywacji, usuń konstrukcję przejściową. Charakterystyki nie da się napisać przed pierwszym ruchem, więc pierwsze ruchy muszą być mechaniczne i wspierane przez IDE (slajd 2.8).

### Krok 1: Extract Interface + Parameterize Constructor

**Zmiany:**

1. Z klasy `LegacyDatabase` wydziel interfejs `IBookingStore` z metodami `PaidBookings()` i `MarkReminded(string bookingId)` (Extract Interface). Nowy plik `IBookingStore.cs`, a `LegacyDatabase` deklaruje teraz `: IBookingStore`.
2. W `ShowtimeReminderJob` dodaj pole `private readonly Func<IBookingStore> _stores;` i konstruktor z parametrem `Func<IBookingStore> stores` (Parameterize Constructor), który waliduje argument (`ArgumentNullException.ThrowIfNull`) i przypisuje pole.
3. Dodaj konstruktor bezargumentowy delegujący: `: this(() => new LegacyDatabase())`.
4. W `Run()` zamień `var database = new LegacyDatabase();` na `var database = _stores();`.

**Po (`IBookingStore.cs`, nowy plik):**

```csharp
/// <summary>Najwęższy kontrakt, którego potrzebuje ShowtimeReminderJob (wydzielony z LegacyDatabase).</summary>
public interface IBookingStore
{
    IReadOnlyList<PaidBooking> PaidBookings();

    void MarkReminded(string bookingId);
}
```

**Przed (`ShowtimeReminderJob.cs`):**

```csharp
public sealed class ShowtimeReminderJob
{
    public int Run()
    {
        var database = new LegacyDatabase();
        var now = DateTime.Now;
        ...
    }
}
```

**Po (`ShowtimeReminderJob.cs`):**

```csharp
public sealed class ShowtimeReminderJob
{
    private readonly Func<IBookingStore> _stores;

    public ShowtimeReminderJob()
        : this(() => new LegacyDatabase())
    {
    }

    public ShowtimeReminderJob(Func<IBookingStore> stores)
    {
        ArgumentNullException.ThrowIfNull(stores);
        _stores = stores;
    }

    public int Run()
    {
        var database = _stores();
        var now = DateTime.Now;
        ...
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s01` - testy `Step1...` zielone: z fałszywą bazą zadanie działa, gdy nic nie jest do wysłania (`Step1RunsWithFakeStoreWhenNothingIsDue`).
**Co powiedzieć:** przekazujemy fabrykę, a nie gotową bazę, bo stary kod otwierał połączenie przy każdym `Run()`. Gdybyśmy zrobili `: this(new LegacyDatabase())`, wyjątek poleciałby już w konstruktorze - zmienilibyśmy czas życia zależności i moment błędu.
**Snapshot:** `Step1/`  ·  **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s01 0 1`

### Krok 2: TimeProvider jako zależność

**Zmiany:**

1. Dodaj pole `private readonly TimeProvider _clock;` i drugi parametr konstruktora `TimeProvider clock`. Robimy to ręcznie: automatyczne wprowadzenie parametru dodałoby go do `Run()`, a potrzebujemy zależności konstruktora.
2. W konstruktorze bezargumentowym przekaż `TimeProvider.System` jako drugi argument.
3. W `Run()` zamień `var now = DateTime.Now;` na `var now = _clock.GetLocalNow().DateTime;`.

**Przed:**

```csharp
private readonly Func<IBookingStore> _stores;

public ShowtimeReminderJob()
    : this(() => new LegacyDatabase())
{
}

public ShowtimeReminderJob(Func<IBookingStore> stores)
{
    ArgumentNullException.ThrowIfNull(stores);
    _stores = stores;
}

public int Run()
{
    var database = _stores();
    var now = DateTime.Now;
```

**Po:**

```csharp
private readonly Func<IBookingStore> _stores;
private readonly TimeProvider _clock;

public ShowtimeReminderJob()
    : this(() => new LegacyDatabase(), TimeProvider.System)
{
}

public ShowtimeReminderJob(Func<IBookingStore> stores, TimeProvider clock)
{
    ArgumentNullException.ThrowIfNull(stores);
    ArgumentNullException.ThrowIfNull(clock);
    _stores = stores;
    _clock = clock;
}

public int Run()
{
    var database = _stores();
    var now = _clock.GetLocalNow().DateTime;
```

**Uruchom:** test zielony. Test `Step2ControlsTimeButStillHitsStaticMailer` pokazuje dwie rzeczy: przypadki bez wysyłki działają przy stałym zegarze, a przypadek "do wysłania" wciąż kończy się wyjątkiem SMTP.
**Co powiedzieć:** czas był ukrytym wejściem. Zegar czytamy w tym samym miejscu co wcześniej (po utworzeniu bazy), więc kolejność się nie zmienia. Następna przeszkoda jest widoczna w teście - statyczny mailer.
**Snapshot:** `Step2/`  ·  **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s01 1 2`

### Krok 3: Subclass and Override Method i pierwszy test

**Zmiany:**

1. Wydziel wywołanie `ReminderMailer.Send(...)` z `Run()` do metody `SendReminder(string to, string subject, string body)` (Extract Method).
2. Ustaw jej widoczność na `protected` i dopisz `virtual`.
3. Usuń `sealed` z deklaracji klasy, żeby dało się ją dziedziczyć.
4. W teście prywatna klasa zagnieżdżona `RecordingStep3Job` nadpisuje `SendReminder` i zapisuje wiadomości do listy - to jest **pierwszy prawdziwy test** tej klasy.

**Przed:**

```csharp
public sealed class ShowtimeReminderJob
{
    ...
            ReminderMailer.Send(booking.Email,
                "Przypomnienie: " + booking.Title,
                "Seans zaczyna sie o " + booking.Start.ToString("HH:mm", CultureInfo.InvariantCulture));
```

**Po:**

```csharp
public class ShowtimeReminderJob
{
    ...
    public int Run()
    {
        ...
            if (!booking.Reminded && minutes > 0 && minutes <= 120)
            {
                SendReminder(booking.Email,
                    "Przypomnienie: " + booking.Title,
                    "Seans zaczyna sie o " + booking.Start.ToString("HH:mm", CultureInfo.InvariantCulture));
                database.MarkReminded(booking.Id);
                sent++;
            }
        ...
    }

    protected virtual void SendReminder(string to, string subject, string body)
    {
        ReminderMailer.Send(to, subject, body);
    }
}
```

**Uruchom:** test zielony: `FirstRealTestForSteps3And4` - 3 przypadki z granicą 120/121 minut, już przypomniane i już rozpoczęte.
**Co powiedzieć:** to najtańszy seam, gdy nie możemy jeszcze zmienić konstruktora - ale ma cenę: klasa przestała być `sealed`, metoda stała się `virtual`, a test zależy od szczegółu implementacji (nazwy metody chronionej).
**Snapshot:** `Step3/`  ·  **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s01 2 3`

### Krok 4: seam z dziedziczenia na delegat

**Zmiany:**

1. Nowy plik `ReminderSender.cs` z delegatem `public delegate void ReminderSender(string to, string subject, string body);`.
2. Dodaj pole `private readonly ReminderSender _sender;` i trzeci parametr konstruktora `ReminderSender sender`; w konstruktorze bezargumentowym przekaż grupę metod `ReminderMailer.Send`.
3. W `SendReminder` zamień wywołanie statyczne na `_sender(to, subject, body);`, a potem wciel metodę w miejsce użycia (Inline Method): w `Run()` zostaje `_sender(...)`, metoda `SendReminder` znika.
4. Przywróć `sealed` na deklaracji klasy.
5. W teście podklasę `RecordingStep3Job` zastępuje lambda przekazana do konstruktora.

**Po (`ReminderSender.cs`, nowy plik):**

```csharp
/// <summary>Najwęższy seam dla powiadomień: delegat, w teście wystarczy lambda.</summary>
public delegate void ReminderSender(string to, string subject, string body);
```

**Przed (`ShowtimeReminderJob.cs`):**

```csharp
public class ShowtimeReminderJob
{
    private readonly Func<IBookingStore> _stores;
    private readonly TimeProvider _clock;

    public ShowtimeReminderJob()
        : this(() => new LegacyDatabase(), TimeProvider.System)
    {
    }

    public ShowtimeReminderJob(Func<IBookingStore> stores, TimeProvider clock)
    {
        ArgumentNullException.ThrowIfNull(stores);
        ArgumentNullException.ThrowIfNull(clock);
        _stores = stores;
        _clock = clock;
    }

    ...
    protected virtual void SendReminder(string to, string subject, string body)
    {
        ReminderMailer.Send(to, subject, body);
    }
}
```

**Po (`ShowtimeReminderJob.cs`):**

```csharp
public sealed class ShowtimeReminderJob
{
    private readonly Func<IBookingStore> _stores;
    private readonly TimeProvider _clock;
    private readonly ReminderSender _sender;

    public ShowtimeReminderJob()
        : this(() => new LegacyDatabase(), TimeProvider.System, ReminderMailer.Send)
    {
    }

    public ShowtimeReminderJob(Func<IBookingStore> stores, TimeProvider clock, ReminderSender sender)
    {
        ArgumentNullException.ThrowIfNull(stores);
        ArgumentNullException.ThrowIfNull(clock);
        ArgumentNullException.ThrowIfNull(sender);
        _stores = stores;
        _clock = clock;
        _sender = sender;
    }

    public int Run()
    {
        ...
                _sender(booking.Email,
                    "Przypomnienie: " + booking.Title,
                    "Seans zaczyna sie o " + booking.Start.ToString("HH:mm", CultureInfo.InvariantCulture));
                database.MarkReminded(booking.Id);
        ...
    }
}
```

**Uruchom:** test zielony - te same 3 przypadki dla `Step3` (podklasa) i `Step4` (lambda).
**Co powiedzieć:** pod ochroną testu z kroku 3 wymieniliśmy seam na najwęższy możliwy. Produkcja w domyślnym konstruktorze składa dokładnie te same implementacje co wcześniej - zmieniło się **miejsce tworzenia zależności**, nie reguła.
**Snapshot:** `Step4/`  ·  **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s01 3 4`

### Rozwiązanie i uzasadnienie

`Step4/ShowtimeReminderJob`: trzy zależności w konstruktorze, każda o najwęższym kontrakcie potrzebnym klientowi (`IBookingStore` z dwiema metodami, `TimeProvider`, `ReminderSender` z jedną sygnaturą). Reguła przypomnień nie zmieniła się ani o znak. Dopiero teraz można bezpiecznie dodać nową regułę biznesową (np. przypomnienie SMS), bo test widzi i czas, i wysyłki.

### Pułapki

- `: this(new LegacyDatabase())` w domyślnym konstruktorze: zmiana czasu życia i momentu wyjątku (test `Step1KeepsConnectionLifetimeOfProductionConstructor`).
- Interfejs "na zapas" z wszystkimi metodami `LegacyDatabase` zamiast dwóch potrzebnych.
- Seam, którego test nie może podstawić: interfejs `internal` w innym assembly bez `InternalsVisibleTo` albo klasa `sealed` w miejscu interfejsu czy delegatu.
- Zostawienie Subclass and Override na stałe: klasa otwarta do dziedziczenia (bez `sealed`, z metodą `virtual`) tylko dla testu.

### Pytanie do sali

Kiedy Subclass and Override jest lepszym pierwszym ruchem niż Parameterize Constructor?

## Scena s02. Extract Method Object - wycena zamówienia grupowego

**Temat ze slajdów:** 7.2. Obiekt metody (Extract Method Object)
**Namespace:** `Training.Workshop.M7.S02MethodObject` (katalog `csharp/src/Training.Workshop/M7/S02MethodObject`) · **Test:** `scripts/warsztat.sh --lang cs test m7/s02` (`S02EquivalenceTest`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** `GroupPricing.Quote` ma osiem splątanych zmiennych lokalnych i pętlę z dwoma wynikami, więc zwykły Extract Method się nie udaje. Przenosimy całe ciało dosłownie do obiektu `GroupQuoteCalculation`, zmienne robocze robimy polami i dopiero wtedy tniemy algorytm na nazwane kroki.

**Zasada:** Extract Method Object zamienia jedno wywołanie metody w krótko żyjący obiekt, którego pola niosą stan lokalny, dzięki czemu każdy blok może stać się metodą bez parametrów. Stosujemy go dopiero wtedy, gdy przepływ lokalnego stanu blokuje zwykłe ekstrakcje, w kolejności: skopiuj bez upraszczania, deleguj, porównaj, potem porządkuj.

**Efekt:** `Calculate()` czyta się jak sześć kroków wyceny, a publiczne API `GroupPricing` i `Quote` się nie zmieniły. Kolejność wywołań kroków staje się kontraktem, a obiekt musi powstawać na każde wywołanie, bo inaczej wyceny zaczną współdzielić stan.

**Różnica względem Javy:** zmienna `base` nazywa się `basePrice` (`base` to słowo kluczowe C#). Pola `GroupQuoteCalculation` celowo nie mają prefiksu `_`: krok 2 ma pokazać, że kod metody się nie zmienia, zmieniają się tylko deklaracje. Pole `basePrice` ma inicjalizator `Money.Zero` (typ nie jest nullowalny), w Javie było `null` do pierwszego przypisania.

### Co widzimy

`GroupPricing.Quote` liczy cenę zamówienia (także grupowego): cena formatu, zniżki, poranek, okulary 3D, VIP, rabat 10% od 10 biletów, opłaty online i punkty. Osiem zmiennych lokalnych karmi się nawzajem. Pętla ma dwa wyjścia (`tickets`, `count`) i trzy wejścia robocze.

```csharp
var tickets = Money.Zero;
var count = 0;
foreach (var type in order.TicketTypes)
{
    ...
    var price = basePrice.Minus(basePrice.Percent(discount));
    if (morning) { price = price.Minus(Money.Of("5.00")); }
    if (glasses) { price = price.Plus(Money.Of("3.00")); }
    tickets = tickets.Plus(price);
    count++;
}
```

Spróbuj ⌥⌘M na pętli: pętla ma dwie wartości wyjściowe, więc Rider nie da metody z jednym wynikiem - najwyżej zaproponuje parametry `out`, co tylko przenosi splątanie do sygnatury. To jest moment na Method Object.

### Krok 1: Extract Method Object - kopia bez upraszczania

**Zmiany:**

1. Powstaje nowa klasa `GroupQuoteCalculation` z polem `order` ustawianym w konstruktorze i metodą `Calculate()`. Jeden obiekt tej klasy to jedno wykonanie wyceny.
2. Ciało metody `GroupPricing.Quote` kopiujemy do `Calculate()` dosłownie, bez żadnych uproszczeń. Dzięki temu test porównuje tę samą logikę, tylko w innym miejscu.
3. W `GroupPricing.Quote` zostaje jedna linia, która tworzy nowy obiekt i woła `Calculate()`. Publiczne API się nie zmienia.
4. Rider nie ma automatycznej refaktoryzacji Replace Method with Method Object, dlatego ten ruch robimy ręcznie.

**Przed (`GroupPricing.cs`):**

```csharp
public Quote Quote(GroupOrder order)
{
    Money basePrice;
    switch (order.Format)
    {
        case "IMAX": basePrice = Money.Of("40.00"); break;
        case "3D": basePrice = Money.Of("32.00"); break;
        default: basePrice = Money.Of("25.00"); break;
    }
    var morning = order.Start < new TimeOnly(12, 0);
    var glasses = order.Format == "3D" && !order.OwnGlasses;
    var tickets = Money.Zero;
    var count = 0;
    foreach (var type in order.TicketTypes)
    {
        var discount = type switch
        {
            "STUDENT" => 25,
            "SENIOR" => 30,
            "CHILD" => 40,
            _ => 0,
        };
        var price = basePrice.Minus(basePrice.Percent(discount));
        if (morning)
        {
            price = price.Minus(Money.Of("5.00"));
        }
        if (glasses)
        {
            price = price.Plus(Money.Of("3.00"));
        }
        tickets = tickets.Plus(price);
        count++;
    }
    tickets = tickets.Plus(Money.Of("10.00").Times(order.VipSeats));
    if (count >= 10)
    {
        tickets = tickets.Minus(tickets.Percent(10));
    }
    var fees = order.Online ? Money.Of("2.00").Times(count) : Money.Zero;
    var total = tickets.Plus(fees);
    var points = (int)tickets.Amount / 10;
    return new Quote(tickets, fees, total, points);
}
```

**Po (`GroupPricing.cs`):**

```csharp
public Quote Quote(GroupOrder order)
{
    return new GroupQuoteCalculation(order).Calculate();
}
```

**Po (`GroupQuoteCalculation.cs`, nowa klasa):**

```csharp
internal sealed class GroupQuoteCalculation
{
    private readonly GroupOrder order;

    internal GroupQuoteCalculation(GroupOrder order)
    {
        this.order = order;
    }

    internal Quote Calculate()
    {
        Money basePrice;
        switch (order.Format)
        {
            case "IMAX": basePrice = Money.Of("40.00"); break;
            case "3D": basePrice = Money.Of("32.00"); break;
            default: basePrice = Money.Of("25.00"); break;
        }
        var morning = order.Start < new TimeOnly(12, 0);
        var glasses = order.Format == "3D" && !order.OwnGlasses;
        var tickets = Money.Zero;
        var count = 0;
        foreach (var type in order.TicketTypes)
        {
            var discount = type switch
            {
                "STUDENT" => 25,
                "SENIOR" => 30,
                "CHILD" => 40,
                _ => 0,
            };
            var price = basePrice.Minus(basePrice.Percent(discount));
            if (morning)
            {
                price = price.Minus(Money.Of("5.00"));
            }
            if (glasses)
            {
                price = price.Plus(Money.Of("3.00"));
            }
            tickets = tickets.Plus(price);
            count++;
        }
        tickets = tickets.Plus(Money.Of("10.00").Times(order.VipSeats));
        if (count >= 10)
        {
            tickets = tickets.Minus(tickets.Percent(10));
        }
        var fees = order.Online ? Money.Of("2.00").Times(count) : Money.Zero;
        var total = tickets.Plus(fees);
        var points = (int)tickets.Amount / 10;
        return new Quote(tickets, fees, total, points);
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s02` - 24 testy zielone.
**Co powiedzieć:** najpierw kopiujemy kod, delegujemy do kopii i porównujemy wyniki, a sprzątamy dopiero potem. Obiekt metody powstaje na każde wywołanie, więc nie ma współdzielonego stanu między wycenami.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s02 0 1`

### Krok 2: zmienne lokalne jako pola

**Zmiany:**

1. Pięć zmiennych roboczych metody `Calculate()` (`basePrice`, `morning`, `glasses`, `tickets`, `count`) zamieniamy na prywatne pola klasy `GroupQuoteCalculation` (Introduce Field, ⌃T).
2. W metodzie znikają deklaracje tych zmiennych, a zostają same przypisania. `tickets` i `count` dostają wartość początkową już przy deklaracji pola (`count` to domyślne 0).
3. Kolejność obliczeń zostaje taka sama. Zmienne używane tylko na końcu (`fees`, `total`, `points`) pozostają lokalne.

**Przed (`GroupQuoteCalculation.cs`):**

```csharp
internal sealed class GroupQuoteCalculation
{
    private readonly GroupOrder order;

    internal GroupQuoteCalculation(GroupOrder order)
    {
        this.order = order;
    }

    internal Quote Calculate()
    {
        Money basePrice;
        switch (order.Format)
        {
            case "IMAX": basePrice = Money.Of("40.00"); break;
            case "3D": basePrice = Money.Of("32.00"); break;
            default: basePrice = Money.Of("25.00"); break;
        }
        var morning = order.Start < new TimeOnly(12, 0);
        var glasses = order.Format == "3D" && !order.OwnGlasses;
        var tickets = Money.Zero;
        var count = 0;
        foreach (var type in order.TicketTypes)
        {
            var discount = type switch
            {
                "STUDENT" => 25,
                "SENIOR" => 30,
                "CHILD" => 40,
                _ => 0,
            };
            var price = basePrice.Minus(basePrice.Percent(discount));
            if (morning)
            {
                price = price.Minus(Money.Of("5.00"));
            }
            if (glasses)
            {
                price = price.Plus(Money.Of("3.00"));
            }
            tickets = tickets.Plus(price);
            count++;
        }
        tickets = tickets.Plus(Money.Of("10.00").Times(order.VipSeats));
        if (count >= 10)
        {
            tickets = tickets.Minus(tickets.Percent(10));
        }
        var fees = order.Online ? Money.Of("2.00").Times(count) : Money.Zero;
        var total = tickets.Plus(fees);
        var points = (int)tickets.Amount / 10;
        return new Quote(tickets, fees, total, points);
    }
}
```

**Po (`GroupQuoteCalculation.cs`):**

```csharp
internal sealed class GroupQuoteCalculation
{
    private readonly GroupOrder order;
    private Money basePrice = Money.Zero;
    private bool morning;
    private bool glasses;
    private Money tickets = Money.Zero;
    private int count;

    internal GroupQuoteCalculation(GroupOrder order)
    {
        this.order = order;
    }

    internal Quote Calculate()
    {
        switch (order.Format)
        {
            case "IMAX": basePrice = Money.Of("40.00"); break;
            case "3D": basePrice = Money.Of("32.00"); break;
            default: basePrice = Money.Of("25.00"); break;
        }
        morning = order.Start < new TimeOnly(12, 0);
        glasses = order.Format == "3D" && !order.OwnGlasses;
        foreach (var type in order.TicketTypes)
        {
            var discount = type switch
            {
                "STUDENT" => 25,
                "SENIOR" => 30,
                "CHILD" => 40,
                _ => 0,
            };
            var price = basePrice.Minus(basePrice.Percent(discount));
            if (morning)
            {
                price = price.Minus(Money.Of("5.00"));
            }
            if (glasses)
            {
                price = price.Plus(Money.Of("3.00"));
            }
            tickets = tickets.Plus(price);
            count++;
        }
        tickets = tickets.Plus(Money.Of("10.00").Times(order.VipSeats));
        if (count >= 10)
        {
            tickets = tickets.Minus(tickets.Percent(10));
        }
        var fees = order.Online ? Money.Of("2.00").Times(count) : Money.Zero;
        var total = tickets.Plus(fees);
        var points = (int)tickets.Amount / 10;
        return new Quote(tickets, fees, total, points);
    }
}
```

(klasa `GroupPricing` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** teraz każdy blok może zostać metodą bez parametrów i bez wielu wyjść - stan niosą pola. To działa tylko dlatego, że obiekt żyje jedno wywołanie.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s02 1 2`

### Krok 3: Extract Method wewnątrz obiektu

**Zmiany:**

1. Z metody `Calculate()` wydzielamy kolejno `ReadConditions`, `AddTickets`, `AddVipSeats`, `ApplyGroupDiscount`, `BookingFees` i `LoyaltyPoints` (Extract Method, ⌥⌘M). Żadna z nich nie potrzebuje parametrów, bo stan niosą pola.
2. Z ciała pętli w `AddTickets` wydzielamy jeszcze `TicketPrice(type)` z ceną jednego biletu i statyczną `DiscountPercent(type)` z procentem zniżki.
3. Zmienne `total` i `points` znikają: ich wyrażenia trafiają wprost do wywołania konstruktora `Quote` (Inline Variable, ⌥⌘N).
4. W `ReadConditions` instrukcja `switch` staje się wyrażeniem `switch` z jednym przypisaniem do `basePrice`; Rider sam proponuje tę zamianę.

**Przed (`GroupQuoteCalculation.cs`):**

```csharp
internal Quote Calculate()
{
    switch (order.Format)
    {
        case "IMAX": basePrice = Money.Of("40.00"); break;
        case "3D": basePrice = Money.Of("32.00"); break;
        default: basePrice = Money.Of("25.00"); break;
    }
    morning = order.Start < new TimeOnly(12, 0);
    glasses = order.Format == "3D" && !order.OwnGlasses;
    foreach (var type in order.TicketTypes)
    {
        var discount = type switch
        {
            "STUDENT" => 25,
            "SENIOR" => 30,
            "CHILD" => 40,
            _ => 0,
        };
        var price = basePrice.Minus(basePrice.Percent(discount));
        if (morning)
        {
            price = price.Minus(Money.Of("5.00"));
        }
        if (glasses)
        {
            price = price.Plus(Money.Of("3.00"));
        }
        tickets = tickets.Plus(price);
        count++;
    }
    tickets = tickets.Plus(Money.Of("10.00").Times(order.VipSeats));
    if (count >= 10)
    {
        tickets = tickets.Minus(tickets.Percent(10));
    }
    var fees = order.Online ? Money.Of("2.00").Times(count) : Money.Zero;
    var total = tickets.Plus(fees);
    var points = (int)tickets.Amount / 10;
    return new Quote(tickets, fees, total, points);
}
```

**Po (`GroupQuoteCalculation.cs`):**

```csharp
internal Quote Calculate()
{
    ReadConditions();
    AddTickets();
    AddVipSeats();
    ApplyGroupDiscount();
    var fees = BookingFees();
    return new Quote(tickets, fees, tickets.Plus(fees), LoyaltyPoints());
}

private void ReadConditions()
{
    basePrice = order.Format switch
    {
        "IMAX" => Money.Of("40.00"),
        "3D" => Money.Of("32.00"),
        _ => Money.Of("25.00"),
    };
    morning = order.Start < new TimeOnly(12, 0);
    glasses = order.Format == "3D" && !order.OwnGlasses;
}

private void AddTickets()
{
    foreach (var type in order.TicketTypes)
    {
        tickets = tickets.Plus(TicketPrice(type));
        count++;
    }
}

private Money TicketPrice(string type)
{
    var price = basePrice.Minus(basePrice.Percent(DiscountPercent(type)));
    if (morning)
    {
        price = price.Minus(Money.Of("5.00"));
    }
    if (glasses)
    {
        price = price.Plus(Money.Of("3.00"));
    }
    return price;
}

private static int DiscountPercent(string type)
{
    return type switch
    {
        "STUDENT" => 25,
        "SENIOR" => 30,
        "CHILD" => 40,
        _ => 0,
    };
}

private void AddVipSeats()
{
    tickets = tickets.Plus(Money.Of("10.00").Times(order.VipSeats));
}

private void ApplyGroupDiscount()
{
    if (count >= 10)
    {
        tickets = tickets.Minus(tickets.Percent(10));
    }
}

private Money BookingFees()
{
    return order.Online ? Money.Of("2.00").Times(count) : Money.Zero;
}

private int LoyaltyPoints()
{
    return (int)tickets.Amount / 10;
}
```

(pola i konstruktor bez zmian)

**Uruchom:** test zielony - w tym przypadek z rabatem 23.125 zaokrąglonym do 23.13.
**Co powiedzieć:** kolejność wywołań jest kontraktem: rabat grupowy liczony po dodaniu VIP, punkty po rabacie. Metody z efektem na polach czytają się jak kroki algorytmu.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s02 2 3`

### Rozwiązanie i uzasadnienie

`Step3/GroupQuoteCalculation`: jedno wykonanie wyceny jako obiekt, sześć nazwanych kroków. Publiczne API `GroupPricing` i kontrakt `Quote` bez zmian. Porównaj ze sceną s05: tam dane łatwo przechodzą między etapami, więc Method Object byłby zbędny.

### Pułapki

- Obiekt metody jako pole usługi (`private readonly GroupQuoteCalculation _calc`) - pola przeżyją wywołanie i wyceny zaczną się mieszać.
- Upraszczanie w trakcie kopiowania (np. `count` zastąpione `order.TicketTypes.Count` przed testem).
- Funkcje lokalne w `Quote` domykające zmienne zamiast obiektu metody - kompilują się, ale stan dalej jest splątany, tylko ukryty w domknięciu. (Odpowiednik javowej pułapki z niestatyczną klasą wewnętrzną, która ukrywa referencję do obiektu zewnętrznego; klasa zagnieżdżona w C# takiej referencji nie ma.)
- Zmiana momentu odczytu danych (np. `order.Start` czytane w konstruktorze zamiast w `Calculate()`).

### Pytanie do sali

Po co w ogóle Method Object, skoro można zwrócić krotkę albo rekord `(tickets, count)` z wydzielonej pętli?

## Scena s03. Break Responsibilities - walidacja, wycena, powiadomienie

**Temat ze slajdów:** 7.3. Podział odpowiedzialności (Break Responsibilities); 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność
**Namespace:** `Training.Workshop.M7.S03BreakResponsibilities` (katalog `csharp/src/Training.Workshop/M7/S03BreakResponsibilities`) · **Test:** `scripts/warsztat.sh --lang cs test m7/s03` (`S03EquivalenceTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `BookingDesk.Book` waliduje prośbę, wycenia miejsca i wysyła powiadomienie, czyli ma trzy powody zmiany od trzech różnych działów kina. Wydzielamy po jednej klasie na raz: `BookingValidator`, `TicketPricer` z rekordem `Pricing` i `BookingNotifier`.

**Zasada:** Break Responsibilities dzieli klasę według powodów zmiany, a nie według liczby linii czy metod. Wydzielamy spójny klaster, stara klasa zostaje delegującą fasadą, a każdy stan ma dokładnie jednego właściciela, bez dwóch kopii.

**Efekt:** `BookingDesk` tylko składa kroki w tej samej kolejności co wcześniej, a publiczny konstruktor i `Book` są bez zmian, więc klienci niczego nie zauważają. `Outbox` należy wyłącznie do notifiera, a w prawdziwym systemie trzeba jeszcze pilnować granic transakcji między nowymi klasami.

**Różnica względem Javy:** `FirstError` zwraca `string?` (`null` = brak błędu) zamiast `Optional<String>`, a kwoty są typu `decimal`. Konstruktor z trzema współpracownikami jest `internal` (w Javie pakietowy), a nowe klasy są `internal sealed`.

### Co widzimy

`BookingDesk.Book` waliduje prośbę, wycenia miejsca i wysyła powiadomienie do `Outbox`. Trzy powody zmiany: reguły walidacji (obsługa klienta), cennik (finanse), treść wiadomości (marketing). Komentarze `// walidacja`, `// wycena`, `// powiadomienie` wyznaczają klastry. Test obserwuje wynik i zawartość skrzynki nadawczej.

```csharp
var total = 0m;
var vipSeats = 0;
foreach (var seat in request.Seats) { ... }

// powiadomienie
var text = "Rezerwacja " + request.Seats.Count + " miejsc";
if (vipSeats > 0) { ... }
```

### Krok 1: Extract Class - walidacja

**Zmiany:**

1. Blok `// walidacja` z metody `BookingDesk.Book` wydzielamy do metody `FirstError(request)` (Extract Method, ⌥⌘M), a potem przenosimy do nowej klasy `BookingValidator` (Move, F6). Reguły walidacji mają odtąd własnego właściciela.
2. Metoda zwraca `string?`: każde `return "ERROR: ..."` zostaje bez zmian, a brak błędu to `return null` na końcu. Kolejność kontroli się nie zmienia.
3. `BookingDesk` dostaje pole `_validator`, a `Book` zaczyna się od sprawdzenia wyniku `FirstError` i zwraca błąd, jeśli jest.

**Przed (`BookingDesk.cs`):**

```csharp
public string Book(BookingRequest request)
{
    // walidacja
    if (request.Email == null || !request.Email.Contains('@'))
    {
        return "ERROR: niepoprawny e-mail";
    }
    if (request.Seats.Count == 0)
    {
        return "ERROR: brak miejsc";
    }
    foreach (var seat in request.Seats)
    {
        if (!Regex.IsMatch(seat, "^[A-L][0-9]{1,2}$"))
        {
            return "ERROR: niepoprawne miejsce " + seat;
        }
    }

    // wycena
    var basePrice = request.Format switch
    {
        "IMAX" => 40.00m,
        "3D" => 32.00m,
        _ => 25.00m,
    };
    var total = 0m;
    var vipSeats = 0;
    foreach (var seat in request.Seats)
    {
        total += basePrice;
        if (int.Parse(seat[1..], CultureInfo.InvariantCulture) >= 10)
        {
            total += 10.00m;
            vipSeats++;
        }
    }

    // powiadomienie
    var text = "Rezerwacja " + request.Seats.Count + " miejsc";
    if (vipSeats > 0)
    {
        text = text + " (VIP: " + vipSeats + ")";
    }
    _outbox.Send(request.Email, text + ", do zaplaty " + total.ToString(CultureInfo.InvariantCulture));
    return "OK " + total.ToString(CultureInfo.InvariantCulture);
}
```

**Po (`BookingValidator.cs`, nowa klasa):**

```csharp
internal sealed class BookingValidator
{
    internal string? FirstError(BookingRequest request)
    {
        if (request.Email == null || !request.Email.Contains('@'))
        {
            return "ERROR: niepoprawny e-mail";
        }
        if (request.Seats.Count == 0)
        {
            return "ERROR: brak miejsc";
        }
        foreach (var seat in request.Seats)
        {
            if (!Regex.IsMatch(seat, "^[A-L][0-9]{1,2}$"))
            {
                return "ERROR: niepoprawne miejsce " + seat;
            }
        }
        return null;
    }
}
```

**Po (`BookingDesk.cs`):**

```csharp
private readonly BookingValidator _validator = new();

public string Book(BookingRequest request)
{
    var error = _validator.FirstError(request);
    if (error != null)
    {
        return error;
    }

    // wycena
    var basePrice = request.Format switch
    {
        "IMAX" => 40.00m,
        "3D" => 32.00m,
        _ => 25.00m,
    };
    var total = 0m;
    var vipSeats = 0;
    foreach (var seat in request.Seats)
    {
        total += basePrice;
        if (int.Parse(seat[1..], CultureInfo.InvariantCulture) >= 10)
        {
            total += 10.00m;
            vipSeats++;
        }
    }

    // powiadomienie
    var text = "Rezerwacja " + request.Seats.Count + " miejsc";
    if (vipSeats > 0)
    {
        text = text + " (VIP: " + vipSeats + ")";
    }
    _outbox.Send(request.Email!, text + ", do zaplaty " + total.ToString(CultureInfo.InvariantCulture));
    return "OK " + total.ToString(CultureInfo.InvariantCulture);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s03` - 20 testów zielonych (w tym priorytet: zły e-mail przed brakiem miejsc).
**Co powiedzieć:** kolejność kontroli jest częścią kontraktu, bo klient dostaje tylko pierwszy znaleziony błąd.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s03 0 1`

### Krok 2: Extract Class - wycena z wynikiem jako rekord

**Zmiany:**

1. Powstaje rekord `Pricing` z dwoma wynikami wyceny: `Total` (suma) i `VipSeats` (liczba miejsc VIP potrzebna w powiadomieniu).
2. Blok `// wycena` z `BookingDesk.Book` przenosimy do metody `Price(request)` w nowej klasie `TicketPricer` (Extract Method, ⌥⌘M, potem Move, F6). Zamiast dwóch zmiennych lokalnych metoda zwraca jeden obiekt `Pricing`.
3. `BookingDesk` dostaje pole `_pricer`, a powiadomienie i wynik metody czytają wartości z `pricing`.

**Przed (`BookingDesk.cs`):**

```csharp
public string Book(BookingRequest request)
{
    var error = _validator.FirstError(request);
    if (error != null)
    {
        return error;
    }

    // wycena
    var basePrice = request.Format switch
    {
        "IMAX" => 40.00m,
        "3D" => 32.00m,
        _ => 25.00m,
    };
    var total = 0m;
    var vipSeats = 0;
    foreach (var seat in request.Seats)
    {
        total += basePrice;
        if (int.Parse(seat[1..], CultureInfo.InvariantCulture) >= 10)
        {
            total += 10.00m;
            vipSeats++;
        }
    }

    // powiadomienie
    var text = "Rezerwacja " + request.Seats.Count + " miejsc";
    if (vipSeats > 0)
    {
        text = text + " (VIP: " + vipSeats + ")";
    }
    _outbox.Send(request.Email!, text + ", do zaplaty " + total.ToString(CultureInfo.InvariantCulture));
    return "OK " + total.ToString(CultureInfo.InvariantCulture);
}
```

**Po (`Pricing.cs`, nowy rekord):**

```csharp
internal sealed record Pricing(decimal Total, int VipSeats);
```

**Po (`TicketPricer.cs`, nowa klasa):**

```csharp
internal sealed class TicketPricer
{
    internal Pricing Price(BookingRequest request)
    {
        var basePrice = request.Format switch
        {
            "IMAX" => 40.00m,
            "3D" => 32.00m,
            _ => 25.00m,
        };
        var total = 0m;
        var vipSeats = 0;
        foreach (var seat in request.Seats)
        {
            total += basePrice;
            if (int.Parse(seat[1..], CultureInfo.InvariantCulture) >= 10)
            {
                total += 10.00m;
                vipSeats++;
            }
        }
        return new Pricing(total, vipSeats);
    }
}
```

**Po (`BookingDesk.cs`):**

```csharp
private readonly TicketPricer _pricer = new();

public string Book(BookingRequest request)
{
    var error = _validator.FirstError(request);
    if (error != null)
    {
        return error;
    }
    var pricing = _pricer.Price(request);

    // powiadomienie
    var text = "Rezerwacja " + request.Seats.Count + " miejsc";
    if (pricing.VipSeats > 0)
    {
        text = text + " (VIP: " + pricing.VipSeats + ")";
    }
    _outbox.Send(request.Email!, text + ", do zaplaty " + pricing.Total.ToString(CultureInfo.InvariantCulture));
    return "OK " + pricing.Total.ToString(CultureInfo.InvariantCulture);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** `VipSeats` potrzebuje powiadomienie, a liczy cennik - rekord jawnie opisuje ten przepływ zamiast ukrytej zmiennej lokalnej.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s03 1 2`

### Krok 3: Extract Class - powiadomienie, BookingDesk jako orkiestrator

**Zmiany:**

1. Blok `// powiadomienie` z `BookingDesk.Book` przenosimy do metody `BookingConfirmed(request, pricing)` w nowej klasie `BookingNotifier` (Extract Method, ⌥⌘M, potem Move, F6).
2. Pole z `Outbox` przechodzi do `BookingNotifier`. `BookingDesk` już go nie przechowuje, więc skrzynka nadawcza ma jednego właściciela.
3. Publiczny konstruktor `BookingDesk(Outbox)` zostaje dla klientów, ale tylko składa współpracowników i przekazuje ich do nowego konstruktora `internal` przez `: this(...)`.
4. Metoda `Book` składa trzy kroki w tej samej kolejności co wcześniej: walidacja, wycena, powiadomienie.

**Przed (`BookingDesk.cs`):**

```csharp
public sealed class BookingDesk
{
    private readonly Outbox _outbox;
    private readonly BookingValidator _validator = new();
    private readonly TicketPricer _pricer = new();

    public BookingDesk(Outbox outbox)
    {
        ArgumentNullException.ThrowIfNull(outbox);
        _outbox = outbox;
    }

    public string Book(BookingRequest request)
    {
        var error = _validator.FirstError(request);
        if (error != null)
        {
            return error;
        }
        var pricing = _pricer.Price(request);

        // powiadomienie
        var text = "Rezerwacja " + request.Seats.Count + " miejsc";
        if (pricing.VipSeats > 0)
        {
            text = text + " (VIP: " + pricing.VipSeats + ")";
        }
        _outbox.Send(request.Email!, text + ", do zaplaty " + pricing.Total.ToString(CultureInfo.InvariantCulture));
        return "OK " + pricing.Total.ToString(CultureInfo.InvariantCulture);
    }
}
```

**Po (`BookingNotifier.cs`, nowa klasa):**

```csharp
internal sealed class BookingNotifier
{
    private readonly Outbox _outbox;

    internal BookingNotifier(Outbox outbox)
    {
        ArgumentNullException.ThrowIfNull(outbox);
        _outbox = outbox;
    }

    internal void BookingConfirmed(BookingRequest request, Pricing pricing)
    {
        var text = "Rezerwacja " + request.Seats.Count + " miejsc";
        if (pricing.VipSeats > 0)
        {
            text = text + " (VIP: " + pricing.VipSeats + ")";
        }
        _outbox.Send(request.Email!, text + ", do zaplaty " + pricing.Total.ToString(CultureInfo.InvariantCulture));
    }
}
```

**Po (`BookingDesk.cs`):**

```csharp
public sealed class BookingDesk
{
    private readonly BookingValidator _validator;
    private readonly TicketPricer _pricer;
    private readonly BookingNotifier _notifier;

    public BookingDesk(Outbox outbox)
        : this(new BookingValidator(), new TicketPricer(), new BookingNotifier(outbox))
    {
    }

    internal BookingDesk(BookingValidator validator, TicketPricer pricer, BookingNotifier notifier)
    {
        ArgumentNullException.ThrowIfNull(validator);
        ArgumentNullException.ThrowIfNull(pricer);
        ArgumentNullException.ThrowIfNull(notifier);
        _validator = validator;
        _pricer = pricer;
        _notifier = notifier;
    }

    public string Book(BookingRequest request)
    {
        var error = _validator.FirstError(request);
        if (error != null)
        {
            return error;
        }
        var pricing = _pricer.Price(request);
        _notifier.BookingConfirmed(request, pricing);
        return "OK " + pricing.Total.ToString(CultureInfo.InvariantCulture);
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** klasa składa kroki, ale nie zna ich szczegółów. Stan (`Outbox`) ma jednego właściciela.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s03 2 3`

### Rozwiązanie i uzasadnienie

`Step3/BookingDesk` z trzema współpracownikami. Publiczne API bez zmian, więc klienci niczego nie zauważają. Kierunek zależności jest czytelny: orkiestrator zna usługi, usługi nie znają orkiestratora.

### Pułapki

- Podział według liczby linii, a nie powodu zmiany.
- Dwie kopie stanu (np. `Outbox` w `BookingDesk` i w `BookingNotifier`).
- Przeniesienie powiadomienia przed wycenę "bo tak ładniej" - zmiana kolejności efektów.
- W prawdziwym systemie: rozdzielenie transakcji (zapis i wysyłka w innych granicach).

### Pytanie do sali

Czy `TicketPricer` powinien dostać `BookingRequest`, czy tylko format i listę miejsc?

## Scena s04. Remove Duplication - rabat grupowy w kasie i w sklepie

**Temat ze slajdów:** 7.4. Usunięcie powtórzeń (Remove Duplication)
**Namespace:** `Training.Workshop.M7.S04RemoveDuplication` (katalog `csharp/src/Training.Workshop/M7/S04RemoveDuplication`) · **Test:** `scripts/warsztat.sh --lang cs test m7/s04` (`S04EquivalenceTest`, `S04RoundingDecisionTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Reguła "10 i więcej biletów to 10% rabatu" żyje w `BoxOffice` i `WebShop`, zapisana zupełnie inaczej i z innym zaokrągleniem. Najpierw ujednolicamy zapis, żeby różnica stała się widoczna, potem świadomie decydujemy o zaokrągleniu i wydzielamy regułę do `GroupDiscount`.

**Zasada:** Remove Duplication łączy fragmenty reprezentujące tę samą wiedzę, czyli regułę, która zmienia się razem, a nie podobny tekst. Podobne reguły z niezależnych kontekstów mogą celowo żyć osobno, a wspólna metoda z flagą "żeby nic nie zmienić" zwykle utrwala przypadkową różnicę.

**Efekt:** Reguła rabatu ma jednego właściciela, a opłata online zostaje jawnie w `WebShop`. Zachowanie świadomie się zmienia: w przypadku brzegowym sklep zaokrągla teraz `MidpointRounding.AwayFromZero` (HALF_UP) jak kasa i klient płaci grosz mniej, co trafia do osobnego commita jako zmiana kontraktu.

**Różnica względem Javy:** `BigDecimal` to `decimal`, `setScale(2, HALF_UP)` to `Math.Round(x, 2, MidpointRounding.AwayFromZero)`, `setScale(2, HALF_EVEN)` to `Math.Round(x, 2, MidpointRounding.ToEven)`, a stream w sklepie to LINQ `prices.Sum()`. Test formatuje wynik przez `ToString("0.00")` (odpowiednik `toPlainString()`), bo `decimal` pustego koszyka to `0` bez skali.

### Co widzimy

Reguła "10+ biletów = -10%" żyje w dwóch miejscach, zapisana inaczej: `BoxOffice` (pętla, `> 9`, `* 0.10m`, `AwayFromZero`) i `WebShop` (LINQ `Sum()`, `>= 10`, `x * 10 / 100`, **`ToEven`**, czyli zaokrąglenie bankierskie HALF_EVEN). Tekstowo niepodobne, ale to ta sama wiedza. Czy różnica w zaokrągleniu to decyzja, czy przypadek?

```csharp
// BoxOffice
var discount = Math.Round(sum * 0.10m, 2, MidpointRounding.AwayFromZero);
// WebShop
tickets -= Math.Round(tickets * 10 / 100, 2, MidpointRounding.ToEven);
```

Test `S04RoundingDecisionTest` pokazuje przypadek brzegowy: 3 x student 2D (18.75) + 7 x normalny = 231.25, rabat 23.125. Kasa odejmuje 23.13, sklep 23.12.

### Krok 1: ujednolicenie zapisu (bez zmiany zachowania)

**Zmiany:**

1. W `BoxOffice` i `WebShop` liczby z reguły rabatu dostają nazwy `GroupSize` i `GroupDiscount` (Introduce Field jako `const`, ⌃T).
2. W `BoxOffice` zmienna `sum` nazywa się teraz `tickets` (Rename, ⇧F6), a warunek `> 9` zmienia się na równoważny `>= GroupSize`.
3. W `WebShop` LINQ-owe `Sum()` zamieniamy na taką samą pętlę jak w kasie, a parametr `prices` nazywa się `ticketPrices`.
4. W `WebShop` rabat liczony jako `x * 10 / 100` zapisujemy jako mnożenie przez stałą, ale zaokrąglenie `MidpointRounding.ToEven` celowo zostaje. Dzięki temu jedyna różnica w regule rabatu stoi w jednej, widocznej linii.

**Przed (`BoxOffice.cs`):**

```csharp
public sealed class BoxOffice
{
    public decimal Total(IReadOnlyList<decimal> ticketPrices)
    {
        var sum = 0m;
        foreach (var price in ticketPrices)
        {
            sum += price;
        }
        if (ticketPrices.Count > 9)
        {
            var discount = Math.Round(sum * 0.10m, 2, MidpointRounding.AwayFromZero);
            sum -= discount;
        }
        return Math.Round(sum, 2, MidpointRounding.AwayFromZero);
    }
}
```

**Po (`BoxOffice.cs`):**

```csharp
public sealed class BoxOffice
{
    private const int GroupSize = 10;
    private const decimal GroupDiscount = 0.10m;

    public decimal Total(IReadOnlyList<decimal> ticketPrices)
    {
        var tickets = 0m;
        foreach (var price in ticketPrices)
        {
            tickets += price;
        }
        if (ticketPrices.Count >= GroupSize)
        {
            var discount = Math.Round(tickets * GroupDiscount, 2, MidpointRounding.AwayFromZero);
            tickets -= discount;
        }
        return Math.Round(tickets, 2, MidpointRounding.AwayFromZero);
    }
}
```

**Przed (`WebShop.cs`):**

```csharp
public sealed class WebShop
{
    private const decimal Fee = 2.00m;

    public decimal Total(IReadOnlyList<decimal> prices)
    {
        var tickets = prices.Sum();
        if (prices.Count >= 10)
        {
            tickets -= Math.Round(tickets * 10 / 100, 2, MidpointRounding.ToEven);
        }
        var fees = Fee * prices.Count;
        return Math.Round(tickets + fees, 2, MidpointRounding.AwayFromZero);
    }
}
```

**Po (`WebShop.cs`):**

```csharp
public sealed class WebShop
{
    private const int GroupSize = 10;
    private const decimal GroupDiscount = 0.10m;
    private const decimal Fee = 2.00m;

    public decimal Total(IReadOnlyList<decimal> ticketPrices)
    {
        var tickets = 0m;
        foreach (var price in ticketPrices)
        {
            tickets += price;
        }
        if (ticketPrices.Count >= GroupSize)
        {
            var discount = Math.Round(tickets * GroupDiscount, 2, MidpointRounding.ToEven);
            tickets -= discount;
        }
        var fees = Fee * ticketPrices.Count;
        return Math.Round(tickets + fees, 2, MidpointRounding.AwayFromZero);
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s04` - wszystko zielone, sklep nadal daje 228.13 w przypadku brzegowym (`StartAndStep1KeepTheHistoricalWebRounding`).
**Co powiedzieć:** po ujednoliceniu obie wersje różnią się jedną linią. Różnica przestała być ukryta w formie zapisu i można o niej rozmawiać z biznesem.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s04 0 1`

### Krok 2: decyzja - AwayFromZero także w sklepie (zmiana kontraktu)

**Zmiany:**

1. W metodzie `WebShop.Total` tryb zaokrąglenia rabatu zmienia się z `MidpointRounding.ToEven` na `MidpointRounding.AwayFromZero`, czyli na taki sam jak w kasie. Poprawiamy go ręcznie, bo żadna refaktoryzacja nie zmienia zachowania.
2. To jedyna zmiana w kroku. Trafia do osobnego commita z opisem decyzji, bo w przypadku brzegowym zmienia kwotę dla klienta.

**Przed (`WebShop.cs`):**

```csharp
public decimal Total(IReadOnlyList<decimal> ticketPrices)
{
    var tickets = 0m;
    foreach (var price in ticketPrices)
    {
        tickets += price;
    }
    if (ticketPrices.Count >= GroupSize)
    {
        var discount = Math.Round(tickets * GroupDiscount, 2, MidpointRounding.ToEven);
        tickets -= discount;
    }
    var fees = Fee * ticketPrices.Count;
    return Math.Round(tickets + fees, 2, MidpointRounding.AwayFromZero);
}
```

**Po (`WebShop.cs`):**

```csharp
public decimal Total(IReadOnlyList<decimal> ticketPrices)
{
    var tickets = 0m;
    foreach (var price in ticketPrices)
    {
        tickets += price;
    }
    if (ticketPrices.Count >= GroupSize)
    {
        var discount = Math.Round(tickets * GroupDiscount, 2, MidpointRounding.AwayFromZero);
        tickets -= discount;
    }
    var fees = Fee * ticketPrices.Count;
    return Math.Round(tickets + fees, 2, MidpointRounding.AwayFromZero);
}
```

(`BoxOffice` bez zmian)

**Uruchom:** test zielony: `Step2DeliberatelyAlignsWebWithBoxOffice` oczekuje 228.12, zwykłe koszyki bez zmian (`WebShopAgreesOnOrdinaryBaskets`).
**Co powiedzieć:** to NIE jest refaktoryzacja - klient sklepu w przypadku brzegowym zapłaci grosz mniej. Robimy to świadomie, osobno i z testem, który mówi to wprost.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s04 1 2`

### Krok 3: wydzielenie reguły

**Zmiany:**

1. W `BoxOffice` pętlę sumującą i rabat wydzielamy do statycznej metody `TicketsTotal` (Extract Method, ⌥⌘M), a następnie przenosimy razem ze stałymi do nowej klasy `GroupDiscount` (Move, F6). Stała z procentem rabatu nazywa się teraz `Discount`, bo składowa nie może mieć takiej samej nazwy jak klasa.
2. `BoxOffice.Total` woła `GroupDiscount.TicketsTotal` i zaokrągla wynik.
3. W `WebShop.Total` identyczny fragment zastępujemy tym samym wywołaniem. Robimy to ręcznie, bo Rider po ekstrakcji znajduje duplikaty tylko w tej samej klasie.
4. Opłata online (`Fee`) zostaje w `WebShop`, bo nie należy do reguły rabatu.

**Przed (`BoxOffice.cs`):**

```csharp
public sealed class BoxOffice
{
    private const int GroupSize = 10;
    private const decimal GroupDiscount = 0.10m;

    public decimal Total(IReadOnlyList<decimal> ticketPrices)
    {
        var tickets = 0m;
        foreach (var price in ticketPrices)
        {
            tickets += price;
        }
        if (ticketPrices.Count >= GroupSize)
        {
            var discount = Math.Round(tickets * GroupDiscount, 2, MidpointRounding.AwayFromZero);
            tickets -= discount;
        }
        return Math.Round(tickets, 2, MidpointRounding.AwayFromZero);
    }
}
```

**Po (`BoxOffice.cs`):**

```csharp
public sealed class BoxOffice
{
    public decimal Total(IReadOnlyList<decimal> ticketPrices)
    {
        return Math.Round(GroupDiscount.TicketsTotal(ticketPrices), 2, MidpointRounding.AwayFromZero);
    }
}
```

**Przed (`WebShop.cs`):**

```csharp
public sealed class WebShop
{
    private const int GroupSize = 10;
    private const decimal GroupDiscount = 0.10m;
    private const decimal Fee = 2.00m;

    public decimal Total(IReadOnlyList<decimal> ticketPrices)
    {
        var tickets = 0m;
        foreach (var price in ticketPrices)
        {
            tickets += price;
        }
        if (ticketPrices.Count >= GroupSize)
        {
            var discount = Math.Round(tickets * GroupDiscount, 2, MidpointRounding.AwayFromZero);
            tickets -= discount;
        }
        var fees = Fee * ticketPrices.Count;
        return Math.Round(tickets + fees, 2, MidpointRounding.AwayFromZero);
    }
}
```

**Po (`WebShop.cs`):**

```csharp
public sealed class WebShop
{
    private const decimal Fee = 2.00m;

    public decimal Total(IReadOnlyList<decimal> ticketPrices)
    {
        var fees = Fee * ticketPrices.Count;
        return Math.Round(GroupDiscount.TicketsTotal(ticketPrices) + fees, 2, MidpointRounding.AwayFromZero);
    }
}
```

**Po (`GroupDiscount.cs`, nowa klasa):**

```csharp
internal static class GroupDiscount
{
    private const int GroupSize = 10;
    private const decimal Discount = 0.10m;

    internal static decimal TicketsTotal(IReadOnlyList<decimal> ticketPrices)
    {
        var tickets = 0m;
        foreach (var price in ticketPrices)
        {
            tickets += price;
        }
        if (ticketPrices.Count >= GroupSize)
        {
            var discount = Math.Round(tickets * Discount, 2, MidpointRounding.AwayFromZero);
            tickets -= discount;
        }
        return tickets;
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** wspólna reguła ma jednego właściciela, a różnica (opłata online) zostaje jawna w `WebShop`. Przełączaj po jednej ścieżce: najpierw kasa, test, potem sklep.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s04 2 3`

### Rozwiązanie i uzasadnienie

`Step3/GroupDiscount`: reguła 10+/-10%/`AwayFromZero` w jednym miejscu. Sekwencja ze slajdu zachowana: scharakteryzuj obie wersje osobno, porównaj brzegi, ujednolić, zdecyduj o różnicy, wydziel, przełącz po jednej ścieżce.

### Pułapki

- Wydzielenie wspólnej metody z parametrem `MidpointRounding mode` "żeby nic nie zmieniać" - flaga utrwala przypadkową różnicę.
- Sklejanie podobnego tekstu, który jest inną wiedzą (np. opłata online wygląda jak rabat, ale ma innego właściciela).
- Test tylko na "ładnych" kwotach (250.00) - różnica w zaokrągleniu przechodzi niezauważona.
- Domyślny `Math.Round(x, 2)` bez trybu to w .NET `ToEven`, a nie "zwykłe" zaokrąglenie - kto "uprości" wywołanie, usuwając argument, po cichu zmieni tryb.

### Pytanie do sali

Kto w Waszej firmie może zdecydować, że `ToEven` w sklepie był błędem, a nie wymaganiem?

## Scena s05. Break Method - repertuar dnia

**Temat ze slajdów:** 7.5. Podział długiej metody (Break Method)
**Namespace:** `Training.Workshop.M7.S05BreakMethod` (katalog `csharp/src/Training.Workshop/M7/S05BreakMethod`) · **Test:** `scripts/warsztat.sh --lang cs test m7/s05` (`S05EquivalenceTest`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `RepertoireBuilder.Build` miesza kontrolę wejścia, porządkowanie seansów i renderowanie tekstu w jednej metodzie. Serią zwykłych Extract Method dzielimy ją na `ValidateAndCopy`, `Order` i `Render`.

**Zasada:** Break Method to seria małych ekstrakcji, po której metoda opisuje algorytm na jednym poziomie abstrakcji - kryterium to nazwane, spójne kroki, a nie liczba wierszy. Zaczynamy od fragmentu z najmniejszą liczbą wejść i jednym wynikiem, przenosimy go dosłownie, a nazwę nadajemy po teście. Method Object jest potrzebny dopiero wtedy, gdy lokalny stan blokuje ekstrakcje.

**Efekt:** `Build` ma trzy linie, a typ i komunikat wyjątku oraz nienaruszona lista klienta zostają bez zmian. Etapy nadal dzielą model `Screening`, więc gdyby potrzebne były osobne modele danych, następnym ruchem byłby Split Phase.

**Różnica względem Javy:** stabilne `List.sort` z Javy to `OrderBy(...).ThenBy(..., StringComparer.Ordinal)`, bo `List<T>.Sort` w .NET jest niestabilne, więc świadomie go nie użyto. Wejście to `IReadOnlyList<Screening?>` (null w liście jest częścią scenariusza), a oczekiwany wyjątek to `ArgumentException: screening must not be null`.

### Co widzimy

`RepertoireBuilder.Build` miesza trzy poziomy abstrakcji: kontrolę wejścia (null w liście), porządkowanie (odwołane seanse, sortowanie po godzinie i tytule) i renderowanie tekstu. Test obserwuje tekst albo wyjątek (typ i komunikat) oraz to, czy lista klienta pozostała nietknięta.

```csharp
var active = new List<Screening>();
foreach (var screening in copy) { if (!screening.Cancelled) { active.Add(screening); } }
active = [.. active.OrderBy(s => s.Start).ThenBy(s => s.Title, StringComparer.Ordinal)];
var text = new StringBuilder("REPERTUAR\n");
```

### Krok 1: Extract Method - fragment z jednym wejściem i jednym wynikiem

**Zmiany:**

1. Pierwszą pętlę z `RepertoireBuilder.Build`, razem z deklaracją listy `copy`, wydzielamy do prywatnej metody `ValidateAndCopy(screenings)` (Extract Method, ⌥⌘M). Fragment ma jedno wejście i jeden wynik, więc to najbezpieczniejszy początek.
2. Kod pętli przenosimy dosłownie, razem z typem i komunikatem wyjątku dla `null`.
3. W `Build` zostaje jedna linia, która przypisuje wynik do zmiennej `copy`.

**Przed (`RepertoireBuilder.cs`):**

```csharp
public string Build(IReadOnlyList<Screening?> screenings)
{
    var copy = new List<Screening>();
    foreach (var screening in screenings)
    {
        if (screening == null)
        {
            throw new ArgumentException("screening must not be null");
        }
        copy.Add(screening);
    }
    var active = new List<Screening>();
    foreach (var screening in copy)
    {
        if (!screening.Cancelled)
        {
            active.Add(screening);
        }
    }
    active = [.. active.OrderBy(s => s.Start).ThenBy(s => s.Title, StringComparer.Ordinal)];
    var text = new StringBuilder("REPERTUAR\n");
    foreach (var screening in active)
    {
        text.Append(screening.Start.ToString("HH:mm", CultureInfo.InvariantCulture)).Append(' ').Append(screening.Title)
            .Append(" (").Append(screening.Format).Append("), sala ")
            .Append(screening.Hall).Append('\n');
    }
    if (active.Count == 0)
    {
        text.Append("brak seansow\n");
    }
    return text.ToString();
}
```

**Po (`RepertoireBuilder.cs`):**

```csharp
public string Build(IReadOnlyList<Screening?> screenings)
{
    var copy = ValidateAndCopy(screenings);
    var active = new List<Screening>();
    foreach (var screening in copy)
    {
        if (!screening.Cancelled)
        {
            active.Add(screening);
        }
    }
    active = [.. active.OrderBy(s => s.Start).ThenBy(s => s.Title, StringComparer.Ordinal)];
    var text = new StringBuilder("REPERTUAR\n");
    foreach (var screening in active)
    {
        text.Append(screening.Start.ToString("HH:mm", CultureInfo.InvariantCulture)).Append(' ').Append(screening.Title)
            .Append(" (").Append(screening.Format).Append("), sala ")
            .Append(screening.Hall).Append('\n');
    }
    if (active.Count == 0)
    {
        text.Append("brak seansow\n");
    }
    return text.ToString();
}

private static List<Screening> ValidateAndCopy(IReadOnlyList<Screening?> screenings)
{
    var copy = new List<Screening>();
    foreach (var screening in screenings)
    {
        if (screening == null)
        {
            throw new ArgumentException("screening must not be null");
        }
        copy.Add(screening);
    }
    return copy;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s05` - 12 testów zielonych, w tym wyjątek dla `null`.
**Co powiedzieć:** zaczynamy od fragmentu z najmniejszą liczbą zależności i przenosimy go dosłownie. Nad ostateczną nazwą zastanawiamy się dopiero po zielonym teście.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s05 0 1`

### Krok 2: Extract Method - porządkowanie

**Zmiany:**

1. Filtrowanie odwołanych seansów i sortowanie wydzielamy z `Build` do prywatnej metody `Order(screenings)` (Extract Method, ⌥⌘M). To drugi etap: porządkowanie.
2. `Order` buduje nową listę `active` i przypisuje do niej posortowaną kopię, więc lista przekazana przez klienta pozostaje nietknięta.
3. W `Build` zostaje wywołanie `Order(copy)` i budowanie tekstu.

**Przed (`RepertoireBuilder.cs`):**

```csharp
public string Build(IReadOnlyList<Screening?> screenings)
{
    var copy = ValidateAndCopy(screenings);
    var active = new List<Screening>();
    foreach (var screening in copy)
    {
        if (!screening.Cancelled)
        {
            active.Add(screening);
        }
    }
    active = [.. active.OrderBy(s => s.Start).ThenBy(s => s.Title, StringComparer.Ordinal)];
    var text = new StringBuilder("REPERTUAR\n");
    foreach (var screening in active)
    {
        text.Append(screening.Start.ToString("HH:mm", CultureInfo.InvariantCulture)).Append(' ').Append(screening.Title)
            .Append(" (").Append(screening.Format).Append("), sala ")
            .Append(screening.Hall).Append('\n');
    }
    if (active.Count == 0)
    {
        text.Append("brak seansow\n");
    }
    return text.ToString();
}
```

**Po (`RepertoireBuilder.cs`):**

```csharp
public string Build(IReadOnlyList<Screening?> screenings)
{
    var copy = ValidateAndCopy(screenings);
    var active = Order(copy);
    var text = new StringBuilder("REPERTUAR\n");
    foreach (var screening in active)
    {
        text.Append(screening.Start.ToString("HH:mm", CultureInfo.InvariantCulture)).Append(' ').Append(screening.Title)
            .Append(" (").Append(screening.Format).Append("), sala ")
            .Append(screening.Hall).Append('\n');
    }
    if (active.Count == 0)
    {
        text.Append("brak seansow\n");
    }
    return text.ToString();
}

private static List<Screening> Order(List<Screening> screenings)
{
    var active = new List<Screening>();
    foreach (var screening in screenings)
    {
        if (!screening.Cancelled)
        {
            active.Add(screening);
        }
    }
    active = [.. active.OrderBy(s => s.Start).ThenBy(s => s.Title, StringComparer.Ordinal)];
    return active;
}
```

(metoda `ValidateAndCopy` bez zmian)

**Uruchom:** test zielony - "wejscie bez zmian: true".
**Co powiedzieć:** sortujemy kopię. Gdyby ktoś "uprościł" to do sortowania w miejscu listy klienta (np. `List<T>.Sort` na tym, co przyszło z zewnątrz), lista klienta zostałaby przestawiona - test to wykryje. A `List<T>.Sort` jest do tego niestabilne.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s05 1 2`

### Krok 3: Extract Method - renderowanie i Rename

**Zmiany:**

1. Budowanie tekstu repertuaru wydzielamy z `Build` do prywatnej metody `Render(screenings)` (Extract Method, ⌥⌘M). To trzeci etap: renderowanie.
2. Zmienne w `Build` dostają nazwy mówiące o stanie danych: `copy` staje się `validated`, a `active` staje się `ordered` (Rename, ⇧F6).
3. `Build` ma teraz trzy linie i zwraca od razu wynik `Render(ordered)`, bez zmiennej na tekst.

**Przed (`RepertoireBuilder.cs`):**

```csharp
public string Build(IReadOnlyList<Screening?> screenings)
{
    var copy = ValidateAndCopy(screenings);
    var active = Order(copy);
    var text = new StringBuilder("REPERTUAR\n");
    foreach (var screening in active)
    {
        text.Append(screening.Start.ToString("HH:mm", CultureInfo.InvariantCulture)).Append(' ').Append(screening.Title)
            .Append(" (").Append(screening.Format).Append("), sala ")
            .Append(screening.Hall).Append('\n');
    }
    if (active.Count == 0)
    {
        text.Append("brak seansow\n");
    }
    return text.ToString();
}
```

**Po (`RepertoireBuilder.cs`):**

```csharp
public string Build(IReadOnlyList<Screening?> screenings)
{
    var validated = ValidateAndCopy(screenings);
    var ordered = Order(validated);
    return Render(ordered);
}

private static string Render(List<Screening> screenings)
{
    var text = new StringBuilder("REPERTUAR\n");
    foreach (var screening in screenings)
    {
        text.Append(screening.Start.ToString("HH:mm", CultureInfo.InvariantCulture)).Append(' ').Append(screening.Title)
            .Append(" (").Append(screening.Format).Append("), sala ")
            .Append(screening.Hall).Append('\n');
    }
    if (screenings.Count == 0)
    {
        text.Append("brak seansow\n");
    }
    return text.ToString();
}
```

(metody `ValidateAndCopy` i `Order` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** metoda opisuje algorytm na jednym poziomie abstrakcji. Dane łatwo przechodzą między krokami (lista, lista, tekst), więc Method Object ze sceny s02 byłby tu przerostem formy.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s05 2 3`

### Rozwiązanie i uzasadnienie

`Step3/RepertoireBuilder`: trzy etapy, każdy z jednym wejściem i jednym wyjściem. Gdyby etapy miały osobne modele danych (np. wiersz raportu zamiast `Screening`), następnym ruchem byłby Split Phase.

### Pułapki

- Ekstrakcja pętli z `return`/`break`/`continue` w środku bez sprawdzenia, dokąd skacze sterowanie.
- Zastąpienie `ValidateAndCopy` przez `screenings.ToList()` - `null` przechodzi dalej i wybucha później jako `NullReferenceException` zamiast `ArgumentException` (inny typ, komunikat i moment wyjątku).
- Sortowanie listy wejściowej zamiast kopii (aliasowanie), a przy okazji zamiana stabilnego `OrderBy` na niestabilne `List<T>.Sort`.

### Pytanie do sali

Kiedy `Order` i `Render` zasługują na osobne klasy, a kiedy wystarczą prywatne metody?

## Scena s06. Introduce Parameter Object - termin seansu

**Temat ze slajdów:** 7.6. Obiekt parametrów (Introduce Parameter Object)
**Namespace:** `Training.Workshop.M7.S06ParameterObject` (katalog `csharp/src/Training.Workshop/M7/S06ParameterObject`) · **Test:** `scripts/warsztat.sh --lang cs test m7/s06` (`S06EquivalenceTest`, `S06ValidationMomentTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Dwie metody `ScreeningPlanner` przyjmują tę samą czwórkę parametrów, która w domenie znaczy "termin seansu w sali". Nazywamy ją rekordem `ScreeningSlot`, zostawiamy stare sygnatury na czas migracji, przenosimy do rekordu opis, a na końcu walidację.

**Zasada:** Introduce Parameter Object zamienia grupę parametrów, które zawsze chodzą razem (data clump), w typ nazywający jedno pojęcie z domeny - typ ogranicza pomyłki kolejności i przyciąga zachowanie. To nie jest worek `Parameters` na długą listę argumentów. Walidacja w konstruktorze rekordu przesuwa moment błędu, więc jest osobnym krokiem.

**Efekt:** `ScreeningSlot` jest poprawny z definicji, a walidacja jest w jednym miejscu. Zachowanie świadomie się zmienia: zła sala rzuca wyjątek już przy tworzeniu rekordu, więc `Describe` dla sali 12 przestaje zwracać tekst, a stare sygnatury trzeba jeszcze usunąć po migracji klientów.

**Różnica względem Javy:** Java waliduje w kompaktowym konstruktorze kanonicznym rekordu. W C# rekord pozycyjny nie ma takiego konstruktora, więc w kroku 3 `ScreeningSlot` staje się `sealed record` z jawnym konstruktorem i właściwościami tylko do odczytu (bez `init`) - dzięki temu wyrażenie `with` nie ominie walidacji. Stare sygnatury mają `[Obsolete]` zamiast `@Deprecated`, a test, który je woła, ma `#pragma warning disable CS0618`.

### Co widzimy

`ScreeningPlanner` ma dwie metody z tą samą czwórką parametrów: `screeningId, date, hall, format`. To pojęcie "termin seansu w sali", którego nikt nie nazwał. Walidacja sali i formatu siedzi tylko w `TicketPrice`, a `Describe` przyjmuje wszystko.

```csharp
public string Describe(string screeningId, DateOnly date, int hall, string format)
public decimal TicketPrice(string screeningId, DateOnly date, int hall, string format)
```

### Krok 1: Introduce Parameter Object (stan przejściowy, bez walidacji)

**Zmiany:**

1. Powstaje rekord `ScreeningSlot` z czterema danymi, które zawsze podróżują razem: `ScreeningId`, `Date`, `Hall`, `Format`. Na razie niczego nie sprawdza.
2. `ScreeningPlanner` dostaje nowe przeciążenia `Describe(ScreeningSlot)` i `TicketPrice(ScreeningSlot)` z dotychczasowym kodem. Robimy to ręcznie, bo Extract Class from Parameters w Riderze tworzy klasę zamiast rekordu i nie zostawia starej sygnatury.
3. Stare sygnatury z czterema parametrami oznaczamy jako przestarzałe (`[Obsolete]`). Tylko składają `ScreeningSlot` i delegują, więc klienci mogą migrować po jednym.
4. Walidacja sali i formatu zostaje w `TicketPrice`, dlatego zachowanie się nie zmienia.

**Przed (`ScreeningPlanner.cs`):**

```csharp
public sealed class ScreeningPlanner
{
    public string Describe(string screeningId, DateOnly date, int hall, string format)
    {
        return screeningId + " " + date.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture)
            + " sala " + hall + " (" + format + ")";
    }

    public decimal TicketPrice(string screeningId, DateOnly date, int hall, string format)
    {
        if (hall < 1 || hall > 8)
        {
            throw new ArgumentException("nie ma sali " + hall + " (" + screeningId + ")");
        }
        return format switch
        {
            "2D" => 25.00m,
            "3D" => 32.00m,
            "IMAX" => 40.00m,
            _ => throw new ArgumentException("nieznany format " + format + " (" + screeningId + ")"),
        };
    }
}
```

**Po (`ScreeningSlot.cs`, nowy rekord):**

```csharp
public sealed record ScreeningSlot(string ScreeningId, DateOnly Date, int Hall, string Format);
```

**Po (`ScreeningPlanner.cs`):**

```csharp
public sealed class ScreeningPlanner
{
    /// <summary>Przestarzałe: użyj <see cref="Describe(ScreeningSlot)"/>.</summary>
    [Obsolete("użyj Describe(ScreeningSlot)")]
    public string Describe(string screeningId, DateOnly date, int hall, string format)
    {
        return Describe(new ScreeningSlot(screeningId, date, hall, format));
    }

    /// <summary>Przestarzałe: użyj <see cref="TicketPrice(ScreeningSlot)"/>.</summary>
    [Obsolete("użyj TicketPrice(ScreeningSlot)")]
    public decimal TicketPrice(string screeningId, DateOnly date, int hall, string format)
    {
        return TicketPrice(new ScreeningSlot(screeningId, date, hall, format));
    }

    public string Describe(ScreeningSlot slot)
    {
        return slot.ScreeningId + " " + slot.Date.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture)
            + " sala " + slot.Hall + " (" + slot.Format + ")";
    }

    public decimal TicketPrice(ScreeningSlot slot)
    {
        if (slot.Hall < 1 || slot.Hall > 8)
        {
            throw new ArgumentException(
                "nie ma sali " + slot.Hall + " (" + slot.ScreeningId + ")");
        }
        return slot.Format switch
        {
            "2D" => 25.00m,
            "3D" => 32.00m,
            "IMAX" => 40.00m,
            _ => throw new ArgumentException(
                "nieznany format " + slot.Format + " (" + slot.ScreeningId + ")"),
        };
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s06` - 24 testy zielone: nowe API i stare sygnatury dają te same wyniki (`NewApiBehavesLikeTheOldOne`, `DeprecatedSignaturesStillWork`).
**Co powiedzieć:** rekord bez walidacji to celowy stan przejściowy - kontrole zostają tam, gdzie były. Stare sygnatury pozwalają migrować wywołania po jednym.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s06 0 1`

### Krok 2: Move Method - typ przyciąga zachowanie

**Zmiany:**

1. Składanie opisu terminu przenosimy z `ScreeningPlanner.Describe(ScreeningSlot)` do nowej metody `ScreeningSlot.Label()` (Move Instance Method, ⌃T). Metoda czyta teraz własne dane zamiast danych parametru `slot`.
2. `Describe(ScreeningSlot)` w plannerze tylko deleguje do `slot.Label()`, więc jego klienci nie widzą różnicy.

**Przed (`ScreeningPlanner.cs`):**

```csharp
public string Describe(ScreeningSlot slot)
{
    return slot.ScreeningId + " " + slot.Date.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture)
        + " sala " + slot.Hall + " (" + slot.Format + ")";
}
```

**Przed (`ScreeningSlot.cs`):**

```csharp
public sealed record ScreeningSlot(string ScreeningId, DateOnly Date, int Hall, string Format);
```

**Po (`ScreeningSlot.cs`):**

```csharp
public sealed record ScreeningSlot(string ScreeningId, DateOnly Date, int Hall, string Format)
{
    public string Label()
    {
        return ScreeningId + " " + Date.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture)
            + " sala " + Hall + " (" + Format + ")";
    }
}
```

**Po (`ScreeningPlanner.cs`):**

```csharp
public string Describe(ScreeningSlot slot)
{
    return slot.Label();
}
```

(przestarzałe sygnatury i `TicketPrice` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** po nazwaniu pojęcia pojawia się miejsce na zachowanie, które do niego należy.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s06 1 2`

### Krok 3: walidacja w konstruktorze rekordu (zmiana kontraktu)

**Zmiany:**

1. Sprawdzanie numeru sali i formatu przenosimy z `ScreeningPlanner.TicketPrice` do jawnego konstruktora rekordu `ScreeningSlot`. Niepoprawny termin w ogóle nie powstanie, a komunikaty wyjątków zostają takie same.
2. Dozwolone formaty trafiają do statycznego zbioru `Formats` w `ScreeningSlot`.
3. Rekord pozycyjny zamieniamy na rekord z konstruktorem i właściwościami `{ get; }`. Bez `init` wyrażenie `with` nie ominie walidacji.
4. Z `TicketPrice` znika kontrola sali i gałąź z wyjątkiem. Ostatnia gałąź `switch` obsługuje teraz IMAX, bo inny format nie przejdzie przez konstruktor.

**Przed (`ScreeningSlot.cs`):**

```csharp
public sealed record ScreeningSlot(string ScreeningId, DateOnly Date, int Hall, string Format)
{
    public string Label()
    {
        return ScreeningId + " " + Date.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture)
            + " sala " + Hall + " (" + Format + ")";
    }
}
```

**Po (`ScreeningSlot.cs`):**

```csharp
public sealed record ScreeningSlot
{
    private static readonly HashSet<string> Formats = ["2D", "3D", "IMAX"];

    public ScreeningSlot(string screeningId, DateOnly date, int hall, string format)
    {
        if (hall < 1 || hall > 8)
        {
            throw new ArgumentException("nie ma sali " + hall + " (" + screeningId + ")");
        }
        if (!Formats.Contains(format))
        {
            throw new ArgumentException("nieznany format " + format + " (" + screeningId + ")");
        }
        ScreeningId = screeningId;
        Date = date;
        Hall = hall;
        Format = format;
    }

    public string ScreeningId { get; }

    public DateOnly Date { get; }

    public int Hall { get; }

    public string Format { get; }

    public string Label()
    {
        return ScreeningId + " " + Date.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture)
            + " sala " + Hall + " (" + Format + ")";
    }
}
```

**Przed (`ScreeningPlanner.cs`):**

```csharp
public decimal TicketPrice(ScreeningSlot slot)
{
    if (slot.Hall < 1 || slot.Hall > 8)
    {
        throw new ArgumentException(
            "nie ma sali " + slot.Hall + " (" + slot.ScreeningId + ")");
    }
    return slot.Format switch
    {
        "2D" => 25.00m,
        "3D" => 32.00m,
        "IMAX" => 40.00m,
        _ => throw new ArgumentException(
            "nieznany format " + slot.Format + " (" + slot.ScreeningId + ")"),
    };
}
```

**Po (`ScreeningPlanner.cs`):**

```csharp
public decimal TicketPrice(ScreeningSlot slot)
{
    return slot.Format switch
    {
        "2D" => 25.00m,
        "3D" => 32.00m,
        _ => 40.00m,
    };
}
```

(przestarzałe sygnatury i `Describe` bez zmian)

**Uruchom:** test zielony. `S06ValidationMomentTest` pokazuje różnicę: do kroku 2 `Describe` dla sali 12 zwraca tekst, a `TicketPrice` rzuca (`UntilStep2OnlyTicketPriceRejectsWrongHall`). W kroku 3 wyjątek leci już przy `new ScreeningSlot(...)` (`Step3RejectsWrongHallWhenTheSlotIsCreated`), a nieznany format przesuwa się tak samo (`UnknownFormatMovesTheSameWay`).
**Co powiedzieć:** komunikat jest ten sam, ale wyjątek pojawia się w innym momencie. Klient, który logował opis przed wyceną, przestanie dostawać log. To zmiana kontraktu, dlatego robimy ją w osobnym kroku i osobnym commicie.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s06 2 3`

### Rozwiązanie i uzasadnienie

`Step3/ScreeningSlot` jest poprawny z definicji, planner nie musi niczego sprawdzać. Stare sygnatury zostają do końca migracji klientów, potem Safe Delete (⌘⌦).

### Pułapki

- Walidacja w rekordzie w tym samym kroku co wprowadzenie rekordu - nie wiadomo, który ruch zmienił zachowanie.
- Worek `Parameters` z flagami zamiast pojęcia z domeny.
- Walidacja w rekordzie z właściwościami `init` (także pozycyjnym): `slot with { Hall = 12 }` kopiuje obiekt bez wołania konstruktora i omija kontrolę. Dlatego w kroku 3 właściwości są tylko do odczytu.
- Rekord jest tylko płytko niemutowalny: właściwość `IReadOnlyList<T>` może wskazywać na `List<T>` klienta. Kopia defensywna (`[.. items]`) zmienia semantykę aliasowania.
- Właściwości publicznego rekordu to API - zmiana nazwy łamie klientów (także argumenty nazwane i dekonstrukcję) i serializację.

### Pytanie do sali

Czy `Date` naprawdę należy do tego pojęcia, skoro `TicketPrice` jej nie używa?

## Scena s07. Remove Arrowhead Antipattern - bramka rezerwacji

**Temat ze slajdów:** 7.7. Spłaszczenie „strzałki” (Remove Arrowhead Antipattern)
**Namespace:** `Training.Workshop.M7.S07Arrowhead` (katalog `csharp/src/Training.Workshop/M7/S07Arrowhead`) · **Test:** `scripts/warsztat.sh --lang cs test m7/s07` (`S07EquivalenceTest`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `BookingGate.Book` ma pięć poziomów zagnieżdżenia, a główna ścieżka rezerwacji siedzi na dnie, pod którym jeszcze zapisuje się audyt. Najpierw wydzielamy decyzję do `Decide`, żeby audyt został w jednym miejscu, a potem spłaszczamy warunki poziom po poziomie.

**Zasada:** Remove Arrowhead zamienia zagnieżdżone `if`/`else` na guard clauses, czyli wczesne wyjścia dla przypadków kończących przetwarzanie. Jest bezpieczne tylko przy zachowanym priorytecie warunków i wtedy, gdy wczesny `return` nie omija efektu na końcu metody, takiego jak log, zmiana stanu czy zwolnienie zasobu.

**Efekt:** `Decide` to czysta funkcja z pięcioma guard clauses bez zmiennej `result`, a audyt nadal zapisuje się dla każdej ścieżki. Trzeba pilnować poprawnego zaprzeczenia warunków: `<=` odwraca się na `>`, a nie na `>=`.

### Co widzimy

`BookingGate.Book` ma pięć poziomów zagnieżdżenia, a główna ścieżka (`BOOKED`) siedzi na samym dnie. Wynik zbiera zmienna `result`. Na końcu metoda zapisuje wpis do audytu - **dla każdej ścieżki**.

```csharp
if (attempt.ScreeningFound)
{
    if (attempt.SalesOpen)
    {
        if (!attempt.CustomerBlocked)
        {
            if (attempt.RequestedSeats > 0)
            {
                if (attempt.RequestedSeats <= attempt.FreeSeats)
...
_audit.Add(attempt.Email + " -> " + result);
return result;
```

Test to macierz gałęzi z kombinacjami sprawdzającymi priorytet (np. brak seansu i jednocześnie zamknięta sprzedaż) plus zawartość audytu (właściwość `Audit`).

### Krok 1: Extract Method - oddziel decyzję od efektu

**Zmiany:**

1. Cały blok zagnieżdżonych warunków z `BookingGate.Book`, razem z deklaracją zmiennej `result`, wydzielamy do prywatnej statycznej metody `Decide(attempt)` (Extract Method, ⌥⌘M). Metoda tylko wylicza decyzję i nie ma efektów ubocznych.
2. W `Book` zostaje wywołanie `Decide`, jeden wpis do audytu i zwrócenie wyniku. Wczesny `return` w `Decide` nie będzie mógł ominąć audytu.
3. Samych warunków w tym kroku nie ruszamy.

**Przed (`BookingGate.cs`):**

```csharp
public string Book(BookingAttempt attempt)
{
    string result;
    if (attempt.ScreeningFound)
    {
        if (attempt.SalesOpen)
        {
            if (!attempt.CustomerBlocked)
            {
                if (attempt.RequestedSeats > 0)
                {
                    if (attempt.RequestedSeats <= attempt.FreeSeats)
                    {
                        result = "BOOKED";
                    }
                    else
                    {
                        result = "SOLD_OUT";
                    }
                }
                else
                {
                    result = "NO_SEATS_REQUESTED";
                }
            }
            else
            {
                result = "CUSTOMER_BLOCKED";
            }
        }
        else
        {
            result = "SALES_CLOSED";
        }
    }
    else
    {
        result = "NO_SCREENING";
    }
    _audit.Add(attempt.Email + " -> " + result);
    return result;
}
```

**Po (`BookingGate.cs`):**

```csharp
public string Book(BookingAttempt attempt)
{
    var result = Decide(attempt);
    _audit.Add(attempt.Email + " -> " + result);
    return result;
}

private static string Decide(BookingAttempt attempt)
{
    string result;
    if (attempt.ScreeningFound)
    {
        if (attempt.SalesOpen)
        {
            if (!attempt.CustomerBlocked)
            {
                if (attempt.RequestedSeats > 0)
                {
                    if (attempt.RequestedSeats <= attempt.FreeSeats)
                    {
                        result = "BOOKED";
                    }
                    else
                    {
                        result = "SOLD_OUT";
                    }
                }
                else
                {
                    result = "NO_SEATS_REQUESTED";
                }
            }
            else
            {
                result = "CUSTOMER_BLOCKED";
            }
        }
        else
        {
            result = "SALES_CLOSED";
        }
    }
    else
    {
        result = "NO_SCREENING";
    }
    return result;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s07` - 28 testów zielonych.
**Co powiedzieć:** najpierw chronimy efekt uboczny. Gdybyśmy wstawili guard clauses od razu w `Book`, każde wczesne `return` ominęłoby audyt - test pokazałby puste listy.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s07 0 1`

### Krok 2: odwróć najbardziej zewnętrzny warunek

**Zmiany:**

1. W `Decide` odwracamy najbardziej zewnętrzny warunek: `if (attempt.ScreeningFound)` staje się `if (!attempt.ScreeningFound)` (Invert 'if', ⌥⏎).
2. Gałąź dla braku seansu zwraca od razu `"NO_SCREENING"` zamiast przypisywać wynik do zmiennej. To pierwsza guard clause, czyli wczesne wyjście dla przypadku kończącego przetwarzanie.
3. Po wczesnym wyjściu `else` jest zbędne, więc pozostałe warunki przesuwają się o jeden poziom w lewo. Ich kolejność się nie zmienia.

**Przed (`BookingGate.cs`):**

```csharp
private static string Decide(BookingAttempt attempt)
{
    string result;
    if (attempt.ScreeningFound)
    {
        if (attempt.SalesOpen)
        {
            if (!attempt.CustomerBlocked)
            {
                if (attempt.RequestedSeats > 0)
                {
                    if (attempt.RequestedSeats <= attempt.FreeSeats)
                    {
                        result = "BOOKED";
                    }
                    else
                    {
                        result = "SOLD_OUT";
                    }
                }
                else
                {
                    result = "NO_SEATS_REQUESTED";
                }
            }
            else
            {
                result = "CUSTOMER_BLOCKED";
            }
        }
        else
        {
            result = "SALES_CLOSED";
        }
    }
    else
    {
        result = "NO_SCREENING";
    }
    return result;
}
```

**Po (`BookingGate.cs`):**

```csharp
private static string Decide(BookingAttempt attempt)
{
    if (!attempt.ScreeningFound)
    {
        return "NO_SCREENING";
    }
    string result;
    if (attempt.SalesOpen)
    {
        if (!attempt.CustomerBlocked)
        {
            if (attempt.RequestedSeats > 0)
            {
                if (attempt.RequestedSeats <= attempt.FreeSeats)
                {
                    result = "BOOKED";
                }
                else
                {
                    result = "SOLD_OUT";
                }
            }
            else
            {
                result = "NO_SEATS_REQUESTED";
            }
        }
        else
        {
            result = "CUSTOMER_BLOCKED";
        }
    }
    else
    {
        result = "SALES_CLOSED";
    }
    return result;
}
```

(metoda `Book` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** odwracamy jeden poziom naraz i po każdym uruchamiamy test. Kolejność warunków się nie zmienia - to ona definiuje priorytet błędów.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s07 1 2`

### Krok 3: spłaszcz pozostałe poziomy

**Zmiany:**

1. Ten sam ruch powtarzamy dla czterech kolejnych poziomów: zamknięta sprzedaż, zablokowany klient, brak żądanych miejsc, za mało wolnych miejsc. Każdy kończy się własnym `return`.
2. Warunki zapisujemy jako dokładne zaprzeczenia: `> 0` staje się `<= 0`, a `<=` przy wolnych miejscach staje się `>`.
3. Zmienna `result` nie jest już potrzebna i znika, a główna ścieżka to ostatnia linia metody: `return "BOOKED"`.

**Przed (`BookingGate.cs`):**

```csharp
private static string Decide(BookingAttempt attempt)
{
    if (!attempt.ScreeningFound)
    {
        return "NO_SCREENING";
    }
    string result;
    if (attempt.SalesOpen)
    {
        if (!attempt.CustomerBlocked)
        {
            if (attempt.RequestedSeats > 0)
            {
                if (attempt.RequestedSeats <= attempt.FreeSeats)
                {
                    result = "BOOKED";
                }
                else
                {
                    result = "SOLD_OUT";
                }
            }
            else
            {
                result = "NO_SEATS_REQUESTED";
            }
        }
        else
        {
            result = "CUSTOMER_BLOCKED";
        }
    }
    else
    {
        result = "SALES_CLOSED";
    }
    return result;
}
```

**Po (`BookingGate.cs`):**

```csharp
private static string Decide(BookingAttempt attempt)
{
    if (!attempt.ScreeningFound)
    {
        return "NO_SCREENING";
    }
    if (!attempt.SalesOpen)
    {
        return "SALES_CLOSED";
    }
    if (attempt.CustomerBlocked)
    {
        return "CUSTOMER_BLOCKED";
    }
    if (attempt.RequestedSeats <= 0)
    {
        return "NO_SEATS_REQUESTED";
    }
    if (attempt.RequestedSeats > attempt.FreeSeats)
    {
        return "SOLD_OUT";
    }
    return "BOOKED";
}
```

(metoda `Book` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** zaprzeczenie `RequestedSeats <= FreeSeats` to `>`, nie `>=` - przypadek "dokładnie tyle wolnych" w teście tego pilnuje.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s07 2 3`

### Rozwiązanie i uzasadnienie

`Step3/BookingGate`: czysta funkcja decyzji z guard clauses i jedno miejsce efektu ubocznego. Priorytet warunków identyczny jak w `Start`.

### Pułapki

- Guard clause w metodzie z efektem na końcu (audyt, log, zwolnienie zasobu) - wczesny `return` go omija. Zasoby: `using` albo `try`/`finally`.
- Przestawienie warunków "od najczęstszego" - zmienia priorytet błędów.
- Błędne zaprzeczenie przy odwracaniu (`<=` na `>=`).

### Pytanie do sali

Gdyby `CustomerBlocked` był właściwością robiącą zapytanie do bazy, czy wolno przenieść go na początek?

## Scena s08. Introduce Design by Contract Checks - pula miejsc

**Temat ze slajdów:** 7.8. Kontrole kontraktu (Introduce Design by Contract Checks)
**Namespace:** `Training.Workshop.M7.S08DesignByContract` (katalog `csharp/src/Training.Workshop/M7/S08DesignByContract`) · **Test:** `scripts/warsztat.sh --lang cs test m7/s08` (`S08ContractTest`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `SeatPool` przyjmuje każde wywołanie, więc `Reserve(-2)` po cichu dodaje miejsca, a nadmiarowe `Release` daje więcej wolnych miejsc, niż ma sala. Dodajemy jawne warunki wstępne przez `Contracts.Require`, a potem warunki końcowe i niezmiennik.

**Zasada:** Design by Contract rozróżnia warunek wstępny (obowiązek klienta), warunek końcowy (gwarancję operacji) i niezmiennik (właściwość prawdziwą między operacjami). Kontrole piszemy jawnie, a nie przez `Debug.Assert`, który działa tylko w buildzie Debug, i stawiamy je przed pierwszą mutacją. Odpowiedź `false` przy braku miejsc to poprawny wynik, a nie naruszenie kontraktu.

**Efekt:** Zachowanie świadomie się zmienia dla niepoprawnych wejść: zamiast psuć stan, `SeatPool` rzuca wyjątek i zostaje nietknięty, więc krok 1 nie jest refaktoryzacją. Dla poprawnych wywołań nic się nie zmienia, a warunki końcowe i niezmiennik chronią przyszłe zmiany.

**Różnica względem Javy:** javowy `assert` (wymaga `-ea`) ma w .NET odpowiednik `Debug.Assert` (kompilowany tylko z symbolem `DEBUG`) - komentarz klasy `Contracts` porównuje oba. `Require` rzuca `ArgumentException` (w Javie `IllegalArgumentException`), `Ensure` - `InvalidOperationException` (w Javie `IllegalStateException`).

### Co widzimy

`SeatPool` pilnuje liczby wolnych miejsc seansu. Nie ma żadnych kontraktów: `Reserve(-2)` po cichu dodaje dwa miejsca, a `Release(15)` po rezerwacji 10 daje 105 wolnych w sali na 100. Test `StartSilentlyCorruptsStateForInvalidInput` dokumentuje te niemożliwe stany.

```csharp
public bool Reserve(int seats)
{
    if (seats > _remaining)
    {
        return false;
    }
    _remaining = _remaining - seats;
    return true;
}
```

Uwaga: `false` przy braku miejsc to **poprawna, udokumentowana odpowiedź**, nie naruszenie kontraktu.

### Krok 1: warunki wstępne (to nie jest refaktoryzacja)

**Zmiany:**

1. Powstaje klasa `Contracts` z dwiema metodami statycznymi: `Require` sprawdza obowiązek klienta i rzuca `ArgumentException`, a `Ensure` sprawdza gwarancję operacji i rzuca `InvalidOperationException`. W tym kroku używamy tylko `Require`.
2. Konstruktor `SeatPool` wymaga dodatniej pojemności, a `Reserve` i `Release` wymagają dodatniej liczby miejsc.
3. `Release` dodatkowo nie pozwala zwolnić więcej miejsc, niż zarezerwowano.
4. Wszystkie kontrole stoją przed pierwszą zmianą stanu, więc odrzucone wywołanie zostawia obiekt nietknięty. Odpowiedź `false` przy braku miejsc zostaje bez zmian.

**Przed (`SeatPool.cs`):**

```csharp
public SeatPool(int capacity)
{
    _capacity = capacity;
    _remaining = capacity;
}

/// <summary>Zwraca false, gdy wolnych miejsc jest za mało - to poprawna, udokumentowana odpowiedź.</summary>
public bool Reserve(int seats)
{
    if (seats > _remaining)
    {
        return false;
    }
    _remaining = _remaining - seats;
    return true;
}

public void Release(int seats)
{
    _remaining = _remaining + seats;
}
```

**Po (`Contracts.cs`, nowa klasa):**

```csharp
internal static class Contracts
{
    internal static void Require(bool condition, string message)
    {
        if (!condition)
        {
            throw new ArgumentException(message);
        }
    }

    internal static void Ensure(bool condition, string message)
    {
        if (!condition)
        {
            throw new InvalidOperationException(message);
        }
    }
}
```

**Po (`SeatPool.cs`):**

```csharp
public SeatPool(int capacity)
{
    Contracts.Require(capacity > 0, "capacity must be positive");
    _capacity = capacity;
    _remaining = capacity;
}

public bool Reserve(int seats)
{
    Contracts.Require(seats > 0, "seats must be positive");
    if (seats > _remaining)
    {
        return false;
    }
    _remaining = _remaining - seats;
    return true;
}

public void Release(int seats)
{
    Contracts.Require(seats > 0, "seats must be positive");
    Contracts.Require(seats <= _capacity - _remaining, "cannot release more seats than reserved");
    _remaining = _remaining + seats;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s08` - poprawne użycia bez zmian, niepoprawne rzucają wyjątek i nie zmieniają stanu (`ArgumentException: seats must be positive, zostalo 100`, `... cannot release more seats than reserved, zostalo 90`).
**Co powiedzieć:** dla niepoprawnych wejść zachowanie się zmieniło - dlatego test ma dla nich osobne oczekiwania (`PreconditionsRejectInvalidInputAndLeaveStateUntouched`). Nie zamieniamy `false` na wyjątek: to zmieniłoby kontrakt także dla poprawnych klientów.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s08 0 1`

### Krok 2: warunki końcowe i niezmiennik

**Zmiany:**

1. Powstaje prywatna metoda `CheckInvariant(candidate)`, która pilnuje niezmiennika: liczba wolnych miejsc mieści się między 0 a pojemnością sali.
2. W `Reserve` i `Release` zapamiętujemy poprzednią wartość w `previous`, a nową liczymy w `next`. Niezmiennik sprawdzamy dla `next`, zanim przypiszemy ją do pola, więc naruszenie nie zepsuje stanu.
3. Po przypisaniu `Contracts.Ensure` potwierdza warunek końcowy, czyli zmianę dokładnie o `seats` miejsc.
4. Konstruktor także kończy się sprawdzeniem niezmiennika. Wszystkie te zmiany robimy ręcznie.

**Przed (`SeatPool.cs`):**

```csharp
public SeatPool(int capacity)
{
    Contracts.Require(capacity > 0, "capacity must be positive");
    _capacity = capacity;
    _remaining = capacity;
}

public bool Reserve(int seats)
{
    Contracts.Require(seats > 0, "seats must be positive");
    if (seats > _remaining)
    {
        return false;
    }
    _remaining = _remaining - seats;
    return true;
}

public void Release(int seats)
{
    Contracts.Require(seats > 0, "seats must be positive");
    Contracts.Require(seats <= _capacity - _remaining, "cannot release more seats than reserved");
    _remaining = _remaining + seats;
}
```

**Po (`SeatPool.cs`):**

```csharp
public SeatPool(int capacity)
{
    Contracts.Require(capacity > 0, "capacity must be positive");
    _capacity = capacity;
    _remaining = capacity;
    CheckInvariant(_remaining);
}

public bool Reserve(int seats)
{
    Contracts.Require(seats > 0, "seats must be positive");
    if (seats > _remaining)
    {
        return false;
    }
    var previous = _remaining;
    var next = previous - seats;
    CheckInvariant(next);
    _remaining = next;
    Contracts.Ensure(_remaining == previous - seats, "reserve must reduce remaining by seats");
    return true;
}

public void Release(int seats)
{
    Contracts.Require(seats > 0, "seats must be positive");
    Contracts.Require(seats <= _capacity - _remaining, "cannot release more seats than reserved");
    var previous = _remaining;
    var next = previous + seats;
    CheckInvariant(next);
    _remaining = next;
    Contracts.Ensure(_remaining == previous + seats, "release must increase remaining by seats");
}

private void CheckInvariant(int candidate)
{
    Contracts.Ensure(candidate >= 0 && candidate <= _capacity,
        "remaining must stay within 0.." + _capacity);
}
```

(klasa `Contracts` i odczyty `Remaining` oraz `Capacity` bez zmian)

**Uruchom:** test zielony - dla poprawnych wejść nic się nie zmienia (`ValidUsageBehavesTheSame`).
**Co powiedzieć:** przy obecnym kodzie te kontrole nie mogą się nie udać. Chronią przyszłe zmiany: ktoś dopisze rabat "2 za 1" i niezmiennik złapie błąd, zanim stan się zepsuje.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s08 1 2`

### Rozwiązanie i uzasadnienie

`Step2/SeatPool`: `Require` przed mutacją, niezmiennik sprawdzany dla kandydata przed przypisaniem, `Ensure` po operacji. Jawne kontrole zamiast `Debug.Assert`.

### Pułapki

- `Debug.Assert(seats > 0)` - wywołanie jest usuwane z buildu Release (`[Conditional("DEBUG")]`), a testy zwykle biegną w Debug. Test zielony, produkcja bez ochrony.
- Kontrola po mutacji - wyjątek leci, ale stan już jest zepsuty.
- Zamiana historycznego `ArgumentException` na własny wyjątek "przy okazji" - klienci mogą go łapać.
- Podklasa wzmacniająca warunek wstępny (np. "maks. 6 miejsc naraz") łamie LSP.

### Pytanie do sali

Czy "nie więcej miejsc, niż zostało" to warunek wstępny, czy zwykła odpowiedź `false`? Kto o tym decyduje?

## Scena s09. Remove Double Negative - wstęp do strefy VIP

**Temat ze slajdów:** 7.9. Usunięcie podwójnego zaprzeczenia (Remove Double Negative)
**Namespace:** `Training.Workshop.M7.S09DoubleNegative` (katalog `csharp/src/Training.Workshop/M7/S09DoubleNegative`) · **Test:** `scripts/warsztat.sh --lang cs test m7/s09` (`S09EquivalenceTest`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `LoungeAccess` sprawdza `!customer.NotVip` i `!voucher.IsNotExpired(today)`, więc każdy warunek trzeba odwracać w głowie. Dodajemy pozytywne predykaty delegujące, migrujemy użycia po jednym i na końcu odwracamy delegację, zmieniając właściwość pozycyjną rekordu na `Vip`.

**Zasada:** Remove Double Negative zastępuje negatywną nazwę pozytywną, która musi być dokładnym logicznym dopełnieniem starej, także na granicy i dla `null`. Bezpieczna sekwencja to predykat pozytywny delegujący, migracja po jednym użyciu i odwrócenie delegacji. Negatywna nazwa w bazie, JSON-ie czy konfiguracji wymaga osobnej migracji granicy.

**Efekt:** Warunki czytają się wprost: `customer.Vip` i `voucher.IsExpired(today)`. Kosztem jest zmiana właściwości pozycyjnej rekordu `Customer` - każdy, kto go tworzy, musi odwrócić wartość, co widać w adapterze testu.

**Różnica względem Javy:** `notVip()` i `vip()` to w C# właściwości (`NotVip`, `Vip`). W kroku 1 `Vip` jest właściwością wyliczaną, a w kroku 3 staje się właściwością pozycyjną rekordu, więc użycia w `LoungeAccess` się nie zmieniają. Dochodzi C#-owa pułapka: wywołania pozycyjne konstruktora kompilują się dalej z odwróconym znaczeniem, łamią się tylko wywołania z nazwanym argumentem `NotVip:`.

### Co widzimy

`LoungeAccess` decyduje, czy klient wejdzie do strefy VIP. `Customer` ma właściwość pozycyjną `NotVip`, a `Voucher` predykat `IsNotExpired`. Każdy warunek trzeba odwracać w głowie.

```csharp
if (!customer.NotVip)
{
    return true;
}
...
if (!voucher.IsNotExpired(today))
{
    return false;
}
```

### Krok 1: pozytywne predykaty delegujące

**Zmiany:**

1. Rekord `Customer` dostaje wyliczaną właściwość `Vip`, która zwraca `!NotVip`. Pozytywna nazwa jest dokładnym dopełnieniem starej.
2. `Voucher` dostaje metodę `IsExpired(today)`, która zwraca zaprzeczenie `IsNotExpired(today)`.
3. `LoungeAccess` nadal używa starych nazw. Na razie tylko dodajemy nowe predykaty, które delegują do starych.

**Przed (`Customer.cs`):**

```csharp
public sealed record Customer(string Email, bool NotVip);
```

**Po (`Customer.cs`):**

```csharp
public sealed record Customer(string Email, bool NotVip)
{
    public bool Vip => !NotVip;
}
```

**Przed (`Voucher.cs`):**

```csharp
public sealed record Voucher(string Code, DateOnly ValidUntil)
{
    public bool IsNotExpired(DateOnly today)
    {
        return !(today > ValidUntil);
    }
}
```

**Po (`Voucher.cs`):**

```csharp
public sealed record Voucher(string Code, DateOnly ValidUntil)
{
    public bool IsNotExpired(DateOnly today)
    {
        return !(today > ValidUntil);
    }

    public bool IsExpired(DateOnly today)
    {
        return !IsNotExpired(today);
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s09` - 20 testów zielonych.
**Co powiedzieć:** pozytywna nazwa musi być dokładnym dopełnieniem starej. Voucher jest ważny do podanego dnia włącznie i test ma osobny przypadek dla tej granicy.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s09 0 1`

### Krok 2: migracja użyć po jednym

**Zmiany:**

1. W `LoungeAccess.CanEnter` warunek `!customer.NotVip` zamieniamy na `customer.Vip`.
2. W tej samej metodzie `!voucher.IsNotExpired(today)` zamieniamy na `voucher.IsExpired(today)`.
3. W `LoungeAccess.Badge` robimy taką samą zamianę dla klienta VIP. Każde użycie zmieniamy osobno i po każdym uruchamiamy test.

**Przed (`LoungeAccess.cs`):**

```csharp
public sealed class LoungeAccess
{
    public bool CanEnter(Customer customer, Voucher? voucher, DateOnly today)
    {
        if (!customer.NotVip)
        {
            return true;
        }
        if (voucher == null)
        {
            return false;
        }
        if (!voucher.IsNotExpired(today))
        {
            return false;
        }
        return true;
    }

    public string Badge(Customer customer)
    {
        return !customer.NotVip ? "VIP" : "STANDARD";
    }
}
```

**Po (`LoungeAccess.cs`):**

```csharp
public sealed class LoungeAccess
{
    public bool CanEnter(Customer customer, Voucher? voucher, DateOnly today)
    {
        if (customer.Vip)
        {
            return true;
        }
        if (voucher == null)
        {
            return false;
        }
        if (voucher.IsExpired(today))
        {
            return false;
        }
        return true;
    }

    public string Badge(Customer customer)
    {
        return customer.Vip ? "VIP" : "STANDARD";
    }
}
```

(`Customer` i `Voucher` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** to mechaniczna zamiana `!Negatyw` na `Pozytyw`, więc nie wymyślamy logiki od nowa.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s09 1 2`

### Krok 3: odwrócenie delegacji

**Zmiany:**

1. W `Voucher` regułę z `IsNotExpired` wstawiamy do `IsExpired` (Inline Method, ⌥⌘N) i skracamy podwójne zaprzeczenie. Metoda `IsNotExpired` znika, bo nikt jej już nie używa.
2. W `Customer` parametr pozycyjny `NotVip` zmieniamy na `Vip`, a wyliczana właściwość `Vip` znika, bo rekord sam tworzy właściwość o tej nazwie.
3. Wszyscy, którzy tworzą `Customer`, muszą odwrócić przekazywaną wartość. Robimy to ręcznie, bo Rename (⇧F6) zmienia tylko nazwę, a nie znaczenie.
4. `LoungeAccess` nie wymaga zmian, bo już w kroku 2 przeszedł na pozytywne nazwy.

**Przed (`Voucher.cs`):**

```csharp
public sealed record Voucher(string Code, DateOnly ValidUntil)
{
    public bool IsNotExpired(DateOnly today)
    {
        return !(today > ValidUntil);
    }

    public bool IsExpired(DateOnly today)
    {
        return !IsNotExpired(today);
    }
}
```

**Po (`Voucher.cs`):**

```csharp
public sealed record Voucher(string Code, DateOnly ValidUntil)
{
    public bool IsExpired(DateOnly today)
    {
        return today > ValidUntil;
    }
}
```

**Przed (`Customer.cs`):**

```csharp
public sealed record Customer(string Email, bool NotVip)
{
    public bool Vip => !NotVip;
}
```

**Po (`Customer.cs`):**

```csharp
public sealed record Customer(string Email, bool Vip);
```

**Uruchom:** test zielony. Zwróć uwagę na adapter w teście: dla `Step3` tworzy `new Customer("anna@kino.pl", !v.NotVip)`.
**Co powiedzieć:** to jest migracja granicy. Gdyby rekord trafiał do JSON-a albo bazy, pole `NotVip` w danych trzeba by migrować osobno.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s09 2 3`

### Rozwiązanie i uzasadnienie

`Step3`: `customer.Vip` i `voucher.IsExpired(today)`. Sekwencja ze slajdu: predykat pozytywny delegujący, migracja po jednym użyciu, odwrócenie delegacji.

### Pułapki

- `bool?` nie jest dwustanowy: `!NotVip` dla `null` daje `null` (i nie przejdzie jako warunek `if` bez rzutowania), `NotVip != true` daje `true`. Pozytywna wersja musi zachować, co znaczy `null`.
- Rename parametru pozycyjnego rekordu przez ⇧F6 bez odwrócenia wartości - wywołania pozycyjne kompilują się dalej, a znaczenie jest odwrotne.
- "Dopełnienie" z przesuniętą granicą (`today >= ValidUntil` zamiast `today > ValidUntil`).

### Pytanie do sali

Gdzie w Waszym kodzie negatywna nazwa żyje w kolumnie bazy albo w pliku konfiguracyjnym?

## Scena s10. Remove Boolean Method Parameters - migracja API

**Temat ze slajdów:** 7.11. Koniec z flagami w parametrach (Remove Boolean Method Parameters)
**Namespace:** `Training.Workshop.M7.S10BooleanParameter` (katalog `csharp/src/Training.Workshop/M7/S10BooleanParameter`) · **Test:** `scripts/warsztat.sh --lang cs test m7/s10` (`S10EquivalenceTest`, `S10BinaryCompatibilityTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `TicketService.Book` ma dwie flagi, więc wywołanie `Book(..., true, false)` nic nie mówi bez zaglądania do sygnatury. Kanał zamieniamy na jawne metody `BookOnline` i `BookAtBoxOffice`, okulary na enum `Glasses`, migrujemy klientów po jednym i dopiero na końcu usuwamy starą metodę.

**Zasada:** Remove Boolean Method Parameters zastępuje literał `true`/`false`, który steruje zachowaniem, jawną metodą albo typem. Nie każdy `bool` jest flagą: dana z formularza zostaje daną, a przy wielu flagach zamiast metody na każdą kombinację robimy przegląd odpowiedzialności i obiekt polityki. Stara metoda zostaje jako `[Obsolete]` i delegująca do końca migracji, bo jej usunięcie łamie zgodność binarną.

**Efekt:** Wywołania w `MobileApp` i `BoxOfficeTerminal` czytają się bez sygnatury, a ostrzeżenia CS0618 (i tłumiące je pragmy) znikają. Usunięcie starej metody w bibliotece publicznej to zmiana łamiąca zgodność, więc wymaga jawnego kryterium końca migracji.

**Różnica względem Javy:** kroki są 1:1 z Javą, ale projekt ma `TreatWarningsAsErrors`, więc ostrzeżenie CS0618 w niezmigrowanych klientach byłoby błędem kompilacji. Dlatego `MobileApp` i `BoxOfficeTerminal` w krokach 1-2 mają lokalne `#pragma warning disable CS0618` z komentarzem "to lista klientów do migracji", a krok 3 usuwa pragmy razem z migracją. W Javie ostrzeżenia `[deprecation]` są tylko ostrzeżeniami. Dochodzi też test `S10BinaryCompatibilityTest` (4 przypadki, tylko w C#), który pokazuje zgodność binarną na prawdziwych assembly - patrz sekcja po kroku 4.

### Co widzimy

`TicketService.Book(title, format, seats, online, ownGlasses)` ma dwie flagi. Klienci: `MobileApp` woła `Book(..., true, false)`, `BoxOfficeTerminal` woła `Book(..., false, customerHasGlasses)`. Z miejsca wywołania nie widać, co znaczy `true`.

```csharp
return _tickets.Book(title, format, seats, true, false);
```

`customerHasGlasses` w terminalu to dana z formularza, a nie flaga sterująca. Nie każdy `bool` jest zapachem.

### Krok 1: jawne metody dla kanału, stara metoda [Obsolete]

**Zmiany:**

1. `TicketService` dostaje publiczne metody `BookOnline` i `BookAtBoxOffice`. Nazwa metody mówi o kanale sprzedaży, więc flaga `online` nie jest w nich potrzebna.
2. Dotychczasowe ciało `Book` przenosimy do prywatnej metody `Book(..., Channel, ...)`, a kanał opisuje prywatny enum `Channel`.
3. Stara publiczna metoda `Book` z dwiema flagami dostaje `[Obsolete]` i tylko wybiera jedną z nowych metod. Jej sygnatura i zachowanie się nie zmieniają.
4. Klienci `MobileApp` i `BoxOfficeTerminal` nadal wołają starą metodę. Projekt traktuje ostrzeżenia jak błędy, więc wokół obu wywołań dopisujemy `#pragma warning disable CS0618`.

**Przed (`TicketService.cs`):**

```csharp
public sealed class TicketService
{
    private const decimal GlassesPrice = 3.00m;
    private const decimal Fee = 2.00m;

    public string Book(string title, string format, int seats, bool online, bool ownGlasses)
    {
        var basePrice = format switch
        {
            "IMAX" => 40.00m,
            "3D" => 32.00m,
            _ => 25.00m,
        };
        decimal count = seats;
        var total = basePrice * count;
        if (format == "3D" && !ownGlasses)
        {
            total += GlassesPrice * count;
        }
        if (online)
        {
            total += Fee * count;
        }
        return title + " " + format + " x" + seats + (online ? " online" : " kasa") + ": "
            + total.ToString(CultureInfo.InvariantCulture);
    }
}
```

**Po (`TicketService.cs`):**

```csharp
public sealed class TicketService
{
    private const decimal GlassesPrice = 3.00m;
    private const decimal Fee = 2.00m;

    private enum Channel { Online, BoxOffice }

    /// <summary>Przestarzałe: użyj <see cref="BookOnline"/> albo <see cref="BookAtBoxOffice"/>.</summary>
    [Obsolete("użyj BookOnline albo BookAtBoxOffice")]
    public string Book(string title, string format, int seats, bool online, bool ownGlasses)
    {
        return online
            ? BookOnline(title, format, seats, ownGlasses)
            : BookAtBoxOffice(title, format, seats, ownGlasses);
    }

    public string BookOnline(string title, string format, int seats, bool ownGlasses)
    {
        return Book(title, format, seats, Channel.Online, ownGlasses);
    }

    public string BookAtBoxOffice(string title, string format, int seats, bool ownGlasses)
    {
        return Book(title, format, seats, Channel.BoxOffice, ownGlasses);
    }

    private string Book(string title, string format, int seats, Channel channel, bool ownGlasses)
    {
        var basePrice = format switch
        {
            "IMAX" => 40.00m,
            "3D" => 32.00m,
            _ => 25.00m,
        };
        decimal count = seats;
        var total = basePrice * count;
        if (format == "3D" && !ownGlasses)
        {
            total += GlassesPrice * count;
        }
        if (channel == Channel.Online)
        {
            total += Fee * count;
        }
        return title + " " + format + " x" + seats
            + (channel == Channel.Online ? " online" : " kasa") + ": "
            + total.ToString(CultureInfo.InvariantCulture);
    }
}
```

**Przed (`MobileApp.cs`):**

```csharp
public string Buy(string title, string format, int seats)
{
    return _tickets.Book(title, format, seats, true, false);
}
```

**Po (`MobileApp.cs`):**

```csharp
public string Buy(string title, string format, int seats)
{
    // Kompilator zgłasza CS0618 (przestarzałe API) - to lista klientów do migracji.
    // Projekt ma TreatWarningsAsErrors, więc do czasu migracji (krok 3) tłumimy je lokalnie i jawnie.
#pragma warning disable CS0618
    return _tickets.Book(title, format, seats, true, false);
#pragma warning restore CS0618
}
```

**Przed (`BoxOfficeTerminal.cs`):**

```csharp
public string Sell(string title, string format, int seats, bool customerHasGlasses)
{
    return _tickets.Book(title, format, seats, false, customerHasGlasses);
}
```

**Po (`BoxOfficeTerminal.cs`):**

```csharp
public string Sell(string title, string format, int seats, bool customerHasGlasses)
{
    // Kompilator zgłasza CS0618 (przestarzałe API) - to lista klientów do migracji.
    // Projekt ma TreatWarningsAsErrors, więc do czasu migracji (krok 3) tłumimy je lokalnie i jawnie.
#pragma warning disable CS0618
    return _tickets.Book(title, format, seats, false, customerHasGlasses);
#pragma warning restore CS0618
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s10` - 35 testów zielonych (31 testów równoważności i 4 testy zgodności binarnej). Kompilator zgłasza CS0618 w obu klientach - dopóki nie stoją tam pragmy, `TreatWarningsAsErrors` nie pozwoli zbudować projektu.
**Co powiedzieć:** ostrzeżenia kompilatora to lista klientów do migracji - u nas dodatkowo jawna, bo każda pragma to jeden klient. Stara metoda zostaje, bo skompilowany wcześniej klient z innego assembly odwołuje się do tej sygnatury w IL (zgodność binarna).
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s10 0 1`

### Krok 2: druga flaga jako typ

**Zmiany:**

1. Powstaje enum `Glasses` z wartościami `Own` i `Rented`. W miejscu wywołania widać wprost, czy klient ma własne okulary, czy je wypożycza.
2. W `BookOnline`, `BookAtBoxOffice` i prywatnej metodzie `Book` parametr `bool ownGlasses` zmieniamy na `Glasses glasses` (Change Signature, ⌘F6).
3. Warunek dopłaty za okulary `!ownGlasses` zmienia się na `glasses == Glasses.Rented`.
4. Stara metoda `Book` zachowuje flagi i tłumaczy `ownGlasses` na `Glasses`, więc klienci się nie zmieniają.

**Przed (`TicketService.cs`):**

```csharp
/// <summary>Przestarzałe: użyj <see cref="BookOnline"/> albo <see cref="BookAtBoxOffice"/>.</summary>
[Obsolete("użyj BookOnline albo BookAtBoxOffice")]
public string Book(string title, string format, int seats, bool online, bool ownGlasses)
{
    return online
        ? BookOnline(title, format, seats, ownGlasses)
        : BookAtBoxOffice(title, format, seats, ownGlasses);
}

public string BookOnline(string title, string format, int seats, bool ownGlasses)
{
    return Book(title, format, seats, Channel.Online, ownGlasses);
}

public string BookAtBoxOffice(string title, string format, int seats, bool ownGlasses)
{
    return Book(title, format, seats, Channel.BoxOffice, ownGlasses);
}

private string Book(string title, string format, int seats, Channel channel, bool ownGlasses)
{
    var basePrice = format switch
    {
        "IMAX" => 40.00m,
        "3D" => 32.00m,
        _ => 25.00m,
    };
    decimal count = seats;
    var total = basePrice * count;
    if (format == "3D" && !ownGlasses)
    {
        total += GlassesPrice * count;
    }
    if (channel == Channel.Online)
    {
        total += Fee * count;
    }
    return title + " " + format + " x" + seats
        + (channel == Channel.Online ? " online" : " kasa") + ": "
        + total.ToString(CultureInfo.InvariantCulture);
}
```

**Po (`Glasses.cs`, nowy enum):**

```csharp
public enum Glasses
{
    Own,
    Rented,
}
```

**Po (`TicketService.cs`):**

```csharp
/// <summary>Przestarzałe: użyj <see cref="BookOnline"/> albo <see cref="BookAtBoxOffice"/>.</summary>
[Obsolete("użyj BookOnline albo BookAtBoxOffice")]
public string Book(string title, string format, int seats, bool online, bool ownGlasses)
{
    var glasses = ownGlasses ? Glasses.Own : Glasses.Rented;
    return online
        ? BookOnline(title, format, seats, glasses)
        : BookAtBoxOffice(title, format, seats, glasses);
}

public string BookOnline(string title, string format, int seats, Glasses glasses)
{
    return Book(title, format, seats, Channel.Online, glasses);
}

public string BookAtBoxOffice(string title, string format, int seats, Glasses glasses)
{
    return Book(title, format, seats, Channel.BoxOffice, glasses);
}

private string Book(string title, string format, int seats, Channel channel, Glasses glasses)
{
    var basePrice = format switch
    {
        "IMAX" => 40.00m,
        "3D" => 32.00m,
        _ => 25.00m,
    };
    decimal count = seats;
    var total = basePrice * count;
    if (format == "3D" && glasses == Glasses.Rented)
    {
        total += GlassesPrice * count;
    }
    if (channel == Channel.Online)
    {
        total += Fee * count;
    }
    return title + " " + format + " x" + seats
        + (channel == Channel.Online ? " online" : " kasa") + ": "
        + total.ToString(CultureInfo.InvariantCulture);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** nie robimy czterech metod na każdą kombinację (`BookOnlineWithOwnGlasses`...). Kanał jest metodą, okulary są wartością. Przy trzech i więcej flagach lepszy jest obiekt polityki i przegląd odpowiedzialności. I nie idziemy na skrót `Glasses glasses = Glasses.Rented`: wartość domyślna jest wkompilowana w miejsce wywołania, a dodanie parametru opcjonalnego zmienia sygnaturę metody w IL (komentarz w `TicketService` i test zgodności binarnej niżej).
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s10 1 2`

### Krok 3: migracja klientów

**Zmiany:**

1. `MobileApp.Buy` woła teraz `BookOnline(...)` z wartością `Glasses.Rented` zamiast `Book(..., true, false)`.
2. `BoxOfficeTerminal.Sell` woła `BookAtBoxOffice(...)`. Parametr `customerHasGlasses` zostaje typem logicznym, bo to dana z formularza, i dopiero tu tłumaczymy go na `Glasses`.
3. Z obu klientów znikają dyrektywy `#pragma warning disable CS0618`, bo nie używają już przestarzałego API. `TicketService` się nie zmienia.

**Przed (`MobileApp.cs`):**

```csharp
public string Buy(string title, string format, int seats)
{
    // Kompilator zgłasza CS0618 (przestarzałe API) - to lista klientów do migracji.
    // Projekt ma TreatWarningsAsErrors, więc do czasu migracji (krok 3) tłumimy je lokalnie i jawnie.
#pragma warning disable CS0618
    return _tickets.Book(title, format, seats, true, false);
#pragma warning restore CS0618
}
```

**Po (`MobileApp.cs`):**

```csharp
public string Buy(string title, string format, int seats)
{
    return _tickets.BookOnline(title, format, seats, Glasses.Rented);
}
```

**Przed (`BoxOfficeTerminal.cs`):**

```csharp
public string Sell(string title, string format, int seats, bool customerHasGlasses)
{
    // Kompilator zgłasza CS0618 (przestarzałe API) - to lista klientów do migracji.
    // Projekt ma TreatWarningsAsErrors, więc do czasu migracji (krok 3) tłumimy je lokalnie i jawnie.
#pragma warning disable CS0618
    return _tickets.Book(title, format, seats, false, customerHasGlasses);
#pragma warning restore CS0618
}
```

**Po (`BoxOfficeTerminal.cs`):**

```csharp
public string Sell(string title, string format, int seats, bool customerHasGlasses)
{
    var glasses = customerHasGlasses ? Glasses.Own : Glasses.Rented;
    return _tickets.BookAtBoxOffice(title, format, seats, glasses);
}
```

**Uruchom:** test zielony, w kodzie produkcyjnym nie ma już ani CS0618, ani pragm.
**Co powiedzieć:** migrujemy jednego klienta naraz i po każdym uruchamiamy test. Wywołanie czyta się bez zaglądania do sygnatury.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s10 2 3`

### Krok 4: Safe Delete starej metody

**Zmiany:**

1. Z `TicketService` usuwamy przestarzałą publiczną metodę `Book` z dwiema flagami (Safe Delete, ⌘⌦). Rider potwierdza, że w kodzie produkcyjnym nikt jej nie używa.
2. Publiczne API tworzą teraz tylko `BookOnline` i `BookAtBoxOffice`. Ich kod się nie zmienia.

**Przed (`TicketService.cs`):**

```csharp
/// <summary>Przestarzałe: użyj <see cref="BookOnline"/> albo <see cref="BookAtBoxOffice"/>.</summary>
[Obsolete("użyj BookOnline albo BookAtBoxOffice")]
public string Book(string title, string format, int seats, bool online, bool ownGlasses)
{
    var glasses = ownGlasses ? Glasses.Own : Glasses.Rented;
    return online
        ? BookOnline(title, format, seats, glasses)
        : BookAtBoxOffice(title, format, seats, glasses);
}

public string BookOnline(string title, string format, int seats, Glasses glasses)
{
    return Book(title, format, seats, Channel.Online, glasses);
}

public string BookAtBoxOffice(string title, string format, int seats, Glasses glasses)
{
    return Book(title, format, seats, Channel.BoxOffice, glasses);
}
```

**Po (`TicketService.cs`):**

```csharp
public string BookOnline(string title, string format, int seats, Glasses glasses)
{
    return Book(title, format, seats, Channel.Online, glasses);
}

public string BookAtBoxOffice(string title, string format, int seats, Glasses glasses)
{
    return Book(title, format, seats, Channel.BoxOffice, glasses);
}
```

(prywatna metoda `Book(..., Channel, ...)` i klienci bez zmian)

**Uruchom:** test zielony (testy starego API w `S10EquivalenceTest` obejmują tylko `Start`..`Step3`).
**Co powiedzieć:** koniec okresu przejściowego to decyzja z jawnym kryterium ("wszyscy klienci zmigrowani, wydanie X"). W bibliotece publicznej to zmiana łamiąca zgodność binarną - i to możemy teraz pokazać, a nie tylko powiedzieć.
**Snapshot:** `Step4/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s10 3 4`

### Dodatkowo w C#: S10BinaryCompatibilityTest - zgodność binarna na prawdziwych assembly

W Javie zgodność binarna zostaje w sferze słów ("stary `.class` innego modułu oczekuje tej sygnatury"). W C# scena ma dodatkowy test, który to uruchamia. Roslyn kompiluje w pamięci "bibliotekę `CineLib`" w dwóch wersjach i "starego klienta" skompilowanego tylko przeciw wersji 1. Klient jest potem uruchamiany z wersją 2 podmienioną w kolekcjonowalnym `AssemblyLoadContext` - tak jak po wdrożeniu nowej biblioteki bez przebudowy modułów, które jej używają. Stary klient to jedna linia:

```csharp
public static string Run() => new CineLib.TicketService().Book("Diuna", "IMAX", 2, true, false);
```

Cztery przypadki:

1. `ObsoleteOverloadKeepsOldBinariesWorkingUntilSafeDelete` - biblioteką są **prawdziwe pliki sceny** (`TicketService.cs` i `Glasses.cs` z `Step3` i `Step4`, czytane z dysku, z przestrzenią nazw podmienioną na wspólne `CineLib`). Stary klient działa ze `Step3` (`Diuna IMAX x2 online: 84.00`, bo przeciążenie `[Obsolete]` wciąż istnieje), a ze `Step4` dostaje `MissingMethodException`.
2. `SafeDeleteIsAlsoASourceBreakForUnmigratedClients` - przebudowa starego klienta przeciw `Step4` kończy się błędem CS1061. Safe Delete łamie więc zgodność i binarną, i źródłową.
3. `AddingAnOptionalParameterCompilesButBreaksOldBinaries` - kuszący skrót "dodajmy `Glasses glasses = Glasses.Rented` do istniejącej `BookOnline(format, seats)`" jest zgodny źródłowo (rekompilacja klienta działa, `37.00`), ale stary binarny klient dostaje `MissingMethodException`, bo metoda z dwoma parametrami przestała istnieć w IL.
4. `DefaultValueIsBakedIntoTheCallerUntilItIsRecompiled` - zmiana wartości domyślnej (`Rented` na `Own`) nie dociera do starego klienta: nadal płaci `37.00` z wypożyczonymi okularami, a dopiero po rekompilacji `34.00`. Wartość domyślna jest stałą wkompilowaną w miejsce wywołania.

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s10` - 4 przypadki są częścią 35 testów sceny. Pokaż je w Rider z okna Unit Tests po kroku 4 albo przy Pytaniu do sali.
**Co powiedzieć:** w bibliotece publicznej migrację robimy przeciążeniem z `[Obsolete]` (ewentualnie `[Obsolete("...", error: true)]` jako etap pośredni przed usunięciem: nowy kod się nie skompiluje, stare binaria dalej działają), a nie parametrami opcjonalnymi. Usunięcie przeciążenia to zmiana łamiąca zgodność binarną i źródłową - robimy ją świadomie, w wydaniu z nowym numerem głównym.

### Rozwiązanie i uzasadnienie

`Step4/TicketService`: dwie jawne metody i enum. Migracja przebiega tak jak na slajdzie: dodajemy jawne metody, klientów migrujemy pojedynczo, stara metoda deleguje do końca migracji i dopiero wtedy ją usuwamy. `S10BinaryCompatibilityTest` pokazuje, dlaczego ta kolejność jest bezpieczna dla starych binariów, a skrót z parametrem opcjonalnym - nie.

### Pułapki

- Usunięcie starej metody w tym samym commicie co dodanie nowych.
- Zamiana każdego `bool` na enum, także danych z formularza.
- Metoda na każdą kombinację flag zamiast przeglądu odpowiedzialności.
- Parametr opcjonalny zamiast przeciążenia: zgodny źródłowo, ale łamie stare binaria, a wartość domyślna zostaje wkompilowana u klienta (przypadki 3 i 4 testu zgodności binarnej).
- `#pragma warning disable CS0618` na cały plik albo `<NoWarn>CS0618</NoWarn>` w projekcie - lista klientów do migracji znika, a stare API zostaje na zawsze.

### Pytanie do sali

Jak długo trzymać `[Obsolete]` w bibliotece używanej przez inne zespoły? Kto mierzy, czy ktoś go jeszcze woła?

## Scena s11. Remove Middle Man - fasada kina

**Temat ze slajdów:** 7.12. Usunięcie pośrednika (Remove Middle Man)
**Namespace:** `Training.Workshop.M7.S11MiddleMan` · **Test:** `scripts/warsztat.sh --lang cs test m7/s11` (`S11EquivalenceTest`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `CinemaFacade` prawie wszystko deleguje 1:1 do `ScreeningCatalog`, ale w `FreeSeats` po cichu zamienia nieznany seans na 0 wolnych miejsc. Przenosimy to tłumaczenie do `SeatBadge`, migrujemy obu klientów do katalogu po jednym i usuwamy fasadę.

**Zasada:** Remove Middle Man usuwa pośrednika, który tylko przekazuje wywołania dalej, i pozwala klientom rozmawiać bezpośrednio z właściwym obiektem - ruch odwrotny to Hide Delegate. Najpierw sprawdzamy, czy pośrednik nie robi czegoś więcej (autoryzacja, transakcja, telemetria, retry, translacja błędów), bo fasada modułu czy seam testowy mogą być wartościowe.

**Efekt:** Klienci zależą bezpośrednio od `ScreeningCatalog`, a zachowanie "nieznany seans = WYPRZEDANE" zostało zachowane w jedynym miejscu, które go potrzebuje. To dziwne zachowanie jest teraz widoczne i czeka na osobną decyzję.

**Różnica względem Javy:** `NoSuchElementException` to `KeyNotFoundException`, a `LinkedHashMap` w katalogu to `OrderedDictionary<string, Screening>` (.NET 9+), żeby kolejność tablicy seansów była gwarantowana.

### Co widzimy

`CinemaFacade` deleguje 1:1 do `ScreeningCatalog` - prawie. `FreeSeats` po cichu tłumaczy `KeyNotFoundException` na 0, więc `SeatBadge` pokazuje "WYPRZEDANE" dla nieznanego seansu. Dwóch klientów: `SeatBadge` i `DailyBoard`.

```csharp
public int FreeSeats(string id)
{
    try
    {
        return _catalog.FreeSeats(id);
    }
    catch (KeyNotFoundException)
    {
        return 0;
    }
}
```

### Krok 1: pośrednik staje się czystym forwarderem

**Zmiany:**

1. W `SeatBadge` dodaj prywatną metodę `FreeSeats(id)` z `try/catch` przeniesionym z fasady (`KeyNotFoundException` tłumaczony na 0); `Badge` woła teraz tę metodę. To jedyny klient, który polega na tłumaczeniu.
2. W `CinemaFacade.FreeSeats` usuń `try/catch` - zostaje zwykłe delegowanie `return _catalog.FreeSeats(id);`.

**Przed:**

```csharp
// CinemaFacade
public int FreeSeats(string id)
{
    try
    {
        return _catalog.FreeSeats(id);
    }
    catch (KeyNotFoundException)
    {
        return 0;
    }
}
```

**Po:**

```csharp
// SeatBadge
private int FreeSeats(string id)
{
    try
    {
        return _cinema.FreeSeats(id);
    }
    catch (KeyNotFoundException)
    {
        return 0;
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s11` - przypadek "nieznany seans wygląda jak wyprzedany" nadal zielony.
**Co powiedzieć:** najpierw sprawdź, co pośrednik naprawdę robi: autoryzacja, transakcja, telemetria, retry, translacja błędów. Tu była translacja - przenosimy ją do klienta, zanim usuniemy pośrednika.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s11 0 1`

### Krok 2: pierwszy klient rozmawia z katalogiem

**Zmiany:**

1. W konstruktorze `SeatBadge` zmień typ parametru z `CinemaFacade` na `ScreeningCatalog` (zmiana sygnatury), a pole przemianuj z `_cinema` na `_catalog`.
2. W `Badge` i prywatnym `FreeSeats` wywołania idą teraz na `_catalog` - metody katalogu mają te same nazwy i sygnatury.

**Przed:**

```csharp
private readonly CinemaFacade _cinema;

public SeatBadge(CinemaFacade cinema)
{
    ArgumentNullException.ThrowIfNull(cinema);
    _cinema = cinema;
}
```

**Po:**

```csharp
private readonly ScreeningCatalog _catalog;

public SeatBadge(ScreeningCatalog catalog)
{
    ArgumentNullException.ThrowIfNull(catalog);
    _catalog = catalog;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** jeden klient naraz. `DailyBoard` wciąż używa fasady i działa.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s11 1 2`

### Krok 3: ostatni klient i Safe Delete fasady

**Zmiany:**

1. Ten sam ruch w `DailyBoard`: konstruktor przyjmuje `ScreeningCatalog`, pole `_cinema` staje się `_catalog`, a wywołanie `_cinema.Screenings()` zamień na `_catalog.All()`.
2. Usuń plik `CinemaFacade.cs` (bezpieczne usunięcie - fasada nie ma już klientów).

**Przed:**

```csharp
private readonly CinemaFacade _cinema;
...
public string Render()
{
    return string.Join("\n", _cinema.Screenings()
        .Select(screening => screening.Id + " " + screening.Title + " " + screening.Format));
}
```

**Po:**

```csharp
return string.Join("\n", _catalog.All()
    .Select(screening => screening.Id + " " + screening.Title + " " + screening.Format));
```

**Uruchom:** test zielony.
**Co powiedzieć:** odwrotny ruch to Hide Delegate. Fasada modułu albo seam testowy mogą być wartościowe - usuwamy pośrednika, który nic nie wnosi.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s11 2 3`

### Rozwiązanie i uzasadnienie

`Step3`: dwaj klienci zależą od `ScreeningCatalog`, zachowanie dla nieznanego seansu zachowane w jedynym miejscu, które go potrzebuje. Test `CatalogItselfRejectsUnknownScreening` pokazuje, dlaczego krok 1 był konieczny.

### Pułapki

- Wstawienie wszystkich metod fasady w miejsca wywołań naraz, bez sprawdzenia, że któraś tłumaczy błędy.
- Usunięcie fasady, która jest granicą modułu (klienci z innych przestrzeni nazw albo assembly zaczną zależeć od szczegółów).
- Utrwalenie dziwnego zachowania ("nieznany = wyprzedany") bez notatki - to kandydat na osobną decyzję.

### Pytanie do sali

Czy "nieznany seans = WYPRZEDANE" to błąd? Kiedy wolno go poprawić?

## Scena s12. Return ASAP - wyszukiwanie wolnego miejsca

**Temat ze slajdów:** 7.13. Natychmiastowy zwrot wyniku (Return ASAP)
**Namespace:** `Training.Workshop.M7.S12ReturnAsap` (katalog `csharp/src/Training.Workshop/M7/S12ReturnAsap`) · **Test:** `scripts/warsztat.sh --lang cs test m7/s12` (`S12EquivalenceTest`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `SeatFinder` trzyma się zasady jednego wyjścia: `SeatClass` ma zagnieżdżone `if` ze zmienną `result`, a `FirstFree` pętlę z flagą `found`. Zamieniamy je na guard clauses i `return` w miejscu, gdzie wynik jest już znany.

**Zasada:** Return ASAP każe zwracać wynik tam, gdzie jest ostateczny, zamiast nieść go w zmiennej i fladze do końca metody. Wczesny `return` nie może jednak ominąć wymaganej mutacji ani zmienić sposobu dostępu do danych, a `return` w `try` nadal uruchamia `finally`.

**Efekt:** Obie metody nie mają flag ani zmiennych wyniku, a licznik `Inspected` jest taki sam, bo `return` stoi po inkrementacji. Celowo zostają `Count` i `seats[index]`, bo `foreach` (enumerator) albo LINQ zmieniłby sposób czytania listy.

**Różnica względem Javy:** `Optional<String>` to `string?`, więc oczekiwany tekst ma `B10` albo `null` zamiast `Optional[B10]` albo `Optional.empty`. Licznik jest właściwością `Inspected`, a lista indeksowana przez `Count` i `seats[index]` (w Javie `size()` i `get(index)`).

### Co widzimy

`SeatFinder` ma dwie metody w stylu "jeden punkt wyjścia": `SeatClass` z zagnieżdżonymi `if` i zmienną `result`, oraz `FirstFree` z pętlą `while (!found && index < seats.Count)`. Licznik `Inspected` (metryka dla działu IT) jest efektem ubocznym, który musi przetrwać zmianę.

```csharp
while (!found && index < seats.Count)
{
    var seat = seats[index];
    _inspected++;
    if (seat.Row >= minRow && !seat.Taken)
    {
        result = seat.Label;
        found = true;
    }
    index++;
}
```

### Krok 1: guard clauses

**Zmiany:**

1. W `SeatFinder.SeatClass` odwracamy warunki dla braku miejsca i miejsca zajętego (Invert 'if', ⌥⏎), dzięki czemu oba przypadki kończą metodę od razu.
2. Każde przypisanie do zmiennej `result` zamieniamy na `return` z tą wartością. Zmienna znika, a wynik domyślny `"STANDARD"` trafia na koniec metody.
3. W `FirstFree` warunek otaczający całą pętlę zamieniamy na guard clause: dla `null` metoda od razu zwraca `null`. Sama pętla z flagą `found` jeszcze się nie zmienia.

**Przed (`SeatFinder.cs`):**

```csharp
public string SeatClass(Seat? seat, int vipFromRow)
{
    var result = "STANDARD";
    if (seat != null)
    {
        if (!seat.Taken)
        {
            if (seat.Row >= vipFromRow)
            {
                result = "VIP";
            }
        }
        else
        {
            result = "ZAJETE";
        }
    }
    else
    {
        result = "BRAK";
    }
    return result;
}

public string? FirstFree(IReadOnlyList<Seat>? seats, int minRow)
{
    string? result = null;
    if (seats != null)
    {
        var found = false;
        var index = 0;
        while (!found && index < seats.Count)
        {
            var seat = seats[index];
            _inspected++;
            if (seat.Row >= minRow && !seat.Taken)
            {
                result = seat.Label;
                found = true;
            }
            index++;
        }
    }
    return result;
}
```

**Po (`SeatFinder.cs`):**

```csharp
public string SeatClass(Seat? seat, int vipFromRow)
{
    if (seat == null)
    {
        return "BRAK";
    }
    if (seat.Taken)
    {
        return "ZAJETE";
    }
    if (seat.Row >= vipFromRow)
    {
        return "VIP";
    }
    return "STANDARD";
}

public string? FirstFree(IReadOnlyList<Seat>? seats, int minRow)
{
    if (seats == null)
    {
        return null;
    }
    string? result = null;
    var found = false;
    var index = 0;
    while (!found && index < seats.Count)
    {
        var seat = seats[index];
        _inspected++;
        if (seat.Row >= minRow && !seat.Taken)
        {
            result = seat.Label;
            found = true;
        }
        index++;
    }
    return result;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s12` - 12 testów zielonych.
**Co powiedzieć:** kolejność sprawdzeń jest zachowana: miejsce zajęte w rzędzie VIP to nadal "ZAJETE".
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s12 0 1`

### Krok 2: Return ASAP w pętli

**Zmiany:**

1. W `FirstFree` miejsce, które spełnia warunek, zwracamy od razu: `return seat.Label` zastępuje przypisanie do `result` i ustawienie flagi `found`.
2. Zmienne `result` i `found` znikają, a po pętli stoi `return null`.
3. Pętlę `while` zamieniamy na `for` z licznikiem `index`. Nadal czytamy listę przez `Count` i `seats[index]`.
4. Zwiększenie licznika `_inspected` zostaje przed `return`, więc liczba sprawdzonych miejsc się nie zmienia.

**Przed (`SeatFinder.cs`):**

```csharp
public string? FirstFree(IReadOnlyList<Seat>? seats, int minRow)
{
    if (seats == null)
    {
        return null;
    }
    string? result = null;
    var found = false;
    var index = 0;
    while (!found && index < seats.Count)
    {
        var seat = seats[index];
        _inspected++;
        if (seat.Row >= minRow && !seat.Taken)
        {
            result = seat.Label;
            found = true;
        }
        index++;
    }
    return result;
}
```

**Po (`SeatFinder.cs`):**

```csharp
public string? FirstFree(IReadOnlyList<Seat>? seats, int minRow)
{
    if (seats == null)
    {
        return null;
    }
    for (var index = 0; index < seats.Count; index++)
    {
        var seat = seats[index];
        _inspected++;
        if (seat.Row >= minRow && !seat.Taken)
        {
            return seat.Label;
        }
    }
    return null;
}
```

(metoda `SeatClass` bez zmian)

**Uruchom:** test zielony - "B10 sprawdzono=3" dla pierwszego wolnego VIP.
**Co powiedzieć:** zwracamy tam, gdzie wynik jest ostateczny, ale **po** `_inspected++`. Gdyby `return` trafił przed inkrementację, licznik różniłby się o jeden i test by to złapał.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s12 1 2`

### Rozwiązanie i uzasadnienie

`Step2/SeatFinder`: bez flag i zmiennych wyniku, `Count`/`seats[index]` zachowane (enumerator w `foreach` zmieniłby sposób dostępu do listy, np. dla listy leniwej albo z licznikiem wywołań).

### Pułapki

- `return` w `try` uruchamia `finally`. C# nie pozwala na `return` w `finally` (CS0157), ale wyjątek rzucony w `finally` zastąpi wynik.
- Wczesny `return` przed wymaganą mutacją (licznik, log, zwolnienie blokady).
- "Przy okazji" zamiana na LINQ `FirstOrDefault` - inny sposób iteracji (enumerator), inne zachowanie dla `null` w liście, a licznik trzeba by zwiększać w lambdzie.

### Pytanie do sali

Czy reguła "jeden return na metodę" ma jeszcze sens w C# z `using` i `try`/`finally`?

## Scena s13. Remove God Class - kampania na kopii CinemaManager

**Temat ze slajdów:** 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes)
**Namespace:** `Training.Workshop.M7.S13GodClass` (katalog `csharp/src/Training.Workshop/M7/S13GodClass`) · **Test:** `scripts/warsztat.sh --lang cs test m7/s13` (`S13GoldenMasterTest`)
**Czas:** ~30 min

### W skrócie

**Co robimy:** Kopia `CinemaManager` to ponad 370 linii z cennikiem, powiadomieniami, rezerwacjami w `object?[]` i raportami w jednej klasie. Prowadzimy kampanię czterech pionowych wycinków: `PricingService`, `NotificationService`, `Booking` z `BookingRepository` i `ReportService`, z golden masterem po każdym kroku.

**Zasada:** God Class to klasa o niskiej spójności, wielu powodach zmiany i roli centralnego węzła zależności, a nie po prostu długi plik. Usuwamy ją kampanią małych Extract Class i Move Method w obszarze bieżącej zmiany: stara klasa zostaje fasadą, a stan dostaje jednego właściciela. To nie jest przepisanie od nowa.

**Efekt:** Publiczne API `CinemaManager` i pełny wektor zachowania (maile, SMS-y, bramka, raporty) są identyczne, a dane rezerwacji mają nazwany typ. Świadomie zostają `double` w cenach, globalny magazyn `LegacyDb` i brak atomowości - to osobne decyzje na kolejne kroki.

**Różnica względem Javy:** `Start` to kopia C#-owego `Training.Workshop.Legacy.CinemaManager` (razem z `LegacyDb`, `LegacyMailer`, `LegacyPaymentGateway`) z podmienioną przestrzenią nazw. Hak zegara to statyczne pole `internal static Func<DateTime> Clock`, a adaptery `Driver` (po jednym na wariant, w przestrzeniach `Training.Workshop.Tests.M7.S13GodClass.Start`/`Step1..4`) sięgają do niego przez `InternalsVisibleTo` (w Javie: ten sam pakiet). W kroku 3 `LegacyDb.Bookings` staje się `internal`, bo C# nie pozwala wystawić wewnętrznego typu `Booking` publicznym polem, a `Booking` ma właściwości (`Status { get; set; }`, `Card { get; private set; }`) zamiast par getter/setter. W kroku 4 `ReportService` powstaje w konstruktorze `CinemaManager`, bo inicjalizator pola nie może czytać innego pola instancji. Test jest w kolekcji `[Collection("Legacy")]` (statyczny stan).

### Co widzimy

`Start/CinemaManager` to kopia legacy - ponad 370 linii, dane w `object?[]` z magicznymi indeksami, cennik, płatności, zwroty, lojalność, powiadomienia, raporty i rozliczenia w jednej klasie. Zanim cokolwiek ruszysz, pokaż mapę: metody, pola `LegacyDb`, efekty (mail, SMS, bramka).

```csharp
LegacyDb.Bookings[id] = [screeningId, email, phone,
    seats, types, web, total, 0, Clock(), null, sum];
...
int points = (int)((double)b[10]! / 10);
```

Ochrona: `S13GoldenMasterTest` puszcza ten sam scenariusz "jednego dnia kina" co golden master legacy (`S13Script`) i porównuje **pełny wektor**: wyniki wywołań, maile, SMS-y, operacje bramki, raport dzienny i rozliczenia. Oczekiwany tekst to kopia `cinema-manager.approved.txt` wpisana w teście jako raw string `Approved`. Każdy wariant ma adapter `Driver` implementujący `ICinemaUnderTest` (dostęp do haka `Clock`), więc test to jedna teoria z 5 przypadkami (`Start` i `Step1..4`).

### Krok 1: wycinek "cennik" - PricingService

**Zmiany:**

1. Z metody `CinemaManager.Book` wydzielamy pętlę liczącą ceny razem z rabatem grupowym i zaokrągleniem do metody `TicketsSum` (Extract Method, ⌥⌘M). Opłatę online wydzielamy do `BookingFee`.
2. Zamiast całego wiersza seansu `s` (`object?[]`) metoda dostaje trzy nazwane wartości: `format`, `start` i `vipFromRow` (Change Signature, ⌘F6). Cennik nie zna więc układu danych z `LegacyDb`.
3. Obie metody przenosimy do nowej klasy `PricingService` (Move, F6), a `CinemaManager` dostaje pole `_pricing`.
4. Arytmetyka na typie `double` zostaje przeniesiona dosłownie, żeby kwoty były identyczne.

**Przed (`CinemaManager.cs`, fragment metody `Book`):**

```csharp
double sum = 0;
for (int i = 0; i < seats.Length; i++)
{
    double p = 0;
    int f = (int)s[1]!;
    if (f == 1)
    {
        p = 25.00;
    }
    else if (f == 2)
    {
        p = 32.00;
    }
    else if (f == 3)
    {
        p = 40.00;
    }
    if (types[i] == "S")
    {
        p = p - p * 0.25;
    }
    else if (types[i] == "E")
    {
        p = p - p * 0.30;
    }
    else if (types[i] == "C")
    {
        p = p - p * 0.40;
    }
    if (((DateTime)s[2]!).Hour < 12)
    {
        p = p - 5;
    }
    if (int.Parse(seats[i].Substring(1)) >= (int)s[5]!)
    {
        p = p + 10;
    }
    if (f == 2 && !ownGlasses)
    {
        p = p + 3;
    }
    sum = sum + p;
}
if (seats.Length >= 10)
{
    sum = sum - sum * 0.10;
}
sum = Math.Floor(sum * 100 + 0.5) / 100.0;
double total = sum;
if (web)
{
    total = total + 2.00 * seats.Length;
}
```

**Po (`PricingService.cs`, nowa klasa):**

```csharp
internal sealed class PricingService
{
    // format: 1 = 2D, 2 = 3D, 3 = IMAX; typ biletu: N, S, E, C

    internal double TicketsSum(int format, DateTime start, int vipFromRow,
        string[] seats, string[] types, bool ownGlasses)
    {
        double sum = 0;
        for (int i = 0; i < seats.Length; i++)
        {
            double p = 0;
            if (format == 1)
            {
                p = 25.00;
            }
            else if (format == 2)
            {
                p = 32.00;
            }
            else if (format == 3)
            {
                p = 40.00;
            }
            if (types[i] == "S")
            {
                p = p - p * 0.25;
            }
            else if (types[i] == "E")
            {
                p = p - p * 0.30;
            }
            else if (types[i] == "C")
            {
                p = p - p * 0.40;
            }
            if (start.Hour < 12)
            {
                p = p - 5;
            }
            if (int.Parse(seats[i].Substring(1)) >= vipFromRow)
            {
                p = p + 10;
            }
            if (format == 2 && !ownGlasses)
            {
                p = p + 3;
            }
            sum = sum + p;
        }
        if (seats.Length >= 10)
        {
            sum = sum - sum * 0.10;
        }
        return Math.Floor(sum * 100 + 0.5) / 100.0;
    }

    internal double BookingFee(bool web, int tickets)
    {
        return web ? 2.00 * tickets : 0;
    }
}
```

**Po (`CinemaManager.cs`, pole i fragment metody `Book`):**

```csharp
private readonly PricingService _pricing = new();

double sum = _pricing.TicketsSum((int)s[1]!, (DateTime)s[2]!, (int)s[5]!,
    seats, types, ownGlasses);
double total = sum + _pricing.BookingFee(web, seats.Length);
```

(sprawdzanie miejsc, zapis rezerwacji i powiadomienie w `Book` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s13` - golden master zielony dla `Start` i `Step1`.
**Co powiedzieć:** cennik ma jednego właściciela i nie zna układu `object?[]`. Arytmetyka `double` przeniesiona dosłownie - naprawa typu pieniędzy to osobna decyzja (scena s14).
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s13 0 1`

### Krok 2: wycinek "powiadomienia" - NotificationService

**Zmiany:**

1. Każde wywołanie `LegacyMailer` wydzielamy z `CinemaManager` do metody nazwanej od zdarzenia: `BookingCreated`, `PaymentDeclined`, `TicketsPaid` (mail i SMS razem), `BookingExpired`, `BookingCancelled` (Extract Method, ⌥⌘M).
2. Metody przenosimy do nowej klasy `NotificationService` (Move, F6). Dostają zwykłe wartości, a nie wiersz `b` z magicznymi indeksami.
3. Formatowanie kwoty z metody `Fmt` przenosimy do `Formats.Amount`, bo potrzebują go teraz dwie klasy. `Fmt` w `CinemaManager` tylko deleguje.
4. W `CinemaManager` powiadomienia są wołane w tych samych miejscach co wcześniej, więc kolejność maili i SMS-ów się nie zmienia.

**Przed (`CinemaManager.cs`, metoda `Pay`):**

```csharp
public string Pay(string bookingId, string? card)
{
    LegacyDb.Bookings.TryGetValue(bookingId, out var b);
    if (b == null)
    {
        return "ERROR: no booking";
    }
    int status = (int)b[7]!;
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
    if (!LegacyPaymentGateway.Charge(card, (double)b[6]!))
    {
        LegacyMailer.Send((string)b[1]!, "Platnosc odrzucona", "Rezerwacja " + bookingId);
        return "ERROR: payment declined";
    }
    b[7] = 1;
    b[9] = card;
    string email = (string)b[1]!;
    int points = (int)((double)b[10]! / 10);
    LegacyDb.Loyalty[email] = LegacyDb.Loyalty.GetValueOrDefault(email, 0) + points;
    LegacyMailer.Send(email, "Bilety " + bookingId, "Oplacono " + Fmt((double)b[6]!)
        + ", punkty: +" + points);
    if (b[2] != null)
    {
        LegacyMailer.Sms((string)b[2]!, "CineLegacy: bilety " + bookingId + " oplacone");
    }
    return "OK";
}
```

**Przed (`CinemaManager.cs`, fragmenty metod `Book`, `Cancel` i `ExpireOld` oraz `Fmt`):**

```csharp
LegacyMailer.Send(email, "Rezerwacja " + id,
    "Film: " + s[0] + ", miejsca: " + string.Join(",", seats)
    + ", do zaplaty: " + Fmt(total));

LegacyMailer.Send((string)b[1]!, "Anulowano " + bookingId, "Zwrot: " + Fmt(refund));

LegacyMailer.Send((string)b[1]!, "Rezerwacja wygasla", e.Key);

private static string Fmt(double value)
{
    return value.ToString("F2", CultureInfo.InvariantCulture);
}
```

**Po (`NotificationService.cs`, nowa klasa):**

```csharp
internal sealed class NotificationService
{
    internal void BookingCreated(string email, string bookingId, string title, string[] seats, double total)
    {
        LegacyMailer.Send(email, "Rezerwacja " + bookingId,
            "Film: " + title + ", miejsca: " + string.Join(",", seats)
            + ", do zaplaty: " + Formats.Amount(total));
    }

    internal void PaymentDeclined(string email, string bookingId)
    {
        LegacyMailer.Send(email, "Platnosc odrzucona", "Rezerwacja " + bookingId);
    }

    internal void TicketsPaid(string email, string? phone, string bookingId, double paid, int points)
    {
        LegacyMailer.Send(email, "Bilety " + bookingId, "Oplacono " + Formats.Amount(paid)
            + ", punkty: +" + points);
        if (phone != null)
        {
            LegacyMailer.Sms(phone, "CineLegacy: bilety " + bookingId + " oplacone");
        }
    }

    internal void BookingExpired(string email, string bookingId)
    {
        LegacyMailer.Send(email, "Rezerwacja wygasla", bookingId);
    }

    internal void BookingCancelled(string email, string bookingId, double refund)
    {
        LegacyMailer.Send(email, "Anulowano " + bookingId, "Zwrot: " + Formats.Amount(refund));
    }
}
```

**Po (`Formats.cs`, nowa klasa):**

```csharp
internal static class Formats
{
    internal static string Amount(double value)
    {
        return value.ToString("F2", CultureInfo.InvariantCulture);
    }
}
```

**Po (`CinemaManager.cs`, pole i metoda `Pay`):**

```csharp
private readonly NotificationService _notifications = new();

public string Pay(string bookingId, string? card)
{
    LegacyDb.Bookings.TryGetValue(bookingId, out var b);
    if (b == null)
    {
        return "ERROR: no booking";
    }
    int status = (int)b[7]!;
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
    if (!LegacyPaymentGateway.Charge(card, (double)b[6]!))
    {
        _notifications.PaymentDeclined((string)b[1]!, bookingId);
        return "ERROR: payment declined";
    }
    b[7] = 1;
    b[9] = card;
    string email = (string)b[1]!;
    int points = (int)((double)b[10]! / 10);
    LegacyDb.Loyalty[email] = LegacyDb.Loyalty.GetValueOrDefault(email, 0) + points;
    _notifications.TicketsPaid(email, (string?)b[2], bookingId, (double)b[6]!, points);
    return "OK";
}
```

**Po (`CinemaManager.cs`, fragmenty metod `Book`, `Cancel` i `ExpireOld` oraz `Fmt`):**

```csharp
_notifications.BookingCreated(email, id, (string)s[0]!, seats, total);

_notifications.BookingCancelled((string)b[1]!, bookingId, refund);

_notifications.BookingExpired((string)b[1]!, e.Key);

private static string Fmt(double value)
{
    return Formats.Amount(value);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** `CinemaManager` decyduje KIEDY powiadomić, a `NotificationService` decyduje, CO i JAK wysłać. Kolejność efektów (mail przed SMS, powiadomienie po zapisie rezerwacji) jest częścią wektora - golden master pilnuje jej co do linii.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s13 1 2`

### Krok 3: wycinek "rezerwacje" - Booking i BookingRepository zamiast object?[]

**Zmiany:**

1. Powstaje klasa `Booking` z nazwanymi właściwościami zamiast jedenastu pozycji w `object?[]`. Status zostaje kodem `int`, a metoda `MarkPaid(card)` ustawia razem status opłacenia i kartę.
2. Powstaje klasa `BookingRepository` z metodami `NextId`, `Save`, `Find` i `All`. Tylko ona sięga do słownika `LegacyDb.Bookings`.
3. Zmieniamy typ wartości w `LegacyDb.Bookings` na `Booking` i widoczność na `internal`, bo klasa `Booking` też jest wewnętrzna. Kompilator wskazuje wtedy każde miejsce z magicznym indeksem.
4. W `CinemaManager` poprawiamy te miejsca jedno po drugim, na przykład `b[7]` na `b.Status`, a `b[10]` na `b.TicketsSum`. Identyfikator i zapis rezerwacji idą przez repozytorium.

**Przed (`LegacyDb.cs`, pole z rezerwacjami):**

```csharp
public static readonly Dictionary<string, object?[]> Bookings = new();
```

**Po (`LegacyDb.cs`, pole z rezerwacjami):**

```csharp
internal static readonly Dictionary<string, Booking> Bookings = new();
```

**Przed (`CinemaManager.cs`, fragment metody `Book` oraz metody `Pay`, `ExpireOld` i `Use`):**

```csharp
string id = "B" + (LegacyDb.Sequence++);
foreach (var seat in seats)
{
    taken.Add(seat);
}
LegacyDb.Bookings[id] = [screeningId, email, phone,
    seats, types, web, total, 0, Clock(), null, sum];

public string Pay(string bookingId, string? card)
{
    LegacyDb.Bookings.TryGetValue(bookingId, out var b);
    if (b == null)
    {
        return "ERROR: no booking";
    }
    int status = (int)b[7]!;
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
    if (!LegacyPaymentGateway.Charge(card, (double)b[6]!))
    {
        _notifications.PaymentDeclined((string)b[1]!, bookingId);
        return "ERROR: payment declined";
    }
    b[7] = 1;
    b[9] = card;
    string email = (string)b[1]!;
    int points = (int)((double)b[10]! / 10);
    LegacyDb.Loyalty[email] = LegacyDb.Loyalty.GetValueOrDefault(email, 0) + points;
    _notifications.TicketsPaid(email, (string?)b[2], bookingId, (double)b[6]!, points);
    return "OK";
}

public void ExpireOld()
{
    DateTime now = Clock();
    foreach (var e in LegacyDb.Bookings)
    {
        var b = e.Value;
        if ((int)b[7]! == 0
            && (long)(now - (DateTime)b[8]!).TotalMinutes >= 15)
        {
            b[7] = 3;
            var s = LegacyDb.Screenings[(string)b[0]!];
            var taken = (HashSet<string>)s[6]!;
            foreach (var seat in (string[])b[3]!)
            {
                taken.Remove(seat);
            }
            _notifications.BookingExpired((string)b[1]!, e.Key);
        }
    }
}

public string Use(string bookingId)
{
    LegacyDb.Bookings.TryGetValue(bookingId, out var b);
    if (b == null)
    {
        return "ERROR: no booking";
    }
    if ((int)b[7]! != 1)
    {
        return "ERROR: not paid";
    }
    b[7] = 2;
    return "OK";
}
```

**Po (`Booking.cs`, nowa klasa):**

```csharp
internal sealed class Booking
{
    // status: 0 = NEW, 1 = PAID, 2 = USED, 3 = EXPIRED, 4 = CANCELLED

    internal Booking(string id, string screeningId, string email, string? phone, string[] seats, string[] types,
        bool web, double total, DateTime createdAt, double ticketsSum)
    {
        Id = id;
        ScreeningId = screeningId;
        Email = email;
        Phone = phone;
        Seats = seats;
        Types = types;
        Web = web;
        Total = total;
        CreatedAt = createdAt;
        TicketsSum = ticketsSum;
    }

    internal string Id { get; }

    internal string ScreeningId { get; }

    internal string Email { get; }

    internal string? Phone { get; }

    internal string[] Seats { get; }

    internal string[] Types { get; }

    internal bool Web { get; }

    internal double Total { get; }

    internal DateTime CreatedAt { get; }

    internal double TicketsSum { get; }

    internal int Status { get; set; }

    internal string? Card { get; private set; }

    internal void MarkPaid(string? card)
    {
        Status = 1;
        Card = card;
    }
}
```

**Po (`BookingRepository.cs`, nowa klasa):**

```csharp
internal sealed class BookingRepository
{
    internal string NextId()
    {
        return "B" + (LegacyDb.Sequence++);
    }

    internal void Save(Booking booking)
    {
        LegacyDb.Bookings[booking.Id] = booking;
    }

    /// <summary>Zwraca null, gdy rezerwacji nie ma - jak LegacyDb.Bookings.TryGetValue(); inny kontrakt to osobna zmiana.</summary>
    internal Booking? Find(string id)
    {
        return LegacyDb.Bookings.GetValueOrDefault(id);
    }

    internal IReadOnlyCollection<Booking> All()
    {
        return LegacyDb.Bookings.Values;
    }
}
```

**Po (`CinemaManager.cs`, pole, fragment metody `Book` oraz metody `Pay`, `ExpireOld` i `Use`):**

```csharp
private readonly BookingRepository _bookings = new();

string id = _bookings.NextId();
foreach (var seat in seats)
{
    taken.Add(seat);
}
_bookings.Save(new Booking(id, screeningId, email, phone, seats, types, web,
    total, Clock(), sum));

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
    DateTime now = Clock();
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

public string Use(string bookingId)
{
    var b = _bookings.Find(bookingId);
    if (b == null)
    {
        return "ERROR: no booking";
    }
    if (b.Status != 1)
    {
        return "ERROR: not paid";
    }
    b.Status = 2;
    return "OK";
}
```

(metody `Cancel`, `DailyReport` i `Settlement` zmieniają się tak samo: indeksy zastępują nazwy z `Booking`)

**Uruchom:** test zielony.
**Co powiedzieć:** kompilator prowadzi tę migrację - każdy magiczny indeks staje się błędem do naprawy. Magazyn zostaje globalny (`LegacyDb`), więc współdzielenie stanu między instancjami się nie zmienia. Przeniesienie słownika do instancji repozytorium zmieniłoby semantykę - to osobny krok. Kolejność iteracji rezerwacji nadal opiera się, jak w legacy, na kolejności wstawiania do `Dictionary` bez usuwania.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s13 2 3`

### Krok 4: wycinek "raporty" - ReportService

**Zmiany:**

1. Metody `DailyReport` i `Settlement` przenosimy z `CinemaManager` do nowej klasy `ReportService` (Move, F6). Kod przenosimy dosłownie, tylko kwoty formatuje teraz wprost `Formats.Amount`.
2. `ReportService` dostaje `BookingRepository` w konstruktorze i czyta rezerwacje wyłącznie przez nie. `CinemaManager` tworzy go w swoim konstruktorze, bo inicjalizator pola nie może czytać innego pola instancji.
3. W `CinemaManager` zostają metody `DailyReport` i `Settlement` o tych samych sygnaturach, które tylko delegują. Klienci starego API niczego nie zauważą.

**Przed (`CinemaManager.cs`, metody raportów):**

```csharp
public string DailyReport(DateOnly day)
{
    var sb = new StringBuilder();
    sb.Append("RAPORT DZIENNY ").Append(day.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture)).Append('\n');
    var byTitle = new SortedDictionary<string, double[]>(StringComparer.Ordinal);
    double fees = 0;
    int tickets = 0;
    foreach (var b in _bookings.All())
    {
        int status = b.Status;
        if (status != 1 && status != 2)
        {
            continue;
        }
        var s = LegacyDb.Screenings[b.ScreeningId];
        if (DateOnly.FromDateTime((DateTime)s[2]!) != day)
        {
            continue;
        }
        if (!byTitle.TryGetValue((string)s[0]!, out var row))
        {
            row = new double[2];
            byTitle[(string)s[0]!] = row;
        }
        row[0] = row[0] + b.Seats.Length;
        row[1] = row[1] + b.TicketsSum;
        fees = fees + (b.Total - b.TicketsSum);
        tickets = tickets + b.Seats.Length;
    }
    double revenue = 0;
    foreach (var e in byTitle)
    {
        sb.Append(e.Key).Append(": ").Append((int)e.Value[0])
            .Append(" bil., ").Append(Fmt(e.Value[1])).Append('\n');
        revenue = revenue + e.Value[1];
    }
    sb.Append("Biletow: ").Append(tickets).Append('\n');
    sb.Append("Przychod z biletow: ").Append(Fmt(revenue)).Append('\n');
    sb.Append("Oplaty rezerwacyjne: ").Append(Fmt(fees)).Append('\n');
    sb.Append("Netto (bez VAT 8%): ").Append(Fmt(revenue / 1.08)).Append('\n');
    return sb.ToString();
}

public string Settlement(string title, int week)
{
    double revenue = 0;
    foreach (var b in _bookings.All())
    {
        int status = b.Status;
        var s = LegacyDb.Screenings[b.ScreeningId];
        if ((status == 1 || status == 2) && s[0]!.Equals(title))
        {
            revenue = revenue + b.TicketsSum;
        }
    }
    double share;
    if (week == 1)
    {
        share = revenue * 0.50;
    }
    else if (week == 2)
    {
        share = revenue * 0.40;
    }
    else
    {
        share = revenue * 0.35;
    }
    if (share < 500.00)
    {
        share = 500.00;
    }
    return "ROZLICZENIE " + title + " tydzien " + week + ": przychod "
        + Fmt(revenue) + ", dla dystrybutora " + Fmt(share);
}
```

**Po (`ReportService.cs`, nowa klasa):**

```csharp
internal sealed class ReportService
{
    private readonly BookingRepository _bookings;

    internal ReportService(BookingRepository bookings)
    {
        ArgumentNullException.ThrowIfNull(bookings);
        _bookings = bookings;
    }

    internal string DailyReport(DateOnly day)
    {
        var sb = new StringBuilder();
        sb.Append("RAPORT DZIENNY ").Append(day.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture)).Append('\n');
        var byTitle = new SortedDictionary<string, double[]>(StringComparer.Ordinal);
        double fees = 0;
        int tickets = 0;
        foreach (var b in _bookings.All())
        {
            int status = b.Status;
            if (status != 1 && status != 2)
            {
                continue;
            }
            var s = LegacyDb.Screenings[b.ScreeningId];
            if (DateOnly.FromDateTime((DateTime)s[2]!) != day)
            {
                continue;
            }
            if (!byTitle.TryGetValue((string)s[0]!, out var row))
            {
                row = new double[2];
                byTitle[(string)s[0]!] = row;
            }
            row[0] = row[0] + b.Seats.Length;
            row[1] = row[1] + b.TicketsSum;
            fees = fees + (b.Total - b.TicketsSum);
            tickets = tickets + b.Seats.Length;
        }
        double revenue = 0;
        foreach (var e in byTitle)
        {
            sb.Append(e.Key).Append(": ").Append((int)e.Value[0])
                .Append(" bil., ").Append(Formats.Amount(e.Value[1])).Append('\n');
            revenue = revenue + e.Value[1];
        }
        sb.Append("Biletow: ").Append(tickets).Append('\n');
        sb.Append("Przychod z biletow: ").Append(Formats.Amount(revenue)).Append('\n');
        sb.Append("Oplaty rezerwacyjne: ").Append(Formats.Amount(fees)).Append('\n');
        sb.Append("Netto (bez VAT 8%): ").Append(Formats.Amount(revenue / 1.08)).Append('\n');
        return sb.ToString();
    }

    internal string Settlement(string title, int week)
    {
        double revenue = 0;
        foreach (var b in _bookings.All())
        {
            int status = b.Status;
            var s = LegacyDb.Screenings[b.ScreeningId];
            if ((status == 1 || status == 2) && s[0]!.Equals(title))
            {
                revenue = revenue + b.TicketsSum;
            }
        }
        double share;
        if (week == 1)
        {
            share = revenue * 0.50;
        }
        else if (week == 2)
        {
            share = revenue * 0.40;
        }
        else
        {
            share = revenue * 0.35;
        }
        if (share < 500.00)
        {
            share = 500.00;
        }
        return "ROZLICZENIE " + title + " tydzien " + week + ": przychod "
            + Formats.Amount(revenue) + ", dla dystrybutora " + Formats.Amount(share);
    }
}
```

**Po (`CinemaManager.cs`, pole, konstruktor i metody delegujące):**

```csharp
private readonly ReportService _reports;

public CinemaManager()
{
    _reports = new ReportService(_bookings);
}

public string DailyReport(DateOnly day)
{
    return _reports.DailyReport(day);
}

public string Settlement(string title, int week)
{
    return _reports.Settlement(title, week);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** raporty czytają rezerwacje przez repozytorium, więc zmiana magazynu nie dotknie raportów. Kampanię kontynuujemy (zwroty, lojalność, repertuar), dopóki przynosi wartość dla planowanych zmian - nie przepisujemy wszystkiego.
**Snapshot:** `Step4/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s13 3 4`

### Rozwiązanie i uzasadnienie

`Step4`: `CinemaManager` jest fasadą o niezmienionym publicznym API, cztery wydzielone klasy mają po jednym powodzie zmiany, a dane rezerwacji mają nazwany typ i jednego właściciela dostępu. Cztery kroki to cztery commity, a po każdym wektor zachowania jest identyczny.

### Pułapki

- "Przepiszmy to od nowa" zamiast pionowych wycinków - brak punktu, w którym system jest zielony.
- Zmiana kolejności efektów przy wydzielaniu (np. SMS przed mailem, mail przed zapisem rezerwacji) - golden master pokazuje różnicę w jednej linii.
- Poprawianie błędów "przy okazji" (np. `double` na `decimal`) w kroku strukturalnym.
- Przeniesienie stanu do instancji usługi: zmiana współdzielenia i czasu życia.
- Transakcje: przykład nie zapewnia atomowości - wyjątek w `NotificationService` po zapisie rezerwacji zostawia rezerwację bez maila. To było tak samo przed zmianą, ale po wydzieleniu łatwiej to przeoczyć. Atomowość (transakcja, outbox, kompensacja) to osobna decyzja.

### Pytanie do sali

Który wycinek zrobilibyście jako następny, jeśli za tydzień dochodzi nowa zasada zwrotów?

## Scena s14. Refaktoryzacja a zmiana kontraktu - zwrot na BigDecimal

**Temat ze slajdów:** 2.1. Refaktoryzacja a inne rodzaje zmian
**Namespace:** `Training.Workshop.M7.S14ContractChange` · **Test:** `scripts/warsztat.sh --lang cs test m7/s14` (`S14ContractTest`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `RefundCalculator.Refund` liczy zwrot na `double`, a kontraktem jest też format z dwoma miejscami po przecinku. Robimy jedną czystą refaktoryzację, potem pokazujemy naiwne przejście na `decimal` (w C# odpowiednik `BigDecimal` z tytułu sceny), które zmienia dwie rzeczy naraz, i na koniec zostawiamy tylko uzgodnioną zmianę.

**Zasada:** Refaktoryzacja zachowuje obserwowalne zachowanie w przyjętej granicy, a kryterium brzmi: klient nie dostrzega żadnej nieuzgodnionej różnicy. Zmiana typu, zaokrąglenia, formatu czy wyjątku to zmiana kontraktu, którą robimy i zatwierdzamy osobno od ruchów strukturalnych, a nie "przy okazji".

**Efekt:** Zachowanie świadomie się zmienia w jednym punkcie: 64.35 anulowane 2 godziny przed seansem daje 29.18 zamiast 29.17, zatwierdzone w osobnym commicie. Format "0.00" zostaje, a naiwny krok 2 nie powinien trafić do repozytorium.

**Różnica względem Javy:** `BigDecimal` to `decimal`. Pułapka formatu jest ta sama, ale mechanizm jest C#-owy: `decimal` niesie własną skalę, a `Math.Round` **nie dopisuje zer**, więc `Math.Max(..., 0m)` drukuje się jako `0`. Dlatego w kroku 3 poza przestawieniem zaokrąglenia za `Max()` format "0.00" przywraca jawne `ToString("F2")`. `(decimal)double` zastępuje `BigDecimal.valueOf(double)` (dla danych testu wynik identyczny), a komunikaty z `assertEquals(..., message)` są komentarzami nad `Assert.Equal`.

### Co widzimy

`RefundCalculator.Refund` liczy zwrot na `double` - dokładnie jak w legacy: 100%, 50% albo 0%, minus 3.00, nie poniżej zera, zaokrąglenie `Math.Floor(x * 100 + 0.5) / 100.0` (odpowiednik javowego `Math.round`, bo domyślne `Math.Round` w .NET zaokrągla bankiersko), format `"F2"`. Kontraktem jest także **format**: zawsze dwa miejsca po przecinku.

```csharp
refund = refund - 3.00;
if (refund < 0)
{
    refund = 0;
}
refund = Math.Floor(refund * 100 + 0.5) / 100.0;
return refund.ToString("F2", CultureInfo.InvariantCulture);
```

### Krok 1: czysta refaktoryzacja

**Zmiany:**

1. Z łańcucha `if/else` wyboru udziału wydziel metodę `Share(minutesBeforeStart)` (wyodrębnienie metody) zwracającą `double`: 0, 1.0 albo 0.5.
2. W `Refund` zapisz potrącenie jednym wyrażeniem `ticketsPaid * Share(minutesBeforeStart) - 3.00`; próg zera, zaokrąglenie i format zostają bez zmian.

**Przed:**

```csharp
double refund;
if (minutesBeforeStart <= 0)
{
    refund = 0;
}
else if (minutesBeforeStart >= 24 * 60)
{
    refund = ticketsPaid;
}
else
{
    refund = ticketsPaid * 0.5;
}
refund = refund - 3.00;
```

**Po:**

```csharp
public string Refund(double ticketsPaid, long minutesBeforeStart)
{
    double refund = ticketsPaid * Share(minutesBeforeStart) - 3.00;
    if (refund < 0)
    {
        refund = 0;
    }
    refund = Math.Floor(refund * 100 + 0.5) / 100.0;
    return refund.ToString("F2", CultureInfo.InvariantCulture);
}

private static double Share(long minutesBeforeStart)
{
    if (minutesBeforeStart <= 0)
    {
        return 0;
    }
    if (minutesBeforeStart >= 24 * 60)
    {
        return 1.0;
    }
    return 0.5;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s14` - wszystko zielone, łącznie z przypadkami brzegowymi (29.17 i 0.00 w `RefactoringStepKeepsHistoricalRoundingAndFormat`).
**Co powiedzieć:** `x * 1.0 == x` w `double` - arytmetyka jest identyczna co do bitu. To jest refaktoryzacja.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s14 0 1`

### Krok 2: "przy okazji" double na decimal

**Zmiany:**

1. Pokaż naiwny ruch: zmień typ zwracany `Share` na `decimal` (`0m`, `1m`, `0.5m`) i dodaj stałą `Fee = 3.00m`.
2. W `Refund` policz wszystko jednym wyrażeniem: `Math.Max(Math.Round((decimal)ticketsPaid * Share(minutesBeforeStart) - Fee, 2, MidpointRounding.AwayFromZero), 0m)`.
3. Zwróć `refund.ToString(CultureInfo.InvariantCulture)` - bez jawnego formatu.

**Przed:**

```csharp
double refund = ticketsPaid * Share(minutesBeforeStart) - 3.00;
if (refund < 0)
{
    refund = 0;
}
refund = Math.Floor(refund * 100 + 0.5) / 100.0;
return refund.ToString("F2", CultureInfo.InvariantCulture);
```

**Po:**

```csharp
var refund = Math.Max(
    Math.Round((decimal)ticketsPaid * Share(minutesBeforeStart) - Fee, 2, MidpointRounding.AwayFromZero),
    0m);
return refund.ToString(CultureInfo.InvariantCulture);
```

**Uruchom:** test zwykłych zwrotów zielony (`OrdinaryRefundsNeverChange`), ale `ByTheWayStepChangedTwoThingsAtOnce` dokumentuje dwie zmiany: 64.35 zapłacone, anulowanie 2 h przed seansem daje 29.18 zamiast 29.17, a zwrot po starcie to "0" zamiast "0.00".
**Co powiedzieć:** krok wyglądał na porządki, a zmienił dwa elementy kontraktu. Pierwszy (grosz) można uzasadnić regułą domeny, drugi (format) to czysta regresja - paragon i mail pokażą "Zwrot: 0".
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s14 1 2`

### Krok 3: świadoma decyzja

**Zmiany:**

1. Przestaw kolejność operacji: `Math.Max(..., 0m)` do środka, a `Math.Round(..., 2, MidpointRounding.AwayFromZero)` na zewnątrz - zaokrąglamy po obcięciu do zera.
2. Przywróć jawny format wyniku: `refund.ToString("F2", CultureInfo.InvariantCulture)` - "0.00" wraca.
3. Różnicę groszową zatwierdź jako zmianę kontraktu: komentarz XML z decyzją, nowe oczekiwanie w teście, osobny commit.

**Przed:**

```csharp
var refund = Math.Max(
    Math.Round((decimal)ticketsPaid * Share(minutesBeforeStart) - Fee, 2, MidpointRounding.AwayFromZero),
    0m);
return refund.ToString(CultureInfo.InvariantCulture);
```

**Po:**

```csharp
var refund = Math.Round(
    Math.Max((decimal)ticketsPaid * Share(minutesBeforeStart) - Fee, 0m),
    2, MidpointRounding.AwayFromZero);
return refund.ToString("F2", CultureInfo.InvariantCulture);
```

**Uruchom:** test zielony: `DeliberateStepChangesOnlyTheApprovedRounding`.
**Co powiedzieć:** kryterium refaktoryzacji to "klient nie dostrzega żadnej **nieuzgodnionej** różnicy". Różnicę w groszach uzgodniliśmy, różnicy w formacie nie. W C# samo przestawienie `Max` nie wystarczy: `Math.Round(0m, 2)` to dalej `0`, bo zaokrąglenie nie podnosi skali - format trzeba napisać jawnie.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s14 2 3`

### Rozwiązanie i uzasadnienie

`Step3/RefundCalculator`: `decimal` i `AwayFromZero` (HALF_UP) zgodnie z regułą domeny, format bez zmian. Historia commitów: refaktoryzacja (krok 1), zmiana typu i reguły zaokrąglenia jako jawna zmiana kontraktu (krok 3). Krok 2 nie powinien trafić do repozytorium.

### Pułapki

- Test tylko na "okrągłych" kwotach - `double` i `decimal` dają ten sam wynik i zmiana przechodzi niezauważona.
- Liczenie dalej na `double` i konwersja na `decimal` dopiero na końcu (albo `Math.Round` na `double`) - binarne rozwinięcie (64.349999...) daje inny wynik zaokrąglenia. Na `decimal` przechodzimy na wejściu.
- `decimal` porównuje wartości (`0m == 0.00m` to `true`), ale `ToString()` drukuje skalę ("0" i "0.00"). Test porównujący liczby nie zobaczy zmiany formatu - test porównujący tekst tak.
- `Math.Round(x, 2)` bez trybu zaokrągla bankiersko (`ToEven`) - inny wynik niż HALF_UP np. dla 0.125 (0.12 zamiast 0.13), więc tryb podajemy zawsze jawnie.
- Zmiana typu wyjątku, kolejności efektów albo formatu "bo i tak ruszamy ten kod".

### Pytanie do sali

Kto zatwierdza zmianę kontraktu o 1 grosz: programista, księgowość czy klient API?

## Scena s15. Wektor obserwowalnego zachowania - płatność za bilety

**Temat ze slajdów:** 2.1. Zachowanie widoczne z zewnątrz to więcej niż wynik metody
**Namespace:** `Training.Workshop.M7.S15BehaviourVector` · **Test:** `scripts/warsztat.sh --lang cs test m7/s15` (`S15BehaviourVectorTest`, `S15ResultOnlyTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Po "porządkach" kolegi `TicketCheckout.Pay` wysyła mail z potwierdzeniem także klientowi z odrzuconą kartą, a test sprawdzający tylko wynik tego nie widzi. Wprowadzamy seam dla maili, naprawiamy regresję i dodajemy seam dla płatności, żeby test widział pełny wektor.

**Zasada:** Wektor obserwowalnego zachowania to wszystko, co klient może zauważyć: wynik, wyjątki (typ, komunikat, moment), stan po sukcesie i po błędzie, wywołania współpracowników z ich kolejnością, czas i granice. Test sprawdzający jeden wymiar przepuści regresję w pozostałych, dlatego granica kontraktu ma być świadomą decyzją, a nie skutkiem słabego testu.

**Efekt:** Test widzi wynik, wyjątek, maile i obciążenia karty w jednym dzienniku oraz status rezerwacji. Zachowanie świadomie się zmienia w kroku 2: przy odrzuconej karcie znika błędny mail o opłaceniu - to naprawa błędu, a nie refaktoryzacja, choć wynik metody pozostaje ten sam.

**Różnica względem Javy:** `Mailer` i `PaymentGateway` to delegaty, więc domyślny konstruktor przekazuje grupy metod `CinemaMailer.Send` i `CardTerminal.Charge`, a test - lambdy albo `list.Add`. `Objects.requireNonNull(card, "card")` to `ArgumentNullException.ThrowIfNull(card)`, więc wektor pokazuje `wyjatek=ArgumentNullException: card` (nazwa parametru z `ParamName`). Statusy są w PascalCase: `status=New`, `status=Paid`.

### Co widzimy

`TicketCheckout.Pay` to kod **po** "porządkach" kolegi (Consolidate Duplicate Conditional Fragments): mail potwierdzający wysunięto za `if`, więc dostaje go także klient z odrzuconą kartą. Mailer i terminal są statyczne - z testu widać tylko wynik. `S15ResultOnlyTest` jest zielony dla każdego wariantu. Regresja przeszła.

```csharp
var charged = CardTerminal.Charge(card, booking.Amount);
if (charged)
{
    booking.MarkPaid();
}
else
{
    CinemaMailer.Send(booking.Email, "Platnosc odrzucona " + booking.Id);
}
CinemaMailer.Send(booking.Email, "Bilety " + booking.Id + " oplacone: " + booking.Amount);
return charged ? "OK" : "DECLINED";
```

Pokaż tabelę ze slajdu 2.1: wynik, wyjątki, stan, współpracownicy, czas, granice. Które z nich ten test widzi?

### Krok 1: seam dla maili - regresja staje się widoczna

**Zmiany:**

1. Nowy plik `Mailer.cs` z delegatem `public delegate void Mailer(string to, string text);`.
2. W `TicketCheckout` dodaj pole `private readonly Mailer _mailer;` i konstruktor z parametrem `Mailer mailer` (Parameterize Constructor).
3. Dodaj konstruktor bezargumentowy delegujący: `: this(CinemaMailer.Send)`.
4. Oba statyczne wywołania `CinemaMailer.Send(...)` zamień na `_mailer(...)`. Logika bez zmian.

**Po (`Mailer.cs`, nowy plik):**

```csharp
/// <summary>Seam dla efektu ubocznego "wysłany mail" - w teście lambda zapisująca do dziennika.</summary>
public delegate void Mailer(string to, string text);
```

**Przed (`TicketCheckout.cs`):**

```csharp
public sealed class TicketCheckout
{
    public string Pay(Booking booking, string? card)
    {
        ...
        else
        {
            CinemaMailer.Send(booking.Email, "Platnosc odrzucona " + booking.Id);
        }
        CinemaMailer.Send(booking.Email, "Bilety " + booking.Id + " oplacone: " + booking.Amount);
```

**Po (`TicketCheckout.cs`):**

```csharp
public sealed class TicketCheckout
{
    private readonly Mailer _mailer;

    public TicketCheckout()
        : this(CinemaMailer.Send)
    {
    }

    public TicketCheckout(Mailer mailer)
    {
        ArgumentNullException.ThrowIfNull(mailer);
        _mailer = mailer;
    }

    public string Pay(Booking booking, string? card)
    {
        ArgumentNullException.ThrowIfNull(card);
        if (booking.Status != BookingStatus.New)
        {
            return "ERROR: status " + booking.Status;
        }
        var charged = CardTerminal.Charge(card, booking.Amount);
        if (charged)
        {
            booking.MarkPaid();
        }
        else
        {
            _mailer(booking.Email, "Platnosc odrzucona " + booking.Id);
        }
        _mailer(booking.Email, "Bilety " + booking.Id + " oplacone: " + booking.Amount);
        return charged ? "OK" : "DECLINED";
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m7/s15` - zielony. `Step1SeesTheRegressionThatResultOnlyTestMissed` dokumentuje, że po odrzuceniu karty idą dwa maile: "Platnosc odrzucona B1" i "Bilety B1 oplacone: 114.00".
**Co powiedzieć:** kod się nie zmienił, zmieniło się to, co widzimy. Test z samym wynikiem nie mógł tego wykryć.
**Snapshot:** `Step1/`  ·  **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s15 0 1`

### Krok 2: naprawa regresji pod ochroną testu

**Zmiany:**

1. Przenieś wysyłkę maila potwierdzającego do gałęzi sukcesu, zaraz po `booking.MarkPaid();`.
2. Zamień `return charged ? "OK" : "DECLINED";` na dwa osobne `return`: `"OK"` w gałęzi sukcesu, `"DECLINED"` na końcu metody.
3. Zmienna `charged` znika: wynik `CardTerminal.Charge(...)` trafia wprost do warunku `if`, a gałąź `else` przestaje być potrzebna.

**Przed:**

```csharp
var charged = CardTerminal.Charge(card, booking.Amount);
if (charged)
{
    booking.MarkPaid();
}
else
{
    _mailer(booking.Email, "Platnosc odrzucona " + booking.Id);
}
_mailer(booking.Email, "Bilety " + booking.Id + " oplacone: " + booking.Amount);
return charged ? "OK" : "DECLINED";
```

**Po:**

```csharp
if (CardTerminal.Charge(card, booking.Amount))
{
    booking.MarkPaid();
    _mailer(booking.Email, "Bilety " + booking.Id + " oplacone: " + booking.Amount);
    return "OK";
}
_mailer(booking.Email, "Platnosc odrzucona " + booking.Id);
return "DECLINED";
```

**Uruchom:** test zielony: `FromStep2MailsAreCorrect`.
**Co powiedzieć:** to naprawa błędu, nie refaktoryzacja - przywracamy kontrakt sprzed "porządków". Wynik metody się nie zmienia, zmienia się efekt uboczny.
**Snapshot:** `Step2/`  ·  **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s15 1 2`

### Krok 3: seam dla płatności i pełny wektor

**Zmiany:**

1. Nowy plik `PaymentGateway.cs` z delegatem `public delegate bool PaymentGateway(string card, Money amount);`.
2. Dodaj pole `private readonly PaymentGateway _gateway;` i drugi parametr konstruktora `PaymentGateway gateway`; w konstruktorze bezargumentowym przekaż `CardTerminal.Charge`.
3. W `Pay` zamień `CardTerminal.Charge(card, booking.Amount)` na `_gateway(card, booking.Amount)`.
4. W teście oba fałszywe obiekty zapisują do **jednego** dziennika zdarzeń.

**Po (`PaymentGateway.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

/// <summary>Seam dla efektu ubocznego "obciążenie karty".</summary>
public delegate bool PaymentGateway(string card, Money amount);
```

**Przed (`TicketCheckout.cs`):**

```csharp
private readonly Mailer _mailer;

public TicketCheckout()
    : this(CinemaMailer.Send)
{
}

public TicketCheckout(Mailer mailer)
{
    ArgumentNullException.ThrowIfNull(mailer);
    _mailer = mailer;
}
...
if (CardTerminal.Charge(card, booking.Amount))
{
    booking.MarkPaid();
```

**Po (`TicketCheckout.cs`):**

```csharp
private readonly Mailer _mailer;
private readonly PaymentGateway _gateway;

public TicketCheckout()
    : this(CinemaMailer.Send, CardTerminal.Charge)
{
}

public TicketCheckout(Mailer mailer, PaymentGateway gateway)
{
    ArgumentNullException.ThrowIfNull(mailer);
    ArgumentNullException.ThrowIfNull(gateway);
    _mailer = mailer;
    _gateway = gateway;
}
...
if (_gateway(card, booking.Amount))
{
    booking.MarkPaid();
```

**Uruchom:** test zielony: `Step3ObservesTheFullVector` sprawdza wynik albo wyjątek (typ i komunikat), obciążenia i maile w jednej kolejności oraz status rezerwacji po operacji.
**Co powiedzieć:** jeden dziennik dla wszystkich współpracowników pokazuje kolejność: najpierw obciążenie, potem mail. Stan po błędzie (`New` po odrzuceniu) i brak efektów przy wyjątku (`wyjatek=ArgumentNullException: card; zdarzenia=[]; status=New`) też są częścią kontraktu.
**Snapshot:** `Step3/`  ·  **Różnica:** `scripts/warsztat.sh --lang cs diff m7/s15 2 3`

### Rozwiązanie i uzasadnienie

`Step3/TicketCheckout` z dwoma seamami i test, który obserwuje pięć wymiarów wektora: wynik, wyjątek, efekty, kolejność efektów i stan. Granica kontraktu jest świadomą decyzją, a nie skutkiem zbyt słabego testu.

### Pułapki

- Test "zielony, bo nic nie sprawdza" - pokrycie linii 100%, a efekty uboczne niewidoczne.
- Osobne listy dla maili i obciążeń - kolejność między współpracownikami ginie.
- Sprawdzanie komunikatu wyjątku bez sprawdzenia, że nie było efektów przed wyjątkiem.
- Logi: jeśli ktoś je parsuje (alerty, audyt), też należą do wektora - wtedy potrzebny kolejny seam (np. `ILogger` podstawiany w teście).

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

Po s05 i po s09 zrób przerwę na pytania. Sceny s03, s05, s09, s11 i s12 dobrze nadają się na samodzielną pracę uczestników, jeśli brakuje czasu na pokaz (treść zadań: katalog `zadania`, plik modułu 7). W s10 zostaw 2-3 minuty na `S10BinaryCompatibilityTest` - to jedyne miejsce w module, gdzie zgodność binarną widać w działaniu, a nie tylko w opowieści.

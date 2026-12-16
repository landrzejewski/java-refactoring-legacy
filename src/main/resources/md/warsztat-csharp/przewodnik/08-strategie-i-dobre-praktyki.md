# Moduł 8. Strategie i dobre praktyki - warsztat CineLegacy (C#): przewodnik prowadzącego

Trzynaście małych scen pokazuje strategie z modułu 8 na kodzie kina CineLegacy: przyrostową wymianę implementacji (Branch by Abstraction, Strangler Fig, shadow), Boy Scout Rule, serię zmian gotowych do przeglądu, ADR i dokumentację żywą, bramki kompilatora i jakości, codemod na drzewie składni, wdrożenie etapowe oraz migrację danych expand and contract. Każda scena to katalog (namespace) `Start` (stan wyjściowy) i kompletne snapshoty `StepN` po każdym ruchu; test sceny uruchamiasz po każdym kroku.

Kod portu C# leży w `csharp/src/Training.Workshop/M8/SNN.../{Start,Step1,...}`, testy (xUnit) w `csharp/tests/Training.Workshop.Tests/M8/SNN.../`. Kwoty to `Money` (`decimal`, skala 2, zaokrąglenie `AwayFromZero`), `Optional<T>` to typ dopuszczający null (`Booking?`), a `sealed interface` z rekordami to interfejs z rekordami i `switch` z gałęzią `default` (C# nie sprawdza wyczerpania dla hierarchii interfejsów). Największe adaptacje dotyczą scen narzędziowych: bramka kompilatora (s08) kompiluje kod sceny w pamięci przez Roslyn, codemod (s09) korzysta z drzewa składni i modelu semantycznego Roslyn (`CSharpSyntaxRewriter`, `SemanticModel`), a bramka jakości (s10) kompiluje próbki w pamięci i sama uruchamia ich testy. Tam, gdzie scena odbiega od Javy, akapit **Różnica względem Javy** mówi, co i dlaczego wygląda inaczej.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh --lang cs list m8              # sceny i kroki modułu 8
scripts/warsztat.sh --lang cs test m8/s01          # testy jednej sceny
scripts/warsztat.sh --lang cs test m8              # wszystkie sceny modułu (237 testów)
scripts/warsztat.sh --lang cs diff m8/s03 1 2      # co zmienia krok 2 względem kroku 1 (0 = Start)
scripts/warsztat.sh --lang cs diff m8/s03 1 2 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh --lang cs jump m8/s03 2        # Start = Step2, gdy trzeba przeskoczyć krok
scripts/warsztat.sh --lang cs next m8/s03          # następny krok do Start + podsumowanie zmian
scripts/warsztat.sh next                           # kolejny krok tej samej sceny (język i scena zapamiętane)
scripts/warsztat.sh prev                           # krok wstecz
scripts/warsztat.sh status                         # który krok jest teraz w Start
scripts/warsztat.sh --lang cs reset m8/s03         # przywraca Start z repozytorium
```

- Zasada: **jeden krok - jeden test - jedno zdanie komentarza**. Zanim ruszysz kod, powiedz, jaki dowód da test po kroku.
- **Krok po kroku bez numerów:** `scripts/warsztat.sh --lang cs next m8/sNN` wstawia do `Start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `Start`. Skrypt pamięta język i ostatnią scenę, więc potem wystarczy samo `next`. Ręczne zmiany w `Start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- W tym module część testów to nie tylko równoważność (`SNNEquivalenceTest`), ale też dowody strategii (`SNNSolutionTest`): raport rozbieżności, dziennik efektów ubocznych, wynik bramki, lista naruszeń ADR. Testy, które **dokumentują stan startowy** (np. "start wysyła dwa maile", "start narusza ADR"), zmienią kolor na czerwony, gdy wykonasz kroki na katalogu `Start` - to znak, że start jest już naprawiony. Po pokazie: `scripts/warsztat.sh --lang cs reset m8/sNN`.
- Sceny s07, s08, s10, s12 i s13 czytają pliki źródłowe sceny. Ścieżki wyznacza pomocnik testów `SourceFiles` (szuka `RefactoringLegacy.slnx` w górę od katalogu wyjściowego testów), więc testy działają niezależnie od katalogu, z którego je uruchamiasz - z `warsztat.sh`, z `dotnet test` i z Rider.
- Sceny s08 i s10 celowo zawierają kod z ostrzeżeniami kompilatora (`Start`/`Step1..2` w s08 i `Sample/Dirty` w s10) - to materiał dla bramek, nie niedoróbka. Build projektu ma `TreatWarningsAsErrors`, więc w s08 plik `M8/S08CompilerGate/.editorconfig` wyłącza te cztery identyfikatory ostrzeżeń tylko dla wariantów sceny, a próbki s10 są wyłączone z kompilacji projektu (`<Compile Remove>` w obu plikach `.csproj`) - bramki kompilują je same, w pamięci.
- Skróty w Rider (keymap macOS w stylu IntelliJ): ⇧F6 Rename, ⌥⌘M Extract Method, ⌥⌘V Introduce Variable, F6 Move, ⌘F6 Change Signature, ⌘⌦ Safe Delete, ⌥⌘T Surround With, ⌘N Generate (m.in. Delegating Members), ⌥⏎ akcje kontekstowe, ⌃T Refactor This (menu wszystkich refaktoryzacji dostępnych w miejscu kursora). Rider nie ma odpowiednika Type Migration z IntelliJ - zmianę typu (np. `double` na `Money`) robimy ręcznie, a listę miejsc do poprawy daje build.

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Namespace | Czas |
| --- | --- | --- | --- | --- |
| s01 | 8.1. Gałąź w kodzie (Branch by Abstraction) | 4 | `M8.S01BranchByAbstraction` | ~15 min |
| s02 | 8.1. Figowiec dusiciel (Strangler Fig) | 4 | `M8.S02StranglerFig` | ~12 min |
| s03 | 8.1. Weryfikacja w cieniu (Parallel Run) | 4 | `M8.S03ParallelRun` | ~15 min |
| s04 | 8.1. Weryfikacja w cieniu (Parallel Run) | 3 | `M8.S04ShadowLimits` | ~12 min |
| s05 | 8.2. Zasada harcerza (Boy Scout Rule) | 2 | `M8.S05BoyScout` | ~8 min |
| s06 | 8.3. Małe zestawy zmian: jedna intencja | 3 | `M8.S06ReviewableSeries` | ~10 min |
| s07 | 8.4. Zapis decyzji (ADR) i dokumentacja, która nie kłamie | 2 | `M8.S07Adr` | ~10 min |
| s08 | 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka | 3 | `M8.S08CompilerGate` | ~10 min |
| s09 | 8.5. Każde narzędzie dowodzi czegoś innego | 3 | `M8.S09Codemod` | ~15 min |
| s10 | 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka | 4 | `M8.S10QualityGate` | ~12 min |
| s11 | 8.6. Wdrożenie etapowe to jawna polityka | 3 | `M8.S11StagedRollout` | ~10 min |
| s12 | 8.6. Zmiana danych: rozszerz i zwęź (Expand and Contract) | 4 | `M8.S12ExpandContract` | ~15 min |
| s13 | 8.4. Zapis decyzji (ADR) i dokumentacja, która nie kłamie | 2 | `M8.S13LivingDocs` | ~8 min |

Pełne nazwy namespace zaczynają się od `Training.Workshop.`, katalogi to `csharp/src/Training.Workshop/M8/S01BranchByAbstraction` itd.

## Scena s01. Branch by Abstraction na cenniku z CinemaManager

**Temat ze slajdów:** 8.1. Gałąź w kodzie (Branch by Abstraction)
**Namespace:** `Training.Workshop.M8.S01BranchByAbstraction` · **Test:** `scripts/warsztat.sh --lang cs test m8/s01`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `BookingService.Confirm` ma wklejony stary cennik z `CinemaManager` (`double`, kody formatu, typy "S"/"E"/"C") i nie ma szwu, przez który dałoby się go wymienić. Izolujemy stary cennik w osobnej klasie, chowamy go za abstrakcją `ITicketPricing` zwracającą `Money`, dokładamy obok `ModernTicketPricing` z przełącznikiem, a na końcu usuwamy starą ścieżkę.

**Zasada:** Branch by Abstraction to "gałąź" zrobiona w kodzie, a nie w Git: stabilny kontrakt wewnątrz aplikacji, za nim stara i nowa implementacja, a każdy krok trafia od razu do głównej gałęzi. Wydzielenie abstrakcji i adaptera to jeszcze refaktoryzacja, a nowa implementacja i przełączenie to już migracja. Nie mylić ze Strangler Fig, który działa na granicy systemu, a nie wewnątrz aplikacji.

**Efekt:** `BookingService` zależy tylko od `ITicketPricing` i liczy w `Money`, a starego cennika i przełącznika `PricingMode` już nie ma - migracja jest zamknięta. Do pilnowania zostaje moment zaokrąglenia: nowy kod zaokrągla każdy procent osobno, a legacy dopiero sumę.

### Co widzimy

`Start.BookingService.Confirm` to kopia cennika z `CinemaManager.Book()`: `double`, kody formatu `1/2/3`, typy biletu `"S"/"E"/"C"` i formatowanie potwierdzenia w jednej metodzie. Chcemy wymienić cennik na nową implementację, ale nie ma szwu, a długa gałąź w Git na czas przepisywania to antywzorzec.

```csharp
double sum = 0;
for (int i = 0; i < request.Seats.Count; i++)
{
    double p = 0;
    int f = s.Format;
    if (f == 1)
    {
        p = 25.00;
    } ...
}
if (request.Seats.Count >= 10)
{
    sum = sum - sum * 0.10;
}
```

### Krok 1: Extract Method + Move - stary cennik w osobnej klasie

**Zmiany:**

1. Cały blok liczący cenę w `Confirm`, od odczytu seansu do wyliczenia `total`, wydzielamy do metody `Total`, która zwraca `double` (Extract Method, ⌥⌘M).
2. Metodę `Total` przenosimy do nowej klasy `LegacyTicketPricing` (Move, F6). Treści obliczeń nie zmieniamy ani o jeden znak.
3. `BookingService` dostaje pole `_pricing` typu `LegacyTicketPricing`. Metoda `Confirm` pyta je o kwotę i sama zajmuje się już tylko złożeniem tekstu potwierdzenia.

**Przed (`BookingService.cs`):**

```csharp
public string Confirm(BookingRequest request)
{
    Screening s = request.Screening;
    double sum = 0;
    for (int i = 0; i < request.Seats.Count; i++)
    {
        double p = 0;
        int f = s.Format;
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
        string type = request.Types[i];
        if (type.Equals("S"))
        {
            p = p - p * 0.25;
        }
        else if (type.Equals("E"))
        {
            p = p - p * 0.30;
        }
        else if (type.Equals("C"))
        {
            p = p - p * 0.40;
        }
        if (s.Start.Hour < 12)
        {
            p = p - 5;
        }
        if (int.Parse(request.Seats[i].Substring(1), CultureInfo.InvariantCulture) >= s.VipFromRow)
        {
            p = p + 10;
        }
        if (f == 2 && !request.OwnGlasses)
        {
            p = p + 3;
        }
        sum = sum + p;
    }
    if (request.Seats.Count >= 10)
    {
        sum = sum - sum * 0.10;
    }
    sum = Math.Floor(sum * 100 + 0.5) / 100.0;
    double total = sum;
    if (request.Web)
    {
        total = total + 2.00 * request.Seats.Count;
    }
    return s.Title + ": " + string.Join(",", request.Seats)
        + " - do zaplaty " + total.ToString("F2", CultureInfo.InvariantCulture);
}
```

**Po (`BookingService.cs`):**

```csharp
private readonly LegacyTicketPricing _pricing = new();

public string Confirm(BookingRequest request)
{
    double total = _pricing.Total(request);
    return request.Screening.Title + ": " + string.Join(",", request.Seats)
        + " - do zaplaty " + total.ToString("F2", CultureInfo.InvariantCulture);
}
```

**Po (`LegacyTicketPricing.cs` - nowa klasa):**

```csharp
public sealed class LegacyTicketPricing
{
    public double Total(BookingRequest request)
    {
        Screening s = request.Screening;
        double sum = 0;
        for (int i = 0; i < request.Seats.Count; i++)
        {
            double p = 0;
            int f = s.Format;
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
            string type = request.Types[i];
            if (type.Equals("S"))
            {
                p = p - p * 0.25;
            }
            else if (type.Equals("E"))
            {
                p = p - p * 0.30;
            }
            else if (type.Equals("C"))
            {
                p = p - p * 0.40;
            }
            if (s.Start.Hour < 12)
            {
                p = p - 5;
            }
            if (int.Parse(request.Seats[i].Substring(1), CultureInfo.InvariantCulture) >= s.VipFromRow)
            {
                p = p + 10;
            }
            if (f == 2 && !request.OwnGlasses)
            {
                p = p + 3;
            }
            sum = sum + p;
        }
        if (request.Seats.Count >= 10)
        {
            sum = sum - sum * 0.10;
        }
        sum = Math.Floor(sum * 100 + 0.5) / 100.0;
        double total = sum;
        if (request.Web)
        {
            total = total + 2.00 * request.Seats.Count;
        }
        return total;
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m8/s01` - równoważność zielona dla wszystkich wariantów.
**Co powiedzieć:** starego kodu nie poprawiamy, tylko go izolujemy. Nadal jest brzydki, ale ma już jedno wejście i jedno wyjście, więc będzie go czym zastąpić.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s01 0 1`

### Krok 2: abstrakcja ITicketPricing, stary cennik za nią

**Zmiany:**

1. Powstaje interfejs `ITicketPricing` z jedną metodą `Total` (Extract Interface na `LegacyTicketPricing`, menu Refactor This ⌃T). Kontrakt zwraca `Money`, a nie `double`, bo projektujemy go pod przyszłą implementację (Change Signature, ⌘F6).
2. `LegacyTicketPricing` implementuje ten interfejs. Wnętrze obliczeń zostaje bez zmian, a dopiero ostatnia linia zamienia wynik na `Money`: `new Money((decimal)total)`.
3. `BookingService` dostaje cennik w konstruktorze i zna już tylko typ `ITicketPricing`. Konstruktor bez parametrów nadal podstawia starą implementację, więc zachowanie się nie zmienia.
4. Formatowanie kwoty do dwóch miejsc po przecinku znika z `Confirm`, bo robi to `Money.ToString()`.

**Przed (`BookingService.cs`):**

```csharp
private readonly LegacyTicketPricing _pricing = new();

public string Confirm(BookingRequest request)
{
    double total = _pricing.Total(request);
    return request.Screening.Title + ": " + string.Join(",", request.Seats)
        + " - do zaplaty " + total.ToString("F2", CultureInfo.InvariantCulture);
}
```

**Przed (`LegacyTicketPricing.cs` - początek i koniec):**

```csharp
public sealed class LegacyTicketPricing
{
    public double Total(BookingRequest request)
    {
        Screening s = request.Screening;
        double sum = 0;

        sum = Math.Floor(sum * 100 + 0.5) / 100.0;
        double total = sum;
        if (request.Web)
        {
            total = total + 2.00 * request.Seats.Count;
        }
        return total;
    }
}
```

**Po (`ITicketPricing.cs` - nowy interfejs):**

```csharp
public interface ITicketPricing
{
    Money Total(BookingRequest request);
}
```

**Po (`LegacyTicketPricing.cs` - początek i koniec):**

```csharp
public sealed class LegacyTicketPricing : ITicketPricing
{
    public Money Total(BookingRequest request)
    {
        Screening s = request.Screening;
        double sum = 0;

        sum = Math.Floor(sum * 100 + 0.5) / 100.0;
        double total = sum;
        if (request.Web)
        {
            total = total + 2.00 * request.Seats.Count;
        }
        return new Money((decimal)total);
    }
}
```

**Po (`BookingService.cs`):**

```csharp
private readonly ITicketPricing _pricing;

public BookingService()
    : this(new LegacyTicketPricing())
{
}

public BookingService(ITicketPricing pricing)
{
    _pricing = pricing;
}

public string Confirm(BookingRequest request)
{
    return request.Screening.Title + ": " + string.Join(",", request.Seats)
        + " - do zaplaty " + _pricing.Total(request);
}
```

(w `LegacyTicketPricing` pominięto środek metody `Total`, czyli pętlę po miejscach i rabat grupowy, bo jest identyczny jak w kroku 1)

**Uruchom:** test zielony.
**Co powiedzieć:** abstrakcję projektujemy pod przyszłość, dlatego zwraca `Money`, a stary kod dostaje mały adapter na wyjściu. Do tego momentu to czysta refaktoryzacja, więc można ją od razu zintegrować z główną gałęzią.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s01 1 2`

### Krok 3: nowa implementacja obok i przełącznik

**Zmiany:**

1. Obok starej klasy powstaje `ModernTicketPricing`, druga implementacja `ITicketPricing`. Liczy w `Money`, kody formatu i typu biletu tłumaczy instrukcją `switch`, a kwoty i próg grupy trzyma w nazwanych stałych.
2. Powstaje wyliczenie `PricingMode` z wartościami `Legacy` i `Modern`. To jawny przełącznik zamiast flagi logicznej.
3. `BookingService` dostaje konstruktor `BookingService(PricingMode)`, który wybiera właściwą implementację. To jedyne miejsce w kodzie, które zna obie.
4. Domyślny tryb to `Legacy`, więc samo wdrożenie nowego kodu niczego jeszcze nie przełącza.

**Przed (`BookingService.cs`):**

```csharp
private readonly ITicketPricing _pricing;

public BookingService()
    : this(new LegacyTicketPricing())
{
}

public BookingService(ITicketPricing pricing)
{
    _pricing = pricing;
}
```

**Po (`BookingService.cs`):**

```csharp
private readonly ITicketPricing _pricing;

public BookingService()
    : this(PricingMode.Legacy)
{
}

public BookingService(PricingMode mode)
    : this(mode switch
    {
        PricingMode.Legacy => new LegacyTicketPricing(),
        PricingMode.Modern => new ModernTicketPricing(),
        _ => throw new ArgumentOutOfRangeException(nameof(mode), mode, null),
    })
{
}

public BookingService(ITicketPricing pricing)
{
    _pricing = pricing;
}
```

**Po (`PricingMode.cs` - nowe wyliczenie):**

```csharp
public enum PricingMode
{
    Legacy,
    Modern,
}
```

**Po (`ModernTicketPricing.cs` - nowa klasa):**

```csharp
public sealed class ModernTicketPricing : ITicketPricing
{
    private static readonly Money MorningDiscount = Money.Of("5.00");
    private static readonly Money VipSurcharge = Money.Of("10.00");
    private static readonly Money Glasses3D = Money.Of("3.00");
    private static readonly Money OnlineFee = Money.Of("2.00");
    private const int GroupSize = 10;

    public Money Total(BookingRequest request)
    {
        Money tickets = Money.Zero;
        for (int i = 0; i < request.Seats.Count; i++)
        {
            tickets = tickets.Plus(Ticket(request, request.Seats[i], request.Types[i]));
        }
        int count = request.Seats.Count;
        if (count >= GroupSize)
        {
            tickets = tickets.Minus(tickets.Percent(10));
        }
        Money fees = request.Web ? OnlineFee.Times(count) : Money.Zero;
        return tickets.Plus(fees);
    }

    private static Money Ticket(BookingRequest request, string seat, string type)
    {
        Screening screening = request.Screening;
        Money @base = BasePrice(screening.Format);
        Money price = @base.Minus(@base.Percent(DiscountPercent(type)));
        if (screening.Start.Hour < 12)
        {
            price = price.Minus(MorningDiscount);
        }
        if (int.Parse(seat.Substring(1), CultureInfo.InvariantCulture) >= screening.VipFromRow)
        {
            price = price.Plus(VipSurcharge);
        }
        if (screening.Format == 2 && !request.OwnGlasses)
        {
            price = price.Plus(Glasses3D);
        }
        return price;
    }

    private static Money BasePrice(int format) => format switch
    {
        1 => Money.Of("25.00"),
        2 => Money.Of("32.00"),
        3 => Money.Of("40.00"),
        _ => throw new ArgumentException("Nieznany format: " + format),
    };

    private static int DiscountPercent(string type) => type switch
    {
        "S" => 25,
        "E" => 30,
        "C" => 40,
        _ => 0,
    };
}
```

(metoda `Confirm`, interfejs i `LegacyTicketPricing` bez zmian)

**Uruchom:** test zielony; `S01SolutionTest.LegacyAndModernPricingFulfilTheSameContract` porównuje obie implementacje na tych samych żądaniach.
**Co powiedzieć:** wdrożenie nowego kodu nie zmienia zachowania, zmienia je dopiero konfiguracja. To już migracja, a nie refaktoryzacja, więc przełącznik musi mieć właściciela i termin usunięcia.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s01 2 3`

**Różnica względem Javy:** `switch` po enumie w C# musi mieć ramię `_` (enum może przyjąć dowolną wartość `int`, a brak ramienia daje ostrzeżenie, które przy `TreatWarningsAsErrors` jest błędem). W Javie wyrażenie `switch` po enumie jest wyczerpujące bez `default`.

### Krok 4: usunięcie starej implementacji i przełącznika

**Zmiany:**

1. Konstruktor bez parametrów tworzy teraz `ModernTicketPricing`, a konstruktor z `PricingMode` znika.
2. Usuwamy `LegacyTicketPricing` i `PricingMode`, bo nikt już z nich nie korzysta (Safe Delete, ⌘⌦).
3. Interfejs `ITicketPricing` i konstruktor, który go przyjmuje, zostają. Dzięki nim w testach nadal można podstawić inny cennik.

**Przed (`BookingService.cs`):**

```csharp
private readonly ITicketPricing _pricing;

public BookingService()
    : this(PricingMode.Legacy)
{
}

public BookingService(PricingMode mode)
    : this(mode switch
    {
        PricingMode.Legacy => new LegacyTicketPricing(),
        PricingMode.Modern => new ModernTicketPricing(),
        _ => throw new ArgumentOutOfRangeException(nameof(mode), mode, null),
    })
{
}

public BookingService(ITicketPricing pricing)
{
    _pricing = pricing;
}
```

**Przed (`PricingMode.cs` - usuwany plik):**

```csharp
public enum PricingMode
{
    Legacy,
    Modern,
}
```

**Po (`BookingService.cs`):**

```csharp
private readonly ITicketPricing _pricing;

public BookingService()
    : this(new ModernTicketPricing())
{
}

public BookingService(ITicketPricing pricing)
{
    _pricing = pricing;
}
```

(usuwany jest też plik `LegacyTicketPricing.cs`, pokazany w krokach 1 i 2; `ModernTicketPricing` i metoda `Confirm` bez zmian)

**Uruchom:** test zielony; `MigrationIsClosedOnlyWhenTheOldPathIsGone` sprawdza, że typów już nie ma (`typeof(...).Assembly.GetType(...)` zwraca `null`).
**Co powiedzieć:** migracja kończy się dopiero po usunięciu starej ścieżki. Abstrakcja może zostać, bo jest wygodnym szwem dla testów.
**Snapshot:** `Step4/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s01 3 4`

### Rozwiązanie i uzasadnienie

Cztery kroki, każdy z zielonym buildem i możliwy do zintegrowania osobno. Gałąź istnieje w kodzie (abstrakcja + przełącznik), a nie w systemie kontroli wersji. Test równoważności obejmuje obie gałęzie przełącznika w kroku 3 (warianty `step3 LEGACY` i `step3 MODERN`).

### Pułapki

- Moment zaokrąglenia: legacy sumuje `double` i zaokrągla na końcu, nowy kod zaokrągla każdy procent. Dla kwot z "połową grosza" (np. 10% z 245.25) wyniki mogą się różnić - dopisz taki przypadek do testu kontraktu, zanim przełączysz.
- Nieznany kod formatu: stary cennik przyjmuje wtedy cenę bazową 0, a `ModernTicketPricing` rzuca wyjątek. To różnica w zachowaniu, której test równoważności nie obejmuje, więc przed przełączeniem trzeba ją uzgodnić.
- Abstrakcja skopiowana 1:1 ze starej sygnatury (`double Total(...)`) utrwala stary model.
- Przełącznik bez terminu usunięcia staje się nowym legacy.

### Pytanie do sali

Który z czterech kroków jest refaktoryzacją, a który migracją? Jakie dowody są potrzebne dla każdego z nich?

## Scena s02. Strangler Fig - fasada, która przejmuje ścieżki

**Temat ze slajdów:** 8.1. Figowiec dusiciel (Strangler Fig)
**Namespace:** `Training.Workshop.M8.S02StranglerFig` · **Test:** `scripts/warsztat.sh --lang cs test m8/s02`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `LegacyCinema` jest wystawiony klientom wprost jako `ICinemaApi`, więc nie da się przenieść rezerwacji bez raportu. Stawiamy przed nim `CinemaFacade`, która najpierw deleguje 1:1, potem kieruje rezerwację do `BookingModule`, raport do `ReportModule`, a na końcu legacy znika.

**Zasada:** Strangler Fig to przejmowanie systemu operacja po operacji: brama, proxy lub fasada na granicy systemu kieruje część ruchu do nowego komponentu, a reszta dalej trafia do starego. Każdy element przejściowy, tu fasada i jej routing, potrzebuje właściciela i kryterium usunięcia. Fasada tylko kieruje ruch - nie powinna mieć własnej logiki biznesowej.

**Efekt:** Klienci rozmawiają z fasadą, która opisuje routing w `Routes()`, a `LegacyCinema` zostało usunięte po przejęciu obu ścieżek. Przez okres hybrydy obie strony musiały pisać do `BookingLedger` w tym samym formacie - zgodność danych to osobny kontrakt migracji.

### Co widzimy

`Start.LegacyCinema` implementuje publiczne API `ICinemaApi` (rezerwacja i raport) i jest wystawiony klientom wprost. Obie operacje korzystają ze wspólnej bazy `BookingLedger`. Nie da się przenieść jednej operacji bez drugiej.

```csharp
public sealed class LegacyCinema : ICinemaApi
{
    public string Book(string email, string title, int format, int tickets, bool web) { ... }
    public string Report() { ... }
}
```

### Krok 1: fasada 1:1

**Zmiany:**

1. Powstaje klasa `CinemaFacade`, która implementuje to samo publiczne API `ICinemaApi` co stary system. W środku trzyma `LegacyCinema` w polu `_legacy`.
2. Metody `Book` i `Report` przekazują wywołanie do starego systemu bez żadnej własnej logiki (Delegating Members, ⌘N).
3. Dodatkowa metoda `Routes` opisuje, kto obsługuje którą operację. Na razie obie obsługuje `legacy`.
4. Klienci tworzą teraz `CinemaFacade` zamiast `LegacyCinema`. Sam stary system się nie zmienia.

**Przed (`LegacyCinema.cs` - klienci używają tej klasy wprost):**

```csharp
public sealed class LegacyCinema : ICinemaApi
{
    private readonly BookingLedger _ledger;

    public LegacyCinema(BookingLedger ledger)
    {
        _ledger = ledger;
    }

}
```

**Po (`CinemaFacade.cs` - nowa klasa, której używają klienci):**

```csharp
public sealed class CinemaFacade : ICinemaApi
{
    private readonly LegacyCinema _legacy;

    public CinemaFacade(BookingLedger ledger)
    {
        _legacy = new LegacyCinema(ledger);
    }

    public string Book(string email, string title, int format, int tickets, bool web)
    {
        return _legacy.Book(email, title, format, tickets, web);
    }

    public string Report()
    {
        return _legacy.Report();
    }

    /// <summary>Żywa dokumentacja routingu: kto obsługuje którą operację.</summary>
    public IReadOnlyDictionary<string, string> Routes()
    {
        return new Dictionary<string, string> { ["book"] = "legacy", ["report"] = "legacy" };
    }
}
```

(w `LegacyCinema` pominięto metody `Book` i `Report`; pokazują je kroki 2 i 3, w których są przejmowane)

**Uruchom:** `scripts/warsztat.sh --lang cs test m8/s02` - scenariusz klienta (rezerwacje + raport) daje identyczny zapis.
**Co powiedzieć:** fasada niczego nie zmienia, ale daje jedno miejsce, w którym można przekierować pojedynczą operację. Od teraz klienci rozmawiają z fasadą.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s02 0 1`

### Krok 2: przejęcie pierwszej ścieżki - rezerwacja

**Zmiany:**

1. Powstaje klasa `BookingModule` z metodą `Book`. Reguły są te same co w `LegacyCinema.Book`, ale kwoty liczy `Money`, a opłata internetowa i próg grupy mają nazwane stałe `OnlineFee` i `GroupSize`.
2. Nowy moduł zapisuje rezerwacje do tej samej bazy `BookingLedger` i w tym samym formacie co stary system.
3. `CinemaFacade` tworzy oba komponenty na wspólnej bazie i kieruje `Book` do pola `_bookings`. Metoda `Report` nadal trafia do `LegacyCinema`.
4. `Routes` pokazuje nowy stan: `book` obsługuje `new`, a `report` nadal `legacy`.

**Przed (`CinemaFacade.cs`):**

```csharp
private readonly LegacyCinema _legacy;

public CinemaFacade(BookingLedger ledger)
{
    _legacy = new LegacyCinema(ledger);
}

public string Book(string email, string title, int format, int tickets, bool web)
{
    return _legacy.Book(email, title, format, tickets, web);
}

/// <summary>Żywa dokumentacja routingu: kto obsługuje którą operację.</summary>
public IReadOnlyDictionary<string, string> Routes()
{
    return new Dictionary<string, string> { ["book"] = "legacy", ["report"] = "legacy" };
}
```

**Przed (`LegacyCinema.cs` - przejmowana operacja):**

```csharp
public string Book(string email, string title, int format, int tickets, bool web)
{
    if (tickets <= 0)
    {
        return "ERROR: no seats";
    }
    double p = format == 1 ? 25.00 : format == 2 ? 32.00 : 40.00;
    double sum = p * tickets;
    if (tickets >= 10)
    {
        sum = sum - sum * 0.10;
    }
    double fees = web ? 2.00 * tickets : 0;
    string id = _ledger.NextId();
    _ledger.Add(new BookingLedger.Booking(id, email, title, tickets,
        new Money((decimal)sum), new Money((decimal)fees)));
    return id;
}
```

**Po (`CinemaFacade.cs`):**

```csharp
private readonly LegacyCinema _legacy;
private readonly BookingModule _bookings;

public CinemaFacade(BookingLedger ledger)
{
    _legacy = new LegacyCinema(ledger);
    _bookings = new BookingModule(ledger);
}

public string Book(string email, string title, int format, int tickets, bool web)
{
    return _bookings.Book(email, title, format, tickets, web);
}

/// <summary>Żywa dokumentacja routingu: kto obsługuje którą operację.</summary>
public IReadOnlyDictionary<string, string> Routes()
{
    return new Dictionary<string, string> { ["book"] = "new", ["report"] = "legacy" };
}
```

**Po (`BookingModule.cs` - nowa klasa):**

```csharp
public sealed class BookingModule
{
    private static readonly Money OnlineFee = Money.Of("2.00");
    private const int GroupSize = 10;

    private readonly BookingLedger _ledger;

    public BookingModule(BookingLedger ledger)
    {
        _ledger = ledger;
    }

    public string Book(string email, string title, int format, int tickets, bool web)
    {
        if (tickets <= 0)
        {
            return "ERROR: no seats";
        }
        Money value = BasePrice(format).Times(tickets);
        if (tickets >= GroupSize)
        {
            value = value.Minus(value.Percent(10));
        }
        Money fees = web ? OnlineFee.Times(tickets) : Money.Zero;
        string id = _ledger.NextId();
        _ledger.Add(new BookingLedger.Booking(id, email, title, tickets, value, fees));
        return id;
    }

    private static Money BasePrice(int format) => format switch
    {
        1 => Money.Of("25.00"),
        2 => Money.Of("32.00"),
        _ => Money.Of("40.00"),
    };
}
```

(metoda `Report` fasady bez zmian; `LegacyCinema` zostaje w całości, tylko jego `Book` nie dostaje już ruchu)

**Uruchom:** test zielony; `LegacyReportSeesBookingsTakenByTheNewModule` - raport legacy widzi rezerwacje nowego modułu, bo baza jest wspólna.
**Co powiedzieć:** przez jakiś czas system jest hybrydą starego i nowego kodu. Działa to tylko dlatego, że obie strony zapisują dane w tym samym formacie. Zgodność danych to osobny kontrakt, którego trzeba pilnować.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s02 1 2`

### Krok 3: przejęcie kolejnej ścieżki - raport

**Zmiany:**

1. Powstaje klasa `ReportModule` z metodą `Report`. Format wyjścia jest taki sam, ale sumy liczy `Money`, a zamiast dwuelementowej tablicy liczb wyniki dla tytułu trzyma mały typ `TitleSales`.
2. `CinemaFacade` kieruje `Report` do pola `_reports`. Pole `_legacy` znika z fasady, bo nie ma już operacji, którą obsługiwałby stary system.
3. `Routes` zwraca `new` dla obu operacji.
4. Klasa `LegacyCinema` zostaje w repozytorium bez ruchu, na czas okna wycofania.

**Przed (`CinemaFacade.cs`):**

```csharp
private readonly LegacyCinema _legacy;
private readonly BookingModule _bookings;

public CinemaFacade(BookingLedger ledger)
{
    _legacy = new LegacyCinema(ledger);
    _bookings = new BookingModule(ledger);
}

public string Report()
{
    return _legacy.Report();
}

/// <summary>Żywa dokumentacja routingu: kto obsługuje którą operację.</summary>
public IReadOnlyDictionary<string, string> Routes()
{
    return new Dictionary<string, string> { ["book"] = "new", ["report"] = "legacy" };
}
```

**Przed (`LegacyCinema.cs` - przejmowana operacja):**

```csharp
public string Report()
{
    var byTitle = new SortedDictionary<string, double[]>(StringComparer.Ordinal);
    double fees = 0;
    int count = 0;
    foreach (BookingLedger.Booking b in _ledger.All())
    {
        if (!byTitle.TryGetValue(b.Title, out double[]? row))
        {
            row = new double[2];
            byTitle[b.Title] = row;
        }
        row[0] = row[0] + b.Tickets;
        row[1] = row[1] + (double)b.TicketsValue.Amount;
        fees = fees + (double)b.Fees.Amount;
        count = count + b.Tickets;
    }
    var sb = new StringBuilder("RAPORT\n");
    double revenue = 0;
    foreach (KeyValuePair<string, double[]> e in byTitle)
    {
        sb.Append(e.Key).Append(": ").Append((int)e.Value[0]).Append(" bil., ")
            .Append(e.Value[1].ToString("F2", CultureInfo.InvariantCulture)).Append('\n');
        revenue = revenue + e.Value[1];
    }
    sb.Append("Biletow: ").Append(count).Append('\n');
    sb.Append("Przychod z biletow: ").Append(revenue.ToString("F2", CultureInfo.InvariantCulture)).Append('\n');
    sb.Append("Oplaty rezerwacyjne: ").Append(fees.ToString("F2", CultureInfo.InvariantCulture)).Append('\n');
    return sb.ToString();
}
```

**Po (`CinemaFacade.cs`):**

```csharp
private readonly BookingModule _bookings;
private readonly ReportModule _reports;

public CinemaFacade(BookingLedger ledger)
{
    _bookings = new BookingModule(ledger);
    _reports = new ReportModule(ledger);
}

public string Report()
{
    return _reports.Report();
}

/// <summary>Żywa dokumentacja routingu: kto obsługuje którą operację.</summary>
public IReadOnlyDictionary<string, string> Routes()
{
    return new Dictionary<string, string> { ["book"] = "new", ["report"] = "new" };
}
```

**Po (`ReportModule.cs` - nowa klasa):**

```csharp
public sealed class ReportModule
{
    private readonly BookingLedger _ledger;

    public ReportModule(BookingLedger ledger)
    {
        _ledger = ledger;
    }

    public string Report()
    {
        var byTitle = new SortedDictionary<string, TitleSales>(StringComparer.Ordinal);
        foreach (BookingLedger.Booking booking in _ledger.All())
        {
            var sales = new TitleSales(booking.Tickets, booking.TicketsValue);
            byTitle[booking.Title] = byTitle.TryGetValue(booking.Title, out var existing)
                ? existing.Plus(sales)
                : sales;
        }
        TitleSales total = byTitle.Values.Aggregate(TitleSales.None, (sum, sales) => sum.Plus(sales));
        Money fees = _ledger.All().Select(booking => booking.Fees).Aggregate(Money.Zero, (sum, fee) => sum.Plus(fee));
        var text = new StringBuilder("RAPORT\n");
        foreach (var (title, sales) in byTitle)
        {
            text.Append(title).Append(": ").Append(sales.Tickets)
                .Append(" bil., ").Append(sales.Value).Append('\n');
        }
        return text.Append("Biletow: ").Append(total.Tickets).Append('\n')
            .Append("Przychod z biletow: ").Append(total.Value).Append('\n')
            .Append("Oplaty rezerwacyjne: ").Append(fees).Append('\n')
            .ToString();
    }

    private sealed record TitleSales(int Tickets, Money Value)
    {
        public static readonly TitleSales None = new(0, Money.Zero);

        public TitleSales Plus(TitleSales other)
        {
            return new TitleSales(Tickets + other.Tickets, Value.Plus(other.Value));
        }
    }
}
```

(metoda `Book` fasady i `BookingModule` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** stary kod zostaje na czas okna wycofania. Gdyby nowy raport zawiódł, wystarczy przywrócić w fasadzie pole `_legacy` i skierować do niego `Report` - to kilka linii w jednym pliku.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s02 2 3`

### Krok 4: usunięcie legacy

**Zmiany:**

1. Sprawdzamy, że nikt już nie używa `LegacyCinema`. Fasada przestała się do niego odwoływać w kroku 3.
2. Usuwamy `LegacyCinema` (Safe Delete, ⌘⌦, potwierdza brak użyć).
3. `CinemaFacade`, `BookingModule` i `ReportModule` pozostają bez zmian. Fasada jest teraz zwykłą granicą publicznego API i można ją uprościć, gdy routing przestanie być potrzebny.

**Przed (`LegacyCinema.cs` - usuwany plik):**

```csharp
public sealed class LegacyCinema : ICinemaApi
{
    private readonly BookingLedger _ledger;

    public LegacyCinema(BookingLedger ledger)
    {
        _ledger = ledger;
    }

}
```

**Po (`CinemaFacade.cs` - kod taki sam jak w kroku 3, bez starego systemu obok):**

```csharp
public sealed class CinemaFacade : ICinemaApi
{
    private readonly BookingModule _bookings;
    private readonly ReportModule _reports;

    public CinemaFacade(BookingLedger ledger)
    {
        _bookings = new BookingModule(ledger);
        _reports = new ReportModule(ledger);
    }

    public string Book(string email, string title, int format, int tickets, bool web)
    {
        return _bookings.Book(email, title, format, tickets, web);
    }

    public string Report()
    {
        return _reports.Report();
    }

    /// <summary>Żywa dokumentacja routingu: kto obsługuje którą operację.</summary>
    public IReadOnlyDictionary<string, string> Routes()
    {
        return new Dictionary<string, string> { ["book"] = "new", ["report"] = "new" };
    }
}
```

(w `LegacyCinema` pominięto metody `Book` i `Report`, pokazane w krokach 2 i 3)

**Uruchom:** test zielony; `LegacyCinemaIsDeletedInTheLastStep`.
**Co powiedzieć:** kryterium usunięcia było znane od kroku 1: do starego systemu nie trafia żaden ruch, a okno wycofania jest zamknięte.
**Snapshot:** `Step4/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s02 3 4`

### Rozwiązanie i uzasadnienie

Strangler Fig działa na granicy systemu (publiczne API), Branch by Abstraction (s01) wewnątrz aplikacji. Test równoważności uruchamia ten sam scenariusz klienta na każdym etapie hybrydy.

### Pułapki

- Nowy moduł z innym formatem danych niż legacy - raport legacy przestaje się zgadzać w kroku 2.
- Fasada, która zaczyna mieć własną logikę biznesową.
- Brak `Routes()` albo innego jawnego opisu routingu - po miesiącu nikt nie wie, co gdzie działa (patrz s13).

### Pytanie do sali

Którą operację przenieślibyście jako pierwszą w prawdziwym CinemaManager i dlaczego: najprostszą, najczęściej zmienianą czy najbardziej ryzykowną?

## Scena s03. Równoległa weryfikacja (shadow) kalkulatora cen

**Temat ze slajdów:** 8.1. Weryfikacja w cieniu (Parallel Run)
**Namespace:** `Training.Workshop.M8.S03ParallelRun` · **Test:** `scripts/warsztat.sh --lang cs test m8/s03` (`S03EquivalenceTest`, `S03SolutionTest`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** `PriceService` woła tylko stary kalkulator w `double`, a gotowy `CandidatePriceCalculator` nigdy nie był porównany z produkcją. Uruchamiamy kandydata w cieniu, zbieramy typowany raport rozbieżności, poprawiamy znaleziony błąd i wprowadzamy jawny tryb `MigrationMode`.

**Zasada:** Równoległa weryfikacja (shadow) liczy wynik obiema implementacjami na prawdziwym ruchu, ale klient dostaje wynik legacy, a awaria kandydata jest izolowana. Nadaje się dla czystych obliczeń bez efektów ubocznych. Zgodność obu implementacji nie dowodzi poprawności - obie mogą mieć ten sam błąd.

**Efekt:** Raport wskazał złą kolejność rabatu porannego i zniżki procentowej, a po poprawce zostaje tylko awaria dla 4DX. W trybie `Candidate` zachowanie dla 4DX świadomie się zmienia (odrzucenie zamiast wyceny 0.00), a `Legacy` służy za natychmiastowe wycofanie, dopóki stary kod istnieje.

**Różnica względem Javy:** `sealed interface Verification` to w porcie interfejs `VerificationReport.IVerification` z trzema rekordami, a `switch` w `Problems()` ma gałąź `default` (C# nie sprawdza wyczerpania dla hierarchii interfejsów). Godzina seansu to `TimeOnly`, wypisywana jako `HH:mm`, a w raporcie awarii kandydata jest nazwa wyjątku .NET: `ArgumentException` zamiast `IllegalArgumentException`.

### Co widzimy

`Start.PriceService` woła tylko `LegacyPriceCalculator` (double). Obok leży `CandidatePriceCalculator` (Money), napisany przez zespół, ale nigdy nieporównany z produkcją. Jedyne opcje: "włączyć i zobaczyć" albo wieczne testy ręczne.

```csharp
public Money Price(TicketQuery query)
{
    return _legacy.Price(query);
}
```

### Krok 1: dodanie cienia

**Zmiany:**

1. Dodaj pole `private readonly CandidatePriceCalculator _candidate = new();` oraz licznik `private int _mismatches;` z właściwością `public int Mismatches => _mismatches;`.
2. W `Price` zapisz wynik legacy do zmiennej `result` i na końcu go zwróć: klient zawsze dostaje wynik legacy.
3. Po wyliczeniu wyniku wywołaj kandydata i porównaj: gdy `_candidate.Price(query)` różni się od `result`, zwiększ `_mismatches`.
4. Całe porównanie owiń w `try/catch (Exception)`; w `catch` też zwiększ `_mismatches`. Awaria kandydata jest izolowana.

**Przed:**

```csharp
public sealed class PriceService
{
    private readonly LegacyPriceCalculator _legacy = new();

    public Money Price(TicketQuery query)
    {
        return _legacy.Price(query);
    }
}
```

**Po:**

```csharp
public sealed class PriceService
{
    private readonly LegacyPriceCalculator _legacy = new();
    private readonly CandidatePriceCalculator _candidate = new();
    private int _mismatches;

    public Money Price(TicketQuery query)
    {
        Money result = _legacy.Price(query);
        try
        {
            if (!_candidate.Price(query).Equals(result))
            {
                _mismatches++;
            }
        }
        catch (Exception)
        {
            _mismatches++;
        }
        return result;
    }

    public int Mismatches => _mismatches;
}
```

**Uruchom:** test zielony; `Step1ShadowSurvivesCandidateFailureButOnlyCountsMismatches` - wyjątek kandydata dla formatu 4DX nie przerywa sprzedaży.
**Co powiedzieć:** klient zawsze dostaje wynik legacy. Ale licznik mówi tylko, ŻE coś się różni - nie wiemy co.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s03 0 1`

### Krok 2: raport rozbieżności

**Zmiany:**

1. Nowy plik `VerificationReport.cs`: klasa z zagnieżdżonym interfejsem `IVerification`, rekordami `Agreement(Query, Price)`, `Divergence(Query, Legacy, Candidate)` i `CandidateFailure(Query, Legacy, Error)` oraz metodami `Record`, `Entries` i `Problems` (czytelne wiersze raportu).
2. W `PriceService` usuń licznik `_mismatches` i właściwość `Mismatches`; dodaj pole `_report`, konstruktor z parametrem `VerificationReport report` i bezargumentowy `: this(new VerificationReport())`.
3. Wydziel porównanie do prywatnej metody `Verify(query, legacyPrice)` (Extract Method): zwraca `Agreement` albo `Divergence`, a w `catch` `CandidateFailure` z nazwą typu wyjątku i komunikatem.
4. W `Price` zostaje `_report.Record(Verify(query, result));` i `return result;`.

**Po (`VerificationReport.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

/// <summary>
/// Raport rozbieżności - zgodność, rozbieżność albo awaria kandydata.
/// Każde porównanie to typowane zdarzenie, a nie wpis w logu do parsowania.
/// </summary>
public sealed class VerificationReport
{
    public interface IVerification
    {
    }

    public sealed record Agreement(TicketQuery Query, Money Price) : IVerification;

    public sealed record Divergence(TicketQuery Query, Money Legacy, Money Candidate) : IVerification;

    public sealed record CandidateFailure(TicketQuery Query, Money Legacy, string Error) : IVerification;

    private readonly List<IVerification> _entries = [];

    public void Record(IVerification verification)
    {
        _entries.Add(verification);
    }

    public IReadOnlyList<IVerification> Entries()
    {
        return _entries.ToList();
    }

    /// <summary>Czytelne wiersze raportu - tylko to, co wymaga uwagi zespołu.</summary>
    public IReadOnlyList<string> Problems()
    {
        var lines = new List<string>();
        foreach (IVerification entry in _entries)
        {
            switch (entry)
            {
                case Agreement:
                    break;
                case Divergence d:
                    lines.Add("ROZBIEZNOSC " + d.Query + ": legacy " + d.Legacy + ", kandydat " + d.Candidate);
                    break;
                case CandidateFailure f:
                    lines.Add("BLAD KANDYDATA " + f.Query + ": " + f.Error);
                    break;
                default:
                    throw new InvalidOperationException("nieznany wpis raportu: " + entry);
            }
        }
        return lines;
    }
}
```

**Przed (`PriceService.cs`, ciało `Price`):**

```csharp
Money result = _legacy.Price(query);
try
{
    if (!_candidate.Price(query).Equals(result))
    {
        _mismatches++;
    }
}
catch (Exception)
{
    _mismatches++;
}
return result;
```

**Po (`PriceService.cs`):**

```csharp
public sealed class PriceService
{
    private readonly LegacyPriceCalculator _legacy = new();
    private readonly CandidatePriceCalculator _candidate = new();
    private readonly VerificationReport _report;

    public PriceService()
        : this(new VerificationReport())
    {
    }

    public PriceService(VerificationReport report)
    {
        _report = report;
    }

    public Money Price(TicketQuery query)
    {
        Money result = _legacy.Price(query);
        _report.Record(Verify(query, result));
        return result;
    }

    private VerificationReport.IVerification Verify(TicketQuery query, Money legacyPrice)
    {
        try
        {
            Money candidatePrice = _candidate.Price(query);
            return legacyPrice.Equals(candidatePrice)
                ? new VerificationReport.Agreement(query, legacyPrice)
                : new VerificationReport.Divergence(query, legacyPrice, candidatePrice);
        }
        catch (Exception failure)
        {
            return new VerificationReport.CandidateFailure(query, legacyPrice,
                failure.GetType().Name + ": " + failure.Message);
        }
    }
}
```

**Uruchom:** test zielony; `Step2ReportShowsWhatDivergedAndWhy` - raport pokazuje dwie rozbieżności (3D dziecko rano: 17.20 vs 19.20, 2D student rano: 13.75 vs 15.00) i awarię dla 4DX (`BLAD KANDYDATA 4DX NORMAL 20:00 rzad 1: ArgumentException: Nieznany format: 4DX`).
**Co powiedzieć:** z raportu widać wzorzec: rozbieżności tylko rano i tylko przy zniżce procentowej. Kandydat odejmuje rabat poranny przed procentem.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s03 1 2`

### Krok 3: poprawka znaleziona przez raport

**Zmiany:**

1. W `CandidatePriceCalculator.Price` przesuń blok rabatu porannego (`if (query.Start.Hour < 12) ...`) w dół, za wyliczenie zniżki procentowej.
2. Rabat działa teraz na zmiennej `price`, a nie na `@base`: `price = price.Minus(MorningDiscount);`.

**Przed:**

```csharp
Money @base = BasePrice(query.Format);
if (query.Start.Hour < 12)
{
    @base = @base.Minus(MorningDiscount);
}
Money price = @base.Minus(@base.Percent(DiscountPercent(query.Type)));
```

**Po:**

```csharp
Money @base = BasePrice(query.Format);
Money price = @base.Minus(@base.Percent(DiscountPercent(query.Type)));
if (query.Start.Hour < 12)
{
    price = price.Minus(MorningDiscount);
}
```

**Uruchom:** test zielony; w raporcie zostaje tylko awaria 4DX.
**Co powiedzieć:** odrzucenie nieznanego formatu to świadoma decyzja (legacy wyceniało 4DX na 0.00!), a nie błąd. Zapisujemy ją jako zaakceptowaną różnicę.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s03 2 3`

### Krok 4: przełączenie

**Zmiany:**

1. Nowy plik `MigrationMode.cs` z enumem `MigrationMode { Legacy, Shadow, Candidate }`.
2. W `PriceService` dodaj pole `_mode` i konstruktor `PriceService(MigrationMode mode, VerificationReport report)`; bezargumentowy deleguje `: this(MigrationMode.Shadow, new VerificationReport())`.
3. Dotychczasowe ciało `Price` przenieś do prywatnej metody `Shadow(TicketQuery query)` i wciel do niej metodę `Verify`: nagranie do raportu dzieje się wprost w `try/catch`, a `Verify` znika.
4. `Price` zwraca wyrażenie `switch` po `_mode` z gałęzią domyślną rzucającą `InvalidOperationException`.

**Po (`MigrationMode.cs`, nowy plik):**

```csharp
/// <summary>Jawny tryb migracji zamiast flagi bool - Legacy, Shadow, Candidate.</summary>
public enum MigrationMode
{
    Legacy,
    Shadow,
    Candidate,
}
```

**Przed (`PriceService.cs`, stan z kroku 2 - pełny plik w Po kroku 2):**

```csharp
public Money Price(TicketQuery query)
{
    Money result = _legacy.Price(query);
    _report.Record(Verify(query, result));
    return result;
}
```

**Po (`PriceService.cs`):**

```csharp
public sealed class PriceService
{
    private readonly LegacyPriceCalculator _legacy = new();
    private readonly CandidatePriceCalculator _candidate = new();
    private readonly MigrationMode _mode;
    private readonly VerificationReport _report;

    public PriceService()
        : this(MigrationMode.Shadow, new VerificationReport())
    {
    }

    public PriceService(MigrationMode mode, VerificationReport report)
    {
        _mode = mode;
        _report = report;
    }

    public Money Price(TicketQuery query)
    {
        return _mode switch
        {
            MigrationMode.Legacy => _legacy.Price(query),
            MigrationMode.Shadow => Shadow(query),
            MigrationMode.Candidate => _candidate.Price(query),
            _ => throw new InvalidOperationException("nieznany tryb: " + _mode),
        };
    }

    private Money Shadow(TicketQuery query)
    {
        Money result = _legacy.Price(query);
        try
        {
            Money candidatePrice = _candidate.Price(query);
            _report.Record(result.Equals(candidatePrice)
                ? new VerificationReport.Agreement(query, result)
                : new VerificationReport.Divergence(query, result, candidatePrice));
        }
        catch (Exception failure)
        {
            _report.Record(new VerificationReport.CandidateFailure(query, result,
                failure.GetType().Name + ": " + failure.Message));
        }
        return result;
    }
}
```

**Uruchom:** test zielony; równoważność obejmuje wszystkie trzy tryby, `Step4CandidateModeIsAuthoritativeAndRejectsUnknownFormat` pokazuje świadomą zmianę dla 4DX.
**Co powiedzieć:** tryb zamiast flagi `bool`, wybór w jednym miejscu. `Legacy` to natychmiastowe wycofanie, dopóki nie usuniemy starego kodu.
**Snapshot:** `Step4/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s03 3 4`

### Rozwiązanie i uzasadnienie

Shadow daje dowód na prawdziwym ruchu, zanim nowa implementacja stanie się autorytatywna. Typowane zdarzenia raportu pozwalają podjąć decyzję bez parsowania logów.

### Pułapki

- Brak izolacji awarii kandydata - wyjątek w cieniu zatrzymuje sprzedaż.
- Zgodność obu implementacji nie dowodzi poprawności: obie mogą mieć ten sam błąd (np. wycena 4DX na 0.00 w legacy).
- Produkcyjny cień kosztuje: latencja, timeout, limit ruchu.

### Pytanie do sali

Ile dni ruchu i ile zgodnych porównań wystarczy, żeby przełączyć tryb na `Candidate`? Kto o tym decyduje?

## Scena s04. Granice trybu shadow - efekty uboczne

**Temat ze slajdów:** 8.1. Weryfikacja w cieniu (Parallel Run)
**Namespace:** `Training.Workshop.M8.S04ShadowLimits` · **Test:** `scripts/warsztat.sh --lang cs test m8/s04` (`S04EquivalenceTest`, `S04SolutionTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `ShadowBooking` stosuje shadow do rezerwacji z efektami ubocznymi, więc klient dostaje dwa maile i dwa obciążenia karty, a cień niczego nie zgłasza. Wprowadzamy port `IEffects`, w cieniu nagrywamy efekty zamiast je wykonywać, a na końcu wydzielamy czysty `BookingPlanner`, który zwraca plan jako dane.

**Zasada:** Podwójne wykonanie w trybie shadow jest bezpieczne tylko dla czystych obliczeń - płatności, maili, zapisów ani zdarzeń nie wolno powielać. Efekty zamieniamy w dane (Separate Query from Modifier): opis "co zrobić" można porównać, a wykonuje się go tylko raz. Zgodność zwracanego wyniku nie dowodzi zgodności efektów.

**Efekt:** Po rezerwacji klient dostaje jeden mail i jedno obciążenie, a cień porównuje zaplanowane efekty z efektami legacy i wyłapuje błędną kwotę w mailu kandydata. Bezpieczeństwo gwarantuje typ, bo `BookingPlanner` nie ma dostępu do portu efektów; kosztem jest rozdzielenie planu od wykonania i dodatkowy typ `BookingPlan`.

### Co widzimy

`Start.ShadowBooking` stosuje shadow "jak dla kalkulatora" do rezerwacji z efektami ubocznymi. `NewBookingFlow` sam obciąża kartę, zapisuje wiersz i wysyła mail. Test pokazuje: klient dostaje **dwa maile i dwa obciążenia**, a cień niczego nie zgłasza, bo porównuje tylko zwracany tekst.

```csharp
string result = _legacy.Book(request);
try
{
    string shadow = _candidate.Book(request); // też obciąża kartę i wysyła mail
```

### Krok 1: port efektów (Parameterize Constructor)

**Zmiany:**

1. Nowy plik `IEffects.cs`: z operacji `Infrastructure` używanych przez nowy przepływ wydziel interfejs `IEffects` z metodami `SendMail`, `Charge` i `Save` (Extract Interface).
2. Nowy plik `RealEffects.cs`: adapter implementujący `IEffects`, który deleguje każdą metodę do `Infrastructure`.
3. Zmień sygnaturę konstruktora `NewBookingFlow`: parametr `IEffects effects` zamiast `Infrastructure infra`. Pole `_effects` zastępuje `_infra`, a wywołania `_infra.*` w `Book` zmieniają się na `_effects.*`.
4. W konstruktorze `ShadowBooking` kandydat dostaje `new NewBookingFlow(new RealEffects(infra))`.

**Po (`IEffects.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

/// <summary>Port efektów ubocznych - nowa ścieżka nie sięga już bezpośrednio do infrastruktury.</summary>
public interface IEffects
{
    void SendMail(string to, string text);

    void Charge(string card, Money amount);

    void Save(string row);
}
```

**Po (`RealEffects.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

/// <summary>Adapter portu na prawdziwą infrastrukturę (poczta, płatności, baza).</summary>
public sealed class RealEffects : IEffects
{
    private readonly Infrastructure _infra;

    public RealEffects(Infrastructure infra)
    {
        _infra = infra;
    }

    public void SendMail(string to, string text)
    {
        _infra.SendMail(to, text);
    }

    public void Charge(string card, Money amount)
    {
        _infra.Charge(card, amount);
    }

    public void Save(string row)
    {
        _infra.Save(row);
    }
}
```

**Przed (`NewBookingFlow.cs`):**

```csharp
private readonly Infrastructure _infra;

public NewBookingFlow(Infrastructure infra)
{
    _infra = infra;
}
```

**Po (`NewBookingFlow.cs`):**

```csharp
private readonly IEffects _effects;

public NewBookingFlow(IEffects effects)
{
    _effects = effects;
}

public string Book(BookingRequest request)
{
    Money tickets = Ticket2D.Times(request.Tickets);
    Money total = tickets.Plus(OnlineFee.Times(request.Tickets));
    _effects.Charge(request.Card, total);
    _effects.Save(request.Title + ";" + request.Email + ";" + request.Tickets + ";" + total);
    _effects.SendMail(request.Email,
        "Bilety " + request.Title + " x" + request.Tickets + ", zaplacono " + tickets);
    return "OK " + total;
}
```

**Przed (`ShadowBooking.cs`):**

```csharp
public ShadowBooking(Infrastructure infra)
{
    _legacy = new LegacyBookingFlow(infra);
    _candidate = new NewBookingFlow(infra);
}
```

**Po (`ShadowBooking.cs`):**

```csharp
public ShadowBooking(Infrastructure infra)
{
    _legacy = new LegacyBookingFlow(infra);
    _candidate = new NewBookingFlow(new RealEffects(infra));
}
```

**Uruchom:** test zielony; `Step1PreparatoryRefactoringKeepsTheBugOnPurpose` - nadal dwa maile.
**Co powiedzieć:** refaktoryzacja przygotowawcza zachowuje zachowanie, także błędne. Mamy szew, który w następnym kroku zmieni wszystko.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s04 0 1`

### Krok 2: przechwycenie efektów w cieniu

**Zmiany:**

1. Nowy plik `RecordingEffects.cs`: klasa `RecordingEffects : IEffects` zapisuje zamiary w formacie dziennika infrastruktury (`MAIL ...`, `CHARGE ...`, `SAVE ...`) i udostępnia je metodą `Recorded()`. Niczego nie wysyła, nie obciąża i nie zapisuje.
2. W `ShadowBooking` usuń pole `_candidate`; zapamiętaj infrastrukturę w polu `_infra`. W `Book` przed wywołaniem legacy zapisz długość dziennika, a po nim pobierz nowe wpisy jako `legacyEffects`.
3. W bloku `try` utwórz nagrywarkę i przekaż ją świeżemu kandydatowi: `new NewBookingFlow(recorder).Book(request)`.
4. Dodaj prywatną metodę `Compare(what, legacyValues, candidateValues)`, która porównuje listy pozycja po pozycji i dopisuje rozbieżności do `_divergences`. Porównaj osobno `"wynik"` i `"efekty"`.

**Po (`RecordingEffects.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

/// <summary>
/// Nagrywa zamiary kandydata w formacie dziennika infrastruktury;
/// niczego nie wysyła, nie obciąża i nie zapisuje.
/// </summary>
public sealed class RecordingEffects : IEffects
{
    private readonly List<string> _recorded = [];

    public void SendMail(string to, string text)
    {
        _recorded.Add("MAIL " + to + ": " + text);
    }

    public void Charge(string card, Money amount)
    {
        _recorded.Add("CHARGE " + card + ": " + amount);
    }

    public void Save(string row)
    {
        _recorded.Add("SAVE " + row);
    }

    public IReadOnlyList<string> Recorded()
    {
        return _recorded.ToList();
    }
}
```

**Przed (`ShadowBooking.cs`):**

```csharp
public string Book(BookingRequest request)
{
    string result = _legacy.Book(request);
    try
    {
        string shadow = _candidate.Book(request);
        if (!shadow.Equals(result))
        {
            _divergences.Add("legacy: " + result + " | kandydat: " + shadow);
        }
    }
```

**Po (`ShadowBooking.cs`):**

```csharp
public sealed class ShadowBooking
{
    private readonly Infrastructure _infra;
    private readonly LegacyBookingFlow _legacy;
    private readonly List<string> _divergences = [];

    public ShadowBooking(Infrastructure infra)
    {
        _infra = infra;
        _legacy = new LegacyBookingFlow(infra);
    }

    public string Book(BookingRequest request)
    {
        int before = _infra.Log().Count;
        string result = _legacy.Book(request);
        IReadOnlyList<string> legacyEffects = _infra.Log().Skip(before).ToList();
        try
        {
            var recorder = new RecordingEffects();
            string shadow = new NewBookingFlow(recorder).Book(request);
            Compare("wynik", [result], [shadow]);
            Compare("efekty", legacyEffects, recorder.Recorded());
        }
        catch (Exception failure)
        {
            _divergences.Add("kandydat: " + failure.Message);
        }
        return result;
    }

    private void Compare(string what, IReadOnlyList<string> legacyValues, IReadOnlyList<string> candidateValues)
    {
        for (int i = 0; i < Math.Max(legacyValues.Count, candidateValues.Count); i++)
        {
            string legacyValue = i < legacyValues.Count ? legacyValues[i] : "-";
            string candidateValue = i < candidateValues.Count ? candidateValues[i] : "-";
            if (!legacyValue.Equals(candidateValue))
            {
                _divergences.Add(what + " legacy: " + legacyValue + " | kandydat: " + candidateValue);
            }
        }
    }

    public IReadOnlyList<string> Divergences()
    {
        return _divergences.ToList();
    }
}
```

**Uruchom:** test zielony; `Step2RecordsCandidateEffectsInsteadOfExecutingThem` - jeden mail, jedno obciążenie, a raport pokazuje rozbieżność w treści maila (kandydat pisze 50.00 zamiast 54.00).
**Co powiedzieć:** porównanie efektów znalazło błąd, którego porównanie wyniku nie widziało.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s04 1 2`

### Krok 3: Separate Query from Modifier - czysty plan

**Zmiany:**

1. Nowy plik `BookingPlan.cs`: rekord `BookingPlan(string Result, IReadOnlyList<BookingPlan.IEffect> Effects)` z zagnieżdżonym interfejsem `IEffect` (metody `Describe()` i `ApplyTo(IEffects port)`) oraz rekordami `Charge`, `Save` i `SendMail`.
2. Nowy plik `BookingPlanner.cs`: z `NewBookingFlow.Book` wydziel czyste obliczenie do metody `Plan` (Extract Method) i przenieś ją do nowej klasy `BookingPlanner` (Move Method) razem ze stałymi `Ticket2D` i `OnlineFee`. `Plan` zwraca `BookingPlan` z wynikiem i listą efektów jako danymi.
3. `NewBookingFlow` dostaje pole `private readonly BookingPlanner _planner = new();`, a `Book` woła `_planner.Plan(request)`, wykonuje każdy efekt planu na porcie (`effect.ApplyTo(_effects)`) i zwraca `plan.Result`.
4. W `ShadowBooking` dodaj pole kandydata `private readonly BookingPlanner _candidate = new();` (pole `NewBookingFlow` zniknęło już w kroku 2); w `try` porównaj `plan.Result` z wynikiem legacy, a opisy efektów (`Describe()`) z `legacyEffects`.
5. Plik `RecordingEffects.cs` znika: usuń klasę, nikt już jej nie używa.

**Po (`BookingPlan.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

/// <summary>
/// Wynik czystego obliczenia - odpowiedź dla klienta i lista efektów DO wykonania.
/// Efekty to dane: można je porównać, zalogować albo wykonać, ale plan sam niczego nie robi.
/// </summary>
public sealed record BookingPlan(string Result, IReadOnlyList<BookingPlan.IEffect> Effects)
{
    public interface IEffect
    {
        string Describe();

        void ApplyTo(IEffects port);
    }

    public sealed record Charge(string Card, Money Amount) : IEffect
    {
        public string Describe()
        {
            return "CHARGE " + Card + ": " + Amount;
        }

        public void ApplyTo(IEffects port)
        {
            port.Charge(Card, Amount);
        }
    }

    public sealed record Save(string Row) : IEffect
    {
        public string Describe()
        {
            return "SAVE " + Row;
        }

        public void ApplyTo(IEffects port)
        {
            port.Save(Row);
        }
    }

    public sealed record SendMail(string To, string Text) : IEffect
    {
        public string Describe()
        {
            return "MAIL " + To + ": " + Text;
        }

        public void ApplyTo(IEffects port)
        {
            port.SendMail(To, Text);
        }
    }
}
```

**Po (`BookingPlanner.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

/// <summary>
/// Separate Query from Modifier - czysta część nowej ścieżki. Nie ma dostępu do
/// żadnego portu efektów, więc w cieniu nie da się jej użyć "za mocno".
/// </summary>
public sealed class BookingPlanner
{
    private static readonly Money Ticket2D = Money.Of("25.00");
    private static readonly Money OnlineFee = Money.Of("2.00");

    public BookingPlan Plan(BookingRequest request)
    {
        Money tickets = Ticket2D.Times(request.Tickets);
        Money total = tickets.Plus(OnlineFee.Times(request.Tickets));
        return new BookingPlan("OK " + total,
        [
            new BookingPlan.Charge(request.Card, total),
            new BookingPlan.Save(request.Title + ";" + request.Email + ";"
                + request.Tickets + ";" + total),
            new BookingPlan.SendMail(request.Email,
                "Bilety " + request.Title + " x" + request.Tickets + ", zaplacono " + tickets),
        ]);
    }
}
```

**Przed (`NewBookingFlow.cs`, stan z kroku 1 - pełne `Book` w Po kroku 1):**

```csharp
private static readonly Money Ticket2D = Money.Of("25.00");
private static readonly Money OnlineFee = Money.Of("2.00");

private readonly IEffects _effects;
```

**Po (`NewBookingFlow.cs`, cały plik; `using Training.Workshop.Shared;` znika):**

```csharp
/// <summary>
/// Nowa ścieżka = plan (czysty) + wykonanie planu na porcie efektów.
/// Tylko ta klasa wykonuje efekty i używa jej wyłącznie ścieżka autorytatywna.
/// </summary>
public sealed class NewBookingFlow
{
    private readonly BookingPlanner _planner = new();
    private readonly IEffects _effects;

    public NewBookingFlow(IEffects effects)
    {
        _effects = effects;
    }

    public string Book(BookingRequest request)
    {
        BookingPlan plan = _planner.Plan(request);
        foreach (BookingPlan.IEffect effect in plan.Effects)
        {
            effect.ApplyTo(_effects);
        }
        return plan.Result;
    }
}
```

**Przed (`ShadowBooking.cs`, blok `try` w `Book`):**

```csharp
var recorder = new RecordingEffects();
string shadow = new NewBookingFlow(recorder).Book(request);
Compare("wynik", [result], [shadow]);
Compare("efekty", legacyEffects, recorder.Recorded());
```

**Po (`ShadowBooking.cs`, pole i blok `try` w `Book`):**

```csharp
private readonly BookingPlanner _candidate = new();
...
BookingPlan plan = _candidate.Plan(request);
Compare("wynik", [result], [plan.Result]);
IReadOnlyList<string> planned = plan.Effects.Select(effect => effect.Describe()).ToList();
Compare("efekty", legacyEffects, planned);
```

**Uruchom:** test zielony; `Step3ComparesAPurePlanAndNeverTouchesInfrastructure`.
**Co powiedzieć:** typ gwarantuje bezpieczeństwo: `BookingPlanner` nie ma dostępu do portu efektów, więc w cieniu nie da się go użyć "za mocno".
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s04 2 3`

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
**Namespace:** `Training.Workshop.M8.S05BoyScout` · **Test:** `scripts/warsztat.sh --lang cs test m8/s05` (`S05EquivalenceTest`, `S05SolutionTest`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `TicketPrinter.Print` i tak otwieramy dla nowej linii "Sala", a kod ma nazwy `s`, `d`, `x` i ręczne sklejanie listy miejsc. Najpierw pokazujemy antyprzykład "skoro już tu jestem", który po cichu zmienia wydruk, a potem robimy małą poprawę tylko w tej metodzie.

**Zasada:** Boy Scout Rule mówi: dotykany kod zostaw w nieco lepszym stanie - to heurystyka, nie licencja na przebudowę. Poprawa jest mała, lokalna, dotyczy kodu bieżącej zmiany i nie zmienia zachowania; zmiana reguły biznesowej pod etykietą sprzątania to nadużycie.

**Efekt:** Metoda ma czytelne nazwy, `string.Join`, `StringBuilder` i `PhoneLine`, a test równoważności potwierdza identyczny wydruk. Sortowanie miejsc czy małe litery w e-mailu mogą być dobrymi pomysłami, ale trafiają do osobnego commita jako świadoma zmiana zachowania.

**Różnica względem Javy:** data i godzina seansu są w wydruku formatowane jawnie (`yyyy-MM-dd` i `HH:mm` z `CultureInfo.InvariantCulture`) - to odpowiednik `LocalDate.toString()`/`LocalTime.toString()`, który w C# nie istnieje bez podania formatu. Antyprzykład sortuje miejsca porządkiem ordinalnym (`Order(StringComparer.Ordinal)`), tak jak `sorted()` w Javie, więc `A9, A10` staje się `A10, A9`.

### Co widzimy

`Start.TicketPrinter.Print` trzeba i tak otworzyć, bo w sprincie dochodzi linia "Sala". Kod ma nazwy `s`, `d`, `x`, konkatenację w pętli i ręczne sklejanie listy miejsc. Kusi, żeby "posprzątać wszystko".

```csharp
string x = "";
for (int i = 0; i < t.Seats.Count; i++)
{
    if (i > 0)
    {
        x = x + ", ";
    }
    x = x + t.Seats[i];
}
```

### Krok 1: nadużycie - "skoro już tu jestem"

**Zmiany:**

1. Tego kroku nie wykonujemy ręcznie - antyprzykład wstawiamy poleceniem `scripts/warsztat.sh --lang cs jump m8/s05 1`.
2. Obok dobrych ruchów (nazwa `ticket`, `StringBuilder`, `string.Join`) snapshot przemyca trzy zmiany zachowania: miejsca posortowane porządkiem ordinalnym, e-mail pisany małymi literami i brak linii `Tel: -`, gdy klient nie podał telefonu.
3. Kwota przechodzi przez `new Money((decimal)ticket.Total)` zamiast dotychczasowego jawnego formatowania z dwoma miejscami po przecinku; na górze pliku dochodzą dyrektywy `using System.Text` i `using Training.Workshop.Shared`.

**Przed:**

```csharp
string x = "";
for (int i = 0; i < t.Seats.Count; i++)
{
    if (i > 0)
    {
        x = x + ", ";
    }
    x = x + t.Seats[i];
}
s = s + "Miejsca: " + x + "\n";
s = s + "Klient: " + t.Email.Trim() + "\n";
```

**Po:** (cała metoda ze snapshotu `Step1`)

```csharp
public string Print(Ticket ticket)
{
    var text = new StringBuilder();
    text.Append("Film: ").Append(ticket.Title).Append('\n');
    text.Append("Seans: ").Append(ticket.Start.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture)).Append(' ')
        .Append(ticket.Start.ToString("HH:mm", CultureInfo.InvariantCulture)).Append('\n');
    IReadOnlyList<string> sortedSeats = ticket.Seats.Order(StringComparer.Ordinal).ToList();
    text.Append("Miejsca: ").Append(string.Join(", ", sortedSeats)).Append('\n');
    text.Append("Klient: ").Append(ticket.Email.Trim().ToLowerInvariant()).Append('\n');
    if (ticket.Phone != null)
    {
        text.Append("Tel: ").Append(ticket.Phone).Append('\n');
    }
    text.Append("Do zaplaty: ").Append(new Money((decimal)ticket.Total)).Append('\n');
    return text.ToString();
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m8/s05` - równoważność czerwona w trzech przypadkach (m.in. `A9, A10` staje się `A10, A9`). `S05SolutionTest.AbusiveCleanupChangesBehaviourInThreeCases` dokumentuje, które.
**Co powiedzieć:** każda z tych zmian może być dobrym pomysłem, ale to decyzje biznesowe, nie sprzątanie. Cofamy: `scripts/warsztat.sh --lang cs reset m8/s05`.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s05 0 1`

### Krok 2: poprawna, mała poprawa

**Zmiany:**

1. Parametr `t` dostaje nazwę `ticket`, a pomocnicze zmienne `s`, `d`, `x` znikają (Rename).
2. Ręczna pętla sklejająca listę miejsc zamienia się w `string.Join(", ", ticket.Seats)`.
3. Konkatenacja napisów zamienia się w jeden łańcuch wywołań `StringBuilder`.
4. Linia telefonu trafia do prywatnej metody `PhoneLine(Ticket)` zwracającej `"Tel: " + (ticket.Phone ?? "-")` (Extract Method).
5. Treść wydruku, kolejność linii i formaty zostają dokładnie takie same. Na górze pliku dochodzi dyrektywa `using System.Text`.

**Przed:** (ze `Start` - antyprzykład z kroku 1 cofnęliśmy)

```csharp
public string Print(Ticket t)
{
    string s = "";
    s = s + "Film: " + t.Title + "\n";
    string d = t.Start.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture) + " "
        + t.Start.ToString("HH:mm", CultureInfo.InvariantCulture);
    s = s + "Seans: " + d + "\n";
    string x = "";
    for (int i = 0; i < t.Seats.Count; i++)
    {
        if (i > 0)
        {
            x = x + ", ";
        }
        x = x + t.Seats[i];
    }
    s = s + "Miejsca: " + x + "\n";
    s = s + "Klient: " + t.Email.Trim() + "\n";
    if (t.Phone != null)
    {
        s = s + "Tel: " + t.Phone + "\n";
    }
    else
    {
        s = s + "Tel: -\n";
    }
    s = s + "Do zaplaty: " + t.Total.ToString("F2", CultureInfo.InvariantCulture) + "\n";
    return s;
}
```

**Po:**

```csharp
public string Print(Ticket ticket)
{
    return new StringBuilder()
        .Append("Film: ").Append(ticket.Title).Append('\n')
        .Append("Seans: ").Append(ticket.Start.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture)).Append(' ')
        .Append(ticket.Start.ToString("HH:mm", CultureInfo.InvariantCulture)).Append('\n')
        .Append("Miejsca: ").Append(string.Join(", ", ticket.Seats)).Append('\n')
        .Append("Klient: ").Append(ticket.Email.Trim()).Append('\n')
        .Append(PhoneLine(ticket)).Append('\n')
        .Append("Do zaplaty: ").Append(ticket.Total.ToString("F2", CultureInfo.InvariantCulture))
        .Append('\n')
        .ToString();
}

private static string PhoneLine(Ticket ticket)
{
    return "Tel: " + (ticket.Phone ?? "-");
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** tylko dotykana metoda, bez zmiany kontraktu, diff do przejrzenia w minutę. Nowa linia "Sala" to osobny commit (patrz s06).
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s05 0 2`

### Rozwiązanie i uzasadnienie

Boy Scout Rule to heurystyka: mała, lokalna, weryfikowalna poprawa w kodzie bieżącej zmiany. Test różnicowy (start kontra krok) jest bezstronnym arbitrem, czy "sprzątanie" nie zmieniło zachowania.

### Pułapki

- Zmiana zachowania pod etykietą refaktoryzacji.
- Masowe, automatyczne przeformatowanie całego pliku albo projektu razem z poprawką - recenzent nie znajdzie zmiany merytorycznej.
- "Sprzątanie" cudzego modułu bez uzgodnienia.

### Pytanie do sali

Posortowane miejsca są czytelniejsze. Jak wprowadzić tę zmianę uczciwie?

## Scena s06. Seria małych zmian gotowych do przeglądu

**Temat ze slajdów:** 8.3. Małe zestawy zmian: jedna intencja
**Namespace:** `Training.Workshop.M8.S06ReviewableSeries` · **Test:** `scripts/warsztat.sh --lang cs test m8/s06` (`S06EquivalenceTest`, `S06SolutionTest`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `PriceList.Price` ma dostać "Tani wtorek" (NORMAL -20% we wtorek), a zniżki są wplecione w jedną metodę i nie widzą daty. Zamiast jednego commita "porządki + tani wtorek" robimy serię: Extract Method, Change Signature, a dopiero potem nowa reguła.

**Zasada:** Dobry zestaw zmian ma jedną intencję, własny dowód i zielony build po integracji. Refaktoryzację oddziela się od zmiany funkcjonalnej, formatowanie od logiki, a diff automatyczny od ręcznego - najpierw ułatw zmianę, potem zrób łatwą zmianę.

**Efekt:** Dwa pierwsze commity dowodzi test równoważności, a trzeci świadomie zmienia zachowanie: test różnicowy pokazuje, że zmieniło się dokładnie 12 przypadków, wszystkie NORMAL we wtorek. Kosztem jest więcej commitów, ale recenzent sprawdza w każdym tylko jedną rzecz.

### Co widzimy

`Start.PriceList.Price` ma dostać promocję "Tani wtorek": bilet NORMAL -20% ceny bazowej we wtorek. Zniżki są wplecione w jedną metodę i zależą tylko od typu biletu, a nowa reguła potrzebuje daty. Pokusa: jeden commit "porządki + tani wtorek".

```csharp
decimal d;
if (q.Type.Equals("STUDENT"))
{
    d = p * 0.25m;
}
else if ...
```

### Krok 1: commit 1 - refaktoryzacja (Extract Method)

**Zmiany:**

1. Wybór ceny bazowej trafia do metody `BasePrice(string format)` zapisanej jako wyrażenie `switch` (Extract Method).
2. Wybór zniżki trafia do metody `DiscountPercent(string type)`, która zwraca procent zamiast kwoty (Extract Method).
3. Kwoty przechodzą z `decimal` na `Money` (`Money.Of("40.00")`, `price.Minus(...)`, `price.Plus(...)`); zmienna `q` zmienia nazwę na `query`, a `p` i `d` zastępują nazwane `@base` i `price`.

**Przed:**

```csharp
public Money Price(TicketQuery q)
{
    decimal p;
    if (q.Format.Equals("IMAX"))
    {
        p = 40.00m;
    }
    else if (q.Format.Equals("3D"))
    {
        p = 32.00m;
    }
    else
    {
        p = 25.00m;
    }
    decimal d;
    if (q.Type.Equals("STUDENT"))
    {
        d = p * 0.25m;
    }
    else if (q.Type.Equals("SENIOR"))
    {
        d = p * 0.30m;
    }
    else if (q.Type.Equals("CHILD"))
    {
        d = p * 0.40m;
    }
    else
    {
        d = 0m;
    }
    p = p - d;
    if (q.Start.Hour < 12)
    {
        p = p - 5.00m;
    }
    if (q.Row >= 10)
    {
        p = p + 10.00m;
    }
    return new Money(p);
}
```

**Po:**

```csharp
public Money Price(TicketQuery query)
{
    Money @base = BasePrice(query.Format);
    Money price = @base.Minus(@base.Percent(DiscountPercent(query.Type)));
    if (query.Start.Hour < 12)
    {
        price = price.Minus(Money.Of("5.00"));
    }
    if (query.Row >= 10)
    {
        price = price.Plus(Money.Of("10.00"));
    }
    return price;
}

private static Money BasePrice(string format) => format switch
{
    "IMAX" => Money.Of("40.00"),
    "3D" => Money.Of("32.00"),
    _ => Money.Of("25.00"),
};

private static int DiscountPercent(string type) => type switch
{
    "STUDENT" => 25,
    "SENIOR" => 30,
    "CHILD" => 40,
    _ => 0,
};
```

**Uruchom:** test zielony - równoważność na przypadkach, w tym wtorkowych.
**Co powiedzieć:** opis commita: "refaktoryzacja, bez zmiany zachowania, dowód: S06EquivalenceTest". Recenzent sprawdza tylko mechanikę.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s06 0 1`

### Krok 2: commit 2 - refaktoryzacja przygotowawcza (Change Signature)

**Zmiany:**

1. `DiscountPercent` zmienia sygnaturę (Change Signature): zamiast `string type` przyjmuje cały `TicketQuery query`, a wyrażenie `switch` przełącza się na `query.Type`.
2. Wywołanie w `Price` przekazuje `query` zamiast `query.Type`.

**Przed:**

```csharp
private static int DiscountPercent(string type) => type switch
{
    "STUDENT" => 25,
    "SENIOR" => 30,
    "CHILD" => 40,
    _ => 0,
};
```

**Po:**

```csharp
Money price = @base.Minus(@base.Percent(DiscountPercent(query)));
```

```csharp
private static int DiscountPercent(TicketQuery query) => query.Type switch
{
    "STUDENT" => 25,
    "SENIOR" => 30,
    "CHILD" => 40,
    _ => 0,
};
```

**Uruchom:** test zielony.
**Co powiedzieć:** "make the change easy, then make the easy change". Ten commit nadal nie zmienia zachowania.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s06 1 2`

### Krok 3: commit 3 - zmiana zachowania

**Zmiany:**

1. W ramieniu `_` wyrażenia `switch` zero zastępujemy warunkiem `IsCheapTuesday(query) ? CheapTuesdayPercent : 0`.
2. Powstaje prywatna metoda `IsCheapTuesday(TicketQuery)` sprawdzająca `query.Start.DayOfWeek == DayOfWeek.Tuesday` oraz stała `CheapTuesdayPercent = 20`.

**Przed:**

```csharp
private static int DiscountPercent(TicketQuery query) => query.Type switch
{
    "STUDENT" => 25,
    "SENIOR" => 30,
    "CHILD" => 40,
    _ => 0,
};
```

**Po:**

```csharp
private const int CheapTuesdayPercent = 20;

private static int DiscountPercent(TicketQuery query) => query.Type switch
{
    "STUDENT" => 25,
    "SENIOR" => 30,
    "CHILD" => 40,
    _ => IsCheapTuesday(query) ? CheapTuesdayPercent : 0,
};

private static bool IsCheapTuesday(TicketQuery query)
{
    return query.Start.DayOfWeek == DayOfWeek.Tuesday;
}
```

**Uruchom:** test zielony; `S06SolutionTest.CheapTuesdayGivesNormalTicketTwentyPercentOff` (2D wtorek 20.00) i `BehaviourChangeIsLimitedToNormalTicketsOnTuesday` - na siatce 336 przypadków zmieniło się dokładnie 12, wszystkie NORMAL we wtorek.
**Co powiedzieć:** diff to kilka linii. Test różnicowy commitu 2 kontra 3 mówi recenzentowi dokładnie, gdzie zmieniło się zachowanie.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s06 2 3`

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
**Namespace:** `Training.Workshop.M8.S07Adr` · **Test:** `scripts/warsztat.sh --lang cs test m8/s07` (`S07EquivalenceTest`, `S07SolutionTest`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** ADR-0007 mówi, że cennik nie zależy od `Notification` i nie używa `double`, a cennik w `Start` sam wysyła mail o rabacie grupowym i liczy w `double`. Cennik zaczyna zwracać `Quote` z informacją o rabacie, mail wysyła `BookingService`, a kwoty przechodzą na `Money`.

**Zasada:** ADR zapisuje decyzję o trwałym wpływie: kontekst, opcje, decyzję i konsekwencje - to dokument historyczny, którego się nie edytuje, tylko zastępuje nowym. Regułę z ADR warto uczynić wykonywalną, żeby build pilnował jej na co dzień. Nie pisze się ADR dla każdego Rename.

**Efekt:** `ArchitectureRules` zwraca pustą listę naruszeń, a maile i odpowiedzi są takie same jak przed zmianą. Reguła tekstowa ma swoje granice (pełna nazwa typu bez dyrektywy `using` albo refleksja ją ominą) i ADR opisuje to w konsekwencjach.

**Różnica względem Javy:** pakiety `pricing`/`notification` to w porcie podprzestrzenie nazw i katalogi `Pricing`/`Notification`. Reguła R1 szuka dyrektywy `using` (regex `^using .*\.Notification\b` zamiast `import ...notification.`), a ponieważ w C# dyrektywa `using` stoi w pierwszej linii pliku, naruszenie startu to `ADR-0007/R1 TicketPricing.cs:1`. Enum `Rule` z polami to klasa `ArchitectureRules.Rule` z instancjami statycznymi i listą `Values`. ADR mówi o przestrzeni nazw zamiast pakietu i o osobnym projekcie (assembly) zamiast modułu Maven.

### Co widzimy

Obok kodu sceny leży `ADR-0007-cennik-jako-czysty-modul.md` (status: Zaakceptowana) z dwiema regułami: **R1** przestrzeń nazw `Pricing` nie zależy od `Notification`, **R2** `Pricing` nie używa `double`. `ArchitectureRules` to wykonywalny model tych reguł. W `Start` cennik sam wysyła mail o rabacie grupowym i liczy w `double`:

```csharp
using Training.Workshop.M8.S07Adr.Start.Notification;
...
public double Total(string organizer, int tickets, double unitPrice)
{
    ...
    _mailer.GroupDiscountGranted(organizer, tickets);
```

### Krok 1: spełnienie R1 - wynik zamiast efektu

**Zmiany:**

1. Nowy plik `Pricing/Quote.cs`: rekord `Quote(double Total, bool GroupDiscount)` - wynik cennika niesie informację o rabacie zamiast efektu ubocznego.
2. `TicketPricing.Total` zmienia sygnaturę (Change Signature): traci parametr `organizer`, zwraca `Quote` zamiast `double`; warunek rabatu ląduje w zmiennej `groupDiscount`.
3. Z `TicketPricing` znikają pole `_mailer`, konstruktor i wywołanie `GroupDiscountGranted`; znika też dyrektywa `using ...Notification`.
4. `BookingService` tworzy `TicketPricing` bez argumentów i sam wysyła mail, gdy `quote.GroupDiscount` jest prawdziwe.

**Po (`Pricing/Quote.cs`, nowy plik):**

```csharp
/// <summary>Wynik cennika niesie informację o rabacie - zamiast efektu ubocznego mamy daną.</summary>
public sealed record Quote(double Total, bool GroupDiscount);
```

**Przed (`Pricing/TicketPricing.cs`):**

```csharp
using Training.Workshop.M8.S07Adr.Start.Notification;

public sealed class TicketPricing
{
    private readonly GroupMailer _mailer;

    public TicketPricing(GroupMailer mailer)
    {
        _mailer = mailer;
    }

    public double Total(string organizer, int tickets, double unitPrice)
    {
        double sum = unitPrice * tickets;
        if (tickets >= 10)
        {
            sum = sum - sum * 0.10;
            _mailer.GroupDiscountGranted(organizer, tickets);
        }
        return Math.Floor(sum * 100 + 0.5) / 100.0;
    }
}
```

**Po (`Pricing/TicketPricing.cs`):**

```csharp
public sealed class TicketPricing
{
    public Quote Total(int tickets, double unitPrice)
    {
        double sum = unitPrice * tickets;
        bool groupDiscount = tickets >= 10;
        if (groupDiscount)
        {
            sum = sum - sum * 0.10;
        }
        return new Quote(Math.Floor(sum * 100 + 0.5) / 100.0, groupDiscount);
    }
}
```

**Przed (`BookingService.cs`):**

```csharp
private readonly GroupMailer _mailer;
private readonly TicketPricing _pricing;

public BookingService()
{
    _mailer = new GroupMailer();
    _pricing = new TicketPricing(_mailer);
}

public string Book(string organizer, int tickets, string format)
{
    double unitPrice = format switch
    {
        "IMAX" => 40.00,
        "3D" => 32.00,
        _ => 25.00,
    };
    double total = _pricing.Total(organizer, tickets, unitPrice);
    return "DO ZAPLATY " + total.ToString("F2", CultureInfo.InvariantCulture);
}
```

**Po (`BookingService.cs`):**

```csharp
private readonly GroupMailer _mailer = new();
private readonly TicketPricing _pricing = new();

public string Book(string organizer, int tickets, string format)
{
    double unitPrice = format switch
    {
        "IMAX" => 40.00,
        "3D" => 32.00,
        _ => 25.00,
    };
    Quote quote = _pricing.Total(tickets, unitPrice);
    if (quote.GroupDiscount)
    {
        _mailer.GroupDiscountGranted(organizer, tickets);
    }
    return "DO ZAPLATY " + quote.Total.ToString("F2", CultureInfo.InvariantCulture);
}
```

**Uruchom:** test zielony; `Step1RemovesDependencyOnNotification` - zostało tylko naruszenie `ADR-0007/R2`.
**Co powiedzieć:** naruszenie w teście prowadzi wprost do identyfikatora decyzji i jej uzasadnienia.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s07 0 1`

### Krok 2: spełnienie R2 - Money

**Zmiany:**

1. W `Quote` i `TicketPricing` typ kwot zmienia się z `double` na `Money` - build wskazuje pozostałe miejsca do poprawy.
2. Obliczenia przechodzą na metody `Money`: `unitPrice.Times(tickets)` i `sum.Minus(sum.Percent(...))`; ręczne zaokrąglanie `Math.Floor(sum * 100 + 0.5) / 100.0` znika.
3. Próg `10` i procent `10` stają się stałymi `GroupSize` i `GroupDiscountPercent` (Introduce Constant).
4. `BookingService` wybiera cenę jednostkową jako `Money` (`Money.Of("25.00")` itd.) i skleja odpowiedź wprost z `quote.Total` - `Money` sam drukuje dwie cyfry po kropce.
5. W `Quote.cs`, `TicketPricing.cs` i `BookingService.cs` dochodzi dyrektywa `using Training.Workshop.Shared` (tam leży `Money`); z `BookingService.cs` znika `using System.Globalization`.

**Przed (`Pricing/TicketPricing.cs`):**

```csharp
public Quote Total(int tickets, double unitPrice)
{
    double sum = unitPrice * tickets;
    bool groupDiscount = tickets >= 10;
    if (groupDiscount)
    {
        sum = sum - sum * 0.10;
    }
    return new Quote(Math.Floor(sum * 100 + 0.5) / 100.0, groupDiscount);
}
```

**Po (`Pricing/TicketPricing.cs`):**

```csharp
public sealed class TicketPricing
{
    private const int GroupSize = 10;
    private const int GroupDiscountPercent = 10;

    public Quote Total(int tickets, Money unitPrice)
    {
        Money sum = unitPrice.Times(tickets);
        bool groupDiscount = tickets >= GroupSize;
        if (groupDiscount)
        {
            sum = sum.Minus(sum.Percent(GroupDiscountPercent));
        }
        return new Quote(sum, groupDiscount);
    }
}
```

**Po (`Pricing/Quote.cs`):**

```csharp
public sealed record Quote(Money Total, bool GroupDiscount);
```

**Przed (`BookingService.cs`):**

```csharp
public string Book(string organizer, int tickets, string format)
{
    double unitPrice = format switch
    {
        "IMAX" => 40.00,
        "3D" => 32.00,
        _ => 25.00,
    };
    Quote quote = _pricing.Total(tickets, unitPrice);
    if (quote.GroupDiscount)
    {
        _mailer.GroupDiscountGranted(organizer, tickets);
    }
    return "DO ZAPLATY " + quote.Total.ToString("F2", CultureInfo.InvariantCulture);
}
```

**Po (`BookingService.cs`):**

```csharp
public string Book(string organizer, int tickets, string format)
{
    Money unitPrice = format switch
    {
        "IMAX" => Money.Of("40.00"),
        "3D" => Money.Of("32.00"),
        _ => Money.Of("25.00"),
    };
    Quote quote = _pricing.Total(tickets, unitPrice);
    if (quote.GroupDiscount)
    {
        _mailer.GroupDiscountGranted(organizer, tickets);
    }
    return "DO ZAPLATY " + quote.Total;
}
```

**Uruchom:** test zielony; `Step2CompliesWithTheDecision` - pusta lista naruszeń.
**Co powiedzieć:** moduł jest zgodny z decyzją, a test pilnuje, żeby tak zostało.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s07 1 2`

### Rozwiązanie i uzasadnienie

ADR opisuje kontekst, opcje i konsekwencje (historia), a `ArchitectureRules` sprawdza regułę w każdym buildzie. `AdrDocumentsEveryExecutableRule` pilnuje, żeby każda reguła w kodzie miała opis w ADR.

### Pułapki

- ADR dla każdego Rename - dokumentuje się decyzje o trwałym wpływie.
- Edycja zaakceptowanego ADR zamiast nowego zapisu, który go zastępuje.
- Reguła tekstowa ma granice: pełna nazwa typu bez dyrektywy `using` (`Training.Workshop...Notification.GroupMailer`) albo refleksja ją ominą (opisane w "Konsekwencjach").

### Pytanie do sali

Co zrobić, gdy zespół chce złamać R2 dla jednego przypadku (np. statystyk)? Wyjątek w teście czy nowy ADR?

## Scena s08. Bramka kompilatora - nullable i ostrzeżenia jako błędy

**Temat ze slajdów:** 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka
**Namespace:** `Training.Workshop.M8.S08CompilerGate` · **Test:** `scripts/warsztat.sh --lang cs test m8/s08` (`S08EquivalenceTest`, `S08SolutionTest`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** Kod `Start` nie przechodzi bramki Roslyn z włączonym nullable, wszystkimi falami ostrzeżeń i ostrzeżeniami jako błędami: kolekcje niegeneryczne z rzutowaniami w `SeatMap`, przestarzałe `PriceTable.BasePrice(int)` i celowy przelot w `switch` zapisany przez `goto case`. Usuwamy ostrzeżenia po jednej przyczynie na krok: typy generyczne, nowe przeciążenie, switch expression.

**Zasada:** Bramka kompilatora traktuje ostrzeżenia jak błędy i zwraca strukturalną diagnostykę, więc test może wymagać zera ostrzeżeń albo braku nowych. W dużym legacy nie włącza się jej nagle: najpierw stan bazowy, potem "brak nowych naruszeń" i stopniowa redukcja, a tłumienie tylko wąskie i uzasadnione.

**Efekt:** Bramka przechodzi z zerem ostrzeżeń, a raport działa tak samo, z intencją "IMAX ma też Dolby" zapisaną wprost w `switch`. Przestarzała metoda zostaje w `PriceTable`, dopóki ktoś może ją wołać spoza repozytorium.

**Różnica względem Javy:** zamiast `javax.tools` z `--release 25 -Xlint:all -Werror` bramka kompiluje pliki wariantu w pamięci przez Roslyn (`CSharpCompilation`): `NullableContextOptions.Enable`, `warningLevel: 9999` (wszystkie fale ostrzeżeń, odpowiednik `-Xlint:all`) i `ReportDiagnostic.Error` (ostrzeżenia jako błędy, odpowiednik `-Werror`), z tymi samymi globalnymi `using` co `ImplicitUsings` w projekcie. Kategorią ostrzeżenia jest identyfikator Roslyn (`CS8602`), a nie nazwa kategorii `-Xlint`. Zapachy są przełożone na C#: surowe typy i `unchecked` to niegeneryczne `Hashtable`/`ArrayList` z rzutowaniami (CS8600, CS8602), `deprecation` to `[Obsolete]` (CS0618), a ponieważ C# zabrania niejawnego przelotu między `case`, zamierzony przelot jest zapisany jako `goto case 2;`, za którym został martwy `break;` (CS0162, kod nieosiągalny).

### Co widzimy

`CompilerGate.Check` kompiluje wszystkie pliki wariantu i zwraca `Result(Passed, Warnings)` ze strukturalną diagnostyką (identyfikator, plik, linia). Kod `Start` nie przechodzi: `SeatMap` na `Hashtable` i `ArrayList` z rzutowaniami (CS8600, CS8602), `OccupancyReport` woła przestarzałe `PriceTable.BasePrice(int)` (CS0618) i celowo przelatuje z IMAX do 3D przez `goto case`, zostawiając nieosiągalny `break` (CS0162). Test startu: kategorie `["CS0162", "CS0618", "CS8600", "CS8602"]`.

```csharp
private readonly Hashtable _seatsByRow = new();
...
ArrayList seats = (ArrayList)_seatsByRow[row];
...
case 3:
    features = features + "duzy ekran, ";
    goto case 2;
    break;
case 2:
    features = features + "dzwiek Dolby";
    break;
```

Build całego projektu ma `TreatWarningsAsErrors`, więc plik `M8/S08CompilerGate/.editorconfig` wyłącza te cztery identyfikatory tylko dla `Start/` i `Step1..3/` (odpowiednik tego, że Maven nie kompiluje tej sceny z `-Werror`). Plik leży na poziomie sceny, bo `jump`/`reset` kasują i odtwarzają katalog `Start`. `CompilerGate` go nie czyta - bramką jest test sceny.

### Krok 1: typy generyczne

**Zmiany:**

1. W `SeatMap` pole `_seatsByRow` zmienia typ z `Hashtable` na `SortedDictionary<int, List<string>>`.
2. W `Take` zmienna `row` staje się `int`, a listę miejsc pobieramy przez `TryGetValue` zamiast indeksu z rzutowaniem; `new ArrayList()` zamienia się w `[]`.
3. `TakenPerRow` iteruje po parach słownika - rzutowania `(int)` i `(ArrayList)` znikają.
4. Dyrektywa `using System.Collections` znika.

**Przed (`SeatMap.cs`):**

```csharp
using System.Collections;
using System.Globalization;

public sealed class SeatMap
{
    private readonly Hashtable _seatsByRow = new();

    public void Take(string seat)
    {
        object row = int.Parse(seat.Substring(1), CultureInfo.InvariantCulture);
        ArrayList seats = (ArrayList)_seatsByRow[row];
        if (seats == null)
        {
            seats = new ArrayList();
            _seatsByRow[row] = seats;
        }
        seats.Add(seat);
    }

    public IReadOnlyDictionary<int, int> TakenPerRow()
    {
        var result = new SortedDictionary<int, int>();
        foreach (object row in _seatsByRow.Keys)
        {
            result[(int)row] = ((ArrayList)_seatsByRow[row]).Count;
        }
        return result;
    }
}
```

**Po (`SeatMap.cs`):**

```csharp
using System.Globalization;

public sealed class SeatMap
{
    private readonly SortedDictionary<int, List<string>> _seatsByRow = new();

    public void Take(string seat)
    {
        int row = int.Parse(seat.Substring(1), CultureInfo.InvariantCulture);
        if (!_seatsByRow.TryGetValue(row, out List<string>? seats))
        {
            seats = [];
            _seatsByRow[row] = seats;
        }
        seats.Add(seat);
    }

    public IReadOnlyDictionary<int, int> TakenPerRow()
    {
        var result = new SortedDictionary<int, int>();
        foreach (var (row, seats) in _seatsByRow)
        {
            result[row] = seats.Count;
        }
        return result;
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m8/s08` - zostają kategorie `CS0162`, `CS0618`.
**Co powiedzieć:** jedna przyczyna ostrzeżeń na krok - łatwy przegląd, łatwe wycofanie. Znane typy elementów to także koniec rzutowań, na których analiza nullable nie mogła nic udowodnić.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s08 0 1`

### Krok 2: nowe API zamiast przestarzałego

**Zmiany:**

1. W `OccupancyReport.Describe` w instrukcji `return` argument wywołania zmienia się z `format` na istniejącą już zmienną `name` - wywołanie trafia do nowego przeciążenia `PriceTable.BasePrice(string)` zamiast przestarzałego `BasePrice(int)`.
2. `PriceTable` zostaje bez zmian - przestarzała metoda czeka, aż przestanie mieć klientów.

**Przed:**

```csharp
string name = format == 3 ? "IMAX" : format == 2 ? "3D" : "2D";
return name + " [" + features + "], cena " + PriceTable.BasePrice(format)
    + " zl, zajete: " + Show(map.TakenPerRow());
```

**Po:**

```csharp
return name + " [" + features + "], cena " + PriceTable.BasePrice(name)
    + " zl, zajete: " + Show(map.TakenPerRow());
```

**Uruchom:** test zielony; zostaje tylko `[CS0162] OccupancyReport.cs:17` (`WarningsPointToFileAndLine`).
**Co powiedzieć:** przestarzałą metodę usuniemy dopiero, gdy nikt jej nie woła - także poza repozytorium.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s08 1 2`

### Krok 3: switch expression

**Zmiany:**

1. W `Describe` instrukcja `switch` z `goto case` i martwym `break` zamienia się w wyrażenie `switch` przypisane do `features`.
2. Przelot zapisujemy wprost: ramię `3 => "duzy ekran, dzwiek Dolby"` zawiera pełny opis IMAX; ramiona `2` i `_` zostają jak były.

**Przed:**

```csharp
string features = "";
switch (format)
{
    case 3:
        features = features + "duzy ekran, ";
        goto case 2;
        break;
    case 2:
        features = features + "dzwiek Dolby";
        break;
    default:
        features = "standard";
        break;
}
```

**Po:**

```csharp
string features = format switch
{
    3 => "duzy ekran, dzwiek Dolby",
    2 => "dzwiek Dolby",
    _ => "standard",
};
```

**Uruchom:** test zielony; `Step3PassesTheGate` - zero ostrzeżeń, bramka z ostrzeżeniami jako błędami przechodzi.
**Co powiedzieć:** intencja "IMAX ma też Dolby" jest teraz w kodzie, a nie w skoku `goto case` i kolejności `case`.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s08 2 3`

### Rozwiązanie i uzasadnienie

Bramka zwraca strukturalne wyniki, więc test może wymagać "zero ostrzeżeń" albo "nie więcej niż stan bazowy". Ciekawostka z implementacji: javac z `-Werror` przerywa po fazie z pierwszym ostrzeżeniem i wersja Java potrzebuje drugiego przebiegu, żeby zebrać pełną listę. Roslyn z ostrzeżeniami jako błędami raportuje wszystko w jednym przebiegu (`Emit` daje i werdykt, i pełną diagnostykę), więc `CompilerGate` kompiluje raz.

### Pułapki

- Nagłe włączenie `TreatWarningsAsErrors` w dużym legacy blokuje zespół - najpierw stan bazowy i "brak nowych naruszeń".
- `<NoWarn>` w `.csproj` albo `#pragma warning disable` bez numeru na całym pliku zamiast wąskiego wyłączenia z uzasadnieniem (tu: `.editorconfig` tylko dla wariantów sceny, z komentarzem dlaczego).
- `TargetFramework` i `LangVersion` w `.csproj` nie kontrolują, którym SDK buduje CI - wersję SDK przypina `global.json`.

### Pytanie do sali

Jak wprowadzić tę bramkę w projekcie z 3000 ostrzeżeń, nie blokując nikogo od jutra?

## Scena s09. Codemod na API kompilatora Roslyn

**Temat ze slajdów:** 8.5. Każde narzędzie dowodzi czegoś innego
**Namespace:** `Training.Workshop.M8.S09Codemod` · **Test:** `scripts/warsztat.sh --lang cs test m8/s09`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `BookCallCodemod` migruje wywołania przestarzałego `Book(..., bool, bool)` wyrażeniem regularnym, które trafia w komentarz i w `HotelService`, a gubi wywołanie rozbite na trzy linie. Zastępujemy regex wyszukiwaniem po drzewie składni Roslyn, przepisujemy argumenty na drzewie (`CSharpSyntaxRewriter`), a na końcu dopasowujemy wywołania po typach (`SemanticModel`).

**Zasada:** Codemod (receptura automatyczna) to powtarzalna transformacja wielu miejsc naraz; oparty na składni i typach jest bezpieczniejszy od regexa, ale automatyzacja zwiększa też zasięg błędu receptury. Recepturę sprawdzają testy `before`/`after`, kompilacja wyniku i test idempotencji.

**Efekt:** Codemod migruje tylko wywołania rozwiązane do przestarzałej `Cinema.BookingService.Book`, wynik kompiluje się bez ostrzeżeń, a drugie uruchomienie niczego nie zmienia. Kosztem jest sporo kodu narzędziowego, więc przy kilku miejscach szybsze bywa Change Signature w IDE.

**Różnica względem Javy:** zamiast Compiler Tree API (`JavacTask`, `TreeScanner`, `Trees`) codemod używa Roslyn: `CSharpSyntaxTree` i `InvocationExpressionSyntax` do wyszukiwania, `CSharpSyntaxRewriter` do przepisania (podmiana węzłów argumentów z zachowaniem formatowania, czyli trivia, zamiast edycji tekstu po pozycjach od końca pliku) i `SemanticModel.GetSymbolInfo` do dopasowania po typach. Próbka projektu jest przepisana na C#; nowe typy `Channel` i `Glasses` leżą w przestrzeni `Cinema.Options`, żeby codemod nadal musiał dopisać dyrektywę `using` (sam `using Cinema;` nie obejmuje podprzestrzeni). Nawiasy klamrowe w osobnych liniach zmieniają numery linii: wywołania to 13, 19-21 i 26, komentarz 18 (w Javie 11, 16-18, 22 i 15).

### Co widzimy

`SampleProject.Api` zawiera API kina z przestarzałym (`[Obsolete]`) `Book(..., bool web, bool ownGlasses)` i nowym `Book(..., Channel, Glasses)`, łudząco podobne `HotelService.Book(..., bool, bool)`, a `SampleProject.TicketDesk` to klient z trzema wywołaniami: w jednej linii (13), rozbite na trzy linie (19-21) i hotelowe (26), plus komentarz ze starym przykładem (18). `Start.BookCallCodemod` to "grep i zamień":

```csharp
private static readonly Regex OldCall = new(@"\bBook\(.*,\s*(true|false)\s*,\s*\w+\s*\)");
```

Test pokazuje: regex znajduje linie 13, 18, 26 - trafia w komentarz i hotel, a gubi wywołanie wielolinijkowe.

### Krok 1: wyszukiwanie przez AST

**Zmiany:**

1. Metoda `FindLines` przestaje dzielić tekst na linie. Zamiast tego parsuje źródło Roslynem (`CSharpSyntaxTree.ParseText`) i wybiera z drzewa składni wszystkie węzły `InvocationExpressionSyntax`.
2. Warunek z wyrażenia regularnego zastępuje metoda `LooksLikeOldBook`: wywołanie na obiekcie, nazwa `Book`, dokładnie sześć argumentów.
3. Numer linii bierze się z pozycji węzła w drzewie (`GetLocation().GetLineSpan()`), więc wywołanie rozbite na kilka linii ma jeden numer - linię, w której się zaczyna.
4. Metoda `Rewrite` na razie się nie zmienia i nadal podmienia tekst.

**Przed (`BookCallCodemod.cs`):**

```csharp
private static readonly Regex OldCall = new(@"\bBook\(.*,\s*(true|false)\s*,\s*\w+\s*\)");

public IReadOnlyList<int> FindLines(string source)
{
    var lines = new List<int>();
    string[] text = source.Split('\n');
    for (int i = 0; i < text.Length; i++)
    {
        if (OldCall.IsMatch(text[i]))
        {
            lines.Add(i + 1);
        }
    }
    return lines;
}
```

**Po (`BookCallCodemod.cs`):**

```csharp
public IReadOnlyList<int> FindLines(string source)
{
    CompilationUnitSyntax unit = CSharpSyntaxTree.ParseText(source).GetCompilationUnitRoot();
    return unit.DescendantNodes()
        .OfType<InvocationExpressionSyntax>()
        .Where(LooksLikeOldBook)
        .Select(call => call.GetLocation().GetLineSpan().StartLinePosition.Line + 1)
        .ToList();
}

/// <summary>Składnia: metoda o nazwie Book z sześcioma argumentami. Typu odbiorcy nie znamy.</summary>
private static bool LooksLikeOldBook(InvocationExpressionSyntax call)
{
    return call.Expression is MemberAccessExpressionSyntax select
        && select.Name.Identifier.ValueText == "Book"
        && call.ArgumentList.Arguments.Count == 6;
}
```

(konstruktor i metoda `Rewrite` bez zmian)

**Uruchom:** test zielony; `Step1AstSearchFindsRealCallsIncludingMultilineOne` - linie 13, 19, 26.
**Co powiedzieć:** parser widzi wywołania metod, a nie tekst. Linia 26 to jednak nadal hotel, bo sama składnia nie mówi, jakiego typu jest obiekt, na którym wołamy `Book`.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s09 0 1`

### Krok 2: przepisanie na drzewie składni

**Zmiany:**

1. Wyszukiwanie wywołań przenosimy do metody `Parse`, która zwraca rekord `Parsed` z drzewem i listą wywołań. Korzystają z niej `FindLines` i `Rewrite`.
2. `Rewrite` nie podmienia już tekstu wzorcem. Przepuszcza drzewo przez klasę `BookCallRewriter : CSharpSyntaxRewriter`, która w znalezionych wywołaniach wymienia dokładnie piąty i szósty argument.
3. Metoda `Migrate` zamienia literał `true` albo `false` na stałą wyliczenia, a każde inne wyrażenie na operator warunkowy, na przykład `own ? Glasses.Own : Glasses.Rented`. Formatowanie wokół argumentu (trivia) zostaje zachowane.
4. Metoda `WithUsing` dopisuje `using Cinema.Options;` za ostatnią dyrektywą `using`, jeśli jeszcze jej nie ma.

**Przed (`BookCallCodemod.cs`):**

```csharp
public IReadOnlyList<int> FindLines(string source)
{
    CompilationUnitSyntax unit = CSharpSyntaxTree.ParseText(source).GetCompilationUnitRoot();
    return unit.DescendantNodes()
        .OfType<InvocationExpressionSyntax>()
        .Where(LooksLikeOldBook)
        .Select(call => call.GetLocation().GetLineSpan().StartLinePosition.Line + 1)
        .ToList();
}

public string Rewrite(string source)
{
    return source
        .Replace(", true, true)", ", Channel.Web, Glasses.Own)")
        .Replace(", true, false)", ", Channel.Web, Glasses.Rented)")
        .Replace(", false, true)", ", Channel.BoxOffice, Glasses.Own)")
        .Replace(", false, false)", ", Channel.BoxOffice, Glasses.Rented)")
        .Replace("using Cinema;", "using Cinema;\nusing Cinema.Options;");
}
```

**Po (`BookCallCodemod.cs` - typy pomocnicze):**

```csharp
private const string NewTypesNamespace = "Cinema.Options";

private sealed record Parsed(CompilationUnitSyntax Unit, IReadOnlyList<InvocationExpressionSyntax> Calls);
```

**Po (`BookCallCodemod.cs` - metody publiczne):**

```csharp
public IReadOnlyList<int> FindLines(string source)
{
    return Parse(source).Calls
        .Select(call => call.GetLocation().GetLineSpan().StartLinePosition.Line + 1)
        .ToList();
}

public string Rewrite(string source)
{
    Parsed parsed = Parse(source);
    if (parsed.Calls.Count == 0)
    {
        return source;
    }
    var rewriter = new BookCallRewriter(parsed.Calls);
    var unit = (CompilationUnitSyntax)rewriter.Visit(parsed.Unit);
    return WithUsing(unit).ToFullString();
}
```

**Po (`BookCallCodemod.cs` - przepisanie argumentów i importów):**

```csharp
/// <summary>Dopisuje using dla nowych typów (Channel, Glasses) za ostatnią dyrektywą using, jeśli go brakuje.</summary>
private static CompilationUnitSyntax WithUsing(CompilationUnitSyntax unit)
{
    if (unit.Usings.Any(directive => directive.Name?.ToString() == NewTypesNamespace))
    {
        return unit;
    }
    UsingDirectiveSyntax directive = SyntaxFactory.ParseCompilationUnit("using " + NewTypesNamespace + ";\n").Usings[0];
    return unit.AddUsings(directive);
}

/// <summary>
/// Podmienia dokładnie dwa ostatnie argumenty wskazanych wywołań (literał -&gt; stała enum,
/// wyrażenie -&gt; operator warunkowy), zachowując formatowanie (trivia) reszty pliku.
/// </summary>
private sealed class BookCallRewriter(IReadOnlyList<InvocationExpressionSyntax> calls) : CSharpSyntaxRewriter
{
    public override SyntaxNode? VisitInvocationExpression(InvocationExpressionSyntax node)
    {
        var visited = (InvocationExpressionSyntax)base.VisitInvocationExpression(node)!;
        if (!calls.Contains(node))
        {
            return visited;
        }
        SeparatedSyntaxList<ArgumentSyntax> args = visited.ArgumentList.Arguments;
        args = args.Replace(args[4], Migrate(args[4], "Channel.Web", "Channel.BoxOffice"));
        args = args.Replace(args[5], Migrate(args[5], "Glasses.Own", "Glasses.Rented"));
        return visited.WithArgumentList(visited.ArgumentList.WithArguments(args));
    }

    private static ArgumentSyntax Migrate(ArgumentSyntax arg, string ifTrue, string ifFalse)
    {
        ExpressionSyntax expression = arg.Expression;
        string text;
        if (expression.IsKind(SyntaxKind.TrueLiteralExpression) || expression.IsKind(SyntaxKind.FalseLiteralExpression))
        {
            text = expression.IsKind(SyntaxKind.TrueLiteralExpression) ? ifTrue : ifFalse;
        }
        else
        {
            string original = expression.WithoutTrivia().ToString();
            bool simple = expression is IdentifierNameSyntax or MemberAccessExpressionSyntax
                or InvocationExpressionSyntax;
            text = (simple ? original : "(" + original + ")") + " ? " + ifTrue + " : " + ifFalse;
        }
        return arg.WithExpression(SyntaxFactory.ParseExpression(text).WithTriviaFrom(expression));
    }
}
```

**Po (`BookCallCodemod.cs` - wyszukiwanie wywołań):**

```csharp
private static Parsed Parse(string source)
{
    CompilationUnitSyntax unit = CSharpSyntaxTree.ParseText(source).GetCompilationUnitRoot();
    List<InvocationExpressionSyntax> calls = unit.DescendantNodes()
        .OfType<InvocationExpressionSyntax>()
        .Where(LooksLikeOldBook)
        .ToList();
    return new Parsed(unit, calls);
}
```

(konstruktor i metoda `LooksLikeOldBook` bez zmian)

**Uruchom:** test zielony; `Step2SyntacticRewriteBreaksTheHotelCallAndIsNotIdempotent` - wywołanie hotelowe zostało "zmigrowane" i kod się nie kompiluje, a drugie uruchomienie psuje już zmigrowane wywołania (dalej mają nazwę `Book` i sześć argumentów).
**Co powiedzieć:** automatyzacja zwiększa zasięg zmiany, a więc także zasięg błędu w recepturze. Jeden zły warunek psuje od razu wszystkie pasujące miejsca, tutaj wywołanie hotelu.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s09 1 2`

### Krok 3: dopasowanie po typach

**Zmiany:**

1. Konstruktor zapamiętuje źródła projektu (`projectSources`), które wcześniej ignorował. Bez nich kompilator nie zna typów `BookingService` i `HotelService`.
2. Metodę `Parse` zastępuje `Analyze`. Buduje kompilację z migrowanego pliku i źródeł projektu (`CSharpCompilation.Create`) i dla każdego wywołania pyta model semantyczny, do której metody ono prowadzi (`GetSymbolInfo`).
3. Warunek składniowy `LooksLikeOldBook` zastępuje `IsOldBook`: metoda nazywa się `Book`, jest oznaczona jako przestarzała i należy do `Cinema.BookingService`. Hotel nie spełnia tego warunku, podobnie jak wywołania już zmigrowane.
4. Metoda `LoadPlatformReferences` dołącza biblioteki .NET, bez których kompilacja nie rozwiązałaby typów systemowych.

**Przed (`BookCallCodemod.cs`):**

```csharp
/// <summary>Źródła projektu (API) - samo parsowanie składni ich nie potrzebuje.</summary>
public BookCallCodemod(IReadOnlyList<string> projectSources)
{
}

private static Parsed Parse(string source)
{
    CompilationUnitSyntax unit = CSharpSyntaxTree.ParseText(source).GetCompilationUnitRoot();
    List<InvocationExpressionSyntax> calls = unit.DescendantNodes()
        .OfType<InvocationExpressionSyntax>()
        .Where(LooksLikeOldBook)
        .ToList();
    return new Parsed(unit, calls);
}

/// <summary>Składnia: metoda o nazwie Book z sześcioma argumentami. Typu odbiorcy nie znamy.</summary>
private static bool LooksLikeOldBook(InvocationExpressionSyntax call)
{
    return call.Expression is MemberAccessExpressionSyntax select
        && select.Name.Identifier.ValueText == "Book"
        && call.ArgumentList.Arguments.Count == 6;
}
```

**Po (`BookCallCodemod.cs` - pola i konstruktor):**

```csharp
private const string OldApiOwner = "Cinema.BookingService";
private const string NewTypesNamespace = "Cinema.Options";

private static readonly Lazy<ImmutableArray<MetadataReference>> References = new(LoadPlatformReferences);

private sealed record Analyzed(CompilationUnitSyntax Unit, IReadOnlyList<InvocationExpressionSyntax> Calls);

private readonly IReadOnlyList<string> _projectSources;

public BookCallCodemod(IReadOnlyList<string> projectSources)
{
    _projectSources = projectSources.ToList();
}
```

**Po (`BookCallCodemod.cs` - analiza i dopasowanie po typach):**

```csharp
private Analyzed Analyze(string source)
{
    SyntaxTree tree = CSharpSyntaxTree.ParseText(source);
    CSharpCompilation compilation = CSharpCompilation.Create(
        "Codemod",
        [.. _projectSources.Select(api => CSharpSyntaxTree.ParseText(api)), tree],
        References.Value,
        new CSharpCompilationOptions(OutputKind.DynamicallyLinkedLibrary));
    SemanticModel model = compilation.GetSemanticModel(tree);
    CompilationUnitSyntax unit = tree.GetCompilationUnitRoot();
    List<InvocationExpressionSyntax> calls = unit.DescendantNodes()
        .OfType<InvocationExpressionSyntax>()
        .Where(call => model.GetSymbolInfo(call).Symbol is IMethodSymbol method && IsOldBook(method))
        .ToList();
    return new Analyzed(unit, calls);
}

/// <summary>Typy: przestarzała metoda Book zadeklarowana w Cinema.BookingService.</summary>
private static bool IsOldBook(IMethodSymbol method)
{
    return method.Name == "Book"
        && method.GetAttributes().Any(a => a.AttributeClass?.ToDisplayString() == "System.ObsoleteAttribute")
        && method.ContainingType.ToDisplayString() == OldApiOwner;
}
```

**Po (`BookCallCodemod.cs` - metody pomocnicze):**

```csharp
private static ImmutableArray<MetadataReference> LoadPlatformReferences()
{
    string trustedAssemblies = AppContext.GetData("TRUSTED_PLATFORM_ASSEMBLIES") as string
        ?? throw new InvalidOperationException("brak bibliotek platformy - uruchom na .NET");
    return
    [
        .. trustedAssemblies
            .Split(Path.PathSeparator, StringSplitOptions.RemoveEmptyEntries)
            .Where(path => Path.GetFileName(path).StartsWith("System.", StringComparison.Ordinal)
                || Path.GetFileName(path) is "mscorlib.dll" or "netstandard.dll")
            .Select(path => MetadataReference.CreateFromFile(path)),
    ];
}
```

(przepisywanie argumentów i dyrektyw `using` jest takie samo jak w kroku 2, tylko dostaje wynik `Analyze` zamiast `Parse`)

**Uruchom:** test zielony; wynik identyczny z oczekiwanym `Migrated`, kompiluje się bez ostrzeżeń (oryginał daje dwa razy `WARNING CS0618`), a drugie uruchomienie niczego nie zmienia.
**Co powiedzieć:** receptura opiera się na typach, ma test `before/after` na próbce i test idempotencji. Tak działają poprawki (code fix) analizatorów Roslyn uruchamiane hurtowo w IDE albo przez `dotnet format`, a w świecie Javy OpenRewrite.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s09 2 3`

### Rozwiązanie i uzasadnienie

Codemod ma trzy dowody: znajduje dokładnie właściwe miejsca, wynik się kompiluje bez użycia przestarzałego API, a ponowne uruchomienie jest bezpieczne. Diff z codemodu idzie do osobnego commita niż zmiany ręczne.

### Pułapki

- Regex na kodzie źródłowym: komentarze, stringi, wywołania wielolinijkowe, przeciążenia.
- Brak testu idempotencji - receptura uruchomiona drugi raz w CI psuje kod.
- Dyrektywy `using` dopisane "gdzieś" (w wyniku `using Cinema.Options;` stoi za `using Hotel;`) - kolejność poprawi Code Cleanup albo `dotnet format`, ale w osobnym commicie.

### Pytanie do sali

Kiedy codemod się opłaca, a kiedy szybciej jest poprawić 12 miejsc ręcznie z pomocą Change Signature w IDE?

## Scena s10. Minimalna bramka jakości jako kod

**Temat ze slajdów:** 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka
**Namespace:** `Training.Workshop.M8.S10QualityGate` · **Test:** `scripts/warsztat.sh --lang cs test m8/s10` (`S10EquivalenceTest`, `S10SolutionTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `QualityGate` w `Start` to lista kontrolna w komentarzu dokumentacyjnym i metoda, która zawsze zwraca pustą listę, więc przepuszcza brudną próbkę. Zamieniamy listę na cztery wykonywalne sprawdzenia: skan TODO i wydruków na konsolę, ostrzeżenia kompilatora, przybliżenie pokrycia i uruchomienie testów.

**Zasada:** Minimalna bramka jakości łączy kilka niezależnych sygnałów, bo każde narzędzie dowodzi czegoś innego. Wynik ma być deterministyczny i wskazywać miejsce, a bramka potrzebuje właściciela i nie może dawać fałszywych alarmów - inaczej zespół ją wyłączy.

**Efekt:** Bramka zgłasza problemy `Sample/Dirty`, zatrzymuje nieprzechodzący test z `Sample/Broken` i przepuszcza `Sample/Clean`. Sprawdzenie pokrycia to tylko przybliżenie ("czy jakiś test w ogóle woła metodę") i nie zastępuje pomiaru coverlet.

**Różnica względem Javy:** próbki `Sample/Clean`, `Sample/Dirty` i ich testy (`Sample/{Clean,Dirty,Broken}/PriceTableTest.cs` w projekcie testów) nie wchodzą do kompilacji projektu (`<Compile Remove>` w obu plikach `.csproj`) - bramka czyta je przez `SourceFiles` i kompiluje sama, Roslynem w pamięci. Skutek: testy próbek nie są uruchamiane przez xUnit (w Javie to zwykłe testy JUnit), uruchamia je tylko bramka z kroku 4. Skan szuka `Console.Write`/`Console.Error` zamiast `System.out`/`System.err`, a "surowy typ" z Javy to niegeneryczna `ArrayList` w polu, którego nikt nie przypisuje - kompilator zgłasza dla niego CS0649 i CS8618 zamiast dwóch `compiler.warn.raw.class.use`. Fikstura broken ma własny atrybut `Test` i wyjątek `AssertionException` (w Javie `AssertionError`). Z tego powodu `scripts/warsztat.sh --lang cs test m2` liczy 150 testów, a wersja Java 153: trzy testy JUnit próbek `sample/clean` i `sample/dirty` w C# uruchamia tylko bramka.

### Co widzimy

`Start.QualityGate` to lista kontrolna w komentarzu `<summary>` i metoda `Evaluate`, która zawsze zwraca pustą listę - przepuszcza próbkę `Sample/Dirty` (TODO, `Console.WriteLine`, niegeneryczna kolekcja, metody bez testu). Bramka działa na `GateInput`: katalog źródeł domeny, plik testu, kluczowa klasa i pełna nazwa klasy testowej.

```csharp
public IReadOnlyList<string> Evaluate(GateInput input)
{
    return [];
}
```

### Krok 1: skan źródeł - TODO i Console

**Zmiany:**

1. W `QualityGate` powstaje prywatna metoda `ScanSources(GateInput, List<string>)`: czyta każdy plik `.cs` z katalogu źródeł i dla linii z `TODO`/`FIXME` albo `Console.Write`/`Console.Error` dodaje wynik z nazwą pliku i numerem linii.
2. Pomocnicza metoda `CSharpFiles(string)` zwraca posortowaną listę plików `.cs` katalogu.
3. `Evaluate` zamiast zwracać pustą listę tworzy listę `findings`, woła `ScanSources` i zwraca wyniki.

**Przed:**

```csharp
public IReadOnlyList<string> Evaluate(GateInput input)
{
    return [];
}
```

**Po:**

```csharp
public IReadOnlyList<string> Evaluate(GateInput input)
{
    var findings = new List<string>();
    ScanSources(input, findings);
    return findings;
}

/// <summary>TODO/FIXME i wydruki na konsolę w źródłach domeny.</summary>
private static void ScanSources(GateInput input, List<string> findings)
{
    foreach (string file in CSharpFiles(input.Sources))
    {
        string[] lines = File.ReadAllLines(file);
        for (int i = 0; i < lines.Length; i++)
        {
            string line = lines[i];
            string where = Path.GetFileName(file) + ":" + (i + 1);
            if (line.Contains("TODO") || line.Contains("FIXME"))
            {
                findings.Add("TODO " + where);
            }
            if (line.Contains("Console.Write") || line.Contains("Console.Error"))
            {
                findings.Add("Console " + where);
            }
        }
    }
}

private static IReadOnlyList<string> CSharpFiles(string dir)
{
    return Directory.GetFiles(dir)
        .Where(f => f.EndsWith(".cs", StringComparison.Ordinal))
        .Order(StringComparer.Ordinal)
        .ToList();
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m8/s10` - `TODO PriceTable.cs:15`, `Console PriceTable.cs:26`.
**Co powiedzieć:** tanie, deterministyczne, z pozycją - od tego zaczynamy.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s10 0 1`

### Krok 2: ostrzeżenia kompilatora

**Zmiany:**

1. Powstają metody `CompileSources(GateInput, List<string>)` i `Compile(...)`: Roslyn kompiluje w pamięci pliki źródeł z włączonym nullable i `warningLevel: 9999`, z tymi samymi globalnymi `using` co `ImplicitUsings` w projekcie.
2. Każde ostrzeżenie i błąd w źródłach daje wynik w formacie `kompilator Plik.cs:linia IDENTYFIKATOR`.
3. Dochodzą pola pomocnicze: stała `ImplicitUsings`, `ParseOptions` i leniwie ładowane referencje platformy (`LoadPlatformReferences`).
4. `Evaluate` woła `CompileSources` przed `ScanSources`.
5. Na górze pliku dochodzą dyrektywy `using System.Collections.Immutable`, `using Microsoft.CodeAnalysis` i `using Microsoft.CodeAnalysis.CSharp`.

**Przed:**

```csharp
public IReadOnlyList<string> Evaluate(GateInput input)
{
    var findings = new List<string>();
    ScanSources(input, findings);
    return findings;
}
```

**Po:**

```csharp
/// <summary>Te same globalne dyrektywy using, które SDK dodaje przy ImplicitUsings (jak w projekcie).</summary>
private const string ImplicitUsings = """
    global using System;
    global using System.Collections.Generic;
    global using System.IO;
    global using System.Linq;
    global using System.Net.Http;
    global using System.Threading;
    global using System.Threading.Tasks;
    """;

private static readonly CSharpParseOptions ParseOptions = new(LanguageVersion.Latest);

private static readonly Lazy<ImmutableArray<MetadataReference>> PlatformReferences = new(LoadPlatformReferences);

public IReadOnlyList<string> Evaluate(GateInput input)
{
    var findings = new List<string>();
    CompileSources(input, findings);
    ScanSources(input, findings);
    return findings;
}

/// <summary>Kompilacja źródeł domeny (nullable, wszystkie fale ostrzeżeń); każde ostrzeżenie to wynik bramki.</summary>
private static void CompileSources(GateInput input, List<string> findings)
{
    CSharpCompilation compilation = Compile(CSharpFiles(input.Sources), PlatformReferences.Value);
    IEnumerable<Diagnostic> problems = compilation.GetDiagnostics()
        .Where(d => d.Severity is DiagnosticSeverity.Warning or DiagnosticSeverity.Error && d.Location.IsInSource)
        .OrderBy(d => d.Location.SourceTree!.FilePath, StringComparer.Ordinal)
        .ThenBy(d => d.Location.SourceSpan.Start)
        .ThenBy(d => d.Id, StringComparer.Ordinal);
    foreach (Diagnostic d in problems)
    {
        findings.Add("kompilator " + Path.GetFileName(d.Location.SourceTree!.FilePath) + ":"
            + (d.Location.GetLineSpan().StartLinePosition.Line + 1) + " " + d.Id);
    }
}

private static CSharpCompilation Compile(IEnumerable<string> files, IEnumerable<MetadataReference> references)
{
    List<SyntaxTree> trees = files
        .Select(file => CSharpSyntaxTree.ParseText(File.ReadAllText(file), ParseOptions, path: file))
        .ToList();
    trees.Add(CSharpSyntaxTree.ParseText(ImplicitUsings, ParseOptions, path: "GlobalUsings.g.cs"));
    return CSharpCompilation.Create(
        "QualityGate",
        trees,
        references,
        new CSharpCompilationOptions(
            OutputKind.DynamicallyLinkedLibrary,
            nullableContextOptions: NullableContextOptions.Enable,
            warningLevel: 9999));
}

private static ImmutableArray<MetadataReference> LoadPlatformReferences()
{
    string trustedAssemblies = AppContext.GetData("TRUSTED_PLATFORM_ASSEMBLIES") as string
        ?? throw new InvalidOperationException("brak bibliotek platformy - uruchom na .NET");
    return
    [
        .. trustedAssemblies
            .Split(Path.PathSeparator, StringSplitOptions.RemoveEmptyEntries)
            .Where(path => Path.GetFileName(path).StartsWith("System.", StringComparison.Ordinal)
                || Path.GetFileName(path) is "mscorlib.dll" or "netstandard.dll")
            .Select(path => MetadataReference.CreateFromFile(path)),
    ];
}
```

**Uruchom:** test zielony; dochodzą dwa wyniki: `kompilator PriceTable.cs:11 CS0649` (pole nigdy nie jest przypisane) i `kompilator PriceTable.cs:11 CS8618` (pole nie dopuszcza null, a konstruktor go nie ustawia).
**Co powiedzieć:** to ta sama idea co w s08, tu jako jeden z kilku sygnałów bramki.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s10 1 2`

### Krok 3: pokrycie kluczowej klasy (przybliżenie)

**Zmiany:**

1. Powstaje metoda `CheckCoverage(GateInput, List<string>)`: wyrażenie regularne `PublicMethod` wyszukuje publiczne metody kluczowej klasy, a bramka sprawdza, czy tekst testu zawiera wywołanie `.Nazwa(`.
2. Metoda bez wywołania w teście daje wynik `pokrycie Klasa.Metoda bez testu`.
3. `Evaluate` woła `CheckCoverage` po `ScanSources`.
4. Na górze pliku dochodzi dyrektywa `using System.Text.RegularExpressions`.

**Przed:**

```csharp
public IReadOnlyList<string> Evaluate(GateInput input)
{
    var findings = new List<string>();
    CompileSources(input, findings);
    ScanSources(input, findings);
    return findings;
}
```

**Po:**

```csharp
private static readonly Regex PublicMethod =
    new(@"public\s+(?:static\s+)?[\w<>\[\],?]+\s+(\w+)\s*\(");

public IReadOnlyList<string> Evaluate(GateInput input)
{
    var findings = new List<string>();
    CompileSources(input, findings);
    ScanSources(input, findings);
    CheckCoverage(input, findings);
    return findings;
}

/// <summary>Przybliżenie pokrycia: publiczna metoda kluczowej klasy musi być wywołana w jej teście.</summary>
private static void CheckCoverage(GateInput input, List<string> findings)
{
    string source = File.ReadAllText(Path.Combine(input.Sources, input.KeyClass + ".cs"));
    string test = File.ReadAllText(input.TestSource);
    foreach (Match method in PublicMethod.Matches(source))
    {
        if (!test.Contains("." + method.Groups[1].Value + "("))
        {
            findings.Add("pokrycie " + input.KeyClass + "." + method.Groups[1].Value + " bez testu");
        }
    }
}
```

**Uruchom:** test zielony; `VipSurcharge` i `LookupCount` bez testu.
**Co powiedzieć:** to nie zastępuje pomiaru pokrycia (`dotnet test --collect:"XPlat Code Coverage"` - pakiet `coverlet.collector` jest w projekcie testów), ale łapie metodę, której żaden test nawet nie woła.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s10 2 3`

### Krok 4: testy zielone

**Zmiany:**

1. Powstaje metoda `RunTests(GateInput, List<string>)`: Roslyn kompiluje domenę razem z plikiem testu, zestaw trafia do zwalnianego `AssemblyLoadContext`, a refleksja uruchamia metody z atrybutem o nazwie `Fact` albo `Test`.
2. Każda porażka (`TargetInvocationException`) daje wynik `test Klasa.Metoda nie przechodzi: TypWyjatku`; nieudana kompilacja zestawu testowego też jest wynikiem.
3. Pomocnicza metoda `TestReferences()` dokłada do referencji platformy zestawy załadowane w bieżącym procesie.
4. `Evaluate` woła `RunTests` jako pierwszy punkt listy.
5. Na górze pliku dochodzą dyrektywy `using System.Reflection` i `using System.Runtime.Loader`.

**Przed:**

```csharp
public IReadOnlyList<string> Evaluate(GateInput input)
{
    var findings = new List<string>();
    CompileSources(input, findings);
    ScanSources(input, findings);
    CheckCoverage(input, findings);
    return findings;
}
```

**Po:**

```csharp
public IReadOnlyList<string> Evaluate(GateInput input)
{
    var findings = new List<string>();
    RunTests(input, findings);
    CompileSources(input, findings);
    ScanSources(input, findings);
    CheckCoverage(input, findings);
    return findings;
}

/// <summary>
/// Kompiluje domenę razem z plikiem testu i uruchamia metody oznaczone atrybutem o nazwie
/// Fact albo Test (xUnit albo dowolny inny). Zestaw testowy ładowany jest do osobnego,
/// zwalnianego kontekstu (AssemblyLoadContext).
/// </summary>
private static void RunTests(GateInput input, List<string> findings)
{
    CSharpCompilation compilation = Compile(
        [.. CSharpFiles(input.Sources), input.TestSource], TestReferences());
    using var image = new MemoryStream();
    if (!compilation.Emit(image).Success)
    {
        findings.Add("test " + input.TestClass + " nie da się uruchomić: błędy kompilacji");
        return;
    }
    image.Position = 0;
    var context = new AssemblyLoadContext("QualityGate", isCollectible: true);
    try
    {
        Type? type = context.LoadFromStream(image).GetType(input.TestClass);
        if (type is null)
        {
            findings.Add("test " + input.TestClass + " nie da się uruchomić: brak klasy");
            return;
        }
        IEnumerable<MethodInfo> tests = type
            .GetMethods(BindingFlags.Instance | BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.DeclaredOnly)
            .Where(m => m.GetCustomAttributes().Any(a => a.GetType().Name is "FactAttribute" or "TestAttribute"))
            .OrderBy(m => m.Name, StringComparer.Ordinal);
        foreach (MethodInfo test in tests)
        {
            try
            {
                test.Invoke(Activator.CreateInstance(type, nonPublic: true), null);
            }
            catch (TargetInvocationException failure)
            {
                findings.Add("test " + type.Name + "." + test.Name + " nie przechodzi: "
                    + failure.InnerException?.GetType().Name);
            }
        }
    }
    finally
    {
        context.Unload();
    }
}

/// <summary>Biblioteki platformy i zestawy załadowane w bieżącym procesie (np. xUnit dla testów próbek).</summary>
private static IEnumerable<MetadataReference> TestReferences()
{
    IEnumerable<string> loaded = AppDomain.CurrentDomain.GetAssemblies()
        .Where(assembly => !assembly.IsDynamic && assembly.Location.Length > 0)
        .Select(assembly => assembly.Location);
    return PlatformReferences.Value
        .OfType<PortableExecutableReference>()
        .Select(reference => reference.FilePath!)
        .Concat(loaded)
        .Distinct(StringComparer.Ordinal)
        .Select(path => MetadataReference.CreateFromFile(path));
}
```

**Uruchom:** test zielony; `Step4AddsGreenTestsAndCatchesAFailingOne` - fikstura `Sample/Broken` (celowo nie xUnit, żeby nie psuć buildu) daje wynik `test PriceTableTest.VipSurchargeStartsAtRowNine nie przechodzi: AssertionException`.
**Co powiedzieć:** lista kontrolna jest w całości wykonywalna i ma ten sam wynik u każdego.
**Snapshot:** `Step4/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s10 3 4`

### Rozwiązanie i uzasadnienie

Bramka łączy kilka niezależnych sygnałów. `S10EquivalenceTest` pilnuje drugiej strony: czysta próbka przechodzi każdą wersję bramki (wynik `[]`, brak fałszywych alarmów).

### Pułapki

- Bramka, która nic nie sprawdza, a daje zielony znaczek.
- Przybliżenie pokrycia potraktowane jak pomiar.
- Bramka bez właściciela - każdy fałszywy alarm kończy się jej wyłączeniem.

### Pytanie do sali

Które z tych czterech sprawdzeń uruchomilibyście lokalnie przed commitem, a które tylko w CI?

## Scena s11. Jawna polityka wdrożenia etapowego

**Temat ze slajdów:** 8.6. Wdrożenie etapowe to jawna polityka
**Namespace:** `Training.Workshop.M8.S11StagedRollout` · **Test:** `scripts/warsztat.sh --lang cs test m8/s11`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `CheckoutRouter` wdraża nowy proces płatności przez stałą w kodzie i testerów wpisanych w `if`, bez etapów i bez wyłącznika. Zamieniamy to na rekord `RolloutPolicy` z procentem ruchu, deterministycznym koszykiem klienta i wyłącznikiem awaryjnym.

**Zasada:** Wdrożenie etapowe to jawna, testowana polityka: populacja, deterministyczny podział klientów, wyjątki i wyłącznik, a o zwiększeniu ekspozycji decydują z góry ustalone kryteria. Podział ma być stabilny - ten sam klient zawsze na tej samej ścieżce - więc bez losowania i bez `GetHashCode` obiektu.

**Efekt:** Z dotychczasowymi ustawieniami router kieruje klientów tak samo jak `Start`, procent da się zwiększać bez wyrzucania nikogo, a kill switch wycofuje zmianę bez nowego wydania. Świadomie zmienia się jedno zachowanie: e-mail jest normalizowany, a start porównywał go dosłownie.

**Różnica względem Javy:** CRC32 nie ma w bibliotece standardowej .NET (wymaga pakietu `System.IO.Hashing`), więc koszyk liczymy ze SHA-256 (`SHA256.HashData`, pierwsze 4 bajty big-endian modulo 100) - to nadal stabilny skrót. `string.GetHashCode()` w .NET jest losowany przy każdym starcie procesu, więc tu byłby błędem nawet bardziej oczywistym niż w Javie. Stała `NEW_CHECKOUT` to `internal static readonly bool NewCheckout` (`const` dałby ostrzeżenie o nieosiągalnym kodzie, a przy `TreatWarningsAsErrors` błąd). Walidacja procentu siedzi w inicjalizatorze właściwości rekordu pozycyjnego, a `Set.copyOf` to `ToHashSet()` wystawione jako `IReadOnlySet<string>`.

### Co widzimy

`Start.CheckoutRouter` wdraża nowy proces płatności "na flagę": stała w kodzie (zmiana = nowe wydanie), testerzy wpisani w `if`, brak etapów i wyłącznika awaryjnego.

```csharp
internal static readonly bool NewCheckout = false;

public bool UseNewCheckout(string email)
{
    if (NewCheckout)
    {
        return true;
    }
    return email.Equals("anna@kino.pl") || email.Equals("jan@kino.pl");
}
```

### Krok 1: polityka jako wartość

**Zmiany:**

1. Powstaje rekord `RolloutPolicy` z dwiema wartościami: flagą `Enabled` i listą testerów `AllowList`. Wydzielamy ten typ ręcznie, bo flaga i adresy są stałymi w kodzie, a nie parametrami metody, więc automatyczne Introduce Parameter Object tu nie zadziała.
2. Warunek z `UseNewCheckout` przenosi się do metody `Allows` polityki.
3. Fabryka `Current` tworzy politykę z dotychczasowymi ustawieniami: flaga wyłączona i ci sami dwaj testerzy.
4. `CheckoutRouter` dostaje politykę w konstruktorze i tylko ją pyta. Konstruktor bez parametrów używa `RolloutPolicy.Current()`, więc zachowanie się nie zmienia.

**Przed (`CheckoutRouter.cs`):**

```csharp
internal static readonly bool NewCheckout = false;

public bool UseNewCheckout(string email)
{
    if (NewCheckout)
    {
        return true;
    }
    return email.Equals("anna@kino.pl") || email.Equals("jan@kino.pl");
}
```

**Po (`CheckoutRouter.cs`):**

```csharp
private readonly RolloutPolicy _policy;

public CheckoutRouter()
    : this(RolloutPolicy.Current())
{
}

public CheckoutRouter(RolloutPolicy policy)
{
    _policy = policy;
}

public bool UseNewCheckout(string email)
{
    return _policy.Allows(email);
}
```

**Po (`RolloutPolicy.cs` - nowy typ):**

```csharp
public sealed record RolloutPolicy(bool Enabled, IReadOnlySet<string> AllowList)
{
    public IReadOnlySet<string> AllowList { get; } = AllowList.ToHashSet();

    /// <summary>Dotychczasowe ustawienia produkcyjne - te same, co stała i if w starym kodzie.</summary>
    public static RolloutPolicy Current()
    {
        return new RolloutPolicy(false, new HashSet<string> { "anna@kino.pl", "jan@kino.pl" });
    }

    public bool Allows(string email)
    {
        return Enabled || AllowList.Contains(email);
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m8/s11` - równoważność dla dotychczasowych ustawień.
**Co powiedzieć:** politykę da się teraz podać z zewnątrz, przetestować i obejrzeć w przeglądzie kodu. Wartości domyślne nadal siedzą w `Current`, a odczyt z pliku czy serwera konfiguracji to osobny krok.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s11 0 1`

### Krok 2: deterministyczny podział klientów

**Zmiany:**

1. W `RolloutPolicy` flagę `Enabled` zastępuje liczba `Percent` (Change Signature, ⌘F6, na konstruktorze głównym rekordu albo ręcznie). Dawne `false` to teraz 0, a konstruktor odrzuca wartości spoza zakresu 0-100.
2. Nowa metoda `Bucket` przypisuje klientowi stały koszyk od 0 do 99: liczy SHA-256 z adresu e-mail i bierze resztę z dzielenia przez 100.
3. `Allows` wpuszcza testerów z listy oraz klientów, których koszyk jest mniejszy niż `Percent`.
4. Metoda `Normalize` usuwa spacje z brzegów adresu i zamienia go na małe litery, żeby różne zapisy tego samego adresu dawały ten sam wynik.

**Przed (`RolloutPolicy.cs`):**

```csharp
public sealed record RolloutPolicy(bool Enabled, IReadOnlySet<string> AllowList)
{
    public IReadOnlySet<string> AllowList { get; } = AllowList.ToHashSet();

    /// <summary>Dotychczasowe ustawienia produkcyjne - te same, co stała i if w starym kodzie.</summary>
    public static RolloutPolicy Current()
    {
        return new RolloutPolicy(false, new HashSet<string> { "anna@kino.pl", "jan@kino.pl" });
    }

    public bool Allows(string email)
    {
        return Enabled || AllowList.Contains(email);
    }
}
```

**Po (`RolloutPolicy.cs`):**

```csharp
public sealed record RolloutPolicy(int Percent, IReadOnlySet<string> AllowList)
{
    public int Percent { get; } = Percent is >= 0 and <= 100
        ? Percent
        : throw new ArgumentException("Procent spoza 0-100: " + Percent);

    public IReadOnlySet<string> AllowList { get; } = AllowList.ToHashSet();

    /// <summary>Dotychczasowe ustawienia produkcyjne: 0% ruchu + testerzy.</summary>
    public static RolloutPolicy Current()
    {
        return new RolloutPolicy(0, new HashSet<string> { "anna@kino.pl", "jan@kino.pl" });
    }

    public bool Allows(string email)
    {
        return AllowList.Contains(Normalize(email)) || Bucket(email) < Percent;
    }

    /// <summary>
    /// Koszyk 0-99 - stabilny między restartami i maszynami (nie string.GetHashCode, który w .NET
    /// jest losowany przy każdym starcie procesu, i nie losowanie).
    /// </summary>
    public static int Bucket(string email)
    {
        byte[] hash = SHA256.HashData(Encoding.UTF8.GetBytes(Normalize(email)));
        return (int)(BinaryPrimitives.ReadUInt32BigEndian(hash) % 100);
    }

    private static string Normalize(string email)
    {
        return email.Trim().ToLowerInvariant();
    }
}
```

(`CheckoutRouter` bez zmian)

**Uruchom:** test zielony; `SameCustomerAlwaysGetsTheSamePath`, `PercentOfCustomersIsRoughlyRespected`, `IncreasingPercentNeverRemovesAnyone`.
**Co powiedzieć:** skrót jest stabilny: to nie jest `GetHashCode` ani losowanie. Ten sam klient zawsze trafia na tę samą ścieżkę, a zwiększenie procentu nikogo z nowej ścieżki nie wyrzuca. Uwaga: normalizacja adresu to świadoma zmiana zachowania, bo start porównywał adresy dosłownie (`StartComparesEmailLiterally`).
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s11 1 2`

### Krok 3: wyłącznik awaryjny

**Zmiany:**

1. `RolloutPolicy` dostaje trzecią wartość, `KillSwitch` (Change Signature, ⌘F6, albo ręcznie).
2. `Allows` sprawdza wyłącznik jako pierwszy i od razu zwraca `false`. Wyłącznik wygrywa więc i z procentem, i z listą testerów.
3. W `Current` wyłącznik jest nieaktywny, więc dotychczasowe ustawienia działają bez zmian.

**Przed (`RolloutPolicy.cs`):**

```csharp
public sealed record RolloutPolicy(int Percent, IReadOnlySet<string> AllowList)
{
    public int Percent { get; } = Percent is >= 0 and <= 100
        ? Percent
        : throw new ArgumentException("Procent spoza 0-100: " + Percent);

    public IReadOnlySet<string> AllowList { get; } = AllowList.ToHashSet();

    /// <summary>Dotychczasowe ustawienia produkcyjne: 0% ruchu + testerzy.</summary>
    public static RolloutPolicy Current()
    {
        return new RolloutPolicy(0, new HashSet<string> { "anna@kino.pl", "jan@kino.pl" });
    }

    public bool Allows(string email)
    {
        return AllowList.Contains(Normalize(email)) || Bucket(email) < Percent;
    }

}
```

**Po (`RolloutPolicy.cs`):**

```csharp
public sealed record RolloutPolicy(int Percent, IReadOnlySet<string> AllowList, bool KillSwitch)
{
    public int Percent { get; } = Percent is >= 0 and <= 100
        ? Percent
        : throw new ArgumentException("Procent spoza 0-100: " + Percent);

    public IReadOnlySet<string> AllowList { get; } = AllowList.ToHashSet();

    /// <summary>Dotychczasowe ustawienia produkcyjne: 0% ruchu + testerzy, wyłącznik nieaktywny.</summary>
    public static RolloutPolicy Current()
    {
        return new RolloutPolicy(0, new HashSet<string> { "anna@kino.pl", "jan@kino.pl" }, false);
    }

    public bool Allows(string email)
    {
        if (KillSwitch)
        {
            return false;
        }
        return AllowList.Contains(Normalize(email)) || Bucket(email) < Percent;
    }

}
```

(metody `Bucket` i `Normalize` oraz `CheckoutRouter` bez zmian)

**Uruchom:** test zielony; `KillSwitchOverridesPercentAndAllowList`.
**Co powiedzieć:** wyłącznik awaryjny (kill switch) ma pierwszeństwo nawet przed testerami, bo służy do natychmiastowego wycofania zmiany bez nowego wydania. Warunkiem jest to, że jego wartość przychodzi z konfiguracji, a nie z kodu.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s11 2 3`

### Rozwiązanie i uzasadnienie

Polityka wdrożenia to kod z testami: populacja, deterministyczny podział, wyjątki i wyłącznik. Decyzję o zwiększeniu procentu (ADVANCE / HOLD / ROLLBACK) podejmuje się na podstawie metryk i z góry ustalonych kryteriów, a nie wewnątrz tej klasy.

### Pułapki

- Losowanie przy każdym żądaniu - klient przeskakuje między ścieżkami.
- `string.GetHashCode()` - w .NET inny po każdym restarcie procesu, a do tego ujemny wynik z `%` daje ujemne koszyki.
- Flaga bez właściciela i terminu usunięcia.

### Pytanie do sali

Kill switch wyłącza nowy proces płatności. Co z zamówieniami, które są w trakcie płatności w nowym procesie?

## Scena s12. Expand and contract - format danych rezerwacji

**Temat ze slajdów:** 8.6. Zmiana danych: rozszerz i zwęź (Expand and Contract)
**Namespace:** `Training.Workshop.M8.S12ExpandContract` · **Test:** `scripts/warsztat.sh --lang cs test m8/s12`
**Czas:** ~15 min

### W skrócie

**Co robimy:** Repozytorium rezerwacji zna tylko format csv, a zapis nowego formatu w tej samej kolumnie uniemożliwiłby wycofanie wydania. Przechodzimy na kolumnę `Payload` w czterech krokach: podwójny zapis, odczyt z fallbackiem, backfill starych wierszy i contract.

**Zasada:** Expand and contract migruje dane tak, żeby w oknie wycofania stara wersja kodu czytała to, co zapisała nowa: najpierw rozszerzamy (nowe pole, podwójny zapis), potem przełączamy odczyt i uzupełniamy stare dane, a stary format usuwamy na końcu. Flaga ani wycofanie wdrożonej wersji aplikacji nie cofną danych zapisanych w niezgodnym formacie.

**Efekt:** Repozytorium pisze i czyta tylko wersjonowany `Payload`, a w kodzie nie ma już odwołań do starego formatu - migracja jest zamknięta. Ceną jest zamknięcie okna wycofania: po contract stara wersja nie widzi nowych danych, więc ten krok robi się dopiero, gdy powrót nie będzie potrzebny.

**Różnica względem Javy:** `Optional<Booking>` to `Booking?` (brak wiersza to `null`, w testach `Assert.Null`). Rekord `Booking` ma własne `Equals`/`GetHashCode`, bo rekord C# porównywałby listę miejsc po referencji, a klasy formatów z prywatnym konstruktorem to `static class`.

### Co widzimy

`BookingTable` ma starą kolumnę `Csv` i nową, pustą kolumnę `Payload` (migracja schematu "expand" już zrobiona). `Start.BookingRepository` zna tylko csv: `B1;anna@kino.pl;A5,A10;84.00`. Zapisanie nowego formatu "w miejscu" do tej samej kolumny uniemożliwiłoby wycofanie wydania.

```csharp
public void Save(Booking booking)
{
    _table.Put(booking.Id, new BookingTable.Row(CsvBookingFormat.Write(booking), null));
}
```

### Krok 1: expand + dual write

**Zmiany:**

1. Powstaje klasa `BookingPayloadFormat` z nowym, wersjonowanym formatem, na przykład `v2|id=B1|email=anna@kino.pl|seats=A5 A10|total=84.00`. Każde pole ma nazwę, a nieznana wersja kończy się wyjątkiem.
2. Metoda `Save` w `BookingRepository` zapisuje teraz obie kolumny (dual write): `Csv` w starym formacie i `Payload` w nowym.
3. Metoda `Find` się nie zmienia i nadal czyta `Csv`. Stara wersja aplikacji odczyta więc wszystko, co zapisze nowa.

**Przed (`BookingRepository.cs`):**

```csharp
public void Save(Booking booking)
{
    _table.Put(booking.Id, new BookingTable.Row(CsvBookingFormat.Write(booking), null));
}

public Booking? Find(string id)
{
    string? csv = _table.Get(id)?.Csv;
    return csv is null ? null : CsvBookingFormat.Read(csv);
}
```

**Po (`BookingRepository.cs`):**

```csharp
public void Save(Booking booking)
{
    _table.Put(booking.Id, new BookingTable.Row(CsvBookingFormat.Write(booking),
        BookingPayloadFormat.Write(booking)));
}

public Booking? Find(string id)
{
    string? csv = _table.Get(id)?.Csv;
    return csv is null ? null : CsvBookingFormat.Read(csv);
}
```

**Po (`BookingPayloadFormat.cs` - nowa klasa):**

```csharp
public static class BookingPayloadFormat
{
    private const string Version = "v2";

    public static string Write(Booking booking)
    {
        return Version + "|id=" + booking.Id + "|email=" + booking.Email
            + "|seats=" + string.Join(" ", booking.Seats) + "|total=" + booking.Total;
    }

    public static Booking Read(string payload)
    {
        string[] parts = payload.Split('|');
        if (!parts[0].Equals(Version))
        {
            throw new ArgumentException("Nieznana wersja formatu: " + parts[0]);
        }
        var fields = new Dictionary<string, string>();
        for (int i = 1; i < parts.Length; i++)
        {
            string[] field = parts[i].Split('=', 2);
            fields[field[0]] = field[1];
        }
        return new Booking(fields["id"], fields["email"],
            fields["seats"].Split(' '),
            new Money(decimal.Parse(fields["total"], CultureInfo.InvariantCulture)));
    }
}
```

(`CsvBookingFormat` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang cs test m8/s12` - `Step1DualWriteKeepsRollbackToTheOldVersionSafe`: repozytorium ze startu czyta dane zapisane przez krok 1.
**Co powiedzieć:** wycofanie kodu jest bezpieczne, bo stary format wciąż powstaje przy każdym zapisie.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s12 0 1`

### Krok 2: odczyt nowego formatu z fallbackiem

**Zmiany:**

1. Zamianę wiersza na rezerwację wydzielamy z `Find` do prywatnej metody `Read` (Extract Method, ⌥⌘M).
2. `Read` czyta kolumnę `Payload`, a gdy jest pusta, wraca do `Csv`. Ten powrót (fallback) jest potrzebny dla wierszy zapisanych przed krokiem 1.
3. Metoda `Save` się nie zmienia i nadal zapisuje obie kolumny, więc wycofanie wydania wciąż jest możliwe.

**Przed (`BookingRepository.cs`):**

```csharp
public Booking? Find(string id)
{
    string? csv = _table.Get(id)?.Csv;
    return csv is null ? null : CsvBookingFormat.Read(csv);
}
```

**Po (`BookingRepository.cs`):**

```csharp
public Booking? Find(string id)
{
    BookingTable.Row? row = _table.Get(id);
    return row is null ? null : Read(row);
}

private static Booking Read(BookingTable.Row row)
{
    return row.Payload != null
        ? BookingPayloadFormat.Read(row.Payload)
        : CsvBookingFormat.Read(row.Csv!);
}
```

(klasy obu formatów bez zmian)

**Uruchom:** test zielony; `Step2ReadsNewFormatAndFallsBackForOldRows`.
**Co powiedzieć:** stare wiersze, zapisane przed krokiem 1, nadal są czytelne. Zapis pozostaje podwójny, więc nie zamykamy sobie drogi powrotu.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s12 1 2`

### Krok 3: backfill

**Zmiany:**

1. `BookingRepository` dostaje metodę `MigrateAll`, która przegląda wszystkie wiersze tabeli.
2. W wierszu bez `Payload` odczytuje rezerwację ze starego formatu i dopisuje nowy, zachowując kolumnę `Csv`. Takie uzupełnienie starych danych to backfill.
3. Wiersze, które mają już `Payload`, są pomijane, dlatego metodę można bezpiecznie uruchomić ponownie. Zwraca ona liczbę zmigrowanych wierszy.

**Przed (`BookingRepository.cs` - jest tylko odczyt, stare wiersze nigdy nie dostają nowego formatu):**

```csharp
public Booking? Find(string id)
{
    BookingTable.Row? row = _table.Get(id);
    return row is null ? null : Read(row);
}

private static Booking Read(BookingTable.Row row)
{
    return row.Payload != null
        ? BookingPayloadFormat.Read(row.Payload)
        : CsvBookingFormat.Read(row.Csv!);
}
```

**Po (`BookingRepository.cs`):**

```csharp
public Booking? Find(string id)
{
    BookingTable.Row? row = _table.Get(id);
    return row is null ? null : Read(row);
}

/// <summary>Uzupełnia Payload tam, gdzie go brakuje; zwraca liczbę zmigrowanych wierszy.</summary>
public int MigrateAll()
{
    int migrated = 0;
    foreach (string id in _table.Ids())
    {
        BookingTable.Row row = _table.Get(id) ?? throw new InvalidOperationException("brak wiersza " + id);
        if (row.Payload == null)
        {
            _table.Put(id, new BookingTable.Row(row.Csv,
                BookingPayloadFormat.Write(CsvBookingFormat.Read(row.Csv!))));
            migrated++;
        }
    }
    return migrated;
}

private static Booking Read(BookingTable.Row row)
{
    return row.Payload != null
        ? BookingPayloadFormat.Read(row.Payload)
        : CsvBookingFormat.Read(row.Csv!);
}
```

(metoda `Save` i klasy obu formatów bez zmian)

**Uruchom:** test zielony; `Step3BackfillIsIdempotentAndPreparesTheContract` - przed backfillem wersja po contract gubi stary wiersz, po backfillu go widzi; drugie uruchomienie migruje 0 wierszy.
**Co powiedzieć:** kolejność ma znaczenie: najpierw backfill, potem contract. Licznik zwrócony przez `MigrateAll` to dowód, który warto zapisać w logu wdrożenia.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s12 2 3`

### Krok 4: contract - usunięcie starego formatu

**Zmiany:**

1. `Save` zapisuje już tylko nowy format, przez `Row.WithPayload`. Kolumna `Csv` w nowych wierszach zostaje pusta.
2. `Find` czyta wyłącznie `Payload`, więc metoda `Read` z powrotem do starego formatu znika.
3. Metoda `MigrateAll` też znika, bo wykonała swoje zadanie w kroku 3.
4. Usuwamy klasę `CsvBookingFormat`, której nikt już nie używa (Safe Delete, ⌘⌦).

**Przed (`BookingRepository.cs`):**

```csharp
public void Save(Booking booking)
{
    _table.Put(booking.Id, new BookingTable.Row(CsvBookingFormat.Write(booking),
        BookingPayloadFormat.Write(booking)));
}

public Booking? Find(string id)
{
    BookingTable.Row? row = _table.Get(id);
    return row is null ? null : Read(row);
}

/// <summary>Uzupełnia Payload tam, gdzie go brakuje; zwraca liczbę zmigrowanych wierszy.</summary>
public int MigrateAll()
{
    int migrated = 0;
    foreach (string id in _table.Ids())
    {
        BookingTable.Row row = _table.Get(id) ?? throw new InvalidOperationException("brak wiersza " + id);
        if (row.Payload == null)
        {
            _table.Put(id, new BookingTable.Row(row.Csv,
                BookingPayloadFormat.Write(CsvBookingFormat.Read(row.Csv!))));
            migrated++;
        }
    }
    return migrated;
}

private static Booking Read(BookingTable.Row row)
{
    return row.Payload != null
        ? BookingPayloadFormat.Read(row.Payload)
        : CsvBookingFormat.Read(row.Csv!);
}
```

**Przed (`CsvBookingFormat.cs` - usuwany plik):**

```csharp
public static class CsvBookingFormat
{
    public static string Write(Booking booking)
    {
        return booking.Id + ";" + booking.Email + ";" + string.Join(",", booking.Seats)
            + ";" + booking.Total;
    }

    public static Booking Read(string line)
    {
        string[] parts = line.Split(';');
        return new Booking(parts[0], parts[1], parts[2].Split(','),
            new Money(decimal.Parse(parts[3], CultureInfo.InvariantCulture)));
    }
}
```

**Po (`BookingRepository.cs`):**

```csharp
public void Save(Booking booking)
{
    _table.Put(booking.Id, BookingTable.Row.WithPayload(BookingPayloadFormat.Write(booking)));
}

public Booking? Find(string id)
{
    string? payload = _table.Get(id)?.Payload;
    return payload is null ? null : BookingPayloadFormat.Read(payload);
}
```

(`BookingPayloadFormat` bez zmian)

**Uruchom:** test zielony; `Step4HasNoReferenceToTheOldFormat` (żaden plik kroku nie wspomina starego formatu) i `Step4ClosesTheRollbackWindow` (stara wersja nie widzi nowych danych).
**Co powiedzieć:** migracja kończy się dopiero po usunięciu starego formatu z kodu. Od tego momentu samo wycofanie kodu już nie wystarczy, dlatego contract robimy po zamknięciu okna wycofania. Usunięcie kolumny z tabeli to kolejna, osobna migracja schematu.
**Snapshot:** `Step4/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s12 3 4`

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
**Namespace:** `Training.Workshop.M8.S13LivingDocs` · **Test:** `scripts/warsztat.sh --lang cs test m8/s13`
**Czas:** ~8 min

### W skrócie

**Co robimy:** Ręcznie pisany `ROUTING.md` rozjechał się z `Routing.Routes()`: twierdzi, że raport obsługuje legacy, i nie zna operacji `cancel`. Generujemy dokument z kodu przez `RoutingDoc`, pilnujemy go testem i dopisujemy właściciela oraz kryterium usunięcia każdej trasy.

**Zasada:** Dokumentacja żywa opisuje stan obecny, więc powinna powstawać z systemu albo być z nim sprawdzana, a historyczna (ADR, zamknięty opis zmian) jest niezmienna. Mieszanie tych ról kończy się dokumentem, który opisuje nieistniejący system albo gubi historię.

**Efekt:** Test porównuje zapisany `ROUTING.md` z wygenerowanym przy każdym buildzie, a każda trasa pokazuje właściciela i warunek usunięcia. Uzasadnienia decyzji nie wpisujemy do tego pliku, bo zniknęłyby przy regeneracji - ich miejsce jest w ADR.

**Różnica względem Javy:** zamiast `RoutingDoc.main` jest statyczna metoda `RoutingDoc.Regenerate()` - biblioteka `Training.Workshop` nie ma punktu wejścia, a dodatkowe `Main` kolidowałoby z punktem wejścia projektu testowego. Wywołuje się ją z katalogiem roboczym `csharp/`, bo `Location()` liczy ścieżkę z przestrzeni nazw względem tego katalogu: `src/Training.Workshop/M8/S13LivingDocs/Step2/ROUTING.md`.

### Co widzimy

`Start.Routing.Routes()` to routing fasady Strangler Fig jako kod - źródło prawdy. Obok leży ręcznie pisany `Start/ROUTING.md`, który twierdzi, że raport obsługuje legacy, i nie zna operacji `cancel`. Test `StartDocumentationHasDriftedFromCode` wypisuje rozjazd: `report: dokument mowi legacy, kod mowi new` i `cancel: brak w dokumencie`.

```text
| Operacja | Obsługuje |
| --- | --- |
| book | new |
| report | legacy |
```

### Krok 1: dokument generowany z kodu

**Zmiany:**

1. Powstaje klasa `RoutingDoc`. Metoda `Render` buduje tabelę w formacie Markdown z listy zwróconej przez `Routing.Routes()`.
2. Metoda `Location` wylicza ścieżkę pliku `ROUTING.md` leżącego obok kodu (z przestrzeni nazw, względem katalogu `csharp/`), a `Regenerate` zapisuje tam wygenerowany dokument.
3. Wywołujemy `RoutingDoc.Regenerate()` z katalogiem roboczym `csharp/`, na przykład w oknie C# Interactive w Rider (po załadowaniu projektu i `Directory.SetCurrentDirectory(...)`) albo z jednorazowego testu. Powstały plik zastępuje dokument pisany ręcznie.
4. Klasa `Routing` się nie zmienia. Jest źródłem prawdy, z którego powstaje dokument.

**Przed (`Start/ROUTING.md`):**

```text
# Routing CineLegacy

Aktualizowane ręcznie przy każdej zmianie routingu.

| Operacja | Obsługuje |
| --- | --- |
| book | new |
| report | legacy |
```

**Przed (`Routing.cs` - źródło prawdy, w tym kroku bez zmian):**

```csharp
public static IReadOnlyList<Route> Routes()
{
    return
    [
        new Route("book", "new"),
        new Route("report", "new"),
        new Route("cancel", "legacy"),
    ];
}
```

**Po (`RoutingDoc.cs` - nowa klasa):**

```csharp
public static class RoutingDoc
{
    public static string Render(IReadOnlyList<Routing.Route> routes)
    {
        StringBuilder md = new StringBuilder("# Routing CineLegacy\n\n")
            .Append("Plik generowany z Routing.Routes() przez RoutingDoc - nie edytuj ręcznie.\n\n")
            .Append("| Operacja | Obsługuje |\n")
            .Append("| --- | --- |\n");
        foreach (Routing.Route route in routes)
        {
            md.Append("| " + route.Operation + " | " + route.Target + " |").Append('\n');
        }
        return md.ToString();
    }

    /// <summary>
    /// Ścieżka dokumentu obok kodu, względem katalogu csharp/ - liczona z przestrzeni nazw,
    /// więc działa też po "jump" do Start.
    /// </summary>
    public static string Location()
    {
        string relative = typeof(RoutingDoc).Namespace!["Training.Workshop.".Length..].Replace('.', '/');
        return Path.Combine("src", "Training.Workshop", relative, "ROUTING.md");
    }

    /// <summary>Regeneracja dokumentu - wywołaj z katalogu csharp/ repozytorium (np. z C# Interactive w IDE: RoutingDoc.Regenerate()).</summary>
    public static void Regenerate()
    {
        File.WriteAllText(Location(), Render(Routing.Routes()));
    }
}
```

**Po (`Step1/ROUTING.md`):**

```text
# Routing CineLegacy

Plik generowany z Routing.Routes() przez RoutingDoc - nie edytuj ręcznie.

| Operacja | Obsługuje |
| --- | --- |
| book | new |
| report | new |
| cancel | legacy |
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m8/s13` - `Step1DocumentIsGeneratedFromCode`: zapisany plik równa się wygenerowanemu.
**Co powiedzieć:** dokument żywy nie może się po cichu rozjechać z kodem, bo przy każdym buildzie test porównuje zapisany plik z wygenerowanym.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s13 0 1`

### Krok 2: architektura przejściowa w dokumencie

**Zmiany:**

1. Rekord `Route` dostaje parametry `Owner` i `RemoveWhen` (Change Signature, ⌘F6, na konstruktorze głównym albo ręcznie): kto odpowiada za trasę i kiedy można ją usunąć.
2. W `Routes` uzupełniamy te dane dla każdej trasy. Warunek usunięcia ma tylko `cancel`, bo tylko ją obsługuje jeszcze stary system. Sam routing się nie zmienia.
3. `RoutingDoc.Render` dopisuje dwie nowe kolumny.
4. Ponownie uruchamiamy `RoutingDoc.Regenerate()`, żeby odświeżyć `ROUTING.md`. Bez tego test zgodności zgłosi nieaktualny plik.

**Przed (`Routing.cs`):**

```csharp
public sealed record Route(string Operation, string Target);

public static IReadOnlyList<Route> Routes()
{
    return
    [
        new Route("book", "new"),
        new Route("report", "new"),
        new Route("cancel", "legacy"),
    ];
}
```

**Przed (`RoutingDoc.cs`):**

```csharp
public static string Render(IReadOnlyList<Routing.Route> routes)
{
    StringBuilder md = new StringBuilder("# Routing CineLegacy\n\n")
        .Append("Plik generowany z Routing.Routes() przez RoutingDoc - nie edytuj ręcznie.\n\n")
        .Append("| Operacja | Obsługuje |\n")
        .Append("| --- | --- |\n");
    foreach (Routing.Route route in routes)
    {
        md.Append("| " + route.Operation + " | " + route.Target + " |").Append('\n');
    }
    return md.ToString();
}
```

**Po (`Routing.cs`):**

```csharp
public sealed record Route(string Operation, string Target, string Owner, string RemoveWhen);

public static IReadOnlyList<Route> Routes()
{
    return
    [
        new Route("book", "new", "zespol Sprzedaz", "-"),
        new Route("report", "new", "zespol Raporty", "-"),
        new Route("cancel", "legacy", "zespol Sprzedaz",
            "CancelModule w trybie CANDIDATE przez 14 dni"),
    ];
}
```

**Po (`RoutingDoc.cs`):**

```csharp
public static string Render(IReadOnlyList<Routing.Route> routes)
{
    StringBuilder md = new StringBuilder("# Routing CineLegacy\n\n")
        .Append("Plik generowany z Routing.Routes() przez RoutingDoc - nie edytuj ręcznie.\n\n")
        .Append("| Operacja | Obsługuje | Właściciel | Usunąć, gdy |\n")
        .Append("| --- | --- | --- | --- |\n");
    foreach (Routing.Route route in routes)
    {
        md.Append("| " + route.Operation + " | " + route.Target + " | " + route.Owner
            + " | " + route.RemoveWhen + " |").Append('\n');
    }
    return md.ToString();
}
```

**Po (`Step2/ROUTING.md`):**

```text
# Routing CineLegacy

Plik generowany z Routing.Routes() przez RoutingDoc - nie edytuj ręcznie.

| Operacja | Obsługuje | Właściciel | Usunąć, gdy |
| --- | --- | --- | --- |
| book | new | zespol Sprzedaz | - |
| report | new | zespol Raporty | - |
| cancel | legacy | zespol Sprzedaz | CancelModule w trybie CANDIDATE przez 14 dni |
```

(metody `Location` i `Regenerate` bez zmian)

**Uruchom:** test zielony; `Step2EveryTransitionalRouteHasOwnerAndRemovalCriterion`.
**Co powiedzieć:** żywa dokumentacja operacyjna mówi, co działa dziś i kiedy to zniknie. Odpowiedź na pytanie, dlaczego tak zdecydowaliśmy, należy do ADR, czyli do historii (scena s07).
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m8/s13 1 2`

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

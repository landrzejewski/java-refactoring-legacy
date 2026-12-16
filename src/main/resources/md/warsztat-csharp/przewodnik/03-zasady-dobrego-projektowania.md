# Moduł 3. Zasady dobrego projektowania - warsztat CineLegacy (C#): przewodnik prowadzącego

Szesnaście małych scen w domenie kina CineLegacy pokazuje zasady z modułu 3 jako serie bezpiecznych zmian: DRY, KISS, YAGNI, SOLID, spójność i sprzężenie, granice Clean Architecture, wzorzec jako decyzja odwracalna oraz inwarianty modelu. Każda scena ma kod wyjściowy (`Start`) z zapachem lub pułapką i kompletne snapshoty po każdym kroku (`Step1`, `Step2`, ...). Prowadzący pracuje na żywo w `Start`, po każdym kroku uruchamia test sceny i porównuje wynik ze snapshotem.

Port C#: kod scen leży w `csharp/src/Training.Workshop/M3/SNN.../{Start,Step1,...}`, testy xUnit w `csharp/tests/Training.Workshop.Tests/M3/SNN.../`. Kwoty to `decimal` (odpowiednik `BigDecimal`), zaokrąglanie `Math.Round(x, 2, MidpointRounding.AwayFromZero)`. `decimal` nie zawsze pamięta skalę 2, a konkatenacja z napisem używa bieżącej kultury, dlatego kwoty w wynikach są formatowane jawnie (`ToString("0.00", CultureInfo.InvariantCulture)` albo interpolacja z `CultureInfo.InvariantCulture`) - oczekiwane teksty są takie same jak w wersji Java. Wyjątki: `IllegalArgumentException` -> `ArgumentException`, `IllegalStateException` -> `InvalidOperationException`, `UnsupportedOperationException` -> `NotSupportedException`. Interfejsy mają prefiks `I` (`IPricingRule`, `ISeatMap`, `ITicketSales`, `ICustomerNotifier`, ...), a podpakiety `app`/`infra`/`adapter`/`domain` to przestrzenie nazw `App`/`Infra`/`Adapter`/`Domain`.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh --lang cs list m3              # lista scen i kroków modułu 3
scripts/warsztat.sh --lang cs test m3/s01          # testy jednej sceny (krótka nazwa wystarczy)
scripts/warsztat.sh --lang cs test m3              # wszystkie sceny modułu (238 testów)
scripts/warsztat.sh --lang cs diff m3/s01 0 1      # co zmienia krok 1 względem Start (0 = Start)
scripts/warsztat.sh --lang cs diff m3/s01 0 1 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh --lang cs jump m3/s12 3        # przeskok: Start = snapshot kroku 3
scripts/warsztat.sh --lang cs next m3/s12          # następny krok do Start + podsumowanie zmian
scripts/warsztat.sh next                           # kolejny krok tej samej sceny (język i scena zapamiętane)
scripts/warsztat.sh prev                           # krok wstecz
scripts/warsztat.sh status                         # który krok jest teraz w Start
scripts/warsztat.sh --lang cs reset m3/s12         # przywrócenie Start z repozytorium
```

- Zasada pokazu: **jeden krok - jeden test - jedno zdanie komentarza**. Nie łącz kroków, nawet jeśli IDE pozwala.
- **Krok po kroku bez numerów:** `scripts/warsztat.sh next` wstawia do `Start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `Start`. Skrypt pamięta język i ostatnią scenę, więc po pierwszym `--lang cs next m3/sNN` wystarczy samo `next`. Ręczne zmiany w `Start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- Jeśli krok na żywo się nie uda albo brakuje czasu: `next` (albo `jump` do konkretnego snapshotu) i kontynuuj od następnego kroku. Po pokazie zawsze `reset`.
- Testy dotykają `Start` wyłącznie przez API wspólne dla wszystkich kroków, więc kompilują się w każdym stanie pośrednim. Tam, gdzie refaktoryzacja zmienia konstruktory, scena ma punkt wejścia pełniący rolę composition root: statyczna klasa `Main` (s11), `CinemaApplication` (s12), `CinemaApp` (s13), `TicketDesk` (s16). Refaktoryzacje Rider (Introduce Parameter, Move to Folder/Namespace) same aktualizują te miejsca.
- IDE: JetBrains Rider z keymapą macOS (skróty jak w IntelliJ): ⌥⌘M Extract Method, ⇧F6 Rename, ⌥⌘V Introduce Variable, ⌥⌘C Introduce Constant, ⌥⌘P Introduce Parameter, ⌥⌘N Inline, ⌘F6 Change Signature, F6 Move, ⌘⌦ Safe Delete, ⌃T Refactor This, ⌥⏎ akcje kontekstowe, ⌥F7 Find Usages. Test sceny uruchamiasz skryptem albo z ikony w marginesie (gutter) klasy testowej lub z okna Unit Tests. Refaktoryzacji, których Rider nie ma (np. Inline Class, Replace Inheritance with Delegation), dokonujemy ręcznie - przy każdej takiej scenie jest opis.
- Pułapki, których nie da się sprawdzić na edytowanym `Start` (bo znikają po naprawie), testy dokumentują na kopii w kroku, który jeszcze ją ma (np. s04 krok 1, s09 krok 1, s15 krok 1).
- Test s13 czyta pliki źródłowe sceny. Katalog `csharp/` znajduje sam - szuka `RefactoringLegacy.slnx` w górę od katalogu wyjściowego testów - więc działa ze skryptu, z Rider i z `dotnet test`.

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Namespace | Czas |
| --- | --- | --- | --- | --- |
| s01 | 3.1. DRY dotyczy wiedzy, a nie tekstu | 4 | `M3.S01DryKnowledge` | ~12 min |
| s02 | 3.1. Podobny kod to jeszcze nie ta sama wiedza | 3 | `M3.S02Similarity` | ~10 min |
| s03 | 3.1. Podobny kod to jeszcze nie ta sama wiedza | 2 | `M3.S03FalseAbstraction` | ~8 min |
| s04 | 3.1. DRY dotyczy wiedzy, a nie tekstu | 2 | `M3.S04DryTests` | ~10 min |
| s05 | 3.1. KISS: najprostsze rozwiązanie, które jest poprawne | 2 | `M3.S05Kiss` | ~8 min |
| s06 | 3.1. YAGNI: buduj dla dzisiejszej potrzeby | 3 | `M3.S06Yagni` | ~12 min |
| s07 | 3.2. SRP: jeden aktor, jeden powód zmiany | 3 | `M3.S07Srp` | ~12 min |
| s08 | 3.2. OCP: zamknij kod na jedną, wybraną oś zmian | 3 | `M3.S08Ocp` | ~10 min |
| s09 | 3.2. LSP: podtyp dotrzymuje obietnic typu bazowego | 2 | `M3.S09Lsp` | ~12 min |
| s10 | 3.2. ISP: interfejs według roli klienta | 2 | `M3.S10Isp` | ~8 min |
| s11 | 3.2. DIP: reguły biznesowe nie importują techniki | 3 | `M3.S11Dip` | ~12 min |
| s12 | 3.4. Przykład: kontroler, który robił wszystko; 9.4. Dwa typowe błędy w podziale na warstwy | 4 | `M3.S12CleanArchitecture` | ~18 min |
| s13 | 3.3. Ukryj decyzję, która może się zmienić; 3.4. Popularne podejścia mają ten sam rdzeń | 2 | `M3.S13BoundaryCheck` | ~12 min |
| s14 | 3.5. Wzorzec jako kierunek refaktoryzacji; 6. Kiedy wzorzec się nie opłaca | 3 | `M3.S14ReversiblePattern` | ~12 min |
| s15 | 3.3. Ukryj decyzję, która może się zmienić; 9.4. Dwa typowe błędy w podziale na warstwy | 2 | `M3.S15Invariants` | ~8 min |
| s16 | 3.3. Ukryj decyzję, która może się zmienić | 2 | `M3.S16TemporalCoupling` | ~6 min |

Przestrzenie nazw są względne wobec `Training.Workshop` (katalogi `csharp/src/Training.Workshop/M3/...`), testy leżą w `Training.Workshop.Tests.M3...` (`csharp/tests/Training.Workshop.Tests/M3/...`).

## Scena s01. DRY - jedna wiedza, dwie reprezentacje

**Temat ze slajdów:** 3.1. DRY dotyczy wiedzy, a nie tekstu
**Namespace:** `Training.Workshop.M3.S01DryKnowledge` · **Test:** `scripts/warsztat.sh --lang cs test m3/s01` (`S01EquivalenceTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** W `BoxOffice` reguła ceny biletu jest zapisana dwa razy - raz przy sprzedaży, raz przy zwrocie - różnym kodem. Nazywamy obie kopie, sprawdzamy testem, że liczą to samo, zostawiamy jedną i przenosimy ją do klasy `TicketPrice`.

**Zasada:** DRY mówi, że każda wiedza w systemie powinna mieć jedną autorytatywną reprezentację. Chodzi o wiedzę (regułę biznesową), a nie o podobny tekst: dwa różne fragmenty mogą kodować tę samą regułę, a dwa identyczne mogą być przypadkowo podobne.

**Efekt:** Zmiana zniżki studenckiej to teraz edycja jednego miejsca, a zwrot automatycznie używa aktualnego cennika. Reguły samego zwrotu zostają w `BoxOffice`, bo mają innego właściciela.

### Co widzimy

`BoxOffice` sprzedaje bilety i przyjmuje zwroty. Reguła ceny biletu (cena formatu, zniżka typu, seans poranny) jest zapisana dwa razy: w `Sell` jako dwa wyrażenia `switch` i procent, w `Refund` jako łańcuch `if` i mnożniki. Tekst jest inny, więc detektor duplikatów IDE nic nie znajdzie, ale wiedza jest ta sama. Zmiana zniżki studenckiej wymaga zgodnej edycji dwóch miejsc.

```csharp
// ile kosztował bilet
var paid = 25.00m;
if (ticket.Format == "3D")
{
    paid = 32.00m;
}
else if (ticket.Format == "IMAX")
{
    paid = 40.00m;
}
if (ticket.Type == "STUDENT")
{
    paid *= 0.75m;
} // ...SENIOR 0.70, CHILD 0.60, poranek -5.00
```

### Krok 1: Extract Method - nazwij drugą kopię wiedzy

**Zmiany:**

1. W metodzie `Refund` zaznaczamy blok od komentarza `// ile kosztował bilet` do końca warunku z porannym seansem i wydzielamy go do nowej metody prywatnej `PaidFor` (Extract Method, ⌥⌘M).
2. W `Refund` zostaje w tym miejscu samo wywołanie `PaidFor(ticket)`. Komentarz usuwamy, bo jego rolę przejęła nazwa metody.
3. Metody `Sell` nie ruszamy. Celem kroku jest pokazanie, że `Sell` i `PaidFor` odpowiadają na to samo pytanie, choć są zapisane inaczej.

**Przed (`BoxOffice.cs`, metoda `Refund`):**

```csharp
public decimal Refund(Ticket ticket, long hoursBeforeStart)
{
    // ile kosztował bilet
    var paid = 25.00m;
    if (ticket.Format == "3D")
    {
        paid = 32.00m;
    }
    else if (ticket.Format == "IMAX")
    {
        paid = 40.00m;
    }
    if (ticket.Type == "STUDENT")
    {
        paid *= 0.75m;
    }
    else if (ticket.Type == "SENIOR")
    {
        paid *= 0.70m;
    }
    else if (ticket.Type == "CHILD")
    {
        paid *= 0.60m;
    }
    if (ticket.Start < new TimeOnly(12, 0))
    {
        paid -= 5.00m;
    }
    // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
    var percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
    var refund = Math.Round(paid * percent / 100, 2, MidpointRounding.AwayFromZero) - 3.00m;
    return Math.Round(Math.Max(refund, 0m), 2, MidpointRounding.AwayFromZero);
}
```

**Po (`BoxOffice.cs`, metody `Refund` i `PaidFor`):**

```csharp
public decimal Refund(Ticket ticket, long hoursBeforeStart)
{
    var paid = PaidFor(ticket);
    // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
    var percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
    var refund = Math.Round(paid * percent / 100, 2, MidpointRounding.AwayFromZero) - 3.00m;
    return Math.Round(Math.Max(refund, 0m), 2, MidpointRounding.AwayFromZero);
}

private static decimal PaidFor(Ticket ticket)
{
    var paid = 25.00m;
    if (ticket.Format == "3D")
    {
        paid = 32.00m;
    }
    else if (ticket.Format == "IMAX")
    {
        paid = 40.00m;
    }
    if (ticket.Type == "STUDENT")
    {
        paid *= 0.75m;
    }
    else if (ticket.Type == "SENIOR")
    {
        paid *= 0.70m;
    }
    else if (ticket.Type == "CHILD")
    {
        paid *= 0.60m;
    }
    if (ticket.Start < new TimeOnly(12, 0))
    {
        paid -= 5.00m;
    }
    return paid;
}
```

(metoda `Sell` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s01` - 25 testów zielonych (5 przypadków x 5 wariantów).
**Co powiedzieć:** zanim scalimy wiedzę, musimy ją zobaczyć. Nazwa `PaidFor` odpowiada na to samo pytanie co `Sell`: ile kosztuje ten bilet?
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s01 0 1`

### Krok 2: Extract Method po stronie sprzedaży

**Zmiany:**

1. Całe ciało metody `Sell` wydzielamy do nowej metody prywatnej `TicketPrice` (Extract Method, ⌥⌘M).
2. Metoda `Sell` tylko zwraca wynik `TicketPrice`, więc sprzedaż ma teraz regułę ceny pod osobną nazwą.
3. Po tym ruchu `TicketPrice` i `PaidFor` mają ten sam parametr `Ticket ticket` i ten sam typ wyniku, więc jedną można podstawić za drugą.

**Przed (`BoxOffice.cs`, metoda `Sell`):**

```csharp
public decimal Sell(Ticket ticket)
{
    var @base = ticket.Format switch
    {
        "IMAX" => 40.00m,
        "3D" => 32.00m,
        _ => 25.00m,
    };
    var discount = ticket.Type switch
    {
        "STUDENT" => 25,
        "SENIOR" => 30,
        "CHILD" => 40,
        _ => 0,
    };
    var price = @base - Math.Round(@base * discount / 100, 2, MidpointRounding.AwayFromZero);
    if (ticket.Start.Hour < 12)
    {
        price -= 5.00m;
    }
    return Math.Round(price, 2, MidpointRounding.AwayFromZero);
}
```

**Po (`BoxOffice.cs`, metody `Sell` i `TicketPrice`):**

```csharp
public decimal Sell(Ticket ticket)
{
    return TicketPrice(ticket);
}

private static decimal TicketPrice(Ticket ticket)
{
    var @base = ticket.Format switch
    {
        "IMAX" => 40.00m,
        "3D" => 32.00m,
        _ => 25.00m,
    };
    var discount = ticket.Type switch
    {
        "STUDENT" => 25,
        "SENIOR" => 30,
        "CHILD" => 40,
        _ => 0,
    };
    var price = @base - Math.Round(@base * discount / 100, 2, MidpointRounding.AwayFromZero);
    if (ticket.Start.Hour < 12)
    {
        price -= 5.00m;
    }
    return Math.Round(price, 2, MidpointRounding.AwayFromZero);
}
```

(metody `Refund` i `PaidFor` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** teraz obie kopie reguły to dwie prywatne metody o identycznej sygnaturze. Widać, że jedna jest zbędna.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s01 1 2`

### Krok 3: Substitute Algorithm - zwrot korzysta z jednej reguły

**Zmiany:**

1. W metodzie `Refund` ręcznie zamieniamy wywołanie `PaidFor` na `TicketPrice` i uruchamiamy test. Dopiero zielony test pozwala uznać drugą kopię za zbędną.
2. Usuwamy metodę `PaidFor`, bo nikt jej już nie wywołuje (Safe Delete, ⌘⌦).

**Przed (`BoxOffice.cs`, metody `Refund` i `PaidFor`):**

```csharp
public decimal Refund(Ticket ticket, long hoursBeforeStart)
{
    var paid = PaidFor(ticket);
    // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
    var percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
    var refund = Math.Round(paid * percent / 100, 2, MidpointRounding.AwayFromZero) - 3.00m;
    return Math.Round(Math.Max(refund, 0m), 2, MidpointRounding.AwayFromZero);
}

private static decimal PaidFor(Ticket ticket)
{
    var paid = 25.00m;
    if (ticket.Format == "3D")
    {
        paid = 32.00m;
    }
    else if (ticket.Format == "IMAX")
    {
        paid = 40.00m;
    }
    if (ticket.Type == "STUDENT")
    {
        paid *= 0.75m;
    }
    else if (ticket.Type == "SENIOR")
    {
        paid *= 0.70m;
    }
    else if (ticket.Type == "CHILD")
    {
        paid *= 0.60m;
    }
    if (ticket.Start < new TimeOnly(12, 0))
    {
        paid -= 5.00m;
    }
    return paid;
}
```

**Po (`BoxOffice.cs`, metoda `Refund`, metoda `PaidFor` usunięta):**

```csharp
public decimal Refund(Ticket ticket, long hoursBeforeStart)
{
    var paid = TicketPrice(ticket);
    // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
    var percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
    var refund = Math.Round(paid * percent / 100, 2, MidpointRounding.AwayFromZero) - 3.00m;
    return Math.Round(Math.Max(refund, 0m), 2, MidpointRounding.AwayFromZero);
}
```

(metody `Sell` i `TicketPrice` bez zmian)

**Uruchom:** test zielony - to dowód, że obie kopie liczyły to samo dla wszystkich przypadków (w tym zniżki, poranek i zwrot po starcie).
**Co powiedzieć:** Substitute Algorithm jest bezpieczny tylko pod testem równoważności. Gdyby kopie się rozjechały, test pokazałby różnicę. Ustalenie, która wersja reguły jest "prawdziwa", to już rozmowa z biznesem, a nie decyzja programisty.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s01 2 3`

### Krok 4: Extract Class - autorytatywne źródło wiedzy

**Zmiany:**

1. Metodę `TicketPrice` przenosimy z `BoxOffice` do nowej klasy `TicketPrice` (Extract Class, ⌃T) i po przeniesieniu nazywamy `Of` (Rename, ⇧F6).
2. W `TicketPrice` wydzielamy dwie metody prywatne: `BasePrice` zwraca cenę formatu, a `DiscountPercent` procent zniżki dla typu biletu (Extract Method, ⌥⌘M). Kwota 5.00 za seans poranny staje się stałą `MorningDiscount` (Extract Constant, ⌥⌘C).
3. `BoxOffice` dostaje pole `_ticketPrice` z obiektem nowej klasy, a `Sell` i `Refund` wołają `_ticketPrice.Of(ticket)`.
4. Potrącenie 3.00 zostaje w `BoxOffice` jako stała `RefundDeduction`, bo należy do regulaminu zwrotów, a nie do cennika. Komentarz z progami zwrotu usuwamy, bo powtarzał to, co mówi kod.

**Przed (`BoxOffice.cs`, cała klasa):**

```csharp
public sealed class BoxOffice
{
    public decimal Sell(Ticket ticket)
    {
        return TicketPrice(ticket);
    }

    public decimal Refund(Ticket ticket, long hoursBeforeStart)
    {
        var paid = TicketPrice(ticket);
        // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
        var percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
        var refund = Math.Round(paid * percent / 100, 2, MidpointRounding.AwayFromZero) - 3.00m;
        return Math.Round(Math.Max(refund, 0m), 2, MidpointRounding.AwayFromZero);
    }

    private static decimal TicketPrice(Ticket ticket)
    {
        var @base = ticket.Format switch
        {
            "IMAX" => 40.00m,
            "3D" => 32.00m,
            _ => 25.00m,
        };
        var discount = ticket.Type switch
        {
            "STUDENT" => 25,
            "SENIOR" => 30,
            "CHILD" => 40,
            _ => 0,
        };
        var price = @base - Math.Round(@base * discount / 100, 2, MidpointRounding.AwayFromZero);
        if (ticket.Start.Hour < 12)
        {
            price -= 5.00m;
        }
        return Math.Round(price, 2, MidpointRounding.AwayFromZero);
    }
}
```

**Po (`BoxOffice.cs`, cała klasa):**

```csharp
public sealed class BoxOffice
{
    private const decimal RefundDeduction = 3.00m;

    private readonly TicketPrice _ticketPrice = new();

    public decimal Sell(Ticket ticket)
    {
        return _ticketPrice.Of(ticket);
    }

    public decimal Refund(Ticket ticket, long hoursBeforeStart)
    {
        var paid = _ticketPrice.Of(ticket);
        var percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
        var refund = Math.Round(paid * percent / 100, 2, MidpointRounding.AwayFromZero) - RefundDeduction;
        return Math.Round(Math.Max(refund, 0m), 2, MidpointRounding.AwayFromZero);
    }
}
```

**Po (`TicketPrice.cs`, nowa klasa):**

```csharp
public sealed class TicketPrice
{
    private const decimal MorningDiscount = 5.00m;

    public decimal Of(Ticket ticket)
    {
        var @base = BasePrice(ticket.Format);
        var price = @base - Math.Round(@base * DiscountPercent(ticket.Type) / 100, 2, MidpointRounding.AwayFromZero);
        if (ticket.Start.Hour < 12)
        {
            price -= MorningDiscount;
        }
        return Math.Round(price, 2, MidpointRounding.AwayFromZero);
    }

    private static decimal BasePrice(string format)
    {
        return format switch
        {
            "IMAX" => 40.00m,
            "3D" => 32.00m,
            _ => 25.00m,
        };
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
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** reguła ceny ma nazwę w języku problemu i jednego właściciela (cennik). `BoxOffice` zna już tylko własną wiedzę: regulamin zwrotów.
**Snapshot:** `Step4/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s01 3 4`

### Rozwiązanie i uzasadnienie

`Step4/TicketPrice` to jedyna reprezentacja wiedzy "ile kosztuje bilet". Scalenie było uzasadnione od razu, bez czekania na trzecią kopię: dwie kopie tej samej reguły to już ryzyko niezgodnej zmiany. Reguła trzech pomaga poczekać na właściwy kształt abstrakcji, ale nie definiuje DRY.

### Pułapki

- Szukanie duplikacji po tekście: IDE nie znalazło tej kopii, bo była inaczej napisana.
- Scalanie bez testu równoważności - jeśli kopie już się różniły, "cicho" zmieniamy zachowanie.
- Przeniesienie do `TicketPrice` także reguł zwrotu - to inna wiedza z innym właścicielem.

### Pytanie do sali

Gdzie w waszym systemie ta sama reguła żyje w SQL, w kodzie i w dokumentacji jednocześnie? Co jest jej autorytatywnym źródłem?

## Scena s02. Podobieństwo to nie duplikacja

**Temat ze slajdów:** 3.1. Podobny kod to jeszcze nie ta sama wiedza
**Namespace:** `Training.Workshop.M3.S02Similarity` · **Test:** `scripts/warsztat.sh --lang cs test m3/s02` (`S02EquivalenceTest`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** Statyczna klasa `ServiceFee` scala opłatę rezerwacyjną online i potrącenie przy zwrocie tylko dlatego, że obie wyglądają jak "kwota razy liczba sztuk". Wklejamy wspólny kod z powrotem do obu wywołujących, usuwamy martwe gałęzie i dajemy każdej kwocie stałą u jej właściciela.

**Zasada:** Podobny kod to jeszcze nie ta sama wiedza - rozstrzyga pytanie, czy dwie reguły zmieniają się razem i z tego samego powodu. Wspólna metoda dla niezależnych reguł tworzy fałszywą zależność, a chwilowe powtórzenie kodu jest bezpiecznym etapem ich rozdzielania.

**Efekt:** Marketing może zmienić opłatę rezerwacyjną bez ryzyka dla regulaminu zwrotów, a parametr `units = 1` znika. Płacimy za to dwiema podobnie wyglądającymi linijkami, co jest w porządku, bo kodują różną wiedzę.

**Różnica względem Javy:** po Inline Method w kroku 1 porównanie `ServiceFee.Kind.OnlineBooking == ServiceFee.Kind.OnlineBooking` to w C# ostrzeżenie CS1718 ("porównanie z tą samą zmienną"), a przy ostrzeżeniach traktowanych jak błędy - błąd kompilacji. Snapshot kroku 1 otacza tę linię `#pragma warning disable/restore CS1718` z komentarzem, że ślad znika w kroku 2. Warto to pokazać jako zaletę: kompilator C# sam wskazuje martwą gałąź do uproszczenia.

### Co widzimy

Ktoś "zDRYował" dwie reguły, bo wyglądały tak samo ("stała kwota razy liczba sztuk"): opłatę rezerwacyjną online (2.00 za bilet, właściciel: sprzedaż online i marketing) i potrącenie przy zwrocie (3.00 za zwrot, właściciel: regulamin zwrotów). Powstała wspólna metoda z przełącznikiem, a `RefundDesk` musi podać `units = 1`, choć ten parametr pasuje tylko drugiej regule.

```csharp
public static decimal Of(Kind kind, int units)
{
    var perUnit = kind == Kind.OnlineBooking ? 2.00m : 3.00m;
    return Math.Round(perUnit * units, 2, MidpointRounding.AwayFromZero);
}
```

### Krok 1: Inline Method - wspólny kod wraca do wywołujących

**Zmiany:**

1. Ciało metody `ServiceFee.Of` wklejamy w oba miejsca, które ją wołają, i usuwamy samą metodę (Inline Method, ⌥⌘N, dla wszystkich użyć i z usunięciem deklaracji).
2. W `OnlineCheckout` za parametr `kind` podstawiamy `ServiceFee.Kind.OnlineBooking`, a za `units` liczbę biletów. Warunek porównuje teraz stałą z nią samą, więc jest zawsze prawdziwy. Kompilator zgłasza to jako CS1718, dlatego snapshot otacza tę linię dyrektywą `#pragma`.
3. W `RefundDesk` za `kind` podstawiamy `ServiceFee.Kind.Refund`, a za `units` liczbę 1. Tu warunek jest zawsze fałszywy.
4. W klasie `ServiceFee` zostaje samo wyliczenie `Kind`, bo warunki jeszcze się do niego odwołują.

**Przed (`OnlineCheckout.cs`, metoda `Total`):**

```csharp
public decimal Total(IReadOnlyList<decimal> ticketPrices)
{
    var tickets = ticketPrices.Sum();
    return tickets + ServiceFee.Of(ServiceFee.Kind.OnlineBooking, ticketPrices.Count);
}
```

**Po (`OnlineCheckout.cs`, metoda `Total`):**

```csharp
public decimal Total(IReadOnlyList<decimal> ticketPrices)
{
    var tickets = ticketPrices.Sum();
#pragma warning disable CS1718 // porównanie stałej ze sobą - ślad po Inline Method, usuwany w kroku 2
    var perUnit = ServiceFee.Kind.OnlineBooking == ServiceFee.Kind.OnlineBooking
        ? 2.00m : 3.00m;
#pragma warning restore CS1718
    return tickets + Math.Round(perUnit * ticketPrices.Count, 2, MidpointRounding.AwayFromZero);
}
```

**Przed (`RefundDesk.cs`, metoda `Refund`):**

```csharp
public decimal Refund(decimal paidForTickets, int percent)
{
    var share = Math.Round(paidForTickets * percent / 100, 2, MidpointRounding.AwayFromZero);
    // "1", bo potrącenie jest za zwrot, a nie za bilet - parametr pasuje tylko drugiej regule
    return Math.Max(share - ServiceFee.Of(ServiceFee.Kind.Refund, 1), 0.00m);
}
```

**Po (`RefundDesk.cs`, metoda `Refund`):**

```csharp
public decimal Refund(decimal paidForTickets, int percent)
{
    var share = Math.Round(paidForTickets * percent / 100, 2, MidpointRounding.AwayFromZero);
    var perUnit = ServiceFee.Kind.Refund == ServiceFee.Kind.OnlineBooking
        ? 2.00m : 3.00m;
    var fee = Math.Round(perUnit * 1, 2, MidpointRounding.AwayFromZero);
    return Math.Max(share - fee, 0.00m);
}
```

**Przed (`ServiceFee.cs`, wspólna metoda z przełącznikiem):**

```csharp
public static class ServiceFee
{
    public enum Kind { OnlineBooking, Refund }

    public static decimal Of(Kind kind, int units)
    {
        var perUnit = kind == Kind.OnlineBooking ? 2.00m : 3.00m;
        return Math.Round(perUnit * units, 2, MidpointRounding.AwayFromZero);
    }
}
```

**Po (`ServiceFee.cs`, zostało samo wyliczenie):**

```csharp
public static class ServiceFee
{
    public enum Kind { OnlineBooking, Refund }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s02` - 16 testów zielonych.
**Co powiedzieć:** chwilowo mamy więcej powtórzonego kodu - i to jest w porządku. Powtórzenie kodu to bezpieczny etap rozdzielania fałszywie scalonej wiedzy. W `OnlineCheckout` kompilator od razu zgłasza CS1718, czyli sam pokazuje, że warunek jest martwy.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s02 0 1`

### Krok 2: Simplify - usuń martwe gałęzie

**Zmiany:**

1. W `OnlineCheckout` warunek jest zawsze prawdziwy, więc zostawiamy tylko kwotę 2.00 (⌥⏎ na podświetlonym warunku) i usuwamy dyrektywy `#pragma`.
2. W `RefundDesk` warunek jest zawsze fałszywy, więc zostawiamy tylko kwotę 3.00. Znika też mnożenie przez 1, które nie miało znaczenia dla zwrotu.
3. Usuwamy zaokrąglanie opłaty `Math.Round(...)`, bo obie kwoty mają już dwa miejsca po przecinku. Zaokrąglanie procentu zwrotu w `share` zostaje.
4. Usuwamy klasę `ServiceFee`, bo nikt jej już nie używa (Safe Delete, ⌘⌦).

**Przed (`OnlineCheckout.cs`, metoda `Total`):**

```csharp
public decimal Total(IReadOnlyList<decimal> ticketPrices)
{
    var tickets = ticketPrices.Sum();
#pragma warning disable CS1718 // porównanie stałej ze sobą - ślad po Inline Method, usuwany w kroku 2
    var perUnit = ServiceFee.Kind.OnlineBooking == ServiceFee.Kind.OnlineBooking
        ? 2.00m : 3.00m;
#pragma warning restore CS1718
    return tickets + Math.Round(perUnit * ticketPrices.Count, 2, MidpointRounding.AwayFromZero);
}
```

**Po (`OnlineCheckout.cs`, metoda `Total`):**

```csharp
public decimal Total(IReadOnlyList<decimal> ticketPrices)
{
    var tickets = ticketPrices.Sum();
    return tickets + 2.00m * ticketPrices.Count;
}
```

**Przed (`RefundDesk.cs`, metoda `Refund`):**

```csharp
public decimal Refund(decimal paidForTickets, int percent)
{
    var share = Math.Round(paidForTickets * percent / 100, 2, MidpointRounding.AwayFromZero);
    var perUnit = ServiceFee.Kind.Refund == ServiceFee.Kind.OnlineBooking
        ? 2.00m : 3.00m;
    var fee = Math.Round(perUnit * 1, 2, MidpointRounding.AwayFromZero);
    return Math.Max(share - fee, 0.00m);
}
```

**Po (`RefundDesk.cs`, metoda `Refund`):**

```csharp
public decimal Refund(decimal paidForTickets, int percent)
{
    var share = Math.Round(paidForTickets * percent / 100, 2, MidpointRounding.AwayFromZero);
    return Math.Max(share - 3.00m, 0.00m);
}
```

(plik `ServiceFee.cs` usunięty)

**Uruchom:** test zielony.
**Co powiedzieć:** po uproszczeniu widać, że obie reguły nie miały ze sobą nic wspólnego poza kształtem wyrażenia.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s02 1 2`

### Krok 3: Extract Constant u właściciela reguły

**Zmiany:**

1. W `OnlineCheckout` kwota 2.00 staje się prywatną stałą `BookingFeePerTicket` (Extract Constant, ⌥⌘C). Nazwa mówi, że opłata jest naliczana za każdy bilet.
2. W `RefundDesk` kwota 3.00 staje się prywatną stałą `RefundDeduction` tym samym ruchem.
3. Stałe celowo nie trafiają do wspólnej klasy. Każda mieszka u właściciela swojej reguły i może zmienić się niezależnie od drugiej.

**Przed (`OnlineCheckout.cs`, metoda `Total`):**

```csharp
public decimal Total(IReadOnlyList<decimal> ticketPrices)
{
    var tickets = ticketPrices.Sum();
    return tickets + 2.00m * ticketPrices.Count;
}
```

**Po (`OnlineCheckout.cs`, stała i metoda `Total`):**

```csharp
private const decimal BookingFeePerTicket = 2.00m;

public decimal Total(IReadOnlyList<decimal> ticketPrices)
{
    var tickets = ticketPrices.Sum();
    return tickets + BookingFeePerTicket * ticketPrices.Count;
}
```

**Przed (`RefundDesk.cs`, metoda `Refund`):**

```csharp
public decimal Refund(decimal paidForTickets, int percent)
{
    var share = Math.Round(paidForTickets * percent / 100, 2, MidpointRounding.AwayFromZero);
    return Math.Max(share - 3.00m, 0.00m);
}
```

**Po (`RefundDesk.cs`, stała i metoda `Refund`):**

```csharp
private const decimal RefundDeduction = 3.00m;

public decimal Refund(decimal paidForTickets, int percent)
{
    var share = Math.Round(paidForTickets * percent / 100, 2, MidpointRounding.AwayFromZero);
    return Math.Max(share - RefundDeduction, 0.00m);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** każda stała ma nazwę w języku domeny i mieszka u swojego właściciela. Marketing może znieść opłatę rezerwacyjną w promocji, nie dotykając regulaminu zwrotów.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s02 2 3`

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
**Namespace:** `Training.Workshop.M3.S03FalseAbstraction` · **Test:** `scripts/warsztat.sh --lang cs test m3/s03` (`S03EquivalenceTest`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `Pricing.Price` obsługuje bilety i karnety przez pięć parametrów, w tym flagi `bool`, z których każdy wywołujący potrzebuje tylko części. Cofamy abstrakcję do obu kas, upraszczamy martwe gałęzie i sprawdzamy, czy zostało coś wspólnego.

**Zasada:** Fałszywa abstrakcja to wspólny kod, który łączy konteksty bez wspólnej wiedzy i rośnie przez kolejne flagi. Kolejność naprawy: zabezpiecz testami, przenieś kod z powrotem do kontekstów, a wydziel tylko tę wiedzę, która się potwierdzi.

**Efekt:** Zostają dwie proste klasy, a `PassCounter` nie wie nic o formatach i okularach. Wspólnej wiedzy nie było wcale, więc świadomie niczego nowego nie wydzielamy.

### Co widzimy

`Pricing.Price` wycenia bilety i karnety (reguła sceny: karnet to 20.00 za wejście na seans 2D), sterowana flagami `bool`. Kasa biletowa podaje `quantity = 1` i `pass = false`, kasa karnetów podaje format, poranek i okulary "na wszelki wypadek".

```csharp
public decimal Price(string format, int quantity, bool pass,
                     bool morning, bool ownGlasses)
{
    decimal unit;
    if (pass)
    {
        unit = 20.00m;
    }
    else { /* format, poranek */ }
    if (format == "3D" && !ownGlasses && !pass) { /* okulary */ }
```

```csharp
return _pricing.Price("2D", entries, true, false, true);   // PassCounter
```

### Krok 1: Inline Method do obu wywołujących

**Zmiany:**

1. Ciało metody `Pricing.Price` wklejamy do `TicketCounter.Ticket` i `PassCounter.Pass` (Inline Method, ⌥⌘N, dla wszystkich użyć i z usunięciem metody).
2. Argumenty, które w wywołaniu były stałymi, stają się zmiennymi lokalnymi na początku metody: w `TicketCounter` jest to `pass`, a w `PassCounter` `format`, `pass`, `morning` i `ownGlasses`. Dzięki temu widać, które parametry nigdy nie dotyczyły danego wywołującego. Jeśli Rider wstawi wartości wprost do wyrażeń, wprowadzamy te zmienne ręcznie (Introduce Variable, ⌥⌘V).
3. Parametr `quantity` zastępuje liczba 1 w `TicketCounter` i parametr `entries` w `PassCounter`.
4. Usuwamy pustą klasę `Pricing` i pole `_pricing` w obu kasach. Flagi na razie zostają, upraszczamy je w następnym kroku.

**Przed (`Pricing.cs`, cała klasa, po kroku usunięta):**

```csharp
public sealed class Pricing
{
    public decimal Price(string format, int quantity, bool pass,
                         bool morning, bool ownGlasses)
    {
        decimal unit;
        if (pass)
        {
            unit = 20.00m;
        }
        else
        {
            unit = format switch
            {
                "IMAX" => 40.00m,
                "3D" => 32.00m,
                _ => 25.00m,
            };
            if (morning)
            {
                unit -= 5.00m;
            }
        }
        if (format == "3D" && !ownGlasses && !pass)
        {
            unit += 3.00m;
        }
        return Math.Round(unit * quantity, 2, MidpointRounding.AwayFromZero);
    }
}
```

**Przed (`TicketCounter.cs`, cała klasa):**

```csharp
public sealed class TicketCounter
{
    private readonly Pricing _pricing = new();

    public decimal Ticket(string format, bool morning, bool ownGlasses)
    {
        return _pricing.Price(format, 1, false, morning, ownGlasses);
    }
}
```

**Po (`TicketCounter.cs`, cała klasa):**

```csharp
public sealed class TicketCounter
{
    public decimal Ticket(string format, bool morning, bool ownGlasses)
    {
        var pass = false;
        decimal unit;
        if (pass)
        {
            unit = 20.00m;
        }
        else
        {
            unit = format switch
            {
                "IMAX" => 40.00m,
                "3D" => 32.00m,
                _ => 25.00m,
            };
            if (morning)
            {
                unit -= 5.00m;
            }
        }
        if (format == "3D" && !ownGlasses && !pass)
        {
            unit += 3.00m;
        }
        return Math.Round(unit * 1, 2, MidpointRounding.AwayFromZero);
    }
}
```

**Przed (`PassCounter.cs`, cała klasa):**

```csharp
public sealed class PassCounter
{
    private readonly Pricing _pricing = new();

    public decimal Pass(int entries)
    {
        return _pricing.Price("2D", entries, true, false, true);
    }
}
```

**Po (`PassCounter.cs`, cała klasa):**

```csharp
public sealed class PassCounter
{
    public decimal Pass(int entries)
    {
        var format = "2D";
        var pass = true;
        var morning = false;
        var ownGlasses = true;
        decimal unit;
        if (pass)
        {
            unit = 20.00m;
        }
        else
        {
            unit = format switch
            {
                "IMAX" => 40.00m,
                "3D" => 32.00m,
                _ => 25.00m,
            };
            if (morning)
            {
                unit -= 5.00m;
            }
        }
        if (format == "3D" && !ownGlasses && !pass)
        {
            unit += 3.00m;
        }
        return Math.Round(unit * entries, 2, MidpointRounding.AwayFromZero);
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s03` - 18 testów zielonych.
**Co powiedzieć:** najpierw cofamy abstrakcję, dopiero potem myślimy, czy jest w tym kodzie coś naprawdę wspólnego.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s03 0 1`

### Krok 2: Inline Variable i Simplify - martwe gałęzie znikają

**Zmiany:**

1. W `TicketCounter` wstawiamy wartość zmiennej `pass` w miejsca użycia (Inline Variable, ⌥⌘N). Gałąź karnetu i warunek `!pass` okazują się zbędne i znikają (⌥⏎, Rider podpowiada uproszczenie stałego warunku). Zmienna `unit` zmienia nazwę na `price`.
2. W `PassCounter` robimy to samo z `format`, `pass`, `morning` i `ownGlasses`. Zostaje tylko cena wejścia pomnożona przez liczbę wejść.
3. Stałym kwotom nadajemy nazwy (Extract Constant, ⌥⌘C): `MorningDiscount` i `Glasses3D` w `TicketCounter` oraz `PricePerEntry` w `PassCounter`.
4. Usuwamy mnożenie przez 1 i końcowe zaokrąglanie, bo wszystkie kwoty mają już dwa miejsca po przecinku, a liczby wejść są całkowite.

**Przed (`TicketCounter.cs`, cała klasa):**

```csharp
public sealed class TicketCounter
{
    public decimal Ticket(string format, bool morning, bool ownGlasses)
    {
        var pass = false;
        decimal unit;
        if (pass)
        {
            unit = 20.00m;
        }
        else
        {
            unit = format switch
            {
                "IMAX" => 40.00m,
                "3D" => 32.00m,
                _ => 25.00m,
            };
            if (morning)
            {
                unit -= 5.00m;
            }
        }
        if (format == "3D" && !ownGlasses && !pass)
        {
            unit += 3.00m;
        }
        return Math.Round(unit * 1, 2, MidpointRounding.AwayFromZero);
    }
}
```

**Po (`TicketCounter.cs`, cała klasa):**

```csharp
public sealed class TicketCounter
{
    private const decimal MorningDiscount = 5.00m;
    private const decimal Glasses3D = 3.00m;

    public decimal Ticket(string format, bool morning, bool ownGlasses)
    {
        var price = format switch
        {
            "IMAX" => 40.00m,
            "3D" => 32.00m,
            _ => 25.00m,
        };
        if (morning)
        {
            price -= MorningDiscount;
        }
        if (format == "3D" && !ownGlasses)
        {
            price += Glasses3D;
        }
        return price;
    }
}
```

**Przed (`PassCounter.cs`, cała klasa):**

```csharp
public sealed class PassCounter
{
    public decimal Pass(int entries)
    {
        var format = "2D";
        var pass = true;
        var morning = false;
        var ownGlasses = true;
        decimal unit;
        if (pass)
        {
            unit = 20.00m;
        }
        else
        {
            unit = format switch
            {
                "IMAX" => 40.00m,
                "3D" => 32.00m,
                _ => 25.00m,
            };
            if (morning)
            {
                unit -= 5.00m;
            }
        }
        if (format == "3D" && !ownGlasses && !pass)
        {
            unit += 3.00m;
        }
        return Math.Round(unit * entries, 2, MidpointRounding.AwayFromZero);
    }
}
```

**Po (`PassCounter.cs`, cała klasa):**

```csharp
public sealed class PassCounter
{
    private const decimal PricePerEntry = 20.00m;

    public decimal Pass(int entries)
    {
        return PricePerEntry * entries;
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** po rozdzieleniu okazuje się, że wspólnej wiedzy nie ma wcale - karnet nie wie nic o formatach i okularach. Nie wydzielamy nic nowego.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s03 1 2`

### Rozwiązanie i uzasadnienie

Zamiast jednej metody z pięcioma parametrami mamy dwie proste klasy. Kolejność naprawy była taka: najpierw testy (tutaj test równoważności), potem przeniesienie kodu z powrotem do obu kontekstów, a na końcu wydzielenie tylko potwierdzonej wspólnej wiedzy. W tej scenie takiej wiedzy nie było.

### Pułapki

- Dokładanie kolejnej flagi do fałszywej abstrakcji "bo już jest wspólna metoda".
- Rozdzielanie bez testów: przy flagach łatwo pomylić kolejność argumentów `bool` (argumenty nazwane, np. `ownGlasses: true`, łagodzą problem, ale go nie usuwają).

### Pytanie do sali

Ile flag `bool` ma najdłuższa metoda w waszym projekcie? Ilu wywołujących używa każdej kombinacji?

## Scena s04. DRY w testach i niezależna wyrocznia

**Temat ze slajdów:** 3.1. DRY dotyczy wiedzy, a nie tekstu
**Namespace:** `Training.Workshop.M3.S04DryTests` · **Test:** `scripts/warsztat.sh --lang cs test m3/s04` (`S04SpecsTest`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** Specyfikacja cen `TicketPriceSpecs` ma przypadki zaszyfrowane w napisach i liczy oczekiwaną cenę tym samym wzorem co produkcja. Najpierw nadajemy przypadkom czytelne nazwy, potem zastępujemy wyliczanie oczekiwania kwotami policzonymi ręcznie z regulaminu.

**Zasada:** DRY w testach obejmuje fabryki danych i wspólne helpery, ale nie oczekiwaną wartość: test liczący ją algorytmem produkcyjnym traci niezależną wyrocznię. DAMP oznacza, że każdy przypadek czyta się jak zdanie z regulaminu, nawet kosztem pewnego powtórzenia.

**Efekt:** Specyfikacja łapie błędną zniżkę studencką i mówi, który przypadek, jaka kwota oczekiwana i jaka faktyczna. Koszt: przy zmianie cennika kwoty w przykładach trzeba przeliczyć ręcznie - i to jest zamierzone.

**Różnica względem Javy:** `Tariff` to `sealed record` ze słownikami `IReadOnlyDictionary`, kopiowanymi w inicjatorach właściwości (odpowiednik `Map.copyOf`), a `Run` zwraca `IReadOnlyList<string>`.

### Co widzimy

Kod produkcyjny sceny (`Tariff`, `TicketPrice`) jest stabilny. Refaktoryzujemy specyfikację cen `TicketPriceSpecs` - w projekcie byłaby to klasa testowa xUnit, tu leży w projekcie `Training.Workshop`, żeby działał mechanizm Start/StepN. Metoda `Run` zwraca listę niespełnionych przypadków. Start jest "maksymalnie DRY": przypadki zaszyfrowane w stringach, a oczekiwana cena liczona z tej samej taryfy i tym samym wzorem co produkcja.

```csharp
private static readonly IReadOnlyList<string> Specs = ["IMAX N 20", "3D S 11", "2D E 18", "2D C 10"];
...
var @base = price.Tariff.BasePrices[p[0]];
var discount = Math.Round(@base * price.Tariff.DiscountPercents[type] / 100, 2, MidpointRounding.AwayFromZero);
var expected = @base - discount - (start.Hour < 12 ? 5.00m : 0m);
```

### Krok 1: DAMP - nazwane przykłady zamiast szyfru

**Zmiany:**

1. Pętlę po zaszyfrowanych napisach `Specs` zastępujemy w metodzie `Run` czterema wywołaniami `Check`. Każde podaje nazwę przypadku oraz jawny format, typ biletu i godzinę (zmiana ręczna).
2. Z metody `Check` znika rozbijanie napisu i tłumaczenie liter na typy biletów, bo dane przychodzą wprost w parametrach.
3. Wyliczenie oczekiwanej ceny wydzielamy do metody `ExpectedFromTariff` (Extract Method, ⌥⌘M). Dzięki temu widać wprost, że test powtarza algorytm produkcyjny.
4. Metoda `Check` nie zwraca już wartości logicznej. Sama dopisuje do listy `failures` komunikat z nazwą przypadku, ceną oczekiwaną i faktyczną. Pomocnicza metoda `Show` formatuje kwoty z dwoma miejscami po przecinku w kulturze niezmiennej.

**Przed (`TicketPriceSpecs.cs`, cała klasa):**

```csharp
public sealed class TicketPriceSpecs
{
    private static readonly IReadOnlyList<string> Specs = ["IMAX N 20", "3D S 11", "2D E 18", "2D C 10"];

    public IReadOnlyList<string> Run(TicketPrice price)
    {
        var failures = new List<string>();
        foreach (var spec in Specs)
        {
            if (!Check(price, spec))
            {
                failures.Add(spec);
            }
        }
        return failures;
    }

    private static bool Check(TicketPrice price, string spec)
    {
        var p = spec.Split(' ');
        var type = p[1] switch
        {
            "S" => "STUDENT",
            "E" => "SENIOR",
            "C" => "CHILD",
            _ => "NORMAL",
        };
        var start = new TimeOnly(int.Parse(p[2], CultureInfo.InvariantCulture), 0);
        var @base = price.Tariff.BasePrices[p[0]];
        var discount = Math.Round(@base * price.Tariff.DiscountPercents[type] / 100, 2, MidpointRounding.AwayFromZero);
        var expected = @base - discount - (start.Hour < 12 ? 5.00m : 0m);
        return price.Of(p[0], type, start) == expected;
    }
}
```

**Po (`TicketPriceSpecs.cs`, cała klasa):**

```csharp
public sealed class TicketPriceSpecs
{
    public IReadOnlyList<string> Run(TicketPrice price)
    {
        var failures = new List<string>();
        Check(price, "normalny na wieczornym IMAX", "IMAX", "NORMAL", new TimeOnly(20, 0), failures);
        Check(price, "student na porannym 3D", "3D", "STUDENT", new TimeOnly(11, 0), failures);
        Check(price, "senior na wieczornym 2D", "2D", "SENIOR", new TimeOnly(18, 0), failures);
        Check(price, "dziecko na porannym 2D", "2D", "CHILD", new TimeOnly(10, 0), failures);
        return failures;
    }

    private static void Check(TicketPrice price, string example, string format, string type, TimeOnly start,
                              List<string> failures)
    {
        var expected = ExpectedFromTariff(price.Tariff, format, type, start);
        var actual = price.Of(format, type, start);
        if (actual != expected)
        {
            failures.Add(example + ": oczekiwano " + Show(expected) + ", jest " + Show(actual));
        }
    }

    private static decimal ExpectedFromTariff(Tariff tariff, string format, string type, TimeOnly start)
    {
        var @base = tariff.BasePrices[format];
        var discount = Math.Round(@base * tariff.DiscountPercents[type] / 100, 2, MidpointRounding.AwayFromZero);
        var morning = start.Hour < 12 ? 5.00m : 0m;
        return @base - discount - morning;
    }

    private static string Show(decimal amount) => amount.ToString("0.00", CultureInfo.InvariantCulture);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s04` - 5 testów zielonych; test `Step1IsReadableButStillBlindToTheBug` pokazuje, że z błędną taryfą (zniżka studencka 20% zamiast 25%) krok 1 nadal nic nie zgłasza.
**Co powiedzieć:** czytelność poprawiona, ale test wciąż jest kopią algorytmu. Jeśli algorytm jest zły, test jest zły tak samo.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s04 0 1`

### Krok 2: Jawna oczekiwana wartość - niezależna wyrocznia

**Zmiany:**

1. Metoda `Check` dostaje nowy parametr `string expected` (Change Signature, ⌘F6).
2. W czterech wywołaniach wpisujemy kwoty policzone ręcznie z regulaminu: 40.00, 19.00, 17.50 i 10.00. Teraz oczekiwanie nie zależy od sprawdzanego kodu.
3. Usuwamy metodę `ExpectedFromTariff`, czyli kopię algorytmu produkcyjnego (Safe Delete, ⌘⌦), oraz `Show`, której jedyne pozostałe użycie wpisujemy na miejscu.

**Przed (`TicketPriceSpecs.cs`, cała klasa):**

```csharp
public sealed class TicketPriceSpecs
{
    public IReadOnlyList<string> Run(TicketPrice price)
    {
        var failures = new List<string>();
        Check(price, "normalny na wieczornym IMAX", "IMAX", "NORMAL", new TimeOnly(20, 0), failures);
        Check(price, "student na porannym 3D", "3D", "STUDENT", new TimeOnly(11, 0), failures);
        Check(price, "senior na wieczornym 2D", "2D", "SENIOR", new TimeOnly(18, 0), failures);
        Check(price, "dziecko na porannym 2D", "2D", "CHILD", new TimeOnly(10, 0), failures);
        return failures;
    }

    private static void Check(TicketPrice price, string example, string format, string type, TimeOnly start,
                              List<string> failures)
    {
        var expected = ExpectedFromTariff(price.Tariff, format, type, start);
        var actual = price.Of(format, type, start);
        if (actual != expected)
        {
            failures.Add(example + ": oczekiwano " + Show(expected) + ", jest " + Show(actual));
        }
    }

    private static decimal ExpectedFromTariff(Tariff tariff, string format, string type, TimeOnly start)
    {
        var @base = tariff.BasePrices[format];
        var discount = Math.Round(@base * tariff.DiscountPercents[type] / 100, 2, MidpointRounding.AwayFromZero);
        var morning = start.Hour < 12 ? 5.00m : 0m;
        return @base - discount - morning;
    }

    private static string Show(decimal amount) => amount.ToString("0.00", CultureInfo.InvariantCulture);
}
```

**Po (`TicketPriceSpecs.cs`, cała klasa):**

```csharp
public sealed class TicketPriceSpecs
{
    public IReadOnlyList<string> Run(TicketPrice price)
    {
        var failures = new List<string>();
        Check(price, "normalny na wieczornym IMAX", "IMAX", "NORMAL", new TimeOnly(20, 0), "40.00", failures);
        Check(price, "student na porannym 3D", "3D", "STUDENT", new TimeOnly(11, 0), "19.00", failures);
        Check(price, "senior na wieczornym 2D", "2D", "SENIOR", new TimeOnly(18, 0), "17.50", failures);
        Check(price, "dziecko na porannym 2D", "2D", "CHILD", new TimeOnly(10, 0), "10.00", failures);
        return failures;
    }

    private static void Check(TicketPrice price, string example, string format, string type, TimeOnly start,
                              string expected, List<string> failures)
    {
        var actual = price.Of(format, type, start);
        if (actual != decimal.Parse(expected, CultureInfo.InvariantCulture))
        {
            failures.Add(example + ": oczekiwano " + expected + ", jest "
                + actual.ToString("0.00", CultureInfo.InvariantCulture));
        }
    }
}
```

**Uruchom:** test zielony; `Step2CatchesBrokenStudentDiscount` pokazuje komunikat `student na porannym 3D: oczekiwano 19.00, jest 20.60`.
**Co powiedzieć:** wspólny helper `Check` zostaje - współdzielenie fabryki przypadku i formatu komunikatu to dobre DRY w testach. Wyrocznia musi być niezależna od kodu, który sprawdza.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s04 1 2`

### Rozwiązanie i uzasadnienie

DAMP (Descriptive And Meaningful Phrases): każdy przypadek czyta się jak zdanie z regulaminu, oczekiwanie pochodzi z regulaminu, nie z taryfy. Kwoty policz na sali: 32.00 - 25% = 24.00, rano -5.00 = 19.00. W prawdziwym projekcie xUnit te same przykłady byłyby wierszami `[InlineData("student na porannym 3D", "3D", "STUDENT", 11, "19.00")]` - nazwa przypadku i jawna kwota w jednym wierszu.

### Pułapki

- "Test sprawdza, czy kod robi to, co robi" - oczekiwanie liczone kodem produkcyjnym lub jego kopią.
- Przesadne DRY w testach: jeden parametryzowany helper z szyfrem zamiast czytelnych przykładów.
- Odwrotna skrajność: kopiowanie całego przygotowania danych w każdym teście zamiast fabryki.

### Pytanie do sali

W którym waszym teście oczekiwana wartość jest wyliczana, a nie wpisana? Co by się stało, gdyby wzór był zły?

## Scena s05. KISS - złożoność wprowadzona kontra istotna

**Temat ze slajdów:** 3.1. KISS: najprostsze rozwiązanie, które jest poprawne
**Namespace:** `Training.Workshop.M3.S05Kiss` · **Test:** `scripts/warsztat.sh --lang cs test m3/s05` (`S05EquivalenceTest`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `SeatCounter` wybiera rodzaj miejsc napisem i refleksją, a wolne miejsca liczy wyrażeniem regularnym. Zastępujemy to dwiema jawnymi metodami i zwykłą pętlą po znakach.

**Zasada:** KISS to najmniej złożone rozwiązanie, które poprawnie realizuje aktualne wymagania. Celuje w złożoność wprowadzoną (refleksja, sprytne mechanizmy), a złożoność istotną zostawia, tylko ją nazywa - nie myl go z najmniejszą liczbą linii.

**Efekt:** Literówka w rodzaju miejsc nie przejdzie kompilacji, a Find Usages znów pokazuje przepływ. Reguły istotne, jak miejsce zablokowane czy początek strefy VIP, zostają i pilnuje ich test.

**Różnica względem Javy:** refleksja szuka prywatnej metody instancji `kind + "Rows"` z wielką literą (dla `"all"` jest to `AllRows`, a dla `"vip"` `VipRows`) przez `GetMethod(..., BindingFlags.NonPublic | BindingFlags.Instance)`; brak metody daje `InvalidOperationException("nieznany rodzaj miejsc: ...")`. Strumienie Javy to LINQ (`Enumerable.Range`, `SelectMany`, `Regex.Matches`), a `subList` to `Skip(...).ToList()`.

### Co widzimy

`SeatCounter` liczy wolne miejsca w sali (`'.'` wolne, `'X'` zajęte, `'B'` zablokowane, `' '` przejście) oraz wolne miejsca VIP. Rodzaj miejsc wybierany jest stringiem i refleksją, a liczenie idzie przez wyrażenie regularne z nazwaną grupą. Analizator zgłasza `AllRows` i `VipRows` jako nieużywane (IDE0051), więc Start musi je uciszać atrybutem `[SuppressMessage(..., Justification = "wołane refleksją")]` - to już sygnał, że przepływ jest ukryty.

```csharp
var name = char.ToUpperInvariant(kind[0]) + kind[1..] + "Rows";
var rows = GetType().GetMethod(name, BindingFlags.NonPublic | BindingFlags.Instance)
    ?? throw new InvalidOperationException("nieznany rodzaj miejsc: " + kind);
var selected = (IEnumerable<string>)rows.Invoke(this, [hall])!;
return selected.SelectMany(row => Free.Matches(row).Select(m => m.Groups["seat"].Value)).LongCount();
```

### Krok 1: Replace Parameter with Explicit Methods

**Zmiany:**

1. Wywołania `FreeSeats(hall, "all")` i `FreeSeats(hall, "vip")` zastępujemy dwiema jawnymi metodami: `FreeSeats` dla całej sali i `FreeVipSeats` dla strefy VIP (zmiana ręczna).
2. Wybór rzędów z metod `AllRows` i `VipRows` przechodzi do nowych metod, a samo liczenie do wspólnej metody `CountFree`.
3. Usuwamy metodę z refleksją, `using System.Reflection` i atrybuty `[SuppressMessage]`. Wyrażenie regularne na razie zostaje.

**Przed (`SeatCounter.cs`, cała klasa):**

```csharp
public sealed class SeatCounter
{
    private static readonly Regex Free = new(@"(?<seat>\.)");

    public string Summary(Hall hall)
    {
        return "wolne: " + FreeSeats(hall, "all") + ", wolne VIP: " + FreeSeats(hall, "vip");
    }

    internal long FreeSeats(Hall hall, string kind)
    {
        var name = char.ToUpperInvariant(kind[0]) + kind[1..] + "Rows";
        var rows = GetType().GetMethod(name, BindingFlags.NonPublic | BindingFlags.Instance)
            ?? throw new InvalidOperationException("nieznany rodzaj miejsc: " + kind);
        var selected = (IEnumerable<string>)rows.Invoke(this, [hall])!;
        return selected.SelectMany(row => Free.Matches(row).Select(m => m.Groups["seat"].Value)).LongCount();
    }

    [SuppressMessage("CodeQuality", "IDE0051:Remove unused private members", Justification = "wołane refleksją")]
    private IEnumerable<string> AllRows(Hall hall)
    {
        return hall.Rows;
    }

    [SuppressMessage("CodeQuality", "IDE0051:Remove unused private members", Justification = "wołane refleksją")]
    private IEnumerable<string> VipRows(Hall hall)
    {
        return Enumerable.Range(1, hall.Rows.Count)
            .Where(n => n >= hall.VipFromRow)
            .Select(n => hall.Rows[n - 1]);
    }
}
```

**Po (`SeatCounter.cs`, cała klasa):**

```csharp
public sealed class SeatCounter
{
    private static readonly Regex Free = new(@"(?<seat>\.)");

    public string Summary(Hall hall)
    {
        return "wolne: " + FreeSeats(hall) + ", wolne VIP: " + FreeVipSeats(hall);
    }

    private static long FreeSeats(Hall hall)
    {
        return CountFree(hall.Rows);
    }

    private static long FreeVipSeats(Hall hall)
    {
        return CountFree(Enumerable.Range(1, hall.Rows.Count)
            .Where(n => n >= hall.VipFromRow)
            .Select(n => hall.Rows[n - 1]));
    }

    private static long CountFree(IEnumerable<string> rows)
    {
        return rows.SelectMany(row => Free.Matches(row).Select(m => m.Groups["seat"].Value)).LongCount();
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s05` - 12 testów zielonych.
**Co powiedzieć:** literówka w `"vip"` wybuchała dopiero w czasie działania programu; teraz nie przejdzie kompilacji. Przepływ znów widać w IDE, bo działa Find Usages (⌥F7), a atrybut uciszający analizator nie jest już potrzebny.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s05 0 1`

### Krok 2: Substitute Algorithm - zwykłe pętle

**Zmiany:**

1. Nowa metoda `VipRows` oblicza indeks pierwszego rzędu VIP i zwraca resztę listy przez `Skip(...).ToList()`. `Math.Clamp` pilnuje, żeby indeks nie wyszedł poza zakres rzędów.
2. Nowa metoda `FreeIn` liczy wolne miejsca dwiema zwykłymi pętlami: po rzędach i po znakach w rzędzie. Zastępuje wyrażenie regularne z `CountFree`.
3. Stała `Free` jest teraz znakiem `'.'`, a nie wzorcem, więc wprost mówi, co znaczy wolne miejsce.
4. Metoda `Summary` woła `FreeIn` dla wszystkich rzędów i dla rzędów VIP. Metody `FreeSeats`, `FreeVipSeats` i `CountFree` nie są już potrzebne i znikają.

**Przed (`SeatCounter.cs`, cała klasa):**

```csharp
public sealed class SeatCounter
{
    private static readonly Regex Free = new(@"(?<seat>\.)");

    public string Summary(Hall hall)
    {
        return "wolne: " + FreeSeats(hall) + ", wolne VIP: " + FreeVipSeats(hall);
    }

    private static long FreeSeats(Hall hall)
    {
        return CountFree(hall.Rows);
    }

    private static long FreeVipSeats(Hall hall)
    {
        return CountFree(Enumerable.Range(1, hall.Rows.Count)
            .Where(n => n >= hall.VipFromRow)
            .Select(n => hall.Rows[n - 1]));
    }

    private static long CountFree(IEnumerable<string> rows)
    {
        return rows.SelectMany(row => Free.Matches(row).Select(m => m.Groups["seat"].Value)).LongCount();
    }
}
```

**Po (`SeatCounter.cs`, cała klasa):**

```csharp
public sealed class SeatCounter
{
    private const char Free = '.';

    public string Summary(Hall hall)
    {
        return "wolne: " + FreeIn(hall.Rows) + ", wolne VIP: " + FreeIn(VipRows(hall));
    }

    private static IReadOnlyList<string> VipRows(Hall hall)
    {
        var firstVipIndex = Math.Clamp(hall.VipFromRow - 1, 0, hall.Rows.Count);
        return hall.Rows.Skip(firstVipIndex).ToList();
    }

    private static int FreeIn(IReadOnlyList<string> rows)
    {
        var free = 0;
        foreach (var row in rows)
        {
            foreach (var seat in row)
            {
                if (seat == Free)
                {
                    free++;
                }
            }
        }
        return free;
    }
}
```

**Uruchom:** test zielony, także dla rzędu z `'B'` i przejściem.
**Co powiedzieć:** złożoność istotna zostaje (co to jest wolne miejsce, od którego rzędu VIP, obcięcie `VipFromRow` do zakresu), ale jest nazwana. Zniknęła tylko złożoność wprowadzona.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s05 1 2`

### Rozwiązanie i uzasadnienie

KISS to najmniej złożone rozwiązanie, które **poprawnie** realizuje wymagania. Test z zablokowanym miejscem i przejściem pilnuje, że uproszczenie nie zgubiło przypadku.

### Pułapki

- Uproszczenie, które pomija przypadek brzegowy (np. `'B'` liczone jako wolne) - "prostsze, ale błędne".
- Mylenie KISS z najmniejszą liczbą linii: jednolinijkowy regex (albo łańcuch LINQ) jest krótszy, ale trudniejszy.

### Pytanie do sali

Jaki "sprytny" mechanizm (refleksja, atrybuty, konwencje nazw) w waszym kodzie ukrywa przepływ sterowania? Czy daje coś, czego nie da zwykłe wywołanie?

## Scena s06. YAGNI - silnik reguł dla dwóch reguł

**Temat ze slajdów:** 3.1. YAGNI: buduj dla dzisiejszej potrzeby
**Namespace:** `Training.Workshop.M3.S06Yagni` · **Test:** `scripts/warsztat.sh --lang cs test m3/s06` (`S06EquivalenceTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `TicketPricer` to silnik z rejestrem pluginów, konfiguracją napisem i kontekstem `IDictionary` - dla dokładnie dwóch reguł. W trzech krokach usuwamy rejestr, zastępujemy słownik typowanymi danymi i wklejamy reguły do jednej klasy.

**Zasada:** YAGNI mówi, żeby nie budować zdolności potrzebnej tylko dla przewidywanego wymagania. Nie zabrania testów, refaktoryzacji ani nazwanych metod - to one pozwalają bezpiecznie odłożyć abstrakcję do chwili, gdy pojawi się realna potrzeba. To praktyczna wersja ostatniego odpowiedzialnego momentu: decyzję o mechanizmie rozszerzeń odkładamy, dopóki nie znamy jego kształtu, a usunięcie spekulacji jest drzwiami dwukierunkowymi.

**Efekt:** Z pięciu typów zostaje jedna klasa z dwiema nazwanymi regułami, a literówka w nazwie reguły nie skompiluje się. Gdy przyjdzie trzecia reguła z innym właścicielem, abstrakcję trzeba będzie wprowadzić ponownie.

**Różnica względem Javy:** kontekst to `IDictionary<string, object>` z rzutowaniami `(TimeOnly)` i `(int)`, fabryki pluginów to `Func<IPricingRule>`, a priorytet reguły to właściwość `Priority`.

### Co widzimy

`TicketPricer` to spekulatywny silnik: rejestr pluginów, konfiguracja napisem `"morning,vip"`, priorytety i kontekst `IDictionary<string, object>`. Obsługuje dokładnie dwie reguły (poranek -5.00, VIP +10.00), które nie zależą od kolejności.

```csharp
var context = new Dictionary<string, object>
{
    ["format"] = quote.Format,
    ["start"] = quote.Start,
    ["row"] = quote.Row,
    ["vipFromRow"] = quote.VipFromRow,
};
var price = BasePrice(quote.Format);
foreach (var rule in _registry.Resolve(_activeRules))
{
    if (rule.AppliesTo(context))
    {
        price = rule.Apply(context, price);
    }
}
```

Na żywo: zmień w konstruktorze `"morning,vip"` na `"morning,vlp"` i uruchom test - błąd konfiguracji wychodzi dopiero w runtime (`ArgumentException: brak reguly: vlp`). Cofnij zmianę.

### Krok 1: Inline Class - rejestr pluginów znika

**Zmiany:**

1. W `TicketPricer` usuwamy pola `_registry` i `_activeRules` oraz oba konstruktory. W ich miejsce wchodzi pole `_rules` typu `IReadOnlyList<IPricingRule>` z listą `[new MorningRule(), new VipRule()]` (Inline Class).
2. Pętla w `Price` iteruje po `_rules` zamiast po `_registry.Resolve(_activeRules)`.
3. Plik `RuleRegistry.cs` znika - klasa nie ma już żadnego klienta.
4. Z interfejsu `IPricingRule` oraz z `MorningRule` i `VipRule` usuwamy właściwość `Priority` - była potrzebna tylko do sortowania w rejestrze.

**Przed (`TicketPricer.cs`):**

```csharp
private readonly RuleRegistry _registry;
private readonly string _activeRules;

public TicketPricer()
    : this(RuleRegistry.WithDefaults(), "morning,vip")
{
}

public TicketPricer(RuleRegistry registry, string activeRules)
{
    _registry = registry;
    _activeRules = activeRules;
}
```

**Po (`TicketPricer.cs`):**

```csharp
private readonly IReadOnlyList<IPricingRule> _rules = [new MorningRule(), new VipRule()];

public decimal Price(TicketQuote quote)
{
    var context = new Dictionary<string, object>
    {
        ["format"] = quote.Format,
        ["start"] = quote.Start,
        ["row"] = quote.Row,
        ["vipFromRow"] = quote.VipFromRow,
    };
    var price = BasePrice(quote.Format);
    foreach (var rule in _rules)
    {
        if (rule.AppliesTo(context))
        {
            price = rule.Apply(context, price);
        }
    }
    return Math.Round(price, 2, MidpointRounding.AwayFromZero);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s06` - 16 testów zielonych.
**Co powiedzieć:** konfiguracja napisem nie miała żadnego klienta. Teraz literówka w nazwie reguły nie skompiluje się.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s06 0 1`

### Krok 2: Change Signature - typowane dane zamiast słownika

**Zmiany:**

1. W `IPricingRule` metoda `AppliesTo` zmienia typ parametru z `IDictionary<string, object>` na `TicketQuote`, a `Apply` traci parametr kontekstu - zostaje samo `decimal price` (Change Signature).
2. `MorningRule` i `VipRule` dostosowują sygnatury i czytają pola rekordu (`quote.Start.Hour`, `quote.Row`, `quote.VipFromRow`) - rzutowania `(TimeOnly)` i `(int)` znikają.
3. W `TicketPricer.Price` usuwamy budowanie słownika `context`; pętla woła `rule.AppliesTo(quote)` i `rule.Apply(price)`.

**Przed (`IPricingRule.cs`):**

```csharp
public interface IPricingRule
{
    bool AppliesTo(IDictionary<string, object> context);

    decimal Apply(IDictionary<string, object> context, decimal price);
}
```

**Po (`IPricingRule.cs`):**

```csharp
public interface IPricingRule
{
    bool AppliesTo(TicketQuote quote);

    decimal Apply(decimal price);
}
```

**Przed (`VipRule.cs`):**

```csharp
public bool AppliesTo(IDictionary<string, object> context)
{
    return (int)context["row"] >= (int)context["vipFromRow"];
}

public decimal Apply(IDictionary<string, object> context, decimal price)
{
    return price + 10.00m;
}
```

**Po (`VipRule.cs`):**

```csharp
public bool AppliesTo(TicketQuote quote)
{
    return quote.Row >= quote.VipFromRow;
}

public decimal Apply(decimal price)
{
    return price + 10.00m;
}
```

**Po (`MorningRule.cs`):** (analogicznie)

```csharp
public bool AppliesTo(TicketQuote quote)
{
    return quote.Start.Hour < 12;
}

public decimal Apply(decimal price)
{
    return price - 5.00m;
}
```

**Po (`TicketPricer.cs`):**

```csharp
public decimal Price(TicketQuote quote)
{
    var price = BasePrice(quote.Format);
    foreach (var rule in _rules)
    {
        if (rule.AppliesTo(quote))
        {
            price = rule.Apply(price);
        }
    }
    return Math.Round(price, 2, MidpointRounding.AwayFromZero);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** generyczny kontekst to typowa spekulacja "reguła może potrzebować czegokolwiek". Kompilator znów pilnuje nazw pól.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s06 1 2`

### Krok 3: Inline Class dla reguł, Safe Delete interfejsu

**Zmiany:**

1. W `TicketPricer` powstają prywatne metody `IsMorning(TicketQuote)` i `IsVip(TicketQuote)` z warunkami przeniesionymi z `AppliesTo` obu reguł (Inline Class).
2. Pętla po `_rules` w `Price` zamienia się w dwa `if`: rabat poranny odejmuje, dopłata VIP dodaje; pole `_rules` znika. Zaokrąglenie `Math.Round` nie jest już potrzebne - metoda zwraca `price` wprost.
3. Kwoty `5.00m` i `10.00m` stają się stałymi `MorningDiscount` i `VipSurcharge` (Introduce Constant).
4. Pliki `MorningRule.cs`, `VipRule.cs` i `IPricingRule.cs` znikają - nie mają już klientów.

**Przed:**

```csharp
private readonly IReadOnlyList<IPricingRule> _rules = [new MorningRule(), new VipRule()];

public decimal Price(TicketQuote quote)
{
    var price = BasePrice(quote.Format);
    foreach (var rule in _rules)
    {
        if (rule.AppliesTo(quote))
        {
            price = rule.Apply(price);
        }
    }
    return Math.Round(price, 2, MidpointRounding.AwayFromZero);
}
```

**Po:**

```csharp
private const decimal MorningDiscount = 5.00m;
private const decimal VipSurcharge = 10.00m;

public decimal Price(TicketQuote quote)
{
    var price = BasePrice(quote.Format);
    if (IsMorning(quote))
    {
        price -= MorningDiscount;
    }
    if (IsVip(quote))
    {
        price += VipSurcharge;
    }
    return price;
}

private static bool IsMorning(TicketQuote quote)
{
    return quote.Start.Hour < 12;
}

private static bool IsVip(TicketQuote quote)
{
    return quote.Row >= quote.VipFromRow;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** YAGNI nie zabrania testów, nazwanych metod ani szwu testowego - cena liczona jest z danych wejściowych, bez zegara i stanu statycznego, więc każdą regułę łatwo sprawdzić. Gdy pojawi się trzecia reguła z innym właścicielem, wydzielimy abstrakcję wtedy.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s06 2 3`

### Rozwiązanie i uzasadnienie

Przejdź z salą pięć pytań ze slajdu o YAGNI (3.1): aktualne wymaganie (2 reguły), nazwa w języku problemu (brak: "plugin", "registry"), czy upraszcza aktualny przypadek (nie), koszt usunięcia (niski - pokazaliśmy). Z pięciu typów została jedna klasa.

### Pułapki

- "YAGNI, więc bez testów" - odwrotnie: testy i małe kroki pozwalają bezpiecznie odraczać decyzje.
- Usunięcie abstrakcji, która chroni aktualną, realną granicę (np. port do bazy) - to nie spekulacja.

### Pytanie do sali

Który mechanizm rozszerzeń w waszym systemie ma dziś jedną albo dwie implementacje? Jaki sygnał powiedziałby, że czas go wprowadzić ponownie?

## Scena s07. SRP - raport dla dwóch aktorów

**Temat ze slajdów:** 3.2. SRP: jeden aktor, jeden powód zmiany
**Namespace:** `Training.Workshop.M3.S07Srp` · **Test:** `scripts/warsztat.sh --lang cs test m3/s07` (`S07EquivalenceTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `DailyReport` składa raport dla księgowości i marketingu, a wspólny helper `Revenue` sprawia, że zmiana dla jednego aktora cicho zmienia kwoty drugiego. Wydzielamy sekcje, rozdzielamy helper i tworzymy klasę na każdego aktora.

**Zasada:** SRP mówi, że moduł powinien odpowiadać przed jednym aktorem, czyli mieć jeden powód zmiany. To nie jest "klasa robi jedną rzecz" ani jedna metoda na klasę - klasa może mieć kilka metod, jeśli wszystkie zmieniają się dla tego samego aktora.

**Efekt:** Zmiana definicji hitu dotyka tylko `MarketingSection`, a zmiana stawki VAT tylko `AccountingSection`. Koszt: dwie identyczne dziś formuły, powtórzone świadomie, bo to kod, a nie wspólna wiedza.

**Różnica względem Javy:** `TreeMap` to `SortedDictionary<string, decimal>(StringComparer.Ordinal)`, a `merge` to `GetValueOrDefault(...) + ...`. Klasy sekcji w kroku 3 są `internal` (odpowiednik widoczności pakietowej).

### Co widzimy

`DailyReport.Render` składa raport dla księgowości (przychód brutto i netto wg VAT 8% i 23%) i dla marketingu (hit dnia, liczba biletów). Obie części korzystają ze wspólnego helpera `Revenue`. Gdy marketing poprosi "hit dnia licz bez baru", poprawka helpera po cichu zmieni też "Razem brutto" dla księgowości.

```csharp
private static decimal Revenue(Sale sale)
{
    return sale.TicketRevenue + sale.BarRevenue;
}
...
total += Revenue(sale);                                                     // księgowość
byTitle[sale.Title] = byTitle.GetValueOrDefault(sale.Title) + Revenue(sale); // marketing
```

### Krok 1: Extract Method według aktora

**Zmiany:**

1. Blok pod komentarzem `// księgowość` trafia do prywatnej metody `AccountingSection(IReadOnlyList<Sale>)` z własnym `StringBuilder`, zwracającej `string` (Extract Method).
2. Blok pod `// marketing` tak samo trafia do metody `MarketingSection(...)`.
3. `Render` skleja wyniki obu metod, a komentarze znikają - aktorów nazywają teraz metody.

**Przed:**

```csharp
public string Render(IReadOnlyList<Sale> sales)
{
    var @out = new StringBuilder();
    // księgowość
    var tickets = 0.00m;
    var bar = 0.00m;
    foreach (var sale in sales)
    {
        tickets += sale.TicketRevenue;
        bar += sale.BarRevenue;
    }
    @out.Append("KSIEGOWOSC\n");
    @out.Append(CultureInfo.InvariantCulture, $"Bilety brutto {tickets:0.00}, netto {Net(tickets, 8):0.00}\n");
    @out.Append(CultureInfo.InvariantCulture, $"Bar brutto {bar:0.00}, netto {Net(bar, 23):0.00}\n");
    var total = 0.00m;
    foreach (var sale in sales)
    {
        total += Revenue(sale);
    }
    @out.Append(CultureInfo.InvariantCulture, $"Razem brutto {total:0.00}\n");
    // marketing
    @out.Append("MARKETING\n");
    var byTitle = new SortedDictionary<string, decimal>(StringComparer.Ordinal);
    var sold = 0;
    foreach (var sale in sales)
    {
        byTitle[sale.Title] = byTitle.GetValueOrDefault(sale.Title) + Revenue(sale);
        sold += sale.Tickets;
    }
    var hit = "brak";
    var best = 0m;
    foreach (var (title, amount) in byTitle)
    {
        if (amount > best)
        {
            hit = string.Create(CultureInfo.InvariantCulture, $"{title} ({amount:0.00})");
            best = amount;
        }
    }
    @out.Append("Hit dnia: ").Append(hit).Append('\n');
    @out.Append("Sprzedanych biletow: ").Append(sold).Append('\n');
    return @out.ToString();
}
```

**Po:** (helpery `Revenue` i `Net` zostają bez zmian)

```csharp
public string Render(IReadOnlyList<Sale> sales)
{
    return AccountingSection(sales) + MarketingSection(sales);
}

private static string AccountingSection(IReadOnlyList<Sale> sales)
{
    var @out = new StringBuilder();
    var tickets = 0.00m;
    var bar = 0.00m;
    foreach (var sale in sales)
    {
        tickets += sale.TicketRevenue;
        bar += sale.BarRevenue;
    }
    @out.Append("KSIEGOWOSC\n");
    @out.Append(CultureInfo.InvariantCulture, $"Bilety brutto {tickets:0.00}, netto {Net(tickets, 8):0.00}\n");
    @out.Append(CultureInfo.InvariantCulture, $"Bar brutto {bar:0.00}, netto {Net(bar, 23):0.00}\n");
    var total = 0.00m;
    foreach (var sale in sales)
    {
        total += Revenue(sale);
    }
    @out.Append(CultureInfo.InvariantCulture, $"Razem brutto {total:0.00}\n");
    return @out.ToString();
}

private static string MarketingSection(IReadOnlyList<Sale> sales)
{
    var @out = new StringBuilder();
    @out.Append("MARKETING\n");
    var byTitle = new SortedDictionary<string, decimal>(StringComparer.Ordinal);
    var sold = 0;
    foreach (var sale in sales)
    {
        byTitle[sale.Title] = byTitle.GetValueOrDefault(sale.Title) + Revenue(sale);
        sold += sale.Tickets;
    }
    var hit = "brak";
    var best = 0m;
    foreach (var (title, amount) in byTitle)
    {
        if (amount > best)
        {
            hit = string.Create(CultureInfo.InvariantCulture, $"{title} ({amount:0.00})");
            best = amount;
        }
    }
    @out.Append("Hit dnia: ").Append(hit).Append('\n');
    @out.Append("Sprzedanych biletow: ").Append(sold).Append('\n');
    return @out.ToString();
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s07` - 12 testów zielonych (w tym remis tytułów i dzień bez sprzedaży).
**Co powiedzieć:** komentarze nazywały aktorów - teraz nazywają je metody. Helper `Revenue` nadal wiąże oba światy.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s07 0 1`

### Krok 2: Rozdziel wspólny helper według aktora

**Zmiany:**

1. Kopiujemy metodę `Revenue`, a kopia dostaje nazwę `Popularity` - formuła na dziś identyczna.
2. `MarketingSection` liczy popularność przez `Popularity(sale)`; `AccountingSection` dalej używa `Revenue`.
3. Obie metody dostają komentarz dokumentacyjny `/// <summary>` z aktorem-właścicielem.

**Przed:**

```csharp
byTitle[sale.Title] = byTitle.GetValueOrDefault(sale.Title) + Revenue(sale);
...
private static decimal Revenue(Sale sale)
{
    return sale.TicketRevenue + sale.BarRevenue;
}
```

**Po:**

```csharp
byTitle[sale.Title] = byTitle.GetValueOrDefault(sale.Title) + Popularity(sale);
```

```csharp
/// <summary>Księgowość: przychód brutto seansu.</summary>
private static decimal Revenue(Sale sale)
{
    return sale.TicketRevenue + sale.BarRevenue;
}

/// <summary>Marketing: miara popularności filmu (dziś: bilety + bar).</summary>
private static decimal Popularity(Sale sale)
{
    return sale.TicketRevenue + sale.BarRevenue;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** świadomie powtarzamy kod, nie wiedzę - dziś formuły są równe przypadkiem. To lekcja z DRY (slajd 3.1: dwie identyczne dziś formuły to nie duplikacja wiedzy) w kontekście SRP.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s07 1 2`

### Krok 3: Extract Class - klasa na aktora

**Zmiany:**

1. Nowy plik `AccountingSection.cs`: klasa `internal sealed AccountingSection` przejmuje metodę sekcji księgowości (pod nazwą `Render`) oraz helpery `Revenue` i `Net` (Extract Class).
2. Nowy plik `MarketingSection.cs`: klasa `internal sealed MarketingSection` przejmuje sekcję marketingu (też jako `Render`) i helper `Popularity`.
3. `DailyReport` zostaje z polami `_accounting` i `_marketing` i tylko skleja wyniki obu `Render`; przeniesione metody znikają z `DailyReport` razem z dyrektywami `using System.Globalization` i `using System.Text`.

**Przed (`DailyReport.cs`):** (ciała metod jak w kroku 2)

```csharp
public sealed class DailyReport
{
    public string Render(IReadOnlyList<Sale> sales)
    {
        return AccountingSection(sales) + MarketingSection(sales);
    }

    private static string AccountingSection(IReadOnlyList<Sale> sales) { ... }

    private static string MarketingSection(IReadOnlyList<Sale> sales) { ... }

    private static decimal Revenue(Sale sale) { ... }

    private static decimal Popularity(Sale sale) { ... }

    private static decimal Net(decimal gross, int vatPercent) { ... }
}
```

**Po (`DailyReport.cs`):**

```csharp
public sealed class DailyReport
{
    private readonly AccountingSection _accounting = new();
    private readonly MarketingSection _marketing = new();

    public string Render(IReadOnlyList<Sale> sales)
    {
        return _accounting.Render(sales) + _marketing.Render(sales);
    }
}
```

**Po (`AccountingSection.cs`, nowy plik):**

```csharp
using System.Globalization;
using System.Text;

/// <summary>Aktor - księgowość. Zmienia się, gdy zmieniają się stawki VAT lub wymogi sprawozdań.</summary>
internal sealed class AccountingSection
{
    internal string Render(IReadOnlyList<Sale> sales)
    {
        var @out = new StringBuilder();
        var tickets = 0.00m;
        var bar = 0.00m;
        foreach (var sale in sales)
        {
            tickets += sale.TicketRevenue;
            bar += sale.BarRevenue;
        }
        @out.Append("KSIEGOWOSC\n");
        @out.Append(CultureInfo.InvariantCulture, $"Bilety brutto {tickets:0.00}, netto {Net(tickets, 8):0.00}\n");
        @out.Append(CultureInfo.InvariantCulture, $"Bar brutto {bar:0.00}, netto {Net(bar, 23):0.00}\n");
        var total = 0.00m;
        foreach (var sale in sales)
        {
            total += Revenue(sale);
        }
        @out.Append(CultureInfo.InvariantCulture, $"Razem brutto {total:0.00}\n");
        return @out.ToString();
    }

    private static decimal Revenue(Sale sale)
    {
        return sale.TicketRevenue + sale.BarRevenue;
    }

    private static decimal Net(decimal gross, int vatPercent)
    {
        return Math.Round(gross * 100 / (100 + vatPercent), 2, MidpointRounding.AwayFromZero);
    }
}
```

**Po (`MarketingSection.cs`, nowy plik):**

```csharp
using System.Globalization;
using System.Text;

/// <summary>Aktor - marketing. Zmienia się, gdy marketing zmienia definicję "hitu".</summary>
internal sealed class MarketingSection
{
    internal string Render(IReadOnlyList<Sale> sales)
    {
        var @out = new StringBuilder();
        @out.Append("MARKETING\n");
        var byTitle = new SortedDictionary<string, decimal>(StringComparer.Ordinal);
        var sold = 0;
        foreach (var sale in sales)
        {
            byTitle[sale.Title] = byTitle.GetValueOrDefault(sale.Title) + Popularity(sale);
            sold += sale.Tickets;
        }
        var hit = "brak";
        var best = 0m;
        foreach (var (title, amount) in byTitle)
        {
            if (amount > best)
            {
                hit = string.Create(CultureInfo.InvariantCulture, $"{title} ({amount:0.00})");
                best = amount;
            }
        }
        @out.Append("Hit dnia: ").Append(hit).Append('\n');
        @out.Append("Sprzedanych biletow: ").Append(sold).Append('\n');
        return @out.ToString();
    }

    private static decimal Popularity(Sale sale)
    {
        return sale.TicketRevenue + sale.BarRevenue;
    }
}
```

**Uruchom:** test zielony - dokument identyczny co do znaku.
**Co powiedzieć:** `DailyReport` koordynuje, ale nie zna polityk. Zmiana definicji hitu dotyka tylko `MarketingSection`, zmiana stawki VAT tylko `AccountingSection`.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s07 2 3`

### Rozwiązanie i uzasadnienie

Odpowiedzialność = aktor i jego powód zmiany, nie "jedna rzecz". `AccountingSection` ma trzy metody i to jest w porządku: wszystkie zmieniają się dla księgowości.

### Pułapki

- Dzielenie na klasy "po jednej metodzie" zamiast według aktora.
- Zostawienie wspólnego helpera między nowymi klasami (np. w statycznej klasie `ReportUtils` albo metodzie rozszerzającej) - powrót do problemu.

### Pytanie do sali

Kto w waszej organizacji zgłasza zmiany do największej klasy w systemie? Ilu to różnych aktorów?

## Scena s08. OCP na wybranej osi - formaty seansu

**Temat ze slajdów:** 3.2. OCP: zamknij kod na jedną, wybraną oś zmian
**Namespace:** `Training.Workshop.M3.S08Ocp` · **Test:** `scripts/warsztat.sh --lang cs test m3/s08` (`S08EquivalenceTest`, `S08NewFormatTest`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** Wiedza o formatach seansu jest rozsiana po trzech `switch` na napisach, więc nowy format wymaga edycji wielu miejsc. Zamieniamy napisy na enum, przenosimy dane formatów do typu `Format` i dodajemy 4DX jedną linią.

**Zasada:** OCP to możliwość rozszerzenia wybranego zachowania bez modyfikowania stabilnej części. Zamyka się kod na jedną, realnie rosnącą oś zmian, nie na wszystkie naraz, a nie każdy `switch` łamie OCP - wyrażenie `switch` na enumie bez gałęzi `_` bywa dobrym modelem zamkniętego zbioru.

**Efekt:** Dodanie formatu to zmiana tylko w `Format`, a `ScreeningOffer` nie zmienia się ani o znak. Na inne osie, na przykład nową dopłatę, klasa nadal nie jest zamknięta - i nie musi.

**Różnica względem Javy:** enum C# nie niesie danych (nie ma pól ani konstruktora jak enum Javy). Krok 1 to zwykły `enum Format { TwoD, ThreeD, Imax }`, a parsowanie kodu jest statycznym członkiem rozszerzenia C# 14 (`extension(Format)` w klasie `FormatCodes`), więc wywołanie `Format.Parse(code)` wygląda jak w Javie. Żeby brak obsługi nowej stałej był błędem kompilacji, plik ma `#pragma warning disable CS8524` (ostrzeżenie o wartościach spoza enuma), a niepełny `switch` daje CS8509, traktowane jako błąd. W kroku 2 `Format` staje się `sealed class` ze statycznymi instancjami (`TwoD`, `ThreeD`, `Imax`), prywatnym konstruktorem i właściwościami `BasePrice`, `NeedsGlasses`, `Label` - diff kroku 2 zmienia więc rodzaj typu z enuma na klasę, co warto skomentować przy pokazie.

### Co widzimy

Wiedza o formatach (2D, 3D, IMAX) jest rozsiana po trzech `switch` na stringu: cena bazowa, okulary 3D, etykieta. Kino kupuje salę 4DX - trzeba edytować każdy `switch`, a zapomniany trafi do gałęzi `_`.

```csharp
var glasses = format switch
{
    "3D" => ownGlasses ? 0m : 3.00m,
    _ => 0m,
};
```

### Krok 1: Replace Type Code with Enum

**Zmiany:**

1. Tworzymy `enum Format` ze stałymi `TwoD`, `ThreeD` i `Imax`. Zamianę kodu tekstowego na stałą robi `Format.Parse`, zapisane jako statyczny członek rozszerzenia w klasie `FormatCodes`. Nieznany kod jest teraz odrzucany w jednym miejscu.
2. W `ScreeningOffer` metody `Price` i `Label` najpierw zamieniają kod na `Format`, a potem wszystkie trzy wyrażenia `switch` działają na enumie zamiast na napisach.
3. Usuwamy gałęzie `_` i wyłączamy w tym pliku ostrzeżenie CS8524 (wartości spoza enuma). Dzięki temu brak obsługi nowej stałej to CS8509, czyli w tym projekcie błąd kompilacji.

**Przed (`ScreeningOffer.cs`, cała klasa):**

```csharp
public sealed class ScreeningOffer
{
    public decimal Price(string format, bool ownGlasses)
    {
        var @base = format switch
        {
            "2D" => 25.00m,
            "3D" => 32.00m,
            "IMAX" => 40.00m,
            _ => throw new ArgumentException("nieznany format: " + format),
        };
        var glasses = format switch
        {
            "3D" => ownGlasses ? 0m : 3.00m,
            _ => 0m,
        };
        return @base + glasses;
    }

    public string Label(string format)
    {
        return format switch
        {
            "2D" => "2D",
            "3D" => "3D - okulary",
            "IMAX" => "IMAX - ekran laserowy",
            _ => throw new ArgumentException("nieznany format: " + format),
        };
    }
}
```

**Po (`Format.cs`, nowy plik):**

```csharp
public enum Format { TwoD, ThreeD, Imax }

public static class FormatCodes
{
    extension(Format)
    {
        public static Format Parse(string code)
        {
            return code switch
            {
                "2D" => Format.TwoD,
                "3D" => Format.ThreeD,
                "IMAX" => Format.Imax,
                _ => throw new ArgumentException("nieznany format: " + code),
            };
        }
    }
}
```

**Po (`ScreeningOffer.cs`, cała klasa):**

```csharp
// CS8524 dotyczy wartości spoza enuma (rzutowanie liczby) - wyłączone, żeby switch nie potrzebował
// gałęzi "_". Dzięki temu brak obsługi nowej stałej enuma to CS8509, czyli błąd kompilacji.
#pragma warning disable CS8524

public sealed class ScreeningOffer
{
    public decimal Price(string code, bool ownGlasses)
    {
        var format = Format.Parse(code);
        var @base = format switch
        {
            Format.TwoD => 25.00m,
            Format.ThreeD => 32.00m,
            Format.Imax => 40.00m,
        };
        var glasses = format switch
        {
            Format.ThreeD => ownGlasses ? 0m : 3.00m,
            Format.TwoD or Format.Imax => 0m,
        };
        return @base + glasses;
    }

    public string Label(string code)
    {
        return Format.Parse(code) switch
        {
            Format.TwoD => "2D",
            Format.ThreeD => "3D - okulary",
            Format.Imax => "IMAX - ekran laserowy",
        };
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s08` - 18 testów zielonych.
**Co powiedzieć:** to jeszcze nie OCP, ale już bezpieczny, zamknięty zbiór: nowa stała enuma to błąd kompilacji (CS8509) w każdym `switch` bez gałęzi `_`. Dla małego, stabilnego zbioru to często wystarcza.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s08 0 1`

### Krok 2: Dane zamiast gałęzi - wiedza przeniesiona do typu formatu

**Zmiany:**

1. `Format` przestaje być enumem i staje się klasą `sealed` z prywatnym konstruktorem, statycznymi instancjami `TwoD`, `ThreeD`, `Imax` oraz właściwościami `BasePrice`, `NeedsGlasses` i `Label`. Liczby i teksty przechodzą tu z gałęzi `switch`.
2. Każda instancja dopisuje się w konstruktorze do listy `All`, po której szuka `Parse`. Klasa `FormatCodes` nie jest już potrzebna.
3. W `ScreeningOffer` każdy `switch` zastępujemy odczytem danych z obiektu `Format` (ręcznie; to odmiana Replace Conditional with Polymorphism, w której różnią się dane, a nie metody). Dyrektywa `#pragma` też znika.
4. Dopłata za okulary staje się stałą `Glasses` w `ScreeningOffer` (Extract Constant, ⌥⌘C), bo jest taka sama dla każdego formatu, który wymaga okularów.

**Przed (`Format.cs`, enum i klasa `FormatCodes`):**

```csharp
public enum Format { TwoD, ThreeD, Imax }

public static class FormatCodes
{
    extension(Format)
    {
        public static Format Parse(string code)
        {
            return code switch
            {
                "2D" => Format.TwoD,
                "3D" => Format.ThreeD,
                "IMAX" => Format.Imax,
                _ => throw new ArgumentException("nieznany format: " + code),
            };
        }
    }
}
```

**Po (`Format.cs`, cała klasa):**

```csharp
public sealed class Format
{
    // pierwsze w kolejności inicjalizacji: każda instancja dopisuje się tu w konstruktorze
    private static readonly List<Format> All = [];

    public static readonly Format TwoD = new("2D", 25.00m, false, "2D");
    public static readonly Format ThreeD = new("3D", 32.00m, true, "3D - okulary");
    public static readonly Format Imax = new("IMAX", 40.00m, false, "IMAX - ekran laserowy");

    private readonly string _code;

    private Format(string code, decimal basePrice, bool needsGlasses, string label)
    {
        _code = code;
        BasePrice = basePrice;
        NeedsGlasses = needsGlasses;
        Label = label;
        All.Add(this);
    }

    public static IReadOnlyList<Format> Values => All.AsReadOnly();

    public decimal BasePrice { get; }

    public bool NeedsGlasses { get; }

    public string Label { get; }

    public static Format Parse(string code)
    {
        foreach (var format in Values)
        {
            if (format._code == code)
            {
                return format;
            }
        }
        throw new ArgumentException("nieznany format: " + code);
    }
}
```

**Przed (`ScreeningOffer.cs`, cała klasa):**

```csharp
// CS8524 dotyczy wartości spoza enuma (rzutowanie liczby) - wyłączone, żeby switch nie potrzebował
// gałęzi "_". Dzięki temu brak obsługi nowej stałej enuma to CS8509, czyli błąd kompilacji.
#pragma warning disable CS8524

public sealed class ScreeningOffer
{
    public decimal Price(string code, bool ownGlasses)
    {
        var format = Format.Parse(code);
        var @base = format switch
        {
            Format.TwoD => 25.00m,
            Format.ThreeD => 32.00m,
            Format.Imax => 40.00m,
        };
        var glasses = format switch
        {
            Format.ThreeD => ownGlasses ? 0m : 3.00m,
            Format.TwoD or Format.Imax => 0m,
        };
        return @base + glasses;
    }

    public string Label(string code)
    {
        return Format.Parse(code) switch
        {
            Format.TwoD => "2D",
            Format.ThreeD => "3D - okulary",
            Format.Imax => "IMAX - ekran laserowy",
        };
    }
}
```

**Po (`ScreeningOffer.cs`, cała klasa):**

```csharp
public sealed class ScreeningOffer
{
    private const decimal Glasses = 3.00m;

    public decimal Price(string code, bool ownGlasses)
    {
        var format = Format.Parse(code);
        var glasses = format.NeedsGlasses && !ownGlasses ? Glasses : 0m;
        return format.BasePrice + glasses;
    }

    public string Label(string code)
    {
        return Format.Parse(code).Label;
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** `ScreeningOffer` jest zamknięta na oś "format seansu". Nie jest zamknięta na inne osie (nowa dopłata za fotel premium ją zmieni) - i nie musi.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s08 1 2`

### Krok 3: Nowy format 4DX - jedna linia

**Zmiany:**

1. W `Format` dopisujemy jedną nową instancję `FourDx` z kodem, ceną 45.00, informacją o okularach i etykietą.
2. Klasy `ScreeningOffer` nie otwieramy. Odczyta cenę, okulary i etykietę nowego formatu tym samym kodem co dla pozostałych.

**Przed (`Format.cs`, statyczne instancje):**

```csharp
public static readonly Format TwoD = new("2D", 25.00m, false, "2D");
public static readonly Format ThreeD = new("3D", 32.00m, true, "3D - okulary");
public static readonly Format Imax = new("IMAX", 40.00m, false, "IMAX - ekran laserowy");
```

**Po (`Format.cs`, statyczne instancje):**

```csharp
public static readonly Format TwoD = new("2D", 25.00m, false, "2D");
public static readonly Format ThreeD = new("3D", 32.00m, true, "3D - okulary");
public static readonly Format Imax = new("IMAX", 40.00m, false, "IMAX - ekran laserowy");
public static readonly Format FourDx = new("4DX", 45.00m, true, "4DX - ruchome fotele");
```

(reszta `Format` i cała klasa `ScreeningOffer` bez zmian)

**Uruchom:** test zielony; `S08NewFormatTest` sprawdza 4DX: 48.00 bez własnych okularów, 45.00 z własnymi (a `Step2DoesNotKnow4dxYet` - że krok 2 jeszcze go nie zna).
**Co powiedzieć:** `scripts/warsztat.sh --lang cs diff m3/s08 2 3` pokazuje zmianę tylko w `Format` - `ScreeningOffer` nie zmieniła się ani o znak. To jest OCP: rozszerzenie wybranego zachowania bez modyfikacji stabilnej części.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s08 2 3`

### Rozwiązanie i uzasadnienie

Formaty to dane, więc typ ze stałymi instancjami i właściwościami jest prostszy niż hierarchia klas (w C# to najbliższy odpowiednik enuma Javy z polami). Polimorfizm klas opłaciłby się, gdyby formaty miały różne algorytmy (np. dynamiczną cenę 4DX), a nie różne liczby.

### Pułapki

- "Każdy `switch` łamie OCP" - `switch` na enumie bez gałęzi `_` (i z CS8509 jako błędem) to często dobry model zamkniętego zbioru.
- Próba zamknięcia klasy na wszystkie osie naraz: interfejsy dla dopłat, formatów, typów biletów "na zapas".
- Klasa ze stałymi instancjami, która dopisuje się do statycznej listy, zależy od kolejności inicjalizacji pól statycznych - lista `All` musi być zadeklarowana przed instancjami (w kodzie jest o tym komentarz).

### Pytanie do sali

Która oś zmian w waszym systemie rośnie najszybciej? Czy kod jest zamknięty właśnie na nią?

## Scena s09. LSP i test kontraktowy

**Temat ze slajdów:** 3.2. LSP: podtyp dotrzymuje obietnic typu bazowego
**Namespace:** `Training.Workshop.M3.S09Lsp` · **Test:** `scripts/warsztat.sh --lang cs test m3/s09` (`S09EquivalenceTest`, `S09ContractTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `ReadOnlyHall` dziedziczy po `Hall`, ale na `Reserve` rzuca wyjątek, więc łamie kontrakt sali bazowej. Wydzielamy interfejs odczytu `ISeatMap` i zastępujemy dziedziczenie delegacją.

**Zasada:** LSP wymaga, by podtyp dało się podstawić za typ bazowy bez zmiany zachowania: nie może wzmacniać warunków wstępnych ani osłabiać końcowych. Kompilator tego nie sprawdzi, dlatego ten sam test kontraktowy uruchamia się dla każdej implementacji, a `NotSupportedException` ocenia się względem kontraktu typu bazowego.

**Efekt:** Sala archiwalna spełnia tylko kontrakt odczytu, który naprawdę obiecuje, a przekazanie jej do kasy kończy się błędem kompilacji zamiast wyjątkiem w czasie działania programu. Test daje dowody zgodności dla sprawdzonych stanów, nie formalny dowód.

**Różnica względem Javy:** w C# metody nie są domyślnie wirtualne, więc w Start (i w kroku 1) `Hall.Reserve` jest `virtual`, żeby `ReadOnlyHall` mógł go nadpisać (`override`) - już samo słowo `virtual` na metodzie z twardym kontraktem to sygnał do rozmowy. W kroku 2 `Hall` jest `sealed`, a `Reserve` niewirtualne. `freeSeats()`/`capacity()` to właściwości `FreeSeats`/`Capacity`, a `@TestFactory` z mapą nazwanych przypadków to `[Theory]` z `[MemberData]` po kluczach słownika fabryk.

### Co widzimy

`Hall` ma udokumentowany kontrakt `Reserve`: wolne miejsce zostaje zajęte, `FreeSeats` maleje o 1, zajęte miejsce daje `InvalidOperationException`. Kontrakt nie przewiduje odmowy. `ReadOnlyHall : Hall` (plan zamkniętego seansu dla raportów) nadpisuje `Reserve` rzucając `NotSupportedException` - wzmacnia warunek wstępny do "nigdy".

```csharp
public class ReadOnlyHall : Hall
{
    public override void Reserve(int seat)
    {
        throw new NotSupportedException("sala archiwalna - tylko do odczytu");
    }
}
```

Pokaż `S09ContractTest`: ten sam zestaw sprawdzeń (`ObeysReserveContract`) uruchamiany dla każdej implementacji (`EveryHallObeysTheReserveContract`). `ReadOnlyHallAsSubclassBreaksTheReserveContract` dokumentuje, że sala archiwalna go łamie.

### Krok 1: Extract Interface - rola odczytu

**Zmiany:**

1. Z klasy `Hall` wydzielamy interfejs `ISeatMap` z rolą odczytu: `IsFree`, `FreeSeats` i `Capacity` (Extract Interface, ⌃T). Metoda `Reserve` celowo do niego nie trafia.
2. `Hall` implementuje `ISeatMap`. Poza nagłówkiem klasy nic się w niej nie zmienia.
3. Metoda `OccupancyReport.Describe` przyjmuje `ISeatMap` zamiast `Hall`, bo raport tylko czyta plan miejsc (Use Base Type where Possible, ⌃T). Parametr nazywa się teraz `seats`.
4. `ReadOnlyHall` na razie się nie zmienia, więc wciąż dziedziczy po `Hall` i wciąż łamie jego kontrakt.

**Przed (`Hall.cs`, nagłówek klasy i metody odczytu):**

```csharp
public class Hall
{
    private readonly int _capacity;
    private readonly SortedSet<int> _taken = [];

    public bool IsFree(int seat)
    {
        return seat >= 1 && seat <= _capacity && !_taken.Contains(seat);
    }

    public int FreeSeats => _capacity - _taken.Count;

    public int Capacity => _capacity;
}
```

**Po (`Hall.cs`, nagłówek klasy i metody odczytu):**

```csharp
public class Hall : ISeatMap
{
    private readonly int _capacity;
    private readonly SortedSet<int> _taken = [];

    public bool IsFree(int seat)
    {
        return seat >= 1 && seat <= _capacity && !_taken.Contains(seat);
    }

    public int FreeSeats => _capacity - _taken.Count;

    public int Capacity => _capacity;
}
```

(konstruktory i metoda `Reserve` bez zmian)

**Po (`ISeatMap.cs`, nowy interfejs):**

```csharp
public interface ISeatMap
{
    bool IsFree(int seat);

    int FreeSeats { get; }

    int Capacity { get; }
}
```

**Przed (`OccupancyReport.cs`, cała klasa):**

```csharp
public sealed class OccupancyReport
{
    public string Describe(Hall hall)
    {
        return "zajete " + (hall.Capacity - hall.FreeSeats) + " z " + hall.Capacity;
    }
}
```

**Po (`OccupancyReport.cs`, cała klasa):**

```csharp
public sealed class OccupancyReport
{
    public string Describe(ISeatMap seats)
    {
        return "zajete " + (seats.Capacity - seats.FreeSeats) + " z " + seats.Capacity;
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s09` - 13 testów zielonych; kontrakt odczytu (`EverySeatMapObeysTheReadContract`) spełniają obie sale.
**Co powiedzieć:** sala archiwalna jest doskonałym `ISeatMap` - problemem nie jest ona, tylko dziedziczenie po typie, którego kontraktu nie spełnia.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s09 0 1`

### Krok 2: Replace Inheritance with Delegation

**Zmiany:**

1. `ReadOnlyHall` nie dziedziczy już po `Hall`, tylko implementuje `ISeatMap` (ręcznie, bo Rider nie ma Replace Inheritance with Delegation).
2. Dostaje prywatne pole `_snapshot` typu `Hall`. Konstruktor tworzy w nim własną salę i rezerwuje w niej zajęte miejsca.
3. `IsFree`, `FreeSeats` i `Capacity` delegują do tego pola (Generate > Delegating Members, ⌘N). Nadpisana metoda `Reserve`, która rzucała wyjątek, znika.
4. W `Hall` usuwamy chroniony konstruktor i słowo `virtual` przy `Reserve`, a klasę oznaczamy jako `sealed`, bo nie ma już podklas.

**Przed (`ReadOnlyHall.cs`, cała klasa):**

```csharp
public class ReadOnlyHall : Hall
{
    public ReadOnlyHall(int capacity, IReadOnlySet<int> taken)
        : base(capacity, taken)
    {
    }

    public override void Reserve(int seat)
    {
        throw new NotSupportedException("sala archiwalna - tylko do odczytu");
    }
}
```

**Po (`ReadOnlyHall.cs`, cała klasa):**

```csharp
public sealed class ReadOnlyHall : ISeatMap
{
    private readonly Hall _snapshot;

    public ReadOnlyHall(int capacity, IReadOnlySet<int> taken)
    {
        _snapshot = new Hall(capacity);
        foreach (var seat in taken)
        {
            _snapshot.Reserve(seat);
        }
    }

    public bool IsFree(int seat)
    {
        return _snapshot.IsFree(seat);
    }

    public int FreeSeats => _snapshot.FreeSeats;

    public int Capacity => _snapshot.Capacity;
}
```

**Przed (`Hall.cs`, nagłówek, pola, konstruktory i `Reserve`):**

```csharp
public class Hall : ISeatMap
{
    private readonly int _capacity;
    private readonly SortedSet<int> _taken = [];

    public Hall(int capacity)
    {
        _capacity = capacity;
    }

    protected Hall(int capacity, IReadOnlySet<int> alreadyTaken)
    {
        _capacity = capacity;
        _taken.UnionWith(alreadyTaken);
    }

    public virtual void Reserve(int seat)
    {
        if (seat < 1 || seat > _capacity)
        {
            throw new ArgumentException("brak miejsca " + seat);
        }
        if (!_taken.Add(seat))
        {
            throw new InvalidOperationException("miejsce zajete: " + seat);
        }
    }

}
```

**Po (`Hall.cs`, nagłówek, pola, konstruktor i `Reserve`):**

```csharp
public sealed class Hall : ISeatMap
{
    private readonly int _capacity;
    private readonly SortedSet<int> _taken = [];

    public Hall(int capacity)
    {
        _capacity = capacity;
    }

    public void Reserve(int seat)
    {
        if (seat < 1 || seat > _capacity)
        {
            throw new ArgumentException("brak miejsca " + seat);
        }
        if (!_taken.Add(seat))
        {
            throw new InvalidOperationException("miejsce zajete: " + seat);
        }
    }

}
```

(pozostałe metody `Hall` bez zmian)

**Uruchom:** test zielony. Spróbuj na żywo przekazać `ReadOnlyHall` do `BoxOffice.Sell` - kompilator odmówi.
**Co powiedzieć:** zamiast wyjątku w czasie działania programu mamy błąd kompilacji. Kontraktu `Hall` nie łamie już żadna klasa, bo sala archiwalna nie obiecuje rezerwacji.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s09 1 2`

### Rozwiązanie i uzasadnienie

Mamy teraz dwie role, dwa kontrakty i dwa testy kontraktowe. Test daje dowody zgodności dla sprawdzonych stanów, nie formalny dowód LSP. Alternatywa równie poprawna: osłabić kontrakt bazowy (np. `bool CanReserve` w kontrakcie - tak robi `ICollection<T>.IsReadOnly` w .NET) - wtedy `NotSupportedException` przestaje łamać LSP, ale każdy klient musi obsłużyć odmowę.

### Pułapki

- "Kompiluje się, więc jest podstawialne" - kompilator nie sprawdza kontraktów domenowych.
- Test kontraktowy uruchamiany tylko dla jednej implementacji.
- `if (hall is ReadOnlyHall)` w kasie jako "naprawa".

### Pytanie do sali

Które wasze klasy nadpisują metodę bazową tylko po to, żeby rzucić wyjątek? Jaki jest kontrakt typu bazowego i gdzie jest zapisany?

## Scena s10. ISP z perspektywy klienta

**Temat ze slajdów:** 3.2. ISP: interfejs według roli klienta
**Namespace:** `Training.Workshop.M3.S10Isp` · **Test:** `scripts/warsztat.sh --lang cs test m3/s10` (`S10EquivalenceTest`, `S10ClientFakeTest`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** Gruby `ICinemaAdminService` ma osiem metod, a każdy klient używa dwóch lub trzech - fake kasy musi implementować wszystkie. Wydzielamy interfejsy ról według klientów i usuwamy gruby interfejs.

**Zasada:** ISP mówi, że klient nie powinien zależeć od metod, których nie używa, więc interfejsy projektuje się według ról klientów. To nie znaczy "jedna metoda na interfejs" - rola może mieć kilka metod, jeśli jest spójna.

**Efekt:** Kasa zależy tylko od `ITicketSales`, a jej fake ma dwie metody zamiast ośmiu. Sprzężenie z zapleczem nie znika - staje się zależnością od węższego, stabilniejszego kontraktu.

**Różnica względem Javy:** fake'i w `S10ClientFakeTest` to prywatne klasy w teście (`FakeBackOffice` z sześcioma metodami rzucającymi `NotSupportedException`, `FakeTicketSales`) zamiast klas anonimowych.

### Co widzimy

Gruby `ICinemaAdminService` ma osiem metod. Kasa używa dwóch (`SellTicket`, `RefundTicket`), raport dwóch, tablica seansów trzech, zmianę ceny woła tylko konfiguracja. Fake do testu kasy musi implementować wszystkie osiem.

```csharp
public interface ICinemaAdminService
{
    string SellTicket(string title, int seat);

    string RefundTicket(string ticketId);

    decimal DailyRevenue();

    int TicketsSold(string title);

    void ScheduleScreening(string title, TimeOnly start);

    void CancelScreening(string title);

    IReadOnlyList<string> Screenings();

    void UpdateTicketPrice(decimal price);
}
```

### Krok 1: Extract Interface - po jednej roli na klienta

**Zmiany:**

1. Z `ICinemaAdminService` wydzielamy trzy interfejsy, po jednym na klienta: `ITicketSales` dla kasy, `ISalesFigures` dla raportu i `IScreeningSchedule` dla tablicy seansów (Extract Interface, ⌃T, trzy razy).
2. Gruby interfejs rozszerza wszystkie trzy role i sam deklaruje już tylko `UpdateTicketPrice`. Dzięki temu `InMemoryBackOffice` nie wymaga zmian w tym kroku.
3. `CashDesk`, `RevenueReport` i `ScheduleBoard` przyjmują w konstruktorze swoją rolę zamiast grubego interfejsu (Change Signature, ⌘F6). Ich metody się nie zmieniają.

**Przed (`ICinemaAdminService.cs`, cały interfejs):**

```csharp
public interface ICinemaAdminService
{
    string SellTicket(string title, int seat);

    string RefundTicket(string ticketId);

    decimal DailyRevenue();

    int TicketsSold(string title);

    void ScheduleScreening(string title, TimeOnly start);

    void CancelScreening(string title);

    IReadOnlyList<string> Screenings();

    void UpdateTicketPrice(decimal price);
}
```

**Po (`ICinemaAdminService.cs`, cały interfejs):**

```csharp
public interface ICinemaAdminService : ITicketSales, ISalesFigures, IScreeningSchedule
{
    void UpdateTicketPrice(decimal price);
}
```

**Po (`ITicketSales.cs`, nowy interfejs):**

```csharp
public interface ITicketSales
{
    string SellTicket(string title, int seat);

    string RefundTicket(string ticketId);
}
```

**Po (`ISalesFigures.cs`, nowy interfejs):**

```csharp
public interface ISalesFigures
{
    decimal DailyRevenue();

    int TicketsSold(string title);
}
```

**Po (`IScreeningSchedule.cs`, nowy interfejs):**

```csharp
public interface IScreeningSchedule
{
    void ScheduleScreening(string title, TimeOnly start);

    void CancelScreening(string title);

    IReadOnlyList<string> Screenings();
}
```

**Przed (`CashDesk.cs`, pole i konstruktor):**

```csharp
private readonly ICinemaAdminService _backOffice;

public CashDesk(ICinemaAdminService backOffice)
{
    _backOffice = backOffice;
}
```

**Po (`CashDesk.cs`, pole i konstruktor):**

```csharp
private readonly ITicketSales _backOffice;

public CashDesk(ITicketSales backOffice)
{
    _backOffice = backOffice;
}
```

**Przed (`RevenueReport.cs`, pole i konstruktor):**

```csharp
private readonly ICinemaAdminService _backOffice;

public RevenueReport(ICinemaAdminService backOffice)
{
    _backOffice = backOffice;
}
```

**Po (`RevenueReport.cs`, pole i konstruktor):**

```csharp
private readonly ISalesFigures _backOffice;

public RevenueReport(ISalesFigures backOffice)
{
    _backOffice = backOffice;
}
```

**Przed (`ScheduleBoard.cs`, pole i konstruktor):**

```csharp
private readonly ICinemaAdminService _backOffice;

public ScheduleBoard(ICinemaAdminService backOffice)
{
    _backOffice = backOffice;
}
```

**Po (`ScheduleBoard.cs`, pole i konstruktor):**

```csharp
private readonly IScreeningSchedule _backOffice;

public ScheduleBoard(IScreeningSchedule backOffice)
{
    _backOffice = backOffice;
}
```

(metody klientów i `InMemoryBackOffice` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s10` - 8 testów zielonych; `S10ClientFakeTest` porównuje fake grubego interfejsu (8 metod) z fake roli (2 metody).
**Co powiedzieć:** role nazwaliśmy z perspektywy klienta, nie implementacji. Zmiana harmonogramu nie dotyka już kasy.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s10 0 1`

### Krok 2: Safe Delete grubego interfejsu

**Zmiany:**

1. `InMemoryBackOffice` implementuje wprost trzy role: `ITicketSales`, `ISalesFigures` i `IScreeningSchedule`, zamiast grubego interfejsu.
2. Metoda `UpdateTicketPrice` zostaje zwykłą metodą publiczną klasy i jej kod się nie zmienia.
3. Usuwamy `ICinemaAdminService`, bo nikt już od niego nie zależy (Safe Delete, ⌘⌦).

**Przed (`ICinemaAdminService.cs`, cały interfejs, po kroku usunięty):**

```csharp
public interface ICinemaAdminService : ITicketSales, ISalesFigures, IScreeningSchedule
{
    void UpdateTicketPrice(decimal price);
}
```

**Przed (`InMemoryBackOffice.cs`, nagłówek klasy i `UpdateTicketPrice`):**

```csharp
public sealed class InMemoryBackOffice : ICinemaAdminService
{

    public void UpdateTicketPrice(decimal price)
    {
        _ticketPrice = price;
    }
}
```

**Po (`InMemoryBackOffice.cs`, nagłówek klasy i `UpdateTicketPrice`):**

```csharp
public sealed class InMemoryBackOffice : ITicketSales, ISalesFigures, IScreeningSchedule
{

    public void UpdateTicketPrice(decimal price)
    {
        _ticketPrice = price;
    }
}
```

(pola i pozostałe metody `InMemoryBackOffice` oraz klasy klientów bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** zmiana ceny nie dostała interfejsu - jej jedynym klientem jest konfiguracja, więc interfejs niczego by nie chronił.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s10 1 2`

### Rozwiązanie i uzasadnienie

Powstały trzy spójne role, a implementacja jest nadal jedna. Interfejs nie usunął sprzężenia kasy z zapleczem - zastąpił je sprzężeniem z węższym, stabilniejszym kontraktem.

### Pułapki

- ISP jako "jedna metoda na interfejs" - `ITicketSales` ma dwie metody, bo to jedna spójna rola.
- Interfejs dla każdej klasy "bo mock" (Moq, NSubstitute) - łatwość mockowania nie dowodzi dobrego projektu.

### Pytanie do sali

Który wasz przypadek użycia dostaje generyczne `IRepository<T>` albo cały `DbContext` (albo podobny gruby typ), a używa jednej metody?

## Scena s11. DIP - kierunek zależności kontra przepływ sterowania

**Temat ze slajdów:** 3.2. DIP: reguły biznesowe nie importują techniki
**Namespace:** `Training.Workshop.M3.S11Dip` · **Test:** `scripts/warsztat.sh --lang cs test m3/s11` (`S11DependencyDirectionTest`, `S11EquivalenceTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Przypadek użycia `ConfirmReservation` sam tworzy klienta SMTP i zna protokół, więc `using` i wywołania biegną `App -> Infra`. Wstrzykujemy zależność, nazywamy potrzebę polityki i wprowadzamy port `ICustomerNotifier` z adapterem w `Infra`.

**Zasada:** DIP mówi, że zależności źródłowe mają wskazywać od szczegółów ku polityce i abstrakcjom, a port nazywa potrzebę klienta, nie kształt technologii. DIP to nie dependency injection: wstrzyknięcie konkretnej klasy przez konstruktor wciąż wiąże politykę ze szczegółem.

**Efekt:** Sterowanie nadal płynie do `Infra`, ale zależność źródłowa odwróciła się na `Infra -> App`, a politykę da się przetestować ręcznym fake'iem. Wystarczyła ręczna statyczna klasa `Main` jako composition root, bez kontenera DI.

**Różnica względem Javy:** test kierunku zależności sprawdza refleksją przestrzeń nazw typów pól (`Namespace.EndsWith(".Infra")`) zamiast nazwy pakietu, a fake portu w `Step3PolicyIsTestableWithAHandWrittenFake` to prywatna klasa `FakeNotifier(Action<string, string>)` zamiast lambdy.

### Co widzimy

Przypadek użycia `App.ConfirmReservation` sam tworzy klienta `Infra.SmtpMailSender`, składa nagłówki MIME i interpretuje kody SMTP. `using` i przepływ sterowania biegną w tę samą stronę: `App -> Infra`. `Main` to composition root wariantu - test woła tylko `Main.ConfirmReservation()`.

```csharp
private readonly SmtpMailSender _mail = new("smtp.kino.pl", 25);
...
var mime = "To: " + reservation.Email + "\r\nSubject: Rezerwacja\r\n\r\n" + message;
var reply = _mail.Send(reservation.Email, mime);
if (!reply.StartsWith("250", StringComparison.Ordinal))
{
    throw new InvalidOperationException("SMTP odrzucil: " + reply);
}
```

### Krok 1: Introduce Parameter - dependency injection

**Zmiany:**

1. W `ConfirmReservation` znika inicjalizator pola `_mail`; powstaje konstruktor `ConfirmReservation(SmtpMailSender mail)`, który przypisuje parametr do pola (Introduce Parameter).
2. Tworzenie `new SmtpMailSender("smtp.kino.pl", 25)` przenosi się do composition root: `Main.ConfirmReservation()` woła teraz `new ConfirmReservation(new SmtpMailSender("smtp.kino.pl", 25))`, a `Main` dostaje `using ...Infra`.

**Przed (`App/ConfirmReservation.cs`):**

```csharp
public sealed class ConfirmReservation
{
    private readonly SmtpMailSender _mail = new("smtp.kino.pl", 25);

    public string Confirm(Reservation reservation)
    {
        ...
```

**Po (`App/ConfirmReservation.cs`):**

```csharp
private readonly SmtpMailSender _mail;

public ConfirmReservation(SmtpMailSender mail)
{
    _mail = mail;
}
```

**Przed (`Main.cs`):**

```csharp
public static ConfirmReservation ConfirmReservation()
{
    return new ConfirmReservation();
}
```

**Po (`Main.cs`):**

```csharp
public static ConfirmReservation ConfirmReservation()
{
    return new ConfirmReservation(new SmtpMailSender("smtp.kino.pl", 25));
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s11` - 18 testów zielonych.
**Co powiedzieć:** to jest DI, ale jeszcze nie DIP - `using ...Infra;` nadal stoi w polityce. Test `Step1AndStep2PolicyDependsOnInfrastructure` to potwierdza.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s11 0 1`

### Krok 2: Extract Method - nazwij potrzebę polityki

**Zmiany:**

1. Składanie wiadomości MIME, wywołanie `Send` i sprawdzenie kodu odpowiedzi trafiają do prywatnej metody `NotifyCustomer(string email, string message)` (Extract Method).
2. `Confirm` woła `NotifyCustomer(reservation.Email, message)` i zwraca odpowiedź.

**Przed:**

```csharp
public string Confirm(Reservation reservation)
{
    if (reservation.Seats < 1)
    {
        throw new ArgumentException("rezerwacja bez miejsc");
    }
    var message = "Rezerwacja: " + reservation.Title + ", "
        + reservation.Start.ToString("yyyy-MM-dd'T'HH:mm", CultureInfo.InvariantCulture)
        + ", miejsc: " + reservation.Seats + ". Zaplac w ciagu 15 minut.";
    var mime = "To: " + reservation.Email + "\r\nSubject: Rezerwacja\r\n\r\n" + message;
    var reply = _mail.Send(reservation.Email, mime);
    if (!reply.StartsWith("250", StringComparison.Ordinal))
    {
        throw new InvalidOperationException("SMTP odrzucil: " + reply);
    }
    return "potwierdzono: " + reservation.Email;
}
```

**Po:**

```csharp
public string Confirm(Reservation reservation)
{
    if (reservation.Seats < 1)
    {
        throw new ArgumentException("rezerwacja bez miejsc");
    }
    var message = "Rezerwacja: " + reservation.Title + ", "
        + reservation.Start.ToString("yyyy-MM-dd'T'HH:mm", CultureInfo.InvariantCulture)
        + ", miejsc: " + reservation.Seats + ". Zaplac w ciagu 15 minut.";
    NotifyCustomer(reservation.Email, message);
    return "potwierdzono: " + reservation.Email;
}

private void NotifyCustomer(string email, string message)
{
    var mime = "To: " + email + "\r\nSubject: Rezerwacja\r\n\r\n" + message;
    var reply = _mail.Send(email, mime);
    if (!reply.StartsWith("250", StringComparison.Ordinal))
    {
        throw new InvalidOperationException("SMTP odrzucil: " + reply);
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** tak wygląda port, zanim stanie się interfejsem: potrzeba nazwana w języku problemu ("powiadom klienta"), a cała technologia w jednym miejscu. Nie robimy Extract Interface z `SmtpMailSender` - dostalibyśmy port `Send(to, mime)`, czyli kształt technologii, nie potrzeby.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s11 1 2`

### Krok 3: Port po stronie polityki, adapter w Infra

**Zmiany:**

1. Nowy plik `Infra/SmtpCustomerNotifier.cs`: klasa przejmuje z polityki pole `_mail` i metodę `NotifyCustomer` (Extract Class) - cały MIME i interpretacja kodów SMTP mieszkają teraz w adapterze.
2. Nowy plik `App/ICustomerNotifier.cs`: interfejs z jedyną metodą `void NotifyCustomer(string email, string message)` (Extract Interface); `SmtpCustomerNotifier` go implementuje.
3. W `ConfirmReservation` typ pola i parametru konstruktora zmienia się na `ICustomerNotifier`, a dyrektywa `using ...Infra` znika z polityki.
4. `Main` składa graf: `new ConfirmReservation(new SmtpCustomerNotifier(new SmtpMailSender("smtp.kino.pl", 25)))`.

**Przed (`App/ConfirmReservation.cs`):**

```csharp
private readonly SmtpMailSender _mail;

public ConfirmReservation(SmtpMailSender mail)
{
    _mail = mail;
}
...
private void NotifyCustomer(string email, string message)
{
    var mime = "To: " + email + "\r\nSubject: Rezerwacja\r\n\r\n" + message;
    var reply = _mail.Send(email, mime);
    if (!reply.StartsWith("250", StringComparison.Ordinal))
    {
        throw new InvalidOperationException("SMTP odrzucil: " + reply);
    }
}
```

**Po (`App/ICustomerNotifier.cs`, nowy plik):**

```csharp
/// <summary>
/// Port wyjściowy należy do polityki i nazywa JEJ potrzebę ("powiadom klienta"),
/// a nie możliwości technologii. Niepowodzenie: InvalidOperationException.
/// </summary>
public interface ICustomerNotifier
{
    void NotifyCustomer(string email, string message);
}
```

**Po (`Infra/SmtpCustomerNotifier.cs`, nowy plik):**

```csharp
using Training.Workshop.M3.S11Dip.Step3.App;

/// <summary>Adapter: implementuje port polityki (using Infra -> App) i tłumaczy go na protokół.</summary>
public sealed class SmtpCustomerNotifier : ICustomerNotifier
{
    private readonly SmtpMailSender _mail;

    public SmtpCustomerNotifier(SmtpMailSender mail)
    {
        _mail = mail;
    }

    public void NotifyCustomer(string email, string message)
    {
        var mime = "To: " + email + "\r\nSubject: Rezerwacja\r\n\r\n" + message;
        var reply = _mail.Send(email, mime);
        if (!reply.StartsWith("250", StringComparison.Ordinal))
        {
            throw new InvalidOperationException("SMTP odrzucil: " + reply);
        }
    }
}
```

**Po (`App/ConfirmReservation.cs`):**

```csharp
private readonly ICustomerNotifier _notifier;

public ConfirmReservation(ICustomerNotifier notifier)
{
    _notifier = notifier;
}

public string Confirm(Reservation reservation)
{
    if (reservation.Seats < 1)
    {
        throw new ArgumentException("rezerwacja bez miejsc");
    }
    var message = "Rezerwacja: " + reservation.Title + ", "
        + reservation.Start.ToString("yyyy-MM-dd'T'HH:mm", CultureInfo.InvariantCulture)
        + ", miejsc: " + reservation.Seats + ". Zaplac w ciagu 15 minut.";
    _notifier.NotifyCustomer(reservation.Email, message);
    return "potwierdzono: " + reservation.Email;
}
```

**Uruchom:** test zielony; `StepsSendTheSameMimeMessage` potwierdza identyczny MIME, `Step3PolicyDependsOnlyOnItsOwnPort` - że polityka nie ma już pól z `Infra`, a `Step3PolicyIsTestableWithAHandWrittenFake` testuje politykę ręcznym fake'iem.
**Co powiedzieć:** sterowanie nadal płynie `App -> Infra` (`Confirm` woła notifier), ale zależność źródłowa odwróciła się: `Infra -> App`. To jest DIP.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s11 2 3`

### Rozwiązanie i uzasadnienie

Port należy do strony formułującej potrzebę. Adapter tłumaczy kody SMTP na błąd kontraktu (`InvalidOperationException`), więc polityka nie zna protokołu. Kontener DI (`Microsoft.Extensions.DependencyInjection`) nie był potrzebny - wystarczyła ręczna klasa `Main`.

### Pułapki

- "Rejestrujemy wszystko w `IServiceCollection`, więc mamy DIP" - krok 1 pokazuje, że nie.
- Port odbijający API technologii (`Send(host, port, mime)`) - wymiana kanału na SMS i tak zmieni politykę.
- Wyjątek technologii (np. `SmtpException` czy `DbException`) w kontrakcie portu.

### Pytanie do sali

Narysujcie strzałki `using` (zależności) i strzałki wywołań dla jednego waszego przypadku użycia. W którym miejscu biegną w tę samą stronę przez granicę?

## Scena s12. Clean Architecture - use case, dane na granicy, composition root

**Temat ze slajdów:** 3.4. Przykład: kontroler, który robił wszystko; 9.4. Dwa typowe błędy w podziale na warstwy
**Namespace:** `Training.Workshop.M3.S12CleanArchitecture` · **Test:** `scripts/warsztat.sh --lang cs test m3/s12` (`S12EquivalenceTest`, `S12UseCaseTest`)
**Czas:** ~18 min

### W skrócie

**Co robimy:** `ReservationController` parsuje żądanie, liczy cenę, zapisuje wiersz i publikuje komunikat w jednej metodzie. W czterech krokach wydzielamy przypadek użycia, porty z adapterami, przestrzenie nazw `App` i `Adapter` oraz composition root.

**Zasada:** Clean Architecture to zasada, że polityka (przypadki użycia) nie zależy od mechanizmów: porty należą do strony formułującej potrzebę, granicę przekraczają proste rekordy, a composition root składa graf bez reguł biznesowych. Liczy się kierunek zależności (`using`), a nie nazwy czterech folderów.

**Efekt:** Przypadek użycia testujemy bez HTTP i bazy, a kolejność zapis-powiadomienie jest jawną decyzją protokołu. Koszt to osiem typów więcej, uzasadniony dwoma realnymi efektami zewnętrznymi.

**Różnica względem Javy:** parametry żądania to `IReadOnlyDictionary<string, string> parameters` (`params` to w C# słowo kluczowe), `getOrDefault` to `GetValueOrDefault`, a wiersz bazy to `object[]` budowany wyrażeniem kolekcji `[...]`. Porty w `S12UseCaseTest` to prywatne klasy `FakeStore`/`FakeNotifier` na delegatach zamiast lambd.

### Co widzimy

`ReservationController` obsługuje żądanie "HTTP" (`IReadOnlyDictionary<string, string>`) i robi wszystko: parsuje parametry, liczy cenę (format + VIP), zapisuje wiersz `object[]` w `RowStore`, publikuje komunikat w `Outbox`, buduje odpowiedź. `RowStore` i `Outbox` to stabilny "świat zewnętrzny" sceny. Test wchodzi przez `CinemaApplication.ReservationController(db, outbox)` i porównuje odpowiedź, zapisane wiersze i komunikaty.

```csharp
string id;
try
{
    id = _db.Insert([email, format, rows.Count, total]);
}
catch (InvalidOperationException e)
{
    return "503 " + e.Message;
}
_outbox.Publish("reservation-created",
    id + ";" + email + ";" + total.ToString(CultureInfo.InvariantCulture));
return "201 " + id + " " + total.ToString(CultureInfo.InvariantCulture);
```

### Krok 1: Extract Class - przypadek użycia jako jawna orkiestracja

**Zmiany:**

1. Nowe pliki `BookSeatsCommand.cs` i `Booking.cs`: rekordy wejścia (`Email`, `Format`, `Rows`) i wyniku (`Id`, `Total`) przypadku użycia.
2. Nowy plik `BookSeats.cs`: klasa przejmuje z kontrolera wycenę (prywatna metoda `Price`), zapis i publikację (Extract Method + Extract Class); publiczna metoda `Execute(BookSeatsCommand)` zwraca `Booking`, a przy braku miejsc rzuca `ArgumentException`.
3. `ReservationController` trzyma pole `_bookSeats` (tworzy je w konstruktorze z `db` i `outbox`), tłumaczy parametry na `BookSeatsCommand` i mapuje wyjątki: `ArgumentException` -> 400, `InvalidOperationException` -> 503.

**Po (`BookSeatsCommand.cs`, nowy plik):**

```csharp
/// <summary>Dane wejściowe przypadku użycia - prosty rekord, bez słownika z HTTP.</summary>
public sealed record BookSeatsCommand(string Email, string Format, IReadOnlyList<int> Rows)
{
    public IReadOnlyList<int> Rows { get; } = Rows.ToList().AsReadOnly();
}
```

**Po (`Booking.cs`, nowy plik):**

```csharp
/// <summary>Wynik przypadku użycia.</summary>
public sealed record Booking(string Id, decimal Total);
```

**Po (`BookSeats.cs`, nowy plik):**

```csharp
using System.Globalization;

/// <summary>Przypadek użycia: wyceń, zapisz, powiadom. Wciąż zna wiersz object[] i temat komunikatu.</summary>
public sealed class BookSeats
{
    private readonly RowStore _db;
    private readonly Outbox _outbox;

    public BookSeats(RowStore db, Outbox outbox)
    {
        _db = db;
        _outbox = outbox;
    }

    public Booking Execute(BookSeatsCommand command)
    {
        if (command.Rows.Count == 0)
        {
            throw new ArgumentException("brak miejsc");
        }
        var total = Price(command);
        var id = _db.Insert(
            [command.Email, command.Format, command.Rows.Count, total]);
        _outbox.Publish("reservation-created",
            id + ";" + command.Email + ";" + total.ToString(CultureInfo.InvariantCulture));
        return new Booking(id, total);
    }

    private static decimal Price(BookSeatsCommand command)
    {
        var @base = command.Format switch
        {
            "IMAX" => 40.00m,
            "3D" => 32.00m,
            _ => 25.00m,
        };
        var total = 0.00m;
        foreach (var row in command.Rows)
        {
            total += @base;
            if (row >= 10)
            {
                total += 10.00m;
            }
        }
        return total;
    }
}
```

**Przed (`ReservationController.cs`):**

```csharp
private readonly RowStore _db;
private readonly Outbox _outbox;

public ReservationController(RowStore db, Outbox outbox)
{
    _db = db;
    _outbox = outbox;
}

public string Handle(IReadOnlyDictionary<string, string> parameters)
{
    var email = parameters.GetValueOrDefault("email");
    if (string.IsNullOrWhiteSpace(email))
    {
        return "400 brak email";
    }
    var format = parameters.GetValueOrDefault("format", "2D");
    var rows = parameters.GetValueOrDefault("rows", "").Split(',')
        .Where(s => !string.IsNullOrWhiteSpace(s)).Select(s => int.Parse(s, CultureInfo.InvariantCulture)).ToList();
    if (rows.Count == 0)
    {
        return "400 brak miejsc";
    }
    var @base = format switch
    {
        "IMAX" => 40.00m,
        "3D" => 32.00m,
        _ => 25.00m,
    };
    var total = 0.00m;
    foreach (var row in rows)
    {
        total += @base;
        if (row >= 10)
        {
            total += 10.00m;
        }
    }
    string id;
    try
    {
        id = _db.Insert([email, format, rows.Count, total]);
    }
    catch (InvalidOperationException e)
    {
        return "503 " + e.Message;
    }
    _outbox.Publish("reservation-created",
        id + ";" + email + ";" + total.ToString(CultureInfo.InvariantCulture));
    return "201 " + id + " " + total.ToString(CultureInfo.InvariantCulture);
}
```

**Po (`ReservationController.cs`):**

```csharp
private readonly BookSeats _bookSeats;

public ReservationController(RowStore db, Outbox outbox)
{
    _bookSeats = new BookSeats(db, outbox);
}

public string Handle(IReadOnlyDictionary<string, string> parameters)
{
    var email = parameters.GetValueOrDefault("email");
    if (string.IsNullOrWhiteSpace(email))
    {
        return "400 brak email";
    }
    var rows = parameters.GetValueOrDefault("rows", "").Split(',')
        .Where(s => !string.IsNullOrWhiteSpace(s)).Select(s => int.Parse(s, CultureInfo.InvariantCulture)).ToList();
    try
    {
        var booking = _bookSeats.Execute(
            new BookSeatsCommand(email, parameters.GetValueOrDefault("format", "2D"), rows));
        return "201 " + booking.Id + " " + booking.Total.ToString(CultureInfo.InvariantCulture);
    }
    catch (ArgumentException e)
    {
        return "400 " + e.Message;
    }
    catch (InvalidOperationException e)
    {
        return "503 " + e.Message;
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s12` - 22 testy zielone.
**Co powiedzieć:** przypadek użycia czyta się jak scenariusz: wyceń, zapisz, powiadom. Granicę przekraczają proste rekordy, nie słownik z HTTP. Wciąż zna jednak kolumny tabeli i temat komunikatu.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s12 0 1`

### Krok 2: Porty zdefiniowane przez potrzebę, adaptery

**Zmiany:**

1. Nowy plik `NewReservation.cs`: rekord danych przekraczających granicę do portu zapisu.
2. Nowe pliki `IReservationStore.cs` i `IBookingNotifier.cs`: porty `string Save(NewReservation)` i `void ReservationCreated(string id, NewReservation reservation)`.
3. Nowe pliki `RowStoreReservationStore.cs` i `OutboxBookingNotifier.cs`: adaptery przejmują mapowanie na `object[]` oraz temat i format komunikatu (Extract Class).
4. `BookSeats` zamiast `RowStore` i `Outbox` dostaje w konstruktorze porty; `Execute` buduje `NewReservation`, woła `_store.Save`, potem `_notifier.ReservationCreated`. Dyrektywa `using System.Globalization` przenosi się z `BookSeats.cs` do `OutboxBookingNotifier.cs`.
5. Kontroler w konstruktorze składa `new BookSeats(new RowStoreReservationStore(db), new OutboxBookingNotifier(outbox))`.

**Po (`NewReservation.cs`, nowy plik):**

```csharp
/// <summary>Dane przekraczające granicę do portu zapisu - rekord, nie object[].</summary>
public sealed record NewReservation(string Email, string Format, int Seats, decimal Total);
```

**Po (`IReservationStore.cs`, nowy plik):**

```csharp
/// <summary>
/// Port wyjściowy zdefiniowany przez potrzebę przypadku użycia.
/// Zwraca identyfikator; gdy nie da się zapisać - InvalidOperationException.
/// </summary>
public interface IReservationStore
{
    string Save(NewReservation reservation);
}
```

**Po (`IBookingNotifier.cs`, nowy plik):**

```csharp
/// <summary>Port wyjściowy - "daj znać, że rezerwacja powstała".</summary>
public interface IBookingNotifier
{
    void ReservationCreated(string id, NewReservation reservation);
}
```

**Po (`RowStoreReservationStore.cs`, nowy plik):**

```csharp
/// <summary>Adapter wyjściowy - mapuje rekord na kolumny tabeli.</summary>
public sealed class RowStoreReservationStore : IReservationStore
{
    private readonly RowStore _db;

    public RowStoreReservationStore(RowStore db)
    {
        _db = db;
    }

    public string Save(NewReservation reservation)
    {
        return _db.Insert([
            reservation.Email, reservation.Format, reservation.Seats, reservation.Total]);
    }
}
```

**Po (`OutboxBookingNotifier.cs`, nowy plik):**

```csharp
using System.Globalization;

/// <summary>Adapter wyjściowy - zna temat i format komunikatu.</summary>
public sealed class OutboxBookingNotifier : IBookingNotifier
{
    private readonly Outbox _outbox;

    public OutboxBookingNotifier(Outbox outbox)
    {
        _outbox = outbox;
    }

    public void ReservationCreated(string id, NewReservation reservation)
    {
        _outbox.Publish("reservation-created",
            id + ";" + reservation.Email + ";" + reservation.Total.ToString(CultureInfo.InvariantCulture));
    }
}
```

**Przed (`BookSeats.cs`):**

```csharp
private readonly RowStore _db;
private readonly Outbox _outbox;

public BookSeats(RowStore db, Outbox outbox)
{
    _db = db;
    _outbox = outbox;
}

public Booking Execute(BookSeatsCommand command)
{
    if (command.Rows.Count == 0)
    {
        throw new ArgumentException("brak miejsc");
    }
    var total = Price(command);
    var id = _db.Insert(
        [command.Email, command.Format, command.Rows.Count, total]);
    _outbox.Publish("reservation-created",
        id + ";" + command.Email + ";" + total.ToString(CultureInfo.InvariantCulture));
    return new Booking(id, total);
}
```

**Po (`BookSeats.cs`):** (metoda `Price` bez zmian)

```csharp
private readonly IReservationStore _store;
private readonly IBookingNotifier _notifier;

public BookSeats(IReservationStore store, IBookingNotifier notifier)
{
    _store = store;
    _notifier = notifier;
}

public Booking Execute(BookSeatsCommand command)
{
    if (command.Rows.Count == 0)
    {
        throw new ArgumentException("brak miejsc");
    }
    var reservation = new NewReservation(
        command.Email, command.Format, command.Rows.Count, Price(command));
    var id = _store.Save(reservation);
    _notifier.ReservationCreated(id, reservation);
    return new Booking(id, reservation.Total);
}
```

**Po (`ReservationController.cs`):**

```csharp
public ReservationController(RowStore db, Outbox outbox)
{
    _bookSeats = new BookSeats(
        new RowStoreReservationStore(db), new OutboxBookingNotifier(outbox));
}
```

**Uruchom:** test zielony, także przypadek "baza niedostępna - brak powiadomienia".
**Co powiedzieć:** kolejność zapis -> powiadomienie to decyzja protokołu: błąd zapisu oznacza brak powiadomienia. Kolejność nie daje atomowości - w systemie rozproszonym potrzebny byłby outbox transakcyjny.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s12 1 2`

### Krok 3: Move to Namespace - granica widoczna w przestrzeniach nazw

**Zmiany:**

1. `BookSeats`, `BookSeatsCommand`, `Booking`, `NewReservation`, `IReservationStore` i `IBookingNotifier` przenoszą się do katalogu `App`, a ich przestrzeń nazw dostaje przyrostek `.App` (Move Class).
2. `ReservationController`, `RowStoreReservationStore` i `OutboxBookingNotifier` przenoszą się do katalogu `Adapter` z przestrzenią `.Adapter`.
3. Adaptery dostają dyrektywę `using ...App`, a `CinemaApplication` - `using ...Adapter`; w `App` nie ma żadnego `using ...Adapter`.

**Przed:** wszystkie typy kroku 2 leżą płasko w jednym katalogu i jednej przestrzeni nazw, np. w `RowStoreReservationStore.cs`:

```csharp
namespace Training.Workshop.M3.S12CleanArchitecture.Step2;

/// <summary>Krok 2: adapter wyjściowy - mapuje rekord na kolumny tabeli.</summary>
public sealed class RowStoreReservationStore : IReservationStore
```

**Po:**

```text
Step3/App/       BookSeats, BookSeatsCommand, Booking, NewReservation, IReservationStore, IBookingNotifier
Step3/Adapter/   ReservationController, RowStoreReservationStore, OutboxBookingNotifier
```

Nagłówek każdego adaptera wygląda teraz tak (np. `Adapter/RowStoreReservationStore.cs`); analogicznie `ReservationController.cs` i `OutboxBookingNotifier.cs` zachowują swoje `using System.Globalization`:

```csharp
using Training.Workshop.M3.S12CleanArchitecture.Step3.App;

namespace Training.Workshop.M3.S12CleanArchitecture.Step3.Adapter;

public sealed class RowStoreReservationStore : IReservationStore
```

W `CinemaApplication.cs` dochodzi `using Training.Workshop.M3.S12CleanArchitecture.Step3.Adapter;`, a pliki w `App/` dostają tylko przyrostek `.App` w przestrzeni nazw - bez nowych dyrektyw `using`.

**Uruchom:** test zielony.
**Co powiedzieć:** `App` nie ma żadnego `using ...Adapter`; adaptery używają `App`. Nazwy przestrzeni nazw są drugorzędne - liczy się kierunek zależności. Zauważ, że w jednym projekcie (csproj) kompilator tego kierunku nie pilnuje - wrócimy do tego w s13.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s12 2 3`

### Krok 4: Composition root

**Zmiany:**

1. Konstruktor `ReservationController` zamiast `RowStore db, Outbox outbox` przyjmuje gotowy `BookSeats` i tylko przypisuje pole (Introduce Parameter); nieużywane już parametry `db` i `outbox` znikają z kontrolera (Change Signature), a razem z nimi składanie grafu.
2. `CinemaApplication.ReservationController(db, outbox)` przejmuje budowę całego grafu: oba adaptery, `BookSeats` i kontroler - staje się prawdziwym composition root. W `CinemaApplication.cs` dochodzi dyrektywa `using ...App` (obok dotychczasowej `using ...Adapter`).

**Przed (`Adapter/ReservationController.cs`):**

```csharp
public ReservationController(RowStore db, Outbox outbox)
{
    _bookSeats = new BookSeats(
        new RowStoreReservationStore(db), new OutboxBookingNotifier(outbox));
}
```

**Po (`Adapter/ReservationController.cs`):**

```csharp
public ReservationController(BookSeats bookSeats)
{
    _bookSeats = bookSeats;
}
```

**Przed (`CinemaApplication.cs`):**

```csharp
public static ReservationController ReservationController(RowStore db, Outbox outbox)
{
    return new ReservationController(db, outbox);
}
```

**Po (`CinemaApplication.cs`):**

```csharp
public static ReservationController ReservationController(RowStore db, Outbox outbox)
{
    var bookSeats = new BookSeats(
        new RowStoreReservationStore(db), new OutboxBookingNotifier(outbox));
    return new ReservationController(bookSeats);
}
```

**Uruchom:** test zielony; pokaż `S12UseCaseTest`: przypadek użycia z ręcznymi fake'ami portów zamiast adapterów, w tym `DoesNotNotifyWhenSavingFails`.
**Co powiedzieć:** composition root zna wszystkie konkrety i nie zawiera reguł biznesowych. Podmiana bazy to zmiana tylko tutaj. Kontener DI nie jest potrzebny (a jeśli jest, to rejestracje w `Program.cs` pełnią tę samą rolę).
**Snapshot:** `Step4/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s12 3 4`

### Rozwiązanie i uzasadnienie

Przypadek użycia testowany bez HTTP i bazy, adaptery wymienialne w jednym miejscu, dane na granicy jako rekordy. Koszt: osiem typów więcej. Uzasadnia go to, że dwa efekty zewnętrzne i protokół ich kolejności już istnieją (pięć pytań ze slajdu o YAGNI, 3.1).

### Pułapki

- Kopiowanie szablonu czterech folderów (albo czterech projektów) bez sprawdzenia kierunku zależności.
- Osobny model na każdej granicy "bo tak trzeba" - `NewReservation` ma sens, bo oddziela semantykę od `object[]`.
- Reguły biznesowe w composition root albo w kontrolerze (np. walidacja miejsc w kontrolerze).

### Pytanie do sali

Czy wasz przypadek użycia da się uruchomić w teście bez ASP.NET Core i bazy? Co trzeba by przenieść, żeby się dało?

## Scena s13. Automatyczna ochrona granicy i diagnostyka spójności

**Temat ze slajdów:** 3.3. Ukryj decyzję, która może się zmienić; 3.4. Popularne podejścia mają ten sam rdzeń
**Namespace:** `Training.Workshop.M3.S13BoundaryCheck` · **Test:** `scripts/warsztat.sh --lang cs test m3/s13` (`S13ArchitectureTest`, `S13EquivalenceTest`, `S13ToolsTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Klasa domeny `ScreeningService` miesza politykę cenową z mapowaniem na wiersz bazy i używa typów adaptera oraz `System.Data.SqlTypes`. Wydzielamy maper, przenosimy go do adaptera, a narzędzia `BoundaryRule` i `CohesionProbe` mierzą efekt po każdym kroku.

**Zasada:** Spójny moduł zmienia się z jednego powodu, a reguła zależności mówi, że domena nie zależy od technologii - to dwa niezależne wymiary. Regułę architektury warto sprawdzać automatycznie przy każdym buildzie, a metryki takie jak LCOM4 traktować jako sygnał do rozmowy, nie wyrocznię.

**Efekt:** Domena jest wolna od `System.Data` i typów adaptera, a każda klasa ma LCOM4 równe 1. Skan dyrektyw `using` jest słabą bramką - pełna nazwa typu w kodzie przejdzie, więc silniejsze są NetArchTest / ArchUnitNET, osobne projekty z kontrolowanymi referencjami albo analizatory Roslyn.

**Różnica względem Javy:** technologią bazy jest `System.Data.SqlTypes.SqlDateTime` (w BCL, bez pakietów) zamiast `java.sql.Timestamp`. `BoundaryRule` skanuje pliki `.cs` i dyrektywy `using` (także `using static`, `global using` i aliasy; instrukcje `using var`/`using (...)` pomija), a zakazane fragmenty to `"System.Data."` i `".Adapter"`. `CohesionProbe` rozpoznaje styl C# tego repozytorium (pola `private [readonly] Typ _pole;`, metody wcięte o 4 spacje), więc grupy metod są w PascalCase. Wynik porównywany w `S13EquivalenceTest` ma format rekordu C#: `ScreeningRow { Table = screenings, Title = Amator, Start = 2026-10-02 20:00:00 } | True`.

### Co widzimy

Dwa narzędzia bez bibliotek w przestrzeni nazw sceny: `BoundaryRule` (skanuje pliki `.cs` w katalogu i zgłasza zakazane dyrektywy `using`) oraz `CohesionProbe` (LCOM4: liczba grup metod połączonych wspólnym polem lub wywołaniem). Klasa domeny `ScreeningService` miesza politykę cenową z mapowaniem na wiersz bazy - używa adaptera i `System.Data.SqlTypes`.

```csharp
using System.Data.SqlTypes;
using Training.Workshop.M3.S13BoundaryCheck.Start.Adapter;

namespace Training.Workshop.M3.S13BoundaryCheck.Start.Domain;

public sealed class ScreeningService
{
    private readonly decimal _basePrice;
    private readonly decimal _morningDiscount;
    private readonly string _table;
```

Uruchom `scripts/warsztat.sh --lang cs test m3/s13` (skrypt wypisuje wyjście testów, które xUnit zbiera przez `ITestOutputHelper`) i pokaż wyjście `S13ArchitectureTest`: `s13 start - naruszenia granicy: [ScreeningService.cs: System.Data.SqlTypes, ScreeningService.cs: Training.Workshop.M3.S13BoundaryCheck.Start.Adapter]` i `s13 start - LCOM4 ScreeningService: Result { Lcom4 = 2, Groups = [FromRow, ToRow; IsMorning, Price] }`. Test startu działa jak "zamrożone naruszenia" (FreezingArchRule w ArchUnit, podobny mechanizm ma ArchUnitNET): znane są tolerowane, każde nowe jest czerwone.

### Krok 1: Extract Class - spójność

**Zmiany:**

1. Nowy plik `Domain/ScreeningRowMapper.cs`: klasa przejmuje z `ScreeningService` pole `_table` oraz metody `ToRow` i `FromRow` (Extract Class); razem z nimi przechodzą dyrektywy `using System.Data.SqlTypes` i `using ...Adapter`. Klasa zostaje w folderze `Domain`.
2. `ScreeningService` zostaje z polami `_basePrice` i `_morningDiscount` oraz metodami `Price` i `IsMorning`; konstruktor traci parametr `table`, a obie technologiczne dyrektywy `using` znikają z tego pliku.
3. `CinemaApp.Describe` (composition root) tworzy obie klasy: `new ScreeningService(25.00m, 5.00m)` i `new ScreeningRowMapper("screenings")`, i woła `mapper.ToRow`/`mapper.FromRow`.

**Przed (`Domain/ScreeningService.cs`):**

```csharp
private readonly decimal _basePrice;
private readonly decimal _morningDiscount;
private readonly string _table;

public ScreeningService(decimal basePrice, decimal morningDiscount, string table)
{
    _basePrice = basePrice;
    _morningDiscount = morningDiscount;
    _table = table;
}

public ScreeningRow ToRow(Screening screening)
{
    return new ScreeningRow(_table, screening.Title, new SqlDateTime(screening.Start));
}

public Screening FromRow(ScreeningRow row)
{
    if (row.Table != _table)
    {
        throw new ArgumentException("obca tabela: " + row.Table);
    }
    return new Screening(row.Title, row.Start.Value);
}
```

**Po (`Domain/ScreeningRowMapper.cs`, nowy plik):** (w przestrzeni nazw `...Domain` - klasa zostaje w `Domain`)

```csharp
using System.Data.SqlTypes;
using Training.Workshop.M3.S13BoundaryCheck.Step1.Adapter;

public sealed class ScreeningRowMapper
{
    private readonly string _table;

    public ScreeningRowMapper(string table)
    {
        _table = table;
    }

    public ScreeningRow ToRow(Screening screening)
    {
        return new ScreeningRow(_table, screening.Title, new SqlDateTime(screening.Start));
    }

    public Screening FromRow(ScreeningRow row)
    {
        if (row.Table != _table)
        {
            throw new ArgumentException("obca tabela: " + row.Table);
        }
        return new Screening(row.Title, row.Start.Value);
    }
}
```

**Po (`Domain/ScreeningService.cs`):** (metody `Price` i `IsMorning` bez zmian)

```csharp
private readonly decimal _basePrice;
private readonly decimal _morningDiscount;

public ScreeningService(decimal basePrice, decimal morningDiscount)
{
    _basePrice = basePrice;
    _morningDiscount = morningDiscount;
}
```

**Przed (`CinemaApp.cs`):**

```csharp
public static string Describe(string title, DateTime start)
{
    var service = new ScreeningService(25.00m, 5.00m, "screenings");
    var screening = new Screening(title, start);
    var row = service.ToRow(screening);
    return string.Create(CultureInfo.InvariantCulture,
        $"{service.Price(screening)} | {row} | {service.FromRow(row).Equals(screening)}");
}
```

**Po (`CinemaApp.cs`):**

```csharp
public static string Describe(string title, DateTime start)
{
    var service = new ScreeningService(25.00m, 5.00m);
    var mapper = new ScreeningRowMapper("screenings");
    var screening = new Screening(title, start);
    var row = mapper.ToRow(screening);
    return string.Create(CultureInfo.InvariantCulture,
        $"{service.Price(screening)} | {row} | {mapper.FromRow(row).Equals(screening)}");
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s13` - 13 testów zielonych; LCOM4 obu klas = 1 (`Step1ClassesAreCohesive`), ale `Step1StillViolatesTheBoundaryButOnlyInTheMapper` pokazuje, że naruszenie granicy tylko się przeniosło.
**Co powiedzieć:** spójność i kierunek zależności to dwa różne wymiary. Wydzielenie klasy nie naprawia granicy.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s13 0 1`

### Krok 2: Move to Namespace - maper do adaptera

**Zmiany:**

1. Plik `ScreeningRowMapper.cs` przenosi się z folderu `Domain` do `Adapter`, a jego przestrzeń nazw zmienia końcówkę `.Domain` na `.Adapter` (Move Class).
2. W maperze dochodzi `using ...Domain` (dla typu `Screening`), a w `CinemaApp` dochodzi `using ...Adapter`.
3. W `Domain` nie zostaje żaden plik używający technologii - `BoundaryRule` nie ma już czego zgłaszać.

**Przed:**

```csharp
using System.Data.SqlTypes;
using Training.Workshop.M3.S13BoundaryCheck.Step1.Adapter;

namespace Training.Workshop.M3.S13BoundaryCheck.Step1.Domain;

public sealed class ScreeningRowMapper
{
    private readonly string _table;
```

**Po:**

```csharp
using System.Data.SqlTypes;
using Training.Workshop.M3.S13BoundaryCheck.Step2.Domain;

namespace Training.Workshop.M3.S13BoundaryCheck.Step2.Adapter;
```

**Uruchom:** test zielony; `Step2DomainIsFreeOfTechnology` - lista naruszeń pusta.
**Co powiedzieć:** zależność biegnie teraz `Adapter -> Domain`. Reguła jest sprawdzana automatycznie przy każdym buildzie, a nie tylko na code review.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s13 1 2`

### Rozwiązanie i uzasadnienie

Domena bez `System.Data` i bez typów adaptera, każda klasa opisuje jedno pojęcie. `S13ToolsTest` sprawdza same narzędzia na stałych próbkach kodu (w tym `using static` do adaptera).

### Pułapki

- `BoundaryRule` widzi tylko dyrektywy `using` - pełna nazwa typu w kodzie (albo `global using` w innym pliku) przejdzie. Silniejsze bramki: NetArchTest / ArchUnitNET, osobne projekty (csproj) z kontrolowanymi referencjami (domena bez referencji do projektu adaptera - wtedy pilnuje kompilator), analizatory Roslyn, reguły w CI. Porównajcie ich siłę i koszt.
- LCOM4 to heurystyka na źródle (pola `private`, typy bez spacji, wcięcie 4 spacje) - sygnał do rozmowy, nie wyrocznia. Mała klasa nie musi być spójna, duża może być nierozdzielnym pojęciem.
- Wydzielenie klasy dodaje współpracownika i kontrakt - porównuj koszt zmiany przed i po.

### Pytanie do sali

Która reguła architektury w waszym projekcie istnieje tylko w głowach lub na wiki? Jak najtaniej zamienić ją w test?

## Scena s14. Wzorzec jako decyzja odwracalna

**Temat ze slajdów:** 3.5. Wzorzec jako kierunek refaktoryzacji; 6. Kiedy wzorzec się nie opłaca
**Namespace:** `Training.Workshop.M3.S14ReversiblePattern` · **Test:** `scripts/warsztat.sh --lang cs test m3/s14` (`S14EquivalenceTest`, `S14FestivalVariantTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Rozliczenie z dystrybutorem ma dwa modele w jednym `switch`, w tym festiwalowy z obcego systemu w groszach. Wprowadzamy Strategy z Adapterem, a gdy umowy festiwalowe wygasają, usuwamy wariant i cały wzorzec.

**Zasada:** Wzorzec to odpowiedź na konkretne siły (tu: dwa istniejące warianty i obcy interfejs), a nie kod do skopiowania. Strategy opłaca się dla rodziny wymiennych algorytmów, Adapter dla realnego tłumaczenia obcego modelu, a usunięcie wzorca jest równie poprawną refaktoryzacją jak jego wprowadzenie.

**Efekt:** Zachowanie świadomie się zmienia: umowy FESTIVAL są teraz odrzucane, a model procentowy liczy tak samo na każdym etapie. Zostaje prosta metoda bez interfejsu i słownika, którą w razie potrzeby rozbudujemy tymi samymi krokami w przód.

**Różnica względem Javy:** mapa modeli to `IReadOnlyDictionary<string, ISettlementModel>` z inicjatorem, a brak modelu wykrywa `TryGetValue`. W Start `switch` z blokami to instrukcja `switch` z `case ...: { ... return ...; }`.

### Co widzimy

Rozliczenie z dystrybutorem ma dwa istniejące modele: procentowy (tydzień 1: 50%, 2: 40%, dalej 35%, minimalna gwarancja 500.00) i festiwalowy (stawka z obcego systemu `FestivalTariffClient`, w groszach jako `long`). Oba siedzą w jednym `switch`, konwersja jednostek jest wpleciona w logikę rozliczeń.

```csharp
case "FESTIVAL":
{
    var cents = _festival.WeeklyFeeInCents(deal.Title, week);
    return cents / 100m;
}
```

### Krok 1: Replace Conditional with Strategy (i Adapter dla obcego klienta)

**Zmiany:**

1. Utwórz nowy plik `ISettlementModel.cs`: interfejs z metodą `decimal Payout(Deal deal, int week, decimal ticketRevenue)`.
2. Gałąź `PERCENT` przenieś do nowej klasy `PercentageModel : ISettlementModel` (wyodrębnienie klasy); gwarancja ląduje w niej jako stała `MinimumGuarantee = 500.00m`. Gałąź `FESTIVAL` przenieś do `FestivalFeeAdapter : ISettlementModel`, który dostaje `FestivalTariffClient` w konstruktorze i konwertuje grosze (`/ 100m`).
3. W `DistributorSettlement` zamień `switch` na słownik `IReadOnlyDictionary<string, ISettlementModel>` z wpisami "PERCENT" i "FESTIVAL"; `Payout` wybiera model przez `TryGetValue`, a nieznany model rzuca ten sam `ArgumentException`. Pole `_festival` znika.

**Przed:**

```csharp
switch (deal.Model)
{
    case "PERCENT":
    {
        var percent = week == 1 ? 50 : week == 2 ? 40 : 35;
        var share = Math.Round(ticketRevenue * percent / 100, 2, MidpointRounding.AwayFromZero);
        return Math.Max(share, 500.00m);
    }
    case "FESTIVAL":
    {
        var cents = _festival.WeeklyFeeInCents(deal.Title, week);
        return cents / 100m;
    }
    default:
        throw new ArgumentException("nieznany model: " + deal.Model);
}
```

**Po (`ISettlementModel.cs`, nowy plik):**

```csharp
/// <summary>Strategy - wspólny kontrakt modeli rozliczeń.</summary>
public interface ISettlementModel
{
    decimal Payout(Deal deal, int week, decimal ticketRevenue);
}
```

**Po (`PercentageModel.cs`, nowy plik):**

```csharp
public sealed class PercentageModel : ISettlementModel
{
    private const decimal MinimumGuarantee = 500.00m;

    public decimal Payout(Deal deal, int week, decimal ticketRevenue)
    {
        var percent = week == 1 ? 50 : week == 2 ? 40 : 35;
        var share = Math.Round(ticketRevenue * percent / 100, 2, MidpointRounding.AwayFromZero);
        return Math.Max(share, MinimumGuarantee);
    }
}
```

**Po (`FestivalFeeAdapter.cs`, nowy plik):**

```csharp
public sealed class FestivalFeeAdapter : ISettlementModel
{
    private readonly FestivalTariffClient _client;

    public FestivalFeeAdapter(FestivalTariffClient client)
    {
        _client = client;
    }

    public decimal Payout(Deal deal, int week, decimal ticketRevenue)
    {
        return _client.WeeklyFeeInCents(deal.Title, week) / 100m;
    }
}
```

**Po (`DistributorSettlement.cs`):**

```csharp
private readonly IReadOnlyDictionary<string, ISettlementModel> _models = new Dictionary<string, ISettlementModel>
{
    ["PERCENT"] = new PercentageModel(),
    ["FESTIVAL"] = new FestivalFeeAdapter(new FestivalTariffClient()),
};

public decimal Payout(Deal deal, int week, decimal ticketRevenue)
{
    if (!_models.TryGetValue(deal.Model, out var model))
    {
        throw new ArgumentException("nieznany model: " + deal.Model);
    }
    return model.Payout(deal, week, ticketRevenue);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s14` - 18 testów zielonych; `Step1AdapterPaysTheFestivalFeeConvertedFromCents` sprawdza 300.00 i 150.00.
**Co powiedzieć:** uzasadnienie to dwa **istniejące** warianty z różnymi właścicielami i obcy interfejs. Adapter ma realną pracę (konwersja jednostek), nie jest pustym przekazaniem 1:1.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s14 0 1`

### Krok 2: Wariant znika - Safe Delete adaptera

**Zmiany:**

1. Umowy festiwalowe wygasły: usuń wpis `"FESTIVAL"` ze słownika w `DistributorSettlement`.
2. Usuń plik `FestivalFeeAdapter.cs` (bezpieczne usunięcie - po punkcie 1 nikt już go nie używa).

**Przed:**

```csharp
private readonly IReadOnlyDictionary<string, ISettlementModel> _models = new Dictionary<string, ISettlementModel>
{
    ["PERCENT"] = new PercentageModel(),
    ["FESTIVAL"] = new FestivalFeeAdapter(new FestivalTariffClient()),
};
```

**Po:**

```csharp
private readonly IReadOnlyDictionary<string, ISettlementModel> _models = new Dictionary<string, ISettlementModel>
{
    ["PERCENT"] = new PercentageModel(),
};
```

**Uruchom:** test zielony; `AfterTheVariantIsGoneFestivalDealsAreRejected` - to świadoma zmiana zachowania, dlatego sprawdzana osobno, a nie testem równoważności.
**Co powiedzieć:** zostaje Strategy z jedną implementacją i słownikiem z jednym wpisem - klasyczny sygnał nadmiaru wzorca ze slajdu 3.5.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s14 1 2`

### Krok 3: Usunięcie wzorca

**Zmiany:**

1. Wstaw ciało `PercentageModel.Payout` do `DistributorSettlement.Payout` (włączenie metody w miejsce wywołania); zamiast `TryGetValue` warunek `deal.Model != "PERCENT"` rzuca ten sam wyjątek.
2. Przenieś stałą `MinimumGuarantee` do `DistributorSettlement`.
3. Usuń słownik `_models` oraz pliki `PercentageModel.cs` i `ISettlementModel.cs` - oba typy znikają.

**Przed:**

```csharp
public decimal Payout(Deal deal, int week, decimal ticketRevenue)
{
    if (!_models.TryGetValue(deal.Model, out var model))
    {
        throw new ArgumentException("nieznany model: " + deal.Model);
    }
    return model.Payout(deal, week, ticketRevenue);
}
```

**Po:**

```csharp
private const decimal MinimumGuarantee = 500.00m;

public decimal Payout(Deal deal, int week, decimal ticketRevenue)
{
    if (deal.Model != "PERCENT")
    {
        throw new ArgumentException("nieznany model: " + deal.Model);
    }
    var percent = week == 1 ? 50 : week == 2 ? 40 : 35;
    var share = Math.Round(ticketRevenue * percent / 100, 2, MidpointRounding.AwayFromZero);
    return Math.Max(share, MinimumGuarantee);
}
```

**Uruchom:** test zielony - model procentowy rozlicza się tak samo przed wzorcem, ze wzorcem i po jego usunięciu.
**Co powiedzieć:** usunięcie wzorca jest równie poprawną refaktoryzacją jak jego wprowadzenie. Gdy wróci drugi model, przywrócimy Strategy tymi samymi krokami w przód.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s14 2 3`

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
**Namespace:** `Training.Workshop.M3.S15Invariants` · **Test:** `scripts/warsztat.sh --lang cs test m3/s15` (`S15InvariantsTest`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `Reservation` to anemiczna klasa z publicznymi setterami, walidację robi tylko `BookingService`, więc import pliku partnera tworzy niepoprawne rezerwacje. Zamieniamy klasę na niezmienny rekord i przenosimy strażników do jego konstruktora.

**Zasada:** Inwariant to warunek, który obiekt spełnia przez całe życie, a jego naturalnym właścicielem jest sam model domeny. Pilnują go konstruktor i niezmienność, a nie każdy serwis z osobna; reguły wymagające danych spoza obiektu należą do przypadku użycia.

**Efekt:** Złej rezerwacji nie da się utworzyć żadną ścieżką - import stał się chroniony, choć go nie zmienialiśmy. Zachowanie importu świadomie się zmienia: błędny wiersz kończy się teraz wyjątkiem.

**Różnica względem Javy:** Start to klasa z auto-właściwościami `{ get; set; }` (odpowiednik JavaBeana z setterami). C# nie ma kompaktowego konstruktora rekordu, więc w kroku 2 rekord dostaje jawny konstruktor ze strażnikami i właściwości tylko `{ get; }` (bez `init`). Warto o tym powiedzieć: pozycyjny rekord z kroku 1 ma właściwości `init`, więc wyrażenie `with { Seats = 0 }` ominęłoby każdego strażnika w konstruktorze - dopiero właściwości bez `init` zamykają tę furtkę.

### Co widzimy

`Reservation` to anemiczna klasa z publicznymi setterami. Walidację (e-mail z `@`, co najmniej jedno miejsce, kwota nieujemna) robi tylko `BookingService`. `ReservationImport` (plik partnera `email;miejsca;kwota`) tworzy model z pominięciem walidacji - i przepuszcza `jan-kino.pl;0;-5.00`.

```csharp
var reservation = new Reservation();
reservation.Email = columns[0];
reservation.Seats = int.Parse(columns[1], CultureInfo.InvariantCulture);
reservation.Total = decimal.Parse(columns[2], CultureInfo.InvariantCulture);
```

### Krok 1: Remove Setting Method i konwersja na rekord

**Zmiany:**

1. Klasę `Reservation` z publicznymi setterami zamieniamy na rekord pozycyjny z tymi samymi trzema danymi (⌥⏎ i konwersja do rekordu; jeśli Rider jej nie proponuje, przepisujemy klasę ręcznie).
2. W `BookingService.Book` trzy przypisania właściwości zastępujemy jednym wywołaniem konstruktora. Walidacja na razie zostaje w serwisie.
3. To samo robimy w `ReservationImport.ImportLine`. Import nadal niczego nie sprawdza.

**Przed (`Reservation.cs`, cała klasa):**

```csharp
public class Reservation
{
    public string? Email { get; set; }

    public int Seats { get; set; }

    public decimal Total { get; set; }
}
```

**Po (`Reservation.cs`, cały rekord):**

```csharp
public sealed record Reservation(string Email, int Seats, decimal Total);
```

**Przed (`BookingService.cs`, metoda `Book`):**

```csharp
public string Book(string email, int seats, decimal total)
{
    if (email is null || !email.Contains('@'))
    {
        throw new ArgumentException("niepoprawny email: " + email);
    }
    if (seats < 1)
    {
        throw new ArgumentException("liczba miejsc musi byc dodatnia: " + seats);
    }
    if (total < 0)
    {
        throw new ArgumentException("kwota nie moze byc ujemna: " + total.ToString(CultureInfo.InvariantCulture));
    }
    var reservation = new Reservation();
    reservation.Email = email;
    reservation.Seats = seats;
    reservation.Total = total;
    return "zarezerwowano: " + reservation.Email + ", miejsc " + reservation.Seats
        + ", kwota " + reservation.Total.ToString(CultureInfo.InvariantCulture);
}
```

**Po (`BookingService.cs`, metoda `Book`):**

```csharp
public string Book(string email, int seats, decimal total)
{
    if (email is null || !email.Contains('@'))
    {
        throw new ArgumentException("niepoprawny email: " + email);
    }
    if (seats < 1)
    {
        throw new ArgumentException("liczba miejsc musi byc dodatnia: " + seats);
    }
    if (total < 0)
    {
        throw new ArgumentException("kwota nie moze byc ujemna: " + total.ToString(CultureInfo.InvariantCulture));
    }
    var reservation = new Reservation(email, seats, total);
    return "zarezerwowano: " + reservation.Email + ", miejsc " + reservation.Seats
        + ", kwota " + reservation.Total.ToString(CultureInfo.InvariantCulture);
}
```

**Przed (`ReservationImport.cs`, metoda `ImportLine`):**

```csharp
public string ImportLine(string line)
{
    var columns = line.Split(';');
    var reservation = new Reservation();
    reservation.Email = columns[0];
    reservation.Seats = int.Parse(columns[1], CultureInfo.InvariantCulture);
    reservation.Total = decimal.Parse(columns[2], CultureInfo.InvariantCulture);
    return "zaimportowano: " + reservation.Email + ", miejsc " + reservation.Seats
        + ", kwota " + reservation.Total.ToString(CultureInfo.InvariantCulture);
}
```

**Po (`ReservationImport.cs`, metoda `ImportLine`):**

```csharp
public string ImportLine(string line)
{
    var columns = line.Split(';');
    var reservation = new Reservation(columns[0], int.Parse(columns[1], CultureInfo.InvariantCulture),
        decimal.Parse(columns[2], CultureInfo.InvariantCulture));
    return "zaimportowano: " + reservation.Email + ", miejsc " + reservation.Seats
        + ", kwota " + reservation.Total.ToString(CultureInfo.InvariantCulture);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s15` - 17 testów zielonych; `ImportWithoutInvariantsCreatesInvalidReservation` pokazuje, że import wciąż tworzy złą rezerwację.
**Co powiedzieć:** obiekt jest niezmienny i powstaje w całości w jednym wywołaniu - to warunek, żeby w ogóle dało się pilnować inwariantów.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s15 0 1`

### Krok 2: Move - strażnicy do konstruktora rekordu

**Zmiany:**

1. Rekord pozycyjny `Reservation` zamieniamy na rekord z jawnym konstruktorem i właściwościami `{ get; }` bez `init`, żeby wyrażenie `with` nie mogło ominąć walidacji.
2. Trzy warunki walidacji wycinamy z `BookingService.Book` i wklejamy na początek tego konstruktora. Treść warunków i komunikaty się nie zmieniają.
3. W `Book` zostaje utworzenie rezerwacji i złożenie odpowiedzi.
4. `ReservationImport` się nie zmienia, ale od teraz i on nie utworzy niepoprawnej rezerwacji, bo korzysta z tego samego konstruktora.

**Przed (`Reservation.cs`, cały rekord):**

```csharp
public sealed record Reservation(string Email, int Seats, decimal Total);
```

**Po (`Reservation.cs`, cały rekord):**

```csharp
public sealed record Reservation
{
    public Reservation(string email, int seats, decimal total)
    {
        if (email is null || !email.Contains('@'))
        {
            throw new ArgumentException("niepoprawny email: " + email);
        }
        if (seats < 1)
        {
            throw new ArgumentException("liczba miejsc musi byc dodatnia: " + seats);
        }
        if (total < 0)
        {
            throw new ArgumentException("kwota nie moze byc ujemna: " + total.ToString(CultureInfo.InvariantCulture));
        }
        Email = email;
        Seats = seats;
        Total = total;
    }

    public string Email { get; }

    public int Seats { get; }

    public decimal Total { get; }
}
```

**Przed (`BookingService.cs`, metoda `Book`):**

```csharp
public string Book(string email, int seats, decimal total)
{
    if (email is null || !email.Contains('@'))
    {
        throw new ArgumentException("niepoprawny email: " + email);
    }
    if (seats < 1)
    {
        throw new ArgumentException("liczba miejsc musi byc dodatnia: " + seats);
    }
    if (total < 0)
    {
        throw new ArgumentException("kwota nie moze byc ujemna: " + total.ToString(CultureInfo.InvariantCulture));
    }
    var reservation = new Reservation(email, seats, total);
    return "zarezerwowano: " + reservation.Email + ", miejsc " + reservation.Seats
        + ", kwota " + reservation.Total.ToString(CultureInfo.InvariantCulture);
}
```

**Po (`BookingService.cs`, metoda `Book`):**

```csharp
public string Book(string email, int seats, decimal total)
{
    var reservation = new Reservation(email, seats, total);
    return "zarezerwowano: " + reservation.Email + ", miejsc " + reservation.Seats
        + ", kwota " + reservation.Total.ToString(CultureInfo.InvariantCulture);
}
```

(klasa `ReservationImport` bez zmian)

**Uruchom:** test zielony; ścieżka przez serwis daje te same komunikaty, a `Step2ImportCannotCreateInvalidReservation` pokazuje, że import jest chroniony, choć go nie zmienialiśmy.
**Co powiedzieć:** inwariant ma jednego właściciela - model. To też DRY: reguła poprawności rezerwacji istnieje w jednym miejscu.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s15 1 2`

### Rozwiązanie i uzasadnienie

Nie da się utworzyć rezerwacji w złym stanie, niezależnie od ścieżki (kasa, online, import), także przez `with`. Serwis tylko koordynuje.

### Pułapki

- Walidacja w atrybutach na DTO (`[Required]`, `[EmailAddress]`, `[Range]`) zamiast w modelu - omija ją każda ścieżka bez frameworka (model binding ASP.NET Core).
- Inwarianty, które wymagają danych spoza obiektu (np. dostępność miejsca) - to reguła przypadku użycia, nie konstruktora.
- Rekord pozycyjny z właściwościami `init` i walidacją tylko w konstruktorze - `with` i inicjator obiektu ją omijają.

### Pytanie do sali

Ile ścieżek tworzy wasz najważniejszy obiekt domeny? Czy wszystkie przechodzą przez tę samą walidację?

## Scena s16. Sprzężenie protokołu - ukryta kolejność wywołań

**Temat ze slajdów:** 3.3. Ukryj decyzję, która może się zmienić
**Namespace:** `Training.Workshop.M3.S16TemporalCoupling` · **Test:** `scripts/warsztat.sh --lang cs test m3/s16` (`S16EquivalenceTest`)
**Czas:** ~6 min

### W skrócie

**Co robimy:** `TicketPrinter` wymaga wywołania trzech setterów przed `Print`, czego nie widać w typach - pominięcie kończy się wyjątkiem w `Print`. Przenosimy dane do parametrów `Print`, a potem do rekordu `TicketRequest` z walidacją.

**Zasada:** Sprzężenie czasowe (protokołu) to ukryte wymaganie kolejności wywołań, o którym klient musi wiedzieć poza typami. Naprawia się je, zamieniając stan i kolejność na jawne dane wejściowe, które kompilator i konstruktor mogą sprawdzić.

**Efekt:** Drukarka jest bezstanowa i bezpieczna współbieżnie, a niekompletne dane są odrzucane w chwili tworzenia żądania. Klient zamiast trzech wywołań buduje jeden obiekt.

**Różnica względem Javy:** w Start pola są nullowalne (`Screening?`, `int?`, `string?`), a `Print` używa operatora `!` - on tylko ucisza ostrzeżenia nullable, więc zapomniane wywołanie to `NullReferenceException` (brak seansu lub kupującego) albo `InvalidOperationException` (brak miejsca w `int?`) w `Print`. `TicketRequest` w kroku 2 to rekord z jawnym konstruktorem i `ArgumentNullException.ThrowIfNull`.

### Co widzimy

`TicketPrinter` wymaga wywołania `SelectScreening`, `SelectSeat` i `ForBuyer` przed `Print`. Nic w typach tego nie mówi: zapomniane wywołanie to wyjątek w `Print`, a drukarka współdzielona przez dwie kasy miesza dane klientów. `TicketDesk` (klient) zna ten protokół.

```csharp
_printer.SelectScreening(screening);
_printer.SelectSeat(seat);
_printer.ForBuyer(buyer);
return _printer.Print();
```

Na żywo: w `TicketDesk` zakomentuj `SelectSeat` i uruchom test - `InvalidOperationException: Nullable object must have a value` z wnętrza `Print` (a bez `SelectScreening` - `NullReferenceException`). Kompilator nic nie zgłosił, bo `!` go uciszył. Cofnij.

### Krok 1: Change Signature - wszystko, czego potrzeba, w parametrach

**Zmiany:**

1. Metoda `Print` dostaje parametry `screening`, `seat` i `buyer` (Change Signature, ⌘F6) i korzysta z nich zamiast z pól. Operatory `!` znikają, bo typy parametrów nie dopuszczają braku wartości.
2. Z `TicketPrinter` usuwamy trzy pola oraz metody `SelectScreening`, `SelectSeat` i `ForBuyer` (Safe Delete, ⌘⌦). Drukarka nie przechowuje już żadnego stanu.
3. W `TicketDesk.Issue` znikają trzy wywołania przygotowujące, a dane trafiają wprost do `Print`.

**Przed (`TicketPrinter.cs`, cała klasa):**

```csharp
public sealed class TicketPrinter
{
    private Screening? _screening;
    private int? _seat;
    private string? _buyer;

    public void SelectScreening(Screening screening)
    {
        _screening = screening;
    }

    public void SelectSeat(int seat)
    {
        _seat = seat;
    }

    public void ForBuyer(string email)
    {
        _buyer = email;
    }

    public string Print()
    {
        return "BILET " + _screening!.Title + " (" + _screening.Format + ") "
            + _screening.Start.ToString("yyyy-MM-dd'T'HH:mm", CultureInfo.InvariantCulture)
            + ", miejsce " + _seat!.Value + ", dla " + _buyer!.ToLowerInvariant();
    }
}
```

**Po (`TicketPrinter.cs`, cała klasa):**

```csharp
public sealed class TicketPrinter
{
    public string Print(Screening screening, int seat, string buyer)
    {
        return "BILET " + screening.Title + " (" + screening.Format + ") "
            + screening.Start.ToString("yyyy-MM-dd'T'HH:mm", CultureInfo.InvariantCulture)
            + ", miejsce " + seat + ", dla " + buyer.ToLowerInvariant();
    }
}
```

**Przed (`TicketDesk.cs`, metoda `Issue`):**

```csharp
public string Issue(Screening screening, int seat, string buyer)
{
    _printer.SelectScreening(screening);
    _printer.SelectSeat(seat);
    _printer.ForBuyer(buyer);
    return _printer.Print();
}
```

**Po (`TicketDesk.cs`, metoda `Issue`):**

```csharp
public string Issue(Screening screening, int seat, string buyer)
{
    return _printer.Print(screening, seat, buyer);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m3/s16` - 7 testów zielonych.
**Co powiedzieć:** protokół "najpierw ustaw, potem drukuj" stał się kontraktem sprawdzanym przez kompilator (także przez analizę nullable - operatory `!` zniknęły). Drukarka jest bezstanowa, więc bezpieczna współbieżnie.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s16 0 1`

### Krok 2: Introduce Parameter Object

**Zmiany:**

1. Trzy parametry metody `Print` łączymy w nowy typ `TicketRequest` (Extract Class from Parameters, ⌃T), który zapisujemy jako rekord z jawnym konstruktorem.
2. Konstruktor `TicketRequest` odrzuca brakujący seans i brakującego kupującego (`ArgumentNullException.ThrowIfNull`), więc niekompletne żądanie w ogóle nie powstanie.
3. `Print` przyjmuje `TicketRequest` i z niego odczytuje dane. Treść wydruku się nie zmienia.
4. `TicketDesk.Issue` buduje żądanie i przekazuje je drukarce.

**Po (`TicketRequest.cs`, nowy rekord):**

```csharp
public sealed record TicketRequest
{
    public TicketRequest(Screening screening, int seat, string buyer)
    {
        ArgumentNullException.ThrowIfNull(screening);
        ArgumentNullException.ThrowIfNull(buyer);
        Screening = screening;
        Seat = seat;
        Buyer = buyer;
    }

    public Screening Screening { get; }

    public int Seat { get; }

    public string Buyer { get; }
}
```

**Przed (`TicketPrinter.cs`, cała klasa):**

```csharp
public sealed class TicketPrinter
{
    public string Print(Screening screening, int seat, string buyer)
    {
        return "BILET " + screening.Title + " (" + screening.Format + ") "
            + screening.Start.ToString("yyyy-MM-dd'T'HH:mm", CultureInfo.InvariantCulture)
            + ", miejsce " + seat + ", dla " + buyer.ToLowerInvariant();
    }
}
```

**Po (`TicketPrinter.cs`, cała klasa):**

```csharp
public sealed class TicketPrinter
{
    public string Print(TicketRequest request)
    {
        var screening = request.Screening;
        return "BILET " + screening.Title + " (" + screening.Format + ") "
            + screening.Start.ToString("yyyy-MM-dd'T'HH:mm", CultureInfo.InvariantCulture)
            + ", miejsce " + request.Seat + ", dla " + request.Buyer.ToLowerInvariant();
    }
}
```

**Przed (`TicketDesk.cs`, metoda `Issue`):**

```csharp
public string Issue(Screening screening, int seat, string buyer)
{
    return _printer.Print(screening, seat, buyer);
}
```

**Po (`TicketDesk.cs`, metoda `Issue`):**

```csharp
public string Issue(Screening screening, int seat, string buyer)
{
    return _printer.Print(new TicketRequest(screening, seat, buyer));
}
```

**Uruchom:** test zielony; `Step2RejectsIncompleteRequestAtCreation` - niekompletne żądanie (`null!`) jest odrzucane `ArgumentNullException` przy tworzeniu, a nie w `Print`.
**Co powiedzieć:** błąd wychodzi tam, gdzie powstał, a nie trzy wywołania dalej. Adnotacje nullable ostrzegają w czasie kompilacji, strażnik w konstruktorze chroni w czasie działania programu (np. dane z deserializacji).
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m3/s16 1 2`

### Rozwiązanie i uzasadnienie

Sprzężenie czasowe zostało zamienione na zależność od danych. To samo dotyczy protokołów efektów (s12): kolejność, która ma znaczenie, powinna być jawna i przetestowana.

### Pułapki

- Metoda `Init()` wymagana przed użyciem obiektu - ten sam zapach w innej formie.
- Builder bez walidacji w `Build()` - przenosi problem, nie usuwa go.
- Operator `!` jako "naprawa" ostrzeżenia nullable - ukrywa protokół zamiast go usunąć.

### Pytanie do sali

Które API w waszym systemie wymaga "najpierw X, potem Y"? Jak klient ma się o tym dowiedzieć?

## Proponowana kolejność pokazu

**Ścieżka krótka (~85 min):** s01 (DRY) -> s02 (podobieństwo) -> s06 (YAGNI) -> s07 (SRP) -> s09 (LSP) -> s11 (DIP) -> s14 (wzorzec odwracalny). Z s12 pokaż tylko `scripts/warsztat.sh --lang cs diff m3/s12 3 4` i `S12UseCaseTest` (5 min), jeśli zostanie czas.

**Ścieżka pełna (~170 min, z przerwą):**

1. DRY, KISS, YAGNI: s01, s02, s03, s04, s05, s06 (~60 min) - na koniec pięć pytań ze slajdu o YAGNI (3.1) na przykładzie s06.
2. SOLID: s07, s08, s09, s10, s11 (~55 min).
3. Spójność, sprzężenie, granice: s15, s16, s13, s12 (~45 min).
4. Wzorce: s14 (~12 min) jako podsumowanie - wzorzec to kierunek serii refaktoryzacji, który można odwrócić.

Sceny s12 i s13 dobrze łączyć: po s12 zapytaj, jak upewnić się, że `App` nigdy nie użyje `Adapter` (w jednym projekcie kompilator tego nie pilnuje), i przejdź do s13.

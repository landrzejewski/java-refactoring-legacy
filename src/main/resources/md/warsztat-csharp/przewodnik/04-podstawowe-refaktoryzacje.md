# Moduł 4. Podstawowe refaktoryzacje - warsztat CineLegacy (C#): przewodnik prowadzącego

Trzynaście krótkich scen w domenie kina pokazuje na żywo każdą technikę z modułu 4: od testu charakterystyki, przez Rename, Extract i Inline, Move Method i Move Field, Extract Class, aż po hermetyzację pól, kolekcji i warunków. Każda scena ma kod wyjściowy (`Start`), gotowe snapshoty po każdym kroku (`StepN`) i test, który po każdym ruchu w IDE ma być zielony. Tam, gdzie tematem jest pułapka semantyki, test ją dokumentuje: pokazuje, co by się zepsuło, i dlaczego bezpieczny krok wygląda inaczej.

Kod portu C# leży w `csharp/src/Training.Workshop/M4/SNN.../{Start,Step1,...}`, testy (xUnit) w `csharp/tests/Training.Workshop.Tests/M4/SNN.../`. Tam, gdzie C# ma inny mechanizm niż Java (`decimal` zamiast `BigDecimal`, `TimeProvider` zamiast `Clock`, właściwości zamiast getterów, `const` zamiast `static final`), scena używa idiomu C#, a akapit **Różnica względem Javy** mówi, co i dlaczego wygląda inaczej. Wspólne zasady portu: kwoty to `decimal` (literały `40.00m`, zaokrąglenie `Math.Round(x, 2, MidpointRounding.AwayFromZero)`), wydruki kwot i czasu są jawnie formatowane z `CultureInfo.InvariantCulture` (w C# konkatenacja `decimal` albo `DateTime` zależy od bieżącej kultury, w Javie `toString` nie), a wyjątek stanu to `InvalidOperationException`.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh --lang cs list m4            # sceny modułu i ich kroki
scripts/warsztat.sh --lang cs test m4/s05        # testy jednej sceny
scripts/warsztat.sh --lang cs test m4            # wszystkie sceny modułu (230 testów)
scripts/warsztat.sh --lang cs diff m4/s05 2 3    # co zmienia krok 3 względem kroku 2 (0 = Start)
scripts/warsztat.sh --lang cs diff m4/s05 2 3 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh --lang cs jump m4/s05 2      # skopiuj Step2 do Start, gdy brakuje czasu
scripts/warsztat.sh --lang cs next m4/s05        # następny krok do Start + podsumowanie zmian
scripts/warsztat.sh next                         # kolejny krok tej samej sceny (język i scena zapamiętane)
scripts/warsztat.sh prev                         # krok wstecz
scripts/warsztat.sh status                       # który krok jest teraz w Start
scripts/warsztat.sh --lang cs reset m4/s05       # przywróć Start po pokazie
```

- Zasada: **jeden krok - jeden test - jedno zdanie komentarza.** Ruch w Rider, uruchomienie testu sceny (ikona w gutterze przy klasie testu albo okno Unit Tests), zdanie z sekcji "Co powiedzieć".
- **Krok po kroku bez numerów:** `scripts/warsztat.sh --lang cs next m4/sNN` wstawia do `Start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `Start`. Skrypt pamięta język i ostatnią scenę, więc potem wystarczy samo `next`. Ręczne zmiany w `Start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- Pracujesz zawsze w katalogu (namespace) `Start`. Snapshoty `StepN` są po to, żeby pokazać `diff` albo przeskoczyć (`next`, `jump`), gdy coś się rozjedzie.
- W scenach o pułapkach (s01, s02, s05, s06, s07) warto najpierw **zrobić naiwny ruch na żywo**, pokazać czerwony test, cofnąć (⌘Z) i dopiero wtedy wykonać krok z przewodnika.
- Sceny s10 i s11 zawierają kroki, które **świadomie zmieniają zachowanie**. Test ma dla nich osobne oczekiwania. Powiedz to na głos: to osobny commit, a nie refaktoryzacja.
- Skróty w Rider (keymap macOS w stylu IntelliJ): ⇧F6 Rename, ⌥⌘V Introduce Variable, ⌥⌘F Introduce Field, ⌥⌘P Introduce Parameter, ⌥⌘M Extract Method, ⌥⌘N Inline, F6 Move, ⌘F6 Change Signature, ⌘⌦ Safe Delete, ⌃T Refactor This (menu wszystkich refaktoryzacji dostępnych w miejscu kursora). Gdy nie pamiętasz nazwy ruchu, ⌃T i wybór z listy zawsze działa.

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Namespace | Czas |
| --- | --- | --- | --- | --- |
| s00 | 2.7. Test charakteryzujący zapisuje, co kod robi dziś; 2.7. Determinizm i dobór przypadków | 2 | `M4.S00Characterization` | ~15 min |
| s01 | 4.4. Zmiana nazwy (Rename) | 3 | `M4.S01Rename` | ~12 min |
| s02 | 4.2. Wyodrębnienie zmiennej (Extract Variable) | 3 | `M4.S02ExtractVariable` | ~8 min |
| s03 | 4.2. Wyodrębnienie stałej (Extract Constant); 4.10. Nazwane stałe zamiast magicznych liczb (Replace Magic Numbers with Named Constants) | 3 | `M4.S03MagicNumbers` | ~10 min |
| s04 | 4.1. Wyodrębnienie metody (Extract Method) | 3 | `M4.S04ExtractMethod` | ~15 min |
| s05 | 4.3. Wklejenie zmiennej (Inline Variable) | 3 | `M4.S05InlineVariable` | ~12 min |
| s06 | 4.3. Wklejenie metody (Inline Method) | 2 | `M4.S06InlineMethod` | ~8 min |
| s07 | 4.5. Przeniesienie metody (Move Method) | 2 | `M4.S07MoveMethod` | ~10 min |
| s08 | 4.5. Przeniesienie pola (Move Field) | 3 | `M4.S08MoveField` | ~10 min |
| s09 | 4.6. Wyodrębnienie klasy (Extract Class); 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność | 3 | `M4.S09ExtractClass` | ~15 min |
| s10 | 4.7. Hermetyzacja pola (Encapsulate Field) | 3 | `M4.S10EncapsulateField` | ~10 min |
| s11 | 4.8. Hermetyzacja kolekcji (Encapsulate Collection) | 3 | `M4.S11EncapsulateCollection` | ~12 min |
| s12 | 4.9. Hermetyzacja warunku (Encapsulate Conditional) | 3 | `M4.S12EncapsulateConditional` | ~8 min |

Pełne nazwy namespace zaczynają się od `Training.Workshop.`, katalogi to `csharp/src/Training.Workshop/M4/S00Characterization` itd.

## Scena s00. Test charakterystyki przed pierwszą zmianą

**Temat ze slajdów:** 2.7. Test charakteryzujący zapisuje, co kod robi dziś; 2.7. Determinizm i dobór przypadków
**Namespace:** `Training.Workshop.M4.S00Characterization` · **Test:** `scripts/warsztat.sh --lang cs test m4/s00` (`S00CharacterizationTest`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** `BookingConfirmation.Confirm` drukuje potwierdzenie bez żadnego testu, a w wydruku jest bieżący czas i kwoty zależne od bieżącej kultury (`CultureInfo.CurrentCulture`). Najpierw zapisujemy w teście pełny dokument, potem robimy szew na zegar i dopiero wtedy pierwszą ekstrakcję.

**Zasada:** Test charakterystyki zapisuje, co kod faktycznie robi, a nie co powinien robić - razem z dziwnymi regułami. Stosujemy go przed pierwszą zmianą kodu bez testów, a ten sam zestaw oczekiwań uruchamiamy na każdym etapie jako test równoważności. Nie mylić z testem, który liczy oczekiwania tym samym algorytmem co kod.

**Efekt:** Mamy deterministyczny test całego dokumentu, wstrzykiwany `TimeProvider` i wydzieloną metodę `TicketPrice`, a stary konstruktor dalej działa. Znaleziska (rabat od 11 biletów, kwoty zależne od kultury) zostają zapisane, ale niepoprawione, bo to osobne decyzje.

**Różnica względem Javy:** domyślne `Locale` to w C# `CultureInfo.CurrentCulture`, a zapach "formatowanie bez Locale" to `double.ToString("F2")` bez podanej kultury. Zamiast `Clock` jest `TimeProvider` (`TimeProvider.System` w produkcji, `FakeTimeProvider` z `Microsoft.Extensions.Time.Testing` w teście). Znacznik czasu port drukuje zawsze jako `yyyy-MM-ddTHH:mm:ss` (Java pomija sekundy, gdy są zerowe), a godzinę seansu jawnie jako `HH:mm`.

### Co widzimy

`BookingConfirmation.Confirm` drukuje potwierdzenie rezerwacji. Nie ma żadnego testu, a dokument czytają klienci i infolinia. Zanim cokolwiek zmienimy, zapisujemy, co kod **robi**. Na drodze stoją dwie rzeczy: bieżący czas w ostatniej linii i `ToString("F2")` bez kultury.

```csharp
if (b.TicketTypes.Count > 10)
{
    sum = sum * 0.9;
}
...
+ "Do zaplaty: " + (sum + fee).ToString("F2") + "\n"
+ "Wygenerowano: " + DateTime.Now.ToString("yyyy-MM-dd'T'HH:mm:ss", CultureInfo.InvariantCulture) + "\n";
```

W tej scenie najważniejszy jest test `S00CharacterizationTest`. Powstaje w trzech ruchach (A, B, C), a kod `Start/Step1/Step2` tylko za nim nadąża.

**Ruch A (na `Start`, przed krokiem 1):** napisz `Assert.Equal("", new BookingConfirmation().Confirm(booking))`, uruchom i skopiuj rzeczywisty wynik z komunikatu błędu do oczekiwań. Test dalej jest czerwony, bo zmienia się sekunda. Dodaj "scrubber", który maskuje linię z czasem (`Regex.Replace(document, "Wygenerowano: .*\n", "Wygenerowano: <czas>\n")`), i ustaw kulturę jawnie na czas wywołania (`InCulture(pl-PL, ...)`). Teraz test jest zielony i deterministyczny. Dopisz przypadki na obu bokach progów: 10 i 11 biletów, rano i wieczorem, kasa i online.

W trakcie wychodzą dwa znaleziska, które test zapisuje, a nie poprawia:

- rabat grupowy działa od **11** biletów (`> 10`), choć regulamin mówi "10+" - przypadek nazwany `ZASTANE: ...`,
- kwoty zależą od kultury serwera: na `pl-PL` jest `74,00`, na `en-US` `74.00` (test `FoundDuringCharacterizationAmountsDependOnServerLocale`).

### Krok 1: Parameterize Constructor - wstrzyknięty TimeProvider

**Zmiany:**

1. W `Confirm` zamień `DateTime.Now` na `TimeProvider.System.GetLocalNow().DateTime`.
2. Wyrażenie `TimeProvider.System` przenieś do nowego prywatnego pola tylko do odczytu `_clock` (Introduce Field). W miejscu użycia zostaje `_clock.GetLocalNow().DateTime`.
3. Inicjalizację pola przenieś do konstruktora i zamień ją na parametr `clock` typu `TimeProvider` (Introduce Parameter). Konstruktor `BookingConfirmation(TimeProvider clock)` przypisuje `_clock = clock;`.
4. Dopisz konstruktor bezargumentowy delegujący do nowego: `: this(TimeProvider.System)` - to dwie linie. Dzięki temu dotychczasowi klienci klasy nie widzą różnicy.

**Przed:**

```csharp
public sealed class BookingConfirmation
{
    public string Confirm(Booking b)
    {
        double sum = 0;
        ...
        return "POTWIERDZENIE REZERWACJI\n"
            ...
            + "Wygenerowano: " + DateTime.Now.ToString("yyyy-MM-dd'T'HH:mm:ss", CultureInfo.InvariantCulture) + "\n";
    }
}
```

**Po:**

```csharp
private readonly TimeProvider _clock;

public BookingConfirmation()
    : this(TimeProvider.System)
{
}

public BookingConfirmation(TimeProvider clock)
{
    _clock = clock;
}
```

**Po (ostatnia linia dokumentu w `Confirm`):**

```csharp
+ "Wygenerowano: " + _clock.GetLocalNow().DateTime.ToString("yyyy-MM-dd'T'HH:mm:ss", CultureInfo.InvariantCulture) + "\n";
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m4/s00` - 15 testów zielonych, w tym `FromStep1TheWholeDocumentIsDeterministic` (z zatrzymanym `FakeTimeProvider` porównujemy także linię z czasem, bez scrubbera).
**Co powiedzieć:** to minimalna zmiana, która robi szew dla testu. Stary konstruktor zostaje, więc produkcyjni klienci nie widzą różnicy. Scrubber był rusztowaniem i od tego kroku jest potrzebny tylko dla `Start`.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s00 0 1`

### Krok 2: pierwsza refaktoryzacja pod ochroną testu

**Zmiany:**

1. W `Confirm` zaznacz ciało pętli: od deklaracji `double p;` do bloku `if (b.Start.Hour < 12) { p = p - 5.00; }`.
2. Wydziel z niego prywatną metodę `TicketPrice` (Extract Method). Metoda ma dwa wejścia (`b`, `t`) i jedno wyjście: zwraca `double` (`return p;` na końcu).
3. W pętli zostaje tylko `sum = sum + TicketPrice(b, t);`.

**Przed:**

```csharp
foreach (var t in b.TicketTypes)
{
    double p;
    if (b.Format == 3)
    {
        p = 40.00;
    }
    else if (b.Format == 2)
    {
        p = 32.00;
    }
    else
    {
        p = 25.00;
    }
    if (t == "S")
    {
        p = p * 0.75;
    }
    else if (t == "E")
    {
        p = p * 0.70;
    }
    else if (t == "C")
    {
        p = p * 0.60;
    }
    if (b.Start.Hour < 12)
    {
        p = p - 5.00;
    }
    sum = sum + p;
}
```

**Po:**

```csharp
foreach (var t in b.TicketTypes)
{
    sum = sum + TicketPrice(b, t);
}
```

Nowa metoda (ciało przeniesione z pętli bez zmian):

```csharp
private double TicketPrice(Booking b, string t)
{
    double p;
    if (b.Format == 3)
    {
        p = 40.00;
    }
    else if (b.Format == 2)
    {
        p = 32.00;
    }
    else
    {
        p = 25.00;
    }
    if (t == "S")
    {
        p = p * 0.75;
    }
    else if (t == "E")
    {
        p = p * 0.70;
    }
    else if (t == "C")
    {
        p = p * 0.60;
    }
    if (b.Start.Hour < 12)
    {
        p = p - 5.00;
    }
    return p;
}
```

**Uruchom:** test zielony - ten sam dokument, znak w znak.
**Co powiedzieć:** kusi, żeby przy okazji zamienić `double` na `decimal`, dodać `CultureInfo.InvariantCulture` i poprawić próg grupy. Każda z tych rzeczy zmienia wydruk, więc to trzy osobne decyzje z wymaganiem, a nie refaktoryzacja.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s00 1 2`

### Rozwiązanie i uzasadnienie

Test charakterystyki porównuje **pełny dokument**, a nie wybrane liczby, dla przypadków po obu stronach progów. Ten sam zestaw oczekiwań uruchamiamy na `Start`, `Step1` i `Step2`, co jest testem równoważności etapów. Oczekiwania zapisaliśmy raz, zatwierdzone przez człowieka, a nie liczone na nowo przez starą wersję kodu. Kod zmienia się minimalnie: szew na czas i jedna ekstrakcja.

### Pułapki

- Test, który wylicza oczekiwania tym samym algorytmem co kod ("drugi raz to samo"), niczego nie charakteryzuje.
- Test zależny od strefy czasowej, kultury albo bieżącej daty przejdzie na laptopie i padnie na CI. Tutaj `CultureInfo.CurrentCulture` (i `CurrentUICulture`) ustawiamy na czas wywołania i przywracamy w `finally`. Kultura płynie z kontekstem wykonania, więc równolegle uruchomione klasy testów xUnit sobie nie przeszkadzają, ale ustawienie jej "na cały proces" (`CultureInfo.DefaultThreadCurrentCulture`) już by przeszkadzało.
- "Poprawienie" znaleziska z charakterystyki w tym samym commicie co refaktoryzacja. Znalezisko zapisujemy (`ZASTANE: ...`), zgłaszamy i poprawiamy osobno.
- Brak sprawdzenia czułości testu. Zmień na chwilę `> 10` na `>= 10` w `Start` i zobacz, że test padnie. Potem cofnij.

### Pytanie do sali

Znaleźliście w charakterystyce ewidentny błąd (rabat od 11 biletów). Kto decyduje, czy go poprawić, i jak powinien wyglądać commit z poprawką?

## Scena s01. Rename - nazwy, które żyją poza C#

**Temat ze slajdów:** 4.4. Zmiana nazwy (Rename)
**Namespace:** `Training.Workshop.M4.S01Rename` · **Test:** `scripts/warsztat.sh --lang cs test m4/s01` (`S01EquivalenceTest`, `S01RenameLimitsTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** W `SalesReport` nazwy `Calc2`, `s`, `m`, `t` nic nie mówią, ale nazwa metody żyje w konfiguracji, a nazwy właściwości rekordu trafiają refleksją do nagłówka CSV. Zmieniamy nazwy od najbezpieczniejszych lokalnych do tych, które są kontraktem zewnętrznym.

**Zasada:** Rename nadaje nazwę opisującą rolę w kontekście, a nie typ ani implementację. Dla zmiennych lokalnych IDE robi to bezpiecznie, ale nazwa użyta w konfiguracji, refleksji, JSON czy ORM jest częścią API i wymaga strategii migracji. IDE nie widzi takich użyć, więc nie mylić automatycznej zmiany nazwy z bezpieczną zmianą kontraktu.

**Efekt:** Kod czyta się po nazwach ról, a oba kontrakty zostają nietknięte: stara nazwa `Calc2` jako przestarzały delegat, nagłówek CSV jako jawna stała. Koszt to delegat, którego nie wolno usunąć, dopóki ktoś nie zmieni konfiguracji na serwerach.

**Różnica względem Javy:** metoda z konfiguracji nazywa się w C# `Calc2` (PascalCase), więc wpis to `report.method=Calc2`. Rekord `Line` ma w `Start`, `Step1` i `Step2` celowo właściwości `t`, `n`, `d` z małej litery (część zapachu), dzięki czemu nagłówek z refleksji (`GetProperties()`) jest taki sam jak w Javie: `t;n;d`. `@Deprecated` to `[Obsolete]`, a `Properties` to ręczne parsowanie `klucz=wartość`. `GetMethod` zwraca w C# `null` zamiast rzucać, więc `ReportJob` sam rzuca `MissingMethodException` i opakowuje go w `InvalidOperationException`.

### Co widzimy

`SalesReport.Calc2(IReadOnlyList<Sale> s, bool flag)` składa CSV dla dystrybutora: `m`, `x`, `l`, `b`, a wiersz to `Line(string t, int n, decimal d)`. Dwie nazwy żyją poza C#:

```csharp
// ReportJob - w produkcji plik report.properties na serwerze
internal const string Config = """
    report.method=Calc2
    report.onlineOnly=true
    """;
...
var method = typeof(SalesReport).GetMethod(name, [typeof(IReadOnlyList<Sale>), typeof(bool)])
    ?? throw new MissingMethodException(nameof(SalesReport), name);

// SalesReport - nagłówek CSV liczony refleksją z nazw właściwości rekordu
return string.Join(";", typeof(Line).GetProperties().Select(p => p.Name));
```

### Krok 1: Rename zmiennych lokalnych i parametrów

**Zmiany:**

1. Zmień nazwy parametrów `Calc2` (zmiana nazwy): `s` na `sales`, `flag` na `onlineOnly`.
2. Zmień nazwy zmiennych lokalnych: `m` na `linesByTitle`, `x` na `sale`, `l` w pętli agregującej na `previous`, a w pętli składającej CSV i w parametrze `Row` na `line`, `b` na `csv`; w `Header` i `Row`: `v` na `values`, `c` i `p` na `property`.

**Przed:**

```csharp
public string Calc2(IReadOnlyList<Sale> s, bool flag)
{
    var m = new SortedDictionary<string, Line>(StringComparer.Ordinal);
    foreach (var x in s)
    {
        if (flag && !x.Online)
        {
            continue;
        }
        if (!m.TryGetValue(x.Title, out var l))
        {
            m[x.Title] = new Line(x.Title, x.Tickets, x.Amount);
        }
        ...
    }
    ...
}
```

**Po:**

```csharp
public string Calc2(IReadOnlyList<Sale> sales, bool onlineOnly)
{
    var linesByTitle = new SortedDictionary<string, Line>(StringComparer.Ordinal);
    foreach (var sale in sales)
    {
        if (onlineOnly && !sale.Online)
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m4/s01` - 14 testów zielonych.
**Co powiedzieć:** zasięg lokalny, zero użyć poza metodą, więc IDE robi to w stu procentach bezpiecznie. Od tego zaczynamy każde porządkowanie, bo tanie nazwy ułatwiają następne kroki.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s01 0 1`

### Krok 2: Rename metody z delegatem dla starej nazwy

**Zmiany:**

1. Najpierw na żywo naiwnie: zmień nazwę metody `Calc2` na `RevenueCsv` wszędzie w kodzie, bez ruszania tekstów. Uruchom test: `EveryStepRunsTheConfiguredJob` jest czerwony (`InvalidOperationException: Zadanie raportu nie działa: ...`, w środku `MissingMethodException` dla `Calc2`) - automat nie wie, że tekst w konfiguracji to nazwa metody. Cofnij zmianę.
2. Teraz poprawnie: skopiuj metodę i nazwij kopię `RevenueCsv`.
3. Ciało `Calc2` zamień na delegowanie `return RevenueCsv(sales, onlineOnly);`, dodaj atrybut `[Obsolete(...)]` i komentarz XML z warunkiem usunięcia.

**Przed:**

```csharp
/// <summary>Wywoływana także refleksyjnie przez ReportJob - nazwa metody jest w konfiguracji.</summary>
public string Calc2(IReadOnlyList<Sale> sales, bool onlineOnly)
{
    var linesByTitle = new SortedDictionary<string, Line>(StringComparer.Ordinal);
    ...
}
```

**Po:**

```csharp
/// <summary>
/// Stara nazwa z konfiguracji report.properties (report.method=Calc2).
/// Usunąć dopiero, gdy żaden serwer nie ma jej w konfiguracji.
/// </summary>
[Obsolete("Użyj RevenueCsv - Calc2 zostaje tylko dla konfiguracji report.properties")]
public string Calc2(IReadOnlyList<Sale> sales, bool onlineOnly)
{
    return RevenueCsv(sales, onlineOnly);
}

public string RevenueCsv(IReadOnlyList<Sale> sales, bool onlineOnly)
{
```

**Uruchom:** test zielony, zadanie z konfiguracji działa. Test, który wciąż woła `Calc2` wprost, wyłącza ostrzeżenie kompilatora przez `#pragma warning disable CS0618` (odpowiednik `@SuppressWarnings("deprecation")`).
**Co powiedzieć:** konfiguracja leży na serwerach, poza naszym repozytorium, więc nie zmienimy jej w tym samym commicie. Stara nazwa zostaje jako przestarzały delegat, dopóki ktoś nie zmieni konfiguracji wszędzie. To jest strategia migracji ze slajdu.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s01 1 2`

### Krok 3: Rename właściwości rekordu po odcięciu kontraktu CSV

**Zmiany:**

1. Najpierw naiwnie: zmień nazwę właściwości `t` rekordu `Line` na `Title` (zmiana parametru rekordu zmienia też wygenerowaną z niego właściwość). Test pokaże nagłówek `Title;n;d` zamiast `t;n;d`: plik dla dystrybutora właśnie się zmienił. Cofnij zmianę.
2. Teraz poprawnie: usuń refleksyjne `Header()` i wprowadź jawną stałą `CsvHeader = "t;n;d"` używaną w `RevenueCsv`, a `Row` zamień na jawne składanie wiersza z kwotą formatowaną przez `ToString(CultureInfo.InvariantCulture)`; test zielony.
3. Dopiero potem zmień nazwy właściwości rekordu: `t`, `n`, `d` na `Title`, `Tickets`, `Revenue` (zmiana obejmie też użycia `previous.n` i `previous.d` w `RevenueCsv`).

**Przed:**

```csharp
public sealed record Line(string t, int n, decimal d);
...
private static string Header()
{
    return string.Join(";", typeof(Line).GetProperties().Select(property => property.Name));
}

private static string Row(Line line)
{
    var values = new List<string>();
    foreach (var property in typeof(Line).GetProperties())
    {
        values.Add(Convert.ToString(property.GetValue(line), CultureInfo.InvariantCulture) ?? "null");
    }
    return string.Join(";", values);
}
```

**Po:**

```csharp
/// <summary>Nagłówek uzgodniony z dystrybutorem - kontrakt zewnętrzny, NIE nazwy właściwości w C#.</summary>
internal const string CsvHeader = "t;n;d";

public sealed record Line(string Title, int Tickets, decimal Revenue);

private static string Row(Line line)
{
    return line.Title + ";" + line.Tickets + ";" + line.Revenue.ToString(CultureInfo.InvariantCulture);
}
```

**Uruchom:** test zielony, także `S01RenameLimitsTest.ReflectionTurnsCSharpNamesIntoTheCsvHeader`, który pokazuje, że refleksja na nowym rekordzie dałaby `Title;Tickets;Revenue`.
**Co powiedzieć:** nazwa w C# i nazwa w kontrakcie zewnętrznym to dwie różne rzeczy. Dopóki są sklejone refleksją, każdy Rename jest zmianą API. Przy okazji: jawny wiersz formatuje kwotę z `InvariantCulture`, tak jak robiła to refleksja (`Convert.ToString(..., CultureInfo.InvariantCulture)`), inaczej na serwerze z `pl-PL` w pliku pojawiłby się przecinek.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s01 2 3`

### Rozwiązanie i uzasadnienie

`Step3`: wszystkie nazwy mówią o roli (`RevenueCsv`, `onlineOnly`, `linesByTitle`, `Line.Revenue`), a dwa kontrakty zewnętrzne (nazwa metody w konfiguracji i nagłówek CSV) są zachowane jawnie: przez delegat i przez stałą. Oba testy równoważności (wywołanie z C# i zadanie z konfiguracji) są zielone na każdym etapie.

### Pułapki

- Poleganie na automatycznej zmianie wystąpień nazwy także w tekstach. Czasem pomaga, ale nie obejmuje plików poza projektem (konfiguracja na serwerze, `appsettings.*.json` w innym repozytorium) ani nazw składanych dynamicznie (`"Calc" + version`).
- Inne miejsca, w których nazwa jest kontraktem: JSON (`System.Text.Json`, Newtonsoft), kolumny i tabele EF Core bez jawnego mapowania, wiązanie konfiguracji (`IConfiguration.Bind`, `IOptions<T>` wiążą po nazwach właściwości), widoki Razor, nazwy w DI rejestrowane po nazwie, logi parsowane przez monitoring. `nameof(...)` jest bezpieczne, bo Rename je zmienia, ale wtedy zmienia też tekst, który ktoś może czytać.
- Usunięcie delegatu `Calc2` "bo nikt go nie woła". Wyszukiwanie użyć w kodzie go nie znajdzie, bo wołają go tylko refleksja i konfiguracja.

### Pytanie do sali

Jak w waszym systemie sprawdzić, czy nazwa klasy albo metody nie jest użyta w konfiguracji, bazie danych lub innym repozytorium?

## Scena s02. Extract Variable dla złożonego wyrażenia ceny

**Temat ze slajdów:** 4.2. Wyodrębnienie zmiennej (Extract Variable)
**Namespace:** `Training.Workshop.M4.S02ExtractVariable` · **Test:** `scripts/warsztat.sh --lang cs test m4/s02`
**Czas:** ~8 min

### W skrócie

**Co robimy:** Cena biletu w `TicketPrice` to jedno długie wyrażenie z pięcioma warunkami w środku, którego nie da się przeczytać bez liczenia w głowie. Rozbijamy je na zmienne z nazwami z cennika: najpierw kwoty bazowe, potem warunki, na końcu dopłaty.

**Zasada:** Extract Variable nazywa znaczenie fragmentu wyrażenia, a nie jego składnię. Może jednak zmienić moment ewaluacji, więc trzeba uważać na wyrażenia z efektem, odczytem czasu albo wyjątkiem. Krótkie spięcie `&&` jest zachowaniem - nie wolno wydzielić prawej strony przed osłoną `!= null`.

**Efekt:** Ostatnia linia czyta się jak paragon, a kolejność działań i miejsce zaokrąglenia są takie same jak w `Start`. Liczby nadal są literałami, co zostawiamy na następną scenę.

**Różnica względem Javy:** rząd to `int?` (odpowiednik `Integer`). W C# porównanie `r.Row >= 10` na `int?` jest "podniesione" (lifted operator) i dla `null` po prostu zwraca `false`, bez wyjątku. Dlatego kod sceny pisze osłonę jawnie, jak w Javie: `r.Row != null && r.Row.Value >= 10`. Pułapka w C# to wydzielenie `r.Row.Value >= 10` przed osłoną: `.Value` na `null` rzuca `InvalidOperationException` (w Javie `NullPointerException` z unboxingu). Warto powiedzieć na sali, że idiomatyczne `r.Row >= 10` jest w C# bezpieczne właśnie dzięki lifted operators.

### Co widzimy

Cała cena biletu to jedno wyrażenie z pięcioma wyborami zapisanymi operatorem `?:`, z których dwa są zagnieżdżone. Żeby odpowiedzieć na pytanie "skąd 32.00?", trzeba policzyć je w głowie. Uwaga na `Row`: to `int?`, a `null` oznacza wolną widownię.

```csharp
return Math.Round((r.Format == 3 ? 40.00m
            : r.Format == 2 ? 32.00m : 25.00m)
        * (100 - (r.Type == "S" ? 25
            : r.Type == "E" ? 30 : r.Type == "C" ? 40 : 0))
        / 100, 2, MidpointRounding.AwayFromZero)
    - (r.Start < new TimeOnly(12, 0)
        ? 5.00m : 0m)
    + (r.Row != null && r.Row.Value >= 10 ? 10.00m : 0m)
    + (r.Format == 2 && !r.OwnGlasses ? 3.00m : 0m);
```

### Krok 1: Extract Variable dla ceny bazowej i zniżki

**Zmiany:**

1. Wyrażenie, które wybiera cenę według formatu seansu, dostaje nazwę `basePrice` (Extract Variable, ⌥⌘V).
2. Wyrażenie, które wybiera procent zniżki według typu biletu, dostaje nazwę `discountPercent`. Dzięki temu zagnieżdżone warunki znikają ze środka mnożenia.
3. Mnożenie, dzielenie i zaokrąglenie ceny bazowej dostają wspólną nazwę `discountedPrice`. Zaokrąglenie zostaje w tym samym miejscu obliczeń co wcześniej.
4. `return` zaczyna się teraz od `discountedPrice`, a obniżka poranna, dopłata VIP i okulary zostają na razie bez zmian.

Jeśli Rider zaproponuje `var`, wybierz jawny typ. W tej scenie typy (`decimal`, `int`) pomagają czytać cennik.

**Przed (`TicketPrice.cs`, metoda `Price`):**

```csharp
public decimal Price(TicketRequest r)
{
    return Math.Round((r.Format == 3 ? 40.00m
                : r.Format == 2 ? 32.00m : 25.00m)
            * (100 - (r.Type == "S" ? 25
                : r.Type == "E" ? 30 : r.Type == "C" ? 40 : 0))
            / 100, 2, MidpointRounding.AwayFromZero)
        - (r.Start < new TimeOnly(12, 0)
            ? 5.00m : 0m)
        + (r.Row != null && r.Row.Value >= 10 ? 10.00m : 0m)
        + (r.Format == 2 && !r.OwnGlasses ? 3.00m : 0m);
}
```

**Po (`TicketPrice.cs`, metoda `Price`):**

```csharp
public decimal Price(TicketRequest r)
{
    decimal basePrice = r.Format == 3 ? 40.00m
        : r.Format == 2 ? 32.00m : 25.00m;
    int discountPercent = r.Type == "S" ? 25
        : r.Type == "E" ? 30 : r.Type == "C" ? 40 : 0;
    decimal discountedPrice = Math.Round(basePrice * (100 - discountPercent) / 100,
        2, MidpointRounding.AwayFromZero);
    return discountedPrice
        - (r.Start < new TimeOnly(12, 0)
            ? 5.00m : 0m)
        + (r.Row != null && r.Row.Value >= 10 ? 10.00m : 0m)
        + (r.Format == 2 && !r.OwnGlasses ? 3.00m : 0m);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m4/s02` - 25 testów zielonych.
**Co powiedzieć:** zmienna nazywa pojęcie z cennika, a nie fragment składni. Wyrażenia są czyste, więc przesunięcie ich ewaluacji wcześniej niczego nie zmienia.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s02 0 1`

### Krok 2: Extract Variable dla warunków

**Zmiany:**

1. Warunek "seans zaczyna się przed południem" dostaje nazwę `morning` (Extract Variable, ⌥⌘V).
2. Warunek miejsca VIP dostaje nazwę `vipSeat`. Zaznaczamy **całe** wyrażenie razem z osłoną przed `null`, czyli `r.Row != null && r.Row.Value >= 10`.
3. Warunek "film 3D i brak własnych okularów" dostaje nazwę `needsGlasses`.
4. W `return` zostają same nazwy warunków i kwoty, więc widać, za co jest każda dopłata.

**Przed (`TicketPrice.cs`, metoda `Price`):**

```csharp
public decimal Price(TicketRequest r)
{
    decimal basePrice = r.Format == 3 ? 40.00m
        : r.Format == 2 ? 32.00m : 25.00m;
    int discountPercent = r.Type == "S" ? 25
        : r.Type == "E" ? 30 : r.Type == "C" ? 40 : 0;
    decimal discountedPrice = Math.Round(basePrice * (100 - discountPercent) / 100,
        2, MidpointRounding.AwayFromZero);
    return discountedPrice
        - (r.Start < new TimeOnly(12, 0)
            ? 5.00m : 0m)
        + (r.Row != null && r.Row.Value >= 10 ? 10.00m : 0m)
        + (r.Format == 2 && !r.OwnGlasses ? 3.00m : 0m);
}
```

**Po (`TicketPrice.cs`, metoda `Price`):**

```csharp
public decimal Price(TicketRequest r)
{
    decimal basePrice = r.Format == 3 ? 40.00m
        : r.Format == 2 ? 32.00m : 25.00m;
    int discountPercent = r.Type == "S" ? 25
        : r.Type == "E" ? 30 : r.Type == "C" ? 40 : 0;
    decimal discountedPrice = Math.Round(basePrice * (100 - discountPercent) / 100,
        2, MidpointRounding.AwayFromZero);
    bool morning = r.Start < new TimeOnly(12, 0);
    bool vipSeat = r.Row != null && r.Row.Value >= 10;
    bool needsGlasses = r.Format == 2 && !r.OwnGlasses;
    return discountedPrice
        - (morning ? 5.00m : 0m)
        + (vipSeat ? 10.00m : 0m)
        + (needsGlasses ? 3.00m : 0m);
}
```

**Uruchom:** test zielony, także przypadki "wolna widownia (Row = null)".
**Co powiedzieć:** gdybyśmy wydzielili samo `r.Row.Value >= 10`, zmienna policzyłaby się **przed** osłoną `!= null` i przy wolnej widowni poleciałby `InvalidOperationException` z `Nullable<int>.Value`. Krótkie spięcie jest zachowaniem. Pokazuje to test `ExtractingTheComparisonWithoutTheNullGuardThrows`.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s02 1 2`

### Krok 3: Extract Variable dla kwot

**Zmiany:**

1. Każde wyrażenie w postaci "warunek, kwota albo zero" dostaje nazwę (Extract Variable, ⌥⌘V): `morningReduction` to obniżka poranna, `vipSurcharge` to dopłata VIP, a `glassesFee` to opłata za okulary.
2. `return` składa cenę z czterech nazwanych kwot w tej samej kolejności co wcześniej.

**Przed (`TicketPrice.cs`, metoda `Price`):**

```csharp
public decimal Price(TicketRequest r)
{
    decimal basePrice = r.Format == 3 ? 40.00m
        : r.Format == 2 ? 32.00m : 25.00m;
    int discountPercent = r.Type == "S" ? 25
        : r.Type == "E" ? 30 : r.Type == "C" ? 40 : 0;
    decimal discountedPrice = Math.Round(basePrice * (100 - discountPercent) / 100,
        2, MidpointRounding.AwayFromZero);
    bool morning = r.Start < new TimeOnly(12, 0);
    bool vipSeat = r.Row != null && r.Row.Value >= 10;
    bool needsGlasses = r.Format == 2 && !r.OwnGlasses;
    return discountedPrice
        - (morning ? 5.00m : 0m)
        + (vipSeat ? 10.00m : 0m)
        + (needsGlasses ? 3.00m : 0m);
}
```

**Po (`TicketPrice.cs`, metoda `Price`):**

```csharp
public decimal Price(TicketRequest r)
{
    decimal basePrice = r.Format == 3 ? 40.00m
        : r.Format == 2 ? 32.00m : 25.00m;
    int discountPercent = r.Type == "S" ? 25
        : r.Type == "E" ? 30 : r.Type == "C" ? 40 : 0;
    decimal discountedPrice = Math.Round(basePrice * (100 - discountPercent) / 100,
        2, MidpointRounding.AwayFromZero);
    bool morning = r.Start < new TimeOnly(12, 0);
    bool vipSeat = r.Row != null && r.Row.Value >= 10;
    bool needsGlasses = r.Format == 2 && !r.OwnGlasses;
    decimal morningReduction = morning ? 5.00m : 0m;
    decimal vipSurcharge = vipSeat ? 10.00m : 0m;
    decimal glassesFee = needsGlasses ? 3.00m : 0m;
    return discountedPrice - morningReduction + vipSurcharge + glassesFee;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** ostatnia linia czyta się jak paragon. Następny naturalny krok to Replace Magic Numbers (scena s03) albo Extract Method dla `basePrice` (scena s04).
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s02 2 3`

### Rozwiązanie i uzasadnienie

`Step3/TicketPrice`: każda część ceny ma nazwę, kolejność operacji arytmetycznych i miejsce zaokrąglenia są takie same jak w `Start`. Test obejmuje obie strony progów (11:59 i 12:00, rząd 9 i 10) oraz `Row = null`.

### Pułapki

- Wydzielenie jednej strony `&&` / `||` przed osłoną (`null`, `is`, `Count > 0`, `.Value` na `Nullable`).
- Scalenie dwóch identycznych wyrażeń w jedną zmienną, gdy wyrażenie ma efekt uboczny albo czyta czas. Wtedy zmienia się **liczba** ewaluacji (patrz s05).
- Nazwa opisująca składnię (`ternary1`, `tmp`) zamiast znaczenia.

### Pytanie do sali

Kiedy jedna zmienna `now = _clock.GetUtcNow()` zamiast dwóch odczytów zegara jest poprawką, a kiedy zmianą kontraktu?

## Scena s03. Stałe z nazwą zamiast magicznych liczb

**Temat ze slajdów:** 4.2. Wyodrębnienie stałej (Extract Constant); 4.10. Nazwane stałe zamiast magicznych liczb (Replace Magic Numbers with Named Constants)
**Namespace:** `Training.Workshop.M4.S03MagicNumbers` · **Test:** `scripts/warsztat.sh --lang cs test m4/s03`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `OrderPricer.Summary` jest pełen liczb bez nazw, a cztery dziesiątki oznaczają cztery różne decyzje biznesowe. Zamieniamy każdą liczbę z cennika na prywatną stałą z nazwą roli, osobno dla każdej reguły.

**Zasada:** Replace Magic Numbers usuwa ukrytą decyzję, a Extract Constant to mechanika tej zmiany. Nazwa opisuje rolę (`GroupMinTickets`), nie wartość (`Ten`), a dwa identyczne literały nie zawsze są tą samą wiedzą. Stała nie jest miejscem na konfigurację zmienianą bez wdrożenia, a `readonly` blokuje tylko przypisanie, nie zawartość.

**Efekt:** Każda kwota, stawka i próg w metodzie ma nazwę, a zmiana progu grupy nie przesunie już rzędu VIP. Piętnaście stałych pokazuje przy okazji, że cennik to osobna odpowiedzialność, którą jeszcze trzeba będzie przenieść.

**Różnica względem Javy:** `private static final BigDecimal` to w C# `private const decimal` - `decimal` może być stałą czasu kompilacji. Stałe mają nazwy w PascalCase (`BasePrice2D`, `VipFromRow`), a nie `UPPER_SNAKE_CASE`. `BigDecimal.TEN` to po prostu `10m`, a `divide(..., RoundingMode.DOWN)` to `decimal.Truncate`. Odpowiednikiem `final` na polu z listą jest `readonly`, a niemodyfikowalnej listy - `Array.AsReadOnly(...)`.

### Co widzimy

`OrderPricer.Summary` liczy bilety, opłatę online i punkty lojalnościowe. Liczby: 25.00, 32.00, 40.00, 0.25, 0.30, 0.40, 5.00, 12, 10, 10.00, 10, 0.90, 2.00, 0.00 i 10 w dzieleniu przez punkty. Cztery "dziesiątki" oznaczają cztery różne decyzje biznesowe.

```csharp
if (t.Row >= 10)                                       // od którego rzędu VIP
{
    p = p + 10.00m;                                    // dopłata VIP
}
...
if (o.Tickets.Count >= 10)                             // próg grupy
{
    tickets = tickets * 0.90m;
}
int points = (int)decimal.Truncate(tickets / 10);      // zł za punkt
```

### Krok 1: Extract Constant dla kwot z cennika

**Zmiany:**

1. Trzy ceny bazowe zapisane w wyborze według formatu zamieniamy na stałe `BasePrice2D`, `BasePrice3D` i `BasePriceImax` (Extract Constant, w Riderze Refactor This ⌃T > Introduce Field z zaznaczoną opcją stałej `const`).
2. Tak samo dostają nazwy obniżka poranna (`MorningReduction`), dopłata VIP (`VipSurcharge`), opłata online za bilet (`OnlineFeePerTicket`) i brak opłaty w kasie (`NoFee`).
3. Wszystkie stałe są prywatne, bo używa ich tylko `OrderPricer`. Progi i stawki zniżek zostają na razie liczbami.

**Przed (`OrderPricer.cs`, metoda `Summary`):**

```csharp
public string Summary(Order o)
{
    decimal tickets = 0m;
    foreach (var t in o.Tickets)
    {
        decimal p = o.Format == 3 ? 40.00m
            : o.Format == 2 ? 32.00m : 25.00m;
        if (t.Type == "S")
        {
            p = p * (1 - 0.25m);
        }
        else if (t.Type == "E")
        {
            p = p * (1 - 0.30m);
        }
        else if (t.Type == "C")
        {
            p = p * (1 - 0.40m);
        }
        if (o.Start.Hour < 12)
        {
            p = p - 5.00m;
        }
        if (t.Row >= 10)
        {
            p = p + 10.00m;
        }
        tickets = tickets + p;
    }
    if (o.Tickets.Count >= 10)
    {
        tickets = tickets * 0.90m;
    }
    tickets = Math.Round(tickets, 2, MidpointRounding.AwayFromZero);
    decimal fee = o.Online
        ? 2.00m * o.Tickets.Count
        : 0.00m;
    int points = (int)decimal.Truncate(tickets / 10);
    return string.Create(CultureInfo.InvariantCulture,
        $"Bilety: {tickets}, oplata: {fee}, razem: {tickets + fee}, punkty: {points}");
}
```

**Po (`OrderPricer.cs`, nowe stałe):**

```csharp
private const decimal BasePrice2D = 25.00m;
private const decimal BasePrice3D = 32.00m;
private const decimal BasePriceImax = 40.00m;
private const decimal MorningReduction = 5.00m;
private const decimal VipSurcharge = 10.00m;
private const decimal OnlineFeePerTicket = 2.00m;
private const decimal NoFee = 0.00m;
```

**Po (`OrderPricer.cs`, metoda `Summary`):**

```csharp
public string Summary(Order o)
{
    decimal tickets = 0m;
    foreach (var t in o.Tickets)
    {
        decimal p = o.Format == 3 ? BasePriceImax
            : o.Format == 2 ? BasePrice3D : BasePrice2D;
        if (t.Type == "S")
        {
            p = p * (1 - 0.25m);
        }
        else if (t.Type == "E")
        {
            p = p * (1 - 0.30m);
        }
        else if (t.Type == "C")
        {
            p = p * (1 - 0.40m);
        }
        if (o.Start.Hour < 12)
        {
            p = p - MorningReduction;
        }
        if (t.Row >= 10)
        {
            p = p + VipSurcharge;
        }
        tickets = tickets + p;
    }
    if (o.Tickets.Count >= 10)
    {
        tickets = tickets * 0.90m;
    }
    tickets = Math.Round(tickets, 2, MidpointRounding.AwayFromZero);
    decimal fee = o.Online
        ? OnlineFeePerTicket * o.Tickets.Count
        : NoFee;
    int points = (int)decimal.Truncate(tickets / 10);
    return string.Create(CultureInfo.InvariantCulture,
        $"Bilety: {tickets}, oplata: {fee}, razem: {tickets + fee}, punkty: {points}");
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m4/s03` - 17 testów zielonych.
**Co powiedzieć:** `decimal` jest typem wartościowym i może być `const`, więc to prawdziwa stała czasu kompilacji. Stała jest prywatna, bo ma jednego właściciela.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s03 0 1`

### Krok 2: Replace Magic Numbers - progi reguł

**Zmiany:**

1. Liczba 10 w warunku miejsca VIP dostaje nazwę `VipFromRow` (Extract Constant, w Riderze Refactor This ⌃T > Introduce Field z zaznaczoną opcją stałej `const`). Rider zapyta o zastąpienie wszystkich wystąpień liczby 10. Odmów, bo każda z nich oznacza inną regułę.
2. Próg zniżki grupowej dostaje własną stałą `GroupMinTickets`, a mnożnik 0.90 stałą `GroupPriceFactor`.
3. Dzielnik przy punktach lojalnościowych (`10`) dostaje nazwę `AmountPerLoyaltyPoint`, czyli kwota, za którą klient dostaje jeden punkt.
4. Godzina 12 dostaje nazwę `MorningEndsAtHour`.

**Przed (`OrderPricer.cs`, metoda `Summary`):**

```csharp
public string Summary(Order o)
{
    decimal tickets = 0m;
    foreach (var t in o.Tickets)
    {
        decimal p = o.Format == 3 ? BasePriceImax
            : o.Format == 2 ? BasePrice3D : BasePrice2D;
        if (t.Type == "S")
        {
            p = p * (1 - 0.25m);
        }
        else if (t.Type == "E")
        {
            p = p * (1 - 0.30m);
        }
        else if (t.Type == "C")
        {
            p = p * (1 - 0.40m);
        }
        if (o.Start.Hour < 12)
        {
            p = p - MorningReduction;
        }
        if (t.Row >= 10)
        {
            p = p + VipSurcharge;
        }
        tickets = tickets + p;
    }
    if (o.Tickets.Count >= 10)
    {
        tickets = tickets * 0.90m;
    }
    tickets = Math.Round(tickets, 2, MidpointRounding.AwayFromZero);
    decimal fee = o.Online
        ? OnlineFeePerTicket * o.Tickets.Count
        : NoFee;
    int points = (int)decimal.Truncate(tickets / 10);
    return string.Create(CultureInfo.InvariantCulture,
        $"Bilety: {tickets}, oplata: {fee}, razem: {tickets + fee}, punkty: {points}");
}
```

**Po (`OrderPricer.cs`, nowe stałe):**

```csharp
private const int MorningEndsAtHour = 12;
private const int VipFromRow = 10;
private const int GroupMinTickets = 10;
private const decimal GroupPriceFactor = 0.90m;
private const decimal AmountPerLoyaltyPoint = 10m;
```

**Po (`OrderPricer.cs`, metoda `Summary`):**

```csharp
public string Summary(Order o)
{
    decimal tickets = 0m;
    foreach (var t in o.Tickets)
    {
        decimal p = o.Format == 3 ? BasePriceImax
            : o.Format == 2 ? BasePrice3D : BasePrice2D;
        if (t.Type == "S")
        {
            p = p * (1 - 0.25m);
        }
        else if (t.Type == "E")
        {
            p = p * (1 - 0.30m);
        }
        else if (t.Type == "C")
        {
            p = p * (1 - 0.40m);
        }
        if (o.Start.Hour < MorningEndsAtHour)
        {
            p = p - MorningReduction;
        }
        if (t.Row >= VipFromRow)
        {
            p = p + VipSurcharge;
        }
        tickets = tickets + p;
    }
    if (o.Tickets.Count >= GroupMinTickets)
    {
        tickets = tickets * GroupPriceFactor;
    }
    tickets = Math.Round(tickets, 2, MidpointRounding.AwayFromZero);
    decimal fee = o.Online
        ? OnlineFeePerTicket * o.Tickets.Count
        : NoFee;
    int points = (int)decimal.Truncate(tickets / AmountPerLoyaltyPoint);
    return string.Create(CultureInfo.InvariantCulture,
        $"Bilety: {tickets}, oplata: {fee}, razem: {tickets + fee}, punkty: {points}");
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** jeśli dyrekcja zmieni próg grupy na 8, rząd VIP nie może się przesunąć razem z nim. Nazwa opisuje rolę (`GroupMinTickets`), a nie wartość (`Ten`). Extract Constant to mechanika, a Replace Magic Number to powód.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s03 1 2`

### Krok 3: Extract Constant dla stawek zniżek

**Zmiany:**

1. Stawka zniżki studenckiej 0.25 dostaje nazwę `StudentDiscount` (Extract Constant, w Riderze Refactor This ⌃T > Introduce Field z zaznaczoną opcją stałej `const`).
2. Tak samo powstają `SeniorDiscount` (0.30) i `ChildDiscount` (0.40).
3. Obliczenie się nie zmienia: nadal mnożymy cenę przez "jeden minus zniżka".

**Przed (`OrderPricer.cs`, fragment metody `Summary`):**

```csharp
if (t.Type == "S")
{
    p = p * (1 - 0.25m);
}
else if (t.Type == "E")
{
    p = p * (1 - 0.30m);
}
else if (t.Type == "C")
{
    p = p * (1 - 0.40m);
}
```

**Po (`OrderPricer.cs`, nowe stałe):**

```csharp
private const decimal StudentDiscount = 0.25m;
private const decimal SeniorDiscount = 0.30m;
private const decimal ChildDiscount = 0.40m;
```

**Po (`OrderPricer.cs`, ten sam fragment metody `Summary`):**

```csharp
if (t.Type == "S")
{
    p = p * (1 - StudentDiscount);
}
else if (t.Type == "E")
{
    p = p * (1 - SeniorDiscount);
}
else if (t.Type == "C")
{
    p = p * (1 - ChildDiscount);
}
```

(reszta metody `Summary` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** każda kwota, stawka i próg w metodzie ma już nazwę. Zostały tylko liczby 2 i 3 oznaczające format seansu. To kody typu, a nie pozycje cennika, i zajmuje się nimi osobna refaktoryzacja (Replace Type Code with Class, moduł 6). Następny ruch (już nie w tej scenie) to przeniesienie cennika do własnej klasy, bo stałe pokazują, że to osobna odpowiedzialność.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s03 2 3`

### Rozwiązanie i uzasadnienie

`Step3/OrderPricer`: piętnaście prywatnych stałych, każda z nazwą roli. Trzy progi o wartości 10 mają trzy różne nazwy, bo zmieniają się z różnych powodów. Test obejmuje 9 i 10 biletów, 12:00 i rano, kasę i online.

### Pułapki

- `readonly` blokuje tylko przypisanie. `readonly List<string>` z `["S", "E", "C"]` każdy może zmodyfikować. Test `ReadonlyDoesNotMakeACollectionConstant` pokazuje to na liście typów zniżkowych, a `Array.AsReadOnly(...)` rzuca `NotSupportedException`.
- `public const` to stała czasu kompilacji. Kompilator wkleja wartość do assembly klienta, więc po zmianie `VipFromRow` klient bez rekompilacji widzi starą wartość. `public static readonly` nie jest wklejany - dlatego stałe widoczne poza assembly, które mogą się zmienić, lepiej robić jako `static readonly`.
- Stała dla czegoś, co jest konfiguracją (ceny zmieniane bez wdrożenia). Wtedy miejsce jest w konfiguracji (`IOptions<T>`) albo w bazie, a nie w kodzie.
- Jedna stała `Ten` dla czterech reguł.

### Pytanie do sali

Które z tych stałych w prawdziwym kinie powinny być konfiguracją, a nie kodem? Po czym to poznać?

## Scena s04. Extract Method - przepływ danych i wiele wyjść

**Temat ze slajdów:** 4.1. Wyodrębnienie metody (Extract Method)
**Namespace:** `Training.Workshop.M4.S04ExtractMethod` · **Test:** `scripts/warsztat.sh --lang cs test m4/s04` (`S04EquivalenceTest`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** `TicketSummary.Describe` liczy cenę, sumę i liczbę miejsc VIP, a potem składa dokument, i to wszystko w jednej metodzie z komentarzami zamiast nazw. Wydzielamy bloki do metod, a pętlę z dwoma wyjściami najpierw rozdzielamy przez Split Loop.

**Zasada:** Extract Method przenosi spójny fragment do metody, gdy nazwa wyrazi intencję lepiej niż szczegóły, a sama długość nie jest powodem. Kluczowa jest analiza przepływu danych: co wchodzi jako parametr, co wychodzi jako wynik. Gdy fragment ma kilka wyjść, dzielimy go albo tworzymy obiekt wyniku, a nie zwracamy tablicy, parametrów `out` czy mutowalnego holdera.

**Efekt:** Metoda publiczna czyta się jak spis treści, a obliczenia są oddzielone od renderowania, bez zmiany sygnatury ani formatu. Kosztem są dwa przejścia po liście rzędów, pomijalne wobec czytelności.

**Różnica względem Javy:** `base` to w C# słowo kluczowe, więc zmienna ceny bazowej nazywa się `@base`. Suma startuje od `0.00m` (a nie od `0m`), żeby puste zamówienie drukowało `0.00` tak jak `BigDecimal.setScale(2)` w Javie - `decimal` pamięta skalę literału. Automatyczna ekstrakcja metody w C# nie odmawia pracy na fragmencie z dwoma wyjściami: proponuje parametr `out` (albo krotkę), co omawiamy w kroku 2.

### Co widzimy

`TicketSummary.Describe` liczy cenę bazową, sumę i liczbę miejsc VIP, a na końcu składa dokument. Komentarze `// cena bazowa formatu`, `// suma i liczba miejsc VIP`, `// dokument` to naturalne granice metod. Pętla ma jednak **dwa wyjścia**: `subtotal` i `vipSeats`.

```csharp
decimal subtotal = 0.00m;
int vipSeats = 0;
foreach (var row in order.Rows)
{
    decimal price = @base;
    if (row >= 10)
    {
        price = price + 10.00m;
        vipSeats++;
    }
    subtotal = subtotal + price;
}
subtotal = Math.Round(subtotal, 2, MidpointRounding.AwayFromZero);
```

### Krok 1: Extract Method dla bloku z jednym wyjściem

**Zmiany:**

1. Blok pod komentarzem `// cena bazowa formatu` (od deklaracji `decimal @base;` do końca `if` z porankiem) wydziel do metody `BasePrice(order)` (wyodrębnienie metody): jedno wejście (`order`), jedno wyjście (`@base` jako wartość zwracana).
2. W `Describe` zostaje `decimal @base = BasePrice(order);`; zbędny komentarz usuń.

**Przed:**

```csharp
// cena bazowa formatu
decimal @base;
if (order.Format == "IMAX")
{
    @base = 40.00m;
}
else if (order.Format == "3D")
{
    @base = 32.00m;
}
else
{
    @base = 25.00m;
}
if (order.Start.Hour < 12)
{
    @base = @base - 5.00m;
}
```

**Po:**

```csharp
decimal @base = BasePrice(order);
...
private decimal BasePrice(Order order)
{
    decimal @base;
    if (order.Format == "IMAX")
    {
        @base = 40.00m;
    }
    else if (order.Format == "3D")
    {
        @base = 32.00m;
    }
    else
    {
        @base = 25.00m;
    }
    if (order.Start.Hour < 12)
    {
        @base = @base - 5.00m;
    }
    return @base;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m4/s04` - 16 testów zielonych.
**Co powiedzieć:** blok z jednym wyjściem to najprostszy przypadek, IDE robi to bezpiecznie. Komentarz stał się nazwą metody.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s04 0 1`

### Krok 2: Split Loop, potem dwa razy Extract Method

**Zmiany:**

1. Spróbuj wydzielić całą pętlę (razem z `Math.Round`) w jedną metodę: fragment ma dwie wartości wyjściowe (`subtotal` i `vipSeats`), więc automat zaproponuje jedną jako wynik, a drugą jako parametr `out` albo krotkę. To jest moment dydaktyczny - nie korzystamy z tej propozycji.
2. Zamiast tego skopiuj pętlę (Split Loop): z pierwszej kopii usuń `vipSeats`, z drugiej `subtotal` i `price`. Uruchom test.
3. Każdą pętlę wydziel do metody (wyodrębnienie metody): `Subtotal(order, @base)` z `Math.Round` na końcu oraz `VipSeats(order)`.

**Przed:**

```csharp
decimal subtotal = 0.00m;
int vipSeats = 0;
foreach (var row in order.Rows)
{
    decimal price = @base;
    if (row >= 10)
    {
        price = price + 10.00m;
        vipSeats++;
    }
    subtotal = subtotal + price;
}
subtotal = Math.Round(subtotal, 2, MidpointRounding.AwayFromZero);
```

**Po:**

```csharp
decimal @base = BasePrice(order);
decimal subtotal = Subtotal(order, @base);
int vipSeats = VipSeats(order);
...
private decimal Subtotal(Order order, decimal @base)
{
    decimal subtotal = 0.00m;
    foreach (var row in order.Rows)
    {
        decimal price = @base;
        if (row >= 10)
        {
            price = price + 10.00m;
        }
        subtotal = subtotal + price;
    }
    return Math.Round(subtotal, 2, MidpointRounding.AwayFromZero);
}

private int VipSeats(Order order)
{
    int vipSeats = 0;
    foreach (var row in order.Rows)
    {
        if (row >= 10)
        {
            vipSeats++;
        }
    }
    return vipSeats;
}
```

**Uruchom:** test po Split Loop i po każdej ekstrakcji.
**Co powiedzieć:** zamiast zwracać parę (record z dwoma polami, krotkę albo `out`) rozdzielamy odpowiedzialności. Dwa przejścia po liście to koszt pomijalny wobec czytelności. Jeśli wydajność miałaby znaczenie, mierzymy (np. BenchmarkDotNet), a nie zgadujemy.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s04 1 2`

### Krok 3: Extract Method dla renderowania

**Zmiany:**

1. Blok pod komentarzem `// dokument` wydziel do metody `Render(order, subtotal, vipSeats)` (wyodrębnienie metody).
2. Wstaw zmienną `@base` w miejsce jej jedynego użycia (włączenie zmiennej): `Subtotal(order, BasePrice(order))`.

**Przed:**

```csharp
decimal @base = BasePrice(order);
decimal subtotal = Subtotal(order, @base);
int vipSeats = VipSeats(order);

// dokument
var text = new StringBuilder();
text.Append("BILETY: ").Append(order.Title).Append('\n');
...
return text.ToString();
```

**Po:**

```csharp
public string Describe(Order order)
{
    decimal subtotal = Subtotal(order, BasePrice(order));
    int vipSeats = VipSeats(order);
    return Render(order, subtotal, vipSeats);
}
...
private string Render(Order order, decimal subtotal, int vipSeats)
{
    var text = new StringBuilder();
    text.Append("BILETY: ").Append(order.Title).Append('\n');
    text.Append("Format: ").Append(order.Format)
        .Append(", start ").Append(order.Start.ToString("HH:mm", CultureInfo.InvariantCulture)).Append('\n');
    text.Append("Miejsc: ").Append(order.Rows.Count);
    if (vipSeats > 0)
    {
        text.Append(" (w tym VIP: ").Append(vipSeats).Append(')');
    }
    text.Append('\n');
    text.Append("Razem: ").Append(subtotal.ToString(CultureInfo.InvariantCulture)).Append('\n');
    return text.ToString();
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** metoda publiczna czyta się jak spis treści. Obliczenia są oddzielone od prezentacji, więc przygotowaliśmy grunt pod Extract Class.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s04 2 3`

### Rozwiązanie i uzasadnienie

`Step3/TicketSummary`: cztery prywatne metody, każda z jednym wyjściem. Nie zmieniliśmy sygnatury publicznej ani formatu dokumentu, co potwierdza test równoważności na czterech przypadkach (w tym zamówienie puste i same miejsca VIP).

### Pułapki

- Ekstrakcja bloku, który modyfikuje zmienną lokalną używaną dalej, bez zwrócenia jej wartości. IDE tego pilnuje, ręczne kopiowanie nie.
- Zwracanie tablicy `object[]`, mutowalnego "holdera" albo dorzucanie parametrów `out`/`ref` tylko po to, żeby wyciągnąć dwa wyniki. Automatyczna ekstrakcja zaproponuje `out` sama z siebie - to nie znaczy, że to dobry projekt.
- Nazwa metody opisująca "jak" (`LoopRows`) zamiast "co" (`VipSeats`).

### Pytanie do sali

Kiedy zamiast Split Loop lepiej zwrócić record (albo nazwaną krotkę) z dwoma polami?

## Scena s05. Inline Variable - liczba i moment ewaluacji

**Temat ze slajdów:** 4.3. Wklejenie zmiennej (Inline Variable)
**Namespace:** `Training.Workshop.M4.S05InlineVariable` · **Test:** `scripts/warsztat.sh --lang cs test m4/s05`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `TicketIssuer.Issue` ma sześć zmiennych lokalnych, które wyglądają na zbędne, ale trzy z nich chronią pojedynczy efekt uboczny, pojedynczy odczyt zegara i wybór przeciążenia. Wklejamy tylko bezpieczne zmienne, a przy `price` najpierw usuwamy niejednoznaczność nazwą przeciążenia.

**Zasada:** Inline Variable usuwa zmienną, której nazwa nic nie wnosi, ale zmienia liczbę i moment ewaluacji inicjalizatora. Wyrażenie z efektem ubocznym albo odczytem czasu po wklejeniu wykona się tyle razy, ile jest użyć. Jawny typ zmiennej jest też typem docelowym, który wybiera przeciążenie - to nie jest ozdoba.

**Efekt:** Znikają `label`, `holdUntil` i `price`, a `number`, `issuedAt` i `code` zostają celowo i warto je opisać. Wynik jest identyczny, co potwierdza test z tykającym zegarem.

**Różnica względem Javy:** zegar to `TimeProvider`, odczyt to `_clock.GetUtcNow()` (zamiast `clock.instant()`), a chwila to `DateTimeOffset`. Tykający zegar w teście to ręczna podklasa `TimeProvider` z nadpisanym `GetUtcNow()` (`TickingClock`). Można by użyć `FakeTimeProvider.AutoAdvanceAmount`, ale jawny fake lepiej pokazuje, o co chodzi. Pułapka przeciążeń `Money(double)` / `Money(int)` działa w C# identycznie jak w Javie: argument `int` wybiera przeciążenie `int`.

### Co widzimy

`TicketIssuer.Issue` ma sześć zmiennych lokalnych. Wyglądają na zbędne, ale trzy z nich trzymają wynik, którego **nie wolno** obliczyć ponownie:

```csharp
int number = NextNumber();                      // efekt uboczny: każde wywołanie zużywa numer
DateTimeOffset issuedAt = _clock.GetUtcNow();   // odczyt czasu: każde wywołanie to inna chwila
string code = screeningCode + "-" + number;
double price = BasePrice(format);               // int -> double: typ zmiennej wybiera przeciążenie Money
string label = "Bilet " + code + ", cena " + Money(price)
    + ", oplata " + Money(OnlineFeeGrosze);
DateTimeOffset holdUntil = issuedAt + Hold;
return new Ticket(code, label, issuedAt, holdUntil);
```

`Money(double zloty)` i `Money(int grosze)` to dwa przeciążenia o tej samej nazwie i różnych jednostkach.

**Pokaz pułapki (przed krokiem 1):** wklej po kolei wszystkie zmienne lokalne (Inline Variable, ⌥⌘N). Samo wklejenie `number` jeszcze nie szkodzi, bo używa jej tylko `code`. Numer zużywa się dwa razy dopiero wtedy, gdy wkleisz także `code`, które jest użyte w dwóch miejscach. Kod się kompiluje, IDE nie protestuje, bo nie wie, że `NextNumber()` ma efekt uboczny, a `GetUtcNow()` zależy od czasu. Test równoważności jest czerwony: etykieta ma numer 2, a kod numer 1, rezerwacja trzyma o sekundę za długo (fake zegar tyka przy każdym odczycie), a cena 40 zł to "0.40". Cofnij (⌘Z). Te same trzy objawy dokumentuje stale `S05InlineTrapTest`.

### Krok 1: Inline Variable dla czystego wyrażenia użytego raz

**Zmiany:**

1. Wyrażenie ze zmiennej `label` przenosimy wprost do wywołania konstruktora `Ticket` (Inline Variable, ⌥⌘N).
2. Deklaracja zmiennej `label` znika. Pozostałe pięć zmiennych zostaje bez zmian.

**Przed (`TicketIssuer.cs`, metoda `Issue`):**

```csharp
public Ticket Issue(string screeningCode, int format)
{
    int number = NextNumber();
    DateTimeOffset issuedAt = _clock.GetUtcNow();
    string code = screeningCode + "-" + number;
    double price = BasePrice(format);
    string label = "Bilet " + code + ", cena " + Money(price)
        + ", oplata " + Money(OnlineFeeGrosze);
    DateTimeOffset holdUntil = issuedAt + Hold;
    return new Ticket(code, label, issuedAt, holdUntil);
}
```

**Po (`TicketIssuer.cs`, metoda `Issue`):**

```csharp
public Ticket Issue(string screeningCode, int format)
{
    int number = NextNumber();
    DateTimeOffset issuedAt = _clock.GetUtcNow();
    string code = screeningCode + "-" + number;
    double price = BasePrice(format);
    DateTimeOffset holdUntil = issuedAt + Hold;
    return new Ticket(code,
        "Bilet " + code + ", cena " + Money(price)
            + ", oplata " + Money(OnlineFeeGrosze),
        issuedAt, holdUntil);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m4/s05` - 11 testów zielonych.
**Co powiedzieć:** wyrażenie jest czyste i użyte raz, a nazwa parametru rekordu (`Label`) mówi to samo co zmienna. To podręcznikowy bezpieczny inline.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s05 0 1`

### Krok 2: Inline Variable, który czyta zmienną, a nie zegar

**Zmiany:**

1. Wyrażenie `issuedAt + Hold` przenosimy ze zmiennej `holdUntil` do wywołania konstruktora `Ticket` (Inline Variable, ⌥⌘N).
2. Zmienna `issuedAt` zostaje. Jest teraz użyta dwa razy, ale zegar nadal odczytujemy tylko raz.

**Przed (`TicketIssuer.cs`, metoda `Issue`):**

```csharp
public Ticket Issue(string screeningCode, int format)
{
    int number = NextNumber();
    DateTimeOffset issuedAt = _clock.GetUtcNow();
    string code = screeningCode + "-" + number;
    double price = BasePrice(format);
    DateTimeOffset holdUntil = issuedAt + Hold;
    return new Ticket(code,
        "Bilet " + code + ", cena " + Money(price)
            + ", oplata " + Money(OnlineFeeGrosze),
        issuedAt, holdUntil);
}
```

**Po (`TicketIssuer.cs`, metoda `Issue`):**

```csharp
public Ticket Issue(string screeningCode, int format)
{
    int number = NextNumber();
    DateTimeOffset issuedAt = _clock.GetUtcNow();
    string code = screeningCode + "-" + number;
    double price = BasePrice(format);
    return new Ticket(code,
        "Bilet " + code + ", cena " + Money(price)
            + ", oplata " + Money(OnlineFeeGrosze),
        issuedAt, issuedAt + Hold);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** ten inline jest bezpieczny, bo inicjalizator czyta **zmienną** `issuedAt`, która zamroziła jeden odczyt zegara. Gdybyśmy wcześniej zrobili inline `issuedAt`, ten sam ruch dałby dwa różne odczyty czasu.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s05 1 2`

### Krok 3: najpierw Rename przeciążenia, potem Inline `price`

**Zmiany:**

1. Przeciążenie `Money(int grosze)` dostaje własną nazwę `MoneyFromGrosze` (Rename, ⇧F6). Wywołanie dla opłaty online zmienia się razem z nim.
2. Dopiero teraz wklejamy zmienną `price` (Inline Variable, ⌥⌘N). Została jedna metoda `Money`, która przyjmuje `double`, więc liczba całkowita z `BasePrice(format)` jest zamieniana na `double` tak samo jak wcześniej w zmiennej.
3. Zmienne `number`, `issuedAt` i `code` zostają.

**Przed (`TicketIssuer.cs`, metoda `Issue`):**

```csharp
public Ticket Issue(string screeningCode, int format)
{
    int number = NextNumber();
    DateTimeOffset issuedAt = _clock.GetUtcNow();
    string code = screeningCode + "-" + number;
    double price = BasePrice(format);
    return new Ticket(code,
        "Bilet " + code + ", cena " + Money(price)
            + ", oplata " + Money(OnlineFeeGrosze),
        issuedAt, issuedAt + Hold);
}
```

**Przed (`TicketIssuer.cs`, przeciążenia metody `Money`):**

```csharp
/// <summary>Kwota w złotych.</summary>
private static string Money(double zloty)
{
    return zloty.ToString("F2", CultureInfo.InvariantCulture);
}

/// <summary>Kwota w groszach - ta sama nazwa, inna jednostka.</summary>
private static string Money(int grosze)
{
    return string.Create(CultureInfo.InvariantCulture, $"{grosze / 100}.{grosze % 100:D2}");
}
```

**Po (`TicketIssuer.cs`, metoda `Issue`):**

```csharp
public Ticket Issue(string screeningCode, int format)
{
    int number = NextNumber();
    DateTimeOffset issuedAt = _clock.GetUtcNow();
    string code = screeningCode + "-" + number;
    return new Ticket(code,
        "Bilet " + code + ", cena " + Money(BasePrice(format))
            + ", oplata " + MoneyFromGrosze(OnlineFeeGrosze),
        issuedAt, issuedAt + Hold);
}
```

**Po (`TicketIssuer.cs`, dwie metody z osobnymi nazwami):**

```csharp
/// <summary>Kwota w złotych.</summary>
private static string Money(double zloty)
{
    return zloty.ToString("F2", CultureInfo.InvariantCulture);
}

/// <summary>Kwota w groszach - osobna nazwa, osobna jednostka.</summary>
private static string MoneyFromGrosze(int grosze)
{
    return string.Create(CultureInfo.InvariantCulture, $"{grosze / 100}.{grosze % 100:D2}");
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** typ zmiennej lokalnej to typ docelowy, który wybiera przeciążenie. Najpierw usuwamy niejednoznaczność nazwą, a dopiero potem inline. `number` i `issuedAt` zostają celowo, a powód można zapisać przy nich w komentarzu.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s05 2 3`

### Rozwiązanie i uzasadnienie

`Step3/TicketIssuer`: zostały trzy zmienne (`number`, `issuedAt`, `code`), bo każda chroni pojedynczą ewaluację albo nazywa pojęcie. Zniknęły te, które nic nie wnosiły. Test równoważności używa ręcznego `TickingClock` (każdy odczyt +1 s), więc wykryłby każde podwójne czytanie zegara.

### Pułapki

- Inline zmiennej z inicjalizatorem, który ma efekt uboczny (`NextSequence()`, `enumerator.MoveNext()`, `queue.Dequeue()`), zmienia **liczbę** wywołań.
- Inline odczytu czasu, losowości albo I/O zmienia **moment** i liczbę odczytów, a test z zatrzymanym `FakeTimeProvider` tego nie wykryje. Dlatego zegar w teście tyka.
- Inline zmiennej o jawnym typie (`double`, `long`, `int?`) może wybrać inne przeciążenie albo dodać/usunąć konwersję na `Nullable`. Tak samo `var` w miejsce jawnego typu: `var price = BasePrice(format)` to już `int`.
- Lambda i typ docelowy: od C# 10 `var f = () => 42;` się kompiluje (typ naturalny `Func<int>`), ale ta sama lambda przypisana do `Expression<Func<int>>` jest drzewem wyrażeń, a nie delegatem. Inline takiej zmiennej do wywołania `Where` może przełączyć zapytanie z `IQueryable` (SQL w bazie) na `IEnumerable` (filtrowanie w pamięci) albo odwrotnie.

### Pytanie do sali

Jak w teście wykryć, że kod czyta zegar dwa razy, skoro zatrzymany `FakeTimeProvider` zawsze zwraca tę samą chwilę?

## Scena s06. Inline Method i nadpisanie w podklasie

**Temat ze slajdów:** 4.3. Wklejenie metody (Inline Method)
**Namespace:** `Training.Workshop.M4.S06InlineMethod` · **Test:** `scripts/warsztat.sh --lang cs test m4/s06`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `TicketPricing` ma trzy małe metody: dwa prywatne pośredniki i chroniony hak `BookingFee()`, nadpisany w wersji internetowej. Wklejamy pośredniki, ale hak zostaje, bo wklejenie jego ciała zabiłoby nadpisanie.

**Zasada:** Inline Method usuwa pośrednictwo, które nie dodaje znaczenia, a najbezpieczniejszy jest prywatny, niepolimorficzny delegat z jednym wywołaniem. Wklejenie ciała metody nadpisywanej usuwa dynamiczną dyspozycję, a przy `lock` albo proxy znika blokada lub transakcja. Liczba linii nie przesądza - metoda z nazwą z domeny zostaje.

**Efekt:** `Total` wprost pokazuje "cena + opłata", a kasa i internet liczą tak jak wcześniej. Hak `BookingFee()` zostaje, bo zachowanie podklasy jest częścią kontraktu klasy bazowej.

**Różnica względem Javy:** w C# metody domyślnie nie są wirtualne. Żeby podklasa mogła nadpisać hak, klasa bazowa deklaruje go jawnie jako `protected virtual decimal BookingFee()`, a `OnlineTicketPricing` jako `protected override`. Ryzyko z tej sceny dotyczy więc w C# metod `virtual`/`abstract`/`override` i implementacji interfejsów - zwykłą metodę niewirtualną można wkleić bez obaw o dyspozycję.

### Co widzimy

`TicketPricing` ma trzy małe metody, które "wyglądają na trywialne": dwa prywatne pośredniki (`Base`, `AddFee`) i chroniony hak `BookingFee()`, nadpisany w `OnlineTicketPricing` (+2.00).

```csharp
public decimal Total(Ticket ticket)
{
    return AddFee(Price(ticket));
}

/// <summary>Kasa nie pobiera opłaty rezerwacyjnej. Nadpisywane w OnlineTicketPricing.</summary>
protected virtual decimal BookingFee()      // kasa: 0.00, OnlineTicketPricing: 2.00
{
    return 0.00m;
}

private decimal Base(Ticket ticket)
{
    return BasePrice(ticket.Format);
}
```

### Krok 1: Inline Method trywialnego delegata

**Zmiany:**

1. W metodzie `Price` zamiast `Base(ticket)` wywołujemy od razu `BasePrice(ticket.Format)` (Inline Method, ⌥⌘N).
2. Prywatna metoda `Base` znika, bo miała tylko to jedno wywołanie. W Riderze wybierz wklejenie wszystkich wywołań z usunięciem metody.

**Przed (`TicketPricing.cs`, metody `Price` i `Base`):**

```csharp
public decimal Price(Ticket ticket)
{
    decimal price = Base(ticket);
    return ticket.Start < new TimeOnly(12, 0) ? price - MorningReduction : price;
}
```

```csharp
private decimal Base(Ticket ticket)
{
    return BasePrice(ticket.Format);
}
```

**Po (`TicketPricing.cs`, metoda `Price`):**

```csharp
public decimal Price(Ticket ticket)
{
    decimal price = BasePrice(ticket.Format);
    return ticket.Start < new TimeOnly(12, 0) ? price - MorningReduction : price;
}
```

(metody `Total`, `BookingFee`, `AddFee` i `BasePrice` oraz klasa `OnlineTicketPricing` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang cs test m4/s06` - 19 testów zielonych (kasa i internet).
**Co powiedzieć:** prywatny, niepolimorficzny delegat z jednym wywołaniem to najbezpieczniejszy możliwy inline. Nazwa `Base` nic nie dodawała do `BasePrice`.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s06 0 1`

### Krok 2: Inline Method wywołującego hak, a nie samego haka

**Pokaz pułapki (przed właściwym ruchem):** ustaw kursor na `BookingFee()` w klasie bazowej i wybierz Inline Method (⌥⌘N). Rider ostrzeże, że metoda jest wirtualna i nadpisywana, albo nie zaproponuje tego ruchu. Ręczne wklejenie ciała dałoby `Price(ticket) + 0.00m` i internet sprzedawałby bez opłaty. Test `S06InlineOverriddenMethodTrapTest` pokazuje dokładnie ten wynik: `40.00` zamiast `42.00`. Zamknij dialog.

**Zmiany:**

1. W metodzie `Total` zamiast wywołania `AddFee` zapisujemy wprost "cena plus opłata" (Inline Method, ⌥⌘N).
2. Prywatna metoda `AddFee` znika.
3. Wywołanie `BookingFee()` zostaje wywołaniem. Nie wklejamy jego ciała, bo `OnlineTicketPricing` nadpisuje tę metodę i dolicza 2.00.

**Przed (`TicketPricing.cs`, metody `Total` i `AddFee`):**

```csharp
public decimal Total(Ticket ticket)
{
    return AddFee(Price(ticket));
}
```

```csharp
private decimal AddFee(decimal price)
{
    return price + BookingFee();
}
```

**Po (`TicketPricing.cs`, metoda `Total` oraz metoda `BookingFee`, która zostaje bez zmian):**

```csharp
public decimal Total(Ticket ticket)
{
    return Price(ticket) + BookingFee();
}

/// <summary>Kasa nie pobiera opłaty rezerwacyjnej. Nadpisywane w OnlineTicketPricing.</summary>
protected virtual decimal BookingFee()
{
    return 0.00m;
}
```

(metody `Price` i `BasePrice` oraz klasa `OnlineTicketPricing` bez zmian)

**Uruchom:** test zielony, `OnlineTotalsStayTheSame` nadal daje 42.00.
**Co powiedzieć:** wklejamy **wywołanie** metody polimorficznej, więc dynamiczna dyspozycja zostaje. Wklejenie **ciała** metody nadpisywanej zabija nadpisanie po cichu, a podklasa kompiluje się dalej, z poprawnym `override`.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s06 1 2`

### Rozwiązanie i uzasadnienie

`Step2/TicketPricing`: bez pośredników, `Total` wprost pokazuje "cena + opłata", a `BookingFee()` zostaje hakiem dla podklasy. Test równoważności uruchamia **obie** klasy, bo zachowanie podklasy jest częścią kontraktu klasy bazowej.

### Pułapki

- Inline metody wirtualnej (albo `abstract`, `override`) lub implementującej interfejs usuwa dynamiczną dyspozycję.
- Inline metody z ciałem w `lock (...)` albo oznaczonej `[MethodImpl(MethodImplOptions.Synchronized)]` usuwa blokadę. Inline metody wywoływanej przez proxy albo dekorator (interceptory Castle/DynamicProxy, filtry ASP.NET Core, atrybuty w rodzaju `[Authorize]` czy `[Transaction]` w bibliotekach AOP) usuwa transakcję albo autoryzację.
- Parametr użyty w ciele dwa razy, a w wywołaniu argument z efektem ubocznym: po inline efekt wykona się dwa razy (Rider zwykle wprowadza wtedy zmienną, a ręczne wklejanie tego nie zrobi).
- Liczba linii nie przesądza. Metoda o nazwie z domeny (`QualifiesForGroupDiscount`) zostaje, nawet jeśli ma jedną linię.

### Pytanie do sali

Jak test klasy bazowej ma "wiedzieć" o podklasach, które jeszcze nie istnieją albo są w innym projekcie?

## Scena s07. Move Method - Feature Envy i pułapka przeciążenia

**Temat ze slajdów:** 4.5. Przeniesienie metody (Move Method)
**Namespace:** `Training.Workshop.M4.S07MoveMethod` · **Test:** `scripts/warsztat.sh --lang cs test m4/s07`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `BookingPrinter` ma dwie metody, które używają wyłącznie danych `Screening`. Przenosimy je do seansu i zmieniamy im nazwy, ale typ parametru `int?` zostaje bez zmian.

**Zasada:** Move Method przenosi zachowanie do klasy, która ma jego dane i odpowiedzialność. Feature Envy to sygnał do analizy, a nie nakaz, bo metoda koordynująca kilka obiektów może zostać na miejscu. Przeniesienie zmienia kontekst typów, więc zmiana typu parametru przy okazji (`int?` na `int`) może po cichu wybrać inne przeciążenie, tu `Remove(int index)` zamiast `Remove(int? seat)`.

**Efekt:** `Screening` ma `Headline` i `FreeSeatsWithout`, a `BookingPrinter` tylko składa wydruk, który jest identyczny. Parametr `int?` wygląda na niekonsekwencję, więc jego powód zapisujemy w komentarzu dokumentacyjnym.

**Różnica względem Javy:** `List<int>` w C# nie ma pary przeciążeń `remove(int index)` / `remove(Object)` - jest `Remove(T item)` i osobne `RemoveAt(int index)`, więc javowa pułapka wprost nie istnieje. Scena używa stabilnego typu `SeatList` ("lista miejsc ze starego API, port biblioteki z Javy") z dwoma przeciążeniami: `Remove(int index)` i `Remove(int? seat)`. Numer miejsca przychodzi jako `int?` (odpowiednik `Integer`). "Posprzątanie" parametru na `int` po przeniesieniu sprawia, że kompilator wybiera lepiej dopasowane `Remove(int index)` - usuwa zły element albo rzuca `ArgumentOutOfRangeException` (w Javie `IndexOutOfBoundsException`). Takie API w prawdziwych bibliotekach też się zdarza, a kompilator C# nie ostrzega.

### Co widzimy

`BookingPrinter` ma dwie metody, które używają **wyłącznie** danych `Screening`. `Print` koordynuje `Booking` i `Screening`, więc zostaje.

```csharp
private string ScreeningLine(Screening s)
{
    string format = s.Format switch { ... };
    return s.Title + " (" + format + "), sala " + s.Hall + ", "
        + s.Start.ToString("yyyy-MM-dd HH:mm", CultureInfo.InvariantCulture);
}

private SeatList RemainingSeats(Screening s, int? seat)
{
    var free = new SeatList(s.FreeSeats);
    free.Remove(seat);          // int? -> Remove(int? seat): usuń MIEJSCE o tym numerze
    return free;
}
```

### Krok 1: Move Method - opis seansu

**Zmiany:**

1. Metodę `ScreeningLine` przenosimy z `BookingPrinter` do `Screening` (Move Method, w Riderze F6, Move Instance Method). Parametr `s` znika, bo jego rolę przejmuje sam obiekt seansu.
2. Przeniesiona metoda dostaje nazwę `Headline` (Rename, ⇧F6) i widoczność `public`, a jej zmienna lokalna nazywa się teraz `formatName`, żeby nie myliła się z właściwością `Format`.
3. `Print` wywołuje `booking.Screening.Headline()` zamiast własnej metody pomocniczej.

**Przed (`BookingPrinter.cs`, metody `Print` i `ScreeningLine`):**

```csharp
public string Print(Booking booking)
{
    return "Rezerwacja " + booking.Id + "\n"
        + ScreeningLine(booking.Screening) + "\n"
        + "Miejsce: " + booking.Seat + "\n"
        + "Pozostale wolne: " + RemainingSeats(booking.Screening, booking.Seat) + "\n";
}

private string ScreeningLine(Screening s)
{
    string format = s.Format switch
    {
        3 => "IMAX",
        2 => "3D",
        _ => "2D",
    };
    return s.Title + " (" + format + "), sala " + s.Hall + ", "
        + s.Start.ToString("yyyy-MM-dd HH:mm", CultureInfo.InvariantCulture);
}
```

**Po (`Screening.cs`, nowa metoda `Headline`):**

```csharp
public string Headline()
{
    string formatName = Format switch
    {
        3 => "IMAX",
        2 => "3D",
        _ => "2D",
    };
    return Title + " (" + formatName + "), sala " + Hall + ", "
        + Start.ToString("yyyy-MM-dd HH:mm", CultureInfo.InvariantCulture);
}
```

**Po (`BookingPrinter.cs`, metoda `Print`):**

```csharp
public string Print(Booking booking)
{
    return "Rezerwacja " + booking.Id + "\n"
        + booking.Screening.Headline() + "\n"
        + "Miejsce: " + booking.Seat + "\n"
        + "Pozostale wolne: " + RemainingSeats(booking.Screening, booking.Seat) + "\n";
}
```

(metoda `RemainingSeats` zostaje na razie w `BookingPrinter`)

**Uruchom:** `scripts/warsztat.sh --lang cs test m4/s07` - 11 testów zielonych.
**Co powiedzieć:** metoda poszła tam, gdzie są jej dane. Wybór właściciela jest decyzją, a nie automatem: `Print` też sięga do `Screening`, ale jej zadaniem jest złożenie wydruku z kilku obiektów.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s07 0 1`

### Krok 2: Move Method - wolne miejsca, bez zmiany typu parametru

**Pokaz pułapki (przed właściwym ruchem):** przenieś `RemainingSeats` (F6, cel `s`), a potem "posprzątaj" parametr `int? seat` na `int seat`, bo w `Screening` wszystkie numery są typu `int`. Kod się kompiluje, jeśli wywołanie w `BookingPrinter` dostanie `booking.Seat.Value` albo rzutowanie, ale test jest czerwony. Przy miejscu 1 zostało `[1, 3, 4, 5]`, a przy miejscu 8 poleciał `ArgumentOutOfRangeException`, bo teraz wołane jest `Remove(int index)`. Cofnij zmianę.

**Zmiany:**

1. Metodę `RemainingSeats` przenosimy z `BookingPrinter` do `Screening` (Move Method, w Riderze F6, Move Instance Method) i nazywamy `FreeSeatsWithout` (Rename, ⇧F6).
2. Typ parametru `int? seat` zostaje bez zmian, dzięki czemu `free.Remove(seat)` nadal usuwa miejsce o danym numerze, a nie element na danej pozycji.
3. Powód zapisujemy w komentarzu `<summary>` nad metodą, żeby nikt nie "uprościł" jej później.
4. `Print` wywołuje `booking.Screening.FreeSeatsWithout(booking.Seat)`.

**Przed (`BookingPrinter.cs`, metody `Print` i `RemainingSeats`):**

```csharp
public string Print(Booking booking)
{
    return "Rezerwacja " + booking.Id + "\n"
        + booking.Screening.Headline() + "\n"
        + "Miejsce: " + booking.Seat + "\n"
        + "Pozostale wolne: " + RemainingSeats(booking.Screening, booking.Seat) + "\n";
}

private SeatList RemainingSeats(Screening s, int? seat)
{
    var free = new SeatList(s.FreeSeats);
    free.Remove(seat);
    return free;
}
```

**Po (`Screening.cs`, nowa metoda `FreeSeatsWithout`):**

```csharp
/// <summary>
/// Wolne miejsca bez wskazanego. Parametr MUSI zostać <c>int?</c>: z <c>int</c>
/// wywołanie <c>Remove</c> wybrałoby <c>Remove(int index)</c> zamiast <c>Remove(int? seat)</c>.
/// </summary>
public SeatList FreeSeatsWithout(int? seat)
{
    var free = new SeatList(FreeSeats);
    free.Remove(seat);
    return free;
}
```

**Po (`BookingPrinter.cs`, metoda `Print`):**

```csharp
public string Print(Booking booking)
{
    return "Rezerwacja " + booking.Id + "\n"
        + booking.Screening.Headline() + "\n"
        + "Miejsce: " + booking.Seat + "\n"
        + "Pozostale wolne: " + booking.Screening.FreeSeatsWithout(booking.Seat) + "\n";
}
```

**Uruchom:** test zielony. `S07OverloadTrapTest` dokumentuje oba wyniki pułapki (`NullableParameterRemovesTheSeatNumber`, `IntParameterRemovesTheElementAtIndex`).
**Co powiedzieć:** przeniesienie metody zmienia kontekst typów: inne pola, inne typy, inne przeciążenia w zasięgu. Zwróć uwagę na trzeci przypadek testu: miejsce 2 na pozycji 2 **nie** odróżnia `Remove(int index)` od `Remove(int? seat)`. Jeden przypadek testowy to za mało.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s07 1 2`

### Rozwiązanie i uzasadnienie

`Step2`: `Screening` ma zachowanie o seansie (`Headline`, `FreeSeatsWithout`), a `BookingPrinter` tylko składa wydruk. Wydruk jest identyczny dla trzech rezerwacji, w tym takich, gdzie numer miejsca różni się od indeksu.

### Pułapki

- Zmiana typu parametru "przy okazji" przenosin (`int?` na `int`, `IList<T>` na `IEnumerable<T>`, `long` na `int`) wybiera inne przeciążenie albo inną metodę rozszerzającą.
- Metoda przenoszona z klasy, która ma podklasy nadpisujące tę metodę (`override`). Nadpisania zostają w starym miejscu i przestają działać.
- `lock (this)` albo `[MethodImpl(MethodImplOptions.Synchronized)]` po przeniesieniu blokuje **inny obiekt**.
- Publiczna metoda przeniesiona bez delegatu w starym miejscu psuje zewnętrznych klientów. Delegat może zostać jako fasada (z `[Obsolete]`).

### Pytanie do sali

`Print` też używa głównie danych `Booking` i `Screening`. Dlaczego nie przenosimy jej do `Booking`?

## Scena s08. Move Field - próg VIP należy do sali

**Temat ze slajdów:** 4.5. Przeniesienie pola (Move Field)
**Namespace:** `Training.Workshop.M4.S08MoveField` · **Test:** `scripts/warsztat.sh --lang cs test m4/s08`
**Czas:** ~10 min

### W skrócie

**Co robimy:** Próg VIP `VipFromRow` siedzi w seansie, choć jest cechą sali, więc dwa seanse w tej samej sali mogą się różnić. Przenosimy pole do `Hall` przez właściwość, a potem zamieniamy odczyty surowego progu na pytanie o regułę.

**Zasada:** Move Field przenosi stan do właściciela, a zaczyna się od Self-Encapsulate Field, żeby mieć jedno miejsce odczytu. Najpierw migrujemy odczyty, potem zapisy, bez okresu z dwiema zapisywalnymi kopiami (dual write). Find Usages nie pokaże użyć przez refleksję, ORM ani serializację.

**Efekt:** Próg VIP ma jednego właściciela i jedną regułę `Hall.IsVip`, a wycena miejsca się nie zmienia. Kosztem jest zmieniony konstruktor `Screening`, a w systemie z bazą danych także osobna migracja danych.

**Różnica względem Javy:** pole package-private to w C# `internal readonly int VipFromRow`. Self-Encapsulate Field w C# zamienia pole na właściwość o tej samej nazwie (`public int VipFromRow => _vipFromRow;`), więc w kroku 1 klient `SeatPricer` nie zmienia się w źródle (w Javie `screening.vipFromRow` -> `screening.vipFromRow()`). To zgodność źródłowa, ale nie binarna: skompilowany wcześniej klient z innego assembly szukałby pola i dostałby `MissingFieldException`. Gettery `hall()`, `format()`, `name()` to właściwości `Hall`, `Format`, `Name`.

### Co widzimy

Od którego rzędu zaczynają się miejsca VIP, to cecha **sali**, a pole `VipFromRow` siedzi w **seansie**. Każdy seans w tej samej sali niesie własną kopię i nic nie pilnuje zgodności. `SeatPricer` czyta pole bezpośrednio (`internal`).

```csharp
public sealed class Screening
{
    internal readonly int VipFromRow;
    ...
}
// SeatPricer
decimal price = row >= screening.VipFromRow ? @base + VipSurcharge : @base;
```

`S08SingleSourceOfTruthTest.StartLetsScreeningsInOneHallDisagree` pokazuje, że w `Start` ten sam fotel w tej samej sali bywa VIP albo nie, zależnie od seansu.

### Krok 1: Self-Encapsulate Field

**Zmiany:**

1. Pole `VipFromRow` w `Screening` dostaje nazwę `_vipFromRow` (Rename, ⇧F6) i staje się prywatne.
2. Do odczytu powstaje właściwość `VipFromRow`, która zwraca to pole (Refactor This ⌃T > Encapsulate Field, tylko odczyt).
3. Zapis `row >= VipFromRow` w `IsVip` i `screening.VipFromRow` w `SeatPricer` wygląda tak samo, ale oznacza teraz odczyt właściwości, a nie pola.

**Przed (`Screening.cs`, pole, konstruktor i metoda `IsVip`):**

```csharp
internal readonly int VipFromRow;

public Screening(Hall hall, int format, int vipFromRow)
{
    Hall = hall;
    Format = format;
    VipFromRow = vipFromRow;
}

public bool IsVip(int row)
{
    return row >= VipFromRow;
}
```

**Po (`Screening.cs`, pole, konstruktor, właściwość i metoda `IsVip`):**

```csharp
private readonly int _vipFromRow;

public Screening(Hall hall, int format, int vipFromRow)
{
    Hall = hall;
    Format = format;
    _vipFromRow = vipFromRow;
}

public int VipFromRow => _vipFromRow;

public bool IsVip(int row)
{
    return row >= VipFromRow;
}
```

(klasy `Hall` i `SeatPricer` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang cs test m4/s08` - 14 testów zielonych.
**Co powiedzieć:** teraz jest dokładnie jedno miejsce, w którym zmienimy źródło wartości. Bez tego kroku przeniesienie oznaczałoby poprawianie każdego odczytu ręcznie. W C# klienci nawet nie zauważyli zmiany w źródle, bo składnia odczytu pola i właściwości jest ta sama.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s08 0 1`

### Krok 2: Move Field do Hall

**Zmiany:**

1. `Hall` dostaje właściwość `VipFromRow` i parametr konstruktora (Change Signature, ⌘F6).
2. `Screening` traci pole `_vipFromRow` i parametr konstruktora. Jego właściwość `VipFromRow` zwraca teraz `Hall.VipFromRow`.
3. Wszystkie miejsca, które tworzą sale i seanse (tutaj adaptery w teście), przekazują próg do sali, a nie do seansu.

**Przed (`Hall.cs`):**

```csharp
public sealed class Hall
{
    public Hall(string name)
    {
        Name = name;
    }

    public string Name { get; }
}
```

**Przed (`Screening.cs`, pole, konstruktor i właściwość):**

```csharp
private readonly int _vipFromRow;

public Screening(Hall hall, int format, int vipFromRow)
{
    Hall = hall;
    Format = format;
    _vipFromRow = vipFromRow;
}

public int VipFromRow => _vipFromRow;
```

**Po (`Hall.cs`):**

```csharp
public sealed class Hall
{
    public Hall(string name, int vipFromRow)
    {
        Name = name;
        VipFromRow = vipFromRow;
    }

    public string Name { get; }

    public int VipFromRow { get; }
}
```

**Po (`Screening.cs`, konstruktor i właściwość):**

```csharp
public Screening(Hall hall, int format)
{
    Hall = hall;
    Format = format;
}

public int VipFromRow => Hall.VipFromRow;
```

(metoda `IsVip` w `Screening` i klasa `SeatPricer` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** przenosimy w jednym ruchu, bez okresu, w którym obie klasy mają zapisywalną kopię (dual write). Dwie kopie rozjadą się przy pierwszym wyjątku albo przy pierwszym zapomnianym zapisie.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s08 1 2`

### Krok 3: aktualizacja odczytów i usunięcie akcesora przejściowego

**Zmiany:**

1. `Hall` dostaje metodę `IsVip(row)` z regułą "rząd co najmniej równy progowi".
2. `IsVip` w `Screening` pyta teraz salę, zamiast samo porównywać numer rzędu z progiem.
3. `SeatPricer` przestaje czytać próg. Pyta seans raz, zapisuje odpowiedź w zmiennej `vip` (Extract Variable, ⌥⌘V) i używa jej do ceny oraz do napisu `(VIP)`.
4. Właściwość `VipFromRow` w `Screening` nie ma już użyć, więc ją usuwamy (Safe Delete, ⌘⌦). W `Hall` próg wraca do prywatnego pola `_vipFromRow`.

**Przed (`Hall.cs`):**

```csharp
public sealed class Hall
{
    public Hall(string name, int vipFromRow)
    {
        Name = name;
        VipFromRow = vipFromRow;
    }

    public string Name { get; }

    public int VipFromRow { get; }
}
```

**Przed (`Screening.cs`, właściwość i metoda `IsVip`):**

```csharp
public int VipFromRow => Hall.VipFromRow;

public bool IsVip(int row)
{
    return row >= VipFromRow;
}
```

**Przed (`SeatPricer.cs`, metoda `Quote`):**

```csharp
public string Quote(Screening screening, int row)
{
    decimal @base = screening.Format switch
    {
        3 => 40.00m,
        2 => 32.00m,
        _ => 25.00m,
    };
    decimal price = row >= screening.VipFromRow ? @base + VipSurcharge : @base;
    return screening.Hall.Name + ", rzad " + row
        + (screening.IsVip(row) ? " (VIP)" : "") + ": " + price.ToString(CultureInfo.InvariantCulture);
}
```

**Po (`Hall.cs`):**

```csharp
public sealed class Hall
{
    private readonly int _vipFromRow;

    public Hall(string name, int vipFromRow)
    {
        Name = name;
        _vipFromRow = vipFromRow;
    }

    public string Name { get; }

    public bool IsVip(int row)
    {
        return row >= _vipFromRow;
    }
}
```

**Po (`Screening.cs`, metoda `IsVip`):**

```csharp
public bool IsVip(int row)
{
    return Hall.IsVip(row);
}
```

**Po (`SeatPricer.cs`, metoda `Quote`):**

```csharp
public string Quote(Screening screening, int row)
{
    decimal @base = screening.Format switch
    {
        3 => 40.00m,
        2 => 32.00m,
        _ => 25.00m,
    };
    bool vip = screening.IsVip(row);
    decimal price = vip ? @base + VipSurcharge : @base;
    return screening.Hall.Name + ", rzad " + row + (vip ? " (VIP)" : "") + ": "
        + price.ToString(CultureInfo.InvariantCulture);
}
```

**Uruchom:** test zielony, także `AfterMoveFieldTheHallDecidesForEveryScreening`.
**Co powiedzieć:** najpierw migrujemy odczyty, a stary akcesor usuwamy dopiero, gdy nikt go nie używa. Przy okazji klienci przestali porównywać surowy próg i pytają o regułę.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s08 2 3`

### Rozwiązanie i uzasadnienie

`Step3`: próg VIP ma jednego właściciela (`Hall`) i jedną regułę (`Hall.IsVip`). Wycena miejsca jest identyczna na każdym etapie. Zmienił się sposób tworzenia seansu, bo konstruktor stracił parametr. W systemie z bazą danych to osobna migracja danych.

### Pułapki

- Pole używane przez refleksję, ORM (kolumna w tabeli seansów w mapowaniu EF Core), serializację albo `Equals`/`GetHashCode` (w rekordzie generowane automatycznie ze wszystkich pól). Find Usages tego nie pokaże.
- Utrata modyfikatorów przy przenoszeniu: `readonly`, `volatile`, `[NonSerialized]`, `[JsonIgnore]`.
- Migracja zapisów przed odczytami albo dwie zapisywalne kopie "na chwilę".
- Seanse, które naprawdę miały różny próg w tej samej sali (np. inna konfiguracja foteli). Wtedy Move Field jest zmianą zachowania i trzeba najpierw sprawdzić dane.

### Pytanie do sali

Jak przeprowadzić ten Move Field, gdy `VipFromRow` jest kolumną w tabeli `screening` z milionem wierszy?

## Scena s09. Extract Class - klient, płatność i klasa-worek

**Temat ze slajdów:** 4.6. Wyodrębnienie klasy (Extract Class); 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność
**Namespace:** `Training.Workshop.M4.S09ExtractClass` · **Test:** `scripts/warsztat.sh --lang cs test m4/s09`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `Booking` ma siedem pól i trzy powody zmiany: dane klienta, płatność i samą rezerwację. Wydzielamy `Customer` i `Payment`, przy czym pierwszy krok celowo daje zły wynik, który potem naprawiamy przeniesieniem zachowania.

**Zasada:** Extract Class wydziela spójne pola i operacje z odrębnym powodem zmiany, a Move Field i Move Method to tylko mechanika tej decyzji. Zły wynik to klasa-worek: dane przeniesione, a logika dalej w źródle przez właściwości. Nowa klasa nie powinna trzymać referencji zwrotnej do źródła, bo powstaje cykl.

**Efekt:** `Booking` ma cztery pola i składa rezerwację z dwóch klas z własnym zachowaniem, a jego publiczne API działa jak wcześniej jako fasada. Delegaty `Pay`, `IsPaid` i `Contact` zostają w `Booking`, dopóki klienci nie zechcą wołać nowych klas wprost.

**Różnica względem Javy:** test struktury (`S09StructureTest`) porównuje nazwy pól bez prefiksu `_` (więc oczekiwane listy są jak w Javie: `amount`, `cardNumber`, ...) i pomija pola generowane przez kompilator. "Zachowanie" rekordu to publiczne metody poza akcesorami właściwości i metodami, które kompilator generuje dla rekordu (`Equals`, `GetHashCode`, `ToString`, `Deconstruct`, `<Clone>$`, operatory). Oczekiwana nazwa metody to `ContactLine`.

### Co widzimy

`Booking` ma siedem pól i trzy powody zmiany: dane klienta i ich formatowanie (e-mail, telefon), płatność (karta, status, maskowanie) oraz samą rezerwację (id, kwota).

```csharp
private readonly string _customerName;
private readonly string _customerEmail;
private readonly string _customerPhone;
private readonly decimal _amount;
private string? _cardNumber;
private string _paymentStatus = "NEW";

public string Contact()
{
    return _customerName + " <" + _customerEmail.Trim().ToLowerInvariant() + ">, tel. "
        + FormattedPhone();
}
```

### Krok 1: Extract Class - tylko dane (zły wynik pośredni)

**Zmiany:**

1. Trzy pola klienta przenosimy z `Booking` do nowego typu `Customer` (Refactor This ⌃T > Extract Class), który zapisujemy jako rekord.
2. W `Booking` zostaje po nich jedno pole `_customer`, a konstruktor tworzy w nim nowy obiekt `Customer`. Parametry konstruktora się nie zmieniają, więc klienci klasy niczego nie zauważą.
3. `Contact` i `FormattedPhone` zostają w `Booking` i sięgają po dane przez właściwości `_customer.Name`, `_customer.Email` i `_customer.Phone`. To właśnie jest zły wynik pośredni, który naprawi krok 2.

**Przed (`Booking.cs`, pola, konstruktor oraz metody `Contact` i `FormattedPhone`):**

```csharp
private readonly string _id;
private readonly string _customerName;
private readonly string _customerEmail;
private readonly string _customerPhone;
private readonly decimal _amount;

public Booking(string id, string customerName, string customerEmail, string customerPhone,
    decimal amount)
{
    _id = id;
    _customerName = customerName;
    _customerEmail = customerEmail;
    _customerPhone = customerPhone;
    _amount = amount;
}

public string Contact()
{
    return _customerName + " <" + _customerEmail.Trim().ToLowerInvariant() + ">, tel. "
        + FormattedPhone();
}

private string FormattedPhone()
{
    string digits = Regex.Replace(_customerPhone, @"\D", "");
    string local = digits[^9..];
    return local[..3] + "-" + local[3..6] + "-" + local[6..];
}
```

**Po (nowy plik `Customer.cs`):**

```csharp
public sealed record Customer(string Name, string Email, string Phone);
```

**Po (`Booking.cs`, pola, konstruktor oraz metody `Contact` i `FormattedPhone`):**

```csharp
private readonly string _id;
private readonly Customer _customer;
private readonly decimal _amount;

public Booking(string id, string customerName, string customerEmail, string customerPhone,
    decimal amount)
{
    _id = id;
    _customer = new Customer(customerName, customerEmail, customerPhone);
    _amount = amount;
}

public string Contact()
{
    return _customer.Name + " <" + _customer.Email.Trim().ToLowerInvariant() + ">, tel. "
        + FormattedPhone();
}

private string FormattedPhone()
{
    string digits = Regex.Replace(_customer.Phone, @"\D", "");
    string local = digits[^9..];
    return local[..3] + "-" + local[3..6] + "-" + local[6..];
}
```

(pola i metody płatności oraz `Summary` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang cs test m4/s09` - 15 testów zielonych, także `Step1CustomerIsADataBagWithoutBehaviour`.
**Co powiedzieć:** to jest **zły wynik**, jeśli się tu zatrzymamy. Mamy klasę-worek z właściwościami, a cała wiedza o kliencie nadal siedzi w `Booking`. Dane się przeniosły, odpowiedzialność nie. Test struktury to pokazuje: `Customer` nie ma ani jednej metody poza akcesorami i tym, co kompilator generuje dla rekordu.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s09 0 1`

### Krok 2: Move Method - zachowanie idzie za danymi

**Zmiany:**

1. Treść `Contact` wydzielamy z `Booking` do metody `ContactLine` (Extract Method, ⌥⌘M) i przenosimy do `Customer` (Move Method, w Riderze F6, Move Instance Method).
2. Za nią idzie metoda `FormattedPhone`. W `Customer` może zostać prywatna, bo używa jej tylko `ContactLine`.
3. Obie metody czytają teraz własne dane klienta, a nie dane pobrane z innego obiektu.
4. `Contact` w `Booking` zostaje jako jedna linia, która deleguje do `Customer`, bo należy do publicznego API rezerwacji.

**Przed (`Booking.cs`, metody `Contact` i `FormattedPhone`):**

```csharp
public string Contact()
{
    return _customer.Name + " <" + _customer.Email.Trim().ToLowerInvariant() + ">, tel. "
        + FormattedPhone();
}
```

```csharp
private string FormattedPhone()
{
    string digits = Regex.Replace(_customer.Phone, @"\D", "");
    string local = digits[^9..];
    return local[..3] + "-" + local[3..6] + "-" + local[6..];
}
```

**Przed (`Customer.cs`):**

```csharp
public sealed record Customer(string Name, string Email, string Phone);
```

**Po (`Customer.cs`):**

```csharp
public sealed record Customer(string Name, string Email, string Phone)
{
    public string ContactLine()
    {
        return Name + " <" + Email.Trim().ToLowerInvariant() + ">, tel. " + FormattedPhone();
    }

    private string FormattedPhone()
    {
        string digits = Regex.Replace(Phone, @"\D", "");
        string local = digits[^9..];
        return local[..3] + "-" + local[3..6] + "-" + local[6..];
    }
}
```

**Po (`Booking.cs`, metoda `Contact`):**

```csharp
public string Contact()
{
    return _customer.ContactLine();
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** teraz `Customer` ma własną odpowiedzialność. Extract Class to decyzja projektowa, a Move Field i Move Method to mechanika jej realizacji.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s09 1 2`

### Krok 3: Extract Class - płatność od razu z zachowaniem

**Zmiany:**

1. Powstaje klasa `Payment`, która przejmuje z `Booking` numer karty i status płatności oraz metody `Pay` (jako `PayWith`), `IsPaid` i `MaskedCard`. Można użyć Extract Class z zaznaczeniem pól i metod albo zrobić to ręcznie.
2. `PayWith` dostaje numer rezerwacji jako zwykły tekst `bookingId`, potrzebny tylko do komunikatu błędu. `Payment` nie trzyma referencji do `Booking`.
3. Nowa metoda `Description` zwraca tekst o płatności, który wcześniej składała metoda `Summary`.
4. W `Booking` zostaje pole `_payment`. Metody `Pay` i `IsPaid` delegują do niego, a `Summary` wywołuje `Description`.

**Przed (`Booking.cs`, pola płatności oraz metody `Pay`, `IsPaid`, `Summary` i `MaskedCard`):**

```csharp
private string? _cardNumber;
private string _paymentStatus = "NEW";

public void Pay(string card)
{
    if (_paymentStatus != "NEW")
    {
        throw new InvalidOperationException("Rezerwacja " + _id + " jest juz oplacona");
    }
    _cardNumber = card.Replace(" ", "");
    _paymentStatus = "PAID";
}

public bool IsPaid()
{
    return _paymentStatus == "PAID";
}

public string Summary()
{
    return "Rezerwacja " + _id + "\n"
        + "Klient: " + Contact() + "\n"
        + "Kwota: " + _amount.ToString(CultureInfo.InvariantCulture) + "\n"
        + "Platnosc: " + (IsPaid() ? "oplacona karta " + MaskedCard() : "oczekuje") + "\n";
}

private string MaskedCard()
{
    return "**** " + _cardNumber![^4..];
}
```

**Po (nowy plik `Payment.cs`):**

```csharp
public sealed class Payment
{
    private string? _cardNumber;
    private string _status = "NEW";

    public void PayWith(string card, string bookingId)
    {
        if (_status != "NEW")
        {
            throw new InvalidOperationException("Rezerwacja " + bookingId + " jest juz oplacona");
        }
        _cardNumber = card.Replace(" ", "");
        _status = "PAID";
    }

    public bool IsPaid()
    {
        return _status == "PAID";
    }

    public string Description()
    {
        return IsPaid() ? "oplacona karta " + MaskedCard() : "oczekuje";
    }

    private string MaskedCard()
    {
        return "**** " + _cardNumber![^4..];
    }
}
```

**Po (`Booking.cs`, pole `_payment` oraz metody `Pay`, `IsPaid` i `Summary`):**

```csharp
private readonly Payment _payment = new();

public void Pay(string card)
{
    _payment.PayWith(card, _id);
}

public bool IsPaid()
{
    return _payment.IsPaid();
}

public string Summary()
{
    return "Rezerwacja " + _id + "\n"
        + "Klient: " + Contact() + "\n"
        + "Kwota: " + _amount.ToString(CultureInfo.InvariantCulture) + "\n"
        + "Platnosc: " + _payment.Description() + "\n";
}
```

(konstruktor, `Contact` i typ `Customer` bez zmian)

**Uruchom:** test zielony, także druga płatność odrzucona z tym samym komunikatem i `Step3BookingComposesCustomerAndPayment`.
**Co powiedzieć:** tym razem od razu przenosimy dane **i** zachowanie. `Payment` nie zna `Booking`, więc nie powstał cykl zależności. Publiczne API `Booking` się nie zmieniło, bo działa jako fasada.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s09 2 3`

### Rozwiązanie i uzasadnienie

`Step3`: `Booking` ma cztery pola (`_id`, `_customer`, `_amount`, `_payment`) i składa rezerwację z dwóch spójnych części. Każda z nich ma jeden powód zmiany: formaty kontaktu, płatność i PCI. Podsumowanie i komunikaty błędów są identyczne na każdym etapie.

### Pułapki

- **Klasa-worek:** przeniesione dane, logika w źródle przez właściwości (krok 1). Drugi rodzaj worka to jedna klasa `BookingDetails` na "wszystko, co nie pasuje", bez spójności.
- Referencja zwrotna (`new Payment(this)`) tworzy cykl. Lepiej przekazać wartość albo wąski interfejs.
- Dwa źródła prawdy: pole zostawione w `Booking` "na wszelki wypadek" obok kopii w nowej klasie.
- Zmiana publicznego API przy okazji ekstrakcji (np. `booking.Payment.PayWith(...)` u klientów). To osobny krok.

### Pytanie do sali

Po czym na przeglądzie kodu rozpoznać, że wydzielona klasa jest workiem, a nie pojęciem?

## Scena s10. Encapsulate Field - status, który każdy może nadpisać

**Temat ze slajdów:** 4.7. Hermetyzacja pola (Encapsulate Field)
**Namespace:** `Training.Workshop.M4.S10EncapsulateField` · **Test:** `scripts/warsztat.sh --lang cs test m4/s10`
**Czas:** ~10 min

### W skrócie

**Co robimy:** Publiczne pole `Reservation.Status` pozwala każdemu wpisać dowolny status, także gościa na anulowaną rezerwację. Najpierw ukrywamy pole i zastępujemy setter operacjami domenowymi, a na końcu osobnym krokiem dodajemy pilnowanie przejść.

**Zasada:** Encapsulate Field daje dostęp do stanu tylko przez operacje właściciela, więc można kontrolować zmiany i pilnować niezmiennika. Migracja idzie przez trywialne akcesory, migrację klientów i zwężenie widoczności. Walidacja to już zmiana zachowania, więc dodajemy ją osobno, nie razem z getterem i setterem.

**Efekt:** Po kroku 2 pole jest prywatne, nie ma settera, a zachowanie jest identyczne. Krok 3 świadomie zmienia zachowanie: niedozwolone przejścia rzucają `InvalidOperationException` zamiast być cicho ignorowane, więc to osobny commit z decyzją biznesu.

**Różnica względem Javy:** Encapsulate Field w C# daje właściwość `Status { get; set; }` na prywatnym polu `_status`, więc w kroku 1 `BoxOffice` nie zmienia się w źródle (w Javie przepisanie na `getStatus()`/`setStatus(...)`). Krok 2 to właściwość tylko do odczytu `public string Status => _status;` (odpowiednik `status()`) i operacje domenowe jak w Javie. Test `StartFieldIsPublicFromStep1ItIsNot` sprawdza refleksją `GetField("Status")`: w `Start` to pole, od `Step1` właściwość.

### Co widzimy

`Reservation.Status` to publiczne pole. Reguły przejść (NEW -> PAID -> USED, NEW -> EXPIRED, NEW/PAID -> CANCELLED) pilnuje kasa, a `GuestEntry` po prostu przypisuje `"USED"`, także na rezerwację anulowaną.

```csharp
public sealed class Reservation
{
    public string Status = "NEW";
}
// BoxOffice
public void GuestEntry(Reservation r)
{
    r.Status = "USED";
}
```

Test równoważności zapisuje dziwne zachowanie jako `ZASTANE: ...`: płatność po wygaśnięciu, druga płatność i wejście bez płatności są cicho ignorowane, a gość wchodzi na anulowaną rezerwację.

### Krok 1: Encapsulate Field

**Zmiany:**

1. Publiczne pole `Status` w `Reservation` dostaje nazwę `_status` (Rename, ⇧F6) i staje się prywatne.
2. Powstaje właściwość `Status` z getterem i setterem na tym samym polu (Refactor This ⌃T > Encapsulate Field).
3. Setter przyjmuje dowolny tekst, tak jak wcześniej publiczne pole. Niczego jeszcze nie sprawdzamy. Kod `BoxOffice` nie zmienia się wcale, bo odczyt i zapis właściwości wyglądają tak samo jak odczyt i zapis pola.

**Przed (`Reservation.cs`):**

```csharp
public sealed class Reservation
{
    public string Status = "NEW";
}
```

**Po (`Reservation.cs`):**

```csharp
public sealed class Reservation
{
    private string _status = "NEW";

    public string Status
    {
        get => _status;
        set => _status = value;
    }
}
```

(w klasie `BoxOffice` zmienia się tylko komentarz; jej kod jest pokazany w kroku 2 jako stan "Przed")

**Uruchom:** `scripts/warsztat.sh --lang cs test m4/s10` - 29 testów zielonych, także `StartFieldIsPublicFromStep1ItIsNot`.
**Co powiedzieć:** trywialne akcesory na tym samym polu to czysta refaktoryzacja, bo setter przyjmuje wszystko jak wcześniej. Zysk jest taki, że każdy zapis przechodzi teraz przez jedno miejsce. W C# `BoxOffice` nawet się nie zmienił, bo `r.Status = "PAID"` wygląda tak samo dla pola i dla właściwości - dlatego od początku warto wystawiać właściwości, a nie pola.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s10 0 1`

### Krok 2: operacje domenowe zamiast settera

**Zmiany:**

1. Warunek i zmianę statusu z `Pay` w `BoxOffice` przenosimy do `Reservation` jako metodę `Pay()` (Extract Method ⌥⌘M, potem Move Instance Method F6). To samo robimy z `CheckIn`, `Cancel` i `Expire`.
2. Zapis z `GuestEntry` trafia do `Reservation` jako `AdmitGuestWithoutPayment()`. Nazwa mówi wprost, że gość wchodzi bez płatności.
3. `BoxOffice` tylko wywołuje operacje rezerwacji i nie zna już żadnego statusu.
4. Nikt nie używa settera, więc go usuwamy (Remove Setting Method). Właściwość `Status` zostaje tylko do odczytu.
5. Warunki przepisujemy dokładnie, więc niedozwolona operacja nadal jest po cichu ignorowana.

**Przed (`BoxOffice.cs`):**

```csharp
public sealed class BoxOffice
{
    public void Pay(Reservation r)
    {
        if (r.Status == "NEW")
        {
            r.Status = "PAID";
        }
    }

    public void CheckIn(Reservation r)
    {
        if (r.Status == "PAID")
        {
            r.Status = "USED";
        }
    }

    public void Cancel(Reservation r)
    {
        if (r.Status == "NEW" || r.Status == "PAID")
        {
            r.Status = "CANCELLED";
        }
    }

    public void Expire(Reservation r)
    {
        if (r.Status == "NEW")
        {
            r.Status = "EXPIRED";
        }
    }

    /// <summary>Wejście gościa kierownika - "na skróty", bez płatności i bez sprawdzania statusu.</summary>
    public void GuestEntry(Reservation r)
    {
        r.Status = "USED";
    }
}
```

**Przed (`Reservation.cs`):**

```csharp
public sealed class Reservation
{
    private string _status = "NEW";

    public string Status
    {
        get => _status;
        set => _status = value;
    }
}
```

**Po (`Reservation.cs`):**

```csharp
public sealed class Reservation
{
    private string _status = "NEW";

    public string Status => _status;

    public void Pay()
    {
        if (_status == "NEW")
        {
            _status = "PAID";
        }
    }

    public void CheckIn()
    {
        if (_status == "PAID")
        {
            _status = "USED";
        }
    }

    public void Cancel()
    {
        if (_status == "NEW" || _status == "PAID")
        {
            _status = "CANCELLED";
        }
    }

    public void Expire()
    {
        if (_status == "NEW")
        {
            _status = "EXPIRED";
        }
    }

    public void AdmitGuestWithoutPayment()
    {
        _status = "USED";
    }
}
```

**Po (`BoxOffice.cs`):**

```csharp
public sealed class BoxOffice
{
    public void Pay(Reservation r)
    {
        r.Pay();
    }

    public void CheckIn(Reservation r)
    {
        r.CheckIn();
    }

    public void Cancel(Reservation r)
    {
        r.Cancel();
    }

    public void Expire(Reservation r)
    {
        r.Expire();
    }

    public void GuestEntry(Reservation r)
    {
        r.AdmitGuestWithoutPayment();
    }
}
```

**Uruchom:** test zielony, bo warunki przepisaliśmy 1:1.
**Co powiedzieć:** `Pay()` komunikuje dozwoloną zmianę lepiej niż `Status = "PAID"`. Obejście z `GuestEntry` ma teraz uczciwą nazwę i jest widoczne w API, a nie ukryte w przypisaniu.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s10 1 2`

### Krok 3: niezmiennik w operacjach (świadoma zmiana zachowania)

**Zmiany:**

1. Powstaje prywatna metoda `MoveTo`, która dostaje status docelowy i listę statusów, z których przejście jest dozwolone. Piszemy ją ręcznie.
2. Gdy bieżącego statusu nie ma na liście, `MoveTo` rzuca `InvalidOperationException`. Wcześniej taka operacja po prostu nic nie robiła.
3. Wszystkie operacje, od `Pay` do `AdmitGuestWithoutPayment`, wywołują tylko `MoveTo` ze swoją regułą.
4. `AdmitGuestWithoutPayment` wpuszcza teraz gościa tylko na rezerwację NEW albo PAID. Wcześniej wpuszczała na każdą, także anulowaną.

**Przed (`Reservation.cs`, operacje):**

```csharp
public void Pay()
{
    if (_status == "NEW")
    {
        _status = "PAID";
    }
}

public void CheckIn()
{
    if (_status == "PAID")
    {
        _status = "USED";
    }
}

public void Cancel()
{
    if (_status == "NEW" || _status == "PAID")
    {
        _status = "CANCELLED";
    }
}

public void Expire()
{
    if (_status == "NEW")
    {
        _status = "EXPIRED";
    }
}

public void AdmitGuestWithoutPayment()
{
    _status = "USED";
}
```

**Po (`Reservation.cs`, operacje i nowa metoda `MoveTo`):**

```csharp
public void Pay()
{
    MoveTo("PAID", "NEW");
}

public void CheckIn()
{
    MoveTo("USED", "PAID");
}

public void Cancel()
{
    MoveTo("CANCELLED", "NEW", "PAID");
}

public void Expire()
{
    MoveTo("EXPIRED", "NEW");
}

public void AdmitGuestWithoutPayment()
{
    MoveTo("USED", "NEW", "PAID");
}

private void MoveTo(string target, params string[] allowedFrom)
{
    foreach (var allowed in allowedFrom)
    {
        if (_status == allowed)
        {
            _status = target;
            return;
        }
    }
    throw new InvalidOperationException("Niedozwolone przejscie " + _status + " -> " + target);
}
```

(pole `_status` i właściwość `Status` oraz kod `BoxOffice` bez zmian)

**Uruchom:** test zielony, ale dla `Step3` z **innymi oczekiwaniami** (`Step3RejectsIllegalTransitions`): dozwolone ścieżki bez zmian, a przypadki `ZASTANE` kończą się `BLAD`.
**Co powiedzieć:** to już nie jest refaktoryzacja. Zmieniają się akceptowane operacje i wyjątki, więc to osobny commit z wymaganiem od biznesu. Hermetyzacja z kroków 1-2 sprawiła, że ta zmiana dotyczy jednej klasy.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s10 2 3`

### Rozwiązanie i uzasadnienie

`Step2` to koniec refaktoryzacji: pole prywatne, operacje domenowe i identyczne zachowanie. `Step3` to zatwierdzona zmiana kontraktu, którą test opisuje osobno. Kolejność ma znaczenie: najpierw hermetyzacja bez zmiany zachowania, potem reguła.

### Pułapki

- Walidacja dodana razem z getterem i setterem w jednym commicie. Nie da się wtedy odróżnić refaktoryzacji od zmiany zachowania.
- Setter, który zostaje "na wszelki wypadek" (także `private set` używany z wielu metod albo `init`, który pozwala ustawić dowolny status przy tworzeniu). Wtedy niezmiennik da się obejść tak samo jak przez publiczne pole.
- Pole `volatile` albo chronione blokadą. Semantyka pamięci nie przechodzi sama na właściwość.
- Zamiana pola na właściwość zmienia kontrakt binarny i refleksyjny: klient skompilowany z innym assembly, `GetField(...)`, a także serializatory, które domyślnie widzą tylko właściwości albo tylko pola.
- Frameworki, które zapisują pole refleksją (EF Core z mapowaniem na pole, deserializacja) i omijają operacje domenowe.

### Pytanie do sali

Kto w waszej organizacji decyduje, że "gość na anulowaną rezerwację" to błąd, a nie funkcja? Jak test ma to zapisać, zanim decyzja zapadnie?

## Scena s11. Encapsulate Collection - trzy kontrakty listy miejsc

**Temat ze slajdów:** 4.8. Hermetyzacja kolekcji (Encapsulate Collection)
**Namespace:** `Training.Workshop.M4.S11EncapsulateCollection` · **Test:** `scripts/warsztat.sh --lang cs test m4/s11`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `Booking.Seats` to publiczna, mutowalna lista i każdy może zmienić miejsca z pominięciem właściciela. Przenosimy dodawanie i usuwanie do `Booking`, a potem zmieniamy właściwość na niemodyfikowalny widok i wreszcie na migawkę.

**Zasada:** Encapsulate Collection oddaje właścicielowi kontrolę nad członkostwem: odczyt przez kontrakt, zmiana przez `Add`/`Remove` lub polecenia. Widok (`AsReadOnly()`) i migawka (`ToImmutableList()`) to dwa różne kontrakty, bo tylko widok pokazuje późniejsze zmiany. Niemodyfikowalność nie chroni wnętrza elementów i nie daje bezpieczeństwa wątkowego.

**Efekt:** Kasa działa tak samo na każdym etapie, ale kroki 2 i 3 świadomie zmieniają kontrakt właściwości: klient nie może już modyfikować listy, a po kroku 3 nie widzi późniejszych zmian. Wybór między widokiem a migawką zależy od tego, czego potrzebują klienci.

**Różnica względem Javy:** `Collections.unmodifiableList` to w C# `_seats.AsReadOnly()` (żywy widok `ReadOnlyCollection<T>`), a `List.copyOf` to `_seats.ToImmutableList()` (migawka z `System.Collections.Immutable`). Od kroku 2 właściwość ma typ `IReadOnlyList<Seat>`, więc kompilator już blokuje `Add`. Test kontraktu sprawdza modyfikację przez rzutowanie na `ICollection<Seat>` (`NotSupportedException`), co pokazuje, że sam typ `IReadOnlyList` nad `List<T>` nie wystarczy: rzutowanie by przeszło i klient zmieniłby listę właściciela. Dlatego widok i migawka to opakowania. Świadomie nie użyto `.ToList()` jako migawki - to też kopia, ale po rzutowaniu klient mógłby ją zmieniać.

### Co widzimy

`Booking.Seats` to publiczna, mutowalna lista. `readonly` blokuje tylko przypisanie, więc każdy może dodać, usunąć albo wyczyścić miejsca z pominięciem właściciela.

```csharp
public readonly List<Seat> Seats = [];
// SeatDesk
booking.Seats.Add(seat);
booking.Seats.Remove(seat);
```

### Krok 1: operacje w właścicielu, właściwość bez zmiany kontraktu

**Zmiany:**

1. Publiczne pole `Seats` w `Booking` dostaje nazwę `_seats` (Rename, ⇧F6) i staje się prywatne. Do odczytu powstaje właściwość `Seats` (Refactor This ⌃T > Encapsulate Field). Zwraca **tę samą** listę, więc jej kontrakt jest taki jak publicznego pola.
2. `Booking` dostaje metody `AddSeat` i `RemoveSeat`. Powstają z kodu `SeatDesk` (Extract Method ⌥⌘M, potem Move Instance Method F6).
3. `SeatDesk` wywołuje te dwie operacje i nie dotyka już listy.
4. Pętla w `Total` czyta teraz prywatne pole `_seats`.

**Przed (`Booking.cs`, pole `Seats` i metoda `Total`):**

```csharp
public readonly List<Seat> Seats = [];

public decimal Total()
{
    decimal total = 0.00m;
    foreach (var seat in Seats)
    {
        total = total + (seat.Row >= 10 ? Price2D + VipSurcharge : Price2D);
    }
    return total;
}
```

**Przed (`SeatDesk.cs`):**

```csharp
public sealed class SeatDesk
{
    public void Select(Booking booking, Seat seat)
    {
        booking.Seats.Add(seat);
    }

    public void Release(Booking booking, Seat seat)
    {
        booking.Seats.Remove(seat);
    }
}
```

**Po (`Booking.cs`, pole, właściwość, nowe metody i metoda `Total`):**

```csharp
private readonly List<Seat> _seats = [];

/// <summary>Przejściowo: żywa, MODYFIKOWALNA lista - dokładnie to, co dawało publiczne pole.</summary>
public List<Seat> Seats => _seats;

public void AddSeat(Seat seat)
{
    _seats.Add(seat);
}

public void RemoveSeat(Seat seat)
{
    _seats.Remove(seat);
}

public decimal Total()
{
    decimal total = 0.00m;
    foreach (var seat in _seats)
    {
        total = total + (seat.Row >= 10 ? Price2D + VipSurcharge : Price2D);
    }
    return total;
}
```

**Po (`SeatDesk.cs`):**

```csharp
public sealed class SeatDesk
{
    public void Select(Booking booking, Seat seat)
    {
        booking.AddSeat(seat);
    }

    public void Release(Booking booking, Seat seat)
    {
        booking.RemoveSeat(seat);
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m4/s11` - 16 testów zielonych, `Step1GetterStillReturnsTheSameAlias`: klient zmienia tak, widzi zmiany tak.
**Co powiedzieć:** to faza przejściowa, która nadal jest czystą refaktoryzacją. Klient, który jeszcze modyfikuje listę przez właściwość, działa jak wcześniej, a my migrujemy klientów po kolei.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s11 0 1`

### Krok 2: niemodyfikowalny widok

**Zmiany:**

1. Właściwość `Seats` zwraca `_seats.AsReadOnly()`, czyli widok tylko do odczytu na tę samą listę. Próba zmiany listy po rzutowaniu rzuca `NotSupportedException`.
2. Typ właściwości zmienia się z `List<Seat>` na `IReadOnlyList<Seat>`, więc kompilator od razu pokaże każdego klienta, który jeszcze wywołuje `Seats.Add(...)`.
3. Pole `_seats` i metody `AddSeat` oraz `RemoveSeat` zostają bez zmian, bo właściciel nadal modyfikuje swoją listę bezpośrednio.

**Przed (`Booking.cs`, pole i właściwość):**

```csharp
private readonly List<Seat> _seats = [];

/// <summary>Przejściowo: żywa, MODYFIKOWALNA lista - dokładnie to, co dawało publiczne pole.</summary>
public List<Seat> Seats => _seats;
```

**Po (`Booking.cs`, pole i właściwość):**

```csharp
private readonly List<Seat> _seats = [];

/// <summary>Żywy widok tylko do odczytu.</summary>
public IReadOnlyList<Seat> Seats => _seats.AsReadOnly();
```

(reszta klasy `Booking` i klasa `SeatDesk` bez zmian)

**Uruchom:** test równoważności zielony (kasa używa już `AddSeat`/`RemoveSeat`). `S11CollectionContractTest` (`Step2AsReadOnlyIsAReadOnlyLiveView`): klient zmienia nie, widzi zmiany tak.
**Co powiedzieć:** to pierwsza **zmiana kontraktu** właściwości. Jest bezpieczna dopiero wtedy, gdy żaden klient nie modyfikuje listy przez właściwość. Widok jest żywy, więc wcześniej pobrana lista pokaże miejsca dodane później.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s11 1 2`

### Krok 3: migawka

**Zmiany:**

1. Właściwość `Seats` zwraca `_seats.ToImmutableList()`, czyli niemodyfikowalną kopię listy z chwili wywołania. Metoda pochodzi z przestrzeni nazw `System.Collections.Immutable`, więc dochodzi `using`.
2. Lista pobrana wcześniej nie pokaże miejsc dodanych później. W kroku 2 by je pokazała.

**Przed (`Booking.cs`, pole i właściwość):**

```csharp
private readonly List<Seat> _seats = [];

/// <summary>Żywy widok tylko do odczytu.</summary>
public IReadOnlyList<Seat> Seats => _seats.AsReadOnly();
```

**Po (`Booking.cs`, pole i właściwość):**

```csharp
private readonly List<Seat> _seats = [];

/// <summary>Niemodyfikowalna kopia z chwili wywołania.</summary>
public IReadOnlyList<Seat> Seats => _seats.ToImmutableList();
```

(reszta klasy `Booking` i klasa `SeatDesk` bez zmian)

**Uruchom:** test równoważności zielony. `S11CollectionContractTest` (`Step3ToImmutableListIsASnapshot`): klient zmienia nie, widzi zmiany nie.
**Co powiedzieć:** widok czy migawka to decyzja o kontrakcie, a nie szczegół implementacji. Klient, który trzymał listę i liczył, że "sama się odświeży", po tym kroku widzi stare dane.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s11 2 3`

### Rozwiązanie i uzasadnienie

Tabela ze slajdu jako test:

| Wariant | Klient zmienia | Widzi późniejsze zmiany |
|---|:---:|:---:|
| `Start` (publiczne pole) | tak | tak |
| `Step1` (właściwość na tym samym polu) | tak | tak |
| `Step2` (`AsReadOnly()`) | nie | tak |
| `Step3` (`ToImmutableList()`) | nie | nie |

Wszystkie warianty dają ten sam wynik operacji kasy (`S11EquivalenceTest`), a różnią się kontraktem właściwości (`S11CollectionContractTest`). Który wariant jest rozwiązaniem, zależy od klientów: widok, gdy ktoś potrzebuje bieżącego stanu, a migawka, gdy wynik idzie dalej (raport, inny wątek).

### Pułapki

- Niemodyfikowalność blokuje członkostwo, a nie wnętrze elementów. Tu `Seat` jest niezmiennym rekordem, więc to wystarcza. Przy mutowalnych elementach nie wystarczy.
- Sam typ `IReadOnlyList<T>` to obietnica, a nie ochrona: zwrócenie `_seats` jako `IReadOnlyList<Seat>` pozwala klientowi zrzutować listę z powrotem na `List<Seat>` albo `ICollection<Seat>` i ją zmienić.
- `ToImmutableList()` na liście, która już jest `ImmutableList<T>`, zwraca ten sam obiekt, a `AsReadOnly()` przy każdym wywołaniu tworzy nowe opakowanie - nie opieraj kontraktu na tożsamości. W odróżnieniu od javowego `List.copyOf` migawka w C# przyjmuje elementy `null`.
- Konstruktor przyjmujący listę z zewnątrz bez kopii zachowuje alias do listy klienta.
- Migawka nie daje bezpieczeństwa wątkowego samego właściciela: `ToImmutableList()` w trakcie `Add` z innego wątku może rzucić albo dać niespójny stan.
- Zmiana na zbiór (`HashSet<T>`) "przy okazji" zmienia zachowanie duplikatów. Test ma przypadek z tym samym miejscem dwa razy.

### Pytanie do sali

Który kontrakt wybierzecie dla listy miejsc, którą czyta ekran sali w kasie, a który dla listy wysyłanej w e-mailu z potwierdzeniem?

## Scena s12. Encapsulate Conditional - czy przysługuje zwrot

**Temat ze slajdów:** 4.9. Hermetyzacja warunku (Encapsulate Conditional)
**Namespace:** `Training.Workshop.M4.S12EncapsulateConditional` · **Test:** `scripts/warsztat.sh --lang cs test m4/s12`
**Czas:** ~8 min

### W skrócie

**Co robimy:** Warunek zwrotu w `RefundCalculator.Refund` pyta o status, czas i prefiks promocji zamiast o regułę z regulaminu. Zamykamy kolejne fragmenty w predykaty z nazwami domenowymi, od najmniejszego do warunku gałęzi.

**Zasada:** Encapsulate Conditional zamienia pytanie o implementację na pytanie o znaczenie, czyli wydziela predykat z nazwą z domeny. Krótkie spięcie jest zachowaniem, więc osłona `null` idzie razem z testem, a kolejność warunków się nie zmienia. Nazwa `Is`/`Has` nie gwarantuje, że predykat jest czysty.

**Efekt:** `Refund` czyta się jak regulamin (`IsRefundable`, `CancelledAtLeast24hBefore`), a granica "dokładnie 24 h" jest opisana testem. Wyrażeń celowo nie upraszczamy, bo zamiana `!(a > b)` na `a < b` zgubiłaby ten przypadek.

**Różnica względem Javy:** `!now.plusHours(24).isAfter(start)` to w C# `!(now.AddHours(24) > b.ScreeningStart)` - podwójne zaprzeczenie zostaje celowo, żeby scena miała co zamknąć w nazwie. `startsWith("FREE")` to `StartsWith("FREE", StringComparison.Ordinal)` (bez `Ordinal` porównanie zależałoby od kultury). Kwoty liczy wspólny typ `Money` (`Percent`, `Minus`, `Max`).

### Co widzimy

`RefundCalculator.Refund` liczy zwrot: 100% przy anulowaniu co najmniej 24 h przed seansem, 50% później, 0 po starcie, potrącenie 3.00 (nie poniżej zera). Warunek pyta o implementację, a nie o regułę:

```csharp
if (b.Status == "PAID" && now < b.ScreeningStart
    && !(b.Promo != null && b.Promo.StartsWith("FREE", StringComparison.Ordinal)))
{
    if (!(now.AddHours(24) > b.ScreeningStart))
    {
        amount = b.Tickets;
    }
    else
    {
        amount = b.Tickets.Percent(50);
    }
}
```

### Krok 1: Extract Method dla najmniejszego fragmentu

**Zmiany:**

1. Sprawdzenie kodu promocji wydzielamy z warunku w `Refund` do prywatnej metody `HasFreeTicketPromo` (Extract Method, ⌥⌘M). Zaznaczamy całe wyrażenie w nawiasie, razem z osłoną przed `null`, ale bez negacji.
2. Negacja zostaje w warunku, więc czyta się on "i nie ma promocji na darmowy bilet".

**Przed (`RefundCalculator.cs`, metoda `Refund`):**

```csharp
public Money Refund(Booking b, DateTime now)
{
    Money amount = Money.Zero;
    if (b.Status == "PAID" && now < b.ScreeningStart
        && !(b.Promo != null && b.Promo.StartsWith("FREE", StringComparison.Ordinal)))
    {
        if (!(now.AddHours(24) > b.ScreeningStart))
        {
            amount = b.Tickets;
        }
        else
        {
            amount = b.Tickets.Percent(50);
        }
    }
    return amount.Minus(CancellationFee).Max(Money.Zero);
}
```

**Po (`RefundCalculator.cs`, metoda `Refund`):**

```csharp
public Money Refund(Booking b, DateTime now)
{
    Money amount = Money.Zero;
    if (b.Status == "PAID" && now < b.ScreeningStart && !HasFreeTicketPromo(b))
    {
        if (!(now.AddHours(24) > b.ScreeningStart))
        {
            amount = b.Tickets;
        }
        else
        {
            amount = b.Tickets.Percent(50);
        }
    }
    return amount.Minus(CancellationFee).Max(Money.Zero);
}
```

**Po (`RefundCalculator.cs`, nowa metoda `HasFreeTicketPromo`):**

```csharp
private static bool HasFreeTicketPromo(Booking b)
{
    return b.Promo != null && b.Promo.StartsWith("FREE", StringComparison.Ordinal);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m4/s12` - 28 testów zielonych.
**Co powiedzieć:** osłona `!= null` idzie razem z testem prefiksu. Krótkie spięcie jest zachowaniem, co sprawdza przypadek z `Promo = null`.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s12 0 1`

### Krok 2: Encapsulate Conditional - cały warunek

**Zmiany:**

1. Cały warunek zewnętrznego `if` wydzielamy do metody `IsRefundable` (Extract Method, ⌥⌘M). Dostaje rezerwację i bieżący czas `now`.
2. Kolejność trzech sprawdzeń (status, czas, promocja) zostaje taka sama.

**Przed (`RefundCalculator.cs`, metoda `Refund`):**

```csharp
public Money Refund(Booking b, DateTime now)
{
    Money amount = Money.Zero;
    if (b.Status == "PAID" && now < b.ScreeningStart && !HasFreeTicketPromo(b))
    {
        if (!(now.AddHours(24) > b.ScreeningStart))
        {
            amount = b.Tickets;
        }
        else
        {
            amount = b.Tickets.Percent(50);
        }
    }
    return amount.Minus(CancellationFee).Max(Money.Zero);
}
```

**Po (`RefundCalculator.cs`, metoda `Refund`):**

```csharp
public Money Refund(Booking b, DateTime now)
{
    Money amount = Money.Zero;
    if (IsRefundable(b, now))
    {
        if (!(now.AddHours(24) > b.ScreeningStart))
        {
            amount = b.Tickets;
        }
        else
        {
            amount = b.Tickets.Percent(50);
        }
    }
    return amount.Minus(CancellationFee).Max(Money.Zero);
}
```

**Po (`RefundCalculator.cs`, nowa metoda `IsRefundable`):**

```csharp
private static bool IsRefundable(Booking b, DateTime now)
{
    return b.Status == "PAID" && now < b.ScreeningStart && !HasFreeTicketPromo(b);
}
```

(metoda `HasFreeTicketPromo` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** `if` pyta teraz o regułę z regulaminu, a szczegóły (status, czas, promocja) mieszkają w jednym miejscu. Kolejność warunków w `&&` jest taka sama, więc wyjątki i krótkie spięcie też są te same.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s12 1 2`

### Krok 3: Encapsulate Conditional dla gałęzi

**Zmiany:**

1. Warunek wewnętrznego `if`, czyli `!(now.AddHours(24) > b.ScreeningStart)`, wydzielamy do metody `CancelledAtLeast24hBefore` (Extract Method, ⌥⌘M).
2. Wyrażenie przenosimy bez żadnego uproszczenia, razem z zaprzeczeniem, żeby przypadek "dokładnie 24 godziny" dalej dawał pełny zwrot.

**Przed (`RefundCalculator.cs`, metoda `Refund`):**

```csharp
public Money Refund(Booking b, DateTime now)
{
    Money amount = Money.Zero;
    if (IsRefundable(b, now))
    {
        if (!(now.AddHours(24) > b.ScreeningStart))
        {
            amount = b.Tickets;
        }
        else
        {
            amount = b.Tickets.Percent(50);
        }
    }
    return amount.Minus(CancellationFee).Max(Money.Zero);
}
```

**Po (`RefundCalculator.cs`, metoda `Refund`):**

```csharp
public Money Refund(Booking b, DateTime now)
{
    Money amount = Money.Zero;
    if (IsRefundable(b, now))
    {
        if (CancelledAtLeast24hBefore(b, now))
        {
            amount = b.Tickets;
        }
        else
        {
            amount = b.Tickets.Percent(50);
        }
    }
    return amount.Minus(CancellationFee).Max(Money.Zero);
}
```

**Po (`RefundCalculator.cs`, nowa metoda `CancelledAtLeast24hBefore`):**

```csharp
private static bool CancelledAtLeast24hBefore(Booking b, DateTime now)
{
    return !(now.AddHours(24) > b.ScreeningStart);
}
```

(metody `HasFreeTicketPromo` i `IsRefundable` bez zmian)

**Uruchom:** test zielony, także przypadek "dokładnie 24 h przed" (100%) i "24 h minus minuta" (50%).
**Co powiedzieć:** podwójne zaprzeczenie zamknęliśmy w nazwie. Granicę (`>=` 24 h) opisuje test, więc nikt jej nie "poprawi" przy okazji uproszczenia wyrażenia.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m4/s12 2 3`

### Rozwiązanie i uzasadnienie

`Step3/RefundCalculator`: metoda publiczna czyta się jak regulamin (czy przysługuje zwrot, czy anulowano co najmniej 24 h przed), a predykaty mają nazwy z domeny. Test obejmuje granice czasu, statusy, promocje, `null` i dolną granicę kwoty.

### Pułapki

- Uproszczenie `!(now.AddHours(24) > start)` do `now.AddHours(24) < start` gubi przypadek "dokładnie 24 h". Poprawna negacja to `<=` - Rider ją zaproponuje (akcja kontekstowa ⌥⏎ na `!`), ale ręczne "uproszczenie" łatwo zrobić źle.
- Obliczenie prawej strony osłony wcześniej (np. `bool free = b.Promo.StartsWith("FREE", ...)` przed sprawdzeniem `null`). W C# z włączonymi nullable reference types kompilator ostrzeże (`CS8602`), ale ostrzeżenie to nie błąd, a `!` je ucisza.
- Nazwa `Is`/`Has` nie gwarantuje czystości. Predykat z efektem ubocznym (log, licznik, zapytanie do bazy) po ekstrakcji może zostać wywołany w innym miejscu albo inną liczbę razy.
- Przeniesienie predykatu do `Booking` jako następny krok ma sens, ale wymaga `TimeProvider` albo `now` jako parametru, bo sam rekord nie zna bieżącej chwili.

### Pytanie do sali

Czy `IsRefundable` powinno trafić do `Booking`? Co wtedy z parametrem `now`?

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

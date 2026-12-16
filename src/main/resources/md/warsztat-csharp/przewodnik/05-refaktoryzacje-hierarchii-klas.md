# Moduł 5. Refaktoryzacje hierarchii klas - warsztat CineLegacy (C#): przewodnik prowadzącego

Szesnaście małych scen w domenie kina CineLegacy pokazuje każdy ruch z modułu 5: Pull Up / Push Down, Extract Superclass / Subclass / Interface, Collapse Hierarchy, kompozycję zamiast dziedziczenia, a także semantykę C# i CLR, która sprawia, że te ruchy bywają niebezpieczne (przeciążenia, ukrywanie pól, konstruktory, generyki i refleksja, hierarchie zamknięte, zgodność binarna, serializacja, proxy). Każda scena ma katalog (namespace) `Start` (na nim pracujesz na żywo), kompletne snapshoty `StepN` i testy, które po każdym kroku mają być zielone.

Kod portu C# leży w `csharp/src/Training.Workshop/M5/SNN.../{Start,Step1,...}`, testy (xUnit) w `csharp/tests/Training.Workshop.Tests/M5/SNN.../`. Wspólne konwencje portu: gettery Javy (`title()`, `seat()`, `basePrice()`) to właściwości (`Title`, `Seat`, `BasePrice`), a metody liczące i nadpisywane (`Price()`, `Label()`, `Describe()`) zostały metodami. W C# metody **domyślnie nie są wirtualne**: tam, gdzie Java po prostu nadpisuje metodę bazy, baza ma w C# jawne `virtual` albo `abstract`, podklasa obowiązkowe `override`, a javowe `final` na metodzie to zwykła metoda niewirtualna. Ukrycie członka bazy wymaga słowa `new` - bez niego kompilator daje ostrzeżenie CS0108/CS0114, a projekt ma `TreatWarningsAsErrors`, więc to błąd. Tam, gdzie scena w porcie działa inaczej niż w Javie, akapit **Różnica względem Javy** mówi, co i dlaczego.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh --lang cs list m5              # sceny i kroki modułu 5
scripts/warsztat.sh --lang cs test m5/s01          # testy jednej sceny
scripts/warsztat.sh --lang cs test m5              # wszystkie sceny modułu (238 testów)
scripts/warsztat.sh --lang cs diff m5/s01 0 1      # co zmienia krok 1 względem Start
scripts/warsztat.sh --lang cs diff m5/s01 0 1 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh --lang cs jump m5/s01 2        # nie zdążyłeś? Start = snapshot Step2
scripts/warsztat.sh --lang cs next m5/s01          # następny krok do Start + podsumowanie zmian
scripts/warsztat.sh next                           # kolejny krok tej samej sceny (język i scena zapamiętane)
scripts/warsztat.sh prev                           # krok wstecz
scripts/warsztat.sh status                         # który krok jest teraz w Start
scripts/warsztat.sh --lang cs reset m5/s01         # przywraca Start z repozytorium
```

- Zasada: **jeden krok - jeden test - jedno zdanie komentarza**. Po każdym ruchu w Rider uruchamiasz test sceny (ikona w gutterze przy klasie testu albo okno Unit Tests), zanim cokolwiek powiesz.
- **Krok po kroku bez numerów:** `scripts/warsztat.sh --lang cs next m5/sNN` wstawia do `Start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `Start`. Skrypt pamięta język i ostatnią scenę, więc potem wystarczy samo `next`. Ręczne zmiany w `Start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- Test `SNNEquivalenceTest` sprawdza, że Start i wszystkie kroki zachowują się tak samo. `SNNSolutionTest` pokazuje to, czego równoważność nie widzi: typ deklarujący członka, klasę runtime, pułapkę semantyki, zgodność binarną.
- Sceny o pułapkach (s08-s11, s13) mają w `SNNSolutionTest` testy o nazwie `Start...`, które **dokumentują pułapkę w Start**. Gdy naprawisz Start na żywo, te testy zrobią się czerwone - to jest dowód, że pułapka zniknęła. Powiedz to sali przed pierwszym krokiem. `reset` przywraca stan wyjściowy.
- Pozostałe testy strukturalne sprawdzają snapshoty `StepN`, więc praca na `Start` ich nie psuje.
- Kilka scen (s13, s15, s16) kompiluje w teście kod w pamięci przez Roslyn i ładuje go w osobnym `AssemblyLoadContext` - to odpowiednik `javax.tools` i `URLClassLoader` z wersji Java. Pomocnicze klasy leżą w `tests/Training.Workshop.Tests/M5/Tooling` (`InMemoryAssembly`, `SceneSources`) i nie są sceną.
- Scena s11 w C# kompiluje się **bez** ostrzeżenia: kompilator C# nie ma odpowiednika javowego `-Xlint:this-escape`. Najbliższy jest analizator CA2214 ("nie wołaj metod nadpisywalnych w konstruktorach"), wspomniany w komentarzu kodu, ale niewłączony w buildzie.
- Skróty w Rider (keymap macOS w stylu IntelliJ): ⌃T Refactor This (menu wszystkich refaktoryzacji w miejscu kursora, tam są m.in. Pull Members Up, Push Members Down, Extract Superclass, Extract Interface, Extract Class, Safe Delete), ⇧F6 Rename, ⌥⌘M Extract Method, ⌥⌘V Introduce Variable, ⌥⌘N Inline, F6 Move, ⌘F6 Change Signature, ⌘⌦ Safe Delete, ⌘N Generate (konstruktory, Overriding Members, Delegating Members, Equality Members), ⌥⏎ akcje kontekstowe i quick fixy.

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Namespace | Czas |
| --- | --- | --- | --- | --- |
| s01 | 5.1. Przeniesienie metody w górę (Pull Up Method) | 3 | `M5.S01PullUpMethod` | ~12 min |
| s02 | 5.1. Przeniesienie pola w górę (Pull Up Field) | 3 | `M5.S02PullUpField` | ~10 min |
| s03 | 5.2. Przeniesienie w dół (Push Down Method / Field) | 3 | `M5.S03PushDown` | ~12 min |
| s04 | 5.3. Wyodrębnienie klasy bazowej (Extract Superclass) | 3 | `M5.S04ExtractSuperclass` | ~15 min |
| s05 | 5.4. Wyodrębnienie podklasy (Extract Subclass) | 4 | `M5.S05ExtractSubclass` | ~15 min |
| s06 | 5.5. Wyodrębnienie interfejsu (Extract Interface) | 3 | `M5.S06ExtractInterface` | ~12 min |
| s07 | 5.6. Spłaszczenie hierarchii (Collapse Hierarchy) | 3 | `M5.S07CollapseHierarchy` | ~8 min |
| s08 | 5.7. Kompozycja zamiast dziedziczenia (Replace Inheritance with Composition) | 2 | `M5.S08Composition` | ~12 min |
| s09 | 5. Pułapki języka: kto wybiera metodę i kiedy | 2 | `M5.S09Overloading` | ~10 min |
| s10 | 5. Pułapki języka: kto wybiera metodę i kiedy | 2 | `M5.S10FieldHiding` | ~8 min |
| s11 | 5. Pułapki języka: konstruktor i zamknięta hierarchia | 2 | `M5.S11ConstructorCall` | ~8 min |
| s12 | 5. Pułapki języka: konstruktor i zamknięta hierarchia | 2 | `M5.S12BridgeMethods` | ~10 min |
| s13 | 5. Pułapki języka: konstruktor i zamknięta hierarchia | 3 | `M5.S13Sealed` | ~12 min |
| s14 | 5. Dziedziczenie to obietnica, a nie sposób na wspólny kod; 5.7. Kompozycja: co się przy tym zmienia | 2 | `M5.S14Reuse` | ~10 min |
| s15 | 5. Hierarchia bywa formatem danych i publicznym API | 4 | `M5.S15Compatibility` | ~15 min |
| s16 | 5. Hierarchia bywa formatem danych i publicznym API | 3 | `M5.S16SerializationProxy` | ~12 min |

Pełne nazwy namespace zaczynają się od `Training.Workshop.`, katalogi to `csharp/src/Training.Workshop/M5/S01PullUpMethod` itd.

## Scena s01. Pull Up Method - najpierw ujednolicić ciała

**Temat ze slajdów:** 5.1. Przeniesienie metody w górę (Pull Up Method)
**Namespace:** `Training.Workshop.M5.S01PullUpMethod` · **Test:** `scripts/warsztat.sh --lang cs test m5/s01`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Trzy podklasy `Ticket` mają własne `Label()`, różne tekstem, a robiące to samo. Najpierw ujednolicamy ciała, potem wciągamy do bazy abstrakcyjne `Price()` jako punkt rozszerzenia, a na końcu jedno niewirtualne `Label()`.

**Zasada:** Pull Up Method przenosi metodę na najniższy poziom hierarchii, na którym jest prawdziwa dla wszystkich potomków. Porównujemy kontrakty, a nie tekst: identyczne ciało nie gwarantuje tego samego zachowania, a różny tekst może kodować ten sam kontrakt.

**Efekt:** Podklasy zawierają tylko regułę ceny, a `BoxOffice` pracuje na typie bazowym. Kosztem jest niewirtualne `Label()`: bilet z innym formatem etykiety będzie wymagał świadomej zmiany kontraktu bazy.

**Różnica względem Javy:** javowe `final label()` to w C# po prostu metoda bez `virtual` - podklasa nie może jej nadpisać (`override` na niewirtualnej metodzie to błąd CS0506). Test sprawdza to przez `Assert.False(label.IsVirtual)` zamiast `Modifier.isFinal`. `String.format` z wersji Java to `string.Format(CultureInfo.InvariantCulture, ...)`.

### Co widzimy

Trzy bilety (`StandardTicket`, `StudentTicket`, `VipTicket`) mają wspólną nadklasę `Ticket`, ale każdy deklaruje własne `Label()`. Ciała różnią się tekstem, a robią to samo:

```csharp
return Title + ": " + Price();                                                        // StandardTicket
return string.Format(CultureInfo.InvariantCulture, "{0}: {1}", Title, Price());       // StudentTicket
return new StringBuilder(Title).Append(": ").Append(Price()).ToString();              // VipTicket
```

Rider nie przeniesie w górę trzech różnych metod jako jednej. Do tego `Label()` woła `Price()`, którego baza nie zna. Klient `BoxOffice` musi znać konkretne klasy.

### Krok 1: Ujednolicenie ciał metod

**Zmiany:**

1. W klasie `StudentTicket` ciało metody `Label()` z `string.Format(CultureInfo.InvariantCulture, "{0}: {1}", ...)` zastępujemy sklejaniem operatorem `+`, dokładnie takim jak w `StandardTicket`.
2. W klasie `VipTicket` tak samo znika `StringBuilder`, a `Label()` dostaje to samo ciało. Dyrektywy `using` potrzebne starym wersjom też znikają.
3. `StandardTicket`, `Ticket` i `BoxOffice` zostają bez zmian. IDE nie ma na ten ruch automatu: ciało kopiujemy ręcznie i sprawdzamy, że wynik jest ten sam. Tak jest, bo wszystkie wersje zamieniają cenę na tekst przez `Money.ToString()`, a ta metoda formatuje kwotę z `CultureInfo.InvariantCulture`.

**Przed (`StudentTicket.cs`):**

```csharp
public string Label()
{
    return string.Format(CultureInfo.InvariantCulture, "{0}: {1}", Title, Price());
}
```

**Przed (`VipTicket.cs`):**

```csharp
public string Label()
{
    return new StringBuilder(Title).Append(": ").Append(Price()).ToString();
}
```

**Po (`StudentTicket.cs` i `VipTicket.cs` - to samo ciało):**

```csharp
public string Label()
{
    return Title + ": " + Price();
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s01` - 15 testów zielonych.
**Co powiedzieć:** Pull Up wymaga identycznego ciała, więc najpierw robimy z trzech wersji jedną. To osobny, bezpieczny krok, a test pilnuje, że format się nie zmienił.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s01 0 1`

### Krok 2: Pull Up Price() jako metoda abstrakcyjna

**Zmiany:**

1. Do klasy `Ticket` dodajemy deklarację `public abstract Money Price()` (Pull Members Up na `Price()` w `StandardTicket` z opcją **Make abstract**; menu Refactor This ⌃T). Baza obiecuje teraz cenę, ale jej nie liczy.
2. W `StandardTicket`, `StudentTicket` i `VipTicket` metoda `Price()` dostaje słowo `override` (⌥⏎ > "Add 'override' modifier"). Bez niego kompilator zgłosi, że klasa nie implementuje abstrakcyjnego członka i że metoda ukrywa członka bazy. Ciała, czyli reguły ceny, się nie zmieniają.
3. Metoda `Label()` zostaje jeszcze w podklasach, a `BoxOffice` się nie zmienia.

**Przed (`Ticket.cs`):**

```csharp
public abstract class Ticket
{
    protected Ticket(string title, Money basePrice)
    {
        ArgumentNullException.ThrowIfNull(title);
        ArgumentNullException.ThrowIfNull(basePrice);
        Title = title;
        BasePrice = basePrice;
    }

    public string Title { get; }

    public Money BasePrice { get; }
}
```

**Przed (`StandardTicket.cs`):**

```csharp
public Money Price()
{
    return BasePrice;
}
```

**Po (`Ticket.cs`):**

```csharp
public abstract class Ticket
{
    protected Ticket(string title, Money basePrice)
    {
        ArgumentNullException.ThrowIfNull(title);
        ArgumentNullException.ThrowIfNull(basePrice);
        Title = title;
        BasePrice = basePrice;
    }

    public string Title { get; }

    public Money BasePrice { get; }

    public abstract Money Price();
}
```

**Po (`StandardTicket.cs`):**

```csharp
public override Money Price()
{
    return BasePrice;
}
```

(w `StudentTicket` i `VipTicket` zmiana jest taka sama: dochodzi tylko `override` przy `Price()`)

**Uruchom:** test zielony.
**Co powiedzieć:** ciała `Price()` są różne, więc do bazy idzie tylko deklaracja. To punkt rozszerzenia, dzięki któremu wspólne `Label()` będzie mogło zamieszkać w bazie. W C# `override` jest obowiązkowe - kompilator od razu pokazuje, które metody nadpisują bazę.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s01 1 2`

### Krok 3: Pull Up Label() i klient na typie bazowym

**Zmiany:**

1. Metodę `Label()` przenosimy z `StandardTicket` do `Ticket` (Pull Members Up, menu ⌃T).
2. Kopie w `StudentTicket` i `VipTicket` usuwamy (Safe Delete, ⌘⌦). Zostawione ukrywałyby metodę bazy: to ostrzeżenie CS0108, a w tym projekcie błąd.
3. Przy `Label()` w `Ticket` nie dodajemy `virtual`, więc żadna podklasa nie może nadpisać formatu etykiety.
4. W `BoxOffice` wyrażenie `switch` zwraca teraz obiekt typu `Ticket`, a nie gotowy tekst. Wynik trafia do zmiennej `ticket` (Introduce Variable, ⌥⌘V), a `Label()` wołamy raz, na typie bazowym.

**Przed (`Ticket.cs`):**

```csharp
public abstract Money Price();
```

**Przed (`StandardTicket.cs`):**

```csharp
public sealed class StandardTicket : Ticket
{
    public StandardTicket(string title, Money basePrice) : base(title, basePrice)
    {
    }

    public override Money Price()
    {
        return BasePrice;
    }

    public string Label()
    {
        return Title + ": " + Price();
    }
}
```

**Przed (`BoxOffice.cs`):**

```csharp
public string Label(string kind, string title, Money basePrice)
{
    return kind switch
    {
        "STUDENT" => new StudentTicket(title, basePrice).Label(),
        "VIP" => new VipTicket(title, basePrice).Label(),
        _ => new StandardTicket(title, basePrice).Label(),
    };
}
```

**Po (`Ticket.cs`):**

```csharp
public abstract Money Price();

public string Label()
{
    return Title + ": " + Price();
}
```

**Po (`StandardTicket.cs`):**

```csharp
public sealed class StandardTicket : Ticket
{
    public StandardTicket(string title, Money basePrice) : base(title, basePrice)
    {
    }

    public override Money Price()
    {
        return BasePrice;
    }
}
```

**Po (`BoxOffice.cs`):**

```csharp
public string Label(string kind, string title, Money basePrice)
{
    Ticket ticket = kind switch
    {
        "STUDENT" => new StudentTicket(title, basePrice),
        "VIP" => new VipTicket(title, basePrice),
        _ => new StandardTicket(title, basePrice),
    };
    return ticket.Label();
}
```

(`StudentTicket` i `VipTicket` tak samo tracą metodę `Label()` i zachowują tylko konstruktor i `Price()`)

**Uruchom:** test zielony. `S01SolutionTest` sprawdza, że `Label()` jest zadeklarowane tylko w `Ticket` i nie jest wirtualne, a `Price()` jest abstrakcyjne.
**Co powiedzieć:** metoda trafiła na najniższy poziom, na którym jest prawdziwa dla wszystkich potomków. Brak `virtual` (odpowiednik `final`) chroni przed przypadkowym nadpisaniem przez podklasę spoza repozytorium, która miała własne `Label()`: jej `override` się nie skompiluje, a metoda bez `override` dostanie ostrzeżenie o ukryciu, zamiast po cichu zmienić zachowanie.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s01 2 3`

### Rozwiązanie i uzasadnienie

`Step3/Ticket` ma abstrakcyjne `Price()` i niewirtualne `Label()`. Podklasy zawierają tylko to, co naprawdę różne: regułę ceny. Klient tworzy konkretny bilet w jednym miejscu, a dalej pracuje na typie bazowym.

### Pułapki

- Pull Up metody o tej samej sygnaturze, ale innym kontrakcie (np. `Label()` jednej podklasy dodaje walutę). Tekst to nie kontrakt.
- Metoda wciągnięta do bazy, która korzysta z pola dostępnego tylko w jednej podklasie - IDE zaproponuje wtedy `protected` pole albo właściwość "na zapas".
- Zewnętrzna podklasa z metodą o tej samej nazwie: w C# nie staje się nieplanowanym override (bez `override` to ukrycie z ostrzeżeniem CS0108), ale gdy ktoś "naprawi" ostrzeżenie słowem `new`, klient wołający przez typ bazowy dostanie wersję z bazy, a przez typ podklasy - wersję z podklasy.
- Refleksja: `typeof(StudentTicket).GetMethod("Label", BindingFlags.DeclaredOnly | ...)` przestaje ją znajdować po Pull Up (scena s15).

### Pytanie do sali

Czy `Label()` powinno zostać niewirtualne, jeśli za rok pojawi się bilet z etykietą w innym formacie? Co wtedy zrobicie?

## Scena s02. Pull Up Field - to samo znaczenie, typ i cykl życia

**Temat ze slajdów:** 5.1. Przeniesienie pola w górę (Pull Up Field)
**Namespace:** `Training.Workshop.M5.S02PullUpField` · **Test:** `scripts/warsztat.sh --lang cs test m5/s02`
**Czas:** ~10 min

### W skrócie

**Co robimy:** Każdy bilet trzyma miejsce na sali po swojemu: inna nazwa pola, setter zamiast konstruktora, normalizacja w VIP. Wyrównujemy nazwę i cykl życia pól, a dopiero potem przenosimy jedno pole `_seat` do `Ticket`.

**Zasada:** Pull Up Field łączy pola tylko wtedy, gdy mają to samo znaczenie, typ, cykl życia, walidację i moment inicjalizacji. Pole w bazie jest `private` i ustawiane przez `base(...)`, a nie surowe `protected`. Ten sam typ i podobna nazwa to za mało - dlatego `_studentId` zostaje.

**Efekt:** Stan miejsca ma jedno źródło, a normalizacja VIP została w podklasie, która przekazuje bazie gotową wartość. Znika setter, więc miejsce biletu normalnego jest teraz niemutowalne.

**Różnica względem Javy:** setter `setSeat` to w C# właściwość z setterem (`Seat { get; set; }`), a klient używa inicjalizatora obiektu `new StandardTicket { Seat = seat }`. Różnicę cyklu życia widać też w typach: pole ustawiane setterem po konstrukcji jest `string?`, bo do chwili wywołania settera jest `null`. Javowe `final` na polu to `readonly` (test sprawdza `FieldInfo.IsInitOnly`), a pola mają prefiks `_`: `_seat`, `_seatCode`, `_studentId`.

### Co widzimy

Każdy bilet przechowuje miejsce na sali, ale każdy po swojemu: `StandardTicket` ma mutowalne `_seat` ustawiane setterem właściwości, `StudentTicket` ma `_seatCode` z właściwością `SeatCode`, a `VipTicket` normalizuje wartość do wielkich liter. `_studentId` to zupełnie inne pojęcie.

```csharp
_ => new StandardTicket { Seat = seat }.Describe(),   // klient w BoxOffice
```

### Krok 1: Rename _seatCode na _seat

**Zmiany:**

1. W klasie `StudentTicket` pole `_seatCode` dostaje nazwę `_seat` (Rename, ⇧F6). Rider zaproponuje też zmianę nazwy parametru konstruktora - zgódź się.
2. Właściwość `SeatCode` nazywa się teraz `Seat`, tak samo jak w dwóch pozostałych biletach (Rename, ⇧F6). Metoda `Describe()` czyta pole pod nową nazwą.
3. Pole `_studentId` zostaje bez zmian, bo oznacza numer legitymacji, a nie miejsce na sali.

**Przed (`StudentTicket.cs`):**

```csharp
public sealed class StudentTicket : Ticket
{
    private readonly string _seatCode;
    private readonly string? _studentId;

    public StudentTicket(string seatCode, string? studentId)
    {
        _seatCode = seatCode;
        _studentId = studentId;
    }

    public string SeatCode => _seatCode;

    public override string Describe()
    {
        return "STUDENT " + _seatCode + " (legitymacja " + _studentId + ")";
    }
}
```

**Po (`StudentTicket.cs`):**

```csharp
public sealed class StudentTicket : Ticket
{
    private readonly string _seat;
    private readonly string? _studentId;

    public StudentTicket(string seat, string? studentId)
    {
        _seat = seat;
        _studentId = studentId;
    }

    public string Seat => _seat;

    public override string Describe()
    {
        return "STUDENT " + _seat + " (legitymacja " + _studentId + ")";
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s02` - 15 testów zielonych.
**Co powiedzieć:** to samo znaczenie musi mieć tę samą nazwę, inaczej IDE nie połączy pól. Rename jest bezpieczny, bo nikt spoza klasy nie używał `SeatCode`.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s02 0 1`

### Krok 2: Ujednolicenie cyklu życia (konstruktor zamiast settera)

**Zmiany:**

1. W klasie `StandardTicket` dodajemy konstruktor `StandardTicket(string seat)` (Generate > Constructor, ⌘N). Pole `_seat` oznaczamy jako `readonly` i zmieniamy jego typ ze `string?` na `string`, bo od chwili utworzenia biletu zawsze ma wartość. Robimy to ręcznie, bo Introduce Parameter (⌥⌘P) nie pomoże przy setterze.
2. Właściwość `Seat` traci setter i zostaje tylko do odczytu: `Seat => _seat`. Kompilator wskaże jedyne użycie settera, w `BoxOffice`.
3. W `BoxOffice` inicjalizator obiektu `new StandardTicket { Seat = seat }` zastępujemy wywołaniem konstruktora `new StandardTicket(seat)`.

**Przed (`StandardTicket.cs`):**

```csharp
public sealed class StandardTicket : Ticket
{
    private string? _seat;

    public string? Seat
    {
        get => _seat;
        set => _seat = value;
    }

    public override string Describe()
    {
        return "NORMAL " + _seat;
    }
}
```

**Przed (`BoxOffice.cs`):**

```csharp
public string Describe(string kind, string seat, string? studentId)
{
    return kind switch
    {
        "STUDENT" => new StudentTicket(seat, studentId).Describe(),
        "VIP" => new VipTicket(seat).Describe(),
        _ => new StandardTicket { Seat = seat }.Describe(),
    };
}
```

**Po (`StandardTicket.cs`):**

```csharp
public sealed class StandardTicket : Ticket
{
    private readonly string _seat;

    public StandardTicket(string seat)
    {
        _seat = seat;
    }

    public string Seat => _seat;

    public override string Describe()
    {
        return "NORMAL " + _seat;
    }
}
```

**Po (`BoxOffice.cs`):**

```csharp
public string Describe(string kind, string seat, string? studentId)
{
    return kind switch
    {
        "STUDENT" => new StudentTicket(seat, studentId).Describe(),
        "VIP" => new VipTicket(seat).Describe(),
        _ => new StandardTicket(seat).Describe(),
    };
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** pole mutowalne i pole `readonly` to dwa różne cykle życia - w C# widać to nawet w typie (`string?` kontra `string`). Gdybyśmy wciągnęli je do bazy teraz, jeden z biletów zmieniłby semantykę. Dopiero po tym kroku trzy pola mają ten sam typ, znaczenie, walidację i moment inicjalizacji.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s02 1 2`

### Krok 3: Pull Up Field _seat i właściwości Seat

**Zmiany:**

1. Pole `_seat` i właściwość `Seat` przenosimy ze `StandardTicket` do `Ticket` (Pull Members Up, menu ⌃T). Duplikaty w `StudentTicket` i `VipTicket` usuwamy (Safe Delete, ⌘⌦), bo zostawione ukryłyby członków bazy (scena s10).
2. W `Ticket` dodajemy konstruktor `protected Ticket(string seat)` (Generate > Constructor, ⌘N), a pole zostawiamy jako `private readonly`.
3. Konstruktory podklas zamiast przypisywać pole wołają `base(seat)`. `VipTicket` woła `base(seat.ToUpperInvariant())`, więc normalizacja do wielkich liter zostaje w podklasie.
4. Metody `Describe()` czytają miejsce przez odziedziczoną właściwość `Seat`, bo prywatnego pola bazy nie widzą. Pole `_studentId` zostaje w `StudentTicket`.

**Przed (`Ticket.cs`):**

```csharp
public abstract class Ticket
{
    public abstract string Describe();
}
```

**Przed (`StandardTicket.cs`):**

```csharp
public sealed class StandardTicket : Ticket
{
    private readonly string _seat;

    public StandardTicket(string seat)
    {
        _seat = seat;
    }

    public string Seat => _seat;

    public override string Describe()
    {
        return "NORMAL " + _seat;
    }
}
```

**Przed (`StudentTicket.cs`):**

```csharp
public sealed class StudentTicket : Ticket
{
    private readonly string _seat;
    private readonly string? _studentId;

    public StudentTicket(string seat, string? studentId)
    {
        _seat = seat;
        _studentId = studentId;
    }

    public string Seat => _seat;

    public override string Describe()
    {
        return "STUDENT " + _seat + " (legitymacja " + _studentId + ")";
    }
}
```

**Przed (`VipTicket.cs`):**

```csharp
public sealed class VipTicket : Ticket
{
    private readonly string _seat;

    public VipTicket(string seat)
    {
        _seat = seat.ToUpperInvariant();
    }

    public string Seat => _seat;

    public override string Describe()
    {
        return "VIP " + _seat;
    }
}
```

**Po (`Ticket.cs`):**

```csharp
public abstract class Ticket
{
    private readonly string _seat;

    protected Ticket(string seat)
    {
        _seat = seat;
    }

    public string Seat => _seat;

    public abstract string Describe();
}
```

**Po (`StandardTicket.cs`):**

```csharp
public sealed class StandardTicket : Ticket
{
    public StandardTicket(string seat) : base(seat)
    {
    }

    public override string Describe()
    {
        return "NORMAL " + Seat;
    }
}
```

**Po (`StudentTicket.cs`):**

```csharp
public sealed class StudentTicket : Ticket
{
    private readonly string? _studentId;

    public StudentTicket(string seat, string? studentId) : base(seat)
    {
        _studentId = studentId;
    }

    public override string Describe()
    {
        return "STUDENT " + Seat + " (legitymacja " + _studentId + ")";
    }
}
```

**Po (`VipTicket.cs`):**

```csharp
public sealed class VipTicket : Ticket
{
    public VipTicket(string seat) : base(seat.ToUpperInvariant())
    {
    }

    public override string Describe()
    {
        return "VIP " + Seat;
    }
}
```

**Uruchom:** test zielony. `S02SolutionTest` sprawdza, że pole jest `private readonly` w `Ticket`, a `_studentId` zostało w `StudentTicket`.
**Co powiedzieć:** pole w bazie jest prywatne i ustawiane przez `base(...)`, nie `protected`. Reguła normalizacji VIP została w podklasie - baza dostaje już gotową wartość.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s02 2 3`

### Rozwiązanie i uzasadnienie

Jedno źródło stanu miejsca, bez surowego `protected`. Pola o innym znaczeniu (`_studentId`) nie są przenoszone tylko dlatego, że mają ten sam typ.

### Pułapki

- Pull Members Up potrafi zostawić pole z dostępem `protected`, żeby podklasy dalej się kompilowały. Zmień na `private` + właściwość.
- Pola `static` o tej samej nazwie po Pull Up scalają dwa niezależne stany (np. liczniki numerów biletów).
- Refleksja i serializatory zobaczą inny typ deklarujący pola (scena s16).
- Pole wciągnięte w górę, choć w bazie i podklasie zostawiono deklaracje, to dwa sloty (scena s10). W C# kompilator ostrzeże o ukryciu, ale słowo `new` to ostrzeżenie ucisza.

### Pytanie do sali

Gdyby `VipTicket` normalizował miejsce w getterze właściwości, a nie w konstruktorze, czy Pull Up Field nadal byłby bezpieczny?

## Scena s03. Push Down Method/Field i asymetria przesunięć

**Temat ze slajdów:** 5.2. Przeniesienie w dół (Push Down Method / Field)
**Namespace:** `Training.Workshop.M5.S03PushDown` · **Test:** `scripts/warsztat.sh --lang cs test m5/s03`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `Ticket` obiecuje `UpgradeToVip()` wszystkim biletom, a bilet studencki odmawia wyjątkiem. Przestawiamy klientów na podtyp, przenosimy zachowanie za hak `Surcharge()`, a na końcu spychamy pole i operację VIP do `StandardTicket`.

**Zasada:** Push Down zawęża zbyt szeroki kontrakt bazy do gałęzi, która naprawdę potrzebuje członka. Sygnały to `NotSupportedException`, flagi bez znaczenia i wywołania po sprawdzeniu `is`. Kolejność: klienci, potem zachowanie korzystające z pola, na końcu pole.

**Efekt:** Baza obiecuje tylko to, co prawdziwe dla wszystkich biletów, a `StudentTicket` nie musi niczego odmawiać. W bibliotece to zmiana łamiąca: stare binaria wołające `Ticket.UpgradeToVip` dostaną `MissingMethodException`, bo Pull Up i Push Down nie są symetryczne.

**Różnica względem Javy:** `UpgradeToVip()` musi być w bazie jawnie `virtual`, żeby `StudentTicket` mógł je nadpisać. Javowe `UnsupportedOperationException` to `NotSupportedException`, `instanceof` to `is`, a `getMethod(...)` rzucające `NoSuchMethodException` to `GetMethod(...)` zwracające `null`. Asymetria jest w CLR taka sama jak w JVM: wywołanie skompilowane jako odwołanie do metody na podklasie po Pull Up się wiąże (CLR szuka w klasach bazowych), po Push Down kończy się `MissingMethodException` (odpowiednik `NoSuchMethodError`).

### Co widzimy

`Ticket` obiecuje `UpgradeToVip()` wszystkim biletom, ale bilet studencki odrzuca dopłatę wyjątkiem. Klient sprawdza `is`, zanim wywoła metodę. Klasyczne sygnały zbyt szerokiego kontraktu.

```csharp
public override void UpgradeToVip()
{
    throw new NotSupportedException("bilet ulgowy nie ma dopłaty VIP");
}
```

### Krok 1: Klienci na podtyp

**Zmiany:**

1. W metodzie `BoxOffice.Sell(...)` rozdzielamy obsługę biletów: dla "STUDENT" od razu zwracamy `new StudentTicket(basePrice).Price()`.
2. Dla biletu normalnego deklarujemy zmienną `var ticket = new StandardTicket(basePrice)`. Ma ona typ `StandardTicket`, a nie `Ticket`, więc `UpgradeToVip()` wołamy już na podtypie.
3. Znika sprawdzenie `ticket is StandardTicket`, bo typ zmiennej mówi to samo. Zmianę robimy ręcznie; klasy biletów zostają bez zmian.

**Przed (`BoxOffice.cs`):**

```csharp
public Money Sell(string kind, Money basePrice, bool vip)
{
    Ticket ticket = "STUDENT" == kind
        ? new StudentTicket(basePrice)
        : new StandardTicket(basePrice);
    if (vip && ticket is StandardTicket)
    {
        ticket.UpgradeToVip();
    }
    return ticket.Price();
}
```

**Po (`BoxOffice.cs`):**

```csharp
public Money Sell(string kind, Money basePrice, bool vip)
{
    if ("STUDENT" == kind)
    {
        return new StudentTicket(basePrice).Price();
    }
    var ticket = new StandardTicket(basePrice);
    if (vip)
    {
        ticket.UpgradeToVip();
    }
    return ticket.Price();
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s03` - 19 testów zielonych.
**Co powiedzieć:** zanim przesuniemy metodę w dół, nikt nie może jej wołać przez typ bazowy. Find Usages (⌥F7) na `Ticket.UpgradeToVip` ma pokazać tylko wywołania na `StandardTicket`.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s03 0 1`

### Krok 2: Najpierw zachowanie - hak Surcharge()

**Zmiany:**

1. W `Ticket.Price()` wydzielamy dopłatę do metody `Surcharge()` (Extract Method, ⌥⌘M) i oznaczamy ją `protected virtual`. W bazie zwraca ona `Money.Zero`, czyli brak dopłaty.
2. `StandardTicket` nadpisuje `Surcharge()` (Generate > Overriding Members, ⌘N): po podniesieniu do VIP zwraca 10.00, w przeciwnym razie zero.
3. Pole `_vipUpgraded`, metoda `UpgradeToVip()` i właściwość `IsVipUpgraded` są jeszcze w `Ticket`, ale `Price()` już z nich nie korzysta.

**Przed (`Ticket.cs`):**

```csharp
public Money Price()
{
    var price = _basePrice.Minus(_basePrice.Percent(DiscountPercent()));
    return IsVipUpgraded ? price.Plus(Money.Of("10.00")) : price;
}
```

**Przed (`StandardTicket.cs`):**

```csharp
public sealed class StandardTicket : Ticket
{
    public StandardTicket(Money basePrice) : base(basePrice)
    {
    }

    protected override int DiscountPercent()
    {
        return 0;
    }
}
```

**Po (`Ticket.cs`):**

```csharp
public Money Price()
{
    return _basePrice.Minus(_basePrice.Percent(DiscountPercent())).Plus(Surcharge());
}

protected virtual Money Surcharge()
{
    return Money.Zero;
}
```

**Po (`StandardTicket.cs`):**

```csharp
public sealed class StandardTicket : Ticket
{
    public StandardTicket(Money basePrice) : base(basePrice)
    {
    }

    protected override int DiscountPercent()
    {
        return 0;
    }

    protected override Money Surcharge()
    {
        return IsVipUpgraded ? Money.Of("10.00") : Money.Zero;
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** metoda `Price()` w bazie nie korzysta już z pola `_vipUpgraded`. Najpierw przenosimy zachowanie, które korzysta z pola, a potem samo pole. W odwrotnej kolejności Push Down się nie skompiluje albo zostawi dwa niezależne pola: jedno w bazie i jedno w podklasie.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s03 1 2`

### Krok 3: Push Members Down

**Zmiany:**

1. Pole `_vipUpgraded`, metodę `UpgradeToVip()` i właściwość `IsVipUpgraded` przenosimy z `Ticket` do `StandardTicket` (Push Members Down, menu ⌃T, cel: tylko `StandardTicket`). `UpgradeToVip()` traci przy tym `virtual`, bo nikt jej już nie nadpisuje.
2. W `StudentTicket` usuwamy nadpisane `UpgradeToVip()`, które rzucało `NotSupportedException` (Safe Delete, ⌘⌦). Po przeniesieniu metody i tak by się nie skompilowało, bo w bazie nie ma czego nadpisać.
3. W `Ticket` zostają cena bazowa, `Price()` oraz punkty rozszerzenia `Surcharge()` i `DiscountPercent()`. `BoxOffice` się nie zmienia, bo przygotowaliśmy go w kroku 1.

**Przed (`Ticket.cs`):**

```csharp
public abstract class Ticket
{
    private readonly Money _basePrice;
    private bool _vipUpgraded;

    protected Ticket(Money basePrice)
    {
        _basePrice = basePrice;
    }

    public virtual void UpgradeToVip()
    {
        _vipUpgraded = true;
    }

    public bool IsVipUpgraded => _vipUpgraded;

    public Money Price()
    {
        return _basePrice.Minus(_basePrice.Percent(DiscountPercent())).Plus(Surcharge());
    }

    protected virtual Money Surcharge()
    {
        return Money.Zero;
    }

    protected abstract int DiscountPercent();
}
```

**Przed (`StandardTicket.cs`):**

```csharp
public sealed class StandardTicket : Ticket
{
    public StandardTicket(Money basePrice) : base(basePrice)
    {
    }

    protected override int DiscountPercent()
    {
        return 0;
    }

    protected override Money Surcharge()
    {
        return IsVipUpgraded ? Money.Of("10.00") : Money.Zero;
    }
}
```

**Przed (`StudentTicket.cs`):**

```csharp
public sealed class StudentTicket : Ticket
{
    public StudentTicket(Money basePrice) : base(basePrice)
    {
    }

    public override void UpgradeToVip()
    {
        throw new NotSupportedException("bilet ulgowy nie ma dopłaty VIP");
    }

    protected override int DiscountPercent()
    {
        return 25;
    }
}
```

**Po (`Ticket.cs`):**

```csharp
public abstract class Ticket
{
    private readonly Money _basePrice;

    protected Ticket(Money basePrice)
    {
        _basePrice = basePrice;
    }

    public Money Price()
    {
        return _basePrice.Minus(_basePrice.Percent(DiscountPercent())).Plus(Surcharge());
    }

    protected virtual Money Surcharge()
    {
        return Money.Zero;
    }

    protected abstract int DiscountPercent();
}
```

**Po (`StandardTicket.cs`):**

```csharp
public sealed class StandardTicket : Ticket
{
    private bool _vipUpgraded;

    public StandardTicket(Money basePrice) : base(basePrice)
    {
    }

    public void UpgradeToVip()
    {
        _vipUpgraded = true;
    }

    public bool IsVipUpgraded => _vipUpgraded;

    protected override int DiscountPercent()
    {
        return 0;
    }

    protected override Money Surcharge()
    {
        return IsVipUpgraded ? Money.Of("10.00") : Money.Zero;
    }
}
```

**Po (`StudentTicket.cs`):**

```csharp
public sealed class StudentTicket : Ticket
{
    public StudentTicket(Money basePrice) : base(basePrice)
    {
    }

    protected override int DiscountPercent()
    {
        return 25;
    }
}
```

**Uruchom:** test zielony. `S03SolutionTest` pokazuje, że `typeof(Ticket).GetMethod("UpgradeToVip")` zwraca `null`, a metoda jest zadeklarowana w `StandardTicket`.
**Co powiedzieć:** baza obiecuje tylko to, co prawdziwe dla wszystkich biletów. W bibliotece to zmiana łamiąca: stare assembly klienta ma w IL `callvirt Ticket::UpgradeToVip` i dostanie `MissingMethodException`.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s03 2 3`

### Rozwiązanie i uzasadnienie

Stan i operacja VIP żyją w `StandardTicket`. `StudentTicket` nie musi niczego odmawiać. Kontrakt bazy jest węższy, ale uczciwy.

### Pułapki

- **Asymetria:** Pull Up jest zgodny binarnie dla wywołań (CLR szuka metody w klasach bazowych, test `BeforePushDownSubclassFindsMethodInSuperclass`), Push Down nie jest (CLR nie szuka w podklasach).
- Kilka podklas potrzebuje metody - przesuwamy do najbliższego wspólnego przodka, nie kopiujemy do liści.
- Zostawienie pola w bazie i skopiowanie go do podklasy daje dwa niezależne sloty.

### Pytanie do sali

Jak przeprowadzić ten Push Down w opublikowanym pakiecie NuGet, którego klientów nie możecie przekompilować?

## Scena s04. Extract Superclass - seans i wynajem sali

**Temat ze slajdów:** 5.3. Wyodrębnienie klasy bazowej (Extract Superclass)
**Namespace:** `Training.Workshop.M5.S04ExtractSuperclass` · **Test:** `scripts/warsztat.sh --lang cs test m5/s04`
**Czas:** ~15 min

### W skrócie

**Co robimy:** Seans i wynajem sali nie mają wspólnego typu, więc `HallPlanner` ma trzy kopie warunku kolizji. Wydzielamy abstrakcyjną nadklasę `HallBooking`, dołączamy do niej klasy pojedynczo i przenosimy tam jeden algorytm `Overlaps`.

**Zasada:** Extract Superclass ma sens, gdy klasy są wariantami jednego pojęcia ze wspólnym kontraktem - samo podobieństwo linii kodu to za mało. Nazwa nadklasy opisuje pojęcie domenowe, a nie `Base` czy `Common`. Konstruktory nie są dziedziczone, więc publiczne sygnatury i fabryki zachowujemy świadomie.

**Efekt:** `HallPlanner` ma jedną pętlę, a klienci nie zauważyli zmiany, bo `Conflicts(...)`, konstruktory i `Rental(...)` zostały. Nowy poziom zmienia jednak `BaseType` i typ deklarujący właściwości, co może mieć znaczenie dla refleksji i mapperów.

**Różnica względem Javy:** `name()` to abstrakcyjna właściwość `Name`, a finalne `overlaps` to niewirtualne `Overlaps`. `getSuperclass()` to `Type.BaseType`. `LocalDateTime` to `DateTime`, `isBefore` to operator `<`, a wynik jest sortowany `string.CompareOrdinal` (jak `Collections.sort` dla `String`).

### Co widzimy

`Screening` (seans) i `PrivateEvent` (wynajem sali na firmową imprezę) mają te same pojęcia: sala, początek, czas trwania, koniec. Nie mają wspólnego typu, więc `HallPlanner` szuka kolizji w trzech pętlach z trzema kopiami warunku.

```csharp
if (a.Hall == b.Hall
    && a.Start < b.End && b.Start < a.End)
```

Oba typy są wariantami jednego pojęcia - rezerwacji sali. To jest właściwy sygnał do Extract Superclass, a nie samo podobieństwo linii kodu.

### Krok 1: Extract Superclass z Screening

**Zmiany:**

1. Z klasy `Screening` wydzielamy nadklasę `HallBooking` (Extract Superclass, menu ⌃T) i oznaczamy ją `abstract`. Przechodzą do niej pola `_hall`, `_start`, `_minutes` i właściwości `Hall`, `Start`, `End`.
2. `HallBooking` dostaje konstruktor `protected`, a pola zostają `private readonly`. Jeśli IDE zrobi z nich `protected`, popraw to ręcznie.
3. `Screening` dziedziczy po `HallBooking`, a jej konstruktor woła `base(hall, start, minutes)`. Jego publiczna sygnatura się nie zmienia, więc kod tworzący seanse zostaje bez zmian.
4. `PrivateEvent` i `HallPlanner` na razie zostają nietknięte.

**Przed (`Screening.cs`):**

```csharp
public sealed class Screening
{
    private readonly string _title;
    private readonly string _hall;
    private readonly DateTime _start;
    private readonly int _minutes;

    public Screening(string title, string hall, DateTime start, int minutes)
    {
        _title = title;
        _hall = hall;
        _start = start;
        _minutes = minutes;
    }

    public string Title => _title;

    public string Hall => _hall;

    public DateTime Start => _start;

    public DateTime End => _start.AddMinutes(_minutes);
}
```

**Po (`HallBooking.cs`, nowy plik):**

```csharp
public abstract class HallBooking
{
    private readonly string _hall;
    private readonly DateTime _start;
    private readonly int _minutes;

    protected HallBooking(string hall, DateTime start, int minutes)
    {
        _hall = hall;
        _start = start;
        _minutes = minutes;
    }

    public string Hall => _hall;

    public DateTime Start => _start;

    public DateTime End => _start.AddMinutes(_minutes);
}
```

**Po (`Screening.cs`):**

```csharp
public sealed class Screening : HallBooking
{
    private readonly string _title;

    public Screening(string title, string hall, DateTime start, int minutes) : base(hall, start, minutes)
    {
        _title = title;
    }

    public string Title => _title;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s04` - 19 testów zielonych.
**Co powiedzieć:** nazwa opisuje pojęcie domenowe. `BaseScreening` albo `CommonBase` zdradzałyby, że wydzielamy tylko z powodu duplikacji. Publiczny konstruktor `Screening` się nie zmienił.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s04 0 1`

### Krok 2: PrivateEvent dołącza do hierarchii

**Zmiany:**

1. Klasa `PrivateEvent` zaczyna dziedziczyć po `HallBooking`, a jej konstruktor woła `base(hall, start, minutes)` zamiast przypisywać trzy pola.
2. Usuwamy zduplikowane pola `_hall`, `_start`, `_minutes` i właściwości `Hall`, `Start`, `End` (Safe Delete, ⌘⌦). Rider oznaczy te właściwości ostrzeżeniem "hides inherited member", więc łatwo je znaleźć.
3. Publiczny konstruktor i fabryka `Rental(...)` zostają z tymi samymi sygnaturami. `HallPlanner` kompiluje się bez zmian, bo właściwości są teraz odziedziczone.

**Przed (`PrivateEvent.cs`):**

```csharp
public sealed class PrivateEvent
{
    private readonly string _client;
    private readonly string _hall;
    private readonly DateTime _start;
    private readonly int _minutes;

    public PrivateEvent(string client, string hall, DateTime start, int minutes)
    {
        _client = client;
        _hall = hall;
        _start = start;
        _minutes = minutes;
    }

    /// <summary>Fabryka: standardowy wynajem trwa 2 godziny.</summary>
    public static PrivateEvent Rental(string client, string hall, DateTime start)
    {
        return new PrivateEvent(client, hall, start, 120);
    }

    public string Client => _client;

    public string Hall => _hall;

    public DateTime Start => _start;

    public DateTime End => _start.AddMinutes(_minutes);
}
```

**Po (`PrivateEvent.cs`):**

```csharp
public sealed class PrivateEvent : HallBooking
{
    private readonly string _client;

    public PrivateEvent(string client, string hall, DateTime start, int minutes) : base(hall, start, minutes)
    {
        _client = client;
    }

    /// <summary>Fabryka: standardowy wynajem trwa 2 godziny.</summary>
    public static PrivateEvent Rental(string client, string hall, DateTime start)
    {
        return new PrivateEvent(client, hall, start, 120);
    }

    public string Client => _client;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** dołączamy klasy pojedynczo, z testem po każdej. Konstruktory nie są dziedziczone, więc każdą publiczną sygnaturę i fabrykę `Rental(...)` zachowujemy świadomie.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s04 1 2`

### Krok 3: Wspólny algorytm w nadklasie

**Zmiany:**

1. Warunek kolizji z `HallPlanner` wydzielamy do metody (Extract Method, ⌥⌘M) i przenosimy do `HallBooking` jako `Overlaps(HallBooking other)` (Move, F6, albo ręcznie: parametr `a` staje się `this`). Metoda jest niewirtualna, bo algorytm ma być jeden dla wszystkich rezerwacji.
2. `HallBooking` dostaje abstrakcyjną właściwość `Name`. `Screening` zwraca w niej tytuł, a `PrivateEvent` tekst "Wynajem: " i nazwę klienta. Najpierw dodajemy `Name` w podklasach, a potem deklarację w bazie (Pull Members Up z opcją **Make abstract**).
3. W `HallPlanner.Conflicts(...)` łączymy seanse i wynajmy w jedną listę `List<HallBooking>`. Trzy pętle z trzema kopiami warunku zastępuje jedna pętla, która woła `a.Overlaps(b)`.
4. Sygnatura `Conflicts(...)` się nie zmienia, więc klienci planera nie wymagają poprawek.

**Przed (`HallPlanner.cs`):**

```csharp
public IReadOnlyList<string> Conflicts(IReadOnlyList<Screening> screenings, IReadOnlyList<PrivateEvent> events)
{
    var result = new List<string>();
    for (var i = 0; i < screenings.Count; i++)
    {
        for (var j = i + 1; j < screenings.Count; j++)
        {
            var a = screenings[i];
            var b = screenings[j];
            if (a.Hall == b.Hall
                && a.Start < b.End && b.Start < a.End)
            {
                result.Add(a.Title + " x " + b.Title);
            }
        }
    }
    foreach (var a in screenings)
    {
        foreach (var b in events)
        {
            if (a.Hall == b.Hall
                && a.Start < b.End && b.Start < a.End)
            {
                result.Add(a.Title + " x Wynajem: " + b.Client);
            }
        }
    }
    for (var i = 0; i < events.Count; i++)
    {
        for (var j = i + 1; j < events.Count; j++)
        {
            var a = events[i];
            var b = events[j];
            if (a.Hall == b.Hall
                && a.Start < b.End && b.Start < a.End)
            {
                result.Add("Wynajem: " + a.Client + " x Wynajem: " + b.Client);
            }
        }
    }
    result.Sort(string.CompareOrdinal);
    return result;
}
```

**Po (`HallPlanner.cs`):**

```csharp
public IReadOnlyList<string> Conflicts(IReadOnlyList<Screening> screenings, IReadOnlyList<PrivateEvent> events)
{
    var bookings = new List<HallBooking>(screenings);
    bookings.AddRange(events);
    var result = new List<string>();
    for (var i = 0; i < bookings.Count; i++)
    {
        for (var j = i + 1; j < bookings.Count; j++)
        {
            var a = bookings[i];
            var b = bookings[j];
            if (a.Overlaps(b))
            {
                result.Add(a.Name + " x " + b.Name);
            }
        }
    }
    result.Sort(string.CompareOrdinal);
    return result;
}
```

**Po (`HallBooking.cs` - nowe składowe):**

```csharp
public abstract string Name { get; }

public bool Overlaps(HallBooking other)
{
    return _hall == other._hall && _start < other.End && other._start < End;
}
```

**Po (`Screening.cs` - nowa właściwość):**

```csharp
public override string Name => _title;
```

**Po (`PrivateEvent.cs` - nowa właściwość):**

```csharp
public override string Name => "Wynajem: " + _client;
```

**Uruchom:** test zielony, w tym przypadek graniczny "koniec 20:00 i start 20:00 to nie konflikt".
**Co powiedzieć:** dopiero wspólny typ pozwolił usunąć trzy kopie algorytmu. Publiczna sygnatura `Conflicts(IReadOnlyList<Screening>, IReadOnlyList<PrivateEvent>)` została - klienci niczego nie zauważyli.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s04 2 3`

### Rozwiązanie i uzasadnienie

`HallBooking` jest abstrakcyjna, ma prywatny stan i niewirtualne `Overlaps`. Podklasy dostarczają tylko nazwę. `S04SolutionTest` sprawdza nowy nadtyp i symetrię `Overlaps` między seansem a wynajmem.

### Pułapki

- Nowy poziom zmienia `BaseType`, typ deklarujący właściwości i założenia mapperów (EF Core, System.Text.Json). Encja z nową klasą bazową to migracja modelu (TPH/TPT, dyskryminator), nie refaktoryzacja.
- Extract Superclass potrafi zrobić pola `protected` - to zaproszenie do omijania walidacji.
- Przeniesienie całego `Screening` naraz zamiast dołączania klas pojedynczo utrudnia znalezienie błędu.

### Pytanie do sali

Czy `HallBooking` powinna być klasą abstrakcyjną, czy interfejsem z domyślną metodą `Overlaps`? Co przemawia za każdą opcją?

## Scena s05. Extract Subclass - premiera z gościem

**Temat ze slajdów:** 5.4. Wyodrębnienie podklasy (Extract Subclass)
**Namespace:** `Training.Workshop.M5.S05ExtractSubclass` · **Test:** `scripts/warsztat.sh --lang cs test m5/s05`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `Screening` ma flagę `_premiere` i pole `_guest`, które dla zwykłego seansu jest zawsze `null`, a cena i opis powtarzają `if (_premiere)`. Najpierw wprowadzamy fabryki, potem podklasę `PremiereScreening`, przenosimy do niej zachowanie i stan, a na końcu usuwamy flagę.

**Zasada:** Extract Subclass tworzy podklasę dla stabilnego podzbioru instancji, który ma dodatkowy stan lub zachowanie. Wariant musi być stały przez całe życie obiektu - rola zmienna w czasie to State lub Strategy, a wiele niezależnych osi to kompozycja.

**Efekt:** Nie ma już `if (_premiere)` ani pola `null`, a `Programme` nie zmienił się od kroku 1, bo tworzy obiekty przez fabryki. Ruch celowo zmienia klasę runtime premier, co widzą `GetType()`, `Equals`, ORM i serializacja.

**Różnica względem Javy:** C# nie ma `sealed class ... permits`. Port zamyka hierarchię inaczej: konstruktor bazy jest `private protected` (dziedziczyć można tylko w tym samym assembly), a jedyna podklasa `PremiereScreening` jest `sealed` i ma konstruktor `internal` (odpowiednik javowego konstruktora pakietowego). `Screening` przestaje być `sealed`, a `Price()` i `Describe()` stają się `virtual` dopiero w krokach, w których podklasa je nadpisuje. Test zamiast `getPermittedSubclasses()` sprawdza `IsFamilyAndAssembly` konstruktorów i listę podtypów `Screening` w assembly.

### Co widzimy

`Screening` ma flagę `_premiere` i pole `_guest`, które ma sens tylko dla premier (dla zwykłego seansu jest `null`). Cena i opis powtarzają `if (_premiere)`. Premiera to stały wariant w całym życiu obiektu - kandydat na podklasę, nie na State.

```csharp
public Screening(string title, string format, bool premiere, string? guest)
...
return _premiere ? @base.Plus(Money.Of("15.00")) : @base;
```

Reguła sceny: premiera kosztuje 15.00 więcej niż zwykły seans w tym samym formacie.

### Krok 1: Replace Constructor with Factory Method

**Zmiany:**

1. W klasie `Screening` dodajemy fabrykę `Regular(title, format)` (Replace Constructor with Factory Method, menu ⌃T; parametry ustawiamy ręcznie), która sama przekazuje do konstruktora `false` i `null`.
2. Ręcznie dopisujemy drugą fabrykę, `Premiere(title, format, guest)`, która przekazuje `true` i gościa.
3. Konstruktor staje się `private`, więc seans da się utworzyć tylko przez jedną z nazwanych fabryk.
4. W `Programme.Line(...)` klient wybiera fabrykę zależnie od tego, czy `guest` jest równe `null`. Nie przekazuje już flagi.

**Przed (`Screening.cs` - konstruktor):**

```csharp
public Screening(string title, string format, bool premiere, string? guest)
{
    _title = title;
    _format = format;
    _premiere = premiere;
    _guest = guest;
}
```

**Przed (`Programme.cs`):**

```csharp
public string Line(string title, string format, string? guest)
{
    var screening = new Screening(title, format, guest != null, guest);
    return screening.Describe() + " | " + screening.Price();
}
```

**Po (`Screening.cs` - konstruktor i fabryki):**

```csharp
private Screening(string title, string format, bool premiere, string? guest)
{
    _title = title;
    _format = format;
    _premiere = premiere;
    _guest = guest;
}

public static Screening Regular(string title, string format)
{
    return new Screening(title, format, false, null);
}

public static Screening Premiere(string title, string format, string guest)
{
    return new Screening(title, format, true, guest);
}
```

**Po (`Programme.cs`):**

```csharp
public string Line(string title, string format, string? guest)
{
    var screening = guest == null
        ? Screening.Regular(title, format)
        : Screening.Premiere(title, format, guest);
    return screening.Describe() + " | " + screening.Price();
}
```

(metody `Price()` i `Describe()` w `Screening` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s05` - 18 testów zielonych.
**Co powiedzieć:** najpierw punkty tworzenia. Fabryka to jedyne miejsce, które za chwilę wybierze klasę runtime, a klient już nie przekazuje flagi i `null`.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s05 0 1`

### Krok 2: Extract Subclass

**Zmiany:**

1. Tworzymy nową klasę `sealed class PremiereScreening : Screening`. Jej konstruktor jest `internal` i tylko woła `base(title, format, true, guest)`. Rider nie ma automatu Extract Subclass, więc robimy to ręcznie.
2. `Screening` przestaje być `sealed`, żeby dało się po niej dziedziczyć. Konstruktor zmienia dostęp z `private` na `private protected`, więc podklasę może napisać tylko ktoś w tym samym assembly.
3. Fabryka `Premiere(...)` zwraca teraz `new PremiereScreening(...)`. `Programme` nie wymaga zmian.

**Przed (`Screening.cs`):**

```csharp
public sealed class Screening
{
    private readonly string _title;
    private readonly string _format;
    private readonly bool _premiere;
    private readonly string? _guest;

    private Screening(string title, string format, bool premiere, string? guest)
    {
        _title = title;
        _format = format;
        _premiere = premiere;
        _guest = guest;
    }

    public static Screening Regular(string title, string format)
    {
        return new Screening(title, format, false, null);
    }

    public static Screening Premiere(string title, string format, string guest)
    {
        return new Screening(title, format, true, guest);
    }
}
```

**Po (`Screening.cs`):**

```csharp
public class Screening
{
    private readonly string _title;
    private readonly string _format;
    private readonly bool _premiere;
    private readonly string? _guest;

    private protected Screening(string title, string format, bool premiere, string? guest)
    {
        _title = title;
        _format = format;
        _premiere = premiere;
        _guest = guest;
    }

    public static Screening Regular(string title, string format)
    {
        return new Screening(title, format, false, null);
    }

    public static Screening Premiere(string title, string format, string guest)
    {
        return new PremiereScreening(title, format, guest);
    }
}
```

**Po (`PremiereScreening.cs`, nowy plik):**

```csharp
public sealed class PremiereScreening : Screening
{
    internal PremiereScreening(string title, string format, string guest) : base(title, format, true, guest)
    {
    }
}
```

(metody `Price()` i `Describe()` pominięto, bo się nie zmieniły)

**Uruchom:** test zielony.
**Co powiedzieć:** podklasa jest pusta, logika się nie zmieniła - zmieniła się tylko klasa runtime obiektów premierowych. `private protected` na konstruktorze i `sealed` na podklasie mówią wprost, że innych wariantów nie ma: nikt spoza assembly nie odziedziczy po `Screening`.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s05 1 2`

### Krok 3: Push Down - opis i pole _guest

**Zmiany:**

1. W `Screening` metoda `Describe()` dostaje słowo `virtual`, a znika z niej gałąź `if (_premiere)`. Baza opisuje tylko zwykły seans.
2. `PremiereScreening` nadpisuje `Describe()` (Generate > Overriding Members, ⌘N): bierze opis z `base.Describe()` i dopisuje do niego informację o premierze i gościu.
3. Pole `_guest` przenosimy ze `Screening` do `PremiereScreening` (Push Members Down, menu ⌃T), a z konstruktora bazy usuwamy parametr `guest` (Change Signature, ⌘F6). W podklasie pole ma typ `string`, bo premiera zawsze ma gościa, a fabryka `Regular(...)` nie przekazuje już `null`.

**Przed (`Screening.cs`):**

```csharp
public class Screening
{
    private readonly string _title;
    private readonly string _format;
    private readonly bool _premiere;
    private readonly string? _guest;

    private protected Screening(string title, string format, bool premiere, string? guest)
    {
        _title = title;
        _format = format;
        _premiere = premiere;
        _guest = guest;
    }

    public static Screening Regular(string title, string format)
    {
        return new Screening(title, format, false, null);
    }

    public static Screening Premiere(string title, string format, string guest)
    {
        return new PremiereScreening(title, format, guest);
    }

    public string Describe()
    {
        var text = _title + " (" + _format + ")";
        if (_premiere)
        {
            text += " - premiera, gość: " + _guest;
        }
        return text;
    }
}
```

**Przed (`PremiereScreening.cs`):**

```csharp
public sealed class PremiereScreening : Screening
{
    internal PremiereScreening(string title, string format, string guest) : base(title, format, true, guest)
    {
    }
}
```

**Po (`Screening.cs`):**

```csharp
public class Screening
{
    private readonly string _title;
    private readonly string _format;
    private readonly bool _premiere;

    private protected Screening(string title, string format, bool premiere)
    {
        _title = title;
        _format = format;
        _premiere = premiere;
    }

    public static Screening Regular(string title, string format)
    {
        return new Screening(title, format, false);
    }

    public static Screening Premiere(string title, string format, string guest)
    {
        return new PremiereScreening(title, format, guest);
    }

    public virtual string Describe()
    {
        return _title + " (" + _format + ")";
    }
}
```

**Po (`PremiereScreening.cs`):**

```csharp
public sealed class PremiereScreening : Screening
{
    private readonly string _guest;

    internal PremiereScreening(string title, string format, string guest) : base(title, format, true)
    {
        _guest = guest;
    }

    public override string Describe()
    {
        return base.Describe() + " - premiera, gość: " + _guest;
    }
}
```

(metoda `Price()` w `Screening` pominięta, bo się nie zmieniła)

**Uruchom:** test zielony.
**Co powiedzieć:** najpierw przenosimy zachowanie, potem stan - tak samo jak w Push Down ze sceny s03. Zwykły seans nie ma już pola, które zawsze było `null`, a w podklasie `_guest` jest typu `string`, nie `string?`.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s05 2 3`

### Krok 4: Usunięcie flagi _premiere

**Zmiany:**

1. W `Screening` metoda `Price()` dostaje słowo `virtual`. Znika z niej dopłata i zmienna `@base`; metoda zwraca od razu wynik `switch` po formacie.
2. `PremiereScreening` nadpisuje `Price()`: bierze cenę z `base.Price()` i dodaje stałą `PremiereSurcharge` równą 15.00.
3. Nikt nie czyta już pola `_premiere`, więc je usuwamy (Safe Delete, ⌘⌦), a z konstruktora bazy znika parametr flagi (Change Signature, ⌘F6).

**Przed (`Screening.cs`):**

```csharp
public class Screening
{
    private readonly string _title;
    private readonly string _format;
    private readonly bool _premiere;

    private protected Screening(string title, string format, bool premiere)
    {
        _title = title;
        _format = format;
        _premiere = premiere;
    }

    public static Screening Regular(string title, string format)
    {
        return new Screening(title, format, false);
    }

    public static Screening Premiere(string title, string format, string guest)
    {
        return new PremiereScreening(title, format, guest);
    }

    public Money Price()
    {
        var @base = _format switch
        {
            "IMAX" => Money.Of("40.00"),
            "3D" => Money.Of("32.00"),
            _ => Money.Of("25.00"),
        };
        return _premiere ? @base.Plus(Money.Of("15.00")) : @base;
    }
}
```

**Przed (`PremiereScreening.cs`):**

```csharp
public sealed class PremiereScreening : Screening
{
    private readonly string _guest;

    internal PremiereScreening(string title, string format, string guest) : base(title, format, true)
    {
        _guest = guest;
    }

    public override string Describe()
    {
        return base.Describe() + " - premiera, gość: " + _guest;
    }
}
```

**Po (`Screening.cs`):**

```csharp
public class Screening
{
    private readonly string _title;
    private readonly string _format;

    private protected Screening(string title, string format)
    {
        _title = title;
        _format = format;
    }

    public static Screening Regular(string title, string format)
    {
        return new Screening(title, format);
    }

    public static Screening Premiere(string title, string format, string guest)
    {
        return new PremiereScreening(title, format, guest);
    }

    public virtual Money Price()
    {
        return _format switch
        {
            "IMAX" => Money.Of("40.00"),
            "3D" => Money.Of("32.00"),
            _ => Money.Of("25.00"),
        };
    }
}
```

**Po (`PremiereScreening.cs`):**

```csharp
public sealed class PremiereScreening : Screening
{
    private static readonly Money PremiereSurcharge = Money.Of("15.00");

    private readonly string _guest;

    internal PremiereScreening(string title, string format, string guest) : base(title, format)
    {
        _guest = guest;
    }

    public override Money Price()
    {
        return base.Price().Plus(PremiereSurcharge);
    }

    public override string Describe()
    {
        return base.Describe() + " - premiera, gość: " + _guest;
    }
}
```

(metoda `Describe()` w `Screening` pominięta, bo się nie zmieniła)

**Uruchom:** test zielony. `S05SolutionTest` sprawdza klasę runtime zwracaną przez fabryki, brak pól `_guest`/`_premiere` w bazie, konstruktor `private protected` i to, że `PremiereScreening` jest jedynym, zamkniętym (`sealed`) podtypem.
**Co powiedzieć:** w kodzie nie ma już żadnego `if (_premiere)`. Klient `Programme` nie zmienił się od kroku 1 - dzięki fabrykom cała ekstrakcja była dla niego niewidoczna.
**Snapshot:** `Step4/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s05 3 4`

### Rozwiązanie i uzasadnienie

`Screening` zna tylko zwykły seans, `PremiereScreening` dodaje gościa i dopłatę. Hierarchia jest zamknięta w assembly (konstruktor `private protected`, podklasa `sealed`), więc wszystkie warianty seansu są znane w jednym miejscu. Kompilator C# nie sprawdzi jednak wyczerpania `switch` po klasach - wraca to w scenie s13.

### Pułapki

- Extract Subclass **celowo zmienia klasę runtime**: `GetType()`, `Equals` oparte na `GetType()`, dyskryminator EF Core, JSON z polem typu (`$type`), serializacja.
- Rola zmienna w czasie życia (seans, który "staje się" premierą po ogłoszeniu gościa) to State albo Strategy, nie podklasa.
- Kilka niezależnych osi (premiera, maraton, seans dla szkół) daje eksplozję podklas - wtedy kompozycja.

### Pytanie do sali

Kino zaczyna ogłaszać gości tydzień po dodaniu seansu do repertuaru. Czy podklasa nadal jest dobrym modelem?

## Scena s06. Extract Interface - rola koszyka i metoda domyślna

**Temat ze slajdów:** 5.5. Wyodrębnienie interfejsu (Extract Interface)
**Namespace:** `Training.Workshop.M5.S06ExtractInterface` · **Test:** `scripts/warsztat.sh --lang cs test m5/s06`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `Cart` ma dwie listy, dwa `Add(...)` i dwie kopie liczenia VAT dla biletów i przekąsek. Wydzielamy interfejs roli `IPriceable` tylko z tym, czego używa koszyk, przestawiamy na niego klienta i dodajemy domyślną metodę interfejsu `VatAmount()`.

**Zasada:** Extract Interface wydziela rolę określonej grupy klientów, a nie kopię całego publicznego API klasy. Implementacja interfejsu wymusza sygnatury, nie zachowanie. Metoda domyślna musi być poprawna dla każdej implementacji i korzystać wyłącznie z operacji kontraktu.

**Efekt:** Nowy rodzaj pozycji to nowa implementacja bez zmian w koszyku, a VAT liczy się w jednym miejscu. Zmiana parametru z klasy na interfejs jest zgodna źródłowo, ale nie binarnie - w bibliotece zostawilibyśmy stare przeciążenie.

**Różnica względem Javy:** interfejs ma w C# nazwę z prefiksem `I` i właściwości `Price` oraz `VatPercent`. Javowa metoda `default` to domyślna metoda interfejsu (default interface method, C# 8). W odróżnieniu od Javy jest ona widoczna **tylko przez typ interfejsu**: `glasses.VatAmount()` na zmiennej typu klasy się nie skompiluje, trzeba `((IPriceable)glasses).VatAmount()`. Zamiast `isDefault()` test sprawdza, że metoda interfejsu nie jest abstrakcyjna.

### Co widzimy

`Cart` przyjmuje bilety i przekąski z baru, ma dla nich dwie listy, dwa przeciążenia `Add(...)` i dwie kopie liczenia VAT (bilety 8%, bar 23%). Koszyk używa z obu klas tylko `Price` i `VatPercent`.

```csharp
public void Add(Ticket ticket)
{
    _tickets.Add(ticket);
}

public void Add(Snack snack)
{
    _snacks.Add(snack);
}
```

### Krok 1: Extract Interface z perspektywy klienta

**Zmiany:**

1. Tworzymy interfejs `IPriceable` z dwiema właściwościami: `Price` i `VatPercent` (Extract Interface na klasie `Ticket`, menu ⌃T, zaznacz **tylko** te dwie). To jedyne składowe, których używa koszyk.
2. `Ticket` i `Snack` dostają `: IPriceable`. Ich właściwości już pasują do interfejsu, więc poza nagłówkiem klas nic się nie zmienia (w `Snack` dopisujemy go ręcznie).
3. Nie zamieniaj jeszcze użyć klas na interfejs. `Cart` przestawimy osobno, w następnym kroku.

**Przed (`Ticket.cs`):**

```csharp
public sealed class Ticket
{
    public Money Price => _price;

    /// <summary>Bilety: VAT 8%.</summary>
    public int VatPercent => 8;
}
```

**Przed (`Snack.cs`):**

```csharp
public sealed class Snack
{
    public Money Price => _price;

    /// <summary>Bar (popcorn, napoje): VAT 23%.</summary>
    public int VatPercent => 23;
}
```

**Po (`IPriceable.cs`, nowy plik):**

```csharp
public interface IPriceable
{
    Money Price { get; }

    int VatPercent { get; }
}
```

**Po (`Ticket.cs`):**

```csharp
public sealed class Ticket : IPriceable
{
    public Money Price => _price;

    /// <summary>Bilety: VAT 8%.</summary>
    public int VatPercent => 8;
}
```

**Po (`Snack.cs`):**

```csharp
public sealed class Snack : IPriceable
{
    public Money Price => _price;

    /// <summary>Bar (popcorn, napoje): VAT 23%.</summary>
    public int VatPercent => 23;
}
```

(pola, konstruktory i pozostałe właściwości obu klas pominięto, bo się nie zmieniły)

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s06` - 19 testów zielonych.
**Co powiedzieć:** interfejs to rola jednej grupy klientów, a nie kopia publicznego API. `Title`, `Seat` i `Name` koszyka nie obchodzą.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s06 0 1`

### Krok 2: Klient na rolę

**Zmiany:**

1. W klasie `Cart` dwie listy `_tickets` i `_snacks` zastępuje jedna lista `_items` typu `List<IPriceable>`.
2. Dwa przeciążenia `Add(Ticket)` i `Add(Snack)` zastępuje jedno `Add(IPriceable item)` (zmień typ parametru w pierwszym, a drugie usuń przez Safe Delete, ⌘⌦).
3. W `Summary()` zostaje jedna pętla i jedna kopia liczenia VAT. Przy typach zmiennych pomoże Use Base Type where Possible (menu ⌃T).

**Przed (`Cart.cs`):**

```csharp
public sealed class Cart
{
    private readonly List<Ticket> _tickets = [];
    private readonly List<Snack> _snacks = [];

    public void Add(Ticket ticket)
    {
        _tickets.Add(ticket);
    }

    public void Add(Snack snack)
    {
        _snacks.Add(snack);
    }

    public string Summary()
    {
        var total = Money.Zero;
        var vat = Money.Zero;
        foreach (var ticket in _tickets)
        {
            total = total.Plus(ticket.Price);
            var rate = (decimal)ticket.VatPercent;
            vat = vat.Plus(new Money(Math.Round(ticket.Price.Amount * rate / (rate + 100), 2, MidpointRounding.AwayFromZero)));
        }
        foreach (var snack in _snacks)
        {
            total = total.Plus(snack.Price);
            var rate = (decimal)snack.VatPercent;
            vat = vat.Plus(new Money(Math.Round(snack.Price.Amount * rate / (rate + 100), 2, MidpointRounding.AwayFromZero)));
        }
        return "Razem: " + total + ", VAT: " + vat;
    }
}
```

**Po (`Cart.cs`):**

```csharp
public sealed class Cart
{
    private readonly List<IPriceable> _items = [];

    public void Add(IPriceable item)
    {
        _items.Add(item);
    }

    public string Summary()
    {
        var total = Money.Zero;
        var vat = Money.Zero;
        foreach (var item in _items)
        {
            total = total.Plus(item.Price);
            var rate = (decimal)item.VatPercent;
            vat = vat.Plus(new Money(Math.Round(item.Price.Amount * rate / (rate + 100), 2, MidpointRounding.AwayFromZero)));
        }
        return "Razem: " + total + ", VAT: " + vat;
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** kod klienta `cart.Add(ticket)` kompiluje się dalej, więc zmiana jest zgodna źródłowo. Nie jest zgodna binarnie, bo wcześniej skompilowane assembly klienta odwołuje się w metadanych do `Add(Ticket)`, a tej sygnatury już nie ma. W bibliotece zostawilibyśmy stare przeciążenie, które deleguje do nowej metody.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s06 1 2`

### Krok 3: Metoda domyślna VatAmount()

**Zmiany:**

1. Wyrażenie liczące VAT jednej pozycji wydzielamy z `Cart.Summary()` do metody `VatAmount()` (Extract Method, ⌥⌘M).
2. Metodę przenosimy ręcznie do interfejsu `IPriceable` razem z ciałem, jako domyślną metodę interfejsu. Przedrostek `item.` znika, bo w interfejsie pozycją jest `this`. Metoda korzysta tylko z `Price` i `VatPercent`, czyli ze składowych, które każda implementacja musi mieć.
3. `Cart.Summary()` pyta teraz pozycję o kwotę VAT przez `item.VatAmount()` i tylko sumuje wyniki. Klasy `Ticket` i `Snack` nie wymagają żadnej zmiany.

**Przed (`IPriceable.cs`):**

```csharp
public interface IPriceable
{
    Money Price { get; }

    int VatPercent { get; }
}
```

**Przed (`Cart.cs`):**

```csharp
public string Summary()
{
    var total = Money.Zero;
    var vat = Money.Zero;
    foreach (var item in _items)
    {
        total = total.Plus(item.Price);
        var rate = (decimal)item.VatPercent;
        vat = vat.Plus(new Money(Math.Round(item.Price.Amount * rate / (rate + 100), 2, MidpointRounding.AwayFromZero)));
    }
    return "Razem: " + total + ", VAT: " + vat;
}
```

**Po (`IPriceable.cs`):**

```csharp
public interface IPriceable
{
    Money Price { get; }

    int VatPercent { get; }

    /// <summary>Kwota VAT zawarta w cenie brutto: brutto * stawka / (100 + stawka).</summary>
    Money VatAmount()
    {
        var rate = (decimal)VatPercent;
        return new Money(Math.Round(Price.Amount * rate / (rate + 100), 2, MidpointRounding.AwayFromZero));
    }
}
```

**Po (`Cart.cs`):**

```csharp
public string Summary()
{
    var total = Money.Zero;
    var vat = Money.Zero;
    foreach (var item in _items)
    {
        total = total.Plus(item.Price);
        vat = vat.Plus(item.VatAmount());
    }
    return "Razem: " + total + ", VAT: " + vat;
}
```

**Uruchom:** test zielony. `S06SolutionTest` dodaje nową implementację (okulary 3D) spoza pierwotnej hierarchii, która dostaje `VatAmount()` za darmo.
**Co powiedzieć:** metoda domyślna używa wyłącznie operacji kontraktu, więc jest poprawna dla każdej implementacji. Nowy członek abstrakcyjny w opublikowanym interfejsie złamałby każdą istniejącą implementację - źródłowo i binarnie (stare assembly z implementacją dostałoby `TypeLoadException`).
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s06 2 3`

### Rozwiązanie i uzasadnienie

`Cart` zależy tylko od `IPriceable`. Nowy rodzaj pozycji (okulary 3D, voucher) to nowa implementacja bez zmian w koszyku.

### Pułapki

- Implementacja interfejsu wymusza sygnatury, nie zachowanie. Wszystkie implementacje powinny przejść ten sam test kontraktowy.
- Metoda klasy o tej samej sygnaturze wygrywa z domyślną metodą interfejsu. Konflikt dwóch niespokrewnionych interfejsów z tą samą metodą domyślną trzeba rozstrzygnąć jawnie w klasie.
- Domyślna metoda jest widoczna tylko przez typ interfejsu - klient pracujący na `Ticket` jej nie zobaczy.
- Metoda domyślna nie zastąpi `Equals`/`GetHashCode` i nie robi sekwencji wywołań atomowej.
- Zmiana parametru z klasy na interfejs zmienia sygnaturę w metadanych (scena s15).

### Pytanie do sali

Czy `VatPercent` w ogóle powinno być częścią roli, skoro stawka zależy od kategorii towaru, a nie od obiektu?

## Scena s07. Collapse Hierarchy - sala IMAX

**Temat ze slajdów:** 5.6. Spłaszczenie hierarchii (Collapse Hierarchy)
**Namespace:** `Training.Workshop.M5.S07CollapseHierarchy` · **Test:** `scripts/warsztat.sh --lang cs test m5/s07`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `ImaxHall` nie ma własnego stanu, jej override'y tylko wołają `base`, a jedyna różnica to reguła VIP w konstruktorze. Usuwamy puste override'y, przenosimy regułę do fabryki `Hall.Imax(...)` i kasujemy podklasę.

**Zasada:** Collapse Hierarchy scala poziomy, gdy rozróżnienie nie jest już kontraktem, wariantem ani punktem rozszerzenia. Przed usunięciem typu trzeba sprawdzić, czy nie jest markerem, typem w konfiguracji albo kontraktem DI.

**Efekt:** Zostaje jedna klasa `sealed` `Hall` z nazwaną fabryką, a wiedza o sali IMAX nie ginie. Usunięcie publicznej klasy łamie klientów, więc w bibliotece `ImaxHall` zostałaby na jedno wydanie jako przestarzały typ zgodności.

**Różnica względem Javy:** `Capacity` i `Describe()` są w `Hall` jawnie `virtual`, bo `ImaxHall` je nadpisuje. W kroku 3 `sealed class Hall` wymaga usunięcia `virtual` - nowy członek wirtualny w klasie `sealed` to błąd CS0549. `@Deprecated(forRemoval = true)` to w C# atrybut `[Obsolete]`, a brak klasy test sprawdza przez `Assembly.GetType(...) == null`.

### Co widzimy

`ImaxHall : Hall` nie ma własnego stanu. Jej override'y tylko wołają `base`, a jedyna różnica to reguła w konstruktorze: VIP w dwóch ostatnich rzędach. Nikt nie sprawdza `is ImaxHall`.

```csharp
public ImaxHall(string name, int rows, int seatsPerRow) : base(name, rows, seatsPerRow, rows - 1)
{
}

public override int Capacity => base.Capacity;

public override string Describe()
{
    return base.Describe();
}
```

### Krok 1: Usunięcie override'ów wołających tylko base

**Zmiany:**

1. W klasie `ImaxHall` usuwamy nadpisane `Capacity` i `Describe()`, bo obie składowe tylko wołały `base`, czyli niczego nie zmieniały.
2. Rider podkreśla takie składowe inspekcją "Redundant overriding member". Usuń je przez ⌥⏎ > Remove redundant member albo Safe Delete (⌘⌦).
3. Zostaje sam konstruktor z regułą, że strefa VIP zaczyna się od przedostatniego rzędu (`rows - 1`).

**Przed (`ImaxHall.cs`):**

```csharp
public class ImaxHall : Hall
{
    public ImaxHall(string name, int rows, int seatsPerRow) : base(name, rows, seatsPerRow, rows - 1)
    {
    }

    public override int Capacity => base.Capacity;

    public override string Describe()
    {
        return base.Describe();
    }
}
```

**Po (`ImaxHall.cs`):**

```csharp
public class ImaxHall : Hall
{
    public ImaxHall(string name, int rows, int seatsPerRow) : base(name, rows, seatsPerRow, rows - 1)
    {
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s07` - 22 testy zielone.
**Co powiedzieć:** w klasie została jedna rzecz: reguła tworzenia sali. To nie jest kontrakt, wariant zachowania ani punkt rozszerzenia.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s07 0 1`

### Krok 2: Reguła tworzenia do fabryki w Hall

**Zmiany:**

1. W klasie `Hall` dodajemy statyczną fabrykę `Imax(name, rows, seatsPerRow)`, która przejmuje regułę `rows - 1` z konstruktora `ImaxHall` i tworzy zwykłą `Hall`.
2. Fabrykę można napisać ręcznie albo wygenerować w `ImaxHall` (Replace Constructor with Factory Method, menu ⌃T), a potem przenieść do `Hall`, zmienić typ zwracany i zamienić `new ImaxHall(...)` na `new Hall(..., rows - 1)`.
3. W `HallCatalog` wywołanie `new ImaxHall(...)` zastępujemy przez `Hall.Imax(...)`. Klasa `ImaxHall` zostaje w projekcie, ale nikt jej już nie używa.

**Przed (`ImaxHall.cs` - stąd pochodzi reguła):**

```csharp
public class ImaxHall : Hall
{
    public ImaxHall(string name, int rows, int seatsPerRow) : base(name, rows, seatsPerRow, rows - 1)
    {
    }
}
```

**Przed (`HallCatalog.cs`):**

```csharp
private readonly IReadOnlyList<Hall> _halls =
[
    new Hall("Sala 1", 12, 15, 10),
    new Hall("Sala 2", 10, 12, 9),
    new ImaxHall("Sala IMAX", 14, 22),
];
```

**Po (`Hall.cs` - nowa fabryka):**

```csharp
/// <summary>Sala IMAX: VIP zawsze w dwóch ostatnich rzędach (wiedza przeniesiona z konstruktora ImaxHall).</summary>
public static Hall Imax(string name, int rows, int seatsPerRow)
{
    return new Hall(name, rows, seatsPerRow, rows - 1);
}
```

**Po (`HallCatalog.cs`):**

```csharp
private readonly IReadOnlyList<Hall> _halls =
[
    new Hall("Sala 1", 12, 15, 10),
    new Hall("Sala 2", 10, 12, 9),
    Hall.Imax("Sala IMAX", 14, 22),
];
```

**Uruchom:** test zielony.
**Co powiedzieć:** wiedza z konstruktora podklasy ma teraz nazwę w klasie bazowej. `ImaxHall` nie ma już użyć.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s07 1 2`

### Krok 3: Safe Delete ImaxHall

**Zmiany:**

1. Usuwamy plik `ImaxHall.cs` (Safe Delete, ⌘⌦). Ruch przejdzie bez ostrzeżeń, bo klasa nie ma użyć.
2. Klasę `Hall` oznaczamy jako `sealed`, bo nie ma już podklas i nie planujemy nowych.
3. Z `Capacity` i `Describe()` usuwamy `virtual`, bo w klasie `sealed` nowy członek wirtualny się nie skompiluje. Rider podpowie to przez ⌥⏎.
4. Zostaje nazwa `Hall`, bo jej używają klienci. Rider nie ma odpowiednika Inline Superclass z IntelliJ (który zresztą scala w drugą stronę i zostawia nazwę podklasy).

**Przed (`ImaxHall.cs` - plik do usunięcia):**

```csharp
public class ImaxHall : Hall
{
    public ImaxHall(string name, int rows, int seatsPerRow) : base(name, rows, seatsPerRow, rows - 1)
    {
    }
}
```

**Przed (`Hall.cs`):**

```csharp
public class Hall
{
    private readonly string _name;
    private readonly int _rows;
    private readonly int _seatsPerRow;
    private readonly int _vipFromRow;

    public string Name => _name;

    public virtual int Capacity => _rows * _seatsPerRow;

    public bool IsVip(int row)
    {
        return row >= _vipFromRow;
    }

    public virtual string Describe()
    {
        return _name + ": " + Capacity + " miejsc, VIP od rzędu " + _vipFromRow;
    }
}
```

**Po (`Hall.cs`):**

```csharp
public sealed class Hall
{
    private readonly string _name;
    private readonly int _rows;
    private readonly int _seatsPerRow;
    private readonly int _vipFromRow;

    public string Name => _name;

    public int Capacity => _rows * _seatsPerRow;

    public bool IsVip(int row)
    {
        return row >= _vipFromRow;
    }

    public string Describe()
    {
        return _name + ": " + Capacity + " miejsc, VIP od rzędu " + _vipFromRow;
    }
}
```

(konstruktor i fabrykę `Imax(...)` w `Hall` pominięto, bo się nie zmieniły)

**Uruchom:** test zielony. `S07SolutionTest` sprawdza, że klasy `ImaxHall` nie ma, a `Hall` jest `sealed`.
**Co powiedzieć:** zostaje nazwa, której używają klienci. W bibliotece `ImaxHall` zostałaby na jedno wydanie jako typ zgodności oznaczony `[Obsolete]`.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s07 2 3`

### Rozwiązanie i uzasadnienie

Jedna klasa `sealed` `Hall` z nazwaną fabryką. Rozróżnienie IMAX nie było kontraktem, tylko regułą tworzenia.

### Pułapki

- Pusty typ bywa **markerem** (np. `is ImaxHall` w konfiguracji projektora), punktem rozszerzenia albo kontraktem DI. Przed Collapse szukaj też w konfiguracji, atrybutach, rejestracjach kontenera i skanowaniu assembly.
- Usunięcie publicznej klasy łamie klientów - źródłowo i binarnie (`TypeLoadException` w starych assembly).
- Scalenie w złym kierunku (zostaje nazwa podklasy zamiast nazwy używanej przez klientów) - sprawdź kierunek przed ruchem.

### Pytanie do sali

Za pół roku sale IMAX dostaną inną politykę zwrotów. Czy wtedy przywrócicie podklasę, czy dodacie pole?

## Scena s08. Replace Inheritance with Composition - licznik kliknięć

**Temat ze slajdów:** 5.7. Kompozycja zamiast dziedziczenia (Replace Inheritance with Composition)
**Namespace:** `Training.Workshop.M5.S08Composition` · **Test:** `scripts/warsztat.sh --lang cs test m5/s08`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `SeatSelection` dziedziczy po `HashSet<string>` tylko dla wygody i liczy kliknięcia, ale metody `HashSet` nie są wirtualne, więc licznik da się dołożyć tylko przez ukrycie (`new`). Hurtowy wybór wywołany przez typ bazowy albo interfejs trafia prosto do `HashSet` i nie liczy się wcale. Zastępujemy dziedziczenie delegatem i zamykamy go za wąską fasadą `sealed`.

**Zasada:** Replace Inheritance with Composition stosujemy, gdy dziedziczenie służy tylko do ponownego użycia kodu, a podklasa nie jest zastępowalnym wariantem. Dziedzicząc po cudzej klasie, wiążemy się z jej szczegółami: które metody są wirtualne i które wołają inne metody na `this` (self-use) - kontrakt biblioteki tego nie gwarantuje. Delegowanie ma własne pułapki: wyciek delegata, inny obiekt blokady i utrata `Equals`/`GetHashCode`.

**Efekt:** Zachowanie świadomie się zmienia: hurtowy wybór liczy każde miejsce raz niezależnie od typu referencji, a klient dostaje niemodyfikowalną kopię listy w kolejności wyboru. Kosztem jest utrata przypisywalności do `ISet<string>` oraz operacji `Remove`, `Clear` i `IntersectWith` - to nie jest zgodny zamiennik.

**Różnica względem Javy:** to adaptacja. W .NET nie ma kolekcji, w której publiczna metoda hurtowa woła publiczną wirtualną metodę pojedynczą (`HashSet<T>` i `List<T>` nie mają metod wirtualnych, a `ArrayList.AddRange` nie woła `Add`), więc javowej pułapki self-use (`addAll` woła `add`, dwa miejsca - cztery kliknięcia) nie da się odtworzyć. Port pokazuje pułapkę specyficzną dla C#: "nadpisanie" przez `new` to ukrycie, wiązane statycznie według typu referencji, więc wywołanie przez `HashSet<string>` albo `ISet<string>` omija licznik - dwa miejsca, **zero** kliknięć. `addAll` to we wszystkich wariantach `UnionWith` (Start musi ukryć metodę `HashSet`). .NET nie ma `LinkedHashSet`, więc fasada w kroku 2 trzyma `HashSet` (unikalność) i `List` (kolejność wyboru).

### Co widzimy

`SeatSelection : HashSet<string>` tylko po to, by mieć `Add`/`Contains` za darmo, i liczy kliknięcia klienta do analityki. Metody `HashSet` nie są wirtualne, więc `override` się nie skompiluje - autor dopisał `new`, żeby uciszyć ostrzeżenie o ukryciu:

```csharp
public new void UnionWith(IEnumerable<string> seats)
{
    var more = seats.ToList();
    _clicks += more.Count;
    base.UnionWith(more);
}
```

Działa, dopóki ktoś woła `selection.UnionWith(...)` przez zmienną typu `SeatSelection`. Wystarczy przekazać obiekt do metody przyjmującej `ISet<string>` albo przypisać do `HashSet<string>`, a wywołanie trafi do metody `HashSet` i ominie licznik. `S08SolutionTest.StartLosesBulkSelectionBecauseNewHidesInsteadOfOverriding` dokumentuje: 2 miejsca, 0 kliknięć. Drugi test `Start...` pokazuje, że odziedziczone `Clear()` (przez `ISet<string>`) też omija licznik.

### Krok 1: Replace Inheritance with Delegation

**Zmiany:**

1. Klasa `SeatSelection` przestaje dziedziczyć po `HashSet<string>`. Zamiast tego trzyma zbiór w prywatnym polu `_seats`. Rider nie zrobi tego jednym ruchem, więc zmieniamy kod ręcznie.
2. Z metod `Add(...)` i `UnionWith(...)` znika słowo `new`, a zamiast `base` wołają one pole `_seats`. Nie ma już typu bazowego ani interfejsu, przez który dałoby się wywołać wersję bez licznika.
3. Klasa nie dziedziczy już metod zbioru, dlatego dodajemy delegujące `Contains(...)` i `Count` (Generate > Delegating Members, ⌘N, delegat `_seats`).
4. Dopisujemy właściwość `SeatSet`, która wydaje wewnętrzny zbiór na zewnątrz. Robimy to celowo, żeby pokazać pułapkę usuwaną w kroku 2.

**Przed (`SeatSelection.cs`):**

```csharp
public class SeatSelection : HashSet<string>
{
    private int _clicks;

    public new bool Add(string seat)
    {
        _clicks++;
        return base.Add(seat);
    }

    public new void UnionWith(IEnumerable<string> seats)
    {
        var more = seats.ToList();
        _clicks += more.Count;
        base.UnionWith(more);
    }

    public int Clicks => _clicks;
}
```

**Po (`SeatSelection.cs`):**

```csharp
public class SeatSelection
{
    private readonly HashSet<string> _seats = [];
    private int _clicks;

    public bool Add(string seat)
    {
        _clicks++;
        return _seats.Add(seat);
    }

    public void UnionWith(IEnumerable<string> seats)
    {
        var more = seats.ToList();
        _clicks += more.Count;
        _seats.UnionWith(more);
    }

    public bool Contains(string seat)
    {
        return _seats.Contains(seat);
    }

    public int Count => _seats.Count;

    public int Clicks => _clicks;

    public HashSet<string> SeatSet => _seats;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s08` - na snapshotach 14 testów zielonych. Testy `Start...` sięgają po API zbioru przez `object` (`Assert.IsAssignableFrom<HashSet<string>>((object)selection)`), więc projekt testów kompiluje się dla każdego kroku w Start, a po naprawie na żywo te dwa testy robią się czerwone - to dowód, że Start nie jest już zbiorem.
**Co powiedzieć:** klasa nie ma już typu bazowego ani interfejsu, przez który dałoby się ominąć licznik. Właściwość `SeatSet` wydaje jednak delegata na zewnątrz: `SeatSet.Add("Z1")` omija licznik (test `GeneratedGetterLeaksTheDelegate`).
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s08 0 1`

### Krok 2: Encapsulate Collection i wąska fasada

**Zmiany:**

1. Usuwamy `SeatSet` (Safe Delete, ⌘⌦), a zamiast niej dodajemy właściwość `Seats`, która zwraca niemodyfikowalną kopię `_order.ToList().AsReadOnly()` (Encapsulate Collection).
2. Dodajemy pole `_order` typu `List<string>`, które pamięta kolejność wyboru, bo `HashSet` jej nie gwarantuje. `Add(...)` dopisuje do niego miejsce tylko wtedy, gdy nie było jeszcze wybrane.
3. Klasę oznaczamy jako `sealed`, żeby nikt nie mógł po niej dziedziczyć i wprowadzić z powrotem błędu z licznikiem.
4. `UnionWith(...)` zapisujemy jako pętlę po własnej metodzie `Add(...)`, więc kliknięcia są liczone w jednym miejscu. Wywoływanie własnej metody na `this` jest bezpieczne, bo klasa jest `sealed` i obie metody należą do nas.

**Przed (`SeatSelection.cs`):**

```csharp
public class SeatSelection
{
    private readonly HashSet<string> _seats = [];
    private int _clicks;

    public bool Add(string seat)
    {
        _clicks++;
        return _seats.Add(seat);
    }

    public void UnionWith(IEnumerable<string> seats)
    {
        var more = seats.ToList();
        _clicks += more.Count;
        _seats.UnionWith(more);
    }

    public bool Contains(string seat)
    {
        return _seats.Contains(seat);
    }

    public int Count => _seats.Count;

    public int Clicks => _clicks;

    public HashSet<string> SeatSet => _seats;
}
```

**Po (`SeatSelection.cs`):**

```csharp
public sealed class SeatSelection
{
    private readonly HashSet<string> _seats = [];
    private readonly List<string> _order = [];
    private int _clicks;

    public bool Add(string seat)
    {
        _clicks++;
        if (!_seats.Add(seat))
        {
            return false;
        }
        _order.Add(seat);
        return true;
    }

    public void UnionWith(IEnumerable<string> seats)
    {
        foreach (var seat in seats)
        {
            Add(seat);
        }
    }

    public bool Contains(string seat)
    {
        return _seats.Contains(seat);
    }

    public int Count => _seats.Count;

    public int Clicks => _clicks;

    public IReadOnlyList<string> Seats => _order.ToList().AsReadOnly();
}
```

**Uruchom:** test zielony. `SolutionIsNarrowFacadeWithDefensiveCopy`: modyfikacja zwróconej listy rzuca `NotSupportedException`, a `SeatSelection` nie jest `ISet<string>`.
**Co powiedzieć:** świadomie tracimy przypisywalność do `ISet<string>`, `Remove`/`Clear`/`IntersectWith` i `SetEquals` zbioru. Tę listę trzeba wypisać i uzgodnić z klientami - to nie jest zgodny zamiennik publicznego zbioru.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s08 1 2`

### Rozwiązanie i uzasadnienie

Klasa `sealed` z prywatnym zbiorem, jawnym API i defensywną kopią. Licznik nie zależy od tego, przez jaki typ ktoś trzyma obiekt, ani od szczegółów implementacji `HashSet`.

### Pułapki

- `new` na metodzie to ukrycie, nie nadpisanie: wynik zależy od typu referencji, a kolekcja przekazana jako `ISet<T>`, `ICollection<T>` albo `IEnumerable<T>` zawsze używa metod bazy. Kompilator o tym nie ostrzega - `new` służy właśnie do uciszenia ostrzeżenia.
- Self-use w bibliotece nie jest częścią kontraktu - przy dziedziczeniu po klasie z metodami wirtualnymi (np. `Collection<T>` z `InsertItem`) wynik zależy od tego, która metoda woła którą.
- Metoda delegata zwracająca obiekt (np. `GetEnumerator()`, `AsReadOnly()`, widok kolekcji) zwraca obiekt delegata, nie wrappera - zmiany omijają logikę.
- `lock (this)` w wrapperze blokuje inny obiekt niż delegat.
- Znika odziedziczone `SetEquals`, więc porównania zbiorów u klientów przestają się kompilować. Sam `HashSet<T>` nie nadpisuje `Equals`/`GetHashCode`, ale gdy klasa bazowa to robi, delegowanie zmienia też równość obiektów.

### Pytanie do sali

Które testy wykryłyby, że wrapper przypadkiem zwraca delegata? Spy, callback, a może test tożsamości `this`?

## Scena s09. Overriding a overloading - pułapka po Extract Superclass

**Temat ze slajdów:** 5. Pułapki języka: kto wybiera metodę i kiedy
**Namespace:** `Training.Workshop.M5.S09Overloading` · **Test:** `scripts/warsztat.sh --lang cs test m5/s09`
**Czas:** ~10 min

### W skrócie

**Co robimy:** Po Extract Superclass `PriceList` ma przeciążenia `Price(Ticket)` i `Price(StudentTicket)`, a klient z `IReadOnlyList<Ticket>` zawsze trafia w wersję bazową, więc student płaci pełną cenę. Zamieniamy przeciążenie na wirtualną właściwość `DiscountPercent` i poprawiamy `Equals(Ticket)` na prawdziwe `override Equals(object?)`.

**Zasada:** Overriding działa dynamicznie: CLR wybiera implementację według klasy obiektu i rzutowanie tego nie wyłącza. Overloading wybiera kompilator według typu deklarowanego, a decyzja zostaje zapisana w IL klienta. Reguła bezpieczeństwa: zachowanie zależne od typu umieszczamy w override - w C# słowo `override` jest obowiązkowe, więc kompilator pilnuje, że naprawdę coś nadpisujemy.

**Efekt:** Zachowanie świadomie się zmienia: student dostaje zniżkę niezależnie od typu referencji, a `Contains` znajduje równy bilet. Test równoważności tego nie wykrył, bo testował przez typ konkretny - dlatego testy przez typ bazowy są obowiązkowe.

**Różnica względem Javy:** pułapka przeciążeń jest identyczna. Przy `Equals`: `public bool Equals(Ticket other)` bez `override` to przeciążenie, a `List<T>.Contains` używa `EqualityComparer<T>.Default`, który dla typu bez `IEquatable<T>` woła `Equals(object)` - przeciążenia nie widzi. Rozwiązanie to `override Equals(object?)` z `GetType()` i `GetHashCode` z `HashCode.Combine`. `discountPercent()` to wirtualna właściwość `DiscountPercent`.

### Co widzimy

Stan po Extract Superclass: `StudentTicket : Ticket`. `PriceList` ma dwa przeciążenia `Price(Ticket)` i `Price(StudentTicket)`. Dopóki klient miał `List<StudentTicket>`, działało. Po migracji na `IReadOnlyList<Ticket>` ten sam tekst `_priceList.Price(ticket)` wybiera `Price(Ticket)`, bo przeciążenie wybiera kompilator po typie deklarowanym. Student płaci pełną cenę.

```csharp
public Money Total(IReadOnlyList<Ticket> tickets)
{
    ...
    total = total.Plus(_priceList.Price(ticket));   // zawsze Price(Ticket)
```

Druga pułapka: `public bool Equals(Ticket other)` to przeciążenie, nie override - `Contains` go nie widzi.

### Krok 1: Replace Overloading with Overriding

**Zmiany:**

1. W klasie `Ticket` dodajemy wirtualną właściwość `DiscountPercent`, która zwraca 0. Od tej chwili każdy bilet sam podaje swoją zniżkę.
2. W klasie `StudentTicket` nadpisujemy `DiscountPercent` i zwracamy 25 (Generate > Overriding Members, ⌘N). CLR wybierze tę wersję według klasy obiektu, nawet gdy zmienna ma typ `Ticket`.
3. Metoda `PriceList.Price(Ticket)` liczy teraz cenę ze zniżką odczytaną z `ticket.DiscountPercent`, zamiast zwracać samą cenę bazową.
4. Przeciążenie `Price(StudentTicket)` usuwamy, bo nie jest już potrzebne (Safe Delete, ⌘⌦). Klasa `Checkout` się nie zmienia: ten sam kod klienta zaczyna liczyć poprawnie.

**Przed (`PriceList.cs`):**

```csharp
public sealed class PriceList
{
    public Money Price(Ticket ticket)
    {
        return ticket.BasePrice;
    }

    public Money Price(StudentTicket ticket)
    {
        return ticket.BasePrice.Minus(ticket.BasePrice.Percent(25));
    }
}
```

**Po (`PriceList.cs`):**

```csharp
public sealed class PriceList
{
    public Money Price(Ticket ticket)
    {
        return ticket.BasePrice.Minus(ticket.BasePrice.Percent(ticket.DiscountPercent));
    }
}
```

**Przed (`StudentTicket.cs`):**

```csharp
public class StudentTicket : Ticket
{
    public StudentTicket(string title, Money basePrice) : base(title, basePrice)
    {
    }
}
```

**Po (`StudentTicket.cs`):**

```csharp
public class StudentTicket : Ticket
{
    public StudentTicket(string title, Money basePrice) : base(title, basePrice)
    {
    }

    public override int DiscountPercent => 25;
}
```

**Po (`Ticket.cs`, nowa właściwość):**

```csharp
public virtual int DiscountPercent => 0;
```

(pozostałe składowe klasy `Ticket` bez zmian, także błędne `Equals(Ticket)`, którym zajmuje się krok 2)

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s09` - `StartPicksOverloadByDeclaredType` czerwony po naprawie Start (pułapka usunięta), `OverridingDispatchesOnRuntimeClass` zielony: 58.75 zamiast 65.00.
**Co powiedzieć:** dyspozycja dynamiczna wybiera implementację według klasy obiektu, a rzutowanie na nadtyp tego nie wyłącza. Przeciążenie to decyzja kompilatora, zapisana na stałe w IL klienta.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s09 0 1`

### Krok 2: override Equals(object?) i GetHashCode

**Zmiany:**

1. W klasie `Ticket` usuwamy metodę `Equals(Ticket other)`. Miała inny typ parametru niż `object.Equals(object)`, więc była przeciążeniem i kolekcje jej nie wywoływały.
2. W jej miejsce wstawiamy `override Equals(object? other)`, które porównuje `GetType()` oraz pola `_title` i `_basePrice` (Generate > Equality Members, ⌘N).
3. Dodajemy `GetHashCode()` liczone z tych samych pól przez `HashCode.Combine`, żeby równe bilety miały ten sam skrót. Bez tej metody kompilator zgłasza CS0659, a w tym projekcie ostrzeżenia są błędami.
4. Metoda `Checkout.AlreadyInCart` się nie zmienia: `cart.Contains(ticket)` samo wywołuje `Equals(object)`.

**Przed (`Ticket.cs`):**

```csharp
public bool Equals(Ticket other)
{
    return _title == other._title && _basePrice.Equals(other._basePrice);
}
```

**Po (`Ticket.cs`):**

```csharp
public override bool Equals(object? other)
{
    return other != null && GetType() == other.GetType()
        && _title == ((Ticket)other)._title && _basePrice.Equals(((Ticket)other)._basePrice);
}

public override int GetHashCode()
{
    return HashCode.Combine(_title, _basePrice);
}
```

(pozostałe składowe klasy `Ticket` oraz klasy `PriceList`, `StudentTicket` i `Checkout` bez zmian)

**Uruchom:** test zielony - `AlreadyInCart` znajduje równy bilet.
**Co powiedzieć:** `override` zamienia cichy błąd przeciążenia w błąd kompilacji: `override bool Equals(Ticket other)` się nie skompiluje, bo nie ma czego nadpisać. W C# to słowo jest obowiązkowe przy każdym nadpisaniu. Po Pull Up metoda w podklasie może nagle zacząć nadpisywać metodę z bazy albo przestać to robić, a kompilator to zgłosi.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s09 1 2`

### Rozwiązanie i uzasadnienie

Zniżka jest zachowaniem biletu (override), a nie decyzją kalkulatora (overload). Jedno `Price(Ticket)` działa poprawnie dla każdego typu deklarowanego.

### Pułapki

- Po Pull Up / Extract Superclass ten sam kod źródłowy może wybrać inne przeciążenie - testy przez typ bazowy to wykrywają, testy przez typ konkretny nie (`S09EquivalenceTest` jest zielony nawet dla Start!).
- Stare skompilowane assembly klienta woła dawną sygnaturę przeciążenia, nawet gdy dodamy nowe, "lepsze".
- `Equals` porównujące `is` zamiast `GetType()` łamie symetrię między bazą a podklasą.
- Implementacja `IEquatable<Ticket>` bez `override Equals(object)` daje dwa różne pojęcia równości: `List.Contains` użyje jednego, `ArrayList` albo `object.Equals` - drugiego.

### Pytanie do sali

Dlaczego test równoważności tej sceny przechodzi dla Start, mimo że Start liczy źle?

## Scena s10. Ukrywanie pól i metod static

**Temat ze slajdów:** 5. Pułapki języka: kto wybiera metodę i kiedy
**Namespace:** `Training.Workshop.M5.S10FieldHiding` · **Test:** `scripts/warsztat.sh --lang cs test m5/s10`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `StudentTicket` redeklaruje pole `Type` i statyczne `Category()` z `Ticket` (ze słowem `new`), więc `Label()` dla studenta zwraca `"BILET: NORMAL"`. Zastępujemy dwa sloty jednym prywatnym polem ustawianym przez konstruktor bazy, a `Category()` robimy wirtualną metodą instancji.

**Zasada:** Pola i metody `static` nie są polimorficzne: są wiązane w czasie kompilacji według typu, w którym stoi odwołanie. Ukryte pole to dwa niezależne sloty w jednym obiekcie. Reguła: stan przekazujemy przez `base(...)`, a zachowanie zależne od obiektu musi być wirtualną metodą instancji.

**Efekt:** Zachowanie świadomie się zmienia: `Label()` studenta zwraca `"BILET ULGOWY: STUDENT"` bez względu na typ referencji. Znika też ryzyko, że Pull Up Field bez usunięcia deklaracji w podklasie po cichu stworzy ukrycie.

**Różnica względem Javy:** C# wymaga słowa `new` przy ukrywaniu pola i metody statycznej (bez niego ostrzeżenie CS0108, u nas błąd), więc pułapka jest w kodzie "podpisana". Ale `new` tylko ucisza kompilator - zachowanie jest takie samo jak w Javie: dwa sloty, wiązanie statyczne. Pole to publiczne pole `Type` (jak javowe pole pakietowe), a `category()` to `Category()`.

### Co widzimy

`StudentTicket` deklaruje pole `Type` i statyczne `Category()` o tych samych nazwach co `Ticket`. Wygląda na nadpisanie, ale to ukrycie. `Label()` jest skompilowane w `Ticket`, więc dla studenta zwraca `"BILET: NORMAL"`.

```csharp
public class StudentTicket : Ticket
{
    public new string Type = "STUDENT";

    public static new string Category()
    {
        return "BILET ULGOWY";
    }
}

var student = new StudentTicket();
Ticket sameObject = student;
student.Type      // "STUDENT"
sameObject.Type   // "NORMAL" - drugi slot w tym samym obiekcie
```

Testy `Start...` czytają oba sloty refleksją, żeby projekt testów kompilował się także po naprawie na żywo.

### Krok 1: Jedno pole zamiast dwóch slotów

**Zmiany:**

1. W klasie `Ticket` publiczne pole `Type` zamieniamy na prywatne pole `_type` ze słowem `readonly` i właściwość `Type` tylko do odczytu (Encapsulate Field, ⌃T).
2. Wartość pola ustawia teraz konstruktor `protected Ticket(string type)`. Publiczny konstruktor bez parametrów przekazuje mu `"NORMAL"`, więc zwykłe `new Ticket()` działa jak dotąd.
3. W klasie `StudentTicket` usuwamy drugie pole `Type` oznaczone słowem `new` (Safe Delete, ⌘⌦), a wartość `"STUDENT"` przekazujemy do bazy przez `base("STUDENT")`. W obiekcie zostaje jedno pole zamiast dwóch.

**Przed (`Ticket.cs`):**

```csharp
public class Ticket
{
    public string Type = "NORMAL";

    public static string Category()
    {
        return "BILET";
    }

    public string Label()
    {
        return Category() + ": " + Type;
    }
}
```

**Po (`Ticket.cs`):**

```csharp
public class Ticket
{
    private readonly string _type;

    public Ticket() : this("NORMAL")
    {
    }

    protected Ticket(string type)
    {
        _type = type;
    }

    public string Type => _type;

    public static string Category()
    {
        return "BILET";
    }

    public string Label()
    {
        return Category() + ": " + _type;
    }
}
```

**Przed (`StudentTicket.cs`):**

```csharp
public class StudentTicket : Ticket
{
    public new string Type = "STUDENT";

    public static new string Category()
    {
        return "BILET ULGOWY";
    }
}
```

**Po (`StudentTicket.cs`):**

```csharp
public class StudentTicket : Ticket
{
    public StudentTicket() : base("STUDENT")
    {
    }

    public static new string Category()
    {
        return "BILET ULGOWY";
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s10` - testy `Start...` czerwone po naprawie Start, `Step1FixesFieldButStaticIsStillHidden` zielony: `"BILET: STUDENT"`.
**Co powiedzieć:** pole ukryte to dwa niezależne sloty. Który zobaczysz, zależy od typu referencji. Stan przekazujemy przez konstruktor, a nie redeklarujemy - `new` na polu to prawie zawsze błąd projektu.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s10 0 1`

### Krok 2: Category() jako metoda instancji

**Zmiany:**

1. W klasie `Ticket` zamieniamy `static` na `virtual` przy metodzie `Category()`. Staje się ona metodą instancji, którą podklasa może nadpisać (Make Method Non-Static, ⌃T; słowo `virtual` dopisujemy ręcznie).
2. W klasie `StudentTicket` zamieniamy `static new` na `override`. Metoda przestaje ukrywać wersję z bazy i zaczyna ją nadpisywać.
3. Treść `Label()` się nie zmienia, ale wywołanie `Category()` w jej wnętrzu wybiera teraz wersję według klasy obiektu.

**Przed (`Ticket.cs`):**

```csharp
public static string Category()
{
    return "BILET";
}

public string Label()
{
    return Category() + ": " + _type;
}
```

**Po (`Ticket.cs`):**

```csharp
public virtual string Category()
{
    return "BILET";
}

public string Label()
{
    return Category() + ": " + _type;
}
```

**Przed (`StudentTicket.cs`):**

```csharp
public static new string Category()
{
    return "BILET ULGOWY";
}
```

**Po (`StudentTicket.cs`):**

```csharp
public override string Category()
{
    return "BILET ULGOWY";
}
```

(pole `_type`, konstruktory i właściwość `Type` bez zmian)

**Uruchom:** test zielony: `"BILET ULGOWY: STUDENT"` bez względu na typ referencji.
**Co powiedzieć:** metody statyczne są wiązane w czasie kompilacji według typu, w którym stoi wywołanie. Jeśli zachowanie ma zależeć od obiektu, musi być wirtualną metodą instancji, a `override` potwierdza, że coś naprawdę nadpisujemy.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s10 1 2`

### Rozwiązanie i uzasadnienie

Jedno prywatne pole, jedna polimorficzna metoda. `Label()` daje ten sam wynik dla `Ticket t = new StudentTicket()` i `StudentTicket s`.

### Pułapki

- Pull Up Field bez usunięcia deklaracji w podklasie tworzy ukrycie zamiast przeniesienia. Kompilator ostrzeże (CS0108), ale "naprawa" przez `new` utrwala dwa sloty.
- `lock (typeof(Ticket))` albo blokada na statycznym obiekcie w klasie deklarującej - Pull Up takiej metody zmienia obiekt blokady (dwie podklasy zaczynają dzielić jedną blokadę). To odpowiednik javowego `static synchronized`.
- Pola statyczne w klasach generycznych są osobne dla każdego `T` (`Ticket<A>.Count` i `Ticket<B>.Count` to dwa sloty) - Pull Up do generycznej bazy potrafi rozdzielić stan, który był wspólny.
- W C# wywołanie statycznej metody przez instancję (`ticket.Category()`) to błąd kompilacji CS0176, więc tej javowej pomyłki nie ma - ale wywołanie przez nazwę podklasy (`StudentTicket.Category()`) nadal wiąże się statycznie.

### Pytanie do sali

Gdzie w waszym kodzie są stałe `const` albo `static readonly` redeklarowane w podklasach słowem `new`? Czy ktoś czyta je przez typ bazowy?

## Scena s11. Konstruktor wołający metodę nadpisywalną

**Temat ze slajdów:** 5. Pułapki języka: konstruktor i zamknięta hierarchia
**Namespace:** `Training.Workshop.M5.S11ConstructorCall` · **Test:** `scripts/warsztat.sh --lang cs test m5/s11`
**Czas:** ~8 min

### W skrócie

**Co robimy:** Konstruktor `Ticket` woła wirtualne `Describe()`, a `VipTicket` czyta w nim pole, które nie jest jeszcze przypisane, więc etykieta na zawsze ma pusty salonik. Najpierw naprawiamy lokalnie inicjalizatorem pola w konstruktorze głównym (wykonuje się przed konstruktorem bazy), potem strukturalnie: etykieta liczona na żądanie.

**Zasada:** Konstruktor bazy wykonuje się przed ciałem konstruktora podklasy, więc wywołany z niego override widzi obiekt w połowie zbudowany. C# pozwala przypisać pole wcześniej - inicjalizatory pól wykonują się przed wywołaniem konstruktora bazy - ale to naprawa lokalna, o której każda podklasa musi pamiętać. Reguła: konstruktor tylko przypisuje pola i nie woła metod wirtualnych.

**Efekt:** Zachowanie świadomie się zmienia: etykieta VIP zawiera salonik, a poprawność nie zależy od kolejności inicjalizacji. Kosztem jest liczenie etykiety przy każdym wywołaniu zamiast raz w konstruktorze.

**Różnica względem Javy:** odpowiednikiem prologu konstruktora z Javy 25 (JEP 513, przypisanie pola przed `super(...)`) jest w C# konstruktor główny (primary constructor) z inicjalizatorem pola: inicjalizatory pól wykonują się **przed** konstruktorem bazy. Oczekiwany tekst pułapki to `"Miejsce K12 (VIP: )"` zamiast javowego `"... (VIP: null)"`, bo w C# `null` sklejony z napisem daje pusty napis. Analiza nullable niczego nie zgłasza: pole ma typ `string`, nie `string?` - adnotacje "kłamią" w trakcie konstrukcji. Kompilator C# nie ma odpowiednika `-Xlint:this-escape`; najbliższa jest reguła analizatora CA2214 (wspomniana w komentarzu, niewłączona w buildzie), więc scena kompiluje się bez ostrzeżeń.

### Co widzimy

Konstruktor `Ticket` zapamiętuje etykietę, wołając `Describe()`. `VipTicket` nadpisuje `Describe()` i używa pola `_lounge`, które w tym momencie jest jeszcze `null` - konstruktor bazy kończy się, zanim ciało konstruktora podklasy przypisze swoje pola.

```csharp
public Ticket(string seat)
{
    _seat = seat;
    _label = Describe();       // CA2214: Do not call overridable methods in constructors
}
```

`new VipTicket("K12", "Salonik A").Label()` zwraca `"Miejsce K12 (VIP: )"` - na zawsze, bo wynik jest w polu `readonly`.

### Krok 1: Szybka naprawa - inicjalizator pola w konstruktorze głównym

**Zmiany:**

1. Konstruktor klasy `VipTicket` zamieniamy na konstruktor główny: `class VipTicket(string seat, string lounge) : Ticket(seat)` (Convert to primary constructor, ⌥⏎).
2. Pole `_lounge` dostaje wartość w inicjalizatorze (`_lounge = lounge`), a nie w ciele konstruktora. C# wykonuje inicjalizatory pól przed konstruktorem klasy bazowej.
3. Dzięki temu pole ma już wartość, gdy konstruktor `Ticket` woła `Describe()`, i etykieta zawiera nazwę saloniku. Klasy `Ticket` nie zmieniamy, więc jej konstruktor nadal woła metodę wirtualną.

**Przed (`VipTicket.cs`):**

```csharp
public class VipTicket : Ticket
{
    private readonly string _lounge;

    public VipTicket(string seat, string lounge) : base(seat)
    {
        _lounge = lounge;
    }

    protected override string Describe()
    {
        return base.Describe() + " (VIP: " + _lounge + ")";
    }
}
```

**Po (`VipTicket.cs`):**

```csharp
public class VipTicket(string seat, string lounge) : Ticket(seat)
{
    private readonly string _lounge = lounge;

    protected override string Describe()
    {
        return base.Describe() + " (VIP: " + _lounge + ")";
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s11` - `StartSubclassSeesUninitializedField` czerwony po naprawie Start (pułapka usunięta), `FieldInitializerRunsBeforeBaseConstructor` i pozostałe zielone.
**Co powiedzieć:** naprawa działa, bo inicjalizatory pól wykonują się przed konstruktorem bazy. Jest jednak lokalna i krucha: każda następna podklasa musi pamiętać, żeby nie przypisywać pól w ciele konstruktora. Wywołanie metody wirtualnej w konstruktorze `Ticket` zostaje.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s11 0 1`

### Krok 2: Konstruktor bez wywołań wirtualnych

**Zmiany:**

1. W klasie `Ticket` usuwamy pole `_label` i jego przypisanie w konstruktorze (Replace Field with Query; w Riderze: Inline na polu, ⌥⌘N). Konstruktor tylko zapisuje `_seat`.
2. Metoda `Label()` wywołuje teraz `Describe()` w chwili, gdy ktoś prosi o etykietę, czyli po zakończeniu budowania obiektu.
3. W klasie `VipTicket` przywracamy zwykły konstruktor z `: base(seat)` i przypisaniem pola w ciele. Kolejność inicjalizacji nie ma już wpływu na wynik.

**Przed (`Ticket.cs`):**

```csharp
public class Ticket
{
    private readonly string _seat;
    private readonly string _label;

    public Ticket(string seat)
    {
        _seat = seat;
        _label = Describe();
    }

    protected virtual string Describe()
    {
        return "Miejsce " + _seat;
    }

    public string Label()
    {
        return _label;
    }
}
```

**Po (`Ticket.cs`):**

```csharp
public class Ticket
{
    private readonly string _seat;

    public Ticket(string seat)
    {
        _seat = seat;
    }

    protected virtual string Describe()
    {
        return "Miejsce " + _seat;
    }

    public string Label()
    {
        return Describe();
    }
}
```

**Przed (`VipTicket.cs`):**

```csharp
public class VipTicket(string seat, string lounge) : Ticket(seat)
{
    private readonly string _lounge = lounge;

    protected override string Describe()
    {
        return base.Describe() + " (VIP: " + _lounge + ")";
    }
}
```

**Po (`VipTicket.cs`):**

```csharp
public class VipTicket : Ticket
{
    private readonly string _lounge;

    public VipTicket(string seat, string lounge) : base(seat)
    {
        _lounge = lounge;
    }

    protected override string Describe()
    {
        return base.Describe() + " (VIP: " + _lounge + ")";
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** etykieta jest liczona na żądanie, gdy obiekt jest w pełni zbudowany. Poprawność nie zależy od kolejności inicjalizacji. Inne naprawy: przekazanie wyliczonej wartości przez parametr konstruktora albo fabryka, która woła metodę po `new`.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s11 1 2`

### Rozwiązanie i uzasadnienie

Konstruktor bazy tylko przypisuje pola. Wszystko, co może być nadpisane, wykonuje się po zakończeniu konstrukcji.

### Pułapki

- Pull Up metody, którą ktoś potem wywoła z konstruktora bazy "bo tak wygodnie".
- Kolejność inicjalizacji w C# jest inna niż w Javie: inicjalizatory pól podklasy działają przed konstruktorem bazy, a ciało konstruktora podklasy po nim. Przeniesienie przypisania z inicjalizatora do ciała konstruktora (albo odwrotnie, np. przez akcję IDE) potrafi po cichu włączyć albo wyłączyć tę pułapkę.
- Pole z inicjalizatorem, który sam czyta stan bazy albo woła metodę wirtualną, widzi bazę jeszcze niezbudowaną.
- Podklasa nie może przypisać odziedziczonego pola `readonly` - trzeba je przekazać przez konstruktor bazy.

### Pytanie do sali

Czy włączylibyście CA2214 jako błąd (`TreatWarningsAsErrors`) w buildzie legacy? Ile ostrzeżeń byście dostali?

## Scena s12. Generyki i metody bridge

**Temat ze slajdów:** 5. Pułapki języka: konstruktor i zamknięta hierarchia
**Namespace:** `Training.Workshop.M5.S12BridgeMethods` · **Test:** `scripts/warsztat.sh --lang cs test m5/s12`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `RuleRegistry` rejestruje reguły cenowe refleksją, po typie parametru każdej metody `Apply`. Po wydzieleniu generycznej roli `IPriceRule<T>` każda reguła dostaje drugą metodę `Apply(ITicket)` - "most" z rzutowaniem do nieogólnego kontraktu - i rejestr się psuje, więc najpierw ją filtrujemy, a potem zastępujemy refleksję jawnym `TicketType`.

**Zasada:** Hierarchia generyczna potrzebuje wejścia nieogólnego: w Javie kompilator dokłada po erasure syntetyczną metodę bridge, w C# trzeba napisać nieogólny interfejs bazowy i jego implementację z rzutowaniem. W obu przypadkach źródło reguły "wygląda" na jedną metodę `Apply`, a refleksja widzi dwie. Reguła: kod iterujący po metodach klasy musi odróżniać metody kontraktu nieogólnego od właściwych, a najlepiej zastąpić go jawnym kontraktem.

**Efekt:** Rejestr nie używa refleksji, więc metody pomostowe przestają mieć znaczenie, a brak reguły kończy się czytelnym `InvalidOperationException`. Typ biletu i most są napisane raz, w kontrakcie `IPriceRule<T>`.

**Różnica względem Javy:** to adaptacja. .NET ma generyki reifikowane (bez erasure), więc kompilator C# nie generuje metod bridge. Ale C# nie ma też typów wieloznacznych (`PriceRule<?>`), więc żeby rejestr mógł trzymać reguły dla różnych biletów, generyczna rola `IPriceRule<in T>` dostaje nieogólny interfejs bazowy `IPriceRule` z `Apply(ITicket)`. Reguła implementuje go publiczną metodą z rzutowaniem (Rider: Implement missing members) - to ręczny "most", widoczny dla refleksji jak javowy bridge. Naprawa `!method.isBridge()` to w C# `!IsBridge(type, method)`, wyliczane z `GetInterfaceMap(typeof(IPriceRule))`. Wywołanie mostu z innym biletem rzuca `InvalidCastException` (Java: `ClassCastException`). W kroku 2 `TicketType` i most są jawnymi domyślnymi implementacjami nieogólnego kontraktu w `IPriceRule<T>` (z `typeof(T)`), więc reguły nie deklarują ich same - w Javie `ticketType()` jest w każdej regule. Dodatkowy test `SolutionRulesDeclareNoBridge` sprawdza, że reguły w rozwiązaniu mają jedną metodę `Apply`.

### Co widzimy

Reguły cenowe `StandardRule` i `StudentRule` nie mają wspólnego typu. `RuleRegistry` znajduje je refleksją: każda metoda o nazwie `Apply` rejestruje regułę pod typem swojego parametru.

```csharp
foreach (var method in type.GetMethods(BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Instance | BindingFlags.DeclaredOnly))
{
    if (method.Name == "Apply")
    {
        _rules[method.GetParameters()[0].ParameterType] = rule;
    }
}
```

Działa, dopóki w klasie reguły jest dokładnie jedna metoda `Apply`. Typy biletów (`ITicket`, `StandardTicket`, `StudentTicket`) leżą poza `Start` i `StepN` - są stabilnym kontraktem sceny.

### Krok 1: Extract Interface generycznej roli (i naprawa refleksji)

**Zmiany:**

1. Z klasy `StudentRule` wydzielamy interfejs `IPriceRule` (Extract Interface, ⌃T), a potem ręcznie robimy z niego parę. Nieogólny `IPriceRule` ma metodę `Apply(ITicket)` i pozwala trzymać różne reguły w jednym rejestrze. Generyczny `IPriceRule<in T>` dziedziczy po nim i dodaje `Apply(T)`.
2. `StudentRule` implementuje `IPriceRule<StudentTicket>`, a `StandardRule` implementuje `IPriceRule<StandardTicket>`. Każda reguła dostaje też drugą metodę `Apply(ITicket)`, która rzutuje bilet i woła właściwą wersję (Implement missing members, ⌥⏎). To jest "most".
3. Uruchamiamy test i widzimy, że jest czerwony: `SupportedTypes()` zwraca także `"ITicket"`, bo rejestr znalazł w każdej regule dwie metody `Apply`. Ten sam efekt pokazuje test `NaiveReflectionWouldRegisterBaseType`.
4. W konstruktorze `RuleRegistry` dopisujemy warunek `&& !IsBridge(type, method)`. Nowa metoda `IsBridge` sprawdza w mapie interfejsu, czy metoda tylko realizuje nieogólny kontrakt `IPriceRule`.

**Po (`IPriceRule.cs`, nowy plik):**

```csharp
public interface IPriceRule
{
    Money Apply(ITicket ticket);
}

public interface IPriceRule<in T> : IPriceRule
    where T : ITicket
{
    Money Apply(T ticket);
}
```

**Przed (`StudentRule.cs`):**

```csharp
public sealed class StudentRule
{
    public Money Apply(StudentTicket ticket)
    {
        return ticket.BasePrice.Minus(ticket.BasePrice.Percent(25));
    }
}
```

**Po (`StudentRule.cs`):**

```csharp
public sealed class StudentRule : IPriceRule<StudentTicket>
{
    public Money Apply(StudentTicket ticket)
    {
        return ticket.BasePrice.Minus(ticket.BasePrice.Percent(25));
    }

    /// <summary>Implementacja nieogólnego IPriceRule wygenerowana przez IDE (Implement missing members) - ręczny "most" z rzutowaniem.</summary>
    public Money Apply(ITicket ticket)
    {
        return Apply((StudentTicket)ticket);
    }}
```

**Przed (`StandardRule.cs`):**

```csharp
public sealed class StandardRule
{
    public Money Apply(StandardTicket ticket)
    {
        return ticket.BasePrice;
    }
}
```

**Po (`StandardRule.cs`):**

```csharp
public sealed class StandardRule : IPriceRule<StandardTicket>
{
    public Money Apply(StandardTicket ticket)
    {
        return ticket.BasePrice;
    }

    /// <summary>Implementacja nieogólnego IPriceRule wygenerowana przez IDE (Implement missing members) - ręczny "most" z rzutowaniem.</summary>
    public Money Apply(ITicket ticket)
    {
        return Apply((StandardTicket)ticket);
    }}
```

**Przed (`RuleRegistry.cs`):**

```csharp
public RuleRegistry(params object[] rules)
{
    foreach (var rule in rules)
    {
        var type = rule.GetType();
        foreach (var method in type.GetMethods(BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Instance | BindingFlags.DeclaredOnly))
        {
            if (method.Name == "Apply")
            {
                _rules[method.GetParameters()[0].ParameterType] = rule;
            }
        }
    }
}
```

**Po (`RuleRegistry.cs`):**

```csharp
public RuleRegistry(params object[] rules)
{
    foreach (var rule in rules)
    {
        var type = rule.GetType();
        foreach (var method in type.GetMethods(BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Instance | BindingFlags.DeclaredOnly))
        {
            if (method.Name == "Apply" && !IsBridge(type, method))
            {
                _rules[method.GetParameters()[0].ParameterType] = rule;
            }
        }
    }
}

private static bool IsBridge(Type type, MethodInfo method)
{
    return typeof(IPriceRule).IsAssignableFrom(type)
        && type.GetInterfaceMap(typeof(IPriceRule)).TargetMethods.Contains(method);
}
```

(pozostałe metody `RuleRegistry` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s12` - 11 testów zielonych.
**Co powiedzieć:** rola generyczna potrzebuje wejścia nieogólnego, a to wejście to druga metoda `Apply` z rzutowaniem. W Javie dokłada ją kompilator i źródło jej nie pokazuje, w C# piszemy ją sami (albo generuje ją IDE) - ale refleksja w obu językach widzi dwie metody. Wywołanie mostu z niewłaściwym biletem kończy się `InvalidCastException`.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s12 0 1`

### Krok 2: Jawny kontrakt zamiast refleksji

**Zmiany:**

1. Do nieogólnego interfejsu `IPriceRule` dodajemy właściwość `Type TicketType { get; }`, która wprost podaje obsługiwany typ biletu.
2. W `IPriceRule<T>` dopisujemy domyślne implementacje obu składowych nieogólnego kontraktu: `TicketType` zwraca `typeof(T)`, a `Apply(ITicket)` rzutuje bilet na `T`. Rzutowanie jest teraz w jednym miejscu.
3. Z `StudentRule` i `StandardRule` usuwamy ręcznie napisane metody `Apply(ITicket)` (Safe Delete, ⌘⌦). W każdej regule zostaje jedna metoda `Apply`.
4. `RuleRegistry` przyjmuje teraz `params IPriceRule[]` zamiast `params object[]`, rejestruje regułę pod typem z `TicketType` i woła `rule.Apply(ticket)` bez refleksji. Gdy nie ma reguły dla biletu, zgłasza czytelny `InvalidOperationException`.

**Przed (`IPriceRule.cs`):**

```csharp
public interface IPriceRule
{
    Money Apply(ITicket ticket);
}

public interface IPriceRule<in T> : IPriceRule
    where T : ITicket
{
    Money Apply(T ticket);
}
```

**Po (`IPriceRule.cs`):**

```csharp
public interface IPriceRule
{
    Type TicketType { get; }

    Money Apply(ITicket ticket);
}

public interface IPriceRule<in T> : IPriceRule
    where T : ITicket
{
    Type IPriceRule.TicketType => typeof(T);

    Money Apply(T ticket);

    Money IPriceRule.Apply(ITicket ticket) => Apply((T)ticket);
}
```

**Przed (`StudentRule.cs`):**

```csharp
public sealed class StudentRule : IPriceRule<StudentTicket>
{
    public Money Apply(StudentTicket ticket)
    {
        return ticket.BasePrice.Minus(ticket.BasePrice.Percent(25));
    }

    /// <summary>Implementacja nieogólnego IPriceRule wygenerowana przez IDE (Implement missing members) - ręczny "most" z rzutowaniem.</summary>
    public Money Apply(ITicket ticket)
    {
        return Apply((StudentTicket)ticket);
    }}
```

**Po (`StudentRule.cs`):**

```csharp
public sealed class StudentRule : IPriceRule<StudentTicket>
{
    public Money Apply(StudentTicket ticket)
    {
        return ticket.BasePrice.Minus(ticket.BasePrice.Percent(25));
    }
}
```

**Przed (`StandardRule.cs`):**

```csharp
public sealed class StandardRule : IPriceRule<StandardTicket>
{
    public Money Apply(StandardTicket ticket)
    {
        return ticket.BasePrice;
    }

    /// <summary>Implementacja nieogólnego IPriceRule wygenerowana przez IDE (Implement missing members) - ręczny "most" z rzutowaniem.</summary>
    public Money Apply(ITicket ticket)
    {
        return Apply((StandardTicket)ticket);
    }}
```

**Po (`StandardRule.cs`):**

```csharp
public sealed class StandardRule : IPriceRule<StandardTicket>
{
    public Money Apply(StandardTicket ticket)
    {
        return ticket.BasePrice;
    }
}
```

**Przed (`RuleRegistry.cs`):**

```csharp
private readonly Dictionary<Type, object> _rules = [];

public RuleRegistry(params object[] rules)
{
    foreach (var rule in rules)
    {
        var type = rule.GetType();
        foreach (var method in type.GetMethods(BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Instance | BindingFlags.DeclaredOnly))
        {
            if (method.Name == "Apply" && !IsBridge(type, method))
            {
                _rules[method.GetParameters()[0].ParameterType] = rule;
            }
        }
    }
}

public Money Price(ITicket ticket)
{
    var rule = _rules.GetValueOrDefault(ticket.GetType());
    var method = rule!.GetType().GetMethod("Apply", [ticket.GetType()])
        ?? throw new InvalidOperationException("brak reguły dla " + ticket.GetType().Name);
    try
    {
        return (Money)method.Invoke(rule, [ticket])!;
    }
    catch (TargetInvocationException e)
    {
        throw new InvalidOperationException("brak reguły dla " + ticket.GetType().Name, e);
    }
}

private static bool IsBridge(Type type, MethodInfo method)
{
    return typeof(IPriceRule).IsAssignableFrom(type)
        && type.GetInterfaceMap(typeof(IPriceRule)).TargetMethods.Contains(method);
}
```

**Po (`RuleRegistry.cs`):**

```csharp
private readonly Dictionary<Type, IPriceRule> _rules = [];

public RuleRegistry(params IPriceRule[] rules)
{
    foreach (var rule in rules)
    {
        _rules[rule.TicketType] = rule;
    }
}

public Money Price(ITicket ticket)
{
    if (!_rules.TryGetValue(ticket.GetType(), out var rule))
    {
        throw new InvalidOperationException("brak reguły dla " + ticket.GetType().Name);
    }
    return rule.Apply(ticket);
}
```

(metody `SupportedTypes()` i `Standard()` bez zmian)

**Uruchom:** test zielony. `SolutionReportsMissingRuleExplicitly`: brak reguły to `InvalidOperationException`. `SolutionRulesDeclareNoBridge`: reguła ma jedną metodę `Apply`.
**Co powiedzieć:** zgadywanie typu z sygnatury metody zastąpiliśmy jawnym kontraktem, a rzutowanie jest w jednym miejscu. Brak reguły to czytelny `InvalidOperationException`, a nie `NullReferenceException` z refleksji.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s12 1 2`

### Rozwiązanie i uzasadnienie

`IPriceRule<T>` z nieogólnym kontraktem `IPriceRule` (`TicketType`, `Apply(ITicket)`) zaimplementowanym raz, w interfejsie. Rejestr nie używa refleksji, więc metody pomostowe nie mają znaczenia.

### Pułapki

- Metody pomostowe pojawiają się w C# wszędzie, gdzie generyczny typ implementuje też nieogólny kontrakt: `IEnumerable<T>` + `IEnumerable.GetEnumerator()`, `IComparable<T>` + `IComparable.CompareTo(object)`, `IEquatable<T>` + `Equals(object)`. Jawna implementacja interfejsu (`IEnumerable.GetEnumerator()`) jest prywatna i ma nazwę z prefiksem interfejsu - kod szukający metod po nazwie widzi co innego niż przy implementacji publicznej.
- Przeniesienie metody w hierarchii generycznej (Pull Up do bazy z innym parametrem typu) zmienia, gdzie i czy powstaje most - kod szukający metod po nazwie widzi co innego.
- Frameworki (serializatory, kontenery DI, mappery) zwykle rozumieją mapy interfejsów i jawne implementacje - własny kod legacy iterujący po `GetMethods()` często nie.

### Pytanie do sali

Gdzie w waszym systemie ktoś iteruje po `GetMethods()` i czy odróżnia metody implementujące kontrakt nieogólny od właściwych?

## Scena s13. Hierarchie sealed i wyczerpujący switch

**Temat ze slajdów:** 5. Pułapki języka: konstruktor i zamknięta hierarchia
**Namespace:** `Training.Workshop.M5.S13Sealed` · **Test:** `scripts/warsztat.sh --lang cs test m5/s13`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Otwarta hierarchia biletów i łańcuch `is` z cichym `return 0` sprawiają, że nowy typ biletu nie dostaje zniżki bez żadnego ostrzeżenia. Zamykamy hierarchię konstruktorem `private protected` i wariantami `sealed record`, zamieniamy łańcuch na `switch` po typach z jawnym ramieniem `_ => throw new UnreachableException(...)` i dodajemy bilet dziecięcy.

**Zasada:** Zamknięta hierarchia trzyma listę wariantów w jednym miejscu, a `switch`, który wymienia każdy wariant jawnie, pozwala sprawdzić, czy obsłużono wszystkie. W C# tego sprawdzenia nie robi kompilator, tylko test (analizator) - a ramię `_` zamienia nieobsłużony wariant w głośny `UnreachableException` zamiast cichego zera. Ramię `_` zwracające wartość (odpowiednik `default`) wyłącza całą ochronę.

**Efekt:** Zachowanie świadomie się zmienia: obce typy biletów spoza assembly nie przejdą, a nowy wariant bez obsługi to czerwony test i wyjątek zamiast cichego zera. Kosztem jest zamknięcie hierarchii dla implementacji spoza assembly i ryzyko `UnreachableException` w kodzie, którego nikt nie sprawdził.

**Różnica względem Javy:** to adaptacja. C# nie ma `sealed interface ... permits` ani sprawdzania wyczerpania `switch` dla hierarchii klas. Start to otwarta hierarchia `abstract record Ticket(Money BasePrice)` (konstruktor `protected` - każdy, także w innym assembly, może dopisać wariant). Krok 1 zamyka ją konstruktorem `private protected` i wariantami `sealed record`. W kroku 2 `switch` po typach **musi** mieć ramię `_` - bez niego kompilator zgłasza CS8509 ("switch nie obsługuje wszystkich wartości") zawsze, nawet dla kompletu wariantów - więc `_ => throw new UnreachableException(...)` to jawny odpowiednik niejawnego `MatchException` z Javy. Wyczerpanie sprawdza dodatkowy test Roslyn `ExhaustivenessCheckFlagsUnhandledVariant`: czyta `switch` w `PriceCalculator.cs` i porównuje obsłużone typy z wariantami w assembly. Zamiast `java.lang.reflect.Proxy` obcy wariant `ChildTicket` jest kompilowany w pamięci w osobnym assembly "Outside".

### Co widzimy

Otwarta hierarchia `Ticket` z rekordami `StandardTicket`, `StudentTicket`, `SeniorTicket` i kalkulator z łańcuchem `is` zakończonym cichym `return 0`.

```csharp
public abstract record Ticket(Money BasePrice);

if (ticket is StudentTicket)
{
    return 25;
}
else if (ticket is SeniorTicket)
{
    return 30;
}
return 0;
```

`StartSilentlyGivesUnknownTicketNoDiscount` kompiluje w pamięci osobne assembly "Outside" z nowym typem biletu (dziecięcy, 40%) dziedziczącym po `Start.Ticket` - dostaje 0% zniżki bez żadnego ostrzeżenia.

### Krok 1: Zamknięcie hierarchii - konstruktor private protected i sealed record

**Zmiany:**

1. Rekord pozycyjny `Ticket(Money BasePrice)` zamieniamy ręcznie na zwykły `abstract record Ticket` z właściwością `BasePrice` tylko do odczytu.
2. Konstruktor oznaczamy jako `private protected`. Może go wywołać tylko podtyp z tego samego assembly, więc nikt z zewnątrz nie dopisze własnego biletu.
3. Wariantów nie zmieniamy, bo `StandardTicket`, `StudentTicket` i `SeniorTicket` są już typu `sealed record`. Kalkulator `PriceCalculator` zostaje z łańcuchem `is`; poprawimy go w kroku 2.

**Przed (`Ticket.cs`):**

```csharp
public abstract record Ticket(Money BasePrice);
```

**Po (`Ticket.cs`):**

```csharp
public abstract record Ticket
{
    private protected Ticket(Money basePrice)
    {
        BasePrice = basePrice;
    }

    public Money BasePrice { get; }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s13` - 17 testów zielonych; po naprawie Start na żywo `StartSilently...` robi się czerwony (obce assembly się nie skompiluje), reszta zielona.
**Co powiedzieć:** warianty mogą teraz powstawać tylko w jednym assembly: `SealedHierarchyListsAllVariants` pokazuje, że kod spoza assembly dostaje błąd CS0122 (konstruktor niedostępny). Samo zamknięcie nie naprawia kalkulatora - łańcuch `if` nie jest wyczerpujący.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s13 0 1`

### Krok 2: switch po typach z UnreachableException

**Zmiany:**

1. W metodzie `PriceCalculator.DiscountPercent` zamieniamy łańcuch `is` na wyrażenie `switch` po typie biletu (Convert to 'switch' expression, ⌥⏎).
2. Wymieniamy jawnie każdy wariant, także `StandardTicket` ze zniżką 0.
3. Ostatnie ramię `_` nie zwraca zera, tylko rzuca `UnreachableException` z nazwą typu. Nieobsłużony wariant kończy się więc głośnym błędem, a nie brakiem zniżki.

**Przed (`PriceCalculator.cs`):**

```csharp
public int DiscountPercent(Ticket ticket)
{
    if (ticket is StudentTicket)
    {
        return 25;
    }
    else if (ticket is SeniorTicket)
    {
        return 30;
    }
    return 0;
}
```

**Po (`PriceCalculator.cs`):**

```csharp
public int DiscountPercent(Ticket ticket)
{
    return ticket switch
    {
        StandardTicket => 0,
        StudentTicket => 25,
        SeniorTicket => 30,
        _ => throw new UnreachableException("nieobsłużony wariant biletu: " + ticket.GetType().Name),
    };
}
```

(metoda `Price` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** każdy wariant jest wymieniony jawnie, także ten z zerową zniżką. Ramię `_` nie zwraca wartości "na wszelki wypadek", tylko rzuca - to deklaracja, że tu nie da się dojść. Kompilator C# nie sprawdzi, czy wymieniliśmy wszystkie warianty, więc robi to test Roslyn `ExhaustivenessCheckFlagsUnhandledVariant`.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s13 1 2`

### Krok 3: Nowy typ biletu i test wyczerpania

**Zmiany:**

1. Tworzymy rekord `ChildTicket` (bilet dziecięcy), który dziedziczy po `Ticket`. Kompilacja przechodzi, choć `PriceCalculator` nie zna tego typu. W Javie w tym miejscu kompilator zgłosiłby błąd.
2. W C# brak obsługi wykrywa test `ExhaustivenessCheckFlagsUnhandledVariant`. Sprawdza on gotowe snapshoty: zestawia kalkulator ze `Step2` z hierarchią ze `Step3` i znajduje nieobsłużony `ChildTicket`. Pokaż ten test sali, bo przy zmianach na żywo w `Start` nic nie zrobi się czerwone.
3. W wyrażeniu `switch` dodajemy ramię `ChildTicket => 40`.

**Po (`ChildTicket.cs`, nowy plik):**

```csharp
public sealed record ChildTicket(Money BasePrice) : Ticket(BasePrice);
```

**Przed (`PriceCalculator.cs`):**

```csharp
public int DiscountPercent(Ticket ticket)
{
    return ticket switch
    {
        StandardTicket => 0,
        StudentTicket => 25,
        SeniorTicket => 30,
        _ => throw new UnreachableException("nieobsłużony wariant biletu: " + ticket.GetType().Name),
    };
}
```

**Po (`PriceCalculator.cs`):**

```csharp
public int DiscountPercent(Ticket ticket)
{
    return ticket switch
    {
        StandardTicket => 0,
        StudentTicket => 25,
        SeniorTicket => 30,
        ChildTicket => 40,
        _ => throw new UnreachableException("nieobsłużony wariant biletu: " + ticket.GetType().Name),
    };
}
```

(klasa `Ticket` bez zmian: w C# nie ma listy wariantów, którą trzeba uzupełnić)

**Uruchom:** test zielony: bilet dziecięcy z ceną bazową 25.00 kosztuje 15.00.
**Co powiedzieć:** zamknięta hierarchia plus kontrola wyczerpania zamieniają ciche błędy w czerwone testy. Ale tylko tam, gdzie ktoś ją uruchomi - test `OldSwitchThrowsUnreachableExceptionForNewVariant` buduje `PriceCalculator` ze Step2 razem z hierarchią ze Step3: w C# kompiluje się bez błędu (nawet rekompilacja nie pomaga, w odróżnieniu od Javy), a `switch` rzuca `UnreachableException`.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s13 2 3`

### Rozwiązanie i uzasadnienie

Hierarchia zamknięta w assembly (`private protected` + `sealed record`) i `switch` wymieniający każdy wariant jawnie, z ramieniem `_` rzucającym `UnreachableException`. Wariant dodany w źródle jest obsłużony, bo inaczej test wyczerpania jest czerwony, a w runtime - wyjątek zamiast cichego zera.

### Pułapki

- Ramię `_ => 0` (odpowiednik `default`) w `switch` po zamkniętej hierarchii wyłącza ochronę - wracamy do cichego błędu. Test wyczerpania go nie odróżni od `throw`, jeśli nie sprawdza treści ramienia.
- Zamknięcie przez `private protected` działa na poziomie assembly: każdy kod w tym samym projekcie (a przez `InternalsVisibleTo` także w projektach testów) może dopisać wariant. Pośrednia klasa bazowa (Extract Superclass w środku hierarchii) zmienia oba poziomy.
- Nowy wariant jest zgodny binarnie, a każdy skompilowany wcześniej `switch` - w tym w osobnych assembly i wtyczkach - rzuci `UnreachableException`. W C# nawet przebudowanie go nie zgłosi błędu.

### Pytanie do sali

Kiedy otwarta hierarchia jest lepsza niż zamknięta? Kto w waszym systemie dopisuje implementacje spoza assembly?

## Scena s14. Współdzielenie implementacji a podtypowanie

**Temat ze slajdów:** 5. Dziedziczenie to obietnica, a nie sposób na wspólny kod; 5.7. Kompozycja: co się przy tym zmienia
**Namespace:** `Training.Workshop.M5.S14Reuse` · **Test:** `scripts/warsztat.sh --lang cs test m5/s14`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `CorporateAccount` dziedziczy po `LoyaltyAccount` tylko po to, by nie pisać drugi raz naliczania punktów, i blokuje wyjątkiem wymianę punktów na bilet. Wydzielamy logikę punktów do `PointsLedger`, zrywamy dziedziczenie, a raportowi dajemy wspólną rolę `IPointsHolder`.

**Zasada:** Wspólny kod uzasadnia współpracownika, a dziedziczenie dopiero wspólny kontrakt. Podtyp musi móc wystąpić wszędzie tam, gdzie nadtyp, więc override rzucający `NotSupportedException` to podręcznikowy sygnał złamanej substytucji. Zgodna sygnatura nie dowodzi zastępowalności.

**Efekt:** Implementację współdzieli kompozycja, a kontrakt - interfejs, więc operacji, której nie da się wykonać, po prostu nie ma. Klienci, którzy przyjmowali `LoyaltyAccount` i dostawali konto firmowe, przestaną się kompilować i każdego trzeba przejrzeć.

**Różnica względem Javy:** `RedeemFreeTicket()` jest w Start i Step1 jawnie `virtual`, żeby konto firmowe mogło je nadpisać - w C# już sama konieczność dopisania `virtual` do metody bazy "tylko po to, żeby podklasa mogła odmówić" jest sygnałem ostrzegawczym. Interfejs to `IPointsHolder` z właściwościami `Owner` i `Points`, a `divideToIntegralValue(10)` to `decimal.Truncate(amount / 10)`.

### Co widzimy

`CorporateAccount : LoyaltyAccount` tylko po to, by nie pisać drugi raz naliczania punktów (1 pkt za pełne 10.00). Firma zbiera punkty do rocznego rabatu i nie wymienia ich na bilety, więc odziedziczoną operację blokuje wyjątkiem.

```csharp
public override bool RedeemFreeTicket()
{
    throw new NotSupportedException("konto firmowe nie wymienia punktów na bilety");
}
```

Zgodna sygnatura nie dowodzi zastępowalności: każdy klient `LoyaltyAccount` może dostać ten obiekt i wybuchnąć.

### Krok 1: Extract Delegate - współdzielona implementacja

**Zmiany:**

1. Z klasy `LoyaltyAccount` wydzielamy klasę `PointsLedger`, która przechowuje liczbę punktów (Extract Class, ⌃T). Przechodzi do niej pole `_points` i naliczanie punktów w `Earn`.
2. Sprawdzenie salda i odjęcie punktów z `RedeemFreeTicket()` trafia do metody `Spend(int amount)`. Jeśli Extract Class nie obejmie tego fragmentu, najpierw wydziel go do metody (Extract Method, ⌥⌘M). Liczba 100 jest teraz argumentem, więc `PointsLedger` nie wie nic o darmowych biletach.
3. `LoyaltyAccount` dostaje pole `_ledger` i przekazuje do niego wywołania `Earn`, `RedeemFreeTicket` i `Points`. Publiczne składowe klasy zostają takie same, dlatego `CorporateAccount` i `LoyaltyReport` się nie zmieniają.

**Po (`PointsLedger.cs`, nowy plik):**

```csharp
public sealed class PointsLedger
{
    private int _points;

    public void Earn(Money paidForTickets)
    {
        _points += (int)decimal.Truncate(paidForTickets.Amount / 10);
    }

    public bool Spend(int amount)
    {
        if (_points < amount)
        {
            return false;
        }
        _points -= amount;
        return true;
    }

    public int Points => _points;
}
```

**Przed (`LoyaltyAccount.cs`):**

```csharp
public class LoyaltyAccount
{
    private readonly string _owner;
    private int _points;

    public LoyaltyAccount(string owner)
    {
        _owner = owner;
    }

    public void Earn(Money paidForTickets)
    {
        _points += (int)decimal.Truncate(paidForTickets.Amount / 10);
    }

    public virtual bool RedeemFreeTicket()
    {
        if (_points < 100)
        {
            return false;
        }
        _points -= 100;
        return true;
    }

    public string Owner => _owner;

    public int Points => _points;
}
```

**Po (`LoyaltyAccount.cs`):**

```csharp
public class LoyaltyAccount
{
    private readonly string _owner;
    private readonly PointsLedger _ledger = new();

    public LoyaltyAccount(string owner)
    {
        _owner = owner;
    }

    public void Earn(Money paidForTickets)
    {
        _ledger.Earn(paidForTickets);
    }

    public virtual bool RedeemFreeTicket()
    {
        return _ledger.Spend(100);
    }

    public string Owner => _owner;

    public int Points => _ledger.Points;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s14` - 12 testów zielonych.
**Co powiedzieć:** kod, który chcieliśmy współdzielić, ma teraz własną klasę. Reużycie nie wymaga już dziedziczenia - można go użyć z dowolnego miejsca.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s14 0 1`

### Krok 2: Konto firmowe przez kompozycję + rola dla raportu

**Zmiany:**

1. Z klasy `LoyaltyAccount` wydzielamy interfejs `IPointsHolder` z właściwościami `Owner` i `Points` (Extract Interface, ⌃T). To jedyna część kontraktu, która jest prawdziwa dla obu kont.
2. `CorporateAccount` przestaje dziedziczyć po `LoyaltyAccount` i implementuje `IPointsHolder`. Dostaje własne pola `_company` i `_ledger`, metodę `Earn` oraz właściwości `Owner` i `Points` (Generate > Delegating Members, ⌘N).
3. Metoda `RedeemFreeTicket()` znika z `CorporateAccount`, więc nie ma już operacji, która tylko rzuca wyjątek. W `LoyaltyAccount` nikt jej nie nadpisuje, dlatego usuwamy z niej `virtual`.
4. `LoyaltyReport.Line` przyjmuje `IPointsHolder`, dzięki czemu raport obsługuje oba rodzaje kont. Obie klasy kont oznaczamy jako `sealed`, bo nikt już po nich nie dziedziczy.

**Po (`IPointsHolder.cs`, nowy plik):**

```csharp
public interface IPointsHolder
{
    string Owner { get; }

    int Points { get; }
}
```

**Przed (`CorporateAccount.cs`):**

```csharp
public class CorporateAccount : LoyaltyAccount
{
    public CorporateAccount(string company) : base(company)
    {
    }

    public override bool RedeemFreeTicket()
    {
        throw new NotSupportedException("konto firmowe nie wymienia punktów na bilety");
    }
}
```

**Po (`CorporateAccount.cs`):**

```csharp
public sealed class CorporateAccount : IPointsHolder
{
    private readonly string _company;
    private readonly PointsLedger _ledger = new();

    public CorporateAccount(string company)
    {
        _company = company;
    }

    public void Earn(Money paidForTickets)
    {
        _ledger.Earn(paidForTickets);
    }

    public string Owner => _company;

    public int Points => _ledger.Points;
}
```

**Przed (`LoyaltyAccount.cs`):**

```csharp
public class LoyaltyAccount
{
    private readonly string _owner;
    private readonly PointsLedger _ledger = new();

    public LoyaltyAccount(string owner)
    {
        _owner = owner;
    }

    public void Earn(Money paidForTickets)
    {
        _ledger.Earn(paidForTickets);
    }

    public virtual bool RedeemFreeTicket()
    {
        return _ledger.Spend(100);
    }

    public string Owner => _owner;

    public int Points => _ledger.Points;
}
```

**Po (`LoyaltyAccount.cs`):**

```csharp
public sealed class LoyaltyAccount : IPointsHolder
{
    private readonly string _owner;
    private readonly PointsLedger _ledger = new();

    public LoyaltyAccount(string owner)
    {
        _owner = owner;
    }

    public void Earn(Money paidForTickets)
    {
        _ledger.Earn(paidForTickets);
    }

    public bool RedeemFreeTicket()
    {
        return _ledger.Spend(100);
    }

    public string Owner => _owner;

    public int Points => _ledger.Points;
}
```

**Przed (`LoyaltyReport.cs`):**

```csharp
public string Line(LoyaltyAccount account)
{
    return account.Owner + ": " + account.Points + " pkt";
}
```

**Po (`LoyaltyReport.cs`):**

```csharp
public string Line(IPointsHolder account)
{
    return account.Owner + ": " + account.Points + " pkt";
}
```

**Uruchom:** test zielony. `S14SolutionTest` sprawdza, że `CorporateAccount` nie jest `LoyaltyAccount` i nie ma `RedeemFreeTicket`.
**Co powiedzieć:** wspólny kontrakt (właściciel i saldo) jest prawdziwy dla obu kont, więc tu podtypowanie jest uczciwe. Operacji, której nie da się wykonać, po prostu nie ma - nie trzeba jej blokować.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s14 1 2`

### Rozwiązanie i uzasadnienie

Implementację współdzieli `PointsLedger` (kompozycja), kontrakt - `IPointsHolder` (interfejs). Dziedziczenia po klasie nie ma już w tej scenie, bo nie było potrzebne.

### Pułapki

- `NotSupportedException` w override to podręcznikowy sygnał złamanej substytucji (tak samo `ReadOnlyAccount.Withdraw`). W BCL ten sam zapach ma `ReadOnlyCollection<T>` implementujące `IList<T>.Add`.
- Klienci, którzy przyjmowali `LoyaltyAccount` i dostawali konto firmowe, przestaną się kompilować - dobrze, każdy z nich trzeba przejrzeć.
- Wydzielony współpracownik nie powinien wiedzieć, kto go używa (żadnych `if (owner is ...)`).

### Pytanie do sali

Pytania ze slajdów o hierarchii jako części zachowania: czy te klasy mają ten sam kod, czy są wariantami jednego pojęcia? Jaka jest odpowiedź dla każdej pary w tej scenie?

## Scena s15. Zgodność binarna, refleksja i adnotacje

**Temat ze slajdów:** 5. Hierarchia bywa formatem danych i publicznym API
**Namespace:** `Training.Workshop.M5.S15Compatibility` · **Test:** `scripts/warsztat.sh --lang cs test m5/s15`
**Czas:** ~15 min

### W skrócie

**Co robimy:** Biblioteka kasowa ma eksporter szukający atrybutu `[Column]` przez `GetMethods(... | DeclaredOnly)` i API używane przez skompilowane wtyczki partnerów. Zabezpieczamy refleksję, wciągamy `Price()` do bazy, uogólniamy parametr `Quote` i przywracamy starą sygnaturę przestarzałym przeciążeniem.

**Zasada:** Zgodność ma kilka warstw: zachowanie, źródło, binaria, refleksja, serializacja i integracje - i każda wymaga osobnego sprawdzenia. Pull Up jest zwykle zgodny binarnie dla wywołań, ale zmienia typ deklarujący widoczny dla refleksji, a zmiana typu parametru zmienia sygnaturę metody w metadanych. Pełny build sprawdza tylko zgodność źródłową.

**Efekt:** Eksport działa po przesunięciu metody, `Quote` przyjmuje każdy bilet, a stare wtyczki działają dzięki przeciążeniu delegującemu. Przestarzała metoda zostaje na okres przejściowy, a jej usunięcie to osobna, zapowiedziana zmiana łamiąca.

**Różnica względem Javy:** adnotacja `@Column` to atrybut `ColumnAttribute` (stabilny kontrakt sceny, poza `Start`/`StepN`), `getDeclaredMethods()` to `GetMethods(... | BindingFlags.DeclaredOnly)`, a `getMethods()` to `GetMethods()`. Zamiast `javax.tools` i podmiany JAR-a test kompiluje przez Roslyn w pamięci API wariantu jako assembly "Api" (przestrzeń nazw podmieniona na `Api`), a wtyczkę "Plugin" kompiluje przeciw jednej wersji i ładuje z inną w osobnym `AssemblyLoadContext` - jak podmiana `Api.dll` na serwerze. Wyniki są takie jak w Javie, zmieniają się tylko nazwy wyjątków: `NoSuchMethodError` to `MissingMethodException`, `@Deprecated` to `[Obsolete]`, `@SuppressWarnings("deprecation")` w teście równoważności to `#pragma warning disable CS0618`. Pliki wariantów mają jawne `using Training.Workshop.M5.S15Compatibility;` - potrzebne po podmianie przestrzeni nazw.

### Co widzimy

Biblioteka kasowa: `StandardTicket` i `StudentTicket` deklarują własne `Price()` z atrybutem `[Column("cena")]`. `TicketExporter` szuka kolumn przez `GetMethods(... | DeclaredOnly)` klasy runtime. `BoxOfficeApi.Quote(StudentTicket)` jest używane przez **skompilowane** wtyczki partnerów. Ta scena jest nietypowa: główną demonstracją jest `S15SolutionTest`, który przez Roslyn kompiluje wtyczkę przeciw jednej wersji API (pliki wariantu z przestrzenią nazw podmienioną na `Api`) i uruchamia ją z inną - jak podmiana DLL na serwerze.

```csharp
var candidates = ticket.GetType().GetMethods(BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Instance | BindingFlags.Static | BindingFlags.DeclaredOnly);   // tylko klasa runtime
```

### Krok 1: Przygotowanie refleksji przed ruchem w hierarchii

**Zmiany:**

1. W metodzie `TicketExporter.Export` zamieniamy `GetMethods(...)` z flagą `DeclaredOnly` na `GetMethods()` bez flag. Pierwsze wywołanie zwraca tylko metody zadeklarowane w klasie obiektu, drugie metody publiczne, także odziedziczone metody instancji.
2. Wynik eksportu się nie zmienia, bo `Price()` jest jeszcze w podklasach. Przygotowujemy eksporter na krok 2, w którym ta metoda przejdzie do klasy bazowej.

**Przed (`TicketExporter.cs`):**

```csharp
public string Export(Ticket ticket)
{
    var row = new StringBuilder(ticket.Title);
    var candidates = ticket.GetType().GetMethods(BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Instance | BindingFlags.Static | BindingFlags.DeclaredOnly);
    foreach (var method in candidates
                 .Where(method => method.IsDefined(typeof(ColumnAttribute)))
                 .OrderBy(method => method.GetCustomAttribute<ColumnAttribute>()!.Value, StringComparer.Ordinal))
    {
        row.Append(';')
            .Append(method.GetCustomAttribute<ColumnAttribute>()!.Value)
            .Append('=')
            .Append(Read(method, ticket));
    }
    return row.ToString();
}
```

**Po (`TicketExporter.cs`):**

```csharp
public string Export(Ticket ticket)
{
    var row = new StringBuilder(ticket.Title);
    var candidates = ticket.GetType().GetMethods();
    foreach (var method in candidates
                 .Where(method => method.IsDefined(typeof(ColumnAttribute)))
                 .OrderBy(method => method.GetCustomAttribute<ColumnAttribute>()!.Value, StringComparer.Ordinal))
    {
        row.Append(';')
            .Append(method.GetCustomAttribute<ColumnAttribute>()!.Value)
            .Append('=')
            .Append(Read(method, ticket));
    }
    return row.ToString();
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s15` - 20 testów zielonych.
**Co powiedzieć:** kod szukający metod po nazwie albo atrybucie to ukryty kontrakt na typ deklarujący. Zabezpieczamy go przed ruchem, a nie po awarii.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s15 0 1`

### Krok 2: Pull Up Price() z atrybutem

**Zmiany:**

1. Ciała `Price()` w `StandardTicket` i `StudentTicket` są różne, więc najpierw wydzielamy z nich procent zniżki do metody `DiscountPercent()` (Extract Method, ⌥⌘M).
2. Metodę `Price()` razem z atrybutem `[Column("cena")]` przenosimy do klasy `Ticket` (Pull Members Up, ⌃T), a jej kopie w podklasach usuwamy. Nie dodajemy `virtual`, żeby podklasy nie mogły zmienić wzoru.
3. `DiscountPercent()` zostaje w `Ticket` metodą abstrakcyjną. `StandardTicket` zwraca w niej 0, a `StudentTicket` 25.

**Przed (`StandardTicket.cs`):**

```csharp
[Column("cena")]
public Money Price()
{
    return BasePrice;
}
```

**Przed (`StudentTicket.cs`):**

```csharp
[Column("cena")]
public Money Price()
{
    return BasePrice.Minus(BasePrice.Percent(25));
}
```

**Po (`Ticket.cs`, nowe metody):**

```csharp
[Column("cena")]
public Money Price()
{
    return _basePrice.Minus(_basePrice.Percent(DiscountPercent()));
}

protected abstract int DiscountPercent();
```

**Po (`StandardTicket.cs`):**

```csharp
protected override int DiscountPercent()
{
    return 0;
}
```

**Po (`StudentTicket.cs`):**

```csharp
protected override int DiscountPercent()
{
    return 25;
}
```

(konstruktory, pola i właściwości bez zmian)

**Uruchom:** test zielony. `PullUpIsBinaryCompatibleForCallers`: wtyczka skompilowana przeciw Step1 działa z API ze Step2 (CLR znajduje `StudentTicket::Price` w klasie bazowej). `PullUpHidesAnnotatedMethodFromDeclaredMethodsLookup`: `GetMethods(... | DeclaredOnly)` na podklasie już nie widzi kolumny - eksporter ze Start by ją zgubił.
**Co powiedzieć:** zgodność binarna dla wywołań nie oznacza zgodności refleksyjnej. `AttributeUsage(Inherited = true)` tu nie pomoże - dotyczy nadpisań metod wirtualnych, a nie metody, której podklasa w ogóle nie deklaruje.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s15 1 2`

### Krok 3: Generalize Parameter Type - zmiana łamiąca binarnie

**Zmiany:**

1. W metodzie `BoxOfficeApi.Quote` zmieniamy typ parametru ze `StudentTicket` na `Ticket` (Change Signature, ⌘F6). API wyceni teraz każdy bilet, nie tylko studencki.
2. Cały projekt nadal się kompiluje, ale w metadanych assembly metoda ma inną sygnaturę. Wtyczki partnerów skompilowane wcześniej szukają starej.

**Przed (`BoxOfficeApi.cs`):**

```csharp
public Money Quote(StudentTicket ticket)
{
    return ticket.Price();
}
```

**Po (`BoxOfficeApi.cs`):**

```csharp
public Money Quote(Ticket ticket)
{
    return ticket.Price();
}
```

**Uruchom:** test zielony. `GeneralizedParameterBreaksOldBinary`: stara wtyczka dostaje `MissingMethodException` z nazwą `Quote` (sygnatury `Quote(Api.StudentTicket)` nie ma już w metadanych). `GeneralizedParameterIsSourceCompatible`: po rekompilacji ta sama wtyczka działa.
**Co powiedzieć:** pełny build sprawdza zgodność źródłową. Stara wtyczka, której nie przebudujemy, widzi zmianę sygnatury w metadanych - IDE tego nie zgłosi.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s15 2 3`

### Krok 4: Przestarzałe przeciążenie delegujące

**Zmiany:**

1. Do `BoxOfficeApi` wraca metoda `Quote(StudentTicket)`. Skompilowane wtyczki znów znajdują sygnaturę, której szukają.
2. Oznaczamy ją atrybutem `[Obsolete("od 2.0: użyj Quote(Ticket)")]`, żeby autorzy wtyczek dostali ostrzeżenie przy najbliższej kompilacji.
3. Jej ciało tylko przekazuje wywołanie do `Quote((Ticket)ticket)`. Rzutowanie jest konieczne: bez niego metoda wywołałaby samą siebie.

**Przed (`BoxOfficeApi.cs`):**

```csharp
public Money Quote(Ticket ticket)
{
    return ticket.Price();
}
```

**Po (`BoxOfficeApi.cs`):**

```csharp
public Money Quote(Ticket ticket)
{
    return ticket.Price();
}

[Obsolete("od 2.0: użyj Quote(Ticket)")]
public Money Quote(StudentTicket ticket)
{
    return Quote((Ticket)ticket);
}
```

**Uruchom:** test zielony. `DelegatingOverloadRestoresBinaryCompatibility`: stara wtyczka działa z API ze Step4.
**Co powiedzieć:** stara sygnatura zostaje na okres przejściowy, a usunięcie to osobna, zapowiedziana zmiana łamiąca. Uwaga na przeciążenia: nowi klienci z typem `StudentTicket` wybiorą przestarzałą metodę (scena s09) i dostaną ostrzeżenie CS0618 - przy `TreatWarningsAsErrors` to błąd, więc test równoważności wyłącza je `#pragma`.
**Snapshot:** `Step4/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s15 3 4`

### Rozwiązanie i uzasadnienie

Eksporter odporny na przesunięcia metod, `Price()` w bazie, API przyjmujące `Ticket` z przejściowym przeciążeniem. Każda warstwa zgodności jest sprawdzona osobnym testem.

### Pułapki

- Zgodność binarna nie dowodzi zgodności źródłowej ani zachowania - i odwrotnie.
- Push Down, zmiana typu parametru lub wyniku, usunięcie klasy - łamią stare binaria. Pull Up, dodanie metody do klasy - zwykle nie. W C# łamią też rzeczy "niewinne" w źródle: zamiana pola na właściwość, dodanie parametru opcjonalnego (wartość domyślna jest wkompilowana u klienta), zmiana wartości `const` (klient ma starą wartość).
- `MethodInfo.DeclaringType`, `GetMethods(DeclaredOnly)`, atrybuty metod i metody pomostowe (scena s12) zmieniają się przy każdym ruchu członka.
- Narzędzia typu Microsoft.DotNet.ApiCompat (walidacja pakietu `EnablePackageValidation`) w CI sprawdzają zgodność binarną automatycznie.

### Pytanie do sali

Którą warstwę zgodności z tabeli na slajdzie o warstwach zgodności sprawdza wasz obecny pipeline, a której nie sprawdza żadna automatyzacja?

## Scena s16. Serializacja i proxy - hierarchia jako format danych

**Temat ze slajdów:** 5. Hierarchia bywa formatem danych i publicznym API
**Namespace:** `Training.Workshop.M5.S16SerializationProxy` · **Test:** `scripts/warsztat.sh --lang cs test m5/s16`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Wydzielenie nadklasy z polami `_title` i `_seat` w zapisywanym przez `DataContractSerializer` bilecie `StudentTicket` sprawia, że stare dane czytają się bez wyjątku, ale z `null` w tytule. Wprowadzamy Serialization Proxy w nowym formacie (JSON z płaskim DTO), a dla serwisu cenowego `sealed` wydzielamy interfejs, żeby dało się go opakować `DispatchProxy`.

**Zasada:** Serializator zapisujący pola obiektu (tu `DataContractSerializer`) zapisuje je poziomami hierarchii, więc przeniesienie pola zmienia format danych, a stała nazwa kontraktu nie przenosi stanu między poziomami. Serialization Proxy oddziela format od struktury klas. Dynamiczne proxy `DispatchProxy` opakowuje tylko interfejsy, a proxy klasowe nie ruszy klas `sealed` ani metod niewirtualnych.

**Efekt:** Przyszłe Pull Up i Push Down nie zmienią zapisu, a proxy audytowe działa bez usuwania `sealed`. Zachowanie świadomie się zmienia: stare dane są odrzucane głośno zamiast czytane z utratą pól, a ich migracja to osobne zadanie.

**Różnica względem Javy:** to adaptacja. Serializacja Javy nie ma odpowiednika w .NET (`BinaryFormatter` został usunięty w .NET 9), a System.Text.Json nie ma pułapki "poziomów hierarchii". Stary format to więc `DataContractSerializer` (stare serwisy WCF, cache, sesje): czyta prywatne pola bez wołania konstruktora, stała nazwa i przestrzeń kontraktu (`[DataContract(Name = "StudentTicket", Namespace = "urn:cinelegacy:tickets")]`) to odpowiednik `serialVersionUID = 1L`, a pola bazy stoją w XML przed polami podklasy. Po Pull Up stary XML (`seat, studentId, title`) czytany przez nową hierarchię (`seat, title` | `studentId`) po cichu gubi tylko `title` (w Javie ginęły `title` i `seat`): oczekiwane `" F3 (legitymacja S-123)"` i `Title == null`. "Plik z v1" to zamrożona stała XML, a nie Base64. Serialization Proxy w kroku 2 to System.Text.Json + DTO: `[JsonConverter]` na `StudentTicket` zapisuje płaski `record SerializedForm` (`writeReplace`) i czyta przez publiczny konstruktor (`readResolve`); nowy format (JSON) jest odpowiednikiem `serialVersionUID = 2L`, więc stary XML jest odrzucany głośno `JsonException` (Java: `InvalidClassException`). Testowy `TicketStore` (odpowiednik `ObjectOutputStream`/`ObjectInputStream`) wybiera format po typie: klasa z `[DataContract]` - XML, inna - JSON. `java.lang.reflect.Proxy` to `DispatchProxy` (dla klasy rzuca `ArgumentException`), a proxy klasowe CGLIB/ByteBuddy to Castle DynamicProxy (przechwytuje tylko metody wirtualne). Dodatkowy test `StartWritesTheFrozenV1Data` pilnuje, że stała XML to naprawdę zapis klasy ze Start.

### Co widzimy

`StudentTicket` z `[DataContract]` i trzema prywatnymi polami `[DataMember]`: `title`, `seat`, `studentId`. Postać XML zawiera pola każdego poziomu hierarchii po kolei (najpierw baza, potem podklasa, w obrębie poziomu alfabetycznie). `TicketPricing` to klasa `sealed` bez interfejsu. Scena nietypowa: główną demonstracją jest `S16SolutionTest` z "plikiem z v1" zamrożonym jako stała XML (bilet zapisany przez klasę ze Start).

```csharp
[DataContract(Name = "StudentTicket", Namespace = "urn:cinelegacy:tickets")]
public sealed class StudentTicket
{
    [DataMember(Name = "title")]
    private readonly string _title;
    ...
}

public sealed class TicketPricing
{
    public Money StudentPrice(Money basePrice) { ... }
}
```

### Krok 1: Extract Superclass + Pull Up Field - ciche zgubienie danych

**Zmiany:**

1. Z klasy `StudentTicket` wydzielamy abstrakcyjną nadklasę `Ticket` (Extract Superclass, ⌃T). Przechodzą do niej pola `_title` i `_seat` razem z atrybutami `[DataMember]` oraz nowe właściwości `Title` i `Seat`.
2. `Ticket` dostaje własny atrybut `[DataContract]` z nazwą `Ticket`. W `StudentTicket` zostaje pole `_studentId` i dotychczasowa nazwa kontraktu.
3. Konstruktor `StudentTicket` przekazuje tytuł i miejsce przez `base(title, seat)`, a `Describe()` czyta je z właściwości `Title` i `Seat`.

**Przed (`StudentTicket.cs`):**

```csharp
[DataContract(Name = "StudentTicket", Namespace = "urn:cinelegacy:tickets")]
public sealed class StudentTicket
{
    [DataMember(Name = "title")]
    private readonly string _title;

    [DataMember(Name = "seat")]
    private readonly string _seat;

    [DataMember(Name = "studentId")]
    private readonly string _studentId;

    public StudentTicket(string title, string seat, string studentId)
    {
        _title = title;
        _seat = seat;
        _studentId = studentId;
    }

    public string Describe()
    {
        return _title + " " + _seat + " (legitymacja " + _studentId + ")";
    }
}
```

**Po (`Ticket.cs`, nowy plik):**

```csharp
[DataContract(Name = "Ticket", Namespace = "urn:cinelegacy:tickets")]
public abstract class Ticket
{
    [DataMember(Name = "title")]
    private readonly string _title;

    [DataMember(Name = "seat")]
    private readonly string _seat;

    protected Ticket(string title, string seat)
    {
        _title = title;
        _seat = seat;
    }

    public string Title => _title;

    public string Seat => _seat;
}
```

**Po (`StudentTicket.cs`):**

```csharp
[DataContract(Name = "StudentTicket", Namespace = "urn:cinelegacy:tickets")]
public sealed class StudentTicket : Ticket
{
    [DataMember(Name = "studentId")]
    private readonly string _studentId;

    public StudentTicket(string title, string seat, string studentId) : base(title, seat)
    {
        _studentId = studentId;
    }

    public string Describe()
    {
        return Title + " " + Seat + " (legitymacja " + _studentId + ")";
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m5/s16` - 14 testów zielonych. `PulledUpFieldsAreSilentlyLostWhenReadingOldData`: stare dane odczytane przez Step1 dają `" F3 (legitymacja S-123)"`, a `Title` jest `null`. Bez wyjątku.
**Co powiedzieć:** pole `title` przeszło na poziom `Ticket`, który serializator czyta przed polami podklasy - w starym XML stoi ono po `studentId`, więc zostaje pominięte. Stała nazwa kontraktu zapobiega wyjątkowi, ale nie migruje stanu - to najgorsza możliwa kombinacja.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s16 0 1`

### Krok 2: Serialization Proxy (JSON i płaski DTO)

**Zmiany:**

1. W klasie `StudentTicket` dodajemy prywatny rekord `SerializedForm` z trzema polami tekstowymi. To on trafia do zapisu JSON. Całą zmianę robimy ręcznie, bo IDE nie ma takiej refaktoryzacji.
2. Dodajemy prywatny konwerter `SerializedFormConverter`. Metoda `Write` zapisuje `SerializedForm`, a `Read` odczytuje tę postać i tworzy bilet przez publiczny konstruktor.
3. Klasę `StudentTicket` oznaczamy atrybutem `[JsonConverter(typeof(SerializedFormConverter))]`, żeby serializator zawsze używał tego konwertera.
4. Z klas `Ticket` i `StudentTicket` usuwamy `[DataContract]` i `[DataMember]`, bo hierarchia nie jest już częścią formatu.

**Przed (`Ticket.cs`):**

```csharp
[DataContract(Name = "Ticket", Namespace = "urn:cinelegacy:tickets")]
public abstract class Ticket
{
    [DataMember(Name = "title")]
    private readonly string _title;

    [DataMember(Name = "seat")]
    private readonly string _seat;

    protected Ticket(string title, string seat)
    {
        _title = title;
        _seat = seat;
    }
```

**Po (`Ticket.cs`):**

```csharp
public abstract class Ticket
{
    private readonly string _title;
    private readonly string _seat;

    protected Ticket(string title, string seat)
    {
        _title = title;
        _seat = seat;
    }
```

**Przed (`StudentTicket.cs`):**

```csharp
[DataContract(Name = "StudentTicket", Namespace = "urn:cinelegacy:tickets")]
public sealed class StudentTicket : Ticket
{
    [DataMember(Name = "studentId")]
    private readonly string _studentId;

    public StudentTicket(string title, string seat, string studentId) : base(title, seat)
    {
        _studentId = studentId;
    }
```

**Po (`StudentTicket.cs`):**

```csharp
[JsonConverter(typeof(SerializedFormConverter))]
public sealed class StudentTicket : Ticket
{
    private readonly string _studentId;

    public StudentTicket(string title, string seat, string studentId) : base(title, seat)
    {
        _studentId = studentId;
    }

    private sealed record SerializedForm(string Title, string Seat, string StudentId);

    private sealed class SerializedFormConverter : JsonConverter<StudentTicket>
    {
        public override StudentTicket Read(ref Utf8JsonReader reader, Type typeToConvert, JsonSerializerOptions options)
        {
            var form = JsonSerializer.Deserialize<SerializedForm>(ref reader, options)
                ?? throw new JsonException("StudentTicket czytamy tylko przez SerializedForm");
            return new StudentTicket(form.Title, form.Seat, form.StudentId);
        }

        public override void Write(Utf8JsonWriter writer, StudentTicket value, JsonSerializerOptions options)
        {
            JsonSerializer.Serialize(writer, new SerializedForm(value.Title, value.Seat, value._studentId), options);
        }
    }
}
```

(właściwości `Title` i `Seat` oraz metoda `Describe()` bez zmian)

**Uruchom:** test zielony. `SerializationProxyRejectsOldDataLoudly`: stare dane odrzucone `JsonException`. `SerializationProxyWritesFlatFormIndependentOfHierarchy`: zapis to dokładnie `{"Title":"Amator","Seat":"F3","StudentId":"S-1"}`, bez słowa `Ticket`.
**Co powiedzieć:** hierarchia klasy przestaje być formatem danych - przyszłe ruchy Pull Up i Push Down nie zmienią zapisu. Nowy format to świadoma deklaracja nowej wersji: zamiast cichej utraty danych dostajemy głośny błąd. Migracja starych danych to osobne zadanie (czytnik v1 albo konwersja offline).
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s16 1 2`

### Krok 3: Extract Interface dla dynamicznego proxy

**Zmiany:**

1. Z klasy `TicketPricing` wydzielamy interfejs `IPricing` z metodą `StudentPrice` (Extract Interface, ⌃T).
2. `TicketPricing` implementuje `IPricing` i może pozostać klasą `sealed`. `DispatchProxy` opakowuje interfejs, więc nie musi tworzyć podklasy.

**Po (`IPricing.cs`, nowy plik):**

```csharp
public interface IPricing
{
    Money StudentPrice(Money basePrice);
}
```

**Przed (`TicketPricing.cs`):**

```csharp
public sealed class TicketPricing
{
    public Money StudentPrice(Money basePrice)
    {
        return basePrice.Minus(basePrice.Percent(25));
    }
}
```

**Po (`TicketPricing.cs`):**

```csharp
public sealed class TicketPricing : IPricing
{
    public Money StudentPrice(Money basePrice)
    {
        return basePrice.Minus(basePrice.Percent(25));
    }
}
```

(klasy `Ticket` i `StudentTicket` bez zmian)

**Uruchom:** test zielony. `DispatchProxyCannotWrapSealedClassWithoutInterface`: `DispatchProxy.Create` dla klasy rzuca `ArgumentException`. `ExtractedInterfaceAllowsDynamicProxy`: proxy audytowe liczy wywołania.
**Co powiedzieć:** `DispatchProxy` opakowuje tylko interfejsy. Proxy klasowe (Castle DynamicProxy w interceptorach kontenerów DI, lazy loading w EF Core Proxies i NHibernate) robi podklasę, więc nie ruszy klasy `sealed` ani metod niewirtualnych - a interceptor transakcji albo cache na metodzie niewirtualnej po cichu nie działa.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m5/s16 2 3`

### Rozwiązanie i uzasadnienie

Serializowana postać to płaski record niezależny od hierarchii. Serwis ma interfejs roli, który kontener DI może opakować bez dziedziczenia.

### Pułapki

- `sealed` albo usunięcie `virtual` dodane "dla porządku" przy refaktoryzacji potrafi wyłączyć interceptory, lazy loading (EF Core Proxies wymaga `virtual` na nawigacjach) i mocki (Moq, NSubstitute).
- Self-invocation: `this.InnaMetoda()` wewnątrz serwisu omija proxy (także po Extract Interface).
- Hierarchia encji EF Core to migracja modelu: strategia TPH/TPT/TPC, dyskryminator, tabele, zapytania polimorficzne. Test z prawdziwym dostawcą: `SaveChanges`, `ChangeTracker.Clear()`, ponowny odczyt.
- DI po Extract Interface: dwie rejestracje tej samej roli to po cichu "wygrywa ostatnia" (`GetService<IPricing>`) albo lista w `IEnumerable<IPricing>` - uruchom kontener (`ValidateOnBuild`) w teście.

### Pytanie do sali

Gdzie wasz system trzyma obiekty zapisane serializatorem pól (sesje, cache rozproszony, kolejki, stary WCF)? Czy macie choć jeden plik z poprzedniej wersji formatu w testach?

## Proponowana kolejność pokazu

**Ścieżka krótka (~80 min)** - rdzeń katalogu refaktoryzacji plus dwie najgroźniejsze pułapki:

1. s01 Pull Up Method (12 min)
2. s03 Push Down i asymetria (12 min)
3. s04 Extract Superclass (15 min)
4. s06 Extract Interface i metoda domyślna (12 min)
5. s08 Kompozycja i `new` zamiast `override` (12 min)
6. s09 Overloading po Extract Superclass (10 min)
7. s15 tylko kroki 3-4 z `scripts/warsztat.sh --lang cs jump m5/s15 2` (7 min)

**Ścieżka pełna (~3 h 10 min, z przerwą)** - według agendy slajdów:

1. Semantyka C# i CLR: s09, s10, s11, s12, s13 (~48 min)
2. Pull Up / Push Down: s01, s02, s03 (~34 min)
3. Ekstrakcje: s04, s05, s06 (~42 min)
4. Collapse i kompozycja: s07, s14, s08 (~30 min)
5. Zgodność i integracje: s15, s16 (~27 min)

Jeśli brakuje czasu, sceny s02, s07 i s10 dobrze działają jako praca własna uczestników (treść zadań: katalog `zadania`, plik modułu 5).

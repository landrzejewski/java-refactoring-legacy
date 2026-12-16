# Moduł 6. Refaktoryzacje do wzorców projektowych - warsztat CineLegacy (C#): przewodnik prowadzącego

Dwadzieścia małych scen w domenie kina CineLegacy. Każda pokazuje jedną refaktoryzację do wzorca (albo od wzorca) ze slajdów modułu 6: od Strategy i State, przez Factory, Builder, Decorator i Observer, po rodzinę Composite, Visitor i mapę decyzji. Każda scena ma kod wyjściowy `Start` z zapachem lub pułapką i gotowe snapshoty `StepN` po każdym ruchu, więc w dowolnym momencie można przeskoczyć do kolejnego kroku. Test równoważności pilnuje, że wzorzec wprowadzamy bez zmiany obserwowalnego zachowania, a tam, gdzie zachowanie celowo się zmienia (moment wyboru strategii, nowy niezmiennik buildera), osobny test to dokumentuje.

Port C# żyje w `csharp/src/Training.Workshop/M6/SNN...` (testy w `csharp/tests/Training.Workshop.Tests/M6/...`), pracujemy w JetBrains Rider (keymap macOS zgodny z IntelliJ). Projekt ma `TreatWarningsAsErrors`, więc każde ostrzeżenie kompilatora (np. niewyczerpujący `switch`, wywołanie metody `[Obsolete]`) zatrzymuje build - kilka scen korzysta z tego świadomie.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh --lang cs list m6              # sceny i kroki modułu 6
scripts/warsztat.sh --lang cs test m6/s08          # testy jednej sceny
scripts/warsztat.sh --lang cs test m6              # wszystkie sceny modułu (473 testy)
scripts/warsztat.sh --lang cs diff m6/s08 1 2      # co zmienia krok 2 względem kroku 1 (0 = Start)
scripts/warsztat.sh --lang cs diff m6/s08 1 2 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh --lang cs jump m6/s08 2        # kopiuje Step2 do Start (przeskok, gdy brakuje czasu)
scripts/warsztat.sh --lang cs next m6/s08          # następny krok do Start + podsumowanie zmian
scripts/warsztat.sh next                           # kolejny krok tej samej sceny (język i scena zapamiętane)
scripts/warsztat.sh prev                           # krok wstecz
scripts/warsztat.sh status                         # który krok jest teraz w Start
scripts/warsztat.sh --lang cs reset m6/s08         # przywraca Start z repozytorium
```

- Zasada: **jeden krok - jeden test - jedno zdanie komentarza**. Po każdym ruchu w IDE uruchamiamy test sceny (z gutter przy klasie testu, z okna Unit Tests albo skryptem); zielony pasek jest dowodem, że wzorzec nie zmienił kontraktu.
- **Krok po kroku bez numerów:** `scripts/warsztat.sh --lang cs next m6/sNN` wstawia do `Start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `Start`. Skrypt pamięta język i ostatnią scenę, więc potem wystarczy samo `next`. Ręczne zmiany w `Start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- Pracujemy na namespace `Start` sceny (np. `Training.Workshop.M6.S08State.Start`). Gdy coś pójdzie nie tak, `next` (albo `jump` do właściwego kroku), a po scenie `reset`.
- Test równoważności przechodzi przez `Start` i wszystkie kroki (xUnit `[Theory]` z wariantami `start`, `step1`...). Jeśli uczestnicy pracują równolegle, to ten sam test jest ich kryterium ukończenia.
- Testy wołają sceny przez stabilne punkty wejścia (klient w rodzaju `PriceBoard`, `CancellationDesk`, `PaymentServices` albo zachowany konstruktor), dzięki czemu `jump` do dowolnego kroku kompiluje się i przechodzi. Testy dokumentujące pułapkę samego `Start` (s11, s17) po `jump` kończą się bez sprawdzeń i są zielone - xUnit 2 nie ma odpowiednika `assumeTrue` z JUnit, więc test sam wykrywa refleksją, że `Start` nie ma już pułapki, i wychodzi wcześniej. To zamierzone.
- Motyw przewodni modułu: **najpierw kontrakt, potem diagram klas**. W każdej scenie zaczynamy od pytania "co jest obserwowalne?" (wyjątek, kolejność efektów, moment wyboru, format trwały).

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Namespace | Czas |
| --- | --- | --- | --- | --- |
| s01 | 6.1. Strategia (Replace Conditional Logic with Strategy): sygnał w kodzie | 3 | `M6.S01Strategy` | ~12 min |
| s02 | 6.2. Polimorfizm zamiast instrukcji warunkowej (Replace Conditional with Polymorphism) | 3 | `M6.S02Polymorphism` | ~12 min |
| s03 | 6.3. Klasa zamiast kodu typu (Replace Type Code with Class) | 3 | `M6.S03TypeCode` | ~12 min |
| s04 | 6.5. Ukrycie klas za Fabryką (Encapsulate Classes with Factory) | 3 | `M6.S04EncapsulateFactory` | ~10 min |
| s05 | 6.5. Wyodrębnienie klasy fabryki (Extract Factory Class) | 3 | `M6.S05ExtractFactory` | ~10 min |
| s06 | 6.4. Budowniczy dla struktury złożonej (Encapsulate Composite with Builder) | 3 | `M6.S06Builder` | ~12 min |
| s07 | 6.6. Dekorator dla dodatków (Move Embellishment to Decorator) | 3 | `M6.S07Decorator` | ~12 min |
| s08 | 6.7. Stan: wynik | 3 | `M6.S08State` | ~15 min |
| s09 | 6.8. Obserwator (Replace Hard-coded Notifications with Observer) | 3 | `M6.S09Observer` | ~15 min |
| s10 | 6.9. Kompozyt zamiast ukrytego drzewa (Replace Implicit Tree with Composite) | 3 | `M6.S10ImplicitTree` | ~15 min |
| s11 | 6.9. Kompozyt przezroczysty czy bezpieczny | 2 | `M6.S11SafeComposite` | ~8 min |
| s12 | 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite) | 3 | `M6.S12OneMany` | ~10 min |
| s13 | 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite) | 2 | `M6.S13ExtractComposite` | ~8 min |
| s14 | 6.10. Adapter (Unify Interfaces with Adapter) | 3 | `M6.S14Adapter` | ~12 min |
| s15 | 6.11. Polecenie (Replace Conditional Dispatcher with Command) | 3 | `M6.S15Command` | ~12 min |
| s16 | 6.12. Metoda szablonowa (Apply Template Method) | 2 | `M6.S16TemplateMethod` | ~8 min |
| s17 | 6.14. Ograniczenie liczby instancji (Limit Instantiation with Singleton); 6.14. Usunięcie Singletona (Inline Singleton) | 3 | `M6.S17Singleton` | ~10 min |
| s18 | 6.15. Parametr zbierający (Move Accumulation to Collecting Parameter) | 3 | `M6.S18CollectingParameter` | ~8 min |
| s19 | 6.15. Odwiedzający albo hierarchia `sealed` i `switch` | 3 | `M6.S19Visitor` | ~12 min |
| s20 | 6. Najpierw rodzaj zmienności, potem wzorzec | 3 | `M6.S20DecisionMap` | ~12 min |

Pełne namespace mają prefiks `Training.Workshop.` (np. `Training.Workshop.M6.S01Strategy`). Liczby domeny (ceny formatów, zniżki, VIP, okulary, opłata online, punkty lojalnościowe, zwroty, VAT) są wspólne dla całego warsztatu. Wartości spoza wspólnej listy (program "tydzień studenta" 50%, ubezpieczenie biletu 4.00, "tani wtorek" -30%, weekend +2.00, ceny premier i maratonów) są przykładowe i opisane w komentarzach XML (`/// <summary>`) sceny.

Konwencje portu, które wracają w wielu scenach: interfejsy mają prefiks `I` (`IDiscountPolicy`, `IPricedTicket`, `IPaymentListener`...), gettery z Javy są właściwościami (`Name`, `Price`, `Minutes`), wyjątki to `ArgumentException` (Java `IllegalArgumentException`), `InvalidOperationException` (`IllegalStateException`) i `NotSupportedException` (`UnsupportedOperationException`), a parametr `base` nazywa się `basePrice`, bo `base` to słowo kluczowe C#. Tam, gdzie Java przekazuje lambdę jako implementację interfejsu, C# potrzebuje klasy (lambda pasuje tylko do typu delegata) - w porcie są to małe prywatne klasy.

## Scena s01. Replace Conditional Logic with Strategy - polityka zniżek

**Temat ze slajdów:** 6.1. Strategia (Replace Conditional Logic with Strategy): sygnał w kodzie
**Namespace:** `Training.Workshop.M6.S01Strategy` · **Test:** `scripts/warsztat.sh --lang cs test m6/s01` (`S01EquivalenceTest`, `S01SolutionTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `TicketPricer` wybiera zniżkę łańcuchem `if` po nazwie programu kina, wymieszanym z walidacją ceny. Wprowadzamy interfejs `IDiscountPolicy` najpierw jako strategię przejściową, przenosimy każdy program do osobnej klasy, a wybór programu trafia do `DiscountPrograms` i konstruktora.

**Zasada:** Strategy zamyka wymienne warianty tego samego obliczenia za wspólnym interfejsem, gdy wariant wybiera się niezależnie od klasy obiektu. Wspólna walidacja zostaje w kontekście, a strategie są bezstanowe. Samo `if` nie uzasadnia wzorca - przy prostym, stabilnym warunku interfejs pogarsza czytelność.

**Efekt:** Nowy program zniżek to nowa strategia (mała klasa) i jeden wpis w `switch`, bez zmiany `TicketPricer`. Zachowanie świadomie się zmienia: wybór w konstruktorze zamraża decyzję, więc nieznany program zgłasza się teraz przed ujemną ceną.

**Różnica względem Javy:** w Javie strategia przejściowa z kroku 1 to lambda `(b, type) -> legacyDiscount(b, type, program)`. Interfejs C# nie przyjmuje lambdy, więc strategią przejściową jest prywatna klasa zagnieżdżona `LegacyPolicy(program)` (primary constructor). Z tego samego powodu nowy program w `S01SolutionTest` to prywatna klasa `BlackFridayDiscount`, a nie lambda. Ruch i wniosek ("kontekst bez zmian") są te same.

### Co widzimy

`TicketPricer.Price(basePrice, ticketType, program)` wybiera algorytm zniżki łańcuchem `if` po nazwie programu skonfigurowanego w kinie (STANDARD, STUDENT_WEEK, PREMIERE). W tej samej metodzie jest walidacja ceny i programu. Algorytm jest wybierany niezależnie od klasy obiektu - to klasyczny kandydat na Strategy.

```csharp
if (program == "PREMIERE")
{
    discount = Money.Zero;
}
else if (program == "STUDENT_WEEK" && ticketType == "S")
{
    discount = basePrice.Percent(50);
}
else if (program == "STANDARD" || program == "STUDENT_WEEK")
{
    var percent = ticketType switch { "N" => 0, "S" => 25, ... };
    discount = basePrice.Percent(percent);
}
else
{
    throw new ArgumentException("unknown program: " + program);
}
```

Klientem jest `PriceBoard.PriceFor(request)` - przez niego woła test. Test równoważności to **tabela decyzji**: każda gałąź, typ nieznany, program nieznany i `null`. Zwróć uwagę na przypadek "PREMIERE nie sprawdza typu" - Start przyjmuje typ `X` bez błędu i refaktoryzacja musi to zachować.

### Krok 1: Extract Interface + strategia przejściowa

**Zmiany:**

1. Utwórz nowy plik `IDiscountPolicy.cs` z interfejsem `IDiscountPolicy` i jedną metodą `Money Discount(Money basePrice, string ticketType)`.
2. W `TicketPricer` wydziel cały łańcuch `if` z metody `Price` do nowej prywatnej metody statycznej `LegacyDiscount(Money basePrice, string ticketType, string program)` zwracającej `Money` (wyodrębnienie metody). Przypisania do `discount` zamień na `return`, a końcowe `basePrice.Minus(discount)` zostaw w `Price`.
3. Dopisz prywatną klasę zagnieżdżoną `LegacyPolicy(string program) : IDiscountPolicy` (primary constructor), której `Discount` deleguje do `LegacyDiscount`.
4. W `Price`, po walidacji, utwórz `IDiscountPolicy policy = new LegacyPolicy(program)` i zwróć `basePrice.Minus(policy.Discount(basePrice, ticketType))`.

**Przed (`TicketPricer.cs`):**

```csharp
public Money Price(Money basePrice, string ticketType, string? program)
{
    if (basePrice.CompareTo(Money.Zero) < 0)
    {
        throw new ArgumentException("base price must not be negative");
    }
    if (program == null)
    {
        throw new ArgumentException("program must not be null");
    }
    Money discount;
    if (program == "PREMIERE")
    {
        discount = Money.Zero;
    }
    else if (program == "STUDENT_WEEK" && ticketType == "S")
    {
        discount = basePrice.Percent(50);
    }
    else if (program == "STANDARD" || program == "STUDENT_WEEK")
    {
        var percent = ticketType switch
        {
            "N" => 0,
            "S" => 25,
            "E" => 30,
            "C" => 40,
            _ => throw new ArgumentException("unknown ticket type: " + ticketType),
        };
        discount = basePrice.Percent(percent);
    }
    else
    {
        throw new ArgumentException("unknown program: " + program);
    }
    return basePrice.Minus(discount);
}
```

**Po (`IDiscountPolicy.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public interface IDiscountPolicy
{
    Money Discount(Money basePrice, string ticketType);
}
```

**Po (`TicketPricer.cs`):**

```csharp
public Money Price(Money basePrice, string ticketType, string? program)
{
    if (basePrice.CompareTo(Money.Zero) < 0)
    {
        throw new ArgumentException("base price must not be negative");
    }
    if (program == null)
    {
        throw new ArgumentException("program must not be null");
    }
    IDiscountPolicy policy = new LegacyPolicy(program);
    return basePrice.Minus(policy.Discount(basePrice, ticketType));
}

private static Money LegacyDiscount(Money basePrice, string ticketType, string program)
{
    if (program == "PREMIERE")
    {
        return Money.Zero;
    }
    else if (program == "STUDENT_WEEK" && ticketType == "S")
    {
        return basePrice.Percent(50);
    }
    else if (program == "STANDARD" || program == "STUDENT_WEEK")
    {
        var percent = ticketType switch
        {
            "N" => 0,
            "S" => 25,
            "E" => 30,
            "C" => 40,
            _ => throw new ArgumentException("unknown ticket type: " + ticketType),
        };
        return basePrice.Percent(percent);
    }
    throw new ArgumentException("unknown program: " + program);
}

private sealed class LegacyPolicy(string program) : IDiscountPolicy
{
    public Money Discount(Money basePrice, string ticketType) => LegacyDiscount(basePrice, ticketType, program);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s01` - zielone.
**Co powiedzieć:** pierwszy commit jest mały i odwracalny: kontrakt strategii istnieje, ale deleguje do starego kodu. Nie zaczynamy od tworzenia wszystkich klas wzorca.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s01 0 1`

### Krok 2: przeniesienie gałęzi do strategii

**Zmiany:**

1. Dla każdej gałęzi osobno: utwórz nową klasę implementującą `IDiscountPolicy`, przenieś do jej metody `Discount` ciało gałęzi i uruchom test. Kolejno: `StandardDiscount` (switch po `ticketType`), `PremiereDiscount` (zawsze `Money.Zero`), `StudentWeekDiscount` (student 50%, nie-studentów deleguje do przekazanego w konstruktorze `StandardDiscount`).
2. W `TicketPricer` zastąp całą metodę `LegacyDiscount` (usuń ją) prywatną metodą statyczną `PolicyFor(string program)` zwracającą strategię ze switch expression; nieznany program nadal rzuca `ArgumentException`.
3. Usuń klasę `LegacyPolicy`, a w `Price` wywołaj `PolicyFor(program).Discount(basePrice, ticketType)`.

**Przed (`TicketPricer.cs`):**

```csharp
public Money Price(Money basePrice, string ticketType, string? program)
{
    if (basePrice.CompareTo(Money.Zero) < 0)
    {
        throw new ArgumentException("base price must not be negative");
    }
    if (program == null)
    {
        throw new ArgumentException("program must not be null");
    }
    IDiscountPolicy policy = new LegacyPolicy(program);
    return basePrice.Minus(policy.Discount(basePrice, ticketType));
}
```

(plus usuwane w tym kroku `LegacyDiscount` i `LegacyPolicy` - pełna treść w Po kroku 1)

**Po (`StandardDiscount.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed class StandardDiscount : IDiscountPolicy
{
    public Money Discount(Money basePrice, string ticketType)
    {
        var percent = ticketType switch
        {
            "N" => 0,
            "S" => 25,
            "E" => 30,
            "C" => 40,
            _ => throw new ArgumentException("unknown ticket type: " + ticketType),
        };
        return basePrice.Percent(percent);
    }
}
```

**Po (`PremiereDiscount.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed class PremiereDiscount : IDiscountPolicy
{
    public Money Discount(Money basePrice, string ticketType)
    {
        return Money.Zero;
    }
}
```

**Po (`StudentWeekDiscount.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed class StudentWeekDiscount : IDiscountPolicy
{
    private readonly IDiscountPolicy _fallback;

    public StudentWeekDiscount(IDiscountPolicy fallback)
    {
        _fallback = fallback;
    }

    public Money Discount(Money basePrice, string ticketType)
    {
        return ticketType == "S" ? basePrice.Percent(50) : _fallback.Discount(basePrice, ticketType);
    }
}
```

**Po (`TicketPricer.cs`):**

```csharp
public Money Price(Money basePrice, string ticketType, string? program)
{
    if (basePrice.CompareTo(Money.Zero) < 0)
    {
        throw new ArgumentException("base price must not be negative");
    }
    if (program == null)
    {
        throw new ArgumentException("program must not be null");
    }
    return basePrice.Minus(PolicyFor(program).Discount(basePrice, ticketType));
}

private static IDiscountPolicy PolicyFor(string program)
{
    return program switch
    {
        "STANDARD" => new StandardDiscount(),
        "STUDENT_WEEK" => new StudentWeekDiscount(new StandardDiscount()),
        "PREMIERE" => new PremiereDiscount(),
        _ => throw new ArgumentException("unknown program: " + program),
    };
}
```

**Uruchom:** test po każdej przeniesionej gałęzi.
**Co powiedzieć:** walidacja zostaje w kontekście, strategie są bezstanowe. `switch` nie zniknął - przeniósł się w jedno miejsce wyboru, a to jest w porządku.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s01 1 2`

### Krok 3: wybór strategii w korzeniu kompozycji

**Zmiany:**

1. Utwórz statyczną klasę `DiscountPrograms` i przenieś do niej `PolicyFor` pod nazwą `ForName(string? program)` (przeniesienie metody). Instancje strategii trzymaj jako pola `static readonly` (bezstanowe, więc współdzielone). Walidacja `program == null` przenosi się tutaj.
2. Zmień sygnatury `TicketPricer` (zmiana sygnatury): konstruktor przyjmuje `IDiscountPolicy` (z `ArgumentNullException.ThrowIfNull`), a `Price(basePrice, ticketType)` traci parametr `program`. Walidacja ujemnej ceny zostaje w `Price`.
3. Popraw klienta `PriceBoard`: zamiast pola z gotowym `TicketPricer` składa kontekst przy każdym żądaniu - `new TicketPricer(DiscountPrograms.ForName(request.Program))`.

**Przed (`TicketPricer.cs`):**

```csharp
public Money Price(Money basePrice, string ticketType, string? program)
{
    if (basePrice.CompareTo(Money.Zero) < 0)
    {
        throw new ArgumentException("base price must not be negative");
    }
    if (program == null)
    {
        throw new ArgumentException("program must not be null");
    }
    return basePrice.Minus(PolicyFor(program).Discount(basePrice, ticketType));
}

private static IDiscountPolicy PolicyFor(string program)
{
    return program switch
    {
        "STANDARD" => new StandardDiscount(),
        "STUDENT_WEEK" => new StudentWeekDiscount(new StandardDiscount()),
        "PREMIERE" => new PremiereDiscount(),
        _ => throw new ArgumentException("unknown program: " + program),
    };
}
```

**Przed (`PriceBoard.cs`):**

```csharp
private readonly TicketPricer _pricer = new();

public Money PriceFor(PriceRequest request)
{
    return _pricer.Price(request.Base, request.TicketType, request.Program);
}
```

**Po (`DiscountPrograms.cs`, nowy plik):**

```csharp
public static class DiscountPrograms
{
    private static readonly IDiscountPolicy Standard = new StandardDiscount();
    private static readonly IDiscountPolicy StudentWeek = new StudentWeekDiscount(Standard);
    private static readonly IDiscountPolicy Premiere = new PremiereDiscount();

    public static IDiscountPolicy ForName(string? program)
    {
        if (program == null)
        {
            throw new ArgumentException("program must not be null");
        }
        return program switch
        {
            "STANDARD" => Standard,
            "STUDENT_WEEK" => StudentWeek,
            "PREMIERE" => Premiere,
            _ => throw new ArgumentException("unknown program: " + program),
        };
    }
}
```

**Po (`TicketPricer.cs`):** usuń `PolicyFor`, cała klasa wygląda teraz tak:

```csharp
public sealed class TicketPricer
{
    private readonly IDiscountPolicy _policy;

    public TicketPricer(IDiscountPolicy policy)
    {
        ArgumentNullException.ThrowIfNull(policy);
        _policy = policy;
    }

    public Money Price(Money basePrice, string ticketType)
    {
        if (basePrice.CompareTo(Money.Zero) < 0)
        {
            throw new ArgumentException("base price must not be negative");
        }
        return basePrice.Minus(_policy.Discount(basePrice, ticketType));
    }
}
```

**Po (`PriceBoard.cs`):** pole `_pricer` znika:

```csharp
public Money PriceFor(PriceRequest request)
{
    return new TicketPricer(DiscountPrograms.ForName(request.Program))
        .Price(request.Base, request.TicketType);
}
```

**Uruchom:** test zielony; `S01SolutionTest` pokazuje nowy program zniżek (`BlackFridayDiscount`) bez zmiany kontekstu.
**Co powiedzieć:** wybór w konstruktorze **zamraża decyzję** i przesuwa moment błędu: w Start ujemna cena zgłaszała się przed nieznanym programem, teraz jest odwrotnie. To dokumentuje test `ChoosingInConstructorMovesTheUnknownProgramErrorEarlier` - taka zmiana wymaga świadomej zgody, nie jest "za darmo".
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s01 2 3`

### Rozwiązanie i uzasadnienie

`Step3`: `TicketPricer` zna tylko `IDiscountPolicy`, a nazwy programów zna `DiscountPrograms`. Nowy program zniżek to nowa strategia i wpis w jednym `switch`. Kontekst trzyma wspólną walidację.

### Pułapki

- `Func<Money, string, Money>` zamiast własnego interfejsu - działa, ale gubi nazwę pojęcia i nazwy parametrów w kontrakcie.
- Strategia z polami zmienianymi podczas liczenia, a potem współdzielona między wątkami.
- Porównywanie strategii-delegatów przez `==` - lambda nie ma stabilnej tożsamości, każde wyrażenie może dać nowy obiekt delegata.
- Zamknięcie punktu rozszerzeń (np. klasa bazowa z konstruktorem `private protected` zamiast interfejsu) - punkt rozszerzeń ma być otwarty.

### Pytanie do sali

Czy przy dwóch programach i jednym `if` Strategy nadal byłaby uzasadniona? Co musiałoby się zmieniać, żeby tak?

## Scena s02. Replace Conditional with Polymorphism - rodzaj seansu

**Temat ze slajdów:** 6.2. Polimorfizm zamiast instrukcji warunkowej (Replace Conditional with Polymorphism)
**Namespace:** `Training.Workshop.M6.S02Polymorphism` · **Test:** `scripts/warsztat.sh --lang cs test m6/s02` (`S02EquivalenceTest`, `S02SolutionTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `Screening` ma pole `_kind` i ten sam `switch` w trzech metodach, a pole `_value` znaczy raz minuty filmu, raz liczbę filmów. Wydzielamy podtyp dla każdego rodzaju seansu po kolei, aż zostaje zamknięta hierarchia rekordów z nazwanymi danymi.

**Zasada:** Replace Conditional with Polymorphism przenosi zachowanie zależne od rodzaju do podtypów, gdy selektor opisuje trwały rodzaj obiektu. Jeśli rodzaj zmienia się w czasie życia obiektu, to State, a jeśli algorytm wybiera klient - Strategy. Zaczynamy od znalezienia wszystkich miejsc tworzenia i deserializacji.

**Efekt:** Switche w zachowaniu znikają, zostaje jeden w `FromRow`, gdzie należy wiedza o konstrukcji, a dane mają jednoznaczne nazwy. Hierarchia jest zamknięta w assembly, ale kompilator C# nie sprawdza wyczerpania `switch` po typach - listę rodzajów pilnuje test.

**Różnica względem Javy:** C# nie ma `sealed ... permits` ani `sealed interface`. W krokach 1-2 hierarchię zamyka konstruktor bazy `private protected` (podklasy tylko w tym assembly), a podklasy są `sealed` z konstruktorami `internal`. Krok 3 to `abstract record Screening` z konstruktorem `private protected` i trzy `sealed record`. Switch po typach bez ramienia `_` daje ostrzeżenie CS8509 (przy `TreatWarningsAsErrors` - błąd), więc w `S02SolutionTest.ClientSwitchIsExhaustiveWithoutDefault` klient ma ramię `_ => throw new UnreachableException(...)`, a sygnał "nowy rodzaj psuje kompilację" zastępuje asercja refleksyjna: nieabstrakcyjne podtypy `Screening` to dokładnie Marathon, Premiere, Regular. Z tego samego powodu (CS8524) switche po enumie `Kind` w Start i kroku 1 mają ramię `_ => throw new ArgumentOutOfRangeException(...)`.

### Co widzimy

`Screening` ma pole `_kind` (Regular, Premiere, Marathon) i ten sam `switch` w trzech metodach: `Label()`, `DurationMinutes()`, `Price()`. Pole `_value` znaczy raz "minuty filmu", raz "liczba filmów". Rodzaj seansu jest **trwałą cechą obiektu** - nie zmienia się w czasie życia, więc to nie State, a klient go nie wybiera, więc to nie Strategy.

```csharp
public int DurationMinutes()
{
    return _kind switch
    {
        Kind.Regular => 20 + _value,
        Kind.Premiere => 30 + _value,
        Kind.Marathon => _value * 120 + (_value - 1) * 15,
        _ => throw new ArgumentOutOfRangeException(nameof(_kind)),
    };
}
```

Tworzenie jest w jednym miejscu: `Screening.FromRow(ScreeningRow)` (mapowanie wiersza z bazy). Zawsze najpierw szukamy miejsc tworzenia i deserializacji (wszystkich użyć konstruktora).

### Krok 1: Extract Subclass dla jednej gałęzi

**Zmiany:**

1. W `Screening` usuń `sealed`, konstruktor zmień z `private` na `private protected` (podklasy tylko w tym assembly), a `Label`, `DurationMinutes` i `Price` oznacz `virtual`. Dodaj `protected string Title => _title;`, żeby podklasa widziała tytuł.
2. Utwórz nowy plik `MarathonScreening.cs`: `public sealed class MarathonScreening : Screening` z konstruktorem `internal` i polem `_films`. Nadpisz (`override`) trzy metody i skopiuj do nich ciała gałęzi `Kind.Marathon`.
3. W `FromRow` gałąź "MARATHON" tworzy `new MarathonScreening(row.Title, row.Value)`; pozostałe gałęzie tworzą bazę wprost (`new Screening(Kind.Regular, ...)`).
4. W bazie martwe już gałęzie `Kind.Marathon` zamień na `throw new InvalidOperationException("handled by MarathonScreening")` - w `Label`, `DurationMinutes` i `Price` tak samo.

**Przed (`Screening.cs`):**

```csharp
public static Screening FromRow(ScreeningRow row)
{
    var kind = row.Kind switch
    {
        "REGULAR" => Kind.Regular,
        "PREMIERE" => Kind.Premiere,
        "MARATHON" => Kind.Marathon,
        _ => throw new ArgumentException("unknown screening kind: " + row.Kind),
    };
    return new Screening(kind, row.Title, row.Value);
}

public int DurationMinutes()
{
    return _kind switch
    {
        Kind.Regular => 20 + _value,
        Kind.Premiere => 30 + _value,
        Kind.Marathon => _value * 120 + (_value - 1) * 15,
        _ => throw new ArgumentOutOfRangeException(nameof(_kind)),
    };
}
```

**Po (`MarathonScreening.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed class MarathonScreening : Screening
{
    private readonly int _films;

    internal MarathonScreening(string title, int films)
        : base(Kind.Marathon, title, films)
    {
        _films = films;
    }

    public override string Label()
    {
        return "Maraton: " + Title + " (" + _films + " filmy)";
    }

    public override int DurationMinutes()
    {
        return _films * 120 + (_films - 1) * 15;
    }

    public override Money Price()
    {
        return Money.Of("20.00").Times(_films);
    }
}
```

**Po (`Screening.cs`):**

```csharp
public class Screening
{
    public enum Kind { Regular, Premiere, Marathon }

    private readonly Kind _kind;
    private readonly string _title;
    private readonly int _value;

    private protected Screening(Kind kind, string title, int value)
    {
        _kind = kind;
        _title = title;
        _value = value;
    }

    public static Screening FromRow(ScreeningRow row)
    {
        return row.Kind switch
        {
            "REGULAR" => new Screening(Kind.Regular, row.Title, row.Value),
            "PREMIERE" => new Screening(Kind.Premiere, row.Title, row.Value),
            "MARATHON" => new MarathonScreening(row.Title, row.Value),
            _ => throw new ArgumentException("unknown screening kind: " + row.Kind),
        };
    }

    protected string Title => _title;

    public virtual int DurationMinutes()
    {
        return _kind switch
        {
            Kind.Regular => 20 + _value,
            Kind.Premiere => 30 + _value,
            Kind.Marathon => throw new InvalidOperationException("handled by MarathonScreening"),
            _ => throw new ArgumentOutOfRangeException(nameof(_kind)),
        };
    }
    // Label() i Price() analogicznie: virtual, gałąź Kind.Marathon rzuca InvalidOperationException,
    // pozostałe gałęzie bez zmian.
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s02` - zielone.
**Co powiedzieć:** jedna gałąź naraz, jeden test kontraktowy dla wszystkich rodzajów. Martwa gałąź rzuca wyjątek zamiast po cichu liczyć bzdury.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s02 0 1`

### Krok 2: pozostałe podklasy, baza abstrakcyjna

**Zmiany:**

1. Powtórz ruch z kroku 1 dla pozostałych rodzajów: nowe pliki `RegularScreening.cs` i `PremiereScreening.cs` z ciałami swoich gałęzi; `FromRow` tworzy już tylko podklasy.
2. Oznacz klasę `Screening` jako `abstract`, a `Label`, `DurationMinutes` i `Price` jako `abstract` (bez ciał).
3. Usuń pole `_kind`, pole `_value` i enum `Kind` (bezpieczne usunięcie - najpierw upewnij się, że nie mają użyć). Konstruktor bazy zostaje z samym `title`. Jedynym `switch` zostaje `FromRow`.
4. W `MarathonScreening` popraw wywołanie konstruktora bazy: `base(Kind.Marathon, title, films)` zamienia się na `base(title)`.

**Przed:**

```csharp
public virtual int DurationMinutes()
{
    return _kind switch
    {
        Kind.Regular => 20 + _value,
        Kind.Premiere => 30 + _value,
        Kind.Marathon => throw new InvalidOperationException("handled by MarathonScreening"),
        _ => throw new ArgumentOutOfRangeException(nameof(_kind)),
    };
}
```

**Po (`RegularScreening.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed class RegularScreening : Screening
{
    private readonly int _runtime;

    internal RegularScreening(string title, int runtime)
        : base(title)
    {
        _runtime = runtime;
    }

    public override string Label()
    {
        return Title;
    }

    public override int DurationMinutes()
    {
        return 20 + _runtime;
    }

    public override Money Price()
    {
        return Money.Of("25.00");
    }
}
```

**Po (`PremiereScreening.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed class PremiereScreening : Screening
{
    private readonly int _runtime;

    internal PremiereScreening(string title, int runtime)
        : base(title)
    {
        _runtime = runtime;
    }

    public override string Label()
    {
        return "Premiera: " + Title;
    }

    public override int DurationMinutes()
    {
        return 30 + _runtime;
    }

    public override Money Price()
    {
        return Money.Of("35.00");
    }
}
```

**Po (`Screening.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public abstract class Screening
{
    private readonly string _title;

    private protected Screening(string title)
    {
        _title = title;
    }

    public static Screening FromRow(ScreeningRow row)
    {
        return row.Kind switch
        {
            "REGULAR" => new RegularScreening(row.Title, row.Value),
            "PREMIERE" => new PremiereScreening(row.Title, row.Value),
            "MARATHON" => new MarathonScreening(row.Title, row.Value),
            _ => throw new ArgumentException("unknown screening kind: " + row.Kind),
        };
    }

    protected string Title => _title;

    public abstract string Label();

    public abstract int DurationMinutes();

    public abstract Money Price();
}
```

**Po (`MarathonScreening.cs`):**

```csharp
internal MarathonScreening(string title, int films)
    : base(title)
{
    _films = films;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** `switch` w miejscu tworzenia jest właściwy - to jest wiedza o konstrukcji. Znikają za to switche w zachowaniu.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s02 1 2`

### Krok 3: forma C# - abstrakcyjny rekord i zapieczętowane rekordy

**Zmiany:**

1. Zamień klasę bazową na `abstract record Screening` z bezparametrowym konstruktorem `private protected`, statycznym `FromRow` i abstrakcyjną właściwością `Title` (pole `_title` znika).
2. Zamień każdą podklasę na pozycyjny `sealed record` w miejscu klasy z polami: `RegularScreening(string Title, int Runtime)`, `PremiereScreening(string Title, int Runtime)`, `MarathonScreening(string Title, int Films)`. Każdy rekord nadpisuje `Title` i trzy metody.
3. Dane mają teraz jednoznaczne nazwy (`Runtime`, `Films`) - dwuznaczne `_value` znika z kodu.

**Przed:** wszystkie cztery pliki w wersji z kroku 2 (klasy z polami `_title`, `_runtime`, `_films` i konstruktorami `internal`).

**Po (`Screening.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public abstract record Screening
{
    private protected Screening()
    {
    }

    public static Screening FromRow(ScreeningRow row)
    {
        return row.Kind switch
        {
            "REGULAR" => new RegularScreening(row.Title, row.Value),
            "PREMIERE" => new PremiereScreening(row.Title, row.Value),
            "MARATHON" => new MarathonScreening(row.Title, row.Value),
            _ => throw new ArgumentException("unknown screening kind: " + row.Kind),
        };
    }

    public abstract string Title { get; }

    public abstract string Label();

    public abstract int DurationMinutes();

    public abstract Money Price();
}
```

**Po (`RegularScreening.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public sealed record RegularScreening(string Title, int Runtime) : Screening
{
    public override string Title { get; } = Title;

    public override string Label()
    {
        return Title;
    }

    public override int DurationMinutes()
    {
        return 20 + Runtime;
    }

    public override Money Price()
    {
        return Money.Of("25.00");
    }
}
```

**Po (`PremiereScreening.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public sealed record PremiereScreening(string Title, int Runtime) : Screening
{
    public override string Title { get; } = Title;

    public override string Label()
    {
        return "Premiera: " + Title;
    }

    public override int DurationMinutes()
    {
        return 30 + Runtime;
    }

    public override Money Price()
    {
        return Money.Of("35.00");
    }
}
```

**Po (`MarathonScreening.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public sealed record MarathonScreening(string Title, int Films) : Screening
{
    public override string Title { get; } = Title;

    public override string Label()
    {
        return "Maraton: " + Title + " (" + Films + " filmy)";
    }

    public override int DurationMinutes()
    {
        return Films * 120 + (Films - 1) * 15;
    }

    public override Money Price()
    {
        return Money.Of("20.00").Times(Films);
    }
}
```

**Uruchom:** test zielony; `S02SolutionTest` zawiera `switch` klienta z ramieniem `_ => throw new UnreachableException(...)` i asercję listy podtypów.
**Co powiedzieć:** zamknięty zestaw rodzajów daje w Javie kontrolę kompilatora, a w C# tylko częściową: konstruktor `private protected` nie wpuści podtypów spoza assembly, ale nowy rodzaj w tym assembly nie zepsuje kompilacji żadnego `switch` - wyjdzie jako `UnreachableException` w runtime albo jako czerwony test listy rodzajów. Koszt jest więc inny niż w Javie: mniej pilnowania przez kompilator, za to nowy rodzaj nie psuje kodu poza modułem.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s02 2 3`

### Rozwiązanie i uzasadnienie

Trzy rekordy z własnymi danymi i zachowaniem. Znaczenie pól jest jednoznaczne, a test kontraktowy przechodzi przez wszystkie rodzaje, łącznie z nieznanym rodzajem w danych.

### Pułapki

- Pominięcie miejsc tworzenia (ORM, deserializator JSON, fabryka w innym projekcie) - obiekt powstanie jako zły podtyp albo wcale.
- Wywołanie metody wirtualnej z konstruktora bazy - podklasa widzi pola, których jej konstruktor jeszcze nie ustawił.
- Składowe `static` nie są polimorficzne - "nadpisanie" stałej w podklasie (`new`) nic nie daje przy wywołaniu przez typ bazowy.

### Pytanie do sali

Seans może zmienić się z "premiery" w "zwykły" po tygodniu. Czy to nadal polimorfizm, czy już State?

## Scena s03. Replace Type Code with Class - format jako typ

**Temat ze slajdów:** 6.3. Klasa zamiast kodu typu (Replace Type Code with Class)
**Namespace:** `Training.Workshop.M6.S03TypeCode` · **Test:** `scripts/warsztat.sh --lang cs test m6/s03` (`S03EquivalenceTest`, `S03SolutionTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Format seansu jest surowym `int` z CSV, a wiedza o kodach jest rozsiana po trzech metodach. Zamieniamy liczbę na enum `Format` tuż po odczycie, przenosimy do jego rozszerzeń etykietę, cenę i okulary, a tłumaczenie kodu trwałego zamykamy w mapperze `FormatCodes`.

**Zasada:** Replace Type Code with Class zastępuje prymitywny kod typem, który przejmuje walidację, normalizację i operacje pojęcia - co nie oznacza automatycznie hierarchii podklas. Enum wystarcza dla małego, zamkniętego zestawu, klasa jest lepsza przy aliasach i kodach zewnętrznych. Na granicy trwałości zostaje stabilny kod, nigdy `(int)format` ani `ToString()`.

**Efekt:** Poza mapperem żaden kod nie operuje na liczbach 1, 2, 3, a zapis CSV jest bez zmian. Zmiana formatu trwałego (np. na kody tekstowe) dotknie tylko mappera, ale to osobna decyzja, nie część tej refaktoryzacji.

**Różnica względem Javy:** enum C# nie ma pól ani metod. `Format` to zwykły `enum Format { TwoD, ThreeD, Imax }`, a operacje typu są w bloku członków rozszerzeń C# 14 (`extension(Format format)` w statycznej klasie `FormatExtensions`): w kroku 1 `format.Code` i statyczne `Format.FromCode(int)`, w kroku 2 właściwości `Label`, `BasePrice`, `RequiresGlasses` (jeden `switch` na operację zamiast danych w konstruktorach stałych), w kroku 3 mapowanie w `FormatCodes` na `Dictionary<Format, int>` zamiast `EnumMap`. Odpowiednikiem pułapki `ordinal()` jest `(int)format`. Przypadek "kod nie jest liczbą": `int.Parse` rzuca `FormatException`, które nie dziedziczy po `ArgumentException`; oczekiwany tekst to komunikat .NET `ERROR: The input string 'x' was not in a correct format.`.

### Co widzimy

Format seansu jest surowym `int` (1=2D, 2=3D, 3=IMAX) czytanym z CSV `Diuna;3`. Wiedza o kodzie jest w trzech metodach, a `NeedsGlasses` w ogóle nie waliduje kodu. Plik CSV musi nadal przechowywać `int` - to jest **granica trwałości**.

```csharp
private static Money BasePrice(int formatCode)
{
    return formatCode switch
    {
        Format2D => Money.Of("25.00"),
        ...
        _ => throw new ArgumentException("unknown format code: " + formatCode),
    };
}
```

### Krok 1: nowy typ i konwersja na granicy

**Zmiany:**

1. Utwórz nowy plik `Format.cs`: `enum Format { TwoD, ThreeD, Imax }` i obok statyczna klasa `FormatExtensions` z blokiem `extension(Format format)`. W bloku: właściwość `Code` (switch z jawnym przypisaniem 1, 2, 3) i statyczna metoda `FromCode(int)`, która szuka stałej o danym `Code`, a dla nieznanego kodu rzuca ten sam `ArgumentException` co Start.
2. W `Describe` zamień `int` na `Format` zaraz po odczycie: `var format = Format.FromCode(int.Parse(...))`.
3. Zmień sygnatury metod prywatnych `Label`, `BasePrice`, `NeedsGlasses`, `ToCsv` z `int` na `Format` (zmiana sygnatury); switche przechodzą na stałe enuma.
4. Usuń stałe `Format2D`, `Format3D`, `FormatImax`. Do CSV zapisuj `format.Code`.

**Przed (`ScreeningCsv.cs`, cały plik):**

```csharp
using System.Globalization;
using Training.Workshop.Shared;

public sealed class ScreeningCsv
{
    public const int Format2D = 1;
    public const int Format3D = 2;
    public const int FormatImax = 3;

    /// <summary>Wiersz "tytuł;kod" - np. "Diuna;3".</summary>
    public string Describe(string line)
    {
        var parts = line.Split(';');
        var title = parts[0];
        var formatCode = int.Parse(parts[1].Trim(), CultureInfo.InvariantCulture);
        return title + "|" + Label(formatCode) + "|" + BasePrice(formatCode)
            + "|okulary:" + (NeedsGlasses(formatCode) ? "tak" : "nie")
            + "|csv=" + ToCsv(title, formatCode);
    }

    private static string Label(int formatCode)
    {
        return formatCode switch
        {
            Format2D => "2D",
            Format3D => "3D",
            FormatImax => "IMAX",
            _ => throw new ArgumentException("unknown format code: " + formatCode),
        };
    }

    private static Money BasePrice(int formatCode)
    {
        return formatCode switch
        {
            Format2D => Money.Of("25.00"),
            Format3D => Money.Of("32.00"),
            FormatImax => Money.Of("40.00"),
            _ => throw new ArgumentException("unknown format code: " + formatCode),
        };
    }

    private static bool NeedsGlasses(int formatCode)
    {
        return formatCode == Format3D;
    }

    private static string ToCsv(string title, int formatCode)
    {
        return title + ";" + formatCode;
    }
}
```

**Po (`Format.cs`, nowy plik):**

```csharp
public enum Format
{
    TwoD,
    ThreeD,
    Imax,
}

/// <summary>Operacje typu Format (C# 14: członkowie rozszerzeń - enum nie ma własnych metod).</summary>
public static class FormatExtensions
{
    extension(Format format)
    {
        public int Code => format switch
        {
            Format.TwoD => 1,
            Format.ThreeD => 2,
            Format.Imax => 3,
            _ => throw new ArgumentOutOfRangeException(nameof(format)),
        };

        public static Format FromCode(int code)
        {
            foreach (var candidate in Enum.GetValues<Format>())
            {
                if (candidate.Code == code)
                {
                    return candidate;
                }
            }
            throw new ArgumentException("unknown format code: " + code);
        }
    }
}
```

**Po (`ScreeningCsv.cs`, cały plik):**

```csharp
using System.Globalization;
using Training.Workshop.Shared;

public sealed class ScreeningCsv
{
    /// <summary>Wiersz "tytuł;kod" - np. "Diuna;3".</summary>
    public string Describe(string line)
    {
        var parts = line.Split(';');
        var title = parts[0];
        var format = Format.FromCode(int.Parse(parts[1].Trim(), CultureInfo.InvariantCulture));
        return title + "|" + Label(format) + "|" + BasePrice(format)
            + "|okulary:" + (NeedsGlasses(format) ? "tak" : "nie")
            + "|csv=" + ToCsv(title, format);
    }

    private static string Label(Format format)
    {
        return format switch
        {
            Format.TwoD => "2D",
            Format.ThreeD => "3D",
            Format.Imax => "IMAX",
            _ => throw new ArgumentOutOfRangeException(nameof(format)),
        };
    }

    private static Money BasePrice(Format format)
    {
        return format switch
        {
            Format.TwoD => Money.Of("25.00"),
            Format.ThreeD => Money.Of("32.00"),
            Format.Imax => Money.Of("40.00"),
            _ => throw new ArgumentOutOfRangeException(nameof(format)),
        };
    }

    private static bool NeedsGlasses(Format format)
    {
        return format == Format.ThreeD;
    }

    private static string ToCsv(string title, Format format)
    {
        return title + ";" + format.Code;
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s03` - zielone, łącznie z "nieznany kod" i "kod nie jest liczbą".
**Co powiedzieć:** enum wystarcza, bo zestaw jest mały i zamknięty. Trwały kod to jawne przypisanie, nigdy `(int)format` ani `ToString()`.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s03 0 1`

### Krok 2: Move Method do typu

**Zmiany:**

1. Przenieś `Label`, `BasePrice` i `NeedsGlasses` z `ScreeningCsv` do bloku rozszerzeń jako właściwości `Label`, `BasePrice`, `RequiresGlasses` (przeniesienie metody): wytnij każdy `switch` i wklej jako ciało właściwości w `extension(Format format)`.
2. Kwoty wyciągnij do pól `static readonly` w `FormatExtensions` (`TwoDPrice`, `ThreeDPrice`, `ImaxPrice`).
3. W `Describe` zastąp wywołania metod odczytem właściwości (`format.Label`, `format.BasePrice`, `format.RequiresGlasses`), a `ToCsv` wpisz wprost w wynik: `title + ";" + format.Code`. Prywatne metody znikają z `ScreeningCsv`.

**Przed:**

```csharp
return title + "|" + Label(format) + "|" + BasePrice(format)
    + "|okulary:" + (NeedsGlasses(format) ? "tak" : "nie")
    + "|csv=" + ToCsv(title, format);
...
private static string Label(Format format)
{
    return format switch
    {
        Format.TwoD => "2D",
        Format.ThreeD => "3D",
        Format.Imax => "IMAX",
        _ => throw new ArgumentOutOfRangeException(nameof(format)),
    };
}
```

**Po (`Format.cs`):** enum bez zmian, klasa `FormatExtensions` wygląda teraz tak (dochodzi `using Training.Workshop.Shared;` na górze pliku):

```csharp
public static class FormatExtensions
{
    private static readonly Money TwoDPrice = Money.Of("25.00");
    private static readonly Money ThreeDPrice = Money.Of("32.00");
    private static readonly Money ImaxPrice = Money.Of("40.00");

    extension(Format format)
    {
        public int Code => format switch
        {
            Format.TwoD => 1,
            Format.ThreeD => 2,
            Format.Imax => 3,
            _ => throw new ArgumentOutOfRangeException(nameof(format)),
        };

        public string Label => format switch
        {
            Format.TwoD => "2D",
            Format.ThreeD => "3D",
            Format.Imax => "IMAX",
            _ => throw new ArgumentOutOfRangeException(nameof(format)),
        };

        public Money BasePrice => format switch
        {
            Format.TwoD => TwoDPrice,
            Format.ThreeD => ThreeDPrice,
            Format.Imax => ImaxPrice,
            _ => throw new ArgumentOutOfRangeException(nameof(format)),
        };

        public bool RequiresGlasses => format == Format.ThreeD;

        public static Format FromCode(int code)
        {
            foreach (var candidate in Enum.GetValues<Format>())
            {
                if (candidate.Code == code)
                {
                    return candidate;
                }
            }
            throw new ArgumentException("unknown format code: " + code);
        }
    }
}
```

**Po (`ScreeningCsv.cs`, cały plik):** metody prywatne i `using Training.Workshop.Shared;` znikają:

```csharp
using System.Globalization;

public sealed class ScreeningCsv
{
    /// <summary>Wiersz "tytuł;kod" - np. "Diuna;3".</summary>
    public string Describe(string line)
    {
        var parts = line.Split(';');
        var title = parts[0];
        var format = Format.FromCode(int.Parse(parts[1].Trim(), CultureInfo.InvariantCulture));
        return title + "|" + format.Label + "|" + format.BasePrice
            + "|okulary:" + (format.RequiresGlasses ? "tak" : "nie")
            + "|csv=" + title + ";" + format.Code;
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** nowy typ przejmuje walidację, normalizację i operacje pojęcia. Nie oznacza to automatycznie hierarchii klas. W C# "typ z operacjami" to enum plus członkowie rozszerzeń - wywołanie `format.Label` wygląda jak właściwość typu.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s03 1 2`

### Krok 3: mapper migracyjny na granicy trwałości

**Zmiany:**

1. Utwórz nowy plik `FormatCodes.cs`: statyczna klasa ze słownikiem `Dictionary<Format, int>` (trzymanym jako `IReadOnlyDictionary`) i metodami `FromCode(int)` (szuka wpisu po wartości; nieznany kod rzuca ten sam `ArgumentException`) oraz `ToCode(Format)`.
2. Usuń `Code` i `FromCode` z bloku rozszerzeń - typ domenowy traci wiedzę o kodach trwałych.
3. W `ScreeningCsv.Describe` czytaj format przez `FormatCodes.FromCode(...)`, a do CSV zapisuj `FormatCodes.ToCode(format)`. Reszta kodu rozmawia wyłącznie z `Format`.

**Przed:**

```csharp
extension(Format format)
{
    public int Code => format switch
    {
        Format.TwoD => 1,
        Format.ThreeD => 2,
        Format.Imax => 3,
        _ => throw new ArgumentOutOfRangeException(nameof(format)),
    };
    ...
    public static Format FromCode(int code) { ... }
}
...
var format = Format.FromCode(int.Parse(parts[1].Trim(), CultureInfo.InvariantCulture));
... + "|csv=" + title + ";" + format.Code;
```

**Po (`FormatCodes.cs`, nowy plik):**

```csharp
public static class FormatCodes
{
    private static readonly IReadOnlyDictionary<Format, int> Codes = new Dictionary<Format, int>
    {
        [Format.TwoD] = 1,
        [Format.ThreeD] = 2,
        [Format.Imax] = 3,
    };

    public static Format FromCode(int code)
    {
        foreach (var entry in Codes)
        {
            if (entry.Value == code)
            {
                return entry.Key;
            }
        }
        throw new ArgumentException("unknown format code: " + code);
    }

    public static int ToCode(Format format)
    {
        return Codes[format];
    }
}
```

**Po (`ScreeningCsv.cs`):**

```csharp
public string Describe(string line)
{
    var parts = line.Split(';');
    var title = parts[0];
    var format = FormatCodes.FromCode(int.Parse(parts[1].Trim(), CultureInfo.InvariantCulture));
    return title + "|" + format.Label + "|" + format.BasePrice
        + "|okulary:" + (format.RequiresGlasses ? "tak" : "nie")
        + "|csv=" + title + ";" + FormatCodes.ToCode(format);
}
```

**Uruchom:** test zielony; `S03SolutionTest.PersistentCodeIsNotTheOrdinal` sprawdza, że `(int)Format.Imax` to 2, a kod trwały to 3.
**Co powiedzieć:** gdy kiedyś przejdziemy na kody tekstowe ("IMAX" w bazie), zmieni się tylko mapper - może przez pewien czas czytać oba formaty. Zmiana formatu trwałego to osobna decyzja, nie część tej refaktoryzacji.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s03 2 3`

### Rozwiązanie i uzasadnienie

Typ domenowy bez wiedzy o bazie plus mapper na granicy. Enum, bo zestaw jest zamknięty. Klasę z prywatnym konstruktorem i instancjami statycznymi (w tym porcie `Format` ze sceny s20) wybralibyśmy przy aliasach, kodach zewnętrznych albo gdy lista wartości pochodzi z konfiguracji.

### Pułapki

- Zapis `(int)format` do bazy - dodanie wartości w środku enuma przestawia dane.
- Zapis `ToString()` (nazwy stałej) - ktoś ją "upiększy" przy Rename i CSV przestanie się wczytywać.
- Zmiana komunikatu wyjątku przy nieznanym kodzie - to też obserwowalne zachowanie (logi, monitoring).

### Pytanie do sali

Kiedy wybralibyście klasę zamiast enuma dla formatu? Co w domenie kina mogłoby to wymusić?

## Scena s04. Encapsulate Classes with Factory - bilety

**Temat ze slajdów:** 6.5. Ukrycie klas za Fabryką (Encapsulate Classes with Factory)
**Namespace:** `Training.Workshop.M6.S04EncapsulateFactory` · **Test:** `scripts/warsztat.sh --lang cs test m6/s04` (`S04EquivalenceTest`, `S04SolutionTest`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `BoxOffice` tworzy `StandardTicket` i `VipTicket` przez `new` i sam zna regułę VIP (rząd 10+). Przekierowujemy tworzenie do metod fabryki `Tickets`, przenosimy tam regułę wyboru biletu, a na końcu chowamy klasy konkretne w fabryce jako typy prywatne.

**Zasada:** Encapsulate Classes with Factory ukrywa klasy konkretne za publiczną granicą tworzenia, gdy klient potrzebuje tylko wspólnego interfejsu. Tworzenie przekierowujemy pojedynczo, a widoczność ograniczamy dopiero na końcu. Nie mylić z Extract Factory Class, która wydziela tworzenie z klasy o innej odpowiedzialności.

**Efekt:** Publiczne zostają tylko `ITicket` i `Tickets`, więc nowy rodzaj biletu nie zmienia żadnego klienta. Ryzykiem zostają miejsca tworzenia, których kompilator nie widzi (refleksja, DI, deserializacja), a w bibliotece publicznej potrzebny byłby etap `[Obsolete]`.

**Różnica względem Javy:** podpakiet `tickets` to namespace `Ticketing` (namespace `...Tickets` kolidowałby z klasą fabryki `Tickets`). W kroku 3 Java odbiera klasom `public` i zostają package-private. W C# `internal` nie ukryłby ich przed `BoxOffice` (to samo assembly), więc klasy konkretne stają się prywatnymi rekordami zagnieżdżonymi w `public static partial class Tickets` - każdy nadal we własnym pliku (`StandardTicket.cs`, `VipTicket.cs`). `S04SolutionTest` sprawdza refleksją `IsNestedPrivate` dla biletów i `IsPublic` dla `Tickets` i `ITicket`.

### Co widzimy

`BoxOffice` (inny namespace niż bilety) tworzy `StandardTicket` i `VipTicket` przez `new` w dwóch miejscach i zna regułę VIP (rząd 10+). Klasy biletów są publiczne, choć klient potrzebuje tylko interfejsu `ITicket`.

```csharp
tickets.Add(row >= 10
    ? new VipTicket(title, basePrice, row)
    : new StandardTicket(title, basePrice, row));
```

### Krok 1: metody tworzące

**Zmiany:**

1. W namespace `Ticketing` utwórz nowy plik `Tickets.cs`: statyczna klasa `Tickets` z metodami tworzącymi `Standard(title, basePrice, row)` i `Vip(title, basePrice, row)`, obie zwracają `ITicket` i wołają `new` na klasie konkretnej.
2. Znajdź wszystkie użycia konstruktorów `StandardTicket` i `VipTicket` - to dwa miejsca w `BoxOffice` (`Sell` i pętla w `SellAll`) - i zastąp każde `new` wywołaniem metody tworzącej.

**Przed (`BoxOffice.cs`):**

```csharp
public ITicket Sell(string title, Money basePrice, int row)
{
    if (row >= 10)
    {
        return new VipTicket(title, basePrice, row);
    }
    return new StandardTicket(title, basePrice, row);
}

public List<ITicket> SellAll(string title, Money basePrice, IReadOnlyList<int> rows)
{
    var tickets = new List<ITicket>();
    foreach (var row in rows)
    {
        tickets.Add(row >= 10
            ? new VipTicket(title, basePrice, row)
            : new StandardTicket(title, basePrice, row));
    }
    return tickets;
}
```

**Po (`Tickets.cs`, nowy plik w namespace `Ticketing`):**

```csharp
using Training.Workshop.Shared;

public static class Tickets
{
    public static ITicket Standard(string title, Money basePrice, int row)
    {
        return new StandardTicket(title, basePrice, row);
    }

    public static ITicket Vip(string title, Money basePrice, int row)
    {
        return new VipTicket(title, basePrice, row);
    }
}
```

**Po (`BoxOffice.cs`):**

```csharp
public ITicket Sell(string title, Money basePrice, int row)
{
    if (row >= 10)
    {
        return Tickets.Vip(title, basePrice, row);
    }
    return Tickets.Standard(title, basePrice, row);
}

public List<ITicket> SellAll(string title, Money basePrice, IReadOnlyList<int> rows)
{
    var tickets = new List<ITicket>();
    foreach (var row in rows)
    {
        tickets.Add(row >= 10 ? Tickets.Vip(title, basePrice, row) : Tickets.Standard(title, basePrice, row));
    }
    return tickets;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s04` - zielone.
**Co powiedzieć:** przekierowujemy tworzenie pojedynczo; klient nie używa już klas konkretnych.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s04 0 1`

### Krok 2: decyzja do fabryki

**Zmiany:**

1. W `Tickets` dodaj metodę `ForSeat(title, basePrice, row)` i przenieś do niej warunek `row >= 10` z `BoxOffice` (przeniesienie metody). Próg wyciągnij do stałej `private const int VipFromRow = 10` (wprowadzenie stałej).
2. Usuń z fabryki metody `Standard` i `Vip` - `ForSeat` zostaje jedynym wejściem.
3. W `BoxOffice.Sell` zostaw delegację do `Tickets.ForSeat(...)`, a pętla w `SellAll` woła `Sell`.

**Przed:**

```csharp
public ITicket Sell(string title, Money basePrice, int row)
{
    if (row >= 10)
    {
        return Tickets.Vip(title, basePrice, row);
    }
    return Tickets.Standard(title, basePrice, row);
}
```

**Po (`Tickets.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public static class Tickets
{
    private const int VipFromRow = 10;

    public static ITicket ForSeat(string title, Money basePrice, int row)
    {
        if (row >= VipFromRow)
        {
            return new VipTicket(title, basePrice, row);
        }
        return new StandardTicket(title, basePrice, row);
    }
}
```

**Po (`BoxOffice.cs`):**

```csharp
public ITicket Sell(string title, Money basePrice, int row)
{
    return Tickets.ForSeat(title, basePrice, row);
}

public List<ITicket> SellAll(string title, Money basePrice, IReadOnlyList<int> rows)
{
    var tickets = new List<ITicket>();
    foreach (var row in rows)
    {
        tickets.Add(Sell(title, basePrice, row));
    }
    return tickets;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** reguła "który bilet" jest teraz w jednym miejscu - to właściwy dom dla `if` o konstrukcji.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s04 1 2`

### Krok 3: ograniczenie widoczności

**Zmiany:**

1. Oznacz `Tickets` jako `public static partial class`.
2. W plikach `StandardTicket.cs` i `VipTicket.cs` owiń każdy bilet tą samą klasą częściową `Tickets` i zamień klasę na `private sealed record` pozycyjny (np. `VipTicket(string Title, Money Base, int Row)`); pola i konstruktor zastępują parametry rekordu.
3. Skompiluj: każde użycie biletów spoza fabryki podkreśli teraz kompilator - to inwentaryzacja klientów, których trzeba by zmigrować (tu nie ma już żadnego).

**Przed (`VipTicket.cs`; `StandardTicket.cs` analogicznie, z `Price()` zwracającym `_base` i opisem bez "VIP"):**

```csharp
public sealed class VipTicket : ITicket
{
    private readonly string _title;
    private readonly Money _base;
    private readonly int _row;

    public VipTicket(string title, Money basePrice, int row)
    {
        _title = title;
        _base = basePrice;
        _row = row;
    }

    public Money Price()
    {
        return _base.Plus(Money.Of("10.00"));
    }

    public string Describe()
    {
        return _title + " r" + _row + " VIP " + Price();
    }
}
```

**Po (`Tickets.cs`):** tylko nagłówek klasy:

```csharp
public static partial class Tickets
```

**Po (`VipTicket.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public static partial class Tickets
{
    private sealed record VipTicket(string Title, Money Base, int Row) : ITicket
    {
        public Money Price()
        {
            return Base.Plus(Money.Of("10.00"));
        }

        public string Describe()
        {
            return Title + " r" + Row + " VIP " + Price();
        }
    }
}
```

**Po (`StandardTicket.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public static partial class Tickets
{
    private sealed record StandardTicket(string Title, Money Base, int Row) : ITicket
    {
        public Money Price()
        {
            return Base;
        }

        public string Describe()
        {
            return Title + " r" + Row + " " + Price();
        }
    }
}
```

**Uruchom:** test zielony; `S04SolutionTest` sprawdza widoczność refleksją.
**Co powiedzieć:** widoczność ograniczamy na końcu, gdy wszyscy klienci już przeszli. W bibliotece publicznej potrzebny byłby etap `[Obsolete]`. W C# `internal` to granica assembly, nie namespace - dlatego ukrywamy typy w samej fabryce.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s04 2 3`

### Rozwiązanie i uzasadnienie

Publiczne są tylko `ITicket` i `Tickets`. Nowy rodzaj biletu (np. miejsce dla osoby na wózku) nie zmienia żadnego klienta.

### Pułapki

- Zapomniane miejsca tworzenia: refleksja, kontener DI, deserializacja JSON wymagająca publicznego konstruktora.
- Fabryka rosnąca w globalny rejestr wszystkiego ("ServiceLocator").
- Fabryka tworząca warianty z wyprzedzeniem - kosztowne efekty uruchamiane wcześniej niż w starej gałęzi.

### Pytanie do sali

Co się zmienia, jeśli klasy biletów są używane przez ORM (np. Entity Framework)?

## Scena s05. Extract Factory Class - tworzenie rezerwacji

**Temat ze slajdów:** 6.5. Wyodrębnienie klasy fabryki (Extract Factory Class)
**Namespace:** `Training.Workshop.M6.S05ExtractFactory` · **Test:** `scripts/warsztat.sh --lang cs test m6/s05` (`S05EquivalenceTest`, `S05SolutionTest`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `ReservationService` pilnuje zajętości miejsc, ale też buduje rezerwacje (numer, opłata online, termin ważności), i to w dwóch kopiach. Wyciągamy tworzenie do metody, potem do klasy `ReservationFactory`, a na końcu przekazujemy fabrykę do serwisu przez konstruktor.

**Zasada:** Extract Factory Class wydziela wiedzę o tworzeniu obiektów z klasy, która ma inną główną odpowiedzialność. Fabryka to zwykła zależność wstrzykiwana konstruktorem, a nie globalny rejestr ani zestaw metod statycznych. Kolejność efektów przy tworzeniu (tu: numer pobierany przed walidacją kanału) jest częścią kontraktu.

**Efekt:** Fabryka wie, jak powstaje rezerwacja, serwis wie, kiedy wolno ją utworzyć, i każdą da się testować osobno. "Spalanie" numeru przy błędnym kanale zostaje celowo - jego naprawa byłaby zmianą zachowania.

**Różnica względem Javy:** `Clock` to w porcie `TimeProvider`, czas lokalny `_clock.GetLocalNow().DateTime` (w testach `FakeTimeProvider` w strefie UTC). W oczekiwanym wyniku scenariusza nazwy wyjątków są z .NET: `InvalidOperationException: seat taken: A1` i `ArgumentException: unknown channel: ...` zamiast `IllegalStateException`/`IllegalArgumentException`.

### Co widzimy

`ReservationService` pilnuje zajętości miejsc, ale też buduje rezerwację: numer z licznika, opłata online 2.00 za bilet, termin ważności 15 minut. Ta wiedza jest skopiowana w `Reserve` i `ReserveGroup`. Subtelność: numer jest pobierany **przed** walidacją kanału - błędny kanał "spala" numer.

```csharp
_sequence++;
var id = "R" + _sequence;
if (channel != "ONLINE" && channel != "BOX_OFFICE")
{
    throw new ArgumentException("unknown channel: " + channel);
}
```

Test to scenariusz kilku rezerwacji na jednym serwisie: zajęte miejsce nie zużywa numeru, nieznany kanał zużywa.

### Krok 1: Extract Method dla tworzenia

**Zmiany:**

1. W `Reserve` wydziel blok od `_sequence++` do `new Reservation(...)` do prywatnej metody `NewReservation(channel, email, seats)` (wyodrębnienie metody). Linia `_takenSeats.UnionWith(seats)` zostaje w `Reserve`, po wywołaniu.
2. W `ReserveGroup` zastąp skopiowany blok wywołaniem `NewReservation("ONLINE", email, seats)`.
3. Pętlę sprawdzającą zajętość miejsc wydziel do prywatnej metody `RequireFree(seats)` i wywołaj ją w obu metodach publicznych.

**Przed (`ReservationService.cs`):**

```csharp
public Reservation Reserve(string channel, string email, IReadOnlyList<string> seats)
{
    foreach (var seat in seats)
    {
        if (_takenSeats.Contains(seat))
        {
            throw new InvalidOperationException("seat taken: " + seat);
        }
    }
    _sequence++;
    var id = "R" + _sequence;
    if (channel != "ONLINE" && channel != "BOX_OFFICE")
    {
        throw new ArgumentException("unknown channel: " + channel);
    }
    var fee = channel == "ONLINE" ? Money.Of("2.00").Times(seats.Count) : Money.Zero;
    DateTime? expiresAt = channel == "ONLINE"
        ? _clock.GetLocalNow().DateTime.AddMinutes(15)
        : null;
    _takenSeats.UnionWith(seats);
    return new Reservation(id, channel, email, seats.ToList(), fee, expiresAt);
}

public Reservation ReserveGroup(string email, IReadOnlyList<string> seats)
{
    if (seats.Count < 10)
    {
        throw new ArgumentException("group needs 10+ seats");
    }
    foreach (var seat in seats)
    {
        if (_takenSeats.Contains(seat))
        {
            throw new InvalidOperationException("seat taken: " + seat);
        }
    }
    _sequence++;
    var id = "R" + _sequence;
    var fee = Money.Of("2.00").Times(seats.Count);
    var expiresAt = _clock.GetLocalNow().DateTime.AddMinutes(15);
    _takenSeats.UnionWith(seats);
    return new Reservation(id, "ONLINE", email, seats.ToList(), fee, expiresAt);
}
```

**Po (`ReservationService.cs`):** pola i konstruktor bez zmian, reszta klasy wygląda tak:

```csharp
public Reservation Reserve(string channel, string email, IReadOnlyList<string> seats)
{
    RequireFree(seats);
    var reservation = NewReservation(channel, email, seats);
    _takenSeats.UnionWith(seats);
    return reservation;
}

public Reservation ReserveGroup(string email, IReadOnlyList<string> seats)
{
    if (seats.Count < 10)
    {
        throw new ArgumentException("group needs 10+ seats");
    }
    RequireFree(seats);
    var reservation = NewReservation("ONLINE", email, seats);
    _takenSeats.UnionWith(seats);
    return reservation;
}

private void RequireFree(IReadOnlyList<string> seats)
{
    foreach (var seat in seats)
    {
        if (_takenSeats.Contains(seat))
        {
            throw new InvalidOperationException("seat taken: " + seat);
        }
    }
}

private Reservation NewReservation(string channel, string email, IReadOnlyList<string> seats)
{
    _sequence++;
    var id = "R" + _sequence;
    if (channel != "ONLINE" && channel != "BOX_OFFICE")
    {
        throw new ArgumentException("unknown channel: " + channel);
    }
    var fee = channel == "ONLINE" ? Money.Of("2.00").Times(seats.Count) : Money.Zero;
    DateTime? expiresAt = channel == "ONLINE"
        ? _clock.GetLocalNow().DateTime.AddMinutes(15)
        : null;
    return new Reservation(id, channel, email, seats.ToList(), fee, expiresAt);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s05` - zielone.
**Co powiedzieć:** kolejność efektów zostaje: najpierw sprawdzenie miejsc, potem numer, potem walidacja kanału. Gdybyśmy przy okazji "poprawili" kolejność, test to wychwyci.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s05 0 1`

### Krok 2: Extract Class - ReservationFactory

**Zmiany:**

1. Utwórz nowy plik `ReservationFactory.cs` i przenieś do niego `NewReservation` razem z polami `_clock` i `_sequence` (wyodrębnienie klasy). W fabryce metoda nazywa się `Create`, a konstruktor przyjmuje `TimeProvider`.
2. W serwisie zamień pola `_clock` i `_sequence` na pole `_factory`; konstruktor `ReservationService(TimeProvider clock)` tworzy `new ReservationFactory(clock)` - jego sygnatura się nie zmienia. Usuń `NewReservation` oraz zbędny już `using Training.Workshop.Shared;`.
3. `Reserve` i `ReserveGroup` wołają teraz `_factory.Create(...)` zamiast `NewReservation(...)` (reszta ich ciał bez zmian).

**Przed (`ReservationService.cs`):**

```csharp
private readonly TimeProvider _clock;
private readonly HashSet<string> _takenSeats = [];
private int _sequence;

public ReservationService(TimeProvider clock)
{
    _clock = clock;
}
```

(oraz metoda `NewReservation` z kroku 1, przenoszona teraz w całości do fabryki)

**Po (`ReservationFactory.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed class ReservationFactory
{
    private readonly TimeProvider _clock;
    private int _sequence;

    public ReservationFactory(TimeProvider clock)
    {
        _clock = clock;
    }

    public Reservation Create(string channel, string email, IReadOnlyList<string> seats)
    {
        _sequence++;
        var id = "R" + _sequence;
        if (channel != "ONLINE" && channel != "BOX_OFFICE")
        {
            throw new ArgumentException("unknown channel: " + channel);
        }
        var fee = channel == "ONLINE" ? Money.Of("2.00").Times(seats.Count) : Money.Zero;
        DateTime? expiresAt = channel == "ONLINE"
            ? _clock.GetLocalNow().DateTime.AddMinutes(15)
            : null;
        return new Reservation(id, channel, email, seats.ToList(), fee, expiresAt);
    }
}
```

**Po (`ReservationService.cs`):**

```csharp
private readonly ReservationFactory _factory;
private readonly HashSet<string> _takenSeats = [];

public ReservationService(TimeProvider clock)
{
    _factory = new ReservationFactory(clock);
}
```

oraz w obu metodach publicznych:

```csharp
var reservation = _factory.Create(channel, email, seats);          // Reserve
var reservation = _factory.Create("ONLINE", email, seats);         // ReserveGroup
```

**Uruchom:** test zielony.
**Co powiedzieć:** klienci serwisu niczego nie zauważyli. Serwis ma jedną odpowiedzialność: dostępność miejsc.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s05 1 2`

### Krok 3: fabryka jako zależność

**Zmiany:**

1. Dodaj konstruktor `ReservationService(ReservationFactory factory)` z `ArgumentNullException.ThrowIfNull(factory)`; to on ustawia pole `_factory`.
2. Dotychczasowy konstruktor `ReservationService(TimeProvider clock)` zamień na delegację `: this(new ReservationFactory(clock))` - klienci nie muszą się zmieniać.

**Przed:**

```csharp
public ReservationService(TimeProvider clock)
{
    _factory = new ReservationFactory(clock);
}
```

**Po (`ReservationService.cs`):**

```csharp
/// <summary>Dotychczasowy konstruktor zostaje jako wygodny skrót - klienci nie muszą się zmieniać.</summary>
public ReservationService(TimeProvider clock)
    : this(new ReservationFactory(clock))
{
}

public ReservationService(ReservationFactory factory)
{
    ArgumentNullException.ThrowIfNull(factory);
    _factory = factory;
}
```

**Uruchom:** test zielony; `S05SolutionTest` testuje fabrykę osobno i pokazuje współdzieloną numerację.
**Co powiedzieć:** fabryka to zwykła zależność wstrzykiwana konstruktorem, nie globalny rejestr. Dwie usługi z jedną fabryką dzielą numerację - to decyzja korzenia kompozycji.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s05 2 3`

### Rozwiązanie i uzasadnienie

`ReservationFactory` wie, jak powstaje rezerwacja (numer, opłata, termin), `ReservationService` wie, kiedy wolno ją utworzyć. Każdą da się testować osobno.

### Pułapki

- "Naprawienie" spalania numerów w ramach refaktoryzacji - to zmiana zachowania (luki w numeracji mogą być wymagane przez księgowość albo przez nią zabronione).
- Zegar pobierany przez `DateTime.Now` bez `TimeProvider` - fabryka staje się nietestowalna.
- Fabryka ze statycznymi metodami i statycznym licznikiem - wraca globalny stan.

### Pytanie do sali

Czy numeracja rezerwacji powinna należeć do fabryki, czy do repozytorium? Co przemawia za każdą opcją?

## Scena s06. Encapsulate Composite with Builder - repertuar dnia

**Temat ze slajdów:** 6.4. Budowniczy dla struktury złożonej (Encapsulate Composite with Builder)
**Namespace:** `Training.Workshop.M6.S06Builder` · **Test:** `scripts/warsztat.sh --lang cs test m6/s06` (`S06EquivalenceTest`, `S06SolutionTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `WeekendPlanner` składa drzewo dzień - sala - seans ręcznie z `new` i `Add`, a węzły są mutowalne. Wprowadzamy `ScheduleBuilder`: najpierw z bieżącą salą, potem z niemutowalnymi rekordami i jednorazowym `Build()`, na końcu z zagnieżdżoną lambdą dla każdej sali.

**Zasada:** Encapsulate Composite with Builder ukrywa budowę drzewa za API, które mówi "co" zbudować, a nie "jak". Jest uzasadniony, gdy budowa jest wieloetapowa i ma własne niezmienniki (kolejność, pusta grupa, unikalność nazw). Builder jest jednorazowy, a lambda gałęzi wykonuje się synchronicznie dokładnie raz.

**Efekt:** Wcięcia kodu planera odpowiadają poziomom repertuaru, a gotowego drzewa nie da się zmodyfikować. Unikalność nazw sal to świadomie dodany nowy niezmiennik - Start pozwalał na duplikaty, więc dla błędnych danych zachowanie się zmienia.

**Różnica względem Javy:** `LocalDate`/`LocalTime` to `DateOnly`/`TimeOnly`, a dzień tygodnia w wydruku to nazwa enuma .NET (`2026-10-03 Saturday` zamiast `SATURDAY`). W kroku 2 `LinkedHashMap` to `OrderedDictionary<string, List<Screening>>` (.NET 9+), a niemutowalność rekordów daje kopia `ToList().AsReadOnly()` w inicjatorze właściwości (`S06SolutionTest.BuiltTreeIsImmutable` rzutuje listy na `ICollection<T>` i oczekuje `NotSupportedException` przy `Clear()`). W kroku 3 `Consumer<HallBuilder>` to `Action<HallBuilder>`, a konstruktor `HallBuilder` jest `internal`, bo klasa zewnętrzna C# nie widzi prywatnych składowych klasy zagnieżdżonej.

### Co widzimy

`WeekendPlanner.Plan(date)` buduje drzewo dzień - sala - seans ręcznie: dużo `new` i `Add`, a o `day.Add(hall2)` łatwo zapomnieć. Kod nie przypomina kształtu repertuaru, a węzły są mutowalne.

```csharp
var hall2 = new Hall("Sala 2");
if (weekend)
{
    hall2.Add(new Screening("Kraina Lodu", new TimeOnly(10, 0)));
}
hall2.Add(new Screening("Amator", new TimeOnly(17, 30)));
day.Add(hall2);
```

### Krok 1: klasyczny Builder z bieżącym węzłem

**Zmiany:**

1. Utwórz nowy plik `ScheduleBuilder.cs`: konstruktor `ScheduleBuilder(DateOnly date)` tworzy `DaySchedule`; metoda `Hall(name)` tworzy salę, dodaje ją do dnia, zapamiętuje jako bieżącą i zwraca `this`; `Screening(title, hour, minute)` dodaje seans do bieżącej sali, a bez sali rzuca `InvalidOperationException("screening without hall")`; `Build()` zwraca dzień.
2. Przepisz `WeekendPlanner.Plan` na łańcuch wywołań buildera; seanse weekendowe dodawaj warunkowo przez `builder.Screening(...)`. Węzły drzewa zostają bez zmian.

**Przed (`WeekendPlanner.cs`):**

```csharp
public DaySchedule Plan(DateOnly date)
{
    var dayOfWeek = date.DayOfWeek;
    var weekend = dayOfWeek == DayOfWeek.Saturday || dayOfWeek == DayOfWeek.Sunday;
    var day = new DaySchedule(date);
    var hall1 = new Hall("Sala 1");
    hall1.Add(new Screening("Diuna", new TimeOnly(18, 0)));
    hall1.Add(new Screening("Diuna", new TimeOnly(21, 0)));
    day.Add(hall1);
    var hall2 = new Hall("Sala 2");
    if (weekend)
    {
        hall2.Add(new Screening("Kraina Lodu", new TimeOnly(10, 0)));
    }
    hall2.Add(new Screening("Amator", new TimeOnly(17, 30)));
    day.Add(hall2);
    var hall3 = new Hall("Sala 3 VIP");
    if (weekend)
    {
        hall3.Add(new Screening("Amator", new TimeOnly(20, 0)));
    }
    day.Add(hall3);
    return day;
}
```

**Po (`ScheduleBuilder.cs`, nowy plik):**

```csharp
public sealed class ScheduleBuilder
{
    private readonly DaySchedule _day;
    private Hall? _current;

    public ScheduleBuilder(DateOnly date)
    {
        _day = new DaySchedule(date);
    }

    public ScheduleBuilder Hall(string name)
    {
        _current = new Hall(name);
        _day.Add(_current);
        return this;
    }

    public ScheduleBuilder Screening(string title, int hour, int minute)
    {
        if (_current == null)
        {
            throw new InvalidOperationException("screening without hall");
        }
        _current.Add(new Screening(title, new TimeOnly(hour, minute)));
        return this;
    }

    public DaySchedule Build()
    {
        return _day;
    }
}
```

**Po (`WeekendPlanner.cs`):**

```csharp
public DaySchedule Plan(DateOnly date)
{
    var dayOfWeek = date.DayOfWeek;
    var weekend = dayOfWeek == DayOfWeek.Saturday || dayOfWeek == DayOfWeek.Sunday;
    var builder = new ScheduleBuilder(date)
        .Hall("Sala 1")
        .Screening("Diuna", 18, 0)
        .Screening("Diuna", 21, 0)
        .Hall("Sala 2");
    if (weekend)
    {
        builder.Screening("Kraina Lodu", 10, 0);
    }
    builder.Screening("Amator", 17, 30)
        .Hall("Sala 3 VIP");
    if (weekend)
    {
        builder.Screening("Amator", 20, 0);
    }
    return builder.Build();
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s06` - zielone (sobota i piątek z pustą salą VIP).
**Co powiedzieć:** klient mówi "co" zbudować. Seans przed salą to teraz jawny błąd (`screening without hall`).
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s06 0 1`

### Krok 2: niemutowalne drzewo, builder jednorazowy

**Zmiany:**

1. Zamień węzły `DaySchedule` i `Hall` na rekordy z kopią listy w inicjatorze właściwości (`Screenings.ToList().AsReadOnly()`); metody `Add` i `Size` znikają, a `Render` czyta `Halls`/`Screenings`. `Screening` też staje się rekordem.
2. Builder zbiera dane w `OrderedDictionary<string, List<Screening>>` z polem `_current` wskazującym listę bieżącej sali; rekordy drzewa powstają dopiero w `Build()`.
3. Dodaj niezmienniki: duplikat nazwy sali rzuca `InvalidOperationException("duplicate hall: ...")`, a pole `_built` i metoda `RequireNotBuilt()` sprawiają, że każde wywołanie po `Build()` (w tym drugie `Build()`) rzuca `InvalidOperationException("builder already used")`.

**Przed:** mutowalne klasy węzłów z `Add` (jak w Start) oraz builder z kroku 1.

**Po (`DaySchedule.cs`, cały plik):**

```csharp
using System.Globalization;
using System.Text;

public sealed record DaySchedule(DateOnly Date, IReadOnlyList<Hall> Halls)
{
    public IReadOnlyList<Hall> Halls { get; } = Halls.ToList().AsReadOnly();

    public string Render()
    {
        var text = new StringBuilder()
            .Append(Date.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture)).Append(' ').Append(Date.DayOfWeek).Append('\n');
        var count = 0;
        foreach (var hall in Halls)
        {
            text.Append(hall.Render());
            count += hall.Screenings.Count;
        }
        return text.Append("Seansow: ").Append(count).Append('\n').ToString();
    }
}
```

**Po (`Hall.cs`, cały plik):**

```csharp
using System.Text;

public sealed record Hall(string Name, IReadOnlyList<Screening> Screenings)
{
    public IReadOnlyList<Screening> Screenings { get; } = Screenings.ToList().AsReadOnly();

    public string Render()
    {
        var text = new StringBuilder(Name).Append('\n');
        if (Screenings.Count == 0)
        {
            text.Append("  (brak seansow)\n");
        }
        foreach (var screening in Screenings)
        {
            text.Append(screening.Render());
        }
        return text.ToString();
    }
}
```

**Po (`Screening.cs`, cały plik):**

```csharp
using System.Globalization;

public sealed record Screening(string Title, TimeOnly Start)
{
    public string Render()
    {
        return "  " + Start.ToString("HH:mm", CultureInfo.InvariantCulture) + " " + Title + "\n";
    }
}
```

**Po (`ScheduleBuilder.cs`, cały plik):**

```csharp
public sealed class ScheduleBuilder
{
    private readonly DateOnly _date;
    private readonly OrderedDictionary<string, List<Screening>> _halls = [];
    private List<Screening>? _current;
    private bool _built;

    public ScheduleBuilder(DateOnly date)
    {
        _date = date;
    }

    public ScheduleBuilder Hall(string name)
    {
        RequireNotBuilt();
        if (_halls.ContainsKey(name))
        {
            throw new InvalidOperationException("duplicate hall: " + name);
        }
        _current = [];
        _halls.Add(name, _current);
        return this;
    }

    public ScheduleBuilder Screening(string title, int hour, int minute)
    {
        RequireNotBuilt();
        if (_current == null)
        {
            throw new InvalidOperationException("screening without hall");
        }
        _current.Add(new Screening(title, new TimeOnly(hour, minute)));
        return this;
    }

    public DaySchedule Build()
    {
        RequireNotBuilt();
        _built = true;
        var result = new List<Hall>();
        foreach (var (name, screenings) in _halls)
        {
            result.Add(new Hall(name, screenings));
        }
        return new DaySchedule(_date, result);
    }

    private void RequireNotBuilt()
    {
        if (_built)
        {
            throw new InvalidOperationException("builder already used");
        }
    }
}
```

**Uruchom:** test zielony; `S06SolutionTest` sprawdza jednorazowość i niemutowalność.
**Co powiedzieć:** gdy builder jest jedyną drogą budowy, drzewo może stać się niemutowalne. Unikalność nazw sal to **nowy niezmiennik** - Start pozwalał na duplikaty. Taką regułę zatwierdzamy świadomie, bo zmienia zachowanie dla błędnych danych.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s06 1 2`

### Krok 3: zagnieżdżony builder z lambdą

**Zmiany:**

1. Zamień `Hall(name)` na `Hall(string name, Action<HallBuilder> content)`: metoda tworzy `HallBuilder`, synchronicznie wywołuje lambdę i od razu dodaje gotową salę - pole "bieżąca sala" znika.
2. Dodaj zagnieżdżoną klasę `HallBuilder` z metodą `Screening(title, hour, minute)`; jej konstruktor jest `internal`.
3. Konstruktor `ScheduleBuilder` zmień na prywatny; wejściem jest statyczna metoda `ScheduleBuilder.Day(date)`.
4. Przepisz planera na zagnieżdżone lambdy (sale warunkowe dostają lambdę z blokiem `if`).

**Przed:**

```csharp
public ScheduleBuilder Hall(string name)
{
    RequireNotBuilt();
    if (_halls.ContainsKey(name))
    {
        throw new InvalidOperationException("duplicate hall: " + name);
    }
    _current = [];
    _halls.Add(name, _current);
    return this;
}
```

**Po (`ScheduleBuilder.cs`, cały plik):**

```csharp
public sealed class ScheduleBuilder
{
    private readonly DateOnly _date;
    private readonly List<Hall> _halls = [];
    private bool _built;

    private ScheduleBuilder(DateOnly date)
    {
        _date = date;
    }

    public static ScheduleBuilder Day(DateOnly date)
    {
        return new ScheduleBuilder(date);
    }

    public ScheduleBuilder Hall(string name, Action<HallBuilder> content)
    {
        RequireNotBuilt();
        if (_halls.Any(hall => hall.Name == name))
        {
            throw new InvalidOperationException("duplicate hall: " + name);
        }
        var hall = new HallBuilder();
        content(hall);
        _halls.Add(new Hall(name, hall.Screenings));
        return this;
    }

    public DaySchedule Build()
    {
        RequireNotBuilt();
        _built = true;
        return new DaySchedule(_date, _halls);
    }

    private void RequireNotBuilt()
    {
        if (_built)
        {
            throw new InvalidOperationException("builder already used");
        }
    }

    public sealed class HallBuilder
    {
        private readonly List<Screening> _screenings = [];

        internal HallBuilder()
        {
        }

        internal IReadOnlyList<Screening> Screenings => _screenings;

        public HallBuilder Screening(string title, int hour, int minute)
        {
            _screenings.Add(new Screening(title, new TimeOnly(hour, minute)));
            return this;
        }
    }
}
```

**Po (`WeekendPlanner.cs`):**

```csharp
public DaySchedule Plan(DateOnly date)
{
    var dayOfWeek = date.DayOfWeek;
    var weekend = dayOfWeek == DayOfWeek.Saturday || dayOfWeek == DayOfWeek.Sunday;
    return ScheduleBuilder.Day(date)
        .Hall("Sala 1", hall => hall
            .Screening("Diuna", 18, 0)
            .Screening("Diuna", 21, 0))
        .Hall("Sala 2", hall =>
        {
            if (weekend)
            {
                hall.Screening("Kraina Lodu", 10, 0);
            }
            hall.Screening("Amator", 17, 30);
        })
        .Hall("Sala 3 VIP", hall =>
        {
            if (weekend)
            {
                hall.Screening("Amator", 20, 0);
            }
        })
        .Build();
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** wcięcia kodu odpowiadają poziomom drzewa, a ukryty stan "bieżąca sala" zniknął. Kontrakt lambdy: synchroniczna, wywołana dokładnie raz.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s06 2 3`

### Rozwiązanie i uzasadnienie

Builder jest uzasadniony, bo budowa drzewa jest wieloetapowa i ma niezmienniki (kolejność sal, pusta sala dozwolona, unikalne nazwy). Wynik jest niemutowalny.

### Pułapki

- Builder wielokrotnego użytku, którego `Build()` zwraca wewnętrzną listę - kolejne wywołania zmieniają już zwrócone drzewo.
- Lambda zapamiętana i wywołana później (odroczenie) - zmienia kolejność i wynik.
- Współdzielone poddrzewo (DAG) - liczy się tyle razy, ile ścieżek do niego prowadzi.

### Pytanie do sali

Czy pusta sala w repertuarze to poprawny stan, czy błąd? Kto powinien o tym zdecydować - builder czy model?

## Scena s07. Move Embellishment to Decorator - dodatki do biletu

**Temat ze slajdów:** 6.6. Dekorator dla dodatków (Move Embellishment to Decorator)
**Namespace:** `Training.Workshop.M6.S07Decorator` · **Test:** `scripts/warsztat.sh --lang cs test m6/s07` (`S07EquivalenceTest`, `S07SolutionTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `Ticket` ma flagi `_vip`, `_glasses`, `_insurance` i te same `if` w `Price()` i `Description()`. Wydzielamy interfejs `IPricedTicket` i przenosimy każdy dodatek do dekoratora, zaczynając od ubezpieczenia, a łańcuch składamy w `TicketAssembler`.

**Zasada:** Move Embellishment to Decorator przenosi opcjonalny dodatek wokół rdzenia do obiektu, który ma ten sam kontrakt i deleguje do środka. Kolejność owijania jest zachowaniem, więc składa się ją w jednym miejscu. Dekorator nie jest przezroczysty dla `is`, `GetType()`, tożsamości i `Equals`.

**Efekt:** Rdzeń biletu nie ma flag, a nowy dodatek to nowa klasa i linia w assemblerze. Kosztem jest utrata pytania o typ: kto chce wiedzieć, czy bilet jest VIP, potrzebuje osobnego API zamiast `is VipSeat`.

**Różnica względem Javy:** merytorycznie brak. Interfejs to `IPricedTicket`, dekoratory i rdzeń z kroku 3 to `sealed record`, `instanceof` to `is` (nazwa testu `InstanceofSeesOnlyTheOutermostDecorator` zachowana z Javy).

### Co widzimy

`Ticket` ma flagi `_vip`, `_glasses`, `_insurance` i te same `if` w `Price()` i `Description()`. Większość biletów nie ma żadnego dodatku, a każdy nowy dodatek to kolejne pole. Opis ma ustaloną kolejność: VIP, okulary, ubezpieczenie.

```csharp
return _title + " " + _format
    + (_vip ? " +VIP" : "")
    + (_glasses ? " +okulary 3D" : "")
    + (_insurance ? " +ubezpieczenie" : "");
```

### Krok 1: Extract Interface

**Zmiany:**

1. Utwórz nowy plik `IPricedTicket.cs` i wydziel z `Ticket` interfejs `IPricedTicket` z metodami `Money Price()` i `string Description()` (wyodrębnienie interfejsu). `Ticket` implementuje interfejs, flagi na razie zostają.
2. Zmień typ zwracany `TicketAssembler.Assemble` z `Ticket` na `IPricedTicket`.

**Przed (`TicketAssembler.cs`):**

```csharp
public Ticket Assemble(TicketOrder order)
{
    return new Ticket(order);
}
```

**Po (`IPricedTicket.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public interface IPricedTicket
{
    Money Price();

    string Description();
}
```

**Po (`Ticket.cs`):** tylko nagłówek klasy:

```csharp
public sealed class Ticket : IPricedTicket
```

**Po (`TicketAssembler.cs`):**

```csharp
public IPricedTicket Assemble(TicketOrder order)
{
    return new Ticket(order);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s07` - zielone.
**Co powiedzieć:** wąski kontrakt, który spełnią i rdzeń, i dekoratory. Składanie w jednym miejscu (assembler).
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s07 0 1`

### Krok 2: pierwszy dodatek jako dekorator

**Zmiany:**

1. Utwórz nowy plik `Insurance.cs`: `sealed record Insurance(IPricedTicket Inner) : IPricedTicket`; `Price()` zwraca `Inner.Price().Plus(Money.Of("4.00"))`, a `Description()` dokleja `" +ubezpieczenie"` do `Inner.Description()`.
2. Usuń z `Ticket` pole `_insurance`, jego przypisanie w konstruktorze i obie gałęzie `if (_insurance)` / człon opisu.
3. W `TicketAssembler.Assemble` owiń rdzeń dekoratorem, gdy `order.Insurance`.

**Przed (`Ticket.cs`):**

```csharp
private readonly bool _insurance;
...
_insurance = order.Insurance;      // w konstruktorze
...
if (_insurance)
{
    price = price.Plus(Money.Of("4.00"));
}
...
return _title + " " + _format
    + (_vip ? " +VIP" : "")
    + (_glasses ? " +okulary 3D" : "")
    + (_insurance ? " +ubezpieczenie" : "");
```

**Po (`Insurance.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed record Insurance(IPricedTicket Inner) : IPricedTicket
{
    public Money Price()
    {
        return Inner.Price().Plus(Money.Of("4.00"));
    }

    public string Description()
    {
        return Inner.Description() + " +ubezpieczenie";
    }
}
```

**Po (`Ticket.cs`):** bez pola `_insurance` i jego przypisania w konstruktorze; metody wyglądają teraz tak:

```csharp
public Money Price()
{
    var price = _base;
    if (_vip)
    {
        price = price.Plus(Money.Of("10.00"));
    }
    if (_glasses)
    {
        price = price.Plus(Money.Of("3.00"));
    }
    return price;
}

public string Description()
{
    return _title + " " + _format
        + (_vip ? " +VIP" : "")
        + (_glasses ? " +okulary 3D" : "");
}
```

**Po (`TicketAssembler.cs`):**

```csharp
public IPricedTicket Assemble(TicketOrder order)
{
    IPricedTicket ticket = new Ticket(order);
    if (order.Insurance)
    {
        ticket = new Insurance(ticket);
    }
    return ticket;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** zaczynamy od ubezpieczenia, bo w opisie jest **ostatnie** - dekorator dopisuje się na końcu. Gdybyśmy zaczęli od VIP, opis zmieniłby kolejność i test "wszystkie dodatki" by to złapał. Kolejność dekoratorów jest kontraktem.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s07 1 2`

### Krok 3: pozostałe dodatki, czysty rdzeń

**Zmiany:**

1. Utwórz nowe pliki `VipSeat.cs` i `Glasses3D.cs`: dekoratory na wzór `Insurance` - VIP dodaje 10.00 i `" +VIP"`, okulary 3.00 i `" +okulary 3D"`.
2. Rdzeń zamień na `sealed record Ticket(string Title, string Format, Money Base) : IPricedTicket`: `Price()` zwraca `Base`, `Description()` to `Title + " " + Format`. Flagi `_vip` i `_glasses` znikają.
3. W `TicketAssembler.Assemble` złóż łańcuch w kolejności: rdzeń, VIP, okulary, ubezpieczenie. Decyzja "czy okulary potrzebne" (`order.Format == "3D" && !order.OwnGlasses`) zostaje w assemblerze.

**Przed:**

```csharp
public sealed class Ticket : IPricedTicket
{
    private readonly string _title;
    private readonly string _format;
    private readonly Money _base;
    private readonly bool _vip;
    private readonly bool _glasses;
    ...
    public string Description()
    {
        return _title + " " + _format
            + (_vip ? " +VIP" : "")
            + (_glasses ? " +okulary 3D" : "");
    }
}
```

**Po (`VipSeat.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed record VipSeat(IPricedTicket Inner) : IPricedTicket
{
    public Money Price()
    {
        return Inner.Price().Plus(Money.Of("10.00"));
    }

    public string Description()
    {
        return Inner.Description() + " +VIP";
    }
}
```

**Po (`Glasses3D.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed record Glasses3D(IPricedTicket Inner) : IPricedTicket
{
    public Money Price()
    {
        return Inner.Price().Plus(Money.Of("3.00"));
    }

    public string Description()
    {
        return Inner.Description() + " +okulary 3D";
    }
}
```

**Po (`Ticket.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public sealed record Ticket(string Title, string Format, Money Base) : IPricedTicket
{
    public Money Price()
    {
        return Base;
    }

    public string Description()
    {
        return Title + " " + Format;
    }
}
```

**Po (`TicketAssembler.cs`):**

```csharp
public IPricedTicket Assemble(TicketOrder order)
{
    IPricedTicket ticket = new Ticket(order.Title, order.Format, order.Base);
    if (order.Vip)
    {
        ticket = new VipSeat(ticket);
    }
    if (order.Format == "3D" && !order.OwnGlasses)
    {
        ticket = new Glasses3D(ticket);
    }
    if (order.Insurance)
    {
        ticket = new Insurance(ticket);
    }
    return ticket;
}
```

**Uruchom:** test zielony; `S07SolutionTest` dokumentuje granice przezroczystości.
**Co powiedzieć:** `ticket is VipSeat` zwraca `false`, gdy VIP jest owinięty ubezpieczeniem. `Equals` rdzenia i udekorowanego biletu też się różni (rekordy porównują typ i pola). Kto pyta o typ albo tożsamość, potrzebuje innego API (np. `Features`).
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s07 2 3`

### Rozwiązanie i uzasadnienie

Rdzeń bez flag, trzy dekoratory z tym samym kontraktem, łańcuch składany w jednej fabryce w ustalonej kolejności.

### Pułapki

- Ślepe delegowanie `Equals` do `Inner` - łamie symetrię (`core.Equals(vip)` różne od `vip.Equals(core)`).
- Kod sprawdzający `GetType()`, `is`, robiący `lock` na obiekcie albo serializujący go - dekorator nie jest przezroczysty.
- Dekorator z efektem ubocznym (audyt), którego błąd zasłania błąd rdzenia.

### Pytanie do sali

Kasa chce wydrukować "Miejsce VIP" na bilecie. Jak to zrobić, nie używając `is VipSeat`?

## Scena s08. Replace State-Altering Conditionals with State - status rezerwacji

**Temat ze slajdów:** 6.7. Stan: wynik
**Namespace:** `Training.Workshop.M6.S08State` · **Test:** `scripts/warsztat.sh --lang cs test m6/s08` (`S08EquivalenceTest`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** `Reservation` w każdej operacji sprawdza i zmienia pole `_status`, więc reguły przejść są rozsiane po metodach. Zaczynamy od tabeli przejść w teście, zastępujemy pole obiektem stanu i przenosimy `Pay`, `Use`, `Expire`, `Cancel` do stanów po jednej akcji.

**Zasada:** State pasuje, gdy zachowanie operacji zależy od bieżącego stanu obiektu i zmienia się razem z przejściami. Kontekst deleguje do obiektu stanu, a niedozwolone przejście domyślnie rzuca wyjątek - pusta metoda po cichu zmieniłaby zachowanie. Od Strategy różni się tym, że stan zmienia się w czasie życia obiektu, zwykle na skutek jego własnych operacji.

**Efekt:** Tabelę przejść da się przeczytać z kodu stanów, a `Reservation` tylko deleguje i przechowuje dane. Kolejność "obciążenie - zmiana stanu - efekt" zostaje jak w Start, więc awaria bramki nadal zostawia rezerwację w stanie New.

**Różnica względem Javy:** Java używa prywatnego `sealed interface ReservationState` i stanów jako enumów (`NewState.INSTANCE`, `ClosedState.USED/EXPIRED/CANCELLED`). C# nie ma `sealed interface`, a enum nie ma metod, więc stan to prywatny interfejs zagnieżdżony `IReservationState`, a stany to prywatne klasy `sealed` z instancjami `static readonly` (`NewState.Instance`, `PaidState.Instance`, jedna klasa `ClosedState(Status)` z trzema instancjami `Used`, `Expired`, `Cancelled`). Domyślne metody Javy to domyślne implementacje metod interfejsu (C# 8+) - są widoczne tylko przez typ interfejsu, dlatego pole `_state` ma typ `IReservationState`. Statusy są w PascalCase, więc komunikaty brzmią np. `cannot pay in New`.

### Co widzimy

`Reservation` ma pole `_status` i w każdej operacji (`Pay`, `Use`, `Expire`, `Cancel`) warunki sprawdzające i zmieniające status. Reguły przejść New -> Paid -> Used, New -> Expired, New/Paid -> Cancelled są rozsiane po metodach. `Pay` najpierw obciąża bramkę, potem zmienia stan: gdy bramka rzuci wyjątek, rezerwacja zostaje New.

```csharp
public void Cancel()
{
    if (_status == Status.New)
    {
        _status = Status.Cancelled;
        _effects.Add("seats released");
    }
    else if (_status == Status.Paid)
    {
        _status = Status.Cancelled;
        _effects.Add("refund");
        _effects.Add("seats released");
    }
    else
    {
        throw new InvalidOperationException("cannot cancel in " + _status);
    }
}
```

**Najpierw tabela przejść.** `S08EquivalenceTest` zawiera tabelę 5 stanów x 4 akcje (20 wierszy) plus przypadek awarii bramki. Każdy wiersz sprawdza status końcowy, efekty w kolejności i komunikat wyjątku. Pokaż ją na rzutniku przed pierwszym ruchem.

### Krok 1: obiekt stanu zamiast pola status

**Zmiany:**

1. Wewnątrz `Reservation` utwórz prywatny interfejs zagnieżdżony `IReservationState` z właściwością `Status` oraz stany jako prywatne klasy `sealed` z instancjami `static readonly`: `NewState.Instance`, `PaidState.Instance` i jedna klasa `ClosedState(Status)` z instancjami `Used`, `Expired`, `Cancelled`.
2. Pole `private Status _status` zastąp polem `private IReservationState _state = NewState.Instance`; warunki w metodach porównują teraz `_state.Status`, a właściwość `Status` zwraca `_state.Status`.
3. Wydziel prywatne metody pomocnicze (wyodrębnienie metody): `Charge()` (obciążenie bramki), `MoveTo(next)` (przypisanie `_state`) i `Record(effect)` (dopisanie efektu); metody publiczne wołają je zamiast przypisań.

**Przed:**

```csharp
private Status _status = Status.New;
...
public void Pay()
{
    if (_status != Status.New)
    {
        throw new InvalidOperationException("cannot pay in " + _status);
    }
    _payments.Charge(_id);
    _status = Status.Paid;
    _effects.Add("charged");
}
```

**Po (`Reservation.cs`, cały plik; `Use`, `Expire` i `Cancel` zmieniają się tak samo jak `Pay`):**

```csharp
public sealed class Reservation : IReservationActions
{
    private readonly string _id;
    private readonly IPayments _payments;
    private readonly List<string> _effects = [];
    private IReservationState _state = NewState.Instance;

    public Reservation(string id, IPayments payments)
    {
        _id = id;
        _payments = payments;
    }

    public void Pay()
    {
        if (_state.Status != Status.New)
        {
            throw new InvalidOperationException("cannot pay in " + _state.Status);
        }
        Charge();
        MoveTo(PaidState.Instance);
        Record("charged");
    }

    public void Use()
    {
        if (_state.Status != Status.Paid)
        {
            throw new InvalidOperationException("cannot use in " + _state.Status);
        }
        MoveTo(ClosedState.Used);
        Record("gate opened");
    }

    public void Expire()
    {
        if (_state.Status != Status.New)
        {
            throw new InvalidOperationException("cannot expire in " + _state.Status);
        }
        MoveTo(ClosedState.Expired);
        Record("seats released");
    }

    public void Cancel()
    {
        if (_state.Status == Status.New)
        {
            MoveTo(ClosedState.Cancelled);
            Record("seats released");
        }
        else if (_state.Status == Status.Paid)
        {
            MoveTo(ClosedState.Cancelled);
            Record("refund");
            Record("seats released");
        }
        else
        {
            throw new InvalidOperationException("cannot cancel in " + _state.Status);
        }
    }

    public Status Status => _state.Status;

    public IReadOnlyList<string> Effects => _effects.ToList();

    private void Charge()
    {
        _payments.Charge(_id);
    }

    private void MoveTo(IReservationState next)
    {
        _state = next;
    }

    private void Record(string effect)
    {
        _effects.Add(effect);
    }

    private interface IReservationState
    {
        Status Status { get; }
    }

    private sealed class NewState : IReservationState
    {
        public static readonly NewState Instance = new();

        public Status Status => Status.New;
    }

    private sealed class PaidState : IReservationState
    {
        public static readonly PaidState Instance = new();

        public Status Status => Status.Paid;
    }

    /// <summary>Stany końcowe - żadne przejście nie jest dozwolone.</summary>
    private sealed class ClosedState(Status status) : IReservationState
    {
        public static readonly ClosedState Used = new(Status.Used);
        public static readonly ClosedState Expired = new(Status.Expired);
        public static readonly ClosedState Cancelled = new(Status.Cancelled);

        public Status Status => status;
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s08` - 84 testy zielone.
**Co powiedzieć:** stany końcowe to jedna klasa `ClosedState` z trzema instancjami - wszystkie zachowują się tak samo (każde przejście jest błędem).
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s08 0 1`

### Krok 2: Pay i Use do stanów

**Zmiany:**

1. W interfejsie stanu dodaj metody z domyślnymi implementacjami: `void Pay(Reservation reservation) => throw Invalid("pay");` i analogicznie `Use`, oraz prywatną metodę interfejsu `Invalid(action)` budującą `InvalidOperationException("cannot " + action + " in " + Status)`.
2. W `NewState` zaimplementuj `Pay` (ciało gałęzi: `reservation.Charge()`, `reservation.MoveTo(PaidState.Instance)`, `reservation.Record("charged")`), a w `PaidState` - `Use` (przejście do `ClosedState.Used` i efekt "gate opened").
3. W kontekście metody `Pay` i `Use` zamień na delegacje `_state.Pay(this)` i `_state.Use(this)`; ich warunki znikają.

**Przed (`Reservation.cs`):**

```csharp
public void Pay()
{
    if (_state.Status != Status.New)
    {
        throw new InvalidOperationException("cannot pay in " + _state.Status);
    }
    Charge();
    MoveTo(PaidState.Instance);
    Record("charged");
}

public void Use()
{
    if (_state.Status != Status.Paid)
    {
        throw new InvalidOperationException("cannot use in " + _state.Status);
    }
    MoveTo(ClosedState.Used);
    Record("gate opened");
}
```

**Po (`Reservation.cs`, zmienione fragmenty):**

```csharp
public void Pay()
{
    _state.Pay(this);
}

public void Use()
{
    _state.Use(this);
}

private interface IReservationState
{
    Status Status { get; }

    void Pay(Reservation reservation) => throw Invalid("pay");

    void Use(Reservation reservation) => throw Invalid("use");

    private InvalidOperationException Invalid(string action) =>
        new("cannot " + action + " in " + Status);
}

private sealed class NewState : IReservationState
{
    public static readonly NewState Instance = new();

    public Status Status => Status.New;

    public void Pay(Reservation reservation)
    {
        reservation.Charge();
        reservation.MoveTo(PaidState.Instance);
        reservation.Record("charged");
    }
}

private sealed class PaidState : IReservationState
{
    public static readonly PaidState Instance = new();

    public Status Status => Status.Paid;

    public void Use(Reservation reservation)
    {
        reservation.MoveTo(ClosedState.Used);
        reservation.Record("gate opened");
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** domyślna metoda **rzuca wyjątek**, nie jest pusta - pusta metoda po cichu zmieniłaby zachowanie niedozwolonych przejść. Kolejność "obciążenie - zmiana stanu - efekt" zostaje dokładnie jak w Start; test awarii bramki to pilnuje. Stany są zagnieżdżone w `Reservation`, więc widzą jej prywatne `Charge`, `MoveTo`, `Record` - interfejs publiczny kontekstu się nie zmienia.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s08 1 2`

### Krok 3: Expire i Cancel do stanów

**Zmiany:**

1. Powtórz ruch z kroku 2 dla `Expire` i `Cancel`: dodaj w interfejsie domyślne implementacje rzucające `Invalid("expire")` i `Invalid("cancel")`.
2. Warunek `if/else if` z `Cancel` rozłóż na dwa stany: `NewState.Cancel` (zwolnienie miejsc) i `PaidState.Cancel` (zwrot i zwolnienie miejsc). `Expire` trafia do `NewState`.
3. W kontekście `Expire` i `Cancel` zamień na delegacje `_state.Expire(this)` i `_state.Cancel(this)`.

**Przed (`Reservation.cs`):**

```csharp
public void Expire()
{
    if (_state.Status != Status.New)
    {
        throw new InvalidOperationException("cannot expire in " + _state.Status);
    }
    MoveTo(ClosedState.Expired);
    Record("seats released");
}

public void Cancel()
{
    if (_state.Status == Status.New)
    {
        MoveTo(ClosedState.Cancelled);
        Record("seats released");
    }
    else if (_state.Status == Status.Paid)
    {
        MoveTo(ClosedState.Cancelled);
        Record("refund");
        Record("seats released");
    }
    else
    {
        throw new InvalidOperationException("cannot cancel in " + _state.Status);
    }
}
```

**Po (`Reservation.cs`, zmienione fragmenty):**

```csharp
public void Expire()
{
    _state.Expire(this);
}

public void Cancel()
{
    _state.Cancel(this);
}
```

w interfejsie `IReservationState` (obok `Pay` i `Use`):

```csharp
void Expire(Reservation reservation) => throw Invalid("expire");

void Cancel(Reservation reservation) => throw Invalid("cancel");
```

w `NewState`:

```csharp
public void Expire(Reservation reservation)
{
    reservation.MoveTo(ClosedState.Expired);
    reservation.Record("seats released");
}

public void Cancel(Reservation reservation)
{
    reservation.MoveTo(ClosedState.Cancelled);
    reservation.Record("seats released");
}
```

w `PaidState`:

```csharp
public void Cancel(Reservation reservation)
{
    reservation.MoveTo(ClosedState.Cancelled);
    reservation.Record("refund");
    reservation.Record("seats released");
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** tabelę przejść da się teraz przeczytać z kodu stanów. Stany są bezstanowymi instancjami współdzielonymi, dane zostają w `Reservation`.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s08 2 3`

### Rozwiązanie i uzasadnienie

Kontekst tylko deleguje. Każdy stan implementuje wyłącznie dozwolone przejścia, reszta rzuca wyjątek z tym samym komunikatem co Start, a stan po błędzie się nie zmienia.

### Pułapki

- Zmiana stanu przed efektem zewnętrznym (albo odwrotnie) "przy okazji" - to inna semantyka przy awarii.
- `volatile` na polu stanu nie daje atomowości przejścia przy współbieżnych `Pay` i `Cancel`.
- Przy dwóch stanach i jednej akcji `switch` bywa czytelniejszy niż hierarchia.
- Kilka niezależnych osi stanu (płatność, obecność) w jednej hierarchii - eksplozja klas.

### Pytanie do sali

Czym różni się State od Strategy, skoro oba to "obiekt, któremu delegujemy"?

## Scena s09. Replace Hard-coded Notifications with Observer - po opłaceniu

**Temat ze slajdów:** 6.8. Obserwator (Replace Hard-coded Notifications with Observer)
**Namespace:** `Training.Workshop.M6.S09Observer` · **Test:** `scripts/warsztat.sh --lang cs test m6/s09` (`S09EquivalenceTest`, `S09SolutionTest`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** `PaymentService.Confirm` po zapisaniu opłaty na sztywno wysyła mail, SMS i nalicza punkty lojalnościowe. Wprowadzamy zdarzenie `ReservationPaid`, zamieniamy trzech odbiorców na implementacje `IPaymentListener`, a subskrypcje przenosimy do korzenia kompozycji `PaymentServices`.

**Zasada:** Observer odwraca zależność: publikujący zna tylko interfejs odbiorcy, a odbiorcy są do niego rejestrowani z zewnątrz. Kontrakt musi być jawny - synchroniczność, kolejność, polityka błędów (tu fail-fast) i wyrejestrowanie. Dodanie nowych odbiorców to rozszerzenie zachowania, a nie część refaktoryzacji.

**Efekt:** Serwis nie zna `IMailer`, `ISmsGateway` ani `ILoyaltyProgram`, a odbiorcy są wołani w kolejności subskrypcji jak w Start. Zostaje ta sama semantyka błędów: awaria SMS przerywa naliczanie punktów, a jej zmiana byłaby osobną decyzją.

**Różnica względem Javy:** w kroku 3 `Subscription extends AutoCloseable` to `ISubscription : IDisposable` (idempotentne `Dispose()` przez `Interlocked.CompareExchange`), a `CopyOnWriteArrayList` to pole `ImmutableList<Registration>` aktualizowane `ImmutableInterlocked.Update` - iteracja idzie po migawce, jak w Javie. Porty mają prefiks `I` (`IMailer`, `ISmsGateway`, `ILoyaltyProgram`). W testach lambdy Javy zastąpiły małe klasy: jedna klasa `Ports` implementuje trzy porty, a odbiorcy w `S09SolutionTest` to klasa `Listener(Action<ReservationPaid>)`. Parametr `event` nazywa się `paidEvent` (`event` to słowo kluczowe C#).

### Co widzimy

Serwis powstaje w korzeniu kompozycji `PaymentServices.Standard(mailer, sms, loyalty)`. `PaymentService.Confirm` zapisuje opłatę, a potem na sztywno wysyła mail, SMS i nalicza punkty lojalnościowe (1 pkt za pełne 10.00). Semantyka do zachowania: **kolejność** mail - SMS - punkty i **fail-fast**: wyjątek w SMS przerywa, punkty nie są naliczone, ale opłata jest już zapisana.

```csharp
_paid.Add(payment.ReservationId);
_mailer.Send(payment.Email, "Potwierdzenie platnosci " + ...);
_sms.Send(payment.Phone, "Oplacono " + payment.ReservationId);
_loyalty.AddPoints(payment.Email, (int)payment.Amount.Amount / 10);
```

Test używa fake'ów zapisujących do wspólnego logu i sprawdza kolejność oraz awarie w mailu i SMS.

### Krok 1: zdarzenie i Extract Method

**Zmiany:**

1. Utwórz nowy plik `ReservationPaid.cs`: rekord zdarzenia z danymi `ReservationId`, `Email`, `Phone`, `Amount`.
2. Wydziel trzy powiadomienia z `Confirm` do prywatnej metody `NotifyPaid(ReservationPaid paidEvent)` (wyodrębnienie metody); `Confirm` tworzy zdarzenie i przekazuje je dalej.

**Przed:**

```csharp
_paid.Add(payment.ReservationId);
_mailer.Send(payment.Email,
    "Potwierdzenie platnosci " + payment.ReservationId + ": " + payment.Amount);
_sms.Send(payment.Phone, "Oplacono " + payment.ReservationId);
_loyalty.AddPoints(payment.Email, (int)payment.Amount.Amount / 10);
```

**Po (`ReservationPaid.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

/// <summary>Zdarzenie - fakt "rezerwacja opłacona" z danymi potrzebnymi odbiorcom.</summary>
public sealed record ReservationPaid(string ReservationId, string Email, string Phone, Money Amount);
```

**Po (`PaymentService.cs`):** w `Confirm` po `_paid.Add(...)` zostaje tylko publikacja, a trzy wywołania lądują w nowej metodzie:

```csharp
_paid.Add(payment.ReservationId);
NotifyPaid(new ReservationPaid(
    payment.ReservationId, payment.Email, payment.Phone, payment.Amount));
```

```csharp
private void NotifyPaid(ReservationPaid paidEvent)
{
    _mailer.Send(paidEvent.Email,
        "Potwierdzenie platnosci " + paidEvent.ReservationId + ": " + paidEvent.Amount);
    _sms.Send(paidEvent.Phone, "Oplacono " + paidEvent.ReservationId);
    _loyalty.AddPoints(paidEvent.Email, (int)paidEvent.Amount.Amount / 10);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s09` - zielone.
**Co powiedzieć:** zdarzenie to fakt z danymi potrzebnymi odbiorcom. Jeszcze nic nie jest dynamiczne.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s09 0 1`

### Krok 2: odbiorcy jako obserwatorzy

**Zmiany:**

1. Utwórz nowy plik `IPaymentListener.cs`: interfejs z metodą `OnPaid(ReservationPaid paidEvent)`.
2. Utwórz trzy rekordy-obserwatorów: `MailConfirmation(IMailer)`, `SmsConfirmation(ISmsGateway)`, `LoyaltyPoints(ILoyaltyProgram)` - każdy przejmuje jedną linię z `NotifyPaid`.
3. W serwisie zamień trzy pola portów na `IReadOnlyList<IPaymentListener> _listeners`; konstruktor (ta sama sygnatura) buduje listę wyrażeniem kolekcji w starej kolejności: mail, SMS, punkty.
4. `NotifyPaid` zamień na pętlę po `_listeners` - celowo **bez** `try/catch` (fail-fast jak w Start).

**Przed:**

```csharp
private void NotifyPaid(ReservationPaid paidEvent)
{
    _mailer.Send(paidEvent.Email,
        "Potwierdzenie platnosci " + paidEvent.ReservationId + ": " + paidEvent.Amount);
    _sms.Send(paidEvent.Phone, "Oplacono " + paidEvent.ReservationId);
    _loyalty.AddPoints(paidEvent.Email, (int)paidEvent.Amount.Amount / 10);
}
```

**Po (`IPaymentListener.cs`, nowy plik):**

```csharp
public interface IPaymentListener
{
    void OnPaid(ReservationPaid paidEvent);
}
```

**Po (`MailConfirmation.cs`, nowy plik):**

```csharp
public sealed record MailConfirmation(IMailer Mailer) : IPaymentListener
{
    public void OnPaid(ReservationPaid paidEvent)
    {
        Mailer.Send(paidEvent.Email,
            "Potwierdzenie platnosci " + paidEvent.ReservationId + ": " + paidEvent.Amount);
    }
}
```

**Po (`SmsConfirmation.cs`, nowy plik):**

```csharp
public sealed record SmsConfirmation(ISmsGateway Sms) : IPaymentListener
{
    public void OnPaid(ReservationPaid paidEvent)
    {
        Sms.Send(paidEvent.Phone, "Oplacono " + paidEvent.ReservationId);
    }
}
```

**Po (`LoyaltyPoints.cs`, nowy plik):**

```csharp
public sealed record LoyaltyPoints(ILoyaltyProgram Loyalty) : IPaymentListener
{
    public void OnPaid(ReservationPaid paidEvent)
    {
        Loyalty.AddPoints(paidEvent.Email, (int)paidEvent.Amount.Amount / 10);
    }
}
```

**Po (`PaymentService.cs`):** pola, konstruktor i `NotifyPaid` wyglądają teraz tak (`Confirm` bez zmian):

```csharp
private readonly IReadOnlyList<IPaymentListener> _listeners;
private readonly List<string> _paid = [];

public PaymentService(IMailer mailer, ISmsGateway sms, ILoyaltyProgram loyalty)
{
    _listeners =
    [
        new MailConfirmation(mailer), new SmsConfirmation(sms), new LoyaltyPoints(loyalty),
    ];
}

private void NotifyPaid(ReservationPaid paidEvent)
{
    foreach (var listener in _listeners)
    {
        listener.OnPaid(paidEvent);
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** konstruktor bez zmian, relacja wciąż "ci sami trzej odbiorcy" - to nadal czysta refaktoryzacja.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s09 1 2`

### Krok 3: Subscribe i korzeń kompozycji

**Zmiany:**

1. Utwórz nowy plik `ISubscription.cs`: interfejs `ISubscription : IDisposable`.
2. W serwisie dodaj metodę `Subscribe(IPaymentListener listener)` zwracającą `ISubscription` oraz pole `ImmutableList<Registration> _listeners` aktualizowane przez `ImmutableInterlocked.Update`. `Registration` to prywatna klasa (celowo nie rekord), a prywatna klasa `Unsubscribe` ma idempotentne `Dispose()` (`Interlocked.CompareExchange`).
3. Usuń konstruktor z portami - serwis ma teraz konstruktor bezargumentowy. `Confirm` iteruje po migawce `_listeners` i woła `registration.Listener.OnPaid(paidEvent)`.
4. Subskrypcje trzech odbiorców przenieś do istniejącego korzenia kompozycji `PaymentServices.Standard(...)`.

**Przed:**

```csharp
public PaymentService(IMailer mailer, ISmsGateway sms, ILoyaltyProgram loyalty)
{
    _listeners =
    [
        new MailConfirmation(mailer), new SmsConfirmation(sms), new LoyaltyPoints(loyalty),
    ];
}
```

**Po (`ISubscription.cs`, nowy plik):**

```csharp
/// <summary>Uchwyt subskrypcji - Dispose() wyrejestrowuje, idempotentnie.</summary>
public interface ISubscription : IDisposable
{
}
```

**Po (`PaymentService.cs`, cały plik):**

```csharp
using System.Collections.Immutable;

public sealed class PaymentService
{
    private readonly List<string> _paid = [];
    private ImmutableList<Registration> _listeners = [];

    public ISubscription Subscribe(IPaymentListener listener)
    {
        ArgumentNullException.ThrowIfNull(listener);
        var registration = new Registration(listener);
        ImmutableInterlocked.Update(ref _listeners, listeners => listeners.Add(registration));
        return new Unsubscribe(this, registration);
    }

    public void Confirm(Payment payment)
    {
        if (payment.Amount.Amount <= 0)
        {
            throw new ArgumentException("amount must be positive");
        }
        _paid.Add(payment.ReservationId);
        var paidEvent = new ReservationPaid(
            payment.ReservationId, payment.Email, payment.Phone, payment.Amount);
        foreach (var registration in _listeners)
        {
            registration.Listener.OnPaid(paidEvent);
        }
    }

    public IReadOnlyList<string> Paid => _paid.ToList();

    /// <summary>Osobny obiekt na każde Subscribe - ten sam odbiorca zapisany dwa razy to dwie rejestracje.</summary>
    private sealed class Registration(IPaymentListener listener)
    {
        public IPaymentListener Listener => listener;
    }

    private sealed class Unsubscribe(PaymentService service, Registration registration) : ISubscription
    {
        private int _active = 1;

        public void Dispose()
        {
            if (Interlocked.CompareExchange(ref _active, 0, 1) == 1)
            {
                ImmutableInterlocked.Update(ref service._listeners, listeners => listeners.Remove(registration));
            }
        }
    }
}
```

**Po (`PaymentServices.cs`):**

```csharp
public static PaymentService Standard(IMailer mailer, ISmsGateway sms, ILoyaltyProgram loyalty)
{
    var service = new PaymentService();
    service.Subscribe(new MailConfirmation(mailer));
    service.Subscribe(new SmsConfirmation(sms));
    service.Subscribe(new LoyaltyPoints(loyalty));
    return service;
}
```

**Uruchom:** test zielony; `S09SolutionTest` pokazuje podwójną subskrypcję, idempotentne wyrejestrowanie i nowego odbiorcę.
**Co powiedzieć:** `Registration` jest klasą, nie rekordem - rekord z tym samym odbiorcą byłby równy (`Equals`) i `Remove` usunąłby cudzą rejestrację. Dodanie czwartego odbiorcy (push) to już **rozszerzenie** zachowania, zatwierdzane osobno.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s09 2 3`

### Rozwiązanie i uzasadnienie

Serwis zna tylko `IPaymentListener`. Kontrakt jest jawny: synchronicznie, w kolejności subskrypcji, fail-fast, iteracja po migawce.

### Pułapki

- "Przy okazji" dodany `try/catch` wokół każdego odbiorcy - zmienia politykę błędów (punkty naliczone mimo awarii SMS).
- Asynchroniczne powiadamianie (`Task.Run`, kolejka) - inny wątek, inna transakcja, inna kolejność.
- Odbiorca usunięty w trakcie publikacji może być jeszcze wywołany w bieżącej (migawka).
- Subskrypcja bez `Dispose()` trzyma przy życiu graf obiektów (klasyczny wyciek przez zdarzenia w .NET).

### Pytanie do sali

Czy błąd wysyłki SMS powinien przerywać naliczanie punktów? Kto o tym decyduje i gdzie to zapisać?

## Scena s10. Replace Implicit Tree with Composite - zestawy baru

**Temat ze slajdów:** 6.9. Kompozyt zamiast ukrytego drzewa (Replace Implicit Tree with Composite)
**Namespace:** `Training.Workshop.M6.S10ImplicitTree` · **Test:** `scripts/warsztat.sh --lang cs test m6/s10` (`S10DifferentialTest`, `S10EquivalenceTest`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** Zestaw combo to zagnieżdżona lista, w której pierwszy element jest nazwą, a `BarMenu` powtarza testy `is` i rzutowania. Budujemy obok jawny Composite (`Product`, `Combo`) z mapperem ze starego formatu, a potem przenosimy na niego `Price` i `Render` po jednej operacji.

**Zasada:** Replace Implicit Tree with Composite zamienia drzewo ukryte w konwencji danych na jawne typy liścia i węzła. Mapper tłumaczy stary format i zgłasza błąd dla danych, których nie da się wiernie odwzorować. Stara i nowa reprezentacja żyją obok siebie, a test różnicowy potwierdza zgodność, ale nie zastępuje niezależnych oczekiwań.

**Efekt:** `BarMenu` nie ma testów `is` ani rzutowań, a komunikaty błędów zostają jak w Start. Format trwały (zagnieżdżone listy) się nie zmienia - jego zmiana to osobna decyzja z osobnym testem.

**Różnica względem Javy:** stary format `List<?>` to `IReadOnlyList<object>` (w testach tablice `object[]` i wyrażenia kolekcji), `instanceof` i `switch` po typie to `is` i switch expression. `MenuItem` to interfejs `IMenuItem` z właściwościami `Name` i `Price` - rekord `Product(string Name, Money Price)` spełnia go wprost, a `Combo.Price` to właściwość licząca sumę. Interfejs nie jest zamknięty (C# nie ma `sealed interface`). `S10DifferentialTest` używa `new Random(42)` z .NET, które daje inne drzewa niż `java.util.Random(42)` - test jest różnicowy (Start kontra nowy kod), więc to bez znaczenia.

### Co widzimy

Zestaw combo to zagnieżdżona lista: pierwszy element to nazwa, kolejne to `"nazwa=cena"` albo podlisty. `BarMenu.Price` i `BarMenu.Render` powtarzają `is` i rzutowania, a `Render` dla każdego węzła liczy cenę od nowa.

```csharp
["Zestaw Duo", "Popcorn L=18.00",
    new object[] { "Napoje", "Cola 0.5=9.00", "Cola 0.5=9.00" }, "Nachos=14.00"]
```

Testy: `S10EquivalenceTest` (niezależne oczekiwania policzone ręcznie, także błędy) i `S10DifferentialTest` (500 losowych drzew ze stałym ziarnem - stara reprezentacja kontra nowa).

### Krok 1: Composite i mapper obok starego kodu

**Zmiany:**

1. Utwórz nowe pliki Composite: `IMenuItem.cs` (interfejs z `Name`, `Price`, `Render(depth, text)`), `Product.cs` (`sealed record Product(string Name, Money Price)` - liść) i `Combo.cs` (`sealed record Combo(string Name, IReadOnlyList<IMenuItem> Items)` z kopią listy; `Price` sumuje elementy, `Render` wypisuje węzeł i dzieci).
2. Utwórz nowy plik `MenuMapper.cs`: statyczna metoda `FromNested(IReadOnlyList<object>)` tłumaczy rekurencyjnie stary format na drzewo i zachowuje komunikaty błędów Start ("combo needs a name", "product needs a price: ...", "unsupported element: ...").
3. `BarMenu` zostaje bez zmian - obie reprezentacje żyją obok siebie.

**Przed:** brak - nowe pliki `IMenuItem.cs`, `Product.cs`, `Combo.cs`, `MenuMapper.cs` (`BarMenu.cs` bez zmian).

**Po (`IMenuItem.cs`, nowy plik):**

```csharp
using System.Text;
using Training.Workshop.Shared;

public interface IMenuItem
{
    string Name { get; }

    Money Price { get; }

    void Render(int depth, StringBuilder text);
}
```

**Po (`Product.cs`, nowy plik):**

```csharp
using System.Text;
using Training.Workshop.Shared;

public sealed record Product(string Name, Money Price) : IMenuItem
{
    public void Render(int depth, StringBuilder text)
    {
        text.Append(new string(' ', 2 * depth)).Append(Name).Append(' ').Append(Price).Append('\n');
    }
}
```

**Po (`Combo.cs`, nowy plik):**

```csharp
using System.Text;
using Training.Workshop.Shared;

public sealed record Combo(string Name, IReadOnlyList<IMenuItem> Items) : IMenuItem
{
    public IReadOnlyList<IMenuItem> Items { get; } = Items.ToList().AsReadOnly();

    public Money Price
    {
        get
        {
            var total = Money.Zero;
            foreach (var item in Items)
            {
                total = total.Plus(item.Price);
            }
            return total;
        }
    }

    public void Render(int depth, StringBuilder text)
    {
        text.Append(new string(' ', 2 * depth)).Append(Name).Append(' ').Append(Price).Append('\n');
        foreach (var item in Items)
        {
            item.Render(depth + 1, text);
        }
    }
}
```

**Po (`MenuMapper.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public static class MenuMapper
{
    public static Combo FromNested(IReadOnlyList<object> combo)
    {
        if (combo.Count == 0 || combo[0] is not string name)
        {
            throw new ArgumentException("combo needs a name");
        }
        var items = new List<IMenuItem>();
        foreach (var element in combo.Skip(1))
        {
            items.Add(element switch
            {
                string product => Product(product),
                IReadOnlyList<object> nested => FromNested(nested),
                _ => throw new ArgumentException("unsupported element: " + element),
            });
        }
        return new Combo(name, items);
    }

    private static Product Product(string text)
    {
        if (!text.Contains('='))
        {
            throw new ArgumentException("product needs a price: " + text);
        }
        var separator = text.IndexOf('=');
        return new Product(text[..separator], Money.Of(text[(separator + 1)..]));
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s10` - zielone, w tym `CompositeFromMapperMatchesLegacyAlready`.
**Co powiedzieć:** obie reprezentacje żyją obok siebie. Mapper zachowuje komunikaty błędów starego kodu - to też obserwowalne zachowanie.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s10 0 1`

### Krok 2: Price na Composite

**Zmiany:**

1. Ciało `BarMenu.Price` zastąp jedną linią: `return MenuMapper.FromNested(combo).Price;`.
2. Usuń nieużywaną już metodę `RequireName` (bezpieczne usunięcie). Stary `Render` zostaje i dalej działa, bo woła nowe `Price`.

**Przed:**

```csharp
public Money Price(IReadOnlyList<object> combo)
{
    RequireName(combo);
    var total = Money.Zero;
    foreach (var element in combo.Skip(1))
    {
        if (element is string product)
        {
            total = total.Plus(ProductPrice(product));
        }
        else if (element is IReadOnlyList<object> nested)
        {
            total = total.Plus(Price(nested));
        }
        else
        {
            throw new ArgumentException("unsupported element: " + element);
        }
    }
    return total;
}
```

**Po:**

```csharp
public Money Price(IReadOnlyList<object> combo)
{
    return MenuMapper.FromNested(combo).Price;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** jedna operacja naraz; `Render` wciąż jest stary i działa, bo woła nowe `Price`.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s10 1 2`

### Krok 3: Render na Composite

**Zmiany:**

1. W publicznym `Render` zbuduj drzewo mapperem i deleguj: `MenuMapper.FromNested(combo).Render(0, text)`.
2. Usuń starą prywatną rekurencję `Render(combo, depth, text)` z testami `is` oraz nieużywane już `ProductPrice` i `Indent` (bezpieczne usunięcie).

**Przed (`BarMenu.cs`):**

```csharp
private void Render(IReadOnlyList<object> combo, int depth, StringBuilder text)
{
    text.Append(Indent(depth)).Append(combo[0])
        .Append(' ').Append(Price(combo)).Append('\n');
    foreach (var element in combo.Skip(1))
    {
        if (element is string product)
        {
            text.Append(Indent(depth + 1)).Append(product, 0, product.IndexOf('='))
                .Append(' ').Append(ProductPrice(product)).Append('\n');
        }
        else if (element is IReadOnlyList<object> nested)
        {
            Render(nested, depth + 1, text);
        }
        else
        {
            throw new ArgumentException("unsupported element: " + element);
        }
    }
}

private static Money ProductPrice(string product)
{
    if (!product.Contains('='))
    {
        throw new ArgumentException("product needs a price: " + product);
    }
    return Money.Of(product[(product.IndexOf('=') + 1)..]);
}

private static string Indent(int depth) => new(' ', 2 * depth);
```

**Po (`BarMenu.cs`):** po usunięciach w klasie zostają już tylko dwie metody:

```csharp
public Money Price(IReadOnlyList<object> combo)
{
    return MenuMapper.FromNested(combo).Price;
}

public string Render(IReadOnlyList<object> combo)
{
    var text = new StringBuilder();
    MenuMapper.FromNested(combo).Render(0, text);
    return text.ToString();
}
```

**Uruchom:** test zielony, test różnicowy `FinalBarMenuMatchesLegacy` zielony.
**Co powiedzieć:** format trwały (zagnieżdżone listy) zostaje. Jego zmiana na JSON czy tabelę w bazie to osobna decyzja z osobnym testem.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s10 2 3`

### Rozwiązanie i uzasadnienie

Jawne drzewo z typami zamiast konwencji "pierwszy element to nazwa". Test różnicowy daje szerokie pokrycie, a niezależne oczekiwania chronią przed sytuacją, w której oba warianty mylą się tak samo.

### Pułapki

- Test różnicowy jako jedyny test - jeśli stary kod ma błąd, nowy go wiernie powtórzy.
- Brak limitu głębokości dla danych niezaufanych - `StackOverflowException`, którego w .NET nie da się złapać (proces kończy działanie).
- Cykl w danych (lista zawierająca samą siebie) - nieskończona rekurencja w obu wersjach.

### Pytanie do sali

Co zrobić, gdy mapper natrafi na dane, których nie da się wiernie odwzorować w drzewie?

## Scena s11. Transparent vs Safe Composite - add() na liściu

**Temat ze slajdów:** 6.9. Kompozyt przezroczysty czy bezpieczny
**Namespace:** `Training.Workshop.M6.S11SafeComposite` · **Test:** `scripts/warsztat.sh --lang cs test m6/s11` (`S11EquivalenceTest`, `S11SolutionTest`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** W Transparent Composite `Add()` jest we wspólnym `MenuComponent`, więc wywołanie go na produkcie kompiluje się i wybucha dopiero w runtime. Przesuwamy `Add` i `Children` w dół do `Combo` (Safe Composite), a potem pokazujemy niemutowalne drzewo z rekordów bez `Add`.

**Zasada:** Transparent Composite trzyma zarządzanie dziećmi we wspólnym typie, więc liść musi rzucić wyjątek albo nic nie robić. Safe Composite trzyma je tylko w węźle, dzięki czemu błąd przenosi się do kompilacji, ale klient musi wiedzieć, czy ma w ręku węzeł. Gdy drzewo powstaje raz, dylemat znika, bo `Add` nie jest potrzebne nigdzie.

**Efekt:** Dodanie dziecka do produktu przestaje się kompilować, a `MenuComponent` nie ma już `Add` ani `Children`. Kosztem jest dokładniejsze typowanie zmiennych w katalogu - rzutowanie `(Combo)` w kliencie oznaczałoby powrót do problemu.

**Różnica względem Javy:** krok 2 w Javie to `sealed interface MenuComponent` + rekordy. W C# `MenuComponent` jest `abstract record` z konstruktorem `private protected` (podtypy tylko w tym projekcie), a `Product` i `Combo` to `sealed record`; nazwa typu zostaje `MenuComponent` jak w Start. `S11SolutionTest` sprawdza refleksją brak `Add(MenuComponent)` na `Product` i brak właściwości `Children` na `MenuComponent`. Test pułapki Start (`TransparentCompositeFailsAtRuntime`) po `jump` kończy się bez sprawdzeń (zamiast `assumeTrue`).

### Co widzimy

Transparent Composite: `Add()` i `Children` są we wspólnej klasie abstrakcyjnej `MenuComponent`, liść `Product` dziedziczy `Add()`, które rzuca `NotSupportedException`. Klient typuje wszystko jako `MenuComponent` i nic go nie chroni przed `nachos.Add(sauce)`.

```csharp
public virtual void Add(MenuComponent child)
{
    throw new NotSupportedException("cannot add to " + Name);
}
```

### Krok 1: Safe Composite - Push Members Down

**Zmiany:**

1. Przenieś `Add` i `Children` z `MenuComponent` w dół do `Combo` (przesunięcie składowych do podklasy): w bazie je usuń, w `Combo` zostają jako zwykłe składowe bez `override`.
2. Kompilacja wskaże konflikty w `ComboCatalog` - zmień typ zmiennych z `MenuComponent` na `Combo` (tu: `var`) wszędzie tam, gdzie dodajemy dzieci.
3. `Describe()` w bazie staje się `virtual` i zwraca sam `Name + " " + Price`; `Combo` nadpisuje go i rozszerza opis o dzieci.

**Przed (`MenuComponent.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public abstract class MenuComponent
{
    public abstract string Name { get; }

    public abstract Money Price { get; }

    public virtual void Add(MenuComponent child)
    {
        throw new NotSupportedException("cannot add to " + Name);
    }

    public virtual IReadOnlyList<MenuComponent> Children => [];

    public string Describe()
    {
        var text = Name + " " + Price;
        if (Children.Count == 0)
        {
            return text;
        }
        return text + " [" + string.Join(", ", Children.Select(child => child.Describe())) + "]";
    }
}
```

**Przed (`ComboCatalog.cs`):**

```csharp
MenuComponent combo = new Combo("Zestaw Rodzinny");
combo.Add(new Product("Popcorn XL", "24.00"));
```

**Po (`MenuComponent.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public abstract class MenuComponent
{
    public abstract string Name { get; }

    public abstract Money Price { get; }

    public virtual string Describe()
    {
        return Name + " " + Price;
    }
}
```

**Po (`Combo.cs`):** `Add` i `Children` tracą `override`, dochodzi nadpisanie `Describe` (reszta klasy bez zmian):

```csharp
public void Add(MenuComponent child)
{
    _children.Add(child);
}

public IReadOnlyList<MenuComponent> Children => _children.ToList().AsReadOnly();

public override string Describe()
{
    if (_children.Count == 0)
    {
        return base.Describe();
    }
    return base.Describe() + " [" + string.Join(", ", _children.Select(child => child.Describe())) + "]";
}
```

**Po (`ComboCatalog.cs`):** w `Family()` i `Duo()` zmienne `combo` i `drinks` mają typ `var` (czyli `Combo`):

```csharp
var combo = new Combo("Zestaw Rodzinny");
combo.Add(new Product("Popcorn XL", "24.00"));
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s11` - zielone; `S11SolutionTest` pokazuje, że `Product` nie ma już `Add`.
**Co powiedzieć:** błąd przeniósł się z runtime do kompilacji. Ceną jest to, że klient musi wiedzieć, czy ma w ręku węzeł.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s11 0 1`

### Krok 2: niemutowalny Composite w C# - abstrakcyjny rekord

**Zmiany:**

1. Zamień bazę na `abstract record MenuComponent` z konstruktorem `private protected` i abstrakcyjnymi `Name`, `Price`, `Describe()`.
2. Zamień `Product` i `Combo` na `sealed record`. `Combo` dostaje dzieci w konstruktorze (`Combo(string name, IEnumerable<MenuComponent> children)`, kopia `ToList().AsReadOnly()`) i statyczne wejście `Combo.Of(string name, params MenuComponent[] children)`; metoda `Add` znika.
3. Przepisz `ComboCatalog` deklaratywnie - zagnieżdżone wywołania `Combo.Of(...)` wprost w `Find` zamiast sekwencji `Add`; metody pomocnicze `Family()` i `Duo()` znikają.

**Przed (`ComboCatalog.cs`):**

```csharp
private static MenuComponent Duo()
{
    var combo = new Combo("Zestaw Duo");
    combo.Add(new Product("Popcorn L", "18.00"));
    combo.Add(new Product("Cola", "9.00"));
    combo.Add(new Product("Cola", "9.00"));
    return combo;
}
```

**Po (`MenuComponent.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public abstract record MenuComponent
{
    private protected MenuComponent()
    {
    }

    public abstract string Name { get; }

    public abstract Money Price { get; }

    public abstract string Describe();
}
```

**Po (`Product.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public sealed record Product(string Name, Money Price) : MenuComponent
{
    public override string Name { get; } = Name;

    public override Money Price { get; } = Price;

    public Product(string name, string price)
        : this(name, Money.Of(price))
    {
    }

    public override string Describe()
    {
        return Name + " " + Price;
    }
}
```

**Po (`Combo.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public sealed record Combo : MenuComponent
{
    public Combo(string name, IEnumerable<MenuComponent> children)
    {
        Name = name;
        Children = children.ToList().AsReadOnly();
    }

    public override string Name { get; }

    public IReadOnlyList<MenuComponent> Children { get; }

    public static Combo Of(string name, params MenuComponent[] children)
    {
        return new Combo(name, children);
    }

    public override Money Price
    {
        get
        {
            var total = Money.Zero;
            foreach (var child in Children)
            {
                total = total.Plus(child.Price);
            }
            return total;
        }
    }

    public override string Describe()
    {
        var text = Name + " " + Price;
        if (Children.Count == 0)
        {
            return text;
        }
        return text + " [" + string.Join(", ", Children.Select(child => child.Describe())) + "]";
    }
}
```

**Po (`ComboCatalog.cs`, cały plik):**

```csharp
public sealed class ComboCatalog
{
    public MenuComponent Find(string code) => code switch
    {
        "family" => Combo.Of("Zestaw Rodzinny",
            new Product("Popcorn XL", "24.00"),
            Combo.Of("Napoje",
                new Product("Cola", "9.00"),
                new Product("Cola", "9.00"),
                new Product("Woda", "7.00"))),
        "duo" => Combo.Of("Zestaw Duo",
            new Product("Popcorn L", "18.00"),
            new Product("Cola", "9.00"),
            new Product("Cola", "9.00")),
        "nachos" => new Product("Nachos", "14.00"),
        _ => throw new ArgumentException("unknown combo: " + code),
    };
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** gdy drzewo powstaje raz, `Add()` nie jest potrzebne nigdzie - dylemat Safe/Transparent znika. Lista dzieci to kopia `ToList().AsReadOnly()`, więc nawet rzutowanie na `ICollection<T>` nie pozwoli jej zmienić.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s11 1 2`

### Rozwiązanie i uzasadnienie

Safe Composite, gdy drzewo jest modyfikowane; niemutowalny Composite, gdy jest budowane raz (wtedy budowę przejmuje Builder albo fabryka - scena s06).

### Pułapki

- Transparent Composite z domyślnym pustym `Add()` (bez wyjątku) - dziecko po cichu ginie.
- Rzutowanie `(Combo)component` w kliencie zamiast poprawienia typów - Safe Composite w przebraniu Transparent.

### Pytanie do sali

Kiedy Transparent Composite jest lepszym wyborem mimo ryzyka błędu w runtime?

## Scena s12. Replace One/Many Distinctions with Composite - zwroty

**Temat ze slajdów:** 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite)
**Namespace:** `Training.Workshop.M6.S12OneMany` · **Test:** `scripts/warsztat.sh --lang cs test m6/s12` (`S12EquivalenceTest`, `S12SolutionTest`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `RefundService` ma osobne `Refund` i `RefundAll` z regułą zwrotu zapisaną dwa razy, a `CancellationDesk` sam wybiera między nimi. Najpierw usuwamy duplikację reguły, potem wprowadzamy wspólny kontrakt `IRefundable` z liściem i grupą, a stare metody usuwamy po etapie `[Obsolete]`.

**Zasada:** Replace One/Many Distinctions with Composite zastępuje dwie ścieżki API - dla jednego elementu i dla wielu - jednym kontraktem, w którym grupa też jest elementem. Nie wolno przy tym zmienić kolejności przetwarzania, wyniku dla pustej grupy ani liczby efektów naliczanych raz na wywołanie.

**Efekt:** Jest jedna metoda `Refund(IRefundable)`, reguła biletu żyje w liściu, suma w węźle, a klient nie ma już `if`. Potrącenie 3.00 zostaje w serwisie i nadal jest naliczane raz na zwrot, a nie raz na bilet.

**Różnica względem Javy:** `sealed interface Refundable` to zwykły interfejs `IRefundable` (bez zamknięcia hierarchii). `@Deprecated` to `[Obsolete]` - przy `TreatWarningsAsErrors` każde wywołanie przestarzałej metody (ostrzeżenie CS0618) zatrzymuje build, dlatego w kroku 2 klient przechodzi na nowy kontrakt od razu, a test delegacji (`DeprecatedWrappersInStep2DelegateToTheNewContract`) wyłącza CS0618 przez `#pragma`. `Duration.toHours() >= 24` to `TimeSpan.TotalHours >= 24`; w `RefundAll` w Start jest rzutowanie na `long`, żeby zachować "trochę inny" zapis reguły.

### Co widzimy

`RefundService` ma `Refund(ticket, now)` i `RefundAll(tickets, now)`, a klient `CancellationDesk` sam wybiera jedną z nich (`if (tickets.Count == 1)`). Reguła zwrotu (>= 24h 100%, < 24h 50%, po starcie 0) jest napisana dwa razy, trochę inaczej. Potrącenie 3.00 jest naliczane raz na zwrot i nie schodzi poniżej 0.

```csharp
foreach (var ticket in tickets)
{
    if (now < ticket.ShowStart)
    {
        var hours = (long)(ticket.ShowStart - now).TotalHours;
        total = total.Plus(hours >= 24 ? ticket.Price : ticket.Price.Percent(50));
    }
}
```

Test obejmuje granicę dokładnie 24h, 23h59m, bilet po starcie, listę i pustą listę.

### Krok 1: Extract Method na wspólnej regule

**Zmiany:**

1. W `Refund` wydziel wyliczenie kwoty za bilet do prywatnej statycznej metody `TicketShare(ticket, now)` (wyodrębnienie metody); gałęzie `if/else` zamieniają się we wczesne `return`.
2. W `RefundAll` zastąp ciało pętli (łącznie z inaczej zapisaną regułą i rzutowaniem na `long`) wywołaniem `total = total.Plus(TicketShare(ticket, now));`.

**Przed (`RefundService.cs`):**

```csharp
public Money Refund(TicketData ticket, DateTime now)
{
    Money amount;
    if (now >= ticket.ShowStart)
    {
        amount = Money.Zero;
    }
    else if ((ticket.ShowStart - now).TotalHours >= 24)
    {
        amount = ticket.Price;
    }
    else
    {
        amount = ticket.Price.Percent(50);
    }
    return amount.Minus(Fee).Max(Money.Zero);
}

public Money RefundAll(IReadOnlyList<TicketData> tickets, DateTime now)
{
    var total = Money.Zero;
    foreach (var ticket in tickets)
    {
        if (now < ticket.ShowStart)
        {
            var hours = (long)(ticket.ShowStart - now).TotalHours;
            total = total.Plus(hours >= 24 ? ticket.Price : ticket.Price.Percent(50));
        }
    }
    return total.Minus(Fee).Max(Money.Zero);
}
```

**Po (`RefundService.cs`):**

```csharp
public Money Refund(TicketData ticket, DateTime now)
{
    return TicketShare(ticket, now).Minus(Fee).Max(Money.Zero);
}

public Money RefundAll(IReadOnlyList<TicketData> tickets, DateTime now)
{
    var total = Money.Zero;
    foreach (var ticket in tickets)
    {
        total = total.Plus(TicketShare(ticket, now));
    }
    return total.Minus(Fee).Max(Money.Zero);
}

private static Money TicketShare(TicketData ticket, DateTime now)
{
    if (now >= ticket.ShowStart)
    {
        return Money.Zero;
    }
    if ((ticket.ShowStart - now).TotalHours >= 24)
    {
        return ticket.Price;
    }
    return ticket.Price.Percent(50);
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s12` - zielone.
**Co powiedzieć:** zanim wprowadzimy wzorzec, usuwamy duplikację reguły. Test granicy 24h potwierdza, że obie wersje były równoważne.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s12 0 1`

### Krok 2: Composite i jeden kontrakt

**Zmiany:**

1. Utwórz nowe pliki: `IRefundable.cs` (interfejs z metodą `RefundableAmount(now)`), `SingleTicket.cs` (liść z regułą przeniesioną z `TicketShare`) i `TicketGroup.cs` (węzeł sumujący elementy, ze statycznym `TicketGroup.Of(tickets)`).
2. W serwisie dodaj nową metodę `Refund(IRefundable refundable, DateTime now)` z potrąceniem `Fee`; `TicketShare` znika.
3. Stare metody `Refund(TicketData, ...)` i `RefundAll(...)` zostają jako jednolinijkowe delegacje do nowego kontraktu i dostają atrybut `[Obsolete]` z podpowiedzią.
4. Przeprowadź `CancellationDesk` na nowy kontrakt: na razie wciąż wybiera `SingleTicket` albo `TicketGroup.Of(tickets)` warunkiem po liczbie biletów.

**Przed:**

```csharp
public Money Refund(TicketData ticket, DateTime now)
{
    return TicketShare(ticket, now).Minus(Fee).Max(Money.Zero);
}

public Money RefundAll(IReadOnlyList<TicketData> tickets, DateTime now)
{
    var total = Money.Zero;
    foreach (var ticket in tickets)
    {
        total = total.Plus(TicketShare(ticket, now));
    }
    return total.Minus(Fee).Max(Money.Zero);
}
```

**Po (`IRefundable.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public interface IRefundable
{
    Money RefundableAmount(DateTime now);
}
```

**Po (`SingleTicket.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed record SingleTicket(TicketData Ticket) : IRefundable
{
    public Money RefundableAmount(DateTime now)
    {
        if (now >= Ticket.ShowStart)
        {
            return Money.Zero;
        }
        if ((Ticket.ShowStart - now).TotalHours >= 24)
        {
            return Ticket.Price;
        }
        return Ticket.Price.Percent(50);
    }
}
```

**Po (`TicketGroup.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed record TicketGroup : IRefundable
{
    public TicketGroup(IEnumerable<IRefundable> items)
    {
        Items = items.ToList().AsReadOnly();
    }

    public IReadOnlyList<IRefundable> Items { get; }

    public static TicketGroup Of(IEnumerable<TicketData> tickets)
    {
        return new TicketGroup(tickets.Select(ticket => (IRefundable)new SingleTicket(ticket)));
    }

    public Money RefundableAmount(DateTime now)
    {
        var total = Money.Zero;
        foreach (var item in Items)
        {
            total = total.Plus(item.RefundableAmount(now));
        }
        return total;
    }
}
```

**Po (`RefundService.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public sealed class RefundService
{
    private static readonly Money Fee = Money.Of("3.00");

    public Money Refund(IRefundable refundable, DateTime now)
    {
        return refundable.RefundableAmount(now).Minus(Fee).Max(Money.Zero);
    }

    /// <summary>Przestarzałe: użyj <see cref="Refund(IRefundable, DateTime)"/> z <see cref="SingleTicket"/>.</summary>
    [Obsolete("użyj Refund(IRefundable, DateTime) z SingleTicket")]
    public Money Refund(TicketData ticket, DateTime now)
    {
        return Refund(new SingleTicket(ticket), now);
    }

    /// <summary>Przestarzałe: użyj <see cref="Refund(IRefundable, DateTime)"/> z <see cref="TicketGroup"/>.</summary>
    [Obsolete("użyj Refund(IRefundable, DateTime) z TicketGroup")]
    public Money RefundAll(IReadOnlyList<TicketData> tickets, DateTime now)
    {
        return Refund(TicketGroup.Of(tickets), now);
    }
}
```

**Po (`CancellationDesk.cs`):**

```csharp
public Money Refund(IReadOnlyList<TicketData> tickets, DateTime now)
{
    IRefundable refundable = tickets.Count == 1
        ? new SingleTicket(tickets[0])
        : TicketGroup.Of(tickets);
    return _service.Refund(refundable, now);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** potrącenie jest w jednym miejscu i naliczane raz na wywołanie - tak jak w obu starych metodach. `[Obsolete]` przy ostrzeżeniach traktowanych jak błędy działa jak twarda bramka: nikt nowy nie wywoła starego API.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s12 1 2`

### Krok 3: usunięcie starych metod

**Zmiany:**

1. Po migracji klientów usuń z serwisu przestarzałe metody `Refund(TicketData, ...)` i `RefundAll(...)` (bezpieczne usunięcie - nie mają już użyć).
2. W `CancellationDesk` usuń `if` po liczbie biletów - klient zawsze buduje `TicketGroup.Of(tickets)`, także z jednego biletu.

**Przed (`RefundService.cs` i `CancellationDesk.cs`):**

```csharp
[Obsolete("użyj Refund(IRefundable, DateTime) z SingleTicket")]
public Money Refund(TicketData ticket, DateTime now)
{
    return Refund(new SingleTicket(ticket), now);
}

[Obsolete("użyj Refund(IRefundable, DateTime) z TicketGroup")]
public Money RefundAll(IReadOnlyList<TicketData> tickets, DateTime now)
{
    return Refund(TicketGroup.Of(tickets), now);
}
```

```csharp
IRefundable refundable = tickets.Count == 1
    ? new SingleTicket(tickets[0])
    : TicketGroup.Of(tickets);
return _service.Refund(refundable, now);
```

**Po (`CancellationDesk.cs`):** w `RefundService` zostaje tylko `Refund(IRefundable, DateTime)`, a klient wygląda tak:

```csharp
public Money Refund(IReadOnlyList<TicketData> tickets, DateTime now)
{
    return _service.Refund(TicketGroup.Of(tickets), now);
}
```

**Uruchom:** test zielony; `S12SolutionTest` pokazuje zagnieżdżone grupy.
**Co powiedzieć:** rozróżnienie "jeden/wiele" zniknęło z API. Grupa jednego biletu daje ten sam wynik co bilet.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s12 2 3`

### Rozwiązanie i uzasadnienie

Jeden kontrakt `Refund(IRefundable)`, reguła biletu w liściu, suma w węźle. Stare API usunięte dopiero po etapie `[Obsolete]`.

### Pułapki

- Potrącenie przeniesione do liścia - wtedy lista biletów płaci 3.00 za każdy bilet (zmiana zachowania).
- Zmiana kolejności przetwarzania albo liczby transakcji przy przejściu na Composite.
- Pusta grupa - trzeba jawnie ustalić wynik (tu 0.00, jak w Start).

### Pytanie do sali

Co, jeśli biznes chce potrącenia za każdą rezerwację, a jedna grupa obejmuje kilka rezerwacji?

## Scena s13. Extract Composite - kontenery programu

**Temat ze slajdów:** 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite)
**Namespace:** `Training.Workshop.M6.S13ExtractComposite` · **Test:** `scripts/warsztat.sh --lang cs test m6/s13` (`S13EquivalenceTest`, `S13SolutionTest`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `Marathon` i `ShortsBlock` powielają obsługę dzieci - listę, `Add`, kopię `Children`, sumę minut i opis. Wydzielamy nadklasę `CompositeProgramItem` i podciągamy do niej to, co naprawdę wspólne, a regułę czasu zostawiamy w podklasach.

**Zasada:** Extract Composite wydziela wspólną nadklasę dla kilku kontenerów, które powielają zarządzanie dziećmi. Podobne pętle mogą znaczyć co innego, więc przed podciągnięciem porównujemy kontrakty, a nie tekst. Nowe reguły, np. wykrywanie cykli, to osobna zmiana zachowania.

**Efekt:** Lista dzieci, `Add` i szkielet opisu są w jednym miejscu, a podklasy mają po kilkanaście linii. `Minutes` zostaje w podklasach, bo tylko maraton dolicza przerwy - podciągnięcie go do bazy zmieniłoby wynik.

**Różnica względem Javy:** metody `final` z Javy to w C# zwykłe metody niewirtualne (w C# metody są domyślnie niewirtualne, więc podklasa i tak nie może ich nadpisać). `Objects.requireNonNull` to `ArgumentNullException.ThrowIfNull` (test oczekuje `ArgumentNullException`). `Minutes` jest abstrakcyjną właściwością bazy, a interfejs to `IProgramItem`.

### Co widzimy

`Marathon` i `ShortsBlock` powielają obsługę dzieci: lista, `Add` z kontrolą `null`, `Children` jako kopia, suma minut, opis. Różnią się tylko regułą czasu: maraton dodaje 15 minut przerwy między pozycjami.

```csharp
return _children.Count == 0 ? 0 : total + 15 * (_children.Count - 1);
```

### Krok 1: Extract Superclass

**Zmiany:**

1. Utwórz nowy plik `CompositeProgramItem.cs` i wydziel z `Marathon` nadklasę (wyodrębnienie nadklasy): przenieś do niej pole `_children`, metodę `Add` (z `ArgumentNullException.ThrowIfNull`) i właściwość `Children` (kopia listy); `Minutes` i `Describe()` zostają w bazie jako abstrakcyjne.
2. `Marathon : CompositeProgramItem` korzysta z `Children` bazy; `Minutes` i `Describe()` dostają `override`.
3. Zmień `ShortsBlock` na `ShortsBlock : CompositeProgramItem` i usuń jego kopie pola `_children`, `Add` i `Children` - są już w bazie.

**Przed (`Marathon.cs`, cały plik; `ShortsBlock.cs` analogicznie - bez przerw w `Minutes` i z etykietą "Blok"):**

```csharp
public sealed class Marathon : IProgramItem
{
    private readonly string _name;
    private readonly List<IProgramItem> _children = [];

    public Marathon(string name)
    {
        _name = name;
    }

    public void Add(IProgramItem child)
    {
        ArgumentNullException.ThrowIfNull(child);
        _children.Add(child);
    }

    public IReadOnlyList<IProgramItem> Children => _children.ToList().AsReadOnly();

    public int Minutes
    {
        get
        {
            var total = 0;
            foreach (var child in _children)
            {
                total += child.Minutes;
            }
            return _children.Count == 0 ? 0 : total + 15 * (_children.Count - 1);
        }
    }

    public string Describe()
    {
        return "Maraton " + _name + " (" + Minutes + " min) "
            + "[" + string.Join(", ", _children.Select(child => child.Describe())) + "]";
    }
}
```

**Po (`CompositeProgramItem.cs`, nowy plik):**

```csharp
public abstract class CompositeProgramItem : IProgramItem
{
    private readonly List<IProgramItem> _children = [];

    public void Add(IProgramItem child)
    {
        ArgumentNullException.ThrowIfNull(child);
        _children.Add(child);
    }

    public IReadOnlyList<IProgramItem> Children => _children.ToList().AsReadOnly();

    public abstract int Minutes { get; }

    public abstract string Describe();
}
```

**Po (`Marathon.cs`, cały plik):**

```csharp
public sealed class Marathon : CompositeProgramItem
{
    private readonly string _name;

    public Marathon(string name)
    {
        _name = name;
    }

    public override int Minutes
    {
        get
        {
            var children = Children;
            var total = 0;
            foreach (var child in children)
            {
                total += child.Minutes;
            }
            return children.Count == 0 ? 0 : total + 15 * (children.Count - 1);
        }
    }

    public override string Describe()
    {
        return "Maraton " + _name + " (" + Minutes + " min) "
            + "[" + string.Join(", ", Children.Select(child => child.Describe())) + "]";
    }
}
```

**Po (`ShortsBlock.cs`, cały plik):**

```csharp
public sealed class ShortsBlock : CompositeProgramItem
{
    private readonly string _name;

    public ShortsBlock(string name)
    {
        _name = name;
    }

    public override int Minutes
    {
        get
        {
            var total = 0;
            foreach (var child in Children)
            {
                total += child.Minutes;
            }
            return total;
        }
    }

    public override string Describe()
    {
        return "Blok " + _name + " (" + Minutes + " min) "
            + "[" + string.Join(", ", Children.Select(child => child.Describe())) + "]";
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s13` - zielone.
**Co powiedzieć:** kontrakt dzieci (brak `null`, kopia listy) jest teraz w jednym miejscu dla wszystkich kontenerów.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s13 0 1`

### Krok 2: Pull Up sumy i opisu

**Zmiany:**

1. Podciągnij sumowanie czasu dzieci do bazy (przeniesienie metody do nadklasy) jako `protected int ChildrenMinutes()` - metoda niewirtualna, podklasy jej nie nadpisują.
2. `Describe()` w bazie zamień na niewirtualny szablon `Label() + " " + _name + " (" + Minutes + " min) [...]"` z hookiem `protected abstract string Label()`; podklasy zwracają w nim "Maraton" i "Blok".
3. Nazwę kontenera przenieś do konstruktora bazy (`protected CompositeProgramItem(string name)`). W podklasach zostają tylko reguła czasu (`Minutes`) i etykieta (`Label()`).

**Przed (`Marathon.cs`):**

```csharp
public override int Minutes
{
    get
    {
        var children = Children;
        var total = 0;
        foreach (var child in children)
        {
            total += child.Minutes;
        }
        return children.Count == 0 ? 0 : total + 15 * (children.Count - 1);
    }
}

public override string Describe()
{
    return "Maraton " + _name + " (" + Minutes + " min) "
        + "[" + string.Join(", ", Children.Select(child => child.Describe())) + "]";
}
```

**Po (`CompositeProgramItem.cs`, cały plik):**

```csharp
public abstract class CompositeProgramItem : IProgramItem
{
    private readonly string _name;
    private readonly List<IProgramItem> _children = [];

    protected CompositeProgramItem(string name)
    {
        _name = name;
    }

    public void Add(IProgramItem child)
    {
        ArgumentNullException.ThrowIfNull(child);
        _children.Add(child);
    }

    public IReadOnlyList<IProgramItem> Children => _children.ToList().AsReadOnly();

    public abstract int Minutes { get; }

    protected int ChildrenMinutes()
    {
        var total = 0;
        foreach (var child in _children)
        {
            total += child.Minutes;
        }
        return total;
    }

    public string Describe()
    {
        return Label() + " " + _name + " (" + Minutes + " min) "
            + "[" + string.Join(", ", _children.Select(child => child.Describe())) + "]";
    }

    protected abstract string Label();
}
```

**Po (`Marathon.cs`, cały plik):**

```csharp
public sealed class Marathon : CompositeProgramItem
{
    public Marathon(string name)
        : base(name)
    {
    }

    public override int Minutes
    {
        get
        {
            var count = Children.Count;
            return count == 0 ? 0 : ChildrenMinutes() + 15 * (count - 1);
        }
    }

    protected override string Label()
    {
        return "Maraton";
    }
}
```

**Po (`ShortsBlock.cs`, cały plik):**

```csharp
public sealed class ShortsBlock : CompositeProgramItem
{
    public ShortsBlock(string name)
        : base(name)
    {
    }

    public override int Minutes => ChildrenMinutes();

    protected override string Label()
    {
        return "Blok";
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** podobne pętle mogą znaczyć co innego. Tu suma jest wspólna, ale przerwy nie - dlatego `Minutes` zostaje w podklasach.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s13 1 2`

### Rozwiązanie i uzasadnienie

`CompositeProgramItem` z pełną obsługą dzieci i szkieletem opisu; `Marathon` i `ShortsBlock` po kilkanaście linii.

### Pułapki

- Podciągnięcie całego `Minutes` do bazy - maraton traci przerwy.
- Wykrywanie cykli (maraton zawierający sam siebie) to osobna zmiana zachowania, nie część Extract Composite.

### Pytanie do sali

Trzeci kontener "blok z przerwą na reklamy co drugi film" - czy nadal pasuje do tej nadklasy?

## Scena s14. Unify Interfaces with Adapter - dwie bramki płatności

**Temat ze slajdów:** 6.10. Adapter (Unify Interfaces with Adapter)
**Namespace:** `Training.Workshop.M6.S14Adapter` · **Test:** `scripts/warsztat.sh --lang cs test m6/s14` (`S14EquivalenceTest`, `S14SolutionTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `CheckoutService.Pay` mówi dwoma językami: dla starej bramki składa XML w groszach, dla nowej woła REST w złotych i łapie wyjątek odmowy. Wydzielamy obie gałęzie do metod o jednej sygnaturze, przenosimy je do adapterów interfejsu `IPaymentGateway`, a serwis wybiera bramkę ze słownika.

**Zasada:** Unify Interfaces with Adapter tłumaczy obcy interfejs na preferowany kontrakt klienta, tak żeby klient zależał tylko od niego. Adapter tłumaczy nazwy, jednostki, format i sposób zgłaszania błędów, ale nie udaje, że semantyka jest identyczna. Jeśli wystarczy Rename Method, adapter jest zbędny.

**Efekt:** Logika serwisu zna tylko `IPaymentGateway` i da się ją testować fake'iem, a trzeci dostawca to nowy adapter i wpis w słowniku. Stary konstruktor zostaje jako jedyne miejsce znające biblioteki bramek - docelowo do przeniesienia do korzenia kompozycji.

**Różnica względem Javy:** komponent rekordu `PaymentResult.accepted()` kolidowałby w C# z fabryką `Accepted(...)`, więc właściwość nazywa się `IsAccepted` (fabryki `Accepted`/`Declined` bez zmian). Metody "bibliotek" `XmlPayGateway.Submit` i `RestPayClient.Charge` są `virtual`, bo `S14SolutionTest` nadpisuje `Submit` w podklasie nagrywającej (w Javie metody są domyślnie wirtualne). `Map.copyOf` to kopia `Dictionary` wystawiona jako `IReadOnlyDictionary`, a grosze liczy `decimal.ToInt64(amount.Amount * 100)`.

### Co widzimy

`CheckoutService.Pay(provider, reservationId, amount)` mówi dwoma językami: dla starej bramki składa XML z kwotą w **groszach** i parsuje atrybuty odpowiedzi, dla nowej woła API REST w **złotych** i łapie wyjątek odmowy. "Biblioteki" bramek (`XmlPayGateway`, `RestPayClient`) są w namespace sceny i ich nie zmieniamy.

```csharp
var grosze = decimal.ToInt64(amount.Amount * 100);
var request = "<charge ref='" + reservationId + "' amount='" + grosze + "'/>";
```

### Krok 1: Extract Method z jednolitą sygnaturą

**Zmiany:**

1. Wydziel ciało gałęzi XML do prywatnej metody `PayWithXml(reservationId, amount)` (wyodrębnienie metody); budowę żądania można przy tym złożyć w jedno wywołanie `_xml.Submit(...)`.
2. Wydziel ciało gałęzi REST do `PayWithRest(reservationId, amount)`.
3. Obie metody mają identyczną sygnaturę i zwracają `PaymentResult`; pomocnicze `Attribute` zostaje na razie w serwisie.

**Przed:**

```csharp
if (provider == "XML")
{
    var grosze = decimal.ToInt64(amount.Amount * 100);
    var request = "<charge ref='" + reservationId + "' amount='" + grosze + "'/>";
    var response = _xml.Submit(request);
    if (response.Contains("status='OK'", StringComparison.Ordinal))
    {
        return PaymentResult.Accepted(Attribute(response, "id"));
    }
    return PaymentResult.Declined(Attribute(response, "code"));
}
else if (provider == "REST")
{
    try
    {
        return PaymentResult.Accepted(
            _rest.Charge(new RestPayClient.ChargeRequest(amount.Amount, "PLN", reservationId))
                .TransactionId);
    }
    catch (RestPayClient.RestPayException exception)
    {
        return PaymentResult.Declined(exception.Code);
    }
}
```

**Po (`CheckoutService.cs`):**

```csharp
public PaymentResult Pay(string provider, string reservationId, Money amount)
{
    if (provider == "XML")
    {
        return PayWithXml(reservationId, amount);
    }
    else if (provider == "REST")
    {
        return PayWithRest(reservationId, amount);
    }
    throw new ArgumentException("unknown provider: " + provider);
}

private PaymentResult PayWithXml(string reservationId, Money amount)
{
    var grosze = decimal.ToInt64(amount.Amount * 100);
    var response = _xml.Submit("<charge ref='" + reservationId + "' amount='" + grosze + "'/>");
    if (response.Contains("status='OK'", StringComparison.Ordinal))
    {
        return PaymentResult.Accepted(Attribute(response, "id"));
    }
    return PaymentResult.Declined(Attribute(response, "code"));
}

private PaymentResult PayWithRest(string reservationId, Money amount)
{
    try
    {
        return PaymentResult.Accepted(
            _rest.Charge(new RestPayClient.ChargeRequest(amount.Amount, "PLN", reservationId))
                .TransactionId);
    }
    catch (RestPayClient.RestPayException exception)
    {
        return PaymentResult.Declined(exception.Code);
    }
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s14` - zielone.
**Co powiedzieć:** identyczna sygnatura dwóch metod to gotowy kontrakt adaptera.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s14 0 1`

### Krok 2: interfejs i dwa adaptery

**Zmiany:**

1. Utwórz nowy plik `IPaymentGateway.cs`: interfejs z metodą `PaymentResult Pay(string reservationId, Money amount)`.
2. Przenieś `PayWithXml` do nowej klasy `XmlPayAdapter : IPaymentGateway` (razem z pomocniczym `Attribute`), a `PayWithRest` do `RestPayAdapter : IPaymentGateway` (przeniesienie metody); każdy adapter dostaje swoją bramkę w konstruktorze.
3. W serwisie zamień typy pól na `IPaymentGateway`; konstruktor bez zmiany sygnatury tworzy adaptery, a gałęzie `if` wołają `_xml.Pay(...)` i `_rest.Pay(...)`.

**Przed:**

```csharp
private PaymentResult PayWithXml(string reservationId, Money amount)
{
    var grosze = decimal.ToInt64(amount.Amount * 100);
    var response = _xml.Submit("<charge ref='" + reservationId + "' amount='" + grosze + "'/>");
    if (response.Contains("status='OK'", StringComparison.Ordinal))
    {
        return PaymentResult.Accepted(Attribute(response, "id"));
    }
    return PaymentResult.Declined(Attribute(response, "code"));
}
```

**Po (`IPaymentGateway.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

/// <summary>Preferowany interfejs kina - kwota jako Money, odmowa jako wynik, nie wyjątek.</summary>
public interface IPaymentGateway
{
    PaymentResult Pay(string reservationId, Money amount);
}
```

**Po (`XmlPayAdapter.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed class XmlPayAdapter : IPaymentGateway
{
    private readonly XmlPayGateway _xml;

    public XmlPayAdapter(XmlPayGateway xml)
    {
        _xml = xml;
    }

    public PaymentResult Pay(string reservationId, Money amount)
    {
        var grosze = decimal.ToInt64(amount.Amount * 100);
        var response = _xml.Submit("<charge ref='" + reservationId + "' amount='" + grosze + "'/>");
        if (response.Contains("status='OK'", StringComparison.Ordinal))
        {
            return PaymentResult.Accepted(Attribute(response, "id"));
        }
        return PaymentResult.Declined(Attribute(response, "code"));
    }

    private static string Attribute(string xml, string name)
    {
        var start = xml.IndexOf(name + "='", StringComparison.Ordinal) + name.Length + 2;
        return xml[start..xml.IndexOf('\'', start)];
    }
}
```

**Po (`RestPayAdapter.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed class RestPayAdapter : IPaymentGateway
{
    private readonly RestPayClient _rest;

    public RestPayAdapter(RestPayClient rest)
    {
        _rest = rest;
    }

    public PaymentResult Pay(string reservationId, Money amount)
    {
        try
        {
            return PaymentResult.Accepted(
                _rest.Charge(new RestPayClient.ChargeRequest(amount.Amount, "PLN", reservationId))
                    .TransactionId);
        }
        catch (RestPayClient.RestPayException exception)
        {
            return PaymentResult.Declined(exception.Code);
        }
    }
}
```

**Po (`CheckoutService.cs`, cały plik):** metody `PayWithXml`, `PayWithRest` i `Attribute` znikają z serwisu:

```csharp
using Training.Workshop.Shared;

public sealed class CheckoutService
{
    private readonly IPaymentGateway _xml;
    private readonly IPaymentGateway _rest;

    public CheckoutService(XmlPayGateway xml, RestPayClient rest)
    {
        _xml = new XmlPayAdapter(xml);
        _rest = new RestPayAdapter(rest);
    }

    public PaymentResult Pay(string provider, string reservationId, Money amount)
    {
        if (provider == "XML")
        {
            return _xml.Pay(reservationId, amount);
        }
        else if (provider == "REST")
        {
            return _rest.Pay(reservationId, amount);
        }
        throw new ArgumentException("unknown provider: " + provider);
    }
}
```

**Uruchom:** test zielony; `S14SolutionTest.XmlAdapterSendsAmountInGrosze` sprawdza, że do starej bramki idzie `amount='4000'`.
**Co powiedzieć:** adapter tłumaczy jednostki (złote - grosze), format i sposób zgłaszania odmowy (atrybut kontra wyjątek). Nie udaje, że semantyka jest taka sama.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s14 1 2`

### Krok 3: serwis zależy tylko od interfejsu

**Zmiany:**

1. Dodaj konstruktor `CheckoutService(IReadOnlyDictionary<string, IPaymentGateway> gateways)`, który robi kopię do nowego `Dictionary`; dwa pola adapterów zastąp jednym polem słownika.
2. Stary konstruktor `CheckoutService(XmlPayGateway, RestPayClient)` zamień na delegację `: this(...)` ze standardowym zestawem adapterów pod kluczami "XML" i "REST".
3. W `Pay` zastąp `if/else if` wyszukaniem w słowniku (`TryGetValue`); nieznany dostawca rzuca ten sam `ArgumentException` co wcześniej.

**Przed:**

```csharp
public CheckoutService(XmlPayGateway xml, RestPayClient rest)
{
    _xml = new XmlPayAdapter(xml);
    _rest = new RestPayAdapter(rest);
}

public PaymentResult Pay(string provider, string reservationId, Money amount)
{
    if (provider == "XML")
    {
        return _xml.Pay(reservationId, amount);
    }
    else if (provider == "REST")
    {
        return _rest.Pay(reservationId, amount);
    }
    throw new ArgumentException("unknown provider: " + provider);
}
```

**Po (`CheckoutService.cs`, cały plik):**

```csharp
using Training.Workshop.Shared;

public sealed class CheckoutService
{
    private readonly IReadOnlyDictionary<string, IPaymentGateway> _gateways;

    /// <summary>Dotychczasowy konstruktor jako skrót: standardowy zestaw dwóch adapterów.</summary>
    public CheckoutService(XmlPayGateway xml, RestPayClient rest)
        : this(new Dictionary<string, IPaymentGateway>
        {
            ["XML"] = new XmlPayAdapter(xml),
            ["REST"] = new RestPayAdapter(rest),
        })
    {
    }

    public CheckoutService(IReadOnlyDictionary<string, IPaymentGateway> gateways)
    {
        _gateways = new Dictionary<string, IPaymentGateway>(gateways);
    }

    public PaymentResult Pay(string provider, string reservationId, Money amount)
    {
        if (!_gateways.TryGetValue(provider, out var gateway))
        {
            throw new ArgumentException("unknown provider: " + provider);
        }
        return gateway.Pay(reservationId, amount);
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** logika serwisu zna tylko `IPaymentGateway` i da się ją testować fake'iem (`CheckoutWorksWithAnyGateway`). Stary konstruktor to jedyne miejsce, które jeszcze zna biblioteki bramek - docelowo przeniesiemy go do korzenia kompozycji. Trzeci dostawca to nowy adapter i wpis w słowniku.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s14 2 3`

### Rozwiązanie i uzasadnienie

Preferowany kontrakt kina (`IPaymentGateway`, `PaymentResult`) i dwa adaptery. Granica 500.00 włącznie działa tak samo w obu bramkach - test to sprawdza.

### Pułapki

- Podobna sygnatura, inny kontrakt: jednostki, zaokrąglenia, strefa czasowa, kodowanie znaków.
- Mapowanie wyjątku bez zachowania przyczyny (`InnerException`) - trudna diagnoza w produkcji.
- Adapter wołający `Dispose()` na zasobie, którego nie jest właścicielem.
- Adapter tam, gdzie wystarczyłby Rename Method.

### Pytanie do sali

Stara bramka zwraca `status='ERROR'` przy błędnym XML. Jak to zamapować - na odmowę czy wyjątek? Kto decyduje?

## Scena s15. Replace Conditional Dispatcher with Command - konsola kasjera

**Temat ze slajdów:** 6.11. Polecenie (Replace Conditional Dispatcher with Command)
**Namespace:** `Training.Workshop.M6.S15Command` · **Test:** `scripts/warsztat.sh --lang cs test m6/s15` (`S15EquivalenceTest`, `S15SolutionTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `CashierConsole.Handle` to łańcuch `if` po nazwie komendy z pełną logiką i zmianą stanu kasy w każdej gałęzi. Wydzielamy gałęzie do metod o wspólnej sygnaturze, zamieniamy je na bezstanowe komendy działające na `Till`, a łańcuch `if` zastępujemy słownikiem komend.

**Zasada:** Replace Conditional Dispatcher with Command zamienia każdą gałąź dyspozytora w obiekt komendy, a wybór gałęzi w wyszukanie w rejestrze. Słownik jest równoważny warunkom tylko wtedy, gdy klucze są rozłączne i zachowana jest normalizacja. Command nie daje automatycznie asynchroniczności, retry ani undo.

**Efekt:** Dodanie komendy to nowa klasa i wpis w słowniku, bez zmiany `Handle`. Komendy nie trzymają danych żądania, więc można je bezpiecznie współdzielić, a `sell` i `SELL` nadal działają tak samo.

**Różnica względem Javy:** `@FunctionalInterface ConsoleCommand` to interfejs `IConsoleCommand` (nowa komenda HELLO w `S15SolutionTest` to prywatna klasa `HelloCommand` zamiast lambdy). `toUpperCase(Locale.ROOT)` to `ToUpperInvariant()`, `strip()` to `Trim()`, a `matches("\\d+")` to `Regex.IsMatch(..., "^[0-9]+$")` (tylko cyfry ASCII, jak w Javie). Metody `Till` package-private są `internal` (`Cash` i `Tickets` jako właściwości).

### Co widzimy

`CashierConsole.Handle(line)` to łańcuch `if (command == "SELL")` z pełną logiką i modyfikacją stanu kasy w każdej gałęzi. Nazwa komendy jest normalizowana `ToUpperInvariant()` - `sell` i `SELL` działają tak samo.

```csharp
if (command == "SELL")
{
    var sell = args.Split(' ', 2);
    ...
}
else if (command == "REFUND")
{
    ...
}
else if (command == "REPORT")
```

Test to sesja poleceń: sprzedaż, zwrot, raport oraz błędne polecenia, które nie zmieniają stanu.

### Krok 1: Extract Method dla gałęzi

**Zmiany:**

1. Wydziel ciało każdej gałęzi do prywatnej metody (wyodrębnienie metody): `Sell(args)`, `Refund(args)`, `Report(args)`.
2. Ujednolić sygnatury: wszystkie trzy przyjmują `string args` i zwracają `string`, także `Report`, które z `args` nie korzysta.

**Przed (`CashierConsole.cs`):**

```csharp
public string Handle(string line)
{
    var parts = line.Trim().Split(' ', 2);
    var command = parts[0].ToUpperInvariant();
    var args = parts.Length > 1 ? parts[1] : "";
    if (command == "SELL")
    {
        var sell = args.Split(' ', 2);
        if (sell.Length < 2 || !Regex.IsMatch(sell[0], "^[0-9]+$"))
        {
            return "Blad: SELL <liczba> <tytul>";
        }
        var quantity = int.Parse(sell[0], CultureInfo.InvariantCulture);
        if (!Prices.TryGetValue(sell[1], out var price))
        {
            return "Blad: nieznany film " + sell[1];
        }
        var total = price.Times(quantity);
        _cash = _cash.Plus(total);
        _tickets += quantity;
        return "Sprzedano " + quantity + " x " + sell[1] + " = " + total;
    }
    else if (command == "REFUND")
    {
        if (!Prices.TryGetValue(args, out var price))
        {
            return "Blad: nieznany film " + args;
        }
        if (_tickets == 0)
        {
            return "Blad: brak biletow do zwrotu";
        }
        _cash = _cash.Minus(price);
        _tickets--;
        return "Zwrot 1 x " + args + " = " + price;
    }
    else if (command == "REPORT")
    {
        return "Kasa: " + _cash + ", biletow: " + _tickets;
    }
    return "Nieznana komenda: " + parts[0];
}
```

**Po (`CashierConsole.cs`):**

```csharp
public string Handle(string line)
{
    var parts = line.Trim().Split(' ', 2);
    var command = parts[0].ToUpperInvariant();
    var args = parts.Length > 1 ? parts[1] : "";
    if (command == "SELL")
    {
        return Sell(args);
    }
    else if (command == "REFUND")
    {
        return Refund(args);
    }
    else if (command == "REPORT")
    {
        return Report(args);
    }
    return "Nieznana komenda: " + parts[0];
}

private string Sell(string args)
{
    var sell = args.Split(' ', 2);
    if (sell.Length < 2 || !Regex.IsMatch(sell[0], "^[0-9]+$"))
    {
        return "Blad: SELL <liczba> <tytul>";
    }
    var quantity = int.Parse(sell[0], CultureInfo.InvariantCulture);
    if (!Prices.TryGetValue(sell[1], out var price))
    {
        return "Blad: nieznany film " + sell[1];
    }
    var total = price.Times(quantity);
    _cash = _cash.Plus(total);
    _tickets += quantity;
    return "Sprzedano " + quantity + " x " + sell[1] + " = " + total;
}

private string Refund(string args)
{
    if (!Prices.TryGetValue(args, out var price))
    {
        return "Blad: nieznany film " + args;
    }
    if (_tickets == 0)
    {
        return "Blad: brak biletow do zwrotu";
    }
    _cash = _cash.Minus(price);
    _tickets--;
    return "Zwrot 1 x " + args + " = " + price;
}

private string Report(string args)
{
    return "Kasa: " + _cash + ", biletow: " + _tickets;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s15` - zielone.
**Co powiedzieć:** jednolita sygnatura przygotowuje interfejs komendy.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s15 0 1`

### Krok 2: komendy jako obiekty, stan w Till

**Zmiany:**

1. Utwórz nowy plik `Till.cs` i przenieś do niego stan konsoli (wyodrębnienie klasy): pola `_cash` i `_tickets` jako właściwości `Cash` i `Tickets` (`internal`, prywatny setter), cennik `Prices` oraz metody `PriceOf(title)`, `Sold(quantity, total)`, `Refunded(price)`.
2. Utwórz nowy plik `IConsoleCommand.cs`: interfejs z metodą `string Execute(string args, Till till)`.
3. Przenieś ciała metod `Sell`, `Refund`, `Report` do nowych klas `SellCommand`, `RefundCommand`, `ReportCommand` implementujących interfejs; mutacje stanu idą przez metody `Till`.
4. W konsoli zostają pole `_till`, trzy pola komend i dyspozytor `if` - zmieniamy jedną rzecz naraz.

**Przed:**

```csharp
private Money _cash = Money.Zero;
private int _tickets;
...
if (command == "SELL")
{
    return Sell(args);
}
else if (command == "REFUND")
{
    return Refund(args);
}
else if (command == "REPORT")
{
    return Report(args);
}
```

**Po (`Till.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed class Till
{
    private static readonly IReadOnlyDictionary<string, Money> Prices = new Dictionary<string, Money>
    {
        ["Diuna"] = Money.Of("40.00"),
        ["Kraina Lodu"] = Money.Of("32.00"),
        ["Amator"] = Money.Of("25.00"),
    };

    internal Money Cash { get; private set; } = Money.Zero;

    internal int Tickets { get; private set; }

    internal Money? PriceOf(string title)
    {
        return Prices.GetValueOrDefault(title);
    }

    internal void Sold(int quantity, Money total)
    {
        Cash = Cash.Plus(total);
        Tickets += quantity;
    }

    internal void Refunded(Money price)
    {
        Cash = Cash.Minus(price);
        Tickets--;
    }
}
```

**Po (`IConsoleCommand.cs`, nowy plik):**

```csharp
public interface IConsoleCommand
{
    string Execute(string args, Till till);
}
```

**Po (`SellCommand.cs`, nowy plik):**

```csharp
using System.Globalization;
using System.Text.RegularExpressions;

public sealed class SellCommand : IConsoleCommand
{
    public string Execute(string args, Till till)
    {
        var sell = args.Split(' ', 2);
        if (sell.Length < 2 || !Regex.IsMatch(sell[0], "^[0-9]+$"))
        {
            return "Blad: SELL <liczba> <tytul>";
        }
        var quantity = int.Parse(sell[0], CultureInfo.InvariantCulture);
        var price = till.PriceOf(sell[1]);
        if (price == null)
        {
            return "Blad: nieznany film " + sell[1];
        }
        var total = price.Times(quantity);
        till.Sold(quantity, total);
        return "Sprzedano " + quantity + " x " + sell[1] + " = " + total;
    }
}
```

**Po (`RefundCommand.cs`, nowy plik):**

```csharp
public sealed class RefundCommand : IConsoleCommand
{
    public string Execute(string args, Till till)
    {
        var price = till.PriceOf(args);
        if (price == null)
        {
            return "Blad: nieznany film " + args;
        }
        if (till.Tickets == 0)
        {
            return "Blad: brak biletow do zwrotu";
        }
        till.Refunded(price);
        return "Zwrot 1 x " + args + " = " + price;
    }
}
```

**Po (`ReportCommand.cs`, nowy plik):**

```csharp
public sealed class ReportCommand : IConsoleCommand
{
    public string Execute(string args, Till till)
    {
        return "Kasa: " + till.Cash + ", biletow: " + till.Tickets;
    }
}
```

**Po (`CashierConsole.cs`, cały plik):**

```csharp
public sealed class CashierConsole
{
    private readonly Till _till = new();
    private readonly IConsoleCommand _sell = new SellCommand();
    private readonly IConsoleCommand _refund = new RefundCommand();
    private readonly IConsoleCommand _report = new ReportCommand();

    public string Handle(string line)
    {
        var parts = line.Trim().Split(' ', 2);
        var command = parts[0].ToUpperInvariant();
        var args = parts.Length > 1 ? parts[1] : "";
        if (command == "SELL")
        {
            return _sell.Execute(args, _till);
        }
        else if (command == "REFUND")
        {
            return _refund.Execute(args, _till);
        }
        else if (command == "REPORT")
        {
            return _report.Execute(args, _till);
        }
        return "Nieznana komenda: " + parts[0];
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** komendy są bezstanowe - dane żądania to argument, stan kasy to argument. Współdzielona komenda ze stanem poprzedniego żądania to błąd czekający na drugi wątek.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s15 1 2`

### Krok 3: rejestr zamiast warunku

**Zmiany:**

1. Zamień trzy pola komend na pole `IReadOnlyDictionary<string, IConsoleCommand> _commands`.
2. Dodaj konstruktor wstrzykiwany `CashierConsole(IReadOnlyDictionary<string, IConsoleCommand> commands)` (kopia do nowego `Dictionary`); konstruktor bezargumentowy deleguje do niego przez `: this(...)` ze słownikiem "SELL"/"REFUND"/"REPORT".
3. W `Handle` zastąp łańcuch `if` wyszukaniem komendy po znormalizowanym kluczu (`parts[0].ToUpperInvariant()`, `TryGetValue`); brak klucza zwraca ten sam komunikat "Nieznana komenda".

**Przed:**

```csharp
private readonly IConsoleCommand _sell = new SellCommand();
private readonly IConsoleCommand _refund = new RefundCommand();
private readonly IConsoleCommand _report = new ReportCommand();
...
if (command == "SELL")
{
    return _sell.Execute(args, _till);
}
else if (command == "REFUND")
{
    return _refund.Execute(args, _till);
}
```

**Po (`CashierConsole.cs`, cały plik):**

```csharp
public sealed class CashierConsole
{
    private readonly Till _till = new();
    private readonly IReadOnlyDictionary<string, IConsoleCommand> _commands;

    public CashierConsole()
        : this(new Dictionary<string, IConsoleCommand>
        {
            ["SELL"] = new SellCommand(),
            ["REFUND"] = new RefundCommand(),
            ["REPORT"] = new ReportCommand(),
        })
    {
    }

    public CashierConsole(IReadOnlyDictionary<string, IConsoleCommand> commands)
    {
        _commands = new Dictionary<string, IConsoleCommand>(commands);
    }

    public string Handle(string line)
    {
        var parts = line.Trim().Split(' ', 2);
        if (!_commands.TryGetValue(parts[0].ToUpperInvariant(), out var command))
        {
            return "Nieznana komenda: " + parts[0];
        }
        return command.Execute(parts.Length > 1 ? parts[1] : "", _till);
    }
}
```

**Uruchom:** test zielony; `S15SolutionTest` dodaje komendę bez zmiany dyspozytora.
**Co powiedzieć:** słownik jest równoważny warunkom, bo klucze są **rozłączne** i normalizacja została zachowana. Przy nakładających się predykatach (`StartsWith`) kolejność `if` byłaby częścią kontraktu i słownik by go zgubił.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s15 2 3`

### Rozwiązanie i uzasadnienie

Dyspozytor bez wiedzy o komendach, komendy bezstanowe, stan w `Till`. Nowa komenda to nowa klasa i wpis w słowniku.

### Pułapki

- Zgubiona normalizacja klucza - `sell 1 Diuna` nagle "nieznana komenda" (albo `ToUpper()` zależne od kultury, np. tureckie "i").
- Command traktowany jako darmowa asynchroniczność, retry albo undo - to osobne decyzje (idempotencja, kompensacja).
- Brak sprawdzenia kompletności rejestru przy starcie aplikacji.

### Pytanie do sali

Jak dodalibyście `UNDO` dla ostatniej sprzedaży? Czego wymaga to od komend?

## Scena s16. Form Template Method - raporty CSV i HTML

**Temat ze slajdów:** 6.12. Metoda szablonowa (Apply Template Method)
**Namespace:** `Training.Workshop.M6.S16TemplateMethod` · **Test:** `scripts/warsztat.sh --lang cs test m6/s16` (`S16EquivalenceTest`, `S16SolutionTest`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `CsvSalesReport` i `HtmlSalesReport` mają ten sam szkielet (sortowanie, nagłówek, wiersze z sumą, stopka), ale napisany trochę inaczej. Wydzielamy różnice do metod `Header`, `Row`, `Footer`, doprowadzamy `Render` do identycznej postaci i podciągamy go do nadklasy `SalesReport` jako metodę niewirtualną.

**Zasada:** Form Template Method umieszcza wspólną sekwencję kroków w metodzie bazowej, a zmienne kroki w metodach nadpisywanych przez podklasy. Stosuje się ją, gdy kolejność kroków jest stała i różnią się tylko szczegóły. Przy wielu hookach albo zmiennej kolejności lepsza jest kompozycja lub Strategy.

**Efekt:** Sortowanie i sumowanie są w jednym miejscu, a nowy format (np. Markdown) to trzy metody. Niewirtualny `Render` chroni kolejność kroków, ale w opublikowanej bibliotece odebranie `virtual` nadpisywanej metodzie złamałoby klientów.

**Różnica względem Javy:** Java dodaje `final` do `render`. W C# metody są domyślnie niewirtualne, więc `Render` w bazie po prostu nie jest `virtual` - to odpowiednik `final`, a `S16SolutionTest.TemplateMethodIsFinal` sprawdza `MethodInfo.IsVirtual == false`. Sortowanie idzie przez `OrderBy` (stabilne, jak `List.sort` w Javie; `List<T>.Sort` w .NET nie jest stabilne), godzina to `TimeOnly.ToString("HH:mm", CultureInfo.InvariantCulture)`. W kroku 1 `Header`, `Row`, `Footer` są prywatne statyczne, a nowy format Markdown w teście to prywatna podklasa zamiast klasy anonimowej.

### Co widzimy

`CsvSalesReport` i `HtmlSalesReport` mają ten sam szkielet: sortowanie po godzinie, nagłówek, wiersze z sumowaniem, stopka. Napisane trochę inaczej (`OrderBy(...).ToList()` kontra `foreach` wprost po `OrderBy`, inne nazwy zmiennych), więc duplikacja nie rzuca się w oczy. Różnice to formatowanie i escapowanie (`;` w CSV, `&` w HTML).

### Krok 1: Extract Method na różnicach

**Zmiany:**

1. W obu klasach wydziel różniące się fragmenty do prywatnych statycznych metod o tych samych nazwach i sygnaturach (wyodrębnienie metody): `Header()`, `Row(Sale sale)`, `Footer(int tickets, Money total)`.
2. Przepisz `Render` raportu HTML na dokładnie ten sam kształt co w CSV: te same nazwy zmiennych (`sorted`, `text`, `tickets`, `total`), sortowanie `OrderBy(...).ToList()` i ta sama pętla.
3. Sprawdź, że `Render` obu klas jest identyczny znak w znak.

**Przed (`CsvSalesReport.cs`):**

```csharp
public string Render(IReadOnlyList<Sale> sales)
{
    var sorted = sales.OrderBy(sale => sale.Time).ToList();
    var csv = new StringBuilder("godzina;film;bilety;kwota\n");
    var tickets = 0;
    var total = Money.Zero;
    foreach (var sale in sorted)
    {
        var title = sale.Title.Contains(';') ? "\"" + sale.Title + "\"" : sale.Title;
        csv.Append(sale.Time.ToString("HH:mm", CultureInfo.InvariantCulture)).Append(';').Append(title).Append(';')
            .Append(sale.Tickets).Append(';').Append(sale.Amount).Append('\n');
        tickets += sale.Tickets;
        total = total.Plus(sale.Amount);
    }
    csv.Append("SUMA;;").Append(tickets).Append(';').Append(total).Append('\n');
    return csv.ToString();
}
```

**Przed (`HtmlSalesReport.cs`):**

```csharp
public string Render(IReadOnlyList<Sale> sales)
{
    var html = new StringBuilder();
    html.Append("<table>\n<tr><th>Godzina</th><th>Film</th><th>Bilety</th><th>Kwota</th></tr>\n");
    var sum = Money.Zero;
    var count = 0;
    foreach (var sale in sales.OrderBy(sale => sale.Time))
    {
        var title = sale.Title.Replace("&", "&amp;").Replace("<", "&lt;");
        html.Append("<tr><td>").Append(sale.Time.ToString("HH:mm", CultureInfo.InvariantCulture))
            .Append("</td><td>").Append(title)
            .Append("</td><td>").Append(sale.Tickets).Append("</td><td>").Append(sale.Amount)
            .Append("</td></tr>\n");
        sum = sum.Plus(sale.Amount);
        count += sale.Tickets;
    }
    html.Append("<tr><td colspan=\"2\">Suma</td><td>").Append(count).Append("</td><td>").Append(sum)
        .Append("</td></tr>\n</table>\n");
    return html.ToString();
}
```

**Po (`CsvSalesReport.cs`):**

```csharp
public string Render(IReadOnlyList<Sale> sales)
{
    var sorted = sales.OrderBy(sale => sale.Time).ToList();
    var text = new StringBuilder(Header());
    var tickets = 0;
    var total = Money.Zero;
    foreach (var sale in sorted)
    {
        text.Append(Row(sale));
        tickets += sale.Tickets;
        total = total.Plus(sale.Amount);
    }
    return text.Append(Footer(tickets, total)).ToString();
}

private static string Header()
{
    return "godzina;film;bilety;kwota\n";
}

private static string Row(Sale sale)
{
    var title = sale.Title.Contains(';') ? "\"" + sale.Title + "\"" : sale.Title;
    return sale.Time.ToString("HH:mm", CultureInfo.InvariantCulture) + ";" + title + ";" + sale.Tickets + ";" + sale.Amount + "\n";
}

private static string Footer(int tickets, Money total)
{
    return "SUMA;;" + tickets + ";" + total + "\n";
}
```

**Po (`HtmlSalesReport.cs`):** `Render` identyczny znak w znak jak w CSV powyżej, a trzy metody formatujące to:

```csharp
private static string Header()
{
    return "<table>\n<tr><th>Godzina</th><th>Film</th><th>Bilety</th><th>Kwota</th></tr>\n";
}

private static string Row(Sale sale)
{
    var title = sale.Title.Replace("&", "&amp;").Replace("<", "&lt;");
    return "<tr><td>" + sale.Time.ToString("HH:mm", CultureInfo.InvariantCulture) + "</td><td>" + title + "</td><td>" + sale.Tickets
        + "</td><td>" + sale.Amount + "</td></tr>\n";
}

private static string Footer(int tickets, Money total)
{
    return "<tr><td colspan=\"2\">Suma</td><td>" + tickets + "</td><td>" + total + "</td></tr>\n"
        + "</table>\n";
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s16` - zielone.
**Co powiedzieć:** ujednolicamy sygnatury po kroku, aż `Render` obu klas będzie identyczny znak w znak.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s16 0 1`

### Krok 2: Extract Superclass + Pull Up Render

**Zmiany:**

1. Utwórz nowy plik `SalesReport.cs` i wydziel z raportu CSV nadklasę `abstract class SalesReport` (wyodrębnienie nadklasy): przenieś do niej `Render`, a `Header`, `Row`, `Footer` zadeklaruj jako `protected abstract`.
2. W `CsvSalesReport : SalesReport` i `HtmlSalesReport : SalesReport` usuń kopie `Render`, a `Header/Row/Footer` zamień z prywatnych statycznych na `protected override`.
3. `Render` w bazie zostaw bez `virtual` - podklasy nie mogą go nadpisać (odpowiednik `final` z Javy).

**Przed:** obie klasy w wersji z kroku 1 - identyczny `Render` plus prywatne statyczne `Header`, `Row`, `Footer`.

**Po (`SalesReport.cs`, nowy plik):**

```csharp
using System.Text;
using Training.Workshop.Shared;

public abstract class SalesReport
{
    public string Render(IReadOnlyList<Sale> sales)
    {
        var sorted = sales.OrderBy(sale => sale.Time).ToList();
        var text = new StringBuilder(Header());
        var tickets = 0;
        var total = Money.Zero;
        foreach (var sale in sorted)
        {
            text.Append(Row(sale));
            tickets += sale.Tickets;
            total = total.Plus(sale.Amount);
        }
        return text.Append(Footer(tickets, total)).ToString();
    }

    protected abstract string Header();

    protected abstract string Row(Sale sale);

    protected abstract string Footer(int tickets, Money total);
}
```

**Po (`CsvSalesReport.cs`, cały plik):**

```csharp
using System.Globalization;
using Training.Workshop.Shared;

public sealed class CsvSalesReport : SalesReport
{
    protected override string Header()
    {
        return "godzina;film;bilety;kwota\n";
    }

    protected override string Row(Sale sale)
    {
        var title = sale.Title.Contains(';') ? "\"" + sale.Title + "\"" : sale.Title;
        return sale.Time.ToString("HH:mm", CultureInfo.InvariantCulture) + ";" + title + ";" + sale.Tickets + ";" + sale.Amount + "\n";
    }

    protected override string Footer(int tickets, Money total)
    {
        return "SUMA;;" + tickets + ";" + total + "\n";
    }
}
```

**Po (`HtmlSalesReport.cs`, cały plik):**

```csharp
using System.Globalization;
using Training.Workshop.Shared;

public sealed class HtmlSalesReport : SalesReport
{
    protected override string Header()
    {
        return "<table>\n<tr><th>Godzina</th><th>Film</th><th>Bilety</th><th>Kwota</th></tr>\n";
    }

    protected override string Row(Sale sale)
    {
        var title = sale.Title.Replace("&", "&amp;").Replace("<", "&lt;");
        return "<tr><td>" + sale.Time.ToString("HH:mm", CultureInfo.InvariantCulture) + "</td><td>" + title + "</td><td>" + sale.Tickets
            + "</td><td>" + sale.Amount + "</td></tr>\n";
    }

    protected override string Footer(int tickets, Money total)
    {
        return "<tr><td colspan=\"2\">Suma</td><td>" + tickets + "</td><td>" + total + "</td></tr>\n"
            + "</table>\n";
    }
}
```

**Uruchom:** test zielony; `S16SolutionTest` sprawdza, że `Render` nie jest wirtualny, i dodaje format Markdown trzema metodami.
**Co powiedzieć:** niewirtualny szablon chroni kolejność kroków. W opublikowanej bibliotece odebranie `virtual` (albo `sealed override`) nadpisywanej metodzie łamie klientów.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s16 1 2`

### Rozwiązanie i uzasadnienie

Szkielet raz, w bazie; podklasy to czyste formatowanie. Pusta sprzedaż daje nagłówek i sumę 0.00 w obu formatach.

### Pułapki

- Hook opcjonalny (`virtual`) z domyślną implementacją, która nie pasuje do wszystkich podklas.
- Wywołanie hooka z konstruktora bazy - podklasa widzi pola, których jej konstruktor jeszcze nie ustawił.
- Wiele hooków i zmienna kolejność - wtedy lepsza kompozycja lub Strategy.

### Pytanie do sali

Raport PDF potrzebuje stronicowania co 30 wierszy. Czy to jeszcze Template Method?

## Scena s17. Limit Instantiation with Singleton - cennik

**Temat ze slajdów:** 6.14. Ograniczenie liczby instancji (Limit Instantiation with Singleton); 6.14. Usunięcie Singletona (Inline Singleton)
**Namespace:** `Training.Workshop.M6.S17Singleton` · **Test:** `scripts/warsztat.sh --lang cs test m6/s17` (`S17EquivalenceTest`, `S17SolutionTest`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `TicketDesk` przy każdej wycenie tworzy nowy `PriceList` i parsuje taryfę, choć cennik jest niemutowalny. Po pomiarze ograniczamy go do jednej instancji (najpierw `GetInstance()`, potem statyczna właściwość `Instance`), a na końcu ukrywamy za interfejsem `ITariff` wstrzykiwanym do `TicketDesk`.

**Zasada:** Limit Instantiation with Singleton to decyzja o cyklu życia: jedna instancja jest bezpieczna tylko wtedy, gdy obiekt jest niemutowalny, a instancje równoważne. Statyczna właściwość tylko do odczytu daje bezpieczną wątkowo, jednokrotną inicjalizację (gwarantuje ją CLR), ale oznacza jedną instancję na `AssemblyLoadContext`, nie na proces. Odwrotny ruch, Inline Singleton, jest równie ważny, gdy globalny dostęp szkodzi testom.

**Efekt:** Cennik powstaje raz, a `TicketDesk` zależy od kontraktu i da się go przetestować z innym cennikiem bez globalnego stanu. Globalna instancja zostaje tylko w domyślnym konstruktorze, a dodanie do niej mutowalnego stanu byłoby najgorszym wariantem.

**Różnica względem Javy:** krok 2 w Javie to singleton jako `enum` (język gwarantuje jedną instancję na loader klas). W C# odpowiednikiem jest idiomatyczna statyczna właściwość `public static PriceList Instance { get; } = new();` z prywatnym konstruktorem - CLR inicjalizuje typ raz i bezpiecznie wątkowo (jedna instancja na `AssemblyLoadContext`, analogicznie do "na loader klas"). Niemodyfikowalna mapa to `FrozenDictionary`, licznik w Start to `Interlocked.Increment` zamiast `AtomicInteger`. Oba testy sceny są w kolekcji xUnit `Legacy`, bo xUnit uruchamia klasy równolegle, a Start zmienia statyczny licznik mierzony w `StartCreatesAPriceListForEveryQuote`. Cennik promocyjny w teście to prywatna klasa `PromoTariff` zamiast lambdy, a test pomiaru po `jump` kończy się bez sprawdzeń.

### Co widzimy

`TicketDesk.Quote` przy każdym wywołaniu robi `new PriceList()`, a konstruktor parsuje taryfę. Cennik jest niemutowalny, więc instancje są równoważne. `S17SolutionTest` najpierw **mierzy**: trzy wyceny to trzy utworzone cenniki.

```csharp
var price = new PriceList().BasePrice(format);
```

### Krok 1: klasyczny Singleton

**Zmiany:**

1. W `PriceList` zmień konstruktor na prywatny i dodaj pole `private static readonly PriceList Instance = new();` oraz metodę `public static PriceList GetInstance()`, która je zwraca.
2. Usuń licznik z pomiaru: pole `_created`, `Interlocked.Increment` w konstruktorze i metodę `Created()`.
3. W `TicketDesk.Quote` zamień `new PriceList()` na `PriceList.GetInstance()`.

**Przed (`PriceList.cs`):**

```csharp
private const string Tariff = "2D=25.00;3D=32.00;IMAX=40.00";
private static int _created;

private readonly Dictionary<string, Money> _prices = [];

public PriceList()
{
    foreach (var entry in Tariff.Split(';'))
    {
        var pair = entry.Split('=');
        _prices[pair[0]] = Money.Of(pair[1]);
    }
    Interlocked.Increment(ref _created);
}

public static int Created()
{
    return Volatile.Read(ref _created);
}
```

**Po (`PriceList.cs`):**

```csharp
private const string Tariff = "2D=25.00;3D=32.00;IMAX=40.00";
private static readonly PriceList Instance = new();

private readonly Dictionary<string, Money> _prices = [];

private PriceList()
{
    foreach (var entry in Tariff.Split(';'))
    {
        var pair = entry.Split('=');
        _prices[pair[0]] = Money.Of(pair[1]);
    }
}

public static PriceList GetInstance()
{
    return Instance;
}
```

**Przed (`TicketDesk.cs`):**

```csharp
public Money Quote(string format, bool online)
{
    var price = new PriceList().BasePrice(format);
    return online ? price.Plus(Money.Of("2.00")) : price;
}
```

**Po (`TicketDesk.cs`, w `Quote`):**

```csharp
var price = PriceList.GetInstance().BasePrice(format);
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s17` - zielone.
**Co powiedzieć:** Singleton to decyzja o cyklu życia - bezpieczna tylko dlatego, że obiekt jest niemutowalny i udowodniliśmy równoważność instancji.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s17 0 1`

### Krok 2: Singleton jako statyczna właściwość tylko do odczytu

**Zmiany:**

1. W `PriceList` usuń pole `Instance` i metodę `GetInstance()`; w ich miejsce dodaj statyczną właściwość `public static PriceList Instance { get; } = new();`.
2. Słownik cen zbuduj w konstruktorze do lokalnego `Dictionary` i zamroź raz: pole zmienia typ na `FrozenDictionary<string, Money>`, przypisanie przez `parsed.ToFrozenDictionary()` (dojdzie `using System.Collections.Frozen;`).
3. W `TicketDesk.Quote` zamień `PriceList.GetInstance()` na `PriceList.Instance`.

**Przed (`PriceList.cs`):**

```csharp
private static readonly PriceList Instance = new();

private readonly Dictionary<string, Money> _prices = [];

private PriceList()
{
    foreach (var entry in Tariff.Split(';'))
    {
        var pair = entry.Split('=');
        _prices[pair[0]] = Money.Of(pair[1]);
    }
}

public static PriceList GetInstance()
{
    return Instance;
}
```

**Po (`PriceList.cs`):**

```csharp
private readonly FrozenDictionary<string, Money> _prices;

private PriceList()
{
    var parsed = new Dictionary<string, Money>();
    foreach (var entry in Tariff.Split(';'))
    {
        var pair = entry.Split('=');
        parsed[pair[0]] = Money.Of(pair[1]);
    }
    _prices = parsed.ToFrozenDictionary();
}

public static PriceList Instance { get; } = new();
```

**Po (`TicketDesk.cs`, w `Quote`):**

```csharp
var price = PriceList.Instance.BasePrice(format);
```

**Uruchom:** test zielony.
**Co powiedzieć:** CLR daje bezpieczną publikację i jednokrotną inicjalizację bez `lock`. Ale to **jedna instancja na `AssemblyLoadContext`**, nie "jedna na proces", a prywatny konstruktor nie chroni przed refleksją (`Activator.CreateInstance(type, nonPublic: true)`) - inaczej niż enum w Javie.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s17 1 2`

### Krok 3: wstrzyknięcie zamiast globalnego dostępu

**Zmiany:**

1. Utwórz nowy plik `ITariff.cs`: interfejs z metodą `Money BasePrice(string format)` (wyodrębnienie interfejsu z `PriceList`); `PriceList` deklaruje `: ITariff`.
2. W `TicketDesk` dodaj pole `ITariff _tariff` i konstruktor `TicketDesk(ITariff tariff)` ze strażnikiem `ArgumentNullException.ThrowIfNull`; `Quote` woła `_tariff.BasePrice(format)`.
3. Dodaj konstruktor bezargumentowy delegujący `: this(PriceList.Instance)` - dotychczasowi klienci działają bez zmian.

**Przed (`TicketDesk.cs`):**

```csharp
public sealed class TicketDesk
{
    public Money Quote(string format, bool online)
    {
        var price = PriceList.Instance.BasePrice(format);
        return online ? price.Plus(Money.Of("2.00")) : price;
    }
}
```

**Po (`ITariff.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

/// <summary>Extract Interface - klient zależy od kontraktu cennika, nie od singletona.</summary>
public interface ITariff
{
    Money BasePrice(string format);
}
```

**Po (`TicketDesk.cs`):**

```csharp
using Training.Workshop.Shared;

public sealed class TicketDesk
{
    private readonly ITariff _tariff;

    public TicketDesk()
        : this(PriceList.Instance)
    {
    }

    public TicketDesk(ITariff tariff)
    {
        ArgumentNullException.ThrowIfNull(tariff);
        _tariff = tariff;
    }

    public Money Quote(string format, bool online)
    {
        var price = _tariff.BasePrice(format);
        return online ? price.Plus(Money.Of("2.00")) : price;
    }
}
```

**Uruchom:** test zielony; `InjectedTariffNeedsNoGlobalState` używa cennika promocyjnego `PromoTariff`.
**Co powiedzieć:** o jednej instancji decyduje korzeń kompozycji, a klient zależy od kontraktu. Gdyby ktoś dodał do singletona `SetPromo(...)`, testy zaczęłyby wpływać na siebie nawzajem - mutowalny globalny stan to najgorszy wariant.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s17 2 3`

### Rozwiązanie i uzasadnienie

Jedna instancja cennika (statyczna właściwość `Instance`), ale ukryta za interfejsem i wstrzykiwana. Odwrotna transformacja (Inline Singleton) jest równie ważna - gdy globalny dostęp szkodzi testom, wracamy do jawnej zależności. W aplikacji z kontenerem DI ten sam efekt daje rejestracja `AddSingleton<ITariff, PriceList>()`.

### Pułapki

- Singleton z mutowalnym stanem (promocje, cache) - testy zależne od kolejności (a w xUnit także od równoległości klas testowych).
- Ręcznie pisany leniwy singleton z podwójnym sprawdzaniem zamiast `Lazy<T>` albo inicjalizacji statycznej.
- Singleton "bo tak wygodniej" bez pomiaru kosztu tworzenia.

### Pytanie do sali

Cennik ma się zmieniać o północy bez restartu. Co wtedy z singletonem?

## Scena s18. Move Accumulation to Collecting Parameter - ostrzeżenia walidacji

**Temat ze slajdów:** 6.15. Parametr zbierający (Move Accumulation to Collecting Parameter)
**Namespace:** `Training.Workshop.M6.S18CollectingParameter` · **Test:** `scripts/warsztat.sh --lang cs test m6/s18` (`S18EquivalenceTest`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `ReservationValidator` skleja ostrzeżenia w `string`, a każda metoda pomocnicza dopisuje własny separator. Zamieniamy sklejanie na listę, potem przekazujemy akumulator do metod `Check...`, a na końcu zawężamy go do klasy `Warnings`.

**Zasada:** Collecting Parameter polega na tym, że metody dopisują wyniki do przekazanego akumulatora, zamiast zwracać fragmenty do sklejenia. Właścicielem kolekcji jest wywołujący, trzeba ustalić, czy metoda czyści, czy dopisuje, a wynik częściowy po wyjątku jest częścią kontraktu. Dobry akumulator ma wąski typ, a nie ogólną mutowalną kolekcję.

**Efekt:** Separator i format wyniku są w jednym miejscu, a metody pomocnicze mogą tylko dopisać ostrzeżenie. Treść, kolejność i separator ostrzeżeń są dokładnie takie jak w Start.

**Różnica względem Javy:** brak istotnych. E-mail jest `string?`, `isBlank()` to `string.IsNullOrWhiteSpace`, `addAll` w kroku 1 to `AddRange`, a obcięcie separatora w Start to zakres `warnings[..^2]`.

### Co widzimy

`ReservationValidator.Validate` skleja ostrzeżenia w `string`: każda metoda pomocnicza zwraca fragment zakończony `"; "`, a na końcu obcinamy dwa znaki. Łatwo zgubić separator.

```csharp
warnings += CheckEmail(draft.Email);
warnings += CheckSeats(draft.Seats);
...
return warnings.Length == 0 ? "OK" : warnings[..^2];
```

Test sprawdza treść, kolejność i separator, w tym duplikaty miejsc zgłaszane jeden raz.

### Krok 1: lista zamiast sklejania

**Zmiany:**

1. Zmień typ zwracany `CheckEmail` i `CheckSeats` na `IReadOnlyList<string>`: fragmenty bez separatora, puste przypadki zwracają `[]`, a `CheckSeats` zbiera wyniki do lokalnej `List<string>`.
2. W `Validate` zamień `string warnings` na `List<string>`, a sklejanie `+=` na `AddRange(...)`; warunek czasu seansu dopisuje przez `warnings.Add(...)` (już bez `"; "`).
3. Wynik złóż raz, na końcu: `warnings.Count == 0 ? "OK" : string.Join("; ", warnings)`.

**Przed:**

```csharp
public string Validate(ReservationDraft draft)
{
    var warnings = "";
    warnings += CheckEmail(draft.Email);
    warnings += CheckSeats(draft.Seats);
    if (draft.Now >= draft.ShowStart)
    {
        warnings += "seans juz sie rozpoczal; ";
    }
    return warnings.Length == 0 ? "OK" : warnings[..^2];
}

private static string CheckEmail(string? email)
{
    if (string.IsNullOrWhiteSpace(email))
    {
        return "brak e-maila; ";
    }
    if (!email.Contains('@'))
    {
        return "niepoprawny e-mail: " + email + "; ";
    }
    return "";
}

private static string CheckSeats(IReadOnlyList<string> seats)
{
    if (seats.Count == 0)
    {
        return "brak miejsc; ";
    }
    var result = "";
    var seen = new HashSet<string>();
    var reported = new HashSet<string>();
    foreach (var seat in seats)
    {
        if (!seen.Add(seat) && reported.Add(seat))
        {
            result += "miejsce " + seat + " zdublowane; ";
        }
    }
    if (seats.Count >= 10)
    {
        result += "grupa 10+: zastosuj rabat grupowy; ";
    }
    return result;
}
```

**Po:**

```csharp
public string Validate(ReservationDraft draft)
{
    var warnings = new List<string>();
    warnings.AddRange(CheckEmail(draft.Email));
    warnings.AddRange(CheckSeats(draft.Seats));
    if (draft.Now >= draft.ShowStart)
    {
        warnings.Add("seans juz sie rozpoczal");
    }
    return warnings.Count == 0 ? "OK" : string.Join("; ", warnings);
}

private static IReadOnlyList<string> CheckEmail(string? email)
{
    if (string.IsNullOrWhiteSpace(email))
    {
        return ["brak e-maila"];
    }
    if (!email.Contains('@'))
    {
        return ["niepoprawny e-mail: " + email];
    }
    return [];
}

private static IReadOnlyList<string> CheckSeats(IReadOnlyList<string> seats)
{
    if (seats.Count == 0)
    {
        return ["brak miejsc"];
    }
    var result = new List<string>();
    var seen = new HashSet<string>();
    var reported = new HashSet<string>();
    foreach (var seat in seats)
    {
        if (!seen.Add(seat) && reported.Add(seat))
        {
            result.Add("miejsce " + seat + " zdublowane");
        }
    }
    if (seats.Count >= 10)
    {
        result.Add("grupa 10+: zastosuj rabat grupowy");
    }
    return result;
}
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s18` - zielone.
**Co powiedzieć:** separator dokłada teraz jedno miejsce. Metody wciąż tworzą własne listy.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s18 0 1`

### Krok 2: Collecting Parameter

**Zmiany:**

1. Zmień sygnatury metod pomocniczych (zmiana sygnatury): dodaj parametr `List<string> warnings`, typ zwracany na `void`, a każde `return [...]` zamień na `warnings.Add(...)` (w `CheckEmail` drugi warunek jako `else if`, w `CheckSeats` po "brak miejsc" wczesny `return`).
2. Warunek czasu seansu wydziel do metody `CheckShowTime(draft, warnings)` (wyodrębnienie metody).
3. W `Validate` zostają: utworzenie listy, trzy wywołania `Check...` i `string.Join` na końcu.

**Przed:**

```csharp
var warnings = new List<string>();
warnings.AddRange(CheckEmail(draft.Email));
warnings.AddRange(CheckSeats(draft.Seats));
if (draft.Now >= draft.ShowStart)
{
    warnings.Add("seans juz sie rozpoczal");
}
return warnings.Count == 0 ? "OK" : string.Join("; ", warnings);
```

**Po:**

```csharp
public string Validate(ReservationDraft draft)
{
    var warnings = new List<string>();
    CheckEmail(draft.Email, warnings);
    CheckSeats(draft.Seats, warnings);
    CheckShowTime(draft, warnings);
    return warnings.Count == 0 ? "OK" : string.Join("; ", warnings);
}

private static void CheckEmail(string? email, List<string> warnings)
{
    if (string.IsNullOrWhiteSpace(email))
    {
        warnings.Add("brak e-maila");
    }
    else if (!email.Contains('@'))
    {
        warnings.Add("niepoprawny e-mail: " + email);
    }
}

private static void CheckSeats(IReadOnlyList<string> seats, List<string> warnings)
{
    if (seats.Count == 0)
    {
        warnings.Add("brak miejsc");
        return;
    }
    var seen = new HashSet<string>();
    var reported = new HashSet<string>();
    foreach (var seat in seats)
    {
        if (!seen.Add(seat) && reported.Add(seat))
        {
            warnings.Add("miejsce " + seat + " zdublowane");
        }
    }
    if (seats.Count >= 10)
    {
        warnings.Add("grupa 10+: zastosuj rabat grupowy");
    }
}

private static void CheckShowTime(ReservationDraft draft, List<string> warnings)
{
    if (draft.Now >= draft.ShowStart)
    {
        warnings.Add("seans juz sie rozpoczal");
    }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** metody dopisują do przekazanego akumulatora. Właścicielem kolekcji jest `Validate` - tworzy ją i decyduje o formacie.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s18 1 2`

### Krok 3: wąski typ parametru

**Zmiany:**

1. Utwórz nowy plik `Warnings.cs`: klasa z prywatną listą `_items`, metodą `Add(string)` i metodą `Summary()` zwracającą `"OK"` albo `string.Join("; ", _items)`.
2. W `Validate` zamień `new List<string>()` na `new Warnings()`; kompilator wskaże wszystkie metody `Check...`, w których typ parametru trzeba zmienić z `List<string>` na `Warnings`.
3. Na końcu `Validate` zwróć `warnings.Summary()` - format wyniku przenosi się do `Warnings`.

**Przed:**

```csharp
public string Validate(ReservationDraft draft)
{
    var warnings = new List<string>();
    CheckEmail(draft.Email, warnings);
    CheckSeats(draft.Seats, warnings);
    CheckShowTime(draft, warnings);
    return warnings.Count == 0 ? "OK" : string.Join("; ", warnings);
}
```

**Po (`Warnings.cs`, nowy plik):**

```csharp
public sealed class Warnings
{
    private readonly List<string> _items = [];

    public void Add(string warning)
    {
        _items.Add(warning);
    }

    public string Summary()
    {
        return _items.Count == 0 ? "OK" : string.Join("; ", _items);
    }
}
```

**Po (`ReservationValidator.cs`, metoda `Validate`):**

```csharp
public string Validate(ReservationDraft draft)
{
    var warnings = new Warnings();
    CheckEmail(draft.Email, warnings);
    CheckSeats(draft.Seats, warnings);
    CheckShowTime(draft, warnings);
    return warnings.Summary();
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** metoda pomocnicza może tylko dopisać - nie wyczyści ani nie przestawi cudzych ostrzeżeń.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s18 2 3`

### Rozwiązanie i uzasadnienie

Każda reguła to metoda `Check...(..., Warnings)`, format wyniku w jednym miejscu, akumulator o wąskim API.

### Pułapki

- Ogólny mutowalny słownik jako parametr zbierający - ukrywa, kto co zapisuje.
- Niejasne, czy metoda czyści akumulator, czy dopisuje.
- Wyjątek w połowie zbierania zostawia wynik częściowy - to część kontraktu, trzeba go ustalić.

### Pytanie do sali

Czy `Warnings` powinno pozwalać na poziomy (błąd kontra ostrzeżenie)? Jak to zmieni kontrakt?

## Scena s19. Visitor i macierz zmian - pozycje zamówienia

**Temat ze slajdów:** 6.15. Odwiedzający albo hierarchia `sealed` i `switch`
**Namespace:** `Training.Workshop.M6.S19Visitor` · **Test:** `scripts/warsztat.sh --lang cs test m6/s19` (`S19EquivalenceTest`, `S19SolutionTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `ReceiptPrinter` ma trzy operacje na pozycjach zamówienia, każda z łańcuchem testów `is` zakończonym wyjątkiem w runtime. Zamieniamy je na klasyczne Visitory, a potem pokazujemy alternatywę C#: switch expression po typach z wzorcami pozycyjnymi - i jej granice.

**Zasada:** Visitor przenosi operacje na strukturze do osobnych klas, a element wybiera właściwą metodę przez double dispatch. Macierz zmian mówi, kiedy go stosować: nowa operacja jest tania, nowy rodzaj elementu wymaga zmiany wszystkich Visitorów. W Javie 25 tę samą kontrolę kompilatora daje wyczerpujący `switch` po `sealed`; C# nie ma zamkniętych hierarchii, więc switch po typach wymaga ramienia `_`, a nowy rodzaj pozycji wychodzi dopiero w runtime - w C# argument za Visitorem jest mocniejszy.

**Efekt:** W kodzie nie ma łańcuchów `is`. W wersji z Visitorem pozycja bez obsługi to błąd kompilacji zamiast awarii na kasie, w wersji ze switch expression - `UnreachableException` z nazwą typu. Obie formy są poprawne - wybór zależy od tego, czy częściej dochodzą operacje, czy rodzaje pozycji, i od tego, ile kontroli kompilatora potrzebujemy.

**Różnica względem Javy:** krok 3 w Javie to `sealed interface` + wyczerpujący `switch` bez `default`, w którym kompilator pilnuje nowych typów. C# 14 nie ma zamkniętych hierarchii ani sprawdzania wyczerpania dla wzorców typów - switch expression bez `_` daje ostrzeżenie CS8509 (przy `TreatWarningsAsErrors` błąd). Krok 3 w porcie to więc switch expression po typach (w linii paragonu wzorce pozycyjne, odpowiednik record patterns) z ramieniem `_ => throw new UnreachableException(...)`, a `IOrderItem` jest zwykłym interfejsem znacznikowym. Test Javy `newOperationIsANewSwitchInJava25` nazywa się `NewOperationIsANewSwitchExpression`. Generyczne `accept` to `TResult Accept<TResult>(IOrderItemVisitor<TResult> visitor)`, a interfejs Visitora jest kowariantny (`out TResult`).

### Co widzimy

Pozycje zamówienia: bilet (VAT 8%), produkt baru (VAT 23%), voucher (pomniejsza kwotę, bez VAT). `ReceiptPrinter` ma trzy operacje - linia paragonu, kwota, VAT - każda z łańcuchem `is` zakończonym wyjątkiem w runtime. Nowy rodzaj pozycji kompiluje się bez błędu i wybucha na kasie.

```csharp
if (item is TicketItem ticket)
{
    return VatOf(ticket.Price, 8);
}
else if (item is SnackItem snack)
{
    return VatOf(snack.Price, 23);
}
else if (item is VoucherItem)
{
    return Money.Zero;
}
throw new ArgumentException("unknown item: " + item);
```

### Krok 1: Accept + pierwszy Visitor

**Zmiany:**

1. Utwórz nowy plik `IOrderItemVisitor.cs`: kowariantny interfejs `IOrderItemVisitor<out TResult>` z metodami `VisitTicket`, `VisitSnack`, `VisitVoucher`.
2. W `IOrderItem` dodaj metodę `TResult Accept<TResult>(IOrderItemVisitor<TResult> visitor)`; każdy rekord pozycji implementuje ją jednym wywołaniem swojej metody, np. `visitor.VisitTicket(this)`.
3. Operację "linia paragonu" przenieś z `ReceiptPrinter.Line` do nowej klasy `ReceiptLineVisitor : IOrderItemVisitor<string>` - po jednej gałęzi `is` na metodę `Visit...`. W `Print` zamień `Line(item)` na `item.Accept(_lines)` (pole `private readonly ReceiptLineVisitor _lines = new();`), metodę `Line` usuń. Kwota i VAT zostają na `is`.

**Przed (`ReceiptPrinter.cs`):**

```csharp
private static string Line(IOrderItem item)
{
    if (item is TicketItem ticket)
    {
        return "Bilet " + ticket.Title + " " + ticket.Format + " " + ticket.Price;
    }
    else if (item is SnackItem snack)
    {
        return snack.Name + " " + snack.Price;
    }
    else if (item is VoucherItem voucher)
    {
        return "Voucher " + voucher.Code + " -" + voucher.Value;
    }
    throw new ArgumentException("unknown item: " + item);
}
```

**Po (`IOrderItemVisitor.cs`, nowy plik):**

```csharp
/// <summary>Klasyczny Visitor - jedna metoda na rodzaj pozycji; brak metody = błąd kompilacji.</summary>
public interface IOrderItemVisitor<out TResult>
{
    TResult VisitTicket(TicketItem ticket);

    TResult VisitSnack(SnackItem snack);

    TResult VisitVoucher(VoucherItem voucher);
}
```

**Po (`ReceiptLineVisitor.cs`, nowy plik):**

```csharp
public sealed class ReceiptLineVisitor : IOrderItemVisitor<string>
{
    public string VisitTicket(TicketItem ticket)
    {
        return "Bilet " + ticket.Title + " " + ticket.Format + " " + ticket.Price;
    }

    public string VisitSnack(SnackItem snack)
    {
        return snack.Name + " " + snack.Price;
    }

    public string VisitVoucher(VoucherItem voucher)
    {
        return "Voucher " + voucher.Code + " -" + voucher.Value;
    }
}
```

**Po (`TicketItem.cs`; analogicznie `SnackItem.cs` z `VisitSnack` i `VoucherItem.cs` z `VisitVoucher`):**

```csharp
public sealed record TicketItem(string Title, string Format, Money Price) : IOrderItem
{
    public TResult Accept<TResult>(IOrderItemVisitor<TResult> visitor)
    {
        return visitor.VisitTicket(this);
    }
}
```

**Po (`ReceiptPrinter.cs`, w pętli `Print`):**

```csharp
text.Append(item.Accept(_lines)).Append('\n');
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s19` - zielone.
**Co powiedzieć:** double dispatch - element wybiera metodę odwiedzającego. Brak metody dla typu to błąd kompilacji.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s19 0 1`

### Krok 2: pozostałe operacje jako Visitory

**Zmiany:**

1. Tak samo przenieś `Amount` do nowej klasy `AmountVisitor : IOrderItemVisitor<Money>`, a `Vat` (razem z pomocniczym `VatOf`) do `VatVisitor : IOrderItemVisitor<Money>`.
2. W `ReceiptPrinter` dodaj pola `_amounts` i `_vats`; w pętli `Print` zamień wywołania na `item.Accept(_amounts)` i `item.Accept(_vats)`.
3. Usuń z `ReceiptPrinter` metody `Amount`, `Vat` i `VatOf` - znikają ostatnie łańcuchy `is`.

**Przed (`ReceiptPrinter.cs`):**

```csharp
private static Money Amount(IOrderItem item)
{
    if (item is TicketItem ticket)
    {
        return ticket.Price;
    }
    else if (item is SnackItem snack)
    {
        return snack.Price;
    }
    else if (item is VoucherItem voucher)
    {
        return Money.Zero.Minus(voucher.Value);
    }
    throw new ArgumentException("unknown item: " + item);
}
```

**Po (`AmountVisitor.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed class AmountVisitor : IOrderItemVisitor<Money>
{
    public Money VisitTicket(TicketItem ticket)
    {
        return ticket.Price;
    }

    public Money VisitSnack(SnackItem snack)
    {
        return snack.Price;
    }

    public Money VisitVoucher(VoucherItem voucher)
    {
        return Money.Zero.Minus(voucher.Value);
    }
}
```

**Po (`VatVisitor.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed class VatVisitor : IOrderItemVisitor<Money>
{
    public Money VisitTicket(TicketItem ticket)
    {
        return VatOf(ticket.Price, 8);
    }

    public Money VisitSnack(SnackItem snack)
    {
        return VatOf(snack.Price, 23);
    }

    public Money VisitVoucher(VoucherItem voucher)
    {
        return Money.Zero;
    }

    /// <summary>VAT zawarty w cenie brutto: brutto * stawka / (100 + stawka).</summary>
    private static Money VatOf(Money gross, int rate)
    {
        return new Money(Math.Round(gross.Amount * rate / (100 + rate), 2, MidpointRounding.AwayFromZero));
    }
}
```

**Po (`ReceiptPrinter.cs`):**

```csharp
private readonly ReceiptLineVisitor _lines = new();
private readonly AmountVisitor _amounts = new();
private readonly VatVisitor _vats = new();
...
total = total.Plus(item.Accept(_amounts));
vat = vat.Plus(item.Accept(_vats));
```

**Uruchom:** test zielony; `S19SolutionTest.NewOperationIsANewVisitor` dodaje operację "grupa VAT" jako nowy Visitor.
**Co powiedzieć:** macierz zmian: nowa operacja - nowa klasa, tanio; nowy rodzaj pozycji - zmiana interfejsu i **wszystkich** Visitorów. W C# to jedyna z form tej sceny, w której kompilator pilnuje kompletności.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s19 1 2`

### Krok 3: alternatywa C# - switch expression po typach

**Zmiany:**

1. Usuń pliki `IOrderItemVisitor.cs`, `ReceiptLineVisitor.cs`, `AmountVisitor.cs` i `VatVisitor.cs`; z `IOrderItem` i rekordów pozycji usuń `Accept` - interfejs znów jest pustym znacznikiem.
2. W `ReceiptPrinter` zapisz operacje jako metody `internal static` `Line`, `Amount` i `Vat` ze switch expression po typach; w `Line` użyj wzorców pozycyjnych, np. `TicketItem(var title, var format, var price) => ...`. Pomocnicze `VatOf` wraca do `ReceiptPrinter` (bez zmian treści). Pętla `Print` woła znów `Line(item)`, `Amount(item)` i `Vat(item)`, a pola `_lines`, `_amounts`, `_vats` znikają.
3. Każdy switch kończy ramię `_ => throw new UnreachableException("unknown item: " + item)` (dojdzie `using System.Diagnostics;`).

**Przed (`ReceiptPrinter.cs`):**

```csharp
private readonly ReceiptLineVisitor _lines = new();
private readonly AmountVisitor _amounts = new();
private readonly VatVisitor _vats = new();
...
foreach (var item in items)
{
    text.Append(item.Accept(_lines)).Append('\n');
    total = total.Plus(item.Accept(_amounts));
    vat = vat.Plus(item.Accept(_vats));
}
```

**Po (`ReceiptPrinter.cs`):**

```csharp
foreach (var item in items)
{
    text.Append(Line(item)).Append('\n');
    total = total.Plus(Amount(item));
    vat = vat.Plus(Vat(item));
}
...
internal static string Line(IOrderItem item) => item switch
{
    TicketItem(var title, var format, var price) => "Bilet " + title + " " + format + " " + price,
    SnackItem(var name, var price) => name + " " + price,
    VoucherItem(var code, var value) => "Voucher " + code + " -" + value,
    _ => throw new UnreachableException("unknown item: " + item),
};

internal static Money Amount(IOrderItem item) => item switch
{
    TicketItem ticket => ticket.Price,
    SnackItem snack => snack.Price,
    VoucherItem voucher => Money.Zero.Minus(voucher.Value),
    _ => throw new UnreachableException("unknown item: " + item),
};

internal static Money Vat(IOrderItem item) => item switch
{
    TicketItem ticket => VatOf(ticket.Price, 8),
    SnackItem snack => VatOf(snack.Price, 23),
    VoucherItem => Money.Zero,
    _ => throw new UnreachableException("unknown item: " + item),
};
```

**Uruchom:** test zielony.
**Co powiedzieć:** każda operacja w jednym miejscu, bez ceremonii `Accept/Visit`, ale **bez** kontroli kompilatora: nowy rodzaj pozycji skompiluje się i wyjdzie jako `UnreachableException` na kasie. W Javie 25 ta forma daje tę samą kontrolę co Visitor, w C# - nie. Visitor ma w C# sens zawsze, gdy nowe rodzaje mają psuć kompilację, a także gdy odwiedzający ma stan i logikę przejścia struktury.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s19 2 3`

### Rozwiązanie i uzasadnienie

Dwie poprawne formy docelowe: klasyczny Visitor (`Step2`) i switch expression po typach (`Step3`). Macierz zmian:

| Częsta zmiana | Naturalniejszy kierunek |
| --- | --- |
| nowe operacje, stabilne rodzaje pozycji | Visitor (w C# jedyna forma z kontrolą kompilatora) albo switch expression po typach |
| nowe rodzaje pozycji, stabilne operacje | metody polimorficzne w pozycjach |
| jedna prosta akumulacja | Collecting Parameter (scena s18) |

### Pułapki

- Ramię `_`, które po cichu zwraca wartość domyślną zamiast rzucać `UnreachableException` - nowy typ pozycji przejdzie niezauważony.
- VAT zaokrąglany per pozycja kontra od sumy - różne wyniki, trzeba zachować sposób ze Start.
- Visitor dla hierarchii, do której ciągle dochodzą typy - każdy nowy typ dotyka wszystkich Visitorów.

### Pytanie do sali

Dochodzi pozycja "karta podarunkowa" i operacja "eksport do księgowości". Która forma przyjmie te zmiany taniej?

## Scena s20. Mapa decyzji - jedna tabela, dwie struktury docelowe

**Temat ze slajdów:** 6. Najpierw rodzaj zmienności, potem wzorzec
**Namespace:** `Training.Workshop.M6.S20DecisionMap` · **Test:** `scripts/warsztat.sh --lang cs test m6/s20` (`S20EquivalenceTest`, `S20SolutionTest`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `ShowPricing` ma tabelę cen 3x3 wpisaną w zagnieżdżone warunki, w których splecione są format i reguła dnia. Najpierw rozplatamy dwie osie, a potem z tego samego punktu budujemy dwie alternatywy: Strategy dla reguły dnia albo typ formatu z zachowaniem.

**Zasada:** Wzorzec wybieramy według rodzaju zmienności, a nie kształtu kodu - ten sam `switch` może sygnalizować różne problemy. Pytamy, która oś zmienia się częściej, i tam budujemy punkt rozszerzenia. Gdy tego nie wiemy, zostajemy przy prostej strukturze bez nowych typów.

**Efekt:** Obie ścieżki są behawioralnie równoważne, a różnią się kosztem przyszłej zmiany: A tanio przyjmuje nowe akcje dniowe, B nowe formaty. Reguła zależna od obu osi naraz łamie założenie niezależności i wtedy tabela może być lepsza niż wzorzec.

**Różnica względem Javy:** `@FunctionalInterface DayPolicy` to delegat `DayPolicy(Money basePrice)` - Strategy jako delegat; stałe `DayPolicies.CheapTuesday`, `Weekend`, `Regular` to lambdy jak w Javie, a kalendarz to `Func<DayOfWeek, DayPolicy>`. `enum Format` z polami i zachowaniem to `sealed class Format` z instancjami statycznymi `TwoD`, `ThreeD`, `Imax` i prywatnym konstruktorem (enum C# nie ma pól ani metod). `DayOfWeek` pochodzi z `System` (wartości PascalCase), a test parsuje wejście "MONDAY 2D" przez `Enum.Parse<DayOfWeek>(..., ignoreCase: true)`, więc oczekiwane teksty są identyczne jak w Javie.

### Co widzimy

`ShowPricing.Price(day, format)` ma tabelę cen 3x3 wpisaną w zagnieżdżone warunki. Dwie osie zmienności - format i reguła dnia ("tani wtorek" -30%, weekend +2.00) - są splecione.

```csharp
if (format == "2D")
{
    return Money.Of(day == DayOfWeek.Tuesday ? "17.50" : weekend ? "27.00" : "25.00");
}
else if (format == "3D")
{
    return Money.Of(day == DayOfWeek.Tuesday ? "22.40" : weekend ? "34.00" : "32.00");
} ...
```

Ta scena ma **dwie ścieżki**: krok 1 jest wspólny, krok 2 to ścieżka A (Strategy dla reguły dnia), krok 3 to ścieżka B (typ formatu z zachowaniem) - budowana od kroku 1, nie od kroku 2. Test równoważności sprawdza pełną tabelę dla obu ścieżek.

### Krok 1: rozplecenie osi (wspólny)

**Zmiany:**

1. Zauważ, że tabela to dwie niezależne reguły. Wydziel z `Price` metodę `BasePrice(format)` (wyodrębnienie metody) jako switch expression po formacie: trzy ceny bazowe i ten sam wyjątek dla nieznanego formatu.
2. Wydziel metodę `AdjustForDay(day, basePrice)` jako switch expression po dniu: wtorek to `basePrice.Minus(basePrice.Percent(30))`, sobota lub niedziela `basePrice.Plus(Money.Of("2.00"))`, reszta bez korekty.
3. `Price` staje się złożeniem obu metod; lokalna zmienna `weekend` znika.

**Przed:**

```csharp
var weekend = day == DayOfWeek.Saturday || day == DayOfWeek.Sunday;
if (format == "2D")
{
    return Money.Of(day == DayOfWeek.Tuesday ? "17.50" : weekend ? "27.00" : "25.00");
}
else if (format == "3D")
{
    return Money.Of(day == DayOfWeek.Tuesday ? "22.40" : weekend ? "34.00" : "32.00");
}
else if (format == "IMAX")
{
    return Money.Of(day == DayOfWeek.Tuesday ? "28.00" : weekend ? "42.00" : "40.00");
}
throw new ArgumentException("unknown format: " + format);
```

**Po:**

```csharp
public Money Price(DayOfWeek day, string format)
{
    return AdjustForDay(day, BasePrice(format));
}

private static Money BasePrice(string format) => format switch
{
    "2D" => Money.Of("25.00"),
    "3D" => Money.Of("32.00"),
    "IMAX" => Money.Of("40.00"),
    _ => throw new ArgumentException("unknown format: " + format),
};

private static Money AdjustForDay(DayOfWeek day, Money basePrice) => day switch
{
    DayOfWeek.Tuesday => basePrice.Minus(basePrice.Percent(30)),
    DayOfWeek.Saturday or DayOfWeek.Sunday => basePrice.Plus(Money.Of("2.00")),
    _ => basePrice,
};
```

**Uruchom:** `scripts/warsztat.sh --lang cs test m6/s20` - zielone (9 cen i nieznany format).
**Co powiedzieć:** to jest moment decyzji. Ten sam `switch` może sygnalizować różne problemy - pytamy, **która oś zmienia się częściej**.
**Snapshot:** `Step1/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s20 0 1`

### Krok 2: ścieżka A - zmienia się reguła dnia (Strategy)

**Zmiany:**

1. Utwórz nowy plik `DayPolicy.cs`: delegat `public delegate Money DayPolicy(Money basePrice)` - Strategy w formie delegata.
2. Utwórz nowy plik `DayPolicies.cs`: statyczna klasa ze stałymi `CheapTuesday`, `Weekend`, `Regular` (lambdy z logiką przeniesioną z `AdjustForDay`) i kalendarzem `Standard(DayOfWeek)`, który dla dnia zwraca politykę.
3. W `ShowPricing` dodaj pole `Func<DayOfWeek, DayPolicy> _calendar` i konstruktor przyjmujący kalendarz ze strażnikiem `ArgumentNullException.ThrowIfNull` (bezargumentowy deleguje `: this(DayPolicies.Standard)`); `Price` woła `_calendar(day)(BasePrice(format))`, metoda `AdjustForDay` znika. Format zostaje prostym `switch`.

**Przed:**

```csharp
public Money Price(DayOfWeek day, string format)
{
    return AdjustForDay(day, BasePrice(format));
}
...
private static Money AdjustForDay(DayOfWeek day, Money basePrice) => day switch
{
    DayOfWeek.Tuesday => basePrice.Minus(basePrice.Percent(30)),
    DayOfWeek.Saturday or DayOfWeek.Sunday => basePrice.Plus(Money.Of("2.00")),
    _ => basePrice,
};
```

**Po (`DayPolicy.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

/// <summary>Korekta ceny za dzień jako wymienny algorytm - Strategy (delegat).</summary>
public delegate Money DayPolicy(Money basePrice);
```

**Po (`DayPolicies.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public static class DayPolicies
{
    public static readonly DayPolicy CheapTuesday = basePrice => basePrice.Minus(basePrice.Percent(30));
    public static readonly DayPolicy Weekend = basePrice => basePrice.Plus(Money.Of("2.00"));
    public static readonly DayPolicy Regular = basePrice => basePrice;

    public static DayPolicy Standard(DayOfWeek day) => day switch
    {
        DayOfWeek.Tuesday => CheapTuesday,
        DayOfWeek.Saturday or DayOfWeek.Sunday => Weekend,
        _ => Regular,
    };
}
```

**Po (`ShowPricing.cs`):**

```csharp
private readonly Func<DayOfWeek, DayPolicy> _calendar;

public ShowPricing()
    : this(DayPolicies.Standard)
{
}

public ShowPricing(Func<DayOfWeek, DayPolicy> calendar)
{
    ArgumentNullException.ThrowIfNull(calendar);
    _calendar = calendar;
}

public Money Price(DayOfWeek day, string format)
{
    return _calendar(day)(BasePrice(format));
}
```

**Uruchom:** test zielony; `PathAMakesANewDayCampaignCheap` dodaje "środę seniora" bez dotykania formatów.
**Co powiedzieć:** wybierz tę ścieżkę, gdy marketing co miesiąc zmienia akcje dniowe, a formaty są stabilne. Zestaw polityk jest otwarty i wstrzykiwany. Tu delegat jest naturalniejszy niż interfejs z s01: polityka to jedna funkcja bez nazwanych wariantów w konfiguracji.
**Snapshot:** `Step2/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s20 1 2`

### Krok 3: ścieżka B - zmienia się zestaw formatów (typ z zachowaniem)

**Zmiany:**

1. Alternatywa budowana od kroku 1, nie od kroku 2. Utwórz nowy plik `Format.cs`: `sealed class Format` z prywatnym konstruktorem, instancjami statycznymi `TwoD`, `ThreeD`, `Imax` (kod i cena bazowa z `BasePrice`) oraz listą `Values`.
2. W `Format` dodaj `Of(code)` przeszukujące `Values` i rzucające ten sam `ArgumentException` dla nieznanego kodu oraz metodę `PriceOn(day)` ze switch expression z regułą dnia (logika z `AdjustForDay`).
3. `ShowPricing.Price` deleguje do `Format.Of(format).PriceOn(day)`; metody `BasePrice` i `AdjustForDay` znikają z `ShowPricing`.

**Przed:**

```csharp
private static Money BasePrice(string format) => format switch
{
    "2D" => Money.Of("25.00"),
    "3D" => Money.Of("32.00"),
    "IMAX" => Money.Of("40.00"),
    _ => throw new ArgumentException("unknown format: " + format),
};

private static Money AdjustForDay(DayOfWeek day, Money basePrice) => day switch
{
    DayOfWeek.Tuesday => basePrice.Minus(basePrice.Percent(30)),
    DayOfWeek.Saturday or DayOfWeek.Sunday => basePrice.Plus(Money.Of("2.00")),
    _ => basePrice,
};
```

**Po (`Format.cs`, nowy plik):**

```csharp
using Training.Workshop.Shared;

public sealed class Format
{
    public static readonly Format TwoD = new("2D", "25.00");
    public static readonly Format ThreeD = new("3D", "32.00");
    public static readonly Format Imax = new("IMAX", "40.00");

    private static readonly IReadOnlyList<Format> Values = [TwoD, ThreeD, Imax];

    private readonly string _code;
    private readonly Money _basePrice;

    private Format(string code, string basePrice)
    {
        _code = code;
        _basePrice = Money.Of(basePrice);
    }

    public static Format Of(string code)
    {
        foreach (var format in Values)
        {
            if (format._code == code)
            {
                return format;
            }
        }
        throw new ArgumentException("unknown format: " + code);
    }

    public Money PriceOn(DayOfWeek day) => day switch
    {
        DayOfWeek.Tuesday => _basePrice.Minus(_basePrice.Percent(30)),
        DayOfWeek.Saturday or DayOfWeek.Sunday => _basePrice.Plus(Money.Of("2.00")),
        _ => _basePrice,
    };
}
```

**Po (`ShowPricing.cs`):**

```csharp
public Money Price(DayOfWeek day, string format)
{
    return Format.Of(format).PriceOn(day);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** wybierz tę ścieżkę, gdy dochodzą formaty (4DX, ScreenX) z własnymi wyjątkami od reguł, a kalendarz jest stabilny. Porównaj `scripts/warsztat.sh --lang cs diff m6/s20 1 3` z `diff m6/s20 1 2`.
**Snapshot:** `Step3/` · **Różnica:** `scripts/warsztat.sh --lang cs diff m6/s20 1 3` (alternatywa dla kroku 2; `diff 2 3` pokazuje zamianę ścieżki)

### Rozwiązanie i uzasadnienie

Kryterium wyboru: **rodzaj zmienności, nie kształt kodu**.

| Co zmienia się często | Struktura | Co jest tanie |
| --- | --- | --- |
| reguły dnia, kampanie, kalendarz | Strategy (ścieżka A) | nowa polityka, wymiana kalendarza w teście |
| formaty i ich wyjątki | typ z zachowaniem (ścieżka B) | nowy format w jednym miejscu |
| nic, tabela stabilna | krok 1 wystarczy | czytelność bez nowych typów |

Obie ścieżki są równoważne behawioralnie - test to potwierdza. Różnią się kosztem **przyszłej** zmiany. Gdy nie wiemy, która oś będzie się zmieniać, zostajemy na kroku 1.

### Pułapki

- Wybór wzorca "bo ładniej" bez historii zmian (git log, backlog) - zgadujemy przyszłość.
- Obie ścieżki naraz (Strategy dnia w typie formatu) - podwójna ceremonia dla dwóch stabilnych osi.
- Reguła zależna od obu osi naraz ("IMAX we wtorek bez zniżki") - łamie założenie niezależności z kroku 1; wtedy tabela może być lepsza niż wzorzec.

### Pytanie do sali

Biznes zapowiada "IMAX we wtorek bez zniżki". Która ścieżka przyjmie to łatwiej i dlaczego?

## Proponowana kolejność pokazu

**Ścieżka krótka (~75 min)** - po jednej scenie z każdej grupy slajdów, z naciskiem na kontrakt:

1. s20 mapa decyzji (12 min) - ustawia pytanie "jaki rodzaj zmienności?" na cały moduł.
2. s01 Strategy (12 min) - pułapka momentu wyboru.
3. s08 State (15 min) - tabela przejść przed hierarchią, kolejność efektów.
4. s07 Decorator (12 min) - kolejność jest kontraktem, granice przezroczystości.
5. s09 Observer (12 min, kroki 1-2, krok 3 omówić z `diff`) - fail-fast i rozszerzenie kontra refaktoryzacja.
6. s10 Implicit Tree (12 min) - test różnicowy i mapper.

**Ścieżka pełna (~4 h z przerwami)** - kolejność zgodna z agendą slajdów:

1. Strategy, polimorfizm, typ: s20 (wprowadzenie), s01, s02, s03.
2. Builder, Factory, Decorator: s04, s05, s06, s07.
3. State, Observer, Composite: s08, s09, s10.
4. Adapter, Command, Template Method: s14, s15, s16.
5. Jeden/wiele, Singleton: s12, s11, s17.
6. Collecting Parameter, Visitor, Extract Composite: s18, s19, s13.
7. Podsumowanie: wróć do s20 i poproś salę o przypisanie każdej sceny do wiersza mapy decyzji.

Sceny s11 i s13 (po 2 kroki) dobrze sprawdzają się jako samodzielna praca uczestników w parach, a s04 i s05 jako jeden blok "Factory" z porównaniem obu refaktoryzacji. W grupie C# warto dodatkowo zestawić s02, s11 i s19: wszystkie trzy pokazują, czego C# nie daje w miejscu `sealed interface` z Javy i czym to zastępujemy (konstruktor `private protected`, test refleksyjny, Visitor).

# Refaktoryzacja kodu legacy - warsztat CineLegacy w C#

Odpowiednik warsztatu Java z `src/main/java/pl/training/workshop/**` (oraz testów z `src/test/java/pl/training/workshop/**`) napisany w C# / .NET 10.

## Wymagania

- .NET SDK 10 (`dotnet --list-sdks`)

## Budowanie i testy

```bash
cd csharp
dotnet build
dotnet test
```

## Konwencje tłumaczenia Java → C#

- Nazwy klas, metod i testów zachowane (PascalCase); interfejsy z prefiksem `I` (np. `OrderRepository` → `IOrderRepository`), wartości enumów w PascalCase (w wydrukach zamieniane na wielkie litery, aby tekst był taki sam jak w Javie).
- `BigDecimal` → `decimal` z jawnym `MidpointRounding` (`HALF_UP` → `AwayFromZero`, `HALF_EVEN` → `ToEven`); formatowanie zawsze z `CultureInfo.InvariantCulture`.
- `Clock` → `TimeProvider` (w testach `FakeTimeProvider`), `LocalDate` → `DateOnly`, `Instant` → `DateTimeOffset`, `Duration` → `TimeSpan`.
- `Optional<T>` → `T?`; `Objects.requireNonNull` → `ArgumentNullException.ThrowIfNull`; `IllegalArgumentException`/`IllegalStateException`/`UnsupportedOperationException` → `ArgumentException`/`InvalidOperationException`/`NotSupportedException`.
- Tam, gdzie Java przekazuje lambdę jako implementację interfejsu, w C# użyto delegatów (`Action`/`Func`) albo małych klas prywatnych.
- `final` → `sealed` / metody niewirtualne; testy refleksyjne sprawdzają `IsSealed`/`IsVirtual`.

## Testy (JUnit → xUnit)

- `@Test` → `[Fact]`, `@ParameterizedTest` + `@MethodSource` → `[Theory]` + `[MemberData]`.
- Testy przechwytujące konsolę lub zmieniające kulturę (`ar-EG`, `tr-TR`) działają w kolekcji `Console` z wyłączonym zrównolegleniem (odpowiednik `@ResourceLock`).

## Warsztat CineLegacy (moduły 2-9)

Stary system kina (`Legacy/CinemaManager`) i krótkie sceny do pokazu na żywo i samodzielnej pracy: moduły `m2`-`m9`, po jednej scenie na temat ze slajdów.

| Java | C# | Testy |
|---|---|---|
| `pl.training.workshop.legacy`, `shared` | `src/Training.Workshop/Legacy`, `Shared` (`Training.Workshop.Legacy`, `...Shared`) | `tests/Training.Workshop.Tests/Legacy` (golden master wspólny z Javą: `src/test/resources/workshop/cinema-manager.approved.txt`) |
| `pl.training.workshop.m6.s08_state.start` | `src/Training.Workshop/M6/S08State/Start` (`Training.Workshop.M6.S08State.Start`) | `tests/Training.Workshop.Tests/M6/S08State/S08EquivalenceTest.cs` |
| `support/Scene` (JUnit `@TestFactory`) | `tests/Training.Workshop.Tests/Support/Scene.cs` (`[Theory]` + `[MemberData]`, jeden przypadek na parę "wariant: przypadek") | |

Każda scena ma katalog `Start` (kod wyjściowy) i `Step1..N` (snapshoty po kolejnych krokach, różni się tylko namespace). Pokaz prowadzi się tym samym skryptem co w Javie, z opcją języka:

```bash
scripts/warsztat.sh --lang cs list m6
scripts/warsztat.sh --lang cs test m6/s08      # dotnet test z filtrem na scenę
scripts/warsztat.sh --lang cs next m6/s08      # kolejny krok do Start (namespace przepisywany automatycznie)
scripts/warsztat.sh --lang cs reset m6/s08
```

Przewodnik z kodem przed i po: `src/main/resources/html/warsztat-csharp/`, źródła i zadania dla uczestników: `src/main/resources/md/warsztat-csharp/`. W systemie Windows zamiast `scripts/warsztat.sh` użyj `scripts\warsztat`.

Różnice względem Javy (szczegóły w przewodniku, akapity "Różnica względem Javy"):

- Wartości enumów w PascalCase także w oczekiwanych tekstach testów (np. `cannot pay in New`); tam, gdzie Java wypisuje nazwę wyjątku, test oczekuje nazwy wyjątku .NET.
- Testy dotykające statycznego stanu starego systemu działają w kolekcji `Legacy` (bez zrównoleglenia).
- Sceny zależne od mechanizmów Javy mają odpowiedniki .NET: `sealed`/`permits` -> konstruktor `private protected` i test Roslyn, bridge methods -> ręczny "most" w interfejsie niegenerycznym, zgodność binarna i serializacja -> kompilacja Roslyn w pamięci i `System.Text.Json`, codemod -> `CSharpSyntaxRewriter`, bramka kompilatora `-Xlint` (m8/s08) -> Roslyn z ostrzeżeniami jako błędami, bramka jakości (m8/s10) -> kompilacja i uruchomienie testów w pamięci przez Roslyn.
- Próbki kodu dla bramki jakości (m8/s10) są wyłączone z kompilacji projektu (`Compile Remove`), a scena m8/s08 ma własny `.editorconfig` wyciszający ostrzeżenia, które bramka ma wykrywać.
- Moduły w m9 leżą w jednym projekcie, więc `internal` nie chroni ich przed sobą nawzajem. Wnętrza są w przestrzeniach nazw `...Internal`, a granicy pilnuje test architektury. W prawdziwym systemie każdy moduł byłby osobnym projektem.
- Pokrycie kodu mierzy coverlet, a testy mutacyjne uruchamia Stryker.NET (odpowiedniki JaCoCo i PIT).

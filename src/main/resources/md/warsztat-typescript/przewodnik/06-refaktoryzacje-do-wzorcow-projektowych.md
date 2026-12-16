# Moduł 6. Refaktoryzacje do wzorców projektowych - warsztat CineLegacy (TypeScript): przewodnik prowadzącego

Dwadzieścia małych scen w domenie kina CineLegacy. Każda pokazuje jedną refaktoryzację do wzorca (albo od wzorca) ze slajdów modułu 6: od Strategy i State, przez Factory, Builder, Decorator i Observer, po rodzinę Composite, Visitor i mapę decyzji. Każda scena ma kod wyjściowy `start` z zapachem lub pułapką i gotowe snapshoty `stepN` po każdym ruchu, więc w dowolnym momencie można przeskoczyć do kolejnego kroku. Test równoważności (vitest) pilnuje, że wzorzec wprowadzamy bez zmiany obserwowalnego zachowania, a tam, gdzie zachowanie celowo się zmienia (moment wyboru strategii, nowy niezmiennik buildera), osobny test to dokumentuje.

Kod portu TypeScript leży w `typescript/src/workshop/m6/sNN_.../{start,step1,...}`, testy w `typescript/test/workshop/m6/sNN_.../`. Tam, gdzie TypeScript nie ma odpowiednika mechanizmu Javy (rekordy, `sealed`, `final`, enum z polami, przeciążenia konstruktorów), scena używa najbliższego idiomu TypeScriptu, a akapit **Różnica względem Javy** mówi, co i dlaczego wygląda inaczej.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh --lang ts list m6              # sceny i kroki modułu 6
scripts/warsztat.sh --lang ts test m6/s08          # testy jednej sceny
scripts/warsztat.sh --lang ts test m6              # wszystkie sceny modułu (473 testy)
scripts/warsztat.sh --lang ts diff m6/s08 1 2      # co zmienia krok 2 względem kroku 1 (0 = start)
scripts/warsztat.sh --lang ts diff m6/s08 1 2 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh --lang ts jump m6/s08 2        # kopiuje step2 do start (przeskok, gdy brakuje czasu)
scripts/warsztat.sh --lang ts next m6/s08          # następny krok do start + podsumowanie zmian
scripts/warsztat.sh next                           # kolejny krok tej samej sceny (język i scena zapamiętane)
scripts/warsztat.sh prev                           # krok wstecz
scripts/warsztat.sh status                         # który krok jest teraz w start
scripts/warsztat.sh --lang ts reset m6/s08         # przywraca start z repozytorium
```

- Zasada: **jeden krok - jeden test - jedno zdanie komentarza**. Po każdym ruchu w VS Code uruchamiamy test sceny (skrypt albo rozszerzenie Vitest); zielony pasek jest dowodem, że wzorzec nie zmienił kontraktu.
- **Test to nie kompilacja.** Vitest uruchamia kod bez sprawdzania typów, więc tam, gdzie scena opiera się na kontroli kompilatora (wyczerpujący `switch`, klasa bez `export`, brak `add` na liściu), uruchom też `npm run typecheck` w katalogu `typescript` albo patrz na podkreślenia w VS Code.
- **Krok po kroku bez numerów:** `scripts/warsztat.sh --lang ts next m6/sNN` wstawia do `start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `start`. Skrypt pamięta język i ostatnią scenę, więc potem wystarczy samo `next`. Ręczne zmiany w `start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- Pracujemy w katalogu `start`. Gdy coś pójdzie nie tak, `next` (albo `jump` do właściwego kroku), a po scenie `reset`.
- Test równoważności przechodzi przez `start` i wszystkie kroki. Jeśli uczestnicy pracują równolegle, to ten sam test jest ich kryterium ukończenia.
- Testy wołają sceny przez stabilne punkty wejścia (klient w rodzaju `PriceBoard`, `CancellationDesk`, `PaymentServices` albo zachowany konstruktor), dzięki czemu `jump` do dowolnego kroku przechodzi. Testy dokumentujące pułapkę samego `start` (s11, s17) po `jump` są pomijane (`context.skip(...)`, vitest pokazuje je jako "skipped") - to zamierzone.
- Refaktoryzacje w VS Code: zaznaczenie i ⌃⇧R (Refactor...) daje Extract to method / Extract to function / Extract to constant, F2 to Rename Symbol, ⌘. (Quick Fix) m.in. Implement interface i Add missing member, a Move to a new file / Move to file przenosi deklaracje najwyższego poziomu. Change Signature, Safe Delete, Push Members Down ani Extract Superclass nie ma - te ruchy robimy ręcznie, a listę miejsc do poprawy daje `npm run typecheck` (albo Find All References ⇧⌥F12).
- Motyw przewodni modułu: **najpierw kontrakt, potem diagram klas**. W każdej scenie zaczynamy od pytania "co jest obserwowalne?" (wyjątek, kolejność efektów, moment wyboru, format trwały).

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Katalog | Czas |
| --- | --- | --- | --- | --- |
| s01 | 6.1. Strategia (Replace Conditional Logic with Strategy): sygnał w kodzie | 3 | `m6/s01_strategy` | ~12 min |
| s02 | 6.2. Polimorfizm zamiast instrukcji warunkowej (Replace Conditional with Polymorphism) | 3 | `m6/s02_polymorphism` | ~12 min |
| s03 | 6.3. Klasa zamiast kodu typu (Replace Type Code with Class) | 3 | `m6/s03_typecode` | ~12 min |
| s04 | 6.5. Ukrycie klas za Fabryką (Encapsulate Classes with Factory) | 3 | `m6/s04_encapsulatefactory` | ~10 min |
| s05 | 6.5. Wyodrębnienie klasy fabryki (Extract Factory Class) | 3 | `m6/s05_extractfactory` | ~10 min |
| s06 | 6.4. Budowniczy dla struktury złożonej (Encapsulate Composite with Builder) | 3 | `m6/s06_builder` | ~12 min |
| s07 | 6.6. Dekorator dla dodatków (Move Embellishment to Decorator) | 3 | `m6/s07_decorator` | ~12 min |
| s08 | 6.7. Stan: wynik | 3 | `m6/s08_state` | ~15 min |
| s09 | 6.8. Obserwator (Replace Hard-coded Notifications with Observer) | 3 | `m6/s09_observer` | ~15 min |
| s10 | 6.9. Kompozyt zamiast ukrytego drzewa (Replace Implicit Tree with Composite) | 3 | `m6/s10_implicittree` | ~15 min |
| s11 | 6.9. Kompozyt przezroczysty czy bezpieczny | 2 | `m6/s11_safecomposite` | ~8 min |
| s12 | 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite) | 3 | `m6/s12_onemany` | ~10 min |
| s13 | 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite) | 2 | `m6/s13_extractcomposite` | ~8 min |
| s14 | 6.10. Adapter (Unify Interfaces with Adapter) | 3 | `m6/s14_adapter` | ~12 min |
| s15 | 6.11. Polecenie (Replace Conditional Dispatcher with Command) | 3 | `m6/s15_command` | ~12 min |
| s16 | 6.12. Metoda szablonowa (Apply Template Method) | 2 | `m6/s16_templatemethod` | ~8 min |
| s17 | 6.14. Ograniczenie liczby instancji (Limit Instantiation with Singleton); 6.14. Usunięcie Singletona (Inline Singleton) | 3 | `m6/s17_singleton` | ~10 min |
| s18 | 6.15. Parametr zbierający (Move Accumulation to Collecting Parameter) | 3 | `m6/s18_collectingparameter` | ~8 min |
| s19 | 6.15. Odwiedzający albo hierarchia `sealed` i `switch` | 3 | `m6/s19_visitor` | ~12 min |
| s20 | 6. Najpierw rodzaj zmienności, potem wzorzec | 3 | `m6/s20_decisionmap` | ~12 min |

Katalogi są względne wobec `typescript/src/workshop/`. Liczby domeny (ceny formatów, zniżki, VIP, okulary, opłata online, punkty lojalnościowe, zwroty, VAT) są wspólne dla całego warsztatu. Wartości spoza wspólnej listy (program "tydzień studenta" 50%, ubezpieczenie biletu 4.00, "tani wtorek" -30%, weekend +2.00, ceny premier i maratonów) są przykładowe i opisane w komentarzach TSDoc sceny.

## Scena s01. Replace Conditional Logic with Strategy - polityka zniżek

**Temat ze slajdów:** 6.1. Strategia (Replace Conditional Logic with Strategy): sygnał w kodzie
**Katalog:** `typescript/src/workshop/m6/s01_strategy` · **Test:** `scripts/warsztat.sh --lang ts test m6/s01` (`S01EquivalenceTest.test.ts`, `S01SolutionTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `TicketPricer` wybiera zniżkę łańcuchem `if` po nazwie programu kina, wymieszanym z walidacją ceny. Wprowadzamy interfejs `DiscountPolicy` najpierw jako strategię przejściową, przenosimy każdy program do osobnej klasy, a wybór programu trafia do `DiscountPrograms` i konstruktora.

**Zasada:** Strategy zamyka wymienne warianty tego samego obliczenia za wspólnym interfejsem, gdy wariant wybiera się niezależnie od klasy obiektu. Wspólna walidacja zostaje w kontekście, a strategie są bezstanowe. Samo `if` nie uzasadnia wzorca - przy prostym, stabilnym warunku interfejs pogarsza czytelność.

**Efekt:** Nowy program zniżek to nowa strategia (nawet literał obiektu) i jeden wpis w `switch`, bez zmiany `TicketPricer`. Zachowanie świadomie się zmienia: wybór w konstruktorze zamraża decyzję, więc nieznany program zgłasza się teraz przed ujemną ceną.

**Różnica względem Javy:** `@FunctionalInterface DiscountPolicy` to w TypeScripcie zwykły interfejs z jedną metodą `discount`, więc strategię "w locie" zapisujemy literałem obiektu `{ discount: (b, type) => ... }`, a nie gołą lambdą. Program w `PriceRequest` jest typu `string | null` (w Javie `null` w rekordzie).

### Co widzimy

`TicketPricer.price(base, ticketType, program)` wybiera algorytm zniżki łańcuchem `if` po nazwie programu skonfigurowanego w kinie (STANDARD, STUDENT_WEEK, PREMIERE). W tej samej metodzie jest walidacja ceny i programu. Algorytm jest wybierany niezależnie od klasy obiektu - to klasyczny kandydat na Strategy.

```typescript
if (program === 'PREMIERE') {
  discount = Money.ZERO;
} else if (program === 'STUDENT_WEEK' && ticketType === 'S') {
  discount = base.percent(50);
} else if (program === 'STANDARD' || program === 'STUDENT_WEEK') {
  let percent: number;
  switch (ticketType) {
    case 'N': percent = 0; break;
    case 'S': percent = 25; break;
    ...
  }
  discount = base.percent(percent);
} else {
  throw new IllegalArgumentError(`unknown program: ${program}`);
}
```

Klientem jest `PriceBoard.priceFor(request)` - przez niego woła test. Test równoważności to **tabela decyzji**: każda gałąź, typ nieznany, program nieznany i `null`. Zwróć uwagę na przypadek "PREMIERE nie sprawdza typu" - start przyjmuje typ `X` bez błędu i refaktoryzacja musi to zachować.

### Krok 1: Extract Interface + strategia przejściowa

**Zmiany:**

1. Utwórz nowy plik `DiscountPolicy.ts` z interfejsem `DiscountPolicy` i jedną metodą `discount(base: Money, ticketType: string): Money`.
2. W `TicketPricer` wyodrębnij cały łańcuch `if` z metody `price` do nowej metody `legacyDiscount` (Extract Method) z parametrami `base`, `ticketType`, `program` i wynikiem `Money`. Metoda nie używa `this`, więc oznacz ją `private static`; każda gałąź zwraca zniżkę zamiast przypisywać ją do zmiennej.
3. W `price` utwórz strategię przejściową jako literał obiektu typu `DiscountPolicy`, delegujący do `legacyDiscount`, i policz cenę przez `policy.discount(base, ticketType)`. W `TicketPricer.ts` dodaj import `import type { DiscountPolicy } from './DiscountPolicy.js';`.
4. `PriceBoard` bez zmian w kodzie (w snapshotach zmieniają się jeszcze tylko komentarze TSDoc opisujące krok - tak w całej scenie).

**Po (`DiscountPolicy.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';

/** Kontrakt strategii - wysokość zniżki dla ceny bazowej i typu biletu. */
export interface DiscountPolicy {
  discount(base: Money, ticketType: string): Money;
}
```

**Przed (`TicketPricer.ts`, metoda `price`):**

```typescript
price(base: Money, ticketType: string, program: string | null): Money {
  if (base.compareTo(Money.ZERO) < 0) {
    throw new IllegalArgumentError('base price must not be negative');
  }
  if (program === null) {
    throw new IllegalArgumentError('program must not be null');
  }
  let discount: Money;
  if (program === 'PREMIERE') {
    discount = Money.ZERO;
  } else if (program === 'STUDENT_WEEK' && ticketType === 'S') {
    discount = base.percent(50);
  } else if (program === 'STANDARD' || program === 'STUDENT_WEEK') {
    let percent: number;
    switch (ticketType) {
      case 'N': percent = 0; break;
      case 'S': percent = 25; break;
      case 'E': percent = 30; break;
      case 'C': percent = 40; break;
      default: throw new IllegalArgumentError(`unknown ticket type: ${ticketType}`);
    }
    discount = base.percent(percent);
  } else {
    throw new IllegalArgumentError(`unknown program: ${program}`);
  }
  return base.minus(discount);
}
```

**Po (`TicketPricer.ts`, metody `price` i `legacyDiscount`):**

```typescript
price(base: Money, ticketType: string, program: string | null): Money {
  if (base.compareTo(Money.ZERO) < 0) {
    throw new IllegalArgumentError('base price must not be negative');
  }
  if (program === null) {
    throw new IllegalArgumentError('program must not be null');
  }
  const policy: DiscountPolicy = { discount: (b, type) => TicketPricer.legacyDiscount(b, type, program) };
  return base.minus(policy.discount(base, ticketType));
}

private static legacyDiscount(base: Money, ticketType: string, program: string): Money {
  if (program === 'PREMIERE') {
    return Money.ZERO;
  } else if (program === 'STUDENT_WEEK' && ticketType === 'S') {
    return base.percent(50);
  } else if (program === 'STANDARD' || program === 'STUDENT_WEEK') {
    let percent: number;
    switch (ticketType) {
      case 'N': percent = 0; break;
      case 'S': percent = 25; break;
      case 'E': percent = 30; break;
      case 'C': percent = 40; break;
      default: throw new IllegalArgumentError(`unknown ticket type: ${ticketType}`);
    }
    return base.percent(percent);
  }
  throw new IllegalArgumentError(`unknown program: ${program}`);
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s01` - zielone.
**Co powiedzieć:** pierwszy commit jest mały i odwracalny: kontrakt strategii istnieje, ale deleguje do starego kodu. Nie zaczynamy od tworzenia wszystkich klas wzorca.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s01 0 1`

### Krok 2: przeniesienie gałęzi do strategii

**Zmiany:**

1. Utwórz klasę `StandardDiscount implements DiscountPolicy`; szkielet metody `discount` może dopisać edytor, ciało skopiuj z gałęzi STANDARD (`switch` po typie biletu). Uruchom test.
2. Tak samo utwórz `PremiereDiscount` (zwraca `Money.ZERO`, typu biletu nie sprawdza - jak w start). Test.
3. Utwórz `StudentWeekDiscount`: student dostaje 50%, pozostałych deleguje do `StandardDiscount` przekazanego w konstruktorze. Test.
4. Usuń `legacyDiscount`, a w jego miejsce dodaj `private static policyFor(program: string): DiscountPolicy` ze `switch` tworzącym strategię; `price` liczy `base.minus(TicketPricer.policyFor(program).discount(base, ticketType))` (walidacja `base` i `program === null` w `price` zostaje bez zmian). W `TicketPricer.ts` dodaj importy `PremiereDiscount`, `StandardDiscount` i `StudentWeekDiscount` z plików `./XxxDiscount.js`.

**Po (`StandardDiscount.ts`, nowy plik):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import type { Money } from '../../../shared/Money.js';
import type { DiscountPolicy } from './DiscountPolicy.js';

/** Gałąź STANDARD przeniesiona do strategii. Bezstanowa - można ją współdzielić. */
export class StandardDiscount implements DiscountPolicy {
  discount(base: Money, ticketType: string): Money {
    let percent: number;
    switch (ticketType) {
      case 'N': percent = 0; break;
      case 'S': percent = 25; break;
      case 'E': percent = 30; break;
      case 'C': percent = 40; break;
      default: throw new IllegalArgumentError(`unknown ticket type: ${ticketType}`);
    }
    return base.percent(percent);
  }
}
```

**Po (`PremiereDiscount.ts`, nowy plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { DiscountPolicy } from './DiscountPolicy.js';

/** Premiera - brak zniżek (typ biletu nie jest nawet sprawdzany, jak w start). */
export class PremiereDiscount implements DiscountPolicy {
  discount(_base: Money, _ticketType: string): Money {
    return Money.ZERO;
  }
}
```

**Po (`StudentWeekDiscount.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';
import type { DiscountPolicy } from './DiscountPolicy.js';

/** Tydzień studenta - student 50%, pozostali jak w programie standardowym. */
export class StudentWeekDiscount implements DiscountPolicy {
  constructor(private readonly fallback: DiscountPolicy) {}

  discount(base: Money, ticketType: string): Money {
    return ticketType === 'S' ? base.percent(50) : this.fallback.discount(base, ticketType);
  }
}
```

**Przed (`TicketPricer.ts`):**

```typescript
const policy: DiscountPolicy = { discount: (b, type) => TicketPricer.legacyDiscount(b, type, program) };
return base.minus(policy.discount(base, ticketType));
```

oraz cała metoda `legacyDiscount` z kroku 1.

**Po (`TicketPricer.ts`, koniec `price` i metoda `policyFor`):**

```typescript
return base.minus(TicketPricer.policyFor(program).discount(base, ticketType));
```

```typescript
private static policyFor(program: string): DiscountPolicy {
  switch (program) {
    case 'STANDARD': return new StandardDiscount();
    case 'STUDENT_WEEK': return new StudentWeekDiscount(new StandardDiscount());
    case 'PREMIERE': return new PremiereDiscount();
    default: throw new IllegalArgumentError(`unknown program: ${program}`);
  }
}
```

**Uruchom:** test po każdej przeniesionej gałęzi.
**Co powiedzieć:** walidacja zostaje w kontekście, strategie są bezstanowe. `switch` nie zniknął - przeniósł się w jedno miejsce wyboru, a to jest w porządku.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s01 1 2`

### Krok 3: wybór strategii w korzeniu kompozycji

**Zmiany:**

1. Utwórz klasę `DiscountPrograms` z prywatnym konstruktorem. Przenieś do niej `policyFor` jako `static forName(program)` (wytnij z `TicketPricer` i wklej - VS Code nie przenosi metod między klasami). Instancje strategii trzymaj w stałych `private static readonly` i zwracaj te same obiekty (strategie są bezstanowe, więc można je współdzielić). Sprawdzenie `null` programu przenieś z `price` do `forName`.
2. Zmień ręcznie sygnatury (Change Signature): `TicketPricer` dostaje `DiscountPolicy` w konstruktorze (z `requireNonNull`), a `price(base, ticketType)` traci parametr programu i deleguje do `this.policy.discount(...)`.
3. Uruchom `npm run typecheck` - wskaże klienta `PriceBoard`. Usuń w nim pole z gotowym `TicketPricer`; `priceFor` składa kontekst ze strategią z `DiscountPrograms.forName(request.program)` (dodaj import `DiscountPrograms`).

**Przed (`TicketPricer.ts`):**

```typescript
export class TicketPricer {
  price(base: Money, ticketType: string, program: string | null): Money {
    if (base.compareTo(Money.ZERO) < 0) {
      throw new IllegalArgumentError('base price must not be negative');
    }
    if (program === null) {
      throw new IllegalArgumentError('program must not be null');
    }
    return base.minus(TicketPricer.policyFor(program).discount(base, ticketType));
  }

  private static policyFor(program: string): DiscountPolicy {
    switch (program) {
      case 'STANDARD': return new StandardDiscount();
      case 'STUDENT_WEEK': return new StudentWeekDiscount(new StandardDiscount());
      case 'PREMIERE': return new PremiereDiscount();
      default: throw new IllegalArgumentError(`unknown program: ${program}`);
    }
  }
}
```

**Przed (`PriceBoard.ts`):**

```typescript
export class PriceBoard {
  private readonly pricer = new TicketPricer();

  priceFor(request: PriceRequest): Money {
    return this.pricer.price(request.base, request.ticketType, request.program);
  }
}
```

**Po (`DiscountPrograms.ts`, nowy plik):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import type { DiscountPolicy } from './DiscountPolicy.js';
import { PremiereDiscount } from './PremiereDiscount.js';
import { StandardDiscount } from './StandardDiscount.js';
import { StudentWeekDiscount } from './StudentWeekDiscount.js';

/**
 * Wybór strategii przeniesiony do korzenia kompozycji (konfiguracja kina).
 * Strategie są bezstanowe, więc współdzielimy jedne instancje.
 */
export class DiscountPrograms {
  private static readonly STANDARD: DiscountPolicy = new StandardDiscount();
  private static readonly STUDENT_WEEK: DiscountPolicy = new StudentWeekDiscount(DiscountPrograms.STANDARD);
  private static readonly PREMIERE: DiscountPolicy = new PremiereDiscount();

  private constructor() {}

  static forName(program: string | null): DiscountPolicy {
    if (program === null) {
      throw new IllegalArgumentError('program must not be null');
    }
    switch (program) {
      case 'STANDARD': return DiscountPrograms.STANDARD;
      case 'STUDENT_WEEK': return DiscountPrograms.STUDENT_WEEK;
      case 'PREMIERE': return DiscountPrograms.PREMIERE;
      default: throw new IllegalArgumentError(`unknown program: ${program}`);
    }
  }
}
```

**Po (`TicketPricer.ts`, cały plik):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import { requireNonNull } from '../../../../shared/requireNonNull.js';
import { Money } from '../../../shared/Money.js';
import type { DiscountPolicy } from './DiscountPolicy.js';

/**
 * Kontekst dostaje strategię w konstruktorze i nie zna nazw programów.
 * Uwaga: wybór w konstruktorze zamraża decyzję - zmienia moment, w którym pada błąd nieznanego programu.
 */
export class TicketPricer {
  private readonly policy: DiscountPolicy;

  constructor(policy: DiscountPolicy) {
    this.policy = requireNonNull(policy, 'policy');
  }

  price(base: Money, ticketType: string): Money {
    if (base.compareTo(Money.ZERO) < 0) {
      throw new IllegalArgumentError('base price must not be negative');
    }
    return base.minus(this.policy.discount(base, ticketType));
  }
}
```

**Po (`PriceBoard.ts`, metoda `priceFor`):**

```typescript
priceFor(request: PriceRequest): Money {
  return new TicketPricer(DiscountPrograms.forName(request.program))
    .price(request.base, request.ticketType);
}
```

**Uruchom:** test zielony; `S01SolutionTest` pokazuje nowy program zniżek jako literał obiektu (`{ discount: (base) => base.percent(50) }`) bez zmiany kontekstu.
**Co powiedzieć:** wybór w konstruktorze **zamraża decyzję** i przesuwa moment błędu: w start ujemna cena zgłaszała się przed nieznanym programem, teraz jest odwrotnie. To dokumentuje test `choosingInConstructorMovesTheUnknownProgramErrorEarlier` - taka zmiana wymaga świadomej zgody, nie jest "za darmo".
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s01 2 3`

### Rozwiązanie i uzasadnienie

`step3`: `TicketPricer` zna tylko `DiscountPolicy`, a nazwy programów zna `DiscountPrograms`. Nowy program zniżek to nowa strategia i wpis w jednym `switch`. Kontekst trzyma wspólną walidację.

### Pułapki

- Goły typ funkcyjny `(base: Money, ticketType: string) => Money` zamiast nazwanego interfejsu - działa, ale gubi nazwę pojęcia w sygnaturach i komunikatach kompilatora.
- Strategia z polami zmienianymi podczas liczenia, a potem współdzielona - w JavaScripcie nie przez wątki, ale przez wywołania przeplatane `await` albo wielokrotne użycie tej samej instancji.
- Porównywanie strategii przez `===` - każdy literał obiektu i każda funkcja strzałkowa to nowa tożsamość.
- Strategia jako zamknięta unia typów zamiast interfejsu - punkt rozszerzeń ma być otwarty, a interfejs przyjmuje także literał obiektu z testu.

### Pytanie do sali

Czy przy dwóch programach i jednym `if` Strategy nadal byłaby uzasadniona? Co musiałoby się zmieniać, żeby tak?

## Scena s02. Replace Conditional with Polymorphism - rodzaj seansu

**Temat ze slajdów:** 6.2. Polimorfizm zamiast instrukcji warunkowej (Replace Conditional with Polymorphism)
**Katalog:** `typescript/src/workshop/m6/s02_polymorphism` · **Test:** `scripts/warsztat.sh --lang ts test m6/s02` (`S02EquivalenceTest.test.ts`, `S02SolutionTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `Screening` ma pole `kind` i ten sam `switch` w trzech metodach, a pole `value` znaczy raz minuty filmu, raz liczbę filmów. Wydzielamy podtyp dla każdego rodzaju seansu po kolei, aż zostaje zamknięta unia typów z nazwanymi danymi.

**Zasada:** Replace Conditional with Polymorphism przenosi zachowanie zależne od rodzaju do podtypów, gdy selektor opisuje trwały rodzaj obiektu. Jeśli rodzaj zmienia się w czasie życia obiektu, to State, a jeśli algorytm wybiera klient - Strategy. Zaczynamy od znalezienia wszystkich miejsc tworzenia i deserializacji.

**Efekt:** Switche w zachowaniu znikają, zostaje jeden w `fromRow`, gdzie należy wiedza o konstrukcji, a dane mają jednoznaczne nazwy. Kosztem zamkniętej unii jest to, że nowy rodzaj psuje kompilację każdego wyczerpującego `switch`, także poza modułem.

**Różnica względem Javy:** TypeScript nie ma zamkniętych hierarchii klas (`sealed ... permits`), więc w krokach 1-2 baza jest zwykłą (potem abstrakcyjną) klasą, a zamknięcie daje dopiero krok 3: unia dyskryminowana `type Screening = RegularScreening | PremiereScreening | MarathonScreening` z polem `kind`. W krokach 1-2 podklasy są zdefiniowane w `Screening.ts`, a pliki `MarathonScreening.ts` itd. tylko je re-eksportują - w ESM cykl importów `Screening -> podklasa -> Screening` (przez `extends`) kończy się `ReferenceError`. Chronione akcesory `title()` z Javy to pole `protected readonly title`.

### Co widzimy

`Screening` ma pole `kind` (enum `Kind`: REGULAR, PREMIERE, MARATHON) i ten sam `switch` w trzech metodach: `label()`, `durationMinutes()`, `price()`. Pole `value` znaczy raz "minuty filmu", raz "liczba filmów". Rodzaj seansu jest **trwałą cechą obiektu** - nie zmienia się w czasie życia, więc to nie State, a klient go nie wybiera, więc to nie Strategy.

```typescript
durationMinutes(): number {
  switch (this.kind) {
    case Kind.REGULAR: return 20 + this.value;
    case Kind.PREMIERE: return 30 + this.value;
    case Kind.MARATHON: return this.value * 120 + (this.value - 1) * 15;
  }
}
```

Tworzenie jest w jednym miejscu: `Screening.fromRow(row: ScreeningRow)` (mapowanie wiersza z bazy). Zawsze najpierw szukamy miejsc tworzenia i deserializacji (w VS Code: wyszukaj wszystkie odwołania do konstruktora).

### Krok 1: Extract Subclass dla jednej gałęzi

**Zmiany:**

1. W `Screening` zmień konstruktor z `private` na `protected`, a pole `title` oznacz `protected readonly` - podklasa musi je widzieć.
2. Pod klasą `Screening`, w tym samym pliku, utwórz `MarathonScreening extends Screening` (Extract Subclass) z polem `films`; konstruktor woła `super(Kind.MARATHON, title, films)`. Nadpisz trzy metody z modyfikatorem `override`, wpisując je ręcznie (edytor dopisuje szkielet tylko dla metod abstrakcyjnych), i skopiuj do nich gałęzie MARATHON.
3. Plik `MarathonScreening.ts` tylko re-eksportuje klasę z `Screening.ts`.
4. W `fromRow` dla `'MARATHON'` twórz podklasę; każda gałąź zwraca gotowy obiekt (zmienna lokalna `kind` znika). W bazie gałęzie MARATHON trzech metod rzucają `IllegalStateError('handled by MarathonScreening')` - do importu z `errors.js` dopisz `IllegalStateError`.

**Przed (`Screening.ts`, konstruktor i `fromRow`):**

```typescript
private constructor(
  private readonly kind: Kind,
  private readonly title: string,
  private readonly value: number,
) {}

static fromRow(row: ScreeningRow): Screening {
  let kind: Kind;
  switch (row.kind) {
    case 'REGULAR': kind = Kind.REGULAR; break;
    case 'PREMIERE': kind = Kind.PREMIERE; break;
    case 'MARATHON': kind = Kind.MARATHON; break;
    default: throw new IllegalArgumentError(`unknown screening kind: ${row.kind}`);
  }
  return new Screening(kind, row.title, row.value);
}
```

**Przed (`Screening.ts`, metody `label` i `price`; `durationMinutes` wyżej w "Co widzimy"):**

```typescript
label(): string {
  switch (this.kind) {
    case Kind.REGULAR: return this.title;
    case Kind.PREMIERE: return `Premiera: ${this.title}`;
    case Kind.MARATHON: return `Maraton: ${this.title} (${this.value} filmy)`;
  }
}

price(): Money {
  switch (this.kind) {
    case Kind.REGULAR: return Money.of('25.00');
    case Kind.PREMIERE: return Money.of('35.00');
    case Kind.MARATHON: return Money.of('20.00').times(this.value);
  }
}
```

**Po (`Screening.ts`, konstruktor, `fromRow` i gałęzie MARATHON trzech metod):**

```typescript
protected constructor(
  private readonly kind: Kind,
  protected readonly title: string,
  private readonly value: number,
) {}

static fromRow(row: ScreeningRow): Screening {
  switch (row.kind) {
    case 'REGULAR': return new Screening(Kind.REGULAR, row.title, row.value);
    case 'PREMIERE': return new Screening(Kind.PREMIERE, row.title, row.value);
    case 'MARATHON': return new MarathonScreening(row.title, row.value);
    default: throw new IllegalArgumentError(`unknown screening kind: ${row.kind}`);
  }
}
```

W `label`, `durationMinutes` i `price` gałęzie REGULAR i PREMIERE zostają bez zmian, a gałąź MARATHON w każdej z nich to teraz:

```typescript
case Kind.MARATHON: throw new IllegalStateError('handled by MarathonScreening');
```

**Po (`Screening.ts`, klasa na końcu pliku):**

```typescript
/** Pierwsza podklasa - maraton ma własne, nazwane dane (films zamiast value). */
export class MarathonScreening extends Screening {
  constructor(title: string, private readonly films: number) {
    super(Kind.MARATHON, title, films);
  }

  override label(): string {
    return `Maraton: ${this.title} (${this.films} filmy)`;
  }

  override durationMinutes(): number {
    return this.films * 120 + (this.films - 1) * 15;
  }

  override price(): Money {
    return Money.of('20.00').times(this.films);
  }
}
```

**Po (`MarathonScreening.ts`, nowy plik):**

```typescript
// Klasa zdefiniowana w Screening.ts (unikamy cyklu importów ESM przy "extends").
export { MarathonScreening } from './Screening.js';
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s02` - zielone.
**Co powiedzieć:** jedna gałąź naraz, jeden test kontraktowy dla wszystkich rodzajów. Martwa gałąź rzuca wyjątek zamiast po cichu liczyć bzdury.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s02 0 1`

### Krok 2: pozostałe podklasy, baza abstrakcyjna

**Zmiany:**

1. Powtórz ruch z kroku 1 dla REGULAR i PREMIERE: klasy `RegularScreening` i `PremiereScreening` w tym samym pliku, obie z polem `runtime` i trzema metodami `override`; pliki `RegularScreening.ts` i `PremiereScreening.ts` re-eksportują klasy. `fromRow` tworzy podklasę dla każdego rodzaju.
2. Oznacz klasę `Screening` i jej trzy metody jako `abstract`; konstruktor bazy przyjmuje już tylko `title`. Metody `label`, `durationMinutes` i `price` wraz ze switchami znikają z bazy - zostają deklaracje `abstract`.
3. Usuń pole `kind` i enum `Kind` (ręcznie - `npm run typecheck` pokaże pozostałe użycia); konstruktor `MarathonScreening` woła teraz `super(title)`. Z importu `errors.js` usuń `IllegalStateError` (nie jest już używany).

**Przed (`Screening.ts`, baza z kroku 1):**

konstruktor, `fromRow` i trzy metody ze `switch (this.kind)` - jak w bloku Po kroku 1.

**Po (`Screening.ts`, baza i `fromRow`):**

```typescript
export abstract class Screening {
  protected constructor(protected readonly title: string) {}

  static fromRow(row: ScreeningRow): Screening {
    switch (row.kind) {
      case 'REGULAR': return new RegularScreening(row.title, row.value);
      case 'PREMIERE': return new PremiereScreening(row.title, row.value);
      case 'MARATHON': return new MarathonScreening(row.title, row.value);
      default: throw new IllegalArgumentError(`unknown screening kind: ${row.kind}`);
    }
  }

  abstract label(): string;

  abstract durationMinutes(): number;

  abstract price(): Money;
}
```

**Po (`Screening.ts`, nowe podklasy pod bazą; `MarathonScreening` jak w kroku 1, tylko konstruktor woła `super(title)`):**

```typescript
/** Zwykły seans - 20 minut reklam przed filmem. */
export class RegularScreening extends Screening {
  constructor(title: string, private readonly runtime: number) {
    super(title);
  }

  override label(): string {
    return this.title;
  }

  override durationMinutes(): number {
    return 20 + this.runtime;
  }

  override price(): Money {
    return Money.of('25.00');
  }
}

/** Premiera - 30 minut spotkania z twórcami zamiast reklam. */
export class PremiereScreening extends Screening {
  constructor(title: string, private readonly runtime: number) {
    super(title);
  }

  override label(): string {
    return `Premiera: ${this.title}`;
  }

  override durationMinutes(): number {
    return 30 + this.runtime;
  }

  override price(): Money {
    return Money.of('35.00');
  }
}
```

**Po (`RegularScreening.ts` i `PremiereScreening.ts`, nowe pliki - analogicznie do `MarathonScreening.ts`):**

```typescript
// Klasa zdefiniowana w Screening.ts (unikamy cyklu importów ESM przy "extends").
export { RegularScreening } from './Screening.js';
```

**Uruchom:** test zielony.
**Co powiedzieć:** `switch` w miejscu tworzenia jest właściwy - to jest wiedza o konstrukcji. Znikają za to switche w zachowaniu.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s02 1 2`

### Krok 3: forma TypeScript - unia dyskryminowana

**Zmiany:**

1. W `Screening.ts` zamień klasę bazową na unię `type Screening = RegularScreening | PremiereScreening | MarathonScreening` oraz stały obiekt `Screening` z funkcją `fromRow` (typ i wartość mogą dzielić nazwę, więc klienci nie zmieniają importów).
2. Wspólne składowe opisz interfejsem `ScreeningMembers` (pola `kind` i `title`, metody `label`, `durationMinutes`, `price`).
3. Każdy rodzaj zamień na niezmienną klasę `implements ScreeningMembers` z literałem `readonly kind = 'MARATHON'` (odpowiednio `'REGULAR'`, `'PREMIERE'`) i nazwanymi danymi (`runtime`, `films`); pole `value` znika.
4. Podtypy nie dziedziczą już po bazie, więc przenieś je do własnych plików - re-eksporty znikają, a ciała metod zostają jak w kroku 2 (bez `override`, bez `super`).

**Przed:** cały `Screening.ts` z kroku 2 (baza abstrakcyjna + trzy podklasy) oraz trzy pliki re-eksportów.

**Po (`Screening.ts`, cały plik):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import type { Money } from '../../../shared/Money.js';
import type { ScreeningRow } from '../ScreeningRow.js';
import { MarathonScreening } from './MarathonScreening.js';
import { PremiereScreening } from './PremiereScreening.js';
import { RegularScreening } from './RegularScreening.js';

/** Wspólne zachowanie każdego rodzaju seansu (w Javie: metody sealed interface Screening). */
export interface ScreeningMembers {
  readonly kind: string;
  readonly title: string;

  label(): string;

  durationMinutes(): number;

  price(): Money;
}

/**
 * Forma TypeScript - unia dyskryminowana (pole kind) zamiast sealed interface i rekordów.
 * Zestaw rodzajów jest zamknięty, więc kompilator sprawdza wyczerpujące switche także u klientów.
 */
export type Screening = RegularScreening | PremiereScreening | MarathonScreening;

export const Screening = {
  fromRow(row: ScreeningRow): Screening {
    switch (row.kind) {
      case 'REGULAR': return new RegularScreening(row.title, row.value);
      case 'PREMIERE': return new PremiereScreening(row.title, row.value);
      case 'MARATHON': return new MarathonScreening(row.title, row.value);
      default: throw new IllegalArgumentError(`unknown screening kind: ${row.kind}`);
    }
  },
};
```

**Po (`RegularScreening.ts`, cały plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { ScreeningMembers } from './Screening.js';

/** Zwykły seans jako niezmienny obiekt wartości (w Javie: rekord). */
export class RegularScreening implements ScreeningMembers {
  readonly kind = 'REGULAR';

  constructor(readonly title: string, readonly runtime: number) {}

  label(): string {
    return this.title;
  }

  durationMinutes(): number {
    return 20 + this.runtime;
  }

  price(): Money {
    return Money.of('25.00');
  }
}
```

**Po (`PremiereScreening.ts`, cały plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { ScreeningMembers } from './Screening.js';

/** Premiera jako niezmienny obiekt wartości (w Javie: rekord). */
export class PremiereScreening implements ScreeningMembers {
  readonly kind = 'PREMIERE';

  constructor(readonly title: string, readonly runtime: number) {}

  label(): string {
    return `Premiera: ${this.title}`;
  }

  durationMinutes(): number {
    return 30 + this.runtime;
  }

  price(): Money {
    return Money.of('35.00');
  }
}
```

**Po (`MarathonScreening.ts`, cały plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { ScreeningMembers } from './Screening.js';

/** Maraton jako niezmienny obiekt wartości (w Javie: rekord) - pole films ma jedno znaczenie. */
export class MarathonScreening implements ScreeningMembers {
  readonly kind = 'MARATHON';

  constructor(readonly title: string, readonly films: number) {}

  label(): string {
    return `Maraton: ${this.title} (${this.films} filmy)`;
  }

  durationMinutes(): number {
    return this.films * 120 + (this.films - 1) * 15;
  }

  price(): Money {
    return Money.of('20.00').times(this.films);
  }
}
```

**Uruchom:** test zielony; `S02SolutionTest` zawiera `switch (screening.kind)` klienta zakończony `default: return assertNever(screening)` - dodanie czwartego rodzaju do unii psuje kompilację (`npm run typecheck`).
**Co powiedzieć:** zamknięty zestaw rodzajów daje kontrolę kompilatora, ale też koszt: nowy rodzaj psuje kompilację każdego wyczerpującego `switch`, także poza modułem.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s02 2 3`

### Rozwiązanie i uzasadnienie

Trzy niezmienne klasy z własnymi danymi i zachowaniem, połączone w unię dyskryminowaną. Znaczenie pól jest jednoznaczne, a test kontraktowy przechodzi przez wszystkie rodzaje, łącznie z nieznanym rodzajem w danych.

### Pułapki

- Pominięcie miejsc tworzenia (ORM, `JSON.parse` z ręcznym mapowaniem, fabryka w innym module) - obiekt powstanie jako zły podtyp albo zwykły obiekt bez metod.
- Wywołanie metody nadpisywanej z konstruktora bazy - podklasa widzi niezainicjalizowane pola (w TypeScripcie pola z parametrów konstruktora podklasy są przypisywane dopiero po `super(...)`).
- Pola i metody `static` nie są polimorficzne względem instancji - "nadpisanie" stałej w podklasie nie zmienia tego, co widzi kod bazy wołający `Screening.STALA`.

### Pytanie do sali

Seans może zmienić się z "premiery" w "zwykły" po tygodniu. Czy to nadal polimorfizm, czy już State?

## Scena s03. Replace Type Code with Class - format jako typ

**Temat ze slajdów:** 6.3. Klasa zamiast kodu typu (Replace Type Code with Class)
**Katalog:** `typescript/src/workshop/m6/s03_typecode` · **Test:** `scripts/warsztat.sh --lang ts test m6/s03` (`S03EquivalenceTest.test.ts`, `S03SolutionTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Format seansu jest surowym `number` z CSV, a wiedza o kodach jest rozsiana po trzech metodach. Zamieniamy liczbę na typ `Format` tuż po odczycie, przenosimy do niego etykietę, cenę i okulary, a tłumaczenie kodu trwałego zamykamy w mapperze `FormatCodes`.

**Zasada:** Replace Type Code with Class zastępuje prymitywny kod typem, który przejmuje walidację, normalizację i operacje pojęcia - co nie oznacza automatycznie hierarchii podklas. Zamknięty zestaw stałych instancji wystarcza dla małego, zamkniętego zestawu, pełniejsza klasa z fabryką jest lepsza przy aliasach i kodach zewnętrznych. Na granicy trwałości zostaje stabilny kod, nigdy pozycja na liście wartości ani `toString()`.

**Efekt:** Poza mapperem żaden kod nie operuje na liczbach 1, 2, 3, a zapis CSV jest bez zmian. Zmiana formatu trwałego (np. na kody tekstowe) dotknie tylko mappera, ale to osobna decyzja, nie część tej refaktoryzacji.

**Różnica względem Javy:** `enum` w TypeScripcie nie ma pól ani metod, więc javowy enum z polami (`Format`) to klasa z prywatnym konstruktorem, statycznymi instancjami `TWO_D`, `THREE_D`, `IMAX`, metodą `values()` i polem `name` typu unii literałów. W kroku 1 `switch (format.name)` jest wyczerpujący bez `default` (odpowiednik switcha po enumie), a akcesory `label()`, `basePrice()`, `requiresGlasses()` to pola `readonly`. `Integer.parseInt` zastępuje pomocnik sceny `parseInteger` (`Integers.ts`), który rzuca `IllegalArgumentError` z komunikatem Javy (`For input string: "x"`) - `Number.parseInt` zwróciłby `NaN` albo po cichu uciął `"3x"` do 3. Odpowiednikiem `ordinal()` jest `Format.values().indexOf(format)`, a `EnumMap` - `ReadonlyMap<Format, number>`.

### Co widzimy

Format seansu jest surowym `number` (1=2D, 2=3D, 3=IMAX) czytanym z CSV `Diuna;3`. Wiedza o kodzie jest w trzech metodach, a `needsGlasses` w ogóle nie waliduje kodu. Plik CSV musi nadal przechowywać liczbę - to jest **granica trwałości**.

```typescript
private basePrice(formatCode: number): Money {
  switch (formatCode) {
    case ScreeningCsv.FORMAT_2D: return Money.of('25.00');
    ...
    default: throw new IllegalArgumentError(`unknown format code: ${formatCode}`);
  }
}
```

### Krok 1: nowy typ i konwersja na granicy

**Zmiany:**

1. Utwórz klasę `Format` ze stałymi instancjami `TWO_D` (kod 1), `THREE_D` (2), `IMAX` (3): prywatny konstruktor, pola `name` (unia literałów) i `code`, metoda `values()` oraz `fromCode(code)` rzucająca ten sam wyjątek co start (`unknown format code: ...`).
2. W `describe` zamień liczbę na `Format` zaraz po odczycie; typy parametrów metod prywatnych (`label`, `basePrice`, `needsGlasses`, `toCsv`) zmień ręcznie z `number` na `Format` - kompilator wskaże resztę miejsc.
3. Switche w `label` i `basePrice` przejdź na `format.name` (wyczerpujące, bez `default`); `needsGlasses` porównuje `format === Format.THREE_D`. Usuń stałe `FORMAT_2D`, `FORMAT_3D`, `FORMAT_IMAX`. Do CSV zapisuj `format.code`. Import `IllegalArgumentError` przenosi się z `ScreeningCsv.ts` do `Format.ts`.

**Po (`Format.ts`, nowy plik):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';

/**
 * Nowy typ dla kodu. Zamknięty zestaw instancji wystarcza - formatów jest mało.
 * (W Javie: enum z polem code; TypeScriptowy enum nie ma pól, więc klasa ze stałymi instancjami.)
 */
export class Format {
  static readonly TWO_D = new Format('TWO_D', 1);
  static readonly THREE_D = new Format('THREE_D', 2);
  static readonly IMAX = new Format('IMAX', 3);

  private constructor(readonly name: 'TWO_D' | 'THREE_D' | 'IMAX', readonly code: number) {}

  static values(): readonly Format[] {
    return [Format.TWO_D, Format.THREE_D, Format.IMAX];
  }

  static fromCode(code: number): Format {
    for (const format of Format.values()) {
      if (format.code === code) {
        return format;
      }
    }
    throw new IllegalArgumentError(`unknown format code: ${code}`);
  }

  toString(): string {
    return this.name;
  }
}
```

**Przed (`ScreeningCsv.ts`, cały plik bez importów):**

```typescript
export class ScreeningCsv {
  static readonly FORMAT_2D = 1;
  static readonly FORMAT_3D = 2;
  static readonly FORMAT_IMAX = 3;

  /** Wiersz "tytuł;kod" - np. "Diuna;3". */
  describe(line: string): string {
    const parts = line.split(';');
    const title = parts[0]!;
    const formatCode = parseInteger(parts[1]!.trim());
    return `${title}|${this.label(formatCode)}|${this.basePrice(formatCode).toString()}`
      + `|okulary:${this.needsGlasses(formatCode) ? 'tak' : 'nie'}`
      + `|csv=${this.toCsv(title, formatCode)}`;
  }

  private label(formatCode: number): string {
    switch (formatCode) {
      case ScreeningCsv.FORMAT_2D: return '2D';
      case ScreeningCsv.FORMAT_3D: return '3D';
      case ScreeningCsv.FORMAT_IMAX: return 'IMAX';
      default: throw new IllegalArgumentError(`unknown format code: ${formatCode}`);
    }
  }

  private basePrice(formatCode: number): Money {
    switch (formatCode) {
      case ScreeningCsv.FORMAT_2D: return Money.of('25.00');
      case ScreeningCsv.FORMAT_3D: return Money.of('32.00');
      case ScreeningCsv.FORMAT_IMAX: return Money.of('40.00');
      default: throw new IllegalArgumentError(`unknown format code: ${formatCode}`);
    }
  }

  private needsGlasses(formatCode: number): boolean {
    return formatCode === ScreeningCsv.FORMAT_3D;
  }

  private toCsv(title: string, formatCode: number): string {
    return `${title};${formatCode}`;
  }
}
```

**Po (`ScreeningCsv.ts`, cały plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import { parseInteger } from '../Integers.js';
import { Format } from './Format.js';

/** Liczba zamieniana na Format na granicy (odczyt CSV); do CSV nadal trafia format.code. */
export class ScreeningCsv {
  /** Wiersz "tytuł;kod" - np. "Diuna;3". */
  describe(line: string): string {
    const parts = line.split(';');
    const title = parts[0]!;
    const format = Format.fromCode(parseInteger(parts[1]!.trim()));
    return `${title}|${this.label(format)}|${this.basePrice(format).toString()}`
      + `|okulary:${this.needsGlasses(format) ? 'tak' : 'nie'}`
      + `|csv=${this.toCsv(title, format)}`;
  }

  // switch po format.name jest wyczerpujący - kompilator pilnuje wszystkich formatów.
  private label(format: Format): string {
    switch (format.name) {
      case 'TWO_D': return '2D';
      case 'THREE_D': return '3D';
      case 'IMAX': return 'IMAX';
    }
  }

  private basePrice(format: Format): Money {
    switch (format.name) {
      case 'TWO_D': return Money.of('25.00');
      case 'THREE_D': return Money.of('32.00');
      case 'IMAX': return Money.of('40.00');
    }
  }

  private needsGlasses(format: Format): boolean {
    return format === Format.THREE_D;
  }

  private toCsv(title: string, format: Format): string {
    return `${title};${format.code}`;
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s03` - zielone, łącznie z "nieznany kod" i "kod nie jest liczbą".
**Co powiedzieć:** zamknięty zestaw instancji wystarcza, bo formatów jest mało. Trwały kod to jawne pole, nigdy pozycja w `values()` ani `name`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s03 0 1`

### Krok 2: Move Method do typu

**Zmiany:**

1. Przenieś wiedzę z metod `label`, `basePrice`, `needsGlasses` do typu `Format` jako pola `readonly label`, `basePrice`, `requiresGlasses` (Move Method, ręcznie): wartości z gałęzi `switch` trafiają do wywołań konstruktora stałych instancji, a cena jest tworzona z łańcucha w konstruktorze.
2. Usuń z `ScreeningCsv` metody prywatne `label`, `basePrice`, `needsGlasses` i `toCsv` oraz import `Money`; `describe` pyta obiekt (`format.label`, `format.basePrice`, `format.requiresGlasses`) i skleja zapis `${title};${format.code}`. Metody `values`, `fromCode` i `toString` w `Format` zostają bez zmian; w `Format.ts` dochodzi import `Money`.

**Przed:** `Format.ts` i `ScreeningCsv.ts` jak w blokach Po kroku 1.

**Po (`Format.ts`, stałe i konstruktor; reszta klasy bez zmian):**

```typescript
export class Format {
  static readonly TWO_D = new Format('TWO_D', 1, '2D', '25.00', false);
  static readonly THREE_D = new Format('THREE_D', 2, '3D', '32.00', true);
  static readonly IMAX = new Format('IMAX', 3, 'IMAX', '40.00', false);

  readonly basePrice: Money;

  private constructor(
    readonly name: 'TWO_D' | 'THREE_D' | 'IMAX',
    readonly code: number,
    readonly label: string,
    basePrice: string,
    readonly requiresGlasses: boolean,
  ) {
    this.basePrice = Money.of(basePrice);
  }
  // values(), fromCode(), toString() - bez zmian
}
```

**Po (`ScreeningCsv.ts`, cały plik):**

```typescript
import { parseInteger } from '../Integers.js';
import { Format } from './Format.js';

/** Klient pyta obiekt formatu zamiast wykonywać switch. */
export class ScreeningCsv {
  /** Wiersz "tytuł;kod" - np. "Diuna;3". */
  describe(line: string): string {
    const parts = line.split(';');
    const title = parts[0]!;
    const format = Format.fromCode(parseInteger(parts[1]!.trim()));
    return `${title}|${format.label}|${format.basePrice.toString()}`
      + `|okulary:${format.requiresGlasses ? 'tak' : 'nie'}`
      + `|csv=${title};${format.code}`;
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** nowy typ przejmuje walidację, normalizację i operacje pojęcia. Nie oznacza to automatycznie hierarchii klas.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s03 1 2`

### Krok 3: mapper migracyjny na granicy trwałości

**Zmiany:**

1. Utwórz klasę `FormatCodes` z prywatnym konstruktorem i mapą `private static readonly CODES: ReadonlyMap<Format, number>`; `fromCode(code)` szuka formatu po kodzie i rzuca ten sam wyjątek co dotąd, `toCode(format)` czyta kod z mapy.
2. Usuń z `Format` pole `code` i metodę `fromCode` - typ domenowy nie zna już kodów trwałych.
3. Przełącz `ScreeningCsv` na mapper: odczyt przez `FormatCodes.fromCode(...)`, zapis przez `FormatCodes.toCode(format)`; import `Format` zamienia się na import `FormatCodes`. Reszta kodu rozmawia wyłącznie z `Format`.

**Przed (`ScreeningCsv.ts`, metoda `describe`):**

```typescript
const format = Format.fromCode(parseInteger(parts[1]!.trim()));
return `${title}|${format.label}|${format.basePrice.toString()}`
  + `|okulary:${format.requiresGlasses ? 'tak' : 'nie'}`
  + `|csv=${title};${format.code}`;
```

**Po (`FormatCodes.ts`, nowy plik):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import { requireNonNull } from '../../../../shared/requireNonNull.js';
import { Format } from './Format.js';

/**
 * Mapper migracyjny liczba <-> Format. Baza i CSV zostają przy kodzie liczbowym;
 * gdy kiedyś przejdziemy na kody tekstowe, zmieni się tylko ta klasa.
 */
export class FormatCodes {
  private static readonly CODES: ReadonlyMap<Format, number> = new Map([
    [Format.TWO_D, 1],
    [Format.THREE_D, 2],
    [Format.IMAX, 3],
  ]);

  private constructor() {}

  static fromCode(code: number): Format {
    for (const [format, formatCode] of FormatCodes.CODES) {
      if (formatCode === code) {
        return format;
      }
    }
    throw new IllegalArgumentError(`unknown format code: ${code}`);
  }

  static toCode(format: Format): number {
    return requireNonNull(FormatCodes.CODES.get(format));
  }
}
```

**Po (`Format.ts`, stałe i konstruktor po usunięciu kodu; `fromCode` i import `IllegalArgumentError` znikają, `values()` i `toString()` zostają):**

```typescript
static readonly TWO_D = new Format('TWO_D', '2D', '25.00', false);
static readonly THREE_D = new Format('THREE_D', '3D', '32.00', true);
static readonly IMAX = new Format('IMAX', 'IMAX', '40.00', false);

readonly basePrice: Money;

private constructor(
  readonly name: 'TWO_D' | 'THREE_D' | 'IMAX',
  readonly label: string,
  basePrice: string,
  readonly requiresGlasses: boolean,
) {
  this.basePrice = Money.of(basePrice);
}
```

**Po (`ScreeningCsv.ts`, metoda `describe`):**

```typescript
const format = FormatCodes.fromCode(parseInteger(parts[1]!.trim()));
return `${title}|${format.label}|${format.basePrice.toString()}`
  + `|okulary:${format.requiresGlasses ? 'tak' : 'nie'}`
  + `|csv=${title};${FormatCodes.toCode(format)}`;
```

**Uruchom:** test zielony; `S03SolutionTest` sprawdza, że pozycja IMAX w `Format.values()` to 2, a kod trwały to 3.
**Co powiedzieć:** gdy kiedyś przejdziemy na kody tekstowe ("IMAX" w bazie), zmieni się tylko mapper - może przez pewien czas czytać oba formaty. Zmiana formatu trwałego to osobna decyzja, nie część tej refaktoryzacji.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s03 2 3`

### Rozwiązanie i uzasadnienie

Typ domenowy bez wiedzy o bazie plus mapper na granicy. Zamknięty zestaw stałych instancji, bo formatów jest mało. Pełną klasę z fabryką i walidacją wartości wybralibyśmy przy aliasach, kodach zewnętrznych albo gdy lista wartości pochodzi z konfiguracji.

### Pułapki

- Zapis pozycji w `values()` (albo wartości numerycznego `enum` TypeScriptu) do bazy - dodanie stałej w środku przestawia dane.
- Zapis `toString()` - ktoś go "upiększy" i CSV przestanie się wczytywać.
- Zmiana komunikatu wyjątku przy nieznanym kodzie - to też obserwowalne zachowanie (logi, monitoring).

### Pytanie do sali

Kiedy wybralibyście pełną klasę z fabryką zamiast zamkniętego zestawu stałych dla formatu? Co w domenie kina mogłoby to wymusić?

## Scena s04. Encapsulate Classes with Factory - bilety

**Temat ze slajdów:** 6.5. Ukrycie klas za Fabryką (Encapsulate Classes with Factory)
**Katalog:** `typescript/src/workshop/m6/s04_encapsulatefactory` · **Test:** `scripts/warsztat.sh --lang ts test m6/s04` (`S04EquivalenceTest.test.ts`, `S04SolutionTest.test.ts`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `BoxOffice` tworzy `StandardTicket` i `VipTicket` przez `new` i sam zna regułę VIP (rząd 10+). Przekierowujemy tworzenie do metod fabryki `Tickets`, przenosimy tam regułę wyboru biletu, a na końcu odbieramy klasom konkretnym `export`.

**Zasada:** Encapsulate Classes with Factory ukrywa klasy konkretne za publiczną granicą tworzenia, gdy klient potrzebuje tylko wspólnego interfejsu. Tworzenie przekierowujemy pojedynczo, a widoczność ograniczamy dopiero na końcu. Nie mylić z Extract Factory Class, która wydziela tworzenie z klasy o innej odpowiedzialności.

**Efekt:** Publiczne zostają tylko `Ticket` i `Tickets`, więc nowy rodzaj biletu nie zmienia żadnego klienta. Ryzykiem zostają miejsca tworzenia, których kompilator nie widzi (dynamiczne `import()`, kontener DI, deserializacja), a w bibliotece publicznej potrzebny byłby etap `@deprecated`.

**Różnica względem Javy:** TypeScript nie ma widoczności pakietowej. Jedyną granicą jest moduł (plik), więc w kroku 3 `StandardTicket` i `VipTicket` przenosimy do `tickets/Tickets.ts` jako klasy bez `export` - prywatne dla modułu - a ich osobne pliki znikają. `S04SolutionTest` zamiast refleksji (`Modifier.isPublic`) sprawdza, że plików `StandardTicket.ts`/`VipTicket.ts` w `step3` nie ma, moduł fabryki eksportuje tylko `Tickets`, klasy są zadeklarowane bez `export`, a `Ticket.ts` eksportuje interfejs.

### Co widzimy

`BoxOffice` (inny katalog niż bilety) tworzy `StandardTicket` i `VipTicket` przez `new` w dwóch miejscach i zna regułę VIP (rząd 10+). Klasy biletów są eksportowane, choć klient potrzebuje tylko interfejsu `Ticket`.

```typescript
tickets.push(row >= 10
  ? new VipTicket(title, base, row)
  : new StandardTicket(title, base, row));
```

### Krok 1: metody tworzące

**Zmiany:**

1. W katalogu `tickets` utwórz klasę `Tickets` z prywatnym konstruktorem i metodami tworzącymi `static standard(title, base, row)` i `static vip(title, base, row)` - obie zwracają typ `Ticket`.
2. W `BoxOffice` zastąp każde `new VipTicket(...)`/`new StandardTicket(...)` wywołaniem metody tworzącej i usuń importy klas konkretnych (ręcznie - VS Code nie ma Replace Constructor with Factory Method; listę miejsc daje wyszukanie wszystkich odwołań do konstruktora). W miejsce usuniętych importów dodaj `import { Tickets } from './tickets/Tickets.js';`. Pliki `Ticket.ts`, `StandardTicket.ts` i `VipTicket.ts` bez zmian w kodzie (w snapshotach zmieniają się tylko komentarze TSDoc - tak w całej scenie).

**Po (`tickets/Tickets.ts`, nowy plik):**

```typescript
import type { Money } from '../../../../shared/Money.js';
import { StandardTicket } from './StandardTicket.js';
import type { Ticket } from './Ticket.js';
import { VipTicket } from './VipTicket.js';

/** Metody tworzące (Creation Method) obok klas biletów - zwracają typ Ticket. */
export class Tickets {
  private constructor() {}

  static standard(title: string, base: Money, row: number): Ticket {
    return new StandardTicket(title, base, row);
  }

  static vip(title: string, base: Money, row: number): Ticket {
    return new VipTicket(title, base, row);
  }
}
```

**Przed (`BoxOffice.ts`, metody `sell` i `sellAll`):**

```typescript
sell(title: string, base: Money, row: number): Ticket {
  if (row >= 10) {
    return new VipTicket(title, base, row);
  }
  return new StandardTicket(title, base, row);
}

sellAll(title: string, base: Money, rows: readonly number[]): Ticket[] {
  const tickets: Ticket[] = [];
  for (const row of rows) {
    tickets.push(row >= 10
      ? new VipTicket(title, base, row)
      : new StandardTicket(title, base, row));
  }
  return tickets;
}
```

**Po (`BoxOffice.ts`, metody `sell` i `sellAll`):**

```typescript
sell(title: string, base: Money, row: number): Ticket {
  if (row >= 10) {
    return Tickets.vip(title, base, row);
  }
  return Tickets.standard(title, base, row);
}

sellAll(title: string, base: Money, rows: readonly number[]): Ticket[] {
  const tickets: Ticket[] = [];
  for (const row of rows) {
    tickets.push(row >= 10 ? Tickets.vip(title, base, row) : Tickets.standard(title, base, row));
  }
  return tickets;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s04` - zielone.
**Co powiedzieć:** przekierowujemy tworzenie pojedynczo; klient nie importuje już klas konkretnych.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s04 0 1`

### Krok 2: decyzja do fabryki

**Zmiany:**

1. W `Tickets` zastąp metody `standard` i `vip` jedną metodą `static forSeat(title, base, row)` z warunkiem `row >= 10` przeniesionym z klienta (Move Method, ręcznie).
2. Liczbę 10 wyodrębnij do stałej `private static readonly VIP_FROM_ROW` (Extract Constant).
3. W `BoxOffice` metoda `sell` tylko deleguje do `Tickets.forSeat(...)`, a `sellAll` woła `this.sell(...)` w pętli.

**Przed:** `Tickets.ts` i metody `BoxOffice` jak w blokach Po kroku 1.

**Po (`tickets/Tickets.ts`, cała klasa; importy bez zmian):**

```typescript
/** Move Method - decyzja "który bilet" należy do fabryki, nie do klienta. */
export class Tickets {
  private static readonly VIP_FROM_ROW = 10;

  private constructor() {}

  static forSeat(title: string, base: Money, row: number): Ticket {
    if (row >= Tickets.VIP_FROM_ROW) {
      return new VipTicket(title, base, row);
    }
    return new StandardTicket(title, base, row);
  }
}
```

**Po (`BoxOffice.ts`, metody `sell` i `sellAll`):**

```typescript
sell(title: string, base: Money, row: number): Ticket {
  return Tickets.forSeat(title, base, row);
}

sellAll(title: string, base: Money, rows: readonly number[]): Ticket[] {
  const tickets: Ticket[] = [];
  for (const row of rows) {
    tickets.push(this.sell(title, base, row));
  }
  return tickets;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** reguła "który bilet" jest teraz w jednym miejscu - to właściwy dom dla `if` o konstrukcji.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s04 1 2`

### Krok 3: ograniczenie widoczności

**Zmiany:**

1. Przenieś deklaracje klas `StandardTicket` i `VipTicket` do `tickets/Tickets.ts`, nad fabrykę (przeniesienie deklaracji do istniejącego pliku).
2. Usuń z obu klas słowo `export` - stają się prywatne dla modułu. Pliki `StandardTicket.ts` i `VipTicket.ts` znikają (po przeniesieniu są puste).
3. Uruchom `npm run typecheck` - podkreśli każde użycie klas spoza modułu; to inwentaryzacja, którą robi za nas kompilator. W `Tickets.ts` import `Money` przestaje być `import type` (ciała klas wołają `Money.of`), a importy `StandardTicket` i `VipTicket` znikają. Pola konstruktorów przeniesionych klas zmieniają się z `private readonly` na `readonly` (jak pola rekordu). `BoxOffice` i `Ticket.ts` bez zmian.

**Przed:** pliki `tickets/StandardTicket.ts` i `tickets/VipTicket.ts` (usuwane w tym kroku) oraz fabryka z kroku 2.

**Po (`tickets/Tickets.ts`, cały plik):**

```typescript
import { Money } from '../../../../shared/Money.js';
import type { Ticket } from './Ticket.js';

// Klasy konkretne są prywatne dla modułu (brak export) - poza tym plikiem nie da się
// ich utworzyć ani zaimportować. TypeScript nie ma widoczności pakietowej z Javy, więc
// StandardTicket i VipTicket przeniesione z osobnych plików tutaj, obok fabryki.

/** Klasa prywatna modułu - zwykłe miejsce (w Javie: rekord pakietowy). */
class StandardTicket implements Ticket {
  constructor(
    readonly title: string,
    readonly base: Money,
    readonly row: number,
  ) {}

  price(): Money {
    return this.base;
  }

  describe(): string {
    return `${this.title} r${this.row} ${this.price().toString()}`;
  }
}

/** Klasa prywatna modułu, miejsce VIP: +10.00 (w Javie: rekord pakietowy). */
class VipTicket implements Ticket {
  constructor(
    readonly title: string,
    readonly base: Money,
    readonly row: number,
  ) {}

  price(): Money {
    return this.base.plus(Money.of('10.00'));
  }

  describe(): string {
    return `${this.title} r${this.row} VIP ${this.price().toString()}`;
  }
}

/** Fabryka jest jedynym publicznym wejściem do tworzenia biletów. */
export class Tickets {
  private static readonly VIP_FROM_ROW = 10;

  private constructor() {}

  static forSeat(title: string, base: Money, row: number): Ticket {
    if (row >= Tickets.VIP_FROM_ROW) {
      return new VipTicket(title, base, row);
    }
    return new StandardTicket(title, base, row);
  }
}
```

**Uruchom:** test zielony; `S04SolutionTest` sprawdza, że poza modułem fabryki klas konkretnych nie widać.
**Co powiedzieć:** widoczność ograniczamy na końcu, gdy wszyscy klienci już przeszli. W bibliotece publicznej potrzebny byłby etap `@deprecated` (TSDoc), zanim eksport zniknie.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s04 2 3`

### Rozwiązanie i uzasadnienie

Publiczne są tylko `Ticket` i `Tickets`. Nowy rodzaj biletu (np. miejsce dla osoby na wózku) nie zmienia żadnego klienta.

### Pułapki

- Zapomniane miejsca tworzenia: dynamiczne `import()`, kontener DI, deserializacja JSON wymagająca dostępnej klasy.
- Fabryka rosnąca w globalny rejestr wszystkiego ("ServiceLocator").
- Fabryka tworząca warianty z wyprzedzeniem - kosztowne efekty uruchamiane wcześniej niż w starej gałęzi.

### Pytanie do sali

Co się zmienia, jeśli klasy biletów są używane przez framework ORM?

## Scena s05. Extract Factory Class - tworzenie rezerwacji

**Temat ze slajdów:** 6.5. Wyodrębnienie klasy fabryki (Extract Factory Class)
**Katalog:** `typescript/src/workshop/m6/s05_extractfactory` · **Test:** `scripts/warsztat.sh --lang ts test m6/s05` (`S05EquivalenceTest.test.ts`, `S05SolutionTest.test.ts`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `ReservationService` pilnuje zajętości miejsc, ale też buduje rezerwacje (numer, opłata online, termin ważności), i to w dwóch kopiach. Wyciągamy tworzenie do metody, potem do klasy `ReservationFactory`, a na końcu przekazujemy fabrykę do serwisu przez konstruktor.

**Zasada:** Extract Factory Class wydziela wiedzę o tworzeniu obiektów z klasy, która ma inną główną odpowiedzialność. Fabryka to zwykła zależność wstrzykiwana konstruktorem, a nie globalny rejestr ani zestaw metod statycznych. Kolejność efektów przy tworzeniu (tu: numer pobierany przed walidacją kanału) jest częścią kontraktu.

**Efekt:** Fabryka wie, jak powstaje rezerwacja, serwis wie, kiedy wolno ją utworzyć, i każdą da się testować osobno. "Spalanie" numeru przy błędnym kanale zostaje celowo - jego naprawa byłaby zmianą zachowania.

**Różnica względem Javy:** TypeScript nie ma przeciążonych konstruktorów, więc dwa konstruktory Javy `ReservationService(Clock)` i `ReservationService(ReservationFactory)` to w kroku 3 jeden konstruktor przyjmujący `ReservationFactory | Clock` (rozróżnienie przez `instanceof ReservationFactory`). W oczekiwaniach testu równoważności nazwy wyjątków to nazwy klas TypeScriptu (`IllegalStateError: seat taken: A1`, `IllegalArgumentError: ...`); treści komunikatów i kolejność są jak w Javie.

### Co widzimy

`ReservationService` pilnuje zajętości miejsc, ale też buduje rezerwację: numer z licznika, opłata online 2.00 za bilet, termin ważności 15 minut. Ta wiedza jest skopiowana w `reserve` i `reserveGroup`. Subtelność: numer jest pobierany **przed** walidacją kanału - błędny kanał "spala" numer.

```typescript
this.sequence++;
const id = `R${this.sequence}`;
if (channel !== 'ONLINE' && channel !== 'BOX_OFFICE') {
  throw new IllegalArgumentError(`unknown channel: ${channel}`);
}
```

Test to scenariusz kilku rezerwacji na jednym serwisie: zajęte miejsce nie zużywa numeru, nieznany kanał zużywa.

### Krok 1: Extract Method dla tworzenia

**Zmiany:**

1. W `reserve` wyodrębnij do prywatnej metody `newReservation(channel, email, seats)` (Extract Method) cały kod tworzenia: od `this.sequence++` przez walidację kanału, `fee` i `expiresAt`, po `new Reservation(...)`; oznaczanie miejsc (`seats.forEach(...)`) zostaje w `reserve`.
2. Pętlę sprawdzającą zajętość miejsc wyodrębnij tak samo do prywatnej metody `requireFree(seats)`.
3. W `reserveGroup` zastąp skopiowany kod wywołaniami `this.requireFree(seats)` i `this.newReservation('ONLINE', email, seats)`.

**Przed (`ReservationService.ts`, metody `reserve` i `reserveGroup`):**

```typescript
reserve(channel: string, email: string, seats: readonly string[]): Reservation {
  for (const seat of seats) {
    if (this.takenSeats.has(seat)) {
      throw new IllegalStateError(`seat taken: ${seat}`);
    }
  }
  this.sequence++;
  const id = `R${this.sequence}`;
  if (channel !== 'ONLINE' && channel !== 'BOX_OFFICE') {
    throw new IllegalArgumentError(`unknown channel: ${channel}`);
  }
  const fee = channel === 'ONLINE' ? Money.of('2.00').times(seats.length) : Money.ZERO;
  const expiresAt = channel === 'ONLINE'
    ? LocalDateTime.now(this.clock).plusMinutes(15)
    : null;
  seats.forEach((seat) => this.takenSeats.add(seat));
  return new Reservation(id, channel, email, Object.freeze([...seats]), fee, expiresAt);
}

reserveGroup(email: string, seats: readonly string[]): Reservation {
  if (seats.length < 10) {
    throw new IllegalArgumentError('group needs 10+ seats');
  }
  for (const seat of seats) {
    if (this.takenSeats.has(seat)) {
      throw new IllegalStateError(`seat taken: ${seat}`);
    }
  }
  this.sequence++;
  const id = `R${this.sequence}`;
  const fee = Money.of('2.00').times(seats.length);
  const expiresAt = LocalDateTime.now(this.clock).plusMinutes(15);
  seats.forEach((seat) => this.takenSeats.add(seat));
  return new Reservation(id, 'ONLINE', email, Object.freeze([...seats]), fee, expiresAt);
}
```

**Po (`ReservationService.ts`, wszystkie cztery metody; pola i konstruktor bez zmian):**

```typescript
reserve(channel: string, email: string, seats: readonly string[]): Reservation {
  this.requireFree(seats);
  const reservation = this.newReservation(channel, email, seats);
  seats.forEach((seat) => this.takenSeats.add(seat));
  return reservation;
}

reserveGroup(email: string, seats: readonly string[]): Reservation {
  if (seats.length < 10) {
    throw new IllegalArgumentError('group needs 10+ seats');
  }
  this.requireFree(seats);
  const reservation = this.newReservation('ONLINE', email, seats);
  seats.forEach((seat) => this.takenSeats.add(seat));
  return reservation;
}

private requireFree(seats: readonly string[]): void {
  for (const seat of seats) {
    if (this.takenSeats.has(seat)) {
      throw new IllegalStateError(`seat taken: ${seat}`);
    }
  }
}

private newReservation(channel: string, email: string, seats: readonly string[]): Reservation {
  this.sequence++;
  const id = `R${this.sequence}`;
  if (channel !== 'ONLINE' && channel !== 'BOX_OFFICE') {
    throw new IllegalArgumentError(`unknown channel: ${channel}`);
  }
  const fee = channel === 'ONLINE' ? Money.of('2.00').times(seats.length) : Money.ZERO;
  const expiresAt = channel === 'ONLINE'
    ? LocalDateTime.now(this.clock).plusMinutes(15)
    : null;
  return new Reservation(id, channel, email, Object.freeze([...seats]), fee, expiresAt);
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s05` - zielone.
**Co powiedzieć:** kolejność efektów zostaje: najpierw sprawdzenie miejsc, potem numer, potem walidacja kanału. Gdybyśmy przy okazji "poprawili" kolejność, test to wychwyci.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s05 0 1`

### Krok 2: Extract Class - ReservationFactory

**Zmiany:**

1. Utwórz klasę `ReservationFactory` i przenieś do niej metodę `newReservation` pod nazwą `create(channel, email, seats)` razem z polami `clock` i `sequence` (wyodrębnienie klasy robimy ręcznie - VS Code nie ma Extract Delegate).
2. W serwisie usuń pola `clock` i `sequence`; zostaje pole `factory`. Konstruktor nadal przyjmuje `Clock` i sam tworzy fabrykę, więc jego sygnatura się nie zmienia.
3. `reserve` i `reserveGroup` wołają `this.factory.create(...)` zamiast `this.newReservation(...)` - reszta ich ciał bez zmian.
4. Popraw importy serwisu: `Money`, `LocalDateTime` i `Reservation` (klasa) nie są już potrzebne - zostają `IllegalArgumentError`, `IllegalStateError`, `import type { Clock }`, `import type { Reservation }` oraz nowy `import { ReservationFactory } from './ReservationFactory.js';`.

**Przed:** metoda `newReservation` i konstruktor `constructor(private readonly clock: Clock) {}` - jak w bloku Po kroku 1.

**Po (`ReservationFactory.ts`, nowy plik):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import { Money } from '../../../shared/Money.js';
import { type Clock, LocalDateTime } from '../../../shared/time.js';
import { Reservation } from '../Reservation.js';

/**
 * Extract Factory Class - cała wiedza o budowie rezerwacji (numeracja, opłata,
 * termin ważności) w jednej klasie. Pole sequence i zegar przeniesione razem z metodą.
 */
export class ReservationFactory {
  private sequence = 0;

  constructor(private readonly clock: Clock) {}

  create(channel: string, email: string, seats: readonly string[]): Reservation {
    this.sequence++;
    const id = `R${this.sequence}`;
    if (channel !== 'ONLINE' && channel !== 'BOX_OFFICE') {
      throw new IllegalArgumentError(`unknown channel: ${channel}`);
    }
    const fee = channel === 'ONLINE' ? Money.of('2.00').times(seats.length) : Money.ZERO;
    const expiresAt = channel === 'ONLINE'
      ? LocalDateTime.now(this.clock).plusMinutes(15)
      : null;
    return new Reservation(id, channel, email, Object.freeze([...seats]), fee, expiresAt);
  }
}
```

**Po (`ReservationService.ts`, pola i konstruktor):**

```typescript
export class ReservationService {
  private readonly factory: ReservationFactory;
  private readonly takenSeats = new Set<string>();

  constructor(clock: Clock) {
    this.factory = new ReservationFactory(clock);
  }
  // reserve i reserveGroup: this.factory.create(...) zamiast this.newReservation(...);
  // requireFree bez zmian; newReservation usunięta
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** klienci serwisu niczego nie zauważyli. Serwis ma jedną odpowiedzialność: dostępność miejsc.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s05 1 2`

### Krok 3: fabryka jako zależność

**Zmiany:**

1. Zmień parametr konstruktora serwisu na `factoryOrClock: ReservationFactory | Clock` ze sprawdzeniem `requireNonNull`.
2. Gdy argument jest fabryką (`instanceof ReservationFactory`), zapisz go w polu; gdy zegarem - utwórz fabrykę jak dotąd. Dotychczasowi klienci z zegarem działają bez zmian, a test może wstrzyknąć własną fabrykę. Dodaj import `requireNonNull` z `shared/requireNonNull.js`. Reszta serwisu i `ReservationFactory` bez zmian w kodzie.

**Przed:**

```typescript
constructor(clock: Clock) {
  this.factory = new ReservationFactory(clock);
}
```

**Po:**

```typescript
constructor(factoryOrClock: ReservationFactory | Clock) {
  requireNonNull(factoryOrClock, 'factory');
  this.factory = factoryOrClock instanceof ReservationFactory
    ? factoryOrClock
    : new ReservationFactory(factoryOrClock);
}
```

**Uruchom:** test zielony; `S05SolutionTest` testuje fabrykę osobno i pokazuje współdzieloną numerację.
**Co powiedzieć:** fabryka to zwykła zależność wstrzykiwana konstruktorem, nie globalny rejestr. Dwie usługi z jedną fabryką dzielą numerację - to decyzja korzenia kompozycji.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s05 2 3`

### Rozwiązanie i uzasadnienie

`ReservationFactory` wie, jak powstaje rezerwacja (numer, opłata, termin), `ReservationService` wie, kiedy wolno ją utworzyć. Każdą da się testować osobno.

### Pułapki

- "Naprawienie" spalania numerów w ramach refaktoryzacji - to zmiana zachowania (luki w numeracji mogą być wymagane przez księgowość albo przez nią zabronione).
- Czas pobierany przez `new Date()` albo `Date.now()` zamiast wstrzykniętego `Clock` - fabryka staje się nietestowalna.
- Fabryka ze statycznymi metodami i statycznym licznikiem (albo licznikiem na poziomie modułu) - wraca globalny stan.

### Pytanie do sali

Czy numeracja rezerwacji powinna należeć do fabryki, czy do repozytorium? Co przemawia za każdą opcją?

## Scena s06. Encapsulate Composite with Builder - repertuar dnia

**Temat ze slajdów:** 6.4. Budowniczy dla struktury złożonej (Encapsulate Composite with Builder)
**Katalog:** `typescript/src/workshop/m6/s06_builder` · **Test:** `scripts/warsztat.sh --lang ts test m6/s06` (`S06EquivalenceTest.test.ts`, `S06SolutionTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `WeekendPlanner` składa drzewo dzień - sala - seans ręcznie z `new` i `add`, a węzły są mutowalne. Wprowadzamy `ScheduleBuilder`: najpierw z bieżącą salą, potem z niemutowalnymi węzłami i jednorazowym `build()`, na końcu z zagnieżdżoną funkcją strzałkową dla każdej sali.

**Zasada:** Encapsulate Composite with Builder ukrywa budowę drzewa za API, które mówi "co" zbudować, a nie "jak". Jest uzasadniony, gdy budowa jest wieloetapowa i ma własne niezmienniki (kolejność, pusta grupa, unikalność nazw). Builder jest jednorazowy, a funkcja gałęzi wykonuje się synchronicznie dokładnie raz.

**Efekt:** Wcięcia kodu planera odpowiadają poziomom repertuaru, a gotowego drzewa nie da się zmodyfikować. Unikalność nazw sal to świadomie dodany nowy niezmiennik - start pozwalał na duplikaty, więc dla błędnych danych zachowanie się zmienia.

**Różnica względem Javy:** rekordy z `List.copyOf` to klasy z polami `readonly` i tablicą zamrożoną `Object.freeze([...])`, więc test niemutowalności oczekuje `TypeError` przy `push` (w Javie `UnsupportedOperationException`). Zagnieżdżona klasa `ScheduleBuilder.HallBuilder` to osobna eksportowana klasa `HallBuilder` w tym samym pliku, której konstruktor dostaje listę seansów należącą do `ScheduleBuilder`, a `Consumer<HallBuilder>` to typ `(hall: HallBuilder) => void`. `LinkedHashMap` zastępuje `Map`, który też zachowuje kolejność wstawiania.

### Co widzimy

`WeekendPlanner.plan(date)` buduje drzewo dzień - sala - seans ręcznie: dużo `new` i `add`, a o `day.add(hall2)` łatwo zapomnieć. Kod nie przypomina kształtu repertuaru, a węzły są mutowalne.

```typescript
const hall2 = new Hall('Sala 2');
if (weekend) {
  hall2.add(new Screening('Kraina Lodu', LocalTime.of(10, 0)));
}
hall2.add(new Screening('Amator', LocalTime.of(17, 30)));
day.add(hall2);
```

### Krok 1: klasyczny Builder z bieżącym węzłem

**Zmiany:**

1. Utwórz klasę `ScheduleBuilder`: konstruktor z datą tworzy `DaySchedule`, a pole `current` pamięta bieżącą salę.
2. Dodaj metody: `hall(name)` tworzy `Hall`, dodaje go do dnia i ustawia jako bieżący; `screening(title, hour, minute)` dodaje seans do bieżącej sali, a bez sali rzuca `IllegalStateError('screening without hall')`. Obie zwracają `this`; `build()` zwraca `DaySchedule`.
3. Przepisz `WeekendPlanner.plan` na łańcuch wywołań buildera; seanse weekendowe dodawaj warunkowo przez `builder.screening(...)`. Importy planera: zostaje `import type { LocalDate }` i `import type { DaySchedule }`, dochodzi `ScheduleBuilder`; `LocalTime`, `Hall` i `Screening` znikają. Drzewo (`DaySchedule`, `Hall`, `Screening`) bez zmian w kodzie (tylko komentarze TSDoc).

**Po (`ScheduleBuilder.ts`, nowy plik):**

```typescript
import { IllegalStateError } from '../../../../shared/errors.js';
import { type LocalDate, LocalTime } from '../../../shared/time.js';
import { DaySchedule } from './DaySchedule.js';
import { Hall } from './Hall.js';
import { Screening } from './Screening.js';

/**
 * Klasyczny Builder (Encapsulate Composite with Builder) - pamięta bieżącą salę,
 * więc klient nie operuje węzłami ani add. Drzewo pod spodem bez zmian.
 */
export class ScheduleBuilder {
  private readonly day: DaySchedule;
  private current: Hall | null = null;

  constructor(date: LocalDate) {
    this.day = new DaySchedule(date);
  }

  hall(name: string): this {
    this.current = new Hall(name);
    this.day.add(this.current);
    return this;
  }

  screening(title: string, hour: number, minute: number): this {
    if (this.current === null) {
      throw new IllegalStateError('screening without hall');
    }
    this.current.add(new Screening(title, LocalTime.of(hour, minute)));
    return this;
  }

  build(): DaySchedule {
    return this.day;
  }
}
```

**Przed (`WeekendPlanner.ts`, metoda `plan`):**

```typescript
plan(date: LocalDate): DaySchedule {
  const dayOfWeek = date.dayOfWeek;
  const weekend = dayOfWeek === 'SATURDAY' || dayOfWeek === 'SUNDAY';
  const day = new DaySchedule(date);
  const hall1 = new Hall('Sala 1');
  hall1.add(new Screening('Diuna', LocalTime.of(18, 0)));
  hall1.add(new Screening('Diuna', LocalTime.of(21, 0)));
  day.add(hall1);
  const hall2 = new Hall('Sala 2');
  if (weekend) {
    hall2.add(new Screening('Kraina Lodu', LocalTime.of(10, 0)));
  }
  hall2.add(new Screening('Amator', LocalTime.of(17, 30)));
  day.add(hall2);
  const hall3 = new Hall('Sala 3 VIP');
  if (weekend) {
    hall3.add(new Screening('Amator', LocalTime.of(20, 0)));
  }
  day.add(hall3);
  return day;
}
```

**Po (`WeekendPlanner.ts`, metoda `plan`):**

```typescript
plan(date: LocalDate): DaySchedule {
  const dayOfWeek = date.dayOfWeek;
  const weekend = dayOfWeek === 'SATURDAY' || dayOfWeek === 'SUNDAY';
  const builder = new ScheduleBuilder(date)
    .hall('Sala 1')
    .screening('Diuna', 18, 0)
    .screening('Diuna', 21, 0)
    .hall('Sala 2');
  if (weekend) {
    builder.screening('Kraina Lodu', 10, 0);
  }
  builder.screening('Amator', 17, 30)
    .hall('Sala 3 VIP');
  if (weekend) {
    builder.screening('Amator', 20, 0);
  }
  return builder.build();
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s06` - zielone (sobota i piątek z pustą salą VIP).
**Co powiedzieć:** klient mówi "co" zbudować. Seans przed salą to teraz jawny błąd (`screening without hall`).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s06 0 1`

### Krok 2: niemutowalne drzewo, builder jednorazowy

**Zmiany:**

1. Zamień węzły `Hall` i `DaySchedule` na niezmienne klasy: pola `readonly`, lista dzieci przekazywana w konstruktorze i kopiowana przez `Object.freeze([...])`; metody `add` znikają.
2. Builder zbiera dane w `Map<string, Screening[]>` (zachowuje kolejność wstawiania); `hall(name)` odrzuca powtórzoną nazwę (`duplicate hall: ...`), a węzły powstają dopiero w `build()`.
3. Dodaj flagę `built` i prywatne `requireNotBuilt()` wołane w każdej metodzie - drugie `build()` rzuca `IllegalStateError('builder already used')`.
4. W `Screening` zmień pola konstruktora z `private readonly` na `readonly` (builder i `DaySchedule.render` czytają je z zewnątrz). W `DaySchedule.render` zlicz seanse przez `hall.screenings.length` zamiast `hall.size()`; metody `render` poza tym bez zmian. `WeekendPlanner` bez zmian.

**Przed (`Hall.ts` i `DaySchedule.ts`, części mutowalne):**

```typescript
export class Hall {
  private readonly screenings: Screening[] = [];

  constructor(private readonly name: string) {}

  add(screening: Screening): void {
    this.screenings.push(screening);
  }

  size(): number {
    return this.screenings.length;
  }
  // render() bez zmian
}

export class DaySchedule {
  private readonly halls: Hall[] = [];

  constructor(private readonly date: LocalDate) {}

  add(hall: Hall): void {
    this.halls.push(hall);
  }
  // render() bez zmian
}
```

**Po (`Hall.ts` i `DaySchedule.ts`):**

```typescript
export class Hall {
  readonly screenings: readonly Screening[];

  constructor(readonly name: string, screenings: readonly Screening[]) {
    this.screenings = Object.freeze([...screenings]);
  }
  // render() bez zmian
}

export class DaySchedule {
  readonly halls: readonly Hall[];

  constructor(readonly date: LocalDate, halls: readonly Hall[]) {
    this.halls = Object.freeze([...halls]);
  }

  render(): string {
    let text = `${this.date.toString()} ${this.date.dayOfWeek}\n`;
    let count = 0;
    for (const hall of this.halls) {
      text += hall.render();
      count += hall.screenings.length;
    }
    return `${text}Seansow: ${count}\n`;
  }
}
```

**Po (`ScheduleBuilder.ts`, cała klasa; importy bez zmian):**

```typescript
/**
 * Builder zbiera dane, a drzewo (niezmienne obiekty) powstaje w build(). Builder jest
 * jednorazowy - drugie build() rzuca wyjątek, bo wynik nie może zależeć od późniejszych wywołań.
 */
export class ScheduleBuilder {
  // Map zachowuje kolejność wstawiania (w Javie: LinkedHashMap).
  private readonly halls = new Map<string, Screening[]>();
  private current: Screening[] | null = null;
  private built = false;

  constructor(private readonly date: LocalDate) {}

  hall(name: string): this {
    this.requireNotBuilt();
    if (this.halls.has(name)) {
      throw new IllegalStateError(`duplicate hall: ${name}`);
    }
    this.current = [];
    this.halls.set(name, this.current);
    return this;
  }

  screening(title: string, hour: number, minute: number): this {
    this.requireNotBuilt();
    if (this.current === null) {
      throw new IllegalStateError('screening without hall');
    }
    this.current.push(new Screening(title, LocalTime.of(hour, minute)));
    return this;
  }

  build(): DaySchedule {
    this.requireNotBuilt();
    this.built = true;
    const result: Hall[] = [];
    this.halls.forEach((screenings, name) => result.push(new Hall(name, screenings)));
    return new DaySchedule(this.date, result);
  }

  private requireNotBuilt(): void {
    if (this.built) {
      throw new IllegalStateError('builder already used');
    }
  }
}
```

**Uruchom:** test zielony; `S06SolutionTest` sprawdza jednorazowość i niemutowalność.
**Co powiedzieć:** gdy builder jest jedyną drogą budowy, drzewo może stać się niemutowalne. `readonly` w typie chroni tylko w czasie kompilacji, dopiero `Object.freeze` zatrzymuje `push` w runtime. Unikalność nazw sal to **nowy niezmiennik** - start pozwalał na duplikaty. Taką regułę zatwierdzamy świadomie, bo zmienia zachowanie dla błędnych danych.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s06 1 2`

### Krok 3: zagnieżdżony builder z funkcją strzałkową

**Zmiany:**

1. Dodaj w pliku buildera klasę `HallBuilder` z metodą `screening(title, hour, minute)`, dopisującą seans do listy przekazanej w konstruktorze.
2. Zmień `hall` na `hall(name, content: (hall: HallBuilder) => void)`: metoda tworzy listę seansów, woła funkcję z nowym `HallBuilder` i od razu buduje `Hall` - ukryty stan "bieżąca sala" znika.
3. Zrób konstruktor `ScheduleBuilder` prywatnym; wejściem jest statyczne `ScheduleBuilder.day(date)`. Metoda `screening` i pole `current` znikają z `ScheduleBuilder`; sale zbiera zwykła tablica `private readonly halls: Hall[] = []`, a `build()` zwraca `new DaySchedule(this.date, this.halls)`. Przepisz planera na zagnieżdżone wywołania z funkcją strzałkową dla każdej sali. Drzewo bez zmian.

**Przed:** `ScheduleBuilder.ts` i metoda `plan` jak w blokach Po kroku 2 i kroku 1.

**Po (`ScheduleBuilder.ts`, obie klasy; importy bez zmian):**

```typescript
/**
 * Builder jednej sali - dostaje go lambda przekazana do ScheduleBuilder.hall.
 * (W Javie: zagnieżdżona klasa ScheduleBuilder.HallBuilder z prywatnym konstruktorem;
 * tu klasa obok, zapisująca seanse do listy należącej do ScheduleBuilder.)
 */
export class HallBuilder {
  constructor(private readonly screenings: Screening[]) {}

  screening(title: string, hour: number, minute: number): this {
    this.screenings.push(new Screening(title, LocalTime.of(hour, minute)));
    return this;
  }
}

/**
 * Zagnieżdżony builder - sala konfigurowana lambdą, więc znika ukryty stan
 * "bieżąca sala". Lambda jest wywoływana synchronicznie, dokładnie raz.
 */
export class ScheduleBuilder {
  private readonly halls: Hall[] = [];
  private built = false;

  private constructor(private readonly date: LocalDate) {}

  static day(date: LocalDate): ScheduleBuilder {
    return new ScheduleBuilder(date);
  }

  hall(name: string, content: (hall: HallBuilder) => void): this {
    this.requireNotBuilt();
    if (this.halls.some((hall) => hall.name === name)) {
      throw new IllegalStateError(`duplicate hall: ${name}`);
    }
    const screenings: Screening[] = [];
    content(new HallBuilder(screenings));
    this.halls.push(new Hall(name, screenings));
    return this;
  }

  build(): DaySchedule {
    this.requireNotBuilt();
    this.built = true;
    return new DaySchedule(this.date, this.halls);
  }

  private requireNotBuilt(): void {
    if (this.built) {
      throw new IllegalStateError('builder already used');
    }
  }
}
```

**Po (`WeekendPlanner.ts`, metoda `plan`):**

```typescript
plan(date: LocalDate): DaySchedule {
  const dayOfWeek = date.dayOfWeek;
  const weekend = dayOfWeek === 'SATURDAY' || dayOfWeek === 'SUNDAY';
  return ScheduleBuilder.day(date)
    .hall('Sala 1', (hall) => hall
      .screening('Diuna', 18, 0)
      .screening('Diuna', 21, 0))
    .hall('Sala 2', (hall) => {
      if (weekend) {
        hall.screening('Kraina Lodu', 10, 0);
      }
      hall.screening('Amator', 17, 30);
    })
    .hall('Sala 3 VIP', (hall) => {
      if (weekend) {
        hall.screening('Amator', 20, 0);
      }
    })
    .build();
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** wcięcia kodu odpowiadają poziomom drzewa, a ukryty stan "bieżąca sala" zniknął. Kontrakt funkcji: synchroniczna (nie `async`), wywołana dokładnie raz.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s06 2 3`

### Rozwiązanie i uzasadnienie

Builder jest uzasadniony, bo budowa drzewa jest wieloetapowa i ma niezmienniki (kolejność sal, pusta sala dozwolona, unikalne nazwy). Wynik jest niemutowalny.

### Pułapki

- Builder wielokrotnego użytku, którego `build()` zwraca wewnętrzną tablicę - kolejne wywołania zmieniają już zwrócone drzewo.
- Funkcja zapamiętana i wywołana później (odroczenie) albo `async` - zmienia kolejność i wynik.
- Współdzielone poddrzewo (DAG) - liczy się tyle razy, ile ścieżek do niego prowadzi.

### Pytanie do sali

Czy pusta sala w repertuarze to poprawny stan, czy błąd? Kto powinien o tym zdecydować - builder czy model?

## Scena s07. Move Embellishment to Decorator - dodatki do biletu

**Temat ze slajdów:** 6.6. Dekorator dla dodatków (Move Embellishment to Decorator)
**Katalog:** `typescript/src/workshop/m6/s07_decorator` · **Test:** `scripts/warsztat.sh --lang ts test m6/s07` (`S07EquivalenceTest.test.ts`, `S07SolutionTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `Ticket` ma flagi `vip`, `glasses`, `insurance` i te same `if` w `price()` i `description()`. Wydzielamy interfejs `PricedTicket` i przenosimy każdy dodatek do dekoratora, zaczynając od ubezpieczenia, a łańcuch składamy w `TicketAssembler`.

**Zasada:** Move Embellishment to Decorator przenosi opcjonalny dodatek wokół rdzenia do obiektu, który ma ten sam kontrakt i deleguje do środka. Kolejność owijania jest zachowaniem, więc składa się ją w jednym miejscu. Dekorator nie jest przezroczysty dla `instanceof`, `constructor`, tożsamości i równości strukturalnej.

**Efekt:** Rdzeń biletu nie ma flag, a nowy dodatek to nowa klasa i linia w assemblerze. Kosztem jest utrata pytania o typ: kto chce wiedzieć, czy bilet jest VIP, potrzebuje osobnego API zamiast `instanceof VipSeat`.

**Różnica względem Javy:** dekoratory i rdzeń (w Javie rekordy) to klasy z polami `readonly`, bez `equals`. Asercje `assertNotEquals` z Javy (rekord a jego dekorator, dwa łańcuchy w innej kolejności) to w `S07SolutionTest` `not.toStrictEqual` - równość strukturalna z typem, najbliższa `equals` rekordów; ceny porównujemy przez `Money.equals`.

### Co widzimy

`Ticket` ma flagi `vip`, `glasses`, `insurance` i te same `if` w `price()` i `description()`. Większość biletów nie ma żadnego dodatku, a każdy nowy dodatek to kolejne pole. Opis ma ustaloną kolejność: VIP, okulary, ubezpieczenie.

```typescript
return `${this.title} ${this.format}`
  + (this.vip ? ' +VIP' : '')
  + (this.glasses ? ' +okulary 3D' : '')
  + (this.insurance ? ' +ubezpieczenie' : '');
```

### Krok 1: Extract Interface

**Zmiany:**

1. Utwórz nowy plik `PricedTicket.ts` z interfejsem `PricedTicket` o metodach `price(): Money` i `description(): string` (Extract Interface robimy ręcznie).
2. Dopisz `implements PricedTicket` do klasy `Ticket` (plus `import type { PricedTicket } from './PricedTicket.js';`); reszta klasy bez zmian.
3. Zmień typ wyniku `TicketAssembler.assemble` z `Ticket` na `PricedTicket` (ten sam import) - fabryka będzie mogła zwrócić udekorowany obiekt.

**Po (`PricedTicket.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';

/** Wąski kontrakt wspólny dla rdzenia i przyszłych dekoratorów. */
export interface PricedTicket {
  price(): Money;

  description(): string;
}
```

**Przed (`TicketAssembler.ts`):**

```typescript
export class TicketAssembler {
  assemble(order: TicketOrder): Ticket {
    return new Ticket(order);
  }
}
```

**Po (`TicketAssembler.ts` i nagłówek `Ticket.ts`):**

```typescript
export class TicketAssembler {
  assemble(order: TicketOrder): PricedTicket {
    return new Ticket(order);
  }
}
```

```typescript
export class Ticket implements PricedTicket {
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s07` - zielone.
**Co powiedzieć:** wąski kontrakt, który spełnią i rdzeń, i dekoratory. Składanie w jednym miejscu (assembler).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s07 0 1`

### Krok 2: pierwszy dodatek jako dekorator

**Zmiany:**

1. Utwórz klasę `Insurance implements PricedTicket` z polem `readonly inner: PricedTicket`: `price()` dodaje 4.00 do ceny środka, `description()` dopisuje " +ubezpieczenie" do opisu środka.
2. Usuń z `Ticket` pole `insurance` (deklarację i przypisanie `this.insurance = order.insurance;` w konstruktorze) oraz jego gałęzie w `price()` i `description()` (ręcznie - `npm run typecheck` pokaże resztę użyć).
3. W `TicketAssembler.assemble` owiń rdzeń dekoratorem, gdy `order.insurance` (dodaj import `Insurance`).

**Po (`Insurance.ts`, nowy plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { PricedTicket } from './PricedTicket.js';

/**
 * Pierwszy dodatek jako dekorator. Zaczynamy od ubezpieczenia, bo w opisie jest
 * ostatnie - dekorator dopisuje się na końcu opisu obiektu, który owija.
 * (W Javie: rekord - niezmienny obiekt wartości.)
 */
export class Insurance implements PricedTicket {
  constructor(readonly inner: PricedTicket) {}

  price(): Money {
    return this.inner.price().plus(Money.of('4.00'));
  }

  description(): string {
    return `${this.inner.description()} +ubezpieczenie`;
  }
}
```

**Przed (`Ticket.ts`, metody `price` i `description`):**

```typescript
price(): Money {
  let price = this.base;
  if (this.vip) {
    price = price.plus(Money.of('10.00'));
  }
  if (this.glasses) {
    price = price.plus(Money.of('3.00'));
  }
  if (this.insurance) {
    price = price.plus(Money.of('4.00'));
  }
  return price;
}

description(): string {
  return `${this.title} ${this.format}`
    + (this.vip ? ' +VIP' : '')
    + (this.glasses ? ' +okulary 3D' : '')
    + (this.insurance ? ' +ubezpieczenie' : '');
}
```

**Po (`Ticket.ts`, metody `price` i `description`):**

```typescript
price(): Money {
  let price = this.base;
  if (this.vip) {
    price = price.plus(Money.of('10.00'));
  }
  if (this.glasses) {
    price = price.plus(Money.of('3.00'));
  }
  return price;
}

description(): string {
  return `${this.title} ${this.format}`
    + (this.vip ? ' +VIP' : '')
    + (this.glasses ? ' +okulary 3D' : '');
}
```

**Po (`TicketAssembler.ts`, metoda `assemble`):**

```typescript
assemble(order: TicketOrder): PricedTicket {
  let ticket: PricedTicket = new Ticket(order);
  if (order.insurance) {
    ticket = new Insurance(ticket);
  }
  return ticket;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** zaczynamy od ubezpieczenia, bo w opisie jest **ostatnie** - dekorator dopisuje się na końcu. Gdybyśmy zaczęli od VIP, opis zmieniłby kolejność i test "wszystkie dodatki" by to złapał. Kolejność dekoratorów jest kontraktem.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s07 1 2`

### Krok 3: pozostałe dodatki, czysty rdzeń

**Zmiany:**

1. Utwórz dekoratory `VipSeat` (+10.00, " +VIP") i `Glasses3D` (+3.00, " +okulary 3D") na wzór `Insurance`.
2. Odchudź rdzeń: `Ticket` staje się niezmienną klasą `Ticket(title, format, base)` bez flag; `price()` zwraca `base`, `description()` tylko tytuł i format.
3. W assemblerze owijaj w ustalonej kolejności: rdzeń, VIP, okulary, ubezpieczenie (dodaj importy `VipSeat` i `Glasses3D`). Decyzja "czy okulary potrzebne" (format 3D i brak własnych) zostaje w assemblerze. `Insurance` i `PricedTicket` bez zmian.

**Przed (`Ticket.ts`, pola, konstruktor i metody z kroku 2):**

```typescript
export class Ticket implements PricedTicket {
  private readonly title: string;
  private readonly format: string;
  private readonly base: Money;
  private readonly vip: boolean;
  private readonly glasses: boolean;

  constructor(order: TicketOrder) {
    this.title = order.title;
    this.format = order.format;
    this.base = order.base;
    this.vip = order.vip;
    this.glasses = order.format === '3D' && !order.ownGlasses;
  }
  // price() i description() z gałęziami vip i glasses - jak w bloku Po kroku 2
}
```

**Po (`VipSeat.ts`, nowy plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { PricedTicket } from './PricedTicket.js';

/** Dopłata za miejsce VIP jako dekorator. */
export class VipSeat implements PricedTicket {
  constructor(readonly inner: PricedTicket) {}

  price(): Money {
    return this.inner.price().plus(Money.of('10.00'));
  }

  description(): string {
    return `${this.inner.description()} +VIP`;
  }
}
```

**Po (`Glasses3D.ts`, nowy plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { PricedTicket } from './PricedTicket.js';

/** Okulary 3D jako dekorator; decyzja "czy potrzebne" została w fabryce. */
export class Glasses3D implements PricedTicket {
  constructor(readonly inner: PricedTicket) {}

  price(): Money {
    return this.inner.price().plus(Money.of('3.00'));
  }

  description(): string {
    return `${this.inner.description()} +okulary 3D`;
  }
}
```

**Po (`Ticket.ts`, cały plik):**

```typescript
import type { Money } from '../../../shared/Money.js';
import type { PricedTicket } from './PricedTicket.js';

/** Czysty rdzeń - tylko to, co ma każdy bilet. Bez flag. (W Javie: rekord.) */
export class Ticket implements PricedTicket {
  constructor(
    readonly title: string,
    readonly format: string,
    readonly base: Money,
  ) {}

  price(): Money {
    return this.base;
  }

  description(): string {
    return `${this.title} ${this.format}`;
  }
}
```

**Po (`TicketAssembler.ts`, metoda `assemble`):**

```typescript
assemble(order: TicketOrder): PricedTicket {
  let ticket: PricedTicket = new Ticket(order.title, order.format, order.base);
  if (order.vip) {
    ticket = new VipSeat(ticket);
  }
  if (order.format === '3D' && !order.ownGlasses) {
    ticket = new Glasses3D(ticket);
  }
  if (order.insurance) {
    ticket = new Insurance(ticket);
  }
  return ticket;
}
```

**Uruchom:** test zielony; `S07SolutionTest` dokumentuje granice przezroczystości.
**Co powiedzieć:** `ticket instanceof VipSeat` zwraca `false`, gdy VIP jest owinięty ubezpieczeniem. Udekorowany bilet nie jest też strukturalnie równy rdzeniowi (`not.toStrictEqual`). Kto pyta o typ albo tożsamość, potrzebuje innego API (np. `features()`).
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s07 2 3`

### Rozwiązanie i uzasadnienie

Rdzeń bez flag, trzy dekoratory z tym samym kontraktem, łańcuch składany w jednej fabryce w ustalonej kolejności.

### Pułapki

- Własna metoda `equals` w dekoratorze ślepo delegująca do `inner` - łamie symetrię (`core.equals(vip)` różne od `vip.equals(core)`).
- Kod sprawdzający `instanceof`, `constructor.name`, używający obiektu jako klucza `Map`/`WeakMap` albo serializujący go `JSON.stringify` - dekorator nie jest przezroczysty.
- Dekorator z efektem ubocznym (audyt), którego błąd zasłania błąd rdzenia.

### Pytanie do sali

Kasa chce wydrukować "Miejsce VIP" na bilecie. Jak to zrobić, nie używając `instanceof VipSeat`?

## Scena s08. Replace State-Altering Conditionals with State - status rezerwacji

**Temat ze slajdów:** 6.7. Stan: wynik
**Katalog:** `typescript/src/workshop/m6/s08_state` · **Test:** `scripts/warsztat.sh --lang ts test m6/s08` (`S08EquivalenceTest.test.ts`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** `Reservation` w każdej operacji sprawdza i zmienia pole statusu, więc reguły przejść są rozsiane po metodach. Zaczynamy od tabeli przejść w teście, zastępujemy pole obiektem stanu i przenosimy `pay`, `use`, `expire`, `cancel` do stanów po jednej akcji.

**Zasada:** State pasuje, gdy zachowanie operacji zależy od bieżącego stanu obiektu i zmienia się razem z przejściami. Kontekst deleguje do obiektu stanu, a niedozwolone przejście domyślnie rzuca wyjątek - pusta metoda po cichu zmieniłaby zachowanie. Od Strategy różni się tym, że stan zmienia się w czasie życia obiektu, zwykle na skutek jego własnych operacji.

**Efekt:** Tabelę przejść da się przeczytać z kodu stanów, a `Reservation` tylko deleguje i przechowuje dane. Kolejność "obciążenie - zmiana stanu - efekt" zostaje jak w start, więc awaria bramki nadal zostawia rezerwację w stanie NEW.

**Różnica względem Javy:** Java buduje stany z prywatnego `sealed interface ReservationState` z metodami `default` i enumów-singletonów (`NewState.INSTANCE`, `PaidState.INSTANCE`, `ClosedState.USED/EXPIRED/CANCELLED`). TypeScript nie ma metod domyślnych w interfejsie ani enumów z zachowaniem, więc stan to niezmienny obiekt z polem `status` i przejściami jako funkcjami `(reservation: Reservation) => void`. Tworzy go funkcja `state(status, allowed)`, która wypełnia wszystkie przejścia domyślnie wyjątkiem i nadpisuje tylko dozwolone. Stany są polami `private static readonly` klasy `Reservation` - dzięki temu ich funkcje mogą wołać prywatne `charge`, `moveTo` i `record` (TypeScript nie ma widoczności pakietowej). Komunikaty są jak w Javie: `cannot pay in PAID`.

### Co widzimy

`Reservation` ma pole `currentStatus` i w każdej operacji (`pay`, `use`, `expire`, `cancel`) warunki sprawdzające i zmieniające status. Reguły przejść NEW -> PAID -> USED, NEW -> EXPIRED, NEW/PAID -> CANCELLED są rozsiane po metodach. `pay` najpierw obciąża bramkę, potem zmienia stan: gdy bramka rzuci wyjątek, rezerwacja zostaje NEW.

```typescript
cancel(): void {
  if (this.currentStatus === Status.NEW) {
    this.currentStatus = Status.CANCELLED;
    this.effectList.push('seats released');
  } else if (this.currentStatus === Status.PAID) {
    this.currentStatus = Status.CANCELLED;
    this.effectList.push('refund');
    this.effectList.push('seats released');
  } else {
    throw new IllegalStateError(`cannot cancel in ${this.currentStatus}`);
  }
}
```

**Najpierw tabela przejść.** `S08EquivalenceTest` zawiera tabelę 5 stanów x 4 akcje (20 wierszy) plus przypadek awarii bramki. Każdy wiersz sprawdza status końcowy, efekty w kolejności i komunikat wyjątku. Pokaż ją na rzutniku przed pierwszym ruchem.

### Krok 1: obiekt stanu zamiast pola status

**Zmiany:**

1. W pliku `Reservation.ts` dodaj prywatny dla modułu (bez `export`) interfejs `ReservationState` z jednym polem `readonly status: Status`.
2. Dodaj w `Reservation` stany jako stałe `private static readonly NEW`, `PAID`, `USED`, `EXPIRED`, `CANCELLED` - na razie literały obiektów, np. `{ status: Status.NEW }`.
3. Pole `currentStatus` (w Javie `status` - tu nazwa jest zajęta przez metodę `status()` z kontraktu `ReservationActions`) zastąp polem `state = Reservation.NEW`; warunki porównują `this.state.status`.
4. Wyodrębnij obciążenie bramki, zmianę stanu i zapis efektu do prywatnych metod `charge()`, `moveTo(next)`, `record(effect)` (Extract Method). Metoda `status()` zwraca `this.state.status`; `effects()`, konstruktor i importy bez zmian.

**Przed (start, metody `pay`, `use`, `expire`, `status`; `cancel` wyżej w "Co widzimy"):**

```typescript
private currentStatus = Status.NEW;

pay(): void {
  if (this.currentStatus !== Status.NEW) {
    throw new IllegalStateError(`cannot pay in ${this.currentStatus}`);
  }
  this.payments.charge(this.id);
  this.currentStatus = Status.PAID;
  this.effectList.push('charged');
}

use(): void {
  if (this.currentStatus !== Status.PAID) {
    throw new IllegalStateError(`cannot use in ${this.currentStatus}`);
  }
  this.currentStatus = Status.USED;
  this.effectList.push('gate opened');
}

expire(): void {
  if (this.currentStatus !== Status.NEW) {
    throw new IllegalStateError(`cannot expire in ${this.currentStatus}`);
  }
  this.currentStatus = Status.EXPIRED;
  this.effectList.push('seats released');
}

status(): Status {
  return this.currentStatus;
}
```

**Po (`Reservation.ts` - interfejs nad klasą i cała klasa poza `effects()` i konstruktorem):**

```typescript
/** Obiekt stanu - na razie zna tylko swój Status. */
interface ReservationState {
  readonly status: Status;
}

export class Reservation implements ReservationActions {
  private static readonly NEW: ReservationState = { status: Status.NEW };
  private static readonly PAID: ReservationState = { status: Status.PAID };
  // Stany końcowe - żadne przejście nie jest dozwolone.
  private static readonly USED: ReservationState = { status: Status.USED };
  private static readonly EXPIRED: ReservationState = { status: Status.EXPIRED };
  private static readonly CANCELLED: ReservationState = { status: Status.CANCELLED };

  private readonly effectList: string[] = [];
  private state = Reservation.NEW;

  constructor(private readonly id: string, private readonly payments: Payments) {}

  pay(): void {
    if (this.state.status !== Status.NEW) {
      throw new IllegalStateError(`cannot pay in ${this.state.status}`);
    }
    this.charge();
    this.moveTo(Reservation.PAID);
    this.record('charged');
  }

  use(): void {
    if (this.state.status !== Status.PAID) {
      throw new IllegalStateError(`cannot use in ${this.state.status}`);
    }
    this.moveTo(Reservation.USED);
    this.record('gate opened');
  }

  expire(): void {
    if (this.state.status !== Status.NEW) {
      throw new IllegalStateError(`cannot expire in ${this.state.status}`);
    }
    this.moveTo(Reservation.EXPIRED);
    this.record('seats released');
  }

  cancel(): void {
    if (this.state.status === Status.NEW) {
      this.moveTo(Reservation.CANCELLED);
      this.record('seats released');
    } else if (this.state.status === Status.PAID) {
      this.moveTo(Reservation.CANCELLED);
      this.record('refund');
      this.record('seats released');
    } else {
      throw new IllegalStateError(`cannot cancel in ${this.state.status}`);
    }
  }

  status(): Status {
    return this.state.status;
  }

  // effects() bez zmian

  private charge(): void {
    this.payments.charge(this.id);
  }

  private moveTo(next: ReservationState): void {
    this.state = next;
  }

  private record(effect: string): void {
    this.effectList.push(effect);
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s08` - 84 testy zielone.
**Co powiedzieć:** stany końcowe USED, EXPIRED i CANCELLED zachowują się tak samo (każde przejście jest błędem) - różnią się tylko statusem.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s08 0 1`

### Krok 2: pay i use do stanów

**Zmiany:**

1. Dodaj typ `Transition = (reservation: Reservation) => void` i rozszerz interfejs stanu o przejścia `pay` i `use` typu `Transition`.
2. Napisz funkcję `state(status, allowed)`, która dla każdego przejścia wstawia domyślnie funkcję rzucającą `cannot <akcja> in <status>`, a potem nakłada dozwolone (`...allowed`).
3. Twórz stany przez `state(...)`: w `NEW` podaj `pay`, w `PAID` - `use`, przenosząc ciała gałęzi z metod kontekstu (kolejność: obciążenie, zmiana stanu, efekt). Stany końcowe to `state(Status.USED)` itd. bez przejść.
4. Metody kontekstu `pay` i `use` tylko delegują: `this.state.pay(this)`, `this.state.use(this)`. Metody `expire` i `cancel` zostają na razie bez zmian.

**Przed:** interfejs `ReservationState`, stałe stanów i metody `pay`/`use` - jak w bloku Po kroku 1.

**Po (góra pliku - typ, interfejs i funkcja `state`):**

```typescript
type Transition = (reservation: Reservation) => void;

interface ReservationState {
  readonly status: Status;
  readonly pay: Transition;
  readonly use: Transition;
}

/** Domyślne przejście rzuca wyjątek (nie jest puste!) - stan podaje tylko dozwolone przejścia. */
function state(status: Status, allowed: Partial<Omit<ReservationState, 'status'>> = {}): ReservationState {
  const invalid = (action: string): Transition => () => {
    throw new IllegalStateError(`cannot ${action} in ${status}`);
  };
  return { status, pay: invalid('pay'), use: invalid('use'), ...allowed };
}
```

**Po (stałe stanów w `Reservation`):**

```typescript
private static readonly NEW: ReservationState = state(Status.NEW, {
  pay: (reservation) => {
    reservation.charge();
    reservation.moveTo(Reservation.PAID);
    reservation.record('charged');
  },
});

private static readonly PAID: ReservationState = state(Status.PAID, {
  use: (reservation) => {
    reservation.moveTo(Reservation.USED);
    reservation.record('gate opened');
  },
});

// Stany końcowe - żadne przejście nie jest dozwolone.
private static readonly USED = state(Status.USED);
private static readonly EXPIRED = state(Status.EXPIRED);
private static readonly CANCELLED = state(Status.CANCELLED);
```

**Po (metody kontekstu):**

```typescript
pay(): void {
  this.state.pay(this);
}

use(): void {
  this.state.use(this);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** domyślne przejście **rzuca wyjątek**, nie jest puste - pusta funkcja po cichu zmieniłaby zachowanie niedozwolonych przejść. Kolejność "obciążenie - zmiana stanu - efekt" zostaje dokładnie jak w start; test awarii bramki to pilnuje.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s08 1 2`

### Krok 3: expire i cancel do stanów

**Zmiany:**

1. Dodaj do interfejsu stanu przejścia `expire` i `cancel`, a w funkcji `state` ich domyślne warianty rzucające wyjątek.
2. Przenieś ciała gałęzi do stanów: `expire` i `cancel` do `NEW` (zwolnienie miejsc), `cancel` do `PAID` (zwrot i zwolnienie) - warunek `if/else if` z `cancel` rozkłada się na dwa stany.
3. Metody kontekstu `expire` i `cancel` tylko delegują do `this.state`.

**Przed (metody kontekstu z kroku 2):**

```typescript
expire(): void {
  if (this.state.status !== Status.NEW) {
    throw new IllegalStateError(`cannot expire in ${this.state.status}`);
  }
  this.moveTo(Reservation.EXPIRED);
  this.record('seats released');
}

cancel(): void {
  if (this.state.status === Status.NEW) {
    this.moveTo(Reservation.CANCELLED);
    this.record('seats released');
  } else if (this.state.status === Status.PAID) {
    this.moveTo(Reservation.CANCELLED);
    this.record('refund');
    this.record('seats released');
  } else {
    throw new IllegalStateError(`cannot cancel in ${this.state.status}`);
  }
}
```

**Po (interfejs i funkcja `state`):**

```typescript
interface ReservationState {
  readonly status: Status;
  readonly pay: Transition;
  readonly use: Transition;
  readonly expire: Transition;
  readonly cancel: Transition;
}

function state(status: Status, allowed: Partial<Omit<ReservationState, 'status'>> = {}): ReservationState {
  const invalid = (action: string): Transition => () => {
    throw new IllegalStateError(`cannot ${action} in ${status}`);
  };
  return {
    status,
    pay: invalid('pay'),
    use: invalid('use'),
    expire: invalid('expire'),
    cancel: invalid('cancel'),
    ...allowed,
  };
}
```

**Po (stany `NEW` i `PAID`; stany końcowe bez zmian):**

```typescript
private static readonly NEW: ReservationState = state(Status.NEW, {
  pay: (reservation) => {
    reservation.charge();
    reservation.moveTo(Reservation.PAID);
    reservation.record('charged');
  },
  expire: (reservation) => {
    reservation.moveTo(Reservation.EXPIRED);
    reservation.record('seats released');
  },
  cancel: (reservation) => {
    reservation.moveTo(Reservation.CANCELLED);
    reservation.record('seats released');
  },
});

private static readonly PAID: ReservationState = state(Status.PAID, {
  use: (reservation) => {
    reservation.moveTo(Reservation.USED);
    reservation.record('gate opened');
  },
  cancel: (reservation) => {
    reservation.moveTo(Reservation.CANCELLED);
    reservation.record('refund');
    reservation.record('seats released');
  },
});
```

**Po (metody kontekstu):**

```typescript
expire(): void {
  this.state.expire(this);
}

cancel(): void {
  this.state.cancel(this);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** tabelę przejść da się teraz przeczytać z kodu stanów - każdy stan wymienia tylko swoje dozwolone przejścia. Stany są bezstanowymi stałymi, dane zostają w `Reservation`.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s08 2 3`

### Rozwiązanie i uzasadnienie

Kontekst tylko deleguje. Każdy stan nadpisuje wyłącznie dozwolone przejścia, reszta rzuca wyjątek z tym samym komunikatem co start, a stan po błędzie się nie zmienia.

### Pułapki

- Zmiana stanu przed efektem zewnętrznym (albo odwrotnie) "przy okazji" - to inna semantyka przy awarii.
- Asynchroniczna bramka (`await payments.charge(...)`) - między sprawdzeniem stanu a przejściem może wejść `cancel`; jednowątkowość JavaScriptu nie daje atomowości przejścia przez `await`.
- Przy dwóch stanach i jednej akcji `switch` bywa czytelniejszy niż obiekty stanów.
- Kilka niezależnych osi stanu (płatność, obecność) w jednym zestawie stanów - eksplozja kombinacji.

### Pytanie do sali

Czym różni się State od Strategy, skoro oba to "obiekt, któremu delegujemy"?

## Scena s09. Replace Hard-coded Notifications with Observer - po opłaceniu

**Temat ze slajdów:** 6.8. Obserwator (Replace Hard-coded Notifications with Observer)
**Katalog:** `typescript/src/workshop/m6/s09_observer` · **Test:** `scripts/warsztat.sh --lang ts test m6/s09` (`S09EquivalenceTest.test.ts`, `S09SolutionTest.test.ts`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** `PaymentService.confirm` po zapisaniu opłaty na sztywno wysyła mail, SMS i nalicza punkty lojalnościowe. Wprowadzamy zdarzenie `ReservationPaid`, zamieniamy trzech odbiorców na implementacje `PaymentListener`, a subskrypcje przenosimy do korzenia kompozycji `PaymentServices`.

**Zasada:** Observer odwraca zależność: publikujący zna tylko interfejs odbiorcy, a odbiorcy są do niego rejestrowani z zewnątrz. Kontrakt musi być jawny - synchroniczność, kolejność, polityka błędów (tu fail-fast) i wyrejestrowanie. Dodanie nowych odbiorców to rozszerzenie zachowania, a nie część refaktoryzacji.

**Efekt:** Serwis nie importuje `Mailer`, `SmsGateway` ani `LoyaltyProgram`, a odbiorcy są wołani w kolejności subskrypcji jak w start. Zostaje ta sama semantyka błędów: awaria SMS przerywa naliczanie punktów, a jej zmiana byłaby osobną decyzją.

**Różnica względem Javy:** `Subscription extends AutoCloseable` to interfejs z `close()` (bez `Symbol.dispose`/`using` - lib ES2023 ich nie ma). `CopyOnWriteArrayList` zastępuje pole z niezmienną tablicą podmienianą przy `subscribe`/`close` (kopia przy zapisie, pętla iteruje po migawce), a `AtomicBoolean` - zwykła zmienna w domknięciu, bo JavaScript jest jednowątkowy. Prywatna zagnieżdżona klasa `Registration` to klasa prywatna modułu. Odbiorcy z testów to literały `{ onPaid: ... }`, a punkty liczy `Math.trunc(amount.trunc().toNumber() / 10)`.

### Co widzimy

Serwis powstaje w korzeniu kompozycji `PaymentServices.standard(mailer, sms, loyalty)`. `PaymentService.confirm` zapisuje opłatę, a potem na sztywno wysyła mail, SMS i nalicza punkty lojalnościowe (1 pkt za pełne 10.00). Semantyka do zachowania: **kolejność** mail - SMS - punkty i **fail-fast**: wyjątek w SMS przerywa, punkty nie są naliczone, ale opłata jest już zapisana.

```typescript
this.paidList.push(payment.reservationId);
this.mailer.send(payment.email,
  `Potwierdzenie platnosci ${payment.reservationId}: ${payment.amount.toString()}`);
this.sms.send(payment.phone, `Oplacono ${payment.reservationId}`);
this.loyalty.addPoints(payment.email, Math.trunc(payment.amount.amount.trunc().toNumber() / 10));
```

Test używa fake'ów zapisujących do wspólnego logu i sprawdza kolejność oraz awarie w mailu i SMS.

### Krok 1: zdarzenie i Extract Method

**Zmiany:**

1. Utwórz niezmienną klasę zdarzenia `ReservationPaid` z polami `readonly`: `reservationId`, `email`, `phone`, `amount`.
2. Wyodrębnij trzy powiadomienia z `confirm` do prywatnej metody `notifyPaid` (Extract Method).
3. Zmień parametry `notifyPaid` na jeden `event: ReservationPaid` i czytaj dane ze zdarzenia; `confirm` tworzy zdarzenie i je przekazuje. W `PaymentService.ts` dodaj import `ReservationPaid`; `PaymentServices` bez zmian.

**Po (`ReservationPaid.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';

/** Zdarzenie - fakt "rezerwacja opłacona" z danymi potrzebnymi odbiorcom. */
export class ReservationPaid {
  constructor(
    readonly reservationId: string,
    readonly email: string,
    readonly phone: string,
    readonly amount: Money,
  ) {}
}
```

**Przed (`PaymentService.ts`, koniec metody `confirm`):**

```typescript
this.paidList.push(payment.reservationId);
this.mailer.send(payment.email,
  `Potwierdzenie platnosci ${payment.reservationId}: ${payment.amount.toString()}`);
this.sms.send(payment.phone, `Oplacono ${payment.reservationId}`);
this.loyalty.addPoints(payment.email, Math.trunc(payment.amount.amount.trunc().toNumber() / 10));
```

**Po (`PaymentService.ts`, koniec `confirm` i nowa metoda `notifyPaid`):**

```typescript
this.paidList.push(payment.reservationId);
this.notifyPaid(new ReservationPaid(
  payment.reservationId, payment.email, payment.phone, payment.amount));
```

```typescript
private notifyPaid(event: ReservationPaid): void {
  this.mailer.send(event.email,
    `Potwierdzenie platnosci ${event.reservationId}: ${event.amount.toString()}`);
  this.sms.send(event.phone, `Oplacono ${event.reservationId}`);
  this.loyalty.addPoints(event.email, Math.trunc(event.amount.amount.trunc().toNumber() / 10));
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s09` - zielone.
**Co powiedzieć:** zdarzenie to fakt z danymi potrzebnymi odbiorcom. Jeszcze nic nie jest dynamiczne.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s09 0 1`

### Krok 2: odbiorcy jako obserwatorzy

**Zmiany:**

1. Utwórz interfejs `PaymentListener` z metodą `onPaid(event: ReservationPaid)`.
2. Utwórz trzy klasy odbiorców: `MailConfirmation`, `SmsConfirmation`, `LoyaltyPoints` - każda dostaje swoją zależność w konstruktorze i ma w `onPaid` jedną linię przeniesioną z `notifyPaid`.
3. W konstruktorze serwisu zbuduj zamrożoną tablicę odbiorców w starej kolejności (mail, SMS, punkty); sygnatura konstruktora bez zmian.
4. `notifyPaid` to pętla po odbiorcach **bez** `try/catch`. W `PaymentService.ts` dochodzą importy `LoyaltyPoints`, `MailConfirmation`, `SmsConfirmation` i `import type { PaymentListener }`.

**Przed:** konstruktor z trzema polami `private readonly` i metoda `notifyPaid` z trzema wywołaniami - jak w bloku Po kroku 1.

**Po (`PaymentListener.ts`, nowy plik):**

```typescript
import type { ReservationPaid } from './ReservationPaid.js';

/** Kontrakt obserwatora - subject zna tylko ten interfejs. Wywołanie synchroniczne. */
export interface PaymentListener {
  onPaid(event: ReservationPaid): void;
}
```

**Po (`MailConfirmation.ts`, nowy plik):**

```typescript
import type { Mailer } from '../Mailer.js';
import type { PaymentListener } from './PaymentListener.js';
import type { ReservationPaid } from './ReservationPaid.js';

/** Obserwator - potwierdzenie mailem. */
export class MailConfirmation implements PaymentListener {
  constructor(readonly mailer: Mailer) {}

  onPaid(event: ReservationPaid): void {
    this.mailer.send(event.email,
      `Potwierdzenie platnosci ${event.reservationId}: ${event.amount.toString()}`);
  }
}
```

**Po (`SmsConfirmation.ts`, nowy plik):**

```typescript
import type { SmsGateway } from '../SmsGateway.js';
import type { PaymentListener } from './PaymentListener.js';
import type { ReservationPaid } from './ReservationPaid.js';

/** Obserwator - potwierdzenie SMS. */
export class SmsConfirmation implements PaymentListener {
  constructor(readonly sms: SmsGateway) {}

  onPaid(event: ReservationPaid): void {
    this.sms.send(event.phone, `Oplacono ${event.reservationId}`);
  }
}
```

**Po (`LoyaltyPoints.ts`, nowy plik):**

```typescript
import type { LoyaltyProgram } from '../LoyaltyProgram.js';
import type { PaymentListener } from './PaymentListener.js';
import type { ReservationPaid } from './ReservationPaid.js';

/** Obserwator - 1 punkt za każde pełne 10.00. */
export class LoyaltyPoints implements PaymentListener {
  constructor(readonly loyalty: LoyaltyProgram) {}

  onPaid(event: ReservationPaid): void {
    this.loyalty.addPoints(event.email, Math.trunc(event.amount.amount.trunc().toNumber() / 10));
  }
}
```

**Po (`PaymentService.ts`, pola, konstruktor i `notifyPaid`):**

```typescript
export class PaymentService {
  private readonly listeners: readonly PaymentListener[];
  private readonly paidList: string[] = [];

  constructor(mailer: Mailer, sms: SmsGateway, loyalty: LoyaltyProgram) {
    this.listeners = Object.freeze([
      new MailConfirmation(mailer), new SmsConfirmation(sms), new LoyaltyPoints(loyalty)]);
  }

  // confirm() bez zmian

  private notifyPaid(event: ReservationPaid): void {
    for (const listener of this.listeners) {
      listener.onPaid(event);
    }
  }

  // paid() bez zmian
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** konstruktor bez zmian, relacja wciąż "ci sami trzej odbiorcy" - to nadal czysta refaktoryzacja.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s09 1 2`

### Krok 3: subscribe i korzeń kompozycji

**Zmiany:**

1. Dodaj interfejs `Subscription` z metodą `close()` oraz prywatną dla modułu klasę `Registration` opakowującą słuchacza (osobny obiekt na każde `subscribe`).
2. Dodaj w serwisie metodę `subscribe(listener)`: tworzy rejestrację, podmienia niezmienną tablicę rejestracji na kopię z nowym wpisem i zwraca `Subscription` z idempotentnym `close()` (usuwa rejestrację po tożsamości).
3. Usuń konstruktor z trzema zależnościami (staje się bezargumentowy) i pole `listeners` z gotowymi odbiorcami; pętlę powiadomień przenieś do `confirm`.
4. W korzeniu kompozycji `PaymentServices.standard(...)` utwórz serwis i zasubskrybuj trzech odbiorców w starej kolejności (importy klas odbiorców przenoszą się z `PaymentService.ts` do `PaymentServices.ts`; w serwisie zostają `IllegalArgumentError`, `requireNonNull`, `Payment`, `PaymentListener`, `ReservationPaid` i `Subscription`).

**Przed (`PaymentService.ts`):** pola, konstruktor i `notifyPaid` - jak w bloku Po kroku 2.

**Przed (`PaymentServices.ts`, metoda `standard`):**

```typescript
static standard(mailer: Mailer, sms: SmsGateway, loyalty: LoyaltyProgram): PaymentService {
  return new PaymentService(mailer, sms, loyalty);
}
```

**Po (`Subscription.ts`, nowy plik):**

```typescript
/** Uchwyt subskrypcji - close() wyrejestrowuje, idempotentnie. */
export interface Subscription {
  close(): void;
}
```

**Po (`PaymentService.ts`, klasa `Registration` nad serwisem oraz pola, `subscribe` i `confirm`):**

```typescript
/** Osobny obiekt na każde subscribe - ten sam obiekt słuchacza zapisany dwa razy to dwie rejestracje. */
class Registration {
  constructor(readonly listener: PaymentListener) {}
}

export class PaymentService {
  private listeners: readonly Registration[] = [];
  private readonly paidList: string[] = [];

  subscribe(listener: PaymentListener): Subscription {
    const registration = new Registration(requireNonNull(listener, 'listener'));
    // kopia przy zapisie (w Javie: CopyOnWriteArrayList) - trwająca pętla widzi starą migawkę
    this.listeners = [...this.listeners, registration];
    let active = true;
    return {
      close: () => {
        if (active) {
          active = false;
          this.listeners = this.listeners.filter((r) => r !== registration);
        }
      },
    };
  }

  confirm(payment: Payment): void {
    if (payment.amount.amount.lte(0)) {
      throw new IllegalArgumentError('amount must be positive');
    }
    this.paidList.push(payment.reservationId);
    const event = new ReservationPaid(
      payment.reservationId, payment.email, payment.phone, payment.amount);
    for (const registration of this.listeners) {
      registration.listener.onPaid(event);
    }
  }

  // paid() bez zmian
}
```

**Po (`PaymentServices.ts`, metoda `standard`):**

```typescript
static standard(mailer: Mailer, sms: SmsGateway, loyalty: LoyaltyProgram): PaymentService {
  const service = new PaymentService();
  service.subscribe(new MailConfirmation(mailer));
  service.subscribe(new SmsConfirmation(sms));
  service.subscribe(new LoyaltyPoints(loyalty));
  return service;
}
```

**Uruchom:** test zielony; `S09SolutionTest` pokazuje podwójną subskrypcję, idempotentne wyrejestrowanie i nowego odbiorcę.
**Co powiedzieć:** każde `subscribe` tworzy osobny obiekt `Registration`, a `close` usuwa go po tożsamości (`r !== registration`). Gdybyśmy trzymali samego słuchacza i filtrowali po nim, zamknięcie jednej z dwóch subskrypcji tego samego słuchacza usunęłoby obie. Dodanie czwartego odbiorcy (push) to już **rozszerzenie** zachowania, zatwierdzane osobno.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s09 2 3`

### Rozwiązanie i uzasadnienie

Serwis zna tylko `PaymentListener`. Kontrakt jest jawny: synchronicznie, w kolejności subskrypcji, fail-fast, iteracja po migawce.

### Pułapki

- "Przy okazji" dodany `try/catch` wokół każdego odbiorcy - zmienia politykę błędów (punkty naliczone mimo awarii SMS).
- Asynchroniczne powiadamianie (`queueMicrotask`, `setTimeout`, odbiorca `async` bez `await`) - inna kolejność, a błąd odbiorcy ląduje jako nieobsłużone odrzucenie zamiast przerwać `confirm`.
- Odbiorca usunięty w trakcie publikacji może być jeszcze wywołany w bieżącej (migawka).
- Niezamknięta subskrypcja trzyma przy życiu graf obiektów.

### Pytanie do sali

Czy błąd wysyłki SMS powinien przerywać naliczanie punktów? Kto o tym decyduje i gdzie to zapisać?

## Scena s10. Replace Implicit Tree with Composite - zestawy baru

**Temat ze slajdów:** 6.9. Kompozyt zamiast ukrytego drzewa (Replace Implicit Tree with Composite)
**Katalog:** `typescript/src/workshop/m6/s10_implicittree` · **Test:** `scripts/warsztat.sh --lang ts test m6/s10` (`S10EquivalenceTest.test.ts`, `S10DifferentialTest.test.ts`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** Zestaw combo to zagnieżdżona tablica, w której pierwszy element jest nazwą, a `BarMenu` powtarza sprawdzanie typu elementu (`typeof`, `Array.isArray`). Budujemy obok jawny Composite (`Product`, `Combo`) z mapperem ze starego formatu, a potem przenosimy na niego `price` i `render` po jednej operacji.

**Zasada:** Replace Implicit Tree with Composite zamienia drzewo ukryte w konwencji danych na jawne typy liścia i węzła. Mapper tłumaczy stary format i zgłasza błąd dla danych, których nie da się wiernie odwzorować. Stara i nowa reprezentacja żyją obok siebie, a test różnicowy potwierdza zgodność, ale nie zastępuje niezależnych oczekiwań.

**Efekt:** `BarMenu` nie sprawdza już typów elementów, a komunikaty błędów zostają jak w start. Format trwały (zagnieżdżone tablice) się nie zmienia - jego zmiana to osobna decyzja z osobnym testem.

**Różnica względem Javy:** `List<?>` to `readonly unknown[]`, a `instanceof String`/`instanceof List` - `typeof element === 'string'` i `Array.isArray(element)`. `sealed interface MenuItem permits Product, Combo` to unia `type MenuItem = Product | Combo`. `StringBuilder` w `render(depth, text)` zastępuje bufor `string[]` łączony `join('')`, a prywatne przeciążenie `render` w `BarMenu` nazywa się `renderTo`. `Product` przechowuje cenę w polu `amount` i udostępnia metodę `price()` (pole i metoda nie mogą mieć tej samej nazwy). Test różnicowy używa klasy `JavaRandom` - wiernej kopii generatora `java.util.Random` - więc losuje dokładnie te same 500 drzew co w Javie.

### Co widzimy

Zestaw combo to zagnieżdżona tablica: pierwszy element to nazwa, kolejne to `'nazwa=cena'` albo podtablice. `BarMenu.price` i `BarMenu.render` powtarzają sprawdzanie typu elementu, a `render` dla każdego węzła liczy cenę od nowa.

```typescript
['Zestaw Duo', 'Popcorn L=18.00',
  ['Napoje', 'Cola 0.5=9.00', 'Cola 0.5=9.00'], 'Nachos=14.00']
```

Testy: `S10EquivalenceTest` (niezależne oczekiwania policzone ręcznie, także błędy) i `S10DifferentialTest` (500 losowych drzew ze stałym ziarnem - stara reprezentacja kontra nowa).

### Krok 1: Composite i mapper obok starego kodu

**Zmiany:**

1. Utwórz nowe pliki: unię `type MenuItem = Product | Combo`, liść `Product` (pole `amount`, metody `price()` i `render(depth, text)`) i niemutowalny węzeł `Combo` (nazwa, zamrożona lista elementów, cena jako suma, `render` z wcięciem na poziom).
2. Utwórz `MenuMapper` z metodą `fromNested(combo: readonly unknown[])`, która tłumaczy stary format na drzewo i zachowuje komunikaty błędów starego kodu (`combo needs a name`, `product needs a price: ...`, `unsupported element: ...`).
3. `BarMenu` zostaje bez zmian - obie reprezentacje żyją obok siebie. Uruchom test różnicowy: porównuje stary kod z drzewem z mappera.

**Przed:** brak - nowe pliki `MenuItem.ts`, `Product.ts`, `Combo.ts`, `MenuMapper.ts`; `BarMenu.ts` bez zmian.

**Po (`MenuItem.ts`, nowy plik):**

```typescript
import type { Combo } from './Combo.js';
import type { Product } from './Product.js';

/**
 * Jawny Composite - produkt (liść) albo zestaw (węzeł). Zamknięty zestaw typów
 * (w Javie: sealed interface) -> unia; obie klasy mają name, price() i render(depth, text).
 * render dopisuje linie do bufora text (w Javie: StringBuilder).
 */
export type MenuItem = Product | Combo;
```

**Po (`Product.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';

/** Liść - produkt baru z ceną. (W Javie: rekord Product(name, price).) */
export class Product {
  constructor(
    readonly name: string,
    private readonly amount: Money,
  ) {}

  price(): Money {
    return this.amount;
  }

  render(depth: number, text: string[]): void {
    text.push(`${'  '.repeat(depth)}${this.name} ${this.amount.toString()}\n`);
  }
}
```

**Po (`Combo.ts`, nowy plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { MenuItem } from './MenuItem.js';

/** Węzeł - zestaw, którego cena to suma elementów. Niemutowalny. */
export class Combo {
  readonly items: readonly MenuItem[];

  constructor(readonly name: string, items: readonly MenuItem[]) {
    this.items = Object.freeze([...items]);
  }

  price(): Money {
    let total = Money.ZERO;
    for (const item of this.items) {
      total = total.plus(item.price());
    }
    return total;
  }

  render(depth: number, text: string[]): void {
    text.push(`${'  '.repeat(depth)}${this.name} ${this.price().toString()}\n`);
    this.items.forEach((item) => item.render(depth + 1, text));
  }
}
```

**Po (`MenuMapper.ts`, nowy plik):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import { Money } from '../../../shared/Money.js';
import { Combo } from './Combo.js';
import type { MenuItem } from './MenuItem.js';
import { Product } from './Product.js';

/**
 * Mapper starego formatu (zagnieżdżone listy) na Composite. Zachowuje komunikaty
 * błędów starego kodu - to też jest obserwowalne zachowanie.
 */
export class MenuMapper {
  private constructor() {}

  static fromNested(combo: readonly unknown[]): Combo {
    const name = combo[0];
    if (combo.length === 0 || typeof name !== 'string') {
      throw new IllegalArgumentError('combo needs a name');
    }
    const items: MenuItem[] = [];
    for (const element of combo.slice(1)) {
      if (typeof element === 'string') {
        items.push(MenuMapper.product(element));
      } else if (Array.isArray(element)) {
        items.push(MenuMapper.fromNested(element));
      } else {
        throw new IllegalArgumentError(`unsupported element: ${String(element)}`);
      }
    }
    return new Combo(name, items);
  }

  private static product(text: string): Product {
    if (!text.includes('=')) {
      throw new IllegalArgumentError(`product needs a price: ${text}`);
    }
    const separator = text.indexOf('=');
    return new Product(text.substring(0, separator), Money.of(text.substring(separator + 1)));
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s10` - zielone, w tym `compositeFromMapperMatchesLegacyAlready`.
**Co powiedzieć:** obie reprezentacje żyją obok siebie. Mapper zachowuje komunikaty błędów starego kodu - to też obserwowalne zachowanie.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s10 0 1`

### Krok 2: price na Composite

**Zmiany:**

1. Zastąp ciało `BarMenu.price` jedną linią: `return MenuMapper.fromNested(combo).price();` (dodaj w `BarMenu.ts` import `MenuMapper`).
2. Usuń metodę `requireName` - po zmianie nikt jej nie woła (edytor wyszarza nieużywaną prywatną metodę). `renderTo` i `productPrice` zostają, bo stary `render` wciąż ich używa. Pozostałe pliki bez zmian.

**Przed:**

```typescript
price(combo: readonly unknown[]): Money {
  BarMenu.requireName(combo);
  let total = Money.ZERO;
  for (const element of combo.slice(1)) {
    if (typeof element === 'string') {
      total = total.plus(BarMenu.productPrice(element));
    } else if (Array.isArray(element)) {
      total = total.plus(this.price(element));
    } else {
      throw new IllegalArgumentError(`unsupported element: ${String(element)}`);
    }
  }
  return total;
}
```

**Po:**

```typescript
price(combo: readonly unknown[]): Money {
  return MenuMapper.fromNested(combo).price();
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** jedna operacja naraz; `render` wciąż jest stary i działa, bo woła nowe `price`.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s10 1 2`

### Krok 3: render na Composite

**Zmiany:**

1. Zastąp ciało `BarMenu.render` delegacją do drzewa: zbuduj `Combo` mapperem i wywołaj jego `render(0, text)`.
2. Usuń starą rekurencję `renderTo` i metodę `productPrice` (ręcznie - po zmianie stają się nieużywane). W importach `BarMenu.ts` znika `IllegalArgumentError`, a `Money` staje się `import type`. Pozostałe pliki bez zmian.

**Przed:**

```typescript
render(combo: readonly unknown[]): string {
  const text: string[] = [];
  this.renderTo(combo, 0, text);
  return text.join('');
}

private renderTo(combo: readonly unknown[], depth: number, text: string[]): void {
  text.push(`${'  '.repeat(depth)}${String(combo[0])} ${this.price(combo).toString()}\n`);
  for (const element of combo.slice(1)) {
    if (typeof element === 'string') {
      text.push(`${'  '.repeat(depth + 1)}${element.substring(0, element.indexOf('='))}`
        + ` ${BarMenu.productPrice(element).toString()}\n`);
    } else if (Array.isArray(element)) {
      this.renderTo(element, depth + 1, text);
    } else {
      throw new IllegalArgumentError(`unsupported element: ${String(element)}`);
    }
  }
}
```

**Po (`BarMenu.ts`, cały plik):**

```typescript
import type { Money } from '../../../shared/Money.js';
import { MenuMapper } from './MenuMapper.js';

/**
 * render też na Composite. BarMenu tylko mapuje stary format na drzewo - format
 * trwały (zagnieżdżone listy) zmienimy osobnym krokiem, jeśli w ogóle.
 */
export class BarMenu {
  price(combo: readonly unknown[]): Money {
    return MenuMapper.fromNested(combo).price();
  }

  render(combo: readonly unknown[]): string {
    const text: string[] = [];
    MenuMapper.fromNested(combo).render(0, text);
    return text.join('');
  }
}
```

**Uruchom:** test zielony, test różnicowy `finalBarMenuMatchesLegacy` zielony.
**Co powiedzieć:** format trwały (zagnieżdżone tablice) zostaje. Jego zmiana na obiekty JSON czy tabelę w bazie to osobna decyzja z osobnym testem.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s10 2 3`

### Rozwiązanie i uzasadnienie

Jawne drzewo z typami zamiast konwencji "pierwszy element to nazwa". Test różnicowy daje szerokie pokrycie, a niezależne oczekiwania chronią przed sytuacją, w której oba warianty mylą się tak samo.

### Pułapki

- Test różnicowy jako jedyny test - jeśli stary kod ma błąd, nowy go wiernie powtórzy.
- Brak limitu głębokości dla danych niezaufanych - `RangeError: Maximum call stack size exceeded`.
- Cykl w danych (tablica zawierająca samą siebie) - nieskończona rekurencja w obu wersjach.

### Pytanie do sali

Co zrobić, gdy mapper natrafi na dane, których nie da się wiernie odwzorować w drzewie?

## Scena s11. Transparent vs Safe Composite - add() na liściu

**Temat ze slajdów:** 6.9. Kompozyt przezroczysty czy bezpieczny
**Katalog:** `typescript/src/workshop/m6/s11_safecomposite` · **Test:** `scripts/warsztat.sh --lang ts test m6/s11` (`S11EquivalenceTest.test.ts`, `S11SolutionTest.test.ts`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** W Transparent Composite `add()` jest we wspólnym `MenuComponent`, więc wywołanie go na produkcie kompiluje się i wybucha dopiero w runtime. Przesuwamy `add` i `children` w dół do `Combo` (Safe Composite), a potem pokazujemy niemutowalne drzewo z obiektów wartości bez `add`.

**Zasada:** Transparent Composite trzyma zarządzanie dziećmi we wspólnym typie, więc liść musi rzucić wyjątek albo nic nie robić. Safe Composite trzyma je tylko w węźle, dzięki czemu błąd przenosi się do kompilacji, ale klient musi wiedzieć, czy ma w ręku węzeł. Gdy drzewo powstaje raz, dylemat znika, bo `add` nie jest potrzebne nigdzie.

**Efekt:** Dodanie dziecka do produktu przestaje się kompilować, a `MenuComponent` nie ma już `add` ani `children`. Kosztem jest dokładniejsze typowanie zmiennych w katalogu - asercja `as Combo` w kliencie oznaczałaby powrót do problemu.

**Różnica względem Javy:** krok 2 (w Javie `sealed interface` i rekordy) to unia `type MenuComponent = Product | Combo` z polem `kind`, a `name` i `price` są w nim polami tylko do odczytu (w `Combo` `price` to getter liczący sumę), a nie metodami jak w start i kroku 1. `Product` ma jeden konstruktor przyjmujący cenę jako `Money | string` (w Javie dwa konstruktory). `S11SolutionTest` zamiast refleksji szuka metody przez `Reflect.get(Klasa.prototype, 'add')`, a niemutowalność sprawdza `TypeError` przy `push` na zamrożonej tablicy dzieci.

### Co widzimy

Transparent Composite: `add()` i `children()` są we wspólnej klasie abstrakcyjnej `MenuComponent`, liść `Product` dziedziczy `add()`, które rzuca `UnsupportedOperationError`. Klient typuje wszystko jako `MenuComponent` i nic go nie chroni przed `nachos.add(sos)`.

```typescript
add(_child: MenuComponent): void {
  throw new UnsupportedOperationError(`cannot add to ${this.name()}`);
}
```

### Krok 1: Safe Composite - Push Members Down

**Zmiany:**

1. Usuń `add` i `children` z `MenuComponent`; w `Combo` przestają być `override` (zepchnięcie składowych w dół robimy ręcznie - VS Code nie ma Push Members Down). `Product` nie dziedziczy już żadnego `add`.
2. `describe()` w bazie zostaje bez części o dzieciach; `Combo` nadpisuje `describe()` i rozszerza opis o dzieci.
3. Uruchom `npm run typecheck` - pokaże błędy w `ComboCatalog`; zmień typ zmiennych z `MenuComponent` na `Combo` tam, gdzie dodajemy dzieci (trzy zmienne: `combo` i `drinks` w `family()`, `combo` w `duo()`). `Product` bez zmian w kodzie - po prostu nie dziedziczy już `add`.

**Przed (`MenuComponent.ts`, cały plik):**

```typescript
import { UnsupportedOperationError } from '../../../../shared/errors.js';
import type { Money } from '../../../shared/Money.js';

/**
 * Start: Transparent Composite - add() i children() we wspólnym typie. Klient może wywołać
 * add() na liściu; kompilator milczy, błąd wychodzi dopiero w runtime.
 */
export abstract class MenuComponent {
  abstract name(): string;

  abstract price(): Money;

  add(_child: MenuComponent): void {
    throw new UnsupportedOperationError(`cannot add to ${this.name()}`);
  }

  children(): readonly MenuComponent[] {
    return Object.freeze([]);
  }

  describe(): string {
    const text = `${this.name()} ${this.price().toString()}`;
    if (this.children().length === 0) {
      return text;
    }
    return `${text} [${this.children().map((child) => child.describe()).join(', ')}]`;
  }
}
```

**Po (`MenuComponent.ts`, cały plik):**

```typescript
import type { Money } from '../../../shared/Money.js';

/**
 * Safe Composite - Push Members Down: add() i children() tylko w Combo.
 * Wspólny typ ma wyłącznie operacje sensowne dla liścia i węzła.
 */
export abstract class MenuComponent {
  abstract name(): string;

  abstract price(): Money;

  describe(): string {
    return `${this.name()} ${this.price().toString()}`;
  }
}
```

**Po (`Combo.ts` - `add` i `children` tracą `override`, dochodzi `describe`; nazwa, konstruktor i `price` bez zmian):**

```typescript
add(child: MenuComponent): void {
  this.childList.push(child);
}

children(): readonly MenuComponent[] {
  return Object.freeze([...this.childList]);
}

override describe(): string {
  if (this.childList.length === 0) {
    return super.describe();
  }
  return `${super.describe()} [${this.childList.map((child) => child.describe()).join(', ')}]`;
}
```

**Po (`ComboCatalog.ts`, typy zmiennych):**

```typescript
const combo: Combo = new Combo('Zestaw Rodzinny');
combo.add(new Product('Popcorn XL', '24.00'));
const drinks: Combo = new Combo('Napoje');
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s11` - zielone; `S11SolutionTest` pokazuje, że `Product` nie ma już `add`.
**Co powiedzieć:** błąd przeniósł się z runtime do kompilacji (vitest go nie zobaczy - widać go w `npm run typecheck` i w edytorze). Ceną jest to, że klient musi wiedzieć, czy ma w ręku węzeł.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s11 0 1`

### Krok 2: niemutowalny Composite jako unia

**Zmiany:**

1. Zamień klasę abstrakcyjną `MenuComponent` na unię `type MenuComponent = Product | Combo`.
2. Przepisz `Product` i `Combo` na niezmienne klasy bez wspólnej bazy: pole `kind` (`'product'`/`'combo'`), `name` i `price` jako pola tylko do odczytu (w `Combo` `price` to getter sumujący dzieci), dzieci podane w konstruktorze i zamrożone; dodaj wygodne `Combo.of(name, ...children)`. Metoda `add` nie istnieje nigdzie.
3. Zapisz katalog deklaratywnie - zagnieżdżone wywołania `Combo.of(...)` zamiast zmiennych i `add`; prywatne metody `family()` i `duo()` znikają, drzewa budują się wprost w gałęziach `switch` metody `find`.

**Przed:** `MenuComponent.ts` jak w bloku Po kroku 1; `Combo` i `Product` jako klasy `extends MenuComponent` (jak w start i kroku 1); w `ComboCatalog` metody `family()` i `duo()` budujące drzewa przez `add`, np.:

```typescript
private duo(): MenuComponent {
  const combo: Combo = new Combo('Zestaw Duo');
  combo.add(new Product('Popcorn L', '18.00'));
  combo.add(new Product('Cola', '9.00'));
  combo.add(new Product('Cola', '9.00'));
  return combo;
}
```

**Po (`MenuComponent.ts`, cały plik):**

```typescript
import type { Combo } from './Combo.js';
import type { Product } from './Product.js';

/**
 * Forma zamknięta (odpowiednik sealed interface z Javy 25) - unia znanych węzłów,
 * niemutowalne obiekty, brak mutacji po zbudowaniu.
 */
export type MenuComponent = Product | Combo;
```

**Po (`Product.ts`, cały plik):**

```typescript
import { Money } from '../../../shared/Money.js';

/** Liść jako niemutowalny obiekt wartości (odpowiednik rekordu). */
export class Product {
  readonly kind = 'product';
  readonly price: Money;

  constructor(readonly name: string, price: Money | string) {
    this.price = typeof price === 'string' ? Money.of(price) : price;
  }

  describe(): string {
    return `${this.name} ${this.price.toString()}`;
  }
}
```

**Po (`Combo.ts`, cały plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { MenuComponent } from './MenuComponent.js';

/** Węzeł z dziećmi podanymi przy tworzeniu - add() nie istnieje nigdzie. */
export class Combo {
  readonly kind = 'combo';
  readonly children: readonly MenuComponent[];

  constructor(readonly name: string, children: readonly MenuComponent[]) {
    this.children = Object.freeze([...children]);
  }

  static of(name: string, ...children: MenuComponent[]): Combo {
    return new Combo(name, children);
  }

  get price(): Money {
    let total = Money.ZERO;
    for (const child of this.children) {
      total = total.plus(child.price);
    }
    return total;
  }

  describe(): string {
    const text = `${this.name} ${this.price.toString()}`;
    if (this.children.length === 0) {
      return text;
    }
    return `${text} [${this.children.map((child) => child.describe()).join(', ')}]`;
  }
}
```

**Po (`ComboCatalog.ts`, metoda `find`):**

```typescript
find(code: string): MenuComponent {
  switch (code) {
    case 'family': return Combo.of('Zestaw Rodzinny',
      new Product('Popcorn XL', '24.00'),
      Combo.of('Napoje',
        new Product('Cola', '9.00'),
        new Product('Cola', '9.00'),
        new Product('Woda', '7.00')));
    case 'duo': return Combo.of('Zestaw Duo',
      new Product('Popcorn L', '18.00'),
      new Product('Cola', '9.00'),
      new Product('Cola', '9.00'));
    case 'nachos': return new Product('Nachos', '14.00');
    default: throw new IllegalArgumentError(`unknown combo: ${code}`);
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** gdy drzewo powstaje raz, `add()` nie jest potrzebne nigdzie - dylemat Safe/Transparent znika.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s11 1 2`

### Rozwiązanie i uzasadnienie

Safe Composite, gdy drzewo jest modyfikowane; niemutowalny Composite, gdy jest budowane raz (wtedy budowę przejmuje Builder albo fabryka - scena s06).

### Pułapki

- Transparent Composite z domyślnym pustym `add()` (bez wyjątku) - dziecko po cichu ginie.
- Asercja `component as Combo` (albo `as any`) w kliencie zamiast poprawienia typów - Safe Composite w przebraniu Transparent, a w TypeScripcie asercja nic nie sprawdza w runtime.

### Pytanie do sali

Kiedy Transparent Composite jest lepszym wyborem mimo ryzyka błędu w runtime?

## Scena s12. Replace One/Many Distinctions with Composite - zwroty

**Temat ze slajdów:** 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite)
**Katalog:** `typescript/src/workshop/m6/s12_onemany` · **Test:** `scripts/warsztat.sh --lang ts test m6/s12` (`S12EquivalenceTest.test.ts`, `S12SolutionTest.test.ts`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `RefundService` ma osobne `refund` i `refundAll` z regułą zwrotu zapisaną dwa razy, a `CancellationDesk` sam wybiera między nimi. Najpierw usuwamy duplikację reguły, potem wprowadzamy wspólny kontrakt `Refundable` z liściem i grupą, a stare metody usuwamy po etapie `@deprecated`.

**Zasada:** Replace One/Many Distinctions with Composite zastępuje dwie ścieżki API - dla jednego elementu i dla wielu - jednym kontraktem, w którym grupa też jest elementem. Nie wolno przy tym zmienić kolejności przetwarzania, wyniku dla pustej grupy ani liczby efektów naliczanych raz na wywołanie.

**Efekt:** Jest jedna metoda `refund(refundable)`, reguła biletu żyje w liściu, suma w węźle, a klient nie ma już `if`. Potrącenie 3.00 zostaje w serwisie i nadal jest naliczane raz na zwrot, a nie raz na bilet.

**Różnica względem Javy:** TypeScript nie ma przeciążeń metod, więc w kroku 2 stara metoda `refund(TicketData, now)` nie może współistnieć z nową `refund(Refundable, now)` - dostaje nazwę `refundTicket` i znacznik `@deprecated` w TSDoc (`refundAll` bez zmian nazwy). `Refundable` to unia `SingleTicket | TicketGroup` z polem `kind` (odpowiednik `sealed interface`).

### Co widzimy

`RefundService` ma `refund(ticket, now)` i `refundAll(tickets, now)`, a klient `CancellationDesk` sam wybiera jedną z nich (`if (tickets.length === 1 ...)`). Reguła zwrotu (>= 24h 100%, < 24h 50%, po starcie 0) jest napisana dwa razy, trochę inaczej. Potrącenie 3.00 jest naliczane raz na zwrot i nie schodzi poniżej 0.

```typescript
for (const ticket of tickets) {
  if (now.isBefore(ticket.showStart)) {
    const hours = Duration.between(now, ticket.showStart).toHours();
    total = total.plus(hours >= 24 ? ticket.price : ticket.price.percent(50));
  }
}
```

Test obejmuje granicę dokładnie 24h, 23h59m, bilet po starcie, listę i pustą listę.

### Krok 1: Extract Method na wspólnej regule

**Zmiany:**

1. W `refund` wyodrębnij wyliczenie kwoty zwrotu jednego biletu do metody `ticketShare(ticket, now)` (Extract Method); nie używa `this`, więc jest `private static`, a `if/else` zamienia się na wczesne `return`.
2. W `refundAll` zastąp ciało pętli wywołaniem `ticketShare` - duplikacja reguły znika. `CancellationDesk` bez zmian.

**Przed (`RefundService.ts`, metody `refund` i `refundAll`):**

```typescript
refund(ticket: TicketData, now: LocalDateTime): Money {
  let amount: Money;
  if (!now.isBefore(ticket.showStart)) {
    amount = Money.ZERO;
  } else if (Duration.between(now, ticket.showStart).toHours() >= 24) {
    amount = ticket.price;
  } else {
    amount = ticket.price.percent(50);
  }
  return amount.minus(RefundService.FEE).max(Money.ZERO);
}

refundAll(tickets: readonly TicketData[], now: LocalDateTime): Money {
  let total = Money.ZERO;
  for (const ticket of tickets) {
    if (now.isBefore(ticket.showStart)) {
      const hours = Duration.between(now, ticket.showStart).toHours();
      total = total.plus(hours >= 24 ? ticket.price : ticket.price.percent(50));
    }
  }
  return total.minus(RefundService.FEE).max(Money.ZERO);
}
```

**Po (`RefundService.ts`, wszystkie trzy metody):**

```typescript
refund(ticket: TicketData, now: LocalDateTime): Money {
  return RefundService.ticketShare(ticket, now).minus(RefundService.FEE).max(Money.ZERO);
}

refundAll(tickets: readonly TicketData[], now: LocalDateTime): Money {
  let total = Money.ZERO;
  for (const ticket of tickets) {
    total = total.plus(RefundService.ticketShare(ticket, now));
  }
  return total.minus(RefundService.FEE).max(Money.ZERO);
}

private static ticketShare(ticket: TicketData, now: LocalDateTime): Money {
  if (!now.isBefore(ticket.showStart)) {
    return Money.ZERO;
  }
  if (Duration.between(now, ticket.showStart).toHours() >= 24) {
    return ticket.price;
  }
  return ticket.price.percent(50);
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s12` - zielone.
**Co powiedzieć:** zanim wprowadzimy wzorzec, usuwamy duplikację reguły. Test granicy 24h potwierdza, że obie wersje były równoważne.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s12 0 1`

### Krok 2: Composite i jeden kontrakt

**Zmiany:**

1. Utwórz unię `type Refundable = SingleTicket | TicketGroup` i obie klasy z metodą `refundableAmount(now)`: liść `SingleTicket` dostaje regułę przeniesioną z `ticketShare`, węzeł `TicketGroup` sumuje elementy (pusta grupa daje 0.00) i ma pomocnicze `TicketGroup.of(tickets)`.
2. Zmień nazwę starej metody `refund(ticket, now)` na `refundTicket` (zmiana nazwy symbolu poprawi wywołania) - TypeScript nie ma przeciążeń, więc nowa `refund(refundable, now)` nie może z nią współistnieć pod jedną nazwą.
3. Dodaj nową metodę `refund(refundable, now)` z potrąceniem w jednym miejscu; `refundTicket` i `refundAll` zostają jako cienkie delegacje ze znacznikiem `@deprecated` w TSDoc.
4. Przeprowadź `CancellationDesk` na nowy kontrakt - na razie wciąż wybiera `SingleTicket` albo `TicketGroup`. Metoda `ticketShare` znika z serwisu (jej reguła mieszka teraz w `SingleTicket`), a z importów serwisu znika `Duration`.

**Przed:** metody `refund`, `refundAll` i `ticketShare` serwisu - jak w bloku Po kroku 1 - oraz klient:

```typescript
refund(tickets: readonly TicketData[], now: LocalDateTime): Money {
  const [first] = tickets;
  if (tickets.length === 1 && first !== undefined) {
    return this.service.refund(first, now);
  }
  return this.service.refundAll(tickets, now);
}
```

**Po (`Refundable.ts`, nowy plik):**

```typescript
import type { SingleTicket } from './SingleTicket.js';
import type { TicketGroup } from './TicketGroup.js';

/**
 * Wspólny kontrakt "jednego" i "wielu" - kwota do zwrotu przed potrąceniem
 * (refundableAmount(now)). Zamknięta unia (odpowiednik sealed interface z Javy).
 */
export type Refundable = SingleTicket | TicketGroup;
```

**Po (`SingleTicket.ts`, nowy plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import { Duration, type LocalDateTime } from '../../../shared/time.js';
import type { TicketData } from '../TicketData.js';

/** Liść - reguła zwrotu jednego biletu (przeniesiona z ticketShare). */
export class SingleTicket {
  readonly kind = 'single';

  constructor(readonly ticket: TicketData) {}

  refundableAmount(now: LocalDateTime): Money {
    if (!now.isBefore(this.ticket.showStart)) {
      return Money.ZERO;
    }
    if (Duration.between(now, this.ticket.showStart).toHours() >= 24) {
      return this.ticket.price;
    }
    return this.ticket.price.percent(50);
  }
}
```

**Po (`TicketGroup.ts`, nowy plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { LocalDateTime } from '../../../shared/time.js';
import type { TicketData } from '../TicketData.js';
import type { Refundable } from './Refundable.js';
import { SingleTicket } from './SingleTicket.js';

/** Węzeł - suma zwrotów elementów; pusta grupa daje 0.00. */
export class TicketGroup {
  readonly kind = 'group';
  readonly items: readonly Refundable[];

  constructor(items: readonly Refundable[]) {
    this.items = Object.freeze([...items]);
  }

  static of(tickets: readonly TicketData[]): TicketGroup {
    return new TicketGroup(tickets.map((ticket) => new SingleTicket(ticket)));
  }

  refundableAmount(now: LocalDateTime): Money {
    let total = Money.ZERO;
    for (const item of this.items) {
      total = total.plus(item.refundableAmount(now));
    }
    return total;
  }
}
```

**Po (`RefundService.ts`, wszystkie metody; w importach dochodzą `Refundable`, `SingleTicket` i `TicketGroup`):**

```typescript
refund(refundable: Refundable, now: LocalDateTime): Money {
  return refundable.refundableAmount(now).minus(RefundService.FEE).max(Money.ZERO);
}

/**
 * Dawne refund(ticket, now) - TypeScript nie ma przeciążeń, więc stara metoda dostaje osobną nazwę.
 * @deprecated użyj {@link RefundService.refund} z {@link SingleTicket}.
 */
refundTicket(ticket: TicketData, now: LocalDateTime): Money {
  return this.refund(new SingleTicket(ticket), now);
}

/** @deprecated użyj {@link RefundService.refund} z {@link TicketGroup}. */
refundAll(tickets: readonly TicketData[], now: LocalDateTime): Money {
  return this.refund(TicketGroup.of(tickets), now);
}
```

**Po (`CancellationDesk.ts`, metoda `refund`; w importach dochodzą `Refundable`, `SingleTicket` i `TicketGroup`):**

```typescript
refund(tickets: readonly TicketData[], now: LocalDateTime): Money {
  const [first] = tickets;
  const refundable: Refundable = tickets.length === 1 && first !== undefined
    ? new SingleTicket(first)
    : TicketGroup.of(tickets);
  return this.service.refund(refundable, now);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** potrącenie jest w jednym miejscu i naliczane raz na wywołanie - tak jak w obu starych metodach. VS Code przekreśla wywołania metod oznaczonych `@deprecated`, więc widać, kto jeszcze nie przeszedł.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s12 1 2`

### Krok 3: usunięcie starych metod

**Zmiany:**

1. W `CancellationDesk` usuń rozróżnienie jeden/wiele - klient zawsze buduje `TicketGroup.of(tickets)`, także z jednego biletu.
2. Usuń z `RefundService` przestarzałe `refundTicket` i `refundAll` (wyszukanie wszystkich odwołań potwierdza, że nikt ich już nie woła) - w serwisie zostaje tylko `refund(refundable, now)` z kroku 2, a z jego importów znikają `TicketData`, `SingleTicket` i `TicketGroup`. W kliencie z importów znikają `Refundable` i `SingleTicket`. Pliki Composite bez zmian.

**Przed (`CancellationDesk.ts`, metoda `refund` z kroku 2):**

```typescript
refund(tickets: readonly TicketData[], now: LocalDateTime): Money {
  const [first] = tickets;
  const refundable: Refundable = tickets.length === 1 && first !== undefined
    ? new SingleTicket(first)
    : TicketGroup.of(tickets);
  return this.service.refund(refundable, now);
}
```

**Po (`CancellationDesk.ts`, metoda `refund`):**

```typescript
refund(tickets: readonly TicketData[], now: LocalDateTime): Money {
  return this.service.refund(TicketGroup.of(tickets), now);
}
```

**Uruchom:** test zielony; `S12SolutionTest` pokazuje zagnieżdżone grupy.
**Co powiedzieć:** rozróżnienie "jeden/wiele" zniknęło z API. Grupa jednego biletu daje ten sam wynik co bilet.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s12 2 3`

### Rozwiązanie i uzasadnienie

Jeden kontrakt `refund(refundable)`, reguła biletu w liściu, suma w węźle. Stare API usunięte dopiero po etapie `@deprecated`.

### Pułapki

- Potrącenie przeniesione do liścia - wtedy lista biletów płaci 3.00 za każdy bilet (zmiana zachowania).
- Zmiana kolejności przetwarzania albo liczby transakcji przy przejściu na Composite.
- Pusta grupa - trzeba jawnie ustalić wynik (tu 0.00, jak w start).

### Pytanie do sali

Co, jeśli biznes chce potrącenia za każdą rezerwację, a jedna grupa obejmuje kilka rezerwacji?

## Scena s13. Extract Composite - kontenery programu

**Temat ze slajdów:** 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite)
**Katalog:** `typescript/src/workshop/m6/s13_extractcomposite` · **Test:** `scripts/warsztat.sh --lang ts test m6/s13` (`S13EquivalenceTest.test.ts`, `S13SolutionTest.test.ts`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `Marathon` i `ShortsBlock` powielają obsługę dzieci - listę, `add`, kopię `children()`, sumę minut i opis. Wydzielamy nadklasę `CompositeProgramItem` i podciągamy do niej to, co naprawdę wspólne, a regułę czasu zostawiamy w podklasach.

**Zasada:** Extract Composite wydziela wspólną nadklasę dla kilku kontenerów, które powielają zarządzanie dziećmi. Podobne pętle mogą znaczyć co innego, więc przed podciągnięciem porównujemy kontrakty, a nie tekst. Nowe reguły, np. wykrywanie cykli, to osobna zmiana zachowania.

**Efekt:** Lista dzieci, `add` i szkielet opisu są w jednym miejscu, a podklasy mają po kilkanaście linii. `minutes()` zostaje w podklasach, bo tylko maraton dolicza przerwy - podciągnięcie go do bazy zmieniłoby wynik.

**Różnica względem Javy:** TypeScript nie ma `final`, więc `add`, `children` i `childrenMinutes` w `CompositeProgramItem` są zwykłymi metodami (w Javie `final`) - przed nadpisaniem chroni tylko konwencja i przegląd kodu. `Film` przechowuje czas w prywatnym polu `length`, a `minutes()` zostaje metodą kontraktu `ProgramItem`.

### Co widzimy

`Marathon` i `ShortsBlock` powielają obsługę dzieci: lista, `add` z kontrolą `null`/`undefined` (`requireNonNull`), `children()` jako zamrożona kopia, suma minut, opis. Różnią się tylko regułą czasu: maraton dodaje 15 minut przerwy między pozycjami.

```typescript
return this.childList.length === 0 ? 0 : total + 15 * (this.childList.length - 1);
```

### Krok 1: Extract Superclass

**Zmiany:**

1. Utwórz nowy plik z `abstract class CompositeProgramItem implements ProgramItem` (Extract Superclass robimy ręcznie - VS Code go nie ma) i przenieś do niej z `Marathon` pole `childList`, metodę `add` i `children()`; `minutes()` i `describe()` zadeklaruj jako `abstract`.
2. Zmień `Marathon` na `extends CompositeProgramItem`: zostają `minutes()` i `describe()` z `override`, a do dzieci sięgają przez `this.children()`.
3. Tak samo `ShortsBlock extends CompositeProgramItem` - usuń jego kopie pola, `add` i `children()`. W obu podklasach importy `requireNonNull` i `ProgramItem` zastępuje import `CompositeProgramItem`. `Film`, `ProgramItem` i `ProgramCatalog` bez zmian.

**Przed (`Marathon.ts`, cały plik; `ShortsBlock.ts` analogicznie, tylko `minutes()` bez przerw i etykieta "Blok"):**

```typescript
import { requireNonNull } from '../../../../shared/requireNonNull.js';
import type { ProgramItem } from './ProgramItem.js';

/** Kontener filmów. Obsługa dzieci jest skopiowana w ShortsBlock. */
export class Marathon implements ProgramItem {
  private readonly childList: ProgramItem[] = [];

  constructor(private readonly name: string) {}

  add(child: ProgramItem): void {
    this.childList.push(requireNonNull(child, 'child'));
  }

  children(): readonly ProgramItem[] {
    return Object.freeze([...this.childList]);
  }

  minutes(): number {
    let total = 0;
    for (const child of this.childList) {
      total += child.minutes();
    }
    return this.childList.length === 0 ? 0 : total + 15 * (this.childList.length - 1);
  }

  describe(): string {
    return `Maraton ${this.name} (${this.minutes()} min) `
      + `[${this.childList.map((child) => child.describe()).join(', ')}]`;
  }
}
```

**Po (`CompositeProgramItem.ts`, nowy plik):**

```typescript
import { requireNonNull } from '../../../../shared/requireNonNull.js';
import type { ProgramItem } from './ProgramItem.js';

/** Extract Superclass - wspólna obsługa dzieci (pole, add, children) w jednym miejscu. */
export abstract class CompositeProgramItem implements ProgramItem {
  private readonly childList: ProgramItem[] = [];

  add(child: ProgramItem): void {
    this.childList.push(requireNonNull(child, 'child'));
  }

  children(): readonly ProgramItem[] {
    return Object.freeze([...this.childList]);
  }

  abstract minutes(): number;

  abstract describe(): string;
}
```

**Po (`Marathon.ts`, cały plik):**

```typescript
import { CompositeProgramItem } from './CompositeProgramItem.js';

/** Pole children, add i children() podciągnięte do CompositeProgramItem. */
export class Marathon extends CompositeProgramItem {
  constructor(private readonly name: string) {
    super();
  }

  override minutes(): number {
    const children = this.children();
    let total = 0;
    for (const child of children) {
      total += child.minutes();
    }
    return children.length === 0 ? 0 : total + 15 * (children.length - 1);
  }

  override describe(): string {
    return `Maraton ${this.name} (${this.minutes()} min) `
      + `[${this.children().map((child) => child.describe()).join(', ')}]`;
  }
}
```

**Po (`ShortsBlock.ts`, cały plik):**

```typescript
import { CompositeProgramItem } from './CompositeProgramItem.js';

/** Pole children, add i children() podciągnięte do CompositeProgramItem. */
export class ShortsBlock extends CompositeProgramItem {
  constructor(private readonly name: string) {
    super();
  }

  override minutes(): number {
    let total = 0;
    for (const child of this.children()) {
      total += child.minutes();
    }
    return total;
  }

  override describe(): string {
    return `Blok ${this.name} (${this.minutes()} min) `
      + `[${this.children().map((child) => child.describe()).join(', ')}]`;
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s13` - zielone.
**Co powiedzieć:** kontrakt dzieci (brak `null`, kopia listy) jest teraz w jednym miejscu dla wszystkich kontenerów.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s13 0 1`

### Krok 2: Pull Up sumy i opisu

**Zmiany:**

1. Przenieś do bazy (ręcznie) sumę czasu dzieci jako `protected childrenMinutes()` - obie pętle liczyły to samo.
2. Przenieś `describe()` do bazy jako szablon z hookiem `protected abstract label()`; pole `name` i chroniony konstruktor z nazwą też idą do bazy.
3. W podklasach zostają tylko `minutes()` (reguła przerw) i `label()` (etykieta "Maraton"/"Blok"); konstruktory przekazują nazwę przez `super(name)`. `Film`, `ProgramItem` i `ProgramCatalog` bez zmian.

**Przed:** trzy pliki jak w blokach Po kroku 1.

**Po (`CompositeProgramItem.ts`, cały plik):**

```typescript
import { requireNonNull } from '../../../../shared/requireNonNull.js';
import type { ProgramItem } from './ProgramItem.js';

/**
 * Pull Up Method - suma czasu dzieci i szkielet opisu też w nadklasie. Podklasy
 * dostarczają tylko to, czym naprawdę się różnią: etykietę i regułę przerw.
 */
export abstract class CompositeProgramItem implements ProgramItem {
  private readonly childList: ProgramItem[] = [];

  protected constructor(private readonly name: string) {}

  add(child: ProgramItem): void {
    this.childList.push(requireNonNull(child, 'child'));
  }

  children(): readonly ProgramItem[] {
    return Object.freeze([...this.childList]);
  }

  protected childrenMinutes(): number {
    let total = 0;
    for (const child of this.childList) {
      total += child.minutes();
    }
    return total;
  }

  describe(): string {
    return `${this.label()} ${this.name} (${this.minutes()} min) `
      + `[${this.childList.map((child) => child.describe()).join(', ')}]`;
  }

  abstract minutes(): number;

  protected abstract label(): string;
}
```

**Po (`Marathon.ts`, cała klasa):**

```typescript
export class Marathon extends CompositeProgramItem {
  constructor(name: string) {
    super(name);
  }

  override minutes(): number {
    const count = this.children().length;
    return count === 0 ? 0 : this.childrenMinutes() + 15 * (count - 1);
  }

  protected override label(): string {
    return 'Maraton';
  }
}
```

**Po (`ShortsBlock.ts`, cała klasa):**

```typescript
export class ShortsBlock extends CompositeProgramItem {
  constructor(name: string) {
    super(name);
  }

  override minutes(): number {
    return this.childrenMinutes();
  }

  protected override label(): string {
    return 'Blok';
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** podobne pętle mogą znaczyć co innego. Tu suma jest wspólna, ale przerwy nie - dlatego `minutes()` zostaje w podklasach.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s13 1 2`

### Rozwiązanie i uzasadnienie

`CompositeProgramItem` z pełną obsługą dzieci i szkieletem opisu; `Marathon` i `ShortsBlock` po kilkanaście linii.

### Pułapki

- Podciągnięcie całego `minutes()` do bazy - maraton traci przerwy.
- Wykrywanie cykli (maraton zawierający sam siebie) to osobna zmiana zachowania, nie część Extract Composite.

### Pytanie do sali

Trzeci kontener "blok z przerwą na reklamy co drugi film" - czy nadal pasuje do tej nadklasy?

## Scena s14. Unify Interfaces with Adapter - dwie bramki płatności

**Temat ze slajdów:** 6.10. Adapter (Unify Interfaces with Adapter)
**Katalog:** `typescript/src/workshop/m6/s14_adapter` · **Test:** `scripts/warsztat.sh --lang ts test m6/s14` (`S14EquivalenceTest.test.ts`, `S14SolutionTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `CheckoutService.pay` mówi dwoma językami: dla starej bramki składa XML w groszach, dla nowej woła REST w złotych i łapie wyjątek odmowy. Wydzielamy obie gałęzie do metod o jednej sygnaturze, przenosimy je do adapterów interfejsu `PaymentGateway`, a serwis wybiera bramkę z mapy.

**Zasada:** Unify Interfaces with Adapter tłumaczy obcy interfejs na preferowany kontrakt klienta, tak żeby klient zależał tylko od niego. Adapter tłumaczy nazwy, jednostki, format i sposób zgłaszania błędów, ale nie udaje, że semantyka jest identyczna. Jeśli wystarczy Rename Method, adapter jest zbędny.

**Efekt:** Logika serwisu zna tylko `PaymentGateway` i da się ją testować fake'iem, a trzeci dostawca to nowy adapter i wpis w mapie. Stary konstruktor zostaje jako jedyne miejsce znające biblioteki bramek - docelowo do przeniesienia do korzenia kompozycji.

**Różnica względem Javy:** zagnieżdżone typy `RestPayClient.ChargeRequest/ChargeResponse/RestPayException` to osobne eksporty modułu `RestPayClient.ts`. Grosze liczymy jako `amount.amount.times(100).toNumber()` (w Javie `movePointRight(2).longValueExact()`, które dodatkowo rzuca wyjątek przy ułamku grosza). Dwa konstruktory Javy w kroku 3 to sygnatury przeciążenia konstruktora - `(xml, rest)` i `(gateways: ReadonlyMap<string, PaymentGateway>)` - z jedną implementacją rozróżniającą argument przez `instanceof XmlPayGateway`, żeby stary sposób tworzenia działał bez zmian w klientach.

### Co widzimy

`CheckoutService.pay(provider, reservationId, amount)` mówi dwoma językami: dla starej bramki składa XML z kwotą w **groszach** i parsuje atrybuty odpowiedzi, dla nowej woła API REST w **złotych** i łapie wyjątek odmowy. "Biblioteki" bramek (`XmlPayGateway`, `RestPayClient`) są w katalogu sceny i ich nie zmieniamy.

```typescript
const grosze = amount.amount.times(100).toNumber();
const request = `<charge ref='${reservationId}' amount='${grosze}'/>`;
```

### Krok 1: Extract Method z jednolitą sygnaturą

**Zmiany:**

1. Wyodrębnij gałąź XML z `pay` do prywatnej metody `payWithXml(reservationId, amount): PaymentResult` (Extract Method).
2. Tak samo gałąź REST do `payWithRest(reservationId, amount): PaymentResult` - obie metody mają identyczną sygnaturę i wynik.

**Przed (`CheckoutService.ts`, metoda `pay`; pomocnicze `attribute` bez zmian):**

```typescript
pay(provider: string, reservationId: string, amount: Money): PaymentResult {
  if (provider === 'XML') {
    const grosze = amount.amount.times(100).toNumber();
    const request = `<charge ref='${reservationId}' amount='${grosze}'/>`;
    const response = this.xml.submit(request);
    if (response.includes("status='OK'")) {
      return PaymentResult.accepted(CheckoutService.attribute(response, 'id'));
    }
    return PaymentResult.declined(CheckoutService.attribute(response, 'code'));
  } else if (provider === 'REST') {
    try {
      return PaymentResult.accepted(
        this.rest.charge(new ChargeRequest(amount.amount, 'PLN', reservationId)).transactionId);
    } catch (exception) {
      if (exception instanceof RestPayException) {
        return PaymentResult.declined(exception.code);
      }
      throw exception;
    }
  }
  throw new IllegalArgumentError(`unknown provider: ${provider}`);
}
```

**Po (`CheckoutService.ts`, metody `pay`, `payWithXml` i `payWithRest`):**

```typescript
pay(provider: string, reservationId: string, amount: Money): PaymentResult {
  if (provider === 'XML') {
    return this.payWithXml(reservationId, amount);
  } else if (provider === 'REST') {
    return this.payWithRest(reservationId, amount);
  }
  throw new IllegalArgumentError(`unknown provider: ${provider}`);
}

private payWithXml(reservationId: string, amount: Money): PaymentResult {
  const grosze = amount.amount.times(100).toNumber();
  const response = this.xml.submit(`<charge ref='${reservationId}' amount='${grosze}'/>`);
  if (response.includes("status='OK'")) {
    return PaymentResult.accepted(CheckoutService.attribute(response, 'id'));
  }
  return PaymentResult.declined(CheckoutService.attribute(response, 'code'));
}

private payWithRest(reservationId: string, amount: Money): PaymentResult {
  try {
    return PaymentResult.accepted(
      this.rest.charge(new ChargeRequest(amount.amount, 'PLN', reservationId)).transactionId);
  } catch (exception) {
    if (exception instanceof RestPayException) {
      return PaymentResult.declined(exception.code);
    }
    throw exception;
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s14` - zielone.
**Co powiedzieć:** identyczna sygnatura dwóch metod to gotowy kontrakt adaptera.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s14 0 1`

### Krok 2: interfejs i dwa adaptery

**Zmiany:**

1. Utwórz interfejs `PaymentGateway` z metodą `pay(reservationId, amount): PaymentResult`.
2. Utwórz `XmlPayAdapter implements PaymentGateway`: przenieś do niego ciało `payWithXml` jako `pay` razem z pomocniczym `attribute` (przenosimy ręcznie - VS Code nie przenosi metod między klasami); bramkę dostaje w konstruktorze.
3. Tak samo `RestPayAdapter` z ciałem `payWithRest`.
4. W serwisie zmień typ pól `xml` i `rest` na `PaymentGateway`; sygnatura konstruktora bez zmian - tworzy adaptery, a `pay` deleguje do nich (`this.xml.pay(...)`, `this.rest.pay(...)`). Metody `payWithXml`, `payWithRest` i `attribute` znikają z serwisu; w importach serwisu `PaymentResult` i `RestPayClient` stają się `import type`, `ChargeRequest`/`RestPayException` znikają, dochodzą `PaymentGateway`, `RestPayAdapter`, `XmlPayAdapter`.

**Przed:** metody `pay`, `payWithXml`, `payWithRest` serwisu - jak w bloku Po kroku 1.

**Po (`PaymentGateway.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';
import type { PaymentResult } from '../PaymentResult.js';

/** Preferowany interfejs kina - kwota jako Money, odmowa jako wynik, nie wyjątek. */
export interface PaymentGateway {
  pay(reservationId: string, amount: Money): PaymentResult;
}
```

**Po (`XmlPayAdapter.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';
import { PaymentResult } from '../PaymentResult.js';
import type { XmlPayGateway } from '../XmlPayGateway.js';
import type { PaymentGateway } from './PaymentGateway.js';

/**
 * Adapter starej bramki - tłumaczy jednostki (złote -> grosze), format (XML)
 * i wynik (atrybuty status/id/code). Nie jest właścicielem bramki.
 */
export class XmlPayAdapter implements PaymentGateway {
  constructor(private readonly xml: XmlPayGateway) {}

  pay(reservationId: string, amount: Money): PaymentResult {
    const grosze = amount.amount.times(100).toNumber();
    const response = this.xml.submit(`<charge ref='${reservationId}' amount='${grosze}'/>`);
    if (response.includes("status='OK'")) {
      return PaymentResult.accepted(XmlPayAdapter.attribute(response, 'id'));
    }
    return PaymentResult.declined(XmlPayAdapter.attribute(response, 'code'));
  }

  private static attribute(xml: string, name: string): string {
    const start = xml.indexOf(`${name}='`) + name.length + 2;
    return xml.substring(start, xml.indexOf("'", start));
  }
}
```

**Po (`RestPayAdapter.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';
import { PaymentResult } from '../PaymentResult.js';
import { ChargeRequest, type RestPayClient, RestPayException } from '../RestPayClient.js';
import type { PaymentGateway } from './PaymentGateway.js';

/** Adapter nowej bramki - odmowa zgłaszana wyjątkiem staje się wynikiem declined. */
export class RestPayAdapter implements PaymentGateway {
  constructor(private readonly rest: RestPayClient) {}

  pay(reservationId: string, amount: Money): PaymentResult {
    try {
      return PaymentResult.accepted(
        this.rest.charge(new ChargeRequest(amount.amount, 'PLN', reservationId)).transactionId);
    } catch (exception) {
      if (exception instanceof RestPayException) {
        return PaymentResult.declined(exception.code);
      }
      throw exception;
    }
  }
}
```

**Po (`CheckoutService.ts`, cała klasa):**

```typescript
export class CheckoutService {
  private readonly xml: PaymentGateway;
  private readonly rest: PaymentGateway;

  constructor(xml: XmlPayGateway, rest: RestPayClient) {
    this.xml = new XmlPayAdapter(xml);
    this.rest = new RestPayAdapter(rest);
  }

  pay(provider: string, reservationId: string, amount: Money): PaymentResult {
    if (provider === 'XML') {
      return this.xml.pay(reservationId, amount);
    } else if (provider === 'REST') {
      return this.rest.pay(reservationId, amount);
    }
    throw new IllegalArgumentError(`unknown provider: ${provider}`);
  }
}
```

**Uruchom:** test zielony; `S14SolutionTest` sprawdza, że do starej bramki idzie `amount='4000'`.
**Co powiedzieć:** adapter tłumaczy jednostki (złote - grosze), format i sposób zgłaszania odmowy (atrybut kontra wyjątek). Nie udaje, że semantyka jest taka sama.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s14 1 2`

### Krok 3: serwis zależy tylko od interfejsu

**Zmiany:**

1. Zastąp pola `xml` i `rest` jedną mapą `private readonly gateways: ReadonlyMap<string, PaymentGateway>`.
2. Dodaj sygnaturę przeciążenia konstruktora `(gateways: ReadonlyMap<string, PaymentGateway>)` (zapisywana jako kopia `new Map(gateways)`); stara sygnatura `(xml, rest)` zostaje jako drugie przeciążenie i buduje mapę ze standardowym zestawem adapterów (implementacja rozróżnia argument przez `instanceof XmlPayGateway`).
3. W `pay` zastąp `if/else if` wyszukaniem w mapie; nieznany dostawca rzuca ten sam wyjątek co dotąd. W importach serwisu dochodzi `requireNonNull`, a `XmlPayGateway` przestaje być `import type` (konstruktor używa go w `instanceof`). Interfejs i adaptery bez zmian.

**Przed:** cała klasa `CheckoutService` - jak w bloku Po kroku 2.

**Po (`CheckoutService.ts`, cała klasa):**

```typescript
export class CheckoutService {
  private readonly gateways: ReadonlyMap<string, PaymentGateway>;

  /** Dotychczasowy konstruktor jako skrót: standardowy zestaw dwóch adapterów. */
  constructor(xml: XmlPayGateway, rest: RestPayClient);
  constructor(gateways: ReadonlyMap<string, PaymentGateway>);
  constructor(xmlOrGateways: XmlPayGateway | ReadonlyMap<string, PaymentGateway>, rest?: RestPayClient) {
    if (xmlOrGateways instanceof XmlPayGateway) {
      this.gateways = new Map<string, PaymentGateway>([
        ['XML', new XmlPayAdapter(xmlOrGateways)],
        ['REST', new RestPayAdapter(requireNonNull(rest, 'rest'))],
      ]);
    } else {
      this.gateways = new Map(xmlOrGateways);
    }
  }

  pay(provider: string, reservationId: string, amount: Money): PaymentResult {
    const gateway = this.gateways.get(provider);
    if (gateway === undefined) {
      throw new IllegalArgumentError(`unknown provider: ${provider}`);
    }
    return gateway.pay(reservationId, amount);
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** logika serwisu zna tylko `PaymentGateway` i da się ją testować fake'iem. Stary konstruktor to jedyne miejsce, które jeszcze zna biblioteki bramek - docelowo przeniesiemy go do korzenia kompozycji. Trzeci dostawca to nowy adapter i wpis w mapie.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s14 2 3`

### Rozwiązanie i uzasadnienie

Preferowany kontrakt kina (`PaymentGateway`, `PaymentResult`) i dwa adaptery. Granica 500.00 włącznie działa tak samo w obu bramkach - test to sprawdza.

### Pułapki

- Podobna sygnatura, inny kontrakt: jednostki, zaokrąglenia (`toNumber()` po cichu przepuści ułamek grosza), strefa czasowa, kodowanie znaków.
- Mapowanie wyjątku bez zachowania przyczyny (`new Error(msg, { cause })`) - trudna diagnoza w produkcji.
- Adapter zamykający zasób, którego nie jest właścicielem.
- Adapter tam, gdzie wystarczyłby Rename Method.

### Pytanie do sali

Stara bramka zwraca `status='ERROR'` przy błędnym XML. Jak to zamapować - na odmowę czy wyjątek? Kto decyduje?

## Scena s15. Replace Conditional Dispatcher with Command - konsola kasjera

**Temat ze slajdów:** 6.11. Polecenie (Replace Conditional Dispatcher with Command)
**Katalog:** `typescript/src/workshop/m6/s15_command` · **Test:** `scripts/warsztat.sh --lang ts test m6/s15` (`S15EquivalenceTest.test.ts`, `S15SolutionTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `CashierConsole.handle` to łańcuch `if` po nazwie komendy z pełną logiką i zmianą stanu kasy w każdej gałęzi. Wydzielamy gałęzie do metod o wspólnej sygnaturze, zamieniamy je na bezstanowe komendy działające na `Till`, a łańcuch `if` zastępujemy mapą komend.

**Zasada:** Replace Conditional Dispatcher with Command zamienia każdą gałąź dyspozytora w obiekt komendy, a wybór gałęzi w wyszukanie w rejestrze. Mapa jest równoważna warunkom tylko wtedy, gdy klucze są rozłączne i zachowana jest normalizacja. Command nie daje automatycznie asynchroniczności, retry ani undo.

**Efekt:** Dodanie komendy to nowa klasa i wpis w mapie, bez zmiany `handle`. Komendy nie trzymają danych żądania, więc można je bezpiecznie współdzielić, a `sell` i `SELL` nadal działają tak samo.

**Różnica względem Javy:** `@FunctionalInterface ConsoleCommand` to interfejs z `execute(args, till)` - test dodaje komendę jako literał obiektu. Domyślny rejestr komend w kroku 3 to parametr domyślny konstruktora zamiast drugiego konstruktora. `toUpperCase(Locale.ROOT)` to zwykłe `toUpperCase()`, a `split(" ", 2)` - `split(' ')` z destrukturyzacją `[name = '', ...rest]` i `rest.join(' ')` (ten sam wynik).

### Co widzimy

`CashierConsole.handle(line)` to łańcuch `if (command === 'SELL')` z pełną logiką i modyfikacją stanu kasy w każdej gałęzi. Nazwa komendy jest normalizowana `toUpperCase()` - `sell` i `SELL` działają tak samo.

```typescript
if (command === 'SELL') {
  const [count = '', ...titleParts] = args.split(' ');
  ...
} else if (command === 'REFUND') {
  ...
} else if (command === 'REPORT') {
```

Test to sesja poleceń: sprzedaż, zwrot, raport oraz błędne polecenia, które nie zmieniają stanu.

### Krok 1: Extract Method dla gałęzi

**Zmiany:**

1. Wyodrębnij ciało gałęzi SELL do prywatnej metody `sell(args: string): string` (Extract Method).
2. Tak samo REFUND do `refund(args)` i REPORT do `report(args)` - ta sama sygnatura u wszystkich, także gdy `args` nie jest używane (parametr `_args` w `report`). Pola `PRICES`, `cash` i `tickets` bez zmian.

**Przed (`CashierConsole.ts`, metoda `handle`):**

```typescript
handle(line: string): string {
  const [name = '', ...rest] = line.trim().split(' ');
  const command = name.toUpperCase();
  const args = rest.join(' ');
  if (command === 'SELL') {
    const [count = '', ...titleParts] = args.split(' ');
    if (titleParts.length === 0 || !/^\d+$/.test(count)) {
      return 'Blad: SELL <liczba> <tytul>';
    }
    const title = titleParts.join(' ');
    const quantity = Number.parseInt(count, 10);
    const price = CashierConsole.PRICES.get(title);
    if (price === undefined) {
      return `Blad: nieznany film ${title}`;
    }
    const total = price.times(quantity);
    this.cash = this.cash.plus(total);
    this.tickets += quantity;
    return `Sprzedano ${quantity} x ${title} = ${total.toString()}`;
  } else if (command === 'REFUND') {
    const price = CashierConsole.PRICES.get(args);
    if (price === undefined) {
      return `Blad: nieznany film ${args}`;
    }
    if (this.tickets === 0) {
      return 'Blad: brak biletow do zwrotu';
    }
    this.cash = this.cash.minus(price);
    this.tickets--;
    return `Zwrot 1 x ${args} = ${price.toString()}`;
  } else if (command === 'REPORT') {
    return `Kasa: ${this.cash.toString()}, biletow: ${this.tickets}`;
  }
  return `Nieznana komenda: ${name}`;
}
```

**Po (`CashierConsole.ts`, metoda `handle` i trzy metody prywatne):**

```typescript
handle(line: string): string {
  const [name = '', ...rest] = line.trim().split(' ');
  const command = name.toUpperCase();
  const args = rest.join(' ');
  if (command === 'SELL') {
    return this.sell(args);
  } else if (command === 'REFUND') {
    return this.refund(args);
  } else if (command === 'REPORT') {
    return this.report(args);
  }
  return `Nieznana komenda: ${name}`;
}

private sell(args: string): string {
  const [count = '', ...titleParts] = args.split(' ');
  if (titleParts.length === 0 || !/^\d+$/.test(count)) {
    return 'Blad: SELL <liczba> <tytul>';
  }
  const title = titleParts.join(' ');
  const quantity = Number.parseInt(count, 10);
  const price = CashierConsole.PRICES.get(title);
  if (price === undefined) {
    return `Blad: nieznany film ${title}`;
  }
  const total = price.times(quantity);
  this.cash = this.cash.plus(total);
  this.tickets += quantity;
  return `Sprzedano ${quantity} x ${title} = ${total.toString()}`;
}

private refund(args: string): string {
  const price = CashierConsole.PRICES.get(args);
  if (price === undefined) {
    return `Blad: nieznany film ${args}`;
  }
  if (this.tickets === 0) {
    return 'Blad: brak biletow do zwrotu';
  }
  this.cash = this.cash.minus(price);
  this.tickets--;
  return `Zwrot 1 x ${args} = ${price.toString()}`;
}

private report(_args: string): string {
  return `Kasa: ${this.cash.toString()}, biletow: ${this.tickets}`;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s15` - zielone.
**Co powiedzieć:** jednolita sygnatura przygotowuje interfejs komendy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s15 0 1`

### Krok 2: komendy jako obiekty, stan w Till

**Zmiany:**

1. Utwórz klasę `Till` i przenieś do niej stan kasy: cennik `PRICES`, pola gotówki i liczby biletów oraz metody `priceOf`, `sold`, `refunded`, `cash`, `tickets` (Extract Class, ręcznie).
2. Utwórz interfejs `ConsoleCommand` z metodą `execute(args: string, till: Till): string`.
3. Utwórz klasy `SellCommand`, `RefundCommand`, `ReportCommand` i przenieś do ich `execute` ciała metod `sell`, `refund`, `report`; na stanie operują przez `till`.
4. W konsoli zostają pole `till`, po jednym polu na komendę i dyspozytor `if` - teraz deleguje do `execute`. Prywatne metody `sell`/`refund`/`report`, pola `PRICES`, `cash`, `tickets` i import `Money` znikają z konsoli; dochodzą importy `ConsoleCommand`, trzech komend i `Till`. Zmieniamy jedną rzecz naraz.

**Przed:** metoda `handle` i trzy metody prywatne konsoli - jak w bloku Po kroku 1.

**Po (`Till.ts`, nowy plik):**

```typescript
import { Money } from '../../../shared/Money.js';

/** Stan kasy wydzielony z konsoli - komendy dostają go jako argument i same są bezstanowe. */
export class Till {
  private static readonly PRICES: ReadonlyMap<string, Money> = new Map([
    ['Diuna', Money.of('40.00')],
    ['Kraina Lodu', Money.of('32.00')],
    ['Amator', Money.of('25.00')],
  ]);

  private cashAmount = Money.ZERO;
  private ticketCount = 0;

  priceOf(title: string): Money | undefined {
    return Till.PRICES.get(title);
  }

  sold(quantity: number, total: Money): void {
    this.cashAmount = this.cashAmount.plus(total);
    this.ticketCount += quantity;
  }

  refunded(price: Money): void {
    this.cashAmount = this.cashAmount.minus(price);
    this.ticketCount--;
  }

  cash(): Money {
    return this.cashAmount;
  }

  tickets(): number {
    return this.ticketCount;
  }
}
```

**Po (`ConsoleCommand.ts`, nowy plik):**

```typescript
import type { Till } from './Till.js';

/** Kontrakt komendy - dane żądania (args) i stan (till) przychodzą jako argumenty. */
export interface ConsoleCommand {
  execute(args: string, till: Till): string;
}
```

**Po (`SellCommand.ts`, nowy plik):**

```typescript
import type { ConsoleCommand } from './ConsoleCommand.js';
import type { Till } from './Till.js';

/** Gałąź SELL jako obiekt komendy. */
export class SellCommand implements ConsoleCommand {
  execute(args: string, till: Till): string {
    const [count = '', ...titleParts] = args.split(' ');
    if (titleParts.length === 0 || !/^\d+$/.test(count)) {
      return 'Blad: SELL <liczba> <tytul>';
    }
    const title = titleParts.join(' ');
    const quantity = Number.parseInt(count, 10);
    const price = till.priceOf(title);
    if (price === undefined) {
      return `Blad: nieznany film ${title}`;
    }
    const total = price.times(quantity);
    till.sold(quantity, total);
    return `Sprzedano ${quantity} x ${title} = ${total.toString()}`;
  }
}
```

**Po (`RefundCommand.ts`, nowy plik):**

```typescript
import type { ConsoleCommand } from './ConsoleCommand.js';
import type { Till } from './Till.js';

/** Gałąź REFUND jako obiekt komendy. */
export class RefundCommand implements ConsoleCommand {
  execute(args: string, till: Till): string {
    const price = till.priceOf(args);
    if (price === undefined) {
      return `Blad: nieznany film ${args}`;
    }
    if (till.tickets() === 0) {
      return 'Blad: brak biletow do zwrotu';
    }
    till.refunded(price);
    return `Zwrot 1 x ${args} = ${price.toString()}`;
  }
}
```

**Po (`ReportCommand.ts`, nowy plik):**

```typescript
import type { ConsoleCommand } from './ConsoleCommand.js';
import type { Till } from './Till.js';

/** Gałąź REPORT jako obiekt komendy. */
export class ReportCommand implements ConsoleCommand {
  execute(_args: string, till: Till): string {
    return `Kasa: ${till.cash().toString()}, biletow: ${till.tickets()}`;
  }
}
```

**Po (`CashierConsole.ts`, cała klasa):**

```typescript
export class CashierConsole {
  private readonly till = new Till();
  private readonly sell: ConsoleCommand = new SellCommand();
  private readonly refund: ConsoleCommand = new RefundCommand();
  private readonly report: ConsoleCommand = new ReportCommand();

  handle(line: string): string {
    const [name = '', ...rest] = line.trim().split(' ');
    const command = name.toUpperCase();
    const args = rest.join(' ');
    if (command === 'SELL') {
      return this.sell.execute(args, this.till);
    } else if (command === 'REFUND') {
      return this.refund.execute(args, this.till);
    } else if (command === 'REPORT') {
      return this.report.execute(args, this.till);
    }
    return `Nieznana komenda: ${name}`;
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** komendy są bezstanowe - dane żądania to argument, stan kasy to argument. Współdzielona komenda ze stanem poprzedniego żądania to błąd czekający na drugie, przeplatane wywołanie (np. przez `await`).
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s15 1 2`

### Krok 3: rejestr zamiast warunku

**Zmiany:**

1. Zastąp trzy pola komend jedną mapą `private readonly commands: ReadonlyMap<string, ConsoleCommand>`.
2. Dodaj konstruktor z parametrem `commands` o wartości domyślnej (mapa ze standardowym zestawem SELL/REFUND/REPORT); zapisuj kopię `new Map(commands)`.
3. W `handle` usuń łańcuch `if` - wyszukaj komendę po znormalizowanym kluczu `name.toUpperCase()`; brak wpisu daje dotychczasowe `Nieznana komenda: ...`. Pozostałe pliki bez zmian.

**Przed:** cała klasa `CashierConsole` - jak w bloku Po kroku 2.

**Po (`CashierConsole.ts`, cała klasa):**

```typescript
export class CashierConsole {
  private readonly till = new Till();
  private readonly commands: ReadonlyMap<string, ConsoleCommand>;

  constructor(commands: ReadonlyMap<string, ConsoleCommand> = new Map<string, ConsoleCommand>([
    ['SELL', new SellCommand()],
    ['REFUND', new RefundCommand()],
    ['REPORT', new ReportCommand()],
  ])) {
    this.commands = new Map(commands);
  }

  handle(line: string): string {
    const [name = '', ...rest] = line.trim().split(' ');
    const command = this.commands.get(name.toUpperCase());
    if (command === undefined) {
      return `Nieznana komenda: ${name}`;
    }
    return command.execute(rest.join(' '), this.till);
  }
}
```

**Uruchom:** test zielony; `S15SolutionTest` dodaje komendę bez zmiany dyspozytora.
**Co powiedzieć:** mapa jest równoważna warunkom, bo klucze są **rozłączne** i normalizacja została zachowana. Przy nakładających się predykatach (`startsWith`) kolejność `if` byłaby częścią kontraktu i mapa by go zgubiła.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s15 2 3`

### Rozwiązanie i uzasadnienie

Dyspozytor bez wiedzy o komendach, komendy bezstanowe, stan w `Till`. Nowa komenda to nowa klasa i wpis w mapie.

### Pułapki

- Zgubiona normalizacja klucza - `sell 1 Diuna` nagle "nieznana komenda".
- Command traktowany jako darmowa asynchroniczność, retry albo undo - to osobne decyzje (idempotencja, kompensacja).
- Brak sprawdzenia kompletności rejestru przy starcie aplikacji.

### Pytanie do sali

Jak dodalibyście `UNDO` dla ostatniej sprzedaży? Czego wymaga to od komend?

## Scena s16. Form Template Method - raporty CSV i HTML

**Temat ze slajdów:** 6.12. Metoda szablonowa (Apply Template Method)
**Katalog:** `typescript/src/workshop/m6/s16_templatemethod` · **Test:** `scripts/warsztat.sh --lang ts test m6/s16` (`S16EquivalenceTest.test.ts`, `S16SolutionTest.test.ts`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `CsvSalesReport` i `HtmlSalesReport` mają ten sam szkielet (sortowanie, nagłówek, wiersze z sumą, stopka), ale napisany trochę inaczej. Wydzielamy różnice do metod `header`, `row`, `footer`, doprowadzamy `render` do identycznej postaci i podciągamy go do nadklasy `SalesReport` jako metodę chronioną przed nadpisaniem.

**Zasada:** Form Template Method umieszcza wspólną sekwencję kroków w metodzie bazowej, a zmienne kroki w metodach nadpisywanych przez podklasy. Stosuje się ją, gdy kolejność kroków jest stała i różnią się tylko szczegóły. Przy wielu hookach albo zmiennej kolejności lepsza jest kompozycja lub Strategy.

**Efekt:** Sortowanie i sumowanie są w jednym miejscu, a nowy format (np. Markdown) to trzy metody. Ochrona `render` pilnuje kolejności kroków, ale w opublikowanej bibliotece zablokowanie nadpisywania dotąd otwartej metody złamałoby klientów.

**Różnica względem Javy:** TypeScript nie ma `final`. `SalesReport` chroni szablon w runtime: konstruktor bazy rzuca `IllegalStateError('render() is final')`, jeśli podklasa nadpisała `render`. Test `templateMethodIsFinal` sprawdza, że `CsvSalesReport` i `HtmlSalesReport` nie mają własnego `render` (`Object.hasOwn(Klasa.prototype, 'render')`) oraz że podklasa nadpisująca `render` jest odrzucana (w Javie: `Modifier.isFinal`). `StringBuilder` to sklejanie łańcucha `text += ...`.

### Co widzimy

`CsvSalesReport` i `HtmlSalesReport` mają ten sam szkielet: kopia tablicy, sortowanie po godzinie, nagłówek, wiersze z sumowaniem, stopka. Napisane trochę inaczej (`toSorted` i tablica fragmentów kontra kopia z `sort` i sklejanie łańcucha, inne nazwy zmiennych), więc duplikacja nie rzuca się w oczy. Różnice to formatowanie i escapowanie (`;` w CSV, `&` w HTML).

### Krok 1: Extract Method na różnicach

**Zmiany:**

1. W `CsvSalesReport` wyodrębnij nagłówek, wiersz i stopkę do prywatnych metod `header()`, `row(sale)`, `footer(tickets, total)` (Extract Method).
2. Zrób to samo w `HtmlSalesReport` - te same nazwy i sygnatury.
3. Przepisz `render` HTML na ten sam kształt co CSV: kopia tablicy i `sort` zamiast `toSorted`, zmienne `text`, `tickets`, `total` zamiast tablicy fragmentów i `sum`/`count` - aż oba `render` będą identyczne znak w znak.

**Przed (`CsvSalesReport.ts`, metoda `render`):**

```typescript
render(sales: readonly Sale[]): string {
  const sorted = [...sales];
  sorted.sort((a, b) => a.time.compareTo(b.time));
  let csv = 'godzina;film;bilety;kwota\n';
  let tickets = 0;
  let total = Money.ZERO;
  for (const sale of sorted) {
    const title = sale.title.includes(';') ? `"${sale.title}"` : sale.title;
    csv += `${sale.time.toString()};${title};${sale.tickets};${sale.amount.toString()}\n`;
    tickets += sale.tickets;
    total = total.plus(sale.amount);
  }
  csv += `SUMA;;${tickets};${total.toString()}\n`;
  return csv;
}
```

**Przed (`HtmlSalesReport.ts`, metoda `render`):**

```typescript
render(sales: readonly Sale[]): string {
  const html: string[] = [];
  html.push('<table>\n<tr><th>Godzina</th><th>Film</th><th>Bilety</th><th>Kwota</th></tr>\n');
  let sum = Money.ZERO;
  let count = 0;
  for (const sale of sales.toSorted((a, b) => a.time.compareTo(b.time))) {
    const title = sale.title.replaceAll('&', '&amp;').replaceAll('<', '&lt;');
    html.push('<tr><td>', sale.time.toString(), '</td><td>', title,
      '</td><td>', String(sale.tickets), '</td><td>', sale.amount.toString(),
      '</td></tr>\n');
    sum = sum.plus(sale.amount);
    count += sale.tickets;
  }
  html.push('<tr><td colspan="2">Suma</td><td>', String(count), '</td><td>', sum.toString(),
    '</td></tr>\n</table>\n');
  return html.join('');
}
```

**Po (`CsvSalesReport.ts` i `HtmlSalesReport.ts`, identyczna metoda `render` w obu klasach):**

```typescript
render(sales: readonly Sale[]): string {
  const sorted = [...sales];
  sorted.sort((a, b) => a.time.compareTo(b.time));
  let text = this.header();
  let tickets = 0;
  let total = Money.ZERO;
  for (const sale of sorted) {
    text += this.row(sale);
    tickets += sale.tickets;
    total = total.plus(sale.amount);
  }
  return text + this.footer(tickets, total);
}
```

**Po (`CsvSalesReport.ts`, metody prywatne):**

```typescript
private header(): string {
  return 'godzina;film;bilety;kwota\n';
}

private row(sale: Sale): string {
  const title = sale.title.includes(';') ? `"${sale.title}"` : sale.title;
  return `${sale.time.toString()};${title};${sale.tickets};${sale.amount.toString()}\n`;
}

private footer(tickets: number, total: Money): string {
  return `SUMA;;${tickets};${total.toString()}\n`;
}
```

**Po (`HtmlSalesReport.ts`, metody prywatne):**

```typescript
private header(): string {
  return '<table>\n<tr><th>Godzina</th><th>Film</th><th>Bilety</th><th>Kwota</th></tr>\n';
}

private row(sale: Sale): string {
  const title = sale.title.replaceAll('&', '&amp;').replaceAll('<', '&lt;');
  return `<tr><td>${sale.time.toString()}</td><td>${title}</td><td>${sale.tickets}`
    + `</td><td>${sale.amount.toString()}</td></tr>\n`;
}

private footer(tickets: number, total: Money): string {
  return `<tr><td colspan="2">Suma</td><td>${tickets}</td><td>${total.toString()}</td></tr>\n`
    + '</table>\n';
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s16` - zielone.
**Co powiedzieć:** ujednolicamy sygnatury po kroku, aż `render` obu klas będzie identyczny znak w znak.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s16 0 1`

### Krok 2: Extract Superclass + Pull Up render

**Zmiany:**

1. Utwórz ręcznie `abstract class SalesReport` (Extract Superclass - VS Code go nie ma): przenieś do niej `render` z CSV, a `header`, `row` i `footer` zadeklaruj jako `protected abstract` (Pull Up Method).
2. Zmień obie klasy na `extends SalesReport`: metody formatujące dostają `protected override`, kopie `render` usuń.
3. Dodaj w konstruktorze bazy strażnika zamiast `final`: jeśli podklasa nadpisała `render`, konstruktor rzuca `IllegalStateError('render() is final')`.
4. W obu podklasach import `Money` staje się `import type`, dochodzi import `SalesReport`.

**Przed:** obie klasy z identycznym `render` i prywatnymi `header`/`row`/`footer` - jak w blokach Po kroku 1.

**Po (`SalesReport.ts`, nowy plik):**

```typescript
import { IllegalStateError } from '../../../../shared/errors.js';
import { Money } from '../../../shared/Money.js';
import type { Sale } from '../Sale.js';

/**
 * Form Template Method - Extract Superclass + Pull Up render(). Szkielet jest "final":
 * kolejność kroków i liczenie sumy należą do bazy, podklasy dostarczają tylko formatowanie.
 * TypeScript nie ma modyfikatora final, więc konstruktor bazy odrzuca podklasę nadpisującą render().
 */
export abstract class SalesReport {
  constructor() {
    if (this.render !== SalesReport.prototype.render) {
      throw new IllegalStateError('render() is final');
    }
  }

  render(sales: readonly Sale[]): string {
    const sorted = [...sales];
    sorted.sort((a, b) => a.time.compareTo(b.time));
    let text = this.header();
    let tickets = 0;
    let total = Money.ZERO;
    for (const sale of sorted) {
      text += this.row(sale);
      tickets += sale.tickets;
      total = total.plus(sale.amount);
    }
    return text + this.footer(tickets, total);
  }

  protected abstract header(): string;

  protected abstract row(sale: Sale): string;

  protected abstract footer(tickets: number, total: Money): string;
}
```

**Po (`CsvSalesReport.ts`, cały plik):**

```typescript
import type { Money } from '../../../shared/Money.js';
import type { Sale } from '../Sale.js';
import { SalesReport } from './SalesReport.js';

/** Raport CSV to już tylko trzy metody formatujące. */
export class CsvSalesReport extends SalesReport {
  protected override header(): string {
    return 'godzina;film;bilety;kwota\n';
  }

  protected override row(sale: Sale): string {
    const title = sale.title.includes(';') ? `"${sale.title}"` : sale.title;
    return `${sale.time.toString()};${title};${sale.tickets};${sale.amount.toString()}\n`;
  }

  protected override footer(tickets: number, total: Money): string {
    return `SUMA;;${tickets};${total.toString()}\n`;
  }
}
```

**Po (`HtmlSalesReport.ts`, cały plik):**

```typescript
import type { Money } from '../../../shared/Money.js';
import type { Sale } from '../Sale.js';
import { SalesReport } from './SalesReport.js';

/** Raport HTML to już tylko trzy metody formatujące. */
export class HtmlSalesReport extends SalesReport {
  protected override header(): string {
    return '<table>\n<tr><th>Godzina</th><th>Film</th><th>Bilety</th><th>Kwota</th></tr>\n';
  }

  protected override row(sale: Sale): string {
    const title = sale.title.replaceAll('&', '&amp;').replaceAll('<', '&lt;');
    return `<tr><td>${sale.time.toString()}</td><td>${title}</td><td>${sale.tickets}`
      + `</td><td>${sale.amount.toString()}</td></tr>\n`;
  }

  protected override footer(tickets: number, total: Money): string {
    return `<tr><td colspan="2">Suma</td><td>${tickets}</td><td>${total.toString()}</td></tr>\n`
      + '</table>\n';
  }
}
```

**Uruchom:** test zielony; `S16SolutionTest` sprawdza ochronę `render` i dodaje format Markdown trzema metodami.
**Co powiedzieć:** strażnik chroni kolejność kroków - ale dopiero w runtime, przy tworzeniu obiektu, a nie w kompilacji jak `final` w Javie. W opublikowanej bibliotece zablokowanie nadpisywania metody łamie klientów, którzy już ją nadpisali.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s16 1 2`

### Rozwiązanie i uzasadnienie

Szkielet raz, w bazie; podklasy to czyste formatowanie. Pusta sprzedaż daje nagłówek i sumę 0.00 w obu formatach.

### Pułapki

- Hook opcjonalny z domyślną implementacją, która nie pasuje do wszystkich podklas.
- Wywołanie hooka z konstruktora bazy - podklasa widzi niezainicjalizowane pola (pola podklasy są przypisywane dopiero po `super()`).
- Wiele hooków i zmienna kolejność - wtedy lepsza kompozycja lub Strategy.

### Pytanie do sali

Raport PDF potrzebuje stronicowania co 30 wierszy. Czy to jeszcze Template Method?

## Scena s17. Limit Instantiation with Singleton - cennik

**Temat ze slajdów:** 6.14. Ograniczenie liczby instancji (Limit Instantiation with Singleton); 6.14. Usunięcie Singletona (Inline Singleton)
**Katalog:** `typescript/src/workshop/m6/s17_singleton` · **Test:** `scripts/warsztat.sh --lang ts test m6/s17` (`S17EquivalenceTest.test.ts`, `S17SolutionTest.test.ts`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `TicketDesk` przy każdej wycenie tworzy nowy `PriceList` i parsuje taryfę, choć cennik jest niemutowalny. Po pomiarze ograniczamy go do jednej instancji (najpierw `getInstance()`, potem zamrożona stała modułu), a na końcu ukrywamy za interfejsem `Tariff` wstrzykiwanym do `TicketDesk`.

**Zasada:** Limit Instantiation with Singleton to decyzja o cyklu życia: jedna instancja jest bezpieczna tylko wtedy, gdy obiekt jest niemutowalny, a instancje równoważne. Stała modułu ES daje jedną instancję, ale na graf modułów, nie na proces. Odwrotny ruch, Inline Singleton, jest równie ważny, gdy globalny dostęp szkodzi testom.

**Efekt:** Cennik powstaje raz, a `TicketDesk` zależy od kontraktu i da się go przetestować z innym cennikiem bez globalnego stanu. Globalna instancja zostaje tylko w wartości domyślnej konstruktora, a dodanie do niej mutowalnego stanu byłoby najgorszym wariantem.

**Różnica względem Javy:** javowy "singleton jako enum" (`PriceList.INSTANCE`) nie ma odpowiednika w `enum` TypeScriptu, więc krok 2 to zamrożona stała modułu `export const PriceList = Object.freeze({ basePrice })`. Moduł ES jest ewaluowany raz, więc to jedna instancja - ale na graf modułów (dwie kopie pakietu w `node_modules` albo worker to osobne instancje), tak jak enum w Javie to jedna instancja na loader klas. Klient woła `PriceList.basePrice(...)`. W kroku 3 `PriceList: Tariff`, a `TicketDesk(tariff: Tariff = PriceList)` ma parametr domyślny zamiast drugiego konstruktora. Licznik `created()` to zwykłe pole statyczne (bez `AtomicInteger`), a test pomiaru szuka go przez `Reflect.get` i po `jump` jest pomijany.

### Co widzimy

`TicketDesk.quote` przy każdym wywołaniu robi `new PriceList()`, a konstruktor parsuje taryfę. Cennik jest niemutowalny, więc instancje są równoważne. `S17SolutionTest` najpierw **mierzy**: trzy wyceny to trzy utworzone cenniki.

```typescript
const price = new PriceList().basePrice(format);
```

### Krok 1: klasyczny Singleton

**Zmiany:**

1. W `PriceList` zrób konstruktor prywatny i dodaj `private static readonly INSTANCE = new PriceList()` oraz `static getInstance()` zwracające tę instancję.
2. Usuń licznik z pomiaru: pole `createdCount` i metodę `created()`.
3. W `TicketDesk.quote` zamień `new PriceList()` na `PriceList.getInstance()`.

**Przed (`PriceList.ts`, cały plik):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import { Money } from '../../../shared/Money.js';

export class PriceList {
  private static readonly TARIFF = '2D=25.00;3D=32.00;IMAX=40.00';
  private static createdCount = 0;

  private readonly prices = new Map<string, Money>();

  constructor() {
    for (const entry of PriceList.TARIFF.split(';')) {
      const [format = '', amount = ''] = entry.split('=');
      this.prices.set(format, Money.of(amount));
    }
    PriceList.createdCount++;
  }

  static created(): number {
    return PriceList.createdCount;
  }

  basePrice(format: string): Money {
    const price = this.prices.get(format);
    if (price === undefined) {
      throw new IllegalArgumentError(`unknown format: ${format}`);
    }
    return price;
  }
}
```

**Po (`PriceList.ts`, cały plik):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import { Money } from '../../../shared/Money.js';

export class PriceList {
  private static readonly TARIFF = '2D=25.00;3D=32.00;IMAX=40.00';
  private static readonly INSTANCE = new PriceList();

  private readonly prices = new Map<string, Money>();

  private constructor() {
    for (const entry of PriceList.TARIFF.split(';')) {
      const [format = '', amount = ''] = entry.split('=');
      this.prices.set(format, Money.of(amount));
    }
  }

  static getInstance(): PriceList {
    return PriceList.INSTANCE;
  }

  basePrice(format: string): Money {
    const price = this.prices.get(format);
    if (price === undefined) {
      throw new IllegalArgumentError(`unknown format: ${format}`);
    }
    return price;
  }
}
```

**Po (`TicketDesk.ts`, metoda `quote` - jedyna zmiana w pliku):**

```typescript
const price = PriceList.getInstance().basePrice(format);
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s17` - zielone.
**Co powiedzieć:** Singleton to decyzja o cyklu życia - bezpieczna tylko dlatego, że obiekt jest niemutowalny i udowodniliśmy równoważność instancji.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s17 0 1`

### Krok 2: Singleton jako zamrożona stała modułu

**Zmiany:**

1. Przenieś taryfę i parsowanie poza klasę: stała modułu `TARIFF` i funkcja `parse()` zwracająca `ReadonlyMap<string, Money>`, wywołana raz przy ewaluacji modułu (`const prices = parse()`).
2. Zamień klasę na zamrożoną stałą modułu: `export const PriceList = Object.freeze({ basePrice(format) { ... } })`.
3. W `TicketDesk.quote` zamień `PriceList.getInstance().basePrice(format)` na `PriceList.basePrice(format)`.

**Przed:** `PriceList.ts` - jak w bloku Po kroku 1.

**Po (`PriceList.ts`, cały plik):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import { Money } from '../../../shared/Money.js';

const TARIFF = '2D=25.00;3D=32.00;IMAX=40.00';

function parse(): ReadonlyMap<string, Money> {
  const parsed = new Map<string, Money>();
  for (const entry of TARIFF.split(';')) {
    const [format = '', amount = ''] = entry.split('=');
    parsed.set(format, Money.of(amount));
  }
  return parsed;
}

const prices = parse();

export const PriceList = Object.freeze({
  basePrice(format: string): Money {
    const price = prices.get(format);
    if (price === undefined) {
      throw new IllegalArgumentError(`unknown format: ${format}`);
    }
    return price;
  },
});
```

**Po (`TicketDesk.ts`, metoda `quote` - jedyna zmiana w pliku):**

```typescript
const price = PriceList.basePrice(format);
```

**Uruchom:** test zielony.
**Co powiedzieć:** moduł ES daje jednokrotną inicjalizację bez leniwych sztuczek, a `Object.freeze` blokuje podmianę metody. Ale to **jedna instancja na graf modułów**, nie "jedna na proces" - dwie kopie pakietu albo worker mają własne.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s17 1 2`

### Krok 3: wstrzyknięcie zamiast globalnego dostępu

**Zmiany:**

1. Utwórz nowy plik `Tariff.ts` z interfejsem `Tariff` i jedyną metodą `basePrice(format: string): Money` (Extract Interface).
2. Oznacz stałą typem interfejsu: `export const PriceList: Tariff = Object.freeze({ ... })` - w `PriceList.ts` dochodzi `import type { Tariff } from './Tariff.js'`, reszta pliku bez zmian.
3. W `TicketDesk` dodaj pole `private readonly tariff: Tariff` i konstruktor `(tariff: Tariff = PriceList)`; `quote` woła `this.tariff.basePrice(format)`.

**Przed (`TicketDesk.ts`, cały plik bez importów):**

```typescript
export class TicketDesk {
  quote(format: string, online: boolean): Money {
    const price = PriceList.basePrice(format);
    return online ? price.plus(Money.of('2.00')) : price;
  }
}
```

**Po (`Tariff.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';

/** Extract Interface - klient zależy od kontraktu cennika, nie od singletona. */
export interface Tariff {
  basePrice(format: string): Money;
}
```

**Po (`TicketDesk.ts`, cały plik):**

```typescript
import { requireNonNull } from '../../../../shared/requireNonNull.js';
import { Money } from '../../../shared/Money.js';
import { PriceList } from './PriceList.js';
import type { Tariff } from './Tariff.js';

export class TicketDesk {
  private readonly tariff: Tariff;

  constructor(tariff: Tariff = PriceList) {
    this.tariff = requireNonNull(tariff, 'tariff');
  }

  quote(format: string, online: boolean): Money {
    const price = this.tariff.basePrice(format);
    return online ? price.plus(Money.of('2.00')) : price;
  }
}
```

**Uruchom:** test zielony; `injectedTariffNeedsNoGlobalState` używa cennika promocyjnego jako literału obiektu `{ basePrice: () => Money.of('19.00') }`.
**Co powiedzieć:** o jednej instancji decyduje korzeń kompozycji, a klient zależy od kontraktu. Gdyby ktoś dodał do singletona `setPromo(...)`, testy zaczęłyby wpływać na siebie nawzajem (vitest uruchamia testy jednego pliku w tym samym grafie modułów) - mutowalny globalny stan to najgorszy wariant.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s17 2 3`

### Rozwiązanie i uzasadnienie

Jedna instancja cennika (stała modułu), ale ukryta za interfejsem i wstrzykiwana. Odwrotna transformacja (Inline Singleton) jest równie ważna - gdy globalny dostęp szkodzi testom, wracamy do jawnej zależności.

### Pułapki

- Singleton z mutowalnym stanem (promocje, cache) - testy zależne od kolejności.
- Leniwy singleton inicjowany asynchronicznie (`if (!instance) instance = await load()`) - dwa równoległe wywołania przed pierwszym `await` tworzą dwie instancje.
- Singleton "bo tak wygodniej" bez pomiaru kosztu tworzenia.

### Pytanie do sali

Cennik ma się zmieniać o północy bez restartu. Co wtedy z singletonem?

## Scena s18. Move Accumulation to Collecting Parameter - ostrzeżenia walidacji

**Temat ze slajdów:** 6.15. Parametr zbierający (Move Accumulation to Collecting Parameter)
**Katalog:** `typescript/src/workshop/m6/s18_collectingparameter` · **Test:** `scripts/warsztat.sh --lang ts test m6/s18` (`S18EquivalenceTest.test.ts`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `ReservationValidator` skleja ostrzeżenia w łańcuchu, a każda metoda pomocnicza dopisuje własny separator. Zamieniamy sklejanie na tablicę, potem przekazujemy akumulator do metod `check...`, a na końcu zawężamy go do klasy `Warnings`.

**Zasada:** Collecting Parameter polega na tym, że metody dopisują wyniki do przekazanego akumulatora, zamiast zwracać fragmenty do sklejenia. Właścicielem kolekcji jest wywołujący, trzeba ustalić, czy metoda czyści, czy dopisuje, a wynik częściowy po wyjątku jest częścią kontraktu. Dobry akumulator ma wąski typ, a nie ogólną mutowalną kolekcję.

**Efekt:** Separator i format wyniku są w jednym miejscu, a metody pomocnicze mogą tylko dopisać ostrzeżenie. Treść, kolejność i separator ostrzeżeń są dokładnie takie jak w start.

**Różnica względem Javy:** `addAll` z kroku 1 to `push(...lista)`, `isBlank()` to `trim() === ''`, a `String.join` to `join('; ')`. `Set.add` w Javie zwraca `boolean`; w TypeScripcie warunek "duplikat zgłaszany raz" jest zapisany przez `has` i `add` (ta sama semantyka).

### Co widzimy

`ReservationValidator.validate` skleja ostrzeżenia w łańcuchu: każda metoda pomocnicza zwraca fragment zakończony `'; '`, a na końcu obcinamy dwa znaki. Łatwo zgubić separator.

```typescript
let warnings = '';
warnings += this.checkEmail(draft.email);
warnings += this.checkSeats(draft.seats);
...
return warnings === '' ? 'OK' : warnings.substring(0, warnings.length - 2);
```

Test sprawdza treść, kolejność i separator, w tym duplikaty miejsc zgłaszane jeden raz.

### Krok 1: tablica zamiast sklejania

**Zmiany:**

1. Zmień zwracany typ `checkEmail` i `checkSeats` na `readonly string[]`: każdy fragment zwracaj jako element tablicy, bez `'; '` na końcu.
2. W `validate` zamień `let warnings = ''` na `const warnings: string[] = []`, a sklejanie `+=` na `warnings.push(...)`.
3. Wynik składaj przez `warnings.length === 0 ? 'OK' : warnings.join('; ')` - obcinanie dwóch ostatnich znaków znika.

**Przed (`ReservationValidator.ts`, cały plik):**

```typescript
import type { ReservationDraft } from '../ReservationDraft.js';

export class ReservationValidator {
  validate(draft: ReservationDraft): string {
    let warnings = '';
    warnings += this.checkEmail(draft.email);
    warnings += this.checkSeats(draft.seats);
    if (!draft.now.isBefore(draft.showStart)) {
      warnings += 'seans juz sie rozpoczal; ';
    }
    return warnings === '' ? 'OK' : warnings.substring(0, warnings.length - 2);
  }

  private checkEmail(email: string | null): string {
    if (email === null || email.trim() === '') {
      return 'brak e-maila; ';
    }
    if (!email.includes('@')) {
      return `niepoprawny e-mail: ${email}; `;
    }
    return '';
  }

  private checkSeats(seats: readonly string[]): string {
    if (seats.length === 0) {
      return 'brak miejsc; ';
    }
    let result = '';
    const seen = new Set<string>();
    const reported = new Set<string>();
    for (const seat of seats) {
      if (seen.has(seat) && !reported.has(seat)) {
        reported.add(seat);
        result += `miejsce ${seat} zdublowane; `;
      }
      seen.add(seat);
    }
    if (seats.length >= 10) {
      result += 'grupa 10+: zastosuj rabat grupowy; ';
    }
    return result;
  }
}
```

**Po (`ReservationValidator.ts`, cały plik):**

```typescript
import type { ReservationDraft } from '../ReservationDraft.js';

export class ReservationValidator {
  validate(draft: ReservationDraft): string {
    const warnings: string[] = [];
    warnings.push(...this.checkEmail(draft.email));
    warnings.push(...this.checkSeats(draft.seats));
    if (!draft.now.isBefore(draft.showStart)) {
      warnings.push('seans juz sie rozpoczal');
    }
    return warnings.length === 0 ? 'OK' : warnings.join('; ');
  }

  private checkEmail(email: string | null): readonly string[] {
    if (email === null || email.trim() === '') {
      return ['brak e-maila'];
    }
    if (!email.includes('@')) {
      return [`niepoprawny e-mail: ${email}`];
    }
    return [];
  }

  private checkSeats(seats: readonly string[]): readonly string[] {
    if (seats.length === 0) {
      return ['brak miejsc'];
    }
    const result: string[] = [];
    const seen = new Set<string>();
    const reported = new Set<string>();
    for (const seat of seats) {
      if (seen.has(seat) && !reported.has(seat)) {
        reported.add(seat);
        result.push(`miejsce ${seat} zdublowane`);
      }
      seen.add(seat);
    }
    if (seats.length >= 10) {
      result.push('grupa 10+: zastosuj rabat grupowy');
    }
    return result;
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s18` - zielone.
**Co powiedzieć:** separator dokłada teraz jedno miejsce. Metody wciąż tworzą własne tablice.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s18 0 1`

### Krok 2: Collecting Parameter

**Zmiany:**

1. Zmień sygnatury `checkEmail` i `checkSeats`: dodaj parametr `warnings: string[]`, zwracany typ `void`.
2. W ich ciałach zamień każde `return [x]` na `warnings.push(x)` (w `checkSeats` po `brak miejsc` zostaje samo `return`).
3. Warunek czasu seansu wyciągnij z `validate` do nowej metody `checkShowTime(draft, warnings)` (Extract Method).
4. W `validate` wołaj metody z akumulatorem: `this.checkEmail(draft.email, warnings)` itd. - `push(...)` znika.

**Przed:** `ReservationValidator.ts` - jak w bloku Po kroku 1.

**Po (`ReservationValidator.ts`, cały plik):**

```typescript
import type { ReservationDraft } from '../ReservationDraft.js';

export class ReservationValidator {
  validate(draft: ReservationDraft): string {
    const warnings: string[] = [];
    this.checkEmail(draft.email, warnings);
    this.checkSeats(draft.seats, warnings);
    this.checkShowTime(draft, warnings);
    return warnings.length === 0 ? 'OK' : warnings.join('; ');
  }

  private checkEmail(email: string | null, warnings: string[]): void {
    if (email === null || email.trim() === '') {
      warnings.push('brak e-maila');
    } else if (!email.includes('@')) {
      warnings.push(`niepoprawny e-mail: ${email}`);
    }
  }

  private checkSeats(seats: readonly string[], warnings: string[]): void {
    if (seats.length === 0) {
      warnings.push('brak miejsc');
      return;
    }
    const seen = new Set<string>();
    const reported = new Set<string>();
    for (const seat of seats) {
      if (seen.has(seat) && !reported.has(seat)) {
        reported.add(seat);
        warnings.push(`miejsce ${seat} zdublowane`);
      }
      seen.add(seat);
    }
    if (seats.length >= 10) {
      warnings.push('grupa 10+: zastosuj rabat grupowy');
    }
  }

  private checkShowTime(draft: ReservationDraft, warnings: string[]): void {
    if (!draft.now.isBefore(draft.showStart)) {
      warnings.push('seans juz sie rozpoczal');
    }
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** metody dopisują do przekazanego akumulatora. Właścicielem kolekcji jest `validate` - tworzy ją i decyduje o formacie.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s18 1 2`

### Krok 3: wąski typ parametru

**Zmiany:**

1. Utwórz nowy plik `Warnings.ts`: klasa `Warnings` z prywatną tablicą `items`, metodą `add(warning)` i `summary()` zwracającym `'OK'` albo `items.join('; ')`.
2. Zmień typ parametru `warnings` w `checkEmail`, `checkSeats` i `checkShowTime` ze `string[]` na `Warnings`, a każde `push` na `add` (`npm run typecheck` wskaże każde miejsce).
3. W `validate` twórz `new Warnings()` i zwracaj `warnings.summary()`.

**Przed (`ReservationValidator.ts`, metoda `validate`):**

```typescript
const warnings: string[] = [];
this.checkEmail(draft.email, warnings);
this.checkSeats(draft.seats, warnings);
this.checkShowTime(draft, warnings);
return warnings.length === 0 ? 'OK' : warnings.join('; ');
```

**Po (`Warnings.ts`, nowy plik):**

```typescript
/** Wąski parametr zbierający - można tylko dopisać ostrzeżenie. */
export class Warnings {
  private readonly items: string[] = [];

  add(warning: string): void {
    this.items.push(warning);
  }

  summary(): string {
    return this.items.length === 0 ? 'OK' : this.items.join('; ');
  }
}
```

**Po (`ReservationValidator.ts`, metoda `validate`; w imporcie dochodzi `import { Warnings } from './Warnings.js'`, a w `checkEmail`, `checkSeats` i `checkShowTime` tylko typ parametru i `push` na `add`):**

```typescript
validate(draft: ReservationDraft): string {
  const warnings = new Warnings();
  this.checkEmail(draft.email, warnings);
  this.checkSeats(draft.seats, warnings);
  this.checkShowTime(draft, warnings);
  return warnings.summary();
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** metoda pomocnicza może tylko dopisać - nie wyczyści ani nie przestawi cudzych ostrzeżeń.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s18 2 3`

### Rozwiązanie i uzasadnienie

Każda reguła to metoda `check...(..., warnings: Warnings)`, format wyniku w jednym miejscu, akumulator o wąskim API.

### Pułapki

- Ogólny mutowalny obiekt (`Record<string, unknown>`, `Map`) jako parametr zbierający - ukrywa, kto co zapisuje.
- Niejasne, czy metoda czyści akumulator (`warnings.length = 0`), czy dopisuje.
- Wyjątek w połowie zbierania zostawia wynik częściowy - to część kontraktu, trzeba go ustalić.

### Pytanie do sali

Czy `Warnings` powinno pozwalać na poziomy (błąd kontra ostrzeżenie)? Jak to zmieni kontrakt?

## Scena s19. Visitor i macierz zmian - pozycje zamówienia

**Temat ze slajdów:** 6.15. Odwiedzający albo hierarchia `sealed` i `switch`
**Katalog:** `typescript/src/workshop/m6/s19_visitor` · **Test:** `scripts/warsztat.sh --lang ts test m6/s19` (`S19EquivalenceTest.test.ts`, `S19SolutionTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `ReceiptPrinter` ma trzy operacje na pozycjach zamówienia, każda z łańcuchem `instanceof` zakończonym wyjątkiem w runtime. Zamieniamy je na klasyczne Visitory, a potem pokazujemy alternatywę TypeScriptu: zamkniętą unię dyskryminowaną i wyczerpujący `switch` po polu `kind` z `assertNever`.

**Zasada:** Visitor przenosi operacje na strukturze do osobnych klas, a element wybiera właściwą metodę przez double dispatch. Macierz zmian mówi, kiedy go stosować: nowa operacja jest tania, nowy rodzaj elementu wymaga zmiany wszystkich Visitorów. W TypeScripcie tę samą kontrolę kompilatora daje wyczerpujący `switch` po unii dyskryminowanej, a Visitor ma sens, gdy zestawu typów nie da się zamknąć.

**Efekt:** W kodzie nie ma `instanceof`, a pozycja bez obsługi to błąd kompilacji zamiast awarii na kasie. Obie formy są poprawne - wybór zależy od tego, czy częściej dochodzą operacje, czy rodzaje pozycji.

**Różnica względem Javy:** nazwy `visitTicket/visitSnack/visitVoucher` są jak w Javie. Krok 3 (w Javie `sealed interface` i `switch` z record patterns) to unia `TicketItem | SnackItem | VoucherItem` z polem `kind` i `switch (item.kind)`; zamiast "switcha bez `default`" jest `default: return assertNever(item)`, który **nie** wyłącza kontroli kompilatora - nowy rodzaj pozycji to błąd kompilacji, bo `item` nie zawęża się do `never`. Record patterns zastępuje destrukturyzacja w gałęzi. Pusty interfejs znacznikowy `OrderItem` w start zostaje - w TypeScripcie strukturalnie akceptuje każdy obiekt, więc problem `instanceof` widać tym wyraźniej.

### Co widzimy

Pozycje zamówienia: bilet (VAT 8%), produkt baru (VAT 23%), voucher (pomniejsza kwotę, bez VAT). `ReceiptPrinter` ma trzy operacje - linia paragonu, kwota, VAT - każda z łańcuchem `instanceof` zakończonym wyjątkiem w runtime. Nowy rodzaj pozycji kompiluje się bez błędu i wybucha na kasie.

```typescript
if (item instanceof TicketItem) {
  return ReceiptPrinter.vatOf(item.price, 8);
} else if (item instanceof SnackItem) {
  return ReceiptPrinter.vatOf(item.price, 23);
} else if (item instanceof VoucherItem) {
  return Money.ZERO;
}
throw new IllegalArgumentError(`unknown item: ${String(item)}`);
```

### Krok 1: accept + pierwszy Visitor

**Zmiany:**

1. Utwórz nowy plik `OrderItemVisitor.ts`: interfejs `OrderItemVisitor<R>` z metodami `visitTicket`, `visitSnack`, `visitVoucher`.
2. Do interfejsu `OrderItem` dodaj metodę `accept<R>(visitor: OrderItemVisitor<R>): R`, a w każdej klasie pozycji zaimplementuj ją wywołaniem swojej metody: `visitor.visitTicket(this)` itd.
3. Utwórz nowy plik `ReceiptLineVisitor.ts`: klasa `implements OrderItemVisitor<string>`, do której przenosisz trzy gałęzie metody `line`.
4. W `ReceiptPrinter` dodaj pole `private readonly lines = new ReceiptLineVisitor()` (plus import), w pętli zamień `this.line(item)` na `item.accept(this.lines)` i usuń metodę `line`.

**Przed (`ReceiptPrinter.ts`, metoda `line` i wiersz pętli w `print`):**

```typescript
text += `${this.line(item)}\n`;
```

```typescript
private line(item: OrderItem): string {
  if (item instanceof TicketItem) {
    return `Bilet ${item.title} ${item.format} ${item.price.toString()}`;
  } else if (item instanceof SnackItem) {
    return `${item.name} ${item.price.toString()}`;
  } else if (item instanceof VoucherItem) {
    return `Voucher ${item.code} -${item.value.toString()}`;
  }
  throw new IllegalArgumentError(`unknown item: ${String(item)}`);
}
```

**Po (`OrderItemVisitor.ts`, nowy plik):**

```typescript
import type { SnackItem } from './SnackItem.js';
import type { TicketItem } from './TicketItem.js';
import type { VoucherItem } from './VoucherItem.js';

export interface OrderItemVisitor<R> {
  visitTicket(ticket: TicketItem): R;

  visitSnack(snack: SnackItem): R;

  visitVoucher(voucher: VoucherItem): R;
}
```

**Po (`ReceiptLineVisitor.ts`, nowy plik):**

```typescript
import type { OrderItemVisitor } from './OrderItemVisitor.js';
import type { SnackItem } from './SnackItem.js';
import type { TicketItem } from './TicketItem.js';
import type { VoucherItem } from './VoucherItem.js';

export class ReceiptLineVisitor implements OrderItemVisitor<string> {
  visitTicket(ticket: TicketItem): string {
    return `Bilet ${ticket.title} ${ticket.format} ${ticket.price.toString()}`;
  }

  visitSnack(snack: SnackItem): string {
    return `${snack.name} ${snack.price.toString()}`;
  }

  visitVoucher(voucher: VoucherItem): string {
    return `Voucher ${voucher.code} -${voucher.value.toString()}`;
  }
}
```

**Po (`OrderItem.ts`, cały plik):**

```typescript
import type { OrderItemVisitor } from './OrderItemVisitor.js';

export interface OrderItem {
  accept<R>(visitor: OrderItemVisitor<R>): R;
}
```

**Po (`TicketItem.ts`, cały plik; w `SnackItem.ts` i `VoucherItem.ts` analogicznie `visitor.visitSnack(this)` / `visitor.visitVoucher(this)`):**

```typescript
import type { Money } from '../../../shared/Money.js';
import type { OrderItem } from './OrderItem.js';
import type { OrderItemVisitor } from './OrderItemVisitor.js';

export class TicketItem implements OrderItem {
  constructor(readonly title: string, readonly format: string, readonly price: Money) {}

  accept<R>(visitor: OrderItemVisitor<R>): R {
    return visitor.visitTicket(this);
  }
}
```

**Po (`ReceiptPrinter.ts`, wiersz pętli w `print`):**

```typescript
text += `${item.accept(this.lines)}\n`;
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s19` - zielone.
**Co powiedzieć:** double dispatch - element wybiera metodę odwiedzającego. Brak metody dla typu to błąd kompilacji (`npm run typecheck`).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s19 0 1`

### Krok 2: pozostałe operacje jako Visitory

**Zmiany:**

1. Utwórz `AmountVisitor.ts` (`implements OrderItemVisitor<Money>`) z gałęziami metody `amount` i `VatVisitor.ts` z gałęziami metody `vat` (pomocnicze `vatOf` przenieś do `VatVisitor`).
2. W `ReceiptPrinter` dodaj pola `amounts` i `vats`, w pętli wołaj `item.accept(...)` i usuń metody `amount`, `vat` oraz `vatOf` - łańcuchy `instanceof` znikają razem z importami klas pozycji.

**Przed (`ReceiptPrinter.ts`, metody `amount`, `vat` i `vatOf`):**

```typescript
private amount(item: OrderItem): Money {
  if (item instanceof TicketItem) {
    return item.price;
  } else if (item instanceof SnackItem) {
    return item.price;
  } else if (item instanceof VoucherItem) {
    return Money.ZERO.minus(item.value);
  }
  throw new IllegalArgumentError(`unknown item: ${String(item)}`);
}

private vat(item: OrderItem): Money {
  if (item instanceof TicketItem) {
    return ReceiptPrinter.vatOf(item.price, 8);
  } else if (item instanceof SnackItem) {
    return ReceiptPrinter.vatOf(item.price, 23);
  } else if (item instanceof VoucherItem) {
    return Money.ZERO;
  }
  throw new IllegalArgumentError(`unknown item: ${String(item)}`);
}

/** VAT zawarty w cenie brutto: brutto * stawka / (100 + stawka). */
private static vatOf(gross: Money, rate: number): Money {
  return new Money(gross.amount.times(rate).dividedBy(100 + rate).toDecimalPlaces(2, Decimal.ROUND_HALF_UP));
}
```

**Po (`AmountVisitor.ts`, nowy plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { OrderItemVisitor } from './OrderItemVisitor.js';
import type { SnackItem } from './SnackItem.js';
import type { TicketItem } from './TicketItem.js';
import type { VoucherItem } from './VoucherItem.js';

export class AmountVisitor implements OrderItemVisitor<Money> {
  visitTicket(ticket: TicketItem): Money {
    return ticket.price;
  }

  visitSnack(snack: SnackItem): Money {
    return snack.price;
  }

  visitVoucher(voucher: VoucherItem): Money {
    return Money.ZERO.minus(voucher.value);
  }
}
```

**Po (`VatVisitor.ts`, nowy plik):**

```typescript
import { Decimal } from 'decimal.js';

import { Money } from '../../../shared/Money.js';
import type { OrderItemVisitor } from './OrderItemVisitor.js';
import type { SnackItem } from './SnackItem.js';
import type { TicketItem } from './TicketItem.js';
import type { VoucherItem } from './VoucherItem.js';

export class VatVisitor implements OrderItemVisitor<Money> {
  visitTicket(ticket: TicketItem): Money {
    return VatVisitor.vatOf(ticket.price, 8);
  }

  visitSnack(snack: SnackItem): Money {
    return VatVisitor.vatOf(snack.price, 23);
  }

  visitVoucher(_voucher: VoucherItem): Money {
    return Money.ZERO;
  }

  private static vatOf(gross: Money, rate: number): Money {
    return new Money(gross.amount.times(rate).dividedBy(100 + rate).toDecimalPlaces(2, Decimal.ROUND_HALF_UP));
  }
}
```

**Po (`ReceiptPrinter.ts`, cały plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import { AmountVisitor } from './AmountVisitor.js';
import type { OrderItem } from './OrderItem.js';
import { ReceiptLineVisitor } from './ReceiptLineVisitor.js';
import { VatVisitor } from './VatVisitor.js';

export class ReceiptPrinter {
  private readonly lines = new ReceiptLineVisitor();
  private readonly amounts = new AmountVisitor();
  private readonly vats = new VatVisitor();

  print(items: readonly OrderItem[]): string {
    let text = '';
    let total = Money.ZERO;
    let vat = Money.ZERO;
    for (const item of items) {
      text += `${item.accept(this.lines)}\n`;
      total = total.plus(item.accept(this.amounts));
      vat = vat.plus(item.accept(this.vats));
    }
    return `${text}Razem: ${total.max(Money.ZERO).toString()}\nVAT: ${vat.toString()}\n`;
  }
}
```

**Uruchom:** test zielony; `S19SolutionTest` dodaje operację "grupa VAT" jako nowy Visitor.
**Co powiedzieć:** macierz zmian: nowa operacja - nowa klasa, tanio; nowy rodzaj pozycji - zmiana interfejsu i **wszystkich** Visitorów.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s19 1 2`

### Krok 3: alternatywa TypeScript - unia dyskryminowana + switch

**Zmiany:**

1. Zamień interfejs `OrderItem` na zamkniętą unię: `export type OrderItem = TicketItem | SnackItem | VoucherItem`.
2. W każdej klasie pozycji dodaj dyskryminator `readonly kind = 'ticket'` (odpowiednio `'snack'`, `'voucher'`) i usuń `accept`.
3. Usuń pliki `OrderItemVisitor.ts`, `ReceiptLineVisitor.ts`, `AmountVisitor.ts`, `VatVisitor.ts`.
4. W `ReceiptPrinter` zapisz operacje jako statyczne metody ze `switch (item.kind)` zakończonym `default: return assertNever(item)`; w linii paragonu użyj destrukturyzacji w gałęzi (`const { title, format, price } = item`).

**Przed:** `ReceiptPrinter.ts`, `OrderItem.ts` i `TicketItem.ts` - jak w blokach Po kroków 1-2.

**Po (`OrderItem.ts`, cały plik):**

```typescript
import type { SnackItem } from './SnackItem.js';
import type { TicketItem } from './TicketItem.js';
import type { VoucherItem } from './VoucherItem.js';

export type OrderItem = TicketItem | SnackItem | VoucherItem;
```

**Po (`TicketItem.ts`, cały plik; w `SnackItem.ts` i `VoucherItem.ts` analogicznie `readonly kind = 'snack'` / `readonly kind = 'voucher'`, konstruktory bez zmian):**

```typescript
import type { Money } from '../../../shared/Money.js';

export class TicketItem {
  readonly kind = 'ticket';

  constructor(readonly title: string, readonly format: string, readonly price: Money) {}
}
```

**Po (`ReceiptPrinter.ts`, cały plik):**

```typescript
import { Decimal } from 'decimal.js';

import { assertNever } from '../../../../shared/assertNever.js';
import { Money } from '../../../shared/Money.js';
import type { OrderItem } from './OrderItem.js';

export class ReceiptPrinter {
  print(items: readonly OrderItem[]): string {
    let text = '';
    let total = Money.ZERO;
    let vat = Money.ZERO;
    for (const item of items) {
      text += `${ReceiptPrinter.line(item)}\n`;
      total = total.plus(ReceiptPrinter.amount(item));
      vat = vat.plus(ReceiptPrinter.vat(item));
    }
    return `${text}Razem: ${total.max(Money.ZERO).toString()}\nVAT: ${vat.toString()}\n`;
  }

  static line(item: OrderItem): string {
    switch (item.kind) {
      case 'ticket': {
        const { title, format, price } = item;
        return `Bilet ${title} ${format} ${price.toString()}`;
      }
      case 'snack': {
        const { name, price } = item;
        return `${name} ${price.toString()}`;
      }
      case 'voucher': {
        const { code, value } = item;
        return `Voucher ${code} -${value.toString()}`;
      }
      default: return assertNever(item);
    }
  }

  static amount(item: OrderItem): Money {
    switch (item.kind) {
      case 'ticket': return item.price;
      case 'snack': return item.price;
      case 'voucher': return Money.ZERO.minus(item.value);
      default: return assertNever(item);
    }
  }

  static vat(item: OrderItem): Money {
    switch (item.kind) {
      case 'ticket': return ReceiptPrinter.vatOf(item.price, 8);
      case 'snack': return ReceiptPrinter.vatOf(item.price, 23);
      case 'voucher': return Money.ZERO;
      default: return assertNever(item);
    }
  }

  private static vatOf(gross: Money, rate: number): Money {
    return new Money(gross.amount.times(rate).dividedBy(100 + rate).toDecimalPlaces(2, Decimal.ROUND_HALF_UP));
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** ta sama kontrola kompilatora co w Visitorze, bez ceremonii `accept/visit`. Visitor ma sens, gdy zestawu typów nie da się zamknąć w unii (inny moduł, biblioteka, rozszerzenia) albo gdy odwiedzający ma stan i logikę przejścia struktury.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s19 2 3`

### Rozwiązanie i uzasadnienie

Dwie poprawne formy docelowe: klasyczny Visitor (`step2`) i wyczerpujący `switch` po zamkniętej unii (`step3`). Macierz zmian:

| Częsta zmiana | Naturalniejszy kierunek |
| --- | --- |
| nowe operacje, stabilne rodzaje pozycji | Visitor albo switch po unii dyskryminowanej |
| nowe rodzaje pozycji, stabilne operacje | metody polimorficzne w pozycjach |
| jedna prosta akumulacja | Collecting Parameter (scena s18) |

### Pułapki

- `default` bez `assertNever` (np. `default: return Money.ZERO`) w `switch` po unii - wyłącza kontrolę kompilatora dla nowych typów.
- VAT zaokrąglany per pozycja kontra od sumy - różne wyniki, trzeba zachować sposób ze start.
- Visitor dla hierarchii, do której ciągle dochodzą typy - każdy nowy typ dotyka wszystkich Visitorów.

### Pytanie do sali

Dochodzi pozycja "karta podarunkowa" i operacja "eksport do księgowości". Która forma przyjmie te zmiany taniej?

## Scena s20. Mapa decyzji - jedna tabela, dwie struktury docelowe

**Temat ze slajdów:** 6. Najpierw rodzaj zmienności, potem wzorzec
**Katalog:** `typescript/src/workshop/m6/s20_decisionmap` · **Test:** `scripts/warsztat.sh --lang ts test m6/s20` (`S20EquivalenceTest.test.ts`, `S20SolutionTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `ShowPricing` ma tabelę cen 3x3 wpisaną w zagnieżdżone warunki, w których splecione są format i reguła dnia. Najpierw rozplatamy dwie osie, a potem z tego samego punktu budujemy dwie alternatywy: Strategy dla reguły dnia albo typ formatu z zachowaniem.

**Zasada:** Wzorzec wybieramy według rodzaju zmienności, a nie kształtu kodu - ten sam `switch` może sygnalizować różne problemy. Pytamy, która oś zmienia się częściej, i tam budujemy punkt rozszerzenia. Gdy tego nie wiemy, zostajemy przy prostej strukturze bez nowych typów.

**Efekt:** Obie ścieżki są behawioralnie równoważne, a różnią się kosztem przyszłej zmiany: A tanio przyjmuje nowe akcje dniowe, B nowe formaty. Reguła zależna od obu osi naraz łamie założenie niezależności i wtedy tabela może być lepsza niż wzorzec.

**Różnica względem Javy:** `DayOfWeek` to unia literałów (`'MONDAY' | ... | 'SUNDAY'`) z `shared/time.ts`. `@FunctionalInterface DayPolicy` to typ funkcyjny `(base: Money) => Money`, a kalendarz - funkcja `(day) => DayPolicy`, więc wywołanie to `this.calendar(day)(base)` zamiast `calendar.apply(day).apply(base)`. `enum Format` z zachowaniem to klasa z instancjami statycznymi (`TWO_D`, `THREE_D`, `IMAX`), prywatnym konstruktorem i `values()`. Test równoważności parsuje dzień przez `DAYS_OF_WEEK` (odpowiednik `DayOfWeek.valueOf`).

### Co widzimy

`ShowPricing.price(day, format)` ma tabelę cen 3x3 wpisaną w zagnieżdżone warunki. Dwie osie zmienności - format i reguła dnia ("tani wtorek" -30%, weekend +2.00) - są splecione.

```typescript
if (format === '2D') {
  return Money.of(day === 'TUESDAY' ? '17.50' : weekend ? '27.00' : '25.00');
} else if (format === '3D') {
  return Money.of(day === 'TUESDAY' ? '22.40' : weekend ? '34.00' : '32.00');
} ...
```

Ta scena ma **dwie ścieżki**: krok 1 jest wspólny, krok 2 to ścieżka A (Strategy dla reguły dnia), krok 3 to ścieżka B (typ formatu z zachowaniem) - budowana od kroku 1, nie od kroku 2. Test równoważności sprawdza pełną tabelę dla obu ścieżek.

### Krok 1: rozplecenie osi (wspólny)

**Zmiany:**

1. Zauważ, że tabela to dwie niezależne reguły: cena bazowa formatu i korekta dnia.
2. Wydziel `private static basePrice(format)` ze `switch` po formacie (`'25.00'`, `'32.00'`, `'40.00'`, nieznany format rzuca ten sam wyjątek) (Extract Method).
3. Wydziel `private static adjustForDay(day, base)` ze `switch` po dniu: wtorek `base.minus(base.percent(30))`, sobota i niedziela `base.plus(Money.of('2.00'))`, reszta `base`.
4. `price` to złożenie obu metod; zmienna `weekend` znika.

**Przed:**

```typescript
price(day: DayOfWeek, format: string): Money {
  const weekend = day === 'SATURDAY' || day === 'SUNDAY';
  if (format === '2D') {
    return Money.of(day === 'TUESDAY' ? '17.50' : weekend ? '27.00' : '25.00');
  } else if (format === '3D') {
    return Money.of(day === 'TUESDAY' ? '22.40' : weekend ? '34.00' : '32.00');
  } else if (format === 'IMAX') {
    return Money.of(day === 'TUESDAY' ? '28.00' : weekend ? '42.00' : '40.00');
  }
  throw new IllegalArgumentError(`unknown format: ${format}`);
}
```

**Po (`ShowPricing.ts`, cały plik; importy bez zmian):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import { Money } from '../../../shared/Money.js';
import type { DayOfWeek } from '../../../shared/time.js';

export class ShowPricing {
  price(day: DayOfWeek, format: string): Money {
    return ShowPricing.adjustForDay(day, ShowPricing.basePrice(format));
  }

  private static basePrice(format: string): Money {
    switch (format) {
      case '2D': return Money.of('25.00');
      case '3D': return Money.of('32.00');
      case 'IMAX': return Money.of('40.00');
      default: throw new IllegalArgumentError(`unknown format: ${format}`);
    }
  }

  private static adjustForDay(day: DayOfWeek, base: Money): Money {
    switch (day) {
      case 'TUESDAY': return base.minus(base.percent(30));
      case 'SATURDAY':
      case 'SUNDAY': return base.plus(Money.of('2.00'));
      default: return base;
    }
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m6/s20` - zielone (9 cen i nieznany format).
**Co powiedzieć:** to jest moment decyzji. Ten sam `switch` może sygnalizować różne problemy - pytamy, **która oś zmienia się częściej**.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s20 0 1`

### Krok 2: ścieżka A - zmienia się reguła dnia (Strategy)

**Zmiany:**

1. Utwórz nowy plik `DayPolicy.ts`: typ funkcyjny `export type DayPolicy = (base: Money) => Money`.
2. Utwórz nowy plik `DayPolicies.ts` ze stałymi `CHEAP_TUESDAY`, `WEEKEND`, `REGULAR` (ciała gałęzi `adjustForDay`) i kalendarzem `static standard(day): DayPolicy` ze `switch` po dniu.
3. W `ShowPricing` usuń `adjustForDay`; dodaj pole `calendar: (day: DayOfWeek) => DayPolicy` i konstruktor z parametrem domyślnym - kalendarzem standardowym.
4. `price` woła `this.calendar(day)(ShowPricing.basePrice(format))`. Format zostaje prostym `switch`.

**Przed:** `ShowPricing.ts` - jak w bloku Po kroku 1.

**Po (`DayPolicy.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';

/** Korekta ceny za dzień jako wymienny algorytm - Strategy. */
export type DayPolicy = (base: Money) => Money;
```

**Po (`DayPolicies.ts`, nowy plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { DayOfWeek } from '../../../shared/time.js';
import type { DayPolicy } from './DayPolicy.js';

export class DayPolicies {
  static readonly CHEAP_TUESDAY: DayPolicy = (base) => base.minus(base.percent(30));
  static readonly WEEKEND: DayPolicy = (base) => base.plus(Money.of('2.00'));
  static readonly REGULAR: DayPolicy = (base) => base;

  private constructor() {}

  static standard(day: DayOfWeek): DayPolicy {
    switch (day) {
      case 'TUESDAY': return DayPolicies.CHEAP_TUESDAY;
      case 'SATURDAY':
      case 'SUNDAY': return DayPolicies.WEEKEND;
      default: return DayPolicies.REGULAR;
    }
  }
}
```

**Po (`ShowPricing.ts`, cały plik):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import { requireNonNull } from '../../../../shared/requireNonNull.js';
import { Money } from '../../../shared/Money.js';
import type { DayOfWeek } from '../../../shared/time.js';
import { DayPolicies } from './DayPolicies.js';
import type { DayPolicy } from './DayPolicy.js';

export class ShowPricing {
  private readonly calendar: (day: DayOfWeek) => DayPolicy;

  constructor(calendar: (day: DayOfWeek) => DayPolicy = (day) => DayPolicies.standard(day)) {
    this.calendar = requireNonNull(calendar, 'calendar');
  }

  price(day: DayOfWeek, format: string): Money {
    return this.calendar(day)(ShowPricing.basePrice(format));
  }

  private static basePrice(format: string): Money {
    switch (format) {
      case '2D': return Money.of('25.00');
      case '3D': return Money.of('32.00');
      case 'IMAX': return Money.of('40.00');
      default: throw new IllegalArgumentError(`unknown format: ${format}`);
    }
  }
}
```

**Uruchom:** test zielony; `pathAMakesANewDayCampaignCheap` dodaje "środę seniora" bez dotykania formatów.
**Co powiedzieć:** wybierz tę ścieżkę, gdy marketing co miesiąc zmienia akcje dniowe, a formaty są stabilne. Zestaw polityk jest otwarty i wstrzykiwany.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s20 1 2`

### Krok 3: ścieżka B - zmienia się zestaw formatów (typ z zachowaniem)

**Zmiany:**

1. Pokaż alternatywę budowaną od kroku 1, nie od kroku 2.
2. Utwórz nowy plik `Format.ts`: klasa z prywatnym konstruktorem, stałymi instancjami `TWO_D`, `THREE_D`, `IMAX` (kod i cena bazowa), `values()` oraz `Format.of(code)` rzucającym ten sam wyjątek co dotąd.
3. Przenieś regułę dnia do metody `priceOn(day)` w `Format` - zostaje zwykłym `switch` w typie.
4. `ShowPricing.price` tylko deleguje: `Format.of(format).priceOn(day)`; metody `basePrice` i `adjustForDay` znikają. Plików ścieżki A (`DayPolicy.ts`, `DayPolicies.ts`) w tej ścieżce nie ma - snapshot `step3/` ich nie zawiera.

**Przed:** `ShowPricing.ts` - jak w bloku Po kroku 1.

**Po (`Format.ts`, nowy plik):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import { Money } from '../../../shared/Money.js';
import type { DayOfWeek } from '../../../shared/time.js';

export class Format {
  static readonly TWO_D = new Format('2D', '25.00');
  static readonly THREE_D = new Format('3D', '32.00');
  static readonly IMAX = new Format('IMAX', '40.00');

  private readonly base: Money;

  private constructor(private readonly code: string, base: string) {
    this.base = Money.of(base);
  }

  static values(): readonly Format[] {
    return [Format.TWO_D, Format.THREE_D, Format.IMAX];
  }

  static of(code: string): Format {
    for (const format of Format.values()) {
      if (format.code === code) {
        return format;
      }
    }
    throw new IllegalArgumentError(`unknown format: ${code}`);
  }

  priceOn(day: DayOfWeek): Money {
    switch (day) {
      case 'TUESDAY': return this.base.minus(this.base.percent(30));
      case 'SATURDAY':
      case 'SUNDAY': return this.base.plus(Money.of('2.00'));
      default: return this.base;
    }
  }
}
```

**Po (`ShowPricing.ts`, cały plik):**

```typescript
import type { Money } from '../../../shared/Money.js';
import type { DayOfWeek } from '../../../shared/time.js';
import { Format } from './Format.js';

export class ShowPricing {
  price(day: DayOfWeek, format: string): Money {
    return Format.of(format).priceOn(day);
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** wybierz tę ścieżkę, gdy dochodzą formaty (4DX, ScreenX) z własnymi wyjątkami od reguł, a kalendarz jest stabilny. Porównaj `scripts/warsztat.sh --lang ts diff m6/s20 1 3` z `diff m6/s20 1 2`.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m6/s20 1 3` (alternatywa dla kroku 2; `diff 2 3` pokazuje zamianę ścieżki)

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

Sceny s11 i s13 (po 2 kroki) dobrze sprawdzają się jako samodzielna praca uczestników w parach, a s04 i s05 jako jeden blok "Factory" z porównaniem obu refaktoryzacji.

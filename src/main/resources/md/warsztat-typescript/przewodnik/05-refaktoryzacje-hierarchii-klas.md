# Moduł 5. Refaktoryzacje hierarchii klas - warsztat CineLegacy (TypeScript): przewodnik prowadzącego

Szesnaście małych scen w domenie kina CineLegacy pokazuje każdy ruch z modułu 5: Pull Up / Push Down, Extract Superclass / Subclass / Interface, Collapse Hierarchy, kompozycję zamiast dziedziczenia, a także semantykę języka, która sprawia, że te ruchy bywają niebezpieczne (przeciążenia, ukrywanie pól, konstruktory, wymazywanie typów, hierarchie zamknięte, zgodność z już zbudowanym kodem, serializacja, proxy). Każda scena ma katalog `start` (na nim pracujesz na żywo), kompletne snapshoty `stepN` i testy, które po każdym kroku mają być zielone.

To wersja przewodnika dla portu TypeScript. Kod scen leży w `typescript/src/workshop/m5/sNN_.../{start,step1,...}`, testy w `typescript/test/workshop/m5/sNN_.../`, a pokaz prowadzimy w VS Code. Sceny s01-s08 i s14 są wierne Javie niemal ruch w ruch. Sceny s09-s13, s15 i s16 dotyczą mechanizmów, których TypeScript nie ma albo ma w innej postaci (przeciążenia, ukrywanie pól, prolog konstruktora, metody bridge, `sealed`, zgodność binarna, serializacja Javy) - tam scena pokazuje najbliższy odpowiednik ze świata TS/JS, a akapit **Różnica względem Javy** mówi, co i dlaczego wygląda inaczej.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh --lang ts list m5              # sceny i kroki modułu 5
scripts/warsztat.sh --lang ts test m5/s01          # testy jednej sceny (albo całego modułu: m5, 238 testów)
scripts/warsztat.sh --lang ts diff m5/s01 0 1      # co zmienia krok 1 względem start
scripts/warsztat.sh --lang ts diff m5/s01 0 1 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh --lang ts jump m5/s01 2        # nie zdążyłeś? start = snapshot step2
scripts/warsztat.sh --lang ts next m5/s01          # następny krok do start + podsumowanie zmian
scripts/warsztat.sh next                           # kolejny krok tej samej sceny (język i scena zapamiętane)
scripts/warsztat.sh prev                           # krok wstecz
scripts/warsztat.sh status                         # który krok jest teraz w start
scripts/warsztat.sh --lang ts reset m5/s01         # przywraca start z repozytorium
```

- Zasada: **jeden krok - jeden test - jedno zdanie komentarza**. Po każdym ruchu w VS Code uruchamiasz test sceny (skrypt albo przycisk Run przy teście w rozszerzeniu Vitest), zanim cokolwiek powiesz.
- **Krok po kroku bez numerów:** `scripts/warsztat.sh --lang ts next m5/sNN` wstawia do `start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `start`. Skrypt pamięta język i ostatnią scenę, więc po pierwszym `next` ze sceną wystarczy samo `next`. Ręczne zmiany w `start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- Test `SNNEquivalenceTest` sprawdza, że start i wszystkie kroki zachowują się tak samo. `SNNSolutionTest` pokazuje to, czego równoważność nie widzi: klasę deklarującą członka, klasę w czasie działania, pułapkę semantyki, zgodność z już zbudowanym kodem.
- Sceny o pułapkach (s08-s11, s13) mają w `SNNSolutionTest` testy o nazwie `start...`, które **dokumentują pułapkę w start**. Gdy naprawisz start na żywo, te testy zrobią się czerwone - to jest dowód, że pułapka zniknęła. Powiedz to sali przed pierwszym krokiem. `reset` przywraca stan wyjściowy.
- Pozostałe testy strukturalne sprawdzają snapshoty `stepN`, więc praca na `start` ich nie psuje.
- **Refleksja w TypeScripcie.** Javowe `getDeclaredMethods()`, `getSuperclass()` czy `Modifier` mają w teście dwa odpowiedniki (pomocnik `typescript/test/workshop/m5/reflection.ts`). To, co istnieje w czasie działania, sprawdzamy na prototypach (`Object.getOwnPropertyNames(Klasa.prototype)`, `Object.getPrototypeOf(Klasa)`). To, co kompilator wymazuje (`abstract`, `readonly`, `static`, pola `#`, typy pól), czytamy z drzewa składni pliku sceny przez API kompilatora TypeScript. Sceny s09, s13, s15 i s16 dodatkowo kompilują w pamięci mały fragment kodu i sprawdzają kod błędu (np. TS2416, TS2322) - to test tego, co zobaczyłby `tsc`.
- **Test to nie kompilacja.** Vitest uruchamia kod bez sprawdzania typów. Tam, gdzie scena opiera się na kontroli kompilatora (s09, s12, s13, s15, s16), uruchom też `npm run typecheck` w katalogu `typescript` albo pokaż podkreślenia w VS Code.
- Konwencje portu w całym module: pola prywatne to pola ES `#nazwa` (prywatne także w czasie działania, dzięki temu pole `#seat` i akcesor `seat()` mogą mieć tę samą nazwę jak w Javie), `final` pola to `readonly`, a `@Override` to słowo kluczowe `override` (wymuszane przez `noImplicitOverride`). TypeScript nie ma metod ani klas `final`: tam, gdzie Java dodaje `final`, snapshot ma komentarz "w Javie final", a test sprawdza sens (metoda jest na prototypie bazy i żadna podklasa jej nie deklaruje).
- Refaktoryzacje w VS Code: zaznaczenie i ⌃⇧R (Refactor...) daje Extract to method / Extract to function / Extract to constant, F2 to Rename Symbol, ⌘. (Quick Fix) m.in. Implement interface i Add missing member, a Move to a new file / Move to file przenosi deklaracje najwyższego poziomu. **Pull Members Up, Push Members Down, Extract Superclass, Extract Subclass, Extract Interface, Change Signature ani Safe Delete nie ma** - wszystkie ruchy na hierarchii robimy ręcznie (wytnij, wklej, popraw `super(...)` i `override`), a listę miejsc do poprawy daje `npm run typecheck` (albo Find All References ⇧⌥F12). Właśnie dlatego w tym module test po każdym ruchu jest ważniejszy niż zwykle.

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Katalog | Czas |
| --- | --- | --- | --- | --- |
| s01 | 5.1. Przeniesienie metody w górę (Pull Up Method) | 3 | `m5/s01_pullupmethod` | ~12 min |
| s02 | 5.1. Przeniesienie pola w górę (Pull Up Field) | 3 | `m5/s02_pullupfield` | ~10 min |
| s03 | 5.2. Przeniesienie w dół (Push Down Method / Field) | 3 | `m5/s03_pushdown` | ~12 min |
| s04 | 5.3. Wyodrębnienie klasy bazowej (Extract Superclass) | 3 | `m5/s04_extractsuperclass` | ~15 min |
| s05 | 5.4. Wyodrębnienie podklasy (Extract Subclass) | 4 | `m5/s05_extractsubclass` | ~15 min |
| s06 | 5.5. Wyodrębnienie interfejsu (Extract Interface) | 3 | `m5/s06_extractinterface` | ~12 min |
| s07 | 5.6. Spłaszczenie hierarchii (Collapse Hierarchy) | 3 | `m5/s07_collapsehierarchy` | ~8 min |
| s08 | 5.7. Kompozycja zamiast dziedziczenia (Replace Inheritance with Composition) | 2 | `m5/s08_composition` | ~12 min |
| s09 | 5. Pułapki języka: kto wybiera metodę i kiedy | 2 | `m5/s09_overloading` | ~10 min |
| s10 | 5. Pułapki języka: kto wybiera metodę i kiedy | 2 | `m5/s10_fieldhiding` | ~8 min |
| s11 | 5. Pułapki języka: konstruktor i zamknięta hierarchia | 2 | `m5/s11_constructorcall` | ~8 min |
| s12 | 5. Pułapki języka: konstruktor i zamknięta hierarchia | 2 | `m5/s12_bridgemethods` | ~10 min |
| s13 | 5. Pułapki języka: konstruktor i zamknięta hierarchia | 3 | `m5/s13_sealed` | ~12 min |
| s14 | 5. Dziedziczenie to obietnica, a nie sposób na wspólny kod; 5.7. Kompozycja: co się przy tym zmienia | 2 | `m5/s14_reuse` | ~10 min |
| s15 | 5. Hierarchia bywa formatem danych i publicznym API | 4 | `m5/s15_compatibility` | ~15 min |
| s16 | 5. Hierarchia bywa formatem danych i publicznym API | 3 | `m5/s16_serializationproxy` | ~12 min |

## Scena s01. Pull Up Method - najpierw ujednolicić ciała

**Temat ze slajdów:** 5.1. Przeniesienie metody w górę (Pull Up Method)
**Katalog:** `typescript/src/workshop/m5/s01_pullupmethod` · **Test:** `scripts/warsztat.sh --lang ts test m5/s01` (`typescript/test/workshop/m5/s01_pullupmethod/`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Trzy podklasy `Ticket` mają własne `label()`, różne tekstem, a robiące to samo. Najpierw ujednolicamy ciała, potem wciągamy do bazy abstrakcyjne `price()` jako punkt rozszerzenia, a na końcu jedno wspólne `label()`.

**Zasada:** Pull Up Method przenosi metodę na najniższy poziom hierarchii, na którym jest prawdziwa dla wszystkich potomków. Porównujemy kontrakty, a nie tekst: identyczne ciało nie gwarantuje tego samego zachowania, a różny tekst może kodować ten sam kontrakt.

**Efekt:** Podklasy zawierają tylko regułę ceny, a `BoxOffice` pracuje na typie bazowym. W Javie kosztem jest `final` na `label()`; w TypeScripcie `final` nie istnieje, więc regułę "żadna podklasa nie deklaruje `label()`" pilnuje test, a nie kompilator.

**Różnica względem Javy:** trzy "różne teksty, to samo zachowanie" to w porcie operator `+`, `util.format('%s: %s', ...)` z `node:util` (odpowiednik `String.format`) i `[...].join('')` (odpowiednik `StringBuilder`). TypeScript nie ma wyrażenia `switch`, więc `BoxOffice` w kroku 3 przypisuje bilet do zmiennej `let ticket: Ticket` w zwykłym `switch`. Metod `final` nie ma - `step3/Ticket.ts` ma komentarz, a `S01SolutionTest` sprawdza, że `label` leży tylko na prototypie `Ticket`.

### Co widzimy

Trzy bilety (`StandardTicket`, `StudentTicket`, `VipTicket`) mają wspólną nadklasę `Ticket`, ale każdy deklaruje własne `label()`. Ciała różnią się tekstem, a robią to samo:

```typescript
return this.title() + ': ' + this.price();                 // StandardTicket
return format('%s: %s', this.title(), this.price());       // StudentTicket
return [this.title(), ': ', this.price()].join('');        // VipTicket
```

VS Code nie ma Pull Members Up, a nawet w IDE, które go ma, ruch nie przejdzie dla metod, które nie są identyczne. Do tego `label()` woła `price()`, którego baza nie zna. Klient `BoxOffice` musi znać konkretne klasy.

### Krok 1: Ujednolicenie ciał metod

**Zmiany:**

1. W klasie `StudentTicket` ciało metody `label()` z `format('%s: %s', ...)` zastępujemy sklejaniem operatorem `+`, dokładnie takim jak w `StandardTicket`.
2. W klasie `VipTicket` tak samo znika tablica z `join('')`, a `label()` dostaje to samo ciało.
3. W `StudentTicket` usuwamy nieużywany już import `format` z `node:util` (Quick Fix ⌘. > Remove unused declaration albo Organize Imports, ⇧⌥O).
4. `StandardTicket`, `Ticket` i `BoxOffice` zostają bez zmian. Ciało kopiujemy ręcznie i sprawdzamy, że wynik jest ten sam. Tak jest, bo wszystkie trzy wersje zamieniają `Money` na tekst przez `toString()`.

**Przed (`StudentTicket.ts`):**

```typescript
label(): string {
  return format('%s: %s', this.title(), this.price());
}
```

**Przed (`VipTicket.ts`):**

```typescript
label(): string {
  return [this.title(), ': ', this.price()].join('');
}
```

**Po (`StudentTicket.ts` i `VipTicket.ts` - to samo ciało):**

```typescript
label(): string {
  return this.title() + ': ' + this.price();
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s01` - 15 testów zielonych.
**Co powiedzieć:** Pull Up wymaga identycznego ciała, więc najpierw robimy z trzech wersji jedną. To osobny, bezpieczny krok, a test pilnuje, że format się nie zmienił.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s01 0 1`

### Krok 2: Pull Up price() jako metoda abstrakcyjna

**Zmiany:**

1. Do klasy `Ticket` dopisujemy ręcznie deklarację `abstract price(): Money` (klasa już jest `abstract`). Baza obiecuje teraz cenę, ale jej nie liczy.
2. W `StandardTicket`, `StudentTicket` i `VipTicket` metoda `price()` dostaje słowo `override`. Bez niego opcja `noImplicitOverride` zgłosi błąd. Ciała, czyli reguły ceny, się nie zmieniają.
3. Metoda `label()` zostaje jeszcze w podklasach, a `BoxOffice` się nie zmienia.

**Przed (`Ticket.ts`):**

```typescript
export abstract class Ticket {
  readonly #title: string;
  readonly #basePrice: Money;

  protected constructor(title: string, basePrice: Money) {
    this.#title = requireNonNull(title, 'title');
    this.#basePrice = requireNonNull(basePrice, 'basePrice');
  }

  title(): string {
    return this.#title;
  }

  basePrice(): Money {
    return this.#basePrice;
  }
}
```

**Przed (`StandardTicket.ts`):**

```typescript
price(): Money {
  return this.basePrice();
}
```

**Po (`Ticket.ts`):**

```typescript
export abstract class Ticket {
  readonly #title: string;
  readonly #basePrice: Money;

  protected constructor(title: string, basePrice: Money) {
    this.#title = requireNonNull(title, 'title');
    this.#basePrice = requireNonNull(basePrice, 'basePrice');
  }

  title(): string {
    return this.#title;
  }

  basePrice(): Money {
    return this.#basePrice;
  }

  abstract price(): Money;
}
```

**Po (`StandardTicket.ts`):**

```typescript
override price(): Money {
  return this.basePrice();
}
```

(w `StudentTicket` i `VipTicket` zmiana jest taka sama: dochodzi tylko `override` przy `price()`)

**Uruchom:** test zielony.
**Co powiedzieć:** ciała `price()` są różne, więc do bazy idzie tylko deklaracja. To punkt rozszerzenia, dzięki któremu wspólne `label()` będzie mogło zamieszkać w bazie.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s01 1 2`

### Krok 3: Pull Up label() i klient na typie bazowym

**Zmiany:**

1. Metodę `label()` wycinamy ze `StandardTicket` i wklejamy do `Ticket`. VS Code nie ma Pull Members Up, więc robimy to ręcznie.
2. Identyczne kopie usuwamy ze `StudentTicket` i `VipTicket`. Pamiętaj o obu i uruchom test: to on sprawdza, że żadna podklasa nie deklaruje już `label()`.
3. W `BoxOffice` instrukcja `switch` przypisuje teraz bilet do zmiennej `let ticket: Ticket`, zamiast zwracać gotowy tekst. Metodę `label()` wołamy raz, na końcu, na typie bazowym.

**Przed (`Ticket.ts`):**

```typescript
abstract price(): Money;
```

**Przed (`StandardTicket.ts`):**

```typescript
export class StandardTicket extends Ticket {
  constructor(title: string, basePrice: Money) {
    super(title, basePrice);
  }

  override price(): Money {
    return this.basePrice();
  }

  label(): string {
    return this.title() + ': ' + this.price();
  }
}
```

**Przed (`BoxOffice.ts`):**

```typescript
label(kind: string, title: string, basePrice: Money): string {
  switch (kind) {
    case 'STUDENT': return new StudentTicket(title, basePrice).label();
    case 'VIP': return new VipTicket(title, basePrice).label();
    default: return new StandardTicket(title, basePrice).label();
  }
}
```

**Po (`Ticket.ts`):**

```typescript
abstract price(): Money;

label(): string {
  return this.title() + ': ' + this.price();
}
```

**Po (`StandardTicket.ts`):**

```typescript
export class StandardTicket extends Ticket {
  constructor(title: string, basePrice: Money) {
    super(title, basePrice);
  }

  override price(): Money {
    return this.basePrice();
  }
}
```

**Po (`BoxOffice.ts`):**

```typescript
label(kind: string, title: string, basePrice: Money): string {
  let ticket: Ticket;
  switch (kind) {
    case 'STUDENT': ticket = new StudentTicket(title, basePrice); break;
    case 'VIP': ticket = new VipTicket(title, basePrice); break;
    default: ticket = new StandardTicket(title, basePrice);
  }
  return ticket.label();
}
```

(`StudentTicket` i `VipTicket` tak samo tracą metodę `label()` i zachowują tylko konstruktor i `price()`)

**Uruchom:** test zielony. `S01SolutionTest` sprawdza, że `label` jest na prototypie `Ticket`, żadna podklasa go nie deklaruje (wszystkie dziedziczą tę samą funkcję), a `price` w źródle `Ticket` ma modyfikator `abstract`.
**Co powiedzieć:** metoda trafiła na najniższy poziom, na którym jest prawdziwa dla wszystkich potomków. W Javie `final` chroniłby przed przypadkowym nadpisaniem przez podklasę spoza repozytorium, która miała własne `label()` - jej kompilacja by się wywróciła. W TypeScripcie takiej ochrony nie ma: podklasa z własnym `label()` (z `override`) skompiluje się i po cichu zmieni zachowanie. Zostaje test, przegląd kodu albo reguła lintera.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s01 2 3`

### Rozwiązanie i uzasadnienie

`step3/Ticket.ts` ma abstrakcyjne `price()` i wspólne `label()` (w Javie `final`). Podklasy zawierają tylko to, co naprawdę różne: regułę ceny. Klient tworzy konkretny bilet w jednym miejscu, a dalej pracuje na typie bazowym.

### Pułapki

- Pull Up metody o tej samej sygnaturze, ale innym kontrakcie (np. `label()` jednej podklasy dodaje walutę). Tekst to nie kontrakt.
- Metoda wciągnięta do bazy, która korzysta z pola dostępnego tylko w jednej podklasie - kusi wtedy `protected` pole albo getter "na zapas".
- Zewnętrzna podklasa z metodą o tej samej nazwie staje się nieplanowanym override. W Javie `final` zamienia to w błąd kompilacji; w TS `noImplicitOverride` wymusi przynajmniej słowo `override` - autor podklasy zobaczy, że nadpisuje, ale nikt mu tego nie zabroni.
- Refleksja: `Object.getOwnPropertyNames(StudentTicket.prototype)` przestaje zawierać `label` po Pull Up (scena s15).

### Pytanie do sali

Czy `label()` powinno być "finalne" (w TS: chronione testem albo regułą), jeśli za rok pojawi się bilet z etykietą w innym formacie? Co wtedy zrobicie?

## Scena s02. Pull Up Field - to samo znaczenie, typ i cykl życia

**Temat ze slajdów:** 5.1. Przeniesienie pola w górę (Pull Up Field)
**Katalog:** `typescript/src/workshop/m5/s02_pullupfield` · **Test:** `scripts/warsztat.sh --lang ts test m5/s02` (`typescript/test/workshop/m5/s02_pullupfield/`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** Każdy bilet trzyma miejsce na sali po swojemu: inna nazwa pola, setter zamiast konstruktora, normalizacja w VIP. Wyrównujemy nazwę i cykl życia pól, a dopiero potem przenosimy jedno pole `#seat` do `Ticket`.

**Zasada:** Pull Up Field łączy pola tylko wtedy, gdy mają to samo znaczenie, typ, cykl życia, walidację i moment inicjalizacji. Pole w bazie jest prywatne i ustawiane przez `super(...)`, a nie surowe `protected`. Ten sam typ i podobna nazwa to za mało - dlatego `#studentId` zostaje.

**Efekt:** Stan miejsca ma jedno źródło, a normalizacja VIP została w podklasie, która przekazuje bazie gotową wartość. Znika setter, więc miejsce biletu normalnego jest teraz niemutowalne.

**Różnica względem Javy:** pola to pola prywatne ES (`#seat`, `#seatCode`, `#studentId`), a `final` to `readonly`. Pola `#` są niewidoczne z zewnątrz także w czasie działania, więc `S02SolutionTest` czyta ich deklaracje i modyfikatory ze źródła sceny. `#studentId` ma typ `string | null`, bo test (jak w Javie) podaje `null` dla biletów niestudenckich. `Locale.ROOT` w `toUpperCase` odpada - `toUpperCase()` w JS nie zależy od locale.

### Co widzimy

Każdy bilet przechowuje miejsce na sali, ale każdy po swojemu: `StandardTicket` ma mutowalne `#seat: string | undefined` ustawiane setterem, `StudentTicket` ma `#seatCode`, a `VipTicket` normalizuje wartość do wielkich liter. `#studentId` to zupełnie inne pojęcie.

```typescript
const ticket = new StandardTicket();   // klient w BoxOffice
ticket.setSeat(seat);
```

### Krok 1: Rename seatCode na seat

**Zmiany:**

1. W klasie `StudentTicket` pole `#seatCode` dostaje nazwę `#seat` (Rename Symbol, F2).
2. Parametr konstruktora nazywa się teraz `seat`, a akcesor `seatCode()` nazywa się `seat()`, tak samo jak w dwóch pozostałych biletach. Rename Symbol zmienia każdy symbol osobno, więc to trzy ruchy F2. Metoda `describe()` czyta pole pod nową nazwą.
3. Pole `#studentId` zostaje bez zmian, bo oznacza numer legitymacji, a nie miejsce na sali.

**Przed (`StudentTicket.ts`):**

```typescript
export class StudentTicket extends Ticket {
  readonly #seatCode: string;
  readonly #studentId: string | null;

  constructor(seatCode: string, studentId: string | null) {
    super();
    this.#seatCode = seatCode;
    this.#studentId = studentId;
  }

  seatCode(): string {
    return this.#seatCode;
  }

  override describe(): string {
    return 'STUDENT ' + this.#seatCode + ' (legitymacja ' + this.#studentId + ')';
  }
}
```

**Po (`StudentTicket.ts`):**

```typescript
export class StudentTicket extends Ticket {
  readonly #seat: string;
  readonly #studentId: string | null;

  constructor(seat: string, studentId: string | null) {
    super();
    this.#seat = seat;
    this.#studentId = studentId;
  }

  seat(): string {
    return this.#seat;
  }

  override describe(): string {
    return 'STUDENT ' + this.#seat + ' (legitymacja ' + this.#studentId + ')';
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s02` - 15 testów zielonych.
**Co powiedzieć:** to samo znaczenie musi mieć tę samą nazwę, inaczej nie połączymy pól. Rename jest bezpieczny, bo nikt spoza klasy nie używał `seatCode()`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s02 0 1`

### Krok 2: Ujednolicenie cyklu życia (konstruktor zamiast settera)

**Zmiany:**

1. W klasie `StandardTicket` dodajemy ręcznie konstruktor `constructor(seat: string)` z wywołaniem `super()`. Pole `#seat` oznaczamy jako `readonly` i zmieniamy jego typ ze `string | undefined` na `string`, bo od chwili utworzenia biletu zawsze ma wartość.
2. Usuwamy metodę `setSeat(...)`. Wcześniej sprawdzamy, kto jej używa (Find All References, ⇧⌥F12): tylko `BoxOffice`.
3. W `BoxOffice` blok z trzema instrukcjami (utwórz, ustaw miejsce, opisz) zastępujemy jednym wywołaniem `new StandardTicket(seat).describe()`.

**Przed (`StandardTicket.ts`):**

```typescript
export class StandardTicket extends Ticket {
  #seat: string | undefined;

  setSeat(seat: string): void {
    this.#seat = seat;
  }

  seat(): string | undefined {
    return this.#seat;
  }

  override describe(): string {
    return 'NORMAL ' + this.#seat;
  }
}
```

**Przed (`BoxOffice.ts`):**

```typescript
describe(kind: string, seat: string, studentId: string | null): string {
  switch (kind) {
    case 'STUDENT': return new StudentTicket(seat, studentId).describe();
    case 'VIP': return new VipTicket(seat).describe();
    default: {
      const ticket = new StandardTicket();
      ticket.setSeat(seat);
      return ticket.describe();
    }
  }
}
```

**Po (`StandardTicket.ts`):**

```typescript
export class StandardTicket extends Ticket {
  readonly #seat: string;

  constructor(seat: string) {
    super();
    this.#seat = seat;
  }

  seat(): string {
    return this.#seat;
  }

  override describe(): string {
    return 'NORMAL ' + this.#seat;
  }
}
```

**Po (`BoxOffice.ts`):**

```typescript
describe(kind: string, seat: string, studentId: string | null): string {
  switch (kind) {
    case 'STUDENT': return new StudentTicket(seat, studentId).describe();
    case 'VIP': return new VipTicket(seat).describe();
    default: return new StandardTicket(seat).describe();
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** pole mutowalne i pole `readonly` to dwa różne cykle życia. Gdybyśmy wciągnęli je do bazy teraz, jeden z biletów zmieniłby semantykę. Dopiero po tym kroku trzy pola mają ten sam typ, znaczenie, walidację i moment inicjalizacji.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s02 1 2`

### Krok 3: Pull Up Field seat i akcesora seat()

**Zmiany:**

1. Pole `readonly #seat: string` i akcesor `seat()` przenosimy ręcznie do `Ticket`, a ich duplikaty usuwamy z trzech podklas.
2. W `Ticket` dodajemy konstruktor `protected constructor(seat: string)`, który ustawia pole.
3. Konstruktory podklas zamiast `super()` i przypisania wołają `super(seat)`. `VipTicket` woła `super(seat.toUpperCase())`, więc normalizacja do wielkich liter zostaje w podklasie.
4. Metody `describe()` czytają miejsce przez odziedziczony akcesor `this.seat()`, bo pole `#seat` bazy jest niewidoczne w podklasie. Kompilator wskaże każde miejsce do poprawy. Pole `#studentId` zostaje w `StudentTicket`.

**Przed (`Ticket.ts`):**

```typescript
export abstract class Ticket {
  abstract describe(): string;
}
```

**Przed (`StandardTicket.ts`):**

```typescript
export class StandardTicket extends Ticket {
  readonly #seat: string;

  constructor(seat: string) {
    super();
    this.#seat = seat;
  }

  seat(): string {
    return this.#seat;
  }

  override describe(): string {
    return 'NORMAL ' + this.#seat;
  }
}
```

**Przed (`StudentTicket.ts`):**

```typescript
export class StudentTicket extends Ticket {
  readonly #seat: string;
  readonly #studentId: string | null;

  constructor(seat: string, studentId: string | null) {
    super();
    this.#seat = seat;
    this.#studentId = studentId;
  }

  seat(): string {
    return this.#seat;
  }

  override describe(): string {
    return 'STUDENT ' + this.#seat + ' (legitymacja ' + this.#studentId + ')';
  }
}
```

**Przed (`VipTicket.ts`):**

```typescript
export class VipTicket extends Ticket {
  readonly #seat: string;

  constructor(seat: string) {
    super();
    this.#seat = seat.toUpperCase();
  }

  seat(): string {
    return this.#seat;
  }

  override describe(): string {
    return 'VIP ' + this.#seat;
  }
}
```

**Po (`Ticket.ts`):**

```typescript
export abstract class Ticket {
  readonly #seat: string;

  protected constructor(seat: string) {
    this.#seat = seat;
  }

  seat(): string {
    return this.#seat;
  }

  abstract describe(): string;
}
```

**Po (`StandardTicket.ts`):**

```typescript
export class StandardTicket extends Ticket {
  constructor(seat: string) {
    super(seat);
  }

  override describe(): string {
    return 'NORMAL ' + this.seat();
  }
}
```

**Po (`StudentTicket.ts`):**

```typescript
export class StudentTicket extends Ticket {
  readonly #studentId: string | null;

  constructor(seat: string, studentId: string | null) {
    super(seat);
    this.#studentId = studentId;
  }

  override describe(): string {
    return 'STUDENT ' + this.seat() + ' (legitymacja ' + this.#studentId + ')';
  }
}
```

**Po (`VipTicket.ts`):**

```typescript
export class VipTicket extends Ticket {
  constructor(seat: string) {
    super(seat.toUpperCase());
  }

  override describe(): string {
    return 'VIP ' + this.seat();
  }
}
```

**Uruchom:** test zielony. `S02SolutionTest` sprawdza w źródle, że `#seat` jest zadeklarowane raz, w `Ticket`, jako `readonly`, a `#studentId` zostało w `StudentTicket`.
**Co powiedzieć:** pole w bazie jest prywatne i ustawiane przez `super(...)`, nie `protected`. Pola `#` wymuszają to same: podklasa w ogóle nie widzi `#seat` bazy, tylko akcesor. Reguła normalizacji VIP została w podklasie - baza dostaje już gotową wartość.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s02 2 3`

### Rozwiązanie i uzasadnienie

Jedno źródło stanu miejsca, bez surowego `protected`. Pola o innym znaczeniu (`#studentId`) nie są przenoszone tylko dlatego, że mają ten sam typ.

### Pułapki

- Przy ręcznym przenoszeniu kusi `protected seat` - "bo podklasy go czytają". Zostaw pole prywatne (`#`) i daj akcesor.
- Pola `static` o tej samej nazwie po Pull Up scalają dwa niezależne stany (np. liczniki numerów biletów).
- Refleksja, mappery i serializacja (JSON) zobaczą pole w innym miejscu albo pod inną nazwą (scena s16).
- Pole wciągnięte w górę, choć w bazie i podklasie zostawiono deklaracje `#`, to dwa sloty (scena s10).

### Pytanie do sali

Gdyby `VipTicket` normalizował miejsce w getterze, a nie w konstruktorze, czy Pull Up Field nadal byłby bezpieczny?

## Scena s03. Push Down Method/Field i asymetria przesunięć

**Temat ze slajdów:** 5.2. Przeniesienie w dół (Push Down Method / Field)
**Katalog:** `typescript/src/workshop/m5/s03_pushdown` · **Test:** `scripts/warsztat.sh --lang ts test m5/s03` (`typescript/test/workshop/m5/s03_pushdown/`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `Ticket` obiecuje `upgradeToVip()` wszystkim biletom, a bilet studencki odmawia wyjątkiem. Przestawiamy klientów na podtyp, przenosimy zachowanie za hak `surcharge()`, a na końcu spychamy pole i operację VIP do `StandardTicket`.

**Zasada:** Push Down zawęża zbyt szeroki kontrakt bazy do gałęzi, która naprawdę potrzebuje członka. Sygnały to `UnsupportedOperationError`, flagi bez znaczenia i wywołania po `instanceof`. Kolejność: klienci, potem zachowanie korzystające z pola, na końcu pole.

**Efekt:** Baza obiecuje tylko to, co prawdziwe dla wszystkich biletów, a `StudentTicket` nie musi niczego odmawiać. W bibliotece to zmiana łamiąca: już zbudowany kod JS wołający `upgradeToVip` na obiekcie typu bazowego dostanie `TypeError`, bo Pull Up i Push Down nie są symetryczne.

**Różnica względem Javy:** odpowiednikiem `getMethod(...).getDeclaringClass()` jest w teście pomocnik `declaringClassOf`, który idzie łańcuchem prototypów w górę - to samo wyszukiwanie, które wykonuje wywołanie metody w JS. Asymetria jest więc identyczna: metoda przeniesiona w górę jest dalej znajdowana, przeniesiona w dół - nie. Zamiast `NoSuchMethodError` starego `.class` stary klient JS dostanie `TypeError: ticket.upgradeToVip is not a function`, a klient TS przy przebudowie - błąd kompilacji.

### Co widzimy

`Ticket` obiecuje `upgradeToVip()` wszystkim biletom, ale bilet studencki odrzuca dopłatę wyjątkiem. Klient sprawdza `instanceof`, zanim wywoła metodę. Klasyczne sygnały zbyt szerokiego kontraktu.

```typescript
override upgradeToVip(): void {
  throw new UnsupportedOperationError('bilet ulgowy nie ma dopłaty VIP');
}
```

### Krok 1: Klienci na podtyp

**Zmiany:**

1. W metodzie `BoxOffice.sell(...)` rozdzielamy obsługę biletów: dla 'STUDENT' od razu zwracamy `new StudentTicket(basePrice).price()`.
2. Dla biletu normalnego deklarujemy zmienną typu `StandardTicket`, a nie `Ticket`, więc `upgradeToVip()` wołamy już na podtypie.
3. Znika sprawdzenie `ticket instanceof StandardTicket`, bo typ zmiennej mówi to samo. Import typu `Ticket` przestaje być potrzebny. Zmianę robimy ręcznie; klasy biletów zostają bez zmian.

**Przed (`BoxOffice.ts`):**

```typescript
sell(kind: string, basePrice: Money, vip: boolean): Money {
  const ticket: Ticket = kind === 'STUDENT'
    ? new StudentTicket(basePrice)
    : new StandardTicket(basePrice);
  if (vip && ticket instanceof StandardTicket) {
    ticket.upgradeToVip();
  }
  return ticket.price();
}
```

**Po (`BoxOffice.ts`):**

```typescript
sell(kind: string, basePrice: Money, vip: boolean): Money {
  if (kind === 'STUDENT') {
    return new StudentTicket(basePrice).price();
  }
  const ticket: StandardTicket = new StandardTicket(basePrice);
  if (vip) {
    ticket.upgradeToVip();
  }
  return ticket.price();
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s03` - 19 testów zielonych.
**Co powiedzieć:** zanim przesuniemy metodę w dół, nikt nie może jej wołać przez typ bazowy. Find All References ⇧⌥F12 na `Ticket.upgradeToVip` ma pokazać tylko wywołania na `StandardTicket` (i override w `StudentTicket`).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s03 0 1`

### Krok 2: Najpierw zachowanie - hak surcharge()

**Zmiany:**

1. W `Ticket.price()` wydzielamy dopłatę do metody `protected surcharge(): Money` (Extract to method in class 'Ticket', ⌃⇧R), a potem ręcznie upraszczamy jej ciało. W bazie zwraca ona `Money.ZERO`, czyli brak dopłaty.
2. `StandardTicket` nadpisuje `surcharge()`: po podniesieniu do VIP zwraca 10.00, w przeciwnym razie zero. Metodę z `protected override` piszemy ręcznie, bo Quick Fix (⌘.) jej nie wygeneruje.
3. Pole `#vipUpgraded` oraz metody `upgradeToVip()` i `isVipUpgraded()` są jeszcze w `Ticket`, ale `price()` już z nich nie korzysta.

**Przed (`Ticket.ts`):**

```typescript
price(): Money {
  const price = this.#basePrice.minus(this.#basePrice.percent(this.discountPercent()));
  return this.isVipUpgraded() ? price.plus(Money.of('10.00')) : price;
}
```

**Przed (`StandardTicket.ts`):**

```typescript
export class StandardTicket extends Ticket {
  constructor(basePrice: Money) {
    super(basePrice);
  }

  protected override discountPercent(): number {
    return 0;
  }
}
```

**Po (`Ticket.ts`):**

```typescript
price(): Money {
  return this.#basePrice.minus(this.#basePrice.percent(this.discountPercent())).plus(this.surcharge());
}

protected surcharge(): Money {
  return Money.ZERO;
}
```

**Po (`StandardTicket.ts`):**

```typescript
export class StandardTicket extends Ticket {
  constructor(basePrice: Money) {
    super(basePrice);
  }

  protected override discountPercent(): number {
    return 0;
  }

  protected override surcharge(): Money {
    return this.isVipUpgraded() ? Money.of('10.00') : Money.ZERO;
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** metoda `price()` w bazie nie korzysta już z pola `#vipUpgraded`. Najpierw przenosimy zachowanie, które korzysta z pola, a potem samo pole. W odwrotnej kolejności Push Down się nie skompiluje albo zostawi dwa niezależne pola: jedno w bazie i jedno w podklasie.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s03 1 2`

### Krok 3: Push Members Down

**Zmiany:**

1. Pole `#vipUpgraded` oraz metody `upgradeToVip()` i `isVipUpgraded()` wycinamy z `Ticket` i wklejamy do `StandardTicket`. VS Code nie ma Push Members Down, więc robimy to ręcznie.
2. W `StudentTicket` usuwamy nadpisane `upgradeToVip()`, które rzucało `UnsupportedOperationError`. Kompilator tego przypilnuje: `override` bez metody w bazie to błąd TS4113.
3. W `Ticket` zostają cena bazowa, `price()` oraz punkty rozszerzenia `surcharge()` i `discountPercent()`. `BoxOffice` się nie zmienia, bo przygotowaliśmy go w kroku 1.

**Przed (`Ticket.ts`):**

```typescript
export abstract class Ticket {
  readonly #basePrice: Money;
  #vipUpgraded = false;

  protected constructor(basePrice: Money) {
    this.#basePrice = basePrice;
  }

  upgradeToVip(): void {
    this.#vipUpgraded = true;
  }

  isVipUpgraded(): boolean {
    return this.#vipUpgraded;
  }

  price(): Money {
    return this.#basePrice.minus(this.#basePrice.percent(this.discountPercent())).plus(this.surcharge());
  }

  protected surcharge(): Money {
    return Money.ZERO;
  }

  protected abstract discountPercent(): number;
}
```

**Przed (`StandardTicket.ts`):**

```typescript
export class StandardTicket extends Ticket {
  constructor(basePrice: Money) {
    super(basePrice);
  }

  protected override discountPercent(): number {
    return 0;
  }

  protected override surcharge(): Money {
    return this.isVipUpgraded() ? Money.of('10.00') : Money.ZERO;
  }
}
```

**Przed (`StudentTicket.ts`):**

```typescript
export class StudentTicket extends Ticket {
  constructor(basePrice: Money) {
    super(basePrice);
  }

  override upgradeToVip(): void {
    throw new UnsupportedOperationError('bilet ulgowy nie ma dopłaty VIP');
  }

  protected override discountPercent(): number {
    return 25;
  }
}
```

**Po (`Ticket.ts`):**

```typescript
export abstract class Ticket {
  readonly #basePrice: Money;

  protected constructor(basePrice: Money) {
    this.#basePrice = basePrice;
  }

  price(): Money {
    return this.#basePrice.minus(this.#basePrice.percent(this.discountPercent())).plus(this.surcharge());
  }

  protected surcharge(): Money {
    return Money.ZERO;
  }

  protected abstract discountPercent(): number;
}
```

**Po (`StandardTicket.ts`):**

```typescript
export class StandardTicket extends Ticket {
  #vipUpgraded = false;

  constructor(basePrice: Money) {
    super(basePrice);
  }

  upgradeToVip(): void {
    this.#vipUpgraded = true;
  }

  isVipUpgraded(): boolean {
    return this.#vipUpgraded;
  }

  protected override discountPercent(): number {
    return 0;
  }

  protected override surcharge(): Money {
    return this.isVipUpgraded() ? Money.of('10.00') : Money.ZERO;
  }
}
```

**Po (`StudentTicket.ts`):**

```typescript
export class StudentTicket extends Ticket {
  constructor(basePrice: Money) {
    super(basePrice);
  }

  protected override discountPercent(): number {
    return 25;
  }
}
```

**Uruchom:** test zielony. `S03SolutionTest` pokazuje, że `declaringClassOf(Ticket, 'upgradeToVip')` zwraca `undefined` (odpowiednik `NoSuchMethodException`), a pola `#vipUpgraded` nie ma już w źródle `Ticket`.
**Co powiedzieć:** baza obiecuje tylko to, co prawdziwe dla wszystkich biletów. W bibliotece to zmiana łamiąca: już zbudowany JavaScript klienta, który woła `ticket.upgradeToVip()` na bilecie studenckim albo na obiekcie typu bazowego, dostanie `TypeError ... is not a function`.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s03 2 3`

### Rozwiązanie i uzasadnienie

Stan i operacja VIP żyją w `StandardTicket`. `StudentTicket` nie musi niczego odmawiać. Kontrakt bazy jest węższy, ale uczciwy.

### Pułapki

- **Asymetria:** Pull Up jest zgodny dla wywołań (JS szuka metody w łańcuchu prototypów w górę, test `beforePushDownSubclassFindsMethodInSuperclass`), Push Down nie jest (nikt nie szuka w podklasach).
- Kilka podklas potrzebuje metody - przesuwamy do najbliższego wspólnego przodka, nie kopiujemy do liści.
- Zostawienie pola w bazie i skopiowanie go do podklasy daje dwa niezależne sloty (przy polach `#` - dosłownie dwa, scena s10).

### Pytanie do sali

Jak przeprowadzić ten Push Down w opublikowanej bibliotece (pakiecie npm), której klientów nie możecie przebudować?

## Scena s04. Extract Superclass - seans i wynajem sali

**Temat ze slajdów:** 5.3. Wyodrębnienie klasy bazowej (Extract Superclass)
**Katalog:** `typescript/src/workshop/m5/s04_extractsuperclass` · **Test:** `scripts/warsztat.sh --lang ts test m5/s04` (`typescript/test/workshop/m5/s04_extractsuperclass/`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** Seans i wynajem sali nie mają wspólnego typu, więc `HallPlanner` ma trzy kopie warunku kolizji. Wydzielamy abstrakcyjną nadklasę `HallBooking`, dołączamy do niej klasy pojedynczo i przenosimy tam jeden algorytm `overlaps`.

**Zasada:** Extract Superclass ma sens, gdy klasy są wariantami jednego pojęcia ze wspólnym kontraktem - samo podobieństwo linii kodu to za mało. Nazwa nadklasy opisuje pojęcie domenowe, a nie `Base` czy `Common`. Publiczne sygnatury konstruktorów i fabryki zachowujemy świadomie.

**Efekt:** `HallPlanner` ma jedną pętlę, a klienci nie zauważyli zmiany, bo `conflicts(...)`, konstruktory i `rental(...)` zostały. Nowy poziom zmienia jednak prototyp klasy (`Object.getPrototypeOf(PrivateEvent)`) i klasę deklarującą akcesorów, co może mieć znaczenie dla refleksji i mapperów.

**Różnica względem Javy:** w TypeScripcie konstruktory **są** dziedziczone: podklasa bez własnego konstruktora dostałaby konstruktor bazy, a przy `protected constructor` w bazie - także jego widoczność. Dlatego `PrivateEvent` zachowuje świadomie własny publiczny konstruktor `(client, hall, start, minutes)` - sens ten sam co w Javie, powód inny. `getSuperclass()` to w teście `Object.getPrototypeOf(Klasa)` (klasa bez `extends` daje `undefined` zamiast `Object.class`), a `abstract` klasy test czyta ze źródła.

### Co widzimy

`Screening` (seans) i `PrivateEvent` (wynajem sali na firmową imprezę) mają te same pojęcia: sala, początek, czas trwania, koniec. Nie mają wspólnego typu, więc `HallPlanner` szuka kolizji w trzech pętlach z trzema kopiami warunku.

```typescript
if (a.hall() === b.hall()
    && a.start().isBefore(b.end()) && b.start().isBefore(a.end())) {
```

Oba typy są wariantami jednego pojęcia - rezerwacji sali. To jest właściwy sygnał do Extract Superclass, a nie samo podobieństwo linii kodu.

### Krok 1: Extract Superclass z Screening

**Zmiany:**

1. Z klasy `Screening` wydzielamy abstrakcyjną nadklasę `HallBooking` w nowym pliku `HallBooking.ts`. Przechodzą do niej pola `#hall`, `#start`, `#minutes` i metody `hall()`, `start()`, `end()`. VS Code nie ma Extract Superclass, więc robimy to ręcznie.
2. `HallBooking` dostaje konstruktor `protected`, a jej pola zostają prywatne (`#`).
3. `Screening` dziedziczy po `HallBooking`, a jej konstruktor zaczyna się od `super(hall, start, minutes)`. Jego publiczna sygnatura się nie zmienia, więc kod tworzący seanse zostaje bez zmian.
4. `PrivateEvent` i `HallPlanner` na razie zostają nietknięte.

**Przed (`Screening.ts`):**

```typescript
export class Screening {
  readonly #title: string;
  readonly #hall: string;
  readonly #start: LocalDateTime;
  readonly #minutes: number;

  constructor(title: string, hall: string, start: LocalDateTime, minutes: number) {
    this.#title = title;
    this.#hall = hall;
    this.#start = start;
    this.#minutes = minutes;
  }

  title(): string {
    return this.#title;
  }

  hall(): string {
    return this.#hall;
  }

  start(): LocalDateTime {
    return this.#start;
  }

  end(): LocalDateTime {
    return this.#start.plusMinutes(this.#minutes);
  }
}
```

**Po (`HallBooking.ts`, nowy plik):**

```typescript
export abstract class HallBooking {
  readonly #hall: string;
  readonly #start: LocalDateTime;
  readonly #minutes: number;

  protected constructor(hall: string, start: LocalDateTime, minutes: number) {
    this.#hall = hall;
    this.#start = start;
    this.#minutes = minutes;
  }

  hall(): string {
    return this.#hall;
  }

  start(): LocalDateTime {
    return this.#start;
  }

  end(): LocalDateTime {
    return this.#start.plusMinutes(this.#minutes);
  }
}
```

**Po (`Screening.ts`):**

```typescript
export class Screening extends HallBooking {
  readonly #title: string;

  constructor(title: string, hall: string, start: LocalDateTime, minutes: number) {
    super(hall, start, minutes);
    this.#title = title;
  }

  title(): string {
    return this.#title;
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s04` - 19 testów zielonych.
**Co powiedzieć:** nazwa opisuje pojęcie domenowe. `BaseScreening` albo `AbstractCommon` zdradzałyby, że wydzielamy tylko z powodu duplikacji. Publiczny konstruktor `Screening` się nie zmienił.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s04 0 1`

### Krok 2: PrivateEvent dołącza do hierarchii

**Zmiany:**

1. Klasa `PrivateEvent` dostaje `extends HallBooking`, a jej konstruktor woła `super(hall, start, minutes)` zamiast przypisywać trzy pola.
2. Usuwamy zduplikowane pola `#hall`, `#start`, `#minutes` i metody `hall()`, `start()`, `end()`. Trzeba o nich pamiętać samemu: kompilator nic nie zgłosi, bo metody podklasy po prostu przesłoniłyby metody bazy.
3. Publiczny konstruktor i fabryka `rental(...)` zostają z tymi samymi sygnaturami. `HallPlanner` kompiluje się bez zmian, bo akcesory są teraz odziedziczone.

**Przed (`PrivateEvent.ts`):**

```typescript
export class PrivateEvent {
  readonly #client: string;
  readonly #hall: string;
  readonly #start: LocalDateTime;
  readonly #minutes: number;

  constructor(client: string, hall: string, start: LocalDateTime, minutes: number) {
    this.#client = client;
    this.#hall = hall;
    this.#start = start;
    this.#minutes = minutes;
  }

  /** Fabryka: standardowy wynajem trwa 2 godziny. */
  static rental(client: string, hall: string, start: LocalDateTime): PrivateEvent {
    return new PrivateEvent(client, hall, start, 120);
  }

  client(): string {
    return this.#client;
  }

  hall(): string {
    return this.#hall;
  }

  start(): LocalDateTime {
    return this.#start;
  }

  end(): LocalDateTime {
    return this.#start.plusMinutes(this.#minutes);
  }
}
```

**Po (`PrivateEvent.ts`):**

```typescript
export class PrivateEvent extends HallBooking {
  readonly #client: string;

  constructor(client: string, hall: string, start: LocalDateTime, minutes: number) {
    super(hall, start, minutes);
    this.#client = client;
  }

  /** Fabryka: standardowy wynajem trwa 2 godziny. */
  static rental(client: string, hall: string, start: LocalDateTime): PrivateEvent {
    return new PrivateEvent(client, hall, start, 120);
  }

  client(): string {
    return this.#client;
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** dołączamy klasy pojedynczo, z testem po każdej. Bez własnego konstruktora podklasa odziedziczyłaby chroniony konstruktor bazy `(hall, start, minutes)`, więc publiczną sygnaturę i fabrykę `rental(...)` zachowujemy świadomie.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s04 1 2`

### Krok 3: Wspólny algorytm w nadklasie

**Zmiany:**

1. Warunek kolizji z `HallPlanner` wydzielamy do metody (Extract to method, ⌃⇧R) i ręcznie przenosimy do `HallBooking` jako `overlaps(other: HallBooking)`.
2. `HallBooking` dostaje abstrakcyjną metodę `name()`. `Screening` zwraca w niej tytuł, a `PrivateEvent` tekst 'Wynajem: ' i nazwę klienta. W podklasach metoda ma słowo `override`.
3. W `HallPlanner.conflicts(...)` łączymy seanse i wynajmy w jedną tablicę `HallBooking[]`. Trzy pętle z trzema kopiami warunku zastępuje jedna pętla, która woła `a.overlaps(b)`.
4. Sygnatura `conflicts(...)` się nie zmienia, więc klienci planera nie wymagają poprawek.

**Przed (`HallPlanner.ts`):**

```typescript
conflicts(screenings: readonly Screening[], events: readonly PrivateEvent[]): string[] {
  const result: string[] = [];
  for (let i = 0; i < screenings.length; i++) {
    for (let j = i + 1; j < screenings.length; j++) {
      const a = screenings[i]!;
      const b = screenings[j]!;
      if (a.hall() === b.hall()
          && a.start().isBefore(b.end()) && b.start().isBefore(a.end())) {
        result.push(a.title() + ' x ' + b.title());
      }
    }
  }
  for (const a of screenings) {
    for (const b of events) {
      if (a.hall() === b.hall()
          && a.start().isBefore(b.end()) && b.start().isBefore(a.end())) {
        result.push(a.title() + ' x Wynajem: ' + b.client());
      }
    }
  }
  for (let i = 0; i < events.length; i++) {
    for (let j = i + 1; j < events.length; j++) {
      const a = events[i]!;
      const b = events[j]!;
      if (a.hall() === b.hall()
          && a.start().isBefore(b.end()) && b.start().isBefore(a.end())) {
        result.push('Wynajem: ' + a.client() + ' x Wynajem: ' + b.client());
      }
    }
  }
  result.sort();
  return result;
}
```

**Po (`HallPlanner.ts`):**

```typescript
conflicts(screenings: readonly Screening[], events: readonly PrivateEvent[]): string[] {
  const bookings: HallBooking[] = [...screenings, ...events];
  const result: string[] = [];
  for (let i = 0; i < bookings.length; i++) {
    for (let j = i + 1; j < bookings.length; j++) {
      const a = bookings[i]!;
      const b = bookings[j]!;
      if (a.overlaps(b)) {
        result.push(a.name() + ' x ' + b.name());
      }
    }
  }
  result.sort();
  return result;
}
```

**Po (`HallBooking.ts` - nowe metody):**

```typescript
abstract name(): string;

overlaps(other: HallBooking): boolean {
  return this.#hall === other.#hall && this.#start.isBefore(other.end()) && other.#start.isBefore(this.end());
}
```

**Po (`Screening.ts` - nowa metoda):**

```typescript
override name(): string {
  return this.#title;
}
```

**Po (`PrivateEvent.ts` - nowa metoda):**

```typescript
override name(): string {
  return 'Wynajem: ' + this.#client;
}
```

**Uruchom:** test zielony, w tym przypadek graniczny "koniec 20:00 i start 20:00 to nie konflikt".
**Co powiedzieć:** dopiero wspólny typ pozwolił usunąć trzy kopie algorytmu. `overlaps` czyta `other.#hall` - pola `#` są dostępne na innych instancjach tej samej klasy, jak `other.hall` w Javie. Publiczna sygnatura `conflicts(screenings, events)` została - klienci niczego nie zauważyli.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s04 2 3`

### Rozwiązanie i uzasadnienie

`HallBooking` jest abstrakcyjna, ma prywatny stan i wspólne `overlaps` (w Javie `final`). Podklasy dostarczają tylko nazwę. `S04SolutionTest` sprawdza nowy nadtyp (`superclassOf`), klasę deklarującą `hall` i symetrię `overlaps` między seansem a wynajmem.

### Pułapki

- Nowy poziom zmienia prototyp klasy, klasę deklarującą akcesorów i założenia mapperów (ORM, JSON). Encja z nową nadklasą to migracja modelu, nie refaktoryzacja.
- Przy ręcznym przenoszeniu łatwo zrobić pola `protected` "dla wygody" - to zaproszenie do omijania walidacji.
- Przeniesienie całego `Screening` naraz zamiast dołączania klas pojedynczo utrudnia znalezienie błędu.

### Pytanie do sali

Czy `HallBooking` powinna być klasą abstrakcyjną, czy interfejsem i osobną funkcją `overlaps(a, b)`? Co przemawia za każdą opcją?

## Scena s05. Extract Subclass - premiera z gościem

**Temat ze slajdów:** 5.4. Wyodrębnienie podklasy (Extract Subclass)
**Katalog:** `typescript/src/workshop/m5/s05_extractsubclass` · **Test:** `scripts/warsztat.sh --lang ts test m5/s05` (`typescript/test/workshop/m5/s05_extractsubclass/`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** `Screening` ma flagę `#premiere` i pole `#guest`, które dla zwykłego seansu jest zawsze `null`, a cena i opis powtarzają `if (premiere)`. Najpierw wprowadzamy fabryki, potem podklasę `PremiereScreening`, przenosimy do niej zachowanie i stan, a na końcu usuwamy flagę.

**Zasada:** Extract Subclass tworzy podklasę dla stabilnego podzbioru instancji, który ma dodatkowy stan lub zachowanie. Wariant musi być stały przez całe życie obiektu - rola zmienna w czasie to State lub Strategy, a wiele niezależnych osi to kompozycja.

**Efekt:** Nie ma już `if (premiere)` ani pola `null`, a `Programme` nie zmienił się od kroku 1, bo tworzy obiekty przez fabryki. Ruch celowo zmienia klasę obiektów premierowych w czasie działania, co widzą `obj.constructor`, `instanceof`, `equals`, mappery ORM i JSON z polem typu.

**Różnica względem Javy:** od kroku 2 `PremiereScreening` leży w tym samym pliku co `Screening` (`stepN/Screening.ts`), a nie w osobnym `PremiereScreening.ts`. Fabryka `Screening.premiere(...)` tworzy podklasę, a podklasa potrzebuje bazy już przy ładowaniu modułu (`extends`) - dwa pliki dałyby cykl importów ES i `ReferenceError` przy imporcie `Screening` jako pierwszego. TypeScript nie ma `sealed ... permits`: hierarchia jest "zamknięta w module", a test zamiast `getPermittedSubclasses()` sprawdza, że jedyną eksportowaną podklasą `Screening` jest `PremiereScreening`. Konstruktor pakietowy `PremiereScreening` jest publiczny (TS nie ma widoczności pakietowej), `getClass()` to `obj.constructor`, a stała `PREMIERE_SURCHARGE` to `static readonly #PREMIERE_SURCHARGE`.

### Co widzimy

`Screening` ma flagę `#premiere` i pole `#guest`, które ma sens tylko dla premier (dla zwykłego seansu jest `null`). Cena i opis powtarzają `if (premiere)`. Premiera to stały wariant w całym życiu obiektu - kandydat na podklasę, nie na State.

```typescript
constructor(title: string, format: string, premiere: boolean, guest: string | null)
...
return this.#premiere ? base.plus(Money.of('15.00')) : base;
```

Reguła sceny: premiera kosztuje 15.00 więcej niż zwykły seans w tym samym formacie.

### Krok 1: Replace Constructor with Factory Method

**Zmiany:**

1. W klasie `Screening` dodajemy ręcznie statyczną fabrykę `regular(title, format)`, która sama przekazuje do konstruktora `false` i `null`. VS Code nie ma Replace Constructor with Factory Method.
2. Dopisujemy drugą fabrykę, `premiere(title, format, guest)`, która przekazuje `true` i gościa.
3. Konstruktor staje się `private`, więc seans da się utworzyć tylko przez jedną z nazwanych fabryk. Kompilator wskaże wywołanie `new Screening(...)`, które przestało być dozwolone.
4. W `Programme.line(...)` klient wybiera fabrykę zależnie od tego, czy `guest` jest równe `null`. Nie przekazuje już flagi.

**Przed (`Screening.ts` - konstruktor):**

```typescript
constructor(title: string, format: string, premiere: boolean, guest: string | null) {
  this.#title = title;
  this.#format = format;
  this.#premiere = premiere;
  this.#guest = guest;
}
```

**Przed (`Programme.ts`):**

```typescript
line(title: string, format: string, guest: string | null): string {
  const screening = new Screening(title, format, guest !== null, guest);
  return screening.describe() + ' | ' + screening.price();
}
```

**Po (`Screening.ts` - konstruktor i fabryki):**

```typescript
private constructor(title: string, format: string, premiere: boolean, guest: string | null) {
  this.#title = title;
  this.#format = format;
  this.#premiere = premiere;
  this.#guest = guest;
}

static regular(title: string, format: string): Screening {
  return new Screening(title, format, false, null);
}

static premiere(title: string, format: string, guest: string): Screening {
  return new Screening(title, format, true, guest);
}
```

**Po (`Programme.ts`):**

```typescript
line(title: string, format: string, guest: string | null): string {
  const screening: Screening = guest === null
    ? Screening.regular(title, format)
    : Screening.premiere(title, format, guest);
  return screening.describe() + ' | ' + screening.price();
}
```

(metody `price()` i `describe()` w `Screening` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s05` - 18 testów zielonych.
**Co powiedzieć:** najpierw punkty tworzenia. Fabryka to jedyne miejsce, które za chwilę wybierze klasę obiektu, a klient już nie przekazuje flagi i `null`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s05 0 1`

### Krok 2: Extract Subclass

**Zmiany:**

1. Pod klasą `Screening`, w tym samym pliku, dopisujemy ręcznie nową klasę `PremiereScreening extends Screening`. Jej konstruktor tylko woła `super(title, format, true, guest)`.
2. Konstruktor `Screening` zmienia dostęp z `private` na `protected`, bo inaczej podklasa nie mogłaby go wywołać.
3. Fabryka `premiere(...)` zwraca teraz `new PremiereScreening(...)`. `Programme` nie wymaga zmian.

**Przed (`Screening.ts`):**

```typescript
export class Screening {
  readonly #title: string;
  readonly #format: string;
  readonly #premiere: boolean;
  readonly #guest: string | null;

  private constructor(title: string, format: string, premiere: boolean, guest: string | null) {
    this.#title = title;
    this.#format = format;
    this.#premiere = premiere;
    this.#guest = guest;
  }

  static regular(title: string, format: string): Screening {
    return new Screening(title, format, false, null);
  }

  static premiere(title: string, format: string, guest: string): Screening {
    return new Screening(title, format, true, guest);
  }
}
```

**Po (`Screening.ts`):**

```typescript
export class Screening {
  readonly #title: string;
  readonly #format: string;
  readonly #premiere: boolean;
  readonly #guest: string | null;

  protected constructor(title: string, format: string, premiere: boolean, guest: string | null) {
    this.#title = title;
    this.#format = format;
    this.#premiere = premiere;
    this.#guest = guest;
  }

  static regular(title: string, format: string): Screening {
    return new Screening(title, format, false, null);
  }

  static premiere(title: string, format: string, guest: string): Screening {
    return new PremiereScreening(title, format, guest);
  }
}
```

**Po (`Screening.ts` - nowa klasa `PremiereScreening`):**

```typescript
export class PremiereScreening extends Screening {
  constructor(title: string, format: string, guest: string) {
    super(title, format, true, guest);
  }
}
```

(metody `price()` i `describe()` pominięto, bo się nie zmieniły)

**Uruchom:** test zielony.
**Co powiedzieć:** podklasa jest pusta, a logika się nie zmieniła. Zmieniła się tylko klasa obiektów premierowych. W Javie `sealed` mówi wprost, że innych wariantów nie ma. W TypeScripcie tę rolę pełni moduł, czyli obie klasy w jednym pliku. To konwencja, a nie gwarancja: `protected constructor` nie zabroni nikomu napisać własnej podklasy.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s05 1 2`

### Krok 3: Push Down - opis i pole guest

**Zmiany:**

1. `PremiereScreening` nadpisuje `describe()`: bierze opis z `super.describe()` i dopisuje do niego informację o premierze i gościu.
2. W `Screening.describe()` znika gałąź `if (this.#premiere)`, więc baza opisuje tylko zwykły seans.
3. Pole `#guest` przenosimy ręcznie ze `Screening` do `PremiereScreening`, a z konstruktora bazy usuwamy parametr `guest` (wywołania do poprawy wskaże kompilator). W podklasie pole ma typ `string`, bo premiera zawsze ma gościa, a fabryka `regular(...)` nie przekazuje już `null`.

**Przed (`Screening.ts`):**

```typescript
export class Screening {
  readonly #title: string;
  readonly #format: string;
  readonly #premiere: boolean;
  readonly #guest: string | null;

  protected constructor(title: string, format: string, premiere: boolean, guest: string | null) {
    this.#title = title;
    this.#format = format;
    this.#premiere = premiere;
    this.#guest = guest;
  }

  static regular(title: string, format: string): Screening {
    return new Screening(title, format, false, null);
  }

  static premiere(title: string, format: string, guest: string): Screening {
    return new PremiereScreening(title, format, guest);
  }

  describe(): string {
    let text = this.#title + ' (' + this.#format + ')';
    if (this.#premiere) {
      text += ' - premiera, gość: ' + this.#guest;
    }
    return text;
  }
}
```

**Przed (`Screening.ts` - klasa `PremiereScreening`):**

```typescript
export class PremiereScreening extends Screening {
  constructor(title: string, format: string, guest: string) {
    super(title, format, true, guest);
  }
}
```

**Po (`Screening.ts`):**

```typescript
export class Screening {
  readonly #title: string;
  readonly #format: string;
  readonly #premiere: boolean;

  protected constructor(title: string, format: string, premiere: boolean) {
    this.#title = title;
    this.#format = format;
    this.#premiere = premiere;
  }

  static regular(title: string, format: string): Screening {
    return new Screening(title, format, false);
  }

  static premiere(title: string, format: string, guest: string): Screening {
    return new PremiereScreening(title, format, guest);
  }

  describe(): string {
    return this.#title + ' (' + this.#format + ')';
  }
}
```

**Po (`Screening.ts` - klasa `PremiereScreening`):**

```typescript
export class PremiereScreening extends Screening {
  readonly #guest: string;

  constructor(title: string, format: string, guest: string) {
    super(title, format, true);
    this.#guest = guest;
  }

  override describe(): string {
    return super.describe() + ' - premiera, gość: ' + this.#guest;
  }
}
```

(metoda `price()` w `Screening` pominięta, bo się nie zmieniła)

**Uruchom:** test zielony.
**Co powiedzieć:** najpierw przenosimy zachowanie, potem stan - tak samo jak w Push Down ze sceny s03. Zwykły seans nie ma już pola, które zawsze było `null`, a typ `string` zamiast `string | null` mówi to kompilatorowi.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s05 2 3`

### Krok 4: Usunięcie flagi premiere

**Zmiany:**

1. `PremiereScreening` nadpisuje `price()`: bierze cenę z `super.price()` i dodaje stałą `#PREMIERE_SURCHARGE` równą 15.00.
2. Z `Screening.price()` znika dopłata i zmienna `base`; każdy `case` od razu zwraca cenę dla formatu.
3. Nikt nie czyta już pola `#premiere` (sprawdź przez Find All References, ⇧⌥F12), więc usuwamy je ręcznie razem z parametrem konstruktora bazy.

**Przed (`Screening.ts`):**

```typescript
export class Screening {
  readonly #title: string;
  readonly #format: string;
  readonly #premiere: boolean;

  protected constructor(title: string, format: string, premiere: boolean) {
    this.#title = title;
    this.#format = format;
    this.#premiere = premiere;
  }

  static regular(title: string, format: string): Screening {
    return new Screening(title, format, false);
  }

  static premiere(title: string, format: string, guest: string): Screening {
    return new PremiereScreening(title, format, guest);
  }

  price(): Money {
    let base: Money;
    switch (this.#format) {
      case 'IMAX': base = Money.of('40.00'); break;
      case '3D': base = Money.of('32.00'); break;
      default: base = Money.of('25.00');
    }
    return this.#premiere ? base.plus(Money.of('15.00')) : base;
  }
}
```

**Przed (`Screening.ts` - klasa `PremiereScreening`):**

```typescript
export class PremiereScreening extends Screening {
  readonly #guest: string;

  constructor(title: string, format: string, guest: string) {
    super(title, format, true);
    this.#guest = guest;
  }

  override describe(): string {
    return super.describe() + ' - premiera, gość: ' + this.#guest;
  }
}
```

**Po (`Screening.ts`):**

```typescript
export class Screening {
  readonly #title: string;
  readonly #format: string;

  protected constructor(title: string, format: string) {
    this.#title = title;
    this.#format = format;
  }

  static regular(title: string, format: string): Screening {
    return new Screening(title, format);
  }

  static premiere(title: string, format: string, guest: string): Screening {
    return new PremiereScreening(title, format, guest);
  }

  price(): Money {
    switch (this.#format) {
      case 'IMAX': return Money.of('40.00');
      case '3D': return Money.of('32.00');
      default: return Money.of('25.00');
    }
  }
}
```

**Po (`Screening.ts` - klasa `PremiereScreening`):**

```typescript
export class PremiereScreening extends Screening {
  static readonly #PREMIERE_SURCHARGE = Money.of('15.00');

  readonly #guest: string;

  constructor(title: string, format: string, guest: string) {
    super(title, format);
    this.#guest = guest;
  }

  override price(): Money {
    return super.price().plus(PremiereScreening.#PREMIERE_SURCHARGE);
  }

  override describe(): string {
    return super.describe() + ' - premiera, gość: ' + this.#guest;
  }
}
```

(metoda `describe()` w `Screening` pominięta, bo się nie zmieniła)

**Uruchom:** test zielony. `S05SolutionTest` sprawdza klasę obiektu zwracanego przez fabryki (`constructor`), brak pól `#guest`/`#premiere` w źródle bazy i to, że jedyną eksportowaną podklasą `Screening` jest `PremiereScreening`.
**Co powiedzieć:** w kodzie nie ma już żadnego `if (premiere)`. Klient `Programme` nie zmienił się od kroku 1 - dzięki fabrykom cała ekstrakcja była dla niego niewidoczna.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s05 3 4`

### Rozwiązanie i uzasadnienie

`Screening` zna tylko zwykły seans, `PremiereScreening` dodaje gościa i dopłatę. W Javie hierarchia jest `sealed`, więc wyczerpujący `switch` po seansach jest możliwy; w TS wyczerpujący `switch` wymaga unii dyskryminowanej (scena s13), a hierarchia klas zamknięta w module pozostaje konwencją.

### Pułapki

- Extract Subclass **celowo zmienia klasę obiektu**: `obj.constructor`, `instanceof`, `equals` porównujące `constructor`, dyskryminator ORM, JSON z polem typu.
- Rola zmienna w czasie życia (seans, który "staje się" premierą po ogłoszeniu gościa) to State albo Strategy, nie podklasa.
- Kilka niezależnych osi (premiera, maraton, seans dla szkół) daje eksplozję podklas - wtedy kompozycja.
- Podklasa w osobnym pliku, której baza w fabryce tworzy podklasę, daje cykl importów ES - objaw to `ReferenceError: Cannot access 'Screening' before initialization`, zależny od kolejności importów.

### Pytanie do sali

Kino zaczyna ogłaszać gości tydzień po dodaniu seansu do repertuaru. Czy podklasa nadal jest dobrym modelem?

## Scena s06. Extract Interface - rola koszyka i metoda domyślna

**Temat ze slajdów:** 5.5. Wyodrębnienie interfejsu (Extract Interface)
**Katalog:** `typescript/src/workshop/m5/s06_extractinterface` · **Test:** `scripts/warsztat.sh --lang ts test m5/s06` (`typescript/test/workshop/m5/s06_extractinterface/`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `Cart` ma dwie listy, dwie metody `addTicket`/`addSnack` i dwie kopie liczenia VAT dla biletów i przekąsek. Wydzielamy interfejs roli `Priceable` tylko z tym, czego używa koszyk, przestawiamy na niego klienta i dodajemy wspólne liczenie VAT obok interfejsu - funkcję `vatAmount(item)`.

**Zasada:** Extract Interface wydziela rolę określonej grupy klientów, a nie kopię całego publicznego API klasy. `implements` wymusza sygnatury, nie zachowanie. Wspólne zachowanie dodane do roli (w Javie metoda `default`) musi być poprawne dla każdej implementacji i korzystać wyłącznie z operacji kontraktu.

**Efekt:** Nowy rodzaj pozycji to nowa implementacja bez zmian w koszyku, a VAT liczy się w jednym miejscu. Zmiana `addTicket`/`addSnack` na `add` jest w TS niezgodna już na poziomie źródła - w bibliotece zostawilibyśmy stare metody jako delegujące.

**Różnica względem Javy:** (1) TypeScript nie ma przeciążeń wybieranych po typie parametru (w czasie działania jest jedna metoda o danej nazwie), więc dwa przeciążenia `add(Ticket)`/`add(Snack)` z Javy to w porcie dwie nazwy `addTicket`/`addSnack`. Krok 2 zmienia przez to także wywołujących - w Javie ta zmiana była zgodna źródłowo, a niezgodna binarnie. (2) Interfejs TS nie ma metod `default`, więc `default Money vatAmount()` to funkcja `vatAmount(item: Priceable)` eksportowana obok interfejsu z `step3/Priceable.ts`. Intencja zostaje: kontrakt roli (`price`, `vatPercent`) się nie zmienia, implementacje nic nie robią, a nowa implementacja dostaje VAT za darmo.

### Co widzimy

`Cart` przyjmuje bilety i przekąski z baru, ma dla nich dwie listy, dwie metody dodawania i dwie kopie liczenia VAT (bilety 8%, bar 23%). Koszyk używa z obu klas tylko `price()` i `vatPercent()`.

```typescript
addTicket(ticket: Ticket): void {
  this.#tickets.push(ticket);
}

addSnack(snack: Snack): void {
  this.#snacks.push(snack);
}
```

### Krok 1: Extract Interface z perspektywy klienta

**Zmiany:**

1. W nowym pliku `Priceable.ts` tworzymy interfejs `Priceable` z dwiema metodami: `price()` i `vatPercent()`. To jedyne operacje, których używa koszyk. VS Code nie ma Extract Interface, więc robimy to ręcznie.
2. `Ticket` i `Snack` dostają `implements Priceable`. Ich metody już pasują do interfejsu, więc poza nagłówkiem klas nic się nie zmienia, a kompilator od razu sprawdza, że obie klasy spełniają rolę.
3. `Cart` przestawimy na interfejs osobno, w następnym kroku.

**Przed (`Ticket.ts`):**

```typescript
export class Ticket {
  price(): Money {
    return this.#price;
  }

  /** Bilety: VAT 8%. */
  vatPercent(): number {
    return 8;
  }
}
```

**Przed (`Snack.ts`):**

```typescript
export class Snack {
  price(): Money {
    return this.#price;
  }

  /** Bar (popcorn, napoje): VAT 23%. */
  vatPercent(): number {
    return 23;
  }
}
```

**Po (`Priceable.ts`, nowy plik):**

```typescript
export interface Priceable {
  price(): Money;

  vatPercent(): number;
}
```

**Po (`Ticket.ts`):**

```typescript
export class Ticket implements Priceable {
  price(): Money {
    return this.#price;
  }

  /** Bilety: VAT 8%. */
  vatPercent(): number {
    return 8;
  }
}
```

**Po (`Snack.ts`):**

```typescript
export class Snack implements Priceable {
  price(): Money {
    return this.#price;
  }

  /** Bar (popcorn, napoje): VAT 23%. */
  vatPercent(): number {
    return 23;
  }
}
```

(pola, konstruktory i pozostałe akcesory obu klas pominięto, bo się nie zmieniły)

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s06` - 19 testów zielonych.
**Co powiedzieć:** interfejs to rola jednej grupy klientów, a nie kopia publicznego API. `title()`, `seat()` i `name()` koszyka nie obchodzą. W TS `implements` nie jest nawet potrzebne, żeby obiekt pasował do roli (typowanie strukturalne) - dopisujemy je, bo zamienia "przypadkowo pasuje" w "deklaruje, że spełnia", a kompilator sprawdza to w miejscu deklaracji.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s06 0 1`

### Krok 2: Klient na rolę

**Zmiany:**

1. W klasie `Cart` dwie listy `#tickets` i `#snacks` zastępuje jedna lista `#items` typu `Priceable[]`.
2. Dwie metody `addTicket(...)` i `addSnack(...)` zastępuje jedna `add(item: Priceable)`. Wywołania u klientów poprawiamy ręcznie; ich listę daje Find All References (⇧⌥F12) albo `npm run typecheck`.
3. W `summary()` zostaje jedna pętla i jedna kopia liczenia VAT.

**Przed (`Cart.ts`):**

```typescript
export class Cart {
  readonly #tickets: Ticket[] = [];
  readonly #snacks: Snack[] = [];

  addTicket(ticket: Ticket): void {
    this.#tickets.push(ticket);
  }

  addSnack(snack: Snack): void {
    this.#snacks.push(snack);
  }

  summary(): string {
    let total = Money.ZERO;
    let vat = Money.ZERO;
    for (const ticket of this.#tickets) {
      total = total.plus(ticket.price());
      const rate = new Decimal(ticket.vatPercent());
      vat = vat.plus(new Money(ticket.price().amount.times(rate)
        .dividedBy(rate.plus(100)).toDecimalPlaces(2, Decimal.ROUND_HALF_UP)));
    }
    for (const snack of this.#snacks) {
      total = total.plus(snack.price());
      const rate = new Decimal(snack.vatPercent());
      vat = vat.plus(new Money(snack.price().amount.times(rate)
        .dividedBy(rate.plus(100)).toDecimalPlaces(2, Decimal.ROUND_HALF_UP)));
    }
    return 'Razem: ' + total + ', VAT: ' + vat;
  }
}
```

**Po (`Cart.ts`):**

```typescript
export class Cart {
  readonly #items: Priceable[] = [];

  add(item: Priceable): void {
    this.#items.push(item);
  }

  summary(): string {
    let total = Money.ZERO;
    let vat = Money.ZERO;
    for (const item of this.#items) {
      total = total.plus(item.price());
      const rate = new Decimal(item.vatPercent());
      vat = vat.plus(new Money(item.price().amount.times(rate)
        .dividedBy(rate.plus(100)).toDecimalPlaces(2, Decimal.ROUND_HALF_UP)));
    }
    return 'Razem: ' + total + ', VAT: ' + vat;
  }
}
```

**Uruchom:** test zielony. Wariant `start` w `S06EquivalenceTest` woła koszyk przez pomocnika `addTo`, który używa `addTicket`/`addSnack`, a gdy ich nie ma - `add`, więc przeżywa ten krok na żywo. Zwykły klient nie ma takiego pomocnika: pokaż sali, że `npm run typecheck` wskazuje każde wywołanie `addTicket`/`addSnack` do poprawy.
**Co powiedzieć:** w Javie kod klienta `cart.add(ticket)` kompilował się dalej, a pękała tylko zgodność binarna (deskryptor `add(LTicket;)V`). W TS zmieniła się nazwa, więc pęka już źródło, a stary zbudowany JavaScript dostanie `TypeError`. W bibliotece zostawilibyśmy `addTicket`/`addSnack` jako przestarzałe metody delegujące do `add` (scena s15).
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s06 1 2`

### Krok 3: Wspólne vatAmount() obok roli

**Zmiany:**

1. Wyrażenie liczące VAT jednej pozycji wydzielamy z `Cart.summary()` do funkcji `vatAmount(item: Priceable)` (Extract to function in module scope, ⌃⇧R).
2. Funkcję przenosimy do pliku `Priceable.ts`, obok interfejsu (Move to file, ⌃⇧R, albo ręcznie). Korzysta tylko z `price()` i `vatPercent()`, czyli z operacji, które każda implementacja musi mieć. Sam interfejs się nie zmienia.
3. `Cart` importuje `vatAmount`, a `summary()` tylko sumuje jej wyniki. Klasy `Ticket` i `Snack` nie wymagają żadnej zmiany.

**Przed (`Priceable.ts`):**

```typescript
export interface Priceable {
  price(): Money;

  vatPercent(): number;
}
```

**Przed (`Cart.ts`):**

```typescript
summary(): string {
  let total = Money.ZERO;
  let vat = Money.ZERO;
  for (const item of this.#items) {
    total = total.plus(item.price());
    const rate = new Decimal(item.vatPercent());
    vat = vat.plus(new Money(item.price().amount.times(rate)
      .dividedBy(rate.plus(100)).toDecimalPlaces(2, Decimal.ROUND_HALF_UP)));
  }
  return 'Razem: ' + total + ', VAT: ' + vat;
}
```

**Po (`Priceable.ts`):**

```typescript
export interface Priceable {
  price(): Money;

  vatPercent(): number;
}

/** Kwota VAT zawarta w cenie brutto: brutto * stawka / (100 + stawka). */
export function vatAmount(item: Priceable): Money {
  const rate = new Decimal(item.vatPercent());
  return new Money(item.price().amount.times(rate)
    .dividedBy(rate.plus(100)).toDecimalPlaces(2, Decimal.ROUND_HALF_UP));
}
```

**Po (`Cart.ts`):**

```typescript
summary(): string {
  let total = Money.ZERO;
  let vat = Money.ZERO;
  for (const item of this.#items) {
    total = total.plus(item.price());
    vat = vat.plus(vatAmount(item));
  }
  return 'Razem: ' + total + ', VAT: ' + vat;
}
```

**Uruchom:** test zielony. `S06SolutionTest` sprawdza w źródle, że interfejs ma nadal tylko `price` i `vatPercent`, i dodaje nową implementację (okulary 3D, `Glasses3D`) spoza pierwotnej hierarchii, która dostaje `vatAmount` za darmo.
**Co powiedzieć:** funkcja używa wyłącznie operacji kontraktu, więc jest poprawna dla każdej implementacji. Gdybyśmy zamiast tego dopisali do interfejsu wymaganą metodę `vatAmount(): Money`, każda klasa z `implements Priceable` przestałaby się kompilować - to odpowiednik `AbstractMethodError` w starych binariach Javy, tylko wykryty wcześniej.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s06 2 3`

### Rozwiązanie i uzasadnienie

`Cart` zależy tylko od `Priceable`. Nowy rodzaj pozycji (okulary 3D, voucher) to nowa implementacja bez zmian w koszyku.

### Pułapki

- `implements` wymusza sygnatury, nie zachowanie. Wszystkie implementacje powinny przejść ten sam test kontraktowy.
- Typowanie strukturalne: do `add(item: Priceable)` pasuje każdy obiekt z `price()` i `vatPercent()`, także przypadkowy literał - rola nie jest listą zamkniętą.
- Funkcja obok interfejsu nie jest polimorficzna jak `default` w Javie: implementacja nie może jej "nadpisać". Jeśli któraś pozycja potrzebuje własnego liczenia VAT, to nowa (opcjonalna) składowa kontraktu, a nie wyjątek w funkcji.
- Zmiana nazwy albo kształtu metody w publicznym API łamie klientów - źródłowo i w już zbudowanym kodzie (scena s15).

### Pytanie do sali

Czy `vatPercent()` w ogóle powinno być częścią roli, skoro stawka zależy od kategorii towaru, a nie od obiektu?

## Scena s07. Collapse Hierarchy - sala IMAX

**Temat ze slajdów:** 5.6. Spłaszczenie hierarchii (Collapse Hierarchy)
**Katalog:** `typescript/src/workshop/m5/s07_collapsehierarchy` · **Test:** `scripts/warsztat.sh --lang ts test m5/s07` (`typescript/test/workshop/m5/s07_collapsehierarchy/`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `ImaxHall` nie ma własnego stanu, jej override'y tylko wołają `super`, a jedyna różnica to reguła VIP w konstruktorze. Usuwamy puste override'y, przenosimy regułę do fabryki `Hall.imax(...)` i kasujemy podklasę.

**Zasada:** Collapse Hierarchy scala poziomy, gdy rozróżnienie nie jest już kontraktem, wariantem ani punktem rozszerzenia. Przed usunięciem typu trzeba sprawdzić, czy nie jest markerem, typem w konfiguracji albo kontraktem DI.

**Efekt:** Zostaje jedna klasa `Hall` z nazwaną fabryką, a wiedza o sali IMAX nie ginie. Usunięcie publicznej klasy łamie klientów, więc w bibliotece `ImaxHall` zostałaby na jedno wydanie jako przestarzały typ zgodności.

**Różnica względem Javy:** TS nie ma klas `final`, więc krok 3 nie oznacza `Hall` jako finalnej (komentarz "w Javie final"), a test pomija ten warunek. `Class.forName(...ImaxHall)` to w teście sprawdzenie, że plik `step3/ImaxHall.ts` nie istnieje, a "brak własnego stanu i metod" - brak deklaracji pól w źródle i tylko `constructor` na prototypie `ImaxHall`.

### Co widzimy

`ImaxHall extends Hall` nie ma własnego stanu. Jej override'y tylko wołają `super`, a jedyna różnica to reguła w konstruktorze: VIP w dwóch ostatnich rzędach. Nikt nie sprawdza `instanceof ImaxHall`.

```typescript
constructor(name: string, rows: number, seatsPerRow: number) {
  super(name, rows, seatsPerRow, rows - 1);
}

override describe(): string {
  return super.describe();
}
```

### Krok 1: Usunięcie override'ów wołających tylko super

**Zmiany:**

1. W klasie `ImaxHall` usuwamy ręcznie nadpisane `capacity()` i `describe()`, bo obie metody tylko wołały `super`, czyli niczego nie zmieniały. VS Code nie podkreśla takich metod, a test potwierdzi, że zachowanie jest to samo.
2. Zostaje sam konstruktor z regułą, że strefa VIP zaczyna się od przedostatniego rzędu (`rows - 1`).

**Przed (`ImaxHall.ts`):**

```typescript
export class ImaxHall extends Hall {
  constructor(name: string, rows: number, seatsPerRow: number) {
    super(name, rows, seatsPerRow, rows - 1);
  }

  override capacity(): number {
    return super.capacity();
  }

  override describe(): string {
    return super.describe();
  }
}
```

**Po (`ImaxHall.ts`):**

```typescript
export class ImaxHall extends Hall {
  constructor(name: string, rows: number, seatsPerRow: number) {
    super(name, rows, seatsPerRow, rows - 1);
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s07` - 22 testy zielone.
**Co powiedzieć:** w klasie została jedna rzecz: reguła tworzenia sali. To nie jest kontrakt, wariant zachowania ani punkt rozszerzenia.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s07 0 1`

### Krok 2: Reguła tworzenia do fabryki w Hall

**Zmiany:**

1. W klasie `Hall` dopisujemy ręcznie statyczną fabrykę `imax(name, rows, seatsPerRow)`, która przejmuje regułę `rows - 1` z konstruktora `ImaxHall` i tworzy zwykłą `Hall`.
2. W `HallCatalog` wywołanie `new ImaxHall(...)` zastępujemy przez `Hall.imax(...)` i usuwamy import `ImaxHall`. Klasa `ImaxHall` zostaje w projekcie, ale nikt jej już nie używa.

**Przed (`ImaxHall.ts` - stąd pochodzi reguła):**

```typescript
export class ImaxHall extends Hall {
  constructor(name: string, rows: number, seatsPerRow: number) {
    super(name, rows, seatsPerRow, rows - 1);
  }
}
```

**Przed (`HallCatalog.ts`):**

```typescript
readonly #halls: readonly Hall[] = Object.freeze([
  new Hall('Sala 1', 12, 15, 10),
  new Hall('Sala 2', 10, 12, 9),
  new ImaxHall('Sala IMAX', 14, 22),
]);
```

**Po (`Hall.ts` - nowa fabryka):**

```typescript
/** Sala IMAX: VIP zawsze w dwóch ostatnich rzędach (wiedza przeniesiona z konstruktora ImaxHall). */
static imax(name: string, rows: number, seatsPerRow: number): Hall {
  return new Hall(name, rows, seatsPerRow, rows - 1);
}
```

**Po (`HallCatalog.ts`):**

```typescript
readonly #halls: readonly Hall[] = Object.freeze([
  new Hall('Sala 1', 12, 15, 10),
  new Hall('Sala 2', 10, 12, 9),
  Hall.imax('Sala IMAX', 14, 22),
]);
```

**Uruchom:** test zielony.
**Co powiedzieć:** wiedza z konstruktora podklasy ma teraz nazwę w klasie bazowej. `ImaxHall` nie ma już użyć (Find All References ⇧⌥F12 pokaże zero).
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s07 1 2`

### Krok 3: Usunięcie ImaxHall

**Zmiany:**

1. Usuwamy plik `ImaxHall.ts` (w Eksploratorze ⌘⌫), gdy Find All References (⇧⌥F12) nie pokazuje żadnych użyć. `npm run typecheck` potwierdzi, że nikt go nie importował. VS Code nie ma Safe Delete.
2. Klasa `Hall` zostaje bez zmian w kodzie. W Javie dostałaby w tym kroku `final`, ale TypeScript nie ma klas finalnych.
3. Zostaje nazwa `Hall`, a nie nazwa podklasy, bo to jej używają klienci.

**Przed (`ImaxHall.ts` - plik do usunięcia):**

```typescript
export class ImaxHall extends Hall {
  constructor(name: string, rows: number, seatsPerRow: number) {
    super(name, rows, seatsPerRow, rows - 1);
  }
}
```

**Po (`Hall.ts` - jedyna klasa sali):**

```typescript
export class Hall {
  readonly #name: string;
  readonly #rows: number;
  readonly #seatsPerRow: number;
  readonly #vipFromRow: number;

  constructor(name: string, rows: number, seatsPerRow: number, vipFromRow: number) {
    this.#name = name;
    this.#rows = rows;
    this.#seatsPerRow = seatsPerRow;
    this.#vipFromRow = vipFromRow;
  }

  /** Sala IMAX: VIP zawsze w dwóch ostatnich rzędach (wiedza przeniesiona z konstruktora ImaxHall). */
  static imax(name: string, rows: number, seatsPerRow: number): Hall {
    return new Hall(name, rows, seatsPerRow, rows - 1);
  }

  name(): string {
    return this.#name;
  }

  capacity(): number {
    return this.#rows * this.#seatsPerRow;
  }

  isVip(row: number): boolean {
    return row >= this.#vipFromRow;
  }

  describe(): string {
    return this.#name + ': ' + this.capacity() + ' miejsc, VIP od rzędu ' + this.#vipFromRow;
  }
}
```

**Uruchom:** test zielony. `S07SolutionTest` sprawdza, że pliku `ImaxHall.ts` w kroku 3 nie ma, a `Hall.imax(...)` tworzy zwykłą `Hall`.
**Co powiedzieć:** zostaje nazwa, której używają klienci. W bibliotece `ImaxHall` zostałaby na jedno wydanie jako przestarzały typ zgodności z komentarzem JSDoc `@deprecated` (odpowiednik `@Deprecated(forRemoval = true)`) - VS Code przekreśla wtedy każde użycie.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s07 2 3`

### Rozwiązanie i uzasadnienie

Jedna klasa `Hall` z nazwaną fabryką. Rozróżnienie IMAX nie było kontraktem, tylko regułą tworzenia.

### Pułapki

- Pusty typ bywa **markerem** (np. `instanceof ImaxHall` w konfiguracji projektora), punktem rozszerzenia albo tokenem w kontenerze DI. Przed Collapse szukaj też w konfiguracji, dekoratorach, rejestrach wtyczek i dynamicznych `import()`.
- Usunięcie publicznej klasy łamie klientów - przy przebudowie (błąd importu) i w już zbudowanym kodzie (`SyntaxError`/`undefined` przy imporcie brakującego eksportu).
- Przy ręcznym scalaniu sprawdź kierunek: zostaje nazwa używana przez klientów.

### Pytanie do sali

Za pół roku sale IMAX dostaną inną politykę zwrotów. Czy wtedy przywrócicie podklasę, czy dodacie pole?

## Scena s08. Replace Inheritance with Composition - licznik kliknięć

**Temat ze slajdów:** 5.7. Kompozycja zamiast dziedziczenia (Replace Inheritance with Composition)
**Katalog:** `typescript/src/workshop/m5/s08_composition` · **Test:** `scripts/warsztat.sh --lang ts test m5/s08` (`typescript/test/workshop/m5/s08_composition/`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `SeatSelection` dziedziczy po `Set<string>` tylko dla wygody i liczy kliknięcia, a hurtowe `addAll()` dodaje przez nasze `add()` na `this`, więc dwa miejsca dają cztery kliknięcia. Zastępujemy dziedziczenie delegatem i zamykamy go za wąską fasadą.

**Zasada:** Replace Inheritance with Composition stosujemy, gdy `extends` służy tylko do ponownego użycia kodu, a podklasa nie jest zastępowalnym wariantem. Pułapka self-use polega na tym, że metody nadklasy wołają inne metody na `this`, czego nikt nie gwarantuje w kontrakcie. Delegowanie ma własne pułapki: wyciek delegata, metody zwracające delegata i utrata tożsamości zbioru.

**Efekt:** Zachowanie świadomie się zmienia: hurtowy wybór liczy każde miejsce raz, a klient dostaje zamrożoną kopię listy. Kosztem jest utrata przypisywalności do `Set` (`instanceof Set`) oraz operacji `delete`, `clear`, iteracji i właściwości `size` (teraz metoda `size()`) - to nie jest zgodny zamiennik.

**Różnica względem Javy:** start dziedziczy po `Set<string>` (odpowiednik `LinkedHashSet` - `Set` w JS zachowuje kolejność wstawiania). `Set` w JS nie ma `addAll`, więc nie ma też odziedziczonej metody hurtowej z ukrytym self-use jak `AbstractCollection.addAll` w JDK. Start ma własne "wygodne" `addAll`, które dodaje przez `this.add` (`seats.forEach(this.add, this)`), a `add` jest nadpisane - efekt identyczny (2 miejsca dają 4 kliknięcia). Prawdziwy self-use w bibliotece standardowej JS też istnieje: konstruktor `Set` woła `this.add()` dla każdego elementu, i to zanim podklasa zainicjuje swoje pola (temat sceny s11). `Set.add` zwraca zbiór, a nie `boolean`, więc kroki mają prywatną metodę `#addToSeats`, która zwraca "czy dodano" jak w Javie. `List.copyOf` to `Object.freeze([...])`, a `UnsupportedOperationException` to `TypeError` przy `push`.

### Co widzimy

`SeatSelection extends Set<string>` tylko po to, by mieć `add`/`has` za darmo, i liczy kliknięcia klienta do analityki. Pułapka self-use: `addAll()` dodaje przez `add()` na `this`, więc miejsca dodane hurtem liczą się podwójnie.

```typescript
addAll(seats: readonly string[]): boolean {
  this.#clicks += seats.length;
  const before = this.size;
  seats.forEach(this.add, this);   // woła nasze add(), więc #clicks rośnie drugi raz
  return this.size !== before;
}
```

`S08SolutionTest.startCountsBulkSelectionTwiceBecauseAddAllCallsAdd` dokumentuje: 2 miejsca, 4 kliknięcia. Drugi test `start...` pokazuje, że odziedziczone `clear()` omija licznik.

### Krok 1: Replace Inheritance with Delegation

**Zmiany:**

1. Klasa `SeatSelection` przestaje dziedziczyć po `Set<string>`. Zamiast tego trzyma zbiór w prywatnym polu `#seats`. VS Code nie ma Replace Inheritance with Delegation, więc zmieniamy kod ręcznie.
2. `add(...)` i `addAll(...)` dodają teraz miejsca przez prywatną metodę `#addToSeats(...)`, która woła `add` delegata i zwraca informację, czy miejsce faktycznie doszło. `addAll(...)` nie woła już naszego `add(...)`, więc nie zwiększa licznika drugi raz.
3. Klasa nie dziedziczy już metod zbioru, dlatego dopisujemy delegujące `contains(...)` i `size()`.
4. Dopisujemy `getSeats()`, które wydaje wewnętrzny zbiór na zewnątrz, tak jak zrobiłby to generator w IDE. Robimy to celowo, żeby pokazać pułapkę usuwaną w kroku 2.

**Przed (`SeatSelection.ts`):**

```typescript
export class SeatSelection extends Set<string> {
  #clicks = 0;

  override add(seat: string): this {
    this.#clicks++;
    return super.add(seat);
  }

  addAll(seats: readonly string[]): boolean {
    this.#clicks += seats.length;
    const before = this.size;
    seats.forEach(this.add, this);
    return this.size !== before;
  }

  clicks(): number {
    return this.#clicks;
  }
}
```

**Po (`SeatSelection.ts`):**

```typescript
export class SeatSelection {
  readonly #seats = new Set<string>();
  #clicks = 0;

  add(seat: string): boolean {
    this.#clicks++;
    return this.#addToSeats(seat);
  }

  addAll(more: readonly string[]): boolean {
    this.#clicks += more.length;
    let changed = false;
    for (const seat of more) {
      changed = this.#addToSeats(seat) || changed;
    }
    return changed;
  }

  contains(seat: string): boolean {
    return this.#seats.has(seat);
  }

  size(): number {
    return this.#seats.size;
  }

  clicks(): number {
    return this.#clicks;
  }

  getSeats(): Set<string> {
    return this.#seats;
  }

  // Set.add zwraca zbiór, a nie boolean jak w Javie - "czy dodano" liczymy sami.
  #addToSeats(seat: string): boolean {
    const before = this.#seats.size;
    this.#seats.add(seat);
    return this.#seats.size !== before;
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s08` - na snapshotach 14 zielonych. Gdy robisz krok w `start`, oba testy `start...` robią się czerwone (pułapka usunięta). Warianty `start` w `S08EquivalenceTest` zostają zielone: pomocnik `sizeOf` czyta rozmiar i jako pole `size` zbioru, i jako metodę `size()` fasady. Zwykły klient takiego pomocnika nie ma - zmienił się kształt API (pole na metodę), więc `npm run typecheck` pokaże każde miejsce do poprawy.
**Co powiedzieć:** `addAll()` dodaje teraz miejsca wprost do delegata, a nie przez nasze `add()` na `this`, więc podwójne liczenie znika. Getter wydaje jednak delegata na zewnątrz: `getSeats().add('Z1')` omija licznik (test `generatedGetterLeaksTheDelegate`).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s08 0 1`

### Krok 2: Encapsulate Collection i wąska fasada

**Zmiany:**

1. Usuwamy `getSeats()` (wcześniej sprawdź użycia przez Find All References, ⇧⌥F12), a zamiast niego dodajemy `seats()`, które zwraca zamrożoną kopię `Object.freeze([...this.#seats])` w kolejności wyboru (Encapsulate Collection).
2. `addAll(...)` zapisujemy jako pętlę po własnej metodzie `add(...)`, więc kliknięcia są liczone w jednym miejscu.
3. Wywoływanie własnej metody na `this` jest bezpieczne, dopóki nikt nie dziedziczy po fasadzie. W Javie pilnuje tego `final` na klasie, a w TypeScripcie to tylko decyzja projektowa, której kompilator nie wymusi.

**Przed (`SeatSelection.ts`):**

```typescript
export class SeatSelection {
  readonly #seats = new Set<string>();
  #clicks = 0;

  add(seat: string): boolean {
    this.#clicks++;
    return this.#addToSeats(seat);
  }

  addAll(more: readonly string[]): boolean {
    this.#clicks += more.length;
    let changed = false;
    for (const seat of more) {
      changed = this.#addToSeats(seat) || changed;
    }
    return changed;
  }

  contains(seat: string): boolean {
    return this.#seats.has(seat);
  }

  size(): number {
    return this.#seats.size;
  }

  clicks(): number {
    return this.#clicks;
  }

  getSeats(): Set<string> {
    return this.#seats;
  }

  // Set.add zwraca zbiór, a nie boolean jak w Javie - "czy dodano" liczymy sami.
  #addToSeats(seat: string): boolean {
    const before = this.#seats.size;
    this.#seats.add(seat);
    return this.#seats.size !== before;
  }
}
```

**Po (`SeatSelection.ts`):**

```typescript
export class SeatSelection {
  readonly #seats = new Set<string>();
  #clicks = 0;

  add(seat: string): boolean {
    this.#clicks++;
    return this.#addToSeats(seat);
  }

  addAll(more: readonly string[]): boolean {
    let changed = false;
    for (const seat of more) {
      changed = this.add(seat) || changed;
    }
    return changed;
  }

  contains(seat: string): boolean {
    return this.#seats.has(seat);
  }

  size(): number {
    return this.#seats.size;
  }

  clicks(): number {
    return this.#clicks;
  }

  seats(): readonly string[] {
    return Object.freeze([...this.#seats]);
  }

  // Set.add zwraca zbiór, a nie boolean jak w Javie - "czy dodano" liczymy sami.
  #addToSeats(seat: string): boolean {
    const before = this.#seats.size;
    this.#seats.add(seat);
    return this.#seats.size !== before;
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** świadomie tracimy `instanceof Set`, `delete`/`clear`, iterację (`for...of`), właściwość `size` i porównania zbioru. Tę listę trzeba wypisać i uzgodnić z klientami - to nie jest zgodny zamiennik publicznego `Set`.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s08 1 2`

### Rozwiązanie i uzasadnienie

Klasa z prywatnym zbiorem, jawnym API i zamrożoną kopią. Licznik nie zależy od szczegółów implementacji `Set` ani od tego, czy jakaś metoda hurtowa akurat woła `add`.

### Pułapki

- Self-use nie jest częścią kontraktu - wynik start zależy od tego, czy metoda hurtowa akurat woła `add`. W JS sam konstruktor `Set(iterable)` woła `this.add()` - podklasa `Set` z licznikiem, utworzona z elementami, liczyłaby je przed inicjalizacją własnych pól.
- Metoda delegata zwracająca delegata albo jego widok (np. `Set.add` zwraca zbiór, `values()` zwraca iterator po delegacie) - zmiany i odczyty omijają logikę wrappera.
- `readonly` na polu nie chroni zawartości: `readonly #seats` dalej można zmienić przez `getSeats().add(...)`. Chroni dopiero kopia albo `Object.freeze`.
- Znika tożsamość zbioru: `instanceof Set`, spread `[...selection]`, `new Set(selection)` i porównania w kodzie klientów przestają działać.

### Pytanie do sali

Które testy wykryłyby, że wrapper przypadkiem zwraca delegata? Spy, callback, a może test tożsamości `this`?

## Scena s09. Overriding a overloading - pułapka po Extract Superclass

**Temat ze slajdów:** 5. Pułapki języka: kto wybiera metodę i kiedy
**Katalog:** `typescript/src/workshop/m5/s09_overloading` · **Test:** `scripts/warsztat.sh --lang ts test m5/s09` (`typescript/test/workshop/m5/s09_overloading/`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** Po Extract Superclass `PriceList` ma dwa warianty: `price(Ticket)` i `priceStudent(StudentTicket)`, a klient z `Ticket[]` może wywołać tylko wersję bazową, więc student płaci pełną cenę. Zamieniamy wybór wariantu po typie na nadpisywane `discountPercent()` i poprawiamy `equals(other: Ticket)` na prawdziwy kontrakt równości `Equatable`.

**Zasada:** Overriding działa dynamicznie: JS wybiera implementację według prototypu obiektu, a rzutowanie typu (`as Ticket`) tego nie wyłącza. Wariant wybierany według typu **deklarowanego** (w Javie przeciążenie wybrane przez kompilator, w TS osobna nazwa wybrana przez piszącego kod) to decyzja zapisana na stałe w kodzie klienta. Reguła bezpieczeństwa: zachowanie zależne od typu umieszczamy w override, a kontrakty, które mają łapać błędy nadpisania, zapisujemy tak, żeby kompilator je sprawdzał.

**Efekt:** Zachowanie świadomie się zmienia: student dostaje zniżkę niezależnie od typu referencji, a `alreadyInCart` znajduje równy bilet. Test równoważności tego nie wykrył, bo testował przez typ konkretny - dlatego testy przez typ bazowy są obowiązkowe.

**Różnica względem Javy:** TypeScript nie ma przeciążeń wybieranych przez kompilator (w czasie działania jest jedna metoda o danej nazwie), a kolekcje JS nie wołają `equals`. Obie pułapki mają więc najbliższe odpowiedniki. (1) Przeciążenia to osobne nazwy `price(Ticket)` i `priceStudent(StudentTicket)`: wariant wybiera piszący kod według typu deklarowanego, a po migracji klienta na `Ticket[]` jedynym poprawnym typowo wyborem jest `price(ticket)`. (2) Start ma `equals(other: Ticket)`, a `Checkout.alreadyInCart` używa `cart.includes(ticket)`, które porównuje tożsamość. Odpowiednikiem `Object.equals(Object)` + `List.contains` jest stabilny kontrakt sceny `s09_overloading/Equatable.ts`: właściwość `equals: (other: unknown) => boolean` i funkcja `containsEqual(items, candidate)`. Odpowiednikiem `@Override` jest tu **zapis kontraktu typem funkcyjnym** - o tym krok 2.

### Co widzimy

Stan po Extract Superclass: `StudentTicket extends Ticket`. `PriceList` ma dwa warianty ceny. Dopóki klient miał `StudentTicket[]`, wołał `priceStudent` - działało. Po migracji na `Ticket[]` naturalny (i jedyny, który się kompiluje) tekst `priceList.price(ticket)` wybiera wersję bazową. Student płaci pełną cenę.

```typescript
total(tickets: readonly Ticket[]): Money {
  let total = Money.ZERO;
  for (const ticket of tickets) {
    total = total.plus(this.#priceList.price(ticket));   // zawsze price(Ticket)
  }
  return total;
}
```

Druga pułapka: `equals(other: Ticket)` wygląda jak równość wartości, ale `cart.includes(ticket)` go nie widzi - porównuje tożsamość. A gdyby ktoś zapisał kontrakt równości jako zwykłą metodę interfejsu `equals(other: unknown): boolean`, zawężony parametr `Ticket` przeszedłby przez niego bez błędu, bo parametry **metod** TypeScript sprawdza biwariantnie. To TS-owy odpowiednik "`equals(Ticket)` to przeciążenie, nie override".

### Krok 1: Replace Overloading with Overriding

**Zmiany:**

1. W klasie `Ticket` dodajemy metodę `discountPercent()`, która zwraca 0. Od tej chwili każdy bilet sam podaje swoją zniżkę.
2. W klasie `StudentTicket` nadpisujemy ją ręcznie ze słowem `override` i zwracamy 25. JavaScript wybierze tę wersję według klasy obiektu, nawet gdy zmienna ma typ `Ticket`.
3. Metoda `PriceList.price(ticket)` liczy teraz cenę ze zniżką odczytaną z `ticket.discountPercent()`, zamiast zwracać samą cenę bazową.
4. Metodę `priceStudent` usuwamy, bo nie jest już potrzebna. VS Code nie ma Safe Delete, więc najpierw sprawdzamy jej użycia (Find All References, ⇧⌥F12). Klasa `Checkout` się nie zmienia: ten sam kod klienta zaczyna liczyć poprawnie.

**Przed (`PriceList.ts`):**

```typescript
export class PriceList {
  price(ticket: Ticket): Money {
    return ticket.basePrice();
  }

  priceStudent(ticket: StudentTicket): Money {
    return ticket.basePrice().minus(ticket.basePrice().percent(25));
  }
}
```

**Po (`PriceList.ts`):**

```typescript
export class PriceList {
  price(ticket: Ticket): Money {
    return ticket.basePrice().minus(ticket.basePrice().percent(ticket.discountPercent()));
  }
}
```

**Przed (`StudentTicket.ts`):**

```typescript
export class StudentTicket extends Ticket {
  constructor(title: string, basePrice: Money) {
    super(title, basePrice);
  }
}
```

**Po (`StudentTicket.ts`):**

```typescript
export class StudentTicket extends Ticket {
  constructor(title: string, basePrice: Money) {
    super(title, basePrice);
  }

  override discountPercent(): number {
    return 25;
  }
}
```

**Po (`Ticket.ts`, nowa metoda):**

```typescript
discountPercent(): number {
  return 0;
}
```

(pozostałe metody klasy `Ticket` bez zmian, także błędne `equals(other: Ticket)`, którym zajmuje się krok 2)

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s09` - `startPicksOverloadByDeclaredType` czerwony (pułapka usunięta), `overridingDispatchesOnRuntimeClass` zielony: 58.75 zamiast 65.00. Warianty `start` w `S09EquivalenceTest` zostają zielone, bo pomocnik `priceStudentOf` woła `priceStudent`, a gdy go nie ma - `price`. Stary klient bez takiego pomocnika dostałby `priceStudent is not a function` (a `npm run typecheck` - TS2339). Na snapshotach zielonych jest 11 testów.
**Co powiedzieć:** dyspozycja dynamiczna wybiera implementację według prototypu obiektu, a rzutowanie na nadtyp tego nie wyłącza. Wariant wybrany po typie deklarowanym to decyzja zapisana na stałe w kodzie klienta - w Javie w `.class`, w TS w nazwie metody.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s09 0 1`

### Krok 2: equals(other: unknown) przez kontrakt Equatable

**Zmiany:**

1. Klasa `Ticket` implementuje teraz interfejs `Equatable` z pliku `Equatable.ts` wspólnego dla całej sceny. Kompilator od razu zgłasza TS2416, bo `equals(other: Ticket)` nie pasuje do wymaganego typu `(other: unknown) => boolean`.
2. Parametr `equals` zmieniamy na `other: unknown`. Metoda sprawdza, czy drugi obiekt jest biletem tej samej klasy (porównuje `constructor`, odpowiednik `getClass()` z Javy), a potem porównuje tytuł i cenę.
3. Dodajemy metodę `key()`, odpowiednik `hashCode()`. Równe bilety mają ten sam klucz, którego można użyć w `Map` i `Set`.
4. W `Checkout.alreadyInCart` zamieniamy `cart.includes(ticket)` na `containsEqual(cart, ticket)`, bo `includes` porównuje tożsamość obiektów i nigdy nie woła `equals`.

**Przed (`Ticket.ts`):**

```typescript
export class Ticket {
  readonly #title: string;
  readonly #basePrice: Money;

  equals(other: Ticket): boolean {
    return this.#title === other.#title && this.#basePrice.equals(other.#basePrice);
  }
```

**Po (`Ticket.ts`):**

```typescript
export class Ticket implements Equatable {
  readonly #title: string;
  readonly #basePrice: Money;

  equals(other: unknown): boolean {
    return other instanceof Ticket && this.constructor === other.constructor
      && this.#title === other.#title && this.#basePrice.equals(other.#basePrice);
  }

  /** Odpowiednik hashCode(): klucz wartości do Map/Set - równe bilety mają ten sam klucz. */
  key(): string {
    return `${this.constructor.name}|${this.#title}|${this.#basePrice}`;
  }
```

**Przed (`Checkout.ts`):**

```typescript
alreadyInCart(cart: readonly Ticket[], ticket: Ticket): boolean {
  return cart.includes(ticket);
}
```

**Po (`Checkout.ts`):**

```typescript
alreadyInCart(cart: readonly Ticket[], ticket: Ticket): boolean {
  return containsEqual(cart, ticket);
}
```

(konstruktor i pozostałe metody klasy `Ticket` oraz klasy `PriceList` i `StudentTicket` bez zmian)

**Uruchom:** test zielony - `alreadyInCart` znajduje równy bilet (`solutionOverridesEqualsAndHashCode`). Dodatkowy test portu `narrowedEqualsParameterIsCaughtOnlyByFunctionTypedContract` kompiluje w pamięci bilet z `equals(other: Ticket)`: przeciw kontraktowi zapisanemu jako metoda - zero błędów, przeciw `Equatable` sceny - `TS2416`. (Po kroku 2 na żywo w `start` czerwony robi się też `overloadedEqualsIsInvisibleToCollections`, bo dokumentuje pułapkę startu.)
**Co powiedzieć:** w Javie `@Override` zamienia cichy błąd przeciążenia w błąd kompilacji. W TS tę rolę gra kontrakt zapisany typem funkcyjnym (sprawdzany kontrawariantnie dzięki `strictFunctionTypes`) - a słowo `override` pilnuje tylko, że metoda o tej nazwie istnieje w bazie, nie jej parametrów. W Javie `Checkout` w tym kroku się nie zmienia (`contains` samo woła `equals(Object)`); w JS kolekcja nie zna `equals`, więc klient musi zapytać przez kontrakt.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s09 1 2`

### Rozwiązanie i uzasadnienie

Zniżka jest zachowaniem biletu (override), a nie decyzją piszącego klienta (wariant po typie). Jedno `price(Ticket)` działa poprawnie dla każdego typu deklarowanego. Równość jest kontraktem sprawdzanym przez kompilator, a kolekcja pyta o nią przez `containsEqual`.

### Pułapki

- Po Pull Up / Extract Superclass ten sam kod klienta zaczyna wybierać inny wariant - testy przez typ bazowy to wykrywają, testy przez typ konkretny nie (`S09EquivalenceTest` jest zielony nawet dla start!).
- Już zbudowany klient woła dawną nazwę wariantu, nawet gdy dodamy nową, "lepszą" metodę.
- Biwariancja parametrów metod: `equals(other: Ticket)`, `compare(a: Ticket, b: Ticket)` i podobne zawężenia przechodzą przez kontrakty zapisane jako metody. Kontrakt, który ma łapać takie błędy, zapisuj jako właściwość z typem funkcyjnym.
- `equals` porównujące `instanceof` zamiast `constructor` łamie symetrię między bazą a podklasą.
- `Array.includes`, `Set` i `Map` porównują tożsamość (SameValueZero) - równość wartości trzeba przekazać jawnie (`containsEqual`, klucz `key()` w `Map`).

### Pytanie do sali

Dlaczego test równoważności tej sceny przechodzi dla start, mimo że start liczy źle?

## Scena s10. Ukrywanie pól i metod static

**Temat ze slajdów:** 5. Pułapki języka: kto wybiera metodę i kiedy
**Katalog:** `typescript/src/workshop/m5/s10_fieldhiding` · **Test:** `scripts/warsztat.sh --lang ts test m5/s10` (`typescript/test/workshop/m5/s10_fieldhiding/`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `StudentTicket` redeklaruje pole prywatne `#type` i statyczne `category()` z `Ticket`, więc `label()` dla studenta zwraca `'BILET: NORMAL'`. Zastępujemy dwa sloty jednym prywatnym polem ustawianym przez konstruktor bazy, a `category()` robimy metodą instancji.

**Zasada:** Pola prywatne i metody `static` nie są polimorficzne: są wiązane z klasą, w której stoi kod, a nie z klasą obiektu. Ukryte pole to dwa niezależne sloty w jednym obiekcie. Reguła: stan przekazujemy przez `super(...)`, a zachowanie zależne od obiektu musi być metodą instancji.

**Efekt:** Zachowanie świadomie się zmienia: `label()` studenta zwraca `'BILET ULGOWY: STUDENT'` bez względu na typ referencji. Znika też ryzyko, że Pull Up Field bez usunięcia deklaracji w podklasie po cichu stworzy ukrycie.

**Różnica względem Javy:** w JS pola **publiczne** są właściwościami obiektu - redeklaracja `type = 'STUDENT'` w podklasie nadpisałaby ten sam slot i żadnego ukrycia by nie było (`label()` zobaczyłoby `'STUDENT'`). Ukrywanie pól istnieje w TS tylko dla pól prywatnych ES: `#type` w `Ticket` i `#type` w `StudentTicket` to dwa niezależne sloty w jednym obiekcie, a kod `Ticket.label()` czyta slot `Ticket` (`private type` w obu klasach TS odrzuca błędem kompilacji). Pola `#` są niewidoczne z zewnątrz, więc start ma akcesor `type()` w bazie i nadpisany w podklasie - dzięki temu test pokazuje oba sloty bez refleksji. Metoda statyczna: `static category()` w obu klasach (w podklasie wymagane `static override`), a `label()` woła `Ticket.category()` - wiązanie z nazwą klasy w kodzie, jak w Javie. Krok 1 ma jeden konstruktor `constructor(type = 'NORMAL')` zamiast dwóch konstruktorów Javy, bo TS nie ma przeciążeń konstruktorów.

### Co widzimy

`StudentTicket` deklaruje pole `#type` i statyczne `category()` o tych samych nazwach co `Ticket`. Wygląda na nadpisanie, ale to ukrycie. `label()` jest zapisane w `Ticket`, więc dla studenta zwraca `'BILET: NORMAL'`.

```typescript
const student = new StudentTicket();
student.type()    // 'STUDENT' - slot StudentTicket (przez nadpisany akcesor)
student.label()   // 'BILET: NORMAL' - kod Ticket czyta drugi slot w tym samym obiekcie
```

Testy `start...` czytają deklaracje pól i modyfikator `static` ze źródła sceny, a sloty - przez akcesor `type()` i `label()`, więc moduł działa także po naprawie na żywo.

### Krok 1: Jedno pole zamiast dwóch slotów

**Zmiany:**

1. W klasie `Ticket` pole `#type` traci stałą wartość początkową. Ustawia je teraz konstruktor `constructor(type = 'NORMAL')`, więc zwykłe `new Ticket()` działa jak dotąd. Robimy to ręcznie, bo VS Code nie ma takiej refaktoryzacji.
2. W klasie `StudentTicket` usuwamy drugie pole `#type` i nadpisaną metodę `type()`, która je czytała.
3. Wartość `'STUDENT'` przekazujemy do bazy przez `super('STUDENT')`. W obiekcie zostaje jedno pole zamiast dwóch.

**Przed (`Ticket.ts`):**

```typescript
export class Ticket {
  #type = 'NORMAL';

  static category(): string {
    return 'BILET';
  }

  type(): string {
    return this.#type;
  }

  label(): string {
    return Ticket.category() + ': ' + this.#type;
  }
}
```

**Po (`Ticket.ts`):**

```typescript
export class Ticket {
  readonly #type: string;

  constructor(type = 'NORMAL') {
    this.#type = type;
  }

  type(): string {
    return this.#type;
  }

  static category(): string {
    return 'BILET';
  }

  label(): string {
    return Ticket.category() + ': ' + this.#type;
  }
}
```

**Przed (`StudentTicket.ts`):**

```typescript
export class StudentTicket extends Ticket {
  #type = 'STUDENT';

  static override category(): string {
    return 'BILET ULGOWY';
  }

  override type(): string {
    return this.#type;
  }
}
```

**Po (`StudentTicket.ts`):**

```typescript
export class StudentTicket extends Ticket {
  constructor() {
    super('STUDENT');
  }

  static override category(): string {
    return 'BILET ULGOWY';
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s10` - testy `start...` czerwone po naprawie start, `step1FixesFieldButStaticIsStillHidden` zielony: `'BILET: STUDENT'`. Na snapshotach zielonych jest 7 testów.
**Co powiedzieć:** pole ukryte to dwa niezależne sloty. Który zobaczysz, zależy od klasy, w której stoi kod. Stan przekazujemy przez konstruktor, a nie redeklarujemy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s10 0 1`

### Krok 2: category() jako metoda instancji

**Zmiany:**

1. W klasie `Ticket` usuwamy ręcznie słowo `static` z metody `category()`. Staje się ona metodą instancji, którą podklasa może nadpisać.
2. W klasie `StudentTicket` też usuwamy `static` i zostawiamy samo `override`.
3. W metodzie `label()` zamieniamy `Ticket.category()` na `this.category()`. Wywołanie wybiera teraz wersję według klasy obiektu, a nie według nazwy zapisanej w kodzie.

**Przed (`Ticket.ts`):**

```typescript
static category(): string {
  return 'BILET';
}

label(): string {
  return Ticket.category() + ': ' + this.#type;
}
```

**Po (`Ticket.ts`):**

```typescript
category(): string {
  return 'BILET';
}

label(): string {
  return this.category() + ': ' + this.#type;
}
```

**Przed (`StudentTicket.ts`):**

```typescript
static override category(): string {
  return 'BILET ULGOWY';
}
```

**Po (`StudentTicket.ts`):**

```typescript
override category(): string {
  return 'BILET ULGOWY';
}
```

(pole `#type`, konstruktory i metoda `type()` bez zmian)

**Uruchom:** test zielony: `'BILET ULGOWY: STUDENT'` bez względu na typ referencji.
**Co powiedzieć:** metoda statyczna wywołana przez nazwę klasy jest związana z tą klasą na stałe. Jeśli zachowanie ma zależeć od obiektu, musi być metodą instancji. (W JS dałoby się napisać `this.constructor.category()`, ale TS typuje `this.constructor` jako `Function` - piszący kod i tak sięga po nazwę klasy.)
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s10 1 2`

### Rozwiązanie i uzasadnienie

Jedno prywatne pole, jedna polimorficzna metoda. `label()` daje ten sam wynik dla `const t: Ticket = new StudentTicket()` i `const s = new StudentTicket()`.

### Pułapki

- Pull Up Field bez usunięcia deklaracji `#pole` w podklasie tworzy ukrycie zamiast przeniesienia. Z polem publicznym jest odwrotnie: redeklaracja w podklasie po cichu nadpisuje slot bazy (a z inicjalizatorem - nadpisuje wartość ustawioną przez konstruktor bazy).
- Pola statyczne i stan w `static` są związane z klasą: Pull Up takiego pola sprawia, że dwie podklasy zaczynają dzielić jeden stan (liczniki, cache).
- Wywołanie `Ticket.category()` wewnątrz metody instancji wygląda niewinnie, a wyłącza polimorfizm - to samo co wywołanie metody statycznej przez instancję w Javie.

### Pytanie do sali

Gdzie w waszym kodzie są stałe `static readonly` redeklarowane w podklasach? Czy ktoś czyta je przez nazwę klasy bazowej?

## Scena s11. Konstruktor wołający metodę nadpisywalną

**Temat ze slajdów:** 5. Pułapki języka: konstruktor i zamknięta hierarchia
**Katalog:** `typescript/src/workshop/m5/s11_constructorcall` · **Test:** `scripts/warsztat.sh --lang ts test m5/s11` (`typescript/test/workshop/m5/s11_constructorcall/`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** Konstruktor `Ticket` woła nadpisywalne `describe()`, a `VipTicket` czyta w nim pole, które jeszcze nie istnieje, więc etykieta na zawsze zawiera `undefined`. Najpierw naprawiamy lokalnie w podklasie (override `label()` liczący etykietę na żądanie), potem strukturalnie: etykieta liczona na żądanie w bazie.

**Zasada:** Konstruktor bazy wykonuje się, zanim powstaną pola podklasy (w JS pola podklasy są tworzone dopiero po powrocie z `super(...)`), więc wywołany z niego override widzi obiekt w połowie zbudowany. Naprawa w jednej podklasie jest lokalna - każda następna musi o niej pamiętać. Reguła: konstruktor tylko przypisuje pola i nie woła metod nadpisywalnych.

**Efekt:** Zachowanie świadomie się zmienia: etykieta VIP zawiera salonik, a poprawność nie zależy od kolejności inicjalizacji. Kosztem jest liczenie etykiety przy każdym wywołaniu zamiast raz w konstruktorze.

**Różnica względem Javy:** pułapka jest ta sama, ale objaw w JS to `undefined`, nie `null`: start daje `Miejsce K12 (VIP: undefined)`. Pole `lounge` jest w tej scenie celowo `private readonly lounge` (prywatne tylko dla kompilatora TS), bo z polem prywatnym ES `#lounge` odczyt przed inicjalizacją rzuca `TypeError` - pokazuje to dodatkowy test `startWithPrivateNameFieldFailsFast`. TS/JS nie ma prologu konstruktora z Javy 25 (JEP 513): użycie `this` przed `super()` to błąd kompilacji i czasu działania. Dlatego krok 1 to inna lokalna, krucha naprawa - override `label()` w podklasie (w Javie `label()` jest `final`, w TS nie ma `final`, więc taki override jest możliwy). Test `constructorPrologInitializesFieldBeforeSuper` ma nazwę z Javy, a sprawdza tę naprawę. Odpowiednika ostrzeżenia `-Xlint:this-escape` TypeScript nie ma.

### Co widzimy

Konstruktor `Ticket` zapamiętuje etykietę, wołając `describe()`. `VipTicket` nadpisuje `describe()` i używa pola `lounge`, którego w tym momencie jeszcze nie ma - konstruktor bazy kończy się, zanim podklasa zainicjuje swoje pola.

```typescript
constructor(seat: string) {
  this.#seat = seat;
  this.#label = this.describe();   // kompilator nie ostrzega
}
```

`new VipTicket('K12', 'Salonik A').label()` zwraca `'Miejsce K12 (VIP: undefined)'` - na zawsze, bo wynik jest w polu `readonly #label`.

### Krok 1: Szybka naprawa lokalna w podklasie

**Zmiany:**

1. Najpierw pokazujemy, że naprawa z Javy 25 tu nie działa. Po przeniesieniu `this.lounge = lounge` przed `super(seat)` kompilator zgłasza błąd `'super' must be called before accessing 'this'`. Cofamy tę zmianę (⌘Z).
2. Zamiast tego w klasie `VipTicket` dopisujemy ręcznie `override label()`, które zwraca `this.describe()`. Etykieta powstaje w chwili wywołania, gdy pole `lounge` ma już wartość.
3. Klasy `Ticket` nie zmieniamy, więc jej konstruktor nadal woła metodę nadpisywalną.

**Przed (`VipTicket.ts`):**

```typescript
export class VipTicket extends Ticket {
  private readonly lounge: string;

  constructor(seat: string, lounge: string) {
    super(seat);
    this.lounge = lounge;
  }

  protected override describe(): string {
    return super.describe() + ' (VIP: ' + this.lounge + ')';
  }
}
```

**Po (`VipTicket.ts`):**

```typescript
export class VipTicket extends Ticket {
  private readonly lounge: string;

  constructor(seat: string, lounge: string) {
    super(seat);
    this.lounge = lounge;
  }

  protected override describe(): string {
    return super.describe() + ' (VIP: ' + this.lounge + ')';
  }

  override label(): string {
    return this.describe();
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s11` - `startSubclassSeesUninitializedField` czerwony (pułapka usunięta), pozostałe zielone. Na snapshotach zielonych jest 7 testów.
**Co powiedzieć:** naprawa działa, ale jest lokalna i krucha: każda następna podklasa musi pamiętać o nadpisaniu `label()`, a baza dalej woła `describe()` z konstruktora (i dalej zapisuje w `#label` etykietę z `undefined`, tylko nikt jej nie czyta). Zwróć uwagę na test `startWithPrivateNameFieldFailsFast`: z polem `#lounge` ten sam błąd nie jest cichy - `new` rzuca `TypeError`. Pola `#` zamieniają cichy błąd w głośny.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s11 0 1`

### Krok 2: Konstruktor bez wywołań nadpisywalnych

**Zmiany:**

1. W klasie `Ticket` usuwamy pole `#label` i jego przypisanie w konstruktorze (Replace Field with Query, ręcznie, bo VS Code nie ma Inline Field). Konstruktor tylko zapisuje `#seat`.
2. Metoda `label()` wywołuje teraz `describe()` w chwili, gdy ktoś prosi o etykietę, czyli po zakończeniu budowania obiektu.
3. W klasie `VipTicket` usuwamy nadpisane `label()` z kroku 1, bo robi to samo co wersja z bazy.

**Przed (`Ticket.ts`):**

```typescript
export class Ticket {
  readonly #seat: string;
  readonly #label: string;

  constructor(seat: string) {
    this.#seat = seat;
    this.#label = this.describe();
  }

  protected describe(): string {
    return 'Miejsce ' + this.#seat;
  }

  label(): string {
    return this.#label;
  }
}
```

**Po (`Ticket.ts`):**

```typescript
export class Ticket {
  readonly #seat: string;

  constructor(seat: string) {
    this.#seat = seat;
  }

  protected describe(): string {
    return 'Miejsce ' + this.#seat;
  }

  label(): string {
    return this.describe();
  }
}
```

**Przed (`VipTicket.ts`):**

```typescript
export class VipTicket extends Ticket {
  private readonly lounge: string;

  constructor(seat: string, lounge: string) {
    super(seat);
    this.lounge = lounge;
  }

  protected override describe(): string {
    return super.describe() + ' (VIP: ' + this.lounge + ')';
  }

  override label(): string {
    return this.describe();
  }
}
```

**Po (`VipTicket.ts`):**

```typescript
export class VipTicket extends Ticket {
  private readonly lounge: string;

  constructor(seat: string, lounge: string) {
    super(seat);
    this.lounge = lounge;
  }

  protected override describe(): string {
    return super.describe() + ' (VIP: ' + this.lounge + ')';
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** etykieta jest liczona na żądanie, gdy obiekt jest w pełni zbudowany. Poprawność nie zależy od kolejności inicjalizacji. Inne naprawy: przekazanie wyliczonej wartości przez parametr konstruktora albo fabryka, która woła metodę po `new`.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s11 1 2`

### Rozwiązanie i uzasadnienie

Konstruktor bazy tylko przypisuje pola. Wszystko, co może być nadpisane, wykonuje się po zakończeniu konstrukcji.

### Pułapki

- Pull Up metody, którą ktoś potem wywoła z konstruktora bazy "bo tak wygodnie".
- Pole z inicjalizatorem w podklasie (`private lounge = 'Salonik'`) też jest ustawiane dopiero po `super(...)` - override wywołany z konstruktora bazy zobaczy `undefined`. Co gorsza, przy `useDefineForClassFields` (domyślne dla nowych targetów) samo zadeklarowane pole podklasy bez inicjalizatora nadpisze po `super(...)` wartość, którą override zdążył przypisać w konstruktorze bazy.
- Wbudowane klasy też wołają metody z konstruktora: `new Set(iterable)` woła `this.add()` dla każdego elementu, zanim podklasa zainicjuje pola (scena s08).
- Podklasa nie może przypisać odziedziczonego pola `readonly` - trzeba je przekazać przez konstruktor bazy.

### Pytanie do sali

TypeScript nie ostrzega przed wywołaniem metody nadpisywalnej z konstruktora. Jak to wyłapiecie w legacy - reguła lintera, przegląd kodu, pola `#` zamiast `private`?

## Scena s12. Generyki, wymazywanie typów i brak metod bridge

**Temat ze slajdów:** 5. Pułapki języka: konstruktor i zamknięta hierarchia
**Katalog:** `typescript/src/workshop/m5/s12_bridgemethods` · **Test:** `scripts/warsztat.sh --lang ts test m5/s12` (`typescript/test/workshop/m5/s12_bridgemethods/`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `RuleRegistry` rejestruje reguły cenowe "frameworkowo": typu parametru `apply(...)` nie da się przeczytać w czasie działania, więc zgaduje obsługiwany bilet z nazwy klasy reguły. Wydzielamy generyczne `PriceRule<T>` - i nic się nie psuje, co jest pułapką - a potem zastępujemy zgadywanie jawnym `ticketType()`.

**Zasada:** TypeScript wymazuje generyki i adnotacje typów całkowicie: w JavaScripcie nie zostaje ani `T`, ani typ parametru, ani (w przeciwieństwie do Javy) żadna metoda bridge z rzutowaniem. Kod, który w czasie działania "odgaduje" typ z sygnatury, nazwy albo konwencji, zgaduje. Reguła: typ potrzebny w czasie działania musi być jawną częścią kontraktu.

**Efekt:** Rejestr nie zgaduje, a brak reguły kończy się czytelnym `IllegalStateError`, zły bilet - `TypeError` w jednym miejscu. Każda reguła musi teraz dodatkowo deklarować swój typ biletu.

**Różnica względem Javy:** TS nie ma metod bridge ani typów parametrów w czasie działania, więc scena zachowuje intencję "refleksja zgaduje typ z sygnatury, generyczna hierarchia to psuje, jawny kontrakt naprawia", ale objawy są inne. Start zgaduje typ z konwencji nazw (dla `StudentRule` przyjmuje `StudentTicket`) i woła `apply` przez rzutowanie `as { apply(ticket: Ticket): Money }` (odpowiednik `getMethod(...).invoke`). W Javie krok 1 **psuje test** (bridge widoczny dla refleksji rejestruje się pod `Ticket`); w TS krok 1 **niczego nie psuje** - interfejs generyczny nie dodaje żadnej metody, a kompiluje się tylko dzięki biwariancji parametrów metod: `PriceRule<StudentTicket>` przypisuje się do `PriceRule<Ticket>`. To TS-owy odpowiednik mostu - wywołanie przez wymazany typ, tyle że **bez rzutowania**: zły bilet zostaje wyceniony po cichu zamiast `ClassCastException`. Testy mają nazwy dostosowane do TS: `genericInterfaceAddsNoRuntimeMethod`, `naiveReflectionWouldRegisterGuessedType`, `erasedCallWithWrongTicketSilentlyMisprices`. Typy sceny (`Ticket` - interfejs, `StandardTicket`, `StudentTicket`) to klasy zamiast rekordów.

### Co widzimy

Reguły cenowe `StandardRule` i `StudentRule` nie mają wspólnego typu. `RuleRegistry` przyjmuje je jako `object[]` i rejestruje pod nazwą biletu wyprowadzoną z nazwy klasy reguły.

```typescript
constructor(...rules: object[]) {
  for (const rule of rules) {
    this.#rules.set(rule.constructor.name.replace(/Rule$/, 'Ticket'), rule);
  }
}

price(ticket: Ticket): Money {
  const rule = this.#rules.get(ticket.constructor.name) as { apply(ticket: Ticket): Money };
  return rule.apply(ticket);
}
```

Działa, dopóki nazwa klasy reguły pasuje do nazwy klasy biletu (i dopóki minifikator nie zmieni nazw klas). Typy biletów (`Ticket`, `StandardTicket`, `StudentTicket`) są stabilnym kontraktem sceny.

### Krok 1: Extract Interface generycznej roli

**Zmiany:**

1. Tworzymy ręcznie plik `PriceRule.ts` z generycznym interfejsem `PriceRule<T extends Ticket>` i metodą `apply(ticket: T)`. VS Code nie ma refaktoryzacji Extract Interface dla klas.
2. `StudentRule` implementuje `PriceRule<StudentTicket>`, a `StandardRule` implementuje `PriceRule<StandardTicket>`. Treść metod `apply` się nie zmienia.
3. W `RuleRegistry` zmieniamy typ przechowywanych reguł z `object` na `PriceRule<Ticket>`. Po odczycie z mapy rzutujemy na `PriceRule<Ticket>` zamiast na doraźnie opisany kształt `{ apply(ticket: Ticket): Money }`.
4. Uruchamiamy test i widzimy, że jest zielony. Zatrzymaj się w tym miejscu: w Javie test był czerwony, bo kompilator dodał do reguł syntetyczną metodę `apply(Ticket)`.

**Po (`PriceRule.ts`, nowy plik):**

```typescript
export interface PriceRule<T extends Ticket> {
  apply(ticket: T): Money;
}
```

**Przed (`StudentRule.ts`):**

```typescript
export class StudentRule {
  apply(ticket: StudentTicket): Money {
    return ticket.basePrice().minus(ticket.basePrice().percent(25));
  }
}
```

**Po (`StudentRule.ts`):**

```typescript
export class StudentRule implements PriceRule<StudentTicket> {
  apply(ticket: StudentTicket): Money {
    return ticket.basePrice().minus(ticket.basePrice().percent(25));
  }
}
```

**Przed (`StandardRule.ts`):**

```typescript
export class StandardRule {
  apply(ticket: StandardTicket): Money {
    return ticket.basePrice();
  }
}
```

**Po (`StandardRule.ts`):**

```typescript
export class StandardRule implements PriceRule<StandardTicket> {
  apply(ticket: StandardTicket): Money {
    return ticket.basePrice();
  }
}
```

**Przed (`RuleRegistry.ts`):**

```typescript
readonly #rules = new Map<string, object>();

constructor(...rules: object[]) {
  for (const rule of rules) {
    this.#rules.set(rule.constructor.name.replace(/Rule$/, 'Ticket'), rule);
  }
}

price(ticket: Ticket): Money {
  const rule = this.#rules.get(ticket.constructor.name) as { apply(ticket: Ticket): Money };
  return rule.apply(ticket);
}
```

**Po (`RuleRegistry.ts`):**

```typescript
readonly #rules = new Map<string, PriceRule<Ticket>>();

constructor(...rules: PriceRule<Ticket>[]) {
  for (const rule of rules) {
    this.#rules.set(rule.constructor.name.replace(/Rule$/, 'Ticket'), rule);
  }
}

price(ticket: Ticket): Money {
  const rule = this.#rules.get(ticket.constructor.name) as PriceRule<Ticket>;
  return rule.apply(ticket);
}
```

(metody `supportedTypes()` i `standard()` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s12` - 10 testów zielonych. Pokaż trzy testy `S12SolutionTest`: na prototypie `StudentRule` jest jedna `apply` (brak mostu), reguła o nazwie `DiscountRule` rejestruje się pod zmyślonym typem `'DiscountTicket'`, a `const erased: PriceRule<Ticket> = new StudentRule()` wycenia bilet **normalny** na 18.75 - bez błędu kompilacji i bez wyjątku.
**Co powiedzieć:** w Javie po erasure `apply(T)` to `apply(Ticket)`, więc JVM potrzebuje mostu z rzutowaniem - refleksja go widzi, a surowe wywołanie ze złym biletem kończy się `ClassCastException`. W TS nie ma czego zobaczyć: generyk zniknął, a przypisanie `PriceRule<StudentTicket>` do `PriceRule<Ticket>` przechodzi przez biwariancję metod. Niebezpieczeństwo nie zniknęło, tylko przestało być widoczne.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s12 0 1`

### Krok 2: Jawny kontrakt zamiast zgadywania

**Zmiany:**

1. W pliku `PriceRule.ts` dodajemy typ `TicketType<T>`, który opisuje klasę biletu (odpowiednik `Class<T>` z Javy), oraz metodę `ticketType()` w interfejsie. Reguła wprost podaje w niej obsługiwany typ biletu.
2. Implementujemy ją w obu regułach (Quick Fix > Implement interface, ⌘.): `StandardRule` zwraca klasę `StandardTicket`, a `StudentRule` zwraca klasę `StudentTicket`.
3. `RuleRegistry` rejestruje regułę pod klasą z `ticketType()`, a nie pod nazwą zgadniętą z nazwy reguły.
4. Metoda `price` zgłasza czytelny `IllegalStateError`, gdy nie ma reguły dla biletu. Regułę wywołuje prywatna metoda generyczna `#apply`, która najpierw sprawdza klasę biletu przez `instanceof` i dla złego biletu rzuca `TypeError`.

**Przed (`PriceRule.ts`):**

```typescript
export interface PriceRule<T extends Ticket> {
  apply(ticket: T): Money;
}
```

**Po (`PriceRule.ts`):**

```typescript
export type TicketType<T extends Ticket> = abstract new (...args: never[]) => T;

export interface PriceRule<T extends Ticket> {
  ticketType(): TicketType<T>;

  apply(ticket: T): Money;
}
```

**Przed (`StudentRule.ts`):**

```typescript
export class StudentRule implements PriceRule<StudentTicket> {
  apply(ticket: StudentTicket): Money {
    return ticket.basePrice().minus(ticket.basePrice().percent(25));
  }
}
```

**Po (`StudentRule.ts`):**

```typescript
export class StudentRule implements PriceRule<StudentTicket> {
  ticketType(): TicketType<StudentTicket> {
    return StudentTicket;
  }

  apply(ticket: StudentTicket): Money {
    return ticket.basePrice().minus(ticket.basePrice().percent(25));
  }
}
```

**Przed (`StandardRule.ts`):**

```typescript
export class StandardRule implements PriceRule<StandardTicket> {
  apply(ticket: StandardTicket): Money {
    return ticket.basePrice();
  }
}
```

**Po (`StandardRule.ts`):**

```typescript
export class StandardRule implements PriceRule<StandardTicket> {
  ticketType(): TicketType<StandardTicket> {
    return StandardTicket;
  }

  apply(ticket: StandardTicket): Money {
    return ticket.basePrice();
  }
}
```

**Przed (`RuleRegistry.ts`):**

```typescript
readonly #rules = new Map<string, PriceRule<Ticket>>();

constructor(...rules: PriceRule<Ticket>[]) {
  for (const rule of rules) {
    this.#rules.set(rule.constructor.name.replace(/Rule$/, 'Ticket'), rule);
  }
}

price(ticket: Ticket): Money {
  const rule = this.#rules.get(ticket.constructor.name) as PriceRule<Ticket>;
  return rule.apply(ticket);
}

supportedTypes(): string[] {
  return [...this.#rules.keys()].sort();
}
```

**Po (`RuleRegistry.ts`):**

```typescript
readonly #rules = new Map<TicketType<Ticket>, PriceRule<Ticket>>();

constructor(...rules: PriceRule<Ticket>[]) {
  for (const rule of rules) {
    this.#rules.set(rule.ticketType(), rule);
  }
}

price(ticket: Ticket): Money {
  const rule = this.#rules.get(ticket.constructor as TicketType<Ticket>);
  if (rule === undefined) {
    throw new IllegalStateError('brak reguły dla ' + ticket.constructor.name);
  }
  return RuleRegistry.#apply(rule, ticket);
}

static #apply<T extends Ticket>(rule: PriceRule<T>, ticket: Ticket): Money {
  const type = rule.ticketType();
  if (!(ticket instanceof type)) {
    throw new TypeError(`${ticket.constructor.name} nie jest ${type.name}`);
  }
  return rule.apply(ticket);
}

supportedTypes(): string[] {
  return [...this.#rules.keys()].map((type) => type.name).sort();
}
```

(metoda `standard()` bez zmian)

**Uruchom:** test zielony, `npm run typecheck` bez błędów i bez rzutowania `as` przy wywołaniu reguły.
**Co powiedzieć:** zgadywanie typu z nazwy zastąpiliśmy jawnym kontraktem, a typ istnieje teraz w czasie działania jako wartość (konstruktor klasy). Brak reguły to czytelny `IllegalStateError`, a nie `TypeError: Cannot read properties of undefined`; zły bilet to `TypeError` z nazwami obu klas, a nie cicha zła cena.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s12 1 2`

### Rozwiązanie i uzasadnienie

`PriceRule<T>` z `ticketType()`. Rejestr nie zgaduje, a sprawdzenie typu biletu jest w jednym miejscu, w czasie działania.

### Pułapki

- Biwariancja parametrów metod dotyczy każdej generycznej roli z metodą przyjmującą `T` (`Comparator<T>`, `Handler<T>`, `Rule<T>`): `Handler<Dog>` da się przypisać do `Handler<Animal>`. Kontrakt zapisany właściwością z typem funkcyjnym (`apply: (ticket: T) => Money`) byłby sprawdzany ściśle (scena s09).
- Zgadywanie typu z `constructor.name` psuje się po minifikacji, przy klasach anonimowych i przy dwóch klasach o tej samej nazwie w różnych modułach.
- Dekoratory z metadanymi typów (`emitDecoratorMetadata`, `reflect-metadata` w DI/ORM) dają tylko typ z adnotacji, i to bez generyków: `PriceRule<StudentTicket>` staje się `Object`. Frameworki na tym oparte widzą mniej, niż sugeruje źródło.

### Pytanie do sali

Gdzie w waszym systemie kod w czasie działania "odgaduje" typ - z nazwy klasy, pola `type`, kształtu obiektu - i co się stanie, gdy ktoś doda wariant o innej nazwie?

## Scena s13. Hierarchie zamknięte i wyczerpujący switch

**Temat ze slajdów:** 5. Pułapki języka: konstruktor i zamknięta hierarchia
**Katalog:** `typescript/src/workshop/m5/s13_sealed` · **Test:** `scripts/warsztat.sh --lang ts test m5/s13` (`typescript/test/workshop/m5/s13_sealed/`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Otwarta hierarchia biletów i łańcuch `instanceof` z cichym `return 0` sprawiają, że nowy typ biletu nie dostaje zniżki bez żadnego ostrzeżenia. Zamykamy hierarchię unią dyskryminowaną, zamieniamy łańcuch na wyczerpujący `switch (ticket.kind)` z `assertNever` i dodajemy bilet dziecięcy.

**Zasada:** Unia dyskryminowana (`type Ticket = A | B | C` z polem `kind`) zamyka listę wariantów w jednym miejscu, a `switch` po `kind`, w którym `default` przekazuje resztę do `assertNever(ticket: never)`, pozwala kompilatorowi sprawdzić, czy obsłużono wszystkie warianty. Działa to tylko przy przebudowie: stary zbudowany JavaScript z nowym wariantem dojdzie do `assertNever` w czasie działania. `default` z wynikiem (np. `return 0`) wyłącza sprawdzanie wyczerpania.

**Efekt:** Zachowanie świadomie się zmienia: obce obiekty nie przejdą jako bilety, a nowy wariant bez obsługi to błąd kompilacji zamiast cichego zera. Kosztem jest zamknięcie hierarchii dla implementacji spoza repozytorium i ryzyko `Error: Unexpected value` w osobno budowanych pakietach.

**Różnica względem Javy:** TypeScript nie ma `sealed interface ... permits` ani pattern matchingu po typie. Odpowiednikiem jest unia dyskryminowana `type Ticket = StandardTicket | StudentTicket | SeniorTicket` z polem `kind`, a `switch` z wzorcami to `switch (ticket.kind)` z `default: return assertNever(ticket)`. Otwarta hierarchia startu to w TS typowanie strukturalne: `interface Ticket { kind: string; basePrice(): Money }` - **każdy** obiekt o tym kształcie (także literał) jest biletem. Warianty to klasy (zamiast rekordów) z `readonly kind = 'STUDENT'` i polem `#basePrice`, takie same w start i we wszystkich krokach, więc krok 1 zmienia tylko `Ticket.ts`. Pola `#` czynią klasy nominalnymi - po zamknięciu unii obcy literał o tym samym kształcie nie jest już biletem (TS2322). `MatchException` to `Error: Unexpected value` z `assertNever`. Dodatkowy test portu `newVariantBreaksCompilationOfExhaustiveSwitch` kompiluje w pamięci kalkulator ze step2 przeciw unii ze step3.

### Co widzimy

Otwarta hierarchia `Ticket` (interfejs strukturalny) z klasami `StandardTicket`, `StudentTicket`, `SeniorTicket` i kalkulator z łańcuchem `instanceof` zakończonym cichym `return 0`.

```typescript
if (ticket instanceof StudentTicket) {
  return 25;
} else if (ticket instanceof SeniorTicket) {
  return 30;
}
return 0;
```

`startSilentlyGivesUnknownTicketNoDiscount` podstawia jako `Ticket` zwykły literał `{ kind: 'CHILD', basePrice: () => Money.of('25.00') }` (bilet dziecięcy, 40%) - dostaje 0% zniżki bez żadnego ostrzeżenia. Przy typowaniu strukturalnym "dopisać typ z zewnątrz" jest jeszcze łatwiej niż w Javie: nie trzeba nawet klasy.

### Krok 1: Unia dyskryminowana zamiast otwartego interfejsu

**Zmiany:**

1. W pliku `Ticket.ts` zamieniamy interfejs na unię trzech klas: `StandardTicket | StudentTicket | SeniorTicket`. Lista wariantów jest teraz zamknięta.
2. Klas wariantów nie zmieniamy. Każda ma już pole `readonly kind` z własną stałą wartością (`'STANDARD'`, `'STUDENT'`, `'SENIOR'`), po której kompilator je rozróżnia.
3. Kalkulator `PriceCalculator` zostaje z łańcuchem `instanceof`; poprawimy go w kroku 2.

**Przed (`Ticket.ts`):**

```typescript
export interface Ticket {
  readonly kind: string;

  basePrice(): Money;
}
```

**Po (`Ticket.ts`):**

```typescript
export type Ticket = StandardTicket | StudentTicket | SeniorTicket;
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s13` - 17 testów zielonych. Po zmianie w `start` test `startSilently...` jest nadal zielony w vitest (nie sprawdza typów), ale `npm run typecheck` zgłasza TS2322 na literale w teście: obcy obiekt nie przejdzie już jako bilet. `sealedHierarchyListsAllVariants` czyta warianty unii ze źródła i sprawdza ten sam TS2322 kompilacją w pamięci.
**Co powiedzieć:** lista wariantów jest teraz zamknięta i zapisana w jednym miejscu. Samo zamknięcie nie naprawia kalkulatora - łańcuch `if` nie jest wyczerpujący.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s13 0 1`

### Krok 2: Wyczerpujący switch z assertNever

**Zmiany:**

1. W metodzie `PriceCalculator.discountPercent` zamieniamy ręcznie łańcuch `instanceof` na `switch (ticket.kind)`. Importy klas wariantów przestają być potrzebne.
2. Wymieniamy jawnie każdy wariant, także `'STANDARD'` ze zniżką 0.
3. Gałąź `default` nie zwraca zera, tylko woła `assertNever(ticket)` z pliku `src/shared/assertNever.ts`. Ta funkcja przyjmuje wyłącznie typ `never`, więc pominięty wariant jest błędem kompilacji.

**Przed (`PriceCalculator.ts`):**

```typescript
discountPercent(ticket: Ticket): number {
  if (ticket instanceof StudentTicket) {
    return 25;
  } else if (ticket instanceof SeniorTicket) {
    return 30;
  }
  return 0;
}
```

**Po (`PriceCalculator.ts`):**

```typescript
discountPercent(ticket: Ticket): number {
  switch (ticket.kind) {
    case 'STANDARD': return 0;
    case 'STUDENT': return 25;
    case 'SENIOR': return 30;
    default: return assertNever(ticket);
  }
}
```

(metoda `price` bez zmian)

**Uruchom:** test zielony na snapshotach. W `start` czerwony robi się teraz `startSilently...`: literał `'CHILD'` dochodzi do `assertNever` i dostaje `Error: Unexpected value` zamiast cichego zera.
**Co powiedzieć:** w `default` zostaje typ `never` - jeśli jakiś wariant nie ma swojego `case`, reszta nie jest `never` i kompilacja się nie uda. Każdy wariant jest wymieniony jawnie, także ten z zerową zniżką.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s13 1 2`

### Krok 3: Nowy typ biletu wymusza obsługę

**Zmiany:**

1. Tworzymy klasę `ChildTicket` (bilet dziecięcy) na wzór `SeniorTicket`, z polem `readonly kind = 'CHILD'`, i dopisujemy ją do unii w `Ticket.ts`.
2. `PriceCalculator` przestaje się kompilować: TS2345 `Argument of type 'ChildTicket' is not assignable to parameter of type 'never'`. Kompilator sam wskazuje miejsce, które trzeba uzupełnić.
3. W `switch` dodajemy `case 'CHILD': return 40;` (VS Code podpowiada brakującą wartość przy autouzupełnianiu).

**Po (`ChildTicket.ts`, nowy plik):**

```typescript
export class ChildTicket {
  readonly kind = 'CHILD';
  readonly #basePrice: Money;

  constructor(basePrice: Money) {
    this.#basePrice = basePrice;
  }

  basePrice(): Money {
    return this.#basePrice;
  }
}
```

**Przed (`Ticket.ts`):**

```typescript
export type Ticket = StandardTicket | StudentTicket | SeniorTicket;
```

**Po (`Ticket.ts`):**

```typescript
export type Ticket = StandardTicket | StudentTicket | SeniorTicket | ChildTicket;
```

**Przed (`PriceCalculator.ts`):**

```typescript
discountPercent(ticket: Ticket): number {
  switch (ticket.kind) {
    case 'STANDARD': return 0;
    case 'STUDENT': return 25;
    case 'SENIOR': return 30;
    default: return assertNever(ticket);
  }
}
```

**Po (`PriceCalculator.ts`):**

```typescript
discountPercent(ticket: Ticket): number {
  switch (ticket.kind) {
    case 'STANDARD': return 0;
    case 'STUDENT': return 25;
    case 'SENIOR': return 30;
    case 'CHILD': return 40;
    default: return assertNever(ticket);
  }
}
```

**Uruchom:** test zielony: bilet dziecięcy z ceną bazową 25.00 kosztuje 15.00.
**Co powiedzieć:** to jest cała wartość zamkniętej unii: nowy wariant zamienia ciche błędy w błędy kompilacji. Ale tylko przy przebudowie - test `oldExhaustiveSwitchThrowsMatchExceptionForNewVariant` woła kalkulator ze step2 (jak osobno zbudowany pakiet) z biletem ze step3 i dostaje `Error: Unexpected value`. Test `newVariantBreaksCompilationOfExhaustiveSwitch` pokazuje obie strony: ten sam kalkulator przeciw nowej unii to TS2345, a z `default: return 0` - zero błędów.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s13 2 3`

### Rozwiązanie i uzasadnienie

Unia dyskryminowana + wyczerpujący `switch` z `assertNever`. Wariant dodany w źródle jest obsłużony, bo inaczej `npm run typecheck` (i build) się nie uda.

### Pułapki

- `default` z wynikiem w `switch` po unii wyłącza sprawdzanie wyczerpania - wracamy do cichego błędu.
- Vitest i transpilacja bez sprawdzania typów (esbuild, `ts-node --transpile-only`) nie widzą braku `case` - zamknięcie działa tylko, jeśli `tsc --noEmit` jest częścią pipeline'u.
- Klasa wariantu bez pola `#` jest strukturalna: obcy obiekt z `kind: 'STUDENT'` i `basePrice()` przejdzie jako `StudentTicket`. Zamknięcie unii zależy od nominalności wariantów.
- Nowy wariant nie łamie starego zbudowanego kodu przy imporcie, ale stare `switch`e dojdą do `assertNever` w czasie działania - dotyczy wtyczek i pakietów budowanych osobno.

### Pytanie do sali

Kiedy otwarta hierarchia jest lepsza niż zamknięta unia? Kto w waszym systemie dopisuje implementacje spoza repozytorium?

## Scena s14. Współdzielenie implementacji a podtypowanie

**Temat ze slajdów:** 5. Dziedziczenie to obietnica, a nie sposób na wspólny kod; 5.7. Kompozycja: co się przy tym zmienia
**Katalog:** `typescript/src/workshop/m5/s14_reuse` · **Test:** `scripts/warsztat.sh --lang ts test m5/s14` (`typescript/test/workshop/m5/s14_reuse/`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `CorporateAccount` dziedziczy po `LoyaltyAccount` tylko po to, by nie pisać drugi raz naliczania punktów, i blokuje wyjątkiem wymianę punktów na bilet. Wydzielamy logikę punktów do `PointsLedger`, zrywamy dziedziczenie, a raportowi dajemy wspólną rolę `PointsHolder`.

**Zasada:** Wspólny kod uzasadnia współpracownika, a dziedziczenie dopiero wspólny kontrakt. Podtyp musi móc wystąpić wszędzie tam, gdzie nadtyp, więc override rzucający `UnsupportedOperationError` to podręcznikowy sygnał złamanej substytucji. Zgodna sygnatura nie dowodzi zastępowalności.

**Efekt:** Implementację współdzieli kompozycja, a kontrakt - interfejs, więc operacji, której nie da się wykonać, po prostu nie ma. Klienci, którzy przyjmowali `LoyaltyAccount` i dostawali konto firmowe, przestaną się kompilować i każdego trzeba przejrzeć.

**Różnica względem Javy:** naliczanie punktów to `amount.dividedToIntegerBy(10).toNumber()` (odpowiednik `divideToIntegralValue(TEN).intValue()`). Test zamiast `isAssignableFrom` sprawdza `instanceof LoyaltyAccount` (false) i przypisanie `const holder: PointsHolder = corporate` (interfejs znika w czasie działania, więc to sprawdza kompilator), a brak metody - `'redeemFreeTicket' in corporate`. Typowanie w TS jest strukturalne, ale klienci `LoyaltyAccount` i tak przestaną przyjmować `CorporateAccount` po kroku 2: brakuje `redeemFreeTicket`, a pola `#` czynią klasę nominalną.

### Co widzimy

`CorporateAccount extends LoyaltyAccount` tylko po to, by nie pisać drugi raz naliczania punktów (1 pkt za pełne 10.00). Firma zbiera punkty do rocznego rabatu i nie wymienia ich na bilety, więc odziedziczoną operację blokuje wyjątkiem.

```typescript
override redeemFreeTicket(): boolean {
  throw new UnsupportedOperationError('konto firmowe nie wymienia punktów na bilety');
}
```

Zgodna sygnatura nie dowodzi zastępowalności: każdy klient `LoyaltyAccount` może dostać ten obiekt i wybuchnąć.

### Krok 1: Extract Delegate - współdzielona implementacja

**Zmiany:**

1. Z klasy `LoyaltyAccount` wydzielamy klasę `PointsLedger`, która przechowuje liczbę punktów (Extract Delegate, ręcznie, bo VS Code nie ma tej refaktoryzacji). Przechodzi do niej pole `#points` i naliczanie punktów w `earn`.
2. Sprawdzenie salda i odjęcie punktów z `redeemFreeTicket()` trafia do metody `spend(amount)`. Liczba 100 jest teraz argumentem, więc `PointsLedger` nie wie nic o darmowych biletach.
3. `LoyaltyAccount` dostaje pole `#ledger` i przekazuje do niego wywołania `earn`, `redeemFreeTicket` i `points`. Publiczne metody klasy zostają takie same, dlatego `CorporateAccount` i `LoyaltyReport` się nie zmieniają.

**Po (`PointsLedger.ts`, nowy plik):**

```typescript
export class PointsLedger {
  #points = 0;

  earn(paidForTickets: Money): void {
    this.#points += paidForTickets.amount.dividedToIntegerBy(10).toNumber();
  }

  spend(amount: number): boolean {
    if (this.#points < amount) {
      return false;
    }
    this.#points -= amount;
    return true;
  }

  points(): number {
    return this.#points;
  }
}
```

**Przed (`LoyaltyAccount.ts`):**

```typescript
export class LoyaltyAccount {
  readonly #owner: string;
  #points = 0;

  constructor(owner: string) {
    this.#owner = owner;
  }

  earn(paidForTickets: Money): void {
    this.#points += paidForTickets.amount.dividedToIntegerBy(10).toNumber();
  }

  redeemFreeTicket(): boolean {
    if (this.#points < 100) {
      return false;
    }
    this.#points -= 100;
    return true;
  }

  owner(): string {
    return this.#owner;
  }

  points(): number {
    return this.#points;
  }
}
```

**Po (`LoyaltyAccount.ts`):**

```typescript
export class LoyaltyAccount {
  readonly #owner: string;
  readonly #ledger = new PointsLedger();

  constructor(owner: string) {
    this.#owner = owner;
  }

  earn(paidForTickets: Money): void {
    this.#ledger.earn(paidForTickets);
  }

  redeemFreeTicket(): boolean {
    return this.#ledger.spend(100);
  }

  owner(): string {
    return this.#owner;
  }

  points(): number {
    return this.#ledger.points();
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s14` - 12 testów zielonych.
**Co powiedzieć:** kod, który chcieliśmy współdzielić, ma teraz własną klasę. Reużycie nie wymaga już dziedziczenia - można go użyć z dowolnego miejsca.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s14 0 1`

### Krok 2: Konto firmowe przez kompozycję + rola dla raportu

**Zmiany:**

1. Tworzymy ręcznie plik `PointsHolder.ts` z interfejsem `PointsHolder` i metodami `owner()` oraz `points()`. To jedyna część kontraktu, która jest prawdziwa dla obu kont.
2. `CorporateAccount` przestaje dziedziczyć po `LoyaltyAccount` i implementuje `PointsHolder`. Dostaje własne pola `#company` i `#ledger` oraz metody `earn`, `owner` i `points`.
3. Metoda `redeemFreeTicket()` znika z `CorporateAccount`, więc nie ma już operacji, która tylko rzuca wyjątek.
4. `LoyaltyReport.line` przyjmuje `PointsHolder`, dzięki czemu raport obsługuje oba rodzaje kont. Inne miejsca, które przekazywały konto firmowe jako `LoyaltyAccount`, wskaże `npm run typecheck`.

**Po (`PointsHolder.ts`, nowy plik):**

```typescript
export interface PointsHolder {
  owner(): string;

  points(): number;
}
```

**Przed (`CorporateAccount.ts`):**

```typescript
export class CorporateAccount extends LoyaltyAccount {
  constructor(company: string) {
    super(company);
  }

  override redeemFreeTicket(): boolean {
    throw new UnsupportedOperationError('konto firmowe nie wymienia punktów na bilety');
  }
}
```

**Po (`CorporateAccount.ts`):**

```typescript
export class CorporateAccount implements PointsHolder {
  readonly #company: string;
  readonly #ledger = new PointsLedger();

  constructor(company: string) {
    this.#company = company;
  }

  earn(paidForTickets: Money): void {
    this.#ledger.earn(paidForTickets);
  }

  owner(): string {
    return this.#company;
  }

  points(): number {
    return this.#ledger.points();
  }
}
```

**Przed (`LoyaltyAccount.ts`):**

```typescript
export class LoyaltyAccount {
```

**Po (`LoyaltyAccount.ts`):**

```typescript
export class LoyaltyAccount implements PointsHolder {
```

**Przed (`LoyaltyReport.ts`):**

```typescript
line(account: LoyaltyAccount): string {
  return account.owner() + ': ' + account.points() + ' pkt';
}
```

**Po (`LoyaltyReport.ts`):**

```typescript
line(account: PointsHolder): string {
  return account.owner() + ': ' + account.points() + ' pkt';
}
```

(w klasie `LoyaltyAccount` zmienia się tylko nagłówek)

**Uruchom:** test zielony. `S14SolutionTest` sprawdza, że `CorporateAccount` nie jest `instanceof LoyaltyAccount`, przypisuje się do `PointsHolder` i nie ma `redeemFreeTicket`.
**Co powiedzieć:** wspólny kontrakt (właściciel i saldo) jest prawdziwy dla obu kont, więc tu podtypowanie jest uczciwe. Operacji, której nie da się wykonać, po prostu nie ma - nie trzeba jej blokować.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s14 1 2`

### Rozwiązanie i uzasadnienie

Implementację współdzieli `PointsLedger` (kompozycja), kontrakt - `PointsHolder` (interfejs). Dziedziczenia po klasie nie ma już w tej scenie, bo nie było potrzebne.

### Pułapki

- `UnsupportedOperationError` w override to podręcznikowy sygnał złamanej substytucji (tak samo `ReadOnlyAccount.withdraw`).
- Klienci, którzy przyjmowali `LoyaltyAccount` i dostawali konto firmowe, przestaną się kompilować - dobrze, każdy z nich trzeba przejrzeć. Uwaga na klientów w czystym JS albo z `any`: ci się nie wywrócą przy kompilacji, tylko przy wywołaniu `redeemFreeTicket` (`TypeError`).
- Wydzielony współpracownik nie powinien wiedzieć, kto go używa (żadnych `if (owner instanceof ...)`).

### Pytanie do sali

Pytania ze slajdów o hierarchii jako części zachowania: czy te klasy mają ten sam kod, czy są wariantami jednego pojęcia? Jaka jest odpowiedź dla każdej pary w tej scenie?

## Scena s15. Zgodność zbudowanego kodu, refleksja i metadane

**Temat ze slajdów:** 5. Hierarchia bywa formatem danych i publicznym API
**Katalog:** `typescript/src/workshop/m5/s15_compatibility` · **Test:** `scripts/warsztat.sh --lang ts test m5/s15` (`typescript/test/workshop/m5/s15_compatibility/`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** Biblioteka kasowa ma eksporter szukający metod oznaczonych kolumną `cena` tylko na prototypie klasy obiektu i API używane przez już zbudowane wtyczki partnerów. Zabezpieczamy "refleksję", wciągamy `price()` do bazy, uogólniamy `quoteStudent(StudentTicket)` do `quote(Ticket)` i przywracamy starą nazwę przestarzałą metodą delegującą.

**Zasada:** Zgodność ma kilka warstw: zachowanie, źródło, już zbudowany kod, refleksja, serializacja i integracje - i każda wymaga osobnego sprawdzenia. Pull Up jest zgodny dla wywołań (JS szuka metody w łańcuchu prototypów), ale zmienia klasę deklarującą widoczną dla przeglądu prototypów, a zmiana nazwy metody łamie każdy zbudowany kod, który jej używa. Pełny build sprawdza tylko kod, który budujemy sami.

**Efekt:** Eksport działa po przesunięciu metody, `quote` przyjmuje każdy bilet, a stare wtyczki działają dzięki przestarzałej metodzie delegującej. Przestarzała metoda zostaje na okres przejściowy, a jej usunięcie to osobna, zapowiedziana zmiana łamiąca.

**Różnica względem Javy:** warstwy zgodności przeniesione na świat JS/TS: "binaria" to już zbudowany JavaScript wtyczki partnera (plik `typescript/test/workshop/m5/s15_compatibility/plugin/Plugin.js` z `Plugin.d.ts`, jak w pakiecie npm), który dostaje klasy API z zewnątrz (odpowiednik podmiany JAR-a); "źródło" to przebudowa wtyczki kompilatorem TS w pamięci. Adnotacja `@Column("cena")`: dekoratory TC39 nie działają jeszcze w całym łańcuchu narzędzi (Node 22, vitest), więc stabilny kontrakt sceny `Column.ts` przypina metadane do obiektu funkcji, a klasa oznacza metodę w bloku statycznym `static { column(this.prototype.price, 'cena'); }` - metadane należą do klasy, która metodę deklaruje, jak adnotacja metody w Javie. `getDeclaredMethods()` to własne nazwy prototypu obiektu, `getMethods()` - cały łańcuch prototypów. W JS metoda jest identyfikowana wyłącznie **nazwą** (brak deskryptorów z typami), więc przeciążenie `quote(StudentTicket)` to w starcie `quoteStudent(ticket: StudentTicket)`, a Generalize Parameter Type w kroku 3 daje `quote(ticket: Ticket)` - stara nazwa znika. Inny wynik niż w Javie: krok 3 w Javie jest zgodny źródłowo, w TS stare źródło wtyczki NIE przebuduje się ze step3 (TS2339) - stąd test `generalizedParameterIsSourceCompatibleOnlyAfterRename`.

### Co widzimy

Biblioteka kasowa: `StandardTicket` i `StudentTicket` deklarują własne `price()` oznaczone kolumną `cena`. `TicketExporter` szuka kolumn tylko wśród własnych nazw prototypu obiektu. `BoxOfficeApi.quoteStudent(StudentTicket)` jest używane przez **zbudowane** wtyczki partnerów. Ta scena jest nietypowa: główną demonstracją jest `S15SolutionTest`, który uruchamia gotowy `Plugin.js` z klasami API z różnych kroków (jak podmiana pakietu biblioteki na serwerze) i przebudowuje źródło wtyczki kompilatorem TS przeciw wybranej wersji API.

```typescript
// Tylko metody zadeklarowane w klasie runtime (odpowiednik getDeclaredMethods()).
static #candidates(ticket: Ticket): Array<[string, unknown]> {
  const prototype: object = Object.getPrototypeOf(ticket);
  return Object.getOwnPropertyNames(prototype).map((name) => [name, Reflect.get(prototype, name)]);
}
```

### Krok 1: Przygotowanie refleksji przed ruchem w hierarchii

**Zmiany:**

1. W metodzie `TicketExporter.#candidates` zamieniamy odczyt jednego prototypu na pętlę po całym łańcuchu prototypów, aż do `Object.prototype`. Eksporter widzi teraz także metody odziedziczone.
2. Nazwa znaleziona najniżej w hierarchii zasłania tę samą nazwę wyżej. Działa to tak samo jak nadpisanie metody.
3. Wynik eksportu się nie zmienia, bo `price()` jest jeszcze w podklasach. Przygotowujemy eksporter na krok 2, w którym ta metoda przejdzie do klasy bazowej.

**Przed (`TicketExporter.ts`):**

```typescript
// Tylko metody zadeklarowane w klasie runtime (odpowiednik getDeclaredMethods()).
static #candidates(ticket: Ticket): Array<[string, unknown]> {
  const prototype: object = Object.getPrototypeOf(ticket);
  return Object.getOwnPropertyNames(prototype).map((name) => [name, Reflect.get(prototype, name)]);
}
```

**Po (`TicketExporter.ts`):**

```typescript
// Metody klasy runtime i odziedziczone - cały łańcuch prototypów (odpowiednik getMethods()).
// Nazwa znaleziona najniżej w hierarchii zasłania tę samą nazwę wyżej, jak nadpisanie.
static #candidates(ticket: Ticket): Array<[string, unknown]> {
  const found = new Map<string, unknown>();
  for (let prototype: object | null = Object.getPrototypeOf(ticket);
    prototype !== null && prototype !== Object.prototype;
    prototype = Object.getPrototypeOf(prototype)) {
    for (const name of Object.getOwnPropertyNames(prototype)) {
      if (!found.has(name)) {
        found.set(name, Reflect.get(prototype, name));
      }
    }
  }
  return [...found];
}
```

(metody `export` i `#read` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s15` - 20 testów zielonych.
**Co powiedzieć:** kod szukający metod po nazwie albo metadanych to ukryty kontrakt na klasę deklarującą. Zabezpieczamy go przed ruchem, a nie po awarii.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s15 0 1`

### Krok 2: Pull Up price() z metadanymi kolumny

**Zmiany:**

1. Ciała `price()` w `StandardTicket` i `StudentTicket` są różne, więc najpierw wydzielamy z nich procent zniżki do metody `discountPercent()` (Extract to method, ⌃⇧R).
2. Metodę `price()` przenosimy ręcznie do klasy `Ticket` razem z blokiem statycznym, który oznacza ją kolumną `cena`. Bez tego bloku kolumna po cichu zniknęłaby z eksportu. W Javie `price()` dostaje też `final`, ale TypeScript nie ma takiego słowa.
3. `discountPercent()` zostaje w `Ticket` metodą abstrakcyjną. `StandardTicket` zwraca w niej 0, a `StudentTicket` 25.

**Przed (`StandardTicket.ts`):**

```typescript
static {
  column(this.prototype.price, 'cena');
}

price(): Money {
  return this.basePrice();
}
```

**Przed (`StudentTicket.ts`):**

```typescript
static {
  column(this.prototype.price, 'cena');
}

price(): Money {
  return this.basePrice().minus(this.basePrice().percent(25));
}
```

**Po (`Ticket.ts`, nowe składowe):**

```typescript
static {
  column(this.prototype.price, 'cena');
}

price(): Money {
  return this.#basePrice.minus(this.#basePrice.percent(this.discountPercent()));
}

protected abstract discountPercent(): number;
```

**Po (`StandardTicket.ts`):**

```typescript
protected override discountPercent(): number {
  return 0;
}
```

**Po (`StudentTicket.ts`):**

```typescript
protected override discountPercent(): number {
  return 25;
}
```

(konstruktory, pola i pozostałe metody bez zmian)

**Uruchom:** test zielony. `pullUpIsBinaryCompatibleForCallers`: wtyczka zbudowana przeciw step1 działa z API ze step2 (JS znajduje `studentTicket.price()` w prototypie `Ticket`). `pullUpHidesAnnotatedMethodFromDeclaredMethodsLookup`: prototyp `StudentTicket` nie ma już metody z kolumną - eksporter ze start by ją zgubił.
**Co powiedzieć:** zgodność dla wywołań nie oznacza zgodności "refleksyjnej". Metadane przypięte do metody idą razem z nią do klasy, która ją deklaruje - kto szuka ich na podklasie, nic nie znajdzie. Blok statyczny zapomniany w podklasie przy Pull Up to cicha utrata kolumny w eksporcie.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s15 1 2`

### Krok 3: Generalize Parameter Type - zmiana łamiąca zbudowany kod

**Zmiany:**

1. W klasie `BoxOfficeApi` zmieniamy nazwę metody `quoteStudent` na `quote` (Rename Symbol, F2), a typ parametru ręcznie ze `StudentTicket` na `Ticket`. API wyceni teraz każdy bilet, nie tylko studencki.
2. W repozytorium wszystko się kompiluje, bo Rename Symbol poprawił wywołania. Wtyczki partnerów zbudowane wcześniej nadal wołają metodę o starej nazwie, której już nie ma.

**Przed (`BoxOfficeApi.ts`):**

```typescript
quoteStudent(ticket: StudentTicket): Money {
  return ticket.price();
}
```

**Po (`BoxOfficeApi.ts`):**

```typescript
quote(ticket: Ticket): Money {
  return ticket.price();
}
```

**Uruchom:** test zielony. `generalizedParameterBreaksOldBinary`: zbudowana wtyczka dostaje `TypeError: ... quoteStudent is not a function` (odpowiednik `NoSuchMethodError`). `generalizedParameterIsSourceCompatibleOnlyAfterRename`: stare źródło wtyczki przeciw step3 daje TS2339, a przepisane na `quote(...)` - zero błędów. Wariant `start` w `S15EquivalenceTest` woła API przez pomocnika `quoteStudentOf` (`quoteStudent`, a gdy go nie ma - `quote`), więc krok na żywo go nie psuje.
**Co powiedzieć:** w Javie ten krok był zgodny źródłowo i łamał tylko binaria. W TS nazwa jest całym "deskryptorem", więc pęka też źródło - build w repozytorium to wykryje, ale nie przebuduje cudzych wtyczek. Dopowiedz: samo uogólnienie typu parametru **przy tej samej nazwie** byłoby w TS zgodne na wszystkich warstwach (typy są wymazywane) - niebezpieczne są zmiany nazw i kształtu.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s15 2 3`

### Krok 4: Przestarzała metoda delegująca

**Zmiany:**

1. Do `BoxOfficeApi` wraca metoda `quoteStudent(ticket: StudentTicket)`. Zbudowane wtyczki znów znajdują nazwę, której szukają.
2. Oznaczamy ją w komentarzu JSDoc jako `@deprecated`, żeby edytor pokazywał autorom wtyczek, że mają przejść na `quote`.
3. Jej ciało tylko przekazuje wywołanie do `this.quote(ticket)`, więc cena jest liczona w jednym miejscu.

**Przed (`BoxOfficeApi.ts`):**

```typescript
quote(ticket: Ticket): Money {
  return ticket.price();
}
```

**Po (`BoxOfficeApi.ts`):**

```typescript
quote(ticket: Ticket): Money {
  return ticket.price();
}

/**
 * Zgodność ze zbudowanymi wtyczkami 1.x.
 * @deprecated od 2.0 - użyj quote(ticket).
 */
quoteStudent(ticket: StudentTicket): Money {
  return this.quote(ticket);
}
```

**Uruchom:** test zielony. `delegatingOverloadRestoresBinaryCompatibility`: stara wtyczka działa z API ze step4, a jej źródło znów się przebudowuje.
**Co powiedzieć:** stara nazwa zostaje na okres przejściowy, a usunięcie to osobna, zapowiedziana zmiana łamiąca. VS Code przekreśla wywołania `quoteStudent`, więc nowi klienci widzą, że mają przejść na `quote` - ale nowy kod z typem `StudentTicket` może nadal odruchowo sięgać po wariant z nazwą "po typie" (scena s09).
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s15 3 4`

### Rozwiązanie i uzasadnienie

Eksporter odporny na przesunięcia metod, `price()` w bazie, API przyjmujące `Ticket` z przejściową metodą o starej nazwie. Każda warstwa zgodności jest sprawdzona osobnym testem.

### Pułapki

- Zgodność zbudowanego kodu nie dowodzi zgodności źródłowej ani zachowania - i odwrotnie.
- Push Down, zmiana nazwy metody, usunięcie klasy albo eksportu - łamią zbudowany kod. Pull Up, dodanie metody, zmiana samego typu parametru - zwykle nie (ale zawężenie typu wyniku czy parametru łamie klientów przy przebudowie).
- Klasa deklarująca metodę, własne nazwy prototypu i metadane przypięte do metod zmieniają się przy każdym ruchu członka.
- Narzędzia porównujące publiczne API pakietu (np. API Extractor, `are-the-types-wrong`, porównanie plików `.d.ts` w CI) sprawdzają zgodność automatycznie; zgodności już zbudowanego JS pilnuje dopiero test uruchamiający stare wtyczki.

### Pytanie do sali

Którą warstwę zgodności z tabeli na slajdzie o warstwach zgodności sprawdza wasz obecny pipeline, a której nie sprawdza żadna automatyzacja?

## Scena s16. Serializacja i proxy - hierarchia jako format danych

**Temat ze slajdów:** 5. Hierarchia bywa formatem danych i publicznym API
**Katalog:** `typescript/src/workshop/m5/s16_serializationproxy` · **Test:** `scripts/warsztat.sh --lang ts test m5/s16` (`typescript/test/workshop/m5/s16_serializationproxy/`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Wydzielenie nadklasy z polami tytułu i miejsca w zapisywanym do JSON `StudentTicket` zmienia nazwy pól, więc stare dane czytają się bez wyjątku, ale z `undefined` w tych polach. Wprowadzamy proxy serializacji (`toJSON`/`fromJSON`) z wersją formatu, a dla serwisu cenowego z polem `#` wydzielamy interfejs, żeby dało się go opakować proxy.

**Zasada:** Domyślna serializacja obiektu zapisuje jego pola pod ich nazwami, więc struktura klasy (nazwy i miejsce pól) jest formatem danych, a brak wersji formatu nie przenosi stanu między starą a nową postacią. Proxy serializacji oddziela format od struktury klas. Opakowanie serwisu (audyt, cache, transakcje) wymaga roli, a nie konkretnej klasy - klasa z polami `#` nie przyjmie ani obiektu delegującego, ani przezroczystego `Proxy`.

**Efekt:** Przyszłe Pull Up i Push Down nie zmienią postaci JSON, a proxy audytowe działa bez rezygnacji z pól `#`. Zachowanie świadomie się zmienia: stare dane są odrzucane głośno zamiast czytane z utratą pól, a ich migracja to osobne zadanie.

**Różnica względem Javy:** JS nie ma serializacji obiektów z segmentem na każdy poziom hierarchii ani `serialVersionUID`. Formatem danych jest JSON, a `JSON.stringify` zapisuje **własne** pola obiektu pod ich nazwami (pola `#` pomija): hierarchia jako taka do JSON nie trafia, ale nazwy i miejsce pól - tak. Stabilny kontrakt sceny `SessionStore.ts` gra rolę `ObjectOutputStream`/`ObjectInputStream`: `save(value)` zapisuje `{type, data}` (data przez `toJSON()`, jeśli klasa go ma - odpowiednik `writeReplace`), `load(json, ...types)` używa statycznego `fromJSON` klasy (odpowiednik `readResolve`) albo odtwarza obiekt **bez konstruktora** (`Object.create` + kopiowanie pól po nazwach, z pominięciem kluczy będących nazwami metod) - jak domyślna deserializacja Javy. `InvalidClassError` to odpowiednik `InvalidClassException`, a "plik `.ser` z v1" to stała JSON w teście. Pola startu są prywatne tylko dla TS (`private readonly title`), bo pola `#` nie trafiłyby do JSON. Krok 3: w JS `Proxy` opakuje każdy obiekt i nie ma `final`, więc pułapka startu to pole prywatne ES `#studentDiscountPercent` w `TicketPricing` (odpowiednik `final` dodanego "dla bezpieczeństwa"); test `jdkProxyCannotWrapFinalClassWithoutInterface` nazywa się w porcie `proxyCannotWrapClassWithPrivateFieldsWithoutInterface`.

### Co widzimy

`StudentTicket` z polami `title`, `seat`, `studentId` (prywatnymi tylko dla kompilatora TS) zapisywany przez `SessionStore` - sesja, cache, kolejka. Postać JSON to nazwy pól obiektu. `TicketPricing` to klasa z polem `#studentDiscountPercent` i bez interfejsu. Scena nietypowa: główną demonstracją jest `S16SolutionTest` z "danymi z v1" zamrożonymi jako stała (bilet zapisany przez klasę ze start):

```typescript
const SAVED_BY_V1 = '{"type":"StudentTicket","data":{"title":"Amator","seat":"F3","studentId":"S-123"}}';
```

```typescript
export class TicketPricing {
  readonly #studentDiscountPercent = 25;

  studentPrice(basePrice: Money): Money { ... }
}
```

### Krok 1: Extract Superclass + Pull Up Field - ciche zgubienie danych

**Zmiany:**

1. Tworzymy ręcznie abstrakcyjną nadklasę `Ticket` (Extract Superclass; VS Code nie ma tej refaktoryzacji). Przechodzą do niej tytuł i miejsce oraz nowe metody `title()` i `seat()`.
2. Pola w `Ticket` nazywają się `_title` i `_seat`, bo TypeScript nie pozwala, by pole i metoda miały tę samą nazwę (TS2300). Zmiana nazw pól zmienia też klucze w zapisanym JSON.
3. `StudentTicket` dziedziczy po `Ticket`, przekazuje tytuł i miejsce przez `super(title, seat)`, a w `describe()` czyta je metodami. Własne pozostaje mu tylko pole `studentId`.

**Przed (`StudentTicket.ts`):**

```typescript
export class StudentTicket {
  private readonly title: string;
  private readonly seat: string;
  private readonly studentId: string;

  constructor(title: string, seat: string, studentId: string) {
    this.title = title;
    this.seat = seat;
    this.studentId = studentId;
  }

  describe(): string {
    return this.title + ' ' + this.seat + ' (legitymacja ' + this.studentId + ')';
  }
}
```

**Po (`Ticket.ts`, nowy plik):**

```typescript
export abstract class Ticket {
  private readonly _title: string;
  private readonly _seat: string;

  protected constructor(title: string, seat: string) {
    this._title = title;
    this._seat = seat;
  }

  title(): string {
    return this._title;
  }

  seat(): string {
    return this._seat;
  }
}
```

**Po (`StudentTicket.ts`):**

```typescript
export class StudentTicket extends Ticket {
  private readonly studentId: string;

  constructor(title: string, seat: string, studentId: string) {
    super(title, seat);
    this.studentId = studentId;
  }

  describe(): string {
    return this.title() + ' ' + this.seat() + ' (legitymacja ' + this.studentId + ')';
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m5/s16` - 13 testów zielonych. `pulledUpFieldsAreSilentlyLostWhenReadingOldData`: stare dane odczytane przez step1 dają `'undefined undefined (legitymacja S-123)'`. Bez wyjątku.
**Co powiedzieć:** zmienił się format - klucze `title` i `seat` ze starych danych trafiają teraz na nazwy metod i są pomijane, a `_title` i `_seat` zostają `undefined`. Nic w danych nie mówi o wersji formatu, więc nikt nie rzuca wyjątku - to najgorsza możliwa kombinacja (w Javie ten sam efekt daje stały `serialVersionUID`: `null null ...`).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s16 0 1`

### Krok 2: Serialization Proxy

**Zmiany:**

1. W pliku `StudentTicket.ts` dodajemy interfejs `SerializedForm`, który opisuje płaską postać zapisu: numer wersji `v`, tytuł, miejsce i numer legitymacji. Całą zmianę robimy ręcznie.
2. Metoda `toJSON()` zwraca tę postać z `v` równym 2. `JSON.stringify` wywołuje ją sam, więc do zapisu nie trafiają już pola klas.
3. Statyczna metoda `fromJSON(data)` sprawdza numer wersji i tworzy bilet przez publiczny konstruktor. Dla innej wersji rzuca `InvalidClassError`.
4. Pola klas nie są już częścią formatu, dlatego zamieniamy je na prywatne pola `#title`, `#seat` i `#studentId`.

**Przed (`Ticket.ts`):**

```typescript
export abstract class Ticket {
  private readonly _title: string;
  private readonly _seat: string;

  protected constructor(title: string, seat: string) {
    this._title = title;
    this._seat = seat;
  }
```

**Po (`Ticket.ts`):**

```typescript
export abstract class Ticket {
  readonly #title: string;
  readonly #seat: string;

  protected constructor(title: string, seat: string) {
    this.#title = title;
    this.#seat = seat;
  }
```

**Przed (`StudentTicket.ts`):**

```typescript
export class StudentTicket extends Ticket {
  private readonly studentId: string;

  constructor(title: string, seat: string, studentId: string) {
    super(title, seat);
    this.studentId = studentId;
  }

  describe(): string {
    return this.title() + ' ' + this.seat() + ' (legitymacja ' + this.studentId + ')';
  }
```

**Po (`StudentTicket.ts`):**

```typescript
interface SerializedForm {
  readonly v: number;
  readonly title: string;
  readonly seat: string;
  readonly studentId: string;
}

export class StudentTicket extends Ticket {
  static readonly #SERIAL_VERSION = 2;

  readonly #studentId: string;

  constructor(title: string, seat: string, studentId: string) {
    super(title, seat);
    this.#studentId = studentId;
  }

  /** Odpowiednik readResolve: odczyt tylko przez postać serializowaną i publiczny konstruktor. */
  static fromJSON(data: unknown): StudentTicket {
    const form = data as Partial<SerializedForm>;
    if (form.v !== StudentTicket.#SERIAL_VERSION) {
      throw new InvalidClassError(`StudentTicket: nieobsługiwana wersja formatu ${String(form.v)}`);
    }
    return new StudentTicket(String(form.title), String(form.seat), String(form.studentId));
  }

  describe(): string {
    return this.title() + ' ' + this.seat() + ' (legitymacja ' + this.#studentId + ')';
  }

  /** Odpowiednik writeReplace: do JSON trafia płaska postać, a nie pola klas. */
  toJSON(): SerializedForm {
    return { v: StudentTicket.#SERIAL_VERSION, title: this.title(), seat: this.seat(), studentId: this.#studentId };
  }
```

(metody `title()` i `seat()` w klasie `Ticket` zwracają teraz pola `#title` i `#seat`)

**Uruchom:** test zielony. `serializationProxyRejectsOldDataLoudly`: stare dane odrzucone `InvalidClassError`. `serializationProxyWritesFlatFormIndependentOfHierarchy`: w JSON są dokładnie klucze `v`, `title`, `seat`, `studentId`, bez `_title`.
**Co powiedzieć:** hierarchia klasy przestaje być formatem danych - przyszłe ruchy Pull Up i Push Down nie zmienią JSON. Wersja `v: 2` to świadoma deklaracja nowego formatu: zamiast cichej utraty danych dostajemy głośny błąd. Migracja starych danych to osobne zadanie (czytnik v1 w `fromJSON` albo konwersja offline). Odpowiednik `readObject` rzucającego `InvalidObjectException` jest zbędny: `SessionStore` zawsze używa `fromJSON`, gdy klasa go ma.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s16 1 2`

### Krok 3: Extract Interface dla proxy

**Zmiany:**

1. Tworzymy ręcznie plik `Pricing.ts` z interfejsem `Pricing` i metodą `studentPrice`.
2. `TicketPricing` implementuje `Pricing`, a jej prywatne pole `#studentDiscountPercent` może zostać.
3. Klienci i kontener DI mają od teraz zależeć od `Pricing`. Obiekt opakowujący musi wtedy spełnić tylko interfejs, a nie udawać klasę z prywatnym polem.

**Po (`Pricing.ts`, nowy plik):**

```typescript
export interface Pricing {
  studentPrice(basePrice: Money): Money;
}
```

**Przed (`TicketPricing.ts`):**

```typescript
export class TicketPricing {
  readonly #studentDiscountPercent = 25;

  studentPrice(basePrice: Money): Money {
    return basePrice.minus(basePrice.percent(this.#studentDiscountPercent));
  }
}
```

**Po (`TicketPricing.ts`):**

```typescript
export class TicketPricing implements Pricing {
  readonly #studentDiscountPercent = 25;

  studentPrice(basePrice: Money): Money {
    return basePrice.minus(basePrice.percent(this.#studentDiscountPercent));
  }
}
```

(klasy `Ticket` i `StudentTicket` bez zmian)

**Uruchom:** test zielony. `proxyCannotWrapClassWithPrivateFieldsWithoutInterface`: obiekt delegujący nie typuje się jako `TicketPricing` (TS2741 - brakuje pola `#studentDiscountPercent`, sprawdzane kompilacją w pamięci), a przezroczysty `new Proxy(pricing, {})` rzuca `TypeError`, bo metoda wołana przez proxy ma `this = proxy`, które nie ma pola `#`. `extractedInterfaceAllowsDynamicProxy`: proxy audytowe typowane jako `Pricing` woła metody na prawdziwym obiekcie i liczy wywołania.
**Co powiedzieć:** pole `#` czyni klasę nominalną i zamyka ją przed opakowaniem - tak jak `final` w Javie zamyka ją przed proxy klasowym (CGLIB/ByteBuddy). Rola pozwala opakować serwis bez dotykania jego pól. W świecie TS to samo dotyczy kontenerów DI i bibliotek AOP/ORM opartych na `Proxy` (np. lazy loading w ORM, obserwowalny stan w bibliotekach UI).
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m5/s16 2 3`

### Rozwiązanie i uzasadnienie

Zapisywana postać to płaski obiekt z wersją, niezależny od hierarchii. Serwis ma interfejs roli, który kontener DI może opakować bez dziedziczenia.

### Pułapki

- Pola `#` dodane "dla bezpieczeństwa" przy refaktoryzacji potrafią wyłączyć audyt, cache i lazy loading oparte na `Proxy` - a przy serializacji po cichu wypadają z JSON.
- Self-invocation: `this.innaMetoda()` wewnątrz serwisu omija proxy (także po Extract Interface).
- Hierarchia encji w ORM (TypeORM, MikroORM) to migracja modelu: strategia dziedziczenia, dyskryminator, tabele, zapytania polimorficzne. Test z prawdziwą bazą: zapis, wyczyszczenie kontekstu, ponowny odczyt.
- DI po Extract Interface: interfejs znika w czasie działania, więc kontener potrzebuje tokenu; dwie implementacje tej samej roli pod jednym tokenem to niejednoznaczne wstrzykiwanie - uruchom kontener w teście.

### Pytanie do sali

Gdzie wasz system trzyma obiekty zapisane jako JSON z pól klas (sesje, cache, kolejki, `localStorage`)? Czy macie choć jeden zapis z poprzedniej wersji w testach?

## Proponowana kolejność pokazu

**Ścieżka krótka (~80 min)** - rdzeń katalogu refaktoryzacji plus dwie najgroźniejsze pułapki:

1. s01 Pull Up Method (12 min)
2. s03 Push Down i asymetria (12 min)
3. s04 Extract Superclass (15 min)
4. s06 Extract Interface i wspólne zachowanie roli (12 min)
5. s08 Kompozycja i self-use (12 min)
6. s09 Wybór wariantu po typie deklarowanym po Extract Superclass (10 min)
7. s15 tylko kroki 3-4 z `scripts/warsztat.sh --lang ts jump m5/s15 2` (7 min)

**Ścieżka pełna (~3 h 10 min, z przerwą)** - według agendy slajdów:

1. Semantyka języka (TS/JS): s09, s10, s11, s12, s13 (~48 min)
2. Pull Up / Push Down: s01, s02, s03 (~34 min)
3. Ekstrakcje: s04, s05, s06 (~42 min)
4. Collapse i kompozycja: s07, s14, s08 (~30 min)
5. Zgodność i integracje: s15, s16 (~27 min)

Jeśli brakuje czasu, sceny s02, s07 i s10 dobrze działają jako praca własna uczestników (treść zadań: katalog `zadania`, plik modułu 5).

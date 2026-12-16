# Moduł 8. Strategie i dobre praktyki - warsztat CineLegacy (TypeScript): przewodnik prowadzącego

Trzynaście małych scen pokazuje strategie z modułu 8 na kodzie kina CineLegacy: przyrostową wymianę implementacji (Branch by Abstraction, Strangler Fig, shadow), Boy Scout Rule, serię zmian gotowych do przeglądu, ADR i dokumentację żywą, bramki kompilatora i jakości, codemod na AST, wdrożenie etapowe oraz migrację danych expand and contract. Każda scena to katalog `start` (stan wyjściowy) i kompletne snapshoty `stepN` po każdym ruchu; test sceny (vitest) uruchamiasz po każdym kroku.

Kod portu TypeScript leży w `typescript/src/workshop/m8/sNN_.../{start,step1,...}`, testy w `typescript/test/workshop/m8/sNN_.../`. Rekordy zagnieżdżone z Javy (`VerificationReport.Agreement`, `BookingPlan.Charge`, `BookingTable.Row`, `Routing.Route`) są w porcie osobnymi klasami eksportowanymi z tego samego modułu, `sealed interface` to unia klas z polem `kind` i `assertNever` w `switch`, a `Optional<T>` to `T | undefined`. Największe adaptacje dotyczą scen narzędziowych: bramka kompilatora (s08) i codemod (s09) korzystają z API kompilatora TypeScript (pakiet `typescript-api`), a bramka jakości (s10) - z tego samego API i z zestawów przypadków testowych ładowanych jako moduły. Tam, gdzie scena odbiega od Javy, akapit **Różnica względem Javy** mówi, co i dlaczego wygląda inaczej.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh --lang ts list m8              # sceny i kroki modułu 8
scripts/warsztat.sh --lang ts test m8/s01          # testy jednej sceny
scripts/warsztat.sh --lang ts test m8              # wszystkie sceny modułu (237 testów)
scripts/warsztat.sh --lang ts diff m8/s03 1 2      # co zmienia krok 2 względem kroku 1 (0 = start)
scripts/warsztat.sh --lang ts diff m8/s03 1 2 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh --lang ts jump m8/s03 2        # start = step2, gdy trzeba przeskoczyć krok
scripts/warsztat.sh --lang ts next m8/s03          # następny krok do start + podsumowanie zmian
scripts/warsztat.sh next                           # kolejny krok tej samej sceny (język i scena zapamiętane)
scripts/warsztat.sh prev                           # krok wstecz
scripts/warsztat.sh status                         # który krok jest teraz w start
scripts/warsztat.sh --lang ts reset m8/s03         # przywraca start z repozytorium
```

- Zasada: **jeden krok - jeden test - jedno zdanie komentarza**. Zanim ruszysz kod, powiedz, jaki dowód da test po kroku.
- **Krok po kroku bez numerów:** `scripts/warsztat.sh --lang ts next m8/sNN` wstawia do `start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `start`. Skrypt pamięta język i ostatnią scenę, więc potem wystarczy samo `next`. Ręczne zmiany w `start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- W tym module część testów to nie tylko równoważność (`SNNEquivalenceTest`), ale też dowody strategii (`SNNSolutionTest`): raport rozbieżności, dziennik efektów ubocznych, wynik bramki, lista naruszeń ADR. Testy, które **dokumentują stan startowy** (np. "start wysyła dwa maile", "start narusza ADR"), zmienią kolor na czerwony, gdy wykonasz kroki na katalogu `start` - to znak, że start jest już naprawiony. Po pokazie: `scripts/warsztat.sh --lang ts reset m8/sNN`.
- Sceny s07, s08, s09, s10, s12 i s13 czytają pliki źródłowe sceny. Ścieżki są liczone względem modułu (`import.meta.url`, pomocnik testów `workshopDir(...)`), więc testy działają niezależnie od katalogu, z którego je uruchamiasz.
- **Test to nie kompilacja.** Vitest uruchamia kod bez sprawdzania typów. Tam, gdzie krok opiera się na kontroli kompilatora (usunięty plik, wyczerpujący `switch`), uruchom też `npm run typecheck` w katalogu `typescript` albo patrz na podkreślenia w VS Code.
- Sceny s08 i s10 celowo zawierają kod, którego nie przepuszcza ostrzejsza bramka (`start` w s08 i `sample/dirty` w s10) - to materiał dla bramek, nie niedoróbka. W s08 przelot w `switch` jest w buildzie projektu wyciszony `// @ts-expect-error`, a próbki s10 są wyłączone z typechecku projektu (`exclude` w `typescript/tsconfig.json`).
- Refaktoryzacje w VS Code: zaznaczenie i ⌃⇧R (Refactor...) daje Extract to method / Extract to function / Extract to constant, F2 to Rename Symbol, ⌘. (Quick Fix) m.in. Implement interface, a Move to a new file / Move to file przenosi deklaracje najwyższego poziomu. Change Signature, Safe Delete, Extract Interface ani Type Migration nie ma - te ruchy robimy ręcznie, a listę miejsc do poprawy daje `npm run typecheck` (albo Find All References ⇧⌥F12).

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Katalog | Czas |
| --- | --- | --- | --- | --- |
| s01 | 8.1. Gałąź w kodzie (Branch by Abstraction) | 4 | `m8/s01_branchbyabstraction` | ~15 min |
| s02 | 8.1. Figowiec dusiciel (Strangler Fig) | 4 | `m8/s02_stranglerfig` | ~12 min |
| s03 | 8.1. Weryfikacja w cieniu (Parallel Run) | 4 | `m8/s03_parallelrun` | ~15 min |
| s04 | 8.1. Weryfikacja w cieniu (Parallel Run) | 3 | `m8/s04_shadowlimits` | ~12 min |
| s05 | 8.2. Zasada harcerza (Boy Scout Rule) | 2 | `m8/s05_boyscout` | ~8 min |
| s06 | 8.3. Małe zestawy zmian: jedna intencja | 3 | `m8/s06_reviewableseries` | ~10 min |
| s07 | 8.4. Zapis decyzji (ADR) i dokumentacja, która nie kłamie | 2 | `m8/s07_adr` | ~10 min |
| s08 | 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka | 3 | `m8/s08_compilergate` | ~10 min |
| s09 | 8.5. Każde narzędzie dowodzi czegoś innego | 3 | `m8/s09_codemod` | ~15 min |
| s10 | 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka | 4 | `m8/s10_qualitygate` | ~12 min |
| s11 | 8.6. Wdrożenie etapowe to jawna polityka | 3 | `m8/s11_stagedrollout` | ~10 min |
| s12 | 8.6. Zmiana danych: rozszerz i zwęź (Expand and Contract) | 4 | `m8/s12_expandcontract` | ~15 min |
| s13 | 8.4. Zapis decyzji (ADR) i dokumentacja, która nie kłamie | 2 | `m8/s13_livingdocs` | ~8 min |

Katalogi są względne wobec `typescript/src/workshop/`.

## Scena s01. Branch by Abstraction na cenniku z CinemaManager

**Temat ze slajdów:** 8.1. Gałąź w kodzie (Branch by Abstraction)
**Katalog:** `typescript/src/workshop/m8/s01_branchbyabstraction` · **Test:** `scripts/warsztat.sh --lang ts test m8/s01`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `BookingService.confirm` ma wklejony stary cennik z `CinemaManager` (`number` jako kwota, kody formatu, typy "S"/"E"/"C") i nie ma szwu, przez który dałoby się go wymienić. Izolujemy stary cennik w osobnej klasie, chowamy go za abstrakcją `TicketPricing` zwracającą `Money`, dokładamy obok `ModernTicketPricing` z przełącznikiem, a na końcu usuwamy starą ścieżkę.

**Zasada:** Branch by Abstraction to "gałąź" zrobiona w kodzie, a nie w Git: stabilny kontrakt wewnątrz aplikacji, za nim stara i nowa implementacja, a każdy krok trafia od razu do głównej gałęzi. Wydzielenie abstrakcji i adaptera to jeszcze refaktoryzacja, a nowa implementacja i przełączenie to już migracja. Nie mylić ze Strangler Fig, który działa na granicy systemu, a nie wewnątrz aplikacji.

**Efekt:** `BookingService` zależy tylko od `TicketPricing` i liczy w `Money`, a starego cennika i przełącznika `PricingMode` już nie ma - migracja jest zamknięta. Do pilnowania zostaje moment zaokrąglenia: nowy kod zaokrągla każdy procent osobno, a legacy dopiero sumę.

**Różnica względem Javy:** TypeScript nie ma przeciążonych konstruktorów, więc trzy konstruktory Javy z kroku 3 (`BookingService()`, `BookingService(PricingMode)`, `BookingService(TicketPricing)`) to jeden parametr `PricingMode | TicketPricing` z wartością domyślną `PricingMode.LEGACY`. `PricingMode` jest wyliczeniem tekstowym (`LEGACY = 'LEGACY'`), a wybór implementacji robi `switch` z `assertNever` w metodzie `pricingFor` (TypeScript nie ma wyrażenia `switch`). Kwoty legacy to `number`, a odpowiednikiem `new Money(BigDecimal.valueOf(total))` jest `new Money(new Decimal(total))`.

### Co widzimy

`start/BookingService.ts` - metoda `confirm` to kopia cennika z `CinemaManager.book()`: kwoty w `number`, kody formatu `1/2/3`, typy biletu `'S'/'E'/'C'` i formatowanie potwierdzenia w jednej metodzie. Chcemy wymienić cennik na nową implementację, ale nie ma szwu, a długa gałąź w Git na czas przepisywania to antywzorzec.

```typescript
let sum = 0;
for (let i = 0; i < request.seats.length; i++) {
  let p = 0;
  const f = s.format;
  if (f === 1) {
    p = 25.00;
  } ...
}
if (request.seats.length >= 10) {
  sum = sum - sum * 0.10;
}
```

### Krok 1: Extract Method + Move - stary cennik w osobnej klasie

**Zmiany:**

1. Cały blok liczący cenę w `confirm`, od odczytu seansu do wyliczenia `total`, wydzielamy do metody `total`, która zwraca `number` (Extract to method, ⌃⇧R).
2. Metodę `total` przenosimy do nowej klasy `LegacyTicketPricing` w pliku `LegacyTicketPricing.ts`. Robimy to ręcznie, bo w VS Code "Move to a new file" działa tylko na deklaracjach najwyższego poziomu. Można też najpierw wydzielić funkcję na poziomie modułu (Extract to function in module scope), przenieść ją do pliku i tam opakować w klasę. Treści obliczeń nie zmieniamy ani o jeden znak.
3. `BookingService` dostaje pole `pricing` typu `LegacyTicketPricing`. Metoda `confirm` pyta je o kwotę i sama zajmuje się już tylko złożeniem tekstu potwierdzenia.

**Przed (`BookingService.ts`):**

```typescript
confirm(request: BookingRequest): string {
  const s = request.screening;
  let sum = 0;
  for (let i = 0; i < request.seats.length; i++) {
    let p = 0;
    const f = s.format;
    if (f === 1) {
      p = 25.00;
    } else if (f === 2) {
      p = 32.00;
    } else if (f === 3) {
      p = 40.00;
    }
    const type = request.types[i]!;
    if (type === 'S') {
      p = p - p * 0.25;
    } else if (type === 'E') {
      p = p - p * 0.30;
    } else if (type === 'C') {
      p = p - p * 0.40;
    }
    if (s.start.hour < 12) {
      p = p - 5;
    }
    if (Number.parseInt(request.seats[i]!.substring(1), 10) >= s.vipFromRow) {
      p = p + 10;
    }
    if (f === 2 && !request.ownGlasses) {
      p = p + 3;
    }
    sum = sum + p;
  }
  if (request.seats.length >= 10) {
    sum = sum - sum * 0.10;
  }
  sum = Math.round(sum * 100) / 100.0;
  let total = sum;
  if (request.web) {
    total = total + 2.00 * request.seats.length;
  }
  return s.title + ': ' + request.seats.join(',')
    + ' - do zaplaty ' + total.toFixed(2);
}
```

**Po (`BookingService.ts`):**

```typescript
private readonly pricing = new LegacyTicketPricing();

confirm(request: BookingRequest): string {
  const total = this.pricing.total(request);
  return request.screening.title + ': ' + request.seats.join(',')
    + ' - do zaplaty ' + total.toFixed(2);
}
```

**Po (`LegacyTicketPricing.ts` - nowa klasa):**

```typescript
export class LegacyTicketPricing {
  total(request: BookingRequest): number {
    const s = request.screening;
    let sum = 0;
    for (let i = 0; i < request.seats.length; i++) {
      let p = 0;
      const f = s.format;
      if (f === 1) {
        p = 25.00;
      } else if (f === 2) {
        p = 32.00;
      } else if (f === 3) {
        p = 40.00;
      }
      const type = request.types[i]!;
      if (type === 'S') {
        p = p - p * 0.25;
      } else if (type === 'E') {
        p = p - p * 0.30;
      } else if (type === 'C') {
        p = p - p * 0.40;
      }
      if (s.start.hour < 12) {
        p = p - 5;
      }
      if (Number.parseInt(request.seats[i]!.substring(1), 10) >= s.vipFromRow) {
        p = p + 10;
      }
      if (f === 2 && !request.ownGlasses) {
        p = p + 3;
      }
      sum = sum + p;
    }
    if (request.seats.length >= 10) {
      sum = sum - sum * 0.10;
    }
    sum = Math.round(sum * 100) / 100.0;
    let total = sum;
    if (request.web) {
      total = total + 2.00 * request.seats.length;
    }
    return total;
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m8/s01` - równoważność zielona dla wszystkich wariantów.
**Co powiedzieć:** starego kodu nie poprawiamy, tylko go izolujemy. Nadal jest brzydki, ale ma już jedno wejście i jedno wyjście, więc będzie go czym zastąpić.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s01 0 1`

### Krok 2: abstrakcja TicketPricing, stary cennik za nią

**Zmiany:**

1. Powstaje interfejs `TicketPricing` z jedną metodą `total` w nowym pliku (VS Code nie ma Extract Interface dla klasy, więc piszemy go ręcznie). Kontrakt zwraca `Money`, a nie `number`, bo projektujemy go pod przyszłą implementację.
2. `LegacyTicketPricing` implementuje ten interfejs. Wnętrze obliczeń zostaje bez zmian, a dopiero ostatnia linia zamienia wynik na `Money`: `new Money(new Decimal(total))`.
3. `BookingService` dostaje cennik w konstruktorze i zna już tylko typ `TicketPricing`. Domyślna wartość parametru nadal podstawia starą implementację, więc zachowanie się nie zmienia.
4. Formatowanie kwoty do dwóch miejsc po przecinku znika z `confirm`, bo robi to `Money.toString()`. Miejsca wymagające poprawy pokazuje `npm run typecheck`.

**Przed (`BookingService.ts`):**

```typescript
private readonly pricing = new LegacyTicketPricing();

confirm(request: BookingRequest): string {
  const total = this.pricing.total(request);
  return request.screening.title + ': ' + request.seats.join(',')
    + ' - do zaplaty ' + total.toFixed(2);
}
```

**Przed (`LegacyTicketPricing.ts` - początek i koniec):**

```typescript
export class LegacyTicketPricing {
  total(request: BookingRequest): number {
    const s = request.screening;
    let sum = 0;

    sum = Math.round(sum * 100) / 100.0;
    let total = sum;
    if (request.web) {
      total = total + 2.00 * request.seats.length;
    }
    return total;
  }
}
```

**Po (`TicketPricing.ts` - nowy interfejs):**

```typescript
export interface TicketPricing {
  total(request: BookingRequest): Money;
}
```

**Po (`LegacyTicketPricing.ts` - początek i koniec):**

```typescript
export class LegacyTicketPricing implements TicketPricing {
  total(request: BookingRequest): Money {
    const s = request.screening;
    let sum = 0;

    sum = Math.round(sum * 100) / 100.0;
    let total = sum;
    if (request.web) {
      total = total + 2.00 * request.seats.length;
    }
    return new Money(new Decimal(total));
  }
}
```

**Po (`BookingService.ts`):**

```typescript
constructor(private readonly pricing: TicketPricing = new LegacyTicketPricing()) {}

confirm(request: BookingRequest): string {
  return request.screening.title + ': ' + request.seats.join(',')
    + ' - do zaplaty ' + this.pricing.total(request).toString();
}
```

(w `LegacyTicketPricing` pominięto środek metody `total`, czyli pętlę po miejscach i rabat grupowy, bo jest identyczny jak w kroku 1)

**Uruchom:** test zielony.
**Co powiedzieć:** abstrakcję projektujemy pod przyszłość, dlatego zwraca `Money`, a stary kod dostaje mały adapter na wyjściu. Do tego momentu to czysta refaktoryzacja, więc można ją od razu zintegrować z główną gałęzią.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s01 1 2`

### Krok 3: nowa implementacja obok i przełącznik

**Zmiany:**

1. Obok starej klasy powstaje `ModernTicketPricing`, druga implementacja `TicketPricing` (⌘. i Implement interface tworzy szkielet). Liczy w `Money`, kody formatu i typu biletu tłumaczy instrukcją `switch`, a kwoty i próg grupy trzyma w nazwanych stałych.
2. Powstaje wyliczenie `PricingMode` z wartościami `LEGACY` i `MODERN`. To jawny przełącznik zamiast flagi logicznej.
3. Konstruktor `BookingService` przyjmuje teraz tryb albo gotową implementację. Dla trybu woła metodę `pricingFor`, która wybiera właściwą implementację. To jedyne miejsce w kodzie, które zna obie.
4. Domyślny tryb to `LEGACY`, więc samo wdrożenie nowego kodu niczego jeszcze nie przełącza.

**Przed (`BookingService.ts`):**

```typescript
constructor(private readonly pricing: TicketPricing = new LegacyTicketPricing()) {}
```

**Po (`BookingService.ts`):**

```typescript
private readonly pricing: TicketPricing;

constructor(modeOrPricing: PricingMode | TicketPricing = PricingMode.LEGACY) {
  this.pricing = typeof modeOrPricing === 'string' ? BookingService.pricingFor(modeOrPricing) : modeOrPricing;
}

private static pricingFor(mode: PricingMode): TicketPricing {
  switch (mode) {
    case PricingMode.LEGACY: return new LegacyTicketPricing();
    case PricingMode.MODERN: return new ModernTicketPricing();
    default: return assertNever(mode);
  }
}
```

**Po (`PricingMode.ts` - nowe wyliczenie):**

```typescript
export enum PricingMode {
  LEGACY = 'LEGACY',
  MODERN = 'MODERN',
}
```

**Po (`ModernTicketPricing.ts` - nowa klasa):**

```typescript
export class ModernTicketPricing implements TicketPricing {
  private static readonly MORNING_DISCOUNT = Money.of('5.00');
  private static readonly VIP_SURCHARGE = Money.of('10.00');
  private static readonly GLASSES_3D = Money.of('3.00');
  private static readonly ONLINE_FEE = Money.of('2.00');
  private static readonly GROUP_SIZE = 10;

  total(request: BookingRequest): Money {
    let tickets = Money.ZERO;
    for (let i = 0; i < request.seats.length; i++) {
      tickets = tickets.plus(this.ticket(request, request.seats[i]!, request.types[i]!));
    }
    const count = request.seats.length;
    if (count >= ModernTicketPricing.GROUP_SIZE) {
      tickets = tickets.minus(tickets.percent(10));
    }
    const fees = request.web ? ModernTicketPricing.ONLINE_FEE.times(count) : Money.ZERO;
    return tickets.plus(fees);
  }

  private ticket(request: BookingRequest, seat: string, type: string): Money {
    const screening = request.screening;
    const base = ModernTicketPricing.basePrice(screening.format);
    let price = base.minus(base.percent(ModernTicketPricing.discountPercent(type)));
    if (screening.start.hour < 12) {
      price = price.minus(ModernTicketPricing.MORNING_DISCOUNT);
    }
    if (Number.parseInt(seat.substring(1), 10) >= screening.vipFromRow) {
      price = price.plus(ModernTicketPricing.VIP_SURCHARGE);
    }
    if (screening.format === 2 && !request.ownGlasses) {
      price = price.plus(ModernTicketPricing.GLASSES_3D);
    }
    return price;
  }

  private static basePrice(format: number): Money {
    switch (format) {
      case 1: return Money.of('25.00');
      case 2: return Money.of('32.00');
      case 3: return Money.of('40.00');
      default: throw new IllegalArgumentError('Nieznany format: ' + format);
    }
  }

  private static discountPercent(type: string): number {
    switch (type) {
      case 'S': return 25;
      case 'E': return 30;
      case 'C': return 40;
      default: return 0;
    }
  }
}
```

(metoda `confirm`, interfejs i `LegacyTicketPricing` bez zmian)

**Uruchom:** test zielony; `S01SolutionTest` → `legacyAndModernPricingFulfilTheSameContract` porównuje obie implementacje na tych samych żądaniach.
**Co powiedzieć:** wdrożenie nowego kodu nie zmienia zachowania, zmienia je dopiero konfiguracja. To już migracja, a nie refaktoryzacja, więc przełącznik musi mieć właściciela i termin usunięcia.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s01 2 3`

### Krok 4: usunięcie starej implementacji i przełącznika

**Zmiany:**

1. Domyślną wartością parametru konstruktora staje się teraz `ModernTicketPricing`, a wariant z `PricingMode` i metoda `pricingFor` znikają.
2. Usuwamy `LegacyTicketPricing` i `PricingMode`, bo nikt już z nich nie korzysta (VS Code nie ma Safe Delete: użycia sprawdza Find All References, ⇧⌥F12, a po usunięciu plików `npm run typecheck` potwierdza, że nikt ich nie importuje).
3. Interfejs `TicketPricing` i konstruktor, który go przyjmuje, zostają. Dzięki nim w testach nadal można podstawić inny cennik.

**Przed (`BookingService.ts`):**

```typescript
private readonly pricing: TicketPricing;

constructor(modeOrPricing: PricingMode | TicketPricing = PricingMode.LEGACY) {
  this.pricing = typeof modeOrPricing === 'string' ? BookingService.pricingFor(modeOrPricing) : modeOrPricing;
}

private static pricingFor(mode: PricingMode): TicketPricing {
  switch (mode) {
    case PricingMode.LEGACY: return new LegacyTicketPricing();
    case PricingMode.MODERN: return new ModernTicketPricing();
    default: return assertNever(mode);
  }
}
```

**Przed (`PricingMode.ts` - usuwany plik):**

```typescript
export enum PricingMode {
  LEGACY = 'LEGACY',
  MODERN = 'MODERN',
}
```

**Po (`BookingService.ts`):**

```typescript
constructor(private readonly pricing: TicketPricing = new ModernTicketPricing()) {}
```

(usuwany jest też plik `LegacyTicketPricing.ts`, pokazany w krokach 1 i 2; `ModernTicketPricing` i metoda `confirm` bez zmian)

**Uruchom:** test zielony; `migrationIsClosedOnlyWhenTheOldPathIsGone` sprawdza, że dynamiczny `import()` plików `LegacyTicketPricing.ts` i `PricingMode.ts` z `step4` się nie udaje.
**Co powiedzieć:** migracja kończy się dopiero po usunięciu starej ścieżki. Abstrakcja może zostać, bo jest wygodnym szwem dla testów.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s01 3 4`

### Rozwiązanie i uzasadnienie

Cztery kroki, każdy z zielonym buildem i możliwy do zintegrowania osobno. Gałąź istnieje w kodzie (abstrakcja + przełącznik), a nie w systemie kontroli wersji. Test równoważności obejmuje obie gałęzie przełącznika w kroku 3.

### Pułapki

- Moment zaokrąglenia: legacy sumuje `number` i zaokrągla na końcu, nowy kod zaokrągla każdy procent. Dla kwot z "połową grosza" (np. 10% z 245.25) wyniki mogą się różnić - dopisz taki przypadek do testu kontraktu, zanim przełączysz.
- Nieznany kod formatu: stary cennik przyjmuje wtedy cenę bazową 0, a `ModernTicketPricing` rzuca wyjątek. To różnica w zachowaniu, której test równoważności nie obejmuje, więc przed przełączeniem trzeba ją uzgodnić.
- Abstrakcja skopiowana 1:1 ze starej sygnatury (`total(...): number`) utrwala stary model.
- Przełącznik bez terminu usunięcia staje się nowym legacy.

### Pytanie do sali

Który z czterech kroków jest refaktoryzacją, a który migracją? Jakie dowody są potrzebne dla każdego z nich?

## Scena s02. Strangler Fig - fasada, która przejmuje ścieżki

**Temat ze slajdów:** 8.1. Figowiec dusiciel (Strangler Fig)
**Katalog:** `typescript/src/workshop/m8/s02_stranglerfig` · **Test:** `scripts/warsztat.sh --lang ts test m8/s02`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `LegacyCinema` jest wystawiony klientom wprost jako `CinemaApi`, więc nie da się przenieść rezerwacji bez raportu. Stawiamy przed nim `CinemaFacade`, która najpierw deleguje 1:1, potem kieruje rezerwację do `BookingModule`, raport do `ReportModule`, a na końcu legacy znika.

**Zasada:** Strangler Fig to przejmowanie systemu operacja po operacji: brama, proxy lub fasada na granicy systemu kieruje część ruchu do nowego komponentu, a reszta dalej trafia do starego. Każdy element przejściowy, tu fasada i jej routing, potrzebuje właściciela i kryterium usunięcia. Fasada tylko kieruje ruch - nie powinna mieć własnej logiki biznesowej.

**Efekt:** Klienci rozmawiają z fasadą, która opisuje routing w `routes()`, a `LegacyCinema` zostało usunięte po przejęciu obu ścieżek. Przez okres hybrydy obie strony musiały pisać do `BookingLedger` w tym samym formacie - zgodność danych to osobny kontrakt migracji.

**Różnica względem Javy:** `routes()` zwraca `ReadonlyMap<string, string>` (w Javie `Map.of(...)`), a test "klasa została usunięta" to dynamiczny `import()` pliku `step4/LegacyCinema.ts`, który musi się nie powieść.

### Co widzimy

`start/LegacyCinema.ts` implementuje publiczne API `CinemaApi` (rezerwacja i raport) i jest wystawiony klientom wprost. Obie operacje korzystają ze wspólnej bazy `BookingLedger`. Nie da się przenieść jednej operacji bez drugiej.

```typescript
export class LegacyCinema implements CinemaApi {
  book(email: string, title: string, format: number, tickets: number, web: boolean): string { ... }
  report(): string { ... }
}
```

### Krok 1: fasada 1:1

**Zmiany:**

1. Powstaje klasa `CinemaFacade`, która implementuje to samo publiczne API `CinemaApi` co stary system. W środku trzyma `LegacyCinema` w polu `legacy`.
2. Metody `book` i `report` przekazują wywołanie do starego systemu bez żadnej własnej logiki (szkielety tworzy ⌘. i Implement interface 'CinemaApi', a delegację dopisujemy ręcznie).
3. Dodatkowa metoda `routes` opisuje, kto obsługuje którą operację. Na razie obie obsługuje `legacy`.
4. Klienci tworzą teraz `CinemaFacade` zamiast `LegacyCinema`. Sam stary system się nie zmienia.

**Przed (`LegacyCinema.ts` - klienci używają tej klasy wprost):**

```typescript
export class LegacyCinema implements CinemaApi {
  constructor(private readonly ledger: BookingLedger) {}

}
```

**Po (`CinemaFacade.ts` - nowa klasa, której używają klienci):**

```typescript
export class CinemaFacade implements CinemaApi {
  private readonly legacy: LegacyCinema;

  constructor(ledger: BookingLedger) {
    this.legacy = new LegacyCinema(ledger);
  }

  book(email: string, title: string, format: number, tickets: number, web: boolean): string {
    return this.legacy.book(email, title, format, tickets, web);
  }

  report(): string {
    return this.legacy.report();
  }

  /** Żywa dokumentacja routingu: kto obsługuje którą operację. */
  routes(): ReadonlyMap<string, string> {
    return new Map([['book', 'legacy'], ['report', 'legacy']]);
  }
}
```

(w `LegacyCinema` pominięto metody `book` i `report`; pokazują je kroki 2 i 3, w których są przejmowane)

**Uruchom:** `scripts/warsztat.sh --lang ts test m8/s02` - scenariusz klienta (rezerwacje + raport) daje identyczny zapis.
**Co powiedzieć:** fasada niczego nie zmienia, ale daje jedno miejsce, w którym można przekierować pojedynczą operację. Od teraz klienci rozmawiają z fasadą.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s02 0 1`

### Krok 2: przejęcie pierwszej ścieżki - rezerwacja

**Zmiany:**

1. Powstaje klasa `BookingModule` z metodą `book`. Reguły są te same co w `LegacyCinema.book`, ale kwoty liczy `Money`, a opłata internetowa i próg grupy mają nazwane stałe `ONLINE_FEE` i `GROUP_SIZE`.
2. Nowy moduł zapisuje rezerwacje do tej samej bazy `BookingLedger` i w tym samym formacie co stary system.
3. `CinemaFacade` tworzy oba komponenty na wspólnej bazie i kieruje `book` do pola `bookings`. Metoda `report` nadal trafia do `LegacyCinema`.
4. `routes` pokazuje nowy stan: `book` obsługuje `new`, a `report` nadal `legacy`.

**Przed (`CinemaFacade.ts`):**

```typescript
private readonly legacy: LegacyCinema;

constructor(ledger: BookingLedger) {
  this.legacy = new LegacyCinema(ledger);
}

book(email: string, title: string, format: number, tickets: number, web: boolean): string {
  return this.legacy.book(email, title, format, tickets, web);
}

/** Żywa dokumentacja routingu: kto obsługuje którą operację. */
routes(): ReadonlyMap<string, string> {
  return new Map([['book', 'legacy'], ['report', 'legacy']]);
}
```

**Przed (`LegacyCinema.ts` - przejmowana operacja):**

```typescript
book(email: string, title: string, format: number, tickets: number, web: boolean): string {
  if (tickets <= 0) {
    return 'ERROR: no seats';
  }
  const p = format === 1 ? 25.00 : format === 2 ? 32.00 : 40.00;
  let sum = p * tickets;
  if (tickets >= 10) {
    sum = sum - sum * 0.10;
  }
  const fees = web ? 2.00 * tickets : 0;
  const id = this.ledger.nextId();
  this.ledger.add(new Booking(id, email, title, tickets,
    new Money(new Decimal(sum)), new Money(new Decimal(fees))));
  return id;
}
```

**Po (`CinemaFacade.ts`):**

```typescript
private readonly legacy: LegacyCinema;
private readonly bookings: BookingModule;

constructor(ledger: BookingLedger) {
  this.legacy = new LegacyCinema(ledger);
  this.bookings = new BookingModule(ledger);
}

book(email: string, title: string, format: number, tickets: number, web: boolean): string {
  return this.bookings.book(email, title, format, tickets, web);
}

/** Żywa dokumentacja routingu: kto obsługuje którą operację. */
routes(): ReadonlyMap<string, string> {
  return new Map([['book', 'new'], ['report', 'legacy']]);
}
```

**Po (`BookingModule.ts` - nowa klasa):**

```typescript
export class BookingModule {
  private static readonly ONLINE_FEE = Money.of('2.00');
  private static readonly GROUP_SIZE = 10;

  constructor(private readonly ledger: BookingLedger) {}

  book(email: string, title: string, format: number, tickets: number, web: boolean): string {
    if (tickets <= 0) {
      return 'ERROR: no seats';
    }
    let value = BookingModule.basePrice(format).times(tickets);
    if (tickets >= BookingModule.GROUP_SIZE) {
      value = value.minus(value.percent(10));
    }
    const fees = web ? BookingModule.ONLINE_FEE.times(tickets) : Money.ZERO;
    const id = this.ledger.nextId();
    this.ledger.add(new Booking(id, email, title, tickets, value, fees));
    return id;
  }

  private static basePrice(format: number): Money {
    switch (format) {
      case 1: return Money.of('25.00');
      case 2: return Money.of('32.00');
      default: return Money.of('40.00');
    }
  }
}
```

(metoda `report` fasady bez zmian; `LegacyCinema` zostaje w całości, tylko jego `book` nie dostaje już ruchu)

**Uruchom:** test zielony; `legacyReportSeesBookingsTakenByTheNewModule` - raport legacy widzi rezerwacje nowego modułu, bo baza jest wspólna.
**Co powiedzieć:** przez jakiś czas system jest hybrydą starego i nowego kodu. Działa to tylko dlatego, że obie strony zapisują dane w tym samym formacie. Zgodność danych to osobny kontrakt, którego trzeba pilnować.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s02 1 2`

### Krok 3: przejęcie kolejnej ścieżki - raport

**Zmiany:**

1. Powstaje klasa `ReportModule` z metodą `report`. Format wyjścia jest taki sam, ale sumy liczy `Money`, a zamiast dwuelementowej tablicy liczb wyniki dla tytułu trzyma mały typ `TitleSales`.
2. `CinemaFacade` kieruje `report` do pola `reports`. Pole `legacy` znika z fasady, bo nie ma już operacji, którą obsługiwałby stary system.
3. `routes` zwraca `new` dla obu operacji.
4. Klasa `LegacyCinema` zostaje w repozytorium bez ruchu, na czas okna wycofania.

**Przed (`CinemaFacade.ts`):**

```typescript
private readonly legacy: LegacyCinema;
private readonly bookings: BookingModule;

constructor(ledger: BookingLedger) {
  this.legacy = new LegacyCinema(ledger);
  this.bookings = new BookingModule(ledger);
}

report(): string {
  return this.legacy.report();
}

/** Żywa dokumentacja routingu: kto obsługuje którą operację. */
routes(): ReadonlyMap<string, string> {
  return new Map([['book', 'new'], ['report', 'legacy']]);
}
```

**Przed (`LegacyCinema.ts` - przejmowana operacja):**

```typescript
report(): string {
  const byTitle = new Map<string, number[]>();
  let fees = 0;
  let count = 0;
  for (const b of this.ledger.all()) {
    let row = byTitle.get(b.title);
    if (row === undefined) {
      row = [0, 0];
      byTitle.set(b.title, row);
    }
    row[0] = row[0]! + b.tickets;
    row[1] = row[1]! + b.ticketsValue.amount.toNumber();
    fees = fees + b.fees.amount.toNumber();
    count = count + b.tickets;
  }
  let sb = 'RAPORT\n';
  let revenue = 0;
  for (const title of [...byTitle.keys()].sort()) {
    const row = byTitle.get(title)!;
    sb += title + ': ' + Math.trunc(row[0]!) + ' bil., ' + row[1]!.toFixed(2) + '\n';
    revenue = revenue + row[1]!;
  }
  sb += 'Biletow: ' + count + '\n';
  sb += 'Przychod z biletow: ' + revenue.toFixed(2) + '\n';
  sb += 'Oplaty rezerwacyjne: ' + fees.toFixed(2) + '\n';
  return sb;
}
```

**Po (`CinemaFacade.ts`):**

```typescript
private readonly bookings: BookingModule;
private readonly reports: ReportModule;

constructor(ledger: BookingLedger) {
  this.bookings = new BookingModule(ledger);
  this.reports = new ReportModule(ledger);
}

report(): string {
  return this.reports.report();
}

/** Żywa dokumentacja routingu: kto obsługuje którą operację. */
routes(): ReadonlyMap<string, string> {
  return new Map([['book', 'new'], ['report', 'new']]);
}
```

**Po (`ReportModule.ts` - nowa klasa):**

```typescript
class TitleSales {
  static readonly NONE = new TitleSales(0, Money.ZERO);

  constructor(readonly tickets: number, readonly value: Money) {}

  plus(other: TitleSales): TitleSales {
    return new TitleSales(this.tickets + other.tickets, this.value.plus(other.value));
  }
}

export class ReportModule {
  constructor(private readonly ledger: BookingLedger) {}

  report(): string {
    const byTitle = new Map<string, TitleSales>();
    for (const booking of this.ledger.all()) {
      const sales = new TitleSales(booking.tickets, booking.ticketsValue);
      byTitle.set(booking.title, byTitle.get(booking.title)?.plus(sales) ?? sales);
    }
    const sorted = [...byTitle.entries()].sort(([a], [b]) => (a < b ? -1 : a > b ? 1 : 0));
    const total = sorted.reduce((sum, [, sales]) => sum.plus(sales), TitleSales.NONE);
    const fees = this.ledger.all().map((booking) => booking.fees).reduce((sum, fee) => sum.plus(fee), Money.ZERO);
    let text = 'RAPORT\n';
    for (const [title, sales] of sorted) {
      text += `${title}: ${sales.tickets} bil., ${sales.value.toString()}\n`;
    }
    return text
      + `Biletow: ${total.tickets}\n`
      + `Przychod z biletow: ${total.value.toString()}\n`
      + `Oplaty rezerwacyjne: ${fees.toString()}\n`;
  }
}
```

(metoda `book` fasady i `BookingModule` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** stary kod zostaje na czas okna wycofania. Gdyby nowy raport zawiódł, wystarczy przywrócić w fasadzie pole `legacy` i skierować do niego `report` - to kilka linii w jednym pliku.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s02 2 3`

### Krok 4: usunięcie legacy

**Zmiany:**

1. Sprawdzamy, że nikt już nie używa `LegacyCinema`. Fasada przestała się do niego odwoływać w kroku 3 (Find All References, ⇧⌥F12, nie pokazuje żadnego użycia w kodzie kroku).
2. Usuwamy `LegacyCinema` razem z plikiem (VS Code nie ma Safe Delete, więc brak użyć potwierdza `npm run typecheck`).
3. `CinemaFacade`, `BookingModule` i `ReportModule` pozostają bez zmian. Fasada jest teraz zwykłą granicą publicznego API i można ją uprościć, gdy routing przestanie być potrzebny.

**Przed (`LegacyCinema.ts` - usuwany plik):**

```typescript
export class LegacyCinema implements CinemaApi {
  constructor(private readonly ledger: BookingLedger) {}

}
```

**Po (`CinemaFacade.ts` - kod taki sam jak w kroku 3, bez starego systemu obok):**

```typescript
export class CinemaFacade implements CinemaApi {
  private readonly bookings: BookingModule;
  private readonly reports: ReportModule;

  constructor(ledger: BookingLedger) {
    this.bookings = new BookingModule(ledger);
    this.reports = new ReportModule(ledger);
  }

  book(email: string, title: string, format: number, tickets: number, web: boolean): string {
    return this.bookings.book(email, title, format, tickets, web);
  }

  report(): string {
    return this.reports.report();
  }

  /** Żywa dokumentacja routingu: kto obsługuje którą operację. */
  routes(): ReadonlyMap<string, string> {
    return new Map([['book', 'new'], ['report', 'new']]);
  }
}
```

(w `LegacyCinema` pominięto metody `book` i `report`, pokazane w krokach 2 i 3)

**Uruchom:** test zielony; `legacyCinemaIsDeletedInTheLastStep`.
**Co powiedzieć:** kryterium usunięcia było znane od kroku 1: do starego systemu nie trafia żaden ruch, a okno wycofania jest zamknięte.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s02 3 4`

### Rozwiązanie i uzasadnienie

Strangler Fig działa na granicy systemu (publiczne API), Branch by Abstraction (s01) wewnątrz aplikacji. Test równoważności uruchamia ten sam scenariusz klienta na każdym etapie hybrydy.

### Pułapki

- Nowy moduł z innym formatem danych niż legacy - raport legacy przestaje się zgadzać w kroku 2.
- Fasada, która zaczyna mieć własną logikę biznesową.
- Brak `routes()` albo innego jawnego opisu routingu - po miesiącu nikt nie wie, co gdzie działa (patrz s13).

### Pytanie do sali

Którą operację przenieślibyście jako pierwszą w prawdziwym CinemaManager i dlaczego: najprostszą, najczęściej zmienianą czy najbardziej ryzykowną?

## Scena s03. Równoległa weryfikacja (shadow) kalkulatora cen

**Temat ze slajdów:** 8.1. Weryfikacja w cieniu (Parallel Run)
**Katalog:** `typescript/src/workshop/m8/s03_parallelrun` · **Test:** `scripts/warsztat.sh --lang ts test m8/s03` (`S03EquivalenceTest.test.ts`, `S03SolutionTest.test.ts`)
**Czas:** ~15 min

### W skrócie

**Co robimy:** `PriceService` woła tylko stary kalkulator liczący w `number`, a gotowy `CandidatePriceCalculator` nigdy nie był porównany z produkcją. Uruchamiamy kandydata w cieniu, zbieramy typowany raport rozbieżności, poprawiamy znaleziony błąd i wprowadzamy jawny tryb `MigrationMode`.

**Zasada:** Równoległa weryfikacja (shadow) liczy wynik obiema implementacjami na prawdziwym ruchu, ale klient dostaje wynik legacy, a awaria kandydata jest izolowana. Nadaje się dla czystych obliczeń bez efektów ubocznych. Zgodność obu implementacji nie dowodzi poprawności - obie mogą mieć ten sam błąd.

**Efekt:** Raport wskazał złą kolejność rabatu porannego i zniżki procentowej, a po poprawce zostaje tylko awaria dla 4DX. W trybie `CANDIDATE` zachowanie dla 4DX świadomie się zmienia (odrzucenie zamiast wyceny 0.00), a `LEGACY` służy za natychmiastowe wycofanie, dopóki stary kod istnieje.

**Różnica względem Javy:** `sealed interface Verification` z rekordami to unia klas `Agreement | Divergence | CandidateFailure` z polem `kind`, a `problems()` rozróżnia je `switch (entry.kind)` z `assertNever`. Raport awarii kandydata zawiera nazwę klasy błędu TypeScriptu (`IllegalArgumentError: Nieznany format: 4DX`), a nie `IllegalArgumentException` - odpowiednikiem `getClass().getSimpleName()` jest `error.name`. W kroku 1 `catch` łapie każdy błąd (TypeScript nie ma typowanych klauzul `catch`).

### Co widzimy

`start/PriceService.ts` woła tylko `LegacyPriceCalculator` (liczy w `number`). Obok leży `CandidatePriceCalculator` (Money), napisany przez zespół, ale nigdy nieporównany z produkcją. Jedyne opcje: "włączyć i zobaczyć" albo wieczne testy ręczne.

```typescript
price(query: TicketQuery): Money {
  return this.legacy.price(query);
}
```

### Krok 1: dodanie cienia

**Zmiany:**

1. W `PriceService` dodaj pole `private readonly candidate = new CandidatePriceCalculator();` i licznik `private mismatchCount = 0;` oraz import `CandidatePriceCalculator` z `./CandidatePriceCalculator.js`.
2. W `price` zapisz wynik legacy do zmiennej `result`, a po nim wywołaj kandydata w bloku `try/catch`: gdy wynik kandydata różni się od `result` albo kandydat rzuci błąd, zwiększ `mismatchCount`. Zwracaj zawsze `result`.
3. Dodaj metodę `mismatches()` zwracającą licznik.

**Przed:**

```typescript
export class PriceService {
  private readonly legacy = new LegacyPriceCalculator();

  price(query: TicketQuery): Money {
    return this.legacy.price(query);
  }
}
```

**Po (`PriceService.ts`, cały plik bez komentarzy):**

```typescript
import type { Money } from '../../../shared/Money.js';
import type { TicketQuery } from '../TicketQuery.js';
import { CandidatePriceCalculator } from './CandidatePriceCalculator.js';
import { LegacyPriceCalculator } from './LegacyPriceCalculator.js';

export class PriceService {
  private readonly legacy = new LegacyPriceCalculator();
  private readonly candidate = new CandidatePriceCalculator();
  private mismatchCount = 0;

  price(query: TicketQuery): Money {
    const result = this.legacy.price(query);
    try {
      if (!this.candidate.price(query).equals(result)) {
        this.mismatchCount++;
      }
    } catch {
      this.mismatchCount++;
    }
    return result;
  }

  mismatches(): number {
    return this.mismatchCount;
  }
}
```

**Uruchom:** test zielony; `step1ShadowSurvivesCandidateFailureButOnlyCountsMismatches` - błąd kandydata dla formatu 4DX nie przerywa sprzedaży.
**Co powiedzieć:** klient zawsze dostaje wynik legacy. Ale licznik mówi tylko, ŻE coś się różni - nie wiemy co.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s03 0 1`

### Krok 2: raport rozbieżności

**Zmiany:**

1. Utwórz nowy plik `VerificationReport.ts` z klasami `Agreement`, `Divergence`, `CandidateFailure` (każda z polem `kind`), unią `export type Verification = Agreement | Divergence | CandidateFailure;` i klasą `VerificationReport` z metodami `record`, `entries` i `problems()` (w `problems` rozróżnienie wpisów po `kind` w `switch` z `assertNever`).
2. W `PriceService` usuń licznik `mismatchCount` i metodę `mismatches()`; dodaj konstruktor `constructor(private readonly report: VerificationReport = new VerificationReport()) {}` oraz import `{ Agreement, CandidateFailure, Divergence, type Verification, VerificationReport }` z `./VerificationReport.js`.
3. Wydziel porównanie z `price` do prywatnej metody `verify(query, legacyPrice)` (Extract Method), która zwraca `Agreement` albo `Divergence`, a w `catch` buduje `CandidateFailure` z opisem `error.name + ': ' + error.message`.
4. W `price` po wyliczeniu wyniku legacy wywołaj `this.report.record(this.verify(query, result));` i zwróć wynik legacy.

**Po (`VerificationReport.ts`, nowy plik):**

```typescript
import { assertNever } from '../../../../shared/assertNever.js';
import type { Money } from '../../../shared/Money.js';
import type { TicketQuery } from '../TicketQuery.js';

export class Agreement {
  readonly kind = 'agreement';

  constructor(readonly query: TicketQuery, readonly price: Money) {}
}

export class Divergence {
  readonly kind = 'divergence';

  constructor(readonly query: TicketQuery, readonly legacy: Money, readonly candidate: Money) {}
}

export class CandidateFailure {
  readonly kind = 'candidateFailure';

  constructor(readonly query: TicketQuery, readonly legacy: Money, readonly error: string) {}
}

export type Verification = Agreement | Divergence | CandidateFailure;

/** Raport rozbieżności - każde porównanie to typowane zdarzenie, a nie wpis w logu do parsowania. */
export class VerificationReport {
  private readonly entryList: Verification[] = [];

  record(verification: Verification): void {
    this.entryList.push(verification);
  }

  entries(): readonly Verification[] {
    return Object.freeze([...this.entryList]);
  }

  /** Czytelne wiersze raportu - tylko to, co wymaga uwagi zespołu. */
  problems(): string[] {
    const lines: string[] = [];
    for (const entry of this.entryList) {
      switch (entry.kind) {
        case 'agreement': break;
        case 'divergence':
          lines.push(`ROZBIEZNOSC ${entry.query.toString()}: legacy ${entry.legacy.toString()}, kandydat ${entry.candidate.toString()}`);
          break;
        case 'candidateFailure':
          lines.push(`BLAD KANDYDATA ${entry.query.toString()}: ${entry.error}`);
          break;
        default: assertNever(entry);
      }
    }
    return lines;
  }
}
```

**Przed (`PriceService.ts`):**

```typescript
private readonly legacy = new LegacyPriceCalculator();
private readonly candidate = new CandidatePriceCalculator();
private mismatchCount = 0;

price(query: TicketQuery): Money {
  const result = this.legacy.price(query);
  try {
    if (!this.candidate.price(query).equals(result)) {
      this.mismatchCount++;
    }
  } catch {
    this.mismatchCount++;
  }
  return result;
}

mismatches(): number {
  return this.mismatchCount;
}
```

**Po (`PriceService.ts`, cały plik bez komentarzy):**

```typescript
import type { Money } from '../../../shared/Money.js';
import type { TicketQuery } from '../TicketQuery.js';
import { CandidatePriceCalculator } from './CandidatePriceCalculator.js';
import { LegacyPriceCalculator } from './LegacyPriceCalculator.js';
import { Agreement, CandidateFailure, Divergence, type Verification, VerificationReport } from './VerificationReport.js';

export class PriceService {
  private readonly legacy = new LegacyPriceCalculator();
  private readonly candidate = new CandidatePriceCalculator();

  constructor(private readonly report: VerificationReport = new VerificationReport()) {}

  price(query: TicketQuery): Money {
    const result = this.legacy.price(query);
    this.report.record(this.verify(query, result));
    return result;
  }

  private verify(query: TicketQuery, legacyPrice: Money): Verification {
    try {
      const candidatePrice = this.candidate.price(query);
      return legacyPrice.equals(candidatePrice)
        ? new Agreement(query, legacyPrice)
        : new Divergence(query, legacyPrice, candidatePrice);
    } catch (failure) {
      const error = failure as Error;
      return new CandidateFailure(query, legacyPrice, error.name + ': ' + error.message);
    }
  }
}
```

**Uruchom:** test zielony; `step2ReportShowsWhatDivergedAndWhy` - raport pokazuje dwie rozbieżności (3D dziecko rano: 17.20 vs 19.20, 2D student rano: 13.75 vs 15.00) i awarię dla 4DX (`IllegalArgumentError: Nieznany format: 4DX`).
**Co powiedzieć:** z raportu widać wzorzec: rozbieżności tylko rano i tylko przy zniżce procentowej. Kandydat odejmuje rabat poranny przed procentem.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s03 1 2`

### Krok 3: poprawka znaleziona przez raport

**Zmiany:**

1. W `CandidatePriceCalculator.price` przenieś blok rabatu porannego (`if (query.start.hour < 12) { ... }`) za wyliczenie zniżki procentowej.
2. Rabat poranny odejmuj teraz od `price`, a nie od `base`. Zmienna `base` nie jest już modyfikowana, więc zamień `let base` na `const base`.

**Przed:**

```typescript
let base = CandidatePriceCalculator.basePrice(query.format);
if (query.start.hour < 12) {
  base = base.minus(CandidatePriceCalculator.MORNING_DISCOUNT);
}
let price = base.minus(base.percent(CandidatePriceCalculator.discountPercent(query.type)));
```

**Po:**

```typescript
const base = CandidatePriceCalculator.basePrice(query.format);
let price = base.minus(base.percent(CandidatePriceCalculator.discountPercent(query.type)));
if (query.start.hour < 12) {
  price = price.minus(CandidatePriceCalculator.MORNING_DISCOUNT);
}
```

**Uruchom:** test zielony; w raporcie zostaje tylko awaria 4DX.
**Co powiedzieć:** odrzucenie nieznanego formatu to świadoma decyzja (legacy wyceniało 4DX na 0.00!), a nie błąd. Zapisujemy ją jako zaakceptowaną różnicę.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s03 2 3`

### Krok 4: przełączenie

**Zmiany:**

1. Utwórz nowy plik `MigrationMode.ts` z wyliczeniem `MigrationMode` o wartościach `LEGACY`, `SHADOW`, `CANDIDATE`.
2. W `PriceService` dodaj pierwszy parametr konstruktora `private readonly mode: MigrationMode = MigrationMode.SHADOW` (przed `report`).
3. Przenieś dotychczasową treść `price` i `verify` do prywatnej metody `shadow(query)`: liczy wynik legacy, w `try/catch` porównuje go z kandydatem, zapisuje do raportu `Agreement`, `Divergence` albo `CandidateFailure` i zwraca wynik legacy. Metoda `verify` znika.
4. W `price` zostaje `switch (this.mode)` z trzema gałęziami (`LEGACY`, `SHADOW`, `CANDIDATE`) i `default: return assertNever(this.mode);`.
5. Importy: dodaj `assertNever` z `../../../../shared/assertNever.js` i `MigrationMode` z `./MigrationMode.js`; z importu `./VerificationReport.js` usuń nieużywany już `type Verification`.

**Po (`MigrationMode.ts`, nowy plik):**

```typescript
/** Jawny tryb migracji zamiast flagi boolean - LEGACY, SHADOW, CANDIDATE. */
export enum MigrationMode {
  LEGACY = 'LEGACY',
  SHADOW = 'SHADOW',
  CANDIDATE = 'CANDIDATE',
}
```

**Przed (`PriceService.ts`):**

```typescript
constructor(private readonly report: VerificationReport = new VerificationReport()) {}

price(query: TicketQuery): Money {
  const result = this.legacy.price(query);
  this.report.record(this.verify(query, result));
  return result;
}

private verify(query: TicketQuery, legacyPrice: Money): Verification {
  try {
    const candidatePrice = this.candidate.price(query);
    return legacyPrice.equals(candidatePrice)
      ? new Agreement(query, legacyPrice)
      : new Divergence(query, legacyPrice, candidatePrice);
  } catch (failure) {
    const error = failure as Error;
    return new CandidateFailure(query, legacyPrice, error.name + ': ' + error.message);
  }
}
```

**Po (`PriceService.ts`, cały plik bez komentarzy):**

```typescript
import { assertNever } from '../../../../shared/assertNever.js';
import type { Money } from '../../../shared/Money.js';
import type { TicketQuery } from '../TicketQuery.js';
import { CandidatePriceCalculator } from './CandidatePriceCalculator.js';
import { LegacyPriceCalculator } from './LegacyPriceCalculator.js';
import { MigrationMode } from './MigrationMode.js';
import { Agreement, CandidateFailure, Divergence, VerificationReport } from './VerificationReport.js';

export class PriceService {
  private readonly legacy = new LegacyPriceCalculator();
  private readonly candidate = new CandidatePriceCalculator();

  constructor(
    private readonly mode: MigrationMode = MigrationMode.SHADOW,
    private readonly report: VerificationReport = new VerificationReport(),
  ) {}

  price(query: TicketQuery): Money {
    switch (this.mode) {
      case MigrationMode.LEGACY: return this.legacy.price(query);
      case MigrationMode.SHADOW: return this.shadow(query);
      case MigrationMode.CANDIDATE: return this.candidate.price(query);
      default: return assertNever(this.mode);
    }
  }

  private shadow(query: TicketQuery): Money {
    const result = this.legacy.price(query);
    try {
      const candidatePrice = this.candidate.price(query);
      this.report.record(result.equals(candidatePrice)
        ? new Agreement(query, result)
        : new Divergence(query, result, candidatePrice));
    } catch (failure) {
      const error = failure as Error;
      this.report.record(new CandidateFailure(query, result, error.name + ': ' + error.message));
    }
    return result;
  }
}
```

**Uruchom:** test zielony; równoważność obejmuje wszystkie trzy tryby, `step4CandidateModeIsAuthoritativeAndRejectsUnknownFormat` pokazuje świadomą zmianę dla 4DX.
**Co powiedzieć:** tryb zamiast flagi boolean, wybór w jednym miejscu. `LEGACY` to natychmiastowe wycofanie, dopóki nie usuniemy starego kodu.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s03 3 4`

### Rozwiązanie i uzasadnienie

Shadow daje dowód na prawdziwym ruchu, zanim nowa implementacja stanie się autorytatywna. Typowane zdarzenia raportu pozwalają podjąć decyzję bez parsowania logów.

### Pułapki

- Brak izolacji awarii kandydata - błąd w cieniu zatrzymuje sprzedaż.
- Zgodność obu implementacji nie dowodzi poprawności: obie mogą mieć ten sam błąd (np. wycena 4DX na 0.00 w legacy).
- Produkcyjny cień kosztuje: latencja, timeout, limit ruchu.

### Pytanie do sali

Ile dni ruchu i ile zgodnych porównań wystarczy, żeby przełączyć tryb na CANDIDATE? Kto o tym decyduje?

## Scena s04. Granice trybu shadow - efekty uboczne

**Temat ze slajdów:** 8.1. Weryfikacja w cieniu (Parallel Run)
**Katalog:** `typescript/src/workshop/m8/s04_shadowlimits` · **Test:** `scripts/warsztat.sh --lang ts test m8/s04` (`S04EquivalenceTest.test.ts`, `S04SolutionTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `ShadowBooking` stosuje shadow do rezerwacji z efektami ubocznymi, więc klient dostaje dwa maile i dwa obciążenia karty, a cień niczego nie zgłasza. Wprowadzamy port `Effects`, w cieniu nagrywamy efekty zamiast je wykonywać, a na końcu wydzielamy czysty `BookingPlanner`, który zwraca plan jako dane.

**Zasada:** Podwójne wykonanie w trybie shadow jest bezpieczne tylko dla czystych obliczeń - płatności, maili, zapisów ani zdarzeń nie wolno powielać. Efekty zamieniamy w dane (Separate Query from Modifier): opis "co zrobić" można porównać, a wykonuje się go tylko raz. Zgodność zwracanego wyniku nie dowodzi zgodności efektów.

**Efekt:** Po rezerwacji klient dostaje jeden mail i jedno obciążenie, a cień porównuje zaplanowane efekty z efektami legacy i wyłapuje błędną kwotę w mailu kandydata. Bezpieczeństwo gwarantuje typ, bo `BookingPlanner` nie ma dostępu do portu efektów; kosztem jest rozdzielenie planu od wykonania i dodatkowy typ `BookingPlan`.

**Różnica względem Javy:** efekty planu (w Javie `sealed interface Effect` z rekordami) to klasy `Charge`, `Save`, `SendMail` z polem `kind`, metodami `describe()` i `applyTo(port)`, połączone w unię `Effect` w module `BookingPlan.ts`. Lista efektów w `BookingPlan` jest zamrożona (`Object.freeze`), jak `List.copyOf` w rekordzie.

### Co widzimy

`start/ShadowBooking.ts` stosuje shadow "jak dla kalkulatora" do rezerwacji z efektami ubocznymi. `NewBookingFlow` sam obciąża kartę, zapisuje wiersz i wysyła mail. Test pokazuje: klient dostaje **dwa maile i dwa obciążenia**, a cień niczego nie zgłasza, bo porównuje tylko zwracany tekst.

```typescript
const result = this.legacy.book(request);
try {
  const shadow = this.candidate.book(request); // też obciąża kartę i wysyła mail
```

### Krok 1: port efektów (Parameterize Constructor)

**Zmiany:**

1. Utwórz nowy plik `Effects.ts` z interfejsem `Effects` zawierającym trzy operacje `Infrastructure` używane przez nowy przepływ: `sendMail`, `charge`, `save` (Extract Interface - ręcznie, bo VS Code nie wydziela interfejsu z klasy).
2. Utwórz nowy plik `RealEffects.ts` z adapterem `RealEffects implements Effects`, który każdą operację deleguje do przekazanej w konstruktorze `Infrastructure`.
3. W `NewBookingFlow` zmień ręcznie typ parametru konstruktora z `Infrastructure` na `Effects` (pole `effects`) i zamień wywołania `this.infra.*` na `this.effects.*`; miejsca wywołań do poprawy wskaże `npm run typecheck`. W importach miejsce `type { Infrastructure }` zajmuje `type { Effects }` z `./Effects.js`.
4. W konstruktorze `ShadowBooking` przekazuj kandydatowi adapter: `new NewBookingFlow(new RealEffects(infra))` (Parameterize Constructor). Dodaj import `RealEffects` z `./RealEffects.js`.

**Po (`Effects.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';

/** Port efektów ubocznych - nowa ścieżka nie sięga już bezpośrednio do infrastruktury. */
export interface Effects {
  sendMail(to: string, text: string): void;

  charge(card: string, amount: Money): void;

  save(row: string): void;
}
```

**Po (`RealEffects.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';
import type { Infrastructure } from '../Infrastructure.js';
import type { Effects } from './Effects.js';

/** Adapter portu na prawdziwą infrastrukturę (poczta, płatności, baza). */
export class RealEffects implements Effects {
  constructor(private readonly infra: Infrastructure) {}

  sendMail(to: string, text: string): void {
    this.infra.sendMail(to, text);
  }

  charge(card: string, amount: Money): void {
    this.infra.charge(card, amount);
  }

  save(row: string): void {
    this.infra.save(row);
  }
}
```

**Przed (`NewBookingFlow.ts`, cały plik bez komentarzy):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { BookingRequest } from '../BookingRequest.js';
import type { Infrastructure } from '../Infrastructure.js';

export class NewBookingFlow {
  private static readonly TICKET_2D = Money.of('25.00');
  private static readonly ONLINE_FEE = Money.of('2.00');

  constructor(private readonly infra: Infrastructure) {}

  book(request: BookingRequest): string {
    const tickets = NewBookingFlow.TICKET_2D.times(request.tickets);
    const total = tickets.plus(NewBookingFlow.ONLINE_FEE.times(request.tickets));
    this.infra.charge(request.card, total);
    this.infra.save(request.title + ';' + request.email + ';' + request.tickets + ';' + total.toString());
    this.infra.sendMail(request.email,
      'Bilety ' + request.title + ' x' + request.tickets + ', zaplacono ' + tickets.toString());
    return 'OK ' + total.toString();
  }
}
```

**Po (`NewBookingFlow.ts`, cały plik bez komentarzy):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { BookingRequest } from '../BookingRequest.js';
import type { Effects } from './Effects.js';

export class NewBookingFlow {
  private static readonly TICKET_2D = Money.of('25.00');
  private static readonly ONLINE_FEE = Money.of('2.00');

  constructor(private readonly effects: Effects) {}

  book(request: BookingRequest): string {
    const tickets = NewBookingFlow.TICKET_2D.times(request.tickets);
    const total = tickets.plus(NewBookingFlow.ONLINE_FEE.times(request.tickets));
    this.effects.charge(request.card, total);
    this.effects.save(request.title + ';' + request.email + ';' + request.tickets + ';' + total.toString());
    this.effects.sendMail(request.email,
      'Bilety ' + request.title + ' x' + request.tickets + ', zaplacono ' + tickets.toString());
    return 'OK ' + total.toString();
  }
}
```

**Przed (`ShadowBooking.ts`):**

```typescript
constructor(infra: Infrastructure) {
  this.legacy = new LegacyBookingFlow(infra);
  this.candidate = new NewBookingFlow(infra);
}
```

**Po (`ShadowBooking.ts`):**

```typescript
import { RealEffects } from './RealEffects.js';
...
constructor(infra: Infrastructure) {
  this.legacy = new LegacyBookingFlow(infra);
  this.candidate = new NewBookingFlow(new RealEffects(infra));
}
```

Reszta `ShadowBooking` (pola, `book`, `divergences`) zostaje bez zmian.

**Uruchom:** test zielony; `step1PreparatoryRefactoringKeepsTheBugOnPurpose` - nadal dwa maile.
**Co powiedzieć:** refaktoryzacja przygotowawcza zachowuje zachowanie, także błędne. Mamy szew, który w następnym kroku zmieni wszystko.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s04 0 1`

### Krok 2: przechwycenie efektów w cieniu

**Zmiany:**

1. Utwórz nowy plik `RecordingEffects.ts` z klasą `RecordingEffects implements Effects`: zapisuje zamiary w formacie dziennika infrastruktury (`MAIL ...`, `CHARGE ...`, `SAVE ...`), niczego nie wykonuje i udostępnia wpisy metodą `recorded()`.
2. W `ShadowBooking` usuń pole `candidate` i jego tworzenie w konstruktorze; zapamiętaj `infra` jako pole. W `book` przed wywołaniem legacy zapisz długość dziennika (`before`), a po nim wytnij efekty legacy: `this.infra.log().slice(before)`.
3. W bloku `try` utwórz nagrywarkę, przekaż ją kandydatowi (`new NewBookingFlow(recorder).book(request)`) i porównaj osobno wynik i efekty prywatną metodą `compare`, która dopisuje różnice do listy rozbieżności.
4. W importach `ShadowBooking` miejsce `RealEffects` zajmuje `RecordingEffects` z `./RecordingEffects.js`.

**Po (`RecordingEffects.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';
import type { Effects } from './Effects.js';

/**
 * Nagrywa zamiary kandydata w formacie dziennika infrastruktury,
 * niczego nie wysyła, nie obciąża i nie zapisuje.
 */
export class RecordingEffects implements Effects {
  private readonly recordedList: string[] = [];

  sendMail(to: string, text: string): void {
    this.recordedList.push(`MAIL ${to}: ${text}`);
  }

  charge(card: string, amount: Money): void {
    this.recordedList.push(`CHARGE ${card}: ${amount.toString()}`);
  }

  save(row: string): void {
    this.recordedList.push(`SAVE ${row}`);
  }

  recorded(): readonly string[] {
    return Object.freeze([...this.recordedList]);
  }
}
```

**Przed (`ShadowBooking.ts`):**

```typescript
constructor(infra: Infrastructure) {
  this.legacy = new LegacyBookingFlow(infra);
  this.candidate = new NewBookingFlow(new RealEffects(infra));
}

book(request: BookingRequest): string {
  const result = this.legacy.book(request);
  try {
    const shadow = this.candidate.book(request);
    if (shadow !== result) {
      this.divergenceList.push('legacy: ' + result + ' | kandydat: ' + shadow);
    }
```

**Po (`ShadowBooking.ts`, cały plik bez komentarzy):**

```typescript
import type { BookingRequest } from '../BookingRequest.js';
import type { Infrastructure } from '../Infrastructure.js';
import { LegacyBookingFlow } from './LegacyBookingFlow.js';
import { NewBookingFlow } from './NewBookingFlow.js';
import { RecordingEffects } from './RecordingEffects.js';

export class ShadowBooking {
  private readonly legacy: LegacyBookingFlow;
  private readonly divergenceList: string[] = [];

  constructor(private readonly infra: Infrastructure) {
    this.legacy = new LegacyBookingFlow(infra);
  }

  book(request: BookingRequest): string {
    const before = this.infra.log().length;
    const result = this.legacy.book(request);
    const legacyEffects = this.infra.log().slice(before);
    try {
      const recorder = new RecordingEffects();
      const shadow = new NewBookingFlow(recorder).book(request);
      this.compare('wynik', [result], [shadow]);
      this.compare('efekty', legacyEffects, recorder.recorded());
    } catch (failure) {
      this.divergenceList.push('kandydat: ' + (failure as Error).message);
    }
    return result;
  }

  private compare(what: string, legacyValues: readonly string[], candidateValues: readonly string[]): void {
    for (let i = 0; i < Math.max(legacyValues.length, candidateValues.length); i++) {
      const legacyValue = i < legacyValues.length ? legacyValues[i]! : '-';
      const candidateValue = i < candidateValues.length ? candidateValues[i]! : '-';
      if (legacyValue !== candidateValue) {
        this.divergenceList.push(what + ' legacy: ' + legacyValue + ' | kandydat: ' + candidateValue);
      }
    }
  }

  divergences(): readonly string[] {
    return Object.freeze([...this.divergenceList]);
  }
}
```

**Uruchom:** test zielony; `step2RecordsCandidateEffectsInsteadOfExecutingThem` - jeden mail, jedno obciążenie, a raport pokazuje rozbieżność w treści maila (kandydat pisze 50.00 zamiast 54.00).
**Co powiedzieć:** porównanie efektów znalazło błąd, którego porównanie wyniku nie widziało.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s04 1 2`

### Krok 3: Separate Query from Modifier - czysty plan

**Zmiany:**

1. Utwórz nowy plik `BookingPlan.ts` z klasami `Charge`, `Save`, `SendMail` (pole `kind`, metody `describe()` i `applyTo(port)`), unią `export type Effect = Charge | Save | SendMail;` i klasą `BookingPlan` (pole `result` i zamrożona lista `effects`).
2. Utwórz nowy plik `BookingPlanner.ts` i przenieś do niego z `NewBookingFlow.book` czyste obliczenie jako metodę `plan(request)`, która zwraca `new BookingPlan('OK ' + total.toString(), [new Charge(...), new Save(...), new SendMail(...)])` (Separate Query from Modifier). Klasa nie dostaje żadnego portu efektów.
3. W `NewBookingFlow.book` zostaje: policz plan (`this.planner.plan(request)`), wykonaj efekty na porcie (`plan.effects.forEach((effect) => effect.applyTo(this.effects))`) i zwróć `plan.result`.
4. W `ShadowBooking` zamień kandydata na pole `private readonly candidate = new BookingPlanner();`; w `book` porównuj `plan.result` z wynikiem legacy, a opisy efektów (`plan.effects.map((effect) => effect.describe())`) z efektami legacy. W importach miejsce `NewBookingFlow` i `RecordingEffects` zajmuje `BookingPlanner` z `./BookingPlanner.js`. Metody `compare` i `divergences` zostają bez zmian.
5. Usuń plik `RecordingEffects.ts` - po tym kroku nikt go nie używa, co potwierdza `npm run typecheck` i brak odwołań do klasy.

**Po (`BookingPlan.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';
import type { Effects } from './Effects.js';

export class Charge {
  readonly kind = 'charge';

  constructor(readonly card: string, readonly amount: Money) {}

  describe(): string {
    return `CHARGE ${this.card}: ${this.amount.toString()}`;
  }

  applyTo(port: Effects): void {
    port.charge(this.card, this.amount);
  }
}

export class Save {
  readonly kind = 'save';

  constructor(readonly row: string) {}

  describe(): string {
    return `SAVE ${this.row}`;
  }

  applyTo(port: Effects): void {
    port.save(this.row);
  }
}

export class SendMail {
  readonly kind = 'sendMail';

  constructor(readonly to: string, readonly text: string) {}

  describe(): string {
    return `MAIL ${this.to}: ${this.text}`;
  }

  applyTo(port: Effects): void {
    port.sendMail(this.to, this.text);
  }
}

/** Zamknięty zbiór efektów planu (odpowiednik sealed interface Effect). */
export type Effect = Charge | Save | SendMail;

/**
 * Wynik czystego obliczenia - odpowiedź dla klienta i lista efektów DO wykonania.
 * Efekty to dane: można je porównać, zalogować albo wykonać, ale plan sam niczego nie robi.
 */
export class BookingPlan {
  readonly effects: readonly Effect[];

  constructor(readonly result: string, effects: readonly Effect[]) {
    this.effects = Object.freeze([...effects]);
  }
}
```

**Po (`BookingPlanner.ts`, nowy plik):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { BookingRequest } from '../BookingRequest.js';
import { BookingPlan, Charge, Save, SendMail } from './BookingPlan.js';

/**
 * Separate Query from Modifier - czysta część nowej ścieżki. Nie ma dostępu do
 * żadnego portu efektów, więc w cieniu nie da się jej użyć "za mocno".
 */
export class BookingPlanner {
  private static readonly TICKET_2D = Money.of('25.00');
  private static readonly ONLINE_FEE = Money.of('2.00');

  plan(request: BookingRequest): BookingPlan {
    const tickets = BookingPlanner.TICKET_2D.times(request.tickets);
    const total = tickets.plus(BookingPlanner.ONLINE_FEE.times(request.tickets));
    return new BookingPlan('OK ' + total.toString(), [
      new Charge(request.card, total),
      new Save(request.title + ';' + request.email + ';'
        + request.tickets + ';' + total.toString()),
      new SendMail(request.email,
        'Bilety ' + request.title + ' x' + request.tickets + ', zaplacono ' + tickets.toString())]);
  }
}
```

**Przed (`NewBookingFlow.ts`):**

```typescript
export class NewBookingFlow {
  private static readonly TICKET_2D = Money.of('25.00');
  private static readonly ONLINE_FEE = Money.of('2.00');

  constructor(private readonly effects: Effects) {}

  book(request: BookingRequest): string {
    const tickets = NewBookingFlow.TICKET_2D.times(request.tickets);
    const total = tickets.plus(NewBookingFlow.ONLINE_FEE.times(request.tickets));
    this.effects.charge(request.card, total);
    this.effects.save(request.title + ';' + request.email + ';' + request.tickets + ';' + total.toString());
    this.effects.sendMail(request.email,
      'Bilety ' + request.title + ' x' + request.tickets + ', zaplacono ' + tickets.toString());
    return 'OK ' + total.toString();
  }
}
```

**Po (`NewBookingFlow.ts`, cały plik bez komentarzy):**

```typescript
import type { BookingRequest } from '../BookingRequest.js';
import { BookingPlanner } from './BookingPlanner.js';
import type { Effects } from './Effects.js';

export class NewBookingFlow {
  private readonly planner = new BookingPlanner();

  constructor(private readonly effects: Effects) {}

  book(request: BookingRequest): string {
    const plan = this.planner.plan(request);
    plan.effects.forEach((effect) => effect.applyTo(this.effects));
    return plan.result;
  }
}
```

**Przed (`ShadowBooking.ts`):**

```typescript
try {
  const recorder = new RecordingEffects();
  const shadow = new NewBookingFlow(recorder).book(request);
  this.compare('wynik', [result], [shadow]);
  this.compare('efekty', legacyEffects, recorder.recorded());
}
```

**Po (`ShadowBooking.ts`):**

```typescript
import type { BookingRequest } from '../BookingRequest.js';
import type { Infrastructure } from '../Infrastructure.js';
import { BookingPlanner } from './BookingPlanner.js';
import { LegacyBookingFlow } from './LegacyBookingFlow.js';

export class ShadowBooking {
  private readonly legacy: LegacyBookingFlow;
  private readonly candidate = new BookingPlanner();
  private readonly divergenceList: string[] = [];

  constructor(private readonly infra: Infrastructure) {
    this.legacy = new LegacyBookingFlow(infra);
  }

  book(request: BookingRequest): string {
    const before = this.infra.log().length;
    const result = this.legacy.book(request);
    const legacyEffects = this.infra.log().slice(before);
    try {
      const plan = this.candidate.plan(request);
      this.compare('wynik', [result], [plan.result]);
      const planned = plan.effects.map((effect) => effect.describe());
      this.compare('efekty', legacyEffects, planned);
    } catch (failure) {
      this.divergenceList.push('kandydat: ' + (failure as Error).message);
    }
    return result;
  }

  ...
}
```

**Uruchom:** test zielony; `step3ComparesAPurePlanAndNeverTouchesInfrastructure`.
**Co powiedzieć:** typ gwarantuje bezpieczeństwo: `BookingPlanner` nie ma dostępu do portu efektów, więc w cieniu nie da się go użyć "za mocno".
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s04 2 3`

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
**Katalog:** `typescript/src/workshop/m8/s05_boyscout` · **Test:** `scripts/warsztat.sh --lang ts test m8/s05` (`S05EquivalenceTest.test.ts`, `S05SolutionTest.test.ts`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `TicketPrinter.print` i tak otwieramy dla nowej linii "Sala", a kod ma nazwy `s`, `d`, `x` i ręczne sklejanie listy miejsc. Najpierw pokazujemy antyprzykład "skoro już tu jestem", który po cichu zmienia wydruk, a potem robimy małą poprawę tylko w tej metodzie.

**Zasada:** Boy Scout Rule mówi: dotykany kod zostaw w nieco lepszym stanie - to heurystyka, nie licencja na przebudowę. Poprawa jest mała, lokalna, dotyczy kodu bieżącej zmiany i nie zmienia zachowania; zmiana reguły biznesowej pod etykietą sprzątania to nadużycie.

**Efekt:** Metoda ma czytelne nazwy, `join`, tablicę linii i `phoneLine`, a test równoważności potwierdza identyczny wydruk. Sortowanie miejsc czy małe litery w e-mailu mogą być dobrymi pomysłami, ale trafiają do osobnego commita jako świadoma zmiana zachowania.

**Różnica względem Javy:** javowy `StringBuilder` zamiast konkatenacji ma w TypeScripcie idiomatyczny odpowiednik: tablicę linii złączoną `join` (w kroku 2 literał tablicy z szablonami tekstowymi). Antyprzykład w kroku 1 jest taki sam jak w Javie: sortowanie miejsc, `toLowerCase()` e-maila i pominięta linia "Tel".

### Co widzimy

`start/TicketPrinter.ts` - metodę `print` trzeba i tak otworzyć, bo w sprincie dochodzi linia "Sala". Kod ma nazwy `s`, `d`, `x`, konkatenację w pętli i ręczne sklejanie listy miejsc. Kusi, żeby "posprzątać wszystko".

```typescript
let x = '';
for (let i = 0; i < t.seats.length; i++) {
  if (i > 0) {
    x = x + ', ';
  }
  x = x + t.seats[i]!;
}
```

### Krok 1: nadużycie - "skoro już tu jestem"

**Zmiany:**

1. Antyprzykładu nie piszemy na żywo - wstaw gotowy snapshot: `scripts/warsztat.sh --lang ts jump m8/s05 1`.
2. W `print` obok dobrych ruchów (nazwa `ticket`, tablica linii, `join`) przemycono trzy zmiany zachowania: miejsca są sortowane (`[...ticket.seats].sort()`), e-mail przechodzi na małe litery (`toLowerCase()`), a linia "Tel" znika, gdy klient nie podał telefonu.
3. Dodatkowo kwota jest drukowana przez `Money` zamiast `toFixed(2)` - stąd importy `Decimal` z `decimal.js` i `Money` z `../../../shared/Money.js`.

**Przed (`TicketPrinter.ts`):**

```typescript
import type { Ticket } from '../Ticket.js';

export class TicketPrinter {
  print(t: Ticket): string {
    let s = '';
    s = s + 'Film: ' + t.title + '\n';
    const d = t.start.toLocalDate().toString() + ' ' + t.start.toLocalTime().toString();
    s = s + 'Seans: ' + d + '\n';
    let x = '';
    for (let i = 0; i < t.seats.length; i++) {
      if (i > 0) {
        x = x + ', ';
      }
      x = x + t.seats[i]!;
    }
    s = s + 'Miejsca: ' + x + '\n';
    s = s + 'Klient: ' + t.email.trim() + '\n';
    if (t.phone != null) {
      s = s + 'Tel: ' + t.phone + '\n';
    } else {
      s = s + 'Tel: -\n';
    }
    s = s + 'Do zaplaty: ' + t.total.toFixed(2) + '\n';
    return s;
  }
}
```

**Po (`TicketPrinter.ts`):**

```typescript
import { Decimal } from 'decimal.js';

import { Money } from '../../../shared/Money.js';
import type { Ticket } from '../Ticket.js';

export class TicketPrinter {
  print(ticket: Ticket): string {
    const lines: string[] = [];
    lines.push(`Film: ${ticket.title}`);
    lines.push(`Seans: ${ticket.start.toLocalDate().toString()} ${ticket.start.toLocalTime().toString()}`);
    const sortedSeats = [...ticket.seats].sort();
    lines.push(`Miejsca: ${sortedSeats.join(', ')}`);
    lines.push(`Klient: ${ticket.email.trim().toLowerCase()}`);
    if (ticket.phone != null) {
      lines.push(`Tel: ${ticket.phone}`);
    }
    lines.push(`Do zaplaty: ${new Money(new Decimal(ticket.total)).toString()}`);
    return lines.map((line) => line + '\n').join('');
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m8/s05` - równoważność czerwona w trzech przypadkach (m.in. `A9, A10` staje się `A10, A9`). `S05SolutionTest` → `abusiveCleanupChangesBehaviourInThreeCases` dokumentuje, które.
**Co powiedzieć:** każda z tych zmian może być dobrym pomysłem, ale to decyzje biznesowe, nie sprzątanie. Cofamy: `scripts/warsztat.sh --lang ts reset m8/s05`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s05 0 1`

### Krok 2: poprawna, mała poprawa

**Zmiany:**

1. Pracujemy znów na `start` (krok 1 został cofnięty). Zmień nazwę parametru `t` na `ticket` (Rename); zmienne `s`, `d` i `x` znikają razem z konkatenacją.
2. Pętlę sklejającą miejsca zastąp wyrażeniem `ticket.seats.join(', ')`.
3. Zbuduj wydruk z literału tablicy linii złączonego `.map((line) => line + '\n').join('')` zamiast doklejania do zmiennej.
4. Wydziel linię telefonu do prywatnej statycznej metody `phoneLine(ticket)` (Extract Method) - zachowanie `Tel: -` bez telefonu zostaje bez zmian. Import `Ticket` zostaje jedynym importem pliku.

**Przed (`TicketPrinter.ts`):** kod `start` - pełna metoda `print` jest w bloku Przed kroku 1.

**Po (`TicketPrinter.ts`):**

```typescript
import type { Ticket } from '../Ticket.js';

export class TicketPrinter {
  print(ticket: Ticket): string {
    return [
      `Film: ${ticket.title}`,
      `Seans: ${ticket.start.toLocalDate().toString()} ${ticket.start.toLocalTime().toString()}`,
      `Miejsca: ${ticket.seats.join(', ')}`,
      `Klient: ${ticket.email.trim()}`,
      TicketPrinter.phoneLine(ticket),
      `Do zaplaty: ${ticket.total.toFixed(2)}`,
    ].map((line) => line + '\n').join('');
  }

  private static phoneLine(ticket: Ticket): string {
    return 'Tel: ' + (ticket.phone != null ? ticket.phone : '-');
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** tylko dotykana metoda, bez zmiany kontraktu, diff do przejrzenia w minutę. Nowa linia "Sala" to osobny commit (patrz s06).
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s05 0 2`

### Rozwiązanie i uzasadnienie

Boy Scout Rule to heurystyka: mała, lokalna, weryfikowalna poprawa w kodzie bieżącej zmiany. Test różnicowy (start kontra krok) jest bezstronnym arbitrem, czy "sprzątanie" nie zmieniło zachowania.

### Pułapki

- Zmiana zachowania pod etykietą refaktoryzacji.
- Masowe formatowanie całego pliku razem z poprawką - recenzent nie znajdzie zmiany merytorycznej.
- "Sprzątanie" cudzego modułu bez uzgodnienia.

### Pytanie do sali

Posortowane miejsca są czytelniejsze. Jak wprowadzić tę zmianę uczciwie?

## Scena s06. Seria małych zmian gotowych do przeglądu

**Temat ze slajdów:** 8.3. Małe zestawy zmian: jedna intencja
**Katalog:** `typescript/src/workshop/m8/s06_reviewableseries` · **Test:** `scripts/warsztat.sh --lang ts test m8/s06` (`S06EquivalenceTest.test.ts`, `S06SolutionTest.test.ts`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `PriceList.price` ma dostać "Tani wtorek" (NORMAL -20% we wtorek), a zniżki są wplecione w jedną metodę i nie widzą daty. Zamiast jednego commita "porządki + tani wtorek" robimy serię: Extract Method, Change Signature, a dopiero potem nowa reguła.

**Zasada:** Dobry zestaw zmian ma jedną intencję, własny dowód i zielony build po integracji. Refaktoryzację oddziela się od zmiany funkcjonalnej, formatowanie od logiki, a diff automatyczny od ręcznego - najpierw ułatw zmianę, potem zrób łatwą zmianę.

**Efekt:** Dwa pierwsze commity dowodzi test równoważności, a trzeci świadomie zmienia zachowanie: test różnicowy pokazuje, że zmieniło się dokładnie 12 przypadków, wszystkie NORMAL we wtorek. Kosztem jest więcej commitów, ale recenzent sprawdza w każdym tylko jedną rzecz.

**Różnica względem Javy:** start liczy na `Decimal` z biblioteki `decimal.js` (odpowiednik `BigDecimal`), a wydzielone metody to `private static` z instrukcją `switch` i `return` w każdym `case` (TypeScript nie ma wyrażenia `switch`).

### Co widzimy

`start/PriceList.ts` - metoda `price` ma dostać promocję "Tani wtorek": bilet NORMAL -20% ceny bazowej we wtorek. Zniżki są wplecione w jedną metodę i zależą tylko od typu biletu, a nowa reguła potrzebuje daty. Pokusa: jeden commit "porządki + tani wtorek".

```typescript
let d: Decimal;
if (q.type === 'STUDENT') {
  d = p.times(new Decimal('0.25'));
} else if ...
```

### Krok 1: commit 1 - refaktoryzacja (Extract Method)

**Zmiany:**

1. Wydziel wybór ceny bazowej do prywatnej statycznej metody `basePrice(format: string): Money` z `switch` i `return` w każdym `case` (Extract Method).
2. Wydziel wybór zniżki do `discountPercent(type: string): number` zwracającej procent (Extract Method).
3. Przejdź z `Decimal` na `Money`: `Money.of('40.00')` itd., zniżka to `base.minus(base.percent(...))`, a rabat poranny i dopłata VIP to `Money.of('5.00')` i `Money.of('10.00')`. Parametr `q` zmienia nazwę na `query` (Rename); import `Decimal` z `decimal.js` znika.

**Przed (`PriceList.ts`):**

```typescript
import { Decimal } from 'decimal.js';

import { Money } from '../../../shared/Money.js';
import type { TicketQuery } from '../TicketQuery.js';

export class PriceList {
  price(q: TicketQuery): Money {
    let p: Decimal;
    if (q.format === 'IMAX') {
      p = new Decimal('40.00');
    } else if (q.format === '3D') {
      p = new Decimal('32.00');
    } else {
      p = new Decimal('25.00');
    }
    let d: Decimal;
    if (q.type === 'STUDENT') {
      d = p.times(new Decimal('0.25'));
    } else if (q.type === 'SENIOR') {
      d = p.times(new Decimal('0.30'));
    } else if (q.type === 'CHILD') {
      d = p.times(new Decimal('0.40'));
    } else {
      d = new Decimal(0);
    }
    p = p.minus(d);
    if (q.start.hour < 12) {
      p = p.minus(new Decimal('5.00'));
    }
    if (q.row >= 10) {
      p = p.plus(new Decimal('10.00'));
    }
    return new Money(p);
  }
}
```

**Po (`PriceList.ts`):**

```typescript
import { Money } from '../../../shared/Money.js';
import type { TicketQuery } from '../TicketQuery.js';

export class PriceList {
  price(query: TicketQuery): Money {
    const base = PriceList.basePrice(query.format);
    let price = base.minus(base.percent(PriceList.discountPercent(query.type)));
    if (query.start.hour < 12) {
      price = price.minus(Money.of('5.00'));
    }
    if (query.row >= 10) {
      price = price.plus(Money.of('10.00'));
    }
    return price;
  }

  private static basePrice(format: string): Money {
    switch (format) {
      case 'IMAX': return Money.of('40.00');
      case '3D': return Money.of('32.00');
      default: return Money.of('25.00');
    }
  }

  private static discountPercent(type: string): number {
    switch (type) {
      case 'STUDENT': return 25;
      case 'SENIOR': return 30;
      case 'CHILD': return 40;
      default: return 0;
    }
  }
}
```

**Uruchom:** test zielony - równoważność na przypadkach, w tym wtorkowych.
**Co powiedzieć:** opis commita: "refaktoryzacja, bez zmiany zachowania, dowód: S06EquivalenceTest". Recenzent sprawdza tylko mechanikę.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s06 0 1`

### Krok 2: commit 2 - refaktoryzacja przygotowawcza (Change Signature)

**Zmiany:**

1. Zmień sygnaturę `discountPercent`: zamiast `type: string` metoda przyjmuje całe `query: TicketQuery` (Change Signature, ręcznie), bo następna reguła potrzebuje daty.
2. W ciele metody `switch (query.type)`, w `price` wywołanie `discountPercent(query)`; pominięte wywołania pokaże `npm run typecheck`.

**Przed:**

```typescript
private static discountPercent(type: string): number {
  switch (type) {
    case 'STUDENT': return 25;
    case 'SENIOR': return 30;
    case 'CHILD': return 40;
    default: return 0;
  }
}
```

**Po (`PriceList.ts`, zmienione fragmenty):**

```typescript
    let price = base.minus(base.percent(PriceList.discountPercent(query)));
...
  private static discountPercent(query: TicketQuery): number {
    switch (query.type) {
      case 'STUDENT': return 25;
      case 'SENIOR': return 30;
      case 'CHILD': return 40;
      default: return 0;
    }
  }
```

**Uruchom:** test zielony.
**Co powiedzieć:** "make the change easy, then make the easy change". Ten commit nadal nie zmienia zachowania.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s06 1 2`

### Krok 3: commit 3 - zmiana zachowania

**Zmiany:**

1. Dodaj stałą `private static readonly CHEAP_TUESDAY_PERCENT = 20` i prywatną statyczną metodę `isCheapTuesday(query)` sprawdzającą `query.start.dayOfWeek === 'TUESDAY'`.
2. W gałęzi `default` metody `discountPercent` zwróć `PriceList.isCheapTuesday(query) ? PriceList.CHEAP_TUESDAY_PERCENT : 0` zamiast `0`. Metody `price` i `basePrice` bez zmian.

**Przed:**

```typescript
private static discountPercent(query: TicketQuery): number {
  switch (query.type) {
    case 'STUDENT': return 25;
    case 'SENIOR': return 30;
    case 'CHILD': return 40;
    default: return 0;
  }
}
```

**Po (`PriceList.ts`, nowe i zmienione fragmenty):**

```typescript
export class PriceList {
  private static readonly CHEAP_TUESDAY_PERCENT = 20;
...
  private static discountPercent(query: TicketQuery): number {
    switch (query.type) {
      case 'STUDENT': return 25;
      case 'SENIOR': return 30;
      case 'CHILD': return 40;
      default: return PriceList.isCheapTuesday(query) ? PriceList.CHEAP_TUESDAY_PERCENT : 0;
    }
  }

  private static isCheapTuesday(query: TicketQuery): boolean {
    return query.start.dayOfWeek === 'TUESDAY';
  }
}
```

**Uruchom:** test zielony; `S06SolutionTest` → `cheapTuesdayGivesNormalTicketTwentyPercentOff` (2D wtorek 20.00) i `behaviourChangeIsLimitedToNormalTicketsOnTuesday` - na siatce 336 przypadków zmieniło się dokładnie 12, wszystkie NORMAL we wtorek.
**Co powiedzieć:** diff to kilka linii. Test różnicowy commitu 2 kontra 3 mówi recenzentowi dokładnie, gdzie zmieniło się zachowanie.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s06 2 3`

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
**Katalog:** `typescript/src/workshop/m8/s07_adr` · **Test:** `scripts/warsztat.sh --lang ts test m8/s07` (`S07EquivalenceTest.test.ts`, `S07SolutionTest.test.ts`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** ADR-0007 mówi, że cennik nie zależy od `notification` i nie trzyma kwot w `number`, a cennik w `start` sam wysyła mail o rabacie grupowym i liczy w `number`. Cennik zaczyna zwracać `Quote` z informacją o rabacie, mail wysyła `BookingService`, a kwoty przechodzą na `Money`.

**Zasada:** ADR zapisuje decyzję o trwałym wpływie: kontekst, opcje, decyzję i konsekwencje - to dokument historyczny, którego się nie edytuje, tylko zastępuje nowym. Regułę z ADR warto uczynić wykonywalną, żeby build pilnował jej na co dzień. Nie pisze się ADR dla każdego Rename.

**Efekt:** `ArchitectureRules` zwraca pustą listę naruszeń, a maile i odpowiedzi są takie same jak przed zmianą. Reguła tekstowa ma swoje granice (dynamiczny `import()`, re-eksport z innego katalogu albo kwota w `number` pod inną nazwą ją ominą) i ADR opisuje to w konsekwencjach.

**Różnica względem Javy:** reguły działają na tekście plików `.ts`. R1 zakazuje linii `import ... '.../notification/...'` w katalogu `pricing`. R2 w Javie szuka słowa `double`; w TypeScripcie `number` jest też typem liczby sztuk, która w kroku 2 zostaje, więc reguła zakazuje adnotacji `number` przy nazwie kwoty (`total`, `sum`, `price`, `amount`, `unitPrice`). ADR mówi o "katalogu" zamiast "pakietu" i o pakiecie npm (workspace) zamiast modułu Maven. Enum reguł z polami (`ArchitectureRules.Rule`) to klasa `Rule` ze statycznymi instancjami i metodą `values()`. Naruszenie R1 w starcie wskazuje `TicketPricing.ts:1` (w Javie `:3`, bo import stoi pod linią `package`).

### Co widzimy

Obok kodu sceny leży `ADR-0007-cennik-jako-czysty-modul.md` (status: Zaakceptowana) z dwiema regułami: **R1** katalog `pricing` nie zależy od katalogu `notification`, **R2** `pricing` nie używa `number` do kwot. `ArchitectureRules` to wykonywalny model tych reguł. W `start` cennik sam wysyła mail o rabacie grupowym i liczy w `number`:

```typescript
import type { GroupMailer } from '../notification/GroupMailer.js';
...
total(organizer: string, tickets: number, unitPrice: number): number {
  ...
  this.mailer.groupDiscountGranted(organizer, tickets);
```

### Krok 1: spełnienie R1 - wynik zamiast efektu

**Zmiany:**

1. Nowy plik `pricing/Quote.ts`: klasa `Quote` z polami `readonly total: number` i `readonly groupDiscount: boolean`.
2. W `TicketPricing` zmień sygnaturę `total(organizer, tickets, unitPrice): number` na `total(tickets, unitPrice): Quote` - parametr `organizer` znika, a informacja o rabacie wraca w polu `groupDiscount` (Change Signature, ręcznie; wywołania wskaże `npm run typecheck`).
3. Usuń z `TicketPricing` konstruktor z polem `mailer` i import `GroupMailer` - cennik przestaje zależeć od katalogu `notification`.
4. W `BookingService.book` twórz `TicketPricing` bez argumentu, a wywołanie `mailer.groupDiscountGranted(organizer, tickets)` wykonuj po wycenie, gdy `quote.groupDiscount` jest prawdziwe. (`GroupMailer` zostaje bez zmian; w snapshotach zmienia się tylko jego komentarz wariantu.)

**Przed (`pricing/TicketPricing.ts`):**

```typescript
import type { GroupMailer } from '../notification/GroupMailer.js';

export class TicketPricing {
  constructor(private readonly mailer: GroupMailer) {}

  total(organizer: string, tickets: number, unitPrice: number): number {
    let sum = unitPrice * tickets;
    if (tickets >= 10) {
      sum = sum - sum * 0.10;
      this.mailer.groupDiscountGranted(organizer, tickets);
    }
    return Math.round(sum * 100) / 100.0;
  }
}
```

**Przed (`BookingService.ts`, pola i metoda `book`):**

```typescript
export class BookingService {
  private readonly mailer = new GroupMailer();
  private readonly pricing = new TicketPricing(this.mailer);

  book(organizer: string, tickets: number, format: string): string {
    const unitPrice = BookingService.unitPrice(format);
    const total = this.pricing.total(organizer, tickets, unitPrice);
    return 'DO ZAPLATY ' + total.toFixed(2);
  }
```

**Po (`pricing/Quote.ts`, nowy plik):**

```typescript
/** Wynik cennika niesie informację o rabacie - zamiast efektu ubocznego mamy daną. */
export class Quote {
  constructor(readonly total: number, readonly groupDiscount: boolean) {}
}
```

**Po (`pricing/TicketPricing.ts`):**

```typescript
import { Quote } from './Quote.js';

export class TicketPricing {
  total(tickets: number, unitPrice: number): Quote {
    let sum = unitPrice * tickets;
    const groupDiscount = tickets >= 10;
    if (groupDiscount) {
      sum = sum - sum * 0.10;
    }
    return new Quote(Math.round(sum * 100) / 100.0, groupDiscount);
  }
}
```

**Po (`BookingService.ts`, pola i metoda `book`; importy i reszta pliku bez zmian):**

```typescript
export class BookingService {
  private readonly mailer = new GroupMailer();
  private readonly pricing = new TicketPricing();

  book(organizer: string, tickets: number, format: string): string {
    const unitPrice = BookingService.unitPrice(format);
    const quote = this.pricing.total(tickets, unitPrice);
    if (quote.groupDiscount) {
      this.mailer.groupDiscountGranted(organizer, tickets);
    }
    return 'DO ZAPLATY ' + quote.total.toFixed(2);
  }
```

**Uruchom:** test zielony; `step1RemovesDependencyOnNotification` - zostało tylko naruszenie `ADR-0007/R2`.
**Co powiedzieć:** naruszenie w teście prowadzi wprost do identyfikatora decyzji i jej uzasadnienia.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s07 0 1`

### Krok 2: spełnienie R2 - Money

**Zmiany:**

1. Zmień typ pola `Quote.total` i parametru `unitPrice` w `TicketPricing.total` z `number` na `Money` (Type Migration, ręcznie); przez kolejne miejsca prowadzi `npm run typecheck`. Oba pliki `pricing` dostają `import type { Money } from '../../../../shared/Money.js'`.
2. Obliczenia przechodzą na `Money`: `unitPrice.times(tickets)` i `sum.minus(sum.percent(...))`; próg i procent rabatu wydziel do stałych `GROUP_SIZE = 10` i `GROUP_DISCOUNT_PERCENT = 10`.
3. W `BookingService` metoda `unitPrice(format)` zwraca `Money` (`Money.of('40.00')`, `Money.of('32.00')`, `Money.of('25.00')`), a odpowiedź formatuje `quote.total.toString()` zamiast `toFixed(2)`; dochodzi `import { Money } from '../../../shared/Money.js'`. (`GroupMailer` nadal bez zmian.)

**Przed (`pricing/TicketPricing.ts`, metoda `total`):**

```typescript
total(tickets: number, unitPrice: number): Quote {
  let sum = unitPrice * tickets;
  const groupDiscount = tickets >= 10;
  if (groupDiscount) {
    sum = sum - sum * 0.10;
  }
  return new Quote(Math.round(sum * 100) / 100.0, groupDiscount);
}
```

**Przed (`BookingService.ts`, metoda `unitPrice`):**

```typescript
private static unitPrice(format: string): number {
  switch (format) {
    case 'IMAX': return 40.00;
    case '3D': return 32.00;
    default: return 25.00;
  }
}
```

**Po (`pricing/Quote.ts`):**

```typescript
import type { Money } from '../../../../shared/Money.js';

export class Quote {
  constructor(readonly total: Money, readonly groupDiscount: boolean) {}
}
```

**Po (`pricing/TicketPricing.ts`):**

```typescript
import type { Money } from '../../../../shared/Money.js';
import { Quote } from './Quote.js';

export class TicketPricing {
  private static readonly GROUP_SIZE = 10;
  private static readonly GROUP_DISCOUNT_PERCENT = 10;

  total(tickets: number, unitPrice: Money): Quote {
    let sum = unitPrice.times(tickets);
    const groupDiscount = tickets >= TicketPricing.GROUP_SIZE;
    if (groupDiscount) {
      sum = sum.minus(sum.percent(TicketPricing.GROUP_DISCOUNT_PERCENT));
    }
    return new Quote(sum, groupDiscount);
  }
}
```

**Po (`BookingService.ts`, zmienione miejsca):**

```typescript
import { Money } from '../../../shared/Money.js';
...
    return 'DO ZAPLATY ' + quote.total.toString();
...
  private static unitPrice(format: string): Money {
    switch (format) {
      case 'IMAX': return Money.of('40.00');
      case '3D': return Money.of('32.00');
      default: return Money.of('25.00');
    }
  }
```

**Uruchom:** test zielony; `step2CompliesWithTheDecision` - pusta lista naruszeń.
**Co powiedzieć:** moduł jest zgodny z decyzją, a test pilnuje, żeby tak zostało.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s07 1 2`

### Rozwiązanie i uzasadnienie

ADR opisuje kontekst, opcje i konsekwencje (historia), a `ArchitectureRules` sprawdza regułę w każdym buildzie. `adrDocumentsEveryExecutableRule` pilnuje, żeby każda reguła w kodzie miała opis w ADR.

### Pułapki

- ADR dla każdego Rename - dokumentuje się decyzje o trwałym wpływie.
- Edycja zaakceptowanego ADR zamiast nowego zapisu, który go zastępuje.
- Reguła tekstowa ma granice: dynamiczny `import()`, re-eksport z innego katalogu albo kwota w `number` pod inną nazwą ją ominą (opisane w "Konsekwencjach").

### Pytanie do sali

Co zrobić, gdy zespół chce złamać R2 dla jednego przypadku (np. statystyk)? Wyjątek w teście czy nowy ADR?

## Scena s08. Bramka kompilatora - opcje strict i ostrzeżenia jako błędy

**Temat ze slajdów:** 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka
**Katalog:** `typescript/src/workshop/m8/s08_compilergate` · **Test:** `scripts/warsztat.sh --lang ts test m8/s08` (`S08EquivalenceTest.test.ts`, `S08SolutionTest.test.ts`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** Kod `start` nie przechodzi bramki `CompilerGate` (opcje ostrzejsze niż build projektu, każde ostrzeżenie to błąd): surowy `new Map()` i niesprawdzone asercje `as` w `SeatMap`, przestarzałe przeciążenie `PriceTable.basePrice(format: number)` i celowy przelot w `switch`. Usuwamy ostrzeżenia po jednej kategorii na krok: argumenty typu, nowe przeciążenie, osobna funkcja z `return` w każdym `case`.

**Zasada:** Bramka kompilatora traktuje ostrzeżenia jak błędy i zwraca strukturalną diagnostykę, więc test może wymagać zera ostrzeżeń albo braku nowych. W dużym legacy nie włącza się jej nagle: najpierw stan bazowy, potem "brak nowych naruszeń" i stopniowa redukcja, a tłumienie tylko wąskie i uzasadnione.

**Efekt:** Bramka przechodzi z zerem ostrzeżeń, a raport działa tak samo, z intencją "IMAX ma też Dolby" zapisaną wprost w `switch`. Przestarzałe przeciążenie zostaje w `PriceTable`, dopóki ktoś może je wołać spoza repozytorium.

**Różnica względem Javy:** w miejsce `javax.tools` z `--release 25 -Xlint:all -Werror` bramka używa API kompilatora TypeScript z pakietu `typescript-api` (alias npm na TypeScript 5.9 z klasycznym API kompilatora; sam projekt buduje pakiet `typescript` w wersji 7): `ts.createProgram` w pamięci z `strict` i dodatkowo `noUnusedLocals`, `noUnusedParameters`, `noImplicitReturns`, `noPropertyAccessFromIndexSignature`, `noFallthroughCasesInSwitch`, `allowUnreachableCode: false`. TypeScript sam nie zgłasza surowych typów, niesprawdzonych rzutowań ani użycia przestarzałego API, więc te trzy kategorie bramka wykrywa własnym przejściem po AST z `TypeChecker` - nazwy kategorii zostały takie jak w Javie: `rawtypes` (`new Map()` bez argumentów typu, uzupełnionych jako `any`), `unchecked` (asercja `as` na wartości typu `any`), `deprecation` (wywołanie sygnatury z tagiem `@deprecated`; w TypeScripcie przestarzałe może być pojedyncze przeciążenie, jak `basePrice(int)` w Javie), `fallthrough` (TS7029). Build projektu też ma `noFallthroughCasesInSwitch`, więc w `start`, `step1` i `step2` przelot jest wyciszony `// @ts-expect-error` - a bramka świadomie nie honoruje tych dyrektyw.

### Co widzimy

`CompilerGate.check(dir)` kompiluje wszystkie pliki `.ts` wariantu przez `typescript-api` i zwraca `Result` z werdyktem i strukturalną diagnostyką (`Warning`: kategoria, plik, linia). Host kompilatora podmienia dyrektywy `@ts-expect-error`/`@ts-ignore` przed kompilacją, więc wyciszenie w kodzie nie przepuszcza ostrzeżenia. Kod `start` nie przechodzi: `SeatMap` na surowym `Map` z asercjami `as` (rawtypes, unchecked), `OccupancyReport` woła przestarzałe przeciążenie `PriceTable.basePrice(format: number)` (deprecation) i celowo przelatuje z IMAX do 3D w `switch` (fallthrough).

```typescript
private readonly seatsByRow = new Map();
...
switch (format) {
  // @ts-expect-error TS7029 - celowy przelot: IMAX ma też dźwięk Dolby
  case 3:
    features = features + 'duzy ekran, ';
  case 2:
    features = features + 'dzwiek Dolby';
    break;
```

### Krok 1: argumenty typu zamiast surowego Map

**Zmiany:**

1. W `SeatMap` dopisz argumenty typu na polu: `new Map<number, string[]>()` zamiast surowego `new Map()`.
2. W `take` zastąp sprawdzanie `undefined` wyrażeniem `this.seatsByRow.get(row) ?? []` i usuń asercję `as string[] | undefined`.
3. W `takenPerRow` zbuduj wynik z posortowanych wpisów mapy bez asercji `as number` i `as string[]` - kompilator zna już typy. (`OccupancyReport` i `PriceTable` bez zmian; w snapshotach zmieniają się tylko ich komentarze wariantów.)

**Przed (`SeatMap.ts`):**

```typescript
export class SeatMap {
  private readonly seatsByRow = new Map();

  take(seat: string): void {
    const row = Number.parseInt(seat.substring(1), 10);
    let seats = this.seatsByRow.get(row) as string[] | undefined;
    if (seats === undefined) {
      seats = [];
      this.seatsByRow.set(row, seats);
    }
    seats.push(seat);
  }

  takenPerRow(): Map<number, number> {
    const result = new Map<number, number>();
    for (const row of [...this.seatsByRow.keys()].sort((a, b) => a - b)) {
      result.set(row as number, (this.seatsByRow.get(row) as string[]).length);
    }
    return result;
  }
}
```

**Po (`SeatMap.ts`):**

```typescript
export class SeatMap {
  private readonly seatsByRow = new Map<number, string[]>();

  take(seat: string): void {
    const row = Number.parseInt(seat.substring(1), 10);
    const seats = this.seatsByRow.get(row) ?? [];
    this.seatsByRow.set(row, seats);
    seats.push(seat);
  }

  takenPerRow(): Map<number, number> {
    return new Map([...this.seatsByRow]
      .sort(([a], [b]) => a - b)
      .map(([row, seats]) => [row, seats.length]));
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m8/s08` - zostają kategorie `deprecation`, `fallthrough`.
**Co powiedzieć:** jedna kategoria ostrzeżeń na krok - łatwy przegląd, łatwe wycofanie.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s08 0 1`

### Krok 2: nowe API zamiast przestarzałego

**Zmiany:**

1. W `OccupancyReport.describe` zamień w `return` argument wywołania `PriceTable.basePrice(format)` na istniejącą już zmienną `name` - wywołanie trafia do przeciążenia `basePrice(format: string)`, a przestarzałe przeciążenie z tagiem `@deprecated` przestaje być używane.
2. Samo przestarzałe przeciążenie `basePrice(format: number)` zostaje w `PriceTable` - usuniemy je dopiero, gdy nikt go nie woła. (To jedyna zmiana kodu w tym kroku; `SeatMap` i `PriceTable` zmieniają w snapshotach tylko komentarze wariantów.)

**Przed:**

```typescript
const name = format === 3 ? 'IMAX' : format === 2 ? '3D' : '2D';
return name + ' [' + features + '], cena ' + PriceTable.basePrice(format)
  + ' zl, zajete: ' + OccupancyReport.show(map.takenPerRow());
```

**Po:**

```typescript
return name + ' [' + features + '], cena ' + PriceTable.basePrice(name)
  + ' zl, zajete: ' + OccupancyReport.show(map.takenPerRow());
```

**Uruchom:** test zielony; zostaje tylko `[fallthrough] OccupancyReport.ts:13` (TypeScript wskazuje `case`, z którego następuje przelot).
**Co powiedzieć:** przestarzałe przeciążenie usuniemy dopiero, gdy nikt go nie woła - także poza repozytorium.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s08 1 2`

### Krok 3: funkcja z return w każdym case zamiast przelotu

**Zmiany:**

1. Wydziel cały `switch` z `describe` do prywatnej statycznej metody `features(format: number): string` (Extract Method); TypeScript nie ma wyrażenia `switch`, więc to zwykła metoda.
2. W każdym `case` zamień przypisania do `features` na `return`; przelot zapisany wprost: `case 3: return 'duzy ekran, dzwiek Dolby'`, `case 2: return 'dzwiek Dolby'`, `default: return 'standard'`.
3. Usuń dyrektywę `// @ts-expect-error` - znika razem z przelotem; w `describe` zostaje `const features = OccupancyReport.features(format);`. (Metoda `show` i pozostałe pliki bez zmian.)

**Przed (`OccupancyReport.ts`, metoda `describe`):**

```typescript
describe(map: SeatMap, format: number): string {
  let features = '';
  switch (format) {
    // @ts-expect-error TS7029 - celowy przelot: IMAX ma też dźwięk Dolby
    case 3:
      features = features + 'duzy ekran, ';
    case 2:
      features = features + 'dzwiek Dolby';
      break;
    default:
      features = 'standard';
  }
  const name = format === 3 ? 'IMAX' : format === 2 ? '3D' : '2D';
  return name + ' [' + features + '], cena ' + PriceTable.basePrice(name)
    + ' zl, zajete: ' + OccupancyReport.show(map.takenPerRow());
}
```

**Po (`OccupancyReport.ts`, metody `describe` i `features`):**

```typescript
describe(map: SeatMap, format: number): string {
  const features = OccupancyReport.features(format);
  const name = format === 3 ? 'IMAX' : format === 2 ? '3D' : '2D';
  return name + ' [' + features + '], cena ' + PriceTable.basePrice(name)
    + ' zl, zajete: ' + OccupancyReport.show(map.takenPerRow());
}

private static features(format: number): string {
  switch (format) {
    case 3: return 'duzy ekran, dzwiek Dolby';
    case 2: return 'dzwiek Dolby';
    default: return 'standard';
  }
}
```

**Uruchom:** test zielony; `step3PassesTheGate` - zero ostrzeżeń, bramka przechodzi.
**Co powiedzieć:** intencja "IMAX ma też Dolby" jest teraz w kodzie, a nie w kolejności `case`.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s08 2 3`

### Rozwiązanie i uzasadnienie

Bramka zwraca strukturalne wyniki, więc test może wymagać "zero ostrzeżeń" albo "nie więcej niż stan bazowy". Ciekawostka z implementacji: w Javie z `-Werror` javac przerywa po fazie z pierwszym ostrzeżeniem i pełną listę trzeba zbierać drugim przebiegiem. TypeScript zbiera diagnostyki składniowe i semantyczne w jednym przebiegu, ale część kategorii (surowe typy, niesprawdzone rzutowania, przestarzałe API) nie jest diagnostyką kompilatora - bramka dokłada je własnym przejściem po AST z `TypeChecker` (`getResolvedSignature(...).getJsDocTags()` dla `@deprecated`).

### Pułapki

- Nagłe włączenie ostrzejszych opcji jako błędów w dużym legacy blokuje zespół - najpierw stan bazowy i "brak nowych naruszeń".
- `// @ts-ignore` albo `// @ts-nocheck` na całym pliku zamiast wąskiego `// @ts-expect-error` z uzasadnieniem (i bramki, która wyciszeń nie honoruje).
- Wersja TypeScriptu bramki (`typescript-api`, 5.9) nie jest wersją, którą buduje projekt - różne wersje potrafią inaczej raportować te same diagnostyki, więc obie trzeba przypiąć w `package-lock.json`.

### Pytanie do sali

Jak wprowadzić tę bramkę w projekcie z 3000 ostrzeżeń, nie blokując nikogo od jutra?

## Scena s09. Codemod na API kompilatora TypeScript

**Temat ze slajdów:** 8.5. Każde narzędzie dowodzi czegoś innego
**Katalog:** `typescript/src/workshop/m8/s09_codemod` · **Test:** `scripts/warsztat.sh --lang ts test m8/s09`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `BookCallCodemod` migruje wywołania przestarzałego przeciążenia `book(..., web: boolean, ownGlasses: boolean)` wyrażeniem regularnym, które trafia w komentarz i w `HotelService`, a gubi wywołanie rozbite na trzy linie. Zastępujemy regex wyszukiwaniem po AST, przepisujemy argumenty według pozycji z drzewa, a na końcu dopasowujemy wywołania po typach.

**Zasada:** Codemod (receptura automatyczna) to powtarzalna transformacja wielu miejsc naraz; oparty na składni i typach jest bezpieczniejszy od regexa, ale automatyzacja zwiększa też zasięg błędu receptury. Recepturę sprawdzają testy `before`/`after`, kompilacja wyniku i test idempotencji.

**Efekt:** Codemod migruje tylko wywołania rozwiązane do przestarzałej sygnatury `BookingService.book` z `cinema/BookingService.ts`, wynik kompiluje się bez ostrzeżeń, a drugie uruchomienie niczego nie zmienia. Kosztem jest sporo kodu narzędziowego, więc przy kilku miejscach szybsze bywa ręczne poprawienie wywołań z listy Find All References.

**Różnica względem Javy:** Compiler Tree API (`JavacTask.parse()`, `TreeScanner`, `Trees.getElement`) zastępuje API kompilatora TypeScript z pakietu `typescript-api`. Kroki 1 i 2 używają samego parsera (`ts.createSourceFile`, węzeł `CallExpression` z `PropertyAccessExpression` o nazwie `book` i sześcioma argumentami), a krok 3 buduje w pamięci `ts.createProgram` ze źródeł API i migrowanego pliku (jako `desk/Source.ts`) i pyta `TypeChecker.getResolvedSignature`. Przepisanie to edycje tekstu w pozycjach węzłów AST (bez `ts.transform` i printera), więc formatowanie reszty pliku zostaje. Próbka projektu jest w TypeScripcie i ma ścieżki plików (`ProjectFile { path, text }`), bo importy modułów wymagają ścieżek zamiast pakietów; przestarzała sygnatura to przeciążenie z tagiem `@deprecated`. Pierwsza linia próbki to komentarz `// desk/TicketDesk.ts` w miejscu `package desk;`, więc numery linii wywołań są jak w Javie. Test sprawdza kompilację wyniku usługą językową TypeScript: błędy to `ERROR TSxxxx`, a użycie przestarzałego API to `WARNING TS6385` (w Javie `compiler.warn.has.been.deprecated`).

### Co widzimy

`SampleProject` zawiera API kina z przestarzałym przeciążeniem `book(..., web: boolean, ownGlasses: boolean)` i nowym `book(..., channel: Channel, glasses: Glasses)`, łudząco podobne `HotelService.book(..., breakfast: boolean, parking: boolean)` oraz klienta `TicketDesk` z trzema wywołaniami: w jednej linii (11), rozbite na trzy linie (16-18) i hotelowe (22), plus komentarz ze starym przykładem (15). `start/BookCallCodemod.ts` to "grep i zamień":

```typescript
private static readonly OLD_CALL = /\bbook\(.*,\s*(true|false)\s*,\s*\w+\s*\)/;
```

Test pokazuje: regex znajduje linie 11, 15, 22 - trafia w komentarz i hotel, a gubi wywołanie wielolinijkowe.

### Krok 1: wyszukiwanie przez AST

**Zmiany:**

1. Metoda `findLines` przestaje dzielić tekst na linie. Zamiast tego parsuje źródło kompilatorem (`ts.createSourceFile`) i przechodzi drzewo składni rekurencyjną funkcją `visit` z `ts.forEachChild`.
2. Warunek z wyrażenia regularnego zastępuje metoda `looksLikeOldBook`: wywołanie na obiekcie, nazwa `book`, dokładnie sześć argumentów.
3. Numer linii bierze się z pozycji węzła w drzewie (`getLineAndCharacterOfPosition`), więc wywołanie rozbite na kilka linii ma jeden numer - linię, w której się zaczyna.
4. Metoda `rewrite` na razie się nie zmienia i nadal podmienia tekst.

**Przed (`BookCallCodemod.ts`):**

```typescript
private static readonly OLD_CALL = /\bbook\(.*,\s*(true|false)\s*,\s*\w+\s*\)/;

findLines(source: string): number[] {
  const lines: number[] = [];
  const text = source.split('\n');
  for (let i = 0; i < text.length; i++) {
    if (BookCallCodemod.OLD_CALL.test(text[i]!)) {
      lines.push(i + 1);
    }
  }
  return lines;
}
```

**Po (`BookCallCodemod.ts`):**

```typescript
findLines(source: string): number[] {
  const unit = ts.createSourceFile('Source.ts', source, ts.ScriptTarget.ES2023, true);
  const lines: number[] = [];
  const visit = (node: ts.Node): void => {
    if (ts.isCallExpression(node) && BookCallCodemod.looksLikeOldBook(node)) {
      lines.push(unit.getLineAndCharacterOfPosition(node.getStart(unit)).line + 1);
    }
    ts.forEachChild(node, visit);
  };
  visit(unit);
  return lines;
}

/** Składnia: metoda o nazwie book z sześcioma argumentami. Typu odbiorcy nie znamy. */
private static looksLikeOldBook(call: ts.CallExpression): boolean {
  return ts.isPropertyAccessExpression(call.expression)
    && call.expression.name.text === 'book'
    && call.arguments.length === 6;
}
```

(konstruktor i metoda `rewrite` bez zmian)

**Uruchom:** test zielony; `step1AstSearchFindsRealCallsIncludingMultilineOne` - linie 11, 16, 22.
**Co powiedzieć:** parser widzi wywołania metod, a nie tekst. Linia 22 to jednak nadal hotel, bo sama składnia nie mówi, jakiego typu jest obiekt, na którym wołamy `book`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s09 0 1`

### Krok 2: przepisanie według pozycji z AST

**Zmiany:**

1. Wyszukiwanie wywołań przenosimy do metody `parse`, która zwraca obiekt `Parsed` z drzewem i listą wywołań. Korzystają z niej `findLines` i `rewrite`.
2. `rewrite` nie podmienia już tekstu wzorcem. Dla każdego znalezionego wywołania tworzy dwie edycje (`Edit`), które obejmują dokładnie piąty i szósty argument.
3. Metoda `replace` zamienia literał `true` albo `false` na stałą wyliczenia, a każde inne wyrażenie na operator warunkowy, na przykład `own ? Glasses.OWN : Glasses.RENTED`.
4. Metoda `imports` dopisuje brakujące importy `Channel` i `Glasses` za ostatnim importem. Edycje stosujemy od końca pliku, żeby wcześniejsze pozycje pozostały poprawne.

**Przed (`BookCallCodemod.ts`):**

```typescript
findLines(source: string): number[] {
  const unit = ts.createSourceFile('Source.ts', source, ts.ScriptTarget.ES2023, true);
  const lines: number[] = [];
  const visit = (node: ts.Node): void => {
    if (ts.isCallExpression(node) && BookCallCodemod.looksLikeOldBook(node)) {
      lines.push(unit.getLineAndCharacterOfPosition(node.getStart(unit)).line + 1);
    }
    ts.forEachChild(node, visit);
  };
  visit(unit);
  return lines;
}

rewrite(source: string): string {
  return source
    .replace(', true, true)', ', Channel.WEB, Glasses.OWN)')
    .replace(', true, false)', ', Channel.WEB, Glasses.RENTED)')
    .replace(', false, true)', ', Channel.BOX_OFFICE, Glasses.OWN)')
    .replace(', false, false)', ', Channel.BOX_OFFICE, Glasses.RENTED)')
    .replace("import { BookingService } from '../cinema/BookingService.js';",
      "import { BookingService } from '../cinema/BookingService.js';\n"
      + "import { Channel } from '../cinema/Channel.js';\n"
      + "import { Glasses } from '../cinema/Glasses.js';");
}
```

**Po (`BookCallCodemod.ts` - typy pomocnicze):**

```typescript
interface Edit {
  readonly start: number;
  readonly end: number;
  readonly text: string;
}

interface Parsed {
  readonly unit: ts.SourceFile;
  readonly calls: readonly ts.CallExpression[];
}
```

**Po (`BookCallCodemod.ts` - metody publiczne):**

```typescript
findLines(source: string): number[] {
  const parsed = BookCallCodemod.parse(source);
  return parsed.calls.map((call) => parsed.unit.getLineAndCharacterOfPosition(call.getStart(parsed.unit)).line + 1);
}

rewrite(source: string): string {
  const parsed = BookCallCodemod.parse(source);
  const edits: Edit[] = [];
  for (const call of parsed.calls) {
    const args = call.arguments;
    edits.push(BookCallCodemod.replace(parsed.unit, args[4]!, 'Channel.WEB', 'Channel.BOX_OFFICE'));
    edits.push(BookCallCodemod.replace(parsed.unit, args[5]!, 'Glasses.OWN', 'Glasses.RENTED'));
  }
  if (edits.length === 0) {
    return source;
  }
  edits.push(BookCallCodemod.imports(parsed.unit, source));
  let result = source;
  for (const edit of [...edits].sort((a, b) => b.start - a.start)) {
    result = result.substring(0, edit.start) + edit.text + result.substring(edit.end);
  }
  return result;
}
```

**Po (`BookCallCodemod.ts` - przepisanie argumentów i importów):**

```typescript
private static replace(unit: ts.SourceFile, arg: ts.Expression, ifTrue: string, ifFalse: string): Edit {
  const start = arg.getStart(unit);
  const end = arg.getEnd();
  if (arg.kind === ts.SyntaxKind.TrueKeyword || arg.kind === ts.SyntaxKind.FalseKeyword) {
    return { start, end, text: arg.kind === ts.SyntaxKind.TrueKeyword ? ifTrue : ifFalse };
  }
  const text = unit.text.substring(start, end);
  const simple = ts.isIdentifier(arg) || ts.isPropertyAccessExpression(arg) || ts.isCallExpression(arg);
  return { start, end, text: (simple ? text : '(' + text + ')') + ' ? ' + ifTrue + ' : ' + ifFalse };
}

private static imports(unit: ts.SourceFile, source: string): Edit {
  let missing = '';
  for (const type of ['Channel', 'Glasses']) {
    const line = `import { ${type} } from '../cinema/${type}.js';`;
    if (!source.includes(line)) {
      missing += '\n' + line;
    }
  }
  const imports = unit.statements.filter(ts.isImportDeclaration);
  const at = imports[imports.length - 1]!.getEnd();
  return { start: at, end: at, text: missing };
}
```

**Po (`BookCallCodemod.ts` - wyszukiwanie wywołań):**

```typescript
private static parse(source: string): Parsed {
  const unit = ts.createSourceFile('Source.ts', source, ts.ScriptTarget.ES2023, true);
  const calls: ts.CallExpression[] = [];
  const visit = (node: ts.Node): void => {
    if (ts.isCallExpression(node) && BookCallCodemod.looksLikeOldBook(node)) {
      calls.push(node);
    }
    ts.forEachChild(node, visit);
  };
  visit(unit);
  return { unit, calls };
}
```

(konstruktor i metoda `looksLikeOldBook` bez zmian)

**Uruchom:** test zielony; `step2SyntacticRewriteBreaksTheHotelCallAndIsNotIdempotent` - wywołanie hotelowe zostało "zmigrowane" i kod się nie kompiluje, a drugie uruchomienie psuje już zmigrowane wywołania.
**Co powiedzieć:** automatyzacja zwiększa zasięg zmiany, a więc także zasięg błędu w recepturze. Jeden zły warunek psuje od razu wszystkie pasujące miejsca, tutaj wywołanie hotelu.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s09 1 2`

### Krok 3: dopasowanie po typach

**Zmiany:**

1. Konstruktor zapamiętuje źródła projektu (`projectSources`), które wcześniej ignorował. Bez nich kompilator nie zna typów `BookingService` i `HotelService`.
2. Metodę `parse` zastępuje `analyze`. Buduje program z migrowanego pliku i źródeł projektu (`ts.createProgram` z plikami w pamięci) i dla każdego wywołania pyta, do której sygnatury ono prowadzi (`checker.getResolvedSignature`).
3. Warunek składniowy `looksLikeOldBook` zastępuje `isOldBook`: metoda nazywa się `book`, jest oznaczona jako przestarzała i należy do klasy `BookingService` z pliku `cinema/BookingService.ts`. Hotel nie spełnia tego warunku, podobnie jak wywołania już zmigrowane.
4. Metoda `host` podaje kompilatorowi pliki projektu z pamięci, a z dysku tylko biblioteki standardowe TypeScriptu.

**Przed (`BookCallCodemod.ts`):**

```typescript
/** Źródła projektu (API) - samo parsowanie składni ich nie potrzebuje. */
constructor(_projectSources: readonly ProjectFile[]) {}

private static parse(source: string): Parsed {
  const unit = ts.createSourceFile('Source.ts', source, ts.ScriptTarget.ES2023, true);
  const calls: ts.CallExpression[] = [];
  const visit = (node: ts.Node): void => {
    if (ts.isCallExpression(node) && BookCallCodemod.looksLikeOldBook(node)) {
      calls.push(node);
    }
    ts.forEachChild(node, visit);
  };
  visit(unit);
  return { unit, calls };
}

/** Składnia: metoda o nazwie book z sześcioma argumentami. Typu odbiorcy nie znamy. */
private static looksLikeOldBook(call: ts.CallExpression): boolean {
  return ts.isPropertyAccessExpression(call.expression)
    && call.expression.name.text === 'book'
    && call.arguments.length === 6;
}
```

**Po (`BookCallCodemod.ts` - pola i konstruktor):**

```typescript
private static readonly ROOT = '/project';
private static readonly OLD_API_FILE = 'cinema/BookingService.ts';
private static readonly OLD_API_OWNER = 'BookingService';
// Migrowany plik leży obok klientów, więc importy '../cinema/...' się rozwiązują.
private static readonly SOURCE_FILE = 'desk/Source.ts';
private static readonly OPTIONS: ts.CompilerOptions = {
  target: ts.ScriptTarget.ES2023,
  module: ts.ModuleKind.ESNext,
  moduleResolution: ts.ModuleResolutionKind.Bundler,
  lib: ['lib.es2023.d.ts'],
  types: [],
  strict: true,
  noEmit: true,
};

private readonly projectSources: readonly ProjectFile[];

constructor(projectSources: readonly ProjectFile[]) {
  this.projectSources = Object.freeze([...projectSources]);
}
```

**Po (`BookCallCodemod.ts` - analiza i dopasowanie po typach):**

```typescript
private analyze(source: string): Analyzed {
  const files = new Map<string, string>();
  this.projectSources.forEach((file) => files.set(BookCallCodemod.absolute(file.path), file.text));
  const sourcePath = BookCallCodemod.absolute(BookCallCodemod.SOURCE_FILE);
  files.set(sourcePath, source);
  const program = ts.createProgram({
    rootNames: [...files.keys()],
    options: BookCallCodemod.OPTIONS,
    host: BookCallCodemod.host(files),
  });
  const checker = program.getTypeChecker();
  const unit = program.getSourceFile(sourcePath)!;
  const calls: ts.CallExpression[] = [];
  const visit = (node: ts.Node): void => {
    if (ts.isCallExpression(node) && BookCallCodemod.isOldBook(checker.getResolvedSignature(node))) {
      calls.push(node);
    }
    ts.forEachChild(node, visit);
  };
  visit(unit);
  return { unit, calls };
}

/** Typy: przestarzała sygnatura book zadeklarowana w klasie BookingService z cinema/BookingService.ts. */
private static isOldBook(signature: ts.Signature | undefined): boolean {
  const declaration = signature?.getDeclaration();
  if (declaration === undefined || !ts.isMethodDeclaration(declaration)
    || !ts.isIdentifier(declaration.name) || declaration.name.text !== 'book') {
    return false;
  }
  const owner = declaration.parent;
  return signature!.getJsDocTags().some((tag) => tag.name === 'deprecated')
    && ts.isClassDeclaration(owner)
    && owner.name?.text === BookCallCodemod.OLD_API_OWNER
    && owner.getSourceFile().fileName === BookCallCodemod.absolute(BookCallCodemod.OLD_API_FILE);
}
```

**Po (`BookCallCodemod.ts` - metody pomocnicze):**

```typescript
private static absolute(relative: string): string {
  return path.posix.join(BookCallCodemod.ROOT, relative);
}

/** Host w pamięci: pliki projektu z mapy, pliki lib.*.d.ts z pakietu typescript-api. */
private static host(files: ReadonlyMap<string, string>): ts.CompilerHost {
  const libraryDirectory = path.dirname(ts.getDefaultLibFilePath(BookCallCodemod.OPTIONS));
  const read = (fileName: string): string | undefined =>
    files.get(fileName) ?? (path.dirname(fileName) === libraryDirectory && existsSync(fileName) ? readFileSync(fileName, 'utf8') : undefined);
  return {
    getSourceFile: (fileName, languageVersion) => {
      const text = read(fileName);
      return text === undefined ? undefined : ts.createSourceFile(fileName, text, languageVersion, true);
    },
    getDefaultLibFileName: (options) => path.join(libraryDirectory, ts.getDefaultLibFileName(options)),
    getDefaultLibLocation: () => libraryDirectory,
    writeFile: () => undefined,
    getCurrentDirectory: () => BookCallCodemod.ROOT,
    getDirectories: () => [],
    fileExists: (fileName) => files.has(fileName)
      || (path.dirname(fileName) === libraryDirectory && ts.sys.fileExists(fileName)),
    readFile: read,
    getCanonicalFileName: (fileName) => fileName,
    useCaseSensitiveFileNames: () => true,
    getNewLine: () => '\n',
  };
}
```

(przepisywanie argumentów i importów jest takie samo jak w kroku 2, tylko dostaje wynik `analyze` zamiast `parse`)

**Uruchom:** test zielony; wynik identyczny z oczekiwanym `MIGRATED`, kompiluje się bez błędów i bez ostrzeżeń o przestarzałym API (`strict`, brak `WARNING TS6385`), a drugie uruchomienie niczego nie zmienia.
**Co powiedzieć:** receptura opiera się na typach, ma test `before/after` na próbce i test idempotencji. Podobnie automatyzuje się zmiany narzędziem ts-morph, które też daje dostęp do typów, a w Javie OpenRewrite.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s09 2 3`

### Rozwiązanie i uzasadnienie

Codemod ma trzy dowody: znajduje dokładnie właściwe miejsca, wynik się kompiluje bez użycia przestarzałego API, a ponowne uruchomienie jest bezpieczne. Diff z codemodu idzie do osobnego commita niż zmiany ręczne.

### Pułapki

- Regex na kodzie źródłowym: komentarze, stringi, wywołania wielolinijkowe, przeciążenia.
- Brak testu idempotencji - receptura uruchomiona drugi raz w CI psuje kod.
- Importy dopisane "gdzieś" - kolejność poprawi formatter (albo Organize Imports), ale w osobnym commicie.

### Pytanie do sali

Kiedy codemod się opłaca, a kiedy szybciej jest poprawić 12 miejsc ręcznie z listą z Find All References i podpowiedziami `npm run typecheck`?

## Scena s10. Minimalna bramka jakości jako kod

**Temat ze slajdów:** 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka
**Katalog:** `typescript/src/workshop/m8/s10_qualitygate` · **Test:** `scripts/warsztat.sh --lang ts test m8/s10` (`S10EquivalenceTest.test.ts`, `S10SolutionTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `QualityGate` w `start` to lista kontrolna w komentarzu TSDoc i metoda, która zawsze zwraca pustą listę, więc przepuszcza brudną próbkę. Zamieniamy listę na cztery wykonywalne sprawdzenia: skan TODO i `console.`, diagnostyki kompilatora, przybliżenie pokrycia i uruchomienie testów.

**Zasada:** Minimalna bramka jakości łączy kilka niezależnych sygnałów, bo każde narzędzie dowodzi czegoś innego. Wynik ma być deterministyczny i wskazywać miejsce, a bramka potrzebuje właściciela i nie może dawać fałszywych alarmów - inaczej zespół ją wyłączy.

**Efekt:** Bramka zgłasza problemy `sample/dirty`, zatrzymuje nieprzechodzący test z `sample/broken` i przepuszcza `sample/clean`. Sprawdzenie pokrycia to tylko przybliżenie ("czy jakiś test w ogóle woła metodę") i nie zastępuje pomiaru `vitest --coverage`.

**Różnica względem Javy:** próbki `sample/clean`, `sample/dirty` i ich testy (`test/workshop/m8/s10_qualitygate/sample/{clean,dirty,broken}`) są wyłączone z typechecku projektu (`exclude` w `typescript/tsconfig.json`), bo brudna próbka celowo nie przechodzi `strict`: parametry bez typu to niejawne `any`, odpowiednik surowego typu. `GateInput.testClass` (nazwa klasy dla `Class.forName`) to `testSuite: TestSuite` - załadowany zestaw przypadków `{ name, tests }`; testy próbek to pliki `PriceTableTest.ts` z asercjami `node:assert/strict` (nie `*.test.ts`, więc vitest ich nie uruchamia), a `S10Fixtures.ts` ładuje je dynamicznym `import()`. `System.out`/`System.err` to `console.`, kompilator to `typescript-api` z opcjami projektu i `noUnused*`, `noImplicitReturns`, a wynik ma postać `kompilator <plik>:<linia> TS<kod>` zamiast klucza javac. Numery linii są inne niż w Javie.

### Co widzimy

`start/QualityGate.ts` to lista kontrolna w komentarzu TSDoc i metoda `evaluate`, która zawsze zwraca pustą listę - przepuszcza próbkę `sample/dirty` (TODO, `console.log`, parametry bez typu, metody bez testu). Bramka działa na `GateInput`: katalog źródeł domeny, plik testu, kluczowa klasa i zestaw testów.

```typescript
evaluate(_input: GateInput): string[] {
  return [];
}
```

### Krok 1: skan źródeł - TODO i console

**Zmiany:**

1. W `QualityGate` dodaj prywatną statyczną metodę `scanSources(input, findings)`: dla każdego pliku `.ts` z katalogu `input.sources` i każdej linii z `TODO`/`FIXME` dopisuje wynik `'TODO <plik>:<linia>'`, a dla linii z `console.` - `'console <plik>:<linia>'`.
2. Dodaj pomocnicze metody `sourceFiles(dir)` (posortowana lista plików `.ts` katalogu) i `read(file)` (linie pliku).
3. `evaluate` przestaje zwracać pustą listę - zbiera wyniki `scanSources` do listy `findings`. Plik dostaje importy `readdirSync`, `readFileSync` z `node:fs` i `path` z `node:path`; metoda `passes` i lista kontrolna w komentarzu zostają (komentarz można skrócić do opisu kroku).

**Przed:**

```typescript
evaluate(_input: GateInput): string[] {
  return [];
}
```

**Po (`QualityGate.ts`; metoda `passes` bez zmian):**

```typescript
import { readdirSync, readFileSync } from 'node:fs';
import path from 'node:path';

import type { GateInput } from '../GateInput.js';

export class QualityGate {
  /** Lista wyników bramki; pusta lista = bramka przepuszcza zmianę. */
  evaluate(input: GateInput): string[] {
    const findings: string[] = [];
    QualityGate.scanSources(input, findings);
    return findings;
  }

  passes(input: GateInput): boolean {
    return this.evaluate(input).length === 0;
  }

  /** TODO/FIXME i wydruki na konsolę w źródłach domeny. */
  private static scanSources(input: GateInput, findings: string[]): void {
    for (const file of QualityGate.sourceFiles(input.sources)) {
      QualityGate.read(file).forEach((line, i) => {
        const where = path.basename(file) + ':' + (i + 1);
        if (line.includes('TODO') || line.includes('FIXME')) {
          findings.push('TODO ' + where);
        }
        if (line.includes('console.')) {
          findings.push('console ' + where);
        }
      });
    }
  }

  private static sourceFiles(dir: string): string[] {
    return readdirSync(dir)
      .filter((name) => name.endsWith('.ts'))
      .sort()
      .map((name) => path.join(dir, name));
  }

  private static read(file: string): string[] {
    return readFileSync(file, 'utf8').split(/\r?\n/);
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m8/s10` - `TODO PriceTable.ts:10`, `console PriceTable.ts:20`.
**Co powiedzieć:** tanie, deterministyczne, z pozycją - od tego zaczynamy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s10 0 1`

### Krok 2: diagnostyki kompilatora

**Zmiany:**

1. Dodaj stałą `COMPILER_OPTIONS` (opcje projektu plus `strict`, `noUnusedLocals`, `noUnusedParameters`, `noImplicitReturns`, `noEmit`) i metodę `compileSources(input, findings)`, która buduje program `ts.createProgram` z pakietu `typescript-api` na plikach domeny.
2. Każdą diagnostykę składniową i semantyczną zamień na wynik `'kompilator <plik>:<linia> TS<kod>'`.
3. W `evaluate` wywołaj `compileSources` przed `scanSources`. Na górze pliku dochodzi `import ts from 'typescript-api'`; pozostałe metody bez zmian.

**Przed:**

```typescript
evaluate(input: GateInput): string[] {
  const findings: string[] = [];
  QualityGate.scanSources(input, findings);
  return findings;
}
```

**Po (`QualityGate.ts`, nowe i zmienione fragmenty):**

```typescript
import ts from 'typescript-api';
...
  private static readonly COMPILER_OPTIONS: ts.CompilerOptions = {
    target: ts.ScriptTarget.ES2023,
    module: ts.ModuleKind.NodeNext,
    moduleResolution: ts.ModuleResolutionKind.NodeNext,
    lib: ['lib.es2023.d.ts', 'lib.dom.d.ts'],
    types: [],
    strict: true,
    noUncheckedIndexedAccess: true,
    exactOptionalPropertyTypes: true,
    noImplicitOverride: true,
    noFallthroughCasesInSwitch: true,
    noUnusedLocals: true,
    noUnusedParameters: true,
    noImplicitReturns: true,
    skipLibCheck: true,
    noEmit: true,
  };

  /** Lista wyników bramki; pusta lista = bramka przepuszcza zmianę. */
  evaluate(input: GateInput): string[] {
    const findings: string[] = [];
    QualityGate.compileSources(input, findings);
    QualityGate.scanSources(input, findings);
    return findings;
  }

  /** Kompilacja źródeł domeny (typescript-api, strict i opcje "lint"); każda diagnostyka to wynik bramki. */
  private static compileSources(input: GateInput, findings: string[]): void {
    const program = ts.createProgram(QualityGate.sourceFiles(input.sources), QualityGate.COMPILER_OPTIONS);
    for (const sourceFile of program.getRootFileNames().map((name) => program.getSourceFile(name))) {
      if (sourceFile === undefined) {
        continue;
      }
      for (const d of [...program.getSyntacticDiagnostics(sourceFile), ...program.getSemanticDiagnostics(sourceFile)]) {
        const line = sourceFile.getLineAndCharacterOfPosition(d.start ?? 0).line + 1;
        findings.push('kompilator ' + path.basename(sourceFile.fileName) + ':' + line + ' TS' + d.code);
      }
    }
  }
```

**Uruchom:** test zielony; dochodzą dwa wyniki `kompilator PriceTable.ts:28 TS7006` (parametry `what` i `kind` bez typu - niejawne `any`).
**Co powiedzieć:** to ta sama idea co w s08, tu jako jeden z kilku sygnałów bramki.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s10 1 2`

### Krok 3: pokrycie kluczowej klasy (przybliżenie)

**Zmiany:**

1. Dodaj stałą `PUBLIC_METHOD` - wyrażenie regularne wyszukujące na poziomie wcięcia składowej metody bez `private`/`protected` (konstruktor pominięty) - i metodę `checkCoverage(input, findings)`, która czyta plik `input.keyClass + '.ts'` oraz plik testu `input.testSource`.
2. Każda publiczna metoda, której wywołania (`.` + nazwa + `(`) nie ma w tekście testu, daje wynik `'pokrycie <klasa>.<metoda> bez testu'`.
3. W `evaluate` dołóż `checkCoverage` po `scanSources`; pozostałe metody bez zmian.

**Przed:**

```typescript
evaluate(input: GateInput): string[] {
  const findings: string[] = [];
  QualityGate.compileSources(input, findings);
  QualityGate.scanSources(input, findings);
  return findings;
}
```

**Po (`QualityGate.ts`, nowe i zmienione fragmenty):**

```typescript
  // Metoda publiczna na poziomie klasy: bez private/protected, poza konstruktorem.
  private static readonly PUBLIC_METHOD = /^ {2}(?:public\s+)?(?:static\s+)?(?!constructor\b)([A-Za-z_]\w*)\s*\(/gm;
...
  evaluate(input: GateInput): string[] {
    const findings: string[] = [];
    QualityGate.compileSources(input, findings);
    QualityGate.scanSources(input, findings);
    QualityGate.checkCoverage(input, findings);
    return findings;
  }

  /** Przybliżenie pokrycia: publiczna metoda kluczowej klasy musi być wywołana w jej teście. */
  private static checkCoverage(input: GateInput, findings: string[]): void {
    const source = readFileSync(path.join(input.sources, input.keyClass + '.ts'), 'utf8');
    const test = readFileSync(input.testSource, 'utf8');
    for (const method of source.matchAll(QualityGate.PUBLIC_METHOD)) {
      if (!test.includes('.' + method[1]! + '(')) {
        findings.push('pokrycie ' + input.keyClass + '.' + method[1]! + ' bez testu');
      }
    }
  }
```

**Uruchom:** test zielony; `vipSurcharge` i `lookupCount` bez testu.
**Co powiedzieć:** to nie zastępuje pomiaru pokrycia (`vitest run --coverage`), ale łapie metodę, której żaden test nawet nie woła.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s10 2 3`

### Krok 4: testy zielone

**Zmiany:**

1. Dodaj metodę `runTests(input, findings)`: dla każdego przypadku z `input.testSuite.tests` (nazwy posortowane) wywołuje funkcję przypadku, a złapany wyjątek zamienia na wynik `'test <zestaw>.<nazwa> nie przechodzi: <nazwa błędu>'` - bez zależności od vitest.
2. W `evaluate` wywołaj `runTests` jako pierwsze z czterech sprawdzeń; pozostałe metody bez zmian.

**Przed:**

```typescript
evaluate(input: GateInput): string[] {
  const findings: string[] = [];
  QualityGate.compileSources(input, findings);
  QualityGate.scanSources(input, findings);
  QualityGate.checkCoverage(input, findings);
  return findings;
}
```

**Po (`QualityGate.ts`, nowe i zmienione fragmenty):**

```typescript
  evaluate(input: GateInput): string[] {
    const findings: string[] = [];
    QualityGate.runTests(input, findings);
    QualityGate.compileSources(input, findings);
    QualityGate.scanSources(input, findings);
    QualityGate.checkCoverage(input, findings);
    return findings;
  }

  /** Uruchamia przypadki zestawu testów (bez zależności od vitest) i zgłasza porażki. */
  private static runTests(input: GateInput, findings: string[]): void {
    const suite = input.testSuite;
    for (const name of Object.keys(suite.tests).sort()) {
      try {
        suite.tests[name]!();
      } catch (failure) {
        findings.push('test ' + suite.name + '.' + name + ' nie przechodzi: ' + (failure as Error).name);
      }
    }
  }
```

**Uruchom:** test zielony; `step4AddsGreenTestsAndCatchesAFailingOne` - fikstura `sample/broken` (celowo nie plik `*.test.ts`, żeby nie psuć przebiegu vitest) daje wynik `test PriceTableTest.vipSurchargeStartsAtRowNine nie przechodzi: AssertionError`.
**Co powiedzieć:** lista kontrolna jest w całości wykonywalna i ma ten sam wynik u każdego.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s10 3 4`

### Rozwiązanie i uzasadnienie

Bramka łączy kilka niezależnych sygnałów. `S10EquivalenceTest` pilnuje drugiej strony: czysta próbka przechodzi każdą wersję bramki (brak fałszywych alarmów).

### Pułapki

- Bramka, która nic nie sprawdza, a daje zielony znaczek.
- Przybliżenie pokrycia potraktowane jak pomiar.
- Bramka bez właściciela - każdy fałszywy alarm kończy się jej wyłączeniem.

### Pytanie do sali

Które z tych czterech sprawdzeń uruchomilibyście lokalnie przed commitem, a które tylko w CI?

## Scena s11. Jawna polityka wdrożenia etapowego

**Temat ze slajdów:** 8.6. Wdrożenie etapowe to jawna polityka
**Katalog:** `typescript/src/workshop/m8/s11_stagedrollout` · **Test:** `scripts/warsztat.sh --lang ts test m8/s11`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `CheckoutRouter` wdraża nowy proces płatności przez stałą w kodzie i testerów wpisanych w `if`, bez etapów i bez wyłącznika. Zamieniamy to na niezmienną klasę `RolloutPolicy` z procentem ruchu, deterministycznym koszykiem klienta i wyłącznikiem awaryjnym.

**Zasada:** Wdrożenie etapowe to jawna, testowana polityka: populacja, deterministyczny podział klientów, wyjątki i wyłącznik, a o zwiększeniu ekspozycji decydują z góry ustalone kryteria. Podział ma być stabilny - ten sam klient zawsze na tej samej ścieżce - więc bez losowania i bez skrótu zależnego od procesu czy tożsamości obiektu.

**Efekt:** Z dotychczasowymi ustawieniami router kieruje klientów tak samo jak `start`, procent da się zwiększać bez wyrzucania nikogo, a kill switch wycofuje zmianę bez nowego wydania. Świadomie zmienia się jedno zachowanie: e-mail jest normalizowany, a start porównywał go dosłownie.

**Różnica względem Javy:** rekord `RolloutPolicy` to klasa z polami `readonly`, a `Set.copyOf` to kopia do `ReadonlySet` w konstruktorze. `java.util.zip.CRC32` zastępuje funkcja `crc32` z `node:zlib` (ten sam algorytm na bajtach UTF-8), więc koszyki klientów są takie same jak w Javie.

### Co widzimy

`start/CheckoutRouter.ts` wdraża nowy proces płatności "na flagę": stała w kodzie (zmiana = nowe wydanie), testerzy wpisani w `if`, brak etapów i wyłącznika awaryjnego.

```typescript
static readonly NEW_CHECKOUT: boolean = false;

useNewCheckout(email: string): boolean {
  if (CheckoutRouter.NEW_CHECKOUT) {
    return true;
  }
  return email === 'anna@kino.pl' || email === 'jan@kino.pl';
}
```

### Krok 1: polityka jako wartość

**Zmiany:**

1. Powstaje niezmienna klasa `RolloutPolicy` z dwiema wartościami: flagą `enabled` i listą testerów `allowList`. Wydzielamy ten typ ręcznie, bo flaga i adresy są stałymi w kodzie, a nie parametrami metody, więc automatyczne Introduce Parameter Object tu nie zadziała.
2. Warunek z `useNewCheckout` przenosi się do metody `allows` polityki.
3. Fabryka `current` tworzy politykę z dotychczasowymi ustawieniami: flaga wyłączona i ci sami dwaj testerzy.
4. `CheckoutRouter` dostaje politykę w konstruktorze i tylko ją pyta. Domyślną wartością parametru jest `RolloutPolicy.current()`, więc zachowanie się nie zmienia.

**Przed (`CheckoutRouter.ts`):**

```typescript
static readonly NEW_CHECKOUT: boolean = false;

useNewCheckout(email: string): boolean {
  if (CheckoutRouter.NEW_CHECKOUT) {
    return true;
  }
  return email === 'anna@kino.pl' || email === 'jan@kino.pl';
}
```

**Po (`CheckoutRouter.ts`):**

```typescript
constructor(private readonly policy: RolloutPolicy = RolloutPolicy.current()) {}

useNewCheckout(email: string): boolean {
  return this.policy.allows(email);
}
```

**Po (`RolloutPolicy.ts` - nowy typ):**

```typescript
export class RolloutPolicy {
  readonly allowList: ReadonlySet<string>;

  constructor(readonly enabled: boolean, allowList: Iterable<string>) {
    this.allowList = new Set(allowList);
  }

  /** Dotychczasowe ustawienia produkcyjne - te same, co stała i if w starym kodzie. */
  static current(): RolloutPolicy {
    return new RolloutPolicy(false, ['anna@kino.pl', 'jan@kino.pl']);
  }

  allows(email: string): boolean {
    return this.enabled || this.allowList.has(email);
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m8/s11` - równoważność dla dotychczasowych ustawień.
**Co powiedzieć:** politykę da się teraz podać z zewnątrz, przetestować i obejrzeć w przeglądzie kodu. Wartości domyślne nadal siedzą w `current`, a odczyt z pliku czy serwera konfiguracji to osobny krok.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s11 0 1`

### Krok 2: deterministyczny podział klientów

**Zmiany:**

1. W `RolloutPolicy` flagę `enabled` zastępuje liczba `percent` (zmieniamy parametr konstruktora ręcznie). Dawne `false` to teraz 0, a konstruktor odrzuca wartości spoza zakresu 0-100.
2. Nowa metoda `bucket` przypisuje klientowi stały koszyk od 0 do 99: liczy CRC32 z adresu e-mail i bierze resztę z dzielenia przez 100.
3. `allows` wpuszcza testerów z listy oraz klientów, których koszyk jest mniejszy niż `percent`.
4. Metoda `normalize` usuwa spacje z brzegów adresu i zamienia go na małe litery, żeby różne zapisy tego samego adresu dawały ten sam wynik.

**Przed (`RolloutPolicy.ts`):**

```typescript
export class RolloutPolicy {
  readonly allowList: ReadonlySet<string>;

  constructor(readonly enabled: boolean, allowList: Iterable<string>) {
    this.allowList = new Set(allowList);
  }

  /** Dotychczasowe ustawienia produkcyjne - te same, co stała i if w starym kodzie. */
  static current(): RolloutPolicy {
    return new RolloutPolicy(false, ['anna@kino.pl', 'jan@kino.pl']);
  }

  allows(email: string): boolean {
    return this.enabled || this.allowList.has(email);
  }
}
```

**Po (`RolloutPolicy.ts`):**

```typescript
export class RolloutPolicy {
  readonly allowList: ReadonlySet<string>;

  constructor(readonly percent: number, allowList: Iterable<string>) {
    if (percent < 0 || percent > 100) {
      throw new IllegalArgumentError('Procent spoza 0-100: ' + percent);
    }
    this.allowList = new Set(allowList);
  }

  /** Dotychczasowe ustawienia produkcyjne: 0% ruchu + testerzy. */
  static current(): RolloutPolicy {
    return new RolloutPolicy(0, ['anna@kino.pl', 'jan@kino.pl']);
  }

  allows(email: string): boolean {
    return this.allowList.has(RolloutPolicy.normalize(email)) || RolloutPolicy.bucket(email) < this.percent;
  }

  /** Koszyk 0-99 - stabilny między restartami i maszynami (nie losowanie, nie adres obiektu). */
  static bucket(email: string): number {
    return crc32(RolloutPolicy.normalize(email)) % 100;
  }

  private static normalize(email: string): string {
    return email.trim().toLowerCase();
  }
}
```

(`CheckoutRouter` bez zmian)

**Uruchom:** test zielony; `sameCustomerAlwaysGetsTheSamePath`, `percentOfCustomersIsRoughlyRespected`, `increasingPercentNeverRemovesAnyone`.
**Co powiedzieć:** skrót jest stabilny: to nie jest losowanie ani nic, co zależy od procesu. Ten sam klient zawsze trafia na tę samą ścieżkę, a zwiększenie procentu nikogo z nowej ścieżki nie wyrzuca. Uwaga: normalizacja adresu to świadoma zmiana zachowania, bo start porównywał adresy dosłownie (`startComparesEmailLiterally`).
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s11 1 2`

### Krok 3: wyłącznik awaryjny

**Zmiany:**

1. `RolloutPolicy` dostaje trzecią wartość, `killSwitch` (nowy parametr konstruktora).
2. `allows` sprawdza wyłącznik jako pierwszy i od razu zwraca `false`. Wyłącznik wygrywa więc i z procentem, i z listą testerów.
3. W `current` wyłącznik jest nieaktywny, więc dotychczasowe ustawienia działają bez zmian.

**Przed (`RolloutPolicy.ts`):**

```typescript
export class RolloutPolicy {
  readonly allowList: ReadonlySet<string>;

  constructor(readonly percent: number, allowList: Iterable<string>) {
    if (percent < 0 || percent > 100) {
      throw new IllegalArgumentError('Procent spoza 0-100: ' + percent);
    }
    this.allowList = new Set(allowList);
  }

  /** Dotychczasowe ustawienia produkcyjne: 0% ruchu + testerzy. */
  static current(): RolloutPolicy {
    return new RolloutPolicy(0, ['anna@kino.pl', 'jan@kino.pl']);
  }

  allows(email: string): boolean {
    return this.allowList.has(RolloutPolicy.normalize(email)) || RolloutPolicy.bucket(email) < this.percent;
  }

}
```

**Po (`RolloutPolicy.ts`):**

```typescript
export class RolloutPolicy {
  readonly allowList: ReadonlySet<string>;

  constructor(readonly percent: number, allowList: Iterable<string>, readonly killSwitch: boolean) {
    if (percent < 0 || percent > 100) {
      throw new IllegalArgumentError('Procent spoza 0-100: ' + percent);
    }
    this.allowList = new Set(allowList);
  }

  /** Dotychczasowe ustawienia produkcyjne: 0% ruchu + testerzy, wyłącznik nieaktywny. */
  static current(): RolloutPolicy {
    return new RolloutPolicy(0, ['anna@kino.pl', 'jan@kino.pl'], false);
  }

  allows(email: string): boolean {
    if (this.killSwitch) {
      return false;
    }
    return this.allowList.has(RolloutPolicy.normalize(email)) || RolloutPolicy.bucket(email) < this.percent;
  }

}
```

(metody `bucket` i `normalize` oraz `CheckoutRouter` bez zmian)

**Uruchom:** test zielony; `killSwitchOverridesPercentAndAllowList`.
**Co powiedzieć:** wyłącznik awaryjny (kill switch) ma pierwszeństwo nawet przed testerami, bo służy do natychmiastowego wycofania zmiany bez nowego wydania. Warunkiem jest to, że jego wartość przychodzi z konfiguracji, a nie z kodu.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s11 2 3`

### Rozwiązanie i uzasadnienie

Polityka wdrożenia to kod z testami: populacja, deterministyczny podział, wyjątki i wyłącznik. Decyzję o zwiększeniu procentu (ADVANCE / HOLD / ROLLBACK) podejmuje się na podstawie metryk i z góry ustalonych kryteriów, a nie wewnątrz tej klasy.

### Pułapki

- Losowanie przy każdym żądaniu - klient przeskakuje między ścieżkami.
- Własny skrót tekstu w stylu `hash = hash * 31 + code` bez `>>> 0` albo `Math.abs` - ujemne wartości i `%` dają ujemne koszyki.
- Flaga bez właściciela i terminu usunięcia.

### Pytanie do sali

Kill switch wyłącza nowy proces płatności. Co z zamówieniami, które są w trakcie płatności w nowym procesie?

## Scena s12. Expand and contract - format danych rezerwacji

**Temat ze slajdów:** 8.6. Zmiana danych: rozszerz i zwęź (Expand and Contract)
**Katalog:** `typescript/src/workshop/m8/s12_expandcontract` · **Test:** `scripts/warsztat.sh --lang ts test m8/s12`
**Czas:** ~15 min

### W skrócie

**Co robimy:** Repozytorium rezerwacji zna tylko format csv, a zapis nowego formatu w tej samej kolumnie uniemożliwiłby wycofanie wydania. Przechodzimy na kolumnę `payload` w czterech krokach: podwójny zapis, odczyt z fallbackiem, backfill starych wierszy i contract.

**Zasada:** Expand and contract migruje dane tak, żeby w oknie wycofania stara wersja kodu czytała to, co zapisała nowa: najpierw rozszerzamy (nowe pole, podwójny zapis), potem przełączamy odczyt i uzupełniamy stare dane, a stary format usuwamy na końcu. Flaga ani wycofanie paczki z kodem nie cofną danych zapisanych w niezgodnym formacie.

**Efekt:** Repozytorium pisze i czyta tylko wersjonowany `payload`, a w kodzie nie ma już odwołań do starego formatu - migracja jest zamknięta. Ceną jest zamknięcie okna wycofania: po contract stara wersja nie widzi nowych danych, więc ten krok robi się dopiero, gdy powrót nie będzie potrzebny.

**Różnica względem Javy:** `Optional<Booking>` to `Booking | undefined`, rekord `BookingTable.Row` to osobna klasa `Row` eksportowana z `BookingTable.ts` (kolumny typu `string | null`), a test "brak referencji do starego formatu" przegląda pliki `.ts` kroku 4 i sprawdza, że dynamiczny `import()` pliku `CsvBookingFormat.ts` się nie udaje.

### Co widzimy

`BookingTable` ma starą kolumnę `csv` i nową, pustą kolumnę `payload` (migracja schematu "expand" już zrobiona). `start/BookingRepository.ts` zna tylko csv: `B1;anna@kino.pl;A5,A10;84.00`. Zapisanie nowego formatu "w miejscu" do tej samej kolumny uniemożliwiłoby wycofanie wydania.

```typescript
save(booking: Booking): void {
  this.table.put(booking.id, new Row(CsvBookingFormat.write(booking), null));
}
```

### Krok 1: expand + dual write

**Zmiany:**

1. Powstaje klasa `BookingPayloadFormat` z nowym, wersjonowanym formatem, na przykład `v2|id=B1|email=anna@kino.pl|seats=A5 A10|total=84.00`. Każde pole ma nazwę, a nieznana wersja kończy się wyjątkiem.
2. Metoda `save` w `BookingRepository` zapisuje teraz obie kolumny (dual write): `csv` w starym formacie i `payload` w nowym.
3. Metoda `find` się nie zmienia i nadal czyta `csv`. Stara wersja aplikacji odczyta więc wszystko, co zapisze nowa.

**Przed (`BookingRepository.ts`):**

```typescript
save(booking: Booking): void {
  this.table.put(booking.id, new Row(CsvBookingFormat.write(booking), null));
}

find(id: string): Booking | undefined {
  const csv = this.table.get(id)?.csv;
  return csv == null ? undefined : CsvBookingFormat.read(csv);
}
```

**Po (`BookingRepository.ts`):**

```typescript
save(booking: Booking): void {
  this.table.put(booking.id, new Row(CsvBookingFormat.write(booking),
    BookingPayloadFormat.write(booking)));
}

find(id: string): Booking | undefined {
  const csv = this.table.get(id)?.csv;
  return csv == null ? undefined : CsvBookingFormat.read(csv);
}
```

**Po (`BookingPayloadFormat.ts` - nowa klasa):**

```typescript
export class BookingPayloadFormat {
  private static readonly VERSION = 'v2';

  private constructor() {}

  static write(booking: Booking): string {
    return BookingPayloadFormat.VERSION + '|id=' + booking.id + '|email=' + booking.email
      + '|seats=' + booking.seats.join(' ') + '|total=' + booking.total.toString();
  }

  static read(payload: string): Booking {
    const parts = payload.split('|');
    if (parts[0] !== BookingPayloadFormat.VERSION) {
      throw new IllegalArgumentError('Nieznana wersja formatu: ' + parts[0]);
    }
    const fields = new Map<string, string>();
    for (const part of parts.slice(1)) {
      const at = part.indexOf('=');
      fields.set(part.substring(0, at), part.substring(at + 1));
    }
    return new Booking(fields.get('id')!, fields.get('email')!,
      fields.get('seats')!.split(' '),
      new Money(new Decimal(fields.get('total')!)));
  }
}
```

(`CsvBookingFormat` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang ts test m8/s12` - `step1DualWriteKeepsRollbackToTheOldVersionSafe`: repozytorium ze startu czyta dane zapisane przez krok 1.
**Co powiedzieć:** wycofanie kodu jest bezpieczne, bo stary format wciąż powstaje przy każdym zapisie.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s12 0 1`

### Krok 2: odczyt nowego formatu z fallbackiem

**Zmiany:**

1. Zamianę wiersza na rezerwację wydzielamy z `find` do prywatnej metody `read` (Extract to method, ⌃⇧R).
2. `read` czyta kolumnę `payload`, a gdy jest pusta, wraca do `csv`. Ten powrót (fallback) jest potrzebny dla wierszy zapisanych przed krokiem 1.
3. Metoda `save` się nie zmienia i nadal zapisuje obie kolumny, więc wycofanie wydania wciąż jest możliwe.

**Przed (`BookingRepository.ts`):**

```typescript
find(id: string): Booking | undefined {
  const csv = this.table.get(id)?.csv;
  return csv == null ? undefined : CsvBookingFormat.read(csv);
}
```

**Po (`BookingRepository.ts`):**

```typescript
find(id: string): Booking | undefined {
  const row = this.table.get(id);
  return row === undefined ? undefined : BookingRepository.read(row);
}

private static read(row: Row): Booking {
  return row.payload != null
    ? BookingPayloadFormat.read(row.payload)
    : CsvBookingFormat.read(row.csv!);
}
```

(klasy obu formatów bez zmian)

**Uruchom:** test zielony; `step2ReadsNewFormatAndFallsBackForOldRows`.
**Co powiedzieć:** stare wiersze, zapisane przed krokiem 1, nadal są czytelne. Zapis pozostaje podwójny, więc nie zamykamy sobie drogi powrotu.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s12 1 2`

### Krok 3: backfill

**Zmiany:**

1. `BookingRepository` dostaje metodę `migrateAll`, która przegląda wszystkie wiersze tabeli.
2. W wierszu bez `payload` odczytuje rezerwację ze starego formatu i dopisuje nowy, zachowując kolumnę `csv`. Takie uzupełnienie starych danych to backfill.
3. Wiersze, które mają już `payload`, są pomijane, dlatego metodę można bezpiecznie uruchomić ponownie. Zwraca ona liczbę zmigrowanych wierszy.

**Przed (`BookingRepository.ts` - jest tylko odczyt, stare wiersze nigdy nie dostają nowego formatu):**

```typescript
find(id: string): Booking | undefined {
  const row = this.table.get(id);
  return row === undefined ? undefined : BookingRepository.read(row);
}

private static read(row: Row): Booking {
  return row.payload != null
    ? BookingPayloadFormat.read(row.payload)
    : CsvBookingFormat.read(row.csv!);
}
```

**Po (`BookingRepository.ts`):**

```typescript
find(id: string): Booking | undefined {
  const row = this.table.get(id);
  return row === undefined ? undefined : BookingRepository.read(row);
}

/** Uzupełnia payload tam, gdzie go brakuje; zwraca liczbę zmigrowanych wierszy. */
migrateAll(): number {
  let migrated = 0;
  for (const id of this.table.ids()) {
    const row = this.table.get(id)!;
    if (row.payload == null) {
      this.table.put(id, new Row(row.csv,
        BookingPayloadFormat.write(CsvBookingFormat.read(row.csv!))));
      migrated++;
    }
  }
  return migrated;
}

private static read(row: Row): Booking {
  return row.payload != null
    ? BookingPayloadFormat.read(row.payload)
    : CsvBookingFormat.read(row.csv!);
}
```

(metoda `save` i klasy obu formatów bez zmian)

**Uruchom:** test zielony; `step3BackfillIsIdempotentAndPreparesTheContract` - przed backfillem wersja po contract gubi stary wiersz, po backfillu go widzi; drugie uruchomienie migruje 0 wierszy.
**Co powiedzieć:** kolejność ma znaczenie: najpierw backfill, potem contract. Licznik zwrócony przez `migrateAll` to dowód, który warto zapisać w logu wdrożenia.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s12 2 3`

### Krok 4: contract - usunięcie starego formatu

**Zmiany:**

1. `save` zapisuje już tylko nowy format, przez `Row.withPayload`. Kolumna `csv` w nowych wierszach zostaje pusta.
2. `find` czyta wyłącznie `payload`, więc metoda `read` z powrotem do starego formatu znika.
3. Metoda `migrateAll` też znika, bo wykonała swoje zadanie w kroku 3.
4. Usuwamy klasę `CsvBookingFormat`, której nikt już nie używa (VS Code nie ma Safe Delete, więc miejsca, które ją jeszcze importują, pokazuje `npm run typecheck`).

**Przed (`BookingRepository.ts`):**

```typescript
save(booking: Booking): void {
  this.table.put(booking.id, new Row(CsvBookingFormat.write(booking),
    BookingPayloadFormat.write(booking)));
}

find(id: string): Booking | undefined {
  const row = this.table.get(id);
  return row === undefined ? undefined : BookingRepository.read(row);
}

/** Uzupełnia payload tam, gdzie go brakuje; zwraca liczbę zmigrowanych wierszy. */
migrateAll(): number {
  let migrated = 0;
  for (const id of this.table.ids()) {
    const row = this.table.get(id)!;
    if (row.payload == null) {
      this.table.put(id, new Row(row.csv,
        BookingPayloadFormat.write(CsvBookingFormat.read(row.csv!))));
      migrated++;
    }
  }
  return migrated;
}

private static read(row: Row): Booking {
  return row.payload != null
    ? BookingPayloadFormat.read(row.payload)
    : CsvBookingFormat.read(row.csv!);
}
```

**Przed (`CsvBookingFormat.ts` - usuwany plik):**

```typescript
export class CsvBookingFormat {
  private constructor() {}

  static write(booking: Booking): string {
    return booking.id + ';' + booking.email + ';' + booking.seats.join(',')
      + ';' + booking.total.toString();
  }

  static read(line: string): Booking {
    const parts = line.split(';');
    return new Booking(parts[0]!, parts[1]!, parts[2]!.split(','),
      new Money(new Decimal(parts[3]!)));
  }
}
```

**Po (`BookingRepository.ts`):**

```typescript
save(booking: Booking): void {
  this.table.put(booking.id, Row.withPayload(BookingPayloadFormat.write(booking)));
}

find(id: string): Booking | undefined {
  const payload = this.table.get(id)?.payload;
  return payload == null ? undefined : BookingPayloadFormat.read(payload);
}
```

(`BookingPayloadFormat` bez zmian)

**Uruchom:** test zielony; `step4HasNoReferenceToTheOldFormat` (żaden plik kroku nie wspomina starego formatu) i `step4ClosesTheRollbackWindow` (stara wersja nie widzi nowych danych).
**Co powiedzieć:** migracja kończy się dopiero po usunięciu starego formatu z kodu. Od tego momentu samo wycofanie kodu już nie wystarczy, dlatego contract robimy po zamknięciu okna wycofania. Usunięcie kolumny z tabeli to kolejna, osobna migracja schematu.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s12 3 4`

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
**Katalog:** `typescript/src/workshop/m8/s13_livingdocs` · **Test:** `scripts/warsztat.sh --lang ts test m8/s13`
**Czas:** ~8 min

### W skrócie

**Co robimy:** Ręcznie pisany `ROUTING.md` rozjechał się z `Routing.routes()`: twierdzi, że raport obsługuje legacy, i nie zna operacji `cancel`. Generujemy dokument z kodu przez `RoutingDoc`, pilnujemy go testem i dopisujemy właściciela oraz kryterium usunięcia każdej trasy.

**Zasada:** Dokumentacja żywa opisuje stan obecny, więc powinna powstawać z systemu albo być z nim sprawdzana, a historyczna (ADR, zamknięty opis zmian) jest niezmienna. Mieszanie tych ról kończy się dokumentem, który opisuje nieistniejący system albo gubi historię.

**Efekt:** Test porównuje zapisany `ROUTING.md` z wygenerowanym przy każdym buildzie, a każda trasa pokazuje właściciela i warunek usunięcia. Uzasadnienia decyzji nie wpisujemy do tego pliku, bo zniknęłyby przy regeneracji - ich miejsce jest w ADR.

**Różnica względem Javy:** `RoutingDoc.location()` liczy ścieżkę dokumentu z adresu modułu (`new URL('./ROUTING.md', import.meta.url)`), a nie z nazwy pakietu, a `main(String[])` to statyczna metoda `RoutingDoc.main()`, która zapisuje `ROUTING.md` obok modułu. Rekord `Routing.Route` to osobna klasa `Route` z polami `readonly`. Pliki `ROUTING.md` są takie same jak w Javie.

### Co widzimy

`start/Routing.ts` - `Routing.routes()` to routing fasady Strangler Fig jako kod - źródło prawdy. Obok leży ręcznie pisany `start/ROUTING.md`, który twierdzi, że raport obsługuje legacy, i nie zna operacji `cancel`. Test `startDocumentationHasDriftedFromCode` wypisuje rozjazd: `report: dokument mowi legacy, kod mowi new` i `cancel: brak w dokumencie`.

```text
| Operacja | Obsługuje |
| --- | --- |
| book | new |
| report | legacy |
```

### Krok 1: dokument generowany z kodu

**Zmiany:**

1. Powstaje klasa `RoutingDoc`. Metoda `render` buduje tabelę w formacie Markdown z listy zwróconej przez `Routing.routes()`.
2. Metoda `location` wylicza ścieżkę pliku `ROUTING.md` leżącego obok kodu (z adresu modułu, `import.meta.url`), a `main` zapisuje tam wygenerowany dokument.
3. Wywołujemy `RoutingDoc.main()` jednorazowo przez vitest, na przykład z tymczasowego testu albo z konsoli debugowania VS Code przy zatrzymanym teście sceny. Osobnego uruchamiacza plików `.ts` nie ma, bo Node nie rozwiązuje importów `./Routing.js` na pliki `.ts`. Snapshot `step1/` zawiera już wygenerowany plik.
4. Klasa `Routing` się nie zmienia. Jest źródłem prawdy, z którego powstaje dokument.

**Przed (`start/ROUTING.md`):**

```text
# Routing CineLegacy

Aktualizowane ręcznie przy każdej zmianie routingu.

| Operacja | Obsługuje |
| --- | --- |
| book | new |
| report | legacy |
```

**Przed (`Routing.ts` - źródło prawdy, w tym kroku bez zmian):**

```typescript
static routes(): readonly Route[] {
  return Object.freeze([
    new Route('book', 'new'),
    new Route('report', 'new'),
    new Route('cancel', 'legacy'),
  ]);
}
```

**Po (`RoutingDoc.ts` - nowa klasa):**

```typescript
export class RoutingDoc {
  private constructor() {}

  static render(routes: readonly Route[]): string {
    let md = '# Routing CineLegacy\n\n'
      + 'Plik generowany z Routing.routes() przez RoutingDoc - nie edytuj ręcznie.\n\n'
      + '| Operacja | Obsługuje |\n'
      + '| --- | --- |\n';
    for (const route of routes) {
      md += '| ' + route.operation + ' | ' + route.target + ' |' + '\n';
    }
    return md;
  }

  /** Ścieżka dokumentu obok kodu - liczona z adresu modułu, więc działa też po "jump" do start. */
  static location(): string {
    return fileURLToPath(new URL('./ROUTING.md', import.meta.url));
  }

  /** Regeneracja dokumentu - zapisuje ROUTING.md obok modułu. */
  static main(): void {
    writeFileSync(RoutingDoc.location(), RoutingDoc.render(Routing.routes()));
  }
}
```

**Po (`step1/ROUTING.md`):**

```text
# Routing CineLegacy

Plik generowany z Routing.routes() przez RoutingDoc - nie edytuj ręcznie.

| Operacja | Obsługuje |
| --- | --- |
| book | new |
| report | new |
| cancel | legacy |
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m8/s13` - `step1DocumentIsGeneratedFromCode`: zapisany plik równa się wygenerowanemu (przy rozjeździe komunikat `ROUTING.md nieaktualny - uruchom RoutingDoc.main()`).
**Co powiedzieć:** dokument żywy nie może się po cichu rozjechać z kodem, bo przy każdym buildzie test porównuje zapisany plik z wygenerowanym.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s13 0 1`

### Krok 2: architektura przejściowa w dokumencie

**Zmiany:**

1. Klasa `Route` dostaje pola `owner` i `removeWhen` (dopisujemy je ręcznie, a wywołania do uzupełnienia pokazuje `npm run typecheck`): kto odpowiada za trasę i kiedy można ją usunąć.
2. W `routes` uzupełniamy te dane dla każdej trasy. Warunek usunięcia ma tylko `cancel`, bo tylko ją obsługuje jeszcze stary system. Sam routing się nie zmienia.
3. `RoutingDoc.render` dopisuje dwie nowe kolumny.
4. Ponownie uruchamiamy `RoutingDoc.main()`, żeby odświeżyć `ROUTING.md`. Bez tego test zgodności zgłosi nieaktualny plik.

**Przed (`Routing.ts`):**

```typescript
export class Route {
  constructor(readonly operation: string, readonly target: string) {}
}

  static routes(): readonly Route[] {
    return Object.freeze([
      new Route('book', 'new'),
      new Route('report', 'new'),
      new Route('cancel', 'legacy'),
    ]);
  }
```

**Przed (`RoutingDoc.ts`):**

```typescript
static render(routes: readonly Route[]): string {
  let md = '# Routing CineLegacy\n\n'
    + 'Plik generowany z Routing.routes() przez RoutingDoc - nie edytuj ręcznie.\n\n'
    + '| Operacja | Obsługuje |\n'
    + '| --- | --- |\n';
  for (const route of routes) {
    md += '| ' + route.operation + ' | ' + route.target + ' |' + '\n';
  }
  return md;
}
```

**Po (`Routing.ts`):**

```typescript
export class Route {
  constructor(
    readonly operation: string,
    readonly target: string,
    readonly owner: string,
    readonly removeWhen: string,
  ) {}
}

  static routes(): readonly Route[] {
    return Object.freeze([
      new Route('book', 'new', 'zespol Sprzedaz', '-'),
      new Route('report', 'new', 'zespol Raporty', '-'),
      new Route('cancel', 'legacy', 'zespol Sprzedaz',
        'CancelModule w trybie CANDIDATE przez 14 dni'),
    ]);
  }
```

**Po (`RoutingDoc.ts`):**

```typescript
static render(routes: readonly Route[]): string {
  let md = '# Routing CineLegacy\n\n'
    + 'Plik generowany z Routing.routes() przez RoutingDoc - nie edytuj ręcznie.\n\n'
    + '| Operacja | Obsługuje | Właściciel | Usunąć, gdy |\n'
    + '| --- | --- | --- | --- |\n';
  for (const route of routes) {
    md += '| ' + route.operation + ' | ' + route.target + ' | ' + route.owner
      + ' | ' + route.removeWhen + ' |' + '\n';
  }
  return md;
}
```

**Po (`step2/ROUTING.md`):**

```text
# Routing CineLegacy

Plik generowany z Routing.routes() przez RoutingDoc - nie edytuj ręcznie.

| Operacja | Obsługuje | Właściciel | Usunąć, gdy |
| --- | --- | --- | --- |
| book | new | zespol Sprzedaz | - |
| report | new | zespol Raporty | - |
| cancel | legacy | zespol Sprzedaz | CancelModule w trybie CANDIDATE przez 14 dni |
```

(metody `location` i `main` bez zmian)

**Uruchom:** test zielony; `step2EveryTransitionalRouteHasOwnerAndRemovalCriterion`.
**Co powiedzieć:** żywa dokumentacja operacyjna mówi, co działa dziś i kiedy to zniknie. Odpowiedź na pytanie, dlaczego tak zdecydowaliśmy, należy do ADR, czyli do historii (scena s07).
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m8/s13 1 2`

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

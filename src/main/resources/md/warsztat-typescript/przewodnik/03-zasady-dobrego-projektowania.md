# Moduł 3. Zasady dobrego projektowania - warsztat CineLegacy (TypeScript): przewodnik prowadzącego

Szesnaście małych scen w domenie kina CineLegacy pokazuje zasady z modułu 3 jako serie bezpiecznych zmian: DRY, KISS, YAGNI, SOLID, spójność i sprzężenie, granice Clean Architecture, wzorzec jako decyzja odwracalna oraz inwarianty modelu. Każda scena ma kod wyjściowy (`start`) z zapachem lub pułapką i kompletne snapshoty po każdym kroku (`step1`, `step2`, ...). Prowadzący pracuje na żywo w `start`, po każdym kroku uruchamia test sceny i porównuje wynik ze snapshotem.

Port TypeScript: kod scen leży w `typescript/src/workshop/m3/sNN_.../{start,step1,...}`, testy vitest w `typescript/test/workshop/m3/sNN_.../`. Kwoty to `Decimal` z biblioteki decimal.js (odpowiednik `BigDecimal`). `Decimal` nie pamięta skali, więc tam, gdzie Java drukuje kwotę przez `toString()`, port drukuje `toFixed(2)`. Rekordy Javy to klasy z polami `readonly` w konstruktorze, a statyczne metody klas-punktów wejścia to funkcje modułu.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh --lang ts list m3              # lista scen i kroków modułu 3
scripts/warsztat.sh --lang ts test m3/s01          # testy jednej sceny (krótka nazwa wystarczy)
scripts/warsztat.sh --lang ts test m3              # wszystkie sceny modułu (238 testów)
scripts/warsztat.sh --lang ts diff m3/s01 0 1      # co zmienia krok 1 względem start (0 = start)
scripts/warsztat.sh --lang ts diff m3/s01 0 1 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh --lang ts jump m3/s12 3        # przeskok: start = snapshot kroku 3
scripts/warsztat.sh --lang ts next m3/s12          # następny krok do start + podsumowanie zmian
scripts/warsztat.sh next                           # kolejny krok tej samej sceny (język i scena zapamiętane)
scripts/warsztat.sh prev                           # krok wstecz
scripts/warsztat.sh status                         # który krok jest teraz w start
scripts/warsztat.sh --lang ts reset m3/s12         # przywrócenie start z repozytorium
```

- Zasada pokazu: **jeden krok - jeden test - jedno zdanie komentarza**. Nie łącz kroków, nawet jeśli IDE pozwala.
- **Krok po kroku bez numerów:** `scripts/warsztat.sh next` wstawia do `start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `start`. Skrypt pamięta język i ostatnią scenę, więc po pierwszym `--lang ts next m3/sNN` wystarczy samo `next`. Ręczne zmiany w `start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- Jeśli krok na żywo się nie uda albo brakuje czasu: `next` (albo `jump` do konkretnego snapshotu) i kontynuuj od następnego kroku. Po pokazie zawsze `reset`.
- Testy dotykają `start` wyłącznie przez API wspólne dla wszystkich kroków, więc kompilują się w każdym stanie pośrednim. Tam, gdzie refaktoryzacja zmienia konstruktory, scena ma punkt wejścia pełniący rolę composition root: funkcja `confirmReservation()` w `Main.ts` (s11), `reservationController()` w `CinemaApplication.ts` (s12), `describe()` w `CinemaApp.ts` (s13) oraz klasa `TicketDesk` (s16). VS Code nie ma refaktoryzacji Introduce Parameter ani Change Signature - te miejsca poprawiasz ręcznie, a kompilator (czerwone podkreślenia, `npx tsc --noEmit`) wskaże każde wywołanie do zmiany.
- Refaktoryzacje VS Code: menu Refactor... (⌃⇧R) daje m.in. Extract to method in class, Extract to function, Extract to constant, Inline variable, Move to a new file / Move to file. Rename Symbol to F2, Quick Fix ⌘., Go to Definition F12, Find All References ⇧⌥F12. Odpowiednika Safe Delete nie ma: przed usunięciem symbolu sprawdź Find All References, a po usunięciu - kompilator.
- Testy uruchamiasz skryptem (`scripts/warsztat.sh --lang ts test m3/sNN`) albo z rozszerzenia Vitest w VS Code (ikona przy `describe`/`it`).
- Pułapki, których nie da się sprawdzić na edytowanym `start` (bo znikają po naprawie), testy dokumentują na kopii w kroku, który jeszcze ją ma (np. s04 krok 1, s09 krok 1, s15 krok 1).
- Test s13 czyta pliki źródłowe względem katalogu `typescript` - uruchamiaj go skryptem albo z katalogu `typescript` (tak działa vitest z konfiguracją projektu).

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Katalog | Czas |
| --- | --- | --- | --- | --- |
| s01 | 3.1. DRY dotyczy wiedzy, a nie tekstu | 4 | `m3/s01_dryknowledge` | ~12 min |
| s02 | 3.1. Podobny kod to jeszcze nie ta sama wiedza | 3 | `m3/s02_similarity` | ~10 min |
| s03 | 3.1. Podobny kod to jeszcze nie ta sama wiedza | 2 | `m3/s03_falseabstraction` | ~8 min |
| s04 | 3.1. DRY dotyczy wiedzy, a nie tekstu | 2 | `m3/s04_drytests` | ~10 min |
| s05 | 3.1. KISS: najprostsze rozwiązanie, które jest poprawne | 2 | `m3/s05_kiss` | ~8 min |
| s06 | 3.1. YAGNI: buduj dla dzisiejszej potrzeby | 3 | `m3/s06_yagni` | ~12 min |
| s07 | 3.2. SRP: jeden aktor, jeden powód zmiany | 3 | `m3/s07_srp` | ~12 min |
| s08 | 3.2. OCP: zamknij kod na jedną, wybraną oś zmian | 3 | `m3/s08_ocp` | ~10 min |
| s09 | 3.2. LSP: podtyp dotrzymuje obietnic typu bazowego | 2 | `m3/s09_lsp` | ~12 min |
| s10 | 3.2. ISP: interfejs według roli klienta | 2 | `m3/s10_isp` | ~8 min |
| s11 | 3.2. DIP: reguły biznesowe nie importują techniki | 3 | `m3/s11_dip` | ~12 min |
| s12 | 3.4. Przykład: kontroler, który robił wszystko; 9.4. Dwa typowe błędy w podziale na warstwy | 4 | `m3/s12_cleanarchitecture` | ~18 min |
| s13 | 3.3. Ukryj decyzję, która może się zmienić; 3.4. Popularne podejścia mają ten sam rdzeń | 2 | `m3/s13_boundarycheck` | ~12 min |
| s14 | 3.5. Wzorzec jako kierunek refaktoryzacji; 6. Kiedy wzorzec się nie opłaca | 3 | `m3/s14_reversiblepattern` | ~12 min |
| s15 | 3.3. Ukryj decyzję, która może się zmienić; 9.4. Dwa typowe błędy w podziale na warstwy | 2 | `m3/s15_invariants` | ~8 min |
| s16 | 3.3. Ukryj decyzję, która może się zmienić | 2 | `m3/s16_temporalcoupling` | ~6 min |

Katalogi są względne wobec `typescript/src/workshop/`, testy leżą w odpowiednim katalogu pod `typescript/test/workshop/`.

## Scena s01. DRY - jedna wiedza, dwie reprezentacje

**Temat ze slajdów:** 3.1. DRY dotyczy wiedzy, a nie tekstu
**Katalog:** `typescript/src/workshop/m3/s01_dryknowledge` · **Test:** `scripts/warsztat.sh --lang ts test m3/s01` (`S01EquivalenceTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** W `BoxOffice` reguła ceny biletu jest zapisana dwa razy - raz przy sprzedaży, raz przy zwrocie - różnym kodem. Nazywamy obie kopie, sprawdzamy testem, że liczą to samo, zostawiamy jedną i przenosimy ją do klasy `TicketPrice`.

**Zasada:** DRY mówi, że każda wiedza w systemie powinna mieć jedną autorytatywną reprezentację. Chodzi o wiedzę (regułę biznesową), a nie o podobny tekst: dwa różne fragmenty mogą kodować tę samą regułę, a dwa identyczne mogą być przypadkowo podobne.

**Efekt:** Zmiana zniżki studenckiej to teraz edycja jednego miejsca, a zwrot automatycznie używa aktualnego cennika. Reguły samego zwrotu zostają w `BoxOffice`, bo mają innego właściciela.

### Co widzimy

`BoxOffice` sprzedaje bilety i przyjmuje zwroty. Reguła ceny biletu (cena formatu, zniżka typu, seans poranny) jest zapisana dwa razy: w `sell` jako dwa `switch` i procent, w `refund` jako łańcuch `if` i mnożniki. Tekst jest inny, więc żaden detektor duplikatów nic nie znajdzie, ale wiedza jest ta sama. Zmiana zniżki studenckiej wymaga zgodnej edycji dwóch miejsc.

```typescript
// ile kosztował bilet
let paid = new Decimal('25.00');
if (ticket.format === '3D') {
  paid = new Decimal('32.00');
} else if (ticket.format === 'IMAX') {
  paid = new Decimal('40.00');
}
if (ticket.type === 'STUDENT') {
  paid = paid.times(new Decimal('0.75'));
} // ...SENIOR 0.70, CHILD 0.60, poranek -5.00
```

### Krok 1: Extract Method - nazwij drugą kopię wiedzy

**Zmiany:**

1. W metodzie `refund` zaznaczamy blok od komentarza `// ile kosztował bilet` do końca warunku z porannym seansem i wydzielamy go do nowej metody prywatnej `paidFor` (Extract to method in class, ⌃⇧R).
2. W `refund` zostaje w tym miejscu samo wywołanie `this.paidFor(ticket)`. Komentarz usuwamy, bo jego rolę przejęła nazwa metody.
3. Metody `sell` nie ruszamy. Celem kroku jest pokazanie, że `sell` i `paidFor` odpowiadają na to samo pytanie, choć są zapisane inaczej.

**Przed (`BoxOffice.ts`, metoda `refund`):**

```typescript
refund(ticket: Ticket, hoursBeforeStart: number): Decimal {
  // ile kosztował bilet
  let paid = new Decimal('25.00');
  if (ticket.format === '3D') {
    paid = new Decimal('32.00');
  } else if (ticket.format === 'IMAX') {
    paid = new Decimal('40.00');
  }
  if (ticket.type === 'STUDENT') {
    paid = paid.times(new Decimal('0.75'));
  } else if (ticket.type === 'SENIOR') {
    paid = paid.times(new Decimal('0.70'));
  } else if (ticket.type === 'CHILD') {
    paid = paid.times(new Decimal('0.60'));
  }
  if (ticket.start.isBefore(LocalTime.NOON)) {
    paid = paid.minus(new Decimal('5.00'));
  }
  // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
  const percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
  const refund = paid.times(percent)
    .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP)
    .minus(new Decimal('3.00'));
  return Decimal.max(refund, 0).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
}
```

**Po (`BoxOffice.ts`, metody `refund` i `paidFor`):**

```typescript
refund(ticket: Ticket, hoursBeforeStart: number): Decimal {
  const paid = this.paidFor(ticket);
  // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
  const percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
  const refund = paid.times(percent)
    .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP)
    .minus(new Decimal('3.00'));
  return Decimal.max(refund, 0).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
}

private paidFor(ticket: Ticket): Decimal {
  let paid = new Decimal('25.00');
  if (ticket.format === '3D') {
    paid = new Decimal('32.00');
  } else if (ticket.format === 'IMAX') {
    paid = new Decimal('40.00');
  }
  if (ticket.type === 'STUDENT') {
    paid = paid.times(new Decimal('0.75'));
  } else if (ticket.type === 'SENIOR') {
    paid = paid.times(new Decimal('0.70'));
  } else if (ticket.type === 'CHILD') {
    paid = paid.times(new Decimal('0.60'));
  }
  if (ticket.start.isBefore(LocalTime.NOON)) {
    paid = paid.minus(new Decimal('5.00'));
  }
  return paid;
}
```

(metoda `sell` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s01` - 25 testów zielonych (5 przypadków x 5 wariantów).
**Co powiedzieć:** zanim scalimy wiedzę, musimy ją zobaczyć. Nazwa `paidFor` odpowiada na to samo pytanie co `sell`: ile kosztuje ten bilet?
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s01 0 1`

### Krok 2: Extract Method po stronie sprzedaży

**Zmiany:**

1. Całe ciało metody `sell` wydzielamy do nowej metody prywatnej `ticketPrice` (Extract to method in class, ⌃⇧R).
2. Metoda `sell` tylko zwraca wynik `ticketPrice`, więc sprzedaż ma teraz regułę ceny pod osobną nazwą.
3. Po tym ruchu `ticketPrice` i `paidFor` mają ten sam parametr `ticket: Ticket` i ten sam typ wyniku, więc jedną można podstawić za drugą.

**Przed (`BoxOffice.ts`, metoda `sell`):**

```typescript
sell(ticket: Ticket): Decimal {
  let base: Decimal;
  switch (ticket.format) {
    case 'IMAX': base = new Decimal('40.00'); break;
    case '3D': base = new Decimal('32.00'); break;
    default: base = new Decimal('25.00');
  }
  let discount: number;
  switch (ticket.type) {
    case 'STUDENT': discount = 25; break;
    case 'SENIOR': discount = 30; break;
    case 'CHILD': discount = 40; break;
    default: discount = 0;
  }
  let price = base.minus(base.times(discount)
    .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP));
  if (ticket.start.hour < 12) {
    price = price.minus(new Decimal('5.00'));
  }
  return price.toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
}
```

**Po (`BoxOffice.ts`, metody `sell` i `ticketPrice`):**

```typescript
sell(ticket: Ticket): Decimal {
  return this.ticketPrice(ticket);
}

private ticketPrice(ticket: Ticket): Decimal {
  let base: Decimal;
  switch (ticket.format) {
    case 'IMAX': base = new Decimal('40.00'); break;
    case '3D': base = new Decimal('32.00'); break;
    default: base = new Decimal('25.00');
  }
  let discount: number;
  switch (ticket.type) {
    case 'STUDENT': discount = 25; break;
    case 'SENIOR': discount = 30; break;
    case 'CHILD': discount = 40; break;
    default: discount = 0;
  }
  let price = base.minus(base.times(discount)
    .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP));
  if (ticket.start.hour < 12) {
    price = price.minus(new Decimal('5.00'));
  }
  return price.toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
}
```

(metody `refund` i `paidFor` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** teraz obie kopie reguły to dwie prywatne metody o identycznej sygnaturze. Widać, że jedna jest zbędna.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s01 1 2`

### Krok 3: Substitute Algorithm - zwrot korzysta z jednej reguły

**Zmiany:**

1. W metodzie `refund` ręcznie zamieniamy wywołanie `paidFor` na `ticketPrice` i uruchamiamy test. Dopiero zielony test pozwala uznać drugą kopię za zbędną.
2. Usuwamy metodę `paidFor`, bo nikt jej już nie wywołuje (Find All References, ⇧⌥F12, pokazuje zero użyć, a VS Code wyszarza nieużywaną metodę prywatną).
3. Usuwamy import `LocalTime`, który był potrzebny tylko w `paidFor` (Organize Imports, ⇧⌥O).

**Przed (`BoxOffice.ts`, metody `refund` i `paidFor`):**

```typescript
refund(ticket: Ticket, hoursBeforeStart: number): Decimal {
  const paid = this.paidFor(ticket);
  // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
  const percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
  const refund = paid.times(percent)
    .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP)
    .minus(new Decimal('3.00'));
  return Decimal.max(refund, 0).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
}

private paidFor(ticket: Ticket): Decimal {
  let paid = new Decimal('25.00');
  if (ticket.format === '3D') {
    paid = new Decimal('32.00');
  } else if (ticket.format === 'IMAX') {
    paid = new Decimal('40.00');
  }
  if (ticket.type === 'STUDENT') {
    paid = paid.times(new Decimal('0.75'));
  } else if (ticket.type === 'SENIOR') {
    paid = paid.times(new Decimal('0.70'));
  } else if (ticket.type === 'CHILD') {
    paid = paid.times(new Decimal('0.60'));
  }
  if (ticket.start.isBefore(LocalTime.NOON)) {
    paid = paid.minus(new Decimal('5.00'));
  }
  return paid;
}
```

**Po (`BoxOffice.ts`, metoda `refund`, metoda `paidFor` usunięta):**

```typescript
refund(ticket: Ticket, hoursBeforeStart: number): Decimal {
  const paid = this.ticketPrice(ticket);
  // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
  const percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
  const refund = paid.times(percent)
    .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP)
    .minus(new Decimal('3.00'));
  return Decimal.max(refund, 0).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
}
```

(metody `sell` i `ticketPrice` bez zmian)

**Uruchom:** test zielony - to dowód, że obie kopie liczyły to samo dla wszystkich przypadków (w tym zniżki, poranek i zwrot po starcie).
**Co powiedzieć:** Substitute Algorithm jest bezpieczny tylko pod testem równoważności. Gdyby kopie się rozjechały, test pokazałby różnicę. Ustalenie, która wersja reguły jest "prawdziwa", to już rozmowa z biznesem, a nie decyzja programisty.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s01 2 3`

### Krok 4: Extract Class - autorytatywne źródło wiedzy

**Zmiany:**

1. Tworzymy plik `TicketPrice.ts` z klasą `TicketPrice` i wycinamy do jej metody `of` ciało metody `ticketPrice` z `BoxOffice`. VS Code nie ma Extract Class, więc robimy to ręcznie.
2. W `TicketPrice` wydzielamy dwie metody prywatne: `basePrice` zwraca cenę formatu, a `discountPercent` procent zniżki dla typu biletu (Extract to method in class, ⌃⇧R). Kwota 5.00 za seans poranny staje się stałą `MORNING_DISCOUNT` (Extract to constant, ⌃⇧R, jako pole `private static readonly`).
3. `BoxOffice` dostaje pole `ticketPrice` z obiektem nowej klasy, a `sell` i `refund` wołają `this.ticketPrice.of(ticket)`.
4. Potrącenie 3.00 zostaje w `BoxOffice` jako stała `REFUND_DEDUCTION`, bo należy do regulaminu zwrotów, a nie do cennika. Komentarz z progami zwrotu usuwamy, bo powtarzał to, co mówi kod.

**Przed (`BoxOffice.ts`, cała klasa):**

```typescript
export class BoxOffice {
  sell(ticket: Ticket): Decimal {
    return this.ticketPrice(ticket);
  }

  refund(ticket: Ticket, hoursBeforeStart: number): Decimal {
    const paid = this.ticketPrice(ticket);
    // zwrot: >= 24h 100%, < 24h 50%, po starcie 0%; potrącenie 3.00
    const percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
    const refund = paid.times(percent)
      .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP)
      .minus(new Decimal('3.00'));
    return Decimal.max(refund, 0).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }

  private ticketPrice(ticket: Ticket): Decimal {
    let base: Decimal;
    switch (ticket.format) {
      case 'IMAX': base = new Decimal('40.00'); break;
      case '3D': base = new Decimal('32.00'); break;
      default: base = new Decimal('25.00');
    }
    let discount: number;
    switch (ticket.type) {
      case 'STUDENT': discount = 25; break;
      case 'SENIOR': discount = 30; break;
      case 'CHILD': discount = 40; break;
      default: discount = 0;
    }
    let price = base.minus(base.times(discount)
      .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP));
    if (ticket.start.hour < 12) {
      price = price.minus(new Decimal('5.00'));
    }
    return price.toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Po (`BoxOffice.ts`, cała klasa):**

```typescript
export class BoxOffice {
  private static readonly REFUND_DEDUCTION = new Decimal('3.00');

  private readonly ticketPrice = new TicketPrice();

  sell(ticket: Ticket): Decimal {
    return this.ticketPrice.of(ticket);
  }

  refund(ticket: Ticket, hoursBeforeStart: number): Decimal {
    const paid = this.ticketPrice.of(ticket);
    const percent = hoursBeforeStart >= 24 ? 100 : hoursBeforeStart > 0 ? 50 : 0;
    const refund = paid.times(percent)
      .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP)
      .minus(BoxOffice.REFUND_DEDUCTION);
    return Decimal.max(refund, 0).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Po (`TicketPrice.ts`, nowa klasa):**

```typescript
export class TicketPrice {
  private static readonly MORNING_DISCOUNT = new Decimal('5.00');

  of(ticket: Ticket): Decimal {
    const base = this.basePrice(ticket.format);
    let price = base.minus(base.times(this.discountPercent(ticket.type))
      .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP));
    if (ticket.start.hour < 12) {
      price = price.minus(TicketPrice.MORNING_DISCOUNT);
    }
    return price.toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }

  private basePrice(format: string): Decimal {
    switch (format) {
      case 'IMAX': return new Decimal('40.00');
      case '3D': return new Decimal('32.00');
      default: return new Decimal('25.00');
    }
  }

  private discountPercent(type: string): number {
    switch (type) {
      case 'STUDENT': return 25;
      case 'SENIOR': return 30;
      case 'CHILD': return 40;
      default: return 0;
    }
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** reguła ceny ma nazwę w języku problemu i jednego właściciela (cennik). `BoxOffice` zna już tylko własną wiedzę: regulamin zwrotów.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s01 3 4`

### Rozwiązanie i uzasadnienie

`step4/TicketPrice.ts` to jedyna reprezentacja wiedzy "ile kosztuje bilet". Scalenie było uzasadnione od razu, bez czekania na trzecią kopię: dwie kopie tej samej reguły to już ryzyko niezgodnej zmiany. Reguła trzech pomaga poczekać na właściwy kształt abstrakcji, ale nie definiuje DRY.

### Pułapki

- Szukanie duplikacji po tekście: żadne narzędzie nie znajdzie tej kopii, bo była inaczej napisana.
- Scalanie bez testu równoważności - jeśli kopie już się różniły, "cicho" zmieniamy zachowanie.
- Przeniesienie do `TicketPrice` także reguł zwrotu - to inna wiedza z innym właścicielem.

### Pytanie do sali

Gdzie w waszym systemie ta sama reguła żyje w SQL, w kodzie i w dokumentacji jednocześnie? Co jest jej autorytatywnym źródłem?

## Scena s02. Podobieństwo to nie duplikacja

**Temat ze slajdów:** 3.1. Podobny kod to jeszcze nie ta sama wiedza
**Katalog:** `typescript/src/workshop/m3/s02_similarity` · **Test:** `scripts/warsztat.sh --lang ts test m3/s02` (`S02EquivalenceTest.test.ts`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** Klasa `ServiceFee` scala opłatę rezerwacyjną online i potrącenie przy zwrocie tylko dlatego, że obie wyglądają jak "kwota razy liczba sztuk". Wklejamy wspólny kod z powrotem do obu wywołujących, usuwamy martwe gałęzie i dajemy każdej kwocie stałą u jej właściciela.

**Zasada:** Podobny kod to jeszcze nie ta sama wiedza - rozstrzyga pytanie, czy dwie reguły zmieniają się razem i z tego samego powodu. Wspólna metoda dla niezależnych reguł tworzy fałszywą zależność, a chwilowe powtórzenie kodu jest bezpiecznym etapem ich rozdzielania.

**Efekt:** Marketing może zmienić opłatę rezerwacyjną bez ryzyka dla regulaminu zwrotów, a parametr `units = 1` znika. Płacimy za to dwiema podobnie wyglądającymi linijkami, co jest w porządku, bo kodują różną wiedzę.

**Różnica względem Javy:** zagnieżdżony `ServiceFee.Kind` to w porcie osobny eksportowany enum `Kind` w pliku `ServiceFee.ts`. Po kroku 1 plik zawiera już tylko enum. We wstawionych argumentach kroku 1 stoi rzutowanie `(Kind.REFUND as Kind)` - bez niego kompilator TS sam zgłasza porównanie stałych, które nie mają części wspólnej (TS2367), i krok by się nie kompilował. Krok 2 usuwa rzutowanie razem z warunkiem.

### Co widzimy

Ktoś "zDRYował" dwie reguły, bo wyglądały tak samo ("stała kwota razy liczba sztuk"): opłatę rezerwacyjną online (2.00 za bilet, właściciel: sprzedaż online i marketing) i potrącenie przy zwrocie (3.00 za zwrot, właściciel: regulamin zwrotów). Powstała wspólna metoda z przełącznikiem, a `RefundDesk` musi podać `units = 1`, choć ten parametr pasuje tylko drugiej regule.

```typescript
static of(kind: Kind, units: number): Decimal {
  const perUnit = kind === Kind.ONLINE_BOOKING ? new Decimal('2.00') : new Decimal('3.00');
  return perUnit.times(units).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
}
```

### Krok 1: Inline Method - wspólny kod wraca do wywołujących

**Zmiany:**

1. Ciało metody `ServiceFee.of` wklejamy w oba miejsca, które ją wołają, i usuwamy samą metodę (ręcznie, bo VS Code ma tylko Inline variable).
2. W `OnlineCheckout` za parametr `kind` podstawiamy `Kind.ONLINE_BOOKING as Kind`, a za `units` liczbę biletów. Warunek porównuje teraz stałą z nią samą, więc jest zawsze prawdziwy.
3. W `RefundDesk` za `kind` podstawiamy `Kind.REFUND as Kind`, a za `units` liczbę 1. Tu warunek jest zawsze fałszywy.
4. Usuwamy klasę `ServiceFee`. W pliku `ServiceFee.ts` zostaje samo wyliczenie `Kind`, bo warunki jeszcze się do niego odwołują.

**Przed (`OnlineCheckout.ts`, metoda `total`):**

```typescript
total(ticketPrices: readonly Decimal[]): Decimal {
  const tickets = ticketPrices.reduce((sum, price) => sum.plus(price), new Decimal(0));
  return tickets.plus(ServiceFee.of(Kind.ONLINE_BOOKING, ticketPrices.length));
}
```

**Po (`OnlineCheckout.ts`, metoda `total`):**

```typescript
total(ticketPrices: readonly Decimal[]): Decimal {
  const tickets = ticketPrices.reduce((sum, price) => sum.plus(price), new Decimal(0));
  // "as Kind" - wstawiony argument; bez rzutowania kompilator sam zauważy stały warunek
  const perUnit = (Kind.ONLINE_BOOKING as Kind) === Kind.ONLINE_BOOKING
    ? new Decimal('2.00') : new Decimal('3.00');
  return tickets.plus(perUnit.times(ticketPrices.length)
    .toDecimalPlaces(2, Decimal.ROUND_HALF_UP));
}
```

**Przed (`RefundDesk.ts`, metoda `refund`):**

```typescript
refund(paidForTickets: Decimal, percent: number): Decimal {
  const share = paidForTickets.times(percent)
    .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  // "1", bo potrącenie jest za zwrot, a nie za bilet - parametr pasuje tylko drugiej regule
  return Decimal.max(share.minus(ServiceFee.of(Kind.REFUND, 1)), 0);
}
```

**Po (`RefundDesk.ts`, metoda `refund`):**

```typescript
refund(paidForTickets: Decimal, percent: number): Decimal {
  const share = paidForTickets.times(percent)
    .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  // "as Kind" - wstawiony argument; bez rzutowania kompilator sam zauważy stały warunek
  const perUnit = (Kind.REFUND as Kind) === Kind.ONLINE_BOOKING
    ? new Decimal('2.00') : new Decimal('3.00');
  const fee = perUnit.times(1).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  return Decimal.max(share.minus(fee), 0);
}
```

**Przed (`ServiceFee.ts`, wspólna metoda z przełącznikiem):**

```typescript
export enum Kind {
  ONLINE_BOOKING = 'ONLINE_BOOKING',
  REFUND = 'REFUND',
}

export class ServiceFee {
  private constructor() {}

  static of(kind: Kind, units: number): Decimal {
    const perUnit = kind === Kind.ONLINE_BOOKING ? new Decimal('2.00') : new Decimal('3.00');
    return perUnit.times(units).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Po (`ServiceFee.ts`, zostało samo wyliczenie):**

```typescript
export enum Kind {
  ONLINE_BOOKING = 'ONLINE_BOOKING',
  REFUND = 'REFUND',
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s02` - 16 testów zielonych.
**Co powiedzieć:** chwilowo mamy więcej powtórzonego kodu - i to jest w porządku. Powtórzenie kodu to bezpieczny etap rozdzielania fałszywie scalonej wiedzy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s02 0 1`

### Krok 2: Simplify - usuń martwe gałęzie

**Zmiany:**

1. W `OnlineCheckout` warunek jest zawsze prawdziwy, więc zostawiamy tylko kwotę 2.00 (ręcznie) i usuwamy rzutowanie `as Kind`.
2. W `RefundDesk` warunek jest zawsze fałszywy, więc zostawiamy tylko kwotę 3.00. Znika też mnożenie przez 1, które nie miało znaczenia dla zwrotu.
3. Usuwamy zaokrąglanie opłaty `toDecimalPlaces(2, ...)`, bo obie kwoty mają już dwa miejsca po przecinku. Zaokrąglanie procentu zwrotu w `share` zostaje.
4. Usuwamy plik `ServiceFee.ts`, gdy żaden plik nie importuje już `Kind` (Find All References, ⇧⌥F12).

**Przed (`OnlineCheckout.ts`, metoda `total`):**

```typescript
total(ticketPrices: readonly Decimal[]): Decimal {
  const tickets = ticketPrices.reduce((sum, price) => sum.plus(price), new Decimal(0));
  // "as Kind" - wstawiony argument; bez rzutowania kompilator sam zauważy stały warunek
  const perUnit = (Kind.ONLINE_BOOKING as Kind) === Kind.ONLINE_BOOKING
    ? new Decimal('2.00') : new Decimal('3.00');
  return tickets.plus(perUnit.times(ticketPrices.length)
    .toDecimalPlaces(2, Decimal.ROUND_HALF_UP));
}
```

**Po (`OnlineCheckout.ts`, metoda `total`):**

```typescript
total(ticketPrices: readonly Decimal[]): Decimal {
  const tickets = ticketPrices.reduce((sum, price) => sum.plus(price), new Decimal(0));
  return tickets.plus(new Decimal('2.00').times(ticketPrices.length));
}
```

**Przed (`RefundDesk.ts`, metoda `refund`):**

```typescript
refund(paidForTickets: Decimal, percent: number): Decimal {
  const share = paidForTickets.times(percent)
    .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  // "as Kind" - wstawiony argument; bez rzutowania kompilator sam zauważy stały warunek
  const perUnit = (Kind.REFUND as Kind) === Kind.ONLINE_BOOKING
    ? new Decimal('2.00') : new Decimal('3.00');
  const fee = perUnit.times(1).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  return Decimal.max(share.minus(fee), 0);
}
```

**Po (`RefundDesk.ts`, metoda `refund`):**

```typescript
refund(paidForTickets: Decimal, percent: number): Decimal {
  const share = paidForTickets.times(percent)
    .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  return Decimal.max(share.minus(new Decimal('3.00')), 0);
}
```

(plik `ServiceFee.ts` usunięty)

**Uruchom:** test zielony.
**Co powiedzieć:** po uproszczeniu widać, że obie reguły nie miały ze sobą nic wspólnego poza kształtem wyrażenia.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s02 1 2`

### Krok 3: Extract Constant u właściciela reguły

**Zmiany:**

1. W `OnlineCheckout` kwota 2.00 staje się prywatną stałą `BOOKING_FEE_PER_TICKET` (Extract to constant, ⌃⇧R, jako pole `private static readonly`). Nazwa mówi, że opłata jest naliczana za każdy bilet.
2. W `RefundDesk` kwota 3.00 staje się prywatną stałą `REFUND_DEDUCTION` tym samym ruchem.
3. Stałe celowo nie trafiają do wspólnej klasy. Każda mieszka u właściciela swojej reguły i może zmienić się niezależnie od drugiej.

**Przed (`OnlineCheckout.ts`, metoda `total`):**

```typescript
total(ticketPrices: readonly Decimal[]): Decimal {
  const tickets = ticketPrices.reduce((sum, price) => sum.plus(price), new Decimal(0));
  return tickets.plus(new Decimal('2.00').times(ticketPrices.length));
}
```

**Po (`OnlineCheckout.ts`, stała i metoda `total`):**

```typescript
private static readonly BOOKING_FEE_PER_TICKET = new Decimal('2.00');

total(ticketPrices: readonly Decimal[]): Decimal {
  const tickets = ticketPrices.reduce((sum, price) => sum.plus(price), new Decimal(0));
  return tickets.plus(OnlineCheckout.BOOKING_FEE_PER_TICKET.times(ticketPrices.length));
}
```

**Przed (`RefundDesk.ts`, metoda `refund`):**

```typescript
refund(paidForTickets: Decimal, percent: number): Decimal {
  const share = paidForTickets.times(percent)
    .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  return Decimal.max(share.minus(new Decimal('3.00')), 0);
}
```

**Po (`RefundDesk.ts`, stała i metoda `refund`):**

```typescript
private static readonly REFUND_DEDUCTION = new Decimal('3.00');

refund(paidForTickets: Decimal, percent: number): Decimal {
  const share = paidForTickets.times(percent)
    .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  return Decimal.max(share.minus(RefundDesk.REFUND_DEDUCTION), 0);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** każda stała ma nazwę w języku domeny i mieszka u swojego właściciela. Marketing może znieść opłatę rezerwacyjną w promocji, nie dotykając regulaminu zwrotów.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s02 2 3`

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
**Katalog:** `typescript/src/workshop/m3/s03_falseabstraction` · **Test:** `scripts/warsztat.sh --lang ts test m3/s03` (`S03EquivalenceTest.test.ts`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `Pricing.price` obsługuje bilety i karnety przez pięć parametrów, w tym flagi `boolean`, z których każdy wywołujący potrzebuje tylko części. Cofamy abstrakcję do obu kas, upraszczamy martwe gałęzie i sprawdzamy, czy zostało coś wspólnego.

**Zasada:** Fałszywa abstrakcja to wspólny kod, który łączy konteksty bez wspólnej wiedzy i rośnie przez kolejne flagi. Kolejność naprawy: zabezpiecz testami, przenieś kod z powrotem do kontekstów, a wydziel tylko tę wiedzę, która się potwierdzi.

**Efekt:** Zostają dwie proste klasy, a `PassCounter` nie wie nic o formatach i okularach. Wspólnej wiedzy nie było wcale, więc świadomie niczego nowego nie wydzielamy.

### Co widzimy

`Pricing.price` wycenia bilety i karnety (reguła sceny: karnet to 20.00 za wejście na seans 2D), sterowana flagami `boolean`. Kasa biletowa podaje `quantity = 1` i `pass = false`, kasa karnetów podaje format, poranek i okulary "na wszelki wypadek".

```typescript
price(format: string, quantity: number, pass: boolean,
  morning: boolean, ownGlasses: boolean): Decimal {
  let unit: Decimal;
  if (pass) {
    unit = new Decimal('20.00');
  } else { /* format, poranek */ }
  if (format === '3D' && !ownGlasses && !pass) { /* okulary */ }
```

```typescript
return this.pricing.price('2D', entries, true, false, true);   // PassCounter
```

### Krok 1: Inline Method do obu wywołujących

**Zmiany:**

1. Ciało metody `Pricing.price` wklejamy do `TicketCounter.ticket` i `PassCounter.pass` (ręcznie, bo VS Code nie ma Inline Method).
2. Argumenty, które w wywołaniu były stałymi, stają się zmiennymi lokalnymi na początku metody: w `TicketCounter` jest to `pass`, a w `PassCounter` `format`, `pass`, `morning` i `ownGlasses`. Dzięki temu widać, które parametry nigdy nie dotyczyły danego wywołującego.
3. Parametr `quantity` zastępuje liczba 1 w `TicketCounter` i parametr `entries` w `PassCounter`.
4. Usuwamy pustą klasę `Pricing` i pole `pricing` w obu kasach. Flagi na razie zostają, upraszczamy je w następnym kroku.

**Przed (`Pricing.ts`, cała klasa, po kroku usunięta):**

```typescript
export class Pricing {
  price(format: string, quantity: number, pass: boolean,
    morning: boolean, ownGlasses: boolean): Decimal {
    let unit: Decimal;
    if (pass) {
      unit = new Decimal('20.00');
    } else {
      switch (format) {
        case 'IMAX': unit = new Decimal('40.00'); break;
        case '3D': unit = new Decimal('32.00'); break;
        default: unit = new Decimal('25.00');
      }
      if (morning) {
        unit = unit.minus(new Decimal('5.00'));
      }
    }
    if (format === '3D' && !ownGlasses && !pass) {
      unit = unit.plus(new Decimal('3.00'));
    }
    return unit.times(quantity).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Przed (`TicketCounter.ts`, cała klasa):**

```typescript
export class TicketCounter {
  private readonly pricing = new Pricing();

  ticket(format: string, morning: boolean, ownGlasses: boolean): Decimal {
    return this.pricing.price(format, 1, false, morning, ownGlasses);
  }
}
```

**Po (`TicketCounter.ts`, cała klasa):**

```typescript
export class TicketCounter {
  ticket(format: string, morning: boolean, ownGlasses: boolean): Decimal {
    const pass: boolean = false;
    let unit: Decimal;
    if (pass) {
      unit = new Decimal('20.00');
    } else {
      switch (format) {
        case 'IMAX': unit = new Decimal('40.00'); break;
        case '3D': unit = new Decimal('32.00'); break;
        default: unit = new Decimal('25.00');
      }
      if (morning) {
        unit = unit.minus(new Decimal('5.00'));
      }
    }
    if (format === '3D' && !ownGlasses && !pass) {
      unit = unit.plus(new Decimal('3.00'));
    }
    return unit.times(1).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Przed (`PassCounter.ts`, cała klasa):**

```typescript
export class PassCounter {
  private readonly pricing = new Pricing();

  pass(entries: number): Decimal {
    return this.pricing.price('2D', entries, true, false, true);
  }
}
```

**Po (`PassCounter.ts`, cała klasa):**

```typescript
export class PassCounter {
  pass(entries: number): Decimal {
    const format: string = '2D';
    const pass: boolean = true;
    const morning: boolean = false;
    const ownGlasses: boolean = true;
    let unit: Decimal;
    if (pass) {
      unit = new Decimal('20.00');
    } else {
      switch (format) {
        case 'IMAX': unit = new Decimal('40.00'); break;
        case '3D': unit = new Decimal('32.00'); break;
        default: unit = new Decimal('25.00');
      }
      if (morning) {
        unit = unit.minus(new Decimal('5.00'));
      }
    }
    if (format === '3D' && !ownGlasses && !pass) {
      unit = unit.plus(new Decimal('3.00'));
    }
    return unit.times(entries).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Różnica względem Javy:** stałe flagi mają jawny typ (`const format: string = '2D'`, `const pass: boolean = true`). Bez niego TS zawęziłby je do typów literałowych i odrzucił martwe gałęzie `switch` i `if` jako błędy porównania, więc krok by się nie kompilował. Adnotacje znikają w kroku 2 razem z flagami.

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s03` - 18 testów zielonych.
**Co powiedzieć:** najpierw cofamy abstrakcję, dopiero potem myślimy, czy jest w tym kodzie coś naprawdę wspólnego.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s03 0 1`

### Krok 2: Inline Variable i Simplify - martwe gałęzie znikają

**Zmiany:**

1. W `TicketCounter` wstawiamy wartość zmiennej `pass` w miejsca użycia (Inline variable, ⌃⇧R). Gałąź karnetu i warunek `!pass` okazują się zbędne i znikają (upraszczamy ręcznie). Zmienna `unit` zmienia nazwę na `price`.
2. W `PassCounter` robimy to samo z `format`, `pass`, `morning` i `ownGlasses`. Zostaje tylko cena wejścia pomnożona przez liczbę wejść.
3. Stałym kwotom nadajemy nazwy (Extract to constant, ⌃⇧R, jako pole `private static readonly`): `MORNING_DISCOUNT` i `GLASSES_3D` w `TicketCounter` oraz `PRICE_PER_ENTRY` w `PassCounter`.
4. Usuwamy mnożenie przez 1 i końcowe zaokrąglanie, bo wszystkie kwoty mają już dwa miejsca po przecinku, a liczby wejść są całkowite.

**Przed (`TicketCounter.ts`, cała klasa):**

```typescript
export class TicketCounter {
  ticket(format: string, morning: boolean, ownGlasses: boolean): Decimal {
    const pass: boolean = false;
    let unit: Decimal;
    if (pass) {
      unit = new Decimal('20.00');
    } else {
      switch (format) {
        case 'IMAX': unit = new Decimal('40.00'); break;
        case '3D': unit = new Decimal('32.00'); break;
        default: unit = new Decimal('25.00');
      }
      if (morning) {
        unit = unit.minus(new Decimal('5.00'));
      }
    }
    if (format === '3D' && !ownGlasses && !pass) {
      unit = unit.plus(new Decimal('3.00'));
    }
    return unit.times(1).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Po (`TicketCounter.ts`, cała klasa):**

```typescript
export class TicketCounter {
  private static readonly MORNING_DISCOUNT = new Decimal('5.00');
  private static readonly GLASSES_3D = new Decimal('3.00');

  ticket(format: string, morning: boolean, ownGlasses: boolean): Decimal {
    let price: Decimal;
    switch (format) {
      case 'IMAX': price = new Decimal('40.00'); break;
      case '3D': price = new Decimal('32.00'); break;
      default: price = new Decimal('25.00');
    }
    if (morning) {
      price = price.minus(TicketCounter.MORNING_DISCOUNT);
    }
    if (format === '3D' && !ownGlasses) {
      price = price.plus(TicketCounter.GLASSES_3D);
    }
    return price;
  }
}
```

**Przed (`PassCounter.ts`, cała klasa):**

```typescript
export class PassCounter {
  pass(entries: number): Decimal {
    const format: string = '2D';
    const pass: boolean = true;
    const morning: boolean = false;
    const ownGlasses: boolean = true;
    let unit: Decimal;
    if (pass) {
      unit = new Decimal('20.00');
    } else {
      switch (format) {
        case 'IMAX': unit = new Decimal('40.00'); break;
        case '3D': unit = new Decimal('32.00'); break;
        default: unit = new Decimal('25.00');
      }
      if (morning) {
        unit = unit.minus(new Decimal('5.00'));
      }
    }
    if (format === '3D' && !ownGlasses && !pass) {
      unit = unit.plus(new Decimal('3.00'));
    }
    return unit.times(entries).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Po (`PassCounter.ts`, cała klasa):**

```typescript
export class PassCounter {
  private static readonly PRICE_PER_ENTRY = new Decimal('20.00');

  pass(entries: number): Decimal {
    return PassCounter.PRICE_PER_ENTRY.times(entries);
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** po rozdzieleniu okazuje się, że wspólnej wiedzy nie ma wcale - karnet nie wie nic o formatach i okularach. Nie wydzielamy nic nowego.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s03 1 2`

### Rozwiązanie i uzasadnienie

Zamiast jednej metody z pięcioma parametrami mamy dwie proste klasy. Kolejność naprawy była taka: najpierw testy (tutaj test równoważności), potem przeniesienie kodu z powrotem do obu kontekstów, a na końcu wydzielenie tylko potwierdzonej wspólnej wiedzy. W tej scenie takiej wiedzy nie było.

### Pułapki

- Dokładanie kolejnej flagi do fałszywej abstrakcji "bo już jest wspólna metoda".
- Rozdzielanie bez testów: przy flagach łatwo pomylić kolejność argumentów `boolean`.

### Pytanie do sali

Ile flag `boolean` ma najdłuższa metoda w waszym projekcie? Ilu wywołujących używa każdej kombinacji?

## Scena s04. DRY w testach i niezależna wyrocznia

**Temat ze slajdów:** 3.1. DRY dotyczy wiedzy, a nie tekstu
**Katalog:** `typescript/src/workshop/m3/s04_drytests` · **Test:** `scripts/warsztat.sh --lang ts test m3/s04` (`S04SpecsTest.test.ts`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** Specyfikacja cen `TicketPriceSpecs` ma przypadki zaszyfrowane w napisach i liczy oczekiwaną cenę tym samym wzorem co produkcja. Najpierw nadajemy przypadkom czytelne nazwy, potem zastępujemy wyliczanie oczekiwania kwotami policzonymi ręcznie z regulaminu.

**Zasada:** DRY w testach obejmuje fabryki danych i wspólne helpery, ale nie oczekiwaną wartość: test liczący ją algorytmem produkcyjnym traci niezależną wyrocznię. DAMP oznacza, że każdy przypadek czyta się jak zdanie z regulaminu, nawet kosztem pewnego powtórzenia.

**Efekt:** Specyfikacja łapie błędną zniżkę studencką i mówi, który przypadek, jaka kwota oczekiwana i jaka faktyczna. Koszt: przy zmianie cennika kwoty w przykładach trzeba przeliczyć ręcznie - i to jest zamierzone.

**Różnica względem Javy:** mapy taryfy to `ReadonlyMap`, a brak klucza (w Javie NPE) port zapisuje jako `get(...)!`. Poza tym scena jest wierną kopią.

### Co widzimy

Kod produkcyjny sceny (`Tariff`, `TicketPrice`) jest stabilny. Refaktoryzujemy specyfikację cen `TicketPriceSpecs` - w projekcie byłby to plik testowy vitest, tu leży w `src`, żeby działał mechanizm start/stepN. Metoda `run` zwraca listę niespełnionych przypadków. Start jest "maksymalnie DRY": przypadki zaszyfrowane w stringach, a oczekiwana cena liczona z tej samej taryfy i tym samym wzorem co produkcja.

```typescript
private static readonly SPECS = Object.freeze(['IMAX N 20', '3D S 11', '2D E 18', '2D C 10']);
...
const base = price.tariff().basePrices.get(format)!;
const expected = base.minus(discount)
  .minus(start.hour < 12 ? new Decimal('5.00') : new Decimal(0));
```

### Krok 1: DAMP - nazwane przykłady zamiast szyfru

**Zmiany:**

1. Pętlę po zaszyfrowanych napisach `SPECS` zastępujemy w metodzie `run` czterema wywołaniami `check`. Każde podaje nazwę przypadku oraz jawny format, typ biletu i godzinę (zmiana ręczna).
2. Z metody `check` znika rozbijanie napisu i tłumaczenie liter na typy biletów, bo dane przychodzą wprost w parametrach.
3. Wyliczenie oczekiwanej ceny wydzielamy do metody `expectedFromTariff` (Extract to method in class, ⌃⇧R). Dzięki temu widać wprost, że test powtarza algorytm produkcyjny.
4. Metoda `check` nie zwraca już wartości logicznej. Sama dopisuje do listy `failures` komunikat z nazwą przypadku, ceną oczekiwaną i faktyczną.

**Przed (`TicketPriceSpecs.ts`, cała klasa):**

```typescript
export class TicketPriceSpecs {
  private static readonly SPECS = Object.freeze(['IMAX N 20', '3D S 11', '2D E 18', '2D C 10']);

  run(price: TicketPrice): string[] {
    const failures: string[] = [];
    for (const spec of TicketPriceSpecs.SPECS) {
      if (!this.check(price, spec)) {
        failures.push(spec);
      }
    }
    return failures;
  }

  private check(price: TicketPrice, spec: string): boolean {
    const [format = '', code = '', hour = ''] = spec.split(' ');
    let type: string;
    switch (code) {
      case 'S': type = 'STUDENT'; break;
      case 'E': type = 'SENIOR'; break;
      case 'C': type = 'CHILD'; break;
      default: type = 'NORMAL';
    }
    const start = LocalTime.of(Number.parseInt(hour, 10), 0);
    const base = price.tariff().basePrices.get(format)!;
    const discount = base.times(price.tariff().discountPercents.get(type)!)
      .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
    const expected = base.minus(discount)
      .minus(start.hour < 12 ? new Decimal('5.00') : new Decimal(0));
    return price.of(format, type, start).comparedTo(expected) === 0;
  }
}
```

**Po (`TicketPriceSpecs.ts`, cała klasa):**

```typescript
export class TicketPriceSpecs {
  run(price: TicketPrice): string[] {
    const failures: string[] = [];
    this.check(price, 'normalny na wieczornym IMAX', 'IMAX', 'NORMAL', LocalTime.of(20, 0), failures);
    this.check(price, 'student na porannym 3D', '3D', 'STUDENT', LocalTime.of(11, 0), failures);
    this.check(price, 'senior na wieczornym 2D', '2D', 'SENIOR', LocalTime.of(18, 0), failures);
    this.check(price, 'dziecko na porannym 2D', '2D', 'CHILD', LocalTime.of(10, 0), failures);
    return failures;
  }

  private check(price: TicketPrice, example: string, format: string, type: string, start: LocalTime,
    failures: string[]): void {
    const expected = this.expectedFromTariff(price.tariff(), format, type, start);
    const actual = price.of(format, type, start);
    if (actual.comparedTo(expected) !== 0) {
      failures.push(`${example}: oczekiwano ${expected.toFixed(2)}, jest ${actual.toFixed(2)}`);
    }
  }

  private expectedFromTariff(tariff: Tariff, format: string, type: string, start: LocalTime): Decimal {
    const base = tariff.basePrices.get(format)!;
    const discount = base.times(tariff.discountPercents.get(type)!)
      .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
    const morning = start.hour < 12 ? new Decimal('5.00') : new Decimal(0);
    return base.minus(discount).minus(morning);
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s04` - 5 testów zielonych; test `step1IsReadableButStillBlindToTheBug` pokazuje, że z błędną taryfą (zniżka studencka 20% zamiast 25%) krok 1 nadal nic nie zgłasza.
**Co powiedzieć:** czytelność poprawiona, ale test wciąż jest kopią algorytmu. Jeśli algorytm jest zły, test jest zły tak samo.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s04 0 1`

### Krok 2: Jawna oczekiwana wartość - niezależna wyrocznia

**Zmiany:**

1. Metoda `check` dostaje nowy parametr `expected: string` (ręcznie, bo VS Code nie ma Change Signature; kompilator wskaże cztery wywołania do poprawy).
2. W czterech wywołaniach wpisujemy kwoty policzone ręcznie z regulaminu: 40.00, 19.00, 17.50 i 10.00. Teraz oczekiwanie nie zależy od sprawdzanego kodu.
3. Usuwamy metodę `expectedFromTariff`, czyli kopię algorytmu produkcyjnego oraz niepotrzebny już import `Tariff`.

**Przed (`TicketPriceSpecs.ts`, cała klasa):**

```typescript
export class TicketPriceSpecs {
  run(price: TicketPrice): string[] {
    const failures: string[] = [];
    this.check(price, 'normalny na wieczornym IMAX', 'IMAX', 'NORMAL', LocalTime.of(20, 0), failures);
    this.check(price, 'student na porannym 3D', '3D', 'STUDENT', LocalTime.of(11, 0), failures);
    this.check(price, 'senior na wieczornym 2D', '2D', 'SENIOR', LocalTime.of(18, 0), failures);
    this.check(price, 'dziecko na porannym 2D', '2D', 'CHILD', LocalTime.of(10, 0), failures);
    return failures;
  }

  private check(price: TicketPrice, example: string, format: string, type: string, start: LocalTime,
    failures: string[]): void {
    const expected = this.expectedFromTariff(price.tariff(), format, type, start);
    const actual = price.of(format, type, start);
    if (actual.comparedTo(expected) !== 0) {
      failures.push(`${example}: oczekiwano ${expected.toFixed(2)}, jest ${actual.toFixed(2)}`);
    }
  }

  private expectedFromTariff(tariff: Tariff, format: string, type: string, start: LocalTime): Decimal {
    const base = tariff.basePrices.get(format)!;
    const discount = base.times(tariff.discountPercents.get(type)!)
      .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
    const morning = start.hour < 12 ? new Decimal('5.00') : new Decimal(0);
    return base.minus(discount).minus(morning);
  }
}
```

**Po (`TicketPriceSpecs.ts`, cała klasa):**

```typescript
export class TicketPriceSpecs {
  run(price: TicketPrice): string[] {
    const failures: string[] = [];
    this.check(price, 'normalny na wieczornym IMAX', 'IMAX', 'NORMAL', LocalTime.of(20, 0), '40.00', failures);
    this.check(price, 'student na porannym 3D', '3D', 'STUDENT', LocalTime.of(11, 0), '19.00', failures);
    this.check(price, 'senior na wieczornym 2D', '2D', 'SENIOR', LocalTime.of(18, 0), '17.50', failures);
    this.check(price, 'dziecko na porannym 2D', '2D', 'CHILD', LocalTime.of(10, 0), '10.00', failures);
    return failures;
  }

  private check(price: TicketPrice, example: string, format: string, type: string, start: LocalTime,
    expected: string, failures: string[]): void {
    const actual = price.of(format, type, start);
    if (actual.comparedTo(new Decimal(expected)) !== 0) {
      failures.push(`${example}: oczekiwano ${expected}, jest ${actual.toFixed(2)}`);
    }
  }
}
```

**Uruchom:** test zielony; `step2CatchesBrokenStudentDiscount` pokazuje komunikat `student na porannym 3D: oczekiwano 19.00, jest 20.60`.
**Co powiedzieć:** wspólny helper `check` zostaje - współdzielenie fabryki przypadku i formatu komunikatu to dobre DRY w testach. Wyrocznia musi być niezależna od kodu, który sprawdza.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s04 1 2`

### Rozwiązanie i uzasadnienie

DAMP (Descriptive And Meaningful Phrases): każdy przypadek czyta się jak zdanie z regulaminu, oczekiwanie pochodzi z regulaminu, nie z taryfy. Kwoty policz na sali: 32.00 - 25% = 24.00, rano -5.00 = 19.00.

### Pułapki

- "Test sprawdza, czy kod robi to, co robi" - oczekiwanie liczone kodem produkcyjnym lub jego kopią.
- Przesadne DRY w testach: jeden parametryzowany helper z szyfrem zamiast czytelnych przykładów (w vitest: `it.each` z tablicą nieopisanych krotek).
- Odwrotna skrajność: kopiowanie całego przygotowania danych w każdym teście zamiast fabryki.

### Pytanie do sali

W którym waszym teście oczekiwana wartość jest wyliczana, a nie wpisana? Co by się stało, gdyby wzór był zły?

## Scena s05. KISS - złożoność wprowadzona kontra istotna

**Temat ze slajdów:** 3.1. KISS: najprostsze rozwiązanie, które jest poprawne
**Katalog:** `typescript/src/workshop/m3/s05_kiss` · **Test:** `scripts/warsztat.sh --lang ts test m3/s05` (`S05EquivalenceTest.test.ts`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `SeatCounter` wybiera rodzaj miejsc napisem i dynamicznym wywołaniem metody po nazwie, a wolne miejsca liczy wyrażeniem regularnym. Zastępujemy to dwiema jawnymi metodami i zwykłą pętlą po znakach.

**Zasada:** KISS to najmniej złożone rozwiązanie, które poprawnie realizuje aktualne wymagania. Celuje w złożoność wprowadzoną (refleksja, sprytne mechanizmy), a złożoność istotną zostawia, tylko ją nazywa - nie myl go z najmniejszą liczbą linii.

**Efekt:** Literówka w rodzaju miejsc nie przejdzie kompilacji, a Find All References znów pokazuje przepływ. Reguły istotne, jak miejsce zablokowane czy początek strefy VIP, zostają i pilnuje ich test.

**Różnica względem Javy:** refleksję (`getDeclaredMethod(kind + "Rows")`) zastępuje dynamiczne wywołanie po nazwie: ``Reflect.get(this, `${kind}Rows`)``. Zapach jest ten sam - nazwa metody w napisie, metody wierszy wyglądają na nieużywane, literówka wybucha w czasie działania programu (`IllegalStateError`). Strumienie z Javy to operacje na tablicach (`Array.from`, `filter`, `map`), a regex z nazwaną grupą zostaje (`matchAll`).

### Co widzimy

`SeatCounter` liczy wolne miejsca w sali (`'.'` wolne, `'X'` zajęte, `'B'` zablokowane, `' '` przejście) oraz wolne miejsca VIP. Rodzaj miejsc wybierany jest stringiem i wywołaniem dynamicznym, a liczenie idzie przez wyrażenie regularne z nazwaną grupą. VS Code wyszarza `allRows` i `vipRows` jako nieużywane (declared but never read).

```typescript
const rows: unknown = Reflect.get(this, `${kind}Rows`);
if (typeof rows !== 'function') {
  throw new IllegalStateError(`nieznany rodzaj miejsc: ${kind}`);
}
const selected = (rows as (hall: Hall) => Iterable<string>).call(this, hall);
return [...selected]
  .flatMap((row) => [...row.matchAll(SeatCounter.FREE)].map((m) => m.groups?.['seat']))
  .length;
```

### Krok 1: Replace Parameter with Explicit Methods

**Zmiany:**

1. Wywołania `this.free(hall, 'all')` i `this.free(hall, 'vip')` zastępujemy dwiema jawnymi metodami: `freeSeats` dla całej sali i `freeVipSeats` dla strefy VIP (zmiana ręczna).
2. Wybór rzędów z metod `allRows` i `vipRows` przechodzi do nowych metod, a samo liczenie do wspólnej metody `countFree`.
3. Usuwamy metodę `free` z `Reflect.get`, rzutowaniem i rzucaniem `IllegalStateError`. Wyrażenie regularne na razie zostaje.

**Przed (`SeatCounter.ts`, cała klasa):**

```typescript
export class SeatCounter {
  private static readonly FREE = /(?<seat>\.)/g;

  summary(hall: Hall): string {
    return `wolne: ${this.free(hall, 'all')}, wolne VIP: ${this.free(hall, 'vip')}`;
  }

  free(hall: Hall, kind: string): number {
    const rows: unknown = Reflect.get(this, `${kind}Rows`);
    if (typeof rows !== 'function') {
      throw new IllegalStateError(`nieznany rodzaj miejsc: ${kind}`);
    }
    const selected = (rows as (hall: Hall) => Iterable<string>).call(this, hall);
    return [...selected]
      .flatMap((row) => [...row.matchAll(SeatCounter.FREE)].map((m) => m.groups?.['seat']))
      .length;
  }

  // wołane dynamicznie przez free()
  private allRows(hall: Hall): Iterable<string> {
    return hall.rows;
  }

  // wołane dynamicznie przez free()
  private vipRows(hall: Hall): Iterable<string> {
    return Array.from({ length: hall.rows.length }, (_, i) => i + 1)
      .filter((n) => n >= hall.vipFromRow)
      .map((n) => hall.rows[n - 1]!);
  }
}
```

**Po (`SeatCounter.ts`, cała klasa):**

```typescript
export class SeatCounter {
  private static readonly FREE = /(?<seat>\.)/g;

  summary(hall: Hall): string {
    return `wolne: ${this.freeSeats(hall)}, wolne VIP: ${this.freeVipSeats(hall)}`;
  }

  private freeSeats(hall: Hall): number {
    return this.countFree(hall.rows);
  }

  private freeVipSeats(hall: Hall): number {
    return this.countFree(Array.from({ length: hall.rows.length }, (_, i) => i + 1)
      .filter((n) => n >= hall.vipFromRow)
      .map((n) => hall.rows[n - 1]!));
  }

  private countFree(rows: Iterable<string>): number {
    return [...rows]
      .flatMap((row) => [...row.matchAll(SeatCounter.FREE)].map((m) => m.groups?.['seat']))
      .length;
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s05` - 12 testów zielonych.
**Co powiedzieć:** literówka w `'vip'` wybuchała dopiero w czasie działania programu; teraz nie przejdzie kompilacji. Przepływ widać w IDE (⇧⌥F12 Find All References znów działa, F12 prowadzi do definicji).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s05 0 1`

### Krok 2: Substitute Algorithm - zwykłe pętle

**Zmiany:**

1. Nowa metoda `vipRows` oblicza indeks pierwszego rzędu VIP i zwraca resztę tablicy przez `slice`. `Math.min(Math.max(...))` pilnuje, żeby indeks nie wyszedł poza zakres rzędów.
2. Nowa metoda `freeIn` liczy wolne miejsca dwiema zwykłymi pętlami: po rzędach i po znakach w rzędzie. Zastępuje wyrażenie regularne z `countFree`.
3. Stała `FREE` jest teraz znakiem `'.'`, a nie wzorcem, więc wprost mówi, co znaczy wolne miejsce.
4. Metoda `summary` woła `freeIn` dla wszystkich rzędów i dla rzędów VIP. Metody `freeSeats`, `freeVipSeats` i `countFree` nie są już potrzebne i znikają.

**Przed (`SeatCounter.ts`, cała klasa):**

```typescript
export class SeatCounter {
  private static readonly FREE = /(?<seat>\.)/g;

  summary(hall: Hall): string {
    return `wolne: ${this.freeSeats(hall)}, wolne VIP: ${this.freeVipSeats(hall)}`;
  }

  private freeSeats(hall: Hall): number {
    return this.countFree(hall.rows);
  }

  private freeVipSeats(hall: Hall): number {
    return this.countFree(Array.from({ length: hall.rows.length }, (_, i) => i + 1)
      .filter((n) => n >= hall.vipFromRow)
      .map((n) => hall.rows[n - 1]!));
  }

  private countFree(rows: Iterable<string>): number {
    return [...rows]
      .flatMap((row) => [...row.matchAll(SeatCounter.FREE)].map((m) => m.groups?.['seat']))
      .length;
  }
}
```

**Po (`SeatCounter.ts`, cała klasa):**

```typescript
export class SeatCounter {
  private static readonly FREE = '.';

  summary(hall: Hall): string {
    return `wolne: ${this.freeIn(hall.rows)}, wolne VIP: ${this.freeIn(this.vipRows(hall))}`;
  }

  private vipRows(hall: Hall): readonly string[] {
    const firstVipIndex = Math.min(Math.max(hall.vipFromRow - 1, 0), hall.rows.length);
    return hall.rows.slice(firstVipIndex);
  }

  private freeIn(rows: readonly string[]): number {
    let free = 0;
    for (const row of rows) {
      for (const seat of row) {
        if (seat === SeatCounter.FREE) {
          free++;
        }
      }
    }
    return free;
  }
}
```

**Uruchom:** test zielony, także dla rzędu z `'B'` i przejściem.
**Co powiedzieć:** złożoność istotna zostaje (co to jest wolne miejsce, od którego rzędu VIP, obcięcie `vipFromRow` do zakresu), ale jest nazwana. Zniknęła tylko złożoność wprowadzona.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s05 1 2`

### Rozwiązanie i uzasadnienie

KISS to najmniej złożone rozwiązanie, które **poprawnie** realizuje wymagania. Test z zablokowanym miejscem i przejściem pilnuje, że uproszczenie nie zgubiło przypadku.

### Pułapki

- Uproszczenie, które pomija przypadek brzegowy (np. `'B'` liczone jako wolne) - "prostsze, ale błędne".
- Mylenie KISS z najmniejszą liczbą linii: jednolinijkowy regex jest krótszy, ale trudniejszy.

### Pytanie do sali

Jaki "sprytny" mechanizm (dynamiczne wywołania po nazwie, dekoratory, konwencje nazw plików) w waszym kodzie ukrywa przepływ sterowania? Czy daje coś, czego nie da zwykłe wywołanie?

## Scena s06. YAGNI - silnik reguł dla dwóch reguł

**Temat ze slajdów:** 3.1. YAGNI: buduj dla dzisiejszej potrzeby
**Katalog:** `typescript/src/workshop/m3/s06_yagni` · **Test:** `scripts/warsztat.sh --lang ts test m3/s06` (`S06EquivalenceTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `TicketPricer` to silnik z rejestrem pluginów, konfiguracją napisem i kontekstem `Map` - dla dokładnie dwóch reguł. W trzech krokach usuwamy rejestr, zastępujemy mapę typowanymi danymi i wklejamy reguły do jednej klasy.

**Zasada:** YAGNI mówi, żeby nie budować zdolności potrzebnej tylko dla przewidywanego wymagania. Nie zabrania testów, refaktoryzacji ani nazwanych metod - to one pozwalają bezpiecznie odłożyć abstrakcję do chwili, gdy pojawi się realna potrzeba. To praktyczna wersja ostatniego odpowiedzialnego momentu: decyzję o mechanizmie rozszerzeń odkładamy, dopóki nie znamy jego kształtu, a usunięcie spekulacji jest drzwiami dwukierunkowymi.

**Efekt:** Z pięciu typów zostaje jedna klasa z dwiema nazwanymi regułami, a literówka w nazwie reguły nie skompiluje się. Gdy przyjdzie trzecia reguła z innym właścicielem, abstrakcję trzeba będzie wprowadzić ponownie.

**Różnica względem Javy:** kontekst `Map<String, Object>` to `ReadonlyMap<string, unknown>` z rzutowaniami `as LocalTime` / `as number` - te same "rzutowania z mapy", które znikają w kroku 2. Dwa konstruktory `TicketPricer` z Javy to jeden konstruktor z parametrami domyślnymi, a `Supplier<PricingRule>` to funkcja `() => PricingRule`.

### Co widzimy

`TicketPricer` to spekulatywny silnik: rejestr pluginów, konfiguracja napisem `'morning,vip'`, priorytety i kontekst `Map<string, unknown>`. Obsługuje dokładnie dwie reguły (poranek -5.00, VIP +10.00), które nie zależą od kolejności.

```typescript
const context = new Map<string, unknown>();
context.set('start', quote.start);
context.set('row', quote.row);
...
for (const rule of this.registry.resolve(this.activeRules)) {
  if (rule.appliesTo(context)) {
    price = rule.apply(context, price);
  }
}
```

Na żywo: zmień w konstruktorze wartość domyślną `'morning,vip'` na `'morning,vlp'` i uruchom test - błąd konfiguracji wychodzi dopiero w runtime (`IllegalArgumentError: brak reguly: vlp`). Cofnij zmianę.

### Krok 1: Inline Class - rejestr pluginów znika

**Zmiany:**

1. W `TicketPricer` usuń konstruktor z parametrami `registry` i `activeRules`; w ich miejsce dodaj pole `rules` z niezmienną listą `Object.freeze([new MorningRule(), new VipRule()])` (Inline Class dla rejestru). W importach miejsce `RuleRegistry` zajmują `MorningRule`, `VipRule` i `import type { PricingRule }`.
2. W `price` pętla iteruje po `this.rules` zamiast po `this.registry.resolve(this.activeRules)`.
3. Usuń plik `RuleRegistry.ts` - rejestr pluginów i konfiguracja napisem znikają.
4. Usuń metodę `priority()` z interfejsu `PricingRule` oraz jej implementacje w `MorningRule` (`return 10`) i `VipRule` (`return 20`) - była potrzebna tylko do sortowania w rejestrze; przed usunięciem upewnij się, że nie ma innych użyć (Safe Delete). Pozostała treść obu reguł nie zmienia się.

**Przed (`TicketPricer.ts`):**

```typescript
import { Decimal } from 'decimal.js';

import type { TicketQuote } from '../TicketQuote.js';
import { RuleRegistry } from './RuleRegistry.js';

export class TicketPricer {
  constructor(
    private readonly registry: RuleRegistry = RuleRegistry.withDefaults(),
    private readonly activeRules: string = 'morning,vip',
  ) {}

  price(quote: TicketQuote): Decimal {
    const context = new Map<string, unknown>();
    context.set('format', quote.format);
    context.set('start', quote.start);
    context.set('row', quote.row);
    context.set('vipFromRow', quote.vipFromRow);
    let price = this.basePrice(quote.format);
    for (const rule of this.registry.resolve(this.activeRules)) {
      if (rule.appliesTo(context)) {
        price = rule.apply(context, price);
      }
    }
    return price.toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
```

**Po (`TicketPricer.ts`; metoda `basePrice` bez zmian):**

```typescript
import { Decimal } from 'decimal.js';

import type { TicketQuote } from '../TicketQuote.js';
import { MorningRule } from './MorningRule.js';
import type { PricingRule } from './PricingRule.js';
import { VipRule } from './VipRule.js';

export class TicketPricer {
  private readonly rules: readonly PricingRule[] = Object.freeze([new MorningRule(), new VipRule()]);

  price(quote: TicketQuote): Decimal {
    const context = new Map<string, unknown>();
    context.set('format', quote.format);
    context.set('start', quote.start);
    context.set('row', quote.row);
    context.set('vipFromRow', quote.vipFromRow);
    let price = this.basePrice(quote.format);
    for (const rule of this.rules) {
      if (rule.appliesTo(context)) {
        price = rule.apply(context, price);
      }
    }
    return price.toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
```

**Po (`PricingRule.ts`):**

```typescript
import type { Decimal } from 'decimal.js';

export interface PricingRule {
  appliesTo(context: ReadonlyMap<string, unknown>): boolean;

  apply(context: ReadonlyMap<string, unknown>, price: Decimal): Decimal;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s06` - 16 testów zielonych.
**Co powiedzieć:** konfiguracja napisem nie miała żadnego klienta. Teraz literówka w nazwie reguły nie skompiluje się.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s06 0 1`

### Krok 2: Change Signature - typowane dane zamiast mapy

**Zmiany:**

1. W interfejsie `PricingRule` zmień sygnaturę `appliesTo`: parametr `context: ReadonlyMap<string, unknown>` zastąp `quote: TicketQuote`; z `apply` usuń parametr kontekstu - zostaje `apply(price: Decimal)` (Change Signature, ręcznie). Interfejs dostaje `import type { TicketQuote } from '../TicketQuote.js'`.
2. Popraw obie implementacje, które wskaże kompilator: w `MorningRule` warunek to `quote.start.hour < 12`, w `VipRule` - `quote.row >= quote.vipFromRow`; rzutowania `as LocalTime` i `as number` znikają. Obie reguły importują `TicketQuote` (`import type`), a `MorningRule` przestaje importować `LocalTime`.
3. W `TicketPricer.price` usuń budowanie mapy `context` i przekazuj regułom `quote` oraz `price`.

**Przed (`PricingRule.ts`):**

```typescript
import type { Decimal } from 'decimal.js';

export interface PricingRule {
  appliesTo(context: ReadonlyMap<string, unknown>): boolean;

  apply(context: ReadonlyMap<string, unknown>, price: Decimal): Decimal;
}
```

**Przed (`VipRule.ts`, metody; w `MorningRule` analogicznie):**

```typescript
appliesTo(context: ReadonlyMap<string, unknown>): boolean {
  return (context.get('row') as number) >= (context.get('vipFromRow') as number);
}

apply(_context: ReadonlyMap<string, unknown>, price: Decimal): Decimal {
  return price.plus(new Decimal('10.00'));
}
```

**Po (`PricingRule.ts`):**

```typescript
import type { Decimal } from 'decimal.js';

import type { TicketQuote } from '../TicketQuote.js';

export interface PricingRule {
  appliesTo(quote: TicketQuote): boolean;

  apply(price: Decimal): Decimal;
}
```

**Po (`MorningRule.ts`):**

```typescript
import { Decimal } from 'decimal.js';

import type { TicketQuote } from '../TicketQuote.js';
import type { PricingRule } from './PricingRule.js';

export class MorningRule implements PricingRule {
  appliesTo(quote: TicketQuote): boolean {
    return quote.start.hour < 12;
  }

  apply(price: Decimal): Decimal {
    return price.minus(new Decimal('5.00'));
  }
}
```

**Po (`VipRule.ts`):**

```typescript
import { Decimal } from 'decimal.js';

import type { TicketQuote } from '../TicketQuote.js';
import type { PricingRule } from './PricingRule.js';

export class VipRule implements PricingRule {
  appliesTo(quote: TicketQuote): boolean {
    return quote.row >= quote.vipFromRow;
  }

  apply(price: Decimal): Decimal {
    return price.plus(new Decimal('10.00'));
  }
}
```

**Po (`TicketPricer.ts`, metoda `price`; reszta pliku bez zmian):**

```typescript
price(quote: TicketQuote): Decimal {
  let price = this.basePrice(quote.format);
  for (const rule of this.rules) {
    if (rule.appliesTo(quote)) {
      price = rule.apply(price);
    }
  }
  return price.toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** generyczny kontekst to typowa spekulacja "reguła może potrzebować czegokolwiek". Kompilator znów pilnuje nazw pól.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s06 1 2`

### Krok 3: Inline Class dla reguł, usunięcie interfejsu

**Zmiany:**

1. Do `TicketPricer` dodaj prywatne metody `isMorning(quote)` i `isVip(quote)` z ciałami `appliesTo` obu reguł (Inline Class dla `MorningRule` i `VipRule`); w `price` pętlę po regułach zastąp dwoma `if`, a `return` zwraca `price` bez końcowego `toDecimalPlaces`.
2. Kwoty zniżki i dopłaty wydziel do pól `private static readonly MORNING_DISCOUNT = new Decimal('5.00')` i `VIP_SURCHARGE = new Decimal('10.00')` (Extract Constant).
3. Usuń pliki `MorningRule.ts`, `VipRule.ts` i `PricingRule.ts`; pole `rules` w `TicketPricer` i importy tych trzech modułów znikają razem z nimi.

**Przed (`TicketPricer.ts`, fragment):**

```typescript
private readonly rules: readonly PricingRule[] = Object.freeze([new MorningRule(), new VipRule()]);

price(quote: TicketQuote): Decimal {
  let price = this.basePrice(quote.format);
  for (const rule of this.rules) {
    if (rule.appliesTo(quote)) {
      price = rule.apply(price);
    }
  }
  return price.toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
}
```

**Po (`TicketPricer.ts`; metoda `basePrice` bez zmian):**

```typescript
import { Decimal } from 'decimal.js';

import type { TicketQuote } from '../TicketQuote.js';

export class TicketPricer {
  private static readonly MORNING_DISCOUNT = new Decimal('5.00');
  private static readonly VIP_SURCHARGE = new Decimal('10.00');

  price(quote: TicketQuote): Decimal {
    let price = this.basePrice(quote.format);
    if (this.isMorning(quote)) {
      price = price.minus(TicketPricer.MORNING_DISCOUNT);
    }
    if (this.isVip(quote)) {
      price = price.plus(TicketPricer.VIP_SURCHARGE);
    }
    return price;
  }

  private isMorning(quote: TicketQuote): boolean {
    return quote.start.hour < 12;
  }

  private isVip(quote: TicketQuote): boolean {
    return quote.row >= quote.vipFromRow;
  }
```

**Uruchom:** test zielony.
**Co powiedzieć:** YAGNI nie zabrania testów, nazwanych metod ani szwu testowego - cena liczona jest z danych wejściowych, bez zegara i stanu statycznego, więc każdą regułę łatwo sprawdzić. Gdy pojawi się trzecia reguła z innym właścicielem, wydzielimy abstrakcję wtedy.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s06 2 3`

### Rozwiązanie i uzasadnienie

Przejdź z salą pięć pytań ze slajdu o YAGNI (3.1): aktualne wymaganie (2 reguły), nazwa w języku problemu (brak: "plugin", "registry"), czy upraszcza aktualny przypadek (nie), koszt usunięcia (niski - pokazaliśmy). Z pięciu typów została jedna klasa.

### Pułapki

- "YAGNI, więc bez testów" - odwrotnie: testy i małe kroki pozwalają bezpiecznie odraczać decyzje.
- Usunięcie abstrakcji, która chroni aktualną, realną granicę (np. port do bazy) - to nie spekulacja.

### Pytanie do sali

Który mechanizm rozszerzeń w waszym systemie ma dziś jedną albo dwie implementacje? Jaki sygnał powiedziałby, że czas go wprowadzić ponownie?

## Scena s07. SRP - raport dla dwóch aktorów

**Temat ze slajdów:** 3.2. SRP: jeden aktor, jeden powód zmiany
**Katalog:** `typescript/src/workshop/m3/s07_srp` · **Test:** `scripts/warsztat.sh --lang ts test m3/s07` (`S07EquivalenceTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `DailyReport` składa raport dla księgowości i marketingu, a wspólny helper `revenue` sprawia, że zmiana dla jednego aktora cicho zmienia kwoty drugiego. Wydzielamy sekcje, rozdzielamy helper i tworzymy klasę na każdego aktora.

**Zasada:** SRP mówi, że moduł powinien odpowiadać przed jednym aktorem, czyli mieć jeden powód zmiany. To nie jest "klasa robi jedną rzecz" ani jedna metoda na klasę - klasa może mieć kilka metod, jeśli wszystkie zmieniają się dla tego samego aktora.

**Efekt:** Zmiana definicji hitu dotyka tylko `MarketingSection`, a zmiana stawki VAT tylko `AccountingSection`. Koszt: dwie identyczne dziś formuły, powtórzone świadomie, bo to kod, a nie wspólna wiedza.

**Różnica względem Javy:** `StringBuilder` to konkatenacja `out += ...`, a `TreeMap.merge` to zwykła `Map` plus sortowanie wpisów po tytule przed wyborem hitu (kolejność alfabetyczna rozstrzyga remis tak samo jak w Javie).

### Co widzimy

`DailyReport.render` składa raport dla księgowości (przychód brutto i netto wg VAT 8% i 23%) i dla marketingu (hit dnia, liczba biletów). Obie części korzystają ze wspólnego helpera `revenue`. Gdy marketing poprosi "hit dnia licz bez baru", poprawka helpera po cichu zmieni też "Razem brutto" dla księgowości.

```typescript
private revenue(sale: Sale): Decimal {
  return sale.ticketRevenue.plus(sale.barRevenue);
}
...
total = total.plus(this.revenue(sale));                                                          // księgowość
byTitle.set(sale.title, (byTitle.get(sale.title) ?? new Decimal(0)).plus(this.revenue(sale)));  // marketing
```

### Krok 1: Extract Method według aktora

**Zmiany:**

1. Wydziel blok pod komentarzem `// księgowość` do prywatnej metody `accountingSection(sales): string` z własną zmienną `out` (Extract Method).
2. To samo dla bloku pod `// marketing` - metoda `marketingSection(sales): string`.
3. `render` zwraca sklejenie wyników obu metod; komentarze `// księgowość` i `// marketing` znikają - zastępują je nazwy metod. Helpery `revenue` i `net` zostają bez zmian.

**Przed (`DailyReport.ts`, metoda `render`):**

```typescript
render(sales: readonly Sale[]): string {
  let out = '';
  // księgowość
  let tickets = new Decimal('0.00');
  let bar = new Decimal('0.00');
  for (const sale of sales) {
    tickets = tickets.plus(sale.ticketRevenue);
    bar = bar.plus(sale.barRevenue);
  }
  out += 'KSIEGOWOSC\n';
  out += `Bilety brutto ${tickets.toFixed(2)}, netto ${this.net(tickets, 8).toFixed(2)}\n`;
  out += `Bar brutto ${bar.toFixed(2)}, netto ${this.net(bar, 23).toFixed(2)}\n`;
  let total = new Decimal('0.00');
  for (const sale of sales) {
    total = total.plus(this.revenue(sale));
  }
  out += `Razem brutto ${total.toFixed(2)}\n`;
  // marketing
  out += 'MARKETING\n';
  const byTitle = new Map<string, Decimal>();
  let sold = 0;
  for (const sale of sales) {
    byTitle.set(sale.title, (byTitle.get(sale.title) ?? new Decimal(0)).plus(this.revenue(sale)));
    sold += sale.tickets;
  }
  let hit = 'brak';
  let best = new Decimal(0);
  // tytuły w kolejności alfabetycznej - przy remisie wygrywa pierwszy
  for (const [title, value] of [...byTitle.entries()].sort(([a], [b]) => (a < b ? -1 : a > b ? 1 : 0))) {
    if (value.comparedTo(best) > 0) {
      hit = `${title} (${value.toFixed(2)})`;
      best = value;
    }
  }
  out += `Hit dnia: ${hit}\n`;
  out += `Sprzedanych biletow: ${sold}\n`;
  return out;
}
```

**Po (`DailyReport.ts`, metody `render`, `accountingSection` i `marketingSection`; `revenue` i `net` bez zmian):**

```typescript
render(sales: readonly Sale[]): string {
  return this.accountingSection(sales) + this.marketingSection(sales);
}

private accountingSection(sales: readonly Sale[]): string {
  let out = '';
  let tickets = new Decimal('0.00');
  let bar = new Decimal('0.00');
  for (const sale of sales) {
    tickets = tickets.plus(sale.ticketRevenue);
    bar = bar.plus(sale.barRevenue);
  }
  out += 'KSIEGOWOSC\n';
  out += `Bilety brutto ${tickets.toFixed(2)}, netto ${this.net(tickets, 8).toFixed(2)}\n`;
  out += `Bar brutto ${bar.toFixed(2)}, netto ${this.net(bar, 23).toFixed(2)}\n`;
  let total = new Decimal('0.00');
  for (const sale of sales) {
    total = total.plus(this.revenue(sale));
  }
  out += `Razem brutto ${total.toFixed(2)}\n`;
  return out;
}

private marketingSection(sales: readonly Sale[]): string {
  let out = '';
  out += 'MARKETING\n';
  const byTitle = new Map<string, Decimal>();
  let sold = 0;
  for (const sale of sales) {
    byTitle.set(sale.title, (byTitle.get(sale.title) ?? new Decimal(0)).plus(this.revenue(sale)));
    sold += sale.tickets;
  }
  let hit = 'brak';
  let best = new Decimal(0);
  // tytuły w kolejności alfabetycznej - przy remisie wygrywa pierwszy
  for (const [title, value] of [...byTitle.entries()].sort(([a], [b]) => (a < b ? -1 : a > b ? 1 : 0))) {
    if (value.comparedTo(best) > 0) {
      hit = `${title} (${value.toFixed(2)})`;
      best = value;
    }
  }
  out += `Hit dnia: ${hit}\n`;
  out += `Sprzedanych biletow: ${sold}\n`;
  return out;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s07` - 12 testów zielonych (w tym remis tytułów i dzień bez sprzedaży).
**Co powiedzieć:** komentarze nazywały aktorów - teraz nazywają je metody. Helper `revenue` nadal wiąże oba światy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s07 0 1`

### Krok 2: Rozdziel wspólny helper według aktora

**Zmiany:**

1. Skopiuj metodę `revenue` i nazwij kopię `popularity`; ciało na razie identyczne (`sale.ticketRevenue.plus(sale.barRevenue)`).
2. W `marketingSection` zamień wywołanie `this.revenue(sale)` na `this.popularity(sale)`; w `accountingSection` zostaje `revenue`.
3. Nad każdą z metod dodaj komentarz dokumentacyjny (`/** ... */`) z właścicielem: księgowość dla `revenue`, marketing dla `popularity`.

**Przed:**

```typescript
byTitle.set(sale.title, (byTitle.get(sale.title) ?? new Decimal(0)).plus(this.revenue(sale)));
...
private revenue(sale: Sale): Decimal {
  return sale.ticketRevenue.plus(sale.barRevenue);
}
```

**Po (`DailyReport.ts`, zmienione fragmenty; reszta pliku bez zmian):**

```typescript
    byTitle.set(sale.title, (byTitle.get(sale.title) ?? new Decimal(0)).plus(this.popularity(sale)));
...
  /** Księgowość: przychód brutto seansu. */
  private revenue(sale: Sale): Decimal {
    return sale.ticketRevenue.plus(sale.barRevenue);
  }

  /** Marketing: miara popularności filmu (dziś: bilety + bar). */
  private popularity(sale: Sale): Decimal {
    return sale.ticketRevenue.plus(sale.barRevenue);
  }
```

**Uruchom:** test zielony.
**Co powiedzieć:** świadomie powtarzamy kod, nie wiedzę - dziś formuły są równe przypadkiem. To lekcja z DRY (slajd 3.1: dwie identyczne dziś formuły to nie duplikacja wiedzy) w kontekście SRP.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s07 1 2`

### Krok 3: Extract Class - klasa na aktora

**Zmiany:**

1. Nowy plik `AccountingSection.ts`: klasa `AccountingSection` z metodami `render` (dawna `accountingSection`), `revenue` i `net`, przeniesionymi z `DailyReport` (Extract Class, ręcznie).
2. Nowy plik `MarketingSection.ts`: klasa `MarketingSection` z metodami `render` (dawna `marketingSection`) i `popularity`.
3. W `DailyReport` zostają dwa pola (`accounting = new AccountingSection()`, `marketing = new MarketingSection()`) i delegujące `render`; metody sekcji, `revenue`, `popularity` i `net` znikają z `DailyReport` razem z importem `Decimal`.

**Przed (`DailyReport.ts`, szkic; pełne ciała metod pokazują bloki kroków 1 i 2):**

```typescript
export class DailyReport {
  render(sales: readonly Sale[]): string {
    return this.accountingSection(sales) + this.marketingSection(sales);
  }

  private accountingSection(sales: readonly Sale[]): string { ... }

  private marketingSection(sales: readonly Sale[]): string { ... }

  /** Księgowość: przychód brutto seansu. */
  private revenue(sale: Sale): Decimal { ... }

  /** Marketing: miara popularności filmu (dziś: bilety + bar). */
  private popularity(sale: Sale): Decimal { ... }

  private net(gross: Decimal, vatPercent: number): Decimal { ... }
}
```

**Po (`AccountingSection.ts`, nowy plik):**

```typescript
import { Decimal } from 'decimal.js';

import type { Sale } from '../Sale.js';

/** Aktor: księgowość. Zmienia się, gdy zmieniają się stawki VAT lub wymogi sprawozdań. */
export class AccountingSection {
  render(sales: readonly Sale[]): string {
    let out = '';
    let tickets = new Decimal('0.00');
    let bar = new Decimal('0.00');
    for (const sale of sales) {
      tickets = tickets.plus(sale.ticketRevenue);
      bar = bar.plus(sale.barRevenue);
    }
    out += 'KSIEGOWOSC\n';
    out += `Bilety brutto ${tickets.toFixed(2)}, netto ${this.net(tickets, 8).toFixed(2)}\n`;
    out += `Bar brutto ${bar.toFixed(2)}, netto ${this.net(bar, 23).toFixed(2)}\n`;
    let total = new Decimal('0.00');
    for (const sale of sales) {
      total = total.plus(this.revenue(sale));
    }
    out += `Razem brutto ${total.toFixed(2)}\n`;
    return out;
  }

  private revenue(sale: Sale): Decimal {
    return sale.ticketRevenue.plus(sale.barRevenue);
  }

  private net(gross: Decimal, vatPercent: number): Decimal {
    return gross.times(100)
      .dividedBy(100 + vatPercent).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Po (`MarketingSection.ts`, nowy plik):**

```typescript
import { Decimal } from 'decimal.js';

import type { Sale } from '../Sale.js';

/** Aktor: marketing. Zmienia się, gdy marketing zmienia definicję "hitu". */
export class MarketingSection {
  render(sales: readonly Sale[]): string {
    let out = '';
    out += 'MARKETING\n';
    const byTitle = new Map<string, Decimal>();
    let sold = 0;
    for (const sale of sales) {
      byTitle.set(sale.title, (byTitle.get(sale.title) ?? new Decimal(0)).plus(this.popularity(sale)));
      sold += sale.tickets;
    }
    let hit = 'brak';
    let best = new Decimal(0);
    // tytuły w kolejności alfabetycznej - przy remisie wygrywa pierwszy
    for (const [title, value] of [...byTitle.entries()].sort(([a], [b]) => (a < b ? -1 : a > b ? 1 : 0))) {
      if (value.comparedTo(best) > 0) {
        hit = `${title} (${value.toFixed(2)})`;
        best = value;
      }
    }
    out += `Hit dnia: ${hit}\n`;
    out += `Sprzedanych biletow: ${sold}\n`;
    return out;
  }

  private popularity(sale: Sale): Decimal {
    return sale.ticketRevenue.plus(sale.barRevenue);
  }
}
```

**Po (`DailyReport.ts`):**

```typescript
import type { Sale } from '../Sale.js';
import { AccountingSection } from './AccountingSection.js';
import { MarketingSection } from './MarketingSection.js';

export class DailyReport {
  private readonly accounting = new AccountingSection();
  private readonly marketing = new MarketingSection();

  render(sales: readonly Sale[]): string {
    return this.accounting.render(sales) + this.marketing.render(sales);
  }
}
```

**Uruchom:** test zielony - dokument identyczny co do znaku.
**Co powiedzieć:** `DailyReport` koordynuje, ale nie zna polityk. Zmiana definicji hitu dotyka tylko `MarketingSection`, zmiana stawki VAT tylko `AccountingSection`.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s07 2 3`

### Rozwiązanie i uzasadnienie

Odpowiedzialność = aktor i jego powód zmiany, nie "jedna rzecz". `AccountingSection` ma trzy metody i to jest w porządku: wszystkie zmieniają się dla księgowości. Obie sekcje są eksportowane (w Javie byłyby package-private) - TypeScript nie ma widoczności pakietowej, więc granicę "tylko dla `DailyReport`" wyznacza tu konwencja, a w większym projekcie reguła importów (jak w s13).

### Pułapki

- Dzielenie na klasy "po jednej metodzie" zamiast według aktora.
- Zostawienie wspólnego helpera między nowymi klasami (np. w module `reportUtils.ts`) - powrót do problemu.

### Pytanie do sali

Kto w waszej organizacji zgłasza zmiany do największej klasy w systemie? Ilu to różnych aktorów?

## Scena s08. OCP na wybranej osi - formaty seansu

**Temat ze slajdów:** 3.2. OCP: zamknij kod na jedną, wybraną oś zmian
**Katalog:** `typescript/src/workshop/m3/s08_ocp` · **Test:** `scripts/warsztat.sh --lang ts test m3/s08` (`S08EquivalenceTest.test.ts`, `S08NewFormatTest.test.ts`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** Wiedza o formatach seansu jest rozsiana po trzech `switch` na napisach, więc nowy format wymaga edycji wielu miejsc. Zamieniamy napisy na enum, przenosimy do typu `Format` dane formatów i dodajemy 4DX jedną linią.

**Zasada:** OCP to możliwość rozszerzenia wybranego zachowania bez modyfikowania stabilnej części. Zamyka się kod na jedną, realnie rosnącą oś zmian, nie na wszystkie naraz, a nie każdy `switch` łamie OCP - wyczerpujący `switch` na enumie (z `assertNever` zamiast `default`) bywa dobrym modelem zamkniętego zbioru.

**Efekt:** Dodanie formatu to zmiana tylko w `Format`, a `ScreeningOffer` nie zmienia się ani o znak. Na inne osie, na przykład nową dopłatę, klasa nadal nie jest zamknięta - i nie musi.

**Różnica względem Javy:** w kroku 1 enum TS ma wartości-kody (`TWO_D = '2D'`) i osobną funkcję `parseFormat`, a `switch` bez `default` z Javy to `default: return assertNever(format)` - efekt ten sam: nowa wartość enuma to błąd kompilacji w każdym `switch`. Enum TS nie może mieć pól, więc w krokach 2-3 `Format` jest klasą z instancjami statycznymi i prywatnym konstruktorem, który sam dopisuje instancję do listy `ALL` (odpowiednik `values()`) - nowy format to nadal jedna linia.

### Co widzimy

Wiedza o formatach (2D, 3D, IMAX) jest rozsiana po trzech `switch` na stringu: cena bazowa, okulary 3D, etykieta. Kino kupuje salę 4DX - trzeba edytować każdy `switch`, a zapomniany trafi do `default`.

```typescript
let glasses: Decimal;
switch (format) {
  case '3D': glasses = ownGlasses ? new Decimal(0) : new Decimal('3.00'); break;
  default: glasses = new Decimal(0);
}
```

### Krok 1: Replace Type Code with Enum

**Zmiany:**

1. Tworzymy plik `Format.ts` z `enum Format`, którego wartościami są kody tekstowe, oraz funkcję `parseFormat`, która zamienia kod na wartość enuma. Nieznany kod jest teraz odrzucany w jednym miejscu.
2. W `ScreeningOffer` metody `price` i `label` najpierw zamieniają kod na `Format`, a potem wszystkie trzy `switch` działają na enumie zamiast na napisach.
3. Gałęzie `default` zastępujemy przez `return assertNever(format)` z `shared/assertNever.ts`. Dzięki temu kompilator zgłosi błąd w każdym `switch`, który nie obsłuży nowej wartości.

**Przed (`ScreeningOffer.ts`, cała klasa):**

```typescript
export class ScreeningOffer {
  price(format: string, ownGlasses: boolean): Decimal {
    let base: Decimal;
    switch (format) {
      case '2D': base = new Decimal('25.00'); break;
      case '3D': base = new Decimal('32.00'); break;
      case 'IMAX': base = new Decimal('40.00'); break;
      default: throw new IllegalArgumentError(`nieznany format: ${format}`);
    }
    let glasses: Decimal;
    switch (format) {
      case '3D': glasses = ownGlasses ? new Decimal(0) : new Decimal('3.00'); break;
      default: glasses = new Decimal(0);
    }
    return base.plus(glasses);
  }

  label(format: string): string {
    switch (format) {
      case '2D': return '2D';
      case '3D': return '3D - okulary';
      case 'IMAX': return 'IMAX - ekran laserowy';
      default: throw new IllegalArgumentError(`nieznany format: ${format}`);
    }
  }
}
```

**Po (`Format.ts`, nowy plik):**

```typescript
export enum Format {
  TWO_D = '2D',
  THREE_D = '3D',
  IMAX = 'IMAX',
}

export function parseFormat(code: string): Format {
  for (const format of Object.values(Format)) {
    if (format === code) {
      return format;
    }
  }
  throw new IllegalArgumentError(`nieznany format: ${code}`);
}
```

**Po (`ScreeningOffer.ts`, cała klasa):**

```typescript
export class ScreeningOffer {
  price(code: string, ownGlasses: boolean): Decimal {
    const format = parseFormat(code);
    let base: Decimal;
    switch (format) {
      case Format.TWO_D: base = new Decimal('25.00'); break;
      case Format.THREE_D: base = new Decimal('32.00'); break;
      case Format.IMAX: base = new Decimal('40.00'); break;
      default: return assertNever(format);
    }
    let glasses: Decimal;
    switch (format) {
      case Format.THREE_D: glasses = ownGlasses ? new Decimal(0) : new Decimal('3.00'); break;
      case Format.TWO_D:
      case Format.IMAX: glasses = new Decimal(0); break;
      default: return assertNever(format);
    }
    return base.plus(glasses);
  }

  label(code: string): string {
    const format = parseFormat(code);
    switch (format) {
      case Format.TWO_D: return '2D';
      case Format.THREE_D: return '3D - okulary';
      case Format.IMAX: return 'IMAX - ekran laserowy';
      default: return assertNever(format);
    }
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s08` - 18 testów zielonych.
**Co powiedzieć:** to jeszcze nie OCP, ale już bezpieczny, zamknięty zbiór: nowa wartość enuma to błąd kompilacji w każdym `switch`, który jej nie obsłuży (`assertNever` przyjmuje tylko typ `never`). Dla małego, stabilnego zbioru to często wystarcza.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s08 0 1`

### Krok 2: Dane zamiast gałęzi - wiedza przeniesiona do typu `Format`

**Zmiany:**

1. `Format` przestaje być enumem i staje się klasą z prywatnym konstruktorem, statycznymi instancjami `TWO_D`, `THREE_D`, `IMAX` oraz polami `basePrice`, `needsGlasses` i `label`. Liczby i teksty przechodzą tu z gałęzi `switch`.
2. Każda instancja dopisuje się w konstruktorze do tablicy `ALL`, po której szuka `Format.parse`. Ta metoda zastępuje funkcję `parseFormat`.
3. W `ScreeningOffer` każdy `switch` zastępujemy odczytem danych z obiektu `Format` (ręcznie; to odmiana Replace Conditional with Polymorphism, w której różnią się dane, a nie metody).
4. Dopłata za okulary staje się stałą `GLASSES` w `ScreeningOffer` (Extract to constant, ⌃⇧R, jako pole `private static readonly`), bo jest taka sama dla każdego formatu, który wymaga okularów.

**Przed (`Format.ts`, enum i funkcja `parseFormat`):**

```typescript
export enum Format {
  TWO_D = '2D',
  THREE_D = '3D',
  IMAX = 'IMAX',
}

export function parseFormat(code: string): Format {
  for (const format of Object.values(Format)) {
    if (format === code) {
      return format;
    }
  }
  throw new IllegalArgumentError(`nieznany format: ${code}`);
}
```

**Po (`Format.ts`, cała klasa):**

```typescript
export class Format {
  private static readonly ALL: Format[] = [];

  static readonly TWO_D = new Format('2D', new Decimal('25.00'), false, '2D');
  static readonly THREE_D = new Format('3D', new Decimal('32.00'), true, '3D - okulary');
  static readonly IMAX = new Format('IMAX', new Decimal('40.00'), false, 'IMAX - ekran laserowy');

  private constructor(
    private readonly code: string,
    readonly basePrice: Decimal,
    readonly needsGlasses: boolean,
    readonly label: string,
  ) {
    Format.ALL.push(this);
  }

  static values(): readonly Format[] {
    return Object.freeze([...Format.ALL]);
  }

  static parse(code: string): Format {
    for (const format of Format.ALL) {
      if (format.code === code) {
        return format;
      }
    }
    throw new IllegalArgumentError(`nieznany format: ${code}`);
  }
}
```

**Przed (`ScreeningOffer.ts`, cała klasa):**

```typescript
export class ScreeningOffer {
  price(code: string, ownGlasses: boolean): Decimal {
    const format = parseFormat(code);
    let base: Decimal;
    switch (format) {
      case Format.TWO_D: base = new Decimal('25.00'); break;
      case Format.THREE_D: base = new Decimal('32.00'); break;
      case Format.IMAX: base = new Decimal('40.00'); break;
      default: return assertNever(format);
    }
    let glasses: Decimal;
    switch (format) {
      case Format.THREE_D: glasses = ownGlasses ? new Decimal(0) : new Decimal('3.00'); break;
      case Format.TWO_D:
      case Format.IMAX: glasses = new Decimal(0); break;
      default: return assertNever(format);
    }
    return base.plus(glasses);
  }

  label(code: string): string {
    const format = parseFormat(code);
    switch (format) {
      case Format.TWO_D: return '2D';
      case Format.THREE_D: return '3D - okulary';
      case Format.IMAX: return 'IMAX - ekran laserowy';
      default: return assertNever(format);
    }
  }
}
```

**Po (`ScreeningOffer.ts`, cała klasa):**

```typescript
export class ScreeningOffer {
  private static readonly GLASSES = new Decimal('3.00');

  price(code: string, ownGlasses: boolean): Decimal {
    const format = Format.parse(code);
    const glasses = format.needsGlasses && !ownGlasses ? ScreeningOffer.GLASSES : new Decimal(0);
    return format.basePrice.plus(glasses);
  }

  label(code: string): string {
    return Format.parse(code).label;
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** `ScreeningOffer` jest zamknięta na oś "format seansu". Nie jest zamknięta na inne osie (nowa dopłata za fotel premium ją zmieni) - i nie musi.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s08 1 2`

### Krok 3: Nowy format 4DX - jedna linia

**Zmiany:**

1. W `Format` dopisujemy jedną nową instancję `FOUR_DX` z kodem, ceną 45.00, informacją o okularach i etykietą.
2. Klasy `ScreeningOffer` nie otwieramy. Odczyta cenę, okulary i etykietę nowego formatu tym samym kodem co dla pozostałych.

**Przed (`Format.ts`, statyczne instancje):**

```typescript
static readonly TWO_D = new Format('2D', new Decimal('25.00'), false, '2D');
static readonly THREE_D = new Format('3D', new Decimal('32.00'), true, '3D - okulary');
static readonly IMAX = new Format('IMAX', new Decimal('40.00'), false, 'IMAX - ekran laserowy');
```

**Po (`Format.ts`, statyczne instancje):**

```typescript
static readonly TWO_D = new Format('2D', new Decimal('25.00'), false, '2D');
static readonly THREE_D = new Format('3D', new Decimal('32.00'), true, '3D - okulary');
static readonly IMAX = new Format('IMAX', new Decimal('40.00'), false, 'IMAX - ekran laserowy');
static readonly FOUR_DX = new Format('4DX', new Decimal('45.00'), true, '4DX - ruchome fotele');
```

(reszta `Format` i cała klasa `ScreeningOffer` bez zmian)

**Uruchom:** test zielony; `S08NewFormatTest` sprawdza 4DX: 48.00 bez własnych okularów, 45.00 z własnymi.
**Co powiedzieć:** `scripts/warsztat.sh --lang ts diff m3/s08 2 3` pokazuje zmianę tylko w `Format` - `ScreeningOffer` nie zmieniła się ani o znak. To jest OCP: rozszerzenie wybranego zachowania bez modyfikacji stabilnej części.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s08 2 3`

### Rozwiązanie i uzasadnienie

Formaty to dane, więc typ z polami (w Javie enum, w TS klasa z instancjami statycznymi) jest prostszy niż hierarchia klas. Polimorfizm klas opłaciłby się, gdyby formaty miały różne algorytmy (np. dynamiczną cenę 4DX), a nie różne liczby.

### Pułapki

- "Każdy `switch` łamie OCP" - wyczerpujący `switch` na enumie (albo unii literałów) z `assertNever` to często dobry model zamkniętego zbioru.
- Próba zamknięcia klasy na wszystkie osie naraz: interfejsy dla dopłat, formatów, typów biletów "na zapas".

### Pytanie do sali

Która oś zmian w waszym systemie rośnie najszybciej? Czy kod jest zamknięty właśnie na nią?

## Scena s09. LSP i test kontraktowy

**Temat ze slajdów:** 3.2. LSP: podtyp dotrzymuje obietnic typu bazowego
**Katalog:** `typescript/src/workshop/m3/s09_lsp` · **Test:** `scripts/warsztat.sh --lang ts test m3/s09` (`S09ContractTest.test.ts`, `S09EquivalenceTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** `ReadOnlyHall` dziedziczy po `Hall`, ale na `reserve` rzuca wyjątek, więc łamie kontrakt sali bazowej. Wydzielamy interfejs odczytu `SeatMap` i zastępujemy dziedziczenie delegacją.

**Zasada:** LSP wymaga, by podtyp dało się podstawić za typ bazowy bez zmiany zachowania: nie może wzmacniać warunków wstępnych ani osłabiać końcowych. Kompilator tego nie sprawdzi, dlatego ten sam test kontraktowy uruchamia się dla każdej implementacji, a `UnsupportedOperationError` (odpowiednik `UnsupportedOperationException`) ocenia się względem kontraktu typu bazowego.

**Efekt:** Sala archiwalna spełnia tylko kontrakt odczytu, który naprawdę obiecuje, a przekazanie jej do kasy kończy się błędem kompilacji zamiast wyjątkiem w czasie działania programu. Test daje dowody zgodności dla sprawdzonych stanów, nie formalny dowód.

**Różnica względem Javy:** TypeScript nie ma `final` ani chronionego przeciążenia konstruktora. W `start` i kroku 1 `Hall` ma jeden konstruktor `Hall(capacity, alreadyTaken = [])` z drugim parametrem "dla podklas"; w kroku 2 parametr znika, a "final" jest zapisane w dokumentacji klasy (`@sealed`). Typowanie strukturalne działa na korzyść lekcji: w kroku 2 `ReadOnlyHall` nie ma `reserve`, więc kompilator nie pozwala przekazać jej do kasy ani dodać do listy sal w teście kontraktowym. W `S09ContractTest` sale z każdego kroku pasują strukturalnie do widoku testu `HallUnderTest` bez adapterów - adapter `readOnly(...)` potrzebny jest tylko sali archiwalnej z kroku 2.

### Co widzimy

`Hall` ma udokumentowany kontrakt `reserve`: wolne miejsce zostaje zajęte, `freeSeats()` maleje o 1, zajęte miejsce daje `IllegalStateError`. Kontrakt nie przewiduje odmowy. `ReadOnlyHall extends Hall` (plan zamkniętego seansu dla raportów) nadpisuje `reserve` rzucając `UnsupportedOperationError` - wzmacnia warunek wstępny do "nigdy".

```typescript
export class ReadOnlyHall extends Hall {
  constructor(capacity: number, taken: Iterable<number>) {
    super(capacity, taken);
  }

  override reserve(_seat: number): void {
    throw new UnsupportedOperationError('sala archiwalna - tylko do odczytu');
  }
}
```

Pokaż `S09ContractTest`: ten sam zestaw sprawdzeń (`obeysReserveContract`) uruchamiany dla każdej implementacji. `readOnlyHallAsSubclassBreaksTheReserveContract` dokumentuje, że sala archiwalna go łamie.

### Krok 1: Extract Interface - rola odczytu

**Zmiany:**

1. Z klasy `Hall` wydzielamy interfejs `SeatMap` z rolą odczytu: `isFree`, `freeSeats` i `capacity` (ręcznie, bo VS Code nie wydziela interfejsu z klasy). Metoda `reserve` celowo do niego nie trafia.
2. `Hall` implementuje `SeatMap`. Poza nagłówkiem klasy nic się w niej nie zmienia.
3. Metoda `OccupancyReport.describe` przyjmuje `SeatMap` zamiast `Hall`, bo raport tylko czyta plan miejsc (ręczna zmiana typu parametru). Parametr nazywa się teraz `seats`.
4. `ReadOnlyHall` na razie się nie zmienia, więc wciąż dziedziczy po `Hall` i wciąż łamie jego kontrakt.

**Przed (`Hall.ts`, nagłówek klasy i metody odczytu):**

```typescript
export class Hall {
  private readonly capacityValue: number;
  private readonly taken = new Set<number>();

  isFree(seat: number): boolean {
    return seat >= 1 && seat <= this.capacityValue && !this.taken.has(seat);
  }

  freeSeats(): number {
    return this.capacityValue - this.taken.size;
  }

  capacity(): number {
    return this.capacityValue;
  }
}
```

**Po (`Hall.ts`, nagłówek klasy i metody odczytu):**

```typescript
export class Hall implements SeatMap {
  private readonly capacityValue: number;
  private readonly taken = new Set<number>();

  isFree(seat: number): boolean {
    return seat >= 1 && seat <= this.capacityValue && !this.taken.has(seat);
  }

  freeSeats(): number {
    return this.capacityValue - this.taken.size;
  }

  capacity(): number {
    return this.capacityValue;
  }
}
```

(konstruktor i metoda `reserve` bez zmian)

**Po (`SeatMap.ts`, nowy interfejs):**

```typescript
export interface SeatMap {
  isFree(seat: number): boolean;

  freeSeats(): number;

  capacity(): number;
}
```

**Przed (`OccupancyReport.ts`, cała klasa):**

```typescript
export class OccupancyReport {
  describe(hall: Hall): string {
    return `zajete ${hall.capacity() - hall.freeSeats()} z ${hall.capacity()}`;
  }
}
```

**Po (`OccupancyReport.ts`, cała klasa):**

```typescript
export class OccupancyReport {
  describe(seats: SeatMap): string {
    return `zajete ${seats.capacity() - seats.freeSeats()} z ${seats.capacity()}`;
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s09` - 13 testów zielonych; kontrakt odczytu (`everySeatMapObeysTheReadContract`) spełniają obie sale.
**Co powiedzieć:** sala archiwalna jest doskonałym `SeatMap` - problemem nie jest ona, tylko dziedziczenie po typie, którego kontraktu nie spełnia.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s09 0 1`

### Krok 2: Replace Inheritance with Delegation

**Zmiany:**

1. `ReadOnlyHall` nie dziedziczy już po `Hall`, tylko implementuje `SeatMap` (ręcznie, bo VS Code nie ma Replace Inheritance with Delegation).
2. Dostaje prywatne pole `snapshot` typu `Hall`. Konstruktor tworzy w nim własną salę i rezerwuje w niej zajęte miejsca.
3. `isFree`, `freeSeats` i `capacity` delegują do tego pola (Quick Fix ⌘. > Implement interface 'SeatMap' wygeneruje szkielety metod). Nadpisana metoda `reserve`, która rzucała wyjątek, znika.
4. W `Hall` usuwamy drugi parametr konstruktora, a w dokumentacji klasy zapisujemy, że nie wolno po niej dziedziczyć (`@sealed`), bo nie ma już podklas.

**Przed (`ReadOnlyHall.ts`, cała klasa):**

```typescript
export class ReadOnlyHall extends Hall {
  constructor(capacity: number, taken: Iterable<number>) {
    super(capacity, taken);
  }

  override reserve(_seat: number): void {
    throw new UnsupportedOperationError('sala archiwalna - tylko do odczytu');
  }
}
```

**Po (`ReadOnlyHall.ts`, cała klasa):**

```typescript
export class ReadOnlyHall implements SeatMap {
  private readonly snapshot: Hall;

  constructor(capacity: number, taken: Iterable<number>) {
    this.snapshot = new Hall(capacity);
    for (const seat of taken) {
      this.snapshot.reserve(seat);
    }
  }

  isFree(seat: number): boolean {
    return this.snapshot.isFree(seat);
  }

  freeSeats(): number {
    return this.snapshot.freeSeats();
  }

  capacity(): number {
    return this.snapshot.capacity();
  }
}
```

**Przed (`Hall.ts`, nagłówek, pola i konstruktor):**

```typescript
export class Hall implements SeatMap {
  private readonly capacityValue: number;
  private readonly taken = new Set<number>();

  // Drugi parametr tylko dla podklas (sala z już zajętymi miejscami).
  constructor(capacityValue: number, alreadyTaken: Iterable<number> = []) {
    this.capacityValue = capacityValue;
    for (const seat of alreadyTaken) {
      this.taken.add(seat);
    }
  }

}
```

**Po (`Hall.ts`, nagłówek, pola i konstruktor):**

```typescript
export class Hall implements SeatMap {
  private readonly capacityValue: number;
  private readonly taken = new Set<number>();

  constructor(capacityValue: number) {
    this.capacityValue = capacityValue;
  }

}
```

(pozostałe metody `Hall` bez zmian)

**Uruchom:** test zielony. Spróbuj na żywo przekazać `ReadOnlyHall` do `BoxOffice.sell` - kompilator odmówi (brak `reserve`, a prywatne pola `Hall` i tak nie pozwalają podstawić innej klasy).
**Co powiedzieć:** zamiast wyjątku w czasie działania programu mamy błąd kompilacji. Kontraktu `Hall` nie łamie już żadna klasa, bo sala archiwalna nie obiecuje rezerwacji.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s09 1 2`

### Rozwiązanie i uzasadnienie

Mamy teraz dwie role, dwa kontrakty i dwa testy kontraktowe. Test daje dowody zgodności dla sprawdzonych stanów, nie formalny dowód LSP. Alternatywa równie poprawna: osłabić kontrakt bazowy (np. `canReserve(): boolean` w kontrakcie) - wtedy `UnsupportedOperationError` przestaje łamać LSP, ale każdy klient musi obsłużyć odmowę.

### Pułapki

- "Kompiluje się, więc jest podstawialne" - kompilator nie sprawdza kontraktów domenowych (a przy typowaniu strukturalnym przepuści każdy obiekt o pasującym kształcie).
- Test kontraktowy uruchamiany tylko dla jednej implementacji.
- `instanceof ReadOnlyHall` w kasie jako "naprawa".

### Pytanie do sali

Które wasze klasy nadpisują metodę bazową tylko po to, żeby rzucić wyjątek? Jaki jest kontrakt typu bazowego i gdzie jest zapisany?

## Scena s10. ISP z perspektywy klienta

**Temat ze slajdów:** 3.2. ISP: interfejs według roli klienta
**Katalog:** `typescript/src/workshop/m3/s10_isp` · **Test:** `scripts/warsztat.sh --lang ts test m3/s10` (`S10EquivalenceTest.test.ts`, `S10ClientFakeTest.test.ts`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** Gruby `CinemaAdminService` ma osiem metod, a każdy klient używa dwóch lub trzech - fake kasy musi implementować wszystkie. Wydzielamy interfejsy ról według klientów i usuwamy gruby interfejs.

**Zasada:** ISP mówi, że klient nie powinien zależeć od metod, których nie używa, więc interfejsy projektuje się według ról klientów. To nie znaczy "jedna metoda na interfejs" - rola może mieć kilka metod, jeśli jest spójna.

**Efekt:** Kasa zależy tylko od `TicketSales`, a jej fake ma dwie metody zamiast ośmiu. Sprzężenie z zapleczem nie znika - staje się zależnością od węższego, stabilniejszego kontraktu.

**Różnica względem Javy:** "zmiana sygnatury wymusza rekompilację kasy" to w TS "zmiana sygnatury dotyka kasy" - ponowne sprawdzenie typów i przebieg jej testów. Harmonogram (`TreeMap<LocalTime, String>`) to `Map<string, string>` z kluczem "HH:mm" i sortowaniem kluczy. Fake w `S10ClientFakeTest` to literał obiektu typu `CinemaAdminService` - kompilator wymaga wszystkich ośmiu metod, tak jak klasa anonimowa w Javie.

### Co widzimy

Gruby `CinemaAdminService` ma osiem metod. Kasa używa dwóch (`sellTicket`, `refundTicket`), raport dwóch, tablica seansów trzech, zmianę ceny woła tylko konfiguracja. Fake do testu kasy musi implementować wszystkie osiem.

```typescript
export interface CinemaAdminService {
  sellTicket(title: string, seat: number): string;
  refundTicket(ticketId: string): string;
  dailyRevenue(): Decimal;
  ticketsSold(title: string): number;
  scheduleScreening(title: string, start: LocalTime): void;
  cancelScreening(title: string): void;
  screenings(): string[];
  updateTicketPrice(price: Decimal): void;
}
```

### Krok 1: Extract Interface - po jednej roli na klienta

**Zmiany:**

1. Z `CinemaAdminService` wydzielamy trzy interfejsy, po jednym na klienta: `TicketSales` dla kasy, `SalesFigures` dla raportu i `ScreeningSchedule` dla tablicy seansów (ręcznie: wycinamy sygnatury i wklejamy do nowych plików).
2. Gruby interfejs rozszerza wszystkie trzy role i sam deklaruje już tylko `updateTicketPrice`. Dzięki temu `InMemoryBackOffice` nie wymaga zmian w tym kroku.
3. `CashDesk`, `RevenueReport` i `ScheduleBoard` przyjmują w konstruktorze swoją rolę zamiast grubego interfejsu. Ich metody się nie zmieniają.

**Przed (`CinemaAdminService.ts`, cały interfejs):**

```typescript
export interface CinemaAdminService {
  sellTicket(title: string, seat: number): string;

  refundTicket(ticketId: string): string;

  dailyRevenue(): Decimal;

  ticketsSold(title: string): number;

  scheduleScreening(title: string, start: LocalTime): void;

  cancelScreening(title: string): void;

  screenings(): string[];

  updateTicketPrice(price: Decimal): void;
}
```

**Po (`CinemaAdminService.ts`, cały interfejs):**

```typescript
export interface CinemaAdminService extends TicketSales, SalesFigures, ScreeningSchedule {
  updateTicketPrice(price: Decimal): void;
}
```

**Po (`TicketSales.ts`, nowy interfejs):**

```typescript
export interface TicketSales {
  sellTicket(title: string, seat: number): string;

  refundTicket(ticketId: string): string;
}
```

**Po (`SalesFigures.ts`, nowy interfejs):**

```typescript
export interface SalesFigures {
  dailyRevenue(): Decimal;

  ticketsSold(title: string): number;
}
```

**Po (`ScreeningSchedule.ts`, nowy interfejs):**

```typescript
export interface ScreeningSchedule {
  scheduleScreening(title: string, start: LocalTime): void;

  cancelScreening(title: string): void;

  screenings(): string[];
}
```

**Przed (`CashDesk.ts`, konstruktor):**

```typescript
constructor(private readonly backOffice: CinemaAdminService) {}
```

**Po (`CashDesk.ts`, konstruktor):**

```typescript
constructor(private readonly backOffice: TicketSales) {}
```

**Przed (`RevenueReport.ts`, konstruktor):**

```typescript
constructor(private readonly backOffice: CinemaAdminService) {}
```

**Po (`RevenueReport.ts`, konstruktor):**

```typescript
constructor(private readonly backOffice: SalesFigures) {}
```

**Przed (`ScheduleBoard.ts`, konstruktor):**

```typescript
constructor(private readonly backOffice: CinemaAdminService) {}
```

**Po (`ScheduleBoard.ts`, konstruktor):**

```typescript
constructor(private readonly backOffice: ScreeningSchedule) {}
```

(metody klientów i `InMemoryBackOffice` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s10` - 8 testów zielonych; `S10ClientFakeTest` porównuje fake grubego interfejsu (8 metod) z fake roli (2 metody).
**Co powiedzieć:** role nazwaliśmy z perspektywy klienta, nie implementacji. Zmiana harmonogramu nie dotyka już kasy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s10 0 1`

### Krok 2: Usunięcie grubego interfejsu

**Zmiany:**

1. `InMemoryBackOffice` implementuje wprost trzy role: `TicketSales`, `SalesFigures` i `ScreeningSchedule`, zamiast grubego interfejsu.
2. Metoda `updateTicketPrice` zostaje zwykłą metodą klasy i jej kod się nie zmienia.
3. Usuwamy `CinemaAdminService`, bo nikt już od niego nie zależy (Find All References, ⇧⌥F12, pokazuje zero użyć).

**Przed (`CinemaAdminService.ts`, cały interfejs, po kroku usunięty):**

```typescript
export interface CinemaAdminService extends TicketSales, SalesFigures, ScreeningSchedule {
  updateTicketPrice(price: Decimal): void;
}
```

**Przed (`InMemoryBackOffice.ts`, nagłówek klasy i `updateTicketPrice`):**

```typescript
export class InMemoryBackOffice implements CinemaAdminService {

  updateTicketPrice(price: Decimal): void {
    this.ticketPrice = price;
  }

}
```

**Po (`InMemoryBackOffice.ts`, nagłówek klasy i `updateTicketPrice`):**

```typescript
export class InMemoryBackOffice implements TicketSales, SalesFigures, ScreeningSchedule {

  updateTicketPrice(price: Decimal): void {
    this.ticketPrice = price;
  }

}
```

(pola i pozostałe metody `InMemoryBackOffice` oraz klasy klientów bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** zmiana ceny nie dostała interfejsu - jej jedynym klientem jest konfiguracja, więc interfejs niczego by nie chronił.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s10 1 2`

### Rozwiązanie i uzasadnienie

Powstały trzy spójne role, a implementacja jest nadal jedna. Interfejs nie usunął sprzężenia kasy z zapleczem - zastąpił je sprzężeniem z węższym, stabilniejszym kontraktem. W TS widać to jeszcze wyraźniej: przy typowaniu strukturalnym kasa przyjmie dowolny obiekt z dwiema metodami roli, niezależnie od tego, czy ktoś napisał `implements`.

### Pułapki

- ISP jako "jedna metoda na interfejs" - `TicketSales` ma dwie metody, bo to jedna spójna rola.
- Interfejs dla każdej klasy "bo mock" - łatwość mockowania nie dowodzi dobrego projektu.

### Pytanie do sali

Który wasz przypadek użycia dostaje gruby typ (generyczne repozytorium, cały klient ORM, cały serwis), a używa jednej metody?

## Scena s11. DIP - kierunek zależności kontra przepływ sterowania

**Temat ze slajdów:** 3.2. DIP: reguły biznesowe nie importują techniki
**Katalog:** `typescript/src/workshop/m3/s11_dip` · **Test:** `scripts/warsztat.sh --lang ts test m3/s11` (`S11EquivalenceTest.test.ts`, `S11DependencyDirectionTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Przypadek użycia `ConfirmReservation` sam tworzy klienta SMTP i zna protokół, więc import i wywołania biegną `app -> infra`. Wstrzykujemy zależność, nazywamy potrzebę polityki i wprowadzamy port `CustomerNotifier` z adapterem w `infra`.

**Zasada:** DIP mówi, że zależności źródłowe mają wskazywać od szczegółów ku polityce i abstrakcjom, a port nazywa potrzebę klienta, nie kształt technologii. DIP to nie dependency injection: wstrzyknięcie konkretnej klasy przez konstruktor wciąż wiąże politykę ze szczegółem.

**Efekt:** Sterowanie nadal płynie do `infra`, ale import odwrócił się na `infra -> app`, a politykę da się przetestować literałem obiektu. Wystarczyła ręczna funkcja `confirmReservation()` w `Main.ts` jako composition root, bez kontenera DI.

**Różnica względem Javy:** `S11DependencyDirectionTest` zamiast refleksji po typach pól czyta importy pliku `app/ConfirmReservation.ts` i sprawdza, czy któryś zaczyna się od `../infra/` (liczy się też `import type`). `isAssignableFrom` zastępuje przypisanie adaptera do typu portu (sprawdza kompilator) oraz sprawdzenie, że plik adaptera importuje `../app/CustomerNotifier.js` - to kierunek zależności źródłowej `infra -> app`. Fake portu to literał obiektu zamiast lambdy.

### Co widzimy

Przypadek użycia `app/ConfirmReservation` sam tworzy klienta `infra/SmtpMailSender`, składa nagłówki MIME i interpretuje kody SMTP. Import i przepływ sterowania biegną w tę samą stronę: `app -> infra`. `Main.ts` to composition root wariantu - test woła tylko funkcję `confirmReservation()`.

```typescript
private readonly mail = new SmtpMailSender('smtp.kino.pl', 25);
...
const mime = `To: ${reservation.email}\r\nSubject: Rezerwacja\r\n\r\n${message}`;
const reply = this.mail.send(reservation.email, mime);
if (!reply.startsWith('250')) {
  throw new IllegalStateError(`SMTP odrzucil: ${reply}`);
}
```

### Krok 1: Introduce Parameter - dependency injection

**Zmiany:**

1. W `ConfirmReservation` zamień pole `private readonly mail = new SmtpMailSender('smtp.kino.pl', 25)` na właściwość parametru konstruktora: `constructor(private readonly mail: SmtpMailSender) {}` (Introduce Parameter, ręcznie).
2. Tworzenie `new SmtpMailSender('smtp.kino.pl', 25)` przenieś do `Main.ts` - funkcja `confirmReservation()` składa teraz `new ConfirmReservation(new SmtpMailSender('smtp.kino.pl', 25))`; wywołanie do poprawy wskaże kompilator.
3. Import `SmtpMailSender` w `ConfirmReservation` staje się `import type`. Metoda `confirm` zostaje bez zmian.

**Przed (`app/ConfirmReservation.ts`, zmienione fragmenty):**

```typescript
import { SmtpMailSender } from '../infra/SmtpMailSender.js';
...
export class ConfirmReservation {
  private readonly mail = new SmtpMailSender('smtp.kino.pl', 25);
```

**Przed (`Main.ts`):**

```typescript
import { ConfirmReservation } from './app/ConfirmReservation.js';

export function confirmReservation(): ConfirmReservation {
  return new ConfirmReservation();
}
```

**Po (`app/ConfirmReservation.ts`, zmienione fragmenty):**

```typescript
import type { SmtpMailSender } from '../infra/SmtpMailSender.js';
...
export class ConfirmReservation {
  constructor(private readonly mail: SmtpMailSender) {}
```

**Po (`Main.ts`):**

```typescript
import { ConfirmReservation } from './app/ConfirmReservation.js';
import { SmtpMailSender } from './infra/SmtpMailSender.js';

/** Composition root wariantu: jedyne miejsce, które składa graf obiektów. */
export function confirmReservation(): ConfirmReservation {
  return new ConfirmReservation(new SmtpMailSender('smtp.kino.pl', 25));
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s11` - 18 testów zielonych.
**Co powiedzieć:** to jest DI, ale jeszcze nie DIP - `import type { SmtpMailSender } from '../infra/SmtpMailSender.js'` nadal stoi w polityce. Test `step1AndStep2PolicyDependsOnInfrastructure` to potwierdza. `import type` znika po kompilacji, ale zależność źródłowa zostaje: zmiana API `SmtpMailSender` psuje politykę.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s11 0 1`

### Krok 2: Extract Method - nazwij potrzebę polityki

**Zmiany:**

1. Wydziel składanie MIME, wywołanie `send` i sprawdzenie kodu odpowiedzi do prywatnej metody `notifyCustomer` (Extract Method).
2. Parametry metody nazwij `email` i `message` (Rename); `confirm` kończy się wywołaniem `this.notifyCustomer(reservation.email, message)` i zwróceniem potwierdzenia. Importy i konstruktor bez zmian; zmienia się tylko `ConfirmReservation`.

**Przed (`app/ConfirmReservation.ts`, koniec metody `confirm`):**

```typescript
const mime = `To: ${reservation.email}\r\nSubject: Rezerwacja\r\n\r\n${message}`;
const reply = this.mail.send(reservation.email, mime);
if (!reply.startsWith('250')) {
  throw new IllegalStateError(`SMTP odrzucil: ${reply}`);
}
return `potwierdzono: ${reservation.email}`;
```

**Po (`app/ConfirmReservation.ts`, metody `confirm` i `notifyCustomer`):**

```typescript
confirm(reservation: Reservation): string {
  if (reservation.seats < 1) {
    throw new IllegalArgumentError('rezerwacja bez miejsc');
  }
  const message = `Rezerwacja: ${reservation.title}, ${reservation.start.toString()}`
    + `, miejsc: ${reservation.seats}. Zaplac w ciagu 15 minut.`;
  this.notifyCustomer(reservation.email, message);
  return `potwierdzono: ${reservation.email}`;
}

private notifyCustomer(email: string, message: string): void {
  const mime = `To: ${email}\r\nSubject: Rezerwacja\r\n\r\n${message}`;
  const reply = this.mail.send(email, mime);
  if (!reply.startsWith('250')) {
    throw new IllegalStateError(`SMTP odrzucil: ${reply}`);
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** tak wygląda port, zanim stanie się interfejsem: potrzeba nazwana w języku problemu ("powiadom klienta"), a cała technologia w jednym miejscu. Nie wydzielamy interfejsu z `SmtpMailSender` - dostalibyśmy port `send(to, mime)`, czyli kształt technologii, nie potrzeby.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s11 1 2`

### Krok 3: Port po stronie polityki, adapter w infra

**Zmiany:**

1. Nowy plik `app/CustomerNotifier.ts`: interfejs `CustomerNotifier` z metodą `notifyCustomer(email: string, message: string): void` (Extract Interface z potrzeby polityki, ręcznie).
2. Nowy plik `infra/SmtpCustomerNotifier.ts`: klasa `SmtpCustomerNotifier implements CustomerNotifier` z klientem `SmtpMailSender` w konstruktorze; przenieś do niej metodę `notifyCustomer` z `ConfirmReservation` (Move Method, ręcznie) razem z tłumaczeniem kodu SMTP na `IllegalStateError`.
3. W `ConfirmReservation` parametr konstruktora zmienia typ na `notifier: CustomerNotifier`, a `confirm` woła `this.notifier.notifyCustomer(...)`; import z `infra` znika z polityki, a z importu błędów znika `IllegalStateError` (rzuca go już tylko adapter).
4. W `Main.ts` złóż graf: `new ConfirmReservation(new SmtpCustomerNotifier(new SmtpMailSender('smtp.kino.pl', 25)))`; dochodzi import `SmtpCustomerNotifier` z `./infra/SmtpCustomerNotifier.js`.

**Przed:**

```typescript
export class ConfirmReservation {
  constructor(private readonly mail: SmtpMailSender) {}
  ...
  private notifyCustomer(email: string, message: string): void {
    const mime = `To: ${email}\r\nSubject: Rezerwacja\r\n\r\n${message}`;
    const reply = this.mail.send(email, mime);
    if (!reply.startsWith('250')) {
      throw new IllegalStateError(`SMTP odrzucil: ${reply}`);
    }
  }
}
```

**Po (`app/CustomerNotifier.ts`, nowy plik):**

```typescript
/**
 * Port wyjściowy należy do polityki i nazywa JEJ potrzebę ("powiadom klienta"),
 * a nie możliwości technologii (brak MIME, hosta, kodów SMTP).
 */
export interface CustomerNotifier {
  notifyCustomer(email: string, message: string): void;
}
```

**Po (`infra/SmtpCustomerNotifier.ts`, nowy plik):**

```typescript
import { IllegalStateError } from '../../../../../shared/errors.js';
import type { CustomerNotifier } from '../app/CustomerNotifier.js';
import type { SmtpMailSender } from './SmtpMailSender.js';

/** Adapter: implementuje port polityki (import infra -> app) i tłumaczy go na protokół. */
export class SmtpCustomerNotifier implements CustomerNotifier {
  constructor(private readonly mail: SmtpMailSender) {}

  notifyCustomer(email: string, message: string): void {
    const mime = `To: ${email}\r\nSubject: Rezerwacja\r\n\r\n${message}`;
    const reply = this.mail.send(email, mime);
    if (!reply.startsWith('250')) {
      throw new IllegalStateError(`SMTP odrzucil: ${reply}`);
    }
  }
}
```

**Po (`app/ConfirmReservation.ts`):**

```typescript
import { IllegalArgumentError } from '../../../../../shared/errors.js';
import type { Reservation } from '../../Reservation.js';
import type { CustomerNotifier } from './CustomerNotifier.js';

export class ConfirmReservation {
  constructor(private readonly notifier: CustomerNotifier) {}

  confirm(reservation: Reservation): string {
    if (reservation.seats < 1) {
      throw new IllegalArgumentError('rezerwacja bez miejsc');
    }
    const message = `Rezerwacja: ${reservation.title}, ${reservation.start.toString()}`
      + `, miejsc: ${reservation.seats}. Zaplac w ciagu 15 minut.`;
    this.notifier.notifyCustomer(reservation.email, message);
    return `potwierdzono: ${reservation.email}`;
  }
}
```

**Po (`Main.ts`):**

```typescript
import { ConfirmReservation } from './app/ConfirmReservation.js';
import { SmtpCustomerNotifier } from './infra/SmtpCustomerNotifier.js';
import { SmtpMailSender } from './infra/SmtpMailSender.js';

/** Composition root wariantu: jedyne miejsce, które zna adapter i składa graf obiektów. */
export function confirmReservation(): ConfirmReservation {
  return new ConfirmReservation(new SmtpCustomerNotifier(new SmtpMailSender('smtp.kino.pl', 25)));
}
```

**Uruchom:** test zielony; `stepsSendTheSameMimeMessage` potwierdza identyczny MIME, `step3PolicyIsTestableWithAHandWrittenFake` testuje politykę literałem obiektu `{ notifyCustomer: (email, message) => ... }`.
**Co powiedzieć:** sterowanie nadal płynie `app -> infra` (confirm woła notifier), ale zależność źródłowa odwróciła się: `infra -> app`. To jest DIP.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s11 2 3`

### Rozwiązanie i uzasadnienie

Port należy do strony formułującej potrzebę. Adapter tłumaczy kody SMTP na błąd kontraktu (`IllegalStateError`), więc polityka nie zna protokołu. Kontener DI nie był potrzebny - wystarczyła ręczna funkcja w `Main.ts`.

### Pułapki

- "Mamy kontener DI (InversifyJS, NestJS), więc mamy DIP" - krok 1 pokazuje, że nie.
- Port odbijający API technologii (`send(host, port, mime)`) - wymiana kanału na SMS i tak zmieni politykę.
- Błąd lub typ technologii (np. błąd sterownika bazy) w sygnaturze portu.

### Pytanie do sali

Narysujcie strzałki importów i strzałki wywołań dla jednego waszego przypadku użycia. W którym miejscu biegną w tę samą stronę przez granicę?

## Scena s12. Clean Architecture - use case, dane na granicy, composition root

**Temat ze slajdów:** 3.4. Przykład: kontroler, który robił wszystko; 9.4. Dwa typowe błędy w podziale na warstwy
**Katalog:** `typescript/src/workshop/m3/s12_cleanarchitecture` · **Test:** `scripts/warsztat.sh --lang ts test m3/s12` (`S12EquivalenceTest.test.ts`, `S12UseCaseTest.test.ts`)
**Czas:** ~18 min

### W skrócie

**Co robimy:** `ReservationController` parsuje żądanie, liczy cenę, zapisuje wiersz i publikuje komunikat w jednej metodzie. W czterech krokach wydzielamy przypadek użycia, porty z adapterami, katalogi `app` i `adapter` oraz composition root.

**Zasada:** Clean Architecture to zasada, że polityka (przypadki użycia) nie zależy od mechanizmów: porty należą do strony formułującej potrzebę, granicę przekraczają proste obiekty danych, a composition root składa graf bez reguł biznesowych. Liczy się kierunek importów, a nie nazwy czterech folderów.

**Efekt:** Przypadek użycia testujemy bez HTTP i bazy, a kolejność zapis-powiadomienie jest jawną decyzją protokołu. Koszt to osiem typów więcej, uzasadniony dwoma realnymi efektami zewnętrznymi.

**Różnica względem Javy:** kwoty są typu `Money` (a nie `Decimal`), bo trafiają do wiersza bazy i komunikatu przez `toString()` - `Money` drukuje zawsze dwa miejsca po przecinku, jak `BigDecimal` w Javie. Wiersz `Object[]` to `readonly unknown[]`, rekordy to klasy z polami `readonly`, a `CinemaApplication` to moduł z funkcją `reservationController(db, outbox)`. Łapanie `IllegalArgumentException`/`IllegalStateException` to `instanceof IllegalArgumentError`/`IllegalStateError` z ponownym rzuceniem pozostałych błędów. Porty w `S12UseCaseTest` implementują literały obiektów zamiast lambd.

### Co widzimy

`ReservationController` obsługuje żądanie "HTTP" (`ReadonlyMap<string, string>`) i robi wszystko: parsuje parametry, liczy cenę (format + VIP), zapisuje wiersz `unknown[]` w `RowStore`, publikuje komunikat w `Outbox`, buduje odpowiedź. `RowStore` i `Outbox` to stabilny "świat zewnętrzny" sceny. Test wchodzi przez `reservationController(db, outbox)` z `CinemaApplication.ts` i porównuje odpowiedź, zapisane wiersze i komunikaty.

```typescript
let id: string;
try {
  id = this.db.insert([email, format, rows.length, total]);
} catch (error) {
  if (error instanceof IllegalStateError) {
    return `503 ${error.message}`;
  }
  throw error;
}
this.outbox.publish('reservation-created', `${id};${email};${total.toString()}`);
return `201 ${id} ${total.toString()}`;
```

### Krok 1: Extract Class - przypadek użycia jako jawna orkiestracja

**Zmiany:**

1. Nowy plik `BookSeatsCommand.ts`: klasa danych z polami `readonly email`, `readonly format` i `readonly rows` (konstruktor zamraża kopię listy); nowy plik `Booking.ts`: klasa danych z polami `readonly id` i `readonly total: Money` - odpowiedniki rekordów.
2. Nowy plik `BookSeats.ts`: klasa `BookSeats` z `db` i `outbox` w konstruktorze oraz metodą `execute(command): Booking` - przenieś do niej z kontrolera wycenę, zapis i publikację (Extract Class, ręcznie); wycenę wydziel w niej jako prywatną metodę `price(command)`, a walidacja "brak miejsc" rzuca `IllegalArgumentError`.
3. `ReservationController` tylko tłumaczy: parsuje parametry, tworzy `BookSeatsCommand`, woła `execute` i mapuje wyjątki (`IllegalArgumentError` na `400`, `IllegalStateError` na `503`); pole `bookSeats` tworzy na razie w konstruktorze.

**Przed (`ReservationController.ts`):**

```typescript
import { IllegalStateError } from '../../../../shared/errors.js';
import { Money } from '../../../shared/Money.js';
import type { Outbox } from '../Outbox.js';
import type { RowStore } from '../RowStore.js';

export class ReservationController {
  constructor(private readonly db: RowStore, private readonly outbox: Outbox) {}

  handle(params: ReadonlyMap<string, string>): string {
    const email = params.get('email');
    if (email === undefined || email.trim() === '') {
      return '400 brak email';
    }
    const format = params.get('format') ?? '2D';
    const rows = (params.get('rows') ?? '').split(',')
      .filter((s) => s.trim() !== '').map((s) => Number.parseInt(s, 10));
    if (rows.length === 0) {
      return '400 brak miejsc';
    }
    let base: Money;
    switch (format) {
      case 'IMAX': base = Money.of('40.00'); break;
      case '3D': base = Money.of('32.00'); break;
      default: base = Money.of('25.00');
    }
    let total = Money.of('0.00');
    for (const row of rows) {
      total = total.plus(base);
      if (row >= 10) {
        total = total.plus(Money.of('10.00'));
      }
    }
    let id: string;
    try {
      id = this.db.insert([email, format, rows.length, total]);
    } catch (error) {
      if (error instanceof IllegalStateError) {
        return `503 ${error.message}`;
      }
      throw error;
    }
    this.outbox.publish('reservation-created', `${id};${email};${total.toString()}`);
    return `201 ${id} ${total.toString()}`;
  }
}
```

**Po (`BookSeatsCommand.ts`, nowy plik):**

```typescript
/** Dane wejściowe przypadku użycia - prosty rekord, bez Map z HTTP. */
export class BookSeatsCommand {
  readonly rows: readonly number[];

  constructor(readonly email: string, readonly format: string, rows: readonly number[]) {
    this.rows = Object.freeze([...rows]);
  }
}
```

**Po (`Booking.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';

/** Wynik przypadku użycia. */
export class Booking {
  constructor(readonly id: string, readonly total: Money) {}
}
```

**Po (`BookSeats.ts`, nowy plik):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import { Money } from '../../../shared/Money.js';
import type { Outbox } from '../Outbox.js';
import type { RowStore } from '../RowStore.js';
import type { BookSeatsCommand } from './BookSeatsCommand.js';
import { Booking } from './Booking.js';

/** Przypadek użycia jako jawna orkiestracja jednego celu: wyceń, zapisz, powiadom. */
export class BookSeats {
  constructor(private readonly db: RowStore, private readonly outbox: Outbox) {}

  execute(command: BookSeatsCommand): Booking {
    if (command.rows.length === 0) {
      throw new IllegalArgumentError('brak miejsc');
    }
    const total = this.price(command);
    const id = this.db.insert([command.email, command.format, command.rows.length, total]);
    this.outbox.publish('reservation-created', `${id};${command.email};${total.toString()}`);
    return new Booking(id, total);
  }

  private price(command: BookSeatsCommand): Money {
    let base: Money;
    switch (command.format) {
      case 'IMAX': base = Money.of('40.00'); break;
      case '3D': base = Money.of('32.00'); break;
      default: base = Money.of('25.00');
    }
    let total = Money.of('0.00');
    for (const row of command.rows) {
      total = total.plus(base);
      if (row >= 10) {
        total = total.plus(Money.of('10.00'));
      }
    }
    return total;
  }
}
```

**Po (`ReservationController.ts`):**

```typescript
import { IllegalArgumentError, IllegalStateError } from '../../../../shared/errors.js';
import type { Outbox } from '../Outbox.js';
import type { RowStore } from '../RowStore.js';
import { BookSeats } from './BookSeats.js';
import { BookSeatsCommand } from './BookSeatsCommand.js';

/** Kontroler tylko tłumaczy - parametry na BookSeatsCommand, wynik i wyjątki na kody odpowiedzi. */
export class ReservationController {
  private readonly bookSeats: BookSeats;

  constructor(db: RowStore, outbox: Outbox) {
    this.bookSeats = new BookSeats(db, outbox);
  }

  handle(params: ReadonlyMap<string, string>): string {
    const email = params.get('email');
    if (email === undefined || email.trim() === '') {
      return '400 brak email';
    }
    const rows = (params.get('rows') ?? '').split(',')
      .filter((s) => s.trim() !== '').map((s) => Number.parseInt(s, 10));
    try {
      const booking = this.bookSeats.execute(
        new BookSeatsCommand(email, params.get('format') ?? '2D', rows));
      return `201 ${booking.id} ${booking.total.toString()}`;
    } catch (error) {
      if (error instanceof IllegalArgumentError) {
        return `400 ${error.message}`;
      }
      if (error instanceof IllegalStateError) {
        return `503 ${error.message}`;
      }
      throw error;
    }
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s12` - 22 testy zielone.
**Co powiedzieć:** przypadek użycia czyta się jak scenariusz: wyceń, zapisz, powiadom. Granicę przekraczają proste obiekty danych, nie `Map` z HTTP. Wciąż zna jednak kolumny tabeli i temat komunikatu.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s12 0 1`

### Krok 2: Porty zdefiniowane przez potrzebę, adaptery

**Zmiany:**

1. Nowy plik `NewReservation.ts`: klasa danych (`email`, `format`, `seats`, `total`) przekraczająca granicę do portu zapisu.
2. Nowe pliki portów: `ReservationStore.ts` z metodą `save(reservation: NewReservation): string` i `BookingNotifier.ts` z metodą `reservationCreated(id, reservation)`.
3. Nowy plik `RowStoreReservationStore.ts`: adapter mapujący `NewReservation` na kolumny `db.insert([...])`; nowy plik `OutboxBookingNotifier.ts`: adapter znający temat `reservation-created` i format komunikatu.
4. `BookSeats` przyjmuje w konstruktorze porty `store` i `notifier` zamiast `db` i `outbox`; `execute` tworzy `NewReservation`, woła `store.save`, a potem `notifier.reservationCreated`.
5. Kontroler składa na razie graf w konstruktorze: `new BookSeats(new RowStoreReservationStore(db), new OutboxBookingNotifier(outbox))` - dochodzą importy obu adapterów.

**Przed (`BookSeats.ts`, metoda `execute`):**

```typescript
execute(command: BookSeatsCommand): Booking {
  if (command.rows.length === 0) {
    throw new IllegalArgumentError('brak miejsc');
  }
  const total = this.price(command);
  const id = this.db.insert([command.email, command.format, command.rows.length, total]);
  this.outbox.publish('reservation-created', `${id};${command.email};${total.toString()}`);
  return new Booking(id, total);
}
```

**Po (`NewReservation.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';

/** Dane przekraczające granicę do portu zapisu - rekord, nie unknown[]. */
export class NewReservation {
  constructor(
    readonly email: string,
    readonly format: string,
    readonly seats: number,
    readonly total: Money,
  ) {}
}
```

**Po (`ReservationStore.ts`, nowy plik):**

```typescript
import type { NewReservation } from './NewReservation.js';

/**
 * Port wyjściowy zdefiniowany przez potrzebę przypadku użycia.
 * Zwraca identyfikator; gdy nie da się zapisać - `IllegalStateError`.
 */
export interface ReservationStore {
  save(reservation: NewReservation): string;
}
```

**Po (`BookingNotifier.ts`, nowy plik):**

```typescript
import type { NewReservation } from './NewReservation.js';

/** Port wyjściowy - "daj znać, że rezerwacja powstała". */
export interface BookingNotifier {
  reservationCreated(id: string, reservation: NewReservation): void;
}
```

**Po (`RowStoreReservationStore.ts`, nowy plik):**

```typescript
import type { RowStore } from '../RowStore.js';
import type { NewReservation } from './NewReservation.js';
import type { ReservationStore } from './ReservationStore.js';

/** Adapter wyjściowy - mapuje rekord na kolumny tabeli. */
export class RowStoreReservationStore implements ReservationStore {
  constructor(private readonly db: RowStore) {}

  save(reservation: NewReservation): string {
    return this.db.insert([
      reservation.email, reservation.format, reservation.seats, reservation.total]);
  }
}
```

**Po (`OutboxBookingNotifier.ts`, nowy plik):**

```typescript
import type { Outbox } from '../Outbox.js';
import type { BookingNotifier } from './BookingNotifier.js';
import type { NewReservation } from './NewReservation.js';

/** Adapter wyjściowy - zna temat i format komunikatu. */
export class OutboxBookingNotifier implements BookingNotifier {
  constructor(private readonly outbox: Outbox) {}

  reservationCreated(id: string, reservation: NewReservation): void {
    this.outbox.publish('reservation-created', `${id};${reservation.email};${reservation.total.toString()}`);
  }
}
```

**Po (`BookSeats.ts`, importy, konstruktor i `execute`; metoda `price` bez zmian):**

```typescript
import { IllegalArgumentError } from '../../../../shared/errors.js';
import { Money } from '../../../shared/Money.js';
import type { BookingNotifier } from './BookingNotifier.js';
import type { BookSeatsCommand } from './BookSeatsCommand.js';
import { Booking } from './Booking.js';
import { NewReservation } from './NewReservation.js';
import type { ReservationStore } from './ReservationStore.js';

export class BookSeats {
  constructor(private readonly store: ReservationStore, private readonly notifier: BookingNotifier) {}

  execute(command: BookSeatsCommand): Booking {
    if (command.rows.length === 0) {
      throw new IllegalArgumentError('brak miejsc');
    }
    const reservation = new NewReservation(
      command.email, command.format, command.rows.length, this.price(command));
    const id = this.store.save(reservation);
    this.notifier.reservationCreated(id, reservation);
    return new Booking(id, reservation.total);
  }
```

**Po (`ReservationController.ts`, zmienione fragmenty; `handle` bez zmian):**

```typescript
import { OutboxBookingNotifier } from './OutboxBookingNotifier.js';
import { RowStoreReservationStore } from './RowStoreReservationStore.js';
...
  constructor(db: RowStore, outbox: Outbox) {
    this.bookSeats = new BookSeats(
      new RowStoreReservationStore(db), new OutboxBookingNotifier(outbox));
  }
```

**Uruchom:** test zielony, także przypadek "baza niedostępna - brak powiadomienia".
**Co powiedzieć:** kolejność zapis -> powiadomienie to decyzja protokołu: błąd zapisu oznacza brak powiadomienia. Kolejność nie daje atomowości - w systemie rozproszonym potrzebny byłby outbox transakcyjny.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s12 1 2`

### Krok 3: Move - granica widoczna w katalogach

**Zmiany:**

1. Utwórz katalog `app` i przenieś do niego pliki `BookSeats.ts`, `BookSeatsCommand.ts`, `Booking.ts`, `NewReservation.ts`, `ReservationStore.ts` i `BookingNotifier.ts` (Move).
2. Utwórz katalog `adapter` i przenieś do niego `ReservationController.ts`, `RowStoreReservationStore.ts` i `OutboxBookingNotifier.ts`.
3. Popraw ścieżki importów w przenoszonych plikach (adaptery importują porty z `../app/...`, świat zewnętrzny z `../../...`) oraz w `CinemaApplication.ts` (kontroler z `./adapter/ReservationController.js`). Pliki w `app` importujące `Money` i `errors` dostają jeden poziom `../` więcej (np. `../../../../shared/Money.js`); treść klas i funkcji nigdzie się nie zmienia.

**Przed (`ReservationController.ts`, importy lokalne):**

```typescript
import { BookSeats } from './BookSeats.js';
import { BookSeatsCommand } from './BookSeatsCommand.js';
import { OutboxBookingNotifier } from './OutboxBookingNotifier.js';
import { RowStoreReservationStore } from './RowStoreReservationStore.js';
```

**Po (układ katalogów):**

```text
step3/app/       BookSeats, BookSeatsCommand, Booking, NewReservation, ReservationStore, BookingNotifier
step3/adapter/   ReservationController, RowStoreReservationStore, OutboxBookingNotifier
```

**Po (`adapter/ReservationController.ts`, importy):**

```typescript
import { IllegalArgumentError, IllegalStateError } from '../../../../../shared/errors.js';
import type { Outbox } from '../../Outbox.js';
import type { RowStore } from '../../RowStore.js';
import { BookSeats } from '../app/BookSeats.js';
import { BookSeatsCommand } from '../app/BookSeatsCommand.js';
import { OutboxBookingNotifier } from './OutboxBookingNotifier.js';
import { RowStoreReservationStore } from './RowStoreReservationStore.js';
```

**Po (`adapter/RowStoreReservationStore.ts`, importy):**

```typescript
import type { RowStore } from '../../RowStore.js';
import type { NewReservation } from '../app/NewReservation.js';
import type { ReservationStore } from '../app/ReservationStore.js';
```

**Po (`adapter/OutboxBookingNotifier.ts`, importy):**

```typescript
import type { Outbox } from '../../Outbox.js';
import type { BookingNotifier } from '../app/BookingNotifier.js';
import type { NewReservation } from '../app/NewReservation.js';
```

**Po (`app/BookSeats.ts`, importy):**

```typescript
import { IllegalArgumentError } from '../../../../../shared/errors.js';
import { Money } from '../../../../shared/Money.js';
import type { BookingNotifier } from './BookingNotifier.js';
import type { BookSeatsCommand } from './BookSeatsCommand.js';
import { Booking } from './Booking.js';
import { NewReservation } from './NewReservation.js';
import type { ReservationStore } from './ReservationStore.js';
```

**Po (`CinemaApplication.ts`, zmieniony import):**

```typescript
import { ReservationController } from './adapter/ReservationController.js';
```

**Uruchom:** test zielony.
**Co powiedzieć:** `app` nie importuje niczego z `adapter`; adaptery importują `app`. Nazwy katalogów są drugorzędne - liczy się kierunek importów.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s12 2 3`

### Krok 4: Composition root

**Zmiany:**

1. W `ReservationController` zamień tworzenie `new BookSeats(...)` w konstruktorze na właściwość parametru `constructor(private readonly bookSeats: BookSeats) {}` (Introduce Parameter, ręcznie); parametry `db` i `outbox` znikają z konstruktora kontrolera.
2. Składanie grafu przenieś do funkcji `reservationController(db, outbox)` w `CinemaApplication.ts`: tworzy oba adaptery, `BookSeats` i przekazuje go kontrolerowi; wywołanie do poprawy wskaże kompilator. Importy wędrują razem z kodem: kontroler przestaje importować `Outbox`, `RowStore` i oba adaptery (`BookSeats` staje się `import type`), a `CinemaApplication.ts` importuje oba adaptery i `BookSeats`.

**Przed:**

```typescript
export class ReservationController {
  private readonly bookSeats: BookSeats;

  constructor(db: RowStore, outbox: Outbox) {
    this.bookSeats = new BookSeats(
      new RowStoreReservationStore(db), new OutboxBookingNotifier(outbox));
  }
```

**Po (`adapter/ReservationController.ts`, importy i konstruktor; metoda `handle` bez zmian):**

```typescript
import { IllegalArgumentError, IllegalStateError } from '../../../../../shared/errors.js';
import type { BookSeats } from '../app/BookSeats.js';
import { BookSeatsCommand } from '../app/BookSeatsCommand.js';

export class ReservationController {
  constructor(private readonly bookSeats: BookSeats) {}
```

**Po (`CinemaApplication.ts`):**

```typescript
import type { Outbox } from '../Outbox.js';
import type { RowStore } from '../RowStore.js';
import { OutboxBookingNotifier } from './adapter/OutboxBookingNotifier.js';
import { ReservationController } from './adapter/ReservationController.js';
import { RowStoreReservationStore } from './adapter/RowStoreReservationStore.js';
import { BookSeats } from './app/BookSeats.js';

/** Composition root: jedyne miejsce, które zna wszystkie konkrety i składa graf. */
export function reservationController(db: RowStore, outbox: Outbox): ReservationController {
  const bookSeats = new BookSeats(
    new RowStoreReservationStore(db), new OutboxBookingNotifier(outbox));
  return new ReservationController(bookSeats);
}
```

**Uruchom:** test zielony; pokaż `S12UseCaseTest`: przypadek użycia z literałami obiektów zamiast adapterów, w tym `doesNotNotifyWhenSavingFails`.
**Co powiedzieć:** composition root zna wszystkie konkrety i nie zawiera reguł biznesowych. Podmiana bazy to zmiana tylko tutaj. Kontener DI nie jest potrzebny.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s12 3 4`

### Rozwiązanie i uzasadnienie

Przypadek użycia testowany bez HTTP i bazy, adaptery wymienialne w jednym miejscu, dane na granicy jako proste klasy danych. Koszt: osiem typów więcej. Uzasadnia go to, że dwa efekty zewnętrzne i protokół ich kolejności już istnieją (pięć pytań ze slajdu o YAGNI, 3.1).

### Pułapki

- Kopiowanie szablonu czterech folderów bez sprawdzenia kierunku importów.
- Osobny model na każdej granicy "bo tak trzeba" - `NewReservation` ma sens, bo oddziela semantykę od `unknown[]`.
- Reguły biznesowe w composition root albo w kontrolerze (np. walidacja miejsc w kontrolerze).

### Pytanie do sali

Czy wasz przypadek użycia da się uruchomić w teście bez frameworka webowego (Express, NestJS) i bazy? Co trzeba by przenieść, żeby się dało?

## Scena s13. Automatyczna ochrona granicy i diagnostyka spójności

**Temat ze slajdów:** 3.3. Ukryj decyzję, która może się zmienić; 3.4. Popularne podejścia mają ten sam rdzeń
**Katalog:** `typescript/src/workshop/m3/s13_boundarycheck` · **Test:** `scripts/warsztat.sh --lang ts test m3/s13` (`S13ArchitectureTest.test.ts`, `S13EquivalenceTest.test.ts`, `S13ToolsTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Klasa domeny `ScreeningService` miesza politykę cenową z mapowaniem na wiersz bazy i importuje adapter oraz typ sterownika bazy (`sql/Timestamp`). Wydzielamy maper, przenosimy go do adaptera, a narzędzia `BoundaryRule` i `CohesionProbe` mierzą efekt po każdym kroku.

**Zasada:** Spójny moduł zmienia się z jednego powodu, a reguła zależności mówi, że domena nie importuje technologii - to dwa niezależne wymiary. Regułę architektury warto sprawdzać automatycznie przy każdym buildzie, a metryki takie jak LCOM4 traktować jako sygnał do rozmowy, nie wyrocznię.

**Efekt:** Domena jest wolna od `sql` i typów adaptera, a każda klasa ma LCOM4 równe 1. Skan importów jest słabą bramką - dynamiczne `import()` przejdzie, więc silniejsze są dependency-cruiser, eslint z regułami granic, osobne pakiety workspace lub project references.

**Różnica względem Javy (adaptacja):** zakazana technologia `java.sql.Timestamp` to w porcie stabilny plik sceny `sql/Timestamp.ts` ("typ sterownika bazy", ten sam format `2026-10-02 20:00:00.0`). `BoundaryRule` skanuje pliki `.ts` i zgłasza ścieżki importów (`import`/`export ... from`, także `import type`) zawierające zakazany fragment; reguła sceny to `new BoundaryRule('/sql/', '/adapter/')`, a naruszenia mają format `ScreeningRowMapper.ts: ../../sql/Timestamp.js`. `CohesionProbe` rozpoznaje pola klasy i właściwości parametrów konstruktora (`private readonly x`). Odpowiednikiem Javowego "importu statycznego, który łatwo przeoczyć" jest `import type` - stąd test narzędzia `boundaryRuleReportsForbiddenImportsIncludingTypeOnly`. Zamiast ArchUnit, JPMS i modułów Maven omawiamy dependency-cruiser, eslint (`no-restricted-imports`, eslint-plugin-boundaries), pakiety workspace i project references.

### Co widzimy

Dwa narzędzia bez bibliotek w katalogu sceny: `BoundaryRule` (skanuje pliki `.ts` w katalogu i zgłasza zakazane importy) oraz `CohesionProbe` (LCOM4: liczba grup metod połączonych wspólnym polem lub wywołaniem). Klasa domeny `ScreeningService` miesza politykę cenową z mapowaniem na wiersz bazy - importuje adapter i `sql`.

```typescript
import { Timestamp } from '../../sql/Timestamp.js';
import { ScreeningRow } from '../adapter/ScreeningRow.js';
import { Screening } from './Screening.js';

export class ScreeningService {
  constructor(
    private readonly basePrice: Decimal,
    private readonly morningDiscount: Decimal,
    private readonly table: string,
  ) {}
```

Uruchom test z logami (`scripts/warsztat.sh --lang ts test m3/s13` - skrypt uruchamia vitest z `--reporter=verbose`, więc widać `console.log` także z zielonych testów) i pokaż wyjście: `s13 start - naruszenia granicy: [ScreeningService.ts: ../../sql/Timestamp.js, ScreeningService.ts: ../adapter/ScreeningRow.js]` i `s13 start - LCOM4 ScreeningService: Result[lcom4=2, groups=[fromRow, toRow, isMorning, price]]`. Test startu działa jak "zamrożone naruszenia" (baseline znanych naruszeń w dependency-cruiser, FreezingArchRule w ArchUnit): znane są tolerowane, każde nowe jest czerwone.

### Krok 1: Extract Class - spójność

**Zmiany:**

1. Nowy plik `domain/ScreeningRowMapper.ts`: klasa `ScreeningRowMapper` z parametrem konstruktora `table` oraz metodami `toRow` i `fromRow` przeniesionymi z `ScreeningService` (Extract Class, ręcznie); importy `Timestamp`, `ScreeningRow` i `IllegalArgumentError` idą razem z kodem.
2. W `ScreeningService` zostają pola `basePrice` i `morningDiscount` oraz metody `price` i `isMorning`; parametr `table`, metody `toRow`/`fromRow` i importy technologii znikają.
3. Popraw composition root `CinemaApp.ts`: tworzy `new ScreeningService(new Decimal('25.00'), new Decimal('5.00'))` i `new ScreeningRowMapper('screenings')`, a wiersz i odczyt idą przez maper; dochodzi import mapera z `./domain/ScreeningRowMapper.js`.

**Przed (`domain/ScreeningService.ts`; metody `price` i `isMorning` bez zmian):**

```typescript
export class ScreeningService {
  constructor(
    private readonly basePrice: Decimal,
    private readonly morningDiscount: Decimal,
    private readonly table: string,
  ) {}
  ...
  toRow(screening: Screening): ScreeningRow {
    return new ScreeningRow(this.table, screening.title, Timestamp.valueOf(screening.start));
  }

  fromRow(row: ScreeningRow): Screening {
    if (row.table !== this.table) {
      throw new IllegalArgumentError(`obca tabela: ${row.table}`);
    }
    return new Screening(row.title, row.start.toLocalDateTime());
  }
}
```

**Przed (`CinemaApp.ts`, funkcja `describe`):**

```typescript
export function describe(title: string, start: LocalDateTime): string {
  const service = new ScreeningService(
    new Decimal('25.00'), new Decimal('5.00'), 'screenings');
  const screening = new Screening(title, start);
  const row: ScreeningRow = service.toRow(screening);
  return `${service.price(screening).toFixed(2)} | ${row.toString()} | ${service.fromRow(row).equals(screening)}`;
}
```

**Po (`domain/ScreeningRowMapper.ts`, nowy plik - wciąż w domain):**

```typescript
import { IllegalArgumentError } from '../../../../../shared/errors.js';
import { Timestamp } from '../../sql/Timestamp.js';
import { ScreeningRow } from '../adapter/ScreeningRow.js';
import { Screening } from './Screening.js';

/** Mapowanie na wiersz jako osobna, spójna klasa (LCOM4 = 1); granica wciąż naruszona. */
export class ScreeningRowMapper {
  constructor(private readonly table: string) {}

  toRow(screening: Screening): ScreeningRow {
    return new ScreeningRow(this.table, screening.title, Timestamp.valueOf(screening.start));
  }

  fromRow(row: ScreeningRow): Screening {
    if (row.table !== this.table) {
      throw new IllegalArgumentError(`obca tabela: ${row.table}`);
    }
    return new Screening(row.title, row.start.toLocalDateTime());
  }
}
```

**Po (`domain/ScreeningService.ts`):**

```typescript
import type { Decimal } from 'decimal.js';

import type { Screening } from './Screening.js';

/** Po Extract Class zostaje sama polityka cenowa (LCOM4 = 1) i żadnego importu technologii. */
export class ScreeningService {
  constructor(private readonly basePrice: Decimal, private readonly morningDiscount: Decimal) {}

  price(screening: Screening): Decimal {
    return this.isMorning(screening) ? this.basePrice.minus(this.morningDiscount) : this.basePrice;
  }

  private isMorning(screening: Screening): boolean {
    return screening.start.hour < 12;
  }
}
```

**Po (`CinemaApp.ts`, funkcja `describe`):**

```typescript
import { ScreeningRowMapper } from './domain/ScreeningRowMapper.js';
...
export function describe(title: string, start: LocalDateTime): string {
  const service = new ScreeningService(new Decimal('25.00'), new Decimal('5.00'));
  const mapper = new ScreeningRowMapper('screenings');
  const screening = new Screening(title, start);
  const row: ScreeningRow = mapper.toRow(screening);
  return `${service.price(screening).toFixed(2)} | ${row.toString()} | ${mapper.fromRow(row).equals(screening)}`;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s13` - 13 testów zielonych; LCOM4 obu klas = 1, ale `step1StillViolatesTheBoundaryButOnlyInTheMapper` pokazuje, że naruszenie granicy tylko się przeniosło.
**Co powiedzieć:** spójność i kierunek zależności to dwa różne wymiary. Wydzielenie klasy nie naprawia granicy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s13 0 1`

### Krok 2: Move do adaptera

**Zmiany:**

1. Przenieś plik `ScreeningRowMapper.ts` z katalogu `domain` do `adapter` (Move Class) - plik `domain/ScreeningRowMapper.ts` znika.
2. Popraw ścieżki importów w maperze (`Screening` z `../domain/Screening.js`, `ScreeningRow` z `./ScreeningRow.js`; `errors` i `Timestamp` bez zmian, bo `adapter` leży na tej samej głębokości co `domain`) i w `CinemaApp.ts` (maper z `./adapter/ScreeningRowMapper.js`). Treść klasy `ScreeningRowMapper` nie zmienia się.

**Przed (`domain/ScreeningRowMapper.ts`, importy):**

```typescript
import { IllegalArgumentError } from '../../../../../shared/errors.js';
import { Timestamp } from '../../sql/Timestamp.js';
import { ScreeningRow } from '../adapter/ScreeningRow.js';
import { Screening } from './Screening.js';
```

**Po (`adapter/ScreeningRowMapper.ts`, importy):**

```typescript
import { IllegalArgumentError } from '../../../../../shared/errors.js';
import { Timestamp } from '../../sql/Timestamp.js';
import { Screening } from '../domain/Screening.js';
import { ScreeningRow } from './ScreeningRow.js';
```

**Po (`CinemaApp.ts`, zmieniony import):**

```typescript
import { ScreeningRowMapper } from './adapter/ScreeningRowMapper.js';
```

**Uruchom:** test zielony; `step2DomainIsFreeOfTechnology` - lista naruszeń pusta.
**Co powiedzieć:** zależność biegnie teraz `adapter -> domain`. Reguła jest sprawdzana automatycznie przy każdym buildzie, a nie tylko na code review.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s13 1 2`

### Rozwiązanie i uzasadnienie

Domena bez `sql` i bez typów adaptera, każda klasa opisuje jedno pojęcie. `S13ToolsTest` sprawdza same narzędzia na stałych próbkach kodu.

### Pułapki

- `BoundaryRule` widzi tylko instrukcje `import`/`export ... from` - dynamiczne `import()` czy `require` przejdą. Silniejsze bramki: dependency-cruiser, eslint (`no-restricted-imports`, eslint-plugin-boundaries), osobne pakiety workspace z jawnymi zależnościami w `package.json`, project references w `tsconfig`, reguły w CI. Porównajcie ich siłę.
- LCOM4 to heurystyka na źródle (pola klasy i właściwości parametrów konstruktora, składowe wcięte o 2 spacje) - sygnał do rozmowy, nie wyrocznia. Mała klasa nie musi być spójna, duża może być nierozdzielnym pojęciem.
- Wydzielenie klasy dodaje współpracownika i kontrakt - porównuj koszt zmiany przed i po.

### Pytanie do sali

Która reguła architektury w waszym projekcie istnieje tylko w głowach lub na wiki? Jak najtaniej zamienić ją w test?

## Scena s14. Wzorzec jako decyzja odwracalna

**Temat ze slajdów:** 3.5. Wzorzec jako kierunek refaktoryzacji; 6. Kiedy wzorzec się nie opłaca
**Katalog:** `typescript/src/workshop/m3/s14_reversiblepattern` · **Test:** `scripts/warsztat.sh --lang ts test m3/s14` (`S14EquivalenceTest.test.ts`, `S14FestivalVariantTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Rozliczenie z dystrybutorem ma dwa modele w jednym `switch`, w tym festiwalowy z obcego systemu w groszach. Wprowadzamy Strategy z Adapterem, a gdy umowy festiwalowe wygasają, usuwamy wariant i cały wzorzec.

**Zasada:** Wzorzec to odpowiedź na konkretne siły (tu: dwa istniejące warianty i obcy interfejs), a nie kod do skopiowania. Strategy opłaca się dla rodziny wymiennych algorytmów, Adapter dla realnego tłumaczenia obcego modelu, a usunięcie wzorca jest równie poprawną refaktoryzacją jak jego wprowadzenie.

**Efekt:** Zachowanie świadomie się zmienia: umowy FESTIVAL są teraz odrzucane, a model procentowy liczy tak samo na każdym etapie. Zostaje prosta metoda bez interfejsu i mapy, którą w razie potrzeby rozbudujemy tymi samymi krokami w przód.

**Różnica względem Javy:** grosze to `number` (w Javie `long`), a konwersja `BigDecimal.valueOf(cents, 2)` to `new Decimal(cents).dividedBy(100)`.

### Co widzimy

Rozliczenie z dystrybutorem ma dwa istniejące modele: procentowy (tydzień 1: 50%, 2: 40%, dalej 35%, minimalna gwarancja 500.00) i festiwalowy (stawka z obcego systemu `FestivalTariffClient`, w groszach jako liczba całkowita). Oba siedzą w jednym `switch`, konwersja jednostek jest wpleciona w logikę rozliczeń.

```typescript
case 'FESTIVAL': {
  const cents = this.festival.weeklyFeeInCents(deal.title, week);
  return new Decimal(cents).dividedBy(100);
}
```

### Krok 1: Replace Conditional with Strategy (i Adapter dla obcego klienta)

**Zmiany:**

1. Utwórz nowy plik `SettlementModel.ts`: interfejs z metodą `payout(deal, week, ticketRevenue): Decimal`.
2. Gałąź `'PERCENT'` przenieś do nowej klasy `PercentageModel implements SettlementModel` (stała `MINIMUM_GUARANTEE` jako `private static readonly`).
3. Gałąź `'FESTIVAL'` przenieś do nowej klasy `FestivalFeeAdapter implements SettlementModel`: opakowuje `FestivalTariffClient` z konstruktora i konwertuje grosze (`new Decimal(cents).dividedBy(100)`).
4. W `DistributorSettlement` zastąp `switch` mapą `models` i wyszukaniem modelu; nieznany model rzuca ten sam wyjątek.

**Przed (`DistributorSettlement.ts`, cały plik):**

```typescript
import { Decimal } from 'decimal.js';

import { IllegalArgumentError } from '../../../../shared/errors.js';
import type { Deal } from '../Deal.js';
import { FestivalTariffClient } from '../FestivalTariffClient.js';

export class DistributorSettlement {
  private readonly festival = new FestivalTariffClient();

  payout(deal: Deal, week: number, ticketRevenue: Decimal): Decimal {
    switch (deal.model) {
      case 'PERCENT': {
        const percent = week === 1 ? 50 : week === 2 ? 40 : 35;
        const share = ticketRevenue.times(percent)
          .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
        return Decimal.max(share, new Decimal('500.00'));
      }
      case 'FESTIVAL': {
        const cents = this.festival.weeklyFeeInCents(deal.title, week);
        return new Decimal(cents).dividedBy(100);
      }
      default:
        throw new IllegalArgumentError(`nieznany model: ${deal.model}`);
    }
  }
}
```

**Po (`SettlementModel.ts`, nowy plik):**

```typescript
import type { Decimal } from 'decimal.js';

import type { Deal } from '../Deal.js';

/** Strategy - wspólny kontrakt modeli rozliczeń. */
export interface SettlementModel {
  payout(deal: Deal, week: number, ticketRevenue: Decimal): Decimal;
}
```

**Po (`PercentageModel.ts`, nowy plik):**

```typescript
import { Decimal } from 'decimal.js';

import type { Deal } from '../Deal.js';
import type { SettlementModel } from './SettlementModel.js';

export class PercentageModel implements SettlementModel {
  private static readonly MINIMUM_GUARANTEE = new Decimal('500.00');

  payout(_deal: Deal, week: number, ticketRevenue: Decimal): Decimal {
    const percent = week === 1 ? 50 : week === 2 ? 40 : 35;
    const share = ticketRevenue.times(percent)
      .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
    return Decimal.max(share, PercentageModel.MINIMUM_GUARANTEE);
  }
}
```

**Po (`FestivalFeeAdapter.ts`, nowy plik):**

```typescript
import { Decimal } from 'decimal.js';

import type { Deal } from '../Deal.js';
import type { FestivalTariffClient } from '../FestivalTariffClient.js';
import type { SettlementModel } from './SettlementModel.js';

export class FestivalFeeAdapter implements SettlementModel {
  constructor(private readonly client: FestivalTariffClient) {}

  payout(deal: Deal, week: number, _ticketRevenue: Decimal): Decimal {
    return new Decimal(this.client.weeklyFeeInCents(deal.title, week)).dividedBy(100);
  }
}
```

**Po (`DistributorSettlement.ts`, cały plik):**

```typescript
import type { Decimal } from 'decimal.js';

import { IllegalArgumentError } from '../../../../shared/errors.js';
import type { Deal } from '../Deal.js';
import { FestivalTariffClient } from '../FestivalTariffClient.js';
import { FestivalFeeAdapter } from './FestivalFeeAdapter.js';
import { PercentageModel } from './PercentageModel.js';
import type { SettlementModel } from './SettlementModel.js';

export class DistributorSettlement {
  private readonly models: ReadonlyMap<string, SettlementModel> = new Map<string, SettlementModel>([
    ['PERCENT', new PercentageModel()],
    ['FESTIVAL', new FestivalFeeAdapter(new FestivalTariffClient())],
  ]);

  payout(deal: Deal, week: number, ticketRevenue: Decimal): Decimal {
    const model = this.models.get(deal.model);
    if (model === undefined) {
      throw new IllegalArgumentError(`nieznany model: ${deal.model}`);
    }
    return model.payout(deal, week, ticketRevenue);
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s14` - 18 testów zielonych; `step1AdapterPaysTheFestivalFeeConvertedFromCents` sprawdza 300.00 i 150.00.
**Co powiedzieć:** uzasadnienie to dwa **istniejące** warianty z różnymi właścicielami i obcy interfejs. Adapter ma realną pracę (konwersja jednostek), nie jest pustym przekazaniem 1:1.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s14 0 1`

### Krok 2: Wariant znika - usunięcie adaptera

**Zmiany:**

1. Umowy festiwalowe wygasły: usuń wpis `'FESTIVAL'` z mapy `models`.
2. Usuń plik `FestivalFeeAdapter.ts` - wcześniej upewnij się, że nikt go już nie używa (wyszukaj odwołania w kodzie).
3. Usuń niepotrzebne już importy `FestivalTariffClient` i `FestivalFeeAdapter` z `DistributorSettlement`; reszta pliku bez zmian.

**Przed:**

```typescript
private readonly models: ReadonlyMap<string, SettlementModel> = new Map<string, SettlementModel>([
  ['PERCENT', new PercentageModel()],
  ['FESTIVAL', new FestivalFeeAdapter(new FestivalTariffClient())],
]);
```

**Po:**

```typescript
private readonly models: ReadonlyMap<string, SettlementModel> = new Map<string, SettlementModel>([
  ['PERCENT', new PercentageModel()],
]);
```

**Uruchom:** test zielony; `afterTheVariantIsGoneFestivalDealsAreRejected` - to świadoma zmiana zachowania, dlatego sprawdzana osobno, a nie testem równoważności.
**Co powiedzieć:** zostaje Strategy z jedną implementacją i mapą z jednym wpisem - klasyczny sygnał nadmiaru wzorca ze slajdu 3.5.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s14 1 2`

### Krok 3: Usunięcie wzorca

**Zmiany:**

1. Wklej ciało `PercentageModel.payout` w miejsce wywołania w `DistributorSettlement.payout` (Inline Method).
2. Wybór z mapy zastąp warunkiem `deal.model !== 'PERCENT'` rzucającym ten sam wyjątek; mapę `models` usuń.
3. Stałą `MINIMUM_GUARANTEE` przenieś do `DistributorSettlement` jako `private static readonly`.
4. Usuń pliki `PercentageModel.ts` i `SettlementModel.ts`.

**Przed:**

```typescript
payout(deal: Deal, week: number, ticketRevenue: Decimal): Decimal {
  const model = this.models.get(deal.model);
  if (model === undefined) {
    throw new IllegalArgumentError(`nieznany model: ${deal.model}`);
  }
  return model.payout(deal, week, ticketRevenue);
}
```

**Po (`DistributorSettlement.ts`, cały plik):**

```typescript
import { Decimal } from 'decimal.js';

import { IllegalArgumentError } from '../../../../shared/errors.js';
import type { Deal } from '../Deal.js';

export class DistributorSettlement {
  private static readonly MINIMUM_GUARANTEE = new Decimal('500.00');

  payout(deal: Deal, week: number, ticketRevenue: Decimal): Decimal {
    if (deal.model !== 'PERCENT') {
      throw new IllegalArgumentError(`nieznany model: ${deal.model}`);
    }
    const percent = week === 1 ? 50 : week === 2 ? 40 : 35;
    const share = ticketRevenue.times(percent)
      .dividedBy(100).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
    return Decimal.max(share, DistributorSettlement.MINIMUM_GUARANTEE);
  }
}
```

**Uruchom:** test zielony - model procentowy rozlicza się tak samo przed wzorcem, ze wzorcem i po jego usunięciu.
**Co powiedzieć:** usunięcie wzorca jest równie poprawną refaktoryzacją jak jego wprowadzenie. Gdy wróci drugi model, przywrócimy Strategy tymi samymi krokami w przód.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s14 2 3`

### Rozwiązanie i uzasadnienie

Wzorzec był odpowiedzią na konkretne siły (dwa warianty, obcy interfejs). Gdy siły zniknęły, zniknął też wzorzec. Test równoważności chroni oba kierunki.

### Pułapki

- Zostawienie interfejsu "bo może wróci" - to YAGNI w drugą stronę (scena s06).
- Adapter, który tylko przekazuje wywołania 1:1 bez tłumaczenia modelu, błędów czy jednostek.
- Dopasowanie obcego klienta na siłę do kontraktu, którego obietnic nie spełnia (np. determinizm albo synchroniczność przy wywołaniu sieciowym - w TS klient sieciowy zwróciłby `Promise`).

### Pytanie do sali

Który wzorzec w waszym kodzie przeżył powód, dla którego go wprowadzono? Co by kosztowało jego usunięcie?

## Scena s15. Inwarianty w modelu domeny

**Temat ze slajdów:** 3.3. Ukryj decyzję, która może się zmienić; 9.4. Dwa typowe błędy w podziale na warstwy
**Katalog:** `typescript/src/workshop/m3/s15_invariants` · **Test:** `scripts/warsztat.sh --lang ts test m3/s15` (`S15InvariantsTest.test.ts`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `Reservation` to anemiczna klasa z publicznymi, zmiennymi polami, walidację robi tylko `BookingService`, więc import pliku partnera tworzy niepoprawne rezerwacje. Zamieniamy klasę na niezmienny obiekt z polami `readonly` i przenosimy strażników do jego konstruktora.

**Zasada:** Inwariant to warunek, który obiekt spełnia przez całe życie, a jego naturalnym właścicielem jest sam model domeny. Pilnują go konstruktor i niezmienność, a nie każdy serwis z osobna; reguły wymagające danych spoza obiektu należą do przypadku użycia.

**Efekt:** Złej rezerwacji nie da się utworzyć żadną ścieżką - import stał się chroniony, choć go nie zmienialiśmy. Zachowanie importu świadomie się zmienia: błędny wiersz kończy się teraz wyjątkiem.

**Różnica względem Javy:** JavaBean z getterami i setterami to w porcie klasa z publicznymi, zmiennymi polami (`email!: string`, `seats = 0`, `total!: Decimal`) - idiomatyczny w TS model anemiczny. Krok 1 ("Remove Setting Method + record") to pola `readonly` jako właściwości parametrów konstruktora, a kompaktowy konstruktor rekordu to zwykłe ciało konstruktora. Sprawdzenie `email == null` odpada, bo typ `string` w trybie `strict` wyklucza `null`; `signum() < 0` to `lessThan(0)`.

### Co widzimy

`Reservation` to anemiczna klasa z publicznymi polami. Walidację (e-mail z `@`, co najmniej jedno miejsce, kwota nieujemna) robi tylko `BookingService`. `ReservationImport` (plik partnera `email;miejsca;kwota`) tworzy model z pominięciem walidacji - i przepuszcza `jan-kino.pl;0;-5.00`.

```typescript
const reservation = new Reservation();
reservation.email = email;
reservation.seats = Number.parseInt(seats, 10);
reservation.total = new Decimal(total);
```

### Krok 1: Remove Setting Method - niezmienny obiekt z konstruktorem

**Zmiany:**

1. W klasie `Reservation` trzy zmienne pola zastępujemy konstruktorem z parametrami `readonly` (ręcznie). Od tej chwili obiekt jest niezmienny.
2. W `BookingService.book` trzy przypisania pól zastępujemy jednym wywołaniem konstruktora. Walidacja na razie zostaje w serwisie.
3. To samo robimy w `ReservationImport.importLine`. Import nadal niczego nie sprawdza.

**Przed (`Reservation.ts`, cała klasa):**

```typescript
export class Reservation {
  email!: string;
  seats = 0;
  total!: Decimal;
}
```

**Po (`Reservation.ts`, cała klasa):**

```typescript
export class Reservation {
  constructor(readonly email: string, readonly seats: number, readonly total: Decimal) {}
}
```

**Przed (`BookingService.ts`, metoda `book`):**

```typescript
book(email: string, seats: number, total: Decimal): string {
  if (!email.includes('@')) {
    throw new IllegalArgumentError(`niepoprawny email: ${email}`);
  }
  if (seats < 1) {
    throw new IllegalArgumentError(`liczba miejsc musi byc dodatnia: ${seats}`);
  }
  if (total.lessThan(0)) {
    throw new IllegalArgumentError(`kwota nie moze byc ujemna: ${total.toFixed(2)}`);
  }
  const reservation = new Reservation();
  reservation.email = email;
  reservation.seats = seats;
  reservation.total = total;
  return `zarezerwowano: ${reservation.email}, miejsc ${reservation.seats}`
    + `, kwota ${reservation.total.toFixed(2)}`;
}
```

**Po (`BookingService.ts`, metoda `book`):**

```typescript
book(email: string, seats: number, total: Decimal): string {
  if (!email.includes('@')) {
    throw new IllegalArgumentError(`niepoprawny email: ${email}`);
  }
  if (seats < 1) {
    throw new IllegalArgumentError(`liczba miejsc musi byc dodatnia: ${seats}`);
  }
  if (total.lessThan(0)) {
    throw new IllegalArgumentError(`kwota nie moze byc ujemna: ${total.toFixed(2)}`);
  }
  const reservation = new Reservation(email, seats, total);
  return `zarezerwowano: ${reservation.email}, miejsc ${reservation.seats}`
    + `, kwota ${reservation.total.toFixed(2)}`;
}
```

**Przed (`ReservationImport.ts`, metoda `importLine`):**

```typescript
importLine(line: string): string {
  const [email = '', seats = '', total = ''] = line.split(';');
  const reservation = new Reservation();
  reservation.email = email;
  reservation.seats = Number.parseInt(seats, 10);
  reservation.total = new Decimal(total);
  return `zaimportowano: ${reservation.email}, miejsc ${reservation.seats}`
    + `, kwota ${reservation.total.toFixed(2)}`;
}
```

**Po (`ReservationImport.ts`, metoda `importLine`):**

```typescript
importLine(line: string): string {
  const [email = '', seats = '', total = ''] = line.split(';');
  const reservation =
    new Reservation(email, Number.parseInt(seats, 10), new Decimal(total));
  return `zaimportowano: ${reservation.email}, miejsc ${reservation.seats}`
    + `, kwota ${reservation.total.toFixed(2)}`;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s15` - 17 testów zielonych; `importWithoutInvariantsCreatesInvalidReservation` pokazuje, że import wciąż tworzy złą rezerwację.
**Co powiedzieć:** obiekt jest niezmienny i powstaje w całości w jednym wywołaniu - to warunek, żeby w ogóle dało się pilnować inwariantów.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s15 0 1`

### Krok 2: Move - strażnicy do konstruktora

**Zmiany:**

1. Konstruktor klasy `Reservation` dostaje ciało.
2. Trzy warunki walidacji wycinamy z `BookingService.book` i wklejamy do tego konstruktora. Treść warunków i komunikaty się nie zmieniają.
3. W `book` zostaje utworzenie rezerwacji i złożenie odpowiedzi.
4. `ReservationImport` się nie zmienia, ale od teraz i on nie utworzy niepoprawnej rezerwacji, bo korzysta z tego samego konstruktora.

**Przed (`Reservation.ts`, cała klasa):**

```typescript
export class Reservation {
  constructor(readonly email: string, readonly seats: number, readonly total: Decimal) {}
}
```

**Po (`Reservation.ts`, cała klasa):**

```typescript
export class Reservation {
  constructor(readonly email: string, readonly seats: number, readonly total: Decimal) {
    if (!email.includes('@')) {
      throw new IllegalArgumentError(`niepoprawny email: ${email}`);
    }
    if (seats < 1) {
      throw new IllegalArgumentError(`liczba miejsc musi byc dodatnia: ${seats}`);
    }
    if (total.lessThan(0)) {
      throw new IllegalArgumentError(`kwota nie moze byc ujemna: ${total.toFixed(2)}`);
    }
  }
}
```

**Przed (`BookingService.ts`, metoda `book`):**

```typescript
book(email: string, seats: number, total: Decimal): string {
  if (!email.includes('@')) {
    throw new IllegalArgumentError(`niepoprawny email: ${email}`);
  }
  if (seats < 1) {
    throw new IllegalArgumentError(`liczba miejsc musi byc dodatnia: ${seats}`);
  }
  if (total.lessThan(0)) {
    throw new IllegalArgumentError(`kwota nie moze byc ujemna: ${total.toFixed(2)}`);
  }
  const reservation = new Reservation(email, seats, total);
  return `zarezerwowano: ${reservation.email}, miejsc ${reservation.seats}`
    + `, kwota ${reservation.total.toFixed(2)}`;
}
```

**Po (`BookingService.ts`, metoda `book`):**

```typescript
book(email: string, seats: number, total: Decimal): string {
  const reservation = new Reservation(email, seats, total);
  return `zarezerwowano: ${reservation.email}, miejsc ${reservation.seats}`
    + `, kwota ${reservation.total.toFixed(2)}`;
}
```

(klasa `ReservationImport` bez zmian)

**Uruchom:** test zielony; ścieżka przez serwis daje te same komunikaty, a `step2ImportCannotCreateInvalidReservation` pokazuje, że import jest chroniony, choć go nie zmienialiśmy.
**Co powiedzieć:** inwariant ma jednego właściciela - model. To też DRY: reguła poprawności rezerwacji istnieje w jednym miejscu.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s15 1 2`

### Rozwiązanie i uzasadnienie

Nie da się utworzyć rezerwacji w złym stanie, niezależnie od ścieżki (kasa, online, import). Serwis tylko koordynuje.

### Pułapki

- Walidacja w schemacie DTO frameworka (np. dekoratory class-validator, schemat zod na wejściu HTTP) zamiast w modelu - omija ją każda ścieżka bez frameworka.
- Inwarianty, które wymagają danych spoza obiektu (np. dostępność miejsca) - to reguła przypadku użycia, nie konstruktora.

### Pytanie do sali

Ile ścieżek tworzy wasz najważniejszy obiekt domeny? Czy wszystkie przechodzą przez tę samą walidację?

## Scena s16. Sprzężenie protokołu - ukryta kolejność wywołań

**Temat ze slajdów:** 3.3. Ukryj decyzję, która może się zmienić
**Katalog:** `typescript/src/workshop/m3/s16_temporalcoupling` · **Test:** `scripts/warsztat.sh --lang ts test m3/s16` (`S16EquivalenceTest.test.ts`)
**Czas:** ~6 min

### W skrócie

**Co robimy:** `TicketPrinter` wymaga wywołania trzech setterów przed `print`, czego nie widać w typach - pominięcie kończy się `TypeError`. Przenosimy dane do parametrów `print`, a potem do obiektu `TicketRequest` z walidacją.

**Zasada:** Sprzężenie czasowe (protokołu) to ukryte wymaganie kolejności wywołań, o którym klient musi wiedzieć poza typami. Naprawia się je, zamieniając stan i kolejność na jawne dane wejściowe, które kompilator i konstruktor mogą sprawdzić.

**Efekt:** Drukarka jest bezstanowa i bezpieczna do współdzielenia, a niekompletne dane są odrzucane w chwili tworzenia żądania. Klient zamiast trzech wywołań buduje jeden obiekt.

**Różnica względem Javy:** pola drukarki w `start` mają typ `T | undefined`, a `print` "odpakowuje" je operatorem `!` - zapomniane wywołanie daje `TypeError` (odpowiednik NPE). `Objects.requireNonNull` to funkcja `requireNonNull` z `shared/requireNonNull.ts` (rzuca `NullPointerError`); test przekazuje `null as unknown as string`, czyli `null` spoza systemu typów (np. z JSON-a). "Bezpieczna współbieżnie" w jednowątkowym JS znaczy: bezpieczna przy współdzieleniu jednej drukarki przez dwie kasy i przy przeplataniu wywołań asynchronicznych.

### Co widzimy

`TicketPrinter` wymaga wywołania `selectScreening`, `selectSeat` i `forBuyer` przed `print`. Nic w typach tego nie mówi: zapomniane wywołanie to `TypeError` w `print`, a drukarka współdzielona przez dwie kasy miesza dane klientów. `TicketDesk` (klient) zna ten protokół.

```typescript
this.printer.selectScreening(screening);
this.printer.selectSeat(seat);
this.printer.forBuyer(buyer);
return this.printer.print();
```

Na żywo: w `TicketDesk` zakomentuj `selectSeat` i uruchom test - `TypeError: Cannot read properties of undefined (reading 'toFixed')`. Cofnij.

### Krok 1: Change Signature - wszystko, czego potrzeba, w parametrach

**Zmiany:**

1. Metoda `print` dostaje parametry `screening`, `seat` i `buyer` (ręcznie, bo VS Code nie ma Change Signature) i korzysta z nich zamiast z pól. Operatory `!` znikają, bo typy parametrów nie dopuszczają braku wartości.
2. Z `TicketPrinter` usuwamy trzy pola oraz metody `selectScreening`, `selectSeat` i `forBuyer`. Drukarka nie przechowuje już żadnego stanu.
3. W `TicketDesk.issue` znikają trzy wywołania przygotowujące, a dane trafiają wprost do `print`.

**Przed (`TicketPrinter.ts`, cała klasa):**

```typescript
export class TicketPrinter {
  private screening: Screening | undefined;
  private seat: number | undefined;
  private buyer: string | undefined;

  selectScreening(screening: Screening): void {
    this.screening = screening;
  }

  selectSeat(seat: number): void {
    this.seat = seat;
  }

  forBuyer(email: string): void {
    this.buyer = email;
  }

  print(): string {
    return `BILET ${this.screening!.title} (${this.screening!.format}) ${this.screening!.start.toString()}`
      + `, miejsce ${this.seat!.toFixed(0)}, dla ${this.buyer!.toLowerCase()}`;
  }
}
```

**Po (`TicketPrinter.ts`, cała klasa):**

```typescript
export class TicketPrinter {
  print(screening: Screening, seat: number, buyer: string): string {
    return `BILET ${screening.title} (${screening.format}) ${screening.start.toString()}`
      + `, miejsce ${seat}, dla ${buyer.toLowerCase()}`;
  }
}
```

**Przed (`TicketDesk.ts`, metoda `issue`):**

```typescript
issue(screening: Screening, seat: number, buyer: string): string {
  this.printer.selectScreening(screening);
  this.printer.selectSeat(seat);
  this.printer.forBuyer(buyer);
  return this.printer.print();
}
```

**Po (`TicketDesk.ts`, metoda `issue`):**

```typescript
issue(screening: Screening, seat: number, buyer: string): string {
  return this.printer.print(screening, seat, buyer);
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m3/s16` - 7 testów zielonych.
**Co powiedzieć:** protokół "najpierw ustaw, potem drukuj" stał się kontraktem sprawdzanym przez kompilator. Drukarka jest bezstanowa, więc bezpieczna do współdzielenia.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s16 0 1`

### Krok 2: Introduce Parameter Object

**Zmiany:**

1. Trzy parametry metody `print` łączymy w nowy typ `TicketRequest` (ręcznie, bo VS Code nie ma Introduce Parameter Object).
2. Konstruktor `TicketRequest` odrzuca brakujący seans i brakującego kupującego (`requireNonNull`), więc niekompletne żądanie w ogóle nie powstanie.
3. `print` przyjmuje `TicketRequest` i z niego odczytuje dane. Treść wydruku się nie zmienia.
4. `TicketDesk.issue` buduje żądanie i przekazuje je drukarce.

**Po (`TicketRequest.ts`, nowa klasa):**

```typescript
export class TicketRequest {
  readonly screening: Screening;
  readonly buyer: string;

  constructor(screening: Screening, readonly seat: number, buyer: string) {
    this.screening = requireNonNull(screening, 'screening');
    this.buyer = requireNonNull(buyer, 'buyer');
  }
}
```

**Przed (`TicketPrinter.ts`, cała klasa):**

```typescript
export class TicketPrinter {
  print(screening: Screening, seat: number, buyer: string): string {
    return `BILET ${screening.title} (${screening.format}) ${screening.start.toString()}`
      + `, miejsce ${seat}, dla ${buyer.toLowerCase()}`;
  }
}
```

**Po (`TicketPrinter.ts`, cała klasa):**

```typescript
export class TicketPrinter {
  print(request: TicketRequest): string {
    const screening = request.screening;
    return `BILET ${screening.title} (${screening.format}) ${screening.start.toString()}`
      + `, miejsce ${request.seat}, dla ${request.buyer.toLowerCase()}`;
  }
}
```

**Przed (`TicketDesk.ts`, metoda `issue`):**

```typescript
issue(screening: Screening, seat: number, buyer: string): string {
  return this.printer.print(screening, seat, buyer);
}
```

**Po (`TicketDesk.ts`, metoda `issue`):**

```typescript
issue(screening: Screening, seat: number, buyer: string): string {
  return this.printer.print(new TicketRequest(screening, seat, buyer));
}
```

**Uruchom:** test zielony; `step2RejectsIncompleteRequestAtCreation` - niekompletne żądanie jest odrzucane przy tworzeniu, a nie w `print`.
**Co powiedzieć:** błąd wychodzi tam, gdzie powstał, a nie trzy wywołania dalej. W TS kompilator już pilnuje kompletu argumentów; `requireNonNull` chroni przed danymi spoza systemu typów.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m3/s16 1 2`

### Rozwiązanie i uzasadnienie

Sprzężenie czasowe zostało zamienione na zależność od danych. To samo dotyczy protokołów efektów (s12): kolejność, która ma znaczenie, powinna być jawna i przetestowana.

### Pułapki

- Metoda `init()` wymagana przed użyciem obiektu - ten sam zapach w innej formie (w TS często z polami oznaczonymi `!`).
- Builder bez walidacji w `build()` - przenosi problem, nie usuwa go.

### Pytanie do sali

Które API w waszym systemie wymaga "najpierw X, potem Y"? Jak klient ma się o tym dowiedzieć?

## Proponowana kolejność pokazu

**Ścieżka krótka (~85 min):** s01 (DRY) -> s02 (podobieństwo) -> s06 (YAGNI) -> s07 (SRP) -> s09 (LSP) -> s11 (DIP) -> s14 (wzorzec odwracalny). Z s12 pokaż tylko `scripts/warsztat.sh --lang ts diff m3/s12 3 4` i `S12UseCaseTest` (5 min), jeśli zostanie czas.

**Ścieżka pełna (~170 min, z przerwą):**

1. DRY, KISS, YAGNI: s01, s02, s03, s04, s05, s06 (~60 min) - na koniec pięć pytań ze slajdu o YAGNI (3.1) na przykładzie s06.
2. SOLID: s07, s08, s09, s10, s11 (~55 min).
3. Spójność, sprzężenie, granice: s15, s16, s13, s12 (~45 min).
4. Wzorce: s14 (~12 min) jako podsumowanie - wzorzec to kierunek serii refaktoryzacji, który można odwrócić.

Sceny s12 i s13 dobrze łączyć: po s12 zapytaj, jak upewnić się, że `app` nigdy nie zaimportuje `adapter`, i przejdź do s13.

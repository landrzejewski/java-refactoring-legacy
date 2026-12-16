# Moduł 7. Zaawansowane refaktoryzacje - warsztat CineLegacy (TypeScript): przewodnik prowadzącego

Piętnaście scen w domenie kina pokazuje na żywo wszystkie trzynaście refaktoryzacji z modułu 7 oraz dwa tematy przekrojowe: granicę między refaktoryzacją a zmianą kontraktu i wektor obserwowalnego zachowania. Każda scena ma kod wyjściowy (`start`), kompletne snapshoty po każdym kroku (`stepN`) i test (vitest), który po każdym ruchu w VS Code ma być zielony. Tam, gdzie krok świadomie zmienia zachowanie (s04, s06, s08, s14, s15), test ma osobne oczekiwania dla wariantów i pokazuje różnicę wprost.

Kod portu TypeScript leży w `typescript/src/workshop/m7/sNN_.../{start,step1,...}`, testy w `typescript/test/workshop/m7/sNN_.../`. Scena s13 pracuje na **kopii** starego `CinemaManager`, więc oryginał w `typescript/src/workshop/legacy` i jego golden master pozostają nietknięte.

Tam, gdzie TypeScript nie ma odpowiednika mechanizmu Javy (rekordy, `final`, przeciążenia konstruktorów, widoczność pakietowa, `BigDecimal` ze skalą, zgodność binarna), scena używa najbliższego idiomu TypeScriptu, a akapit **Różnica względem Javy** mówi, co i dlaczego wygląda inaczej. Wspólne dla całego modułu: rekordy Javy to klasy z polami `readonly` (akcesor `title()` staje się polem `title`), klasy pakietowe Javy są eksportowane (komentarz w klasie to odnotowuje), `BigDecimal` to `Decimal` z decimal.js, `Optional<String>` to `string | undefined`, a w oczekiwanych tekstach testów zamiast nazw wyjątków Javy stoją nazwy klas błędów portu: `IllegalArgumentError`, `NullPointerError`.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh --lang ts list m7              # sceny modułu i ich kroki
scripts/warsztat.sh --lang ts test m7/s02          # testy jednej sceny
scripts/warsztat.sh --lang ts test m7              # wszystkie sceny modułu (287 testów)
scripts/warsztat.sh --lang ts diff m7/s13 2 3      # co zmienia krok 3 względem kroku 2 (0 = start)
scripts/warsztat.sh --lang ts diff m7/s13 2 3 --word  # to samo, zmiany podświetlone w obrębie linii
scripts/warsztat.sh --lang ts jump m7/s13 2        # skopiuj step2 do start, gdy brakuje czasu
scripts/warsztat.sh --lang ts next m7/s13          # następny krok do start + podsumowanie zmian
scripts/warsztat.sh next                           # kolejny krok tej samej sceny (język i scena zapamiętane)
scripts/warsztat.sh prev                           # krok wstecz
scripts/warsztat.sh status                         # który krok jest teraz w start
scripts/warsztat.sh --lang ts reset m7/s13         # przywróć start po pokazie
```

- Zasada: **jeden krok - jeden test - jedno zdanie komentarza.** Ruch w VS Code, test sceny (skrypt albo rozszerzenie Vitest), zdanie z sekcji "Co powiedzieć".
- **Test to nie kompilacja.** Vitest uruchamia kod bez sprawdzania typów, więc tam, gdzie scena opiera się na kompilatorze (lista błędów po zmianie typu mapy w s13, klienci starej sygnatury w s06 i s10), uruchom też `npm run typecheck` w katalogu `typescript` albo patrz na podkreślenia w VS Code.
- **Krok po kroku bez numerów:** `scripts/warsztat.sh --lang ts next m7/sNN` wstawia do `start` gotowy następny krok i wypisuje, co się zmieniło. `prev` cofa o krok, `status` mówi, który krok jest teraz w `start`. Skrypt pamięta język i ostatnią scenę, więc potem wystarczy samo `next`. Ręczne zmiany w `start` zostają nadpisane - o to chodzi, gdy krok na żywo się rozjechał.
- Pracujesz zawsze w katalogu `start`. Snapshoty `stepN` służą do `diff` albo do przeskoku (`next`, `jump`), gdy coś się rozjedzie.
- Zanim zaczniesz, pokaż slajd 2.1 o zachowaniu widocznym z zewnątrz i wracaj do niego przy każdej scenie: *co tu obserwujemy - wynik, wyjątek, stan, efekty, kolejność?* Testy scen celowo obserwują więcej niż sam wynik (audyt w s07, licznik w s12, lista wejściowa w s05, skrzynka nadawcza w s03).
- W s01 start **nie ma prawdziwych testów** i to jest puenta: test dla `start` tylko dokumentuje, że klasy nie da się uruchomić, a testy zachowania pojawiają się dopiero wtedy, gdy kod ma seam.
- W s10 VS Code przekreśla wywołania starej metody w 4 miejscach (kroki 1 i 2, po dwóch klientów) - to odpowiednik ostrzeżeń `[deprecation]` z Javy. Sam `tsc` ich nie zgłasza; w CI robi to reguła lintera `@typescript-eslint/no-deprecated`. To celowe: lista przekreśleń jest listą klientów do migracji. Zniknie w kroku 3.
- Kroki, które zmieniają kontrakt (s04 krok 2, s06 krok 3, s08 kroki 1-2, s14 kroki 2-3, s15 krok 2), zapowiadaj na głos: "to jest osobny commit, nie refaktoryzacja".
- Refaktoryzacje w VS Code: zaznaczenie i ⌃⇧R (Refactor...) daje Extract to method in class / Extract to function / Extract to constant / Extract to readonly field i Inline variable, F2 to Rename Symbol, ⌘. (Quick Fix) m.in. Implement interface i Add missing member, a Move to a new file / Move to file przenosi deklaracje najwyższego poziomu. Extract Interface (z klasy), Change Signature, Invert 'if', Convert Local to Field, Introduce Parameter Object, Inline Method ani Safe Delete nie ma - te ruchy robimy ręcznie, a listę miejsc do poprawy daje `npm run typecheck` (albo Find All References ⇧⌥F12).

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Katalog | Czas |
| --- | --- | --- | --- | --- |
| s01 | 7.1. Rozerwanie zależności (Break Dependencies); 2.8. Rozrywanie zależności (Dependency Breaking): po zmianie | 4 | `m7/s01_breakdependencies` | ~20 min |
| s02 | 7.2. Obiekt metody (Extract Method Object) | 3 | `m7/s02_methodobject` | ~15 min |
| s03 | 7.3. Podział odpowiedzialności (Break Responsibilities); 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność | 3 | `m7/s03_breakresponsibilities` | ~12 min |
| s04 | 7.4. Usunięcie powtórzeń (Remove Duplication) | 3 | `m7/s04_removeduplication` | ~12 min |
| s05 | 7.5. Podział długiej metody (Break Method) | 3 | `m7/s05_breakmethod` | ~10 min |
| s06 | 7.6. Obiekt parametrów (Introduce Parameter Object) | 3 | `m7/s06_parameterobject` | ~12 min |
| s07 | 7.7. Spłaszczenie „strzałki” (Remove Arrowhead Antipattern) | 3 | `m7/s07_arrowhead` | ~10 min |
| s08 | 7.8. Kontrole kontraktu (Introduce Design by Contract Checks) | 2 | `m7/s08_designbycontract` | ~10 min |
| s09 | 7.9. Usunięcie podwójnego zaprzeczenia (Remove Double Negative) | 3 | `m7/s09_doublenegative` | ~8 min |
| s10 | 7.11. Koniec z flagami w parametrach (Remove Boolean Method Parameters) | 4 | `m7/s10_booleanparameter` | ~12 min |
| s11 | 7.12. Usunięcie pośrednika (Remove Middle Man) | 3 | `m7/s11_middleman` | ~8 min |
| s12 | 7.13. Natychmiastowy zwrot wyniku (Return ASAP) | 2 | `m7/s12_returnasap` | ~8 min |
| s13 | 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes) | 4 | `m7/s13_godclass` | ~30 min |
| s14 | 2.1. Refaktoryzacja a inne rodzaje zmian | 3 | `m7/s14_contractchange` | ~10 min |
| s15 | 2.1. Zachowanie widoczne z zewnątrz to więcej niż wynik metody | 3 | `m7/s15_behaviourvector` | ~12 min |

Katalogi są względne wobec `typescript/src/workshop/`.

## Scena s01. Break Dependencies - seam dla zadania przypomnień

**Temat ze slajdów:** 7.1. Rozerwanie zależności (Break Dependencies); 2.8. Rozrywanie zależności (Dependency Breaking): po zmianie
**Katalog:** `typescript/src/workshop/m7/s01_breakdependencies` · **Test:** `scripts/warsztat.sh --lang ts test m7/s01` (`S01SeamTest.test.ts`)
**Czas:** ~20 min

### W skrócie

**Co robimy:** `ShowtimeReminderJob` sam tworzy bazę, czyta zegar systemowy i woła statyczny mailer, więc nie da się go uruchomić w teście. Kolejnymi małymi ruchami wyciągamy trzy zależności do konstruktora, aż test może podstawić fałszywą bazę, stały zegar i lambdę zamiast maila.

**Zasada:** Break Dependencies tworzy seam - miejsce, w którym można podstawić inną implementację bez edycji algorytmu, żeby uruchomić kod bez kosztownego otoczenia i obserwować jego komunikację. Wybieramy najwęższy skuteczny seam: parametr, zależność konstruktora, `Clock` albo typ funkcyjny, a nie interfejs przed każdą klasą. To nie jest zmiana reguły biznesowej, tylko zmiana miejsca tworzenia zależności.

**Efekt:** Klasa ma pierwszy prawdziwy test z granicą 120/121 minut, a produkcyjny konstruktor (parametry domyślne) składa te same implementacje co wcześniej, łącznie z bazą otwieraną przy każdym `run()`. Kosztem są trzy nowe małe typy i konstruktor z trzema parametrami.

**Różnica względem Javy:** `Supplier<BookingStore>` to typ funkcyjny `() => BookingStore`, `Clock` pochodzi z `workshop/shared/time.ts` (w teście `fixedClock(NOW)`), a `@FunctionalInterface ReminderSender` to alias typu funkcyjnego. Drugi konstruktor Javy (`this(...)`) zastępują parametry domyślne jedynego konstruktora. Klasy TS nie są `final`, więc ceną seamu z kroku 3 jest metoda `protected` (punkt rozszerzenia przez dziedziczenie), która w kroku 4 znika. Test ma jeden `FakeStore` dla wszystkich kroków - interfejsy `BookingStore` z kroków mają ten sam kształt, a TypeScript typuje strukturalnie.

### Co widzimy

`ShowtimeReminderJob.run` wysyła przypomnienia na 2 godziny przed seansem. Wszystkie zależności są zaszyte w środku: produkcyjna baza tworzona przez `new`, bieżący czas i statyczny mailer. Konstruktor `LegacyDatabase` rzuca `IllegalStateError` poza serwerownią, a `ReminderMailer.send` - poza produkcją. **Tej klasy nie da się uruchomić w teście** - test sceny dla `start` (`startCannotEvenRunInATest`) tylko to dokumentuje.

```typescript
run(): number {
  const database = new LegacyDatabase();
  const now = LocalDateTime.now();
  ...
      ReminderMailer.send(booking.email,
        `Przypomnienie: ${booking.title}`, ...);
      database.markReminded(booking.id);
```

Sekwencja rozrywania zależności: nazwij zachowanie i punkt obserwacji, wprowadź najmniejszy szew bez zmiany logiki, zabezpiecz go testem z fake/spy, przenieś wybór do jawnego punktu aktywacji, usuń konstrukcję przejściową. Charakterystyki nie da się napisać przed pierwszym ruchem, więc pierwsze ruchy muszą być mechaniczne i małe (slajd 2.8). VS Code nie ma tu wszystkich automatów, więc część ruchów robimy ręcznie, a kompilator wskazuje miejsca do poprawy.

### Krok 1: Extract Interface + Parameterize Constructor

**Zmiany:**

1. Utwórz nowy plik `BookingStore.ts` z interfejsem `BookingStore` o dwóch metodach: `paidBookings(): readonly PaidBooking[]` i `markReminded(bookingId: string): void` (Extract Interface - ręcznie, bo VS Code nie wydziela interfejsu z klasy).
2. W deklaracji klasy `LegacyDatabase` dopisz `implements BookingStore`.
3. W `ShowtimeReminderJob` dodaj pole `private readonly stores: () => BookingStore;` i konstruktor z parametrem o wartości domyślnej `() => new LegacyDatabase()`, przypisywanym przez `requireNonNull(stores, 'stores')` (Parameterize Constructor). Dodaj importy: `requireNonNull` z `../../../../shared/requireNonNull.js` i `type { BookingStore }` z `./BookingStore.js`.
4. W `run()` zamień `new LegacyDatabase()` na `this.stores()`.

**Po (`BookingStore.ts`, nowy plik):**

```typescript
import type { PaidBooking } from '../PaidBooking.js';

/** Najwęższy kontrakt, którego potrzebuje ShowtimeReminderJob (wydzielony z LegacyDatabase). */
export interface BookingStore {
  paidBookings(): readonly PaidBooking[];

  markReminded(bookingId: string): void;
}
```

**Przed (`LegacyDatabase.ts`):**

```typescript
import { IllegalStateError } from '../../../../shared/errors.js';
import type { PaidBooking } from '../PaidBooking.js';

export class LegacyDatabase {
```

**Po (`LegacyDatabase.ts`):**

```typescript
import { IllegalStateError } from '../../../../shared/errors.js';
import type { PaidBooking } from '../PaidBooking.js';
import type { BookingStore } from './BookingStore.js';

export class LegacyDatabase implements BookingStore {
```

**Przed (`ShowtimeReminderJob.ts`):**

```typescript
import { Duration, LocalDateTime } from '../../../shared/time.js';
import { LegacyDatabase } from './LegacyDatabase.js';
import { ReminderMailer } from './ReminderMailer.js';

export class ShowtimeReminderJob {
  run(): number {
    const database = new LegacyDatabase();
    const now = LocalDateTime.now();
    ...
```

**Po (`ShowtimeReminderJob.ts`):**

```typescript
import { requireNonNull } from '../../../../shared/requireNonNull.js';
import { Duration, LocalDateTime } from '../../../shared/time.js';
import type { BookingStore } from './BookingStore.js';
import { LegacyDatabase } from './LegacyDatabase.js';
import { ReminderMailer } from './ReminderMailer.js';

export class ShowtimeReminderJob {
  private readonly stores: () => BookingStore;

  constructor(stores: () => BookingStore = () => new LegacyDatabase()) {
    this.stores = requireNonNull(stores, 'stores');
  }

  run(): number {
    const database = this.stores();
    const now = LocalDateTime.now();
    ...
```

Dalsza część `run()` (pętla po `database.paidBookings()`, wysyłka, `return sent;`) zostaje bez zmian.

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s01` - testy `step1...` zielone: z fałszywą bazą zadanie działa, gdy nic nie jest do wysłania.
**Co powiedzieć:** przekazujemy fabrykę, a nie gotową bazę, bo stary kod otwierał połączenie przy każdym `run()`. Gdybyśmy dali domyślnie `stores: BookingStore = new LegacyDatabase()`, wyjątek poleciałby już w konstruktorze - zmienilibyśmy czas życia zależności i moment błędu.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s01 0 1`

### Krok 2: Clock jako zależność

**Zmiany:**

1. W `ShowtimeReminderJob` dodaj pole `private readonly clock: Clock;` i drugi parametr konstruktora `clock: Clock = systemClock`, przypisywany przez `requireNonNull(clock, 'clock')` (Parameterize Constructor - ręcznie, bo VS Code nie dodaje parametru do istniejącego konstruktora). Dopisz do importu z `../../../shared/time.js` `type Clock` i `systemClock`.
2. W `run()` zamień `LocalDateTime.now()` na `LocalDateTime.now(this.clock)`.

**Przed:**

```typescript
import { Duration, LocalDateTime } from '../../../shared/time.js';
...
private readonly stores: () => BookingStore;

constructor(stores: () => BookingStore = () => new LegacyDatabase()) {
  this.stores = requireNonNull(stores, 'stores');
}

run(): number {
  const database = this.stores();
  const now = LocalDateTime.now();
```

**Po:**

```typescript
import { type Clock, Duration, LocalDateTime, systemClock } from '../../../shared/time.js';
...
private readonly stores: () => BookingStore;
private readonly clock: Clock;

constructor(stores: () => BookingStore = () => new LegacyDatabase(), clock: Clock = systemClock) {
  this.stores = requireNonNull(stores, 'stores');
  this.clock = requireNonNull(clock, 'clock');
}

run(): number {
  const database = this.stores();
  const now = LocalDateTime.now(this.clock);
```

**Uruchom:** test zielony. Test `step2ControlsTimeButStillHitsStaticMailer` pokazuje dwie rzeczy: przypadki bez wysyłki działają przy stałym zegarze, a przypadek "do wysłania" wciąż kończy się wyjątkiem SMTP.
**Co powiedzieć:** czas był ukrytym wejściem. Zegar czytamy w tym samym miejscu co wcześniej (po utworzeniu bazy), więc kolejność się nie zmienia. Następna przeszkoda jest widoczna w teście - statyczny mailer.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s01 1 2`

### Krok 3: Subclass and Override Method i pierwszy test

**Zmiany:**

1. Zaznacz w `run()` wywołanie `ReminderMailer.send(...)` i wydziel je do nowej metody `sendReminder` w klasie `ShowtimeReminderJob` (Extract Method). Wydzielona metoda powstaje jako `private`.
2. Zmień ręcznie widoczność metody `sendReminder` z `private` na `protected`.
3. W teście anonimowa podklasa (`new (class extends step3.ShowtimeReminderJob { ... })(...)`) nadpisuje `sendReminder` i zapisuje wiadomości do tablicy - to jest **pierwszy prawdziwy test** tej klasy (Subclass and Override Method).

**Przed:**

```typescript
if (!booking.reminded && minutes > 0 && minutes <= 120) {
  ReminderMailer.send(booking.email,
    `Przypomnienie: ${booking.title}`,
    `Seans zaczyna sie o ${booking.start.toLocalTime().toString()}`);
  database.markReminded(booking.id);
```

**Po:**

```typescript
if (!booking.reminded && minutes > 0 && minutes <= 120) {
  this.sendReminder(booking.email,
    `Przypomnienie: ${booking.title}`,
    `Seans zaczyna sie o ${booking.start.toLocalTime().toString()}`);
  database.markReminded(booking.id);
```

Wydzielona metoda (w `ShowtimeReminderJob`, pod `run()`):

```typescript
protected sendReminder(to: string, subject: string, body: string): void {
  ReminderMailer.send(to, subject, body);
}
```

**Uruchom:** test zielony: 3 przypadki z granicą 120/121 minut, już przypomniane i już rozpoczęte.
**Co powiedzieć:** to najtańszy seam, gdy nie możemy jeszcze zmienić konstruktora - ale ma cenę: klasa ma teraz punkt rozszerzenia przez dziedziczenie (metodę `protected`), a test zależy od szczegółu implementacji (nazwy metody chronionej).
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s01 2 3`

### Krok 4: seam z dziedziczenia na typ funkcyjny

**Zmiany:**

1. Utwórz nowy plik `ReminderSender.ts` z aliasem typu funkcyjnego: `export type ReminderSender = (to: string, subject: string, body: string) => void;`.
2. W `ShowtimeReminderJob` dodaj pole `private readonly sender: ReminderSender;` i trzeci parametr konstruktora z wartością domyślną `(to, subject, body) => ReminderMailer.send(to, subject, body)`, przypisywany przez `requireNonNull(sender, 'sender')`. Dodaj import `type { ReminderSender }` z `./ReminderSender.js` (import `ReminderMailer` zostaje - używa go wartość domyślna).
3. W `run()` zamień `this.sendReminder(...)` na `this.sender(...)` (te same trzy argumenty) i usuń metodę `protected sendReminder` (Inline Method - ręcznie, bo VS Code tego nie automatyzuje).
4. W teście podklasę z kroku 3 zastępuje funkcja strzałkowa przekazana jako `sender`.

**Po (`ReminderSender.ts`, nowy plik):**

```typescript
/** Najwęższy seam dla powiadomień: typ funkcyjny, w teście wystarczy lambda. */
export type ReminderSender = (to: string, subject: string, body: string) => void;
```

**Przed (`ShowtimeReminderJob.ts`):**

```typescript
this.sendReminder(booking.email,
  `Przypomnienie: ${booking.title}`,
  `Seans zaczyna sie o ${booking.start.toLocalTime().toString()}`);
...
protected sendReminder(to: string, subject: string, body: string): void {
  ReminderMailer.send(to, subject, body);
}
```

**Po (`ShowtimeReminderJob.ts`):**

```typescript
import type { ReminderSender } from './ReminderSender.js';
...
private readonly stores: () => BookingStore;
private readonly clock: Clock;
private readonly sender: ReminderSender;

constructor(
  stores: () => BookingStore = () => new LegacyDatabase(),
  clock: Clock = systemClock,
  sender: ReminderSender = (to, subject, body) => ReminderMailer.send(to, subject, body),
) {
  this.stores = requireNonNull(stores, 'stores');
  this.clock = requireNonNull(clock, 'clock');
  this.sender = requireNonNull(sender, 'sender');
}
...
this.sender(booking.email,
  `Przypomnienie: ${booking.title}`,
  `Seans zaczyna sie o ${booking.start.toLocalTime().toString()}`);
```

**Uruchom:** test zielony - te same 3 przypadki dla `step3` (podklasa) i `step4` (lambda).
**Co powiedzieć:** pod ochroną testu z kroku 3 wymieniliśmy seam na najwęższy możliwy. Produkcja (parametry domyślne) składa dokładnie te same implementacje co wcześniej - zmieniło się **miejsce tworzenia zależności**, nie reguła.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s01 3 4`

### Rozwiązanie i uzasadnienie

`step4/ShowtimeReminderJob`: trzy zależności w konstruktorze, każda o najwęższym kontrakcie potrzebnym klientowi (`BookingStore` z dwiema metodami, `Clock`, `ReminderSender` z jedną sygnaturą). Reguła przypomnień nie zmieniła się ani o znak. Dopiero teraz można bezpiecznie dodać nową regułę biznesową (np. przypomnienie SMS), bo test widzi i czas, i wysyłki.

### Pułapki

- `stores: BookingStore = new LegacyDatabase()` jako parametr domyślny: zmiana czasu życia i momentu wyjątku (test `step1KeepsConnectionLifetimeOfProductionConstructor`).
- Interfejs "na zapas" z wszystkimi metodami `LegacyDatabase` zamiast dwóch potrzebnych.
- Seam typowany klasą `LegacyDatabase` zamiast interfejsu - dopóki klasa ma tylko metody publiczne, fake pasuje strukturalnie, ale pierwsze pole `private` albo `#private` robi z typu klasy typ nominalny i test nie podstawi już własnej implementacji.
- Zostawienie Subclass and Override na stałe: metoda `protected` i klasa otwarta do dziedziczenia tylko dla testu.

### Pytanie do sali

Kiedy Subclass and Override jest lepszym pierwszym ruchem niż Parameterize Constructor?

## Scena s02. Extract Method Object - wycena zamówienia grupowego

**Temat ze slajdów:** 7.2. Obiekt metody (Extract Method Object)
**Katalog:** `typescript/src/workshop/m7/s02_methodobject` · **Test:** `scripts/warsztat.sh --lang ts test m7/s02`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `GroupPricing.quote` ma osiem splątanych zmiennych lokalnych i pętlę z dwoma wynikami, więc zwykły Extract Method się nie udaje. Przenosimy całe ciało dosłownie do obiektu `GroupQuoteCalculation`, zmienne robocze robimy polami i dopiero wtedy tniemy algorytm na nazwane kroki.

**Zasada:** Extract Method Object zamienia jedno wywołanie metody w krótko żyjący obiekt, którego pola niosą stan lokalny, dzięki czemu każdy blok może stać się metodą bez parametrów. Stosujemy go dopiero wtedy, gdy przepływ lokalnego stanu blokuje zwykłe ekstrakcje, w kolejności: skopiuj bez upraszczania, deleguj, porównaj, potem porządkuj.

**Efekt:** `calculate()` czyta się jak sześć kroków wyceny, a publiczne API `GroupPricing` i `Quote` się nie zmieniły. Kolejność wywołań kroków staje się kontraktem, a obiekt musi powstawać na każde wywołanie, bo inaczej wyceny zaczną współdzielić stan.

**Różnica względem Javy:** pola robocze obiektu metody mają w krokach 2-3 jawne wartości początkowe (`morning = false`, `count = 0`) - odpowiednik domyślnych wartości pól w Javie - a `base` ma `!` (definite assignment), bo przypisuje go dopiero `readConditions()`. Obcięcie `intValue() / 10` to `Math.trunc(tickets.amount.trunc().toNumber() / 10)`. Test porównuje `Quote.toString()`, bo `Money` nie ma równości wartościowej rekordu.

### Co widzimy

`GroupPricing.quote` liczy cenę zamówienia (także grupowego): cena formatu, zniżki, poranek, okulary 3D, VIP, rabat 10% od 10 biletów, opłaty online i punkty. Osiem zmiennych lokalnych karmi się nawzajem. Pętla ma dwa wyjścia (`tickets`, `count`) i trzy wejścia robocze.

```typescript
let tickets = Money.ZERO;
let count = 0;
for (const type of order.ticketTypes) {
  ...
  let price = base.minus(base.percent(discount));
  if (morning) { price = price.minus(Money.of('5.00')); }
  if (glasses) { price = price.plus(Money.of('3.00')); }
  tickets = tickets.plus(price);
  count++;
}
```

Spróbuj ⌃⇧R > Extract to function na pętli: VS Code wprawdzie ją wydzieli, ale nowa funkcja dostaje kilka parametrów roboczych i zwraca literał obiektu z `tickets` i `count`, przypisywany z powrotem destrukturyzacją. Dwa wyjścia i trzy wejścia robocze nie zniknęły, tylko zmieniły miejsce. To jest moment na Method Object.

### Krok 1: Extract Method Object - kopia bez upraszczania

**Zmiany:**

1. Powstaje nowa klasa `GroupQuoteCalculation` z polem `order` zadeklarowanym w konstruktorze (`private readonly order`) i metodą `calculate()`. Jeden obiekt tej klasy to jedno wykonanie wyceny.
2. Ciało metody `GroupPricing.quote` kopiujemy do `calculate()` dosłownie, bez żadnych uproszczeń; jedyna różnica to `this.order` zamiast parametru `order`. Dzięki temu test porównuje tę samą logikę, tylko w innym miejscu.
3. W `GroupPricing.quote` zostaje jedna linia, która tworzy nowy obiekt i woła `calculate()`. Publiczne API się nie zmienia.
4. VS Code nie ma refaktoryzacji Replace Method with Method Object, dlatego ten ruch robimy ręcznie.

**Przed (`GroupPricing.ts`):**

```typescript
quote(order: GroupOrder): Quote {
  let base: Money;
  switch (order.format) {
    case 'IMAX': base = Money.of('40.00'); break;
    case '3D': base = Money.of('32.00'); break;
    default: base = Money.of('25.00');
  }
  const morning = order.start.isBefore(LocalTime.NOON);
  const glasses = order.format === '3D' && !order.ownGlasses;
  let tickets = Money.ZERO;
  let count = 0;
  for (const type of order.ticketTypes) {
    let discount: number;
    switch (type) {
      case 'STUDENT': discount = 25; break;
      case 'SENIOR': discount = 30; break;
      case 'CHILD': discount = 40; break;
      default: discount = 0;
    }
    let price = base.minus(base.percent(discount));
    if (morning) {
      price = price.minus(Money.of('5.00'));
    }
    if (glasses) {
      price = price.plus(Money.of('3.00'));
    }
    tickets = tickets.plus(price);
    count++;
  }
  tickets = tickets.plus(Money.of('10.00').times(order.vipSeats));
  if (count >= 10) {
    tickets = tickets.minus(tickets.percent(10));
  }
  const fees = order.online ? Money.of('2.00').times(count) : Money.ZERO;
  const total = tickets.plus(fees);
  const points = Math.trunc(tickets.amount.trunc().toNumber() / 10);
  return new Quote(tickets, fees, total, points);
}
```

**Po (`GroupPricing.ts`):**

```typescript
quote(order: GroupOrder): Quote {
  return new GroupQuoteCalculation(order).calculate();
}
```

**Po (`GroupQuoteCalculation.ts`, nowa klasa):**

```typescript
export class GroupQuoteCalculation {
  constructor(private readonly order: GroupOrder) {}

  calculate(): Quote {
    let base: Money;
    switch (this.order.format) {
      case 'IMAX': base = Money.of('40.00'); break;
      case '3D': base = Money.of('32.00'); break;
      default: base = Money.of('25.00');
    }
    const morning = this.order.start.isBefore(LocalTime.NOON);
    const glasses = this.order.format === '3D' && !this.order.ownGlasses;
    let tickets = Money.ZERO;
    let count = 0;
    for (const type of this.order.ticketTypes) {
      let discount: number;
      switch (type) {
        case 'STUDENT': discount = 25; break;
        case 'SENIOR': discount = 30; break;
        case 'CHILD': discount = 40; break;
        default: discount = 0;
      }
      let price = base.minus(base.percent(discount));
      if (morning) {
        price = price.minus(Money.of('5.00'));
      }
      if (glasses) {
        price = price.plus(Money.of('3.00'));
      }
      tickets = tickets.plus(price);
      count++;
    }
    tickets = tickets.plus(Money.of('10.00').times(this.order.vipSeats));
    if (count >= 10) {
      tickets = tickets.minus(tickets.percent(10));
    }
    const fees = this.order.online ? Money.of('2.00').times(count) : Money.ZERO;
    const total = tickets.plus(fees);
    const points = Math.trunc(tickets.amount.trunc().toNumber() / 10);
    return new Quote(tickets, fees, total, points);
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s02` - 24 testy zielone.
**Co powiedzieć:** najpierw kopiujemy kod, delegujemy do kopii i porównujemy wyniki, a sprzątamy dopiero potem. Obiekt metody powstaje na każde wywołanie, więc nie ma współdzielonego stanu między wycenami.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s02 0 1`

### Krok 2: zmienne lokalne jako pola

**Zmiany:**

1. Pięć zmiennych roboczych metody `calculate()` (`base`, `morning`, `glasses`, `tickets`, `count`) zamieniamy na prywatne pola klasy `GroupQuoteCalculation` (ręcznie, bo VS Code nie ma Convert Local to Field).
2. W metodzie znikają deklaracje tych zmiennych, a zostają same przypisania z przedrostkiem `this.`. `tickets` i `count` dostają wartość początkową już przy deklaracji pola.
3. Kolejność obliczeń zostaje taka sama. Zmienne używane tylko na końcu (`fees`, `total`, `points`) pozostają lokalne.

**Przed (`GroupQuoteCalculation.ts`):**

```typescript
export class GroupQuoteCalculation {
  constructor(private readonly order: GroupOrder) {}

  calculate(): Quote {
    let base: Money;
    switch (this.order.format) {
      case 'IMAX': base = Money.of('40.00'); break;
      case '3D': base = Money.of('32.00'); break;
      default: base = Money.of('25.00');
    }
    const morning = this.order.start.isBefore(LocalTime.NOON);
    const glasses = this.order.format === '3D' && !this.order.ownGlasses;
    let tickets = Money.ZERO;
    let count = 0;
    for (const type of this.order.ticketTypes) {
      let discount: number;
      switch (type) {
        case 'STUDENT': discount = 25; break;
        case 'SENIOR': discount = 30; break;
        case 'CHILD': discount = 40; break;
        default: discount = 0;
      }
      let price = base.minus(base.percent(discount));
      if (morning) {
        price = price.minus(Money.of('5.00'));
      }
      if (glasses) {
        price = price.plus(Money.of('3.00'));
      }
      tickets = tickets.plus(price);
      count++;
    }
    tickets = tickets.plus(Money.of('10.00').times(this.order.vipSeats));
    if (count >= 10) {
      tickets = tickets.minus(tickets.percent(10));
    }
    const fees = this.order.online ? Money.of('2.00').times(count) : Money.ZERO;
    const total = tickets.plus(fees);
    const points = Math.trunc(tickets.amount.trunc().toNumber() / 10);
    return new Quote(tickets, fees, total, points);
  }
}
```

**Po (`GroupQuoteCalculation.ts`):**

```typescript
export class GroupQuoteCalculation {
  private base!: Money;
  private morning = false;
  private glasses = false;
  private tickets = Money.ZERO;
  private count = 0;

  constructor(private readonly order: GroupOrder) {}

  calculate(): Quote {
    switch (this.order.format) {
      case 'IMAX': this.base = Money.of('40.00'); break;
      case '3D': this.base = Money.of('32.00'); break;
      default: this.base = Money.of('25.00');
    }
    this.morning = this.order.start.isBefore(LocalTime.NOON);
    this.glasses = this.order.format === '3D' && !this.order.ownGlasses;
    for (const type of this.order.ticketTypes) {
      let discount: number;
      switch (type) {
        case 'STUDENT': discount = 25; break;
        case 'SENIOR': discount = 30; break;
        case 'CHILD': discount = 40; break;
        default: discount = 0;
      }
      let price = this.base.minus(this.base.percent(discount));
      if (this.morning) {
        price = price.minus(Money.of('5.00'));
      }
      if (this.glasses) {
        price = price.plus(Money.of('3.00'));
      }
      this.tickets = this.tickets.plus(price);
      this.count++;
    }
    this.tickets = this.tickets.plus(Money.of('10.00').times(this.order.vipSeats));
    if (this.count >= 10) {
      this.tickets = this.tickets.minus(this.tickets.percent(10));
    }
    const fees = this.order.online ? Money.of('2.00').times(this.count) : Money.ZERO;
    const total = this.tickets.plus(fees);
    const points = Math.trunc(this.tickets.amount.trunc().toNumber() / 10);
    return new Quote(this.tickets, fees, total, points);
  }
}
```

(klasa `GroupPricing` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** teraz każdy blok może zostać metodą bez parametrów i bez wielu wyjść - stan niosą pola. To działa tylko dlatego, że obiekt żyje jedno wywołanie.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s02 1 2`

### Krok 3: Extract Method wewnątrz obiektu

**Zmiany:**

1. Z metody `calculate()` wydzielamy kolejno `readConditions`, `addTickets`, `addVipSeats`, `applyGroupDiscount`, `bookingFees` i `loyaltyPoints` (Extract to method in class, ⌃⇧R). Żadna z nich nie potrzebuje parametrów, bo stan niosą pola.
2. Z ciała pętli w `addTickets` wydzielamy jeszcze `ticketPrice(type)` z ceną jednego biletu i statyczną `discountPercent(type)` z procentem zniżki.
3. Zmienne `total` i `points` znikają: ich wyrażenia trafiają wprost do wywołania konstruktora `Quote` (Inline variable, ⌃⇧R).
4. W `discountPercent` gałęzie `switch` od razu zwracają wartość, więc zmienna `discount` nie jest już potrzebna.

**Przed (`GroupQuoteCalculation.ts`):**

```typescript
calculate(): Quote {
  switch (this.order.format) {
    case 'IMAX': this.base = Money.of('40.00'); break;
    case '3D': this.base = Money.of('32.00'); break;
    default: this.base = Money.of('25.00');
  }
  this.morning = this.order.start.isBefore(LocalTime.NOON);
  this.glasses = this.order.format === '3D' && !this.order.ownGlasses;
  for (const type of this.order.ticketTypes) {
    let discount: number;
    switch (type) {
      case 'STUDENT': discount = 25; break;
      case 'SENIOR': discount = 30; break;
      case 'CHILD': discount = 40; break;
      default: discount = 0;
    }
    let price = this.base.minus(this.base.percent(discount));
    if (this.morning) {
      price = price.minus(Money.of('5.00'));
    }
    if (this.glasses) {
      price = price.plus(Money.of('3.00'));
    }
    this.tickets = this.tickets.plus(price);
    this.count++;
  }
  this.tickets = this.tickets.plus(Money.of('10.00').times(this.order.vipSeats));
  if (this.count >= 10) {
    this.tickets = this.tickets.minus(this.tickets.percent(10));
  }
  const fees = this.order.online ? Money.of('2.00').times(this.count) : Money.ZERO;
  const total = this.tickets.plus(fees);
  const points = Math.trunc(this.tickets.amount.trunc().toNumber() / 10);
  return new Quote(this.tickets, fees, total, points);
}
```

**Po (`GroupQuoteCalculation.ts`):**

```typescript
calculate(): Quote {
  this.readConditions();
  this.addTickets();
  this.addVipSeats();
  this.applyGroupDiscount();
  const fees = this.bookingFees();
  return new Quote(this.tickets, fees, this.tickets.plus(fees), this.loyaltyPoints());
}

private readConditions(): void {
  switch (this.order.format) {
    case 'IMAX': this.base = Money.of('40.00'); break;
    case '3D': this.base = Money.of('32.00'); break;
    default: this.base = Money.of('25.00');
  }
  this.morning = this.order.start.isBefore(LocalTime.NOON);
  this.glasses = this.order.format === '3D' && !this.order.ownGlasses;
}

private addTickets(): void {
  for (const type of this.order.ticketTypes) {
    this.tickets = this.tickets.plus(this.ticketPrice(type));
    this.count++;
  }
}

private ticketPrice(type: string): Money {
  let price = this.base.minus(this.base.percent(GroupQuoteCalculation.discountPercent(type)));
  if (this.morning) {
    price = price.minus(Money.of('5.00'));
  }
  if (this.glasses) {
    price = price.plus(Money.of('3.00'));
  }
  return price;
}

private static discountPercent(type: string): number {
  switch (type) {
    case 'STUDENT': return 25;
    case 'SENIOR': return 30;
    case 'CHILD': return 40;
    default: return 0;
  }
}

private addVipSeats(): void {
  this.tickets = this.tickets.plus(Money.of('10.00').times(this.order.vipSeats));
}

private applyGroupDiscount(): void {
  if (this.count >= 10) {
    this.tickets = this.tickets.minus(this.tickets.percent(10));
  }
}

private bookingFees(): Money {
  return this.order.online ? Money.of('2.00').times(this.count) : Money.ZERO;
}

private loyaltyPoints(): number {
  return Math.trunc(this.tickets.amount.trunc().toNumber() / 10);
}
```

(pola i konstruktor bez zmian)

**Uruchom:** test zielony - w tym przypadek z rabatem 23.125 zaokrąglonym do 23.13.
**Co powiedzieć:** kolejność wywołań jest kontraktem: rabat grupowy liczony po dodaniu VIP, punkty po rabacie. Metody z efektem na polach czytają się jak kroki algorytmu.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s02 2 3`

### Rozwiązanie i uzasadnienie

`step3/GroupQuoteCalculation`: jedno wykonanie wyceny jako obiekt, sześć nazwanych kroków. Publiczne API `GroupPricing` i kontrakt `Quote` bez zmian. Porównaj ze sceną s05: tam dane łatwo przechodzą między etapami, więc Method Object byłby zbędny.

### Pułapki

- Obiekt metody jako pole usługi (`private readonly calc = new GroupQuoteCalculation(...)`) - pola przeżyją wywołanie i wyceny zaczną się mieszać.
- Upraszczanie w trakcie kopiowania (np. `count` zastąpione `order.ticketTypes.length` przed testem).
- Obiekt metody "po cichu" jako domknięcie: funkcje zagnieżdżone w `quote` na wspólnych `let` - stan jest ukryty, nienazwany i nie da się go obejrzeć ani przetestować osobno.
- Zmiana momentu odczytu danych (np. `order.start` czytane w konstruktorze zamiast w `calculate()`).

### Pytanie do sali

Po co w ogóle Method Object, skoro można zwrócić obiekt `{ tickets, count }` z wydzielonej pętli?

## Scena s03. Break Responsibilities - walidacja, wycena, powiadomienie

**Temat ze slajdów:** 7.3. Podział odpowiedzialności (Break Responsibilities); 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność
**Katalog:** `typescript/src/workshop/m7/s03_breakresponsibilities` · **Test:** `scripts/warsztat.sh --lang ts test m7/s03`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `BookingDesk.book` waliduje prośbę, wycenia miejsca i wysyła powiadomienie, czyli ma trzy powody zmiany od trzech różnych działów kina. Wydzielamy po jednej klasie na raz: `BookingValidator`, `TicketPricer` z klasą wyniku `Pricing` i `BookingNotifier`.

**Zasada:** Break Responsibilities dzieli klasę według powodów zmiany, a nie według liczby linii czy metod. Wydzielamy spójny klaster, stara klasa zostaje delegującą fasadą, a każdy stan ma dokładnie jednego właściciela, bez dwóch kopii.

**Efekt:** `BookingDesk` tylko składa kroki w tej samej kolejności co wcześniej, a publiczny konstruktor i `book` są bez zmian, więc klienci niczego nie zauważają. `Outbox` należy wyłącznie do notifiera, a w prawdziwym systemie trzeba jeszcze pilnować granic transakcji między nowymi klasami.

**Różnica względem Javy:** `Optional<String>` walidatora to `string | undefined`. W kroku 3 Java ma dodatkowy pakietowy konstruktor `BookingDesk(validator, pricer, notifier)`; TypeScript nie ma przeciążeń konstruktorów ani widoczności pakietowej, więc części są składane w jedynym konstruktorze `BookingDesk(outbox)` (odnotowane w komentarzu klasy).

### Co widzimy

`BookingDesk.book` waliduje prośbę, wycenia miejsca i wysyła powiadomienie do `Outbox`. Trzy powody zmiany: reguły walidacji (obsługa klienta), cennik (finanse), treść wiadomości (marketing). Komentarze `// walidacja`, `// wycena`, `// powiadomienie` wyznaczają klastry. Test obserwuje wynik i zawartość skrzynki nadawczej.

```typescript
let total = new Decimal(0);
let vipSeats = 0;
for (const seat of request.seats) { ... }

// powiadomienie
let text = `Rezerwacja ${request.seats.length} miejsc`;
if (vipSeats > 0) { ... }
```

### Krok 1: Extract Class - walidacja

**Zmiany:**

1. Blok `// walidacja` z metody `BookingDesk.book` wydzielamy do metody `firstError(request)` (Extract to method in class, ⌃⇧R), a potem przenosimy do nowej klasy `BookingValidator` (ręcznie, bo VS Code nie przenosi metod między klasami). Reguły walidacji mają odtąd własnego właściciela.
2. Metoda zwraca `string | undefined`: każde `return 'ERROR: ...'` zostaje bez zmian, a brak błędu to `return undefined` na końcu. Kolejność kontroli się nie zmienia.
3. `BookingDesk` dostaje pole `validator`, a `book` zaczyna się od sprawdzenia wyniku `firstError` i zwraca błąd, jeśli jest.

**Przed (`BookingDesk.ts`):**

```typescript
book(request: BookingRequest): string {
  // walidacja
  if (request.email === null || !request.email.includes('@')) {
    return 'ERROR: niepoprawny e-mail';
  }
  if (request.seats.length === 0) {
    return 'ERROR: brak miejsc';
  }
  for (const seat of request.seats) {
    if (!/^[A-L][0-9]{1,2}$/.test(seat)) {
      return `ERROR: niepoprawne miejsce ${seat}`;
    }
  }

  // wycena
  let base: Decimal;
  switch (request.format) {
    case 'IMAX': base = new Decimal('40.00'); break;
    case '3D': base = new Decimal('32.00'); break;
    default: base = new Decimal('25.00');
  }
  let total = new Decimal(0);
  let vipSeats = 0;
  for (const seat of request.seats) {
    total = total.plus(base);
    if (Number.parseInt(seat.substring(1), 10) >= 10) {
      total = total.plus(new Decimal('10.00'));
      vipSeats++;
    }
  }

  // powiadomienie
  let text = `Rezerwacja ${request.seats.length} miejsc`;
  if (vipSeats > 0) {
    text = `${text} (VIP: ${vipSeats})`;
  }
  this.outbox.send(request.email, `${text}, do zaplaty ${total.toFixed(2)}`);
  return `OK ${total.toFixed(2)}`;
}
```

**Po (`BookingValidator.ts`, nowa klasa):**

```typescript
export class BookingValidator {
  firstError(request: BookingRequest): string | undefined {
    if (request.email === null || !request.email.includes('@')) {
      return 'ERROR: niepoprawny e-mail';
    }
    if (request.seats.length === 0) {
      return 'ERROR: brak miejsc';
    }
    for (const seat of request.seats) {
      if (!/^[A-L][0-9]{1,2}$/.test(seat)) {
        return `ERROR: niepoprawne miejsce ${seat}`;
      }
    }
    return undefined;
  }
}
```

**Po (`BookingDesk.ts`):**

```typescript
private readonly validator = new BookingValidator();

book(request: BookingRequest): string {
  const error = this.validator.firstError(request);
  if (error !== undefined) {
    return error;
  }

  // wycena
  let base: Decimal;
  switch (request.format) {
    case 'IMAX': base = new Decimal('40.00'); break;
    case '3D': base = new Decimal('32.00'); break;
    default: base = new Decimal('25.00');
  }
  let total = new Decimal(0);
  let vipSeats = 0;
  for (const seat of request.seats) {
    total = total.plus(base);
    if (Number.parseInt(seat.substring(1), 10) >= 10) {
      total = total.plus(new Decimal('10.00'));
      vipSeats++;
    }
  }

  // powiadomienie
  let text = `Rezerwacja ${request.seats.length} miejsc`;
  if (vipSeats > 0) {
    text = `${text} (VIP: ${vipSeats})`;
  }
  this.outbox.send(request.email, `${text}, do zaplaty ${total.toFixed(2)}`);
  return `OK ${total.toFixed(2)}`;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s03` - 20 testów zielonych (w tym priorytet: zły e-mail przed brakiem miejsc).
**Co powiedzieć:** kolejność kontroli jest częścią kontraktu, bo klient dostaje tylko pierwszy znaleziony błąd.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s03 0 1`

### Krok 2: Extract Class - wycena z wynikiem jako obiekt wartości

**Zmiany:**

1. Powstaje klasa `Pricing` z dwoma wynikami wyceny: `total` (suma) i `vipSeats` (liczba miejsc VIP potrzebna w powiadomieniu).
2. Blok `// wycena` z `BookingDesk.book` przenosimy do metody `price(request)` w nowej klasie `TicketPricer` (Extract to method in class, ⌃⇧R, potem ręcznie do nowego pliku). Zamiast dwóch zmiennych lokalnych metoda zwraca jeden obiekt `Pricing`.
3. `BookingDesk` dostaje pole `pricer`, a powiadomienie i wynik metody czytają wartości z `pricing`.

**Przed (`BookingDesk.ts`):**

```typescript
book(request: BookingRequest): string {
  const error = this.validator.firstError(request);
  if (error !== undefined) {
    return error;
  }

  // wycena
  let base: Decimal;
  switch (request.format) {
    case 'IMAX': base = new Decimal('40.00'); break;
    case '3D': base = new Decimal('32.00'); break;
    default: base = new Decimal('25.00');
  }
  let total = new Decimal(0);
  let vipSeats = 0;
  for (const seat of request.seats) {
    total = total.plus(base);
    if (Number.parseInt(seat.substring(1), 10) >= 10) {
      total = total.plus(new Decimal('10.00'));
      vipSeats++;
    }
  }

  // powiadomienie
  let text = `Rezerwacja ${request.seats.length} miejsc`;
  if (vipSeats > 0) {
    text = `${text} (VIP: ${vipSeats})`;
  }
  this.outbox.send(request.email, `${text}, do zaplaty ${total.toFixed(2)}`);
  return `OK ${total.toFixed(2)}`;
}
```

**Po (`Pricing.ts`, nowa klasa):**

```typescript
export class Pricing {
  constructor(readonly total: Decimal, readonly vipSeats: number) {}
}
```

**Po (`TicketPricer.ts`, nowa klasa):**

```typescript
export class TicketPricer {
  price(request: BookingRequest): Pricing {
    let base: Decimal;
    switch (request.format) {
      case 'IMAX': base = new Decimal('40.00'); break;
      case '3D': base = new Decimal('32.00'); break;
      default: base = new Decimal('25.00');
    }
    let total = new Decimal(0);
    let vipSeats = 0;
    for (const seat of request.seats) {
      total = total.plus(base);
      if (Number.parseInt(seat.substring(1), 10) >= 10) {
        total = total.plus(new Decimal('10.00'));
        vipSeats++;
      }
    }
    return new Pricing(total, vipSeats);
  }
}
```

**Po (`BookingDesk.ts`):**

```typescript
private readonly pricer = new TicketPricer();

book(request: BookingRequest): string {
  const error = this.validator.firstError(request);
  if (error !== undefined) {
    return error;
  }
  const pricing = this.pricer.price(request);

  // powiadomienie
  let text = `Rezerwacja ${request.seats.length} miejsc`;
  if (pricing.vipSeats > 0) {
    text = `${text} (VIP: ${pricing.vipSeats})`;
  }
  this.outbox.send(request.email, `${text}, do zaplaty ${pricing.total.toFixed(2)}`);
  return `OK ${pricing.total.toFixed(2)}`;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** `vipSeats` potrzebuje powiadomienie, a liczy cennik - klasa wyniku jawnie opisuje ten przepływ zamiast ukrytej zmiennej lokalnej.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s03 1 2`

### Krok 3: Extract Class - powiadomienie, BookingDesk jako orkiestrator

**Zmiany:**

1. Blok `// powiadomienie` z `BookingDesk.book` przenosimy do metody `bookingConfirmed(request, pricing)` w nowej klasie `BookingNotifier` (Extract to method in class, ⌃⇧R, potem ręcznie do nowego pliku).
2. Pole z `Outbox` przechodzi do `BookingNotifier`. `BookingDesk` już go nie przechowuje, więc skrzynka nadawcza ma jednego właściciela.
3. Publiczny konstruktor `BookingDesk(outbox)` zostaje dla klientów, a w środku tworzy trzech współpracowników.
4. Metoda `book` składa trzy kroki w tej samej kolejności co wcześniej: walidacja, wycena, powiadomienie.

**Przed (`BookingDesk.ts`):**

```typescript
export class BookingDesk {
  private readonly outbox: Outbox;
  private readonly validator = new BookingValidator();
  private readonly pricer = new TicketPricer();

  constructor(outbox: Outbox) {
    this.outbox = requireNonNull(outbox, 'outbox');
  }

  book(request: BookingRequest): string {
    const error = this.validator.firstError(request);
    if (error !== undefined) {
      return error;
    }
    const pricing = this.pricer.price(request);

    // powiadomienie
    let text = `Rezerwacja ${request.seats.length} miejsc`;
    if (pricing.vipSeats > 0) {
      text = `${text} (VIP: ${pricing.vipSeats})`;
    }
    this.outbox.send(request.email, `${text}, do zaplaty ${pricing.total.toFixed(2)}`);
    return `OK ${pricing.total.toFixed(2)}`;
  }
}
```

**Po (`BookingNotifier.ts`, nowa klasa):**

```typescript
export class BookingNotifier {
  private readonly outbox: Outbox;

  constructor(outbox: Outbox) {
    this.outbox = requireNonNull(outbox, 'outbox');
  }

  bookingConfirmed(request: BookingRequest, pricing: Pricing): void {
    let text = `Rezerwacja ${request.seats.length} miejsc`;
    if (pricing.vipSeats > 0) {
      text = `${text} (VIP: ${pricing.vipSeats})`;
    }
    this.outbox.send(request.email, `${text}, do zaplaty ${pricing.total.toFixed(2)}`);
  }
}
```

**Po (`BookingDesk.ts`):**

```typescript
export class BookingDesk {
  private readonly validator: BookingValidator;
  private readonly pricer: TicketPricer;
  private readonly notifier: BookingNotifier;

  constructor(outbox: Outbox) {
    this.validator = new BookingValidator();
    this.pricer = new TicketPricer();
    this.notifier = new BookingNotifier(requireNonNull(outbox, 'outbox'));
  }

  book(request: BookingRequest): string {
    const error = this.validator.firstError(request);
    if (error !== undefined) {
      return error;
    }
    const pricing = this.pricer.price(request);
    this.notifier.bookingConfirmed(request, pricing);
    return `OK ${pricing.total.toFixed(2)}`;
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** klasa składa kroki, ale nie zna ich szczegółów. Stan (`Outbox`) ma jednego właściciela.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s03 2 3`

### Rozwiązanie i uzasadnienie

`step3/BookingDesk` z trzema współpracownikami. Publiczne API bez zmian, więc klienci niczego nie zauważają. Kierunek zależności jest czytelny: orkiestrator zna usługi, usługi nie znają orkiestratora.

### Pułapki

- Podział według liczby linii, a nie powodu zmiany.
- Dwie kopie stanu (np. `Outbox` w `BookingDesk` i w `BookingNotifier`).
- Przeniesienie powiadomienia przed wycenę "bo tak ładniej" - zmiana kolejności efektów.
- W prawdziwym systemie: rozdzielenie transakcji (zapis i wysyłka w innych granicach, np. osobne `await`).

### Pytanie do sali

Czy `TicketPricer` powinien dostać `BookingRequest`, czy tylko format i listę miejsc?

## Scena s04. Remove Duplication - rabat grupowy w kasie i w sklepie

**Temat ze slajdów:** 7.4. Usunięcie powtórzeń (Remove Duplication)
**Katalog:** `typescript/src/workshop/m7/s04_removeduplication` · **Test:** `scripts/warsztat.sh --lang ts test m7/s04`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Reguła "10 i więcej biletów to 10% rabatu" żyje w `BoxOffice` i `WebShop`, zapisana zupełnie inaczej i z innym zaokrągleniem. Najpierw ujednolicamy zapis, żeby różnica stała się widoczna, potem świadomie decydujemy o zaokrągleniu i wydzielamy regułę do `GroupDiscount`.

**Zasada:** Remove Duplication łączy fragmenty reprezentujące tę samą wiedzę, czyli regułę, która zmienia się razem, a nie podobny tekst. Podobne reguły z niezależnych kontekstów mogą celowo żyć osobno, a wspólna metoda z flagą "żeby nic nie zmienić" zwykle utrwala przypadkową różnicę.

**Efekt:** Reguła rabatu ma jednego właściciela, a opłata online zostaje jawnie w `WebShop`. Zachowanie świadomie się zmienia: w przypadku brzegowym sklep zaokrągla teraz HALF_UP jak kasa i klient płaci grosz mniej, co trafia do osobnego commita jako zmiana kontraktu.

**Różnica względem Javy:** `setScale(2, RoundingMode.HALF_UP/HALF_EVEN)` to `toDecimalPlaces(2, Decimal.ROUND_HALF_UP/ROUND_HALF_EVEN)`, a stream z `reduce` w `WebShop` to `Array.reduce`. Koszyki wspólne dla dwóch plików testów (`TWO_3D`, `TEN_2D`, `EDGE`, `prices`) są w module `test/workshop/m7/s04_removeduplication/baskets.ts`.

### Co widzimy

Reguła "10+ biletów = -10%" żyje w dwóch miejscach, zapisana inaczej: `BoxOffice` (pętla, `> 9`, `times(0.10)`, HALF_UP) i `WebShop` (`reduce`, `>= 10`, `x * 10 / 100`, **HALF_EVEN**). Tekstowo niepodobne, ale to ta sama wiedza. Czy różnica w zaokrągleniu to decyzja, czy przypadek?

```typescript
// BoxOffice
const discount = sum.times(new Decimal('0.10')).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
// WebShop
tickets = tickets.minus(tickets.times(10)
  .dividedBy(new Decimal('100')).toDecimalPlaces(2, Decimal.ROUND_HALF_EVEN));
```

Test `S04RoundingDecisionTest` pokazuje przypadek brzegowy: 3 x student 2D (18.75) + 7 x normalny = 231.25, rabat 23.125. Kasa odejmuje 23.13, sklep 23.12.

### Krok 1: ujednolicenie zapisu (bez zmiany zachowania)

**Zmiany:**

1. W `BoxOffice` i `WebShop` liczby z reguły rabatu dostają nazwy `GROUP_SIZE` i `GROUP_DISCOUNT` (Extract to readonly field in class, ⌃⇧R, słowo `static` dopisujemy ręcznie).
2. W `BoxOffice` zmienna `sum` nazywa się teraz `tickets` (Rename Symbol, F2), a warunek `> 9` zmienia się na równoważny `>= GROUP_SIZE`.
3. W `WebShop` wywołanie `reduce` zamieniamy na taką samą pętlę jak w kasie, a parametr `prices` nazywa się `ticketPrices`.
4. W `WebShop` rabat liczony jako `x * 10 / 100` zapisujemy jako mnożenie przez stałą, ale zaokrąglenie `ROUND_HALF_EVEN` celowo zostaje. Dzięki temu jedyna różnica w regule rabatu stoi w jednej, widocznej linii.

**Przed (`BoxOffice.ts`):**

```typescript
export class BoxOffice {
  total(ticketPrices: readonly Decimal[]): Decimal {
    let sum = new Decimal(0);
    for (const price of ticketPrices) {
      sum = sum.plus(price);
    }
    if (ticketPrices.length > 9) {
      const discount = sum.times(new Decimal('0.10')).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
      sum = sum.minus(discount);
    }
    return sum.toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Po (`BoxOffice.ts`):**

```typescript
export class BoxOffice {
  private static readonly GROUP_SIZE = 10;
  private static readonly GROUP_DISCOUNT = new Decimal('0.10');

  total(ticketPrices: readonly Decimal[]): Decimal {
    let tickets = new Decimal(0);
    for (const price of ticketPrices) {
      tickets = tickets.plus(price);
    }
    if (ticketPrices.length >= BoxOffice.GROUP_SIZE) {
      const discount = tickets.times(BoxOffice.GROUP_DISCOUNT).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
      tickets = tickets.minus(discount);
    }
    return tickets.toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Przed (`WebShop.ts`):**

```typescript
export class WebShop {
  private static readonly FEE = new Decimal('2.00');

  total(prices: readonly Decimal[]): Decimal {
    let tickets = prices.reduce((sum, price) => sum.plus(price), new Decimal(0));
    if (prices.length >= 10) {
      tickets = tickets.minus(tickets.times(10)
        .dividedBy(new Decimal('100')).toDecimalPlaces(2, Decimal.ROUND_HALF_EVEN));
    }
    const fees = WebShop.FEE.times(prices.length);
    return tickets.plus(fees).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Po (`WebShop.ts`):**

```typescript
export class WebShop {
  private static readonly GROUP_SIZE = 10;
  private static readonly GROUP_DISCOUNT = new Decimal('0.10');
  private static readonly FEE = new Decimal('2.00');

  total(ticketPrices: readonly Decimal[]): Decimal {
    let tickets = new Decimal(0);
    for (const price of ticketPrices) {
      tickets = tickets.plus(price);
    }
    if (ticketPrices.length >= WebShop.GROUP_SIZE) {
      const discount = tickets.times(WebShop.GROUP_DISCOUNT).toDecimalPlaces(2, Decimal.ROUND_HALF_EVEN);
      tickets = tickets.minus(discount);
    }
    const fees = WebShop.FEE.times(ticketPrices.length);
    return tickets.plus(fees).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s04` - wszystko zielone (34 testy), sklep nadal daje 228.13 w przypadku brzegowym.
**Co powiedzieć:** po ujednoliceniu obie wersje różnią się jedną linią. Różnica przestała być ukryta w formie zapisu i można o niej rozmawiać z biznesem.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s04 0 1`

### Krok 2: decyzja - HALF_UP także w sklepie (zmiana kontraktu)

**Zmiany:**

1. W metodzie `WebShop.total` tryb zaokrąglenia rabatu zmienia się z `ROUND_HALF_EVEN` na `ROUND_HALF_UP`, czyli na taki sam jak w kasie. Poprawiamy go ręcznie, bo żadna refaktoryzacja nie zmienia zachowania.
2. To jedyna zmiana w kroku. Trafia do osobnego commita z opisem decyzji, bo w przypadku brzegowym zmienia kwotę dla klienta.

**Przed (`WebShop.ts`):**

```typescript
total(ticketPrices: readonly Decimal[]): Decimal {
  let tickets = new Decimal(0);
  for (const price of ticketPrices) {
    tickets = tickets.plus(price);
  }
  if (ticketPrices.length >= WebShop.GROUP_SIZE) {
    const discount = tickets.times(WebShop.GROUP_DISCOUNT).toDecimalPlaces(2, Decimal.ROUND_HALF_EVEN);
    tickets = tickets.minus(discount);
  }
  const fees = WebShop.FEE.times(ticketPrices.length);
  return tickets.plus(fees).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
}
```

**Po (`WebShop.ts`):**

```typescript
total(ticketPrices: readonly Decimal[]): Decimal {
  let tickets = new Decimal(0);
  for (const price of ticketPrices) {
    tickets = tickets.plus(price);
  }
  if (ticketPrices.length >= WebShop.GROUP_SIZE) {
    const discount = tickets.times(WebShop.GROUP_DISCOUNT).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
    tickets = tickets.minus(discount);
  }
  const fees = WebShop.FEE.times(ticketPrices.length);
  return tickets.plus(fees).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
}
```

(`BoxOffice` bez zmian)

**Uruchom:** test zielony: `step2DeliberatelyAlignsWebWithBoxOffice` oczekuje 228.12, zwykłe koszyki bez zmian.
**Co powiedzieć:** to NIE jest refaktoryzacja - klient sklepu w przypadku brzegowym zapłaci grosz mniej. Robimy to świadomie, osobno i z testem, który mówi to wprost.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s04 1 2`

### Krok 3: wydzielenie reguły

**Zmiany:**

1. W `BoxOffice` pętlę sumującą i rabat wydzielamy do statycznej metody `ticketsTotal` (Extract to method in class, ⌃⇧R), a następnie przenosimy razem ze stałymi do nowej klasy `GroupDiscount` (ręcznie, bo VS Code nie przenosi metod między klasami).
2. `BoxOffice.total` woła `GroupDiscount.ticketsTotal` i zaokrągla wynik.
3. W `WebShop.total` identyczny fragment zastępujemy tym samym wywołaniem. Robimy to ręcznie, bo VS Code nie szuka duplikatów po ekstrakcji.
4. Opłata online (`FEE`) zostaje w `WebShop`, bo nie należy do reguły rabatu.

**Przed (`BoxOffice.ts`):**

```typescript
export class BoxOffice {
  private static readonly GROUP_SIZE = 10;
  private static readonly GROUP_DISCOUNT = new Decimal('0.10');

  total(ticketPrices: readonly Decimal[]): Decimal {
    let tickets = new Decimal(0);
    for (const price of ticketPrices) {
      tickets = tickets.plus(price);
    }
    if (ticketPrices.length >= BoxOffice.GROUP_SIZE) {
      const discount = tickets.times(BoxOffice.GROUP_DISCOUNT).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
      tickets = tickets.minus(discount);
    }
    return tickets.toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Po (`BoxOffice.ts`):**

```typescript
export class BoxOffice {
  total(ticketPrices: readonly Decimal[]): Decimal {
    return GroupDiscount.ticketsTotal(ticketPrices).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Przed (`WebShop.ts`):**

```typescript
export class WebShop {
  private static readonly GROUP_SIZE = 10;
  private static readonly GROUP_DISCOUNT = new Decimal('0.10');
  private static readonly FEE = new Decimal('2.00');

  total(ticketPrices: readonly Decimal[]): Decimal {
    let tickets = new Decimal(0);
    for (const price of ticketPrices) {
      tickets = tickets.plus(price);
    }
    if (ticketPrices.length >= WebShop.GROUP_SIZE) {
      const discount = tickets.times(WebShop.GROUP_DISCOUNT).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
      tickets = tickets.minus(discount);
    }
    const fees = WebShop.FEE.times(ticketPrices.length);
    return tickets.plus(fees).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Po (`WebShop.ts`):**

```typescript
export class WebShop {
  private static readonly FEE = new Decimal('2.00');

  total(ticketPrices: readonly Decimal[]): Decimal {
    const fees = WebShop.FEE.times(ticketPrices.length);
    return GroupDiscount.ticketsTotal(ticketPrices).plus(fees).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
  }
}
```

**Po (`GroupDiscount.ts`, nowa klasa):**

```typescript
export class GroupDiscount {
  private static readonly GROUP_SIZE = 10;
  private static readonly GROUP_DISCOUNT = new Decimal('0.10');

  private constructor() {}

  static ticketsTotal(ticketPrices: readonly Decimal[]): Decimal {
    let tickets = new Decimal(0);
    for (const price of ticketPrices) {
      tickets = tickets.plus(price);
    }
    if (ticketPrices.length >= GroupDiscount.GROUP_SIZE) {
      const discount = tickets.times(GroupDiscount.GROUP_DISCOUNT).toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
      tickets = tickets.minus(discount);
    }
    return tickets;
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** wspólna reguła ma jednego właściciela, a różnica (opłata online) zostaje jawna w `WebShop`. Przełączaj po jednej ścieżce: najpierw kasa, test, potem sklep.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s04 2 3`

### Rozwiązanie i uzasadnienie

`step3/GroupDiscount`: reguła 10+/-10%/HALF_UP w jednym miejscu. Sekwencja ze slajdu zachowana: scharakteryzuj obie wersje osobno, porównaj brzegi, ujednolić, zdecyduj o różnicy, wydziel, przełącz po jednej ścieżce.

### Pułapki

- Wydzielenie wspólnej metody z parametrem `rounding: Decimal.Rounding` "żeby nic nie zmieniać" - flaga utrwala przypadkową różnicę.
- Sklejanie podobnego tekstu, który jest inną wiedzą (np. opłata online wygląda jak rabat, ale ma innego właściciela).
- Test tylko na "ładnych" kwotach (250.00) - różnica w zaokrągleniu przechodzi niezauważona.
- `toDecimalPlaces(2)` bez trybu zaokrąglenia - użyje globalnego `Decimal.rounding`, który ktoś inny może zmienić przez `Decimal.set(...)`.

### Pytanie do sali

Kto w Waszej firmie może zdecydować, że HALF_EVEN w sklepie był błędem, a nie wymaganiem?

## Scena s05. Break Method - repertuar dnia

**Temat ze slajdów:** 7.5. Podział długiej metody (Break Method)
**Katalog:** `typescript/src/workshop/m7/s05_breakmethod` · **Test:** `scripts/warsztat.sh --lang ts test m7/s05`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `RepertoireBuilder.build` miesza kontrolę wejścia, porządkowanie seansów i renderowanie tekstu w jednej metodzie. Serią zwykłych Extract Method dzielimy ją na `validateAndCopy`, `order` i `render`.

**Zasada:** Break Method to seria małych ekstrakcji, po której metoda opisuje algorytm na jednym poziomie abstrakcji - kryterium to nazwane, spójne kroki, a nie liczba wierszy. Zaczynamy od fragmentu z najmniejszą liczbą wejść i jednym wynikiem, przenosimy go dosłownie, a nazwę nadajemy po teście. Method Object jest potrzebny dopiero wtedy, gdy lokalny stan blokuje ekstrakcje.

**Efekt:** `build` ma trzy linie, a typ i komunikat wyjątku oraz nienaruszona lista klienta zostają bez zmian. Etapy nadal dzielą model `Screening`, więc gdyby potrzebne były osobne modele danych, następnym ruchem byłby Split Phase.

**Różnica względem Javy:** `Comparator.comparing(start).thenComparing(title)` to komparator `(a, b) => a.start.compareTo(b.start) || compareText(a.title, b.title)`, gdzie `compareText` porównuje jednostki kodu niezależnie od locale (jak `String.compareTo`, a nie `localeCompare`). `StringBuilder` to konkatenacja łańcucha. Wejście jest typowane jako `readonly (Screening | null)[]`, bo test podaje `null` w środku listy, a w oczekiwanym tekście stoi `IllegalArgumentError:`.

### Co widzimy

`RepertoireBuilder.build` miesza trzy poziomy abstrakcji: kontrolę wejścia (`null` w liście), porządkowanie (odwołane seanse, sortowanie po godzinie i tytule) i renderowanie tekstu. Test obserwuje tekst albo wyjątek (typ i komunikat) oraz to, czy lista klienta pozostała nietknięta.

```typescript
const active: Screening[] = [];
for (const screening of copy) { if (!screening.cancelled) { active.push(screening); } }
active.sort((a, b) => a.start.compareTo(b.start) || compareText(a.title, b.title));
let text = 'REPERTUAR\n';
```

### Krok 1: Extract Method - fragment z jednym wejściem i jednym wynikiem

**Zmiany:**

1. Pierwszą pętlę z `RepertoireBuilder.build`, razem z deklaracją listy `copy`, wydzielamy do prywatnej metody `validateAndCopy(screenings)` (Extract to method in class, ⌃⇧R). Fragment ma jedno wejście i jeden wynik, więc to najbezpieczniejszy początek.
2. Kod pętli przenosimy dosłownie, razem z typem i komunikatem wyjątku dla `null`.
3. W `build` zostaje jedna linia, która przypisuje wynik do zmiennej `copy`.

**Przed (`RepertoireBuilder.ts`):**

```typescript
build(screenings: readonly (Screening | null)[]): string {
  const copy: Screening[] = [];
  for (const screening of screenings) {
    if (screening === null) {
      throw new IllegalArgumentError('screening must not be null');
    }
    copy.push(screening);
  }
  const active: Screening[] = [];
  for (const screening of copy) {
    if (!screening.cancelled) {
      active.push(screening);
    }
  }
  active.sort((a, b) => a.start.compareTo(b.start) || compareText(a.title, b.title));
  let text = 'REPERTUAR\n';
  for (const screening of active) {
    text += `${screening.start.toString()} ${screening.title}`
      + ` (${screening.format}), sala ${screening.hall}\n`;
  }
  if (active.length === 0) {
    text += 'brak seansow\n';
  }
  return text;
}
```

**Po (`RepertoireBuilder.ts`):**

```typescript
build(screenings: readonly (Screening | null)[]): string {
  const copy = this.validateAndCopy(screenings);
  const active: Screening[] = [];
  for (const screening of copy) {
    if (!screening.cancelled) {
      active.push(screening);
    }
  }
  active.sort((a, b) => a.start.compareTo(b.start) || compareText(a.title, b.title));
  let text = 'REPERTUAR\n';
  for (const screening of active) {
    text += `${screening.start.toString()} ${screening.title}`
      + ` (${screening.format}), sala ${screening.hall}\n`;
  }
  if (active.length === 0) {
    text += 'brak seansow\n';
  }
  return text;
}

private validateAndCopy(screenings: readonly (Screening | null)[]): Screening[] {
  const copy: Screening[] = [];
  for (const screening of screenings) {
    if (screening === null) {
      throw new IllegalArgumentError('screening must not be null');
    }
    copy.push(screening);
  }
  return copy;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s05` - 12 testów zielonych, w tym wyjątek dla `null`.
**Co powiedzieć:** zaczynamy od fragmentu z najmniejszą liczbą zależności i przenosimy go dosłownie. Nad ostateczną nazwą zastanawiamy się dopiero po zielonym teście.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s05 0 1`

### Krok 2: Extract Method - porządkowanie

**Zmiany:**

1. Filtrowanie odwołanych seansów i sortowanie wydzielamy z `build` do prywatnej metody `order(screenings)` (Extract to method in class, ⌃⇧R). To drugi etap: porządkowanie.
2. `order` buduje nową listę `active` i sortuje właśnie ją, więc lista przekazana przez klienta pozostaje nietknięta.
3. W `build` zostaje wywołanie `order(copy)` i budowanie tekstu.

**Przed (`RepertoireBuilder.ts`):**

```typescript
build(screenings: readonly (Screening | null)[]): string {
  const copy = this.validateAndCopy(screenings);
  const active: Screening[] = [];
  for (const screening of copy) {
    if (!screening.cancelled) {
      active.push(screening);
    }
  }
  active.sort((a, b) => a.start.compareTo(b.start) || compareText(a.title, b.title));
  let text = 'REPERTUAR\n';
  for (const screening of active) {
    text += `${screening.start.toString()} ${screening.title}`
      + ` (${screening.format}), sala ${screening.hall}\n`;
  }
  if (active.length === 0) {
    text += 'brak seansow\n';
  }
  return text;
}
```

**Po (`RepertoireBuilder.ts`):**

```typescript
build(screenings: readonly (Screening | null)[]): string {
  const copy = this.validateAndCopy(screenings);
  const active = this.order(copy);
  let text = 'REPERTUAR\n';
  for (const screening of active) {
    text += `${screening.start.toString()} ${screening.title}`
      + ` (${screening.format}), sala ${screening.hall}\n`;
  }
  if (active.length === 0) {
    text += 'brak seansow\n';
  }
  return text;
}

private order(screenings: readonly Screening[]): Screening[] {
  const active: Screening[] = [];
  for (const screening of screenings) {
    if (!screening.cancelled) {
      active.push(screening);
    }
  }
  active.sort((a, b) => a.start.compareTo(b.start) || compareText(a.title, b.title));
  return active;
}
```

(metoda `validateAndCopy` bez zmian)

**Uruchom:** test zielony - "wejscie bez zmian: true".
**Co powiedzieć:** sortujemy kopię. Gdyby ktoś "uprościł" to do `screenings.sort(...)` (albo `filter` i `sort` na wejściu przekazanym przez referencję), lista klienta zostałaby przestawiona - test to wykryje. Nowsze `toSorted()` zwraca kopię, `sort()` sortuje w miejscu.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s05 1 2`

### Krok 3: Extract Method - renderowanie i Inline Variable

**Zmiany:**

1. Budowanie tekstu repertuaru wydzielamy z `build` do prywatnej metody `render(screenings)` (Extract to method in class, ⌃⇧R). To trzeci etap: renderowanie.
2. Zmienne w `build` dostają nazwy mówiące o stanie danych: `copy` staje się `validated`, a `active` staje się `ordered` (Rename Symbol, F2).
3. `build` ma teraz trzy linie i zwraca od razu wynik `render(ordered)`, bez zmiennej na tekst.

**Przed (`RepertoireBuilder.ts`):**

```typescript
build(screenings: readonly (Screening | null)[]): string {
  const copy = this.validateAndCopy(screenings);
  const active = this.order(copy);
  let text = 'REPERTUAR\n';
  for (const screening of active) {
    text += `${screening.start.toString()} ${screening.title}`
      + ` (${screening.format}), sala ${screening.hall}\n`;
  }
  if (active.length === 0) {
    text += 'brak seansow\n';
  }
  return text;
}
```

**Po (`RepertoireBuilder.ts`):**

```typescript
build(screenings: readonly (Screening | null)[]): string {
  const validated = this.validateAndCopy(screenings);
  const ordered = this.order(validated);
  return this.render(ordered);
}

private render(screenings: readonly Screening[]): string {
  let text = 'REPERTUAR\n';
  for (const screening of screenings) {
    text += `${screening.start.toString()} ${screening.title}`
      + ` (${screening.format}), sala ${screening.hall}\n`;
  }
  if (screenings.length === 0) {
    text += 'brak seansow\n';
  }
  return text;
}
```

(metody `validateAndCopy` i `order` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** metoda opisuje algorytm na jednym poziomie abstrakcji. Dane łatwo przechodzą między krokami (lista, lista, tekst), więc Method Object ze sceny s02 byłby tu przerostem formy.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s05 2 3`

### Rozwiązanie i uzasadnienie

`step3/RepertoireBuilder`: trzy etapy, każdy z jednym wejściem i jednym wyjściem. Gdyby etapy miały osobne modele danych (np. wiersz raportu zamiast `Screening`), następnym ruchem byłby Split Phase.

### Pułapki

- Ekstrakcja pętli z `return`/`break`/`continue` w środku bez sprawdzenia, dokąd skacze sterowanie.
- Zastąpienie `validateAndCopy` przez `[...screenings]` albo `screenings.filter((s) => s !== null)` - kopia nie rzuca w ogóle, a filtr po cichu gubi `null` zamiast zgłosić `IllegalArgumentError` (inny wynik, brak wyjątku).
- Sortowanie tablicy wejściowej zamiast kopii (aliasowanie) - `readonly` w typie parametru chroni tylko przed kompilatorem, nie przed rzutowaniem ani kodem JS.

### Pytanie do sali

Kiedy `order` i `render` zasługują na osobne klasy (albo moduły), a kiedy wystarczą prywatne metody?

## Scena s06. Introduce Parameter Object - termin seansu

**Temat ze slajdów:** 7.6. Obiekt parametrów (Introduce Parameter Object)
**Katalog:** `typescript/src/workshop/m7/s06_parameterobject` · **Test:** `scripts/warsztat.sh --lang ts test m7/s06`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Dwie metody `ScreeningPlanner` przyjmują tę samą czwórkę parametrów, która w domenie znaczy "termin seansu w sali". Nazywamy ją klasą `ScreeningSlot`, zostawiamy stare sygnatury na czas migracji, przenosimy do nowego typu opis, a na końcu walidację.

**Zasada:** Introduce Parameter Object zamienia grupę parametrów, które zawsze chodzą razem (data clump), w typ nazywający jedno pojęcie z domeny - typ ogranicza pomyłki kolejności i przyciąga zachowanie. To nie jest worek `Parameters` na długą listę argumentów. Walidacja w konstruktorze przesuwa moment błędu, więc jest osobnym krokiem.

**Efekt:** `ScreeningSlot` jest poprawny z definicji, a walidacja jest w jednym miejscu. Zachowanie świadomie się zmienia: zła sala rzuca wyjątek już przy tworzeniu obiektu, więc `describe` dla sali 12 przestaje zwracać tekst, a stare sygnatury trzeba jeszcze usunąć po migracji klientów.

**Różnica względem Javy:** rekord `ScreeningSlot` to klasa z polami `readonly`, a walidacja w kroku 3 siedzi w zwykłym konstruktorze (zamiast kompaktowego konstruktora rekordu). Przeciążenia `describe(String, LocalDate, int, String)` / `describe(ScreeningSlot)` (i tak samo `ticketPrice`) to w TypeScripcie sygnatury przeciążeń z jedną implementacją, która rozpoznaje wariant przez `typeof slotOrId === 'string'`. Stara sygnatura ma `/** @deprecated */` - VS Code przekreśla jej wywołania (odpowiednik `@Deprecated` i ostrzeżeń kompilatora), a kształt wywołań się nie zmienia. Pomocnicze funkcje testu są w module `S06Observations.ts`, bo używają ich oba pliki testów.

### Co widzimy

`ScreeningPlanner` ma dwie metody z tą samą czwórką parametrów: `screeningId, date, hall, format`. To pojęcie "termin seansu w sali", którego nikt nie nazwał. Walidacja sali i formatu siedzi tylko w `ticketPrice`, a `describe` przyjmuje wszystko.

```typescript
describe(screeningId: string, date: LocalDate, hall: number, format: string): string
ticketPrice(screeningId: string, _date: LocalDate, hall: number, format: string): Decimal
```

### Krok 1: Introduce Parameter Object (stan przejściowy, bez walidacji)

**Zmiany:**

1. Powstaje klasa `ScreeningSlot` z czterema danymi, które zawsze podróżują razem: `screeningId`, `date`, `hall`, `format`. Na razie niczego nie sprawdza.
2. `ScreeningPlanner` dostaje nowe sygnatury przeciążeń `describe(slot)` i `ticketPrice(slot)`. Robimy to ręcznie, bo Convert parameters to destructured object w VS Code tworzy tylko anonimowy typ i nie zostawia starej sygnatury.
3. Stare sygnatury z czterema parametrami oznaczamy jako przestarzałe (`@deprecated`). Jedna implementacja rozpoznaje je po `typeof slotOrId === 'string'`, składa `ScreeningSlot` i woła nowy wariant, więc klienci mogą migrować po jednym.
4. Walidacja sali i formatu zostaje w `ticketPrice`, dlatego zachowanie się nie zmienia.

**Przed (`ScreeningPlanner.ts`):**

```typescript
export class ScreeningPlanner {
  describe(screeningId: string, date: LocalDate, hall: number, format: string): string {
    return `${screeningId} ${date.toString()} sala ${hall} (${format})`;
  }

  ticketPrice(screeningId: string, _date: LocalDate, hall: number, format: string): Decimal {
    if (hall < 1 || hall > 8) {
      throw new IllegalArgumentError(`nie ma sali ${hall} (${screeningId})`);
    }
    switch (format) {
      case '2D': return new Decimal('25.00');
      case '3D': return new Decimal('32.00');
      case 'IMAX': return new Decimal('40.00');
      default: throw new IllegalArgumentError(`nieznany format ${format} (${screeningId})`);
    }
  }
}
```

**Po (`ScreeningSlot.ts`, nowa klasa):**

```typescript
export class ScreeningSlot {
  constructor(
    readonly screeningId: string,
    readonly date: LocalDate,
    readonly hall: number,
    readonly format: string,
  ) {}
}
```

**Po (`ScreeningPlanner.ts`):**

```typescript
export class ScreeningPlanner {
  describe(slot: ScreeningSlot): string;
  /** @deprecated użyj {@link ScreeningPlanner.describe} z ScreeningSlot */
  describe(screeningId: string, date: LocalDate, hall: number, format: string): string;
  describe(slotOrId: ScreeningSlot | string, date?: LocalDate, hall?: number, format?: string): string {
    if (typeof slotOrId === 'string') {
      return this.describe(new ScreeningSlot(slotOrId, date!, hall!, format!));
    }
    const slot = slotOrId;
    return `${slot.screeningId} ${slot.date.toString()} sala ${slot.hall}`
      + ` (${slot.format})`;
  }

  ticketPrice(slot: ScreeningSlot): Decimal;
  /** @deprecated użyj {@link ScreeningPlanner.ticketPrice} z ScreeningSlot */
  ticketPrice(screeningId: string, date: LocalDate, hall: number, format: string): Decimal;
  ticketPrice(slotOrId: ScreeningSlot | string, date?: LocalDate, hall?: number, format?: string): Decimal {
    if (typeof slotOrId === 'string') {
      return this.ticketPrice(new ScreeningSlot(slotOrId, date!, hall!, format!));
    }
    const slot = slotOrId;
    if (slot.hall < 1 || slot.hall > 8) {
      throw new IllegalArgumentError(
        `nie ma sali ${slot.hall} (${slot.screeningId})`);
    }
    switch (slot.format) {
      case '2D': return new Decimal('25.00');
      case '3D': return new Decimal('32.00');
      case 'IMAX': return new Decimal('40.00');
      default: throw new IllegalArgumentError(
        `nieznany format ${slot.format} (${slot.screeningId})`);
    }
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s06` - 24 testy zielone: nowe API i stare sygnatury dają te same wyniki.
**Co powiedzieć:** typ bez walidacji to celowy stan przejściowy - kontrole zostają tam, gdzie były. Stare sygnatury pozwalają migrować wywołania po jednym, a przekreślenia w edytorze pokazują, kto jeszcze ich używa.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s06 0 1`

### Krok 2: Move Method - typ przyciąga zachowanie

**Zmiany:**

1. Składanie opisu terminu przenosimy z `ScreeningPlanner.describe(ScreeningSlot)` do nowej metody `ScreeningSlot.label()` (ręcznie, bo VS Code nie przenosi metod między klasami). Metoda czyta teraz własne dane zamiast danych parametru `slot`.
2. `describe(ScreeningSlot)` w plannerze tylko deleguje do `slot.label()`, więc jego klienci nie widzą różnicy.

**Przed (`ScreeningPlanner.ts`):**

```typescript
describe(slotOrId: ScreeningSlot | string, date?: LocalDate, hall?: number, format?: string): string {
  if (typeof slotOrId === 'string') {
    return this.describe(new ScreeningSlot(slotOrId, date!, hall!, format!));
  }
  const slot = slotOrId;
  return `${slot.screeningId} ${slot.date.toString()} sala ${slot.hall}`
    + ` (${slot.format})`;
}
```

**Przed (`ScreeningSlot.ts`):**

```typescript
export class ScreeningSlot {
  constructor(
    readonly screeningId: string,
    readonly date: LocalDate,
    readonly hall: number,
    readonly format: string,
  ) {}
}
```

**Po (`ScreeningSlot.ts`):**

```typescript
export class ScreeningSlot {
  constructor(
    readonly screeningId: string,
    readonly date: LocalDate,
    readonly hall: number,
    readonly format: string,
  ) {}

  label(): string {
    return `${this.screeningId} ${this.date.toString()} sala ${this.hall} (${this.format})`;
  }
}
```

**Po (`ScreeningPlanner.ts`):**

```typescript
describe(slotOrId: ScreeningSlot | string, date?: LocalDate, hall?: number, format?: string): string {
  if (typeof slotOrId === 'string') {
    return this.describe(new ScreeningSlot(slotOrId, date!, hall!, format!));
  }
  const slot = slotOrId;
  return slot.label();
}
```

(sygnatury przeciążeń i `ticketPrice` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** po nazwaniu pojęcia pojawia się miejsce na zachowanie, które do niego należy.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s06 1 2`

### Krok 3: walidacja w konstruktorze (zmiana kontraktu)

**Zmiany:**

1. Sprawdzanie numeru sali i formatu przenosimy z `ScreeningPlanner.ticketPrice` do konstruktora klasy `ScreeningSlot`. Niepoprawny termin w ogóle nie powstanie, a komunikaty wyjątków zostają takie same.
2. Dozwolone formaty trafiają do statycznego zbioru `FORMATS` w `ScreeningSlot`.
3. Z `ticketPrice` znika kontrola sali i gałąź `default` z wyjątkiem. Ostatnia gałąź `switch` obsługuje teraz IMAX, bo inny format nie przejdzie przez konstruktor.
4. Wyjątek pojawia się wcześniej i także dla `describe`, więc to zmiana kontraktu, a nie refaktoryzacja.

**Przed (`ScreeningSlot.ts`):**

```typescript
export class ScreeningSlot {
  constructor(
    readonly screeningId: string,
    readonly date: LocalDate,
    readonly hall: number,
    readonly format: string,
  ) {}

  label(): string {
    return `${this.screeningId} ${this.date.toString()} sala ${this.hall} (${this.format})`;
  }
}
```

**Po (`ScreeningSlot.ts`):**

```typescript
export class ScreeningSlot {
  private static readonly FORMATS: ReadonlySet<string> = new Set(['2D', '3D', 'IMAX']);

  constructor(
    readonly screeningId: string,
    readonly date: LocalDate,
    readonly hall: number,
    readonly format: string,
  ) {
    if (hall < 1 || hall > 8) {
      throw new IllegalArgumentError(`nie ma sali ${hall} (${screeningId})`);
    }
    if (!ScreeningSlot.FORMATS.has(format)) {
      throw new IllegalArgumentError(`nieznany format ${format} (${screeningId})`);
    }
  }

  label(): string {
    return `${this.screeningId} ${this.date.toString()} sala ${this.hall} (${this.format})`;
  }
}
```

**Przed (`ScreeningPlanner.ts`):**

```typescript
ticketPrice(slotOrId: ScreeningSlot | string, date?: LocalDate, hall?: number, format?: string): Decimal {
  if (typeof slotOrId === 'string') {
    return this.ticketPrice(new ScreeningSlot(slotOrId, date!, hall!, format!));
  }
  const slot = slotOrId;
  if (slot.hall < 1 || slot.hall > 8) {
    throw new IllegalArgumentError(
      `nie ma sali ${slot.hall} (${slot.screeningId})`);
  }
  switch (slot.format) {
    case '2D': return new Decimal('25.00');
    case '3D': return new Decimal('32.00');
    case 'IMAX': return new Decimal('40.00');
    default: throw new IllegalArgumentError(
      `nieznany format ${slot.format} (${slot.screeningId})`);
  }
}
```

**Po (`ScreeningPlanner.ts`):**

```typescript
ticketPrice(slotOrId: ScreeningSlot | string, date?: LocalDate, hall?: number, format?: string): Decimal {
  if (typeof slotOrId === 'string') {
    return this.ticketPrice(new ScreeningSlot(slotOrId, date!, hall!, format!));
  }
  const slot = slotOrId;
  switch (slot.format) {
    case '2D': return new Decimal('25.00');
    case '3D': return new Decimal('32.00');
    default: return new Decimal('40.00');
  }
}
```

(sygnatury przeciążeń i `describe` bez zmian)

**Uruchom:** test zielony. `S06ValidationMomentTest` pokazuje różnicę: do kroku 2 `describe` dla sali 12 zwraca tekst, a `ticketPrice` rzuca. W kroku 3 wyjątek leci już przy `new ScreeningSlot(...)`.
**Co powiedzieć:** komunikat jest ten sam, ale wyjątek pojawia się w innym momencie. Klient, który logował opis przed wyceną, przestanie dostawać log. To zmiana kontraktu, dlatego robimy ją w osobnym kroku i osobnym commicie.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s06 2 3`

### Rozwiązanie i uzasadnienie

`step3/ScreeningSlot` jest poprawny z definicji, planner nie musi niczego sprawdzać. Stare sygnatury zostają do końca migracji klientów, potem usuwamy je ręcznie (Safe Delete w VS Code nie ma - Find All References ⇧⌥F12 na starej sygnaturze i `npm run typecheck` pokażą, czy ktoś jej jeszcze używa).

### Pułapki

- Walidacja w konstruktorze w tym samym kroku co wprowadzenie typu - nie wiadomo, który ruch zmienił zachowanie.
- Worek `Parameters` z flagami (albo anonimowy literał obiektu z Convert parameters to destructured object) zamiast pojęcia z domeny.
- `readonly` jest tylko płytkie i tylko w czasie kompilacji: pole tablicowe bez kopii defensywnej da się zmienić z zewnątrz. Kopia (`[...seats]`) albo `Object.freeze` zmienia semantykę aliasowania.
- Nazwy pól publicznego typu to API - zmiana nazwy łamie klientów i każdy `JSON.stringify`/`JSON.parse` na granicy.
- Obiekt zbudowany literałem `{ screeningId, date, hall, format }` pasuje strukturalnie do typu klasy bez pól prywatnych i omija walidację z konstruktora - dlatego po kroku 3 warto, żeby klasa miała coś nominalnego (np. pole `private`) albo fabrykę.

### Pytanie do sali

Czy `date` naprawdę należy do tego pojęcia, skoro `ticketPrice` jej nie używa?

## Scena s07. Remove Arrowhead Antipattern - bramka rezerwacji

**Temat ze slajdów:** 7.7. Spłaszczenie „strzałki” (Remove Arrowhead Antipattern)
**Katalog:** `typescript/src/workshop/m7/s07_arrowhead` · **Test:** `scripts/warsztat.sh --lang ts test m7/s07`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `BookingGate.book` ma pięć poziomów zagnieżdżenia, a główna ścieżka rezerwacji siedzi na dnie, pod którym jeszcze zapisuje się audyt. Najpierw wydzielamy decyzję do `decide`, żeby audyt został w jednym miejscu, a potem spłaszczamy warunki poziom po poziomie.

**Zasada:** Remove Arrowhead zamienia zagnieżdżone `if`/`else` na guard clauses, czyli wczesne wyjścia dla przypadków kończących przetwarzanie. Jest bezpieczne tylko przy zachowanym priorytecie warunków i wtedy, gdy wczesny `return` nie omija efektu na końcu metody, takiego jak log, zmiana stanu czy zwolnienie zasobu.

**Efekt:** `decide` to czysta funkcja z pięcioma guard clauses bez zmiennej `result`, a audyt nadal zapisuje się dla każdej ścieżki. Trzeba pilnować poprawnego zaprzeczenia warunków: `<=` odwraca się na `>`, a nie na `>=`.

### Co widzimy

`BookingGate.book` ma pięć poziomów zagnieżdżenia, a główna ścieżka (`BOOKED`) siedzi na samym dnie. Wynik zbiera zmienna `result`. Na końcu metoda zapisuje wpis do audytu - **dla każdej ścieżki**.

```typescript
if (attempt.screeningFound) {
  if (attempt.salesOpen) {
    if (!attempt.customerBlocked) {
      if (attempt.requestedSeats > 0) {
        if (attempt.requestedSeats <= attempt.freeSeats) {
...
this.auditLog.push(`${attempt.email} -> ${result}`);
return result;
```

Test to macierz gałęzi z kombinacjami sprawdzającymi priorytet (np. brak seansu i jednocześnie zamknięta sprzedaż) plus zawartość audytu.

### Krok 1: Extract Method - oddziel decyzję od efektu

**Zmiany:**

1. Cały blok zagnieżdżonych warunków z `BookingGate.book`, razem z deklaracją zmiennej `result`, wydzielamy do prywatnej metody `decide(attempt)` (Extract to method in class, ⌃⇧R). Metoda tylko wylicza decyzję i nie ma efektów ubocznych.
2. W `book` zostaje wywołanie `decide`, jeden wpis do audytu i zwrócenie wyniku. Wczesny `return` w `decide` nie będzie mógł ominąć audytu.
3. Samych warunków w tym kroku nie ruszamy.

**Przed (`BookingGate.ts`):**

```typescript
book(attempt: BookingAttempt): string {
  let result: string;
  if (attempt.screeningFound) {
    if (attempt.salesOpen) {
      if (!attempt.customerBlocked) {
        if (attempt.requestedSeats > 0) {
          if (attempt.requestedSeats <= attempt.freeSeats) {
            result = 'BOOKED';
          } else {
            result = 'SOLD_OUT';
          }
        } else {
          result = 'NO_SEATS_REQUESTED';
        }
      } else {
        result = 'CUSTOMER_BLOCKED';
      }
    } else {
      result = 'SALES_CLOSED';
    }
  } else {
    result = 'NO_SCREENING';
  }
  this.auditLog.push(`${attempt.email} -> ${result}`);
  return result;
}
```

**Po (`BookingGate.ts`):**

```typescript
book(attempt: BookingAttempt): string {
  const result = this.decide(attempt);
  this.auditLog.push(`${attempt.email} -> ${result}`);
  return result;
}

private decide(attempt: BookingAttempt): string {
  let result: string;
  if (attempt.screeningFound) {
    if (attempt.salesOpen) {
      if (!attempt.customerBlocked) {
        if (attempt.requestedSeats > 0) {
          if (attempt.requestedSeats <= attempt.freeSeats) {
            result = 'BOOKED';
          } else {
            result = 'SOLD_OUT';
          }
        } else {
          result = 'NO_SEATS_REQUESTED';
        }
      } else {
        result = 'CUSTOMER_BLOCKED';
      }
    } else {
      result = 'SALES_CLOSED';
    }
  } else {
    result = 'NO_SCREENING';
  }
  return result;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s07` - 28 testów zielonych.
**Co powiedzieć:** najpierw chronimy efekt uboczny. Gdybyśmy wstawili guard clauses od razu w `book`, każde wczesne `return` ominęłoby audyt - test pokazałby puste listy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s07 0 1`

### Krok 2: odwróć najbardziej zewnętrzny warunek

**Zmiany:**

1. W `decide` odwracamy najbardziej zewnętrzny warunek: `if (attempt.screeningFound)` staje się `if (!attempt.screeningFound)` (ręcznie, bo VS Code nie ma tej refaktoryzacji).
2. Gałąź dla braku seansu zwraca od razu `'NO_SCREENING'` zamiast przypisywać wynik do zmiennej. To pierwsza guard clause, czyli wczesne wyjście dla przypadku kończącego przetwarzanie.
3. Po wczesnym wyjściu `else` jest zbędne, więc pozostałe warunki przesuwają się o jeden poziom w lewo. Ich kolejność się nie zmienia.

**Przed (`BookingGate.ts`):**

```typescript
private decide(attempt: BookingAttempt): string {
  let result: string;
  if (attempt.screeningFound) {
    if (attempt.salesOpen) {
      if (!attempt.customerBlocked) {
        if (attempt.requestedSeats > 0) {
          if (attempt.requestedSeats <= attempt.freeSeats) {
            result = 'BOOKED';
          } else {
            result = 'SOLD_OUT';
          }
        } else {
          result = 'NO_SEATS_REQUESTED';
        }
      } else {
        result = 'CUSTOMER_BLOCKED';
      }
    } else {
      result = 'SALES_CLOSED';
    }
  } else {
    result = 'NO_SCREENING';
  }
  return result;
}
```

**Po (`BookingGate.ts`):**

```typescript
private decide(attempt: BookingAttempt): string {
  if (!attempt.screeningFound) {
    return 'NO_SCREENING';
  }
  let result: string;
  if (attempt.salesOpen) {
    if (!attempt.customerBlocked) {
      if (attempt.requestedSeats > 0) {
        if (attempt.requestedSeats <= attempt.freeSeats) {
          result = 'BOOKED';
        } else {
          result = 'SOLD_OUT';
        }
      } else {
        result = 'NO_SEATS_REQUESTED';
      }
    } else {
      result = 'CUSTOMER_BLOCKED';
    }
  } else {
    result = 'SALES_CLOSED';
  }
  return result;
}
```

(metoda `book` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** odwracamy jeden poziom naraz i po każdym uruchamiamy test. Kolejność warunków się nie zmienia - to ona definiuje priorytet błędów.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s07 1 2`

### Krok 3: spłaszcz pozostałe poziomy

**Zmiany:**

1. Ten sam ruch powtarzamy dla czterech kolejnych poziomów: zamknięta sprzedaż, zablokowany klient, brak żądanych miejsc, za mało wolnych miejsc. Każdy kończy się własnym `return`.
2. Warunki zapisujemy jako dokładne zaprzeczenia: `> 0` staje się `<= 0`, a `<=` przy wolnych miejscach staje się `>`.
3. Zmienna `result` nie jest już potrzebna i znika, a główna ścieżka to ostatnia linia metody: `return 'BOOKED'`.

**Przed (`BookingGate.ts`):**

```typescript
private decide(attempt: BookingAttempt): string {
  if (!attempt.screeningFound) {
    return 'NO_SCREENING';
  }
  let result: string;
  if (attempt.salesOpen) {
    if (!attempt.customerBlocked) {
      if (attempt.requestedSeats > 0) {
        if (attempt.requestedSeats <= attempt.freeSeats) {
          result = 'BOOKED';
        } else {
          result = 'SOLD_OUT';
        }
      } else {
        result = 'NO_SEATS_REQUESTED';
      }
    } else {
      result = 'CUSTOMER_BLOCKED';
    }
  } else {
    result = 'SALES_CLOSED';
  }
  return result;
}
```

**Po (`BookingGate.ts`):**

```typescript
private decide(attempt: BookingAttempt): string {
  if (!attempt.screeningFound) {
    return 'NO_SCREENING';
  }
  if (!attempt.salesOpen) {
    return 'SALES_CLOSED';
  }
  if (attempt.customerBlocked) {
    return 'CUSTOMER_BLOCKED';
  }
  if (attempt.requestedSeats <= 0) {
    return 'NO_SEATS_REQUESTED';
  }
  if (attempt.requestedSeats > attempt.freeSeats) {
    return 'SOLD_OUT';
  }
  return 'BOOKED';
}
```

(metoda `book` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** zaprzeczenie `requestedSeats <= freeSeats` to `>`, nie `>=` - przypadek "dokładnie tyle wolnych" w teście tego pilnuje.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s07 2 3`

### Rozwiązanie i uzasadnienie

`step3/BookingGate`: czysta funkcja decyzji z guard clauses i jedno miejsce efektu ubocznego. Priorytet warunków identyczny jak w start.

### Pułapki

- Guard clause w metodzie z efektem na końcu (audyt, log, zwolnienie zasobu) - wczesny `return` go omija. Zasoby: `try/finally` albo deklaracja `using`.
- Przestawienie warunków "od najczęstszego" - zmienia priorytet błędów.
- Błędne zaprzeczenie przy odwracaniu (`<=` na `>=`). W JavaScripcie dochodzi `NaN`: `!(a <= b)` nie jest tym samym co `a > b`, gdy któraś liczba to `NaN` - obie wersje dają wtedy `false`.

### Pytanie do sali

Gdyby `customerBlocked` był getterem robiącym zapytanie do bazy (albo zwracał `Promise`), czy wolno przenieść go na początek?

## Scena s08. Introduce Design by Contract Checks - pula miejsc

**Temat ze slajdów:** 7.8. Kontrole kontraktu (Introduce Design by Contract Checks)
**Katalog:** `typescript/src/workshop/m7/s08_designbycontract` · **Test:** `scripts/warsztat.sh --lang ts test m7/s08`
**Czas:** ~10 min

### W skrócie

**Co robimy:** `SeatPool` przyjmuje każde wywołanie, więc `reserve(-2)` po cichu dodaje miejsca, a nadmiarowe `release` daje więcej wolnych miejsc, niż ma sala. Dodajemy jawne warunki wstępne przez `Contracts.require`, a potem warunki końcowe i niezmiennik.

**Zasada:** Design by Contract rozróżnia warunek wstępny (obowiązek klienta), warunek końcowy (gwarancję operacji) i niezmiennik (właściwość prawdziwą między operacjami). Kontrole piszemy jawnie, a nie przez `console.assert`, który tylko wypisuje komunikat, i stawiamy je przed pierwszą mutacją. Odpowiedź `false` przy braku miejsc to poprawny wynik, a nie naruszenie kontraktu.

**Efekt:** Zachowanie świadomie się zmienia dla niepoprawnych wejść: zamiast psuć stan, `SeatPool` rzuca wyjątek i zostaje nietknięty, więc krok 1 nie jest refaktoryzacją. Dla poprawnych wywołań nic się nie zmienia, a warunki końcowe i niezmiennik chronią przyszłe zmiany.

**Różnica względem Javy:** w Javie argumentem przeciw `assert` jest to, że działa tylko z `-ea`. W TypeScripcie odpowiednikiem jest `console.assert`, który przy fałszywym warunku tylko wypisuje komunikat i nie przerywa działania - komentarz w `Contracts` porównuje jawne kontrole właśnie z nim. `Contracts.require` rzuca `IllegalArgumentError`, `Contracts.ensure` - `IllegalStateError` (klasy z `src/shared/errors.ts`), więc w oczekiwanych tekstach jest `IllegalArgumentError:`. Pola `remaining`/`capacity` mają w klasie nazwy `remainingSeats`/`seatCapacity`, bo metody `remaining()` i `capacity()` zostają.

### Co widzimy

`SeatPool` pilnuje liczby wolnych miejsc seansu. Nie ma żadnych kontraktów: `reserve(-2)` po cichu dodaje dwa miejsca, a `release(15)` po rezerwacji 10 daje 105 wolnych w sali na 100. Test `startSilentlyCorruptsStateForInvalidInput` dokumentuje te niemożliwe stany.

```typescript
reserve(seats: number): boolean {
  if (seats > this.remainingSeats) {
    return false;
  }
  this.remainingSeats = this.remainingSeats - seats;
  return true;
}
```

Uwaga: `false` przy braku miejsc to **poprawna, udokumentowana odpowiedź**, nie naruszenie kontraktu.

### Krok 1: warunki wstępne (to nie jest refaktoryzacja)

**Zmiany:**

1. Powstaje klasa `Contracts` z dwiema metodami statycznymi: `require` sprawdza obowiązek klienta i rzuca `IllegalArgumentError`, a `ensure` sprawdza gwarancję operacji i rzuca `IllegalStateError`. W tym kroku używamy tylko `require`.
2. Konstruktor `SeatPool` wymaga dodatniej pojemności, a `reserve` i `release` wymagają dodatniej liczby miejsc.
3. `release` dodatkowo nie pozwala zwolnić więcej miejsc, niż zarezerwowano.
4. Wszystkie kontrole stoją przed pierwszą zmianą stanu, więc odrzucone wywołanie zostawia obiekt nietknięty. Odpowiedź `false` przy braku miejsc zostaje bez zmian.

**Przed (`SeatPool.ts`):**

```typescript
constructor(capacity: number) {
  this.seatCapacity = capacity;
  this.remainingSeats = capacity;
}

/** Zwraca false, gdy wolnych miejsc jest za mało - to poprawna, udokumentowana odpowiedź. */
reserve(seats: number): boolean {
  if (seats > this.remainingSeats) {
    return false;
  }
  this.remainingSeats = this.remainingSeats - seats;
  return true;
}

release(seats: number): void {
  this.remainingSeats = this.remainingSeats + seats;
}
```

**Po (`Contracts.ts`, nowa klasa):**

```typescript
export class Contracts {
  private constructor() {}

  static require(condition: boolean, message: string): void {
    if (!condition) {
      throw new IllegalArgumentError(message);
    }
  }

  static ensure(condition: boolean, message: string): void {
    if (!condition) {
      throw new IllegalStateError(message);
    }
  }
}
```

**Po (`SeatPool.ts`):**

```typescript
constructor(capacity: number) {
  Contracts.require(capacity > 0, 'capacity must be positive');
  this.seatCapacity = capacity;
  this.remainingSeats = capacity;
}

reserve(seats: number): boolean {
  Contracts.require(seats > 0, 'seats must be positive');
  if (seats > this.remainingSeats) {
    return false;
  }
  this.remainingSeats = this.remainingSeats - seats;
  return true;
}

release(seats: number): void {
  Contracts.require(seats > 0, 'seats must be positive');
  Contracts.require(seats <= this.seatCapacity - this.remainingSeats, 'cannot release more seats than reserved');
  this.remainingSeats = this.remainingSeats + seats;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s08` - 11 testów zielonych: poprawne użycia bez zmian, niepoprawne rzucają wyjątek i nie zmieniają stanu ("zostalo 100", "zostalo 90").
**Co powiedzieć:** dla niepoprawnych wejść zachowanie się zmieniło - dlatego test ma dla nich osobne oczekiwania. Nie zamieniamy `false` na wyjątek: to zmieniłoby kontrakt także dla poprawnych klientów.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s08 0 1`

### Krok 2: warunki końcowe i niezmiennik

**Zmiany:**

1. Powstaje prywatna metoda `checkInvariant(candidate)`, która pilnuje niezmiennika: liczba wolnych miejsc mieści się między 0 a pojemnością sali.
2. W `reserve` i `release` zapamiętujemy poprzednią wartość w `previous`, a nową liczymy w `next`. Niezmiennik sprawdzamy dla `next`, zanim przypiszemy ją do pola, więc naruszenie nie zepsuje stanu.
3. Po przypisaniu `Contracts.ensure` potwierdza warunek końcowy, czyli zmianę dokładnie o `seats` miejsc.
4. Konstruktor także kończy się sprawdzeniem niezmiennika. Wszystkie te zmiany robimy ręcznie.

**Przed (`SeatPool.ts`):**

```typescript
constructor(capacity: number) {
  Contracts.require(capacity > 0, 'capacity must be positive');
  this.seatCapacity = capacity;
  this.remainingSeats = capacity;
}

reserve(seats: number): boolean {
  Contracts.require(seats > 0, 'seats must be positive');
  if (seats > this.remainingSeats) {
    return false;
  }
  this.remainingSeats = this.remainingSeats - seats;
  return true;
}

release(seats: number): void {
  Contracts.require(seats > 0, 'seats must be positive');
  Contracts.require(seats <= this.seatCapacity - this.remainingSeats, 'cannot release more seats than reserved');
  this.remainingSeats = this.remainingSeats + seats;
}
```

**Po (`SeatPool.ts`):**

```typescript
constructor(capacity: number) {
  Contracts.require(capacity > 0, 'capacity must be positive');
  this.seatCapacity = capacity;
  this.remainingSeats = capacity;
  this.checkInvariant(this.remainingSeats);
}

reserve(seats: number): boolean {
  Contracts.require(seats > 0, 'seats must be positive');
  if (seats > this.remainingSeats) {
    return false;
  }
  const previous = this.remainingSeats;
  const next = previous - seats;
  this.checkInvariant(next);
  this.remainingSeats = next;
  Contracts.ensure(this.remainingSeats === previous - seats, 'reserve must reduce remaining by seats');
  return true;
}

release(seats: number): void {
  Contracts.require(seats > 0, 'seats must be positive');
  Contracts.require(seats <= this.seatCapacity - this.remainingSeats, 'cannot release more seats than reserved');
  const previous = this.remainingSeats;
  const next = previous + seats;
  this.checkInvariant(next);
  this.remainingSeats = next;
  Contracts.ensure(this.remainingSeats === previous + seats, 'release must increase remaining by seats');
}

private checkInvariant(candidate: number): void {
  Contracts.ensure(candidate >= 0 && candidate <= this.seatCapacity,
    `remaining must stay within 0..${this.seatCapacity}`);
}
```

(klasa `Contracts` i odczyty `remaining` oraz `capacity` bez zmian)

**Uruchom:** test zielony - dla poprawnych wejść nic się nie zmienia.
**Co powiedzieć:** przy obecnym kodzie te kontrole nie mogą się nie udać. Chronią przyszłe zmiany: ktoś dopisze rabat "2 za 1" i niezmiennik złapie błąd, zanim stan się zepsuje.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s08 1 2`

### Rozwiązanie i uzasadnienie

`step2/SeatPool`: `require` przed mutacją, niezmiennik sprawdzany dla kandydata przed przypisaniem, `ensure` po operacji. Jawne kontrole zamiast `console.assert`.

### Pułapki

- `console.assert(seats > 0)` - przy fałszywym warunku tylko wypisuje komunikat i metoda działa dalej. Test zielony, produkcja bez ochrony. (`assert` z `node:assert` rzuca zawsze, ale nie działa w przeglądarce i bywa wycinany przez bundlery jako kod deweloperski.)
- Kontrola po mutacji - wyjątek leci, ale stan już jest zepsuty.
- Zamiana historycznego `IllegalArgumentError` na własny błąd "przy okazji" - klienci mogą go rozpoznawać przez `instanceof`.
- `number` to nie `int`: `reserve(2.5)` i `reserve(NaN)` - `NaN > 0` jest `false`, więc warunek wstępny go odrzuci, ale `2.5` przejdzie. Jeśli kontrakt mówi o liczbie całkowitej, warunek musi to powiedzieć (`Number.isInteger(seats)`).
- Podklasa wzmacniająca warunek wstępny (np. "maks. 6 miejsc naraz") łamie LSP.

### Pytanie do sali

Czy "nie więcej miejsc, niż zostało" to warunek wstępny, czy zwykła odpowiedź `false`? Kto o tym decyduje?

## Scena s09. Remove Double Negative - wstęp do strefy VIP

**Temat ze slajdów:** 7.9. Usunięcie podwójnego zaprzeczenia (Remove Double Negative)
**Katalog:** `typescript/src/workshop/m7/s09_doublenegative` · **Test:** `scripts/warsztat.sh --lang ts test m7/s09`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `LoungeAccess` sprawdza `!customer.notVip` i `!voucher.isNotExpired(today)`, więc każdy warunek trzeba odwracać w głowie. Dodajemy pozytywne predykaty delegujące, migrujemy użycia po jednym i na końcu odwracamy delegację, zmieniając pole `Customer` na `vip`.

**Zasada:** Remove Double Negative zastępuje negatywną nazwę pozytywną, która musi być dokładnym logicznym dopełnieniem starej, także na granicy i dla `null`/`undefined`. Bezpieczna sekwencja to predykat pozytywny delegujący, migracja po jednym użyciu i odwrócenie delegacji. Negatywna nazwa w bazie, JSON-ie czy konfiguracji wymaga osobnej migracji granicy.

**Efekt:** Warunki czytają się wprost: `customer.vip` i `voucher.isExpired(today)`. Kosztem jest zmiana pola konstruktora `Customer` - każdy, kto go tworzy, musi odwrócić wartość, co widać w adapterze testu.

**Różnica względem Javy:** komponent rekordu `notVip()` to pole `readonly notVip`. Pozytywny predykat `vip` w krokach 1-2 jest getterem (`get vip()`), żeby w kroku 3 pole `vip` mogło go zastąpić bez zmiany wywołań w `LoungeAccess` - w Javie akcesor rekordu też jest metodą `vip()`, więc `LoungeAccess` w krokach 2 i 3 jest identyczny w obu językach.

### Co widzimy

`LoungeAccess` decyduje, czy klient wejdzie do strefy VIP. `Customer` ma pole `notVip`, a `Voucher` predykat `isNotExpired`. Każdy warunek trzeba odwracać w głowie.

```typescript
if (!customer.notVip) {
  return true;
}
...
if (!voucher.isNotExpired(today)) {
  return false;
}
```

### Krok 1: pozytywne predykaty delegujące

**Zmiany:**

1. Klasa `Customer` dostaje getter `vip`, który zwraca `!this.notVip`. Pozytywna nazwa jest dokładnym dopełnieniem starej.
2. `Voucher` dostaje metodę `isExpired(today)`, która zwraca zaprzeczenie `isNotExpired(today)`.
3. `LoungeAccess` nadal używa starych nazw. Na razie tylko dodajemy nowe predykaty, które delegują do starych.

**Przed (`Customer.ts`):**

```typescript
export class Customer {
  constructor(readonly email: string, readonly notVip: boolean) {}
}
```

**Po (`Customer.ts`):**

```typescript
export class Customer {
  constructor(readonly email: string, readonly notVip: boolean) {}

  get vip(): boolean {
    return !this.notVip;
  }
}
```

**Przed (`Voucher.ts`):**

```typescript
export class Voucher {
  constructor(readonly code: string, readonly validUntil: LocalDate) {}

  isNotExpired(today: LocalDate): boolean {
    return !today.isAfter(this.validUntil);
  }
}
```

**Po (`Voucher.ts`):**

```typescript
export class Voucher {
  constructor(readonly code: string, readonly validUntil: LocalDate) {}

  isNotExpired(today: LocalDate): boolean {
    return !today.isAfter(this.validUntil);
  }

  isExpired(today: LocalDate): boolean {
    return !this.isNotExpired(today);
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s09` - 20 testów zielonych.
**Co powiedzieć:** pozytywna nazwa musi być dokładnym dopełnieniem starej. Voucher jest ważny do podanego dnia włącznie i test ma osobny przypadek dla tej granicy.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s09 0 1`

### Krok 2: migracja użyć po jednym

**Zmiany:**

1. W `LoungeAccess.canEnter` warunek `!customer.notVip` zamieniamy na `customer.vip`.
2. W tej samej metodzie `!voucher.isNotExpired(today)` zamieniamy na `voucher.isExpired(today)`.
3. W `LoungeAccess.badge` robimy taką samą zamianę dla klienta VIP. Każde użycie zmieniamy osobno i po każdym uruchamiamy test.

**Przed (`LoungeAccess.ts`):**

```typescript
export class LoungeAccess {
  canEnter(customer: Customer, voucher: Voucher | null, today: LocalDate): boolean {
    if (!customer.notVip) {
      return true;
    }
    if (voucher === null) {
      return false;
    }
    if (!voucher.isNotExpired(today)) {
      return false;
    }
    return true;
  }

  badge(customer: Customer): string {
    return !customer.notVip ? 'VIP' : 'STANDARD';
  }
}
```

**Po (`LoungeAccess.ts`):**

```typescript
export class LoungeAccess {
  canEnter(customer: Customer, voucher: Voucher | null, today: LocalDate): boolean {
    if (customer.vip) {
      return true;
    }
    if (voucher === null) {
      return false;
    }
    if (voucher.isExpired(today)) {
      return false;
    }
    return true;
  }

  badge(customer: Customer): string {
    return customer.vip ? 'VIP' : 'STANDARD';
  }
}
```

(`Customer` i `Voucher` bez zmian)

**Uruchom:** test zielony.
**Co powiedzieć:** to mechaniczna zamiana `!negatyw` na `pozytyw`, więc nie wymyślamy logiki od nowa.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s09 1 2`

### Krok 3: odwrócenie delegacji

**Zmiany:**

1. W `Voucher` regułę z `isNotExpired` wstawiamy do `isExpired` (ręcznie, bo VS Code nie ma Inline Method) i skracamy podwójne zaprzeczenie. Metoda `isNotExpired` znika, bo nikt jej już nie używa.
2. W `Customer` pole konstruktora `notVip` zmieniamy na `vip`, a getter `vip` znika, bo zastępuje go pole.
3. Wszyscy, którzy tworzą `Customer`, muszą odwrócić przekazywaną wartość. Robimy to ręcznie, bo Rename Symbol (F2) zmienia tylko nazwę, a nie znaczenie.
4. `LoungeAccess` nie wymaga zmian, bo już w kroku 2 przeszedł na pozytywne nazwy.

**Przed (`Voucher.ts`):**

```typescript
export class Voucher {
  constructor(readonly code: string, readonly validUntil: LocalDate) {}

  isNotExpired(today: LocalDate): boolean {
    return !today.isAfter(this.validUntil);
  }

  isExpired(today: LocalDate): boolean {
    return !this.isNotExpired(today);
  }
}
```

**Po (`Voucher.ts`):**

```typescript
export class Voucher {
  constructor(readonly code: string, readonly validUntil: LocalDate) {}

  isExpired(today: LocalDate): boolean {
    return today.isAfter(this.validUntil);
  }
}
```

**Przed (`Customer.ts`):**

```typescript
export class Customer {
  constructor(readonly email: string, readonly notVip: boolean) {}

  get vip(): boolean {
    return !this.notVip;
  }
}
```

**Po (`Customer.ts`):**

```typescript
export class Customer {
  constructor(readonly email: string, readonly vip: boolean) {}
}
```

**Uruchom:** test zielony. Zwróć uwagę na adapter w teście: dla `step3` tworzy `new Customer('anna@kino.pl', !v.notVip)`.
**Co powiedzieć:** to jest migracja granicy. Gdyby obiekt trafiał do JSON-a albo bazy, pole `notVip` w danych trzeba by migrować osobno.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s09 2 3`

### Rozwiązanie i uzasadnienie

`step3`: `customer.vip` i `voucher.isExpired(today)`. Sekwencja ze slajdu: predykat pozytywny delegujący, migracja po jednym użyciu, odwrócenie delegacji.

### Pułapki

- Pole opcjonalne nie jest dwustanowe: dla `notVip?: boolean` wartość `undefined` daje `!undefined === true`, czyli klient bez danych staje się VIP-em, a `notVip !== true` daje to samo innym zapisem. Pozytywna wersja musi zachować, co znaczy brak wartości (`undefined`, `null` z JSON-a).
- F2 (Rename Symbol) na parametrze konstruktora `notVip` bez odwrócenia wartości - kompiluje się, a znaczenie jest odwrotne. To samo dotyczy argumentów pozycyjnych `boolean` w wywołaniach `new Customer(...)`.
- "Dopełnienie" z przesuniętą granicą (`isBefore` zamiast `!isAfter`).

### Pytanie do sali

Gdzie w Waszym kodzie negatywna nazwa żyje w kolumnie bazy, w polu JSON albo w pliku konfiguracyjnym?

## Scena s10. Remove Boolean Method Parameters - migracja API

**Temat ze slajdów:** 7.11. Koniec z flagami w parametrach (Remove Boolean Method Parameters)
**Katalog:** `typescript/src/workshop/m7/s10_booleanparameter` · **Test:** `scripts/warsztat.sh --lang ts test m7/s10`
**Czas:** ~12 min

### W skrócie

**Co robimy:** `TicketService.book` ma dwie flagi, więc wywołanie `book(..., true, false)` nic nie mówi bez zaglądania do sygnatury. Kanał zamieniamy na jawne metody `bookOnline` i `bookAtBoxOffice`, okulary na enum `Glasses`, migrujemy klientów po jednym i dopiero na końcu usuwamy starą metodę.

**Zasada:** Remove Boolean Method Parameters zastępuje literał `true`/`false`, który steruje zachowaniem, jawną metodą albo typem. Nie każdy `boolean` jest flagą: dana z formularza zostaje daną, a przy wielu flagach zamiast metody na każdą kombinację robimy przegląd odpowiedzialności i obiekt polityki. Stara metoda zostaje jako `@deprecated` i delegująca do końca migracji, bo jej usunięcie łamie klientów, których kompilator projektu nie widzi.

**Efekt:** Wywołania w `MobileApp` i `BoxOfficeTerminal` czytają się bez sygnatury, a przekreślenia `@deprecated` znikają. Usunięcie starej metody w bibliotece publicznej to zmiana łamiąca zgodność, więc wymaga jawnego kryterium końca migracji.

**Różnica względem Javy (zgodność binarna):** w TypeScripcie nie ma zgodności binarnej w sensie JVM (plik `.class` z zapisaną sygnaturą metody), ale jest jej odpowiednik: kod JS skompilowany wcześniej (inny pakiet npm, gotowy bundle) nie przechodzi już przez sprawdzanie typów i woła API po nazwie i pozycji argumentów. Usunięcie `book(..., boolean, boolean)` w kroku 4 daje klientom TS błąd kompilacji, a skompilowanemu JS dopiero `TypeError: ... book is not a function` w czasie działania. Pokazuje to dodatkowy test tylko w TS, `precompiledJsClientBreaksOnlyAfterSafeDelete`: "klient JS" wołający `book('Kraina Lodu', '3D', 2, true, false)` bez typów działa na start..step3 i rzuca `TypeError` na step4. Ostrzeżenia `[deprecation]` z Javy to w VS Code przekreślone wywołania metody z `/** @deprecated */` (sam `tsc` ich nie zgłasza, robi to edytor albo reguła `@typescript-eslint/no-deprecated`). Prywatne przeciążenie Javy `book(..., Channel, ...)` ma w TS nazwę `bookInChannel`, a `Channel` to nieeksportowany enum modułu.

### Co widzimy

`TicketService.book(title, format, seats, online, ownGlasses)` ma dwie flagi. Klienci: `MobileApp` woła `book(..., true, false)`, `BoxOfficeTerminal` woła `book(..., false, customerHasGlasses)`. Z miejsca wywołania nie widać, co znaczy `true`.

```typescript
return this.tickets.book(title, format, seats, true, false);
```

`customerHasGlasses` w terminalu to dana z formularza, a nie flaga sterująca. Nie każdy `boolean` jest zapachem.

### Krok 1: jawne metody dla kanału, stara metoda @deprecated

**Zmiany:**

1. `TicketService` dostaje publiczne metody `bookOnline` i `bookAtBoxOffice`. Nazwa metody mówi o kanale sprzedaży, więc flaga `online` nie jest w nich potrzebna.
2. Dotychczasowe ciało `book` przenosimy do prywatnej metody `bookInChannel(..., channel, ...)`, a kanał opisuje nieeksportowany enum `Channel`.
3. Stara publiczna metoda `book` z dwiema flagami dostaje `@deprecated` i tylko wybiera jedną z nowych metod. Jej sygnatura i zachowanie się nie zmieniają.
4. Klienci `MobileApp` i `BoxOfficeTerminal` nadal wołają starą metodę. Edytor przekreśla u nich te wywołania.

**Przed (`TicketService.ts`):**

```typescript
export class TicketService {
  private static readonly GLASSES = new Decimal('3.00');
  private static readonly FEE = new Decimal('2.00');

  book(title: string, format: string, seats: number, online: boolean, ownGlasses: boolean): string {
    let base: Decimal;
    switch (format) {
      case 'IMAX': base = new Decimal('40.00'); break;
      case '3D': base = new Decimal('32.00'); break;
      default: base = new Decimal('25.00');
    }
    const count = new Decimal(seats);
    let total = base.times(count);
    if (format === '3D' && !ownGlasses) {
      total = total.plus(TicketService.GLASSES.times(count));
    }
    if (online) {
      total = total.plus(TicketService.FEE.times(count));
    }
    return `${title} ${format} x${seats}${online ? ' online' : ' kasa'}: ${total.toFixed(2)}`;
  }
}
```

**Po (`TicketService.ts`):**

```typescript
enum Channel { ONLINE = 'ONLINE', BOX_OFFICE = 'BOX_OFFICE' }

enum Channel { ONLINE = 'ONLINE', BOX_OFFICE = 'BOX_OFFICE' }
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s10` - 32 testy zielone. VS Code przekreśla wywołania `book` w obu klientach.
**Co powiedzieć:** przekreślenia to lista klientów do migracji. Stara metoda zostaje, bo skompilowany wcześniej kod JS innego pakietu woła ją po nazwie - to nasz odpowiednik zgodności binarnej.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s10 0 1`

### Krok 2: druga flaga jako typ

**Zmiany:**

1. Powstaje enum `Glasses` z wartościami `OWN` i `RENTED`. W miejscu wywołania widać wprost, czy klient ma własne okulary, czy je wypożycza.
2. W `bookOnline`, `bookAtBoxOffice` i prywatnej metodzie `bookInChannel` parametr `ownGlasses: boolean` zmieniamy na `glasses: Glasses` (ręcznie, bo VS Code nie ma Change Signature; pominięte miejsca pokaże `npm run typecheck`).
3. Warunek dopłaty za okulary `!ownGlasses` zmienia się na `glasses === Glasses.RENTED`.
4. Stara metoda `book` zachowuje flagi i tłumaczy `ownGlasses` na `Glasses`, więc klienci się nie zmieniają.

**Przed (`TicketService.ts`):**

```typescript
/**
 * @deprecated użyj {@link TicketService.bookOnline} albo {@link TicketService.bookAtBoxOffice}
 */
book(title: string, format: string, seats: number, online: boolean, ownGlasses: boolean): string {
  return online
    ? this.bookOnline(title, format, seats, ownGlasses)
    : this.bookAtBoxOffice(title, format, seats, ownGlasses);
}

bookOnline(title: string, format: string, seats: number, ownGlasses: boolean): string {
  return this.bookInChannel(title, format, seats, Channel.ONLINE, ownGlasses);
}

bookAtBoxOffice(title: string, format: string, seats: number, ownGlasses: boolean): string {
  return this.bookInChannel(title, format, seats, Channel.BOX_OFFICE, ownGlasses);
}

// W Javie prywatne przeciążenie book(..., Channel, ...); TS nie ma przeciążeń - osobna nazwa.
private bookInChannel(title: string, format: string, seats: number, channel: Channel, ownGlasses: boolean): string {
  let base: Decimal;
  switch (format) {
    case 'IMAX': base = new Decimal('40.00'); break;
    case '3D': base = new Decimal('32.00'); break;
    default: base = new Decimal('25.00');
  }
  const count = new Decimal(seats);
  let total = base.times(count);
  if (format === '3D' && !ownGlasses) {
    total = total.plus(TicketService.GLASSES.times(count));
  }
  if (channel === Channel.ONLINE) {
    total = total.plus(TicketService.FEE.times(count));
  }
  return `${title} ${format} x${seats}${channel === Channel.ONLINE ? ' online' : ' kasa'}: ${total.toFixed(2)}`;
}
```

**Po (`Glasses.ts`, nowy enum):**

```typescript
export enum Glasses {
  OWN = 'OWN',
  RENTED = 'RENTED',
}
```

**Po (`TicketService.ts`):**

```typescript
/**
 * @deprecated użyj {@link TicketService.bookOnline} albo {@link TicketService.bookAtBoxOffice}
 */
book(title: string, format: string, seats: number, online: boolean, ownGlasses: boolean): string {
  const glasses = ownGlasses ? Glasses.OWN : Glasses.RENTED;
  return online
    ? this.bookOnline(title, format, seats, glasses)
    : this.bookAtBoxOffice(title, format, seats, glasses);
}

bookOnline(title: string, format: string, seats: number, glasses: Glasses): string {
  return this.bookInChannel(title, format, seats, Channel.ONLINE, glasses);
}

bookAtBoxOffice(title: string, format: string, seats: number, glasses: Glasses): string {
  return this.bookInChannel(title, format, seats, Channel.BOX_OFFICE, glasses);
}

// W Javie prywatne przeciążenie book(..., Channel, ...); TS nie ma przeciążeń - osobna nazwa.
private bookInChannel(title: string, format: string, seats: number, channel: Channel, glasses: Glasses): string {
  let base: Decimal;
  switch (format) {
    case 'IMAX': base = new Decimal('40.00'); break;
    case '3D': base = new Decimal('32.00'); break;
    default: base = new Decimal('25.00');
  }
  const count = new Decimal(seats);
  let total = base.times(count);
  if (format === '3D' && glasses === Glasses.RENTED) {
    total = total.plus(TicketService.GLASSES.times(count));
  }
  if (channel === Channel.ONLINE) {
    total = total.plus(TicketService.FEE.times(count));
  }
  return `${title} ${format} x${seats}${channel === Channel.ONLINE ? ' online' : ' kasa'}: ${total.toFixed(2)}`;
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** nie robimy czterech metod na każdą kombinację (`bookOnlineWithOwnGlasses`...). Kanał jest metodą, okulary są wartością. Przy trzech i więcej flagach lepszy jest obiekt polityki i przegląd odpowiedzialności; idiomatycznie w TypeScripcie często obiekt opcji, np. `bookOnline(title, format, seats, { glasses: 'RENTED' })`. Tu zostajemy przy enumie, żeby diff pokazywał ten sam ruch co w Javie.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s10 1 2`

### Krok 3: migracja klientów

**Zmiany:**

1. `MobileApp.buy` woła teraz `bookOnline(...)` z wartością `Glasses.RENTED` zamiast `book(..., true, false)`.
2. `BoxOfficeTerminal.sell` woła `bookAtBoxOffice(...)`. Parametr `customerHasGlasses` zostaje typem logicznym, bo to dana z formularza, i dopiero tu tłumaczymy go na `Glasses`.
3. `TicketService` się nie zmienia: stara metoda nadal istnieje, ale w tym kodzie nikt jej już nie woła.

**Przed (`MobileApp.ts`):**

```typescript
buy(title: string, format: string, seats: number): string {
  return this.tickets.book(title, format, seats, true, false);
}
```

**Po (`MobileApp.ts`):**

```typescript
buy(title: string, format: string, seats: number): string {
  return this.tickets.bookOnline(title, format, seats, Glasses.RENTED);
}
```

**Przed (`BoxOfficeTerminal.ts`):**

```typescript
sell(title: string, format: string, seats: number, customerHasGlasses: boolean): string {
  return this.tickets.book(title, format, seats, false, customerHasGlasses);
}
```

**Po (`BoxOfficeTerminal.ts`):**

```typescript
sell(title: string, format: string, seats: number, customerHasGlasses: boolean): string {
  const glasses = customerHasGlasses ? Glasses.OWN : Glasses.RENTED;
  return this.tickets.bookAtBoxOffice(title, format, seats, glasses);
}
```

**Uruchom:** test zielony, przekreśleń `@deprecated` w klientach już nie ma.
**Co powiedzieć:** migrujemy jednego klienta naraz i po każdym uruchamiamy test. Wywołanie czyta się bez zaglądania do sygnatury.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s10 2 3`

### Krok 4: usunięcie starej metody

**Zmiany:**

1. Z `TicketService` usuwamy przestarzałą publiczną metodę `book` z dwiema flagami (ręcznie: najpierw Find All References, ⇧⌥F12, potem usunięcie i `npm run typecheck`). Wyszukiwanie potwierdza, że w kodzie produkcyjnym nikt jej nie używa.
2. Publiczne API tworzą teraz tylko `bookOnline` i `bookAtBoxOffice`. Ich kod się nie zmienia.

**Przed (`TicketService.ts`):**

```typescript
/**
 * @deprecated użyj {@link TicketService.bookOnline} albo {@link TicketService.bookAtBoxOffice}
 */
book(title: string, format: string, seats: number, online: boolean, ownGlasses: boolean): string {
  const glasses = ownGlasses ? Glasses.OWN : Glasses.RENTED;
  return online
    ? this.bookOnline(title, format, seats, glasses)
    : this.bookAtBoxOffice(title, format, seats, glasses);
}

bookOnline(title: string, format: string, seats: number, glasses: Glasses): string {
  return this.bookInChannel(title, format, seats, Channel.ONLINE, glasses);
}

bookAtBoxOffice(title: string, format: string, seats: number, glasses: Glasses): string {
  return this.bookInChannel(title, format, seats, Channel.BOX_OFFICE, glasses);
}
```

**Po (`TicketService.ts`):**

```typescript
bookOnline(title: string, format: string, seats: number, glasses: Glasses): string {
  return this.bookInChannel(title, format, seats, Channel.ONLINE, glasses);
}

bookAtBoxOffice(title: string, format: string, seats: number, glasses: Glasses): string {
  return this.bookInChannel(title, format, seats, Channel.BOX_OFFICE, glasses);
}
```

(prywatna metoda `bookInChannel` i klienci bez zmian)

**Uruchom:** test zielony (testy starego API obejmują tylko start..step3, a `precompiledJsClientBreaksOnlyAfterSafeDelete` pokazuje, że skompilowany klient JS dostaje teraz `TypeError`).
**Co powiedzieć:** koniec okresu przejściowego to decyzja z jawnym kryterium ("wszyscy klienci zmigrowani, wydanie X"). Find All References widzi tylko ten projekt - w bibliotece publicznej to zmiana łamiąca zgodność (nowa wersja major w semver).
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s10 3 4`

### Rozwiązanie i uzasadnienie

`step4/TicketService`: dwie jawne metody i enum. Migracja przebiega tak jak na slajdzie: dodajemy jawne metody, klientów migrujemy pojedynczo, stara metoda deleguje do końca migracji i dopiero wtedy ją usuwamy.

### Pułapki

- Usunięcie starej metody w tym samym commicie co dodanie nowych.
- Zamiana każdego `boolean` na enum, także danych z formularza.
- Metoda na każdą kombinację flag zamiast przeglądu odpowiedzialności.
- Poleganie na tym, że "kompilator pokaże wszystkich klientów" - kod JS spoza projektu, wywołania dynamiczne (`service[name](...)`) i testy pisane w JS są dla `tsc` niewidoczne.

### Pytanie do sali

Jak długo trzymać `@deprecated` w pakiecie używanym przez inne zespoły? Kto mierzy, czy ktoś go jeszcze woła?

## Scena s11. Remove Middle Man - fasada kina

**Temat ze slajdów:** 7.12. Usunięcie pośrednika (Remove Middle Man)
**Katalog:** `typescript/src/workshop/m7/s11_middleman` · **Test:** `scripts/warsztat.sh --lang ts test m7/s11` (`S11EquivalenceTest.test.ts`)
**Czas:** ~8 min

### W skrócie

**Co robimy:** `CinemaFacade` prawie wszystko deleguje 1:1 do `ScreeningCatalog`, ale w `freeSeats` po cichu zamienia nieznany seans na 0 wolnych miejsc. Przenosimy to tłumaczenie do `SeatBadge`, migrujemy obu klientów do katalogu po jednym i usuwamy fasadę.

**Zasada:** Remove Middle Man usuwa pośrednika, który tylko przekazuje wywołania dalej, i pozwala klientom rozmawiać bezpośrednio z właściwym obiektem - ruch odwrotny to Hide Delegate. Najpierw sprawdzamy, czy pośrednik nie robi czegoś więcej (autoryzacja, transakcja, telemetria, retry, translacja błędów), bo fasada modułu czy seam testowy mogą być wartościowe.

**Efekt:** Klienci zależą bezpośrednio od `ScreeningCatalog`, a zachowanie "nieznany seans = WYPRZEDANE" zostało zachowane w jedynym miejscu, które go potrzebuje. To dziwne zachowanie jest teraz widoczne i czeka na osobną decyzję.

**Różnica względem Javy:** `NoSuchElementException` nie ma odpowiednika we wspólnym `src/shared/errors.ts`, więc `NoSuchElementError` jest zdefiniowany i eksportowany w kontrakcie sceny `ScreeningCatalog.ts`. TypeScript nie ma `catch` po typie, więc `catch (NoSuchElementException e)` to `catch (error)` z `instanceof NoSuchElementError`, a inne błędy są rzucane dalej. `LinkedHashMap` to `Map` (też zachowuje kolejność wstawiania).

### Co widzimy

`CinemaFacade` deleguje 1:1 do `ScreeningCatalog` - prawie. `freeSeats` po cichu tłumaczy `NoSuchElementError` na 0, więc `SeatBadge` pokazuje "WYPRZEDANE" dla nieznanego seansu. Dwóch klientów: `SeatBadge` i `DailyBoard`.

```typescript
freeSeats(id: string): number {
  try {
    return this.catalog.freeSeats(id);
  } catch (error) {
    if (error instanceof NoSuchElementError) {
      return 0;
    }
    throw error;
  }
}
```

### Krok 1: pośrednik staje się czystym forwarderem

**Zmiany:**

1. W `SeatBadge` dodaj prywatną metodę `freeSeats(id)` i przenieś do niej `try/catch` z fasady - to jedyny klient, który polega na tłumaczeniu "brak seansu" na 0; `badge` woła `this.freeSeats(id)`.
2. W `CinemaFacade.freeSeats` zostaje zwykłe delegowanie `return this.catalog.freeSeats(id)`; import `NoSuchElementError` przenosi się z `CinemaFacade` do `SeatBadge` (`import { NoSuchElementError } from '../ScreeningCatalog.js'`; w fasadzie zostaje `import { type ScreeningCatalog } from '../ScreeningCatalog.js'`).

**Przed (`CinemaFacade.ts`, metoda `freeSeats`):**

```typescript
freeSeats(id: string): number {
  try {
    return this.catalog.freeSeats(id);
  } catch (error) {
    if (error instanceof NoSuchElementError) {
      return 0;
    }
    throw error;
  }
}
```

**Przed (`SeatBadge.ts`, metoda `badge`):**

```typescript
badge(id: string): string {
  const free = this.cinema.freeSeats(id);
  if (free === 0) {
    return `${id}: WYPRZEDANE`;
  }
  return `${this.cinema.title(id)} (${this.cinema.format(id)}): ${free} wolnych`;
}
```

**Po (`CinemaFacade.ts`, metoda `freeSeats`):**

```typescript
freeSeats(id: string): number {
  return this.catalog.freeSeats(id);
}
```

**Po (`SeatBadge.ts`, metody `badge` i `freeSeats`):**

```typescript
badge(id: string): string {
  const free = this.freeSeats(id);
  if (free === 0) {
    return `${id}: WYPRZEDANE`;
  }
  return `${this.cinema.title(id)} (${this.cinema.format(id)}): ${free} wolnych`;
}

private freeSeats(id: string): number {
  try {
    return this.cinema.freeSeats(id);
  } catch (error) {
    if (error instanceof NoSuchElementError) {
      return 0;
    }
    throw error;
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s11` - 13 testów zielonych, przypadek "nieznany seans wyglada jak wyprzedany" nadal zielony.
**Co powiedzieć:** najpierw sprawdź, co pośrednik naprawdę robi: autoryzacja, transakcja, telemetria, retry, translacja błędów. Tu była translacja - przenosimy ją do klienta, zanim usuniemy pośrednika.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s11 0 1`

### Krok 2: pierwszy klient rozmawia z katalogiem

**Zmiany:**

1. W `SeatBadge` zmień typ pola i parametru konstruktora z `CinemaFacade` na `ScreeningCatalog`.
2. Zmień nazwę pola `cinema` na `catalog` we wszystkich użyciach (Rename).
3. Metody `title`, `format` i `freeSeats` katalog ma o tych samych sygnaturach, więc reszta kodu się kompiluje bez zmian.

**Przed:** `SeatBadge.ts` - jak w blokach Po kroku 1 (pole `cinema: CinemaFacade` i konstruktor jak w start).

**Po (`SeatBadge.ts`, cały plik):**

```typescript
import { requireNonNull } from '../../../../shared/requireNonNull.js';
import { NoSuchElementError, type ScreeningCatalog } from '../ScreeningCatalog.js';

export class SeatBadge {
  private readonly catalog: ScreeningCatalog;

  constructor(catalog: ScreeningCatalog) {
    this.catalog = requireNonNull(catalog, 'catalog');
  }

  badge(id: string): string {
    const free = this.freeSeats(id);
    if (free === 0) {
      return `${id}: WYPRZEDANE`;
    }
    return `${this.catalog.title(id)} (${this.catalog.format(id)}): ${free} wolnych`;
  }

  private freeSeats(id: string): number {
    try {
      return this.catalog.freeSeats(id);
    } catch (error) {
      if (error instanceof NoSuchElementError) {
        return 0;
      }
      throw error;
    }
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** jeden klient naraz. `DailyBoard` wciąż używa fasady i działa.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s11 1 2`

### Krok 3: ostatni klient i usunięcie fasady

**Zmiany:**

1. Ten sam ruch w `DailyBoard`: typ konstruktora na `ScreeningCatalog`, pole `cinema` na `catalog`, a wywołanie `cinema.screenings()` zamień na `catalog.all()`.
2. Wyszukaj odwołania do `CinemaFacade` - brak użyć - i usuń plik `CinemaFacade.ts`.

**Przed (`DailyBoard.ts`, cały plik):**

```typescript
import { requireNonNull } from '../../../../shared/requireNonNull.js';
import type { CinemaFacade } from './CinemaFacade.js';

export class DailyBoard {
  private readonly cinema: CinemaFacade;

  constructor(cinema: CinemaFacade) {
    this.cinema = requireNonNull(cinema, 'cinema');
  }

  render(): string {
    return this.cinema.screenings()
      .map((screening) => `${screening.id} ${screening.title} ${screening.format}`)
      .join('\n');
  }
}
```

**Po (`DailyBoard.ts`, cały plik):**

```typescript
import { requireNonNull } from '../../../../shared/requireNonNull.js';
import type { ScreeningCatalog } from '../ScreeningCatalog.js';

export class DailyBoard {
  private readonly catalog: ScreeningCatalog;

  constructor(catalog: ScreeningCatalog) {
    this.catalog = requireNonNull(catalog, 'catalog');
  }

  render(): string {
    return this.catalog.all()
      .map((screening) => `${screening.id} ${screening.title} ${screening.format}`)
      .join('\n');
  }
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** odwrotny ruch to Hide Delegate. Fasada modułu albo seam testowy mogą być wartościowe - usuwamy pośrednika, który nic nie wnosi.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s11 2 3`

### Rozwiązanie i uzasadnienie

`step3`: dwaj klienci zależą od `ScreeningCatalog`, zachowanie dla nieznanego seansu zachowane w jedynym miejscu, które go potrzebuje. Test `catalogItselfRejectsUnknownScreening` pokazuje, dlaczego krok 1 był konieczny.

### Pułapki

- Inline wszystkich metod fasady naraz (ręcznie albo wyszukaj-i-zamień `cinema.` na `catalog.`) bez sprawdzenia, że któraś tłumaczy błędy - kompilator nic nie zgłosi, bo sygnatury są identyczne.
- Usunięcie fasady, która jest granicą modułu (klienci z innych katalogów zaczną zależeć od szczegółów - w TS nie ma widoczności pakietowej, która by ich zatrzymała, co najwyżej pole `exports` w `package.json`).
- Utrwalenie dziwnego zachowania ("nieznany = wyprzedany") bez notatki - to kandydat na osobną decyzję.

### Pytanie do sali

Czy "nieznany seans = WYPRZEDANE" to błąd? Kiedy wolno go poprawić?

## Scena s12. Return ASAP - wyszukiwanie wolnego miejsca

**Temat ze slajdów:** 7.13. Natychmiastowy zwrot wyniku (Return ASAP)
**Katalog:** `typescript/src/workshop/m7/s12_returnasap` · **Test:** `scripts/warsztat.sh --lang ts test m7/s12`
**Czas:** ~8 min

### W skrócie

**Co robimy:** `SeatFinder` trzyma się zasady jednego wyjścia: `seatClass` ma zagnieżdżone `if` ze zmienną `result`, a `firstFree` pętlę z flagą `found`. Zamieniamy je na guard clauses i `return` w miejscu, gdzie wynik jest już znany.

**Zasada:** Return ASAP każe zwracać wynik tam, gdzie jest ostateczny, zamiast nieść go w zmiennej i fladze do końca metody. Wczesny `return` nie może jednak ominąć wymaganej mutacji ani zmienić sposobu dostępu do danych, a `return` w `try` nadal uruchamia `finally`.

**Efekt:** Obie metody nie mają flag ani zmiennych wyniku, a licznik `inspected` jest taki sam, bo `return` stoi po inkrementacji. Celowo zostają `length` i `seats[index]`, bo `for...of` (iterator) albo `find` zmieniłyby sposób czytania listy.

**Różnica względem Javy:** `Optional<String>` to `string | undefined`; test formatuje wynik jak `Optional.toString()` w Javie (`Optional[B10]`, `Optional.empty`), więc oczekiwania są identyczne. Pole licznika nazywa się `inspectedCount`, bo metoda `inspected()` zostaje. Odpowiednikiem `size()`/`get(index)` kontra iterator z Javy jest `length`/`[index]` kontra `for...of`.

### Co widzimy

`SeatFinder` ma dwie metody w stylu "jeden punkt wyjścia": `seatClass` z zagnieżdżonymi `if` i zmienną `result`, oraz `firstFree` z pętlą `while (!found && index < seats.length)`. Licznik `inspected` (metryka dla działu IT) jest efektem ubocznym, który musi przetrwać zmianę.

```typescript
while (!found && index < seats.length) {
  const seat = seats[index]!;
  this.inspectedCount++;
  if (seat.row >= minRow && !seat.taken) {
    result = seat.label;
    found = true;
  }
  index++;
}
```

### Krok 1: guard clauses

**Zmiany:**

1. W `SeatFinder.seatClass` odwracamy warunki dla braku miejsca i miejsca zajętego (ręcznie, bo VS Code nie ma tej refaktoryzacji), dzięki czemu oba przypadki kończą metodę od razu.
2. Każde przypisanie do zmiennej `result` zamieniamy na `return` z tą wartością. Zmienna znika, a wynik domyślny `'STANDARD'` trafia na koniec metody.
3. W `firstFree` warunek otaczający całą pętlę zamieniamy na guard clause: dla `null` metoda od razu zwraca `undefined`. Sama pętla z flagą `found` jeszcze się nie zmienia.

**Przed (`SeatFinder.ts`):**

```typescript
seatClass(seat: Seat | null, vipFromRow: number): string {
  let result = 'STANDARD';
  if (seat !== null) {
    if (!seat.taken) {
      if (seat.row >= vipFromRow) {
        result = 'VIP';
      }
    } else {
      result = 'ZAJETE';
    }
  } else {
    result = 'BRAK';
  }
  return result;
}

firstFree(seats: readonly Seat[] | null, minRow: number): string | undefined {
  let result: string | undefined = undefined;
  if (seats !== null) {
    let found = false;
    let index = 0;
    while (!found && index < seats.length) {
      const seat = seats[index]!;
      this.inspectedCount++;
      if (seat.row >= minRow && !seat.taken) {
        result = seat.label;
        found = true;
      }
      index++;
    }
  }
  return result;
}
```

**Po (`SeatFinder.ts`):**

```typescript
seatClass(seat: Seat | null, vipFromRow: number): string {
  if (seat === null) {
    return 'BRAK';
  }
  if (seat.taken) {
    return 'ZAJETE';
  }
  if (seat.row >= vipFromRow) {
    return 'VIP';
  }
  return 'STANDARD';
}

firstFree(seats: readonly Seat[] | null, minRow: number): string | undefined {
  if (seats === null) {
    return undefined;
  }
  let result: string | undefined = undefined;
  let found = false;
  let index = 0;
  while (!found && index < seats.length) {
    const seat = seats[index]!;
    this.inspectedCount++;
    if (seat.row >= minRow && !seat.taken) {
      result = seat.label;
      found = true;
    }
    index++;
  }
  return result;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s12` - 12 testów zielonych.
**Co powiedzieć:** kolejność sprawdzeń jest zachowana: miejsce zajęte w rzędzie VIP to nadal "ZAJETE".
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s12 0 1`

### Krok 2: Return ASAP w pętli

**Zmiany:**

1. W `firstFree` miejsce, które spełnia warunek, zwracamy od razu: `return seat.label` zastępuje przypisanie do `result` i ustawienie flagi `found`.
2. Zmienne `result` i `found` znikają, a po pętli stoi `return undefined`.
3. Pętlę `while` zamieniamy na `for` z licznikiem `index`. Nadal czytamy listę przez `length` i `seats[index]`.
4. Zwiększenie licznika `inspectedCount` zostaje przed `return`, więc liczba sprawdzonych miejsc się nie zmienia.

**Przed (`SeatFinder.ts`):**

```typescript
firstFree(seats: readonly Seat[] | null, minRow: number): string | undefined {
  if (seats === null) {
    return undefined;
  }
  let result: string | undefined = undefined;
  let found = false;
  let index = 0;
  while (!found && index < seats.length) {
    const seat = seats[index]!;
    this.inspectedCount++;
    if (seat.row >= minRow && !seat.taken) {
      result = seat.label;
      found = true;
    }
    index++;
  }
  return result;
}
```

**Po (`SeatFinder.ts`):**

```typescript
firstFree(seats: readonly Seat[] | null, minRow: number): string | undefined {
  if (seats === null) {
    return undefined;
  }
  for (let index = 0; index < seats.length; index++) {
    const seat = seats[index]!;
    this.inspectedCount++;
    if (seat.row >= minRow && !seat.taken) {
      return seat.label;
    }
  }
  return undefined;
}
```

(metoda `seatClass` bez zmian)

**Uruchom:** test zielony - "sprawdzono=3" dla pierwszego wolnego VIP.
**Co powiedzieć:** zwracamy tam, gdzie wynik jest ostateczny, ale **po** `inspectedCount++`. Gdyby `return` trafił przed inkrementację, licznik różniłby się o jeden i test by to złapał.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s12 1 2`

### Rozwiązanie i uzasadnienie

`step2/SeatFinder`: bez flag i zmiennych wyniku, `length`/`[index]` zachowane (`for...of` przeszedłby przez iterator, co zmienia sposób dostępu np. dla obiektu tablicopodobnego, `Proxy` z licznikiem odczytów albo tablicy z dziurami).

### Pułapki

- `return` w `try` uruchamia `finally`, a `return` w `finally` zastępuje wynik (i połyka wyjątek).
- Wczesny `return` przed wymaganą mutacją (licznik, log, zwolnienie blokady).
- "Przy okazji" zamiana na `seats.find(...)` - licznik trzeba by liczyć efektem ubocznym w predykacie, inny sposób iteracji i inne zachowanie dla dziur i `undefined` w tablicy.

### Pytanie do sali

Czy reguła "jeden return na metodę" ma jeszcze sens w TypeScripcie z `try/finally` i deklaracją `using`?

## Scena s13. Remove God Class - kampania na kopii CinemaManager

**Temat ze slajdów:** 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes)
**Katalog:** `typescript/src/workshop/m7/s13_godclass` · **Test:** `scripts/warsztat.sh --lang ts test m7/s13`
**Czas:** ~30 min

### W skrócie

**Co robimy:** Kopia `CinemaManager` to niemal 300 linii z cennikiem, powiadomieniami, rezerwacjami w `unknown[]` i raportami w jednej klasie. Prowadzimy kampanię czterech pionowych wycinków: `PricingService`, `NotificationService`, `Booking` z `BookingRepository` i `ReportService`, z golden masterem po każdym kroku.

**Zasada:** God Class to klasa o niskiej spójności, wielu powodach zmiany i roli centralnego węzła zależności, a nie po prostu długi plik. Usuwamy ją kampanią małych Extract Class i Move Method w obszarze bieżącej zmiany: stara klasa zostaje fasadą, a stan dostaje jednego właściciela. To nie jest przepisanie od nowa.

**Efekt:** Publiczne API `CinemaManager` i pełny wektor zachowania (maile, SMS-y, bramka, raporty) są identyczne, a dane rezerwacji mają nazwany typ. Świadomie zostają kwoty w `number`, globalny magazyn `LegacyDb` i brak atomowości - to osobne decyzje na kolejne kroki.

**Różnica względem Javy:** start to kopia TypeScriptowej wersji legacy (`src/workshop/legacy/*.ts`), więc wiersze rezerwacji to `unknown[]` z rzutowaniami `as number`, `as string` zamiast `Object[]` z rzutowaniami Javy, a kwoty to `number` zamiast `double`. Każdy krok ma własne kopie `LegacyDb`, `LegacyMailer` i `LegacyPaymentGateway` (osobny stan statyczny). `Booking` ma pola `readonly`, mutowalne pole `status` (w Javie `status()` / `status(int)`) i getter `card` ustawiany przez `markPaid(card)`. `BookingRepository.find` zwraca `Booking | undefined` (w Javie `null`), a `all()` zwraca `Iterable<Booking>`. Klasy wydzielone są eksportowane, bo w TS nie ma widoczności pakietowej.

### Co widzimy

`start/CinemaManager` to kopia legacy (razem z `LegacyDb`, `LegacyMailer`, `LegacyPaymentGateway`) - 289 linii, dane w `unknown[]` z magicznymi indeksami, cennik, płatności, zwroty, lojalność, powiadomienia, raporty i rozliczenia w jednej klasie. Zanim cokolwiek ruszysz, pokaż mapę: metody, pola `LegacyDb`, efekty (mail, SMS, bramka).

```typescript
LegacyDb.BOOKINGS.set(id, [screeningId, email, phone,
  seats, types, web, total, 0, CinemaManager.clock(), null, sum]);
...
const points = Math.trunc((b[10] as number) / 10);
```

Ochrona: `S13GoldenMasterTest` puszcza ten sam scenariusz "jednego dnia kina" co golden master legacy (`S13Script.ts`, ten sam scenariusz co `test/workshop/legacy/CinemaManagerScript.ts`) i porównuje **pełny wektor**: wyniki wywołań, maile, SMS-y, operacje bramki, raport dzienny i rozliczenia. Oczekiwany tekst to kopia `src/test/resources/workshop/cinema-manager.approved.txt` (ten sam plik zatwierdza wersję Javy). Każdy wariant ma adapter `Driver` w katalogu testowym (`test/workshop/m7/s13_godclass/{start..step4}/Driver.ts`, interfejs `CinemaUnderTest`) z dostępem do haka `CinemaManager.clock` i globalnego stanu.

### Krok 1: wycinek "cennik" - PricingService

**Zmiany:**

1. Z metody `CinemaManager.book` wydzielamy pętlę liczącą ceny razem z rabatem grupowym i zaokrągleniem do metody `ticketsSum` (Extract to method in class, ⌃⇧R). Opłatę online wydzielamy do `bookingFee`.
2. Zamiast całego wiersza seansu `s` (`unknown[]`) metoda dostaje trzy nazwane wartości: `format`, `start` i `vipFromRow` (ręcznie, bo VS Code nie ma Change Signature). Cennik nie zna więc układu danych z `LegacyDb`.
3. Obie metody przenosimy do nowej klasy `PricingService` (ręcznie, bo VS Code nie przenosi metod między klasami), a `CinemaManager` dostaje pole `pricing`.
4. Arytmetyka na typie `number` zostaje przeniesiona dosłownie, żeby kwoty były identyczne.

**Przed (`CinemaManager.ts`, fragment metody `book`):**

```typescript
let sum = 0;
for (let i = 0; i < seats.length; i++) {
  let p = 0;
  const f = s[1] as number;
  if (f === 1) {
    p = 25.00;
  } else if (f === 2) {
    p = 32.00;
  } else if (f === 3) {
    p = 40.00;
  }
  if (types[i] === 'S') {
    p = p - p * 0.25;
  } else if (types[i] === 'E') {
    p = p - p * 0.30;
  } else if (types[i] === 'C') {
    p = p - p * 0.40;
  }
  if ((s[2] as LocalDateTime).hour < 12) {
    p = p - 5;
  }
  if (parseInt(seats[i]!.substring(1), 10) >= (s[5] as number)) {
    p = p + 10;
  }
  if (f === 2 && !ownGlasses) {
    p = p + 3;
  }
  sum = sum + p;
}
if (seats.length >= 10) {
  sum = sum - sum * 0.10;
}
sum = Math.round(sum * 100) / 100.0;
let total = sum;
if (web) {
  total = total + 2.00 * seats.length;
}
```

**Po (`PricingService.ts`, nowa klasa):**

```typescript
export class PricingService {
  // format: 1 = 2D, 2 = 3D, 3 = IMAX; typ biletu: N, S, E, C

  ticketsSum(format: number, start: LocalDateTime, vipFromRow: number,
    seats: string[], types: string[], ownGlasses: boolean): number {
    let sum = 0;
    for (let i = 0; i < seats.length; i++) {
      let p = 0;
      if (format === 1) {
        p = 25.00;
      } else if (format === 2) {
        p = 32.00;
      } else if (format === 3) {
        p = 40.00;
      }
      if (types[i] === 'S') {
        p = p - p * 0.25;
      } else if (types[i] === 'E') {
        p = p - p * 0.30;
      } else if (types[i] === 'C') {
        p = p - p * 0.40;
      }
      if (start.hour < 12) {
        p = p - 5;
      }
      if (parseInt(seats[i]!.substring(1), 10) >= vipFromRow) {
        p = p + 10;
      }
      if (format === 2 && !ownGlasses) {
        p = p + 3;
      }
      sum = sum + p;
    }
    if (seats.length >= 10) {
      sum = sum - sum * 0.10;
    }
    return Math.round(sum * 100) / 100.0;
  }

  bookingFee(web: boolean, tickets: number): number {
    return web ? 2.00 * tickets : 0;
  }
}
```

**Po (`CinemaManager.ts`, pole i fragment metody `book`):**

```typescript
private readonly pricing = new PricingService();

const sum = this.pricing.ticketsSum(s[1] as number, s[2] as LocalDateTime, s[5] as number,
  seats, types, ownGlasses);
const total = sum + this.pricing.bookingFee(web, seats.length);
```

(sprawdzanie miejsc, zapis rezerwacji i powiadomienie w `book` bez zmian)

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s13` - golden master zielony dla start i step1 (test ma 5 przypadków, po jednym na wariant start..step4).
**Co powiedzieć:** cennik ma jednego właściciela i nie zna układu `unknown[]`. Arytmetyka `number` przeniesiona dosłownie - naprawa typu pieniędzy to osobna decyzja (scena s14).
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s13 0 1`

### Krok 2: wycinek "powiadomienia" - NotificationService

**Zmiany:**

1. Każde wywołanie `LegacyMailer` wydzielamy z `CinemaManager` do metody nazwanej od zdarzenia: `bookingCreated`, `paymentDeclined`, `ticketsPaid` (mail i SMS razem), `bookingExpired`, `bookingCancelled` (Extract to method in class, ⌃⇧R).
2. Metody przenosimy do nowej klasy `NotificationService` (ręcznie, bo VS Code nie przenosi metod między klasami). Dostają zwykłe wartości, a nie wiersz `b` z magicznymi indeksami.
3. Formatowanie kwoty z funkcji `fmt` przenosimy do `Formats.amount`, bo potrzebują go teraz dwie klasy. `fmt` w `CinemaManager` tylko deleguje.
4. W `CinemaManager` powiadomienia są wołane w tych samych miejscach co wcześniej, więc kolejność maili i SMS-ów się nie zmienia.

**Przed (`CinemaManager.ts`, metoda `pay`):**

```typescript
pay(bookingId: string, card: string | null): string {
  const b = LegacyDb.BOOKINGS.get(bookingId);
  if (b == null) {
    return 'ERROR: no booking';
  }
  const status = b[7] as number;
  if (status === 1) {
    return 'ERROR: already paid';
  } else if (status === 2) {
    return 'ERROR: already used';
  } else if (status === 3) {
    return 'ERROR: expired';
  } else if (status === 4) {
    return 'ERROR: cancelled';
  }
  if (!LegacyPaymentGateway.charge(card, b[6] as number)) {
    LegacyMailer.send(b[1] as string, 'Platnosc odrzucona', 'Rezerwacja ' + bookingId);
    return 'ERROR: payment declined';
  }
  b[7] = 1;
  b[9] = card;
  const email = b[1] as string;
  const points = Math.trunc((b[10] as number) / 10);
  LegacyDb.LOYALTY.set(email, (LegacyDb.LOYALTY.get(email) ?? 0) + points);
  LegacyMailer.send(email, 'Bilety ' + bookingId, 'Oplacono ' + fmt(b[6] as number)
    + ', punkty: +' + points);
  if (b[2] != null) {
    LegacyMailer.sms(b[2] as string, 'CineLegacy: bilety ' + bookingId + ' oplacone');
  }
  return 'OK';
}
```

**Przed (`CinemaManager.ts`, fragmenty metod `book`, `cancel` i `expireOld` oraz `fmt`):**

```typescript
LegacyMailer.send(email, 'Rezerwacja ' + id,
  'Film: ' + (s[0] as string) + ', miejsca: ' + seats.join(',')
    + ', do zaplaty: ' + fmt(total));

LegacyMailer.send(b[1] as string, 'Anulowano ' + bookingId, 'Zwrot: ' + fmt(refund));

LegacyMailer.send(b[1] as string, 'Rezerwacja wygasla', key);

function fmt(value: number): string {
  return value.toFixed(2);
}
```

**Po (`NotificationService.ts`, nowa klasa):**

```typescript
export class NotificationService {
  bookingCreated(email: string, bookingId: string, title: string, seats: string[], total: number): void {
    LegacyMailer.send(email, 'Rezerwacja ' + bookingId,
      'Film: ' + title + ', miejsca: ' + seats.join(',')
        + ', do zaplaty: ' + Formats.amount(total));
  }

  paymentDeclined(email: string, bookingId: string): void {
    LegacyMailer.send(email, 'Platnosc odrzucona', 'Rezerwacja ' + bookingId);
  }

  ticketsPaid(email: string, phone: string | null, bookingId: string, paid: number, points: number): void {
    LegacyMailer.send(email, 'Bilety ' + bookingId, 'Oplacono ' + Formats.amount(paid)
      + ', punkty: +' + points);
    if (phone != null) {
      LegacyMailer.sms(phone, 'CineLegacy: bilety ' + bookingId + ' oplacone');
    }
  }

  bookingExpired(email: string, bookingId: string): void {
    LegacyMailer.send(email, 'Rezerwacja wygasla', bookingId);
  }

  bookingCancelled(email: string, bookingId: string, refund: number): void {
    LegacyMailer.send(email, 'Anulowano ' + bookingId, 'Zwrot: ' + Formats.amount(refund));
  }
}
```

**Po (`Formats.ts`, nowa klasa):**

```typescript
export class Formats {
  private constructor() {}

  static amount(value: number): string {
    return value.toFixed(2);
  }
}
```

**Po (`CinemaManager.ts`, pole i metoda `pay`):**

```typescript
private readonly notifications = new NotificationService();

pay(bookingId: string, card: string | null): string {
  const b = LegacyDb.BOOKINGS.get(bookingId);
  if (b == null) {
    return 'ERROR: no booking';
  }
  const status = b[7] as number;
  if (status === 1) {
    return 'ERROR: already paid';
  } else if (status === 2) {
    return 'ERROR: already used';
  } else if (status === 3) {
    return 'ERROR: expired';
  } else if (status === 4) {
    return 'ERROR: cancelled';
  }
  if (!LegacyPaymentGateway.charge(card, b[6] as number)) {
    this.notifications.paymentDeclined(b[1] as string, bookingId);
    return 'ERROR: payment declined';
  }
  b[7] = 1;
  b[9] = card;
  const email = b[1] as string;
  const points = Math.trunc((b[10] as number) / 10);
  LegacyDb.LOYALTY.set(email, (LegacyDb.LOYALTY.get(email) ?? 0) + points);
  this.notifications.ticketsPaid(email, b[2] as string | null, bookingId, b[6] as number, points);
  return 'OK';
}
```

**Po (`CinemaManager.ts`, fragmenty metod `book`, `cancel` i `expireOld` oraz `fmt`):**

```typescript
this.notifications.bookingCreated(email, id, s[0] as string, seats, total);

this.notifications.bookingCancelled(b[1] as string, bookingId, refund);

this.notifications.bookingExpired(b[1] as string, key);

function fmt(value: number): string {
  return Formats.amount(value);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** `CinemaManager` decyduje KIEDY powiadomić, a `NotificationService` decyduje, CO i JAK wysłać. Kolejność efektów (mail przed SMS, powiadomienie po zapisie rezerwacji) jest częścią wektora - golden master pilnuje jej co do linii.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s13 1 2`

### Krok 3: wycinek "rezerwacje" - Booking i BookingRepository zamiast unknown[]

**Zmiany:**

1. Powstaje klasa `Booking` z nazwanymi polami zamiast jedenastu pozycji w `unknown[]`. Status zostaje kodem liczbowym, a metoda `markPaid(card)` ustawia razem status opłacenia i kartę.
2. Powstaje klasa `BookingRepository` z metodami `nextId`, `save`, `find` i `all`. Tylko ona sięga do mapy `LegacyDb.BOOKINGS`.
3. Zmieniamy typ wartości w `LegacyDb.BOOKINGS` na `Booking`. Kompilator wskazuje wtedy każde miejsce z magicznym indeksem.
4. W `CinemaManager` poprawiamy te miejsca jedno po drugim, na przykład `b[7]` na `b.status`, a `b[10]` na `b.ticketsSum`. Identyfikator i zapis rezerwacji idą przez repozytorium.

**Przed (`LegacyDb.ts`, pole z rezerwacjami):**

```typescript
static readonly BOOKINGS = new Map<string, unknown[]>();
```

**Po (`LegacyDb.ts`, pole z rezerwacjami):**

```typescript
static readonly BOOKINGS = new Map<string, Booking>();
```

**Przed (`CinemaManager.ts`, fragment metody `book` oraz metody `pay`, `expireOld` i `use`):**

```typescript
const id = 'B' + (LegacyDb.sequence++);
for (const seat of seats) {
  taken.add(seat);
}
LegacyDb.BOOKINGS.set(id, [screeningId, email, phone,
  seats, types, web, total, 0, CinemaManager.clock(), null, sum]);

pay(bookingId: string, card: string | null): string {
  const b = LegacyDb.BOOKINGS.get(bookingId);
  if (b == null) {
    return 'ERROR: no booking';
  }
  const status = b[7] as number;
  if (status === 1) {
    return 'ERROR: already paid';
  } else if (status === 2) {
    return 'ERROR: already used';
  } else if (status === 3) {
    return 'ERROR: expired';
  } else if (status === 4) {
    return 'ERROR: cancelled';
  }
  if (!LegacyPaymentGateway.charge(card, b[6] as number)) {
    this.notifications.paymentDeclined(b[1] as string, bookingId);
    return 'ERROR: payment declined';
  }
  b[7] = 1;
  b[9] = card;
  const email = b[1] as string;
  const points = Math.trunc((b[10] as number) / 10);
  LegacyDb.LOYALTY.set(email, (LegacyDb.LOYALTY.get(email) ?? 0) + points);
  this.notifications.ticketsPaid(email, b[2] as string | null, bookingId, b[6] as number, points);
  return 'OK';
}

expireOld(): void {
  const now = CinemaManager.clock();
  for (const [key, b] of LegacyDb.BOOKINGS) {
    if ((b[7] as number) === 0
      && Duration.between(b[8] as LocalDateTime, now).toMinutes() >= 15) {
      b[7] = 3;
      const s = LegacyDb.SCREENINGS.get(b[0] as string)!;
      const taken = s[6] as Set<string>;
      for (const seat of b[3] as string[]) {
        taken.delete(seat);
      }
      this.notifications.bookingExpired(b[1] as string, key);
    }
  }
}

use(bookingId: string): string {
  const b = LegacyDb.BOOKINGS.get(bookingId);
  if (b == null) {
    return 'ERROR: no booking';
  }
  if ((b[7] as number) !== 1) {
    return 'ERROR: not paid';
  }
  b[7] = 2;
  return 'OK';
}
```

**Po (`Booking.ts`, nowa klasa):**

```typescript
export class Booking {
  // status: 0 = NEW, 1 = PAID, 2 = USED, 3 = EXPIRED, 4 = CANCELLED
  status = 0;
  private paidWith: string | null = null;

  constructor(
    readonly id: string,
    readonly screeningId: string,
    readonly email: string,
    readonly phone: string | null,
    readonly seats: string[],
    readonly types: string[],
    readonly web: boolean,
    readonly total: number,
    readonly createdAt: LocalDateTime,
    readonly ticketsSum: number,
  ) {}

  get card(): string | null {
    return this.paidWith;
  }

  markPaid(card: string | null): void {
    this.status = 1;
    this.paidWith = card;
  }
}
```

**Po (`BookingRepository.ts`, nowa klasa):**

```typescript
export class BookingRepository {
  nextId(): string {
    return 'B' + (LegacyDb.sequence++);
  }

  save(booking: Booking): void {
    LegacyDb.BOOKINGS.set(booking.id, booking);
  }

  /** Zwraca undefined, gdy rezerwacji nie ma - jak LegacyDb.BOOKINGS.get(). */
  find(id: string): Booking | undefined {
    return LegacyDb.BOOKINGS.get(id);
  }

  all(): Iterable<Booking> {
    return LegacyDb.BOOKINGS.values();
  }
}
```

**Po (`CinemaManager.ts`, pole, fragment metody `book` oraz metody `pay`, `expireOld` i `use`):**

```typescript
private readonly bookings = new BookingRepository();

const id = this.bookings.nextId();
for (const seat of seats) {
  taken.add(seat);
}
this.bookings.save(new Booking(id, screeningId, email, phone, seats, types, web,
  total, CinemaManager.clock(), sum));

pay(bookingId: string, card: string | null): string {
  const b = this.bookings.find(bookingId);
  if (b == null) {
    return 'ERROR: no booking';
  }
  const status = b.status;
  if (status === 1) {
    return 'ERROR: already paid';
  } else if (status === 2) {
    return 'ERROR: already used';
  } else if (status === 3) {
    return 'ERROR: expired';
  } else if (status === 4) {
    return 'ERROR: cancelled';
  }
  if (!LegacyPaymentGateway.charge(card, b.total)) {
    this.notifications.paymentDeclined(b.email, bookingId);
    return 'ERROR: payment declined';
  }
  b.markPaid(card);
  const email = b.email;
  const points = Math.trunc(b.ticketsSum / 10);
  LegacyDb.LOYALTY.set(email, (LegacyDb.LOYALTY.get(email) ?? 0) + points);
  this.notifications.ticketsPaid(email, b.phone, bookingId, b.total, points);
  return 'OK';
}

expireOld(): void {
  const now = CinemaManager.clock();
  for (const b of this.bookings.all()) {
    if (b.status === 0
      && Duration.between(b.createdAt, now).toMinutes() >= 15) {
      b.status = 3;
      const s = LegacyDb.SCREENINGS.get(b.screeningId)!;
      const taken = s[6] as Set<string>;
      for (const seat of b.seats) {
        taken.delete(seat);
      }
      this.notifications.bookingExpired(b.email, b.id);
    }
  }
}

use(bookingId: string): string {
  const b = this.bookings.find(bookingId);
  if (b == null) {
    return 'ERROR: no booking';
  }
  if (b.status !== 1) {
    return 'ERROR: not paid';
  }
  b.status = 2;
  return 'OK';
}
```

(metody `cancel`, `dailyReport` i `settlement` zmieniają się tak samo: indeksy zastępują nazwy z `Booking`)

**Uruchom:** test zielony.
**Co powiedzieć:** kompilator prowadzi tę migrację - każdy magiczny indeks staje się błędem do naprawy (to działa tylko przy włączonym `strict`/`noImplicitAny`; bez nich `b[7]` na obiekcie cicho da `any`). Magazyn zostaje globalny (`LegacyDb`), więc współdzielenie stanu między instancjami się nie zmienia. Przeniesienie mapy do instancji repozytorium zmieniłoby semantykę - to osobny krok.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s13 2 3`

### Krok 4: wycinek "raporty" - ReportService

**Zmiany:**

1. Metody `dailyReport` i `settlement` przenosimy z `CinemaManager` do nowej klasy `ReportService` (ręcznie, bo VS Code nie przenosi metod między klasami). Kod przenosimy dosłownie, tylko kwoty formatuje teraz wprost `Formats.amount`.
2. `ReportService` dostaje `BookingRepository` w konstruktorze i czyta rezerwacje wyłącznie przez nie. `CinemaManager` tworzy go w inicjalizatorze pola `reports`.
3. W `CinemaManager` zostają metody `dailyReport` i `settlement` o tych samych sygnaturach, które tylko delegują. Klienci starego API niczego nie zauważą.

**Przed (`CinemaManager.ts`, metody raportów):**

```typescript
dailyReport(day: LocalDate): string {
  let sb = '';
  sb += 'RAPORT DZIENNY ' + day.toString() + '\n';
  const byTitle = new Map<string, number[]>();
  let fees = 0;
  let tickets = 0;
  for (const b of this.bookings.all()) {
    const status = b.status;
    if (status !== 1 && status !== 2) {
      continue;
    }
    const s = LegacyDb.SCREENINGS.get(b.screeningId)!;
    if (!(s[2] as LocalDateTime).toLocalDate().equals(day)) {
      continue;
    }
    let row = byTitle.get(s[0] as string);
    if (row === undefined) {
      row = [0, 0];
      byTitle.set(s[0] as string, row);
    }
    row[0] = row[0]! + b.seats.length;
    row[1] = row[1]! + b.ticketsSum;
    fees = fees + (b.total - b.ticketsSum);
    tickets = tickets + b.seats.length;
  }
  let revenue = 0;
  // TreeMap w oryginale - tytuły posortowane
  for (const title of [...byTitle.keys()].sort()) {
    const row = byTitle.get(title)!;
    sb += title + ': ' + Math.trunc(row[0]!) + ' bil., ' + fmt(row[1]!) + '\n';
    revenue = revenue + row[1]!;
  }
  sb += 'Biletow: ' + tickets + '\n';
  sb += 'Przychod z biletow: ' + fmt(revenue) + '\n';
  sb += 'Oplaty rezerwacyjne: ' + fmt(fees) + '\n';
  sb += 'Netto (bez VAT 8%): ' + fmt(revenue / 1.08) + '\n';
  return sb;
}

settlement(title: string, week: number): string {
  let revenue = 0;
  for (const b of this.bookings.all()) {
    const status = b.status;
    const s = LegacyDb.SCREENINGS.get(b.screeningId)!;
    if ((status === 1 || status === 2) && s[0] === title) {
      revenue = revenue + b.ticketsSum;
    }
  }
  let share: number;
  if (week === 1) {
    share = revenue * 0.50;
  } else if (week === 2) {
    share = revenue * 0.40;
  } else {
    share = revenue * 0.35;
  }
  if (share < 500.00) {
    share = 500.00;
  }
  return 'ROZLICZENIE ' + title + ' tydzien ' + week + ': przychod '
    + fmt(revenue) + ', dla dystrybutora ' + fmt(share);
}
```

**Po (`ReportService.ts`, nowa klasa):**

```typescript
export class ReportService {
  private readonly bookings: BookingRepository;

  constructor(bookings: BookingRepository) {
    this.bookings = requireNonNull(bookings, 'bookings');
  }

  dailyReport(day: LocalDate): string {
    let sb = '';
    sb += 'RAPORT DZIENNY ' + day.toString() + '\n';
    const byTitle = new Map<string, number[]>();
    let fees = 0;
    let tickets = 0;
    for (const b of this.bookings.all()) {
      const status = b.status;
      if (status !== 1 && status !== 2) {
        continue;
      }
      const s = LegacyDb.SCREENINGS.get(b.screeningId)!;
      if (!(s[2] as LocalDateTime).toLocalDate().equals(day)) {
        continue;
      }
      let row = byTitle.get(s[0] as string);
      if (row === undefined) {
        row = [0, 0];
        byTitle.set(s[0] as string, row);
      }
      row[0] = row[0]! + b.seats.length;
      row[1] = row[1]! + b.ticketsSum;
      fees = fees + (b.total - b.ticketsSum);
      tickets = tickets + b.seats.length;
    }
    let revenue = 0;
    // TreeMap w oryginale - tytuły posortowane
    for (const title of [...byTitle.keys()].sort()) {
      const row = byTitle.get(title)!;
      sb += title + ': ' + Math.trunc(row[0]!) + ' bil., ' + Formats.amount(row[1]!) + '\n';
      revenue = revenue + row[1]!;
    }
    sb += 'Biletow: ' + tickets + '\n';
    sb += 'Przychod z biletow: ' + Formats.amount(revenue) + '\n';
    sb += 'Oplaty rezerwacyjne: ' + Formats.amount(fees) + '\n';
    sb += 'Netto (bez VAT 8%): ' + Formats.amount(revenue / 1.08) + '\n';
    return sb;
  }

  settlement(title: string, week: number): string {
    let revenue = 0;
    for (const b of this.bookings.all()) {
      const status = b.status;
      const s = LegacyDb.SCREENINGS.get(b.screeningId)!;
      if ((status === 1 || status === 2) && s[0] === title) {
        revenue = revenue + b.ticketsSum;
      }
    }
    let share: number;
    if (week === 1) {
      share = revenue * 0.50;
    } else if (week === 2) {
      share = revenue * 0.40;
    } else {
      share = revenue * 0.35;
    }
    if (share < 500.00) {
      share = 500.00;
    }
    return 'ROZLICZENIE ' + title + ' tydzien ' + week + ': przychod '
      + Formats.amount(revenue) + ', dla dystrybutora ' + Formats.amount(share);
  }
}
```

**Po (`CinemaManager.ts`, pole i metody delegujące):**

```typescript
private readonly reports = new ReportService(this.bookings);

dailyReport(day: LocalDate): string {
  return this.reports.dailyReport(day);
}

settlement(title: string, week: number): string {
  return this.reports.settlement(title, week);
}
```

**Uruchom:** test zielony.
**Co powiedzieć:** raporty czytają rezerwacje przez repozytorium, więc zmiana magazynu nie dotknie raportów. Kampanię kontynuujemy (zwroty, lojalność, repertuar), dopóki przynosi wartość dla planowanych zmian - nie przepisujemy wszystkiego.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s13 3 4`

### Rozwiązanie i uzasadnienie

`step4`: `CinemaManager` jest fasadą o niezmienionym publicznym API, cztery wydzielone klasy mają po jednym powodzie zmiany, a dane rezerwacji mają nazwany typ i jednego właściciela dostępu. Cztery kroki to cztery commity, a po każdym wektor zachowania jest identyczny.

### Pułapki

- "Przepiszmy to od nowa" zamiast pionowych wycinków - brak punktu, w którym system jest zielony.
- Zmiana kolejności efektów przy wydzielaniu (np. SMS przed mailem, mail przed zapisem rezerwacji) - golden master pokazuje różnicę w jednej linii.
- Poprawianie błędów "przy okazji" (np. `number` na `Decimal`, `!=` na `!==`) w kroku strukturalnym - `b == null` łapie też `undefined`, `b === null` już nie.
- Przeniesienie stanu do instancji usługi: zmiana współdzielenia i czasu życia.
- Transakcje: przykład nie zapewnia atomowości - wyjątek w `NotificationService` po zapisie rezerwacji zostawia rezerwację bez maila. To było tak samo przed zmianą, ale po wydzieleniu łatwiej to przeoczyć. Atomowość (transakcja, outbox, kompensacja) to osobna decyzja.

### Pytanie do sali

Który wycinek zrobilibyście jako następny, jeśli za tydzień dochodzi nowa zasada zwrotów?

## Scena s14. Refaktoryzacja a zmiana kontraktu - zwrot na BigDecimal

**Temat ze slajdów:** 2.1. Refaktoryzacja a inne rodzaje zmian
**Katalog:** `typescript/src/workshop/m7/s14_contractchange` · **Test:** `scripts/warsztat.sh --lang ts test m7/s14` (`S14ContractTest.test.ts`)
**Czas:** ~10 min

### W skrócie

**Co robimy:** `RefundCalculator.refund` liczy zwrot na `number` (binarny zmiennoprzecinkowy, jak `double`), a kontraktem jest też format z dwoma miejscami po przecinku. Robimy jedną czystą refaktoryzację, potem pokazujemy naiwne przejście na `Decimal`, które zmienia dwie rzeczy naraz, i na koniec zostawiamy tylko uzgodnioną zmianę.

**Zasada:** Refaktoryzacja zachowuje obserwowalne zachowanie w przyjętej granicy, a kryterium brzmi: klient nie dostrzega żadnej nieuzgodnionej różnicy. Zmiana typu, zaokrąglenia, formatu czy wyjątku to zmiana kontraktu, którą robimy i zatwierdzamy osobno od ruchów strukturalnych, a nie "przy okazji".

**Efekt:** Zachowanie świadomie się zmienia w jednym punkcie: 64.35 anulowane 2 godziny przed seansem daje 29.18 zamiast 29.17, zatwierdzone w osobnym commicie. Format "0.00" zostaje, a naiwny krok 2 nie powinien trafić do repozytorium.

**Różnica względem Javy:** tytuł sceny zostaje (to temat ze slajdów), ale w porcie `BigDecimal` to `Decimal` z decimal.js. Pułapka formatu w kroku 2 musiała dostać inną postać. W Javie `BigDecimal.ZERO` drukuje się jako `"0"`, a pozostałe kwoty zachowują skalę 2; decimal.js nie przechowuje skali, więc `toString()` psułby także zwykłe zwroty. Dlatego w TS naiwny krok 2 robi "przy okazji" dwie rzeczy: przejście `number` -> `Decimal` (zaokrąglenie HALF_UP na dokładnej wartości 29.175 -> 29.18) i krótsze obcięcie do zera guard clause `if (refund.lessThanOrEqualTo(0)) return '0';` - zero wychodzi jako `"0"` zamiast `"0.00"`. Krok 3 wraca do jednej ścieżki: `Decimal.max(..., 0).toFixed(2, Decimal.ROUND_HALF_UP)`. Oczekiwania testu są identyczne jak w Javie, zmienił się tylko komunikat asercji (`"format: '0' zamiast 0.00"`).

### Co widzimy

`RefundCalculator.refund` liczy zwrot na `number` - dokładnie jak w legacy: 100%, 50% albo 0%, minus 3.00, nie poniżej zera, zaokrąglenie `Math.round(x * 100) / 100.0`, format `toFixed(2)`. Kontraktem jest także **format**: zawsze dwa miejsca po przecinku.

```typescript
refund = refund - 3.00;
if (refund < 0) {
  refund = 0;
}
refund = Math.round(refund * 100) / 100.0;
return refund.toFixed(2);
```

### Krok 1: czysta refaktoryzacja

**Zmiany:**

1. Wydziel łańcuch `if/else` wyboru udziału do metody `private static share(minutesBeforeStart): number` (Extract Method): zamień przypisania do `refund` na `return 0`, `return 1.0`, `return 0.5`.
2. W `refund` zostaje jedno wyrażenie: `let refund = ticketsPaid * RefundCalculator.share(minutesBeforeStart) - 3.00;` - reszta metody bez zmian.

**Przed (`RefundCalculator.ts`, metoda `refund`):**

```typescript
refund(ticketsPaid: number, minutesBeforeStart: number): string {
  let refund: number;
  if (minutesBeforeStart <= 0) {
    refund = 0;
  } else if (minutesBeforeStart >= 24 * 60) {
    refund = ticketsPaid;
  } else {
    refund = ticketsPaid * 0.5;
  }
  refund = refund - 3.00;
  if (refund < 0) {
    refund = 0;
  }
  refund = Math.round(refund * 100) / 100.0;
  return refund.toFixed(2);
}
```

**Po (`RefundCalculator.ts`, metody `refund` i `share`):**

```typescript
refund(ticketsPaid: number, minutesBeforeStart: number): string {
  let refund = ticketsPaid * RefundCalculator.share(minutesBeforeStart) - 3.00;
  if (refund < 0) {
    refund = 0;
  }
  refund = Math.round(refund * 100) / 100.0;
  return refund.toFixed(2);
}

private static share(minutesBeforeStart: number): number {
  if (minutesBeforeStart <= 0) {
    return 0;
  }
  if (minutesBeforeStart >= 24 * 60) {
    return 1.0;
  }
  return 0.5;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s14` - 19 testów zielonych, łącznie z przypadkami brzegowymi (29.17 i 0.00).
**Co powiedzieć:** `x * 1.0 === x` w arytmetyce zmiennoprzecinkowej - wynik jest identyczny co do bitu. To jest refaktoryzacja.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s14 0 1`

### Krok 2: "przy okazji" number na Decimal

**Zmiany:**

1. Pokaż naiwny ruch: `share` zwraca `Decimal` (`new Decimal(0)`, `new Decimal(1)`, `new Decimal('0.5')`), dodaj stałą `FEE = new Decimal('3.00')`.
2. W `refund` licz `new Decimal(ticketsPaid).times(...).minus(RefundCalculator.FEE)` i formatuj `toFixed(2, Decimal.ROUND_HALF_UP)`.
3. "Przy okazji" skróć obcięcie do zera do guard clause `if (refund.lessThanOrEqualTo(0)) return '0';`.

**Przed:** `RefundCalculator.ts` - jak w bloku Po kroku 1.

**Po (`RefundCalculator.ts`, cały plik):**

```typescript
import { Decimal } from 'decimal.js';

export class RefundCalculator {
  private static readonly FEE = new Decimal('3.00');

  refund(ticketsPaid: number, minutesBeforeStart: number): string {
    const refund = new Decimal(ticketsPaid)
      .times(RefundCalculator.share(minutesBeforeStart))
      .minus(RefundCalculator.FEE);
    if (refund.lessThanOrEqualTo(0)) {
      return '0';
    }
    return refund.toFixed(2, Decimal.ROUND_HALF_UP);
  }

  private static share(minutesBeforeStart: number): Decimal {
    if (minutesBeforeStart <= 0) {
      return new Decimal(0);
    }
    if (minutesBeforeStart >= 24 * 60) {
      return new Decimal(1);
    }
    return new Decimal('0.5');
  }
}
```

**Uruchom:** test zwykłych zwrotów zielony, ale `byTheWayStepChangedTwoThingsAtOnce` dokumentuje dwie zmiany: 64.35 zapłacone, anulowanie 2 h przed seansem daje 29.18 zamiast 29.17, a zwrot po starcie to "0" zamiast "0.00".
**Co powiedzieć:** krok wyglądał na porządki, a zmienił dwa elementy kontraktu. Pierwszy (grosz) można uzasadnić regułą domeny, drugi (format) to czysta regresja - paragon i mail pokażą "Zwrot: 0".
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s14 1 2`

### Krok 3: świadoma decyzja

**Zmiany:**

1. Zastąp guard clause obcięciem `Decimal.max(..., 0)` przed formatowaniem - jedna ścieżka wyniku i format "0.00" wraca.
2. Różnicę groszową zatwierdź jako zmianę kontraktu: komentarz TSDoc z decyzją, nowe oczekiwanie w teście, osobny commit.

**Przed:**

```typescript
const refund = new Decimal(ticketsPaid)
  .times(RefundCalculator.share(minutesBeforeStart))
  .minus(RefundCalculator.FEE);
if (refund.lessThanOrEqualTo(0)) {
  return '0';
}
return refund.toFixed(2, Decimal.ROUND_HALF_UP);
```

**Po:**

```typescript
const refund = Decimal.max(
  new Decimal(ticketsPaid)
    .times(RefundCalculator.share(minutesBeforeStart))
    .minus(RefundCalculator.FEE),
  0);
return refund.toFixed(2, Decimal.ROUND_HALF_UP);
```

**Uruchom:** test zielony: `deliberateStepChangesOnlyTheApprovedRounding`.
**Co powiedzieć:** kryterium refaktoryzacji to "klient nie dostrzega żadnej **nieuzgodnionej** różnicy". Różnicę w groszach uzgodniliśmy, różnicy w formacie nie.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s14 2 3`

### Rozwiązanie i uzasadnienie

`step3/RefundCalculator`: `Decimal` i HALF_UP zgodnie z regułą domeny, format bez zmian. Historia commitów: refaktoryzacja (krok 1), zmiana typu i reguły zaokrąglenia jako jawna zmiana kontraktu (krok 3). Krok 2 nie powinien trafić do repozytorium.

### Pułapki

- Test tylko na "okrągłych" kwotach - `number` i `Decimal` dają ten sam wynik i zmiana przechodzi niezauważona.
- `Number.prototype.toFixed` i `Math.round(x * 100) / 100` działają na rozwinięciu binarnym: 29.175 to w pamięci 29.17499..., stąd 29.17. Ta sama pułapka co `new BigDecimal(double)` w Javie, tylko ukryta w "zwykłym" formatowaniu (`(1.005).toFixed(2)` daje `"1.00"`).
- decimal.js nie przechowuje skali: `new Decimal('0.00').toString()` to `"0"`, a `equals` porównuje tylko wartość. Format kwoty musi być jawny (`toFixed(2, ...)`), inaczej zmienia się przy pierwszym zerze albo okrągłej kwocie.
- `toFixed(2)` na `Decimal` bez trybu zaokrąglenia używa globalnego `Decimal.rounding` - ktoś może go zmienić przez `Decimal.set(...)`.
- Zmiana typu wyjątku, kolejności efektów albo formatu "bo i tak ruszamy ten kod".

### Pytanie do sali

Kto zatwierdza zmianę kontraktu o 1 grosz: programista, księgowość czy klient API?

## Scena s15. Wektor obserwowalnego zachowania - płatność za bilety

**Temat ze slajdów:** 2.1. Zachowanie widoczne z zewnątrz to więcej niż wynik metody
**Katalog:** `typescript/src/workshop/m7/s15_behaviourvector` · **Test:** `scripts/warsztat.sh --lang ts test m7/s15` (`S15ResultOnlyTest.test.ts`, `S15BehaviourVectorTest.test.ts`)
**Czas:** ~12 min

### W skrócie

**Co robimy:** Po "porządkach" kolegi `TicketCheckout.pay` wysyła mail z potwierdzeniem także klientowi z odrzuconą kartą, a test sprawdzający tylko wynik tego nie widzi. Wprowadzamy seam dla maili, naprawiamy regresję i dodajemy seam dla płatności, żeby test widział pełny wektor.

**Zasada:** Wektor obserwowalnego zachowania to wszystko, co klient może zauważyć: wynik, wyjątki (typ, komunikat, moment), stan po sukcesie i po błędzie, wywołania współpracowników z ich kolejnością, czas i granice. Test sprawdzający jeden wymiar przepuści regresję w pozostałych, dlatego granica kontraktu ma być świadomą decyzją, a nie skutkiem słabego testu.

**Efekt:** Test widzi wynik, wyjątek, maile i obciążenia karty w jednym dzienniku oraz status rezerwacji. Zachowanie świadomie się zmienia w kroku 2: przy odrzuconej karcie znika błędny mail o opłaceniu - to naprawa błędu, a nie refaktoryzacja, choć wynik metody pozostaje ten sam.

**Różnica względem Javy:** `@FunctionalInterface Mailer` i `PaymentGateway` to aliasy typów funkcyjnych, więc w teście wystarczy funkcja strzałkowa (albo pole-strzałka `MailLog.add`). Konstruktory z domyślnymi zależnościami (`this(CinemaMailer::send)`) to parametry domyślne. `Objects.requireNonNull(card, "card")` to `requireNonNull(card, 'card')` rzucające `NullPointerError`, więc w pełnym wektorze jest `wyjatek=NullPointerError: card`. `Booking.status()` to getter `status` bez settera - stan zmienia tylko `markPaid()`.

### Co widzimy

`TicketCheckout.pay` to kod **po** "porządkach" kolegi (Consolidate Duplicate Conditional Fragments): mail potwierdzający wysunięto za `if`, więc dostaje go także klient z odrzuconą kartą. Mailer i terminal są statyczne - z testu widać tylko wynik. `S15ResultOnlyTest` jest zielony dla każdego wariantu. Regresja przeszła.

```typescript
const charged = CardTerminal.charge(cardNumber, booking.amount);
if (charged) {
  booking.markPaid();
} else {
  CinemaMailer.send(booking.email, `Platnosc odrzucona ${booking.id}`);
}
CinemaMailer.send(booking.email, `Bilety ${booking.id} oplacone: ${booking.amount.toString()}`);
return charged ? 'OK' : 'DECLINED';
```

Pokaż tabelę ze slajdu 2.1: wynik, wyjątki, stan, współpracownicy, czas, granice. Które z nich ten test widzi?

### Krok 1: seam dla maili - regresja staje się widoczna

**Zmiany:**

1. Utwórz nowy plik `Mailer.ts` z aliasem typu funkcyjnego: `export type Mailer = (to: string, text: string) => void;`.
2. W `TicketCheckout` dodaj pole `private readonly mailer: Mailer;` i konstruktor z parametrem o wartości domyślnej `(to, text) => CinemaMailer.send(to, text)`, przypisywanym przez `requireNonNull(mailer, 'mailer')` (Parameterize Constructor). Dodaj import `type { Mailer }` z `./Mailer.js`.
3. W `pay` zamień oba statyczne wywołania `CinemaMailer.send(...)` na `this.mailer(...)` (te same argumenty). Logika bez zmian.

**Po (`Mailer.ts`, nowy plik):**

```typescript
/** Seam dla efektu ubocznego "wysłany mail" - w teście lambda zapisująca do dziennika. */
export type Mailer = (to: string, text: string) => void;
```

**Przed (`TicketCheckout.ts`):**

```typescript
export class TicketCheckout {
  pay(booking: Booking, card: string | null): string {
    ...
    } else {
      CinemaMailer.send(booking.email, `Platnosc odrzucona ${booking.id}`);
    }
    CinemaMailer.send(booking.email, `Bilety ${booking.id} oplacone: ${booking.amount.toString()}`);
```

**Po (`TicketCheckout.ts`):**

```typescript
import type { Mailer } from './Mailer.js';
...
export class TicketCheckout {
  private readonly mailer: Mailer;

  constructor(mailer: Mailer = (to, text) => CinemaMailer.send(to, text)) {
    this.mailer = requireNonNull(mailer, 'mailer');
  }

  pay(booking: Booking, card: string | null): string {
    ...
    } else {
      this.mailer(booking.email, `Platnosc odrzucona ${booking.id}`);
    }
    this.mailer(booking.email, `Bilety ${booking.id} oplacone: ${booking.amount.toString()}`);
    return charged ? 'OK' : 'DECLINED';
  }
}
```

Początek `pay` (sprawdzenie `card` i statusu, `CardTerminal.charge`) zostaje bez zmian.

**Uruchom:** `scripts/warsztat.sh --lang ts test m7/s15` - 23 testy zielone. `step1SeesTheRegressionThatResultOnlyTestMissed` dokumentuje, że po odrzuceniu karty idą dwa maile: "Platnosc odrzucona B1" i "Bilety B1 oplacone: 114.00".
**Co powiedzieć:** kod się nie zmienił, zmieniło się to, co widzimy. Test z samym wynikiem nie mógł tego wykryć.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s15 0 1`

### Krok 2: naprawa regresji pod ochroną testu

**Zmiany:**

1. Przenieś wysyłkę maila potwierdzającego do gałęzi sukcesu, zaraz za `booking.markPaid()`.
2. Zamień końcowe `return charged ? 'OK' : 'DECLINED';` na dwa osobne `return`: `'OK'` w gałęzi sukcesu, `'DECLINED'` po mailu o odrzuceniu. Zmienna `charged` znika, a wynik `CardTerminal.charge(...)` trafia wprost do `if`.

**Przed:**

```typescript
const charged = CardTerminal.charge(cardNumber, booking.amount);
if (charged) {
  booking.markPaid();
} else {
  this.mailer(booking.email, `Platnosc odrzucona ${booking.id}`);
}
this.mailer(booking.email, `Bilety ${booking.id} oplacone: ${booking.amount.toString()}`);
return charged ? 'OK' : 'DECLINED';
```

**Po:**

```typescript
if (CardTerminal.charge(cardNumber, booking.amount)) {
  booking.markPaid();
  this.mailer(booking.email, `Bilety ${booking.id} oplacone: ${booking.amount.toString()}`);
  return 'OK';
}
this.mailer(booking.email, `Platnosc odrzucona ${booking.id}`);
return 'DECLINED';
```

**Uruchom:** test zielony: `fromStep2MailsAreCorrect`.
**Co powiedzieć:** to naprawa błędu, nie refaktoryzacja - przywracamy kontrakt sprzed "porządków". Wynik metody się nie zmienia, zmienia się efekt uboczny.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s15 1 2`

### Krok 3: seam dla płatności i pełny wektor

**Zmiany:**

1. Utwórz nowy plik `PaymentGateway.ts` z aliasem typu funkcyjnego: `export type PaymentGateway = (card: string, amount: Money) => boolean;`.
2. W `TicketCheckout` dodaj pole `private readonly gateway: PaymentGateway;` i drugi parametr konstruktora z wartością domyślną `(card, amount) => CardTerminal.charge(card, amount)`, przypisywany przez `requireNonNull(gateway, 'gateway')`. Dodaj import `type { PaymentGateway }` z `./PaymentGateway.js`.
3. W `pay` zamień `CardTerminal.charge(cardNumber, booking.amount)` na `this.gateway(cardNumber, booking.amount)`.
4. W teście oba fałszywe obiekty zapisują do **jednej** tablicy zdarzeń.

**Po (`PaymentGateway.ts`, nowy plik):**

```typescript
import type { Money } from '../../../shared/Money.js';

/** Seam dla efektu ubocznego "obciążenie karty". */
export type PaymentGateway = (card: string, amount: Money) => boolean;
```

**Przed (`TicketCheckout.ts`):**

```typescript
constructor(mailer: Mailer = (to, text) => CinemaMailer.send(to, text)) {
  this.mailer = requireNonNull(mailer, 'mailer');
}
...
if (CardTerminal.charge(cardNumber, booking.amount)) {
```

**Po (`TicketCheckout.ts`):**

```typescript
import type { PaymentGateway } from './PaymentGateway.js';
...
private readonly mailer: Mailer;
private readonly gateway: PaymentGateway;

constructor(
  mailer: Mailer = (to, text) => CinemaMailer.send(to, text),
  gateway: PaymentGateway = (card, amount) => CardTerminal.charge(card, amount),
) {
  this.mailer = requireNonNull(mailer, 'mailer');
  this.gateway = requireNonNull(gateway, 'gateway');
}
...
if (this.gateway(cardNumber, booking.amount)) {
```

Reszta `pay` (gałąź sukcesu i odrzucenia z kroku 2) zostaje bez zmian.

**Uruchom:** test zielony: `step3ObservesTheFullVector` sprawdza wynik albo wyjątek (nazwa klasy błędu i komunikat), obciążenia i maile w jednej kolejności oraz status rezerwacji po operacji.
**Co powiedzieć:** jeden dziennik dla wszystkich współpracowników pokazuje kolejność: najpierw obciążenie, potem mail. Stan po błędzie (`NEW` po odrzuceniu) i brak efektów przy wyjątku (`wyjatek=NullPointerError: card; zdarzenia=[]`) też są częścią kontraktu.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m7/s15 2 3`

### Rozwiązanie i uzasadnienie

`step3/TicketCheckout` z dwoma seamami i test, który obserwuje pięć wymiarów wektora: wynik, wyjątek, efekty, kolejność efektów i stan. Granica kontraktu jest świadomą decyzją, a nie skutkiem zbyt słabego testu.

### Pułapki

- Test "zielony, bo nic nie sprawdza" - pokrycie linii 100%, a efekty uboczne niewidoczne.
- Osobne tablice dla maili i obciążeń - kolejność między współpracownikami ginie.
- Sprawdzanie komunikatu wyjątku bez sprawdzenia, że nie było efektów przed wyjątkiem.
- Metoda przekazana jako seam bez wiązania `this` (`new TicketCheckout(log.add)`, gdy `add` jest zwykłą metodą) - `this` jest wtedy `undefined` i test pada z innego powodu. Dlatego `MailLog.add` w teście to pole-strzałka.
- Logi: jeśli ktoś je parsuje (alerty, audyt), też należą do wektora - wtedy potrzebny kolejny seam.

### Pytanie do sali

Które elementy wektora sprawdzają testy w Waszym najważniejszym module? Czego nie widzą?

## Proponowana kolejność pokazu

**Ścieżka krótka (~85 min):** model bezpieczeństwa i najczęstsze ruchy.

1. s15 Wektor obserwowalnego zachowania, kroki 1 i 3 (~10 min) - ustawia język na cały moduł
2. s01 Break Dependencies, kroki 1, 3 i 4 (~15 min)
3. s02 Extract Method Object (~12 min)
4. s07 Remove Arrowhead, krok 1 i 3 z naiwnym ruchem na żywo (~8 min)
5. s06 Introduce Parameter Object, kroki 1 i 3 (~8 min)
6. s14 Refaktoryzacja a zmiana kontraktu (~10 min)
7. s13 Remove God Class, kroki 1 i 3 (~20 min)

**Ścieżka pełna (~200 min):** kolejność slajdów modułu.

1. Model bezpieczeństwa: s15, s14 (~22 min)
2. Zależności i struktura: s01, s02, s03, s04, s05 (~69 min)
3. Sygnatury i warunki: s06, s07, s08, s09 (~40 min)
4. Klasy i API: s13, s10, s11, s12 (~58 min)

Po s05 i po s09 zrób przerwę na pytania. Sceny s03, s05, s09, s11 i s12 dobrze nadają się na samodzielną pracę uczestników, jeśli brakuje czasu na pokaz (treść zadań: katalog `zadania`, plik modułu 7).

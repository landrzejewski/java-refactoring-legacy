# Moduł 9. Od monolitu spaghetti do modularnego monolitu - warsztat CineLegacy (TypeScript): przewodnik prowadzącego

Sześć scen pokazuje, jak podzielić istniejący system na moduły bez przepisywania go i bez rozbijania na mikroserwisy. Pracujemy w jednej aplikacji z jedną bazą danych. Pierwsze pięć scen ćwiczy po jednej decyzji: podział katalogów na moduły, własność tabel, granice modeli, granicę transakcji i komunikację przez zdarzenia. Szósta składa je w kampanię na całym CineLegacy, chronioną tym samym golden masterem co stary system.

Moduł korzysta z pojęć projektowania sterowanego dziedziną (DDD): kontekst ograniczony, język opublikowany, warstwa antykorupcyjna, agregat, zdarzenie domenowe. Każde z nich jest tu odpowiedzią na konkretny problem w kodzie, a nie celem samym w sobie.

Kod scen leży w `typescript/src/workshop/m9/`, a testy vitest w `typescript/test/workshop/m9/`. W TypeScripcie moduł to katalog. Kompilator nie ma odpowiednika widoczności pakietowej, więc granice trzeba zapisać w plikach `index.ts` i pilnować ich testem albo linterem. Pozostałe różnice opisują akapity **Różnica względem Javy** w scenach.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh --lang ts list m9         # sceny modułu i ich kroki
scripts/warsztat.sh --lang ts test m9/s01     # testy jednej sceny
scripts/warsztat.sh --lang ts test m9         # wszystkie sceny modułu
scripts/warsztat.sh --lang ts diff m9/s02 0 1 # co zmienia krok 1 względem start
scripts/warsztat.sh --lang ts next m9/s01     # następny krok do start + podsumowanie zmian
scripts/warsztat.sh prev                      # krok wstecz (język i scena zapamiętane)
scripts/warsztat.sh --lang ts reset m9/s01    # przywraca start z repozytorium
```

- Każda scena ma dwa rodzaje testów. Test równoważności pilnuje, że klient widzi to samo. Test architektury pokazuje, co naprawdę się zmieniło: kto od kogo zależy i kto zna którą tabelę.
- Mapę zależności rysuje `m9/tools/ModuleMap.ts`, jeden krótki plik bez żadnej biblioteki. Moduł to podkatalog wariantu sceny razem z jego podkatalogami. Narzędzie czyta importy względne, także `import type`, bo zależność od typu też jest zależnością. W projekcie produkcyjnym użyj gotowych narzędzi: dependency-cruiser, reguły `import/no-restricted-paths` z eslint-plugin-import, eslint-plugin-boundaries albo osobnych paczek npm (workspaces) z polem `exports` w `package.json`.
- Vitest nie sprawdza typów. Po zmianach na żywo uruchom też `npm run typecheck` w katalogu `typescript`.
- Przed każdą sceną narysuj na tablicy moduły i strzałki z pierwszego testu architektury. Po ostatnim kroku narysuj je ponownie.
- Testy opisujące stan `start` są pomijane, gdy w `start` leży już późniejszy krok. To zamierzone.

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Katalog | Czas |
| --- | --- | --- | --- | --- |
| s01 | 9.3. Pakiety według biznesu, a nie według techniki; 9.3. API modułu mówi, co zrobić, a nie jak zapisać | 3 | `m9/s01_packagebymodule` | ~15 min |
| s02 | 9.6. Jedna baza danych też potrzebuje granic; 9.6. Wzorce modularności przy jednej bazie | 3 | `m9/s02_tableownership` | ~18 min |
| s03 | 9.5. Kontekst ograniczony: gdzie słowo ma jedno znaczenie; 9.5. Mapa kontekstów: kto od kogo zależy | 3 | `m9/s03_boundedcontexts` | ~18 min |
| s04 | 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność; 9.7. Agregat wyznacza granicę transakcji | 3 | `m9/s04_aggregate` | ~20 min |
| s05 | 9.8. Zdarzenia odwracają zależność między modułami; 9.8. Skrzynka nadawcza: nie zgub zdarzenia i nie policz go dwa razy | 3 | `m9/s05_domainevents` | ~20 min |
| s06 | 9.9. CineLegacy krok po kroku; 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes) | 4 | `m9/s06_modularmonolith` | ~35 min |

## Scena s01. Pakiety według modułów zamiast warstw technicznych

**Temat ze slajdów:** 9.3. Pakiety według biznesu, a nie według techniki; 9.3. API modułu mówi, co zrobić, a nie jak zapisać
**Katalog:** `typescript/src/workshop/m9/s01_packagebymodule` · **Test:** `scripts/warsztat.sh --lang ts test m9/s01`
**Czas:** ~15 min

### W skrócie

**Co robimy:** Mała aplikacja kina ma katalogi `model`, `repository` i `service`. Przenosimy te same klasy do katalogów `repertoire`, `sales` i `loyalty`, a potem nadajemy każdemu z nich publiczne API w `index.ts` i ukrywamy resztę.

**Zasada:** Moduł powinien grupować to, co zmienia się razem. Podział na warstwy grupuje klasy podobne technicznie, więc jedna zmiana biznesowa dotyka każdego katalogu, a niemal każdą klasę musi widzieć ktoś spoza jej katalogu. Podział na moduły biznesowe pozwala ukryć wnętrze i zobaczyć prawdziwe zależności.

**Efekt:** Sprzedaż zna trzy typy sąsiadów zamiast ich repozytoriów, a test architektury nie pozwala sięgnąć głębiej. Wyniki dla klienta są takie same.

**Różnica względem Javy:** w Javie repozytoria w kroku 3 tracą słowo `public` i obcy pakiet ich nie skompiluje. TypeScript nie ma widoczności pakietowej: wszystko, co ma `export`, da się zaimportować z każdego pliku. Moduł wystawia więc `index.ts`, wnętrze leży w `internal/`, a granicy pilnuje test architektury. Zamiast testu z refleksją jest `step3HidesRepositoriesFromOtherModules`: w kroku 2 sprzedaż ma trzy importy z pominięciem `index.ts`, w kroku 3 ani jednego. W produkcji robi to reguła lintera (`import/no-restricted-paths`) albo dependency-cruiser. Najmocniejszą granicę dają osobne paczki z polem `exports`: przy ustawieniu `nodenext` import pliku spoza tej listy odrzucają i kompilator, i Node.

### Co widzimy

W `start` strzałki między katalogami wyglądają porządnie: `service -> repository -> model`. Nie mówią jednak nic o biznesie. Tymczasem `SalesService` zmienia liczbę wolnych miejsc i sama nalicza punkty:

```typescript
sell(screeningId: string, email: string, tickets: number): string {
  const screening: Screening | undefined = this.screenings.find(screeningId);
  if (screening === undefined) {
    return `ERROR: no screening ${screeningId}`;
  }
  if (screening.freeSeats < tickets) {
    return `ERROR: only ${screening.freeSeats} seats left`;
  }
  this.screenings.save(screening.withFreeSeats(screening.freeSeats - tickets));
  let total = screening.price.times(tickets);
  if (tickets >= 10) {
    total = total.minus(total.percent(10));
  }
  const sale: Sale = { screeningId, email, tickets, total };
  this.sales.add(sale);
  const earned = Math.trunc(total.amount.toNumber() / 10);
  this.loyalty.save(email, this.loyalty.find(email) + earned);
  return `SOLD ${screening.title} x${tickets} ${total.toString()}, points +${earned}`;
}
```

Reguła „punkt za każde pełne 10 zł” należy do programu lojalnościowego, ale mieszka w sprzedaży. Nic przed tym nie chroni: repozytoria są eksportowane, bo potrzebują ich serwisy, a eksport widzi każdy plik w projekcie.

### Krok 1: te same klasy w katalogach biznesowych

**Zmiany:**

1. Pliki przenosimy w eksploratorze VS Code i zgadzamy się na aktualizację importów (Update imports): `Screening`, `ScreeningRepository` i `RepertoireService` do `repertoire`; `Sale`, `SaleRepository` i `SalesService` do `sales`; `LoyaltyRepository` i `LoyaltyService` do `loyalty`.
2. Treść metod się nie zmienia. Zmieniają się tylko katalogi i ścieżki importów, dlatego ten krok może być osobnym, łatwym do przejrzenia commitem.
3. Importy w `SalesService` zaczynają pokazywać problem: sprzedaż używa repozytoriów dwóch innych modułów.

**Przed (`service/SalesService.ts`, importy):**

```typescript
import type { Sale } from '../model/Sale.js';
import type { Screening } from '../model/Screening.js';
import type { LoyaltyRepository } from '../repository/LoyaltyRepository.js';
import type { SaleRepository } from '../repository/SaleRepository.js';
import type { ScreeningRepository } from '../repository/ScreeningRepository.js';
```

**Po (`sales/SalesService.ts`, importy):**

```typescript
import type { LoyaltyRepository } from '../loyalty/LoyaltyRepository.js';
import type { Screening } from '../repertoire/Screening.js';
import type { ScreeningRepository } from '../repertoire/ScreeningRepository.js';
import type { Sale } from './Sale.js';
import type { SaleRepository } from './SaleRepository.js';
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s01` - 24 testy zielone.
**Co powiedzieć:** przeniesienie plików niczego jeszcze nie naprawia, ale ujawnia prawdę. W układzie warstwowym import repozytorium był normą, a w układzie modułowym jest sygnałem, że ktoś sięga do cudzego wnętrza.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s01 0 1`

### Krok 2: każdy moduł dostaje publiczne API

**Zmiany:**

1. `RepertoireService` i `LoyaltyService` stają się klasami wejściowymi modułów: `Repertoire` i `Loyalty`. Dochodzą do nich operacje, których potrzebuje sprzedaż: `offer`, `takeSeats`, `award`.
2. Reguła naliczania punktów przechodzi do `Loyalty.award` (Move Method, ręcznie), czyli do modułu, który jest jej właścicielem.
3. Repertuar nie oddaje swojego `Screening`, tylko mały obiekt `ScreeningOffer` z danymi potrzebnymi do sprzedaży.
4. `Sales` prosi sąsiadów o wykonanie operacji, zamiast zmieniać ich dane.

**Przed (`sales/SalesService.ts`):**

```typescript
sell(screeningId: string, email: string, tickets: number): string {
  const screening: Screening | undefined = this.screenings.find(screeningId);
  if (screening === undefined) {
    return `ERROR: no screening ${screeningId}`;
  }
  if (screening.freeSeats < tickets) {
    return `ERROR: only ${screening.freeSeats} seats left`;
  }
  this.screenings.save(screening.withFreeSeats(screening.freeSeats - tickets));
  let total = screening.price.times(tickets);
  if (tickets >= 10) {
    total = total.minus(total.percent(10));
  }
  const sale: Sale = { screeningId, email, tickets, total };
  this.sales.add(sale);
  const earned = Math.trunc(total.amount.toNumber() / 10);
  this.loyalty.save(email, this.loyalty.find(email) + earned);
  return `SOLD ${screening.title} x${tickets} ${total.toString()}, points +${earned}`;
}
```

**Po (`sales/Sales.ts`):**

```typescript
sell(screeningId: string, email: string, tickets: number): string {
  const offer: ScreeningOffer | undefined = this.repertoire.offer(screeningId);
  if (offer === undefined) {
    return `ERROR: no screening ${screeningId}`;
  }
  if (offer.freeSeats < tickets) {
    return `ERROR: only ${offer.freeSeats} seats left`;
  }
  this.repertoire.takeSeats(screeningId, tickets);
  let total = offer.price.times(tickets);
  if (tickets >= 10) {
    total = total.minus(total.percent(10));
  }
  this.sales.add({ screeningId, email, tickets, total });
  const earned = this.loyalty.award(email, total);
  return `SOLD ${offer.title} x${tickets} ${total.toString()}, points +${earned}`;
}
```

**Po (`repertoire/Repertoire.ts`):**

```typescript
offer(screeningId: string): ScreeningOffer | undefined {
  const screening = this.screenings.find(screeningId);
  return screening === undefined ? undefined
    : { title: screening.title, price: screening.price, freeSeats: screening.freeSeats };
}

takeSeats(screeningId: string, seats: number): void {
  const screening = this.screenings.find(screeningId)!;
  this.screenings.save(screening.withFreeSeats(screening.freeSeats - seats));
}
```

**Po (`loyalty/Loyalty.ts`):**

```typescript
award(email: string, spent: Money): number {
  const earned = Math.trunc(spent.amount.toNumber() / 10);
  this.repository.save(email, this.repository.find(email) + earned);
  return earned;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s01`
**Co powiedzieć:** granica odpowiedzialności przebiega tam, gdzie podejmuje się decyzję. Sprzedaż decyduje o cenie, repertuar o miejscach, program lojalnościowy o punktach. Operacja `award` mówi, co ma się stać, a nie jak to zapisać.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s01 1 2`

### Krok 3: wnętrze modułu znika z widoku

**Zmiany:**

1. Każdy moduł dostaje plik `index.ts`, który eksportuje tylko jego publiczne API. Sąsiedzi i `CinemaApp` importują wyłącznie z `index.ts`.
2. Repozytoria oraz typy `Screening` i `Sale` przechodzą do podkatalogów `internal`. Ich kod się nie zmienia, ale `index.ts` ich nie eksportuje.
3. Moduł sam tworzy swoje repozytorium, więc `CinemaApp` łączy już tylko trzy publiczne klasy.
4. `S01ArchitectureTest` zapisuje listę dozwolonych zależności i sprawdza metodą `deepImports()`, że nikt nie omija `index.ts`. Każda nowa zależność wymaga zmiany testu, czyli świadomej decyzji.

**Przed (`CinemaApp.ts`):**

```typescript
private readonly repertoireModule = new Repertoire(new ScreeningRepository());

private readonly loyalty = new Loyalty(new LoyaltyRepository());

private readonly sales = new Sales(this.repertoireModule, this.loyalty, new SaleRepository());
```

**Po (`CinemaApp.ts`):**

```typescript
private readonly repertoireModule = new Repertoire();

private readonly loyalty = new Loyalty();

private readonly sales = new Sales(this.repertoireModule, this.loyalty);
```

**Przed (`sales/Sales.ts`, importy):**

```typescript
import type { Loyalty } from '../loyalty/Loyalty.js';
import type { Repertoire } from '../repertoire/Repertoire.js';
import type { ScreeningOffer } from '../repertoire/ScreeningOffer.js';
import type { SaleRepository } from './SaleRepository.js';
```

**Po (`sales/Sales.ts`, importy):**

```typescript
import type { Loyalty } from '../loyalty/index.js';
import type { Repertoire, ScreeningOffer } from '../repertoire/index.js';
import { SaleRepository } from './internal/SaleRepository.js';
```

**Po (nowy plik `repertoire/index.ts`):**

```typescript
// Publiczne API modułu repertuaru. Inne moduły importują tylko z tego pliku.
export { Repertoire } from './Repertoire.js';
export type { ScreeningOffer } from './ScreeningOffer.js';
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s01`
**Co powiedzieć:** to najtańsza granica, jaką mamy. Nie wymaga frameworka ani osobnego wdrożenia. Pamiętajcie jednak, że `internal` to dla kompilatora zwykła nazwa katalogu. Usuńcie test architektury i po miesiącu ktoś zaimportuje repozytorium, bo edytor sam to podpowie. Dopiero teraz można zmienić repozytorium bez pytania innych zespołów.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s01 2 3`

### Rozwiązanie i uzasadnienie

Moduł ma jedno wejście, ukryte wnętrze i listę dozwolonych zależności. Warstwy nie znikają: w większym module `domain`, `application` i `infrastructure` mogą być jego podkatalogami. Zmienia się kolejność podziału: najpierw biznes, potem technika.

### Pułapki

- Katalog `common` albo `shared`, do którego trafia wszystko, co nie pasuje gdzie indziej. Po roku zależą od niego wszyscy.
- API modułu, które ma tyle metod, ile repozytorium. To nadal dostęp do tabeli, tylko pod inną nazwą.
- Podział według rzeczowników („moduł Klient”), a nie według obszarów decyzji. Klient występuje prawie w każdym module, w każdym z innego powodu.
- `index.ts` z instrukcjami `export *`, który wystawia całe wnętrze. Wtedy import przez `index.ts` niczego już nie chroni.
- Moduły, które importują się nawzajem przez `index.ts`. Import wartości wczytuje cały moduł, więc cykl może skończyć się błędem `ReferenceError` przy starcie, zależnie od kolejności ładowania. `import type` znika po kompilacji i tego nie powoduje.
- Alias ścieżki, np. `@app/loyalty/...`, który omija regułę sprawdzającą tylko importy względne. `ModuleMap` też go nie zobaczy.

### Pytanie do sali

Weźcie ostatnią zmianę biznesową z Waszego projektu. Ilu katalogów dotknęła? Ilu by dotknęła przy podziale na moduły?

## Scena s02. Jedna baza danych, jeden właściciel tabeli

**Temat ze slajdów:** 9.6. Jedna baza danych też potrzebuje granic; 9.6. Wzorce modularności przy jednej bazie
**Katalog:** `typescript/src/workshop/m9/s02_tableownership` · **Test:** `scripts/warsztat.sh --lang ts test m9/s02`
**Czas:** ~18 min

### W skrócie

**Co robimy:** Trzy moduły nie mają między sobą ani jednego importu, a mimo to nie da się ich zmieniać osobno, bo piszą do tych samych tabel. Najpierw porządkujemy zapis, potem odczyt, a na końcu dzielimy bazę na schematy.

**Zasada:** We wspólnej bazie granicą modułu jest **własność tabeli**. Dokładnie jeden moduł może ją zmieniać i znać jej kolumny. Pozostałe proszą go o operację albo czytają dane, które opublikował. Nie trzeba do tego dzielić bazy na kilka serwerów.

**Efekt:** Każdą tabelę zna jeden moduł, a próba użycia cudzej kończy się błędem. Zmiana kolumny w `bookings` przestaje zagrażać raportom.

**Różnica względem Javy:** moduły importują sąsiadów przez `import type`, bo współpracownika dostają w konstruktorze. Taki import znika po kompilacji, ale zależność pozostaje i `ModuleMap` ją liczy. Wiersz `Row` trzyma wartości typu `string | number`, a metody `text` i `number` tylko zawężają typ przez `as`. Literówki w nazwie kolumny kompilator więc nie wykryje, co dobrze pokazuje, ile kosztuje znajomość cudzej tabeli.

### Co widzimy

Test architektury pokazuje zero zależności między modułami w `start`. Druga mapa, kto dotyka której tabeli, wygląda inaczej:

| Moduł | `bookings` | `loyalty_points` |
| --- | --- | --- |
| sales | odczyt i zapis | **zapis** |
| loyalty | **odczyt i zapis** | odczyt i zapis |
| reporting | **odczyt** | - |

Sprzedaż sama nalicza punkty w cudzej tabeli:

```typescript
pay(bookingId: string): string {
  const booking = this.database.table('bookings').find(bookingId)!;
  if (booking.text('status') !== 'NEW') {
    return `ERROR: ${booking.text('status')}`;
  }
  booking.set('status', 'PAID');
  // sprzedaż zna regułę naliczania punktów i pisze do tabeli programu lojalnościowego
  const account = this.database.table('loyalty_points').findOrCreate(booking.text('email'));
  account.set('points', account.number('points') + Math.trunc(booking.number('amount') / 10));
  return `PAID ${booking.number('amount')}`;
}
```

Program lojalnościowy zmienia kwotę i status cudzej rezerwacji:

```typescript
payWithPoints(bookingId: string): string {
  const booking = this.database.table('bookings').find(bookingId)!;
  if (booking.text('status') !== 'NEW') {
    return `ERROR: ${booking.text('status')}`;
  }
  const account = this.database.table('loyalty_points').findOrCreate(booking.text('email'));
  if (account.number('points') < Loyalty.FREE_TICKET) {
    return 'ERROR: not enough points';
  }
  account.set('points', account.number('points') - Loyalty.FREE_TICKET);
  // program lojalnościowy sam zmienia kwotę i status cudzej rezerwacji
  booking.set('amount', 0).set('status', 'PAID');
  return 'PAID WITH POINTS';
}
```

Reguła „opłacić można tylko nową rezerwację” istnieje więc w dwóch modułach, a żadne narzędzie nie pokaże, że są od siebie zależne.

### Krok 1: do tabeli pisze tylko właściciel

**Zmiany:**

1. `Loyalty` dostaje operacje `award` i `spendForFreeTicket`. Tylko one zmieniają tabelę `loyalty_points`.
2. `payWithPoints` przechodzi z programu lojalnościowego do sprzedaży (Move Method, ręcznie), bo to sprzedaż odpowiada za status rezerwacji.
3. `Sales` dostaje `Loyalty` w konstruktorze. Ukryta zależność przez bazę zamienia się w jawny import.

**Przed (`sales/Sales.ts`):**

```typescript
pay(bookingId: string): string {
  const booking = this.database.table('bookings').find(bookingId)!;
  if (booking.text('status') !== 'NEW') {
    return `ERROR: ${booking.text('status')}`;
  }
  booking.set('status', 'PAID');
  // sprzedaż zna regułę naliczania punktów i pisze do tabeli programu lojalnościowego
  const account = this.database.table('loyalty_points').findOrCreate(booking.text('email'));
  account.set('points', account.number('points') + Math.trunc(booking.number('amount') / 10));
  return `PAID ${booking.number('amount')}`;
}
```

**Po (`sales/Sales.ts`):**

```typescript
pay(bookingId: string): string {
  const booking = this.database.table('bookings').find(bookingId)!;
  if (booking.text('status') !== 'NEW') {
    return `ERROR: ${booking.text('status')}`;
  }
  booking.set('status', 'PAID');
  this.loyalty.award(booking.text('email'), booking.number('amount'));
  return `PAID ${booking.number('amount')}`;
}

payWithPoints(bookingId: string): string {
  const booking = this.database.table('bookings').find(bookingId)!;
  if (booking.text('status') !== 'NEW') {
    return `ERROR: ${booking.text('status')}`;
  }
  if (!this.loyalty.spendForFreeTicket(booking.text('email'))) {
    return 'ERROR: not enough points';
  }
  booking.set('amount', 0).set('status', 'PAID');
  return 'PAID WITH POINTS';
}
```

**Przed (`loyalty/Loyalty.ts`):**

```typescript
payWithPoints(bookingId: string): string {
  const booking = this.database.table('bookings').find(bookingId)!;
  if (booking.text('status') !== 'NEW') {
    return `ERROR: ${booking.text('status')}`;
  }
  const account = this.database.table('loyalty_points').findOrCreate(booking.text('email'));
  if (account.number('points') < Loyalty.FREE_TICKET) {
    return 'ERROR: not enough points';
  }
  account.set('points', account.number('points') - Loyalty.FREE_TICKET);
  // program lojalnościowy sam zmienia kwotę i status cudzej rezerwacji
  booking.set('amount', 0).set('status', 'PAID');
  return 'PAID WITH POINTS';
}
```

**Po (`loyalty/Loyalty.ts`):**

```typescript
award(email: string, spent: number): void {
  this.account(email).set('points', this.points(email) + Math.trunc(spent / 10));
}

spendForFreeTicket(email: string): boolean {
  if (this.points(email) < Loyalty.FREE_TICKET) {
    return false;
  }
  this.account(email).set('points', this.points(email) - Loyalty.FREE_TICKET);
  return true;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s02` - 24 testy zielone.
**Co powiedzieć:** liczba zależności w kodzie wzrosła z zera do jednej i to jest postęp. Wcześniej też istniała, tylko nikt jej nie widział. Zapis porządkujemy pierwszy, bo to on psuje dane.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s02 0 1`

### Krok 2: także odczyt idzie przez właściciela

**Zmiany:**

1. Sprzedaż publikuje odczyt `paidBookings()`, który zwraca obiekty `PaidBooking` z dwoma polami `readonly`.
2. `Reports` korzysta z tego odczytu zamiast z tabeli. Nie zna już nazw kolumn ani wartości statusu.

**Przed (`reporting/Reports.ts`):**

```typescript
revenue(): string {
  let count = 0;
  let sum = 0;
  for (const booking of this.database.table('bookings').all()) {
    if (booking.text('status') === 'PAID') {
      count++;
      sum += booking.number('amount');
    }
  }
  return `${count} paid, revenue ${sum}`;
}
```

**Po (`reporting/Reports.ts`):**

```typescript
revenue(): string {
  const paid: readonly PaidBooking[] = this.sales.paidBookings();
  const sum = paid.reduce((total, booking) => total + booking.amount, 0);
  return `${paid.length} paid, revenue ${sum}`;
}
```

**Po (`sales/Sales.ts`, nowa metoda):**

```typescript
paidBookings(): readonly PaidBooking[] {
  return this.database.table('bookings').all()
    .filter((booking) => booking.text('status') === 'PAID')
    .map((booking) => ({ bookingId: booking.text('id'), amount: booking.number('amount') }));
}
```

**Po (nowy plik `sales/PaidBooking.ts`):**

```typescript
/** Opublikowany odczyt sprzedaży: tyle o opłaconej rezerwacji wolno wiedzieć innym modułom. */
export interface PaidBooking {
  readonly bookingId: string;
  readonly amount: number;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s02`
**Co powiedzieć:** `PaidBooking` to kontrakt, a tabela to szczegół. Przy dużych raportach wołanie metody może być za wolne. Wtedy właściciel publikuje widok SQL albo osobną tabelę odczytową. Zasada się nie zmienia: kształt danych obiecuje właściciel, a nie ten, kto czyta.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s02 1 2`

### Krok 3: schemat dla każdego modułu

**Zmiany:**

1. Powstaje `Schema`: fragment wspólnej bazy z listą tabel jednego modułu. Próba użycia innej tabeli rzuca `IllegalStateError` z czytelnym komunikatem.
2. Moduły dostają w konstruktorze `Schema` zamiast `Database`. Baza jest nadal jedna, a tabele mają przedrostek modułu.
3. Uprawnienia przydziela `CinemaApp`, czyli jedno miejsce składania aplikacji.

**Przed (`CinemaApp.ts`):**

```typescript
private readonly loyalty = new Loyalty(this.database);

private readonly sales = new Sales(this.database, this.loyalty);
```

**Po (`CinemaApp.ts`):**

```typescript
private readonly loyalty = new Loyalty(new Schema(this.database, 'loyalty', 'loyalty_points'));

private readonly sales = new Sales(new Schema(this.database, 'sales', 'bookings'), this.loyalty);
```

**Po (nowy plik `Schema.ts`):**

```typescript
export class Schema {
  private readonly tables: ReadonlySet<string>;

  constructor(private readonly database: Database, private readonly module: string, ...tables: string[]) {
    this.tables = new Set(tables);
  }

  table(name: string): Table {
    if (!this.tables.has(name)) {
      throw new IllegalStateError(`module ${this.module} does not own table ${name}`);
    }
    return this.database.table(`${this.module}.${name}`);
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s02`
**Co powiedzieć:** w prawdziwej bazie to osobny schemat i osobny użytkownik dla każdego modułu. Jedna transakcja nadal może objąć kilka schematów, więc nie płacimy ceny systemu rozproszonego, a granica jest pilnowana przez samą bazę.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s02 2 3`

### Rozwiązanie i uzasadnienie

Kolejność ma znaczenie: najpierw zapis, potem odczyt, na końcu uprawnienia. Po każdym kroku system działa i można przerwać pracę. Gdyby kiedyś moduł miał dostać własną bazę, najtrudniejsza część byłaby już zrobiona.

### Pułapki

- Klucze obce między schematami modułów. Pilnują spójności, ale wiążą migracje i kolejność usuwania danych. Na granicy modułu zwykle wystarcza identyfikator bez klucza obcego.
- Zapytanie z `JOIN` przez tabele kilku modułów, ukryte w raporcie albo w narzędziu analitycznym. Test architektury kodu go nie zobaczy, a uprawnienia w bazie tak.
- Wyzwalacze i procedury składowane, które piszą do cudzych tabel.
- Zakaz odczytu bez alternatywy. Jeśli właściciel nie publikuje potrzebnych danych, ktoś obejdzie regułę.

### Pytanie do sali

Którą tabelę w Waszym systemie zmienia najwięcej modułów? Kto powinien być jej właścicielem i skąd to wiecie?

## Scena s03. Konteksty ograniczone - trzy znaczenia słowa „seans”

**Temat ze slajdów:** 9.5. Kontekst ograniczony: gdzie słowo ma jedno znaczenie; 9.5. Mapa kontekstów: kto od kogo zależy
**Katalog:** `typescript/src/workshop/m9/s03_boundedcontexts` · **Test:** `scripts/warsztat.sh --lang ts test m9/s03`
**Czas:** ~18 min

### W skrócie

**Co robimy:** Jedna klasa `Screening` służy repertuarowi, sprzedaży i rozliczeniom z dystrybutorem. Dajemy każdemu obszarowi własny model, a potem ustalamy, kto jest źródłem danych i jak inni je tłumaczą.

**Zasada:** **Kontekst ograniczony** to obszar, w którym słowa i modele mają jedno znaczenie. To samo słowo w innym kontekście może znaczyć co innego i wtedy zasługuje na osobny model. Na granicy kontekstów model się **tłumaczy**, a nie współdzieli.

**Efekt:** Sprzedaż mówi o cenie i dopłacie, rozliczenia o dystrybutorze i tytule z umowy, repertuar o plakacie. Zmiana w jednym obszarze nie wymaga uzgodnień z pozostałymi.

**Różnica względem Javy:** `PricedScreening` i `LicensedScreening` są w Javie prywatne dla pakietu. Tutaj są eksportowane, bo potrzebuje ich sąsiedni plik, a o tym, że nikt obcy ich nie używa, mówi `S03ContextMapTest`. Metody tłumaczące to nieeksportowane funkcje modułu. Typowanie jest strukturalne: dwa typy o takich samych polach są dla kompilatora wymienne, nawet jeśli pochodzą z różnych kontekstów. Tutaj modele mają różne pola, więc pomyłkę widać od razu. Przy bliźniaczych kształtach pomaga pole prywatne w klasie albo typ z dodatkowym znacznikiem (branded type). Brak tytułu oryginalnego to `undefined`, a wybór tytułu z umowy zapisuje operator `??`.

### Co widzimy

`start/model/Screening` ma pola trzech działów i dwie reguły, które nie mają ze sobą nic wspólnego. Najciekawsza jest flaga `special`:

```typescript
get isSpecial(): boolean {
  return this.row.special;
}

price(seatRow: number): Money {
  let price = this.basePrice();
  if (seatRow >= this.row.vipFromRow) {
    price = price.plus(Money.of('10.00'));
  }
  return this.isSpecial ? price.plus(Money.of('5.00')) : price;
}

distributorPercent(): number {
  if (this.isSpecial || this.row.week === 1) {
    return 50;
  }
  return this.row.week === 2 ? 40 : 35;
}
```

Dla repertuaru `special` oznacza spotkanie z gościem, dla sprzedaży dopłatę 5 zł, a dla rozliczeń stałą stawkę 50%. Gdy marketing zechce pokaz z gościem bez dopłaty, trzeba będzie rozplątać trzy znaczenia jednego słowa.

### Krok 1: własne modele sprzedaży i rozliczeń

**Zmiany:**

1. W sprzedaży powstaje `PricedScreening` z ceną bazową, progiem VIP i dopłatą. Reguła `price` przechodzi do niego ze wspólnej klasy.
2. W rozliczeniach powstaje `LicensedScreening` z dystrybutorem, tytułem z umowy i tygodniem licencji. Przechodzi do niego `distributorPercent`.
3. Każdy moduł ma małą funkcję tłumaczącą (`priced`, `licensed`), która zamienia wspólny `Screening` na własny model. Wspólna klasa traci obie reguły.

**Przed (`sales/Sales.ts`):**

```typescript
ticketPrice(screeningId: string, row: number): string {
  const screening = new Screening(ScreeningTable.find(screeningId));
  return screening.price(row).toString();
}
```

**Po (`sales/Sales.ts`):**

```typescript
ticketPrice(screeningId: string, row: number): string {
  return priced(new Screening(ScreeningTable.find(screeningId))).priceFor(row).toString();
}

function priced(screening: Screening): PricedScreening {
  return new PricedScreening(basePrice(screening.format), screening.vipFromRow,
    screening.isSpecial ? Money.of('5.00') : Money.ZERO);
}

function basePrice(format: string): Money {
  switch (format) {
    case '2D':
      return Money.of('25.00');
    case '3D':
      return Money.of('32.00');
    default:
      return Money.of('40.00');
  }
}
```

**Po (nowy plik `sales/PricedScreening.ts`):**

```typescript
/** Seans w języku sprzedaży: ma cenę, próg miejsc VIP i dopłatę za wydarzenie. */
export class PricedScreening {
  constructor(
    readonly basePrice: Money,
    readonly vipFromRow: number,
    readonly eventSurcharge: Money,
  ) {}

  priceFor(seatRow: number): Money {
    const price = seatRow >= this.vipFromRow ? this.basePrice.plus(Money.of('10.00')) : this.basePrice;
    return price.plus(this.eventSurcharge);
  }
}
```

**Przed (`settlement/Settlements.ts`):**

```typescript
settle(screeningId: string, revenue: Money): string {
  const screening = new Screening(ScreeningTable.find(screeningId));
  const title = screening.originalTitle ?? screening.title;
  return `${screening.distributor}: ${title} ${revenue.percent(screening.distributorPercent()).toString()}`;
}
```

**Po (`settlement/Settlements.ts`):**

```typescript
settle(screeningId: string, revenue: Money): string {
  const screening = licensed(new Screening(ScreeningTable.find(screeningId)));
  return `${screening.distributor}: ${screening.contractTitle} ${screening.distributorShare(revenue).toString()}`;
}

function licensed(screening: Screening): LicensedScreening {
  return new LicensedScreening(screening.distributor, screening.originalTitle ?? screening.title,
    screening.week, screening.isSpecial);
}
```

**Po (nowy plik `settlement/LicensedScreening.ts`):**

```typescript
/** Seans w języku rozliczeń: ma dystrybutora, tytuł z umowy i tydzień licencji. Nie wie nic o sali ani cenie. */
export class LicensedScreening {
  constructor(
    readonly distributor: string,
    readonly contractTitle: string,
    readonly week: number,
    readonly flatRate: boolean,
  ) {}

  distributorShare(revenue: Money): Money {
    return revenue.percent(this.sharePercent());
  }

  private sharePercent(): number {
    if (this.flatRate || this.week === 1) {
      return 50;
    }
    return this.week === 2 ? 40 : 35;
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s03` - 39 testów zielonych.
**Co powiedzieć:** nowe nazwy pochodzą z rozmów z ludźmi: księgowość mówi „tytuł z umowy”, kasa mówi „dopłata”. Wieloznaczne `special` zostaje tylko w funkcjach tłumaczących, gdzie dostaje właściwe znaczenie.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s03 0 1`

### Krok 2: wspólna klasa znika

**Zmiany:**

1. Repertuar też dostaje swój model, `ProgrammeEntry`, który umie wypisać plakat.
2. Każdy moduł tworzy swój model bezpośrednio z wiersza tabeli. Nikt nie używa już wspólnej klasy `Screening`, więc usuwamy ją razem z katalogiem `model`.

**Przed (`repertoire/Repertoire.ts`):**

```typescript
poster(screeningId: string): string {
  const screening = new Screening(ScreeningTable.find(screeningId));
  return `${screening.title}, ${screening.hall}, ${screening.format}`
    + (screening.isSpecial ? ', spotkanie z gościem' : '');
}
```

**Po (`repertoire/Repertoire.ts`):**

```typescript
poster(screeningId: string): string {
  return entry(ScreeningTable.find(screeningId)).poster();
}

function entry(row: ScreeningRow): ProgrammeEntry {
  return new ProgrammeEntry(row.title, row.hall, row.format, row.special);
}
```

**Po (nowy plik `repertoire/ProgrammeEntry.ts`):**

```typescript
/** Seans w języku repertuaru: pozycja programu, którą widać na plakacie. */
export class ProgrammeEntry {
  constructor(
    readonly title: string,
    readonly hall: string,
    readonly format: string,
    readonly guestVisit: boolean,
  ) {}

  poster(): string {
    return `${this.title}, ${this.hall}, ${this.format}${this.guestVisit ? ', spotkanie z gościem' : ''}`;
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s03`
**Co powiedzieć:** modele są niezależne, ale wszyscy czytają tę samą szeroką tabelę. To stan przejściowy i znamy już ten problem ze sceny s02: tabela nie ma właściciela.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s03 1 2`

### Krok 3: język opublikowany i warstwa antykorupcyjna

**Zmiany:**

1. Repertuar zostaje właścicielem tabeli `screenings` i publikuje interfejs `ScreeningDetails`. To **język opublikowany**: stabilny kontrakt dla innych kontekstów. Zamiast `special` jest w nim `guestVisit`.
2. Sprzedaż i rozliczenia dostają po jednej klasie tłumaczącej: `ScreeningTranslator` i `LicenceTranslator`. To ich **warstwy antykorupcyjne**, czyli jedyne miejsca, które znają kształt cudzych danych.
3. Decyzja „pokaz z gościem ma dopłatę” jest zapisana w sprzedaży, a „pokaz z gościem rozliczamy stałą stawką” w rozliczeniach.

**Przed (`sales/Sales.ts`):**

```typescript
ticketPrice(screeningId: string, row: number): string {
  return priced(ScreeningTable.find(screeningId)).priceFor(row).toString();
}

function priced(row: ScreeningRow): PricedScreening {
  return new PricedScreening(basePrice(row.format), row.vipFromRow,
    row.special ? Money.of('5.00') : Money.ZERO);
}

function basePrice(format: string): Money {
  switch (format) {
    case '2D':
      return Money.of('25.00');
    case '3D':
      return Money.of('32.00');
    default:
      return Money.of('40.00');
  }
}
```

**Po (`sales/Sales.ts`):**

```typescript
ticketPrice(screeningId: string, row: number): string {
  return ScreeningTranslator.toPriced(this.repertoire.details(screeningId)).priceFor(row).toString();
}
```

**Po (nowy plik `sales/ScreeningTranslator.ts`):**

```typescript
/** Warstwa antykorupcyjna sprzedaży: jedyne miejsce, które zna kształt danych repertuaru. */
export class ScreeningTranslator {
  private constructor() {}

  static toPriced(details: ScreeningDetails): PricedScreening {
    return new PricedScreening(basePrice(details.format), details.vipFromRow,
      details.guestVisit ? Money.of('5.00') : Money.ZERO);
  }
}

function basePrice(format: string): Money {
  switch (format) {
    case '2D':
      return Money.of('25.00');
    case '3D':
      return Money.of('32.00');
    default:
      return Money.of('40.00');
  }
}
```

**Po (nowy plik `settlement/LicenceTranslator.ts`):**

```typescript
/** Warstwa antykorupcyjna rozliczeń: tu zapada decyzja, że pokaz z gościem rozliczamy stałą stawką. */
export class LicenceTranslator {
  private constructor() {}

  static toLicensed(details: ScreeningDetails): LicensedScreening {
    return new LicensedScreening(details.distributor, details.originalTitle ?? details.title,
      details.week, details.guestVisit);
  }
}
```

**Po (`repertoire/Repertoire.ts`, nowa metoda):**

```typescript
details(screeningId: string): ScreeningDetails {
  const row = ScreeningTable.find(screeningId);
  return {
    title: row.title,
    originalTitle: row.originalTitle,
    format: row.format,
    vipFromRow: row.vipFromRow,
    distributor: row.distributor,
    week: row.week,
    guestVisit: row.special,
  };
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s03`
**Co powiedzieć:** test `S03ContextMapTest` jest mapą kontekstów zapisaną w kodzie: repertuar jest dostawcą, a sprzedaż i rozliczenia odbiorcami. Jeśli repertuar zmieni nazwę pola, poprawiamy dwie klasy tłumaczące, a nie reguły cen.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s03 2 3`

### Rozwiązanie i uzasadnienie

Zamiast jednej klasy z polami trzech działów mamy trzy małe modele i jeden kontrakt. Kodu jest trochę więcej, ale każda reguła ma właściciela. To podobna decyzja jak w m3/s02: dwie rzeczy wyglądają tak samo, ale zmieniają się z różnych powodów.

### Pułapki

- Osobny model dla każdej klasy. Kontekst jest duży: ma własny język, reguły i zwykle własnych ekspertów. Nie tworzymy go dla jednego pola.
- Kontekst utożsamiany z tabelą albo ekranem. Granicę wyznacza znaczenie słów i powód zmiany.
- Opublikowanie całego modelu wewnętrznego jako kontraktu. Wtedy każda zmiana wewnątrz znowu dotyczy wszystkich.
- Warstwa antykorupcyjna między kontekstami o prawie identycznym języku. Prosty obiekt z opublikowanymi polami wystarczy.

### Pytanie do sali

Jakie słowo w Waszej firmie znaczy co innego w dwóch działach? Czy w kodzie ma jeden model, czy dwa?

## Scena s04. Agregat i granica transakcji - miejsce sprzedane raz

**Temat ze slajdów:** 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność; 9.7. Agregat wyznacza granicę transakcji
**Katalog:** `typescript/src/workshop/m9/s04_aggregate` · **Test:** `scripts/warsztat.sh --lang ts test m9/s04`
**Czas:** ~20 min

### W skrócie

**Co robimy:** Trzech reguł o miejscach pilnują osobno kasa, sklep internetowy i anulowanie. Zbieramy je w jednym obiekcie, rozcinamy graf obiektów na dwa agregaty i zabezpieczamy zapis przed równoczesną zmianą.

**Zasada:** **Agregat** to grupa danych, która musi być spójna po każdej operacji. Zmienia się ją tylko przez jeden obiekt, zwany korzeniem. Jedna transakcja zmienia jeden agregat, a do innych agregatów odwołujemy się przez identyfikator. Wielkość agregatu wyznaczają niezmienniki, a nie relacje w bazie.

**Efekt:** Reguły są w jednym miejscu, a dwie osoby nie kupią tego samego miejsca, nawet jeśli klikną w tej samej chwili.

**Różnica względem Javy:** JavaScript wykonuje kod w jednym wątku, ale to nie chroni przed konfliktem. Gdy między odczytem a zapisem stoi `await`, w tym czasie może wejść obsługa innego żądania, a w produkcji działa zwykle kilka procesów Node na jednej bazie. Posortowany `TreeSet` to tutaj `Set` i sortowanie w `takenSeats()`. Metoda `add` w `Set` nie mówi, czy element już był, więc `WebShop` najpierw pyta `has`. TypeScript nie ma też `catch` dla wybranego typu, więc `CinemaApp` sprawdza `instanceof ReservationRefused` i pozostałe błędy rzuca dalej.

### Co widzimy

`Screening` w `start` oddaje swoje żywe kolekcje. Pola `taken` i `reservations` mają słowo `readonly`, ale ono chroni tylko przed podstawieniem innej kolekcji, a nie przed zmianą jej zawartości. Dlatego każdy klient sam sprawdza reguły i sam zmienia dane. Kasa i sklep mają dwie różnie napisane kopie tego samego:

```typescript
reserve(id: string, customer: string, seats: readonly string[]): string {
  for (const seat of seats) {
    const exists = seat.charCodeAt(0) < 'A'.charCodeAt(0) + this.screening.seatsPerRow
      && parseInt(seat.substring(1), 10) <= this.screening.rows;
    if (!exists) {
      // miejsca dodane przed chwilą trzeba ręcznie wycofać
      seats.slice(0, seats.indexOf(seat)).forEach((added) => this.screening.taken.delete(added));
      return `ERROR: no such seat ${seat}`;
    }
    if (this.screening.taken.has(seat)) {
      seats.slice(0, seats.indexOf(seat)).forEach((added) => this.screening.taken.delete(added));
      return `ERROR: seat taken ${seat}`;
    }
    this.screening.taken.add(seat);
  }
  const already = this.screening.reservations
    .filter((reservation) => reservation.customer === customer)
    .reduce((sum, reservation) => sum + reservation.seats.length, 0);
  if (already + seats.length > 6) {
    seats.forEach((seat) => this.screening.taken.delete(seat));
    return 'ERROR: limit 6 seats';
  }
  this.screening.reservations.push({ id, screening: this.screening, customer, seats });
  return `${id} ${seats.join(',')}`;
}
```

Sklep najpierw zajmuje miejsca, a gdy coś się nie uda, ręcznie je zwalnia. Wystarczy nowy kanał sprzedaży, który zapomni o wycofaniu, i miejsca znikną z puli.

### Krok 1: korzeń agregatu pilnuje reguł

**Zmiany:**

1. Reguły „miejsce istnieje”, „miejsce jest wolne” i „najwyżej 6 miejsc na klienta” trafiają do `Screening.reserve`. Najpierw sprawdzamy wszystko, potem zmieniamy, więc nie ma czego wycofywać.
2. Kolekcje stają się polami `private` (Encapsulate Collection), a `takenSeats()` zwraca kopię. Z zewnątrz można tylko zarezerwować, anulować i odczytać zajęte miejsca.
3. Odmowa jest błędem `ReservationRefused`, czyli klasą, która rozszerza `Error`. Klasy `BoxOffice` i `WebShop` znikają, a `CinemaApp` zamienia odmowę na komunikat.

**Przed (`WebShop.ts`):**

```typescript
reserve(id: string, customer: string, seats: readonly string[]): string {
  for (const seat of seats) {
    const exists = seat.charCodeAt(0) < 'A'.charCodeAt(0) + this.screening.seatsPerRow
      && parseInt(seat.substring(1), 10) <= this.screening.rows;
    if (!exists) {
      // miejsca dodane przed chwilą trzeba ręcznie wycofać
      seats.slice(0, seats.indexOf(seat)).forEach((added) => this.screening.taken.delete(added));
      return `ERROR: no such seat ${seat}`;
    }
    if (this.screening.taken.has(seat)) {
      seats.slice(0, seats.indexOf(seat)).forEach((added) => this.screening.taken.delete(added));
      return `ERROR: seat taken ${seat}`;
    }
    this.screening.taken.add(seat);
  }
  const already = this.screening.reservations
    .filter((reservation) => reservation.customer === customer)
    .reduce((sum, reservation) => sum + reservation.seats.length, 0);
  if (already + seats.length > 6) {
    seats.forEach((seat) => this.screening.taken.delete(seat));
    return 'ERROR: limit 6 seats';
  }
  this.screening.reservations.push({ id, screening: this.screening, customer, seats });
  return `${id} ${seats.join(',')}`;
}
```

**Po (`Screening.ts`):**

```typescript
reserve(id: string, customer: string, seats: readonly string[]): Reservation {
  for (const seat of seats) {
    if (!Screening.exists(seat)) {
      throw new ReservationRefused(`no such seat ${seat}`);
    }
    if (this.taken.has(seat)) {
      throw new ReservationRefused(`seat taken ${seat}`);
    }
  }
  if (this.seatsOf(customer) + seats.length > Screening.LIMIT_PER_CUSTOMER) {
    throw new ReservationRefused(`limit ${Screening.LIMIT_PER_CUSTOMER} seats`);
  }
  seats.forEach((seat) => this.taken.add(seat));
  const reservation: Reservation = { id, screening: this, customer, seats: [...seats] };
  this.reservations.push(reservation);
  return reservation;
}

cancel(reservationId: string): void {
  const index = this.reservations.findIndex((candidate) => candidate.id === reservationId);
  const reservation = this.reservations[index];
  if (reservation === undefined) {
    throw new ReservationRefused(`no reservation ${reservationId}`);
  }
  reservation.seats.forEach((seat) => this.taken.delete(seat));
  this.reservations.splice(index, 1);
}
```

**Po (`CinemaApp.ts`):**

```typescript
private reserve(customer: string, seats: readonly string[]): string {
  try {
    const reservation = this.screening.reserve(`R${this.sequence++}`, customer, seats);
    return `${reservation.id} ${reservation.seats.join(',')}`;
  } catch (error) {
    if (error instanceof ReservationRefused) {
      return `ERROR: ${error.message}`;
    }
    throw error;
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s04` - 30 testów zielonych.
**Co powiedzieć:** teraz nie da się użyć seansu niepoprawnie, bo nie ma do tego metody. To różnica między obiektem a workiem na dane. Anemiczny model ma dane w jednym miejscu, a reguły wszędzie indziej.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s04 0 1`

### Krok 2: dwa agregaty połączone identyfikatorem

**Zmiany:**

1. `Reservation` przechowuje `screeningId` zamiast całego obiektu `Screening`. Cykl obiektów znika.
2. `Screening` pamięta tylko to, czego wymagają jego reguły: kto zajmuje które miejsce. Lista rezerwacji nie jest mu potrzebna.
3. Każdy agregat ma własne repozytorium. Jak prawdziwa baza, oddaje ono kopię danych i zapisuje cały agregat.

**Przed (`Reservation.ts`):**

```typescript
export interface Reservation {
  readonly id: string;
  readonly screening: Screening;
  readonly customer: string;
  readonly seats: readonly string[];
}
```

**Po (`Reservation.ts`):**

```typescript
export interface Reservation {
  readonly id: string;
  readonly screeningId: string;
  readonly customer: string;
  readonly seats: readonly string[];
}
```

**Przed (`CinemaApp.ts`):**

```typescript
private reserve(customer: string, seats: readonly string[]): string {
  try {
    const reservation = this.screening.reserve(`R${this.sequence++}`, customer, seats);
    return `${reservation.id} ${reservation.seats.join(',')}`;
  } catch (error) {
    if (error instanceof ReservationRefused) {
      return `ERROR: ${error.message}`;
    }
    throw error;
  }
}
```

**Po (`CinemaApp.ts`):**

```typescript
private reserve(customer: string, seats: readonly string[]): string {
  const id = `R${this.sequence++}`;
  try {
    const screening = this.screenings.find(CinemaApp.SCREENING);
    screening.occupy(customer, seats);
    this.screenings.save(screening);
  } catch (error) {
    if (error instanceof ReservationRefused) {
      return `ERROR: ${error.message}`;
    }
    throw error;
  }
  this.reservations.save({ id, screeningId: CinemaApp.SCREENING, customer, seats: [...seats] });
  return `${id} ${seats.join(',')}`;
}
```

**Po (`Screening.ts`):**

```typescript
occupy(customer: string, seats: readonly string[]): void {
  for (const seat of seats) {
    if (!Screening.exists(seat)) {
      throw new ReservationRefused(`no such seat ${seat}`);
    }
    if (this.occupied.has(seat)) {
      throw new ReservationRefused(`seat taken ${seat}`);
    }
  }
  const already = [...this.occupied.values()].filter((owner) => owner === customer).length;
  if (already + seats.length > Screening.LIMIT_PER_CUSTOMER) {
    throw new ReservationRefused(`limit ${Screening.LIMIT_PER_CUSTOMER} seats`);
  }
  seats.forEach((seat) => this.occupied.set(seat, customer));
}

release(seats: readonly string[]): void {
  seats.forEach((seat) => this.occupied.delete(seat));
}
```

**Po (nowy plik `ScreeningRepository.ts`):**

```typescript
/** Jak baza danych: find oddaje kopię, a save zapisuje cały agregat. Wygrywa ostatni zapis. */
export class ScreeningRepository {
  private readonly rows = new Map<string, ReadonlyMap<string, string>>();

  find(id: string): Screening {
    return new Screening(id, this.rows.get(id) ?? new Map());
  }

  save(screening: Screening): void {
    this.rows.set(screening.id, screening.customerBySeat());
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s04`
**Co powiedzieć:** żeby sprawdzić wolne miejsca, nie trzeba już wczytywać wszystkich rezerwacji. Pokaż też test `step2LosesTheFirstReservation`: dwie osoby wczytały ten sam seans, obie zajęły A1 i wygrał ostatni zapis. Anna dostała potwierdzenie na miejsce, które należy do Jana.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s04 1 2`

### Krok 3: optymistyczna blokada na granicy agregatu

**Zmiany:**

1. `Screening` niesie numer wersji, z którą został wczytany. `ScreeningRepository.save` odrzuca zapis, gdy wersja w bazie jest już inna.
2. `CinemaApp.changeScreening` jest jedną transakcją na jednym agregacie: odczyt, zmiana, zapis. Po konflikcie wczytuje seans ponownie, a reguły podejmują decyzję na świeżych danych.
3. Rezerwacja powstaje dopiero po zajęciu miejsc, jako osobny agregat.

**Przed (`ScreeningRepository.ts`):**

```typescript
find(id: string): Screening {
  return new Screening(id, this.rows.get(id) ?? new Map());
}

save(screening: Screening): void {
  this.rows.set(screening.id, screening.customerBySeat());
}
```

**Po (`ScreeningRepository.ts`):**

```typescript
find(id: string): Screening {
  const row = this.rows.get(id) ?? EMPTY;
  return new Screening(id, row.customerBySeat, row.version);
}

save(screening: Screening): void {
  const current = (this.rows.get(screening.id) ?? EMPTY).version;
  if (current !== screening.version) {
    throw new ConcurrentChange(screening.id);
  }
  this.rows.set(screening.id, { customerBySeat: screening.customerBySeat(), version: current + 1 });
}
```

**Przed (`CinemaApp.ts`):**

```typescript
private reserve(customer: string, seats: readonly string[]): string {
  const id = `R${this.sequence++}`;
  try {
    const screening = this.screenings.find(CinemaApp.SCREENING);
    screening.occupy(customer, seats);
    this.screenings.save(screening);
  } catch (error) {
    if (error instanceof ReservationRefused) {
      return `ERROR: ${error.message}`;
    }
    throw error;
  }
  this.reservations.save({ id, screeningId: CinemaApp.SCREENING, customer, seats: [...seats] });
  return `${id} ${seats.join(',')}`;
}
```

**Po (`CinemaApp.ts`):**

```typescript
private reserve(customer: string, seats: readonly string[]): string {
  const id = `R${this.sequence++}`;
  try {
    this.changeScreening(CinemaApp.SCREENING, (screening) => screening.occupy(customer, seats));
  } catch (error) {
    if (error instanceof ReservationRefused) {
      return `ERROR: ${error.message}`;
    }
    throw error;
  }
  this.reservations.save({ id, screeningId: CinemaApp.SCREENING, customer, seats: [...seats] });
  return `${id} ${seats.join(',')}`;
}

private changeScreening(screeningId: string, change: (screening: Screening) => void): void {
  for (let attempt = 1; ; attempt++) {
    const screening = this.screenings.find(screeningId);
    change(screening);
    try {
      this.screenings.save(screening);
      return;
    } catch (error) {
      if (!(error instanceof ConcurrentChange) || attempt === CinemaApp.MAX_ATTEMPTS) {
        throw error;
      }
    }
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s04` - test `step3RejectsTheSecondWrite` pokazuje odrzucony drugi zapis.
**Co powiedzieć:** w SQL to `UPDATE ... WHERE id = ? AND version = ?`, a po zapisie trzeba sprawdzić, czy zmienił się dokładnie jeden wiersz. Sprawdźcie, co robi Wasz ORM. MikroORM porównuje wersję sam. W TypeORM `@VersionColumn` przy zwykłym `save` tylko zwiększa numer, więc warunek na wersję i kontrolę `affected` trzeba dopisać. W Prisma tę samą rolę pełni `updateMany` z wersją w `where` i kontrola pola `count`. Im mniejszy agregat, tym rzadsze konflikty. To powód, dla którego rezerwacje nie są częścią seansu.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s04 2 3`

### Rozwiązanie i uzasadnienie

Granica agregatu odpowiada na jedno pytanie: co musi być spójne **natychmiast**? Miejsca i limit muszą, więc są razem. Dane rezerwacji mogą powstać chwilę później, więc są osobno. Jeśli proces padnie między dwoma zapisami, zostaną zajęte miejsca bez rezerwacji. W prawdziwym systemie zwalnia je zadanie czyszczące albo zdarzenie, tak jak w scenie s05.

### Pułapki

- Jeden wielki agregat „Kino” z seansami, rezerwacjami i klientami. Każdy zapis blokuje wszystkich.
- Agregat dopasowany do tabel: jedna tabela, jeden agregat. Wtedy reguły obejmujące dwie tabele nie mają właściciela.
- Ten sam fotel podany dwa razy w jednym zamówieniu. Kasa go przyjmuje, sklep odmawia, a test tego nie obejmuje. Zdecydujcie, jaka jest reguła, i dopiszcie przypadek jako osobną zmianę.
- Ponawianie zapisu bez ponownego wczytania danych. To zwykłe nadpisanie cudzej zmiany.
- Encja z ORM z publicznymi, zapisywalnymi polami nazywana agregatem.

### Pytanie do sali

Która reguła w Waszym systemie musi być spełniona natychmiast, a która może być spełniona za minutę? Kto to rozstrzyga?

## Scena s05. Zdarzenia domenowe i skrzynka nadawcza

**Temat ze slajdów:** 9.8. Zdarzenia odwracają zależność między modułami; 9.8. Skrzynka nadawcza: nie zgub zdarzenia i nie policz go dwa razy
**Katalog:** `typescript/src/workshop/m9/s05_domainevents` · **Test:** `scripts/warsztat.sh --lang ts test m9/s05`
**Czas:** ~20 min

### W skrócie

**Co robimy:** Płatność za bilety wywołuje wprost program lojalnościowy i powiadomienia, a program lojalnościowy dopytuje sprzedaż o szczegóły. Odwracamy zależność zdarzeniem, a potem oddzielamy skutki w czasie za pomocą skrzynki nadawczej (outbox) w tej samej bazie.

**Zasada:** **Zdarzenie domenowe** to fakt z przeszłości nazwany językiem nadawcy: „opłacono bilety”. Nadawca nie wie, kto go słucha. Skrzynka nadawcza zapisuje zdarzenie w tej samej transakcji co zmianę stanu, więc nie można zgubić jednego z nich. Dostarczenie odbywa się **co najmniej raz**, dlatego odbiorca musi być idempotentny, czyli odporny na powtórzenia.

**Efekt:** Cykl między modułami znika, a awaria programu lojalnościowego nie psuje płatności. Ceną są punkty, które pojawiają się z opóźnieniem.

**Różnica względem Javy:** cykl w `start` tworzą same importy typów (`import type`), więc program uruchamia się bez problemu. Cykl w projekcie pozostaje i `ModuleMap` go zgłasza. Pole `sales` w `Loyalty` ma znak `!`, czyli obietnicę dla kompilatora, że ktoś wywoła `connect`. Przy zapisie na szynę trzeba podać funkcję `(event) => this.loyalty.on(event)`. Sama referencja `this.loyalty.on` zgubiłaby `this`. Metoda `Outbox.add` jest publiczna, bo nie ma widoczności pakietowej.

### Co widzimy

`Sales.pay` robi wszystko naraz i w ustalonej kolejności:

```typescript
pay(bookingId: string): string {
  const booking = this.bookings.get(bookingId)!;
  if (booking.status !== 'NEW') {
    return `ERROR: ${booking.status}`;
  }
  this.charges.push(`${booking.id} ${booking.amount}`);
  this.loyalty.awardFor(bookingId);
  this.notifications.ticketsPaid(booking.email, booking.id);
  booking.status = 'PAID';
  return `PAID ${booking.amount}`;
}
```

Są tu dwa problemy. Pierwszy to cykl: sprzedaż zna program lojalnościowy, a on woła `sales.emailOf` i `sales.amountOf`. Dlatego `CinemaApp` musi łączyć je dwuetapowo, przez metodę `connect`. Drugi jest groźniejszy: gdy program lojalnościowy rzuci błąd, karta jest już obciążona, a rezerwacja ma nadal status `NEW`. Klient zapłaci drugi raz.

### Krok 1: zdarzenie odwraca zależność

**Zmiany:**

1. Powstaje interfejs `TicketsPaid` w module sprzedaży. Zawiera identyfikator, adres i kwotę, więc odbiorcy o nic nie muszą dopytywać. Metody `emailOf` i `amountOf` znikają.
2. `Sales` publikuje zdarzenie na prostej szynie `EventBus`, zamiast wołać dwa moduły.
3. `Loyalty` i `Notifications` dostają metodę `on(event: TicketsPaid)`. Zapisuje je na szynę `CinemaApp`, w tej samej kolejności co dawne wywołania.

**Przed (`sales/Sales.ts`):**

```typescript
pay(bookingId: string): string {
  const booking = this.bookings.get(bookingId)!;
  if (booking.status !== 'NEW') {
    return `ERROR: ${booking.status}`;
  }
  this.charges.push(`${booking.id} ${booking.amount}`);
  this.loyalty.awardFor(bookingId);
  this.notifications.ticketsPaid(booking.email, booking.id);
  booking.status = 'PAID';
  return `PAID ${booking.amount}`;
}
```

**Po (`sales/Sales.ts`):**

```typescript
pay(bookingId: string): string {
  const booking = this.bookings.get(bookingId)!;
  if (booking.status !== 'NEW') {
    return `ERROR: ${booking.status}`;
  }
  this.charges.push(`${booking.id} ${booking.amount}`);
  this.events.publish({ bookingId: booking.id, email: booking.email, amount: booking.amount });
  booking.status = 'PAID';
  return `PAID ${booking.amount}`;
}
```

**Przed (`loyalty/Loyalty.ts`):**

```typescript
connect(sales: Sales): void {
  this.sales = sales;
}

awardFor(bookingId: string): void {
  this.faults.checkLoyalty();
  const email = this.sales.emailOf(bookingId);
  this.pointsByEmail.set(email, this.points(email) + Math.trunc(this.sales.amountOf(bookingId) / 10));
}
```

**Po (`loyalty/Loyalty.ts`):**

```typescript
on(event: TicketsPaid): void {
  this.faults.checkLoyalty();
  this.pointsByEmail.set(event.email, this.points(event.email) + Math.trunc(event.amount / 10));
}
```

**Po (nowy plik `sales/TicketsPaid.ts`):**

```typescript
/**
 * Zdarzenie domenowe: fakt z przeszłości, opisany językiem sprzedaży. Zawiera wszystko, czego potrzebują
 * odbiorcy, więc nikt nie musi wracać do Sales z pytaniami.
 */
export interface TicketsPaid {
  readonly bookingId: string;
  readonly email: string;
  readonly amount: number;
}
```

**Po (`CinemaApp.ts`):**

```typescript
constructor(faults: Faults) {
  this.loyalty = new Loyalty(faults);
  const events = new EventBus<TicketsPaid>();
  events.subscribe((event) => this.loyalty.on(event));
  events.subscribe((event) => this.notifications.on(event));
  this.sales = new Sales(events);
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s05` - 22 testy zielone.
**Co powiedzieć:** to nadal czysta refaktoryzacja. Szyna wywołuje odbiorców synchronicznie, więc nawet awaria wygląda tak samo: test `step1ChargesTheCardAndLosesThePayment` to dokumentuje. Zmienił się tylko kierunek strzałek.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s05 0 1`

### Krok 2: skrzynka nadawcza w tej samej bazie

To jest **celowa zmiana zachowania**: odbiorcy dostają zdarzenie później.

**Zmiany:**

1. `Sales.pay` nie publikuje zdarzenia, tylko dopisuje je do `Outbox`. Zmiana statusu i wpis do skrzynki to w prawdziwej bazie jedna transakcja.
2. Powstaje `OutboxRelay`, czyli osobny proces, który pobiera zaległe zdarzenia, dostarcza je i oznacza jako dostarczone. Po błędzie zostawia zdarzenie w skrzynce do następnego uruchomienia.

**Przed (`sales/Sales.ts`):**

```typescript
pay(bookingId: string): string {
  const booking = this.bookings.get(bookingId)!;
  if (booking.status !== 'NEW') {
    return `ERROR: ${booking.status}`;
  }
  this.charges.push(`${booking.id} ${booking.amount}`);
  this.events.publish({ bookingId: booking.id, email: booking.email, amount: booking.amount });
  booking.status = 'PAID';
  return `PAID ${booking.amount}`;
}
```

**Po (`sales/Sales.ts`):**

```typescript
pay(bookingId: string): string {
  const booking = this.bookings.get(bookingId)!;
  if (booking.status !== 'NEW') {
    return `ERROR: ${booking.status}`;
  }
  this.charges.push(`${booking.id} ${booking.amount}`);
  // te dwa zapisy to jedna transakcja w bazie
  booking.status = 'PAID';
  this.outbox.add({ bookingId: booking.id, email: booking.email, amount: booking.amount });
  return `PAID ${booking.amount}`;
}
```

**Po (nowy plik `sales/Outbox.ts`):**

```typescript
/**
 * Skrzynka nadawcza: tabela w tej samej bazie co rezerwacje. Wpis powstaje w tej samej transakcji,
 * co zmiana statusu, więc nie da się zapisać jednego bez drugiego.
 */
export class Outbox {
  private readonly pending: TicketsPaid[] = [];

  /** Tylko dla sprzedaży (w Javie metoda pakietowa). */
  add(event: TicketsPaid): void {
    this.pending.push(event);
  }

  /** Najstarsze niedostarczone zdarzenie albo undefined. */
  next(): TicketsPaid | undefined {
    return this.pending[0];
  }

  markDelivered(event: TicketsPaid): void {
    const index = this.pending.indexOf(event);
    if (index >= 0) {
      this.pending.splice(index, 1);
    }
  }
}
```

**Po (nowy plik `events/OutboxRelay.ts`):**

```typescript
run(): void {
  for (let event = this.outbox.next(); event !== undefined; event = this.outbox.next()) {
    try {
      this.events.publish(event);
    } catch {
      return;
    }
    if (this.faults.crashesNow()) {
      return;
    }
    this.outbox.markDelivered(event);
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s05` - zobacz test `outboxSeparatesThePaymentFromTheLoyaltyFailure`.
**Co powiedzieć:** płatność kończy się sukcesem, nawet gdy program lojalnościowy nie działa. Punkty pojawią się po jego naprawie. Tę zmianę musi zaakceptować biznes, bo klient przez chwilę zobaczy stary stan konta.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s05 1 2`

### Krok 3: odbiorca odporny na powtórzenia

**Zmiany:**

1. Powstaje `ProcessedEvents`, czyli pamięć obsłużonych zdarzeń. Każdy odbiorca ma własną.
2. `Loyalty` i `Notifications` sprawdzają ją na początku i dopisują identyfikator po wykonaniu pracy.

**Przed (`loyalty/Loyalty.ts`):**

```typescript
on(event: TicketsPaid): void {
  this.faults.checkLoyalty();
  this.pointsByEmail.set(event.email, this.points(event.email) + Math.trunc(event.amount / 10));
}
```

**Po (`loyalty/Loyalty.ts`):**

```typescript
on(event: TicketsPaid): void {
  if (this.processed.contains(event.bookingId)) {
    return;
  }
  this.faults.checkLoyalty();
  this.pointsByEmail.set(event.email, this.points(event.email) + Math.trunc(event.amount / 10));
  this.processed.add(event.bookingId);
}
```

**Przed (`notifications/Notifications.ts`):**

```typescript
on(event: TicketsPaid): void {
  this.sent.push(`${event.email}: bilety ${event.bookingId}`);
}
```

**Po (`notifications/Notifications.ts`):**

```typescript
on(event: TicketsPaid): void {
  if (this.processed.contains(event.bookingId)) {
    return;
  }
  this.sent.push(`${event.email}: bilety ${event.bookingId}`);
  this.processed.add(event.bookingId);
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s05` - po awarii procesu dostarczającego krok 2 nalicza 16 punktów, a krok 3 poprawnie 8.
**Co powiedzieć:** proces może paść po dostarczeniu zdarzenia, a przed zapisaniem, że je dostarczył. Dlatego „dokładnie raz” w praktyce oznacza „co najmniej raz i idempotentny odbiorca”.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s05 2 3`

### Rozwiązanie i uzasadnienie

Zdarzenia mają trzy poziomy i nie zawsze potrzebujemy wszystkich. Zdarzenie w procesie (krok 1) wystarczy, gdy chodzi tylko o kierunek zależności. Skrzynka (krok 2) jest potrzebna, gdy skutek może zawieść niezależnie. Idempotentny odbiorca (krok 3) jest obowiązkowy zawsze, gdy jest skrzynka. Brokera wiadomości nie potrzebujemy, dopóki to jedna aplikacja.

Porównaj z m6/s09 (Obserwator): tam chodziło o rozdzielenie klas w jednym module, tutaj o granicę między modułami i o to, co się dzieje po awarii.

### Pułapki

- Zdarzenie nazwane jak polecenie, np. `AwardPoints`. Wtedy nadawca znowu decyduje za odbiorcę.
- Zdarzenie z samym identyfikatorem, po które odbiorca wraca do nadawcy. Cykl wraca tylnymi drzwiami.
- Wysłanie zdarzenia do brokera w środku transakcji bez skrzynki. Po wycofaniu transakcji wiadomość już jest w drodze.
- Zdarzenia tam, gdzie potrzebna jest odpowiedź. Jeśli sprzedaż musi wiedzieć, czy wystarczy punktów, właściwe jest zwykłe wywołanie (zobacz s02).
- Odbiorca zapisany na synchroniczną szynę jako funkcja `async`. Typ `(event: E) => void` ją przyjmie, ale `publish` nie zaczeka na wynik, a błąd nie trafi do `catch` w `OutboxRelay`. Zdarzenie zostanie oznaczone jako dostarczone mimo awarii. Asynchroniczna szyna musi zwracać `Promise`, na który czeka nadawca.

### Pytanie do sali

Które skutki uboczne w Waszym kodzie mogą zdarzyć się minutę później i nikt tego nie zauważy?

## Scena s06. Kampania: CineLegacy jako modularny monolit

**Temat ze slajdów:** 9.9. CineLegacy krok po kroku; 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes)
**Katalog:** `typescript/src/workshop/m9/s06_modularmonolith` · **Test:** `scripts/warsztat.sh --lang ts test m9/s06`
**Czas:** ~35 min

### W skrócie

**Co robimy:** Zaczynamy tam, gdzie skończyła się scena m7/s13: God Class jest podzielona na klasy, ale wszystkie leżą w jednym katalogu i sięgają do globalnej bazy `LegacyDb`. W czterech krokach zamieniamy ten system w modularny monolit.

**Zasada:** Podział klasy i podział systemu to dwa różne zadania. Klasa dzieli się według odpowiedzialności, a system według obszarów biznesu i własności danych. Kolejność jest stała: katalogi modułów, dane, komunikacja, ochrona granic. Po każdym kroku system działa i można przerwać.

**Efekt:** Sześć modułów biznesowych i małe wspólne jądro, żadnych wspólnych tabel, żadnych cykli i lista dozwolonych zależności w teście. Golden master jest identyczny jak dla starego systemu.

**Różnica względem Javy:** wiersze seansów to `unknown[]` z rzutowaniami `as`, a kwoty są typu `number`. Zamknięta hierarchia `sealed` to unia dyskryminowana z polem `kind`. Kompletność `switch` sprawdza dopiero `assertNever` w gałęzi `default`, i to podczas `npm run typecheck`, bo vitest nie sprawdza typów. Wnętrza modułów chroni nie kompilator, tylko `index.ts`, katalog `internal/` i metoda `deepImports()` w teście. `LegacyMailer` jest eksportowany z `notifications/index.ts`, bo jego skrzynkę czyta golden master. Adapter `start/Driver.ts` sam szuka skrzynki i bramki w `start` albo w katalogach modułów, więc działa także po `jump`.

### Co widzimy

`start` to stan po m7/s13. `CinemaManager` deleguje cennik, powiadomienia i raporty, ale metody `book`, `pay` i `cancel` nadal mieszają cztery obszary. Na przykład płatność zmienia punkty wprost w globalnej mapie:

```typescript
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
```

Anulowanie rzutuje kolumny seansu z tablicy `unknown[]`, zwalnia miejsca, liczy zwrot i odbiera punkty. Narysuj na tablicy cztery kolumny: repertuar, sprzedaż, płatności, lojalność. Poproś salę o przypisanie do nich linii metody `cancel`.

| Po kroku | Wspólne tabele | Cykle między modułami |
| --- | --- | --- |
| 1 | `SCREENINGS` zna 3 moduły, `LOYALTY` zna 2 | powiadomienia i sprzedaż |
| 2 | brak | powiadomienia i sprzedaż |
| 3 | brak | brak |
| 4 | brak | brak, a wnętrza modułów są ukryte |

### Krok 1: moduły jako katalogi, CinemaManager jako fasada

**Zmiany:**

1. Klasy trafiają do modułów `repertoire`, `sales`, `payments`, `loyalty`, `notifications` i `reporting` (przeniesienie plików w VS Code z Update imports).
2. Metody `book`, `pay`, `cancel`, `expireOld` i `use` przechodzą do `sales.BookingService`, a `addScreening` i `freeSeats` do `repertoire.Screenings`. Ciała metod przenosimy bez zmian.
3. `CinemaManager` zostaje samą fasadą. Dzięki temu klienci starego API nie zauważają niczego.

**Przed (`CinemaManager.ts`):**

```typescript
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
```

**Po (`CinemaManager.ts`):**

```typescript
private readonly screenings = new Screenings();

private readonly repository = new BookingRepository();

private readonly bookings = new BookingService(this.repository, new NotificationService(),
  () => CinemaManager.clock());

pay(bookingId: string, card: string | null): string {
  return this.bookings.pay(bookingId, card);
}
```

**Po (`sales/BookingService.ts`):**

```typescript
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
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s06` - 9 testów zielonych, w tym golden master dla każdego kroku.
**Co powiedzieć:** kod metody jest taki sam, zmieniło się tylko jego miejsce. Test architektury pokazuje stan wyjściowy bez upiększeń: sprzedaż zna wszystkie trzy tabele i jest w cyklu z powiadomieniami, bo korzystają z jej klasy `Formats`.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s06 0 1`

### Krok 2: dane dostają właścicieli, LegacyDb znika

**Zmiany:**

1. Tablica `unknown[]` zamienia się w klasę `Screening`, która sama sprawdza i zajmuje miejsca. Mapa seansów staje się prywatnym polem `Screenings`.
2. `Loyalty` przejmuje punkty i regułę ich naliczania: `award`, `takeBack`, `pointsFor`.
3. Rezerwacje i numeracja przechodzą do `BookingRepository`, a raporty czytają opublikowane obiekty `SoldTickets`.
4. Globalna klasa `LegacyDb` nie ma już użytkowników, więc ją usuwamy.

**Przed (`sales/BookingService.ts`):**

```typescript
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
  const now = this.clock();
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
```

**Po (`sales/BookingService.ts`):**

```typescript
pay(bookingId: string, card: string | null): string {
  const b = this.bookings.find(bookingId);
  if (b === undefined) {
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
  this.loyalty.award(b.email, b.ticketsSum);
  this.notifications.ticketsPaid(b.email, b.phone, bookingId, b.total, this.loyalty.pointsFor(b.ticketsSum));
  return 'OK';
}

expireOld(): void {
  const now = this.clock();
  for (const b of this.bookings.all()) {
    if (b.status === 0
      && Duration.between(b.createdAt, now).toMinutes() >= 15) {
      b.status = 3;
      this.screenings.find(b.screeningId)!.release(b.seats);
      this.notifications.bookingExpired(b.email, b.id);
    }
  }
}

soldTickets(): readonly SoldTickets[] {
  return this.bookings.all()
    .filter((b) => b.status === 1 || b.status === 2)
    .map((b) => ({
      screeningId: b.screeningId, tickets: b.seats.length, ticketsSum: b.ticketsSum, total: b.total,
    }));
}
```

**Po (`loyalty/Loyalty.ts`):**

```typescript
export class Loyalty {
  private readonly pointsByEmail = new Map<string, number>();

  points(email: string): number {
    return this.pointsByEmail.get(email) ?? 0;
  }

  pointsFor(ticketsSum: number): number {
    return Math.trunc(ticketsSum / 10);
  }

  award(email: string, ticketsSum: number): void {
    this.pointsByEmail.set(email, this.points(email) + this.pointsFor(ticketsSum));
  }

  takeBack(email: string, ticketsSum: number): void {
    this.pointsByEmail.set(email, Math.max(0, this.points(email) - this.pointsFor(ticketsSum)));
  }
}
```

**Po (`repertoire/Screening.ts`):**

```typescript
refusal(seats: string[]): string | undefined {
  for (const seat of seats) {
    if (this.taken.has(seat)) {
      return `seat taken ${seat}`;
    }
    if (parseInt(seat.substring(1), 10) > this.rows
      || seat.charCodeAt(0) - 'A'.charCodeAt(0) >= this.seatsPerRow) {
      return `no such seat ${seat}`;
    }
  }
  return undefined;
}

take(seats: string[]): void {
  seats.forEach((seat) => this.taken.add(seat));
}

release(seats: string[]): void {
  seats.forEach((seat) => this.taken.delete(seat));
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s06`
**Co powiedzieć:** to ten sam ruch co w s02, tylko na prawdziwym bałaganie. Zniknął globalny stan, więc każdy test dostaje świeży system bez czyszczenia map. Przy okazji nie poprawiamy typu `number` w cenach, bo to zmiana zachowania i osobna decyzja.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s06 1 2`

### Krok 3: zdarzenia zamiast wywołań, koniec cyklu

**Zmiany:**

1. Sprzedaż ogłasza pięć zdarzeń zebranych w unii dyskryminowanej `SalesEvent`, w której każde zdarzenie ma pole `kind`. Nie zna już ani powiadomień, ani programu lojalnościowego.
2. `Loyalty` i `NotificationService` reagują w metodzie `on`. Powiadomienia obsługują wszystkie zdarzenia, a gałąź `default` z `assertNever(event)` sprawia, że pominięcie któregoś jest błędem kompilacji.
3. `Formats` przechodzi do małego modułu `shared`. To wspólne jądro: kod bez reguł biznesowych.
4. Kolejność odbiorców jest zapisana jawnie w `CinemaManager.publish`, bo golden master porównuje kolejność maili.

**Przed (`sales/BookingService.ts`):**

```typescript
pay(bookingId: string, card: string | null): string {
  const b = this.bookings.find(bookingId);
  if (b === undefined) {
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
  this.loyalty.award(b.email, b.ticketsSum);
  this.notifications.ticketsPaid(b.email, b.phone, bookingId, b.total, this.loyalty.pointsFor(b.ticketsSum));
  return 'OK';
}
```

**Po (`sales/BookingService.ts`):**

```typescript
pay(bookingId: string, card: string | null): string {
  const b = this.bookings.find(bookingId);
  if (b === undefined) {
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
    this.publish({ kind: 'PaymentDeclined', bookingId, email: b.email });
    return 'ERROR: payment declined';
  }
  b.markPaid(card);
  this.publish({
    kind: 'TicketsPaid', bookingId, email: b.email, phone: b.phone, total: b.total, ticketsSum: b.ticketsSum,
  });
  return 'OK';
}
```

**Przed (`notifications/NotificationService.ts`):**

```typescript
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
```

**Po (`notifications/NotificationService.ts`):**

```typescript
on(event: SalesEvent): void {
  switch (event.kind) {
    case 'BookingCreated':
      LegacyMailer.send(event.email, 'Rezerwacja ' + event.bookingId,
        'Film: ' + event.title + ', miejsca: ' + event.seats.join(',')
          + ', do zaplaty: ' + Formats.amount(event.total));
      break;
    case 'PaymentDeclined':
      LegacyMailer.send(event.email, 'Platnosc odrzucona', 'Rezerwacja ' + event.bookingId);
      break;
    case 'TicketsPaid':
      LegacyMailer.send(event.email, 'Bilety ' + event.bookingId, 'Oplacono ' + Formats.amount(event.total)
        + ', punkty: +' + this.loyalty.pointsFor(event.ticketsSum));
      if (event.phone !== null) {
        LegacyMailer.sms(event.phone, 'CineLegacy: bilety ' + event.bookingId + ' oplacone');
      }
      break;
    case 'BookingExpired':
      LegacyMailer.send(event.email, 'Rezerwacja wygasla', event.bookingId);
      break;
    case 'BookingCancelled':
      LegacyMailer.send(event.email, 'Anulowano ' + event.bookingId, 'Zwrot: ' + Formats.amount(event.refund));
      break;
    default:
      assertNever(event);
  }
}
```

**Po (`loyalty/Loyalty.ts`):**

```typescript
on(event: SalesEvent): void {
  switch (event.kind) {
    case 'TicketsPaid':
      this.pointsByEmail.set(event.email, this.points(event.email) + this.pointsFor(event.ticketsSum));
      break;
    case 'BookingCancelled':
      this.takeBack(event.email, this.pointsFor(event.ticketsSum));
      break;
    default:
      // pozostałe zdarzenia nie zmieniają punktów
      break;
  }
}
```

**Po (`CinemaManager.ts`):**

```typescript
private publish(event: SalesEvent): void {
  this.loyalty.on(event);
  this.notifications.on(event);
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s06`
**Co powiedzieć:** zdarzenia są na razie synchroniczne, więc golden master pozostaje bez zmian. Skrzynkę nadawczą z s05 można dołożyć później, gdy pojawi się taka potrzeba. Zależność powiadomień od programu lojalnościowego jest uczciwa: treść maila zawiera liczbę punktów.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s06 2 3`

### Krok 4: wąskie API i bramka architektury

**Zmiany:**

1. `Screening` przechodzi do `repertoire/internal`. Na zewnątrz wychodzi `ScreeningInfo` z polami tylko do odczytu, a miejsca zajmuje się przez `Screenings.takeSeats`.
2. `Booking`, `BookingRepository` i `PricingService` przechodzą do `sales/internal`. Plik `sales/index.ts` eksportuje tylko `BookingService`, `SoldTickets` i `SalesEvent`.
3. Każdy moduł ma `index.ts`, a pozostałe importują tylko z niego.
4. `S06ArchitectureTest` zapisuje dziesięć dozwolonych zależności i sprawdza, że żaden import nie omija `index.ts`. Nowa strzałka między modułami zapali test na czerwono.

**Po (nowy plik `sales/index.ts`):**

```typescript
// Publiczne API sprzedaży. Inne moduły importują tylko z tego pliku.
export { BookingService } from './BookingService.js';
export type { SalesEvent } from './SalesEvent.js';
export type { SoldTickets } from './SoldTickets.js';
```

**Przed (`repertoire/Screenings.ts`):**

```typescript
find(screeningId: string): Screening | undefined {
  return this.screenings.get(screeningId);
}
```

**Po (`repertoire/Screenings.ts`):**

```typescript
find(screeningId: string): ScreeningInfo | undefined {
  return this.screenings.get(screeningId)?.info();
}

refusal(screeningId: string, seats: string[]): string | undefined {
  return this.screenings.get(screeningId)!.refusal(seats);
}

takeSeats(screeningId: string, seats: string[]): void {
  this.screenings.get(screeningId)!.take(seats);
}

releaseSeats(screeningId: string, seats: string[]): void {
  this.screenings.get(screeningId)!.release(seats);
}
```

**Przed (`sales/BookingService.ts`):**

```typescript
book(screeningId: string, email: string, phone: string | null,
  seats: string[] | null, types: string[] | null, web: boolean, ownGlasses: boolean): string {
  const screening: Screening | undefined = this.screenings.find(screeningId);
  if (screening === undefined) {
    return 'ERROR: no screening ' + screeningId;
  }
  if (seats === null || seats.length === 0) {
    return 'ERROR: no seats';
  }
  if (types === null || types.length !== seats.length) {
    return 'ERROR: types do not match seats';
  }
  const refusal = screening.refusal(seats);
  if (refusal !== undefined) {
    return 'ERROR: ' + refusal;
  }
  const sum = this.pricing.ticketsSum(screening.format, screening.start, screening.vipFromRow,
    seats, types, ownGlasses);
  const total = sum + this.pricing.bookingFee(web, seats.length);
  const id = this.bookings.nextId();
  screening.take(seats);
  this.bookings.save(new Booking(id, screeningId, email, phone, seats, types, web,
    total, this.clock(), sum));
  this.publish({ kind: 'BookingCreated', bookingId: id, email, title: screening.title, seats, total });
  return id;
}
```

**Po (`sales/BookingService.ts`):**

```typescript
book(screeningId: string, email: string, phone: string | null,
  seats: string[] | null, types: string[] | null, web: boolean, ownGlasses: boolean): string {
  const screening: ScreeningInfo | undefined = this.screenings.find(screeningId);
  if (screening === undefined) {
    return 'ERROR: no screening ' + screeningId;
  }
  if (seats === null || seats.length === 0) {
    return 'ERROR: no seats';
  }
  if (types === null || types.length !== seats.length) {
    return 'ERROR: types do not match seats';
  }
  const refusal = this.screenings.refusal(screeningId, seats);
  if (refusal !== undefined) {
    return 'ERROR: ' + refusal;
  }
  const sum = this.pricing.ticketsSum(screening.format, screening.start, screening.vipFromRow,
    seats, types, ownGlasses);
  const total = sum + this.pricing.bookingFee(web, seats.length);
  const id = this.bookings.nextId();
  this.screenings.takeSeats(screeningId, seats);
  this.bookings.save(new Booking(id, screeningId, email, phone, seats, types, web,
    total, this.clock(), sum));
  this.publish({ kind: 'BookingCreated', bookingId: id, email, title: screening.title, seats, total });
  return id;
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m9/s06`
**Co powiedzieć:** bez tego kroku struktura rozpadnie się w kilka miesięcy, bo pierwszy pośpieszny import będzie wyglądał niewinnie. Bramka zamienia umowę zespołu w regułę sprawdzaną przy każdym uruchomieniu testów. W TypeScripcie jest szczególnie potrzebna, bo kompilator nie powie ani słowa.
**Snapshot:** `step4/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m9/s06 3 4`

### Rozwiązanie i uzasadnienie

System nadal jest jedną aplikacją, z jednym wdrożeniem i jedną transakcją, ale zespół może zmieniać jeden moduł bez czytania pozostałych. Gdyby któryś naprawdę wymagał osobnego skalowania albo cyklu wydań, dałoby się go wydzielić: ma już API, własne dane i zdarzenia. Świadomie zostały: `number` w cenach, statusy jako liczby oraz statyczna bramka i poczta. Każda z tych zmian jest osobną, małą refaktoryzacją z modułów 4, 6 i 7.

W dużym systemie nie robimy czterech kroków naraz dla wszystkich modułów. Wybieramy jeden obszar, który często się zmienia, i przeprowadzamy przez nie tylko jego (pionowy wycinek).

### Pułapki

- Rozpoczęcie od mikroserwisów. Błędną granicę modułu poprawia się w IDE w godzinę, a błędną granicę serwisu miesiącami.
- Moduły bez własności danych. Katalogi wyglądają ładnie, a sprzężenie zostaje w bazie.
- Wszystko przez zdarzenia. Przepływu nie da się wtedy przeczytać, a proste pytanie wymaga korelacji dwóch wiadomości.
- Podział przez cały system naraz, w długo żyjącej gałęzi. Użyj Branch by Abstraction i Strangler Fig z modułu 8.

### Pytanie do sali

Od którego modułu zaczęlibyście w swoim systemie? Wskażcie jedną zmianę z najbliższego kwartału, która dzięki temu będzie tańsza.

## Proponowana kolejność pokazu

**Ścieżka krótka (~70 min):** s01 (katalogi według modułów), s02 (własność tabel), s06 (kampania). Pokazuje podział monolitu od początku do końca.

**Ścieżka pełna (~2 h 10 min):** s01, s02, s03 (konteksty), s04 (agregat), s05 (zdarzenia), s06 (kampania jako podsumowanie).

Przed modułem warto przejść m7/s13 (podział God Class) i m8/s02 (Strangler Fig), bo s06 jest ich ciągiem dalszym.

# Moduł 2. Testy jako siatka bezpieczeństwa - warsztat CineLegacy (TypeScript): przewodnik prowadzącego

Dwie krótkie sceny odpowiadają na pytanie, skąd wiemy, że testy naprawdę chronią refaktoryzację. Pierwsza dobiera rolę obiektu zastępczego (stub, fake, spy, mock) do tego, co chcemy sprawdzić. Druga pokazuje, dlaczego stuprocentowe pokrycie linii może niczego nie gwarantować. W obu scenach zmienia się kod testów, a kod produkcyjny pozostaje taki sam.

Dwa pozostałe tematy modułu 2 mają sceny w innych modułach: testy charakteryzujące to m4/s00, a szwy i rozrywanie zależności to m7/s01.

Kod scen leży w `typescript/src/workshop/m2/`, a testy vitest w `typescript/test/workshop/m2/`. Tam, gdzie mechanizm TypeScriptu różni się od Javy, scena ma akapit **Różnica względem Javy**.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh --lang ts list m2         # sceny modułu i ich kroki
scripts/warsztat.sh --lang ts test m2/s01     # testy jednej sceny
scripts/warsztat.sh --lang ts diff m2/s01 1 2 # co zmienia krok 2 względem kroku 1 (0 = start)
scripts/warsztat.sh --lang ts next m2/s01     # następny krok do start + podsumowanie zmian
scripts/warsztat.sh prev                      # krok wstecz (język i scena zapamiętane)
scripts/warsztat.sh --lang ts reset m2/s01    # przywraca start z repozytorium
```

- Zestaw testów jest tu zwykłą klasą z metodą `run`, która zwraca listę niespełnionych oczekiwań. Dzięki temu ten sam zestaw można uruchomić na kodzie poprawnym i na wersjach z celowym błędem.
- Najpierw poproś salę o przewidywanie: „który błąd ten test wykryje?”. Dopiero potem uruchom test sceny.
- Plik testowy sceny (`S01SuiteQualityTest.test.ts`, `S02CoverageTest.test.ts`) jest „testem testów”: zapisuje, co dany zestaw wykrywa, a co przepuszcza.
- Vitest nie sprawdza typów. Jeśli zmieniasz kod na żywo, uruchom też `npm run typecheck` w katalogu `typescript`.

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Katalog | Czas |
| --- | --- | --- | --- | --- |
| s01 | 2.5. Cztery role w jednym teście; 2.5. Za dużo mocków blokuje refaktoryzację | 3 | `m2/s01_testdoubles` | ~15 min |
| s02 | 2.6. Pokrycie kodu (Code Coverage): wykonane nie znaczy sprawdzone; 2.6. Pokrycie wskazuje luki, a nie jakość testów | 3 | `m2/s02_coverage` | ~12 min |

## Scena s01. Obiekty zastępcze - stub, fake, spy i mock

**Temat ze slajdów:** 2.5. Cztery role w jednym teście; 2.5. Za dużo mocków blokuje refaktoryzację
**Katalog:** `typescript/src/workshop/m2/s01_testdoubles` · **Test:** `scripts/warsztat.sh --lang ts test m2/s01`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `TicketSale` sprzedaje bilety i ma czterech współpracowników: cennik, bramkę płatności, repozytorium i wysyłkę potwierdzeń. Zaczynamy od testu, w którym wszyscy są mockami, i krok po kroku dobieramy każdemu właściwą rolę.

**Zasada:** Rolę obiektu zastępczego wyznacza to, do czego służy w teście. **Stub** podaje dane wejściowe. **Fake** to uproszczona, ale działająca implementacja, którą pytamy o stan. **Spy** zapamiętuje wywołania, a test ocenia je na końcu. **Mock** z góry zna oczekiwany przebieg rozmowy i sam go weryfikuje. Domyślnie sprawdzamy wynik i stan; przebieg rozmowy sprawdzamy tylko wtedy, gdy sam jest częścią kontraktu.

**Efekt:** Zestaw z ostatniego kroku zatrzymuje wszystkie trzy błędy i przepuszcza nieszkodliwą refaktoryzację. Zestaw startowy robił odwrotnie: blokował refaktoryzację i nie zauważał złej kwoty.

**Różnica względem Javy:** interfejsy z Javy są w `Ports.ts` interfejsami TypeScriptu, a fabryka `TicketSale.Factory` to typ funkcyjny `TicketSaleFactory`. Obiekt zastępczy nie musi niczego deklarować: wystarczy, że ma właściwy kształt (typowanie strukturalne). Dlatego mock ze startu to cztery literały obiektów, a nie cztery wyrażenia lambda. Argumentów, których test nie czyta, można w ogóle nie wypisywać, więc w `start` widać wprost, że nikt nie patrzy na kwotę. `Sale` jest zwykłym obiektem bez metody `equals`, więc `Checks.equal` porównuje strukturalnie, funkcją `isDeepStrictEqual` z `node:util`.

### Co widzimy

Kod produkcyjny jest krótki i w tej scenie się nie zmienia:

```typescript
sell(screeningId: string, tickets: number, card: string, email: string): string {
  const total = this.prices.priceOf(screeningId).times(tickets);
  const authorization = this.payments.charge(card, total);
  const saleId = this.sales.save({ screeningId, tickets, total, authorization });
  this.receipts.send(email, `Sprzedaz ${saleId}: ${total.toString()}`);
  return saleId;
}
```

`Variants` zawiera pięć wersji tej klasy: poprawną, poprawną po nieszkodliwej refaktoryzacji (cennik czytany dwa razy) oraz trzy z błędami: zła kwota, brak potwierdzenia, podwójne obciążenie karty. Dobry zestaw testów przepuszcza dwie pierwsze i zatrzymuje trzy ostatnie.

Test startowy zapisuje nazwy wszystkich wywołań i porównuje ich kolejność:

```typescript
run(factory: TicketSaleFactory): readonly string[] {
  const checks = new Checks();
  const calls: string[] = [];
  const sale = factory(
    {
      priceOf: () => {
        calls.push('priceOf');
        return Money.of('40.00');
      },
    },
    {
      charge: () => {
        calls.push('charge');
        return 'AUTH-7';
      },
    },
    {
      save: () => {
        calls.push('save');
        return 'S1';
      },
    },
    {
      send: () => {
        calls.push('send');
      },
    },
  );

  sale.sell('DIUNA', 2, '4111', 'anna@kino.pl');

  checks.equal('kolejność wywołań', ['priceOf', 'charge', 'save', 'send'], calls);
  return checks.failures();
}
```

Zanim uruchomisz test, zapytaj salę, które z pięciu wersji ten zestaw zatrzyma.

| Zestaw | Refaktoryzacja | Zła kwota | Brak potwierdzenia | Podwójne obciążenie |
| --- | --- | --- | --- | --- |
| start: same mocki, kolejność wywołań | **fałszywy alarm** | przepuszcza | wykrywa | wykrywa |
| krok 1: stub i fake | w porządku | wykrywa | przepuszcza | przepuszcza |
| krok 2: dochodzi spy | w porządku | wykrywa | wykrywa | przepuszcza |
| krok 3: dochodzi mock płatności | w porządku | wykrywa | wykrywa | wykrywa |

### Krok 1: stub dla danych, fake dla stanu

**Zmiany:**

1. Cennik i bramka płatności stają się stubami: zwracają ustalone wartości i niczego nie zapisują. Wystarczy literał obiektu, np. `{ priceOf: () => Money.of('40.00') }`.
2. Powstaje `InMemorySaleRepository`, czyli fake. Naprawdę przechowuje sprzedaż w pamięci i nadaje numery, więc test może zapytać: „co zostało zapisane pod tym numerem?”.
3. Znika lista `calls` i porównanie kolejności. Test sprawdza zapisany obiekt `Sale`, łącznie z kwotą.

**Przed (`SaleSuite.ts`):**

```typescript
run(factory: TicketSaleFactory): readonly string[] {
  const checks = new Checks();
  const calls: string[] = [];
  const sale = factory(
    {
      priceOf: () => {
        calls.push('priceOf');
        return Money.of('40.00');
      },
    },
    {
      charge: () => {
        calls.push('charge');
        return 'AUTH-7';
      },
    },
    {
      save: () => {
        calls.push('save');
        return 'S1';
      },
    },
    {
      send: () => {
        calls.push('send');
      },
    },
  );

  sale.sell('DIUNA', 2, '4111', 'anna@kino.pl');

  checks.equal('kolejność wywołań', ['priceOf', 'charge', 'save', 'send'], calls);
  return checks.failures();
}
```

**Po (`SaleSuite.ts`):**

```typescript
run(factory: TicketSaleFactory): readonly string[] {
  const checks = new Checks();
  const priceStub: PriceList = { priceOf: () => Money.of('40.00') };
  const paymentStub: PaymentGateway = { charge: () => 'AUTH-7' };
  const salesFake = new InMemorySaleRepository();
  const sale = factory(priceStub, paymentStub, salesFake, { send: () => {} });

  const saleId = sale.sell('DIUNA', 2, '4111', 'anna@kino.pl');

  checks.equal('zapisana sprzedaż',
    { screeningId: 'DIUNA', tickets: 2, total: Money.of('80.00'), authorization: 'AUTH-7' }, salesFake.find(saleId));
  return checks.failures();
}
```

**Po (nowy plik `InMemorySaleRepository.ts`):**

```typescript
/** Fake: prawdziwie działające, tylko uproszczone repozytorium. Test pyta je o stan. */
export class InMemorySaleRepository implements SaleRepository {
  private readonly sales = new Map<string, Sale>();

  save(sale: Sale): string {
    const id = `S${this.sales.size + 1}`;
    this.sales.set(id, sale);
    return id;
  }

  find(id: string): Sale | undefined {
    return this.sales.get(id);
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m2/s01` - 4 testy zielone.
**Co powiedzieć:** test przestał opisywać, jak kod pracuje, i zaczął opisywać, co ma powstać. Dlatego nieszkodliwa refaktoryzacja przechodzi, a zła kwota już nie. Nadal nie widzimy skutków, które nie trafiają do repozytorium.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m2/s01 0 1`

### Krok 2: spy dla skutku ubocznego

**Zmiany:**

1. Powstaje `RecordingReceiptSender`, czyli spy. Nie wysyła maili, tylko zapamiętuje adres i treść.
2. Test podstawia go zamiast obiektu z pustą funkcją `send` i na końcu porównuje listę wysłanych potwierdzeń z oczekiwaną.

**Przed (`SaleSuite.ts`):**

```typescript
run(factory: TicketSaleFactory): readonly string[] {
  const checks = new Checks();
  const priceStub: PriceList = { priceOf: () => Money.of('40.00') };
  const paymentStub: PaymentGateway = { charge: () => 'AUTH-7' };
  const salesFake = new InMemorySaleRepository();
  const sale = factory(priceStub, paymentStub, salesFake, { send: () => {} });

  const saleId = sale.sell('DIUNA', 2, '4111', 'anna@kino.pl');

  checks.equal('zapisana sprzedaż',
    { screeningId: 'DIUNA', tickets: 2, total: Money.of('80.00'), authorization: 'AUTH-7' }, salesFake.find(saleId));
  return checks.failures();
}
```

**Po (`SaleSuite.ts`):**

```typescript
run(factory: TicketSaleFactory): readonly string[] {
  const checks = new Checks();
  const priceStub: PriceList = { priceOf: () => Money.of('40.00') };
  const paymentStub: PaymentGateway = { charge: () => 'AUTH-7' };
  const salesFake = new InMemorySaleRepository();
  const receiptSpy = new RecordingReceiptSender();
  const sale = factory(priceStub, paymentStub, salesFake, receiptSpy);

  const saleId = sale.sell('DIUNA', 2, '4111', 'anna@kino.pl');

  checks.equal('zapisana sprzedaż',
    { screeningId: 'DIUNA', tickets: 2, total: Money.of('80.00'), authorization: 'AUTH-7' }, salesFake.find(saleId));
  checks.equal('potwierdzenie', ['anna@kino.pl: Sprzedaz S1: 80.00'], receiptSpy.sent());
  return checks.failures();
}
```

**Po (nowy plik `RecordingReceiptSender.ts`):**

```typescript
/** Spy: niczego nie wysyła, ale zapamiętuje, co miało zostać wysłane. Ocenia to test, a nie sam obiekt. */
export class RecordingReceiptSender implements ReceiptSender {
  private readonly messages: string[] = [];

  send(email: string, text: string): void {
    this.messages.push(`${email}: ${text}`);
  }

  sent(): readonly string[] {
    return [...this.messages];
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m2/s01`
**Co powiedzieć:** potwierdzenie jest skutkiem, o który klient naprawdę zapyta, więc sprawdzamy jego treść. Spy nie ocenia niczego sam: zapisuje fakty, a decyzja zostaje w teście.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m2/s01 1 2`

### Krok 3: mock tylko tam, gdzie protokół jest kontraktem

**Zmiany:**

1. Powstaje `ExpectingPaymentGateway`, czyli mock. W konstruktorze dostaje oczekiwaną kartę i kwotę, sprawdza je przy każdym wywołaniu i liczy wywołania.
2. Test podstawia go zamiast stuba i na końcu woła `verify()`, które wymaga dokładnie jednego obciążenia.

**Przed (`SaleSuite.ts`):**

```typescript
run(factory: TicketSaleFactory): readonly string[] {
  const checks = new Checks();
  const priceStub: PriceList = { priceOf: () => Money.of('40.00') };
  const paymentStub: PaymentGateway = { charge: () => 'AUTH-7' };
  const salesFake = new InMemorySaleRepository();
  const receiptSpy = new RecordingReceiptSender();
  const sale = factory(priceStub, paymentStub, salesFake, receiptSpy);

  const saleId = sale.sell('DIUNA', 2, '4111', 'anna@kino.pl');

  checks.equal('zapisana sprzedaż',
    { screeningId: 'DIUNA', tickets: 2, total: Money.of('80.00'), authorization: 'AUTH-7' }, salesFake.find(saleId));
  checks.equal('potwierdzenie', ['anna@kino.pl: Sprzedaz S1: 80.00'], receiptSpy.sent());
  return checks.failures();
}
```

**Po (`SaleSuite.ts`):**

```typescript
run(factory: TicketSaleFactory): readonly string[] {
  const checks = new Checks();
  const priceStub: PriceList = { priceOf: () => Money.of('40.00') };
  const paymentMock = new ExpectingPaymentGateway('4111', Money.of('80.00'), checks);
  const salesFake = new InMemorySaleRepository();
  const receiptSpy = new RecordingReceiptSender();
  const sale = factory(priceStub, paymentMock, salesFake, receiptSpy);

  const saleId = sale.sell('DIUNA', 2, '4111', 'anna@kino.pl');

  checks.equal('zapisana sprzedaż',
    { screeningId: 'DIUNA', tickets: 2, total: Money.of('80.00'), authorization: 'AUTH-7' }, salesFake.find(saleId));
  checks.equal('potwierdzenie', ['anna@kino.pl: Sprzedaz S1: 80.00'], receiptSpy.sent());
  paymentMock.verify();
  return checks.failures();
}
```

**Po (nowy plik `ExpectingPaymentGateway.ts`):**

```typescript
/**
 * Mock: z góry zna oczekiwany protokół i sam go weryfikuje. Używamy go tylko tutaj, bo liczba obciążeń karty
 * jest częścią kontraktu, a nie szczegółem implementacji.
 */
export class ExpectingPaymentGateway implements PaymentGateway {
  private calls = 0;

  constructor(
    private readonly expectedCard: string,
    private readonly expectedAmount: Money,
    private readonly checks: Checks,
  ) {}

  charge(card: string, amount: Money): string {
    this.calls++;
    this.checks.equal('karta', this.expectedCard, card);
    this.checks.equal('kwota obciążenia', this.expectedAmount, amount);
    return 'AUTH-7';
  }

  verify(): void {
    this.checks.equal('dokładnie jedno obciążenie', 1, this.calls);
  }
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m2/s01` - ostatni zestaw zatrzymuje dokładnie trzy wersje z błędem.
**Co powiedzieć:** przy płatności liczba wywołań jest częścią umowy z klientem: drugie obciążenie to prawdziwe pieniądze. Liczba odczytów cennika nie jest, dlatego tam został stub.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m2/s01 2 3`

### Rozwiązanie i uzasadnienie

Cztery współpracowniki, cztery decyzje: cennik podaje dane (stub), repozytorium przechowuje wynik (fake), potwierdzenie jest obserwowanym skutkiem (spy), płatność ma ścisły protokół (mock). Obiekty zastępcze napisaliśmy ręcznie, żeby było widać ich role. Funkcje `vi.fn()` i `vi.spyOn()` z Vitest skracają zapis, ale nie podejmuje tych decyzji za nas.

### Pułapki

- Nazwa z biblioteki nie przesądza o roli: funkcja utworzona przez `vi.fn()`, która tylko zwraca wartość, jest stubem.
- `vi.spyOn(obiekt, 'metoda')` domyślnie wywołuje oryginalną metodę. Jeśli ma ona skutek uboczny, test naprawdę go wykona.
- Weryfikowanie każdego wywołania zamienia test w kopię implementacji i blokuje refaktoryzację.
- Fake może zachowywać się inaczej niż prawdziwy adapter. Warto uruchomić na obu ten sam test kontraktowy.
- Baza w pamięci nie sprawdzi zapytań SQL, ograniczeń ani transakcji. Do tego potrzebny jest test integracyjny.

### Pytanie do sali

W Waszym projekcie: ile testów przestaje przechodzić po zmianie, która nie zmienia zachowania? Co to mówi o użytych w nich mockach?

## Scena s02. Pokrycie kodu - pełne linie, pominięta gałąź i słabe asercje

**Temat ze slajdów:** 2.6. Pokrycie kodu (Code Coverage): wykonane nie znaczy sprawdzone; 2.6. Pokrycie wskazuje luki, a nie jakość testów
**Katalog:** `typescript/src/workshop/m2/s02_coverage` · **Test:** `scripts/warsztat.sh --lang ts test m2/s02`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Reguła zwrotu za bilety ma dwa warunki i pięć liczonych linii. Piszemy do niej kolejno cztery zestawy testów i za każdym razem odczytujemy trzy liczby: pokrycie linii, pokrycie gałęzi i liczbę wykrytych mutantów.

**Zasada:** Pokrycie mówi, który kod został **wykonany**, a nie który został **sprawdzony**. Linia bez asercji jest pokryta tak samo jak linia z asercją. Pokrycie gałęzi jest dokładniejsze niż pokrycie linii, ale też nie widzi granic ani wartości. O sile testów więcej mówi test mutacyjny: celowo psujemy kod i patrzymy, czy któryś test to zauważy.

**Efekt:** Od pierwszego kroku raport pokazuje 100% linii. Wykrytych mutantów jest kolejno 0, 1, 2 i 5 z 5.

**Różnica względem Javy:** `RefundPolicy` to interfejs z jedną metodą, ale literału funkcji nie można podstawić zamiast niego, dlatego mutanty powstają w funkcji `policy`, która zwraca obiekt `{ refund: ... }`. Narzędzia są inne: pokrycie mierzy c8 (dane z silnika V8) albo Istanbul, a mutanty tworzy Stryker zamiast PIT.

### Co widzimy

`TracedRefundPolicy` to kod produkcyjny z dopisanymi licznikami, które naśladują narzędzia pokrycia, takie jak c8 albo Istanbul:

```typescript
refund(hoursBefore: number, paid: Money): Money {
  this.coverage.line(1);
  let refund = paid;
  if (this.coverage.branch('mniej niż 24 h', hoursBefore < 24)) {
    this.coverage.line(2);
    refund = paid.percent(50);
  }
  this.coverage.line(3);
  refund = refund.minus(TracedRefundPolicy.FEE).max(Money.ZERO);
  if (this.coverage.branch('po rozpoczęciu', hoursBefore <= 0)) {
    this.coverage.line(4);
    refund = Money.ZERO;
  }
  this.coverage.line(5);
  return refund;
}
```

`Mutants` zawiera pięć wersji tej reguły z jednym celowym błędem: przesunięta granica 24 godzin, zwrot w chwili rozpoczęcia seansu, 40% zamiast 50%, brak potrącenia i ujemny zwrot.

Test startowy ktoś napisał po to, żeby raport był zielony:

```typescript
run(policy: RefundPolicy): readonly string[] {
  const checks = new Checks();
  policy.refund(0, Money.of('100.00'));
  return checks.failures();
}
```

Wywołanie z zerem godzin spełnia oba warunki, więc przechodzi przez wszystkie linie. Wynik nie jest sprawdzany. Nazwy pierwszych czterech testów sceny to odczyty kolejnych zestawów, więc tabelę poniżej widać wprost w wyniku vitest.

| Zestaw | Linie | Gałęzie | Wykryte mutanty |
| --- | --- | --- | --- |
| start: wywołanie bez asercji | 5/5 | 2/4 | 0/5 |
| krok 1: asercja | 5/5 | 2/4 | 1/5 |
| krok 2: druga strona warunków | 5/5 | 4/4 | 2/5 |
| krok 3: granice i mała kwota | 5/5 | 4/4 | 5/5 |

### Krok 1: asercja zamiast samego wywołania

**Zmiany:**

1. Wynik wywołania trafia do asercji: po rozpoczęciu seansu zwrot wynosi `0.00`.
2. Dane wejściowe się nie zmieniają, więc raport pokrycia wygląda dokładnie tak samo jak przedtem.

**Przed (`RefundSuite.ts`):**

```typescript
run(policy: RefundPolicy): readonly string[] {
  const checks = new Checks();
  policy.refund(0, Money.of('100.00'));
  return checks.failures();
}
```

**Po (`RefundSuite.ts`):**

```typescript
run(policy: RefundPolicy): readonly string[] {
  const checks = new Checks();
  checks.equal('po rozpoczęciu seansu nie ma zwrotu',
    Money.of('0.00'), policy.refund(0, Money.of('100.00')));
  return checks.failures();
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m2/s02` - 7 testów zielonych.
**Co powiedzieć:** raport pokrycia nie odróżnia tych dwóch testów. Mutant „zwrot także w chwili rozpoczęcia” je odróżnia. Gałęzie nadal pokazują 2/4: nikt nie sprawdził, co się dzieje, gdy warunki są fałszywe.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m2/s02 0 1`

### Krok 2: druga strona każdego warunku

**Zmiany:**

1. Dochodzi przypadek „dwa dni wcześniej”, w którym oba warunki są fałszywe. To podpowiedź z raportu pokrycia gałęzi i właśnie do tego raport nadaje się najlepiej.
2. Pokrycie gałęzi rośnie do 4/4. W wielu projektach praca skończyłaby się w tym miejscu.

**Przed (`RefundSuite.ts`):**

```typescript
run(policy: RefundPolicy): readonly string[] {
  const checks = new Checks();
  checks.equal('po rozpoczęciu seansu nie ma zwrotu',
    Money.of('0.00'), policy.refund(0, Money.of('100.00')));
  return checks.failures();
}
```

**Po (`RefundSuite.ts`):**

```typescript
run(policy: RefundPolicy): readonly string[] {
  const checks = new Checks();
  checks.equal('po rozpoczęciu seansu nie ma zwrotu',
    Money.of('0.00'), policy.refund(0, Money.of('100.00')));
  checks.equal('dwa dni wcześniej: całość bez 3 zł',
    Money.of('97.00'), policy.refund(48, Money.of('100.00')));
  return checks.failures();
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m2/s02`
**Co powiedzieć:** mamy komplet linii i gałęzi, a trzy z pięciu błędów nadal przechodzą. Przypadek z zerem godzin wykonał linię z 50%, ale jej wynik został potem nadpisany zerem, więc nikt go nie zobaczył.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m2/s02 1 2`

### Krok 3: przypadki z reguł, nie z raportu

**Zmiany:**

1. Każda granica dostaje przypadek z obu stron: 0 i 1 godzina oraz 23 i 24 godziny.
2. Zastępujemy wygodne „48 godzin” dokładną granicą 24, bo to na niej najłatwiej o pomyłkę `<` i `<=`.
3. Mała kwota (4 zł) sprawdza regułę, której raport w ogóle nie pokazuje: zwrot nie może być ujemny.

**Przed (`RefundSuite.ts`):**

```typescript
run(policy: RefundPolicy): readonly string[] {
  const checks = new Checks();
  checks.equal('po rozpoczęciu seansu nie ma zwrotu',
    Money.of('0.00'), policy.refund(0, Money.of('100.00')));
  checks.equal('dwa dni wcześniej: całość bez 3 zł',
    Money.of('97.00'), policy.refund(48, Money.of('100.00')));
  return checks.failures();
}
```

**Po (`RefundSuite.ts`):**

```typescript
run(policy: RefundPolicy): readonly string[] {
  const checks = new Checks();
  checks.equal('po rozpoczęciu seansu nie ma zwrotu',
    Money.of('0.00'), policy.refund(0, Money.of('100.00')));
  checks.equal('godzinę wcześniej: połowa bez 3 zł',
    Money.of('47.00'), policy.refund(1, Money.of('100.00')));
  checks.equal('23 godziny wcześniej: połowa bez 3 zł',
    Money.of('47.00'), policy.refund(23, Money.of('100.00')));
  checks.equal('dokładnie 24 godziny wcześniej: całość bez 3 zł',
    Money.of('97.00'), policy.refund(24, Money.of('100.00')));
  checks.equal('zwrot nigdy nie jest ujemny',
    Money.of('0.00'), policy.refund(1, Money.of('4.00')));
  return checks.failures();
}
```

**Uruchom:** `scripts/warsztat.sh --lang ts test m2/s02` - ostatni zestaw wykrywa 5 z 5 mutantów.
**Co powiedzieć:** pokrycie nie zmieniło się między krokiem 2 a 3, a siła testów wzrosła ponad dwukrotnie. Raport wskazuje miejsca niewykonane. Przypadki testowe wynikają z reguł biznesowych.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh --lang ts diff m2/s02 2 3`

### Rozwiązanie i uzasadnienie

Pięć przypadków opisuje całą regułę: trzy przedziały czasu, dwie granice i dolny limit kwoty. W prawdziwym projekcie pokrycie zmierzy Vitest (`npx vitest run --coverage`, po dodaniu pakietu `@vitest/coverage-v8`), a mutanty wygeneruje Stryker (`@stryker-mutator/core` z wtyczką `@stryker-mutator/vitest-runner`). W tym repozytorium tych pakietów nie ma. Liczniki w tej scenie są napisane ręcznie, żeby było widać, co dokładnie się liczy.

### Pułapki

- Próg pokrycia jako cel zespołu zachęca do testów bez asercji, takich jak ten ze startu.
- Jedna średnia dla całego systemu ukrywa krytyczny moduł bez testów wśród dobrze pokrytych prostych funkcji.
- Wysokie pokrycie starego kodu bez przeczytania testów daje fałszywe poczucie bezpieczeństwa przed refaktoryzacją.
- Plik, którego żaden test nie importuje, może w ogóle nie trafić do raportu i nie obniży średniej. Wskaż katalog źródeł w opcji `coverage.include`.
- Wszystkich mutantów nie zawsze da się wykryć: niektóre zmiany nie wpływają na zachowanie.

### Pytanie do sali

Masz wybrać jedną liczbę, którą zobaczy kierownictwo: pokrycie linii, pokrycie gałęzi czy wynik testów mutacyjnych? Jakie zachowanie zespołu wywoła każda z nich?

## Proponowana kolejność pokazu

1. s01 obiekty zastępcze (15 min): najpierw przewidywania sali, potem tabela wyników.
2. s02 pokrycie kodu (12 min): po każdym kroku zapytaj, czy na tym można skończyć.
3. m4/s00 test charakteryzujący (moduł 4): co zrobić, gdy testów nie ma wcale.
4. m7/s01 szew dla zadania przypomnień (moduł 7): co zrobić, gdy testu nie da się napisać.

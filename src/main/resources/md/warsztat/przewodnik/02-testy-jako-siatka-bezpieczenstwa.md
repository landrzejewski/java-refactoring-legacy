# Moduł 2. Testy jako siatka bezpieczeństwa - warsztat CineLegacy: przewodnik prowadzącego

Dwie krótkie sceny odpowiadają na pytanie, skąd wiemy, że testy naprawdę chronią refaktoryzację. Pierwsza dobiera rolę obiektu zastępczego (stub, fake, spy, mock) do tego, co chcemy sprawdzić. Druga pokazuje, dlaczego stuprocentowe pokrycie linii może niczego nie gwarantować. W obu scenach zmienia się kod testów, a kod produkcyjny pozostaje taki sam.

Dwa pozostałe tematy modułu 2 mają sceny w innych modułach: testy charakteryzujące to m4/s00, a szwy i rozrywanie zależności to m7/s01.

## Jak prowadzić pokaz

```bash
scripts/warsztat.sh list m2              # sceny modułu i ich kroki
scripts/warsztat.sh test m2/s01          # testy jednej sceny
scripts/warsztat.sh diff m2/s01 1 2      # co zmienia krok 2 względem kroku 1 (0 = start)
scripts/warsztat.sh next m2/s01          # następny krok do start + podsumowanie zmian
scripts/warsztat.sh prev                 # krok wstecz (scena zapamiętana)
scripts/warsztat.sh reset m2/s01         # przywraca start z repozytorium
```

- Zestaw testów jest tu zwykłą klasą z metodą `run`, która zwraca listę niespełnionych oczekiwań. Dzięki temu ten sam zestaw można uruchomić na kodzie poprawnym i na wersjach z celowym błędem.
- Najpierw poproś salę o przewidywanie: „który błąd ten test wykryje?”. Dopiero potem uruchom test sceny.
- Klasa testowa sceny (`S01SuiteQualityTest`, `S02CoverageTest`) jest „testem testów”: zapisuje, co dany zestaw wykrywa, a co przepuszcza.

## Mapa scen

| Scena | Temat ze slajdów | Kroki | Pakiet | Czas |
| --- | --- | --- | --- | --- |
| s01 | 2.5. Cztery role w jednym teście; 2.5. Za dużo mocków blokuje refaktoryzację | 3 | `m2.s01_testdoubles` | ~15 min |
| s02 | 2.6. Pokrycie kodu (Code Coverage): wykonane nie znaczy sprawdzone; 2.6. Pokrycie wskazuje luki, a nie jakość testów | 3 | `m2.s02_coverage` | ~12 min |

## Scena s01. Obiekty zastępcze - stub, fake, spy i mock

**Temat ze slajdów:** 2.5. Cztery role w jednym teście; 2.5. Za dużo mocków blokuje refaktoryzację
**Pakiet:** `pl.training.workshop.m2.s01_testdoubles` · **Test:** `scripts/warsztat.sh test m2/s01`
**Czas:** ~15 min

### W skrócie

**Co robimy:** `TicketSale` sprzedaje bilety i ma czterech współpracowników: cennik, bramkę płatności, repozytorium i wysyłkę potwierdzeń. Zaczynamy od testu, w którym wszyscy są mockami, i krok po kroku dobieramy każdemu właściwą rolę.

**Zasada:** Rolę obiektu zastępczego wyznacza to, do czego służy w teście. **Stub** podaje dane wejściowe. **Fake** to uproszczona, ale działająca implementacja, którą pytamy o stan. **Spy** zapamiętuje wywołania, a test ocenia je na końcu. **Mock** z góry zna oczekiwany przebieg rozmowy i sam go weryfikuje. Domyślnie sprawdzamy wynik i stan; przebieg rozmowy sprawdzamy tylko wtedy, gdy sam jest częścią kontraktu.

**Efekt:** Zestaw z ostatniego kroku zatrzymuje wszystkie trzy błędy i przepuszcza nieszkodliwą refaktoryzację. Zestaw startowy robił odwrotnie: blokował refaktoryzację i nie zauważał złej kwoty.

### Co widzimy

Kod produkcyjny jest krótki i w tej scenie się nie zmienia:

```java
public String sell(String screeningId, int tickets, String card, String email) {
    Money total = prices.priceOf(screeningId).times(tickets);
    String authorization = payments.charge(card, total);
    String saleId = sales.save(new Sale(screeningId, tickets, total, authorization));
    receipts.send(email, "Sprzedaz " + saleId + ": " + total);
    return saleId;
}
```

`Variants` zawiera pięć wersji tej klasy: poprawną, poprawną po nieszkodliwej refaktoryzacji (cennik czytany dwa razy) oraz trzy z błędami: zła kwota, brak potwierdzenia, podwójne obciążenie karty. Dobry zestaw testów przepuszcza dwie pierwsze i zatrzymuje trzy ostatnie.

Test startowy zapisuje nazwy wszystkich wywołań i porównuje ich kolejność:

```java
public List<String> run(TicketSale.Factory factory) {
    var checks = new Checks();
    List<String> calls = new ArrayList<>();
    TicketSale sale = factory.create(
            screeningId -> {
                calls.add("priceOf");
                return Money.of("40.00");
            },
            (card, amount) -> {
                calls.add("charge");
                return "AUTH-7";
            },
            newSale -> {
                calls.add("save");
                return "S1";
            },
            (email, text) -> calls.add("send"));

    sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

    checks.equal("kolejność wywołań", List.of("priceOf", "charge", "save", "send"), calls);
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

1. Cennik i bramka płatności stają się stubami: zwracają ustalone wartości i niczego nie zapisują. Dla interfejsu z jedną metodą wystarczy wyrażenie lambda.
2. Powstaje `InMemorySaleRepository`, czyli fake. Naprawdę przechowuje sprzedaż w pamięci i nadaje numery, więc test może zapytać: „co zostało zapisane pod tym numerem?”.
3. Znika lista `calls` i porównanie kolejności. Test sprawdza zapisany rekord `Sale`, łącznie z kwotą.

**Przed (`SaleSuite.java`):**

```java
public List<String> run(TicketSale.Factory factory) {
    var checks = new Checks();
    List<String> calls = new ArrayList<>();
    TicketSale sale = factory.create(
            screeningId -> {
                calls.add("priceOf");
                return Money.of("40.00");
            },
            (card, amount) -> {
                calls.add("charge");
                return "AUTH-7";
            },
            newSale -> {
                calls.add("save");
                return "S1";
            },
            (email, text) -> calls.add("send"));

    sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

    checks.equal("kolejność wywołań", List.of("priceOf", "charge", "save", "send"), calls);
    return checks.failures();
}
```

**Po (`SaleSuite.java`):**

```java
public List<String> run(TicketSale.Factory factory) {
    var checks = new Checks();
    PriceList priceStub = screeningId -> Money.of("40.00");
    PaymentGateway paymentStub = (card, amount) -> "AUTH-7";
    var salesFake = new InMemorySaleRepository();
    TicketSale sale = factory.create(priceStub, paymentStub, salesFake, (email, text) -> {
    });

    String saleId = sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

    checks.equal("zapisana sprzedaż", new Sale("DIUNA", 2, Money.of("80.00"), "AUTH-7"), salesFake.find(saleId));
    return checks.failures();
}
```

**Po (nowy plik `InMemorySaleRepository.java`):**

```java
/** Fake: prawdziwie działające, tylko uproszczone repozytorium. Test pyta je o stan. */
final class InMemorySaleRepository implements SaleRepository {
    private final Map<String, Sale> sales = new LinkedHashMap<>();

    @Override
    public String save(Sale sale) {
        String id = "S" + (sales.size() + 1);
        sales.put(id, sale);
        return id;
    }

    Sale find(String id) {
        return sales.get(id);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m2/s01` - 4 testy zielone.
**Co powiedzieć:** test przestał opisywać, jak kod pracuje, i zaczął opisywać, co ma powstać. Dlatego nieszkodliwa refaktoryzacja przechodzi, a zła kwota już nie. Nadal nie widzimy skutków, które nie trafiają do repozytorium.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m2/s01 0 1`

### Krok 2: spy dla skutku ubocznego

**Zmiany:**

1. Powstaje `RecordingReceiptSender`, czyli spy. Nie wysyła maili, tylko zapamiętuje adres i treść.
2. Test podstawia go zamiast pustego wyrażenia lambda i na końcu porównuje listę wysłanych potwierdzeń z oczekiwaną.

**Przed (`SaleSuite.java`):**

```java
public List<String> run(TicketSale.Factory factory) {
    var checks = new Checks();
    PriceList priceStub = screeningId -> Money.of("40.00");
    PaymentGateway paymentStub = (card, amount) -> "AUTH-7";
    var salesFake = new InMemorySaleRepository();
    TicketSale sale = factory.create(priceStub, paymentStub, salesFake, (email, text) -> {
    });

    String saleId = sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

    checks.equal("zapisana sprzedaż", new Sale("DIUNA", 2, Money.of("80.00"), "AUTH-7"), salesFake.find(saleId));
    return checks.failures();
}
```

**Po (`SaleSuite.java`):**

```java
public List<String> run(TicketSale.Factory factory) {
    var checks = new Checks();
    PriceList priceStub = screeningId -> Money.of("40.00");
    PaymentGateway paymentStub = (card, amount) -> "AUTH-7";
    var salesFake = new InMemorySaleRepository();
    var receiptSpy = new RecordingReceiptSender();
    TicketSale sale = factory.create(priceStub, paymentStub, salesFake, receiptSpy);

    String saleId = sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

    checks.equal("zapisana sprzedaż", new Sale("DIUNA", 2, Money.of("80.00"), "AUTH-7"), salesFake.find(saleId));
    checks.equal("potwierdzenie", List.of("anna@kino.pl: Sprzedaz S1: 80.00"), receiptSpy.sent());
    return checks.failures();
}
```

**Po (nowy plik `RecordingReceiptSender.java`):**

```java
/** Spy: niczego nie wysyła, ale zapamiętuje, co miało zostać wysłane. Ocenia to test, a nie sam obiekt. */
final class RecordingReceiptSender implements ReceiptSender {
    private final List<String> sent = new ArrayList<>();

    @Override
    public void send(String email, String text) {
        sent.add(email + ": " + text);
    }

    List<String> sent() {
        return List.copyOf(sent);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m2/s01`
**Co powiedzieć:** potwierdzenie jest skutkiem, o który klient naprawdę zapyta, więc sprawdzamy jego treść. Spy nie ocenia niczego sam: zapisuje fakty, a decyzja zostaje w teście.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m2/s01 1 2`

### Krok 3: mock tylko tam, gdzie protokół jest kontraktem

**Zmiany:**

1. Powstaje `ExpectingPaymentGateway`, czyli mock. W konstruktorze dostaje oczekiwaną kartę i kwotę, sprawdza je przy każdym wywołaniu i liczy wywołania.
2. Test podstawia go zamiast stuba i na końcu woła `verify()`, które wymaga dokładnie jednego obciążenia.

**Przed (`SaleSuite.java`):**

```java
public List<String> run(TicketSale.Factory factory) {
    var checks = new Checks();
    PriceList priceStub = screeningId -> Money.of("40.00");
    PaymentGateway paymentStub = (card, amount) -> "AUTH-7";
    var salesFake = new InMemorySaleRepository();
    var receiptSpy = new RecordingReceiptSender();
    TicketSale sale = factory.create(priceStub, paymentStub, salesFake, receiptSpy);

    String saleId = sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

    checks.equal("zapisana sprzedaż", new Sale("DIUNA", 2, Money.of("80.00"), "AUTH-7"), salesFake.find(saleId));
    checks.equal("potwierdzenie", List.of("anna@kino.pl: Sprzedaz S1: 80.00"), receiptSpy.sent());
    return checks.failures();
}
```

**Po (`SaleSuite.java`):**

```java
public List<String> run(TicketSale.Factory factory) {
    var checks = new Checks();
    PriceList priceStub = screeningId -> Money.of("40.00");
    var paymentMock = new ExpectingPaymentGateway("4111", Money.of("80.00"), checks);
    var salesFake = new InMemorySaleRepository();
    var receiptSpy = new RecordingReceiptSender();
    TicketSale sale = factory.create(priceStub, paymentMock, salesFake, receiptSpy);

    String saleId = sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

    checks.equal("zapisana sprzedaż", new Sale("DIUNA", 2, Money.of("80.00"), "AUTH-7"), salesFake.find(saleId));
    checks.equal("potwierdzenie", List.of("anna@kino.pl: Sprzedaz S1: 80.00"), receiptSpy.sent());
    paymentMock.verify();
    return checks.failures();
}
```

**Po (nowy plik `ExpectingPaymentGateway.java`):**

```java
/**
 * Mock: z góry zna oczekiwany protokół i sam go weryfikuje. Używamy go tylko tutaj, bo liczba obciążeń karty
 * jest częścią kontraktu, a nie szczegółem implementacji.
 */
final class ExpectingPaymentGateway implements PaymentGateway {
    private final String expectedCard;
    private final Money expectedAmount;
    private final Checks checks;
    private int calls;

    ExpectingPaymentGateway(String expectedCard, Money expectedAmount, Checks checks) {
        this.expectedCard = expectedCard;
        this.expectedAmount = expectedAmount;
        this.checks = checks;
    }

    @Override
    public String charge(String card, Money amount) {
        calls++;
        checks.equal("karta", expectedCard, card);
        checks.equal("kwota obciążenia", expectedAmount, amount);
        return "AUTH-7";
    }

    void verify() {
        checks.equal("dokładnie jedno obciążenie", 1, calls);
    }
}
```

**Uruchom:** `scripts/warsztat.sh test m2/s01` - ostatni zestaw zatrzymuje dokładnie trzy wersje z błędem.
**Co powiedzieć:** przy płatności liczba wywołań jest częścią umowy z klientem: drugie obciążenie to prawdziwe pieniądze. Liczba odczytów cennika nie jest, dlatego tam został stub.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m2/s01 2 3`

### Rozwiązanie i uzasadnienie

Cztery współpracowniki, cztery decyzje: cennik podaje dane (stub), repozytorium przechowuje wynik (fake), potwierdzenie jest obserwowanym skutkiem (spy), płatność ma ścisły protokół (mock). Obiekty zastępcze napisaliśmy ręcznie, żeby było widać ich role. Biblioteka w rodzaju Mockito skraca zapis, ale nie podejmuje tych decyzji za nas.

### Pułapki

- Nazwa z biblioteki nie przesądza o roli: obiekt utworzony przez `mock(...)`, który tylko zwraca wartość, jest stubem.
- Weryfikowanie każdego wywołania zamienia test w kopię implementacji i blokuje refaktoryzację.
- Fake może zachowywać się inaczej niż prawdziwy adapter. Warto uruchomić na obu ten sam test kontraktowy.
- Baza w pamięci nie sprawdzi zapytań SQL, ograniczeń ani transakcji. Do tego potrzebny jest test integracyjny.

### Pytanie do sali

W Waszym projekcie: ile testów przestaje przechodzić po zmianie, która nie zmienia zachowania? Co to mówi o użytych w nich mockach?

## Scena s02. Pokrycie kodu - pełne linie, pominięta gałąź i słabe asercje

**Temat ze slajdów:** 2.6. Pokrycie kodu (Code Coverage): wykonane nie znaczy sprawdzone; 2.6. Pokrycie wskazuje luki, a nie jakość testów
**Pakiet:** `pl.training.workshop.m2.s02_coverage` · **Test:** `scripts/warsztat.sh test m2/s02`
**Czas:** ~12 min

### W skrócie

**Co robimy:** Reguła zwrotu za bilety ma dwa warunki i pięć liczonych linii. Piszemy do niej kolejno cztery zestawy testów i za każdym razem odczytujemy trzy liczby: pokrycie linii, pokrycie gałęzi i liczbę wykrytych mutantów.

**Zasada:** Pokrycie mówi, który kod został **wykonany**, a nie który został **sprawdzony**. Linia bez asercji jest pokryta tak samo jak linia z asercją. Pokrycie gałęzi jest dokładniejsze niż pokrycie linii, ale też nie widzi granic ani wartości. O sile testów więcej mówi test mutacyjny: celowo psujemy kod i patrzymy, czy któryś test to zauważy.

**Efekt:** Od pierwszego kroku raport pokazuje 100% linii. Wykrytych mutantów jest kolejno 0, 1, 2 i 5 z 5.

### Co widzimy

`TracedRefundPolicy` to kod produkcyjny z dopisanymi licznikami, które naśladują JaCoCo:

```java
public Money refund(int hoursBefore, Money paid) {
    coverage.line(1);
    Money refund = paid;
    if (coverage.branch("mniej niż 24 h", hoursBefore < 24)) {
        coverage.line(2);
        refund = paid.percent(50);
    }
    coverage.line(3);
    refund = refund.minus(FEE).max(Money.ZERO);
    if (coverage.branch("po rozpoczęciu", hoursBefore <= 0)) {
        coverage.line(4);
        refund = Money.ZERO;
    }
    coverage.line(5);
    return refund;
}
```

`Mutants` zawiera pięć wersji tej reguły z jednym celowym błędem: przesunięta granica 24 godzin, zwrot w chwili rozpoczęcia seansu, 40% zamiast 50%, brak potrącenia i ujemny zwrot.

Test startowy ktoś napisał po to, żeby raport był zielony:

```java
public List<String> run(RefundPolicy policy) {
    var checks = new Checks();
    policy.refund(0, Money.of("100.00"));
    return checks.failures();
}
```

Wywołanie z zerem godzin spełnia oba warunki, więc przechodzi przez wszystkie linie. Wynik nie jest sprawdzany.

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

**Przed (`RefundSuite.java`):**

```java
public List<String> run(RefundPolicy policy) {
    var checks = new Checks();
    policy.refund(0, Money.of("100.00"));
    return checks.failures();
}
```

**Po (`RefundSuite.java`):**

```java
public List<String> run(RefundPolicy policy) {
    var checks = new Checks();
    checks.equal("po rozpoczęciu seansu nie ma zwrotu",
            Money.of("0.00"), policy.refund(0, Money.of("100.00")));
    return checks.failures();
}
```

**Uruchom:** `scripts/warsztat.sh test m2/s02` - 7 testów zielonych.
**Co powiedzieć:** raport pokrycia nie odróżnia tych dwóch testów. Mutant „zwrot także w chwili rozpoczęcia” je odróżnia. Gałęzie nadal pokazują 2/4: nikt nie sprawdził, co się dzieje, gdy warunki są fałszywe.
**Snapshot:** `step1/` · **Różnica:** `scripts/warsztat.sh diff m2/s02 0 1`

### Krok 2: druga strona każdego warunku

**Zmiany:**

1. Dochodzi przypadek „dwa dni wcześniej”, w którym oba warunki są fałszywe. To podpowiedź z raportu pokrycia gałęzi i właśnie do tego raport nadaje się najlepiej.
2. Pokrycie gałęzi rośnie do 4/4. W wielu projektach praca skończyłaby się w tym miejscu.

**Przed (`RefundSuite.java`):**

```java
public List<String> run(RefundPolicy policy) {
    var checks = new Checks();
    checks.equal("po rozpoczęciu seansu nie ma zwrotu",
            Money.of("0.00"), policy.refund(0, Money.of("100.00")));
    return checks.failures();
}
```

**Po (`RefundSuite.java`):**

```java
public List<String> run(RefundPolicy policy) {
    var checks = new Checks();
    checks.equal("po rozpoczęciu seansu nie ma zwrotu",
            Money.of("0.00"), policy.refund(0, Money.of("100.00")));
    checks.equal("dwa dni wcześniej: całość bez 3 zł",
            Money.of("97.00"), policy.refund(48, Money.of("100.00")));
    return checks.failures();
}
```

**Uruchom:** `scripts/warsztat.sh test m2/s02`
**Co powiedzieć:** mamy komplet linii i gałęzi, a trzy z pięciu błędów nadal przechodzą. Przypadek z zerem godzin wykonał linię z 50%, ale jej wynik został potem nadpisany zerem, więc nikt go nie zobaczył.
**Snapshot:** `step2/` · **Różnica:** `scripts/warsztat.sh diff m2/s02 1 2`

### Krok 3: przypadki z reguł, nie z raportu

**Zmiany:**

1. Każda granica dostaje przypadek z obu stron: 0 i 1 godzina oraz 23 i 24 godziny.
2. Zastępujemy wygodne „48 godzin” dokładną granicą 24, bo to na niej najłatwiej o pomyłkę `<` i `<=`.
3. Mała kwota (4 zł) sprawdza regułę, której raport w ogóle nie pokazuje: zwrot nie może być ujemny.

**Przed (`RefundSuite.java`):**

```java
public List<String> run(RefundPolicy policy) {
    var checks = new Checks();
    checks.equal("po rozpoczęciu seansu nie ma zwrotu",
            Money.of("0.00"), policy.refund(0, Money.of("100.00")));
    checks.equal("dwa dni wcześniej: całość bez 3 zł",
            Money.of("97.00"), policy.refund(48, Money.of("100.00")));
    return checks.failures();
}
```

**Po (`RefundSuite.java`):**

```java
public List<String> run(RefundPolicy policy) {
    var checks = new Checks();
    checks.equal("po rozpoczęciu seansu nie ma zwrotu",
            Money.of("0.00"), policy.refund(0, Money.of("100.00")));
    checks.equal("godzinę wcześniej: połowa bez 3 zł",
            Money.of("47.00"), policy.refund(1, Money.of("100.00")));
    checks.equal("23 godziny wcześniej: połowa bez 3 zł",
            Money.of("47.00"), policy.refund(23, Money.of("100.00")));
    checks.equal("dokładnie 24 godziny wcześniej: całość bez 3 zł",
            Money.of("97.00"), policy.refund(24, Money.of("100.00")));
    checks.equal("zwrot nigdy nie jest ujemny",
            Money.of("0.00"), policy.refund(1, Money.of("4.00")));
    return checks.failures();
}
```

**Uruchom:** `scripts/warsztat.sh test m2/s02` - ostatni zestaw wykrywa 5 z 5 mutantów.
**Co powiedzieć:** pokrycie nie zmieniło się między krokiem 2 a 3, a siła testów wzrosła ponad dwukrotnie. Raport wskazuje miejsca niewykonane. Przypadki testowe wynikają z reguł biznesowych.
**Snapshot:** `step3/` · **Różnica:** `scripts/warsztat.sh diff m2/s02 2 3`

### Rozwiązanie i uzasadnienie

Pięć przypadków opisuje całą regułę: trzy przedziały czasu, dwie granice i dolny limit kwoty. W prawdziwym projekcie pokrycie zmierzy JaCoCo (`mvn verify`, raport w `target/site/jacoco`), a mutanty wygeneruje narzędzie takie jak PIT. Liczniki w tej scenie są napisane ręcznie, żeby było widać, co dokładnie się liczy.

### Pułapki

- Próg pokrycia jako cel zespołu zachęca do testów bez asercji, takich jak ten ze startu.
- Jedna średnia dla całego systemu ukrywa krytyczny moduł bez testów wśród dobrze pokrytych getterów.
- Wysokie pokrycie starego kodu bez przeczytania testów daje fałszywe poczucie bezpieczeństwa przed refaktoryzacją.
- Wszystkich mutantów nie zawsze da się wykryć: niektóre zmiany nie wpływają na zachowanie.

### Pytanie do sali

Masz wybrać jedną liczbę, którą zobaczy kierownictwo: pokrycie linii, pokrycie gałęzi czy wynik testów mutacyjnych? Jakie zachowanie zespołu wywoła każda z nich?

## Proponowana kolejność pokazu

1. s01 obiekty zastępcze (15 min): najpierw przewidywania sali, potem tabela wyników.
2. s02 pokrycie kodu (12 min): po każdym kroku zapytaj, czy na tym można skończyć.
3. m4/s00 test charakteryzujący (moduł 4): co zrobić, gdy testów nie ma wcale.
4. m7/s01 szew dla zadania przypomnień (moduł 7): co zrobić, gdy testu nie da się napisać.

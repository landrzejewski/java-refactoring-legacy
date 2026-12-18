# m6/s02 – Członkostwo w trzech serwisach: polimorfizm zamiast powtarzanych instrukcji switch

**Slajdy:** 6.2 (Ten sam warunek w wielu metodach · Polimorfizm zamiast instrukcji warunkowej · Miejsce tworzenia obiektów i granice polimorfizmu) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Replace Conditional with Polymorphism (Fowler), objaw: Repeated Switches
**Kod:** `start/Membership.java`, `start/*Service.java`, `start/MembershipMapper.java` · kontrakt (nie zmieniaj): `MembershipCatalog`, `MembershipType`, konstruktor `MembershipModule()`
**Test:** `scripts/warsztat.sh test m6/s02` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Fowler nazywa ten objaw powtarzanymi instrukcjami `switch` (Repeated Switches). Pole `type` określa rodzaj obiektu, który nie zmienia się przez całe jego życie, a od rodzaju zależy kilka reguł w różnych miejscach. Każda z nich sprawdza ten sam warunek, więc nowy rodzaj wymaga odnalezienia i zmiany wszystkich takich miejsc. Kompilator pomoże tylko w wyrażeniu `switch` bez `default`. Łańcuch `if` przepuści nowy rodzaj bez ostrzeżenia.

Polimorfizm przenosi wybór na mechanizm języka: maszyna wirtualna wybiera implementację według klasy obiektu (wiązanie dynamiczne). Mechanika:

1. hierarchia typów odpowiadająca rodzajom i jedna metoda tworząca obiekty;
2. metoda z warunkiem trafia do typu bazowego;
3. gałąź po gałęzi do klas rodzajów, testy po każdej;
4. pusty warunek: metoda staje się abstrakcyjna.

Po refaktoryzacji wiedza o rodzajach zostaje w jednym miejscu: tam, gdzie obiekty powstają. Robert Martin dopuszcza jeden `switch` tworzący obiekty polimorficzne, ukryty przed resztą systemu (fabryka, mapper bazy). Trzeba jednak znaleźć **wszystkie** miejsca tworzenia, także te, których kompilator nie widzi, np. deserializację JSON.

Granice: refaktoryzacja pasuje, gdy rodzaj jest trwały. Rodzaj zmieniający się w czasie prowadzi do Stanu (6.7), a algorytm wybierany przez klienta do Strategii (6.1). Nowe rodzaje stają się tanie, a nowe operacje drogie, bo trzeba je dodać w każdej klasie (6.15).

## Sytuacja

Członkostwo ma pole `type` (`BASIC`, `PLUS`, `BUSINESS`) i liczbę użytkowników. Trzy serwisy sprawdzają rodzaj, każdy po swojemu:

```java
// BillingService
return switch (membership.getType()) {
    case BASIC -> new BigDecimal("0.00");
    case PLUS -> PLUS_FEE;
    case BUSINESS -> USER_FEE.multiply(BigDecimal.valueOf(membership.getUsers()));
};
// LoyaltyService
if (membership.getType() == MembershipType.PLUS) { return 2; }
else if (membership.getType() == MembershipType.BUSINESS) { return 3; }
return 1;
```

Biznes chce dodać członkostwo `STUDENT`. Kompilator wskaże brakujący przypadek w `BillingService` i `ShippingService`, ale `LoyaltyService` po cichu da studentom mnożnik 1. Rodzaj członkostwa ustala się przy zakładaniu konta i się nie zmienia, więc to przypadek dla polimorfizmu, a nie dla Stanu.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s02 0 1`.

0. **Najpierw tabela reguł.** `MembershipContractTest` sprawdza każdą regułę dla każdego rodzaju, firmę bez użytkowników i nieznany kod `GOLD` z bazy.
1. **Hierarchia i jedna metoda tworząca (`step1`).** `Membership` staje się interfejsem `sealed` z rekordami `Basic`, `Plus`, `Business(customerId, users)`. Mapper tworzy właściwy rekord w jednym `switch`. Serwisy nadal pytają o `type()`, a w `BillingService` pojawia się tymczasowe rzutowanie na `Business`.
   **Dlaczego:** najpierw musi istnieć miejsce, do którego trafią gałęzie. Mapper to jedyne miejsce tworzenia, więc tylko on zna rodzaje.
2. **Opłata miesięczna do typów (`step2`).** `monthlyFee()` jest abstrakcyjna w `Membership`. Każdy rekord ma swoją regułę i swoje stałe, a `BillingService` tylko deleguje. Rzutowanie znika.
   **Dlaczego:** jedna reguła na krok i jeden przebieg testów. Dane (`users`, stawka) trafiają do jedynego rodzaju, który ich używa.
3. **Próg darmowej dostawy (`step3`).** To samo dla `freeShippingThreshold()`.
4. **Mnożnik punktów i usunięcie `type()` (`step4`).** Łańcuch `if` znika, a `Basic` dostaje jawne `return 1` zamiast gałęzi „w pozostałych przypadkach”. Nikt poza mapperem nie pyta już o rodzaj, więc `type()` znika z interfejsu.
   **Dlaczego:** gdy warunek jest pusty, metoda staje się abstrakcyjna. Nowy rodzaj bez którejś reguły się nie skompiluje.

## Na co uważać

- **Nieznany kod w bazie.** Start tłumaczy kod przez `MembershipType.valueOf`, więc `GOLD` kończy się `IllegalArgumentException` z komunikatem `No enum constant ….GOLD`. „Porządny” `switch` na napisie z własnym komunikatem albo z `default -> new Basic(...)` zmienia zachowanie dla błędnych danych. Łapie to `unknownTypeFailsLikeBefore`.
- **Gałąź „w pozostałych przypadkach”.** Mnożnik `BASIC` w start nie ma własnej gałęzi. Przy przenoszeniu łatwo go zgubić albo dać `Basic` złą wartość. Wykrywa to parametryzowany test `pointsMultiplier`.
- **Skala `BigDecimal` i przypadki brzegowe.** Firma bez użytkowników płaci `0.00`. Skrót `if (users == 0) return BigDecimal.ZERO` zmienia wynik dla `equals`. Łapie to `businessWithoutUsersPaysNothing`.
- **Wszystkie miejsca tworzenia.** Tu jest jedno: mapper. W prawdziwym systemie szukaj też deserializacji JSON, bibliotek mapujących i refleksji. Kompilator nie wskaże miejsca, które tworzy obiekt starej klasy przez refleksję.
- **Czy rodzaj jest trwały?** Gdyby klient mógł przejść z `BASIC` na `PLUS` w trakcie życia obiektu, obiekt musiałby zmienić klasę. Wtedy właściwy kierunek to Stan (6.7).
- **Nowe operacje są teraz droższe.** Czwarta reguła oznacza zmianę trzech rekordów. Jeśli częściej przybywa operacji niż rodzajów, rozważ układ z punktu 6.15.

## Testy

- `MembershipContractTest` (abstrakcyjny): trzy testy `@ParameterizedTest` z tabelą „rodzaj → wynik” (po jednym na regułę), firma bez użytkowników i nieznany kod. Każda podklasa podaje tylko punkt wejścia `MembershipModule`.
- `Step4Test` ma dodatkowy test struktury: `MembershipType` występuje tylko w `MembershipMapper.java`, czyli o rodzaj pyta już wyłącznie miejsce tworzenia.

## Efekt

Członkostwo `STUDENT` to nowy rekord i jedna gałąź w mapperze. Kompilator wymusi wszystkie trzy reguły, a serwisy się nie zmieniają.

## Pytanie kontrolne

Dlaczego jeden `switch` w mapperze jest w porządku, a trzy w serwisach nie? Co by się stało, gdyby klient mógł zmienić rodzaj członkostwa w trakcie życia obiektu?

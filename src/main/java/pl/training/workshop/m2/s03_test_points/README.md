# m2/s03 – Potwierdzenie zamówienia: miejsce zmiany, miejsce testowania i test, który nie przeszkadza refaktoryzacji

**Slajdy:** 2.3 (Kod legacy i siatka bezpieczeństwa · Znaczenie przechodzących testów · Testowanie zachowania a testowanie implementacji · Cechy dobrego testu · Miejsce zmiany i miejsce testowania)
**Technika:** pokryj i modyfikuj (cover and modify) i algorytm zmiany w kodzie legacy (Feathers); Extract Class, Extract Variable, Inline Method (Fowler)
**Kod:** `start/OrderConfirmationService.java` · kontrakt (nie zmieniaj): `OrderConfirmations`, `Confirmation`, `CustomerOrder`, `OrderItem`, `VatRates`, `Mailer`, konstruktor `OrderConfirmationService(VatRates, Mailer)`
**Test:** `scripts/warsztat.sh test m2/s03` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Feathers definiuje kod legacy jako **kod bez testów**. Zamiast „edytuj i módl się” proponuje „pokryj i modyfikuj”: najpierw objąć zmieniany fragment testami, potem go zmieniać. Testy są siatką bezpieczeństwa. Nie zapobiegają błędom, ale wykrywają je, gdy przyczyna ogranicza się do ostatniego kroku.

**Zielony zestaw testów** mówi tylko, że żaden test nie zauważył różnicy w tym, co sprawdza. **Czułość** sprawdza się wprost: celowo psujesz kod (np. `>` na `>=`) i patrzysz, czy test pada.

**Test zachowania a test implementacji.** Test, który sprawdza metody prywatne, liczbę wywołań wewnętrznych współpracowników albo kolejność kroków bez znaczenia dla wyniku, pęka po poprawnej refaktoryzacji. To **fałszywy alarm**. Kilka takich alarmów i zespół zaczyna poprawiać testy bez analizy, a wtedy przepuszcza też prawdziwe regresje.

Khorikov opisuje dobry test czterema cechami: ochrona przed regresją, **odporność na refaktoryzację**, szybka informacja zwrotna, łatwość utrzymania. Odporności nie poświęca się w kompromisie.

**Algorytm zmiany (Feathers):**

1. Miejsca zmiany.
2. Miejsca testowania.
3. Rozerwanie zależności.
4. Testy.
5. Zmiana i refaktoryzacja.

Miejsce zmiany i miejsce testowania nie muszą się pokrywać. Metodę prywatną testuje się przez publiczną.

## Sytuacja

```java
public Confirmation confirm(CustomerOrder order) {
    BigDecimal total = calculateTotal(order);            // miejsce zmiany: prywatne
    ...
    mailer.send(order.email(), "Potwierdzenie " + order.id(), body);
    return new Confirmation(order.id(), total, body);   // miejsce testowania: wynik i mail
}
```

Cennik ma się wkrótce zmienić, a reguła ceny siedzi w prywatnym `calculateTotal`:

- VAT według kategorii;
- osobna ścieżka dla stawki 0;
- darmowa dostawa **powyżej** 200 zł.

Stawkę odczytuje się dwa razy na pozycję. W repozytorium jest już test `ImplementationCoupledTest`. Woła `calculateTotal` przez refleksję i liczy wywołania `VatRates`. Przechodzi, ale sprawdza budowę kodu, a nie wynik.

## Kroki

0. **Algorytm zmiany przed pierwszym ruchem.** Miejsce zmiany to `calculateTotal`. Miejsce testowania to `confirm(order)`: `Confirmation.total()` i treść maila. Zależności (`VatRates`, `Mailer`) już przychodzą przez konstruktor, więc krok „rozerwij zależności” jest pusty. Testy: przeczytaj `TestPointsContractTest`. Sprawdza tylko kwoty i maile, z granicą 200.00/200.01 i stawką 0. Porównaj go z `ImplementationCoupledTest`. Oba są zielone na start, ale tylko jeden przetrwa refaktoryzację.
1. **Extract Class `OrderTotalCalculator` (`step1`).** Ciało `calculateTotal` przechodzi do nowej klasy bez zmian logiki (tylko literały progu i dostawy dostają nazwy stałych), a prywatne `calculateTotal` zostaje jako delegat.
   **Dlaczego:** reguła ceny dostaje własną klasę, czyli nowe, węższe miejsce testowania dla przyszłej zmiany cennika. Delegat zostaje, żeby krok zmieniał jedną rzecz.
2. **Extract Variable `rate` (`step2`).** W kalkulatorze stawka jest odczytywana raz na pozycję.
   **Dlaczego:** usuwa powtórzenie. `VatRates` to zależność wewnętrzna bez skutków ubocznych, więc liczba wywołań nie należy do zachowania obserwowalnego. Kontrakt przechodzi, a **test liczący wywołania pęka: fałszywy alarm** (pokazuje to `Step2Test.countingTestRaisesFalseAlarm`).
3. **Inline Method `calculateTotal` (`step3`).** `confirm` woła kalkulator bezpośrednio.
   **Dlaczego:** delegat był rozwiązaniem przejściowym. Kontrakt znowu przechodzi, a **test przez refleksję pęka: drugi fałszywy alarm** (`Step3Test.reflectionTestRaisesFalseAlarm`).

Pokaz na żywo: `scripts/warsztat.sh jump m2/s03 2` i uruchom `ImplementationCoupledTest`. Jest czerwony, choć wszystkie testy zachowania są zielone. Powrót: `scripts/warsztat.sh reset m2/s03`.

## Na co uważać

- **Zielony nie znaczy chroniony.** Bez przypadku „dokładnie 200.00” zestaw jest zielony także dla mutanta `>` → `>=`. `SensitivityTest.withoutBoundaryCaseTheMutantSurvives` to pokazuje, a `onlyBoundaryCaseKillsTheMutant` dowodzi, że chroni tylko ten jeden przypadek. Zrób to samo ręcznie: zmień `>` na `>=` w `start/OrderConfirmationService.java` i uruchom `StartTest`. Padnie `exactly200PaysShipping` (i tylko on). Przywróć plik.
- **„Uelastycznienie” testu sprzężonego** (np. `atLeast(1)` zamiast dokładnej liczby wywołań) nie rozwiązuje problemu. Test dalej nie sprawdza kwoty: przepuści błędną kwotę, jeśli liczba wywołań się zgodzi. Taki test zastępuje się testem zachowania, a nie poprawia.
- **Liczba wywołań bywa zachowaniem**, ale tylko wtedy, gdy wywołanie jest skutkiem widocznym dla kogoś innego: obciążenie karty, mail. Dla `VatRates` nie jest. Gdyby `VatRates` pobierał stawki z zewnętrznej usługi z limitem zapytań, odpowiedź byłaby inna (zob. punkt 2.5, zależności zarządzane i niezarządzane).
- **Stawka 0 ma osobną ścieżkę** (kwota netto bez `setScale`). Przy porządkach w kalkulatorze kuszące jest „uproszczenie” do jednego wzoru. Dla cen z dwoma miejscami po przecinku wynik jest ten sam. Dla ceny z trzema miejscami (1.005) start dolicza do sumy 1.005, a „uproszczony” wzór zaokrągla pozycję do 1.01. `zeroRate` sprawdza tylko pierwszy przypadek. Rozważ, czy to wystarczy.
- **Wyjątek przed mailem.** Nieznana kategoria kończy się wyjątkiem ze stawek, zanim wyjdzie mail. Łapie to `unknownCategoryFailsBeforeMail`.

## Testy

| klasa | gdzie działa | co pokazuje |
| --- | --- | --- |
| `TestPointsContractTest` (7) | start, step1–3 | zachowanie przez `confirm`: kwoty z granicami, mail, wyjątek przed mailem |
| `ImplementationCoupledTest` (2) | tylko start | test sprzężony: refleksja i liczenie wywołań |
| `Step2Test`, `Step3Test` (+1) | step2, step3 | te same asercje sprzężone kończą się błędem, choć kontrakt przechodzi: fałszywe alarmy |
| `SensitivityTest` (2) | mutant `>=` | przypadek graniczny jako jedyna ochrona progu |

Tabela przypadków `CASES` jest wspólna dla kontraktu i testu czułości.

## Efekt

Reguła ceny ma własną klasę i może dostać szybkie, wąskie testy jednostkowe. Zmiana cennika będzie zmianą w jednym miejscu, pod osłoną testów, które nie pękną przy kolejnej refaktoryzacji. Test sprzężony można usunąć: wszystko, co sprawdzał w sensie zachowania, sprawdza kontrakt, i to dokładniej.

## Pytanie kontrolne

Test przestał przechodzić po refaktoryzacji, która nie zmieniła zachowania. Co to mówi o teście, a nie o kodzie? Jak go poprawić, żeby nie stracić ochrony przed regresją?

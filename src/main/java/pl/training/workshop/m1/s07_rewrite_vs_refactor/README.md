# m1/s07 – Kalkulator faktur: przepisać czy refaktoryzować? Ukryte reguły, strategia pośrednia i decyzja jako hipoteza

**Slajdy:** 1.7 (Refaktoryzacja, przepisanie i modernizacja · Ryzyka przepisania systemu · Strategie pośrednie · Kryteria wyboru między zmianą stopniową a przepisaniem · Pełny koszt przepisania · Sytuacje uzasadniające wymianę · Decyzja jako hipoteza)
**Technika:** testy przypinające ukryte reguły, refaktoryzacja lokalna (Extract Method, nazwane stałe), opakowanie interfejsem (strategia pośrednia), test luki przepisania
**Kod:** `start/InvoiceCalculator.java`, `NewInvoiceCalculator.java` · kontrakt (nie zmieniaj): `InvoiceCalculation`, `InvoiceLine`, `InvoiceTotals`, `VatCategory`, konstruktor `InvoiceCalculator()` i metoda `calculate(List<Object[]>, String)`
**Test:** `scripts/warsztat.sh test m1/s07` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

- **Trzy drogi.**
  - Refaktoryzacja: zmiana struktury bez zmiany zachowania, małymi krokami.
  - Przepisanie: nowa implementacja. Nie dziedziczy automatycznie reguł starej, ani opisanych, ani ukrytych.
  - Modernizacja: pojęcie najszersze, obejmuje oba powyższe, a także migrację platformy i danych.

  Wybór zaczyna się od mierzalnego celu.
- **Ryzyka przepisania.**
  - Ukryte reguły (Spolsky: nieelegancki kod często zawiera wiedzę zdobytą przy naprawianiu błędów).
  - Cel ruchomy.
  - Efekt drugiego systemu (Brooks).
- **Strategie pośrednie:** pozostawienie, stabilizacja, refaktoryzacja lokalna, opakowanie interfejsem, stopniowe zastępowanie, pełne przepisanie. Każda ma swoje główne ryzyko.
- **Kryteria:** zachowanie, zakres, platforma, wiedza, ciągłość działania, ekonomia. Nie mają równej wagi.
- **Pełny koszt przepisania:** odtworzenie wymagań (także ukrytych), równoległe utrzymanie, migracja danych, integracje, testy, równoległe działanie i wyłączenie starego systemu.
- **Decyzja jako hipoteza:**
  1. problem, mierzalny wynik i niezmienne zachowania;
  2. dane;
  3. co najmniej trzy strategie, w tym pozostawienie;
  4. pełny koszt;
  5. eksperyment z limitem czasu;
  6. założenia, warunki przerwania i termin ponownej oceny.

## Sytuacja

`InvoiceCalculator` z 2014 roku ma stary interfejs (`List<Object[]>` na wejściu, `BigDecimal[]` na wyjściu). Zawiera trzy reguły, których nie opisuje żadna dokumentacja:

1. VAT zaokrąglany dla każdej pozycji osobno, a nie od sumy;
2. VAT 0% dla nabywcy z unijnym NIP (wewnątrzwspólnotowa dostawa towarów);
3. faktura zerowa ma 0,01 zł, bo po incydencie INC-2017-031 ERP odrzucał faktury zerowe.

Ktoś z zespołu w weekend napisał `NewInvoiceCalculator`: kilkanaście linii ze strumieniami, „zgodnie z dokumentacją”. Na zwykłej fakturze wynik się zgadza. Pytanie zespołu: „po co męczyć się ze starym, skoro nowy jest gotowy?”.

## Kroki

0. **Uruchom `RewriteGapTest`.** Na zwykłej fakturze obie implementacje są zgodne, a na trzech nazwanych wejściach różne. Lista `LOST_RULES` to pozycje, których brakuje w szacunku „przepisanie zajmie weekend”.
1. **Przypięcie ukrytych reguł (`step1`).** Kontrakt `InvoiceRulesContractTest` ma po jednym teście na regułę. W kodzie pojawiają się komentarze „REGUŁA UKRYTA n” z nazwą testu i incydentu.
   **Dlaczego:** to stabilizacja (testy), strategia z tabeli „Strategie pośrednie” zaraz po pozostawieniu. Reguły przestają być ukryte, a ich lista staje się wymaganiem dla każdej przyszłej implementacji.
2. **Refaktoryzacja lokalna (`step2`).** Stałe (`EU_PREFIXES`, `MINIMUM_INVOICE`, stawki) i wyodrębnione metody `lineVat`, `isIntraCommunitySupply`, `rateOf`. Sygnatura i zachowanie bez zmian.
   **Dlaczego:** zachowanie jest wartościowe, więc pasuje strategia „refaktoryzacja lokalna”. Jej główne ryzyko, regresja przy słabych testach, ogranicza krok 1.
3. **Opakowanie interfejsem (`step3`).** `LegacyInvoiceCalculation implements InvoiceCalculation` tłumaczy `InvoiceLine` na `Object[]` i z powrotem. Stary kalkulator zostaje bez zmian.
   **Dlaczego:** klienci dostają czystą granicę, a za nią można później postawić nową implementację. Najpierw musi przejść `InvoiceRulesContractTest`, czyli `RewriteGapTest` nie może pokazywać luk. Dopiero wtedy można ją przełączyć. Przepisanie przestaje być decyzją „wszystko albo nic” i staje się eksperymentem z warunkiem stopu.

## Na co uważać

- **„Uproszczenie” do VAT od sumy** (tak liczy `NewInvoiceCalculator`). Łapie je `vatRoundedPerLine` (0,06, a nie 0,07).
- **„Martwy” warunek `gross.signum() == 0`.** Wygląda na zbędny, ale to poprawka po incydencie. Usunięcie łapie `zeroInvoiceBecomesOneGrosz`.
- **Zmiana listy krajów przy przenoszeniu do `Set`.** Usunięcie `!startsWith("PL")` jest bezpieczne tylko dlatego, że `PL` nie ma na liście. Dopisanie `PL` do zbioru łapie `polishBuyerPaysVat`. Grecja ma przedrostek `EL`, a nie `GR`, ale „poprawienia” `EL` na `GR` żaden test nie łapie, bo kontrakt nie ma greckiego nabywcy. Przy przepisywaniu listy porównaj ją znak po znaku.
- **Wyciek starego modelu przez granicę.** `Object[]` nie może pojawić się w `InvoiceCalculation`. To główne ryzyko opakowania: utrwalenie starego modelu.
- **Naprawianie `NewInvoiceCalculator` w tej scenie.** Nowa implementacja to materiał do decyzji, a nie zadanie. Testy luk przechodzą, gdy implementacje się różnią. Po przeniesieniu reguły test luki pada, a wtedy usuwa się pozycję z `LOST_RULES`.

## Testy

- `InvoiceRulesContractTest`: 6 testów, w tym trzy reguły ukryte. W start, step1 i step2 kontrakt rozmawia ze starym API przez pomocnika testów `LegacyApi`. Od step3 robi to przez produkcyjne `LegacyInvoiceCalculation`.
- `RewriteGapTest`: osobna klasa, nie dziedziczy po kontrakcie. Ma jeden test zgodności, trzy testy luk (`assertNotEquals`) i test, że lista `LOST_RULES` ma tyle pozycji, ile jest testów luk.

## Efekt

Decyzja „przepisać czy refaktoryzować” opiera się teraz na danych: trzy nazwane luki, granica, za którą można bezpiecznie podstawić nową implementację, i test, który powie, kiedy luki znikną.

### Szablon decyzji-hipotezy (slajd „Decyzja jako hipoteza”), wypełniony dla tej sceny

| Krok | Treść |
| --- | --- |
| problem i mierzalny wynik | nowa stawka VAT lub nowy wyjątek podatkowy wdrażany w 1 dzień zamiast 2 tygodni |
| zachowania, których nie wolno zmienić | `InvoiceRulesContractTest`: VAT per pozycja, WDT 0%, minimum 0,01 zł, format kwot |
| dane | 3 ukryte reguły; 6 zmian w kalkulatorze w roku; 2 incydenty związane z fakturami; integracja z ERP |
| strategia A: pozostawienie | koszt 0; ryzyko: każda zmiana VAT dalej trwa 2 tygodnie |
| strategia B: refaktoryzacja lokalna + opakowanie (kroki 1–3) | 2–4 dni; ryzyko: utrwalenie starego modelu za interfejsem |
| strategia C: przepisanie (`NewInvoiceCalculator`) | „weekend” + przeniesienie 3 reguł + równoległe działanie z ERP: 2–4 tygodnie; ryzyko: kolejne nieznane reguły |
| eksperyment (limit czasu) | 2 dni: przenieść reguły do nowej implementacji za `InvoiceCalculation` i uruchomić oba kalkulatory na fakturach z ostatniego miesiąca, porównując wyniki |
| warunki przerwania | więcej niż 2 nowe nieznane reguły w porównaniu albo przekroczony limit 2 dni → zostaje strategia B |
| termin ponownej oceny | po kolejnej zmianie stawek VAT albo za kwartał |

## Pytanie kontrolne

Dlaczego przepisanie, które na zwykłych danych daje te same wyniki, nie jest jeszcze gotowe do przełączenia? Co musi się stać z listą `LOST_RULES`, zanim zespół przełączy `InvoiceCalculation` na nową implementację?

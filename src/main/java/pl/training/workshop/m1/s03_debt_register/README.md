# m1/s03 – Trzy kopie rabatu stałego klienta: rejestr długu, ograniczenie i spłata po jednej kopii

**Slajdy:** 1.3 (Metafora długu technicznego · Kapitał i odsetki · Kwadrant długu technicznego · Co nie jest długiem technicznym · Rejestr długu technicznego · Strategie postępowania z długiem)
**Technika:** rejestr długu, ograniczenie testem zgodności kopii, Extract Function (Fowler) i podmiana kopii po jednej
**Kod:** `start/CartSummary.java`, `start/CheckoutService.java`, `start/InvoiceIssuer.java`, `register/` · kontrakt (nie zmieniaj): `CartSummaryView`, `CheckoutCalculation`, `InvoiceLines`, konstruktory bezargumentowe, pakiet `register`
**Test:** `scripts/warsztat.sh test m1/s03` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

- **Metafora Cunninghama (1992).** Pierwsza wersja kodu to zaciągnięty dług. Przyspiesza pracę, o ile zostanie szybko spłacony przebudową. Chodziło o rozbieżność między kodem a aktualnym rozumieniem dziedziny, a nie o usprawiedliwienie niestaranności.
- **Kapitał i odsetki.**
  - Kapitał (principal) to koszt usunięcia problemu razem z testami i wdrożeniem.
  - Odsetki (interest) to dodatkowy koszt każdej zmiany, która na problem natrafia.

  Odsetki narastają tylko tam, gdzie kod się zmienia. Kapitał rośnie z czasem, bo na wadliwym rozwiązaniu powstaje kolejny kod.
- **Kwadrant Fowlera:** świadomy albo nieświadomy × rozważny albo lekkomyślny. Dług świadomy i rozważny trzeba zapisać: co pominięto, kto spłaca, kiedy przegląd.
- **Co nie jest długiem:** brakująca funkcja, defekt, stara, ale wspierana biblioteka, upodobania recenzenta. Kryterium jest ekonomiczne: dług istnieje, gdy da się wskazać pracę, która z jego powodu trwa dłużej albo częściej kończy się błędem.
- **Rejestr długu:** opis, dowód i odsetki, ekspozycja, kapitał jako przedział, decyzja, właściciel.
- **Pięć strategii:** spłata, ograniczenie, obejście, tolerowanie, obserwacja. SonarQube podaje sam kapitał, bez odsetek, więc nie wskazuje, który dług jest kosztowny.

## Sytuacja

Przykład ze slajdu: reguła „5% od 10 opłaconych zamówień” jest zapisana w trzech klasach, za każdym razem inaczej:

```java
if (paidOrders >= 10)  goods.multiply(new BigDecimal("0.05")).setScale(2, HALF_UP)       // CartSummary
if (paidOrders > 9)    goods.multiply(new BigDecimal("5")).movePointLeft(2).setScale(...)  // CheckoutService
if (!(paidOrders < 10)) percent(goods, 5)                                                 // InvoiceIssuer
```

To klony typu 3 (slajd 1.5), które narzędzia do wykrywania duplikatów rozpoznają tylko częściowo, a tak krótkich fragmentów zwykle nie zgłaszają wcale. Marketing planuje pięć zmian rabatów w kwartale, a dwie z ostatnich pięciu zmian spowodowały błędy. Każda zmiana wymaga trzech zgodnych poprawek.

## Kroki

0. **Przeczytaj `register/ShopDebtRegister.java` i `DebtItemTest`.** Pozycja rejestru dla tego kodu ma kapitał 4–7 osobodni i odsetki 0,6 dnia na zmianę przy 5 zmianach w kwartale. To daje 12 dni odsetek w roku, czyli więcej niż pesymistyczny kapitał. `decide()` zwraca `REPAY`. Decyzja o spłacie wynika z danych, a nie z niechęci do kodu.
1. **Ograniczenie (`step1`).** Test `allCopiesAgree` porównuje trzy kopie na tabeli wejść: granica 9/10, zaokrąglenie 0,615 → 0,62, grosze. W kodzie każda kopia dostaje komentarz z numerem i nazwą testu.
   **Dlaczego:** ograniczenie to strategia sama w sobie. Gdyby spłatę trzeba było odłożyć, kopie przynajmniej nie rozjadą się po cichu. Ten sam test będzie dowodem, że spłata nie zmieniła zachowania.
2. **Extract Function (`step2`).** Z `CartSummary` wyodrębnij `LoyaltyDiscount` z `qualifies`, `amount` i `ordersMissing`. Baner korzysta z nowej klasy, pozostałe kopie jeszcze nie.
   **Dlaczego:** zaczynamy od kopii, która zawiera najwięcej wiedzy (próg pojawia się w niej dwa razy, także jako `10 - paidOrders`). Po kroku działa wszystko, więc pracę można przerwać.
3. **Podmiana kopii w kasie (`step3`).** `CheckoutService` używa `LoyaltyDiscount`.
   **Dlaczego:** jedna kopia na krok i jeden przebieg testów. Jeśli test pęknie, wiadomo, która podmiana to zrobiła.
4. **Podmiana kopii na fakturze (`step4`).** `InvoiceIssuer` używa `LoyaltyDiscount`, a prywatne `percent` znika.
   **Dlaczego:** kapitał spłacony. Następna zmiana rabatu to jedna poprawka, a `Step4Test.ruleLivesInOnePlace` pilnuje, żeby tak zostało.

## Na co uważać

- **Zmiana jednej kopii bez pozostałych** (np. próg 11 tylko w kasie): pada `allCopiesAgree` w wierszu `178.98, 10`.
- **„Równoważny” zapis, który inaczej zaokrągla.** Kasa licząca `goods − goods × 0,95` zaokrąglone daje dla 0,10 zł rabat 0,00 zamiast 0,01. Łapie to wiersz `0.10, 10, 0.01`.
- **Druga postać tej samej wiedzy.** `10 - paidOrders` w banerze to też próg. Spłata, która zostawi tę liczbę, zostawia czwartą kopię. Łapie to `ruleLivesInOnePlace`, które szuka także wzorca `\d+ - paidOrders`.
- **Poprawianie „Jeszcze 3 zamówień”.** Błąd gramatyczny jest zachowaniem obserwowalnym. Poprawka to osobna zmiana, z własnym testem. Łapie ją `bannerCountsMissingOrders`.
- **Decyzja na podstawie samego kapitału.** `sameCapitalDifferentDecision`: dwie pozycje o kapitale 4–7 dni mają różne decyzje, bo różnią się ekspozycją.
- **Kapitał jako przedział.** Szacunek w nieznanym kodzie podaje się jako przedział min–max. Odwrócony przedział, np. `new DebtItem(..., 7, 4, ...)`, rzuca wyjątek (`principalMustBeRange`). Rejestr nie wymusza szerokości przedziału: pozycja 4–4 przejdzie, więc o rzetelność szacunku dba autor wpisu.

## Testy

- `LoyaltyCopiesContractTest`: tabela zgodności kopii (`@ParameterizedTest`, 6 wierszy) i 5 testów dokładnych tekstów. Przechodzi na każdym wariancie.
- `Step4Test.ruleLivesInOnePlace`: tylko w ostatnim kroku. Wcześniej kopie istnieją celowo.
- `register/DebtItemTest`: zwykła klasa testowa, bo rejestr należy do kontraktu sceny, a nie do wariantów. Sprawdza decyzje (spłata, ograniczenie, tolerowanie, obserwacja) i walidację pozycji.

## Efekt

Zmiana rabatu to jedna poprawka w `LoyaltyDiscount`. Odsetki z rejestru (0,6 dnia na zmianę) spadają prawie do zera. Pozycję rejestru można zamknąć z dowodem: test zgodności i test jednego miejsca.

## Pytanie kontrolne

Czym różnią się kapitał i odsetki długu technicznego? Dlaczego dług w nieużywanej części systemu może nic nie kosztować? (część 10, „Pytania kontrolne: części 1-3”, pytanie 2)

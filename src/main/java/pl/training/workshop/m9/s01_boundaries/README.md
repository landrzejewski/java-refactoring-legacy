# m9/s01 – Reguła punktów w module zamówień: przesunięcie granicy do właściciela danych

**Slajdy:** 9.1 (Poziomy granic odpowiedzialności · Kryteria wyznaczania granic)
**Technika:** Extract Method, Move Method (Fowler), wejście modułu zamiast dostępu do jego wnętrza; kryteria granic ze slajdu 9.1
**Kod:** `start/orders/OrderService.java` · kontrakt (nie zmieniaj): `Shop`, `OrderStatus`, bezparametrowy konstruktor `ShopApp()`
**Test:** `scripts/warsztat.sh test m9/s01` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Granice odpowiedzialności występują na kilku poziomach i na każdym odpowiadają na to samo pytanie: co zmienia się razem, a co niezależnie.

| poziom | kryterium | sygnał złej granicy |
| --- | --- | --- |
| metoda | jedno zadanie na jednym poziomie abstrakcji | komentarze dzielą metodę na sekcje |
| klasa | jeden powód zmiany, spójne dane | klasę zmieniają różne działy |
| moduł | obszar biznesu | jedna zmiana biznesowa dotyka wielu modułów |
| warstwa | kierunek zależności reguły → technika | reguła zna bazę albo HTTP |
| kontekst | znaczenie pojęć, własność danych | to samo słowo znaczy różne rzeczy |
| usługa | niezależne wdrażanie i skalowanie | usługi zawsze wdraża się razem |

Koszt błędnej granicy rośnie z poziomem: granicę metody przesuwa się w minuty, granicę usług w miesiące. Dlatego nową granicę wprowadza się najpierw tanio, jako moduł w monolicie.

Granicę sprawdzają cztery pytania:

1. Kto zgłasza zmiany?
2. Co zmienia się razem?
3. Kto jest właścicielem danych?
4. Co musi być spójne natychmiast?

## Sytuacja

```java
// orders/OrderService.java
public void markPaid(String orderId) {
    Order order = find(orderId);
    order.markPaid();
    // program lojalnościowy: 1 punkt za każde pełne 10 zł
    int points = order.total().intValue() / 10;
    ledger.add(order.customerId(), points);
}
```

Odpowiedzi na cztery pytania dla reguły punktów:

1. **Kto zgłasza zmiany?** Dział programu lojalnościowego („podwójne punkty w weekend”), nie dział sprzedaży.
2. **Co zmienia się razem?** Reguła punktów i księga punktów. Zmiana reguły dziś oznacza commit w module zamówień.
3. **Kto jest właścicielem danych?** Lojalność: `PointsLedger` leży w `loyalty`, a pisze do niej moduł zamówień.
4. **Co musi być spójne natychmiast?** Status zamówienia. Punkty mogą pojawić się chwilę później.

Wniosek ze slajdu 9.1: reguła należy do modułu lojalności, który dostaje informację „zamówienie opłacone”. Moduł zamówień nie powinien jej znać.

## Kroki

0. **Najpierw testy reguły.** `LoyaltyBoundaryContractTest` zapisuje regułę z przypadkami granicznymi: 99,99 zł → 9 punktów, 100,00 zł → 10 punktów, 9,99 zł → 0 punktów. Test architektury ma zapadkę ze stanem bazowym `orders uses loyalty.PointsLedger`.
1. **Extract Method (`step1`).** Reguła trafia do `private static int pointsFor(BigDecimal orderTotal)` w `OrderService`.
   **Dlaczego:** reguła dostaje nazwę i jedno wejście. Komentarz „program lojalnościowy” był sygnałem złej granicy metody (tabela poziomów). Przeniesienie nazwanej metody to jeden ruch w IDE.
2. **Move Method do `loyalty.PointsPolicy` (`step2`).** Reguła trafia do modułu, który jest właścicielem danych i źródłem zmian.
   **Dlaczego:** pytania 1 i 3 wskazują lojalność. Ten krok celowo **pogarsza** chwilowo test architektury: zamówienia znają teraz dwie klasy wnętrza lojalności (`PointsLedger` i `PointsPolicy`). Stan bazowy zapadki w `Step2Test` to pokazuje. Krok pośredni jest bezpieczny, bo zachowanie się nie zmienia.
3. **Wejście modułu `LoyaltyProgram.awardFor(customerId, total)` (`step3`).** Lojalność sama stosuje regułę i zapisuje punkty. Zamówienia wołają tylko `awardFor` i nie odwołują się już do `PointsLedger` ani `PointsPolicy`. Stan bazowy zapadki jest pusty.
   **Dlaczego:** zamówienia mówią, co się stało („klient zapłacił tyle”), a lojalność decyduje, co z tego wynika. Zmiana reguły punktów dotyka tylko pakietu `loyalty`.

Następny krok w tej samej sprawie to zastąpienie wywołania `awardFor` zdarzeniem `OrderPaid` (scena s08). Pytanie 4 mówi, że punkty nie muszą być spójne natychmiast, więc wywołanie synchroniczne nie jest konieczne.

## Na co uważać

- **Zaokrąglenie przy przenoszeniu reguły.** `intValue() / 10` obcina. Naiwny ruch: „poprawić” zapis na `divide(BigDecimal.TEN, 0, RoundingMode.HALF_UP)`. 99,99 zł dałoby wtedy 10 punktów. Wykrywa to test `justBelowHundredEarnsNinePoints`.
- **Granica przedziału.** 100,00 zł to dokładnie 10 punktów. Test `hundredEarnsTenPoints` łapie przesunięcie o jeden (np. `(total - 1) / 10`).
- **Kolejność: najpierw etap, potem punkty.** Jeśli przy przenoszeniu wywołanie lojalności trafi przed `order.markPaid()`, drugie opłacenie naliczy punkty, zanim zostanie odrzucone. Wykrywa to test `secondPaymentIsRejectedAndEarnsNothing`.
- **Przeniesienie reguły to nie to samo co przesunięcie granicy.** Po kroku 2 reguła jest w `loyalty`, a zamówienia nadal o niej decydują i piszą do cudzej księgi. Zapadka w teście `ordersUseOnlyLoyaltyEntryPoint` pokazuje, że naruszeń jest wtedy więcej niż na starcie.
- **Nie zaczynaj od usługi.** Kusi, żeby lojalność od razu wydzielić jako osobną usługę. Koszt złej granicy rośnie z poziomem (slajd 9.1), a granica modułu w jednym procesie kosztuje tyle, co przeniesienie klasy.

## Testy

- `LoyaltyBoundaryContractTest` (abstrakcyjny):
  - `PointsRule`: reguła z przypadkami granicznymi i saldo kilku klientów;
  - `Payment`: etap zamówienia, odrzucenie drugiego opłacenia;
  - `Boundary`: zapadka (`Ratchet`) na `typeViolations` (moduł zamówień może używać tylko `loyalty.LoyaltyProgram`) oraz brak cyklu.
- Hook `knownBoundaryViolations()` podaje stan bazowy wariantu. `start` i `step1` mają `PointsLedger`, `step2` ma `PointsLedger` i `PointsPolicy`, a `step3` nie ma żadnego naruszenia. Zachowanie jest identyczne we wszystkich wariantach.

## Efekt

Zmiana reguły punktów (np. podwójne punkty dla stałych klientów) to zmiana jednego pliku w `loyalty`. Moduł zamówień zna jedną operację lojalności, a test architektury pilnuje, żeby tak zostało.

## Pytanie kontrolne

Które z czterech pytań ze slajdu 9.1 rozstrzyga, że wywołanie `awardFor` można później zastąpić zdarzeniem, a status zamówienia trzeba zmienić w tej samej operacji co płatność?

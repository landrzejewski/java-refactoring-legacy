# m1/ex03 – Próg darmowej dostawy w dwóch miejscach: pozycja rejestru i spłata

**Do sceny:** m1/s03 · **Slajdy:** 1.3
**Technika:** rejestr długu (`DebtItem` z pakietu `m1/s03_debt_register/register`), ograniczenie testem zgodności, Extract Function
**Kod:** `start/CartBanner.java`, `start/CheckoutShipping.java`, `start/FreeShippingDebt.java` · kontrakt (nie zmieniaj): `ShippingBanner`, `ShippingCost`, konstruktory bezargumentowe
**Test:** `mvn -q test -Dtest='pl.training.exercises.m1.ex03_free_shipping_debt.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Próg darmowej dostawy (200 zł) jest zapisany w dwóch miejscach, i to różnie:

- baner w koszyku: `goods >= 200.00` → „Masz darmową dostawę!”;
- kasa: `goods < 200` → 14,99 zł.

Dane do rejestru:

- **Dowód:** zgłoszenie SHOP-377. Po zmianie progu na 250 zł tylko w kasie baner obiecywał darmową dostawę, a kasa doliczała 14,99 zł. Każda zmiana progu kosztuje około 0,5 dnia: szukanie kopii, poprawki, ręczne sprawdzenie koszyka.
- **Ekspozycja:** marketing zmienia próg w akcjach promocyjnych, średnio 3 razy w kwartale.
- **Kapitał:** 0,5–1 dnia razem z testami.
- **Właściciel:** zespół koszyka, przegląd po akcji świątecznej.

## Zadanie

1. Uzupełnij `FreeShippingDebt.item()` danymi z sekcji „Sytuacja” i sprawdź, jaką strategię zwraca `decide()`.
2. Spłać dług: wyodrębnij próg do jednej klasy i podmień obie kopie, po jednej na krok.

Nie zmieniaj tekstów komunikatów, kwot ani granicy 200,00 zł włącznie.

## Kroki

1. **Wypełnij pozycję rejestru.** Policz odsetki w roku: 0,5 × 3 × 4. Porównaj wynik z kapitałem, zanim uruchomisz test.
   **Dlaczego:** decyzja o spłacie ma wynikać z porównania odsetek z kapitałem, a nie z tego, że kod „brzydko wygląda”.
2. **Ograniczenie.** Przeczytaj test `bothCopiesAgree` i dopisz w obu klasach komentarz z nazwą testu, który pilnuje zgodności.
   **Dlaczego:** gdyby spłata musiała poczekać, test zgodności sam w sobie zmniejsza ryzyko.
3. **Extract Function z banera:** utwórz `FreeShippingThreshold` z `qualifies(goods)` i `missing(goods)`. Baner korzysta z nowej klasy.
   **Dlaczego:** baner zawiera więcej wiedzy (próg i brakująca kwota), więc to dobre źródło wyodrębnienia.
4. **Podmień kopię w kasie.**
   **Dlaczego:** jedna kopia, jeden przebieg testów.

## Na co uważać

- **Granica 200,00 zł.** Darmowa dostawa obejmuje próg włącznie. Wyodrębnienie z `goods > THRESHOLD` (zamiast `>=`) łapie wiersz `200.00, true` w `bothCopiesAgree`.
- **Dwa zapisy progu: `"200"` i `"200.00"`.** Dla `compareTo` są równe, ale wynik `subtract` ma większą ze skal obu liczb. Dla towarów za 178,98 obie wersje dają `21.02`, ale dla 178,9 próg `200` da w banerze `21.1` zamiast `21.10`. Wyodrębnij próg z banera (`200.00`). Pomyłkę łapie drugi przypadek w `bannerShowsMissingAmount`.
- **Ekspozycja to nie to samo co liczba miejsc.** Dwie kopie bez planowanych zmian dałyby `TOLERATE`. O spłacie decyduje 3 × w kwartale.

## Gotowe, gdy

- `StartTest`: zero testów pominiętych i czerwonych, a `decisionIsRepay` przechodzi.
- Liczba 200 występuje tylko w jednej klasie. W rozwiązaniu sprawdza to `SolutionTest.thresholdLivesInOnePlace`, a Ty możesz go skopiować do `StartTest`.

## Rozwiązanie

Rozwiązanie jest w `solution/`. W `FreeShippingDebt` są odsetki 6 dni w roku wobec kapitału 0,5–1 dnia. To przypadek „częste zmiany, wysokie odsetki”, więc spłata jest oczywista i tania. `FreeShippingThreshold` ma próg ze skalą 2, tak jak baner.

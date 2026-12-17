# Moduł 4, ćwiczenie 1. Faktura, której nikt nie chce czytać

**Techniki:** Rename, Extract Constant / nazwane stałe, Extract Variable, Extract Method · **Slajdy:** 4.1, 4.2, 4.4, 4.10
**Kod:** `start/InvoicePrinter.java` · **Test:** `mvn test -Dtest=InvoiceTest` (albo ⌃R w IntelliJ na klasie `InvoiceTest`)

## Sytuacja

`InvoicePrinter.format` drukuje fakturę: nagłówek, termin płatności, pozycje z VAT, sumy i rabat. Działa poprawnie, ale cała wiedza o fakturze siedzi w jednej metodzie o długości ekranu:

- zmienne nazywają się `a`, `b`, `g`, `t`, `x`, `tmp`; żeby wiedzieć, że `a` to suma netto, a `g` suma brutto, trzeba przeczytać całą pętlę;
- reguły biznesowe są ukryte w liczbach: `0.08`, `0.05`, `0.23`, `"1000"`, `"0.03"`, `"5000"`, `14`, `30`;
- jedna pętla robi trzy rzeczy naraz: liczy kwoty pozycji, buduje tekst pozycji i sumuje;
- linia `Do zaplaty` jest zbudowana w dwóch miejscach.

```java
BigDecimal g = a.add(b).setScale(2, RoundingMode.HALF_UP);
int t = 14;
if (g.compareTo(new BigDecimal("5000")) > 0) {
    t = 30;
}
```

Księgowość zapowiada zmianę stawki dla książek i progu rabatu. Dziś nikt nie jest pewien, które liczby trzeba zmienić.

## Zadanie

Doprowadź `start/InvoicePrinter` do postaci, w której każdą regułę (stawka VAT, próg rabatu, termin płatności) widać po nazwie i można ją zmienić w jednym miejscu. Wynik `format` ma pozostać identyczny co do znaku. Nie zmieniaj `InvoiceData` ani `InvoiceFormatter`: to kontrakt, z którego korzystają testy.

## Kroki

Po każdym kroku uruchom `InvoiceTest`. Grupa `Start` ma być zielona.

1. **Rename (⇧F6) zmiennych lokalnych:** `d` → `invoice`, `a` → `totalNet`, `b` → `totalVat`, `g` → `totalGross`, `t` → `paymentDays`, `x` → `discount`, `n` → `net`, `r` → `vatRate`, `v` → `vat`, `i` → `position`, `it` → `item`, `tmp` → `itemLines`, `s` → `text`.
   **Dlaczego:** to najtańszy i najbezpieczniejszy ruch, a dalsze kroki wymagają rozumienia, co jest czym. Po zmianie nazw widać, że pętla liczy dwie sumy (`totalNet`, `totalVat`), a `totalGross` powstaje dopiero po niej.

2. **Extract Constant (⌥⌘C) dla każdej liczby z regułą biznesową:** `FOOD_VAT_RATE`, `BOOK_VAT_RATE`, `STANDARD_VAT_RATE`, `DISCOUNT_MIN_NET`, `DISCOUNT_RATE`, `LONG_PAYMENT_MIN_GROSS`, `STANDARD_PAYMENT_DAYS`, `LONG_PAYMENT_DAYS`.
   **Dlaczego:** `0.03` i `"1000"` nic nie mówią, a `DISCOUNT_RATE` i `DISCOUNT_MIN_NET` mówią, czego dotyczą. Nazwa rozdziela też dwie różne wiedze, które przypadkiem mają podobną wartość. Nie zamieniaj na stałe `2` w `setScale(2, ...)`: to nie reguła biznesowa, tylko dokładność pieniędzy (zajmie się nią krok 4).

3. **Extract Variable (⌥⌘V) dla warunków:** `boolean largeInvoice = totalGross.compareTo(LONG_PAYMENT_MIN_GROSS) > 0` i `boolean discountGranted = totalNet.compareTo(DISCOUNT_MIN_NET) >= 0`.
   **Dlaczego:** `compareTo(...) > 0` trzeba przetłumaczyć w głowie. Zmienna z nazwą mówi, co warunek znaczy w biznesie, i ułatwia następny krok. Zwróć uwagę na `>` przy terminie i `>=` przy rabacie: test `discountFromThousandNetInclusive` pilnuje tej różnicy.

4. **Extract Method (⌥⌘M), od najmniejszych kawałków:**
   - `money(BigDecimal)` dla powtarzanego `setScale(2, RoundingMode.HALF_UP)`;
   - `vatRateFor(String category)` z łańcucha `if` (możesz go zamienić na `switch`);
   - `netOf(Item)`, `itemLine(...)`, `paymentDeadline(LocalDate, BigDecimal)`, `header(...)`, `payment(totalNet, totalGross)`.

   **Dlaczego:** zacznij od kawałków, które mają jedno wejście i jedno wyjście. IntelliJ odmówi wyodrębnienia fragmentu pętli, który zmienia dwie sumy naraz, bo metoda w Javie zwraca jedną wartość (slajd 4.1: najpierw przepływ danych). Dlatego sumowanie zostaje w `format`, a do metod idą obliczenia jednej pozycji i budowanie tekstu. `payment` usuwa przy okazji powtórzoną linię `Do zaplaty`.

5. **Porządki:**
   - przenieś budowanie nagłówka przed pętlę albo złóż wynik z części (`header + itemLines + sumy + payment`);
   - usuń nieużywane zmienne, a metody pomocnicze oznacz jako `private static`.

   **Dlaczego:** `format` ma się czytać jak spis treści faktury. Szczegóły są jeden poziom niżej, w metodach o mówiących nazwach.

## Gotowe, gdy

- `InvoiceTest` jest zielony (grupy `Start` i `Solution`).
- W `start/InvoicePrinter` nie ma liczb z regułami biznesowymi poza deklaracjami stałych.
- Żadna zmienna ani parametr nie ma nazwy jednoliterowej.
- `format` mieści się na jednym ekranie i nie ma w nim powtórzonej linii `Do zaplaty`.

## Rozwiązanie

`solution/InvoicePrinter.java`. Zwróć uwagę, że `format` wciąż sumuje w pętli. Wyodrębnione zostały tylko te kawałki, które mają jedno wyjście.

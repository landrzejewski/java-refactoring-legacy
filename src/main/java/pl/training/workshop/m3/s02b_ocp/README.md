# m3/s02b – Metody płatności w trzech instrukcjach switch: otwarcie na nowe warianty

**Slajdy:** 3.2 (Zasada otwarte-zamknięte · OCP: wybór osi zmian)
**Technika:** Replace Conditional with Polymorphism (Fowler), po jednej operacji; potem nowa funkcja jako nowa klasa
**Kod:** `start/PaymentDesk.java` · kontrakt (nie zmieniaj): `Checkout`, `Receipt`, konstruktor `PaymentDesk()`
**Test:** `scripts/warsztat.sh test m3/s02b` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Meyer (1988): moduł ma być **otwarty**, bo jego zachowanie da się rozszerzać, i **zamknięty**, bo inni już z niego korzystają, więc jego kod i interfejs mają być stabilne. Meyer osiągał to dziedziczeniem. Martin przeformułował zasadę: klienci zależą od abstrakcji, a każdy wariant to osobna implementacja. Nowy wariant to nowa klasa. Działający i przetestowany kod nie wymaga wtedy zmian.

OCP dotyczy **kosztu dodawania wariantów**. Gdy wiedza o wariantach jest rozproszona w wielu `switch`/`if`, nowy wariant wymaga znalezienia i zmiany każdego z nich. Pominięcie jednego ujawnia się dopiero w czasie działania.

Kodu nie da się zamknąć na wszystkie rodzaje zmian. `PaymentMethod` ułatwia dodawanie metod płatności, ale nowa **operacja**, np. zwrot środków, zmienia interfejs i wszystkie implementacje. Martin nazywa świadomy wybór osi **domknięciem strategicznym** (strategic closure). Oś wybiera się na podstawie historii zmian. Gdy zbiór wariantów jest stały, a przybywa operacji, lepszy jest **enum i wyrażenie `switch` bez `default`**. Po dodaniu wariantu kompilator wskaże każde miejsce, które go nie obsługuje.

## Sytuacja

`PaymentDesk` ma trzy instrukcje `switch (method)`: opłata, obsługiwane waluty i płatność. Każda ma gałęzie `"card"`, `"transfer"` i `default` z wyjątkiem.

```java
switch (method) {
    case "card":     return amount.multiply(new BigDecimal("0.015"))...;
    case "transfer": return new BigDecimal("1.00");
    default:         throw new IllegalArgumentException("unknown payment method: " + method);
}
```

Biznes chce płatności mobilnej. To trzy zmiany w trzech metodach. Kompilator nie powie, że jedna z nich została pominięta, bo `default` przyjmie każdy napis.

## Kroki

Różnice między krokami: `scripts/warsztat.sh diff m3/s02b 0 1` (0 = start).

0. **Przeczytaj `everyMethodSupportsEveryOperation`.** Test przechodzi przez wszystkie operacje dla każdej metody z hooka `methods()`. To on wykrywa pominięty `switch`.
1. **Polimorfizm dla `fee` (`step1`).** Powstają interfejs `PaymentMethod` z jedną metodą oraz klasy `CardPayment` i `BankTransfer`. Kasa zamienia nazwę na obiekt w jednym miejscu (`method(name)`, mapa) z tym samym komunikatem błędu. Dwa `switch` jeszcze zostają.
   **Dlaczego:** najwęższy interfejs i jedna operacja na krok. Po każdym kroku testy są zielone.
2. **Polimorfizm dla `supports` (`step2`).** Waluty karty to `Set.of("PLN", "EUR", "USD")` w `CardPayment`.
   **Dlaczego:** wiedza o karcie przenosi się do klasy karty. Druga instrukcja `switch` znika.
3. **Polimorfizm dla `pay` (`step3`).** Każda metoda tworzy własną referencję. Sprawdzenie waluty przed płatnością jest wspólne dla wszystkich metod, więc zostaje w kasie. Nie ma już żadnego `switch`.
   **Dlaczego:** wiedza o każdym wariancie mieści się w jednej klasie (slajd OCP).
4. **Nowa metoda `mobile` (`step4`) – to już nie refaktoryzacja.** Jedna nowa klasa `MobilePayment` i jedna linia rejestracji w mapie. Istniejące klasy się nie zmieniają. `Step4Test` nadpisuje hook `methods()` i ma własny test `mobile`. To osobny commit i osobny test.
   **Dlaczego:** tak wygląda „otwarte na rozszerzenie”. Rejestracja w jednym miejscu jest uczciwym kosztem: ktoś musi wiedzieć, jakie metody istnieją.

## Na co uważać

- **Pominięty `switch`.** Na sali dopisz w `start` gałąź `"mobile"` tylko w `fee` i `supports`, a w `StartTest` nadpisz `methods()` z `mobile`. Kod się skompiluje, a `everyMethodSupportsEveryOperation` padnie z `unknown payment method: mobile` w `pay`. To dokładnie ten błąd czasu działania, o którym mówi slajd.
- **Komunikat nieznanej metody.** Po krokach 1–3 komunikat powstaje w jednym miejscu (`method(name)`), a nie w trzech `default`. Musi być identyczny (test `unknownMethodInEveryOperation`).
- **Kolejność sprawdzeń w `pay`.** Najpierw nieznana metoda, potem waluta (test `unsupportedCurrency` i tabela nieznanych metod).
- **Oś operacji.** Jeśli w historii zmian częściej przybywa operacji (zwrot, raport, limit) niż metod płatności, polimorfizm jest złą osią. Wtedy lepszy jest `enum PaymentType` i `switch` bez `default` w każdej operacji: nowa operacja to jedna metoda, a nowy wariant wskaże kompilator.

## Testy

- `CheckoutContractTest`:
  - karta i przelew (opłata, waluty, potwierdzenie);
  - nieobsługiwana waluta;
  - nieznana metoda w każdej operacji;
  - przejście przez wszystkie operacje dla każdej metody z hooka.
- `Step4Test` nadpisuje `methods()` o `mobile` i dodaje test `mobile`, bo krok 4 to nowa funkcja.

## Efekt

Nowa metoda płatności to jedna klasa i jedna linia rejestracji. Pominięcia nie ma już gdzie zrobić. Cena jest jawna: nowa operacja dotknie interfejsu i wszystkich klas.

## Pytanie kontrolne

Kiedy dla zbioru wariantów lepszy jest polimorfizm, a kiedy `enum` z wyczerpującym `switch` bez `default`? Skąd wziąć dane do tej decyzji?

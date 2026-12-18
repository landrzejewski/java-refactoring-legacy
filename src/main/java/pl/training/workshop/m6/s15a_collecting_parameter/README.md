# m6/s15a – Walidacja zamówienia sklejana z fragmentów: przeniesienie gromadzenia do parametru zbierającego

**Slajdy:** 6.15 (Gromadzenie wyniku w wielu metodach · Przeniesienie gromadzenia do parametru zbierającego (Move Accumulation to Collecting Parameter)) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Move Accumulation to Collecting Parameter (Kerievsky), Collecting Parameter (Beck, „Smalltalk Best Practice Patterns”)
**Kod:** `start/OrderValidator.java` · kontrakt (nie zmieniaj): `OrderValidation`, `Order`, `Customer`, `OrderLine`, `Address`, konstruktor `OrderValidator()`
**Test:** `scripts/warsztat.sh test m6/s15a` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Parametr zbierający (Collecting Parameter, Kent Beck) to obiekt przekazywany do kolejnych metod. Każda metoda dopisuje do niego swoją część wyniku, zamiast ją zwracać. Format wyniku, czyli separator i tekst dla braku błędów, mieszka wtedy w jednym miejscu: w klasie parametru.

Refaktoryzacja ma trzy ruchy:

1. utworzenie klasy wyniku;
2. przekazanie jej obiektu kolejnym metodom pomocniczym, które dopisują fragmenty zamiast je zwracać;
3. przeniesienie składania tekstu końcowego do klasy wyniku.

Slajd zostawia dwa pytania projektowe. **Kto jest właścicielem obiektu?** Ten, kto go tworzy – tu `validate`, osobno dla każdego wywołania. **Co obiekt zawiera, gdy metoda w połowie zgłosi wyjątek?** Trzeba to ustalić, a nie odkryć przypadkiem.

## Sytuacja

```java
public String validate(Order order) {
    String errors = "";
    errors += checkCustomer(order.customer());
    errors += checkLines(order.lines());
    errors += checkAddress(order.shippingAddress());
    return errors.isEmpty() ? "OK" : errors.substring(0, errors.length() - 2);
}
```

Każda metoda pomocnicza zwraca fragment zakończony `", "`, a `validate` obcina dokładnie dwa znaki. Format jest rozproszony po czterech metodach. `checkLines` znajduje kilka błędów, więc sama skleja je w jeden fragment. Zmiana separatora na `"; "` albo wynik w postaci listy wymaga zmiany wszystkich metod naraz.

`checkAddress` rzuca `IllegalArgumentException` dla kodu pocztowego w złym formacie. Wtedy `validate` nie zwraca żadnego wyniku, nawet jeśli wcześniejsze metody znalazły błędy.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s15a 0 1` (0 = start).

0. **Najpierw testy.** `OrderValidationContractTest` zapisuje dokładny tekst, kolejność, brak końcowego separatora i wyjątek z `checkAddress`. Grupa `Ownership` sprawdza, że walidator użyty drugi raz zaczyna od zera.
1. **Klasa `ValidationErrors` z `summary()` (`step1`).** `validate` tworzy obiekt i oddaje mu fragmenty przez tymczasowy most `addFragment`, który obcina separator tak jak dawny `substring`. Tekst końcowy składa `summary()`.
   **Dlaczego:** najmniejszy element wzorca, który od razu przejmuje format wyniku. Metody pomocnicze jeszcze się nie zmieniają, więc ryzyko jest minimalne.
2. **`checkCustomer(customer, errors)` (`step2`).** Metoda dopisuje `"no customer"` albo `"invalid email …"` i nie zna już separatora.
   **Dlaczego:** przenosimy metody po jednej. Most pozwala, żeby pozostałe zostały na razie w starym formacie.
3. **`checkLines(lines, errors)` (`step3`).** Każda zła pozycja to osobne `errors.add(...)`, sklejanie wewnątrz metody znika.
   **Dlaczego:** tu parametr zbierający daje najwięcej – metoda, która znajduje kilka problemów, nie musi już sama budować napisu.
4. **`checkAddress(address, errors)` i usunięcie obcinania (`step4`).** Ostatnia metoda przechodzi na parametr, most `addFragment` znika.
   **Dlaczego:** nikt już nie zwraca fragmentów, więc obcinanie separatora nie ma czego obcinać. Format jest tylko w `ValidationErrors.summary()`.

## Na co uważać

- **Właściciel parametru.** Naiwny ruch: `ValidationErrors` jako pole walidatora („żeby nie przekazywać parametru”). Drugie zamówienie dostaje błędy pierwszego. Łapią to `validatorCanBeReused` i `nothingLeaksAfterException` (próba pułapki w step4: oba czerwone).
- **Wyjątek w połowie.** Kuszące „ulepszenie” to złapanie wyjątku z `checkAddress` i dopisanie go do błędów. To zmiana zachowania: start rzuca, a nie zwraca tekstu. Łapie to `malformedPostalCodePropagates`. Jeśli biznes tego chce – osobny commit i osobny test.
- **Separator i obcinanie.** Zostawienie `substring` w `validate` po przejściu na listę ucina dwa ostatnie znaki komunikatu (`"no lin"`). Łapie to `singleErrorWithoutTrailingSeparator`.
- **Kolejność.** Kolejność błędów wynika z kolejności wywołań w `validate` i jest częścią wyniku (`severalErrorsInFixedOrder`, `everyBadLineIsReported`).

## Testy

- `OrderValidationContractTest` (abstrakcyjny) ma dwie grupy `@Nested`: wynik tekstowy oraz wyjątek i właściciel parametru.
- `StartTest` … `Step4Test` podają tylko konstruktor walidatora danego kroku. Wszystkie testy przechodzą dla każdego wariantu, także testy właściciela: w start „parametr” to zmienna lokalna `errors`.

## Efekt

Zmiana formatu (separator `"; "`, wynik jako lista dla API, kody błędów zamiast tekstów) to zmiana jednej klasy, `ValidationErrors`. Nowa reguła walidacji to metoda, która dopisuje komunikat do parametru i nie zna formatu.

## Pytanie kontrolne

Kto jest właścicielem obiektu `ValidationErrors` i co się z nim dzieje, gdy `checkAddress` rzuci wyjątek? Co by się zmieniło, gdyby walidator trzymał go w polu?

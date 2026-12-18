# m3/ex01b – Jedna walidacja adresu z trzema flagami

**Do sceny:** m3/s01b · **Slajdy:** 3.1 (Podobieństwo kodu a powtórzenie wiedzy · Zasada KISS · Prostota a zwięzłość kodu)
**Technika:** Remove Flag Argument (Fowler), Inline – „inline the wrong abstraction” (Metz), Extract Class
**Kod:** `start/AddressValidator.java` · kontrakt (nie zmieniaj): `AddressChecks`, `Address`, konstruktor `Addresses()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m3.ex01b_address_validation.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Kiedyś sklep sprawdzał adres w jednym miejscu. Dziś robią to trzy miejsca, a każde według innych przepisów:

- **wysyłka**: wymagania kuriera, czyli numer domu i kod pocztowy (za granicą dowolny niepusty);
- **faktura konsumencka**: przepisy o fakturach, czyli ulica, miasto i polski kod;
- **faktura firmowa**: to samo co konsumencka oraz NIP albo numer VAT UE.

Wszystkie trzy wołają `AddressValidator.validate(address, foreign, company, forShipping)`. Każda nowa różnica dokładała flagę i kolejne `if`.

Kurier od przyszłego miesiąca zmienia format numeru lokalu (dziś `12/3`). Księgowość w tym samym czasie chce sprawdzać sumę kontrolną NIP. Obie zmiany trafiają do tej samej metody, gdzie każdy warunek zależy od kombinacji trzech flag.

## Zadanie

Rozdziel walidację według właścicieli przepisów: kurier i faktury. Nie zmieniaj komunikatów, kolejności błędów ani kontraktu.

## Kroki

1. **Remove Flag Argument.** Zamiast jednego `validate(..., flagi)` utwórz trzy jawne metody: `shipping(address)`, `consumerInvoice(address)` i `companyInvoice(address)`. Na razie niech wołają starą metodę z odpowiednimi flagami.
   **Dlaczego:** wywołanie `validate(a, x, false, true)` nic nie mówi czytelnikowi. Nazwy metod pokazują, że to trzy różne przypadki.
2. **Wklej złą abstrakcję z powrotem.** Każda z trzech metod dostaje kopię kodu `validate`, w której podstawiasz stałe wartości flag i usuwasz martwe gałęzie. Stara metoda znika.
   **Dlaczego:** Metz radzi: przy złej abstrakcji najpierw powielić kod, potem szukać właściwego podziału. Po podstawieniu flag widać, które warunki naprawdę należą do którego przypadku.
3. **Extract Class według właściciela przepisów.** `ShippingAddressRules` (kurier) i `InvoiceAddressRules` (faktury). Faktura firmowa korzysta z konsumenckiej i dokłada numer podatkowy.
   **Dlaczego:** łączysz tylko to, co zmienia się z tego samego powodu. Obie faktury podlegają tym samym przepisom. Kurier ma osobną umowę.
4. **Nazwij sprytne wyrażenia.** Wyrażenie regularne numeru domu dostaje nazwę i opis.
   **Dlaczego:** KISS nie zakazuje regexów. Chodzi o to, żeby czytelnik nie musiał rozwiązywać zagadki.

## Na co uważać

- **Podobny kod to nie ta sama wiedza.** Sprawdzenie polskiego kodu pocztowego występuje u kuriera i na fakturze. Nie łącz ich we wspólną metodę „bo DRY”, bo zmienią się z różnych powodów. Test `invoiceNeedsCityNotHouseNumber` wykryje wspólną metodę, która „uprości” warunki.
- **Martwe gałęzie po podstawieniu flag.** Kombinacja `forShipping && company` nigdy nie występuje. Nie przenoś jej do żadnej klasy.
- **Kolejność błędów** to zachowanie obserwowalne, bo panel pokazuje pierwszy błąd. Pilnuje jej test `errorOrder`.
- **Za granicą** faktura nie sprawdza kodu, a kurier wymaga niepustego kodu (testy `foreignInvoiceSkipsPostalCode` i `foreignPostalCode`).

## Gotowe, gdy

- Testy zachowania w `StartTest` są zielone.
- Po zmianie hooka `hasFlagParameters()` w `StartTest` na `false` miara `flagParameters` też jest zielona.
- Zmiana wymagań kuriera dotyka tylko `ShippingAddressRules`, a zmiana dotycząca NIP tylko `InvoiceAddressRules`.

## Rozwiązanie

`solution/ShippingAddressRules.java` i `solution/InvoiceAddressRules.java`. Zwróć uwagę, że oba pliki mają własne `isPolishPostalCode` i `isBlank`. To świadoma decyzja, a nie przeoczenie: przy pierwszej różnicy, np. kod pocztowy kuriera z myślnikiem lub bez, wspólna metoda dostałaby kolejną flagę.

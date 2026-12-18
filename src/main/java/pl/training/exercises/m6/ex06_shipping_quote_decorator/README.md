# m6/ex06 – Wycena przesyłki z usługami dodatkowymi zapisanymi flagami

**Do sceny:** m6/s06 · **Slajdy:** 6.6 i 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Move Embellishment to Decorator (Kerievsky), Extract Interface
**Kod:** `start/ShippingQuote.java`, `start/LabelPrinter.java` · kontrakt (nie zmieniaj): `Quotes`, `QuoteRequest`, konstruktor `QuoteService()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex06_shipping_quote_decorator.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Wycena przesyłki kurierskiej ma trzy usługi dodatkowe: ubezpieczenie (1% wartości paczki), pobranie (2% sumy naliczonej do tej chwili) i dostawę w sobotę (+12 zł). Wszystkie są flagami w `ShippingQuote`, a warunki powtarzają się w `price()` i `summary()`. Drukarka etykiet pyta `isCashOnDelivery()`.

Kurier wprowadza nowe usługi: „doręczenie do rąk własnych” i „zwrot dokumentów”. Każda z nich to kolejna flaga, kolejne warunki w dwóch metodach i podwojenie liczby kombinacji.

## Zadanie

Przenieś usługi dodatkowe do dekoratorów wspólnego interfejsu wyceny. Składanie dekoratorów ma być w jednym miejscu, a drukarka etykiet nie może sprawdzać klasy obiektu.

Nie zmieniaj cen (także zaokrągleń), opisów, etykiet ani konstruktora `QuoteService()`.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Wyodrębnij interfejs `Quote`** z `price()` i `summary()`. Gdy drukarka etykiet zacznie pracować na `Quote`, dodaj metodę `collectsPayment()`.
   **Dlaczego:** dekorator musi mieć ten sam interfejs co komponent. Pytanie o flagę staje się metodą interfejsu, bo po opakowaniu nie da się już pytać o klasę.
2. **Ustal kolejność warstw z kodu start:** kurier, ubezpieczenie, pobranie, sobota. Przenoś usługi **od zewnętrznej**: najpierw `SaturdayDelivery`, potem `CashOnDelivery`, na końcu ubezpieczenie.
   **Dlaczego:** dekorator otacza wszystko, co jeszcze jest flagą wewnątrz. Gdybyś zaczął od ubezpieczenia, a pobranie zostało flagą w środku, pobranie liczyłoby 2% bez ubezpieczenia.
3. **Po każdym dekoratorze usuń flagę i jej warunki** z klasy podstawowej i opakuj obiekt w miejscu, w którym ustawiano flagę.
4. **Złóż dekoratory w jednym miejscu,** np. w `QuoteAssembler`, w kolejności ze start.

## Na co uważać

- **Kolejność warstw.** Pobranie liczy 2% od ceny **bez** soboty. Pobranie opakowane na zewnątrz soboty da 27.53 zamiast 27.29. Łapią to `cashOnDeliveryExcludesSaturdayFee` oraz kombinacje 7 i 8 w `allCombinations`.
- **`instanceof` w drukarce.** `quote instanceof CashOnDelivery` przestaje działać, gdy pobranie jest pod dostawą w sobotę. Łapie to `labelShowsCashOnDeliveryUnderSaturday`.
- **Zaokrąglenia.** Każdy dodatek procentowy zaokrągla swoją część do grosza w chwili naliczenia, tak jak w start. Zaokrąglanie dopiero na końcu może zmienić wynik (testy na paczce za 500.00 tego nie wykryją, bo ubezpieczenie wychodzi tam w pełnych groszach).
- **Dane dekoratora.** Ubezpieczenie potrzebuje wartości paczki, której nie zna żadna inna warstwa. To pole dekoratora `Insured`, a nie metoda interfejsu.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- Klasa podstawowa nie ma żadnej flagi usługi dodatkowej.
- Kolejność dekoratorów jest zapisana w jednym miejscu, a drukarka etykiet nie używa `instanceof`.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`. Zwróć uwagę na dwie rzeczy:

- `CashOnDelivery.collectsPayment()` zwraca `true`, a pozostałe dekoratory pytają warstwę wewnętrzną. Drukarka nie wie, ile warstw jest nad pobraniem.
- `QuoteAssembler` jest jedynym miejscem, które zna kolejność. „Doręczenie do rąk własnych” to nowy rekord i jedna linia w tym miejscu.

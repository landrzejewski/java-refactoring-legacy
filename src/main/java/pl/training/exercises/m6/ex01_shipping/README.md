# Moduł 6, ćwiczenie 1. Czterech przewoźników w czterech instrukcjach switch

**Techniki:** Replace Type Code with Class, Replace Conditional with Polymorphism, Replace Conditional Logic with Strategy · **Slajdy:** 6.1, 6.2, 6.3
**Kod:** `start/ShippingService.java` · **Test:** `mvn test -Dtest=ShippingTest` (albo ⌃R w IntelliJ na klasie `ShippingTest`)

## Sytuacja

`ShippingService` wycenia wysyłkę paczki u czterech przewoźników: `AUTOMAT` (automat paczkowy), `KURIER`, `EKSPRES` i `POCZTA`. Robi trzy rzeczy: wycenę u jednego przewoźnika (`quote`), listę ofert od najtańszej (`offers`) i tekst etykiety (`label`). Przewoźnik to zwykły `String`, a wiedza o nim jest rozrzucona po całej klasie:

- `price` to `switch` po kodzie, w którym każda gałąź liczy cenę po swojemu i dolicza swoją opłatę za pobranie;
- `deliveryDays` to drugi `switch`, `maxWeight` to łańcuch `if`, a `label` ma trzeci łańcuch `if` z nazwą i prefiksem numeru przesyłki;
- tablica `CARRIERS` to piąte miejsce, w którym trzeba dopisać nowego przewoźnika;
- każde z tych miejsc ma własne `throw new IllegalArgumentException("Nieznany przewoznik: ...")`;
- gałęzie `KURIER` i `EKSPRES` liczą cenę tym samym wzorem, tylko z innymi liczbami, a wzór jest skopiowany.

```java
case "KURIER":
    int extraKg = grams <= 1000 ? 0 : (grams - 1000 + 999) / 1000;
    p = new BigDecimal("14.00").add(new BigDecimal("1.20").multiply(BigDecimal.valueOf(extraKg)));
    if (cod) {
        p = p.add(new BigDecimal("5.00"));
    }
    break;
case "EKSPRES":
    int extra = grams <= 1000 ? 0 : (grams - 1000 + 999) / 1000;
    p = new BigDecimal("24.00").add(new BigDecimal("0.90").multiply(BigDecimal.valueOf(extra)));
```

Sklep chce dodać piątego przewoźnika. Dziś trzeba zmienić pięć miejsc w jednej klasie, a pominięcie jednego wyjdzie dopiero w działaniu, bo kompilator nie wie, że `"KURIER"` to coś więcej niż napis.

## Zadanie

Zastąp kod przewoźnika typem, który zna wszystkie dane przewoźnika, a sposób liczenia ceny wydziel do wymiennych cenników (Strategia). Po zmianie dodanie przewoźnika to jedna nowa stała w jednym typie. Nie zmieniaj `Parcel`, `Quote` ani `ShippingDesk`: to kontrakt, z którego korzystają testy. Komunikaty wyjątków też należą do zachowania.

## Kroki

Po każdym kroku uruchom `ShippingTest`. Grupa `Start` ma być zielona.

1. **Replace Type Code with Class: typ wyliczeniowy `Carrier`.** Utwórz `enum Carrier { AUTOMAT, KURIER, EKSPRES, POCZTA }` w kolejności z tablicy `CARRIERS`, z polem `code` i metodą `static Carrier fromCode(String code)`, która rzuca `IllegalArgumentException("Nieznany przewoznik: " + code)`. Wywołaj ją jako pierwszą linię `quote` i `label`. Potem zmień typ parametru `price`, `deliveryDays` i `maxWeight` ze `String` na `Carrier` (⌘F6 Change Signature) i przełącz `switch` na stałe typu (najlepiej jako wyrażenie: `return switch (carrier) { case KURIER -> ... };`). W `offers` pętla idzie po `Carrier.values()`, a tablica `CARRIERS` znika (⌘⌦ Safe Delete).
   **Dlaczego:** kod z zewnątrz zamieniamy na typ raz, tuż po wejściu (slajd 6.3). Dzięki temu znikają cztery gałęzie `default` z wyjątkiem, a kompletność wyrażenia `switch` po typie wyliczeniowym sprawdzi kompilator. Nie używaj `Carrier.valueOf`: rzuca wyjątek z innym komunikatem. Kolejność sprawdzeń zostaje bez zmian: najpierw przewoźnik, potem waga. Pilnuje tego test `unknownCarrierIsReportedBeforeInvalidWeight`, a test `unknownCarrierIsRejected` pilnuje wielkości liter (`"kurier"` to nieznany kod).

2. **Dane przewoźnika do typu, metody zamiast `switch`.** Dodaj do `Carrier` pola z konstruktora: `displayName`, `trackingPrefix`, `maxWeightGrams`, `deliveryDays`, `cashOnDeliveryFee`. Zamień ciało `maxWeight(carrier)` i `deliveryDays(carrier)` na odczyt pola, a potem usuń te metody (⌥⌘N Inline). W `label` zastąp łańcuch `if` wywołaniami `carrier.displayName()` i `carrier.trackingPrefix()`. Dodaj `carrier.accepts(grams)` dla warunku wagi z `quote` i `offers`.
   **Dlaczego:** klient pyta obiekt, zamiast sprawdzać, czym on jest (Replace Conditional with Polymorphism, slajd 6.2). Przewoźnik to trwały rodzaj, więc jego stałe dane należą do niego. `ShippingService` nie musi już znać żadnych liczb ani nazw przewoźników.

3. **Replace Conditional Logic with Strategy: cennik.** Utwórz interfejs `Tariff { BigDecimal priceFor(int grams); }` i dwie implementacje z parametrami: `PerStartedKilogram(firstKilogram, nextKilogram)` dla `KURIER` i `EKSPRES` oraz `WeightBrackets` (próg wagi włącznie → cena, a powyżej ostatniego progu cena dla cięższych) dla `AUTOMAT` i `POCZTA`. Każda stała `Carrier` dostaje swój cennik w konstruktorze. Dodaj `Carrier.price(grams, cashOnDelivery)` = cena z cennika + opłata za pobranie i przenoś do niej przewoźników po jednym, za każdym razem uruchamiając test. Na końcu usuń `price` ze `switch`.
   **Dlaczego:** można by dać każdej stałej własną metodę `price` (polimorfizm, slajd 6.2), ale wtedy wzór „pierwszy kilogram + rozpoczęte kolejne” byłby wciąż skopiowany w `KURIER` i `EKSPRES`, a tabela progów w `AUTOMAT` i `POCZTA`. Strategia z parametrami (slajd 6.1) ma każdy algorytm raz, a przewoźnik tylko wybiera cennik i podaje liczby. Uważaj na granice: 1000 g to jeszcze pierwszy kilogram, 1001 g to już jeden rozpoczęty kolejny, a 8000 g w automacie to jeszcze niższy próg. Pilnują tego przypadki w `priceDependsOnCarrierAndWeight`.

4. **Porządki.** `offers` złóż ze strumienia: `Carrier.values()` → `filter(accepts)` → `map(quote)` → `sorted(po cenie)`. Klasy cenników i `Carrier` niech będą widoczne tylko w pakiecie.
   **Dlaczego:** przy równej cenie sortowanie zachowuje kolejność stałych w `Carrier`, tak jak wcześniej kolejność w tablicy `CARRIERS`. Dlatego kolejność deklaracji stałych jest częścią zachowania i nie wolno jej zmieniać przy okazji. Dodanie przewoźnika to teraz jedna nowa stała z danymi i cennikiem.

## Gotowe, gdy

- `ShippingTest` jest zielony (grupy `Start` i `Solution`).
- W kodzie nie ma `switch` ani `if` porównującego kod przewoźnika; napis z kodem występuje tylko w `Carrier` i jest zamieniany na typ w jednym miejscu (`fromCode`).
- Wzór „pierwszy kilogram + rozpoczęte kolejne” występuje w kodzie dokładnie raz.
- Wyjątek „Nieznany przewoznik” jest rzucany w jednym miejscu.

## Rozwiązanie

`solution/Carrier.java`, `solution/Tariff.java`, `solution/PerStartedKilogram.java`, `solution/WeightBrackets.java` i `solution/ShippingService.java`. Zwróć uwagę, że `Carrier` łączy obie techniki: stałe dane trzyma w polach (klasa zamiast kodu typu), a zmienny algorytm deleguje do cennika (Strategia).

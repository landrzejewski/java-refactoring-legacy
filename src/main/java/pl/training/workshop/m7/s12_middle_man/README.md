# m7/s12 – `order.customer().address().city()` i pośrednik, który robi więcej, niż widać

**Slajdy:** 7.12 (Prawo Demeter i ukrywanie delegata · Usunięcie pośrednika (Remove Middle Man) · Zadania, które może pełnić pośrednik)
**Technika:** Hide Delegate i Remove Middle Man (Fowler), prawo Demeter (Lieberherr, Holland)
**Kod:** `start/ShippingLabelPrinter.java`, `start/CustomerDirectory.java`, `start/Order.java` · kontrakt (nie zmieniaj): `ShopFront`, `CustomerRepository`, `Customer`, `Address`, konstruktor `Shop(CustomerRepository)`
**Test:** `scripts/warsztat.sh test m7/s12` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Prawo Demeter ogranicza, z kim rozmawia metoda: z własnym obiektem, parametrami, obiektami, które sama utworzyła, i polami swojego obiektu. `order.customer().address().city()` łamie tę zasadę, bo klient zna budowę trzech obiektów. Każda zmiana tej budowy wymaga zmian u wszystkich, którzy przez nią przechodzą. **Ukrycie delegata** (Hide Delegate) dodaje do `Order` metodę `deliveryCity()`, która sama robi to przejście.

Stosowane zbyt często ukrywanie daje **pośrednika** (Middle Man), czyli klasę, której metody tylko przekazują wywołania. **Usunięcie pośrednika** to operacja odwrotna: klienci wołają delegata bezpośrednio. Właściwy kierunek zależy od tego, co w danym momencie obniża koszt zmian, i może się z czasem zmieniać.

Usuwanie w czterech krokach:

1. sprawdź, czy każda metoda tylko przekazuje wywołanie;
2. dodatkowe zachowanie przenieś do klientów albo do delegata;
3. przełączaj klientów pojedynczo;
4. usuń pośrednika.

Krok 1 jest najważniejszy, bo pośrednik bywa niewinny tylko z wyglądu. Może sprawdzać uprawnienia i otwierać transakcje, logować, mierzyć i ponawiać wywołania, tłumaczyć wyjątki na wartości domyślne albo trzymać wyniki w pamięci podręcznej.

## Sytuacja

```java
return order.id() + "\n"
        + "Odbiorca: " + directory.name(order.customer().id()) + "\n"
        + order.customer().address().street() + "\n"
        + order.customer().address().zip() + " " + order.customer().address().city() + "\n";
```

`CustomerDirectory` wygląda jak klasa ze slajdu: `name`, `email` i `orders` przekazują wywołania do `CustomerRepository`. Każda nowa operacja CRM wymaga nowej metody w pośredniku. Zespół chce go usunąć, a jednocześnie CRM zmienia model adresu (adres dostawy osobno od adresu konta), co dziś oznacza zmiany w każdym kliencie `Order`.

Przy bliższym spojrzeniu: `name` łapie `NoSuchElementException` i zwraca „Gość”, a `email` trzyma adresy w `HashMap`.

## Kroki

0. **Przeczytaj `MiddleManContractTest`.** Testy `missingCustomerPrintsGuest` i `emailIsCached` opisują dwa ukryte zadania pośrednika. Testy z grupy „struktura” czytają źródła wariantu.
1. **Ukrycie delegata (`step1`).** `Order` dostaje `customerId()`, `deliveryStreet()`, `deliveryZip()` i `deliveryCity()`. Drukarka etykiet woła tylko je.
   **Dlaczego:** drukarka przestaje znać budowę `Customer` i `Address`. Zmiana modelu adresu w CRM dotknie tylko `Order`.
2. **„Gość” do jedynego klienta, który go potrzebuje (`step2`).** `CustomerDirectory.name` już tylko przekazuje wywołanie. Drukarka sama łapie `NoSuchElementException` w `recipientName`.
   **Dlaczego:** tłumaczenie braku klienta na wartość domyślną to reguła etykiety (zamówienie gościa), a nie cecha danych klienta. Inne miejsca, które kiedyś zawołają `name`, nie dostaną po cichu „Gościa”.
3. **Decyzja o pamięci podręcznej (`step3`).** Pamięć zostaje, ale jako dekorator `CachingCustomerRepository`, składany w `Shop`. Wszystkie metody `CustomerDirectory` przekazują teraz wywołania 1:1.
   **Dlaczego:** rezygnacja z pamięci to zmiana zachowania (więcej zapytań do CRM) i wymagałaby osobnej decyzji. Dekorator robi to samo i nie przywiązuje pamięci do pośrednika.
4. **Klienci na delegata, pośrednik usunięty (`step4`).** `ShippingLabelPrinter`, `OrderConfirmation` i `LoyaltyBadge` dostają `CustomerRepository`, a `Shop` przekazuje im jeden wspólny `CachingCustomerRepository`. `CustomerDirectory` znika.
   **Dlaczego:** pośrednik nie wnosił już nic. W projekcie każdy klient to osobny commit, a usunięcie klasy to ostatni.

## Na co uważać

- **Pośrednik tłumaczył wyjątek na wartość domyślną.** Naiwne usunięcie sprawia, że zamówienie gościa kończy drukowanie etykiety wyjątkiem. Wyłapie to `missingCustomerPrintsGuest`.
- **Pośrednik trzymał wyniki w pamięci podręcznej.** Bez niej każde potwierdzenie to zapytanie do CRM. Testy są zielone co do treści, ale obciążenie systemu rośnie. Wyłapie to `emailIsCached`, który liczy zapytania. Utworzenie osobnego `CachingCustomerRepository` dla każdego klienta też zmieniłoby zachowanie, bo zamiast jednej wspólnej pamięci byłyby trzy.
- **Inne zadania, których tu nie ma, a które się zdarzają:** sprawdzanie uprawnień, transakcja, logowanie, pomiar czasu, ponawianie. Każde trzeba przenieść albo świadomie porzucić w osobnej zmianie.
- **Pośrednik bywa potrzebny.** Fasada na granicy modułu (punkt 9.3) ukrywa wnętrze modułu i jej usunięcie odsłoniłoby szczegóły. Pośrednik może też być szwem testowym (punkt 7.1). Ćwiczenie m7/ex12 to taki przypadek.
- **Ukrycie delegata też można przesadzić.** Gdyby `Order` dostało metodę na każde pole `Customer` i `Address`, samo stałoby się pośrednikiem. Ukrywamy tylko to, czego klienci naprawdę używają.

## Testy

- `MiddleManContractTest` (abstrakcyjny), grupa „zachowanie sklepu”: treść etykiety, „Gość”, liczba zapytań o e-mail, oznaczenie stałego klienta. Te testy są identyczne dla wszystkich wariantów.
- Grupa „struktura” czyta źródła wariantu (`Sources`):
  - `printerDoesNotWalkThroughCustomer`: `.address()` w drukarce tylko w start (hook `printerKnowsAddressStructure()`);
  - `directoryPresenceFollowsSteps`: `CustomerDirectory.java` istnieje do kroku 3, a w kroku 4 nie ma do niego odwołań w kodzie (hook `directoryRemoved()`).

## Efekt

Drukarka rozmawia tylko z zamówieniem, a klienci CRM rozmawiają bezpośrednio z repozytorium. Zmiana modelu adresu dotyka jednej klasy (`Order`). Nowa operacja CRM nie wymaga nowej metody w pośredniku. Oba ukryte zadania są widoczne: „Gość” w drukarce, pamięć podręczna w dekoratorze.

## Pytanie kontrolne

Klasa, której wszystkie metody delegują 1:1 do innej klasy: kiedy jej usunięcie jest refaktoryzacją, a kiedy zmianą zachowania albo architektury?

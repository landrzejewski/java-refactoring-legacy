# Moduł 6, ćwiczenie 3. Pizza z ośmioma parametrami

**Techniki:** Move Embellishment to Decorator, Builder (Encapsulate Composite with Builder), Extract Factory Class, Encapsulate Classes with Factory · **Slajdy:** 6.4, 6.5, 6.6
**Kod:** `start/Pizza.java`, `start/PizzeriaCounter.java` · **Test:** `mvn test -Dtest=PizzeriaTest` (albo ⌃R w IntelliJ na klasie `PizzeriaTest`)

## Sytuacja

`PizzeriaCounter` przyjmuje zamówienia na pizzę z menu (rozmiar S, M albo L i dodatki: podwójny ser, jalapeno, ciasto bezglutenowe, brzeg z serem) i podaje zestawy lunchowe dnia. Cenę i opis liczy klasa `Pizza`, która ma pięć flag `boolean` i konstruktor z ośmioma parametrami:

```java
Pizza diavola = new Pizza("Diavola", "M", new BigDecimal("34.00"), false, true, false, false, true);
```

Bez zaglądania do `Pizza` nie wiadomo, że `true` na piątej pozycji to jalapeno, a na ósmej to zniżka lunchowa. Co jeszcze boli:

- `price()` i `description()` mają po pięć takich samych `if` dla tych samych flag; nowy dodatek to zmiana w czterech miejscach (pole, konstruktor, cena, opis);
- reguły kryją się w kolejności tych `if`: dopłata za ciasto bezglutenowe to 15% ceny samej pizzy, a zniżka lunchowa to 25% od całości, razem z dodatkami;
- obok konstruktora z ośmioma parametrami są jeszcze trzy krótsze wersje (konstruktor teleskopowy);
- nazwy i ceny pizz z menu są wpisane dwa razy: w `switch` w `order` i jeszcze raz w `lunchOffer`. Zmiana ceny Margherity w jednym miejscu nie zmieni jej w drugim.

## Zadanie

Każdy dodatek ma być osobnym obiektem, który opakowuje pizzę (Dekorator). Składanie warstw w ustalonej kolejności ma się odbywać w jednym miejscu (Budowniczy), a wiedza o menu ma być w jednej fabryce. Cena i opis każdej pizzy mają zostać identyczne. Nie zmieniaj `Pizzeria`, `PizzaOrder`, `Extra` ani `Receipt`: to kontrakt, z którego korzystają testy.

## Kroki

Po każdym kroku uruchom `PizzeriaTest`. Grupa `Start` ma być zielona.

1. **Rename (⇧F6) i Extract Interface (⌃T → Extract Interface).** Zmień nazwę klasy `Pizza` na `BasePizza`, a potem wyodrębnij z niej interfejs `Pizza` z metodami `price()` i `description()`. Pozwól IntelliJ użyć interfejsu tam, gdzie się da.
   **Dlaczego:** dekorator ma ten sam kontrakt co obiekt, który opakowuje (slajd 6.6). Bez wspólnego interfejsu `Pizza` nie ma czego opakowywać.

2. **Move Embellishment to Decorator, od warstwy zewnętrznej do wewnętrznej.** `price()` liczy po kolei: pizza w rozmiarze → ciasto bezglutenowe → brzeg → ser → jalapeno → lunch. To są warstwy, licząc od środka. Zacznij od ostatniej:
   - utwórz `record LunchDeal(Pizza inner) implements Pizza`: cena to `inner.price()` razy `0.75` zaokrąglone `HALF_UP` do groszy, opis to `inner.description() + " [lunch -25%]"`. W `lunchOffer` przekaż `false` jako flagę lunchu i opakuj pizzę: `new LunchDeal(...)`. Usuń parametr `lunch` (⌘F6 Change Signature) i oba jego `if` z `BasePizza`. Test.
   - tak samo `Jalapeno`, potem `DoubleCheese` (cena zależy od rozmiaru, więc dostaje go w konstruktorze), potem `StuffedCrust` i na końcu `GlutenFreeDough` (15% od `inner.price()`). W `order` opakowuj pizzę tak, żeby warstwa wewnętrzna była bliżej `new BasePizza(...)`, np. `if (glutenFree) pizza = new GlutenFreeDough(pizza);` przed `if (jalapeno) pizza = new Jalapeno(pizza);`.
   - przy `StuffedCrust` reguła „brzeg z serem tylko dla rozmiaru L” wychodzi z konstruktora `BasePizza`. Przenieś ją do `order`, za utworzenie `BasePizza`, bo to konstruktor sprawdza rozmiar.

   **Dlaczego:** kolejność opakowywania jest częścią zachowania (slajd 6.6). `GlutenFreeDough` liczy 15% od tego, co opakowuje, więc musi leżeć bezpośrednio na pizzy. `LunchDeal` daje zniżkę od całości, więc musi być na zewnątrz. Zdejmowanie warstw od zewnątrz sprawia, że każdy krok jest bezpieczny: flagi, które zostały w `BasePizza`, liczą dokładnie środek, a nowe dekoratory dokładają resztę w tej samej kolejności co wcześniej. Pilnują tego testy `glutenFreeSurchargeIsCountedFromPizzaWithoutOtherExtras` i `lunchDiscountCoversExtrasAndIsRoundedHalfUp`.

3. **Budowniczy zamiast konstruktora teleskopowego.** Kod opakowujący jest teraz w `order` i w `lunchOffer`. Wyodrębnij go do klasy `PizzaBuilder` z metodami `with(Extra)`, `with(Collection<Extra>)`, `lunchDeal()` i `build()`. Dodatki trzymaj w `EnumSet`, a `build()` sprawdza regułę brzegu i opakowuje pizzę w ustalonej kolejności: ciasto, brzeg, ser, jalapeno, lunch. Usuń krótsze konstruktory `BasePizza` (⌘⌦ Safe Delete). Zostaje konstruktor z trzema parametrami: nazwa, rozmiar, cena.
   **Dlaczego:** budowniczy ma sens wtedy, gdy budowa ma własne reguły (slajd 6.4), a tu są aż trzy: stała kolejność warstw, powtórzony dodatek liczony raz i brzeg tylko dla L. Pułapka: nie opakowuj w pętli po `EnumSet`. Stałe w `Extra` są ułożone alfabetycznie (`DOUBLE_CHEESE`, `GLUTEN_FREE`, ...), więc taka pętla dałaby złą kolejność w opisie i złą cenę. Kolejność warstw zapisz jawnie, jedna instrukcja `if` pod drugą. Pilnują tego testy `orderOfExtrasInRequestDoesNotMatter` i `repeatedExtraCountsOnce`.

4. **Extract Factory Class (`Menu`) i Encapsulate Classes with Factory.** Przenieś `switch` z nazwami i cenami pizz z `order` do klasy `Menu` z metodą `PizzaBuilder pizza(String menuItem, String size)`. Wtedy `order` to jedna linia: `menu.pizza(...).with(order.extras()).build()`, a `lunchOffer` używa tej samej fabryki, np. `menu.pizza("DIAVOLA", "M").with(Extra.JALAPENO).lunchDeal().build()`. Na koniec ogranicz widoczność: `BasePizza`, dekoratory i konstruktor `PizzaBuilder` bez `public`. Jeśli chcesz, rozmiar zamień na typ wyliczeniowy `Size` z opisem („32 cm”) i dopłatą względem rozmiaru M, tak jak przewoźnika w ćwiczeniu 1.
   **Dlaczego:** dziś cena Margherity jest wpisana dwa razy. Fabryka jest jedynym miejscem, które wie, jakie pizze są w menu i ile kosztują (slajd 6.5), a klient nie musi znać klas dekoratorów. Kolejność sprawdzeń zostaje bez zmian: najpierw pozycja z menu, potem rozmiar, na końcu brzeg (testy `unknownMenuItemIsRejectedBeforeSize` i `unknownSizeIsReportedBeforeStuffedCrust`).

## Gotowe, gdy

- `PizzeriaTest` jest zielony (grupy `Start` i `Solution`).
- Żadna klasa nie ma pola `boolean` dla dodatku ani konstruktora z więcej niż trzema parametrami.
- Kolejność warstw jest zapisana w jednym miejscu (`PizzaBuilder.build`), a nazwy i ceny pizz z menu też w jednym (`Menu`).
- Nowy dodatek to nowa klasa dekoratora i jedna linia w budowniczym.

## Rozwiązanie

Pliki w `solution/`: `Pizza`, `BasePizza`, `Size`, pięć dekoratorów (`GlutenFreeDough`, `StuffedCrust`, `DoubleCheese`, `Jalapeno`, `LunchDeal`), `PizzaBuilder`, `Menu` i `PizzeriaCounter`. Zwróć uwagę na `PizzaBuilder.build`: kolejność `if` jest tam celowa i opisana komentarzem, bo od niej zależą cena i opis.

# m1/s04 – Metoda placeOrder ze slajdu: rozpoznanie zapachów, badanie i pierwsze małe kroki

**Slajdy:** 1.4 (Zapach kodu · Badanie zapachu przed decyzją o zmianie · Katalog zapachów: rozrost · Katalog zapachów: utrudnienia zmian i nadużycia obiektowości · Katalog zapachów: elementy zbędne i nadmierne powiązania · Rozpoznawanie zapachów w kodzie)
**Technika:** test charakteryzujący (Feathers), Replace Magic Literal, Introduce Parameter Object, Extract Method (Fowler)
**Kod:** `start/OrderService.java` · kontrakt (nie zmieniaj): `OrderPlacement` (stara sygnatura), `Db`, `Mailer`, konstruktor `OrderService()`
**Test:** `scripts/warsztat.sh test m1/s04` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

- **Zapach kodu** (Beck, Fowler) to powierzchowna cecha kodu, która zwykle odpowiada głębszemu problemowi. Łatwo go zauważyć, ale nie jest dowodem problemu. Beck i Fowler celowo nie podali progów.
- **Badanie zapachu w czterech krokach:**
  1. Jaką zmianę zapach utrudnia i jaki błąd może przy niej powstać?
  2. Czy historia pokazuje, że fragment był zmieniany i że zmiany powodowały błędy?
  3. Ile kosztuje naprawa, a ile pozostawienie kodu bez zmian?
  4. Jaki jest najmniejszy krok, który zmniejszy ryzyko albo da brakującą informację? Zwykle to test charakteryzujący albo wyodrębnienie jednej metody.

  Procedura chroni przed dwoma błędami: ignorowaniem zapachów w często zmienianym kodzie i refaktoryzacją tylko dlatego, że narzędzie coś wskazało.
- **Katalog Mäntyli:** rozrost (bloaters), utrudnienia zmian (change preventers), nadużycia obiektowości (object-orientation abusers), elementy zbędne (dispensables), nadmierne powiązania (couplers). W pierwotnej taksonomii łańcuch wywołań i pośrednik tworzyły osobną grupę zapachów hermetyzacji (encapsulators); późniejsze opracowania zaliczają je do nadmiernych powiązań.

## Sytuacja

Kod start to metoda ze slajdu „Rozpoznawanie zapachów w kodzie”, słowo w słowo:

```java
public String placeOrder(String customerId, String[] skus, int[] qty, boolean express, boolean gift) {
    Object[] customer = Db.CUSTOMERS.get(customerId);
    double total = 0;
    for (int i = 0; i < skus.length; i++) total += Db.price(skus[i]) * qty[i];
    if (express) total += 19.9;
    if (total > 500 && "VIP".equals(customer[3])) total *= 0.9;
    Db.ORDERS.put(UUID.randomUUID().toString(), new Object[] {customerId, skus, qty, total, gift});
    Mailer.send((String) customer[1], "Zamówienie przyjęte");
    return "OK";
}
```

Zapachy znalezione w start:

| Zapach | Gdzie | Grupa (Mäntylä) | Jaką zmianę utrudnia |
| --- | --- | --- | --- |
| długa lista parametrów | 5 parametrów, w tym dwa `boolean` | rozrost | nowa opcja dostawy (np. „kurier w sobotę”) to szósty parametr; wywołanie `(…, true, false)` jest nieczytelne |
| zlepki danych | `String[] skus` + `int[] qty` | rozrost | cena lub rabat na pozycję to trzecia równoległa tablica; tablice o różnej długości dają wyjątek w pętli |
| obsesja typów prostych | `Object[] customer`, `customer[3]`, `"VIP"`, `double` | rozrost | zmiana układu rekordu klienta psuje indeksy; kwoty mają błąd reprezentacji (504.9 × 0.9 = 454.40999…) |
| liczby bez nazw | `19.9`, `500`, `0.9` | poza taksonomią Mäntyli (Fowler: Replace Magic Literal) | zmiana opłaty express wymaga szukania `19.9` w całym kodzie |
| rozbieżne zmiany | wycena, zapis i powiadomienie w jednej metodzie | utrudnienia zmian | metoda zmienia się przy zmianie cennika, bazy i treści maila |
| ukryte zależności statyczne | `Db`, `Mailer` | nadmierne powiązania (punkt 7.1) | nie da się przetestować wyceny bez bazy i poczty |
| długa metoda | **nie występuje** | rozrost | 9 linii treści; zapach dotyczy odpowiedzialności, nie liczby linii |

Badanie (slajd 1.4) w tej scenie:

1. Utrudniana zmiana: nowa opcja dostawy i nowy próg VIP, które są planowane w tym kwartale.
2. Historia: zakładamy, że metoda jest w ścisłej czołówce zmian (patrz m1/s05).
3. Koszt: pozostawienie bez zmian to kolejny parametr `boolean`.
4. Najmniejszy krok: test charakteryzujący (krok 1).

## Kroki

0. **Przeczytaj `OrderPlacementContractTest`.** Zwróć uwagę na trzy testy, które opisują rzeczy niewidoczne na pierwszy rzut oka: kolejność express i progu VIP, zapis przed NPE oraz `double`.
1. **Test charakteryzujący (`step1`).** Kod bez zmian, tylko Javadoc wskazuje test.
   **Dlaczego:** to krok 4 badania zapachu, czyli najmniejszy krok, który daje brakującą informację. Bez niego żaden z kolejnych kroków nie jest bezpieczny.
2. **Stałe (`step2`).** Wprowadź `EXPRESS_FEE`, `VIP_THRESHOLD`, `VIP_RATE` (Replace Magic Literal). Typ `double` zostaje.
   **Dlaczego:** nazwa mówi, co znaczy liczba. Następna zmiana opłaty to jedna linia.
3. **Introduce Parameter Object (`step3`).** Rekord `OrderLine(sku, qty)` i nowa metoda `placeOrder(customerId, List<OrderLine>, express, gift)`. Stara sygnatura buduje listę i deleguje. Rekord w bazie dalej zawiera tablice.
   **Dlaczego:** zlepek danych dostaje nazwę i jedną pętlę. Stara sygnatura zostaje dla klientów, których nie widać, a usuwa się ją dopiero po ich migracji.
4. **Extract Method (`step4`).** `priceOf(lines, express)` zwraca wartość pozycji razem z opłatą express. Rabat VIP zostaje w `placeOrder`.
   **Dlaczego:** wycena ma teraz własne miejsce i nazwę. Kolejną zmianę cennika robi się w jednej metodzie bez dotykania zapisu i poczty.

## Na co uważać

- **Kolejność express i progu VIP.** 485 + 19,9 = 504,9 > 500, więc VIP dostaje rabat. Jeśli przy wyodrębnianiu wyceny naliczysz rabat od samych towarów, a opłatę express dodasz potem, wynik to 504,9. Łapie to `vipThresholdIncludesExpressFee`.
- **Próg ostry.** `>=` zamiast `>` przy nazywaniu `VIP_THRESHOLD` daje rabat dla dokładnie 500,00. Łapie to `vipExactlyAtThresholdHasNoDiscount`.
- **`double` zostaje.** Zamiana na `BigDecimal` zmienia zapisany rekord i zaokrąglenia, więc to zmiana zachowania (slajd 2.1). Łapie ją `totalStaysDouble` (`assertInstanceOf(Double.class, …)`). Asercje kwot mają deltę świadomie.
- **Format rekordu.** Zapis `List<OrderLine>` zamiast tablic zepsułby odczyt starych zamówień. Łapie to `linesStoredAsArrays`.
- **NPE po zapisie.** Dla nieznanego klienta i kwoty do 500 zamówienie zostaje zapisane, a wyjątek leci przy mailu. „Porządkowanie”, które na początku metody odczytuje `(String) customer[1]` do zmiennej, przenosi NPE przed zapis. Łapie to `unknownCustomerIsSavedThenFails`. Czy to defekt? Prawdopodobnie tak, ale naprawa to osobna decyzja.
- **Indeksy klienta.** `customer[1]` to e-mail, a `customer[2]` to imię. Łapie to `mailGoesToCustomerEmail`.
- **Aliasowanie tablic.** W start rekord przechowuje tablice przekazane przez wywołującego, a od kroku 3 ich kopie. Wywołujący, który zmienia tablicę po wywołaniu, zobaczyłby różnicę. Żaden klient tak nie robi (sprawdź to wyszukiwaniem wywołań), więc przyjmujemy tę zmianę świadomie. Testy tego nie sprawdzają.

## Testy

- `OrderPlacementContractTest`: 10 testów przez starą sygnaturę, wspólnych dla wszystkich wariantów. `Db` i `Mailer` są czyszczone przed każdym testem i po nim.
- `Step3Test` i `Step4Test` mają dodatkowo `parameterObjectSignatureSavesSameRecord`, bo nowa sygnatura istnieje dopiero od kroku 3.

## Efekt

Pozycje zamówienia to jedna lista `OrderLine` zamiast dwóch równoległych tablic, więc nowa cecha pozycji (np. rabat na pozycję) to pole rekordu, a nie trzecia tablica. Zmiana cennika dotyczy `priceOf` i stałych. Długa lista parametrów z dwoma `boolean` jeszcze zostaje: nowa opcja dostawy byłaby dziś kolejnym parametrem, więc to następny kandydat do obiektu parametru (punkt 7.6). Pozostałe zapachy (`Object[] customer`, statyczne `Db` i `Mailer`, `double`) są nazwane w tabeli. Każdy z nich ma przypisaną zmianę, którą utrudnia, więc można zdecydować, czy i kiedy się nim zająć.

## Pytanie kontrolne

Dlaczego „ta metoda ma pięć parametrów” nie wystarcza jako powód refaktoryzacji? Co trzeba ustalić najpierw (slajd „Badanie zapachu przed decyzją o zmianie”)?

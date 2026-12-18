# m6/ex16 – Zestawy produktów i zestawy prezentowe, każdy z własną listą składników

**Do sceny:** m6/s16 · **Slajdy:** 6.16 (Powtórzona obsługa elementów podrzędnych · Wyodrębnienie Kompozytu · Podobieństwo kodu a wspólna reguła)
**Technika:** Extract Composite (Extract Superclass, Pull Up Field, Pull Up Method)
**Kod:** `start/ProductBundle.java`, `start/GiftSet.java` · kontrakt (nie zmieniaj): `CartItem`, `Product`, publiczne konstruktory i metody `ProductBundle` i `GiftSet`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex16_bundle_composite.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Koszyk zna dwa rodzaje pozycji złożonych:

- **`ProductBundle`**, np. „telefon + etui + kabel”, kosztuje sumę składników minus 10%;
- **`GiftSet`** kosztuje sumę składników plus 9,90 zł za pakowanie.

Każda klasa ma własną listę składników, własne `add` i własną pętlę sumującą. Kopie już się rozjechały:

| | `ProductBundle` | `GiftSet` |
|---|---|---|
| pole | `components` | `contents` |
| ten sam SKU drugi raz | dodaje drugą pozycję | pomija |
| getter | kopia (`List.copyOf`) | widok tylko do odczytu (`unmodifiableList`) |

Dział promocji chce zestawów „3 w cenie 2” i limitu 10 składników na każdy zestaw. Dziś każda z tych zmian to dwie kopie kodu.

## Zadanie

Wyodrębnij nadklasę `CompositeItem` z jedną listą składników, wspólnym `add` i tym, co naprawdę jest wspólne. Zachowaj wszystkie różnice, które przypinają testy.

Nie zmieniaj:

- publicznych metod (`components()`, `contents()`, `add`, `price()`, `sku()`);
- zachowania żadnej z nich.

## Kroki

Po każdym kroku uruchom testy.

1. **Przeczytaj `BundlesContractTest` i porównaj z tabelą wyżej.** Zaznacz, które testy przypinają różnice.
   **Dlaczego:** różnice w zarządzaniu kolekcją trzeba znać przed przeniesieniem metod. Po ujednoliceniu nie będzie już ich widać (slajd „Podobieństwo kodu a wspólna reguła”).
2. **Extract Superclass.** Utwórz `abstract class CompositeItem implements CartItem` i ustaw ją jako nadklasę obu klas.
   **Dlaczego:** pusta nadklasa niczego nie zmienia, a daje miejsce na wspólny kod.
3. **Pull Up Field.** Przenieś listę do nadklasy pod jedną nazwą (`children`) i daj podklasom dostęp przez `protected List<CartItem> children()`, który zwraca widok tylko do odczytu.
   **Dlaczego:** jedna nazwa i jedno miejsce. Widok w nadklasie pozwala każdej podklasie zachować własny getter: zestaw robi z niego kopię, a zestaw prezentowy zwraca go wprost.
4. **Pull Up Method dla `add` i sumy składników.** `add` z `requireNonNull` trafia do nadklasy, a `GiftSet` nadpisuje je regułą „każdy SKU raz”. Sumowanie cen składników (`childrenTotal()`) jest identyczne, więc też idzie w górę.
   **Dlaczego:** przenosi się tylko to, co w obu klasach wyraża tę samą regułę.
5. **`price()` zostaje w podklasach.** Rabat 10% i opłata za pakowanie to dwie różne reguły. Nie twórz wspólnej `price(BigDecimal factor, BigDecimal fee)`.
   **Dlaczego:** wspólna metoda z parametrami przywracającymi różnicę ukrywa dwie reguły pod jedną nazwą.

## Na co uważać

- **Widok to nie kopia.** Ujednolicenie getterów do `List.copyOf` zmienia `GiftSet.contents()`: wcześniej pobrana lista przestaje pokazywać nowe składniki. Łapie to test `giftSetContentsIsLiveReadOnlyView`.
- **Powtórzenia.** Przeniesienie `add` bez nadpisania w `GiftSet` sprawi, że zestaw prezentowy przyjmie dwa takie same kubki i policzy oba. Łapie to test `giftSetSkipsDuplicateSku`.
- **`null` w nadpisanym `add`.** Jeśli `GiftSet.add` porówna `item.sku()` ze składnikami przed `super.add`, NPE dla `null` nie będzie miał komunikatu „item”. Łapie to test `bothRejectNull` (zestaw prezentowy ma w nim już składnik, więc porównanie naprawdę się wykona).
- **Pusty zestaw prezentowy kosztuje 9,90 zł.** Może to dziwić, ale to zachowanie zastane. Ewentualna zmiana to decyzja działu promocji, osobny commit i osobny test. Łapie to test `emptyGiftSetCostsWrapping`.
- **LSP.** Obie klasy są „pozycją koszyka złożoną z pozycji” i zagnieżdżają się nawzajem (test `bundleInsideGiftSet`). Wspólna nadklasa wyraża to pojęcie, a nie tylko podobny kod.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- Lista składników istnieje tylko w `CompositeItem`, a podklasy nie mają własnego pola z listą.
- `price()` jest w obu podklasach osobno, a `GiftSet` jawnie nadpisuje `add`.

## Rozwiązanie

Rozwiązanie jest w plikach `solution/CompositeItem.java`, `solution/ProductBundle.java` i `solution/GiftSet.java`. Zwróć uwagę na trzy rzeczy:

- nadklasa wystawia podklasom **widok**, a kopię robi tylko ta podklasa, która ją wcześniej zwracała;
- nadpisane `add` w `GiftSet` sprawdza powtórzenie tylko dla nie-`null`, a `null` oddaje do `super.add`, które rzuca NPE z komunikatem „item”;
- „limit 10 składników” dopisuje się teraz raz, w `CompositeItem.add`.

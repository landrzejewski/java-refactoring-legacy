# m6/s13 – Wyszukiwanie po jednej i po wielu specyfikacjach: rozróżnienie „jeden lub wiele” zastąpione Kompozytem

**Slajdy:** 6.13 (Osobny kod dla jednego elementu i dla wielu · Zastąpienie rozróżnienia „jeden lub wiele” Kompozytem · Pusta grupa i skutki naliczane raz na operację) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Replace One/Many Distinctions with Composite (Kerievsky)
**Kod:** `start/ProductCatalog.java`, `start/CatalogSearchPage.java` · kontrakt (nie zmieniaj): `ProductSearch`, `Spec`, `ColorIs`, `PriceBelow`, `InStock`, `SearchCriteria`, `Product`, konstruktor `CatalogSearchPage(List<Product>)`
**Test:** `scripts/warsztat.sh test m6/s13` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Rozróżnienie „jeden lub wiele” (one/many distinction) to dwie metody, które wyrażają tę samą regułę: jedna dla pojedynczego elementu, druga dla listy. Muszą zmieniać się razem (sortowanie, limit wyników trzeba dopisać dwa razy), a klient wybiera metodę według liczby kryteriów.

Kompozyt (punkt 6.9) ma ten sam interfejs co pojedynczy element. Kompozyt specyfikacji `AllOf` jest więc zwykłą specyfikacją, a metoda dla jednego elementu obsługuje też grupę. Grupa może zawierać inne grupy.

Mechanika (Kerievsky):

1. utwórz kompozyt, który przyjmuje listę elementów i implementuje wspólny interfejs;
2. w metodzie listowej utwórz kompozyt i wywołaj metodę dla jednego elementu;
3. przełącz klientów na metodę dla jednego elementu i usuń metodę listową.

Slajd „Pusta grupa i skutki naliczane raz na operację” dodaje trzy warunki: kompozyt musi odtworzyć wynik dla pustej listy, skutki naliczane raz na całą operację zostają poza kompozytem, a przy efektach ubocznych trzeba zachować kolejność przetwarzania.

## Sytuacja

`ProductCatalog` ma dwie metody `selectBy` – dla `Spec` i dla `List<Spec>`. Wyszukiwarka (`CatalogSearchPage.search`) zbiera kryteria z formularza w listę i woła metodę listową, a moduł promocji woła metodę dla jednej specyfikacji:

```java
List<Product> selectBy(Spec spec) {
    return products.stream().filter(spec::isSatisfiedBy).toList();
}
List<Product> selectBy(List<Spec> specs) {
    return products.stream()
            .filter(product -> specs.stream().allMatch(spec -> spec.isSatisfiedBy(product)))
            .toList();
}
```

Biznes chce ograniczyć liczbę wyników do 50. Dziś trzeba to zrobić w dwóch metodach i pilnować, żeby nie zaczęły się różnić.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s13 0 1` (0 = start).

0. **Najpierw testy.** `ProductSearchContractTest` opisuje wyszukiwanie przed zmianą: pusty formularz, kolejność wyników, granicę ceny („poniżej” jest ostre), kolor bez względu na wielkość liter i nieznany kolor. To krok 1 „Przebiegu refaktoryzacji do wzorca”.
1. **Kompozyt `AllOf` (`step1`).** Rekord `AllOf(List<Spec>)` implementuje `Spec` przez `allMatch`. Nikt go jeszcze nie używa.
   **Dlaczego:** to najmniejszy element wzorca. Od tego kroku działają testy kompozytu (pusta grupa, zagnieżdżenie), a zachowanie katalogu na pewno się nie zmieniło.
2. **Metoda listowa deleguje (`step2`).** `selectBy(List<Spec>)` to teraz `return selectBy(new AllOf(specs));`.
   **Dlaczego:** reguła wyszukiwania jest już w jednym miejscu, a klienci niczego nie zauważyli. Gdyby kompozyt liczył inaczej niż stara pętla, testy wyszukiwarki padną teraz, a nie po przełączeniu klientów.
3. **Klienci na jedną metodę, metoda listowa usunięta (`step3`).** Wyszukiwarka składa kryteria w `new AllOf(specs)` i woła `selectBy(Spec)`. Metoda listowa znika.
   **Dlaczego:** usuwamy stary kod dopiero wtedy, gdy nie korzysta z niego żaden klient (krok 4 „Przebiegu”). Limit wyników dopisuje się teraz w jednej metodzie.

## Na co uważać

- **Pusta grupa.** `allMatch` na pustej liście daje `true`, więc pusty formularz pokazuje cały katalog. Kompozyt „którekolwiek z” na `anyMatch` albo „optymalizacja” `if (specs.isEmpty()) return List.of()` zwróci pustą listę. Łapią to `emptyCriteriaReturnWholeCatalog` i `emptyAllOfAcceptsEverything`.
- **Kolejność wyników.** Katalog celowo nie jest posortowany. Przepisanie filtrowania z sortowaniem albo przez zbiór zmienia kolejność na stronie. Łapie to `resultsKeepCatalogOrder`.
- **Skutki naliczane raz na operację** (np. opłata manipulacyjna za cały zwrot) nie należą do kompozytu. Tu ich nie ma, ale to główna pułapka ćwiczenia ex13.
- **Kolejność przetwarzania przy efektach ubocznych.** Specyfikacje są czyste, więc kolejność ich sprawdzania nie ma znaczenia. Przy elementach ze skutkami ubocznymi kompozyt musi zachować kolejność dotychczasowej pętli.
- **`List.copyOf` w `AllOf` odrzuca `null`.** Stara metoda listowa przyjmowała listę z `null`-em i rzucała NPE dopiero wtedy, gdy `allMatch` doszło do tego elementu, czyli przy niepustym katalogu i tylko dla produktu, który spełnił wcześniejsze specyfikacje. `AllOf` rzuca NPE od razu, przy tworzeniu. Żaden klient takiej listy nie buduje, więc to akceptowalne, ale warto o tym wiedzieć.

## Testy

- `ProductSearchContractTest` (abstrakcyjny) ma trzy grupy `@Nested`: wyszukiwarka (kilka kryteriów), moduł promocji (jedna specyfikacja) i kompozyt `AllOf`.
- Testy kompozytu korzystają z hooka `allOf(...)`. W start hook zwraca `null` i testy są pomijane (`assumeTrue`), bo kompozytu jeszcze nie ma. Od `Step1Test` hook tworzy `AllOf` danego kroku.
- Wszystkie pozostałe testy przechodzą bez zmian dla start i każdego kroku.

## Efekt

Katalog ma jedną metodę wyszukiwania. Limit wyników, sortowanie albo paginację dopisuje się w jednym miejscu. Marketing może zapisać filtr „tanie i dostępne” jako `AllOf` i użyć go jako elementu większego filtra.

## Pytanie kontrolne

Dlaczego wynik kompozytu dla pustej grupy należy do jego definicji? Co zwróciłaby wyszukiwarka dla pustego formularza, gdyby `AllOf` zastąpić kompozytem „którekolwiek z”?

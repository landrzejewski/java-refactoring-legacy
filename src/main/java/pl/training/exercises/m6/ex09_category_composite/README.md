# m6/ex09 – Menu kategorii liczone z napisów ścieżek

**Do sceny:** m6/s09 · **Slajdy:** 6.9
**Technika:** Replace Implicit Tree with Composite (Kerievsky), konwerter starej postaci na Kompozyt
**Kod:** `start/CatalogCategories.java` · kontrakt (nie zmieniaj): `CategoryMenu`, `CatalogEntry`, konstruktor `CatalogCategories(List<CatalogEntry>)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex09_category_composite.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Kategorie produktów przychodzą z systemu PIM jako ścieżki: `"Electronics/Phones/Cases"`. Menu sklepu i liczniki produktów `CatalogCategories` wylicza z tych napisów przy każdym wywołaniu: liczy ukośniki, żeby ustalić wcięcie, porównuje prefiksy, żeby policzyć produkty w kategorii.

Marketing chce pokazywać w menu tylko dwa poziomy, a w raporcie zakupowym – kategorie z więcej niż dziesięcioma produktami. Na napisach każda taka zmiana to kolejna pętla po ścieżkach i kolejne liczenie ukośników.

## Zadanie

Zastąp drzewo ukryte w ścieżkach Kompozytem: kategoria (kompozyt) zawiera podkategorie i produkty (liście), a `productCount()` jest rekurencją po drzewie. Ścieżki na drzewo tłumaczy jeden konwerter.

Nie zmieniaj wyniku `render()`, liczników ani komunikatu błędu dla niepoprawnej ścieżki.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Przeczytaj `CategoryMenuContractTest`, zwłaszcza `EmptySegment` i `trailingSlashQueryGivesZero`.**
   **Dlaczego:** to wartości brzegowe starej reprezentacji. Konwerter musi je odwzorować, zanim powstanie drzewo.
2. **Utwórz komponent `CatalogNode` z `productCount()`, liść `ProductRef` (zawsze 1) i kompozyt `Category`** (nazwa, podkategorie w `TreeMap`, produkty). Na razie nikt ich nie używa.
   **Dlaczego:** najmniejszy element wzorca, który nie może zmienić zachowania.
3. **Napisz konwerter ścieżek na drzewo** i zbuduj drzewo w konstruktorze `CatalogCategories`. Walidację pustych segmentów przenieś do konwertera.
   **Dlaczego:** konwerter to jedyne miejsce, które zna starą postać. Zgłasza błąd dla danych, których nie umie wiernie odwzorować, zamiast je pomijać (slajd 6.9).
4. **Przełącz `productCount(path)` na wyszukanie węzła w drzewie.**
5. **Przełącz `render()` na rekurencyjny zapis drzewa do jednego `StringBuilder`.** Usuń listę ścieżek.
   **Dlaczego:** napis menu powstaje na końcu, z drzewa, a nie z ponownej analizy ścieżek.

## Na co uważać

- **`String.split` gubi końcowe puste segmenty.** `"Electronics/Phones/".split("/")` daje `[Electronics, Phones]`. Konwerter oparty na nim po cichu przyjmie niepoprawną ścieżkę, a `productCount("Electronics/Phones/")` zwróci 3 zamiast 0. Łapią to `trailingSlashIsRejected` i `trailingSlashQueryGivesZero`. Użyj `split("/", -1)` albo jawnej walidacji.
- **Prefiks nazwy to nie rodzic.** „Electronics/Phone” nie jest nadrzędna wobec „Electronics/Phones” – `namePrefixIsNotParent`. W drzewie ten błąd znika sam, ale w kroku pośrednim łatwo go wprowadzić.
- **Produkt bez kategorii (`null`) trafia do „Uncategorized”.** Konwerter musi to powtórzyć.
- **Kompozyt może zmienić kolejność menu.** Start sortuje pełne ścieżki, drzewo – nazwy na każdym poziomie. Dla nazw z literami wynik jest ten sam, ale znak `-` lub spacja (sortowane przed `/`) dałyby inną kolejność. Jeśli takie nazwy się pojawią, to decyzja właściciela menu i osobny test, a nie część refaktoryzacji.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `CatalogCategories` nie trzyma listy ścieżek i nie liczy ukośników.
- Ścieżkę na segmenty dzieli dokładnie jedno miejsce (konwerter).
- Klient drzewa nie rzutuje węzłów na `Category`, żeby coś policzyć.

## Rozwiązanie

`solution/`: `CatalogNode` (komponent, `sealed`), `ProductRef` (liść), `Category` (kompozyt), `CategoryPathConverter` (konwerter) i `CatalogCategories`. Zwróć uwagę na dwie rzeczy:

- `Category` jest kompozytem w wariancie bezpiecznym: metody budujące są pakietowe i woła je tylko konwerter.
- Ograniczenie menu do dwóch poziomów to teraz jeden warunek na `depth` w `Category.writeSubcategories`.

# m5/s07 – Tracker oglądanych produktów, który jest `HashSet`: kompozycja zamiast dziedziczenia

**Slajdy:** 5.7 (Dziedziczenie a hermetyzacja · Kompozycja zamiast dziedziczenia · Skutki zastąpienia dziedziczenia kompozycją · Projektowanie klas do dziedziczenia)
**Technika:** Replace Superclass with Delegate (Fowler, wyd. 2; w wyd. 1 Replace Inheritance with Delegation), „kompozycja nad dziedziczeniem” (GoF), Item 18 i 19 (Bloch)
**Kod:** `start/ViewedProductsTracker.java`, `start/RecommendationService.java` · kontrakt (nie zmieniaj): `ViewedProducts`, `Recommendations`; konstruktory `ViewedProductsTracker()`, `RecommendationService(List<String>)`
**Test:** `scripts/warsztat.sh test m5/s07` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

GoF zalecają przedkładanie kompozycji nad dziedziczenie: dziedziczenie odsłania podklasie szczegóły implementacji klasy bazowej. Przykład Blocha: `CountingSet extends HashSet` nadpisuje `add` i `addAll`, a po `addAll` trzech elementów licznik wynosi 6, bo odziedziczone `addAll` woła `add`. Poprawność podklasy zależy od tego, czy klasa bazowa woła własne metody – to **krucha klasa bazowa** (fragile base class).

Mechanika kompozycji: (1) pole typu dawnej klasy bazowej, (2) metody delegujące dla operacji, których używają klienci, (3) usunięcie `extends`. Jeśli obiekt musi pozostać `Set`, Bloch dzieli go na klasę przekazującą (forwarding class) i opakowanie (wrapper).

Skutki: obiekt przestaje być podtypem (kod przekazujący go jako `Set` się nie kompiluje), znikają nieudostępnione metody, `equals`/`hashCode`/`toString` pochodzą z `Object`, `synchronized` blokuje inny obiekt, a zwrócenie obiektu wewnętrznego pozwala ominąć opakowanie (problem SELF). Zasada: projektuj klasę do dziedziczenia i opisz to (`@implSpec`) albo dziedziczenie zabroń (`final`).

## Sytuacja

```java
public class ViewedProductsTracker extends HashSet<String> implements ViewedProducts {
    private int viewCount;
    @Override public boolean add(String productId) { viewCount++; return super.add(productId); }
}
```

Tracker liczy wyświetlenia produktów, a `addAll` liczy poprawnie, choć nie jest nadpisane. To przypadek: `HashSet.addAll` (z `AbstractCollection`) woła `add` dla każdego elementu. Sprawdziliśmy to na JDK 26 (`--release 25`): `addAll` trzech elementów wywołuje `add` trzy razy. Kontrakt `HashSet` tego nie obiecuje.

Gdyby ktoś „uzupełnił” brakujące nadpisanie tak jak Bloch:

```java
@Override public boolean addAll(Collection<? extends String> c) { viewCount += c.size(); return super.addAll(c); }
```

licznik po trzech produktach wyniósłby 6. `RecommendationService.exclude(Set<String> viewed)` dostaje sam tracker, więc klient zależy od tego, że tracker jest pełnoprawnym zbiorem.

## Kroki

0. **Przeczytaj grupę „liczenie wyświetleń”.** `addAllCountsEachProductOnce` i `repeatedViewsAreCounted` przypinają dzisiejsze liczenie, także dla powtórnych wyświetleń.
1. **Klient dostaje kopię, nie tracker (`step1`).** `ViewedProductsTracker.viewedSnapshot()` zwraca `Set.copyOf(...)`, a `RecommendationService` wyklucza produkty z tej kopii.
   **Dlaczego:** najpierw usuwamy jedyne miejsce, które korzysta z trackera jako `Set`. Dopiero wtedy wewnętrzny stan może się zmienić bez wpływu na klienta.
2. **Pole i delegacja (`step2`).** Prywatne pole `Set<String> viewed`. `add`, `contains`, `size` delegują do pola, a `addAll` jest jawną pętlą po `add` zwracającą, czy coś się zmieniło. `extends HashSet` jeszcze zostaje.
   **Dlaczego:** liczenie przestaje zależeć od wewnętrznych wywołań `HashSet`. Pętla po `add` to nasze własne, udokumentowane zachowanie.
3. **Usunięcie `extends`, klasa `final` (`step3`).** Tracker używa zbioru, ale nim nie jest.
   **Dlaczego:** w kroku 2 obiekt ma dwa zbiory: pole i odziedziczony, pusty `HashSet`. Każda nieoddelegowana metoda (`iterator`, `remove`, `toString`) działa na pustym. `final` mówi, że klasy nie zaprojektowano do dziedziczenia.

## Na co uważać

- **Nadpisanie `addAll` jak w CountingSet.** Licznik wynosi 6 zamiast 3. Łapią to `addAllCountsEachProductOnce` i `repeatedViewsAreCounted` (próba pułapki w start: oba padają, 6 zamiast 3 i 6 zamiast 4).
- **Odwrotna kolejność kroków 1 i 2.** Jeśli pole i delegacja powstaną, gdy klient nadal dostaje sam tracker, `candidates.removeAll(tracker)` przegląda tracker odziedziczonym iteratorem, a ten widzi pusty zbiór. Rekomendacje zawierają obejrzane produkty. Łapie to `recommendationsSkipViewed` (próba pułapki w step2: `[P1, P2, P3]` zamiast `[P1, P3, P5]`).
- **Stan pośredni kroku 2 nie może trwać.** W step2 `equals` dwóch trackerów porównuje tylko rozmiary (odziedziczone `containsAll` iteruje po pustym zbiorze), a `toString()` zwraca `[]`. Test równości przechodzi tam przypadkiem. Krok 3 robi się zaraz po kroku 2.
- **`equals` z `Object`.** Po kroku 3 dwa trackery z tymi samymi produktami nie są równe, a `HashSet<Object>` klienta trzyma je jako dwa elementy. To skutek kompozycji ze slajdu, czyli świadoma zmiana zachowania: hook `equalsByContent()` nadpisany w `Step3Test`. To już nie refaktoryzacja – osobny commit i osobny test. W kodzie produkcyjnym trzeba wtedy sprawdzić, czy ktoś nie trzyma trackerów w zbiorach albo nie porównuje ich przez `equals`.
- **Zwracanie wewnętrznego zbioru.** `viewedSnapshot()` zwracające pole `viewed` pozwoliłoby klientom dodawać produkty z pominięciem licznika. `snapshotIsDetached` (tylko w `Step3Test`) pilnuje kopii.

## Testy

- `CompositionContractTest` ma trzy grupy: liczenie wyświetleń (`addAll`, powtórzenia, wynik `addAll`, `contains`), rekomendacje (pomijanie obejrzanych, rekomendowanie nie liczy wyświetleń) i tożsamość (`equals` z hookiem `equalsByContent()`).
- Tracker jest wołany wyłącznie przez `ViewedProducts`. Kontrakt nie wymaga `Set`, bo po kroku 3 tracker nim nie jest.
- `Step3Test` ma dodatkowy test `snapshotIsDetached` i nadpisuje `equalsByContent()`. Pozostałe podklasy różnią się tylko pakietem.

## Efekt

Tracker ma własny, jawny kontrakt liczenia, niezależny od wersji JDK. Klienci dostają niemodyfikowalną kopię. Zmiana `HashSet` na `LinkedHashSet` czy `ConcurrentHashMap.newKeySet()` to jedna linia, bez ryzyka podwójnego liczenia.

## Pytanie kontrolne

Dlaczego podklasa `HashSet` liczyła poprawnie, choć nie nadpisywała `addAll`, i co musiałaby zawierać dokumentacja `HashSet` (`@implSpec`), żeby to nie był przypadek?

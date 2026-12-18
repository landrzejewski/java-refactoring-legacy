# Moduł 5, scena s06. Extract Interface - rola koszyka i metoda domyślna

**Technika:** Extract Interface, metoda `default` · **Slajd:** 5.5
**Kod:** `start/Cart.java`, `start/Ticket.java`, `start/Snack.java` · **Test:** `scripts/warsztat.sh test m5/s06` (albo ⌃R w IntelliJ na `S06EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s06”

## Teoria

Extract Interface tworzy wspólny typ dla klas, które nie mają wspólnej implementacji, ale mają wspólną rolę dla jakiegoś klienta. Interfejs wydzielamy z perspektywy klienta: tylko z tymi metodami, których on naprawdę używa, a nie jako kopię całego publicznego API klasy.

`implements` wymusza sygnatury, a nie zachowanie. Każda implementacja powinna przejść ten sam test kontraktu. Metoda `default` w interfejsie pozwala dodać wspólne zachowanie bez zmian w implementacjach, ale tylko wtedy, gdy korzysta wyłącznie z operacji kontraktu i jest poprawna dla każdej implementacji.

Zmiana parametru metody z klasy na interfejs jest zgodna źródłowo (kod klienta dalej się kompiluje), ale nie binarnie: w pliku `.class` zmienia się opis metody, którego szuka wcześniej skompilowany klient.

## Sytuacja

`Cart` przyjmuje bilety i przekąski z baru i ma dla nich dwie listy, dwa przeciążenia `add(...)` i dwie kopie liczenia VAT (bilety 8%, bar 23%):

```java
public void add(Ticket ticket) { tickets.add(ticket); }
public void add(Snack snack) { snacks.add(snack); }
```

Z obu klas koszyk używa tylko `price()` i `vatPercent()`. Nowy rodzaj pozycji (np. okulary 3D) to kolejna lista, kolejne przeciążenie i kolejna kopia wzoru na VAT.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s06 0 1` (0 = start).

1. **Extract Interface z perspektywy klienta (`step1`).** Powstaje `Priceable` z `price()` i `vatPercent()`. `Ticket` i `Snack` dostają `implements Priceable` i `@Override`.
   **Dlaczego:** interfejs opisuje rolę, której potrzebuje koszyk. `title()`, `seat()` i `name()` koszyka nie obchodzą. Koszyk przestawiamy osobnym krokiem, więc w oknie IntelliJ nie zaznaczamy "Use interface where possible".
2. **Klient na rolę (`step2`).** `Cart` ma jedną `List<Priceable>`, jedno `add(Priceable)` i jedną pętlę.
   **Dlaczego:** wynik się nie zmienia, bo VAT liczony jest dla każdej pozycji osobno, a suma nie zależy od kolejności. Kod `cart.add(ticket)` dalej się kompiluje.
3. **Metoda domyślna `vatAmount()` (`step3`).** Wzór na VAT trafia do `Priceable` jako `default Money vatAmount()`. `Cart` tylko sumuje.
   **Dlaczego:** metoda korzysta wyłącznie z operacji kontraktu, więc jest poprawna dla każdej implementacji. `Ticket` i `Snack` nie musiały się zmienić.

## Na co uważać

- Krok 2 nie jest zgodny binarnie: z klasy zniknęła metoda `add(Ticket)`, której szuka wcześniej skompilowany klient. W bibliotece zostawilibyśmy stare przeciążenie, które deleguje do nowego.
- Nowa metoda abstrakcyjna w opublikowanym interfejsie zepsułaby każdą istniejącą implementację (w starych binariach `AbstractMethodError`). Dlatego `default`.
- Metoda klasy wygrywa z metodą `default`. Dwa niezwiązane interfejsy z tą samą metodą domyślną wymagają jawnego rozstrzygnięcia w klasie.
- `default` nie zastąpi `equals` ani `hashCode`.
- VAT liczony jest od ceny brutto: brutto * stawka / (100 + stawka), z zaokrągleniem do groszy dla każdej pozycji osobno.

## Testy

- `S06EquivalenceTest` - podsumowanie koszyka (suma i VAT) dla kilku zestawów biletów i przekąsek, także pustego koszyka, jest identyczne w start i każdym kroku.
- `S06SolutionTest` - w kroku 1 koszyk ma jeszcze dwa `add(...)`; w rozwiązaniu ma jedno `add(Priceable)`, `vatAmount()` jest metodą domyślną, a nowa implementacja spoza pierwotnej hierarchii (okulary 3D) działa w koszyku bez zmian w nim.

## Efekt

`Cart` zależy tylko od roli `Priceable`. Nowy rodzaj pozycji to nowa implementacja, bez zmian w koszyku, a wzór na VAT jest w jednym miejscu.

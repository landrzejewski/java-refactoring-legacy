# m4/s08 – Pozycje zamówienia: hermetyzacja kolekcji i kolejność kroków mechaniki

**Slajdy:** 4.8 (Kolekcja jako część stanu obiektu · Hermetyzacja kolekcji · Widok, kopia i niezmienna kopia kolekcji)
**Technika:** hermetyzacja kolekcji / Encapsulate Collection (Fowler, wyd. 2)
**Kod:** `start/Order.java`, `start/CartController.java`, `start/PromotionService.java` · kontrakt (nie zmieniaj): `OrderView`, `OrderLine`, konstruktory `Order(String)`, `CartController()`, `PromotionService()` i ich metody publiczne
**Test:** `scripts/warsztat.sh test m4/s08` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Ukrycie pola z kolekcją za getterem nie wystarcza, jeśli getter zwraca samą kolekcję. Klient z referencją do wewnętrznej listy dodaje i usuwa elementy bez wiedzy właściciela. Obiekt traci wtedy kontrolę nad regułami dotyczącymi zawartości: limitem, zakazem powtórzeń, aktualizacją sumy i blokadą zmian po wysyłce. Getter ma nie dawać możliwości zapisu, a zawartość zmienia się tylko przez metody właściciela.

Mechanika:

1. pole z kolekcją za getterem (4.7);
2. metody `add`/`remove` w właścicielu;
3. **klienci, którzy modyfikują kolekcję z gettera, przechodzą na nowe metody;**
4. getter zwraca kolekcję chronioną przed zapisem albo kopię;
5. setter całej kolekcji kopiuje ją (albo znika).

| Wynik gettera | Zapis przez klienta | Późniejsze zmiany właściciela |
| --- | --- | --- |
| `Collections.unmodifiableList(lines)`, widok | `UnsupportedOperationException` | widoczne (pętla po widoku przy zmianie może dać `ConcurrentModificationException`) |
| `List.copyOf(lines)`, niezmienna kopia | `UnsupportedOperationException` | niewidoczne; `copyOf` odrzuca `null` |
| `new ArrayList<>(lines)`, zwykła kopia | zmienia tylko kopię | niewidoczne |

Żadna postać nie chroni stanu samych elementów, dlatego `OrderLine` jest rekordem. Klient, który pisał przez getter, **po kroku 4 nadal się kompiluje**. Przy liście niemodyfikowalnej błąd wychodzi w czasie działania, a przy zwykłej kopii zmiana bez żadnego sygnału trafia do kopii. Dlatego krok 3 robi się przed krokiem 4.

## Sytuacja

```java
public List<OrderLine> lines() { return lines; }        // Order: wewnętrzna lista
order.lines().add(line);                                 // CartController i PromotionService
order.recalculateTotal();                                // każdy klient musi pamiętać
if (order.isShipped()) throw ...                         // blokada tylko w kontrolerze
```

Sklep chce dodać limit 50 pozycji w zamówieniu. Dziś trzeba by go dopisać w każdym miejscu, które robi `lines().add`, a nowe miejsce jutro go pominie.

## Kroki

0. **Przeczytaj `OrderLinesContractTest`.** `promotionAddsGiftOnce` pilnuje kolejności kroków mechaniki. Dwa ostatnie testy mają hooki, bo kroki 3 i 4 świadomie zmieniają zachowanie gettera i settera.
1. **Metody właściciela (`step1`).** `addLine(line)` i `removeLine(sku)` w `Order`. Same przeliczają sumę i rzucają przy wysłanym zamówieniu ten sam `IllegalStateException` z tym samym komunikatem co kontroler. Klienci jeszcze ich nie używają.
   **Dlaczego:** nowe metody obok starych to zmiana bez ryzyka, a reguły zbierają się w jednym miejscu.
2. **Przełączenie klientów (`step2`).** `CartController` i `PromotionService` wołają `addLine`/`removeLine`. Kontroler traci własny warunek blokady, a `recalculateTotal` robi się prywatne.
   **Dlaczego:** to krok 3 mechaniki i musi być przed zmianą gettera. Przed przełączeniem promocji sprawdź (⌥F7), skąd jest wołana. Woła się ją tylko przed wysyłką, więc blokada w `addLine` nie zmienia jej zachowania. Gdyby promocja działała też na wysłanych zamówieniach, przełączenie byłoby zmianą zachowania.
3. **Getter tylko do odczytu (`step3`).** `return List.copyOf(lines);`
   **Dlaczego:** od teraz nikt nie zmieni pozycji z pominięciem `Order`. **To już nie refaktoryzacja – osobny commit i osobny test:** zapis przez getter, który dotąd działał, rzuca wyjątek (`writingThroughGetter`, hook `linesAreReadOnlyCopy()` od `Step3Test`).
4. **Setter kopiuje (`step4`).** `setLines` kopiuje elementy do własnej, `final` listy.
   **Dlaczego:** bez kopii klient, który przekazał listę, nadal może ją zmieniać, a suma zostaje stara. To też zmiana zachowania (`setLinesAliasing`, hook `setLinesCopies()` od `Step4Test`).

## Na co uważać

- **Krok 4 mechaniki przed krokiem 3.** Getter `List.copyOf` przed przełączeniem klientów: każde `addItem` i `addFreeGift` rzuca `UnsupportedOperationException` (próba w `step1`: 6 z 7 testów). Getter `new ArrayList<>(lines)` w tej samej sytuacji: nic nie rzuca, a dodane pozycje po cichu giną (próba: 6 z 7 testów, np. suma `0` zamiast `238.00`).
- **Połowiczne przełączenie.** Kontroler przełączony, promocja nie, getter już `copyOf`: łapie to `promotionAddsGiftOnce` (próba w `step3`).
- **Inny wyjątek po przeniesieniu blokady.** Własny `OrderShippedException` albo inny komunikat to zmiana zachowania dla obsługi błędów w UI. Łapie to `addingToShippedOrderIsRejected`.
- **Widok zamiast kopii.** `Collections.unmodifiableList` blokuje zapis, ale lista pobrana przed `addItem` zobaczy nową pozycję. `writingThroughGetter` w krokach 3–4 sprawdza semantykę kopii.

## Testy

`OrderLinesContractTest<O>` (abstrakcyjny, generyczny po klasie zamówienia, 7 testów) przechodzi dla `start` i każdego kroku:

- suma po dodaniu i usunięciu;
- promocja raz i poniżej progu;
- blokada dodania i usunięcia po wysyłce, z komunikatem;
- dwa testy rozgałęzione hookami: zapis przez getter (zmiana od kroku 3) i współdzielenie listy z `setLines` (zmiana w kroku 4).

## Efekt

Wszystkie reguły zawartości zamówienia są w `Order`: suma, blokada po wysyłce, a jutro limit pozycji. Nie da się ich obejść przez getter ani setter. `recalculateTotal` przestał być obowiązkiem klientów.

## Pytanie kontrolne

Czym różni się widok kolekcji od jej kopii? (Pytania kontrolne części 4–6, pytanie 2.) Która postać gettera ukryłaby błąd klienta, który zapomniano przełączyć?

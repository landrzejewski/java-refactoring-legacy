# Moduł 9, scena s01. Pakiety według modułów zamiast warstw technicznych

**Techniki:** Move Class, Rename Class, Move Method, ograniczenie widoczności (usunięcie `public`) · **Slajdy:** 9.3
**Kod:** `start/service/SalesService.java` · **Test:** `scripts/warsztat.sh test m9/s01` (albo ⌃R w IntelliJ na `S01EquivalenceTest` i `S01ArchitectureTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/09-od-monolitu-do-modulow.md`, sekcja „Scena s01”

## Teoria

Pakiet powinien grupować to, co zmienia się razem. Podział na warstwy techniczne (`model`, `repository`, `service`) grupuje klasy podobne technicznie, więc jedna zmiana biznesowa, np. nowa reguła punktów, dotyka każdego pakietu. Do tego serwisy leżą w innym pakiecie niż repozytoria, więc prawie wszystko musi być publiczne i każdy serwis może użyć każdego repozytorium.

Podział według obszarów biznesu (`repertoire`, `sales`, `loyalty`) trzyma razem model, reguły i dostęp do danych jednego obszaru. Daje dwie rzeczy: wnętrze modułu można ukryć (zasada ukrywania informacji Parnasa), a zależności między obszarami widać w importach.

API modułu mówi, co zrobić, a nie jak zapisać. `loyalty.award(email, total)` zostawia regułę punktów w programie lojalnościowym. `loyalty.save(email, loyalty.find(email) + earned)` przenosi ją do klienta. API, które ma tyle metod co repozytorium, niczego nie ukrywa.

Warstwy nie znikają. W większym module `domain`, `application` i `infrastructure` mogą być jego podpakietami. Zmienia się kolejność: najpierw biznes, potem technika.

## Sytuacja

W `start` mapa zależności wygląda porządnie: `service -> repository -> model`. Nic jednak nie mówi o biznesie. `SalesService.sell` poza swoją pracą (cena, rabat grupowy, zapis sprzedaży) sama zmienia wolne miejsca seansu i sama nalicza punkty:

```java
screenings.save(screening.withFreeSeats(screening.freeSeats() - tickets));
...
int earned = total.amount().intValue() / 10;
loyalty.save(email, loyalty.find(email) + earned);
```

Reguła „punkt za każde pełne 10 zł” należy do programu lojalnościowego, ale mieszka w sprzedaży. Nic przed tym nie chroni, bo repozytoria muszą być publiczne, skoro serwisy leżą w innym pakiecie. Gdy dział lojalności zmieni regułę, ktoś musi ją znaleźć w sprzedaży.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m9/s01 0 1` (0 = start).

1. **Move Class do pakietów biznesowych (`step1`).** `Screening`, `ScreeningRepository` i `RepertoireService` trafiają do `repertoire`, `Sale`, `SaleRepository` i `SalesService` do `sales`, `LoyaltyRepository` i `LoyaltyService` do `loyalty`. Treść metod się nie zmienia, tylko pakiety i importy.
   **Dlaczego:** przeniesienie niczego nie naprawia, ale ujawnia prawdę. Importy w `SalesService` pokazują, że sprzedaż sięga do repozytoriów dwóch innych modułów. Każdy taki import to brakująca operacja w API sąsiada. Krok jest mechaniczny (F6 w IntelliJ), więc łatwo go przejrzeć jako osobny commit.
2. **API modułu i Move Method (`step2`).** Serwisy stają się klasami wejściowymi `Repertoire`, `Sales`, `Loyalty`. Repertuar dostaje `offer` (zwraca mały rekord `ScreeningOffer` zamiast swojego `Screening`) i `takeSeats`. Reguła punktów przechodzi do `Loyalty.award`. `Sales` prosi sąsiadów o operacje, zamiast zmieniać ich dane.
   **Dlaczego:** granica odpowiedzialności przebiega tam, gdzie podejmuje się decyzję. Program lojalnościowy decyduje o punktach, repertuar zmienia swoje miejsca. Komunikaty i wyniki są takie same jak w start.
3. **Ukrycie wnętrza (`step3`).** Repozytoria oraz rekordy `Screening` i `Sale` tracą słowo `public`. Moduł sam tworzy swoje repozytorium, więc `CinemaApp` łączy już tylko trzy publiczne klasy.
   **Dlaczego:** to najtańsza granica: bez frameworka i bez osobnego wdrożenia, a kompilator pilnuje jej przy każdym budowaniu. Dopiero teraz można zmienić repozytorium bez pytania innych.

## Na co uważać

- Sprawdzenie „czy wystarczy miejsc” zostało w `Sales.sell`, a `Repertoire.takeSeats` ufa wołającemu. W jednym wątku to bezpieczne. Przy równoległej sprzedaży sprawdzenie i zmiana muszą być jedną operacją właściciela (agregat, scena s04).
- Widoczność pakietowa w Javie nie obejmuje podpakietów. Gdy moduł podzieli się na podpakiety, zostanie tylko test architektury, JPMS albo osobny moduł Maven.
- Pakiet `common` albo `shared`, do którego trafia wszystko, co nie pasuje gdzie indziej. Po roku zależą od niego wszyscy.
- Podział według rzeczowników („moduł Klient”) zamiast obszarów decyzji. Klient występuje prawie w każdym module, w każdym z innego powodu.

## Testy

- `S01EquivalenceTest` - te same zakupy w `start`, `step1`, `step2` i `step3`: zwykły zakup, dwa zakupy z sumowaniem punktów, rabat grupowy od 10 biletów, brak miejsc i nieznany seans. Wynik musi być identyczny, łącznie z listą seansów i punktami.
- `S01ArchitectureTest` - mapa zależności z `m9/tools/ModuleMap`. `startShowsLayersInsteadOfBusinessAreas` dokumentuje warstwy w start i jest pomijany, gdy w `start` leży już późniejszy krok. Dla `step1` test wypisuje cudze typy, których używa sprzedaż (repozytoria sąsiadów). Dla `step2` i `step3` zapisuje listę dozwolonych typów obcych modułów i brak cykli. `step3HidesRepositoriesFromOtherPackages` sprawdza, że z innego pakietu nie da się utworzyć `LoyaltyRepository`.

## Efekt

Sprzedaż zna trzy publiczne typy sąsiadów zamiast ich repozytoriów, reguła punktów ma jednego właściciela, a kompilator nie pozwala sięgnąć głębiej. Nowa zależność między modułami wymaga zmiany `S01ArchitectureTest`, czyli świadomej decyzji widocznej w przeglądzie kodu.

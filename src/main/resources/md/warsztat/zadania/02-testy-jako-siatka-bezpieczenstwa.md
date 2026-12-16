# Moduł 2. Testy jako siatka bezpieczeństwa - warsztat CineLegacy: zadania

W tych scenach piszesz testy, a kod produkcyjny pozostaje bez zmian. Pracujesz w pakiecie `start`, w klasie z metodą `run`. Nie zaglądaj do katalogów `stepN` przed końcem zadania. Powrót do stanu wyjściowego: `scripts/warsztat.sh reset m2/sNN`.

## Scena s01. Obiekty zastępcze - stub, fake, spy i mock

**Pakiet:** `pl.training.workshop.m2.s01_testdoubles.start` · **Test:** `scripts/warsztat.sh test m2/s01`

**Zasada:** Rolę obiektu zastępczego wyznacza to, do czego służy w teście. Domyślnie sprawdzamy wynik i stan, a przebieg rozmowy tylko wtedy, gdy jest częścią kontraktu.

**Zadanie:**
1. Przeczytaj `Variants` i zapisz, które z pięciu wersji zatrzyma obecny `SaleSuite`. Sprawdź swoją odpowiedź w `S01SuiteQualityTest`.
2. Zastąp sprawdzanie kolejności wywołań sprawdzeniem zapisanej sprzedaży. Potrzebujesz stubów i jednego fake.
3. Dodaj kontrolę wysłanego potwierdzenia.
4. Dodaj kontrolę, że karta została obciążona dokładnie raz, właściwą kwotą.

**Podpowiedź:** dla każdego współpracownika odpowiedz osobno, czy podaje dane, przechowuje stan, czy jest skutkiem, który trzeba zobaczyć.

**Gotowe, gdy:** Twój zestaw zatrzymuje trzy wersje z błędem i przepuszcza refaktoryzację z cennikiem czytanym dwa razy.

## Scena s02. Pokrycie kodu - pełne linie, pominięta gałąź i słabe asercje

**Pakiet:** `pl.training.workshop.m2.s02_coverage.start` · **Test:** `scripts/warsztat.sh test m2/s02`

**Zasada:** Pokrycie mówi, który kod został wykonany, a nie który został sprawdzony.

**Zadanie:**
1. Przeczytaj `TracedRefundPolicy` i policz na kartce pokrycie linii i gałęzi dla testu startowego.
2. Dodaj asercję. Które z liczb się zmieniły?
3. Dodaj przypadek, który uzupełni brakujące gałęzie. Ile mutantów nadal przechodzi?
4. Dobierz najmniejszy zestaw przypadków, który wykryje wszystkie mutanty.

**Podpowiedź:** zamiast patrzeć na raport, wypisz reguły i ich granice. Każda granica potrzebuje przypadku z obu stron.

**Gotowe, gdy:** Twój zestaw przechodzi na poprawnym kodzie i wykrywa 5 z 5 mutantów.

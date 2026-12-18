# Moduł 2. Testy jako siatka bezpieczeństwa - warsztat CineLegacy

Dwie sceny odpowiadają na pytanie, skąd wiemy, że testy naprawdę chronią refaktoryzację. W obu kod produkcyjny stoi w miejscu, a zmienia się kod testów. Każda scena ma kilka wersji kodu produkcyjnego z celowym błędem i sprawdza, które z nich zatrzyma kolejny zestaw testów.

## Teoria

Refaktoryzacja zmienia strukturę kodu bez zmiany zachowania obserwowalnego (slajd 2.1). Test, który ją zabezpiecza, musi mieć dwie cechy naraz. Musi zauważyć każdą zmianę zachowania (brak przeoczeń) i nie może protestować, gdy zmienia się tylko struktura (brak fałszywych alarmów). Test, który daje fałszywe alarmy, uczy zespół ignorować czerwony kolor. Test, który przepuszcza błędy, daje fałszywe poczucie bezpieczeństwa.

**Obiekty zastępcze (slajd 2.5).** Gdy testowany kod ma współpracowników (bazę, bramkę płatności, pocztę), test podstawia w ich miejsce obiekty zastępcze. Gerard Meszaros wyróżnia ich role: stub podaje dane, fake to uproszczona, ale działająca implementacja, spy zapamiętuje wywołania, a mock z góry zna oczekiwany przebieg rozmowy i sam go sprawdza. Rolę wyznacza to, do czego obiekt służy w teście, a nie biblioteka, którą go utworzono. Do zabezpieczenia refaktoryzacji lepiej nadaje się weryfikacja stanu (co powstało) niż weryfikacja zachowania (jakie metody wywołano). Mock ma sens tam, gdzie sam przebieg rozmowy jest kontraktem, np. karta ma być obciążona dokładnie raz.

**Pokrycie kodu i testy mutacyjne (slajd 2.6).** Pokrycie mówi, który kod został wykonany, a nie który został sprawdzony. Linia bez asercji jest pokryta tak samo jak linia z asercją. Pokrycie gałęzi jest dokładniejsze niż pokrycie linii, ale też nie widzi granic ani wartości. O sile testów więcej mówi test mutacyjny: narzędzie (np. PIT) wprowadza do kodu mały błąd i sprawdza, czy któryś test to zauważy. Pokrycie dobrze wskazuje miejsca bez testów, ale jako cel zespołu (np. próg 80%) zachęca do testów bez asercji.

Pozostałe tematy modułu 2 mają materiał gdzie indziej: golden master starego systemu to [legacy](../legacy/README.md) (slajd 2.7), a szwy i rozrywanie zależności (slajd 2.8) to scena [m7/s01](../m7/s01_breakdependencies/README.md).

## Jak pracować ze sceną

- Zestaw testów jest tu zwykłą klasą z metodą `run`, która zwraca listę niespełnionych oczekiwań (pusta lista = zielono). Dzięki temu ten sam zestaw da się uruchomić na kodzie poprawnym i na wersjach z błędem.
- `start/` to zestaw wyjściowy, w którym pracujesz. `step1/`, `step2/`, ... to gotowe zestawy po kolejnych krokach. Kod produkcyjny i wersje z błędami leżą obok, na poziomie sceny, i się nie zmieniają.
- Test sceny (`S01SuiteQualityTest`, `S02CoverageTest`) to „test testów”: zapisuje, które wersje kodu zatrzymuje każdy zestaw.
- Polecenia: `scripts/warsztat.sh test m2/s01` (testy sceny), `scripts/warsztat.sh diff m2/s01 0 1` (co zmienia krok 1), `scripts/warsztat.sh next m2/s01` (wstaw następny krok do `start`), `scripts/warsztat.sh reset m2/s01` (przywróć `start`). Windows: `scripts\warsztat`. Więcej w [spisie warsztatu](../README.md).

## Spis

| Scena | Temat | Techniki | Kroki | Test |
| --- | --- | --- | --- | --- |
| [s01_testdoubles](s01_testdoubles/README.md) | Obiekty zastępcze: stub, fake, spy i mock dla sprzedaży biletów | weryfikacja stanu zamiast weryfikacji zachowania, mock tylko dla kontraktu | 3 | `S01SuiteQualityTest` |
| [s02_coverage](s02_coverage/README.md) | Pokrycie kodu: pełne linie, pominięta gałąź i słabe asercje w regule zwrotu | pokrycie linii i gałęzi, testy mutacyjne, przypadki z granic reguł | 3 | `S02CoverageTest` |

Przewodnik prowadzącego: `src/main/resources/md/warsztat/przewodnik/02-testy-jako-siatka-bezpieczenstwa.md`. Zadania dla uczestników: `src/main/resources/md/warsztat/zadania/02-testy-jako-siatka-bezpieczenstwa.md`.

## Sugerowana kolejność

1. [legacy](../legacy/README.md): uruchom `CinemaManagerGoldenMasterTest`. To punkt odniesienia dla całego warsztatu: siatka bezpieczeństwa dla kodu, którego reguł jeszcze nie znamy.
2. [s01_testdoubles](s01_testdoubles/README.md) (~15 min): najpierw przewidź, które wersje zatrzyma zestaw startowy, potem uruchom test.
3. [s02_coverage](s02_coverage/README.md) (~12 min): po każdym kroku zapytaj, czy na tym można skończyć.
4. [m7/s01](../m7/s01_breakdependencies/README.md): co zrobić, gdy testu nie da się napisać, bo kod nie ma szwu.

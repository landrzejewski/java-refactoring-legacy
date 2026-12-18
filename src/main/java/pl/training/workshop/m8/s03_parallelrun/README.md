# Moduł 8, scena s03. Parallel Run - kalkulator cen sprawdzany w cieniu

**Technika:** Parallel Run (weryfikacja w cieniu), raport rozbieżności, jawny tryb migracji · **Slajd:** 8.1
**Kod:** `start/PriceService.java` · **Test:** `scripts/warsztat.sh test m8/s03` (albo ⌃R w IntelliJ na `S03EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/08-strategie-i-dobre-praktyki.md`, sekcja „Scena s03”

## Teoria

Testy nowej implementacji obejmują przypadki, które przewidzieli ich autorzy. Ruch produkcyjny zawiera kombinacje, których nikt nie przewidział. Weryfikacja w cieniu (Parallel Run, shadow) uruchamia na każdym żądaniu obie implementacje: wynik starej, autorytatywnej, trafia do klienta, a wynik nowej jest tylko porównywany i zapisywany w raporcie. Awaria nowej implementacji jest przechwytywana i nie może dotknąć klienta.

Raport ma pozwolić podjąć decyzję, więc zawiera dane wejściowe, oba wyniki i rodzaj zdarzenia: zgodność, rozbieżność albo awarię kandydata. Każdą rozbieżność trzeba wyjaśnić: błąd nowego kodu, nieznany błąd starego, nieznana reguła albo niedeterminizm. Sama liczba różnic nie wystarcza.

Zgodność dowodzi równoważności, a nie poprawności: jeśli obie implementacje mają ten sam błąd, raport go nie pokaże. Cień jest bezpieczny tylko dla czystych obliczeń. Co się dzieje, gdy kandydat ma efekty uboczne, pokazuje scena s04.

## Sytuacja

`start.PriceService` woła tylko `LegacyPriceCalculator` (liczy w `double`). Obok leży `CandidatePriceCalculator` (liczy w `Money`), napisany przez zespół, ale nigdy nieporównany z produkcją:

```java
public Money price(TicketQuery query) {
    return legacy.price(query);
}
```

Zostają dwie złe opcje: włączyć kandydata i zobaczyć, co się stanie, albo testować ręcznie bez końca. Kandydat ma przy tym ukryty błąd, którego jego własne testy nie złapały.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m8/s03 0 1` (0 = start).

1. **Cień z licznikiem (`step1`).** W `PriceService.price` po wyliczeniu wyniku legacy wołamy kandydata w `try/catch`. Inny wynik albo wyjątek zwiększa licznik `mismatches`. Klient dostaje wynik legacy.
   **Dlaczego:** kandydat po raz pierwszy liczy na prawdziwym ruchu, a jego awaria (np. dla 4DX) nie przerywa sprzedaży. Ale licznik mówi tylko, że coś się różni, a nie co.
2. **Raport rozbieżności (`step2`).** Powstaje `VerificationReport` z zapieczętowanym interfejsem `Verification` i rekordami `Agreement`, `Divergence`, `CandidateFailure`. Porównanie wydzielamy do metody `verify` (Extract Method), a `price` zapisuje jej wynik.
   **Dlaczego:** raport pokazuje dwie rozbieżności (3D dziecko rano: 17.20 kontra 19.20, 2D student rano: 13.75 kontra 15.00) i awarię dla 4DX. Wzorzec jest czytelny: różnice są tylko rano i tylko przy zniżce procentowej.
3. **Poprawka kandydata (`step3`).** W `CandidatePriceCalculator.price` rabat poranny odejmujemy po zniżce procentowej, od `price`, a nie od `base`. To celowa zmiana zachowania kandydata, nie refaktoryzacja.
   **Dlaczego:** rozbieżności znikają, a w raporcie zostaje tylko 4DX. Odrzucenie nieznanego formatu to świadoma decyzja (legacy wyceniało 4DX na 0.00), więc zostaje jako zaakceptowana różnica.
4. **Jawny tryb migracji (`step4`).** Wyliczenie `MigrationMode { LEGACY, SHADOW, CANDIDATE }` i `switch` w `price`. Porównanie przechodzi do metody `shadow`. Domyślny tryb to `SHADOW`.
   **Dlaczego:** wybór ścieżki jest w jednym miejscu, a trzy stany nie zmieściłyby się we fladze boolean. `LEGACY` to natychmiastowe wycofanie, dopóki stary kod istnieje.

## Na co uważać

- Brak izolacji awarii kandydata: wyjątek w cieniu zatrzymałby sprzedaż.
- Zgodność to nie poprawność: obie implementacje mogą mieć ten sam błąd.
- Cień kosztuje: drugi przebieg wydłuża odpowiedź. W produkcji stosuje się limit czasu, wywołanie asynchroniczne albo próbkowanie części żądań.
- W trybie `CANDIDATE` raport przestaje się zapełniać. Decyzję o przełączeniu podejmuje się na podstawie raportu zebranego wcześniej, z okresu, który objął reprezentatywny ruch.

## Testy

- `S03EquivalenceTest` - sześć zapytań (IMAX, 3D i 2D, rano i wieczorem, różne typy biletów) daje tę samą cenę dla klienta w start, krokach 1-3 i we wszystkich trzech trybach kroku 4.
- `S03SolutionTest` - krok 1 przeżywa awarię kandydata, ale zna tylko liczbę różnic; krok 2 pokazuje dokładne rozbieżności; krok 3 zostawia tylko awarię 4DX; w kroku 4 tryb `CANDIDATE` jest autorytatywny, odrzuca 4DX i nie zapisuje raportu.

## Efekt

Kandydat został sprawdzony na ruchu, zanim jego wynik dotarł do klienta, a raport znalazł błąd, którego nie złapały testy autorów. Przełączenie to zmiana trybu, a powrót do legacy jest możliwy, dopóki ktoś nie usunie starego kalkulatora.

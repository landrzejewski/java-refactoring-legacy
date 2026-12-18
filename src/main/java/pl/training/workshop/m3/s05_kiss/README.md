# Moduł 3, scena s05. KISS - złożoność wprowadzona kontra istotna

**Technika:** Replace Parameter with Explicit Methods, Substitute Algorithm · **Slajd:** 3.1 (Zasada KISS, Prostota a zwięzłość kodu)
**Kod:** `start/SeatCounter.java` (plan sali: `Hall.java`) · **Test:** `scripts/warsztat.sh test m3/s05` (albo ⌃R w IntelliJ na `S05EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/03-zasady-dobrego-projektowania.md`, sekcja „Scena s05”

## Teoria

KISS zaleca najprostsze rozwiązanie, które **poprawnie** spełnia aktualne wymagania. Fred Brooks dzieli złożoność na dwie części. Złożoność istotna wynika z samego problemu: tu z tego, co znaczy „wolne miejsce” i od którego rzędu zaczyna się VIP. Złożoność wprowadzona (przypadkowa) wynika z wybranego rozwiązania: refleksji, sprytnych mechanizmów, warstw, których problem nie wymaga. KISS dotyczy tej drugiej. Istotnej nie da się usunąć, można ją tylko nazwać i uporządkować.

Prosty kod to kod, który łatwo zrozumieć i zmienić, a nie kod z najmniejszą liczbą linii. Wyrażenie regularne w jednej linii jest krótsze niż pętla, ale wymaga od czytelnika więcej pracy. Pierwsza z czterech reguł prostego projektu Kenta Becka brzmi „przechodzi wszystkie testy”, więc uproszczenie, które gubi przypadek brzegowy, nie jest prostsze, tylko błędne.

## Sytuacja

`SeatCounter.summary` zwraca liczbę wolnych miejsc w całej sali i w strefie VIP. Znaki w rzędzie: `'.'` wolne, `'X'` zajęte, `'B'` zablokowane, `' '` przejście.

```java
Method rows = getClass().getDeclaredMethod(kind + "Rows", Hall.class);
@SuppressWarnings("unchecked")
Stream<String> selected = (Stream<String>) rows.invoke(this, hall);
return selected.flatMap(row -> FREE.matcher(row).results().map(m -> m.group("seat"))).count();
```

Rodzaj miejsc wybiera napis `"all"` albo `"vip"`, a refleksja skleja z niego nazwę metody. `allRows` i `vipRows` są wołane tylko refleksją, więc IDE widzi je jako nieużywane i kod musi uciszać ostrzeżenie `@SuppressWarnings("unused")`. To sygnał, że przepływ jest ukryty. Literówka w `"vip"` wybucha dopiero w czasie działania programu.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m3/s05 0 1` (0 = start).

1. **Replace Parameter with Explicit Methods (`step1`).** `free(hall, "all")` i `free(hall, "vip")` zastępują jawne metody `freeSeats` i `freeVipSeats`, a liczenie trafia do `countFree`. Znika refleksja, obsługa `ReflectiveOperationException` i wszystkie `@SuppressWarnings`.
   **Dlaczego:** literówka nie przejdzie już kompilacji, a Find Usages (⌥F7) znów pokazuje przepływ. Wyrażenie regularne na razie zostaje, żeby zmieniać jedną rzecz naraz.
2. **Substitute Algorithm (`step2`).** `freeIn` liczy wolne miejsca dwiema zwykłymi pętlami, `vipRows` zwraca fragment listy (`subList`) od pierwszego rzędu VIP, a stała `FREE` to znak `'.'`.
   **Dlaczego:** zniknęła złożoność wprowadzona (regex, strumień indeksów), a istotna została nazwana. `Math.clamp` obcina `vipFromRow` do zakresu rzędów tak samo, jak robił to filtr w starszych wersjach.

## Na co uważać

- „Prostsze, ale błędne”: na przykład liczenie wszystkiego poza `'X'` jako wolne. Zablokowane miejsce `'B'` i przejście `' '` nie są wolne, dlatego test ma rząd `". B."`.
- Mylenie KISS z najmniejszą liczbą linii. Krótszy kod nie zawsze jest prostszy.
- Granice VIP: `vipFromRow` większe niż liczba rzędów to brak strefy VIP, mniejsze niż 1 to cała sala. Bez `Math.clamp` `subList` rzuciłby wyjątek.

## Testy

- `S05EquivalenceTest` - start i oba kroki dają ten sam opis dla czterech sal: rzędy z miejscami zajętymi, zablokowanym i przejściem; sala bez rzędów VIP; cała sala VIP; pusta lista rzędów. Test pilnuje, że uproszczenie nie zgubiło przypadku brzegowego.

## Efekt

Jedna mała klasa z dwiema metodami pomocniczymi i stałą, które mówią językiem problemu. Literówka nie przejdzie kompilacji, IDE widzi cały przepływ, a reguły istotne (co jest wolnym miejscem, gdzie zaczyna się VIP) są nazwane i chronione testem.

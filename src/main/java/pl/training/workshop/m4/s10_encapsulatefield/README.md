# Moduł 4, scena s10. Encapsulate Field - status, który każdy może nadpisać

**Technika:** Encapsulate Field (Encapsulate Variable), Move Method, Remove Setting Method · **Slajd:** 4.7
**Kod:** `start/Reservation.java`, `start/BoxOffice.java` · **Test:** `scripts/warsztat.sh test m4/s10` (albo ⌃R w IntelliJ na `S10EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/04-podstawowe-refaktoryzacje.md`, sekcja „Scena s10”

## Teoria

Hermetyzacja oznacza, że dane obiektu są dostępne tylko przez jego metody. Pole publiczne łamie tę zasadę: każdy kod może wpisać dowolną wartość, więc obiekt nie pilnuje swoich reguł, sposób przechowywania danych staje się częścią interfejsu, a zmiany wartości nie da się nigdzie wykryć ani zapisać w logu.

Mechanika: dodaj akcesory, przepisz odwołania na akcesory, zmień widoczność pola na `private` (kompilator wskaże pominięte miejsca), a na końcu zastąp setter operacjami, które mówią, co się dzieje w dziedzinie (`pay`, `cancel`). Para `get` i `set` sama niczego nie chroni: klient nadal może ustawić dowolną wartość, tylko przez metodę. Ochrona zaczyna działać, gdy settera nie ma.

Dodanie walidacji do nowych operacji zmienia zachowanie: wywołanie, które dotąd się udawało, rzuca wyjątek. Dlatego robi się to osobnym krokiem, z testem opisującym nowe zachowanie i z decyzją biznesu, a nie razem z hermetyzacją.

## Sytuacja

`Reservation.status` to publiczne pole `String`. Reguły przejść pilnuje kasa, a wejście gościa kierownika po prostu przypisuje `"USED"`:

```java
public final class Reservation {
    public String status = "NEW";
}
// BoxOffice
public void pay(Reservation r) {
    if (r.status.equals("NEW")) {
        r.status = "PAID";
    }
}
public void guestEntry(Reservation r) {
    r.status = "USED";              // bez warunku: także na anulowaną rezerwację
}
```

Część zachowania jest dziwna, ale zastana: druga płatność, płatność po wygaśnięciu i wejście bez płatności są cicho ignorowane, a gość wchodzi na anulowaną rezerwację. Refaktoryzacja tego nie zmienia.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m4/s10 0 1` (0 = start).

1. **Encapsulate Field (`step1`).** Pole staje się prywatne, IDE dodaje `getStatus()` i `setStatus(...)` i przepisuje `BoxOffice` na akcesory.
   **Dlaczego:** setter przyjmuje wszystko, jak pole, więc zachowanie się nie zmienia. Zysk: każdy zapis przechodzi przez jedną metodę.
2. **Operacje domenowe zamiast settera (`step2`).** Warunek i zapis z każdej metody kasy przechodzą do `Reservation` (Extract Method, potem Move Method): `pay()`, `checkIn()`, `cancel()`, `expire()`, a zapis z `guestEntry` jako `admitGuestWithoutPayment()`. Setter znika (Safe Delete), `getStatus` zmienia nazwę na `status`.
   **Dlaczego:** `pay()` mówi więcej niż `setStatus("PAID")`, a obejście dla gościa ma uczciwą nazwę w API. Warunki są przepisane 1:1, więc zachowanie zostaje. To koniec refaktoryzacji.
3. **Niezmiennik w operacjach (`step3`). Świadoma zmiana zachowania.** Prywatna `moveTo(target, allowedFrom...)` rzuca `IllegalStateException`, gdy przejście jest niedozwolone, a gość może wejść tylko na NEW albo PAID.
   **Dlaczego osobno:** zmieniają się akceptowane operacje i wyjątki. To osobny commit z wymaganiem od biznesu i z innymi oczekiwaniami w teście. Hermetyzacja z kroków 1 i 2 sprawiła, że zmiana dotyczy jednej klasy.

## Na co uważać

- Walidacja dodana razem z getterem i setterem w jednym commicie. Nie da się wtedy odróżnić refaktoryzacji od zmiany zachowania.
- Setter zostawiony „na wszelki wypadek”. Niezmiennik da się wtedy obejść tak samo jak przez publiczne pole.
- Pole `volatile` albo chronione blokadą: semantyka pamięci nie przechodzi sama na metodę.
- Frameworki, które zapisują pole refleksją (ORM, deserializacja), omijają operacje domenowe. Jackson po dodaniu `getStatus()` może też dodać klucz do JSON.

## Testy

- `S10EquivalenceTest.encapsulationKeepsBehaviour` - `start`, `step1` i `step2` dają identyczny ślad statusów: trzy ścieżki dozwolone i cztery przypadki `ZASTANE` (płatność po wygaśnięciu, druga płatność, wejście bez płatności, gość na anulowaną rezerwację).
- `S10EquivalenceTest.step3RejectsIllegalTransitions` - osobne oczekiwania dla `step3`: ścieżki dozwolone bez zmian, a przypadki `ZASTANE` kończą się `BLAD`.
- `S10EquivalenceTest.startFieldIsPublicFromStep1ItIsNot` - w `start` pole jest publiczne, od `step1` już nie.

## Efekt

Po `step2` pole jest prywatne, nie ma settera, kasa nie zna żadnego statusu, a zachowanie jest identyczne. `step3` to zatwierdzona zmiana kontraktu, którą test opisuje osobno. Kolejność ma znaczenie: najpierw hermetyzacja bez zmiany zachowania, potem reguła. Następnym naturalnym krokiem byłoby zastąpienie napisów typem wyliczeniowym (moduł 6).

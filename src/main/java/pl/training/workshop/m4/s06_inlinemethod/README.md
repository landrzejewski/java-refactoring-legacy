# Moduł 4, scena s06. Inline Method i nadpisanie w podklasie

**Technika:** Inline Method (Inline Function) · **Slajd:** 4.3
**Kod:** `start/TicketPricing.java`, `start/OnlineTicketPricing.java` · **Test:** `scripts/warsztat.sh test m4/s06` (albo ⌃R w IntelliJ na `S06EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/04-podstawowe-refaktoryzacje.md`, sekcja „Scena s06”

## Teoria

Inline Method (⌥⌘N) zastępuje wywołania metody jej treścią, a samą metodę usuwa. Stosuje się go, gdy treść jest równie czytelna jak nazwa, więc pośrednik nic nie wnosi, albo gdy metody podzielono źle i łatwiej je skleić, a potem wydzielić na nowo.

Najbezpieczniejszy przypadek to metoda prywatna z jednym wywołaniem. Najgroźniejszy to metoda nadpisywana w podklasie. Takie wywołanie jest polimorficzne: wersję wybiera klasa obiektu w czasie działania. Wklejenie treści z klasy bazowej usuwa ten wybór, a podklasa dalej się kompiluje, z poprawnym `@Override`, tylko nikt już jej metody nie woła. Podobnie znikają cechy należące do samej metody: blokada `synchronized` i transakcja z proxy (`@Transactional`).

Długość nie przesądza. Metoda z jedną linią, ale z nazwą reguły dziedziny (`qualifiesForGroupDiscount`), zostaje, bo nazwa jest jedynym miejscem, w którym reguła ma nazwę.

## Sytuacja

`TicketPricing` ma trzy małe metody, które „wyglądają na trywialne”:

```java
public BigDecimal total(Ticket ticket) {
    return addFee(price(ticket));
}
protected BigDecimal bookingFee() {           // kasa: 0.00
    return new BigDecimal("0.00");
}
private BigDecimal base(Ticket ticket) {
    return basePrice(ticket.format());
}
private BigDecimal addFee(BigDecimal price) {
    return price.add(bookingFee());
}
```

`OnlineTicketPricing extends TicketPricing` nadpisuje `bookingFee()` i zwraca 2.00. Żeby zobaczyć, co liczy `total`, trzeba przeskoczyć przez dwa pośredniki. Ale nie każdy z trzech da się bezpiecznie wkleić.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m4/s06 0 1` (0 = start).

1. **Inline Method dla `base` (`step1`).** `price` woła od razu `basePrice(ticket.format())`, a `base` znika („Inline all and remove the method”).
   **Dlaczego:** metoda prywatna, jedno wywołanie, żadnej podklasy, która mogłaby ją nadpisać, a nazwa nie dodawała nic do `basePrice`.
2. **Inline Method dla `addFee` (`step2`).** `total` zwraca `price(ticket).add(bookingFee())`, a `addFee` znika. `bookingFee()` zostaje wywołaniem.
   **Dlaczego:** wklejamy treść `addFee`, a w niej jest wywołanie haka, więc podklasa nadal decyduje o opłacie. Samego `bookingFee` nie wklejamy: IntelliJ ostrzeże, że metoda jest nadpisywana, a ręczne wklejenie dałoby `price(ticket).add(new BigDecimal("0.00"))` i internet bez opłaty.

## Na co uważać

- Inline metody nadpisywanej albo implementującej interfejs usuwa dynamiczną dyspozycję. Test klasy bazowej tego nie wykryje, jeśli nie uruchamia podklas.
- Inline metody `synchronized` usuwa blokadę, a metody wywoływanej przez proxy (`@Transactional`, `@PreAuthorize`) usuwa transakcję albo autoryzację.
- Parametr użyty w treści kilka razy, a w wywołaniu wyrażenie z efektem ubocznym: po wklejeniu wyrażenie policzy się kilka razy. IDE wprowadza wtedy zmienną, ręczne wklejanie nie.
- Metoda publiczna może mieć klientów poza projektem. Wkleja się ją u klientów, których kod się kontroluje, a samą metodę zostawia.

## Testy

- `S06EquivalenceTest` - te same kwoty po każdym kroku w dwóch grupach: kasa (`TicketPricing`) i internet (`OnlineTicketPricing`), dla IMAX wieczorem, 3D rano i 2D o 12:00. Grupa internetowa to ta, która łapie wklejenie haka.
- `S06InlineOverriddenMethodTrapTest` - kopia `step2` po naiwnym wklejeniu treści `bookingFee()`: podklasa z poprawnym `@Override` liczy 40.00 zamiast 42.00.

## Efekt

W `step2` nie ma pośredników: `total` wprost pokazuje „cena plus opłata”, a `bookingFee()` zostaje hakiem dla podklas. Zachowanie podklasy jest częścią kontraktu klasy bazowej i test sprawdza oba warianty.

# Moduł 4, scena s05. Inline Variable - liczba i moment ewaluacji

**Technika:** Inline Variable, Rename (jako ruch przygotowawczy) · **Slajd:** 4.3
**Kod:** `start/TicketIssuer.java` · **Test:** `scripts/warsztat.sh test m4/s05` (albo ⌃R w IntelliJ na `S05EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/04-podstawowe-refaktoryzacje.md`, sekcja „Scena s05”

## Teoria

Inline Variable (⌥⌘N) to odwrotność Extract Variable: każde użycie zmiennej zastępuje się jej wyrażeniem, a deklarację usuwa. Stosuje się go, gdy nazwa nie mówi więcej niż wyrażenie (`boolean paid = order.isPaid(); return paid;`) albo gdy zmienna przeszkadza w kolejnym ruchu.

Zmienna zapamiętuje wynik z chwili przypisania. Po wklejeniu wyrażenie liczy się w każdym miejscu użycia, w innych momentach. Jeśli wyrażenie ma efekt uboczny (generuje numer, czyta z kolejki), czyta czas albo odpytuje bazę, dwa użycia to dwa numery, dwie chwile albo dwa zapytania.

Jest też druga, mniej oczywista pułapka: jawny typ zmiennej jest typem docelowym. `double price = basePrice(format)` zamienia `int` na `double`, zanim wartość trafi do metody przeciążonej dla `int` i `double`. Po wklejeniu kompilator dostaje `int` i wybiera inne przeciążenie. Kod się kompiluje i działa, tylko inaczej.

Mechanika ze slajdu: sprawdź, czy wyrażenie jest czyste i daje zawsze to samo, oznacz zmienną jako `final`, podmieniaj użycia po jednym z testem, usuń deklarację.

## Sytuacja

`TicketIssuer.issue` ma sześć zmiennych lokalnych, które wyglądają na zbędne:

```java
int number = nextNumber();           // zmienia stan: lastNumber++
Instant issuedAt = clock.instant();  // czyta zegar
String code = screeningCode + "-" + number;
double price = basePrice(format);    // basePrice zwraca int
String label = "Bilet " + code + ", cena " + money(price) + ", oplata " + money(ONLINE_FEE_GROSZE);
Instant holdUntil = issuedAt.plus(HOLD);
return new Ticket(code, label, issuedAt, holdUntil);
```

`money(double zloty)` i `money(int grosze)` mają tę samą nazwę i różne jednostki. Naiwne wklejenie wszystkiego daje bilet z kodem `D1-1` i etykietą `D1-2`, rezerwację o sekundę za długą i cenę `0.40` zamiast `40.00`.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m4/s05 0 1` (0 = start).

1. **Inline Variable dla `label` (`step1`).** Wyrażenie etykiety trafia wprost do konstruktora `Ticket`.
   **Dlaczego:** wyrażenie jest czyste i użyte raz, a parametr rekordu i tak nazywa się `label`. To podręcznikowo bezpieczny przypadek.
2. **Inline Variable dla `holdUntil` (`step2`).** `issuedAt.plus(HOLD)` trafia do wywołania konstruktora.
   **Dlaczego:** wyrażenie czyta zmienną `issuedAt`, a nie zegar, więc chwila jest ta sama. `issuedAt` zostaje, bo jest użyte dwa razy i każde wklejenie oznaczałoby nowy odczyt zegara.
3. **Rename przeciążenia, potem Inline Variable dla `price` (`step3`).** Najpierw `money(int)` dostaje nazwę `moneyFromGrosze`, test. Potem wklejamy `price`: zostaje jedna metoda `money(double)`, więc `int` jest rozszerzany do `double` tak jak wcześniej w zmiennej.
   **Dlaczego:** bez ruchu przygotowawczego wklejenie zmieniłoby wybór przeciążenia. `number`, `issuedAt` i `code` zostają, a przy pierwszych dwóch jest komentarz z powodem.

## Na co uważać

- Zmienna z wyrażeniem z efektem ubocznym (`nextSequence()`, `iterator.next()`, `queue.poll()`) albo z odczytem czasu. Wklejenie zmienia liczbę i moment obliczeń, a test z `Clock.fixed` tego nie zauważy. Dlatego test tej sceny używa zegara, który tyka przy każdym odczycie.
- `number` jest użyte tylko raz, więc samo jego wklejenie nie szkodzi. Szkodzi dopiero razem z wklejeniem `code`, które jest użyte dwa razy. Pułapki potrafią się składać.
- Zmienna o jawnym typie (`double`, `long`, `Integer`) może wybierać przeciążenie albo dodawać rozpakowanie. IntelliJ przy wklejaniu zwykle dopisuje wtedy rzutowanie, ale ręczne wklejenie i późniejsze „sprzątanie” rzutowania tego nie zrobią.

## Testy

- `S05EquivalenceTest` - dwa scenariusze wystawiania biletów dla start i trzech kroków. Zegar `TickingClock` przesuwa się o sekundę przy każdym odczycie, więc test sprawdza numery, etykiety i dokładne chwile `issuedAt` i `holdUntil`.
- `S05InlineTrapTest` - kopia start po trzech naiwnych wklejeniach: dwa numery na jednym bilecie, rezerwacja dłuższa o sekundę i cena 40 zł wydrukowana jako `0.40`. Dokumentuje, dlaczego bezpieczne kroki wyglądają tak, a nie inaczej.

## Efekt

W `step3` zostały trzy zmienne, każda z powodem: `number` i `issuedAt` chronią pojedyncze obliczenie, a `code` nazywa pojęcie użyte dwa razy. Zniknęły zmienne, które nic nie dodawały, a dwie metody z różnymi jednostkami mają różne nazwy.

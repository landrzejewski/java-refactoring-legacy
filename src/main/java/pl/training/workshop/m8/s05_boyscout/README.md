# Moduł 8, scena s05. Boy Scout Rule - mała poprawa i jej nadużycie

**Technika:** Boy Scout Rule (Rename, Extract Method, metoda biblioteczna zamiast pętli) · **Slajd:** 8.2
**Kod:** `start/TicketPrinter.java` · **Test:** `scripts/warsztat.sh test m8/s05` (albo ⌃R w IntelliJ na `S05SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/08-strategie-i-dobre-praktyki.md`, sekcja „Scena s05”

## Teoria

Zasada harcerza (Boy Scout Rule, Robert C. Martin): kod, który zmieniasz w ramach zadania, zostaw w nieco lepszym stanie, niż go zastałeś. Dług techniczny kosztuje tylko tam, gdzie kod jest czytany i zmieniany, więc porządki przy okazji zadań trafiają same tam, gdzie przynoszą największą korzyść.

Zasada ma wyraźne granice. Obejmuje tylko kod bieżącego zadania, tylko zmiany, które nie zmieniają zachowania, i tylko zakres na tyle mały, żeby nie utrudnić przeglądu właściwej zmiany. Zmiana nazwy, wydzielenie metody czy zastąpienie ręcznej pętli metodą biblioteczną o identycznym działaniu mieszczą się w niej. Zmiana reguły biznesowej, formatu wydruku albo publicznego interfejsu wymaga osobnego zadania.

Najczęstsze nadużycie to zmiana, która wygląda na porządki, a zmienia zachowanie, na przykład posortowanie listy na wydruku albo ujednolicenie wielkości liter. Dla użytkownika to zmiana funkcji, a w historii widnieje jako sprzątanie.

## Sytuacja

`start.TicketPrinter.print` trzeba i tak otworzyć, bo w sprincie dochodzi linia "Sala". Metoda ma nazwy `t`, `s`, `d`, `x`, konkatenację w jednej zmiennej i ręczne sklejanie listy miejsc:

```java
String x = "";
for (int i = 0; i < t.seats().size(); i++) {
    if (i > 0) {
        x = x + ", ";
    }
    x = x + t.seats().get(i);
}
```

Kusi, żeby "posprzątać wszystko", także to, co wygląda na drobiazg: kolejność miejsc, wielkość liter w e-mailu, linię "Tel: -".

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m8/s05 0 1` (0 = start).

1. **Antyprzykład "skoro już tu jestem" (`step1`).** Obok dobrych ruchów (nazwy, `StringBuilder`, `String.join`) przemycono trzy zmiany zachowania: sortowanie miejsc, e-mail małymi literami i pominięcie linii "Tel" bez telefonu. Kwotę formatuje dodatkowo `Money`. Tego kroku nie wykonuj ręcznie, tylko wczytaj go: `scripts/warsztat.sh jump m8/s05 1`.
   **Dlaczego:** test równoważności robi się czerwony w trzech przypadkach (m.in. `A9, A10` zamienia się w `A10, A9`, bo sortowanie jest tekstowe). Każda z tych zmian może być dobrym pomysłem, ale to decyzje biznesowe. Cofamy: `scripts/warsztat.sh reset m8/s05`.
2. **Poprawna, mała poprawa (`step2`, wychodzi ze start).** Rename `t` na `ticket`, `String.join(", ", ticket.seats())` zamiast pętli, jeden łańcuch `StringBuilder.append(...)` zamiast konkatenacji i Extract Method `phoneLine(ticket)`.
   **Dlaczego:** tylko dotykana metoda, bez zmiany kontraktu, diff do przejrzenia w minutę. Test równoważności jest zielony. Nowa linia "Sala" to osobny commit.

## Na co uważać

- Zmiana zachowania pod etykietą refaktoryzacji to najgroźniejsza forma "porządków", bo recenzent jej nie szuka.
- Masowe formatowanie całego pliku razem z poprawką: recenzent nie znajdzie zmiany merytorycznej.
- "Sprzątanie" cudzego modułu bez uzgodnienia.
- Po `jump m8/s05 1` w `start` leży antyprzykład, więc testy `S05SolutionTest` porównujące start z krokiem 1 też zmienią wynik. Po pokazie zrób `reset`.

## Testy

- `S05EquivalenceTest` - start i krok 2 drukują identyczny bilet dla czterech przypadków: zwykły bilet, miejsca w rzędach 9 i 10, brak telefonu, e-mail z wielkimi literami. Krok 1 celowo nie jest wariantem tego testu.
- `S05SolutionTest` - test różnicowy pokazuje, że antyprzykład zmienia dokładnie trzy przypadki i sortuje miejsca tekstowo, a krok 2 nie zmienia niczego, co widzi klient.

## Efekt

Metoda ma czytelne nazwy, `String.join`, `StringBuilder` i `phoneLine`, a wydruk jest identyczny. Sortowanie miejsc czy małe litery w e-mailu mogą wejść później, ale jako osobny, opisany commit ze zmianą zachowania i nowym testem.

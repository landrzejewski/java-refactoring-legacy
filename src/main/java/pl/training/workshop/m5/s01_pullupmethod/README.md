# Moduł 5, scena s01. Pull Up Method - najpierw ujednolicić ciała

**Technika:** Pull Up Method · **Slajd:** 5.1
**Kod:** `start/Ticket.java`, `start/StandardTicket.java`, `start/StudentTicket.java`, `start/VipTicket.java` · **Test:** `scripts/warsztat.sh test m5/s01` (albo ⌃R w IntelliJ na `S01EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s01”

## Teoria

Pull Up Method przenosi metodę z podklas do klasy bazowej. Robimy to, gdy kilka podklas ma metodę o tym samym działaniu: każda zmiana reguły wymaga wtedy zmiany wszystkich kopii, a pominięcie jednej sprawia, że warianty zaczynają się różnić. Po przeniesieniu klient może wywołać metodę na typie bazowym, bez znajomości podklas.

Metoda trafia na najniższy poziom, na którym jest prawdziwa dla wszystkich potomków. Porównujemy kontrakty, a nie tekst. Identyczne ciało nie gwarantuje tego samego zachowania (np. gdy korzysta z różnych pól), a różny tekst może robić dokładnie to samo. IDE przeniesie tylko metody o identycznych ciałach, więc często pierwszym krokiem jest ujednolicenie.

Jeśli wspólna metoda korzysta z czegoś, czego baza nie zna, baza musi to najpierw zadeklarować, zwykle jako metodę abstrakcyjną. Ceną jest decyzja, czy wspólna metoda może być nadpisywana: `final` chroni format, ale utrudnia wyjątki.

## Sytuacja

Trzy bilety (`StandardTicket`, `StudentTicket`, `VipTicket`) dziedziczą po `Ticket`, ale każdy ma własne `label()`. Wynik jest ten sam ("tytuł: cena"), a zapis różny:

```java
return title() + ": " + price();                                  // StandardTicket
return String.format("%s: %s", title(), price());                 // StudentTicket
return new StringBuilder(title()).append(": ").append(price()).toString(); // VipTicket
```

`label()` woła `price()`, którego `Ticket` nie deklaruje. Klient `BoxOffice` musi wołać `label()` osobno w każdej gałęzi `switch`, bo typ bazowy go nie ma. Zmiana formatu etykiety to trzy pliki do poprawy.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s01 0 1` (0 = start).

1. **Ujednolicenie ciał (`step1`).** W `StudentTicket` i `VipTicket` ciało `label()` zamieniamy na `title() + ": " + price()`, jak w `StandardTicket`.
   **Dlaczego:** Pull Up wymaga identycznych ciał. `%s`, `append` i `+` zamieniają `Money` na tekst tym samym `toString()`, więc wynik się nie zmienia, a test równoważności to potwierdza.
2. **Pull Up `price()` jako metoda abstrakcyjna (`step2`).** `Ticket` dostaje `public abstract Money price()`, a podklasy `@Override` nad `price()`.
   **Dlaczego:** ciała `price()` są różne, więc do bazy idzie tylko deklaracja. To punkt rozszerzenia, bez którego wspólne `label()` nie skompiluje się w bazie.
3. **Pull Up `label()` i klient na typie bazowym (`step3`).** `label()` przenosimy do `Ticket` jako `final`, kopie w podklasach znikają. `BoxOffice` tylko wybiera bilet w `switch`, a `label()` woła raz na zmiennej typu `Ticket`.
   **Dlaczego:** metoda jest teraz w jednym miejscu, a podklasy zawierają tylko regułę ceny. `final` sprawia, że podklasa z własnym `label()` się nie skompiluje, zamiast po cichu zmienić format.

## Na co uważać

- Ta sama sygnatura nie oznacza tego samego kontraktu. Gdyby `label()` jednego biletu dodawało walutę, Pull Up zmieniłby jego wynik.
- Metoda korzystająca z pola dostępnego tylko w jednej podklasie skusi IDE do pola `protected` w bazie "na zapas". To zły znak, a nie rozwiązanie.
- Po Pull Up refleksja widzi inny typ deklarujący: `StudentTicket.class.getDeclaredMethod("label")` przestaje działać (więcej w scenie s15).
- `final` na wspólnej metodzie to decyzja projektowa. Jeśli pojawi się bilet z innym formatem etykiety, trzeba świadomie zmienić kontrakt bazy.

## Testy

- `S01EquivalenceTest` - etykiety biletu normalnego, studenckiego (-25%) i VIP (+10.00) są identyczne w start i każdym kroku.
- `S01SolutionTest` - przed ostatnim krokiem każda podklasa deklaruje `label()`; w rozwiązaniu `label()` jest zadeklarowane tylko w `Ticket` i jest `final`, `price()` jest abstrakcyjne, a etykietę da się pobrać przez typ bazowy.

## Efekt

`Ticket` ma abstrakcyjne `price()` i finalne `label()`. Podklasy różnią się tylko regułą ceny, a `BoxOffice` tworzy bilet w jednym miejscu i dalej pracuje na typie bazowym. Zmiana formatu etykiety to jedna linia.

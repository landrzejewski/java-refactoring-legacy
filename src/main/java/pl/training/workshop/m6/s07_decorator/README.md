# Moduł 6, scena s07. Move Embellishment to Decorator - dodatki do biletu

**Technika:** Extract Interface, Move Embellishment to Decorator (Kerievsky) · **Slajd:** 6.6
**Kod:** `start/Ticket.java`, `start/TicketAssembler.java` · **Test:** `scripts/warsztat.sh test m6/s07` (albo ⌃R w IntelliJ na `S07EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s07”

## Teoria

Dodatek (embellishment) to opcjonalne zachowanie, które uzupełnia podstawową operację klasy, ale nie należy do jej istoty. Dopłata za miejsce VIP, okulary 3D czy ubezpieczenie nie zmieniają tego, czym jest bilet. Zapisane jako flagi w klasie biletu sprawiają, że klasa rośnie z każdym dodatkiem, a te same warunki powtarzają się w każdej metodzie, na którą dodatek wpływa.

Dekorator (Decorator) przenosi dodatek do osobnego obiektu o tym samym interfejsie co rdzeń. Role: **Komponent** to wspólny interfejs (`PricedTicket`), **Komponent konkretny** to rdzeń (`Ticket`), a **Dekorator** trzyma referencję do owijanego obiektu, przekazuje mu wywołanie i dokłada swoją część (`VipSeat`, `Glasses3D`, `Insurance`). Klient nie odróżnia biletu udekorowanego od zwykłego, a dekoratory można zagnieżdżać w dowolnej liczbie.

Cena wzorca: kolejność warstw jest zachowaniem (tu decyduje o opisie), więc łańcuch składa się w jednym miejscu. Dekorator jest innym obiektem niż rdzeń, więc `instanceof`, `getClass()` i `equals` dają inne wyniki niż przed zmianą. Przy jednym, dwóch stałych dodatkach flaga i `if` są prostsze. Dodatek, który musi zmienić środek algorytmu, a nie tylko dołożyć coś przed lub po, nie nadaje się na dekorator (to raczej Strategia).

## Sytuacja

`Ticket` ma flagi `vip`, `glasses`, `insurance` i dla każdej z nich warunek w `price()` oraz człon w `description()`:

```java
return title + " " + format
        + (vip ? " +VIP" : "")
        + (glasses ? " +okulary 3D" : "")
        + (insurance ? " +ubezpieczenie" : "");
```

Nowy dodatek to nowe pole, nowy warunek w cenie i nowy człon w opisie. Kolejność dodatków w opisie (VIP, okulary, ubezpieczenie) jest zaszyta w kolejności warunków i łatwo ją zmienić przypadkiem. Reguła „okulary tylko dla 3D i tylko bez własnych” siedzi w konstruktorze rdzenia.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s07 0 1` (0 = start).

1. **Extract Interface (`step1`).** Nowy interfejs `PricedTicket` z `price()` i `description()`. `Ticket` go implementuje (ciało bez zmian), a `TicketAssembler.assemble` zwraca `PricedTicket`.
   **Dlaczego:** dekorator i rdzeń muszą mieć ten sam kontrakt. Interfejs zawiera tylko metody, na które wpływają dodatki. Zachowanie na pewno się nie zmienia, bo zmienia się tylko deklaracja typu.
2. **Pierwszy dodatek jako dekorator (`step2`).** Nowy rekord `Insurance(PricedTicket inner)`: cena `inner.price() + 4.00`, opis `inner.description() + " +ubezpieczenie"`. Z `Ticket` znika flaga `insurance` i jej warunki, a assembler owija rdzeń, gdy `order.insurance()`.
   **Dlaczego:** dekorator dopisuje się na końcu opisu. Ubezpieczenie jest w opisie ostatnie, więc opis się nie zmienia. Gdybyśmy zaczęli od VIP, opis brzmiałby „... +okulary 3D +VIP” i test „wszystkie dodatki” od razu by to złapał.
3. **Pozostałe dodatki, czysty rdzeń (`step3`).** Nowe dekoratory `VipSeat` (+10.00) i `Glasses3D` (+3.00). `Ticket` staje się rekordem `Ticket(title, format, base)` bez flag. Assembler składa łańcuch w kolejności rdzeń, VIP, okulary, ubezpieczenie, a decyzja „czy okulary potrzebne” przechodzi do assemblera.
   **Dlaczego:** rdzeń ma tylko to, co każdy bilet. Nowy dodatek to nowa klasa i jedna linia w assemblerze, bez zmian w `Ticket`.

## Na co uważać

- Kolejność owijania to kontrakt. Tu zmienia tylko opis, bo dodatki są kwotowe. Przy dodatku procentowym zmieniałaby też cenę.
- `ticket instanceof VipSeat` daje `false`, gdy VIP jest owinięty ubezpieczeniem. Kto pyta o typ, potrzebuje jawnego API (np. listy cech biletu).
- Nie deleguj `equals` ślepo do `inner`: `core.equals(vip)` i `vip.equals(core)` dadzą wtedy różne wyniki (złamana symetria).
- Dekorator z efektem ubocznym (np. audyt) może przesłonić wyjątek z rdzenia.
- Krok 3 przenosi dwa dodatki naraz. Na żywo można zrobić to osobno, za każdym razem uruchamiając test.

## Testy

- `S07EquivalenceTest` - opis i cena dla pięciu zamówień (bez dodatków, 3D z okularami kina, 3D z własnymi okularami, wszystkie dodatki, IMAX z VIP i ubezpieczeniem) są takie same w `start` i wszystkich krokach. Przypadek „wszystkie dodatki” pilnuje kolejności w opisie.
- `S07SolutionTest` - granice przezroczystości dekoratora w kroku 3: `instanceof` widzi tylko zewnętrzną warstwę, udekorowany bilet nie jest `equals` rdzeniowi, a zamiana kolejności dekoratorów zmienia opis, ale nie cenę.

## Efekt

Rdzeń biletu nie ma flag, trzy dodatki są osobnymi klasami o tym samym kontrakcie, a łańcuch powstaje w jednym miejscu (`TicketAssembler`). Nowy dodatek, np. „przekąska w cenie”, to nowa klasa i jedna linia w assemblerze. Zostaje otwarte pytanie z przewodnika: jak wydrukować „Miejsce VIP” na bilecie bez `instanceof`.

# Moduł 9. Od monolitu spaghetti do modularnego monolitu - warsztat CineLegacy: zadania

Pracujesz w pakiecie `start` danej sceny. Po każdym ruchu uruchom test sceny. Test równoważności musi pozostać zielony. Testy opisujące stan wyjściowy mogą zmienić wynik, gdy naprawisz strukturę, i wtedy jest to oznaka postępu. Nie zaglądaj do katalogów `stepN` przed końcem zadania. Powrót do stanu wyjściowego: `scripts/warsztat.sh reset m9/sNN`.

## Scena s01. Pakiety według modułów zamiast warstw technicznych

**Pakiet:** `pl.training.workshop.m9.s01_packagebymodule.start` · **Test:** `scripts/warsztat.sh test m9/s01`

**Zasada:** Pakiet powinien grupować to, co zmienia się razem, i ukrywać swoje wnętrze.

**Zadanie:**
1. Podziel klasy z pakietów `model`, `repository` i `service` na moduły `repertoire`, `sales` i `loyalty`.
2. Nadaj każdemu modułowi jedną publiczną klasę wejściową i przenieś do niej reguły, których jest właścicielem.
3. Odbierz słowo `public` wszystkim klasom, których inne moduły nie potrzebują.

**Podpowiedź:** po przeniesieniu klas przeczytaj importy w module `sales`. Każdy import cudzego repozytorium to brakująca operacja w API sąsiada.

**Gotowe, gdy:** test równoważności jest zielony, a `sales` importuje z innych modułów tylko ich publiczne API.

## Scena s02. Jedna baza danych, jeden właściciel tabeli

**Pakiet:** `pl.training.workshop.m9.s02_tableownership.start` · **Test:** `scripts/warsztat.sh test m9/s02`

**Zasada:** Tabelę zmienia i zna dokładnie jeden moduł. Pozostałe proszą go o operację albo czytają dane, które opublikował.

**Zadanie:**
1. Narysuj tabelę: który moduł czyta, a który zmienia `bookings` i `loyalty_points`.
2. Doprowadź do tego, żeby każdą tabelę zmieniał tylko jeden moduł.
3. Zrób to samo z odczytem.
4. Zaproponuj mechanizm, który zatrzyma użycie cudzej tabeli.

**Podpowiedź:** zdecyduj najpierw, kto odpowiada za status rezerwacji, gdy klient płaci punktami. Uważaj, żeby nie powstał cykl między modułami.

**Gotowe, gdy:** test równoważności jest zielony, a nazwa każdej tabeli występuje w kodzie tylko jednego modułu.

## Scena s03. Konteksty ograniczone - trzy znaczenia słowa „seans”

**Pakiet:** `pl.training.workshop.m9.s03_boundedcontexts.start` · **Test:** `scripts/warsztat.sh test m9/s03`

**Zasada:** To samo słowo w innym kontekście może znaczyć co innego i zasługuje wtedy na osobny model. Na granicy modele tłumaczymy, a nie współdzielimy.

**Zadanie:**
1. Wypisz, co znaczy `special` dla repertuaru, sprzedaży i rozliczeń.
2. Wprowadź osobny model dla sprzedaży i osobny dla rozliczeń, razem z ich regułami.
3. Usuń wspólną klasę `Screening`.
4. Wybierz właściciela tabeli `screenings` i zaprojektuj rekord, który publikuje on dla innych.

**Podpowiedź:** nazwij pola tak, jak mówi o nich dany dział. W rozliczeniach nikt nie mówi o sali ani o miejscach VIP.

**Gotowe, gdy:** test równoważności jest zielony, a kształt cudzych danych zna w każdym module tylko jedna klasa tłumacząca.

## Scena s04. Agregat i granica transakcji - miejsce sprzedane raz

**Pakiet:** `pl.training.workshop.m9.s04_aggregate.start` · **Test:** `scripts/warsztat.sh test m9/s04`

**Zasada:** Agregat to grupa danych, która musi być spójna po każdej operacji. Zmienia się ją tylko przez korzeń, jedną transakcją na raz.

**Zadanie:**
1. Znajdź wszystkie miejsca, które pilnują reguł o miejscach, i zbierz je w `Screening`.
2. Rozetnij cykl `Screening` i `Reservation`: niech rezerwacja zna tylko identyfikator seansu.
3. Zabezpiecz zapis przed dwiema osobami, które równocześnie wybrały to samo miejsce.

**Podpowiedź:** najpierw sprawdź wszystkie reguły, potem zmieniaj dane. Przy równoczesnej zmianie pomoże numer wersji.

**Gotowe, gdy:** test równoważności jest zielony, klasa `Screening` nie oddaje modyfikowalnych kolekcji, a drugi zapis starej wersji jest odrzucany.

## Scena s05. Zdarzenia domenowe i skrzynka nadawcza

**Pakiet:** `pl.training.workshop.m9.s05_domainevents.start` · **Test:** `scripts/warsztat.sh test m9/s05`

**Zasada:** Zdarzenie domenowe to fakt nazwany językiem nadawcy. Nadawca nie wie, kto go słucha, a odbiorca musi znosić powtórzenia.

**Zadanie:**
1. Usuń cykl między `sales` i `loyalty`, wprowadzając zdarzenie `TicketsPaid`.
2. Sprawdź, co dzieje się z kartą i statusem rezerwacji, gdy program lojalnościowy nie działa.
3. Oddziel skutki w czasie: zapisz zdarzenie razem ze zmianą statusu i dostarcz je później.
4. Uodpornij odbiorców na dwukrotne dostarczenie tego samego zdarzenia.

**Podpowiedź:** zdarzenie powinno zawierać wszystko, czego potrzebują odbiorcy. Krok 3 zmienia zachowanie, więc zapisz, kto powinien go zaakceptować.

**Gotowe, gdy:** po dostarczeniu zdarzeń stan końcowy jest taki jak w `start`, awaria programu lojalnościowego nie przerywa płatności, a powtórzone zdarzenie nie dodaje punktów.

## Scena s06. Kampania: CineLegacy jako modularny monolit

**Pakiet:** `pl.training.workshop.m9.s06_modularmonolith.start` · **Test:** `scripts/warsztat.sh test m9/s06`

**Zasada:** System dzielimy według obszarów biznesu i własności danych, w kolejności: pakiety, dane, komunikacja, ochrona granic.

**Zadanie:**
1. Przypisz każdą linię metody `cancel` do jednego z modułów: repertuar, sprzedaż, płatności, lojalność, powiadomienia.
2. Przenieś klasy i metody do modułów. `CinemaManager` zostaw jako fasadę.
3. Daj właściciela każdej mapie z `LegacyDb` i usuń tę klasę.
4. Usuń cykl między sprzedażą a powiadomieniami.
5. Zapisz dozwolone zależności w teście architektury.

**Podpowiedź:** to zadanie na dłużej niż jedną sesję. Wybierz jeden moduł, najlepiej lojalność, i przeprowadź go przez wszystkie kroki, zanim zajmiesz się następnym.

**Gotowe, gdy:** golden master jest zielony po każdym kroku, a mapa modułów nie ma wspólnych tabel ani cykli.

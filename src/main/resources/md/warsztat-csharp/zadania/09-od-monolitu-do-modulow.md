# Moduł 9. Od monolitu spaghetti do modularnego monolitu - warsztat CineLegacy (C#): zadania

Pracujesz w katalogu (namespace) `Start` danej sceny. Po każdym ruchu uruchom test sceny. Test równoważności musi pozostać zielony. Testy opisujące stan wyjściowy mogą zmienić wynik, gdy naprawisz strukturę, i wtedy jest to oznaka postępu. Nie zaglądaj do katalogów `StepN` przed końcem zadania. Powrót do stanu wyjściowego: `scripts/warsztat.sh --lang cs reset m9/sNN`.

Kod leży w `csharp/src/Training.Workshop/M9/SNN.../Start`, testy w `csharp/tests/Training.Workshop.Tests/M9/SNN.../`. Klas wejściowych modułów nie nazywaj tak samo jak ich przestrzeni nazw: typ `Sales` w przestrzeni `Sales` użyty w `CinemaApp` daje błąd CS0118, dlatego rozwiązania używają nazw `SalesModule` czy `LoyaltyModule`. Mapę swojego rozwiązania zobaczysz, gdy w teście architektury sceny podasz narzędziu `ModuleMap` katalog `Start`.

## Scena s01. Pakiety według modułów zamiast warstw technicznych

**Namespace:** `Training.Workshop.M9.S01PackageByModule.Start` · **Test:** `scripts/warsztat.sh --lang cs test m9/s01`

**Zasada:** Przestrzeń nazw (pakiet) powinna grupować to, co zmienia się razem, i ukrywać swoje wnętrze.

**Zadanie:**
1. Podziel klasy z przestrzeni nazw `Model`, `Repository` i `Service` na moduły `Repertoire`, `Sales` i `Loyalty`.
2. Nadaj każdemu modułowi jedną publiczną klasę wejściową i przenieś do niej reguły, których jest właścicielem.
3. Przenieś do podprzestrzeni `Internal` i oznacz jako `internal` wszystkie klasy, których inne moduły nie potrzebują. Sprawdź je metodą `ModuleMap.InternalLeaks`, bo kompilator nie rozdzieli modułów w jednym projekcie.

**Podpowiedź:** po przeniesieniu klas przeczytaj dyrektywy `using` i pola w module `Sales`. Każde użycie cudzego repozytorium to brakująca operacja w API sąsiada.

**Gotowe, gdy:** test równoważności jest zielony, a `Sales` używa z innych modułów tylko ich publicznego API i lista `InternalLeaks` jest pusta.

## Scena s02. Jedna baza danych, jeden właściciel tabeli

**Namespace:** `Training.Workshop.M9.S02TableOwnership.Start` · **Test:** `scripts/warsztat.sh --lang cs test m9/s02`

**Zasada:** Tabelę zmienia i zna dokładnie jeden moduł. Pozostałe proszą go o operację albo czytają dane, które opublikował.

**Zadanie:**
1. Narysuj tabelę: który moduł czyta, a który zmienia `bookings` i `loyalty_points`.
2. Doprowadź do tego, żeby każdą tabelę zmieniał tylko jeden moduł.
3. Zrób to samo z odczytem.
4. Zaproponuj mechanizm, który zatrzyma użycie cudzej tabeli.

**Podpowiedź:** zdecyduj najpierw, kto odpowiada za status rezerwacji, gdy klient płaci punktami. Uważaj, żeby nie powstał cykl między modułami.

**Gotowe, gdy:** test równoważności jest zielony, a nazwa każdej tabeli występuje w kodzie tylko jednego modułu.

## Scena s03. Konteksty ograniczone - trzy znaczenia słowa „seans”

**Namespace:** `Training.Workshop.M9.S03BoundedContexts.Start` · **Test:** `scripts/warsztat.sh --lang cs test m9/s03`

**Zasada:** To samo słowo w innym kontekście może znaczyć co innego i zasługuje wtedy na osobny model. Na granicy modele tłumaczymy, a nie współdzielimy.

**Zadanie:**
1. Wypisz, co znaczy `special` dla repertuaru, sprzedaży i rozliczeń.
2. Wprowadź osobny model dla sprzedaży i osobny dla rozliczeń, razem z ich regułami.
3. Usuń wspólną klasę `Screening`.
4. Wybierz właściciela tabeli `screenings` i zaprojektuj rekord, który publikuje on dla innych.

**Podpowiedź:** nazwij pola tak, jak mówi o nich dany dział. W rozliczeniach nikt nie mówi o sali ani o miejscach VIP.

**Gotowe, gdy:** test równoważności jest zielony, a kształt cudzych danych zna w każdym module tylko jedna klasa tłumacząca.

## Scena s04. Agregat i granica transakcji - miejsce sprzedane raz

**Namespace:** `Training.Workshop.M9.S04Aggregate.Start` · **Test:** `scripts/warsztat.sh --lang cs test m9/s04`

**Zasada:** Agregat to grupa danych, która musi być spójna po każdej operacji. Zmienia się ją tylko przez korzeń, jedną transakcją na raz.

**Zadanie:**
1. Znajdź wszystkie miejsca, które pilnują reguł o miejscach, i zbierz je w `Screening`.
2. Rozetnij cykl `Screening` i `Reservation`: niech rezerwacja zna tylko identyfikator seansu.
3. Zabezpiecz zapis przed dwiema osobami, które równocześnie wybrały to samo miejsce.

**Podpowiedź:** najpierw sprawdź wszystkie reguły, potem zmieniaj dane. Przy równoczesnej zmianie pomoże numer wersji.

**Gotowe, gdy:** test równoważności jest zielony, klasa `Screening` nie oddaje modyfikowalnych kolekcji, a drugi zapis starej wersji jest odrzucany.

## Scena s05. Zdarzenia domenowe i skrzynka nadawcza

**Namespace:** `Training.Workshop.M9.S05DomainEvents.Start` · **Test:** `scripts/warsztat.sh --lang cs test m9/s05`

**Zasada:** Zdarzenie domenowe to fakt nazwany językiem nadawcy. Nadawca nie wie, kto go słucha, a odbiorca musi znosić powtórzenia.

**Zadanie:**
1. Usuń cykl między `Sales` i `Loyalty`, wprowadzając zdarzenie `TicketsPaid`.
2. Sprawdź, co dzieje się z kartą i statusem rezerwacji, gdy program lojalnościowy nie działa.
3. Oddziel skutki w czasie: zapisz zdarzenie razem ze zmianą statusu i dostarcz je później.
4. Uodpornij odbiorców na dwukrotne dostarczenie tego samego zdarzenia.

**Podpowiedź:** zdarzenie powinno zawierać wszystko, czego potrzebują odbiorcy. Krok 3 zmienia zachowanie, więc zapisz, kto powinien go zaakceptować.

**Gotowe, gdy:** po dostarczeniu zdarzeń stan końcowy jest taki jak w `Start`, awaria programu lojalnościowego nie przerywa płatności, a powtórzone zdarzenie nie dodaje punktów.

## Scena s06. Kampania: CineLegacy jako modularny monolit

**Namespace:** `Training.Workshop.M9.S06ModularMonolith.Start` · **Test:** `scripts/warsztat.sh --lang cs test m9/s06`

**Zasada:** System dzielimy według obszarów biznesu i własności danych, w kolejności: przestrzenie nazw, dane, komunikacja, ochrona granic.

**Zadanie:**
1. Przypisz każdą linię metody `Cancel` do jednego z modułów: repertuar, sprzedaż, płatności, lojalność, powiadomienia.
2. Przenieś klasy i metody do modułów. `CinemaManager` zostaw jako fasadę.
3. Daj właściciela każdemu słownikowi z `LegacyDb` i usuń tę klasę.
4. Usuń cykl między sprzedażą a powiadomieniami.
5. Zapisz dozwolone zależności w teście architektury.

**Podpowiedź:** to zadanie na dłużej niż jedną sesję. Wybierz jeden moduł, najlepiej lojalność, i przeprowadź go przez wszystkie kroki, zanim zajmiesz się następnym.

**Gotowe, gdy:** golden master jest zielony po każdym kroku, a mapa modułów nie ma wspólnych tabel ani cykli.

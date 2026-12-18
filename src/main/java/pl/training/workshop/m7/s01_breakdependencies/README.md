# Moduł 7, scena s01. Break Dependencies - seam dla zadania przypomnień

**Technika:** Extract Interface, Parameterize Constructor, Subclass and Override Method (Feathers) · **Slajdy:** 7.1, 2.8
**Kod:** `start/ShowtimeReminderJob.java` · **Test:** `scripts/warsztat.sh test m7/s01` (albo ⌃R w IntelliJ na `S01SeamTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s01”

## Teoria

Michael Feathers opisuje podstawowy dylemat kodu legacy: żeby bezpiecznie zmienić kod, potrzebne są testy, a żeby napisać testy, trzeba zmienić kod. Wyjściem jest **szew (seam)**, czyli miejsce, w którym można zmienić zachowanie programu bez edytowania kodu w tym miejscu. Każdy szew ma **punkt aktywacji**: miejsce, w którym zapada decyzja, której implementacji użyć. W Javie podstawowy jest szew obiektowy: wywołanie metody na obiekcie przekazanym z zewnątrz. Operator `new`, wywołanie statyczne i `LocalDateTime.now()` szwami nie są, bo implementację wybiera samo miejsce wywołania.

Feathers podaje dwa powody rozrywania zależności. **Separacja**: kodu nie da się uruchomić w teście, bo wymaga bazy albo sieci. **Obserwacja**: kod da się uruchomić, ale jego skutek (np. wysłany mail) jest dla testu niewidoczny. Ta scena ma oba problemy naraz.

Pierwszy szew powstaje, zanim istnieje test, więc musi być jak najmniejszy i najlepiej zrobiony automatyczną refaktoryzacją w IDE. Wybieramy najwęższy wystarczający szew: parametr konstruktora, `Clock`, interfejs z jedną metodą. Nie zakładamy interfejsu przed każdą klasą i nie zwiększamy widoczności pól tylko dla testu. Konstruktor bezargumentowy składa te same obiekty co wcześniej, więc produkcja działa bez zmian.

## Sytuacja

`ShowtimeReminderJob.run()` wysyła mail na 2 godziny przed seansem i oznacza rezerwację jako przypomnianą. Wszystkie zależności są zaszyte w środku:

```java
LegacyDatabase database = new LegacyDatabase(); // konstruktor łączy się z produkcyjną bazą
LocalDateTime now = LocalDateTime.now();          // wynik zależy od chwili uruchomienia
ReminderMailer.send(booking.email(), ...);        // statyczny SMTP
```

Konstruktor `LegacyDatabase` rzuca wyjątek poza serwerownią, a `ReminderMailer.send` poza produkcją. Tej klasy nie da się uruchomić w teście, więc nikt nie sprawdził granicy 120 minut ani tego, że przypomniana rezerwacja nie dostanie drugiego maila. Każda zmiana reguły (np. dodanie SMS-a) to zmiana na ślepo.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s01 0 1` (0 = start).

1. **Extract Interface + Parameterize Constructor (`step1`).** Z `LegacyDatabase` wydzielamy interfejs `BookingStore` z dwiema metodami, których używa zadanie. Klasa dostaje w konstruktorze `Supplier<BookingStore>`, a konstruktor bezargumentowy podaje `LegacyDatabase::new`.
   **Dlaczego:** fabryka, a nie gotowa baza, bo start otwierał połączenie przy każdym `run()`. `this(new LegacyDatabase())` zmieniłoby czas życia połączenia i moment wyjątku (z `run()` na konstruktor). Test może już podać fałszywą bazę, ale tylko gdy żaden mail nie wychodzi.
2. **Parameterize Constructor z `Clock` (`step2`).** Konstruktor dostaje `Clock`, a `run()` czyta `LocalDateTime.now(clock)`. Domyślnie `Clock.systemDefaultZone()`.
   **Dlaczego:** czas przestaje być ukrytym wejściem, więc test sprawdza granice 120 i 121 minut. Maile nadal idą statycznie, więc dla przypadku "do przypomnienia" test widzi tylko wyjątek SMTP.
3. **Subclass and Override Method (`step3`).** Wywołanie `ReminderMailer.send` przenosimy do chronionej `sendReminder()` (Extract Method), zdejmujemy `final`, a test nadpisuje metodę w anonimowej podklasie i zapisuje maile do listy.
   **Dlaczego:** to najtańszy szew, gdy konstruktora nie można jeszcze bezpiecznie zmienić. Powstaje pierwszy prawdziwy test klasy: maile, oznaczone rezerwacje, granice. Cena: klasa otwarta do dziedziczenia tylko dla testu.
4. **Seam z dziedziczenia na interfejs funkcyjny (`step4`).** Zamiast metody chronionej trzeci parametr konstruktora `ReminderSender`, w produkcji `ReminderMailer::send`. Klasa znów jest `final`.
   **Dlaczego:** pod ochroną testu z kroku 3 wymieniamy szew tymczasowy na najwęższy docelowy. Test przechodzi dla obu wariantów (podklasa i lambda), więc wiemy, że zachowanie jest to samo.

## Na co uważać

- `this(new LegacyDatabase())` w konstruktorze domyślnym: zmiana czasu życia połączenia i momentu błędu. Pilnuje tego `step1KeepsConnectionLifetimeOfProductionConstructor`.
- Interfejs "na zapas" ze wszystkimi metodami bazy zamiast dwóch potrzebnych: trudniej napisać fake, a interfejs zmienia się przy każdej zmianie bazy.
- Zostawienie Subclass and Override na stałe: test zależy od nazwy metody chronionej, a klasa jest otwarta tylko dla testu.
- Zegar czytamy raz, w tym samym miejscu co w start. Czytanie go w pętli zmieniłoby wynik dla długiej listy rezerwacji.

## Testy

- `S01SeamTest.startCannotEvenRunInATest` - dokumentuje problem: `run()` w start wybucha na konstruktorze bazy.
- `step1KeepsConnectionLifetimeOfProductionConstructor` i `step1RunsWithFakeStoreWhenNothingIsDue` - krok 1 nie zmienia momentu połączenia, a fake bazy już działa.
- `step2ControlsTimeButStillHitsStaticMailer` - stały zegar daje kontrolę nad granicą, ale mail nadal jest poza zasięgiem testu.
- `firstRealTestForSteps3And4` - te same trzy przypadki dla kroku 3 (podklasa) i kroku 4 (lambda): seans za 90 minut, granica 120/121, rezerwacja już przypomniana i seans już rozpoczęty.

## Efekt

`step4/ShowtimeReminderJob` ma trzy zależności w konstruktorze, każdą o najwęższym potrzebnym kontrakcie (`BookingStore`, `Clock`, `ReminderSender`). Reguła przypomnień nie zmieniła się ani o znak, zmieniło się tylko miejsce tworzenia zależności. Teraz można bezpiecznie dodać nową regułę, np. przypomnienie SMS, bo test widzi czas i wysyłki.

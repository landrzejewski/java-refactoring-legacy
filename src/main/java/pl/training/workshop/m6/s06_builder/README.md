# Moduł 6, scena s06. Encapsulate Composite with Builder - repertuar dnia

**Technika:** Encapsulate Composite with Builder (Kerievsky) · **Slajd:** 6.4
**Kod:** `start/WeekendPlanner.java` · **Test:** `scripts/warsztat.sh test m6/s06` (albo ⌃R w IntelliJ na `S06EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s06”

## Teoria

Budowniczy (Builder) oddziela opis tego, z czego ma się składać wynik, od sposobu tworzenia i łączenia jego części. Kerievsky używa go do ukrycia budowy struktury drzewiastej: klient nie woła `new` ani `add` na węzłach, tylko mówi builderowi „sala”, „seans”, a builder sam tworzy węzły i podpina je we właściwym miejscu. Builder pilnuje też reguł budowy, np. że seans musi należeć do sali albo że nazwy sal się nie powtarzają.

Repertuar dnia to drzewo trzech poziomów: dzień (korzeń) - sala - seans (liść). Nie jest to Kompozyt w ścisłym sensie GoF, bo węzły nie mają wspólnego interfejsu, ale problem jest ten sam co u Kerievsky'ego: ręczne składanie drzewa jest rozwlekłe i łatwo w nim o pominięty `add`.

Builder ma swoją cenę: to dodatkowa klasa i dodatkowe reguły do przetestowania. Dla małego drzewa o stałym kształcie wystarczą konstruktory niemutowalnych rekordów, bo kompilator sprawdza wtedy, czy podano wszystkie części. Builder opłaca się, gdy budowa ma warunki (tu: seanse tylko w weekend), wiele kroków i reguły obejmujące kilka części naraz. Moment sprawdzania reguł (w kroku albo w `build()`) jest częścią kontraktu, bo decyduje, kiedy klient dostanie wyjątek.

## Sytuacja

`WeekendPlanner.plan(date)` składa repertuar ręcznie. Trzy razy powtarza ten sam schemat: utwórz salę, dodaj seanse, dodaj salę do dnia.

```java
Hall hall2 = new Hall("Sala 2");
if (weekend) {
    hall2.add(new Screening("Kraina Lodu", LocalTime.of(10, 0)));
}
hall2.add(new Screening("Amator", LocalTime.of(17, 30)));
day.add(hall2);
```

Skutki:

- pominięcie `day.add(hall2)` to poprawny kod i sala, która po cichu znika z repertuaru;
- kształt drzewa trzeba odczytać z nazw zmiennych `hall1..hall3`, bo wszystko jest na jednym poziomie wcięcia;
- `DaySchedule` i `Hall` mają publiczne `add`, więc gotowy repertuar może zmienić każdy, kto ma do niego referencję;
- nic nie pilnuje reguł budowy, np. dwóch sal o tej samej nazwie.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s06 0 1` (0 = start).

1. **Encapsulate Composite with Builder, wersja z bieżącym węzłem (`step1`).** Nowa klasa `ScheduleBuilder` z metodami `hall(name)`, `screening(title, hour, minute)` i `build()`. `hall` tworzy salę, od razu dodaje ją do dnia i zapamiętuje jako bieżącą; `screening` dodaje seans do bieżącej sali. `WeekendPlanner` przechodzi na builder, węzły drzewa zostają bez zmian.
   **Dlaczego:** klient opisuje „co”, a nie „jak” łączyć węzły, i nie da się już zgubić sali. Wydruk jest identyczny. Pojawia się jawny błąd `screening without hall`. Zostają dwa problemy: ukryty stan „bieżąca sala” i `build()`, które zwraca żywe drzewo.
2. **Niemutowalne drzewo, builder jednorazowy (`step2`).** `Screening`, `Hall` i `DaySchedule` stają się rekordami, listy są kopiowane przez `List.copyOf`, metody `add` znikają. Builder zbiera dane w `LinkedHashMap` i tworzy rekordy dopiero w `build()`. Po `build()` każde wywołanie rzuca `builder already used`. `hall` odrzuca powtórzoną nazwę sali (`duplicate hall: ...`).
   **Dlaczego:** gdy builder jest jedyną wygodną drogą budowy, model może być niemutowalny. Klient się nie zmienia, co pokazuje, że builder dobrze ukrywa budowę. Unikalność nazw sal to nowy niezmiennik: start przyjmował duplikaty, więc dla błędnych danych zachowanie zmienia się świadomie.
3. **Zagnieżdżony builder z lambdą (`step3`).** `hall(name, hall -> hall.screening(...))`: zawartość sali opisuje lambda wywoływana na `HallBuilder`. Wejście przez `ScheduleBuilder.day(date)`, konstruktor prywatny. `WeekendPlanner` przechodzi na zagnieżdżone lambdy.
   **Dlaczego:** ukryty stan „bieżąca sala” znika, a seansu bez sali nie da się już nawet napisać. Wcięcia kodu odpowiadają poziomom drzewa, a warunki weekendowe są w bloku sali, której dotyczą.

## Na co uważać

- `build()` z kroku 1 zwraca wewnętrzny obiekt: kolejne `hall`/`screening` po `build()` zmieniają drzewo, które klient już ma. Dlatego w kroku 2 builder jest jednorazowy, a rekordy kopiują listy.
- Lambda sali musi być wywołana od razu i dokładnie raz. Zapamiętana i wywołana później zmieniłaby kolejność i wynik.
- Krok 2 robi kilka rzeczy naraz (rekordy, jednorazowość, nowa reguła). Na żywo można go rozbić: najpierw rekordy, potem `requireNotBuilt`, a regułę duplikatów dodać osobno, z własnym testem.
- Pusta sala jest poprawna (piątek, sala VIP). Czy tak ma zostać, decyduje biznes, nie builder.

## Testy

- `S06EquivalenceTest` - wydruk repertuaru (`render()`) dla soboty i dla piątku z pustą salą VIP jest identyczny w `start` i wszystkich krokach.
- `S06SolutionTest` - reguły buildera z kroku 3: drugie `build()` i `hall` po `build()` rzucają wyjątek, powtórzona nazwa sali daje `duplicate hall: Sala 1`, gotowych list nie da się zmienić; dla kroku 1 seans przed salą daje `IllegalStateException`.

## Efekt

Planer opisuje kształt repertuaru zagnieżdżonymi blokami i nie zna klas węzłów. Gotowy repertuar jest niemutowalny, a reguły budowy (seans w sali, unikalne sale, jednorazowy builder) są w jednym miejscu. Nowa reguła, np. „seanse w sali nie mogą się nakładać”, trafi do `HallBuilder` albo do `build()`, a nie do każdego klienta.

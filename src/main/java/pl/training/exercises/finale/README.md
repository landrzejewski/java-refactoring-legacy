# Ćwiczenie końcowe. Wypożyczalnia sprzętu

**Kod:** `pl.training.exercises.finale` · **Test:** `mvn test -Dtest=RentalCharacterizationTest` (albo ⌃R w IntelliJ na klasie `RentalCharacterizationTest`)

## System

Wypożyczalnia rowerów, rowerów elektrycznych i kajaków. Ma trzy punkty obsługi:

- **lada** (`client/CustomerCounter`): wypożyczenie z kaucją i SMS-em z terminem zwrotu, zwrot z rozliczeniem (zwrot przed czasem, po terminie, dopłata);
- **magazyn** (`client/WarehousePanel`): dostawa sprzętu i stan dostępności, w tym sprzęt w serwisie;
- **kierownik** (`client/ManagerPanel`): import wypożyczeń od partnera i raport dla księgowości i serwisu.

`RentalApplication.run()` przechodzi cały dzień pracy wypożyczalni. Możesz go uruchomić (`main`), żeby zobaczyć, co system wypisuje.

## Zadanie

Zrefaktoryzuj ten kod. Używaj technik z modułów 3-9: tych, które uznasz za potrzebne, w kolejności, którą sam ustalisz. Nie ma jednego dobrego rozwiązania ani gotowych kroków. Zanim zaczniesz, zapisz krótko, co chcesz poprawić i dlaczego.

## Zasady

- Działanie systemu się nie zmienia. Siatką bezpieczeństwa jest `RentalCharacterizationTest`. Po każdym kroku ma być zielony, a oczekiwanych wartości w nim nie zmieniasz.
- Test korzysta tylko z `RentalApplication.create()`, metod trzech paneli i `SmsGateway.SENT`. Wszystko inne (klasy, konstruktory, pakiety, typy danych) możesz przebudować dowolnie. Jeśli zastąpisz statyczne `SmsGateway.SENT` czymś lepszym, możesz zmienić w teście sposób dostępu do wysłanych SMS-ów, ale nie to, czego test oczekuje.
- Import niepoprawnych danych od partnera celowo nie jest utrwalony w teście. Jeśli dodasz walidację, to świadoma zmiana zachowania: zrób ją osobno i dopisz do niej testy.
- Małe kroki: jedna refaktoryzacja, jeden przebieg testu, jeden commit. Gdy test zrobi się czerwony, cofnij ostatni ruch, zamiast go naprawiać.
- Na koniec porównaj kod przed i po (`git diff`) i przygotuj trzy zdania dla zespołu: co zmieniłeś, dlaczego i czego świadomie nie ruszyłeś.

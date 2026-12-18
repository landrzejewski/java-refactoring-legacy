# m9/ex09 – Powiadomienia splecione z zamówieniami w obie strony: wydzielenie modułu w czterech etapach

**Do sceny:** m9/s09 · **Slajdy:** 9.9
**Technika:** wycinek pionowy przez etapy pakiety → dane → komunikacja → ochrona granic; fasada delegująca, właściciel tabeli, zdarzenia dziedzinowe, test architektury z zapadką
**Kod:** `start/ShopApp.java`, `start/OrderService.java`, `start/NotificationService.java` · kontrakt (nie zmieniaj): `ShopOperations`, `new ShopApp()` i `ShopApp.resetAll()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m9.ex09_notifications_module.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Sklep wysyła e-mail o przyjęciu zamówienia i o płatności, a o wysyłce SMS, jeśli klient ma telefon, w przeciwnym razie e-mail. Wszystko leży w jednym pakiecie i korzysta ze wspólnej bazy `ShopDb`:

- `OrderService.placeOrder` sam składa treść potwierdzenia, wysyła je i dopisuje wiersz do tabeli `NOTIFICATIONS`;
- `pay` i `ship` wołają `NotificationService`, który czyta z powrotem tabele `ORDERS` i `CUSTOMERS`;
- z `NotificationService.history` korzysta infolinia spoza repozytorium.

Dział obsługi klienta chce dodać nowy kanał (powiadomienia w aplikacji) i zmieniać treści bez udziału zespołu zamówień. Dziś każda taka zmiana dotyka `OrderService`.

## Zadanie

Przeprowadź powiadomienia przez te same cztery etapy co lojalność w scenie m9/s09. Zachowanie sklepu ma zostać identyczne (`m9-ex09-notifications.txt`).

Nie zmieniaj:

- kontraktu `ShopOperations`;
- treści wiadomości;
- reguły wyboru kanału;
- publicznej klasy `NotificationService` z metodą `history`.

## Kroki

Pracuj w `start` i po każdym kroku uruchamiaj `StartTest`. Golden master i `shippingNoticeUsesCurrentPhone` muszą być zielone przez cały czas. Testy struktury opisują mapę zależności. Po każdym etapie popraw w `StartTest` hook `expectedNotificationDependencies` tak, żeby opisywał nowy stan (po pakietach zwykle `common.ShopDb`, po danych wejście modułu klientów i wejście modułu zamówień). Ta lista jest żywą dokumentacją etapów.

1. **Mapa.** Wypisz, kto czyta i pisze które tabele (moduł × tabela × odczyt/zapis), i zaznacz wywołania między klasami.
   **Dlaczego:** importów jeszcze nie ma, bo wszystko leży w jednym pakiecie. Cykl zamówienia ↔ powiadomienia jest częściowo w kodzie, a częściowo w bazie.
2. **Pakiety.** Przenieś klasy bez zmian treści do `customers`, `orders`, `notifications` i `common` (baza, bramka). Stara `NotificationService` zostaje w pakiecie głównym jako fasada delegująca `history`. Kod sklepu woła już moduł.
   **Dlaczego:** przeniesienie bez zmian szybko się przegląda, a importy pokażą rzeczywiste zależności.
3. **Dane.** Dziennik powiadomień przechodzi z `ShopDb.NOTIFICATIONS` do tabeli modułu `notifications`. Potwierdzenie zamówienia wysyła moduł powiadomień, a nie `OrderService`. Kontakt klienta moduł dostaje od właściciela tabeli klientów jako model opublikowany (np. `Contact`), a nie z `ShopDb.CUSTOMERS`.
   **Dlaczego:** każda tabela ma jednego właściciela. Po tym kroku cykl zamówienia ↔ powiadomienia stanie się widoczny w kodzie, i dobrze: wiadomo, co usuwa następny etap. Test `noCycles` w `StartTest` będzie wtedy czerwony aż do końca etapu komunikacji, i tak ma być.
4. **Komunikacja.** Zamówienia publikują `OrderPlaced`, `OrderPaid` i `OrderShipped` z danymi, których potrzebują odbiorcy (numer, klient, kwota, przewoźnik). Moduł powiadomień rejestruje odbiorców. Zamówienia nie importują już powiadomień.
   **Dlaczego:** zależność ma jeden kierunek, więc cykl znika. Nowy kanał to nowy odbiorca, bez zmian w zamówieniach.
5. **Ochrona granic.** Tabela dziennika staje się pakietowa, a fasada dostaje `@Deprecated` z właścicielem i warunkiem usunięcia. Dopisz test listy dozwolonych typów z zapadką. Stan bazowy wymienia moduły, które jeszcze korzystają ze wspólnej bazy.
   **Dlaczego:** granica pilnowana automatycznie nie pęka przy pierwszym pilnym zadaniu, a stan bazowy może się tylko skracać.

## Na co uważać

- **Kontakt należy do klientów, nie do zdarzenia.** Jeśli przy `OrderPlaced` zapamiętasz telefon w module powiadomień albo dodasz go do zdarzenia i użyjesz przy wysyłce, SMS pójdzie na stary numer. Start czyta numer aktualny w chwili wysyłki. Wykrywają to `shippingNoticeUsesCurrentPhone` i golden master (klientka C1 zmienia telefon przed wysyłką).
- **Kolejność skutków.** Potwierdzenie zamówienia jest wysyłane po zapisie zamówienia. Zdarzenie publikuj w tym samym miejscu, w którym było wywołanie.
- **Reguła wyboru kanału nie trafia do `common`.** „Przyda się wszystkim” to nie powód: ma właściciela. Wykrywa to `commonHasNoBusinessRules`.
- **Przewoźnik to fakt wysyłki, a nie reguła powiadomień.** Jeśli powiadomienia mają go ustalać same, muszą znać tabelę zamówień. Wtedy cykl wraca.
- **Nie poprawiaj treści przy okazji.** Brak polskich znaków w wiadomościach to osobna zmiana z osobnym testem.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone. Twój wariant przechodzi ten sam kontrakt: golden master, aktualny telefon, publiczna fasada, brak cykli.
- `SourceDependencies` dla twojego wariantu pokazuje, że `notifications` używa tylko zdarzeń zamówień, modelu opublikowanego i wejścia modułu klientów oraz szyny i bramki z `common`.
- `orders` nie importuje niczego z `notifications`.
- Tabela dziennika powiadomień nie jest publiczna.
- Test architektury z zapadką jest zielony, a jego stan bazowy wymienia tylko moduły, których jeszcze nie wydzielono.

## Rozwiązanie

Rozwiązanie jest w `solution/` i ma pięć elementów:

- `notifications/NotificationCenter` to wejście modułu z prywatnymi odbiorcami zdarzeń;
- `notifications/NotificationLog` to pakietowa tabela modułu;
- `customers/Contact` to model opublikowany;
- zdarzenia leżą w `orders`;
- `NotificationService` w pakiecie głównym to przestarzała fasada.

`SolutionTest` dodaje do kontraktu test listy dozwolonych typów z zapadką. Jego stan bazowy to `customers` i `orders`, które nadal korzystają z `ShopDb`, czyli kolejni kandydaci do wydzielenia.

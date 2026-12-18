# m1/ex06 – Powiadomienia łatane przez cztery zespoły: skutki i mechanizm

**Do sceny:** m1/s06 · **Slajdy:** 1.6
**Technika:** test charakteryzujący każdej łatki, Move Function do właściciela reguły, scalenie kopii we wspólną regułę z własnym testem, analiza mechanizmu
**Kod:** `start/NotificationComposer.java` · kontrakt (nie zmieniaj): `Notifications`, konstruktor `NotificationComposer()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m1.ex06_notification_patches.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`NotificationComposer` składa treść SMS-a i powiadomienia push o zmianie statusu zamówienia. Historia z repozytorium:

| Rok | Zespół | Łatka | Mechanizm |
| --- | --- | --- | --- |
| 2019 | powiadomienia | SMS: status + podpis ` -ShopLegacy`, skrócenie do 160 znaków z `...` | projekt pierwotny |
| 2020 | aplikacja | push: kopia SMS-a, limit zapisany jako `>= 161` i `160 - 3` | dostawca push „ma takie same limity jak SMS”; `sms()` nie miało testów, więc kopia wydawała się bezpieczniejsza |
| 2021 | katalog | `if (orderId.startsWith("PRE"))` w `sms()`: stały tekst przedsprzedaży | kampania premiery; zespół katalogu nie miał własnego miejsca na tę regułę |
| 2022 | sprzedaż zagraniczna | parametr-flaga `boolean english` w obu metodach | szybkie wejście na rynek niemiecki (teksty po angielsku) |

Skutek: przedsprzedaż działa tylko w SMS-ach, a limit znaków ma dwie kopie zapisane różnie. Zespół aplikacji chce zmienić podpis na ` - Sklep`. Dziś oznacza to dwie poprawki i nadzieję, że obie zostaną zrobione.

## Zadanie

1. Przenieś regułę przedsprzedaży do `PreorderPolicy`, czyli do jej właściciela.
2. Scal podpis i limit 160 znaków w jedną regułę (np. `MessageLimit.signAndFit(text)`) z własnym testem. Użyj jej w obu kanałach.
3. W notatkach opisz mechanizm, który wytworzył kopię limitu, i jedną zmianę sposobu pracy, która mu zapobiegnie.

Nie zmieniaj treści żadnego powiadomienia. Rozjazd „push nie zna przedsprzedaży” zostaje.

## Kroki

1. **Przeczytaj `NotificationsContractTest`** i przypisz każdy test do wiersza osi czasu.
   **Dlaczego:** testy charakteryzujące są warunkiem bezpiecznych kroków, a przypisanie ich do łatek to zapis założeń, którego brakowało (Parnas).
2. **Move Function:** reguła `PRE` trafia do `PreorderPolicy.message(orderId, english)`, która zwraca `Optional<String>`.
   **Dlaczego:** reguła zmienia się z kampaniami katalogu, a nie z kanałami powiadomień.
3. **Scal kopie limitu** w jedną funkcję. Najpierw użyj jej w `sms()`, uruchom testy, potem w `push()`.
   **Dlaczego:** jedna kopia na krok. Jeśli test pęknie, wiadomo, która podmiana to zrobiła.
4. **Dopisz test reguły wspólnej** wywoływanej bezpośrednio.
   **Dlaczego:** to zmienia mechanizm. Zespół, który doda kanał „e-mail skrócony”, użyje reguły z testem zamiast ją kopiować.

## Na co uważać

- **Kolejność podpisu i skrócenia.** Podpis jest doklejany przed skróceniem, więc długa treść ucina podpis (`... -ShopLe...`). Scalenie „najpierw skróć, potem podpisz” daje w tym teście 161 znaków. Łapie to `longMessageTruncatedAfterSigning`.
- **Granica 160.** Kopie mają `> 160` i `>= 161`. Scalenie z `>= 160` skraca wiadomość, która się mieści. Łapie to `exactly160IsNotTruncated`.
- **„Naprawa” push przy okazji.** Dodanie przedsprzedaży do `push()` to zmiana zachowania. Łapie ją `pushIgnoresPreorder`.
- **Analiza osób zamiast mechanizmu.** „Zespół aplikacji skopiował kod” kończy analizę za wcześnie. Szukaj odpowiedzi na pytania: dlaczego kopia była najbezpieczniejsza? kto był właścicielem limitu? czy istniał test?

## Gotowe, gdy

- `StartTest` jest zielony.
- Liczby 160 i 161 występują tylko w jednej klasie. Wzorzec sprawdzenia: `SolutionTest.limitLivesInOnePlace`.
- `sms()` nie zawiera `startsWith("PRE")`.
- W notatkach jest jedno zdanie o mechanizmie i jedna zmiana sposobu pracy (np. właściciel modułu powiadomień, test reguły wspólnej, przegląd zmian w module).

## Rozwiązanie

Kod jest w `solution/`. Zwróć uwagę, że parametr-flaga `english` zostaje. Jego usunięcie wymaga zmiany kontraktu i klientów, więc to osobna praca (część 7). Wzorcowy opis mechanizmu: „limit nie miał właściciela ani testów, więc zespół aplikacji ograniczył ryzyko przez kopię. Zapobiega temu wspólna reguła z testem i właściciel modułu powiadomień, który przegląda zmiany”.

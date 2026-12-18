# m6/ex17 – Kanał powiadomień „na przyszłość”, który umie tylko wysłać e-mail

**Do sceny:** m6/s17 · **Slajdy:** 6 (bez numeru) – Koszt wzorca i refaktoryzacja od wzorca
**Technika:** refaktoryzacja od wzorca: Inline Class (dostawca i kanał), usunięcie interfejsu z jedną implementacją, usunięcie metod-atrap
**Kod:** `start/OrderNotifier.java` · kontrakt (nie zmieniaj): `OrderNotifications`, `Mailer`, konstruktor `OrderNotifier(Mailer)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex17_single_channel.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Trzy lata temu zaprojektowano „uniwersalny kanał powiadomień”. Ma cztery metody: e-mail, SMS, push i webhook. Do dziś istnieje tylko `EmailChannel`, a trzy z jego czterech metod zgłaszają `UnsupportedOperationException`. Kanał wydaje `ChannelProvider`, który zawsze zwraca `new EmailChannel(mailer)`.

`OrderNotifier` przy wysyłce i anulowaniu „próbuje SMS-a”, a w bloku `catch` wysyła e-mail:

```java
try {
    channel.sendSms(phone, "Paczka " + orderId + " w drodze.");
} catch (UnsupportedOperationException e) {
    channel.sendEmail(email, "Wysyłka " + orderId, "Paczka " + orderId + " w drodze.");
}
```

Nowy programista dodał powiadomienie o zwrocie i przez godzinę szukał, dlaczego „SMS” przychodzi e-mailem. Wszystkie znaki z listy na slajdzie są tu obecne naraz.

## Zadanie

Usuń pośrednictwo, które niczego nie wybiera: dostawcę, interfejs kanału, metody-atrapy i kanał-przelotkę. `OrderNotifier` ma korzystać bezpośrednio z `Mailer`.

Nie zmieniaj:

- treści, tematu ani adresata żadnej wiadomości;
- tego, że awaria poczty kończy się wyjątkiem;
- interfejsu `Mailer`.

## Kroki

Po każdym kroku uruchom testy.

1. **Przeczytaj testy i ustal, co jest obserwowalne.** Kontrakt zna tylko wiadomości przekazane do `Mailer` i wyjątki. „Próba SMS-a” nie ma żadnego skutku.
   **Dlaczego:** usuwanie wzorca to nadal refaktoryzacja, więc trzeba wiedzieć, czego nie wolno zmienić.
2. **Inline `ChannelProvider`.** W konstruktorze wywołaj `new EmailChannel(mailer)`.
   **Dlaczego:** dostawca bez reguły wyboru tylko ukrywa konstruktor.
3. **Zastąp `try { sendSms } catch (UOE) { sendEmail }` samym `sendEmail`.** Zrób to w obu operacjach, jedna po drugiej.
   **Dlaczego:** `sendSms` zawsze rzucało wyjątek, więc jedyną wykonywaną ścieżką był blok `catch`. Przenosisz ją wprost.
4. **Usuń `sendSms`, `sendPush`, `sendWebhook` i interfejs `NotificationChannel`.**
   **Dlaczego:** nikt już ich nie woła, a interfejs z jedną implementacją powtarzał jej metody.
5. **Wklej `EmailChannel` do `OrderNotifier` (Inline Class).** Zostaw tylko wywołania `mailer.send(...)`.
   **Dlaczego:** kanał był przelotką do `Mailer` i nie dodawał żadnej reguły.

## Na co uważać

- **Zgubiony e-mail z bloku `catch`.** Usunięcie całego `try/catch` jako „martwego kodu SMS” usuwa jedyny skutek operacji. Łapią to testy `shippedFallsBackToEmail` i `cancelledFallsBackToEmail`.
- **Połknięta awaria poczty.** W start e-mail jest wysyłany w bloku `catch`, a wyjątku zgłoszonego w bloku `catch` nie łapie żaden `catch` tej samej instrukcji `try`, więc awaria `Mailer` leci dalej. Przy przenoszeniu tej ścieżki kusi, żeby owinąć `sendEmail` w `try { ... } catch (RuntimeException e) { }` „dla bezpieczeństwa”. To ukryje awarię serwera poczty. Łapie to test `mailerFailurePropagates`.
- **`Mailer` zostaje.** Też ma jedną implementację produkcyjną, ale jest portem do infrastruktury i szwem dla testów. To uzasadniona abstrakcja, a nie wzorzec „na zapas”.
- **SMS kiedyś powstanie?** Wtedy wprowadzisz abstrakcję na podstawie dwóch prawdziwych kanałów. Dziś nie wiadomo, czy kanał SMS będzie miał adres, szablon, zgodę marketingową ani limit znaków.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- W pakiecie nie ma `ChannelProvider`, `NotificationChannel` ani `UnsupportedOperationException` (sprawdza to test `noSpeculativeChannel`, uruchamiany dla `solution`).
- Każda operacja `OrderNotifier` to jedno wywołanie `mailer.send(...)`.

## Rozwiązanie

Rozwiązanie jest w pliku `solution/OrderNotifier.java`. Zwróć uwagę na dwie rzeczy:

- Z czterech plików został jeden. Każda z jego trzech operacji odpowiada dokładnie temu, co start robił naprawdę.
- Parametr `phone` jest teraz nieużywany. Został, bo należy do kontraktu `OrderNotifications`. Usunięcie go wymaga zmiany klientów i to osobna decyzja.

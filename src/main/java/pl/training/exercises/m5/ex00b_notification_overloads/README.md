# m5/ex00b – Kolejka powiadomień, która po scaleniu wyśle SMS jako e-mail

**Do sceny:** m5/s00b · **Slajdy:** 5 (bez numeru) – Wiązanie dynamiczne i statyczne · Przeciążanie metod a zmiana hierarchii
**Technika:** zastąpienie przeciążeń metodami nadpisywanymi, potem scalenie kolekcji do typu bazowego
**Kod:** `start/NotificationSender.java`, `start/NotificationQueue.java` · kontrakt (nie zmieniaj): `NotificationInfo`, `QueueOperations`, `MessageGateway`; konstruktor `NotificationQueue(MessageGateway)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m5.ex00b_notification_overloads.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`NotificationSender` ma dwa przeciążenia: `send(Notification)` wysyła e-mail, `send(SmsNotification)` wysyła SMS z prefiksem „[Sklep] ” i skraca treść do 160 znaków. `NotificationQueue` trzyma osobne listy e-maili i SMS-ów, a `resend(id)` rzutuje wyszukane powiadomienie na `SmsNotification`, żeby kompilator wybrał właściwą wersję.

Marketing chce dodać powiadomienia push. Dziś to trzecie przeciążenie, trzecia lista i kolejne rzutowanie w `resend`.

## Zadanie

Kolejka ma mieć jedną listę `List<Notification>`, a `NotificationSender` jedną metodę `send(Notification)`. Różnice między kanałami mają wyrażać metody nadpisywane przez `SmsNotification`.

Nie zmieniaj kontraktu ani konstruktora `NotificationQueue`.

## Kroki

1. **Dodaj `@Override` przy każdej metodzie, która ma nadpisywać.**
   **Dlaczego:** od tej chwili literówka albo inna lista parametrów to błąd kompilacji, a nie nowa metoda.
2. **Dodaj do `Notification` metody `channel()` i `outgoingText()`, nadpisz je w `SmsNotification`.** Przenieś tam logikę z `send(SmsNotification)`.
   **Dlaczego:** implementację nadpisanej metody wybiera maszyna wirtualna według klasy obiektu. Typ zmiennej przestaje mieć znaczenie.
3. **Zostaw w `NotificationSender` jedną metodę `send(Notification)`.** Uprość `resend` – rzutowanie nie jest już potrzebne.
4. **Dopiero teraz scal listy w kolejce.**
   **Dlaczego:** przy żywych przeciążeniach pętla po `List<Notification>` woła zawsze `send(Notification)`.

## Na co uważać

- **Scalenie list przed krokiem 2.** Kompiluje się bez ostrzeżeń, a SMS idzie kanałem `email` na numer telefonu. Łapie to `flushUsesChannelOfEachNotification`.
- **„Uproszczenie” `resend` przy żywych przeciążeniach.** `sender.send(notification)` na zmiennej typu `Notification` wybiera wersję e-mail. Łapie to `resendFoundSmsUsesSmsChannel` (sprawdzone na start: przychodzi `email +48600100200: Paczka w drodze`).
- **Kolejność wysyłki.** W start najpierw idą wszystkie e-maile, potem SMS-y. Po scaleniu wysyłka idzie w kolejności dodania. Kontrakt kolejki tej kolejności nie obiecuje (test porównuje posortowane zdarzenia), ale w prawdziwym systemie trzeba sprawdzić, czy ktoś na niej polega.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `NotificationSender` ma jedną metodę `send`, kolejka jedną listę oczekujących, a w kodzie nie ma `instanceof SmsNotification`.
- Każda metoda nadpisująca ma `@Override`.

## Rozwiązanie

`solution/`: `Notification.channel()` i `outgoingText()` nadpisane w `SmsNotification`, `NotificationSender.send(Notification)` składa wiadomość z tych metod. Push to teraz nowa podklasa z dwoma nadpisaniami; kolejka i nadawca się nie zmieniają.

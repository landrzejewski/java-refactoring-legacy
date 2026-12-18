# m3/ex02b – Kanały powiadomień w trzech instrukcjach switch

**Do sceny:** m3/s02b · **Slajdy:** 3.2 (Zasada otwarte-zamknięte · OCP: wybór osi zmian)
**Technika:** Replace Conditional with Polymorphism (Fowler); potem nowy kanał jako nowa klasa
**Kod:** `start/Notifier.java` · kontrakt (nie zmieniaj): `Notifications`, `Outbox`, konstruktor `Notifier(Outbox)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m3.ex02b_notification_channels.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`Notifier` wysyła powiadomienia e-mailem i SMS-em. Każda z trzech operacji ma własny `switch (channel)`:

- limit długości (`maxLength`);
- format treści (`format`);
- wysyłka (`send`) z kontrolą długości.

Aplikacja mobilna ma dostać powiadomienia push z limitem 100 znaków i prefiksem `[ShopLegacy]`. Dziś to trzy zmiany w trzech metodach, a przy pominięciu jednej klient zobaczy wyjątek `unknown channel: push` dopiero na produkcji.

## Zadanie

1. Przenieś wiedzę o kanałach do osobnych klas tak, żeby nowy kanał oznaczał jedną nową klasę i jedną linię rejestracji. Zachowanie i komunikaty się nie zmieniają.
2. Potem, jako osobny krok, dodaj kanał `push`.

## Kroki

1. **Interfejs `NotificationChannel` z jedną operacją (`maxLength`)** i klasy `EmailChannel`, `SmsChannel`. W `Notifier` dodaj prywatną metodę `channel(name)`, która zamienia nazwę na obiekt i rzuca `unknown channel: ...`.
   **Dlaczego:** najwęższy interfejs i jedna operacja na krok. Komunikat o nieznanym kanale powstaje w jednym miejscu zamiast w trzech `default`.
2. **Przenieś `format`.** Potem uprość `send`: kontrola długości jest wspólna dla wszystkich kanałów, więc zostaje w `Notifier`.
   **Dlaczego:** do klasy kanału trafia tylko to, czym kanały się różnią.
3. **Dodaj `PushChannel` (to już nie refaktoryzacja).** Jedna klasa i jedna linia w mapie. W `StartTest` nadpisz `channels()` tak jak w `SolutionTest`.
   **Dlaczego:** osobny commit i osobny test. Istniejące klasy kanałów się nie zmieniają.

## Na co uważać

- **Pominięty `switch`.** Spróbuj najpierw w wersji `start` dodać `push` tylko do `maxLength` i `format`, a potem nadpisać `channels()` w `StartTest`. Test `everyChannelSupportsEveryOperation` padnie na `send`.
- **Granica limitu.** Dokładnie 160 znaków w SMS przechodzi (`exactlyLimitIsAllowed`). Przy przenoszeniu `>` łatwo zamienić na `>=`.
- **Nic nie wysłano przy błędzie.** Kontrola długości musi poprzedzać `outbox.deliver` (test `tooLongMessage`).
- **Oś zmian.** Zanim zaczniesz: czy w historii tego kodu częściej przybywało kanałów, czy operacji (godziny ciszy nocnej, zgody, szablony)? Gdyby operacji, lepszy byłby `enum Channel` i `switch` bez `default` w każdej operacji (slajd „OCP: wybór osi zmian”).

## Gotowe, gdy

- `StartTest` jest zielony z `channels()` rozszerzonym o `push`.
- W `Notifier` nie ma żadnego `switch`, a dodanie kanału nie zmienia istniejących klas kanałów.

## Rozwiązanie

`solution/`: `NotificationChannel`, trzy klasy kanałów i `Notifier` z mapą. Javadoc interfejsu mówi wprost, na co rozwiązanie nie jest zamknięte: na nowe operacje.

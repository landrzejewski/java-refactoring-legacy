# m2/ex05 – Zapis do programu lojalnościowego: fake dla bazy, szpieg dla SMS, kontrakt dla fake'a

**Do sceny:** m2/s05 · **Slajdy:** 2.5
**Technika:** obiekty zastępcze w rolach (Meszaros), weryfikacja stanu i zachowania (Fowler), mocki tylko dla zależności niezarządzanych i test kontraktowy (Khorikov)
**Kod:** `start/LoyaltyEnrollment.java` · kontrakt (nie zmieniaj): `Enrollment`, `Customer`, `CustomerRepository`, `SmsGateway`, `FileCustomerRepository`, konstruktor `LoyaltyEnrollment(CustomerRepository, SmsGateway)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m2.ex05_loyalty_enrollment.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`LoyaltyEnrollment.enroll(customerId)` zapisuje klienta do programu lojalnościowego: dopisuje 50 punktów powitalnych, zapisuje klienta i wysyła SMS. Kod odczytuje klienta z bazy trzy razy, a liczby i treść SMS są wpisane wprost.

Jedyny test, `OvermockedEnrollmentTest`, mockuje bazę i bramkę SMS. Sprawdza dokładną sekwencję `find, find, find, save, sms`. Nie sprawdza, co zapisano. Każda próba uporządkowania kodu go psuje.

## Zadanie

1. Zastąp przemockowany test testami w rolach:
   - baza klientów (zależność zarządzana) jako fake sprawdzany stanem;
   - bramka SMS (niezarządzana) jako szpieg albo mock.
2. Napisz test kontraktowy bazy uruchamiany na fake'u i na `FileCustomerRepository`.
3. Uporządkuj `enroll`: jeden odczyt, nazwane kroki, stałe.

## Kroki

1. **Wypisz zależności i ich rodzaj.** `CustomerRepository` należy tylko do sklepu, czyli jest zarządzana. `SmsGateway` to operator: SMS widzi klient i za każdy płacisz, czyli jest niezarządzana.
   **Dlaczego:** od rodzaju zależy rola obiektu zastępczego (reguła Khorikova, slajd „Nadmiar mocków…”).
2. **Fake bazy i szpieg SMS.** Fake: mapa w pamięci, opcjonalnie zapisuje `save <id>` do `EventLog`. Szpieg: zapisuje `sms <telefon> <treść>` do tego samego `EventLog`.
3. **Testy w rolach.** Napisz cztery testy:
   - stan klienta po zapisie (członek, +50 pkt);
   - dokładnie jeden SMS, po zapisie;
   - klient już w programie: wyjątek, brak SMS, punkty bez zmian;
   - nieznany klient.

   Uruchom je na start: mają być zielone.
   **Dlaczego:** test sprawdza wynik (co zapisano) i skutki widoczne na zewnątrz (SMS), a nie liczbę odczytów.
4. **Test kontraktowy bazy.** Klasa abstrakcyjna z testami `find` (nieznany → `null`), „zapis i odczyt” oraz „ponowny zapis zastępuje rekord, inni klienci bez zmian”. Dwie podklasy: fake i `FileCustomerRepository` z `@TempDir`.
   **Dlaczego:** fake, który zachowuje się inaczej niż plik, daje zielone testy i błędy na produkcji.
5. **Usuń `OvermockedEnrollmentTest` i uporządkuj `enroll`.** Jeden odczyt, metoda `enrollable(...)` z oboma wyjątkami, stałe `WELCOME_POINTS` i `WELCOME_SMS`. Testy w rolach przechodzą bez zmian.

## Na co uważać

- **Fake z `putIfAbsent`** (albo z listą, do której zapis dopisuje kolejny rekord) nie zastąpi istniejącego klienta. Test zapisu na takim fake'u przejdzie albo pęknie z mylącego powodu. Łapie to `saveReplacesExisting` w kontrakcie.
- **SMS przed zapisem.** Klient dostaje powitanie, a zapis może się nie udać. Łapie to `oneSmsAfterSave` (kolejność w `EventLog`). Tu kolejność jest zachowaniem, więc weryfikacja zachowania jest właściwa.
- **Mock bazy w nowych testach.** Jeśli w kroku 3 sprawdzasz `save` przez oczekiwane wywołanie, a nie przez `find` po operacji, wracasz do problemu przemockowanego testu.
- **Moment wyjątku.** Oba sprawdzenia (nieznany, już zapisany) muszą zostać przed zapisem i SMS-em. Łapią to `alreadyEnrolled` i `unknownCustomer` (pusty `EventLog`).
- **Treść SMS** to dane wysyłane na zewnątrz. Zbudowanie jej ze stałej `WELCOME_POINTS` musi dać dokładnie ten sam tekst. Łapie to `oneSmsAfterSave`.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone, a `OvermockedEnrollmentTest` jest usunięty z Twojej wersji.
- Kontrakt bazy przechodzi na fake'u i na pliku.
- `enroll` odczytuje klienta raz, a w testach nie ma mocka bazy.

## Rozwiązanie

Kod jest w `solution/LoyaltyEnrollment.java`. Testy w rolach to `EnrollmentContractTest`, kontrakt bazy to `CustomerRepositoryContract` z dwiema podklasami, a dublery to `InMemoryCustomerRepository` i `RecordingSmsGateway`.

`SolutionTest.overmockedTestRaisesFalseAlarm` pokazuje, że dostarczony test pęka na rozwiązaniu, choć zachowanie jest to samo.

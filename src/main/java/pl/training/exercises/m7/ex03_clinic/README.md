# Moduł 7, ćwiczenie 3. Przychodnia w jednej klasie

**Techniki:** Break Dependencies, Remove Middle Man, Remove Duplication, Break Responsibilities, Remove God Classes · **Slajdy:** 7.1, 7.3, 7.4, 7.10, 7.12
**Kod:** `start/ClinicService.java`, `start/VisitManager.java` · **Test:** `mvn test -Dtest=ClinicTest` (albo ⌃R w IntelliJ na klasie `ClinicTest`)

## Sytuacja

`ClinicService` obsługuje całą przychodnię: przyjmuje lekarzy i pacjentów, rezerwuje wizyty (dzień pracy lekarza, godziny 8:00-15:30 co pół godziny, wolny termin), wysyła SMS-y z potwierdzeniem i przypomnieniem, wystawia rachunek pacjentowi (z dopłatą za sobotę) i co miesiąc liczy rozliczenie z NFZ. Zmiany zamawiają trzy różne działy: rejestracja, obsługa pacjenta i księgowość. Wszystkie trafiają do tej samej klasy.

- SMS-y idą przez statyczną bramkę operatora, wołaną w dwóch miejscach:

  ```java
  SmsGateway.send(phone, "Potwierdzenie: wizyta " + visitId + " u dr " + doctor.name() + ...);
  ```

  Nie da się utworzyć `ClinicService`, który nie wysyła prawdziwych wiadomości. Test musi czyścić globalną listę `SmsGateway.SENT` i nie może działać równolegle z innymi;
- wizyty są zapisywane przez `VisitManager`, który niemal każde wywołanie przekazuje 1:1 do `VisitRepository`. Żeby zobaczyć, co robi `visits.isTaken(...)`, trzeba przejść przez dwie klasy;
- tę samą wiedzę zapisano dwa razy, za każdym razem inaczej:
  - numer telefonu w `book` poprawia `replace(...)` i `startsWith("+")`, a w `sendReminders` `replaceAll("[ -]", "")` i `length() == 9`;
  - cennik w `bill` to `switch`, a w `nfzReport` łańcuch `if`;
  - wybieranie i sortowanie wizyt to dwie prawie identyczne pętle.

Księgowość chce zmienić cennik, a rejestracja godziny przyjęć. Obie zmiany dotkną tej samej klasy, a cennik trzeba będzie poprawić w dwóch miejscach.

## Zadanie

Rozbierz `ClinicService` na klasy, z których każda ma jeden powód do zmiany, i usuń warstwę, która niczego nie wnosi. Wysyłka SMS-ów ma dać się podmienić bez zmiany kodu. Identyfikatory wizyt, komunikaty błędów, treść i kolejność SMS-ów, rachunki i raport mają pozostać identyczne. Nie zmieniaj `ClinicApi`, `Doctor`, `Patient` ani `SmsGateway` (to biblioteka operatora): to kontrakt, z którego korzystają testy. `ClinicService` musi nadal mieć konstruktor bez parametrów, który wysyła SMS-y przez `SmsGateway`.

## Kroki

Po każdym kroku uruchom `ClinicTest`. Grupa `Start` ma być zielona.

1. **Break Dependencies: szew na SMS-y.**
   - utwórz interfejs `SmsSender` z jedną metodą `void send(String phone, String text)`;
   - dodaj do `ClinicService` pole `private final SmsSender sms` i konstruktor `ClinicService(SmsSender sms)`. Konstruktor bez parametrów ma wołać `this(SmsGateway::send)`;
   - zamień oba wywołania `SmsGateway.send(...)` na `sms.send(...)`.

   **Dlaczego:** od tej chwili tylko jedna linia w klasie wie o bramce operatora. Konstruktor domyślny składa dokładnie to, co dotąd, więc testy kontraktu dalej widzą wiadomości w `SmsGateway.SENT`. Nowy konstruktor pozwala utworzyć przychodnię, która zbiera SMS-y do własnej listy, np. `new ClinicService((phone, text) -> sent.add(phone + " " + text))`. W kroku 4 wydzielone klasy dostaną `SmsSender` przez konstruktor, zamiast sięgać po statyczną metodę. Interfejs ma tylko tę jedną metodę, której przychodnia używa (slajd 7.1). Referencja `SmsGateway::send` nie ma stanu, więc utworzenie jej raz w konstruktorze nie zmienia czasu życia żadnego zasobu.

2. **Remove Middle Man: `VisitManager`.**
   - najpierw sprawdź, czy pośrednik robi coś więcej niż przekazywanie. Robi: `get` zamienia brak wizyty na `IllegalArgumentException("Nieznana wizyta: ...")`. Jedynym klientem `get` jest `bill`, więc przenieś tam `findById(...).orElseThrow(...)`;
   - zmień pole `visits` w `ClinicService` na `VisitRepository` i przełącz wywołania (`isTaken` → `existsAt`, `all` → `findAll`, `save` → `save`). Możesz użyć Inline Method (⌥⌘N) na każdej metodzie `VisitManager` albo ⌃T → Remove Middleman na polu;
   - usuń `VisitManager` (⌘⌦ Safe Delete).

   **Dlaczego:** każda nowa metoda repozytorium wymagała bliźniaczej metody w `VisitManager`, a czytelnik musiał przejść dwie klasy, żeby zobaczyć jedną pętlę. Jedyne „dodatkowe” zachowanie trafia do jedynego klienta, który go potrzebuje. Pilnuje tego `unknownVisitCannotBeBilled` (slajd 7.12).

3. **Remove Duplication, po jednej wiedzy naraz:**
   - **numer telefonu:** porównaj obie wersje. Dla każdego numeru, który bramka przyjmuje (`+48` i dziewięć cyfr po usunięciu spacji i myślników), dają ten sam wynik. Różnią się tylko dla numerów błędnych, które bramka i tak odrzuca (inny jest wtedy tylko tekst wyjątku). Wybierz jedną wersję i wydziel klasę `PatientNotifier` z metodą `send(Patient patient, String text)`. Klasa poprawia numer i woła `SmsSender`;
   - **cennik:** wydziel `PriceList.priceOf(String specialty)` (np. ze `switch` z `bill`) i użyj go w obu miejscach;
   - **wybór wizyt:** dodaj do `VisitRepository` metodę `findChronologically(Predicate<Visit> filter)`, która filtruje i sortuje po godzinie, i użyj jej w `sendReminders` i `nfzReport`.

   **Dlaczego:** dziś zmiana ceny kardiologa wymaga poprawki w dwóch miejscach, a pominięcie jednego da rachunek niezgodny z raportem dla NFZ. Zanim połączysz dwa fragmenty, sprawdź, czy to ta sama wiedza, a każdą znalezioną różnicę rozstrzygnij świadomie. Nie dodawaj wspólnej metody z flagą „żeby nic nie zmieniać” (slajd 7.4). Dopłata sobotnia **nie** jest częścią cennika: dotyczy tylko pacjenta płacącego, a nie NFZ (`noSaturdaySurchargeForNfz`). Zostaje w rachunku.

4. **Break Responsibilities / Remove God Classes, po jednym wycinku (⌃T → Extract Delegate albo ręcznie z F6 Move):**
   - `Billing(VisitRepository)`: `bill` i `nfzReport`, czyli księgowość;
   - `Reminders(VisitRepository, PatientNotifier)`: `sendReminders`, czyli obsługa pacjenta;
   - `Reception(VisitRepository, PatientNotifier)`: lekarze, pacjenci, licznik wizyt i `book`, czyli rejestracja.

   `ClinicService` zostaje fasadą: w konstruktorze tworzy **jedno** `VisitRepository` i **jeden** `PatientNotifier`, przekazuje je trzem klasom i deleguje do nich metody `ClinicApi`.

   **Dlaczego:** każda z trzech klas ma teraz jeden dział, który może zamówić w niej zmianę (slajd 7.3). Każdy stan ma jednego właściciela: mapy lekarzy i pacjentów oraz licznik wizyt należą do `Reception`, a repozytorium jest wspólne. Gdyby każda klasa utworzyła własne repozytorium, rozliczenia nie zobaczyłyby żadnej wizyty i testy rachunków od razu by to pokazały. Zachowaj kolejność skutków w `book`: najpierw zapis wizyty, potem SMS. Wydzielaj po jednej klasie i uruchamiaj testy po każdej (slajd 7.10).

5. **Porządki i decyzja o fasadzie:** nazwij stałe (`FIRST_VISIT`, `LAST_VISIT`, `SLOT_MINUTES`, `SATURDAY_SURCHARGE`). Zostaw `ClinicService`, mimo że teraz tylko deleguje.
   **Dlaczego:** w kroku 2 usunęliśmy pośrednika, bo niczego nie wnosił. `ClinicService` wnosi dwie rzeczy: jest API modułu (`ClinicApi`), z którego korzystają klienci, i miejscem, w którym składamy zależności. Taka fasada jest cenna (slajd 7.12, uwaga).

## Gotowe, gdy

- `ClinicTest` jest zielony (grupy `Start` i `Solution`).
- `SmsGateway` występuje w `start` tylko w konstruktorze bez parametrów klasy `ClinicService`.
- Klasy `VisitManager` nie ma.
- Poprawianie numeru telefonu, cennik oraz wybór i sortowanie wizyt są zapisane każde w jednym miejscu.
- `ClinicService` nie ma logiki biznesowej: tylko konstruktory i delegowanie. Rezerwacje, przypomnienia i rozliczenia są w osobnych klasach.

## Rozwiązanie

`solution/ClinicService.java` (fasada i składanie zależności), `Reception.java`, `Reminders.java`, `Billing.java`, `PatientNotifier.java`, `PriceList.java`, `SmsSender.java`, `VisitRepository.java`. Zwróć uwagę, że jedno `VisitRepository` i jeden `PatientNotifier` są tworzone w konstruktorze `ClinicService` i współdzielone przez trzy klasy.

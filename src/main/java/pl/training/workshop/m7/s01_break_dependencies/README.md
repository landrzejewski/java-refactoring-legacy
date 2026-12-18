# m7/s01 – Przypomnienia o płatnościach: rozerwanie ukrytych zależności

**Slajdy:** 7.1 (Zależności ukryte w implementacji · Szew i punkt aktywacji · Rozerwanie zależności (Break Dependencies) · Ograniczenia technik rozrywania zależności)
**Technika:** Subclass and Override Method, Extract Interface, Introduce Instance Delegator, Parameterize Constructor (Feathers, „Praca z zastanym kodem”, rozdz. 25)
**Kod:** `start/PaymentReminder.java` · kontrakt (nie zmieniaj): `Invoice`, `ShopDatabase`, `Runnable`, konstruktor `PaymentReminder()`
**Test:** `scripts/warsztat.sh test m7/s01` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Zależność jest **ukryta**, gdy klasa sama ją tworzy (`new`), sięga po nią metodą statyczną albo przez zmienną globalną. Sygnatura klasy nic o niej nie mówi. Taki kod wpada w **dylemat Feathersa**: żeby bezpiecznie zmienić kod, potrzebne są testy, a żeby napisać testy, trzeba zmienić kod.

**Szew** (seam) to miejsce, w którym można zmienić zachowanie bez edycji kodu w tym miejscu. **Punkt aktywacji** (enabling point) to miejsce, w którym zapada decyzja, które zachowanie zostanie użyte. Wywołanie `mail.send(...)` na obiekcie przekazanym z zewnątrz to **szew obiektowy**, a jego punktem aktywacji jest konstruktor. Wywołanie statyczne `Mailer.send(...)` szwem nie jest, bo implementację ustala miejsce wywołania.

Cztery techniki ze slajdu:

| Technika | Kiedy |
| --- | --- |
| Parameterize Constructor | klasa tworzy zależność operatorem `new` |
| Extract Interface | test potrzebuje uproszczonej implementacji |
| Introduce Instance Delegator | kod woła metodę statyczną albo singleton |
| Subclass and Override Method | zmiana konstruktora jest na razie zbyt ryzykowna |

Pierwszy szew wprowadza się **bez testów**, więc ma być jak najmniejszy i najlepiej zrobiony automatyczną refaktoryzacją w IDE. Konstruktor bez parametrów zachowuje zachowanie produkcyjne, więc klienci nie wymagają zmian.

## Sytuacja

Kod ze slajdu, osadzony w sklepie. Nocne zadanie wysyła przypomnienia o fakturach po terminie:

```java
public void run() {
    try (ShopDatabase db = new ShopDatabase(PRODUCTION_URL)) {     // klasa sama otwiera połączenie
        LocalDate today = LocalDate.now();                           // odczyt zegara systemowego
        for (Invoice invoice : db.overdueInvoices(today)) {
            Mailer.send(invoice.email(), text(invoice));             // wywołanie statyczne
        }
    }
}
```

Testu nie da się napisać. Konstruktor bazy wymaga serwera produkcyjnego, wynik zależy od dnia uruchomienia, a wysłanych wiadomości nie da się przechwycić. `StartTest` to pokazuje: przechodzi tylko test „bez produkcji `run()` pada”, a pięć testów zachowania jest pominiętych z opisem „dylemat Feathersa”.

Odstępstwo od slajdu: start zamyka połączenie (`try-with-resources`). Slajd tego nie pokazuje, ale bez tego nie dałoby się pokazać pułapki czasu życia połączenia.

## Kroki

Różnice między krokami pokazuje `scripts/warsztat.sh diff m7/s01 0 1`.

0. **Najpierw zobacz, czego nie da się sprawdzić.** Uruchom `StartTest`: 1 test zielony, 5 pominiętych. Przeczytaj w `PaymentReminderContractTest`, czego te testy będą pilnować, gdy pojawią się szwy.
1. **Subclass and Override (`step1`).** Trzy wyrażenia z `run()` trafiają do metod chronionych: `openDatabase()`, `today()`, `send(to, text)`. Wystarczy Extract Method w IDE, bez testów. `Step1Test` tworzy podklasę testową, która je nadpisuje, i nagle wszystkie testy zachowania działają.
   **Dlaczego:** to najmniejszy możliwy szew. Nie zmienia konstruktora ani klientów, a od razu daje siatkę testów na następne kroki.
2. **Extract Interface i delegat instancyjny (`step2`).** Powstaje `MailSender` z jedną metodą `send(to, text)`, zgodną z `Mailer.send`. W Javie referencja `Mailer::send` jest gotowym delegatem instancyjnym: obiektem, który przekazuje wywołanie do metody statycznej. `send(...)` woła teraz `mail.send(...)`. Test dalej działa przez podklasę.
   **Dlaczego:** wywołanie statyczne zamienia się w wywołanie na obiekcie, czyli w szew obiektowy. Interfejs zawiera tylko metodę, której używa `PaymentReminder` (ISP).
3. **Parameterize Constructor (`step3`).** Nowy konstruktor `PaymentReminder(Supplier<ShopDatabase>, Clock, MailSender)`. Bezargumentowy deleguje: `this(() -> new ShopDatabase(PRODUCTION_URL), Clock.systemDefaultZone(), Mailer::send)`. Metody chronione jeszcze istnieją, ale korzystają z pól. `Step3Test` przechodzi na konstruktor.
   **Dlaczego:** punkt aktywacji przenosi się na zewnątrz klasy. Harmonogram zadań woła dalej `new PaymentReminder()` i niczego nie zauważa.
4. **Usunięcie tymczasowych haków (`step4`).** Inline Method dla `openDatabase()`, `today()` i `send()`. `run()` korzysta bezpośrednio z pól.
   **Dlaczego:** Subclass and Override była rusztowaniem. Test nie zna już wnętrza klasy, a zależności widać w sygnaturze konstruktora.

## Na co uważać

- **Czas życia zależności.** Ruch: w kroku 3 przekazać gotowe `ShopDatabase` zamiast `Supplier<ShopDatabase>`. Start otwierał połączenie przy każdym `run()` i zamykał je po przebiegu. Gotowy obiekt żyje dłużej, a po pierwszym przebiegu jest już zamknięty. Łapie to `opensConnectionPerRunAndClosesIt`: dwa przebiegi to dwa połączenia i oba zamknięte. Pilnuje też `connectionIsClosedWhenMailFails`.
- **Zegar.** Ruch: zostawić `LocalDate.now()` w jednym miejscu. Łapie to `todayComesFromTheClock`. Granicę „termin dziś to jeszcze nie zaległość” sprawdza `remindsOnlyOverdueInvoices`.
- **Za duży interfejs.** Ruch: wyodrębnić z klienta poczty wszystkie metody (szablony, załączniki, kolejki). Każda implementacja testowa musiałaby je mieć. Test `mailSenderHasExactlyOneMethod` w krokach 2–4 pilnuje, żeby `MailSender` miał tylko `send`.
- **Subclass and Override ma warunki.** Klasa i metoda nie mogą być `final`, a metoda nie może być prywatna. Test zależy od wnętrza klasy. Dlatego to krok tymczasowy, usuwany w kroku 4.
- **Nie zwiększaj widoczności na potrzeby testu.** Publiczny konstruktor ze szwami jest tu wyjątkiem warsztatowym: testy leżą w pakiecie sceny, a nie wariantu. W projekcie test leżałby w pakiecie klasy i wystarczyłaby widoczność pakietowa, jak na slajdzie. Nie twórz też interfejsu dla każdej klasy. Szew wprowadza się tam, gdzie test naprawdę potrzebuje kontroli.
- **Konstruktor bez parametrów musi zostać produkcyjny.** Pilnuje tego `productionConstructorStillNeedsProduction` we wszystkich wariantach.

## Testy

- `PaymentReminderContractTest` (abstrakcyjny) ma dwa hooki: `productionReminder()` i `newReminder(databases, clock, mail)`. Baza testowa to `ShopDatabase("mem:...")`, a poczta zapisuje się w `EventLog`.
- `StartTest` zwraca `null` z `newReminder`. Testy zachowania kończą się wtedy `assumeTrue` i są **pominięte**, a nie zielone. Raport pokazuje dylemat Feathersa wprost.
- `Step1Test` i `Step2Test` tworzą anonimową podklasę z nadpisanymi metodami chronionymi. `Step3Test` i `Step4Test` korzystają z konstruktora.
- `mailSenderHasExactlyOneMethod` jest dodatkowym testem w `Step2Test`–`Step4Test`, bo `MailSender` istnieje dopiero od kroku 2.

## Efekt

Zależności `PaymentReminder` widać w sygnaturze konstruktora. Test podstawia bazę w pamięci, stały zegar i rejestr poczty bez znajomości wnętrza klasy. Zmiana treści przypomnienia albo reguły zaległości to teraz zwykła zmiana z testem.

## Pytanie kontrolne

Dlaczego wywołanie `Mailer.send(...)` nie jest szwem, a `mail.send(...)` na obiekcie przekazanym w konstruktorze jest? Gdzie w kroku 3 jest punkt aktywacji?

# m6/s10 – Dwóch dostawców płatności w jednej metodzie: ujednolicenie interfejsów Adapterem

**Slajdy:** 6.10 (Różne interfejsy dla tej samej usługi · Wzorzec Adapter · Ujednolicenie interfejsów Adapterem · Zakres tłumaczenia w adapterze) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Unify Interfaces with Adapter (Kerievsky), adapter obiektowy (GoF), Extract Method
**Kod:** `start/PaymentService.java` · kontrakt (nie zmieniaj): `OrderPayments`, `Provider`, `BankXmlClient`, `PayApi` (+ `ChargeRequest`, `ChargeReceipt`, `PaymentDeclinedException`), `DeclineLog`, konstruktor `PaymentService(Provider, BankXmlClient, PayApi, DeclineLog)`
**Test:** `scripts/warsztat.sh test m6/s10` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Fowler nazywa ten objaw klasami alternatywnymi o różnych interfejsach (Alternative Classes with Different Interfaces): dwie usługi robią to samo, ale każda mówi swoim językiem, a klient zna oba.

Adapter przekształca interfejs istniejącej klasy w interfejs oczekiwany przez klienta. Role:

- **Cel** (Target, `PaymentGateway`) – interfejs zdefiniowany z punktu widzenia klienta, w pojęciach sklepu;
- **Adaptowany** (Adaptee, `BankXmlClient`, `PayApi`) – kod dostawcy, którego nie zmienimy;
- **Adapter** (`BankXmlGateway`, `PayApiGateway`) – implementuje cel i tłumaczy każde wywołanie.

W Javie stosuje się adapter **obiektowy** (trzyma referencję do adaptowanego), bo klasa ma jedną nadklasę, a adaptowanego można w teście podmienić. Dla porównania: **Fasada** tworzy nowy, prostszy interfejs całego podsystemu, **Dekorator** zachowuje interfejs i dodaje zachowanie, a **Adapter** zmienia interfejs bez dodawania zachowania.

Adapter tłumaczy więcej niż nazwy metod: jednostki (złote ↔ grosze), precyzję, strefy czasu, `null` i puste kolekcje oraz sposób zgłaszania błędów (status w odpowiedzi i wyjątek stają się jednym wynikiem w języku klienta). Adaptery na granicy z systemami zewnętrznymi tworzą **warstwę antykorupcyjną** (punkt 9.5).

## Sytuacja

`PaymentService.charge` ma kod ze slajdu: gałąź banku liczy grosze, skleja XML i szuka `<status>OK</status>`, a gałąź PayApi podaje złote i łapie `PaymentDeclinedException`. Odmowa jest w obu gałęziach zapisywana do dziennika na dwa różne sposoby.

Sklep chce dodać trzeciego operatora (BLIK). Dziś to trzecia gałąź w tej samej metodzie, a test logiki zamówienia musi udawać dwa protokoły dostawców naraz.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s10 0 1` (0 = start).

0. **Najpierw testy charakteryzujące.** `OrderPaymentsContractTest` zapisuje, co dokładnie dostaje każdy dostawca (dokument XML, kwota, waluta, referencja) i co trafia do dziennika odmów. Zwróć uwagę na wartości brzegowe: `12.345`, odpowiedź banku bez powodu, awarię techniczną PayApi i dostawcę `null`.
1. **Cel w języku klienta (`step1`).** Powstają `PaymentGateway` i `PaymentResult` (przyjęta albo odrzucona z powodem). Gałęzie wychodzą do metod `chargeBankXml`/`chargePayApi` o sygnaturze celu, a `charge` wybiera `this::chargeBankXml` albo `this::chargePayApi`. Zapis odmowy jest teraz w jednym miejscu, po wywołaniu celu.
   **Dlaczego:** to najmniejszy element wzorca. Interfejs od razu ma implementacje – referencje do starego kodu – więc zachowanie nie może się zmienić.
2. **Adapter banku (`step2`).** Metoda `chargeBankXml` przechodzi do `BankXmlGateway(BankXmlClient)`.
   **Dlaczego:** jeden dostawca naraz. Cała wiedza o groszach i statusie XML jest w jednej klasie.
3. **Adapter PayApi (`step3`).** Metoda `chargePayApi` przechodzi do `PayApiGateway(PayApi)` – kod ze slajdu.
   **Dlaczego:** `PaymentService` nie zna już żadnego protokołu dostawcy.
4. **Wybór w jednym miejscu (`step4`).** `PaymentGateways.forProvider(...)` wybiera adapter, a `PaymentService` dostaje gotowy `PaymentGateway` w konstruktorze (pakietowym; publiczny konstruktor deleguje).
   **Dlaczego:** nowy dostawca to nowy adapter i jedna linia w `forProvider`. Moment wyboru przesunął się z wywołania do konstrukcji, ale dostawca był polem `final`, więc zachowanie jest to samo.

## Na co uważać

- **Precyzja należy do kontraktu dostawcy.** Ścieżka banku odrzuca `12.345` już po naszej stronie, przez `longValueExact` (`ArithmeticException`, bank nie jest wołany), a PayApi dostaje `12.345` bez zmian. „Ujednolicenie” przez zaokrąglenie albo przeliczenie na grosze we wspólnym kodzie zmienia obie ścieżki. Łapią to `subGroszAmountIsRejectedBeforeCallingBank` i `payApiGetsAmountUnchanged`.
- **Odmowa to nie awaria.** Adapter PayApi łapie tylko `PaymentDeclinedException`. Złapanie `RuntimeException` zamieni timeout w „klient odrzucony” – `technicalFailurePropagates`. Powód odmowy to `reasonCode()`, a nie `getMessage()` – `declineExceptionBecomesFalseWithReason`.
- **Wartość nieznana w wyborze.** Stary `if/else` kierował każdego dostawcę innego niż `BANK_XML`, także `null`, do PayApi. `switch (provider)` w `forProvider` rzuci `NullPointerException` przy tworzeniu usługi – `nullProviderFallsBackToPayApi`. Jeśli brak konfiguracji ma być błędem, to decyzja właściciela i osobny commit.
- **Adapter nie doda właściwości, której dostawca nie ma.** Żaden z dostawców nie chroni przed podwójnym obciążeniem przy ponowieniu żądania, więc `PaymentGateway` nie może tego obiecywać. Idempotencja wymagałaby osobnego mechanizmu (zapisu identyfikatorów operacji) – to nowa funkcja, nie refaktoryzacja.
- **Kiedy adapter to zbędna warstwa.** Gdyby obie klasy były nasze i różniły się tylko nazwami metod, wystarczyłaby zmiana nazwy (punkt 4.4).

## Testy

- `OrderPaymentsContractTest` (abstrakcyjny) używa fałszywek obu dostawców zapisujących wywołania w `EventLog` i dziennika odmów. Grupy `@Nested`: bank XML, PayApi, wybór dostawcy.
- Wszystkie testy przechodzą we wszystkich wariantach – zmienia się tylko struktura. `StartTest` … `Step4Test` podają tylko konstruktor wariantu.

## Efekt

`PaymentService` rozmawia z jednym interfejsem w języku sklepu. Trzeci operator to nowa klasa adaptera i jedna linia w `PaymentGateways`. Test logiki zamówienia może użyć prostej fałszywki `PaymentGateway` zamiast udawać XML banku.

## Pytanie kontrolne

Dlaczego interfejs celu `PaymentGateway` nie może obiecywać ochrony przed podwójnym obciążeniem, skoro „ujednolica” obu dostawców? Gdzie powinna się znaleźć taka ochrona, jeśli biznes jej potrzebuje?

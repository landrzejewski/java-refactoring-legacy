# m6/s11 – Panel zaplecza: dyspozytor warunkowy zastąpiony Poleceniem

**Slajdy:** 6.11 (Dyspozytor warunkowy · Wzorzec Polecenie · Zastąpienie dyspozytora warunkowego Poleceniem · Granice zastosowania mapy poleceń) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Replace Conditional Dispatcher with Command (Kerievsky), Extract Method, wzorzec Polecenie (GoF)
**Kod:** `start/BackOfficeRequestHandler.java` · kontrakt (nie zmieniaj): `BackOffice`, `Orders`, `Payments`, `Invoices`, konstruktor `BackOfficeRequestHandler(Orders, Payments, Invoices)`
**Test:** `scripts/warsztat.sh test m6/s11` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Dyspozytor warunkowy (conditional dispatcher) to warunek, który po nazwie żądania wybiera kod do wykonania. Problemem staje się wtedy, gdy gałęzie zawierają całą obsługę: metoda rośnie z każdym żądaniem, łączy niezwiązane operacje i nie da się przetestować jednej obsługi osobno. Zbioru żądań nie można też rozszerzyć w czasie działania.

Polecenie (Command) zamienia żądanie w obiekt. Role:

- **Polecenie** (`Action`) – interfejs z metodą `execute`;
- **Polecenie konkretne** (`CreateOrder`, `CancelOrder`, `IssueInvoice`) – obsługa jednego rodzaju żądania;
- **Odbiorca** (`Orders`, `Payments`, `Invoices`) – obiekty wykonujące właściwą pracę;
- **Wywołujący** (`BackOfficeRequestHandler.handle`) – uruchamia polecenie, nie wiedząc, co ono robi;
- **Klient** (konstruktor handlera) – tworzy polecenia i rejestruje je w mapie.

`Action` ma jedną metodę, więc proste polecenia mogłyby być lambdami. Osobne klasy mają sens, bo każde polecenie ma własne zależności i własne testy.

## Sytuacja

`handle(action, params)` to łańcuch `if ("CREATE_ORDER".equalsIgnoreCase(action))` z pełnymi ciałami trzech akcji: walidacja i utworzenie zamówienia, anulowanie ze zwrotem, wystawienie faktury. Dochodzą kolejne akcje (zwrot częściowy, zmiana adresu), a każda wydłuża tę samą metodę. Żeby przetestować anulowanie, trzeba przejść przez dyspozytor i znać parametry pozostałych akcji.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s11 0 1` (0 = start).

0. **Najpierw testy charakteryzujące.** `BackOfficeContractTest` zapisuje odpowiedź i skutki każdej akcji oraz – zanim ktokolwiek dotknie warunku – jak dopasowywana jest nazwa: małe litery, nazwa nieznana, `null`, nazwa ze spacją, tureckie ustawienia regionalne.
1. **Gałęzie do metod (`step1`).** `createOrder`, `cancelOrder`, `issueInvoice` – każda `String x(Map<String, String> params)`.
   **Dlaczego:** Extract Method to najbezpieczniejszy ruch, a wspólna sygnatura to przyszły interfejs polecenia.
2. **Metody do klas poleceń (`step2`).** Powstaje `Action` i trzy polecenia konkretne z własnymi odbiorcami. Gałęzie wołają `new CreateOrder(orders).execute(params)`.
   **Dlaczego:** każda obsługa ma swoją klasę i swoje zależności. `CancelOrder` nie wie nic o fakturach.
3. **Rejestracja w mapie (`step3`).** Konstruktor składa `Map.of("CREATE_ORDER", ..., ...)`, gałęzie sięgają do mapy po stałej nazwie. Warunek jeszcze zostaje.
   **Dlaczego:** rejestracja i wyszukiwanie to dwa różne ryzyka – rozdzielone, łatwiej wskazać, który ruch zepsuł test.
4. **Wyszukiwanie zamiast warunku (`step4`).** `actions.get(name.toUpperCase(Locale.ROOT))` z jawną obsługą `null` i dotychczasową odpowiedzią `"unknown action: " + name`.
   **Dlaczego:** nowa akcja to nowa klasa i jeden wpis w mapie. Mapa wiernie zastępuje warunek, bo każdy warunek porównywał nazwę z jedną stałą, a nazwy się nie powtarzały.

## Na co uważać

- **Wielkość liter.** Stary kod używał `equalsIgnoreCase`. Mapa bez normalizacji klucza nie znajdzie `cancel_order` – `lowerCaseNameWorks`.
- **`Locale.ROOT`.** `"issue_invoice".toUpperCase()` w ustawieniach tureckich daje `"İSSUE_İNVOİCE"`. Łapie to `lowerCaseNameWorksInTurkishLocale`, który na czas testu zmienia domyślne `Locale`.
- **`null`.** `"X".equalsIgnoreCase(null)` daje `false`, ale `name.toUpperCase(...)` i `Map.of(...).get(null)` rzucają `NullPointerException`. Odpowiedź `unknown action: null` trzeba zachować jawnie – `nullNameIsUnknownAction`.
- **Nie normalizuj „lepiej” niż stary kod.** Dodanie `strip()` zmieni odpowiedź dla `"CANCEL_ORDER "` – `nameWithTrailingSpaceIsUnknown`. Jeśli panel ma przycinać nazwy, to osobna zmiana zachowania.
- **Kolejność skutków w poleceniu.** `CancelOrder` najpierw zwraca pieniądze, potem anuluje – `refundsPaidOrderBeforeCancelling`.
- **Granice mapy.** Gdyby gałęzie sprawdzały prefiks nazwy albo wartość parametru, o wyniku decydowałaby kolejność warunków. Mapa jej nie odtworzy – wtedy Łańcuch zobowiązań (ćwiczenie ex11).
- **Polecenie nie daje za darmo kolejkowania, ponawiania ani cofania.** Każda z tych funkcji to dodatkowy mechanizm i rozszerzenie zachowania.
- **Kiedy to przesada.** Dla kilku stabilnych akcji obsługiwanych jedną linią `switch` jest czytelniejszy niż osobne klasy.

## Testy

- `BackOfficeContractTest` (abstrakcyjny) z `FakeBackend` (odbiorcy w pamięci, skutki w `EventLog`). Grupy `@Nested`: każda akcja osobno i „dopasowanie nazwy akcji”.
- Wszystkie testy przechodzą w każdym wariancie. Testy z grupy `Dispatch` są zielone „za darmo” w start i krokach 1–3 – czerwienieją dopiero przy naiwnym kroku 4, i po to są.

## Efekt

Nowa akcja (np. `PARTIAL_REFUND`) to nowa klasa polecenia z własnym testem i jeden wpis w mapie. `handle` ma dwie linie i się nie zmienia. Polecenia można też zarejestrować dynamicznie (np. moduł faktur dokłada swoje) albo opakować wspólnym dziennikiem audytu.

## Pytanie kontrolne

Kiedy mapa poleceń NIE zastępuje wiernie łańcucha `if/else`? Podaj dwa rodzaje warunków, przy których o wyniku decyduje kolejność sprawdzania.

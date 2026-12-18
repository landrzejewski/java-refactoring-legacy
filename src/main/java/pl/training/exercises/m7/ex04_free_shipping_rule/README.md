# m7/ex04 – Darmowa dostawa liczona w koszyku, w kasie i na fakturze

**Do sceny:** m7/s04 · **Slajdy:** 7.4
**Technika:** Remove Duplication (DRY jako wiedza), Extract Function, klasyfikacja różnic między kopiami
**Kod:** `start/CartPreview.java`, `start/CheckoutSummary.java`, `start/InvoiceDraft.java` · kontrakt (nie zmieniaj): `CartView`, `CheckoutView`, `InvoiceView`, konstruktory bezargumentowe
**Test:** `mvn -q test -Dtest='pl.training.exercises.m7.ex04_free_shipping_rule.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Regulamin sklepu mówi: „dostawa gratis przy zamówieniu powyżej 200 zł, w przeciwnym razie 14,99 zł”. Reguła jest zapisana trzy razy i za każdym razem inaczej:

- w podglądzie koszyka przez `compareTo(...) > 0`,
- w podsumowaniu przed płatnością przez `!(... <= 0)` i flagę `free`,
- na fakturze przez `subtract(...).signum() > 0`.

Marketing chce na święta obniżyć próg do 150 zł. Dziś trzeba znaleźć trzy miejsca, a wyszukiwarka nie pomoże, bo w jednym próg to `"200"`, a w drugim `"200.00"`.

W tych samych klasach są też dwa terminy po 14 dni: okno odstąpienia od umowy (`CartPreview`) i termin płatności faktury (`InvoiceDraft`).

## Zadanie

Wydziel regułę darmowej dostawy do jednego miejsca i przełącz na nią wszystkie trzy klasy. Nie zmieniaj żadnego wyniku: ani granicy 200,00 / 200,01, ani tekstu pozycji faktury. Terminów 14-dniowych nie łącz.

## Kroki

1. **Przeczytaj `FreeShippingContractTest`.** Każde miejsce ma własne testy z granicą 200,00 (płatna) i 200,01 (gratis).
   **Dlaczego:** to krok 1 ze slajdu. Bez testów granicy nie wiesz, czy trzy zapisy naprawdę wyrażają tę samą regułę.
2. **Doprowadź trzy zapisy do tej samej postaci**, np. `goodsValue.compareTo(THRESHOLD) > 0`. Uruchom testy po każdej klasie.
   **Dlaczego:** dopiero ten sam zapis pokazuje różnice. Sprawdź, czy któraś kopia nie ma `>=` zamiast `>`.
3. **Sklasyfikuj różnice.** Styl zapisu jest różnicą przypadkową. Napis „(gratis)” na fakturze to prezentacja, więc zostaje w fakturze, a nie w regule. Terminy 14-dniowe to w ogóle nie jest ta reguła.
   **Dlaczego:** różnica celowa zostaje jawnie w swoim miejscu. Nie zamieniaj jej w parametr wspólnej metody.
4. **Utwórz klasę reguły** (np. `FreeShipping.costFor(goodsValue)`) i przełączaj klasy po jednej, z testami po każdym przełączeniu.
   **Dlaczego:** jedno przełączenie, jeden przebieg testów. Wiadomo, które przełączenie coś zepsuło.

## Na co uważać

- **14 dni to nie 14 dni.** Okno zwrotu wynika z ustawy o prawach konsumenta, a termin płatności z regulaminu B2B. Dziś mają tę samą wartość, ale zmieniają się z różnych powodów, więc to różna wiedza (slajd 7.4). Wspólna stała `FOURTEEN_DAYS` albo `DEFAULT_TERM_DAYS` jest złą abstrakcją. Łapie ją test `deadlinesAreSeparateKnowledge`.
- **Granica progu.** Napisanie `>=` przy ujednolicaniu oznacza darmową dostawę przy dokładnie 200,00 zł. Łapią to testy `exactlyThreshold*`.
- **Parametr logiczny „dla faktury”** (np. `costFor(value, boolean withLabel)`) wciąga prezentację do reguły. Napis zostaje w `InvoiceDraft`.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone. W Twoim kodzie start, po przeniesieniu, `StartTest` też ma przejść.
- Próg 200 zł występuje w kodzie dokładnie raz (`thresholdHasSingleRepresentation` w `SolutionTest`).
- `RETURN_WINDOW_DAYS` i `PAYMENT_TERM_DAYS` to dwie stałe w dwóch klasach.
- Żadna metoda reguły nie ma parametru logicznego.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`: `FreeShipping` to jedyne miejsce progu i kosztu. Zwróć uwagę na dwie rzeczy:

- komentarze przy obu 14-dniowych stałych mówią, dlaczego ich NIE połączono;
- metoda `isFree` jest zdefiniowana przez `costFor`, więc nie ma drugiej definicji tej samej reguły.

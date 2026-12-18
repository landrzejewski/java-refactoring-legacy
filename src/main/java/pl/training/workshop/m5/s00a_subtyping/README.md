# m5/s00a – Faktura archiwalna, która dziedziczy po fakturze tylko dla `total()`

**Slajdy:** 5 (bez numeru) – Dziedziczenie implementacji i podtypowanie · Podtyp behawioralny i zasada podstawienia Liskov
**Technika:** rozdzielenie dziedziczenia implementacji od podtypowania: wspólny współpracownik zamiast klasy bazowej (Extract Class, Fowler; „kompozycja nad dziedziczeniem”, GoF), test kontraktowy sprawdzający zasadę podstawienia (Liskov, Wing)
**Kod:** `start/ArchivedInvoice.java`, `start/Billing.java` · kontrakt (nie zmieniaj): `InvoiceOperations`, `ArchiveEntry`, `BillingOperations`, `Mailbox`; konstruktory `Invoice`, `ArchivedInvoice`, `InvoiceSender`, `Billing`
**Test:** `scripts/warsztat.sh test m5/s00a` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

`extends` w Javie łączy dwa mechanizmy:

- **dziedziczenie implementacji** – podklasa dostaje pola i metody klasy bazowej;
- **podtypowanie** – obiekt podklasy można przekazać wszędzie tam, gdzie oczekiwany jest obiekt klasy bazowej.

Wspólny kod uzasadnia tylko pierwszy mechanizm, ale `extends` zawsze daje oba. Dlatego przed zmianą hierarchii zadaje się dwa osobne pytania: czy klasy mają wspólny kod? czy są wariantami jednego pojęcia, które klienci mogą traktować jednakowo? Na pierwsze wystarczy wspólny współpracownik. Dziedziczenie ma sens dopiero przy odpowiedzi „tak” na drugie.

Zasada podstawienia Liskov: S jest podtypem T, jeśli obiekt S można użyć w każdym programie napisanym dla T bez naruszenia jego poprawności. Liskov i Wing opisują to kontraktem: podtyp nie wzmacnia warunków wstępnych, nie osłabia warunków końcowych i zachowuje niezmienniki. Kompilator sprawdza tylko sygnatury. Zachowanie sprawdza **test kontraktowy**: jeden zestaw testów dla typu bazowego, uruchamiany dla każdego podtypu i wołający metody **przez typ bazowy**.

## Sytuacja

Faktury z lat ubiegłych importujemy ze starego systemu do raportów. Ktoś potrzebował `total()` i napisał:

```java
public class ArchivedInvoice extends Invoice implements ArchiveEntry {
    @Override public void markSent()              { throw new UnsupportedOperationException(...); }
    @Override public void correct(BigDecimal amt) { throw new UnsupportedOperationException(...); }
}
```

Archiwalna faktura stała się fakturą dla całego systemu. `Billing` trzyma ją w tym samym `List<Invoice>` co faktury sprzedaży, a `InvoiceSender.send(Invoice)` przyjmuje ją bez słowa sprzeciwu kompilatora. Klasa broni się wyjątkami (wzmocniony warunek wstępny), więc każdy klient musi pamiętać o `instanceof ArchivedInvoice`: dziś są dwa takie miejsca, jutro ktoś napisze trzecie i zapomni o sprawdzeniu.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s00a 0 1`.

0. **Najpierw test kontraktowy.** Grupa „kontrakt faktury dla każdego podtypu (Liskov)” w `SubtypingContractTest` zbiera wszystkie obiekty, które system pozwala traktować jak fakturę, i dla każdego woła `correct` i `InvoiceSender.send(Invoice)` przez typ bazowy. W start, step1 i step2 jest pomijana z powodem podanym w hooku `knownContractViolation()` (odpowiednik `@Disabled("...")`). Odpowiedź na pytanie „czy archiwalna faktura to wariant faktury?” brzmi więc: nie.
1. **Klienci przestają traktować archiwum jak faktury (`step1`).** `Billing` trzyma archiwum w osobnej liście `List<ArchivedInvoice>`. Pętle `sendPending` i `archiveTotal` nie potrzebują już `instanceof`.
   **Dlaczego:** najpierw zmniejszamy liczbę miejsc, które korzystają z podtypowania. Gdyby od razu usunąć `extends`, `register.add(archived)` przestałby się kompilować w tym samym kroku co zmiana klasy.
2. **Wspólny kod do współpracownika (`step2`).** Suma pozycji trafia do pakietowej klasy `InvoiceLines`, a `Invoice.total()` z niej korzysta. `ArchivedInvoice` jeszcze dziedziczy.
   **Dlaczego:** to odpowiedź na pierwsze pytanie ze slajdu. Wspólny kod dostaje własne miejsce, które nie wymaga podtypowania (Extract Class, punkt 4.6).
3. **Usunięcie `extends` (`step3`).** `ArchivedInvoice` jest `final`, ma własne pola `number`, `fiscalYear` i `InvoiceLines`. Znikają nadpisania rzucające `UnsupportedOperationException` i sprawdzenie `instanceof` w `InvoiceSender`.
   **Dlaczego:** podtypowanie znika razem z dziedziczeniem. Wysłanie archiwalnej faktury jest teraz błędem kompilacji, a nie wyjątkiem w czasie działania, i żaden przyszły klient nie musi o nim pamiętać. Test kontraktowy przechodzi bez wyjątków.

## Na co uważać

- **Usunięcie filtra, zanim archiwum opuści rejestr faktur.** Kto w start „posprząta” `instanceof ArchivedInvoice ||` w `sendPending`, wyśle archiwum do `InvoiceSender`, który rzuci `IllegalArgumentException`. Łapie to `sendPendingSkipsArchive`. Filtr może zniknąć dopiero wtedy, gdy rejestr ma typ, który archiwum wyklucza (krok 1).
- **Jeszcze jedno nadpisanie z wyjątkiem.** Gdy nowa metoda `Invoice` (np. `cancel()`) nie ma sensu dla archiwum, kusi kolejne `throw new UnsupportedOperationException()`. Każde takie nadpisanie wzmacnia warunek wstępny i łamie kontrakt typu bazowego; test kontraktowy dla wszystkich podtypów pokazuje to od razu.
- **Kompilator nie pilnuje zachowania.** `ArchivedInvoice extends Invoice` kompiluje się poprawnie. Błąd wychodzi tylko w teście wołającym obiekt przez typ bazowy (`archivedPassedAsInvoiceIsRejectedOnlyAtRuntime`, `everySubtypeCanBeSent`). Test wołający `ArchivedInvoice` przez jej własną klasę niczego by nie wykazał.
- **Kolejność kroków 1 i 3.** Odwrotna kolejność (najpierw usunięcie `extends`) zmusza do zmiany klasy i wszystkich klientów naraz – to duży krok bez testów pośrednich.

## Testy

- `SubtypingContractTest` (abstrakcyjny) ma trzy grupy: faktura sprzedaży (suma, korekta, wysyłka, druga wysyłka z komunikatem), archiwum (suma, raport roczny, pomijanie archiwum w `sendPending`) i kontrakt faktury dla każdego podtypu.
- `archivedPassedAsInvoiceIsRejectedOnlyAtRuntime` działa tylko wtedy, gdy archiwalna faktura jest podtypem `Invoice` (start–step2). W step3 jest pomijany przez `assumeTrue`, bo takiego wywołania nie da się już skompilować – to zamierzony efekt sceny.
- Grupa „kontrakt faktury” jest pomijana w start–step2 przez hook `knownContractViolation()` nadpisany w `StartTest`, `Step1Test` i `Step2Test`. W `Step3Test` hook ma wartość domyślną (`null`) i testy działają.
- Hooki fabryk w `StartTest` … `Step3Test` różnią się tylko pakietem, więc `scripts/warsztat.sh next` nie psuje kompilacji testów.

## Efekt

Faktura sprzedaży i faktura archiwalna dzielą kod (`InvoiceLines`), ale nie typ. Klienci `Invoice` nie muszą znać archiwum, a nowa operacja na fakturze (np. anulowanie) nie wymaga decyzji „co z archiwalną?”.

## Pytanie kontrolne

Jakie dwa osobne pytania trzeba zadać przed użyciem `extends` i która odpowiedź uzasadnia dziedziczenie, a która tylko wspólnego współpracownika?

# m2/s08 – Dzienny raport sprzedaży: od kodu, którego nie da się uruchomić, do trzech szwów w konstruktorze

**Slajdy:** 2.8 (Separacja i obserwacja · Szew i punkt aktywacji · Rozrywanie zależności · Podstawowe techniki rozrywania zależności · Wprowadzanie szwu w kodzie bez testów)
**Technika:** Extract and Override Call, Parameterize Constructor, Extract Interface, Introduce Instance Delegator (Feathers, „Praca z zastanym kodem”, rozdz. 25); zachowanie sygnatur (preserve signatures)
**Kod:** `start/DailySalesReport.java` (dokładnie kod ze slajdu), `start/SalesDatabase.java`, `start/SmtpMailer.java` · kontrakt (nie zmieniaj): `SalesReport`, `Sale`, publiczny konstruktor `DailySalesReport()`
**Test:** `scripts/warsztat.sh test m2/s08` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Feathers podaje dwa powody rozrywania zależności:

- **separacja**: kodu nie da się uruchomić w teście (baza, sieć);
- **obserwacja**: kod działa, ale jego skutku test nie widzi (mail na serwerze SMTP).

**Szew** to miejsce, w którym można zmienić zachowanie programu bez edytowania kodu w tym miejscu. Każdy szew ma **punkt aktywacji**, w którym zapada decyzja, które zachowanie zostanie użyte. W Javie podstawowy jest szew obiektowy: wywołanie metody na obiekcie otrzymanym z zewnątrz. **`new` i wywołanie statyczne szwami nie są.**

Podstawowe techniki:

| technika | kiedy |
| --- | --- |
| Parameterize Method / Constructor | klasa tworzy zależność operatorem `new` |
| Extract Interface | zależnością jest klasa, której nie da się utworzyć w teście |
| Introduce Instance Delegator | kod woła metodę statyczną |
| Extract and Override Call | kłopotliwe jest jedno wywołanie |
| Subclass and Override Method | zmiana konstruktora jest na razie zbyt ryzykowna |

Pierwszy szew powstaje bez testu, więc stosuje się **zachowanie sygnatur** i oparcie na kompilatorze. Kolejność:

1. Nazwij chronione zachowanie.
2. Wprowadź najmniejszy szew.
3. Napisz test.
4. Zastąp rozwiązania przejściowe docelowymi.

Antywzorce: interfejs dla każdej klasy, globalny rejestr usług, poszerzanie widoczności pól tylko dla testu.

## Sytuacja

```java
public void send() {
    SalesDatabase db = new SalesDatabase();               // połączenie z bazą produkcyjną
    LocalDate today = LocalDate.now();                    // zegar systemowy
    String report = format(db.salesOf(today));
    SmtpMailer.send("zarzad@example.com", report);        // wywołanie statyczne
}
```

Konstruktor `SalesDatabase` poza produkcją zgłasza wyjątek. `SmtpMailer.send` jest statyczne. Raport zależy od dnia uruchomienia. Raport tworzy harmonogram zadań przez publiczny konstruktor bezargumentowy.

Zarząd chce dodać do raportu porównanie z poprzednim dniem. Dziś nie da się napisać ani jednego testu.

## Kroki

0. **Nazwij zachowanie i miejsce obserwacji.** Zachowanie: raport z dnia bieżącego do `zarzad@example.com`. Obserwacja: treść przekazana do wysyłki. `StartTest` pokazuje stan wyjściowy:
   - `productionInstanceCannotRunInTest`: `send()` kończy się wyjątkiem bazy;
   - `publicNoArgConstructorExists`;
   - testy obserwacji są pominięte (`assumeTrue`), bo nie ma szwów.
1. **Extract and Override Call (`step1`).** Trzy kłopotliwe wywołania trafiają do metod `protected`: `loadSales(day)`, `today()`, `deliver(to, report)`. Punktem aktywacji jest podklasa testowa (anonimowa, w `Step1Test`).
   **Dlaczego:** najmniejszy szew, jaki da się wprowadzić bez testu. Wyodrębnienie metody robi IDE, a sygnatury publiczne się nie zmieniają. To **rozwiązanie przejściowe**. Wyodrębniamy cały odczyt `new SalesDatabase().salesOf(day)`, a nie samo `new`, bo podklasy `SalesDatabase` nie da się utworzyć (konstruktor rzuca).
2. **Parameterize Constructor i Extract Interface (`step2`).**
   - Powstaje interfejs `SalesSource`, który `SalesDatabase` implementuje.
   - Dochodzi konstruktor `DailySalesReport(Supplier<SalesSource>, Clock)`.
   - Konstruktor bezargumentowy zostaje i przekazuje `SalesDatabase::new` oraz `Clock.systemDefaultZone()`.
   - `loadSales` i `today` znikają.

   **Dlaczego:** pod osłoną testów z kroku 1 zastępujemy rozwiązanie przejściowe docelowym. Klasa dostaje **fabrykę**, więc baza powstaje przy każdym `send()`, jak w start.
3. **Introduce Instance Delegator (`step3`).** Interfejs `ReportSender` z metodą `send(String, String)`, zgodną z `SmtpMailer.send`, więc produkcyjną implementacją jest `SmtpMailer::send`. Konstruktor ma trzy parametry, jak na slajdzie. `deliver` znika, a z nim podklasa testowa.
   **Dlaczego:** ostatnie rozwiązanie przejściowe usunięte. `Step3Test.noProtectedTestHooksLeft` pilnuje, żeby nie wróciło.

## Na co uważać

- **Usunięcie konstruktora bezargumentowego** („teraz wszystko przez konstruktor z parametrami”). Kompilator wskaże wywołania w projekcie, ale nie harmonogram zadań, który tworzy raport przez refleksję. Łapie to `publicNoArgConstructorExists`. Oparcie na kompilatorze nie widzi wywołań, które nie powodują błędu kompilacji.
- **Gotowa baza zamiast fabryki.** Konstruktor `DailySalesReport(SalesSource db, ...)` z bazą utworzoną raz w konstruktorze bezargumentowym zmienia czas życia połączenia. Konstrukcja zaczyna rzucać wyjątek, a jedno połączenie jest używane przez wiele dni. Łapie to `databaseOpenedOnEverySend` (2 wysyłki, 2 otwarcia).
- **Szew na `new SalesDatabase()` w kroku 1** (`protected SalesDatabase openDb()`). Test nie podstawi fake'a, bo każda podklasa `SalesDatabase` woła rzucający konstruktor. Właściwym szwem jest całe wywołanie.
- **Zegar w konstruktorze.** `Clock.systemDefaultZone()` ustala strefę czasową przy tworzeniu raportu, a `LocalDate.now()` czytało ją przy każdym `send()`. Różnica ma znaczenie tylko przy zmianie strefy działającej JVM. Warto ją znać, bo to ta sama pułapka co odczyt `Locale` w konstruktorze (m2/s07).
- **Antywzorce.** Statyczny `ServiceLocator.set(SalesDatabase.class, fake)` albo pole `public static SmtpMailer mailer` ułatwiają test kosztem struktury i globalnego stanu, który trzeba czyścić między testami. Szew obiektowy w konstruktorze robi to samo bez tych kosztów.

## Testy

- `SeamsContractTest` (4):
  - `productionInstanceCannotRunInTest` i `publicNoArgConstructorExists` dla każdego kroku;
  - `reportGoesToBoardForFixedDay` i `databaseOpenedOnEverySend` od kroku 1, sterowane hookiem `hasSeams()`; na start pomijane przez `assumeTrue`.
- Hook `seamedReport(TestSalesDb, Clock, outbox)` każdy krok realizuje swoim punktem aktywacji:
  - `Step1Test`: anonimowa podklasa nadpisująca trzy metody;
  - `Step2Test`: konstruktor z fabryką i zegarem plus podklasa dla `deliver`;
  - `Step3Test`: sam konstruktor.

  Warianty nie zależą od testów.
- `Step3Test.noProtectedTestHooksLeft`: brak metod `protected` po kroku 3.
- `TestSalesDb`: dane w pamięci, licznik otwarć, zapamiętane dni.

## Efekt

Raport ma trzy szwy obiektowe w konstruktorze. Test podaje dane w pamięci, stały zegar i szpiega w miejscu wysyłki. Harmonogram zadań i zachowanie produkcyjne są bez zmian. Porównanie z poprzednim dniem to teraz zmiana w `send()` z testem, który wykonuje się w milisekundach.

## Pytanie kontrolne

Dlaczego `new SalesDatabase()` i `SmtpMailer.send(...)` nie są szwami, a `db.get().salesOf(...)` na obiekcie z konstruktora jest? Gdzie w każdym kroku sceny leży punkt aktywacji?

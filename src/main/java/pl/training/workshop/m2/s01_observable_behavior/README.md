# m2/s01 – Płatność za zamówienie: co wolno zmienić, a co należy do zachowania obserwowalnego

**Slajdy:** 2.1 (Definicja refaktoryzacji · Zachowanie obserwowalne · Granica między strukturą a zachowaniem · Refaktoryzacja a inne rodzaje zmian · Cel i moment refaktoryzacji)
**Technika:** Rename Variable / Rename Method (zmiana nazwy), Extract Method (wyodrębnienie metody), Extract Class (wyodrębnienie klasy) – Fowler, „Refaktoryzacja”, wyd. 2
**Kod:** `start/PaymentService.java`, `start/PaymentRow.java` · kontrakt (nie zmieniaj): `Payments`, `OrderBook`, `PaymentGateway`, `Mailer`, `OrderData`, `OrderLine`, `UnknownCustomerException`, `PaymentDeclinedException`, konstruktor `PaymentService(OrderBook, PaymentGateway, Mailer)`
**Test:** `scripts/warsztat.sh test m2/s01` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Refaktoryzacja (Fowler) to zmiana wewnętrznej struktury, która ułatwia zrozumienie kodu i obniża koszt zmian, **bez zmiany zachowania obserwowalnego**. Definicja stawia dwa warunki. Po zmianie program robi to samo co przed nią. Przekształcenie składa się z małych kroków, z których każdy zachowuje działanie programu.

Zachowanie obserwowalne to wszystko, co widzi kod wywołujący albo otoczenie programu:

- zwracana wartość;
- wyjątki: typ, komunikat i **moment** zgłoszenia;
- stan po operacji;
- komunikacja z innymi systemami;
- dane zapisane na zewnątrz;
- zależność od otoczenia, np. od ustawień regionalnych.

Do zachowania należy też **kolejność skutków**.

Strukturę wolno zmieniać dowolnie: metody prywatne, podział na klasy, nazwy zmiennych lokalnych. Wyjątkiem są nazwy, po które sięga refleksja, serializacja albo plik konfiguracyjny. Dla nich nazwa jest częścią danych. Nie są refaktoryzacją:

- poprawka zaokrąglenia, bo celowo zmienia wynik;
- zamiana `double` na `BigDecimal`, bo część wyników różni się o grosz;
- dodanie pamięci podręcznej, czyli optymalizacja, która może zwracać nieaktualne dane;
- zmiana nazwy w publicznej bibliotece, czyli zmiana API.

Refaktoryzację uzasadnia następna zmiana. Fowler wyróżnia refaktoryzację przygotowawczą, dla zrozumienia, drobne porządki przy okazji i (rzadko) refaktoryzację planowaną jako osobne zadanie.

## Sytuacja

`PaymentService.pay(orderId)` w jednej metodzie z jednoliterowymi nazwami (`o`, `e`, `t`, `doIt`):

```java
gw.charge(orderId, t);          // 1. obciążenie karty
doIt(e, orderId, t);            // 2. mail: "Otrzymalismy " + String.format("%.2f", t) + ...
b.markPaid(orderId);            // 3. zamówienie opłacone
rows.add(new PaymentRow(orderId, t));
```

Nagłówek eksportu CSV dla księgowości powstaje przez refleksję z nazw pól klasy `PaymentRow` (`orderId;totalGross`). Kwota w mailu zależy od domyślnych ustawień regionalnych serwera.

Zespół chce dodać płatność BLIKIEM. Zanim to zrobi, chce zrozumieć tę metodę i rozdzielić jej odpowiedzialności: najpierw refaktoryzacja dla zrozumienia, potem przygotowawcza. Ryzyko polega na tym, że każdy z sześciu rodzajów skutków da się zmienić niechcący.

## Kroki

0. **Przeczytaj `ObservableBehaviorContractTest`.** Javadoc klasy przypisuje każdemu wierszowi tabeli ze slajdu „Zachowanie obserwowalne” konkretny test. To jest kryterium „co wolno zmienić”. Przy każdym kroku zadaj pytanie: czy ten ruch może dotknąć któregoś wiersza?
1. **Rename (`step1`).** `o → order`, `e → email`, `t → gross`, `b/gw/m → book/gateway/mailer`, `doIt → sendReceipt`. Użyj polecenia IDE „Rename”, a nie „znajdź i zamień”.
   **Dlaczego:** to refaktoryzacja dla zrozumienia. Nazwy lokalne i metoda prywatna to czysta struktura, bo nikt spoza klasy ich nie widzi. Pola `PaymentRow` zostają nietknięte: ich nazwy czyta refleksja.
2. **Extract Method `computeGross` (`step2`).** Pętla po pozycjach i mnożenie przez VAT trafiają do metody prywatnej z nazwą mówiącą, co liczy.
   **Dlaczego:** obliczenie dostaje nazwę i jedno miejsce, do którego trafi np. VAT zależny od kraju. Kolejność „suma netto → jedno mnożenie → jedno zaokrąglenie” zostaje bez zmian. Zaokrąglanie każdej pozycji osobno zmieniłoby wynik o grosz.
3. **Extract Class `ReceiptMailer` (`step3`).** Treść i wysyłka potwierdzenia trafiają do osobnej klasy pakietowej. Adres klienta `PaymentService` sprawdza dalej PRZED obciążeniem i przekazuje gotowy.
   **Dlaczego:** metoda `pay` czyta się teraz jak lista skutków w kolejności z kontraktu. Płatność BLIKIEM będzie korzystać z tego samego potwierdzenia, bez kopiowania kodu.

## Na co uważać

Dwa „kuszące kroki”, które IDE wykona bez ostrzeżenia, a testy odrzucą:

- **Rename pola `totalGross` na `grossTotal` w `PaymentRow`** („ładniej po angielsku”). IDE poprawi wszystkie odwołania, kod się skompiluje, a nagłówek CSV zmieni się na `orderId;grossTotal`. Import w systemie księgowym przestanie działać. Łapie to `csvHeaderComesFromFieldNames`. Nazwa, po którą sięga refleksja, należy do zachowania (slajd „Granica między strukturą a zachowaniem”).
- **Przestawienie maila przed obciążenie karty** („najpierw komunikacja z klientem, potem płatność”). Przy odmowie klient dostaje potwierdzenie płatności, której nie było. Łapią to `chargeOnceThenOneMailThenMarkPaid` (kolejność) i `declinedPaymentLeavesOrderUnpaidAndSendsNoMail` (brak maila po odmowie).

Pozostałe pułapki:

- **Moment wyjątku.** Gdyby w kroku 3 `ReceiptMailer` sam szukał adresu klienta w `OrderBook`, wyjątek `UnknownCustomerException` miałby ten sam typ i komunikat, ale pojawiłby się PO obciążeniu karty. Łapie to `unknownCustomerFailsBeforeAnyEffect`.
- **Ustawienia regionalne.** „Uporządkowanie” `String.format("%.2f", gross)` na `String.format(Locale.ROOT, ...)` albo `gross.toPlainString()` zmienia treść maila na serwerze z niemieckimi albo polskimi ustawieniami. Łapie to `mailAmountFollowsDefaultLocaleGermany`. Ujednolicenie formatu może być dobrym pomysłem, ale jako osobna, świadoma zmiana zachowania, a nie część refaktoryzacji.
- **Zaokrąglenie.** Przy Extract Method łatwo zaokrąglać każdą pozycję. Dla 2 × 45.00 + 9.99 wynik się nie zmieni, ale dla innych danych tak. Test `returnsGrossRoundedOnce` sprawdza wartość z groszami (122.9877 → 122.99). Pełna ochrona wymagałaby przypadku, w którym zaokrąglenia się różnią. To dobre ćwiczenie na czułość testu (punkt 2.3).
- **`getDeclaredFields()`** nie gwarantuje kolejności pól (dokumentacja `Class.getDeclaredFields`: „not in any particular order”). HotSpot zwraca kolejność deklaracji, więc przestawienie pól w klasie też zmienia nagłówek.

## Testy

`ObservableBehaviorContractTest` (abstrakcyjny) zawiera 8 testów: po jednym na każdy wiersz tabeli ze slajdu 2.1, a dla wyjątków i otoczenia po dwa (`@Nested`).

Dublery zapisują skutki w `EventLog`: `charge`, `mail`, `paid`. Test kolejności porównuje całą listę. Testy ustawień regionalnych ustawiają `Locale.setDefault` i przywracają je w `@AfterEach`, bo to globalny stan JVM.

`StartTest` … `Step3Test` tylko tworzą `PaymentService` danego kroku. Ten sam zestaw przechodzi na każdym wariancie, co dowodzi, że zmieniła się tylko struktura.

## Efekt

`pay` to sześć czytelnych linii w kolejności skutków, `computeGross` to jedno miejsce reguły ceny, a `ReceiptMailer` to jedno miejsce treści potwierdzenia. Druga metoda płatności (BLIK) może z nich skorzystać.

Znane osobliwości (format kwoty zależny od serwera, nagłówek z nazw pól) zostały. Zmienia się je osobno, jako świadomą zmianę zachowania z własnym testem.

## Pytanie kontrolne

Czy zmiana nazwy pola klasy jest refaktoryzacją? Od czego to zależy? Podaj dwa mechanizmy, które czynią nazwę pola częścią zachowania obserwowalnego.

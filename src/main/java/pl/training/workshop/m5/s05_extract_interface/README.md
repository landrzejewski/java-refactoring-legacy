# m5/s05 – Faktura zależna od całego produktu: wyodrębnienie interfejsu roli `Billable`

**Slajdy:** 5.5 (Wyodrębnienie interfejsu (Extract Interface) · Mechanika i kontrakt interfejsu) oraz 5 („Przeciążanie metod a zmiana hierarchii”)
**Technika:** Extract Interface (Fowler, wyd. 1), interfejs roli (Fowler, „RoleInterface”), zasada segregacji interfejsów, test kontraktowy interfejsu
**Kod:** `start/Invoice.java`, `start/Product.java`, `start/DeliveryCharge.java` · kontrakt (nie zmieniaj): `InvoiceOperations`, `InvoiceLine`, `VatRate`; konstruktory `Invoice(number)`, `Product(sku, name, netPrice, vatRate)`, `DeliveryCharge(carrier, net)`
**Test:** `scripts/warsztat.sh test m5/s05` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Klient zależy od całej klasy, nawet gdy korzysta z dwóch jej metod. Każda zmiana klasy wymaga sprawdzenia klienta, w teście trzeba zbudować pełny obiekt, a klient nie przyjmie innych obiektów z tymi samymi operacjami. Wyodrębnienie interfejsu tworzy interfejs z operacjami potrzebnymi grupie klientów – **interfejs roli**, a nie kopię wszystkich metod klasy (zasada segregacji interfejsów, 3.2).

Mechanika: zebrać metody używane przez klientów → interfejs i `implements` w klasie oraz w innych klasach o tej samej roli → zmieniać typy u klientów po jednym.

- **`implements` gwarantuje sygnatury, nie zachowanie.** Kontrakt opisuje dokumentacja, a sprawdzają testy kontraktowe dla każdej implementacji.
- **Metoda `default`** trafia do każdej implementacji, więc korzysta wyłącznie z innych operacji interfejsu.
- **Zgodność binarna.** Zmiana typu parametru metody publicznej zmienia jej deskryptor. Klient skompilowany ze starą wersją szuka `addItem(Product)` i kończy się `NoSuchMethodError`, choć jego kod źródłowy skompilowałby się z nową wersją. Stara metoda zostaje i deleguje – a ponieważ przeciążenia mają spokrewnione typy parametrów, **obie muszą działać tak samo**.

## Sytuacja

```java
public void addItem(Product product)       { ...netPrice(), vatRate(), name()... }
public void addItem(DeliveryCharge charge) { ...ta sama budowa pozycji, inna nazwa i stała stawka... }
```

`Product` ma stany magazynowe, zdjęcia, SEO i wymiary, a faktura używa trzech jego metod. Budowa pozycji jest skopiowana w dwóch przeciążeniach. Nowy rodzaj pozycji (opakowanie prezentowe, montaż) to trzecie przeciążenie i trzecia kopia zaokrąglania.

## Kroki

0. **Przeczytaj `InvoiceItemsContractTest`.** Zwróć uwagę na zaokrąglenie połówki grosza i grupę „zgodność wejść”: test zgodności przeciążeń jest pomijany, dopóki nie ma interfejsu.
1. **Interfejs roli (`step1`).** `Billable { name(); netAmount(); vatRate(); }`. `Product` dostaje `netAmount()` (deleguje do `netPrice`), `DeliveryCharge` – `name()`, `netAmount()` i stałe `vatRate()`. Faktura bez zmian.
   **Dlaczego:** zbieramy tylko to, czego potrzebuje faktura. Dodanie `implements` nie zmienia zachowania żadnego klienta.
2. **Klient na interfejs (`step2`).** Jedna `addItem(Billable)` buduje pozycję. Stare `addItem(Product)` i `addItem(DeliveryCharge)` zostają jako `@Deprecated` i delegują przez `addItem((Billable) x)`.
   **Dlaczego:** faktura zależy od roli, nie od produktu. Stare metody chronią klientów skompilowanych z poprzednią wersją (zgodność binarna). Od tego kroku `Step2Test` sprawdza, że oba wejścia dają identyczną pozycję.
3. **Metoda `default` (`step3`).** `Billable.grossAmount()` liczy brutto z `netAmount()` i `vatRate()`. Faktura woła `item.grossAmount()`. Dochodzi test kontraktowy `BillableContractTest` dla `Product`, `DeliveryCharge` i stuba testowego.
   **Dlaczego:** reguła liczenia brutto należy do roli „pozycja na rachunku” i działa dla każdej implementacji, także napisanej za rok.

## Na co uważać

- **Usunięcie starej metody.** „Wszyscy klienci w repozytorium się kompilują” – ale klient spoza repozytorium dostanie `NoSuchMethodError`. Łapie to `oldEntryPointsStillExist` (refleksja szuka metody o starym deskryptorze).
- **Delegowanie bez rzutowania.** `addItem(Product p) { addItem(p); }` wybiera samo siebie (najbardziej szczegółowe przeciążenie) i kończy się `StackOverflowError`. Łapią to wszystkie testy produktu w `Step2Test`.
- **Przeciążenia działają różnie.** Nowa `addItem(Billable)` bez `setScale` albo z innym zaokrągleniem daje inną pozycję zależnie od typu zmiennej u klienta. Łapie to `sameLineThroughBothOverloads` (tylko od kroku 2) i `halfCentRoundsUp`.
- **`default` zależny od implementacji.** `grossAmount()` z `((Product) this).netPrice()` albo z `instanceof` działa dla produktu, a dla innych implementacji rzuca `ClassCastException`. Łapie to `BillableStubTest` (i `BillableDeliveryChargeTest`).
- **Interfejs nagłówkowy.** Interfejs ze wszystkimi metodami `Product` (`IProduct`) nie zmniejsza zależności i nie da się go sensownie zaimplementować w `DeliveryCharge`.

## Testy

- `InvoiceItemsContractTest` (abstrakcyjny): pozycja produktu, połówka grosza, pozycja dostawy, sumy mieszane, istnienie starych metod (refleksja) i zgodność przeciążeń.
- `sameLineThroughBothOverloads` używa hooka `addProductAsBillable`, nadpisanego tylko w `Step2Test` i `Step3Test` (`Billable item = new Product(...)`). W start i kroku 1 jest pomijany przez `assumeTrue` – nie ma jeszcze typu `Billable`.
- `BillableContractTest` (abstrakcyjny, tylko krok 3) z podklasami `BillableProductTest`, `BillableDeliveryChargeTest` i `BillableStubTest`. Stub to rekord z trzema wymaganymi metodami – pokazuje, że `default` korzysta wyłącznie z operacji interfejsu.
- Hooki `StartTest` … `Step3Test` dla wspólnych testów różnią się tylko pakietem.

## Efekt

Faktura zależy od trzech operacji, a nie od klasy z kilkudziesięcioma metodami. Nowa pozycja rachunku (opakowanie, montaż) to nowa implementacja `Billable` bez zmian w fakturze. W teście faktury wystarczy rekord zamiast pełnego produktu.

## Pytanie kontrolne

Dlaczego po zmianie `addItem(Product)` na `addItem(Billable)` wszystkie klienty w repozytorium się kompilują, a stary moduł zainstalowany u klienta przestaje działać? Co trzeba zostawić i jaki warunek musi to spełniać?

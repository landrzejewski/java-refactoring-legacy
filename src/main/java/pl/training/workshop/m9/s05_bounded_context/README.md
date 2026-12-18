# m9/s05 – Jeden „Product” dla trzech działów: konteksty ograniczone i warstwa antykorupcyjna

**Slajdy:** 9.5 (Kontekst ograniczony (Bounded Context) · Wyznaczanie granic kontekstów · Mapa kontekstów (Context Map) · Mapa kontekstów: tłumaczenie i integracja · Warstwa antykorupcyjna)
**Technika:** kontekst ograniczony i warstwa antykorupcyjna (Evans, „Domain-Driven Design”, część IV), Move Function, Remove Duplication (punkt 7.4)
**Kod:** `start/shared/Product.java`, `start/accounting/*Service.java` · kontrakt (nie zmieniaj): `ShopOperations`, `OrderLine`, `InvoiceLine`, `InvoiceView`, konstruktor `ShopApp()`
**Test:** `scripts/warsztat.sh test m9/s05` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

To samo słowo znaczy w różnych działach co innego. Dla katalogu produkt to nazwa, kategoria i cena katalogowa. Dla magazynu to jednostka składowania z wagą i lokalizacją. Dla księgowości to pozycja ze stawką podatku i kontem przychodu. Jedna klasa łącząca te znaczenia ma pola wszystkich działów, a każda jej zmiana wymaga uzgodnień ze wszystkimi.

**Kontekst ograniczony** (bounded context, Evans) to obszar, w którym model i pojęcia mają jedno znaczenie. W innym kontekście to samo pojęcie ma osobny model. W obrębie kontekstu obowiązuje **język wszechobecny**: księgowość mówi o stawkach (`TaxRate.REDUCED_5`), a nie o kategoriach katalogu, i tak samo nazywa to kod. Powtórzenie nazwy produktu w katalogu i na fakturze nie narusza DRY. Te nazwy zmieniają się z różnych powodów, więc są różną wiedzą (punkt 7.4).

Granice kontekstów wyznacza się według języka i odpowiedzialności, a nie według tabel: spory o definicję pojęcia, poddziedziny (główna, wspierające, ogólne), Event Storming. Pierwszy podział jest hipotezą, dlatego zaczyna się od modułów w jednym wdrożeniu, które łatwo przesunąć.

**Mapa kontekstów** nazywa relacje między nimi. Wzorce to: partnerstwo, wspólne jądro (jak najmniejsze, np. `Money`), dostawca i odbiorca, konformista, warstwa antykorupcyjna, usługa otwartego hosta, język opublikowany i osobne drogi. **Warstwa antykorupcyjna** (anticorruption layer) jest jedynym kodem odbiorcy, który zna model dostawcy. Gdy dostawca zmieni nazwę pola albo sposób kategoryzowania, zmienia się tylko tłumacz. **Konformista** przyjmuje model dostawcy bez tłumaczenia, więc godzi się na to, że każda zmiana u dostawcy dotknie jego kodu.

## Sytuacja

W `start` wszyscy używają `shared.Product`, czyli jednej klasy z polami katalogu (`name`, `category`, `listPrice`), magazynu (`weightGrams`, `location`) i księgowości (`revenueAccount`). Księgowość jest tu konformistą. Trzy usługi same zamieniają kategorię katalogu na stawkę VAT i każda zapisuje tę regułę inaczej:

```java
BigDecimal rate = switch (product.getCategory()) {        // InvoiceService
    case "books" -> new BigDecimal("0.05");
    case "food" -> new BigDecimal("0.08");
    default -> new BigDecimal("0.23");
};
if ("books".equals(product.getCategory())) { ... }      // CorrectionService
RATES.getOrDefault(product.getCategory(), "0.23")       // ProformaService
```

Zespół katalogu chce przejść na nowe kody kategorii (`C-10` zamiast `books`). Dziś to zmiana w trzech klasach księgowości i nikt nie da gwarancji, że znaleziono wszystkie.

## Kroki

0. **Przeczytaj `BoundedContextContractTest`.** Testy w grupie „stawka VAT” opisują regułę, a „granice kontekstów” podają stan bazowy zapadki dla każdego kroku. Uruchom `StartTest` i zwróć uwagę, że `SourceDependencies` widzi tylko zależności od pakietu `shared`.
1. **Własny model księgowości (`step1`).** Powstają `accounting.TaxRate` (stawki w języku księgowości) i `accounting.InvoiceItem(sku, name, taxRate, revenueAccount)`. `InvoiceService` liczy na `InvoiceItem`, ale `switch` po kategorii jest jeszcze w nim.
   **Dlaczego:** zanim przetłumaczysz obcy model, musisz mieć własny, na który go tłumaczysz. Slajd mówi, że dla księgowości produkt to pozycja ze stawką i kontem przychodu, dlatego takie pola ma `InvoiceItem`.
2. **Tłumacz katalogu (`step2`).** `accounting.CatalogTranslator` ma `itemFor(sku)` i `toInvoiceItem(Product)`. Prywatna `taxRateFor(category)` to jedyne miejsce reguły „kategoria na stawkę”. `InvoiceService` dostaje pozycje od tłumacza.
   **Dlaczego:** tłumacz to warstwa antykorupcyjna. Najpierw przełączamy jedno miejsce użycia i uruchamiamy testy (Remove Duplication, krok 4: przełączaj miejsca po jednym).
3. **Pozostałe usługi na `InvoiceItem` (`step3`).** `CorrectionService` i `ProformaService` korzystają z tłumacza i tracą własne kopie reguły. Żadna usługa księgowa nie importuje już `Product`.
   **Dlaczego:** dopiero teraz reguła jest w jednym miejscu, a model katalogu zna w księgowości wyłącznie tłumacz.
4. **Każdy kontekst ma własny model produktu (`step4`).** Pola księgowe wychodzą z `Product`. Konto przychodu trafia do `accounting.RevenueAccounts`, magazyn dostaje `warehouse.StockItem`, a katalog publikuje `catalog.CatalogProduct(sku, displayName, category, listPrice)`. `shared.Product` i `shared.ProductRepository` znikają, a `ShopApp.addProduct` rozdziela dane formularza między konteksty.
   **Dlaczego:** dopóki `Product` leży we wspólnym jądrze, każda jego zmiana dotyczy wszystkich działów. Wspólne jądro ma być jak najmniejsze. Zostaje w nim tylko `Money`.
5. **Dostawca zmienia model (`step5`).** Katalog przechodzi na wersję 2: `displayName` zmienia się w `title`, a kategorie dostają kody `C-10`, `C-20`, `C-30` i `C-99`. Zmieniają się tylko `catalog/*` i `accounting/CatalogTranslator`. `InvoiceService`, `CorrectionService`, `ProformaService` i `ShopApp` są identyczne jak w kroku 4. Sprawdź to w `scripts/warsztat.sh diff m9/s05 4 5`.
   **Dlaczego:** to jest zysk z warstwy antykorupcyjnej, pokazany w diffie. W `start` ta sama zmiana dotknęłaby trzech usług księgowych. Kontrakt przechodzi w kroku 4 (katalog v1 i jego tłumacz) i w kroku 5 (katalog v2 i jego tłumacz), więc obie wersje dają te same pozycje faktury.

## Na co uważać

- **Nieznana kategoria.** Katalog dodaje kategorie bez pytania księgowości. Jeśli tłumacz użyje `TaxRate.valueOf(category.toUpperCase())` albo `switch` bez gałęzi domyślnej, faktura za klocki (`toys`) zgłosi wyjątek. Wykrywa to `unknownCategoryUsesStandardRate`.
- **Zaokrąglenie przy przenoszeniu obliczeń.** VAT jest zaokrąglany w każdej pozycji osobno. Kusi, żeby przy przepisywaniu usług na `InvoiceItem` policzyć VAT od sumy netto, ale wtedy wynik zmieni się z 0,04 na 0,05. Wykrywa to `vatIsRoundedPerLine`.
- **Tłumacz tylko z nazwy.** Jeśli `InvoiceItem` trzyma referencję do `CatalogProduct` albo usługa księgowa woła `catalog.find(...)` obok tłumacza, model dostawcy przecieka dalej. Wykrywa to `onlyTranslatorKnowsCatalogModel`, który sprawdza każdy plik, a nie tylko moduł.
- **„Zróbmy jedną klasę `Product` porządnie”.** Wspólny model dla wszystkich działów to dokładnie problem tej sceny. Powtórzona nazwa w trzech modelach jest w porządku.
- **Wspólne jądro rośnie po cichu.** Każdy typ w `shared` jest uzgadniany ze wszystkimi. Test `sharedKernelIsSmall` dopuszcza docelowo tylko `Money`.
- **`SourceDependencies` jest tu za słabe.** Na poziomie modułów widzi tylko „accounting zależy od catalog”, a nie to, który plik zależy. Dlatego scena ma własnego pomocnika `ContextReferences`.

## Testy

- `BoundedContextContractTest` (abstrakcyjny) sprawdza:
  - stawki dla każdej kategorii, łącznie z nieznaną;
  - pozycje i sumy faktury, korekty i pro formy;
  - zaokrąglanie VAT w pozycji;
  - kartę produktu i etykietę magazynu.

  Te testy przechodzą identycznie we wszystkich sześciu wariantach.
- Grupa „granice kontekstów” to trzy zapadki (`Ratchet`). Stan bazowy podaje podklasa przez hooki `accountingForeignTypes`, `categoryRuleFiles` i `sharedKernelTypes`:
  - `StartTest`, `Step1Test`, `Step2Test` i `Step3Test` wymieniają obecne naruszenia;
  - `Step4Test` i `Step5Test` korzystają z wartości docelowych z klasy kontraktu.

  Zapadka blokuje nowe naruszenie i wymaga usunięcia z listy naruszenia już naprawionego.

## Efekt

Księgowość mówi własnym językiem (`InvoiceItem`, `TaxRate`), a model katalogu zna w niej tylko `CatalogTranslator`. Zmiana modelu katalogu, czyli inna nazwa pola albo nowe kody kategorii, to zmiana jednej klasy tłumacza. Katalog i magazyn mogą zmieniać swoje modele bez uzgodnień z księgowością.

## Pytanie kontrolne

Kiedy wybrać konformistę zamiast warstwy antykorupcyjnej i jaki koszt się wtedy akceptuje?

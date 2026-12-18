# m5/s02 – Gwarancja i data przydatności, których większość produktów nie chce: przeniesienie w dół

**Slajdy:** 5.2 (Przeniesienie w dół · Mechanika i skutki przeniesienia w dół)
**Technika:** Push Down Method, Push Down Field (Fowler), zapach Refused Bequest (Fowler, Beck)
**Kod:** `start/Product.java`, `start/GiftCardProduct.java`, `start/ProductImporter.java`, `start/ExpiryReport.java` · kontrakt (nie zmieniaj): `ProductView`, `WarrantyInfo`, `Perishable`, `CatalogOperations`, `ProductRow`, `ProductKind`; konstruktor `Catalog()`
**Test:** `scripts/warsztat.sh test m5/s02` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Klasa bazowa deklaruje operacje, które obiecuje każdy jej podtyp. Gdy operacja ma sens tylko dla części podklas, pozostałe implementują ją sztucznie – to **odrzucony spadek** (Refused Bequest). Sygnały:

- `UnsupportedOperationException` w podklasie (slajdowy `SavingsAccount.setOverdraftLimit`);
- pole klasy bazowej puste (`null`) w części obiektów;
- wywołania poprzedzone sprawdzeniem `instanceof`.

Mechanika: znajdź klientów wołających metodę przez typ bazowy → przełącz ich na typ podklasy (jeśli klient nie zna podklasy, zmień jego projekt, np. przekazuj mu obiekt podklasy) → skopiuj metodę do podklas, które jej potrzebują, i usuń z bazowej; pola przenosi się po metodach → usuń sztuczne implementacje.

**Asymetria:** metodę przeniesioną w górę klient nadal znajdzie, bo maszyna wirtualna szuka metod także w klasach nadrzędnych. Metody przeniesionej w dół nie znajdzie klient wołający ją przez typ bazowy: jego źródło przestaje się kompilować, a kod skompilowany wcześniej kończy się `NoSuchMethodError`. W bibliotece przeniesienie w dół jest zmianą niezgodną wstecz.

## Sytuacja

`Product` obiecuje każdemu produktowi gwarancję i datę przydatności:

```java
public void setWarrantyMonths(int months) { ... }              // sens tylko dla elektroniki
public boolean isExpired(LocalDate today) {                      // sens tylko dla żywności
    return expiryDate != null && today.isAfter(expiryDate);     // null poza żywnością
}
```

`GiftCardProduct` odrzuca `setWarrantyMonths` wyjątkiem, więc `ProductImporter` sprawdza `instanceof Electronics` i woła metodę na referencji `Product`. `ExpiryReport` przegląda cały katalog, bo `isExpired` ma każdy produkt. Każda nowa kategoria (np. bilety) dziedziczy dwie rzeczy, których nie chce.

## Kroki

0. **Przeczytaj `PushDownContractTest`.** Plik importu ma wspólne kolumny: karta podarunkowa ma wypełnioną gwarancję. Gwarancję i datę testy czytają przez rzutowanie na `WarrantyInfo`/`Perishable` – w start implementuje je `Product`, po przeniesieniu tylko podklasa.
1. **Klient gwarancji na typ podklasy (`step1`).** Importer tworzy `Electronics` w zmiennej typu `Electronics` i woła `setWarrantyMonths` na niej. `instanceof` znika.
   **Dlaczego:** krok 1–2 mechaniki. Gdyby od razu przenieść metodę, wywołanie przez `Product` przestałoby się kompilować.
2. **Push Down gwarancji (`step2`).** Pole `warrantyMonths`, setter i getter (z `implements WarrantyInfo`) trafiają do `Electronics`. Znika rzucające nadpisanie w `GiftCardProduct`.
   **Dlaczego:** karta podarunkowa nie musi już odrzucać spadku, bo go nie dostaje. Kompilator nie pozwoli wywołać gwarancji na karcie.
3. **Klienci daty przydatności na typ podklasy (`step3`).** `ExpiryReport.expiredNames(List<FoodProduct>, ...)`. `Catalog` zbiera żywność w osobnej liście przy imporcie (decyzja po rodzaju wiersza, nie po `instanceof`), a importer ma `toFood(row)` zwracające `FoodProduct`.
   **Dlaczego:** raport nie znał podklasy – zmieniamy jego projekt tak, by dostawał obiekty podklasy (mechanika, krok 2). Metoda jest jeszcze w `Product`, więc wszystko się kompiluje.
4. **Push Down daty przydatności (`step4`).** `expiryDate`, `setExpiryDate`, `expiryDate()` i `isExpired` (z `implements Perishable`) trafiają do `FoodProduct`. W `Product` zostaje nazwa i cena.
   **Dlaczego:** pole nie jest już puste w części obiektów. `isExpired` skopiowane bez zmian, razem z granicą `isAfter`.

## Na co uważać

- **„Uproszczenie” importera przed przeniesieniem.** Usunięcie `instanceof` i wołanie `product.setWarrantyMonths(...)` dla każdego wiersza: karta podarunkowa rzuca `UnsupportedOperationException`. Próba w start – padły wszystkie testy importu, m.in. `giftCardRowWithWarrantyImports`.
- **Granica przy kopiowaniu w dół.** Przepisanie `today.isAfter(expiryDate)` na `!today.isBefore(expiryDate)` „przy okazji” przesuwa przeterminowanie o dzień. Próba w `step4` – padły `notExpiredOnExpiryDay` i `expiredReportListsOnlyFoodPastItsDate`.
- **Usunięcie sprawdzenia `null`, zanim raport przestanie przeglądać cały katalog.** W start–step2 elektronika i karta mają `expiryDate == null`; bez sprawdzenia raport rzuca `NullPointerException` (`productsWithoutExpiryNeverExpire`).
- **Dane przed przeniesieniem pola.** Od kroku 3 importer ustawia datę tylko żywności, a raport przegląda tylko żywność. Jeśli w pliku zdarzają się daty przy innych produktach (np. ważność karty podarunkowej), przełączenie klientów i przeniesienie w dół po cichu je gubią. Kontrakt (`ProductRow`) zakłada, że takich wierszy nie ma; sprawdź to w danych, zanim przełączysz klientów.
- **Asymetria w bibliotece.** Gdyby `Product` należał do biblioteki używanej przez inne zespoły, kroki 2 i 4 łamałyby klientów wołających metody przez `Product` (błąd kompilacji, a w starym kodzie `NoSuchMethodError`). Wtedy metoda zostaje na jedno wydanie jako `@Deprecated`.

## Testy

- `PushDownContractTest` (abstrakcyjny): gwarancja elektroniki po imporcie, import wiersza karty z gwarancją, raport przeterminowanych, granica dnia przydatności, produkty bez daty w raporcie, lista katalogowa przez `Product`.
- Hook `newCatalog()` jest taki sam we wszystkich wariantach; testy działają w każdym kroku.

## Efekt

`Product` obiecuje tylko to, co ma każdy produkt. Nowa kategoria nie dziedziczy gwarancji ani daty przydatności, a kompilator nie pozwala zapytać karty podarunkowej o gwarancję.

## Pytanie kontrolne

Dlaczego przeniesienie metody w górę jest zgodne wstecz dla klientów, a przeniesienie w dół nie? Co zobaczy klient biblioteki skompilowany ze starą wersją?

# m5/s10 – Reguły rabatowe: interfejs generyczny, metoda pomostowa i zewnętrzny klient

**Slajdy:** 5 (bez numeru) – Zgodność zmian hierarchii z istniejącymi klientami · Metody pomostowe (bridge methods) i refleksja
**Technika:** jawny kontrakt zamiast odczytu sygnatur refleksją, wyodrębnienie interfejsu generycznego (punkt 5.5), stare wejście delegujące do nowego (zgodność binarna; JLS rozdz. 13, Oracle „Effects of Type Erasure and Bridge Methods”)
**Kod:** `start/DiscountRuleRegistry.java`, reguły `start/*Rule.java` · kontrakt (nie zmieniaj): `Order`, `RetailOrder`, `WholesaleOrder`, `DiscountCatalog`; konstruktor `DiscountRuleRegistry()` i metoda `register(Object)`; klasa `PromoModule` („zewnętrzna”)
**Test:** `scripts/warsztat.sh test m5/s10` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Zmiana poprawna dla kodu w repozytorium może zepsuć klientów, których kompilator nie widzi. Zgodność ma warstwy: zachowanie, źródłowa, binarna, refleksja i adnotacje, zapisane dane. Kompilacja projektu sprawdza tylko warstwę źródłową; binarną sprawdzają narzędzia porównujące wersje (japicmp, Revapi).

Parametry typów są wymazywane podczas kompilacji (type erasure). `interface DiscountRule<T extends Order> { BigDecimal apply(T order); }` w kodzie bajtowym ma metodę `apply(Order)`. Klasa `WholesaleRule implements DiscountRule<WholesaleOrder>` deklaruje `apply(WholesaleOrder)`, więc kompilator dodaje do niej syntetyczną **metodę pomostową** `apply(Order)`, która rzutuje argument i woła właściwą metodę. Kod klientów się nie zmienia, ale zmienia się zestaw metod w pliku klasy. Kod, który przegląda metody refleksją (`getDeclaredMethods()`), widzi dwie metody `apply`. Metodę pomostową rozpoznaje `Method.isBridge()`; trwałym rozwiązaniem jest jawny kontrakt, np. metoda zwracająca obsługiwany typ.

## Sytuacja

Reguły rabatowe to osobne klasy bez wspólnego typu. Rejestr ustala refleksją, dla jakiego zamówienia jest reguła:

```java
for (Method method : rule.getClass().getDeclaredMethods()) {
    if (method.getName().equals("apply") && method.getParameterCount() == 1
            && Order.class.isAssignableFrom(method.getParameterTypes()[0])) {
        registrations.add(new Registration(method.getParameterTypes()[0], rule, method));
    }
}
```

Zespół chce wprowadzić `DiscountRule<T extends Order>`, żeby reguły miały wspólny, typowany kontrakt. Naiwnie zrobione od razu, ta zmiana po cichu doda każdej regule drugą metodę `apply(Order)` – a rejestr zarejestruje regułę hurtową także dla wszystkich zamówień. Do tego rejestr ma klienta spoza repozytorium: `PromoModule` zespołu promocji, skompilowany z wywołaniem `register(Object)`.

## Kroki

0. **Najpierw testy.** `DiscountRuleContractTest` sprawdza rabaty dla zamówień przekazanych jako `Order`, listę rejestracji („reguła -> typ”), istnienie starego wejścia i to, kiedy w pliku klasy pojawia się metoda pomostowa.
1. **Jawny kontrakt `supportedType()` (`step1`).** Nowy niegeneryczny interfejs `DiscountRule` z metodą `Class<? extends Order> supportedType()`. Rejestr bierze typ z reguły i szuka dokładnie `getMethod("apply", typ)`.
   **Dlaczego:** rejestr przestaje wnioskować kontrakt z zawartości pliku klasy, którą kształtuje także kompilator. Dopiero teraz wprowadzenie generyków jest bezpieczne.
2. **Interfejs generyczny (`step2`).** `DiscountRule<T extends Order>` z `Class<T> supportedType()` i `BigDecimal apply(T order)`. Reguły implementują go z konkretnym typem, rejestr woła `rule.apply(rule.supportedType().cast(order))` bez refleksji. Metody pomostowe powstają i to przez nie wywołanie `rule.apply(...)` (po wymazaniu `apply(Order)`) trafia do `apply(WholesaleOrder)`, ale rejestr nie przegląda ich refleksją.
   **Dlaczego:** kompilator sprawdza teraz, że reguła hurtowa przyjmuje `WholesaleOrder`, a rejestr nie zależy od nazw metod.
3. **Nowe wejście, stare deleguje (`step3`).** `register(DiscountRule<?>)` dla nowych klientów; `register(Object)` zostaje jako `@Deprecated` i tylko deleguje. `PromoModule` się nie zmienia.
   **Dlaczego:** `PromoModule` skompilowany wcześniej szuka metody o deskryptorze `register(Ljava/lang/Object;)V`. Jej usunięcie albo zmiana typu parametru to `NoSuchMethodError` w czasie działania, choć cały nasz projekt się kompiluje. Oba przeciążenia mają spokrewnione typy parametrów, więc muszą działać tak samo.

## Na co uważać

- **Generyki przed jawnym kontraktem.** Kto zrobi krok 2 przed krokiem 1, zostawi rejestr skanujący `getDeclaredMethods()`. Rejestr znajdzie metodę pomostową `apply(Order)` i zarejestruje `WholesaleRule` i `LoyaltyRule` także dla `Order`. Zamówienie detaliczne trafi do mostu reguły hurtowej i rzutowanie się nie uda; zamówienie hurtowe trafi do mostu reguły lojalnościowej. Łapią to `everyRuleRegisteredForExactlyOneType`, `retailOrderDoesNotGetWholesaleDiscount` i `wholesaleOrderGetsWholesaleDiscountOnce`. Próba (reguły z `step2` wstawione do `start`): wszystkie pięć testów rabatów i rejestracji pada.
- **Filtrowanie `isBridge()` to łata, nie rozwiązanie.** Wystarczyłoby dopisać `!method.isBridge()`, ale rejestr dalej zgadywałby kontrakt z pliku klasy (adnotacje, metody syntetyczne, proxy frameworków). Jawne `supportedType()` usuwa zgadywanie.
- **`DiscountRule<Order>` nie ma mostu.** Gdy typ argumentu równa się ograniczeniu, sygnatura po wymazaniu jest ta sama. Test `bridgeMethodAppearsWithGenericInterface` pokazuje to na `BlackFridayRule`.
- **Kompilacja sprawdza tylko warstwę źródłową.** Usunięcie `register(Object)` w kroku 3 nie złamie niczego w repozytorium, jeśli przy okazji poprawimy `PromoModule`. Prawdziwy `PromoModule` leży jednak w innym repozytorium i jest już skompilowany. Pilnuje tego `oldEntryPointStillExists`, a w projekcie z bibliotekami – japicmp lub Revapi.
- **Dwa przeciążenia, jedno zachowanie.** Stare wejście ma tylko delegować. Gdyby zachowało własną logikę (np. dawny skan refleksją), reguły z `PromoModule` działałyby inaczej niż te same reguły zarejestrowane nowym wejściem. Pilnuje tego `bothOverloadsBehaveTheSame` w `Step3Test`.

## Testy

- `DiscountRuleContractTest` (abstrakcyjny): cztery testy rabatów, lista rejestracji, istnienie `register(Object)`, oraz `bridgeMethodAppearsWithGenericInterface`, który dla każdego wariantu sprawdza równoważność „reguła implementuje interfejs sparametryzowany ⇔ ma metodę pomostową `apply(Order)`”. W start i step1 obu nie ma, od step2 są oba.
- `Step3Test` ma dwa testy dodatkowe: oba przeciążenia `register` dają te same rejestracje i rabaty oraz pełną listę metod `apply` w plikach klas (`apply(Order) bridge`, `apply(WholesaleOrder)`).
- Hooki w `StartTest` … `Step3Test` różnią się tylko pakietem. W step3 to samo wywołanie `registry.register(new WholesaleRule())` wybiera nowe przeciążenie – zgodnie z regułami wyboru przeciążeń.

## Efekt

Reguła sama mówi, jakie zamówienie obsługuje, kompilator pilnuje typu argumentu, a rejestr nie zależy od tego, jakie metody syntetyczne dołoży kompilator. Zewnętrzny moduł działa bez ponownej kompilacji, a stare wejście można usunąć w kolejnym wydaniu.

## Pytanie kontrolne

Projekt kompiluje się i wszystkie testy w repozytorium przechodzą. Jakie warstwy zgodności mogły mimo to zostać naruszone przez zmianę hierarchii i czym je sprawdzić?

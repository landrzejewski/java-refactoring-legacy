# m5/ex10 – Katalog dopłat, który czyta metody reguł refleksją

**Do sceny:** m5/s10 · **Slajdy:** 5 (bez numeru) – Zgodność zmian hierarchii z istniejącymi klientami · Metody pomostowe (bridge methods) i refleksja
**Technika:** jawny kontrakt `supportedType()`, interfejs generyczny `ShippingRule<T extends Shipment>`, stare wejście delegujące do nowego
**Kod:** `start/RuleCatalog.java`, reguły `start/*Rule.java` · kontrakt (nie zmieniaj): `Shipment`, `ParcelShipment`, `PalletShipment`, `SurchargeCatalog`; konstruktor `RuleCatalog()` i metoda `register(Object)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m5.ex10_shipping_rule.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Dział wysyłek liczy dopłaty regułami: za ciężką paczkę, za rozładunek palety windą i paliwową. Reguły to osobne klasy z metodą `surcharge(...)`. `RuleCatalog` przegląda `getDeclaredMethods()` każdej reguły i z typu parametru metody `surcharge` ustala, jakich przesyłek dotyczy reguła. Ten sam katalog pokazuje w panelu listę „reguła -> obsługiwany typ”.

Zespół chce wprowadzić wspólny interfejs `ShippingRule<T extends Shipment>`, żeby kompilator pilnował typu przesyłki w regule. Moduł magazynu, budowany osobno, rejestruje reguły przez `register(Object)`.

## Zadanie

Wprowadź `ShippingRule<T extends Shipment>` tak, żeby katalog nadal stosował każdą regułę tylko do jej typu przesyłki i pokazywał dokładnie jeden typ na regułę. Moduł magazynu ma działać bez ponownej kompilacji.

Nie zmieniaj typów przesyłek, `SurchargeCatalog`, konstruktora `RuleCatalog` ani sygnatury `register(Object)`.

## Kroki

1. **Dodaj jawny kontrakt.** Każda reguła podaje `supportedType()`; katalog bierze typ z niej i szuka dokładnie `getMethod("surcharge", typ)`.
   **Dlaczego:** katalog przestaje zgadywać kontrakt z zawartości pliku klasy. Dopiero wtedy generyki są bezpieczne.
2. **Zamień kontrakt na `ShippingRule<T extends Shipment>`** z `Class<T> supportedType()` i `BigDecimal surcharge(T shipment)`. Katalog woła regułę przez interfejs: `rule.surcharge(rule.supportedType().cast(shipment))` (pomocnicza metoda generyczna „chwyta” `T`).
   **Dlaczego:** refleksja nie jest już potrzebna, a kompilator sprawdza typ przesyłki w każdej regule.
3. **Dodaj `register(ShippingRule<?>)`, a stare `register(Object)` oznacz `@Deprecated` i niech tylko deleguje.**
   **Dlaczego:** moduł magazynu jest skompilowany z deskryptorem `register(Ljava/lang/Object;)V`. Zmiana typu parametru dałaby mu `NoSuchMethodError`, choć Twój projekt by się kompilował.

## Na co uważać

- **Generyki przed jawnym kontraktem.** Jeśli zaczniesz od kroku 2 i zostawisz skan `getDeclaredMethods()`, katalog znajdzie metody pomostowe `surcharge(Shipment)` reguł paczkowej i paletowej. Zarejestruje je dla każdej przesyłki, a most reguły paczkowej rzuci `ClassCastException` dla palety. Łapią to `everyRuleListedOnce` i wszystkie testy dopłat.
- **`!method.isBridge()` to łata.** Pomaga na mosty, ale katalog dalej zgaduje kontrakt z pliku klasy.
- **`FuelRule implements ShippingRule<Shipment>` nie ma mostu** – sygnatura po wymazaniu jest ta sama. Pokazuje to `bridgeMethodAppearsWithGenericInterface`.
- **Granica wagi.** Dopłata dotyczy paczek cięższych niż 30 kg (`> 0` w `compareTo`), paczka 30 kg jej nie ma (`parcelAtLimit`).
- **Dwa przeciążenia `register`.** Stare ma tylko delegować; własna logika w nim oznaczałaby różne zachowanie dla modułu magazynu i dla nowych klientów.

## Gotowe, gdy

- `StartTest` jest zielony, a `bridgeMethodAppearsWithGenericInterface` sprawdza teraz przypadek „reguła generyczna, most istnieje”.
- `RuleCatalog` nie importuje `java.lang.reflect`.
- `register(Object)` istnieje, jest `@Deprecated` i deleguje do `register(ShippingRule<?>)`.

## Rozwiązanie

`solution/`: `ShippingRule<T>`, trzy reguły z `supportedType()` i `@Override`, `RuleCatalog` z dwoma przeciążeniami `register`. `SolutionTest` ma dodatkowy test `bothOverloadsBehaveTheSame`. Zwróć uwagę na metodę `apply(ShippingRule<T>, Shipment)` – bez niej wywołanie na `ShippingRule<?>` się nie skompiluje.

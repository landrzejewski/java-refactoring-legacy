# m5/ex06 – Klient premium, którego klasa jest kluczem w konfiguracji

**Do sceny:** m5/s06 · **Slajdy:** 5.6 oraz 5 (bez numeru) – Użycia hierarchii poza deklaracjami klas
**Technika:** Collapse Hierarchy, Replace Constructor with Factory Function
**Kod:** `start/PremiumCustomer.java`, `start/LoyaltyPoints.java`, `start/ShippingFeePolicy.java` · kontrakt (nie zmieniaj): `LoyaltyOperations`, `CustomerView`, `Tier`; konstruktor `LoyaltyProgram(Properties)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m5.ex06_premium_customer.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`PremiumCustomer extends Customer` ma tylko konstruktor, który ustawia `Tier.PREMIUM`. Poziom i tak jest polem `Customer`, więc podklasa niczego nie dodaje. Jednak jej nazwa żyje poza deklaracją:

- `ShippingFeePolicy` sprawdza `customer instanceof PremiumCustomer`;
- `LoyaltyPoints` czyta mnożnik punktów z pliku `loyalty.properties` pod kluczem `getClass().getSimpleName()`. Na produkcji plik ma klucze `Customer=1` i `PremiumCustomer=2`.

Dział marketingu chce wprowadzić poziom „gold”. Dziś oznacza to nową pustą podklasę, nową gałąź `instanceof` i nadzieję, że ktoś dopisze klucz do pliku.

## Zadanie

Usuń `PremiumCustomer`. Klient premium ma być obiektem `Customer` z poziomem `PREMIUM`, utworzonym metodą fabrykującą. Plik konfiguracyjny ani wyniki (punkty, koszt dostawy, komunikaty) nie mogą się zmienić.

## Kroki

1. **Dodaj `Customer.standard(...)` i `Customer.premium(...)`** (na razie `premium` może zwracać `new PremiumCustomer(...)`) i przełącz na nie `LoyaltyProgram`.
   **Dlaczego:** konstruktora podklasy nie da się podmienić, a fabrykę tak. Po tym kroku tylko fabryka wie o podklasie.
2. **Zastąp `instanceof PremiumCustomer` sprawdzeniem `tier() == Tier.PREMIUM`.**
   **Dlaczego:** różnica już jest w danych obiektu. Warunek na typie był tylko jej kopią.
3. **Klucz konfiguracji wyznacz z poziomu, ale zachowaj wartości z pliku** (`STANDARD → "Customer"`, `PREMIUM → "PremiumCustomer"`).
   **Dlaczego:** plik to konfiguracja produkcyjna, a nie część kodu. Kompilator nie widzi, że nazwa klasy jest w nim kluczem.
4. **Usuń `PremiumCustomer`.** Fabryka `premium` tworzy `Customer` z poziomem `PREMIUM`. Konstruktor `Customer` może być prywatny, a klasa `final`.

## Na co uważać

- **Spłaszczenie bez kroku 3.** Po usunięciu podklasy `getSimpleName()` klienta premium to `Customer`, więc dostaje mnożnik 1. Nic nie rzuca wyjątku, kod się kompiluje, klient traci połowę punktów. Łapie to `premiumEarnsDouble`.
- **Zmiana kluczy w pliku „przy okazji”.** Klucze `STANDARD`/`PREMIUM` wyglądają lepiej, ale to zmiana konfiguracji na każdym środowisku. `missingRuleNamesTheKey` pilnuje, że kod szuka dotychczasowego klucza.
- **Zgubiony warunek dostawy.** Usunięcie `instanceof` bez zastąpienia go poziomem obciąży klientów premium opłatą. Łapie to `premiumShipsFree`.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- Nie ma klasy `PremiumCustomer`, wywołań `getClass()` ani `instanceof` na klientach.
- Plik konfiguracyjny w teście (`productionRules()`) jest niezmieniony.

## Rozwiązanie

`solution/`: `Customer` jest `final`, ma prywatny konstruktor i fabryki `standard`/`premium`. `LoyaltyPoints.ruleKey(Tier)` odwzorowuje poziom na dawne nazwy klas. Zwróć uwagę, że poziom „gold” to teraz wartość enuma, wpis w `ruleKey` i wiersz w pliku – bez nowej klasy.

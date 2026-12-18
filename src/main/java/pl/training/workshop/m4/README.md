# Część 4. Podstawowe refaktoryzacje

Moduł ćwiczy elementarne przekształcenia z katalogu Fowlera: wyodrębnianie i wklejanie, zmianę nazwy, przenoszenie, wyodrębnienie klasy, hermetyzację i nazwane stałe. Z nich składają się wszystkie większe zmiany struktury. Każda scena pokazuje mechanikę w małych krokach, a przede wszystkim **granice techniki**: miejsca, w których ruch wykonany „na skróty” zmienia zachowanie, choć kod nadal się kompiluje. Każdą taką pułapkę łapie osobny test.

Zadania dla uczestników: [`zadania/04-podstawowe-refaktoryzacje.md`](../../../../../resources/zadania/04-podstawowe-refaktoryzacje.md).

## Sceny i ćwiczenia

| scena | punkt prezentacji | technika | problem w `start` | ćwiczenie |
| --- | --- | --- | --- | --- |
| [s01_extract_method](s01_extract_method/README.md) | 4.1 | Extract Method | `print` z banerem, pętlą z `continue`, wczesnym `return` i audytem między blokami | [ex01_shipping_label](../../exercises/m4/ex01_shipping_label/README.md) |
| [s02_extract_variable_constant](s02_extract_variable_constant/README.md) | 4.2 | Extract Variable, Extract Constant | formuła w jednym wyrażeniu, `customer != null && ...`, publiczna „stała” `ArrayList`, numer wyceny | [ex02_parcel_cost](../../exercises/m4/ex02_parcel_cost/README.md) |
| [s03_inline](s03_inline/README.md) | 4.3 | Inline Variable, Inline Method | `Integer productId` wybiera `remove(Object)`, metoda nadpisana w podklasie | [ex03_reservations](../../exercises/m4/ex03_reservations/README.md) |
| [s04_rename](s04_rename/README.md) | 4.4 | Rename, Change Function Declaration | `LoySrv` ze skrótami, trzy nazwy klienta, publiczne `calc`, klucz JSON i klasa w konfiguracji | [ex04_inventory_names](../../exercises/m4/ex04_inventory_names/README.md) |
| [s05_move](s05_move/README.md) | 4.5 | Move Method, Move Field | `isOverdue` w serwisie (Feature Envy), termin płatności skopiowany do faktury | [ex05_delivery_sla](../../exercises/m4/ex05_delivery_sla/README.md) |
| [s06_extract_class](s06_extract_class/README.md) | 4.6 | Extract Class | trzy pola `customer...` i zgoda marketingowa w zamówieniu, reguła SMS w notifierze | [ex06_shipment_address](../../exercises/m4/ex06_shipment_address/README.md) |
| [s07_encapsulate_field](s07_encapsulate_field/README.md) | 4.7 | Encapsulate Field, Remove Setting Method | publiczne saldo karty podarunkowej i modyfikowalna `Date` | [ex07_loyalty_points](../../exercises/m4/ex07_loyalty_points/README.md) |
| [s08_encapsulate_collection](s08_encapsulate_collection/README.md) | 4.8 | Encapsulate Collection | getter oddaje wewnętrzną listę, suma i blokada po wysyłce u klientów | [ex08_shipment_parcels](../../exercises/m4/ex08_shipment_parcels/README.md) |
| [s09_encapsulate_conditional](s09_encapsulate_conditional/README.md) | 4.9 | Decompose / Consolidate Conditional | warunek anulowania z dat dwa razy, prawie-duplikat z inną granicą | [ex09_return_eligibility](../../exercises/m4/ex09_return_eligibility/README.md) |
| [s10_named_constants](s10_named_constants/README.md) | 4.10 | Replace Magic Literal | dwie dziesiątki (limit koszyka i próg hurtu), `0.95` jako `double`, statusy jako tekst | [ex10_shipping_fees](../../exercises/m4/ex10_shipping_fees/README.md) |
| [s11_basic_sequence](s11_basic_sequence/README.md) | 4 (bez numeru) – Kolejność stosowania podstawowych technik | sześć technik po kolei | 52-liniowe `placeOrder` | [ex11_returns_sequence](../../exercises/m4/ex11_returns_sequence/README.md) |

## Refaktoryzacje automatyczne i ich granice

IntelliJ IDEA wykonuje większość technik tej części automatycznie. Analizuje program na poziomie symboli, więc wie, które wystąpienia nazwy dotyczą tej samej zmiennej, metody lub klasy, a przed zmianą sprawdza warunki, np. kolizję nazw.

| Operacja w IntelliJ IDEA | macOS | Windows i Linux |
| --- | --- | --- |
| wyodrębnienie metody | ⌥⌘M | Ctrl+Alt+M |
| wyodrębnienie zmiennej, stałej | ⌥⌘V, ⌥⌘C | Ctrl+Alt+V, Ctrl+Alt+C |
| wklejenie (Inline) | ⌥⌘N | Ctrl+Alt+N |
| zmiana nazwy, przeniesienie | ⇧F6, F6 | Shift+F6, F6 |
| lista refaktoryzacji w danym miejscu (Refactor This) | ⌃T | Ctrl+Alt+Shift+T |
| użycia symbolu (przed wklejeniem, przeniesieniem) | ⌥F7 | Alt+F7 |

**Czego narzędzie nie widzi** (sceny, w których to sprawdzamy):

- nazw zapisanych tekstem w konfiguracji i wywołań przez refleksję (`Class.forName`): s04;
- kluczy w serializacji JSON i CSV, wyprowadzanych z nazw pól albo metod `getX()`: s04, s07, ex04, ex07;
- odwzorowania JPA (nazwy kolumn, zapytania JPQL), konfiguracji trzymanej na serwerach albo w bazie, zapytań w monitoringu (tylko README s04).

IDE nie ocenia też **znaczenia** zmiany. Te decyzje należą do nas:

- typ zmiennej, która znika, wybierał przeciążenie (s03);
- metoda, którą wklejamy, jest nadpisana (s03);
- wyrażenie ma skutek uboczny albo zależy od czasu (s02, ex02);
- przeniesione pole współdzielone przez wiele obiektów zmienia znaczenie danych (s05);
- dwie równe liczby to dwie różne decyzje (s10).

## Jak pracować

- `scripts/warsztat.sh test m4/sNN`: testy sceny (start i wszystkie kroki).
- `scripts/warsztat.sh diff m4/sNN 1 2`: co zmienia krok 2.
- `scripts/warsztat.sh next m4/sNN`: następny krok do `start` (pokaz na żywo).

Ćwiczenia: `mvn -q test -Dtest='pl.training.exercises.m4.exNN_*.**'`. Pracujesz w `start/`, a `StartTest` ma zostać zielony.

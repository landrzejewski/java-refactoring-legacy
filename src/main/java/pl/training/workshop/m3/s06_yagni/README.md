# Moduł 3, scena s06. YAGNI - silnik reguł dla dwóch reguł

**Technika:** Inline Class, Safe Delete, Change Signature, Extract Constant · **Slajd:** 3.1 (Zasada YAGNI, Zakres zasady YAGNI)
**Kod:** `start/TicketPricer.java` (oraz `RuleRegistry`, `PricingRule`, `MorningRule`, `VipRule`) · **Test:** `scripts/warsztat.sh test m3/s06` (albo ⌃R w IntelliJ na `S06EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/03-zasady-dobrego-projektowania.md`, sekcja „Scena s06”

## Teoria

YAGNI (You Aren't Gonna Need It) zaleca budowanie mechanizmu dopiero wtedy, gdy jest naprawdę potrzebny. Przewidywanie, że kiedyś się przyda, nie wystarcza. Martin Fowler rozkłada koszt przedwczesnego mechanizmu na części: koszt budowy, koszt opóźnienia innych funkcji i koszt utrzymania, który płaci każdy kolejny czytelnik. Gdy przewidywana potrzeba w końcu przychodzi, często ma inny kształt i mechanizm trzeba przerobić.

YAGNI dotyczy funkcji i mechanizmów na przyszłość, a nie jakości dzisiejszego kodu. Nie zabrania testów, czytelnych nazw ani refaktoryzacji. Wręcz przeciwnie: to one sprawiają, że odłożenie decyzji jest bezpieczne, bo kod da się później tanio zmienić.

Przed dodaniem abstrakcji pomaga pięć pytań ze slajdu: ile wariantów istnieje dziś, czy abstrakcję da się nazwać pojęciem z dziedziny, dlaczego prostsze rozwiązanie nie wystarcza, ile typów i opcji wprowadza, ile kosztuje jej usunięcie.

## Sytuacja

`TicketPricer` to silnik reguł: rejestr pluginów `RuleRegistry`, konfiguracja napisem `"morning,vip"`, priorytety i kontekst `Map<String, Object>`. Obsługuje dokładnie dwie reguły: poranek -5.00 i VIP +10.00, które nie zależą od kolejności.

```java
Map<String, Object> context = new HashMap<>();
context.put("start", quote.start());
context.put("row", quote.row());
...
for (PricingRule rule : registry.resolve(activeRules)) {
    if (rule.appliesTo(context)) {
        price = rule.apply(context, price);
    }
}
```

Pięć klas dla dwóch `if`. Literówka w konfiguracji (`"morning,vlp"`) wybucha dopiero w czasie działania (`IllegalArgumentException: brak reguly: vlp`), a reguły rzutują wartości z mapy po kluczach-napisach. Konstruktor przyjmujący rejestr i napis nie ma żadnego klienta.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m3/s06 0 1` (0 = start).

1. **Inline Class dla rejestru (`step1`).** Pole `rules = List.of(new MorningRule(), new VipRule())` zastępuje rejestr, napis i oba konstruktory. `RuleRegistry` i metoda `priority()` znikają (Safe Delete).
   **Dlaczego:** konfiguracja napisem nie miała klienta, a priorytet służył tylko do sortowania w rejestrze. Lista ma tę samą kolejność, którą dawało sortowanie. Literówka w nazwie reguły już się nie skompiluje.
2. **Change Signature (`step2`).** `appliesTo` przyjmuje `TicketQuote` zamiast mapy, `apply` traci parametr kontekstu, budowanie mapy znika.
   **Dlaczego:** „reguła może potrzebować czegokolwiek” to spekulacja. Typowane dane pozwalają kompilatorowi pilnować nazw i typów.
3. **Inline Class dla reguł (`step3`).** Ciała obu reguł trafiają do `TicketPricer` jako `isMorning` i `isVip`, kwoty jako `MORNING_DISCOUNT` i `VIP_SURCHARGE`. Interfejs `PricingRule` i obie klasy znikają, podobnie końcowe zaokrąglenie.
   **Dlaczego:** dwie aktualne reguły to dwa nazwane warunki. Z pięciu klas została jedna, wciąż z nazwanymi częściami.

## Na co uważać

- „YAGNI, więc bez testów” to odwrotność zasady. Testy i małe kroki pozwalają bezpiecznie odraczać decyzje.
- Usunięcie abstrakcji, która chroni realną, dzisiejszą granicę (np. port do bazy albo szew dla testu), to nie YAGNI. Pytanie brzmi: czy ta abstrakcja ma dziś klienta?
- Gdy pojawi się trzecia reguła z innym właścicielem albo biznes zechce sam konfigurować reguły, abstrakcję trzeba będzie wprowadzić ponownie. Usunięcie spekulacji jest decyzją odwracalną.

## Testy

- `S06EquivalenceTest` - start i trzy kroki dają te same ceny dla czterech przypadków: IMAX wieczorem na zwykłym miejscu, 3D rano na miejscu VIP, 2D o 11:59 w pierwszym rzędzie VIP (jeszcze poranek, granica VIP włącznie) i 2D o 12:00 (już nie poranek).

## Efekt

Jedna klasa z dwiema nazwanymi regułami i dwiema stałymi. Cena liczy się wyłącznie z danych wejściowych, bez zegara i stanu statycznego, więc każdą regułę łatwo sprawdzić testem. Literówka w nazwie reguły albo pola nie skompiluje się.

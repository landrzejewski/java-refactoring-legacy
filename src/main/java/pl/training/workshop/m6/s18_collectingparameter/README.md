# Moduł 6, scena s18. Move Accumulation to Collecting Parameter - ostrzeżenia walidacji

**Technika:** Move Accumulation to Collecting Parameter (oraz Extract Method i Encapsulate Collection) · **Slajd:** 6.15
**Kod:** `start/ReservationValidator.java` · **Test:** `scripts/warsztat.sh test m6/s18` (albo ⌃R w IntelliJ na `S18EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s18”

## Teoria

Parametr zbierający (Collecting Parameter, wzorzec opisany przez Kenta Becka) to obiekt, który wywołujący tworzy i przekazuje do kolejnych metod. Każda metoda dopisuje do niego swoją część wyniku, zamiast zwracać fragment do sklejenia. Kerievsky nazywa przejście do tego wzorca Move Accumulation to Collecting Parameter.

Zysk: metody pomocnicze nie muszą znać formatu całego wyniku, a metoda, która wykrywa kilka problemów, po prostu dopisuje kilka razy. Format (separator, słowo „OK”) ustala jedno miejsce. Właścicielem parametru jest kod, który go tworzy. Musi być jasne, czy metoda tylko dopisuje, czy może też czyścić, i co zawiera parametr, gdy któraś metoda rzuci wyjątek w połowie pracy.

Kiedy to przesada: przy dwóch, trzech regułach, które nie rosną, zwykła lista przekazana do metod w zupełności wystarcza i osobna klasa jest zbędna. Gdy reguły są czystymi funkcjami, alternatywą bez współdzielonego, zmiennego obiektu jest lista reguł zwracających ostrzeżenia, złożona jednym przebiegiem. Parametr zbierający opłaca się, gdy reguł jest wiele, wołają się nawzajem albo jedna reguła wykrywa kilka problemów.

## Sytuacja

`ReservationValidator.validate` zwraca „OK” albo ostrzeżenia rozdzielone `"; "`. Wynik powstaje przez sklejanie napisów: każda metoda pomocnicza zwraca fragment zakończony separatorem, a na końcu obcinane są dwa ostatnie znaki.

```java
warnings += checkEmail(draft.email());
warnings += checkSeats(draft.seats());
...
return warnings.isEmpty() ? "OK" : warnings.substring(0, warnings.length() - 2);
```

Separator jest wpisany w sześciu miejscach. Jeden fragment bez `"; "` wystarczy, żeby obcinanie zjadło kawałek ostrzeżenia. `checkSeats`, który może zgłosić kilka zdublowanych miejsc i grupę 10+, sam skleja własny napis `result`.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s18 0 1` (0 = start).

1. **Lista zamiast sklejania (`step1`).** `checkEmail` i `checkSeats` zwracają `List<String>` bez separatora. `validate` zbiera je przez `addAll` i składa wynik jednym `String.join("; ", warnings)`. Obcinanie znika.
   **Dlaczego:** separator jest teraz w jednym miejscu, a wynik się nie zmienia. To przygotowanie: metody dalej tworzą własne listy, a `validate` je przepisuje.
2. **Move Accumulation to Collecting Parameter (`step2`).** Metody `check...` dostają parametr `List<String> warnings`, dopisują do niego i zwracają `void`. Warunek czasu seansu trafia do nowej metody `checkShowTime` (Extract Method).
   **Dlaczego:** wyniki nie wędrują już w górę przez wartości zwracane, tylko trafiają od razu do jednego zbioru. Każda reguła ma tę samą postać `check...(..., warnings)`. Właścicielem listy jest `validate`.
3. **Wąski typ parametru (`step3`).** Nowa klasa `Warnings` z metodami `add` i `summary` zastępuje `List<String>` we wszystkich metodach. Składanie wyniku („OK” albo `String.join`) przenosi się do `Warnings.summary()`.
   **Dlaczego:** `List<String>` pozwalała regule wyczyścić albo przestawić cudze ostrzeżenia. `Warnings` pozwala tylko dopisać, a format wyniku jest zapisany wyłącznie w tej klasie.

## Na co uważać

- Kolejność wywołań `check...` w `validate` to kolejność ostrzeżeń w wyniku, czyli część kontraktu.
- Zdublowane miejsce jest zgłaszane raz, nawet gdy występuje trzy razy (`seen` i `reported`). Przy przenoszeniu pętli łatwo to zgubić.
- Grupa 10+ liczy miejsca razem z duplikatami. To istniejące zachowanie, a nie błąd do poprawienia przy okazji.
- `Warnings` to obiekt na jedno wywołanie `validate`. Nie współdziel go między wątkami ani wywołaniami.
- Ogólna mutowalna mapa jako parametr zbierający ukrywa, kto co zapisuje. Wąski typ jest lepszy.

## Testy

- `S18EquivalenceTest` - wszystkie warianty dają ten sam tekst: poprawny szkic („OK”), brak e-maila i miejsc, e-mail `null`, zły e-mail z wielokrotnymi duplikatami po rozpoczęciu seansu oraz grupa 10+.
- `S18SolutionTest` - publiczne API `Warnings` z kroku 3 to tylko `add` i `summary` (żadnego `clear`, `remove` ani dostępu do listy), a format wyniku („OK” albo ostrzeżenia rozdzielone `"; "`) daje `Warnings.summary()`.

## Efekt

Każda reguła to metoda `check...(..., Warnings)`, która może tylko dopisać ostrzeżenie. Format wyniku jest w jednym miejscu. Nowa reguła to jedna nowa metoda i jedno wywołanie w `validate`, bez myślenia o separatorze.

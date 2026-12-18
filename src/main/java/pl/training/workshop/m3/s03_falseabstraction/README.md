# Moduł 3, scena s03. Fałszywa abstrakcja z flagami

**Technika:** Inline Method, Inline Variable, Simplify, Extract Constant · **Slajd:** 3.1 (Podobieństwo kodu a powtórzenie wiedzy)
**Kod:** `start/Pricing.java`, `start/TicketCounter.java`, `start/PassCounter.java` · **Test:** `scripts/warsztat.sh test m3/s03` (albo ⌃R w IntelliJ na `S03EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/03-zasady-dobrego-projektowania.md`, sekcja „Scena s03”

## Teoria

Fałszywa abstrakcja to wspólny kod, który łączy konteksty bez wspólnej wiedzy. Zwykle zaczyna się niewinnie: dwa fragmenty wyglądają podobnie, więc ktoś je scala. Potem każdy nowy przypadek dokłada parametr albo flagę `boolean`, aż metoda obsługuje wszystkich trochę, a żadnego dobrze.

Scena s02 pokazała zły początek (wspólna metoda z przełącznikiem). Ta scena pokazuje stan późniejszy: pięć parametrów, z czego trzy to flagi, a każdy wywołujący używa tylko części z nich. Kolejność naprawy jest zawsze ta sama: najpierw test, potem przeniesienie kodu z powrotem do kontekstów, na końcu wydzielenie tylko tej wiedzy, która naprawdę okaże się wspólna.

Ważne: cofnięcie abstrakcji nie zakłada z góry, że wspólnej wiedzy nie ma. Pozwala to sprawdzić. W tej scenie po uproszczeniu nie zostaje nic wspólnego, więc niczego nowego nie wydzielamy.

## Sytuacja

`Pricing.price(format, quantity, pass, morning, ownGlasses)` wycenia bilety i karnety (karnet: 20.00 za wejście na seans 2D):

```java
if (pass) {
    unit = new BigDecimal("20.00");
} else { /* cena formatu, rabat poranny */ }
if (format.equals("3D") && !ownGlasses && !pass) { /* dopłata za okulary */ }
```

`TicketCounter` podaje `quantity = 1` i `pass = false`. `PassCounter` woła `price("2D", entries, true, false, true)`, czyli podaje format, poranek i okulary, które karnetu nie dotyczą. Z samego wywołania nie da się odczytać, co znaczy które `true`. Zmiana reguły biletów wymaga edycji kodu, przez który przechodzi karnet.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m3/s03 0 1` (0 = start).

1. **Inline Method (`step1`).** Ciało `Pricing.price` trafia do `TicketCounter.ticket` i `PassCounter.pass`. Argumenty, które były stałymi, stają się zmiennymi lokalnymi. Klasa `Pricing` i pola `pricing` znikają.
   **Dlaczego:** najpierw cofamy abstrakcję, dopiero potem oceniamy, co jest wspólne. Zmienne lokalne pokazują wprost, które parametry nigdy nie dotyczyły danego wywołującego. Zachowanie bez zmian.
2. **Inline Variable, Simplify i Extract Constant (`step2`).** Stałe flagi wstawiamy w miejsca użycia, martwe gałęzie znikają, kwoty dostają nazwy: `MORNING_DISCOUNT`, `GLASSES_3D`, `PRICE_PER_ENTRY`. Znika też mnożenie przez 1 i końcowe zaokrąglenie.
   **Dlaczego:** po rozdzieleniu widać, że karnet to jedno mnożenie, a bilet nie ma nic wspólnego z karnetem. Zaokrąglenie było zbędne, bo wszystkie kwoty mają dwa miejsca po przecinku, a liczby wejść są całkowite.

## Na co uważać

- Dokładanie kolejnej flagi do fałszywej abstrakcji „bo wspólna metoda już jest”.
- Rozdzielanie bez testu: przy kilku argumentach `boolean` łatwo pomylić ich kolejność i nikt tego nie zauważy.
- Wydzielanie „na siłę”: jeśli po rozdzieleniu nie zostało nic wspólnego (jak tutaj), nie twórz nowej abstrakcji tylko dlatego, że wcześniej jakaś była.

## Testy

- `S03EquivalenceTest` - dwie grupy przypadków dla start i obu kroków. Bilety: 3D rano bez własnych okularów, 3D wieczorem z własnymi, IMAX, 2D rano. Karnety: 10 i 5 wejść. Test pilnuje, że rozbicie abstrakcji nie zmieniło żadnej ceny.

## Efekt

Zamiast jednej metody z pięcioma parametrami są dwie proste klasy. `TicketCounter` zna tylko regułę biletu, `PassCounter` tylko cenę wejścia. Zmiana jednej reguły nie dotyka drugiej, a w żadnym wywołaniu nie ma już flag, które nic nie znaczą dla wywołującego.

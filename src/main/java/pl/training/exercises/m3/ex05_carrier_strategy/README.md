# m3/ex05 – Trzeci przewoźnik w instrukcji switch: refaktoryzacja w kierunku Strategii

**Do sceny:** m3/s05 · **Slajdy:** 3.5 (Wzorzec projektowy · Refaktoryzacja do wzorca, w kierunku wzorca i od wzorca · Sygnały nadmiaru wzorca)
**Technika:** Replace Conditional with Polymorphism (Fowler), Replace Conditional Logic with Strategy (Kerievsky), z zatrzymaniem przed pełnym wzorcem
**Kod:** `start/Shipping.java` · kontrakt (nie zmieniaj): `CarrierDesk`, konstruktor `Shipping()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m3.ex05_carrier_strategy.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Scena m3/s05 usuwała wzorzec, który przestał być potrzebny. To ćwiczenie idzie w odwrotną stronę: problem właśnie się pojawił.

`Shipping` wycenia wysyłkę i buduje link do śledzenia przesyłki. Robi to w dwóch instrukcjach `switch (carrier)` z gałęziami DPD i INPOST. Za tydzień dochodzi DHL. Z historii zmian wynika, że co kwartał przybywa przewoźnika, a operacje (wycena, śledzenie) się nie zmieniają. To oś zmian, dla której Strategia rozwiązuje prawdziwy problem.

## Zadanie

1. Zrefaktoryzuj kod **w kierunku** Strategii i zatrzymaj się, gdy dodanie przewoźnika dotyka jednego miejsca.
2. Potem, jako osobny krok, dodaj DHL: 18,49 zł, limit 31,5 kg, link `https://www.dhl.com/pl-pl/home/sledzenie.html?tracking-id=<numer>`.

Bez fabryki, rejestru, konfiguracji i refleksji.

## Kroki

1. **Nazwij to, co się zmienia.** Każdy przewoźnik ma cenę zależną od wagi, limit wagi i format linku. Kontrola limitu i komunikat są wspólne.
   **Dlaczego:** do interfejsu trafia tylko to, czym warianty się różnią (najwęższy potrzebny interfejs).
2. **Interfejs `Carrier` i klasa dla DPD.** W `Shipping` dodaj mapę `nazwa → Carrier` i metodę `carrier(name)` z komunikatem `unknown carrier: ...`. Przenieś DPD, a INPOST zostaw na razie w `switch`.
   **Dlaczego:** warianty przenosi się pojedynczo. Testy po każdym przeniesieniu mówią, czy wariant działa tak samo.
3. **Przenieś INPOST** i usuń oba `switch`.
4. **Zatrzymaj się.** Sprawdź: czy nowy przewoźnik to jedna klasa i jedna linia w mapie? Jeśli tak, wzorzec spełnił swoje zadanie. Fabryka, rejestr ładowany z konfiguracji albo wtyczki to sygnały nadmiaru ze slajdu.
5. **Dodaj DHL (to już nie refaktoryzacja).** W `StartTest` nadpisz `carriers()` jak w `SolutionTest` i dodaj test DHL.

## Na co uważać

- **Granica wagi DPD.** Dokładnie 10 kg to jeszcze 15,99 zł (`>`, nie `>=`, test `dpd`).
- **Komunikat limitu.** Limit trafia do komunikatu jako `25`, a nie `25.0` ani `25.00`. Liczba w klasie przewoźnika musi mieć tę samą postać (`new BigDecimal("25")`).
- **Wszystkie operacje dla każdego przewoźnika** (test `everyCarrierSupportsEveryOperation`). Gdybyś dodał DHL przed refaktoryzacją, łatwo zapomnieć o drugim `switch`.
- **Za dużo wzorca.** Test `noOverEngineering` nie przepuści klas `*Factory`, `*Registry` ani `Class.forName`. Kierunek jest ważniejszy niż zgodność z diagramem z katalogu.

## Gotowe, gdy

- `StartTest` jest zielony z `carriers()` obejmującym DHL i z testem DHL.
- W `Shipping` nie ma `switch`, a DHL to jedna klasa i jedna linia w mapie.

## Rozwiązanie

`solution/`: `Carrier`, `Dpd`, `InPost`, `Dhl` i `Shipping` z mapą. Kontrola limitu wagi została w `Shipping`, bo jest wspólna dla wszystkich przewoźników. Każda klasa przewoźnika ma tylko to, czym się różni.

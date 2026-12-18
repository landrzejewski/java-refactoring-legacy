# m3/s01c – System wtyczek dla jednej metody płatności: usunięcie mechanizmu na zapas

**Slajdy:** 3.1 (Zasada YAGNI · Zakres zasady YAGNI)
**Technika:** Inline Class / Inline Function (Fowler), Remove Dead Code, Collapse Hierarchy (Fowler) dla interfejsu z jedną implementacją
**Kod:** `start/Checkout.java`, `start/PaymentPluginRegistry.java`, `start/PaymentPlugin.java` · kontrakt (nie zmieniaj): `Payments`, `CardGateway`, konstruktor `Checkout(CardGateway)`
**Test:** `scripts/warsztat.sh test m3/s01c` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

YAGNI (z programowania ekstremalnego): mechanizm buduje się wtedy, gdy jest potrzebny, a nie wtedy, gdy przewidujemy, że będzie. Fowler rozkłada koszt przedwczesnego budowania na cztery składniki:

- **budowa**: praca włożona w mechanizm, który może okazać się zbędny;
- **opóźnienie**: funkcje potrzebne dziś dostarczone później;
- **utrzymanie**: złożoność, którą każdy kolejny programista musi zrozumieć przy każdej zmianie, nawet jeśli mechanizm nigdy nie zostanie użyty;
- **naprawa**: przewidywana potrzeba przychodzi w innym kształcie i mechanizm trzeba przerobić.

Slajd podaje dokładnie ten przykład: system wtyczek dla metod płatności, który obsługuje jedną metodę.

YAGNI **nie dotyczy jakości**. Testy, czytelne nazwy i refaktoryzacja są warunkiem tej zasady, bo odłożenie decyzji jest bezpieczne tylko wtedy, gdy kod da się później tanio zmienić. Przed dodaniem abstrakcji warto zadać pięć pytań:

1. Ile wariantów istnieje dziś (bez planowanych)?
2. Czy da się ją nazwać pojęciem z dziedziny?
3. Dlaczego prostsze rozwiązanie nie wystarcza?
4. Ile nowych typów, plików i opcji wprowadza?
5. Ile będzie kosztować jej usunięcie?

Interfejs z jedną implementacją, który nie służy podstawieniu w teście ani odwróceniu zależności, zwykle jest zbędny.

## Sytuacja

```java
public Checkout(CardGateway gateway) {
    registry.loadFrom(PluginConfig.PLUGINS, Map.of("cardGateway", gateway));
}
public String pay(String orderId, BigDecimal amount, String method) {
    return registry.find(method).pay(orderId, amount);
}
```

Trzy lata temu ktoś przygotował sklep na „BLIK, PayPal i raty”. Powstały:

- rejestr ładujący wtyczki po nazwie klasy (`Class.forName`);
- konfiguracja w napisie;
- kontekst `Map<String, Object>` z rzutowaniem w `init`, bo refleksja wymaga konstruktora bez argumentów.

Wtyczka jest jedna: `CardPayment`. Odpowiedzi na pięć pytań: wariantów 1, nazwy z dziedziny brak („wtyczka” to pojęcie techniczne), typów 4, a usunięcie jest tanie. Każda zmiana w płatności kartą wymaga dziś zrozumienia rejestru.

## Kroki

Różnice między krokami: `scripts/warsztat.sh diff m3/s01c 0 1` (0 = start).

0. **Przeczytaj `PaymentsContractTest`.** Zwróć uwagę na komunikaty błędów. Komunikat dla nieznanej metody pochodzi dziś z rejestru, a nie z kasy.
1. **Klienci wołają wtyczkę wprost (`step1`).** `Checkout` tworzy `new CardPayment(gateway)` i sam sprawdza nazwę metody (`"card".equals(method)`) z tym samym komunikatem co rejestr. Rejestr i konfiguracja jeszcze istnieją, ale nikt ich nie używa.
   **Dlaczego:** usuwanie mechanizmu przebiega jak każda refaktoryzacja. Najpierw klienci przestają z niego korzystać (testy zielone), potem znikają typy. Każdy krok można cofnąć osobno.
2. **Usunięcie rejestru (`step2`).** Znikają `PaymentPluginRegistry` i `PluginConfig`, z interfejsu metody `init` i `name()`, a z `CardPayment` konstruktor bez argumentów. Zależność od bramki przechodzi przez konstruktor bez rzutowania.
   **Dlaczego:** to martwy kod. Kompilator potwierdza, że nikt go nie woła, a znika cały koszt utrzymania.
3. **Inline interfejsu wtyczki (`step3`).** `PaymentPlugin` ma jedną implementację i nie służy ani testom, ani DIP, więc `CardPayment` zostaje zwykłą klasą.
   **Dlaczego:** gdy pojawi się druga metoda płatności, Extract Interface zrobi się jednym ruchem, w kształcie dyktowanym przez prawdziwą drugą metodę (koszt naprawy znika).

## Na co uważać

- **Zgubione sprawdzenie.** Rejestr odrzucał nieznane metody, a kasa nie. Naiwny krok 1 (`return card.pay(...)` bez warunku) obciąża kartę za „blik”. Wykrywa go test `unsupportedMethodIsRejected`.
- **`method.equals("card")` zamiast `"card".equals(method)`.** Rejestr zwracał dla `null` błąd „unsupported”, a nowy kod rzuciłby `NullPointerException`. Wykrywa to test `nullMethodIsRejected`.
- **„Ulepszenie” przy okazji.** `equalsIgnoreCase` zmienia zachowanie, bo „CARD” przestaje być błędem. Wykrywa to test `methodNameIsCaseSensitive`. Jeśli taka zmiana jest potrzebna, to osobny commit i osobny test.
- **Nie usuwaj portu `CardGateway`.** To też interfejs z jedną produkcyjną implementacją, ale służy podstawieniu w teście i odwraca zależność reguł od klienta HTTP operatora. YAGNI nie dotyczy jakości. Gdyby go usunąć, kontrakt testowy przestałby się kompilować.

## Testy

- `PaymentsContractTest`:
  - płatność kartą (jedno obciążenie, identyfikator transakcji);
  - nieznana metoda, wielkość liter i `null`;
  - kwota niedodatnia;
  - odmowa bramki.
- Miara `reflection` sprawdza, czy w wariancie zostało `Class.forName`. W `start` i `step1` tak (rejestr jeszcze istnieje), od `step2` nie. Wartość podaje hook.

## Efekt

Kasa ma dwie klasy zamiast pięciu. Zależności widać w konstruktorach, a kompilator sprawdza typy. Dodanie drugiej metody płatności, gdy naprawdę przyjdzie, zaczyna się od Extract Interface na podstawie dwóch konkretnych przypadków.

## Pytanie kontrolne

Dlaczego interfejs `PaymentPlugin` usuwamy, a interfejs `CardGateway` z jedną produkcyjną implementacją zostaje? Które z pięciu pytań rozstrzyga o tej różnicy?

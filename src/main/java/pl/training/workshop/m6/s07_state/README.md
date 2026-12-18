# m6/s07 – Etapy zamówienia: zastąpienie warunków zmieniających stan wzorcem Stan

**Slajdy:** 6.7 (Warunki zależne od stanu obiektu · Wzorzec Stan i tabela przejść · Replace State-Altering Conditionals with State · Stan a Strategia) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Replace State-Altering Conditionals with State (Kerievsky), Extract Method
**Kod:** `start/Order.java` · kontrakt (nie zmieniaj): `OrderOperations`, `OrderStatus`, `Payments`
**Test:** `scripts/warsztat.sh test m6/s07` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Stan (State) to wzorzec dla obiektu, który przechodzi przez kolejne etapy i w każdym z nich inaczej reaguje na te same operacje. Wzorzec ma trzy role:

- **Kontekst** (Context, `Order`) trzyma dane i referencję do bieżącego stanu, a każdą operację przekazuje temu stanowi.
- **Stan** (State, typ `OrderState`) deklaruje operacje zależne od stanu. Tu ich domyślna implementacja zgłasza błąd.
- **Stany konkretne** (Concrete State, wartości `NEW`, `PAID`, …) implementują operacje tak, jak mają działać w danym etapie, i same wskazują następny stan.

Przejście polega na podmianie referencji: `state = state.cancel(this)`.

Domyślna implementacja operacji w stanie zgłasza błąd. Pusta metoda po cichu zmieniłaby zachowanie: operacja niedozwolona przestałaby rzucać wyjątek.

Stan wygląda jak Strategia, ale różni się tym, kto wybiera wariant i jak często. Strategię wybiera klient, zwykle raz. Stan zmienia się wielokrotnie, w wyniku operacji samego obiektu, a stany znają swoich następców (slajd „Stan a Strategia”).

## Sytuacja

`Order` ma pole `OrderStatus status`. Każda z operacji `pay`, `ship` i `cancel` zaczyna się od warunku na tym polu i sama ustawia następny etap:

```java
public void cancel() {
    if (status == OrderStatus.NEW) {
        status = OrderStatus.CANCELLED;
    } else if (status == OrderStatus.PAID) {
        payments.refund(id);
        status = OrderStatus.CANCELLED;
    } else {
        throw new IllegalStateException("cannot cancel order in state " + status);
    }
}
```

Reguły przejść są rozsiane po trzech metodach. Żeby ustalić, co wolno zrobić z opłaconym zamówieniem, trzeba przeczytać całą klasę. Nowy etap, np. „wstrzymane”, oznacza zmianę każdej operacji.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę między krokami pokazuje `scripts/warsztat.sh diff m6/s07 0 1` (0 = start).

0. **Najpierw tabela przejść.** `OrderStateContractTest` zapisuje tabelę ze slajdu 6.7 jako testy:
   - 4 etapy × 3 operacje;
   - dokładne komunikaty błędów;
   - przypadek awarii bramki.

   Przeczytaj ją przed pierwszym ruchem. To ona jest kontraktem refaktoryzacji („Przebieg refaktoryzacji do wzorca”, krok 1).
1. **Wartości stanów zamiast pola (`step1`).** Pole `status` zastępuje `OrderState state`, czyli enum z czterema wartościami. Każda operacja enuma domyślnie zgłasza błąd. Warunki w `Order` zostają, porównują tylko `state`. Extract Method daje `charge()` i `refund()`, czyli operacje, przez które stany będą działać na kontekście.
   **Dlaczego:** to najmniejszy element wzorca. Przygotowuje miejsce, do którego trafią gałęzie warunków, i na pewno nie zmienia zachowania, bo logika jest ta sama.
2. **`pay` do stanów (`step2`).** `NEW` nadpisuje `pay`: najpierw `order.charge()`, potem `return PAID`. W `Order` zostaje tylko `state = state.pay(this)`.
   **Dlaczego:** gałąź warunku trafia do klasy stanu, którego dotyczy. Kolejność „obciążenie, potem zmiana stanu” zostaje jak w start, a pilnuje jej test awarii bramki.
3. **`ship` do stanów (`step3`).** `PAID` nadpisuje `ship`. Pozostałe stany dziedziczą domyślny błąd.
   **Dlaczego:** każde przeniesienie to jeden wariant i jeden przebieg testów. Pracę można przerwać po dowolnym kroku.
4. **`cancel` do stanów (`step4`).** `NEW` nadpisuje `cancel`, a `PAID` nadpisuje `cancel` ze zwrotem. Łańcuch `if/else if` znika, a kontekst już tylko deleguje.
   **Dlaczego:** tabelę przejść czyta się teraz z kodu `OrderState`. Nowy etap to nowa wartość enuma, która nadpisuje tylko dozwolone operacje.

## Na co uważać

- **Kolejność skutków należy do zachowania.** Gdyby przy przenoszeniu `pay` przejście do `PAID` nastąpiło przed obciążeniem karty (np. kontekst najpierw zapisuje nowy stan, a dopiero potem woła `charge()`), awaria bramki zostawiłaby zamówienie opłacone bez płatności. Test `gatewayFailureKeepsOrderNew` wykryje taki ruch.
- **Domyślna operacja stanu musi rzucać wyjątek z tym samym komunikatem** co start: `cannot X order in state Y`. Komunikat wyjątku też jest zachowaniem obserwowalnym (slajd 2.1).
- **`OrderStatus` zostaje.** To trwały format (baza, API), a obiekty stanów to szczegół wewnętrzny zamówienia.
- **Wzorzec nie daje atomowości przejść.** Współbieżne `pay` i `cancel` nadal wymagają synchronizacji.
- **Dla dwóch stanów i jednej operacji to przesada.** Zwykły warunek jest wtedy czytelniejszy niż osobne klasy stanów (slajd „Stan a Strategia”).

## Testy

- `OrderStateContractTest` (abstrakcyjny) zawiera tabelę przejść jako zwykłe metody `@Test`, pogrupowane w `@Nested` według etapu. Sprawdza:
  - etap po operacji;
  - dziennik bramki (obciążenia i zwroty, w kolejności);
  - komunikat wyjątku.
- `StartTest`, `Step1Test` … `Step4Test` to jedna podklasa na wariant. Każda podaje tylko, jak utworzyć zamówienie w danym kroku. Ta sama tabela przechodzi dla start i każdego kroku, co dowodzi, że zachowanie się nie zmieniło.

## Efekt

`Order` tylko deleguje i przechowuje dane. Każdy stan zawiera dokładnie te przejścia, na które pozwala. Etap „wstrzymane” to teraz jedna nowa wartość `OrderState` z nadpisanymi dozwolonymi operacjami. Pozostałe stany i metody kontekstu się nie zmieniają.

## Pytanie kontrolne

Czym różni się Stan od Strategii, skoro oba przekazują pracę obiektowi przez wspólny interfejs? Kto wybiera wariant w każdym z nich i jak często?

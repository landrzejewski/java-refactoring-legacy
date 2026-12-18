# Moduł 6, scena s14. Unify Interfaces with Adapter - dwie bramki płatności

**Technika:** Unify Interfaces with Adapter (Kerievsky), Extract Method, Extract Interface, Move Method · **Slajd:** 6.10
**Kod:** `start/CheckoutService.java` · **Test:** `scripts/warsztat.sh test m6/s14` (albo ⌃R w IntelliJ na `S14EquivalenceTest` i `S14SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s14”

## Teoria

Adapter przekształca interfejs istniejącej klasy w interfejs, którego oczekuje klient. **Cel** (target, tu `PaymentGateway`) to interfejs, z którego korzysta klient. **Adaptowany** (adaptee, tu `XmlPayGateway` i `RestPayClient`) to istniejąca klasa o innym interfejsie, zwykle niemożliwa do zmiany, np. biblioteka dostawcy. **Adapter** (`XmlPayAdapter`, `RestPayAdapter`) implementuje cel i tłumaczy każde wywołanie na język adaptowanego. **Klient** to `CheckoutService`.

Fowler nazywa objaw „Alternative Classes with Different Interfaces”: dwie klasy robią to samo, ale mają różne interfejsy. Kerievsky usuwa go przez Unify Interfaces with Adapter: najpierw interfejs celu z punktu widzenia klienta, potem adapter dla każdego dostawcy z kodem przeniesionym z odpowiedniej gałęzi, na końcu wybór adaptera w jednym miejscu.

Adapter tłumaczy nie tylko nazwy, ale też jednostki, format i sposób zgłaszania błędów. Nie zapewni natomiast właściwości, których dostawca nie ma: jeśli tylko jedna bramka chroniłaby przed podwójnym obciążeniem przy ponowieniu, interfejs celu nie może tego ukryć.

Kiedy to przesada: gdy dwie klasy różnią się tylko nazwami metod i obie są pod kontrolą zespołu, wystarczy Rename Method. Adapter opłaca się na granicy z kodem, którego nie zmienimy.

## Sytuacja

`CheckoutService.pay(provider, reservationId, amount)` mówi dwoma językami. Dla starej bramki składa XML z kwotą w **groszach** i czyta atrybuty odpowiedzi, dla nowej woła API w **złotych** i łapie wyjątek odmowy:

```java
long grosze = amount.amount().movePointRight(2).longValueExact();
String request = "<charge ref='" + reservationId + "' amount='" + grosze + "'/>";
```

Trzeci dostawca to kolejna gałąź `else if`, a logiki kasy nie da się sprawdzić bez klas bramek. Klas `XmlPayGateway` i `RestPayClient` nie zmieniamy: udają bibliotekę dostawcy.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s14 0 1` (0 = start).

1. **Extract Method z jednolitą sygnaturą (`step1`).** Gałąź XML trafia do `payWithXml(reservationId, amount)`, gałąź REST do `payWithRest(reservationId, amount)`. Obie zwracają `PaymentResult`, a `pay` tylko wybiera jedną z nich.
   **Dlaczego:** wspólna sygnatura w języku kina to gotowy interfejs celu. Zachowanie bez zmian.
2. **Interfejs celu i dwa adaptery (`step2`).** Nowy `PaymentGateway` z `pay(reservationId, amount)` (Extract Interface). `XmlPayAdapter` przejmuje `payWithXml` razem z `attribute`, `RestPayAdapter` przejmuje `payWithRest` (Move Method). Pola serwisu mają typ `PaymentGateway`, a konstruktor tworzy adaptery i zachowuje dotychczasową sygnaturę.
   **Dlaczego:** grosze, XML i wyjątek dostawcy są tylko w adapterach. Klienci serwisu niczego nie zauważą.
3. **Serwis zależy tylko od interfejsu (`step3`).** Nowy konstruktor `CheckoutService(Map<String, PaymentGateway>)`, stary deleguje do niego z dwoma standardowymi adapterami. Łańcuch `if` zastępuje wyszukanie w mapie, a nieznany dostawca daje ten sam wyjątek co w start.
   **Dlaczego:** logikę serwisu da się sprawdzić z dowolną bramką, także testową. Trzeci dostawca to nowy adapter i wpis w mapie. Stary konstruktor to jedyne miejsce, które zna biblioteki dostawców; docelowo trafi do korzenia kompozycji.

## Na co uważać

- Podobna sygnatura to nie ten sam kontrakt: jednostki, zaokrąglenia, strefy czasowe, kodowanie znaków, znaczenie `null`.
- Błędny dokument XML (np. apostrof w numerze rezerwacji) daje w starej bramce `status='ERROR'`, a adapter, tak jak start, zamienia to na odmowę z kodem `XML`. Czy to odmowa, czy błąd techniczny, decyduje biznes, a nie adapter.
- Adapter łapie tylko wyjątek odmowy. Zamiana innych wyjątków na wynik albo na nowy wyjątek bez przyczyny (`cause`) utrudnia diagnozę.
- Adapter nie jest właścicielem bramki, którą dostaje w konstruktorze, więc jej nie zamyka.

## Testy

- `S14EquivalenceTest` - start i każdy krok: sukces i odmowa w obu bramkach, kwota w groszach (`0.50`), granica 500.00 włącznie w obu bramkach, błędny dokument XML (odmowa z kodem `XML`) i nieznany dostawca.
- `S14SolutionTest` - `xmlAdapterSendsAmountInGrosze` sprawdza, że adapter wysyła `amount='4000'` dla 40.00 zł. `checkoutWorksWithAnyGateway` dowodzi, że serwis z kroku 3 działa z bramką testową, bez żadnej biblioteki dostawcy.

## Efekt

Serwis kasy zna tylko `PaymentGateway` i `PaymentResult`, czyli pojęcia kina. Szczegóły każdego dostawcy są w jednym adapterze, a nowy dostawca nie wymaga zmiany `pay`.

# m3/s02c – Zablokowany bonus, który „jest” bonem sklepowym: podział typów według zdolności

**Slajdy:** 3.2 (Zasada podstawienia Liskov · LSP: warunki wstępne, warunki końcowe i niezmienniki · LSP: przykład naruszenia kontraktu)
**Technika:** Extract Interface (Fowler) dla każdej zdolności, usunięcie dziedziczenia (bonus implementuje tylko `BalanceView`), test kontraktowy
**Kod:** `start/StoreCredit.java`, `start/LockedBonusCredit.java`, `start/CustomerCredits.java` · kontrakt (nie zmieniaj): `Wallet`, `SpendableView`, `InsufficientCreditException`, konstruktor `CustomerCredits()`, `CreditTypes.spendableSubtypes(BigDecimal)`
**Test:** `scripts/warsztat.sh test m3/s02c` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Liskov (1987): program napisany dla typu T musi działać tak samo poprawnie, gdy zamiast T dostanie podtyp S. Liskov i Wing (1994) sformułowały to ściśle: każda własność, którą da się udowodnić dla T, musi być prawdziwa dla S. Zasada dotyczy **zachowania**. Kompilator sprawdza nazwy i typy metod, ale nie to, czy podtyp dotrzymuje obietnic. Z wyjątków pilnuje tylko kontrolowanych, a nowy `UnsupportedOperationException` przepuszcza.

Obietnice zapisuje się jako kontrakt (Meyer, Design by Contract). Podtyp dotrzymuje kontraktu, jeśli:

1. **nie wzmacnia warunków wstępnych**, czyli nie odrzuca argumentów, które przyjmował typ bazowy;
2. **nie osłabia warunków końcowych**, czyli gwarantuje co najmniej to samo;
3. **zachowuje niezmienniki**.

Liskov i Wing dodały **regułę historii**: podtyp nie może zmieniać stanu w sposób, którego typ bazowy nie dopuszcza. Przykład to podklasa niezmiennej kwoty z metodą zmieniającą wartość.

Naruszenie LSP przenosi koszt na klientów. Pojawiają się `instanceof` i przechwytywanie wyjątków, a każdy nowy podtyp to kolejny warunek. W ten sposób łamana jest też zasada OCP. Hierarchię poprawia się, dzieląc typy według **rzeczywistych zdolności**. Zgodność sprawdza **test kontraktowy**, czyli ten sam zestaw testów uruchamiany dla każdego podtypu.

## Sytuacja

Przykład bankowy ze slajdu (`Account` / `TermDeposit`) przeniesiony do sklepu:

```java
public class StoreCredit {                       // kontrakt: spend zmniejsza saldo o kwotę
    public void spend(BigDecimal amount) { ... }
}
public class LockedBonusCredit extends StoreCredit {
    @Override public void spend(BigDecimal amount) {
        throw new UnsupportedOperationException("bonus ... is locked until first full-price order");
    }
}
// CustomerCredits.pay
if (credit instanceof LockedBonusCredit) continue;   // podtyp nie dotrzymuje kontraktu - omijamy go
```

Bonus powitalny „też ma saldo”, więc ktoś zrobił z niego podklasę bonu. Teraz każdy klient `StoreCredit` musi pamiętać o wyjątku. Marketing planuje „bonus urodzinowy ważny tylko w weekend”. To kolejna podklasa i kolejne `instanceof` w każdym kliencie.

## Kroki

Różnice między krokami: `scripts/warsztat.sh diff m3/s02c 0 1` (0 = start).

0. **Najpierw test kontraktowy.** `SpendableCreditContract` uruchamia warunek końcowy, warunek wstępny i niezmiennik dla każdego obiektu z `CreditTypes.spendableSubtypes`, oglądanego przez typ bazowy. W `start` ujawnia naruszenie: `LockedBonusCredit` odrzuca każdą kwotę. Hook `knownViolations()` zapisuje je jawnie. Test sprawdza, że to naruszenie naprawdę istnieje, zamiast je ukrywać (alternatywa: `@Disabled` z powodem).
1. **Extract Interface `BalanceView` (`step1`).** To zdolność „ma saldo”. `StoreCredit` ją implementuje, a suma środków w portfelu zależy już tylko od niej.
   **Dlaczego:** klienci, którzy tylko czytają saldo, nie potrzebują `spend`. To przygotowanie do podziału, bez zmiany zachowania.
2. **Podział według zdolności (`step2`).** Powstaje `SpendableCredit extends BalanceView` z kontraktem `spend` w Javadoc. `StoreCredit` implementuje `SpendableCredit`. `LockedBonusCredit` **przestaje dziedziczyć** po `StoreCredit` i implementuje tylko `BalanceView`. Portfel trzyma `List<BalanceView>` i pyta `instanceof SpendableCredit`. `CreditTypes` nie może już podać bonusu jako typu z `spend`, bo kompilator na to nie pozwoli. `knownViolations()` jest pusty.
   **Dlaczego:** typ mówi prawdę o tym, co obiekt potrafi. Bonusu nie da się przekazać tam, gdzie potrzebne jest wydawanie.
3. **Usunięcie `instanceof` (`step3`).** Portfel wie przy dodawaniu, które środki można wydać (`List<SpendableCredit> spendable`), a `pay` pracuje tylko na nich.
   **Dlaczego:** nowy rodzaj środków nie zmienia `pay`. LSP przywraca OCP.

## Na co uważać

- **Usunięcie `instanceof` bez naprawy hierarchii.** Na sali usuń w `start` warunek `instanceof` w `pay`. Kod się kompiluje, a `paymentSkipsLockedBonus` kończy się `UnsupportedOperationException`. Kompilator nie widzi naruszenia kontraktu.
- **„Naprawa” przez pustą metodę.** `spend` w bonusie, które nic nie robi, przestaje rzucać wyjątek, ale osłabia warunek końcowy, bo saldo nie spada. Test `spendReducesBalanceByAmount` wykryje to, gdy usuniesz bonus z `knownViolations()`.
- **Hook naruszeń jak zapadka.** Gdy naruszenie zniknie, a hook dalej je wymienia, `knownViolationsAreStillThere` przypomni, żeby wyczyścić listę.
- **Kolejność płatności.** Środki wydaje się w kolejności dodania, z pominięciem bonusu. Po rozdzieleniu list w kroku 3 kolejność w `spendable` musi zostać ta sama.
- **`CreditTypes` to rejestr podtypów dla testu.** Każdy nowy podtyp `SpendableCredit` trzeba tam dopisać. Inaczej test kontraktowy go nie obejmie.

## Testy

- `CreditsContractTest`:
  - `@Nested WalletBehaviour`: saldo z bonusem, płatność omijająca bonus i dopłata kartą;
  - `@Nested SpendableCreditContract`: warunek końcowy, warunek wstępny (kwoty 0,01, 25 i 50), niezmiennik z komunikatem oraz aktualność listy naruszeń.
- W `StartTest` i `Step1Test` hook `knownViolations()` zawiera `LockedBonusCredit`, a od `Step2Test` jest pusty.

## Efekt

Hierarchia odpowiada zdolnościom: wszystko ma saldo, ale wydać można tylko część środków. Klient płacący nie zna konkretnych klas. Bonus urodzinowy to nowa klasa, która implementuje właściwą zdolność i przechodzi test kontraktowy.

## Pytanie kontrolne

Dlaczego naruszenia LSP nie wykrywa kompilator, skoro `LockedBonusCredit.spend` ma poprawną sygnaturę? Jaki test pozwala je wykryć dla każdej przyszłej podklasy?

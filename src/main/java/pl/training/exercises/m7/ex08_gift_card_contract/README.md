# m7/ex08 – Karta podarunkowa, która przyjmuje ujemne zakupy i schodzi poniżej zera

**Do sceny:** m7/s08 · **Slajdy:** 7.8
**Technika:** Introduce Design by Contract Checks (Meyer)
**Kod:** `start/GiftCard.java` · kontrakt (nie zmieniaj): `GiftCardOperations`, `Money`, `InsufficientFunds`, konstruktor `GiftCard(String, Money)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m7.ex08_gift_card_contract.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Karty podarunkowe obsługuje jedna metoda `GiftCard.charge(Money)`. Obsługa klienta zgłosiła trzy przypadki:

- moduł zwrotów wywołał `charge` z kwotą ujemną i karta po cichu „doładowała się”;
- karta ma saldo −12,50 zł, bo wyjątek o przekroczeniu salda poleciał dopiero po zmianie pola;
- zakup w EUR odjęto od karty w złotych, jakby to były złotówki.

Kasa chce pokazać klientowi komunikat „na karcie zostało 100,00 zł”, ale dziś dostaje ogólny `IllegalStateException`, którego nie odróżni od błędu programisty.

## Zadanie

Wprowadź kontrole kontraktu w `charge`:

- warunki wstępne: kwota dodatnia, waluta karty;
- przewidziany wynik: za mało środków to `InsufficientFunds`;
- niezmiennik: saldo nieujemne;
- warunek końcowy: saldo spada dokładnie o kwotę.

Nie zmieniaj zachowania dla poprawnych zakupów (`GiftCardContractTest`). Dodatkowe testy w `StartTest` przypinają dzisiejsze złe zachowanie. Każda kontrola, którą dodasz, świadomie złamie jeden z nich, a nowe oczekiwanie opisuje `SolutionTest`.

## Kroki

1. **Dodaj pakietowego pomocnika `Contracts` z `require` i `ensure`.**
   **Dlaczego:** typ wyjątku ma mówić, kto zawinił. `IllegalArgumentException` oznacza błąd klienta, `IllegalStateException` błąd karty.
2. **Warunki wstępne na początku `charge`: kwota > 0, waluta zgodna z saldem.**
   **Dlaczego:** to już nie refaktoryzacja – osobny commit i osobny test. Wywołania, które dziś „działają”, zaczną rzucać wyjątek, a kontrola przed zmianą pola sprawia, że nie zostawią śladu.
3. **Za mało środków: `throw new InsufficientFunds(code, balance, amount)` przed obliczeniem nowego salda.**
   **Dlaczego:** klient nie zna salda, dopóki nie spróbuje zapłacić. To przewidziany wynik, który kasa obsłuży komunikatem, a nie błąd programisty.
4. **Niezmiennik przed przypisaniem, warunek końcowy po nim.** Policz `next`, sprawdź `ensure(next.signum() >= 0, ...)`, przypisz, potem `ensure(saldo == previous - amount, ...)`.
   **Dlaczego:** dla poprawnych danych te kontrole niczego nie zmieniają. Złapią przyszły błąd w chwili, w której powstanie.

## Na co uważać

- **Brak środków to nie `IllegalArgumentException`.** `require(amount <= balance)` sprawiłoby, że zwykła odmowa w kasie wygląda jak błąd programisty. Test `insufficientFundsIsExpectedResult` oczekuje `InsufficientFunds`.
- **Kolejność: najpierw sprawdzenie, potem zmiana salda.** Jeśli najpierw odejmiesz, a potem rzucisz `InsufficientFunds`, typ będzie dobry, ale saldo zostanie ujemne. Ten sam test sprawdza, że saldo to nadal 100,00.
- **Granice:** `signum() >= 0` w warunku wstępnym przepuści zakup za 0,00 zł (wyłapie to `zeroAmountRejected`). Z kolei `> 0` w niezmienniku odrzuci wykorzystanie całego salda (wyłapie to `chargeWholeBalance`).
- **Kwoty `BigDecimal` porównuj przez `compareTo`, nie `equals`.** `new BigDecimal("50.0").equals(new BigDecimal("50.00"))` zwraca `false`.
- **Nie używaj `assert`.** Surefire włącza `-ea`, więc w testach `assert` zadziała i rzuci `AssertionError`: test, który oczekuje dowolnego wyjątku, byłby zielony. W produkcji JVM startuje bez `-ea` i kontrola w ogóle się nie wykona. Testy `SolutionTest` oczekują `IllegalArgumentException`, więc taki ruch wyłapią.

## Gotowe, gdy

- `GiftCardContractTest` przechodzi dla Twojego kodu bez zmian.
- Trzy przypięte testy w `StartTest` (te przestaną przechodzić, i tak ma być) zastąpiłeś testami nowego kontraktu, takimi jak w `SolutionTest`. Zrobiłeś to w tym samym kroku co zmianę kodu, bo zmiana kontraktu idzie razem z testem, który ją opisuje.
- `charge` zaczyna się od warunków wstępnych, a pole `balance` zmienia się w dokładnie jednym miejscu, po kontroli niezmiennika.
- Żadna kontrola nie jest zapisana instrukcją `assert`.

## Rozwiązanie

`solution/GiftCard.java` i `solution/Contracts.java`. Zwróć uwagę na kolejność czterech grup kontroli: zgadza się z kolejnością na slajdzie 7.8. W projekcie byłyby to co najmniej dwa commity. Pierwszy to warunki wstępne razem z `InsufficientFunds`, czyli zmiana kontraktu. Drugi to niezmiennik i warunek końcowy, czyli czysta refaktoryzacja.

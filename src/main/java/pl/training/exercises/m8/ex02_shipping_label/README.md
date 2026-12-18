# m8/ex02 – Kod kraju na etykiecie przewozowej: posprzątaj, ale tylko swoje

**Do sceny:** m8/s02 · **Slajdy:** 8.2 (Zasada harcerza · Zakres porządków w ramach zadania)
**Technika:** zasada harcerza / Boy Scout Rule: Rename, usunięcie martwego kodu i powtórzenia, potem funkcja w osobnym commicie
**Kod:** `start/ShippingLabel.java` · kontrakt (nie zmieniaj): `Labels`, `Parcel`, `Address`, konstruktor `ShippingLabel()`; **cudzy kod (nie zmieniaj): `AddressFormatter`**
**Test:** `mvn -q test -Dtest='pl.training.exercises.m8.ex02_shipping_label.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Nowy przewoźnik zagraniczny wymaga kodu kraju odbiorcy na etykiecie, w osobnej linii pod adresem (`Kraj: PL`). Metoda `ShippingLabel.render` skleja napisy przez `r = r + ...` i nazywa wszystko jedną literą. Ma `== true` i martwą metodę `legacyBarcode`. Adres formatuje `AddressFormatter`, klasa zespołu Logistyka używana też przez faktury i zwroty.

## Zadanie

Dodaj linię `Kraj: <kod>` pod adresem. Przy okazji posprzątaj `ShippingLabel`, bo to kod, który zadanie zmienia. Nie zmieniaj:

- `AddressFormatter`;
- wielkości liter miasta i odbiorcy;
- kolejności i treści pozostałych linii.

## Kroki

1. **Commit „porządki”:**
   - nazwy (`parcel`, `label`, `line`);
   - `StringBuilder`;
   - stałe nadawcy i separatora;
   - `if (parcel.fragile())`;
   - usunięty `legacyBarcode`.

   `StartTest` ma być zielony bez zmiany zatwierdzonego wydruku.
   **Dlaczego:** porządki muszą dać się ocenić kryterium „nic się nie zmieniło” i cofnąć niezależnie od funkcji.
2. **Commit „funkcja”:** linia `Kraj: ...` pod adresem i zatwierdzenie nowego wydruku (`m8-ex02-label-with-country.txt`).
   **Dlaczego:** zmiana wydruku to zmiana funkcji. Ma własny commit i własny test.

## Na co uważać

- **Miasto wielkimi literami** („przewoźnicy tak wolą”) albo „poprawione” nazwisko odbiorcy. To zmiana wydruku, a nie porządek. Łapie to `cityAndRecipientKeepOriginalCase` (`31-147 Kraków`).
- **Kod kraju dopisany w `AddressFormatter`.** Najkrótsza droga, ale to moduł innego zespołu, a zmiana zmieniłaby też faktury i zwroty. Łapie to `sharedFormatterUntouched`: źródło klasy jest porównywane z zatwierdzonym. Zmianę w cudzym module zgłasza się właścicielowi jako osobne zadanie.
- **Zgubiony znak `\n` albo zmieniony separator przy przepisywaniu na `StringBuilder`.** Łapie to golden master `labelMatchesApprovedOutput`.
- **Ostrzeżenie dla paczek delikatnych.** Uproszczenie warunku nie może go zgubić (`fragileWarningOnlyWhenFragile`).

## Gotowe, gdy

- Po commicie porządków `StartTest` jest zielony na twoim kodzie.
- Po commicie funkcji twój kod przechodzi `SolutionTest` (podmień pakiet w hooku albo porównaj z rozwiązaniem).
- `git diff` commitu porządków nie zawiera zmian w `AddressFormatter` ani w plikach `approved/`.

## Rozwiązanie

Rozwiązanie jest w pliku `solution/ShippingLabel.java`. Kod kraju jest doklejany w etykiecie, a nie w formaterze adresu. Właściciel `AddressFormatter` może kiedyś dodać kraj do wspólnego formatu, ale to jego decyzja i jego zadanie.

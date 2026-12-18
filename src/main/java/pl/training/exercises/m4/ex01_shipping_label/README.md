# m4/ex01 – Etykieta przesyłki: jedna metoda z pętlą, dwoma licznikami i `try/finally`

**Do sceny:** m4/s01 · **Slajdy:** 4.1
**Technika:** wyodrębnienie metody / Extract Method
**Kod:** `start/ShippingLabelPrinter.java` · kontrakt (nie zmieniaj): `LabelPrinting`, `Shipment`, `Parcel`, `LabelDevice`, `LabelWriter`, konstruktor `ShippingLabelPrinter(LabelDevice)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m4.ex01_shipping_label.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Magazyn drukuje etykietę zbiorczą przesyłki: adresy, linie paczek zwykłych, sumę sztuk i wagi, a na końcu ostrzeżenia dla paczek delikatnych. Zadanie drukarki trzeba zamknąć zawsze, także gdy skończy się taśma, bo inaczej drukarka blokuje kolejne przesyłki.

Kurier chce, żeby ostrzeżenia dla paczek delikatnych miały inny format. Dziś ta zmiana wymaga czytania całej metody `print`, w której wszystko dzieje się w jednym bloku `try`.

## Zadanie

Wyodrębnij z `print` metody nazwane według celu: adresy, paczki zwykłe, suma, ostrzeżenia. Nie zmieniaj tekstu etykiety, kolejności linii ani tego, że zadanie drukarki zamyka się zawsze dokładnie raz.

## Kroki

1. **Adresy.** Trzy linie nadawcy i odbiorcy wyodrębnij (⌥⌘M) do metody prywatnej.
   **Dlaczego:** fragment tylko czyta `writer` i `shipment`, więc dostaje je jako parametry. To ruch bez ryzyka na początek.
2. **Pętla paczek zwykłych.** Zauważ, że modyfikuje dwie zmienne używane później: `printed` i `weight`. Jedna metoda nie zwróci obu.
   **Dlaczego:** slajd „Przepływ danych”, wiersz 4: podziel fragment. Np. najpierw wybierz paczki zwykłe do listy, potem osobno wypisz linie, policz sztuki i zsumuj wagę.
3. **Ostrzeżenia.** Wyodrębnij drugą pętlę w całości, razem z jej `continue` (albo zamień `continue` na warunek).
   **Dlaczego:** `continue` dotyczy pętli wewnątrz fragmentu, więc po przeniesieniu znaczy to samo.
4. **`try/finally` zostaje w `print`.** Wyodrębniane fragmenty mają leżeć w całości wewnątrz bloku `try`. Wolno też wyodrębnić cały `try/finally` naraz. Nie wolno przesuwać instrukcji przez granicę bloku.
   **Dlaczego:** `finally` wyznacza zakres, w którym zamknięcie jest gwarantowane (slajd „Przepływ sterowania we fragmencie”).

## Na co uważać

- **`close()` poza `finally`.** Jeśli przy porządkowaniu zamknięcie trafi na koniec wyodrębnionej metody albo za blok, błąd drukarki zostawi zadanie otwarte. Łapie to `writerIsClosedWhenWritingFails` (sprawdzone: przy `close()` bez `finally` ostatnim zdarzeniem jest linia paczki).
- **Licznik jako parametr.** `void writeStandard(LabelWriter w, Shipment s, int printed)` niczego nie zwróci wywołującemu: Java przekazuje kopię wartości. Łapie to `printsExactLabel` (wynik 0 zamiast 2).
- **Zgubione `continue`.** Delikatna paczka nie może trafić do linii `PACZKA` ani do sumy. Łapie to `fragileParcelIsNotCounted`.

## Gotowe, gdy

- `StartTest` jest zielony.
- `print` ma najwyżej kilka linii w bloku `try` i każda jest wywołaniem metody nazwanej według celu.
- Wszystkie nowe metody są prywatne.
- Żadna metoda nie zwraca ani nie przyjmuje „licznika do zwiększenia”.

## Rozwiązanie

`solution/ShippingLabelPrinter.java`. Zwróć uwagę na dwie rzeczy:

- `try/finally` zostało w `print` w całości, a `return standard.size()` stoi wewnątrz `try`, więc zamknięcie wykona się także po zwrocie wyniku.
- Dwa akumulatory zniknęły dzięki podziałowi: lista paczek zwykłych jest obliczana raz, a liczba i waga to osobne, proste zapytania o tę listę.

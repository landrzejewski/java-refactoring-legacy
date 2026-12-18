# Moduł 6, scena s10. Replace Implicit Tree with Composite - zestawy baru

**Technika:** Replace Implicit Tree with Composite (Kerievsky), test różnicowy · **Slajd:** 6.9
**Kod:** `start/BarMenu.java` · **Test:** `scripts/warsztat.sh test m6/s10` (albo ⌃R w IntelliJ na `S10EquivalenceTest` i `S10DifferentialTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s10”

## Teoria

Ukryte drzewo (implicit tree) to hierarchia zapisana w reprezentacji, która jej nie wyraża: w napisie, w zagnieżdżonych listach, w mapach. Znaczenie elementu wynika z jego pozycji („pierwszy element to nazwa”) i z typu sprawdzanego w czasie działania. Każda operacja na takim drzewie musi od nowa analizować format, a kompilator nie wie, jaki kształt mają dane.

Kompozyt (Composite) robi z drzewa jawne typy. **Komponent** (`MenuItem`) to wspólny interfejs pozycji. **Liść** (`Product`) nie ma elementów podrzędnych. **Kompozyt** (`Combo`) przechowuje elementy i realizuje operację, wołając ją na każdym z nich. Klient woła `price()` na korzeniu i nie musi wiedzieć, jak głęboko sięga drzewo.

Gdy stary format przychodzi z zewnątrz albo jest zapisany na stałe, obie postacie żyją przez jakiś czas obok siebie. Konwerter (tu `MenuMapper`) tłumaczy starą postać na Kompozyt i zgłasza błąd dla danych, których nie da się wiernie odwzorować, zamiast je pomijać. Test różnicowy porównuje starą i nową wersję na wielu losowych danych, ale nie zastępuje niezależnych oczekiwań: jeśli stary kod ma błąd, nowy powtórzy go wiernie.

Kiedy to przesada: drzewo o jednym poziomie z jedną operacją obsłuży zwykły rekord z listą pozycji. Kompozyt opłaca się, gdy zagnieżdżenie jest dowolne, a operacji na drzewie jest kilka.

## Sytuacja

Zestaw combo to zagnieżdżona lista: pierwszy element to nazwa, kolejne to `"nazwa=cena"` albo podzestawy.

```java
List.of("Zestaw Duo", "Popcorn L=18.00",
        List.of("Napoje", "Cola 0.5=9.00", "Cola 0.5=9.00"), "Nachos=14.00")
```

`BarMenu.price` i `BarMenu.render` osobno powtarzają tę samą analizę: `instanceof`, rzutowanie, szukanie `'='`, ten sam wyjątek dla nieznanego elementu. Nowa operacja, np. liczba produktów w zestawie, byłaby trzecią kopią. Do tego `render` dla każdego zestawu woła `price`, które znów przechodzi całe poddrzewo. Komunikaty błędów („combo needs a name”, „product needs a price: ...”, „unsupported element: ...”) są częścią zachowania.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s10 0 1` (0 = start).

1. **Kompozyt i mapper obok starego kodu (`step1`).** Nowe typy: `sealed interface MenuItem` (`name()`, `price()`, `render(depth, text)`), liść `Product(name, price)` i niemutowalny `Combo(name, items)`. `MenuMapper.fromNested(list)` tłumaczy stary format na drzewo z tymi samymi komunikatami błędów. `BarMenu` bez zmian.
   **Dlaczego:** najpierw budujemy cel i sprawdzamy go testem różnicowym, zanim jakikolwiek klient zacznie z niego korzystać. Kod produkcyjny jeszcze się nie zmienia.
2. **`price` na Kompozycie (`step2`).** `BarMenu.price` to jedna linia: `MenuMapper.fromNested(combo).price()`. Pętla z `instanceof` i `requireName` znikają.
   **Dlaczego:** jedna operacja naraz. Stary `render` nadal działa, bo woła nowe `price`.
3. **`render` na Kompozycie (`step3`).** `BarMenu.render` mapuje listę i woła `render(0, text)` na drzewie. Prywatna rekurencja i `productPrice` znikają. W `BarMenu` nie ma już `instanceof` ani rzutowań.
   **Dlaczego:** cała wiedza o starym formacie jest w mapperze, a operacje są na typach. Format wejściowy (zagnieżdżone listy) zostaje, bo jego zmiana to osobna decyzja z osobnym testem.

## Na co uważać

- Test różnicowy jako jedyny test to za mało: dlatego `S10EquivalenceTest` ma oczekiwania policzone ręcznie.
- Mapper musi obsłużyć `null` jak start (`unsupported element: null`). `switch` z wzorcami bez `case null` rzuciłby `NullPointerException`.
- Mapper sprawdza całe drzewo przed liczeniem. Dla pustej listy przekazanej wprost do `render` krok 3 zgłasza „combo needs a name”, a start rzucał wyjątek indeksu. To drobna zmiana zachowania dla błędnych danych; test jej nie widzi, bo zawsze woła najpierw `price`.
- `Combo.render` nadal liczy `price()` dla każdego zestawu, więc koszt przy głębokim zagnieżdżeniu jest taki sam jak w start. Kompozyt sam z siebie tego nie naprawia.
- Brak limitu głębokości dla niezaufanych danych grozi `StackOverflowError`, a lista zawierająca samą siebie to nieskończona rekurencja w obu wersjach.

## Testy

- `S10EquivalenceTest` - niezależne oczekiwania policzone ręcznie, dla start i każdego kroku: zestaw z podzestawem (cena i wydruk), pusty zestaw, brak nazwy, element nieobsługiwany, element `null`, produkt bez ceny.
- `S10DifferentialTest` - 500 losowych drzew ze stałym ziarnem (wynik powtarzalny), także z błędnymi elementami. `compositeFromMapperMatchesLegacyAlready` porównuje start z mapperem i Kompozytem z kroku 1, `finalBarMenuMatchesLegacy` porównuje start z `BarMenu` z kroku 3.

## Efekt

Drzewo ma typy zamiast konwencji „pierwszy element to nazwa”. `BarMenu` to dwie delegacje do drzewa, a wiedza o starym formacie jest w jednym miejscu (`MenuMapper`). Nowa operacja, np. liczba produktów, to metoda w `MenuItem` zaimplementowana w liściu i w kompozycie, bez kolejnej kopii analizy list.

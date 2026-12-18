# m4/s07 – Karta podarunkowa z publicznym saldem: hermetyzacja pola i operacje zamiast settera

**Slajdy:** 4.7 (Hermetyzacja i ukrywanie informacji · Hermetyzacja pola · Ograniczenia hermetyzacji pola)
**Technika:** hermetyzacja pola / Encapsulate Field (Fowler, wyd. 2: Encapsulate Variable), usunięcie metody zapisu / Remove Setting Method, „mów, nie pytaj” (Tell, Don't Ask); ukrywanie informacji (Parnas, 1972)
**Kod:** `start/GiftCard.java`, `start/CheckoutService.java`, `start/RefundService.java` · kontrakt (nie zmieniaj): `JsonLikeExport`, konstruktor `GiftCard(String, BigDecimal, Date)`, `CheckoutService.payWithGiftCard(GiftCard, BigDecimal, Date)`, `RefundService.refundToGiftCard(GiftCard, BigDecimal)`
**Test:** `scripts/warsztat.sh test m4/s07` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Parnas (1972) zaproponował podział systemu według decyzji projektowych, które mogą się zmienić. Każdy moduł ukrywa jedną taką decyzję. **Hermetyzacja** to mechanizm języka, który to umożliwia: dane obiektu są dostępne tylko przez jego metody. Pole publiczne łamie tę zasadę na trzy sposoby:

- każdy kod zapisze w nim dowolną wartość;
- sposób przechowywania staje się częścią interfejsu;
- nie ma miejsca, w którym da się wykryć albo zarejestrować zmianę.

Mechanika:

1. dodaj metody odczytu i zapisu;
2. zastępuj bezpośrednie odwołania po jednym;
3. pole `private`, a kompilator wskaże pominięte miejsca;
4. zastąp wywołania settera operacjami, które opisują cel (`withdraw`, `redeem`), i usuń nieużywany setter (Remove Setting Method).

Krok 4 przenosi obliczenie do obiektu, który ma dane: klient wydaje polecenie, zamiast czytać, liczyć i zapisywać.

Ograniczenia:

- **Para get/set nic nie chroni.** Ochrona zaczyna się dopiero od operacji dziedziny.
- **Dodanie warunku** do nowej operacji (np. odrzucenie wydatku ponad saldo) zmienia zachowanie, więc robi się je osobno, z testem.
- **Getter zwracający `Date` albo tablicę** wycieka stan, więc zwraca się kopię albo typ niezmienny.
- **Frameworki czytają obiekty na swój sposób.** Jackson serializuje pola publiczne i metody `getX()`, więc po ukryciu pola za `balance()` bez `get` klucz znika, a nowa metoda `getX()` dodaje klucz. JPA wybiera dostęp według położenia `@Id`.

## Sytuacja

```java
public class GiftCard {
    public final String code;
    public BigDecimal balance;
    public Date expiresAt;
}
card.balance = card.balance.subtract(amount);   // CheckoutService
card.balance = card.balance.add(amount);        // RefundService
```

Dział finansów chce, żeby każda zmiana salda trafiała do dziennika operacji karty. Dziś nie ma takiego miejsca: saldo zmienia każdy, kto ma referencję. Kartę eksportuje się do systemu księgowego przez `JsonLikeExport` (zachowuje się jak Jackson), a księgowość czyta klucze `balance`, `code` i `expiresAt`.

## Kroki

0. **Przeczytaj `GiftCardContractTest`.** Test `overspendingStillPassesAndGoesNegative` utrwala obecne zachowanie, choć wygląda na błąd. `exportFormatIsUnchanged` pilnuje formatu dla księgowości.
1. **Metody dostępu (`step1`).** ⌃T → Encapsulate Fields, zaznacz „Use accessors even when field is accessible”, bez zmiany widoczności. Nazwy `getBalance`, `setBalance`, `getExpiresAt`, `setExpiresAt` i `getCode`. Serwisy przechodzą na nie po jednym.
   **Dlaczego:** każde miejsce jest małą zmianą, a pole publiczne nadal działa, więc nic się nie psuje w połowie.
2. **Pola prywatne (`step2`).** `private` na trzech polach. Kompilator wskaże pominięte miejsca.
   **Dlaczego:** od teraz jedyną drogą do danych są metody karty. Eksport nie zmienił formatu, bo czyta `getX()`.
3. **Operacje zamiast settera (`step3`).** `redeem(amount)` i `refund(amount)` w karcie. Serwisy wołają operacje, a `setBalance` i nieużywane `setExpiresAt` znikają.
   **Dlaczego:** dopiero teraz karta kontroluje każdą zmianę salda. Dziennik operacji to jedna linia w `redeem` i `refund`. Reguły „nie wolno wydać więcej” celowo nie dodajemy.
4. **Data bez wycieku (`step4`).** Konstruktor i `getExpiresAt()` robią kopię `Date`.
   **Dlaczego:** `Date` jest modyfikowalna. Klient mógł zmienić ważność karty przez `card.getExpiresAt().setTime(...)`. **To już nie refaktoryzacja – osobny commit i osobny test** (`Step4Test.expiryDateDoesNotLeak`): kod, który polegał na wspólnym obiekcie daty, zachowa się inaczej. `LocalDate` zmieniłby format w eksporcie, więc to osobna decyzja.

## Na co uważać

- **Getter bez `get`.** `balance()` wygląda nowocześnie, ale eksport (jak Jackson) widzi tylko `getX()`. Po kroku 2 klucz `balance` znika z JSON. Łapią to `exportFormatIsUnchanged` i `payReducesBalance` (próba w `step4`: brak klucza `balance`).
- **Reguła „przy okazji”.** Wyjątek „brak środków” w `redeem` wygląda na oczywistą poprawkę, ale płatność, która dotąd przechodziła, teraz rzuca wyjątek. Łapie to `overspendingStillPassesAndGoesNegative` (próba: `IllegalStateException`). Nową regułę wprowadza się osobnym commitem: zmienia się wtedy ten test i dochodzi test nowego zachowania (punkt 7.8).
- **Granica ważności.** `before(now)`: w chwili wygaśnięcia karta jeszcze działa (`cardWorksAtExpiryInstant`).
- **Para get/set jako „hermetyzacja”.** Po kroku 2 kod wygląda porządnie, a karta dalej niczego nie pilnuje. Krok 3 jest właściwą zmianą.

## Testy

`GiftCardContractTest<C>` (abstrakcyjny, generyczny po klasie karty, 6 testów) przechodzi dla `start` i każdego kroku:

- płatność i zwrot;
- wydatek ponad saldo (test charakteryzujący);
- wygasła karta z komunikatem i granica ważności;
- format eksportu.

Hooki używają tylko konstruktora karty i dwóch serwisów, które istnieją w każdym wariancie. `Step4Test` ma dodatkowy test `expiryDateDoesNotLeak`, bo kopia daty to świadoma zmiana zachowania kroku 4.

## Efekt

Saldo zmienia się wyłącznie przez `redeem` i `refund`. Dziennik operacji, limit albo blokada karty to zmiana w jednej klasie. Format eksportu dla księgowości się nie zmienił. Następny krok, już poza refaktoryzacją: reguła „bez salda ujemnego” z testem nowego zachowania.

## Pytanie kontrolne

Dlaczego para metod `getBalance`/`setBalance` nie chroni reguł karty? Od którego kroku mechaniki karta naprawdę kontroluje swoje saldo?

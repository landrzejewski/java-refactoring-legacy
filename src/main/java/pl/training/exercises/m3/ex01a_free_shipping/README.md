# m3/ex01a – Próg darmowej dostawy: raz pętla, raz strumień

**Do sceny:** m3/s01a · **Slajdy:** 3.1 (Zasada DRY · Powtórzenie wiedzy w różnej postaci)
**Technika:** Extract Class (Fowler), zastąpienie kopii odwołaniem do właściciela reguły
**Kod:** `start/CartPage.java`, `start/ConfirmationMail.java` · kontrakt (nie zmieniaj): `CheckoutMessages`, konstruktor `Checkout()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m3.ex01a_free_shipping.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Zamówienie za co najmniej 200 zł ma darmową dostawę, a poniżej tej kwoty dostawa kosztuje 14,99 zł. Regułę znają dwa miejsca:

- **koszyk** (`CartPage`) sumuje pozycje pętlą i porównuje z `200.00` przez `compareTo(...) >= 0`;
- **e-mail z potwierdzeniem** (`ConfirmationMail`) sumuje strumieniem, liczy brakującą kwotę od `200` i sprawdza jej znak.

Tekstowo te fragmenty nie mają ze sobą nic wspólnego. Marketing chce podnieść próg do 250 zł na okres świąteczny. Jeśli zmiana trafi tylko do koszyka, e-mail będzie obiecywał darmową dostawę, której klient nie dostał.

## Zadanie

Daj regule jednego właściciela, tak żeby zmiana progu albo opłaty była jedną linią. Nie zmieniaj tekstów e-maila, kwot ani kontraktu.

## Kroki

1. **Nazwij wiedzę.** Wypisz, co jest regułą: próg, opłata, sposób sumowania, znaczenie „co najmniej”.
   **Dlaczego:** dopiero wtedy widać, że `signum() > 0` w e-mailu to ta sama granica co `>= 0` w koszyku, tylko zapisana od drugiej strony.
2. **Wydziel `FreeShippingRule` z koszyka** (próg, opłata, `isFree`, `shipping`) i niech koszyk z niego korzysta.
   **Dlaczego:** właściciel powstaje z kopii o najczytelniejszej postaci, bez zmiany jej znaczenia.
3. **Podmień kopię w e-mailu.** E-mail pyta regułę, czy dostawa jest darmowa i ile brakuje do progu.
   **Dlaczego:** ta sama kopia, inna postać. Łączymy od razu, bez czekania na trzecie wystąpienie, bo wiadomo, że to ta sama reguła biznesowa (slajd „Podobieństwo kodu a powtórzenie wiedzy”).

## Na co uważać

- **Granica.** Koszyk za dokładnie 200,00 zł ma darmową dostawę. Ruch „powyżej 200” (`> 0` zamiast `>= 0` w koszyku) i ruch „brakuje 0,00 zł” (`signum() >= 0` zamiast `> 0` w e-mailu) wykrywa test `exactlyThresholdIsFree`. Drugiej strony granicy pilnuje test `oneCentBelowThreshold`: przy 199,99 zł koszyk liczy opłatę, a e-mail podaje, że brakuje 0,01 zł.
- **Skala kwoty.** E-mail pokazuje `200.00`, a nie `200`. Przy pustym koszyku łatwo zgubić skalę (test `emptyCart`).
- **Testy też są wiedzą.** Jeśli próg zmieni się na 250 zł, kontrakt trzeba poprawić w jednym miejscu. Zobacz, ile literałów `200` jest w teście, i zastanów się, czy test nie powinien znać progu tylko raz.

## Gotowe, gdy

- Testy zachowania w `StartTest` są zielone.
- Po zmianie hooka `filesWithThreshold()` w `StartTest` z 2 na 1 miara `filesThatKnowTheThreshold` też jest zielona.
- Ani koszyk, ani e-mail nie zawierają liczby 200 ani 14.99.

## Rozwiązanie

`solution/FreeShippingRule.java`. Zwróć uwagę, że właściciel reguły ma też sumowanie koszyka. Gdyby każde miejsce sumowało po swojemu (np. jedno z rabatami, drugie bez), reguła znów miałaby dwie postacie.

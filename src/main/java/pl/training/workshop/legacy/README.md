# ShopLegacy – stary sklep internetowy, punkt wyjścia warsztatu

**Kod:** `ShopManager.java`, `LegacyDb.java`, `LegacyMailer.java`, `LegacyPaymentGateway.java`
**Test:** `ShopManagerGoldenMasterTest` (`mvn -q test -Dtest=ShopManagerGoldenMasterTest`, albo ⌃⇧R w IntelliJ)
**Slajdy:** część 1 (kod legacy) i 2.7 (test charakteryzujący, wynik wzorcowy)

## Rola w warsztacie

`ShopManager` obsługuje cały sklep w jednej klasie. Należą do niego:

- katalog i stany magazynowe;
- klienci;
- zamówienia z rabatami i dostawą;
- płatności i punkty lojalnościowe;
- wysyłka i powiadomienia;
- anulowanie i zwroty;
- faktury;
- raport dnia.

Dane leżą w tablicach `Object[]` wspólnej, statycznej bazy. Typy zamówień i klientów to kody liczbowe, a kwoty to `double`.

Sceny modułów 1–9 to małe wycinki tego kodu albo jego kopie. W każdej scenie trzeba rozwiązać jeden problem. Gdy scena mówi „tak jak w `ShopManager`”, tutaj można to sprawdzić.

**Tego kodu nie refaktoryzujemy.** Jest celowo zły i taki zostaje, bo jest materiałem dla wszystkich modułów. Pełne kopie mają tylko dwie sceny:

- `m7/s10_god_class`: kampania rozbicia klasy-Boga (slajd 7.10),
- `m9/s09_modular_monolith`: wydzielenie modułu lojalności (slajd 9.9).

## Co zabezpiecza golden master

Test uruchamia jeden dzień sklepu. Ma stały zegar (`ShopManager.clock` to jedyny szew w klasie), te same produkty, klientów i operacje. Następnie zapisuje wszystko, co da się zaobserwować:

- wyniki operacji,
- pocztę,
- dziennik bramki płatności,
- tabele,
- raport.

Wynik porównuje z plikiem `src/test/resources/approved/shop-manager.txt` (slajd 2.7, „Wynik wzorcowy”).

Gdy wynik się zmieni, test zapisze obok plik `shop-manager.txt.received` i pokaże pierwsze różnice. Zatwierdzenie zmiany to świadome skopiowanie tego pliku, wykonane dopiero po przeczytaniu różnic.

## Defekty, które golden master utrwala, a nie naprawia

Wynik wzorcowy mówi, jak system działa, a nie jak powinien działać (slajd 2.7). Przy czytaniu wyniku warto zauważyć:

- **Rabat ilościowy** działa od 11 sztuk, choć regulamin mówi o 10 (`items > 10`).
- **Zwrot telefonu** to 1299,99 zł, czyli cena katalogowa, choć klient zapłacił 1128,51 zł po rabatach.
- **Faktura za ZAM-2** liczy netto z ceny katalogowej i pomija rabaty z zamówienia.
- **Anulowanie opłaconego zamówienia** zwraca pieniądze, ale nie odbiera punktów lojalnościowych.
- **Reguła punktów** („1 pkt za 10 zł, stały klient podwójnie”) jest zapisana dwa razy, w `pay` i w `returnItem`.

Każdy z tych punktów to osobna decyzja właściciela reguły, osobny test i osobny commit. Nie poprawiamy ich przy okazji refaktoryzacji (slajd 2.2, „Pętla małych kroków”).

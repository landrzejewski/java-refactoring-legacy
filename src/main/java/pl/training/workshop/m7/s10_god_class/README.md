# m7/s10 – ShopManager robi wszystko: stopniowy podział klasy Bóg

**Slajdy:** 7.10 (Klasa Bóg: definicja i rozpoznawanie · Przepisanie a stopniowy podział · Rozbicie klasy, która robi wszystko (Remove God Classes) · Zakres i zakończenie podziału)
**Technika:** stopniowy podział klasy Bóg (Remove God Classes): test charakteryzujący (Feathers), Extract Class, Move Method, Move Field (Fowler); zastąpienie `Object[]` klasą
**Kod:** `start/ShopManager.java` (wierna kopia `legacy/ShopManager` z własnymi `LegacyDb`, `LegacyMailer`, `LegacyPaymentGateway`) · kontrakt (nie zmieniaj): `Shop`, konstruktor `ShopManager()`, pole `ShopManager.clock`
**Test:** `scripts/warsztat.sh test m7/s10` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Klasa Bóg (Arthur Riel) skupia większość logiki obszaru, a pozostałe klasy są przy niej tylko pojemnikami na dane. Długość jest objawem, ale nie definicją. Lanza i Marinescu rozpoznają ją po trzech metrykach naraz:

| Metryka | Co mierzy | Sygnał |
| --- | --- | --- |
| WMC | suma złożoności cyklomatycznej metod | bardzo wysoka |
| TCC | odsetek par metod korzystających ze wspólnych pól | poniżej 1/3 |
| ATFD | liczba atrybutów innych klas używanych bezpośrednio lub przez akcesory | więcej niż kilka |

Napisanie takiej klasy od nowa jest kuszące, ale ryzykowne (Spolsky o Netscape). Stara klasa zawiera nieopisane reguły i poprawki, zmienia się w trakcie przepisywania, a korzyść przychodzi dopiero na końcu. Bezpieczniejszy jest **stopniowy podział**: seria niezależnych kroków, po każdym działający system. Klasa pierwotna zostaje fasadą z niezmienionym interfejsem publicznym i deleguje.

Pięć kroków ze slajdu:

1. test charakteryzujący wyników, stanu i skutków ubocznych w kolejności;
2. wybór spójnej części, której dotyczy najbliższa zmiana i która ma najmniej powiązań;
3. Extract Class / Move Method / Move Field bez zmian w kodzie;
4. ponowne uruchomienie testu – wynik identyczny;
5. powtórka, dopóki przynosi korzyść.

Dane bez typu (`Object[]`, `Map<String, Object>`) zastępuje się klasami wcześnie, bo od tej chwili dostęp kontroluje kompilator.

## Sytuacja

`ShopManager` ma ok. 250 linii i obsługuje katalog, klientów, zamówienia, cennik, płatności, punkty, wysyłkę, powiadomienia, zwroty, faktury i raport. W ShopManager widać wszystkie trzy objawy z tabeli metryk: `placeOrder` ma kilkanaście rozgałęzień, metody prawie nie dzielą własnych pól klasy (wspólny jest tylko `clock`, używany w trzech metodach; resztę danych biorą ze statycznych tabel `LegacyDb`), a dane innych „klas” są czytane po indeksach `(double) o[4]`, `(int) c[5]`.

W najbliższym czasie zaplanowano dwie zmiany:

- dział finansów chce poprawić rabat ilościowy (regulamin mówi „od 10 sztuk”, kod liczy od 11);
- dział marketingu chce zmienić treści powiadomień i dodać SMS przy płatności.

Obie wymagają dziś edycji `placeOrder`, `pay` i `ship` w klasie, której nikt nie rozumie w całości.

## Kroki

0. **Test charakteryzujący (`GodClassContractTest`).** Ten sam „jeden dzień sklepu” co `ShopManagerGoldenMasterTest` zapisuje wyniki operacji, pocztę, dziennik bramki, audyt, tabele i raport. Wszystkie kroki porównują się z jednym plikiem `approved/m7-s10-god-class.txt`, który jest bajt w bajt równy `shop-manager.txt`. Przeczytaj go przed pierwszym ruchem.
1. **Typ dla wiersza zamówienia (`step1`).** `Object[]` w tabeli `ORDERS` zastępuje klasa `OrderData`, a `(double) o[4]` zamienia się w `o.total()`. Kwoty zostają `double`, status zostaje kodem liczbowym.
   **Dlaczego:** od tej chwili kompilator pilnuje kolumn zamówienia. Kolejne przeniesienia nie mogą pomylić indeksu. `OrderData` to klasa, a nie rekord, bo status zmienia się w miejscu (`o[5] = 1`). Rekord wymagałby podmiany wiersza w mapie, czyli zmiany sposobu aktualizacji.
2. **Wydzielenie cennika (`step2`).** Blok rabatów, dopłat, dostawy i zaokrąglenia z `placeOrder` trafia bez zmian do `PriceList.finalTotal(...)`. `placeOrder` deleguje.
   **Dlaczego:** tej części dotyczy najbliższa zmiana (próg rabatu), a powiązań ma najmniej: czyta tylko typ klienta i liczbę jego zamówień. Pętla sumująca zostaje w `placeOrder`, bo przy okazji sprawdza produkty i stany. Jej rozdzielenie to osobny ruch.
3. **Wydzielenie powiadomień (`step3`).** Wszystkie wywołania `LegacyMailer.send` (pięć, w tym dwa w `ship`: SMS albo e-mail) trafiają do czterech metod `NotificationCenter` (`lowStock`, `orderPlaced`, `paymentReceived`, `shipped`). Wywołania stoją w tych samych miejscach.
   **Dlaczego:** to druga planowana zmiana. Kolejność skutków (zmiana stanu magazynu, audyt, poczta) się nie zmienia, bo każde wywołanie zostaje tam, gdzie było `send`.

Tu kampania się kończy. Płatności, zwroty, faktury i raport nie są celem najbliższych zmian, więc ich wydzielanie dziś nic nie daje (slajd „Zakres i zakończenie podziału”).

## Na co uważać

- **Zmiana typu kwot przy przenoszeniu.** Ruch: przepisanie cennika na `BigDecimal` „skoro już go ruszamy”. Dla 11 kabli firma płaci w start 207.95 (`double`), a w dokładnej arytmetyce 207.96. Łapie to `priceListKeepsDoubleArithmetic` i golden master (linie ZAM-3).
- **Poprawka przy okazji.** Ruch: zmiana `items > 10` na `items >= 10` w commicie z wydzieleniem `PriceList`. Commit, który przenosi kod i zmienia regułę, nie pozwala ustalić przyczyny różnicy. Łapie to `volumeDiscountThresholdUnchanged` (204.04 zamiast 213.99). Poprawka progu to już nie refaktoryzacja – osobny commit i osobny test, po decyzji działu finansów.
- **Kolejność skutków.** Ruch: zebranie powiadomień z `placeOrder` w jedno miejsce, np. potwierdzenie przed pętlą stanów. Łapią to `lowStockMailBeforeConfirmation` i golden master (sekcja MAIL).
- **Fasada musi zostać.** Ruch: „przy okazji” zmiana nazwy albo sygnatury metody publicznej, np. `points` → `loyaltyPoints`. Klienci `ShopManager` wymagaliby zmian. Łapie to `publicApiUnchanged`.
- **Przepisanie zamiast podziału.** Nowa klasa `Shop2` „od zera” musiałaby odtworzyć wszystkie defekty z `legacy/README.md` (próg 11 sztuk, zwrot po cenie katalogowej, anulowanie bez odebrania punktów). Golden master pokaże każdy, którego nie odtworzy.

## Testy

- `GodClassContractTest` (abstrakcyjny) zawiera golden master i cztery testy celowane w pułapki slajdu: arytmetykę `double`, próg rabatu, kolejność poczty i publiczny interfejs (przez refleksję).
- `VariantGlobals` czyści i czyta statyczny stan **z pakietu danego wariantu**. Każdy krok ma własne kopie `LegacyDb`, `LegacyMailer` i `LegacyPaymentGateway`, więc testy kroków nie dzielą stanu ani ze sobą, ani z `legacy`.
- Wszystkie warianty przechodzą te same 5 testów. Żaden krok nie zmienia zachowania.

## Efekt

Próg rabatu to teraz jedna linia w `PriceList`, a nowy SMS to jedna metoda w `NotificationCenter`. W obu przypadkach zmienia się klasa, która ma jednego właściciela i kilkadziesiąt linii. `ShopManager` dla klientów wygląda tak samo, a golden master daje ten sam wynik.

## Pytanie kontrolne

Dlaczego wydzielenie cennika i zamiana `double` na `BigDecimal` nie mogą trafić do jednego commita, skoro obie zmiany są „oczywiście dobre”?

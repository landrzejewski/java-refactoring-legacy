# m4/s01 – Zestawienie zaległości: wyodrębnienie metody z pętlą, `continue` i wczesnym `return`

**Slajdy:** 4.1 (Wyodrębnienie metody · Przepływ danych w wyodrębnianej metodzie · Mechanika wyodrębnienia metody · Przepływ sterowania we fragmencie)
**Technika:** wyodrębnienie metody / Extract Method (Fowler, wyd. 2: Extract Function)
**Kod:** `start/InvoiceStatementPrinter.java` · kontrakt (nie zmieniaj): `StatementPrinter`, `Invoice`, `InvoiceLine`, `AuditLog`, `StatementOutput`, konstruktor `InvoiceStatementPrinter(StatementOutput)`
**Test:** `scripts/warsztat.sh test m4/s01` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Wyodrębnienie metody przenosi fragment kodu do nowej metody nazwanej według **celu** fragmentu, a w jego miejscu zostawia wywołanie. Kryterium Fowlera to oddzielenie zamiaru od implementacji: jeśli trzeba przeczytać fragment, żeby wiedzieć, co robi, fragment zasługuje na nazwę. Sygnały: komentarz przed blokiem, powtórzony fragment, metoda mieszająca przebieg operacji ze szczegółami kroku. Sama długość niczego nie rozstrzyga.

Sygnaturę nowej metody wyznacza rola zmiennych lokalnych we fragmencie (slajd „Przepływ danych”):

| Rola zmiennej we fragmencie | Postać w nowej metodzie |
| --- | --- |
| tylko odczytywana | parametr |
| zadeklarowana i używana tylko we fragmencie | zmienna lokalna nowej metody |
| modyfikowana we fragmencie i używana po nim | wartość zwracana |
| dwie lub więcej takich zmiennych | podział fragmentu albo obiekt metody (7.2) |

Java przekazuje kopię wartości, a dla obiektu kopię referencji. Przypisanie do parametru nie zmienia zmiennej wywołującego. Zmiana stanu obiektu wskazywanego przez parametr jest za to widoczna po powrocie.

Przepływ sterowania: `return` we fragmencie kończy po przeniesieniu tylko nową metodę, a `break`/`continue` dotyczące pętli spoza fragmentu przestają się kompilować. Taki fragment najpierw przekształca się tak, by decyzję zwracał jako wartość. Bloki `try`, `finally` i `synchronized` wyodrębnia się w całości albo w całości z ich wnętrza. Kolejność skutków ubocznych zostaje bez zmian.

Nowa metoda jest prywatna. Metodę nieprywatną, niestatyczną i nie-`final` może nadpisać podklasa, a wtedy wywołanie w metodzie pierwotnej wykona cudzy kod.

## Sytuacja

`InvoiceStatementPrinter.print(Invoice, AuditLog)` to odpowiednik `printOwing` ze slajdu, osadzony w fakturach sklepu. Jedna metoda robi pięć rzeczy, a komentarze dzielą ją na bloki:

```java
// faktura anulowana albo storno: tylko znacznik, bez kwot i bez wpisu w audycie
if ("CANCELLED".equals(invoice.status()) || "VOID".equals(invoice.status())) {
    out.line("*** ANULOWANA ***");
    return "CANCELLED";
}
// suma zaległości: opłacone pozycje pomijamy
BigDecimal outstanding = BigDecimal.ZERO;
for (InvoiceLine line : invoice.lines()) {
    if (line.paid()) {
        continue;
    }
    outstanding = outstanding.add(line.amount());
}
audit.record("statement " + invoice.number() + " outstanding " + outstanding);
```

Żeby zmienić np. format szczegółów albo regułę „co jest anulowane”, trzeba przeczytać całość i uważać na `return`, `continue` i wpis audytu wciśnięty między bloki.

## Kroki

0. **Przeczytaj `StatementPrinterContractTest`.** Wydruk i audyt trafiają do jednego `EventLog`, więc test `printsExactStatementWithAuditInPlace` pilnuje jednocześnie tekstu i kolejności skutków.
1. **Nagłówek (`step1`).** Zaznacz trzy linie banera, ⌥⌘M, nazwa `printBanner`. Fragment tylko czyta `invoice`, więc faktura staje się parametrem. Komentarz `// nagłówek` znika, bo mówi to nazwa.
   **Dlaczego:** najprostszy fragment: jedno wejście, jedno wyjście, brak zmiennych modyfikowanych. Dobry na rozgrzewkę i na sprawdzenie, że IDE robi metodę `private`.
2. **Suma zaległości (`step2`).** Zaznacz deklarację `outstanding` razem z całą pętlą, ⌥⌘M, nazwa `outstandingAmount`. IDE samo rozpozna, że `outstanding` jest modyfikowana i używana dalej, więc zrobi z niej wartość zwracaną.
   **Dlaczego:** pętla wchodzi w całości, więc `continue` dotyczy pętli wewnątrz fragmentu i nadal działa. Akumulator jako wynik to wiersz 3 tabeli z przepływem danych.
3. **Szczegóły (`step3`).** Zaznacz od `out.line("klient: ...")` do `out.line("do zapłaty: ...")`, ⌥⌘M, nazwa `printDetails(invoice, outstanding)`. Wpis audytu zostaje w `print` nad wywołaniem.
   **Dlaczego:** fragment tylko czyta dwie zmienne, więc dostaje dwa parametry. Audyt nie należy do szczegółów, a jego miejsce między sumą a szczegółami to część zachowania.
4. **Decyzja o anulowaniu (`step4`).** Zaznacz samo wyrażenie warunku (nie cały `if`), ⌥⌘M, nazwa `isCancelled`. `return "CANCELLED"` zostaje w `print`.
   **Dlaczego:** blok z `return` przekazuje sterowanie poza fragment (slajd „Przepływ sterowania”). Decyzja wraca jako wartość logiczna, a wyjście z metody zostaje u wywołującego. `print` czyta się teraz jak spis kroków.

Różnice między krokami: `scripts/warsztat.sh diff m4/s01 1 2`.

## Na co uważać

- **Akumulator jako parametr.** Ręczne `void outstandingAmount(Invoice invoice, BigDecimal outstanding)` z przypisaniem w środku kompiluje się, ale wywołujący dalej ma `ZERO`: Java przekazuje kopię referencji. Łapią to `outstandingIsSumOfUnpaidLines` i `printsExactStatementWithAuditInPlace` (próba: wydruk „do zapłaty: 0”).
- **`return` w wyodrębnionym bloku.** Cały `if` przeniesiony do `void printCancellation(...)` kończy tylko nową metodę. Anulowana faktura dostaje wtedy wpis audytu i szczegóły, a wynik `PRINTED`. Łapią to `cancelledInvoiceIsNotAudited` i `voidInvoiceIsTreatedAsCancelled`. Przy takim fragmencie IntelliJ ostrzega o kilku punktach wyjścia albo sam proponuje metodę zwracającą wartość. To wskazówka, żeby najpierw wydzielić decyzję, a nie przeszkoda do obejścia ręcznym kopiowaniem.
- **„Wyrównanie” granic fragmentu.** Kusi, żeby przesunąć `audit.record(...)` za szczegóły i wyodrębnić jeden duży fragment. To zmienia kolejność skutków. Łapią to `auditIsRecordedBetweenBannerAndDetails` i test dokładnego wydruku.
- **Pętla bez nagłówka.** Wyodrębnienie samego wnętrza pętli z `continue` się nie skompiluje (`continue` poza pętlą). Wyodrębnia się całą pętlę albo najpierw zamienia `continue` na warunek.
- **Widoczność.** `extractedMethodsArePrivate` czyta źródło wariantu i wymaga, by poza `print` wszystkie metody były prywatne.

## Testy

`StatementPrinterContractTest` (abstrakcyjny) ma 8 testów, wspólnych dla `start` i wszystkich kroków:

- dokładny wydruk z audytem na swoim miejscu;
- suma zaległości, pominięcie opłaconych pozycji, faktura w całości opłacona;
- anulowana i storno: wynik `CANCELLED`, brak audytu;
- kolejność: audyt między nagłówkiem a szczegółami;
- prywatność wyodrębnionych metod (test czyta źródło wariantu przez `variantPackage()`).

Podklasy `StartTest` … `Step4Test` podają tylko konstruktor wariantu i nazwę jego pakietu.

## Efekt

`print` składa się z pięciu nazwanych kroków (nagłówek, decyzja o anulowaniu, suma, audyt, szczegóły) i czyta się jak opis przebiegu. Zmiana formatu szczegółów dotyczy tylko `printDetails`, a nowy status „anulowanej” faktury tylko `isCancelled`. Fragment `outstandingAmount` można przenieść do `Invoice` (to już 4.5).

## Pytanie kontrolne

Fragment modyfikuje dwie zmienne lokalne, które są używane po nim. Dlaczego nie da się go wyodrębnić jedną metodą zwracającą wynik i co wtedy robimy (slajd „Przepływ danych”, punkt 7.2)?

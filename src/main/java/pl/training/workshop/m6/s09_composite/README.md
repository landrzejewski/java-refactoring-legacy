# m6/s09 – Eksport zamówień do XML: drzewo ukryte w napisach zastąpione Kompozytem

**Slajdy:** 6.9 (Drzewo ukryte w napisach · Wzorzec Kompozyt · Zastąpienie ukrytego drzewa Kompozytem · Kompozyt przezroczysty i bezpieczny) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Replace Implicit Tree with Composite (Kerievsky), wzorzec Kompozyt (GoF)
**Kod:** `start/OrdersXmlReport.java` · kontrakt (nie zmieniaj): `OrdersReport`, `Order`, `Line`, konstruktor `OrdersXmlReport()`
**Test:** `scripts/warsztat.sh test m6/s09` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Ukryte drzewo (implicit tree) to hierarchia zapisana w reprezentacji, która jej nie wyraża, np. w napisie. Kod budujący taki napis sam pilnuje zamykania znaczników, kolejności i znaków specjalnych. Błąd wychodzi dopiero u odbiorcy dokumentu, a każda operacja na strukturze (np. liczenie pozycji) wymaga ponownej analizy napisu.

Kompozyt (Composite) pozwala traktować pojedyncze węzły i ich grupy tak samo. Role:

- **Komponent** (`Node`) – wspólny interfejs węzłów;
- **Liść** (`EmptyElement`) – węzeł bez dzieci, tu `<line sku='..' qty='..'/>`;
- **Kompozyt** (`Element`) – przechowuje dzieci i realizuje operację, wywołując ją na każdym z nich.

Klient woła operację na korzeniu i nie wie, jak głębokie jest drzewo.

Slajd „Kompozyt przezroczysty i bezpieczny” opisuje wybór miejsca dla `add`/`remove`: w interfejsie komponentu (przezroczysty – `add` na liściu kompiluje się i pada w czasie działania) albo tylko w kompozycie (bezpieczny – klient musi wiedzieć, że ma kompozyt). Tu drzewo powstaje w jednym miejscu i się nie zmienia, więc węzły są **niezmienne**: dzieci dostają w konstruktorze i nie mają `add`. Dzięki temu drzewo buduje się od liści do korzenia i nie da się zrobić cyklu.

## Sytuacja

`OrdersXmlReport` buduje eksport dla magazynu dokładnie jak na slajdzie:

```java
String xml = "<orders>";
for (Order order : orders) {
    xml += "<order id='" + order.id() + "'>";
    for (Line line : order.lines()) {
        xml += "<line sku='" + line.sku() + "' qty='" + line.quantity() + "'/>";
    }
    xml += "</order>";
}
xml += "</orders>";
```

Magazyn prosi o licznik pozycji w nagłówku, a dział prawny o poprawne XML dla SKU ze znakiem `&`. Dziś obie zmiany oznaczają grzebanie w sklejaniu napisów: licznik wymaga ponownego przejścia po danych albo analizy napisu, a escapowanie trzeba by dopisać w każdym miejscu, które skleja wartość.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s09 0 1` (0 = start).

0. **Najpierw testy charakteryzujące.** `OrdersReportContractTest` zapisuje wynik start znak w znak: brak zamówień, zamówienie bez pozycji, zagnieżdżenie, golden master `m6-s09-orders.txt` oraz znaki specjalne i `null`. Rodzaje węzłów to: element z dziećmi (`orders`, `order`) i element pusty z atrybutami (`line`).
1. **Liść dla `<line/>` (`step1`).** Powstają `Node` (na razie `String toXml()`), `Attribute` i `EmptyElement`. Pętla po pozycjach dokleja `line(line).toXml()`.
   **Dlaczego:** najprostszy węzeł i jeden fragment kodu. Golden master od razu mówi, czy liść zapisuje się tak samo jak stary fragment.
2. **Kompozyt dla `<order>` (`step2`).** `Element(name, attributes, children)` zapisuje znacznik otwierający, dzieci i znacznik zamykający. Ręczne `"</order>"` znika.
   **Dlaczego:** domykanie znaczników przechodzi do jednej klasy. Korzeń jest jeszcze napisem, więc ryzyko ogranicza się do jednego poziomu.
3. **Kompozyt dla `<orders>` (`step3`).** Raport buduje drzewo `Element("orders", ..., zamówienia)` i oddaje `toXml()` korzenia.
   **Dlaczego:** cały dokument jest teraz drzewem, a raport tylko je składa.
4. **Operacje na drzewie, napis na końcu (`step4`).** `Node` dostaje `write(StringBuilder)` zamiast `toXml()` – wszystkie węzły piszą do jednego bufora. Dochodzi operacja `count(name)` i metoda `lineCount(orders)` liczona na drzewie. `Node` jest `sealed`.
   **Dlaczego:** krok 4 mechaniki ze slajdu: napis powstaje dopiero na końcu, a nowe operacje na strukturze nie wymagają analizy tekstu.

## Na co uważać

- **Kompozyt może naprawić błąd starego kodu – i tym samym zmienić wynik.** Start nie zamienia `&`, `<` ani `'` na encje, więc SKU `A&B` daje niepoprawny XML. Kusi, żeby dodać escapowanie w `Attribute` „przy okazji”. Wtedy pada `ampersandIsWrittenRaw` i golden master. Escapowanie to osobna, świadoma zmiana zachowania: osobny commit, nowy test (`&` → `&amp;`), ponowne zatwierdzenie golden mastera i uzgodnienie z odbiorcą pliku. To już nie refaktoryzacja.
- **Element bez dzieci to `<order id='ZAM-2'></order>`, a nie `<order id='ZAM-2'/>`.** Ogólny kompozyt XML często zapisuje skrót. Łapią to `noOrdersGiveOpenAndCloseTag` i `orderWithoutLinesKeepsClosingTag`.
- **Wartości nieznane.** Stary kod skleja `null` jako tekst `"null"`. `Objects.requireNonNull` w atrybucie zmieniłby zachowanie – łapie to `nullSkuIsWrittenAsNullText`.
- **Rzutowanie na kompozyt przywraca problem.** Kod klienta, który robi `if (node instanceof Element e) e.children()...`, znów rozróżnia rodzaje węzłów. Nową operację dodaje się do `Node`, jak `count`.
- **Cykle.** Przy węzłach zmiennych z `add` węzeł dodany jako własny potomek daje nieskończoną rekurencję w `write`. Niezmienne węzły budowane od liści wykluczają ten przypadek.
- **Konwerter starej postaci.** Gdyby XML przychodził z zewnątrz i musiał żyć obok drzewa, konwerter na Kompozyt powinien zgłaszać błąd dla danych, których nie umie wiernie odwzorować, a nie po cichu je pomijać (ćwiczenie ex09).

## Testy

- `OrdersReportContractTest` (abstrakcyjny): struktura dokumentu (pusty, bez pozycji, zagnieżdżenie, golden master `src/test/resources/approved/m6-s09-orders.txt`) oraz osobliwości starego kodu (surowe `&` i `'`, `null` jako tekst, `NullPointerException` dla listy `null`).
- `TreeOperations` (`lineCount`) działa tylko w `step4`: hook `lineCount(...)` zwraca w pozostałych wariantach `null`, a testy są wtedy pomijane (`assumeTrue`), a nie czerwone.
- `StartTest` … `Step4Test` podają tylko konstruktor wariantu (`Step4Test` także hook `lineCount`).

## Efekt

Szczegóły zapisu są w dwóch klasach węzłów. Escapowanie, gdy właściciel formatu się zgodzi, to zmiana w jednej metodzie `Attribute.write`. Licznik pozycji i każda inna operacja na strukturze to nowa metoda `Node` wywołana na korzeniu.

## Pytanie kontrolne

Dlaczego dodanie escapowania do `Attribute` w kroku 4 nie jest już refaktoryzacją, choć poprawia oczywisty błąd? Co trzeba zrobić, zanim taka zmiana trafi do kodu?

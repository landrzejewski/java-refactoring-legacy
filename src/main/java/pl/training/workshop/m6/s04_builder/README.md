# m6/s04 – Manifest kuriera budowany ręcznie: hermetyzacja Kompozytu Budowniczym

**Slajdy:** 6.4 (Ręczna budowa struktury złożonej · Wzorzec Budowniczy · Hermetyzacja Kompozytu Budowniczym · Moment sprawdzania danych i koszty Budowniczego) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Encapsulate Composite with Builder (Kerievsky)
**Kod:** `start/CourierManifestExporter.java`, `start/TagNode.java` · kontrakt (nie zmieniaj): `ManifestExport`, `Manifest`, `Parcel`, `Shipper`, konstruktor `CourierManifestExporter()`
**Test:** `scripts/warsztat.sh test m6/s04` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Gdy klient składa strukturę złożoną (drzewo XML z zamówieniem i pozycjami) bezpośrednio z konstruktorów i wywołań `add`, musi znać klasy węzłów, kolejność łączenia i reguły poprawności. Kod nie oddaje kształtu drzewa: wszystkie instrukcje są na jednym poziomie wcięcia. **Pominięcie jednego `add` daje poprawny kod, który po cichu tworzy niekompletne drzewo.**

Budowniczy (Builder) oddziela proces budowy od reprezentacji. Gamma i współautorzy opisują cztery role:

- **Budowniczy** deklaruje operacje tworzenia części;
- **Budowniczy konkretny** (Concrete Builder) je implementuje i przechowuje budowany produkt;
- **Kierujący** (Director) woła operacje w odpowiedniej kolejności;
- **Produkt** (Product) to wynik pobierany na końcu.

Dzisiejsze odmiany są prostsze. Bloch: budowniczy dla klasy z wieloma opcjonalnymi parametrami (ćwiczenie m6/ex04). Kerievsky: budowniczy ukrywający budowę Kompozytu (ta scena). Mechanizm jest wspólny: budowniczy przechowuje stan częściowo zbudowanego obiektu i pilnuje reguł, a klient opisuje tylko, z czego składa się wynik.

`TagBuilder` pamięta bieżący węzeł:

- `addChild` dodaje węzeł podrzędny;
- `addSibling` dodaje węzeł na tym samym poziomie;
- `addToParent` dodaje węzeł pod najbliższym przodkiem o podanej nazwie.

Nowy węzeł staje się bieżący, więc `addAttribute` dotyczy ostatnio dodanego.

Koszty i decyzje (slajd „Moment sprawdzania danych…”):

- sprawdzanie w każdym kroku zgłasza błąd tam, gdzie klient go popełnił, a sprawdzanie w `build()` widzi całość. Ten wybór jest częścią kontraktu, a nowa reguła zmienia zachowanie dla błędnych danych;
- budowniczy jest jednorazowy i nie współdzieli kolekcji z produktem;
- dla kilku wymaganych pól konstruktor albo rekord jest lepszy, bo kompilator sprawdza kompletność.

## Sytuacja

`CourierManifestExporter` buduje trzy dokumenty: manifest nadania, manifest zwrotów i etykietę paczki. Ciąg `new TagNode` / `addAttribute` / `add` powtarza się trzy razy:

```java
TagNode root = new TagNode("manifest");
root.addAttribute("id", manifest.id());
root.addAttribute("type", "return");
TagNode shipper = new TagNode("shipper");
shipper.addAttribute("name", manifest.shipper().name());
shipper.addAttribute("taxId", manifest.shipper().taxId());
TagNode parcels = new TagNode("parcels");
root.add(parcels);
```

Widzisz błąd? Węzeł `shipper` w manifeście zwrotów powstaje, ale nikt go nie dodaje do drzewa. Kurier od lat dostaje manifest zwrotów bez nadawcy. Kurier chce teraz nowego dokumentu: protokołu odbioru z podsumowaniem wag. To czwarta kopia tego samego ciągu.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s04 0 1`.

0. **Najpierw dokładny XML.** `ManifestExportContractTest` porównuje znak w znak manifest z 0, 1 i 3 paczkami, kolejność atrybutów, zamianę `&` na `&amp;`, manifest zwrotów (bez nadawcy) i etykietę.
1. **Budowniczy z korzeniem (`step1`).** `TagBuilder(rootName)` i `toXml()`. Eksporter jeszcze go nie używa. `Step1Test` porównuje wynik z ręcznie utworzonym `TagNode`.
   **Dlaczego:** najmniejszy element wzorca. Budowniczy powstaje obok starego kodu, który dalej działa.
2. **`addChild` i `addAttribute` (`step2`).** Budowniczy pamięta ścieżkę od korzenia do bieżącego węzła. `Step2Test` porównuje drzewo z budowniczego z drzewem budowanym ręcznie.
   **Dlaczego:** slajd 6.4, mechanika, punkt 2: każdą operację sprawdza test porównujący wynik ze starym sposobem budowy.
3. **`addSibling`, `addToParent` i przełączenie eksportera (`step3`).** Trzy metody eksportera opisują teraz drzewo wcięciami. W pętli po paczkach `addToParent("parcels", "parcel")` dodaje kolejne paczki pod `parcels`. Węzeł obok korzenia to błąd zgłaszany od razu (sprawdzanie w kroku).
   **Dlaczego:** klient nie tworzy węzłów i nie łączy ich sam. Kształt dokumentu widać w kodzie, więc brak nadawcy w manifeście zwrotów rzuca się w oczy.
4. **Ukrycie węzłów i jednorazowy budowniczy (`step4`).** `TagNode` i jego konstruktor są widoczne tylko w pakiecie. Po `toXml()` budowniczy odrzuca kolejne operacje.
   **Dlaczego:** nikt spoza pakietu nie złoży już drzewa ręcznie (slajd 6.4, mechanika, punkt 4). Budowniczy nie zmieni po cichu drzewa, z którego powstał już wynik.

## Na co uważać

- **Zapomniane `add` utrwalone testem.** Manifest zwrotów nie ma nadawcy. Przepisując metodę na budowniczego „tak jak manifest nadania”, łatwo go dodać. To jednak zmiana zachowania: kurier może odrzucić inny format. Wykrywa ją `returnManifestHasNoShipper`. Poprawka to osobna decyzja (z kurierem), osobny test i osobny commit.
- **Kolejność atrybutów.** Budowniczy, który zbiera atrybuty w `HashMap`, zmienia kolejność `tracking`, `weight`, `cod`. XML jest formalnie równoważny, ale porównania tekstowe u kuriera już nie. Łapie to `parcelAttributesKeepOrder` (próba: `HashMap` w `step3/TagNode` łamie wszystkie testy dokładnego XML).
- **Zamiana znaków specjalnych.** Budowniczy, który skleja napisy zamiast tworzyć `TagNode`, gubi `&amp;`. Łapie to `shipperNameIsEscaped`.
- **Moment sprawdzania danych.** `addSibling` na korzeniu zgłasza błąd od razu. Nowa reguła, np. „manifest musi mieć co najmniej jedną paczkę”, zmieniłaby zachowanie dla pustego manifestu, który dziś jest poprawny (`withoutParcels`).
- **Jednorazowość.** Po `toXml()` dalsze `addChild` zgłasza błąd (`Step4Test.builderIsSingleUse`). Produktem jest tu niezmienny `String`, ale budowniczy zwracający drzewo węzłów nie mógłby go współdzielić z kolejnymi wywołaniami.

## Testy

- `ManifestExportContractTest` (abstrakcyjny) ma dwie grupy `@Nested`: manifest nadania oraz manifest zwrotów z etykietą. Dokładny XML dla każdego wariantu.
- Testy samego budowniczego są tylko w podklasach kroków, które daną operację wprowadzają:
  - `Step1Test`: korzeń;
  - `Step2Test`: `addChild` i `addAttribute` w porównaniu z ręczną budową;
  - `Step3Test`: `addSibling` i `addToParent` w porównaniu z ręczną budową oraz błąd zgłaszany od razu;
  - `Step4Test`: jednorazowość i brak publicznego konstruktora `TagNode`.

## Efekt

Protokół odbioru to kilka linii z wcięciami odpowiadającymi poziomom dokumentu. Klient nie zna klasy węzła i nie może zapomnieć `add`, bo dodanie węzła i podłączenie go do drzewa to jedna operacja.

## Pytanie kontrolne

Budowniczy może sprawdzać dane w każdym kroku albo dopiero na końcu. Który wybór pozwala sprawdzić regułę „numery paczek w manifeście są unikalne” i dlaczego dodanie takiej reguły nie jest już refaktoryzacją?

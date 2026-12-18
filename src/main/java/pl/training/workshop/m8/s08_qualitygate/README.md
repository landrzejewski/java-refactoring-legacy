# Moduł 8, scena s08. Minimalna bramka jakości jako kod

**Technika:** wykonywalne kryteria jakości (skan źródeł, ostrzeżenia kompilatora, przybliżenie pokrycia, uruchomienie testów) · **Slajd:** 8.5
**Kod:** `start/QualityGate.java` · **Test:** `scripts/warsztat.sh test m8/s08` (albo ⌃R w IntelliJ na `S08SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/08-strategie-i-dobre-praktyki.md`, sekcja „Scena s08”

## Teoria

W wielu zespołach kryteria jakości to lista kontrolna w wiki: testy przechodzą, kompilator nie zgłasza ostrzeżeń, w domenie nie ma `System.out` ani `TODO`, kluczowe klasy mają testy. Lista, której nic nie sprawdza, nie chroni przed niczym, a daje fałszywe poczucie bezpieczeństwa. Każde kryterium, które da się sprawdzić automatycznie, powinno stać się wykonywalnym sprawdzeniem uruchamianym przy każdej zmianie.

Każde narzędzie dowodzi czegoś innego: skan tekstu znajduje zakazane wzorce, kompilator surowe typy i przestarzałe API, testy rozbieżności w sprawdzanych przypadkach. Pewność daje połączenie kilku niezależnych sygnałów. Dobra bramka zwraca listę naruszeń z miejscem i opisem, a nie samo "nie przeszło", działa szybko i zawsze daje ten sam wynik. Bramka, która daje fałszywe alarmy albo nie ma właściciela, zostanie wyłączona.

W dużym starym systemie pierwsze uruchomienie bramki zgłasza setki naruszeń. Wtedy dochodzi stan bazowy i zapadka (slajd 8.5 „Bramki jakości w starym kodzie: stan bazowy i zapadka”): bramka blokuje tylko naruszenia spoza zapisanej listy, a lista może się tylko skracać. Ta scena buduje same sprawdzenia, bez stanu bazowego.

## Sytuacja

`start.QualityGate` ma listę kontrolną w Javadocu i metodę `evaluate`, która zawsze zwraca pustą listę:

```java
public List<String> evaluate(GateInput input) {
    return List.of();
}
```

Bramka działa na `GateInput`: katalog źródeł domeny, plik testu, kluczowa klasa i klasa testowa. Próbka `sample/dirty` ma `TODO`, `System.out.println`, surowy typ `List` i dwie publiczne metody bez testu, a mimo to przechodzi. Próbka `sample/clean` jest czysta, a w testach leży jeszcze fikstura `sample/broken` z nieprzechodzącym testem.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m8/s08 0 1` (0 = start).

1. **Skan źródeł (`step1`).** Metoda `scanSources` czyta każdy plik `.java` w katalogu domeny i zamienia linię z `TODO`/`FIXME` albo `System.out`/`System.err` na wynik z nazwą pliku i numerem linii.
   **Dlaczego:** to najtańsze sprawdzenie: szybkie, deterministyczne, z miejscem. Dla próbki brudnej daje `TODO PriceTable.java:14` i `System.out PriceTable.java:23`.
2. **Ostrzeżenia kompilatora (`step2`).** Metoda `compileSources` kompiluje źródła domeny przez `javax.tools` z `-Xlint:all` do katalogu tymczasowego i każdą diagnostykę inną niż NOTE zamienia na wynik z plikiem, linią i kodem ostrzeżenia.
   **Dlaczego:** kompilator wykrywa konstrukcje poprawne składniowo, ale podatne na błędy. Dochodzą dwa wyniki `compiler.warn.raw.class.use` dla linii 11, w tym samym formacie co skan.
3. **Przybliżenie pokrycia (`step3`).** Metoda `checkCoverage` znajduje wyrażeniem regularnym publiczne metody kluczowej klasy i sprawdza, czy źródło testu zawiera wywołanie `.nazwa(`.
   **Dlaczego:** łapie metodę, której żaden test nawet nie woła (`vipSurcharge`, `lookupCount`). To nie jest pomiar pokrycia i nie zastępuje JaCoCo (`mvn verify`).
4. **Testy zielone (`step4`).** Metoda `runTests` ładuje klasę testową przez refleksję, uruchamia metody z adnotacją o nazwie `Test` i porażkę zamienia na wynik z nazwą testu.
   **Dlaczego:** lista kontrolna jest w całości wykonywalna. Fikstura `sample/broken` (celowo nie JUnit, żeby nie psuć buildu) daje `test PriceTableTest.vipSurchargeStartsAtRowNine nie przechodzi: AssertionError`.

## Na co uważać

- Bramka, która nic nie sprawdza, a daje zielony znaczek, jest gorsza niż jej brak.
- Przybliżenie pokrycia potraktowane jak pomiar: "test woła metodę" nie znaczy "metoda jest przetestowana".
- Skan tekstu nie zna składni: `TODO` w komentarzu i w napisie liczy się tak samo. Dlatego Javadoc próbek celowo unika tego słowa.
- Ta bramka zatrzymuje każde naruszenie. W prawdziwym starym systemie potrzebny jest stan bazowy i zapadka, inaczej zespół wyłączy bramkę po pierwszym dniu.
- Próbki `sample/*` to dane testowe: testy sprawdzają w nich numery linii, więc ich nie edytuj.

## Testy

- `S08EquivalenceTest` - czysta próbka przechodzi każdą wersję bramki z pustą listą wyników (brak fałszywych alarmów).
- `S08SolutionTest` - start przepuszcza próbkę brudną, każdy kolejny krok dokłada swoje wyniki w ustalonej kolejności, krok 4 zatrzymuje nieprzechodzący test z `sample/broken` i przepuszcza `sample/clean`, a wcześniejsze wersje bramki tego testu nie widzą. Test `startPassesEverythingBecauseItChecksNothing` dokumentuje stan startowy.

## Efekt

Lista kontrolna stała się kodem: cztery niezależne sprawdzenia, każde z miejscem problemu, ten sam wynik u każdego i zero wyników dla czystego kodu. Kolejny naturalny krok w starym systemie to stan bazowy i zapadka.

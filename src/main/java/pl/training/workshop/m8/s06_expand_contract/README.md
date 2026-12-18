# m8/s06 – Imię i nazwisko w osobnych kolumnach bez przerwy w działaniu: rozszerz i zwęź, flagi i wdrożenie etapowe

**Slajdy:** 8.6 (Ocena ryzyka zmiany · Flagi funkcji · Polityka wdrożenia etapowego · Stabilny przydział do ścieżki · Kryteria przejścia między etapami · Zgodność danych podczas wdrożenia · Zmiana danych: rozszerz i zwęź · Warunki poprawności migracji rozszerz i zwęź)
**Technika:** rozszerz i zwęź / Expand and Contract, Parallel Change (D. Sato), flagi funkcji (P. Hodgson), polityka wdrożenia etapowego z wyłącznikiem awaryjnym
**Kod:** `start/CustomerStore.java`, `start/CustomerDirectory.java` · kontrakt (nie zmieniaj): `Customers`, `CustomerTable`, `FeatureFlags`, `RolloutPolicy`, `Backfill`, `CustomerModule.create(CustomerTable, FeatureFlags)`, od step3 `new NameBackfill(CustomerTable)`
**Test:** `scripts/warsztat.sh test m8/s06` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Ryzyko zmiany zależy od prawdopodobieństwa błędu i od jego skutków. Skutki zależą od trzech rzeczy: zasięgu, czasu wykrycia i czasu wycofania. **Flaga cofa ścieżkę kodu, ale nie cofa danych.**

Cztery rodzaje flag (Hodgson): wydania, eksperymentu, operacyjne (wyłącznik awaryjny) i uprawnień. **Stała w kodzie to nie flaga**, bo jej zmiana wymaga wdrożenia. Flaga wydania dostaje właściciela i datę usunięcia już przy powstaniu, inaczej rośnie dług flag.

Polityka wdrożenia `RolloutPolicy(feature, percent, allowList, killSwitch)`. Rekord ze slajdu nie ma pola `feature`. Tu dochodzi ono jako sól koszyka, zgodnie ze slajdem „Stabilny przydział do ścieżki”:

- **wyłącznik ma pierwszeństwo** przed wszystkim;
- koszyk 0–99 jest stały (CRC32), więc podniesienie z 10% do 25% zachowuje koszyki 0–9;
- nazwa funkcji solona do identyfikatora sprawia, że każdą funkcję jako pierwsi dostają inni użytkownicy.

Progi przejścia między etapami ustala się przed wdrożeniem. Mała próba niczego nie dowodzi: do wykazania częstości błędu < 1/1000 z 95-procentową pewnością potrzeba około 3000 poprawnych transakcji.

Przy wdrożeniu stopniowym stara i nowa wersja pracują na tych samych danych. Każda zmiana schematu musi być zgodna z wersją poprzednią i następną, a zmiany schematu i kodu idą w osobnych wdrożeniach. Rozszerz i zwęź przebiega w sześciu krokach:

1. schemat;
2. zapis podwójny;
3. uzupełnienie starych wierszy;
4. przełączenie odczytu;
5. koniec zapisu do starej kolumny (od tego momentu powrót do wersji sprzed migracji wymaga odtworzenia `name` z nowych kolumn);
6. usunięcie kolumny.

Warunki poprawności:

- zapis podwójny jest **atomowy**;
- uzupełnianie rusza dopiero, gdy **wszystkie** instancje zapisują podwójnie, i jest **idempotentne**;
- postęp mierzy się liczbą pozostałych wierszy, a odczyt przełącza się przy **zerze**;
- JSON ma numer wersji formatu;
- okno obserwacji przed krokiem 5 ustala się z góry.

## Sytuacja

```java
void register(String id, String firstName, String lastName) {
    table.insert(id, Map.of("name", firstName + " " + lastName));
}
String firstName(String id) {
    return fullName(id).split(" ")[0];      // „Anna Maria Nowak” -> „Anna”
}
...
static final boolean FRIENDLY_GREETING = false;   // „flaga”
```

Imię i nazwisko leżą w jednej kolumnie `name`. Powitanie po imieniu zgaduje imię z pierwszego słowa, więc dla imion dwuczłonowych jest błędne. Do tego włącza je stała, czyli tylko nowym wdrożeniem i dla wszystkich naraz.

Sklep działa na kilku serwerach i wdraża się serwer po serwerze, więc przez pewien czas stara wersja zapisuje i czyta samo `name`. Jednorazowa migracja „zamień kolumnę” zepsułaby starą wersję i wycofanie.

## Kroki

0. **Przeczytaj `ExpandContractContractTest` (tabela w Javadoc) i `RolloutPolicyTest`.** „Stara wersja” w testach to `oldVersionReads` i `oldVersionWrites`, które działają tylko na `name`.
1. **Rozszerzenie i polityka zamiast stałej (`step1`).** `CustomerSchema.expand` dodaje `first_name` i `last_name` z dopuszczalnym NULL. Ponowne wywołanie niczego nie zmienia. Powitanie po imieniu zależy od `flags.policy("friendly-greeting")`.
   **Dlaczego:** krok 1 slajdu zmienia tylko schemat, a stara wersja dalej działa. W scenie migrację schematu woła `CustomerModule.create`, a flaga zmienia się w tym samym kroku. W prawdziwym systemie migracja schematu i zmiana kodu to osobne wdrożenia (slajd „Zgodność danych podczas wdrożenia”). Flaga z polityką da się włączyć dla listy osób, podnieść procentowo i wyłączyć awaryjnie bez wdrożenia.
2. **Zapis podwójny (`step2`).** `register` i `rename` zapisują `name`, `first_name` i `last_name` w jednym `insert` albo `update`. Odczyt nadal idzie z `name`.
   **Dlaczego:** od teraz nowe i zmieniane wiersze mają oba formaty. Jedno polecenie zapisu wyklucza stan, w którym formaty się różnią.
3. **Uzupełnianie (`step3`).** `NameBackfill.runBatch(n)` przetwarza wiersze, w których nowe kolumny są puste **albo niezgodne z `name`**. Imię to wszystko przed ostatnią spacją. `remaining()` mierzy postęp.
   **Dlaczego:** uzupełnianie bywa przerywane i wznawiane, więc musi być idempotentne. Rusza dopiero, gdy wszystkie instancje zapisują podwójnie. Inaczej zapis starej instancji zostawia nieaktualne nowe kolumny, a test `staleWriteFromOldInstanceDetected` pokazuje, że `remaining()` to wykrywa.
4. **Przełączenie odczytu (`step4`).** `CustomerStore` czyta z nowych kolumn, gdy włączona jest polityka `read-split-name`, a włącza się ją przy `remaining() == 0`. Zapis podwójny zostaje.
   **Dlaczego:** do kroku 4 włącznie wycofanie jest możliwe, bo stara wersja znajduje w `name` aktualne dane. Kroki 5 i 6 (koniec zapisu do `name`, usunięcie kolumny) to osobne, późniejsze wdrożenia, po okresie obserwacji ustalonym z góry (np. zamknięcie miesiąca). W tej scenie ich nie robimy.

## Na co uważać

- **Zapis podwójny w dwóch poleceniach** (`update(name)`, potem `update(first/last)`). Przerwa między nimi zostawia formaty niezgodne. Łapie to `oneWritePerOperation`.
- **Zwężenie za wcześnie.** Jeśli nowa wersja przestanie zapisywać `name`, stara wersja i wycofanie widzą nieaktualne dane. Łapią to `registrationVisibleToOldVersion` i `renameVisibleToOldVersion` (we wszystkich krokach).
- **Uzupełnianie, które przetwarza tylko puste kolumny.** Nie wykryje zapisu starej instancji. Łapie to `staleWriteFromOldInstanceDetected`.
- **Uzupełnianie, które za każdym razem nadpisuje wszystko.** Nie jest idempotentne co do kosztu i zapisów. Łapie to `idempotent` (drugie uruchomienie nie robi żadnego zapisu).
- **Podział „pierwsze słowo = imię”** w uzupełnianiu. „Anna Maria Nowak” dostałaby nazwisko „Maria Nowak”. Łapie to `remainingReachesZero`.
- **Odczyt przełączony przed zerem.** Nowa wersja pokazałaby `null null`. `legacyRowsReadable` przełącza odczyt dopiero po uzupełnieniu.
- **Wyłącznik sprawdzany po liście.** Osoba z listy dostałaby funkcję mimo awarii. Łapią to `killSwitchWinsOverAllowList` i `RolloutPolicyTest.killSwitchWins`.
- **Losowanie przy każdym żądaniu albo koszyk bez nazwy funkcji.** Łapią to `stableBucket`, `raisingPercentKeepsEarlierUsers` i `featureNameSaltsBucket`.

## Testy

- `ExpandContractContractTest` (abstrakcyjny) ma trzy grupy:
  - „zgodność ze starą wersją”: każdy wariant. Hook `writesNewColumns()` rozgałęzia oczekiwanie dla nowych kolumn;
  - „flaga powitania”: hook `usesRolloutPolicy()`. Start ze stałą ignoruje listę;
  - „uzupełnianie”: od `step3` (`backfill(table)`), wcześniej pomijane przez `assumeTrue`.
- `Step4Test` dodaje testy przełącznika odczytu.
- `RolloutPolicyTest` sprawdza właściwości polityki ze slajdu.

## Efekt

Nowa wersja czyta dokładne imię i nazwisko i może je włączać etapami, użytkownik po użytkowniku. Wyłącznik awaryjny działa natychmiast. Do końca kroku 4 każde wdrożenie da się cofnąć bez utraty danych.

## Pytanie kontrolne

Dlaczego flaga funkcji nie wystarcza do bezpiecznego wycofania zmiany formatu danych, i od którego kroku rozszerz/zwęź powrót do wersji sprzed migracji przestaje być możliwy?

# m4/s04 – Program lojalnościowy `LoySrv`: zmiana nazw od lokalnych do publicznych i zewnętrznych

**Slajdy:** 4.4 (Nazwy jako opis roli i zamiaru · Zmiana nazwy · Nazwy widoczne poza kodem źródłowym) oraz 4 („Refaktoryzacje automatyczne i ich granice”)
**Technika:** zmiana nazwy / Rename Variable, Rename Field, Change Function Declaration w wariancie migracyjnym (Fowler, wyd. 2); jedno pojęcie – jedna nazwa (R. C. Martin, „Czysty kod”, rozdz. 2)
**Kod:** `start/LoySrv.java`, `start/LoyaltyAccount.java`, `start/StdPtsRule.java`, `start/CheckoutModule.java` · kontrakt (nie zmieniaj): `LoyaltyApi`, `Checkout`, `Order`, `JsonExport`, `JsonName`, konstruktory `LoySrv(Properties)` i `CheckoutModule(LoySrv)`, plik `src/test/resources/m4/s04_loyalty.properties`
**Test:** `scripts/warsztat.sh test m4/s04` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Nazwa to najczęściej czytana dokumentacja. Dobra nazwa mówi, jaką **rolę** element pełni w tym miejscu (`overdueInvoices`, nie `list`; `discountRate`, nie `d`), a nie jaki ma typ ani jak działa. Pojęcia biznesowe noszą nazwy z dziedziny i **jedno pojęcie ma jedną nazwę**. Gdy to samo pojęcie nazywa się raz `client`, raz `customer`, a raz `buyer`, czytelnik nie wie, czy chodzi o jedną rzecz, czy o trzy. Długość nazwy rośnie z zasięgiem: `i` w trzyliniowej pętli jest w porządku, a pole i metoda publiczna muszą być zrozumiałe bez kontekstu.

Zmiana nazwy w IDE (⇧F6) działa na **symbolach**: zmienia deklarację i wszystkie odwołania, a pomija teksty, które tylko wyglądają tak samo. „Znajdź i zamień” tego nie odróżnia. Koszt zależy od zasięgu. Nazwy lokalne i prywatne zmienia się bez ryzyka dla innych klas. Element publiczny używany przez inne zespoły wymaga okresu przejściowego:

1. nowa metoda przejmuje treść starej;
2. stara deleguje do nowej i dostaje `@Deprecated`;
3. klienci przechodzą na nową nazwę pojedynczo;
4. stara znika, gdy nie ma wywołań.

Kolejność w kodzie legacy: **lokalne → prywatne → publiczne**.

IDE nie widzi nazw używanych przez refleksję (`Class.forName`), konfigurację, JPA, serializację JSON i zapytania w monitoringu. Nazwę zewnętrzną odłącza się od nazwy w kodzie adnotacją (`@JsonProperty`, `@Column(name = ...)`). Bez tego stara nazwa musi zostać, dopóki nie zmienią się wszyscy użytkownicy zewnętrzni.

## Sytuacja

```java
public class LoySrv implements LoyaltyApi {
    private final Map<String, LoyaltyAccount> buyers = new HashMap<>();
    public int calc(Order o) {
        double d = o.total().doubleValue() / 10;
        int x = (int) d * rule.multiplier(o);
        return x;
    }
    public int balance(String cust) { ... }
    private void proc(LoyaltyAccount client, int n) { client.points += n; }
```

`calc` woła moduł zamówień i inne zespoły (w scenie rolę zewnętrznych klientów grają testy). `LoyaltyAccount.cstNm` trafia do CRM jako klucz JSON `cst_nm` przez refleksyjny `JsonExport`. Regułę punktów wskazuje plik konfiguracji tekstem `loyalty.points-rule=StdPtsRule`. Nowa osoba w zespole nie wie, czy `buyer`, `client` i `cust` to ten sam klient. Nie wie też, co liczy `proc`.

## Kroki

0. **Przeczytaj `RenameContractTest`.** Trzy testy pilnują nazw spoza kodu: `calcStillWorksForExternalClients`, `exportKeepsExternalKey` i `configuredRuleClassLoads`.
1. **Nazwy lokalne (`step1`).** ⇧F6 na zmiennych i parametrach: `o` → `order`, `d` → `tensOfZloty`, `x` i `n` → `points`, `a` i `l` → `account`, `cls` → `ruleClassName`, `c` → `ruleClass`, `cfg` → `config`.
   **Dlaczego:** zasięg jednej metody, zero ryzyka dla innych klas. Każda poprawiona nazwa ułatwia czytanie reszty. Nazwy klienta zostawiamy na krok 2, bo to jedno pojęcie i dostanie jedną nazwę naraz.
2. **Jedno pojęcie klienta w kodzie prywatnym (`step2`).** `buyers` → `accountsByCustomer`, `buyerId`/`cust` → `customerId`, `client` → `account`, `nm` → `customerName`. Metody prywatne według celu: `find` → `accountOf`, `proc` → `addPoints`.
   **Dlaczego:** pole i metody prywatne widzi tylko ta klasa, więc IDE i kompilator gwarantują, że zmieniono wszystkie użycia.
3. **Publiczna metoda w okresie przejściowym (`step3`).** ⇧F6 nie wchodzi w grę, bo zmieniłby nazwę u klientów, których nie kontrolujemy. Zamiast tego:
   - dodaj `pointsFor(Order)` z treścią `calc` (⌥⌘M na treści albo kopia);
   - `calc` deleguje i dostaje `@Deprecated` z Javadoc „użyj `pointsFor`”;
   - przełącz po jednym naszych klientów: `award` i `CheckoutModule`.

   **Dlaczego:** zewnętrzni klienci dalej działają, a nasz kod używa już nowej nazwy. Usunięcie `calc` to osobny krok, gdy w logach nie będzie wywołań.
4. **Pole z nazwą zewnętrzną (`step4`).** Najpierw `@JsonName("cst_nm")` na polu `cstNm`. Testy dalej są zielone. Dopiero potem ⇧F6 `cstNm` → `customerName`.
   **Dlaczego:** adnotacja odłącza klucz JSON od nazwy w kodzie. Kolejność ma znaczenie: zmiana nazwy przed adnotacją zmienia format danych dla CRM. Klasa `StdPtsRule` **zostaje** pod starą nazwą, bo zapisuje ją tekstem konfiguracja na wszystkich środowiskach. Jej zmiana to osobna migracja konfiguracji.

## Na co uważać

- **Refleksja i format danych.** ⇧F6 na `cstNm` bez `@JsonName` zmienia klucz na `customer_name`. Łapie to `exportKeepsExternalKey` (próba w `step4`: `{"customer_name":...}`).
- **Nazwa klasy w konfiguracji.** Zmiana nazwy `StdPtsRule` → `StandardPointsRule` kompiluje się bez błędów, a program pada przy starcie: „nie można załadować reguły punktów StdPtsRule”. Łapie to 7 z 8 testów, poczynając od `configuredRuleClassLoads`. IntelliJ ma w oknie zmiany nazwy opcje „Search in comments and strings” i „Search for text occurrences”. Pomagają przy plikach w projekcie, ale nie przy konfiguracji na serwerach ani w bazie.
- **Publiczne ⇧F6.** Zmiana `calc` na `pointsFor` w IDE zmienia interfejs `LoyaltyApi` i łamie klientów spoza projektu. W scenie kontrakt i testy się nie skompilują. Test `publicRenameUsesTransitionPeriod` sprawdza (od kroku 3), że obie nazwy istnieją, a stara jest `@Deprecated`.
- **Znajdź i zamień.** Zamiana tekstu `client` na `customer` w całym pliku zmieniłaby też komentarze i napisy. Tekst „Zamówienie dla …” w `CheckoutModule` jest częścią zachowania (`checkoutConfirmsPoints`).

## Testy

`RenameContractTest` (abstrakcyjny, 8 testów) przechodzi dla `start` i każdego kroku. Wczytuje prawdziwy plik `m4/s04_loyalty.properties` i sprawdza:

- stara nazwa `calc` i reguła z konfiguracji (500 zł → podwójne punkty);
- ładowanie klasy z konfiguracji i komunikat dla nieznanej klasy;
- sumowanie punktów i potwierdzenie w `CheckoutModule`;
- dokładny JSON dla CRM;
- okres przejściowy nazwy publicznej. Hook `publicMethodMigrated()` zwraca `true` od `Step3Test`, bo `pointsFor` pojawia się dopiero w kroku 3.

## Efekt

Kod mówi językiem programu lojalnościowego: `pointsFor`, `accountOf`, `addPoints`, `customerName`. Klient ma jedną nazwę. Format danych dla CRM i konfiguracja się nie zmieniły. Usunięcie `calc` i zmiana nazwy klasy `LoySrv` (też publiczna!) czekają na swoje okresy przejściowe.

## Pytanie kontrolne

Dlaczego zmiana nazwy pola, która w IDE przeszła bez błędów kompilacji, może zepsuć integrację z innym systemem? Wymień trzy mechanizmy z tabeli „Nazwy widoczne poza kodem źródłowym”, które to powodują.

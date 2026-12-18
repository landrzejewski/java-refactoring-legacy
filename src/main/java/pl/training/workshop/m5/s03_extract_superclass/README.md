# m5/s03 – Faktura i nota korygująca: wyodrębnienie klasy bazowej `Document`

**Slajdy:** 5.3 (Wyodrębnienie klasy bazowej (Extract Superclass) · Mechanika wyodrębnienia klasy bazowej) oraz 5 („Przeciążanie metod a zmiana hierarchii”)
**Technika:** Extract Superclass (Fowler), Pull Up Field / Pull Up Method (5.1), metoda szablonowa (6.12), zastąpienie przeciążeń metodą nadpisywaną (Bloch, Item 52)
**Kod:** `start/Invoice.java`, `start/CreditNote.java`, `start/VatRegister.java` · kontrakt (nie zmieniaj): `TaxDocument`, `DocumentRow`, `VatRegisterOperations`; konstruktory `Invoice(number, issueDate, net)`, `Invoice(series, number, issueDate, net)`, `CreditNote(number, issueDate, net)`, `VatRegister()`
**Test:** `scripts/warsztat.sh test m5/s03` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Dwie klasy o podobnych polach i metodach mogą być wariantami jednego pojęcia, które nie ma jeszcze nazwy w kodzie. Wyodrębnienie klasy bazowej tworzy wspólnego przodka i przenosi do niego wspólny stan i zachowanie.

- **Nazwa bazowej to pojęcie z dziedziny.** Faktura i nota korygująca są dokumentami sprzedaży, więc `Document`. Nazwa typu `BaseService`, `AbstractCommon` czy `Helper` zdradza, że klasy łączy tylko wspólny kod. Wtedy lepsze jest wyodrębnienie klasy (4.6) i delegowanie.
- **Mechanika:** pusta klasa abstrakcyjna → dołączanie klas po jednej przez `extends` → pola w górę (zaczynając od używanych przez wspólne metody) → metody w górę, a metody o wspólnej roli i różnej treści jako abstrakcyjne → klienci na typ bazowy, **pamiętając o wyborze przeciążeń**.
- **Konstruktory nie są dziedziczone.** Każda podklasa zachowuje swoje publiczne konstruktory i woła `super(...)`. Konstruktor bazowy nie woła metod nadpisywanych.
- **Jedno miejsce na nadklasę.** Java pozwala dziedziczyć po jednej klasie. `Document` zajmuje to miejsce na stałe. Gdyby faktura musiała dziedziczyć po klasie frameworka, wspólny typ opisałby interfejs (5.5), a wspólny kod – współpracownik.

## Sytuacja

`Invoice` i `CreditNote` mają te same pola (`number`, `issueDate`, `net`) i te same metody, ale napisane każda po swojemu:

```java
// Invoice
return issueDate.getYear() == month.getYear() && issueDate.getMonth() == month.getMonth();
// CreditNote
return !issueDate.isBefore(month.atDay(1)) && !issueDate.isAfter(month.atEndOfMonth());
```

`VatRegister` ma dwa przeciążenia `add`, dwie listy i dwie pętle. Każdy nowy rodzaj dokumentu (np. nota księgowa) to kolejne przeciążenie, lista i pętla, a reguła „do którego miesiąca należy dokument” jest zapisana dwa razy.

## Kroki

0. **Przeczytaj `DocumentContractTest`.** Zwróć uwagę na trzy grupy pułapek: seria faktury zaliczkowej, granice miesiąca i znak samej korekty.
1. **Pusta klasa bazowa (`step1`).** `public abstract class Document {}`; najpierw `Invoice extends Document`, testy, potem `CreditNote extends Document`, testy.
   **Dlaczego:** dołączenie klasy do pustej bazowej niczego nie zmienia w zachowaniu, a każdy kolejny krok ma już gdzie przenosić.
2. **Pola w górę (`step2`).** `number`, `issueDate`, `net` jako `private final` w `Document`, ustawiane przez `protected Document(...)` i `super(...)`. Deklaracje w podklasach znikają **wszystkie** (pozostawiona przesłoniłaby pole bazowe, slajd 5.1). Seria faktury (`series`) zostaje w `Invoice` – nota nie ma serii.
   **Dlaczego:** metody, które pójdą w górę, muszą mieć dostęp do pól w klasie bazowej. Pola prywatne z odczytem zamiast `protected` zachowują hermetyzację.
3. **Metody w górę (`step3`).** `isIssuedIn` w jednej postaci (`YearMonth.from(issueDate).equals(month)`), `final`. `formattedNumber()` jako `final` szablon `prefix() + number` z abstrakcyjnym `prefix()`: `Invoice` zwraca `series + "/"`, `CreditNote` – `"KOR/"`. `Document implements TaxDocument`.
   **Dlaczego:** dwie kopie `isIssuedIn` robią to samo, więc zostaje jedna. `formattedNumber` różni się jednym krokiem, więc w górę idzie szkielet, a różnica zostaje w podklasach (metoda szablonowa).
4. **Klient na typ bazowy (`step4`).** `VatRegister` ma jedną `List<Document>` i jedno `add(Document)`. Znak kwoty daje nadpisane `signedNet()` (faktura `net()`, korekta `net().negate()`). Przeciążenia `add(Invoice)` i `add(CreditNote)` znikają w tym samym kroku.
   **Dlaczego:** gdy klient trzyma dokument w zmiennej typu `Document`, przeciążenie wybiera kompilator według typu zmiennej. Zachowanie zależne od rodzaju obiektu musi być metodą nadpisywaną.

## Na co uważać

- **Metoda nadpisywalna w konstruktorze bazowym.** Kusi, żeby policzyć numer raz: `this.formatted = prefix() + number` w konstruktorze `Document`. Konstruktor bazowy działa przed przypisaniem `series` w `Invoice`, więc numer to `null/2026/12/1`. Łapią to `advanceInvoiceKeepsItsSeries` i `invoiceNumberHasFvPrefix`. Pułapka wraca w scenie m5/s08.
- **Ujednolicenie, które gubi granicę.** `isAfter(atDay(1)) && isBefore(atEndOfMonth())` odrzuca pierwszy i ostatni dzień miesiąca (`firstDayBelongsToMonth`, `lastDayBelongsToMonth`), a samo `getMonth()` myli lata (`sameMonthOfOtherYearDoesNotBelong`). Porównuje się zachowanie, nie zapis.
- **Przeciążenie z typem bazowym.** Naiwny krok 4: „rozszerzam parametr `add(Invoice)` do `add(Document)`”, a `add(CreditNote)` zostaje. Klient, który trzyma notę w zmiennej `Document` (`record` po zmianie), trafia do `add(Document)` i korekta liczy się na plus. Kod kompiluje się bez ostrzeżeń. Łapie to `creditNoteAloneGivesNegativeNet` (i `monthlyNetSubtractsCreditNotes`).
- **Nazwa bazowej.** `AbstractDocumentBase` z samym kodem pomocniczym to sygnał, że potrzebny był współpracownik, nie przodek.
- **Pole o tej samej nazwie, ale innym znaczeniu** (tu `series` jest tylko w fakturze) zostaje w podklasie.

## Testy

- `DocumentContractTest` (abstrakcyjny): numery (FV, FZ, KOR), miesiąc wystawienia (pierwszy i ostatni dzień, inny rok – dla obu rodzajów dokumentów) oraz rejestr (suma z korektą, sama korekta, inne miesiące).
- Dokumenty są wołane przez typ kontraktu `TaxDocument`, a rejestr dostaje je przez `record(DocumentRow)`. W start `record` tworzy obiekty w zmiennych konkretnych typów, w kroku 4 – w zmiennej typu `Document`. Dlatego test sumy wykrywa zły wybór przeciążenia dopiero wtedy, gdy klient przejdzie na typ bazowy, czyli dokładnie tam, gdzie pojawia się ryzyko.
- `StartTest` … `Step4Test` różnią się tylko pakietem: konstruktory podklas zostają bez zmian przez całą scenę.

## Efekt

Reguły dokumentu sprzedaży są w jednym miejscu. Nowy rodzaj dokumentu (np. nota księgowa) to nowa podklasa z `prefix()` i `signedNet()`, bez zmian w rejestrze. Kompilator wymusi obie metody, bo są abstrakcyjne.

## Pytanie kontrolne

Po wyodrębnieniu klasy bazowej klient zmienił typ zmiennej z `CreditNote` na `Document`. Kod się kompiluje, stare testy przechodzą, a suma jest zła. Co wybrało inną metodę i kiedy to się stało: w czasie kompilacji czy działania?

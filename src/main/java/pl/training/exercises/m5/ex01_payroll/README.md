# Moduł 5, ćwiczenie 1. Etatowiec i kontraktor, czyli dwa razy to samo

**Techniki:** Rename, Pull Up Field, Pull Up Method, Extract Superclass · **Slajdy:** 5, 5.1, 5.3
**Kod:** `start/` (`FullTimeEmployee`, `Contractor`, `PayrollOffice`) · **Test:** `mvn test -Dtest=PayrollTest` (albo ⌃R w IntelliJ na klasie `PayrollTest`)

## Sytuacja

Dział płac obsługuje dwa rodzaje osób: etatowców (`FullTimeEmployee`) i kontraktorów (`Contractor`). Każda osoba ma identyfikator, imię i nazwisko, dział i liczbę przepracowanych godzin w miesiącu. Różni je tylko sposób liczenia wypłaty:

- etatowiec dostaje pensję miesięczną, a za każdą godzinę ponad 160 dodatek 1,5 stawki godzinowej (pensja / 160);
- kontraktor dostaje godziny razy stawkę godzinową, bez dodatków.

Obie klasy powstały osobno, kopiowaniem. Mają te same pola i te same metody, ale pod innymi nazwami i w nieco innym zapisie:

```java
// FullTimeEmployee
public String payrollLine() {
    return id + " " + name + " (" + department + "): " + pay();
}
// Contractor
public String payrollLine() {
    return String.format("%s %s (%s): %s", contractorId, fullName, department, pay());
}
```

Skutki widać w kliencie, `PayrollOffice`:

- trzyma dwie mapy (`fullTimers` i `contractors`), więc każda operacja ma dwie gałęzie `if`;
- sprawdzenie, czy identyfikator jest wolny, jest skopiowane w `hireFullTime` i `hireContractor`;
- `departmentReport` ma dwie pętle, a kolejność ustala, sortując gotowe napisy (`Collections.sort(lines)`), bo nie ma wspólnego typu, po którym dałoby się sortować osoby.

Jest też pułapka: obie klasy mają pole `rate` typu `BigDecimal`. W `FullTimeEmployee` to pensja miesięczna, a w `Contractor` stawka godzinowa. Nazwa i typ są te same, znaczenie inne.

Dział kadr zapowiada trzeci rodzaj umowy (staż). Dziś oznaczałoby to trzecią mapę, trzecią gałąź w każdej metodzie `PayrollOffice` i trzecią kopię `payrollLine`.

## Zadanie

Nazwij wspólne pojęcie i przenieś do niego wspólny stan i zachowanie. Powstaje klasa bazowa `StaffMember` z dwiema podklasami, a `PayrollOffice` pracuje na jednej kolekcji typu bazowego. Każda podklasa zachowuje tylko to, co naprawdę ją wyróżnia, czyli swoją stawkę i swoje `pay()`. Nie zmieniaj `PayrollService`: to kontrakt, z którego korzystają testy.

## Kroki

Po każdym kroku uruchom `PayrollTest`. Grupa `Start` ma być zielona.

1. **Rename (⇧F6), żeby te same rzeczy nazywały się tak samo.** W `Contractor`: `contractorId` → `id`, `fullName` → `name`, `hours` → `hoursWorked`, `getContractorId` → `getId`, `getFullName` → `getName`, `addHours` → `logHours`. W `FullTimeEmployee`: `isInDepartment` → `worksIn`. Pole `rate` przemianuj na `monthlySalary` w `FullTimeEmployee` i na `hourlyRate` w `Contractor`.
   **Dlaczego:** Pull Up przenosi jedną deklarację i usuwa pozostałe, więc najpierw muszą one wyglądać tak samo (slajd 5.1). Po zmianie nazwy `rate` widać, że te dwa pola tylko wyglądały tak samo. Pensja i stawka godzinowa to dwie różne informacje i żadna z nich nie pójdzie w górę.

2. **Ujednolić treść zdublowanych metod.** W `Contractor` zapisz `payrollLine` tak jak w `FullTimeEmployee` (konkatenacja zamiast `String.format`), `logHours` przez `hoursWorked += hours`, a `worksIn` jako `this.department.equals(department)`.
   **Dlaczego:** porównuj zachowanie, a nie tekst (slajd 5.1). `String.format("%s", kwota)` daje dla `BigDecimal` ten sam napis co konkatenacja, a odwrócone `equals` daje ten sam wynik dla dowolnej nazwy działu. Po tym kroku metody są identyczne co do znaku i nie trzeba wybierać, która wersja jest „właściwa”. Test `payslip` dla obu rodzajów pilnuje, że format się nie zmienił.

3. **Extract Superclass (⌃T → Extract Superclass) na `FullTimeEmployee`.** Nazwa: `StaffMember`. Zaznacz pola `id`, `name`, `department`, `hoursWorked` oraz metody `getId`, `logHours`, `worksIn`, `payrollLine`. Metodę `pay` zaznacz z opcją *Make abstract*. Pola `monthlySalary` nie zaznaczaj.
   **Dlaczego:** etatowiec i kontraktor to warianty jednego pojęcia, „osoby na liście płac”, które dotąd nie miało nazwy (slajd 5.3). `StaffMember` mówi, czym jest klasa. Nazwa w rodzaju `AbstractPerson` albo `BaseEmployee` mówiłaby tylko, że klasy dzielą kod. Do nowej klasy bazowej dołączasz klasy po jednej, więc najpierw tylko `FullTimeEmployee`. `payrollLine` może pójść w górę, bo woła `pay()`, a ta jest teraz abstrakcyjna w bazie.

4. **Pull Up Field / Pull Up Method dla `Contractor`.** Dopisz `extends StaffMember`, w konstruktorze wywołaj `super(id, name, department)`, a potem usuń z `Contractor` pola `id`, `name`, `department`, `hoursWorked` i metody, które ma już klasa bazowa (`getId`, `logHours`, `worksIn`, `payrollLine`). `pay()` oznacz `@Override`. Na koniec w `StaffMember` zmień pole `hoursWorked` na `private` i dodaj `protected final int hoursWorked()`. W obu podklasach `pay()` czyta godziny przez tę metodę.
   **Dlaczego:** pole zostawione w podklasie obok pola w bazie daje obiekt z dwoma niezależnymi licznikami godzin (slajd 5.1, „uwaga na”). `logHours` zwiększałby wtedy jeden licznik, a `pay()` czytałby drugi. W kroku 3 IntelliJ zrobił pole `hoursWorked` jako `protected`, bo czyta je `pay()` w podklasie. Lepiej zostawić `private` i wystawić podklasom tylko odczyt, żeby zmiana godzin szła zawsze przez `logHours` z jego walidacją.

5. **Przełącz klienta na typ bazowy.** W `PayrollOffice` zastąp dwie mapy jedną: `Map<String, StaffMember> staff = new TreeMap<>()`. Wyodrębnij (⌥⌘M) `hire(StaffMember)` ze sprawdzeniem unikalności i `find(String id)` z wyjątkiem „Nieznany pracownik”. `departmentReport` przejdzie wtedy jedną pętlą po osobach w kolejności identyfikatorów, bez `Collections.sort` na napisach.
   **Dlaczego:** to jest zysk z całej zmiany. Klient pracuje na typie bazowym (slajd 5), więc znikają gałęzie `if` po rodzaju umowy i powtórzone sprawdzenie identyfikatora. `TreeMap` sortuje po identyfikatorze, czyli po tym, po czym naprawdę chcemy sortować. Test `departmentReportListsBothKindsSortedByIdWithTotal` pilnuje kolejności, a `idMustBeUniqueAcrossBothKinds` pilnuje wspólnej unikalności.

6. **Porządki.**
   - `StaffMember` jest `abstract`, podklasy są `final`.
   - Metody wspólne w bazie (`logHours`, `worksIn`, `payrollLine`) oznacz jako `final`, a `pay()` w podklasach jako `@Override`.
   - W `FullTimeEmployee` nazwij liczby: `MONTHLY_HOURS = 160`, `OVERTIME_FACTOR = 1.5` (⌥⌘C).
   - Usuń nieużywane gettery (`getName`) (⌘⌦ Safe Delete).

   **Dlaczego:** `final` mówi, że format linii i walidacja godzin są wspólne dla wszystkich, i nie pozwala podklasie przypadkiem ich nadpisać. Zachowanie zależne od rodzaju umowy jest tylko w `pay()`, czyli w metodzie nadpisywanej z `@Override` (slajd 5, pułapki języka).

## Gotowe, gdy

- `PayrollTest` jest zielony (grupy `Start` i `Solution`).
- Pola `id`, `name`, `department` i licznik godzin są zadeklarowane raz, jako `private` w `StaffMember`.
- `monthlySalary` jest tylko w `FullTimeEmployee`, a `hourlyRate` tylko w `Contractor`.
- `payrollLine`, `logHours` i `worksIn` istnieją tylko w `StaffMember`.
- `PayrollOffice` ma jedną kolekcję osób i nie ma w nim żadnego `if` zależnego od rodzaju umowy.

## Rozwiązanie

`solution/StaffMember.java`, `solution/FullTimeEmployee.java`, `solution/Contractor.java`, `solution/PayrollOffice.java`. Zwróć uwagę, że w górę poszło tylko to, co ma to samo znaczenie dla obu klas: stawki zostały w podklasach, choć w kodzie startowym nazywały się tak samo.

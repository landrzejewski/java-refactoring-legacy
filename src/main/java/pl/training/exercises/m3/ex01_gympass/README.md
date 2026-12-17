# Moduł 3, ćwiczenie 1. Cena karnetu w dwóch wersjach

**Techniki:** DRY dotyczy wiedzy, KISS, YAGNI, Extract Method, Move, Safe Delete · **Slajdy:** 3.1
**Kod:** `start/GymDesk.java`, `start/rules/` · **Test:** `mvn test -Dtest=GymPassTest` (albo ⌃R w IntelliJ na klasie `GymPassTest`)

## Sytuacja

`GymDesk` obsługuje recepcję siłowni: `sell` sprzedaje nowy karnet, `renew` przedłuża stary. Obie metody liczą cenę karnetu według tych samych zasad: cena miesięczna zależna od rodzaju karnetu, rabat 5% od 6 miesięcy i 15% od 12 miesięcy, zniżka studencka 20%, okres od 1 do 24 miesięcy. Każda robi to jednak innym kodem:

- `sell` bierze cenę miesięczną ze `switch`, a `renew` z łańcucha `if`, w którym karnet `OPEN` jest ukryty w ostatnim `else`;
- `sell` sprawdza `months >= 12`, `renew` sprawdza `months > 11`; `sell` mnoży przez `0.85`, `renew` odejmuje `15` procent;
- zniżkę studencką `sell` liczy przez „silnik reguł”, a `renew` zwykłym `if`.

```java
// sell                                              // renew: ta sama reguła inaczej
if (months >= 12) {                                  if (months > 11) {
    price = price.multiply(new BigDecimal("0.85"));      discountPercent = new BigDecimal("15");
```

Detektor duplikatów niczego tu nie znajdzie, bo tekst jest różny. Wiedza jest jednak ta sama: gdy zarząd zmieni rabat roczny na 20%, trzeba poprawić dwa miejsca i pamiętać, że to w ogóle są dwa miejsca.

Drugi problem to pakiet `start/rules`: `RuleEngine` z rejestrem reguł, priorytetami i konfiguracją w napisie `"student-discount;priority=10;percent=20"`. Cztery typy obsługują jedną regułę: zniżkę studencką. Literówka w kodzie reguły wyjdzie dopiero po uruchomieniu jako `IllegalStateException`.

Uwaga na pułapkę: na końcu `sell` i `renew` są dwie bardzo podobne linie z opłatą `49.00`. To **nie** jest ta sama wiedza (szczegóły w kroku 6).

## Zadanie

Doprowadź kod do stanu, w którym reguła ceny karnetu ma jedno źródło, z którego korzystają sprzedaż i przedłużenie, a silnika reguł nie ma. Opłaty dodatkowe mają zostać osobne. Nie zmieniaj `PassDesk`, `PassType` ani `Quote`: to kontrakt, z którego korzystają testy.

## Kroki

Po każdym kroku uruchom `GymPassTest`. Grupa `Start` ma być zielona.

1. **Porównaj obie kopie, zanim cokolwiek połączysz.** Wypisz, co liczą `sell` i `renew`: zakres okresu, cena miesięczna, rabat za długość, zniżka studencka, zaokrąglenie na końcu. Sprawdź, że test `saleAndRenewalCostTheSame` wywołuje obie metody dla tych samych danych i oczekuje tej samej ceny.
   **Dlaczego:** DRY dotyczy wiedzy, a nie tekstu. Zanim połączysz dwie kopie, musisz wiedzieć, że liczą to samo, a nie tylko wyglądają podobnie. Test z wartościami wpisanymi ręcznie (a nie liczonymi kodem produkcyjnym) jest tu dowodem: obie ścieżki dają ten sam wynik także na granicach 5/6 i 11/12 miesięcy.

2. **Usuń silnik reguł (KISS, YAGNI).** W `sell` zamień `rules.apply(price, context)` na zwykły warunek `if (student) { price = price.subtract(price.multiply(STUDENT_DISCOUNT)); }` ze stałą `STUDENT_DISCOUNT = 0.20` (⌥⌘C). Usuń mapę `context`, pole `rules` i konstruktor, a potem cały pakiet `start/rules` (⌘⌦ Safe Delete).
   **Dlaczego:** zadaj pięć pytań YAGNI ze slajdu. Ile reguł istnieje dziś? Jedna. Co dokłada mechanizm? Cztery typy, format konfiguracji i błąd, który kompilator przepuszcza. Prostsze rozwiązanie wystarcza, a jeśli kiedyś przyjdzie dziesiąta reguła, testy pozwolą bezpiecznie dobudować mechanizm. Robisz to przed łączeniem kopii, bo łatwiej połączyć dwa proste kawałki kodu niż prosty z rozbudowanym.

3. **Extract Method (⌥⌘M) w `sell`:** zaznacz kod od sprawdzenia `months` do `setScale(...)` i wyodrębnij go jako `private static BigDecimal passPrice(PassType type, int months, boolean student)`.
   **Dlaczego:** wiedza o cenie dostaje nazwę i jedno wejście, jedno wyjście. Metoda może być statyczna, bo po kroku 2 nie korzysta już z pola `rules`.

4. **Zastąp kopię w `renew` wywołaniem `passPrice(type, months, student)`.** Usuń w `renew` cały kod od sprawdzenia `months` do `setScale(...)`.
   **Dlaczego:** to właściwe usunięcie powtórzenia: zostaje jedna wersja reguły. Zostawiasz wersję z `sell`, bo `switch` po typie wyliczeniowym bez `default` zgłosi błąd kompilacji, gdy ktoś doda nowy rodzaj karnetu. Łańcuch `if` w `renew` po cichu policzyłby nowy karnet jak `OPEN`.

5. **Przenieś regułę do właściciela.** Utwórz klasę `PassPrice` i przenieś do niej `passPrice` (F6 Move), zmieniając nazwę na `of` (⇧F6). Liczby z regułami zamień na nazwane stałe (⌥⌘C): `MIN_MONTHS`, `MAX_MONTHS`, `LONG_COMMITMENT_MONTHS`, `LONG_COMMITMENT_DISCOUNT` itd. Możesz też wyodrębnić `monthlyPrice(type)` i `commitmentDiscount(months)`.
   **Dlaczego:** slajd 3.1 mówi: zostaw jedną kopię i przenieś ją do właściciela. `GymDesk` składa wycenę z części, a o cenie wie tylko `PassPrice`. Kto zmienia cennik, otwiera jedną klasę.

6. **Opłaty zostaw osobno.** Wyodrębnij dwie metody (⌥⌘M): `joiningFee(months)` w sprzedaży i `lateRenewalFee(daysAfterExpiry)` w przedłużeniu, każdą z własnymi stałymi: `JOINING_FEE`, `JOINING_FEE_WAIVED_FROM_MONTHS` oraz `LATE_RENEWAL_FEE`, `RENEWAL_GRACE_DAYS`. Nie łącz ich w jedną metodę `fee(...)` ani w jedną stałą `FEE = 49.00`.
   **Dlaczego:** wpisowe to promocja marketingu („rok z góry bez wpisowego”), a opłata za przerwę wynika z regulaminu klubu. Dziś obie wynoszą `49.00`, ale zmienią się z różnych powodów i w różnym czasie. Wspólna metoda stworzyłaby fałszywą zależność: zmiana promocji podniosłaby opłatę regulaminową. Podobnie `12` w `JOINING_FEE_WAIVED_FROM_MONTHS` to inna decyzja niż `12` w `LONG_COMMITMENT_MONTHS`. Testy `lateRenewalFeeIsNotWaivedForYearlyPass` i `renewalOnTimeHasNoJoiningFee` zrobią się czerwone, jeśli połączysz te reguły.

## Gotowe, gdy

- `GymPassTest` jest zielony (grupy `Start` i `Solution`).
- Cena miesięczna, rabaty za długość, zniżka studencka i zakres 1-24 miesięcy są zapisane tylko w jednym miejscu.
- Pakietu `start/rules` nie ma, a w kodzie nie ma napisów konfiguracyjnych typu `"student-discount;..."`.
- Wpisowe i opłata za przerwę mają osobne nazwy, stałe i metody.

## Rozwiązanie

`solution/PassPrice.java` i `solution/GymDesk.java`. Zwróć uwagę, że `GymDesk` ma dwie stałe o wartości `49.00` i nie jest to błąd: to dwie różne decyzje biznesowe.

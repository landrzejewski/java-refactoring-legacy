---
marp: true
theme: default
paginate: true
size: 16:9
style: |
  section { font-size: 22px; padding: 40px 56px; }
  section.lead h1 { font-size: 46px; }
  section.part h1 { font-size: 40px; }
  h2 { font-size: 30px; margin-bottom: 12px; }
  pre, code { font-size: 15px; line-height: 1.35; }
  table { font-size: 18px; }
  li { margin-bottom: 4px; }
  p.ref { font-size: 15px; color: #666; margin-top: 8px; }
---

<!-- _class: lead -->
# Refaktoryzacja kodu legacy

Jak rozpoznać ryzyko, zabezpieczyć zachowanie i małymi krokami doprowadzić odziedziczony system do stanu, w którym znów da się go bezpiecznie zmieniać

---

## Jak czytać ten materiał

- Każdy slajd przedstawia jedną myśl. Tytuł mówi, **co** twierdzimy, a treść wyjaśnia, **dlaczego** tak jest i co z tego wynika. Materiał można czytać samodzielnie, bez prowadzącego.
- Numer slajdu to numer modułu i punktu programu szkolenia. Jeden punkt może zajmować kilka slajdów o tym samym numerze.
- Techniki nazywamy po polsku, a w nawiasie podajemy nazwę angielską, bo tak nazywają je narzędzia, książki i programiści.
- Przykłady pochodzą z wymyślonego, starego systemu kina **CineLegacy**. Dopisek „Warsztat: m4/s04” wskazuje scenę z pełnym kodem, testami i kolejnymi krokami w Javie, C# i TypeScripcie.
- Kod na slajdach jest w Javie. Trzy kropki oznaczają pominięty fragment.

---

## Plan

| Część | Treść |
| --- | --- |
| 1. Wprowadzenie do pracy z kodem legacy | definicja, koszty i ryzyka, dług techniczny, zapachy kodu, metryki, przyczyny, refaktoryzacja czy przepisanie |
| 2. Fundamenty refaktoryzacji | cele, bezpieczne kroki, testy, obiekty zastępcze, pokrycie, testy charakteryzujące, szwy |
| 3. Zasady dobrego projektowania | DRY, KISS, YAGNI, SOLID, spójność i sprzężenie, czysta architektura, wzorce |
| 4. Podstawowe refaktoryzacje | dziesięć technik pracy na metodach i klasach |
| 5. Refaktoryzacje hierarchii klas | siedem technik i pułapki dziedziczenia |
| 6. Refaktoryzacje do wzorców projektowych | szesnaście kierunków i mapa decyzji |
| 7. Zaawansowane refaktoryzacje | trzynaście technik do trudnego kodu |
| 8. Strategie i dobre praktyki | migracje, zespół, dokumentacja, narzędzia, ryzyko |
| 9. Od monolitu spaghetti do modułów | granice odpowiedzialności, DDD, jedna baza, mikroserwisy |
| 10. Podsumowanie | listy kontrolne, pytania z odpowiedziami |

---

<!-- _class: part -->
# Część 1. Wprowadzenie do pracy z kodem legacy

Jak rozpoznać, zmierzyć i nazwać problem, zanim zaczniemy go naprawiać

---

## 1.1. Kod legacy to kod, którego zmiana kosztuje nieproporcjonalnie dużo

Trzy spojrzenia na to samo pojęcie:

- **Historyczne:** kod odziedziczony po dawnych zespołach i decyzjach. Sam wiek nie przesądza jednak o jakości.
- **Operacyjne:** mała zmiana wymaga nieproporcjonalnie dużo pracy albo niepewności. To sedno problemu.
- **Biznesowe:** system przynosi wartość, ale koszt i ryzyko zmian ograniczają cele firmy.

Popularne zdanie „legacy to kod bez testów” (Michael Feathers) jest dobrą wskazówką, bo bez testów nie wiemy, czy zmiana czegoś nie zepsuła. Nie jest jednak pełną definicją: testy, które trwają cały dzień albo niczego nie sprawdzają, też nie chronią.

---

## 1.1. Legacy jest relacją między kodem a planowaną zmianą

- Ten sam moduł może być problemem dla jednego planu i całkiem w porządku dla innego. Stabilny kod, którego nikt nie zamierza zmieniać, nie potrzebuje inwestycji.
- Pytanie brzmi: **czy budowa systemu utrudnia zmiany, których naprawdę będziemy potrzebować?**
- Stary kod nie musi być zły, monolit nie musi być legacy, a duża liczba linii nie dowodzi złożoności.
- Kod, którego nikt nie używa i który można bezpiecznie usunąć, to kod martwy. Nie modernizujemy go, tylko usuwamy.

---

## 1.1. Cechy systemu legacy: sześć pytań diagnostycznych

| Obszar | Pytanie | Zła odpowiedź |
| --- | --- | --- |
| zachowanie | Skąd wiemy, co musi pozostać bez zmian? | „tylko Marek to wie” |
| struktura | Jak daleko rozchodzi się typowa zmiana? | poprawki w dziesięciu plikach |
| technologia | Czy system da się bezpiecznie zbudować i zaktualizować? | budowanie działa na jednym komputerze |
| dane | Jakie reguły kryją się w danych i skryptach? | procedury w bazie, których nikt nie czyta |
| operacje | Jak szybko wykryjemy problem i przywrócimy usługę? | dowiadujemy się od klientów |
| wiedza | Ile osób potrafi zmienić krytyczny fragment? | jedna |

Pojedyncza zła odpowiedź jeszcze niczego nie przesądza. Ryzyko bierze się z ich **połączenia**.

---

## 1.1. Mów językiem diagnozy, a nie oceny

„Ten kod jest zły” nie pomaga podjąć decyzji. Diagnoza składa się z czterech części: **fakt, kontekst, konsekwencja, dowód**.

> Reguła ceny biletu jest zapisana w trzech miejscach (fakt). W tym kwartale planujemy pięć zmian cennika (kontekst). Każda wymaga trzech zgodnych poprawek (konsekwencja). Dwie ostatnie zmiany skończyły się błędem (dowód).

| Pojęcie | Co znaczy | Co z tym robimy |
| --- | --- | --- |
| defekt | zachowanie niezgodne z wymaganiem | naprawiamy i dodajemy test |
| zapach kodu | sygnał możliwego problemu w projekcie | badamy kontekst |
| dług techniczny | budowa, która podnosi koszt przyszłych zmian | spłacamy, ograniczamy albo tolerujemy |
| ryzyko | niepewne zdarzenie, które może zaszkodzić | oceniamy prawdopodobieństwo i wpływ |
| ograniczenie | warunek, na który nie mamy wpływu | izolujemy, negocjujemy, migrujemy |

---

## 1.2. Najdroższa jest informacja zwrotna, a nie pisanie kodu

- Koszt zmiany to także: znalezienie właściwych miejsc, odzyskanie wiedzy, testy, uzgodnienia z innymi zespołami, wdrożenie i ewentualne wycofanie.
- Typowa sytuacja: kod powstaje w godzinę, a pewność, że niczego nie zepsuł, po pięciu dniach ręcznych testów. Problemem jest wtedy **koszt informacji zwrotnej** i to on powinien zmaleć najpierw.
- Koszt nie rozkłada się równo. Zagmatwany, ale niezmieniany parser wystarczy obserwować. Przeciętny moduł cenowy zmieniany co tydzień jest wart inwestycji.

---

## 1.2. Pięć rodzajów ryzyka w systemie legacy

| Ryzyko | Na czym polega | Przykład z CineLegacy |
| --- | --- | --- |
| funkcjonalne | zachowania znane tylko z kodu i danych | rabat grupowy działa od 11, a nie od 10 biletów |
| operacyjne | ręczne wdrożenia, brak wycofania | zmiana stałej w kodzie wymaga nowego wydania |
| bezpieczeństwa i zgodności | konkretna luka, a nie sam wiek komponentu | numer karty zapisany w rezerwacji |
| wiedzy | jedna osoba rozumie krytyczny proces | rozliczenia z dystrybutorem |
| ekonomiczne | koszt opóźnienia większy niż koszt utrzymania | nowy cennik czeka kwartał |

Ładniejsza struktura klas nie zastąpi braku kopii zapasowej, monitoringu i planu wycofania.

---

## 1.2. Zbierz dowody, zanim zaproponujesz remont

- **Historia zmian:** które pliki zmieniają się najczęściej i które zawsze razem (`git log`).
- **Czas:** ile trwała od pomysłu do produkcji jedna typowa zmiana i na co poszedł ten czas.
- **Awarie:** incydenty, regresje, wycofane wdrożenia i miejsca, w których powstały.
- **Testy:** co sprawdzają, ile trwają, jak często kłamią.
- **Plany:** jakie zmiany produktu i platformy są przed nami.

Jeśli danych brakuje, powiedz to wprost. Dokładny na pozór raport jednego narzędzia bywa gorszy niż uczciwe „nie wiemy”.

---

## 1.3. Dług techniczny: kapitał i odsetki

- **Dług techniczny** to kompromis jakościowy, który przyspiesza pracę dziś, a podnosi koszt pracy później.
- **Kapitał** to koszt usunięcia problemu razem z testami i wdrożeniem. **Odsetki** to dodatkowy koszt, który płacimy za każdym razem, gdy kolejna praca natrafia na ten problem.
- Odsetki narastają tylko tam, gdzie kod się zmienia. Dlatego dług w martwym zakątku systemu może nie kosztować nic.
- To metafora do rozmowy z biznesem, a nie model księgowy. Nie istnieje jedna wiarygodna liczba „całkowitego długu”, choć niektóre narzędzia ją pokazują.

---

## 1.3. Nie każdy problem jest długiem

| Sytuacja | Czy to dług? |
| --- | --- |
| funkcja, której jeszcze nie ma | zwykle nie, to zakres produktu |
| błędny wynik dla obecnego wymagania | nie, to defekt (bywa skutkiem długu) |
| brak testów wymusza trzy dni ręcznej regresji | tak, to powtarzalny koszt |
| dwa moduły zmieniają tę samą tabelę, więc wdrażają się razem | prawdopodobnie tak, warto zmierzyć koszt |
| starsza biblioteka, która jest wspierana i wystarcza | nie na podstawie samego wieku |
| kod niezgodny z gustem recenzenta | nie, bo nie ma konsekwencji |

Dług może być **świadomy** (wiemy, co zostawiamy i dlaczego) albo **nieświadomy** (widać go dopiero po zdobyciu wiedzy). Świadomy dług potrzebuje uzasadnienia, właściciela i daty ponownej oceny.

---

## 1.3. Identyfikacja: jeden wpis w rejestrze długu

| Pole | Przykład: TD-017 |
| --- | --- |
| co i dlaczego | trzy kopie reguły rabatu; obejście, które zostało na stałe |
| dowód i odsetki | dwie poprawki błędów po pięciu zmianach rabatów, około 3 osobodni |
| ekspozycja | nowy program lojalnościowy, pięć zmian rabatów w kwartale |
| kapitał | 4-7 osobodni razem z testami |
| decyzja | usunąć powtórzenie przed startem programu |
| właściciel i przegląd | zespół sprzedaży, koniec kwartału |

- Kandydatów szukamy w rozmowach z zespołem, incydentach, historii repozytorium i analizie statycznej. Narzędzie nie zna wartości biznesowej, a rozmowa bywa wybiórcza, więc łączymy oba źródła.
- Oszacowanie jest **przedziałem**, a nie obietnicą.

---

## 1.3. Pomiar i zarządzanie: priorytet zamiast jednej liczby

Mierzymy to, co pomaga zdecydować: o ile dłużej trwa zmiana w tym obszarze, jak często go dotykamy, ile regresji powoduje. Potem wybieramy strategię:

| Strategia | Kiedy |
| --- | --- |
| **spłacić** (usunąć problem) | częste zmiany, wysokie odsetki |
| **ograniczyć** (testy, izolacja, monitoring) | spłata jest za droga albo zbyt ryzykowna |
| **unikać** (zmieniać inną drogą) | istnieje sensowne obejście |
| **tolerować** | małe odsetki albo system do wyłączenia |
| **obserwować** (sygnał i termin oceny) | nie wiemy, czy obszar będzie się zmieniał |

Celem nie jest spłata całego długu, lecz **kontrola nad kosztem i ryzykiem zmian**.

---

## 1.4. Zapach kodu to hipoteza, a nie wyrok

- **Zapach kodu** (ang. code smell) to objaw, który *może* wskazywać problem projektowy. Długa metoda może mieszać odpowiedzialności, ale może też być prostym algorytmem, któremu podział zaszkodzi.

Dla każdego zapachu zadaj cztery pytania:

1. Jaką konkretną zmianę utrudnia i co może się przy niej zepsuć?
2. Czy historia zmian to potwierdza?
3. Czy pozostawienie kosztuje więcej niż naprawa?
4. Jaki najmniejszy krok dostarczy informacji albo zmniejszy ryzyko?

---

## 1.4. Grupy zapachów i kierunki naprawy

| Grupa | Przykłady | Dokąd zwykle prowadzi |
| --- | --- | --- |
| rozmiar | długa metoda, duża klasa, wiele parametrów, głębokie zagnieżdżenie | 4.1, 7.2, 7.5, 7.6, 7.7 |
| odpowiedzialność | wiele powodów zmiany, logika biznesowa w kontrolerze | 4.6, 7.3, 7.10 |
| rozproszona zmiana | ta sama reguła w wielu miejscach, powtarzany `switch` | 7.4, część 6 |
| reprezentacja | napisy i liczby zamiast typów, flagi `boolean` | 4.10, 6.3, 7.11 |
| zazdrość o dane | metoda używa głównie danych innej klasy | 4.5 |
| nadmiar | martwy kod, pośrednik bez wartości, abstrakcja bez wariantów | 4.3, 5.6, 7.12 |

Liczby w ostatniej kolumnie to numery slajdów z opisem techniki.

---

## 1.4. Przykład: ile zapachów widzisz w jednej metodzie?

```java
public String book(String screeningId, String email, String phone,
        String[] seats, String[] types, boolean web, boolean ownGlasses) {
    Object[] s = LegacyDb.SCREENINGS.get(screeningId);
    if (s != null) {
        if (seats != null && seats.length > 0) {
            ...
            if (f == 2 && !ownGlasses) {
                p = p + 3;
            }
            ...
            LegacyDb.BOOKINGS.put(id, new Object[] {screeningId, email, phone,
                    seats, types, web, total, 0, clock.get(), null, sum});
            LegacyMailer.send(email, "Rezerwacja " + id, ...);
```

- Siedem parametrów, w tym dwie flagi. Tablica `Object[]` zamiast typu. Globalna baza. Zagnieżdżone warunki. Liczby bez nazw. Cennik, zapis i wysyłka maila w jednej metodzie.
- Każdy z tych zapachów ma w tym szkoleniu swoją technikę. Cała metoda pochodzi z klasy `CinemaManager`, na której opiera się warsztat.

---

## 1.5. Metryka ma odpowiadać na pytanie

- Zaczynamy od celu, potem zadajemy pytanie, a dopiero na końcu wybieramy metrykę (ang. Goal, Question, Metric). Odwrotna kolejność daje ładne wykresy, z których nic nie wynika.

| Cel | Pytanie | Metryka |
| --- | --- | --- |
| mniej błędów w cenniku | co często zmieniamy i trudno sprawdzić? | liczba zmian pliku, złożoność, pokrycie zmienianego kodu |
| szybsze wdrożenia | na co czekamy? | czas budowania i testów, czas do produkcji |
| niezależne zespoły | co zawsze zmienia się razem? | współzmienność plików, cykle zależności |

- Metryka, która staje się celem, przestaje mierzyć. Próg pokrycia kusi do pisania testów bez asercji.

---

## 1.5. Złożoność cyklomatyczna liczy niezależne ścieżki

```java
int points(Booking b) {
    int score = 0;
    if (b.total() > 100) score++;                 // +1
    if (b.online()) score++;                      // +1
    for (Ticket t : b.tickets()) {                // +1
        if (t.vip() && !t.free()) score++;        // +2 (if oraz &&)
    }
    return score;
}                                                 // razem 5 + 1 = 6
```

- **Złożoność cyklomatyczna** to liczba decyzji w kodzie plus jeden. Mówi, ile co najmniej przypadków potrzeba, żeby przejść przez każdą niezależną ścieżkę.
- Nie mówi, czy kod jest czytelny. Płaski `switch` z dwudziestoma gałęziami ma wysoki wynik, choć łatwo go zrozumieć.
- **Złożoność poznawcza** (np. w SonarQube) uzupełnia ten obraz: dolicza karę za zagnieżdżenie, więc lepiej oddaje wysiłek czytelnika. Nie ma uniwersalnego progu, dlatego porównuj wyniki z tego samego narzędzia w czasie.

---

## 1.5. Pokrycie i duplikacje: co widzą narzędzia

- **Pokrycie testami** mówi, który kod został *wykonany* podczas testów. Nie mówi, czy wynik został sprawdzony. Pytaj o pokrycie **zmienianego** kodu, a nie o średnią dla całego systemu. Szczegóły są w punkcie 2.6.
- **Duplikacje** wykrywane przez narzędzia to podobny tekst. Kosztowna jest jednak powtórzona **wiedza**: reguła, którą trzeba zmieniać w kilku miejscach naraz. W CineLegacy reguła ceny biletu jest zapisana dwa razy zupełnie innym kodem i żaden detektor jej nie znajdzie (m3/s01).
- Bywa też odwrotnie: dwa identyczne fragmenty opisują różne reguły i połączenie ich tworzy fałszywą zależność (m3/s02).

---

## 1.5. Sprzężenie, spójność i historia zmian

- **Sprzężenie** pokazuje, od ilu modułów zależymy i ile zależy od nas. Moduł, od którego zależy wielu, powinien być stabilny, bo każda jego zmiana ma szeroki zasięg.
- **Spójność** to odpowiedź na pytanie, czy elementy klasy pracują nad jednym zadaniem. Prosty test: czy da się opisać odpowiedzialność klasy jednym zdaniem bez słowa „oraz”?
- **Współzmienność** wyczytasz z historii repozytorium: jeśli dwa pliki zawsze zmieniają się razem, są sprzężone, nawet gdy nie łączy ich żaden import.

Najwięcej mówi **połączenie** sygnałów: wysoka złożoność i częste zmiany wskazują miejsce, od którego warto zacząć. Sama wysoka złożoność w kodzie, którego nikt nie dotyka, nie wystarcza.

---

## 1.6. Skąd się bierze kod niskiej jakości

- **Zmieniły się warunki:** decyzja była rozsądna, ale przyszły nowe wymagania, większa skala albo inny podział zespołów.
- **Organizacja:** stała presja terminów, nagradzanie tylko nowych funkcji, komponent bez właściciela.
- **Wiedza:** ludzie odchodzą, a ich wiedza nie trafiła do testów, nazw i kontraktów.
- **Technika:** brak szybkich testów zniechęca do zmian, więc kopiowanie wydaje się bezpieczniejsze niż poprawienie wspólnej reguły.
- **Brak przeciwwagi:** złożoność rośnie sama. Maleje tylko wtedy, gdy ktoś celowo nad tym pracuje.

---

## 1.6. Szukaj mechanizmu, a nie winnego

Zdanie „programista skopiował kod” kończy analizę za wcześnie. Lepsze pytania:

1. Dlaczego skopiowanie było najszybszą albo najbezpieczniejszą drogą?
2. Czy wspólna reguła miała właściciela i testy, które pozwalały ją zmienić?
3. Czy podział repozytoriów lub zespołów utrudniał współdzielenie?
4. Jaka zmiana sposobu pracy zapobiegnie następnemu razowi?

Refaktoryzacja usuwa objaw. Jeśli mechanizm zostanie, problem wróci w nowym miejscu.

---

## 1.7. Refaktoryzacja, przepisanie, modernizacja to różne decyzje

- **Refaktoryzacja** zmienia strukturę kodu i zachowuje jego zachowanie.
- **Przepisanie** tworzy nową implementację. Nie dziedziczy automatycznie ani ukrytych reguł, ani lat poprawek. Każde zachowanie trzeba odzyskać, sprawdzić i przenieść albo świadomie odrzucić.
- **Modernizacja** jest szersza: obejmuje platformę, dane, zakup gotowego rozwiązania lub wycofanie funkcji.

Zacznij od mierzalnego celu, na przykład „nowa reguła cenowa w trzy dni zamiast trzech tygodni”. „Nowoczesny system” nie jest celem, bo nie wiadomo, kiedy został osiągnięty.

---

## 1.7. Między „nic nie robić” a „przepisać” jest wiele możliwości

| Strategia | Kiedy pasuje | Główne ryzyko |
| --- | --- | --- |
| pozostawienie | obszar stabilny, krótki czas życia | przeoczenie zmiany planów |
| stabilizacja (testy, monitoring) | nie wiemy, co system robi | struktura nadal kosztuje |
| refaktoryzacja lokalna | zachowanie jest wartościowe | regresja bez testów |
| opakowanie interfejsem | wnętrze stabilne, potrzebna granica | utrwalenie starego modelu |
| stopniowe zastępowanie | system duży i krytyczny | stan przejściowy zostaje na zawsze |
| pełne przepisanie | mały zakres, dobrze znane zachowanie | utrata ukrytych reguł |

Strategie można łączyć: jeden moduł zostawić, drugi ustabilizować, trzeci zastępować.

---

## 1.7. Kryteria wyboru: refaktoryzacja czy przepisanie

| Kryterium | Za zmianą stopniową | Za przepisaniem |
| --- | --- | --- |
| zachowanie | cenne, ale słabo opisane | opisane albo w większości zbędne |
| zakres | duży, wiele integracji | mały, jasny kontrakt |
| platforma | istnieje ścieżka aktualizacji | brak realnej ścieżki |
| wiedza | głównie w kodzie i danych | opisana, eksperci są dostępni |
| ciągłość pracy | systemu nie można zatrzymać | można działać równolegle i wrócić |
| ekonomia | funkcje trzeba dostarczać w trakcie | pozostanie jest droższe niż wymiana |

Tabela porządkuje rozmowę, ale nie podejmuje decyzji. Jeden warunek, na przykład koniec wsparcia platformy, może przeważyć nad resztą.

---

## 1.7. Pełny koszt przepisania jest większy niż nowy kod

- Do kosztu nowej implementacji dolicz: odzyskanie wymagań, utrzymanie starego systemu w trakcie prac, migrację danych, odtworzenie integracji, testy wydajności i bezpieczeństwa, szkolenia, okres działania równoległego i wyłączenie starego systemu.
- Cel się porusza: w czasie przepisywania stary system nadal się zmienia i nowy musi go gonić.

**Sygnały ostrzegawcze:** główną motywacją jest niechęć do kodu albo nowa technologia; nie ma planu migracji danych ani wycofania; pierwsza wartość pojawi się dopiero po latach; przyczyny organizacyjne zostają te same.

**Kiedy sama refaktoryzacja nie wystarczy:** platforma nie spełnia wymagań bezpieczeństwa lub skali, proces biznesowy zmienia się całkowicie, kluczowy komponent nie ma wsparcia. Nawet wtedy zwykle można wymienić tylko ten element.

---

## 1.7. Decyzja jest hipotezą: sześć kroków

1. Nazwij problem, mierzalny wynik i zachowania, których nie wolno zepsuć.
2. Zbierz dane o zmianach, awariach, platformie i integracjach.
3. Rozważ **co najmniej trzy** strategie, w tym pozostawienie.
4. Oszacuj pełny koszt przejścia i wyłączenia starej wersji.
5. Sprawdź największą niewiadomą krótkim eksperymentem z ustalonym limitem czasu.
6. Zapisz założenia, warunki przerwania i termin ponownej oceny.

Domyślny kierunek dla dużego, działającego systemu to małe i odwracalne kroki. Jak je prowadzić, mówi część 8.

---

<!-- _class: part -->
# Część 2. Fundamenty refaktoryzacji

Co dokładnie zmieniamy, czego zmienić nie wolno i skąd wiemy, że się udało

---

## 2.1. Refaktoryzacja zmienia strukturę, a nie zachowanie

- **Refaktoryzacja** to przebudowa wewnętrznej struktury kodu bez zmiany jego zachowania widocznego z zewnątrz. Celem jest kod łatwiejszy do zrozumienia i tańszy w kolejnych zmianach.
- Prowadzi się ją serią **małych kroków**. Po każdym kod się kompiluje, testy przechodzą, a pracę można przerwać albo cofnąć ostatni ruch. Duży cel osiąga się wieloma małymi krokami.
- Jeśli przy „porządkach” zmienia się wynik, komunikat błędu albo kolejność efektów, to już nie refaktoryzacja, tylko zmiana zachowania. Bywa potrzebna, ale wprowadzamy ją świadomie i osobno.

---

## 2.1. Zachowanie widoczne z zewnątrz to więcej niż wynik metody

Test, który sprawdza tylko jeden z tych wymiarów, przepuści błąd w pozostałych.

| Wymiar | Przykład z kina |
| --- | --- |
| wynik | kwota do zapłaty `74.00` |
| wyjątki | typ, komunikat i moment błędu dla nieznanego seansu |
| stan po sukcesie i po błędzie | po odmowie płatności rezerwacja zostaje w stanie `NEW` |
| współpracownicy | jeden mail i jedno obciążenie karty, w tej kolejności |
| czas i środowisko | godzina na dokumencie, przecinek albo kropka w kwocie |
| granice | dane w bazie, nagłówek pliku CSV, nazwy w konfiguracji |

Prywatne metody i liczba klas zwykle nie są kontraktem. Wyjątkiem są nazwy używane przez refleksję, serializację albo konfigurację.

<p class="ref">Warsztat: m7/s15 (test sprawdza tylko wynik, a klient dostaje błędny mail)</p>

---

## 2.1. Refaktoryzacja a inne rodzaje zmian

| Zmiana | Czy to refaktoryzacja? |
| --- | --- |
| zmiana nazwy prywatnej metody | tak |
| wydzielenie obliczenia do metody | tak |
| poprawienie błędnego zaokrąglenia | nie, celowo zmienia wynik |
| zamiana `double` na `BigDecimal` | zwykle nie, może zmienić grosze |
| dodanie pamięci podręcznej | nie, to optymalizacja, która zmienia moment odczytu |
| przepisanie klasy od nowa | nie, to nowa implementacja |
| zmiana nazwy w publicznej bibliotece | nie, to migracja API |

Kryterium jest jedno: **klient nie widzi żadnej różnicy, której z nim nie uzgodniono**. Nie rozstrzyga o tym nazwa polecenia w IDE.

<p class="ref">Warsztat: m7/s14 (zwrot 29.18 zamiast 29.17 po przejściu na BigDecimal)</p>

---

## 2.1. Po co i kiedy refaktoryzować

- Celem jest tańsza i bezpieczniejsza **następna zmiana**. Nie jest celem więcej klas, kolejny wzorzec ani wyższy procent pokrycia.
- Najlepszy moment to chwila **tuż przed zmianą**, którą i tak trzeba wprowadzić. Kent Beck ujął to tak: najpierw ułatw zmianę, potem zrób łatwą zmianę.
- Inne dobre okazje: próba zrozumienia trudnego fragmentu, drobna poprawa przy okazji innej pracy, zaplanowana mała seria w często zmienianym obszarze.
- Osobny, wielomiesięczny projekt refaktoryzacyjny to wyjątek. Trudno go obronić, bo długo nie widać wartości, a kod wokół się zmienia.

---

## 2.2. Zacznij od znanego stanu i noś jeden kapelusz naraz

- **Znany stan:** powtarzalne budowanie, zielone testy, nazwany zakres i punkt, do którego można wrócić. Test, który od dawna jest czerwony, nie wykryje nowego błędu, więc trzeba go naprawić albo jawnie wyłączyć z uzasadnieniem.
- **Dwa kapelusze** (Martin Fowler): w kapeluszu strukturalnym nie zmieniasz zachowania, w funkcjonalnym zmieniasz je celowo. Wolno je wkładać na zmianę, ale nigdy oba naraz.
- Typowy przebieg pracy: uprość drogę (testy zielone), napisz test nowego wymagania (czerwony), dodaj funkcję (zielony), posprzątaj (nadal zielony).

---

## 2.2. Pętla małych kroków

1. Wykonaj najmniejszy ruch, najlepiej automatyczną refaktoryzacją w IDE.
2. Skompiluj i uruchom najszybsze testy zmienianego fragmentu.
3. Przejrzyj różnicę i zapisz ją w repozytorium (commit).
4. Powtórz. Co kilka kroków uruchom szerszy zestaw testów.

- Mały krok działa, bo po porażce jest tylko jeden podejrzany: ostatni ruch. Cofnięcie kosztuje minutę, a szukanie błędu w dniu pracy kosztuje dzień.
- **Przerwij i wróć do znanego stanu**, gdy nie wiesz, czy czerwony test to regresja, gdy różnica rośnie szybciej niż zrozumienie albo gdy trafiasz na błąd, o którym musi zdecydować biznes. Przerwanie kroku to kontrola ryzyka, a nie porażka.

---

## 2.2. Czego nie mieszać i czego nie widzi IDE

- Nie łącz refaktoryzacji z formatowaniem całego pliku, aktualizacją bibliotek ani nową funkcją. Recenzent nie znajdzie wtedy ruchu, który coś zmienił.
- Automatyczna refaktoryzacja działa na modelu symboli, więc jest dużo bezpieczniejsza niż „znajdź i zamień”. Nie widzi jednak nazw w konfiguracji, refleksji, szablonach, JSON, bazie danych ani u odbiorców spoza repozytorium.
- Sposób sprawdzenia dobierz do ryzyka:

| Co zmieniasz | Co to sprawdzi |
| --- | --- |
| czyste obliczenie | szybkie testy przykładów i granic |
| mapowanie danych | test z prawdziwą bazą lub formatem |
| kolejność skutków | test, który zapisuje wywołania w kolejności |
| publiczne API | testy po stronie klienta |

---

## 2.3. Zielony test to dowód częściowy

- Zielony zestaw znaczy tylko tyle: **żaden test nie zauważył różnicy** w tym, co sprawdza. Nie mówi nic o przypadkach, których nie ma.
- Bezpieczeństwo bierze się z połączenia kilku źródeł: małych kroków, kompilatora, przeglądu zmian, testów jednostkowych i integracyjnych oraz obserwacji systemu po wdrożeniu.
- Warto sprawdzić czułość testu: zepsuj na chwilę chroniony kod i zobacz, czy test zrobi się czerwony. Jeśli nie, nie chroni tego fragmentu.

---

## 2.3. Testuj stabilne zachowanie, a nie budowę kodu

- Test przywiązany do prywatnych metod albo do liczby wywołań psuje się przy poprawnej refaktoryzacji i zamiast pomagać, zniechęca do zmian.
- Wybierz najwęższą **stabilną granicę**, przez którą widać ważne zachowanie. W starym kodzie bywa to cały przypadek użycia, a nie pojedyncza klasa.
- Domyślnie sprawdzaj **wynik i stan**. Wywołania współpracowników sprawdzaj wtedy, gdy same są kontraktem: dokładnie jedno obciążenie karty, mail dopiero po zapisie.

Cechy dobrej siatki bezpieczeństwa: szybka, powtarzalna, czuła na ważne zmiany, odporna na zmianę struktury i czytelna, gdy coś się nie uda.

---

## 2.3. Cztery pytania przed pierwszym testem w starym kodzie

1. **Gdzie** kod zostanie zmieniony?
2. **Skąd** mogę uruchomić to zachowanie i gdzie zobaczę jego skutek?
3. **Co** mi w tym przeszkadza: baza, zegar, statyczna metoda, losowość?
4. **Jaki najmniejszy** test wykryje niezamierzoną zmianę?

Miejsce zmiany nie musi być miejscem obserwacji. Na początku często zabezpieczamy szerszy przebieg, a precyzyjne testy dopisujemy wtedy, gdy struktura na to pozwoli. Odpowiedzi na pytanie trzecie prowadzą do szwów (punkt 2.8).

---

## 2.4. Piramida testów to wskazówka, a nie proporcja

| Rodzaj testu | Co daje | Czego nie pokaże |
| --- | --- | --- |
| jednostkowy (logika domeny) | szybką diagnozę reguł | błędów na styku z bazą i siecią |
| komponentowy | współpracę klas przez jedną granicę | prawdziwej technologii |
| wąski integracyjny | poprawność zapytań, mapowania, konfiguracji | całego procesu |
| kontraktowy | zgodność dwóch stron integracji | przebiegu od początku do końca |
| systemowy (E2E) | najważniejsze ścieżki całości | przyczyny błędu; jest wolny i kruchy |

- Piramida mówi: dużo małych i szybkich testów, mało szerokich i kosztownych. Nie narzuca proporcji 70/20/10.
- Spory o nazwy niewiele dają. Opisuj test przez jego cechy: zakres, szybkość, powtarzalność i ryzyko, które wykrywa.

---

## 2.4. Strategia testowania dla kodu legacy

- Nie buduj od razu idealnej piramidy. Zacznij od **najbliższej planowanej zmiany** i zabezpiecz jej ryzyko, nawet jednym szerokim testem.
- Kolejność uruchamiania: kompilacja i szybkie testy obszaru, potem moduł, integracje, a na końcu ścieżki systemowe. Im szybciej przychodzi informacja, tym taniej naprawić błąd.
- Gdy szeroki test wykryje błąd, odtwórz go możliwie małym testem. Szeroki zostaw tylko wtedy, gdy chroni coś więcej.
- Z czasem, w miarę wprowadzania szwów, szerokie testy zastępują mniejsze i szybsze. Piramida jest wynikiem refaktoryzacji, a nie jej warunkiem.

---

## 2.5. Obiekty zastępcze (Test Doubles): rola zależy od użycia

**Obiekt zastępczy** stoi w teście na miejscu prawdziwego współpracownika, np. bazy albo bramki płatności.

| Rola | Co robi | Jak test z niej korzysta |
| --- | --- | --- |
| **dummy** | wypełnia wymagany parametr | wcale |
| **stub** | zwraca ustalone odpowiedzi | podaje dane wejściowe |
| **fake** | naprawdę działa, ale jest uproszczony | test pyta go o stan |
| **spy** | zapamiętuje wywołania | test ocenia je na końcu |
| **mock** | zna oczekiwany przebieg rozmowy | sam zgłasza, że był inny |

O roli decyduje sposób użycia, a nie nazwa metody z biblioteki. Obiekt z `mock(...)`, który tylko zwraca wartość, jest stubem.

---

## 2.5. Cztery role w jednym teście

```java
PriceList priceStub = screeningId -> Money.of("40.00");                          // stub
var paymentMock = new ExpectingPaymentGateway("4111", Money.of("80.00"), checks); // mock
var salesFake = new InMemorySaleRepository();                                    // fake
var receiptSpy = new RecordingReceiptSender();                                   // spy
TicketSale sale = factory.create(priceStub, paymentMock, salesFake, receiptSpy);

String saleId = sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

checks.equal("zapisana sprzedaż", new Sale("DIUNA", 2, Money.of("80.00"), "AUTH-7"), salesFake.find(saleId));
checks.equal("potwierdzenie", List.of("anna@kino.pl: Sprzedaz S1: 80.00"), receiptSpy.sent());
paymentMock.verify();                                                             // dokładnie jedno obciążenie
```

- Cennik tylko podaje dane, więc jest stubem. Zapis sprawdzamy przez stan, potwierdzenie przez zapis wywołań.
- Mock jest tylko jeden: przy płatności **liczba wywołań jest częścią kontraktu**, bo drugie obciążenie to prawdziwe pieniądze.

<p class="ref">Warsztat: m2/s01</p>

---

## 2.5. Za dużo mocków blokuje refaktoryzację

| Zestaw testów | Nieszkodliwa refaktoryzacja | Zła kwota | Brak potwierdzenia | Podwójne obciążenie |
| --- | --- | --- | --- | --- |
| same mocki, kolejność wywołań | **fałszywy alarm** | przepuszcza | wykrywa | wykrywa |
| stub i fake | w porządku | wykrywa | przepuszcza | przepuszcza |
| stub, fake, spy i jeden mock | w porządku | wykrywa | wykrywa | wykrywa |

- Test, który sprawdza każde wywołanie, powtarza implementację. Psuje się przy każdej zmianie struktury i nie zauważa złej kwoty.
- Fake może zachowywać się inaczej niż prawdziwy komponent. Uruchom ten sam test kontraktowy na obu. Baza w pamięci nie sprawdzi zapytań, ograniczeń ani transakcji.

<p class="ref">Warsztat: m2/s01 (tabela pochodzi z testu sceny)</p>

---

## 2.6. Pokrycie kodu (Code Coverage): wykonane nie znaczy sprawdzone

```java
Money refund = paid;
if (hoursBefore < 24) { refund = paid.percent(50); }
refund = refund.minus(FEE).max(Money.ZERO);
if (hoursBefore <= 0) { refund = Money.ZERO; }
return refund;

policy.refund(0, Money.of("100.00"));          // cały „test”: jedno wywołanie, żadnej asercji
```

- To jedno wywołanie wykonuje **wszystkie linie**, więc raport pokazuje 100%. Test niczego nie sprawdza i nigdy się nie zepsuje.
- **Pokrycie gałęzi** jest dokładniejsze: każdy warunek ma dwie strony, a tu sprawdzono tylko jedną, czyli 2 z 4.

<p class="ref">Warsztat: m2/s02</p>

---

## 2.6. Pokrycie wskazuje luki, a nie jakość testów

| Zestaw testów dla zwrotu | Linie | Gałęzie | Wykryte celowe błędy |
| --- | --- | --- | --- |
| wywołanie bez asercji | 100% | 50% | 0 z 5 |
| z asercją | 100% | 50% | 1 z 5 |
| obie strony warunków | 100% | 100% | 2 z 5 |
| granice: 0, 1, 23, 24 godziny i mała kwota | 100% | 100% | **5 z 5** |

- **Zaleta:** raport bezbłędnie pokazuje kod, którego żaden test nie uruchomił. Przed zmianą sprawdź pokrycie **zmienianego** fragmentu.
- **Ograniczenie:** nie widzi brakujących asercji, granic ani reguł, których nikt nie napisał.
- **Testy mutacyjne** (np. PIT) psują kod automatycznie i sprawdzają, czy testy to zauważą. To lepsza miara siły testów, ale wolniejsza.

<p class="ref">Warsztat: m2/s02 (liczby pochodzą z testu sceny)</p>

---

## 2.6. Jak nadużywa się pokrycia

- **Próg jako cel zespołu.** Najtańszym sposobem na 80% jest test bez asercji.
- **Jedna średnia dla systemu.** Ukrywa krytyczny moduł bez testów wśród dobrze pokrytych getterów.
- **100% jako dowód poprawności.** Testy mogą dokładnie sprawdzać błędne zachowanie.
- **Porównywanie projektów.** Różne narzędzia i języki liczą inaczej.

Rozsądne użycie: próg tylko dla nowego i zmienianego kodu, poziom, który może rosnąć, ale nie spadać, oraz przegląd niewykonanych gałęzi przed refaktoryzacją.

---

## 2.7. Test charakteryzujący zapisuje, co kod robi dziś

- Gdy kod nie ma testów, nie wiemy, jaki jest jego kontrakt. **Test charakteryzujący** (ang. characterization test) zapisuje to, co kod *faktycznie robi*, a nie to, co *powinien*.
- Jak go napisać: wywołaj kod z oczekiwaniem, które na pewno się nie zgadza, i skopiuj prawdziwy wynik z komunikatu błędu do testu.
- Dziwne reguły też zapisujemy. W CineLegacy rabat grupowy działa od 11 biletów, choć regulamin mówi o 10. Test nazywa to wprost („ZASTANE: 10 biletów bez rabatu”), ale **niczego nie poprawia**. Poprawka to osobna decyzja biznesu.
- Test powstaje przed pierwszą zmianą i towarzyszy każdemu krokowi.

<p class="ref">Warsztat: m4/s00</p>

---

## 2.7. Determinizm i dobór przypadków

```java
"Do zaplaty: " + String.format("%.2f", sum + fee) + "\n"          // zależy od ustawień serwera
"Wygenerowano: " + LocalDateTime.now().withNano(0) + "\n";        // zależy od chwili
```

- Wynik zależny od czasu, losowości albo ustawień regionalnych najpierw **maskujemy** w teście (linię z godziną zastępujemy napisem `<czas>`), a potem eliminujemy, przekazując zegar z zewnątrz.
- Przypadki dobieramy tak, żeby przejść każdą gałąź i **obie strony każdej granicy**: 10 i 11 biletów, 11:59 i 12:00, 23 i 24 godziny. Do tego wartości puste, nieznane i awaria w połowie pracy.
- Na koniec sprawdź czułość: zmień `>` na `>=` i upewnij się, że test to zauważy.

<p class="ref">Warsztat: m4/s00</p>

---

## 2.7. Wynik wzorcowy i test równoważności

- **Wynik wzorcowy** (ang. golden master, approval test) to pełny wynik programu zapisany w pliku i zatwierdzony przez człowieka. Dla `CinemaManager` jest to „jeden dzień kina”: odpowiedzi, maile, obciążenia kart, raport i rozliczenia. Każda różnica zatrzymuje test.
- Działa, gdy format jest stabilny, a różnica czytelna. Zatwierdzenie nowego pliku bez przeczytania różnicy usuwa całe zabezpieczenie.
- **Test równoważności** uruchamia te same przypadki na starej i nowej wersji. Oczekiwania zapisujemy jako dosłowne wartości, bo porównanie „stare równa się nowe” przepuści błąd obecny w obu wersjach.

<p class="ref">Warsztat: CinemaManagerGoldenMasterTest oraz test równoważności w każdej scenie</p>

---

## 2.8. Szew (Seam): miejsce, w którym podstawiamy zależność

```java
public int run() {
    LegacyDatabase database = new LegacyDatabase();     // prawdziwa baza
    LocalDateTime now = LocalDateTime.now();            // zegar systemowy
    ...
    ReminderMailer.send(booking.email(), ...);          // statyczna wysyłka maila
    database.markReminded(booking.id());
}
```

- Tej klasy nie da się uruchomić w teście: sama łączy się z bazą, czyta zegar i wysyła maile.
- **Szew** to miejsce, w którym można zmienić zachowanie programu bez edycji kodu w tym miejscu. Pojęcie pochodzi z książki Michaela Feathersa „Working Effectively with Legacy Code”. Szew ma też **punkt aktywacji**, czyli miejsce, w którym wybieramy wariant, np. konstruktor.
- Zależności rozrywamy z dwóch powodów: żeby kod **uruchomić** bez drogiego otoczenia albo żeby **zobaczyć** skutek, którego dotąd nie było widać.

---

## 2.8. Rozrywanie zależności (Dependency Breaking): po zmianie

```java
public ShowtimeReminderJob() {                                  // wersja produkcyjna: jak dawniej
    this(LegacyDatabase::new, Clock.systemDefaultZone(), ReminderMailer::send);
}
public ShowtimeReminderJob(Supplier<BookingStore> stores, Clock clock, ReminderSender sender) {
    this.stores = Objects.requireNonNull(stores, "stores");
    this.clock = Objects.requireNonNull(clock, "clock");
    this.sender = Objects.requireNonNull(sender, "sender");
}
```

- Konstruktor domyślny składa dokładnie te same elementy co wcześniej, więc w produkcji nic się nie zmienia. Test podstawia bazę w pamięci, stały zegar i wyrażenie lambda.
- Wybieramy **najwęższy** szew, który wystarczy: parametr, zależność w konstruktorze, `Clock`, interfejs z jedną metodą.

<p class="ref">Warsztat: m7/s01</p>

---

## 2.8. Katalog technik i kolejność pracy

| Technika | Kiedy |
| --- | --- |
| parametr konstruktora z wartością domyślną | klasa sama tworzy zależność |
| wyodrębnienie interfejsu | potrzebny wąski kontrakt dla kilku implementacji |
| opakowanie wywołania statycznego | kod woła `Mailer.send(...)` |
| podklasa testowa nadpisująca metodę (Subclass and Override) | nie można jeszcze zmienić konstruktora; rozwiązanie przejściowe |

1. Nazwij zachowanie i miejsce, w którym je zobaczysz.
2. Wprowadź najmniejszy szew bez zmiany logiki, najlepiej ruchem z IDE, bo testów jeszcze nie ma.
3. Napisz test i dopiero wtedy zmieniaj kod dalej.
4. Usuń elementy przejściowe.

**Unikaj:** interfejsu dla każdej klasy, globalnego rejestru usług i zwiększania widoczności tylko dla testu.

---

<!-- _class: part -->
# Część 3. Zasady dobrego projektowania

Dokąd zmierza refaktoryzacja i jak rozpoznać, że kolejny krok ma sens

---

## 3.1. Zasady projektowe zadają pytania, a nie wydają wyroki

Dobry projekt poznaje się **podczas zmiany**: łatwo znaleźć miejsce, poprawka jest mała, a błąd widać szybko. Zasady pomagają przewidzieć, czy tak będzie.

| Zasada | Pytanie | Typowa przesada |
| --- | --- | --- |
| DRY | gdzie jest jedyne źródło tej wiedzy? | łączenie reguł, bo wyglądają podobnie |
| KISS | czy istnieje prostsze poprawne rozwiązanie? | pomijanie trudnych przypadków |
| YAGNI | jakie dzisiejsze wymaganie to uzasadnia? | rezygnacja z testów i porządku |
| SOLID | jaką konkretną zmianę to ułatwi? | interfejs dla każdej klasy |

Każdą zmianę uzasadnij scenariuszem: co chcemy zmieniać, ile to dziś kosztuje i jaki nowy koszt wnosi abstrakcja.

---

## 3.1. DRY dotyczy wiedzy, a nie tekstu

```java
// BoxOffice.sell                                    // BoxOffice.refund: ta sama reguła inaczej
int discount = switch (ticket.type()) {              if (ticket.type().equals("STUDENT")) {
    case "STUDENT" -> 25; ...                            paid = paid.multiply(new BigDecimal("0.75"));
```

- **DRY** (ang. Don't Repeat Yourself): każda wiedza ma w systemie jedno źródło. Pytanie kontrolne: **czy zmiana jednej decyzji wymaga zgodnych poprawek w kilku miejscach?**
- Reguła ceny jest tu zapisana dwa razy innym kodem. Detektor duplikacji jej nie znajdzie, a mimo to zmiana zniżki studenckiej wymaga dwóch poprawek.
- Naprawa: nazwij obie kopie, sprawdź testem, czy liczą to samo, zostaw jedną i przenieś ją do właściciela (`TicketPrice`).

<p class="ref">Warsztat: m3/s01; testy: m3/s04 (oczekiwanej wartości nie wolno liczyć algorytmem produkcyjnym)</p>

---

## 3.1. Podobny kod to jeszcze nie ta sama wiedza

```java
public static BigDecimal of(Kind kind, int units) {      // wspólna „opłata serwisowa”
    BigDecimal perUnit = kind == Kind.ONLINE_BOOKING ? new BigDecimal("2.00") : new BigDecimal("3.00");
    return perUnit.multiply(BigDecimal.valueOf(units)).setScale(2, RoundingMode.HALF_UP);
}
```

- Opłata za rezerwację (decyduje marketing) i potrącenie przy zwrocie (decyduje regulamin) wyglądają podobnie, ale zmieniają się z różnych powodów. Wspólna metoda tworzy **fałszywą zależność**.
- Sygnały: parametr, który ma sens tylko dla jednego klienta, oraz kolejne flagi `boolean`.
- Naprawa: wklej kod z powrotem do obu miejsc, usuń martwe gałęzie i wydziel tylko to, co naprawdę jest wspólne. Chwilowe powtórzenie jest bezpieczniejsze niż zła abstrakcja.
- **Reguła trzech** podpowiada, żeby z abstrakcją poczekać do trzeciego przypadku, bo dopiero wtedy widać jej kształt. Nie dotyczy dwóch kopii *tej samej* reguły: te łączymy od razu.

<p class="ref">Warsztat: m3/s02, m3/s03</p>

---

## 3.1. KISS: najprostsze rozwiązanie, które jest poprawne

```java
Method rows = getClass().getDeclaredMethod(kind + "Rows", Hall.class);     // przed: refleksja i regex
Stream<String> selected = (Stream<String>) rows.invoke(this, hall);
return selected.flatMap(row -> FREE.matcher(row).results().map(m -> m.group("seat"))).count();
```

- **KISS** (ang. Keep It Simple) celuje w złożoność **wprowadzoną** przez nas: refleksję, sprytne mechanizmy, silnik reguł dla dwóch przypadków.
- Złożoność **istotna**, czyli wynikająca z przepisów, pieniędzy albo współbieżności, zostaje. Trzeba ją nazwać i odizolować.
- Prostota to nie najmniej linii. Jednolinijkowe wyrażenie regularne jest krótsze niż pętla, ale trudniejsze. Uproszczenie, które gubi przypadek brzegowy, jest po prostu błędem.

<p class="ref">Warsztat: m3/s05</p>

---

## 3.1. YAGNI: buduj dla dzisiejszej potrzeby

- **YAGNI** (ang. You Aren't Gonna Need It) mówi: nie buduj mechanizmu dla wymagania, które dopiero *może* się pojawić. W CineLegacy silnik reguł z rejestrem wtyczek obsługuje dokładnie dwie reguły, a literówka w nazwie wychodzi dopiero po uruchomieniu.
- YAGNI **nie zabrania** testów, refaktoryzacji ani czytelnych nazw. To one pozwalają bezpiecznie odłożyć decyzję.

Pięć pytań przed dodaniem abstrakcji:

1. Ile wariantów istnieje **dziś**?
2. Czy umiem ją nazwać językiem problemu?
3. Dlaczego prostsze rozwiązanie nie wystarczy?
4. Ile nowych typów i konfiguracji dokłada?
5. Jak łatwo będzie ją usunąć?

<p class="ref">Warsztat: m3/s06</p>

---

## 3.2. SOLID: pięć pytań o koszt zmiany

| Zasada | O co pyta | Częste uproszczenie |
| --- | --- | --- |
| **S**RP, pojedynczej odpowiedzialności | kto poprosi o zmianę tej klasy? | „klasa robi jedną rzecz” |
| **O**CP, otwarte-zamknięte | którą zmianę chcemy dodać bez ruszania reszty? | „każdy `switch` jest zły” |
| **L**SP, podstawienia Liskov | czy podtyp dotrzymuje obietnic typu bazowego? | „kompiluje się, więc pasuje” |
| **I**SP, segregacji interfejsów | których metod klient naprawdę używa? | „jedna metoda na interfejs” |
| **D**IP, odwrócenia zależności | w którą stronę biegną importy? | „mamy `@Autowired`” |

Łatwość użycia mocka nie dowodzi zgodności z SOLID, a interfejs przed każdą klasą jej nie tworzy.

---

## 3.2. SRP: jeden aktor, jeden powód zmiany

```java
private BigDecimal revenue(Sale sale) {                         // wspólna metoda pomocnicza
    return sale.ticketRevenue().add(sale.barRevenue());
}
total = total.add(revenue(sale));                               // księgowość
byTitle.merge(sale.title(), revenue(sale), BigDecimal::add);    // marketing
```

- Moduł powinien odpowiadać przed **jednym aktorem**, czyli grupą osób, która zleca jego zmiany.
- Ten raport ma dwóch: księgowość i marketing. Gdy marketing poprosi, żeby hit dnia liczyć bez baru, poprawka wspólnej metody po cichu zmieni kwoty księgowe.
- Rozwiązanie: osobna klasa dla każdego aktora. Dwie identyczne dziś formuły nie są powtórzeniem wiedzy, bo zmienią się z różnych powodów.

<p class="ref">Warsztat: m3/s07</p>

---

## 3.2. OCP: zamknij kod na jedną, wybraną oś zmian

```java
public enum Format {
    TWO_D("2D", new BigDecimal("25.00"), false, "2D"),
    THREE_D("3D", new BigDecimal("32.00"), true, "3D - okulary"),
    IMAX("IMAX", new BigDecimal("40.00"), false, "IMAX - ekran laserowy"),
    FOUR_DX("4DX", new BigDecimal("45.00"), true, "4DX - ruchome fotele");    // nowy format: jedna linia
```

- Wiedza o formatach była w trzech instrukcjach `switch` na napisach. Teraz nowy format dodaje się w jednym miejscu, a kod, który z niego korzysta, pozostaje bez zmian.
- Nie da się zamknąć klasy na wszystkie zmiany naraz. Wybieramy oś, która **naprawdę rośnie**.
- `switch` na typie wyliczeniowym bez gałęzi `default` bywa dobrym modelem zamkniętego zbioru: kompilator wskaże brakujący przypadek.

<p class="ref">Warsztat: m3/s08</p>

---

## 3.2. LSP: podtyp dotrzymuje obietnic typu bazowego

```java
public class ReadOnlyHall extends Hall {
    @Override
    public void reserve(int seat) {
        throw new UnsupportedOperationException("sala archiwalna - tylko do odczytu");
    }
}
```

- Sala obiecuje, że wolne miejsce da się zarezerwować. Sala archiwalna łamie tę obietnicę, choć kod się kompiluje. Podtyp nie może **wymagać więcej** ani **gwarantować mniej** niż typ bazowy.
- Naprawa: wspólny interfejs tylko do odczytu (`SeatMap`), który obie klasy naprawdę spełniają. Przekazanie sali archiwalnej do kasy przestaje się kompilować.
- Zgodność sprawdza **test kontraktowy**: te same oczekiwania uruchomione dla każdej implementacji.

<p class="ref">Warsztat: m3/s09</p>

---

## 3.2. ISP: interfejs według roli klienta

```java
public interface CinemaAdminService {        // przed: osiem metod, każdy klient używa dwóch lub trzech
    String sellTicket(String title, int seat);
    String refundTicket(String ticketId);
    BigDecimal dailyRevenue();
    ...
}
public interface TicketSales {               // po: rola kasy
    String sellTicket(String title, int seat);
    String refundTicket(String ticketId);
}
```

- Klient nie powinien zależeć od metod, których nie używa. Inaczej zmiana dla raportów wymusza zmiany w kasie, a obiekt zastępczy w teście musi implementować wszystko.
- Rola może mieć kilka metod, jeśli tworzą całość. Interfejs dzielimy według **klientów**, a nie według implementacji.

<p class="ref">Warsztat: m3/s10</p>

---

## 3.2. DIP: reguły biznesowe nie importują techniki

```java
public final class ConfirmReservation {                 // pakiet app: reguła biznesowa
    private final CustomerNotifier notifier;            // port, także w pakiecie app
    public String confirm(Reservation reservation) {
        ...
        notifier.notifyCustomer(reservation.email(), message);
    }
}
// pakiet infra: SmtpCustomerNotifier implements CustomerNotifier
```

- Przed zmianą przypadek użycia sam tworzył klienta SMTP i znał protokół poczty. Wstrzyknięcie tej samej klasy przez konstruktor niczego by nie odwróciło, bo import pozostałby taki sam. **Wstrzykiwanie zależności to nie DIP.**
- Odwrócenie następuje, gdy reguła definiuje **port** we własnym języku, a technika go implementuje. Wywołanie nadal płynie do SMTP, ale zależność w kodzie biegnie w przeciwną stronę.

<p class="ref">Warsztat: m3/s11</p>

---

## 3.3. Wysoka spójność, niskie sprzężenie

- **Spójność** (ang. cohesion): elementy modułu zmieniają się z tego samego powodu. Mała klasa może być niespójna, a duża może być jednym nierozdzielnym pojęciem.
- **Sprzężenie** (ang. coupling): zmiana jednego modułu wymusza zmianę, test albo wdrożenie drugiego.

| Rodzaj sprzężenia | Jak je rozpoznać |
| --- | --- |
| przez typy | import konkretnej klasy |
| przez dane | dwa moduły znają te same kolumny tabeli |
| przez protokół | metody trzeba wołać w ukrytej kolejności |
| przez czas | obie strony muszą działać w tej samej chwili |
| przez wiedzę | dwa pliki zawsze zmieniają się razem |

**Interfejs nie usuwa sprzężenia.** Zamienia zależność od implementacji na zależność od kontraktu, co opłaca się, gdy kontrakt jest stabilniejszy.

---

## 3.3. Ukryj decyzję, która może się zmienić

- Dobry moduł ukrywa trudną lub zmienną **decyzję**: politykę cen, sposób zapisu, format komunikatu. Wydzielenie kolejnego etapu przetwarzania to za mało.
- Obiekt, który pilnuje swoich reguł, zmniejsza sprzężenie. Rezerwacja sprawdzająca adres i liczbę miejsc w konstruktorze jest poprawna na każdej ścieżce, także przy imporcie pliku, o którym zapomnieliśmy.
- Ukryta kolejność wywołań (`selectScreening`, `selectSeat`, `forBuyer`, dopiero potem `print`) to sprzężenie, którego kompilator nie widzi. Lepiej przekazać komplet danych w jednym obiekcie.
- Wydzielenie klasy też kosztuje: dochodzi współpracownik i nowy kontrakt. Porównuj koszt zmiany przed i po.

<p class="ref">Warsztat: m3/s15 (niezmienniki w modelu), m3/s16 (ukryta kolejność), m3/s13 (pomiar spójności)</p>

---

## 3.4. Czysta architektura: zależności biegną do środka

| Element | Za co odpowiada | Przykład |
| --- | --- | --- |
| domena | pojęcia i reguły problemu | cena, rezerwacja |
| przypadek użycia | jeden cel użytkownika, kolejność kroków | `BookSeats` |
| port | potrzeba przypadku użycia nazwana jego językiem | `ReservationStore` |
| adapter wejściowy | zamiana żądania na dane przypadku użycia | kontroler HTTP |
| adapter wyjściowy | realizacja portu | zapis do bazy |
| korzeń kompozycji | tworzy obiekty i łączy je przy starcie | `CinemaApplication` |

**Reguła zależności:** importy prowadzą od techniki do reguł, nigdy odwrotnie. Domena nie zna `java.sql` ani klas frameworka. Przez granicę przechodzą proste rekordy.

---

## 3.4. Przykład: kontroler, który robił wszystko

```java
id = db.insert(new Object[] {email, format, rows.size(), total});       // przed: w kontrolerze
outbox.publish("reservation-created", id + ";" + email + ";" + total);
return "201 " + id + " " + total;
```

- Kontroler parsował żądanie, liczył cenę, zapisywał wiersz i wysyłał komunikat. Żadnej z tych rzeczy nie dało się sprawdzić osobno.
- Cztery kroki: wydzielenie przypadku użycia, porty dla zapisu i powiadomienia, podział na pakiety `app` i `adapter`, złożenie całości w korzeniu kompozycji.
- Zysk: regułę testujemy bez HTTP i bazy. Koszt: osiem dodatkowych typów. Opłaca się to przy dwóch prawdziwych skutkach zewnętrznych, a przy prostym formularzu może się nie opłacać.

<p class="ref">Warsztat: m3/s12</p>

---

## 3.4. Popularne podejścia mają ten sam rdzeń

- **Architektura heksagonalna** (porty i adaptery), **cebulowa** (Onion) i **czysta** (Clean Architecture) różnią się słownictwem i liczbą kręgów. Łączy je jedna zasada: reguły w środku, technika na zewnątrz.
- Cztery foldery o właściwych nazwach nie tworzą architektury. Liczy się **kierunek importów**.
- Reguły, której nikt nie sprawdza, po roku nie ma. Warto pilnować jej automatycznie: testem (ArchUnit), osobnymi modułami Maven albo modułami Javy. W starym kodzie zaczynamy od zamrożenia obecnych naruszeń i blokowania nowych.
- Czysta architektura nie wymaga mikroserwisów ani frameworka. Dobrze działa w jednej aplikacji podzielonej na moduły (część 9).

<p class="ref">Warsztat: m3/s13</p>

---

## 3.5. Wzorzec jako kierunek refaktoryzacji

- Wzorzec projektowy to nazwane rozwiązanie powtarzającego się problemu, razem z jego kosztami. Nie jest kodem do skopiowania ani celem samym w sobie.
- Droga do wzorca: zabezpiecz zachowanie, nazwij to, co się zmienia, wprowadź najwęższy kontrakt i przenoś po jednym wariancie. **Zatrzymaj się**, gdy problem zniknie, nawet jeśli diagram z książki nie jest kompletny.
- Wzorzec można też usunąć i jest to równie dobra refaktoryzacja. Gdy wygasły umowy festiwalowe, Strategia z Adapterem straciły sens i została jedna prosta metoda.

Sygnały nadmiaru: od dawna jedna implementacja, fabryka z jednym konstruktorem, konfiguracja trudniejsza niż zwykłe `new`. Szczegóły są w części 6.

<p class="ref">Warsztat: m3/s14</p>

---

<!-- _class: part -->
# Część 4. Podstawowe refaktoryzacje

Dziesięć technik, z których składa się każda większa zmiana

---

## 4. Jak czytać opisy technik

Każda technika odpowiada na cztery pytania: **po co**, **kiedy**, **jak krok po kroku** i **na co uważać**. Wszystkie łączy ta sama pętla: ruch, kompilacja, test, commit.

| Skrót IntelliJ | macOS | Windows i Linux |
| --- | --- | --- |
| wyodrębnij metodę | ⌥⌘M | Ctrl+Alt+M |
| wyodrębnij zmienną / stałą | ⌥⌘V / ⌥⌘C | Ctrl+Alt+V / Ctrl+Alt+C |
| wklej (Inline) | ⌥⌘N | Ctrl+Alt+N |
| zmień nazwę | ⇧F6 | Shift+F6 |
| przenieś | F6 | F6 |
| zmień sygnaturę | ⌘F6 | Ctrl+F6 |
| menu wszystkich refaktoryzacji | ⌃T | Ctrl+Alt+Shift+T |

Najczęstsze techniki to pary przeciwieństw: wyodrębnij i wklej, przenieś tam i z powrotem. Żaden kierunek nie jest z zasady lepszy. Wybieramy ten, po którym kod czyta się łatwiej.

---

## 4.1. Wyodrębnienie metody (Extract Method)

```java
public String describe(Order order) {              // po: metoda czyta się jak spis treści
    BigDecimal subtotal = subtotal(order, basePrice(order));
    int vipSeats = vipSeats(order);
    return render(order, subtotal, vipSeats);
}
```

- **Po co:** nazwa metody mówi, *co* się dzieje, a szczegóły znikają z pola widzenia. Wydzielony fragment można osobno przetestować i przenieść.
- **Kiedy:** komentarz opisuje blok kodu, metoda miesza poziomy szczegółowości, ten sam fragment się powtarza. Sama długość nie jest powodem.
- **Jak:** wybierz najmniejszy spójny fragment, nadaj mu nazwę, przenieś **bez poprawiania** i uruchom test.

<p class="ref">Warsztat: m4/s04</p>

---

## 4.1. Extract Method: najpierw przepływ danych

```java
for (int row : order.rows()) {          // jedna pętla, dwa wyniki: subtotal i vipSeats
    BigDecimal price = base;
    if (row >= 10) { price = price.add(new BigDecimal("10.00")); vipSeats++; }
    subtotal = subtotal.add(price);
}
```

| Co się dzieje z wartością | Co zrobić |
| --- | --- |
| jest tylko czytana | przekaż jako parametr |
| powstaje i jest potrzebna dalej | zwróć jako wynik |
| powstają dwie takie wartości | rozdziel pętlę (Split Loop) albo zwróć mały rekord |
| parametrów robi się sześć | zła granica albo brakujące pojęcie |

**Uwaga na:** `return`, `break` i `continue` w środku fragmentu, bloki `try/finally` i `synchronized` oraz na kolejność skutków ubocznych. Nie zwracaj tablicy tylko po to, żeby wynieść dwa wyniki.

---

## 4.2. Wyodrębnienie zmiennej (Extract Variable)

```java
// przed: .add(r.row() != null && r.row() >= 10 ? new BigDecimal("10.00") : BigDecimal.ZERO)
boolean vipSeat = r.row() != null && r.row() >= 10;
BigDecimal vipSurcharge = vipSeat ? new BigDecimal("10.00") : BigDecimal.ZERO;
...
return discountedPrice.subtract(morningReduction).add(vipSurcharge).add(glassesFee);
```

- **Po co:** nazwać znaczenie fragmentu długiego wyrażenia. Ostatnia linia czyta się teraz jak paragon.
- **Kiedy:** wyrażenie trzeba liczyć w głowie albo debugować kawałkami.
- **Uwaga na moment obliczenia.** Wydzielenie `r.row() >= 10` przed sprawdzeniem `null` skończy się wyjątkiem. Połączenie dwóch odczytów zegara w jedną zmienną zmienia ich liczbę. Zwykle to dobrze, ale nie jest to neutralne.

<p class="ref">Warsztat: m4/s02</p>

---

## 4.2. Wyodrębnienie stałej (Extract Constant)

- **Po co:** nadać nazwę wartości, która jest decyzją, i dać jej jedno miejsce w kodzie.
- **Kiedy nie:** gdy wartość zmienia się bez wdrożenia (cennik, adres serwera). Jej miejsce jest w konfiguracji albo bazie.

Trzy pułapki Javy:

- `final` blokuje przypisanie, a nie zawartość. `static final List` utworzoną przez `new ArrayList<>()` każdy może zmienić. Użyj `List.of(...)`.
- Publiczne `static final int` i `String` kompilator **wkleja do klas klienta**. Po zmianie wartości klient bez ponownej kompilacji nadal widzi starą. Nie dotyczy to `BigDecimal`.
- Nazwa opisuje rolę, a nie wartość: `GROUP_MIN_TICKETS`, nie `TEN`.

<p class="ref">Warsztat: m4/s03</p>

---

## 4.3. Wklejenie zmiennej (Inline Variable)

```java
int number = nextNumber();            // skutek uboczny: każde wywołanie zużywa numer
Instant issuedAt = clock.instant();   // każde wywołanie to inna chwila
double price = basePrice(format);     // typ zmiennej wybiera wersję metody money(double)
String code = screeningCode + "-" + number;
```

- **Po co:** usunąć nazwę, która nic nie wnosi, albo odblokować następny ruch.
- **Uwaga:** zmienna zapamiętuje wynik. Po wklejeniu wyrażenie wykona się tyle razy, ile jest użyć. Dwa bilety dostaną wtedy różne numery, a rezerwacja przesunie się w czasie.
- Jawny typ też bywa potrzebny: wybiera jedną z przeciążonych metod. Tutaj 40 zł zamieniłoby się w 40 groszy.
- **Jak:** wklejaj po jednym użyciu i uruchamiaj test po każdym.

<p class="ref">Warsztat: m4/s05</p>

---

## 4.3. Wklejenie metody (Inline Method)

```java
public BigDecimal total(Ticket ticket) {         // przed: return addFee(price(ticket));
    return price(ticket).add(bookingFee());
}
protected BigDecimal bookingFee() {              // zostaje: wersja internetowa ją nadpisuje
    return new BigDecimal("0.00");
}
```

- **Po co:** usunąć pośrednika, którego nazwa nie mówi nic ponad jego treść.
- **Najbezpieczniej:** prywatna metoda z jednym wywołaniem, której nikt nie nadpisuje.
- **Uwaga:** wklejenie metody nadpisywanej wyłącza nadpisanie, wklejenie `synchronized` usuwa blokadę, a wklejenie metody wywoływanej przez proxy usuwa transakcję albo sprawdzenie uprawnień.
- Metoda o nazwie z dziedziny, np. `qualifiesForGroupDiscount`, zostaje, nawet jeśli ma jedną linię.

<p class="ref">Warsztat: m4/s06</p>

---

## 4.4. Zmiana nazwy (Rename)

- **Po co:** nazwa to najtańsza dokumentacja. Opisuje **rolę** w danym miejscu, a nie typ: `discount` zamiast `d`, `dailyRates` zamiast `list`.
- **Jak:** zaczynaj od zmiennych lokalnych, potem metody prywatne, na końcu to, co publiczne. Zawsze przez IDE, nigdy przez „znajdź i zamień”.

```java
// plik report.properties na serwerze:  report.method=calc2
Method method = SalesReport.class.getMethod(config.getProperty("report.method"), ...);
```

- **Uwaga:** niektóre nazwy żyją poza kodem. Tę metodę wywołuje konfiguracja, a nazwy pól rekordu trafiają do nagłówka CSV. IDE tego nie pokaże.
- Stara nazwa zostaje wtedy jako metoda `@Deprecated`, która woła nową, dopóki ktoś nie zmieni konfiguracji. Sprawdź też JSON, ORM, szablony i logi.

<p class="ref">Warsztat: m4/s01</p>

---

## 4.5. Przeniesienie metody (Move Method)

```java
public record Screening(String title, int format, LocalDateTime start, int hall, List<Integer> freeSeats) {
    public String headline() { ... }                          // dawniej BookingPrinter.screeningLine(Screening)
    public List<Integer> freeSeatsWithout(Integer seat) {     // parametr MUSI zostać Integer
        List<Integer> free = new ArrayList<>(freeSeats);
        free.remove(seat);                                    // int wybrałby remove(indeks)!
        return free;
    }
}
```

- **Po co:** zachowanie trafia do klasy, która ma potrzebne dane. Sygnał to **zazdrość o dane** (Feature Envy): metoda pyta głównie o dane innego obiektu.
- **Jak:** skopiuj metodę do nowej klasy, starą zamień na przekierowanie, przełączaj wywołania po jednym, na końcu usuń przekierowanie.
- **Uwaga:** nie zmieniaj typów „przy okazji”, bo możesz wybrać inną przeciążoną metodę. Metoda, która koordynuje kilka obiektów, może zostać tam, gdzie jest.

<p class="ref">Warsztat: m4/s07</p>

---

## 4.5. Przeniesienie pola (Move Field)

- **Po co:** każda dana ma jednego właściciela. Próg rzędu VIP jest cechą **sali**, a trzymał go każdy **seans**. Dwa seanse w tej samej sali mogły więc podać różne progi.

Kolejność, która nie psuje danych:

1. Ukryj pole za metodą, żeby mieć jedno miejsce odczytu.
2. Dodaj pole u nowego właściciela i przełącz **odczyty**.
3. Przełącz **zapisy**.
4. Usuń stare pole i zamień pytanie o wartość na pytanie o regułę: `hall.isVip(row)`.

- **Uwaga:** nie zostawiaj dwóch zapisywalnych kopii „na chwilę”, bo się rozjadą. Sprawdź kolumny w bazie, serializację i `equals`. Sprawdź też dane: jeśli różnica między seansami była celowa, to nie jest refaktoryzacja.

<p class="ref">Warsztat: m4/s08</p>

---

## 4.6. Wyodrębnienie klasy (Extract Class)

```java
public final class Booking {                       // przed: siedem pól i trzy powody zmiany
    private final String id;
    private final Customer customer;
    private final BigDecimal amount;
    private final Payment payment = new Payment();

    public void pay(String card) { payment.payWith(card, id); }
    public boolean isPaid()      { return payment.isPaid(); }
}
```

- **Po co:** oddzielić spójną grupę danych i reguł, która zmienia się z własnego powodu: dane klienta, płatność.
- **Jak:** utwórz klasę, przenieś pola, a **zaraz potem zachowanie**. Stara klasa zostaje fasadą, więc klienci niczego nie zauważają.
- **Uwaga na klasę-worek:** dane przeniesione, a logika została w starej klasie i sięga po nie getterami. Unikaj też odwołania zwrotnego z nowej klasy do starej, bo powstaje cykl.

<p class="ref">Warsztat: m4/s09 (krok 1 celowo pokazuje zły wynik)</p>

---

## 4.7. Hermetyzacja pola (Encapsulate Field)

```java
r.status = "USED";                         // przed: każdy może wpisać wszystko, nawet na anulowanej rezerwacji

public void checkIn() { moveTo("USED", "PAID"); }     // po: operacje z dziedziny zamiast settera
public void cancel()  { moveTo("CANCELLED", "NEW", "PAID"); }
```

- **Po co:** właściciel kontroluje zmiany, pilnuje reguł i może kiedyś zmienić sposób przechowywania.
- **Jak:** proste metody dostępu, przełączenie klientów, pole `private`, a potem zamiana settera na operacje o nazwach z dziedziny.
- **Uwaga:** dodanie sprawdzania to już **zmiana zachowania**. Dotąd niedozwolone przejście było ignorowane, teraz rzuca wyjątek. Zrób to w osobnym kroku. Setter zostawiony „na wszelki wypadek” pozwala obejść wszystkie reguły.

<p class="ref">Warsztat: m4/s10</p>

---

## 4.8. Hermetyzacja kolekcji (Encapsulate Collection)

```java
public List<Seat> seats() { return List.copyOf(seats); }      // przed: public final List<Seat> seats
public void addSeat(Seat seat) { seats.add(seat); }
public void removeSeat(Seat seat) { seats.remove(seat); }
```

Getter kolekcji może składać trzy różne obietnice:

| Co zwraca getter | Czy klient może zmieniać? | Czy widzi późniejsze zmiany? |
| --- | --- | --- |
| `Collections.unmodifiableList(seats)`, czyli widok | nie | tak |
| `List.copyOf(seats)`, czyli migawka | nie | nie |
| `new ArrayList<>(seats)`, czyli kopia | tak, ale tylko swoją | nie |

- **Po co:** o zawartości decyduje właściciel, a nie przypadkowy klient.
- **Uwaga:** żadna wersja nie chroni wnętrza elementów. `List.copyOf` odrzuca `null`. Zamiana listy na zbiór zmienia traktowanie powtórzeń.

<p class="ref">Warsztat: m4/s11</p>

---

## 4.9. Hermetyzacja warunku (Encapsulate Conditional)

```java
if (b.status().equals("PAID") && now.isBefore(b.screeningStart())                       // przed
        && !(b.promo() != null && b.promo().startsWith("FREE"))) { ... }

if (isRefundable(b, now)) {                                                             // po
    amount = cancelledAtLeast24hBefore(b, now) ? b.tickets() : b.tickets().percent(50);
}
```

- **Po co:** warunek pyta o regułę („czy należy się zwrot?”), a nie o to, jak ją zapisano.
- **Jak:** wydzielaj od najmniejszego fragmentu do całego warunku, nie zmieniając kolejności.
- **Uwaga:** skrócone obliczanie `&&` i `||` jest zachowaniem, więc osłona przed `null` musi iść razem z tym, co osłania. Zamiana `!isAfter` na `isBefore` gubi przypadek „dokładnie 24 godziny”. Nazwa `isX` nie gwarantuje, że metoda nie ma skutków ubocznych.

<p class="ref">Warsztat: m4/s12</p>

---

## 4.10. Nazwane stałe zamiast magicznych liczb (Replace Magic Numbers with Named Constants)

```java
if (t.row() >= 10) { p = p.add(new BigDecimal("10.00")); }              // przed: cztery różne dziesiątki
if (o.tickets().size() >= 10) { tickets = tickets.multiply(new BigDecimal("0.90")); }

if (t.row() >= VIP_FROM_ROW) { p = p.add(VIP_SURCHARGE); }              // po
if (o.tickets().size() >= GROUP_MIN_TICKETS) { tickets = tickets.multiply(GROUP_PRICE_FACTOR); }
```

- **Problemem jest ukryta decyzja**, a nie sama liczba. Rząd VIP, dopłata, wielkość grupy i złotówki za punkt to cztery decyzje, choć każda zapisana jest jako 10.
- Dwie takie same liczby to nie zawsze ta sama wiedza. Jedna stała `TEN` dla wszystkich reguł jest gorsza niż brak stałej.
- Różnica względem punktu 4.2: tam jest *mechanika* wydzielania stałej, tutaj *powód*, żeby to zrobić.
- Gdy stałych robi się kilkanaście, zwykle czekają na własną klasę (cennik) albo typ (format seansu).

<p class="ref">Warsztat: m4/s03</p>

---

## 4. Z małych ruchów powstaje duża zmiana

Typowa droga długiej metody do czytelnego projektu:

1. **Test charakteryzujący** (2.7), żeby wiedzieć, co chronimy.
2. **Zmiana nazw** zmiennych lokalnych (4.4) i **nazwane stałe** (4.10): kod zaczyna mówić językiem problemu.
3. **Wyodrębnienie zmiennych** i **metod** (4.1, 4.2): widać kroki algorytmu.
4. **Wklejenie** tego, co przeszkadza (4.3).
5. **Wyodrębnienie klasy** i **przeniesienie metod** (4.5, 4.6): odpowiedzialności trafiają do właścicieli.
6. **Hermetyzacja** (4.7-4.9): nowe klasy pilnują swoich reguł.

Po każdym punkcie można skończyć i kod jest lepszy niż na początku. To odróżnia refaktoryzację od przepisywania.

---

<!-- _class: part -->
# Część 5. Refaktoryzacje hierarchii klas

Jak przesuwać stan i zachowanie między klasami, nie łamiąc obietnic typów

---

## 5. Dziedziczenie to obietnica, a nie sposób na wspólny kod

- Podklasa obiecuje, że można jej użyć **wszędzie tam, gdzie klient oczekuje klasy bazowej**. Zgodna sygnatura tej obietnicy nie dowodzi.
- Zadaj dwa osobne pytania: czy te klasy mają **ten sam kod**? Czy są **wariantami jednego pojęcia**? Wspólny kod uzasadnia wspólnego pomocnika. Dopiero wspólny kontrakt uzasadnia dziedziczenie.

Przed zmianą hierarchii sprawdź, kto z niej korzysta: podklasy (także w innych repozytoriach), `instanceof` i rzutowania, konfigurację, ORM, wstrzykiwanie zależności, serializację. Samo wyszukanie słowa `extends` nie wystarczy.

Testy uruchamiaj **przez typ bazowy** dla każdego podtypu. Tylko wtedy zobaczysz błędy wyboru metody.

<p class="ref">Warsztat: m5/s14 (konto firmowe, które nie jest kontem lojalnościowym)</p>

---

## 5.1. Przeniesienie metody w górę (Pull Up Method)

```java
return title() + ": " + price();                          // StandardTicket
return String.format("%s: %s", title(), price());         // StudentTicket: inny tekst, to samo zachowanie

public abstract class Ticket {                             // po
    public abstract Money price();
    public final String label() { return title() + ": " + price(); }
}
```

- **Po co:** wspólne zachowanie ma jedno miejsce, a klient może pracować na typie bazowym.
- **Jak:** ujednolić treść metod w podklasach, dodać w bazie to, czego metoda potrzebuje (tu abstrakcyjne `price()`), przenieść jedną wersję i usunąć pozostałe.
- **Uwaga:** porównuj zachowanie, a nie tekst. Dwie identyczne metody mogą obiecywać co innego. Metoda trafia na **najniższy** poziom, na którym jest prawdziwa dla wszystkich potomków.

<p class="ref">Warsztat: m5/s01</p>

---

## 5.1. Przeniesienie pola w górę (Pull Up Field)

- **Po co:** wspólny stan ma jedną deklarację.
- **Kiedy:** pola mają to samo **znaczenie**, typ, sposób ustawiania i moment przypisania. Podobna nazwa nie wystarcza. Numer legitymacji studenckiej zostaje w bilecie studenckim, choć też jest napisem.
- **Jak:** ujednolić nazwę i sposób ustawiania w podklasach, dodać pole `private` i parametr konstruktora w bazie, przekazać wartość przez `super(...)`, usunąć pola z podklas.

**Uwaga na:**

- pole `protected`, które IDE proponuje domyślnie. Lepsze jest `private` z metodą dostępu;
- deklarację pozostawioną w podklasie. Obiekt ma wtedy dwa niezależne pola o tej samej nazwie;
- pola `static`: dwa liczniki mogą się połączyć w jeden.

<p class="ref">Warsztat: m5/s02</p>

---

## 5.2. Przeniesienie w dół (Push Down Method / Field)

```java
@Override
public void upgradeToVip() {                                  // przed: w StudentTicket
    throw new UnsupportedOperationException("bilet ulgowy nie ma dopłaty VIP");
}
public final class StandardTicket extends Ticket {            // po: operacja tylko tam, gdzie ma sens
    private boolean vipUpgraded;
    public void upgradeToVip() { vipUpgraded = true; }
    @Override protected Money surcharge() { return vipUpgraded ? Money.of("10.00") : Money.ZERO; }
}
```

- **Po co:** klasa bazowa obiecuje tylko to, co prawdziwe dla wszystkich. **Sygnały:** `UnsupportedOperationException`, pole puste w części obiektów, wywołanie zawsze poprzedzone `instanceof`.
- **Jak:** przełącz klientów na podtyp, przenieś zachowanie, a na końcu pole.
- **Uwaga:** ruchy w górę i w dół nie są symetryczne. Stary skompilowany klient znajdzie metodę przeniesioną do klasy bazowej, ale nie znajdzie przeniesionej do podklasy.

<p class="ref">Warsztat: m5/s03</p>

---

## 5.3. Wyodrębnienie klasy bazowej (Extract Superclass)

```java
public abstract class HallBooking {                 // seans i wynajem sali to dwa rodzaje rezerwacji sali
    private final String hall;
    private final LocalDateTime start;
    private final int minutes;
    ...
    public final boolean overlaps(HallBooking other) {
        return hall.equals(other.hall) && start.isBefore(other.end()) && other.start.isBefore(end());
    }
}
```

- **Po co:** klasy są wariantami jednego pojęcia, które dotąd nie miało nazwy. Tutaj znikają trzy kopie warunku kolizji.
- **Jak:** utwórz pustą klasę bazową, dołączaj do niej klasy **po jednej**, potem przenoś pola i metody w górę.
- **Uwaga:** nazwa w rodzaju `BaseService` albo `AbstractCommon` zdradza, że łączy je tylko kod. Konstruktory się nie dziedziczą, więc każdy publiczny trzeba świadomie zachować. Nowy poziom widzą ORM i serializacja.

<p class="ref">Warsztat: m5/s04</p>

---

## 5.4. Wyodrębnienie podklasy (Extract Subclass)

```java
// przed: new Screening(title, format, true, "Agnieszka Holland"); dla zwykłego seansu guest == null
public sealed class Screening permits PremiereScreening {
    public static Screening regular(String title, String format) { ... }
    public static Screening premiere(String title, String format, String guest) { ... }
}
public final class PremiereScreening extends Screening {
    private final String guest;
    @Override public Money price() { return super.price().plus(PREMIERE_SURCHARGE); }
}
```

- **Po co:** część obiektów ma dodatkowe dane lub zachowanie. Flaga i pole `null` zamieniają się w typ.
- **Jak:** najpierw ukryj tworzenie za metodami fabrykującymi, potem dodaj podklasę, przenieś w dół zachowanie i stan, a na końcu usuń flagę.
- **Uwaga:** wariant musi być stały przez całe życie obiektu. Jeśli się zmienia, właściwy jest Stan (6.7). Kilka niezależnych cech naraz daje eksplozję podklas i wtedy lepsza jest kompozycja.

<p class="ref">Warsztat: m5/s05</p>

---

## 5.5. Wyodrębnienie interfejsu (Extract Interface)

```java
public interface Priceable {                         // tylko to, czego potrzebuje koszyk
    Money price();
    int vatPercent();
    default Money vatAmount() { ... }                // liczone wyłącznie z operacji interfejsu
}
public final class Cart {
    public void add(Priceable item) { items.add(item); }     // przed: add(Ticket) i add(Snack)
}
```

- **Po co:** nazwać **rolę**, której potrzebuje grupa klientów. Nie jest to kopia wszystkich metod klasy.
- **Jak:** zbierz metody używane przez klienta, utwórz interfejs, dopisz `implements`, przełącz klientów po jednym.
- **Uwaga:** `implements` wymusza sygnatury, a nie zachowanie. Wszystkie implementacje powinny przejść ten sam test kontraktowy. Metoda `default` musi być poprawna dla każdej z nich. W bibliotece zmiana typu parametru łamie stare skompilowane programy, więc zostaw tam starą wersję metody.

<p class="ref">Warsztat: m5/s06</p>

---

## 5.6. Spłaszczenie hierarchii (Collapse Hierarchy)

```java
public ImaxHall(String name, int rows, int seatsPerRow) {           // przed: cała „treść” podklasy
    super(name, rows, seatsPerRow, rows - 1);
}
public static Hall imax(String name, int rows, int seatsPerRow) {   // po: nazwana fabryka w Hall
    return new Hall(name, rows, seatsPerRow, rows - 1);
}
```

- **Po co:** usunąć poziom, który niczego już nie wnosi. **Sygnały:** podklasa bez stanu i zachowania, metody wołające tylko `super`, jeden potomek.
- **Jak:** usuń puste nadpisania, przenieś jedyną prawdziwą różnicę (tu regułę VIP) do fabryki, przełącz klientów, skasuj klasę.
- **Uwaga:** pusta klasa bywa znacznikiem używanym przez konfigurację, `instanceof` albo kontener zależności. Sprawdź to, zanim ją usuniesz. W bibliotece zostaw ją na jedno wydanie jako przestarzałą.

<p class="ref">Warsztat: m5/s07</p>

---

## 5.7. Kompozycja zamiast dziedziczenia (Replace Inheritance with Composition)

```java
public class SeatSelection extends LinkedHashSet<String> {     // przed: dziedziczenie dla wygody
    @Override public boolean addAll(Collection<? extends String> seats) {
        clicks += seats.size();
        return super.addAll(seats);       // wewnątrz woła nasze add(), więc kliknięcia liczą się dwa razy
    }
}
public final class SeatSelection {                             // po: zbiór jest szczegółem
    private final Set<String> seats = new LinkedHashSet<>();
    public boolean add(String seat) { clicks++; return seats.add(seat); }
}
```

- **Po co:** klasa chce *używać* innej, a nie *być* jej rodzajem. Dziedzicząc, dostaje wszystkie publiczne metody, także te, które psują jej reguły (np. `clear()`).
- **Jak:** dodaj pole z dawną klasą bazową, przekazuj mu tylko potrzebne operacje, usuń `extends`.

<p class="ref">Warsztat: m5/s08</p>

---

## 5.7. Kompozycja: co się przy tym zmienia

- Obiekt przestaje być `Set`. Kod, który przekazywał go jako zbiór, się nie skompiluje. W publicznym API to zmiana łamiąca, a nie zgodny zamiennik.
- Znikają odziedziczone `equals`, `hashCode` i operacje, których świadomie nie wystawiliśmy.
- `synchronized` na nowej klasie blokuje inny obiekt niż dotąd.
- Metoda, która zwraca wewnętrzny obiekt, wypuszcza go na zewnątrz i pozwala ominąć reguły.

**Kiedy zostać przy dziedziczeniu:** gdy podklasa naprawdę jest rodzajem klasy bazowej, kontrakt jest stabilny, a baza została zaprojektowana do rozszerzania.

Wspólny kod najlepiej przenieść do współpracownika (`PointsLedger`), a wspólną rolę opisać interfejsem (`PointsHolder`).

<p class="ref">Warsztat: m5/s14</p>

---

## 5. Pułapki języka: kto wybiera metodę i kiedy

| Mechanizm | Kto wybiera | Skutek po przeniesieniu kodu |
| --- | --- | --- |
| nadpisanie (override) | program, według prawdziwej klasy obiektu | działa zgodnie z intuicją |
| przeciążenie (overload) | kompilator, według typu zmiennej | ten sam kod może wybrać inną metodę |
| pole o tej samej nazwie | kompilator, według typu zmiennej | obiekt ma dwa niezależne pola |
| metoda `static` | kompilator | wygląda na nadpisanie, ale nim nie jest |

- Przykład: po wydzieleniu klasy bazowej `price(StudentTicket)` przestaje być wybierane dla listy typu `List<Ticket>` i student płaci pełną cenę. Testy na konkretnym typie tego nie wykryją.
- Zasada: zachowanie zależne od rodzaju obiektu zapisuj jako metodę nadpisywaną i zawsze dodawaj `@Override`.

<p class="ref">Warsztat: m5/s09, m5/s10</p>

---

## 5. Pułapki języka: konstruktor i zamknięta hierarchia

```java
public Ticket(String seat) {
    this.seat = seat;
    this.label = describe();       // VipTicket.describe() czyta pole, którego jeszcze nie przypisano
}
```

- **Konstruktor nie może wołać metod, które podklasa nadpisuje.** Podklasa nie ustawiła jeszcze swoich pól, więc etykieta na zawsze zawiera `null`. Wartość licz na żądanie.
- **Hierarchia `sealed`** wylicza dozwolone podtypy. `switch` bez `default` pozwala wtedy kompilatorowi znaleźć nieobsłużony przypadek. Gałąź `default` tę kontrolę wyłącza.
- Przy typach generycznych kompilator dodaje ukryte metody pomocnicze (ang. bridge). Kod, który szuka metod przez refleksję, musi je pominąć.

<p class="ref">Warsztat: m5/s11, m5/s12, m5/s13</p>

---

## 5. Hierarchia bywa formatem danych i publicznym API

| Warstwa zgodności | Pytanie | Co ją łamie |
| --- | --- | --- |
| zachowanie | czy wyniki i skutki są takie same? | przypadkowe nadpisanie |
| źródłowa | czy kod klienta się kompiluje? | usunięcie metody lub typu |
| binarna | czy stary skompilowany klient działa? | zmiana typu parametru, przeniesienie w dół |
| refleksja i adnotacje | czy framework znajdzie metodę? | przeniesienie do innej klasy |
| zapisane dane | czy odczytamy stary plik? | przeniesienie pola między poziomami |

- Pełne zbudowanie projektu sprawdza tylko zgodność **źródłową**. Dla biblioteki potrzebny jest test ze starym skompilowanym klientem albo narzędzie w rodzaju japicmp.
- Serializacja Javy zapisuje pola osobno dla każdego poziomu klas. Przeniesienie pola w górę sprawia, że stary plik odczyta się **bez błędu, ale z pustą wartością**.

<p class="ref">Warsztat: m5/s15, m5/s16</p>

---

<!-- _class: part -->
# Część 6. Refaktoryzacje do wzorców projektowych

Szesnaście kierunków, do których może doprowadzić kod, gdy uzasadnia to rzeczywista zmienność

---

## 6. Czym jest wzorzec projektowy

- Wzorzec to nazwane, sprawdzone rozwiązanie powtarzającego się problemu projektowego w określonym kontekście. Opis wzorca obejmuje problem, okoliczności, które na niego wpływają, rozwiązanie i **konsekwencje**.
- Wzorzec nie jest gotowym kodem do skopiowania. Ta sama idea może przyjąć postać hierarchii klas, typu wyliczeniowego (`enum`), rekordu albo zwykłego wyrażenia lambda.
- Klasyczny katalog **Bandy Czworga** (ang. Gang of Four, GoF: Gamma, Helm, Johnson, Vlissides, 1994) opisuje 23 wzorce i dzieli je na **konstrukcyjne** (jak tworzyć obiekty), **strukturalne** (jak składać obiekty) i **operacyjne** (jak rozdzielać odpowiedzialność i współpracę).
- Największą wartością wzorców jest wspólne słownictwo: zdanie „to jest Dekorator” mówi zespołowi więcej niż opis pięciu klas.

---

## 6. Najpierw rodzaj zmienności, potem wzorzec

| Pytanie o kod | Typowy kierunek | Punkt |
| --- | --- | --- |
| Czy klient wybiera jeden z kilku algorytmów? | Strategia | 6.1 |
| Czy zachowanie wynika z trwałego rodzaju obiektu? | polimorfizm | 6.2 |
| Czy zachowanie zależy od stanu, który się zmienia? | Stan | 6.7 |
| Czy żądanie trzeba nazwać, zapisać lub cofnąć? | Polecenie | 6.11 |
| Czy dodatek otacza rdzeń o tym samym kontrakcie? | Dekorator | 6.6 |
| Czy chodzi tylko o utworzenie właściwego obiektu? | Fabryka | 6.5 |

Ten sam `switch` może oznaczać każdy z tych problemów. Rozstrzyga pytanie, **kto zmienia wariant i kiedy**, oraz to, czy zbiór wariantów jest otwarty, czy zamknięty.

<p class="ref">Warsztat: m6/s20 (jedna tabela cen, dwie różne struktury docelowe)</p>

---

## 6. Bezpieczna droga do wzorca

1. **Nazwij problem** i zachowanie, które chronisz: wynik, błędy, skutki.
2. **Dodaj testy** dla każdej gałęzi, wartości nieznanej, `null` i awarii.
3. **Wprowadź najmniejszy kontrakt**, który na początku woła stary kod. Pierwszy commit jest mały i łatwy do wycofania.
4. **Przenoś po jednej gałęzi** i uruchamiaj testy po każdym ruchu.
5. **Usuń stary kod**, gdy przełączono wszystkich klientów.

Przy wprowadzaniu wzorca łatwo niechcący zmienić **moment wyboru** wariantu, **kolejność** skutków, **typ i chwilę** zgłoszenia błędu albo **format** zapisanych danych. Nowe warianty, wielu odbiorców czy praca w tle to już rozszerzenia, które zatwierdza się osobno.

---

## 6. Kiedy wzorzec się nie opłaca

| Sytuacja | Lepszy ruch |
| --- | --- |
| dwa stabilne warianty w jednym miejscu | czytelny `switch` lub `if` |
| wariant „na przyszłość”, bez konkretnego wymagania | poczekaj na drugi rzeczywisty przypadek |
| jeden klient i jedna implementacja | konkretna klasa; interfejs można dodać później |
| problemem są nazwy lub długość metody | zmiana nazwy, wyodrębnienie metody |
| zespół nie zna wzorca, a kod jest krytyczny | prostsza struktura i dobry test |
| wariant wygasa (umowy festiwalowe się kończą) | usuń wariant, a razem z nim wzorzec |

<p class="ref">Warsztat: m3/s14 (wzorzec jako decyzja odwracalna)</p>

---

## 6.1. Strategia (Replace Conditional Logic with Strategy): sygnał w kodzie

```java
if (program.equals("PREMIERE")) {
    discount = Money.ZERO;
} else if (program.equals("STUDENT_WEEK") && ticketType.equals("S")) {
    discount = base.percent(50);
} else if (program.equals("STANDARD") || program.equals("STUDENT_WEEK")) {
    int percent = switch (ticketType) { case "N" -> 0; case "S" -> 25; ... };
    discount = base.percent(percent);
} else {
    throw new IllegalArgumentException("unknown program: " + program);
}
```

- `TicketPricer` wybiera sposób liczenia zniżki na podstawie nazwy programu ustawionego w kinie. W tej samej metodzie znajduje się też sprawdzanie poprawności ceny.
- Program zniżek wynika z konfiguracji kina, a nie z klasy żadnego obiektu. Zmienia się rzadko, ale każda zmiana wymaga dziś edycji łańcucha `if`. To klasyczny kandydat na Strategię (Strategy): wymienny algorytm wybierany z zewnątrz.

<p class="ref">Warsztat: m6/s01</p>

---

## 6.1. Strategia: kroki i wynik

```java
@FunctionalInterface
public interface DiscountPolicy { Money discount(Money base, String ticketType); }

public final class TicketPricer {
    private final DiscountPolicy policy;                 // wybrana raz, w konstruktorze
    public Money price(Money base, String ticketType) {
        if (base.compareTo(Money.ZERO) < 0) throw new IllegalArgumentException(...);
        return base.minus(policy.discount(base, ticketType));
    }
}
// PriceBoard: new TicketPricer(DiscountPrograms.forName(request.program()))
```

- Kroki: interfejs i strategia przejściowa (wyrażenie lambda wywołujące stary łańcuch `if`) → przeniesienie każdej gałęzi do osobnej klasy → wybór programu w jednym miejscu (`DiscountPrograms`).
- Sprawdzanie ceny zostaje w klasie, która korzysta ze strategii (`TicketPricer`), a same strategie nie mają stanu. Nowy program to nowa klasa (albo wyrażenie lambda) i jeden wpis w `DiscountPrograms`.
- Uwaga: wybór strategii w konstruktorze **utrwala decyzję** na cały czas życia obiektu i zmienia kolejność zgłaszania błędów. Taką zmianę trzeba zatwierdzić.

---

## 6.2. Polimorfizm zamiast instrukcji warunkowej (Replace Conditional with Polymorphism)

```java
// przed: pole value oznacza raz długość filmu w minutach, a raz liczbę filmów
return switch (kind) {
    case REGULAR -> 20 + value;
    case PREMIERE -> 30 + value;
    case MARATHON -> value * 120 + (value - 1) * 15;
};
// po: zamknięta hierarchia rekordów z nazwanymi danymi
public record MarathonScreening(String title, int films) implements Screening {
    public int durationMinutes() { return films * 120 + (films - 1) * 15; }
}
```

- Ta refaktoryzacja (ang. Replace Conditional with Polymorphism) pasuje, gdy pole sterujące opisuje **trwały rodzaj** obiektu. Jeśli rodzaj zmienia się w czasie, właściwy jest Stan; jeśli algorytm wybiera klient, Strategia.
- Zaczynamy od znalezienia wszystkich miejsc, w których obiekty są tworzone i odczytywane z zapisu. Zostaje jeden `switch` w `fromRow`, czyli tam, gdzie jest miejsce na wiedzę o tworzeniu obiektów.

<p class="ref">Warsztat: m6/s02</p>

---

## 6.3. Klasa zamiast kodu typu (Replace Type Code with Class)

```java
public enum Format {                              // przed: int 1, 2, 3 w trzech instrukcjach switch
    TWO_D("2D", "25.00", false), THREE_D("3D", "32.00", true), IMAX("IMAX", "40.00", false);
    public String label() { ... }
    public Money basePrice() { ... }
    public boolean requiresGlasses() { ... }
}
Format format = FormatCodes.fromCode(Integer.parseInt(parts[1].trim()));   // tuż po odczycie
```

- Format seansu był zwykłą liczbą `int` z pliku CSV, a wiedza o kodach była rozproszona po trzech metodach (etykieta, cena, okulary). Nowy typ (ang. Replace Type Code with Class) przejmuje całą tę wiedzę.
- W zapisie do pliku zostaje stabilny kod liczbowy, który przelicza konwerter `FormatCodes`, a nigdy `ordinal()` ani `toString()`. Format pliku CSV się nie zmienia.
- Typ wyliczeniowy wystarcza dla małego, zamkniętego zbioru wartości. Klasa jest lepsza, gdy pojawiają się nazwy zastępcze, kody z innych systemów albo własne reguły tworzenia.

<p class="ref">Warsztat: m6/s03</p>

---

## 6.4. Budowniczy dla struktury złożonej (Encapsulate Composite with Builder)

```java
// przed: ręczne new i add, węzły można zmieniać
Hall hall2 = new Hall("Sala 2");
if (weekend) hall2.add(new Screening("Kraina Lodu", LocalTime.of(10, 0)));
hall2.add(new Screening("Amator", LocalTime.of(17, 30)));
day.add(hall2);

// po: wcięcia kodu odpowiadają poziomom drzewa
return ScheduleBuilder.day(date)
        .hall("Sala 1", hall -> hall.screening("Diuna", 18, 0).screening("Diuna", 21, 0))
        .hall("Sala 2", hall -> { ... })
        .build();
```

- Budowniczy (ang. Builder) ukrywa budowę drzewa (dzień → sala → seans) za interfejsem, w którym opisujemy, **co** ma powstać, a nie **jak** to zbudować (ang. Encapsulate Composite with Builder). Gotowego drzewa nie można już zmienić.

<p class="ref">Warsztat: m6/s06</p>

---

## 6.4. Budowniczy: kiedy i na co uważać

- Budowniczy jest uzasadniony, gdy budowa jest wieloetapowa i ma **własne reguły**, np. kolejność elementów, zasady dla pustej grupy, unikalność nazw. Dla rekordu z trzema wymaganymi polami konstruktor jest czytelniejszy.
- Moment sprawdzania danych jest częścią kontraktu: sprawdzanie w każdym kroku szybko zgłasza błąd, a sprawdzanie w `build()` widzi całość. Od tego wyboru zależy, kiedy pojawi się wyjątek.
- Budowniczy jest jednorazowy: każde wywołanie po `build()` rzuca wyjątek, a gotowy obiekt nie współdzieli wewnętrznej listy z budowniczym.
- Wymóg unikalnych nazw sal to nowa reguła, której wcześniej nie było. Dla błędnych danych zachowanie się więc zmienia i trzeba to zatwierdzić.

---

## 6.5. Ukrycie klas za Fabryką (Encapsulate Classes with Factory)

```java
// przed: klient zna klasy konkretne i regułę wyboru
tickets.add(row >= 10 ? new VipTicket(title, base, row) : new StandardTicket(title, base, row));

// po: klient zna tylko Ticket i Tickets
public final class Tickets {
    public static Ticket forSeat(String title, Money base, int row) {
        return row >= 10 ? new VipTicket(title, base, row) : new StandardTicket(title, base, row);
    }
}
record VipTicket(String title, Money base, int row) implements Ticket { ... }   // bez public
```

- Fabryka staje się jedynym publicznym sposobem tworzenia biletów, a klasy konkretne tracą modyfikator `public` (ang. Encapsulate Classes with Factory). Nowy rodzaj biletu nie wymaga zmian u żadnego klienta.
- Kroki: przekierowuj tworzenie do fabryki po jednym miejscu → przenieś regułę wyboru → na końcu ogranicz widoczność klas.

<p class="ref">Warsztat: m6/s04</p>

---

## 6.5. Wyodrębnienie klasy fabryki (Extract Factory Class)

```java
public final class ReservationFactory {             // wie, JAK powstaje rezerwacja
    public Reservation create(String channel, String email, List<String> seats) {
        sequence++;                                 // numer pobierany przed sprawdzeniem kanału
        String id = "R" + sequence;
        if (!channel.equals("ONLINE") && !channel.equals("BOX_OFFICE")) throw ...;
        Money fee = channel.equals("ONLINE") ? Money.of("2.00").times(seats.size()) : Money.ZERO;
        ...
    }
}
public ReservationService(ReservationFactory factory) { ... }   // wie, KIEDY wolno ją utworzyć
```

- `ReservationService` pilnował zajętości miejsc, ale też budował rezerwacje (numer, opłata internetowa, termin ważności), i to w dwóch kopiach kodu. Tworzenie przenosimy najpierw do metody, potem do osobnej klasy (ang. Extract Factory Class), a fabrykę przekazujemy przez konstruktor.
- Kolejność efektów przy tworzeniu jest częścią kontraktu: przy błędnym kanale numer rezerwacji przepada. Refaktoryzacja to zachowuje; naprawa byłaby osobną zmianą.
- Różnica: ukrycie klas za fabryką chroni klasy konkretne przed klientami, a wyodrębnienie klasy fabryki zabiera tworzenie z klasy, która ma inną odpowiedzialność.

<p class="ref">Warsztat: m6/s05</p>

---

## 6.5. Fabryka jako strażnik spójności

- Fabryka skupia w jednym miejscu wiedzę o tworzeniu obiektów: sprawdzanie danych, wybór klasy, współdzielone instancje, odczyt konfiguracji. Klient nie może utworzyć niespójnego obiektu z pominięciem tych reguł.
- Zanim ukryjesz konstruktory, znajdź miejsca tworzenia niewidoczne dla kompilatora: refleksję, kontener wstrzykiwania zależności, odczyt obiektów z plików i sieci. W bibliotece publicznej potrzebny jest okres przejściowy z adnotacją `@Deprecated`.
- Fabryka jest zwykłą zależnością przekazywaną przez konstruktor. Nie powinna zamienić się w globalny rejestr usług.
- Fabryka to nie to samo co korzeń kompozycji: fabryka tworzy obiekty na żądanie w trakcie działania programu, a korzeń kompozycji składa graf obiektów raz, przy starcie.

---

## 6.6. Dekorator dla dodatków (Move Embellishment to Decorator)

```java
// przed: flagi w rdzeniu i te same warunki w price() oraz description()
return title + " " + format + (vip ? " +VIP" : "") + (glasses ? " +okulary 3D" : "") + ...;

// po: każdy dodatek to obiekt o tym samym kontrakcie co bilet
public record Insurance(PricedTicket inner) implements PricedTicket {
    public Money price() { return inner.price().plus(Money.of("4.00")); }
    public String description() { return inner.description() + " +ubezpieczenie"; }
}
// TicketAssembler: if (order.vip()) ticket = new VipSeat(ticket); ...
```

- Każdy opcjonalny dodatek do biletu (miejsce VIP, okulary 3D, ubezpieczenie) przenosimy do osobnego obiektu, który ma **ten sam kontrakt** co bilet i przekazuje wywołania opakowanemu obiektowi (ang. Move Embellishment to Decorator).
- Kroki: wąski interfejs `PricedTicket` → pierwszy dekorator (ubezpieczenie) → kolejne dodatki → rdzeń bez flag.

<p class="ref">Warsztat: m6/s07</p>

---

## 6.6. Dekorator: na co uważać

- **Kolejność opakowywania jest częścią zachowania.** Opis biletu kończy się na „+ubezpieczenie”, bo ubezpieczenie jest warstwą zewnętrzną. Dlatego cały łańcuch składamy w jednym miejscu (`TicketAssembler`).
- Dekorator nie jest przezroczysty dla `instanceof`, `getClass()`, porównania tożsamości i `equals`. Kod, który sprawdzał, czy to bilet VIP, potrzebuje teraz osobnej metody.
- Błąd w samym dekoratorze (np. w dodatku, który zapisuje dziennik zdarzeń) może zasłonić błąd rdzenia. Trzeba jawnie ustalić, który wyjątek dostaje klient.
- Dekorator, który niczego nie dodaje, jest zbędną warstwą i należy go usunąć.

---

## 6.7. Stan (Replace State-Altering Conditionals with State): sygnał i tabela przejść

```java
public void cancel() {
    if (status == Status.NEW) {
        status = Status.CANCELLED;
        effects.add("seats released");
    } else if (status == Status.PAID) {
        status = Status.CANCELLED;
        effects.add("refund");
        effects.add("seats released");
    } else {
        throw new IllegalStateException("cannot cancel in " + status);
    }
}
```

- `Reservation` w każdej operacji (`pay`, `use`, `expire`, `cancel`) sprawdza i zmienia pole `status`. Reguły przejść są rozproszone po wielu metodach.
- Zanim powstanie pierwsza klasa stanu, zapisujemy w teście **tabelę przejść**: stan × operacja → nowy stan i efekty albo wyjątek. Ta tabela jest specyfikacją całej refaktoryzacji do wzorca Stan (State).

---

## 6.7. Stan: wynik

```java
private ReservationState state = NewState.INSTANCE;
public void cancel() { state.cancel(this); }                // rezerwacja tylko deleguje

private sealed interface ReservationState permits NewState, PaidState, ClosedState {
    default void cancel(Reservation r) { throw invalid("cancel"); }   // domyślnie: błąd
}
private enum PaidState implements ReservationState {
    INSTANCE;
    public void cancel(Reservation r) {
        r.moveTo(ClosedState.CANCELLED); r.record("refund"); r.record("seats released");
    }
}
```

- Tabelę przejść można odczytać bezpośrednio z kodu stanów. Niedozwolona operacja domyślnie rzuca wyjątek; pusta metoda po cichu zmieniłaby zachowanie.
- Obiekty stanów to stałe typu wyliczeniowego bez własnych pól, a dane rezerwacji zostają w klasie `Reservation`. Kolejność „obciążenie karty, zmiana stanu, zapis efektu” pozostaje taka sama jak przed zmianą.

<p class="ref">Warsztat: m6/s08</p>

---

## 6.7. Stan czy Strategia?

Oba wzorce wyglądają tak samo: obiekt przekazuje pracę innemu obiektowi. Różnią się odpowiedzią na dwa pytania.

| | Strategia | Stan |
| --- | --- | --- |
| kto wybiera wariant | klient albo konfiguracja | sam obiekt, w wyniku swoich operacji |
| kiedy się zmienia | zwykle raz, przy tworzeniu | wielokrotnie w ciągu życia obiektu |
| czy warianty się znają | nie | tak, stan wskazuje następny stan |
| przykład z kina | program zniżek | cykl życia rezerwacji |

- Uwaga na awarie: to, czy najpierw obciążamy kartę, czy najpierw zmieniamy stan, jest częścią zachowania. Refaktoryzacja zachowuje tę kolejność.
- Przy dwóch stanach i jednej operacji zwykły `switch` bywa czytelniejszy.

---

## 6.8. Obserwator (Replace Hard-coded Notifications with Observer)

```java
// przed: usługa płatności zna wszystkich odbiorców
mailer.send(payment.email(), "Potwierdzenie platnosci " + ...);
sms.send(payment.phone(), "Oplacono " + payment.reservationId());
loyalty.addPoints(payment.email(), payment.amount().amount().intValue() / 10);

// po: usługa publikuje zdarzenie, odbiorców rejestruje korzeń kompozycji
for (Registration registration : listeners) {
    registration.listener().onPaid(event);
}
service.subscribe(new MailConfirmation(mailer));
service.subscribe(new SmsConfirmation(sms));
```

- Obserwator (ang. Observer) odwraca zależność: nadawca zna tylko interfejs odbiorcy (`PaymentListener`), a konkretnych odbiorców rejestruje się z zewnątrz (ang. Replace Hard-coded Notifications with Observer).
- `PaymentService` nie importuje już klas `Mailer`, `SmsGateway` ani `LoyaltyProgram`.

<p class="ref">Warsztat: m6/s09</p>

---

## 6.8. Obserwator: zasady powiadamiania muszą być jawne

- **Kolejność i wątek:** odbiorcy są wywoływani w kolejności rejestracji, w tym samym wątku, tak samo jak wcześniej wywołania zapisane na sztywno.
- **Błędy:** awaria wysyłki SMS przerywa naliczanie punktów, dokładnie tak jak przed zmianą. Kontynuowanie pracy po błędzie odbiorcy byłoby nową decyzją, a nie refaktoryzacją.
- **Wyrejestrowanie:** `subscribe` zwraca uchwyt, który usuwa dokładnie tę jedną rejestrację, a ponowne użycie uchwytu niczego nie psuje. Odbiorca, którego nikt nie wyrejestruje, może niepotrzebnie zatrzymywać obiekty w pamięci.
- Dodanie nowych odbiorców to **rozszerzenie** zachowania. Pierwszy krok zachowuje dokładnie te same efekty co wcześniej.

---

## 6.9. Kompozyt zamiast ukrytego drzewa (Replace Implicit Tree with Composite)

```java
// przed: drzewo ukryte w konwencji, pierwszy element listy to nazwa zestawu
List.of("Zestaw Duo", "Popcorn L=18.00",
        List.of("Napoje", "Cola 0.5=9.00", "Cola 0.5=9.00"), "Nachos=14.00")

// po: jawny liść (Product) i węzeł (Combo) o wspólnym kontrakcie
public sealed interface MenuItem permits Product, Combo {
    Money price();
    void render(int depth, StringBuilder text);
}
public record Combo(String name, List<MenuItem> items) implements MenuItem {
    public Money price() { /* suma price() wszystkich items */ }
}
// stary format tłumaczy konwerter: MenuMapper.fromNested(combo).render(0, text)
```

- Klasa `BarMenu` wielokrotnie używała `instanceof` i rzutowań, żeby odczytać zagnieżdżone listy. Obok budujemy jawny Kompozyt (ang. Composite: `Product`, `Combo`) i konwerter, który tłumaczy stary format (ang. Replace Implicit Tree with Composite).
- Operacje (`price`, `render`) przenosimy po jednej, a stara i nowa postać danych istnieją obok siebie. Konwerter zgłasza błąd dla danych, których nie da się wiernie odwzorować.

<p class="ref">Warsztat: m6/s10</p>

---

## 6.9. Kompozyt przezroczysty czy bezpieczny

```java
// Kompozyt przezroczysty: add() jest we wspólnym MenuComponent, więc liść musi go „obsłużyć”
public void add(MenuComponent child) {                    // w klasie Product
    throw new UnsupportedOperationException("cannot add to " + name());
}
```

- W wariancie **przezroczystym** metoda `add()` jest we wspólnym interfejsie. Wywołanie `add` na produkcie się kompiluje, ale kończy się błędem dopiero w czasie działania.
- W wariancie **bezpiecznym** zarządzanie elementami podrzędnymi jest tylko w węźle (`Combo`). Błąd wychodzi już przy kompilacji, ale klient musi wiedzieć, czy ma do czynienia z węzłem.
- Gdy drzewo powstaje raz i potem się nie zmienia, dylemat znika: niezmienne rekordy w ogóle nie potrzebują metody `add`.
- Rzutowanie `(Combo)` w kodzie klienta oznacza powrót do problemu, który Kompozyt miał rozwiązać.

<p class="ref">Warsztat: m6/s11</p>

---

## 6.10. Adapter (Unify Interfaces with Adapter)

```java
public interface PaymentGateway {                      // język kina: Money, wynik zamiast wyjątku
    PaymentResult pay(String reservationId, Money amount);
}
public final class RestPayAdapter implements PaymentGateway {
    public PaymentResult pay(String reservationId, Money amount) {
        try {
            return PaymentResult.accepted(rest.charge(
                    new ChargeRequest(amount.amount(), "PLN", reservationId)).transactionId());
        } catch (RestPayException exception) {
            return PaymentResult.declined(exception.code());
        }
    }
}
```

- Metoda `CheckoutService.pay` mówiła dwoma językami: dla starej bramki składała XML z kwotą w groszach, a dla nowej wywoływała usługę REST z kwotą w złotych i przechwytywała wyjątek odmowy.
- Każda bramka dostaje adapter do jednego interfejsu, wygodnego dla kina (ang. Unify Interfaces with Adapter). Usługa zna tylko `PaymentGateway`, a trzeci dostawca to nowy adapter i jeden wpis w mapie.

<p class="ref">Warsztat: m6/s14</p>

---

## 6.10. Co adapter naprawdę musi przetłumaczyć

- Podobna sygnatura nie oznacza podobnego kontraktu. Adapter tłumaczy **jednostki** (grosze i złote), strefy czasowe, precyzję i kodowanie znaków.
- Tłumaczy też znaczenie `null` i pustej wartości oraz **sposób zgłaszania błędów**: wyjątek odmowy jednej bramki staje się zwykłym wynikiem „odmowa” (`declined`).
- Adapter nie powinien udawać, że oba systemy działają identycznie. Jeśli obca bramka nie chroni przed podwójnym wykonaniem tej samej operacji, adapter tego nie zapewni.
- Jeśli różnica sprowadza się do nazwy metody, wystarczy zmiana nazwy, a adapter byłby zbędną warstwą.

---

## 6.11. Polecenie (Replace Conditional Dispatcher with Command)

```java
// przed: if (command.equals("SELL")) { ... } else if (command.equals("REFUND")) { ... }
ConsoleCommand command = commands.get(parts[0].toUpperCase(Locale.ROOT));
if (command == null) {
    return "Nieznana komenda: " + parts[0];
}
return command.execute(parts.length > 1 ? parts[1] : "", till);
```

- Metoda `CashierConsole.handle` była łańcuchem `if` sprawdzającym nazwę polecenia, z pełną logiką w każdej gałęzi. Każda gałąź staje się obiektem polecenia (wzorzec Polecenie, ang. Command), a wybór gałęzi zamienia się w wyszukanie w mapie.
- Mapa może zastąpić warunki tylko wtedy, gdy klucze się nie nakładają i zachowane zostaje ujednolicanie wielkości liter (`sell` działa jak `SELL`). Przy nakładających się warunkach lepiej sprawdza się Łańcuch zobowiązań.
- Sam wzorzec Polecenie nie zapewnia kolejki, ponawiania ani cofania. Cofanie wymaga osobnego mechanizmu, który odwraca skutki operacji.

<p class="ref">Warsztat: m6/s15</p>

---

## 6.12. Metoda szablonowa (Apply Template Method)

```java
public abstract class SalesReport {
    public final String render(List<Sale> sales) {   // stała kolejność kroków
        // sortowanie, header(), row() dla każdej sprzedaży z sumą, footer()
    }
    protected abstract String header();
    protected abstract String row(Sale sale);
    protected abstract String footer(int tickets, Money total);
}
```

- Raporty CSV i HTML miały ten sam szkielet (sortowanie, nagłówek, wiersze, suma, stopka), ale w każdej klasie zapisany nieco inaczej.
- Kroki refaktoryzacji (ang. Form Template Method): wydziel różnice do metod `header`, `row` i `footer` → doprowadź `render` do identycznej postaci w obu klasach → przenieś ją do nadklasy jako metodę `final`. Metody nadpisywane przez podklasy nazywamy **punktami zaczepienia**.
- Metoda szablonowa (Template Method) sprawdza się, gdy kolejność kroków jest stała, a warianty różnią się tylko **jednym** rodzajem szczegółów.

<p class="ref">Warsztat: m6/s16</p>

---

## 6.12. Metoda szablonowa czy Strategia?

- **Metoda szablonowa** używa dziedziczenia: klasa bazowa ustala kolejność, podklasy uzupełniają kroki. Wybór następuje przy tworzeniu obiektu i potem się nie zmienia.
- **Strategia** używa kompozycji: zmienny krok jest osobnym obiektem. Można go wymienić i przetestować niezależnie.
- Gdy punkty zaczepienia opisują dwie niezależne osie, na przykład okres i format raportu, dziedziczenie mnoży klasy (2 × 2, potem 3 × 3). Wtedy lepsza jest kompozycja.
- Uwaga: nie wywołuj punktu zaczepienia z konstruktora klasy bazowej. Każda nowa metoda abstrakcyjna psuje istniejące podklasy.

---

## 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite)

- **Zastąpienie rozróżnienia „jeden lub wiele” Kompozytem** (ang. Replace One/Many Distinctions with Composite): zamiast metod `refund(ticket)` i `refundAll(tickets)`, w których ta sama reguła jest zapisana dwa razy, powstaje jedna metoda `refund(Refundable, now)`. `Refundable` ma dwie implementacje: pojedynczy bilet (`SingleTicket`) i grupę (`TicketGroup`), która sama też jest `Refundable`.
- Przy tej zmianie nie wolno zmienić kolejności przetwarzania, wyniku dla pustej grupy ani liczby efektów naliczanych raz na wywołanie. Potrącenie 3.00 zł jest nadal naliczane raz na cały zwrot, a nie za każdy bilet.
- **Wyodrębnienie Kompozytu** (ang. Extract Composite): klasy `Marathon` i `ShortsBlock` powielają listę elementów, metodę `add` i sumowanie minut. Wspólne części przenosimy do nadklasy `CompositeProgramItem`.
- Podobne pętle mogą znaczyć co innego: tylko maraton dolicza przerwy, więc `minutes()` zostaje w podklasach. Porównujemy kontrakty, a nie wygląd kodu.

<p class="ref">Warsztat: m6/s12, m6/s13</p>

---

## 6.14. Ograniczenie liczby instancji (Limit Instantiation with Singleton)

```java
// przed: new PriceList().basePrice(format), czyli parsowanie taryfy przy każdej wycenie
public enum PriceList implements Tariff { INSTANCE; ... }     // jedna instancja
public TicketDesk() { this(PriceList.INSTANCE); }             // domyślnie globalna instancja
public TicketDesk(Tariff tariff) { ... }                       // test podaje własny cennik
```

- `TicketDesk` przy każdej wycenie tworzył nowy obiekt `PriceList` i od nowa parsował taryfę, choć cennik się nie zmienia.
- Ograniczenie liczby instancji do jednej (ang. Limit Instantiation with Singleton) to **decyzja o cyklu życia** obiektu. Jest bezpieczne tylko wtedy, gdy obiekt jest niezmienny, a jego instancje są sobie równoważne. Najpierw mierzymy, ile kosztuje tworzenie.
- Typ wyliczeniowy gwarantuje bezpieczne udostępnienie instancji wielu wątkom, ale oznacza jedną instancję na `ClassLoader`, a nie na całą JVM. Na końcu ukrywamy cennik za interfejsem `Tariff`, żeby testy nie zależały od stanu globalnego.

<p class="ref">Warsztat: m6/s17</p>

---

## 6.14. Usunięcie Singletona (Inline Singleton)

```java
// przed: ukryta zależność od stanu globalnego
Money price = PriceList.getInstance().basePrice(format);

// po: jawna zależność; o „jednej instancji” decyduje korzeń kompozycji
public TicketDesk(Tariff tariff) { this.tariff = Objects.requireNonNull(tariff, "tariff"); }
```

- Kroki (ang. Inline Singleton): parametr konstruktora (na początku z domyślną wartością `getInstance()`) → przełączanie klientów po jednym → tworzenie instancji w korzeniu kompozycji → usunięcie `getInstance()`.
- Jeśli test musi zerować singleton między przypadkami, to znak, że stan globalny uzależnia testy od siebie.
- Jeśli singleton był modyfikowalny, a staje się niezmienną wartością, to jest to **zmiana kontraktu**: przełączanie ustawień w trakcie działania przestaje działać. Ustal, czy ktoś z tego korzystał.

<p class="ref">Warsztat: m6/s17 (krok 3: przekazanie zależności zamiast dostępu globalnego)</p>

---

## 6.15. Parametr zbierający (Move Accumulation to Collecting Parameter)

```java
// przed: każda metoda zwraca fragment tekstu z własnym separatorem
warnings += checkEmail(draft.email());
warnings += checkSeats(draft.seats());
return warnings.isEmpty() ? "OK" : warnings.substring(0, warnings.length() - 2);

// po: metody dopisują ostrzeżenia do przekazanego obiektu Warnings
Warnings warnings = new Warnings();
checkEmail(draft.email(), warnings);
checkSeats(draft.seats(), warnings);
return warnings.summary();
```

- Metody nie zwracają już fragmentów do sklejenia, tylko dopisują wyniki do przekazanego obiektu (ang. Move Accumulation to Collecting Parameter). Separator i format wyniku są teraz w jednym miejscu.
- Właścicielem obiektu zbierającego wyniki jest kod wywołujący. Trzeba ustalić, czy metoda go czyści, czy tylko dopisuje, i co w nim zostaje, gdy w połowie pracy zostanie zgłoszony wyjątek.

<p class="ref">Warsztat: m6/s18</p>

---

## 6.15. Odwiedzający (Visitor) i macierz zmian

```java
// przed: łańcuch instanceof w każdej operacji, błąd dopiero w czasie działania
if (item instanceof TicketItem ticket) return vatOf(ticket.price(), 8);
else if (item instanceof SnackItem snack) return vatOf(snack.price(), 23);
else if (item instanceof VoucherItem) return Money.ZERO;
throw new IllegalArgumentException("unknown item: " + item);
```

| Co zmienia się częściej | Naturalny kierunek |
| --- | --- |
| nowe operacje, stały zestaw rodzajów elementów | Odwiedzający |
| nowe rodzaje elementów, stały zestaw operacji | metody polimorficzne w elementach |
| jedno proste zbieranie wyników | parametr zbierający |

- `ReceiptPrinter` (paragon z biletami, przekąskami i bonami) ma trzy takie operacje: wiersz paragonu, kwotę i VAT. Odwiedzający (ang. Visitor) przenosi każdą z nich do osobnej klasy, a element sam wybiera właściwą metodę w `accept(visitor)`. Dodanie operacji jest tanie, ale nowy rodzaj elementu wymaga zmian we wszystkich klasach odwiedzających.

---

## 6.15. Odwiedzający albo hierarchia `sealed` i `switch`

```java
public sealed interface OrderItem permits TicketItem, SnackItem, VoucherItem { }

Money vat(OrderItem item) {
    return switch (item) {                         // bez default: kompilator pilnuje kompletności
        case TicketItem ticket -> vatOf(ticket.price(), 8);
        case SnackItem snack -> vatOf(snack.price(), 23);
        case VoucherItem voucher -> Money.ZERO;
    };
}
```

- We współczesnej Javie `switch` obejmujący wszystkie podtypy zamkniętej (`sealed`) hierarchii daje tę samą kontrolę kompilatora co Odwiedzający, bez podwójnego wywołania metod.
- Nieobsłużona pozycja oznacza błąd kompilacji, a nie awarię przy kasie. Klasyczny Odwiedzający ma sens, gdy hierarchii nie da się zamknąć.

<p class="ref">Warsztat: m6/s19</p>

---

## 6. Kiedy wzorzec jest nadmiarem

**Usunięcie** wzorca jest tak samo uprawnioną refaktoryzacją jak jego **wprowadzenie**. Typowe sygnały, że wzorzec jest zbędny:

- interfejs, który od dawna ma jedną implementację i powtarza metody jednej klasy,
- fabryka, która wywołuje tylko jeden konstruktor, albo konfiguracja trudniejsza niż zwykłe `new`,
- implementacje, których metody w większości rzucają `UnsupportedOperationException`,
- nowy wariant nadal wymaga zmian w wielu centralnych miejscach, więc wzorzec niczego nie uprościł,
- pośrednik, który tylko przekazuje wywołania,
- globalna instancja (Singleton), która ukrywa zależność i sprawia, że testy wpływają na siebie nawzajem.

---

## 6. Mapa decyzji (1/2)

| Sytuacja w kodzie | Rozważ | Uważaj na |
| --- | --- | --- |
| wymienny algorytm wybierany przez klienta | Strategię (6.1) | moment wyboru, stan strategii |
| trwały rodzaj obiektu | polimorfizm (6.2) | tworzenie obiektów, zapis i odczyt |
| surowy kod liczbowy lub napis | klasę albo enum (6.3) | stabilny format danych |
| wieloetapowa budowa drzewa | Budowniczego (6.4) | moment sprawdzania danych |
| wiedza o tworzeniu w wielu miejscach | Fabrykę (6.5) | globalny rejestr |
| opcjonalny dodatek wokół rdzenia | Dekorator (6.6) | kolejność, tożsamość, wyjątki |
| zachowanie zależne od stanu i przejść | Stan (6.7) | tabelę przejść, kolejność skutków |
| zmienny zestaw odbiorców zdarzenia | Obserwatora (6.8) | kolejność, błędy odbiorców |

---

## 6. Mapa decyzji (2/2)

| Sytuacja w kodzie | Rozważ | Uważaj na |
| --- | --- | --- |
| drzewo ukryte w konwencji | Kompozyt (6.9) | cykle, wierne odwzorowanie danych |
| niezgodne interfejsy zewnętrzne | Adapter (6.10) | pozorną zgodność działania |
| rozdzielanie żądań po nazwie | Polecenie (6.11) | nakładające się warunki |
| stała kolejność, jeden zmienny krok | Metodę szablonową (6.12) | kruche punkty zaczepienia |
| osobny kod dla jednego i wielu | Kompozyt (6.13) | skutki naliczane raz na grupę |
| naprawdę jedna, niezmienna instancja | Singleton (6.14) | stan globalny w testach |
| proste zbieranie wyników | parametr zbierający (6.15) | częściowy wynik po błędzie |
| wiele operacji na stałych typach | Odwiedzającego albo `sealed` (6.15) | koszt nowego rodzaju |
| powtórzona obsługa dzieci | wyodrębnienie Kompozytu (6.16) | różnice ukryte w podobnych pętlach |

---

<!-- _class: part -->
# Część 7. Zaawansowane refaktoryzacje

Trzynaście technik dla kodu, w którym proste ruchy już nie wystarczają

---

## 7. Trudniejszy kod wymaga mniejszych kroków

- Zaawansowana refaktoryzacja nie oznacza większych skoków. Ruchy są **mniejsze**, a obserwacja zachowania dokładniejsza.
- Przed każdą z trzynastu technik zapisz, co klient może zauważyć: wynik, typ i moment wyjątku, stan po błędzie, liczbę i kolejność skutków (slajd 2.1).
- Stare i nowe API mogą przez jakiś czas istnieć obok siebie. Klientów przełączaj po jednym i od razu ustal, kiedy stara wersja zniknie.

Trzy pozornie niewinne „porządki”, które zmieniają kontrakt:

- nowe sprawdzanie danych przesuwa moment błędu,
- `List.copyOf` zamiast własnej pętli rzuca inny wyjątek dla `null`,
- zamiana warunków miejscami zmienia, który błąd klient zobaczy pierwszy.

---

## 7.1. Rozerwanie zależności (Break Dependencies)

| Krok w scenie | Co się zmienia |
| --- | --- |
| 1 | baza przychodzi przez konstruktor jako interfejs z dwiema metodami |
| 2 | moment jej otwarcia zostaje taki jak dawniej (dostawca zamiast obiektu) |
| 3 | zegar systemowy zastępuje `Clock` |
| 4 | statyczną wysyłkę maila zastępuje interfejs z jedną metodą |

- **Po co:** uruchomić i sprawdzić kod, który sam tworzy bazę, czyta zegar i wysyła maile. Teorię szwów opisuje punkt 2.8.
- **Jak:** po jednej zależności. Konstruktor domyślny składa dokładnie to, co dotąd.
- **Uwaga:** tworzenie zależności raz w konstruktorze zamiast przy każdym wywołaniu zmienia jej czas życia, a czasem także transakcję i moment błędu. Interfejs ma mieć tylko te metody, których kod używa.

<p class="ref">Warsztat: m7/s01</p>

---

## 7.2. Obiekt metody (Extract Method Object)

```java
public Quote quote(GroupOrder order) {                  // publiczne API bez zmian
    return new GroupQuoteCalculation(order).calculate();
}
final class GroupQuoteCalculation {
    private Money tickets = Money.ZERO;                 // zmienne lokalne stały się polami
    private int count;
    Quote calculate() {
        readConditions(); addTickets(); addVipSeats(); applyGroupDiscount();
        Money fees = bookingFees();
        return new Quote(tickets, fees, tickets.plus(fees), loyaltyPoints());
    }
}
```

- **Po co:** rozciąć metodę, w której osiem zmiennych lokalnych zależy od siebie i zwykłe wyodrębnienie metody się nie udaje.
- **Jak:** skopiuj całą metodę do nowej klasy **bez upraszczania**, deleguj, porównaj wyniki, a dopiero potem dziel.
- **Uwaga:** obiekt powstaje na każde wywołanie. Trzymany w polu usługi zacznie mieszać dane klientów. Kolejność kroków staje się ważna.

<p class="ref">Warsztat: m7/s02</p>

---

## 7.3. Podział odpowiedzialności (Break Responsibilities)

```java
public String book(BookingRequest request) {
    Optional<String> error = validator.firstError(request);      // obsługa klienta
    if (error.isPresent()) { return error.get(); }
    Pricing pricing = pricer.price(request);                     // finanse
    notifier.bookingConfirmed(request, pricing);                 // marketing
    return "OK " + pricing.total();
}
```

- **Po co:** jedna metoda miała trzy powody zmiany, każdy z innego działu kina. Teraz każdy ma swoją klasę, a ta metoda pokazuje tylko kolejność.
- **Jak:** wydzielaj po jednej odpowiedzialności. Stara klasa zostaje fasadą, więc klienci nic nie zauważają.
- **Uwaga:** każdy stan ma dokładnie jednego właściciela. Nie zmieniaj kolejności skutków. Sprawdź, czy podział nie rozciął transakcji.

<p class="ref">Warsztat: m7/s03</p>

---

## 7.4. Usunięcie powtórzeń (Remove Duplication)

```java
BigDecimal discount = sum.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);     // kasa
tickets.multiply(BigDecimal.TEN).divide(new BigDecimal("100"), 2, RoundingMode.HALF_EVEN);        // sklep
```

- **Po co:** reguła „od 10 biletów 10% rabatu” ma mieć jednego właściciela (`GroupDiscount`).
- **Jak:** opisz testami obie wersje osobno, ujednolić zapis, żeby zobaczyć różnice, **podejmij decyzję** o każdej z nich, wydziel regułę i przełączaj po jednym miejscu.
- Tutaj ujednolicenie odsłoniło inne zaokrąglanie: dla kwoty 231.25 kasa odejmowała 23.13, a sklep 23.12. Czy to celowe? Odpowiada biznes, a zmiana idzie w osobnym commicie.
- **Uwaga:** wspólna metoda z flagą „żeby nic nie zmieniać” utrwala przypadkową różnicę. Najpierw upewnij się, że to ta sama wiedza (punkt 3.1).

<p class="ref">Warsztat: m7/s04</p>

---

## 7.5. Podział długiej metody (Break Method)

```java
public String build(List<Screening> screenings) {
    List<Screening> validated = validateAndCopy(screenings);
    List<Screening> ordered = order(validated);
    return render(ordered);
}
```

- **Po co:** metoda opowiada o algorytmie na **jednym poziomie szczegółowości**. Liczba linii jest sprawą drugorzędną.
- **Jak:** to seria zwykłych wyodrębnień metody (4.1). Zacznij od fragmentu, który ma najmniej danych wejściowych i jeden wynik.
- **Kiedy coś więcej:** gdy etapy potrzebują różnych modeli danych, użyj podziału na fazy (Split Phase). Gdy przeszkadzają splecione zmienne, użyj obiektu metody (7.2).
- **Uwaga:** kopiuj dosłownie. Zastąpienie własnej pętli przez `List.copyOf` zmieni typ wyjątku dla `null`, a sortowanie oryginału zamiast kopii zmieni listę klienta.

<p class="ref">Warsztat: m7/s05</p>

---

## 7.6. Obiekt parametrów (Introduce Parameter Object)

```java
public BigDecimal ticketPrice(String screeningId, LocalDate date, int hall, String format)      // przed

public record ScreeningSlot(String screeningId, LocalDate date, int hall, String format) {      // po
    public ScreeningSlot { if (hall < 1 || hall > 8) throw new IllegalArgumentException(...); }
    public String label() { return screeningId + " " + date + " sala " + hall + " (" + format + ")"; }
}
```

- **Po co:** parametry, które zawsze chodzą razem, są pojęciem bez nazwy. Typ „termin seansu” zapobiega pomyleniu kolejności i przyciąga pasujące zachowanie.
- **Jak:** rekord bez sprawdzania, nowa metoda obok starej, przełączenie klientów, przeniesienie zachowania, a na końcu sprawdzanie danych.
- **Uwaga:** sprawdzanie w konstruktorze **przesuwa moment błędu**, więc jest osobnym krokiem. Worek o nazwie `Parameters` z flagami niczego nie nazywa. Pola publicznego rekordu są częścią API.

<p class="ref">Warsztat: m7/s06</p>

---

## 7.7. Spłaszczenie „strzałki” (Remove Arrowhead Antipattern)

```java
public String book(BookingAttempt attempt) {
    String result = decide(attempt);                             // najpierw decyzja bez skutków
    audit.add(attempt.email() + " -> " + result);                // wpis dla KAŻDEJ ścieżki
    return result;
}
private String decide(BookingAttempt attempt) {
    if (!attempt.screeningFound()) { return "NO_SCREENING"; }    // dawniej pięć poziomów if/else
    if (!attempt.salesOpen())      { return "SALES_CLOSED"; }
    ...
    return "BOOKED";
}
```

- **Po co:** główna ścieżka nie leży już na dnie zagnieżdżenia. Przypadki kończące pracę wychodzą od razu (ang. guard clauses).
- **Jak:** odwróć najbardziej zewnętrzny warunek, usuń `else`, uruchom test i powtórz.
- **Uwaga:** kolejność warunków decyduje, który błąd zobaczy klient. Zaprzeczeniem `<=` jest `>`, a nie `>=`. Wczesny `return` może ominąć zapis na końcu metody, dlatego najpierw wydzielamy decyzję.

<p class="ref">Warsztat: m7/s07</p>

---

## 7.8. Kontrole kontraktu (Introduce Design by Contract Checks)

```java
public boolean reserve(int seats) {
    Contracts.require(seats > 0, "seats must be positive");            // warunek wstępny
    if (seats > remaining) { return false; }                           // poprawna odpowiedź, nie błąd
    int previous = remaining;
    checkInvariant(previous - seats);                                  // niezmiennik: 0..pojemność
    remaining = previous - seats;
    Contracts.ensure(remaining == previous - seats, "...");            // warunek końcowy
    return true;
}
```

- **Warunek wstępny** to obowiązek klienta, **końcowy** to obietnica operacji, a **niezmiennik** jest prawdziwy zawsze między operacjami.
- **Po co:** `reserve(-2)` po cichu dodawało miejsca. Teraz błąd wychodzi u sprawcy, a nie miesiąc później w raporcie.
- **Uwaga:** to **zmiana zachowania** dla błędnych danych. Sprawdzaj przed pierwszą zmianą stanu. `assert` jest w Javie domyślnie wyłączony, więc nie chroni publicznego API.

<p class="ref">Warsztat: m7/s08</p>

---

## 7.9. Usunięcie podwójnego zaprzeczenia (Remove Double Negative)

```java
if (!customer.notVip()) { return true; }                 // przed
if (!voucher.isNotExpired(today)) { return false; }

if (customer.vip()) { return true; }                     // po
if (voucher.isExpired(today)) { return false; }
```

- **Po co:** warunek czyta się wprost, bez odwracania w głowie.
- **Jak:** dodaj pozytywną metodę, która zaprzecza starej, przełączaj użycia po jednym, a na końcu odwróć zależność i usuń starą nazwę.
- **Uwaga:** nowa nazwa musi być **dokładnym** przeciwieństwem, także na granicy dat. `Boolean` o wartości `null` ma trzy stany i trzeba ustalić, co znaczy brak wartości. Sama zmiana nazwy pola bez odwrócenia wartości skompiluje się i odwróci sens. Nazwy w bazie i JSON wymagają osobnej migracji.

<p class="ref">Warsztat: m7/s09</p>

---

## 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes)

- **God Class** ma niską spójność, wiele powodów zmiany i jest węzłem, przez który wszystko przechodzi. Sama liczba linii o tym nie świadczy.
- **Jak:** kampanią małych wycinków, a nie przepisaniem. `CinemaManager` (300 linii) rozbieramy w czterech krokach:

| Krok | Co wychodzi | Co zostaje takie samo |
| --- | --- | --- |
| 1 | `PricingService`: cennik | kolejność działań na liczbach |
| 2 | `NotificationService`: maile i SMS-y | kolejność wiadomości |
| 3 | `Booking` i `BookingRepository` zamiast `Object[]` | wspólna baza |
| 4 | `ReportService`: raport i rozliczenia | format tekstu |

- Stara klasa zostaje fasadą o niezmienionym API, a wynik wzorcowy pilnuje całości.
- **Uwaga:** zaczynaj tam, gdzie i tak będzie zmiana, i przerwij, gdy dalsze kroki przestaną się opłacać.

<p class="ref">Warsztat: m7/s13; ciąg dalszy na poziomie systemu: m9/s06</p>

---

## 7.11. Koniec z flagami w parametrach (Remove Boolean Method Parameters)

```java
tickets.book(title, format, seats, true, false);                         // przed: co znaczy true?
tickets.bookOnline(title, format, seats, Glasses.RENTED);                // po
tickets.bookAtBoxOffice(title, format, seats, customerGlasses);
```

- **Po co:** wywołanie mówi, o co chodzi, bez zaglądania do sygnatury.
- **Jak:** dodaj metody o jasnych nazwach albo typ wyliczeniowy, przełączaj klientów po jednym, starą metodę oznacz `@Deprecated` i usuń na końcu.
- **Uwaga:** nie każdy `boolean` to flaga sterująca. Pole z formularza („ma własne okulary”) jest zwykłą daną. Przy trzech flagach nie twórz ośmiu metod, tylko zastanów się, czy klasa nie ma zbyt wielu zadań.

<p class="ref">Warsztat: m7/s10</p>

---

## 7.12. Usunięcie pośrednika (Remove Middle Man)

```java
public int freeSeats(String id) {          // CinemaFacade: prawie wszystko deleguje 1:1...
    try {
        return catalog.freeSeats(id);
    } catch (NoSuchElementException e) {
        return 0;                          // ...ale tu po cichu zamienia błąd na wynik
    }
}
```

- Zanim usuniesz pośrednika (ang. Remove Middle Man), sprawdź, czy nie robi czegoś więcej: kontroli uprawnień, transakcji, pomiarów, ponawiania, tłumaczenia błędów. Fasada modułu albo szew dla testów bywają cenne.
- Tutaj fasada dla nieznanego seansu zwraca 0 wolnych miejsc. To zachowanie przenosimy do jedynego klienta, który go potrzebuje (`SeatBadge`), potem po kolei przełączamy klientów na katalog i usuwamy fasadę.
- Dziwne zachowanie jest teraz widoczne i czeka na osobną decyzję.

<p class="ref">Warsztat: m7/s11</p>

---

## 7.13. Natychmiastowy zwrot wyniku (Return ASAP)

```java
while (!found && index < seats.size()) { ... result = seat.label(); found = true; ... }      // przed

for (int index = 0; index < seats.size(); index++) {                                         // po
    Seat seat = seats.get(index);
    inspected++;                                                     // licznik zostaje przed return
    if (seat.row() >= minRow && !seat.taken()) {
        return Optional.of(seat.label());
    }
}
return Optional.empty();
```

- **Po co:** wynik wraca tam, gdzie jest już znany. Znikają flagi i zmienne, które trzeba śledzić do końca metody.
- **Jak:** zamień przypisanie ostatecznego wyniku na `return`, potem usuń flagę i zmienną.
- **Uwaga:** `return` nie może ominąć wymaganej pracy (licznik, log, zwolnienie blokady). `return` wewnątrz `try` i tak uruchomi `finally`. Zamiana na strumień „przy okazji” zmienia sposób czytania listy.

<p class="ref">Warsztat: m7/s12</p>

---

## 7. Którą technikę wybrać?

| Co utrudnia pracę | Zacznij od |
| --- | --- |
| kodu nie da się uruchomić w teście | 7.1 rozerwanie zależności |
| długa metoda, niezależne kroki | 7.5 podział metody |
| długa metoda, splecione zmienne | 7.2 obiekt metody |
| głębokie zagnieżdżenie | 7.7 spłaszczenie, 7.13 szybki zwrot |
| klasa zmieniana przez wiele działów | 7.3 podział odpowiedzialności, 7.10 kampania |
| ta sama reguła w kilku miejscach | 7.4 usunięcie powtórzeń |
| nieczytelne wywołania | 7.6 obiekt parametrów, 7.11 koniec z flagami |
| warunki, które trzeba odwracać w głowie | 7.9 usunięcie zaprzeczeń |
| błędne dane psują stan po cichu | 7.8 kontrole kontraktu |
| warstwa, która niczego nie wnosi | 7.12 usunięcie pośrednika |

---

<!-- _class: part -->
# Część 8. Strategie i dobre praktyki

Jak prowadzić duże zmiany w działającym systemie i w zespole

---

## 8.1. Stopniowa zmiana kontra przepisanie systemu

- Kryteria wyboru są w punkcie 1.7. Tutaj odpowiadamy na pytanie, **jak** przeprowadzić dużą zmianę małymi krokami.
- Domyślnie wybieraj pracę przyrostową: ukryte reguły wychodzą na jaw wcześnie, każdy krok przynosi wartość, a kierunek można zmienić, zanim skończy się budżet.

| Technika | Gdzie działa | Kiedy ją wybrać |
| --- | --- | --- |
| gałąź w kodzie (Branch by Abstraction) | wewnątrz aplikacji | wymiana komponentu, biblioteki, algorytmu |
| figowiec dusiciel (Strangler Fig) | na granicy systemu | przejmowanie funkcji starego systemu po kolei |
| weryfikacja w cieniu (Parallel Run) | obok starego kodu | nowe obliczenie musi dawać ten sam wynik |
| rozszerz i zwęź (Expand and Contract) | w danych i kontraktach | zmiana formatu bez zatrzymania systemu |

Długo żyjąca gałąź w Git nie jest jedną z tych technik. Im dłużej żyje, tym droższe jest scalenie.

---

## 8.1. Gałąź w kodzie (Branch by Abstraction)

```java
public BookingService(PricingMode mode) {
    this(switch (mode) {
        case LEGACY -> new LegacyTicketPricing();      // stary cennik za nowym kontraktem
        case MODERN -> new ModernTicketPricing();      // nowa implementacja obok
    });
}
```

1. Wydziel stary kod do osobnej klasy, bez poprawiania.
2. Postaw przed nim kontrakt `TicketPricing` w języku, którego chcesz używać (`Money`, a nie `double`).
3. Dopisz nową implementację i przełącznik, domyślnie ustawiony na starą.
4. Przełącz, obserwuj, a potem **usuń starą wersję i przełącznik**.

- Kroki 1 i 2 to refaktoryzacja, 3 i 4 to już migracja. Każdy trafia od razu do głównej gałęzi.
- Przełącznik bez właściciela i terminu usunięcia sam staje się nowym legacy.

<p class="ref">Warsztat: m8/s01</p>

---

## 8.1. Figowiec dusiciel (Strangler Fig)

```java
public final class CinemaFacade implements CinemaApi {
    public String book(...)   { return bookings.book(...); }        // przejęte przez nowy moduł
    public String report()    { return legacy.report(); }           // nadal stary system
    public Map<String, String> routes() { return Map.of("book", "new", "report", "legacy"); }
}
```

- Nazwa pochodzi od rośliny, która oplata stare drzewo, aż zajmie jego miejsce. Fasada na granicy systemu przejmuje operacje **jedna po drugiej**, a stary kod znika, gdy nic już go nie używa.
- Fasada tylko kieruje ruch. Gdy zaczyna zawierać reguły biznesowe, powstaje trzeci system.
- W okresie przejściowym obie strony zapisują te same dane, więc ich format jest wspólnym kontraktem.

<p class="ref">Warsztat: m8/s02</p>

---

## 8.1. Weryfikacja w cieniu (Parallel Run)

```java
Money result = legacy.price(query);              // klient dostaje wynik starej wersji
report.record(verify(query, result));            // nowa liczy w cieniu, jej awaria jest izolowana
return result;
```

- Nowa wersja liczy na prawdziwych żądaniach, a rozbieżności trafiają do raportu. W CineLegacy raport wykazał złą kolejność rabatów, zanim zobaczył ją klient.
- Zgodność nie dowodzi poprawności: obie wersje mogą mieć ten sam błąd. Cień kosztuje też czas odpowiedzi, więc potrzebuje limitów.
- **Nie wolno tak uruchamiać kodu ze skutkami.** Klient dostałby dwa maile i dwa obciążenia karty. Rozwiązanie: oddziel decyzję od wykonania. Nowa wersja zwraca **plan skutków jako dane**, porównujemy plany, a wykonujemy tylko jeden.

<p class="ref">Warsztat: m8/s03, m8/s04</p>

---

## 8.2. Zasada harcerza (Boy Scout Rule)

- Kod, który i tak zmieniasz, zostaw w nieco **lepszym stanie**, niż go zastałeś. To wskazówka, a nie zgoda na przebudowę modułu.
- **Mieści się:** lepsza nazwa, wyodrębnienie metody, usunięcie lokalnego powtórzenia w kodzie, którego dotyczy zadanie.
- **Nie mieści się:** zmiana publicznego API, reguły biznesowej, formatu danych, aktualizacja bibliotek, sprzątanie cudzego modułu.

Nadużycie wygląda niewinnie: „skoro już tu jestem, posortuję miejsca na bilecie”. Wydruk się zmienia, a w historii widnieje tylko „porządki”.

Sposób pracy: zielone testy, jeden mały ruch, test, przegląd różnicy. Gdy zakres rośnie, zapisz resztę jako osobne zadanie.

<p class="ref">Warsztat: m8/s05</p>

---

## 8.3. Uzgodnij zmianę, zanim ją zaczniesz

Przed większą refaktoryzacją zespół powinien znać odpowiedzi:

- Jaki problem usuwamy i po czym poznamy, że się udało?
- Które zachowania chronimy, a co świadomie zostaje poza zakresem?
- Jakie są kolejne kroki i kto jest właścicielem zmienianych obszarów?
- Jak wdrożymy, jak sprawdzimy i jak wycofamy zmianę?
- Kiedy znikną elementy przejściowe?

Forma zależy od skali: do małej zmiany wystarczy opis w zgłoszeniu zmiany, migracja dotycząca kilku zespołów wymaga krótkiej propozycji i zapisanej decyzji. Praca w parze świetnie odkrywa ukryte reguły, ale nie zastępuje testów.

---

## 8.3. Małe zestawy zmian: jedna intencja

| Commit | Intencja | Dowód |
| --- | --- | --- |
| 1 | wyodrębnienie reguł zniżek do metody | test równoważności bez zmian |
| 2 | metoda dostaje datę w parametrze | test równoważności bez zmian |
| 3 | nowa reguła „tani wtorek” | zmieniło się dokładnie 12 przypadków, wszystkie we wtorek |

- Recenzent sprawdza w każdym kroku jedną rzecz. Wspólny commit „porządki i tani wtorek” wymagałby sprawdzenia wszystkiego naraz.
- **Nie łącz:** refaktoryzacji z nową funkcją, formatowania z logiką, zmiany automatycznej z ręczną, zmiany schematu bazy z przełączeniem odczytu.
- Liczba linii to słaba miara. Automatyczna zmiana nazwy w stu plikach to nadal jedna intencja.

<p class="ref">Warsztat: m8/s06</p>

---

## 8.3. Przegląd kodu (Code Review) przy refaktoryzacji

Opis zmiany odpowiada na pięć pytań: **dlaczego**, **co** (i czego nie), **jakie zachowanie zostaje**, **jakie są dowody**, **jak wdrożyć i wycofać**.

Na co patrzy recenzent:

1. Czy testy opisują chronione zachowanie i czy powstały przed zmianą?
2. Czy w „refaktoryzacji” nie ukryła się zmiana zachowania: kolejność, wyjątek, zaokrąglenie?
3. Czy nowa granica ma sens: nazwa, kierunek zależności, właściciel danych?
4. Czy wiadomo, kiedy zniknie kod przejściowy?

Komentarz dotyczy kodu i ryzyka, a nie osoby: co widzę, jaki może być skutek, co proponuję. Zaznacz, czy uwaga blokuje zmianę, czy jest sugestią. Spór o kierunek rozwiąż w rozmowie, a wniosek zapisz.

---

## 8.4. Dokumentowanie zmian: właściwa treść we właściwym miejscu

| Gdzie | Co zapisać | Czego tam nie pisać |
| --- | --- | --- |
| nazwa i kod | co kod robi | historii zmian |
| komentarz | nieoczywisty powód, wymaganie prawne | opisu tego, co widać w kodzie |
| test | przykład zachowania i granice | sposobu implementacji |
| commit | jeden krok i jego powód | listy zmienionych plików |
| opis zgłoszenia zmiany | cel, zakres, dowody, wycofanie | samego „testy przeszły” |
| zapis decyzji (ADR) | decyzja o trwałych skutkach i jej alternatywy | każdej zmiany nazwy |
| instrukcja operacyjna | jak wdrożyć, sprawdzić i przywrócić | uzasadnień projektowych |

---

## 8.4. Zapis decyzji (ADR) i dokumentacja, która nie kłamie

- **ADR** (ang. Architecture Decision Record) to krótki zapis decyzji o trwałych skutkach: kontekst, rozważane możliwości, wybór i konsekwencje. Przyjętego zapisu się nie edytuje. Gdy zmieniasz zdanie, piszesz nowy i oznaczasz stary jako zastąpiony.
- Regułę z ADR warto zamienić w test. Dokument wyjaśnia, **dlaczego** cennik nie może wysyłać maili, a test sprawdza, **czy** nadal tego nie robi.
- **Dokumentacja historyczna** (ADR) opisuje moment decyzji. **Dokumentacja żywa** (opis tras, diagram) opisuje stan obecny, więc powinna powstawać z kodu albo być z nim porównywana w teście. Ręcznie pisany plik z opisem tras w CineLegacy rozjechał się z kodem i nikt tego nie zauważył.

<p class="ref">Warsztat: m8/s07, m8/s13</p>

---

## 8.5. Każde narzędzie dowodzi czegoś innego

| Narzędzie | Co daje | Czego nie zauważy |
| --- | --- | --- |
| refaktoryzacja w IDE | zmianę zgodną z modelem symboli | nazw w konfiguracji i u zewnętrznych klientów |
| kompilator z ostrzeżeniami | błędy typów, surowe typy, przestarzałe wywołania | błędnej reguły biznesowej |
| linter (Checkstyle, ESLint) | jednolity styl | błędów logiki |
| analiza statyczna (SpotBugs, SonarQube) | znane wzorce błędów | intencji autora; bywają fałszywe alarmy |
| testy | zgodność w sprawdzonych przypadkach | przypadków, których nie ma |
| codemod (np. OpenRewrite) | tę samą zmianę w setkach miejsc | skutków dla domeny |

Żadne z nich nie wystarcza samo. Bezpieczeństwo daje połączenie kilku niezależnych sygnałów.

<p class="ref">Warsztat: m8/s09 (codemod: od wyrażenia regularnego do analizy typów)</p>

---

## 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka

- **Bramka jakości** to automatyczne sprawdzenie, które zatrzymuje budowanie, gdy kod łamie regułę, np. ostrzeżenia traktowane jak błędy (`-Xlint:all -Werror`).
- Włączona z dnia na dzień w dużym systemie zablokuje zespół na tygodnie. Dlatego:

1. Zapisz **stan bazowy**: wszystkie obecne naruszenia.
2. Blokuj tylko **nowe**.
3. Stopniowo zmniejszaj listę. Poziom może się tylko poprawiać, jak w zapadce.

- Wyjątki muszą być wąskie i uzasadnione. `@SuppressWarnings("all")` na klasie wyłącza bramkę.
- Bramka, która zgłasza fałszywe alarmy albo nie ma właściciela, szybko zostanie wyłączona. Formatowanie całego repozytorium zrób osobnym commitem.

<p class="ref">Warsztat: m8/s08 (kompilator), m8/s10 (minimalna bramka jako kod)</p>

---

## 8.6. Ryzyko zależy od zmiany i od miejsca

Ta sama zmiana nazwy jest błahostką w narzędziu wewnętrznym i dużym ryzykiem w autoryzacji płatności. Zabezpieczenie musi pasować do sposobu, w jaki coś może się zepsuć.

| Co może pójść źle | Co przed tym chroni |
| --- | --- |
| nie znamy wszystkich zachowań | testy charakteryzujące, weryfikacja w cieniu |
| błąd dotknie wszystkich klientów | wdrożenie etapowe, mała grupa na początek |
| nowa wersja zawiedzie | wyłącznik awaryjny, limit czasu, powrót do starej |
| dane w nowym formacie | rozszerz i zwęź, kopia, próba wycofania |
| nikt nie zauważy problemu | pomiary sprzed zmiany, alerty |
| kod przejściowy zostanie na zawsze | właściciel, termin i warunek usunięcia |

Flaga w konfiguracji nie cofnie danych zapisanych w nowym formacie.

---

## 8.6. Wdrożenie etapowe to jawna polityka

```java
public record RolloutPolicy(int percent, Set<String> allowList, boolean killSwitch) {
    public boolean allows(String email) {
        if (killSwitch) { return false; }                                   // wyłącznik jest pierwszy
        return allowList.contains(normalize(email)) || bucket(email) < percent;
    }
}
```

- Podział musi być **stabilny**: ten sam klient zawsze trafia na tę samą ścieżkę. Losowanie przy każdym żądaniu przerzucałoby go tam i z powrotem.
- **Przed** startem ustal: kto wchodzi pierwszy, jakie liczby śledzimy, przy jakich wartościach idziemy dalej, a przy jakich się wycofujemy i kto o tym decyduje. Progów nie dopasowujemy do wyników.
- Zbyt mała próbka znaczy „jeszcze nie wiemy”, a nie „działa”.

<p class="ref">Warsztat: m8/s11</p>

---

## 8.6. Zmiana danych: rozszerz i zwęź (Expand and Contract)

| Krok | Zapis | Odczyt | Czy można wycofać wydanie? |
| --- | --- | --- | --- |
| start | stary format | stary | tak |
| 1. rozszerz | stary **i** nowy | stary | tak |
| 2. przełącz odczyt | stary i nowy | nowy, a gdy go brak, stary | tak |
| 3. uzupełnij stare wiersze | stary i nowy | nowy | tak |
| 4. zwęź | tylko nowy | nowy | **już nie** |

- Stara wersja programu musi umieć przeczytać dane zapisane przez nową, dopóki chcemy mieć drogę powrotu.
- Ostatni krok wykonujemy dopiero po okresie obserwacji. Migracja kończy się wtedy, gdy znikną stary kod, flagi i adaptery, a nie wtedy, gdy ruszy nowa wersja.

<p class="ref">Warsztat: m8/s12</p>

---

<!-- _class: part -->
# Część 9. Od monolitu spaghetti do modułów

Jak wyznaczać granice odpowiedzialności i dzielić działający system, który ma jedną bazę danych

---

## 9. Monolit nie jest problemem. Problemem jest brak granic

- **Monolit** to aplikacja wdrażana w całości. To prosty i tani sposób uruchamiania: jedno wdrożenie, jedna transakcja, łatwe debugowanie.
- **Monolit spaghetti** to taki, w którym każda klasa może użyć każdej innej i każda zapytać każdą tabelę. Zmiana rabatu psuje wtedy raport dla księgowości.
- **Modularny monolit** nadal wdraża się w całości, ale jest podzielony na moduły z własnym API, ukrytym wnętrzem i własnymi danymi.

| | Spaghetti | Modularny monolit | Mikroserwisy |
| --- | --- | --- | --- |
| granice w kodzie | brak | pilnowane przez kompilator i testy | pilnowane przez sieć |
| dane | wspólne | właściciel każdej tabeli | osobne bazy |
| wdrożenie | jedno | jedno | wiele |
| koszt błędnej granicy | stały chaos | poprawka w IDE | miesiące pracy |

---

## 9.1. Drabina granic: od metody do mikroserwisu

| Poziom | Dzielimy według | Sygnał złej granicy | Technika |
| --- | --- | --- | --- |
| metoda | jednego kroku na jednym poziomie szczegółowości | komentarze dzielą metodę na sekcje | 4.1, 7.5 |
| klasa | jednego powodu zmiany i spójnych danych | zmieniają ją różne działy | 4.6, 7.3 |
| pakiet (moduł) | obszaru biznesu | jedna zmiana dotyka wszystkich pakietów | 9.3 |
| warstwa | kierunku zależności: reguły i technika | reguła zna bazę albo HTTP | 9.4 |
| kontekst | znaczenia słów i własności danych | to samo słowo znaczy co innego | 9.5, 9.6 |
| mikroserwis | niezależnego wdrażania i skalowania | serwisy zawsze wdraża się razem | 9.10 |

Im wyższy szczebel, tym droższa pomyłka. Granicę metody poprawisz w minutę, granicę mikroserwisu w kwartał. Dlatego **granice sprawdzamy najpierw nisko**, a wyżej przenosimy tylko te, które się potwierdziły.

---

## 9.1. Cztery pytania, które działają na każdym szczeblu

1. **Kto poprosi o zmianę?** Różni proszący to różne powody zmiany, a więc kandydaci na osobne jednostki.
2. **Co zmienia się razem?** To, co w historii repozytorium zawsze idzie w parze, powinno mieszkać razem.
3. **Kto jest właścicielem danych?** Reguła powinna być tam, gdzie dane, których pilnuje.
4. **Co musi być spójne natychmiast?** Tego nie wolno rozdzielać granicą transakcji ani sieci.

Przykład: kto odpowiada za punkty lojalnościowe po opłaceniu biletu?

- Regułę „punkt za każde pełne 10 zł” zmienia dział lojalnościowy, a nie kasa (pytanie 1). Dane o punktach też są jego (pytanie 3).
- Punkty mogą pojawić się chwilę po płatności (pytanie 4).
- Wniosek: osobny moduł, powiadamiany o płatności. Sprzedaż nie powinna znać tej reguły.

---

## 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność

- **Dobra metoda** odpowiada na jedno pytanie albo wykonuje jedno polecenie, a jej nazwa wystarcza, żeby jej użyć. Jeśli w nazwie pojawia się „i”, są to zwykle dwie metody.
- **Dobra klasa** ma dane i reguły, które ich pilnują. Klasa z samymi getterami i setterami oddaje swoje reguły wszystkim wokół.

```java
screening.getTaken().addAll(seats);                  // przed: reguły miejsc w kasie, w sklepie i w anulowaniu
screening.reserve(id, customer, seats);              // po: seans sam pilnuje, żeby miejsce sprzedać raz
```

- Proś obiekt o wykonanie operacji, zamiast wyciągać z niego dane i decydować za niego (ang. Tell, Don't Ask).
- Przesada też szkodzi: dwadzieścia klas po jednej metodzie ukrywa przebieg równie skutecznie jak jedna metoda na trzysta linii.

<p class="ref">Warsztat: m9/s04 (krok 1), m7/s03, m4/s09</p>

---

## 9.3. Pakiety według biznesu, a nie według techniki

| Podział na warstwy | Podział na moduły |
| --- | --- |
| `service`, `repository`, `model` | `repertoire`, `sales`, `loyalty` |
| pokazuje, jakich technik używamy | pokazuje, co robi system |
| zmiana biznesowa dotyka każdego pakietu | zmiana zwykle mieści się w jednym |
| prawie wszystko musi być publiczne | wnętrze można ukryć |

Droga w trzech krokach:

1. Przenieś klasy do pakietów biznesowych **bez zmiany treści**. Importy od razu pokażą, kto sięga do cudzych repozytoriów.
2. Daj każdemu modułowi jedną klasę wejściową i przenieś do niej reguły, których jest właścicielem.
3. Ukryj resztę. W Javie wystarczy usunąć słowo `public`.

<p class="ref">Warsztat: m9/s01</p>

---

## 9.3. API modułu mówi, co zrobić, a nie jak zapisać

```java
loyalty.save(email, loyalty.find(email) + earned);          // przed: sprzedaż zna regułę i repozytorium sąsiada

ScreeningOffer offer = repertoire.offer(screeningId);       // po: rekord z tym, co potrzebne do sprzedaży
repertoire.takeSeats(screeningId, tickets);
int earned = loyalty.award(email, total);
```

- Moduł wystawia **operacje z dziedziny** i małe rekordy tylko do odczytu. Nie wystawia repozytorium ani własnych encji.
- Jeśli API ma tyle metod co tabela operacji, to nadal jest dostęp do tabeli pod inną nazwą.
- Granicy pilnuje automat: widoczność w języku, test architektury (ArchUnit, Spring Modulith), osobne moduły Maven, projekty z `internal` w C#, reguły importów w TypeScripcie. Granica, której nikt nie sprawdza, znika po kilku miesiącach.

<p class="ref">Warsztat: m9/s01 (kroki 2 i 3)</p>

---

## 9.4. Warstwy w ujęciu DDD: co gdzie mieszka

**DDD** (ang. Domain-Driven Design, projektowanie sterowane dziedziną, Eric Evans) stawia w centrum model problemu biznesowego, a nie bazę ani ekran.

| Warstwa | Za co odpowiada | Przykład | Czego w niej nie ma |
| --- | --- | --- | --- |
| interfejs | odbiera żądanie, oddaje odpowiedź | kontroler HTTP, konsola kasjera | reguł biznesowych |
| aplikacja | prowadzi jeden przypadek użycia, pilnuje transakcji | „opłać rezerwację” | obliczania ceny |
| domena | pojęcia, reguły, niezmienniki | `Screening`, `Money`, zniżki | bazy, HTTP, frameworka |
| infrastruktura | realizuje porty | zapis do bazy, wysyłka maila | decyzji biznesowych |

- Importy biegną do domeny (zobacz 3.4). Warstwy istnieją **wewnątrz modułu**, a nie zamiast modułów. Mały moduł może ich nie potrzebować.

---

## 9.4. Dwa typowe błędy w podziale na warstwy

- **Logika w kontrolerze.** Reguły miejsc sprawdza obsługa żądania HTTP. Gdy pojawi się aplikacja mobilna albo import pliku, reguły trzeba powtórzyć albo ktoś je ominie.
- **Anemiczny model.** Klasy domeny mają tylko gettery i settery, a wszystkie reguły są w `BookingService`, który rośnie bez końca. Warstwa domeny istnieje wtedy tylko z nazwy.

**Jak rozpoznać, gdzie jest miejsce reguły?**

| Pytanie | Warstwa |
| --- | --- |
| Czy obowiązywałaby także na papierze, bez komputera? | domena |
| Czy mówi o kolejności kroków i transakcji? | aplikacja |
| Czy znika po zmianie bazy albo protokołu? | infrastruktura lub interfejs |

Reguła dotycząca jednego obiektu należy do tego obiektu. Reguła wymagająca kilku obiektów może trafić do **usługi domenowej**.

<p class="ref">Warsztat: m3/s12, m3/s15</p>

---

## 9.5. Kontekst ograniczony: gdzie słowo ma jedno znaczenie

```java
/** Repertuar: pokaz z gościem. Sprzedaż: dopłata 5 zł. Rozliczenia: stała stawka 50%. */
public boolean isSpecial() { return row.special(); }
```

- Jedna klasa `Screening` służyła trzem działom, a flaga `special` znaczyła dla każdego co innego. Każda zmiana wymagała uzgodnień z pozostałymi.
- **Kontekst ograniczony** (ang. bounded context) to obszar, w którym model i słowa mają jedno znaczenie. W innym obszarze to samo słowo dostaje **osobny model**.
- **Język wszechobecny** (ang. ubiquitous language): w rozmowie, w kodzie i w testach używamy tych samych słów. Księgowość mówi „tytuł z umowy”, więc pole nazywa się `contractTitle`.

| Kontekst | Model seansu |
| --- | --- |
| repertuar | tytuł, sala, format, gość |
| sprzedaż | cena bazowa, próg VIP, dopłata |
| rozliczenia | dystrybutor, tytuł z umowy, tydzień licencji |

<p class="ref">Warsztat: m9/s03</p>

---

## 9.5. Jak znaleźć granice kontekstów

- **Słuchaj słów.** Gdy dwa działy kłócą się o definicję („kiedy bilet jest sprzedany?”), zwykle są to dwa konteksty.
- **Podziel biznes na subdomeny:** **główna** daje przewagę (ceny i sprzedaż), **wspierająca** jest potrzebna, ale nie wyróżnia (repertuar), **ogólną** można kupić (płatności, poczta). Najwięcej uwagi poświęć głównej.
- **Ułóż zdarzenia na osi czasu** razem z ekspertami: zarezerwowano, opłacono, wykorzystano, rozliczono. Granice widać tam, gdzie zmienia się język i osoba odpowiedzialna (ang. Event Storming).
- **Sprawdź dane:** kolumny, które zna tylko jeden dział, należą do jego kontekstu.

Kontekst to nie tabela, ekran ani jedna klasa. Mieści wiele klas i zwykle ma własnych ekspertów. Pierwszy podział jest hipotezą, więc zostaw sobie możliwość łatwej poprawki.

---

## 9.5. Mapa kontekstów: kto od kogo zależy

```java
public record ScreeningDetails(String title, String originalTitle, String format, int vipFromRow,
        String distributor, int week, boolean guestVisit) { }                   // publikuje repertuar

final class LicenceTranslator {                                                 // tłumaczą rozliczenia
    static LicensedScreening toLicensed(ScreeningDetails details) { ... }
}
```

| Relacja | Co oznacza |
| --- | --- |
| dostawca i odbiorca | jeden kontekst publikuje dane, drugi ich potrzebuje |
| **język opublikowany** | stabilny rekord dla innych, oddzielony od wnętrza |
| **warstwa antykorupcyjna** | odbiorca tłumaczy cudzy model na swój w jednym miejscu |
| wspólne jądro | mały kod utrzymywany razem, np. typ `Money`; im mniejszy, tym lepiej |

Dzięki tłumaczowi zmiana nazwy pola w repertuarze dotyka jednej klasy w rozliczeniach, a nie reguł.

<p class="ref">Warsztat: m9/s03 (krok 3)</p>

---

## 9.6. Jedna baza danych też potrzebuje granic

| Moduł | `bookings` | `loyalty_points` |
| --- | --- | --- |
| sprzedaż | odczyt i zapis | **zapis** |
| lojalność | **odczyt i zapis** | odczyt i zapis |
| raporty | **odczyt** | brak |

- Te trzy moduły nie mają w kodzie **ani jednego** wspólnego importu. Wyglądają na niezależne, a spotykają się w tabelach. Zmiana kolumny psuje moduł, którego nikt nie podejrzewał.
- Zasada: **każda tabela ma jednego właściciela**. Tylko on ją zmienia i zna jej kolumny. Pozostali proszą o operację albo czytają to, co opublikował.
- Nie trzeba do tego dzielić bazy na kilka serwerów.

<p class="ref">Warsztat: m9/s02 (tabela pochodzi z testu sceny)</p>

---

## 9.6. Wzorce modularności przy jednej bazie

| Wzorzec | Na czym polega | Kiedy |
| --- | --- | --- |
| właściciel tabeli | zapis tylko przez API właściciela | zawsze, to pierwszy krok |
| odczyt przez API | właściciel zwraca rekordy, a nie wiersze | małe i średnie ilości danych |
| opublikowany widok SQL | widok jest kontraktem, tabela szczegółem | raporty i zestawienia |
| tabela odczytowa | osobna kopia danych pod konkretny ekran | drogie zapytania, dane z kilku modułów |
| schemat na moduł | osobny schemat i użytkownik bazy z uprawnieniami | gdy granica ma być pilnowana |

- Kolejność prac: najpierw **zapis**, bo to on psuje dane, potem **odczyt**, na końcu **uprawnienia**. Po każdym kroku system działa.
- Klucz obcy między schematami modułów wiąże ich migracje i usuwanie danych. Na granicy zwykle wystarcza sam identyfikator.
- Zapytanie z `JOIN` przez tabele kilku modułów jest ukrytą zależnością. Test kodu jej nie zobaczy, a uprawnienia w bazie tak.

<p class="ref">Warsztat: m9/s02</p>

---

## 9.7. Klocki modelu domeny

| Pojęcie (DDD) | Na czym polega | Przykład |
| --- | --- | --- |
| **encja** | ma tożsamość i zmienia się w czasie | rezerwacja `R1` |
| **obiekt wartości** | liczy się zawartość, jest niezmienny | `Money`, numer miejsca |
| **agregat** | grupa obiektów spójna po każdej operacji, zmieniana przez jeden obiekt, czyli **korzeń** | seans z zajętymi miejscami |
| **repozytorium** | wczytuje i zapisuje cały agregat | `ScreeningRepository` |
| **usługa domenowa** | reguła, która nie należy do jednego obiektu | podział zniżki grupowej |
| **zdarzenie domenowe** | fakt ważny dla biznesu | „opłacono bilety” |

Nie każdy moduł potrzebuje wszystkich klocków. W prostym module wspierającym wystarczy rekord i zapis do bazy. Pełny model opłaca się tam, gdzie reguł jest dużo i często się zmieniają.

---

## 9.7. Agregat wyznacza granicę transakcji

```java
public void occupy(String customer, List<String> seats) {        // wszystkie reguły miejsc w jednym miejscu
    for (String seat : seats) {
        if (!exists(seat)) throw new ReservationRefused("no such seat " + seat);
        if (customerBySeat.containsKey(seat)) throw new ReservationRefused("seat taken " + seat);
    }
    ...                                                          // limit miejsc, potem zmiana w całości
}
```

- Pytanie o wielkość agregatu brzmi: **co musi być spójne natychmiast?** Miejsca i limit tak, więc są razem. Dane rezerwacji mogą powstać chwilę później, więc są osobno i znają tylko identyfikator seansu.
- **Jedna transakcja zmienia jeden agregat.** Mały agregat to mniej konfliktów i krótsze blokady.
- Dwie osoby wybierają to samo miejsce w tej samej chwili: bez kontroli wygrywa ostatni zapis i pierwszy klient traci bilet. Pomaga **numer wersji**: `UPDATE ... WHERE id = ? AND version = ?`.

<p class="ref">Warsztat: m9/s04</p>

---

## 9.8. Zdarzenia odwracają zależność między modułami

```java
loyalty.awardFor(bookingId);                          // przed: sprzedaż zna wszystkich zainteresowanych,
notifications.ticketsPaid(booking.email, booking.id); // a lojalność woła z powrotem sprzedaż (cykl)

events.publish(new TicketsPaid(booking.id, booking.email, booking.amount));      // po
```

- **Zdarzenie domenowe** to fakt z przeszłości nazwany językiem nadawcy. Zawiera wszystko, czego potrzebują odbiorcy, więc nie muszą o nic dopytywać.
- Nadawca nie wie, kto słucha. Nowy odbiorca nie wymaga zmian w sprzedaży, a cykl znika.
- `AwardPoints` to polecenie, a nie zdarzenie: nadawca znowu decyduje za odbiorcę.

| Użyj wywołania, gdy | Użyj zdarzenia, gdy |
| --- | --- |
| potrzebujesz odpowiedzi („czy wystarczy punktów?”) | informujesz, że coś się stało |
| skutek musi nastąpić w tej samej chwili | skutek może nastąpić później |

<p class="ref">Warsztat: m9/s05 (krok 1)</p>

---

## 9.8. Skrzynka nadawcza: nie zgub zdarzenia i nie policz go dwa razy

```java
cardCharges.add(booking.id + " " + booking.amount);
booking.status = "PAID";                                                   // te dwa zapisy
outbox.add(new TicketsPaid(booking.id, booking.email, booking.amount));    // to jedna transakcja
```

- Przy zwykłym wywołaniu awaria programu lojalnościowego przerywała płatność **po** obciążeniu karty. Klient płacił, a rezerwacja pozostawała nieopłacona.
- **Skrzynka nadawcza** (ang. transactional outbox) zapisuje zdarzenie w tej samej bazie i transakcji co zmianę stanu. Osobny proces dostarcza je później i ponawia próby. Jedna baza jest tu zaletą.
- Dostarczenie odbywa się **co najmniej raz**, więc odbiorca musi być **idempotentny**: zapamiętuje obsłużone zdarzenia i drugie takie samo pomija.
- To zmiana zachowania: punkty pojawią się z opóźnieniem. Musi ją zaakceptować biznes.

<p class="ref">Warsztat: m9/s05 (kroki 2 i 3)</p>

---

## 9.9. Plan podziału: najpierw zobacz, potem tnij

1. **Zabezpiecz całość** wynikiem wzorcowym na głównych scenariuszach (2.7).
2. **Narysuj mapę:** które klasy się znają, kto dotyka której tabeli, co w historii zmienia się razem.
3. **Zaproponuj granice** według biznesu (9.5) i sprawdź je na dwóch ostatnich dużych zmianach: ilu modułów by dotknęły?
4. **Wybierz jeden moduł.** Najlepszy na początek często się zmienia, ma niewiele powiązań i nie jest sercem systemu. W kinie to program lojalnościowy.
5. **Przeprowadź go przez cztery etapy:** pakiet, dane, komunikacja, ochrona granicy.
6. **Powtórz** dla następnego albo przerwij, jeśli reszta jest stabilna.

To **pionowy wycinek**: jeden moduł w całości, od API do tabel. Podział poziomy („w tym kwartale porządkujemy wszystkie repozytoria”) przez wiele miesięcy nie daje żadnej korzyści.

---

## 9.9. CineLegacy krok po kroku

| Etap | Co się zmienia | Wspólne tabele | Cykle |
| --- | --- | --- | --- |
| start | klasy podzielone, ale jeden pakiet i globalna `LegacyDb` | wszystkie | trudno ocenić |
| 1. pakiety | sześć modułów, `CinemaManager` zostaje fasadą | `SCREENINGS` zna 3 moduły, `LOYALTY` 2 | sprzedaż i powiadomienia |
| 2. dane | każda mapa ma właściciela, `LegacyDb` znika | brak | sprzedaż i powiadomienia |
| 3. komunikacja | sprzedaż ogłasza zdarzenia | brak | brak |
| 4. ochrona | wąskie API, lista dozwolonych zależności w teście | brak | brak |

- Po każdym etapie wynik wzorcowy jest **identyczny** jak w starym systemie, łącznie z kolejnością maili.
- Świadomie zostały: `double` w cenach i statusy jako liczby. To osobne, małe refaktoryzacje z części 4, 6 i 7, łatwiejsze teraz, gdy wiadomo, kto jest właścicielem.

<p class="ref">Warsztat: m9/s06</p>

---

## 9.9. Refaktoryzacja w żywym monolicie: zasady gry

- **Główna gałąź zawsze działa.** Podział odbywa się w niej, małymi krokami. Pomagają gałąź w kodzie i figowiec dusiciel (8.1).
- **Zamroź stan obecny.** Test architektury zna dzisiejsze naruszenia i blokuje tylko nowe. Lista może się wyłącznie skracać.
- **Ruch i zmiana zachowania osobno.** Przeniesienie tysiąca linii bez zmian da się szybko przejrzeć. Przeniesienie z „drobną poprawką” już nie.
- **Wspólny kod rośnie po cichu.** Pakiet `common` powinien być mały i bez reguł biznesowych. Gdy rośnie, szukaj właściciela.
- **Łącz z pracą produktową.** Wydzielaj moduł wtedy, gdy i tak trzeba w nim coś zmienić.
- **Nazwij właściciela modułu.** Granica bez zespołu, który jej pilnuje, jest tylko konwencją.

---

## 9.10. Kiedy moduł powinien zostać mikroserwisem

| Dobry powód | Słaby powód |
| --- | --- |
| zespoły blokują się przy wdrożeniach | „monolit jest przestarzały” |
| jeden fragment wymaga zupełnie innej skali | „będzie czytelniejszy kod” |
| inne wymagania bezpieczeństwa lub dostępności | „chcemy poznać nową technologię” |
| inny cykl życia lub technologia | „klasa jest za duża” |

Cena: wywołania sieciowe, które mogą zawieść, brak wspólnej transakcji, spójność osiągana z opóźnieniem, wersjonowanie kontraktów, śledzenie żądań i utrzymanie wielu wdrożeń.

- **Rozproszony monolit** to najgorszy wynik: wiele serwisów, które trzeba wdrażać razem, bo dzielą bazę albo znają nawzajem swoje wnętrza. Ma wady obu światów.
- Moduł gotowy do wydzielenia ma wąskie API, własne dane i zdarzenia. Jeśli tego nie ma, sieć niczego nie naprawi.

Ten temat wychodzi poza zakres szkolenia. Wniosek jest jednak ważny: **dobry modularny monolit jest najlepszym przygotowaniem do mikroserwisów i często sprawia, że przestają być potrzebne.**

---

<!-- _class: part -->
# Część 10. Podsumowanie

Listy kontrolne, pytania z odpowiedziami i najważniejsze wnioski

---

## 10. Lista kontrolna: przed refaktoryzacją

- **Cel:** wiem, którą przyszłą zmianę chcę ułatwić i po czym poznam, że się udało.
- **Zachowanie:** umiem wymienić wyniki, błędy, skutki i dane, które muszą pozostać takie same.
- **Dowód:** mam test, który przechodzi przez zmieniany kod i robi się czerwony, gdy go zepsuję.
- **Stan wyjściowy:** testy są zielone, a w repozytorium jest punkt, do którego mogę wrócić.
- **Ukryci klienci:** sprawdziłem konfigurację, refleksję, formaty danych i odbiorców spoza repozytorium.
- **Alternatywa:** rozważyłem pozostawienie kodu bez zmian.

---

## 10. Lista kontrolna: w trakcie i na koniec

**W trakcie**

- Jeden ruch, jedna intencja, test po każdym kroku.
- Wiem, który kapelusz noszę: zmieniam strukturę albo zachowanie.
- Gdy nie rozumiem, dlaczego test jest czerwony, cofam ostatni ruch.

**Na koniec**

- Stary kod, flagi i elementy przejściowe są usunięte albo mają właściciela i termin.
- Każda świadoma zmiana zachowania ma własny test, commit i zgodę.
- Każda dana i każda reguła ma jednego właściciela. Nie powstał nowy cykl zależności.
- Nowa abstrakcja rozwiązuje problem, który istnieje dziś.

---

## 10. Sprawdź się: części 1-3

1. **Dlaczego wiek kodu nie wystarcza, żeby nazwać go legacy?** Liczy się koszt i ryzyko zmian, których potrzebujemy. Stary, stabilny kod może nie sprawiać kłopotu.
2. **Czym są kapitał i odsetki długu?** Kapitał to koszt usunięcia problemu, odsetki to dodatkowy koszt każdej pracy, która na niego natrafia.
3. **Czy 100% pokrycia linii oznacza dobre testy?** Nie. Linia mogła zostać wykonana bez sprawdzenia wyniku.
4. **Czym stub różni się od mocka?** Stub podaje dane, mock sprawdza przebieg rozmowy.
5. **Czy test charakteryzujący potwierdza wymagania?** Nie. Zapisuje to, co kod robi dziś, także błędy.
6. **Kiedy nie łączyć dwóch identycznych funkcji?** Gdy opisują różne reguły, które zmieniają się z różnych powodów.
7. **Dlaczego wstrzykiwanie zależności to nie DIP?** Bo wstrzyknięta konkretna klasa nadal jest zależnością od szczegółu. Liczy się kierunek importów.

---

## 10. Sprawdź się: części 4-6

1. **Kiedy wklejenie zmiennej zmienia zachowanie?** Gdy wyrażenie ma skutek uboczny, czyta czas albo jego typ wybiera przeciążoną metodę.
2. **Czym różni się widok kolekcji od migawki?** Widok pokazuje późniejsze zmiany, migawka jest kopią z chwili wywołania.
3. **Dlaczego podobny kod nie wystarcza do wydzielenia klasy bazowej?** Dziedziczenie wymaga wspólnego kontraktu. Wspólny kod można przenieść do współpracownika.
4. **Dlaczego przeniesienie publicznej metody w dół łamie klientów?** Stary klient szuka jej w klasie bazowej i wyżej, a nie w podklasach.
5. **Co odróżnia Stan od Strategii?** Stan zmienia się w wyniku operacji obiektu, strategię wybiera klient lub konfiguracja.
6. **Dlaczego kolejność Dekoratorów jest ważna?** Zmienia wynik i liczbę skutków, więc jest częścią zachowania.
7. **Kiedy usunąć wzorzec?** Gdy zniknęła zmienność, która go uzasadniała.

---

## 10. Sprawdź się: części 7-9

1. **Kiedy obiekt metody, a kiedy zwykłe wyodrębnianie?** Obiekt metody wtedy, gdy splecione zmienne lokalne blokują wyodrębnianie.
2. **Dlaczego spłaszczanie warunków bywa ryzykowne?** Zmiana kolejności zmienia zgłaszany błąd, a wczesny `return` może ominąć skutek na końcu metody.
3. **Dlaczego nie uruchamiać w cieniu kodu wysyłającego maile?** Bo klient dostanie je dwa razy. Porównujemy plany skutków, a wykonujemy jeden.
4. **Dlaczego flaga nie wystarczy do wycofania zmiany formatu danych?** Nie cofnie danych, które już zapisano w nowym formacie.
5. **Czy brak importów oznacza niezależne moduły?** Nie. Mogą się spotykać we wspólnych tabelach.
6. **Co wyznacza wielkość agregatu?** Reguły, które muszą być spełnione natychmiast, w jednej transakcji.
7. **Dlaczego odbiorca zdarzeń musi być idempotentny?** Bo to samo zdarzenie może przyjść dwa razy.

---

## 10. Najważniejsze wnioski

- Legacy to nie stary kod, lecz kod, którego **zmiana kosztuje za dużo**. Najpierw obniż koszt informacji zwrotnej.
- Refaktoryzacja zachowuje zachowanie. Bez testu nie wiadomo, czy to refaktoryzacja.
- **Małe kroki** wygrywają z wielkim skokiem: łatwo je sprawdzić, przejrzeć i cofnąć.
- Zasady i wzorce są narzędziami do obniżania kosztu konkretnej zmiany. Usuwanie zbędnych abstrakcji jest tak samo ważne jak ich dodawanie.
- Granice wyznaczają **powód zmiany, własność danych i znaczenie słów**, a nie technika.
- System dziel od środka: pakiety, dane, komunikacja, ochrona granic. O sieci myśl na końcu.
- Praca jest skończona, gdy znika stary kod, a nie wtedy, gdy rusza nowy.

---

## 10. Co dalej

**Ćwicz na warsztacie.** Każda scena ma kod wyjściowy, testy i gotowe kroki do porównania. Dobry początek: m4/s00 (test charakteryzujący), m4/s04 (wyodrębnienie metody), m7/s01 (szew), m7/s13 (rozbicie dużej klasy), m9/s06 (podział systemu).

**Książki**

- Martin Fowler, „Refaktoryzacja. Ulepszanie struktury istniejącego kodu”
- Michael Feathers, „Praca z zastanym kodem”
- Joshua Kerievsky, „Refaktoryzacja do wzorców projektowych”
- Eric Evans, „Domain-Driven Design”; Vaughn Vernon, „DDD. Kompendium wiedzy”
- Sam Newman, „Od monolitu do mikroserwisów”

**W poniedziałek w pracy:** znajdź plik, który zespół zmienia najczęściej. Napisz do niego jeden test charakteryzujący i wykonaj jedną małą refaktoryzację.

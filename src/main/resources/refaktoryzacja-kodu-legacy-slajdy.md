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

Prezentacja jest wykładem przeznaczonym do samodzielnej lektury. Każdy slajd omawia jedno zagadnienie: definiuje pojęcia, wyjaśnia mechanizm i wskazuje ograniczenia. Tam, gdzie teoria ma konkretnego autora, stopka slajdu podaje źródło.

Numer na początku tytułu slajdu odpowiada numerowi części i punktu programu szkolenia. Jeden punkt zajmuje zwykle kilka kolejnych slajdów o tym samym numerze. Odwołanie „(punkt 3.2)” wskazuje inny fragment prezentacji, w którym zagadnienie zostało omówione szerzej.

Techniki refaktoryzacji i wzorce mają nazwy polskie, a w nawiasie podana jest nazwa angielska, pod którą występują w literaturze i w narzędziach programistycznych.

Przykłady kodu są napisane w Javie i dotyczą typowych systemów biznesowych: sklepu internetowego, fakturowania, rachunków bankowych. Wielokropek w kodzie oznacza pominięty fragment, który nie ma znaczenia dla omawianego zagadnienia.

---

## Plan

| Część | Zakres |
| --- | --- |
| 1. Wprowadzenie do pracy z kodem legacy | definicja kodu legacy, koszty i ryzyka, dług techniczny, zapachy kodu, metryki, przyczyny niskiej jakości, wybór między refaktoryzacją a przepisaniem |
| 2. Fundamenty refaktoryzacji | definicja refaktoryzacji, bezpieczne kroki, testy, obiekty zastępcze, pokrycie kodu, testy charakteryzujące, szwy |
| 3. Zasady dobrego projektowania | DRY, KISS, YAGNI, SOLID, spójność i sprzężenie, czysta architektura, wzorce projektowe |
| 4. Podstawowe refaktoryzacje | techniki pracy na metodach, zmiennych, stałych, nazwach, polach, kolekcjach, warunkach i klasach |
| 5. Refaktoryzacje hierarchii klas | przekształcenia hierarchii dziedziczenia i zastępowanie dziedziczenia kompozycją |
| 6. Refaktoryzacje do wzorców projektowych | refaktoryzacje prowadzące do wzorców i od wzorców |
| 7. Zaawansowane refaktoryzacje | kod bez testów, długie metody, klasy o wielu zadaniach, powtórzenia, parametry, warunki, kontrakty |
| 8. Strategie i dobre praktyki | migracje przyrostowe, praca zespołowa, dokumentacja, narzędzia, zarządzanie ryzykiem |
| 9. Od monolitu spaghetti do modułów | granice odpowiedzialności, DDD, podział danych, agregaty, zdarzenia, mikroserwisy |
| 10. Podsumowanie | listy kontrolne, pytania kontrolne, literatura |


---

<!-- _class: part -->
# Część 1. Wprowadzenie do pracy z kodem legacy

Pojęcie kodu legacy, koszty i ryzyka jego utrzymania, dług techniczny, zapachy kodu, metryki i wybór strategii

---

## 1. Zakres części

Większość pracy programisty polega na zmienianiu kodu, który już istnieje i działa produkcyjnie. Część takiego kodu daje się zmieniać łatwo, a część stawia opór: każda poprawka wymaga długiej analizy, ręcznego sprawdzania i niesie ryzyko błędu w miejscu, którego nikt nie przewidział. Ta część wprowadza pojęcia potrzebne do opisania tego zjawiska, zmierzenia go i podjęcia decyzji, co z nim zrobić.

| Punkt | Zagadnienie |
| --- | --- |
| 1.1 | definicja kodu legacy i pojęcia pokrewne |
| 1.2 | koszty i ryzyka utrzymywania kodu legacy |
| 1.3 | dług techniczny: kapitał, odsetki, rodzaje, zarządzanie |
| 1.4 | zapachy kodu i ich katalog |
| 1.5 | metryki: złożoność, pokrycie, duplikacja, sprzężenie, historia zmian |
| 1.6 | przyczyny pogarszania się jakości kodu |
| 1.7 | wybór między refaktoryzacją, przepisaniem i strategiami pośrednimi |

---

## 1.1. Pochodzenie terminu i definicja Feathersa

Angielskie słowo legacy oznacza spadek lub dziedzictwo. W informatyce pierwotnie określano nim systemy odziedziczone po wcześniejszych etapach rozwoju organizacji: napisane w starszych technologiach, często przez osoby, które już w niej nie pracują, ale nadal potrzebne do prowadzenia działalności. W tym znaczeniu o tym, czy kod jest legacy, decydują jego wiek i pochodzenie.

Michael Feathers zaproponował definicję opartą na innej cesze: kod legacy to kod bez testów. Testy automatyczne pozwalają po każdej zmianie szybko sprawdzić, czy dotychczasowe zachowanie programu zostało zachowane. Bez nich programista nie wie, czy zmiana czegoś nie zepsuła, więc zmienia kod ostrożnie, rzadko i w jak najmniejszym zakresie. Kod napisany wczoraj, ale pozbawiony testów, jest w tym sensie kodem legacy, a kod sprzed dwudziestu lat z dobrym zestawem testów nim nie jest.

<p class="ref">M. Feathers, „Praca z zastanym kodem”, przedmowa</p>

---

## 1.1. Kod legacy jako wysoki koszt zmiany

Definicja Feathersa wskazuje najczęstszą przyczynę problemu, ale nie obejmuje wszystkich przypadków. Testy, które trwają kilka godzin, są niestabilne albo nie sprawdzają wyników, dają niewiele więcej pewności niż ich brak. Kod z dobrymi testami może z kolei być tak splątany, że każda zmiana wymaga poprawek w kilkunastu plikach.

Dlatego w tym materiale przyjmujemy definicję operacyjną: kod legacy to kod, którego zmiana wymaga nieproporcjonalnie dużo pracy albo wiąże się z nieproporcjonalnie dużą niepewnością w stosunku do wielkości samej zmiany. Przyczyną bywa brak testów, splątana struktura, przestarzała platforma albo utrata wiedzy o działaniu systemu.

Z tej definicji wynika, że kod legacy jest relacją między kodem a zmianami, które trzeba w nim wprowadzić. Moduł, którego nikt nie zamierza zmieniać, może pozostać nieczytelny bez żadnych kosztów. Ten sam moduł staje się problemem w chwili, gdy plan rozwoju produktu wymaga jego częstej modyfikacji.

---

## 1.1. Obszary, w których ujawnia się kod legacy

Wysoki koszt zmiany może mieć źródło w różnych częściach systemu. Ocena stanu systemu obejmuje sześć obszarów:

| Obszar | Pytanie diagnostyczne | Objaw problemu |
| --- | --- | --- |
| zachowanie | skąd wiadomo, co system ma robić | wiedzę ma jedna osoba albo tylko kod |
| struktura | jak daleko rozchodzi się typowa zmiana | jedna reguła wymaga zmian w wielu plikach |
| technologia | czy system da się zbudować i zaktualizować | budowanie działa na jednym komputerze |
| dane | jakie reguły zapisano w bazie i skryptach | procedury składowane, których nikt nie zna |
| eksploatacja | jak szybko wykrywa się awarię | o błędach informują klienci |
| wiedza | ile osób potrafi zmienić krytyczny fragment | jedna albo żadna |

Pojedynczy objaw rzadko przesądza o stanie systemu. Ryzyko rośnie, gdy objawy występują razem, na przykład gdy kod bez testów zmienia jedna osoba, a błędy wykrywają klienci.

---

## 1.1. Defekt, zapach kodu, dług techniczny, ryzyko

Ocena „ten kod jest zły” nie pozwala podjąć decyzji, bo nie mówi, czy chodzi o błąd, o trudność w zmianie, o zagrożenie, czy o warunek narzucony z zewnątrz. Każde z tych zjawisk wymaga innego postępowania.

| Pojęcie | Znaczenie | Postępowanie |
| --- | --- | --- |
| defekt (bug) | zachowanie niezgodne z wymaganiem | naprawa i test odtwarzający błąd |
| zapach kodu (code smell) | cecha kodu, która może wskazywać problem projektowy | analiza w kontekście planowanych zmian |
| dług techniczny (technical debt) | struktura podnosząca koszt przyszłych zmian | spłata, ograniczenie albo tolerancja |
| ryzyko | zdarzenie, które może przynieść szkodę | ocena prawdopodobieństwa i skutków |
| ograniczenie | warunek, na który zespół nie ma wpływu | izolacja, negocjacja albo migracja |

Rzetelny opis problemu podaje fakt (reguła rabatu jest zapisana w trzech miejscach), kontekst (w kwartale planowanych jest pięć zmian rabatów), konsekwencję (każda zmiana wymaga trzech zgodnych poprawek) i dowód (dwie ostatnie zmiany spowodowały błędy).

---

## 1.2. Składniki kosztu zmiany

Feathers wymienia cztery powody zmiany oprogramowania: dodanie funkcji, naprawę błędu, poprawę projektu i optymalizację zużycia zasobów. Niezależnie od powodu koszt zmiany składa się z kilku etapów, a samo napisanie kodu jest zwykle najmniejszym z nich:

1. zrozumienie, jak działa obecny kod i które jego zachowania są celowe,
2. znalezienie wszystkich miejsc, które trzeba zmienić,
3. wprowadzenie zmiany,
4. sprawdzenie, czy zmiana działa i czy nie zepsuła niczego innego,
5. uzgodnienie zmiany z innymi zespołami, wdrożenie i ewentualne wycofanie.

W kodzie legacy rosną przede wszystkim etapy 1, 2 i 4. Nazwy nie opisują znaczenia, reguły są rozproszone po wielu klasach, a jedynym sposobem sprawdzenia poprawności są ręczne testy całego systemu. Zmiana, którą programista pisze w godzinę, może wymagać kilku dni analizy i sprawdzania.

<p class="ref">M. Feathers, „Praca z zastanym kodem”, rozdz. 1</p>

---

## 1.2. Pętla informacji zwrotnej

Informacja zwrotna (feedback) to odpowiedź na pytanie, czy wprowadzona zmiana działa zgodnie z zamiarem. Czas od wprowadzenia zmiany do otrzymania tej odpowiedzi to długość pętli informacji zwrotnej. Testy jednostkowe odpowiadają w sekundach, testy ręczne w godzinach lub dniach, a zgłoszenia użytkowników po tygodniach.

Gdy sprawdzenie trwa sekundy, programista wprowadza małą zmianę, sprawdza ją i przechodzi do następnej. Gdy trwa dni, zmiany są gromadzone i sprawdzane razem. Przy wykryciu błędu trudno wtedy ustalić, która z nich go spowodowała, a każda poprawka wymaga kolejnego długiego cyklu.

Feathers nazywa te dwa style pracy „edytuj i módl się” (edit and pray) oraz „zabezpiecz i modyfikuj” (cover and modify). W drugim programista najpierw obejmuje zmieniany fragment testami, które natychmiast zgłaszają naruszenie dotychczasowego zachowania. Skrócenie pętli informacji zwrotnej jest zwykle pierwszym krokiem pracy z kodem legacy.

<p class="ref">M. Feathers, „Praca z zastanym kodem”, rozdz. 2</p>

---

## 1.2. Rozkład kosztów w systemie

Koszty utrzymania nie rozkładają się równomiernie. Kod generuje koszt wtedy, gdy ktoś musi go przeczytać, zrozumieć i zmienić. Moduł o zagmatwanej budowie, którego nikt nie dotyka od lat i który działa poprawnie, nie kosztuje nic poza ryzykiem na wypadek przyszłej zmiany. Przeciętnie napisany moduł zmieniany co tydzień może kosztować więcej niż wszystkie zagmatwane moduły razem.

Analizy historii repozytoriów, prowadzone między innymi przez Adama Tornhilla, pokazują, że zmiany koncentrują się w niewielkiej części kodu. Te same pliki pojawiają się w kolejnych zgłoszeniach, a większość kodu pozostaje niezmieniona. Miejsca, w których duża częstotliwość zmian spotyka się z wysoką złożonością, nazywa się punktami zapalnymi (hotspots).

Przy wyborze miejsc do poprawy ocenia się więc dwie cechy: jakość kodu oraz częstotliwość i cel jego przyszłych zmian. Inwestycja w kod rzadko zmieniany zwraca się powoli albo wcale.

<p class="ref">A. Tornhill, „Your Code as a Crime Scene” (2015)</p>

---

## 1.2. Rodzaje ryzyka w systemie legacy

Ryzyko to zdarzenie, które może nastąpić i przynieść szkodę. Ocenia się je przez dwie wielkości: prawdopodobieństwo wystąpienia i wielkość skutków.

| Rodzaj | Na czym polega | Przykład |
| --- | --- | --- |
| funkcjonalne | reguły znane tylko z kodu i danych | rabat od 11 sztuk, choć regulamin mówi o 10 |
| operacyjne | ręczne wdrożenia, brak możliwości wycofania | nieudanego wdrożenia nie da się szybko cofnąć |
| bezpieczeństwa | znane luki, przechowywanie danych wrażliwych | numer karty zapisany w historii zamówień |
| wiedzy | jedna osoba rozumie krytyczny proces | rozliczenia z dostawcami zna jeden programista |
| ekonomiczne | powolne zmiany opóźniają przychody lub decyzje biznesowe | nowy cennik czeka kwartał na wdrożenie |

Refaktoryzacja wraz z testami zmniejsza głównie ryzyko funkcjonalne i ekonomiczne oraz część ryzyka wiedzy. Ryzyko operacyjne i bezpieczeństwa wymaga innych działań: automatyzacji wdrożeń, kopii zapasowych, monitoringu i aktualizacji zależności.

---

## 1.2. Dane o kosztach i ryzyku

Ocena kodu legacy powinna opierać się na danych. Większość potrzebnych informacji jest już dostępna w narzędziach zespołu:

- historia repozytorium: które pliki zmieniają się najczęściej i które zmieniają się razem,
- system zgłoszeń: ile trwała typowa zmiana od zgłoszenia do wdrożenia i na co zużyto ten czas,
- rejestr incydentów: gdzie powstały awarie, regresje i wycofane wdrożenia,
- system ciągłej integracji: ile trwają testy i jak często kończą się niepowodzeniem bez zmiany w kodzie,
- plan rozwoju produktu: które obszary będą zmieniane w najbliższych miesiącach.

Dane z narzędzi porównuje się z wiedzą zespołu. Narzędzie nie zna planów biznesowych, a opinie programistów bywają wybiórcze i zależą od ostatnich doświadczeń. Jeżeli danych brakuje, raport powinien to wyraźnie stwierdzić. Ocena oparta na jednym narzędziu, podana z dokładnością do dziesiątych części procenta, sprawia wrażenie precyzji, której w rzeczywistości nie ma.

---

## 1.3. Metafora długu technicznego

Pojęcie długu technicznego wprowadził Ward Cunningham w 1992 roku, opisując system do zarządzania portfelem inwestycyjnym. Porównał oddanie pierwszej wersji kodu do zaciągnięcia długu: niewielki dług przyspiesza pracę, o ile zostanie szybko spłacony przez przebudowę kodu. Niebezpieczeństwo pojawia się, gdy długu się nie spłaca. Każda minuta pracy z kodem, który nie jest całkiem właściwy, staje się wtedy odsetkami.

Cunningham wyjaśniał później, że chodziło mu o rozbieżność między kodem a aktualnym rozumieniem problemu. Zespół pisze kod zgodnie z tym, co w danej chwili wie o dziedzinie. W miarę zdobywania wiedzy kod przestaje do niej pasować, a dług spłaca się, przebudowując go zgodnie z nowym rozumieniem. Metafora nie miała usprawiedliwiać pisania niestarannego kodu.

Obecnie termin obejmuje każdą cechę kodu lub infrastruktury, która podnosi koszt przyszłych zmian. Przydaje się w rozmowie z osobami spoza zespołu, ponieważ opisuje problem techniczny w kategoriach finansowych.

<p class="ref">W. Cunningham, „The WyCash Portfolio Management System”, OOPSLA 1992</p>

---

## 1.3. Kapitał i odsetki

Dług techniczny ma dwa składniki. Kapitał (principal) to koszt usunięcia problemu: przebudowy kodu wraz z testami i wdrożeniem. Odsetki (interest) to dodatkowy koszt, który zespół ponosi za każdym razem, gdy praca natrafia na problem: dłuższa analiza, dodatkowe poprawki, ręczne sprawdzanie, błędy.

Przykładem jest reguła rabatowa zapisana w trzech miejscach. Kapitałem jest koszt połączenia trzech kopii w jedną. Odsetki płaci się przy każdej zmianie zasad rabatu: trzeba znaleźć wszystkie kopie, zmienić je zgodnie i sprawdzić, czy się nie rozeszły.

Z tego modelu wynikają dwie własności. Odsetki narastają tylko tam, gdzie kod jest czytany i zmieniany, więc dług w nieużywanej części systemu może nic nie kosztować. Kapitał z czasem rośnie, ponieważ na wadliwym rozwiązaniu powstaje coraz więcej kodu, który od niego zależy i który przy spłacie także trzeba zmienić.

---

## 1.3. Kwadrant długu technicznego

Martin Fowler zaproponował klasyfikację długu według dwóch kryteriów. Pierwsze określa, czy zespół zaciągnął dług świadomie (deliberate), czy nieświadomie (inadvertent). Drugie określa, czy decyzja była rozważna (prudent), czy lekkomyślna (reckless).

| | Lekkomyślny | Rozważny |
| --- | --- | --- |
| świadomy | „nie mamy czasu na projektowanie” | „wydajemy teraz i znamy koszt późniejszej poprawy” |
| nieświadomy | „nie wiemy, czym jest podział na warstwy” | „teraz wiemy, jak należało to zrobić” |

Dług świadomy i rozważny jest decyzją biznesową, na przykład gdy produkt musi zdążyć na określony termin. Wymaga zapisania, co pominięto, kto odpowiada za spłatę i kiedy decyzja zostanie oceniona ponownie. Dług nieświadomy i rozważny jest nieunikniony: wiedza o problemie przychodzi w trakcie pracy, więc nawet dobry zespół po roku widzi, że kod mógł być zbudowany lepiej. Dług lekkomyślny wynika z braku umiejętności albo dyscypliny i oprócz poprawy kodu wymaga zmiany sposobu pracy.

<p class="ref">M. Fowler, „TechnicalDebtQuadrant” (2009), martinfowler.com</p>

---

## 1.3. Co nie jest długiem technicznym

Rozszerzanie pojęcia długu na każdy problem sprawia, że traci ono znaczenie. Dług techniczny dotyczy budowy systemu i przejawia się wzrostem kosztu przyszłych zmian.

| Sytuacja | Klasyfikacja |
| --- | --- |
| funkcja, której jeszcze nie zbudowano | zakres produktu |
| błędny wynik dla obecnego wymagania | defekt (może być skutkiem długu) |
| brak testów wymusza trzy dni ręcznej regresji | dług: powtarzalny koszt każdej zmiany |
| dwa moduły zapisują tę samą tabelę i są wdrażane razem | prawdopodobnie dług, wymaga pomiaru kosztu |
| starsza wersja biblioteki, wspierana i wystarczająca | sam wiek nie czyni jej długiem |
| kod niezgodny z upodobaniami recenzenta | brak długu, jeśli nie podnosi kosztu zmian |

Kryterium jest ekonomiczne: dług istnieje wtedy, gdy można wskazać pracę, która z jego powodu trwa dłużej albo częściej kończy się błędem.

---

## 1.3. Rejestr długu technicznego

Dług, którym zespół chce zarządzać, musi być zapisany. Rejestr długu to lista pozycji, z których każda opisuje jeden problem tak, by dało się go porównać z innymi i podjąć decyzję.

| Pole | Przykładowy wpis |
| --- | --- |
| opis i przyczyna | trzy kopie reguły rabatu; tymczasowe obejście pozostawione na stałe |
| dowód i odsetki | dwa błędy w ostatnich pięciu zmianach rabatów, około trzech osobodni |
| ekspozycja | nowy program lojalnościowy, pięć zmian rabatów w kwartale |
| kapitał | 4-7 osobodni razem z testami |
| decyzja | połączyć kopie przed uruchomieniem programu |
| właściciel i termin przeglądu | zespół sprzedaży, koniec kwartału |

Ekspozycja (exposure) opisuje, jak często dług będzie odczuwalny w nadchodzącym okresie. Kapitał podaje się jako przedział, bo oszacowanie pracy w nieznanym kodzie jest obarczone dużą niepewnością.

---

## 1.3. Strategie postępowania z długiem

O losie pozycji rejestru decyduje porównanie odsetek, które zostaną zapłacone w przewidywalnym okresie, z kapitałem potrzebnym do spłaty.

| Strategia | Na czym polega | Kiedy jest właściwa |
| --- | --- | --- |
| spłata | usunięcie przyczyny | częste zmiany, wysokie odsetki |
| ograniczenie | testy, izolacja za interfejsem, monitoring | spłata jest zbyt droga lub ryzykowna |
| obejście | wprowadzanie zmian inną drogą | istnieje tańsza ścieżka zmiany |
| tolerowanie | pozostawienie bez działań | niskie odsetki albo system do wyłączenia |
| obserwacja | ustalenie sygnału i terminu ponownej oceny | nie wiadomo, czy obszar będzie zmieniany |

Narzędzia analizy statycznej, takie jak SonarQube, podają dług jako sumę szacowanego czasu usunięcia wykrytych problemów. Jest to oszacowanie kapitału bez odsetek, więc nie wskazuje, który dług jest kosztowny.

---

## 1.4. Zapach kodu (Code Smell)

Termin zapach kodu wprowadził Kent Beck, a spopularyzowała go książka Martina Fowlera „Refaktoryzacja”, w której obaj autorzy opisali katalog zapachów w osobnym rozdziale. Fowler definiuje zapach jako powierzchowną cechę kodu, która zwykle odpowiada głębszemu problemowi w systemie.

Zapach ma dwie właściwości. Łatwo go zauważyć: długą metodę albo listę siedmiu parametrów widać bez analizy działania programu. Jednocześnie nie jest dowodem problemu. Długa metoda często łączy kilka odpowiedzialności, ale może też zawierać prosty, liniowy algorytm, który po podzieleniu będzie trudniejszy do śledzenia.

Beck i Fowler celowo nie podali progów, takich jak maksymalna liczba linii metody, uznając, że żaden zestaw liczb nie zastąpi oceny programisty znającego kontekst. Zapach jest sygnałem, że dany fragment należy zbadać, a decyzję o zmianie podejmuje się po tym badaniu.

<p class="ref">M. Fowler, „Refaktoryzacja”, rozdz. 3 (napisany wspólnie z K. Beckiem); M. Fowler, „CodeSmell”, martinfowler.com</p>

---

## 1.4. Badanie zapachu przed decyzją o zmianie

Zapach jest hipotezą o problemie projektowym. Przed refaktoryzacją sprawdza się ją w czterech krokach:

1. Określ zmianę, którą zapach utrudnia, i błąd, który może przy niej powstać. Jeżeli takiej zmiany nie da się wskazać, zapach nie generuje kosztów.
2. Sprawdź w historii repozytorium i zgłoszeń, czy fragment był zmieniany i czy zmiany powodowały błędy.
3. Porównaj koszt naprawy z kosztem pozostawienia kodu w obecnej postaci w okresie, dla którego znane są plany rozwoju.
4. Wybierz najmniejszy krok, który zmniejszy ryzyko albo dostarczy brakującej informacji, na przykład test charakteryzujący, który utrwala obecne zachowanie kodu (punkt 2.7), albo wyodrębnienie jednej metody (punkt 4.1).

Procedura chroni przed dwoma błędami. Pierwszym jest ignorowanie zapachów w kodzie, który jest często zmieniany. Drugim jest refaktoryzacja kodu tylko dlatego, że narzędzie wskazało w nim zapach, chociaż nikt nie zamierza go zmieniać, a każda zmiana niesie ryzyko regresji.

---

## 1.4. Katalog zapachów: rozrost

Fowler opisuje ponad dwadzieścia zapachów. Mika Mäntylä i współautorzy uporządkowali je w grupy według rodzaju problemu. Pierwszą grupę tworzą zapachy rozrostu (bloaters): elementy kodu, które urosły do rozmiarów utrudniających pracę z nimi.

| Zapach | Opis | Punkt |
| --- | --- | --- |
| długa metoda (Long Method) | metoda łączy wiele kroków i poziomów szczegółowości | 4.1, 7.2, 7.5 |
| duża klasa (Large Class) | klasa ma wiele pól i metod służących różnym celom | 4.6, 7.3, 7.10 |
| długa lista parametrów (Long Parameter List) | wiele argumentów, często tego samego typu | 7.6, 7.11 |
| zlepki danych (Data Clumps) | te same wartości zawsze występują razem | 7.6 |
| obsesja typów prostych (Primitive Obsession) | pojęcia dziedziny zapisane jako liczby i napisy | 4.10, 6.3, 7.6 |

Rozrost następuje stopniowo. Każda zmiana dodaje kilka linii lub jeden parametr i sama w sobie wygląda rozsądnie, dlatego problem staje się widoczny dopiero po dłuższym czasie.

<p class="ref">M. Mäntylä, J. Vanhanen, C. Lassenius, „A Taxonomy and an Initial Empirical Study of Bad Smells in Code”, ICSM 2003</p>

---

## 1.4. Katalog zapachów: utrudnienia zmian i nadużycia obiektowości

Zapachy utrudniające zmianę (change preventers) sprawiają, że jedna zmiana wymaga edycji wielu miejsc albo jedno miejsce jest edytowane przy wielu niezwiązanych zmianach. Nadużycia obiektowości (object-orientation abusers) to niepełne lub niewłaściwe użycie mechanizmów obiektowych.

| Zapach | Opis | Punkt |
| --- | --- | --- |
| rozbieżne zmiany (Divergent Change) | jedna klasa zmienia się z wielu różnych powodów | 4.6, 7.3 |
| chirurgia śrutówką (Shotgun Surgery) | jedna zmiana wymaga poprawek w wielu klasach | 4.5, 7.4 |
| powtarzany switch (Repeated Switches) | to samo rozgałęzienie według typu w wielu miejscach | 6.1, 6.2 |
| odrzucony spadek (Refused Bequest) | podklasa nie używa odziedziczonych metod lub je blokuje | 5.2, 5.7 |
| pole tymczasowe (Temporary Field) | pole ma wartość tylko w niektórych sytuacjach | 4.6, 7.2 |

Rozbieżne zmiany i chirurgia śrutówką są swoimi przeciwieństwami. Pierwszy zapach oznacza wiele odpowiedzialności w jednym miejscu, drugi jedną odpowiedzialność rozproszoną po wielu miejscach.

---

## 1.4. Katalog zapachów: elementy zbędne i nadmierne powiązania

Elementy zbędne (dispensables) to kod, którego usunięcie uprościłoby system bez utraty funkcji. Nadmierne powiązania (couplers) to sytuacje, w których klasy zależą od siebie silniej, niż wymaga tego ich współpraca. W pierwotnej taksonomii Mäntyli łańcuch wywołań i pośrednik tworzą osobną grupę zapachów hermetyzacji (encapsulators), a późniejsze opracowania zaliczają je do nadmiernych powiązań.

| Zapach | Opis | Punkt |
| --- | --- | --- |
| powtórzony kod (Duplicated Code) | ta sama reguła zapisana w kilku miejscach | 7.4 |
| martwy kod (Dead Code) | kod, który nigdy nie jest wykonywany | usunięcie |
| spekulatywna ogólność (Speculative Generality) | abstrakcje dla potrzeb, które nie wystąpiły | 4.3, 5.6 |
| zazdrość o dane (Feature Envy) | metoda korzysta głównie z danych innej klasy | 4.5 |
| łańcuch wywołań (Message Chains) | klient przechodzi przez kolejne obiekty: `a.b().c().d()` | 4.5, 7.12 |
| pośrednik (Middle Man) | klasa tylko przekazuje wywołania dalej | 4.3, 7.12 |

Zapachy z tej grupy są często skutkiem wcześniejszych zmian. Kod staje się martwy po wyłączeniu funkcji, a pośrednik powstaje, gdy logika zostaje przeniesiona, ale dawna klasa pozostaje.

---

## 1.4. Rozpoznawanie zapachów w kodzie

```java
public String placeOrder(String customerId, String[] skus, int[] qty,
                         boolean express, boolean gift) {
    Object[] customer = Db.CUSTOMERS.get(customerId);
    double total = 0;
    for (int i = 0; i < skus.length; i++) total += Db.price(skus[i]) * qty[i];
    if (express) total += 19.9;
    if (total > 500 && "VIP".equals(customer[3])) total *= 0.9;
    Db.ORDERS.put(UUID.randomUUID().toString(),
                  new Object[] {customerId, skus, qty, total, gift});
    Mailer.send((String) customer[1], "Zamówienie przyjęte");
    return "OK";
}
```

Metoda ma pięć parametrów, w tym dwa logiczne (długa lista parametrów), a tablice `skus` i `qty` tworzą zlepek danych opisujący pozycje zamówienia. Klient i zamówienie są tablicami `Object[]` z polami dostępnymi przez indeks, a kwoty są typu `double`, który nie przechowuje dokładnie wartości dziesiętnych (obsesja typów prostych). Liczby 19.9, 500 i 0.9 nie mają nazw. Metoda łączy wycenę, zapis i powiadomienie, więc zmieni się przy zmianie cennika, bazy danych i treści wiadomości (rozbieżne zmiany). Zależności od `Db` i `Mailer` są ukryte w wywołaniach statycznych (punkt 7.1).

---

## 1.5. Metryki i podejście cel, pytanie, metryka

Metryka oprogramowania to liczbowa miara wybranej cechy kodu lub procesu jego wytwarzania, na przykład liczby ścieżek w metodzie albo czasu od zgłoszenia do wdrożenia. Nabiera znaczenia dopiero jako odpowiedź na pytanie wynikające z określonego celu. Victor Basili opisał tę zależność w podejściu cel, pytanie, metryka (Goal, Question, Metric): najpierw formułuje się cel, potem pytania, a na końcu dobiera metryki.

| Cel | Pytanie | Metryki |
| --- | --- | --- |
| mniej błędów w cenniku | które pliki często się zmieniają i są trudne do sprawdzenia | liczba zmian, złożoność, pokrycie zmienianego kodu |
| szybsze wdrożenia | na co czeka zmiana przed wdrożeniem | czas budowania i testów, czas do produkcji |
| niezależne zespoły | co zawsze zmienia się razem | współzmienność plików, cykle zależności |

<p class="ref">V. Basili, G. Caldiera, H. D. Rombach, „The Goal Question Metric Approach” (1994)</p>

---

## 1.5. Ograniczenia metryk

Każda metryka mierzy jedną, wąską cechę. Złożoność metody nie informuje, czy nazwy są zrozumiałe, a pokrycie testami nie informuje, czy testy sprawdzają wyniki. Wnioski wymagają zestawienia kilku metryk i porównania ich z wiedzą o systemie.

Metryka, która staje się celem, przestaje dobrze mierzyć. Zjawisko to nazywa się prawem Goodharta, od ekonomisty Charlesa Goodharta, który opisał je w odniesieniu do polityki pieniężnej. Gdy zespół jest rozliczany z osiągnięcia 80% pokrycia, najtańszym sposobem spełnienia wymogu jest pisanie testów, które wykonują kod bez sprawdzania wyników. Wskaźnik rośnie, a ochrona przed regresją pozostaje bez zmian.

Wartości tej samej metryki obliczone przez różne narzędzia często się różnią, bo narzędzia inaczej traktują na przykład operatory logiczne albo wyrażenia lambda. Dlatego porównuje się wyniki jednego narzędzia w czasie albo między częściami tego samego systemu, a nie z progami podawanymi w literaturze.

---

## 1.5. Złożoność cyklomatyczna

Thomas McCabe zdefiniował złożoność cyklomatyczną na grafie przepływu sterowania, w którym węzły są blokami instrukcji, a krawędzie możliwymi przejściami między nimi. Dla grafu o E krawędziach, N węzłach i P spójnych składowych wynosi ona V(G) = E - N + 2P. Dla pojedynczej metody wynik jest równy liczbie punktów decyzyjnych powiększonej o jeden.

```java
int loyaltyPoints(Order order) {
    int points = 0;
    if (order.total() > 100) points++;                      // decyzja 1
    if (order.isOnline()) points++;                         // decyzja 2
    for (OrderLine line : order.lines()) {                  // decyzja 3
        if (line.isPromoted() && !line.isFree()) points++;  // decyzje 4 i 5
    }
    return points;
}                                                           // V(G) = 5 + 1 = 6
```

Większość narzędzi liczy każdy operator `&&` i `||` jako osobną decyzję. V(G) jest liczbą liniowo niezależnych ścieżek (ścieżek bazowych), z których można złożyć każdą inną ścieżkę przez metodę, a więc liczbą testów potrzebnych do przejścia ich wszystkich. McCabe zalecał, by dla jednej procedury nie przekraczała 10.

<p class="ref">T. McCabe, „A Complexity Measure”, IEEE Transactions on Software Engineering, 1976</p>

---

## 1.5. Interpretacja złożoności cyklomatycznej

Złożoność cyklomatyczna rośnie liniowo z liczbą decyzji, natomiast liczba wszystkich możliwych przebiegów metody rośnie wykładniczo. Dziesięć kolejnych, niezależnych instrukcji `if` daje złożoność 11, ale 1024 różne przebiegi. Metryka określa więc liczbę testów potrzebnych do przejścia ścieżek bazowych, a nie liczbę wszystkich przebiegów, w których metoda może zachować się inaczej.

Gorzej opisuje trudność czytania kodu. Instrukcja `switch` z dziesięcioma przypadkami ma złożoność 11, choć jej zrozumienie nie sprawia trudności, bo przypadki są niezależne i ułożone jeden pod drugim. Trzy zagnieżdżone instrukcje `if` mają złożoność 4, ale czytelnik musi jednocześnie pamiętać wszystkie trzy warunki, żeby ustalić, kiedy wykona się najgłębiej położona instrukcja.

Wysoka wartość jest więc dobrym wskaźnikiem metod trudnych do przetestowania, a słabszym wskaźnikiem metod trudnych do zrozumienia. Tę drugą cechę lepiej opisuje złożoność poznawcza.

---

## 1.5. Złożoność poznawcza (Cognitive Complexity)

G. Ann Campbell z firmy SonarSource zaproponowała w 2017 roku miarę, która ma odzwierciedlać wysiłek potrzebny do zrozumienia kodu. Złożoność poznawczą oblicza się według trzech reguł:

1. Każda konstrukcja przerywająca liniowy przebieg kodu (`if`, `else`, pętla, `catch`, `switch`, sekwencja operatorów logicznych) dodaje 1.
2. Instrukcja warunkowa, pętla, `switch` lub `catch` zagnieżdżona w innej konstrukcji dodaje dodatkowo tyle, ile wynosi głębokość jej zagnieżdżenia.
3. Konstrukcje skracające zapis bez utraty czytelności nie zwiększają wyniku.

Instrukcja `switch` z dziesięcioma przypadkami ma złożoność poznawczą 1, a trzy zagnieżdżone instrukcje `if` mają 1 + 2 + 3 = 6. Proporcja jest odwrotna niż w złożoności cyklomatycznej i lepiej odpowiada doświadczeniu osób czytających kod. Metryka jest stosowana głównie w narzędziach SonarSource, a jej progi, podobnie jak progi innych metryk, są umowne.

<p class="ref">G. A. Campbell, „Cognitive Complexity: A new way of measuring understandability”, SonarSource, 2017</p>

---

## 1.5. Pokrycie kodu testami

Pokrycie kodu (code coverage) to odsetek kodu wykonanego podczas uruchamiania testów. Pokrycie linii (line coverage) liczy wykonane linie, a pokrycie gałęzi (branch coverage) sprawdza, czy każda decyzja została wykonana z wynikiem prawdziwym i fałszywym. Fragment `if (a) x(); y();` sprawdzony tylko dla `a == true` ma pełne pokrycie linii i połowiczne pokrycie gałęzi.

Pokrycie mówi, który kod został wykonany, ale nie mówi, czy test sprawdził wynik. Test bez asercji, który wywołuje całą usługę, daje wysokie pokrycie i nie wykrywa żadnego błędu. Jakość testów lepiej oceniają testy mutacyjne (mutation testing): narzędzie wprowadza do kodu drobne zmiany, na przykład zamienia `>` na `>=`, i sprawdza, czy któryś test kończy się niepowodzeniem. Zmiana niewykryta przez żaden test wskazuje brak sprawdzenia.

Przy pracy z kodem legacy liczy się pokrycie kodu, który ma zostać zmieniony. Średnie pokrycie całego systemu nie mówi, czy konkretna zmiana jest chroniona. Szczegóły omawia punkt 2.6.

---

## 1.5. Duplikacja tekstu a powtórzenie wiedzy

Narzędzia wykrywające duplikaty porównują tekst albo strukturę składniową kodu. Literatura nazywa powtórzone fragmenty kodu klonami i rozróżnia cztery ich typy:

| Typ | Czym różnią się kopie | Wykrywanie automatyczne |
| --- | --- | --- |
| 1 | tylko formatowaniem i komentarzami | proste |
| 2 | dodatkowo nazwami, typami i literałami | skuteczne |
| 3 | dodatkowo dodanymi, usuniętymi lub zmienionymi instrukcjami | częściowe |
| 4 | całym zapisem: ten sam wynik uzyskany innym kodem | bardzo ograniczone |

Kosztowne jest powtórzenie wiedzy, czyli reguły, którą przy zmianie trzeba poprawić w kilku miejscach jednocześnie (punkt 3.1). Reguła zapisana raz pętlą, a raz strumieniem jest klonem typu 4 i narzędzie jej nie wskaże. Zachodzi też sytuacja odwrotna: identyczne fragmenty mogą opisywać niezależne reguły, a ich połączenie wiąże to, co powinno zmieniać się osobno.

<p class="ref">C. K. Roy, J. R. Cordy, R. Koschke, „Comparison and Evaluation of Code Clone Detection Techniques and Tools: A Qualitative Approach”, Science of Computer Programming, 2009</p>

---

## 1.5. Metryki sprzężenia i spójności

Sprzężenie (coupling) to stopień, w jakim zmiana jednego elementu wymusza zmiany w innych. Robert Martin opisuje je dla modułu dwiema liczbami (w „Czystej architekturze” nazywa je fan-in i fan-out). Zależności przychodzące (afferent couplings, Ca) to liczba klas spoza modułu, które zależą od jego klas. Zależności wychodzące (efferent couplings, Ce) to liczba klas modułu, które zależą od klas spoza niego. Niestabilność I = Ce / (Ca + Ce) przyjmuje wartości od 0 do 1. Moduł o niestabilności bliskiej 0 ma wiele zależności przychodzących i prawie żadnych wychodzących, więc jego zmiana ma szeroki zasięg i powinna być rzadka.

Spójność (cohesion) to stopień, w jakim elementy klasy służą jednemu celowi. Metryka LCOM (Lack of Cohesion in Methods) Chidambera i Kemerera od liczby par metod bez wspólnego pola odejmuje liczbę par, które takie pole mają, a wynik ujemny zastępuje zerem. Wysoka wartość oznacza, że klasa składa się z grup metod pracujących na rozłącznych danych, a więc prawdopodobnie łączy kilka odpowiedzialności.

<p class="ref">R. C. Martin, „Czysta architektura”; S. Chidamber, C. Kemerer, „A Metrics Suite for Object Oriented Design”, IEEE Transactions on Software Engineering, 1994</p>

---

## 1.5. Historia zmian jako źródło metryk

Historia systemu kontroli wersji zawiera informacje, których nie da się odczytać z samego kodu. Liczba zmian każdego pliku w ostatnim roku pokazuje, gdzie koncentruje się praca zespołu:

```
git log --since="12 months ago" --name-only --format="" \
  | grep -v '^$' | sort | uniq -c | sort -rn | head -20
```

Zestawienie częstotliwości zmian ze złożonością wskazuje punkty zapalne (punkt 1.2). Plik złożony i często zmieniany jest dobrym kandydatem do poprawy. Plik złożony, ale niezmieniany, może poczekać.

Współzmienność (change coupling) zachodzi wtedy, gdy dwa pliki są regularnie zmieniane w tych samych commitach. Oznacza zależność także wtedy, gdy pliki się nie importują, na przykład gdy oba zawierają kopię tej samej reguły albo zależą od tego samego formatu danych. Analiza importów takiej zależności nie wykryje.

<p class="ref">A. Tornhill, „Your Code as a Crime Scene” (2015)</p>

---

## 1.6. Prawa ewolucji oprogramowania (Lehman)

Meir Lehman przez kilkadziesiąt lat badał rozwój dużych systemów, między innymi systemu operacyjnego OS/360 firmy IBM. Wyróżnił programy typu E, które działają w rzeczywistym otoczeniu i wspierają działalność ludzi. Wymagania wobec nich zmieniają się razem z otoczeniem: przepisami, rynkiem, organizacją pracy. Do tej kategorii należą prawie wszystkie systemy biznesowe.

Prawo ciągłej zmiany mówi, że program typu E musi być stale dostosowywany, w przeciwnym razie staje się coraz mniej przydatny. Prawo rosnącej złożoności mówi, że w miarę wprowadzania zmian złożoność systemu rośnie, chyba że wykonuje się pracę ukierunkowaną na jej utrzymanie lub zmniejszenie.

Zestawienie obu praw wyjaśnia, dlaczego kod pogarsza się także w kompetentnych zespołach. Zmiany są konieczne, a każda z nich dodaje złożoność. Złożoność maleje tylko dzięki pracy, która jest na to celowo przeznaczona.

<p class="ref">M. M. Lehman, „Programs, Life Cycles, and Laws of Software Evolution”, Proceedings of the IEEE, 1980</p>

---

## 1.6. Starzenie się oprogramowania (Parnas)

David Parnas opisał dwie przyczyny, dla których program, choć nie zużywa się fizycznie, z czasem traci wartość.

Pierwszą jest brak dostosowania (lack of movement). Otoczenie programu się zmienia: pojawiają się nowe wymagania, platformy i oczekiwania użytkowników. Program, który nie nadąża za tymi zmianami, staje się przestarzały, chociaż w jego kodzie nic się nie zmieniło.

Drugą jest chirurgia bez znajomości projektu (ignorant surgery). Zmiany wprowadzają osoby, które nie znają założeń pierwotnego projektu. Każda zmiana z osobna działa, ale razem naruszają strukturę: granice modułów się zacierają, a reguły trafiają w przypadkowe miejsca. Po wielu takich zmianach nikt nie rozumie już całości, także pierwotni autorzy.

Parnas zalecał projektowanie z myślą o przyszłych zmianach, zapisywanie założeń projektu i przeglądy zmian przez osoby, które te założenia znają. Te same środki stosuje się dziś w postaci zapisów decyzji (punkt 8.4) i przeglądów kodu (punkt 8.3).

<p class="ref">D. L. Parnas, „Software Aging”, ICSE 1994</p>

---

## 1.6. Przyczyny organizacyjne i techniczne

Decyzje projektowe opierają się na założeniach o wymaganiach, skali i podziale pracy. Gdy te założenia się zmieniają, rozwiązanie, które było rozsądne, przestaje pasować, chociaż nikt nie popełnił błędu.

Organizacja może nagradzać wyłącznie dostarczanie nowych funkcji. Przy stałej presji terminów praca nad strukturą kodu jest odkładana, a komponent bez wyznaczonego właściciela nie ma nikogo, kto by ją zaplanował.

Wiedza odchodzi razem z ludźmi. Jeżeli zasady działania systemu nie zostały zapisane w testach, nazwach i dokumentacji decyzji, następcy odtwarzają je z kodu, często błędnie.

Brak szybkich testów zmienia rachunek ryzyka. Zmiana wspólnej reguły może zepsuć wszystkie miejsca jej użycia, a bez testów nie da się tego sprawdzić. Skopiowanie reguły i zmiana kopii ograniczają ryzyko do jednego miejsca, więc z punktu widzenia programisty jest to decyzja racjonalna. W skali systemu prowadzi ona do powielenia wiedzy (punkt 3.1).

---

## 1.6. Entropia oprogramowania i analiza mechanizmu

Andrew Hunt i David Thomas opisali entropię oprogramowania, odwołując się do teorii wybitych szyb. Budynek, w którym długo nie wymienia się jednej wybitej szyby, szybko popada w ruinę, bo widoczne zaniedbanie sygnalizuje, że nikt o niego nie dba. W kodzie działa ten sam mechanizm: programista, który widzi wokół skopiowane reguły i nieopisane obejścia, dopisuje kolejne, bo utrzymywanie porządku w jednym miejscu wydaje się bezcelowe.

Analiza przyczyn słabej jakości kodu dotyczy więc mechanizmu, a nie osób. Stwierdzenie, że ktoś skopiował kod, kończy ją zbyt wcześnie. Dalsza analiza ustala, dlaczego kopiowanie było najszybszą lub najbezpieczniejszą drogą, czy wspólna reguła miała właściciela i testy, czy podział repozytoriów lub zespołów utrudniał współdzielenie kodu i jaka zmiana sposobu pracy zapobiegnie powtórzeniu sytuacji.

Refaktoryzacja usuwa skutki. Jeżeli mechanizm, który je wytworzył, działa dalej, ten sam problem pojawi się w innym miejscu systemu.

<p class="ref">A. Hunt, D. Thomas, „Pragmatyczny programista”</p>

---

## 1.7. Refaktoryzacja, przepisanie i modernizacja

Refaktoryzacja (refactoring) to zmiana wewnętrznej struktury programu, która ułatwia jego zrozumienie i obniża koszt dalszych zmian, nie zmieniając zachowania obserwowalnego (punkt 2.1). Przeprowadza się ją małymi krokami, z których każdy pozostawia działający system.

Przepisanie (rewrite) to zbudowanie nowej implementacji, która ma zastąpić dotychczasową. Nowy kod nie dziedziczy automatycznie reguł starego systemu, zarówno opisanych, jak i ukrytych, ani poprawek gromadzonych latami. Każde zachowanie trzeba odnaleźć, sprawdzić i przenieść albo świadomie odrzucić.

Modernizacja jest pojęciem najszerszym. Obejmuje zmianę platformy, migrację danych, zastąpienie części systemu gotowym produktem, wycofanie nieużywanych funkcji, a także refaktoryzację i przepisanie wybranych części.

Wybór drogi zaczyna się od mierzalnego celu, na przykład skrócenia wdrożenia nowej reguły cenowej z trzech tygodni do trzech dni. Cel sformułowany jako „nowoczesny system” nie pozwala ustalić, kiedy został osiągnięty, ani porównać kosztów różnych dróg.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2, rozdz. 2</p>

---

## 1.7. Ryzyka przepisania systemu

Przepisanie obiecuje pozbycie się wszystkich problemów naraz. Jego ryzyka wynikają z kilku mechanizmów.

Stary system zawiera reguły, których nikt nie opisał: obsługę nietypowych danych, poprawki po dawnych awariach, zachowania, na których polegają inne systemy. Joel Spolsky, omawiając przepisanie przeglądarki Netscape, zwrócił uwagę, że nieelegancki kod często zawiera wiedzę zdobytą przy naprawianiu błędów, która w nowej wersji przepada.

Przepisywany system jest celem ruchomym. W czasie budowy nowej wersji stara nadal się zmienia, więc nowa musi nadrabiać zaległości. Korzyść pojawia się dopiero po przełączeniu, a moment przełączenia trudno przewidzieć.

Fred Brooks opisał efekt drugiego systemu (second-system effect): projektant drugiej wersji systemu ma skłonność do umieszczenia w niej wszystkich pomysłów odłożonych przy pierwszej. Nowa wersja staje się przez to większa i bardziej złożona, niż wymaga problem.

<p class="ref">J. Spolsky, „Things You Should Never Do, Part I” (2000); F. P. Brooks, „Mityczny osobomiesiąc”</p>

---

## 1.7. Strategie pośrednie

Wybór nie ogranicza się do pozostawienia systemu bez zmian albo przepisania go w całości. Między tymi skrajnościami istnieje kilka strategii, a w jednym systemie można stosować różne strategie dla różnych modułów.

| Strategia | Kiedy pasuje | Główne ryzyko |
| --- | --- | --- |
| pozostawienie | obszar stabilny, krótki planowany czas życia | przeoczenie zmiany planów |
| stabilizacja (testy, monitoring) | nie wiadomo dokładnie, co system robi | koszt struktury pozostaje |
| refaktoryzacja lokalna | zachowanie jest wartościowe | regresja przy słabych testach |
| opakowanie interfejsem | wnętrze stabilne, potrzebna granica | utrwalenie starego modelu |
| stopniowe zastępowanie (punkt 8.1) | system duży i krytyczny | stan przejściowy trwa bez końca |
| pełne przepisanie | mały zakres, dobrze opisane zachowanie | utrata ukrytych reguł |

---

## 1.7. Kryteria wyboru między zmianą stopniową a przepisaniem

Wybór zależy od kilku cech systemu i jego otoczenia:

| Kryterium | Za zmianą stopniową | Za przepisaniem |
| --- | --- | --- |
| zachowanie | wartościowe, ale słabo opisane | opisane albo w większości zbędne |
| zakres | duży, wiele integracji | mały, jasny kontrakt |
| platforma | istnieje ścieżka aktualizacji | brak wsparcia i ścieżki aktualizacji |
| wiedza | zapisana głównie w kodzie i danych | opisana, eksperci dostępni |
| ciągłość działania | systemu nie można zatrzymać | możliwa praca równoległa i powrót |
| ekonomia | nowe funkcje są potrzebne w trakcie prac | utrzymanie kosztuje więcej niż wymiana |

Kryteria nie mają równej wagi. Jeden warunek, na przykład koniec wsparcia platformy połączony z wymaganiami bezpieczeństwa, może przeważyć nad pozostałymi. Tabela porządkuje dyskusję, a decyzję podejmuje się po oszacowaniu pełnych kosztów obu dróg.

---

## 1.7. Pełny koszt przepisania

Szacunki przepisania często obejmują tylko napisanie nowego kodu. Pełny koszt zawiera także:

- odtworzenie wymagań, w tym reguł znanych tylko z kodu i danych,
- utrzymanie i rozwój starego systemu przez cały czas prac,
- migrację danych wraz z ich czyszczeniem i weryfikacją,
- odtworzenie integracji z innymi systemami,
- testy wydajności, bezpieczeństwa i zgodności z przepisami,
- okres równoległego działania obu systemów, szkolenia użytkowników i wyłączenie starego systemu.

Na słabe uzasadnienie decyzji o przepisaniu wskazują: motywacja oparta na niechęci do starego kodu albo na chęci użycia nowej technologii, brak planu migracji danych i wycofania, korzyść dostępna dopiero po latach oraz pozostawienie bez zmian przyczyn organizacyjnych, które doprowadziły do obecnego stanu (punkt 1.6).

---

## 1.7. Sytuacje uzasadniające wymianę

Sama refaktoryzacja nie wystarcza, gdy przeszkoda leży poza strukturą kodu. Dotyczy to platformy, która nie spełnia wymagań bezpieczeństwa lub skali i nie ma ścieżki aktualizacji, procesu biznesowego zmienionego tak bardzo, że stary model danych przestał go opisywać, oraz komponentu, którego dostawca zakończył wsparcie.

Nawet w tych sytuacjach wymiana rzadko musi obejmować cały system. Zwykle wystarcza zastąpienie elementu, który jest źródłem problemu. Technika figowca dusiciela (punkt 8.1) pozwala przenosić kolejne funkcje ze starego systemu do nowego tak, że każdy etap trafia na produkcję i przynosi korzyść przed zakończeniem całości.

Stopniowe zastępowanie także ma koszt. Przez cały okres przejściowy działają dwa systemy, a jeśli prace zostaną przerwane, stan przejściowy może pozostać na stałe. Dlatego plan wymiany określa kolejność etapów i kryteria wyłączenia starych części.

---

## 1.7. Decyzja jako hipoteza

Decyzja o strategii opiera się na niepełnej wiedzy, dlatego traktuje się ją jak hipotezę, którą można sprawdzić i zmienić. Procedura obejmuje sześć kroków:

1. Nazwij problem, mierzalny wynik i zachowania, których nie wolno zmienić.
2. Zbierz dane o zmianach, awariach, platformie i integracjach (punkt 1.2).
3. Rozważ co najmniej trzy strategie, w tym pozostawienie systemu bez zmian.
4. Oszacuj pełny koszt przejścia, łącznie z wyłączeniem starej wersji.
5. Sprawdź największą niewiadomą krótkim eksperymentem z ustalonym limitem czasu, na przykład przeniesieniem jednej funkcji.
6. Zapisz założenia, warunki przerwania i termin ponownej oceny (punkt 8.4).

Rozważenie co najmniej trzech strategii zapobiega sprowadzeniu decyzji do wyboru między dwiema skrajnościami. Warunki przerwania ustalone z góry pozwalają zatrzymać przedsięwzięcie, zanim poniesione już nakłady zaczną przesądzać o kontynuacji (efekt kosztów utopionych, sunk cost). Dla dużego, działającego systemu najczęściej wybiera się małe, odwracalne kroki, opisane w części 8.

---

<!-- _class: part -->
# Część 2. Fundamenty refaktoryzacji

Definicja refaktoryzacji, sposób jej prowadzenia i testy, które pozwalają sprawdzić, że zachowanie programu się nie zmieniło

---

## 2. Zakres części

Refaktoryzacja wymaga dwóch rzeczy: jasnego kryterium, co wolno zmienić, i sposobu sprawdzenia, że to kryterium zostało dotrzymane. Pierwsze dwa punkty tej części definiują refaktoryzację i opisują sposób pracy, który ogranicza ryzyko pomyłki. Kolejne dotyczą testów jako narzędzia sprawdzania oraz technik, które pozwalają objąć testami kod do tego nieprzygotowany.

| Punkt | Zagadnienie |
| --- | --- |
| 2.1 | definicja refaktoryzacji, zachowanie obserwowalne, cel i moment refaktoryzacji |
| 2.2 | dwa kapelusze, praca małymi krokami, automatyczne refaktoryzacje |
| 2.3 i 2.4 | rola testów, cechy dobrego testu, piramida testów i strategia testowania |
| 2.5 i 2.6 | obiekty zastępcze, pokrycie kodu i testy mutacyjne |
| 2.7 i 2.8 | testy charakteryzujące, wynik wzorcowy, szwy i rozrywanie zależności |

---

## 2.1. Definicja refaktoryzacji

Termin refaktoryzacja (refactoring) pojawia się w pracach Williama Opdyke'a i Ralpha Johnsona z około 1990 roku, a systematycznie opisała go rozprawa doktorska Opdyke'a z 1992 roku. Upowszechniła go książka Martina Fowlera, który podaje dwie definicje. Pojedyncza refaktoryzacja (w oryginale rzeczownik refactoring) to zmiana wewnętrznej struktury oprogramowania, która ułatwia jego zrozumienie i obniża koszt modyfikacji, nie zmieniając jego zachowania obserwowalnego. Refaktoryzacja jako czynność (czasownik refactor) to przebudowa oprogramowania przez zastosowanie serii takich zmian, także bez zmiany zachowania obserwowalnego.

Z definicji wynikają dwa warunki. Pierwszy dotyczy wyniku: po refaktoryzacji program robi to samo co przed nią. Drugi dotyczy przebiegu: przekształcenie składa się z małych kroków, z których każdy zachowuje działanie programu. Fowler zaznacza, że praca, w trakcie której system przez kilka dni nie działał, nie była refaktoryzacją, nawet jeśli program po jej zakończeniu działa tak samo jak przedtem.

Od optymalizacji wydajności, która również nie zmienia zachowania, refaktoryzację odróżnia cel. Refaktoryzacja ma uczynić kod łatwiejszym do zrozumienia. Optymalizacja często czyni go trudniejszym.

<p class="ref">W. Opdyke, „Refactoring Object-Oriented Frameworks”, University of Illinois (1992); M. Fowler, „Refaktoryzacja”, wyd. 2, rozdz. 2</p>

---

## 2.1. Zachowanie obserwowalne

Zachowanie obserwowalne (observable behavior) obejmuje wszystko, co może zauważyć kod wywołujący daną metodę albo otoczenie programu: użytkownik, inny system, baza danych. Test, który sprawdza tylko część tych skutków, nie wykryje zmiany w pozostałych.

| Rodzaj skutku | Przykład |
| --- | --- |
| zwracana wartość | kwota faktury `1230.00` |
| wyjątki | typ, komunikat i moment zgłoszenia błędu dla nieznanego klienta |
| stan po operacji | po odrzuceniu płatności zamówienie pozostaje nieopłacone |
| komunikacja z innymi systemami | jedno obciążenie karty, a po nim jedna wiadomość e-mail |
| dane zapisane na zewnątrz | wiersz w bazie danych, nagłówek pliku CSV |
| zależność od otoczenia | separator dziesiętny zależny od ustawień regionalnych |

Kolejność skutków też należy do zachowania. Wiadomość wysłana przed obciążeniem karty, a nie po nim, informuje klienta o płatności, która mogła się nie udać.

---

## 2.1. Granica między strukturą a zachowaniem

Do struktury wewnętrznej należą metody prywatne, podział kodu na klasy, nazwy zmiennych lokalnych i kolejność obliczeń bez skutków zewnętrznych, o ile nie zmienia wyniku (w arytmetyce zmiennoprzecinkowej zmiana kolejności dodawania może go zmienić). Te elementy refaktoryzacja może zmieniać dowolnie. Wyjątkiem są nazwy, po które sięga refleksja, serializacja albo plik konfiguracyjny. Dla takiego mechanizmu nazwa pola jest częścią danych, więc jej zmiana zmienia format zapisu.

Granica zależy też od tego, kto korzysta z kodu. Metoda publiczna używana tylko wewnątrz jednego modułu może zmienić sygnaturę, jeżeli wszystkie miejsca wywołania zmieniają się w tym samym kroku. Ta sama zmiana w bibliotece używanej przez inne zespoły narusza ich kod, którego nie da się poprawić razem z biblioteką.

Czas wykonania i zużycie pamięci zwykle nie są zaliczane do zachowania. Fowler dopuszcza, że refaktoryzacja chwilowo spowolni program, a wydajność poprawia się osobno, po zmierzeniu, które miejsca rzeczywiście ją ograniczają. Wyjątkiem są systemy, w których czas odpowiedzi jest wymaganiem z określonym limitem.

---

## 2.1. Refaktoryzacja a inne rodzaje zmian

| Zmiana | Czy jest refaktoryzacją |
| --- | --- |
| zmiana nazwy metody prywatnej | tak |
| wyodrębnienie fragmentu obliczeń do metody | tak |
| poprawienie błędnego zaokrąglenia | nie, celowo zmienia wynik |
| zamiana typu kwot z `double` na `BigDecimal` | zwykle nie, część wyników różni się o grosz |
| dodanie pamięci podręcznej | nie, to optymalizacja, która może zwracać nieaktualne dane |
| napisanie klasy od nowa | nie, to nowa implementacja |
| zmiana nazwy metody w publicznej bibliotece bez zachowania starej nazwy | nie, to zmiana interfejsu programistycznego (API) |

O tym, czy zmiana jest refaktoryzacją, decydują jej skutek, cel i przebieg opisane w definicji. Narzędzie nie ma tu znaczenia: polecenie z menu „Refactor” w IDE może zmienić zachowanie, a ręczna edycja może je zachować. Warunkiem koniecznym jest to, że klient kodu nie widzi żadnej różnicy w zachowaniu.

---

## 2.1. Cel i moment refaktoryzacji

Uzasadnieniem refaktoryzacji jest następna zmiana, którą po niej można wprowadzić szybciej i z mniejszym ryzykiem błędu. Fowler wyróżnia kilka sytuacji, w których refaktoryzacja się opłaca:

- refaktoryzacja przygotowawcza (preparatory refactoring), wykonywana tuż przed dodaniem funkcji, żeby nowa funkcja pasowała do struktury kodu,
- refaktoryzacja dla zrozumienia (comprehension refactoring), w której programista zapisuje w kodzie to, czego dowiedział się podczas czytania, na przykład nadając zmiennej trafną nazwę,
- drobne porządki przy okazji (litter-pickup refactoring), gdy zauważony problem da się usunąć od razu,
- refaktoryzacja planowana jako osobne zadanie, którą Fowler uważa za uzasadnioną głównie wtedy, gdy bieżąca refaktoryzacja była zaniedbywana.

Kent Beck streścił refaktoryzację przygotowawczą zaleceniem, żeby najpierw sprawić, by zmiana była łatwa, a potem wprowadzić łatwą zmianę. Wielomiesięczny projekt, w którym zespół wyłącznie porządkuje kod, trudno uzasadnić, bo długo nie przynosi widocznej korzyści, a kod wokół niego w tym czasie się zmienia.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2, rozdz. 2</p>

---

## 2.2. Dwa kapelusze

Fowler opisuje metaforę Kenta Becka, która dzieli pracę programisty na dwa rodzaje. W kapeluszu dodawania funkcji programista zmienia zachowanie programu: dopisuje nowe możliwości i testy, które je opisują, ale nie przebudowuje istniejącego kodu. W kapeluszu refaktoryzacji zmienia wyłącznie strukturę. Nie dodaje funkcji, nie dopisuje testów (chyba że odkryje brak testu dla istniejącego zachowania) i zmienia testy tylko wtedy, gdy wymaga tego zmiana interfejsu.

Kapelusze zmienia się często, nawet co kilka minut, ale w danej chwili nosi się jeden. Rozdzielenie wynika ze sposobu sprawdzania poprawności. W kapeluszu refaktoryzacji poprawność potwierdzają niezmienione testy: przechodziły przed zmianą i muszą przechodzić po niej. W kapeluszu dodawania funkcji pojawiają się nowe testy, które początkowo nie przechodzą.

Jeżeli obie czynności zachodzą jednocześnie, nieudany test może oznaczać zarówno błąd w nowej funkcji, jak i niezamierzoną zmianę istniejącego zachowania. Programista nie wie, której z tych przyczyn szukać.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2, rozdz. 2</p>

---

## 2.2. Znany stan wyjściowy

Refaktoryzację zaczyna się od stanu, w którym wiadomo, że wszystko działa: kod buduje się w powtarzalny sposób, wszystkie testy przechodzą, a w repozytorium jest zapisany punkt, do którego można wrócić. Tylko w takim stanie nieudany test ma jednoznaczne znaczenie: przyczyną jest ostatnia zmiana.

Test, który od dawna nie przechodzi, nie wykryje nowego błędu w sprawdzanym kodzie, bo jego wynik i tak się nie zmieni. Przed rozpoczęciem pracy taki test naprawia się albo jawnie wyłącza z opisem przyczyny. Podobny problem stwarza test niestabilny (flaky test), który przy tym samym kodzie raz przechodzi, a raz nie. Każde jego niepowodzenie trzeba badać, więc zespół szybko przestaje zwracać uwagę na nieudane testy, także te, które sygnalizują prawdziwy błąd.

Przed rozpoczęciem pracy ustala się też jej zakres: które klasy zostaną zmienione i jaki stan oznacza koniec. Bez tego refaktoryzacja rozrasta się na kolejne pliki, a zmiany coraz trudniej przejrzeć i cofnąć.

---

## 2.2. Cykl pracy z dwoma kapeluszami

1. Refaktoryzacja przygotowawcza: przebuduj kod tak, żeby nowa funkcja miała w nim miejsce. Testy przechodzą przed zmianą i po niej.
2. Zmiana kapelusza: napisz test nowego wymagania. Test nie przechodzi.
3. Dodaj funkcję. Nowy test przechodzi, pozostałe nadal przechodzą.
4. Zmiana kapelusza: uporządkuj kod napisany w kroku 3. Testy przechodzą.

Kroki 2-4 odpowiadają cyklowi „czerwony, zielony, refaktoryzacja” z programowania sterowanego testami (Test-Driven Development) opisanego przez Kenta Becka. Krok 1 dodaje do niego przygotowanie istniejącego kodu, które w systemach legacy zajmuje zwykle najwięcej czasu.

Każdy etap trafia do osobnego commita: refaktoryzacja przygotowawcza (krok 1), nowa funkcja razem z jej testem (kroki 2 i 3) i porządkowanie (krok 4). Recenzent ocenia każdy z nich według innego kryterium: zachowania bez zmian albo poprawności nowego zachowania. Z tego samego powodu refaktoryzacji nie łączy się z formatowaniem całego pliku: setki zmienionych linii ukrywają te kilka, które zmieniają działanie.

<p class="ref">K. Beck, „Test-Driven Development: By Example” (2002)</p>

---

## 2.2. Pętla małych kroków

1. Wykonaj najmniejszą zmianę, która przybliża do celu, najlepiej automatyczną refaktoryzacją w IDE.
2. Skompiluj kod i uruchom szybkie testy zmienianego fragmentu.
3. Przejrzyj różnicę i zapisz ją w repozytorium.
4. Powtórz. Co kilka kroków uruchom pełny zestaw testów.

Mały krok ogranicza koszt błędu. Jeżeli po kroku test przestaje przechodzić, przyczyną jest ostatnia zmiana, obejmująca kilka linii. Taki krok cofa się i wykonuje ponownie, ostrożniej albo w mniejszych częściach. Po dniu pracy bez sprawdzania ta sama awaria ma dziesiątki możliwych przyczyn, a jej wyszukanie może trwać dłużej niż cała refaktoryzacja.

Pracę przerywa się i wraca do ostatniego dobrego stanu, gdy nie wiadomo, czy nieudany test oznacza błąd, albo gdy zmiany narastają szybciej niż ich zrozumienie. Błędu w istniejącym zachowaniu, który wyjdzie na jaw podczas refaktoryzacji, nie poprawia się w jej trakcie. Zapisuje się go i przekazuje właścicielowi reguły, czyli osobie odpowiedzialnej za jej treść, bo poprawka jest zmianą zachowania.

---

## 2.2. Automatyczne refaktoryzacje i ich granice

IDE przeprowadza refaktoryzacje na modelu programu: zna deklaracje, typy i wszystkie odwołania do danego symbolu. Zmiana nazwy metody poleceniem IDE poprawia wszystkie jej wywołania i pomija identyczne napisy, które dotyczą innych elementów. Edycja typu „znajdź i zamień” działa na tekście i tych przypadków nie rozróżnia. Dlatego automatyczne refaktoryzacje są szybsze i bezpieczniejsze od ręcznych, szczególnie w kodzie bez testów.

Model programu obejmuje jednak tylko kod źródłowy projektu. Nazwy zapisane jako tekst w plikach konfiguracji, szablonach widoków, zapytaniach SQL, dokumentach JSON i wywołaniach przez refleksję IDE zmienia co najwyżej przez dopasowanie napisu, czyli bez gwarancji poprawności. Nazw używanych w systemach innych zespołów nie widzi wcale. Zmiana nazwy pola w klasie serializowanej do JSON zmienia format danych, choć IDE uzna ją za bezpieczną.

Narzędzia różnią się też dokładnością analizy, a przy niejednoznacznych przypadkach część operacji pozostawia decyzję programiście. Dlatego wynikową różnicę przegląda się także po refaktoryzacji wykonanej automatycznie.

---

## 2.3. Kod legacy i siatka bezpieczeństwa

Michael Feathers definiuje kod legacy jako kod bez testów. Definicja pomija wiek i styl kodu, a uwzględnia jedno: czy skutek zmiany da się sprawdzić. Kod bez testów zmienia się według schematu, który Feathers nazywa „edytuj i módl się” (edit and pray). Programista analizuje kod, ostrożnie wprowadza zmianę i liczy na to, że niczego nie zepsuł. Alternatywą jest schemat „pokryj i modyfikuj” (cover and modify): najpierw objąć zmieniany fragment testami, a potem go zmieniać.

Testy pełnią w tym schemacie funkcję siatki bezpieczeństwa. Błędom nie zapobiegają, ale wykrywają je w chwili, gdy przyczyna jest świeża i ogranicza się do ostatniego kroku. Na tej informacji zwrotnej opiera się praca małymi krokami (punkt 2.2).

Refaktoryzacja i testy zależą od siebie w obie strony. Testy umożliwiają bezpieczną refaktoryzację, a refaktoryzacja, która rozdziela zależności, umożliwia pisanie szybkich i precyzyjnych testów.

<p class="ref">M. Feathers, „Praca z zastanym kodem”, przedmowa i rozdz. 2</p>

---

## 2.3. Znaczenie przechodzących testów

Zestaw testów, który przechodzi, dowodzi tylko tego, że żaden test nie zauważył różnicy w tym, co sprawdza. O przypadkach bez testów nie mówi nic. Program może zmienić zachowanie w obszarze, którego żaden test nie wywołuje, albo w skutku, którego wywołany test nie sprawdza.

Dlatego ocena bezpieczeństwa zmiany łączy kilka źródeł informacji. Kompilator wykrywa niezgodności typów i brakujące odwołania. Testy jednostkowe i integracyjne wykrywają zmiany w sprawdzanych skutkach. Przegląd kodu pozwala zauważyć zmiany, których testy nie obejmują. Monitorowanie po wdrożeniu ujawnia skutki, których nikt nie przewidział.

Czułość testu można sprawdzić bezpośrednio. Wprowadza się celowo błąd w chronionym kodzie, na przykład zamienia `>` na `>=`, i sprawdza, czy test przestaje przechodzić. Jeżeli przechodzi nadal, tego miejsca nie chroni. Zautomatyzowaną wersją tej metody są testy mutacyjne (punkt 2.6).

---

## 2.3. Testowanie zachowania a testowanie implementacji

Test może sprawdzać zachowanie obserwowalne albo szczegóły implementacji: wywołania metod pomocniczych, liczbę wywołań wewnętrznych współpracowników, kolejność kroków bez znaczenia dla wyniku. Test drugiego rodzaju przestaje przechodzić po poprawnej refaktoryzacji, choć zachowanie się nie zmieniło. Taki wynik nazywa się fałszywym alarmem (false positive).

Fałszywe alarmy szkodzą na dwa sposoby. Każdy wymaga przeanalizowania i poprawienia testu, więc refaktoryzacja drożeje. Po kilku takich przypadkach zespół przestaje traktować nieudany test jako sygnał błędu i poprawia testy bez analizy, a wtedy przepuszcza także prawdziwe regresje.

Test sprawdza więc kod przez najwęższą granicę, która jest stabilna, czyli nie zmienia się podczas refaktoryzacji. W dobrze zaprojektowanym kodzie bywa nią publiczny interfejs klasy. W kodzie legacy często dopiero cały przypadek użycia, bo granice między klasami będą się jeszcze przesuwać.

<p class="ref">V. Khorikov, „Unit Testing Principles, Practices, and Patterns” (2020)</p>

---

## 2.3. Cechy dobrego testu

Vladimir Khorikov opisuje jakość testu za pomocą czterech cech:

| Cecha | Znaczenie |
| --- | --- |
| ochrona przed regresją (protection against regressions) | test wykrywa błędy wprowadzone do kodu |
| odporność na refaktoryzację (resistance to refactoring) | test nie zgłasza błędu, gdy zachowanie się nie zmieniło |
| szybka informacja zwrotna (fast feedback) | test wykonuje się na tyle szybko, że uruchamia się go po każdym kroku |
| łatwość utrzymania (maintainability) | test jest krótki, czytelny i prosty do uruchomienia |

Trzech pierwszych cech nie da się jednocześnie zmaksymalizować. Test całego systemu dobrze chroni przed regresją, ale jest wolny. Test jednej klasy jest szybki, ale obejmuje mniej kodu. Odporności na refaktoryzację Khorikov nie traktuje jako przedmiotu kompromisu, bo test bez niej traci wiarygodność. Wybór dotyczy więc proporcji między ochroną przed regresją a szybkością informacji zwrotnej. Łatwość utrzymania jest od nich w dużej mierze niezależna.

<p class="ref">V. Khorikov, „Unit Testing Principles, Practices, and Patterns” (2020)</p>

---

## 2.3. Miejsce zmiany i miejsce testowania

Feathers proponuje dla zmian w kodzie bez testów stałą procedurę (legacy code change algorithm):

1. Wskaż miejsca, które trzeba zmienić (change points).
2. Znajdź miejsca testowania (test points), czyli miejsca, w których można wywołać kod i zaobserwować skutek zmiany.
3. Rozerwij zależności, które nie pozwalają uruchomić kodu w teście.
4. Napisz testy.
5. Wprowadź zmianę i zrefaktoryzuj kod.

Miejsce zmiany i miejsce testowania nie muszą się pokrywać. Metodę prywatną można wywołać tylko przez metodę publiczną, która z niej korzysta, a jej skutek bywa widoczny dopiero w bazie danych albo w wysłanej wiadomości. Na początku zabezpiecza się więc zwykle szerszy fragment, przez dostępne miejsce testowania, a dokładniejsze testy dopisuje się, gdy struktura kodu na to pozwoli. Krok 3 opisuje punkt 2.8, a krok 4 dla kodu o nieznanym zachowaniu punkt 2.7.

<p class="ref">M. Feathers, „Praca z zastanym kodem”, rozdz. 2</p>

---

## 2.4. Piramida testów

Mike Cohn opisał piramidę testów jako model proporcji między rodzajami testów automatycznych. Podstawę piramidy stanowią liczne testy jednostkowe. Środek tworzą testy usług, które sprawdzają logikę aplikacji z pominięciem interfejsu użytkownika. Wierzchołek to nieliczne testy przez interfejs użytkownika.

Kształt piramidy wynika z kosztów. Im szerszy zakres testu, tym dłużej trwa jego wykonanie, tym więcej elementów trzeba przygotować do jego uruchomienia i tym częściej kończy się niepowodzeniem z przyczyn niezwiązanych z kodem, na przykład z powodu opóźnienia sieci. Nieudany test szeroki informuje, że błąd jest gdzieś w systemie. Nieudany test jednostkowy wskazuje konkretną regułę.

Piramida nie określa liczbowych proporcji, wskazuje tylko kierunek: więcej testów małych i szybkich, mniej szerokich i kosztownych. W kodzie legacy często występuje układ odwrotny, z przewagą wolnych testów całego systemu, bo tylko takie testy da się napisać bez zmiany kodu.

<p class="ref">M. Cohn, „Succeeding with Agile” (2009); M. Fowler, „TestPyramid”, martinfowler.com</p>

---

## 2.4. Rodzaje testów według zakresu

| Rodzaj | Co sprawdza | Czego nie wykryje |
| --- | --- | --- |
| jednostkowy | regułę w klasie lub grupie klas, bez bazy i sieci | błędów na styku z bazą, siecią, plikami |
| komponentowy | moduł przez jego interfejs, z zastąpionymi systemami zewnętrznymi | błędów w użyciu prawdziwej technologii |
| integracyjny | zapytania, mapowanie danych, konfigurację z prawdziwą bazą lub usługą | błędów w przebiegu całego procesu |
| kontraktowy (między systemami) | zgodność formatu i znaczenia komunikatów między dwoma systemami | błędów w logice każdego z systemów i w przebiegu całego procesu |
| systemowy (end-to-end) | najważniejsze scenariusze całego systemu | dokładnego miejsca błędu; jest wolny i podatny na zakłócenia |

Nazwy rodzajów testów nie są ujednolicone. Ten sam test jeden zespół nazwie jednostkowym, a inny integracyjnym. Dlatego test lepiej opisywać jego cechami: zakresem, czasem wykonania, powtarzalnością i rodzajem błędu, który ma wykryć.

---

## 2.4. Dobór testu do rodzaju zmiany

Test dobiera się do rodzaju błędu, który zmiana może wprowadzić.

| Rodzaj zmiany | Test, który ją sprawdzi |
| --- | --- |
| czyste obliczenie bez wejścia i wyjścia | testy jednostkowe dla przykładów i wartości granicznych |
| odwzorowanie danych w bazie lub w formacie pliku | test integracyjny z prawdziwą bazą lub formatem |
| kolejność skutków ubocznych | test, który rejestruje wywołania razem z ich kolejnością |
| publiczny interfejs używany przez inne systemy | testy kontraktowe między systemami albo testy po stronie klientów |
| konfiguracja i składanie aplikacji z części | test, który uruchamia całą aplikację |

Test jednostkowy z obiektem zastępczym (punkt 2.5) w miejscu bazy nie wykryje błędu w zapytaniu SQL, bo zapytanie w ogóle się nie wykonuje. Test systemowy wykryje ten błąd, ale nie wskaże jego miejsca.

---

## 2.4. Strategia testowania kodu legacy

Zbudowanie pełnej piramidy testów dla istniejącego systemu przed rozpoczęciem zmian jest zwykle niewykonalne i niepotrzebne. Testy pisze się tam, gdzie planowana jest najbliższa zmiana, w zakresie potrzebnym do jej zabezpieczenia. Obszary, których nikt nie zmienia, mogą pozostać bez testów.

Pierwszy test w kodzie legacy bywa szeroki, bo kod da się uruchomić bez modyfikacji tylko przez interfejs użytkownika, punkt końcowy HTTP albo plik wynikowy. Taki test jest wolny, ale pozwala bezpiecznie wprowadzić pierwsze szwy (punkt 2.8). Po ich wprowadzeniu powstają testy węższe i szybsze, a test szeroki zostaje tylko wtedy, gdy chroni coś, czego węższe nie sprawdzają, na przykład konfigurację aplikacji. Błąd wykryty testem szerokim odtwarza się najmniejszym możliwym testem.

Testy uruchamia się od najszybszych: testy zmienianego fragmentu po każdym kroku, testy modułu przed commitem, testy integracyjne i systemowe w potoku ciągłej integracji. W kodzie legacy kształt piramidy powstaje stopniowo, w miarę postępu refaktoryzacji.

---

## 2.5. Obiekty zastępcze (Test Doubles)

Obiekt zastępczy (test double) to obiekt, który w teście zajmuje miejsce prawdziwego współpracownika testowanego kodu, na przykład repozytorium bazy danych, bramki płatności albo serwera poczty. Nazwa nawiązuje do dublera kaskaderskiego (stunt double), który zastępuje aktora w niebezpiecznych scenach. Gerard Meszaros wprowadził ją jako wspólną nazwę wszystkich rodzajów takich obiektów.

Prawdziwy współpracownik bywa wolny (baza danych), niedostępny w środowisku testowym (zewnętrzna usługa), niedeterministyczny (zegar, generator liczb losowych) albo wywołuje skutki, na które test nie może sobie pozwolić (obciążenie karty, wiadomość do klienta). Obiekt zastępczy usuwa te przeszkody. Pozwala też wywołać sytuacje trudne do uzyskania z prawdziwym komponentem, na przykład awarię połączenia w połowie operacji.

Warunkiem użycia obiektu zastępczego jest szew: testowany kod musi otrzymywać współpracownika z zewnątrz, zamiast tworzyć go samodzielnie (punkt 2.8).

<p class="ref">G. Meszaros, „xUnit Test Patterns: Refactoring Test Code” (2007)</p>

---

## 2.5. Rodzaje obiektów zastępczych

Meszaros wyróżnia pięć rodzajów obiektów zastępczych. Polskie nazwy nie są ustalone, dlatego dalej dla stuba, fake'a i mocka używane są nazwy angielskie, a dla szpiega polska.

| Rodzaj | Działanie | Rola w teście |
| --- | --- | --- |
| atrapa (dummy) | wypełnia wymagany parametr | nie jest używana |
| zaślepka (stub) | zwraca ustalone odpowiedzi | dostarcza kodowi dane wejściowe |
| imitacja (fake) | działa naprawdę, ale w uproszczony sposób, np. repozytorium w pamięci | zastępuje wolny lub niedostępny komponent |
| szpieg (spy) | zapamiętuje otrzymane wywołania | test sprawdza je po operacji |
| mock | zna oczekiwane wywołania i sam wykrywa odstępstwa | weryfikuje przebieg komunikacji |

O rodzaju decyduje sposób użycia w teście. Obiekt utworzony metodą `mock(...)` biblioteki Mockito, który tylko zwraca wartości, pełni rolę stuba. Sprawdzany po operacji metodą `verify(...)` działa jak szpieg, bo nie zna oczekiwań przed wywołaniem.

<p class="ref">G. Meszaros, „xUnit Test Patterns: Refactoring Test Code” (2007)</p>

---

## 2.5. Weryfikacja stanu i weryfikacja zachowania

Martin Fowler w artykule „Mocks Aren't Stubs” rozróżnia dwa sposoby sprawdzania wyniku testu. Weryfikacja stanu (state verification) polega na wykonaniu operacji i sprawdzeniu stanu testowanego obiektu oraz jego współpracowników, na przykład tego, czy zamówienie zostało zapisane w repozytorium. Weryfikacja zachowania (behavior verification) polega na sprawdzeniu, czy testowany obiekt wywołał metody współpracowników z właściwymi argumentami. Według Fowlera tylko mock wymusza weryfikację zachowania, a pozostałe obiekty zastępcze występują zwykle w testach weryfikujących stan. Szpieg pozwala sprawdzić zachowanie zwykłą asercją po operacji.

Fowler opisuje też dwa style testowania. Styl klasyczny (classicist) używa prawdziwych obiektów wszędzie, gdzie to możliwe, a obiekty zastępcze stosuje dla współpracowników kłopotliwych. Styl mockistyczny (mockist) zastępuje mockiem każdego współpracownika o istotnym zachowaniu.

Do zabezpieczenia refaktoryzacji lepiej nadaje się weryfikacja stanu, bo nie zależy od tego, w jaki sposób obiekt doszedł do wyniku. Weryfikację zachowania stosuje się tam, gdzie samo wywołanie należy do kontraktu: kartę obciąża się dokładnie raz, a wiadomość do klienta wysyła dopiero po zapisaniu zamówienia.

<p class="ref">M. Fowler, „Mocks Aren't Stubs”, martinfowler.com</p>

---

## 2.5. Obiekty zastępcze w jednym teście

```java
TaxRates rates = country -> new BigDecimal("0.23");          // stub: dostarcza dane
var orders = new InMemoryOrderRepository();                  // fake: przechowuje stan
var mails = new RecordingMailSender();                       // szpieg: zapamiętuje wiadomości
var payments = new ExpectingPaymentGateway("4111", "123.00"); // mock: oczekuje jednego obciążenia
var service = new CheckoutService(rates, orders, mails, payments);

OrderId id = service.checkout(cart, "4111", "jan@example.com"); // cart: towary za 100.00 netto

assertEquals(new BigDecimal("123.00"), orders.find(id).total());
assertEquals(List.of("jan@example.com"), mails.recipients());
payments.verify();                                           // dokładnie jedno obciążenie
```

Rola każdego obiektu wynika z tego, co test ma sprawdzić. Stawki podatku tylko dostarczają dane. Zapis zamówienia test sprawdza przez stan repozytorium, wysłane wiadomości przez zapis szpiega. Mock jest jeden, przy płatności, bo tam liczba wywołań należy do kontraktu: drugie obciążenie karty oznacza dla klienta utratę pieniędzy.

---

## 2.5. Nadmiar mocków a odporność testów na refaktoryzację

Test, w którym każdy współpracownik jest mockiem z zapisaną kolejnością wywołań, powtarza strukturę implementacji. Każda zmiana podziału pracy między klasami, także poprawna, zmienia wywołania i powoduje fałszywy alarm. Jednocześnie taki test często nie sprawdza wyniku: mock repozytorium przyjmie dowolny obiekt, więc zamówienie z błędną kwotą zostanie zapisane bez zastrzeżeń.

Khorikov proponuje regułę, która ogranicza ten problem. Mockami zastępuje się tylko zależności niezarządzane (unmanaged dependencies), czyli zewnętrzne systemy, w których skutki komunikacji widzą inni: bramkę płatności, serwer poczty, kolejkę komunikatów. Zależności zarządzane, z których korzysta wyłącznie testowana aplikacja, na przykład jej własną bazę danych, sprawdza się przez stan.

Fake niesie inne ryzyko: działa inaczej niż komponent, który zastępuje, więc test może przejść, choć z prawdziwym komponentem kod by zawiódł. Repozytorium w pamięci nie sprawdzi zapytań SQL, ograniczeń unikalności ani transakcji. Zgodność obu implementacji sprawdza test kontraktowy, czyli wspólny zestaw testów interfejsu uruchamiany na fake'u i na prawdziwym komponencie.

<p class="ref">V. Khorikov, „Unit Testing Principles, Practices, and Patterns” (2020)</p>

---

## 2.6. Pokrycie kodu (Code Coverage)

Pokrycie kodu (code coverage) to miara części kodu wykonanej podczas uruchomienia testów. Narzędzie, na przykład JaCoCo dla Javy, dodaje liczniki do skompilowanego kodu programu i po zakończeniu testów raportuje, które elementy zostały wykonane co najmniej raz.

| Miara | Co liczy |
| --- | --- |
| pokrycie instrukcji lub linii (statement coverage, line coverage) | odsetek wykonanych instrukcji lub linii |
| pokrycie gałęzi (branch coverage) | odsetek wykonanych gałęzi: dla każdego `if` osobno gałąź prawdziwa i fałszywa |
| pokrycie warunków (condition coverage) | odsetek warunków składowych, np. `a` i `b` w `a && b`, które przyjęły wartość prawdziwą i fałszywą |

Pokrycie gałęzi jest dokładniejsze od pokrycia linii. Instrukcja `if` bez `else` ma pokrytą każdą linię już wtedy, gdy warunek był zawsze prawdziwy, choć przypadek fałszywy nie został sprawdzony.

---

## 2.6. Wykonanie kodu a sprawdzenie wyniku

```java
class RefundPolicy {
    static final BigDecimal HALF = new BigDecimal("0.5"), FEE = new BigDecimal("10.00");
    BigDecimal refund(int daysSincePurchase, BigDecimal paid) {
        BigDecimal refund = paid;
        if (daysSincePurchase > 14) { refund = paid.multiply(HALF); }
        refund = refund.subtract(FEE).max(BigDecimal.ZERO);
        if (daysSincePurchase > 30) { refund = BigDecimal.ZERO; }
        return refund;
    }
}
@Test void refund() { new RefundPolicy().refund(40, new BigDecimal("100.00")); }  // brak asercji
```

Wywołanie z wartością 40 przechodzi przez obie instrukcje `if` z warunkiem prawdziwym, więc wykonuje każdą linię i raport pokazuje 100% pokrycia linii. Pokrycie gałęzi wynosi 50%, bo żaden warunek nie był fałszywy. Test nie zawiera asercji, więc nie wykryje żadnego błędu w obliczeniach. Pokrycie mierzy wykonanie kodu. O tym, co zostało sprawdzone, decydują asercje.

---

## 2.6. Testy mutacyjne (Mutation Testing)

Testy mutacyjne (mutation testing), nazywane też analizą mutacyjną, mierzą zdolność testów do wykrywania błędów. Narzędzie tworzy mutanty, czyli wersje kodu z jedną małą zmianą: `>` zamienionym na `>=`, `+` na `-`, usuniętym wywołaniem metody albo zwracaną wartością zastąpioną stałą. Dla każdego mutanta uruchamia testy. Jeżeli któryś test nie przechodzi, mutant zostaje zabity. Jeżeli wszystkie przechodzą, mutant przeżył: testy nie wykryłyby w tym miejscu podobnego błędu.

Wynikiem jest odsetek zabitych mutantów (mutation score). Dla testu z poprzedniego slajdu wynosi on zero mimo 100% pokrycia linii, bo test bez asercji zabija tylko mutanty kończące się wyjątkiem. Mutanty zmieniające operatory porównania zabijają dopiero testy, które sprawdzają wynik po obu stronach granic, na przykład dla 14 i 15 dni.

Technikę opisali DeMillo, Lipton i Sayward w 1978 roku. Dla Javy powszechnie używa się narzędzia PIT. Testy mutacyjne są kosztowne, bo zestaw testów uruchamia się dla każdego mutanta, dlatego ogranicza się je do zmienianego fragmentu. Część mutantów jest równoważna oryginałowi, czyli nie zmienia zachowania, i żaden test ich nie zabije.

<p class="ref">R. DeMillo, R. Lipton, F. Sayward, „Hints on Test Data Selection: Help for the Practicing Programmer”, IEEE Computer (1978); PIT, pitest.org</p>

---

## 2.6. Pokrycie jako miara i jako cel

Pokrycie dobrze spełnia jedno zadanie: pokazuje kod, którego żaden test nie wykonał. Taki kod na pewno nie jest chroniony. Przed refaktoryzacją sprawdza się więc pokrycie zmienianego fragmentu, a niewykonane linie i gałęzie wskazują przypadki, dla których trzeba dopisać testy. Martin Fowler opisuje pokrycie jako narzędzie do znajdowania nieprzetestowanych miejsc i przestrzega przed traktowaniem go jako miary jakości testów.

Problemy pojawiają się, gdy pokrycie staje się celem. Prawo Goodharta mówi, że wskaźnik, który staje się celem, przestaje dobrze mierzyć to, czemu służył. Wymagany próg 80% najtaniej osiąga się testami bez asercji. Średnia dla całego systemu ukrywa moduł bez testów wśród dobrze pokrytych prostych metod dostępowych. Wysokie pokrycie nie dowodzi też poprawności, bo testy mogą dokładnie sprawdzać błędne zachowanie.

Rozsądniejsze zasady to próg sprawdzany tylko dla nowego i zmienianego kodu, poziom pokrycia, który może rosnąć, ale nie może spadać, oraz przegląd niewykonanych gałęzi przed rozpoczęciem refaktoryzacji.

<p class="ref">M. Fowler, „TestCoverage”, martinfowler.com</p>

---

## 2.7. Test charakteryzujący (Characterization Test)

Test charakteryzujący (characterization test) opisuje, co kod faktycznie robi, bez oceniania, czy robi to poprawnie. Pojęcie wprowadził Michael Feathers dla sytuacji, w której zmieniany kod nie ma testów, a jego specyfikacja nie istnieje albo jest nieaktualna. Jedynym wiarygodnym źródłem informacji o zachowaniu jest wtedy sam kod.

Zwykły test wyraża wymaganie: gdy kod daje inny wynik, kod jest błędny. Test charakteryzujący wyraża stan faktyczny: gdy kod daje inny wynik, zachowanie się zmieniło, a ocena tej zmiany wymaga osobnej decyzji. Podczas refaktoryzacji każda zmiana zachowania jest niezamierzona, więc test ma wykryć każdą.

Z tego powodu test charakteryzujący zapisuje także zachowanie, które wygląda na błąd. Jeżeli rabat hurtowy działa od 11 sztuk, a regulamin mówi o 10, test zapisuje próg 11 i opisuje tę rozbieżność w nazwie. Poprawienie reguły jest zmianą zachowania. Wymaga decyzji właściciela reguły, osobnego commita i nowego testu.

<p class="ref">M. Feathers, „Praca z zastanym kodem”, rozdz. 13</p>

---

## 2.7. Pisanie testu charakteryzującego

Feathers opisuje procedurę, która odwraca zwykłą kolejność pisania testu:

1. Wywołaj badany fragment kodu w teście.
2. Napisz asercję z wartością, o której wiesz, że jest niepoprawna.
3. Uruchom test i odczytaj z komunikatu błędu rzeczywisty wynik.
4. Zmień asercję tak, żeby oczekiwała tego wyniku.
5. Powtórz dla kolejnych przypadków.

```java
var pricing = new Pricing();                                          // badana klasa legacy
assertEquals(new BigDecimal("0"), pricing.total(item("A-100", 10)));       // krok 2
// komunikat: expected: <0> but was: <450.00>
assertEquals(new BigDecimal("450.00"), pricing.total(item("A-100", 10)));  // krok 4
```

Oczekiwana wartość pochodzi z obserwacji programu, dlatego pierwszy test można napisać przed zrozumieniem całego kodu. Każdy zaskakujący wynik ujawnia regułę, której nikt nie opisał. Charakteryzuje się przede wszystkim to zachowanie, które planowana zmiana może naruszyć.

<p class="ref">M. Feathers, „Praca z zastanym kodem”, rozdz. 13</p>

---

## 2.7. Powtarzalność testu

```java
String header = "Data: " + LocalDateTime.now() + "\n"            // zależy od chwili uruchomienia
              + "Suma: " + String.format("%.2f", total) + "\n";   // zależy od ustawień regionalnych
```

Test musi dawać ten sam wynik przy każdym uruchomieniu tego samego kodu. Wynik zależny od zegara, generatora liczb losowych, ustawień regionalnych systemu albo kolejności elementów w `HashMap` sprawia, że test raz przechodzi, a raz nie.

Takie zależności usuwa się w dwóch etapach. Najpierw, bez zmiany kodu, maskuje się w teście zmienną część wyniku, na przykład zastępuje datę napisem `<data>`, a ustawienia regionalne ustala w teście wywołaniem `Locale.setDefault(...)`. Potem, gdy kod jest już chroniony testem, wprowadza się szew (punkt 2.8): zegar przekazywany jako `java.time.Clock`, generator liczb jako parametr, jawnie podane ustawienia regionalne. Test może wtedy ustalić te wartości i sprawdzić także zamaskowaną wcześniej część.

---

## 2.7. Dobór przypadków testowych

Przypadki dobiera się tak, żeby wykonać każdą gałąź kodu i sprawdzić obie strony każdej granicy. Podział na klasy równoważności (equivalence partitioning) grupuje dane wejściowe, dla których kod zachowuje się tak samo, na przykład zamówienia poniżej progu rabatu i zamówienia od progu w górę. Z każdej klasy wystarcza jeden przedstawiciel. Analiza wartości granicznych (boundary value analysis) dodaje wartości po obu stronach każdej granicy, bo tam powstaje najwięcej błędów, takich jak `<` w miejscu `<=`.

Dla rabatu od 10 sztuk przypadkami są 9 i 10 sztuk, często uzupełniane o 11. Dla zwrotu pełnej kwoty do 14 dni: 14 i 15 dni. Dla godziny zamknięcia 18:00: 17:59 i 18:00.

Do wartości typowych dochodzą nietypowe: puste listy, `null`, nieznane identyfikatory, zero, liczby ujemne oraz awaria współpracownika w połowie operacji. W kodzie legacy to one najczęściej mają zachowanie, którego nikt nie zaplanował. Na koniec sprawdza się czułość testów, zmieniając na chwilę operator porównania w kodzie (punkt 2.3).

---

## 2.7. Wynik wzorcowy (Golden Master)

Wynik wzorcowy (golden master) to pełny wynik działania programu dla ustalonego zestawu danych wejściowych, zapisany w pliku i zatwierdzony przez człowieka. Test uruchamia program dla tych samych danych, porównuje nowy wynik z zapisanym i zgłasza każdą różnicę. Podejście to nazywa się też testowaniem przez zatwierdzanie (approval testing).

Wynik wzorcowy jest odmianą testu charakteryzującego, która obejmuje duży fragment systemu naraz. Nadaje się tam, gdzie program wytwarza obszerny wynik tekstowy: raport, dokument, plik eksportu, zestaw komunikatów do innych systemów. Pozwala zabezpieczyć kod, którego pojedyncze reguły są jeszcze nieznane, bo nie wymaga osobnej asercji dla każdej z nich.

Metoda ma dwa warunki skuteczności. Format wyniku musi być stabilny i powtarzalny, inaczej każde uruchomienie pokazuje różnice bez znaczenia. Różnica musi być czytelna dla człowieka. Zatwierdzenie nowego pliku bez przeczytania różnic usuwa całą ochronę, bo błędny wynik staje się nowym wzorcem.

---

## 2.7. Test równoważności implementacji

Test równoważności uruchamia te same przypadki na starej i nowej implementacji i porównuje wyniki. Stosuje się go, gdy fragment kodu jest zastępowany nową wersją, a stara jeszcze istnieje, na przykład podczas przenoszenia logiki do nowej klasy.

Samo porównanie „nowy wynik równa się staremu” nie wystarcza. Błąd obecny w obu implementacjach, na przykład we wspólnej metodzie pomocniczej, przejdzie niezauważony, bo obie wersje dadzą ten sam błędny wynik. Dlatego oczekiwane wyniki zapisuje się w teście jako dosłowne wartości, ustalone na starej wersji i przejrzane przez człowieka, a obie implementacje sprawdza się względem tych wartości. Takie wartości pozostają w teście także po usunięciu starej wersji.

Gdy przestrzeń danych wejściowych jest duża, porównanie prowadzi się na danych generowanych losowo z ustalonym ziarnem generatora, co zachowuje powtarzalność. Na poziomie całego systemu tę samą ideę realizuje weryfikacja w cieniu (Parallel Run, punkt 8.1).

---

## 2.8. Separacja i obserwacja

```java
public class DailySalesReport {
    public void send() {
        SalesDatabase db = new SalesDatabase();               // połączenie z bazą produkcyjną
        LocalDate today = LocalDate.now();                    // zegar systemowy
        String report = format(db.salesOf(today));
        SmtpMailer.send("zarzad@example.com", report);        // wywołanie statyczne
    }
}
```

Feathers wskazuje dwa powody rozrywania zależności. Separacja (separation) jest potrzebna, gdy kodu nie da się uruchomić w teście, bo wymaga bazy, sieci albo innego komponentu niedostępnego w środowisku testowym. Obserwacja (sensing) jest potrzebna, gdy kod da się uruchomić, ale jego skutek pozostaje niewidoczny dla testu, na przykład trafia do serwera poczty. Klasa powyżej wymaga obu: bazy nie da się utworzyć, a wysłanego raportu nie da się sprawdzić. Dodatkowo wynik zależy od dnia uruchomienia, więc test nie byłby powtarzalny.

<p class="ref">M. Feathers, „Praca z zastanym kodem”, rozdz. 3</p>

---

## 2.8. Szew (Seam) i punkt aktywacji

Szew (seam) to miejsce w programie, w którym można zmienić jego zachowanie bez edytowania kodu w tym miejscu. Każdy szew ma punkt aktywacji (enabling point), w którym zapada decyzja, które zachowanie zostanie użyte. Feathers opisuje trzy rodzaje szwów:

| Rodzaj szwu | Punkt aktywacji |
| --- | --- |
| szew preprocesora (preprocessing seam) | definicje makr przed kompilacją, np. w C i C++ |
| szew konsolidacji (link seam) | biblioteki i ścieżka klas wskazane podczas budowania lub uruchamiania |
| szew obiektowy (object seam) | miejsce utworzenia obiektu przekazanego do kodu |

W Javie podstawowe znaczenie ma szew obiektowy. Wywołanie metody na obiekcie otrzymanym z zewnątrz jest szwem. Operator `new` i wywołanie statyczne szwami nie są (punkt 7.1).

<p class="ref">M. Feathers, „Praca z zastanym kodem”, rozdz. 4</p>

---

## 2.8. Rozrywanie zależności (Dependency Breaking)

```java
private final Supplier<SalesSource> db; private final Clock clock; private final ReportSender sender;
public DailySalesReport() {                                   // konstruktor produkcyjny
    this(SalesDatabase::new, Clock.systemDefaultZone(), SmtpMailer::send);
}
DailySalesReport(Supplier<SalesSource> db, Clock clock, ReportSender sender) {
    this.db = db; this.clock = clock; this.sender = sender;
}
public void send() {
    String report = format(db.get().salesOf(LocalDate.now(clock)));
    sender.send("zarzad@example.com", report);
}
```

Rozrywanie zależności (dependency breaking) zamienia zależność ukrytą w szew. Tu zastosowano parametryzację konstruktora i dwa nowe interfejsy: `SalesSource`, implementowany przez `SalesDatabase`, oraz `ReportSender` z metodą `send(String, String)`, zgodną ze statyczną `SmtpMailer.send`. Konstruktor bezparametrowy przekazuje implementacje produkcyjne, więc istniejący klienci i zachowanie produkcyjne się nie zmieniają. Baza nadal powstaje przy każdym wywołaniu `send()`, bo klasa dostaje fabrykę. Test podaje dane w pamięci, stały zegar i szpiega w miejscu wysyłki.

---

## 2.8. Podstawowe techniki rozrywania zależności

| Technika | Zastosowanie |
| --- | --- |
| parametryzacja metody (Parameterize Method) | metoda tworzy obiekt lub odczytuje wartość, którą można przekazać jako argument |
| parametryzacja konstruktora (Parameterize Constructor) | klasa tworzy zależność operatorem `new` |
| wyodrębnienie interfejsu (Extract Interface) | zależnością jest konkretna klasa, której nie da się utworzyć w teście |
| delegat instancyjny (Introduce Instance Delegator), czyli opakowanie wywołania statycznego | kod wywołuje metodę statyczną |
| wyodrębnienie i nadpisanie wywołania (Extract and Override Call) | kłopotliwe jest jedno wywołanie wewnątrz metody |
| podklasa z nadpisaną metodą (Subclass and Override Method) | zmiana konstruktora jest na razie zbyt ryzykowna |

Katalog Feathersa obejmuje ponad dwadzieścia technik, a powyższe wystarczają w większości przypadków w kodzie obiektowym. Wszystkie przenoszą decyzję o implementacji poza miejsce użycia. Punkt 7.1 wraca do czterech najczęściej stosowanych i opisuje ich ograniczenia.

<p class="ref">M. Feathers, „Praca z zastanym kodem”, rozdz. 25</p>

---

## 2.8. Wprowadzanie szwu w kodzie bez testów

Pierwszy szew powstaje, zanim istnieje chroniący go test. Feathers zaleca na ten etap zachowanie sygnatur (preserve signatures), czyli kopiowanie sygnatur metod bez zmian przy przenoszeniu kodu, oraz oparcie na kompilatorze (lean on the compiler), czyli zmianę, która celowo psuje kompilację, tak aby zgłoszone błędy wskazały miejsca do poprawienia. Kompilator nie wskaże jednak miejsc, w których zmiana nie powoduje błędu, na przykład gdy wywołanie usuniętej metody przejmuje metoda nadklasy.

1. Nazwij zachowanie, które ma być chronione, i miejsce, w którym będzie obserwowane.
2. Wprowadź najmniejszy szew bez zmiany logiki, najlepiej automatyczną refaktoryzacją w IDE.
3. Napisz test korzystający z nowego szwu i dopiero wtedy zmieniaj kod dalej.
4. Zastąp rozwiązania przejściowe docelowymi, na przykład podklasę testową zależnością przekazywaną przez konstruktor (punkt 7.1).

Interfejs dla każdej klasy, globalny rejestr usług i zwiększanie widoczności pól wyłącznie na potrzeby testu ułatwiają test kosztem struktury, którą refaktoryzacja ma poprawić.

<p class="ref">M. Feathers, „Praca z zastanym kodem”, rozdz. 23 i 25</p>

---

<!-- _class: part -->
# Część 3. Zasady dobrego projektowania

Zasady, według których ocenia się strukturę kodu i wybiera kierunek refaktoryzacji

---

## 3. Projekt programu a koszt zmiany

Projekt programu to podział kodu na części wraz z decyzjami o tym, co każda część wie i od czego zależy. Ten sam program można zaprojektować na wiele sposobów, które dają identyczne wyniki. Różnią się one kosztem późniejszej zmiany: liczbą miejsc, które trzeba znaleźć i poprawić, ilością kodu do ponownego sprawdzenia i ryzykiem, że zmiana zepsuje coś z nią niezwiązanego.

Zasady projektowe są uogólnieniem doświadczeń z utrzymywania systemów. Każda z nich opisuje jedną przyczynę wysokiego kosztu zmiany, na przykład zapisanie tej samej reguły w kilku miejscach albo zależność reguł biznesowych od bazy danych. Zastosowana tam, gdzie ta przyczyna nie występuje, zasada dodaje kod i abstrakcje, które same podnoszą koszt zmiany.

Dla refaktoryzacji zasady są kryterium kierunku. Pozwalają ocenić, czy po serii kroków kod będzie łatwiejszy do zmiany niż przed nimi.

---

## 3. Zakres części

Zasady omówione w tej części działają na różnych poziomach: od pojedynczej reguły biznesowej, przez klasę i interfejs, po układ całej aplikacji. Ostatni punkt łączy je z wzorcami projektowymi, czyli nazwanymi opisami rozwiązań powtarzających się problemów projektowych.

| Punkt | Zagadnienie |
| --- | --- |
| 3.1 | zasady DRY, KISS i YAGNI |
| 3.2 | zasady SOLID: SRP, OCP, LSP, ISP, DIP |
| 3.3 | spójność, sprzężenie i ukrywanie informacji |
| 3.4 | czysta architektura, architektura heksagonalna i cebulowa, korzeń kompozycji |
| 3.5 | wzorzec projektowy jako kierunek refaktoryzacji |

---

## 3.1. Zasada DRY (Don't Repeat Yourself)

Andrew Hunt i David Thomas sformułowali zasadę DRY następująco: każdy element wiedzy musi mieć w systemie jedną, jednoznaczną i autorytatywną reprezentację. Wiedzą jest tu każda reguła lub decyzja, którą system realizuje: stawka podatku, sposób zaokrąglania kwot, warunek przyznania rabatu, format numeru faktury.

Reprezentacja autorytatywna to miejsce, które rozstrzyga o regule. Pozostałe części systemu nie zapisują reguły ponownie, tylko odwołują się do tego miejsca. Zmiana reguły wymaga wtedy jednej poprawki, po której cały system działa według nowej wersji.

Jeżeli reguła jest zapisana w kilku miejscach, każda jej zmiana wymaga odnalezienia i poprawienia wszystkich kopii. Pominięcie jednej nie powoduje błędu kompilacji, a często także nieudanego testu. System zaczyna działać niespójnie, na przykład faktura podaje inną kwotę niż potwierdzenie zamówienia. Hunt i Thomas zaznaczają, że zasada obejmuje także schematy baz danych, konfigurację, dokumentację i testy.

<p class="ref">A. Hunt, D. Thomas, „Pragmatyczny programista”</p>

---

## 3.1. Powtórzenie wiedzy w różnej postaci

Powtórzenie wiedzy nie musi wyglądać jak skopiowany fragment. Ta sama reguła bywa zapisana innymi konstrukcjami języka, z innymi nazwami i w innej kolejności działań.

```java
// moduł zamówień
if (customer.ordersCount() >= 10) total = total.multiply(new BigDecimal("0.95"));

// moduł faktur: ta sama reguła rabatu dla stałego klienta
BigDecimal discount = customer.isRegular() ? total.multiply(FIVE_PERCENT) : ZERO;
amount = total.subtract(discount);
```

Narzędzia wykrywające duplikaty porównują tekst albo drzewa składniowe, więc takiego powtórzenia nie znajdą. Rozpoznaje się je po skutkach: jedna decyzja biznesowa, na przykład zmiana progu dla stałego klienta, wymaga zgodnych poprawek w kilku plikach. Powtórzenie usuwa się, wybierając jednego właściciela reguły, na przykład klasę `LoyaltyDiscount`, i zastępując pozostałe kopie odwołaniami do niego (punkt 7.4).

---

## 3.1. Podobieństwo kodu a powtórzenie wiedzy

Dwa identyczne fragmenty mogą wyrażać różną wiedzę. Opłata za płatność kartą i opłata za zwrot towaru mogą dziś wynosić tyle samo i być liczone tym samym wzorem. Pierwszą ustala umowa z operatorem płatności, drugą regulamin sklepu, więc zmienią się w różnym czasie i z różnych powodów.

Połączenie takich fragmentów w jedną metodę tworzy zależność, której nie ma w dziedzinie. Gdy jedna z opłat się zmieni, wspólna metoda dostaje parametr albo flagę logiczną rozróżniającą przypadki, a po kilku takich zmianach nie odpowiada już żadnemu z nich. Sandi Metz opisała to zjawisko jako złą abstrakcję, która kosztuje więcej niż powtórzenie.

Fragmenty wyrażają tę samą wiedzę, jeżeli zmieniają się z tego samego powodu i w tym samym czasie. Przy niepewności stosuje się regułę trzech, którą Martin Fowler przypisuje Donowi Robertsowi: z łączeniem podobnego kodu czeka się do trzeciego wystąpienia, bo dopiero wtedy widać, co jest wspólne. Reguła ta dotyczy kodu podobnego. Fragmenty, o których wiadomo, że są kopiami tej samej reguły biznesowej, łączy się od razu.

<p class="ref">S. Metz, „The Wrong Abstraction” (2016); M. Fowler, „Refaktoryzacja” (reguła trzech)</p>

---

## 3.1. Zasada KISS (Keep It Simple, Stupid)

Zasada KISS (Keep It Simple, Stupid) zaleca wybór najprostszego rozwiązania, które poprawnie spełnia wymagania. Skrót pochodzi z inżynierii lotniczej i przypisuje się go Kelly'emu Johnsonowi z zakładów Lockheed.

Znaczenie prostoty precyzuje podział wprowadzony przez Freda Brooksa. Złożoność istotna (essential complexity) wynika z samego problemu: z przepisów podatkowych, z zasad rozliczania płatności, ze współbieżnego dostępu do stanu magazynu. Złożoność przypadkowa (accidental complexity) wynika z wybranego rozwiązania, czyli z narzędzi, mechanizmów i struktur, których problem nie wymaga. Złożoności istotnej nie da się usunąć, można ją tylko uporządkować i odizolować w osobnych klasach. Zasada KISS dotyczy złożoności przypadkowej.

Typowe źródła złożoności przypadkowej to refleksja tam, gdzie wystarczy zwykłe wywołanie metody, własny silnik reguł obsługujący dwie reguły, opcje konfiguracji, z których nikt nie korzysta, oraz warstwy pośrednie przekazujące wywołania bez zmian.

<p class="ref">F. Brooks, „No Silver Bullet: Essence and Accidents of Software Engineering” (1986)</p>

---

## 3.1. Prostota a zwięzłość kodu

Prosty kod to kod, który łatwo zrozumieć i zmienić. Liczba linii nie jest miarą prostoty. Wyrażenie regularne w jednej linii jest krótsze niż pętla z trzema warunkami, ale wymaga od czytelnika więcej pracy, a jego błędy trudniej znaleźć. Podobnie łańcuch kilkunastu operacji na strumieniu bywa krótszy i zarazem trudniejszy niż dwie metody o opisowych nazwach.

Kent Beck podał cztery reguły prostego projektu. Prosty projekt:

1. przechodzi wszystkie testy,
2. nie zawiera powtórzeń wiedzy,
3. wyraża zamiary autora,
4. ma najmniejszą możliwą liczbę klas i metod.

Pierwsza reguła ma pierwszeństwo przed pozostałymi, a ostatnia ustępuje wszystkim. Uproszczenie, które pomija przypadek brzegowy, łamie pierwszą regułę, więc jest błędem. Zmniejszenie liczby klas jest dopuszczalne tylko wtedy, gdy nie pogarsza czytelności i nie wprowadza powtórzeń.

<p class="ref">K. Beck, „Extreme Programming Explained”</p>

---

## 3.1. Zasada YAGNI (You Aren't Gonna Need It)

Zasada YAGNI pochodzi z programowania ekstremalnego (Extreme Programming). Zaleca budowanie funkcji lub mechanizmu dopiero wtedy, gdy jest rzeczywiście potrzebny. Przewidywanie, że będzie potrzebny w przyszłości, nie jest wystarczającym powodem.

Martin Fowler rozkłada koszt przedwczesnego budowania na cztery składniki. Koszt budowy to praca włożona w mechanizm, który może okazać się zbędny. Koszt opóźnienia to wartość funkcji potrzebnych już dziś, które z tego powodu dostarczono później. Koszt utrzymania to dodatkowa złożoność, którą każdy kolejny programista musi zrozumieć przy każdej zmianie, nawet jeśli mechanizm nigdy nie zostanie użyty. Koszt naprawy powstaje, gdy przewidywana potrzeba w końcu się pojawia, ale ma inny kształt niż założono, więc przygotowany mechanizm trzeba przerobić.

Przykładami są system wtyczek dla metod płatności, który obsługuje jedną metodę, oraz warstwa abstrakcji nad bazą danych zbudowana na wypadek zmiany dostawcy bazy, do której nigdy nie dochodzi.

<p class="ref">M. Fowler, „Yagni” (martinfowler.com, 2015)</p>

---

## 3.1. Zakres zasady YAGNI

YAGNI dotyczy funkcji i mechanizmów budowanych na przyszłość. Nie dotyczy jakości kodu pisanego dziś: testów, czytelnych nazw, usuwania powtórzeń i refaktoryzacji. Te praktyki są warunkiem stosowania zasady, bo odłożenie decyzji jest bezpieczne tylko wtedy, gdy kod da się później tanio zmienić. W kodzie bez testów i ze splątanymi zależnościami każda późniejsza zmiana jest droga, więc rośnie pokusa budowania na zapas.

Przed dodaniem abstrakcji pomagają następujące pytania:

1. Ile wariantów istnieje dziś, nie licząc planowanych?
2. Czy abstrakcję można nazwać pojęciem z dziedziny problemu?
3. Dlaczego prostsze rozwiązanie nie wystarcza?
4. Ile nowych typów, plików i opcji konfiguracji wprowadza?
5. Ile będzie kosztowało jej usunięcie, jeśli okaże się zbędna?

Interfejs z jedną implementacją, który nie służy do podstawienia w teście ani do odwrócenia zależności (punkt 3.2), zwykle jest zbędny.

---

## 3.2. Zasady SOLID

SOLID to skrót od nazw pięciu zasad projektowania obiektowego, które Robert C. Martin opisał na przełomie lat dziewięćdziesiątych i dwutysięcznych. Skrót ułożył później Michael Feathers. Dwie zasady pochodzą od innych autorów: OCP od Bertranda Meyera, LSP od Barbary Liskov.

| Zasada | Treść w skrócie |
| --- | --- |
| SRP, jednej odpowiedzialności | moduł odpowiada przed jednym aktorem |
| OCP, otwarte-zamknięte | nowe zachowanie dodaje się nowym kodem, bez zmiany istniejącego |
| LSP, podstawienia Liskov | podtyp spełnia kontrakt typu bazowego |
| ISP, segregacji interfejsów | klient nie zależy od metod, których nie używa |
| DIP, odwrócenia zależności | reguły biznesowe i szczegóły techniczne zależą od abstrakcji należącej do reguł |

Każda z pięciu zasad służy ograniczaniu zasięgu zmian i opisuje inny mechanizm, przez który zmiana w jednym miejscu wymusza zmiany w innych.

<p class="ref">R. C. Martin, „Agile Software Development: Principles, Patterns, and Practices” (2002); R. C. Martin, „Czysta architektura”</p>

---

## 3.2. Zasada jednej odpowiedzialności (SRP)

Pierwotne sformułowanie zasady jednej odpowiedzialności (Single Responsibility Principle) brzmiało: klasa powinna mieć tylko jeden powód do zmiany. Często rozumiano je jako „klasa powinna robić jedną rzecz”, co prowadziło do dzielenia kodu na bardzo drobne klasy bez wyraźnego kryterium. W książce „Czysta architektura” Martin doprecyzował zasadę: moduł powinien odpowiadać przed jednym i tylko jednym aktorem.

Aktor to grupa osób, która może zażądać zmiany w systemie, na przykład dział księgowości, dział sprzedaży albo administratorzy bazy danych. Powodem zmiany jest potrzeba konkretnej grupy. Liczba operacji wykonywanych przez kod nie ma tu znaczenia: klasa z dziesięcioma metodami spełnia SRP, jeżeli wszystkie zmiany zgłasza jeden aktor, a klasa z dwiema metodami może tę zasadę naruszać.

Gdy jeden moduł obsługuje kilku aktorów, zmiana zlecona przez jednego z nich może zmienić zachowanie, na którym polega inny. Ponadto programiści realizujący zgłoszenia różnych działów zmieniają ten sam plik, co prowadzi do konfliktów przy scalaniu.

<p class="ref">R. C. Martin, „Czysta architektura”</p>

---

## 3.2. SRP: wspólny kod dwóch aktorów

```java
public class SalesReport {
    BigDecimal revenue(List<Order> orders) {                     // aktor: księgowość
        return orders.stream().map(this::netValue).reduce(ZERO, BigDecimal::add);
    }
    Map<String, BigDecimal> bestsellers(List<Order> orders) {    // aktor: dział sprzedaży
        ...                                                      // także używa netValue
    }
    private BigDecimal netValue(Order order) {                   // wspólna metoda pomocnicza
        return order.total().subtract(order.shippingCost());
    }
}
```

Dział sprzedaży prosi, żeby ranking liczył wartość zamówień razem z kosztem dostawy. Programista usuwa odejmowanie z `netValue`, testy rankingu przechodzą, a przychód w raportach księgowych zmienia się bez wiedzy księgowości. Martin opisuje ten mechanizm jako główne uzasadnienie zasady. Rozwiązaniem są osobne klasy dla każdego aktora, każda z własną formułą wartości zamówienia. Dwie formuły identyczne w chwili podziału nie są powtórzeniem wiedzy (punkt 3.1), bo każda należy do innego aktora i zmienia się z innego powodu.

---

## 3.2. Zasada otwarte-zamknięte (OCP)

Bertrand Meyer sformułował w 1988 roku zasadę, zgodnie z którą moduł powinien być jednocześnie otwarty i zamknięty. Otwarty, ponieważ można rozszerzać jego zachowanie. Zamknięty, ponieważ inne moduły już z niego korzystają, więc jego kod i interfejs powinny pozostać stabilne. Meyer realizował oba wymagania przez dziedziczenie: nowe zachowanie trafia do podklasy, a klasa bazowa pozostaje bez zmian.

Martin przeformułował zasadę w kategoriach abstrakcji i polimorfizmu. Kod korzystający z zachowania zależy od interfejsu, a każdy wariant zachowania jest osobną implementacją. Dodanie wariantu polega na napisaniu nowej klasy, a działający i przetestowany kod nie wymaga zmian.

Zasada dotyczy kosztu dodawania wariantów. Gdy wiedza o wariantach jest rozproszona w wielu instrukcjach `switch` lub `if`, nowy wariant wymaga znalezienia i zmiany każdej z nich, a pominięcie jednej ujawnia się dopiero w czasie działania. Gdy wiedza o wariancie mieści się w jednej klasie, nowy wariant dotyczy jednego miejsca.

<p class="ref">B. Meyer, „Object-Oriented Software Construction” (1988); R. C. Martin, „Agile Software Development: Principles, Patterns, and Practices”</p>

---

## 3.2. OCP: wybór osi zmian

```java
public interface PaymentMethod {
    boolean supports(Currency currency);
    Receipt pay(Order order);
}
public final class CardPayment implements PaymentMethod { ... }
public final class BankTransfer implements PaymentMethod { ... }
public final class MobilePayment implements PaymentMethod { ... }   // nowa metoda: nowa klasa
```

Kodu nie da się zamknąć na wszystkie rodzaje zmian jednocześnie. Interfejs `PaymentMethod` ułatwia dodawanie metod płatności, ale nowa operacja, na przykład zwrot środków, wymaga zmiany interfejsu i wszystkich implementacji. Martin nazywa świadomy wybór osi zmian domknięciem strategicznym (strategic closure). Wybiera się oś, wzdłuż której system rzeczywiście się zmienia, najlepiej na podstawie historii zmian.

Gdy zbiór wariantów jest stały, a przybywa operacji, lepiej sprawdza się typ wyliczeniowy i wyrażenie `switch` bez gałęzi `default`. Po dodaniu wariantu kompilator wskaże każde miejsce, które go nie obsługuje.

---

## 3.2. Zasada podstawienia Liskov (LSP)

Barbara Liskov przedstawiła w 1987 roku warunek, który musi spełniać podtyp: program napisany dla typu T musi działać tak samo poprawnie, gdy zamiast obiektów typu T otrzyma obiekty podtypu S. W 1994 roku Liskov i Jeannette Wing sformułowały to ściśle: każda własność, którą można udowodnić dla obiektów typu T, musi być prawdziwa także dla obiektów typu S.

Zasada dotyczy zachowania. Kompilator sprawdza, czy podklasa ma metody o właściwych nazwach i typach. Nie sprawdza, czy te metody dotrzymują obietnic typu bazowego, czyli czy przyjmują wszystkie wartości argumentów, które przyjmuje typ bazowy, zwracają wyniki o tych samych własnościach i nie zgłaszają nowych rodzajów błędów. Spośród błędów kompilator pilnuje tylko wyjątków kontrolowanych (checked exceptions), a nowe wyjątki niekontrolowane przepuszcza.

Naruszenie LSP przenosi koszt na klientów. Kod korzystający z typu bazowego zaczyna sprawdzać konkretny typ obiektu operatorem `instanceof` i przechwytywać wyjątki, aby ominąć niezgodne podtypy. Każdy nowy podtyp może wymagać kolejnego takiego warunku, co narusza także zasadę otwarte-zamknięte.

<p class="ref">B. Liskov, „Data Abstraction and Hierarchy” (OOPSLA 1987); B. Liskov, J. Wing, „A Behavioral Notion of Subtyping” (1994)</p>

---

## 3.2. LSP: warunki wstępne, warunki końcowe i niezmienniki

Obietnice typu bazowego zapisuje się jako kontrakt, zgodnie z koncepcją projektowania przez kontrakt (Design by Contract) Bertranda Meyera. Warunek wstępny (precondition) określa, co musi być spełnione przed wywołaniem metody. Warunek końcowy (postcondition) określa, co metoda gwarantuje po zakończeniu. Niezmiennik (invariant) to własność obiektu prawdziwa przed każdym i po każdym wywołaniu metody publicznej.

Podtyp dotrzymuje kontraktu typu bazowego, jeżeli:

1. nie wzmacnia warunków wstępnych, czyli nie odrzuca argumentów, które typ bazowy przyjmował,
2. nie osłabia warunków końcowych, czyli gwarantuje co najmniej to samo co typ bazowy,
3. zachowuje niezmienniki typu bazowego.

Podtyp może więc przyjmować więcej i gwarantować więcej niż typ bazowy, ale nie mniej. Liskov i Wing dodały regułę historii (history constraint): podtyp nie może zmieniać stanu obiektu w sposób, którego typ bazowy nie dopuszcza. Podklasa niezmiennej kwoty, która dodaje metodę zmieniającą wartość, łamie tę regułę.

<p class="ref">B. Meyer, „Object-Oriented Software Construction”; B. Liskov, J. Wing, „A Behavioral Notion of Subtyping”</p>

---

## 3.2. LSP: przykład naruszenia kontraktu

```java
public class Account {
    public void withdraw(Money amount) { ... }     // kontrakt: zmniejsza saldo o kwotę
}
public class TermDeposit extends Account {
    @Override
    public void withdraw(Money amount) {
        throw new UnsupportedOperationException("lokata: wypłata niedozwolona");
    }
}
```

Lokata terminowa wzmacnia warunek wstępny: odrzuca każdą wypłatę, także taką, którą konto przyjmuje. Program realizujący wypłaty z listy kont przestaje działać, gdy na liście znajdzie się lokata, choć kod kompiluje się bez ostrzeżeń.

Hierarchię poprawia się, rozdzielając typy według rzeczywistych zdolności: wspólny typ z odczytem salda oraz osobny typ konta z wypłatami, którego lokata nie implementuje. Zgodność implementacji sprawdza test kontraktowy, czyli ten sam zestaw testów uruchamiany dla każdego podtypu.

---

## 3.2. Zasada segregacji interfejsów (ISP)

Zasada segregacji interfejsów (Interface Segregation Principle) mówi, że klient nie powinien być zmuszany do zależności od metod, których nie używa. Klientem jest kod, który korzysta z interfejsu.

Zależność od nieużywanych metod ma kilka kosztów. Zmiana sygnatury metody potrzebnej jednemu klientowi wymusza ponowną kompilację, przegląd i wdrożenie kodu pozostałych klientów, choć ich zachowanie się nie zmieniło. Obiekt zastępczy w teście musi implementować wszystkie metody interfejsu, także te, których test nie dotyczy. Duży interfejs utrudnia też napisanie drugiej implementacji, bo wymaga obsługi metod pozbawionych sensu w nowym zastosowaniu. Często kończy się to wyjątkiem `UnsupportedOperationException`, który zwykle narusza LSP.

Interfejs dzieli się według potrzeb klientów. Każdy klient otrzymuje interfejs roli (role interface), czyli zestaw metod potrzebnych do jednej roli, jaką obiekt pełni wobec tego klienta. Jedna klasa może implementować kilka interfejsów ról. Rola może obejmować kilka metod, jeżeli klient zawsze używa ich razem.

<p class="ref">R. C. Martin, „Agile Software Development: Principles, Patterns, and Practices”</p>

---

## 3.2. ISP: interfejsy ról

```java
public interface InvoiceService {          // przed: jeden interfejs dla wszystkich klientów
    Invoice issue(Order order);
    void correct(InvoiceId id, Correction correction);
    List<Invoice> unpaid(LocalDate dueBefore);
    BigDecimal monthlyRevenue(YearMonth month);
}
// po: interfejsy ról, wszystkie implementowane przez tę samą klasę
interface InvoiceIssuing { Invoice issue(Order o); void correct(InvoiceId id, Correction c); }
interface Receivables    { List<Invoice> unpaid(LocalDate dueBefore); }
interface RevenueReport  { BigDecimal monthlyRevenue(YearMonth month); }
```

Obsługa zamówień wystawia i koryguje faktury, windykacja pobiera listę nieopłaconych, a raport miesięczny potrzebuje tylko przychodu. Po podziale każdy klient zależy od jednej roli. Zmiana sygnatury `monthlyRevenue` nie dotyczy obsługi zamówień, a test windykacji potrzebuje obiektu zastępczego z jedną metodą. Jeżeli `InvoiceService` rozszerzy trzy interfejsy ról, implementacja pozostaje bez zmian, a klientów przełącza się na węższe typy pojedynczo.

---

## 3.2. Zasada odwrócenia zależności (DIP)

Martin sformułował zasadę odwrócenia zależności (Dependency Inversion Principle) w dwóch częściach:

1. Moduły wysokiego poziomu nie powinny zależeć od modułów niskiego poziomu. Jedne i drugie powinny zależeć od abstrakcji.
2. Abstrakcje nie powinny zależeć od szczegółów. Szczegóły powinny zależeć od abstrakcji.

Moduł wysokiego poziomu zawiera reguły biznesowe, na przykład zasady przyjmowania zamówienia. Moduł niskiego poziomu realizuje szczegół techniczny: zapis w bazie, wysłanie wiadomości e-mail, wywołanie usługi płatniczej. Reguły zmieniają się z powodów biznesowych, szczegóły z powodów technicznych. Gdy reguły importują klasy techniczne, wymiana biblioteki pocztowej wymaga zmiany i ponownego przetestowania reguł zamówienia.

Odwrócenie polega na tym, że abstrakcję definiuje i posiada strona wysokiego poziomu. Interfejs leży w pakiecie reguł biznesowych i jest nazwany ich językiem, a klasa techniczna go implementuje. Zależność w kodzie źródłowym biegnie wtedy od techniki do reguł, choć wywołanie w czasie działania biegnie w przeciwną stronę.

<p class="ref">R. C. Martin, „The Dependency Inversion Principle”, C++ Report (1996)</p>

---

## 3.2. DIP a wstrzykiwanie zależności

```java
package shop.ordering;                                 // reguły biznesowe
public interface PaymentGateway {                      // abstrakcja należy do reguł
    PaymentResult charge(CustomerId customer, Money amount);
}
public final class PlaceOrder {                        // OrderRepository: port jak PaymentGateway
    private final OrderRepository orders;
    private final PaymentGateway payments;
    public PlaceOrder(OrderRepository orders, PaymentGateway payments) { ... }
}
package shop.infrastructure;                           // szczegół techniczny (osobny plik)
public final class HttpPaymentGateway implements PaymentGateway { ... }
```

Wstrzykiwanie zależności (dependency injection) to technika, w której obiekt otrzymuje współpracowników z zewnątrz, zwykle przez konstruktor. Samo w sobie nie odwraca zależności. Gdyby konstruktor `PlaceOrder` przyjmował parametr typu `HttpPaymentGateway`, zależność reguł od szczegółu technicznego pozostałaby w kodzie, a zmieniłoby się tylko miejsce tworzenia obiektu. Odwrócenie wymaga, by interfejs należał do reguł i opisywał ich potrzebę.

<p class="ref">M. Fowler, „Inversion of Control Containers and the Dependency Injection pattern” (2004)</p>

---

## 3.3. Spójność i sprzężenie

Pojęcia spójności i sprzężenia opracował Larry Constantine w ramach projektowania strukturalnego (structured design), a szczegółowo opisał je razem z Edwardem Yourdonem. Stosuje się je na każdym poziomie programu: do metod, klas, pakietów, modułów i usług.

Spójność (cohesion) określa, w jakim stopniu elementy jednej jednostki, na przykład pola i metody klasy, dotyczą tej samej odpowiedzialności. W jednostce o wysokiej spójności wszystkie elementy służą jednemu celowi, więc zmiana tego celu dotyczy jednej jednostki. Rozmiar nie przesądza o spójności: mała klasa może łączyć niezwiązane sprawy, a duża może opisywać jedno złożone pojęcie.

Sprzężenie (coupling) określa, w jakim stopniu zmiana jednej jednostki wymusza zmianę, ponowne przetestowanie lub wdrożenie innej. Przy niskim sprzężeniu jednostkę można zrozumieć i zmienić bez znajomości szczegółów pozostałych.

Obie miary są powiązane. Gdy elementy jednej odpowiedzialności są rozproszone po kilku jednostkach, każda z nich ma niską spójność, a między nimi powstaje silne sprzężenie.

<p class="ref">E. Yourdon, L. Constantine, „Structured Design” (1979)</p>

---

## 3.3. Rodzaje spójności

Constantine i Yourdon uporządkowali rodzaje spójności od najsłabszej do najsilniejszej według tego, co łączy elementy jednostki.

| Rodzaj | Co łączy elementy | Przykład |
| --- | --- | --- |
| przypadkowa | nic | klasa `Utils` z niezwiązanymi metodami |
| logiczna | ta sama kategoria czynności | eksport do PDF, CSV albo XML wybierany flagą |
| czasowa | wykonanie w tym samym momencie | inicjalizacja wszystkich podsystemów przy starcie |
| proceduralna | kolejność kroków | kolejne kroki procedury na różnych danych |
| komunikacyjna | wspólne dane | operacje na tym samym rekordzie klienta |
| sekwencyjna | wynik kroku jest wejściem następnego | odczyt zamówienia, a potem jego walidacja |
| funkcjonalna | jedno, dobrze określone zadanie | obliczenie podatku od faktury |

Jednostka o spójności przypadkowej, logicznej lub czasowej zmienia się z wielu niezależnych powodów.

<p class="ref">E. Yourdon, L. Constantine, „Structured Design”</p>

---

## 3.3. Rodzaje sprzężenia

Projektowanie strukturalne porządkuje też rodzaje sprzężenia, od najsilniejszego do najsłabszego. Skalę w tej postaci przedstawił Glenford Myers.

| Rodzaj | Na czym polega | Przykład |
| --- | --- | --- |
| przez zawartość | jednostka zmienia wnętrze innej | zapis prywatnego pola przez refleksję |
| przez dane wspólne | jednostki korzystają z tych samych danych globalnych | statyczna mapa ustawień zmieniana w wielu klasach |
| zewnętrzne | jednostki zależą od tego samego formatu zewnętrznego | dwie klasy parsują ten sam format pliku |
| przez sterowanie | jednostka przekazuje flagę sterującą działaniem innej | `print(report, true)` |
| przez strukturę | przekazywany jest cały obiekt, z którego używa się części | metoda przyjmuje `Customer`, a potrzebuje e-maila |
| przez dane | przekazywane są tylko potrzebne wartości | `tax(amount, rate)` |

Każdy rodzaj silniejszy od sprzężenia przez dane wiąże jednostki czymś więcej, niż wymaga ich współpraca: cudzym wnętrzem, wspólnym stanem, zewnętrznym formatem, sterowaniem albo zbędną częścią struktury danych.

<p class="ref">G. J. Myers, „Composite/Structured Design” (1978); E. Yourdon, L. Constantine, „Structured Design”</p>

---

## 3.3. Sprzężenie niewidoczne w kodzie

Część sprzężeń nie ma postaci importu ani wywołania, a mimo to wymusza wspólne zmiany.

Sprzężenie przez protokół wywołań występuje, gdy metody obiektu trzeba wywołać w określonej kolejności, na przykład `setCustomer`, `addLines`, `applyDiscount`, a dopiero potem `calculate`. Kompilator tej kolejności nie sprawdza, a jej naruszenie ujawnia się w czasie działania. Usuwa się je, przekazując komplet danych w jednym wywołaniu albo w konstruktorze.

Sprzężenie przez bazę danych występuje, gdy dwa moduły odczytują i zapisują tę samą tabelę. Zmiana znaczenia kolumny wymaga zmiany obu, choć żaden nie importuje drugiego. Sprzężenie przez wiedzę występuje, gdy dwa miejsca przyjmują te same założenia, na przykład o formacie numeru zamówienia. W historii repozytorium widać je jako pliki zmieniane zawsze w tych samych commitach.

Wprowadzenie interfejsu zastępuje zależność od implementacji zależnością od kontraktu. Zmniejsza to sprzężenie tylko wtedy, gdy kontrakt zmienia się rzadziej niż implementacja.

---

## 3.3. Ukrywanie informacji

David Parnas porównał w 1972 roku dwa podziały tego samego programu na moduły. Pierwszy odpowiadał krokom przetwarzania: wczytaniu danych, ich przekształceniu, sortowaniu i wydrukowi. W drugim każdy moduł ukrywał jedną decyzję projektową, na przykład sposób przechowywania danych w pamięci. Oba podziały dawały działający program, ale w pierwszym zmiana formatu danych wymagała zmian w prawie wszystkich modułach, a w drugim w jednym.

Na tej podstawie Parnas zaproponował kryterium podziału nazwane ukrywaniem informacji (information hiding). Moduł ukrywa przed pozostałymi decyzję, która jest trudna albo prawdopodobnie się zmieni. Jego interfejs ujawnia tylko to, co od tej decyzji nie zależy, więc zmiana decyzji pozostaje wewnątrz modułu.

Kolejne kroki przetwarzania są słabym kryterium podziału, bo każdy krok zna format danych, na których pracuje. Dobrymi kandydatami na ukrywane decyzje są polityka cenowa, format zapisu danych, sposób komunikacji z usługą zewnętrzną oraz algorytm wyboru magazynu realizującego zamówienie.

<p class="ref">D. Parnas, „On the Criteria To Be Used in Decomposing Systems into Modules”, Communications of the ACM (1972)</p>

---

## 3.3. Hermetyzacja i niezmienniki obiektu

W programowaniu obiektowym ukrywanie informacji realizuje hermetyzacja (encapsulation): obiekt ukrywa swoje dane i udostępnia operacje, które pilnują jego reguł.

```java
account.setBalance(account.getBalance().subtract(amount));     // reguła wypłaty u klienta

public void withdraw(Money amount) {                           // reguła wypłaty w obiekcie
    if (amount.isGreaterThan(balance)) throw new InsufficientFunds(balance, amount);
    balance = balance.subtract(amount);
}
```

Para metod `get` i `set` dla każdego pola niczego nie ukrywa. Reguła wypłaty trafia wtedy do każdego klienta, który zmienia saldo, i każdy może ją zapisać inaczej albo pominąć. Gdy obiekt sam wykonuje operację, reguła jest w jednym miejscu, a niezmiennik, na przykład nieujemne saldo, obowiązuje na każdej ścieżce, także w kodzie dopisanym później. Tę zasadę streszcza się zaleceniem „mów, nie pytaj” (Tell, Don't Ask): klient zleca obiektowi operację, zamiast pobierać jego dane i decydować za niego.

---

## 3.3. Moduły głębokie i płytkie

John Ousterhout ocenia moduł, porównując jego interfejs z funkcjonalnością. Interfejs obejmuje wszystko, co musi wiedzieć klient: sygnatury, warunki użycia, wymaganą kolejność wywołań. Moduł głęboki (deep module) ma prosty interfejs i ukrywa dużo pracy. Przykładem jest operacja zapisu do pliku w systemie operacyjnym, za którą stoją bufory, uprawnienia i obsługa dysku. Moduł płytki (shallow module) ma interfejs niemal tak złożony jak implementacja, więc niewiele ukrywa.

Ta miara wyjaśnia, dlaczego wydzielanie klas nie zawsze obniża koszt zmiany. Każda nowa klasa dodaje interfejs, który trzeba poznać, i miejsce, w którym czytelnik musi szukać kodu. Klasa, która przekazuje wywołania dalej bez własnej logiki, zwiększa sprzężenie i nie ukrywa żadnej decyzji.

Przed wydzieleniem klasy ustala się więc, jaką decyzję nowa klasa będzie ukrywać. Jeżeli takiej decyzji nie ma, podział zwykle pogarsza strukturę.

<p class="ref">J. Ousterhout, „A Philosophy of Software Design” (2018)</p>

---

## 3.4. Reguła zależności w czystej architekturze

Robert C. Martin przedstawia czystą architekturę (Clean Architecture) jako układ koncentrycznych kręgów. W środku są encje, czyli obiekty i reguły biznesowe ważne dla całej organizacji. Kolejny krąg tworzą przypadki użycia, czyli reguły konkretnej aplikacji. Dalej leżą adaptery, które tłumaczą dane między przypadkami użycia a światem zewnętrznym. Krąg zewnętrzny to frameworki i sterowniki: baza danych, serwer WWW, interfejs użytkownika.

Układ wyznacza reguła zależności (dependency rule): zależności w kodzie źródłowym prowadzą wyłącznie do środka. Kod kręgu wewnętrznego nie zna nazw klas, funkcji ani struktur danych z kręgów zewnętrznych. Gdy przypadek użycia musi wywołać coś na zewnątrz, na przykład zapisać zamówienie, korzysta z interfejsu zdefiniowanego we własnym kręgu (DIP, punkt 3.2).

Przez granice kręgów przechodzą proste struktury danych. Wiersze bazy danych i obiekty żądań HTTP pozostają na zewnątrz. Dzięki temu reguły biznesowe można testować bez bazy i serwera, a technikę wymieniać bez zmian w regułach.

<p class="ref">R. C. Martin, „Czysta architektura”</p>

---

## 3.4. Architektura heksagonalna (porty i adaptery)

Alistair Cockburn opisał w 2005 roku architekturę heksagonalną, nazywaną też architekturą portów i adapterów (Ports and Adapters). Jej celem jest, by aplikację mogli równie dobrze sterować użytkownicy, inne programy, testy automatyczne i skrypty wsadowe oraz by dało się ją rozwijać i testować bez urządzeń i baz danych, z którymi będzie działać.

Aplikacja ma wnętrze i otoczenie. Wnętrze komunikuje się z otoczeniem przez porty, czyli interfejsy opisujące rozmowę w określonym celu. Porty wejściowe (driving ports) opisują, czego otoczenie może żądać od aplikacji. Porty wyjściowe (driven ports) opisują, czego aplikacja potrzebuje od otoczenia, na przykład zapisu danych. Adapter łączy konkretną technikę z portem. Kontroler HTTP i test mogą być dwoma adapterami tego samego portu wejściowego, a baza SQL i implementacja w pamięci dwoma adapterami portu wyjściowego.

Liczba boków sześciokąta nie ma znaczenia. Kształt zostawia na rysunku miejsce na wiele portów i nie sugeruje podziału na górę i dół, typowego dla architektury warstwowej.

<p class="ref">A. Cockburn, „Hexagonal Architecture” (2005)</p>

---

## 3.4. Architektura cebulowa

Jeffrey Palermo opisał w 2008 roku architekturę cebulową (Onion Architecture), która przedstawia aplikację jako warstwy cebuli. W środku znajduje się model dziedziny, wokół niego usługi dziedzinowe, a dalej usługi aplikacji. Warstwę zewnętrzną tworzą interfejs użytkownika, infrastruktura i testy.

Palermo zestawił ją z klasyczną architekturą warstwową, w której interfejs użytkownika zależy od logiki biznesowej, a logika biznesowa od warstwy dostępu do danych. W takim układzie reguł biznesowych nie da się skompilować ani przetestować bez warstwy danych. W architekturze cebulowej wszystkie zależności prowadzą do środka: warstwy wewnętrzne definiują interfejsy, a infrastruktura je implementuje.

Rdzeń aplikacji można więc skompilować i uruchomić niezależnie od infrastruktury. Baza danych przestaje być centrum systemu i staje się jednym ze szczegółów zewnętrznych, tak samo jak interfejs użytkownika.

<p class="ref">J. Palermo, „The Onion Architecture” (2008)</p>

---

## 3.4. Wspólna reguła trzech podejść

| | Heksagonalna | Cebulowa | Czysta |
| --- | --- | --- | --- |
| autor i rok | A. Cockburn, 2005 | J. Palermo, 2008 | R. C. Martin, 2012 |
| środek | aplikacja | model dziedziny | encje |
| podział wnętrza | nie jest narzucony | dziedzina, usługi dziedzinowe, usługi aplikacji | encje, przypadki użycia |
| połączenie z otoczeniem | porty i adaptery | interfejsy w warstwach wewnętrznych | interfejsy na granicach, adaptery |
| kierunek zależności | do aplikacji | do modelu dziedziny | do środka |

Podejścia różnią się nazwami i liczbą warstw, ale opierają się na tej samej regule: kod reguł biznesowych nie zależy od kodu technicznego. Architekturę wyznacza kierunek zależności w kodzie źródłowym. Katalogi nazwane `domain` i `adapter` jej nie tworzą, jeżeli klasy dziedziny importują klasy bazy danych.

---

## 3.4. Elementy struktury aplikacji

Niezależnie od przyjętego podejścia aplikację z regułą zależności tworzą podobne elementy. Dziedzina i przypadki użycia stanowią jej rdzeń. Porty należą do rdzenia, bo opisują, co rdzeń oferuje i czego potrzebuje. Adaptery i korzeń kompozycji leżą na zewnątrz.

| Element | Odpowiedzialność | Przykład w sklepie |
| --- | --- | --- |
| dziedzina | pojęcia i reguły problemu | `Order`, `Money`, reguła rabatu |
| przypadek użycia | jeden cel użytkownika: kolejność kroków, transakcja | `PlaceOrder` |
| port | interfejs rdzenia zapisany jego językiem: co rdzeń oferuje (wejściowy) albo czego potrzebuje (wyjściowy) | `OrderRepository`, `PaymentGateway` |
| adapter wejściowy | zamienia żądanie z zewnątrz na wywołanie przypadku użycia | kontroler HTTP, odbiorca kolejki |
| adapter wyjściowy | implementuje port przy użyciu konkretnej techniki | repozytorium SQL, klient usługi płatności |
| korzeń kompozycji | tworzy obiekty i łączy je przy starcie | metoda `main`, konfiguracja kontenera |

---

## 3.4. Korzeń kompozycji

Gdy klasy otrzymują zależności przez konstruktor, ktoś musi utworzyć wszystkie obiekty i połączyć je ze sobą. Mark Seemann nazwał to miejsce korzeniem kompozycji (Composition Root): jedno miejsce w aplikacji, możliwie blisko punktu startu, w którym moduły są składane w działającą całość.

```java
public static void main(String[] args) {
    DataSource db = DataSources.fromConfig(args);
    OrderRepository orders = new SqlOrderRepository(db);
    PaymentGateway payments = new HttpPaymentGateway(Config.paymentsUrl());
    PlaceOrder placeOrder = new PlaceOrder(orders, payments);
    new HttpServer(new OrderController(placeOrder)).start();
}
```

Korzeń kompozycji jako jedyny zna konkretne klasy wszystkich kręgów, dlatego należy do kręgu zewnętrznego, poza rdzeniem aplikacji. W aplikacjach opartych na frameworku, na przykład Spring, tę rolę pełni konfiguracja kontenera. Pobieranie obiektów z kontenera w innych miejscach (Service Locator) ukrywa zależności klasy, bo nie widać ich w konstruktorze.

<p class="ref">M. Seemann, „Dependency Injection in .NET” (2011)</p>

---

## 3.4. Wydzielenie przypadku użycia z kontrolera

W starszym kodzie reguły biznesowe często znajdują się w kontrolerze, który odczytuje żądanie, liczy cenę, zapisuje wiersz w bazie i wysyła wiadomość.

```java
@PostMapping("/orders")
public String create(@RequestBody Map<String, String> body) {
    BigDecimal total = new BigDecimal(body.get("amount")).multiply(VAT_FACTOR);  // reguła
    long id = jdbc.insert("INSERT INTO orders ...", body.get("email"), total);
    smtp.send(body.get("email"), "Zamówienie " + id + " na kwotę " + total);
    return "201 " + id;
}
```

Regułę cenową można sprawdzić tylko przez metodę kontrolera, a więc razem z bazą i pocztą. Po zabezpieczeniu zachowania testem charakteryzującym (punkt 2.7) przekształcenie przebiega w czterech krokach:

1. Wydziel przypadek użycia `PlaceOrder` z regułą i kolejnością kroków.
2. Zastąp bezpośrednie wywołania bazy i poczty portami `OrderRepository` i `CustomerNotifier`, zdefiniowanymi obok przypadku użycia.
3. Przenieś implementacje portów i kontroler do pakietu adapterów.
4. Złóż całość w korzeniu kompozycji.

---

## 3.4. Koszty i egzekwowanie granic architektury

Wydzielenie przypadku użycia, portów i adapterów dodaje typy. Opłaca się, gdy aplikacja ma istotne reguły biznesowe oraz skutki zewnętrzne, takie jak płatności czy powiadomienia, które trzeba testować niezależnie. W aplikacji, która tylko zapisuje i odczytuje dane z formularzy, dodatkowe warstwy zwiększają ilość kodu bez odpowiedniego zysku.

Granica, której nikt nie sprawdza, z czasem przestaje obowiązywać. Kierunek zależności sprawdza się automatycznie: testem architektury (na przykład ArchUnit), podziałem na osobne moduły Maven lub Gradle albo modułami platformy Java (JPMS), w których niezadeklarowana zależność się nie kompiluje. W istniejącym kodzie test zapisuje obecne naruszenia i blokuje tylko nowe (zapadka, punkt 8.5).

Żadne z omówionych podejść nie wymaga mikroserwisów. Wszystkie stosuje się wewnątrz jednej aplikacji, także podzielonej na moduły (część 9).

---

## 3.5. Wzorzec projektowy

Pojęcie wzorca pochodzi z architektury budynków. Christopher Alexander opisał wzorzec jako problem, który wielokrotnie występuje w naszym otoczeniu, wraz z rdzeniem rozwiązania, które można zastosować wiele razy, za każdym razem inaczej. Erich Gamma, Richard Helm, Ralph Johnson i John Vlissides przenieśli tę ideę do projektowania obiektowego w katalogu 23 wzorców.

Według nich wzorzec ma cztery podstawowe elementy: nazwę, opis problemu i warunków jego wystąpienia, opis rozwiązania, czyli elementów i relacji między nimi, oraz konsekwencje, czyli korzyści i koszty zastosowania. Wzorzec nie jest gotowym kodem. Ten sam wzorzec przyjmuje różną postać w zależności od języka i problemu.

Konsekwencje są równie ważną częścią wzorca jak rozwiązanie. Strategia ułatwia dodawanie wariantów, ale rozprasza logikę po wielu klasach i wymaga, by ktoś wybierał właściwą strategię. Gdy problem opisany przez wzorzec nie występuje, pozostają tylko te koszty.

<p class="ref">C. Alexander i in., „A Pattern Language” (1977); E. Gamma, R. Helm, R. Johnson, J. Vlissides, „Wzorce projektowe. Elementy oprogramowania obiektowego wielokrotnego użytku”</p>

---

## 3.5. Refaktoryzacja do wzorca, w kierunku wzorca i od wzorca

Joshua Kerievsky proponuje, by wzorce wprowadzać przez refaktoryzację istniejącego kodu, gdy pojawi się problem, który rozwiązują. Opisuje dwa przeciwne błędy. Nadmierne projektowanie (over-engineering) to elastyczność, której nikt nie potrzebuje. Niedostateczne projektowanie (under-engineering) to dopisywanie kolejnych zmian bez poprawiania struktury, aż kod staje się zbyt splątany, by go zmieniać.

Kerievsky rozróżnia trzy kierunki pracy. Refaktoryzacja do wzorca (to a pattern) kończy się jego pełną postacią. Refaktoryzacja w kierunku wzorca (towards a pattern) zatrzymuje się wcześniej, gdy problem zniknął, choć struktura nie odpowiada jeszcze opisowi z katalogu. Refaktoryzacja od wzorca (away from a pattern) usuwa wzorzec, który przestał być potrzebny, na przykład Strategię z jedną implementacją po wycofaniu drugiej metody płatności.

Droga do wzorca prowadzi przez małe kroki: zabezpieczenie zachowania testami, nazwanie tego, co się zmienia, wprowadzenie najwęższego potrzebnego interfejsu i przenoszenie wariantów pojedynczo. Techniki opisuje część 6.

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 3.5. Sygnały nadmiaru wzorca

Wzorzec jest nadmiarem, gdy struktura, którą wprowadza, jest bardziej złożona niż problem, który rozwiązuje. Rozpoznaje się to po następujących sygnałach:

- interfejs od dawna ma jedną implementację i nie służy do testów ani do odwrócenia zależności,
- fabryka zawiera jedno wywołanie konstruktora i nie podejmuje żadnej decyzji,
- konfiguracja obiektów jest trudniejsza do zrozumienia niż kod, który tworzyłby je bezpośrednio,
- dekorator lub pośrednik przekazuje wywołania bez żadnej zmiany,
- dodanie zwykłej funkcji wymaga zmian w kilku klasach wzorca.

Usunięcie wzorca jest refaktoryzacją jak każda inna i przebiega małymi krokami z testami. Najpierw klienci przestają korzystać z warstwy pośredniej, na przykład wywołują konstruktor zamiast fabryki, a potem zbędne typy się usuwa, na przykład przez spłaszczenie hierarchii (punkt 5.6).

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

<!-- _class: part -->
# Część 4. Podstawowe refaktoryzacje

Elementarne przekształcenia zmiennych, metod, pól i klas, z których składają się większe zmiany struktury

---

## 4. Zakres części

Martin Fowler opisuje refaktoryzacje w postaci katalogu. Każda pozycja ma nazwę, motywację, czyli opis problemu, który rozwiązuje, oraz mechanikę: ciąg małych kroków, po których program zachowuje się tak samo jak przed zmianą. Wiele pozycji tworzy pary przeciwne, na przykład wyodrębnienie i wklejenie. O kierunku decyduje to, która postać kodu będzie łatwiejsza do zrozumienia i zmiany.

| Punkt | Techniki | Czego dotyczą |
| --- | --- | --- |
| 4.1-4.3 | wyodrębnienie i wklejenie metody, zmiennej, stałej | wnętrza metody |
| 4.4 | zmiana nazwy | dowolnego elementu programu |
| 4.5-4.6 | przeniesienie metody i pola, wyodrębnienie klasy | podziału kodu między klasy |
| 4.7-4.9 | hermetyzacja pola, kolekcji i warunku | ochrony stanu i reguł obiektu |
| 4.10 | nazwane stałe | wartości zapisanych w kodzie |

<p class="ref">M. Fowler, „Refaktoryzacja. Ulepszanie struktury istniejącego kodu”, wyd. 2</p>

---

## 4. Refaktoryzacje automatyczne i ich granice

Środowisko programistyczne wykonuje większość technik tej części automatycznie. Analizuje program na poziomie symboli, więc wie, które wystąpienia nazwy dotyczą tej samej zmiennej, metody lub klasy, a przed zmianą sprawdza jej warunki, na przykład kolizję nazw.

| Operacja w IntelliJ IDEA | macOS | Windows i Linux |
| --- | --- | --- |
| wyodrębnienie metody | ⌥⌘M | Ctrl+Alt+M |
| wyodrębnienie zmiennej, stałej | ⌥⌘V, ⌥⌘C | Ctrl+Alt+V, Ctrl+Alt+C |
| wklejenie (Inline) | ⌥⌘N | Ctrl+Alt+N |
| zmiana nazwy, przeniesienie | ⇧F6, F6 | Shift+F6, F6 |
| lista refaktoryzacji dostępnych w danym miejscu (Refactor This) | ⌃T | Ctrl+Alt+Shift+T |

Narzędzie nie widzi odwołań, które nie są symbolami języka: nazw w konfiguracji, w zapytaniach SQL zapisanych jako tekst, w wywołaniach przez refleksję i w zapisanych danych. Te miejsca sprawdza się samodzielnie.

---

## 4.1. Wyodrębnienie metody (Extract Method)

Wyodrębnienie metody przenosi fragment kodu do nowej metody, której nazwa opisuje cel fragmentu, a w miejscu fragmentu zostawia wywołanie. Fowler podaje jako kryterium oddzielenie zamiaru od implementacji. Jeżeli ustalenie, co robi fragment, wymaga przeczytania go i przeanalizowania, fragment trafia do metody nazwanej tak, by zamiar był widoczny od razu.

```java
void printOwing(Invoice invoice) {
    printBanner();
    BigDecimal outstanding = outstandingAmount(invoice);   // dawniej pętla sumująca
    printDetails(invoice, outstanding);                     // dawniej kilka wywołań println
}
```

Typowymi sygnałami są komentarz opisujący następny blok kodu, fragment powtórzony w kilku miejscach oraz metoda, która miesza opis przebiegu operacji ze szczegółami jednego kroku. Sama długość metody nie rozstrzyga. Rozstrzyga to, czy fragment ma cel, który da się nazwać.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Extract Function, w wyd. 1 Extract Method)</p>

---

## 4.1. Przepływ danych w wyodrębnianej metodzie

Przed wyodrębnieniem ustala się, jaką rolę pełni we fragmencie każda zmienna lokalna otaczającej metody. Od tego zależy sygnatura nowej metody.

| Rola zmiennej we fragmencie | Postać w nowej metodzie |
| --- | --- |
| tylko odczytywana | parametr |
| zadeklarowana i używana wyłącznie we fragmencie | zmienna lokalna nowej metody |
| modyfikowana we fragmencie i używana po nim | wartość zwracana |
| dwie lub więcej takich zmiennych | podział fragmentu albo obiekt metody (punkt 7.2) |

Java przekazuje do metody kopię wartości zmiennej, a w przypadku obiektu kopię referencji. Przypisanie nowej wartości parametrowi nie zmienia więc zmiennej wywołującego, ale zmiana stanu obiektu wskazywanego przez parametr jest widoczna po powrocie. Fragment wymagający pięciu lub sześciu parametrów jest zwykle źle wybrany albo przetwarza pojęcie bez własnego typu (punkt 7.6).

---

## 4.1. Mechanika wyodrębnienia metody

1. Utwórz nową metodę i nazwij ją według celu fragmentu, nie według sposobu jego działania.
2. Skopiuj fragment do nowej metody bez żadnych poprawek.
3. Zmienne odczytywane zamień na parametry, zmienne używane tylko we fragmencie zadeklaruj w nowej metodzie, a zmienną modyfikowaną zwróć jako wynik.
4. Skompiluj kod.
5. Zastąp pierwotny fragment wywołaniem nowej metody. Jeżeli metoda zwraca wynik, przypisz go do zmiennej, którą fragment modyfikował.
6. Uruchom testy.
7. Wyszukaj ten sam fragment w innych miejscach i zastąp go wywołaniem.

Nowa metoda jest prywatna, dopóki nie ma powodu, by ją udostępnić. Metodę, która nie jest prywatna, statyczna ani `final`, może nadpisać podklasa. Wywołanie w metodzie pierwotnej wykona wtedy kod podklasy w miejsce przeniesionego fragmentu.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Extract Function, mechanika)</p>

---

## 4.1. Przepływ sterowania we fragmencie

Fragment najłatwiej wyodrębnić, gdy ma jedno wejście i jedno wyjście. Instrukcja `return` oraz instrukcje `break` i `continue` dotyczące pętli spoza fragmentu przekazują sterowanie poza fragment. Po przeniesieniu `return` kończy tylko nową metodę, a takie `break` i `continue` przestają się kompilować. Taki fragment przekształca się najpierw tak, by decyzję zwracał jako wartość, na przykład `Optional` lub wartość logiczną sprawdzaną w miejscu wywołania.

Bloki `try`, `finally` i `synchronized` wyznaczają zakres obsługi błędów i blokady. Fragment musi obejmować cały taki blok albo leżeć w całości w jego wnętrzu. Przesunięcie instrukcji do bloku lub poza blok, by wyrównać granice fragmentu, zmienia zakres, w którym się wykonują. Wyjątki kontrolowane (checked exceptions) rzucane we fragmencie i w nim nieobsłużone trzeba zadeklarować w sygnaturze nowej metody.

Kolejność skutków ubocznych pozostaje bez zmian. Jeżeli fragment zapisuje do dziennika, zwiększa licznik albo wysyła komunikat, wywołanie nowej metody musi stać dokładnie tam, gdzie stał fragment, względem wszystkich pozostałych skutków metody.

Odwrotną operacją jest wklejenie metody (punkt 4.3). Stosuje się je, gdy wyodrębniona metoda nie mówi więcej niż jej treść.

---

## 4.2. Wyodrębnienie zmiennej (Extract Variable)

Złożone wyrażenie trudno zrozumieć, bo czytelnik musi sam ustalić znaczenie każdej części. Wyodrębnienie zmiennej przypisuje część wyrażenia do zmiennej lokalnej o nazwie opisującej jej znaczenie. Wartość pośrednią można też obejrzeć w debugerze.

```java
return order.quantity() * order.itemPrice()
     - Math.max(0, order.quantity() - 500) * order.itemPrice() * 0.05
     + Math.min(order.quantity() * order.itemPrice() * 0.1, 100.0);
// po wyodrębnieniu
final double basePrice = order.quantity() * order.itemPrice();
final double quantityDiscount = Math.max(0, order.quantity() - 500) * order.itemPrice() * 0.05;
final double shipping = Math.min(basePrice * 0.1, 100.0);
return basePrice - quantityDiscount + shipping;
```

Zmienna jest `final`, co pokazuje, że przechowuje jedną wartość. Jeżeli wyrażenie ma znaczenie w wielu metodach klasy, wyodrębnia się metodę (Fowler: Replace Temp with Query).

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Extract Variable)</p>

---

## 4.2. Moment i liczba obliczeń wyrażenia

Wyodrębniona zmienna jest obliczana raz, w miejscu deklaracji. W pierwotnym wyrażeniu ta sama część mogła być obliczana później, wielokrotnie albo wcale. Operatory `&&`, `||` i `?:` obliczają prawy argument lub wybraną gałąź tylko wtedy, gdy jest potrzebna, i na tym opiera się ochrona przed `null`:

```java
if (customer != null && customer.loyaltyPoints() > 1000) { ... }
// błędne wyodrębnienie: odczyt następuje przed sprawdzeniem null
int points = customer.loyaltyPoints();
if (customer != null && points > 1000) { ... }
```

Gdy wyrażenie ma skutki uboczne lub zależy od czasu, zmienia się liczba wywołań. Dwa odczyty `clock.instant()` dają dwie chwile, a jedna zmienna jedną. Dwa wywołania `nextInvoiceNumber()` zużywają dwa numery, a jedno zużywa jeden. Taka zmiana bywa pożądana, ale zmienia zachowanie programu i wymaga osobnej decyzji.

---

## 4.2. Wyodrębnienie stałej (Extract Constant)

Wyodrębnienie stałej zastępuje wartość dosłowną (literał) polem `static final` o nazwie opisującej jej znaczenie. Wartość ma wtedy jedno miejsce definicji, a wyszukanie nazwy stałej pokazuje cały kod, który od niej zależy. Powody stosowania tej techniki omawia punkt 4.10.

```java
private static final int FREE_SHIPPING_MIN_ITEMS = 3;
private static final BigDecimal VAT_RATE = new BigDecimal("0.23");
```

Stała nadaje się dla wartości, które zmieniają się razem z programem, czyli przy nowym wydaniu. Wartości zmieniane bez wydania, takie jak cennik, adres serwera czy limit ustalany przez dział sprzedaży, należą do konfiguracji lub bazy danych. W stałej każda ich zmiana wymagałaby kompilacji i wdrożenia.

Nazwa opisuje rolę wartości (`FREE_SHIPPING_MIN_ITEMS`). Nazwa powtarzająca wartość, jak `THREE`, nie niesie informacji.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Replace Magic Literal)</p>

---

## 4.2. Stałe w Javie: niezmienność i wklejanie wartości

Modyfikator `final` zabrania ponownego przypisania pola, ale nie chroni obiektu, na który pole wskazuje. Stałą `static final List<String> COUNTRIES = new ArrayList<>()` dowolny kod może zmienić wywołaniem `COUNTRIES.add(...)`. Kolekcje w stałych tworzy się jako niezmienne, na przykład przez `List.of(...)`, a obiekty w stałych powinny należeć do klas niezmiennych, takich jak `String`, `BigDecimal` czy `LocalDate`.

Pole `static final` typu prostego lub `String`, zainicjalizowane wyrażeniem stałym, jest w specyfikacji języka zmienną stałą (constant variable). Kompilator wstawia jej wartość bezpośrednio do kodu klas, które z niej korzystają. Jeżeli stała należy do biblioteki i jej wartość się zmieni, klasy klienta skompilowane wcześniej używają starej wartości aż do ponownej kompilacji. Stałe typów obiektowych, na przykład `BigDecimal`, są odczytywane w czasie działania programu i tego problemu nie mają.

<p class="ref">The Java Language Specification, 4.12.4 (zmienne stałe), 13.1 i 13.4.9 (zgodność binarna)</p>

---

## 4.3. Wklejenie zmiennej (Inline Variable)

Wklejenie zmiennej jest odwrotnością jej wyodrębnienia: każde użycie zmiennej zastępuje się przypisanym do niej wyrażeniem, a deklarację usuwa. Stosuje się je, gdy nazwa nie mówi więcej niż wyrażenie, jak w `boolean paid = order.isPaid(); return paid;`, albo gdy zmienna przeszkadza w kolejnej refaktoryzacji, na przykład w wyodrębnieniu metody.

1. Sprawdź, czy wyrażenie nie ma skutków ubocznych i czy w każdym miejscu użycia dałoby tę samą wartość co w chwili przypisania.
2. Oznacz zmienną jako `final` i skompiluj kod. Błąd kompilacji oznacza, że zmienna jest przypisywana więcej niż raz i nie można jej wkleić bez dalszych zmian.
3. Zastąp pierwsze użycie wyrażeniem i uruchom testy. Powtarzaj dla kolejnych użyć.
4. Usuń deklarację wraz z przypisaniem i uruchom testy.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Inline Variable)</p>

---

## 4.3. Skutki wklejenia zmiennej

Zmienna zapamiętuje wynik wyrażenia z chwili przypisania. Po wklejeniu wyrażenie jest obliczane w każdym miejscu użycia, w innych momentach. Jeżeli generuje numer dokumentu, odczytuje zegar albo wysyła zapytanie do bazy danych, dwa użycia dostaną dwa numery lub dwie chwile, a zapytanie wykona się dwa razy.

Zadeklarowany typ zmiennej również wpływa na zachowanie, bo kompilator wybiera przeciążoną metodę według typu argumentu:

```java
Integer productId = line.productId();   // metoda zwraca int, zmienna ma typ Integer
productIds.remove(productId);           // remove(Object): usuwa element o tej wartości
productIds.remove(line.productId());    // po wklejeniu remove(int): usuwa element o tym indeksie
```

Kod po wklejeniu kompiluje się bez ostrzeżeń, a lista `List<Integer>` traci inny element niż przed zmianą. Podobnie działa zmienna typu `Object`, do której przypisano tekst, przekazywana do metody przeciążonej dla `Object` i `String`: po wklejeniu wyrażenia typu `String` kompilator wybiera drugą wersję.

---

## 4.3. Wklejenie metody (Inline Method)

Wklejenie metody zastępuje każde jej wywołanie treścią metody, a samą metodę usuwa. Stosuje się je w dwóch sytuacjach: gdy treść metody jest równie czytelna jak jej nazwa, więc pośrednictwo nie wnosi informacji, oraz gdy kilka metod podzielono źle. W drugim przypadku łatwiej jest wkleić je do jednej metody i wyodrębnić na nowo według lepszych granic.

```java
int rating(Driver driver) { return moreThanFiveLateDeliveries(driver) ? 2 : 1; }
boolean moreThanFiveLateDeliveries(Driver driver) { return driver.lateDeliveries() > 5; }
// po wklejeniu
int rating(Driver driver) { return driver.lateDeliveries() > 5 ? 2 : 1; }
```

1. Sprawdź, czy metoda nie jest nadpisywana w podklasach.
2. Zastępuj wywołania treścią metody pojedynczo, uruchamiając testy po każdym.
3. Usuń metodę.

Metoda, której nazwa wyraża regułę dziedziny, zostaje nawet wtedy, gdy ma jedną linię, bo nazwa jest jedynym miejscem, w którym reguła ma nazwę.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Inline Function)</p>

---

## 4.3. Ograniczenia wklejenia metody

Metoda nadpisywana w podklasach jest wywoływana polimorficznie: wersję wybiera się według klasy obiektu (wiązanie dynamiczne, część 5). Wklejenie wersji z klasy bazowej sprawia, że obiekty podklas wykonują kod bazowy.

Argumenty są obliczane raz, przed wejściem do metody. Jeżeli parametr występuje w treści kilka razy, a w jego miejsce wkleja się wyrażenie z wywołania, wyrażenie zostanie obliczone kilka razy. IDE wprowadza wtedy zmienną pomocniczą, przy ręcznym wklejaniu łatwo o tym zapomnieć.

Niektóre właściwości należą do samej metody i nie przechodzą razem z jej treścią. Metoda `synchronized` zakłada blokadę na obiekcie, a wklejona treść wykona się bez niej. Metoda wywoływana przez pośrednika generowanego przez framework (proxy), na przykład oznaczona `@Transactional`, otwiera transakcję tylko przy wywołaniu przez tego pośrednika. Po wklejeniu jej treści do metody bez tej adnotacji transakcja nie jest otwierana.

Metoda publiczna może mieć klientów poza projektem. Wkleja się ją u klientów, których kod się kontroluje, a samą metodę pozostawia.

---

## 4.4. Nazwy jako opis roli i zamiaru

Nazwa jest najczęściej czytaną dokumentacją kodu. Dobra nazwa mówi, jaką rolę element pełni w danym miejscu programu: `overdueInvoices` zamiast `list`, `discountRate` zamiast `d`, `sendReminder` zamiast `process`. Nazwa opisująca tylko typ (`map`, `str`) albo sposób implementacji (`loopAndSum`) zmusza czytelnika do odtworzenia roli z kodu.

Robert C. Martin zaleca, by pojęcia biznesowe nosiły nazwy z dziedziny problemu, którymi posługują się użytkownicy systemu, i by jedno pojęcie miało w całym kodzie jedną nazwę. Gdy to samo pojęcie nazywa się w różnych klasach `client`, `customer` i `buyer`, czytelnik nie wie, czy chodzi o jedną rzecz, czy o trzy.

Długość nazwy odpowiada zasięgowi elementu. Indeks w trzyliniowej pętli może się nazywać `i`. Pole, metoda publiczna i klasa są czytane w miejscach odległych od deklaracji, więc ich nazwy muszą być zrozumiałe bez kontekstu.

Potrzeba zmiany nazwy pojawia się zwykle wtedy, gdy zespół lepiej rozumie problem. Nazwa nadana na początku pracy opisuje pierwsze, niepełne rozumienie.

<p class="ref">R. C. Martin, „Czysty kod”, rozdz. 2</p>

---

## 4.4. Zmiana nazwy (Rename)

Zmiana nazwy w IDE działa na symbolach. Narzędzie zmienia deklarację i wszystkie odwołania do niej, a pomija teksty, które tylko wyglądają tak samo, na przykład zmienną o tej samej nazwie w innej metodzie. Operacja „znajdź i zamień” takiego rozróżnienia nie robi.

Koszt zmiany zależy od zasięgu nazwy. Zmienną lokalną i metodę prywatną zmienia się bez ryzyka dla innych klas. Element publiczny, z którego korzystają inne moduły lub zespoły, wymaga okresu przejściowego (Fowler: Change Function Declaration, wariant migracyjny):

1. Dodaj metodę o nowej nazwie i przenieś do niej treść starej.
2. Zastąp treść starej metody wywołaniem nowej, oznacz starą jako `@Deprecated` i uruchom testy.
3. Przełączaj klientów na nową nazwę pojedynczo.
4. Usuń starą metodę, gdy nie ma już wywołań.

W kodzie legacy zmienia się najpierw nazwy lokalne, potem prywatne, na końcu publiczne. Nazwy lokalne poprawia się w trakcie czytania kodu, bo każda poprawiona nazwa ułatwia zrozumienie dalszej części.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Rename Variable, Rename Field, Change Function Declaration)</p>

---

## 4.4. Nazwy widoczne poza kodem źródłowym

Część nazw jest używana przez mechanizmy, których kompilator i IDE nie analizują:

| Mechanizm | Skutek zmiany nazwy w kodzie |
| --- | --- |
| refleksja z nazwą zapisaną jako tekst (`Class.forName`, `getMethod`) | wyjątek w czasie działania |
| pliki konfiguracyjne i szablony | brak wartości lub błąd przy uruchomieniu |
| odwzorowanie obiektowo-relacyjne (JPA) | odwołanie do nieistniejącej kolumny, błąd zapytań JPQL |
| serializacja do JSON, na przykład przez Jackson | inny klucz w komunikatach |
| zapytania w narzędziach monitorujących | zapytania przestają znajdować wpisy |

Nazwę zewnętrzną można odłączyć od nazwy w kodzie adnotacją, na przykład `@Column(name = "cust_name")` lub `@JsonProperty("customerName")`. Zmiana nazwy w kodzie nie zmienia wtedy formatu danych. Bez takiej adnotacji stara nazwa musi pozostać dostępna, dopóki nie zmienią się wszyscy użytkownicy zewnętrzni.

---

## 4.5. Zazdrość o dane i właściwe miejsce metody

Zazdrość o dane (Feature Envy) to zapach kodu opisany przez Fowlera i Kenta Becka: metoda korzysta z danych innego obiektu częściej niż z danych własnej klasy. Zależy przez to od budowy obcej klasy, a z własną łączy ją niewiele.

```java
class ReminderService {
    boolean isOverdue(Invoice invoice, LocalDate today) {   // korzysta tylko z danych faktury
        return invoice.paidAt() == null
            && invoice.issuedAt().plusDays(invoice.paymentTermDays()).isBefore(today);
    }
}
```

Craig Larman nazywa zasadę przydziału odpowiedzialności ekspertem informacji (Information Expert): zadanie przydziela się klasie, która ma informacje potrzebne do jego wykonania. Metoda umieszczona obok danych zwiększa spójność klasy i zmniejsza sprzężenie między klasami (punkt 3.3). Ocena, czy faktura jest przeterminowana, należy do faktury.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Feature Envy); C. Larman, „Applying UML and Patterns” (GRASP, Information Expert)</p>

---

## 4.5. Przeniesienie metody (Move Method)

1. Sprawdź, z jakich elementów klasy źródłowej metoda korzysta. Elementy używane tylko przez nią można przenieść razem z nią.
2. Sprawdź, czy metoda nie jest zadeklarowana w klasie bazowej ani nadpisana w podklasach. Metody polimorficznej nie przenosi się bez zmiany hierarchii.
3. Skopiuj metodę do klasy docelowej i dostosuj ją: odwołania do obiektu docelowego stają się odwołaniami do jego pól, a dane klasy źródłowej przekazuje się jako parametry.
4. Zastąp treść metody źródłowej wywołaniem nowej metody i uruchom testy.
5. Przełączaj wywołujących na nową metodę pojedynczo, a na końcu usuń metodę źródłową.

```java
class Invoice {                                  // po przeniesieniu
    private LocalDate issuedAt;
    private LocalDate paidAt;
    private int paymentTermDays;
    boolean isOverdue(LocalDate today) {
        return paidAt == null && issuedAt.plusDays(paymentTermDays).isBefore(today);
    }
}
// w ReminderService do czasu usunięcia metody: return invoice.isOverdue(today);
```

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Move Function)</p>

---

## 4.5. Ograniczenia przeniesienia metody

Nie każda metoda korzystająca z cudzych danych powinna zostać przeniesiona. Metoda koordynująca pracę kilku obiektów, na przykład realizacja zamówienia, która rezerwuje towar, pobiera płatność i wysyła potwierdzenie, nie należy do żadnego z nich. Metoda realizująca regułę, która zmienia się niezależnie od danych, na przykład wymienny sposób naliczania odsetek, może celowo leżeć poza klasą danych.

Jeżeli przenoszona metoda potrzebuje wielu pól klasy źródłowej, trzeba przekazać je jako parametry albo dać klasie docelowej referencję do źródłowej. Klasa źródłowa zależy już od docelowej, więc taka referencja tworzy cykl zależności: obie klasy znają się nawzajem i żadnej nie da się zmienić bez sprawdzenia drugiej.

Przeniesienie zmienia obsługę `null`. Metoda usługi mogła jawnie sprawdzać `invoice == null` i zwracać `false`. Wywołanie `invoice.isOverdue(today)` na `null` rzuca `NullPointerException`, zanim metoda się wykona. Zmiana typów parametrów może też zmienić wybór przeciążonej metody (punkt 4.3).

---

## 4.5. Przeniesienie pola (Move Field)

Pole powinno należeć do klasy, która reprezentuje pojęcie opisywane przez jego wartość. Pole w niewłaściwej klasie przyciąga tam metody, które z niego korzystają, a dane, które powinny być wspólne, są powielane w wielu obiektach. Przykładem jest termin płatności przechowywany w każdej fakturze, choć wynika z umowy z klientem. Dwie faktury tego samego klienta mogą wtedy mieć różne terminy, a zmiana umowy wymaga aktualizacji wszystkich faktur.

1. Ukryj pole za metodami dostępu (punkt 4.7), żeby odczyty i zapisy przechodziły przez jedno miejsce.
2. Dodaj pole i metody dostępu w klasie docelowej. Upewnij się, że obiekt źródłowy ma dostęp do obiektu docelowego.
3. Zmień metody dostępu w klasie źródłowej tak, by korzystały z pola w klasie docelowej, i uruchom testy.
4. Usuń pole z klasy źródłowej i uruchom testy. Klientów przełączaj na klasę docelową w kolejnych krokach.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Move Field)</p>

---

## 4.5. Dane wspólne i trwałe przy przenoszeniu pola

Przeniesienie pola do obiektu, który współdzieli wiele obiektów źródłowych, zmienia znaczenie danych. Dotąd każda faktura miała własny termin płatności, po zmianie wszystkie faktury klienta odczytują jedną wartość z umowy. Jeżeli w istniejących danych terminy różniły się w obrębie jednego klienta, trzeba ustalić, czy była to niespójność, czy celowy wyjątek. W drugim przypadku przeniesienie usuwa informację i nie jest refaktoryzacją.

W okresie przejściowym nie utrzymuje się dwóch niezależnie zapisywanych kopii pola. Zapis, który trafi tylko do jednej z nich, wprowadza rozbieżność trudną do wykrycia.

Pole bywa częścią formatu danych. Przeniesienie pola między encjami przenosi kolumnę do innej tabeli i wymaga migracji danych. Zmienia też postać obiektu w serializacji i w komunikatach JSON. Jeżeli pole uczestniczy w `equals` i `hashCode`, obiekty dotąd różne mogą zostać uznane za równe, co zmienia zawartość zbiorów i map.

---

## 4.6. Spójność klasy i oznaki wielu odpowiedzialności

Klasa powstaje zwykle jako jasno określona abstrakcja i z czasem przyjmuje kolejne zadania. Każde dodaje pola i metody, aż klasa łączy kilka pojęć. Spójność (cohesion) opisuje, w jakim stopniu elementy klasy służą jednemu celowi (punkt 3.3). W klasie o niskiej spójności metody dzielą się na grupy, z których każda korzysta z innego podzbioru pól.

Na to, że w klasie ukrywa się druga klasa, wskazują:

- podzbiór pól i metod używanych razem, a rzadko z resztą klasy,
- dane, które zmieniają się razem albo zależą od siebie,
- wspólny przedrostek w nazwach pól, na przykład `customerName`, `customerEmail`, `customerPhone`,
- pole, którego usunięcie odebrałoby sens kilku innym polom.

Taka grupa to zwykle osobne pojęcie dziedziny, na przykład dane kontaktowe, adres czy płatność, które nie dostało własnego typu. Zmiana tego pojęcia wymaga wtedy edycji klasy, która zajmuje się czymś innym.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Extract Class)</p>

---

## 4.6. Wyodrębnienie klasy (Extract Class)

```java
public class Order {
    private final String id;
    private final List<OrderLine> lines;
    private final ContactDetails contact;       // dawniej customerName, customerEmail, customerPhone

    public Order(String id, List<OrderLine> lines, ContactDetails contact) { ... }
    public String customerEmail() { return contact.email(); }   // klienci Order bez zmian
}
public record ContactDetails(String name, String email, String phone) {
    public boolean canReceiveSms() { return phone != null && !phone.isBlank(); }
}
```

1. Utwórz nową klasę i nazwij ją według pojęcia, które reprezentuje.
2. W klasie pierwotnej dodaj pole z obiektem nowej klasy.
3. Przenoś pola pojedynczo (punkt 4.5), uruchamiając testy po każdym.
4. Przenieś metody, które korzystają wyłącznie z przeniesionych pól, uruchamiając testy po każdej.
5. Zdecyduj, czy nowa klasa będzie widoczna dla klientów, czy ukryta za metodami klasy pierwotnej.

---

## 4.6. Ograniczenia wyodrębnienia klasy

Przeniesienie samych pól tworzy klasę danych (Data Class), która ma tylko pola i metody dostępu. Reguły zostają w klasie pierwotnej i sięgają po dane przez metody odczytu, więc podział jest formalny. Przeniesienie metod jest częścią techniki i wykonuje się je zaraz po przeniesieniu pól.

Nowa klasa nie powinna przechowywać referencji do klasy, z której ją wyodrębniono. Taka referencja tworzy cykl zależności i zwykle oznacza, że część metod przydzielono niewłaściwie.

Jeżeli klasa pierwotna udostępnia obiekt nowej klasy, a obiekt jest modyfikowalny, klienci mogą go zmieniać z pominięciem reguł klasy pierwotnej. Dlatego wyodrębnione pojęcia projektuje się w miarę możliwości jako obiekty wartości: niezmienne i porównywane według zawartości (punkt 7.6).

Operacją odwrotną jest wklejenie klasy (Inline Class). Stosuje się je, gdy wyodrębniona klasa straciła własne zadania i tylko przekazuje wywołania.

---

## 4.7. Hermetyzacja i ukrywanie informacji

David Parnas zaproponował w 1972 roku, by dzielić system na moduły według decyzji projektowych, które mogą się zmienić. Każdy moduł ukrywa jedną taką decyzję przed resztą systemu (information hiding, punkt 3.3). Hermetyzacja (encapsulation) to mechanizm języka, który to umożliwia: dane obiektu są dostępne wyłącznie przez jego metody.

Pole publiczne łamie tę zasadę. Każdy kod może zapisać w nim dowolną wartość, więc obiekt nie pilnuje swoich reguł, na przykład nieujemnego salda konta. Sposób przechowywania danych staje się częścią interfejsu i zmiana typu albo reprezentacji pola wymaga zmian u wszystkich klientów. Nie istnieje też miejsce, w którym można wykryć lub zarejestrować zmianę wartości.

Fowler w drugim wydaniu nazywa tę technikę hermetyzacją zmiennej (Encapsulate Variable) i stosuje ją do wszystkich danych dostępnych szerzej niż w jednej funkcji, także do zmiennych globalnych.

<p class="ref">D. L. Parnas, „On the Criteria To Be Used in Decomposing Systems into Modules”, Communications of the ACM, 1972; M. Fowler, „Refaktoryzacja”, wyd. 2 (Encapsulate Variable)</p>

---

## 4.7. Hermetyzacja pola (Encapsulate Field)

```java
account.balance = account.balance.subtract(amount);   // przed: klient zmienia pole publiczne

public class Account {                                // po: pole prywatne, operacja klasy
    private BigDecimal balance;
    public void withdraw(BigDecimal amount) { balance = balance.subtract(amount); }
    public BigDecimal balance() { return balance; }
}
account.withdraw(amount);                             // klient wydaje polecenie
```

1. Dodaj metody odczytu i zapisu pola.
2. Zastępuj bezpośrednie odwołania wywołaniami tych metod, po jednym miejscu.
3. Zmień widoczność pola na `private`. Kompilator wskaże pominięte odwołania.
4. Zastąp wywołania metody zapisu operacjami, które opisują cel zmiany: `withdraw`, `deposit`, `close`. Nieużywaną metodę zapisu usuń (Fowler: Remove Setting Method).

Krok 4 przenosi obliczenie do obiektu, który ma dane. Według zasady „mów, nie pytaj” (Tell, Don't Ask) klient wydaje obiektowi polecenie, zamiast odczytywać stan, obliczać nową wartość i zapisywać ją z powrotem.

---

## 4.7. Ograniczenia hermetyzacji pola

Para metod `get` i `set` dla każdego pola nie chroni reguł obiektu. Klient nadal może ustawić dowolną wartość, tyle że przez metodę. Ochrona zaczyna działać, gdy metoda zapisu zostanie zastąpiona operacjami dziedziny albo usunięta.

Dodanie warunków do nowych operacji, na przykład odrzucenie wypłaty większej niż saldo, zmienia zachowanie programu: wywołanie, które dotąd się udawało, rzuca wyjątek. Wykonuje się to osobno, z testem opisującym nowe zachowanie (punkt 7.8).

Metoda odczytu zwracająca modyfikowalny obiekt, na przykład `java.util.Date` lub tablicę, pozwala zmienić stan właściciela bez wywołania jego metod. Takie wartości zwraca się jako kopie albo zastępuje typami niezmiennymi.

Frameworki odczytują obiekty na różne sposoby. Jackson domyślnie serializuje pola publiczne i publiczne metody `get`. Po ukryciu pola za metodą `balance()`, bez przedrostka `get`, klucz `balance` znika z JSON, a dodanie metody `getDisplayName()` dodaje nowy klucz. JPA wybiera dostęp przez pola albo przez metody według położenia adnotacji `@Id`. Po hermetyzacji sprawdza się, czy format danych pozostał taki sam.

---

## 4.8. Kolekcja jako część stanu obiektu

Ukrycie pola z kolekcją za metodą odczytu nie wystarcza, jeżeli metoda zwraca samą kolekcję. Klient, który dostał referencję do wewnętrznej listy, może dodawać i usuwać elementy bez wiedzy właściciela.

```java
public class Order {
    private final List<OrderLine> lines = new ArrayList<>();
    private BigDecimal total = BigDecimal.ZERO;          // suma aktualizowana przy dodaniu pozycji
    public List<OrderLine> lines() { return lines; }
}
order.lines().add(line);                                 // pozycja dodana, suma nieaktualna
```

Obiekt traci wtedy kontrolę nad regułami dotyczącymi zawartości kolekcji: limitem liczby elementów, zakazem powtórzeń, aktualizacją sumy czy blokadą zmian w zamówieniu już wysłanym. Fowler zaleca, by metoda odczytu nie dawała możliwości zapisu, a zawartość zmieniała się wyłącznie przez metody właściciela.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Encapsulate Collection)</p>

---

## 4.8. Hermetyzacja kolekcji (Encapsulate Collection)

```java
public List<OrderLine> lines() { return List.copyOf(lines); }
public void addLine(OrderLine line) {
    lines.add(line);
    total = total.add(line.amount());
}
```

1. Jeżeli pole z kolekcją jest dostępne bezpośrednio, ukryj je za metodą odczytu (punkt 4.7).
2. Dodaj do właściciela metody dodawania i usuwania elementów.
3. Znajdź miejsca, w których klienci modyfikują kolekcję otrzymaną z metody odczytu, i zastąp je wywołaniami nowych metod.
4. Zmień metodę odczytu tak, by zwracała kolekcję chronioną przed zapisem albo kopię. Uruchom testy.
5. Metodę przyjmującą całą kolekcję (`setLines`) zastąp metodami dodawania albo zmień tak, by kopiowała otrzymaną kolekcję. Bez kopii klient, który przekazał listę, nadal może ją zmieniać.

---

## 4.8. Widok, kopia i niezmienna kopia kolekcji

| Wynik metody odczytu | Próba zapisu przez klienta | Późniejsze zmiany właściciela |
| --- | --- | --- |
| `Collections.unmodifiableList(lines)`, widok | `UnsupportedOperationException` | widoczne |
| `List.copyOf(lines)`, niezmienna kopia | `UnsupportedOperationException` | niewidoczne |
| `new ArrayList<>(lines)`, zwykła kopia | zmienia tylko kopię | niewidoczne |

Widok nie kopiuje danych, ale klient przeglądający go w pętli, gdy właściciel zmienia kolekcję, może otrzymać `ConcurrentModificationException`. `List.copyOf` odrzuca elementy `null`. Żadna postać nie chroni stanu samych elementów. Klient, który modyfikował zwracaną listę, po kroku 4 nadal się kompiluje. Przy niemodyfikowalnej liście błąd ujawnia się w czasie działania, a przy zwykłej kopii zmiana bez żadnego sygnału trafia tylko do kopii. Dlatego krok 3 wykonuje się przed krokiem 4.

---

## 4.9. Warunek jako reguła dziedziny

Warunek w instrukcji `if` często zapisuje regułę biznesową w kategoriach implementacji: porównań pól, dat i stałych. Czytelnik musi odtworzyć regułę z wyrażenia.

```java
if (order.status() == Status.PAID
        && order.shippedAt() == null
        && order.paidAt().plusDays(14).isAfter(now)) { ... }
```

Fowler opisuje dwie techniki nadające takim warunkom nazwy. Rozkład warunku (Decompose Conditional) wyodrębnia warunek i każdą z gałęzi do metod nazwanych według znaczenia. Scalenie wyrażenia warunkowego (Consolidate Conditional Expression) łączy kilka sprawdzeń prowadzących do tego samego wyniku w jedno wyrażenie, a potem w jedną metodę. Kod pyta wtedy o regułę, na przykład o to, czy zamówienie można anulować, a sposób sprawdzenia znajduje się w jednym miejscu. Robert C. Martin ujmuje to zalecenie jako hermetyzację warunków (Encapsulate Conditionals).

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Decompose Conditional, Consolidate Conditional Expression); R. C. Martin, „Czysty kod”, rozdz. 17 (G28)</p>

---

## 4.9. Hermetyzacja warunku (Encapsulate Conditional)

```java
if (order.isCancellable(now)) { ... }

private static final Period CANCELLATION_PERIOD = Period.ofDays(14);   // stała klasy Order
public boolean isCancellable(LocalDateTime now) {          // metoda klasy Order
    return status == Status.PAID && shippedAt == null && withinCancellationPeriod(now);
}
private boolean withinCancellationPeriod(LocalDateTime now) {
    return paidAt.plus(CANCELLATION_PERIOD).isAfter(now);
}
```

1. Wyodrębnij najmniejsze części warunku do zmiennych lub metod o nazwach opisujących znaczenie. Nie zmieniaj kolejności części.
2. Wyodrębnij cały warunek do metody nazwanej według reguły.
3. Jeżeli metoda korzysta głównie z danych jednego obiektu, przenieś ją do jego klasy (punkt 4.5).
4. Jeżeli tę samą regułę sprawdzają warunki w innych miejscach, zastąp je wywołaniem nowej metody. Najpierw sprawdź testami, że wszystkie wersje dają te same wyniki (punkt 7.4).

---

## 4.9. Zachowanie logiki przy przekształcaniu warunków

Operatory `&&` i `||` obliczają prawy argument tylko wtedy, gdy lewy nie przesądza o wyniku. Często jedna część warunku chroni drugą: w `paidAt != null && paidAt.isBefore(limit)` sprawdzenie `null` zapobiega wyjątkowi. Wyodrębniona metoda musi zawierać obie części, w tej samej kolejności. Zmiana kolejności zmienia też zbiór wywoływanych metod, co ma znaczenie, gdy mają skutki uboczne lub są kosztowne.

Zaprzeczenie porównania obejmuje równość. Zaprzeczeniem `a.isAfter(b)` jest `!a.isAfter(b)`, czyli „wcześniej albo w tej samej chwili”, a nie `a.isBefore(b)`. Pomyłka przesuwa granicę reguły o przypadek, którego testy często nie sprawdzają. Warunki złożone przekształca się prawami De Morgana (punkt 7.9).

Metoda nazwana jak pytanie (`isCancellable`) powinna tylko zwracać odpowiedź. Bertrand Meyer opisuje to jako rozdzielenie poleceń i zapytań (Command-Query Separation): zapytanie nie zmienia stanu, więc można je wywołać dowolną liczbę razy i w dowolnym miejscu warunku.

<p class="ref">B. Meyer, „Object-Oriented Software Construction”, wyd. 2</p>

---

## 4.10. Magiczne liczby i ukryte decyzje

Magiczna liczba to wartość dosłowna w kodzie, której znaczenie nie wynika z zapisu. Liczba `10` w warunku `quantity >= 10` może oznaczać minimalne zamówienie hurtowe, limit pozycji w koszyku albo próg darmowej dostawy. Czytelnik musi zgadywać, a przy zmianie reguły musi przejrzeć wszystkie wystąpienia liczby i dla każdego ustalić, czy dotyczy tej samej decyzji.

Źródłem problemu jest ukryta decyzja biznesowa lub techniczna. Ta sama wartość w kilku miejscach może wyrażać kilka niezależnych decyzji, które dziś przypadkiem mają tę samą wartość. Wspólna stała połączyłaby reguły, które powinny zmieniać się osobno (punkt 3.1). Z kolei ta sama decyzja zapisana jako literał w kilku miejscach jest powtórzeniem wiedzy.

To samo dotyczy tekstów o znaczeniu sterującym, takich jak kody statusów `"PAID"` czy nazwy kanałów sprzedaży. Fowler w drugim wydaniu opisuje technikę jako zastąpienie magicznego literału (Replace Magic Literal).

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Replace Magic Literal)</p>

---

## 4.10. Nazwane stałe zamiast magicznych liczb (Replace Magic Numbers with Named Constants)

```java
if (order.itemCount() >= 10) total = total.multiply(new BigDecimal("0.95"));     // przed
if (cart.size() > 10) throw new CartLimitExceeded();

private static final int WHOLESALE_MIN_ITEMS = 10;                                // po
private static final BigDecimal WHOLESALE_PRICE_FACTOR = new BigDecimal("0.95");
private static final int MAX_CART_ITEMS = 10;
if (order.itemCount() >= WHOLESALE_MIN_ITEMS) total = total.multiply(WHOLESALE_PRICE_FACTOR);
if (cart.size() > MAX_CART_ITEMS) throw new CartLimitExceeded();
```

1. Dla każdego wystąpienia literału ustal, jaką decyzję wyraża.
2. Utwórz osobną stałą dla każdej decyzji, także gdy kilka decyzji ma tę samą wartość. Nazwij ją według roli i umieść w klasie, której dotyczy decyzja.
3. Zastępuj wystąpienia pojedynczo, sprawdzając znaczenie każdego z nich, i uruchamiaj testy.

Dwie dziesiątki w przykładzie wyrażają różne decyzje, więc otrzymują dwie stałe.

---

## 4.10. Granice stosowania nazwanych stałych

Nie każdy literał jest magiczny. Wartości, których znaczenie wynika z zapisu, takie jak `0` na początku pętli, `1` jako krok czy `100` przy przeliczaniu procentów, nie wymagają nazwy. Stała `ONE_HUNDRED` nie dodaje informacji.

Postać stałej musi odpowiadać postaci literału. `new BigDecimal(0.1)` tworzy liczbę równą binarnemu przybliżeniu, `0.1000000000000000055511151231257827...`, a `new BigDecimal("0.1")` dokładnie `0.1`. Zamiana jednej postaci na drugą przy wyodrębnianiu stałej zmienia wyniki obliczeń.

Kilka stałych dotyczących jednego pojęcia zwykle oznacza brakujący typ. Zbiór stałych wyliczających możliwe wartości, na przykład statusy, zastępuje się typem wyliczeniowym (punkt 6.3). Stałe jednej reguły, na przykład progi i stawki rabatu, przenosi się do klasy, która tę regułę realizuje. Wartości ustalane poza zespołem i zmieniane bez wydania programu przenosi się do konfiguracji (punkt 4.2).

---

## 4. Kolejność stosowania podstawowych technik

Techniki tej części rzadko stosuje się pojedynczo. Porządkowanie długiej metody przebiega zwykle tak:

1. Zabezpieczenie zachowania testem charakteryzującym (punkt 2.7).
2. Zmiana nazw zmiennych lokalnych i wprowadzenie nazwanych stałych (4.4, 4.10). Kod zaczyna opisywać problem językiem dziedziny.
3. Wyodrębnienie zmiennych i metod (4.2, 4.1), które ujawnia kroki algorytmu.
4. Wklejenie zmiennych i metod, które utrudniają kolejne kroki (4.3).
5. Przeniesienie metod i pól oraz wyodrębnienie klas (4.5, 4.6), które przydziela zachowanie klasom posiadającym dane.
6. Hermetyzacja pól, kolekcji i warunków (4.7-4.9), po której nowe klasy chronią swoje reguły.

Każdy krok kończy się działającym programem i przechodzącymi testami, więc pracę można przerwać po dowolnym z nich. Kolejność jest orientacyjna: wklejenie bywa potrzebne przed wyodrębnieniem, a nazwy poprawia się na każdym etapie.

---

<!-- _class: part -->
# Część 5. Refaktoryzacje hierarchii klas

Przenoszenie stanu i zachowania między klasami powiązanymi dziedziczeniem oraz zastępowanie dziedziczenia kompozycją

---

## 5. Zakres części

Hierarchia klas powstaje stopniowo. Po latach część jej poziomów nie odpowiada już żadnemu pojęciu dziedziny, a część pojęć nie ma własnego poziomu. Techniki tej części zmieniają rozmieszczenie stanu i zachowania w hierarchii albo zastępują dziedziczenie innym mechanizmem.

| Punkt | Technika | Kierunek zmiany |
| --- | --- | --- |
| 5.1 | przeniesienie metody i pola w górę | z podklas do klasy bazowej |
| 5.2 | przeniesienie metody i pola w dół | z klasy bazowej do podklas |
| 5.3, 5.4 | wyodrębnienie klasy bazowej i podklasy | nowy poziom hierarchii |
| 5.5 | wyodrębnienie interfejsu | wspólny typ bez wspólnej implementacji |
| 5.6 | spłaszczenie hierarchii | usunięcie poziomu |
| 5.7 | kompozycja zamiast dziedziczenia | delegowanie w miejsce dziedziczenia |

Najpierw omówione są mechanizmy języka, od których zależy poprawność tych zmian, a na końcu ich skutki dla konstruktorów, klientów i zapisanych danych.

---

## 5. Dziedziczenie implementacji i podtypowanie

Słowo `extends` w Javie łączy dwa mechanizmy. Dziedziczenie implementacji (implementation inheritance) sprawia, że podklasa otrzymuje pola i metody klasy bazowej. Podtypowanie (subtyping) sprawia, że obiekt podklasy można przekazać wszędzie tam, gdzie oczekiwany jest obiekt klasy bazowej. Interfejs daje podtypowanie bez dziedziczenia stanu: nie ma pól obiektu, a jedyną implementacją, którą przekazuje klasom, są metody `default` (od Javy 8).

Wspólny kod uzasadnia pierwszy mechanizm, ale `extends` zawsze wprowadza oba. Klasa `ArchivedInvoice extends Invoice`, utworzona po to, by użyć kilku metod faktury, staje się fakturą dla całego systemu. Można ją przekazać do metod księgujących, wysyłkowych i korygujących, także tych, które dla dokumentu archiwalnego nie mają sensu.

Przed każdą zmianą hierarchii rozstrzyga się więc dwie odrębne kwestie: czy klasy mają wspólny kod oraz czy są wariantami jednego pojęcia, które klienci mogą traktować jednakowo. Wspólnemu kodowi wystarcza wspólny współpracownik (punkt 5.7). Dziedziczenie jest uzasadnione dopiero wtedy, gdy klasy są wariantami jednego pojęcia.

---

## 5. Podtyp behawioralny i zasada podstawienia Liskov

Barbara Liskov sformułowała w 1987 roku wymaganie znane jako zasada podstawienia (punkt 3.2). Typ S jest podtypem typu T, jeżeli obiekt S można użyć w każdym programie napisanym dla T bez naruszenia poprawności tego programu. W pracy z Jeannette Wing z 1994 roku warunek opisano przez kontrakt: podtyp nie może wzmacniać warunków wstępnych metod ani osłabiać warunków końcowych i musi zachowywać niezmienniki typu bazowego (punkt 7.8) oraz regułę historii (punkt 3.2).

Kompilator sprawdza wyłącznie zgodność sygnatur. Podklasa `TermDeposit`, której metoda `withdraw` rzuca wyjątek przed końcem lokaty, kompiluje się poprawnie, ale łamie kontrakt konta, według którego wypłata kwoty nieprzekraczającej salda się udaje. Każdy kod przyjmujący `Account` musi wtedy sprawdzać rzeczywisty typ obiektu.

Zgodność z kontraktem sprawdzają testy kontraktowe: jeden zestaw testów, napisany dla typu bazowego, uruchamiany dla każdej podklasy. Testy wywołują metody przez typ bazowy, bo tylko wtedy ujawniają błędy wyboru metody opisane dalej.

<p class="ref">B. Liskov, „Data Abstraction and Hierarchy”, OOPSLA 1987; B. Liskov, J. Wing, „A Behavioral Notion of Subtyping”, ACM TOPLAS, 1994</p>

---

## 5. Wiązanie dynamiczne i statyczne

Kod wykonywany przy wywołaniu metody jest wybierany w dwóch etapach. Kompilator wybiera sygnaturę według typów statycznych, czyli zadeklarowanych typów zmiennych i argumentów. W czasie działania maszyna wirtualna wybiera implementację tej sygnatury według rzeczywistej klasy obiektu. Drugi etap to wiązanie dynamiczne (dynamic dispatch), na którym opiera się polimorfizm. Metody prywatne i wywołania przez `super` są wiązane statycznie.

| Mechanizm | Kto wybiera | Na podstawie |
| --- | --- | --- |
| nadpisanie (override) | maszyna wirtualna | klasy obiektu, na którym wywołano metodę |
| przeciążenie (overload) | kompilator | typów statycznych argumentów |
| pole o tej samej nazwie w podklasie | kompilator | typu statycznego zmiennej |
| metoda `static` o tej samej sygnaturze | kompilator | typu statycznego |

Pole i metoda statyczna w podklasie przesłaniają (hide) element klasy bazowej, nie nadpisują go. Adnotacja `@Override` daje błąd kompilacji, gdy metoda niczego nie nadpisuje.

<p class="ref">The Java Language Specification, 8.3, 8.4.8 i 15.12; J. Bloch, „Java. Efektywne programowanie”, wyd. 3, Item 40</p>

---

## 5. Przeciążanie metod a zmiana hierarchii

Przeciążenie jest wybierane raz, podczas kompilacji, według zadeklarowanego typu argumentu. Po wyodrębnieniu klasy bazowej lub interfejsu zmienne i kolekcje dostają typ ogólniejszy, a wywołanie, które dotąd wybierało wersję szczegółową, wybiera ogólną.

```java
BigDecimal fee(Payment payment)        { return STANDARD_FEE; }
BigDecimal fee(CardPayment payment)    { return CARD_FEE; }

for (Payment payment : payments) {     // lista typu List<Payment>
    total = total.add(fee(payment));   // zawsze fee(Payment), także dla płatności kartą
}
```

Kod kompiluje się bez ostrzeżeń, a testy wywołujące `fee` na zmiennej typu `CardPayment` nadal przechodzą. Bloch zaleca unikanie przeciążeń o tej samej liczbie parametrów spokrewnionych typów. Zachowanie zależne od rodzaju obiektu zapisuje się jako metodę nadpisywaną: `payment.fee()`.

<p class="ref">J. Bloch, „Java. Efektywne programowanie”, wyd. 3, Item 52</p>

---

## 5. Użycia hierarchii poza deklaracjami klas

Zmiana hierarchii dotyczy wszystkich miejsc, które zależą od relacji między klasami. Wyszukanie słowa `extends` pokazuje tylko podklasy w bieżącym repozytorium. Przed zmianą sprawdza się także:

- podklasy w innych repozytoriach, jeżeli klasa należy do biblioteki,
- sprawdzenia `instanceof`, rzutowania i instrukcje `switch` po typie,
- nazwy klas zapisane jako tekst w konfiguracji, wywołaniach refleksji i szablonach,
- rejestracje w kontenerze wstrzykiwania zależności, który wybiera implementację według typu,
- odwzorowanie hierarchii encji w bazie danych i typy zapisywane w komunikatach JSON,
- strumienie serializacji Javy zapisane w plikach, pamięci podręcznej lub kolejkach.

Każde z tych miejsc może przestać działać, choć projekt nadal się kompiluje. Dwie ostatnie pozycje oznaczają, że hierarchia jest częścią formatu danych. Skutki zmian dla klientów i danych omawiają slajdy na końcu tej części.

---

## 5.1. Przeniesienie metody w górę (Pull Up Method)

Gdy kilka podklas ma metody o tym samym działaniu, każda zmiana reguły wymaga zmiany wszystkich kopii, a pominięcie jednej sprawia, że warianty zaczynają działać różnie. Przeniesienie metody w górę zostawia jedną wersję w klasie bazowej. Klient pracujący na typie bazowym może ją wtedy wywołać bez znajomości podklasy.

```java
public abstract class Payment {
    public abstract BigDecimal amount();
    public abstract String method();
    public String describe() {                    // dawniej osobno w każdej podklasie
        return method() + ": " + amount();
    }
}
```

Metody porównuje się według zachowania, a nie zapisu. Konkatenacja i `String.format` mogą dawać ten sam wynik, a dwie identyczne tekstowo metody mogą korzystać z pól o różnym znaczeniu. Metodę umieszcza się na najniższym poziomie hierarchii, który obejmuje wszystkie podklasy z jej kopiami, i tylko wtedy, gdy jest poprawna dla każdej podklasy tego poziomu.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Pull Up Method)</p>

---

## 5.1. Mechanika przeniesienia metody w górę

1. Porównaj metody w podklasach. Jeżeli robią to samo różnymi sposobami, doprowadź je do tej samej postaci, uruchamiając testy po każdej zmianie.
2. Sprawdź, z czego metody korzystają. Brakujące w klasie bazowej pola i metody przenieś najpierw w górę albo zadeklaruj w klasie bazowej jako metody abstrakcyjne.
3. Jeżeli sygnatury się różnią, doprowadź je do jednej postaci zmianą nazwy lub parametrów (punkt 4.4).
4. Skopiuj jedną wersję do klasy bazowej i skompiluj kod.
5. Usuń metodę z pierwszej podklasy i uruchom testy. Powtórz dla kolejnych podklas.

Gdy metody różnią się jednym krokiem, w górę przenosi się wspólny szkielet, a różniący się krok pozostaje w podklasach jako implementacja metody abstrakcyjnej. Tak powstaje metoda szablonowa (punkt 6.12).

Powtórzone przypisania w konstruktorach podklas przenosi się do konstruktora klasy bazowej, wywoływanego przez `super(...)` (Fowler: Pull Up Constructor Body).

---

## 5.1. Przeniesienie pola w górę (Pull Up Field)

Przeniesienie pola w górę dotyczy pól zadeklarowanych osobno w kilku podklasach. Warunkiem jest to samo znaczenie pól. Zgodna nazwa i typ nie wystarczają. Pole `String reference` w płatności kartą może oznaczać numer transakcji u operatora, a w przelewie tytuł przelewu. Mimo zgodnej nazwy i typu oba pola zostają w podklasach.

1. Sprawdź, czy pola mają to samo znaczenie i typ oraz czy są ustawiane w ten sam sposób.
2. Nadaj im tę samą nazwę.
3. Dodaj w klasie bazowej pole `private` i parametr konstruktora. Podklasy przekazują wartość przez `super(...)`.
4. Usuń pola z podklas i uruchom testy.

Mechanika Fowlera tworzy w klasie bazowej pole dostępne dla podklas, w Javie `protected`. Takie pole jest dostępne dla każdej podklasy, także napisanej w przyszłości, i dla całego pakietu, więc klasa bazowa nie kontroluje jego zmian. Pole prywatne z metodą odczytu zachowuje hermetyzację (punkt 4.7).

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Pull Up Field)</p>

---

## 5.1. Przesłanianie pól i pola statyczne

Jeżeli po dodaniu pola w klasie bazowej deklaracja w podklasie pozostanie, obiekt ma dwa niezależne pola o tej samej nazwie. Pole podklasy przesłania pole bazowe: metody podklasy czytają jedno, metody klasy bazowej drugie, a kompilator nie zgłasza błędu.

```java
class Payment { protected BigDecimal amount; BigDecimal total() { return amount; } }
class CardPayment extends Payment {
    protected BigDecimal amount;                 // pozostałość: przesłania pole klasy Payment
    CardPayment(BigDecimal value) { amount = value; }
}
new CardPayment(BigDecimal.TEN).total();         // null, bo total() czyta pole klasy Payment
```

Przeniesienie pola statycznego łączy wartości. Jeżeli każda podklasa miała własny licznik utworzonych obiektów, po przeniesieniu istnieje jeden licznik wspólny dla wszystkich podklas. Taka zmiana bywa zamierzona, ale zmienia wyniki programu.

---

## 5.2. Przeniesienie w dół (Push Down Method / Field)

Klasa bazowa deklaruje operacje, które obiecuje każdy jej podtyp. Jeżeli operacja ma sens tylko dla części podklas, pozostałe implementują ją sztucznie. Fowler i Beck nazywają ten zapach odrzuconym spadkiem (Refused Bequest): podklasa dziedziczy metody, których nie chce lub nie może obsłużyć.

```java
public abstract class Account {
    public void setOverdraftLimit(BigDecimal limit) { ... }     // dotyczy tylko kont osobistych
}
public class SavingsAccount extends Account {
    @Override public void setOverdraftLimit(BigDecimal limit) {
        throw new UnsupportedOperationException();
    }
}
```

Sygnałami są `UnsupportedOperationException` w podklasach, pole klasy bazowej puste w części obiektów oraz wywołania poprzedzone sprawdzeniem `instanceof`. Przeniesienie w dół umieszcza metodę lub pole tylko w podklasach, które ich potrzebują.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Push Down Method, Push Down Field, Refused Bequest)</p>

---

## 5.2. Mechanika i skutki przeniesienia w dół

1. Znajdź klientów, którzy wywołują metodę lub odczytują pole przez typ bazowy.
2. Zmień ich tak, by korzystali z typu podklasy. Jeżeli klient nie zna podklasy, trzeba zmienić jego projekt, na przykład przekazywać mu obiekt podklasy.
3. Skopiuj metodę do podklas, które jej potrzebują, i usuń ją z klasy bazowej. Pola przenosi się po metodach, które z nich korzystają.
4. Usuń sztuczne implementacje z pozostałych podklas i uruchom testy.

Dla klientów przeniesienie w górę i w dół nie są symetryczne. Metodę przeniesioną do klasy bazowej klient nadal znajduje, bo maszyna wirtualna szuka metod także w klasach nadrzędnych. Metody przeniesionej do podklasy nie znajdzie klient wywołujący ją przez typ bazowy. Jego kod źródłowy przestaje się kompilować, a kod skompilowany wcześniej kończy się błędem `NoSuchMethodError`. W bibliotece przeniesienie w dół jest więc zmianą niezgodną wstecz.

---

## 5.3. Wyodrębnienie klasy bazowej (Extract Superclass)

Dwie klasy o podobnych polach i metodach mogą być wariantami jednego pojęcia, które nie ma jeszcze nazwy w kodzie. Wyodrębnienie klasy bazowej tworzy dla nich wspólnego przodka i przenosi do niego wspólny stan i zachowanie.

```java
public abstract class Document {                 // faktura i nota korygująca są dokumentami
    private final String number;
    private final LocalDate issueDate;
    protected Document(String number, LocalDate issueDate) { ... }
    public final boolean isIssuedIn(YearMonth month) {
        return YearMonth.from(issueDate).equals(month);
    }
}
public final class Invoice extends Document { ... }
public final class CreditNote extends Document { ... }
```

Nazwa klasy bazowej powinna być nazwą pojęcia z dziedziny. Nazwa w rodzaju `BaseService`, `AbstractCommon` czy `Helper` wskazuje, że klasy łączy wyłącznie wspólny kod. Wtedy właściwsze jest wyodrębnienie klasy (punkt 4.6) i delegowanie do niej.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Extract Superclass)</p>

---

## 5.3. Mechanika wyodrębnienia klasy bazowej

1. Utwórz pustą klasę bazową, abstrakcyjną, jeżeli nie będą powstawać jej bezpośrednie obiekty.
2. Dołączaj do niej klasy pojedynczo przez `extends`, uruchamiając testy po każdej.
3. Przenoś w górę wspólne pola (punkt 5.1), zaczynając od używanych przez wspólne metody.
4. Przenoś w górę wspólne metody. Metody o różnej treści, ale wspólnej roli, zadeklaruj w klasie bazowej jako abstrakcyjne.
5. U klientów obu klas zmień typ zmiennych na klasę bazową tam, gdzie jest to możliwe, pamiętając o wyborze przeciążeń.

Konstruktory nie są dziedziczone. Każda podklasa wywołuje konstruktor klasy bazowej i zachowuje swoje dotychczasowe konstruktory publiczne. Przeniesiony do klasy bazowej konstruktor nie może wywoływać metod nadpisywanych przez podklasy (slajd o konstruktorach na końcu części).

Java pozwala dziedziczyć po jednej klasie. Wyodrębniona klasa bazowa zajmuje to miejsce na stałe, więc klasy nie mogą dziedziczyć po innej klasie, na przykład wymaganej przez framework. Wspólny typ można wtedy opisać interfejsem (punkt 5.5), a wspólny kod przenieść do współpracownika.

---

## 5.4. Wyodrębnienie podklasy (Extract Subclass)

Gdy część obiektów klasy ma dodatkowe dane lub zachowanie, klasa zapisuje to zwykle polem znacznikowym i polami, które w pozostałych obiektach mają wartość `null`. Każda metoda zależna od wariantu sprawdza znacznik, a konstruktor przyjmuje parametry potrzebne tylko w jednym wariancie.

```java
new Shipment(address, weight, true, 3);      // przed: carryIn == true, floor == 3
new Shipment(address, weight, false, null);  // floor typu Integer, dla zwykłej przesyłki null

public final class CarryInShipment extends Shipment {          // po
    private final int floor;
    CarryInShipment(Address address, BigDecimal weight, int floor) {
        super(address, weight); this.floor = floor;
    }
    @Override public BigDecimal cost() {
        return super.cost().add(FEE_PER_FLOOR.multiply(BigDecimal.valueOf(floor)));
    }
}
```

Wyodrębnienie podklasy zastępuje znacznik typem. Dane i zachowanie wariantu trafiają do podklasy, a w klasie bazowej zostaje to, co wspólne. Fowler w drugim wydaniu opisuje tę technikę jako zastąpienie kodu typu podklasami (Replace Type Code with Subclasses).

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 1 (Extract Subclass), wyd. 2 (Replace Type Code with Subclasses)</p>

---

## 5.4. Mechanika wyodrębnienia podklasy

Konstruktor zawsze tworzy obiekt swojej klasy, więc nie może zwrócić obiektu podklasy. Dlatego pierwszym krokiem jest ukrycie tworzenia obiektów za metodami fabrykującymi (Fowler: Replace Constructor with Factory Function).

1. Dodaj metody statyczne tworzące obiekty, na przykład `Shipment.standard(...)` i `Shipment.carryIn(...)`, i przełącz na nie klientów konstruktora.
2. Utwórz podklasę i zmień odpowiednią metodę fabrykującą tak, by tworzyła jej obiekty. Uruchom testy.
3. Przenieś do podklasy pola i metody wariantu (punkt 5.2). Gałęzie warunków sprawdzających znacznik zastąp metodami nadpisanymi w podklasie.
4. Gdy żadna metoda nie sprawdza już znacznika, usuń go.

Jeżeli klienci pytali o znacznik (`shipment.isCarryIn()`), zastępuje się to metodą wyrażającą potrzebę klienta. Sprawdzenie `instanceof` przeniosłoby wiedzę o wariantach do klienta. Gdy znacznik jest zapisywany w bazie danych, staje się zwykle kolumną rozróżniającą typ w odwzorowaniu hierarchii (slajdy na końcu części).

---

## 5.4. Ograniczenia wyodrębnienia podklasy

Klasa obiektu jest ustalana przy tworzeniu i nie może się później zmienić. Podklasa nadaje się więc tylko dla wariantu stałego przez całe życie obiektu. Jeżeli wariant się zmienia, na przykład konto przechodzi ze stanu aktywnego do zablokowanego, właściwy jest wzorzec Stan (punkt 6.7) albo pole przechowujące obiekt strategii.

Hierarchia podklas wyraża jedną oś zmienności. Gdy obiekty różnią się kilkoma niezależnymi cechami, na przykład sposobem dostawy i sposobem płatności, każda kombinacja wymaga osobnej podklasy. Dwie cechy po trzy warianty dają dziewięć klas, a każda kolejna cecha mnoży tę liczbę. Gamma i współautorzy opisują to zjawisko jako eksplozję podklas. Niezależne cechy wyraża się wtedy osobnymi obiektami, z których składa się obiekt główny (punkt 5.7 oraz wzorce Strategia i Dekorator, punkty 6.1 i 6.6).

<p class="ref">E. Gamma, R. Helm, R. Johnson, J. Vlissides, „Wzorce projektowe” (Dekorator, warunki stosowania)</p>

---

## 5.5. Wyodrębnienie interfejsu (Extract Interface)

Klient zależy od całej klasy, nawet gdy korzysta z dwóch jej metod. Każda zmiana klasy wymaga sprawdzenia klienta, a w teście trzeba utworzyć pełny obiekt tej klasy. Klient nie może też pracować z innymi klasami, które dostarczają tych samych operacji.

Wyodrębnienie interfejsu tworzy interfejs z operacjami potrzebnymi grupie klientów. Interfejs opisuje rolę, którą obiekt pełni wobec tych klientów. Fowler nazywa takie interfejsy interfejsami ról (role interface), w odróżnieniu od interfejsów powtarzających wszystkie metody jednej klasy. Jest to zastosowanie zasady segregacji interfejsów (punkt 3.2).

```java
public interface Billable {                       // rola: pozycja na rachunku
    BigDecimal netAmount();
    VatRate vatRate();
}
public final class Invoice {
    public void addItem(Billable item) { ... }    // dawniej addItem(Product) i addItem(Service)
}
```

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 1 (Extract Interface); M. Fowler, „RoleInterface”, martinfowler.com</p>

---

## 5.5. Mechanika i kontrakt interfejsu

1. Zbierz metody, których używa dana grupa klientów.
2. Utwórz interfejs z tymi metodami i dodaj `implements` do klasy oraz do innych klas, które pełnią tę samą rolę.
3. Zmieniaj typy parametrów i pól u klientów na interfejs, po jednym kliencie, uruchamiając testy.

`implements` gwarantuje zgodność sygnatur, a nie zachowania. Kontrakt interfejsu opisuje się w dokumentacji i sprawdza testami kontraktowymi uruchamianymi dla każdej implementacji. Metodę `default` otrzymuje każda implementacja, więc musi być poprawna dla wszystkich i korzystać wyłącznie z innych operacji interfejsu.

Zmiana typu parametru metody publicznej zmienia jej deskryptor w pliku klasy. Klient skompilowany ze starą wersją biblioteki szuka metody `addItem(Product)` i kończy działanie błędem `NoSuchMethodError`, choć jego kod źródłowy skompilowałby się z nową wersją. W bibliotece zostawia się starą metodę, która deleguje do nowej. Obie są wtedy przeciążeniami o spokrewnionych typach parametrów, więc muszą działać tak samo (reguły wyboru przeciążeń opisano na początku części).

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 1 (Extract Interface)</p>

---

## 5.6. Spłaszczenie hierarchii (Collapse Hierarchy)

Po przenoszeniu zachowania w górę i w dół zdarza się, że podklasa przestaje się czymkolwiek istotnym różnić od klasy bazowej. Taki poziom zwiększa liczbę klas do przejrzenia i sugeruje rozróżnienie, które nie istnieje.

```java
public class EmailNotification extends Notification {        // przed: cała treść podklasy
    public EmailNotification(String to, String body) { super(to, body, Channel.EMAIL); }
}
public static Notification email(String to, String body) {   // po: metoda fabrykująca w Notification
    return new Notification(to, body, Channel.EMAIL);
}
```

Sygnałami są podklasa bez pól i bez nadpisanych metod, metody, które tylko wywołują wersję z `super`, oraz para klas, z których tylko jedna ma obiekty i obie zmieniają się zawsze razem.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Collapse Hierarchy)</p>

---

## 5.6. Mechanika i ograniczenia spłaszczenia hierarchii

1. Wybierz klasę, która zostanie, zwykle tę, której nazwa lepiej opisuje pojęcie.
2. Przenieś stan i zachowanie drugiej klasy do wybranej (punkty 5.1 i 5.2). Jedyną rzeczywistą różnicę, na przykład wartość przekazywaną do konstruktora, zapisz w metodzie fabrykującej.
3. Przełącz klientów usuwanej klasy na klasę pozostałą, uruchamiając testy.
4. Usuń pustą klasę i uruchom testy.

Klasa bez treści może pełnić funkcję znacznika. Od jej istnienia mogą zależeć sprawdzenia `instanceof`, mapowanie typów w konfiguracji, rejestracja w kontenerze wstrzykiwania zależności czy wartość w kolumnie rozróżniającej typ w bazie danych. Przed usunięciem wyszukuje się pełną nazwę klasy także w plikach tekstowych i w danych.

W bibliotece usuwana klasa pozostaje przez co najmniej jedno wydanie jako przestarzała (`@Deprecated`), żeby klienci mieli czas na przejście.

---

## 5.7. Dziedziczenie a hermetyzacja

Gamma, Helm, Johnson i Vlissides zalecają przedkładanie kompozycji obiektów nad dziedziczenie klas. Uzasadniają to tym, że dziedziczenie odsłania podklasie szczegóły implementacji klasy bazowej, dlatego mówi się, że narusza hermetyzację. Kompozycja korzysta z obiektu wyłącznie przez jego interfejs publiczny.

Joshua Bloch pokazuje skutek na podklasie `HashSet`, która liczy dodane elementy:

```java
public class CountingSet<E> extends HashSet<E> {
    private int addCount;
    @Override public boolean add(E e) { addCount++; return super.add(e); }
    @Override public boolean addAll(Collection<? extends E> c) {
        addCount += c.size();
        return super.addAll(c);       // dziedziczone addAll woła add() dla każdego elementu
    }
}
```

Po `addAll(List.of("a", "b", "c"))` licznik wynosi 6. Poprawność podklasy zależy od tego, czy klasa bazowa wywołuje własne metody, a to szczegół implementacji, który może się zmienić w nowej wersji. Zjawisko to nazywa się kruchością klasy bazowej (fragile base class).

<p class="ref">E. Gamma i in., „Wzorce projektowe”, rozdz. 1; J. Bloch, „Java. Efektywne programowanie”, wyd. 3, Item 18</p>

---

## 5.7. Kompozycja zamiast dziedziczenia (Replace Inheritance with Composition)

Kompozycja zastępuje relację „jest rodzajem” relacją „używa”. Dawna klasa bazowa staje się polem, a nowa klasa udostępnia tylko operacje potrzebne jej klientom i przekazuje je do tego pola (delegowanie).

```java
public final class CountingSet<E> {
    private final Set<E> elements = new HashSet<>();
    private int addCount;
    public boolean add(E e)      { addCount++; return elements.add(e); }
    public boolean contains(E e) { return elements.contains(e); }
    public int addCount()        { return addCount; }
}
```

1. Dodaj pole typu dawnej klasy bazowej, zainicjalizowane nowym obiektem.
2. Dla każdej metody bazowej używanej przez klientów dodaj metodę delegującą do pola, uruchamiając testy po każdej grupie metod.
3. Usuń `extends`, skompiluj kod i uruchom testy.

Klasa, która musi pozostać podtypem, na przykład `Set`, implementuje ten interfejs. Bloch dzieli ją na klasę przekazującą (forwarding class), która tylko deleguje, i dziedziczącą po niej klasę opakowującą (wrapper) z własnym zachowaniem.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2 (Replace Superclass with Delegate, w wyd. 1 Replace Inheritance with Delegation)</p>

---

## 5.7. Skutki zastąpienia dziedziczenia kompozycją

Obiekt przestaje być podtypem dawnej klasy bazowej. Kod, który przekazywał go jako `Set` albo `HashSet`, przestaje się kompilować. W interfejsie publicznym biblioteki jest to zmiana niezgodna wstecz.

Znikają odziedziczone metody, których nie udostępniono jawnie. Metody `equals`, `hashCode` i `toString` pochodzą odtąd z klasy `Object`. Obiekty równe dotąd, gdy zawierały te same elementy, są teraz porównywane według tożsamości, co zmienia działanie zbiorów i map, w których są przechowywane.

Jeżeli klasa bazowa miała metody `synchronized`, jak `Vector` czy `Hashtable`, blokowały one ten sam obiekt, który klienci blokowali w blokach `synchronized (obiekt)`. Po zmianie metody wewnętrznego obiektu blokują jego, a klienci nadal blokują opakowanie, więc ich bloki przestają wykluczać się z operacjami na danych.

Obiekt wewnętrzny nie wie o opakowaniu. Jeżeli przekazuje gdzieś referencję do siebie, na przykład rejestrując się jako słuchacz zdarzeń, wywołania zwrotne trafiają do niego z pominięciem opakowania. Bloch nazywa to problemem SELF. Podobnie metoda zwracająca obiekt wewnętrzny pozwala klientom ominąć opakowanie i jego reguły.

---

## 5.7. Projektowanie klas do dziedziczenia

Bloch formułuje zasadę: projektuj i dokumentuj klasę z myślą o dziedziczeniu albo je zabroń. Klasa przeznaczona do rozszerzania opisuje w dokumentacji, które ze swoich metod nadpisywalnych wywołuje sama i w jakich okolicznościach. Javadoc ma do tego znacznik `@implSpec`. Bez takiego opisu autor podklasy nie wie, czy nadpisanie `add` wpłynie na `addAll`. Klasa taka nie wywołuje też metod nadpisywalnych w konstruktorze.

Klasę, której nie zaprojektowano do dziedziczenia, oznacza się jako `final` albo daje jej wyłącznie konstruktory prywatne lub pakietowe i publiczne metody fabrykujące. Dziedziczenie po klasie z cudzej biblioteki jest szczególnie ryzykowne, bo jej autor może zmienić wewnętrzne wywołania w kolejnej wersji.

Dziedziczenie pozostaje właściwe, gdy podklasa jest rzeczywiście rodzajem klasy bazowej i spełnia jej kontrakt, a klasa bazowa jest zaprojektowana do rozszerzania albo obie klasy rozwija ten sam zespół. Kod wspólny dla klas, które nie są wariantami jednego pojęcia, umieszcza się we współpracowniku, a wspólną rolę opisuje interfejsem.

<p class="ref">J. Bloch, „Java. Efektywne programowanie”, wyd. 3, Item 19</p>

---

## 5. Wywołania metod nadpisywanych w konstruktorze

Obiekt podklasy powstaje w ustalonej kolejności: najpierw wykonuje się konstruktor klasy bazowej, potem inicjalizatory pól i treść konstruktora podklasy. Wiązanie dynamiczne działa od początku, więc metoda nadpisana, wywołana w konstruktorze bazowym, wykona się w wersji podklasy, zanim pola podklasy dostaną wartości.

```java
public abstract class Notification {
    private final String subject;
    protected Notification() { this.subject = buildSubject(); }
    protected abstract String buildSubject();
}
public class OrderShipped extends Notification {
    private final String orderNumber;
    public OrderShipped(String number) { this.orderNumber = number; }
    @Override protected String buildSubject() { return "Zamówienie " + orderNumber + " wysłane"; }
}
```

Każdy temat brzmi „Zamówienie null wysłane”, mimo że pole jest `final`. Błąd pojawia się zwykle po wyodrębnieniu klasy bazowej. Konstruktor wywołuje więc tylko metody prywatne, statyczne lub `final`, a wartości zależne od podklasy oblicza się przy pierwszym użyciu.

<p class="ref">The Java Language Specification, 12.5; J. Bloch, „Java. Efektywne programowanie”, wyd. 3, Item 19</p>

---

## 5. Hierarchie zamknięte (sealed)

Klasa bazowa jest domyślnie otwarta, więc kompilator nie zna pełnej listy jej podtypów. Od Javy 17 klasę lub interfejs można zadeklarować jako `sealed` i wyliczyć dozwolone podtypy w klauzuli `permits`. Każdy z nich jest `final`, `sealed` albo jawnie otwarty (`non-sealed`) i należy do tego samego modułu, a w kodzie bez modułów do tego samego pakietu.

```java
public sealed interface PaymentMethod permits Card, Transfer, Blik { }
public record Card(String number) implements PaymentMethod { }   // tak samo Transfer i Blik

BigDecimal fee(PaymentMethod method) {
    return switch (method) {             // bez default: kompilator sprawdza kompletność
        case Card card         -> CARD_FEE;
        case Transfer transfer -> TRANSFER_FEE;
        case Blik blik         -> BigDecimal.ZERO;
    };
}
```

Wyrażenie `switch` po typach zamkniętej hierarchii (Java 21) musi obsłużyć wszystkie podtypy, więc dodanie podtypu powoduje błędy kompilacji we wszystkich takich wyrażeniach. Gałąź `default` wyłącza tę kontrolę. Zamknięcie istniejącej hierarchii psuje klientów dziedziczących po niej poza listą `permits`. Porównanie z metodami nadpisywanymi omawia punkt 6.15.

---

## 5. Zgodność zmian hierarchii z istniejącymi klientami

Zmiana poprawna dla kodu w repozytorium może zepsuć klientów, których kompilator nie widzi. Zgodność ma kilka warstw:

| Warstwa | Warunek | Przykład naruszenia |
| --- | --- | --- |
| zachowanie | te same wyniki i skutki | inne przeciążenie, przypadkowe nadpisanie |
| źródłowa | kod klienta się kompiluje | usunięcie metody lub typu |
| binarna | wcześniej skompilowany klient działa | zmiana typu parametru, przeniesienie w dół |
| refleksja i adnotacje | framework znajduje klasę i metodę | przeniesienie metody do innej klasy |
| zapisane dane | stare dane dają się odczytać | przeniesienie pola między poziomami |

Kompilacja projektu sprawdza tylko warstwę źródłową. Zgodność binarną bibliotek sprawdzają narzędzia porównujące wersje, na przykład japicmp lub Revapi. Klient skompilowany przed dodaniem podtypu do hierarchii `sealed` nie jest sprawdzany ponownie, a jego wyrażenie `switch` rzuca dla nowego podtypu wyjątek `MatchException`.

<p class="ref">The Java Language Specification, rozdz. 13 (Binary Compatibility)</p>


---

## 5. Metody pomostowe (bridge methods) i refleksja

Parametry typów generycznych są usuwane podczas kompilacji (type erasure): w kodzie bajtowym parametr typu zastępuje jego ograniczenie górne. Gdy klasa implementuje interfejs generyczny z konkretnym typem, jej metoda ma inną sygnaturę niż wymazana metoda interfejsu. Żeby wiązanie dynamiczne działało, kompilator dodaje do klasy syntetyczną metodę pomostową (bridge method), która rzutuje argument i wywołuje właściwą metodę.

```java
interface Rule<T extends Order> { Money apply(T order); }    // po wymazaniu: apply(Order)

class WholesaleRule implements Rule<WholesaleOrder> {
    public Money apply(WholesaleOrder order) { ... }
    // dodana przez kompilator: public Money apply(Order o) { return apply((WholesaleOrder) o); }
}
```

Wyodrębnienie interfejsu generycznego (punkt 5.5) nie zmienia więc kodu klientów, ale zmienia zestaw metod w pliku klasy. Kod, który przegląda metody refleksją (`getDeclaredMethods()`), widzi dwie metody `apply` i może uznać, że reguła obsługuje także `Order`. Metodę pomostową rozpoznaje `Method.isBridge()`, a trwałym rozwiązaniem jest jawny kontrakt, na przykład metoda zwracająca obsługiwany typ.

<p class="ref">The Java Tutorials, „Effects of Type Erasure and Bridge Methods” (Oracle)</p>

---

## 5. Hierarchia klas w zapisanych danych

Serializacja Javy zapisuje pola osobno dla każdej klasy hierarchii, razem z opisem klasy i numerem wersji `serialVersionUID`. Jeżeli numer nie jest zadeklarowany, jest obliczany ze struktury klasy, więc przeniesienie pola go zmienia i odczyt starych danych kończy się wyjątkiem `InvalidClassException`. Jeżeli numer jest zadeklarowany, odczyt się udaje, ale pole przeniesione do klasy bazowej nie występuje w danych tej klasy i otrzymuje wartość domyślną, na przykład `null`, bez zgłoszenia błędu.

Formaty tekstowe zapisują typ obiektu w danych. Jackson przy serializacji polimorficznej (`@JsonTypeInfo`) dodaje do JSON nazwę klasy albo nazwę logiczną typu. Zmiana nazwy lub pakietu klasy unieważnia zapisane komunikaty, jeżeli zapisywana jest pełna nazwa klasy albo nazwa logiczna nie jest ustalona adnotacją `@JsonTypeName`.

JPA odwzorowuje hierarchię encji w tabelach według strategii `SINGLE_TABLE`, `JOINED` lub `TABLE_PER_CLASS`. Wyodrębnienie bazowej encji (klasa `@MappedSuperclass` nie jest encją), przeniesienie pola między poziomami albo spłaszczenie hierarchii zmienia wtedy schemat bazy lub wartości kolumny rozróżniającej typ i wymaga migracji danych (punkt 8.6).

<p class="ref">Java Object Serialization Specification; Jakarta Persistence Specification (dziedziczenie encji)</p>

---

## 5. Dobór techniki do objawu

| Objaw | Technika |
| --- | --- |
| ta sama metoda lub pole w kilku podklasach | 5.1 przeniesienie w górę |
| `UnsupportedOperationException` w podklasie, pole puste w części obiektów | 5.2 przeniesienie w dół |
| dwie klasy o podobnych danych i zachowaniu bez wspólnego typu | 5.3 wyodrębnienie klasy bazowej |
| pole znacznikowe i pola `null` zależne od wariantu | 5.4 wyodrębnienie podklasy |
| klient zależy od dużej klasy, a używa kilku jej metod | 5.5 wyodrębnienie interfejsu |
| podklasa nie różni się niczym od klasy bazowej | 5.6 spłaszczenie hierarchii |
| dziedziczenie wyłącznie dla wspólnego kodu, klasa bazowa spoza zespołu | 5.7 kompozycja |

---

<!-- _class: part -->
# Część 6. Refaktoryzacje do wzorców projektowych

Wprowadzanie i usuwanie wzorców projektowych w istniejącym kodzie małymi, bezpiecznymi krokami

---

## 6. Zakres części

Wzorce projektowe opisano pierwotnie jako rozwiązania stosowane przy projektowaniu nowego kodu. Joshua Kerievsky pokazał, że do tych samych rozwiązań można dojść stopniowo, przekształcając istniejący kod serią refaktoryzacji wtedy, gdy jego struktura zaczyna utrudniać zmiany. Ta część omawia te przekształcenia w szesnastu punktach.

| Problem w kodzie | Punkty |
| --- | --- |
| warunki wybierające zachowanie | 6.1 Strategia, 6.2 polimorfizm, 6.7 Stan, 6.11 Polecenie |
| kategorie zapisane liczbami lub napisami | 6.3 klasa zamiast kodu typu |
| tworzenie obiektów | 6.4 Budowniczy, 6.5 Fabryka, 6.14 Singleton |
| rozszerzanie zachowania i powiadamianie | 6.6 Dekorator, 6.8 Obserwator |
| struktury drzewiaste | 6.9, 6.13 i 6.16 Kompozyt |
| niezgodne interfejsy, powielony algorytm | 6.10 Adapter, 6.12 Metoda szablonowa |
| gromadzenie wyników | 6.15 parametr zbierający, Odwiedzający |

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6. Wzorzec projektowy i jego opis

Wzorzec projektowy (design pattern) to nazwany opis rozwiązania problemu projektowego, który powtarza się w wielu systemach. Pojęcie przeniesiono do informatyki z prac architekta Christophera Alexandra. Erich Gamma, Richard Helm, Ralph Johnson i John Vlissides, nazywani Bandą Czworga (Gang of Four, GoF), opisali 23 wzorce obiektowe i podzielili je na konstrukcyjne (tworzenie obiektów), strukturalne (składanie obiektów w większe całości) i operacyjne (podział zadań i współpraca obiektów).

Opis wzorca w tym katalogu obejmuje cel, problem, uczestników, czyli role klas i obiektów, sposób ich współpracy oraz konsekwencje zastosowania. Konsekwencje są równie ważne jak samo rozwiązanie. Każdy wzorzec dodaje klasy i pośrednie wywołania, a w zamian ułatwia zmiany jednego, określonego rodzaju.

Wzorzec nie jest gotowym fragmentem kodu. Ta sama idea może przyjąć postać hierarchii klas, typu wyliczeniowego albo wyrażenia lambda. Wspólna nazwa pozwala jednak opisać budowę fragmentu systemu jednym słowem, zrozumiałym dla innych programistów.

<p class="ref">E. Gamma, R. Helm, R. Johnson, J. Vlissides, „Wzorce projektowe. Elementy oprogramowania obiektowego wielokrotnego użytku”</p>

---

## 6. Refaktoryzacja do wzorca, w kierunku wzorca i od wzorca

Wzorce można wprowadzać na dwa sposoby. Pierwszy polega na zaprojektowaniu ich z góry, w przewidywaniu przyszłych potrzeb. Kerievsky nazywa skutek takiego podejścia nadmiernym projektowaniem (over-engineering): kod zawiera elastyczność, z której nikt nie korzysta, a każda zmiana musi przejść przez dodatkowe warstwy. Przeciwieństwem jest niedostateczne projektowanie (under-engineering), w którym kod rośnie bez porządkowania, aż kolejne zmiany stają się powolne i ryzykowne.

Drugi sposób to refaktoryzacja. Kod pisze się w najprostszej postaci, a wzorzec wprowadza dopiero wtedy, gdy pojawi się problem, który ten wzorzec rozwiązuje. Kerievsky rozróżnia refaktoryzację do wzorca (to a pattern), kończącą się pełną postacią wzorca, oraz refaktoryzację w kierunku wzorca (towards a pattern), która zatrzymuje się wcześniej, jeśli częściowa zmiana wystarcza.

Trzecim kierunkiem jest refaktoryzacja od wzorca (away from a pattern), czyli usunięcie wzorca, który przestał się opłacać. Przykładem jest usunięcie Singletona (punkt 6.14).

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6. Rodzaj zmienności a wybór wzorca

Ta sama instrukcja `switch` może sygnalizować różne problemy, a każdy z nich prowadzi do innego wzorca. Przed wyborem wzorca trzeba więc ustalić, co się zmienia, kto wybiera wariant i w którym momencie.

| Co się zmienia | Kto i kiedy wybiera wariant | Wzorzec |
| --- | --- | --- |
| algorytm obliczenia | klient lub konfiguracja, zwykle raz | Strategia (6.1) |
| zachowanie zależne od rodzaju obiektu | kod tworzący obiekt, raz na stałe | polimorfizm (6.2) |
| zachowanie zależne od etapu życia obiektu | sam obiekt, wiele razy | Stan (6.7) |
| zestaw dodatków wokół podstawowej operacji | kod składający obiekty, przy tworzeniu | Dekorator (6.6) |
| operacja wskazana nazwą w żądaniu | nadawca żądania, przy każdym żądaniu | Polecenie (6.11) |
| klasa tworzonego obiektu | fabryka, przy każdym tworzeniu | Fabryka (6.5) |

Drugą informacją jest to, czy zbiór wariantów jest zamknięty i znany w całości, czy otwarty, z nowymi wariantami dodawanymi z czasem. Dla małego, zamkniętego zbioru zwykle wystarcza prosty warunek.

---

## 6. Przebieg refaktoryzacji do wzorca

Refaktoryzacja do wzorca składa się z wielu prostszych refaktoryzacji, takich jak wyodrębnienie metody, przeniesienie metody czy wyodrębnienie interfejsu (części 4 i 5). Każdy krok zachowuje działanie programu i kończy się uruchomieniem testów, więc pracę można przerwać po dowolnym kroku i zostawić kod w stanie działającym.

1. Opisz testami obecne zachowanie, łącznie z przypadkami brzegowymi, wartościami nieznanymi i zgłaszanymi błędami (testy charakteryzujące, punkt 2.7).
2. Wprowadź najmniejszy element wzorca, na przykład interfejs, którego pierwsza implementacja wywołuje dotychczasowy kod.
3. Przenoś warianty pojedynczo i uruchamiaj testy po każdym przeniesieniu.
4. Usuń stary kod, gdy nie korzysta z niego już żaden klient.

Wprowadzenie wzorca łatwo połączyć niechcący ze zmianą zachowania, na przykład z innym momentem wyboru wariantu, inną kolejnością skutków ubocznych albo innym rodzajem zgłaszanego błędu. Takie zmiany wykonuje się osobno, z testem opisującym nowe zachowanie.

---

## 6.1. Warunek wybierający algorytm

```java
BigDecimal shippingCost(Order order, String method) {
    if (method.equals("COURIER")) {
        return COURIER_FEE;
    } else if (method.equals("PARCEL_LOCKER")) {
        return order.total().compareTo(FREE_LIMIT) >= 0 ? BigDecimal.ZERO : LOCKER_FEE;
    } else if (method.equals("PICKUP")) {
        return BigDecimal.ZERO;
    }
    throw new IllegalArgumentException("unknown method: " + method);
}
```

Metoda wybiera jeden z kilku sposobów obliczenia kosztu dostawy na podstawie wartości przekazanej z zewnątrz. Kerievsky nazywa ten objaw złożonością warunkową (Conditional Complexity). Każdy nowy sposób dostawy wymaga edycji tej samej metody, a test jednego wariantu przechodzi przez warunki wcześniejszych gałęzi. Gdy warianty mają własne dane, na przykład progi i stawki, klasa gromadzi pola, z których każdy wariant używa tylko części.

---

## 6.1. Wzorzec Strategia

Strategia (Strategy) to wzorzec operacyjny, który zamyka każdy wariant algorytmu w osobnym obiekcie o wspólnym interfejsie. Kontekst (Context) to klasa, która potrzebuje wyniku algorytmu i przechowuje referencję do strategii. Strategia to interfejs algorytmu, a strategie konkretne (Concrete Strategy) są jego implementacjami.

```java
interface ShippingPolicy { BigDecimal cost(Order order); }

final class Checkout {
    private final ShippingPolicy shipping;                  // wariant przekazany z zewnątrz
    Checkout(ShippingPolicy shipping) { this.shipping = shipping; }
    BigDecimal total(Order order) { return order.total().add(shipping.cost(order)); }
}
record ParcelLockerShipping(BigDecimal freeLimit, BigDecimal fee) implements ShippingPolicy {
    public BigDecimal cost(Order order) {                    // strategia konkretna
        return order.total().compareTo(freeLimit) >= 0 ? BigDecimal.ZERO : fee;
    }
}
```

Kontekst nie wie, która implementacja wykona wywołanie. Wybór wariantu przenosi się do kodu, który tworzy kontekst. Nowy wariant to nowa klasa bez zmian w kontekście, zgodnie z zasadą otwarte-zamknięte (punkt 3.2). Interfejs z jedną metodą można w Javie implementować wyrażeniem lambda.

<p class="ref">E. Gamma i in., „Wzorce projektowe” (Strategy)</p>

---

## 6.1. Zastąpienie logiki warunkowej Strategią (Replace Conditional Logic with Strategy)

1. Utwórz klasę strategii i przenieś do niej metodę z warunkiem (Move Method, punkt 4.5). Metoda kontekstu deleguje do strategii.
2. Ustal, jak strategia otrzyma dane: jako parametry albo przez referencję do kontekstu.
3. Pozwól klientom przekazać strategię przez konstruktor kontekstu. Dotychczasowa strategia zostaje wartością domyślną.
4. Zastąp warunek w strategii polimorfizmem (punkt 6.2): każda gałąź staje się strategią konkretną.
5. Umieść wybór strategii w jednym miejscu.

```java
static ShippingPolicy forMethod(String method) {
    return switch (method) {
        case "COURIER" -> order -> COURIER_FEE;
        case "PARCEL_LOCKER" -> new ParcelLockerShipping(FREE_LIMIT, LOCKER_FEE);
        case "PICKUP" -> order -> BigDecimal.ZERO;
        default -> throw new IllegalArgumentException("unknown method: " + method);
    };
}
```

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.1. Dane strategii, moment wyboru i koszty wzorca

Strategia potrzebuje danych kontekstu. Przekazanie ich jako parametrów zachowuje niezależność strategii od kontekstu, ale przy wielu danych wydłuża sygnaturę. Przekazanie całego kontekstu skraca sygnaturę, lecz wiąże strategię z jego interfejsem i często wymaga udostępnienia danych, których inni klienci nie powinni widzieć.

Strategia bez pól albo z polami niezmiennymi może być współdzielona przez wiele kontekstów i wątków. Strategia, której pola zmieniają się w trakcie obliczeń, musi być tworzona osobno dla każdego użycia.

Przeniesienie wyboru do konstruktora zmienia moment decyzji. Nieznana nazwa wariantu powodowała dotąd błąd przy wywołaniu metody, a po zmianie powoduje go przy tworzeniu obiektu. Wariant wybrany w konstruktorze obowiązuje też przez cały czas życia kontekstu. Jeżeli któreś z tych następstw jest niepożądane, wybór pozostaje w metodzie.

Wzorzec dodaje interfejs i klasy. Dla dwóch stabilnych wariantów użytych w jednym miejscu czytelna instrukcja `switch` jest tańsza w utrzymaniu.

---

## 6.2. Ten sam warunek w wielu metodach

```java
BigDecimal monthlyFee(Account account) {
    return switch (account.type()) {
        case STANDARD -> STANDARD_FEE;
        case PREMIUM -> BigDecimal.ZERO;
        case BUSINESS -> USER_FEE.multiply(BigDecimal.valueOf(account.users()));
    };
}
BigDecimal interestRate(Account account) {
    return switch (account.type()) { ... };              // te same przypadki, inna reguła
}
```

Fowler opisuje ten objaw jako powtarzane instrukcje `switch` (Repeated Switches). Pole `type` określa rodzaj konta, który nie zmienia się przez całe jego życie, a od rodzaju zależy kilka reguł. Każda z nich sprawdza ten sam warunek. Dodanie rodzaju konta wymaga odnalezienia i zmiany wszystkich takich miejsc. Kompilator wskaże brakujący przypadek tylko w wyrażeniu `switch` bez gałęzi `default`, a łańcuch `if` przepuści nowy rodzaj bez ostrzeżenia.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2</p>

---

## 6.2. Polimorfizm zamiast instrukcji warunkowej (Replace Conditional with Polymorphism)

Polimorfizm to możliwość wywołania tej samej metody na obiektach różnych klas, przy czym wykonana implementacja zależy od klasy obiektu. Maszyna wirtualna wybiera ją w czasie działania (wiązanie dynamiczne, dynamic dispatch), więc warunek wykonuje mechanizm języka.

```java
sealed interface Account permits Standard, Premium, Business {
    BigDecimal monthlyFee();
    BigDecimal interestRate();
}
record Business(String id, int users) implements Account {
    public BigDecimal monthlyFee() { return USER_FEE.multiply(BigDecimal.valueOf(users)); }
    public BigDecimal interestRate() { return BUSINESS_RATE; }
}
// Standard i Premium: analogiczne rekordy z własnymi regułami
```

1. Utwórz hierarchię typów odpowiadającą rodzajom i jedną metodę tworzącą obiekty.
2. Przenieś metodę z warunkiem do typu bazowego.
3. Dla każdej gałęzi dodaj implementację w klasie rodzaju i usuń gałąź. Uruchom testy.
4. Gdy warunek jest pusty, metoda typu bazowego staje się abstrakcyjna.

<p class="ref">M. Fowler, „Refaktoryzacja”</p>

---

## 6.2. Miejsce tworzenia obiektów i granice polimorfizmu

Po refaktoryzacji wiedza o rodzajach pozostaje w jednym miejscu: tam, gdzie obiekty powstają. Robert Martin uznaje jedną instrukcję `switch` za dopuszczalną, jeśli służy do utworzenia obiektów polimorficznych i jest ukryta przed resztą systemu. Takim miejscem jest zwykle fabryka (punkt 6.5) albo kod odczytujący obiekty z bazy danych. Trzeba odnaleźć wszystkie miejsca tworzenia, także niewidoczne dla kompilatora, na przykład deserializację z formatu JSON.

Refaktoryzacja jest właściwa, gdy rodzaj obiektu jest trwały. Jeśli konto może przejść z rodzaju standardowego na premium, obiekt musiałby zmienić klasę, czego Java nie umożliwia. Rodzaj zmieniający się w czasie prowadzi do wzorca Stan (punkt 6.7), a algorytm wybierany przez klienta do Strategii (punkt 6.1).

Metody polimorficzne ułatwiają dodawanie nowych rodzajów, ale każda nowa operacja wymaga zmian we wszystkich klasach hierarchii. Gdy częściej dochodzą operacje niż rodzaje, korzystniejszy jest układ odwrotny, opisany w punkcie 6.15.

<p class="ref">R. C. Martin, „Czysty kod”</p>

---

## 6.3. Kod typu i obsesja typów prostych

Kod typu (type code) to wartość typu prostego, zwykle liczba lub napis, której dopuszczalne wartości oznaczają kategorie z dziedziny, na przykład status zamówienia zapisany jako `1`, `2` lub `3`. Jest to szczególny przypadek obsesji typów prostych (punkt 7.6).

```java
public static final int NEW = 1, PAID = 2, SHIPPED = 3;
void setStatus(int status) { this.status = status; }      // przyjmie także 42 i -1

String label(int status) {
    return switch (status) { case 1 -> "Nowe"; case 2 -> "Opłacone"; default -> "Wysłane"; };
}
```

Kompilator nie odróżnia statusu od innej liczby, więc metoda przyjmie wartość spoza zbioru, a zamiana miejscami dwóch argumentów typu `int` nie spowoduje błędu kompilacji. Wiedza o kodach, ich nazwach i regułach jest rozproszona po metodach, które je sprawdzają. W przykładzie każda nieznana wartość zostaje opisana jako „Wysłane”.

---

## 6.3. Klasa zamiast kodu typu (Replace Type Code with Class)

Refaktoryzacja zastępuje kod typu własnym typem, którego wartościami są wyłącznie dopuszczalne kategorie. Dla zamkniętego zbioru wartości jest nim w Javie typ wyliczeniowy (`enum`).

```java
public enum OrderStatus {
    NEW(1, "Nowe"), PAID(2, "Opłacone"), SHIPPED(3, "Wysłane");
    private final int code; private final String label;
    OrderStatus(int code, String label) { this.code = code; this.label = label; }
    public String label() { return label; }
    public static OrderStatus fromCode(int code) {
        return Arrays.stream(values()).filter(s -> s.code == code).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("unknown status: " + code));
    }
}
```

1. Utwórz typ, którego wartości odpowiadają kodom i przechowują ich dotychczasowe numery.
2. Zmień typ pola, a liczby tłumacz na wartości typu na granicy klasy.
3. Przełączaj klientów pojedynczo na nowy typ.
4. Przenieś do typu reguły zależne wyłącznie od kodu, na przykład etykietę.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 1; J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.3. Trwały zapis kodu i odmiany tej refaktoryzacji

Wartość typu wyliczeniowego zapisuje się w bazie danych i komunikatach przez jawnie nadany, stały kod, jak pole `code` w przykładzie. Metoda `ordinal()` zwraca pozycję wartości w deklaracji, więc dodanie wartości w środku listy zmienia znaczenie zapisanych danych. Metoda `name()` wiąże format danych z nazwą w kodzie, przez co zmiana nazwy staje się migracją danych.

Kod tłumaczy się na typ raz, przy odczycie danych z zewnątrz. Nowy typ może zmienić zachowanie dla błędnych danych: wartość, którą stary kod opisywał jako „Wysłane”, teraz powoduje wyjątek. Taka zmiana wymaga osobnej decyzji i testu.

Typ wyliczeniowy wystarcza, gdy zbiór wartości jest znany w czasie kompilacji. Gdy wartości pochodzą z konfiguracji albo bazy danych, stosuje się zwykłą klasę z kontrolowanym tworzeniem instancji. Jeżeli od kodu typu zależy zachowanie, a nie tylko dane, Fowler opisuje dalsze kroki: zastąpienie kodu typu podklasami (punkt 6.2) albo Stanem lub Strategią (punkty 6.7 i 6.1).

---

## 6.4. Ręczna budowa struktury złożonej

Struktura złożona to obiekt zbudowany z wielu powiązanych obiektów, często w postaci drzewa, na przykład dokument XML z zamówieniem i jego pozycjami. Gdy klient składa ją bezpośrednio z konstruktorów i wywołań `add`, musi znać klasy węzłów, kolejność łączenia i reguły poprawności.

```java
TagNode order = new TagNode("order");
order.addAttribute("id", "1001");
TagNode items = new TagNode("items");
order.add(items);
TagNode item = new TagNode("item");
item.addAttribute("sku", "A-17");
items.add(item);
```

Kod nie oddaje kształtu struktury: wszystkie instrukcje są na jednym poziomie wcięcia, a powiązania trzeba odtwarzać z nazw zmiennych. Pominięcie jednego wywołania `add` daje poprawny kod, który tworzy niekompletne drzewo. Ten sam ciąg instrukcji powtarza się wszędzie, gdzie powstaje podobna struktura.

---

## 6.4. Wzorzec Budowniczy

Budowniczy (Builder) to wzorzec konstrukcyjny, który oddziela proces budowy złożonego obiektu od jego wewnętrznej reprezentacji. Gamma i współautorzy opisują cztery role. Budowniczy deklaruje operacje tworzenia części produktu. Budowniczy konkretny (Concrete Builder) implementuje je dla określonej reprezentacji i przechowuje budowany produkt. Kierujący (Director) wywołuje operacje budowniczego w odpowiedniej kolejności. Produkt (Product) jest wynikiem, pobieranym po zakończeniu budowy.

Spotykane dziś odmiany są prostsze. Joshua Bloch opisuje budowniczego dla klasy o wielu parametrach, z których część jest opcjonalna: zamiast konstruktora z długą listą argumentów klient ustawia wartości nazwanymi metodami i na końcu wywołuje `build()`. Kerievsky stosuje budowniczego do ukrycia budowy Kompozytu, czyli struktury drzewiastej (punkt 6.9).

Mechanizm jest w każdej odmianie ten sam. Budowniczy przechowuje stan częściowo zbudowanego obiektu i pilnuje reguł budowy, a klient opisuje tylko, z jakich części ma się składać wynik.

<p class="ref">E. Gamma i in., „Wzorce projektowe” (Builder); J. Bloch, „Java. Efektywne programowanie”</p>

---

## 6.4. Hermetyzacja Kompozytu Budowniczym (Encapsulate Composite with Builder)

```java
String xml = new TagBuilder("order")
        .addAttribute("id", "1001")
        .addChild("items")
            .addChild("item").addAttribute("sku", "A-17")
            .addSibling("item").addAttribute("sku", "B-02")
        .toXml();
```

Budowniczy pamięta bieżący węzeł. Metoda `addChild` dodaje do niego węzeł podrzędny, a `addSibling` węzeł na tym samym poziomie. Obie czynią nowy węzeł bieżącym, więc `addAttribute` dotyczy ostatnio dodanego węzła. Klient nie tworzy węzłów i nie łączy ich samodzielnie, a wcięcia w jego kodzie mogą odzwierciedlać poziomy drzewa.

1. Utwórz budowniczego, który tworzy węzeł główny i zwraca wynik.
2. Dodawaj kolejne operacje budowniczego, każdą sprawdzając testem porównującym wynik ze starym sposobem budowy.
3. Przełączaj klientów na budowniczego pojedynczo.
4. Ogranicz widoczność konstruktorów węzłów, jeśli nie korzystają z nich inni klienci.

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.4. Moment sprawdzania danych i koszty Budowniczego

Budowniczy może sprawdzać dane w każdym kroku albo dopiero w metodzie kończącej budowę. Sprawdzanie w kroku zgłasza błąd najwcześniej, w miejscu, w którym klient go popełnił. Sprawdzanie na końcu widzi całość i może kontrolować reguły dotyczące wielu części, na przykład unikalność numerów pozycji. Od tego wyboru zależy, kiedy i gdzie klient otrzyma wyjątek, więc jest on częścią kontraktu. Dodanie reguły, której stary kod nie sprawdzał, zmienia zachowanie dla błędnych danych.

Budowniczy jest zwykle jednorazowy. Po wywołaniu metody kończącej nie powinien pozwalać na dalsze zmiany, a zwrócony produkt nie może współdzielić z nim kolekcji, ponieważ kolejne wywołania budowniczego zmieniałyby gotowy obiekt.

Wzorzec nie jest potrzebny dla obiektu o kilku wymaganych polach. Konstruktor albo rekord jest wtedy krótszy, a kompilator sprawdza, czy podano wszystkie wartości. Budowniczy z metodami ustawiającymi takiej gwarancji nie daje.

---

## 6.5. Metody tworzące i Fabryka

Konstruktor w Javie ma nazwę klasy, więc kilka konstruktorów różniących się tylko listą parametrów nie mówi, czym różnią się tworzone obiekty. Kerievsky opisuje metodę tworzącą (Creation Method): metodę statyczną lub zwykłą, która zwraca nowy obiekt i ma nazwę opisującą jego rodzaj, na przykład `Discount.percentage(10)` zamiast `new Discount(10, true)`. Odpowiadająca jej refaktoryzacja to zastąpienie konstruktorów metodami tworzącymi (Replace Constructors with Creation Methods).

Fabryka (Factory) w ujęciu Kerievsky’ego to klasa, której zadaniem jest tworzenie obiektów, zwykle za pomocą kilku metod tworzących. Różni się od dwóch wzorców Bandy Czworga. Metoda wytwórcza (Factory Method) to metoda, którą podklasy nadpisują, żeby zdecydować o klasie tworzonego obiektu. Fabryka abstrakcyjna (Abstract Factory) to interfejs tworzący rodzinę powiązanych obiektów, z osobną implementacją dla każdej rodziny.

Wszystkie te rozwiązania przenoszą wiedzę o tworzeniu obiektów do miejsca przeznaczonego tylko do tego celu. Kod korzystający z obiektów przestaje zależeć od ich klas konkretnych.

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”; E. Gamma i in., „Wzorce projektowe”</p>

---

## 6.5. Ukrycie klas za Fabryką (Encapsulate Classes with Factory)

Kerievsky nazywa nieprzyzwoitym ujawnieniem (Indecent Exposure) udostępnianie klientom klas lub metod, których nie powinni widzieć. Częsta postać: klienci tworzą obiekty klas konkretnych, choć mogliby korzystać tylko z ich wspólnego interfejsu, więc każdy zna wszystkie klasy i regułę wyboru.

```java
public final class Discounts {                               // jedyny publiczny punkt tworzenia
    public static Discount forCustomer(Customer customer) {
        return customer.orders() >= 10
                ? new LoyaltyDiscount(customer.orders())
                : new NoDiscount();
    }
}
record LoyaltyDiscount(int orders) implements Discount { ... }   // widoczna tylko w pakiecie
record NoDiscount() implements Discount { ... }
```

1. Dodaj do fabryki metodę tworzącą dla pierwszej klasy i przełącz na nią klientów.
2. Powtórz dla pozostałych klas, przenosząc regułę wyboru do fabryki.
3. Ogranicz widoczność klas konkretnych do pakietu, gdy nie używa ich nikt spoza pakietu.

Nowy wariant zmienia odtąd tylko pakiet z fabryką.

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.5. Przeniesienie wiedzy o tworzeniu do Fabryki (Move Creation Knowledge to Factory)

Kerievsky nazywa rozproszeniem rozwiązania (Solution Sprawl) sytuację, w której kod realizujący jedno zadanie jest rozrzucony po wielu klasach. Często dotyczy to tworzenia obiektów: numer faktury nadaje jedna klasa, termin płatności wylicza druga, a stawkę podatku dobiera trzecia.

```java
public final class InvoiceFactory {
    private final InvoiceNumbers numbers;
    private final Clock clock;
    public InvoiceFactory(InvoiceNumbers numbers, Clock clock) { this.numbers = numbers; this.clock = clock; }
    public Invoice create(Order order) {
        String number = numbers.next();                      // kolejność skutków bez zmian
        LocalDate issued = LocalDate.now(clock);
        return new Invoice(number, issued, issued.plusDays(14), taxFor(order), order.lines());
    }
    private BigDecimal taxFor(Order order) { ... }           // dobór stawki podatku
}
```

Klasa, która dotąd tworzyła fakturę, otrzymuje fabrykę przez konstruktor i zachowuje tylko swoją właściwą odpowiedzialność, na przykład decyzję, kiedy faktura może zostać wystawiona. Kod tworzący przenosi się najpierw do metody (punkt 4.1), a potem do nowej klasy (punkt 4.6).

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.5. Granice stosowania Fabryki

Kolejność skutków przy tworzeniu należy do zachowania. Jeżeli stary kod pobierał kolejny numer faktury przed sprawdzeniem danych, przy błędnych danych numer przepadał. Fabryka zachowuje tę kolejność, a jej zmiana jest osobną decyzją.

Przed ograniczeniem widoczności konstruktorów trzeba odnaleźć miejsca tworzenia, których kompilator nie wskaże: refleksję, kontenery wstrzykiwania zależności, biblioteki mapujące rekordy bazy danych i deserializację. W bibliotece używanej przez zewnętrznych klientów konstruktory pozostają przez okres przejściowy, oznaczone jako przestarzałe.

Fabryka jest zwykłą zależnością przekazywaną przez konstruktor. Jeśli zaczyna udostępniać dowolne obiekty po nazwie, staje się lokalizatorem usług (Service Locator), który ukrywa zależności klas. Fabryka różni się też od korzenia kompozycji (composition root), czyli miejsca, w którym aplikacja przy starcie raz składa wszystkie obiekty. Fabryka tworzy obiekty na żądanie, w trakcie działania programu.

Fabryka, która wywołuje jeden konstruktor bez żadnej reguły, jest zbędną warstwą i można ją usunąć przez wklejenie klasy (Inline Class, punkt 4.6).

---

## 6.6. Dodatki zapisane flagami w klasie podstawowej

```java
BigDecimal price() {
    BigDecimal price = basePrice;
    if (giftWrap) price = price.add(GIFT_WRAP_FEE);
    if (insured) price = price.add(price.multiply(INSURANCE_RATE));
    if (express) price = price.add(EXPRESS_FEE);
    return price;
}
String description() {
    return name + (giftWrap ? " + pakowanie" : "") + (insured ? " + ubezpieczenie" : "") + ...;
}
```

Dodatek (embellishment) to opcjonalne zachowanie, które uzupełnia podstawową operację klasy, ale nie należy do jej istoty. Gdy dodatki są zapisane jako flagi, klasa podstawowa rośnie z każdym nowym dodatkiem, a te same warunki powtarzają się w kilku metodach. Utworzenie podklasy dla każdej kombinacji dodatków prowadzi z kolei do eksplozji liczby klas: trzy niezależne dodatki dają osiem kombinacji.

---

## 6.6. Wzorzec Dekorator

Dekorator (Decorator) to wzorzec strukturalny, który dodaje obiektowi zachowanie przez opakowanie go innym obiektem o tym samym interfejsie. Komponent (Component) to wspólny interfejs, a komponent konkretny (Concrete Component) wykonuje podstawową operację. Dekorator przechowuje referencję do opakowanego komponentu, przekazuje mu wywołania i dodaje własne zachowanie przed nimi albo po nich.

```java
interface Item { BigDecimal price(); String description(); }

record Insured(Item inner) implements Item {
    public BigDecimal price() {
        BigDecimal base = inner.price();
        return base.add(base.multiply(INSURANCE_RATE));
    }
    public String description() { return inner.description() + " + ubezpieczenie"; }
}
```

Klient nie odróżnia dekoratora od komponentu, więc dekoratory można zagnieżdżać w dowolnej liczbie i kolejności, na przykład `new Insured(new GiftWrapped(product))`. Tak działa `BufferedInputStream` w bibliotece Javy, który opakowuje dowolny `InputStream`.

<p class="ref">E. Gamma i in., „Wzorce projektowe” (Decorator)</p>

---

## 6.6. Przeniesienie dodatków do Dekoratora (Move Embellishment to Decorator)

1. Ustal interfejs wspólny dla klasy podstawowej i dekoratorów. Jeśli go nie ma, wyodrębnij go (Extract Interface, punkt 5.5), ograniczając do metod, na które wpływają dodatki.
2. Utwórz dekorator dla jednego dodatku, przenosząc do niego kod z gałęzi warunku.
3. Tam, gdzie ustawiano flagę, opakuj obiekt dekoratorem. Usuń flagę i warunek z klasy podstawowej. Uruchom testy.
4. Powtórz dla kolejnych dodatków.
5. Umieść składanie dekoratorów w jednym miejscu, na przykład w fabryce (punkt 6.5).

```java
Item item = product;
if (order.giftWrap()) item = new GiftWrapped(item);          // kolejność jak w starym kodzie
if (order.insured()) item = new Insured(item);
if (order.express()) item = new Express(item);
```

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.6. Kolejność warstw, tożsamość i koszty Dekoratora

Kolejność opakowania należy do zachowania. W przykładzie ubezpieczenie jest naliczane procentowo od ceny, która zawiera już opłatę za pakowanie. Zamiana kolejności dekoratorów zmienia wynik, dlatego cały łańcuch składa się w jednym miejscu i obejmuje testem.

Dekorator jest innym obiektem niż opakowany komponent. Porównanie referencji, `equals`, `getClass()` i `instanceof` dają inne wyniki niż przed zmianą. Kod, który sprawdzał klasę obiektu, żeby ustalić, czy ma on dany dodatek, wymaga osobnej metody w interfejsie.

Długi łańcuch dekoratorów utrudnia śledzenie wywołań w debugerze, a dekorator, który przechwytuje wyjątek komponentu i zgłasza własny, może ukryć pierwotną przyczynę błędu. Autorzy katalogu GoF ujmują różnicę między Dekoratorem a Strategią jako różnicę między zmianą powłoki obiektu a zmianą jego wnętrza. Dekorator otacza niezmienioną operację, a Strategia wymienia jej algorytm. Dodatek, który musi ingerować w środek algorytmu, nie nadaje się na dekorator.

---

## 6.7. Warunki zależne od stanu obiektu

```java
public void cancel() {
    if (status == Status.NEW) {
        status = Status.CANCELLED;
    } else if (status == Status.PAID) {
        payments.refund(id);
        status = Status.CANCELLED;
    } else {
        throw new IllegalStateException("cannot cancel order in state " + status);
    }
}
```

Zamówienie przechodzi przez kolejne etapy: nowe, opłacone, wysłane, anulowane. Każda operacja (`pay`, `ship`, `cancel`) sprawdza bieżący etap, wykonuje działanie dla niego właściwe i ustawia następny. Reguły przejść są rozproszone po wszystkich metodach klasy, więc ustalenie, co wolno zrobić z opłaconym zamówieniem, wymaga przeczytania całej klasy. Dodanie nowego etapu wymaga zmiany każdej operacji.

---

## 6.7. Wzorzec Stan i tabela przejść

Stan (State) to wzorzec operacyjny, w którym obiekt zmienia zachowanie wraz ze zmianą stanu wewnętrznego. Kontekst (Context) przechowuje referencję do bieżącego stanu i przekazuje mu wywołania. Interfejs stanu deklaruje operacje zależne od stanu. Każdy stan konkretny (Concrete State) to osobna klasa, która implementuje operacje tak, jak mają działać w tym stanie. Przejście polega na podmianie referencji.

Zachowanie obiektu opisuje tabela przejść, spisywana w teście przed refaktoryzacją:

| Stan / operacja | `pay` | `ship` | `cancel` |
| --- | --- | --- | --- |
| nowe | obciążenie, opłacone | błąd | anulowane |
| opłacone | błąd | wysłane | zwrot, anulowane |
| wysłane, anulowane | błąd | błąd | błąd |

<p class="ref">E. Gamma i in., „Wzorce projektowe” (State)</p>

---

## 6.7. Zastąpienie warunków zmieniających stan wzorcem Stan (Replace State-Altering Conditionals with State)

```java
enum OrderState {
    NEW { OrderState pay(Order o) { o.charge(); return PAID; }
          OrderState cancel(Order o) { return CANCELLED; } },
    PAID { OrderState ship(Order o) { return SHIPPED; }
           OrderState cancel(Order o) { o.refund(); return CANCELLED; } },
    SHIPPED, CANCELLED;
    OrderState pay(Order o) { throw invalid("pay"); }           // domyślnie operacja niedozwolona
    OrderState ship(Order o) { throw invalid("ship"); }
    OrderState cancel(Order o) { throw invalid("cancel"); }
    IllegalStateException invalid(String op) {                   // komunikat jak w starym kodzie
        return new IllegalStateException("cannot " + op + " order in state " + this); }
}
```

1. Zastąp pole statusu typem (punkt 6.3), jeśli jest kodem liczbowym.
2. Dla każdego stanu utwórz klasę lub wartość. Domyślna implementacja operacji zgłasza błąd, bo pusta metoda zmieniłaby zachowanie.
3. Przenoś operacje pojedynczo: gałąź dla danego stanu trafia do klasy tego stanu, a metoda kontekstu tylko deleguje i zapisuje zwrócony stan, na przykład `state = state.cancel(this);`.

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.7. Stan a Strategia

Oba wzorce mają tę samą budowę: obiekt przekazuje pracę innemu obiektowi przez wspólny interfejs. Różnią się tym, kto wybiera ten obiekt i jak często wybór się zmienia.

| | Strategia | Stan |
| --- | --- | --- |
| kto wybiera wariant | klient lub konfiguracja | sam obiekt, w wyniku swoich operacji |
| jak często | zwykle raz, przy tworzeniu | wielokrotnie w ciągu życia obiektu |
| czy warianty się znają | nie | tak, stan wskazuje następny stan |
| przykład | sposób liczenia kosztu dostawy | etapy realizacji zamówienia |

Kolejność skutków przy przejściu należy do zachowania. Jeżeli obciążenie karty zgłosi wyjątek przed zmianą stanu, zamówienie pozostaje nowe. Odwrócenie tej kolejności zostawiłoby zamówienie opłacone bez płatności. Dla dwóch stanów i jednej operacji zwykły warunek jest czytelniejszy niż osobne klasy.

---

## 6.8. Powiadomienia zapisane na sztywno

```java
public void complete(Order order) {
    order.markCompleted();
    repository.save(order);
    mailer.send(order.customerEmail(), "Zamówienie " + order.id() + " zrealizowane");
    warehouse.release(order.reservationId());
    loyalty.addPoints(order.customerId(), order.total());
}
```

Metoda kończąca realizację zamówienia sama powiadamia wszystkie zainteresowane części systemu. Klasa zależy przez to od modułów poczty, magazynu i programu lojalnościowego, choć żaden z nich nie należy do jej odpowiedzialności. Każdy nowy odbiorca wymaga zmiany tej klasy, a test realizacji zamówienia musi dostarczyć obiekty zastępcze dla wszystkich odbiorców. Kerievsky nazywa takie powiadomienia zapisanymi na sztywno (hard-coded notifications).

---

## 6.8. Wzorzec Obserwator

Obserwator (Observer) to wzorzec operacyjny, który definiuje zależność jeden do wielu: gdy jeden obiekt zmienia stan, wszystkie zależne od niego obiekty są o tym powiadamiane. Podmiot (Subject) przechowuje listę zarejestrowanych obserwatorów i po zdarzeniu wywołuje na każdym z nich metodę powiadamiającą. Obserwator to interfejs z tą metodą, a obserwatorzy konkretni reagują na zdarzenie.

Podmiot zna tylko interfejs obserwatora, który sam definiuje. Kierunek zależności jest odwrócony: moduły poczty i magazynu zależą od interfejsu zdefiniowanego przez moduł zamówień, a moduł zamówień nie zależy od nich (punkt 3.2). O tym, kto słucha, decyduje kod składający aplikację.

Gamma i współautorzy opisują dwa modele przekazywania danych. W modelu wypychania (push) podmiot przekazuje w powiadomieniu wszystkie dane o zdarzeniu. W modelu pobierania (pull) przekazuje tylko informację o zmianie, a obserwator sam odczytuje dane z podmiotu. Model wypychania z niezmiennym obiektem zdarzenia, na przykład rekordem, łatwiej testować i bezpieczniej przekazywać między wątkami.

<p class="ref">E. Gamma i in., „Wzorce projektowe” (Observer)</p>

---

## 6.8. Zastąpienie powiadomień zapisanych na sztywno Obserwatorem (Replace Hard-Coded Notifications with Observer)

```java
public record OrderCompleted(String orderId, String customerId, String customerEmail,
                             String reservationId, BigDecimal total) { }
public interface OrderListener { void onCompleted(OrderCompleted event); }

public void complete(Order order) {
    order.markCompleted();
    repository.save(order);
    var event = new OrderCompleted(order.id(), order.customerId(), order.customerEmail(),
                                   order.reservationId(), order.total());
    listeners.forEach(listener -> listener.onCompleted(event));   // lista z konstruktora
}
```

1. Zdefiniuj interfejs obserwatora i obiekt zdarzenia.
2. Dla pierwszego odbiorcy utwórz obserwatora, który wykonuje dotychczasowe wywołanie. Zarejestruj go w miejscu składania aplikacji i usuń wywołanie z podmiotu.
3. Powtórz dla kolejnych odbiorców, rejestrując ich w dotychczasowej kolejności.
4. Usuń z podmiotu pola i importy, które służyły tylko powiadomieniom.

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.8. Kolejność, błędy i czas życia obserwatorów

Proste wywołania na liście obserwatorów zachowują dotychczasową semantykę: odbiorcy działają w kolejności rejestracji, w tym samym wątku i przed powrotem z metody. Wyjątek zgłoszony przez jednego obserwatora przerywa powiadamianie następnych, tak jak wcześniej przerywał kolejne wywołania. Kontynuowanie po błędzie, powiadamianie asynchroniczne albo wysyłanie powiadomień dopiero po zatwierdzeniu transakcji to zmiany zachowania, które wprowadza się osobno.

Podmiot przechowuje referencje do obserwatorów, więc obserwator, którego nikt nie wyrejestruje, pozostaje w pamięci tak długo jak podmiot. Zjawisko to nazywa się problemem zapomnianego słuchacza (lapsed listener). Metoda rejestrująca może zwracać uchwyt, który usuwa dokładnie tę jedną rejestrację.

Obserwator ukrywa przepływ sterowania. Z kodu podmiotu nie wynika, co nastąpi po zdarzeniu, i trzeba to ustalić z kodu składającego aplikację. Jeśli odbiorców jest jeden lub dwóch, a ich zbiór się nie zmienia, bezpośrednie wywołania są łatwiejsze do zrozumienia.

---

## 6.9. Drzewo ukryte w napisach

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

Ukryte drzewo (implicit tree) to struktura hierarchiczna zapisana w reprezentacji, która jej nie wyraża, na przykład w napisie albo w zagnieżdżonych listach, w których znaczenie elementu wynika z jego pozycji. Kod budujący taką strukturę musi sam pilnować zamykania znaczników, kolejności i znaków specjalnych. Błąd daje niepoprawny dokument, wykrywany dopiero przez jego odbiorcę. Każda operacja na strukturze, na przykład liczenie pozycji, wymaga ponownej analizy napisu.

---

## 6.9. Wzorzec Kompozyt

Kompozyt (Composite) to wzorzec strukturalny, który pozwala składać obiekty w drzewa i traktować pojedyncze obiekty oraz ich grupy w ten sam sposób. Komponent (Component) to wspólny interfejs węzłów. Liść (Leaf) nie ma elementów podrzędnych. Kompozyt przechowuje elementy podrzędne i realizuje operację, wywołując ją kolejno na każdym z nich.

```java
sealed interface Node permits Element, Text { void write(StringBuilder out); }

record Element(String name, List<Node> children) implements Node {    // kompozyt
    public void write(StringBuilder out) {
        out.append('<').append(name).append('>');
        children.forEach(child -> child.write(out));            // rekurencja po drzewie
        out.append("</").append(name).append('>');
    }
}
record Text(String value) implements Node {                           // liść
    public void write(StringBuilder out) { out.append(value); }
}
```

Klient wywołuje operację na korzeniu i nie musi wiedzieć, jak głęboka jest struktura. Każdy węzeł odpowiada tylko za własny fragment wyniku.

<p class="ref">E. Gamma i in., „Wzorce projektowe” (Composite)</p>

---

## 6.9. Zastąpienie ukrytego drzewa Kompozytem (Replace Implicit Tree with Composite)

1. Rozpoznaj rodzaje węzłów ukrytego drzewa. W dokumencie XML są to elementy z atrybutami i tekst.
2. Utwórz klasę liścia i zastąp nią fragment budujący najprostszy węzeł. Uruchom test porównujący wynik z dotychczasowym napisem.
3. Utwórz klasę kompozytu i przenoś do niej kolejne fragmenty budujące węzły z elementami podrzędnymi.
4. Zastąp operacje na napisie operacjami na drzewie, a napis twórz dopiero na końcu.

Gdy stara reprezentacja jest używana w wielu miejscach albo przychodzi z zewnątrz, obie postacie istnieją przez pewien czas jednocześnie. Konwerter tłumaczy starą postać na Kompozyt i zgłasza błąd dla danych, których nie da się wiernie odwzorować, zamiast je pomijać.

Kompozyt przejmuje szczegóły, o które dotąd dbał każdy fragment kodu osobno, na przykład zamianę znaków specjalnych na encje XML. Może to naprawić błędy starego kodu, czyli zmienić wynik. Dlatego porównanie ze starym wynikiem obejmuje także dane ze znakami specjalnymi.

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.9. Kompozyt przezroczysty i bezpieczny

Autorzy katalogu GoF opisują wybór miejsca dla operacji zarządzania elementami podrzędnymi, takich jak `add` i `remove`.

W wariancie przezroczystym (transparency) operacje te należą do interfejsu komponentu. Klient traktuje wszystkie węzły jednakowo, ale wywołanie `add` na liściu kompiluje się i kończy błędem dopiero w czasie działania. W wariancie bezpiecznym (safety) operacje są tylko w klasie kompozytu. Dodanie elementu do liścia jest błędem kompilacji, ale klient, który chce dodać element, musi wiedzieć, że ma do czynienia z kompozytem.

Gdy drzewo powstaje w jednym miejscu, na przykład w budowniczym (punkt 6.4), a potem się nie zmienia, wybór nie jest potrzebny. Niezmienne węzły otrzymują elementy podrzędne w konstruktorze i nie mają metody `add`.

Rzutowanie komponentu na klasę kompozytu w kodzie klienta oznacza, że klient znów rozróżnia rodzaje węzłów, czyli powraca problem, który Kompozyt usuwa. Struktura musi też pozostać drzewem: węzeł dodany jako własny potomek powoduje nieskończoną rekurencję.

<p class="ref">E. Gamma i in., „Wzorce projektowe” (Composite)</p>

---

## 6.10. Różne interfejsy dla tej samej usługi

```java
if (provider == Provider.BANK_XML) {
    long grosze = amount.movePointRight(2).longValueExact();
    String response = bankXml.post("<charge><amount>" + grosze + "</amount>...</charge>");
    return response.contains("<status>OK</status>");
} else {
    try {
        payApi.charge(new ChargeRequest(amount, "PLN", orderId));
        return true;
    } catch (PaymentDeclinedException e) { return false; }
}
```

Dwie zewnętrzne usługi płatności wykonują to samo zadanie, ale mają różne interfejsy. Pierwsza przyjmuje kwotę w groszach w dokumencie XML i sygnalizuje odmowę w odpowiedzi, druga przyjmuje kwotę w złotych i zgłasza odmowę wyjątkiem. Kod korzystający z płatności zna szczegóły obu. Fowler nazywa ten objaw klasami alternatywnymi o różnych interfejsach (Alternative Classes with Different Interfaces).

---

## 6.10. Wzorzec Adapter

Adapter to wzorzec strukturalny, który przekształca interfejs istniejącej klasy w interfejs oczekiwany przez klientów. Cel (Target) to interfejs, którego używa klient. Adaptowany (Adaptee) to istniejąca klasa o innym interfejsie, zwykle niemożliwa do zmiany, na przykład biblioteka dostawcy. Adapter implementuje interfejs celu i każde wywołanie tłumaczy na wywołania adaptowanego.

Gamma i współautorzy opisują adapter klasowy, który dziedziczy po klasie adaptowanej, i adapter obiektowy, który przechowuje referencję do jej obiektu. W Javie stosuje się zwykle adapter obiektowy, ponieważ klasa może mieć tylko jedną nadklasę, a obiekt adaptowany można w teście zastąpić innym.

Fasada (Facade) definiuje nowy, uproszczony interfejs dla całego podsystemu, zamiast dopasowywać jeden interfejs do drugiego. Dekorator (punkt 6.6) zachowuje interfejs opakowanego obiektu i dodaje zachowanie. Adapter zmienia interfejs bez dodawania zachowania.

Interfejs celu definiuje się z punktu widzenia klienta, w pojęciach jego dziedziny. Adapter jest jedynym miejscem, które zna pojęcia dostawcy.

<p class="ref">E. Gamma i in., „Wzorce projektowe” (Adapter)</p>

---

## 6.10. Ujednolicenie interfejsów Adapterem (Unify Interfaces with Adapter)

```java
public interface PaymentGateway { PaymentResult charge(String orderId, BigDecimal amount); }

record PayApiGateway(PayApi payApi) implements PaymentGateway {    // payApi: adaptowany
    public PaymentResult charge(String orderId, BigDecimal amount) {
        try {
            var receipt = payApi.charge(new ChargeRequest(amount, "PLN", orderId));
            return PaymentResult.accepted(receipt.transactionId());
        } catch (PaymentDeclinedException e) {
            return PaymentResult.declined(e.reasonCode());       // odmowa jako zwykły wynik
        }
    }
}
```

1. Zdefiniuj interfejs celu na podstawie potrzeb klienta.
2. Dla każdego dostawcy utwórz adapter, przenosząc do niego kod z odpowiedniej gałęzi.
3. Zastąp warunek wyborem adaptera w jednym miejscu i przełącz klientów na interfejs celu.

Kerievsky opisuje też wyodrębnienie adaptera (Extract Adapter), gdy jedna klasa obsługuje naraz kilka wersji zewnętrznego interfejsu.

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.10. Zakres tłumaczenia w adapterze

Podobna sygnatura metod nie oznacza takiego samego kontraktu. Adapter tłumaczy jednostki (grosze i złote), precyzję liczb, strefy czasowe, kodowanie znaków i znaczenie wartości `null` lub pustych kolekcji. Tłumaczy też sposób zgłaszania błędów: wyjątek jednego dostawcy i kod statusu drugiego stają się tym samym wynikiem w języku klienta.

Adapter nie zapewni właściwości, których adaptowana usługa nie ma. Jeśli jeden dostawca chroni przed podwójnym obciążeniem przy ponowieniu żądania, a drugi nie, interfejs celu nie może tej różnicy ukrywać. Musi ona być widoczna w kontrakcie albo obsłużona dodatkowym mechanizmem, na przykład zapisem identyfikatorów wykonanych operacji.

Adaptery na granicy z systemem zewnętrznym tworzą warstwę antykorupcyjną (punkt 9.5), która chroni model dziedziny przed pojęciami dostawcy. Jeżeli dwie klasy różnią się tylko nazwami metod i obie są pod kontrolą zespołu, wystarczy zmiana nazwy (punkt 4.4), a adapter byłby zbędną warstwą.

---

## 6.11. Dyspozytor warunkowy

```java
public String handle(String action, Map<String, String> params) {
    if (action.equals("CREATE_ORDER")) {
        // kilkanaście linii: walidacja, utworzenie zamówienia, zapis, return
    } else if (action.equals("CANCEL_ORDER")) {
        // kilkanaście linii: odczyt, sprawdzenie stanu, zwrot płatności, return
    } else if (action.equals("ISSUE_INVOICE")) {
        // ...
    }
    return "unknown action: " + action;
}
```

Dyspozytor warunkowy (conditional dispatcher) to instrukcja warunkowa, która na podstawie nazwy żądania wybiera kod do wykonania. Problem pojawia się, gdy gałęzie zawierają całą obsługę żądań. Metoda rośnie z każdym nowym żądaniem, łączy niezwiązane ze sobą operacje i nie pozwala sprawdzić jednej obsługi w oderwaniu od pozostałych. Zbiór obsługiwanych żądań jest ustalony w kodzie, więc nie można go rozszerzyć w czasie działania.

---

## 6.11. Wzorzec Polecenie

Polecenie (Command) to wzorzec operacyjny, który zamienia żądanie w obiekt. Interfejs polecenia ma metodę wykonania, zwykle `execute`. Polecenie konkretne (Concrete Command) zawiera obsługę jednego rodzaju żądania i wywołuje odbiorcę (Receiver), czyli obiekt wykonujący właściwą pracę. Wywołujący (Invoker) uruchamia polecenie, nie wiedząc, co ono robi. Klient (Client) tworzy polecenia i przekazuje je wywołującemu.

Ponieważ żądanie jest obiektem, można z nim zrobić to samo co z każdą daną: zapisać w mapie pod nazwą, umieścić w kolejce do późniejszego wykonania, zapisać w dzienniku albo przekazać innemu wątkowi. Gamma i współautorzy wymieniają wśród zastosowań także cofanie operacji, jeśli polecenie przechowuje informacje potrzebne do odwrócenia swoich skutków.

W Javie interfejs polecenia z jedną metodą jest interfejsem funkcyjnym, więc proste polecenia mogą być wyrażeniami lambda albo referencjami do metod. Osobne klasy są uzasadnione, gdy polecenie ma własne zależności albo wymaga osobnych testów.

<p class="ref">E. Gamma i in., „Wzorce projektowe” (Command)</p>

---

## 6.11. Zastąpienie dyspozytora warunkowego Poleceniem (Replace Conditional Dispatcher with Command)

```java
public interface Action { String execute(Map<String, String> params); }

private final Map<String, Action> actions;
public RequestHandler(Orders orders, Payments payments, Invoices invoices) {
    this.actions = Map.of("CREATE_ORDER", new CreateOrder(orders),
                          "CANCEL_ORDER", new CancelOrder(orders, payments),
                          "ISSUE_INVOICE", new IssueInvoice(invoices));
}
public String handle(String name, Map<String, String> params) {
    Action action = actions.get(name);
    return action == null ? "unknown action: " + name : action.execute(params);
}
```

1. Wyodrębnij kod każdej gałęzi do osobnej metody (punkt 4.1).
2. Przenieś każdą z tych metod do klasy polecenia o wspólnym interfejsie.
3. Zarejestruj polecenia w mapie pod nazwami żądań.
4. Zastąp warunek wyszukaniem w mapie, zachowując dotychczasową odpowiedź dla nieznanej nazwy.

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.11. Granice zastosowania mapy poleceń

Mapa wiernie zastępuje warunki tylko wtedy, gdy każdy warunek porównuje nazwę z jedną stałą, a nazwy się nie powtarzają. Jeżeli stary kod porównywał nazwy bez względu na wielkość liter, klucz przed wyszukaniem trzeba sprowadzić do jednej postaci, na przykład `name.toUpperCase(Locale.ROOT)`.

Jeżeli gałęzie sprawdzały warunki nakładające się na siebie, na przykład prefiks nazwy albo wartość parametru, o wyniku decydowała kolejność sprawdzania. Mapa tej kolejności nie odtworzy. Właściwy jest wtedy Łańcuch zobowiązań (Chain of Responsibility), w którym obiekty obsługujące po kolei sprawdzają, czy obsłużą żądanie, a jeśli nie, przekazują je następnemu.

Sam wzorzec Polecenie nie zapewnia kolejkowania, ponawiania ani cofania. Każda z tych funkcji wymaga dodatkowego mechanizmu i jest rozszerzeniem zachowania.

Dla kilku stabilnych żądań, z których każde obsługuje jedna linia kodu, instrukcja `switch` jest czytelniejsza niż osobne klasy.

---

## 6.12. Ten sam algorytm w kilku podklasach

```java
class CsvReport extends Report {
    String render(List<Sale> sales) {
        StringBuilder out = new StringBuilder("date;amount\n");
        BigDecimal total = BigDecimal.ZERO;
        for (Sale sale : sortedByDate(sales)) {
            out.append(sale.date()).append(';').append(sale.amount()).append('\n');
            total = total.add(sale.amount());
        }
        return out.append("total;").append(total).toString();
    }
}
class HtmlReport extends Report { /* te same kroki, inne znaczniki */ }
```

Dwie podklasy wykonują te same kroki w tej samej kolejności: sortują sprzedaż, wypisują nagłówek, wiersze i sumę. Różnią się tylko formatem poszczególnych fragmentów. Przebieg algorytmu jest powielony, więc zmiana jednego kroku, na przykład pominięcie zwrotów przy sumowaniu, musi zostać wprowadzona w każdej podklasie, a różnice między kopiami narastają z czasem.

---

## 6.12. Wzorzec Metoda szablonowa

Metoda szablonowa (Template Method) to wzorzec operacyjny, w którym klasa bazowa definiuje szkielet algorytmu, a podklasy dostarczają wybrane kroki. Kroki obowiązkowe są metodami abstrakcyjnymi (operacje pierwotne, primitive operations). Kroki z domyślną implementacją, które podklasa może nadpisać, nazywa się punktami zaczepienia (hooks).

```java
abstract class Report {
    public final String render(List<Sale> sales) {          // final: kolejność kroków jest stała
        List<Sale> sorted = sortedByDate(sales);
        StringBuilder out = new StringBuilder(header());
        sorted.forEach(sale -> out.append(row(sale)));
        return out.append(footer(totalOf(sorted))).toString();
    }
    protected abstract String header();
    protected abstract String row(Sale sale);
    protected abstract String footer(BigDecimal total);
    // sortedByDate i totalOf: wspólne kroki zdefiniowane w tej klasie
}
```

Sterowanie jest odwrócone: klasa bazowa wywołuje metody podklas, a nie odwrotnie. Gamma i współautorzy nazywają to zasadą Hollywood („nie dzwoń do nas, my zadzwonimy do ciebie”).

<p class="ref">E. Gamma i in., „Wzorce projektowe” (Template Method)</p>

---

## 6.12. Utworzenie metody szablonowej (Form Template Method)

1. W każdej podklasie wyodrębnij do osobnych metod fragmenty, które się różnią (punkt 4.1). Metodom odpowiadającym sobie nadaj w podklasach te same nazwy i sygnatury.
2. Fragmenty identyczne wyodrębnij i przenieś do klasy bazowej (Pull Up Method, punkt 5.1).
3. Zadeklaruj w klasie bazowej metody różniące się jako abstrakcyjne.
4. Metoda główna ma teraz identyczną treść we wszystkich podklasach. Przenieś ją do klasy bazowej, oznacz jako `final`, usuń jej kopie z podklas i uruchom testy.

Najtrudniejszy jest pierwszy krok, bo kopie algorytmu rzadko są identyczne. Jedna sortuje malejąco, druga pomija pozycje zerowe, trzecia zaokrągla sumę. Każdą różnicę ocenia się tak jak przy usuwaniu powtórzeń (punkt 7.4). Różnica przypadkowa znika, celowa staje się osobnym krokiem algorytmu albo punktem zaczepienia, a różnicę o nieznanym statusie rozstrzyga właściciel reguły.

Refaktoryzację opisał Fowler, a Kerievsky włączył ją do katalogu refaktoryzacji do wzorców.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 1; J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.12. Metoda szablonowa a Strategia

Metoda szablonowa wykorzystuje dziedziczenie. Wariant jest ustalany przez wybór podklasy przy tworzeniu obiektu i później się nie zmienia. Strategia (punkt 6.1) wykorzystuje kompozycję: zmienny krok jest osobnym obiektem, który można wymienić i testować niezależnie od algorytmu.

Dziedziczenie przestaje się sprawdzać, gdy warianty różnią się w więcej niż jednym niezależnym wymiarze. Raport w dwóch formatach i dla dwóch okresów rozliczeniowych wymaga czterech podklas, a dla trzech formatów i trzech okresów dziewięciu. Rozdzielenie wymiarów na dwie strategie daje sześć klas zamiast dziewięciu, a każdy nowy format to jedna klasa (punkt 5.7).

Klasa bazowa jest silnie związana z podklasami. Nowa metoda abstrakcyjna wymaga zmiany wszystkich podklas, a zmiana kolejności kroków wpływa na każdą z nich. Metod przeznaczonych do nadpisania nie wywołuje się z konstruktora klasy bazowej, ponieważ wykonują się, zanim podklasa zainicjuje swoje pola.

---

## 6.13. Osobny kod dla jednego elementu i dla wielu

```java
public List<Product> selectBy(Spec spec) {
    return products.stream().filter(spec::isSatisfiedBy).toList();
}
public List<Product> selectBy(List<Spec> specs) {
    return products.stream()
            .filter(product -> specs.stream().allMatch(spec -> spec.isSatisfiedBy(product)))
            .toList();
}
```

Katalog wyszukuje produkty spełniające jedną specyfikację, na przykład kolor, albo kilka specyfikacji naraz. Obie metody wyrażają tę samą regułę wyszukiwania i muszą zmieniać się razem: dodanie sortowania albo limitu wyników wymaga zmiany w dwóch miejscach. Klient musi wybrać metodę w zależności od liczby kryteriów. Kerievsky nazywa to rozróżnieniem „jeden lub wiele” (one/many distinction).

---

## 6.13. Zastąpienie rozróżnienia „jeden lub wiele” Kompozytem (Replace One/Many Distinctions with Composite)

```java
public record AllOf(List<Spec> specs) implements Spec {         // kompozyt specyfikacji
    public boolean isSatisfiedBy(Product product) {
        return specs.stream().allMatch(spec -> spec.isSatisfiedBy(product));
    }
}
public List<Product> selectBy(Spec spec) {
    return products.stream().filter(spec::isSatisfiedBy).toList();
}
```

Kompozyt (punkt 6.9) ma ten sam interfejs co pojedynczy element, więc metoda obsługująca jeden element obsługuje też grupę, a grupa może zawierać inne grupy.

1. Utwórz klasę kompozytu, która przyjmuje listę elementów i implementuje wspólny interfejs.
2. W metodzie dla wielu elementów utwórz kompozyt i wywołaj metodę dla jednego.
3. Przełącz klientów na metodę dla jednego elementu i usuń metodę dla wielu.

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.13. Pusta grupa i skutki naliczane raz na operację

Kompozyt musi odtworzyć wynik dotychczasowej metody we wszystkich przypadkach, także dla pustej listy. W przykładzie `allMatch` dla pustej listy zwraca `true`, więc pusty zestaw specyfikacji wybiera wszystkie produkty, tak samo jak przed zmianą. Kompozyt „którekolwiek z” oparty na `anyMatch` zwróciłby dla pustej listy `false`. Wynik dla pustej grupy należy więc do definicji kompozytu i wymaga testu.

Nie każdą operację na grupie można zastąpić wywołaniem tej samej operacji na każdym elemencie. Jeżeli metoda dla wielu elementów naliczała opłatę raz na całą operację, na przykład jedną opłatę za zwrot kilku pozycji zamówienia, kompozyt sumujący wyniki elementów naliczyłby ją wielokrotnie. Takie skutki pozostają poza kompozytem, w kodzie, który go wywołuje.

Jeżeli obsługa elementu ma skutki uboczne, kompozyt musi też zachować dotychczasową kolejność przetwarzania elementów.

---

## 6.14. Wzorzec Singleton i jego koszty

Singleton to wzorzec konstrukcyjny, który zapewnia, że klasa ma dokładnie jedną instancję, i udostępnia globalny punkt dostępu do niej. Klasyczna implementacja ma prywatny konstruktor i metodę statyczną `getInstance()`, która tworzy instancję przy pierwszym wywołaniu i zwraca ją przy kolejnych.

Wzorzec łączy dwie niezależne decyzje. Ograniczenie liczby instancji dotyczy cyklu życia obiektu. Globalny dostęp dotyczy sposobu, w jaki inne klasy ten obiekt otrzymują. Druga decyzja jest kosztowna. Klasa, która wywołuje `getInstance()`, ma zależność niewidoczną w sygnaturze. Test nie może bez zmiany kodu podstawić obiektu zastępczego, bo wywołanie statyczne nie jest szwem (punkt 2.8). Jeśli stan singletonu się zmienia, testy wpływają na siebie nawzajem, a ich wynik zależy od kolejności uruchamiania.

Kerievsky opisuje dwie przeciwne refaktoryzacje: wprowadzenie Singletona, gdy wiele identycznych instancji powoduje mierzalny koszt, oraz jego usunięcie, gdy służy tylko jako zmienna globalna.

<p class="ref">E. Gamma i in., „Wzorce projektowe” (Singleton); J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.14. Ograniczenie liczby instancji Singletonem (Limit Instantiation with Singleton)

Refaktoryzacja jest uzasadniona, gdy kod tworzy wiele równoważnych obiektów, a ich tworzenie ma zmierzony koszt, na przykład wczytanie tabeli stawek podatku przy każdym wyliczeniu ceny. Jest bezpieczna tylko wtedy, gdy obiekt jest niezmienny albo jego stan ma być celowo współdzielony.

```java
public enum TaxTable implements TaxRates {
    INSTANCE;
    private final Map<String, BigDecimal> rates = load("tax-rates.csv");    // jeden odczyt
    public BigDecimal rateFor(String category) { return rates.get(category); }
    private static Map<String, BigDecimal> load(String file) { ... }
}

public PriceCalculator() { this(TaxTable.INSTANCE); }           // dotychczasowi klienci bez zmian
public PriceCalculator(TaxRates rates) { this.rates = rates; }  // test podaje własne stawki
```

Joshua Bloch zaleca jednoelementowy typ wyliczeniowy jako implementację singletonu w Javie. Maszyna wirtualna gwarantuje jednokrotną, bezpieczną wątkowo inicjalizację. Instancja jest jedna na moduł ładujący klasy (`ClassLoader`), a nie na cały proces.

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”; J. Bloch, „Java. Efektywne programowanie”</p>

---

## 6.14. Usunięcie Singletona (Inline Singleton)

Kerievsky przenosi funkcje singletonu do klasy, z której klienci już korzystają (klasa wchłaniająca, absorbing class), i usuwa singleton. Częstą odmianą jest przekazanie instancji przez konstruktor.

```java
// przed: zależność ukryta w treści metody
BigDecimal rate = TaxRegistry.getInstance().rateFor(category);

// po: zależność jawna w konstruktorze
public PriceCalculator(TaxRates rates) { this.rates = Objects.requireNonNull(rates); }
```

1. Dodaj do klas korzystających z singletonu konstruktor z parametrem. Stary konstruktor przekazuje do niego `getInstance()`.
2. Przełączaj klientów pojedynczo na nowy konstruktor.
3. Utwórz instancję w korzeniu kompozycji, czyli w miejscu składania aplikacji, i przekaż ją wszystkim klasom, które jej potrzebują.
4. Usuń metodę `getInstance()` i stare konstruktory. Testy przestają wtedy dzielić stan globalny.

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.14. Jedna instancja bez globalnego dostępu

Usunięcie Singletona nie musi oznaczać rezygnacji z jednej instancji. Liczbę instancji ustala korzeń kompozycji albo kontener wstrzykiwania zależności, w którym zasięg singletonowy (singleton scope) oznacza jeden obiekt na kontener. Klasy otrzymują ten obiekt przez konstruktor i nie wiedzą, ile innych klas korzysta z tego samego egzemplarza. Ograniczenie liczby instancji zostaje zachowane, a znika globalny dostęp.

Jeżeli singleton miał stan zmieniany w czasie działania, na przykład konfigurację przeładowywaną bez restartu, zastąpienie go niezmienną wartością przekazaną w konstruktorze zmienia zachowanie. Klasy, które dotąd widziały nowe ustawienia natychmiast, będą korzystać z wartości z chwili utworzenia. Przed zmianą trzeba ustalić, czy któryś klient korzysta z tej możliwości. Jeśli tak, przekazuje się obiekt, który przy każdym wywołaniu odczytuje bieżącą wartość.

Obiekt współdzielony przez wiele wątków musi być bezpieczny wątkowo niezależnie od tego, czy jest dostępny globalnie, czy przez konstruktor.

---

## 6.15. Gromadzenie wyniku w wielu metodach

```java
String validate(Order order) {
    String errors = "";
    errors += checkCustomer(order.customer());         // każda metoda zwraca fragment tekstu
    errors += checkLines(order.lines());
    errors += checkAddress(order.shippingAddress());
    return errors.isEmpty() ? "OK" : errors.substring(0, errors.length() - 2);
}
String checkLines(List<Line> lines) {
    return lines.isEmpty() ? "no lines, " : "";
}
```

Wynik powstaje z fragmentów zwracanych przez kilka metod i sklejanych w metodzie głównej. Każda metoda pomocnicza musi znać format wyniku, w tym separator, który metoda główna obcina z końca. Format jest więc rozproszony po wszystkich metodach. Metoda, która wykrywa kilka problemów, musi sama skleić je w jeden fragment, a przekazanie części pracy kolejnej metodzie wymaga kolejnego sklejania.

---

## 6.15. Przeniesienie gromadzenia do parametru zbierającego (Move Accumulation to Collecting Parameter)

Parametr zbierający (Collecting Parameter), opisany przez Kenta Becka, to obiekt przekazywany do kolejnych metod, z których każda dopisuje do niego swoją część wyniku.

```java
final class Errors {                                   // format wyniku w jednym miejscu
    private final List<String> messages = new ArrayList<>();
    void add(String message) { messages.add(message); }
    String summary() { return messages.isEmpty() ? "OK" : String.join(", ", messages); }
}
String validate(Order order) {
    Errors errors = new Errors();
    checkCustomer(order.customer(), errors);
    checkLines(order.lines(), errors);                 // dopisuje "no lines" przy pustej liście
    return errors.summary();
}
```

Refaktoryzacja polega na utworzeniu klasy wyniku, przekazaniu jej obiektu kolejnym metodom pomocniczym, które zamiast zwracać fragmenty dopisują je do niego, i przeniesieniu składania końcowego tekstu do klasy wyniku.

Właścicielem obiektu jest kod, który go tworzy. Trzeba ustalić, co obiekt zawiera, gdy jedna z metod zgłosi wyjątek w połowie pracy.

<p class="ref">K. Beck, „Smalltalk Best Practice Patterns” (Collecting Parameter); J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.15. Operacje zależne od rodzaju elementu

```java
BigDecimal tax(Item item) {
    if (item instanceof Book book) return book.net().multiply(REDUCED_RATE);
    if (item instanceof Food food) return food.net().multiply(FOOD_RATE);
    if (item instanceof GiftCard) return BigDecimal.ZERO;
    throw new IllegalArgumentException("unknown item: " + item);
}
```

Gdy wynik gromadzi się z elementów różnych klas, na przykład podatek i treść paragonu z pozycji zamówienia różnego rodzaju, każda operacja sprawdza klasę elementu. Nowy rodzaj pozycji trzeba dopisać do każdej takiej operacji, a pominięcie zostaje wykryte dopiero w czasie działania.

Metody polimorficzne w klasach elementów (punkt 6.2) ułatwiają dodawanie rodzajów, ale każda nowa operacja zmienia wszystkie klasy. Wydzielenie operacji poza elementy ułatwia dodawanie operacji, ale nowy rodzaj zmienia wszystkie operacje. Philip Wadler nazwał ten dylemat problemem wyrażenia (expression problem).

<p class="ref">P. Wadler, „The Expression Problem” (1998)</p>

---

## 6.15. Wzorzec Odwiedzający (Visitor)

Odwiedzający (Visitor) to wzorzec operacyjny, który przenosi operację na elementach struktury do osobnej klasy. Interfejs odwiedzającego ma metodę dla każdej klasy elementu. Każdy element ma metodę `accept`, która wywołuje metodę odwiedzającego właściwą dla swojej klasy.

```java
interface Item { <R> R accept(ItemVisitor<R> visitor); }
interface ItemVisitor<R> {
    R visitBook(Book book);
    R visitFood(Food food);
    R visitGiftCard(GiftCard card);
}
record Book(BigDecimal net) implements Item {
    public <R> R accept(ItemVisitor<R> visitor) { return visitor.visitBook(this); }
}
```

Mechanizm nazywa się podwójnym przekazaniem (double dispatch). Wywołanie `item.accept(visitor)` wybiera implementację według klasy elementu, a `visitor.visitBook(this)` według klasy odwiedzającego. Kompilator wymaga, żeby każdy odwiedzający obsłużył każdą klasę elementu. Kerievsky opisuje przejście do tego wzorca jako przeniesienie gromadzenia do Odwiedzającego (Move Accumulation to Visitor).

<p class="ref">E. Gamma i in., „Wzorce projektowe” (Visitor); J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.15. Odwiedzający a hierarchia `sealed` i `switch`

```java
public sealed interface Item permits Book, Food, GiftCard { }

BigDecimal tax(Item item) {
    return switch (item) {                    // bez default: kompilator sprawdza kompletność
        case Book book -> book.net().multiply(REDUCED_RATE);
        case Food food -> food.net().multiply(FOOD_RATE);
        case GiftCard card -> BigDecimal.ZERO;
    };
}
```

Interfejs zapieczętowany (`sealed`, Java 17) wymienia wszystkie swoje implementacje. Wyrażenie `switch` z dopasowaniem wzorców (Java 21), które obejmuje wszystkie te implementacje, nie potrzebuje gałęzi `default`. Dodanie nowego rodzaju elementu powoduje wtedy błąd kompilacji w każdym niekompletnym wyrażeniu. Daje to tę samą kontrolę co Odwiedzający, bez metod `accept` i podwójnego przekazania. Klasyczny Odwiedzający pozostaje uzasadniony na Javie starszej niż 21 oraz wtedy, gdy hierarchii nie można zapieczętować, na przykład gdy klasy elementów leżą w różnych pakietach kodu bez modułów (`sealed` wymaga wtedy jednego pakietu).

---

## 6.16. Powtórzona obsługa elementów podrzędnych

```java
class Section implements Block {
    private final String title;
    private final List<Block> children = new ArrayList<>();
    Section(String title) { this.title = title; }
    void add(Block child) { children.add(child); }
    public String text() { return title + "\n" + children.stream().map(Block::text).collect(joining("\n")); }
}
class BulletList implements Block {
    private final List<Block> items = new ArrayList<>();
    void add(Block item) { items.add(item); }
    public String text() { return items.stream().map(i -> "- " + i.text()).collect(joining("\n")); }
}
```

W hierarchii elementów dokumentu kilka klas samodzielnie realizuje Kompozyt (punkt 6.9). Każda przechowuje listę elementów podrzędnych, ma metodę dodającą i przechodzi po elementach w swoich operacjach. Kod zarządzania elementami podrzędnymi jest powielony. Każda nowa operacja na kolekcji, na przykład usuwanie elementu albo liczenie elementów w poddrzewie, musi zostać dopisana w każdej klasie osobno, a kopie z czasem zaczynają się różnić.

---

## 6.16. Wyodrębnienie Kompozytu (Extract Composite)

```java
abstract class CompositeBlock implements Block {
    private final List<Block> children = new ArrayList<>();
    public void add(Block child) { children.add(child); }
    protected List<Block> children() { return List.copyOf(children); }
}
class Section extends CompositeBlock {
    private final String title;
    Section(String title) { this.title = title; }
    public String text() { return title + "\n" + children().stream().map(Block::text).collect(joining("\n")); }
}
```

1. Utwórz klasę bazową kompozytu i ustaw ją jako nadklasę klas z powieloną obsługą (Extract Superclass, punkt 5.3).
2. Przenieś do niej pole z kolekcją elementów podrzędnych (Pull Up Field, punkt 5.1), ujednolicając nazwy.
3. Przenieś metody zarządzania kolekcją, które są identyczne w podklasach (Pull Up Method).
4. Operacje, które tylko wyglądają podobnie, pozostaw w podklasach.

<p class="ref">J. Kerievsky, „Refaktoryzacja do wzorców projektowych”</p>

---

## 6.16. Podobieństwo kodu a wspólna reguła

Do klasy bazowej przenosi się tylko te metody, które w każdej podklasie wyrażają tę samą regułę. Dwie pętle po elementach podrzędnych mogą wyglądać tak samo, a mimo to opisywać różne reguły: sekcja łączy teksty elementów znakiem nowej linii, a lista dodaje do każdego znacznik punktu. Wspólna metoda z parametrem przywracającym różnicę ukrywałaby dwie reguły pod jedną nazwą (punkt 7.4).

Wyodrębnienie Kompozytu ujawnia też różnice w zarządzaniu kolekcją. Jeżeli jedna klasa zwracała klientom zmienną listę, a druga jej kopię, ujednolicenie zmienia zachowanie jednej z nich. Podobnie jest, gdy jedna klasa odrzucała wartość `null`, a druga ją przyjmowała. Takie różnice ustala się testami przed przeniesieniem metod.

Refaktoryzacja jest szczególnym przypadkiem wyodrębnienia klasy bazowej (punkt 5.3) i obowiązują w niej te same warunki. Podklasy muszą być rzeczywiście podtypami wspólnego pojęcia, zgodnie z zasadą podstawienia Liskov (punkt 3.2).

---

## 6. Koszt wzorca i refaktoryzacja od wzorca

Każdy wzorzec wprowadza pośredniość: wywołanie przechodzi przez interfejs, a czytelnik musi ustalić, która implementacja je obsłuży. Koszt ten jest uzasadniony, gdy wzorzec ułatwia zmiany, które w kodzie rzeczywiście zachodzą. Gdy przewidywana zmiana nie nastąpiła, wzorzec pozostaje kosztem bez korzyści (YAGNI, punkt 3.1). Kerievsky przestrzega przed stosowaniem wzorców dla nich samych i opisuje usuwanie wzorców, które przestały się opłacać.

Wzorzec jest zbędny, gdy:

- interfejs od dawna ma jedną implementację i powtarza metody jednej klasy,
- fabryka wywołuje jeden konstruktor bez żadnej reguły wyboru,
- większość metod implementacji zgłasza `UnsupportedOperationException`,
- dodanie wariantu nadal wymaga zmian w wielu miejscach,
- warianty, dla których wzorzec powstał, zostały usunięte.

Wzorzec usuwa się tymi samymi małymi krokami, którymi się go wprowadza. Klasę pośredniczącą wkleja się do klienta (Inline Class), interfejs z jedną implementacją usuwa, a hierarchię bez różnic spłaszcza (Collapse Hierarchy, punkt 5.6).

---

## 6. Dobór wzorca do objawu (1/3)

| Objaw w kodzie | Kierunek |
| --- | --- |
| warunek wybierający algorytm według wartości od klienta lub z konfiguracji | 6.1 Strategia |
| ten sam `switch` po rodzaju obiektu w wielu metodach | 6.2 polimorfizm |
| liczba lub napis oznaczające kategorię | 6.3 klasa zamiast kodu typu |
| ręczna, wieloetapowa budowa drzewa obiektów | 6.4 Budowniczy |
| konstruktory różniące się tylko listą parametrów | 6.5 metody tworzące |
| klienci tworzą obiekty klas konkretnych jednej hierarchii | 6.5 ukrycie klas za Fabryką |
| tworzenie obiektu rozproszone po wielu klasach | 6.5 przeniesienie wiedzy o tworzeniu do Fabryki |

---

## 6. Dobór wzorca do objawu (2/3)

| Objaw w kodzie | Kierunek |
| --- | --- |
| opcjonalne dodatki zapisane flagami | 6.6 Dekorator |
| warunki zależne od etapu życia obiektu | 6.7 Stan |
| bezpośrednie wywołania wielu odbiorców zdarzenia | 6.8 Obserwator |
| struktura hierarchiczna w napisach lub listach | 6.9 Kompozyt |
| różne interfejsy usług o tym samym zadaniu | 6.10 Adapter |
| jedna klasa obsługuje kilka wersji zewnętrznego interfejsu | 6.10 wyodrębnienie adaptera |
| warunek wybierający obsługę po nazwie żądania | 6.11 Polecenie |

---

## 6. Dobór wzorca do objawu (3/3)

| Objaw w kodzie | Kierunek |
| --- | --- |
| ten sam przebieg algorytmu w kilku podklasach | 6.12 Metoda szablonowa |
| osobne metody dla jednego elementu i dla listy | 6.13 Kompozyt |
| wiele kosztownych, równoważnych instancji | 6.14 Singleton |
| zależność od globalnej instancji | 6.14 usunięcie Singletona |
| wynik sklejany z fragmentów zwracanych przez metody | 6.15 parametr zbierający |
| łańcuchy `instanceof` w wielu operacjach | 6.15 Odwiedzający lub `sealed` i `switch` |
| powielona obsługa elementów podrzędnych | 6.16 wyodrębnienie Kompozytu |

---

<!-- _class: part -->
# Część 7. Zaawansowane refaktoryzacje

Techniki dla kodu bez testów, z długimi metodami, powieloną wiedzą i klasami o zbyt wielu zadaniach

---

## 7. Zakres części

Refaktoryzacje z części 4-6 zakładają, że kod ma testy, a jego struktura jest na tyle czytelna, że skutek pojedynczego ruchu daje się przewidzieć. W starszych systemach te warunki często nie są spełnione. Klasy same tworzą swoje zależności, więc nie można ich uruchomić w teście. Metody liczą setki linii i kilkanaście zmiennych pośrednich. Ta sama reguła biznesowa występuje w kilku miejscach, za każdym razem w nieco innej wersji.

Techniki tej części można uporządkować według problemu, który rozwiązują:

| Problem | Techniki |
| --- | --- |
| kodu nie da się objąć testem | 7.1 rozerwanie zależności |
| długie i zagnieżdżone metody | 7.2 obiekt metody, 7.5 podział metody, 7.7 spłaszczenie warunków, 7.13 natychmiastowy zwrot |
| klasy o wielu zadaniach | 7.3 podział odpowiedzialności, 7.10 rozbicie klasy Bóg |
| powielona lub niechroniona wiedza | 7.4 usunięcie powtórzeń, 7.8 kontrole kontraktu |
| nieczytelne interfejsy metod | 7.6 obiekt parametrów, 7.9 usunięcie zaprzeczeń, 7.11 usunięcie flag |
| łańcuchy wywołań i klasy, które tylko przekazują wywołania | 7.12 ukrycie delegata i usunięcie pośrednika |

---

## 7. Zachowanie obserwowalne i kontrakt

Refaktoryzacja z definicji nie zmienia zachowania programu. Żeby to sprawdzić, trzeba wiedzieć, co do zachowania należy. Zachowanie obserwowalne metody (punkt 2.1) obejmuje wszystko, co może zauważyć kod wywołujący albo otoczenie programu: zwracaną wartość, rzucone wyjątki wraz z ich typem i momentem wystąpienia, zmiany stanu obiektów, zapisy do bazy danych, wysłane komunikaty, kolejność tych skutków oraz format danych wyjściowych.

Kontrakt metody to zbiór obietnic, które składa ona klientom: jakie dane przyjmuje, co zwraca i jakie skutki wywołuje. Jego formalny zapis opisuje punkt 7.8. Klienci polegają jednak nie tylko na obietnicach. Obserwacja znana jako prawo Hyruma (Hyrum Wright) mówi, że przy dostatecznie dużej liczbie użytkowników interfejsu każde obserwowalne zachowanie systemu staje się czyimś kontraktem, niezależnie od tego, co obiecuje dokumentacja.

Wynika z tego podstawowa reguła pracy: zmiana struktury i zmiana kontraktu to odrębne czynności. Każda zamierzona zmiana kontraktu trafia do osobnego commita razem z testem, który opisuje nowe oczekiwanie.

---

## 7. Wielkość kroku w trudnym kodzie

W kodzie bez testów i z wieloma zależnościami trudno przewidzieć skutki zmiany. Dlatego techniki tej części stosuje się w krótszych krokach niż proste refaktoryzacje i uruchamia testy po każdym z nich. Jeżeli po kroku test przestaje przechodzić, krok się cofa, zamiast go poprawiać. Przyczyna błędu jest wtedy znana, bo zmieniło się niewiele.

Wiele technik wymaga okresu przejściowego, w którym stary i nowy interfejs istnieją jednocześnie. Stara metoda deleguje do nowej i jest oznaczona jako przestarzała (`@Deprecated` w Javie, `[Obsolete]` w C#). Kompilator wskazuje miejsca, które jeszcze z niej korzystają, więc klientów można przełączać pojedynczo. Po przełączeniu ostatniego klienta starą metodę usuwa się operacją Safe Delete, która sprawdza, czy nie pozostały do niej odwołania.

Okres przejściowy powinien mieć z góry ustalony koniec. Bez tego dwa równoległe interfejsy pozostają w kodzie na stałe.

---

## 7. Zmiany zachowania ukryte w porządkowaniu

Niektóre zmiany wyglądają na kosmetyczne, a mimo to naruszają kontrakt. Przykłady:

| Zmiana | Skutek dla klienta |
| --- | --- |
| dodanie sprawdzania argumentów na początku metody | błąd pojawia się wcześniej albo w przypadkach, w których dotąd go nie było |
| zastąpienie własnej pętli kopiującej wywołaniem `List.copyOf` | element `null` powoduje `NullPointerException`, a zwróconej listy nie można modyfikować |
| zamiana kolejności dwóch warunków walidacji | dla danych naruszających obie reguły klient otrzymuje inny komunikat |
| zamiana typu kwot z `double` na `BigDecimal` | część wyników różni się o jeden grosz |

Każda z tych zmian może być pożądana, ale żadna nie jest refaktoryzacją. Wymaga decyzji, osobnego commita i testu, który dokumentuje nowe zachowanie.

---

## 7.1. Zależności ukryte w implementacji

Zależnością klasy jest wszystko, czego klasa potrzebuje do działania, a co nie należy do jej własnych danych: baza danych, serwer poczty, zegar systemowy, generator liczb losowych, konfiguracja. Zależność jest ukryta, jeśli klasa sama ją tworzy albo sięga po nią przez metodę statyczną lub zmienną globalną. Sygnatura klasy o takiej zależności nie informuje.

```java
public class PaymentReminder {
    public void run() {
        Database db = new Database(PRODUCTION_URL);          // klasa sama otwiera połączenie
        LocalDate today = LocalDate.now();                   // odczyt zegara systemowego
        for (Invoice invoice : db.overdueInvoices(today)) {
            Mailer.send(invoice.email(), text(invoice));     // wywołanie statyczne
        }
    }
}
```

Testu tej klasy nie da się napisać. Konstruktor bazy wymaga serwera produkcyjnego, wynik zależy od dnia uruchomienia, a wysłanych wiadomości nie można przechwycić. Michael Feathers opisuje to jako podstawowy dylemat kodu legacy: żeby bezpiecznie zmienić kod, potrzebne są testy, a żeby napisać testy, trzeba zmienić kod.

---

## 7.1. Szew i punkt aktywacji

Feathers definiuje szew (seam, punkt 2.8) jako miejsce, w którym można zmienić zachowanie programu bez edytowania kodu w tym miejscu. Każdy szew ma punkt aktywacji (enabling point), czyli miejsce, w którym zapada decyzja, jakie zachowanie zostanie użyte.

W językach obiektowych podstawowym rodzajem jest szew obiektowy. Wywołanie `mailer.send(...)` na obiekcie przekazanym z zewnątrz jest szwem, bo o tym, która klasa obsłuży wywołanie, decyduje kod tworzący obiekt. Punktem aktywacji jest konstruktor albo miejsce, w którym aplikacja jest składana z części. Wywołanie statyczne `Mailer.send(...)` szwem nie jest, bo implementacja jest ustalona w miejscu wywołania.

Rozerwanie zależności polega więc na przeniesieniu decyzji o implementacji z wnętrza klasy na zewnątrz. Jest to ta sama idea, na której opiera się odwrócenie zależności (punkt 3.2) i wstrzykiwanie zależności, ale tutaj głównym celem jest możliwość podstawienia zależności w teście.

<p class="ref">M. Feathers, „Praca z zastanym kodem”, rozdz. 4 (model szwów) i 25 (techniki rozrywania zależności)</p>

---

## 7.1. Rozerwanie zależności (Break Dependencies)

Feathers opisuje ponad dwadzieścia technik tworzenia szwów (punkt 2.8). W kodzie obiektowym zwykle wystarczają cztery:

| Technika | Zastosowanie |
| --- | --- |
| parametryzacja konstruktora (Parameterize Constructor) | klasa tworzy zależność operatorem `new` |
| wyodrębnienie interfejsu (Extract Interface) | test potrzebuje uproszczonej implementacji dużej klasy |
| delegat instancyjny (Introduce Instance Delegator) | kod woła metodę statyczną albo singleton |
| podklasa z nadpisaną metodą (Subclass and Override Method) | zmiana konstruktora jest na razie zbyt ryzykowna |

```java
public PaymentReminder() {                                  // dotychczasowe zachowanie produkcyjne
    this(() -> new Database(PRODUCTION_URL), Clock.systemDefaultZone(), Mailer::send);
}
PaymentReminder(Supplier<Database> db, Clock clock, MailSender mail) { ... }
```

`MailSender` to nowy interfejs z jedną metodą o sygnaturze zgodnej z `Mailer.send`. Pierwszy szew wprowadza się bez testów, dlatego powinien być jak najmniejszy i najlepiej wykonany automatyczną refaktoryzacją w IDE. Konstruktor bez parametrów zachowuje dotychczasowe zachowanie, więc istniejący klienci nie wymagają zmian.

---

## 7.1. Ograniczenia technik rozrywania zależności

Przekazanie zależności z zewnątrz może zmienić jej czas życia. Jeżeli klasa otwierała połączenie przy każdym wywołaniu, a teraz dostaje gotowe połączenie w konstruktorze, połączenie żyje dłużej, może wygasnąć albo utrzymywać otwartą transakcję. W takiej sytuacji przekazuje się fabrykę (w przykładzie `Supplier<Database>`), a nie gotowy obiekt.

Wyodrębniony interfejs powinien zawierać tylko metody, których używa testowana klasa. Interfejs z kilkudziesięcioma metodami utrudnia pisanie implementacji testowych i zmienia się przy każdej zmianie oryginalnej klasy. Jest to zastosowanie zasady segregacji interfejsów (punkt 3.2).

Podklasa z nadpisaną metodą wymaga, żeby ani klasa, ani nadpisywana metoda nie były oznaczone jako `final`, a metoda nie była prywatna. Wiąże też test z wewnętrzną budową klasy. Traktuje się ją jako rozwiązanie tymczasowe, które po napisaniu testu zastępuje się zależnością przekazywaną przez konstruktor.

Poza takimi rozwiązaniami tymczasowymi nie należy zwiększać widoczności pól ani metod wyłącznie na potrzeby testu ani tworzyć interfejsu dla każdej klasy. Szew wprowadza się tam, gdzie test rzeczywiście potrzebuje kontroli nad zależnością.

---

## 7.2. Przepływ danych a wyodrębnianie metody

Wyodrębnienie metody (punkt 4.1) wymaga ustalenia przepływu danych przenoszonego fragmentu. Zmienne lokalne, które fragment tylko odczytuje, stają się parametrami nowej metody. Zmienna, którą fragment modyfikuje i która jest używana po nim, staje się wartością zwracaną. Ponieważ metoda w Javie zwraca jedną wartość, takie bezpośrednie wyodrębnienie jest możliwe tylko wtedy, gdy fragment modyfikuje najwyżej jedną zmienną lokalną używaną później.

```java
BigDecimal net = BigDecimal.ZERO;
BigDecimal tax = BigDecimal.ZERO;
int discounted = 0;
for (Line line : order.lines()) {      // pętla modyfikuje trzy zmienne,
    ...                                // z których korzysta dalsza część metody
}
```

Gdy fragment modyfikuje kilka zmiennych, wyodrębnienie wymaga metody z wieloma parametrami i obiektem wyniku albo przekazywania zmiennych przez obiekty pomocnicze. W obu przypadkach kod jest mniej czytelny niż przed zmianą. W długich metodach, w których kilka zmiennych pośrednich przechodzi przez wszystkie etapy obliczeń, ta sytuacja dotyczy prawie każdego fragmentu.

---

## 7.2. Obiekt metody (Extract Method Object)

Obiekt metody to klasa utworzona z jednej metody: parametry i zmienne lokalne stają się jej polami, a ciało trafia do metody zwykle nazwanej `compute`. Kolejne fragmenty można wtedy wyodrębniać bez parametrów i bez zwracania wartości.

```java
public Totals totals(Order order) {
    return new TotalsCalculation(order).compute();          // dotychczasowa metoda deleguje
}
class TotalsCalculation {                                   // stan po kroku 4
    private final Order order;                              // parametr metody
    private BigDecimal net = BigDecimal.ZERO, tax = BigDecimal.ZERO;   // dawne zmienne lokalne
    private int discounted;
    TotalsCalculation(Order order) { this.order = order; }
    Totals compute() { sumLines(); applyDiscounts(); addTax(); return new Totals(net, tax); }
    private void sumLines() { ... }                         // podobnie applyDiscounts i addTax
}
```

1. Utwórz klasę z polami dla parametrów i zmiennych lokalnych oraz konstruktorem przyjmującym parametry (i referencję do obiektu źródłowego, jeśli ciało metody z niego korzysta).
2. Przenieś ciało metody do `compute()` bez zmian, usuwając tylko deklaracje zmiennych, które stały się polami.
3. Zastąp ciało pierwotnej metody utworzeniem obiektu i wywołaniem `compute()`. Uruchom testy.
4. Wyodrębniaj kolejne fragmenty jako metody nowej klasy.

<p class="ref">K. Beck, „Smalltalk Best Practice Patterns” (Method Object); M. Fowler, „Refaktoryzacja”, wyd. 2 (Replace Function with Command)</p>

---

## 7.2. Zastosowanie i ograniczenia obiektu metody

| Przepływ danych między etapami metody | Właściwa technika |
| --- | --- |
| etapy przekazują sobie pojedyncze wartości | wyodrębnienie metody (4.1, 7.5) |
| każdy etap działa na innej strukturze danych | podział na fazy (Split Phase, 7.5) |
| kilka zmiennych jest modyfikowanych w wielu etapach | obiekt metody |

Obiekt metody przechowuje stan jednego obliczenia, dlatego tworzy się go przy każdym wywołaniu. Obiekt zapamiętany w polu usługi i użyty ponownie zachowa wartości z poprzedniego wywołania, a przy użyciu współbieżnym pomiesza dane różnych wywołań.

Po wyodrębnieniu kroków kolejność obliczeń wynika z kolejności wywołań w `compute()`. Jeżeli kroki od siebie zależą, na przykład rabat procentowy jest liczony od kwoty, do której wcześniej doliczono opłaty, zmiana tej kolejności zmienia wynik.

Ciało metody przenosi się bez poprawek. Jeśli przy przenoszeniu zostanie też zmieniony typ liczbowy albo pętla zostanie zastąpiona strumieniem, nieudany test nie wskaże, która z dwóch zmian jest przyczyną.

---

## 7.3. Odpowiedzialność jako powód zmiany

Zasada jednej odpowiedzialności w ujęciu Roberta Martina mówi, że moduł powinien odpowiadać przed jednym aktorem, czyli przed jedną grupą osób, która może zażądać jego zmiany (punkt 3.2). Odpowiedzialność wyznacza więc źródło zmian, a nie liczba czynności wykonywanych przez kod.

Metoda, która sprawdza poprawność zamówienia, wylicza jego cenę i wysyła potwierdzenie, ma trzy odpowiedzialności, jeżeli reguły walidacji ustala dział obsługi klienta, cennik dział finansów, a treść wiadomości dział marketingu. Zmiana zlecona przez jeden z tych działów wymaga edycji kodu, który zawiera także reguły pozostałych, i ponownego sprawdzenia całości. Programiści pracujący nad zgłoszeniami różnych działów zmieniają tę samą metodę i wchodzą sobie w drogę przy scalaniu.

Odpowiedzialności w istniejącej metodzie można rozpoznać po kilku cechach:

- komentarzach dzielących metodę na sekcje,
- grupach zmiennych używanych tylko w jednej części metody,
- zgłoszeniach z różnych źródeł, które w historii repozytorium dotyczą różnych fragmentów tej samej metody.

---

## 7.3. Podział odpowiedzialności (Break Responsibilities)

Po rozpoznaniu odpowiedzialności każdą z nich wydziela się do osobnej klasy (Extract Class, punkt 4.6). W metodzie pierwotnej pozostaje kod koordynujący, który określa kolejność kroków i przekazuje między nimi wyniki, ale nie zawiera reguł żadnego z nich.

```java
public Confirmation place(OrderRequest request) {
    validator.check(request);                        // reguły obsługi klienta
    Price price = pricing.priceOf(request);          // reguły działu finansów
    notifier.orderPlaced(request, price);            // treść wiadomości (dział marketingu)
    return new Confirmation(price.total());
}
```

Jeżeli wydzielona część oblicza kilka wartości potrzebnych w dalszych krokach, zwraca je jako jeden obiekt wyniku (tu `Price`), zamiast zmuszać kod koordynujący do ich ponownego wyliczania.

Pola `validator`, `pricing` i `notifier` przechowują obiekty nowych klas przekazane w konstruktorze. Klasy wydziela się pojedynczo i uruchamia testy po każdej zmianie. Publiczny interfejs klasy pierwotnej pozostaje bez zmian, więc jej klienci nie wymagają modyfikacji.

---

## 7.3. Granice podziału odpowiedzialności

Kod koordynujący musi zachować kolejność skutków. Jeżeli dotychczas wiadomość była wysyłana dopiero po pomyślnym wyliczeniu ceny, nowy kod nie może wysłać jej wcześniej.

Podział nie może rozciąć transakcji. Operacje, które dotąd kończyły się powodzeniem albo niepowodzeniem razem, muszą zachować tę właściwość także po rozdzieleniu na klasy.

Każda wartość powinna mieć jedno miejsce, w którym jest obliczana. Jeżeli dwie nowe klasy wyliczają ją niezależnie, podział wprowadził powtórzenie wiedzy (punkt 7.4).

Zbyt drobny podział także utrudnia zrozumienie kodu. Klasy zawierające po jednej linii rozpraszają przebieg operacji w takim samym stopniu jak jedna bardzo długa metoda. Granica jest uzasadniona tam, gdzie zmienia się źródło zmian.

---

## 7.4. Powtórzenie wiedzy a podobieństwo kodu

Zasada DRY (Don't Repeat Yourself) w sformułowaniu Andrew Hunta i Davida Thomasa brzmi: każdy element wiedzy musi mieć w systemie jedną, jednoznaczną i autorytatywną reprezentację. Dotyczy reguł i decyzji, a nie identycznych fragmentów tekstu (punkt 3.1).

Dwa fragmenty kodu wyrażają tę samą wiedzę, jeżeli zmieniają się z tego samego powodu i w tym samym czasie. Takie fragmenty należy połączyć, ponieważ zmiana reguły w jednym miejscu bez zmiany w drugim prowadzi do niespójnego działania systemu.

Powtórzenie wiedzy często nie jest widoczne jako powtórzenie tekstu. Ta sama reguła rabatowa może być zapisana raz pętlą, raz strumieniem, z innym zaokrągleniem i innymi nazwami zmiennych. Narzędzia wykrywające duplikaty jej nie znajdą. Zachodzi też sytuacja odwrotna: dwa identyczne fragmenty mogą wyrażać różną wiedzę, na przykład dwa limity, które dziś mają tę samą wartość, ale wynikają z różnych przepisów.

<p class="ref">A. Hunt, D. Thomas, „Pragmatyczny programista”</p>

---

## 7.4. Usunięcie powtórzeń (Remove Duplication)

Połączenie dwóch wersji tej samej reguły przebiega w czterech krokach:

1. Opisz testami obie wersje osobno, każdą z jej obecnymi wynikami, łącznie z przypadkami granicznymi i zaokrągleniami.
2. Doprowadź obie wersje do tej samej postaci zapisu (te same typy, kolejność działań, nazwy), nie zmieniając ich wyników. Po tym kroku różnice między wersjami są widoczne bezpośrednio.
3. Dla każdej różnicy ustal, czy jest przypadkowa, celowa, czy jej status jest nieznany (następny slajd).
4. Wydziel wspólną regułę do jednego miejsca i przełączaj kolejne miejsca użycia, uruchamiając testy po każdym przełączeniu.

```java
final class VolumeDiscount {                                   // jedyne miejsce reguły
    private static final BigDecimal RATE = new BigDecimal("0.05");
    static BigDecimal apply(BigDecimal amount, int quantity) {
        if (quantity < 10) return amount;
        return amount.subtract(amount.multiply(RATE).setScale(2, RoundingMode.HALF_UP));
    }
}
```

---

## 7.4. Różnice między kopiami i ryzyko złej abstrakcji

| Rodzaj różnicy | Postępowanie |
| --- | --- |
| przypadkowa, na przykład inny styl zapisu | znika przy łączeniu |
| celowa, na przykład opłata obowiązująca tylko w jednym kanale sprzedaży | pozostaje jawnie w kodzie tego kanału, poza wspólną regułą |
| o nieznanym statusie, na przykład inny sposób zaokrąglania | rozstrzyga właściciel reguły; ujednolicenie jest zmianą zachowania |

Wspólna metoda z parametrem logicznym, który przywraca różnicę „dla zachowania zgodności”, utrwala przypadkowe odstępstwo jako regułę.

Łączenie wymaga pewności, że chodzi o tę samą wiedzę. Przy niepewności stosuje się regułę trzech (punkt 3.1): z łączeniem podobnego kodu czeka się do jego trzeciego wystąpienia, ponieważ dopiero wtedy widać, co jest wspólne. Sandi Metz zwraca uwagę, że powtórzenie jest tańsze niż zła abstrakcja. Abstrakcja, która łączy reguły zmieniające się niezależnie, z czasem obrasta parametrami i warunkami, a wtedy lepiej ją z powrotem rozdzielić.

<p class="ref">S. Metz, „The Wrong Abstraction” (2016)</p>

---

## 7.5. Poziom abstrakcji w metodzie

Zasada jednego poziomu abstrakcji (Single Level of Abstraction Principle) wymaga, żeby wszystkie instrukcje metody działały na tym samym poziomie szczegółowości. Metoda opisująca przebieg operacji („sprawdź dane, uporządkuj, sformatuj”) nie powinna jednocześnie zawierać szczegółów jednego z kroków, na przykład sposobu formatowania daty.

Kent Beck nazywa metodę spełniającą tę zasadę metodą złożoną (Composed Method). Składa się ona z wywołań innych metod, których nazwy opisują cel każdego kroku. Czytelnik poznaje przebieg całej operacji z jednej krótkiej metody i przechodzi do szczegółów tylko tego kroku, który go interesuje.

Długość metody jest objawem, a nie przyczyną problemu. Metoda licząca dziesięć linii może mieszać trzy poziomy abstrakcji, a metoda licząca trzydzieści linii może konsekwentnie trzymać się jednego.

<p class="ref">K. Beck, „Smalltalk Best Practice Patterns” (Composed Method)</p>

---

## 7.5. Podział długiej metody (Break Method)

Podział długiej metody to seria wyodrębnień (punkt 4.1), po której metoda pierwotna zawiera tylko wywołania kolejnych kroków.

```java
public String build(List<Entry> entries) {
    List<Entry> valid = validated(entries);
    List<Entry> ordered = ordered(valid);
    return formatted(ordered);
}
```

1. Wybierz fragment o najmniejszej liczbie danych wejściowych i jednym wyniku.
2. Wyodrębnij go do metody, której nazwa opisuje cel, a nie sposób działania.
3. Uruchom testy i powtórz dla następnego fragmentu.
4. Usuń zmienne pośrednie, które przestały być potrzebne (Inline Variable, punkt 4.3).

Jeżeli etapy operują na różnych strukturach danych, stosuje się podział na fazy (Split Phase). Pierwsza faza przekształca dane wejściowe w strukturę pośrednią, a druga pracuje wyłącznie na niej. Fazy można wtedy testować niezależnie.

---

## 7.5. Wyodrębnianie bez zmiany zachowania

Przenoszony fragment kopiuje się dosłownie. Pozornie równoważne uproszczenia zmieniają zachowanie. Zastąpienie pętli kopiującej wywołaniem `List.copyOf` sprawia, że element `null` powoduje wyjątek, a wyniku nie można modyfikować. Sortowanie listy otrzymanej od klienta zamiast jej kopii zmienia dane klienta. Jeśli takie zmiany są potrzebne, wykonuje się je osobno.

Nazwa wyodrębnionej metody powinna opisywać cel kroku (`ordered`), a nie jego implementację (`sortByDateThenName`). Trudność ze znalezieniem nazwy zwykle oznacza, że fragment obejmuje więcej niż jeden krok albo tylko część kroku.

Podział można też przeprowadzić zbyt daleko. Wiele metod jednoliniowych zmusza czytelnika do przechodzenia między nimi i rozprasza logikę. Krok wyodrębnia się, gdy ma własną nazwę w języku dziedziny albo gdy ukrywa szczegół nieistotny dla przebiegu całej operacji.

---

## 7.6. Zlepki danych i obsesja typów prostych

Zlepek danych (Data Clump) to grupa wartości, które występują razem w wielu sygnaturach metod, polach klas i wywołaniach, na przykład data początkowa i końcowa okresu albo kwota i waluta. Grupa odpowiada pojęciu z dziedziny, które nie ma w kodzie własnego typu.

Obsesja typów prostych (Primitive Obsession) to zapisywanie pojęć dziedziny za pomocą typów wbudowanych: kwoty jako `double`, adresu e-mail jako `String`, statusu jako liczby całkowitej.

```java
BigDecimal revenue(String accountId, LocalDate from, LocalDate to, String currency);
BigDecimal costs(String accountId, LocalDate from, LocalDate to, String currency);
```

Argumenty tego samego typu można zamienić miejscami bez błędu kompilacji. Sprawdzanie poprawności, na przykład czy `from` nie jest późniejsze niż `to`, jest powtarzane w każdej metodzie albo pomijane. Operacje na pojęciu, takie jak liczba dni w okresie, są rozproszone po klasach, które z niego korzystają.

---

## 7.6. Obiekt parametrów (Introduce Parameter Object)

```java
public record Period(LocalDate from, LocalDate to) {        // stan po kroku 5
    public Period {
        if (from.isAfter(to)) throw new IllegalArgumentException("from is after to");
    }
    public long days() { return ChronoUnit.DAYS.between(from, to) + 1; }
}

BigDecimal revenue(String accountId, Period period, String currency);
```

1. Utwórz typ dla zlepka danych, początkowo bez sprawdzania poprawności.
2. Dodaj metody przyjmujące nowy typ. Dotychczasowe sygnatury delegują do nich i zostają oznaczone jako przestarzałe.
3. Przełączaj klientów pojedynczo. Ostrzeżenia kompilatora o użyciu przestarzałych metod wskazują pozostałe miejsca.
4. Przenieś do nowego typu operacje, które dotyczą wyłącznie jego danych, na przykład `days()`.
5. W osobnym kroku dodaj sprawdzanie poprawności w konstruktorze.

---

## 7.6. Obiekt wartości i moment sprawdzania danych

Obiekt parametrów wnosi najwięcej, gdy staje się obiektem wartości, czyli obiektem niezmiennym, porównywanym według zawartości, a nie tożsamości (punkt 4.6). Jeżeli dodatkowo odrzuca niepoprawne dane już w konstruktorze, niepoprawny okres nie może zostać utworzony, a metody przyjmujące `Period` nie muszą sprawdzać jego poprawności.

Alexis King opisała to podejście jako zasadę „parse, don't validate”. Dane sprawdza się raz, przy wejściu do systemu, przekształcając je w typ, którego istnienie gwarantuje poprawność. Dalszy kod posługuje się tym typem zamiast surowych wartości.

Przeniesienie sprawdzania do konstruktora zmienia jednak kontrakt. Wyjątek pojawia się w chwili tworzenia obiektu, a więc także w metodach, które wcześniej niepoprawnych danych nie sprawdzały. Dlatego jest to osobny krok z testami, które opisują nowy moment zgłaszania błędu.

Składowe publicznego rekordu należą do interfejsu programistycznego, bo kompilator generuje dla nich publiczne metody dostępu. Zmiana ich nazw wymaga zmian u klientów, a gdy rekord jest serializowany, także zmiany formatu danych.

<p class="ref">A. King, „Parse, don't validate” (2019)</p>

---

## 7.7. Zagnieżdżone warunki i zasada jednego wyjścia

Antywzorzec strzałki (Arrowhead) to metoda, w której kolejne warunki są zagnieżdżone w sobie, a właściwe działanie metody leży na najgłębszym poziomie wcięcia. Kształt wcięć przypomina grot strzały.

```java
String result;
if (account != null) {
    if (account.isActive()) {
        if (amount > 0) {
            if (amount <= account.balance()) { account.withdraw(amount); result = "OK"; }
            else { result = "INSUFFICIENT_FUNDS"; }
        } else { result = "INVALID_AMOUNT"; }
    } else { result = "INACTIVE"; }
} else { result = "NO_ACCOUNT"; }
log.add(result);
return result;
```

Taka postać często wynika z zasady jednego punktu wyjścia z funkcji (single entry, single exit), pochodzącej z programowania strukturalnego. W językach bez automatycznego zarządzania zasobami jedno wyjście ułatwiało zwolnienie pamięci i zamknięcie plików. W językach z `finally` i `try-with-resources` to uzasadnienie straciło znaczenie, ale koszt pozostał: żeby ustalić, kiedy wykona się dana instrukcja, czytelnik musi złożyć warunki z kilku poziomów.

---

## 7.7. Spłaszczenie „strzałki” (Remove Arrowhead Antipattern)

Klauzula strażnicza (guard clause) sprawdza przypadek szczególny na początku metody i od razu ją kończy. Zastąpienie zagnieżdżonych warunków klauzulami strażniczymi (Fowler: Replace Nested Conditional with Guard Clauses) sprawia, że każdy przypadek szczególny jest opisany osobno, a podstawowa ścieżka znajduje się na końcu metody, bez wcięć.

```java
public String withdraw(Account account, long amount) {
    String result = attempt(account, amount);
    log.add(result);                                 // wykonywane dla każdego wyniku
    return result;
}
private String attempt(Account account, long amount) {
    if (account == null) return "NO_ACCOUNT";
    if (!account.isActive()) return "INACTIVE";
    if (amount <= 0) return "INVALID_AMOUNT";
    if (amount > account.balance()) return "INSUFFICIENT_FUNDS";
    account.withdraw(amount);
    return "OK";
}
```

Warunki odwraca się pojedynczo, zaczynając od zewnętrznego, i uruchamia testy po każdym kroku. Odwrócenie warunku złożonego wymaga praw De Morgana (zaprzeczeniem `a && b` jest `!a || !b`), a odwrócenie porównania wymaga operatora przeciwnego: zaprzeczeniem `x <= y` jest `x > y`.

---

## 7.7. Kolejność warunków i kod na końcu metody

Kolejność klauzul strażniczych określa, który błąd zostanie zgłoszony, gdy dane naruszają kilka warunków jednocześnie. Dla nieaktywnego konta i ujemnej kwoty pierwotna metoda zwraca `INACTIVE`. Po zamianie kolejności strażników zwróciłaby `INVALID_AMOUNT`. Zachowanie tej kolejności jest częścią refaktoryzacji.

Instrukcje umieszczone na końcu metody pierwotnej wykonywały się dla każdej ścieżki. Wczesny `return` w tej samej metodzie by je pominął. Dlatego przed spłaszczeniem wydziela się część decyzyjną do osobnej metody, a instrukcje końcowe pozostawia w metodzie wywołującej.

Ręczne odwracanie warunków jest częstym źródłem błędów na granicach przedziałów. Zastąpienie `<=` przez `>=` zamiast `>` przenosi przypadek równości do niewłaściwej gałęzi, czego testy bez przypadku granicznego nie wykryją. Bezpieczniej jest użyć operacji Invert If Condition dostępnej w IDE.

Jeżeli warunków jest wiele i każdy prowadzi do innego wyniku, właściwszym rozwiązaniem może być tabela reguł albo polimorfizm (część 6).

---

## 7.8. Projektowanie przez kontrakt

Projektowanie przez kontrakt (Design by Contract) to metoda zaproponowana przez Bertranda Meyera i wbudowana w język Eiffel. Każda operacja jest traktowana jak umowa między klientem, który ją wywołuje, a dostawcą, który ją wykonuje. Umowa składa się z warunków trzech rodzajów.

| Warunek | Znaczenie | Kto odpowiada za jego spełnienie |
| --- | --- | --- |
| warunek wstępny (precondition) | musi być prawdziwy w chwili wywołania | klient |
| warunek końcowy (postcondition) | operacja gwarantuje jego prawdziwość po zakończeniu | dostawca |
| niezmiennik klasy (class invariant) | jest prawdziwy przed i po każdej operacji publicznej | klasa |

Dla konta bankowego warunkiem wstępnym wypłaty jest dodatnia kwota, warunkiem końcowym zmniejszenie salda dokładnie o tę kwotę, a niezmiennikiem nieujemne saldo.

Umowa określa, po której stronie leży błąd. Naruszenie warunku wstępnego oznacza błąd w kodzie klienta. Naruszenie warunku końcowego lub niezmiennika oznacza błąd w implementacji klasy.

<p class="ref">B. Meyer, „Object-Oriented Software Construction”, wyd. 2, rozdz. 11</p>

---

## 7.8. Kontrole kontraktu (Introduce Design by Contract Checks)

Java nie ma wbudowanych kontraktów, dlatego warunki zapisuje się jako jawne kontrole. Metody pomocnicze `require` i `ensure` rzucają wyjątek, gdy warunek jest fałszywy, a jego typ wskazuje stronę odpowiedzialną za błąd: `require` rzuca `IllegalArgumentException` (naruszenie warunku wstępnego), a `ensure` rzuca `IllegalStateException` (naruszenie warunku końcowego lub niezmiennika). W bibliotece standardowej Javy `IllegalStateException` oznacza zwykle wywołanie w niewłaściwym stanie obiektu, dlatego część zespołów zgłasza naruszenia warunków końcowych i niezmienników jako `AssertionError`.

```java
public void withdraw(long amount) {
    require(amount > 0, "amount must be positive");                        // warunek wstępny
    if (amount > balance) throw new InsufficientFunds(balance, amount);    // przewidziany wynik
    long previous = balance;
    long next = previous - amount;
    ensure(next >= 0, "balance must not be negative");                     // niezmiennik, przed przypisaniem
    balance = next;
    ensure(balance == previous - amount, "balance must drop by amount");   // warunek końcowy
}
```

Kontrole dodaje się w kolejności: warunki wstępne, niezmienniki, warunki końcowe. Pierwsza grupa zmienia zachowanie dla błędnych wywołań, więc trafia do osobnego commita. Pozostałe nie zmieniają zachowania dla poprawnych danych, ale wykrywają błędy wprowadzone przez przyszłe zmiany w momencie, w którym powstają.

---

## 7.8. Naruszenie kontraktu a przewidziany wynik operacji

Brak środków na koncie nie jest naruszeniem kontraktu. Klient nie może go przewidzieć bez wykonania operacji, więc jest to jeden z przewidzianych wyników, zgłaszany wartością zwracaną albo wyjątkiem dziedzinowym. Ujemna kwota wypłaty jest natomiast błędem programisty, którego klient mógł uniknąć. Pomylenie tych kategorii prowadzi albo do wyjątków w zwykłym przebiegu programu, albo do cichego akceptowania błędnych wywołań.

Warunki wstępne i niezmiennik nowego stanu sprawdza się przed zmianą pól. Jeżeli pole zostanie zmienione, a wyjątek rzucony dopiero potem, obiekt pozostaje w stanie naruszającym niezmiennik. Warunek końcowy można sprawdzić dopiero po zmianie.

Instrukcja `assert` w Javie działa tylko wtedy, gdy maszynę wirtualną uruchomiono z opcją `-ea`. Domyślnie asercje są wyłączone, a w środowisku produkcyjnym zwykle się ich nie włącza, więc nie chronią publicznego interfejsu.

Kontrakty obowiązują także przy dziedziczeniu. Zgodnie z zasadą podstawienia Liskov (punkt 3.2) podklasa może osłabić warunki wstępne i wzmocnić warunki końcowe, ale nie odwrotnie, i musi zachować niezmienniki klasy bazowej.

---

## 7.9. Zaprzeczenia w nazwach i warunkach

Każde zaprzeczenie w warunku wymaga od czytelnika dodatkowej operacji logicznej. Gdy zaprzeczenie dotyczy nazwy, która sama jest przecząca, jak w `!user.isNotActive()`, czytelnik musi wykonać dwie operacje, żeby ustalić, że chodzi o aktywnego użytkownika. W warunkach złożonych z kilku takich wyrażeń łatwo o pomyłkę, także podczas przeglądu kodu.

Dlatego pojęcia nazywa się w formie twierdzącej: `isActive`, `isExpired`, `isEmpty`. Zaprzeczenie zapisuje się w miejscu użycia, gdzie jest widoczne bezpośrednio. Wyjątkiem są pojęcia, które w języku dziedziny mają formę przeczącą, na przykład faktura nieopłacona. Nazwa w kodzie powinna wtedy odpowiadać nazwie używanej przez użytkowników systemu.

Para metod o przeciwnym znaczeniu, takich jak `isExpired` i `isNotExpired`, oznacza dwie definicje tej samej reguły. Jeżeli obie mają własną implementację, z czasem mogą zacząć się różnić. Jedna z nich powinna być zdefiniowana przez drugą albo usunięta.

Warunki złożone upraszcza się prawami De Morgana: `!(a || b)` jest równoważne `!a && !b`, a `!(a && b)` jest równoważne `!a || !b`.

---

## 7.9. Usunięcie podwójnego zaprzeczenia (Remove Double Negative)

```java
if (!user.isNotActive() && !coupon.isNotExpired(today)) { ... }     // przed
if (user.isActive() && coupon.isExpired(today)) { ... }            // po
```

1. Dodaj metodę o nazwie twierdzącej, która początkowo zwraca zaprzeczenie dotychczasowej: `isExpired(d)` zwraca `!isNotExpired(d)`.
2. Zastępuj wywołania pojedynczo: `!coupon.isNotExpired(today)` staje się `coupon.isExpired(today)`, a wywołanie bez zaprzeczenia staje się `!coupon.isExpired(today)`.
3. Przenieś implementację reguły do nowej metody, a starą usuń operacją Safe Delete.
4. Jeżeli przeczącą nazwę ma pole (`notActive`), zmień jego nazwę i odwróć znaczenie we wszystkich miejscach zapisu i odczytu pola.

Kroki 1-3 nie zmieniają zachowania i każdy z nich można sprawdzić testami. Krok 4 dotyka wszystkich miejsc, w których pole jest ustawiane lub odczytywane, i wymaga szczególnej uwagi, opisanej na następnym slajdzie.

---

## 7.9. Odwracanie znaczenia bez błędów

Nowa metoda musi być dokładnym zaprzeczeniem starej, również na granicach przedziałów. Jeżeli `isNotExpired(d)` ma postać `!d.isAfter(validUntil)`, kupon jest ważny w ostatnim dniu, a `isExpired(d)` musi mieć postać `d.isAfter(validUntil)`. Zapis `!d.isBefore(validUntil)` przesunąłby granicę o jeden dzień.

Zmiana nazwy pola z `notActive` na `active` bez odwrócenia przechowywanej wartości przechodzi kompilację i odwraca znaczenie danych w całym systemie. Zmianę nazwy i odwrócenie wartości wykonuje się razem.

Typ `Boolean`, w odróżnieniu od `boolean`, może mieć wartość `null`, a operator `!` zastosowany do `null` zgłasza `NullPointerException`. Przed odwróceniem trzeba ustalić, co oznacza brak wartości i czy jej znaczenie zostanie zachowane.

Jeżeli pole jest zapisywane w bazie danych albo w komunikatach JSON, zmiana nazwy i znaczenia jest zmianą formatu danych. Przeprowadza się ją jako migrację z okresem przejściowym, według schematu rozszerz i zwęź (punkt 8.6).

---

## 7.10. Klasa Bóg: definicja i rozpoznawanie

Klasa Bóg (God Class), opisana przez Arthura Riela, skupia większość logiki systemu albo jego dużego obszaru, a pozostałe klasy pełnią przy niej rolę pojemników na dane. Długość klasy jest objawem, ale nie definicją.

Michele Lanza i Radu Marinescu proponują rozpoznawać klasę Bóg na podstawie trzech metryk łącznie:

| Metryka | Znaczenie | Wartość wskazująca problem |
| --- | --- | --- |
| WMC (Weighted Method Count) | suma złożoności cyklomatycznej metod klasy | bardzo wysoka |
| TCC (Tight Class Cohesion) | odsetek par metod korzystających ze wspólnych pól | niższa niż jedna trzecia |
| ATFD (Access To Foreign Data) | liczba atrybutów innych klas używanych bezpośrednio lub przez akcesory | więcej niż kilka |

Klasa o wysokiej złożoności, niskiej spójności i intensywnie korzystająca z cudzych danych łączy wiele odpowiedzialności. Zmienia się przy prawie każdym zgłoszeniu, jest źródłem konfliktów przy scalaniu i nie da się jej przetestować bez budowania dużej części systemu.

<p class="ref">A. Riel, „Object-Oriented Design Heuristics”; M. Lanza, R. Marinescu, „Object-Oriented Metrics in Practice”</p>

---

## 7.10. Przepisanie a stopniowy podział

Wobec klasy Bóg naturalnym odruchem jest napisanie jej od nowa. Takie przedsięwzięcie jest jednak obarczone dużym ryzykiem. Stara klasa zawiera reguły i poprawki gromadzone latami, często nieopisane w żadnej dokumentacji, a nowa implementacja odtwarza tylko te, o których wiedzą jej autorzy. W trakcie przepisywania stara klasa nadal się zmienia, więc nowa musi nadrabiać zaległości. Korzyść pojawia się dopiero po zakończeniu całej pracy, a termin zakończenia trudno przewidzieć.

Alternatywą jest stopniowy podział, czyli seria niezależnych kroków, z których każdy wydziela z klasy jedną spójną część, na przykład cały cennik albo całą obsługę powiadomień. Każdy krok kończy się działającym systemem, który można wdrożyć. Klasa pierwotna pozostaje fasadą o niezmienionym interfejsie publicznym i deleguje wywołania do nowych klas, więc jej klienci nie wymagają zmian.

<p class="ref">J. Spolsky, „Things You Should Never Do, Part I” (2000), analiza przepisania przeglądarki Netscape</p>

---

## 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes)

1. Zabezpiecz klasę testem charakteryzującym (punkt 2.7), który rejestruje pełne zachowanie: wyniki, zmiany stanu i skutki uboczne wraz z ich kolejnością.
2. Wybierz jedną spójną część klasy. Najlepszym kandydatem jest część, której dotyczy najbliższa planowana zmiana i która ma najmniej powiązań z resztą.
3. Wydziel ją do nowej klasy (Extract Class, Move Method, Move Field, punkty 4.5 i 4.6), przenosząc kod bez zmian. Metody klasy pierwotnej delegują do nowej klasy.
4. Uruchom test charakteryzujący. Wynik musi być identyczny jak przed zmianą.
5. Powtarzaj kroki 2-4 dla kolejnych części, dopóki przynosi to korzyść.

Dane przechowywane w strukturach bez typu, takich jak tablice `Object[]` albo mapy z kluczami tekstowymi, zastępuje się klasami na wczesnym etapie. Od tego momentu dostęp do pól kontroluje kompilator, co ułatwia wszystkie dalsze kroki.

---

## 7.10. Zakres i zakończenie podziału

Każdy krok przenosi kod bez zmian. Jeżeli przy wydzielaniu cennika zmieni się jednocześnie typ kwot z `double` na `BigDecimal`, wyniki mogą się różnić o grosze, a test charakteryzujący nie wskaże, czy różnica wynika z przeniesienia, czy ze zmiany typu. Poprawki wprowadza się w osobnych krokach jako świadome zmiany zachowania.

Kroków podziału nie łączy się z nowymi funkcjami. Commit, który jednocześnie przenosi kod i dodaje regułę, nie pozwala ustalić przyczyny różnicy w zachowaniu.

Podział nie musi obejmować całej klasy. Części, które się nie zmieniają, nie generują kosztów utrzymania i mogą pozostać w dotychczasowej postaci. Podział kończy się, gdy kolejne kroki przestają ułatwiać planowane zmiany.

Podział na poziomie całego systemu, obejmujący pakiety, dane i komunikację między modułami, opisuje część 9.

---

## 7.11. Parametr logiczny jako sygnał sterujący

W klasyfikacji sprzężeń z projektowania strukturalnego (Larry Constantine, Glenford Myers, punkt 3.3) sprzężenie przez sterowanie (control coupling) występuje wtedy, gdy jeden moduł przekazuje drugiemu wartość, która decyduje o tym, którą ścieżką ten drugi pójdzie. Wywołujący musi wtedy znać wewnętrzną logikę wywoływanego. Typowym przykładem jest parametr logiczny, który Martin Fowler nazywa argumentem-flagą (Flag Argument, martinfowler.com).

```java
report.export(data, true, false);
public void export(Data data, boolean compressed, boolean includeHeader) { ... }
```

Wywołanie nie mówi, co oznaczają wartości `true` i `false`, więc czytelnik musi otworzyć deklarację metody. Dwa argumenty tego samego typu można zamienić miejscami bez błędu kompilacji. Każdy parametr logiczny podwaja liczbę ścieżek wykonania: dwa parametry dają cztery warianty, które trzeba przetestować, nawet jeśli niektóre z nich nie mają sensu.

<p class="ref">W. Stevens, G. Myers, L. Constantine, „Structured Design”, IBM Systems Journal, 1974</p>

---

## 7.11. Koniec z flagami w parametrach (Remove Boolean Method Parameters)

Sposób usunięcia flagi zależy od jej roli:

| Rola parametru | Rozwiązanie |
| --- | --- |
| wybiera jeden z wariantów działania | osobne metody o nazwach opisujących wariant |
| opisuje pojęcie z dziedziny, które może mieć więcej wartości | typ wyliczeniowy |
| jest daną pochodzącą od użytkownika | pozostaje wartością logiczną albo jest tłumaczony na typ na granicy systemu |

```java
public enum Header { INCLUDED, EXCLUDED }
report.exportCompressed(data, Header.EXCLUDED);      // dawniej export(data, true, false)
report.exportPlain(data, Header.INCLUDED);           // dawniej export(data, false, true)
```

1. Dodaj nowe metody lub typ obok dotychczasowej metody.
2. Oznacz dotychczasową metodę jako przestarzałą i przełączaj klientów pojedynczo.
3. Gdy kompilator nie zgłasza już użyć przestarzałej metody, usuń ją operacją Safe Delete.

---

## 7.11. Dane logiczne a parametry sterujące

Nie każdy parametr typu `boolean` jest flagą sterującą. Informacja, czy klient wyraził zgodę marketingową, jest daną, którą metoda zapisuje albo przekazuje dalej, a nie poleceniem wyboru algorytmu. Takie dane pozostają wartościami logicznymi. Jeżeli wewnątrz systemu wygodniej posługiwać się typem, tłumaczenie odbywa się w jednym miejscu, na granicy, przez którą dane wchodzą do systemu.

Metoda z trzema parametrami sterującymi ma osiem wariantów, a zastąpienie jej ośmioma metodami nie rozwiązuje problemu. Duża liczba flag zwykle świadczy o tym, że klasa łączy kilka odpowiedzialności, a decyzje powinny zapadać wcześniej, na przykład przez wybór strategii (część 6).

Flaga przekazywana przez kilka kolejnych metod oznacza, że decyzja zapada w niewłaściwym miejscu. Lepiej podjąć ją raz i przekazać dalej obiekt reprezentujący wybrany wariant.

W bibliotece używanej przez zewnętrznych klientów usunięcie metody łamie zgodność źródłową i binarną. Koniec okresu przejściowego ogłasza się wtedy z wyprzedzeniem, zwykle razem z nową wersją główną zgodnie z wersjonowaniem semantycznym.

---

## 7.12. Prawo Demeter i ukrywanie delegata

Prawo Demeter (Law of Demeter), sformułowane w 1987 roku w ramach projektu Demeter na Northeastern University, ogranicza zbiór obiektów, z którymi może komunikować się metoda. Metoda `m` obiektu `o` powinna wywoływać wyłącznie metody samego obiektu `o`, parametrów metody `m`, obiektów utworzonych w `m` oraz pól obiektu `o`.

Wywołanie `order.customer().address().city()` narusza tę zasadę, ponieważ metoda zna strukturę trzech obiektów. Każda zmiana tej struktury wymaga zmiany u wszystkich klientów, którzy ją przechodzą.

Refaktoryzacja ukrycia delegata (Hide Delegate) dodaje do obiektu metodę, która sama wykonuje przejście, na przykład `order.deliveryCity()`. Klient przestaje znać strukturę obiektów, a jej zmiana jest ograniczona do jednej klasy.

<p class="ref">K. Lieberherr, I. Holland, „Assuring Good Style for Object-Oriented Programs”, IEEE Software, 1989</p>

---

## 7.12. Usunięcie pośrednika (Remove Middle Man)

Ukrywanie delegata stosowane zbyt często prowadzi do powstania pośrednika (Middle Man), czyli klasy, której większość metod jedynie przekazuje wywołania do innego obiektu z tymi samymi argumentami. Każda nowa operacja delegata wymaga wtedy dodania metody w pośredniku, a czytelnik musi przejść przez dwie klasy, żeby zobaczyć działanie.

```java
public class CustomerService {
    public String name(long id)  { return repository.name(id); }
    public String email(long id) { return repository.email(id); }
    public int orders(long id)   { return repository.orders(id); }
}
```

Usunięcie pośrednika jest operacją odwrotną do ukrycia delegata: klienci zaczynają korzystać bezpośrednio z delegata. Właściwy kierunek zależy od tego, który z nich w danym momencie zmniejsza koszt zmian, i w czasie życia kodu może się zmieniać.

1. Dla każdej metody pośrednika sprawdź, czy wyłącznie przekazuje wywołanie.
2. Dodatkowe zachowanie przenieś do klientów, którzy go potrzebują, albo do delegata.
3. Przełączaj klientów na delegata pojedynczo.
4. Usuń pośrednika, gdy nie ma już klientów.

---

## 7.12. Zadania, które może pełnić pośrednik

Klasa, której prawie wszystkie metody delegują 1:1, może mimo to pełnić zadania niewidoczne na pierwszy rzut oka:

- sprawdzanie uprawnień i otwieranie transakcji,
- rejestrowanie wywołań, pomiar czasu i ponawianie nieudanych operacji,
- tłumaczenie wyjątków na wartości, na przykład braku rekordu na wartość domyślną,
- przechowywanie wyników w pamięci podręcznej.

Usunięcie pośrednika bez przeniesienia tych zadań zmienia zachowanie systemu. Każde z nich trzeba przenieść albo świadomie z niego zrezygnować w osobnej zmianie.

Pośrednik bywa też potrzebny jako fasada na granicy modułu. Ukrywa wtedy wewnętrzną budowę modułu przed klientami (punkt 9.3), a jego usunięcie odsłoniłoby szczegóły, które powinny pozostać ukryte. Może również pełnić rolę szwu w testach (punkt 7.1).

---

## 7.13. Zmienna wyniku i flagi sterujące pętlą

Metody pisane zgodnie z zasadą jednego wyjścia przechowują wynik w zmiennej, której wartość jest ustalana w różnych miejscach i zwracana na końcu. Pętle wyszukujące korzystają z dodatkowej flagi, która kończy przeszukiwanie po znalezieniu wyniku.

```java
String result = null;
boolean found = false;
int i = 0;
while (!found && i < items.size()) {
    checked++;                                       // pole: liczba sprawdzonych elementów
    if (items.get(i).matches(query)) { result = items.get(i).id(); found = true; }
    i++;
}
return Optional.ofNullable(result);
```

Żeby ustalić, jaką wartość zwróci metoda, czytelnik musi prześledzić wszystkie instrukcje, które mogą zmienić zmienną wyniku, aż do końca metody. Warunek pętli łączy przy tym dwie niezależne informacje: czy pozostały elementy do sprawdzenia i czy wynik został już znaleziony.

---

## 7.13. Natychmiastowy zwrot wyniku (Return ASAP)

Natychmiastowy zwrot polega na zakończeniu metody instrukcją `return` w miejscu, w którym wynik jest już ostateczny. Znikają wtedy zmienna wyniku i flaga sterująca pętlą, a czytelnik wie, że po tej instrukcji wynik nie może się zmienić. Technika jest rozszerzeniem klauzul strażniczych (punkt 7.7) na ścieżkę sukcesu i na pętle.

```java
for (int i = 0; i < items.size(); i++) {
    checked++;                                       // licznik zwiększany przed zwrotem wyniku
    if (items.get(i).matches(query)) return Optional.ofNullable(items.get(i).id());
}
return Optional.empty();
```

1. W miejscu ustalenia ostatecznego wyniku zastąp przypisanie i ustawienie flagi instrukcją `return`.
2. Usuń flagę z warunku pętli. Pętlę z ręcznie zwiększanym indeksem można wtedy zapisać jako `for`.
3. Usuń zmienną wyniku, a końcowy `return` zastąp wartością oznaczającą brak wyniku.

---

## 7.13. Ograniczenia natychmiastowego zwrotu

Instrukcje, które w pierwotnej metodzie wykonywały się dla każdego wyniku, nie mogą zostać pominięte przez wcześniejszy `return`. Licznik w przykładzie musi zostać zwiększony przed instrukcją `return`, w przeciwnym razie pominie element, który okazał się wynikiem. Czynności wykonywane po pętli, takie jak zapis do dziennika albo zwolnienie blokady, przenosi się do metody wywołującej albo do bloku `finally`, którego `return` wewnątrz `try` nie pomija. Blok `finally` wykonuje się jednak także po wyjątku, czego pierwotny kod nie robił.

Zastąpienie pętli strumieniem (`stream().filter().findFirst()`) jest osobną zmianą. W strumieniu trudno zachować skutki uboczne, takie jak licznik, a `findFirst` zgłasza `NullPointerException`, gdy wybrana wartość jest równa `null`.

Wiele instrukcji `return` rozproszonych w długiej metodzie również utrudnia jej zrozumienie. W takim przypadku najpierw dzieli się metodę (punkt 7.5), a natychmiastowy zwrot stosuje w krótszych metodach, które powstały z podziału.

---

## 7. Dobór techniki do objawu

Objawy widoczne w pojedynczej metodzie i w jej wywołaniach:

| Objaw | Technika |
| --- | --- |
| klasy nie da się uruchomić w teście | 7.1 rozerwanie zależności |
| długa metoda, której etapy przekazują sobie pojedyncze wartości | 7.5 podział metody |
| długa metoda z wieloma zmiennymi modyfikowanymi w kilku etapach | 7.2 obiekt metody |
| głęboko zagnieżdżone warunki | 7.7 spłaszczenie warunków |
| wynik przechowywany w zmiennej i fladze do końca metody | 7.13 natychmiastowy zwrot |
| zaprzeczenia w nazwach i warunkach | 7.9 usunięcie podwójnego zaprzeczenia |
| wartości `true` i `false` w wywołaniach | 7.11 usunięcie flag |

---

## 7. Dobór techniki do objawów w klasach i regułach

Objawy dotyczące podziału zadań między klasy i miejsca, w którym zapisano reguły:

| Objaw | Technika |
| --- | --- |
| metoda zmieniana na zlecenie różnych działów | 7.3 podział odpowiedzialności |
| klasa skupiająca większość logiki obszaru | 7.10 stopniowy podział klasy Bóg |
| ta sama reguła w kilku miejscach | 7.4 usunięcie powtórzeń |
| te same parametry w wielu sygnaturach | 7.6 obiekt parametrów |
| błędne wywołania psują stan obiektu bez zgłoszenia błędu | 7.8 kontrole kontraktu |
| łańcuch wywołań przechodzący przez kilka obiektów | 7.12 ukrycie delegata |
| klasa, która tylko przekazuje wywołania | 7.12 usunięcie pośrednika |

---

<!-- _class: part -->
# Część 8. Strategie i dobre praktyki

Prowadzenie dużych zmian w działającym systemie i w zespole

---

## 8. Zakres części

Część 7 dotyczyła przekształceń pojedynczych metod i klas. Ta część dotyczy zmian, które obejmują większe fragmenty systemu, trwają tygodnie albo miesiące i są prowadzone w czasie, gdy system działa produkcyjnie, a nad kodem pracuje wiele osób. W takich warunkach o powodzeniu decyduje nie tylko poprawność kodu, ale też sposób wdrażania, uzgadniania i dokumentowania zmian.

| Punkt | Zagadnienie |
| --- | --- |
| 8.1 | wymiana dużego fragmentu systemu bez przepisywania go od zera |
| 8.2 | zakres porządków wykonywanych przy okazji zwykłych zadań |
| 8.3 | uzgadnianie zmian w zespole i dzielenie ich na części możliwe do przejrzenia |
| 8.4 | dokumentowanie decyzji i utrzymywanie zgodności dokumentacji z kodem |
| 8.5 | narzędzia kontroli jakości i granice tego, co każde z nich wykrywa |
| 8.6 | wdrażanie zmian w sposób, który ogranicza skutki błędu i pozwala go cofnąć |

---

## 8.1. Zmiana przyrostowa a przepisanie systemu

Przepisanie systemu polega na zbudowaniu nowej wersji obok starej i zastąpieniu jej w jednym momencie. Przez cały okres budowy praca nie przynosi korzyści użytkownikom. Stary system nadal się zmienia, więc nowy musi nadrabiać zaległości. Reguły biznesowe, które nie zostały nigdzie opisane, ujawniają się dopiero po przełączeniu, kiedy ich brak zauważają użytkownicy. Kryteria wyboru między przepisaniem a refaktoryzacją opisuje punkt 1.7.

Zmiana przyrostowa zastępuje stary system po kawałku. Każdy krok trafia na produkcję, ukryte reguły wychodzą na jaw wcześnie i w małej skali, a kierunek prac można zmienić bez utraty wykonanej pracy. Cztery techniki pozwalają prowadzić zmianę w ten sposób:

| Technika | Miejsce działania | Zastosowanie |
| --- | --- | --- |
| gałąź w kodzie (Branch by Abstraction) | wewnątrz aplikacji | wymiana komponentu, biblioteki, algorytmu |
| figowiec dusiciel (Strangler Fig) | na granicy systemu | przejmowanie kolejnych operacji starego systemu |
| weryfikacja w cieniu (Parallel Run) | obok istniejącej implementacji | sprawdzenie, czy nowa implementacja daje te same wyniki |
| rozszerz i zwęź (Expand and Contract) | w danych i kontraktach | zmiana formatu danych bez przerwy w działaniu (punkt 8.6) |

---

## 8.1. Wdrożenie, wydanie i ciągła integracja

Wdrożenie (deployment) to umieszczenie nowej wersji kodu w środowisku produkcyjnym. Wydanie (release) to udostępnienie zmiany użytkownikom. W prostym modelu obie czynności zachodzą jednocześnie. Techniki z tej części rozdzielają je: kod nowej funkcji może zostać wdrożony w stanie wyłączonym i udostępniony później, stopniowo albo tylko części użytkowników.

Rozdzielenie wdrożenia i wydania pozwala umieszczać w głównej gałęzi kod niedokończonych funkcji. Umożliwia to ciągłą integrację w jej pierwotnym znaczeniu, opisanym w programowaniu ekstremalnym: każdy programista integruje swoje zmiany z główną gałęzią co najmniej raz dziennie. Ściśle z nią związana jest praca na głównej gałęzi (trunk-based development), w której zmiany trafiają do głównej gałęzi bezpośrednio albo przez gałęzie istniejące najwyżej kilka dni.

Alternatywą jest długo żyjąca gałąź w systemie kontroli wersji. Im dłużej gałąź istnieje, tym bardziej różni się od gałęzi głównej, w której w tym czasie pracują inni. Koszt scalenia rośnie, konflikty dotyczą kodu, którego autorzy już nie pamiętają, a integracja i testy całości odbywają się dopiero na końcu, gdy wykrytych problemów nie da się już tanio naprawić.

---

## 8.1. Elementy wspólne technik migracji

Każda technika migracji przyrostowej składa się z tych samych elementów. Przed rozpoczęciem pracy ustala się jawnie każdy z nich.

| Element | Pytanie, na które odpowiada |
| --- | --- |
| szew (punkt 2.8) | w którym miejscu kod wybiera starą albo nową ścieżkę? |
| przełącznik | jak zmienia się ten wybór i kto o tym decyduje? |
| sygnał poprawności | na jakiej podstawie stwierdzimy, że nowa ścieżka działa poprawnie? |
| okno wycofania | do kiedy powrót do starej ścieżki jest bezpieczny? |
| usunięcie elementów przejściowych | kiedy znikną stara ścieżka, przełącznik i kod pomocniczy? |

Ostatni element jest najczęściej pomijany. Migracja nie kończy się w chwili przełączenia na nową ścieżkę, tylko wtedy, gdy z kodu zniknie wszystko, co służyło okresowi przejściowemu. Element przejściowy bez właściciela i warunku usunięcia staje się trwałą częścią systemu i kolejnym źródłem kosztów utrzymania.

---

## 8.1. Gałąź w kodzie (Branch by Abstraction)

Gałąź w kodzie to technika opisana przez Paula Hammanta, w której rozgałęzienie powstaje w programie, a nie w systemie kontroli wersji. Przed komponentem, który ma zostać wymieniony, wprowadza się abstrakcję, zwykle interfejs. Wszyscy klienci korzystają odtąd z abstrakcji i nie wiedzą, która implementacja za nią stoi.

Nowa implementacja powstaje obok starej, w głównej gałęzi repozytorium, ale początkowo nie jest używana. Przełącznik w jednym miejscu decyduje, która implementacja obsługuje wywołania. Dzięki temu nowy kod jest integrowany na bieżąco, stary kod można nadal zmieniać, a przełączenie i powrót wymagają zmiany konfiguracji, a nie scalania gałęzi i ponownego wdrożenia.

Technika jest zastosowaniem zasady odwrócenia zależności (punkt 3.2) rozłożonym w czasie. Najpierw klienci przestają zależeć od konkretnej implementacji, a dopiero potem implementacja zostaje wymieniona.

<p class="ref">P. Hammant, „Introducing Branch By Abstraction” (2007); M. Fowler, „BranchByAbstraction”, martinfowler.com</p>

---

## 8.1. Przebieg i ograniczenia gałęzi w kodzie

```java
public interface TaxCalculator { Money taxFor(Invoice invoice); }
public enum TaxEngine { LEGACY, RULES }

TaxCalculator calculator = switch (config.taxEngine()) {   // przełącznik
    case LEGACY -> new LegacyTaxCalculator();        // dotychczasowy kod przeniesiony bez zmian
    case RULES  -> new RulesTaxCalculator();         // nowa implementacja
};
```

1. Wprowadź abstrakcję i przenieś do implementującej ją klasy dotychczasowy kod, bez wprowadzania poprawek.
2. Przełącz wszystkich klientów na abstrakcję. Do tego momentu zachowanie systemu się nie zmienia.
3. Zbuduj nową implementację i przełącznik ustawiony domyślnie na starą.
4. Przełącz, obserwuj działanie, a po zamknięciu okna wycofania usuń starą implementację i przełącznik.

Abstrakcję projektuje się w typach, których system ma używać docelowo. Interfejs zapisany w typach starego kodu przenosi jego problemy do nowej implementacji. Trzeba też z góry ustalić, co dzieje się ze zmianami reguł w okresie przejściowym: trafiają do obu implementacji albo czekają na koniec migracji. Po usunięciu starej implementacji abstrakcja zwykle zostaje jako szew dla testów i dla przyszłych zmian.

---

## 8.1. Figowiec dusiciel (Strangler Fig)

Figowiec dusiciel to technika opisana przez Martina Fowlera. Jej nazwa pochodzi od roślin, które wyrastają na drzewie żywicielu, stopniowo je oplatają i w końcu zajmują jego miejsce. W systemie informatycznym rolę oplatającej rośliny pełni nowy kod, który przejmuje kolejne funkcje starego systemu, aż stary system przestaje być potrzebny.

Warunkiem zastosowania techniki jest punkt przechwycenia: miejsce, przez które przechodzi każde wywołanie starego systemu i w którym można zdecydować, kto je obsłuży. Może to być fasada w kodzie, serwer pośredniczący HTTP, bramka API albo, w systemach opartych na komunikatach, kolejka.

Przejmuje się pionowe wycinki funkcjonalności, czyli całe operacje (na przykład składanie zamówień), a nie poziome warstwy wszystkich operacji naraz. Każdy przejęty wycinek przynosi korzyść od razu, stary system kurczy się z każdym krokiem, a powrót do starej obsługi danej operacji wymaga zmiany jednej reguły kierowania ruchem.

Gałąź w kodzie wymienia jedną zależność wewnątrz aplikacji, a figowiec przejmuje operacje na granicy systemu.

<p class="ref">M. Fowler, „StranglerFigApplication”, martinfowler.com (2004, pierwotnie pod tytułem „StranglerApplication”)</p>

---

## 8.1. Przebieg i ograniczenia figowca dusiciela

1. Wprowadź punkt przechwycenia, który przekazuje wszystkie wywołania do starego systemu bez zmian, i przełącz na niego klientów.
2. Zbuduj nową obsługę jednej operacji i skieruj do niej ruch tej operacji.
3. Powtarzaj dla kolejnych operacji.
4. Gdy stary system nie obsługuje już żadnego ruchu, a okno wycofania się zamknęło, usuń go.

Punkt przechwycenia powinien wyłącznie kierować ruchem. Jeżeli zaczyna zawierać reguły biznesowe, powstaje trzeci system, który też trzeba utrzymywać.

W okresie przejściowym nowy i stary kod często korzystają z tych samych danych. Format tych danych staje się wtedy wspólnym kontraktem, którego żadna strona nie może zmienić jednostronnie. Przejęta operacja musi też zwracać klientom wyniki w dotychczasowym formacie, bo klienci nie wiedzą o migracji.

Migracja przerwana w połowie pozostawia dwa systemy, które trzeba utrzymywać jednocześnie. Dlatego każda reguła kierowania ruchem powinna mieć właściciela i warunek, po którego spełnieniu stara obsługa zostanie usunięta (punkt 8.4).

---

## 8.1. Weryfikacja w cieniu (Parallel Run)

Testy nowej implementacji obejmują przypadki, które przewidzieli ich autorzy. Ruch produkcyjny zawiera kombinacje danych, których nikt nie przewidział. Weryfikacja w cieniu pozwala sprawdzić nową implementację na rzeczywistym ruchu, zanim jej wyniki dotrą do użytkowników.

Każde żądanie obsługują obie implementacje. Wynik starej, nazywanej autorytatywną, trafia do klienta. Wynik nowej jest tylko porównywany z wynikiem starej, a rozbieżności zapisuje się w raporcie. Błąd lub wyjątek nowej implementacji jest przechwytywany i raportowany, ale nie wpływa na odpowiedź dla klienta.

| Tryb | Implementacja autorytatywna | Cel |
| --- | --- | --- |
| tylko stara | stara | stan wyjściowy i natychmiastowy powrót |
| cień | stara, nowa działa równolegle | zbieranie rozbieżności |
| tylko nowa | nowa | stan docelowy po okresie bez istotnych rozbieżności |

Raport powinien zawierać dane umożliwiające analizę: dane wejściowe, oba wyniki i rodzaj zdarzenia (zgodność, rozbieżność, błąd nowej implementacji). Biblioteką realizującą ten wzorzec jest na przykład Scientist opracowany przez GitHub dla języka Ruby i przeniesiony na inne języki.

<p class="ref">S. Newman, „Monolith to Microservices” (2019)</p>

---

## 8.1. Interpretacja wyników weryfikacji w cieniu

Rozbieżność między implementacjami może mieć kilka przyczyn: błąd w nowej implementacji, błąd w starej implementacji, którego nikt dotąd nie zauważył, regułę biznesową, o której zespół nie wiedział, albo niedeterminizm, na przykład zależność wyniku od bieżącego czasu lub kolejności elementów. Każdą rozbieżność trzeba przypisać do jednej z tych kategorii. Niedeterministyczne różnice odfiltrowuje się, żeby nie przesłaniały rzeczywistych.

Zgodność wyników świadczy o równoważności implementacji dla danych, które wystąpiły w okresie obserwacji, a nie o ich poprawności. Jeżeli obie mają ten sam błąd, raport go nie wykaże.

Okres obserwacji musi objąć reprezentatywny ruch. Tydzień bez rozbieżności niewiele znaczy, jeśli w tym tygodniu nie wystąpiły przypadki rzadkie, ale ważne, takie jak zamknięcie miesiąca czy zwroty. Dlatego mierzy się także, które klasy przypadków przeszły przez weryfikację.

Wywoływanie drugiej implementacji zwiększa czas odpowiedzi i zużycie zasobów. Stosuje się limit czasu dla wywołania w cieniu, wykonywanie go asynchronicznie albo weryfikację tylko części żądań.

---

## 8.1. Operacje ze skutkami ubocznymi w weryfikacji w cieniu

Weryfikacja w cieniu jest bezpieczna tylko dla obliczeń bez skutków ubocznych. Jeżeli nowa implementacja sama zapisuje do bazy, obciąża kartę płatniczą albo wysyła wiadomość, jej uruchomienie w cieniu wykona te operacje drugi raz.

Rozwiązanie opiera się na zasadzie rozdzielenia poleceń i zapytań (Command-Query Separation) Bertranda Meyera: metoda albo zwraca informację, albo zmienia stan, ale nie robi obu rzeczy jednocześnie. Refaktoryzacja rozdzielenia zapytania i modyfikatora (Separate Query from Modifier) dzieli metodę naruszającą tę zasadę na dwie.

Gary Bernhardt opisał pokrewny podział programu na funkcyjny rdzeń i imperatywną powłokę (functional core, imperative shell). Decyzje podejmuje kod bez skutków ubocznych, który zwraca plan działań: odpowiedź dla klienta i listę skutków do wykonania, na przykład zapisów i wiadomości. Cienka warstwa zewnętrzna wykonuje ten plan. Do weryfikacji w cieniu wystarcza wtedy uruchomienie samego rdzenia nowej implementacji.

<p class="ref">B. Meyer, „Object-Oriented Software Construction”, wyd. 2; M. Fowler, „Refaktoryzacja”, wyd. 2 (Separate Query from Modifier); G. Bernhardt, „Functional Core, Imperative Shell”, Destroy All Software (2012)</p>

---

## 8.1. Plan skutków w weryfikacji w cieniu

```java
record PaymentPlan(PaymentResponse response, List<Effect> effects) {}

PaymentResponse handle(Order order) {
    PaymentPlan plan = legacyPlanner.plan(order);        // ścieżka autorytatywna
    try {
        PaymentPlan shadow = newPlanner.plan(order);     // cień: samo obliczenie
        if (!plan.equals(shadow)) report.mismatch(order, plan, shadow);
    } catch (RuntimeException e) {
        report.failure(order, e);                        // błąd cienia nie dotyka klienta
    }
    executor.execute(plan.effects());                    // skutki wykonuje się jeden raz
    return plan.response();
}
```

Oba planery nie mają dostępu do infrastruktury, więc ich wywołanie niczego nie zmienia. Porównuje się całe plany, łącznie z listą zaplanowanych skutków, a wykonuje tylko plan implementacji autorytatywnej. Porównanie metodą `equals` wymaga, żeby odpowiedź i skutki były wartościami, na przykład rekordami.

---

## 8.2. Zasada harcerza (Boy Scout Rule)

Zasada harcerza nawiązuje do wskazania Roberta Baden-Powella, by zostawiać świat trochę lepszym, niż się go zastało. Robert C. Martin przeniósł ją do programowania: kod, który zmienia się w ramach zadania, należy zostawić w nieco lepszym stanie, niż był przed zmianą.

Uzasadnienie wynika z natury długu technicznego. Dług generuje koszty (odsetki, punkt 1.3) tylko w tych miejscach, w których kod jest czytany i zmieniany. Adam Tornhill pokazał na danych z repozytoriów, że zmiany koncentrują się w niewielkiej części kodu. Porządki wykonywane przy okazji zadań trafiają więc automatycznie tam, gdzie przynoszą największą korzyść, i nie wymagają osobnego planowania.

Zasada ma wyraźne granice. Obejmuje tylko kod, którego dotyczy bieżące zadanie, tylko zmiany niezmieniające zachowania i tylko zakres na tyle mały, by nie utrudniać przeglądu właściwej zmiany. Porządki wykraczające poza te granice zgłasza się jako osobne zadania.

<p class="ref">R. C. Martin, „Czysty kod”, rozdz. 1; A. Tornhill, „Your Code as a Crime Scene” (2015)</p>

---

## 8.2. Zakres porządków w ramach zadania

| Mieści się w zasadzie harcerza | Wymaga osobnego zadania |
| --- | --- |
| zmiana nazwy zmiennej lub metody w zmienianym kodzie | zmiana publicznego interfejsu |
| wyodrębnienie metody | zmiana reguły biznesowej |
| usunięcie lokalnego powtórzenia | zmiana formatu danych lub wydruku |
| zastąpienie ręcznej pętli metodą biblioteczną o identycznym działaniu | aktualizacja bibliotek |
| usunięcie martwego kodu w zmienianej klasie | porządki w modułach innych zespołów |

Częstym nadużyciem jest zmiana, która wygląda na porządkową, a zmienia zachowanie, na przykład posortowanie listy na wydruku albo ujednolicenie wielkości liter. Dla użytkownika jest to zmiana funkcji, a w historii repozytorium widnieje jako porządki.

Porządki umieszcza się w osobnym commicie, przed commitem z właściwą zmianą. Recenzent może wtedy ocenić każdy z nich osobno, a w razie problemu można cofnąć właściwą zmianę bez cofania porządków (punkt 8.3).

---

## 8.3. Uzgodnienie zmiany w zespole

Większa refaktoryzacja zmienia kod, za który odpowiada wiele osób. Bez uzgodnienia łatwo o sytuację, w której jeden programista przebudowuje moduł, a drugi w tym samym czasie rozwija go w dotychczasowym stylu. Przed rozpoczęciem pracy zespół powinien znać odpowiedzi na kilka pytań:

- jaki problem zmiana usuwa i po czym będzie wiadomo, że się udało,
- które zachowania są chronione, a co świadomie pozostaje poza zakresem,
- z jakich kroków składa się zmiana i kto jest właścicielem zmienianych obszarów,
- jak zmiana zostanie wdrożona, sprawdzona i w razie potrzeby wycofana,
- kiedy znikną elementy przejściowe.

Forma uzgodnienia zależy od skali. Dla małej zmiany wystarcza opis w zgłoszeniu. Migracja dotycząca kilku zespołów wymaga krótkiego dokumentu z propozycją, omówienia i zapisanej decyzji (punkt 8.4). Programowanie w parach i w grupie dobrze ujawnia ukryte reguły, ale nie zastępuje testów, które je utrwalają.

---

## 8.3. Refaktoryzacja przygotowawcza

> „Spraw, żeby zmiana była łatwa (to może być trudne), a potem wprowadź łatwą zmianę.” Kent Beck

Refaktoryzacja przygotowawcza (preparatory refactoring) to przebudowa kodu wykonywana przed dodaniem nowej funkcji, w celu ułatwienia tej funkcji. Jeżeli nowa reguła wymaga danych, których obecna struktura nie udostępnia, najpierw zmienia się strukturę, nie zmieniając zachowania, a dopiero potem dodaje regułę. Sama reguła sprowadza się wtedy do kilku linii w oczywistym miejscu.

Przygotowanie i nowa funkcja to dwa różne rodzaje pracy, które Beck opisuje jako dwa kapelusze (punkt 2.2). Przygotowanie nie zmienia zachowania, więc jego poprawność potwierdzają niezmienione testy. Nowa funkcja zmienia zachowanie celowo, więc wymaga nowych testów. Umieszczenie obu w jednym commicie odbiera recenzentowi możliwość oceny każdego z nich według właściwych kryteriów.

Jeżeli przygotowanie okazuje się znacznie większe niż sama zmiana, omawia się je w zespole i planuje jako osobne zadanie.

<p class="ref">M. Fowler, „Refaktoryzacja”, wyd. 2, rozdz. 2</p>

---

## 8.3. Commity o jednej intencji

Commit powinien mieć jedną intencję: refaktoryzację, poprawkę błędu albo nową funkcję. Taki podział ma kilka zalet. Recenzent ocenia jeden rodzaj ryzyka naraz. Błędną zmianę można cofnąć bez cofania zmian, które z nią nie są związane. Narzędzie `git bisect`, które wyszukuje commit wprowadzający błąd, wskazuje wtedy jego konkretną przyczynę.

Przykład podziału zmiany polegającej na dodaniu nowej reguły rabatowej, która wymaga daty zamówienia:

| Commit | Intencja | Dowód poprawności |
| --- | --- | --- |
| 1 | wyodrębnienie reguł rabatowych do osobnej metody | testy bez zmian |
| 2 | przekazanie daty zamówienia do metody rabatów | testy bez zmian |
| 3 | dodanie nowej reguły | nowe testy dla przypadków, których dotyczy reguła |

Badanie przeglądów kodu przeprowadzone w firmie Cisco wykazało, że skuteczność wykrywania defektów wyraźnie spada, gdy jednorazowo przegląda się więcej niż 200-400 linii. Liczba linii jest jednak miarą pomocniczą. Automatyczna zmiana nazwy w stu plikach to nadal jedna intencja, łatwa do sprawdzenia.

<p class="ref">J. Cohen, „Best Kept Secrets of Peer Code Review” (SmartBear, 2006)</p>

---

## 8.3. Przegląd kodu (Code Review) przy refaktoryzacji

Opis zmiany przekazywanej do przeglądu odpowiada na pięć pytań: dlaczego zmiana jest potrzebna, co obejmuje i czego nie obejmuje, jakie zachowanie zostaje zachowane, jakie są dowody poprawności oraz jak zmianę wdrożyć i wycofać.

Recenzent refaktoryzacji sprawdza przede wszystkim:

1. czy testy opisują chronione zachowanie i czy powstały przed zmianą struktury,
2. czy w refaktoryzacji nie ukryła się zmiana zachowania, na przykład kolejności skutków, typu wyjątku albo zaokrąglenia,
3. czy nowe granice są uzasadnione: nazwy, kierunek zależności, własność danych,
4. czy wiadomo, kiedy zostanie usunięty kod przejściowy.

Komentarz dotyczy kodu i ryzyka, a nie autora. Dobrze sformułowany komentarz opisuje obserwację, możliwy skutek i propozycję, a także zaznacza, czy blokuje zatwierdzenie zmiany, czy jest sugestią. Spory o kierunek rozwiązuje się w rozmowie, a jej wynik zapisuje.

---

## 8.4. Rodzaje dokumentacji i ich miejsce

Poszczególne rodzaje dokumentacji dezaktualizują się w różnym tempie i odpowiadają na różne pytania. Informacja umieszczona w niewłaściwym miejscu albo szybko traci aktualność, albo nie zostaje znaleziona.

| Miejsce | Co zapisać | Czego nie zapisywać |
| --- | --- | --- |
| nazwy i struktura kodu | co kod robi | historii zmian |
| komentarz | nieoczywisty powód, wymaganie prawne, obejście błędu zewnętrznego | opisu tego, co wynika z kodu |
| test | przykłady zachowania i przypadki graniczne | sposobu implementacji |
| komunikat commita | jeden krok i jego uzasadnienie | listy zmienionych plików |
| opis zgłoszenia zmiany | cel, zakres, dowody, sposób wycofania | samego stwierdzenia, że testy przechodzą |
| zapis decyzji architektonicznej | decyzja o trwałych skutkach i rozważane alternatywy | drobnych decyzji, które łatwo zmienić |
| instrukcja operacyjna | jak wdrożyć, sprawdzić i przywrócić system | uzasadnień projektowych |

---

## 8.4. Zapis decyzji architektonicznej (ADR)

Kod pokazuje, jak system jest zbudowany, ale nie wyjaśnia, dlaczego. Osoba, która za kilka lat zobaczy nietypowe rozwiązanie, nie odróżni świadomej decyzji od przypadku i może je „poprawić”, odtwarzając problem, który rozwiązanie usuwało.

Zapis decyzji architektonicznej (Architecture Decision Record, ADR) to format zaproponowany przez Michaela Nygarda: krótki dokument opisujący jedną decyzję o trwałych skutkach. Zawiera tytuł, status (proponowana, przyjęta, wycofana, zastąpiona), kontekst, czyli problem i ograniczenia, samą decyzję oraz konsekwencje, zarówno korzystne, jak i niekorzystne. Wiele zespołów dodaje do tego wzoru opis rozważanych i odrzuconych możliwości.

Przyjętego zapisu się nie edytuje. Jeżeli decyzja zostaje zmieniona, powstaje nowy zapis, a stary otrzymuje status „zastąpiony przez” z odwołaniem do nowego. Dzięki temu historia decyzji pozostaje kompletna, a każdy zapis opisuje stan wiedzy z chwili, w której decyzję podjęto. Zapisy przechowuje się w repozytorium, obok kodu, którego dotyczą.

<p class="ref">M. Nygard, „Documenting Architecture Decisions” (2011)</p>

---

## 8.4. Zapis decyzji (ADR) i testy architektury

Zapis decyzji nie sprawdza, czy kod jej przestrzega. Reguły, które można wyrazić formalnie, zamienia się więc w testy architektury. Zapis wyjaśnia, dlaczego moduł cennika nie może zależeć od modułu powiadomień, a test sprawdza, czy ta zależność nadal nie istnieje.

```java
@AnalyzeClasses(packages = "com.example")
class ArchitectureTest {
    @ArchTest
    static final ArchRule pricingDoesNotNotify = noClasses()
            .that().resideInAPackage("..pricing..")
            .should().dependOnClassesThat().resideInAPackage("..notification..");
}
```

Neal Ford, Rebecca Parsons i Patrick Kua nazywają takie testy funkcjami przystosowania (fitness functions): automatycznymi sprawdzeniami, które mierzą, czy architektura zachowuje wymagane cechy. W Javie służy do tego biblioteka ArchUnit, w .NET NetArchTest, a w TypeScripcie narzędzia analizujące importy, na przykład dependency-cruiser. Zmiana reguły wymaga nowego zapisu decyzji, a nie samej edycji testu.

<p class="ref">N. Ford, R. Parsons, P. Kua, „Building Evolutionary Architectures” (2017)</p>

---

## 8.4. Dokumentacja żywa

Dokumentacja dzieli się na historyczną i bieżącą. Dokumentacja historyczna, taka jak zapisy decyzji, opisuje stan wiedzy z określonego momentu i z założenia się nie zmienia. Dokumentacja bieżąca, na przykład opis tras w migracji, diagram zależności czy lista punktów końcowych API, opisuje stan obecny i dezaktualizuje się z każdą zmianą kodu.

Dokumentacja bieżąca pisana ręcznie rozchodzi się z kodem, ponieważ nic nie sygnalizuje rozbieżności. Cyrille Martraire opisuje dokumentację żywą (living documentation), która zmienia się razem z kodem. Dwa podstawowe sposoby utrzymania tej zgodności to generowanie dokumentu z kodu, który jest źródłem prawdy, oraz test, który porównuje dokument z kodem i kończy się niepowodzeniem, gdy się różnią.

W migracjach przyrostowych dokumentacja bieżąca powinna obejmować także elementy przejściowe: przełączniki, reguły kierowania ruchem, podwójne zapisy. Dla każdego z nich podaje właściciela i warunek usunięcia.

<p class="ref">C. Martraire, „Living Documentation” (2019)</p>

---

## 8.5. Zakres działania narzędzi kontroli jakości

| Narzędzie | Co sprawdza lub zapewnia | Czego nie obejmuje |
| --- | --- | --- |
| refaktoryzacja automatyczna w IDE | zmianę wszystkich odwołań widocznych w modelu symboli języka | odwołań w konfiguracji, refleksji i u zewnętrznych klientów |
| kompilator z ostrzeżeniami | błędy typów, surowe typy, użycie przestarzałego API | błędów w regułach biznesowych |
| linter (Checkstyle, ESLint) | odstępstwa od przyjętego stylu | błędów logiki |
| analiza statyczna (SpotBugs, SonarQube) | znane wzorce błędów | intencji autora; zgłasza też fałszywe alarmy |
| testy | rozbieżności w sprawdzanych przypadkach | błędów w przypadkach, których testy nie obejmują |
| codemod (np. OpenRewrite) | wszystkie miejsca spełniające wzorzec | skutków zmiany dla dziedziny |

Żadne narzędzie nie wystarcza samodzielnie. Pewność daje połączenie kilku niezależnych sygnałów, z których każdy wykrywa inny rodzaj błędu.

---

## 8.5. Ostrzeżenia kompilatora

Ostrzeżenia kompilatora wskazują konstrukcje, które są poprawne składniowo, ale często prowadzą do błędów. Użycie surowych typów i niesprawdzonych rzutowań może skończyć się wyjątkiem `ClassCastException` w miejscu odległym od przyczyny. Użycie przestarzałego API oznacza kod, który może przestać działać przy jednej z kolejnych aktualizacji. Przejście między gałęziami `case` bez instrukcji `break` bywa zamierzone, ale często jest pomyłką.

Wartość ostrzeżeń zależy od ich liczby. Gdy kompilator zgłasza ich kilkaset, nikt ich nie czyta, a nowe ostrzeżenie ginie wśród starych. Dlatego ostrzeżenia traktuje się jak błędy kompilacji: w Javie opcjami `-Xlint:all -Werror`, w C# ustawieniem `TreatWarningsAsErrors`. Kompilator TypeScriptu nie zgłasza ostrzeżeń, a podobną rolę pełni tryb `strict`, który zamienia wiele luźnych konstrukcji w błędy.

Ostrzeżenie usuwa się przez usunięcie jego przyczyny, a nie przez wyciszenie. Jeżeli konstrukcja jest zamierzona, zapisuje się ją w sposób wyrażający intencję wprost, na przykład wspólną etykietą `case A, B ->` zamiast przechodzenia między gałęziami. Wyciszenie (`@SuppressWarnings`) stosuje się wąsko, z uzasadnieniem, w najmniejszym możliwym zakresie.

---

## 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka

Bramka jakości to automatyczne sprawdzenie, które zatrzymuje budowanie lub scalanie zmian, gdy kod narusza przyjętą regułę. Włączenie bramki w dużym, starym systemie zwykle ujawnia setki naruszeń. Jeżeli wszystkie blokują pracę, zespół traci tygodnie na poprawki albo wyłącza bramkę.

Rozwiązaniem jest zapadka (ratchet), mechanizm, który pozwala na ruch tylko w jednym kierunku:

1. Zapisz stan bazowy, czyli listę wszystkich obecnych naruszeń.
2. Blokuj tylko naruszenia, których nie ma na liście.
3. Usuwaj pozycje z listy w miarę poprawiania kodu. Lista nie może się wydłużać.

Jakość kodu nie może się w ten sposób pogorszyć, a poprawia się stopniowo, zwykle przy okazji zadań (punkt 8.2). Wyjątki od reguł powinny być wąskie i uzasadnione. Adnotacja wyłączająca wszystkie ostrzeżenia dla całej klasy unieważnia bramkę bez śladu w raporcie. Bramka, która często zgłasza fałszywe alarmy albo nie ma właściciela, zostanie w końcu wyłączona.

---

## 8.5. Wykonywalne kryteria jakości

W wielu zespołach kryteria jakości mają postać listy kontrolnej w dokumentacji: testy przechodzą, kompilator nie zgłasza ostrzeżeń, w kodzie dziedziny nie ma wywołań `System.out` ani komentarzy `TODO`, najważniejsze klasy mają testy. Lista, której nic nie sprawdza, nie chroni przed naruszeniami, a daje fałszywe poczucie bezpieczeństwa.

Każde kryterium, które da się sprawdzić automatycznie, powinno mieć postać wykonywalnego sprawdzenia uruchamianego przy każdej zmianie. Dobra bramka ma kilka cech. Zwraca listę naruszeń z miejscem i opisem, a nie samą informację o niepowodzeniu, żeby autor wiedział, co poprawić. Każda reguła ma test, który pokazuje, że reguła rzeczywiście wykrywa naruszenie. Bramka działa szybko i zawsze daje ten sam wynik dla tego samego kodu. Wolna albo niestabilna bramka jest obchodzona.

Reguły dodaje się pojedynczo, zaczynając od tych, których naruszenie jest najbardziej kosztowne, i od razu objętych zapadką.

---

## 8.5. Zmiany masowe i codemody

Codemod to program, który automatycznie przepisuje kod źródłowy. Stosuje się go, gdy ta sama zmiana dotyczy dziesiątek lub setek miejsc, na przykład przy migracji z przestarzałego API.

Wyszukiwanie i zamiana tekstu, także z użyciem wyrażeń regularnych, nie zna składni ani typów języka. Nie odróżnia kodu od komentarzy i literałów tekstowych, łatwo pomija wywołania rozbite na kilka linii i nie odróżnia metody jednej klasy od metody o tej samej nazwie w innej klasie.

```java
billing.charge(account, amount, true, false);     // metoda do migracji
loyalty.charge(account, amount, true, false);     // inna klasa, ta sama nazwa: nie zmieniać
```

Poprawny codemod działa na drzewie składni z rozwiązanymi typami i zmienia wywołanie tylko wtedy, gdy kompilator ustalił, że dotyczy ono konkretnej metody konkretnej klasy. Narzędzia tego typu to OpenRewrite dla Javy, Roslyn dla C# oraz jscodeshift i ts-morph dla TypeScriptu. Codemod powinien być idempotentny, czyli ponowne uruchomienie na przekształconym kodzie nie zmienia niczego. Jego wynik umieszcza się w osobnym commicie, bez ręcznych poprawek, a przypadki niejednoznaczne zgłasza do ręcznej analizy.

---

## 8.6. Ocena ryzyka zmiany

Ryzyko zmiany zależy od prawdopodobieństwa błędu i od jego skutków. Ta sama zmiana nazwy jest drobnostką w narzędziu wewnętrznym i poważnym ryzykiem w module autoryzacji płatności. Skutki błędu zależą od trzech czynników: ilu użytkowników dotknie (zasięg), jak szybko zostanie wykryty i jak szybko można go cofnąć.

| Zagrożenie | Środek zaradczy |
| --- | --- |
| nieznane zachowania starego kodu | testy charakteryzujące, weryfikacja w cieniu |
| błąd dotyka wszystkich użytkowników naraz | wdrożenie etapowe, zaczynając od małej grupy |
| nowa wersja przestaje działać | wyłącznik awaryjny, limity czasu, powrót do starej ścieżki |
| dane zapisane w nowym formacie | migracja rozszerz i zwęź, kopia zapasowa, próba wycofania |
| problem pozostaje niezauważony | pomiary sprzed zmiany, alerty |
| kod przejściowy pozostaje na stałe | właściciel, termin i warunek usunięcia |

Przełącznik w konfiguracji (flaga funkcji, opisana na następnym slajdzie) pozwala wrócić do starej ścieżki kodu, ale nie cofa danych zapisanych przez nową wersję. Dlatego zmiany formatu danych wymagają osobnej techniki, opisanej w dalszej części tego punktu.

---

## 8.6. Flagi funkcji

Flaga funkcji (feature toggle) to mechanizm, który pozwala włączyć albo wyłączyć fragment funkcjonalności bez wdrażania nowej wersji kodu. Pete Hodgson wyróżnia cztery rodzaje flag, różniące się przeznaczeniem i czasem życia:

| Rodzaj | Przeznaczenie | Typowy czas życia |
| --- | --- | --- |
| flaga wydania | ukrycie niedokończonej funkcji, stopniowe udostępnianie | dni lub tygodnie |
| flaga eksperymentu | porównanie wariantów na grupach użytkowników | od godzin do tygodni |
| flaga operacyjna | wyłącznik awaryjny, ograniczanie obciążenia | od dni do lat (wyłączniki awaryjne) |
| flaga uprawnień | funkcja dostępna tylko dla wybranych klientów | lata |

Stała w kodzie nie spełnia tej definicji, ponieważ jej zmiana wymaga nowego wdrożenia. Każda flaga podwaja liczbę możliwych kombinacji ustawień. Testuje się zwykle konfigurację, która ma trafić na produkcję, oraz konfigurację awaryjną z wyłączonymi nowymi funkcjami. Flagi wydania, których nikt nie usunął po zakończeniu wdrożenia, tworzą dług flag: martwe gałęzie kodu, których nikt nie odważy się usunąć. Dlatego flaga wydania otrzymuje właściciela i datę usunięcia już w chwili utworzenia.

<p class="ref">P. Hodgson, „Feature Toggles (aka Feature Flags)”, martinfowler.com (2017)</p>

---

## 8.6. Polityka wdrożenia etapowego

Wdrożenie etapowe udostępnia zmianę stopniowo rosnącej części użytkowników. Decyzję o tym, którą ścieżką obsłużyć danego użytkownika, podejmuje polityka wdrożenia: obiekt zawierający odsetek ruchu, listę użytkowników objętych zmianą niezależnie od odsetka i wyłącznik awaryjny. Polityka podawana z zewnątrz może być testowana, przeglądana i zmieniana bez wdrażania kodu.

```java
public record RolloutPolicy(int percent, Set<String> allowList, boolean killSwitch) {
    public boolean enabledFor(String userId) {
        if (killSwitch) return false;                    // pierwszeństwo przed innymi regułami
        return allowList.contains(userId) || bucket(userId) < percent;
    }

    private static int bucket(String userId) {           // stały koszyk od 0 do 99
        CRC32 crc = new CRC32();
        crc.update(userId.getBytes(StandardCharsets.UTF_8));
        return (int) (crc.getValue() % 100);
    }
}
```

Wyłącznik awaryjny ma pierwszeństwo przed wszystkimi innymi regułami, bo służy do natychmiastowego wycofania zmiany.

---

## 8.6. Stabilny przydział do ścieżki

Przydział użytkownika do ścieżki musi być stabilny. Metoda `bucket` oblicza numer koszyka od 0 do 99 ze stałej funkcji skrótu identyfikatora, tutaj CRC32. Ten sam użytkownik trafia zawsze do tego samego koszyka, niezależnie od serwera i restartu aplikacji. Losowanie przy każdym żądaniu przełączałoby go między ścieżkami, więc raz widziałby nową wersję, a raz starą.

Przy stabilnym przydziale zwiększenie odsetka z 10 do 25 obejmuje zmianą użytkowników z koszyków od 10 do 24 i nie wyłącza jej nikomu, kto już z niej korzystał, bo koszyki od 0 do 9 nadal spełniają warunek.

Jeżeli wszystkie wdrożenia liczą koszyk z samego identyfikatora, każdą nową funkcję jako pierwsi otrzymują ci sami użytkownicy. Dlatego do identyfikatora dołącza się zwykle nazwę wdrażanej funkcji przed obliczeniem skrótu.

---

## 8.6. Kryteria przejścia między etapami

Wdrożenie kanarkowe (canary release) przebiega etapami: najpierw użytkownicy wewnętrzni, potem na przykład 1%, 5%, 25% i 100% ruchu. Na każdym etapie porównuje się pomiary grupy objętej zmianą z grupą, która korzysta ze starej wersji.

Przed rozpoczęciem wdrożenia ustala się:

- które wskaźniki są obserwowane, na przykład odsetek błędów, czas odpowiedzi, liczba nieudanych transakcji,
- wartości progowe, przy których wdrożenie przechodzi do kolejnego etapu, oraz te, przy których zostaje wycofane,
- minimalny czas trwania etapu i minimalną liczbę obsłużonych przypadków,
- osobę, która podejmuje decyzję.

Progi ustalone po obejrzeniu wyników zawsze da się do nich dopasować, dlatego ustala się je wcześniej. Mała próba nie pozwala wykryć rzadkich błędów: błąd występujący raz na tysiąc transakcji z prawdopodobieństwem około 90% nie pojawi się w stu transakcjach. Żeby z 95-procentową pewnością stwierdzić, że częstość błędu jest mniejsza niż jeden na tysiąc, potrzeba około trzech tysięcy poprawnych transakcji. Wynik etapu z niewystarczającą próbą oznacza brak danych, a nie potwierdzenie poprawności.

---

## 8.6. Zgodność danych podczas wdrożenia

Wdrożenie nowej wersji w systemie działającym na kilku serwerach zwykle odbywa się stopniowo, serwer po serwerze. Przez pewien czas stara i nowa wersja programu działają jednocześnie i korzystają z tych samych danych. Każda z nich musi poprawnie odczytać dane zapisane przez drugą.

Wycofanie wdrożenia przywraca poprzednią wersję kodu, ale nie przywraca danych. Jeżeli nowa wersja zapisała dane w formacie, którego stara wersja nie rozumie, wycofanie kodu nie przywraca działania systemu.

Z tego wynika zasada zgodności wstecznej: każda zmiana schematu lub formatu danych musi być zgodna z wersją programu, która działa bezpośrednio przed nią i bezpośrednio po niej. Zmianę, której nie da się wykonać w jednym kroku zgodnym w obie strony, rozkłada się na kilka wdrożeń. Zmiany schematu i zmiany kodu wykonuje się w osobnych wdrożeniach.

Ta sama zasada dotyczy interfejsów używanych przez innych: nowe pole dodaje się obok starego, klienci przechodzą na nowe pole, a stare usuwa się na końcu.

---

## 8.6. Zmiana danych: rozszerz i zwęź (Expand and Contract)

Technika rozszerz i zwęź, nazywana też zmianą równoległą (Parallel Change), rozkłada niezgodną zmianę danych na kroki zgodne wstecz. Przykład: kolumnę `name` z imieniem i nazwiskiem zastępują kolumny `first_name` i `last_name`.

| Krok | Zapis | Odczyt | Powrót do wersji sprzed migracji |
| --- | --- | --- | --- |
| 1. schemat: nowe kolumny, `name` dopuszcza NULL | `name` | `name` | możliwy |
| 2. zapis do obu formatów | `name` i nowe kolumny | `name` | możliwy |
| 3. uzupełnienie starych wierszy | `name` i nowe kolumny | `name` | możliwy |
| 4. przełączenie odczytu | `name` i nowe kolumny | nowe kolumny | możliwy |
| 5. zwężenie: koniec zapisu do `name` | nowe kolumny | nowe kolumny | niemożliwy bez odtworzenia `name` |
| 6. usunięcie kolumny `name` | nowe kolumny | nowe kolumny | niemożliwy |

Do kroku 4 włącznie wersja sprzed migracji znajduje aktualne dane w kolumnie `name`. Krok 1 zmienia tylko schemat, kroki 2 i 4 tylko kod. Krok 6 jest osobną migracją, wykonywaną po usunięciu kodu korzystającego z `name`.

<p class="ref">D. Sato, „ParallelChange”, martinfowler.com (2014)</p>

---

## 8.6. Warunki poprawności migracji rozszerz i zwęź

W krokach od 2 do 4 każdy zapis trafia do obu formatów i musi być atomowy. Gdy oba formaty leżą w jednym wierszu, wystarcza jedno polecenie `INSERT` lub `UPDATE`, a gdy w różnych tabelach, jedna transakcja. Inaczej formaty mogą zacząć się różnić.

Uzupełnianie starych wierszy (backfill) uruchamia się dopiero wtedy, gdy wszystkie działające instancje zapisują oba formaty, bo instancja starej wersji zmieniająca samo `name` zostawia nieaktualne nowe kolumny. Długie uzupełnianie bywa przerywane i wznawiane, więc musi być idempotentne: ponowne przetworzenie wiersza nie może zmienić wyniku. Postęp mierzy się liczbą wierszy, które nadal wymagają przetworzenia. Odczyt przełącza się (krok 4) dopiero wtedy, gdy ta liczba wynosi zero.

Dane zapisywane w formacie tekstowym, na przykład jako JSON w jednej kolumnie, powinny zawierać numer wersji formatu. Pozwala to odczytać je bez zgadywania, którą wersją je zapisano.

Po kroku 5 powrót do wersji sprzed migracji wymaga odtworzenia kolumny `name` z nowych kolumn. Dlatego okres obserwacji przed tym krokiem ustala się z góry i obejmuje on pełny cykl pracy systemu, na przykład zamknięcie miesiąca.

---

<!-- _class: part -->
# Część 9. Od monolitu spaghetti do modułów

Granice odpowiedzialności, projektowanie sterowane dziedziną i podział systemu, który korzysta z jednej bazy danych

---

## 9. Zakres części

Część 7 dotyczyła granic wewnątrz metod i klas. Ta część rozszerza to samo pytanie na cały system: jak podzielić aplikację na części, z których każdą można zrozumieć, zmieniać i testować niezależnie od pozostałych.

Przykłady w tej części dotyczą sklepu internetowego z katalogiem produktów, zamówieniami, płatnościami, magazynem i programem lojalnościowym.

| Punkt | Zagadnienie |
| --- | --- |
| 9 i 9.1 | rodzaje architektury monolitycznej, sprzężenie, prawo Conwaya, kryteria wyznaczania granic |
| 9.2 | granica metody i klasy, model anemiczny |
| 9.3 | moduły: podział według obszarów biznesu, interfejs, ukrywanie wnętrza |
| 9.4 | warstwy wewnątrz modułu |
| 9.5 | konteksty ograniczone i relacje między nimi |
| 9.6 | podział danych w jednej bazie |
| 9.7 | agregaty, spójność transakcyjna i współbieżność |
| 9.8 | zdarzenia i komunikacja między modułami |
| 9.9 i 9.10 | plan podziału systemu i decyzja o mikroserwisach |

---

## 9. Monolit, monolit modułowy i mikroserwisy

Monolit to aplikacja wdrażana jako jedna całość. Taki sposób uruchamiania ma istotne zalety: jedno wdrożenie, jedna transakcja obejmująca wiele operacji, wywołania w obrębie jednego procesu i łatwe debugowanie. Sam fakt, że system jest monolitem, nie jest więc wadą.

Problemem jest monolit bez wewnętrznych granic, nazywany potocznie monolitem spaghetti, a w literaturze wielką kulą błota (Big Ball of Mud, Brian Foote i Joseph Yoder). Każda klasa może w nim korzystać z każdej innej, a każdy fragment kodu odczytywać i zmieniać każdą tabelę. Skutki zmiany są trudne do przewidzenia, bo nic nie ogranicza zasięgu zależności.

Monolit modułowy jest nadal wdrażany jako całość, ale składa się z modułów. Każdy moduł ma publiczny interfejs, ukryte wnętrze i własne dane. Zachowuje zalety monolitu, a jednocześnie ogranicza zasięg zależności tak, jak robią to osobne usługi.

<p class="ref">B. Foote, J. Yoder, „Big Ball of Mud” (1997)</p>

---

## 9. Porównanie form architektury

Trzy formy różnią się przede wszystkim tym, co pilnuje granic i ile kosztuje ich przesunięcie. W monolicie bez granic nic ich nie pilnuje. W monolicie modułowym robią to kompilator i testy architektury, a przesunięcie granicy jest zwykłą refaktoryzacją. W mikroserwisach granice wymusza sieć, więc są trwałe, ale ich przesunięcie oznacza zmianę interfejsów sieciowych i przeniesienie danych między bazami.

| | Monolit bez granic | Monolit modułowy | Mikroserwisy |
| --- | --- | --- | --- |
| granice w kodzie | brak | pilnowane przez kompilator i testy | wymuszone przez sieć |
| dane | wspólne dla wszystkich | każda tabela ma właściciela | osobne bazy |
| wdrożenie | jedno | jedno | wiele niezależnych |
| koszt przesunięcia granicy | nie dotyczy | refaktoryzacja w IDE | zmiana interfejsów sieciowych i migracja danych |

---

## 9. Sprzężenie i spójność

Sprzężenie (coupling) określa, w jakim stopniu zmiana jednego elementu wymusza zmianę innego. Spójność (cohesion) określa, w jakim stopniu elementy wewnątrz jednej jednostki dotyczą tej samej odpowiedzialności. Oba pojęcia pochodzą z projektowania strukturalnego (structured design): opracował je Larry Constantine, a szczegółowo opisał razem z Edwardem Yourdonem.

Dobra granica łączy wysoką spójność wewnątrz jednostki z niskim sprzężeniem między jednostkami. Przy wysokiej spójności zmiana jednej odpowiedzialności dotyczy jednej jednostki. Przy niskim sprzężeniu ta zmiana nie wymusza zmian w innych jednostkach. Gdy któryś z tych warunków nie jest spełniony, zmiana rozchodzi się po systemie, a jej skutki trudno przewidzieć.

Obie miary dotyczą wszystkich poziomów: metod, klas, modułów i usług. Szczegółowo, z przykładami na poziomie klas, omawia je punkt 3.3. W tej części chodzi o moduły.

<p class="ref">E. Yourdon, L. Constantine, „Structured Design” (1979)</p>

---

## 9. Postacie sprzężenia

Sprzężenie przyjmuje różne postacie, z których tylko pierwsza jest w pełni widoczna w zależnościach między klasami:

| Postać sprzężenia | Jak powstaje | Przykład |
| --- | --- | --- |
| przez kod | import, wywołanie metody | moduł zamówień woła repozytorium programu lojalnościowego |
| przez wspólną bazę danych | dwa moduły odczytują lub zapisują tę samą tabelę | moduł płatności zmienia status zamówienia w tabeli zamówień |
| przez model | jedna klasa jest używana w kilku obszarach w różnych znaczeniach | wspólna klasa `Product` dla katalogu, magazynu i księgowości |
| czasowe | moduł musi czekać na odpowiedź innego i przestaje działać razem z nim | awaria programu lojalnościowego przerywa przyjmowanie płatności |

Analiza importów wykrywa sprzężenie przez kod. Sprzężenie przez model widzi tylko jako zależność od wspólnej klasy, a sprzężenia przez wspólną bazę danych i czasowego nie widzi wcale. Moduły bez wspólnych importów mogą być ze sobą silniej związane niż moduły, które się importują.

---

## 9. Prawo Conwaya

Melvin Conway zauważył w 1968 roku, że organizacje projektują systemy, których struktura odwzorowuje strukturę komunikacji w tych organizacjach. Jeżeli system budują trzy zespoły, zwykle powstaje system złożony z trzech części, niezależnie od tego, czy taki podział wynika z problemu.

Obserwacja ta ma bezpośrednie skutki dla podziału systemu. Granice modułów, które przecinają odpowiedzialność zespołów, wymagają ciągłej koordynacji: każda zmiana w module dotyka kilku zespołów i musi być z nimi uzgadniana. Granice zgodne z podziałem odpowiedzialności w organizacji pozwalają zespołom pracować niezależnie.

Wyznaczanie granic modułów jest więc także decyzją organizacyjną. Podział systemu powinien uwzględniać, kto odpowiada za poszczególne obszary biznesu i kto zgłasza zmiany w każdym z nich. Podejście, w którym strukturę zespołów kształtuje się celowo pod pożądaną architekturę, nazywa się odwrotnym manewrem Conwaya (inverse Conway maneuver).

<p class="ref">M. Conway, „How Do Committees Invent?”, Datamation, 1968</p>

---

## 9.1. Poziomy granic odpowiedzialności

Granice odpowiedzialności występują na kilku poziomach. Na każdym obowiązuje inne kryterium podziału, ale wszystkie odpowiadają na to samo pytanie: co zmienia się razem, a co niezależnie.

| Poziom | Kryterium podziału | Sygnał złej granicy | Punkt |
| --- | --- | --- | --- |
| metoda | jedno zadanie na jednym poziomie abstrakcji | komentarze dzielą metodę na sekcje | 4.1, 7.5 |
| klasa | jeden powód zmiany i spójne dane | klasę zmieniają różne działy | 4.6, 7.3 |
| moduł | obszar biznesu | jedna zmiana biznesowa dotyka wielu modułów | 9.3 |
| warstwa | kierunek zależności między regułami a techniką | reguła biznesowa zna bazę danych albo HTTP | 9.4 |
| kontekst | znaczenie pojęć i własność danych | to samo słowo znaczy różne rzeczy | 9.5, 9.6 |
| usługa (mikroserwis) | niezależne wdrażanie i skalowanie | usługi zawsze wdraża się razem | 9.10 |

Koszt błędnej granicy rośnie z poziomem. Granicę metody można przesunąć w kilka minut, granicę między usługami w kilka miesięcy. Dlatego nową granicę wprowadza się najpierw w tańszej postaci, na przykład jako moduł wewnątrz monolitu, a jako granicę usługi utrwala dopiero wtedy, gdy się potwierdzi.

---

## 9.1. Kryteria wyznaczania granic

Na każdym poziomie granicę można sprawdzić za pomocą czterech pytań:

1. Kto zgłasza zmiany? Różne źródła zmian oznaczają różne odpowiedzialności.
2. Co zmienia się razem? Elementy, które w historii repozytorium są zmieniane w tych samych commitach, powinny znajdować się w jednej jednostce.
3. Kto jest właścicielem danych? Reguła powinna znajdować się tam, gdzie dane, których dotyczy.
4. Co musi być spójne natychmiast? Danych, które muszą zmieniać się w jednej transakcji, nie rozdziela się granicą transakcji ani sieci.

Przykład: gdzie umieścić regułę naliczania punktów lojalnościowych za zamówienie? Regułę zmienia dział odpowiedzialny za program lojalnościowy, a nie dział sprzedaży, i do niego należą dane o punktach. Punkty nie muszą pojawić się w tej samej chwili, w której zamówienie zostało opłacone. Reguła powinna więc znaleźć się w osobnym module programu lojalnościowego, który otrzymuje informację o opłaconych zamówieniach. Moduł zamówień nie powinien jej znać.

---

## 9.2. Odpowiedzialność metody i klasy

Metoda powinna albo odpowiadać na pytanie, albo wykonywać polecenie (rozdzielenie poleceń i zapytań, Command-Query Separation, punkt 4.9), a jej nazwa powinna wystarczać do jej poprawnego użycia. Spójnik „i” w nazwie zwykle oznacza, że metoda wykonuje dwa zadania.

Klasa powinna łączyć dane z regułami, które tych danych pilnują. W zbiorze zasad GRASP Craiga Larmana wyraża to zasada eksperta informacji (Information Expert): odpowiedzialność przypisuje się tej klasie, która ma informacje potrzebne do jej realizacji.

Pokrewna zasada „mów, nie pytaj” (Tell, Don't Ask) zaleca proszenie obiektu o wykonanie operacji zamiast pobierania z niego danych i decydowania za niego.

```java
order.getLines().add(new OrderLine(product, quantity, price));   // decyzja poza obiektem, reguły pominięte
order.addLine(product, quantity, price);                          // obiekt sam sprawdza swoje reguły
```

<p class="ref">C. Larman, „Applying UML and Patterns” (GRASP)</p>

---

## 9.2. Model anemiczny

Martin Fowler nazywa modelem anemicznym (Anemic Domain Model) sytuację, w której klasy dziedziny zawierają wyłącznie pola z metodami dostępowymi, a cała logika znajduje się w klasach usług. Klasa `Order` ma metody `getLines`, `setStatus`, `getTotal`, a reguły dotyczące zamówienia są w `OrderService`, `CheckoutService` i `ReturnService`.

Taka budowa ma przewidywalne skutki. Reguły dotyczące jednego pojęcia są rozproszone po wielu usługach i często powtórzone w nieco różnych wersjach. Metody zwracające wewnętrzne kolekcje pozwalają każdemu zmienić stan obiektu z pominięciem reguł. Dodanie nowego miejsca, które zmienia zamówienie, wymaga przypomnienia sobie wszystkich reguł i powtórzenia ich.

Przeciwieństwem jest model z zachowaniem, w którym obiekt udostępnia operacje dziedzinowe (`addLine`, `cancel`, `markPaid`), a nie dostęp do pól. Reguły są wtedy sprawdzane w jednym miejscu, przy każdej zmianie stanu.

Model anemiczny bywa wystarczający w prostych obszarach, w których reguł jest niewiele, na przykład w module przechowującym słowniki. Staje się problemem tam, gdzie reguł jest dużo i często się zmieniają.

<p class="ref">M. Fowler, „AnemicDomainModel”, martinfowler.com (2003)</p>

---

## 9.3. Podział pakietów według obszarów biznesu

Pakiety według warstw technicznych (`controller`, `service`, `repository`, `model`) pokazują, jakich technik używa aplikacja, ale nie pokazują, co robi. Zmiana biznesowa, na przykład wprowadzenie nowego rodzaju rabatu, dotyka zwykle wszystkich pakietów. Ponieważ usługi znajdują się w innym pakiecie niż repozytoria, prawie wszystko musi być publiczne, więc każda usługa może korzystać z każdego repozytorium.

Pakiety według obszarów biznesu (`catalog`, `orders`, `payments`, `loyalty`) grupują razem wszystko, co dotyczy jednego obszaru, łącznie z jego modelem i dostępem do danych. Robert C. Martin nazywa strukturę, która od pierwszego spojrzenia ujawnia przeznaczenie systemu, architekturą krzyczącą (Screaming Architecture).

| Podział według techniki | Podział według obszarów biznesu |
| --- | --- |
| zmiana biznesowa dotyka wielu pakietów | zmiana zwykle mieści się w jednym pakiecie |
| prawie wszystkie klasy muszą być publiczne | wnętrze pakietu może być ukryte |
| zależności między obszarami są niewidoczne | zależności między obszarami widać w importach |

Podstawą jest zasada ukrywania informacji (information hiding) Davida Parnasa: moduł ukrywa decyzje projektowe, które mogą się zmienić, a udostępnia tylko to, czego potrzebują jego klienci.

<p class="ref">D. Parnas, „On the Criteria To Be Used in Decomposing Systems into Modules”, CACM, 1972</p>

---

## 9.3. Przekształcenie pakietów technicznych w moduły

Przejście od pakietów technicznych do modułów przebiega w trzech krokach, po każdym z nich system działa bez zmian.

1. Przenieś klasy do pakietów odpowiadających obszarom biznesu, nie zmieniając ich treści. Po tym kroku importy pokazują, które obszary korzystają z wnętrza innych, na przykład gdy moduł zamówień sam zmienia stan magazynu przez repozytorium magazynu.
2. Utwórz w każdym module jedną klasę lub interfejs wejściowy. Przenieś do modułu reguły, których jest właścicielem, a pozostałe moduły przełącz na korzystanie z tego wejścia zamiast z repozytoriów.
3. Ogranicz widoczność wszystkiego, co nie należy do interfejsu modułu. W Javie oznacza to usunięcie modyfikatora `public` z repozytoriów i klas wewnętrznych.

Pierwszy krok jest prosty, a ujawnia rzeczywistą strukturę zależności, która w pakietach technicznych była ukryta. Często już na tym etapie widać, które granice są dobre, a które trzeba przesunąć.

---

## 9.3. Interfejs modułu: operacje dziedzinowe i model opublikowany

Interfejs modułu udostępnia operacje dziedzinowe i niewielkie, niezmienne struktury danych przeznaczone dla innych modułów. Nie udostępnia repozytoriów ani wewnętrznych klas modelu.

```java
// przed: moduł zamówień zna regułę naliczania i tabelę punktów
int points = orderTotal / 10;
loyaltyPointsRepository.save(customerId, loyaltyPointsRepository.find(customerId) + points);

// po: moduł lojalności sam stosuje swoją regułę i zwraca liczbę przyznanych punktów
int earned = loyalty.awardFor(customerId, orderTotal);
StockLevel level = inventory.levelOf(productId);

// model opublikowany modułu magazynu: niezmienny rekord w interfejsie modułu
public record StockLevel(ProductId productId, int available) {}
```

Struktura przekazywana na zewnątrz, taka jak `StockLevel`, to model opublikowany. Zawiera tylko to, co inne moduły powinny wiedzieć. Wewnętrzna reprezentacja danych magazynu może się zmieniać bez wpływu na klientów, dopóki model opublikowany pozostaje taki sam.

Interfejs, który składa się z operacji `find`, `save`, `update` i `delete` dla każdej tabeli, nie ukrywa niczego. Daje dostęp do danych modułu pod inną nazwą, a reguły i tak trafiają do klientów.

---

## 9.3. Egzekwowanie granic modułów

Granica, której przestrzeganie zależy wyłącznie od dyscypliny programistów, zostaje przekroczona przy pierwszym pilnym zadaniu. Dlatego granice modułów sprawdza się automatycznie.

| Mechanizm | Działanie |
| --- | --- |
| widoczność w języku: pakietowa w Javie, `internal` w C#, brak eksportu w TypeScripcie | klasy wewnętrzne modułu nie są dostępne dla innych modułów |
| test architektury (ArchUnit, Spring Modulith, NetArchTest) | sprawdza, czy zależności między modułami należą do dozwolonej listy |
| osobne jednostki budowania: moduły Maven lub JPMS, projekty .NET, pakiety npm | zależność, której nie zadeklarowano, nie kompiluje się |

Widoczność pakietowa w Javie obejmuje tylko jeden pakiet, bez podpakietów. Moduł podzielony na podpakiety wymaga dodatkowo testu architektury albo modułów JPMS.

Lista dozwolonych zależności zapisana w teście architektury sprawia, że każda nowa zależność między modułami wymaga zmiany testu. Decyzja o jej dodaniu staje się widoczna w przeglądzie kodu. W istniejącym systemie test zaczyna od listy obecnych zależności i blokuje tylko nowe (zapadka, punkt 8.5).

---

## 9.4. Warstwy w ujęciu DDD

Projektowanie sterowane dziedziną (Domain-Driven Design, DDD), opisane przez Erica Evansa, stawia w centrum systemu model problemu biznesowego. Kod modułu dzieli się zwykle na cztery warstwy, które istnieją wewnątrz modułu, a nie zamiast modułów.

| Warstwa | Odpowiedzialność | Przykład | Czego w niej nie ma |
| --- | --- | --- | --- |
| interfejs użytkownika lub API | przyjmuje żądanie i zwraca odpowiedź | kontroler HTTP | reguł biznesowych |
| aplikacja | prowadzi jeden przypadek użycia, zarządza transakcją | „złóż zamówienie” | obliczeń i reguł dziedziny |
| dziedzina | pojęcia, reguły, niezmienniki | `Order`, `Money`, reguły rabatowe | bazy danych, HTTP, frameworka |
| infrastruktura | implementuje dostęp do bazy, poczty, usług zewnętrznych | repozytorium SQL | decyzji biznesowych |

U Evansa każda warstwa zależy od niższych, więc dziedzina może zależeć od infrastruktury. Obecnie tę zależność zwykle się odwraca (punkt 3.4): interfejsy potrzebne dziedzinie, na przykład repozytoriów, definiuje dziedzina, a implementuje infrastruktura. Reguły biznesowe można wtedy testować bez bazy danych i serwera.

<p class="ref">E. Evans, „Domain-Driven Design”</p>

---

## 9.4. Dwa typowe błędy w podziale na warstwy

Pierwszy błąd to logika w warstwie interfejsu. Jeżeli reguły zamówienia sprawdza kontroler HTTP, każdy nowy sposób składania zamówień, taki jak aplikacja mobilna albo import pliku, wymaga powtórzenia tych reguł, a pominięcie którejś pozwala zapisać niepoprawne dane.

Drugi błąd to model anemiczny (punkt 9.2). Klasy w warstwie dziedziny mają tylko pola i metody dostępowe, a wszystkie reguły znajdują się w warstwie aplikacji. Warstwa dziedziny istnieje wtedy tylko z nazwy, a klasy usług rosną bez ograniczeń.

Miejsce reguły można ustalić za pomocą prostych pytań:

| Pytanie | Warstwa |
| --- | --- |
| Czy reguła obowiązywałaby także w firmie, która prowadzi ewidencję na papierze? | dziedzina |
| Czy reguła dotyczy kolejności kroków i zakresu transakcji? | aplikacja |
| Czy reguła zniknęłaby po zmianie bazy danych albo protokołu? | infrastruktura lub interfejs |

Reguła dotycząca jednego obiektu należy do tego obiektu. Reguła wymagająca kilku obiektów, która nie pasuje do żadnego z nich, trafia do usługi dziedzinowej (domain service, punkt 9.7).

---

## 9.5. Kontekst ograniczony (Bounded Context)

W dużej organizacji to samo słowo oznacza różne rzeczy w różnych działach. Dla działu katalogu produkt to opis, zdjęcia i kategoria, dla magazynu jednostka składowania z wagą, wymiarami i lokalizacją, a dla księgowości pozycja z ceną, stawką podatku i kontem przychodu. Jedna klasa `Product` łącząca wszystkie te znaczenia zawiera pola wszystkich działów, a każda jej zmiana wymaga uzgodnień ze wszystkimi.

Eric Evans wprowadził pojęcie kontekstu ograniczonego (bounded context): obszaru, w którym model i używane w nim pojęcia mają jedno, jednoznaczne znaczenie. W innym kontekście to samo pojęcie ma osobny model. Konteksty nie muszą mieć spójnych modeli, muszą jedynie umieć przekazywać sobie informacje.

W obrębie kontekstu obowiązuje język wszechobecny (ubiquitous language): te same pojęcia, w tym samym znaczeniu, są używane w rozmowach z ekspertami dziedziny, w kodzie i w testach. Jeżeli księgowość posługuje się pojęciem „konto przychodu”, pole w kodzie kontekstu księgowego nazywa się tak samo.

Powtórzenie niektórych pól w modelach różnych kontekstów, na przykład nazwy produktu, nie narusza zasady DRY. Nazwa w katalogu i nazwa na fakturze zmieniają się z różnych powodów, a więc są różną wiedzą (punkt 7.4).

---

## 9.5. Wyznaczanie granic kontekstów

Granice kontekstów wyznacza się na podstawie języka i odpowiedzialności, a nie struktury bazy danych. Stosuje się do tego trzy metody.

Pierwszą jest analiza języka. Jeżeli dwa działy spierają się o definicję pojęcia, na przykład o to, kiedy zamówienie jest zrealizowane, prawdopodobnie posługują się dwoma różnymi pojęciami, należącymi do różnych kontekstów.

Drugą jest podział dziedziny na subdomeny. W DDD wyróżnia się subdomenę główną (core), która daje organizacji przewagę konkurencyjną, subdomeny wspierające (supporting), potrzebne, ale niewyróżniające, oraz subdomeny ogólne (generic), które można kupić jako gotowe rozwiązanie, na przykład obsługę płatności czy wysyłkę poczty. Najwięcej wysiłku projektowego poświęca się subdomenie głównej.

Trzecią jest Event Storming, metoda opracowana przez Alberta Brandoliniego, polegająca na układaniu z ekspertami dziedziny zdarzeń biznesowych na osi czasu: zamówienie złożone, opłacone, wysłane, zwrócone. Granice kontekstów widać tam, gdzie zmienia się język i osoba odpowiedzialna za kolejne zdarzenia.

Pierwszy podział na konteksty jest hipotezą, dlatego zaczyna się od granic modułów w obrębie jednego wdrożenia (punkt 9.3), które łatwo przesunąć.

---

## 9.5. Mapa kontekstów (Context Map)

Mapa kontekstów (context map) opisuje relacje między kontekstami. W relacji zależnej jeden kontekst jest dostawcą (upstream), którego model wpływa na drugi, a drugi odbiorcą (downstream), który musi się do tego modelu dostosować albo go przetłumaczyć. Evans nazwał typowe wzorce takich relacji. Partnerstwo dodano do tego zestawu w późniejszej literaturze DDD.

| Wzorzec | Opis |
| --- | --- |
| partnerstwo (partnership) | dwa konteksty rozwijane wspólnie, zmiany uzgadniane na bieżąco |
| wspólne jądro (shared kernel) | niewielki fragment modelu utrzymywany wspólnie, na przykład typ `Money` |
| dostawca i odbiorca (customer-supplier) | dostawca uwzględnia potrzeby odbiorcy w swoim interfejsie |
| konformista (conformist) | odbiorca przyjmuje model dostawcy bez tłumaczenia |

Wspólne jądro powinno być jak najmniejsze, ponieważ jego zmiana dotyczy wszystkich kontekstów, które z niego korzystają.

<p class="ref">E. Evans, „Domain-Driven Design”, część IV; V. Vernon, „Implementing Domain-Driven Design”, rozdz. 3</p>

---

## 9.5. Mapa kontekstów: tłumaczenie i integracja

Kolejne wzorce opisują, jak odbiorca chroni własny model przed modelem dostawcy i jak dostawca udostępnia swój model wielu odbiorcom.

| Wzorzec | Opis |
| --- | --- |
| warstwa antykorupcyjna (anticorruption layer) | odbiorca tłumaczy model dostawcy na własny |
| usługa otwartego hosta (open host service) | dostawca udostępnia jeden ogólny protokół dla wszystkich odbiorców |
| język opublikowany (published language) | udokumentowany, stabilny format wymiany danych |
| osobne drogi (separate ways) | konteksty nie są ze sobą zintegrowane, każdy rozwiązuje swój problem samodzielnie |

Usługa otwartego hosta i język opublikowany często występują razem: dostawca udostępnia jeden protokół, a dane przekazuje w udokumentowanym formacie, na przykład w opublikowanym schemacie zdarzeń. Odbiorca, który nie chce przyjąć tego modelu w swoim kodzie, tłumaczy go w warstwie antykorupcyjnej.

<p class="ref">E. Evans, „Domain-Driven Design”, część IV</p>

---

## 9.5. Warstwa antykorupcyjna

Warstwa antykorupcyjna (anticorruption layer) to część kontekstu odbiorcy, która jako jedyna zna model kontekstu dostawcy i tłumaczy go na model własny. Pojęcia i struktury obcego modelu nie przenikają dzięki niej do wnętrza kontekstu odbiorcy.

```java
record InvoiceItem(String sku, String name, TaxRate taxRate) {}   // model kontekstu księgowego

final class CatalogTranslator {                          // kontekst księgowy, tłumaczy model katalogu
    InvoiceItem toInvoiceItem(CatalogProduct product) {
        return new InvoiceItem(product.sku(), product.displayName(),
                               taxRateFor(product.category()));   // decyzja należąca do księgowości
    }
    private TaxRate taxRateFor(String catalogCategory) { ... }    // reguła księgowa: kategoria na stawkę
}
```

Jeżeli dostawca zmieni swój model, na przykład nazwę pola albo sposób kategoryzacji, zmienia się tylko tłumacz, a reguły odbiorcy pozostają nietknięte. Warstwa antykorupcyjna jest szczególnie potrzebna, gdy dostawcą jest stary system, którego modelu nie należy powielać w nowym kodzie, albo zewnętrzny dostawca, na którego zmiany nie ma się wpływu. Wybór konformisty zamiast niej oznacza zgodę na to, że zmiany modelu dostawcy będą bezpośrednio dotykać odbiorcy.

---

## 9.6. Granice modułów we wspólnej bazie danych

Moduły, które nie mają wspólnych importów, mogą być silnie sprzężone przez wspólne tabele. Martin Fowler nazywa bazę danych używaną jako punkt integracji kilku aplikacji lub modułów bazą integracyjną (Integration Database) i opisuje jej koszty.

| Moduł | `orders` | `loyalty_points` |
| --- | --- | --- |
| zamówienia | odczyt i zapis | zapis |
| program lojalnościowy | odczyt i zapis | odczyt i zapis |
| raporty | odczyt | brak |

W takim układzie reguła naliczania punktów jest zapisana w module zamówień, choć należy do programu lojalnościowego. Program lojalnościowy zmienia stan zamówień, choć nie jest ich właścicielem. Raport zna nazwy kolumn i kody statusów zamówień. Zmiana kolumny w tabeli `orders` może zepsuć moduł, który z perspektywy kodu wydawał się od niej niezależny.

Rozwiązanie nie wymaga podziału bazy danych na kilka serwerów. Wymaga ustalenia, który moduł jest właścicielem każdej tabeli.

<p class="ref">M. Fowler, „IntegrationDatabase”, martinfowler.com</p>

---

## 9.6. Własność danych

Właściciel tabeli to jedyny moduł, który ją zmienia i zna jej strukturę. Pozostałe moduły zlecają mu operacje przez jego interfejs albo odczytują dane, które opublikował. Reguły dotyczące danych znajdują się wtedy w tym samym module co dane, a zależność między modułami przenosi się z bazy danych do kodu, gdzie jest widoczna i kontrolowana przez kompilator.

Przejście do jednego właściciela każdej tabeli przeprowadza się w trzech krokach:

1. Zapis tylko przez właściciela. Ten krok jest pierwszy, bo to niekontrolowane zapisy psują dane. Program lojalnościowy przestaje zmieniać zamówienia i wywołuje operację modułu zamówień.
2. Odczyt przez właściciela. Moduł raportów otrzymuje od modułu zamówień rekordy opublikowanego modelu i nie zna już kolumn ani kodów statusów.
3. Uprawnienia w bazie danych. Każdy moduł otrzymuje własny schemat i własnego użytkownika bazy, który ma dostęp tylko do jego tabel. Naruszenie granicy kończy się wtedy błędem uprawnień przy pierwszym wykonaniu niedozwolonego zapytania, a nie dopiero przy przeglądzie kodu.

Jedna baza danych zachowuje przy tym swoje zalety: wspólną kopię zapasową, jedną infrastrukturę i możliwość użycia transakcji obejmującej kilka tabel jednego modułu.

---

## 9.6. Wzorce modularności przy jednej bazie

| Wzorzec | Opis | Zastosowanie |
| --- | --- | --- |
| właściciel tabeli | zapis wyłącznie przez interfejs modułu właściciela | zawsze, jako pierwszy krok |
| odczyt przez interfejs | właściciel zwraca rekordy modelu opublikowanego | małe i średnie ilości danych |
| opublikowany widok SQL | widok jest kontraktem, tabele są szczegółem implementacji | raporty i zestawienia |
| tabela odczytowa | osobna kopia danych przygotowana pod konkretne zapytania, aktualizowana przez zdarzenia (punkt 9.8) | zapytania łączące dane kilku modułów |
| schemat na moduł | osobny schemat i użytkownik bazy z uprawnieniami tylko do niego | gdy granica ma być wymuszona przez bazę |

Klucz obcy między tabelami różnych modułów wiąże ich migracje i sposób usuwania danych. Na granicy modułów wystarcza zwykle sam identyfikator, bez więzów integralności.

Zapytanie łączące (`JOIN`) tabele kilku modułów jest zależnością, której nie wykryje analiza kodu ani test architektury. Wykrywają ją dopiero uprawnienia w bazie danych. Zastępuje się je złożeniem danych w kodzie albo tabelą odczytową.

---

## 9.7. Elementy modelu dziedziny

Evans opisuje zestaw elementów, z których buduje się model dziedziny. Zdarzenie dziedzinowe dołączono do tego zestawu później, po wydaniu jego książki.

| Element | Opis | Przykład |
| --- | --- | --- |
| encja (entity) | obiekt o tożsamości, który zmienia się w czasie | zamówienie o numerze 1042 |
| obiekt wartości (value object) | obiekt bez tożsamości, porównywany według zawartości, niezmienny | `Money`, adres dostawy |
| agregat (aggregate) | grupa obiektów zmienianych razem, z jednym obiektem wejściowym (korzeniem) | zamówienie z pozycjami |
| repozytorium (repository) | odczyt i zapis całych agregatów | `OrderRepository` |
| usługa dziedzinowa (domain service) | reguła, która nie należy do żadnego pojedynczego obiektu | podział rabatu między pozycje |
| zdarzenie dziedzinowe (domain event) | fakt istotny dla biznesu | zamówienie zostało opłacone |

Nie każdy moduł wymaga wszystkich tych elementów. W prostym module wspierającym wystarcza rekord i zapis do bazy danych. Pełny model opłaca się tam, gdzie reguł jest dużo, są złożone i często się zmieniają, czyli zwykle w subdomenie głównej.

---

## 9.7. Niezmienniki i granica spójności

Niezmiennik to reguła, która musi być spełniona zawsze, po każdej operacji (punkt 7.8). Dla zamówienia może to być: łączna wartość nie przekracza limitu zatwierdzonego dla tego zamówienia, liczba pozycji nie przekracza dwudziestu, zamówienia opłaconego nie można modyfikować.

Jeżeli niezmiennika pilnuje kilka miejsc w kodzie, na przykład usługa składania zamówień, usługa importu i panel administracyjny, każde z nich sprawdza go w nieco inny sposób, a jedno w końcu go pominie.

Drugi problem dotyczy współbieżności. Gdy dwa żądania jednocześnie dodają pozycje do tego samego zamówienia, każde z nich może osobno spełniać limit, a łącznie go przekroczyć. Sprawdzenie niezmiennika ma sens tylko wtedy, gdy zmiana i sprawdzenie odbywają się na spójnym stanie, w jednej transakcji, a równoczesne zmiany tego samego zamówienia są wykrywane albo blokowane (blokady omawia ostatni slajd tego punktu).

Pojęcie agregatu odpowiada na oba problemy: wyznacza jedno miejsce, w którym niezmiennik jest sprawdzany, i granicę, w obrębie której stan musi być spójny natychmiast.

---

## 9.7. Agregat i granica transakcji

Agregat to grupa obiektów, która jako całość pilnuje swoich niezmienników. Jeden z obiektów, nazywany korzeniem agregatu (aggregate root), jest jedynym punktem dostępu: obiekty spoza agregatu mogą przechowywać odwołanie tylko do korzenia i zmieniać stan agregatu tylko przez jego metody.

```java
public class Order {                                            // korzeń agregatu
    private final List<OrderLine> lines = new ArrayList<>();
    // ... pola id, status, approvedLimit, stała MAX_LINES = 20, konstruktor, metoda total()
    public void addLine(ProductId product, int quantity, Money price) {
        if (status != Status.OPEN) throw new OrderClosed(id);
        if (lines.size() >= MAX_LINES) throw new TooManyLines(id);
        if (total().plus(price.times(quantity)).isGreaterThan(approvedLimit)) throw new LimitExceeded(id);
        lines.add(new OrderLine(product, quantity, price));      // zmiana dopiero po sprawdzeniu wszystkich reguł
    }
}
```

Wielkość agregatu wyznacza pytanie, które dane muszą być spójne natychmiast. Pozycje zamówienia i limit jego wartości tak, więc należą do jednego agregatu. Stan magazynu nie musi zmienić się w tej samej transakcji, więc jest osobnym agregatem.

Jedna transakcja zmienia jeden agregat. Zmiany w innych agregatach wykonuje się w osobnych transakcjach, zwykle w reakcji na zdarzenia (punkt 9.8).

---

## 9.7. Zasady projektowania agregatów

Vaughn Vernon sformułował cztery zasady projektowania agregatów.

Pierwsza: w granicy agregatu umieszcza się prawdziwe niezmienniki, czyli reguły, które muszą być spełnione natychmiast. Reguły, które mogą zostać spełnione z opóźnieniem, nie uzasadniają łączenia obiektów w jeden agregat.

Druga: agregaty projektuje się jako małe. Duży agregat wymaga wczytania wielu danych do każdej operacji. Ponieważ jest wersjonowany i zapisywany jako całość, równoczesne zmiany jego różnych części kolidują ze sobą, co przy wielu użytkownikach prowadzi do częstych konfliktów.

Trzecia: do innych agregatów odwołuje się przez identyfikator, a nie przez referencję do obiektu. Pozycja zamówienia przechowuje identyfikator produktu, a nie obiekt produktu. Bez tej zasady obiekty łączą się w jeden graf, który trzeba wczytywać i blokować w całości.

Czwarta: poza granicą agregatu stosuje się spójność ostateczną (eventual consistency). Zmiana jednego agregatu wywołuje zmianę innego w osobnej transakcji, zwykle przez zdarzenie dziedzinowe. Przez krótki czas stany obu agregatów są ze sobą niezgodne, a zgodność osiąga się po przetworzeniu zdarzenia.

<p class="ref">V. Vernon, „Effective Aggregate Design”, części I-III (2011)</p>

---

## 9.7. Współbieżność i blokada optymistyczna

Gdy dwóch użytkowników jednocześnie odczyta ten sam agregat, zmieni go i zapisze, bez dodatkowej kontroli drugi zapis nadpisze pierwszy. Zmiana pierwszego użytkownika zostaje utracona (lost update), a reguły sprawdzone na nieaktualnych danych mogą zostać naruszone.

| | Blokada pesymistyczna | Blokada optymistyczna |
| --- | --- | --- |
| zasada | agregat jest blokowany przy odczycie, do końca transakcji | przy zapisie sprawdza się, czy nikt nie zapisał zmiany wcześniej |
| koszt | oczekiwanie na zwolnienie blokady, ryzyko zakleszczeń | ponowienie operacji przy konflikcie |
| zastosowanie | częste konflikty, krótkie operacje | rzadkie konflikty, małe agregaty |

Blokada optymistyczna wymaga numeru wersji zapisanego razem z agregatem. Zapis ma postać `UPDATE ... SET version = version + 1 WHERE id = ? AND version = ?`. Jeżeli żaden wiersz nie został zmieniony, ktoś inny zapisał zmianę wcześniej. Aplikacja nie nadpisuje wtedy cudzej zmiany: wczytuje agregat ponownie i powtarza operację na aktualnych danych, co może dać inną decyzję, albo zgłasza konflikt użytkownikowi. Liczba ponowień jest ograniczona, a ponawia się tylko operacje bez wykonanych już skutków zewnętrznych.

---

## 9.8. Komunikacja synchroniczna i sprzężenie czasowe

Gdy moduł zamówień po opłaceniu zamówienia bezpośrednio wywołuje program lojalnościowy, moduł wysyłki i moduł powiadomień, powstaje kilka problemów.

Moduł zamówień musi znać wszystkie moduły zainteresowane płatnością. Każdy nowy zainteresowany, na przykład moduł statystyk, wymaga zmiany w module zamówień.

Wywoływane moduły często potrzebują danych zamówienia i odwołują się z powrotem do modułu zamówień. Powstaje cykl zależności, w którym żadnego z modułów nie da się zmienić ani przetestować bez pozostałych.

Moduły są sprzężone czasowo. Jeżeli program lojalnościowy zgłosi wyjątek, przerywa on całą operację. W zależności od kolejności wywołań klient może zostać obciążony, a zamówienie pozostać nieopłacone, albo odwrotnie. Opłacenie zamówienia udaje się tylko wtedy, gdy udadzą się wszystkie wywołania, więc jego niezawodność jest w przybliżeniu iloczynem niezawodności wszystkich wywoływanych modułów.

---

## 9.8. Zdarzenia dziedzinowe i odwrócenie zależności

Zdarzenie dziedzinowe (domain event) to zapis faktu, który zaszedł w dziedzinie i jest istotny dla biznesu. Nazywa się je w czasie przeszłym, w języku kontekstu, w którym fakt zaszedł: `OrderPaid`, `OrderShipped`. Czas przeszły podkreśla, że zdarzenia nie można odrzucić, bo fakt już się wydarzył.

```java
orders.markPaid(orderId);
events.publish(new OrderPaid(orderId, customerId, total, paidAt));
```

Moduł, w którym zaszedł fakt, publikuje zdarzenie i nie wie, kto je odbiera. Zainteresowane moduły rejestrują się jako odbiorcy. Kierunek zależności się odwraca: odbiorcy zależą od modułu publikującego i jego zdarzeń, a moduł publikujący nie zależy od odbiorców. Dodanie nowego odbiorcy nie wymaga zmian w module publikującym, a cykl zależności znika.

Zdarzenie zawiera dane potrzebne odbiorcom, żeby nie musieli o nie pytać modułu publikującego. Jest częścią interfejsu tego modułu, więc zmienia się je z zachowaniem zgodności wstecznej.

Zdarzenia dostarczane synchronicznie, w tym samym wątku, odwracają zależność, ale nie usuwają sprzężenia czasowego. Do tego potrzebne jest dostarczanie asynchroniczne.

---

## 9.8. Zdarzenie, polecenie i zapytanie

| | Zdarzenie | Polecenie | Zapytanie |
| --- | --- | --- | --- |
| przykład | `OrderPaid` | `AwardPoints` | `pointsBalance(customerId)` |
| forma nazwy | czas przeszły | tryb rozkazujący | pytanie o dane |
| o skutku decyduje | odbiorca | nadawca | nie dotyczy, zapytanie nie ma skutków |
| liczba odbiorców | dowolna, nieznana nadawcy | jeden, znany nadawcy | jeden, znany nadawcy |
| odpowiedź | brak | potwierdzenie albo błąd | dane |

Polecenie przebrane za zdarzenie, na przykład komunikat `PointsCalculated` z liczbą punktów wyliczoną przez moduł zamówień, nie odwraca zależności. Nadawca nadal decyduje za odbiorcę i musi znać jego reguły.

Wywołanie synchroniczne jest właściwe, gdy nadawca potrzebuje odpowiedzi, żeby dokończyć własną operację, na przykład gdy przed przyjęciem zamówienia musi sprawdzić dostępność towaru. Zdarzenie jest właściwe, gdy nadawca informuje o fakcie, a reakcja odbiorców może nastąpić później.

---

## 9.8. Skrzynka nadawcza (Transactional Outbox)

Asynchroniczne dostarczanie zdarzeń przez brokera komunikatów wymaga zapisania zmiany stanu w bazie danych i wysłania zdarzenia do brokera. Są to dwie operacje w dwóch różnych systemach, których nie obejmuje jedna transakcja. Awaria między nimi pozostawia zmianę bez zdarzenia albo zdarzenie opisujące zmianę, której nie zapisano. Jest to problem podwójnego zapisu (dual write).

Wzorzec skrzynki nadawczej (transactional outbox) rozwiązuje go przez zapisanie zdarzenia w tej samej bazie danych i w tej samej transakcji co zmiana stanu, w osobnej tabeli. Oba zapisy udają się albo nie udaje się żaden.

```java
transaction(() -> {
    orders.markPaid(orderId);
    outbox.add(new OrderPaid(orderId, customerId, total, paidAt));
});
```

Osobne zadanie, uruchamiane cyklicznie, odczytuje nowe wpisy ze skrzynki nadawczej, przekazuje je odbiorcom lub brokerowi i oznacza jako dostarczone. Nieudane dostarczenie jest ponawiane. W monolicie modułowym odbiorcy działają w tym samym procesie, więc zdarzenia ze skrzynki można im przekazywać bez brokera.

<p class="ref">C. Richardson, „Microservices Patterns”, rozdz. 3 (Transactional Outbox)</p>

---

## 9.8. Gwarancje dostarczenia i idempotentność odbiorcy

| Gwarancja | Zachowanie przy awarii | Konsekwencja |
| --- | --- | --- |
| co najwyżej raz (at most once) | zdarzenie może zostać utracone | prosta implementacja, możliwa utrata skutków |
| co najmniej raz (at least once) | zdarzenie może zostać dostarczone wielokrotnie | odbiorca musi rozpoznawać powtórzenia |
| dokładnie raz (exactly once) | w systemach rozproszonych osiągane jako „co najmniej raz” z deduplikacją po stronie odbiorcy | wymaga idempotentnego odbiorcy |

Skrzynka nadawcza zapewnia dostarczenie co najmniej raz. Jeżeli proces dostarczający ulegnie awarii po przekazaniu zdarzenia, a przed oznaczeniem go jako dostarczonego, zdarzenie zostanie przekazane ponownie.

Odbiorca jest idempotentny, gdy ponowne przetworzenie tego samego zdarzenia nie zmienia wyniku. Najprostsza implementacja zapisuje identyfikatory przetworzonych zdarzeń w tej samej transakcji co zmianę wywołaną zdarzeniem i pomija zdarzenia już przetworzone (skrzynka odbiorcza, inbox).

Spójność ostateczna oznacza, że przez pewien czas moduły mają różny obraz stanu: zamówienie jest opłacone, a punkty jeszcze nienaliczone. Dopuszczalny czas takiej rozbieżności ustala biznes. Jeżeli kolejność zdarzeń ma znaczenie, zdarzenia jednego agregatu dostarcza się w kolejności ich powstania.

---

## 9.9. Plan podziału systemu

1. Zabezpiecz zachowanie systemu testami charakteryzującymi dla głównych scenariuszy (punkt 2.7).
2. Sporządź mapę zależności: które klasy korzystają z których, które moduły odczytują i zapisują które tabele, które pliki zmieniają się razem w historii repozytorium.
3. Zaproponuj granice modułów według obszarów biznesu (punkty 9.3 i 9.5). Sprawdź je na kilku ostatnich dużych zmianach: ilu modułów dotknęłaby każda z nich?
4. Wybierz jeden moduł do wydzielenia. Dobrym kandydatem jest obszar, który często się zmienia, ma niewiele powiązań z resztą i nie jest najbardziej krytyczną częścią systemu.
5. Przeprowadź ten moduł przez wszystkie etapy podziału (następny slajd).
6. Powtórz dla kolejnego modułu albo zakończ, jeżeli pozostałe części systemu są stabilne.

Wydzielenie jednego modułu w całości, od interfejsu do danych, to wycinek pionowy. Alternatywą jest podział poziomy, na przykład porządkowanie wszystkich repozytoriów w całym systemie. Taka praca przez wiele miesięcy nie przynosi widocznej korzyści i trudno ją przerwać w połowie.

---

## 9.9. Kolejność etapów podziału systemu

| Etap | Zakres zmian | Efekt |
| --- | --- | --- |
| 1. pakiety | klasy trafiają do pakietów według obszarów biznesu, dotychczasowe klasy publiczne zostają jako fasady delegujące do modułów | zależności między obszarami stają się widoczne w importach |
| 2. dane | każda tabela otrzymuje właściciela, pozostałe moduły korzystają z jego interfejsu | znika sprzężenie przez wspólną bazę danych |
| 3. komunikacja | cykle zależności zastępuje się zdarzeniami | znikają cykle i sprzężenie czasowe |
| 4. ochrona granic | wnętrza modułów zostają ukryte, dozwolone zależności zapisuje test architektury | granice są pilnowane automatycznie |

Kolejność etapów nie jest dowolna. Przeniesienie klas do pakietów jest tanie i ujawnia rzeczywiste zależności, na których opierają się dalsze decyzje. Ustalenie właścicieli danych musi poprzedzać wprowadzenie zdarzeń, bo dopiero wtedy wiadomo, który moduł publikuje informację o zmianie. Ochrona granic na końcu utrwala stan, który został już osiągnięty.

Po każdym etapie testy charakteryzujące muszą dawać wynik identyczny ze starym systemem. Poprawki reguł biznesowych i zmiany typów danych wykonuje się jako osobne zmiany, po zakończeniu podziału albo między etapami.

---

## 9.9. Zasady podziału działającego systemu

Podział odbywa się w głównej gałęzi, małymi krokami, z wykorzystaniem gałęzi w kodzie i figowca dusiciela (punkt 8.1). Główna gałąź pozostaje cały czas w stanie nadającym się do wdrożenia.

Test architektury zapisuje obecne naruszenia granic i blokuje tylko nowe (zapadka, punkt 8.5). Lista naruszeń może się wyłącznie skracać.

Przenoszenie kodu i zmiana zachowania odbywają się w osobnych krokach. Przeniesienie dużej ilości kodu bez zmian można szybko przejrzeć, sprawdzając, czy nic poza położeniem się nie zmieniło. Przeniesienie połączone z poprawkami wymaga analizy każdej linii.

Wspólny pakiet narzędziowy (`common`, `shared`) powinien pozostać mały i nie zawierać reguł biznesowych. Gdy rośnie, zwykle gromadzi kod, który ma właściciela w jednym z modułów.

Wydzielanie modułu łączy się z pracą produktową w tym obszarze, bo wtedy koszt podziału zwraca się przy najbliższych zmianach. Każdy moduł powinien mieć zespół odpowiedzialny za jego granice, bo granica bez właściciela staje się tylko konwencją.

---

## 9.10. Kryteria wydzielenia mikroserwisu

Wydzielenie modułu do osobnej usługi uzasadniają potrzeby związane z wdrażaniem i działaniem systemu, a nie z budową kodu. Problemy z budową kodu, takie jak brak granic czy splątane zależności, rozwiązują granice wewnątrz monolitu (punkty 9.3-9.8).

| Uzasadnione powody | Niewystarczające powody |
| --- | --- |
| zespoły blokują się nawzajem przy wdrożeniach | przekonanie, że monolit jest przestarzały |
| jeden obszar wymaga zupełnie innej skali niż reszta | oczekiwanie, że kod stanie się czytelniejszy |
| odmienne wymagania bezpieczeństwa lub dostępności | chęć wypróbowania nowej technologii |
| inny cykl życia albo inna technologia | zbyt duże klasy |

Najgorszym wynikiem podziału jest rozproszony monolit: zbiór usług, które trzeba wdrażać razem, ponieważ korzystają ze wspólnej bazy danych albo znają nawzajem swoje wewnętrzne modele. Łączy on wady monolitu z kosztami systemu rozproszonego.

<p class="ref">S. Newman, „Od monolitu do mikroserwisów”; M. Fowler, „MonolithFirst”, martinfowler.com (2015)</p>

---

## 9.10. Koszty systemu rozproszonego

Peter Deutsch i inni inżynierowie Sun Microsystems (ósme założenie dodał James Gosling) opisali osiem błędnych założeń, które programiści przyjmują przy projektowaniu systemów rozproszonych: sieć jest niezawodna, opóźnienie jest zerowe, przepustowość jest nieograniczona, sieć jest bezpieczna, topologia się nie zmienia, jest jeden administrator, koszt transportu jest zerowy, sieć jest jednorodna. Wydzielenie modułu do osobnej usługi sprawia, że każde z tych założeń zaczyna dotyczyć komunikacji między modułami.

| W monolicie modułowym | Po wydzieleniu usługi |
| --- | --- |
| wywołanie metody jest szybkie i zawsze dochodzi | wywołanie sieciowe jest wolniejsze i może zawieść, wymaga limitów czasu i ponowień |
| transakcja może obejmować kilka modułów | wspólnej transakcji nie ma, obowiązuje spójność ostateczna |
| zmiana interfejsu to refaktoryzacja w IDE | zmiana interfejsu wymaga wersjonowania i okresu przejściowego |
| jeden proces do monitorowania i debugowania | śledzenie żądań przechodzących przez wiele usług |

Moduł gotowy do wydzielenia ma wąski interfejs, własne dane i komunikuje się z innymi przez zdarzenia. Samo wydzielenie przeprowadza się technikami z części 8: figowiec dusiciel przenosi ruch, weryfikacja w cieniu porównuje wyniki, a migracja rozszerz i zwęź przenosi dane.

---

<!-- _class: part -->
# Część 10. Podsumowanie

Listy kontrolne, pytania kontrolne i literatura

---

## 10. Lista kontrolna przed refaktoryzacją

Przed rozpoczęciem refaktoryzacji należy ustalić:

1. jaką przyszłą zmianę refaktoryzacja ma ułatwić i po czym będzie wiadomo, że cel został osiągnięty,
2. które elementy zachowania muszą pozostać bez zmian: wyniki, wyjątki, skutki uboczne, format danych,
3. który test przechodzi przez zmieniany kod i kończy się niepowodzeniem, gdy kod zostanie zepsuty,
4. czy wszystkie testy przechodzą i czy w repozytorium istnieje punkt, do którego można wrócić,
5. czy z kodu korzystają klienci niewidoczni w repozytorium: konfiguracja, refleksja, zapisane dane, zewnętrzne systemy,
6. czy pozostawienie kodu bez zmian nie jest tańszym rozwiązaniem.

---

## 10. Lista kontrolna w trakcie i po refaktoryzacji

W trakcie pracy każdy krok ma jedną intencję i kończy się uruchomieniem testów. Zmiana struktury i zmiana zachowania są wykonywane osobno. Jeżeli przyczyna niepowodzenia testu po kroku nie jest oczywista, krok się cofa, zamiast szukać błędu w zmienionym kodzie.

Po zakończeniu pracy należy sprawdzić, że:

1. stary kod, przełączniki i elementy przejściowe zostały usunięte albo mają właściciela i termin usunięcia,
2. każda zamierzona zmiana zachowania ma własny test, osobny commit i akceptację właściciela reguły,
3. każda reguła i każda tabela mają jednego właściciela,
4. nie powstał nowy cykl zależności między klasami ani modułami,
5. każda nowa abstrakcja odpowiada na zmienność, która występuje dziś, a nie tylko może wystąpić w przyszłości.

---

## 10. Pytania kontrolne: części 1-3

1. Dlaczego wiek kodu nie decyduje o tym, czy jest to kod legacy? Decyduje koszt i ryzyko zmian, które trzeba wprowadzić. Stary, stabilny kod, którego nikt nie zmienia, nie generuje kosztów.
2. Czym różnią się kapitał i odsetki długu technicznego? Kapitał to koszt usunięcia problemu, odsetki to dodatkowy koszt każdej pracy, która na ten problem natrafia.
3. Czy pełne pokrycie linii oznacza dobre testy? Nie. Linia mogła zostać wykonana przez test, który nie sprawdza jej wyniku.
4. Czym stub różni się od mocka? Stub dostarcza testowanemu kodowi dane, mock służy do weryfikacji wywołań, które kod wykonał.
5. Czy test charakteryzujący potwierdza zgodność z wymaganiami? Nie. Utrwala obecne zachowanie kodu, łącznie z błędami.
6. Kiedy nie należy łączyć dwóch identycznych fragmentów kodu? Gdy wyrażają różne reguły, które zmieniają się z różnych powodów.
7. Dlaczego wstrzykiwanie zależności nie jest tym samym co odwrócenie zależności? Wstrzyknięcie konkretnej klasy zmienia tylko miejsce tworzenia obiektu, a kod nadal zależy od szczegółu technicznego. Odwrócenie wymaga, żeby interfejs należał do reguł biznesowych, a szczegół techniczny go implementował.

---

## 10. Pytania kontrolne: części 4-6

1. Kiedy wklejenie zmiennej zmienia zachowanie programu? Gdy wyrażenie ma skutek uboczny lub zależy od chwili obliczenia albo gdy typ zmiennej różni się od typu wyrażenia i decyduje o wyborze przeciążonej metody.
2. Czym różni się widok kolekcji od jej kopii? Widok odzwierciedla późniejsze zmiany kolekcji źródłowej, kopia zawiera stan z chwili jej utworzenia.
3. Dlaczego podobieństwo kodu nie wystarcza do wyodrębnienia klasy bazowej? Dziedziczenie wymaga wspólnego kontraktu. Wspólny kod bez wspólnego kontraktu można przenieść do osobnej klasy używanej przez kompozycję.
4. Dlaczego przeniesienie publicznej metody do podklasy łamie klientów? Klienci odwołujący się do typu bazowego nie mają już dostępu do tej metody.
5. Czym różni się wzorzec Stan od wzorca Strategia? Stan zmienia się w wyniku operacji samego obiektu, strategię wybiera klient albo konfiguracja.
6. Dlaczego kolejność dekoratorów ma znaczenie? Każdy dekorator działa na wyniku poprzedniego, więc zmiana kolejności może zmienić wynik, na przykład podstawę dodatku procentowego.
7. Kiedy usuwa się wzorzec? Gdy zmienność, która uzasadniała jego wprowadzenie, zniknęła albo nigdy się nie pojawiła.

---

## 10. Pytania kontrolne: części 7-9

1. Kiedy zamiast wyodrębnienia metody stosuje się obiekt metody? Gdy wyodrębnianie blokują zmienne lokalne modyfikowane w kilku etapach metody.
2. Dlaczego zastępowanie zagnieżdżonych warunków klauzulami strażniczymi wymaga ostrożności? Kolejność warunków określa zgłaszany błąd, a wczesny `return` może pominąć instrukcje z końca metody.
3. Dlaczego nie uruchamia się w cieniu kodu, który wysyła wiadomości? Wiadomości zostałyby wysłane dwukrotnie. Porównuje się plany skutków, a wykonuje tylko plan implementacji autorytatywnej.
4. Dlaczego flaga funkcji nie wystarcza do wycofania zmiany formatu danych? Wyłączenie flagi przywraca stary kod, ale nie przywraca danych zapisanych w nowym formacie.
5. Czy brak wspólnych importów oznacza, że moduły są niezależne? Nie. Moduły mogą być sprzężone przez wspólne tabele bazy danych.
6. Co wyznacza granicę agregatu? Niezmienniki, które muszą być spełnione natychmiast, w jednej transakcji.
7. Dlaczego odbiorca zdarzeń powinien być idempotentny? Przy gwarancji dostarczenia co najmniej raz to samo zdarzenie może zostać dostarczone wielokrotnie.

---

## 10. Literatura

Refaktoryzacja i praca z istniejącym kodem:

- Martin Fowler, „Refaktoryzacja. Ulepszanie struktury istniejącego kodu”, wyd. 2
- Michael Feathers, „Praca z zastanym kodem”
- Joshua Kerievsky, „Refaktoryzacja do wzorców projektowych”
- Adam Tornhill, „Your Code as a Crime Scene”

Projektowanie i architektura:

- Robert C. Martin, „Czysty kod” oraz „Czysta architektura”
- Andrew Hunt, David Thomas, „Pragmatyczny programista”
- Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides, „Wzorce projektowe”
- Joshua Bloch, „Java. Efektywne programowanie”, wyd. 3
- Eric Evans, „Domain-Driven Design”; Vaughn Vernon, „Implementing Domain-Driven Design”
- Neal Ford, Rebecca Parsons, Patrick Kua, „Building Evolutionary Architectures”
- Sam Newman, „Od monolitu do mikroserwisów”; Chris Richardson, „Microservices Patterns”

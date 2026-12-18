# Moduł 3. Zasady dobrego projektowania - warsztat CineLegacy

Dwanaście małych scen z systemu kina pokazuje zasady z modułu 3 jako serie bezpiecznych zmian: DRY i jego granice, KISS, YAGNI, pięć zasad SOLID i regułę zależności z czystej architektury. W każdej scenie kod wyjściowy ma jeden konkretny problem projektowy, a kroki naprawiają go małymi refaktoryzacjami pod testem.

## Teoria

**DRY, podobieństwo i fałszywa abstrakcja (slajd 3.1).** DRY mówi, że każda wiedza (reguła, decyzja) ma jedną autorytatywną reprezentację. Chodzi o wiedzę, a nie o tekst. Ta sama reguła bywa zapisana zupełnie innym kodem (s01), a dwa identyczne fragmenty mogą wyrażać różną wiedzę (s02). Rozstrzyga pytanie: czy te fragmenty zmieniają się razem i z tego samego powodu? Scalenie niezależnych reguł daje fałszywą abstrakcję, która rośnie przez kolejne parametry i flagi (s03). DRY obejmuje też testy, ale test nie może dzielić z produkcją wiedzy o tym, jaki wynik jest poprawny (s04).

**KISS i YAGNI (slajd 3.1).** KISS celuje w złożoność wprowadzoną przez rozwiązanie (refleksja, sprytne mechanizmy), a złożoność istotną, wynikającą z problemu, zostawia i nazywa (s05). Prosty nie znaczy najkrótszy. YAGNI każe budować mechanizm dopiero wtedy, gdy jest potrzebny (s06). Nie zabrania testów, nazw ani refaktoryzacji, bo to one czynią odłożenie decyzji bezpiecznym.

**SOLID (slajd 3.2).** Wszystkie pięć zasad ogranicza zasięg zmian. SRP: moduł odpowiada przed jednym aktorem (s07). OCP: kod jest zamknięty na wybraną, realnie rosnącą oś zmian (s08). LSP: podtyp dotrzymuje kontraktu typu bazowego, co sprawdza test kontraktowy (s09). ISP: klient zależy tylko od roli, której używa (s10). DIP: zależność źródłowa biegnie od szczegółów do polityki, choć sterowanie płynie odwrotnie, i to nie to samo co wstrzykiwanie zależności (s11).

**Czysta architektura (slajd 3.4).** Reguła zależności, czyli DIP w skali aplikacji: przypadek użycia zależy od własnych portów, adaptery implementują porty, przez granicę przechodzą rekordy, a graf składa composition root bez reguł biznesowych. Liczy się kierunek importów, a nie nazwy katalogów (s12).

Zasady nie są celem samym w sobie. Każda scena pokazuje także koszt: powtórzony kod w s02 i s07, więcej typów w s12, plik `Format` zmieniany w s08. Dobry projekt to świadomy wybór, który koszt płacimy.

## Jak pracować ze sceną

- `start/` to kod wyjściowy z problemem, na nim pracujesz (prowadzący na żywo, uczestnicy w zadaniach). `step1/`, `step2/`, ... to kompletne snapshoty po każdym kroku. Klasy na poziomie sceny (np. `Ticket`, `Hall`, `RowStore`) to stabilny kontrakt, który się nie zmienia.
- `README.md` w katalogu sceny wyjaśnia teorię, problem, kroki i testy. Javadoc klas w `start` mówi, co jest nie tak, a Javadoc w `stepN`, jaki ruch wykonano i co zostało na następny krok.
- Każda scena ma test równoważności (`SNNEquivalenceTest` albo podobny), który sprawdza, że wszystkie warianty zachowują się tak samo. Sceny SOLID i s12 mają też test tezy: `S08NewFormatTest`, `S09ContractTest`, `S10ClientFakeTest`, `S11DependencyDirectionTest`, `S12UseCaseTest`, `S12DependencyRuleTest`. Testy, które dokumentują pułapkę, sprawdzają ją na kopii w kroku, który jeszcze ją ma, bo `start` jest edytowany na żywo.
- Polecenia: `scripts/warsztat.sh test m3/s01` (testy sceny), `scripts/warsztat.sh diff m3/s01 0 1` (co zmienia krok 1, 0 = start), `scripts/warsztat.sh next m3/s01` (wstaw następny krok do `start`), `scripts/warsztat.sh reset m3/s01` (przywróć `start`). Windows: `scripts\warsztat`. Więcej w [spisie warsztatu](../README.md).

## Spis

| Scena | Temat | Techniki | Kroki | Test |
| --- | --- | --- | --- | --- |
| [s01_dryknowledge](s01_dryknowledge/README.md) | DRY: jedna reguła ceny zapisana dwa razy innym kodem | Extract Method, Substitute Algorithm, Extract Class | 4 | `S01EquivalenceTest` |
| [s02_similarity](s02_similarity/README.md) | Podobieństwo to nie duplikacja: opłata online i potrącenie przy zwrocie | Inline Method, Simplify, Extract Constant | 3 | `S02EquivalenceTest` |
| [s03_falseabstraction](s03_falseabstraction/README.md) | Fałszywa abstrakcja z flagami: bilety i karnety w jednej metodzie | Inline Method, Inline Variable, Simplify | 2 | `S03EquivalenceTest` |
| [s04_drytests](s04_drytests/README.md) | DRY w testach i niezależna wyrocznia | DAMP, Extract Method, Change Signature | 2 | `S04SpecsTest` |
| [s05_kiss](s05_kiss/README.md) | KISS: refleksja i regex do policzenia kropek | Replace Parameter with Explicit Methods, Substitute Algorithm | 2 | `S05EquivalenceTest` |
| [s06_yagni](s06_yagni/README.md) | YAGNI: silnik reguł dla dwóch reguł | Inline Class, Change Signature, Safe Delete | 3 | `S06EquivalenceTest` |
| [s07_srp](s07_srp/README.md) | SRP: raport dzienny dla księgowości i marketingu | Extract Method, rozdzielenie helpera, Extract Class | 3 | `S07EquivalenceTest` |
| [s08_ocp](s08_ocp/README.md) | OCP na wybranej osi: formaty seansu i 4DX | Replace Type Code with Enum, dane zamiast gałęzi | 3 | `S08EquivalenceTest`, `S08NewFormatTest` |
| [s09_lsp](s09_lsp/README.md) | LSP i test kontraktowy: sala archiwalna | Extract Interface, Replace Inheritance with Delegation | 2 | `S09ContractTest`, `S09EquivalenceTest` |
| [s10_isp](s10_isp/README.md) | ISP z perspektywy klienta: gruby interfejs zaplecza | Extract Interface (role), Safe Delete | 2 | `S10ClientFakeTest`, `S10EquivalenceTest` |
| [s11_dip](s11_dip/README.md) | DIP: kierunek zależności kontra przepływ sterowania | Introduce Parameter, Extract Method, port i adapter | 3 | `S11DependencyDirectionTest`, `S11EquivalenceTest` |
| [s12_cleanarchitecture](s12_cleanarchitecture/README.md) | Clean Architecture: przypadek użycia, porty, composition root | Extract Class, porty i adaptery, Move Class, Introduce Parameter | 4 | `S12EquivalenceTest`, `S12UseCaseTest`, `S12DependencyRuleTest` |

Przewodnik prowadzącego: `src/main/resources/md/warsztat/przewodnik/03-zasady-dobrego-projektowania.md`. Zadania dla uczestników: `src/main/resources/md/warsztat/zadania/03-zasady-dobrego-projektowania.md`. Ćwiczenia do samodzielnej pracy w innych domenach: [exercises/m3](../../exercises/m3) (`ex01_gympass`, `ex02_library`, `ex03_shop_checkout`).

## Sugerowana kolejność

1. **DRY i jego granice:** [s01](s01_dryknowledge/README.md) (~12 min), [s02](s02_similarity/README.md) (~10 min), [s03](s03_falseabstraction/README.md) (~8 min), [s04](s04_drytests/README.md) (~10 min). Pokaż s01 i s02 jedna po drugiej: ta sama wiedza w różnym kodzie, potem różna wiedza w podobnym kodzie.
2. **KISS i YAGNI:** [s05](s05_kiss/README.md) (~8 min), [s06](s06_yagni/README.md) (~12 min). Na koniec pięć pytań ze slajdu o YAGNI na przykładzie s06.
3. **SOLID:** [s07](s07_srp/README.md), [s08](s08_ocp/README.md), [s09](s09_lsp/README.md), [s10](s10_isp/README.md), [s11](s11_dip/README.md) (~55 min razem). s07 wraca do lekcji z s02 w kontekście aktorów, s10 nawiązuje do LSP z s09.
4. **Granice:** [s12](s12_cleanarchitecture/README.md) (~18 min) jako podsumowanie: DIP zastosowany do całej aplikacji.

Ścieżka krótka (~75 min): s01, s02, s06, s07, s09, s11, a z s12 tylko `scripts/warsztat.sh diff m3/s12 3 4` i testy `S12UseCaseTest` oraz `S12DependencyRuleTest`.

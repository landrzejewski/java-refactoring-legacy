# m9/ex10 – „Wydzielmy to do mikroserwisu”: sześć zgłoszeń i gotowość modułu powiadomień

**Do sceny:** m9/s10 · **Slajdy:** 9.10
**Technika:** kryteria wydzielenia usługi (powody uzasadnione i niewystarczające), ocena gotowości modułu (wąski interfejs, własne dane, zdarzenia)
**Kod:** `start/ServiceExtractionAdvisor.java` · kontrakt (nie zmieniaj): `ExtractionAdvice`, `Driver`, `Verdict`, `Scenario`, `ReadinessGap`, `ModuleProfile`, publiczny konstruktor `ServiceExtractionAdvisor()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m9.ex10_service_decision.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Na spotkanie architektów trafiło sześć zgłoszeń „wydzielmy to do osobnej usługi” (`Scenario`). Przed spotkaniem ktoś napisał doradcę `ServiceExtractionAdvisor`, który ma wstępnie je ocenić. Doradca uznaje każdy argument za powód do wydzielenia, a gotowość modułu ocenia wyłącznie po liczbie operacji interfejsu. Według niego wszystkie zgłoszenia są uzasadnione, a powiadomienia sprzed m9/ex09 są gotowe do wydzielenia.

## Zadanie

Najpierw podejmij decyzje sam, a potem popraw doradcę tak, żeby je odtwarzał. Nie zmieniaj kontraktu ani opisów scenariuszy.

## Kroki

1. **Decyzja na papierze.** Dla każdego scenariusza wpisz do tabeli werdykt (uzasadniony albo niewystarczający) i jedno zdanie uzasadnienia. Dla niewystarczających dopisz, co rozwiązuje problem bez usługi.

   | Scenariusz | Werdykt | Uzasadnienie / co zamiast usługi |
   | --- | --- | --- |
   | `LOYALTY_DEPLOYMENTS` – lojalność czeka na okno wdrożeniowe sklepu | | |
   | `SEARCH_BLACK_FRIDAY` – wyszukiwarka potrzebuje 50× większej skali | | |
   | `OLD_MONOLITH` – „monolit ma 12 lat, to przestarzałe” | | |
   | `REPORTS_NEW_FRAMEWORK` – nowy framework reaktywny i nieczytelne raporty | | |
   | `PAYMENTS_PCI` – PCI DSS i dostępność 99,99% | | |
   | `GOD_ORDER_SERVICE` – `OrderService` na 4000 linii | | |

   **Dlaczego:** usługę uzasadniają potrzeby wdrożenia i działania systemu. Problemy budowy kodu rozwiązują granice wewnątrz monolitu (punkty 9.3–9.8).
2. **Popraw `classify`.** Werdykt ma zależeć od tego, czy wśród argumentów jest potrzeba działania systemu, a nie od liczby argumentów. Potem przestaw w `StartTest` hook `decisionRulesFixed()` na `true`.
   **Dlaczego:** hook zamienia testy charakteryzujące błędne odpowiedzi na testy odpowiedzi właściwych. To jawna, zamierzona zmiana zachowania.
3. **Popraw `readinessGaps`.** Moduł gotowy do wydzielenia ma wąski interfejs, własne dane i komunikuje się zdarzeniami. Każdy brak to osobna luka. Przestaw hook `checksDataAndCommunication()` na `true`.
   **Dlaczego:** moduł, który dzieli tabele albo rozmawia synchronicznie, po wydzieleniu staje się rozproszonym monolitem. Tę samą bazę albo te same wywołania obsługuje wtedy sieć.
4. **Gotowość powiadomień.** Porównaj trzy profile: `NOTIFICATIONS_BEFORE_SPLIT`, `NOTIFICATIONS_AFTER_SPLIT` (rozwiązanie m9/ex09) i `NOTIFICATIONS_WITH_READ_MODEL`. Zapisz, czego brakuje rozwiązaniu m9/ex09 i jaką zmianę wprowadziłbyś przed wydzieleniem.
   **Dlaczego:** dobry moduł w monolicie nie jest jeszcze gotową usługą. Zapytanie o kontakt klienta przy każdej wysyłce stanie się wywołaniem sieciowym.

## Na co uważać

- **Liczenie argumentów.** Dwa słabe argumenty („nowy framework” i „nieczytelny kod”) nie składają się na jeden mocny. Taki ruch wykrywają `reportsNewFramework` i `godOrderService`.
- **Słaby argument nie unieważnia mocnego.** Wyszukiwarka z dużymi klasami nadal potrzebuje innej skali. Pilnuje tego `weakArgumentDoesNotCancelStrongOne`.
- **„Inna technologia” ma dwa znaczenia.** Technologia wymagana przez obszar (inny cykl życia, biblioteka dostępna tylko na innej platformie) to powód uzasadniony. Chęć wypróbowania technologii nim nie jest. Pilnuje tego `requiredTechnologyIsNotCuriosity`.
- **Wąski interfejs to za mało.** Doradca ze start uznaje powiadomienia sprzed podziału za gotowe, bo mają trzy operacje, choć czytają cudze tabele i są wołane synchronicznie. Wykrywają to `notificationsBeforeSplit` i `notificationsAfterSplit`.
- **Tabela odczytowa to nie kopia z chwili zamówienia.** W m9/ex09 zapamiętanie telefonu przy złożeniu zamówienia było błędem. Własna tabela kontaktów aktualizowana zdarzeniami modułu klientów (np. `ContactChanged`) daje spójność ostateczną i usuwa wywołanie synchroniczne (slajd 9.6, tabela odczytowa).

## Gotowe, gdy

- Tabela z kroku 1 jest wypełniona, a werdykty zgadzają się z testami.
- `StartTest` z oboma hookami ustawionymi na `true` jest zielony, a `SolutionTest` też.
- `classify` nie zależy od liczby argumentów.
- Każda luka gotowości odpowiada jednemu kryterium ze slajdu 9.10.

## Rozwiązanie

Rozwiązanie jest w `solution/ServiceExtractionAdvisor.java`. Zbiór `OPERATIONAL_NEEDS` wymienia cztery uzasadnione powody ze slajdu, a werdykt to pytanie, czy którykolwiek z nich wystąpił.

Werdykty:

- uzasadnione: `LOYALTY_DEPLOYMENTS`, `SEARCH_BLACK_FRIDAY`, `PAYMENTS_PCI`;
- niewystarczające: `OLD_MONOLITH`, `REPORTS_NEW_FRAMEWORK` i `GOD_ORDER_SERVICE`. Te trzy rozwiązują granice modułów i refaktoryzacja (części 7 i 9.3–9.8).

Powiadomieniom po m9/ex09 brakuje tylko komunikacji zdarzeniami, bo zostało synchroniczne `contactOf`.

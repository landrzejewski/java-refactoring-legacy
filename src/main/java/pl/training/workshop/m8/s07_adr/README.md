# Moduł 8, scena s07. ADR i wykonywalny model decyzji

**Technika:** ADR (Architecture Decision Record), test architektury (fitness function), Change Signature · **Slajd:** 8.4
**Kod:** `start/pricing/TicketPricing.java`, `ADR-0007-cennik-jako-czysty-modul.md`, `ArchitectureRules.java` · **Test:** `scripts/warsztat.sh test m8/s07` (albo ⌃R w IntelliJ na `S07SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/08-strategie-i-dobre-praktyki.md`, sekcja „Scena s07”

## Teoria

Kod pokazuje, jak system jest zbudowany, ale nie mówi, dlaczego. Zapis decyzji architektonicznej (ADR, Michael Nygard) to krótki dokument o jednej decyzji o trwałych skutkach: status, kontekst, decyzja, rozważane opcje i konsekwencje, dobre i złe. Zaakceptowanego ADR się nie edytuje. Gdy decyzja się zmienia, powstaje nowy zapis, a stary dostaje status "zastąpiony przez". Nie pisze się ADR dla każdego Rename.

ADR sam nie sprawdza, czy kod go przestrzega. Reguły, które da się wyrazić formalnie, zamienia się w testy architektury (fitness functions): build zatrzymuje się, gdy ktoś złamie decyzję. W Javie robi to zwykle ArchUnit. W tej scenie robi to mała klasa `ArchitectureRules`, która czyta tekst źródeł. Każda reguła w kodzie ma identyfikator z ADR, więc komunikat testu prowadzi wprost do uzasadnienia.

Zmiana reguły wymaga nowego ADR, a nie samej edycji testu. Dzięki temu historia decyzji zostaje kompletna.

## Sytuacja

Obok kodu sceny leży `ADR-0007-cennik-jako-czysty-modul.md` (status: Zaakceptowana) z dwiema regułami: R1 pakiet `pricing` nie zależy od `notification`, R2 `pricing` nie używa `double` do kwot. W `start` cennik łamie obie:

```java
import pl.training.workshop.m8.s07_adr.start.notification.GroupMailer;
...
public double total(String organizer, int tickets, double unitPrice) {
    ...
    mailer.groupDiscountGranted(organizer, tickets);
```

Cennik, który sam wysyła maile, nie nadaje się do weryfikacji w cieniu (sceny s03 i s04), a `double` w rozliczeniach to proszenie się o błędy zaokrągleń. `S07SolutionTest.startViolatesBothRules` pokazuje naruszenia z numerem linii.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m8/s07 0 1` (0 = start).

1. **Spełnienie R1: wynik zamiast efektu (`step1`).** W pakiecie `pricing` powstaje rekord `Quote(double total, boolean groupDiscount)`. `TicketPricing.total` traci parametr `organizer`, pole mailera i import `notification`, a zwraca `Quote` (Change Signature). `BookingService` sam wysyła mail, gdy `quote.groupDiscount()` jest prawdą.
   **Dlaczego:** cennik mówi, czy rabat przyznano, a o powiadomieniu decyduje warstwa aplikacji. Maile i odpowiedzi są takie same, a w teście zostaje tylko naruszenie `ADR-0007/R2`.
2. **Spełnienie R2: Money (`step2`).** `Quote` i `TicketPricing` przechodzą na `Money`, a próg i procent rabatu dostają nazwane stałe. `BookingService` podaje cenę jednostkową jako `Money.of(...)` i wypisuje kwotę bez `String.format`.
   **Dlaczego:** lista naruszeń jest pusta, a test pilnuje, żeby tak zostało w każdym buildzie.

## Na co uważać

- ADR dla każdej drobnej decyzji: dokumentuje się decyzje o trwałym wpływie, które trudno zmienić.
- Edycja zaakceptowanego ADR zamiast nowego zapisu, który go zastępuje.
- Reguła tekstowa ma granice: pełna nazwa klasy bez importu albo refleksja ją ominą, a słowo `double` w komentarzu na końcu linii kodu da fałszywy alarm. ADR opisuje to w "Konsekwencjach".
- `ArchitectureRules` czyta pliki z katalogu `src/main/java`, więc test trzeba uruchamiać z katalogu głównego repozytorium.

## Testy

- `S07EquivalenceTest` - trzy rezerwacje (grupa 12 biletów 2D, 2 bilety IMAX, grupa 10 biletów 3D) dają tę samą odpowiedź i te same maile w start i obu krokach.
- `S07SolutionTest` - start narusza R1 (import w `TicketPricing.java:3`) i R2, krok 1 tylko R2, krok 2 jest zgodny z ADR, a ADR opisuje każdą regułę, którą sprawdza kod. Test `startViolatesBothRules` dokumentuje stan startowy i zrobi się czerwony, gdy naprawisz `start`.

## Efekt

Cennik jest czystym obliczeniem w `Money`, a `ArchitectureRules` zwraca pustą listę naruszeń. Decyzja ma dwa uzupełniające się zapisy: ADR wyjaśnia, dlaczego, a test pilnuje, czy kod nadal ją spełnia.

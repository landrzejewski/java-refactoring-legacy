# m8/s04 – Cennik, który wysyła e-maile: decyzja zapisana, sprawdzana i udokumentowana na żywo

**Slajdy:** 8.4 (Rodzaje dokumentacji i ich miejsce · Zapis decyzji architektonicznej (ADR) · Zapis decyzji (ADR) i testy architektury · Dokumentacja żywa)
**Technika:** Architecture Decision Record (M. Nygard), test architektury / fitness function (Ford, Parsons, Kua), dokumentacja żywa (C. Martraire), odwrócenie zależności przez interfejs słuchacza
**Kod:** `start/pricing/PriceService.java`, `start/notification/PriceDropMailer.java`, `start/docs/transitional-elements.md` · kontrakt (nie zmieniaj): `PriceAdmin`, `MailOutbox`, `TransitionalElement`, `PriceAlertsApp.create(MailOutbox)`
**Test:** `scripts/warsztat.sh test m8/s04` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Każdy rodzaj dokumentacji odpowiada na inne pytanie i dezaktualizuje się w innym tempie:

- **kod** mówi, co system robi;
- **komentarz** podaje nieoczywisty powód;
- **test** pokazuje przykłady i przypadki graniczne;
- **commit** opisuje jeden krok;
- **opis zmiany** podaje cel, dowody i sposób wycofania;
- **ADR** zapisuje decyzję o trwałych skutkach;
- **instrukcja operacyjna** mówi, jak wdrożyć i przywrócić system.

ADR (Nygard) ma tytuł, status, kontekst, decyzję i konsekwencje, często także odrzucone alternatywy. Przyjętego zapisu się nie edytuje. Zmiana decyzji to nowy ADR, a stary dostaje status „zastąpiony przez”. Zapisy leżą w repozytorium obok kodu.

ADR niczego nie wymusza. Regułę, którą da się wyrazić formalnie, zamienia się w test architektury (fitness function, w Javie ArchUnit). **Zmiana reguły wymaga nowego ADR, nie samej edycji testu.**

Dokumentacja historyczna (ADR) się nie zmienia. Dokumentacja bieżąca (trasy, przełączniki, zależności) dezaktualizuje się z każdą zmianą kodu. Utrzymują ją przy życiu dwie techniki:

- generowanie z kodu, który jest źródłem prawdy;
- test, który pada przy rozjeździe.

W migracjach dokumentacja bieżąca wymienia elementy przejściowe z właścicielem i warunkiem usunięcia.

## Sytuacja

```java
package ...start.pricing;

import ...start.notification.PriceDropMailer;   // cennik zna moduł powiadomień

public void changePrice(String sku, BigDecimal newPrice) {
    BigDecimal oldPrice = prices.put(sku, newPrice);
    if (oldPrice != null && newPrice.compareTo(oldPrice) < 0) {
        mailer.priceDropped(sku, newPrice);
    }
}
```

Zespół Komunikacja chce dodać powiadomienia push. Dziś oznacza to zmianę i wdrożenie cennika, który ma innego właściciela.

Nikt nie zapisał, czy ta zależność jest celowa. Plik `docs/transitional-elements.md` opisuje przełącznik `LEGACY_ALERTS`, którego w kodzie nie ma od dawna. Nie wymienia za to starego tematu wiadomości `LEGACY_SUBJECT`, który naprawdę jest elementem przejściowym.

## Kroki

0. **Przeczytaj `AdrLivingDocsContractTest`.** Tabela w Javadoc mówi, co w którym kroku da się sprawdzić automatycznie. Testy zachowania alertów są wspólne dla wszystkich kroków.
1. **Zapis decyzji (`step1`).** Pojawia się `adr/0001-pricing-does-not-notify.md`: status „Przyjęta”, kontekst, decyzja (`pricing` nie zależy od `notification`; cennik ogłasza `PriceChanged` przez `PriceListener`, który do niego należy), konsekwencje (także niekorzystne) i odrzucone alternatywy. Kod się nie zmienia.
   **Dlaczego:** decyzja poprzedza kod i wyjaśnia, *dlaczego*. Za dwa lata nikt nie „poprawi” rozwiązania, odtwarzając problem.
2. **Test architektury i naprawa (`step2`).** `PricingRules` to odpowiednik reguły ArchUnit ze slajdu: `notification` może zależeć od `pricing`, odwrotnie nie. Cennik dostaje `PriceListener` i `PriceChanged`, a `PriceDropMailer` implementuje słuchacza i sam decyduje, co jest obniżką. Składanie (`PriceAlertsApp`) rejestruje słuchacza w metodzie `wireListenersSynchronously`.
   **Dlaczego:** reguła sprawdzana przy każdym buildzie nie rozejdzie się z kodem. Kierunek zależności odwraca interfejs, który należy do cennika. Zachowanie alertów się nie zmienia.
3. **Rejestr elementów przejściowych (`step3`).** `TransitionalElements.ALL` to lista w kodzie (nazwa, właściciel, warunek usunięcia). Dokument poprawiono ręcznie, a test porównuje jego tabelę z rejestrem i sprawdza, czy każdy wpis wskazuje istniejący element kodu.
   **Dlaczego:** dokument bieżący bez testu rozjechał się z kodem i nic tego nie zasygnalizowało. Teraz rozjazd kończy się czerwonym buildem.
4. **Dokument generowany (`step4`).** `TransitionalElements.markdown()` i `main` zapisują plik. Test w `Step4Test` porównuje plik z wygenerowaną treścią bajt w bajt.
   **Dlaczego:** źródłem prawdy jest kod. Ręczna edycja dokumentu jest wykrywana, a poprawka to ponowne wygenerowanie.

## Na co uważać

- **Wyciszenie reguły zamiast naprawy**, np. dopisanie `"pricing" -> Set.of("notification")` do `PricingRules.ALLOWED`. Test przejdzie, ale ADR mówi co innego. Zmiana reguły wymaga nowego ADR. `enforcedRuleIsBackedByAcceptedAdr` sprawdza, czy egzekwowana reguła ma przyjęty zapis, a przegląd sprawdza, czy mapa zgadza się z zapisem.
- **Interfejs słuchacza w złym module.** Jeśli `PriceListener` trafi do `notification`, cennik nadal go importuje i reguła pada (`pricingDoesNotDependOnNotification`).
- **Zmiana zachowania przy odwracaniu zależności**, np. wiadomość także przy podwyżce, albo zanim cena zostanie zapisana. Łapią to `priceDropMailsSubscribersAfterSave` (dziennik pokazuje cenę w systemie w chwili wysyłki) i `noMailWithoutDrop`.
- **Edycja przyjętego ADR.** Przyjętego zapisu się nie zmienia, tylko zastępuje nowym. Tego nie sprawdza test, tylko przegląd.
- **Reguła bez samotestu.** `ArchitectureRuleSelfTest` podrzuca naruszenie w `@TempDir` i sprawdza, czy reguła je widzi. Reguła, która niczego nie wykrywa, przechodzi zawsze.
- **Ograniczenie narzędzia.** `SourceDependencies` czyta tekst źródeł, a nie skompilowane klasy. W prawdziwym projekcie tę samą regułę zapisuje się w ArchUnit.

## Testy

- `AdrLivingDocsContractTest` (abstrakcyjny) ma trzy grupy:
  - „alerty cenowe”: identyczne dla wszystkich kroków;
  - „zapis decyzji i test architektury”: oczekiwane naruszenia podaje hook `expectedViolations()`, a ADR jest sprawdzany od `step1`;
  - „dokumentacja żywa”: od `step3`, wcześniej pomijana przez `assumeTrue`.
- `ArchitectureRuleSelfTest` to samotest reguły na podrzuconych źródłach.
- `Step4Test.documentIsGeneratedFromRegistry` sprawdza zgodność bajtową z generatorem, tylko w ostatnim kroku.

## Efekt

Powiadomienia push to nowy słuchacz w nowym module, bez zmiany cennika. Zależność, której ADR zabrania, zatrzyma build z komunikatem wskazującym moduły. Lista elementów przejściowych jest zawsze aktualna i każdy wpis ma właściciela, którego można zapytać, kiedy element zniknie.

## Pytanie kontrolne

Ktoś zmienia test architektury tak, żeby dopuszczał zależność `pricing -> notification`, bo „tak było szybciej”. Co powinno się stać z ADR-0001 i dlaczego sama zmiana testu nie wystarczy?

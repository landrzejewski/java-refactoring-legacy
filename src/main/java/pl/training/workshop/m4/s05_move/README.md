# m4/s05 – Przypomnienia o płatnościach: zaległość należy do faktury, termin do umowy

**Slajdy:** 4.5 (Zazdrość o dane i właściwe miejsce metody · Przeniesienie metody · Ograniczenia przeniesienia metody · Przeniesienie pola · Dane wspólne i trwałe przy przenoszeniu pola)
**Technika:** przeniesienie metody / Move Method, przeniesienie pola / Move Field (Fowler, wyd. 2: Move Function, Move Field); Information Expert (Larman, GRASP)
**Kod:** `start/PaymentReminderService.java`, `start/Invoice.java`, `start/PaymentAgreement.java`, `start/Customer.java`, `start/BillingModule.java` · kontrakt (nie zmieniaj): `Billing`, `Mailer`, konstruktor `BillingModule(Mailer)`
**Test:** `scripts/warsztat.sh test m4/s05` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

**Zazdrość o dane** (Feature Envy) to metoda, która korzysta z danych innego obiektu częściej niż z danych własnej klasy. Larman nazywa zasadę przydziału odpowiedzialności **ekspertem informacji**: zadanie dostaje klasa, która ma potrzebne dane. Ocena, czy faktura jest zaległa, należy do faktury.

**Przeniesienie metody:** sprawdź, z czego metoda korzysta i czy nie jest polimorficzna. Skopiuj ją do klasy docelowej. Stara metoda deleguje. Przełączaj wywołujących pojedynczo, na końcu usuń starą. Nie przenosi się metod **koordynujących** kilka obiektów (rezerwacja, płatność, poczta). Nie przenosi się też metod z regułą, która zmienia się niezależnie od danych. Gdy przenoszona metoda potrzebuje wielu pól źródła, referencja zwrotna tworzy cykl zależności. **Przeniesienie zmienia obsługę `null`:** serwis mógł zwracać `false` dla `invoice == null`, a `invoice.isOverdue(today)` na `null` rzuca NPE, zanim metoda się wykona.

**Przeniesienie pola:** pole należy do klasy, która reprezentuje pojęcie opisywane przez jego wartość. Termin płatności wynika z umowy z klientem, a nie z faktury. Mechanika:

1. schowaj pole za metodą dostępu;
2. upewnij się, że źródło ma dostęp do celu;
3. metoda dostępu czyta z celu;
4. usuń pole.

Pułapki: przeniesienie do obiektu **współdzielonego** zmienia znaczenie danych. Dotąd każda faktura miała własny termin, teraz wszystkie czytają jedną wartość. Nie utrzymuje się też dwóch niezależnie zapisywanych kopii. Pole bywa częścią formatu trwałego (kolumna, JSON, `equals`/`hashCode`).

## Sytuacja

```java
public class PaymentReminderService {
    public boolean isOverdue(Invoice invoice, LocalDate today) {   // korzysta tylko z danych faktury
        if (invoice == null) {
            return false;
        }
        return invoice.paidAt() == null
                && invoice.issuedAt().plusDays(invoice.paymentTermDays).isBefore(today);
    }
```

`Invoice.paymentTermDays` to publiczne pole kopiowane w konstruktorze z `customer.agreement()`. `BillingModule` szuka faktur w mapie: dla nieznanego numeru podaje `null`, a serwis to toleruje. Nowa reguła („zaległa dopiero po 3 dniach karencji”) wymagałaby zmian w serwisie przypomnień, choć dotyczy faktury.

## Kroki

0. **Przeczytaj `BillingContractTest`.** Trzy testy łapią pułapki slajdu:
   - `unknownInvoiceIsNotOverdue` i `unknownInvoiceOnReminderListIsSkipped`: `null`;
   - `agreementChangeDoesNotMoveExistingDueDate`: znaczenie danych.
1. **Move Method (`step1`).** Kursor na `isOverdue` w serwisie, F6, cel: parametr `invoice`. IntelliJ zrobi z niego `Invoice.isOverdue(LocalDate today)`. Serwis zostaje z treścią `return invoice != null && invoice.isOverdue(today);`.
   **Dlaczego:** metoda nie jest polimorficzna i używa tylko danych faktury. Serwis deleguje i zachowuje jawną obsługę `null`, więc żaden klient nie widzi zmiany.
2. **Klienci (`step2`).** `BillingModule.isOverdue` i pętla w `remindAll` pytają fakturę wprost. Każde z tych miejsc pilnuje `null`, bo mapa może zwrócić `null`. Delegująca metoda serwisu znika. `remindAll` **zostaje** w serwisie.
   **Dlaczego:** `remindAll` koordynuje fakturę, klienta i pocztę, więc nie należy do żadnego z nich.
3. **Pole za metodą dostępu (`step3`).** ⌃T → Encapsulate Fields na `paymentTermDays`: pole `private final`, odczyt `paymentTermDays()`. Kompilator wskaże wszystkie bezpośrednie odczyty.
   **Dlaczego:** pierwszy krok Move Field. Odtąd wszystkie odczyty przechodzą przez jedno miejsce, więc źródło danych da się zmienić bez zmian u klientów.
4. **Move Field (`step4`).** Faktura trzyma `PaymentAgreement agreement` (umowę z chwili wystawienia), a `paymentTermDays()` zwraca `agreement.paymentTermDays()`. Pole `int` znika.
   **Dlaczego:** termin to cecha umowy. `PaymentAgreement` jest rekordem, czyli niezmienną wartością, a `changeAgreement` tworzy nową umowę. Stare faktury wskazują więc starą umowę i zachowują swój termin, tak jak przy kopiowaniu liczby. Znaczenie danych zostaje bez zmian.

## Na co uważać

- **`null` po przeniesieniu.** Klient, który zamienił `reminders.isOverdue(invoices.get(n), today)` na `invoices.get(n).isOverdue(today)`, rzuca NPE dla nieznanego numeru. Łapią to `unknownInvoiceIsNotOverdue` (próba w `BillingModule`) i `unknownInvoiceOnReminderListIsSkipped` (próba w `remindAll`).
- **Pole przeniesione przez referencję do klienta.** `return customer.agreement().paymentTermDays();` wygląda na Move Field, ale czyta **aktualną** umowę klienta. Nowa umowa przesuwa wtedy terminy już wystawionych faktur. Łapie to `agreementChangeDoesNotMoveExistingDueDate` (próba w `step4`: `false` zamiast `true`). Tak samo działałaby modyfikowalna umowa współdzielona przez faktury.
- **Dwie kopie.** Pole `int` obok `agreement` „na okres przejściowy”, zapisywane w dwóch miejscach, rozjedzie się przy pierwszym zapisie do jednej z kopii. Dlatego krok 4 usuwa pole w tym samym kroku, w którym metoda dostępu zaczyna czytać umowę.
- **Granica terminu.** `isBefore(today)`: w dniu terminu faktura nie jest zaległa. Łapie to `dueDateItselfIsNotOverdue`, gdyby ktoś przy przenoszeniu „uprościł” warunek do `!isAfter`.
- **Format trwały.** W prawdziwej encji przeniesienie pola to migracja kolumny i zmiana JSON. Tutaj `Invoice` nie jest zapisywana ani nie ma `equals`, więc tego kosztu nie ma.

## Testy

`BillingContractTest` (abstrakcyjny, 7 testów) przechodzi dla `start` i każdego kroku:

- granica terminu i opłacona faktura;
- nieznany numer w zapytaniu i na liście przypomnień;
- dokładna treść przypomnienia, wysyłanego tylko do zaległych;
- zmiana umowy po wystawieniu i faktura wystawiona po zmianie.

Testy mówią numerami faktur, a nie obiektami, więc działają bez zmian, gdy wewnątrz przesuwają się metody i pola.

## Efekt

`Invoice.isOverdue(today)` to jedno miejsce reguły zaległości: karencja albo dni wolne to zmiana w fakturze. Termin płatności ma jedno źródło, umowę, a znaczenie „termin z umowy, na której wystawiono fakturę” jest zapisane w kodzie. Serwis przypomnień tylko koordynuje.

## Pytanie kontrolne

Dlaczego `remindAll` nie przenosimy do `Invoice`, choć korzysta z danych faktury? Co by się stało z zależnościami, gdyby faktura musiała znać `Mailer`?

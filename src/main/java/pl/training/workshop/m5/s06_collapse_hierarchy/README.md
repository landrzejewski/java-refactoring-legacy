# m5/s06 – Puste podklasy powiadomień, które są znacznikami: spłaszczenie hierarchii

**Slajdy:** 5.6 (Spłaszczenie hierarchii · Mechanika i ograniczenia spłaszczenia hierarchii) oraz 5 (bez numeru) – Użycia hierarchii poza deklaracjami klas · Hierarchia klas w zapisanych danych
**Technika:** Collapse Hierarchy (Fowler), Replace Constructor with Factory Function (Fowler)
**Kod:** `start/EmailNotification.java`, `start/NotificationRouter.java`, `start/NotificationTemplates.java`, `start/NotificationStore.java` · kontrakt (nie zmieniaj): `NotificationService`, `NotificationView`, `Channel`, `Outbox`; konstruktor `NotificationCenter(Outbox, Properties)`
**Test:** `scripts/warsztat.sh test m5/s06` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Po przenoszeniu zachowania w górę i w dół podklasa może przestać się czymkolwiek różnić od klasy bazowej. Sygnały ze slajdu 5.6:

- podklasa bez pól i bez nadpisanych metod;
- metody, które tylko wołają wersję z `super`;
- para klas zmieniana zawsze razem.

Taki poziom zwiększa liczbę klas i sugeruje rozróżnienie, którego nie ma. Mechanika: wybierz klasę, która zostaje; przenieś do niej stan i zachowanie; jedyną rzeczywistą różnicę (tu: kanał) zapisz w metodzie fabrykującej; przełącz klientów; usuń pustą klasę.

Ograniczenie: **pusta klasa może być znacznikiem**. Zależą od niej `instanceof`, nazwy klas w konfiguracji, rejestracje w kontenerze DI i kolumna rozróżniająca typ w bazie. Wyszukanie `extends` ich nie pokaże. Przed usunięciem szuka się pełnej nazwy klasy także w plikach tekstowych i w danych. W bibliotece usuwana klasa zostaje na co najmniej jedno wydanie jako `@Deprecated`.

## Sytuacja

```java
public class EmailNotification extends Notification {
    public EmailNotification(String to, String body) { super(to, body, Channel.EMAIL); }
}
```

`EmailNotification` i `SmsNotification` to same konstruktory. Kanał i tak jest polem `Notification`. Mimo to nazwy podklas są używane w trzech miejscach poza deklaracjami klas:

- `NotificationRouter`: `if (notification instanceof EmailNotification)`;
- `NotificationTemplates`: klucz szablonu to `getClass().getSimpleName()`, a plik `notification-templates.properties` na produkcji ma klucze `EmailNotification` i `SmsNotification`;
- `NotificationStore`: kolumna `type` w tabeli powiadomień trzyma nazwę klasy, a w bazie leżą już wiersze z tymi wartościami.

Usunięcie podklas „bo są puste” kompiluje się po zmianie routera, ale psuje konfigurację i odczyt danych.

## Kroki

0. **Przeczytaj testy w grupie „zapisane dane”.** Wiersz `type=EmailNotification` to dane z produkcji, a plik szablonów w teście to konfiguracja z produkcji. Żadnego z nich refaktoryzacja nie może zmienić.
1. **Metody fabrykujące (`step1`).** `Notification.email(...)` i `Notification.sms(...)` na razie tworzą obiekty podklas. `NotificationCenter` i `NotificationStore.fromRow` korzystają z fabryk.
   **Dlaczego:** wywołanie konstruktora podklasy zawsze tworzy obiekt tej podklasy, a fabryka może później zwracać coś innego. Po tym kroku tylko fabryki wiedzą, że podklasy istnieją.
2. **`instanceof` na kanał (`step2`).** Router sprawdza `notification.channel() == Channel.EMAIL`.
   **Dlaczego:** to pierwsze użycie znacznika. Kanał już jest w obiekcie, więc warunek wyraża tę samą różnicę bez typu.
3. **Klucze i kolumna `type` z kanału, zmapowane na istniejące wartości (`step3`).** Pakietowa klasa `NotificationTypes` odwzorowuje `EMAIL ↔ "EmailNotification"` i `SMS ↔ "SmsNotification"`. Korzystają z niej szablony i zapis.
   **Dlaczego:** nazwa klasy w danych i konfiguracji to format, nie szczegół implementacji. Zachowujemy wartości, zmieniamy tylko to, skąd się biorą. Podklasy jeszcze istnieją, więc testy przechodzą tak samo jak wcześniej.
4. **Usunięcie podklas (`step4`).** Fabryki tworzą `new Notification(to, body, Channel.EMAIL)`, konstruktor jest prywatny, klasa `final`. `EmailNotification` i `SmsNotification` znikają.
   **Dlaczego:** żadne miejsce nie zależy już od ich istnienia. To ostatni, najmniejszy ruch.

## Na co uważać

- **Spłaszczenie bez kroku 3.** Gdy podklasy znikną, a szablony i zapis dalej używają `getClass().getSimpleName()`, klucz brzmi `Notification`. Kod się kompiluje, a padają `templateFoundForEveryChannel`, `routesByChannel`, `missingTemplateNamesTheKey`, `loadedSmsIsRoutedAsSms` i `newRowsKeepStoredTypeValues` (próba pułapki: wszystkie pięć testów korzystających z szablonów lub zapisu).
- **„Ładniejsza” wartość w kolumnie `type`.** Zapis `channel().name()` (`EMAIL`) wygląda czyściej, ale zmienia format danych. Nowe wiersze różnią się od starych, a raporty i inne systemy czytające tabelę przestają je rozpoznawać. Łapie to `newRowsKeepStoredTypeValues`. Zmiana wartości wymaga migracji danych (punkt 8.6) – to już nie refaktoryzacja.
- **Odczyt tylko nowych wartości.** `oldRowStillLoads` pilnuje, że wiersze zapisane przed zmianą nadal się wczytują.
- **Biblioteka.** Gdyby `EmailNotification` była częścią publicznego API, w kroku 4 zostałaby jako `@Deprecated` na jedno wydanie, z konstruktorem delegującym do `Notification.email(...)`.

## Testy

- `CollapseHierarchyContractTest` ma dwie grupy: tworzenie i wysyłka (kanały, routing, szablon dla każdego kanału, komunikat braku szablonu) oraz zapisane dane (wartości kolumny `type`, odczyt starego wiersza, routing wczytanego SMS-a, nieznany typ).
- Jedyny hook to `newService(outbox, templates)`. Testy tworzą powiadomienia przez `NotificationService`, a nie konstruktorami podklas, bo te znikają w kroku 4. Dlatego `StartTest` … `Step4Test` różnią się tylko pakietem.

## Efekt

Jedna klasa `Notification` z dwiema fabrykami. Nowy kanał (np. push) to wartość `Channel`, gałąź w fabryce i wpis w `NotificationTypes` – bez nowej klasy i bez szukania jej nazwy po plikach konfiguracyjnych.

## Pytanie kontrolne

Gdzie poza deklaracjami klas trzeba szukać nazwy klasy przed usunięciem jej z hierarchii i dlaczego kompilator nie pomoże w żadnym z tych miejsc?

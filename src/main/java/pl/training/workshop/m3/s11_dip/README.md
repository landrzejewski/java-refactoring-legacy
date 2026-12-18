# Moduł 3, scena s11. DIP - kierunek zależności kontra przepływ sterowania

**Technika:** Introduce Parameter, Extract Method, Extract Interface (z potrzeby), Move Method · **Slajd:** 3.2 (Zasada odwrócenia zależności, DIP a wstrzykiwanie zależności)
**Kod:** `start/app/ConfirmReservation.java` (szczegół techniczny: `start/infra/SmtpMailSender.java`, composition root: `start/Main.java`) · **Test:** `scripts/warsztat.sh test m3/s11` (albo ⌃R w IntelliJ na `S11DependencyDirectionTest` i `S11EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/03-zasady-dobrego-projektowania.md`, sekcja „Scena s11”

## Teoria

Zasada odwrócenia zależności (Martin) ma dwie części: moduły wysokiego poziomu (reguły biznesowe) nie zależą od modułów niskiego poziomu (szczegóły techniczne), oba zależą od abstrakcji; abstrakcje nie zależą od szczegółów, to szczegóły zależą od abstrakcji. Odwrócenie polega na tym, że interfejs należy do strony reguł, leży w jej pakiecie i jest nazwany jej językiem, a klasa techniczna go implementuje.

Warto rozróżnić dwie strzałki. Przepływ sterowania mówi, kto kogo woła w czasie działania. Zależność źródłowa mówi, kto kogo importuje. Bez DIP obie biegną w tę samą stronę: polityka woła SMTP i importuje SMTP. Z DIP sterowanie nadal płynie od polityki do SMTP, ale import biegnie odwrotnie, od techniki do polityki.

DIP to nie dependency injection. Wstrzyknięcie konkretnej klasy przez konstruktor zmienia tylko miejsce tworzenia obiektu, a import szczegółu w polityce zostaje. Port powinien opisywać potrzebę klienta („powiadom klienta”), a nie kształt technologii (`send(to, mime)`). Port skopiowany z API biblioteki i tak zmieni się przy zmianie kanału.

## Sytuacja

Przypadek użycia `app.ConfirmReservation` sam tworzy `infra.SmtpMailSender`, składa nagłówki MIME i interpretuje kody SMTP:

```java
private final SmtpMailSender mail = new SmtpMailSender("smtp.kino.pl", 25);
...
String mime = "To: " + reservation.email() + "\r\nSubject: Rezerwacja\r\n\r\n" + message;
String reply = mail.send(reservation.email(), mime);
if (!reply.startsWith("250")) {
    throw new IllegalStateException("SMTP odrzucil: " + reply);
}
```

Import i przepływ sterowania biegną w tę samą stronę, `app -> infra`. Polityki nie da się przetestować bez „wysłania maila”, a zmiana kanału na SMS wymaga edycji reguły biznesowej. `Main` to composition root wariantu: test woła tylko `Main.confirmReservation()`, więc zmiany konstruktorów go nie psują.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m3/s11 0 1` (0 = start).

1. **Introduce Parameter (`step1`).** `SmtpMailSender` przychodzi przez konstruktor `ConfirmReservation`, a tworzy go `Main`.
   **Dlaczego:** to dependency injection, ale jeszcze nie DIP. `import ...infra.SmtpMailSender` nadal stoi w polityce. Pokazujemy to celowo, żeby oddzielić oba pojęcia.
2. **Extract Method (`step2`).** Składanie MIME, `mail.send` i sprawdzenie kodu trafiają do prywatnej metody `notifyCustomer(email, message)`. `confirm` woła już tylko ją.
   **Dlaczego:** tak wygląda port, zanim stanie się interfejsem: potrzeba nazwana językiem polityki, technologia w jednym miejscu. Nie robimy Extract Interface z `SmtpMailSender`, bo dostalibyśmy port o kształcie technologii.
3. **Port po stronie polityki, adapter w `infra` (`step3`).** W `app` powstaje interfejs `CustomerNotifier`, w `infra` adapter `SmtpCustomerNotifier`, do którego przenosimy ciało `notifyCustomer` (Move Method). `ConfirmReservation` zależy od portu, `Main` składa graf.
   **Dlaczego:** import `infra` znika z polityki, a adapter importuje `app`. Sterowanie nadal płynie `app -> infra`, zależność źródłowa biegnie `infra -> app`. To jest DIP.

## Na co uważać

- „Mamy `@Autowired`, więc mamy DIP”. Krok 1 pokazuje, że nie.
- Port odbijający API technologii, np. `send(host, port, mime)`. Wymiana kanału na SMS i tak zmieni politykę.
- Wyjątek technologii w kontrakcie portu (np. `SQLException`, wyjątek biblioteki pocztowej). Adapter tłumaczy kod SMTP na `IllegalStateException`, więc polityka nie zna protokołu.
- Kontener DI nie jest potrzebny. Wystarczy ręczny composition root (`Main`).

## Testy

- `S11EquivalenceTest`:
  - `everyStepConfirmsTheSame` - start i trzy kroki tak samo potwierdzają poprawną rezerwację, zgłaszają odrzucenie adresu przez serwer (550) i rezerwację bez miejsc;
  - `stepsSendTheSameMimeMessage` - od kroku 1 sprawdza też, że przez SMTP poszła identyczna wiadomość MIME.
- `S11DependencyDirectionTest` - dowód tezy, bez start (edytowanego na żywo):
  - `step1AndStep2PolicyDependsOnInfrastructure` - pola przypadku użycia w krokach 1 i 2 mają typy z pakietu `infra`, więc DI nie zmieniło kierunku;
  - `step3PolicyDependsOnlyOnItsOwnPort` - w kroku 3 żadne pole nie ma typu z `infra`, a adapter z `infra` implementuje port z `app` (zależność `infra -> app`);
  - `step3PolicyIsTestableWithAHandWrittenFake` - politykę testuje się lambdą zamiast SMTP.

## Efekt

Polityka zna tylko swój port i rekord `Reservation`. Sterowanie nadal płynie do `infra`, ale import biegnie odwrotnie. Politykę testuje się lambdą, a zmiana kanału powiadomień to nowy adapter i jedna linia w `Main`.

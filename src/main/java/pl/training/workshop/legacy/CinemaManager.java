package pl.training.workshop.legacy;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Supplier;

/**
 * CineLegacy - "serce" starego systemu kina.
 *
 * <p>Klasa robi wszystko: repertuar, rezerwacje, cennik, płatności,
 * zwroty, program lojalnościowy, powiadomienia, raporty i rozliczenia
 * z dystrybutorem. Z niej wycięto sceny warsztatu (moduły 2-9).
 *
 * <p>NIE REFAKTORYZUJ tej klasy bezpośrednio - chroni ją
 * CinemaManagerGoldenMasterTest, a sceny pracują na kopiach: m7/s13 na pełnej kopii
 * (kampania Remove God Class), m9/s06 na wyniku tej kampanii, m8/s01 na kopii cennika
 * z {@link #book}, a m8/s03 na jego uproszczonej wersji. Ten sam kod istnieje w C# i TypeScript i daje identyczny wynik
 * golden master (src/test/resources/workshop/cinema-manager.approved.txt).
 *
 * <p>To celowo zły kod. Zapachy, które tu widać, są materiałem kolejnych modułów
 * (pełna lista z odwołaniami do scen: README.md w tym pakiecie):
 * <ul>
 *   <li>God Class: dziewięć obszarów odpowiedzialności w jednej klasie (m3/s07, m7/s13, m9/s06);</li>
 *   <li>rekordy jako {@code Object[]} z indeksami zamiast pól, opis układu w {@link LegacyDb} (m7/s13 krok 3);</li>
 *   <li>kody typu {@code int} i {@code String} zamiast typów: format, status, typ biletu (m6/s03, m6/s08, m6/s01);</li>
 *   <li>magiczne liczby w cenniku, zwrotach i rozliczeniach (m4/s03);</li>
 *   <li>{@code double} na pieniądze i ręczne {@code Math.round} (m7/s14, typ {@code shared.Money});</li>
 *   <li>„grot strzały” w {@link #book} i długie metody z kilkoma odpowiedzialnościami (m7/s07, m7/s03);</li>
 *   <li>powiadomienia i program lojalnościowy wołane na sztywno z logiki płatności (m6/s09, m9/s05);</li>
 *   <li>globalny, statyczny stan i statyczne zależności bez szwu (m7/s01, m7/s15, m9/s02).</li>
 * </ul>
 */
public class CinemaManager {
    // format: 1 = 2D, 2 = 3D, 3 = IMAX
    // status: 0 = NEW, 1 = PAID, 2 = USED, 3 = EXPIRED, 4 = CANCELLED
    // typ biletu: N = normalny, S = student, E = senior, C = dziecko
    // Zapach: kody typu opisane tylko w komentarzu. Kompilator nie odróżni formatu od statusu,
    // a nowy kod trzeba dopisać w każdym if. Patrz m6/s03 (format jako typ) i m6/s08 (status jako Stan).

    /**
     * Hak dla testów dodany "na chwilę" w 2019 roku.
     *
     * <p>Statyczny, mutowalny zegar: test podmienia go dla wszystkich naraz i musi pamiętać o przywróceniu
     * (patrz CinemaManagerScript). To prymitywny szew (slajd 2.8). Porządny szew to zegar
     * przekazany z zewnątrz, patrz m7/s01.
     */
    static Supplier<LocalDateTime> clock = LocalDateTime::now;

    public void addScreening(String id, String title, int format,
            LocalDateTime start, int rows, int seatsPerRow, int vipFromRow) {
        LegacyDb.SCREENINGS.put(id, new Object[] {title, format, start, rows,
                seatsPerRow, vipFromRow, new HashSet<String>()});
    }

    /**
     * Rezerwacja miejsc. Zwraca numer rezerwacji albo tekst "ERROR: ..." (błąd jako zwykły String).
     *
     * <p>Jedna metoda robi cztery rzeczy: waliduje, wycenia, zapisuje i wysyła mail (m7/s03).
     * Walidacja tworzy „grot strzały”: główna ścieżka leży na trzecim poziomie zagnieżdżenia,
     * a komunikaty błędów są daleko od warunków, które je wywołują (m7/s07, m7/s12).
     * {@code web} to flaga sterująca (włącza opłatę), a {@code ownGlasses} to dana klienta (m7/s10).
     */
    public String book(String screeningId, String email, String phone,
            String[] seats, String[] types, boolean web, boolean ownGlasses) {
        Object[] s = LegacyDb.SCREENINGS.get(screeningId);
        if (s != null) {
            if (seats != null && seats.length > 0) {
                if (types != null && types.length == seats.length) {
                    @SuppressWarnings("unchecked")
                    Set<String> taken = (Set<String>) s[6];
                    // pułapka: duplikat w jednym żądaniu (np. A1, A1) przejdzie, bo taken nie zmienia się w pętli
                    for (String seat : seats) {
                        if (taken.contains(seat)) {
                            return "ERROR: seat taken " + seat;
                        }
                        int row = Integer.parseInt(seat.substring(1));
                        char letter = seat.charAt(0);
                        if (row > (Integer) s[3] || letter - 'A' >= (Integer) s[4]) {
                            return "ERROR: no such seat " + seat;
                        }
                    }
                    // Cennik wpleciony w rezerwację: double i magiczne liczby (m4/s02, m4/s03).
                    // Tę pętlę kopiuje m8/s01 (Branch by Abstraction), a w uproszczeniu m8/s03 (Parallel Run).
                    double sum = 0;
                    for (int i = 0; i < seats.length; i++) {
                        double p = 0;
                        int f = (Integer) s[1];
                        if (f == 1) {
                            p = 25.00;
                        } else if (f == 2) {
                            p = 32.00;
                        } else if (f == 3) {
                            p = 40.00;
                        }
                        if (types[i].equals("S")) {
                            p = p - p * 0.25;
                        } else if (types[i].equals("E")) {
                            p = p - p * 0.30;
                        } else if (types[i].equals("C")) {
                            p = p - p * 0.40;
                        }
                        if (((LocalDateTime) s[2]).getHour() < 12) {
                            p = p - 5;
                        }
                        // próg VIP to dana sali, a siedzi w rekordzie seansu (m4/s08)
                        if (Integer.parseInt(seats[i].substring(1)) >= (Integer) s[5]) {
                            p = p + 10;
                        }
                        if (f == 2 && !ownGlasses) {
                            p = p + 3;
                        }
                        sum = sum + p;
                    }
                    if (seats.length >= 10) {
                        sum = sum - sum * 0.10;
                    }
                    sum = Math.round(sum * 100) / 100.0; // double na pieniądze: zaokrąglenie ręcznie (m7/s14)
                    double total = sum;
                    if (web) {
                        total = total + 2.00 * seats.length;
                    }
                    String id = "B" + (LegacyDb.sequence++);
                    for (String seat : seats) {
                        taken.add(seat);
                    }
                    // rekord jako Object[]: znaczenie pozycji zna tylko komentarz w LegacyDb (m7/s13 krok 3)
                    LegacyDb.BOOKINGS.put(id, new Object[] {screeningId, email, phone,
                            seats, types, web, total, 0, clock.get(), null, sum});
                    LegacyMailer.send(email, "Rezerwacja " + id,
                            "Film: " + s[0] + ", miejsca: " + String.join(",", seats)
                                    + ", do zaplaty: " + fmt(total));
                    return id;
                } else {
                    return "ERROR: types do not match seats";
                }
            } else {
                return "ERROR: no seats";
            }
        } else {
            return "ERROR: no screening " + screeningId;
        }
    }

    /**
     * Płatność za rezerwację. Zwraca "OK" albo "ERROR: ...".
     *
     * <p>Reguły przejść statusu są zapisane jako łańcuch if na kodach int i powtarzają się w
     * {@link #cancel}, {@link #use} i {@link #expireOld} (m6/s08). Po udanym obciążeniu metoda
     * na sztywno nalicza punkty, wysyła mail i SMS (m6/s09, m9/s05). Uwaga: rezerwacja starsza niż
     * 15 minut ma nadal status NEW, dopóki nikt nie wywoła {@link #expireOld}, więc da się ją opłacić.
     */
    public String pay(String bookingId, String card) {
        Object[] b = LegacyDb.BOOKINGS.get(bookingId);
        if (b == null) {
            return "ERROR: no booking";
        }
        int status = (Integer) b[7];
        if (status == 1) {
            return "ERROR: already paid";
        } else if (status == 2) {
            return "ERROR: already used";
        } else if (status == 3) {
            return "ERROR: expired";
        } else if (status == 4) {
            return "ERROR: cancelled";
        }
        if (!LegacyPaymentGateway.charge(card, (Double) b[6])) {
            LegacyMailer.send((String) b[1], "Platnosc odrzucona", "Rezerwacja " + bookingId);
            return "ERROR: payment declined";
        }
        b[7] = 1; // zmiana statusu przez zapis do tablicy: nikt nie pilnuje dozwolonych przejść
        b[9] = card;
        String email = (String) b[1];
        // reguła punktów (1 pkt za pełne 10.00) zapisana drugi raz w cancel: duplikacja wiedzy (m3/s01)
        int points = (int) (((Double) b[10]) / 10);
        LegacyDb.LOYALTY.put(email, LegacyDb.LOYALTY.getOrDefault(email, 0) + points);
        // powiadomienia na sztywno: każdy nowy odbiorca to zmiana tej metody (m6/s09)
        LegacyMailer.send(email, "Bilety " + bookingId, "Oplacono " + fmt((Double) b[6])
                + ", punkty: +" + points);
        if (b[2] != null) {
            LegacyMailer.sms((String) b[2], "CineLegacy: bilety " + bookingId + " oplacone");
        }
        return "OK";
    }

    /**
     * Anulowanie rezerwacji. Zwraca "REFUND kwota" albo "ERROR: ...".
     *
     * <p>Reguła zwrotu (24 h, 50%, potrącenie 3.00, nie poniżej zera) jest wpleciona w obsługę statusu,
     * miejsc, bramki płatności i punktów. Tę regułę testuje m2/s02, hermetyzuje m4/s12,
     * a na {@code BigDecimal} przenosi m7/s14.
     */
    public String cancel(String bookingId) {
        Object[] b = LegacyDb.BOOKINGS.get(bookingId);
        if (b == null) {
            return "ERROR: no booking";
        }
        int status = (Integer) b[7];
        if (status == 2 || status == 3 || status == 4) {
            return "ERROR: cannot cancel";
        }
        Object[] s = LegacyDb.SCREENINGS.get((String) b[0]);
        @SuppressWarnings("unchecked")
        Set<String> taken = (Set<String>) s[6];
        for (String seat : (String[]) b[3]) { // ta sama pętla zwalniania miejsc jest w expireOld
            taken.remove(seat);
        }
        b[7] = 4;
        double refund = 0;
        if (status == 1) {
            LocalDateTime now = clock.get();
            LocalDateTime start = (LocalDateTime) s[2];
            double tickets = (Double) b[10];
            if (!now.isBefore(start)) {
                refund = 0;
            } else if (Duration.between(now, start).toHours() >= 24) { // toHours obcina: 23 h 59 min to 23
                refund = tickets;
            } else {
                refund = tickets * 0.5;
            }
            refund = refund - 3.00;
            if (refund < 0) {
                refund = 0;
            }
            refund = Math.round(refund * 100) / 100.0;
            if (refund > 0) {
                LegacyPaymentGateway.refund((String) b[9], refund);
            }
            String email = (String) b[1];
            int points = (int) (tickets / 10);
            LegacyDb.LOYALTY.put(email, Math.max(0, LegacyDb.LOYALTY.getOrDefault(email, 0) - points));
        }
        LegacyMailer.send((String) b[1], "Anulowano " + bookingId, "Zwrot: " + fmt(refund));
        return "REFUND " + fmt(refund);
    }

    public void expireOld() {
        LocalDateTime now = clock.get();
        for (Map.Entry<String, Object[]> e : LegacyDb.BOOKINGS.entrySet()) {
            Object[] b = e.getValue();
            if ((Integer) b[7] == 0
                    && Duration.between((LocalDateTime) b[8], now).toMinutes() >= 15) {
                b[7] = 3;
                Object[] s = LegacyDb.SCREENINGS.get((String) b[0]);
                @SuppressWarnings("unchecked")
                Set<String> taken = (Set<String>) s[6];
                for (String seat : (String[]) b[3]) {
                    taken.remove(seat);
                }
                LegacyMailer.send((String) b[1], "Rezerwacja wygasla", e.getKey());
            }
        }
    }

    public String use(String bookingId) {
        Object[] b = LegacyDb.BOOKINGS.get(bookingId);
        if (b == null) {
            return "ERROR: no booking";
        }
        if ((Integer) b[7] != 1) {
            return "ERROR: not paid";
        }
        b[7] = 2;
        return "OK";
    }

    public int loyaltyPoints(String email) {
        return LegacyDb.LOYALTY.getOrDefault(email, 0);
    }

    /**
     * Raport dzienny: liczenie i formatowanie tekstu w jednej metodzie, wiersz raportu jako {@code double[]}.
     * Dwaj odbiorcy (sprzedaż biletów i księgowość z VAT) zmieniają tę samą metodę (m3/s07, m7/s05).
     */
    public String dailyReport(LocalDate day) {
        StringBuilder sb = new StringBuilder();
        sb.append("RAPORT DZIENNY ").append(day).append("\n");
        Map<String, double[]> byTitle = new TreeMap<>();
        double fees = 0;
        int tickets = 0;
        for (Object[] b : LegacyDb.BOOKINGS.values()) {
            int status = (Integer) b[7];
            if (status != 1 && status != 2) {
                continue;
            }
            Object[] s = LegacyDb.SCREENINGS.get((String) b[0]);
            if (!((LocalDateTime) s[2]).toLocalDate().equals(day)) {
                continue;
            }
            double[] row = byTitle.computeIfAbsent((String) s[0], k -> new double[2]); // [0] bilety, [1] przychód
            row[0] = row[0] + ((String[]) b[3]).length;
            row[1] = row[1] + (Double) b[10];
            fees = fees + ((Double) b[6] - (Double) b[10]);
            tickets = tickets + ((String[]) b[3]).length;
        }
        double revenue = 0;
        for (Map.Entry<String, double[]> e : byTitle.entrySet()) {
            sb.append(e.getKey()).append(": ").append((int) e.getValue()[0])
                    .append(" bil., ").append(fmt(e.getValue()[1])).append("\n");
            revenue = revenue + e.getValue()[1];
        }
        sb.append("Biletow: ").append(tickets).append("\n");
        sb.append("Przychod z biletow: ").append(fmt(revenue)).append("\n");
        sb.append("Oplaty rezerwacyjne: ").append(fmt(fees)).append("\n");
        sb.append("Netto (bez VAT 8%): ").append(fmt(revenue / 1.08)).append("\n");
        return sb.toString();
    }

    /**
     * Rozliczenie z dystrybutorem: udział zależny od tygodnia emisji, minimum 500.00.
     * Uwaga: tytuł bez sprzedaży też dostaje minimum 500.00, a {@code week} to zwykły int bez walidacji.
     */
    public String settlement(String title, int week) {
        double revenue = 0;
        for (Object[] b : LegacyDb.BOOKINGS.values()) {
            int status = (Integer) b[7];
            Object[] s = LegacyDb.SCREENINGS.get((String) b[0]);
            if ((status == 1 || status == 2) && s[0].equals(title)) {
                revenue = revenue + (Double) b[10];
            }
        }
        double share;
        if (week == 1) {
            share = revenue * 0.50;
        } else if (week == 2) {
            share = revenue * 0.40;
        } else {
            share = revenue * 0.35;
        }
        if (share < 500.00) {
            share = 500.00;
        }
        return "ROZLICZENIE " + title + " tydzien " + week + ": przychod "
                + fmt(revenue) + ", dla dystrybutora " + fmt(share);
    }

    /**
     * Wolne miejsca seansu jako napisy "A1", "B1", ... (najpierw rząd, potem litera).
     * Nieznany seans kończy się NullPointerException, a nie komunikatem "ERROR: ...", jak w innych metodach.
     */
    public List<String> freeSeats(String screeningId) {
        Object[] s = LegacyDb.SCREENINGS.get(screeningId);
        List<String> free = new ArrayList<>();
        @SuppressWarnings("unchecked")
        Set<String> taken = (Set<String>) s[6];
        for (int r = 1; r <= (Integer) s[3]; r++) {
            for (int c = 0; c < (Integer) s[4]; c++) {
                String seat = "" + (char) ('A' + c) + r;
                if (!taken.contains(seat)) {
                    free.add(seat);
                }
            }
        }
        return free;
    }

    /** Kwota z dwoma miejscami po przecinku i kropką (Locale.ROOT), niezależnie od ustawień systemu. */
    private static String fmt(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}

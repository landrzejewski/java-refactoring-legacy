package pl.training.workshop.m8.s05_boyscout.start;

import java.util.Locale;

import pl.training.workshop.m8.s05_boyscout.Ticket;

/**
 * Start: wydruk biletu, do którego i tak musimy zajrzeć (w tym sprincie dochodzi linia "Sala").
 * <p>
 * Co jest nie tak: nazwy {@code t}, {@code s}, {@code d}, {@code x} nic nie mówią, lista miejsc
 * jest sklejana ręczną pętlą, a cały tekst powstaje przez konkatenację w jednej zmiennej.
 * Czytelnik musi prześledzić każdą linię, żeby zrozumieć, co trafia na bilet.
 * <p>
 * Pułapka: kod kusi, żeby "posprzątać wszystko". Ale wydruk to kontrakt z klientem - kolejność
 * miejsc, wielkość liter w e-mailu, linia "Tel" przy braku telefonu i format kwoty są częścią
 * zachowania, nawet jeśli wyglądają na szczegóły.
 */
public final class TicketPrinter {
    public String print(Ticket t) {
        String s = "";
        s = s + "Film: " + t.title() + "\n";
        String d = t.start().toLocalDate() + " " + t.start().toLocalTime();
        s = s + "Seans: " + d + "\n";
        String x = ""; // ręczne sklejanie listy miejsc separatorem ", "
        for (int i = 0; i < t.seats().size(); i++) {
            if (i > 0) {
                x = x + ", ";
            }
            x = x + t.seats().get(i);
        }
        s = s + "Miejsca: " + x + "\n";
        s = s + "Klient: " + t.email().trim() + "\n";
        if (t.phone() != null) {
            s = s + "Tel: " + t.phone() + "\n";
        } else { // brak telefonu też daje linię "Tel" - klient ją widzi
            s = s + "Tel: -\n";
        }
        s = s + "Do zaplaty: " + String.format(Locale.ROOT, "%.2f", t.total()) + "\n";
        return s;
    }
}

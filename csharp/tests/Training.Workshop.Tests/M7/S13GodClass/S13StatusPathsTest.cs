using Training.Workshop.Tests.Support;

namespace Training.Workshop.Tests.M7.S13GodClass;

/// <summary>
/// Uzupełnienie golden mastera: ścieżki statusów, których "jeden dzień kina" nie odwiedza.
/// Krok 3 zamienia każdy odczyt b[7] na Booking.Status, więc pomyłka w gałęzi
/// "already used", "cancelled" albo w anulowaniu nieopłaconej rezerwacji musi być widoczna.
/// </summary>
[Collection("Legacy")]
public sealed class S13StatusPathsTest
{
    // pusta linia przed zamknięciem: tekst kończy się znakiem nowej linii, jak text block w Javie
    internal const string Expected = """
        book: B1 B2
        use b1: OK
        pay b1 used: ERROR: already used
        cancel b1 used: ERROR: cannot cancel
        cancel b2 new: REFUND 0.00
        pay b2 cancelled: ERROR: cancelled
        use b2 cancelled: ERROR: not paid
        no booking: ERROR: no booking | ERROR: no booking | ERROR: no booking
        free S1: 119
        MAIL to=anna@kino.pl subject=Rezerwacja B1 body=Film: Diuna, miejsca: A1, do zaplaty: 40.00
        MAIL to=jan@kino.pl subject=Rezerwacja B2 body=Film: Diuna, miejsca: B1, do zaplaty: 40.00
        MAIL to=anna@kino.pl subject=Bilety B1 body=Oplacono 40.00, punkty: +4
        MAIL to=jan@kino.pl subject=Anulowano B2 body=Zwrot: 0.00
        CHARGED 4111111111111111 40.00

        """;

    private static readonly Scene<string, string> Scene = Support.Scene.Variants<string, string>()
        .Variant("start", day => Run(new Start.Driver()))
        .Variant("step1", day => Run(new Step1.Driver()))
        .Variant("step2", day => Run(new Step2.Driver()))
        .Variant("step3", day => Run(new Step3.Driver()))
        .Variant("step4", day => Run(new Step4.Driver()))
        .Expect("wykorzystana, anulowana i nieznana rezerwacja", "2026-03-09", Expected);

    public static TheoryData<string> Cases => Scene.Tests();

    [Theory]
    [MemberData(nameof(Cases))]
    public void EveryStepKeepsTheRareStatusPaths(string test) => Scene.Run(test);

    internal static string Run(ICinemaUnderTest cinema)
    {
        cinema.Reset();
        var log = new List<string>();
        cinema.Clock(() => new DateTime(2026, 3, 9, 9, 0, 0));
        try
        {
            cinema.AddScreening("S1", "Diuna", 3, new DateTime(2026, 3, 10, 20, 0, 0), 12, 10, 10);
            string b1 = cinema.Book("S1", "anna@kino.pl", null, ["A1"], ["N"], false, false);
            string b2 = cinema.Book("S1", "jan@kino.pl", null, ["B1"], ["N"], false, false);
            log.Add("book: " + b1 + " " + b2);
            cinema.Pay(b1, "4111111111111111");
            log.Add("use b1: " + cinema.Use(b1));
            log.Add("pay b1 used: " + cinema.Pay(b1, "4111111111111111"));
            log.Add("cancel b1 used: " + cinema.Cancel(b1));
            log.Add("cancel b2 new: " + cinema.Cancel(b2));
            log.Add("pay b2 cancelled: " + cinema.Pay(b2, "4111111111111111"));
            log.Add("use b2 cancelled: " + cinema.Use(b2));
            log.Add("no booking: " + cinema.Pay("B9", "4111111111111111") + " | " + cinema.Cancel("B9")
                + " | " + cinema.Use("B9"));
            log.Add("free S1: " + cinema.FreeSeats("S1").Count);
            log.AddRange(cinema.SentMessages());
            log.AddRange(cinema.GatewayOperations());
            return string.Join("\n", log) + "\n";
        }
        finally
        {
            cinema.Clock(() => DateTime.Now);
            cinema.Reset();
        }
    }
}

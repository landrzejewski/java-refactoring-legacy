using Training.Workshop.M9.S01PackageByModule;

namespace Training.Workshop.Tests.M9.S01PackageByModule;

/// <summary>Przeniesienie klas między przestrzeniami nazw i wprowadzenie API modułów nie zmienia tego, co widzi klient.</summary>
public sealed class S01EquivalenceTest
{
    public sealed record Purchase(string ScreeningId, string Email, int Tickets);

    private static readonly Support.Scene<IReadOnlyList<Purchase>, string> Scene =
        Support.Scene.Variants<IReadOnlyList<Purchase>, string>()
            .Variant("start", Of(() => new Training.Workshop.M9.S01PackageByModule.Start.CinemaApp()))
            .Variant("step1", Of(() => new Training.Workshop.M9.S01PackageByModule.Step1.CinemaApp()))
            .Variant("step2", Of(() => new Training.Workshop.M9.S01PackageByModule.Step2.CinemaApp()))
            .Variant("step3", Of(() => new Training.Workshop.M9.S01PackageByModule.Step3.CinemaApp()))
            .Expect("bez zakupów", [], "Diuna 40.00 (12); Amator 25.00 (3) | anna=0")
            .Expect("dwa zakupy sumują punkty",
                [new Purchase("S1", "anna@kino.pl", 2), new Purchase("S2", "anna@kino.pl", 1)],
                "SOLD Diuna x2 80.00, points +8 | SOLD Amator x1 25.00, points +2 | "
                + "Diuna 40.00 (10); Amator 25.00 (2) | anna=10")
            .Expect("grupa 10 biletów dostaje 10% rabatu", [new Purchase("S1", "anna@kino.pl", 10)],
                "SOLD Diuna x10 360.00, points +36 | Diuna 40.00 (2); Amator 25.00 (3) | anna=36")
            .Expect("brak miejsc niczego nie zmienia", [new Purchase("S2", "anna@kino.pl", 4)],
                "ERROR: only 3 seats left | Diuna 40.00 (12); Amator 25.00 (3) | anna=0")
            .Expect("nieznany seans", [new Purchase("S9", "anna@kino.pl", 1)],
                "ERROR: no screening S9 | Diuna 40.00 (12); Amator 25.00 (3) | anna=0");

    public static TheoryData<string> Cases => Scene.Tests();

    [Theory]
    [MemberData(nameof(Cases))]
    public void EveryStepBehavesTheSame(string test) => Scene.Run(test);

    private static Func<IReadOnlyList<Purchase>, string> Of(Func<ICinemaApi> app) => purchases =>
    {
        var cinema = app();
        var log = purchases.Select(p => cinema.Sell(p.ScreeningId, p.Email, p.Tickets)).ToList();
        return string.Join(" | ", [.. log, cinema.Repertoire(), "anna=" + cinema.Points("anna@kino.pl")]);
    };
}

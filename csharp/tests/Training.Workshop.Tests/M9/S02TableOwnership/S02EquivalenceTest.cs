using System.Globalization;
using Training.Workshop.M9.S02TableOwnership;

namespace Training.Workshop.Tests.M9.S02TableOwnership;

/// <summary>Zmiana właściciela zapisu i odczytu nie zmienia wyników: każdy wariant przechodzi te same scenariusze.</summary>
public sealed class S02EquivalenceTest
{
    private static readonly Support.Scene<IReadOnlyList<string>, string> Scene =
        Support.Scene.Variants<IReadOnlyList<string>, string>()
            .Variant("start", Of(() => new Training.Workshop.M9.S02TableOwnership.Start.CinemaApp()))
            .Variant("step1", Of(() => new Training.Workshop.M9.S02TableOwnership.Step1.CinemaApp()))
            .Variant("step2", Of(() => new Training.Workshop.M9.S02TableOwnership.Step2.CinemaApp()))
            .Variant("step3", Of(() => new Training.Workshop.M9.S02TableOwnership.Step3.CinemaApp()))
            .Expect("płatność nalicza punkty", ["book 80", "pay B1"],
                "B1 | PAID 80 | 1 paid, revenue 80 | anna=8")
            .Expect("nieopłacona rezerwacja nie wchodzi do raportu", ["book 80", "book 45", "pay B2"],
                "B1 | B2 | PAID 45 | 1 paid, revenue 45 | anna=4")
            .Expect("darmowy bilet zużywa punkty i ma kwotę 0", ["book 120", "pay B1", "book 40", "points B2"],
                "B1 | PAID 120 | B2 | PAID WITH POINTS | 2 paid, revenue 120 | anna=2")
            .Expect("za mało punktów niczego nie zmienia", ["book 80", "pay B1", "book 40", "points B2"],
                "B1 | PAID 80 | B2 | ERROR: not enough points | 1 paid, revenue 80 | anna=8")
            .Expect("nie można zapłacić dwa razy", ["book 80", "pay B1", "pay B1", "points B1"],
                "B1 | PAID 80 | ERROR: PAID | ERROR: PAID | 1 paid, revenue 80 | anna=8");

    public static TheoryData<string> Cases => Scene.Tests();

    [Theory]
    [MemberData(nameof(Cases))]
    public void EveryStepBehavesTheSame(string test) => Scene.Run(test);

    private static Func<IReadOnlyList<string>, string> Of(Func<ICinemaApi> app) => commands =>
    {
        var cinema = app();
        var log = commands.Select(command => Execute(cinema, command)).ToList();
        return string.Join(" | ", [.. log, cinema.RevenueReport(), "anna=" + cinema.Points("anna@kino.pl")]);
    };

    private static string Execute(ICinemaApi cinema, string command) => command.Split(' ') switch
    {
        ["book", var amount] => cinema.Book("anna@kino.pl", int.Parse(amount, CultureInfo.InvariantCulture)),
        ["pay", var id] => cinema.Pay(id),
        ["points", var id] => cinema.PayWithPoints(id),
        _ => throw new ArgumentException(command),
    };
}

using System.Globalization;
using Training.Workshop.M9.S05DomainEvents;

namespace Training.Workshop.Tests.M9.S05DomainEvents;

/// <summary>Bez awarii, po dostarczeniu zdarzeń, każdy wariant kończy w tym samym stanie.</summary>
public sealed class S05EquivalenceTest
{
    private static readonly Support.Scene<IReadOnlyList<string>, string> Scene =
        Support.Scene.Variants<IReadOnlyList<string>, string>()
            .Variant("start", Of(faults => new Training.Workshop.M9.S05DomainEvents.Start.CinemaApp(faults)))
            .Variant("step1", Of(faults => new Training.Workshop.M9.S05DomainEvents.Step1.CinemaApp(faults)))
            .Variant("step2", Of(faults => new Training.Workshop.M9.S05DomainEvents.Step2.CinemaApp(faults)))
            .Variant("step3", Of(faults => new Training.Workshop.M9.S05DomainEvents.Step3.CinemaApp(faults)))
            .Expect("jedna płatność", ["book 80", "pay B1"],
                "B1 | PAID 80 | points 8 | [anna@kino.pl: bilety B1] | [B1 80]")
            .Expect("dwie płatności", ["book 80", "book 45", "pay B2", "pay B1"],
                "B1 | B2 | PAID 45 | PAID 80 | points 12 | "
                + "[anna@kino.pl: bilety B2, anna@kino.pl: bilety B1] | [B2 45, B1 80]")
            .Expect("druga płatność za to samo jest odrzucana", ["book 80", "pay B1", "pay B1"],
                "B1 | PAID 80 | ERROR: PAID | points 8 | [anna@kino.pl: bilety B1] | [B1 80]")
            .Expect("sama rezerwacja nie wywołuje skutków", ["book 80"], "B1 | points 0 | [] | []");

    public static TheoryData<string> Cases => Scene.Tests();

    [Theory]
    [MemberData(nameof(Cases))]
    public void EveryStepEndsInTheSameState(string test) => Scene.Run(test);

    private static Func<IReadOnlyList<string>, string> Of(Func<Faults, ICinemaApi> app) => commands =>
    {
        var cinema = app(new Faults());
        var log = commands.Select(command => Execute(cinema, command)).ToList();
        cinema.DeliverEvents();
        return string.Join(" | ",
            [.. log, "points " + cinema.Points("anna@kino.pl"), Show(cinema.Mails()), Show(cinema.CardCharges())]);
    };

    private static string Execute(ICinemaApi cinema, string command) => command.Split(' ') switch
    {
        ["book", var amount] => cinema.Book("anna@kino.pl", int.Parse(amount, CultureInfo.InvariantCulture)),
        ["pay", var id] => cinema.Pay(id),
        _ => throw new ArgumentException(command),
    };

    private static string Show(IReadOnlyList<string> items) => "[" + string.Join(", ", items) + "]";
}

using Training.Workshop.M9.S04Aggregate;

namespace Training.Workshop.Tests.M9.S04Aggregate;

/// <summary>Te same reguły miejsc w każdym wariancie i w obu kanałach sprzedaży.</summary>
public sealed class S04EquivalenceTest
{
    private static readonly Support.Scene<IReadOnlyList<string>, string> Scene =
        Support.Scene.Variants<IReadOnlyList<string>, string>()
            .Variant("start", Of(() => new Training.Workshop.M9.S04Aggregate.Start.CinemaApp()))
            .Variant("step1", Of(() => new Training.Workshop.M9.S04Aggregate.Step1.CinemaApp()))
            .Variant("step2", Of(() => new Training.Workshop.M9.S04Aggregate.Step2.CinemaApp()))
            .Variant("step3", Of(() => new Training.Workshop.M9.S04Aggregate.Step3.CinemaApp()))
            .Expect("dwa kanały, różne miejsca", ["kasa anna A1,A2", "web jan B1"],
                "R1 A1,A2 | R2 B1 | A1,A2,B1")
            .Expect("kasa odmawia zajętego miejsca w całości", ["web jan B1", "kasa anna A1,B1"],
                "R1 B1 | ERROR: seat taken B1 | B1")
            .Expect("sklep odmawia zajętego miejsca w całości", ["kasa jan B1", "web anna A1,B1"],
                "R1 B1 | ERROR: seat taken B1 | B1")
            .Expect("miejsce spoza sali", ["kasa anna A1,E1", "web anna A1,A4"],
                "ERROR: no such seat E1 | ERROR: no such seat A4 | ")
            .Expect("limit 6 miejsc liczony przez oba kanały",
                ["kasa anna A1,A2,A3,B1", "web anna B2,B3,C1", "web anna B2,B3"],
                "R1 A1,A2,A3,B1 | ERROR: limit 6 seats | R3 B2,B3 | A1,A2,A3,B1,B2,B3")
            .Expect("anulowanie zwalnia miejsca i limit",
                ["kasa anna A1,A2,A3,B1,B2,B3", "anuluj R1", "web anna A1"],
                "R1 A1,A2,A3,B1,B2,B3 | CANCELLED R1 | R2 A1 | A1")
            .Expect("anulowanie nieznanej rezerwacji", ["anuluj R9"], "ERROR: no reservation R9 | ");

    public static TheoryData<string> Cases => Scene.Tests();

    [Theory]
    [MemberData(nameof(Cases))]
    public void EveryStepKeepsTheRules(string test) => Scene.Run(test);

    private static Func<IReadOnlyList<string>, string> Of(Func<ICinemaApi> app) => commands =>
    {
        var cinema = app();
        var log = commands.Select(command => Execute(cinema, command)).ToList();
        return string.Join(" | ", [.. log, string.Join(",", cinema.TakenSeats())]);
    };

    private static string Execute(ICinemaApi cinema, string command) => command.Split(' ') switch
    {
        ["kasa", var customer, var seats] => cinema.BoxOffice(customer, seats.Split(',')),
        ["web", var customer, var seats] => cinema.Web(customer, seats.Split(',')),
        ["anuluj", var id] => cinema.Cancel(id),
        _ => throw new ArgumentException(command),
    };
}

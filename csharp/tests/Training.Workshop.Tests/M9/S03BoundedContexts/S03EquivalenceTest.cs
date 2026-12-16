using System.Globalization;
using Training.Workshop.M9.S03BoundedContexts;

namespace Training.Workshop.Tests.M9.S03BoundedContexts;

/// <summary>Rozdzielenie modeli nie zmienia plakatu, ceny ani rozliczenia.</summary>
public sealed class S03EquivalenceTest
{
    private static readonly Support.Scene<string, string> Scene = Support.Scene.Variants<string, string>()
        .Variant("start", Of(new Training.Workshop.M9.S03BoundedContexts.Start.CinemaApp()))
        .Variant("step1", Of(new Training.Workshop.M9.S03BoundedContexts.Step1.CinemaApp()))
        .Variant("step2", Of(new Training.Workshop.M9.S03BoundedContexts.Step2.CinemaApp()))
        .Variant("step3", Of(new Training.Workshop.M9.S03BoundedContexts.Step3.CinemaApp()))
        .Expect("plakat zwykłego seansu", "poster S1", "Diuna, Sala 1, IMAX")
        .Expect("plakat pokazu z gościem", "poster S2", "Kraina Lodu, Sala 2, 3D, spotkanie z gościem")
        .Expect("cena miejsca zwykłego", "price S1 9", "40.00")
        .Expect("cena miejsca VIP", "price S1 10", "50.00")
        .Expect("pokaz z gościem ma dopłatę", "price S2 1", "37.00")
        .Expect("pokaz z gościem, miejsce VIP", "price S2 7", "47.00")
        .Expect("pierwszy tydzień: 50% dla dystrybutora", "settle S1 1000.00", "Warner: Dune 500.00")
        .Expect("pokaz z gościem: 50% mimo drugiego tygodnia", "settle S2 1000.00", "Disney: Frozen 500.00")
        .Expect("polski film bez tytułu oryginalnego", "settle S3 1000.00", "Filmoteka: Amator 350.00");

    public static TheoryData<string> Cases => Scene.Tests();

    [Theory]
    [MemberData(nameof(Cases))]
    public void EveryStepBehavesTheSame(string test) => Scene.Run(test);

    private static Func<string, string> Of(ICinemaApi cinema) => query => query.Split(' ') switch
    {
        ["poster", var id] => cinema.Poster(id),
        ["price", var id, var row] => cinema.TicketPrice(id, int.Parse(row, CultureInfo.InvariantCulture)),
        ["settle", var id, var revenue] => cinema.Settle(id, revenue),
        _ => throw new ArgumentException(query),
    };
}

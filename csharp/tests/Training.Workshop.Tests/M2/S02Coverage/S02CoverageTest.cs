using Training.Workshop.M2.S02Coverage;
using Training.Workshop.Tests.Support;

namespace Training.Workshop.Tests.M2.S02Coverage;

/// <summary>Ten sam kod produkcyjny, cztery zestawy testów: pokrycie kontra liczba wykrytych mutantów.</summary>
public sealed class S02CoverageTest
{
    private static readonly string Start = SourceFiles.Workshop("M2", "S02Coverage", "Start");

    private static readonly IReadOnlyList<(string Name, Func<IRefundPolicy, IReadOnlyList<string>> Run)> Suites =
    [
        ("start", new Training.Workshop.M2.S02Coverage.Start.RefundSuite().Run),
        ("step1", new Training.Workshop.M2.S02Coverage.Step1.RefundSuite().Run),
        ("step2", new Training.Workshop.M2.S02Coverage.Step2.RefundSuite().Run),
        ("step3", new Training.Workshop.M2.S02Coverage.Step3.RefundSuite().Run),
    ];

    /// <summary>Nazwy "wariant: wynik pomiaru", więc raport widać na liście testów.</summary>
    public static TheoryData<string> Cases => new(Suites.Select(suite => suite.Name + ": " + Quality(suite.Run)));

    private static string Quality(Func<IRefundPolicy, IReadOnlyList<string>> suite)
    {
        var coverage = new Coverage();
        Assert.True(suite(new TracedRefundPolicy(coverage)).Count == 0, "poprawny kod musi przejść");
        var mutants = Mutants.All();
        var killed = mutants.Count(mutant => suite(mutant.Policy).Count > 0);
        return $"{coverage.Report()}, mutanty {killed}/{mutants.Count}";
    }

    [Theory]
    [MemberData(nameof(Cases))]
    public void EverySuiteAcceptsTheCorrectCode(string test)
    {
        var suite = Suites.Single(candidate => test.StartsWith(candidate.Name + ":", StringComparison.Ordinal));
        Assert.Empty(suite.Run(new TracedRefundPolicy(new Coverage())));
    }

    /// <summary>
    /// Teza sceny: pełne pokrycie linii i ani jednego wykrytego błędu. Gdy Start ma już asercje
    /// (późniejszy krok albo praca na żywo), test kończy się bez sprawdzeń (xUnit 2 nie ma odpowiednika assumeTrue).
    /// </summary>
    [Fact]
    public void StartCoversEveryLineAndCatchesNothing()
    {
        if (File.ReadAllText(Path.Combine(Start, "RefundSuite.cs")).Contains("checks.Equal(", StringComparison.Ordinal))
        {
            return; // Start ma już asercje
        }
        Assert.Equal("linie 5/5, gałęzie 2/4, mutanty 0/5",
            Quality(new Training.Workshop.M2.S02Coverage.Start.RefundSuite().Run));
    }

    [Fact]
    public void Step1HasFullLineCoverageAndMissesAlmostEverything()
    {
        Assert.Equal("linie 5/5, gałęzie 2/4, mutanty 1/5",
            Quality(new Training.Workshop.M2.S02Coverage.Step1.RefundSuite().Run));
    }

    [Fact]
    public void Step2HasFullBranchCoverageAndStillMissesMutants()
    {
        Assert.Equal("linie 5/5, gałęzie 4/4, mutanty 2/5",
            Quality(new Training.Workshop.M2.S02Coverage.Step2.RefundSuite().Run));
    }

    [Fact]
    public void Step3KillsEveryMutant()
    {
        Assert.Equal("linie 5/5, gałęzie 4/4, mutanty 5/5",
            Quality(new Training.Workshop.M2.S02Coverage.Step3.RefundSuite().Run));
    }
}

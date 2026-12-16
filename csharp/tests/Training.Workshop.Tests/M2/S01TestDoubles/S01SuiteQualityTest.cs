using Training.Workshop.M2.S01TestDoubles;
using Training.Workshop.Tests.Support;

namespace Training.Workshop.Tests.M2.S01TestDoubles;

/// <summary>Test testów: które wersje TicketSale zatrzymuje dany zestaw kontroli.</summary>
public sealed class S01SuiteQualityTest
{
    private static readonly string Start = SourceFiles.Workshop("M2", "S01TestDoubles", "Start");
    private const string Refactoring = "refaktoryzacja: cena czytana dwa razy";
    private const string WrongTotal = "błąd: zła kwota";
    private const string NoReceipt = "błąd: brak potwierdzenia";
    private const string DoubleCharge = "błąd: podwójne obciążenie";

    private static IReadOnlyList<string> RejectedBy(Func<TicketSale.Factory, IReadOnlyList<string>> suite)
    {
        return Variants.All()
            .Where(variant => suite(variant.Create).Count > 0)
            .Select(variant => variant.Name)
            .ToList();
    }

    /// <summary>
    /// Po "warsztat.sh jump" Start jest późniejszym krokiem i test kończy się bez sprawdzeń
    /// (xUnit 2 nie ma odpowiednika assumeTrue).
    /// </summary>
    [Fact]
    public void StartRejectsAHarmlessRefactoringAndMissesTheWrongAmount()
    {
        if (File.Exists(Path.Combine(Start, "InMemorySaleRepository.cs")))
        {
            return; // Start podmieniony na późniejszy krok
        }
        Assert.Equal([Refactoring, NoReceipt, DoubleCharge],
            RejectedBy(new Training.Workshop.M2.S01TestDoubles.Start.SaleSuite().Run));
    }

    [Fact]
    public void Step1ChecksTheStoredStateAndSurvivesRefactoring()
    {
        Assert.Equal([WrongTotal], RejectedBy(new Training.Workshop.M2.S01TestDoubles.Step1.SaleSuite().Run));
    }

    [Fact]
    public void Step2AlsoSeesTheMissingReceipt()
    {
        Assert.Equal([WrongTotal, NoReceipt],
            RejectedBy(new Training.Workshop.M2.S01TestDoubles.Step2.SaleSuite().Run));
    }

    [Fact]
    public void Step3CatchesEveryBugAndNothingElse()
    {
        Assert.Equal([WrongTotal, NoReceipt, DoubleCharge],
            RejectedBy(new Training.Workshop.M2.S01TestDoubles.Step3.SaleSuite().Run));
    }
}

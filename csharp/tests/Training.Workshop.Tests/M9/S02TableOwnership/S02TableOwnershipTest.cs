using Training.Workshop.M9.S02TableOwnership;
using Training.Workshop.M9.S02TableOwnership.Step3;
using Training.Workshop.M9.Tools;
using Training.Workshop.Tests.Support;

namespace Training.Workshop.Tests.M9.S02TableOwnership;

/// <summary>Mapa dostępu do tabel: kto zna którą tabelę wspólnej bazy.</summary>
public sealed class S02TableOwnershipTest
{
    private static string Scene(params string[] parts) =>
        SourceFiles.Workshop(["M9", "S02TableOwnership", .. parts]);

    /// <summary>
    /// Po "warsztat.sh jump" Start jest późniejszym krokiem i test kończy się bez sprawdzeń
    /// (xUnit 2 nie ma odpowiednika assumeTrue).
    /// </summary>
    [Fact]
    public void StartHasNoUsingsBetweenModulesButSharesTables()
    {
        if (File.ReadAllText(Scene("Start", "Sales", "SalesModule.cs")).Contains("LoyaltyModule", StringComparison.Ordinal))
        {
            return; // Start podmieniony na późniejszy krok
        }
        var map = new ModuleMap(Scene("Start"));
        Assert.Empty(map.Dependencies());
        Assert.Equal(["Loyalty: bookings, loyalty_points", "Reporting: bookings",
            "Sales: bookings, loyalty_points"], map.Tables());
    }

    [Fact]
    public void Step1LeavesOnlyTheReportReadingSomeoneElsesTable()
    {
        Assert.Equal(["Loyalty: loyalty_points", "Reporting: bookings", "Sales: bookings"],
            new ModuleMap(Scene("Step1")).Tables());
    }

    [Theory]
    [InlineData("Step2")]
    [InlineData("Step3")]
    public void SinceStep2EveryTableHasExactlyOneOwner(string step)
    {
        var map = new ModuleMap(Scene(step));
        Assert.Equal(["Loyalty: loyalty_points", "Sales: bookings"], map.Tables());
        Assert.Equal(["Reporting -> Sales", "Sales -> Loyalty"], map.Dependencies());
        Assert.Empty(map.Cycles());
    }

    [Fact]
    public void Step3SchemaRefusesForeignTables()
    {
        var loyalty = new Schema(new Database(), "loyalty", "loyalty_points");
        var error = Assert.Throws<InvalidOperationException>(() => loyalty.Table("bookings"));
        Assert.Equal("module loyalty does not own table bookings", error.Message);
    }
}

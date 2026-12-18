using Training.Workshop.M9.Tools;
using Training.Workshop.Tests.Support;

namespace Training.Workshop.Tests.M9.S05DomainEvents;

/// <summary>Zdarzenie odwraca zależność: odbiorcy znają sprzedaż, a sprzedaż nie zna odbiorców.</summary>
public sealed class S05DependencyTest
{
    private static string Scene(params string[] parts) =>
        SourceFiles.Workshop(["M9", "S05DomainEvents", .. parts]);

    /// <summary>
    /// Po "warsztat.sh jump" Start jest późniejszym krokiem i test kończy się bez sprawdzeń
    /// (xUnit 2 nie ma odpowiednika assumeTrue).
    /// </summary>
    [Fact]
    public void StartHasACycleBetweenSalesAndLoyalty()
    {
        if (Directory.Exists(Scene("Start", "Events")))
        {
            return; // Start podmieniony na późniejszy krok
        }
        Assert.Equal(["Loyalty <-> Sales"], new ModuleMap(Scene("Start")).Cycles());
    }

    [Fact]
    public void Step1HasNoCycles()
    {
        var map = new ModuleMap(Scene("Step1"));
        Assert.Equal(["Loyalty -> Sales", "Notifications -> Sales", "Sales -> Events"], map.Dependencies());
        Assert.Empty(map.Cycles());
    }

    [Fact]
    public void OutboxKeepsSalesIndependentOfItsReceivers()
    {
        // sprzedaż nie używa już nic z innych modułów: skrzynka jest jej tabelą, a dostarczaniem zajmuje się Events
        Assert.Equal(["Events -> Sales", "Loyalty -> Sales", "Notifications -> Sales"],
            new ModuleMap(Scene("Step2")).Dependencies());
        var step3 = new ModuleMap(Scene("Step3"));
        Assert.Equal(["Events -> Sales", "Loyalty -> Events", "Loyalty -> Sales",
            "Notifications -> Events", "Notifications -> Sales"], step3.Dependencies());
        Assert.Empty(step3.Cycles());
    }
}

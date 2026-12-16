using Training.Workshop.M9.Tools;
using Training.Workshop.Tests.Support;

namespace Training.Workshop.Tests.M9.S01PackageByModule;

/// <summary>Co naprawdę zmieniają kroki: nie wynik, tylko to, kto od kogo i od czego zależy.</summary>
public sealed class S01ArchitectureTest
{
    private static string Scene(params string[] parts) =>
        SourceFiles.Workshop(["M9", "S01PackageByModule", .. parts]);

    /// <summary>
    /// Po "warsztat.sh jump" Start jest późniejszym krokiem i test kończy się bez sprawdzeń
    /// (xUnit 2 nie ma odpowiednika assumeTrue).
    /// </summary>
    [Fact]
    public void StartShowsLayersInsteadOfBusinessAreas()
    {
        if (!Directory.Exists(Scene("Start", "Service")))
        {
            return; // Start podmieniony na późniejszy krok
        }
        Assert.Equal(["Repository -> Model", "Service -> Model", "Service -> Repository"],
            new ModuleMap(Scene("Start")).Dependencies());
    }

    [Fact]
    public void Step1RevealsThatSalesReachesIntoRepositoriesOfOtherModules()
    {
        Assert.Equal(
            [
                "Sales uses Loyalty.LoyaltyRepository",
                "Sales uses Repertoire.Screening",
                "Sales uses Repertoire.ScreeningRepository",
            ],
            new ModuleMap(Scene("Step1")).ForeignTypes());
    }

    [Theory]
    [InlineData("Step2")]
    [InlineData("Step3")]
    public void Step2AndStep3UseOnlyPublishedTypes(string step)
    {
        var map = new ModuleMap(Scene(step));
        Assert.Equal(
            [
                "Sales uses Loyalty.LoyaltyModule",
                "Sales uses Repertoire.RepertoireModule",
                "Sales uses Repertoire.ScreeningOffer",
            ],
            map.ForeignTypes());
        Assert.Empty(map.Cycles());
    }

    /// <summary>
    /// W Javie repozytorium chroni widoczność pakietowa, a test dostaje IllegalAccessException. Tu moduły są w jednym
    /// projekcie, więc <c>internal</c> przepuściłoby obcy moduł. Dlatego sprawdzamy dwie rzeczy: wnętrza nie są
    /// publiczne (po wydzieleniu projektu kompilator je ukryje) i nikt spoza modułu ich nie używa.
    /// </summary>
    [Fact]
    public void Step3HidesRepositoriesFromOtherModules()
    {
        const string ns = "Training.Workshop.M9.S01PackageByModule.Step3.";
        var internals = typeof(ModuleMap).Assembly.GetTypes()
            .Where(type => type.Namespace is { } name && name.StartsWith(ns, StringComparison.Ordinal)
                && name.EndsWith(".Internal", StringComparison.Ordinal) && !type.IsNested)
            .ToList();
        Assert.Contains(internals, type => type.FullName == ns + "Loyalty.Internal.LoyaltyRepository");
        Assert.All(internals, type => Assert.False(type.IsPublic, type.FullName));
        Assert.Empty(new ModuleMap(Scene("Step3")).InternalLeaks());
    }
}

using Training.Workshop.M9.Tools;
using Training.Workshop.Tests.Support;

namespace Training.Workshop.Tests.M9.S03BoundedContexts;

/// <summary>
/// Mapa kontekstów sceny sprawdzana na plikach źródłowych: kto od kogo zależy (ModuleMap) i kto czyta wspólną
/// tabelę screenings (pliki, które używają ScreeningTable).
/// </summary>
public sealed class S03ContextMapTest
{
    private static ModuleMap MapOf(string step) =>
        new(SourceFiles.Workshop("M9", "S03BoundedContexts", step));

    [Fact]
    public void Step1StillDependsOnTheSharedModel()
    {
        Assert.Equal(["Repertoire uses Model.Screening", "Sales uses Model.Screening",
            "Settlement uses Model.Screening"], MapOf("Step1").ForeignTypes());
    }

    [Fact]
    public void Step2HasIndependentModelsButEveryoneReadsTheSameTable()
    {
        Assert.Empty(MapOf("Step2").Dependencies());
        Assert.Equal(["Repertoire/RepertoireModule.cs", "Sales/SalesModule.cs", "Settlement/Settlements.cs"],
            TableReaders("Step2"));
    }

    [Fact]
    public void Step3HasOneUpstreamContextWithAPublishedLanguage()
    {
        Assert.Equal(
            [
                "Sales uses Repertoire.RepertoireModule", "Sales uses Repertoire.ScreeningDetails",
                "Settlement uses Repertoire.RepertoireModule", "Settlement uses Repertoire.ScreeningDetails",
            ],
            MapOf("Step3").ForeignTypes());
        // właściciel tabeli jest jeden: pozostali dostają od niego ScreeningDetails
        Assert.Equal(["Repertoire/RepertoireModule.cs"], TableReaders("Step3"));
    }

    /// <summary>Pliki wariantu, które czytają wspólną tabelę screenings.</summary>
    private static List<string> TableReaders(string step)
    {
        var variant = SourceFiles.Workshop("M9", "S03BoundedContexts", step);
        return Directory.EnumerateFiles(variant, "*.cs", SearchOption.AllDirectories)
            .Where(file => File.ReadAllText(file).Contains("ScreeningTable.", StringComparison.Ordinal))
            .Select(file => Path.GetRelativePath(variant, file).Replace('\\', '/'))
            .Order(StringComparer.Ordinal)
            .ToList();
    }
}

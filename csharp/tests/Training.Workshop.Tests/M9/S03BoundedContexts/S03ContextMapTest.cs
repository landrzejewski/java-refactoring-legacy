using Training.Workshop.M9.Tools;
using Training.Workshop.Tests.Support;

namespace Training.Workshop.Tests.M9.S03BoundedContexts;

/// <summary>Mapa kontekstów sceny sprawdzana na plikach źródłowych.</summary>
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
    }
}

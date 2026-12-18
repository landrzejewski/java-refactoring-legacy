using System.Reflection;
using Training.Workshop.M6.S18CollectingParameter.Step3;

namespace Training.Workshop.Tests.M6.S18CollectingParameter;

/// <summary>Parametr zbierający ma wąskie API (tylko dopisanie i podsumowanie), a format wyniku jest w jednym miejscu.</summary>
public sealed class S18SolutionTest
{
    [Fact]
    public void CollectingParameterOnlyAllowsAppending()
    {
        var publicMethods = typeof(Warnings)
            .GetMethods(BindingFlags.Public | BindingFlags.Instance | BindingFlags.Static | BindingFlags.DeclaredOnly)
            .Where(method => !method.IsSpecialName)
            .Select(method => method.Name)
            .ToHashSet();
        Assert.Equal(new HashSet<string> { "Add", "Summary" }, publicMethods); // żadnego Clear, Remove ani dostępu do listy
    }

    [Fact]
    public void FormatOfTheResultLivesInWarnings()
    {
        var warnings = new Warnings();
        Assert.Equal("OK", warnings.Summary());
        warnings.Add("brak e-maila");
        warnings.Add("brak miejsc");
        Assert.Equal("brak e-maila; brak miejsc", warnings.Summary());
    }
}

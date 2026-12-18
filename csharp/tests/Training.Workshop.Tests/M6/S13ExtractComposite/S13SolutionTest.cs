using System.Reflection;
using Training.Workshop.M6.S13ExtractComposite.Step2;

namespace Training.Workshop.Tests.M6.S13ExtractComposite;

/// <summary>Wspólna nadklasa pilnuje kontraktu dzieci raz dla wszystkich kontenerów.</summary>
public sealed class S13SolutionTest
{
    [Fact]
    public void EveryContainerRejectsNullChild()
    {
        foreach (CompositeProgramItem container in new CompositeProgramItem[] { new Marathon("M"), new ShortsBlock("B") })
        {
            Assert.Throws<ArgumentNullException>(() => container.Add(null!));
        }
    }

    /// <summary>Obsługa dzieci jest tylko w nadklasie; reguła czasu zostaje w każdej podklasie.</summary>
    [Fact]
    public void ChildManagementLivesOnlyInTheBaseClass()
    {
        const BindingFlags declared = BindingFlags.DeclaredOnly | BindingFlags.Instance
            | BindingFlags.Public | BindingFlags.NonPublic;
        foreach (var container in new[] { typeof(Marathon), typeof(ShortsBlock) })
        {
            var methods = container.GetMethods(declared).Select(method => method.Name).ToList();
            Assert.DoesNotContain("Add", methods);
            Assert.DoesNotContain("get_Children", methods);
            Assert.Contains("get_Minutes", methods);
            Assert.Empty(container.GetFields(declared));
        }
    }

    [Fact]
    public void ChildrenViewIsACopy()
    {
        var marathon = new Marathon("M");
        var children = (ICollection<IProgramItem>)marathon.Children;
        Assert.Throws<NotSupportedException>(() => children.Add(null!));
        Assert.Equal(0, marathon.Minutes);
    }
}

using System.Reflection;
using Training.Workshop.M3.S12CleanArchitecture;

namespace Training.Workshop.Tests.M3.S12CleanArchitecture;

/// <summary>
/// Reguła zależności (slajd 3.4): kod przypadku użycia nie zależy od adapterów ani mechanizmów
/// świata zewnętrznego (RowStore, Outbox). Granica, której nikt nie sprawdza, z czasem przestaje
/// obowiązywać, dlatego sprawdzamy typy, których używają typy App: pola, parametry konstruktorów
/// i metod, typy zwracane. (W C# typ z nadrzędnej przestrzeni nazw nie wymaga using, więc
/// sprawdzamy typy, a nie tekst.) Krok 1 jest punktem odniesienia, kroki 3 i 4 sprawdzamy
/// dla całej przestrzeni nazw App. Bez Start - ten jest edytowany na żywo.
/// </summary>
public sealed class S12DependencyRuleTest
{
    private const BindingFlags Declared = BindingFlags.Instance | BindingFlags.Static | BindingFlags.Public
                                          | BindingFlags.NonPublic | BindingFlags.DeclaredOnly;

    private static IEnumerable<Type> UsedTypes(Type type)
    {
        return type.GetFields(Declared).Select(field => field.FieldType)
            .Concat(type.GetConstructors(Declared).SelectMany(ctor => ctor.GetParameters())
                .Select(parameter => parameter.ParameterType))
            .Concat(type.GetMethods(Declared).SelectMany(method => method.GetParameters()
                .Select(parameter => parameter.ParameterType).Append(method.ReturnType)));
    }

    private static List<string> ForbiddenDependencies(IEnumerable<Type> types)
    {
        return types
            .SelectMany(type => UsedTypes(type).Select(used => (type, used)))
            .Where(pair => pair.used == typeof(RowStore) || pair.used == typeof(Outbox)
                           || pair.used.Namespace?.EndsWith(".Adapter", StringComparison.Ordinal) == true)
            .Select(pair => pair.type.Name + " -> " + pair.used.Name)
            .Distinct()
            .Order(StringComparer.Ordinal)
            .ToList();
    }

    private static IEnumerable<Type> TypesIn(string ns)
    {
        return typeof(RowStore).Assembly.GetTypes().Where(type => type.Namespace == ns);
    }

    [Fact]
    public void Step1UseCaseStillDependsOnTheMechanisms()
    {
        Assert.Equal(["BookSeats -> Outbox", "BookSeats -> RowStore"],
            ForbiddenDependencies([typeof(Training.Workshop.M3.S12CleanArchitecture.Step1.BookSeats)]));
    }

    [Fact]
    public void FromStep2UseCaseDependsOnlyOnItsOwnPorts()
    {
        Assert.Empty(ForbiddenDependencies([typeof(Training.Workshop.M3.S12CleanArchitecture.Step2.BookSeats)]));
    }

    [Fact]
    public void Step3AndStep4AppDependsNeitherOnAdaptersNorOnMechanisms()
    {
        Assert.NotEmpty(TypesIn("Training.Workshop.M3.S12CleanArchitecture.Step3.App"));
        Assert.Empty(ForbiddenDependencies(TypesIn("Training.Workshop.M3.S12CleanArchitecture.Step3.App")));
        Assert.Empty(ForbiddenDependencies(TypesIn("Training.Workshop.M3.S12CleanArchitecture.Step4.App")));
    }
}

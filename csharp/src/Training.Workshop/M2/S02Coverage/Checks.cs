namespace Training.Workshop.M2.S02Coverage;

/// <summary>Miniaturowe asercje (stabilne): zamiast przerywać test, zbierają nazwy niespełnionych oczekiwań.</summary>
public sealed class Checks
{
    private readonly List<string> _failures = [];

    public void Equal(string name, object? expected, object? actual)
    {
        if (!Equals(expected, actual))
        {
            _failures.Add(name);
        }
    }

    public IReadOnlyList<string> Failures() => _failures.ToList();
}

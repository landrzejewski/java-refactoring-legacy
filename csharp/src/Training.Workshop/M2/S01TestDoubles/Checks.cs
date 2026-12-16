namespace Training.Workshop.M2.S01TestDoubles;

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

    /// <summary>Listy w C# porównują się po referencji, więc ich zawartość sprawdza osobna asercja.</summary>
    public void EqualSequence(string name, IEnumerable<string> expected, IEnumerable<string> actual)
    {
        if (!expected.SequenceEqual(actual))
        {
            _failures.Add(name);
        }
    }

    public IReadOnlyList<string> Failures() => _failures.ToList();
}

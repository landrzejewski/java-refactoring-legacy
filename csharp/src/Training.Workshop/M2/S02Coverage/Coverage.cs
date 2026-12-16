namespace Training.Workshop.M2.S02Coverage;

/// <summary>
/// Miniaturowy licznik pokrycia (stabilny): pokazuje, co zlicza narzędzie w rodzaju coverlet.
/// Warunek ma dwie gałęzie, a linia jest pokryta już wtedy, gdy wykonano ją choć raz.
/// </summary>
public sealed class Coverage
{
    private readonly HashSet<int> _lines = [];
    private readonly HashSet<string> _branches = [];

    internal void Line(int number) => _lines.Add(number);

    internal bool Branch(string condition, bool result)
    {
        _branches.Add(condition + "=" + result);
        return result;
    }

    public string Report() => $"linie {_lines.Count}/{TracedRefundPolicy.Lines}"
        + $", gałęzie {_branches.Count}/{TracedRefundPolicy.Branches}";
}

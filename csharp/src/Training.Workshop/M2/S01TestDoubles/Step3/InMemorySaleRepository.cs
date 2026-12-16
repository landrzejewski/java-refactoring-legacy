namespace Training.Workshop.M2.S01TestDoubles.Step3;

/// <summary>Fake: prawdziwie działające, tylko uproszczone repozytorium. Test pyta je o stan.</summary>
internal sealed class InMemorySaleRepository : ISaleRepository
{
    private readonly Dictionary<string, Sale> _sales = new();

    public string Save(Sale sale)
    {
        var id = "S" + (_sales.Count + 1);
        _sales[id] = sale;
        return id;
    }

    internal Sale? Find(string id) => _sales.GetValueOrDefault(id);
}

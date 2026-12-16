using Training.Workshop.M9.S01PackageByModule.Start.Model;
using Training.Workshop.Shared;

namespace Training.Workshop.M9.S01PackageByModule.Start.Repository;

public sealed class ScreeningRepository
{
    private readonly Dictionary<string, Screening> _rows = new();

    public ScreeningRepository()
    {
        Save(new Screening("S1", "Diuna", Money.Of("40.00"), 12));
        Save(new Screening("S2", "Amator", Money.Of("25.00"), 3));
    }

    public Screening? Find(string id) => _rows.GetValueOrDefault(id);

    public IReadOnlyCollection<Screening> All() => _rows.Values;

    public void Save(Screening screening) => _rows[screening.Id] = screening;
}

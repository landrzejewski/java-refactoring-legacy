using Training.Workshop.Shared;

namespace Training.Workshop.M9.S01PackageByModule.Step3.Repertoire.Internal;

internal sealed class ScreeningRepository
{
    private readonly Dictionary<string, Screening> _rows = new();

    internal ScreeningRepository()
    {
        Save(new Screening("S1", "Diuna", Money.Of("40.00"), 12));
        Save(new Screening("S2", "Amator", Money.Of("25.00"), 3));
    }

    internal Screening? Find(string id) => _rows.GetValueOrDefault(id);

    internal IReadOnlyCollection<Screening> All() => _rows.Values;

    internal void Save(Screening screening) => _rows[screening.Id] = screening;
}

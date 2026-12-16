namespace Training.Workshop.M9.S01PackageByModule.Start.Repository;

public sealed class LoyaltyRepository
{
    private readonly Dictionary<string, int> _points = new();

    public int Find(string email) => _points.GetValueOrDefault(email, 0);

    public void Save(string email, int value) => _points[email] = value;
}

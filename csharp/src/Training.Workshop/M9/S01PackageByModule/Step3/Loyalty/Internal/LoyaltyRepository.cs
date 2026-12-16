namespace Training.Workshop.M9.S01PackageByModule.Step3.Loyalty.Internal;

internal sealed class LoyaltyRepository
{
    private readonly Dictionary<string, int> _points = new();

    internal int Find(string email) => _points.GetValueOrDefault(email, 0);

    internal void Save(string email, int value) => _points[email] = value;
}

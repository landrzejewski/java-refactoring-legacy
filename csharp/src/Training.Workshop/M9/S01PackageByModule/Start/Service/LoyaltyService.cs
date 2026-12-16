using Training.Workshop.M9.S01PackageByModule.Start.Repository;

namespace Training.Workshop.M9.S01PackageByModule.Start.Service;

public sealed class LoyaltyService
{
    private readonly LoyaltyRepository _points;

    public LoyaltyService(LoyaltyRepository points)
    {
        _points = points;
    }

    public int Points(string email) => _points.Find(email);
}

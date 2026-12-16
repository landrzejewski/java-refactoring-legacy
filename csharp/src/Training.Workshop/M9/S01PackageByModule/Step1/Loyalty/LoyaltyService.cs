namespace Training.Workshop.M9.S01PackageByModule.Step1.Loyalty;

public sealed class LoyaltyService
{
    private readonly LoyaltyRepository _points;

    public LoyaltyService(LoyaltyRepository points)
    {
        _points = points;
    }

    public int Points(string email) => _points.Find(email);
}

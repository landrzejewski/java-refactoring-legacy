using Training.Workshop.Shared;

namespace Training.Workshop.M9.S01PackageByModule.Step2.Loyalty;

/// <summary>Publiczne API programu lojalnościowego. Reguła "punkt za każde pełne 10 zł" ma tu jedynego właściciela.</summary>
public sealed class LoyaltyModule
{
    private readonly LoyaltyRepository _points;

    public LoyaltyModule(LoyaltyRepository points)
    {
        _points = points;
    }

    public int Points(string email) => _points.Find(email);

    /// <summary>Nalicza punkty za zakup i zwraca, ile ich przybyło.</summary>
    public int Award(string email, Money spent)
    {
        int earned = (int)spent.Amount / 10;
        _points.Save(email, _points.Find(email) + earned);
        return earned;
    }
}

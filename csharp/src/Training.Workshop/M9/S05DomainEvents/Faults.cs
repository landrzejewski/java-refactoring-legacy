namespace Training.Workshop.M9.S05DomainEvents;

/// <summary>Przełączniki awarii dla testów (stabilna część sceny).</summary>
public sealed class Faults
{
    private bool _crashBeforeMarking;

    public bool LoyaltyDown { private get; set; }

    /// <summary>Proces dostarczający padnie raz: po wysłaniu zdarzenia, a przed zapisaniem, że je wysłał.</summary>
    public void CrashBeforeMarking() => _crashBeforeMarking = true;

    public void CheckLoyalty()
    {
        if (LoyaltyDown)
        {
            throw new InvalidOperationException("loyalty is down");
        }
    }

    public bool CrashesNow()
    {
        bool crash = _crashBeforeMarking;
        _crashBeforeMarking = false;
        return crash;
    }
}

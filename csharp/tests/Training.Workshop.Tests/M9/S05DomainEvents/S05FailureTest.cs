using Training.Workshop.M9.S05DomainEvents;

namespace Training.Workshop.Tests.M9.S05DomainEvents;

/// <summary>Celowe różnice między krokami: co się dzieje, gdy program lojalnościowy albo proces dostarczający zawiedzie.</summary>
public sealed class S05FailureTest
{
    private const string Anna = "anna@kino.pl";

    private readonly Faults _faults = new();

    [Fact]
    public void Step1ChargesTheCardAndLosesThePayment()
    {
        // ZASTANE, tak samo jak w Start: karta obciążona, a rezerwacja nadal nieopłacona
        ICinemaApi cinema = new Training.Workshop.M9.S05DomainEvents.Step1.CinemaApp(_faults);
        var booking = cinema.Book(Anna, 80);
        _faults.LoyaltyDown = true;

        Assert.Throws<InvalidOperationException>(() => cinema.Pay(booking));

        Assert.Equal(["B1 80"], cinema.CardCharges());
        Assert.Equal("NEW", cinema.Status(booking));
    }

    [Fact]
    public void OutboxSeparatesThePaymentFromTheLoyaltyFailure()
    {
        ICinemaApi cinema = new Training.Workshop.M9.S05DomainEvents.Step2.CinemaApp(_faults);
        var booking = cinema.Book(Anna, 80);
        _faults.LoyaltyDown = true;

        Assert.Equal("PAID 80", cinema.Pay(booking));
        cinema.DeliverEvents();
        Assert.Equal("PAID", cinema.Status(booking));
        Assert.Equal(0, cinema.Points(Anna));

        _faults.LoyaltyDown = false;
        cinema.DeliverEvents();
        Assert.Equal(8, cinema.Points(Anna));
    }

    [Fact]
    public void Step2CountsPointsTwiceAfterRedelivery()
    {
        // ZASTANE w kroku 2: ponowne dostarczenie powtarza skutek
        Assert.Equal(16, PointsAfterCrash(new Training.Workshop.M9.S05DomainEvents.Step2.CinemaApp(_faults)));
    }

    [Fact]
    public void Step3IgnoresTheRepeatedEvent()
    {
        ICinemaApi cinema = new Training.Workshop.M9.S05DomainEvents.Step3.CinemaApp(_faults);
        Assert.Equal(8, PointsAfterCrash(cinema));
        Assert.Equal(["anna@kino.pl: bilety B1"], cinema.Mails());
    }

    private int PointsAfterCrash(ICinemaApi cinema)
    {
        cinema.Pay(cinema.Book(Anna, 80));
        _faults.CrashBeforeMarking();
        cinema.DeliverEvents();
        cinema.DeliverEvents();
        return cinema.Points(Anna);
    }
}

using Training.Workshop.M9.Tools;
using Training.Workshop.Tests.Support;

namespace Training.Workshop.Tests.M9.S06ModularMonolith;

/// <summary>Postęp kampanii w liczbach: kto zna czyje tabele, gdzie są cykle i jakie zależności są dozwolone na końcu.</summary>
public sealed class S06ArchitectureTest
{
    private static ModuleMap MapOf(string step) =>
        new(SourceFiles.Workshop("M9", "S06ModularMonolith", step));

    [Fact]
    public void Step1HasModulesThatShareTablesAndFormACycle()
    {
        var map = MapOf("Step1");
        Assert.Equal(["Loyalty: Loyalty", "Repertoire: Screenings", "Reporting: Screenings",
            "Sales: Bookings, Loyalty, Screenings"], map.Tables());
        Assert.Equal(["Notifications <-> Sales"], map.Cycles());
    }

    [Fact]
    public void Step2HasNoSharedTablesButStillHasTheCycle()
    {
        var map = MapOf("Step2");
        Assert.Empty(map.Tables());
        Assert.Equal(["Notifications <-> Sales"], map.Cycles());
    }

    [Fact]
    public void Step3RemovesTheCycleWithEvents()
    {
        var map = MapOf("Step3");
        Assert.Empty(map.Tables());
        Assert.Empty(map.Cycles());
    }

    [Fact]
    public void Step4AllowsOnlyTheseDependencies()
    {
        var map = MapOf("Step4");
        Assert.Equal(
            [
                "Loyalty -> Sales",
                "Notifications -> Loyalty", "Notifications -> Sales", "Notifications -> Shared",
                "Reporting -> Repertoire", "Reporting -> Sales", "Reporting -> Shared",
                "Sales -> Payments", "Sales -> Repertoire", "Sales -> Shared",
            ],
            map.Dependencies());
        Assert.Empty(map.Cycles());
    }

    [Fact]
    public void Step4ExposesOnlyTheModuleApi()
    {
        var map = MapOf("Step4");
        Assert.Equal(
            [
                "Loyalty uses Sales.SalesEvent",
                "Notifications uses Loyalty.LoyaltyModule", "Notifications uses Sales.SalesEvent",
                "Notifications uses Shared.Formats",
                "Reporting uses Repertoire.ScreeningInfo", "Reporting uses Repertoire.Screenings",
                "Reporting uses Sales.BookingService", "Reporting uses Sales.SoldTickets",
                "Reporting uses Shared.Formats",
                "Sales uses Payments.LegacyPaymentGateway", "Sales uses Repertoire.ScreeningInfo",
                "Sales uses Repertoire.Screenings", "Sales uses Shared.Formats",
            ],
            map.ForeignTypes());
        // w Javie pilnuje tego kompilator (widoczność pakietowa), w jednym projekcie C# musi to zrobić test
        Assert.Empty(map.InternalLeaks());
    }
}

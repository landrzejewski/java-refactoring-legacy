using Training.Workshop.M9.Tools;

namespace Training.Workshop.Tests.M9.Tools;

/// <summary>Test samego narzędzia na stałej próbce kodu.</summary>
public sealed class ModuleMapTest : IDisposable
{
    private readonly string _dir = Directory.CreateTempSubdirectory("module-map-").FullName;

    public void Dispose() => Directory.Delete(_dir, true);

    [Fact]
    public void FindsDependenciesCyclesAndTables()
    {
        Write("""
            using App.Step1.Loyalty;
            using System.Collections.Generic;

            namespace App.Step1.Sales;

            class SalesModule { LoyaltyModule loyalty; void Pay() { db.Table("bookings"); db.Table("loyalty_points"); } }
            """, "Sales", "SalesModule.cs");
        Write("""
            using App.Step1.Sales;

            namespace App.Step1.Loyalty;

            class LoyaltyModule { SalesModule sales; void Award() { db.Table("loyalty_points"); LegacyDb.Bookings.Clear(); LegacyDb.Sequence++; } }
            """, "Loyalty", "LoyaltyModule.cs");
        Write("""
            using App.Step1.Sales;

            namespace App.Step1.Reports;

            class Reports { SalesModule sales; }
            """, "Reports", "Reports.cs");

        var map = new ModuleMap(Path.Combine(_dir, "Step1"));

        Assert.Equal(["Loyalty -> Sales", "Reports -> Sales", "Sales -> Loyalty"], map.Dependencies());
        Assert.Equal(["Loyalty <-> Sales"], map.Cycles());
        Assert.Equal(["Loyalty uses Sales.SalesModule", "Reports uses Sales.SalesModule",
            "Sales uses Loyalty.LoyaltyModule"], map.ForeignTypes());
        Assert.Equal(["Loyalty: Bookings, loyalty_points", "Sales: bookings, loyalty_points"], map.Tables());
        Assert.Empty(map.InternalLeaks());
    }

    [Fact]
    public void IgnoresCommentsAndUnusedUsings()
    {
        Write("namespace App.Step1.Loyalty;\nclass LoyaltyModule { }\n", "Loyalty", "LoyaltyModule.cs");
        Write("""
            using App.Step1.Loyalty;

            namespace App.Step1.Sales;

            // LoyaltyModule nalicza punkty
            /* Table("loyalty_points") */
            class SalesModule { string url = "http://kino.pl"; }
            """, "Sales", "SalesModule.cs");

        var map = new ModuleMap(Path.Combine(_dir, "Step1"));

        Assert.Empty(map.ForeignTypes());
        Assert.Empty(map.Tables());
    }

    [Fact]
    public void ReportsUseOfSomeoneElsesInternals()
    {
        Write("""
            using App.Step1.Loyalty.Internal;

            namespace App.Step1.Loyalty;

            class LoyaltyModule { LoyaltyRepository points; }
            """, "Loyalty", "LoyaltyModule.cs");
        Write("namespace App.Step1.Loyalty.Internal;\nclass LoyaltyRepository { }\n",
            "Loyalty", "Internal", "LoyaltyRepository.cs");
        Write("""
            using App.Step1.Loyalty.Internal;

            namespace App.Step1.Sales;

            class SalesModule { LoyaltyRepository points; }
            """, "Sales", "SalesModule.cs");
        // bez using: przestrzeń nadrzędna App.Step1 jest widoczna w całym wariancie
        Write("namespace App.Step1;\nclass CinemaApp { Loyalty.Internal.LoyaltyRepository points; }\n", "CinemaApp.cs");

        var map = new ModuleMap(Path.Combine(_dir, "Step1"));

        Assert.Equal(["Sales uses Loyalty.Internal.LoyaltyRepository"], map.ForeignTypes());
        Assert.Equal(["CinemaApp uses Loyalty.Internal.LoyaltyRepository",
            "Sales uses Loyalty.Internal.LoyaltyRepository"], map.InternalLeaks());
    }

    private void Write(string source, params string[] path)
    {
        var file = Path.Combine([_dir, "Step1", .. path]);
        Directory.CreateDirectory(Path.GetDirectoryName(file)!);
        File.WriteAllText(file, source);
    }
}

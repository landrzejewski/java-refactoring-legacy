using System.Globalization;

namespace Training.Workshop.M9.S06ModularMonolith.Step1.Sales;

/// <summary>Format kwot ("114.00").</summary>
public static class Formats
{
    public static string Amount(double value)
    {
        return value.ToString("F2", CultureInfo.InvariantCulture);
    }
}

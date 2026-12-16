using System.Globalization;

namespace Training.Workshop.M9.S06ModularMonolith.Step3.Shared;

/// <summary>Format kwot ("114.00"). Wspólne jądro: mały kod bez reguł biznesowych, którego może używać każdy moduł.</summary>
public static class Formats
{
    public static string Amount(double value)
    {
        return value.ToString("F2", CultureInfo.InvariantCulture);
    }
}

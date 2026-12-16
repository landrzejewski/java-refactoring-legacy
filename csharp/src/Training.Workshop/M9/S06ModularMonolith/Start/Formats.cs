using System.Globalization;

namespace Training.Workshop.M9.S06ModularMonolith.Start;

/// <summary>Format kwot ("114.00").</summary>
internal static class Formats
{
    internal static string Amount(double value)
    {
        return value.ToString("F2", CultureInfo.InvariantCulture);
    }
}

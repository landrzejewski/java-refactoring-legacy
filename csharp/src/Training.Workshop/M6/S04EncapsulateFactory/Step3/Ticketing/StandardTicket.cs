using Training.Workshop.Shared;

namespace Training.Workshop.M6.S04EncapsulateFactory.Step3.Ticketing;

public static partial class Tickets
{
    /// <summary>Krok 3: prywatny typ fabryki - poza Tickets nie da się go utworzyć ani nazwać. Ciało bez zmian względem kroku 2.</summary>
    private sealed class StandardTicket : ITicket
    {
        private readonly string _title;
        private readonly Money _base;
        private readonly int _row;

        public StandardTicket(string title, Money basePrice, int row)
        {
            _title = title;
            _base = basePrice;
            _row = row;
        }

        public Money Price()
        {
            return _base;
        }

        public string Describe()
        {
            return _title + " r" + _row + " " + Price();
        }
    }
}

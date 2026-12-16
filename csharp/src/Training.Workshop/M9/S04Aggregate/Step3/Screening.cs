using System.Globalization;

namespace Training.Workshop.M9.S04Aggregate.Step3;

/// <summary>Agregat seansu: pamięta tylko to, czego wymagają jego niezmienniki, czyli kto zajmuje które miejsce.</summary>
public sealed class Screening
{
    private const int Rows = 3;
    private const int SeatsPerRow = 4;
    private const int LimitPerCustomer = 6;

    private readonly SortedDictionary<string, string> _customerBySeat;

    public Screening(string id, IReadOnlyDictionary<string, string> customerBySeat, int version)
    {
        Id = id;
        Version = version;
        _customerBySeat = new SortedDictionary<string, string>(customerBySeat.ToDictionary(), StringComparer.Ordinal);
    }

    public string Id { get; }

    /// <summary>Wersja, którą odczytano z bazy. Repozytorium porówna ją przy zapisie.</summary>
    public int Version { get; }

    public void Occupy(string customer, IReadOnlyList<string> seats)
    {
        foreach (var seat in seats)
        {
            if (!Exists(seat))
            {
                throw new ReservationRefusedException("no such seat " + seat);
            }
            if (_customerBySeat.ContainsKey(seat))
            {
                throw new ReservationRefusedException("seat taken " + seat);
            }
        }
        int already = _customerBySeat.Values.Count(owner => owner == customer);
        if (already + seats.Count > LimitPerCustomer)
        {
            throw new ReservationRefusedException("limit " + LimitPerCustomer + " seats");
        }
        foreach (var seat in seats)
        {
            _customerBySeat[seat] = customer;
        }
    }

    public void Release(IReadOnlyList<string> seats)
    {
        foreach (var seat in seats)
        {
            _customerBySeat.Remove(seat);
        }
    }

    /// <summary>Kopia stanu dla repozytorium.</summary>
    public IReadOnlyDictionary<string, string> CustomerBySeat() => _customerBySeat.ToDictionary();

    public IReadOnlyList<string> TakenSeats() => _customerBySeat.Keys.ToList();

    private static bool Exists(string seat)
    {
        return seat[0] - 'A' < SeatsPerRow && int.Parse(seat[1..], CultureInfo.InvariantCulture) <= Rows;
    }
}

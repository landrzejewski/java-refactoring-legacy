namespace Training.Workshop.M9.S04Aggregate.Step2;

public sealed class ReservationRepository
{
    private readonly Dictionary<string, Reservation> _rows = new();

    public Reservation? Find(string id) => _rows.GetValueOrDefault(id);

    public void Save(Reservation reservation) => _rows[reservation.Id] = reservation;

    public void Delete(string id) => _rows.Remove(id);
}

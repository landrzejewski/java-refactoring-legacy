using Training.Workshop.M9.S01PackageByModule.Start.Model;

namespace Training.Workshop.M9.S01PackageByModule.Start.Repository;

public sealed class SaleRepository
{
    private readonly List<Sale> _rows = [];

    public void Add(Sale sale) => _rows.Add(sale);
}

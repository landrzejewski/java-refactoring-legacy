namespace Training.Workshop.M9.S01PackageByModule.Step2.Sales;

public sealed class SaleRepository
{
    private readonly List<Sale> _rows = [];

    public void Add(Sale sale) => _rows.Add(sale);
}

namespace Training.Workshop.M9.S01PackageByModule.Step3.Sales.Internal;

internal sealed class SaleRepository
{
    private readonly List<Sale> _rows = [];

    internal void Add(Sale sale) => _rows.Add(sale);
}

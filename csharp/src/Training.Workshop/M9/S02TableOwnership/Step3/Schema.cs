namespace Training.Workshop.M9.S02TableOwnership.Step3;

/// <summary>
/// Część wspólnej bazy przydzielona jednemu modułowi. W prawdziwej bazie to osobny schemat i użytkownik,
/// który ma uprawnienia tylko do swoich tabel.
/// </summary>
public sealed class Schema
{
    private readonly Database _database;
    private readonly string _module;
    private readonly IReadOnlySet<string> _tables;

    public Schema(Database database, string module, params string[] tables)
    {
        _database = database;
        _module = module;
        _tables = tables.ToHashSet();
    }

    public Table Table(string name)
    {
        if (!_tables.Contains(name))
        {
            throw new InvalidOperationException("module " + _module + " does not own table " + name);
        }
        return _database.Table(_module + "." + name);
    }
}

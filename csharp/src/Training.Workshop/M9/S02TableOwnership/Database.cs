namespace Training.Workshop.M9.S02TableOwnership;

/// <summary>
/// Jedna wspólna baza aplikacji (stabilna część sceny). Każdy, kto ma do niej dostęp, może czytać
/// i zmieniać każdą tabelę - dokładnie tak działa wspólny schemat w prawdziwym monolicie.
/// </summary>
public sealed class Database
{
    private readonly Dictionary<string, Table> _tables = new();

    public Table Table(string name)
    {
        if (!_tables.TryGetValue(name, out var table))
        {
            table = new Table();
            _tables[name] = table;
        }
        return table;
    }
}

/// <summary>Tabela z kluczem głównym; wiersze w kolejności wstawiania.</summary>
public sealed class Table
{
    private readonly Dictionary<string, Row> _rows = new();

    public int Size => _rows.Count;

    public Row Find(string key) => _rows[key];

    public Row FindOrCreate(string key)
    {
        if (!_rows.TryGetValue(key, out var row))
        {
            row = new Row();
            _rows[key] = row;
        }
        return row;
    }

    public IReadOnlyList<Row> All() => _rows.Values.ToList();
}

/// <summary>Wiersz tabeli: nazwa kolumny i wartość.</summary>
public sealed class Row
{
    private readonly Dictionary<string, object> _columns = new();

    public Row Set(string column, object value)
    {
        _columns[column] = value;
        return this;
    }

    public string Text(string column) => (string)_columns[column];

    public int Number(string column) => (int)_columns.GetValueOrDefault(column, 0);
}

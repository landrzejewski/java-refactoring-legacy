using System.Text.RegularExpressions;

namespace Training.Workshop.M9.Tools;

/// <summary>
/// Narzędzie modułu 9: najprostsza mapa modułów bez bibliotek. Moduł to podkatalog wariantu sceny
/// (np. Step2/Sales). Mapa powstaje z plików źródłowych: dyrektywy using i nazwy typów mówią, kto od kogo
/// zależy, a wywołania <c>Table("...")</c> i pola <c>LegacyDb.Tabela</c> - kto dotyka której tabeli.
/// <para>Dyrektywa using w C# wskazuje całą przestrzeń nazw, a nie typ jak import w Javie. Dlatego moduł B używa
/// typu z modułu A dopiero wtedy, gdy ma using do A i w jego kodzie pada nazwa tego typu (nazwa pliku).
/// Zmienna zadeklarowana przez <c>var</c> nazwy nie pokazuje, więc na granicy modułów sceny piszą typ wprost.</para>
/// <para>W projekcie produkcyjnym to samo robią osobne projekty (csproj), ArchUnitNET albo NetArchTest.</para>
/// </summary>
public sealed partial class ModuleMap
{
    /// <summary>Podkatalog i podprzestrzeń nazw z wnętrzem modułu, którego nie wolno używać z zewnątrz.</summary>
    private const string Internal = "Internal";

    private readonly SortedDictionary<string, SortedSet<string>> _foreignTypes = new(StringComparer.Ordinal);
    private readonly SortedDictionary<string, SortedSet<string>> _tables = new(StringComparer.Ordinal);
    private readonly SortedSet<string> _internalLeaks = new(StringComparer.Ordinal);

    /// <param name="variant">katalog wariantu, np. .../S01PackageByModule/Step1</param>
    public ModuleMap(string variant)
    {
        var name = new DirectoryInfo(variant).Name;
        var modules = Directory.GetDirectories(variant).Select(dir => new DirectoryInfo(dir).Name).ToList();
        var types = modules.SelectMany(module => TypesOf(variant, module)).ToList();
        foreach (var module in modules)
        {
            _foreignTypes[module] = new SortedSet<string>(StringComparer.Ordinal);
            _tables[module] = new SortedSet<string>(StringComparer.Ordinal);
            foreach (var file in SourcesIn(Path.Combine(variant, module), SearchOption.AllDirectories))
            {
                var source = ReadWithoutComments(file);
                _foreignTypes[module].UnionWith(types
                    .Where(type => type.Module != module && Uses(source, name, type))
                    .Select(type => type.FullName));
                _tables[module].UnionWith(Table().Matches(source).Select(match => match.Groups["table"].Value));
            }
            _internalLeaks.UnionWith(_foreignTypes[module].Where(IsInternal).Select(type => module + " uses " + type));
        }
        // pliki w katalogu wariantu (np. CinemaApp) składają moduły, ale ich wnętrza też nie mogą znać
        foreach (var file in SourcesIn(variant, SearchOption.TopDirectoryOnly))
        {
            var source = ReadWithoutComments(file);
            _internalLeaks.UnionWith(types
                .Where(type => IsInternal(type.FullName) && Uses(source, name, type))
                .Select(type => Path.GetFileNameWithoutExtension(file) + " uses " + type.FullName));
        }
    }

    /// <summary>Zależności między modułami, np. "Sales -&gt; Loyalty".</summary>
    public IReadOnlyList<string> Dependencies()
    {
        return _foreignTypes
            .SelectMany(entry => entry.Value.Select(type => entry.Key + " -> " + ModuleOf(type)))
            .Distinct()
            .Order(StringComparer.Ordinal)
            .ToList();
    }

    /// <summary>Z jakich typów innych modułów korzysta kod, np. "Sales uses Loyalty.LoyaltyModule".</summary>
    public IReadOnlyList<string> ForeignTypes()
    {
        return _foreignTypes
            .SelectMany(entry => entry.Value.Select(type => entry.Key + " uses " + type))
            .ToList();
    }

    /// <summary>
    /// Użycia cudzego wnętrza, np. "Sales uses Loyalty.Internal.LoyaltyRepository". W Javie pilnuje tego
    /// widoczność pakietowa. Tu wszystkie moduły są w jednym projekcie, więc <c>internal</c> ich nie rozdziela.
    /// </summary>
    public IReadOnlyList<string> InternalLeaks() => _internalLeaks.ToList();

    /// <summary>Pary modułów, które zależą od siebie nawzajem (także pośrednio), np. "Loyalty &lt;-&gt; Sales".</summary>
    public IReadOnlyList<string> Cycles()
    {
        return (from a in _foreignTypes.Keys
                from b in _foreignTypes.Keys
                where string.CompareOrdinal(a, b) < 0 && Reachable(a).Contains(b) && Reachable(b).Contains(a)
                select a + " <-> " + b).ToList();
    }

    /// <summary>Które tabele zna moduł, np. "Loyalty: bookings, loyalty_points". Moduły bez tabel są pominięte.</summary>
    public IReadOnlyList<string> Tables()
    {
        return _tables
            .Where(entry => entry.Value.Count > 0)
            .Select(entry => entry.Key + ": " + string.Join(", ", entry.Value))
            .ToList();
    }

    private HashSet<string> Reachable(string from)
    {
        var visited = new HashSet<string>();
        Visit(from, visited);
        return visited;
    }

    private void Visit(string module, HashSet<string> visited)
    {
        foreach (var next in _foreignTypes[module].Select(ModuleOf))
        {
            if (visited.Add(next))
            {
                Visit(next, visited);
            }
        }
    }

    private static string ModuleOf(string type) => type[..type.IndexOf('.')];

    private static bool IsInternal(string type) => type.Contains("." + Internal + ".", StringComparison.Ordinal);

    /// <summary>Typ zadeklarowany w module: nazwa pliku i przestrzeń nazw względem wariantu, np. "Loyalty.Internal".</summary>
    private sealed record DeclaredType(string Module, string Namespace, string Name)
    {
        internal string FullName => Namespace + "." + Name;
    }

    private static IEnumerable<DeclaredType> TypesOf(string variant, string module)
    {
        return SourcesIn(Path.Combine(variant, module), SearchOption.AllDirectories)
            .Select(file => new DeclaredType(module,
                string.Join('.', Path.GetDirectoryName(Path.GetRelativePath(variant, file))!
                    .Split(Path.DirectorySeparatorChar)),
                Path.GetFileNameWithoutExtension(file)));
    }

    /// <summary>
    /// Dwa sposoby użycia: using do przestrzeni nazw i nazwa typu w kodzie albo nazwa kwalifikowana
    /// (także w using static i w aliasie), np. Loyalty.LoyaltyModule.
    /// </summary>
    private static bool Uses(string source, string variant, DeclaredType type)
    {
        var imported = Regex.IsMatch(source,
            $@"^\s*using\s+[\w.]+\.{variant}\.{Regex.Escape(type.Namespace)}\s*;", RegexOptions.Multiline);
        return (imported && Regex.IsMatch(UsingDirective().Replace(source, ""), $@"\b{type.Name}\b"))
            || Regex.IsMatch(source, $@"\b{Regex.Escape(type.FullName)}\b");
    }

    private static IEnumerable<string> SourcesIn(string dir, SearchOption option) =>
        Directory.EnumerateFiles(dir, "*.cs", option);

    private static string ReadWithoutComments(string file) =>
        CommentOrLiteral().Replace(File.ReadAllText(file), match => match.Groups["literal"].Value);

    /// <summary>Komentarz albo napis: napisy zostają, żeby "http://..." nie wyglądało jak komentarz.</summary>
    [GeneratedRegex("""(?<literal>"(?:\\.|[^"\\\r\n])*"|'(?:\\.|[^'\\\r\n])+')|//[^\r\n]*|/\*[\s\S]*?\*/""")]
    private static partial Regex CommentOrLiteral();

    [GeneratedRegex(@"^\s*using\s[^;(]*;", RegexOptions.Multiline)]
    private static partial Regex UsingDirective();

    /// <summary>Tabela LegacyDb to słownik, więc po jej nazwie stoi [ albo kropka (licznik Sequence nie jest tabelą).</summary>
    [GeneratedRegex("""\bTable\("(?<table>\w+)"\)|\bLegacyDb\.(?<table>[A-Z]\w*)(?=[\[.])""")]
    private static partial Regex Table();
}

namespace Training.Workshop.M9.S03BoundedContexts.Step3.Repertoire;

/// <summary>Właściciel tabeli screenings. Innym modułom oddaje tylko ScreeningDetails.</summary>
public sealed class RepertoireModule
{
    public string Poster(string screeningId) => Entry(ScreeningTable.Find(screeningId)).Poster();

    public ScreeningDetails Details(string screeningId)
    {
        var row = ScreeningTable.Find(screeningId);
        return new ScreeningDetails(row.Title, row.OriginalTitle, row.Format, row.VipFromRow,
            row.Distributor, row.Week, row.Special);
    }

    private static ProgrammeEntry Entry(ScreeningRow row) => new(row.Title, row.Hall, row.Format, row.Special);
}

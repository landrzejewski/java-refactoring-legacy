namespace Training.Workshop.M9.S03BoundedContexts.Step2.Repertoire;

public sealed class RepertoireModule
{
    public string Poster(string screeningId) => Entry(ScreeningTable.Find(screeningId)).Poster();

    private static ProgrammeEntry Entry(ScreeningRow row) => new(row.Title, row.Hall, row.Format, row.Special);
}

namespace Training.Workshop.Tests.M9.S06ModularMonolith;

/// <summary>Każdy krok podziału monolitu daje dokładnie ten sam zapis dnia co stary system.</summary>
[Collection("Legacy")]
public sealed class S06GoldenMasterTest
{
    private static readonly Support.Scene<string, string> Scene = Support.Scene.Variants<string, string>()
        .Variant("start", day => S06Script.Run(new Start.Driver()))
        .Variant("step1", day => S06Script.Run(new Step1.Driver()))
        .Variant("step2", day => S06Script.Run(new Step2.Driver()))
        .Variant("step3", day => S06Script.Run(new Step3.Driver()))
        .Variant("step4", day => S06Script.Run(new Step4.Driver()))
        .Expect("jeden dzień kina", "2026-03-09/10", Approved());

    public static TheoryData<string> Cases => Scene.Tests();

    [Theory]
    [MemberData(nameof(Cases))]
    public void EveryStepKeepsTheApprovedBehaviour(string test) => Scene.Run(test);

    /// <summary>Plik wspólny z Javą; końce linii ujednolicone na wypadek pobrania repozytorium na Windows z CRLF.</summary>
    private static string Approved()
    {
        return File.ReadAllText(Path.Combine(AppContext.BaseDirectory, "Legacy", "cinema-manager.approved.txt"))
            .ReplaceLineEndings("\n");
    }
}

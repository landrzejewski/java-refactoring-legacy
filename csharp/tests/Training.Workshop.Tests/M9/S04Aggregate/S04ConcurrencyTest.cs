namespace Training.Workshop.Tests.M9.S04Aggregate;

/// <summary>Dwie osoby widzą wolne miejsce A1 w tej samej chwili. Test odtwarza przeplot bez wątków, więc jest powtarzalny.</summary>
public sealed class S04ConcurrencyTest
{
    [Fact]
    public void Step2LosesTheFirstReservation()
    {
        var repository = new Training.Workshop.M9.S04Aggregate.Step2.ScreeningRepository();
        var forAnna = repository.Find("S1");
        var forJan = repository.Find("S1");
        forAnna.Occupy("anna", ["A1"]);
        forJan.Occupy("jan", ["A1"]);

        repository.Save(forAnna);
        repository.Save(forJan);

        // ZASTANE: Anna dostała potwierdzenie, ale miejsce należy do Jana
        Assert.Equal("jan", repository.Find("S1").CustomerBySeat()["A1"]);
    }

    [Fact]
    public void Step3RejectsTheSecondWrite()
    {
        var repository = new Training.Workshop.M9.S04Aggregate.Step3.ScreeningRepository();
        var forAnna = repository.Find("S1");
        var forJan = repository.Find("S1");
        forAnna.Occupy("anna", ["A1"]);
        forJan.Occupy("jan", ["A1"]);

        repository.Save(forAnna);

        Assert.Throws<Training.Workshop.M9.S04Aggregate.Step3.ConcurrentChangeException>(() => repository.Save(forJan));
        Assert.Equal("anna", repository.Find("S1").CustomerBySeat()["A1"]);
    }
}

namespace Training.Workshop.M2.S01TestDoubles.Step3;

/// <summary>Spy: niczego nie wysyła, ale zapamiętuje, co miało zostać wysłane. Ocenia to test, a nie sam obiekt.</summary>
internal sealed class RecordingReceiptSender : IReceiptSender
{
    private readonly List<string> _sent = [];

    public void Send(string email, string text) => _sent.Add(email + ": " + text);

    internal IReadOnlyList<string> Sent() => _sent.ToList();
}

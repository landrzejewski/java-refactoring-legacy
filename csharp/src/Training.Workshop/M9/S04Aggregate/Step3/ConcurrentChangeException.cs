namespace Training.Workshop.M9.S04Aggregate.Step3;

/// <summary>Ktoś inny zapisał ten sam agregat po naszym odczycie. Trzeba wczytać go ponownie i spróbować jeszcze raz.</summary>
public sealed class ConcurrentChangeException(string aggregateId) : Exception("concurrent change of " + aggregateId);

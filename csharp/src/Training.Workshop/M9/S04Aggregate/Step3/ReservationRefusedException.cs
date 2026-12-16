namespace Training.Workshop.M9.S04Aggregate.Step3;

/// <summary>Agregat odmówił operacji, bo złamałaby jego niezmiennik.</summary>
public sealed class ReservationRefusedException(string reason) : Exception(reason);

using Training.Workshop.Shared;

namespace Training.Workshop.M2.S02Coverage;

/// <summary>Kontrakt: ile oddajemy za bilety anulowane na podaną liczbę godzin przed seansem.</summary>
public interface IRefundPolicy
{
    Money Refund(int hoursBefore, Money paid);
}

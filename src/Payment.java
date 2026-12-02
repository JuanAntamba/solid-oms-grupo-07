public abstract class Payment {
    // Contract: for a positive amount, return the amount collected now, in full.
    public abstract long pay(long amountCents);
}

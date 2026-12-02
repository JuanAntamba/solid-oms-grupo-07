public class DeferredPayment extends Payment {
    // Deferred orders collect nothing today.
    public long pay(long amountCents) { return 0; }
}

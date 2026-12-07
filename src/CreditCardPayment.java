/** Pago inmediato: cobra ahora el importe completo (cumple 0 <= cobrado <= importe). */
public class CreditCardPayment extends Payment {
    public long pay(long amountCents) { return amountCents; }
}

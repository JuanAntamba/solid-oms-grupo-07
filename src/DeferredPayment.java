/**
 * Pago diferido: el pedido se acepta y hoy no se cobra nada; el importe queda
 * pendiente (regla de negocio vigente). Cumple 0 <= cobrado <= importe.
 */
public class DeferredPayment extends Payment {
    public long pay(long amountCents) { return 0; }
}

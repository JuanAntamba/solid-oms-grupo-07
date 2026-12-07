/**
 * Contrato común de las modalidades de pago.
 *
 * Precondición: amountCents es positivo (importe final del pedido).
 * Postcondición: pay devuelve el importe cobrado en este momento, un valor
 * entre 0 y amountCents (ambos incluidos). El saldo no cobrado queda pendiente
 * según la modalidad (por ejemplo, pago diferido).
 *
 * Ninguna modalidad debe requerir un tratamiento especial de quien la usa.
 */
public abstract class Payment {
    public abstract long pay(long amountCents);
}

/**
 * Contrato de una política de descuento.
 * Para incorporar una política nueva se crea otra implementación y se registra
 * en DiscountPolicies; la lógica de cálculo de DiscountCalculator no se modifica.
 */
public interface DiscountPolicy {
    /** Indica si la política corresponde al pedido. */
    boolean appliesTo(Order order);

    /** Porcentaje de descuento que concede la política (0 a 100). */
    int percentage();
}

import java.util.ArrayList;
import java.util.List;

/**
 * Calcula el importe final aplicando la primera política registrada que
 * corresponda al pedido; si ninguna corresponde (por ejemplo OTHER), no hay descuento.
 * Abierta a nuevas políticas y cerrada a modificaciones de su lógica de cálculo.
 */
public class DiscountCalculator {
    private final List<DiscountPolicy> policies;

    public DiscountCalculator() {
        this(DiscountPolicies.registered());
    }

    public DiscountCalculator(List<DiscountPolicy> policies) {
        this.policies = new ArrayList<>(policies);
    }

    public long finalAmount(Order order) {
        for (DiscountPolicy policy : policies) {
            if (policy.appliesTo(order)) {
                return order.getTotalCents() - order.getTotalCents() * policy.percentage() / 100;
            }
        }
        return order.getTotalCents();
    }
}

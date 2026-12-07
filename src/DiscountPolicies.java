import java.util.Arrays;
import java.util.List;

/**
 * Registro de las políticas de descuento vigentes.
 * Es el único punto que se configura al incorporar una política nueva.
 */
public final class DiscountPolicies {
    private DiscountPolicies() { }

    public static List<DiscountPolicy> registered() {
        return Arrays.<DiscountPolicy>asList(
                new RegularDiscountPolicy(),
                new PremiumDiscountPolicy(),
                new VipDiscountPolicy());
    }
}

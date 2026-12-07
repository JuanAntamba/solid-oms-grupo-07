import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio alternativo: conserva los pedidos en una lista, en orden de registro.
 * Respeta el mismo contrato que MemoryOrderRepository y demuestra que el
 * almacenamiento se sustituye sin modificar OrderService.
 */
public class ListOrderRepository implements OrderRepository {
    private final List<Order> orders = new ArrayList<>();

    public void save(Order order) {
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getId().equals(order.getId())) {
                orders.set(i, order);
                return;
            }
        }
        orders.add(order);
    }

    public Order find(String id) {
        for (Order order : orders) {
            if (order.getId().equals(id)) return order;
        }
        return null;
    }
}

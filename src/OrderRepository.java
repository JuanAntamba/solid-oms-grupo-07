/**
 * Contrato de almacenamiento y consulta de pedidos del que depende OrderService.
 * save: guarda el pedido; si ya existe uno con el mismo id, lo reemplaza.
 * find: devuelve el pedido guardado con ese id, o null si no existe.
 */
public interface OrderRepository {
    void save(Order order);
    Order find(String id);
}

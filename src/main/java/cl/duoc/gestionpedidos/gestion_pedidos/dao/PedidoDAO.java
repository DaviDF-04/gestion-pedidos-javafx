package cl.duoc.gestionpedidos.gestion_pedidos.dao;

import cl.duoc.gestionpedidos.gestion_pedidos.model.Pedido;
import java.sql.SQLException;
import java.util.List;

public interface PedidoDAO {
    List<Pedido> listarTodos() throws SQLException;
    boolean insertar(Pedido pedido) throws SQLException;
    boolean actualizar(Pedido pedido) throws SQLException;
    boolean eliminar(int idPedido) throws SQLException;
}


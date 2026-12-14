package cl.duoc.gestionpedidos.gestion_pedidos.repository;

import cl.duoc.gestionpedidos.gestion_pedidos.dao.ItemMenuDAO;
import cl.duoc.gestionpedidos.gestion_pedidos.dao.PedidoDAO;
import cl.duoc.gestionpedidos.gestion_pedidos.exception.PedidoInvalidoException;
import cl.duoc.gestionpedidos.gestion_pedidos.model.ItemMenu;
import cl.duoc.gestionpedidos.gestion_pedidos.model.Pedido;
import cl.duoc.gestionpedidos.gestion_pedidos.model.PedidoDelivery;

import java.sql.SQLException;
import java.util.List;

public class PedidoRepository {
    private final PedidoDAO pedidoDAO;
    private final ItemMenuDAO itemMenuDAO;

    public PedidoRepository(PedidoDAO pedidoDAO, ItemMenuDAO itemMenuDAO) {
        this.pedidoDAO = pedidoDAO;
        this.itemMenuDAO = itemMenuDAO;
    }

    public List<Pedido> obtenerTodosLosPedidos() throws SQLException {
        return pedidoDAO.listarTodos();
    }

    public List<ItemMenu> obtenerMenuDisponible() throws SQLException {
        return itemMenuDAO.listarDisponibles();
    }

    public boolean guardarPedido(Pedido pedido) throws SQLException, PedidoInvalidoException {
        validarPedido(pedido);
        if (pedido.getIdPedido() == 0) {
            return pedidoDAO.insertar(pedido);
        } else {
            return pedidoDAO.actualizar(pedido);
        }
    }

    public boolean eliminarPedido(int idPedido) throws SQLException {
        return pedidoDAO.eliminar(idPedido);
    }

    private void validarPedido(Pedido pedido) throws PedidoInvalidoException {
        if (pedido.getCliente() == null || pedido.getCliente().trim().isEmpty()) {
            throw new PedidoInvalidoException("El nombre del cliente es obligatorio.");
        }
        if (pedido.getDetalles() == null || pedido.getDetalles().isEmpty()) {
            throw new PedidoInvalidoException("El pedido debe contener al menos un producto.");
        }
        if (pedido instanceof PedidoDelivery) {
            String dir = ((PedidoDelivery) pedido).getDireccion();
            if (dir == null || dir.trim().isEmpty()) {
                throw new PedidoInvalidoException("La dirección es obligatoria para pedidos Delivery.");
            }
        }
    }
}
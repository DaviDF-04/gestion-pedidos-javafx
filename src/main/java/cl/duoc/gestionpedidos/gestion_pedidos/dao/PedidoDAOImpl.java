package cl.duoc.gestionpedidos.gestion_pedidos.dao;

import cl.duoc.gestionpedidos.gestion_pedidos.config.ConexionDB;
import cl.duoc.gestionpedidos.gestion_pedidos.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOImpl implements PedidoDAO {

    @Override
    public List<Pedido> listarTodos() throws SQLException {
        List<Pedido> pedidos = new ArrayList<>();
        String sql = "SELECT id_pedido, cliente, tipo, direccion, fecha FROM pedido ORDER BY id_pedido DESC";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id_pedido");
                String cliente = rs.getString("cliente");
                String tipo = rs.getString("tipo");
                String direccion = rs.getString("direccion");
                Timestamp fecha = rs.getTimestamp("fecha");

                Pedido pedido;
                switch (tipo) {
                    case "DELIVERY":
                        pedido = new PedidoDelivery(id, cliente, direccion);
                        break;
                    case "RETIRO":
                        pedido = new PedidoRetiro(id, cliente);
                        break;
                    default:
                        pedido = new PedidoLocal(id, cliente);
                        break;
                }
                if (fecha != null) {
                    pedido.setFecha(fecha.toLocalDateTime());
                }
                pedido.setDetalles(obtenerDetallesPorPedido(conn, id));
                pedidos.add(pedido);
            }
        }
        return pedidos;
    }

    private List<DetallePedido> obtenerDetallesPorPedido(Connection conn, int idPedido) throws SQLException {
        List<DetallePedido> detalles = new ArrayList<>();
        String sql = "SELECT pi.cantidad, pi.precio_unitario, im.id_item, im.nombre, im.precio, im.disponible " +
                "FROM pedido_item pi " +
                "JOIN item_menu im ON pi.id_item = im.id_item " +
                "WHERE pi.id_pedido = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ItemMenu item = new ItemMenu(
                            rs.getInt("id_item"),
                            rs.getString("nombre"),
                            rs.getInt("precio"),
                            rs.getBoolean("disponible")
                    );
                    DetallePedido detalle = new DetallePedido(item, rs.getInt("cantidad"));
                    detalle.setPrecioUnitario(rs.getInt("precio_unitario"));
                    detalles.add(detalle);
                }
            }
        }
        return detalles;
    }

    @Override
    public boolean insertar(Pedido pedido) throws SQLException {
        String sqlPedido = "INSERT INTO pedido (cliente, tipo, direccion, recargo_delivery) VALUES (?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO pedido_item (id_pedido, id_item, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionDB.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement psPedido = conn.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                psPedido.setString(1, pedido.getCliente());
                psPedido.setString(2, pedido.getTipo());

                if (pedido instanceof PedidoDelivery) {
                    psPedido.setString(3, ((PedidoDelivery) pedido).getDireccion());
                    psPedido.setInt(4, PedidoDelivery.RECARGO_DELIVERY);
                } else {
                    psPedido.setNull(3, Types.VARCHAR);
                    psPedido.setInt(4, 0);
                }

                int filasAfectadas = psPedido.executeUpdate();
                if (filasAfectadas == 0) {
                    conn.rollback();
                    return false;
                }

                try (ResultSet keys = psPedido.getGeneratedKeys()) {
                    if (keys.next()) {
                        pedido.setIdPedido(keys.getInt(1));
                    }
                }
            }

            try (PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle)) {
                for (DetallePedido detalle : pedido.getDetalles()) {
                    psDetalle.setInt(1, pedido.getIdPedido());
                    psDetalle.setInt(2, detalle.getItem().getIdItem());
                    psDetalle.setInt(3, detalle.getCantidad());
                    psDetalle.setInt(4, detalle.getPrecioUnitario());
                    psDetalle.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                ConexionDB.cerrarConexion(conn);
            }
        }
    }

    @Override
    public boolean actualizar(Pedido pedido) throws SQLException {
        String sqlUpdate = "UPDATE pedido SET cliente = ?, tipo = ?, direccion = ?, recargo_delivery = ? WHERE id_pedido = ?";
        String sqlDeleteDetalles = "DELETE FROM pedido_item WHERE id_pedido = ?";
        String sqlInsertDetalle = "INSERT INTO pedido_item (id_pedido, id_item, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionDB.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                psUpdate.setString(1, pedido.getCliente());
                psUpdate.setString(2, pedido.getTipo());

                if (pedido instanceof PedidoDelivery) {
                    psUpdate.setString(3, ((PedidoDelivery) pedido).getDireccion());
                    psUpdate.setInt(4, PedidoDelivery.RECARGO_DELIVERY);
                } else {
                    psUpdate.setNull(3, Types.VARCHAR);
                    psUpdate.setInt(4, 0);
                }
                psUpdate.setInt(5, pedido.getIdPedido());

                if (psUpdate.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            try (PreparedStatement psDel = conn.prepareStatement(sqlDeleteDetalles)) {
                psDel.setInt(1, pedido.getIdPedido());
                psDel.executeUpdate();
            }

            try (PreparedStatement psIns = conn.prepareStatement(sqlInsertDetalle)) {
                for (DetallePedido detalle : pedido.getDetalles()) {
                    psIns.setInt(1, pedido.getIdPedido());
                    psIns.setInt(2, detalle.getItem().getIdItem());
                    psIns.setInt(3, detalle.getCantidad());
                    psIns.setInt(4, detalle.getPrecioUnitario());
                    psIns.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                ConexionDB.cerrarConexion(conn);
            }
        }
    }

    @Override
    public boolean eliminar(int idPedido) throws SQLException {
        String sql = "DELETE FROM pedido WHERE id_pedido = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            return ps.executeUpdate() > 0;
        }
    }
}


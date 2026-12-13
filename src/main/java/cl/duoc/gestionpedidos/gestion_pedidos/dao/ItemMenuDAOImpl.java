package cl.duoc.gestionpedidos.gestion_pedidos.dao;

import cl.duoc.gestionpedidos.gestion_pedidos.config.ConexionDB;
import cl.duoc.gestionpedidos.gestion_pedidos.model.ItemMenu;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemMenuDAOImpl implements ItemMenuDAO {

    @Override
    public List<ItemMenu> listarDisponibles() throws SQLException {
        List<ItemMenu> lista = new ArrayList<>();
        String sql = "SELECT id_item, nombre, precio, disponible FROM item_menu WHERE disponible = TRUE";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new ItemMenu(
                        rs.getInt("id_item"),
                        rs.getString("nombre"),
                        rs.getInt("precio"),
                        rs.getBoolean("disponible")
                ));
            }
        }
        return lista;
    }
}


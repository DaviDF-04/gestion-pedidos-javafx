package cl.duoc.gestionpedidos.gestion_pedidos.dao;

import cl.duoc.gestionpedidos.gestion_pedidos.model.ItemMenu;
import java.sql.SQLException;
import java.util.List;

public interface ItemMenuDAO {
    List<ItemMenu> listarDisponibles() throws SQLException;
}


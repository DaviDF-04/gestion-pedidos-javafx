module cl.duoc.gestionpedidos.gestion_pedidos {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.gestionpedidos.gestion_pedidos to javafx.fxml;
    opens cl.duoc.gestionpedidos.gestion_pedidos.controller to javafx.fxml;
    opens cl.duoc.gestionpedidos.gestion_pedidos.model to javafx.base;

    exports cl.duoc.gestionpedidos.gestion_pedidos;
}

module cl.duoc.gestionpedidos.gestion_pedidos {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.gestionpedidos.gestion_pedidos to javafx.fxml;
    exports cl.duoc.gestionpedidos.gestion_pedidos;
}
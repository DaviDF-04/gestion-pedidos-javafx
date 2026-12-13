package cl.duoc.gestionpedidos.gestion_pedidos.model;

public class PedidoRetiro extends Pedido {

    public PedidoRetiro(int idPedido, String cliente) {
        super(idPedido, cliente);
    }

    @Override
    public int calcularTotal() {
        return calcularSubtotalItems();
    }

    @Override
    public String getTipo() {
        return "RETIRO";
    }
}


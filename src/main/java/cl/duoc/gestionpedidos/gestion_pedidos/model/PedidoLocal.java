package cl.duoc.gestionpedidos.gestion_pedidos.model;

public class PedidoLocal extends Pedido {

    public PedidoLocal(int idPedido, String cliente) {
        super(idPedido, cliente);
    }

    @Override
    public int calcularTotal() {
        return calcularSubtotalItems();
    }

    @Override
    public String getTipo() {
        return "LOCAL";
    }
}


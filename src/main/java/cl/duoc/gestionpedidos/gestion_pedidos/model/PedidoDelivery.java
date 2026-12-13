package cl.duoc.gestionpedidos.gestion_pedidos.model;

public class PedidoDelivery extends Pedido {

    public static final int RECARGO_DELIVERY = 2500;
    private String direccion;

    public PedidoDelivery(int idPedido, String cliente, String direccion) {
        super(idPedido, cliente);
        this.direccion = direccion;
    }

    @Override
    public int calcularTotal() {
        return calcularSubtotalItems() + RECARGO_DELIVERY;
    }

    @Override
    public String getTipo() {
        return "DELIVERY";
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
}

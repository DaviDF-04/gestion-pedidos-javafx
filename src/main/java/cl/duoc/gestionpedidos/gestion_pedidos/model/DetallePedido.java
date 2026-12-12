package cl.duoc.gestionpedidos.gestion_pedidos.model;

public class DetallePedido {
    private ItemMenu item;
    private int cantidad;
    private int precioUnitario;

    public DetallePedido(ItemMenu item, int cantidad) {
        this.item = item;
        this.cantidad = cantidad;
        this.precioUnitario = item.getPrecio();
    }

    public int calcularSubtotal() {
        return precioUnitario * cantidad;
    }

    public ItemMenu getItem() { return item; }
    public void setItem(ItemMenu item) { this.item = item; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public int getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(int precioUnitario) { this.precioUnitario = precioUnitario; }
}


package cl.duoc.gestionpedidos.gestion_pedidos.controller;

import cl.duoc.gestionpedidos.gestion_pedidos.exception.PedidoInvalidoException;
import cl.duoc.gestionpedidos.gestion_pedidos.model.*;
import cl.duoc.gestionpedidos.gestion_pedidos.repository.PedidoRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

public class FormularioPedidoController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtCliente;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtDireccion;
    @FXML private ComboBox<ItemMenu> cmbMenu;
    @FXML private Spinner<Integer> spnCantidad;
    @FXML private TableView<DetallePedido> tablaDetalle;
    @FXML private TableColumn<DetallePedido, String> colDetalleProducto;
    @FXML private TableColumn<DetallePedido, Number> colDetalleCantidad;
    @FXML private TableColumn<DetallePedido, Number> colDetalleSubtotal;
    @FXML private Label lblTotalPedido;

    private PedidoRepository repository;
    private Pedido pedidoOriginal;
    private final ObservableList<DetallePedido> detallesTemporales = FXCollections.observableArrayList();
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("LOCAL", "RETIRO", "DELIVERY"));
        cmbTipo.setValue("LOCAL");
        txtDireccion.setDisable(true);

        cmbTipo.valueProperty().addListener((obs, antiguo, nuevo) -> {
            boolean esDelivery = "DELIVERY".equals(nuevo);
            txtDireccion.setDisable(!esDelivery);
            if (!esDelivery) txtDireccion.clear();
            recalcularTotalVisual();
        });

        spnCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, 1));

        colDetalleProducto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getItem().getNombre()));
        colDetalleCantidad.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidad()));
        colDetalleSubtotal.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().calcularSubtotal()));
        tablaDetalle.setItems(detallesTemporales);
    }

    public void inicializarDatos(PedidoRepository repository, Pedido pedidoAEditar) {
        this.repository = repository;
        this.pedidoOriginal = pedidoAEditar;

        try {
            cmbMenu.setItems(FXCollections.observableArrayList(repository.obtenerMenuDisponible()));
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de BD", "No se pudo cargar el menú: " + e.getMessage());
        }

        if (pedidoAEditar != null) {
            lblTitulo.setText("Editar Pedido #" + pedidoAEditar.getIdPedido());
            txtCliente.setText(pedidoAEditar.getCliente());
            cmbTipo.setValue(pedidoAEditar.getTipo());
            if (pedidoAEditar instanceof PedidoDelivery) {
                txtDireccion.setText(((PedidoDelivery) pedidoAEditar).getDireccion());
            }
            detallesTemporales.setAll(pedidoAEditar.getDetalles());
            recalcularTotalVisual();
        }
    }

    @FXML
    private void onAgregarItem() {
        ItemMenu itemSeleccionado = cmbMenu.getValue();
        int cantidad = spnCantidad.getValue();

        if (itemSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Selecciona un producto del menú antes de agregar.");
            return;
        }

        for (DetallePedido d : detallesTemporales) {
            if (d.getItem().getIdItem() == itemSeleccionado.getIdItem()) {
                d.setCantidad(d.getCantidad() + cantidad);
                tablaDetalle.refresh();
                recalcularTotalVisual();
                return;
            }
        }

        detallesTemporales.add(new DetallePedido(itemSeleccionado, cantidad));
        recalcularTotalVisual();
    }

    @FXML
    private void onQuitarItem() {
        DetallePedido seleccionado = tablaDetalle.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            detallesTemporales.remove(seleccionado);
            recalcularTotalVisual();
        }
    }

    private void recalcularTotalVisual() {
        int subtotal = 0;
        for (DetallePedido d : detallesTemporales) {
            subtotal += d.calcularSubtotal();
        }
        int recargo = "DELIVERY".equals(cmbTipo.getValue()) ? PedidoDelivery.RECARGO_DELIVERY : 0;
        lblTotalPedido.setText("$" + (subtotal + recargo));
    }

    @FXML
    private void onGuardar() {
        String cliente = txtCliente.getText();
        String tipo = cmbTipo.getValue();
        String direccion = txtDireccion.getText();

        if (cliente == null || cliente.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Debes ingresar el nombre del cliente.");
            return;
        }
        if ("DELIVERY".equals(tipo) && (direccion == null || direccion.trim().isEmpty())) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Debes ingresar una dirección para pedidos Delivery.");
            return;
        }
        if (detallesTemporales.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Debes agregar al menos un producto al pedido.");
            return;
        }

        try {
            int id = (pedidoOriginal != null) ? pedidoOriginal.getIdPedido() : 0;
            Pedido pedidoConstruido;

            switch (tipo) {
                case "DELIVERY":
                    pedidoConstruido = new PedidoDelivery(id, cliente.trim(), direccion.trim());
                    break;
                case "RETIRO":
                    pedidoConstruido = new PedidoRetiro(id, cliente.trim());
                    break;
                default:
                    pedidoConstruido = new PedidoLocal(id, cliente.trim());
                    break;
            }

            for (DetallePedido det : detallesTemporales) {
                pedidoConstruido.agregarItem(det.getItem(), det.getCantidad());
            }

            if (repository.guardarPedido(pedidoConstruido)) {
                guardadoExitoso = true;
                cerrarVentana();
            }
        } catch (PedidoInvalidoException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudo guardar el pedido: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCliente.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}


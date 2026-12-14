package cl.duoc.gestionpedidos.gestion_pedidos.controller;


import cl.duoc.gestionpedidos.gestion_pedidos.dao.ItemMenuDAOImpl;
import cl.duoc.gestionpedidos.gestion_pedidos.dao.PedidoDAOImpl;
import cl.duoc.gestionpedidos.gestion_pedidos.model.Pedido;
import cl.duoc.gestionpedidos.gestion_pedidos.repository.PedidoRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Pedido> tablaPedidos;
    @FXML private TableColumn<Pedido, Number> colId;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, Number> colItems;
    @FXML private TableColumn<Pedido, Number> colTotal;
    @FXML private TableColumn<Pedido, String> colFecha;
    @FXML private Label lblTotalRecaudado;

    private final PedidoRepository repository;
    private final ObservableList<Pedido> listaPedidos;
    private FilteredList<Pedido> listaFiltrada;

    public PrincipalController() {
        this.repository = new PedidoRepository(new PedidoDAOImpl(), new ItemMenuDAOImpl());
        this.listaPedidos = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltroEnTiempoReal();
        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        colId.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getIdPedido()));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCliente()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipo()));
        colItems.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getCantidadTotalItems()));
        colTotal.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().calcularTotal()));
        colFecha.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getFecha() != null ? cell.getValue().getFecha().format(formato) : ""
        ));
    }

    private void configurarFiltroEnTiempoReal() {
        listaFiltrada = new FilteredList<>(listaPedidos, p -> true);
        txtBuscar.textProperty().addListener((obs, antiguo, nuevo) -> {
            String filtro = (nuevo == null) ? "" : nuevo.trim().toLowerCase();
            listaFiltrada.setPredicate(pedido -> {
                if (filtro.isEmpty()) return true;
                boolean coincideId = String.valueOf(pedido.getIdPedido()).contains(filtro);
                boolean coincideCliente = pedido.getCliente().toLowerCase().contains(filtro);
                boolean coincideTipo = pedido.getTipo().toLowerCase().contains(filtro);
                return coincideId || coincideCliente || coincideTipo;
            });
        });
        tablaPedidos.setItems(listaFiltrada);
    }

    private void cargarDatosDesdeBD() {
        try {
            listaPedidos.setAll(repository.obtenerTodosLosPedidos());
            actualizarTotalRecaudado();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar los pedidos: " + e.getMessage());
        }
    }

    private void actualizarTotalRecaudado() {
        int total = 0;
        for (Pedido p : listaPedidos) {
            total += p.calcularTotal(); // Polimorfismo sobre colección List<Pedido>
        }
        lblTotalRecaudado.setText("$" + total);
    }

    @FXML
    private void onNuevoPedido() {
        abrirFormularioModal(null);
    }

    @FXML
    private void onEditarPedido() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un pedido de la tabla para editar.");
            return;
        }
        abrirFormularioModal(seleccionado);
    }

    @FXML
    private void onEliminarPedido() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un pedido de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el pedido #" + seleccionado.getIdPedido() + " de " + seleccionado.getCliente() + "?");
        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                if (repository.eliminarPedido(seleccionado.getIdPedido())) {
                    cargarDatosDesdeBD();
                }
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormularioModal(Pedido pedidoAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/cl/duoc/gestionpedidos/gestion_pedidos/formulario-pedido-view.fxml"));
            Parent root = loader.load();


            FormularioPedidoController controller = loader.getController();
            controller.inicializarDatos(repository, pedidoAEditar);

            Stage stage = new Stage();
            stage.setTitle(pedidoAEditar == null ? "Crear Pedido" : "Editar Pedido #" + pedidoAEditar.getIdPedido());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatosDesdeBD();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}


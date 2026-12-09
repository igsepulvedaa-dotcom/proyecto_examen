package cl.duoc.verdeurbano.controller;

import cl.duoc.verdeurbano.model.OrdenJardineria;
import cl.duoc.verdeurbano.repository.RepositoryException;
import cl.duoc.verdeurbano.repository.SolicitudRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Locale;
import java.util.Objects;

/** Controlador de la ventana principal: solo se comunica con Repository. */
public final class MainController {
    private static final String[] CLASES_ESTADO = {
            "estado-pendiente", "estado-proceso", "estado-finalizada"
    };
    @FXML private TextField txtBuscar;
    @FXML private Label lblTotal;
    @FXML private TableView<OrdenJardineria> tblSolicitudes;
    @FXML private TableColumn<OrdenJardineria, String> colCodigo, colTipo, colSolicitante,
            colCorreo, colDescripcion, colVisitas, colDetalle, colEstado, colValor;

    private SolicitudRepository repo;
    private final ObservableList<OrdenJardineria> datos = FXCollections.observableArrayList();
    private FilteredList<OrdenJardineria> filtradas;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colSolicitante.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSolicitante().getNombre()));
        colCorreo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSolicitante().getCorreo()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colVisitas.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getVisitas())));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("$%,.0f", c.getValue().calcularValor())));

        filtradas = new FilteredList<>(datos, o -> true);
        SortedList<OrdenJardineria> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tblSolicitudes.comparatorProperty());
        tblSolicitudes.setItems(ordenadas);
        txtBuscar.textProperty().addListener((obs, antes, texto) -> {
            filtradas.setPredicate(o -> coincide(o, texto));
            actualizarTotal();
        });

        // I2: aplicar CSS distinto a cada estado; doble clic para editar.
        tblSolicitudes.setRowFactory(tabla -> {
            TableRow<OrdenJardineria> fila = new TableRow<>() {
                @Override
                protected void updateItem(OrdenJardineria o, boolean vacia) {
                    super.updateItem(o, vacia);
                    getStyleClass().removeAll(CLASES_ESTADO);
                    if (!vacia && o != null) getStyleClass().add(claseEstado(o.getEstado()));
                }
            };
            fila.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !fila.isEmpty()) abrirFormulario(fila.getItem());
            });
            return fila;
        });
        actualizarTotal();
    }

    /** Se inyecta después de FXMLLoader.load(), desde App. */
    public void setRepository(SolicitudRepository repo) {
        this.repo = Objects.requireNonNull(repo);
        cargar();
    }

    @FXML private void onNueva() { abrirFormulario(null); }

    @FXML
    private void onEditar() {
        OrdenJardineria sel = tblSolicitudes.getSelectionModel().getSelectedItem();
        if (sel == null) { alerta(Alert.AlertType.WARNING, "Selecciona una solicitud."); return; }
        abrirFormulario(sel);
    }

    @FXML
    private void onResumen() {
        OrdenJardineria sel = tblSolicitudes.getSelectionModel().getSelectedItem();
        if (sel == null) { alerta(Alert.AlertType.WARNING, "Selecciona una solicitud."); return; }
        Alert a = new Alert(Alert.AlertType.INFORMATION, sel.obtenerResumen());
        a.setTitle("Resumen");
        a.setHeaderText("Resumen de " + sel.getCodigo());
        a.showAndWait();
    }

    @FXML
    private void onEliminar() {
        OrdenJardineria sel = tblSolicitudes.getSelectionModel().getSelectedItem();
        if (sel == null) { alerta(Alert.AlertType.WARNING, "Selecciona una solicitud."); return; }
        Alert conf = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la solicitud " + sel.getCodigo() + "?");
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        try {
            repo.eliminar(sel.getCodigo());
            cargar();
        } catch (RepositoryException e) {
            alerta(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    private void abrirFormulario(OrdenJardineria solicitud) {
        if (repo == null) { alerta(Alert.AlertType.ERROR, "Repository no está inicializado."); return; }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/cl/duoc/verdeurbano/view/form-view.fxml"));
            Parent raiz = loader.load();
            FormularioController form = loader.getController();
            form.setRepository(repo);
            if (solicitud == null) form.prepararNueva();
            else form.setSolicitud(solicitud);

            Stage ventana = new Stage();
            ventana.initOwner(tblSolicitudes.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle(solicitud == null ? "Nueva solicitud" : "Editar " + solicitud.getCodigo());
            ventana.setScene(new Scene(raiz));
            ventana.setResizable(false);
            ventana.showAndWait();
            if (form.isGuardado()) cargar();
        } catch (IOException e) {
            alerta(Alert.AlertType.ERROR, "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private String claseEstado(String estado) {
        return switch (estado == null ? "" : estado) {
            case OrdenJardineria.EN_PROCESO -> "estado-proceso";
            case OrdenJardineria.FINALIZADA -> "estado-finalizada";
            default -> "estado-pendiente";
        };
    }

    private boolean coincide(OrdenJardineria o, String texto) {
        if (texto == null || texto.isBlank()) return true;
        String q = texto.strip().toLowerCase(Locale.ROOT);
        return o.getCodigo().toLowerCase(Locale.ROOT).contains(q)
                || o.getSolicitante().getNombre().toLowerCase(Locale.ROOT).contains(q);
    }

    private void cargar() {
        try {
            datos.setAll(repo.listar());
            actualizarTotal();
        } catch (RepositoryException e) {
            alerta(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    private void actualizarTotal() {
        lblTotal.setText(filtradas.size() + " de " + datos.size() + " solicitudes");
    }

    private void alerta(Alert.AlertType tipo, String mensaje) {
        new Alert(tipo, mensaje).showAndWait();
    }
}

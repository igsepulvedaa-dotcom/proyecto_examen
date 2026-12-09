package cl.duoc.verdeurbano.controller;

import cl.duoc.verdeurbano.model.*;
import cl.duoc.verdeurbano.repository.ReglaNegocioException;
import cl.duoc.verdeurbano.repository.RepositoryException;
import cl.duoc.verdeurbano.repository.SolicitudRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.List;
import java.util.Objects;

/** Registro y edición; permite un solicitante existente o uno nuevo. */
public final class FormularioController {
    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo, txtSolCodigo, txtSolNombre, txtSolCorreo,
            txtVisitas, txtPlantas;
    @FXML private TextArea txtDescripcion;
    @FXML private ComboBox<String> cmbTipo, cmbAltura, cmbSistema, cmbSector, cmbEstado;
    @FXML private ComboBox<Solicitante> cmbSolicitante;
    @FXML private CheckBox chkNuevoSolicitante;
    @FXML private VBox boxPoda, boxRiego;

    private SolicitudRepository repo;
    private boolean edicion;
    private boolean guardado;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("PODA", "RIEGO"));
        cmbAltura.setItems(FXCollections.observableArrayList("BAJA", "ALTA"));
        cmbSistema.setItems(FXCollections.observableArrayList("Goteo", "Aspersión"));
        cmbSector.setItems(FXCollections.observableArrayList("Interior", "Exterior"));
        cmbEstado.setItems(FXCollections.observableArrayList(
                OrdenJardineria.PENDIENTE, OrdenJardineria.EN_PROCESO,
                OrdenJardineria.FINALIZADA));
        cmbEstado.setValue(OrdenJardineria.PENDIENTE);
        cmbEstado.setDisable(true); // Solo se modifica cuando se edita.
        cmbTipo.valueProperty().addListener((o, antes, tipo) -> mostrarCampos(tipo));
        cmbSolicitante.valueProperty().addListener((o, antes, elegido) -> {
            if (!chkNuevoSolicitante.isSelected()) mostrarSolicitante(elegido);
        });
        chkNuevoSolicitante.selectedProperty().addListener((o, antes, nuevo) -> {
            if (nuevo) {
                txtSolCodigo.clear();
                txtSolNombre.clear();
                txtSolCorreo.clear();
            } else {
                mostrarSolicitante(cmbSolicitante.getValue());
            }
            activarDatosSolicitante(nuevo);
        });
        activarDatosSolicitante(false);
    }

    public void setRepository(SolicitudRepository repo) {
        this.repo = Objects.requireNonNull(repo);
        try {
            List<Solicitante> lista = repo.listarSolicitantes();
            cmbSolicitante.setItems(FXCollections.observableArrayList(lista));
        } catch (RepositoryException e) {
            alerta(Alert.AlertType.ERROR, "No se pudieron cargar los solicitantes: " + e.getMessage());
        }
    }

    public void prepararNueva() {
        lblTitulo.setText("Nueva solicitud de jardinería");
        cmbEstado.setValue(OrdenJardineria.PENDIENTE);
        cmbEstado.setDisable(true);
        try { txtCodigo.setText(repo.siguienteCodigo()); }
        catch (RepositoryException e) { alerta(Alert.AlertType.ERROR, e.getMessage()); }
        if (cmbSolicitante.getItems().isEmpty()) {
            chkNuevoSolicitante.setSelected(true);
        }
    }

    public void setSolicitud(OrdenJardineria actual) {
        edicion = true;
        lblTitulo.setText("Editar solicitud " + actual.getCodigo());
        txtCodigo.setText(actual.getCodigo());
        txtCodigo.setDisable(true);             // Código inmutable.
        cmbTipo.setValue(actual.getTipo());
        cmbTipo.setDisable(true);               // No se cambia Poda por Riego.
        cmbEstado.setDisable(false);
        cmbEstado.setValue(actual.getEstado());

        Solicitante elegido = cmbSolicitante.getItems().stream()
                .filter(s -> s.getCodigo().equals(actual.getSolicitante().getCodigo()))
                .findFirst().orElse(null);
        if (elegido == null) {
            elegido = actual.getSolicitante();
            cmbSolicitante.getItems().add(elegido);
        }
        cmbSolicitante.setValue(elegido);
        mostrarSolicitante(elegido);
        txtDescripcion.setText(actual.getDescripcion());
        txtVisitas.setText(String.valueOf(actual.getVisitas()));
        if (actual instanceof Poda poda) {
            txtPlantas.setText(String.valueOf(poda.getPlantas()));
            cmbAltura.setValue(poda.getAltura());
        } else if (actual instanceof Riego riego) {
            cmbSistema.setValue(riego.getSistema());
            cmbSector.setValue(riego.getSector());
        }
    }

    public boolean isGuardado() { return guardado; }

    @FXML
    private void onGuardar() {
        try {
            if (repo == null) throw new IllegalArgumentException("Repository no inicializado.");
            String codigo = txtCodigo.getText().strip();
            String tipo = cmbTipo.getValue();
            if (tipo == null) throw new IllegalArgumentException("Selecciona Poda o Riego.");
            boolean solNuevo = chkNuevoSolicitante.isSelected();
            Solicitante sol;
            if (solNuevo) {
                sol = new Solicitante(txtSolCodigo.getText().strip(),
                        txtSolNombre.getText().strip(), txtSolCorreo.getText().strip());
            } else {
                sol = cmbSolicitante.getValue();
                if (sol == null) throw new IllegalArgumentException(
                        "Selecciona un solicitante o marca 'Registrar solicitante nuevo'.");
            }
            int visitas = entero(txtVisitas.getText(), "visitas");
            OrdenJardineria orden;
            if ("PODA".equals(tipo)) {
                int plantas = entero(txtPlantas.getText(), "plantas");
                orden = new Poda(codigo, sol, txtDescripcion.getText(),
                        visitas, plantas, cmbAltura.getValue());
            } else {
                orden = new Riego(codigo, sol, txtDescripcion.getText(),
                        visitas, cmbSistema.getValue(), cmbSector.getValue());
            }
            orden.setEstado(edicion ? cmbEstado.getValue() : OrdenJardineria.PENDIENTE);
            if (edicion) repo.actualizar(orden, solNuevo);
            else repo.insertar(orden, solNuevo);
            guardado = true;
            cerrar();
        } catch (ReglaNegocioException | IllegalArgumentException e) {
            alerta(Alert.AlertType.WARNING, e.getMessage());
        } catch (RepositoryException e) {
            alerta(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML private void onCancelar() { cerrar(); }

    private int entero(String texto, String campo) {
        try { return Integer.parseInt(texto.strip()); }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingresa un número entero válido para " + campo + ".");
        }
    }

    private void mostrarCampos(String tipo) {
        boolean poda = "PODA".equals(tipo), riego = "RIEGO".equals(tipo);
        boxPoda.setVisible(poda); boxPoda.setManaged(poda);
        boxRiego.setVisible(riego); boxRiego.setManaged(riego);
        if (boxPoda.getScene() != null && boxPoda.getScene().getWindow() != null) {
            if (boxPoda.getScene().getWindow() instanceof Stage stage) stage.sizeToScene();
        }
    }

    private void activarDatosSolicitante(boolean nuevo) {
        cmbSolicitante.setDisable(nuevo);
        txtSolCodigo.setEditable(nuevo);
        txtSolNombre.setEditable(nuevo);
        txtSolCorreo.setEditable(nuevo);
    }

    private void mostrarSolicitante(Solicitante sol) {
        txtSolCodigo.setText(sol == null ? "" : sol.getCodigo());
        txtSolNombre.setText(sol == null ? "" : sol.getNombre());
        txtSolCorreo.setText(sol == null ? "" : sol.getCorreo());
    }

    private void cerrar() { ((Stage) txtCodigo.getScene().getWindow()).close(); }
    private void alerta(Alert.AlertType tipo, String msg) {
        new Alert(tipo, msg).showAndWait();
    }
}

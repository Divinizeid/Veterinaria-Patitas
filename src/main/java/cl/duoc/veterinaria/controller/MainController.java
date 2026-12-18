package cl.duoc.veterinaria.controller;

import cl.duoc.veterinaria.App;
import cl.duoc.veterinaria.dao.AtencionDAOImpl;
import cl.duoc.veterinaria.dao.MascotaDAOImpl;
import cl.duoc.veterinaria.dao.PersistenciaException;
import cl.duoc.veterinaria.model.Atencion;
import cl.duoc.veterinaria.model.Cirugia;
import cl.duoc.veterinaria.model.ConSeguimiento;
import cl.duoc.veterinaria.model.Consulta;
import cl.duoc.veterinaria.model.Vacunacion;
import cl.duoc.veterinaria.repository.AtencionRepository;
import cl.duoc.veterinaria.repository.MascotaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    private final AtencionRepository atencionRepository = new AtencionRepository(new AtencionDAOImpl());
    private final MascotaRepository mascotaRepository = new MascotaRepository(new MascotaDAOImpl());

    private final ObservableList<Atencion> datos = FXCollections.observableArrayList();

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;

    @FXML private TableView<Atencion> tabla;
    @FXML private TableColumn<Atencion, String> colCodigo;
    @FXML private TableColumn<Atencion, String> colTipo;
    @FXML private TableColumn<Atencion, String> colMascota;
    @FXML private TableColumn<Atencion, String> colFecha;
    @FXML private TableColumn<Atencion, String> colEstado;
    @FXML private TableColumn<Atencion, String> colCosto;
    @FXML private TableColumn<Atencion, String> colProximoControl;

    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAvanzar;

    @FXML private Label lblIndicadores;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        cbFiltroTipo.setItems(FXCollections.observableArrayList(
                AtencionRepository.TODOS, Consulta.TIPO, Vacunacion.TIPO, Cirugia.TIPO));
        cbFiltroTipo.setValue(AtencionRepository.TODOS);
        cbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> cargarDatos());

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colMascota.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMascota().getNombre() + " (" + c.getValue().getMascota().getNombreTutor() + ")"));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaTexto()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));

        colCosto.setCellValueFactory(c -> new SimpleStringProperty(Atencion.pesos(c.getValue().calcularCosto())));
        colProximoControl.setCellValueFactory(c -> new SimpleStringProperty(textoProximoControl(c.getValue())));
        tabla.setItems(datos);
        tabla.setPlaceholder(new Label("No hay atenciones para mostrar."));

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) ->
                actualizarBotones());

        actualizarBotones();
        cargarDatos();
    }


    @FXML
    private void onNuevaAtencion() {
        Atencion guardada = abrirFormularioAtencion(null);
        if (guardada != null) {
            cargarDatos();
            lblMensaje.setText("Atención " + guardada.getCodigo() + " registrada para "
                    + guardada.getMascota().getNombre() + " en estado " + guardada.getEstado() + ".");
        }
    }

    @FXML
    private void onEditar() {
        Atencion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            avisar("Editar", "Seleccione una atención de la tabla para editar.");
            return;
        }
        if (seleccionada.estaPagada()) {
            avisar("Editar", "La atención " + seleccionada.getCodigo()
                    + " está Pagada: queda como historial y no se puede editar.");
            return;
        }
        Atencion guardada = abrirFormularioAtencion(seleccionada);
        if (guardada != null) {
            cargarDatos();
            lblMensaje.setText("Atención " + guardada.getCodigo() + " actualizada.");
        }
    }

    @FXML
    private void onEliminar() {
        Atencion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            avisar("Eliminar", "Seleccione una atención de la tabla para eliminar.");
            return;
        }
        if (!confirmar("Eliminar atención", "¿Eliminar la atención " + seleccionada.getCodigo()
                + " de " + seleccionada.getMascota().getNombre() + "?")) {
            return;
        }
        try {
            if (atencionRepository.eliminar(seleccionada)) {
                cargarDatos();
                lblMensaje.setText("Atención " + seleccionada.getCodigo() + " eliminada.");
            } else {
                cargarDatos();
                lblMensaje.setText("La atención " + seleccionada.getCodigo() + " ya no existe.");
            }
        } catch (IllegalStateException e) {
            avisar("Eliminar", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErrorBD("Eliminar", e);
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Atencion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            avisar("Avanzar estado", "Seleccione una atención de la tabla.");
            return;
        }
        if (seleccionada.estaPagada()) {
            avisar("Avanzar estado", "La atención " + seleccionada.getCodigo()
                    + " ya está Pagada: es el estado final.");
            return;
        }
        String actual = seleccionada.getEstado();
        String siguiente = seleccionada.siguienteEstado();
        if (!confirmar("Avanzar estado", "¿Avanzar la atención " + seleccionada.getCodigo()
                + " de " + actual + " a " + siguiente + "?")) {
            return;
        }
        String mensaje = null;
        try {
            if (atencionRepository.avanzarEstado(seleccionada)) {
                mensaje = "Atención " + seleccionada.getCodigo() + " ahora está " + siguiente + ".";
            } else {
                mensaje = "La atención " + seleccionada.getCodigo() + " ya no existe.";
            }
        } catch (IllegalStateException e) {
            avisar("Avanzar estado", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErrorBD("Avanzar estado", e);
        }
        cargarDatos();
        if (mensaje != null) {
            lblMensaje.setText(mensaje);
        }
    }

    @FXML
    private void onBuscar() {
        cargarDatos();
    }

    private void cargarDatos() {
        try {
            datos.setAll(atencionRepository.buscar(txtBuscar.getText(), cbFiltroTipo.getValue()));
            lblMensaje.setText("Datos cargados desde la base de datos.");
        } catch (PersistenciaException e) {
            datos.clear();
            lblMensaje.setText("Error al leer la información: " + e.getMessage()
                    + " Revise que MySQL esté encendido y que exista la base veterinaria_patitas.");
        }
        actualizarIndicadores();
        actualizarBotones();
    }

    private void actualizarIndicadores() {
        double total = 0;
        for (Atencion atencion : datos) {
            total += atencion.calcularCosto();
        }
        lblIndicadores.setText("Atenciones en la tabla: " + datos.size()
                + "    |    Suma de costos: " + Atencion.pesos(total));
    }

    private void actualizarBotones() {
        Atencion seleccionada = tabla.getSelectionModel().getSelectedItem();
        boolean sinSeleccion = seleccionada == null;
        boolean cerrada = !sinSeleccion && seleccionada.estaPagada();
        btnEditar.setDisable(sinSeleccion || cerrada);
        btnEliminar.setDisable(sinSeleccion || cerrada);
        btnAvanzar.setDisable(sinSeleccion || cerrada);
    }

    private String textoProximoControl(Atencion atencion) {
        if (atencion instanceof ConSeguimiento seguimiento) {
            return seguimiento.calcularProximoControl();
        }
        return "—";
    }

    private Atencion abrirFormularioAtencion(Atencion atencion) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/atencion-form.fxml"));
            Parent root = loader.load();
            Stage ventana = new Stage();
            ventana.setTitle(atencion == null ? "Nueva atención" : "Editar atención " + atencion.getCodigo());
            ventana.setScene(new Scene(root));

            AtencionFormController formulario = loader.getController();
            formulario.inicializar(atencionRepository, mascotaRepository, atencion, ventana);

            ventana.showAndWait();

            return formulario.getAtencionGuardada();
        } catch (IOException e) {
            avisar("Formulario", "No se pudo abrir el formulario de atención: " + e.getMessage());
            return null;
        }
    }

    private boolean confirmar(String titulo, String mensaje) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setTitle(titulo);
        confirmacion.setHeaderText(null);
        return confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void avisar(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, mensaje);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private void mostrarErrorBD(String titulo, PersistenciaException e) {
        String detalle = e.getCause() == null ? "" : "\n\nDetalle: " + e.getCause().getMessage();
        Alert alerta = new Alert(Alert.AlertType.ERROR, e.getMessage() + detalle);
        alerta.setTitle(titulo);
        alerta.setHeaderText("Error de base de datos");
        alerta.showAndWait();
    }
}

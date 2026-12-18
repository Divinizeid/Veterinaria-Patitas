package cl.duoc.veterinaria.controller;

import cl.duoc.veterinaria.dao.PersistenciaException;
import cl.duoc.veterinaria.model.Mascota;
import cl.duoc.veterinaria.repository.MascotaRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;


public class MascotaFormController {

    private MascotaRepository mascotaRepository;

    private Stage ventana;

    private Mascota mascotaGuardada;

    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cbEspecie;
    @FXML private TextField txtEdad;
    @FXML private TextField txtTutor;
    @FXML private TextField txtTelefono;

    @FXML
    private void initialize() {
        cbEspecie.setItems(FXCollections.observableArrayList(Mascota.PERRO, Mascota.GATO, Mascota.OTRO));
    }


    public void inicializar(MascotaRepository mascotaRepository, Stage ventana) {
        this.mascotaRepository = mascotaRepository;
        this.ventana = ventana;
    }


    public Mascota getMascotaGuardada() {
        return mascotaGuardada;
    }

    @FXML
    private void onGuardar() {
        try {
            int edad = leerEntero(txtEdad.getText(), "Edad inválida: ingrese un número entero entre 0 y 30 años.");
            Mascota mascota = new Mascota(txtNombre.getText(), cbEspecie.getValue(), edad,
                    txtTutor.getText(), txtTelefono.getText());
            mascotaRepository.registrar(mascota);
            mascotaGuardada = mascota;
            ventana.close();
        } catch (IllegalArgumentException e) {
            avisar(e.getMessage());
        } catch (PersistenciaException e) {
            String detalle = e.getCause() == null ? "" : "\n\nDetalle: " + e.getCause().getMessage();
            Alert alerta = new Alert(Alert.AlertType.ERROR, e.getMessage() + detalle);
            alerta.setTitle("Guardar mascota");
            alerta.setHeaderText("Error de base de datos");
            alerta.showAndWait();
        }
    }

    @FXML
    private void onCancelar() {
        mascotaGuardada = null;
        ventana.close();
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void avisar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, mensaje);
        alerta.setTitle("Datos de la mascota");
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}

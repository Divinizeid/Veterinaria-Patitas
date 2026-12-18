package cl.duoc.veterinaria.controller;

import cl.duoc.veterinaria.App;
import cl.duoc.veterinaria.dao.PersistenciaException;
import cl.duoc.veterinaria.model.Atencion;
import cl.duoc.veterinaria.model.Cirugia;
import cl.duoc.veterinaria.model.Consulta;
import cl.duoc.veterinaria.model.Mascota;
import cl.duoc.veterinaria.model.Vacunacion;
import cl.duoc.veterinaria.repository.AtencionRepository;
import cl.duoc.veterinaria.repository.MascotaRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class AtencionFormController {

    private AtencionRepository atencionRepository;
    private MascotaRepository mascotaRepository;

    private Stage ventana;


    private Atencion atencionEnEdicion;

    private Atencion atencionGuardada;

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private Label lblFormatoCodigo;
    @FXML private TextField txtDia;
    @FXML private TextField txtMes;
    @FXML private TextField txtAnio;
    @FXML private TextField txtVeterinario;
    @FXML private ComboBox<Mascota> cbMascota;
    @FXML private TextField txtObservacion;
    @FXML private Label lblEstado;

    @FXML private ComboBox<String> cbMotivo;
    @FXML private TextField txtDuracion;

    @FXML private ComboBox<String> cbVacuna;
    @FXML private TextField txtDosis;

    @FXML private ComboBox<String> cbTipoCirugia;
    @FXML private TextField txtPeso;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Consulta.TIPO, Vacunacion.TIPO, Cirugia.TIPO));
        cbMotivo.setItems(FXCollections.observableArrayList(
                Consulta.GENERAL, Consulta.CONTROL, Consulta.URGENCIA));
        cbVacuna.setItems(FXCollections.observableArrayList(
                Vacunacion.ANTIRRABICA, Vacunacion.OCTUPLE, Vacunacion.TRIPLE_FELINA));
        cbTipoCirugia.setItems(FXCollections.observableArrayList(
                Cirugia.ESTERILIZACION, Cirugia.EXTRACCION_DENTAL, Cirugia.SUTURA));

        cbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCamposPorTipo());
        actualizarCamposPorTipo();
    }

    public void inicializar(AtencionRepository atencionRepository, MascotaRepository mascotaRepository,
                            Atencion atencion, Stage ventana) {
        this.atencionRepository = atencionRepository;
        this.mascotaRepository = mascotaRepository;
        this.atencionEnEdicion = atencion;
        this.ventana = ventana;
        cargarMascotas();

        if (atencion == null) {
            lblEstado.setText(Atencion.AGENDADA + " (estado inicial)");
            return;
        }


        cbTipo.setValue(atencion.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(atencion.getCodigo());
        txtCodigo.setDisable(true);
        txtDia.setText(String.valueOf(atencion.getDia()));
        txtMes.setText(String.valueOf(atencion.getMes()));
        txtAnio.setText(String.valueOf(atencion.getAnio()));
        txtVeterinario.setText(atencion.getVeterinario());
        seleccionarMascota(atencion.getMascota().getId());
        txtObservacion.setText(atencion.getObservacion());
        lblEstado.setText(atencion.getEstado());

        if (atencion instanceof Consulta consulta) {
            cbMotivo.setValue(consulta.getMotivo());
            txtDuracion.setText(String.valueOf(consulta.getDuracionMinutos()));
        } else if (atencion instanceof Vacunacion vacunacion) {
            cbVacuna.setValue(vacunacion.getVacuna());
            txtDosis.setText(String.valueOf(vacunacion.getNumeroDosis()));
        } else if (atencion instanceof Cirugia cirugia) {
            cbTipoCirugia.setValue(cirugia.getTipoCirugia());
            txtPeso.setText(String.valueOf(cirugia.getPesoKg()).replace('.', ','));
        }
    }

    public Atencion getAtencionGuardada() {
        return atencionGuardada;
    }


    @FXML
    private void onGuardar() {
        try {
            Atencion atencion = crearAtencionDesdeFormulario();
            validarFechaNoAnterior(atencion);
            if (atencionEnEdicion == null) {
                atencionRepository.registrar(atencion);
            } else if (!atencionRepository.actualizar(atencion)) {
                avisar("La atención " + atencion.getCodigo() + " ya no existe en la base de datos.");
                return;
            }
            atencionGuardada = atencion;
            ventana.close();
        } catch (IllegalArgumentException e) {
            avisar(e.getMessage());
        } catch (IllegalStateException e) {
            avisar(e.getMessage());
        } catch (PersistenciaException e) {
            String detalle = e.getCause() == null ? "" : "\n\nDetalle: " + e.getCause().getMessage();
            Alert alerta = new Alert(Alert.AlertType.ERROR, e.getMessage() + detalle);
            alerta.setTitle("Guardar atención");
            alerta.setHeaderText("Error de base de datos");
            alerta.showAndWait();
        }
    }

    @FXML
    private void onCancelar() {
        atencionGuardada = null;
        ventana.close();
    }

    @FXML
    private void onNuevaMascota() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/mascota-form.fxml"));
            Parent root = loader.load();
            Stage ventanaMascota = new Stage();
            ventanaMascota.setTitle("Nueva mascota");
            ventanaMascota.setScene(new Scene(root));

            MascotaFormController formulario = loader.getController();
            formulario.inicializar(mascotaRepository, ventanaMascota);
            ventanaMascota.showAndWait();

            Mascota nueva = formulario.getMascotaGuardada();
            if (nueva != null) {
                cargarMascotas();
                seleccionarMascota(nueva.getId());
            }
        } catch (IOException e) {
            avisar("No se pudo abrir el formulario de mascota: " + e.getMessage());
        }
    }


    private Atencion crearAtencionDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo inválido: seleccione Consulta, Vacunación o Cirugía.");
        }
        String codigo = txtCodigo.getText();
        int dia = leerEntero(txtDia.getText(), "Fecha inválida: el día debe ser un número (ej: 15).");
        int mes = leerEntero(txtMes.getText(), "Fecha inválida: el mes debe ser un número del 1 al 12.");
        int anio = leerEntero(txtAnio.getText(), "Fecha inválida: el año debe ser un número de 4 dígitos (ej: 2026).");
        String veterinario = txtVeterinario.getText();
        Mascota mascota = cbMascota.getValue();
        String observacion = txtObservacion.getText();

        if (Consulta.TIPO.equals(tipo)) {
            int duracion = leerEntero(txtDuracion.getText(),
                    "Duración inválida: ingrese un número entero entre 15 y 60 minutos.");
            if (atencionEnEdicion == null) {
                return new Consulta(codigo, dia, mes, anio, veterinario, mascota, observacion,
                        cbMotivo.getValue(), duracion);
            }
            return new Consulta(codigo, dia, mes, anio, veterinario, mascota, observacion,
                    atencionEnEdicion.getEstado(), cbMotivo.getValue(), duracion);
        }

        if (Vacunacion.TIPO.equals(tipo)) {
            int dosis = leerEntero(txtDosis.getText(), "Dosis inválida: ingrese 1, 2 o 3 (dosis del esquema).");
            if (atencionEnEdicion == null) {
                return new Vacunacion(codigo, dia, mes, anio, veterinario, mascota, observacion,
                        cbVacuna.getValue(), dosis);
            }
            return new Vacunacion(codigo, dia, mes, anio, veterinario, mascota, observacion,
                    atencionEnEdicion.getEstado(), cbVacuna.getValue(), dosis);
        }

        double peso = leerDecimal(txtPeso.getText(), "Peso inválido: ingrese un valor entre 0,5 y 80 kg.");
        if (atencionEnEdicion == null) {
            return new Cirugia(codigo, dia, mes, anio, veterinario, mascota, observacion,
                    cbTipoCirugia.getValue(), peso);
        }
        return new Cirugia(codigo, dia, mes, anio, veterinario, mascota, observacion,
                atencionEnEdicion.getEstado(), cbTipoCirugia.getValue(), peso);
    }

    private void validarFechaNoAnterior(Atencion atencion) throws PersistenciaException {
        boolean esFechaOriginal = atencionEnEdicion != null
                && atencion.getFechaTexto().equals(atencionEnEdicion.getFechaTexto());
        if (!esFechaOriginal
                && atencionRepository.esFechaAnteriorAHoy(atencion.getDia(), atencion.getMes(), atencion.getAnio())) {
            throw new IllegalArgumentException("Fecha inválida: " + atencion.getFechaTexto()
                    + " es anterior a hoy. Ingrese la fecha de hoy o una posterior.");
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esConsulta = Consulta.TIPO.equals(cbTipo.getValue());
        boolean esVacunacion = Vacunacion.TIPO.equals(cbTipo.getValue());
        boolean esCirugia = Cirugia.TIPO.equals(cbTipo.getValue());

        cbMotivo.setDisable(!esConsulta);
        txtDuracion.setDisable(!esConsulta);
        cbVacuna.setDisable(!esVacunacion);
        txtDosis.setDisable(!esVacunacion);
        cbTipoCirugia.setDisable(!esCirugia);
        txtPeso.setDisable(!esCirugia);

        if (!esConsulta) {
            cbMotivo.setValue(null);
            txtDuracion.clear();
        }
        if (!esVacunacion) {
            cbVacuna.setValue(null);
            txtDosis.clear();
        }
        if (!esCirugia) {
            cbTipoCirugia.setValue(null);
            txtPeso.clear();
        }

        if (esConsulta) {
            lblFormatoCodigo.setText("Formato: " + Consulta.PREFIJO + "-0000");
        } else if (esVacunacion) {
            lblFormatoCodigo.setText("Formato: " + Vacunacion.PREFIJO + "-0000");
        } else if (esCirugia) {
            lblFormatoCodigo.setText("Formato: " + Cirugia.PREFIJO + "-0000");
        } else {
            lblFormatoCodigo.setText("Elija primero el tipo");
        }
    }

    private void cargarMascotas() {
        try {
            cbMascota.setItems(FXCollections.observableArrayList(mascotaRepository.listar()));
        } catch (PersistenciaException e) {
            avisar("No se pudieron cargar las mascotas: " + e.getMessage());
        }
    }

    private void seleccionarMascota(int id) {
        for (Mascota mascota : cbMascota.getItems()) {
            if (mascota.getId() == id) {
                cbMascota.getSelectionModel().select(mascota);
                break;
            }
        }
    }

    private void avisar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, mensaje);
        alerta.setTitle("Datos de la atención");
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}

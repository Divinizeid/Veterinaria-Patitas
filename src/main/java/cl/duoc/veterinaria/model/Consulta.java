package cl.duoc.veterinaria.model;

public class Consulta extends Atencion implements ConSeguimiento {

    public static final String TIPO = "Consulta";
    public static final String PREFIJO = "CO";

    public static final String GENERAL = "General";
    public static final String CONTROL = "Control";
    public static final String URGENCIA = "Urgencia";

    public static final int DURACION_MINIMA = 15;
    public static final int DURACION_MAXIMA = 60;

    private static final double COSTO_GENERAL = 15000;
    private static final double COSTO_CONTROL = 10000;
    private static final double COSTO_URGENCIA = 25000;
    private static final int MINUTOS_INCLUIDOS = 30;
    private static final double COSTO_MINUTO_EXTRA = 300;

    private String motivo;
    private int duracionMinutos;

    public Consulta(String codigo, int dia, int mes, int anio, String veterinario, Mascota mascota, String observacion,
                    String motivo, int duracionMinutos) {
        super(codigo, dia, mes, anio, veterinario, mascota, observacion);
        setMotivo(motivo);
        setDuracionMinutos(duracionMinutos);
    }

    public Consulta(String codigo, int dia, int mes, int anio, String veterinario, Mascota mascota, String observacion,
                    String estado, String motivo, int duracionMinutos) {
        super(codigo, dia, mes, anio, veterinario, mascota, observacion, estado);
        setMotivo(motivo);
        setDuracionMinutos(duracionMinutos);
    }
    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        if (!GENERAL.equals(motivo) && !CONTROL.equals(motivo) && !URGENCIA.equals(motivo)){
            throw new IllegalArgumentException("Motivo inválido: seleccione General, Control o Urgencia.");
        }
        this.motivo = motivo;
    }
    public int getDuracionMinutos() {return duracionMinutos;}
    public void setDuracionMinutos(int duracionMinutos) {
        if(duracionMinutos <DURACION_MINIMA || duracionMinutos > DURACION_MAXIMA) {
            throw new IllegalArgumentException("Duracion inválida: ingrese un valor entre 15 y 60 minutos.");
        }
        this.duracionMinutos = duracionMinutos;
    }
    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getPrefijo() {
        return PREFIJO;
    }

    @Override
    public double calcularCosto() {
        double costo;
        if (URGENCIA.equals(motivo)) {
            costo = COSTO_URGENCIA;
        } else if (CONTROL.equals(motivo)) {
            costo = COSTO_CONTROL;
        } else {
            costo = COSTO_GENERAL;
        }
        if (duracionMinutos > MINUTOS_INCLUIDOS) {
            costo += (duracionMinutos - MINUTOS_INCLUIDOS) * COSTO_MINUTO_EXTRA;
        }
        return costo;
    }

    @Override
    public String calcularProximoControl() {
        if (URGENCIA.equals(motivo)) {
            return sumarDias(3);
        }
        return sumarDias(15);
    }
}

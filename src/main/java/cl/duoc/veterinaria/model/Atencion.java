package cl.duoc.veterinaria.model;

import java.util.Locale;

public abstract class Atencion {
    public static final String AGENDADA = "Agendada";
    public static final String EN_ATENCION = "En atención";
    public static final String ATENDIDA = "Atendida";
    public static final String PAGADA = "Pagada";

    public static final int ANIO_MINIMO = 2020;
    public static final int ANIO_MAXIMO = 2099;

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final String codigo;
    private int dia;
    private int mes;
    private int anio;
    private String veterinario;
    private Mascota mascota;
    private String estado;
    private String observacion;

    public Atencion(String codigo, int dia, int mes, int anio,
                    String veterinario, Mascota mascota, String observacion) {
        this.codigo = validarCodigo(codigo);
        setFecha(dia, mes, anio);
        setVeterinario(veterinario);
        setMascota(mascota);
        setObservacion(observacion);
        this.estado = AGENDADA;
    }

    public Atencion(String codigo, int dia, int mes, int anio, String veterinario,
                    Mascota mascota, String observacion, String estado) {
        this.codigo = validarCodigo(codigo);
        setFecha(dia, mes, anio);
        setVeterinario(veterinario);
        setMascota(mascota);
        setObservacion(observacion);
        if (!AGENDADA.equals(estado) && !EN_ATENCION.equals(estado)
                && !ATENDIDA.equals(estado) && !PAGADA.equals(estado)) {
            throw new IllegalArgumentException("Estado invalido: " + estado);
        }
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public int getDia() {
        return dia;
    }

    public int getMes() {
        return mes;
    }

    public int getAnio() {
        return anio;
    }

    public void setFecha(int dia, int mes, int anio) {
        if (anio < ANIO_MINIMO || anio > ANIO_MAXIMO) {
            throw new IllegalArgumentException("Fecha invalida: el año debe estar entre" + ANIO_MINIMO + "y" + ANIO_MAXIMO + ".");
        }
        if (mes < 1 || mes > 12) {
            throw new IllegalArgumentException("Fecha invalida: el mes debe estar entre 1 y 12.");
        }
        if (dia < 1 || dia > diasDelMes(mes, anio)) {
            throw new IllegalArgumentException(("Fecha invalida: el dia debe estar entre 1 y "
                    + diasDelMes(mes, anio) + "para el mes" + mes + "."));
        }
        this.dia = dia;
        this.mes = mes;
        this.anio = anio;
    }

    public String getFechaTexto() {
        return formatearFecha(dia, mes, anio);
    }

    public String getVeterinario() {
        return veterinario;
    }

    public void setVeterinario(String veterinario) {
        if (veterinario == null || veterinario.isBlank() || veterinario.trim().length() > 60) {
            throw new IllegalArgumentException("Veterinario inválido: ingrese el nombre (1 a 60 caracteres).");
        }
        this.veterinario = veterinario.trim();
    }

    public Mascota getMascota() {
        return mascota;
    }

    public void setMascota(Mascota mascota) {
        if (mascota == null) {
            throw new IllegalArgumentException("Mascota invalida: seleccione una mascota o registre una nueva.");
        }
        this.mascota = mascota;
    }

    public String getEstado() {
        return estado;
    }

    public boolean estaPagada() {
        return PAGADA.equals(estado);
    }

    public String siguienteEstado() {
        if (AGENDADA.contentEquals(estado)) {
            return EN_ATENCION;
        } else if (EN_ATENCION.equals(estado)) {
            return ATENDIDA;
        } else if (ATENDIDA.equals(estado)) {
            return PAGADA;
        }
        throw new IllegalArgumentException("La atencion " + codigo + "ya está pagada: no puede avanzar a otro estado.");
    }

    public void avanzarEstado() {
        estado = siguienteEstado();
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        String texto = observacion == null ? "" : observacion.trim();
        if (texto.length() > 200) {
            throw new IllegalArgumentException("Observacion invalida: escriba como máximo 200 caracteres.");
        }
        this.observacion = texto;
    }
    public abstract String getTipo();

    public abstract String getPrefijo();

    public abstract double calcularCosto();

    protected String sumarDias(int dias) {
        int d = dia;
        int m = mes;
        int a = anio;
        for (int i = 0; i < dias; i++){
            d++;
            if (d > diasDelMes(m, a)){
                d = 1;
                m++;
                if (m >12){
                    m = 1;
                    a++;
                }
            }
        }
        return formatearFecha (d, m , a );
    }
    public static int diasDelMes(int mes, int anio) {
        if (mes == 2) {
            boolean bisiesto = (anio %4 == 0 && anio % 100 !=0) || anio % 400 == 0;
            return bisiesto ? 29: 28;
        }
        if (mes == 4 || mes == 6 || mes == 9 || mes ==11){
            return 30;
        }
        return 31;
    }
    private static String formatearFecha (int dia, int mes, int anio) {
        return Mascota.completarConCeros(dia, 2) + "-" + Mascota.completarConCeros(mes, 2) + "-" + anio;
    }
    private String validarCodigo(String codigo) {
        String mensaje = "Código inválido: para " + getTipo() + " use el formato " + getPrefijo()
                + "-0000 (prefijo, guion y 4 dígitos), ej. " + getPrefijo() + "-1001.";
        if (codigo == null || codigo.trim().length() != 7) {
            throw new IllegalArgumentException(mensaje);
        }
        String texto = codigo.trim().toUpperCase(Locale.ROOT);
        String digitos = texto.replace(getPrefijo() + "-", "");
        int numero;
        try {
            numero = Integer.parseInt(digitos);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensaje);
        }
        String esperado = getPrefijo() + "-" + Mascota.completarConCeros(numero, 4);
        if (numero < 1 || numero > 9999 || !esperado.equals(texto)) {
            throw new IllegalArgumentException(mensaje);
        }
        return texto;
    }
    public static String pesos(double monto) {return String.format(LOCALE_CL,"$%,.0f", monto);}

    @Override
    public String toString() {
        return codigo + " | " + getTipo() + " | " + mascota.getNombre() + " | " + estado + " | "
                + pesos(calcularCosto());
    }
}





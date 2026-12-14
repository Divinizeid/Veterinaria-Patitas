package cl.duoc.veterinaria.model;

import model.Atencion;
import model.ConSeguimiento;
import model.Mascota;

public class Vacunacion extends Atencion implements ConSeguimiento {
    public static final String TIPO = "Vacunación";
    public static final String PREFIJO = "VA";

    public static final String ANTIRRABICA = "Antirrábica";
    public static final String OCTUPLE = "Óctuple";
    public static final String TRIPLE_FELINA = "Triple felina";

    public static final int DOSIS_MINIMA = 1;
    public static final int DOSIS_MAXIMA = 3;

    private static final double COSTO_ANTIRRABICA = 12000;
    private static final double COSTO_OCTUPLE = 16000;
    private static final double COSTO_TRIPLE_FELINA = 14000;
    private static final double COSTO_APLICACION = 3000;

    private String vacuna;
    private int numeroDosis;
    public Vacunacion(String codigo, int dia, int mes, int anio, String veterinario, Mascota mascota, String observacion,
                      String vacuna, int numeroDosis) {
        super(codigo, dia, mes, anio, veterinario, mascota, observacion);
        setVacuna(vacuna);
        setNumeroDosis(numeroDosis);
    }
    public Vacunacion(String codigo, int dia, int mes, int anio, String veterinario, Mascota mascota, String observacion,
                      String estado, String vacuna, int numeroDosis) {
        super(codigo, dia, mes, anio, veterinario, mascota, observacion, estado);
        setVacuna(vacuna);
        setNumeroDosis(numeroDosis);
    }
    public String getVacuna() {
        return vacuna;
    }

    public void setVacuna(String vacuna) {
        if (!ANTIRRABICA.equals(vacuna) && !OCTUPLE.equals(vacuna) && !TRIPLE_FELINA.equals(vacuna)) {
            throw new IllegalArgumentException("Vacuna inválida: seleccione Antirrábica, Óctuple o Triple felina.");
        }
        this.vacuna = vacuna;
    }
    public int getNumeroDosis() {
        return numeroDosis;
    }

    public void setNumeroDosis(int numeroDosis) {
        if (numeroDosis < DOSIS_MINIMA || numeroDosis > DOSIS_MAXIMA) {
            throw new IllegalArgumentException("Dosis inválida: ingrese 1, 2 o 3 (dosis del esquema).");
        }
        this.numeroDosis = numeroDosis;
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
        double valorVacuna;
        if (ANTIRRABICA.equals(vacuna)) {
            valorVacuna = COSTO_ANTIRRABICA;
        } else if (OCTUPLE.equals(vacuna)) {
            valorVacuna = COSTO_OCTUPLE;
        } else {
            valorVacuna = COSTO_TRIPLE_FELINA;
        }
        return valorVacuna + COSTO_APLICACION;
    }

    @Override
    public String calcularProximoControl() {
        if (numeroDosis == DOSIS_MAXIMA) {
            return sumarDias(365);
        }
        return sumarDias(21);
    }
}



package cl.duoc.veterinaria.model;

public class Cirugia extends Atencion implements ConSeguimiento {

    public static final String TIPO = "Cirugía";
    public static final String PREFIJO = "CI";

    public static final String ESTERILIZACION = "Esterilización";
    public static final String EXTRACCION_DENTAL = "Extraccion dental";
    public static final String SUTURA = "Sutura de herida";

    public static final double PESO_MINIMO = 0.5;
    public static final double PESO_MAXIMO = 80.0;

    private static final double COSTO_ESTERILIZACION = 90000;
    private static final double COSTO_EXTRACCION_DENTAL = 60000;
    private static final double COSTO_SUTURA = 40000;
    private static final double COSTO_POR_KG = 1500;

    private String tipoCirugia;
    private double pesoKg;

    public Cirugia(String codigo, int dia, int mes, int anio, String veterinario, Mascota mascota, String observacion,
                   String tipoCirugia, double pesoKg) {
        super(codigo, dia, mes, anio, veterinario, mascota, observacion);
        setTipoCirugia(tipoCirugia);
        setPesoKg(pesoKg);
    }

    public Cirugia(String codigo, int dia, int mes, int anio, String veterinario, Mascota mascota, String observacion,
                   String estado, String tipoCirugia, double pesoKg) {
        super(codigo, dia, mes, anio, veterinario, mascota, observacion, estado);
        setTipoCirugia(tipoCirugia);
        setPesoKg(pesoKg);
    }

    public String getTipoCirugia() {
        return tipoCirugia;
    }

    public void setTipoCirugia(String tipoCirugia) {
        if (!ESTERILIZACION.equals(tipoCirugia) && !EXTRACCION_DENTAL.equals(tipoCirugia)
                && !SUTURA.equals(tipoCirugia)) {
            throw new IllegalArgumentException(
                    "Tipo de cirugía inválido seleccione Esterilización, Extracción dental o Sutura de herida.");
        }
        this.tipoCirugia = tipoCirugia;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if (pesoKg < PESO_MINIMO || pesoKg > PESO_MAXIMO) {
            throw new IllegalArgumentException("Peso inválido: ingrese un valor entre 0,5 y 80 kg.");
        }
        this.pesoKg = pesoKg;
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
        double base;
        if (ESTERILIZACION.equals(tipoCirugia)) {
            base = COSTO_ESTERILIZACION;
        } else if (EXTRACCION_DENTAL.equals(tipoCirugia)) {
            base = COSTO_EXTRACCION_DENTAL;
        } else {
            base = COSTO_SUTURA;
        }
        return base + pesoKg * COSTO_POR_KG;
    }

    @Override
    public String calcularProximoControl() {
        return sumarDias(10);
    }
}

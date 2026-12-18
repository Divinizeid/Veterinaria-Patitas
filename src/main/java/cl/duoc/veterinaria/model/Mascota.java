package cl.duoc.veterinaria.model;

public class Mascota {

    public static final String PERRO = "Perro";
    public static final String GATO = "Gato";
    public static final String OTRO = "Otro";

    public static final int EDAD_MINIMA = 0;
    public static final int EDAD_MAXIMA = 30;
    public static final String PREFIJO_TELEFONO = "+569";

    private int id;
    private String nombre;
    private String especie;
    private int edad;
    private String nombreTutor;
    private String telefonoTutor;

    public Mascota(String nombre, String especie, int edad, String nombreTutor, String telefonoTutor) {
        setNombre(nombre);
        setEspecie(especie);
        setEdad(edad);
        setNombreTutor(nombreTutor);
        setTelefonoTutor(telefonoTutor);
    }

    public Mascota(int id, String nombre, String especie, int edad, String nombreTutor, String telefonoTutor) {
        setId(id);
        setNombre(nombre);
        setEspecie(especie);
        setEdad(edad);
        setNombreTutor(nombreTutor);
        setTelefonoTutor(telefonoTutor);
    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador de la mascota no puede ser negativo.");
        }
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.trim().length() > 40) {
            throw new IllegalArgumentException("Nombre de la mascota inválido: ingrese entre 1 y 40 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        if (!PERRO.equals(especie) && !GATO.equals(especie) && !OTRO.equals(especie)) {
            throw new IllegalArgumentException("Especie inválida: seleccione Perro, Gato u Otro.");
        }
        this.especie = especie;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad < EDAD_MINIMA || edad > EDAD_MAXIMA) {
            throw new IllegalArgumentException("Edad inválida: ingrese un valor entre 0 y 30 años.");
        }
        this.edad = edad;
    }

    public String getNombreTutor() {
        return nombreTutor;
    }

    public void setNombreTutor(String nombreTutor) {
        if (nombreTutor == null || nombreTutor.isBlank() || nombreTutor.trim().length() > 60) {
            throw new IllegalArgumentException("Nombre del tutor inválido: ingrese entre 1 y 60 caracteres.");
        }
        this.nombreTutor = nombreTutor.trim();
    }

    public String getTelefonoTutor() {
        return telefonoTutor;
    }

    public void setTelefonoTutor(String telefonoTutor) {
        String mensaje = "Teléfono inválido: use el formato +569 seguido de 8 dígitos, ej. +56912345678.";
        if (telefonoTutor == null || telefonoTutor.trim().length() != 12) {
            throw new IllegalArgumentException(mensaje);
        }
        String telefono = telefonoTutor.trim();
        String digitos = telefono.replace(PREFIJO_TELEFONO, "");
        int numero;
        try {
            numero = Integer.parseInt(digitos);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensaje);
        }
        String esperado = PREFIJO_TELEFONO + completarConCeros(numero, 8);
        if (numero < 0 || !esperado.equals(telefono)) {
            throw new IllegalArgumentException(mensaje);
        }
        this.telefonoTutor = telefono;
    }

    public static String completarConCeros(int numero, int largo) {
        String texto = String.valueOf(numero);
        while (texto.length() < largo) {
            texto = "0" + texto;
        }
        return texto;
    }

    @Override
    public String toString() {
        return nombre + " – " + nombreTutor;
    }

}

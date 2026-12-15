package cl.duoc.veterinaria.dao;

import java.sql.SQLException;

public class PersistenciaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String message, SQLException e) {
        super(message);
    }

    public PersistenciaException(String mensaje, IllegalArgumentException causa){super(mensaje, causa);}
}

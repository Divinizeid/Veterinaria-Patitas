package cl.duoc.veterinaria.repository;

import cl.duoc.veterinaria.dao.AtencionDAO;
import cl.duoc.veterinaria.dao.PersistenciaException;
import cl.duoc.veterinaria.model.Atencion;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AtencionRepository {
    public static final int MAXIMO_ACTIVAS_POR_MASCOTA = 5;
    public static final String TODOS = "Todos";

    private final AtencionDAO dao;

    public AtencionRepository(AtencionDAO dao) {
        this.dao = Objects.requireNonNull(dao, "El DAO de atenciones es obligatorio");
    }

    public List<Atencion> listar() throws PersistenciaException {
        return dao.buscar("");
    }

    public List<Atencion> buscar(String texto) throws PersistenciaException {
        return dao.buscar(texto);
    }

    public List<Atencion> buscar(String texto, String tipo) throws PersistenciaException {
        List<Atencion> resultado = new ArrayList<>(dao.buscar(texto));
        if (tipo != null && !TODOS.equals(tipo)) {
            resultado.removeIf(a -> !a.getTipo().equals(tipo));
        }
        return resultado;
    }

    public boolean esFechaAnteriorAHoy(int dia, int mes, int anio) throws PersistenciaException {
        return dao.esFechaAteriorAHoy(dia, mes, anio);
    }

    public void registrar(Atencion atencion) throws PersistenciaException {
        Objects.requireNonNull(atencion, "La atención es obligatoria");
        if (dao.existeCodigo(atencion.getCodigo())) {
            throw new IllegalArgumentException("Código inválido: " + atencion.getCodigo()
                    + " ya está registrado. Ingrese otro número.");
        }
        validarLimitePorMascota(atencion);
        dao.insertar(atencion);
    }

    public boolean actualizar(Atencion atencion) throws PersistenciaException {
        Objects.requireNonNull(atencion, "La atención es obligatoria");
        if (atencion.estaPagada()) {
            throw new IllegalStateException("La atención " + atencion.getCodigo()
                    + " está Pagada: queda como historial y no se puede editar.");
        }
        validarLimitePorMascota(atencion);
        return dao.actualizar(atencion);
    }

    public boolean avanzarEstado(Atencion atencion) throws PersistenciaException {
        Objects.requireNonNull(atencion, "La atención es obligatoria");
        atencion.avanzarEstado();
        return dao.actualizar(atencion);
    }

    public boolean eliminar(Atencion atencion) throws PersistenciaException {
        Objects.requireNonNull(atencion, "La atención es obligatoria");
        if (atencion.estaPagada()) {
            throw new IllegalStateException("La atención " + atencion.getCodigo()
                    + " está Pagada: queda como historial y no se puede eliminar.");
        }
        return dao.eliminar(atencion.getCodigo());
    }

    private void validarLimitePorMascota(Atencion atencion) throws PersistenciaException {
        if (atencion.estaPagada()) {
            return;
        }
        int activas = dao.contarActivaPorMacota(atencion.getMascota().getId(), atencion.getCodigo());
        if (activas >= MAXIMO_ACTIVAS_POR_MASCOTA) {
            throw new IllegalArgumentException(atencion.getMascota().getNombre() + " ya tiene "
                    + activas + " atenciones pendientes (máximo " + MAXIMO_ACTIVAS_POR_MASCOTA
                    + "); registre el pago de alguna antes de agendar otra.");
        }
    }
}



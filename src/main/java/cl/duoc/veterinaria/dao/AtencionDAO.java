package cl.duoc.veterinaria.dao;

import cl.duoc.veterinaria.model.Atencion;

import java.util.List;

public interface AtencionDAO {

    List<Atencion> buscar(String texto) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    int contarActivaPorMacota(int mascotaId, String codigoExcluido) throws PersistenciaException;

    boolean esFechaAteriorAHoy(int dia, int mes, int anio) throws PersistenciaException;

    void insertar(Atencion atencion) throws PersistenciaException;

    boolean actualizar(Atencion atencion) throws PersistenciaException;

    boolean eliminar(String codigo) throws PersistenciaException;

}

package cl.duoc.veterinaria.dao;

import cl.duoc.veterinaria.model.Mascota;

import java.util.List;

public interface MascotaDAO {

    List<Mascota> obtenerTodas() throws PersistenciaException;

    void insertar(Mascota mascota) throws PersistenciaException;
}

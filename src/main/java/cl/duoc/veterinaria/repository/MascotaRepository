package cl.duoc.veterinaria.repository;

import cl.duoc.veterinaria.dao.MascotaDAO;
import cl.duoc.veterinaria.dao.PersistenciaException;
import cl.duoc.veterinaria.model.Mascota;

import java.util.List;
import java.util.Objects;

public class MascotaRepository {
    private final MascotaDAO dao;

    public MascotaRepository(MascotaDAO dao) {
        this.dao = Objects.requireNonNull(dao, "El DAO de mascotas es obligatorio");
    }

    public List<Mascota> listar() throws PersistenciaException {
        return dao.obtenerTodas();
    }

    public void registrar(Mascota mascota) throws PersistenciaException {
        Objects.requireNonNull(mascota, "La mascota es obligatoria");
        dao.insertar(mascota);
    }
}

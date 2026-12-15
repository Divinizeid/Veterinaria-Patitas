package cl.duoc.veterinaria.dao;

import cl.duoc.veterinaria.conexion.ConexionBD;
import cl.duoc.veterinaria.model.Mascota;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MascotaDAOImpl implements MascotaDAO{
    @Override
    public List<Mascota> obtenerTodas() throws PersistenciaException {
        String sql = """
                SELECT id, nombre, especie, edad, nombre_tutor, telefono_tutor
                FROM mascota
                ORDER BY nombre
                """;
        List<Mascota> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Mascota(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("especie"),
                        rs.getInt("edad"),
                        rs.getString("nombre_tutor"),
                        rs.getString("telefono_tutor")));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de mascotas.", e);
        }
    }

    @Override
    public void insertar(Mascota mascota) throws PersistenciaException {
        String sql = """
                INSERT INTO mascota (nombre, especie, edad, nombre_tutor, telefono_tutor)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, mascota.getNombre());
            ps.setString(2, mascota.getEspecie());
            ps.setInt(3, mascota.getEdad());
            ps.setString(4, mascota.getNombreTutor());
            ps.setString(5, mascota.getTelefonoTutor());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se insertó la fila de la mascota.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    mascota.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el id generado de la mascota.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la mascota.", e);
        }
    }
}

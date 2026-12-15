package cl.duoc.veterinaria.dao;

import cl.duoc.veterinaria.conexion.ConexionBD;
import cl.duoc.veterinaria.model.Atencion;
import cl.duoc.veterinaria.model.Cirugia;
import cl.duoc.veterinaria.model.Consulta;
import cl.duoc.veterinaria.model.Mascota;
import cl.duoc.veterinaria.model.Vacunacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AtencionDAOImpl implements AtencionDAO {

    private static final int TIPO_CONSULTA = 1;
    private static final int TIPO_VACUNACION = 2;
    private static final int TIPO_CIRUGIA = 3;

    @Override
    public List<Atencion> buscar(String texto) throws PersistenciaException {
        String sql = """
                SELECT a.codigo, a.id_tipo, DAY(a.fecha) AS dia, MONTH(a.fecha) AS mes, YEAR(a.fecha) AS anio,
                       a.veterinario, a.observacion, a.estado,
                       a.motivo, a.duracion_min, a.vacuna, a.numero_dosis, a.tipo_cirugia, a.peso_kg,
                       m.id AS mascota_id, m.nombre AS mascota_nombre, m.especie, m.edad,
                       m.nombre_tutor, m.telefono_tutor
                FROM atencion a
                JOIN mascota m ON m.id = a.mascota_id
                WHERE a.codigo LIKE ? OR m.nombre LIKE ? OR m.nombre_tutor LIKE ?
                ORDER BY a.fecha, a.codigo
                """;
        String patron = "%" + (texto == null ? "" : texto.trim()) + "%";
        List<Atencion> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);
            try(ResultSet rs = ps.executeQuery()) {
                while (rs.next()){
                    Mascota mascota = new Mascota(
                            rs.getInt("mascota_id"),
                            rs.getString("mascota_nombre"),
                            rs.getString("especie"),
                            rs.getInt("edad"),
                            rs.getString("nombre_tutor"),
                            rs.getString("telefono_tutor"));

                    String codigo = rs.getString("codigo");
                    int idTipo = rs.getInt("id_tipo");
                    int dia = rs.getInt("dia");
                    int mes = rs.getInt("mes");
                    int anio = rs.getInt("anio");
                    String veterinario = rs.getString("veterinario");
                    String observacion = rs.getString("observacion");
                    String estado = rs.getString("estado");

                    // La columna id_tipo decide qué subclase se construye.
                    Atencion atencion;
                    if (idTipo == TIPO_CONSULTA) {
                        atencion = new Consulta(codigo, dia, mes, anio, veterinario, mascota, observacion, estado,
                                rs.getString("motivo"),
                                rs.getInt("duracion_min"));
                    } else if (idTipo == TIPO_VACUNACION) {
                        atencion = new Vacunacion(codigo, dia, mes, anio, veterinario, mascota, observacion, estado,
                                rs.getString("vacuna"),
                                rs.getInt("numero_dosis"));
                    } else {
                        atencion = new Cirugia(codigo, dia, mes, anio, veterinario, mascota, observacion, estado,
                                rs.getString("tipo_cirugia"),
                                rs.getDouble("peso_kg"));
                    }
                    lista.add(atencion);
                }

            }
            return lista;
        } catch (SQLException e){
            throw new PersistenciaException("No fue posible obtener la lista de atenciones.", e);
        } catch (IllegalArgumentException e){
            throw new PersistenciaException("Hay una atencion guardada con datos inválidos: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM atencion WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible revisar si el código ya existe.", e);
        }
    }

    @Override
    public int contarActivaPorMacota(int mascotaId, String codigoExcluido) throws PersistenciaException {
        String sql = """
                SELECT COUNT(*)
                FROM atencion
                WHERE mascota_id = ? AND estado <> ? AND codigo <> ?
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mascotaId);
            ps.setString(2, Atencion.PAGADA);
            ps.setString(3, codigoExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible contar las atenciones de la mascota.", e);
        }
    }

    @Override
    public boolean esFechaAteriorAHoy(int dia, int mes, int anio) throws PersistenciaException {
        String sql = "SELECT DATE(?) < CURDATE()";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, textoFecha(dia, mes, anio));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible revisar la fecha.", e);
        }
    }

    @Override
    public void insertar(Atencion atencion) throws PersistenciaException {
        String sql = """
                INSERT INTO atencion (id_tipo, fecha, veterinario, mascota_id, observacion, estado,
                                      motivo, duracion_min, vacuna, numero_dosis, tipo_cirugia, peso_kg,
                                      codigo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarParametros(ps, atencion);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se insertó la fila de la atención.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la atención " + atencion.getCodigo() + ".", e);
        }
    }

    @Override
    public boolean actualizar(Atencion atencion) throws PersistenciaException {
        String sql = """
                UPDATE atencion
                SET id_tipo = ?, fecha = ?, veterinario = ?, mascota_id = ?, observacion = ?, estado = ?,
                    motivo = ?, duracion_min = ?, vacuna = ?, numero_dosis = ?, tipo_cirugia = ?, peso_kg = ?
                WHERE codigo = ?
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarParametros(ps, atencion);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la atención " + atencion.getCodigo() + ".", e);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM atencion WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la atención " + codigo + ".", e);
        }
    }
    private void asignarParametros(PreparedStatement ps, Atencion atencion) throws SQLException {
        ps.setString(2, textoFecha(atencion.getDia(), atencion.getMes(), atencion.getAnio()));
        ps.setString(3, atencion.getVeterinario());
        ps.setInt(4, atencion.getMascota().getId());
        if (atencion.getObservacion().isEmpty()) {
            ps.setNull(5, Types.VARCHAR);
        } else {
            ps.setString(5, atencion.getObservacion());
        }
        ps.setString(6, atencion.getEstado());

        if (atencion instanceof Consulta consulta) {
            ps.setInt(1, TIPO_CONSULTA);
            ps.setString(7, consulta.getMotivo());
            ps.setInt(8, consulta.getDuracionMinutos());
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.INTEGER);
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.DECIMAL);
        } else if (atencion instanceof Vacunacion vacunacion) {
            ps.setInt(1, TIPO_VACUNACION);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.INTEGER);
            ps.setString(9, vacunacion.getVacuna());
            ps.setInt(10, vacunacion.getNumeroDosis());
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.DECIMAL);
        } else if (atencion instanceof Cirugia cirugia) {
            ps.setInt(1, TIPO_CIRUGIA);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.INTEGER);
            ps.setString(11, cirugia.getTipoCirugia());
            ps.setDouble(12, cirugia.getPesoKg());
        } else {
            throw new SQLException("Tipo de atención no soportado.");
        }
        ps.setString(13, atencion.getCodigo());
    }
    private String textoFecha(int dia, int mes, int anio) {
        return anio + "-" + mes + "-" + dia;
    }
}

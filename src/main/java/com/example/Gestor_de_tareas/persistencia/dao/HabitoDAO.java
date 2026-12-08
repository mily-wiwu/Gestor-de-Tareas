package com.example.Gestor_de_tareas.persistencia.dao;

import com.example.Gestor_de_tareas.persistencia.ConexionSQLite;
import org.springframework.stereotype.Repository;
import com.example.Gestor_de_tareas.modelo.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

@Repository
public class HabitoDAO {
    public boolean guardar(Habito habito) {

        String sql = """
            INSERT INTO habito
            (nombre, fechaCreacion, activo, usuario_id)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, habito.getNombre());
            ps.setString(2, habito.getFechaCreacion().toString());
            ps.setBoolean(3, habito.isActivo());
            if (habito.getUsuario() != null) {
                ps.setString(4, habito.getUsuario().getId());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }

            int filas = ps.executeUpdate();

            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        habito.setId(rs.getInt(1));
                    }
                }
                return true;
            }

            return false;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar el hábito", e);
        }
    }

    public boolean actualizar(Habito habito) {

        String sql = """
            UPDATE habito
            SET nombre = ?,
                activo = ?
            WHERE id = ?
            """;

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, habito.getNombre());
            ps.setBoolean(2, habito.isActivo());
            ps.setInt(3, habito.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el hábito", e);
        }
    }

    private Habito mapear(ResultSet rs) throws SQLException {

        Usuario usuario = null;
        String usuarioId = rs.getString("usuario_id");

        if (usuarioId != null) {
            usuario = new Usuario(usuarioId, null);
        }

        return new Habito(
                rs.getInt("id"),
                rs.getString("nombre"),
                LocalDate.parse(rs.getString("fechaCreacion")),
                rs.getBoolean("activo"),
                usuario
        );
    }

    public boolean eliminar(int id) {

        String sql = "DELETE FROM habito WHERE id = ?";

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar el hábito", e);
        }
    }

    public List<Habito> listarPorUsuario(String usuarioId) {

        List<Habito> habitos = new ArrayList<>();

        String sql = """
                SELECT * FROM habito
                WHERE usuario_id = ?
                ORDER BY id
                """;

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuarioId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    habitos.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar los hábitos", e);
        }

        return habitos;
    }

    public Optional<Habito> buscarPorId(int id) {

        String sql = "SELECT * FROM habito WHERE id = ?";

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el hábito", e);
        }

        return Optional.empty();
    }

    public boolean desactivar(int id) {

        String sql = """
            UPDATE habito
            SET activo = 0
            WHERE id = ?
            """;

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al desactivar el hábito", e);
        }
    }

    public List<Habito> listarTodos() {

        List<Habito> habitos = new ArrayList<>();

        String sql = """
            SELECT * FROM habito
            ORDER BY id
            """;

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                habitos.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar los hábitos", e);
        }

        return habitos;
    }

    public boolean activar(int id) {
        String sql = "UPDATE habito SET activo = 1 WHERE id = ?";

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al activar el hábito", e);
        }
    }
}

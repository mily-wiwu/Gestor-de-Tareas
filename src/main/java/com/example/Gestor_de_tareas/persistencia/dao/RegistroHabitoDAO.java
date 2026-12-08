
package com.example.Gestor_de_tareas.persistencia.dao;

import com.example.Gestor_de_tareas.modelo.*;
import com.example.Gestor_de_tareas.persistencia.ConexionSQLite;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

@Repository
public class RegistroHabitoDAO {
    public boolean guardar(RegistroHabito registro) {

        String sql = """
                INSERT INTO registro_habito
                (habito_id, fecha, completado)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, registro.getHabito().getId());
            ps.setString(2, registro.getFecha().toString());
            ps.setBoolean(3, registro.isCompletado());

            int filas = ps.executeUpdate();

            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        registro.setId(rs.getInt(1));
                    }
                }
                return true;
            }

            return false;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar el registro del hábito", e);
        }
    }

    public boolean actualizar(RegistroHabito registro) {

        String sql = """
                UPDATE registro_habito
                SET completado = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, registro.isCompletado());
            ps.setInt(2, registro.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el registro del hábito", e);
        }
    }

    public void marcarHabito(int habitoId, LocalDate fecha, boolean completado) {

        String sql = """
                INSERT INTO registro_habito (habito_id, fecha, completado)
                VALUES (?, ?, ?)
                ON CONFLICT(habito_id, fecha)
                DO UPDATE SET completado = excluded.completado
                """;

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, habitoId);
            ps.setString(2, fecha.toString());
            ps.setBoolean(3, completado);

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al marcar el hábito", e);
        }
    }

    public Optional<RegistroHabito> buscarPorHabitoYFecha(
            int habitoId, LocalDate fecha) {

        String sql = """
                SELECT * FROM registro_habito
                WHERE habito_id = ? AND fecha = ?
                """;

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, habitoId);
            ps.setString(2, fecha.toString());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el registro del hábito", e);
        }

        return Optional.empty();
    }

    public List<RegistroHabito> listarPorHabito(int habitoId) {

        List<RegistroHabito> registros = new ArrayList<>();

        String sql = """
                SELECT * FROM registro_habito
                WHERE habito_id = ?
                ORDER BY fecha
                """;

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, habitoId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    registros.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar los registros del hábito", e);
        }

        return registros;
    }

    public List<RegistroHabito> listarPorSemana(
            int habitoId, LocalDate inicioSemana) {

        List<RegistroHabito> registros = new ArrayList<>();

        LocalDate finSemana = inicioSemana.plusDays(6);

        String sql = """
                SELECT * FROM registro_habito
                WHERE habito_id = ?
                AND fecha BETWEEN ? AND ?
                ORDER BY fecha
                """;

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, habitoId);
            ps.setString(2, inicioSemana.toString());
            ps.setString(3, finSemana.toString());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    registros.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar los registros semanales", e);
        }

        return registros;
    }

    public boolean eliminar(int id) {

        String sql = "DELETE FROM registro_habito WHERE id = ?";

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar el registro", e);
        }
    }

    private RegistroHabito mapear(ResultSet rs) throws SQLException {

        int habitoId = rs.getInt("habito_id");

        HabitoDAO habitoDAO = new HabitoDAO();

        Habito habito = habitoDAO.buscarPorId(habitoId)
                .orElseThrow(() ->
                        new RuntimeException("No se encontró el hábito asociado"));

        return new RegistroHabito(
                rs.getInt("id"),
                habito,
                LocalDate.parse(rs.getString("fecha")),
                rs.getBoolean("completado")
        );
    }
}
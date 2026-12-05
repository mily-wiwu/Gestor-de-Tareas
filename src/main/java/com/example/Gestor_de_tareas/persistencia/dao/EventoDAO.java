package com.example.Gestor_de_tareas.persistencia.dao;

import com.example.Gestor_de_tareas.excepciones.EventoNoEncontradoException;
import com.example.Gestor_de_tareas.modelo.Evento;
import com.example.Gestor_de_tareas.persistencia.ConexionSQLite;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.time.*;
import java.util.*;

@Repository
public class EventoDAO {
    public boolean guardar(Evento evento){
        if (evento == null || evento.getTitulo()==null || evento.getTitulo().isBlank() || evento.getFecha() == null){
            throw new IllegalArgumentException("Evento invalido");
        }

        String sql = """
                insert into evento(titulo, descripcion, fecha, hora) 
        values(?, ?, ?, ?)""";

        try(Connection conn = ConexionSQLite.conectar();
        PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, evento.getTitulo());
            ps.setString(2, evento.getDescripcion());
            ps.setString(3, evento.getFecha().toString());

            if (evento.getHora() == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, evento.getHora().toString());
            }

            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo guardar el evento", e);
        }
    }


    public List<Evento> listar() {
        List<Evento> lista = new ArrayList<>();
        String sql = "SELECT * FROM evento";

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                LocalDate fecha = LocalDate.parse(rs.getString("fecha"));

                String horaTexto = rs.getString("hora");
                LocalTime hora = horaTexto != null
                        ? LocalTime.parse(horaTexto)
                        : null;

                lista.add(new Evento(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("descripcion"),
                        fecha,
                        hora
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron listar los eventos", e);
        }

        return lista;
    }

    public void actualizar(Evento evento){
        if (evento == null ||
                evento.getTitulo() == null ||
                evento.getTitulo().isBlank() ||
                evento.getFecha() == null) {

            throw new IllegalArgumentException("Evento invalido");
        }

        String sql = """
                update evento
                set titulo = ?, descripcion = ?, fecha = ?, hora = ?
                where id = ?
                """;

        try (Connection conn = ConexionSQLite.conectar();
        PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, evento.getTitulo());
            ps.setString(2, evento.getDescripcion());
            ps.setString(3, evento.getFecha().toString());

            if (evento.getHora() == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, evento.getHora().toString());
            }

            ps.setInt(5, evento.getId());

            if (ps.executeUpdate() == 0) {
                throw new EventoNoEncontradoException("Evento no encontrado");
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo actualizar el evento", e);
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM evento WHERE id = ?";

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("No se pudo eliminar el evento", e);
        }
    }


    public Optional<Evento> buscarPorId(int id) {
        String sql = "SELECT * FROM evento WHERE id = ?";

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    LocalDate fecha = LocalDate.parse(rs.getString("fecha"));

                    String horaTexto = rs.getString("hora");
                    LocalTime hora = horaTexto != null
                            ? LocalTime.parse(horaTexto)
                            : null;

                    Evento evento = new Evento(
                            rs.getInt("id"),
                            rs.getString("titulo"),
                            rs.getString("descripcion"),
                            fecha,
                            hora
                    );

                    return Optional.of(evento);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("No se pudo buscar el evento", e);
        }

        return Optional.empty();
    }


}

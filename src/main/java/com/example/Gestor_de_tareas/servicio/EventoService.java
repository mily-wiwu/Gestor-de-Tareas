package com.example.Gestor_de_tareas.servicio;

import com.example.Gestor_de_tareas.excepciones.EventoNoEncontradoException;
import com.example.Gestor_de_tareas.modelo.Evento;
import com.example.Gestor_de_tareas.persistencia.dao.EventoDAO;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;
import java.util.List;

@Service
public class EventoService {
    private final EventoDAO eventoDAO;

    public EventoService(EventoDAO eventoDAO) {
        this.eventoDAO = eventoDAO;
    }

    public boolean agregarEvento(Evento evento) {
        return eventoDAO.guardar(evento);
    }

    public Evento buscarEvento(int id) {
        return eventoDAO.buscarPorId(id).orElseThrow(() ->
                new EventoNoEncontradoException("No existe el evento con ID " + id));
    }

    public List<Evento> listarEventos(){
        return eventoDAO.listar();
    }

    public boolean eliminarEvento(int id) {
        return eventoDAO.eliminar(id);
    }

    public void actualizarEvento(Evento evento) {
        eventoDAO.actualizar(evento);
    }

    public List<Evento> ordenarEventosPorHora(List<Evento> eventos) {
        eventos.sort(
                Comparator.comparing(
                        Evento::getHora,
                        Comparator.nullsLast(Comparator.naturalOrder())
                )
        );
        return eventos;
    }
}

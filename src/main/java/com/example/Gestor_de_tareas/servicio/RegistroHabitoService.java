package com.example.Gestor_de_tareas.servicio;

import com.example.Gestor_de_tareas.modelo.RegistroHabito;
import com.example.Gestor_de_tareas.persistencia.dao.RegistroHabitoDAO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class RegistroHabitoService {
    private final RegistroHabitoDAO registroHabitoDAO;

    public RegistroHabitoService(RegistroHabitoDAO registroHabitoDAO) {
        this.registroHabitoDAO = registroHabitoDAO;
    }

    public boolean guardarRegistro(RegistroHabito registroHabito) {
        return registroHabitoDAO.guardar(registroHabito);
    }

    public boolean actualizarRegistro(RegistroHabito registroHabito) {
        return registroHabitoDAO.actualizar(registroHabito);
    }

    public boolean eliminarRegistro(int id) {
        return registroHabitoDAO.eliminar(id);
    }

    public void marcarHabito(int habitoId, LocalDate fecha, boolean completado) {
        registroHabitoDAO.marcarHabito(habitoId, fecha, completado);
    }

    public List<RegistroHabito> listarPorHabito(int habitoId){
        return registroHabitoDAO.listarPorHabito(habitoId);
    }

    public List<RegistroHabito> listarPorSemana(int habitoId, LocalDate inicioSemana){
        return registroHabitoDAO.listarPorSemana(habitoId, inicioSemana);
    }
}

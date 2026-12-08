package com.example.Gestor_de_tareas.servicio;

import com.example.Gestor_de_tareas.excepciones.HabitoNoEncontradoException;
import com.example.Gestor_de_tareas.modelo.Habito;
import com.example.Gestor_de_tareas.persistencia.dao.HabitoDAO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HabitoService {
    private final HabitoDAO habitoDAO;

    public HabitoService(HabitoDAO habitoDAO) {
        this.habitoDAO = habitoDAO;
    }

    public boolean guardarHabito(Habito habito){
        return habitoDAO.guardar(habito);
    }

    public Habito buscarHabito(int id){
        return habitoDAO.buscarPorId(id).orElseThrow(() ->
                new HabitoNoEncontradoException("No existe el habito con ID " + id));
    }

    public List<Habito> listarHabitos() {
        return habitoDAO.listarTodos();
    }

    public boolean eliminarHabito(int id){
        return habitoDAO.eliminar(id);
    }

    public boolean actualizarHabito(Habito habito){
        return habitoDAO.actualizar(habito);
    }

    public boolean desactivarHabito(int id) {
        return habitoDAO.desactivar(id);
    }

    public boolean activarHabito(int id) {
        return habitoDAO.activar(id);
    }
}

package com.example.Gestor_de_tareas.controlador;

import com.example.Gestor_de_tareas.modelo.*;
import com.example.Gestor_de_tareas.servicio.EventoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Controller
public class EventoController {
    private final EventoService eventoService;

    public EventoController(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    @GetMapping("/gestor-de-tareas/eventos")
    public String verEventos(Model model){
        List<Evento> eventos = eventoService.listarEventos();
        System.out.println("Cantidad de eventos: " + eventos.size());
        model.addAttribute("eventos", eventos);
        return "eventos";
    }

    @GetMapping("/gestor-de-tareas/eventos/nuevo")
    public String mostrarFormulario() {
        return "nuevo-evento";
    }

    @PostMapping("/gestor-de-tareas/eventos/nuevo")
    public String crearEvento(@RequestParam String titulo, @RequestParam(required = false) String descripcion, @RequestParam LocalDate fecha, @RequestParam(required = false) LocalTime hora) {
        Evento evento = new Evento(0, titulo, descripcion, fecha, hora);

        boolean guardado = eventoService.agregarEvento(evento);
        System.out.println("¿Se guardó?: " + guardado);
        System.out.println("Título enviado: " + evento.getTitulo());

        return "redirect:/gestor-de-tareas/eventos";
    }

    @PostMapping("/gestor-de-tareas/eventos/eliminar")
    public String eliminarEvento(@RequestParam int id) {
        eventoService.eliminarEvento(id);

        return "redirect:/gestor-de-tareas/eventos";
    }

    @GetMapping("/gestor-de-tareas/eventos/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable int id, Model model) {
        Evento evento = eventoService.buscarEvento(id);
        model.addAttribute("evento", evento);
        return "editar-evento";
    }

    @PostMapping("/gestor-de-tareas/eventos/editar")
    public String editarEvento(@RequestParam int id, @RequestParam String titulo, @RequestParam(required = false) String descripcion, @RequestParam LocalDate fecha, @RequestParam(required = false) LocalTime hora) {
        Evento original = eventoService.buscarEvento(id);
        Evento eventoActualizado = new Evento(original.getId(), titulo, descripcion, fecha, hora);
        eventoService.actualizarEvento(eventoActualizado);

        return "redirect:/gestor-de-tareas/eventos";
    }

}

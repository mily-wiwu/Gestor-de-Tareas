package com.example.Gestor_de_tareas.controlador;

import com.example.Gestor_de_tareas.modelo.Habito;
import com.example.Gestor_de_tareas.modelo.Usuario;
import com.example.Gestor_de_tareas.servicio.HabitoService;
import com.example.Gestor_de_tareas.servicio.RegistroHabitoService;
import com.example.Gestor_de_tareas.servicio.UsuarioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
public class HabitoController {
    private final HabitoService habitoService;
    private final UsuarioService usuarioService;
    private final RegistroHabitoService registroHabitoService;

    public HabitoController(HabitoService habitoService, UsuarioService usuarioService, RegistroHabitoService registroHabitoService) {
        this.habitoService = habitoService;
        this.usuarioService = usuarioService;
        this.registroHabitoService = registroHabitoService;
    }

    @GetMapping("/gestor-de-tareas/habitos")
    public String listarHabitos(Model model) {
        model.addAttribute("habitos", habitoService.listarHabitos());
        return "habitos";
    }

    @GetMapping("/gestor-de-tareas/habitos/nuevo")
    public String mostrarFormulario(Model model){
        model.addAttribute("usuarios", usuarioService.listarUsuarios());
        return "nuevo-habito";
    }

    @PostMapping("/gestor-de-tareas/habitos/nuevo")
    public String crearHabito(@RequestParam String nombre) {

        Habito habito = new Habito(0, nombre, LocalDate.now(), true, null);
        habitoService.guardarHabito(habito);
        return "redirect:/gestor-de-tareas/habitos";
    }

    @PostMapping("/gestor-de-tareas/habitos/desactivar/{id}")
    public String desactivarHabito(@PathVariable int id) {
        habitoService.desactivarHabito(id);

        return "redirect:/gestor-de-tareas";
    }

    @PostMapping("/gestor-de-tareas/habitos/marcar")
    public String marcarHabito(@RequestParam int habitoId, @RequestParam LocalDate fecha, @RequestParam boolean completado) {
        registroHabitoService.marcarHabito(habitoId, fecha, completado);

        return "redirect:/gestor-de-tareas";
    }

    @PostMapping("/gestor-de-tareas/habitos/eliminar")
    public String eliminarHabito(int id){
        habitoService.eliminarHabito(id);
        return "redirect:/gestor-de-tareas/habitos";
    }

    @PostMapping("/gestor-de-tareas/habitos/activar/{id}")
    public String activarHabito(@PathVariable int id) {
        habitoService.activarHabito(id);

        return "redirect:/gestor-de-tareas/habitos";
    }
}

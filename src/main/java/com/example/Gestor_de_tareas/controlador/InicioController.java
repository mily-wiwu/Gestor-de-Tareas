package com.example.Gestor_de_tareas.controlador;

import com.example.Gestor_de_tareas.modelo.EstadisticasTareas;
import com.example.Gestor_de_tareas.servicio.EventoService;
import com.example.Gestor_de_tareas.servicio.HabitoService;
import com.example.Gestor_de_tareas.servicio.RegistroHabitoService;
import com.example.Gestor_de_tareas.servicio.TareaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.Gestor_de_tareas.modelo.*;
import java.util.*;
import java.time.*;

@Controller
public class InicioController {
    private final TareaService tareaService;
    private final EventoService eventoService;
    private final HabitoService habitoService;
    private final RegistroHabitoService registroHabitoService;
    public InicioController(TareaService tareaService, EventoService eventoService, HabitoService habitoService, RegistroHabitoService registroHabitoService) {
        this.tareaService =tareaService;
        this.eventoService = eventoService;
        this.habitoService = habitoService;
        this.registroHabitoService = registroHabitoService;
    }

    @GetMapping("/gestor-de-tareas")
    public String verDashboard(Model model) {
        EstadisticasTareas estadisticas = tareaService.calcularSituacionTareas();
        LocalDate hoy = LocalDate.now();
        List<Tarea> tareas = tareaService.listarTareasCalendario();
        List<Evento> eventos = eventoService.listarEventos();
        List<Habito> habitos = habitoService.listarHabitos().stream().filter(Habito::isActivo).toList();
        List<YearMonth> mesesCalendario = new ArrayList<>();
        YearMonth mesActual = YearMonth.from(hoy);
        mesesCalendario.add(mesActual);
        mesesCalendario.add(mesActual.plusMonths(1));
        Map<LocalDate, List<Tarea>> tareasPorFecha = new HashMap<>();
        List<LocalDate> diasSemana = new ArrayList<>();
        Map<LocalDate, List<Tarea>> tareasPorDia = new LinkedHashMap<>();
        Map<LocalDate, List<Evento>> eventosPorFecha = new HashMap<>();
        Map<LocalDate, List<Evento>> eventosPorDia = new LinkedHashMap<>();
        Map<Integer, Map<LocalDate, Boolean>> habitosPorDia = new HashMap<>();
        eventos = eventoService.ordenarEventosPorHora(eventos);


        for (YearMonth mes : mesesCalendario) {
            for (int dia = 1; dia <= mes.lengthOfMonth(); dia++) {
                LocalDate fecha = mes.atDay(dia);
                tareasPorFecha.put(fecha, new ArrayList<>());
                eventosPorFecha.put(fecha, new ArrayList<>());
            }
        }

        for (int i = 0; i < 7; i++) {
            LocalDate dia = hoy.plusDays(i);
            diasSemana.add(dia);
            tareasPorDia.put(dia, new ArrayList<>());
            eventosPorDia.put(dia, new ArrayList<>());
        }

        for (Tarea tarea : tareas) {

            if (tarea.getTipoAsignacionFecha() == TipoAsignacionFecha.FECHA_LIMITE) {

                LocalDate fechaInicio = tarea.getFechaInicio();
                LocalDate fechaLimite = tarea.getFechaLimite();

                if (fechaInicio == null || fechaLimite == null) {
                    continue;
                }

                if (fechaLimite.isBefore(hoy)) {
                    tareasPorDia.get(hoy).add(tarea);
                    continue;
                }

                LocalDate inicio = fechaInicio.isBefore(hoy) ? hoy : fechaInicio;

                for (LocalDate fecha = inicio;
                     !fecha.isAfter(fechaLimite);
                     fecha = fecha.plusDays(1)) {

                    if (tareasPorDia.containsKey(fecha)) {
                        tareasPorDia.get(fecha).add(tarea);
                    }
                }

            } else if (tarea.getTipoAsignacionFecha() == TipoAsignacionFecha.DIA_ESPECIFICO) {

                LocalDate fechaProgramada = tarea.getFechaProgramada();

                if (fechaProgramada != null && tareasPorDia.containsKey(fechaProgramada)) {
                    tareasPorDia.get(fechaProgramada).add(tarea);
                }
            }
        }

        for (Tarea tarea : tareas) {

            if (tarea.getTipoAsignacionFecha() == TipoAsignacionFecha.FECHA_LIMITE) {

                LocalDate fechaInicio = tarea.getFechaInicio();
                LocalDate fechaLimite = tarea.getFechaLimite();

                if (fechaInicio == null || fechaLimite == null) {
                    continue;
                }

                if (fechaLimite.isBefore(hoy)) {
                    tareasPorFecha.get(hoy).add(tarea);
                    continue;
                }

                LocalDate inicio = fechaInicio.isBefore(hoy) ? hoy : fechaInicio;

                for (LocalDate fecha = inicio;
                     !fecha.isAfter(fechaLimite);
                     fecha = fecha.plusDays(1)) {

                    if (tareasPorFecha.containsKey(fecha)) {
                        tareasPorFecha.get(fecha).add(tarea);
                    }
                }

            } else if (tarea.getTipoAsignacionFecha() == TipoAsignacionFecha.DIA_ESPECIFICO) {

                LocalDate fechaProgramada = tarea.getFechaProgramada();

                if (fechaProgramada != null && tareasPorFecha.containsKey(fechaProgramada)) {
                    tareasPorFecha.get(fechaProgramada).add(tarea);
                }
            }
        }

        for (Evento evento : eventos) {
            LocalDate fecha = evento.getFecha();

            if (eventosPorFecha.containsKey(fecha)) {
                eventosPorFecha.get(fecha).add(evento);
            }

            if (eventosPorDia.containsKey(fecha)) {
                eventosPorDia.get(fecha).add(evento);
            }
        }

        for (Habito habito : habitos) {
            Map<LocalDate, Boolean> registrosPorFecha = new HashMap<>();

            for (LocalDate dia : diasSemana) {
                registrosPorFecha.put(dia, false);
            }

            List<RegistroHabito> registros =
                    registroHabitoService.listarPorSemana(habito.getId(), hoy);

            for (RegistroHabito registro : registros) {
                registrosPorFecha.put(registro.getFecha(), registro.isCompletado());
            }

            habitosPorDia.put(habito.getId(), registrosPorFecha);
        }

        model.addAttribute("mesesCalendario", mesesCalendario);
        model.addAttribute("tareasPorFecha", tareasPorFecha);
        model.addAttribute("estadisticas", estadisticas);
        model.addAttribute("diasSemana", diasSemana);
        model.addAttribute("tareasPorDia", tareasPorDia);
        model.addAttribute("eventosPorFecha", eventosPorFecha);
        model.addAttribute("eventosPorDia", eventosPorDia);
        model.addAttribute("habitos", habitos);
        model.addAttribute("habitosPorDia", habitosPorDia);

        return "gestor-de-tareas";
    }


    @GetMapping("/gestor-de-tareas/calendario")
    public String verCalendario(Model model) {
        LocalDate hoy = LocalDate.now();
        List<Tarea> tareas = tareaService.listarTareasCalendario();
        List<Evento> eventos = eventoService.listarEventos();
        List<YearMonth> mesesCalendario = new ArrayList<>();
        YearMonth mesActual = YearMonth.from(hoy);
        mesesCalendario.add(mesActual);
        mesesCalendario.add(mesActual.plusMonths(1));
        Map<LocalDate, List<Tarea>> tareasPorFecha = new HashMap<>();
        Map<LocalDate, Boolean> tieneFechaLimite = new HashMap<>();
        Map<LocalDate, Boolean> tieneDiaEspecifico = new HashMap<>();
        Map<LocalDate, List<Evento>> eventosPorFecha = new HashMap<>();
        eventos = eventoService.ordenarEventosPorHora(eventos);

        for (YearMonth mes : mesesCalendario) {
            for (int dia = 1; dia <= mes.lengthOfMonth(); dia++) {
                LocalDate fecha = mes.atDay(dia);
                eventosPorFecha.put(fecha, new ArrayList<>());
                tareasPorFecha.put(fecha, new ArrayList<>());
                tieneFechaLimite.put(fecha, false);
                tieneDiaEspecifico.put(fecha, false);
            }
        }

        for (Tarea tarea : tareas) {

            if (tarea.getTipoAsignacionFecha() == TipoAsignacionFecha.FECHA_LIMITE) {
                LocalDate fechaInicio = tarea.getFechaInicio();
                LocalDate fechaLimite = tarea.getFechaLimite();

                if (fechaInicio == null || fechaLimite == null) {
                    continue;
                }

                if (fechaLimite.isBefore(hoy)) {
                    tareasPorFecha.get(hoy).add(tarea);
                    tieneFechaLimite.put(hoy, true);
                    continue;
                }

                LocalDate inicio = fechaInicio.isBefore(hoy) ? hoy : fechaInicio;

                for (LocalDate fecha = inicio;
                     !fecha.isAfter(fechaLimite);
                     fecha = fecha.plusDays(1)) {

                    if (tareasPorFecha.containsKey(fecha)) {
                        tareasPorFecha.get(fecha).add(tarea);
                        tieneFechaLimite.put(fecha, true);
                    }
                }

            } else if (tarea.getTipoAsignacionFecha() == TipoAsignacionFecha.DIA_ESPECIFICO) {
                LocalDate fechaProgramada = tarea.getFechaProgramada();

                if (fechaProgramada != null && tareasPorFecha.containsKey(fechaProgramada)) {
                    tareasPorFecha.get(fechaProgramada).add(tarea);
                    tieneDiaEspecifico.put(fechaProgramada, true);
                }
            }
        }

        for (Evento evento : eventos) {
            LocalDate fecha = evento.getFecha();

            if (eventosPorFecha.containsKey(fecha)) {
                eventosPorFecha.get(fecha).add(evento);
            }
        }

        model.addAttribute("mesesCalendario", mesesCalendario);
        model.addAttribute("tareasPorFecha", tareasPorFecha);
        model.addAttribute("tieneFechaLimite", tieneFechaLimite);
        model.addAttribute("tieneDiaEspecifico", tieneDiaEspecifico);
        model.addAttribute("eventosPorFecha", eventosPorFecha);

        return "calendario";
    }

}
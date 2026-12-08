package com.example.Gestor_de_tareas.modelo;

import java.time.LocalDate;

public class RegistroHabito {
    private int id;
    private Habito habito;
    private LocalDate fecha;
    private boolean completado;

    public RegistroHabito(int id, Habito habito, LocalDate fecha, boolean completado) {
        this.id = id;
        this.habito = habito;
        this.fecha = fecha;
        this.completado = completado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Habito getHabito() {
        return habito;
    }

    public void setHabito(Habito habito) {
        this.habito = habito;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public boolean isCompletado() {
        return completado;
    }

    public void setCompletado(boolean completado) {
        this.completado = completado;
    }
}

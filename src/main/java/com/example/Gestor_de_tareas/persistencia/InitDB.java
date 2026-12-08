
package com.example.Gestor_de_tareas.persistencia;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;

public class InitDB {

    public static void crearTablas(Connection conn) throws Exception {

        Statement st = conn.createStatement();

        st.execute("""
            CREATE TABLE IF NOT EXISTS usuario (
                id TEXT PRIMARY KEY,
                nombre TEXT
            );
        """);

        st.execute("""
            CREATE TABLE IF NOT EXISTS categoria (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT,
                descripcion TEXT
            );
        """);

        st.execute("""
            CREATE TABLE IF NOT EXISTS tarea (
                id INTEGER PRIMARY KEY,
                titulo TEXT,
                descripcion TEXT,
                fechaCreacion TEXT,
                fechaInicio TEXT,
                fechaLimite TEXT,
                tipoAsignacionFecha TEXT NOT NULL DEFAULT 'FECHA_LIMITE',
                fechaProgramada TEXT,
                estado TEXT,
                prioridad TEXT,
                categoria_id INTEGER NOT NULL,
                usuario_id TEXT,
                FOREIGN KEY (categoria_id) REFERENCES categoria(id),
                FOREIGN KEY (usuario_id) REFERENCES usuario(id)
            );
        """);

        st.execute("""
            create table if not exists evento (
                id integer primary key autoincrement,
                titulo text not null,
                descripcion text,
                fecha text not null,
                hora text
            );
        """);

        st.execute("""
            create table if not exists habito(
             id integer primary key autoincrement,
             nombre text not null,
             fechaCreacion text,
             activo integer not null default 1,
             usuario_id text,
             foreign key (usuario_id) references usuario(id)
            );
        """);

        st.execute("""
            create table if not exists registro_Habito(
              id integer primary key autoincrement,
              habito_id integer not null,
              fecha text not null,
              completado integer not null default 0,
              foreign key (habito_id) references habito(id),
              unique (habito_id, fecha)
            );
        """);

        agregarColumnaSiNoExiste(
                conn, "tipoAsignacionFecha", "TEXT NOT NULL DEFAULT 'FECHA_LIMITE'"
        );

        agregarColumnaSiNoExiste(
                conn, "fechaProgramada", "TEXT"
        );

        agregarColumnaSiNoExiste(
                conn, "fechaInicio", "TEXT"
        );

        st.close();
    }

    private static void agregarColumnaSiNoExiste(Connection conn, String nombreColumna, String definicion) throws Exception {
        boolean existe = false;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(tarea)")) {

            while (rs.next()) {
                if (rs.getString("name").equalsIgnoreCase(nombreColumna)) {
                    existe = true;
                    break;
                }
            }
        }

        if (!existe) {
            try (Statement st = conn.createStatement()) {
                st.execute("ALTER TABLE tarea ADD COLUMN " + nombreColumna + " " + definicion);
            }
        }
    }
}

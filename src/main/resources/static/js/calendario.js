const modalDia = document.getElementById("modalDia");
const fechaModal = document.getElementById("fechaModal");
const listaTareasDia = document.getElementById("listaTareasDia");
const listaEventosDia = document.getElementById("listaEventosDia");
const cerrarModalDia = document.getElementById("cerrarModalDia");

document.querySelectorAll(".dia-calendario").forEach(dia => {
    dia.addEventListener("click", function () {
        const fecha = dia.dataset.fecha;
        const titulosTareas = dia.querySelectorAll(".titulo-tarea");
        const titulosEventos = dia.querySelectorAll(".titulo-evento");

        fechaModal.textContent = fecha;
        listaTareasDia.innerHTML = "";
        listaEventosDia.innerHTML = "";

        if (titulosTareas.length === 0) {
            listaTareasDia.textContent = "No hay tareas para este día.";
        } else {
            titulosTareas.forEach(titulo => {
                const elemento = document.createElement("p");
                elemento.textContent = titulo.textContent;
                listaTareasDia.appendChild(elemento);
            });
        }

        if (titulosEventos.length === 0) {
            listaEventosDia.textContent = "No hay eventos para este día.";
        } else {
            titulosEventos.forEach(evento => {
                const elemento = document.createElement("p");
                const hora = evento.dataset.hora;

                elemento.textContent = hora
                    ? `${evento.textContent} - ${hora}`
                    : evento.textContent;

                listaEventosDia.appendChild(elemento);
            });
        }

        modalDia.hidden = false;
    });
});

cerrarModalDia.addEventListener("click", function () {
    modalDia.hidden = true;
});

modalDia.addEventListener("click", function (evento) {
    if (evento.target === modalDia) {
        modalDia.hidden = true;
    }
});

document.addEventListener("keydown", function (evento) {
    if (evento.key === "Escape") {
        modalDia.hidden = true;
    }
});

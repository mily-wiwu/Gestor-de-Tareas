const modalDia = document.getElementById("modalDia");
const fechaModal = document.getElementById("fechaModal");
const listaTareasDia = document.getElementById("listaTareasDia");
const cerrarModalDia = document.getElementById("cerrarModalDia");

document.querySelectorAll(".dia-calendario").forEach(dia => {
    dia.addEventListener("click", function () {
        const fecha = dia.dataset.fecha;
        const titulos = dia.querySelectorAll(".titulo-tarea");

        fechaModal.textContent = fecha;
        listaTareasDia.innerHTML = "";

        if (titulos.length === 0) {
            listaTareasDia.textContent = "No hay tareas para este día.";
        } else {
            titulos.forEach(titulo => {
                const elemento = document.createElement("p");
                elemento.textContent = titulo.textContent;
                listaTareasDia.appendChild(elemento);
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

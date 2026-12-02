const selectorTema = document.getElementById("selectorTema");

function aplicarTema(tema) {
    if (tema === "rosado") {
        document.documentElement.removeAttribute("data-tema");
    } else {
        document.documentElement.setAttribute("data-tema", tema);
    }

    localStorage.setItem("temaSeleccionado", tema);
}

if (selectorTema) {
    const temaGuardado = localStorage.getItem("temaSeleccionado") || "rosado";
    selectorTema.value = temaGuardado;
    aplicarTema(temaGuardado);
    selectorTema.addEventListener("change", function () {
        aplicarTema(selectorTema.value);
    });
}

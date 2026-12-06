const tipoAsignacionFecha = document.getElementById("tipoAsignacionFecha");
const campoFechaInicio = document.getElementById("campoFechaInicio");
const campoFechaLimite = document.getElementById("campoFechaLimite");
const campoFechaProgramada = document.getElementById("campoFechaProgramada");
const fechaInicio = document.getElementById("fechaInicio");
const fechaLimite = document.getElementById("fechaLimite");
const fechaProgramada = document.getElementById("fechaProgramada");

function actualizarCamposFecha() {
    const tipo = tipoAsignacionFecha.value;

    campoFechaInicio.style.display = "none";
    campoFechaLimite.style.display = "none";
    campoFechaProgramada.style.display = "none";

    // Desactivar obligatoriedad
    fechaInicio.required = false;
    fechaLimite.required = false;
    fechaProgramada.required = false;

    if (tipo === "FECHA_LIMITE") {

        campoFechaInicio.style.display = "block";
        campoFechaLimite.style.display = "block";

        fechaInicio.required = true;
        fechaLimite.required = true;

        fechaProgramada.value = "";

    } else if (tipo === "DIA_ESPECIFICO") {
        campoFechaProgramada.style.display = "block";
        fechaProgramada.required = true;
        fechaInicio.value = "";
        fechaLimite.value = "";
    }
}

tipoAsignacionFecha.addEventListener("change", actualizarCamposFecha);

actualizarCamposFecha();

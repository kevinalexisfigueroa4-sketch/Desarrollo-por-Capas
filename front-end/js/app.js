const estadoApp = {
    aprendices: [],
    programas: []
};

const alertBox = document.getElementById("alert-box");
const healthIndicator = document.getElementById("health-indicator");
let alertTimer = null;

function mostrarAlerta(mensaje, tipo = "success") {
    alertBox.textContent = mensaje;
    alertBox.className = `alert ${tipo}`;
    if (alertTimer) {
        clearTimeout(alertTimer);
    }
    alertTimer = setTimeout(() => {
        alertBox.classList.add("hidden");
    }, 5000);
}

function escaparHtml(valor) {
    if (valor === null || valor === undefined) return "";
    return String(valor)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}

// --- HEALTH CHECK ---
async function comprobarServidor() {
    healthIndicator.textContent = "Verificando API...";
    healthIndicator.className = "health-badge checking";
    try {
        const data = await Api.verificarHealth();
        healthIndicator.textContent = `API ${data.status || "UP"}`;
        healthIndicator.className = "health-badge up";
    } catch (error) {
        healthIndicator.textContent = "API Sin conexion";
        healthIndicator.className = "health-badge down";
        mostrarAlerta(error.message, "error");
    }
}

// --- PESTAÑAS ---
document.querySelectorAll(".tab-btn").forEach((boton) => {
    boton.addEventListener("click", () => {
        document.querySelectorAll(".tab-btn").forEach((b) => b.classList.remove("active"));
        document.querySelectorAll(".tab-panel").forEach((p) => p.classList.remove("active"));

        boton.classList.add("active");
        const destino = document.getElementById(`tab-${boton.dataset.tab}`);
        if (destino) destino.classList.add("active");
    });
});

// --- APRENDICES ---
const formAprendiz = document.getElementById("form-aprendiz");
const tablaAprendices = document.getElementById("tabla-aprendices");
const inputBuscarAprendiz = document.getElementById("buscar-aprendiz");

function renderizarAprendices(lista) {
    estadoApp.aprendices = lista;
    if (!lista.length) {
        tablaAprendices.innerHTML = '<tr><td colspan="7" class="empty-state">No hay aprendices registrados.</td></tr>';
        return;
    }

    tablaAprendices.innerHTML = lista.map((a) => `
        <tr>
            <td>${escaparHtml(a.id)}</td>
            <td>${escaparHtml(a.documento)}</td>
            <td>${escaparHtml(a.nombres)} ${escaparHtml(a.apellidos)}</td>
            <td>${escaparHtml(a.correo)}</td>
            <td>${escaparHtml(a.ciudad || "-")}</td>
            <td><span class="badge ${escaparHtml(a.estado)}">${escaparHtml(a.estado)}</span></td>
            <td>
                <div class="actions-cell">
                    <button type="button" class="btn btn-secondary btn-sm" onclick="editarAprendiz(${a.id})">Editar</button>
                    <button type="button" class="btn btn-danger btn-sm" onclick="borrarAprendiz(${a.id})">Eliminar</button>
                </div>
            </td>
        </tr>
    `).join("");
}

async function cargarAprendices(texto = "") {
    try {
        const datos = texto.trim()
            ? await Api.buscarAprendices(texto.trim())
            : await Api.listarAprendices();
        renderizarAprendices(datos);
    } catch (error) {
        tablaAprendices.innerHTML = '<tr><td colspan="7" class="empty-state">Error al consultar aprendices.</td></tr>';
        mostrarAlerta(error.message, "error");
    }
}

function resetearFormAprendiz() {
    formAprendiz.reset();
    document.getElementById("aprendiz-id").value = "";
    document.getElementById("titulo-form-aprendiz").textContent = "Registrar Aprendiz";
    document.getElementById("btn-guardar-aprendiz").textContent = "Guardar Aprendiz";
    document.getElementById("btn-cancelar-aprendiz").classList.add("hidden");
}

window.editarAprendiz = function (id) {
    const aprendiz = estadoApp.aprendices.find((item) => item.id === id);
    if (!aprendiz) return;

    document.getElementById("aprendiz-id").value = aprendiz.id;
    document.getElementById("aprendiz-documento").value = aprendiz.documento || "";
    document.getElementById("aprendiz-nombres").value = aprendiz.nombres || "";
    document.getElementById("aprendiz-apellidos").value = aprendiz.apellidos || "";
    document.getElementById("aprendiz-correo").value = aprendiz.correo || "";
    document.getElementById("aprendiz-telefono").value = aprendiz.telefono || "";
    document.getElementById("aprendiz-fecha").value = aprendiz.fechaNacimiento || "";
    document.getElementById("aprendiz-ciudad").value = aprendiz.ciudad || "";
    document.getElementById("aprendiz-estado").value = aprendiz.estado || "activo";

    document.getElementById("titulo-form-aprendiz").textContent = `Editando Aprendiz #${aprendiz.id}`;
    document.getElementById("btn-guardar-aprendiz").textContent = "Actualizar Aprendiz";
    document.getElementById("btn-cancelar-aprendiz").classList.remove("hidden");
};

window.borrarAprendiz = async function (id) {
    if (!confirm(`¿Seguro que deseas eliminar el aprendiz #${id}?`)) return;
    try {
        await Api.eliminarAprendiz(id);
        mostrarAlerta("Aprendiz eliminado correctamente.");
        await cargarAprendices(inputBuscarAprendiz.value);
    } catch (error) {
        mostrarAlerta(error.message, "error");
    }
};

formAprendiz.addEventListener("submit", async (e) => {
    e.preventDefault();
    const id = document.getElementById("aprendiz-id").value;
    const fecha = document.getElementById("aprendiz-fecha").value;

    const payload = {
        documento: document.getElementById("aprendiz-documento").value.trim(),
        nombres: document.getElementById("aprendiz-nombres").value.trim(),
        apellidos: document.getElementById("aprendiz-apellidos").value.trim(),
        correo: document.getElementById("aprendiz-correo").value.trim(),
        telefono: document.getElementById("aprendiz-telefono").value.trim() || null,
        fechaNacimiento: fecha || null,
        ciudad: document.getElementById("aprendiz-ciudad").value.trim() || null,
        estado: document.getElementById("aprendiz-estado").value
    };

    try {
        if (id) {
            await Api.actualizarAprendiz(id, payload);
            mostrarAlerta("Aprendiz actualizado correctamente.");
        } else {
            await Api.crearAprendiz(payload);
            mostrarAlerta("Aprendiz registrado correctamente.");
        }
        resetearFormAprendiz();
        await cargarAprendices(inputBuscarAprendiz.value);
    } catch (error) {
        mostrarAlerta(error.message, "error");
    }
});

document.getElementById("btn-cancelar-aprendiz").addEventListener("click", resetearFormAprendiz);
document.getElementById("btn-buscar-aprendiz").addEventListener("click", () => {
    cargarAprendices(inputBuscarAprendiz.value);
});
document.getElementById("btn-limpiar-aprendiz").addEventListener("click", () => {
    inputBuscarAprendiz.value = "";
    cargarAprendices();
});
inputBuscarAprendiz.addEventListener("keydown", (e) => {
    if (e.key === "Enter") {
        e.preventDefault();
        cargarAprendices(inputBuscarAprendiz.value);
    }
});

// --- PROGRAMAS ---
const formPrograma = document.getElementById("form-programa");
const tablaProgramas = document.getElementById("tabla-programas");
const inputBuscarPrograma = document.getElementById("buscar-programa");

function renderizarProgramas(lista) {
    estadoApp.programas = lista;
    if (!lista.length) {
        tablaProgramas.innerHTML = '<tr><td colspan="7" class="empty-state">No hay programas registrados.</td></tr>';
        return;
    }

    tablaProgramas.innerHTML = lista.map((p) => `
        <tr>
            <td>${escaparHtml(p.id)}</td>
            <td>${escaparHtml(p.codigo)}</td>
            <td>${escaparHtml(p.nombre)}</td>
            <td>${escaparHtml(p.nivel)}</td>
            <td>${escaparHtml(p.duracion)} meses</td>
            <td><span class="badge ${escaparHtml(p.estado)}">${escaparHtml(p.estado)}</span></td>
            <td>
                <div class="actions-cell">
                    <button type="button" class="btn btn-secondary btn-sm" onclick="editarPrograma(${p.id})">Editar</button>
                    <button type="button" class="btn btn-danger btn-sm" onclick="borrarPrograma(${p.id})">Eliminar</button>
                </div>
            </td>
        </tr>
    `).join("");
}

async function cargarProgramas(texto = "") {
    try {
        const datos = texto.trim()
            ? await Api.buscarProgramas(texto.trim())
            : await Api.listarProgramas();
        renderizarProgramas(datos);
    } catch (error) {
        tablaProgramas.innerHTML = '<tr><td colspan="7" class="empty-state">Error al consultar programas.</td></tr>';
        mostrarAlerta(error.message, "error");
    }
}

function resetearFormPrograma() {
    formPrograma.reset();
    document.getElementById("programa-id").value = "";
    document.getElementById("titulo-form-programa").textContent = "Registrar Programa";
    document.getElementById("btn-guardar-programa").textContent = "Guardar Programa";
    document.getElementById("btn-cancelar-programa").classList.add("hidden");
}

window.editarPrograma = function (id) {
    const programa = estadoApp.programas.find((item) => item.id === id);
    if (!programa) return;

    document.getElementById("programa-id").value = programa.id;
    document.getElementById("programa-nombre").value = programa.nombre || "";
    document.getElementById("programa-codigo").value = programa.codigo || "";
    document.getElementById("programa-nivel").value = programa.nivel || "Tecnico";
    document.getElementById("programa-duracion").value = programa.duracion || "";
    document.getElementById("programa-estado").value = programa.estado || "activo";

    document.getElementById("titulo-form-programa").textContent = `Editando Programa #${programa.id}`;
    document.getElementById("btn-guardar-programa").textContent = "Actualizar Programa";
    document.getElementById("btn-cancelar-programa").classList.remove("hidden");
};

window.borrarPrograma = async function (id) {
    if (!confirm(`¿Seguro que deseas eliminar el programa #${id}?`)) return;
    try {
        await Api.eliminarPrograma(id);
        mostrarAlerta("Programa eliminado correctamente.");
        await cargarProgramas(inputBuscarPrograma.value);
    } catch (error) {
        mostrarAlerta(error.message, "error");
    }
};

formPrograma.addEventListener("submit", async (e) => {
    e.preventDefault();
    const id = document.getElementById("programa-id").value;

    const payload = {
        nombre: document.getElementById("programa-nombre").value.trim(),
        codigo: document.getElementById("programa-codigo").value.trim(),
        nivel: document.getElementById("programa-nivel").value,
        duracion: parseInt(document.getElementById("programa-duracion").value, 10),
        estado: document.getElementById("programa-estado").value
    };

    try {
        if (id) {
            await Api.actualizarPrograma(id, payload);
            mostrarAlerta("Programa actualizado correctamente.");
        } else {
            await Api.crearPrograma(payload);
            mostrarAlerta("Programa registrado correctamente.");
        }
        resetearFormPrograma();
        await cargarProgramas(inputBuscarPrograma.value);
    } catch (error) {
        mostrarAlerta(error.message, "error");
    }
});

document.getElementById("btn-cancelar-programa").addEventListener("click", resetearFormPrograma);
document.getElementById("btn-buscar-programa").addEventListener("click", () => {
    cargarProgramas(inputBuscarPrograma.value);
});
document.getElementById("btn-limpiar-programa").addEventListener("click", () => {
    inputBuscarPrograma.value = "";
    cargarProgramas();
});
inputBuscarPrograma.addEventListener("keydown", (e) => {
    if (e.key === "Enter") {
        e.preventDefault();
        cargarProgramas(inputBuscarPrograma.value);
    }
});

// --- INICIALIZACION ---
document.getElementById("btn-check-health").addEventListener("click", comprobarServidor);

document.addEventListener("DOMContentLoaded", () => {
    comprobarServidor();
    cargarAprendices();
    cargarProgramas();
});

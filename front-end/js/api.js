const API_BASE_URL = "http://localhost:8080";

async function peticionHttp(ruta, opciones = {}) {
    const configuracion = {
        headers: {
            "Content-Type": "application/json",
            ...(opciones.headers || {})
        },
        ...opciones
    };

    let respuesta;
    try {
        respuesta = await fetch(`${API_BASE_URL}${ruta}`, configuracion);
    } catch (errorRed) {
        throw new Error("No se pudo conectar con el servidor backend en " + API_BASE_URL);
    }

    const texto = await respuesta.text();
    let cuerpo = null;
    if (texto) {
        try {
            cuerpo = JSON.parse(texto);
        } catch {
            cuerpo = { error: texto };
        }
    }

    if (!respuesta.ok) {
        let mensaje = (cuerpo && cuerpo.error) || `Error HTTP ${respuesta.status}`;
        if (cuerpo && cuerpo.detalles && typeof cuerpo.detalles === "object") {
            const listaDetalles = Object.entries(cuerpo.detalles)
                .map(([campo, detalle]) => `${campo}: ${detalle}`)
                .join(" | ");
            mensaje = `${mensaje} (${listaDetalles})`;
        }
        throw new Error(mensaje);
    }

    return cuerpo;
}

const Api = {
    verificarHealth() {
        return peticionHttp("/health");
    },

    // Aprendices
    listarAprendices() {
        return peticionHttp("/api/aprendices");
    },

    buscarAprendices(texto) {
        const query = encodeURIComponent(texto);
        return peticionHttp(`/api/aprendices/buscar?texto=${query}`);
    },

    crearAprendiz(datos) {
        return peticionHttp("/api/aprendices", {
            method: "POST",
            body: JSON.stringify(datos)
        });
    },

    actualizarAprendiz(id, datos) {
        return peticionHttp(`/api/aprendices/${id}`, {
            method: "PUT",
            body: JSON.stringify(datos)
        });
    },

    eliminarAprendiz(id) {
        return peticionHttp(`/api/aprendices/${id}`, {
            method: "DELETE"
        });
    },

    // Programas
    listarProgramas() {
        return peticionHttp("/api/programas");
    },

    buscarProgramas(texto) {
        const query = encodeURIComponent(texto);
        return peticionHttp(`/api/programas/buscar?texto=${query}`);
    },

    crearPrograma(datos) {
        return peticionHttp("/api/programas", {
            method: "POST",
            body: JSON.stringify(datos)
        });
    },

    actualizarPrograma(id, datos) {
        return peticionHttp(`/api/programas/${id}`, {
            method: "PUT",
            body: JSON.stringify(datos)
        });
    },

    eliminarPrograma(id) {
        return peticionHttp(`/api/programas/${id}`, {
            method: "DELETE"
        });
    }
};

package com.example.tiotec.data.model

data class DatosRevision(
    val nombre: String = "",
    val dispositivo: String = "",
    val sistema: String = "",
    val experiencia: String = "Básico",
    val diasRevision: Int = 30,
    val respuestas: List<String> = List(4) { "" },
    val accionesHechas: Int = 0
) {
    fun errores(): List<String> = erroresPorCampo().values.distinct()

    fun erroresPorCampo(): Map<String, String> = buildMap {
        if (nombre.trim().length !in 2..40) put("nombre", "Nombre ficticio: entre 2 y 40 caracteres.")
        if (dispositivo.trim().length !in 2..50) put("dispositivo", "Dispositivo: entre 2 y 50 caracteres.")
        if (sistema.trim().length !in 2..30) put("sistema", "Sistema: entre 2 y 30 caracteres.")
        if (experiencia !in experiencias) put("experiencia", "Selecciona un nivel válido.")
        if (diasRevision !in 7..90) put("diasRevision", "La próxima revisión debe ser entre 7 y 90 días.")
        for (i in 0..3) {
            if (respuestas.getOrNull(i) !in respuestasValidas) put("respuesta$i", "Responde las cuatro preguntas.")
        }
        if (respuestas.size != 4) put("respuestas", "Responde las cuatro preguntas.")
        if (accionesHechas !in 0..15) put("accionesHechas", "El avance de acciones no es válido.")
    }
    fun normalizados() = copy(nombre = nombre.trim(), dispositivo = dispositivo.trim(), sistema = sistema.trim())
}
data class RevisionRemota(
    val id: Long,
    val fecha: Long,
    val nombre: String,
    val dispositivo: String,
    val sistema: String,
    val experiencia: String,
    val diasRevision: Int,
    val respuestas: List<String>,
    val accionesHechas: Int
) {
    fun datos() = DatosRevision(nombre, dispositivo, sistema, experiencia, diasRevision, respuestas, accionesHechas)
}

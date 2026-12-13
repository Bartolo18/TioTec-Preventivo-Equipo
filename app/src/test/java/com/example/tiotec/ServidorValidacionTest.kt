package com.example.tiotec

import com.example.tiotec.data.model.DatosRevision
import com.example.tiotec.repository.ServidorRepository
import com.example.tiotec.viewmodel.ServidorViewModel
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ServidorValidacionTest {
    private val dispatcher = StandardTestDispatcher()
    private val valido = DatosRevision("Luffy", "Notebook", "Windows", respuestas = List(4) { "Sí" })

    @Before fun iniciar() { Dispatchers.setMain(dispatcher) }
    @After fun terminar() { Dispatchers.resetMain() }

    @Test fun identificaElCampoYLaPreguntaQueSeDebenCorregir() {
        val errores = valido.copy(nombre = "x", respuestas = listOf("Sí", "", "No", "No sé"))
            .erroresPorCampo()
        assertEquals(setOf("nombre", "respuesta1"), errores.keys)
        assertEquals("Nombre ficticio: entre 2 y 40 caracteres.", errores["nombre"])
        assertTrue(valido.erroresPorCampo().isEmpty())
    }

    @Test fun validaTodosLosLimitesSinDependerDeLaInterfaz() {
        val casos = listOf(
            valido.copy(nombre = "x") to "nombre",
            valido.copy(nombre = "x".repeat(41)) to "nombre",
            valido.copy(dispositivo = "x") to "dispositivo",
            valido.copy(dispositivo = "x".repeat(51)) to "dispositivo",
            valido.copy(sistema = "x") to "sistema",
            valido.copy(sistema = "x".repeat(31)) to "sistema",
            valido.copy(experiencia = "Otra") to "experiencia",
            valido.copy(diasRevision = 6) to "diasRevision",
            valido.copy(diasRevision = 91) to "diasRevision",
            valido.copy(accionesHechas = -1) to "accionesHechas",
            valido.copy(accionesHechas = 16) to "accionesHechas"
        )
        casos.forEach { (datos, campo) -> assertEquals(setOf(campo), datos.erroresPorCampo().keys) }
        listOf(7, 90).forEach { assertTrue(valido.copy(diasRevision = it).errores().isEmpty()) }
        assertTrue(valido.copy(nombre = "xx", dispositivo = "xx", sistema = "xx").errores().isEmpty())
        assertTrue(valido.copy(nombre = "x".repeat(40), dispositivo = "x".repeat(50),
            sistema = "x".repeat(30), accionesHechas = 15).errores().isEmpty())
        assertEquals(setOf("respuesta0", "respuesta1", "respuesta2", "respuesta3", "respuestas"),
            valido.copy(respuestas = emptyList()).erroresPorCampo().keys)
        assertEquals(setOf("respuestas"), valido.copy(respuestas = List(5) { "Sí" }).erroresPorCampo().keys)
        assertEquals(1, valido.copy(respuestas = List(4) { "" }).errores().size)
    }

    @Test fun corregirUnCampoConservaLosErroresDeLosOtrosYNoEnviaDatosInvalidos() = runTest(dispatcher) {
        val repo = mockk<ServidorRepository>()
        val vm = ServidorViewModel(repo)
        vm.nueva()
        assertTrue(vm.estado.value.erroresPorCampo.isEmpty())
        vm.guardar()
        assertTrue("nombre" in vm.estado.value.erroresPorCampo)
        vm.cambiar(vm.estado.value.datos.copy(nombre = "Luffy"))
        assertFalse("nombre" in vm.estado.value.erroresPorCampo)
        assertTrue("dispositivo" in vm.estado.value.erroresPorCampo)
        assertTrue("respuesta0" in vm.estado.value.erroresPorCampo)
        coVerify(exactly = 0) { repo.guardar(any(), any()) }
        vm.cambiar(valido)
        assertTrue(vm.estado.value.errores.isEmpty())
        assertTrue(vm.estado.value.erroresPorCampo.isEmpty())
        vm.cancelar()
        assertFalse(vm.estado.value.validarMientrasEscribe)
        vm.nueva()
        assertTrue(vm.estado.value.erroresPorCampo.isEmpty())
    }
}

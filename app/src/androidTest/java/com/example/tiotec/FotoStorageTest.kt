package com.example.tiotec

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.tiotec.data.FotoStorage
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class FotoStorageTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var storage: FotoStorage
    private val capturas = mutableListOf<String>()
    private val fotos = mutableListOf<String>()
    private val temporales = mutableListOf<File>()

    @Before fun iniciar() { storage = FotoStorage(context) }
    @After fun limpiar() {
        fotos.forEach(storage::borrarFoto)
        capturas.forEach(storage::borrarCaptura)
        temporales.forEach { it.delete() }
    }

    private fun captura(): Uri = Uri.parse(storage.nuevaCaptura().also { capturas += it })

    @Test fun importaUnaImagenRealLaReduceYPermiteBorrarla() {
        val uri = captura()
        assertEquals("content", uri.scheme)
        val original = Bitmap.createBitmap(2000, 1000, Bitmap.Config.ARGB_8888)
        try {
            context.contentResolver.openOutputStream(uri).use {
                assertTrue(original.compress(Bitmap.CompressFormat.PNG, 100, requireNotNull(it)))
            }
        } finally { original.recycle() }
        val ruta = storage.importar(uri).also { fotos += it }
        assertTrue(storage.existe(ruta))
        val resultado = requireNotNull(BitmapFactory.decodeFile(ruta))
        try {
            assertEquals(1600, resultado.width)
            assertEquals(800, resultado.height)
        } finally { resultado.recycle() }
        storage.borrarFoto(ruta)
        assertFalse(storage.existe(ruta))
        storage.borrarCaptura(uri.toString())
        assertEquals(0, context.contentResolver.delete(uri, null, null))
    }

    @Test fun rechazaImagenInvalidaSinDejarArchivosParciales() {
        val uri = captura()
        context.contentResolver.openOutputStream(uri).use { requireNotNull(it).write("no es una imagen".toByteArray()) }
        val carpeta = File(context.filesDir, "fotos")
        val anteriores = carpeta.list()?.toSet().orEmpty()
        val cacheAnterior = context.cacheDir.list()?.toSet().orEmpty()
        val resultado = runCatching { storage.importar(uri).also { fotos += it } }
        assertTrue(resultado.isFailure)
        assertEquals(anteriores, carpeta.list()?.toSet().orEmpty())
        assertEquals(cacheAnterior, context.cacheDir.list()?.toSet().orEmpty())
    }

    @Test fun noReconoceNiEliminaArchivosFueraDeLaCarpetaDeFotos() {
        val externo = File.createTempFile("tiotec-test-", ".jpg", context.cacheDir).also {
            temporales += it
            it.writeText("archivo ajeno")
        }
        assertFalse(storage.existe(""))
        assertFalse(storage.existe(externo.absolutePath))
        storage.borrarFoto(externo.absolutePath)
        assertTrue(externo.exists())
        storage.borrarFoto("")
        storage.borrarCaptura("")
    }
}

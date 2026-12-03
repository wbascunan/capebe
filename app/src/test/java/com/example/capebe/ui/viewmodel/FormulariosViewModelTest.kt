package com.example.capebe.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import com.example.capebe.data.repository.PasajeroRepository
import com.example.capebe.data.repository.VueloRepository
import com.example.capebe.model.PasajeroPendiente
import com.example.capebe.util.Datos
import com.example.capebe.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.IOException

// Pruebas de los formularios: pasajero, firma, vuelo y cámara.
class FormulariosViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val context = mockk<Context>(relaxed = true)

    @Before
    fun limpiar() {
        PasajeroPendiente.datos = null
    }

    // ---------- PasajeroViewModel ----------

    private fun pasajeroCompleto(peso: String = "70,5") = PasajeroViewModel().apply {
        onCedulaChanged(" 11.111.111-1 ")
        onNombreChanged("Ana Pérez")
        onCategoriaChanged("Socio Club")
        onPesoChanged(peso)
    }

    @Test
    fun `pasajero con campos vacios muestra error`() {
        val vm = PasajeroViewModel()
        var exito = false

        vm.onRegistrarClick(context) { exito = true }

        assertFalse(exito)
        assertEquals("Por favor completa todos los campos.", vm.uiState.errorMessage)
    }

    @Test
    fun `pasajero con peso no numerico muestra error`() {
        val vm = pasajeroCompleto(peso = "abc")

        vm.onRegistrarClick(context) {}

        assertEquals("Ingresa un peso válido.", vm.uiState.errorMessage)
    }

    @Test
    fun `pasajero con peso cero muestra error`() {
        val vm = pasajeroCompleto(peso = "0")

        vm.onRegistrarClick(context) {}

        assertEquals("El peso debe ser mayor a 0 kg.", vm.uiState.errorMessage)
        assertNull(PasajeroPendiente.datos)
    }

    @Test
    fun `pasajero valido queda pendiente de firma`() {
        val vm = pasajeroCompleto()
        var exito = false

        vm.onRegistrarClick(context) { exito = true }

        assertTrue(exito)
        val pendiente = PasajeroPendiente.datos!!
        assertEquals("11.111.111-1", pendiente.cedulaIdentidad)
        assertEquals(70.5, pendiente.peso, 0.0)
        assertEquals("Pendiente", pendiente.estadoConsentimiento)
    }

    // ---------- FirmaViewModel ----------

    private val pasajeros = mockk<PasajeroRepository>()

    private fun firmaConTrazo() = FirmaViewModel(pasajeros).apply {
        agregarPunto(Offset(0f, 0f))
        agregarPunto(Offset(10f, 10f))
        terminarTrazo()
    }

    @Test
    fun `firma registra y limpia trazos`() {
        val vm = firmaConTrazo()
        assertEquals(3, vm.puntos.size)
        assertNull(vm.puntos.last())

        vm.limpiarFirma()

        assertTrue(vm.puntos.isEmpty())
    }

    @Test
    fun `firma vacia muestra error`() {
        val vm = FirmaViewModel(pasajeros)

        vm.guardarFirma(context) {}

        assertEquals("Debe ingresar una firma.", vm.errorMessage)
    }

    @Test
    fun `firma sin datos del pasajero muestra error`() {
        val vm = firmaConTrazo()

        vm.guardarFirma(context) {}

        assertEquals("Primero registra los datos del pasajero.", vm.errorMessage)
    }

    @Test
    fun `firma guarda al pasajero firmado en el servidor`() = runTest {
        PasajeroPendiente.datos = Datos.pasajero(id = null, estado = "Pendiente", firma = "")
        coEvery { pasajeros.crear(any()) } answers { firstArg() }
        val vm = firmaConTrazo()
        var exito = false

        vm.guardarFirma(context) { exito = true }

        assertTrue(exito)
        assertNull(PasajeroPendiente.datos)
        coVerify {
            pasajeros.crear(match {
                it.estadoConsentimiento == "Firmado" && it.firma.startsWith("F1:")
            })
        }
    }

    @Test
    fun `firma informa error de conexion y conserva los datos`() = runTest {
        PasajeroPendiente.datos = Datos.pasajero(id = null)
        coEvery { pasajeros.crear(any()) } throws IOException()
        val vm = firmaConTrazo()

        vm.guardarFirma(context) {}

        assertNotNull(PasajeroPendiente.datos)
        assertFalse(vm.guardando)
        assertEquals("No se pudo guardar. Revisa la conexión e intenta de nuevo.", vm.errorMessage)
    }

    @Test
    fun `firma no duplica un guardado en curso`() = runTest {
        PasajeroPendiente.datos = Datos.pasajero(id = null)
        coEvery { pasajeros.crear(any()) } coAnswers { delay(1_000); firstArg() }
        val vm = firmaConTrazo()

        vm.guardarFirma(context) {}
        vm.guardarFirma(context) {}
        testScheduler.advanceUntilIdle()

        coVerify(exactly = 1) { pasajeros.crear(any()) }
    }

    // ---------- VueloViewModel ----------

    private val vuelos = mockk<VueloRepository>()

    private fun vueloCompleto(
        tripulantes: String = "2",
        inicial: String = "100,0",
        final: String = "101,25"
    ) = VueloViewModel(vuelos).apply {
        onMatriculaChanged(" CC-ABC ")
        onModeloChanged("Cessna 172")
        onPilotoChanged("Juan Soto")
        onTripulantesChanged(tripulantes)
        onHorometroInicialChanged(inicial)
        onHorometroFinalChanged(final)
    }

    private fun errorVuelo(vm: VueloViewModel): String? {
        vm.onRegistrarClick(context) {}
        return vm.uiState.errorMessage
    }

    @Test
    fun `vuelo valida los datos ingresados`() {
        assertEquals("Completa todos los campos.", errorVuelo(VueloViewModel(vuelos)))
        assertEquals("Revisa los valores numéricos ingresados.", errorVuelo(vueloCompleto(tripulantes = "dos")))
        assertEquals("El número de tripulantes debe ser mayor a 0.", errorVuelo(vueloCompleto(tripulantes = "0")))
        assertEquals("Las lecturas del horómetro no pueden ser negativas.", errorVuelo(vueloCompleto(inicial = "-1")))
        assertEquals("La lectura final debe ser mayor a la inicial.", errorVuelo(vueloCompleto(final = "99")))
        coVerify(exactly = 0) { vuelos.crear(any()) }
    }

    @Test
    fun `vuelo valido se guarda con las horas consumidas`() = runTest {
        coEvery { vuelos.crear(any()) } answers { firstArg() }
        val vm = vueloCompleto()
        var exito = false

        vm.onRegistrarClick(context) { exito = true }

        assertTrue(exito)
        assertFalse(vm.guardando)
        coVerify {
            vuelos.crear(match {
                it.matricula == "CC-ABC" && it.tripulantes == 2 && it.horasVueloConsumidas == 1.25
            })
        }
    }

    @Test
    fun `vuelo informa error de conexion`() = runTest {
        coEvery { vuelos.crear(any()) } throws IOException()
        val vm = vueloCompleto()

        vm.onRegistrarClick(context) {}

        assertEquals(
            "No se pudo guardar. Revisa la conexión e intenta de nuevo.",
            vm.uiState.errorMessage
        )
    }

    @Test
    fun `vuelo no duplica un guardado en curso`() = runTest {
        coEvery { vuelos.crear(any()) } coAnswers { delay(1_000); firstArg() }
        val vm = vueloCompleto()

        vm.onRegistrarClick(context) {}
        vm.onRegistrarClick(context) {}
        testScheduler.advanceUntilIdle()

        coVerify(exactly = 1) { vuelos.crear(any()) }
    }

    // ---------- CamaraViewModel ----------

    @Test
    fun `camara guarda y elimina la foto`() {
        val vm = CamaraViewModel()
        val foto = mockk<Bitmap>()

        vm.actualizarFoto(foto)
        assertEquals(foto, vm.foto)

        vm.eliminarFoto()
        assertNull(vm.foto)
    }
}

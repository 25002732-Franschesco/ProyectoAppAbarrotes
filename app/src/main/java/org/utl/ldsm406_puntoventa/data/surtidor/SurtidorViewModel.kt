package org.utl.ldsm406_puntoventa.data.surtidor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.utl.ldsm406_puntoventa.data.AppDatabase
import java.io.File

class SurtidorViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val dao = AppDatabase
        .obtenerInstancia(application)
        .surtidorDao()

    private val repository = SurtidorRepository(dao)

    val listaSurtidores: StateFlow<List<Surtidor>> = repository.obtenerSurtidores
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            restaurarSiEstaVacio()
        }
    }

    private fun archivosRespaldo(): List<File> {
        val lista = mutableListOf<File>()
        lista.add(File(getApplication<Application>().filesDir, "respaldo_surtidores.json"))
        val externo = getApplication<Application>().getExternalFilesDir(null)
        if (externo != null) {
            lista.add(File(externo, "respaldo_surtidores.json"))
        }
        return lista
    }

    private suspend fun exportarRespaldoSeguro() = withContext(Dispatchers.IO) {
        try {
            val surtidores = repository.obtenerSurtidoresSnapshot()
            val arr = JSONArray()
            for (s in surtidores) {
                arr.put(
                    JSONObject().apply {
                        put("nombre", s.nombre)
                        put("descripcion", s.descripcion)
                        put("ubicacion", s.ubicacion)
                        put("numerotelefonico", s.numerotelefonico)
                        put("categoria", s.categoria)
                        put("fotoUri", s.fotoUri)
                    }
                )
            }
            val textoJson = JSONObject().put("surtidores", arr).toString()
            for (archivo in archivosRespaldo()) {
                archivo.parentFile?.mkdirs()
                archivo.writeText(textoJson, Charsets.UTF_8)
            }
        } catch (_: Exception) {
        }
    }

    private suspend fun restaurarSiEstaVacio() = withContext(Dispatchers.IO) {
        try {
            val actuales = repository.obtenerSurtidoresSnapshot()
            if (actuales.isNotEmpty()) return@withContext

            val archivoExistente = archivosRespaldo().firstOrNull { it.exists() && it.length() > 0L }
                ?: return@withContext

            val root = JSONObject(archivoExistente.readText(Charsets.UTF_8))
            val arr = root.optJSONArray("surtidores") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                repository.insertar(
                    Surtidor(
                        nombre = obj.optString("nombre", ""),
                        descripcion = obj.optString("descripcion", ""),
                        ubicacion = obj.optString("ubicacion", ""),
                        numerotelefonico = obj.optString("numerotelefonico", ""),
                        categoria = obj.optString("categoria", ""),
                        fotoUri = obj.optString("fotoUri", "")
                    )
                )
            }
        } catch (_: Exception) {
        }
    }

    fun guardar(surtidor: Surtidor, alGuardar: () -> Unit = {}) {
        viewModelScope.launch {
            if (surtidor.id == 0) {
                repository.insertar(surtidor)
            } else {
                repository.actualizar(surtidor)
            }
            exportarRespaldoSeguro()
            alGuardar()
        }
    }

    fun actualizar(surtidor: Surtidor, alActualizar: () -> Unit = {}) {
        viewModelScope.launch {
            repository.actualizar(surtidor)
            exportarRespaldoSeguro()
            alActualizar()
        }
    }

    fun eliminar(surtidor: Surtidor, alEliminar: () -> Unit = {}) {
        viewModelScope.launch {
            repository.eliminar(surtidor)
            exportarRespaldoSeguro()
            alEliminar()
        }
    }
}
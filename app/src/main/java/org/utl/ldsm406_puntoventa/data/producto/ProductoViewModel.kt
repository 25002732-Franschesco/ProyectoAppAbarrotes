package org.utl.ldsm406_puntoventa.data.producto

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.utl.ldsm406_puntoventa.data.AppDatabase
import org.utl.ldsm406_puntoventa.data.CuentaFiadaEntidad
import org.utl.ldsm406_puntoventa.data.VentaEntidad
import java.io.File

data class ItemCarrito(
    val producto: Producto,
    val cantidad: Int
)

data class VentaRegistro(
    val id: Int,
    val resumenProductos: String,
    val totalArticulos: Int,
    val total: Double,
    val pagoCliente: Double,
    val cambio: Double,
    val metodoPago: String = "Efectivo",
    val cliente: String = ""
)

class ProductoViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val db = AppDatabase.obtenerInstancia(application)
    private val dao = db.productoDao()
    private val ventasDao = db.ventasDao()
    private val cuentasFiadasDao = db.cuentasFiadasDao()
    private val repository = ProductoRepository(dao)

    val productos = repository.obtenerTodos().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val historialVentasFlow: StateFlow<List<VentaRegistro>> = ventasDao.obtenerTodas()
        .map { lista ->
            lista.map { ent ->
                VentaRegistro(
                    id = ent.id,
                    resumenProductos = ent.resumenProductos,
                    totalArticulos = ent.totalArticulos,
                    total = ent.total,
                    pagoCliente = ent.pagoCliente,
                    cambio = ent.cambio,
                    metodoPago = ent.metodoPago,
                    cliente = ent.cliente
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val historialVentas: List<VentaRegistro>
        get() = historialVentasFlow.value

    val cuentasFiadas: StateFlow<List<CuentaFiadaEntidad>> = cuentasFiadasDao.obtenerTodas()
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
        lista.add(File(getApplication<Application>().filesDir, "respaldo_punto_venta.json"))
        val externo = getApplication<Application>().getExternalFilesDir(null)
        if (externo != null) {
            lista.add(File(externo, "respaldo_punto_venta.json"))
        }
        return lista
    }

    private suspend fun exportarRespaldoSeguro() = withContext(Dispatchers.IO) {
        try {
            val prods = repository.obtenerTodos().first()
            val ventas = ventasDao.obtenerTodasSnapshot()
            val fiados = cuentasFiadasDao.obtenerTodasSnapshot()

            val root = JSONObject()

            val arrProds = JSONArray()
            for (p in prods) {
                arrProds.put(
                    JSONObject().apply {
                        put("nombre", p.nombre)
                        put("descripcion", p.descripcion)
                        put("precio", p.precio)
                        put("existencia", p.existencia)
                        put("categoria", p.categoria)
                        put("surtidorNombre", p.surtidorNombre)
                        put("fotoUri", p.fotoUri)
                    }
                )
            }
            root.put("productos", arrProds)

            val arrVentas = JSONArray()
            for (v in ventas) {
                arrVentas.put(
                    JSONObject().apply {
                        put("resumenProductos", v.resumenProductos)
                        put("totalArticulos", v.totalArticulos)
                        put("total", v.total)
                        put("pagoCliente", v.pagoCliente)
                        put("cambio", v.cambio)
                        put("metodoPago", v.metodoPago)
                        put("cliente", v.cliente)
                    }
                )
            }
            root.put("ventas", arrVentas)

            val arrFiados = JSONArray()
            for (f in fiados) {
                arrFiados.put(
                    JSONObject().apply {
                        put("cliente", f.cliente)
                        put("detalleProductos", f.detalleProductos)
                        put("totalOriginal", f.totalOriginal)
                        put("saldoPendiente", f.saldoPendiente)
                    }
                )
            }
            root.put("cuentas_fiadas", arrFiados)

            val textoJson = root.toString()
            for (archivo in archivosRespaldo()) {
                archivo.parentFile?.mkdirs()
                archivo.writeText(textoJson, Charsets.UTF_8)
            }
        } catch (_: Exception) {
        }
    }

    private suspend fun restaurarSiEstaVacio() = withContext(Dispatchers.IO) {
        try {
            val actuales = repository.obtenerTodos().first()
            val ventasActuales = ventasDao.obtenerTodasSnapshot()
            val fiadosActuales = cuentasFiadasDao.obtenerTodasSnapshot()
            if (actuales.isNotEmpty() || ventasActuales.isNotEmpty() || fiadosActuales.isNotEmpty()) {
                return@withContext
            }

            val archivoExistente = archivosRespaldo().firstOrNull { it.exists() && it.length() > 0L }
                ?: return@withContext

            val root = JSONObject(archivoExistente.readText(Charsets.UTF_8))

            val arrProds = root.optJSONArray("productos") ?: JSONArray()
            for (i in 0 until arrProds.length()) {
                val obj = arrProds.getJSONObject(i)
                repository.insertar(
                    Producto(
                        nombre = obj.optString("nombre", ""),
                        descripcion = obj.optString("descripcion", ""),
                        precio = obj.optDouble("precio", 0.0),
                        existencia = obj.optInt("existencia", 0),
                        categoria = obj.optString("categoria", ""),
                        surtidorNombre = obj.optString("surtidorNombre", ""),
                        fotoUri = obj.optString("fotoUri", "")
                    )
                )
            }

            val arrVentas = root.optJSONArray("ventas") ?: JSONArray()
            for (i in 0 until arrVentas.length()) {
                val obj = arrVentas.getJSONObject(i)
                ventasDao.insertar(
                    VentaEntidad(
                        resumenProductos = obj.optString("resumenProductos", ""),
                        totalArticulos = obj.optInt("totalArticulos", 0),
                        total = obj.optDouble("total", 0.0),
                        pagoCliente = obj.optDouble("pagoCliente", 0.0),
                        cambio = obj.optDouble("cambio", 0.0),
                        metodoPago = obj.optString("metodoPago", "Efectivo"),
                        cliente = obj.optString("cliente", "")
                    )
                )
            }

            val arrFiados = root.optJSONArray("cuentas_fiadas") ?: JSONArray()
            for (i in 0 until arrFiados.length()) {
                val obj = arrFiados.getJSONObject(i)
                cuentasFiadasDao.insertar(
                    CuentaFiadaEntidad(
                        cliente = obj.optString("cliente", ""),
                        detalleProductos = obj.optString("detalleProductos", ""),
                        totalOriginal = obj.optDouble("totalOriginal", 0.0),
                        saldoPendiente = obj.optDouble("saldoPendiente", 0.0)
                    )
                )
            }
        } catch (_: Exception) {
        }
    }

    fun guardar(producto: Producto, alGuardar: () -> Unit) {
        viewModelScope.launch {
            if (producto.id == 0) {
                repository.insertar(producto)
            } else {
                repository.actualizar(producto)
            }
            exportarRespaldoSeguro()
            alGuardar()
        }
    }

    fun eliminar(producto: Producto) {
        viewModelScope.launch {
            repository.eliminar(producto)
            exportarRespaldoSeguro()
        }
    }

    fun registrarVenta(
        carrito: List<ItemCarrito>,
        pagoCliente: Double = 0.0,
        cambio: Double = 0.0,
        metodoPago: String = "Efectivo",
        cliente: String = "",
        totalConDescuento: Double? = null,
        registrarFiado: Boolean = false,
        abonoInicial: Double = 0.0,
        alTerminar: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            for (item in carrito) {
                if (item.cantidad <= 0 || item.cantidad > item.producto.existencia) {
                    alTerminar(false)
                    return@launch
                }
            }

            var totalBruto = 0.0
            var totalPiezas = 0
            val partesResumen = mutableListOf<String>()

            for (item in carrito) {
                val nuevaExistencia = item.producto.existencia - item.cantidad
                val productoActualizado = item.producto.copy(existencia = nuevaExistencia)
                repository.actualizar(productoActualizado)

                totalBruto = totalBruto + (item.producto.precio * item.cantidad)
                totalPiezas = totalPiezas + item.cantidad
                partesResumen.add("${item.cantidad}x ${item.producto.nombre}")
            }

            val totalFinal = totalConDescuento ?: totalBruto
            val resumenTexto = partesResumen.joinToString(", ")

            ventasDao.insertar(
                VentaEntidad(
                    resumenProductos = resumenTexto,
                    totalArticulos = totalPiezas,
                    total = totalFinal,
                    pagoCliente = pagoCliente,
                    cambio = cambio,
                    metodoPago = metodoPago,
                    cliente = cliente
                )
            )

            if (registrarFiado && cliente.isNotBlank()) {
                val abonoValido = if (abonoInicial > totalFinal) totalFinal else abonoInicial
                val deudaRestante = if (totalFinal - abonoValido > 0.0) totalFinal - abonoValido else 0.0
                cuentasFiadasDao.insertar(
                    CuentaFiadaEntidad(
                        cliente = cliente.trim(),
                        detalleProductos = resumenTexto,
                        totalOriginal = totalFinal,
                        saldoPendiente = deudaRestante
                    )
                )
            }

            exportarRespaldoSeguro()
            alTerminar(true)
        }
    }

    fun abonarCuentaFiada(cuenta: CuentaFiadaEntidad, montoAbonar: Double) {
        if (montoAbonar <= 0.0) return
        viewModelScope.launch {
            val nuevoSaldo = if (cuenta.saldoPendiente - montoAbonar > 0.0) {
                cuenta.saldoPendiente - montoAbonar
            } else {
                0.0
            }
            cuentasFiadasDao.actualizar(
                cuenta.copy(saldoPendiente = nuevoSaldo)
            )
            exportarRespaldoSeguro()
        }
    }
}
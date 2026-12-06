package org.utl.ldsm406_puntoventa.data.producto

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.utl.ldsm406_puntoventa.data.AppDatabase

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
    val cambio: Double
)

class ProductoViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val dao = AppDatabase
        .obtenerInstancia(application)
        .productoDao()

    private val repository = ProductoRepository(dao)

    val productos = repository.obtenerTodos().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    var historialVentas by mutableStateOf(listOf<VentaRegistro>())
        private set

    fun guardar(producto: Producto, alGuardar: () -> Unit) {
        viewModelScope.launch {
            if (producto.id == 0) {
                repository.insertar(producto)
            } else {
                repository.actualizar(producto)
            }
            alGuardar()
        }
    }

    fun eliminar(producto: Producto) {
        viewModelScope.launch {
            repository.eliminar(producto)
        }
    }

    fun registrarVenta(
        carrito: List<ItemCarrito>,
        pagoCliente: Double = 0.0,
        cambio: Double = 0.0,
        alTerminar: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            for (item in carrito) {
                if (item.cantidad <= 0 || item.cantidad > item.producto.existencia) {
                    alTerminar(false)
                    return@launch
                }
            }

            var totalVenta = 0.0
            var totalPiezas = 0
            val partesResumen = mutableListOf<String>()

            for (item in carrito) {
                val nuevaExistencia = item.producto.existencia - item.cantidad
                val productoActualizado = item.producto.copy(existencia = nuevaExistencia)
                repository.actualizar(productoActualizado)

                totalVenta = totalVenta + (item.producto.precio * item.cantidad)
                totalPiezas = totalPiezas + item.cantidad
                partesResumen.add("${item.cantidad}x ${item.producto.nombre}")
            }

            val nuevaVenta = VentaRegistro(
                id = historialVentas.size + 1,
                resumenProductos = partesResumen.joinToString(", "),
                totalArticulos = totalPiezas,
                total = totalVenta,
                pagoCliente = pagoCliente,
                cambio = cambio
            )
            historialVentas = listOf(nuevaVenta) + historialVentas

            alTerminar(true)
        }
    }
}
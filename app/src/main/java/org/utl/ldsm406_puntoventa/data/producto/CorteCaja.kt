package org.utl.ldsm406_puntoventa.data.producto

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CorteCaja(
    val id: Int,
    val fechaHora: String = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()),
    val totalTickets: Int,
    val totalArticulos: Int,
    val totalEfectivo: Double,
    val totalFiado: Double,
    val totalVendido: Double,
    val efectivoContado: Double,
    val diferencia: Double, // positivo = sobrante, negativo = faltante, 0 = exacto
    val nota: String = ""
)
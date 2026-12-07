package org.utl.ldsm406_puntoventa.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import org.utl.ldsm406_puntoventa.data.producto.Producto
import org.utl.ldsm406_puntoventa.data.producto.ProductosDAO
import org.utl.ldsm406_puntoventa.data.surtidor.Surtidor
import org.utl.ldsm406_puntoventa.data.surtidor.SurtidoresDAO
import org.utl.ldsm406_puntoventa.data.usuario.Usuario
import org.utl.ldsm406_puntoventa.data.usuario.UsuariosDAO

@Entity(tableName = "ventas_historial")
data class VentaEntidad(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val resumenProductos: String,
    val totalArticulos: Int,
    val total: Double,
    val pagoCliente: Double,
    val cambio: Double,
    val metodoPago: String = "Efectivo",
    val cliente: String = ""
)

@Entity(tableName = "cuentas_fiadas")
data class CuentaFiadaEntidad(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cliente: String,
    val detalleProductos: String,
    val totalOriginal: Double,
    val saldoPendiente: Double
)

@Dao
interface VentasDAO {
    @Query("SELECT * FROM ventas_historial ORDER BY id DESC")
    fun obtenerTodas(): Flow<List<VentaEntidad>>

    @Query("SELECT * FROM ventas_historial ORDER BY id ASC")
    suspend fun obtenerTodasSnapshot(): List<VentaEntidad>

    @Insert
    suspend fun insertar(venta: VentaEntidad): Long
}

@Dao
interface CuentasFiadasDAO {
    @Query("SELECT * FROM cuentas_fiadas ORDER BY id DESC")
    fun obtenerTodas(): Flow<List<CuentaFiadaEntidad>>

    @Query("SELECT * FROM cuentas_fiadas ORDER BY id ASC")
    suspend fun obtenerTodasSnapshot(): List<CuentaFiadaEntidad>

    @Insert
    suspend fun insertar(cuenta: CuentaFiadaEntidad): Long

    @Update
    suspend fun actualizar(cuenta: CuentaFiadaEntidad)
}

@Database(
    entities = [
        Producto::class,
        Usuario::class,
        Surtidor::class,
        VentaEntidad::class,
        CuentaFiadaEntidad::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productoDao(): ProductosDAO
    abstract fun usuarioDao(): UsuariosDAO
    abstract fun surtidorDao(): SurtidoresDAO
    abstract fun ventasDao(): VentasDAO
    abstract fun cuentasFiadasDao(): CuentasFiadasDAO

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS ventas_historial (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        resumenProductos TEXT NOT NULL,
                        totalArticulos INTEGER NOT NULL,
                        total REAL NOT NULL,
                        pagoCliente REAL NOT NULL,
                        cambio REAL NOT NULL,
                        metodoPago TEXT NOT NULL DEFAULT 'Efectivo',
                        cliente TEXT NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cuentas_fiadas (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        cliente TEXT NOT NULL,
                        detalleProductos TEXT NOT NULL,
                        totalOriginal REAL NOT NULL,
                        saldoPendiente REAL NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun obtenerInstancia(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "punto_venta_db"
                )
                    .addMigrations(MIGRATION_4_5)
                    .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
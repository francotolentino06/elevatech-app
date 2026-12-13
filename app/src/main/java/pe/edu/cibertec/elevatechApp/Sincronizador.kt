package pe.edu.cibertec.elevatechApp

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Base64
import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executors
import pe.edu.cibertec.elevatechApp.db.InspeccionDao
import pe.edu.cibertec.elevatechApp.retrofit.ClienteElevaTechRetrofit
import pe.edu.cibertec.elevatechApp.retrofit.request.*

object Sincronizador {
    private const val JOB_ID = 5080
    private val cola = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun programar(contexto: Context) {
        val tarea = JobInfo.Builder(JOB_ID, ComponentName(contexto, SincronizacionJobService::class.java))
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .setBackoffCriteria(30000, JobInfo.BACKOFF_POLICY_EXPONENTIAL)
            .setPersisted(true)
            .build()
        contexto.getSystemService(JobScheduler::class.java).schedule(tarea)
    }

    fun ejecutar(contexto: Context, terminar: (Boolean, String) -> Unit) {
        val contextoApp = contexto.applicationContext
        cola.execute {
            var exito = true
            var mensaje = "Sincronización completada"
            try {
                if (Sesion.token(contextoApp).isBlank()) {
                    throw IllegalStateException("Inicia sesión para sincronizar")
                }
                val dao = InspeccionDao(contextoApp)
                val resultado = dao.listarBorradores()
                if (!resultado.ok) {
                    throw IllegalStateException("No se pudo leer la cola local")
                }
                val pendientes = ColaSincronizacion.pendientes(resultado.dato ?: emptyList())
                if (pendientes.isEmpty()) {
                    mensaje = "No hay inspecciones pendientes por sincronizar"
                }
                for (borrador in pendientes) {
                    val inspeccion = dao.obtenerPorOrden(borrador.idOrden).dato
                        ?: throw IllegalStateException("No se pudo leer la inspección")
                    val rutas = dao.listarEvidencias(inspeccion.id)
                    if (!rutas.ok) {
                        throw IllegalStateException("No se pudieron leer las fotos")
                    }
                    val fotos = (rutas.dato ?: emptyList()).map { ruta ->
                        val archivo = File(ruta)
                        if (!archivo.exists() || archivo.length() > 2 * 1024 * 1024) {
                            throw IllegalStateException("Revisa las fotos del borrador")
                        }
                        EvidenciaRequest(
                            archivo.name,
                            Base64.encodeToString(archivo.readBytes(), Base64.NO_WRAP)
                        )
                    }
                    val pedido = InspeccionRequest(
                        inspeccion.idOrden,
                        inspeccion.fechaHora,
                        inspeccion.observaciones,
                        inspeccion.items.map {
                            ItemInspeccionRequest(it.nombreItem, it.resultado, it.observacion)
                        },
                        fotos
                    )
                    val respuesta = ClienteElevaTechRetrofit.retrofitElevaTechService
                        .sincronizarInspeccion(pedido)
                        .execute()

                    if (!respuesta.isSuccessful) {
                        val detalleApi = extraerMensajeError(respuesta.errorBody()?.string())
                        val textoError = when {
                            respuesta.code() == 401 -> "La sesión venció; inicia sesión nuevamente"
                            !detalleApi.isNullOrBlank() -> "$detalleApi (HTTP ${respuesta.code()})"
                            else -> "No se pudo sincronizar (HTTP ${respuesta.code()}). El borrador se conserva"
                        }
                        throw IllegalStateException(textoError)
                    }
                    if (!dao.marcarSincronizada(inspeccion.id)) {
                        throw IllegalStateException("No se pudo confirmar la sincronización local")
                    }
                }
            } catch (e: Exception) {
                exito = false
                mensaje = e.message ?: "Sin conexión; se reintentará"
            }
            mainHandler.post {
                terminar(exito, mensaje)
            }
        }
    }

    private fun extraerMensajeError(cuerpoError: String?): String? {
        if (cuerpoError.isNullOrBlank()) return null
        return try {
            JSONObject(cuerpoError).optString("mensaje").takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }
}
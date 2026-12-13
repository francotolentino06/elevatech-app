package pe.edu.cibertec.elevatechApp

import android.content.Context

/**
 * Sesión del técnico en SharedPreferences (archivo "sesion").
 * Solo se guardan idTecnico y nombre; la clave nunca se guarda en el celular.
 */
object Sesion {

    private const val ARCHIVO = "sesion"
    private const val CLAVE_ID_TECNICO = "idTecnico"
    private const val CLAVE_ULTIMO_TECNICO = "ultimoIdTecnico"
    private const val CLAVE_NOMBRE = "nombre"
    private const val CLAVE_ACTUALIZAR_ORDENES = "actualizarOrdenesPendiente"
    private const val SIN_SESION = -1

    fun guardar(context: Context, idTecnico: Int, nombre: String, token: String = "") {
        context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE).edit()
            .putString("token", token)
            .putInt(CLAVE_ID_TECNICO, idTecnico)
            .putInt(CLAVE_ULTIMO_TECNICO, idTecnico)
            .putString(CLAVE_NOMBRE, nombre)
            .apply()
    }

    fun haySesion(context: Context): Boolean {
        return idTecnico(context) != SIN_SESION
    }

    /** Id del técnico con sesión iniciada, o -1 si no hay sesión. */
    fun idTecnico(context: Context): Int {
        return context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
            .getInt(CLAVE_ID_TECNICO, SIN_SESION)
    }

    /** Último técnico que usó este dispositivo (sirve para detectar cambio de usuario). */
    fun ultimoIdTecnico(context: Context): Int {
        return context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
            .getInt(CLAVE_ULTIMO_TECNICO, SIN_SESION)
    }

    fun token(context: Context): String =
        context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE).getString("token", "") ?: ""

    fun nombre(context: Context): String {
        return context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
            .getString(CLAVE_NOMBRE, "") ?: ""
    }

    fun marcarActualizacionPendiente(context: Context) {
        context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE).edit()
            .putBoolean(CLAVE_ACTUALIZAR_ORDENES, true)
            .apply()
    }

    fun consumirActualizacionPendiente(context: Context): Boolean {
        val prefs = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        val pendiente = prefs.getBoolean(CLAVE_ACTUALIZAR_ORDENES, false)
        if (pendiente) {
            prefs.edit().putBoolean(CLAVE_ACTUALIZAR_ORDENES, false).apply()
        }
        return pendiente
    }

    /** Cerrar sesión: borra solo la sesión activa. */
    fun borrar(context: Context) {
        context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE).edit()
            .remove("token")
            .remove(CLAVE_ID_TECNICO)
            .remove(CLAVE_NOMBRE)
            .remove(CLAVE_ACTUALIZAR_ORDENES)
            .apply()
    }
}
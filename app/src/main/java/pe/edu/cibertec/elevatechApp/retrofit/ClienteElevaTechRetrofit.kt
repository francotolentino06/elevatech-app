package pe.edu.cibertec.elevatechApp.retrofit

import okhttp3.OkHttpClient
import pe.edu.cibertec.elevatechApp.retrofit.api.IElevaTechService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ClienteElevaTechRetrofit {

    /**
     * URL base de la API de ElevaTech en producción (Azure App Service).
     * Retrofit requiere que termine siempre con barra diagonal "/".
     */

    private const val URL_BASE = "https://elevatech-api-2026-fre3adfngtauc3au.chilecentral-01.azurewebsites.net/"

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { cadena ->
            val token = pe.edu.cibertec.elevatechApp.Sesion.token(pe.edu.cibertec.elevatechApp.ElevaTechApplication.instancia)
            val pedido = cadena.request().newBuilder()
            if (token.isNotBlank()) pedido.header("Authorization", "Bearer " + token)
            cadena.proceed(pedido.build())
        }
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private fun buildRetrofit() = Retrofit.Builder()
        .baseUrl(URL_BASE)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val retrofitElevaTechService: IElevaTechService by lazy {
        buildRetrofit().create(IElevaTechService::class.java)
    }
}
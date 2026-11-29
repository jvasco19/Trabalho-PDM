package com.example.sobrazero.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Configura OkHttp, Retrofit e Gson e cria a ProductApi pronta a usar */
object ApiClient {
    // TODO: trocar o placeholder por um email do projeto ou pelo link do repositorio
    private const val USER_AGENT = "SobraZero/1.0 (EMAIL_DO_PROJETO@gmail.com)"
    private const val BASE_URL = "https://world.openfoodfacts.org/"

    private val http = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", USER_AGENT)
                .build()
            chain.proceed(request)
        }
        .build()

    val api: ProductApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProductApi::class.java)
    }
}
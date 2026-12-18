
package com.example.lab3.network

import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object ApiClient {

    private const val BASE_URL =
        "https://expense-tracker-db.vercel.app/"

    private const val DB_NAME = "5d18ac2a-3a24-43af-a5cb-e306ac320b9e"

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val dbInterceptor = Interceptor { chain ->
        val request = chain.request()
            .newBuilder()
            .addHeader("X-DB-NAME", DB_NAME)
            .build()

        chain.proceed(request)
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(dbInterceptor)
        .build()

    private val contentType = "application/json".toMediaType()

    val expenseApi: ExpenseApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(
                json.asConverterFactory(contentType)
            )
            .build()
            .create(ExpenseApi::class.java)
    }
}

package com.example.hooligan.data

import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ExpenseApiService {

    @GET("expenses")
    suspend fun getExpenses(): List<ExpenseDto>

    @GET("expenses/{id}")
    suspend fun getExpense(@Path("id") id: String): ExpenseDto

    @POST("expenses")
    suspend fun createExpense(@Body expense: ExpenseDto): ExpenseDto

    @PUT("expenses/{id}")
    suspend fun updateExpense(
        @Path("id") id: String,
        @Body expense: ExpenseDto
    ): ExpenseDto

    @DELETE("expenses/{id}")
    suspend fun deleteExpense(@Path("id") id: String)
}

object ExpenseApi {
    private const val BASE_URL = "https://expense-tracker-db.vercel.app/"
    private const val DB_NAME = "f294ba87-1d4e-4cc9-8987-94b5c7aaeba0"

    private val dbNameInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("X-DB-NAME", DB_NAME)
            .build()
        chain.proceed(request)
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(dbNameInterceptor)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val service: ExpenseApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ExpenseApiService::class.java)
    }
}

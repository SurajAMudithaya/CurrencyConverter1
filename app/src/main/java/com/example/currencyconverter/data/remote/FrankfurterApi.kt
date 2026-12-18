package com.example.currencyconverter.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class LatestRatesResponse(
    val amount: Double,
    val base: String,
    val date: String,
    val rates: Map<String, Double>
)

interface FrankfurterApi {
    @GET("v1/currencies")
    suspend fun currencies(): Map<String, String>

    @GET("v1/latest")
    suspend fun latest(@Query("base") base: String): LatestRatesResponse

    @GET("v1/{date}")
    suspend fun historical(
        @Path("date") date: String,
        @Query("from") base: String,
        @Query("to") quote: String
    ): LatestRatesResponse
}

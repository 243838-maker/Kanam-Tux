package com.example.myapplication.data.network

import com.example.myapplication.model.RiskData
import retrofit2.Response
import retrofit2.http.GET

interface ApiService {
    @GET("risks") // Ajusta el endpoint según tu API
    suspend fun getRiskData(): Response<List<RiskData>>
}

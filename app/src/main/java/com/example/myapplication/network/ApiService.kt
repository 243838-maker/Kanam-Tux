package com.example.myapplication.network

import com.example.myapplication.model.RiskData
import retrofit2.Response
import retrofit2.http.GET

interface ApiService {
    @GET("risks")
    suspend fun getRiskData(): Response<List<RiskData>>
    
    // Agrega más endpoints aquí según necesites
}

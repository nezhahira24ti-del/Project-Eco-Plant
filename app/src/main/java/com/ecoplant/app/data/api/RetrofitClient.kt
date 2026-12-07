package com.ecoplant.app.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val PROJECT_REF = "pjpyszlscglujouyswzp"

    const val BASE_URL = "https://pjpyszlscglujouyswzp.supabase.co/rest/v1/"

    const val API_KEY = "sb_publishable_Mmqhq_zF9daD5X9jLtn7eg_lyevj1ws"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

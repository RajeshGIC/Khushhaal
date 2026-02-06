package com.field.app.Project.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

 //   private const val BASE_URL = "https://khushhaal.globalinfocloud.in/"
    private const val BASE_URL = "https://test.globalinfocloud.in/khushhaal/"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

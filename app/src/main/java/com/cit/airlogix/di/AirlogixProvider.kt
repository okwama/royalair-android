package com.cit.airlogix.di

import android.content.Context
import com.cit.airlogix.BuildConfig
import com.cit.airlogix.data.local.SessionManager
import com.cit.airlogix.data.remote.AirlogixApiService
import com.cit.airlogix.data.repository.AirlogixRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AirlogixProvider {
    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            // Only log bodies in debug builds; disable for release to protect PII and tokens.
            level = if (BuildConfig.HTTP_LOG_BODY) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .build()
    }

    private val apiService: AirlogixApiService by lazy {
        Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(AirlogixApiService::class.java)
    }

    // SessionManager requires Context — initialized from Application
    lateinit var sessionManager: SessionManager
        private set

    lateinit var repository: AirlogixRepository
        private set

    fun init(context: Context) {
        if (!::sessionManager.isInitialized) {
            sessionManager = SessionManager(context.applicationContext)
            repository = AirlogixRepository(apiService, sessionManager)
        }
    }
}

package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferences
import com.example.data.remote.EspnApiService
import com.example.data.repository.MatchesRepository
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

class AppContainer(context: Context) {
  private val appContext = context.applicationContext

  private val okHttpClient: OkHttpClient by lazy {
    val logging = HttpLoggingInterceptor().apply {
      level = HttpLoggingInterceptor.Level.BASIC
    }
    OkHttpClient.Builder()
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(20, TimeUnit.SECONDS)
      .addInterceptor { chain ->
        val req = chain.request().newBuilder()
          .header("User-Agent", "MubasherSportAndroid/1.0")
          .build()
        chain.proceed(req)
      }
      .addInterceptor(logging)
      .build()
  }

  private val espnApi: EspnApiService by lazy {
    Retrofit.Builder()
      .baseUrl("https://site.api.espn.com/")
      .client(okHttpClient)
      .build()
      .create(EspnApiService::class.java)
  }

  private val database: AppDatabase by lazy {
    Room.databaseBuilder(appContext, AppDatabase::class.java, "mubasher_sport.db")
      .fallbackToDestructiveMigration(dropAllTables = true)
      .build()
  }

  val userPreferences: UserPreferences by lazy {
    UserPreferences(appContext)
  }

  val matchesRepository: MatchesRepository by lazy {
    MatchesRepository(
      api = espnApi,
      okHttpClient = okHttpClient,
      favoriteDao = database.favoriteMatchDao(),
      channelDao = database.streamChannelDao(),
    )
  }
}

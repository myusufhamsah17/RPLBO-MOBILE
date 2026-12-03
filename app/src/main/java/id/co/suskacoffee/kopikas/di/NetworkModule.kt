package id.co.suskacoffee.kopikas.di

import id.co.suskacoffee.kopikas.BuildConfig
import id.co.suskacoffee.kopikas.data.remote.AuthSessionStore
import id.co.suskacoffee.kopikas.data.remote.api.*
import id.co.suskacoffee.kopikas.data.remote.dto.RefreshTokenRequest
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.HttpException
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder().create()

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }

    @Provides
    @Singleton
    @AuthOkHttp
    fun provideAuthOkHttpClient(
        logging: HttpLoggingInterceptor
    ): OkHttpClient {
        val apiKeyInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
                .build()
            chain.proceed(request)
        }
        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .addInterceptor(apiKeyInterceptor)
            .build()
    }

    @Provides
    @Singleton
    @RestOkHttp
    fun provideRestOkHttpClient(
        logging: HttpLoggingInterceptor,
        sessionStore: AuthSessionStore,
        authApiProvider: Provider<AuthApi>
    ): OkHttpClient {
        val apiKeyInterceptor = Interceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
                .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
                .removeHeader("Authorization")
            sessionStore.current()?.let { tokens ->
                requestBuilder.header("Authorization", "Bearer ${tokens.accessToken}")
            }
            chain.proceed(requestBuilder.build())
        }
        val sessionAuthenticator = Authenticator { _, response ->
            if (responseCount(response) >= 2) {
                return@Authenticator null
            }
            val tokens = sessionStore.current() ?: return@Authenticator null
            val requestToken = response.request.header("Authorization")
                ?.removePrefix("Bearer ")
            if (requestToken != null && requestToken != tokens.accessToken) {
                return@Authenticator response.request.newBuilder()
                    .header("Authorization", "Bearer ${tokens.accessToken}")
                    .build()
            }

            try {
                val refreshed = runBlocking {
                    authApiProvider.get().refresh(RefreshTokenRequest(tokens.refreshToken))
                        .also { sessionStore.update(it) }
                }
                response.request.newBuilder()
                    .header("Authorization", "Bearer ${refreshed.accessToken}")
                    .build()
            } catch (exception: Exception) {
                if (exception is HttpException && exception.code() in 400..499) {
                    runBlocking { sessionStore.clear() }
                }
                throw IOException("Sesi Supabase berakhir dan tidak dapat diperbarui.", exception)
            }
        }
        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .addInterceptor(apiKeyInterceptor)
            .authenticator(sessionAuthenticator)
            .build()
    }

    @Provides
    @Singleton
    @AuthRetrofit
    fun provideAuthRetrofitForApi(
        @AuthOkHttp client: OkHttpClient,
        gson: Gson
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl("${BuildConfig.SUPABASE_URL}/auth/v1/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    @RestRetrofit
    fun provideRestRetrofit(
        @RestOkHttp client: OkHttpClient,
        gson: Gson
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl("${BuildConfig.SUPABASE_URL}/rest/v1/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    @StorageRetrofit
    fun provideStorageRetrofit(
        @RestOkHttp client: OkHttpClient,
        gson: Gson
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl("${BuildConfig.SUPABASE_URL}/storage/v1/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    @PrayerRetrofit
    fun providePrayerRetrofit(
        logging: HttpLoggingInterceptor,
        gson: Gson
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://api.aladhan.com/v1/")
            .client(OkHttpClient.Builder().addInterceptor(logging).build())
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    @FunctionRetrofit
    fun provideFunctionRetrofit(
        @RestOkHttp client: OkHttpClient,
        gson: Gson
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl("${BuildConfig.SUPABASE_URL}/functions/v1/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    fun provideAuthApi(@AuthRetrofit retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideProductApi(@RestRetrofit retrofit: Retrofit): ProductApi =
        retrofit.create(ProductApi::class.java)

    @Provides
    @Singleton
    fun provideMaterialApi(@RestRetrofit retrofit: Retrofit): MaterialApi =
        retrofit.create(MaterialApi::class.java)

    @Provides
    @Singleton
    fun providePosApi(@RestRetrofit retrofit: Retrofit): PosApi =
        retrofit.create(PosApi::class.java)

    @Provides
    @Singleton
    fun provideProfileStorageApi(@StorageRetrofit retrofit: Retrofit): ProfileStorageApi =
        retrofit.create(ProfileStorageApi::class.java)

    @Provides
    @Singleton
    fun provideOrderApi(@RestRetrofit retrofit: Retrofit): OrderApi =
        retrofit.create(OrderApi::class.java)

    @Provides
    @Singleton
    fun provideCashClosingApi(@RestRetrofit retrofit: Retrofit): CashClosingApi =
        retrofit.create(CashClosingApi::class.java)

    @Provides
    @Singleton
    fun provideDriverLocationApi(@RestRetrofit retrofit: Retrofit): DriverLocationApi =
        retrofit.create(DriverLocationApi::class.java)

    @Provides
    @Singleton
    fun providePrayerApi(@PrayerRetrofit retrofit: Retrofit): PrayerApi =
        retrofit.create(PrayerApi::class.java)

    @Provides
    @Singleton
    fun provideQrisApi(@FunctionRetrofit retrofit: Retrofit): QrisApi =
        retrofit.create(QrisApi::class.java)

    private fun responseCount(response: Response): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }
}

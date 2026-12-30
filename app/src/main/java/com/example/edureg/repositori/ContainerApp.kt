package com.example.edureg.repositori

import android.app.Application
import android.content.Context
import com.example.edureg.modeldata.RefreshRequest
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val sessionManager: SessionManager
    val repositoryAuth: RepositoryAuth
    val repositoryInfoPpdb: RepositoryInfoPpdb
    val repositoryPendaftaran: RepositoryPendaftaran
    val repositoryAdmin: RepositoryAdmin
}

class DefaultContainerApp(context: Context) : ContainerApp {
    override val sessionManager: SessionManager = SessionManager(context.applicationContext)

    @Volatile
    private var cachedUrl: String? = null

    @Volatile
    private var cachedApi: EduRegApiService? = null

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val token = sessionManager.getAccessToken()
        val builder = original.newBuilder()
        if (!token.isNullOrBlank() && original.header("Authorization") == null) {
            builder.header("Authorization", "Bearer $token")
        }
        chain.proceed(builder.build())
    }

    private val tokenAuthenticator = object : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            if (responseCount(response) >= 2) return null
            val path = response.request.url.encodedPath
            if (path.endsWith("/auth/login") || path.endsWith("/auth/refresh")) return null

            val refreshToken = sessionManager.getRefreshToken() ?: return null
            synchronized(this) {
                val currentToken = sessionManager.getAccessToken()
                val reqToken = response.request.header("Authorization")?.removePrefix("Bearer ")?.trim()
                if (!currentToken.isNullOrBlank() && currentToken != reqToken) {
                    return response.request.newBuilder()
                        .header("Authorization", "Bearer $currentToken")
                        .build()
                }
                val refreshCall = getApiService().refreshTokenSync(RefreshRequest(refreshToken))
                val refreshRes = runCatching { refreshCall.execute() }.getOrNull()
                val newAccess = refreshRes?.body()?.data?.accessToken
                if (!newAccess.isNullOrBlank()) {
                    sessionManager.updateAccessToken(newAccess)
                    return response.request.newBuilder()
                        .header("Authorization", "Bearer $newAccess")
                        .build()
                } else {
                    sessionManager.clearSession()
                    return null
                }
            }
        }

        private fun responseCount(response: Response): Int {
            var res: Response? = response
            var count = 1
            while (res?.priorResponse != null) {
                count++
                res = res.priorResponse
            }
            return count
        }
    }

    @Volatile
    private var preferLoopbackFallback = false

    private val emulatorLoopbackFallbackInterceptor = Interceptor { chain ->
        val original = chain.request()
        val host = original.url.host
        if (host == "10.0.2.2") {
            if (preferLoopbackFallback) {
                val loopbackUrl = original.url.newBuilder().host("127.0.0.1").build()
                return@Interceptor chain.proceed(original.newBuilder().url(loopbackUrl).build())
            }
            try {
                return@Interceptor chain.withConnectTimeout(2500, TimeUnit.MILLISECONDS).proceed(original)
            } catch (e: java.io.IOException) {
                val loopbackUrl = original.url.newBuilder().host("127.0.0.1").build()
                val res = chain.proceed(original.newBuilder().url(loopbackUrl).build())
                preferLoopbackFallback = true
                return@Interceptor res
            }
        }
        chain.proceed(original)
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(emulatorLoopbackFallbackInterceptor)
            .addInterceptor(logging)
            .authenticator(tokenAuthenticator)
            .build()
    }

    private fun getApiService(): EduRegApiService {
        val currentUrl = sessionManager.getBaseUrl()
        val existing = cachedApi
        if (existing != null && cachedUrl == currentUrl) {
            return existing
        }
        val created = Retrofit.Builder()
            .baseUrl(currentUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EduRegApiService::class.java)
        cachedUrl = currentUrl
        cachedApi = created
        return created
    }

    private val database: EduRegDatabase by lazy {
        EduRegDatabase.getInstance(context.applicationContext)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        NetworkRepositoryAuth(::getApiService, sessionManager)
    }

    override val repositoryInfoPpdb: RepositoryInfoPpdb by lazy {
        NetworkRepositoryInfoPpdb(::getApiService)
    }

    override val repositoryPendaftaran: RepositoryPendaftaran by lazy {
        NetworkRepositoryPendaftaran(
            context.applicationContext,
            ::getApiService,
            database.draftDao(),
            sessionManager
        )
    }

    override val repositoryAdmin: RepositoryAdmin by lazy {
        NetworkRepositoryAdmin(context.applicationContext, ::getApiService)
    }
}

class AplikasiEduReg : Application() {
    lateinit var container: ContainerApp
    override fun onCreate() {
        super.onCreate()
        this.container = DefaultContainerApp(this)
    }
}

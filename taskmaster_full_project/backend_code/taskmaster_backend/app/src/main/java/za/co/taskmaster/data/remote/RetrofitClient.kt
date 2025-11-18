package za.co.taskmaster.data.remote

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // CHANGE THIS TO YOUR DEPLOYED BACKEND URL
    // For Android Emulator (local testing):
    private const val BASE_URL = "http://10.0.2.2:3000/api/"

    // For real device on same WiFi network:
    // private const val BASE_URL = "http://192.168.1.XXX:3000/api/"  // Replace XXX with your computer's IP

    // For production (after deploying to Render):
    // private const val BASE_URL = "https://your-backend.onrender.com/api/"

    private val auth = FirebaseAuth.getInstance()

    // Interceptor to add Firebase Auth token to all requests
    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val token = getFirebaseToken()

        val request = if (token != null) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }

        chain.proceed(request)
    }

    // Get Firebase ID token synchronously
    private fun getFirebaseToken(): String? {
        return try {
            runBlocking {
                auth.currentUser?.getIdToken(false)?.await()?.token
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Logging interceptor for debugging (shows API requests/responses in Logcat)
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // OkHttp client with interceptors
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    // Retrofit instance
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // API Service instance
    val apiService: ApiService = retrofit.create(ApiService::class.java)
}
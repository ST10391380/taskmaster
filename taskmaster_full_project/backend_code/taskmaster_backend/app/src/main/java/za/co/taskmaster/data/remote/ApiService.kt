package za.co.taskmaster.data.remote

import retrofit2.Response
import retrofit2.http.*

data class TaskRequest(
    val title: String,
    val description: String?,
    val priority: String,
    val dueDate: Long?,
    val status: Boolean,
    val points: Int?,
    val category: String?
)

data class TaskResponse(
    val _id: String,
    val userId: String,
    val title: String,
    val description: String?,
    val priority: String,
    val dueDate: Long?,
    val status: Boolean,
    val points: Int?,
    val category: String?,
    val createdAt: String,
    val updatedAt: String
)

data class SettingsRequest(
    val language: String?,
    val biometricEnabled: Boolean?,
    val notificationsEnabled: Boolean?,
    val theme: String?
)

data class SettingsResponse(
    val userId: String,
    val language: String,
    val biometricEnabled: Boolean,
    val notificationsEnabled: Boolean,
    val theme: String,
    val updatedAt: String
)

data class UserProfileResponse(
    val message: String,
    val userId: String,
    val email: String,
    val settings: SettingsResponse
)

data class StatusUpdate(
    val status: Boolean
)

interface ApiService {

    // Auth
    @POST("auth/profile")
    suspend fun createUserProfile(): Response<UserProfileResponse>

    // Tasks
    @GET("tasks")
    suspend fun getTasks(): Response<List<TaskResponse>>

    @GET("tasks/{id}")
    suspend fun getTask(@Path("id") id: String): Response<TaskResponse>

    @POST("tasks")
    suspend fun createTask(@Body task: TaskRequest): Response<TaskResponse>

    @PUT("tasks/{id}")
    suspend fun updateTask(
        @Path("id") id: String,
        @Body task: TaskRequest
    ): Response<TaskResponse>

    @DELETE("tasks/{id}")
    suspend fun deleteTask(@Path("id") id: String): Response<Unit>

    @PATCH("tasks/{id}/status")
    suspend fun updateTaskStatus(
        @Path("id") id: String,
        @Body status: StatusUpdate
    ): Response<TaskResponse>

    // Settings
    @GET("settings")
    suspend fun getSettings(): Response<SettingsResponse>

    @PUT("settings")
    suspend fun updateSettings(@Body settings: SettingsRequest): Response<SettingsResponse>

    // Health
    @GET("health")
    suspend fun healthCheck(): Response<Map<String, Any>>
}
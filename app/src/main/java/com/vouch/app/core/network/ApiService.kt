// core/network/ApiService.kt
// Retrofit interface defining all API endpoints.

package com.vouch.app.core.network

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

// ─── Data classes for API responses ──────────────────────────────────────────

data class ApiResponse<T>(val success: Boolean, val data: T?, val message: String? = null, val error: String? = null)

data class LoginRequest(val supabase_token: String)
data class LoginResponse(val token: String, val user: UserDto)
data class UserDto(val id: String, val display_name: String, val email: String, val avatar_url: String?, val is_new: Boolean = false)
data class ProfileDto(
    val id: String,
    val display_name: String,
    val avatar_url: String?,
    val email: String,
    val timezone: String,
    val has_fcm_token: Boolean,
    val total_limit_seconds: Int? = null,
    val total_usage_seconds: Int? = null
)
data class UpdateProfileRequest(val display_name: String? = null, val avatar_url: String? = null, val timezone: String? = null)
data class FcmTokenRequest(val fcm_token: String)

data class LimitDto(val id: String, val type: String, val target_apps: List<String>, val daily_limit_seconds: Int, val active_days: List<Int>, val is_active: Boolean)
data class CreateLimitRequest(val type: String, val target_apps: List<String>, val daily_limit_seconds: Int, val active_days: List<Int>)

data class UnlockRequestDto(
    val id: String,
    val user_id: String,
    val photo_url: String,
    val message: String,
    val tags: List<String>,
    val status: String,
    val is_emergency: Boolean,
    val expires_at: String,
    val granted_seconds: Int,
    val created_at: String,
    val user: UserDto? = null,
    val votes: List<VoteDto>? = null
)
data class VoteDto(val id: String, val voter_id: String, val vote: String, val time_granted_seconds: Int, val comment: String?, val created_at: String)
data class CastVoteRequest(val vote: String, val time_granted_seconds: Int = 1800, val comment: String? = null)

data class FriendshipDto(val friendship_id: String, val role: String, val status: String, val since: String, val friend: UserDto)
data class PendingRequestDto(val id: String, val status: String, val requester: UserDto, val created_at: String)
data class SendFriendRequest(val receiver_id: String)
data class RespondFriendRequest(val action: String) // "accept" or "reject"

data class LeaderboardEntryDto(val rank: Int, val user_id: String, val display_name: String, val avatar_url: String?, val minutes_saved: Int, val unlock_count: Int, val streak_days: Int)

data class DeviceRegisterRequest(val fingerprint_hash: String, val fcm_token: String? = null)
data class HeartbeatRequest(val fingerprint_hash: String, val is_locked: Boolean, val locked_apps: List<String> = emptyList())
data class AckRequest(val command_id: String, val device_id: String)
data class UsageEvent(val app_id: String, val start_time: String, val end_time: String, val duration_seconds: Int)
data class UsageReportRequest(val events: List<UsageEvent>)
data class TamperEventRequest(val type: String, val details: String? = null)
data class TodayStatsDto(val total_limit_seconds: Int, val total_usage_seconds: Int)
data class UsageEventDto(
    val id: String,
    val type: String,
    val app_id: String,
    val start_time: String,
    val end_time: String?,
    val duration_seconds: Int,
    val details: String? = null,
    val reported_at: String
)

data class InviteResponse(val token: String, val invite_url: String, val expires_in: String)
data class ReportRequest(val subject_type: String, val subject_id: String, val reason: String)

// ─── Retrofit Interface ───────────────────────────────────────────────────────

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginResponse>>

    @POST("auth/fcm-token")
    suspend fun updateFcmToken(@Body body: FcmTokenRequest): Response<ApiResponse<Any>>

    @GET("users/me")
    suspend fun getMe(): Response<ApiResponse<ProfileDto>>

    @GET("users/stats/today")
    suspend fun getTodayStats(): Response<ApiResponse<TodayStatsDto>>

    @PATCH("users/me")
    suspend fun updateMe(@Body body: UpdateProfileRequest): Response<ApiResponse<ProfileDto>>

    @GET("limits")
    suspend fun getLimits(): Response<ApiResponse<List<LimitDto>>>

    @GET("limits/active")
    suspend fun getActiveLimits(): Response<ApiResponse<List<LimitDto>>>

    @POST("limits")
    suspend fun createLimit(@Body body: CreateLimitRequest): Response<ApiResponse<LimitDto>>

    @PATCH("limits/{limitId}")
    suspend fun updateLimit(@Path("limitId") id: String, @Body body: CreateLimitRequest): Response<ApiResponse<LimitDto>>

    @DELETE("limits/{limitId}")
    suspend fun deleteLimit(@Path("limitId") id: String): Response<ApiResponse<Any>>

    // Added: For notifying backend when a limit is exceeded
    @POST("limits/exceeded")
    suspend fun notifyLimitExceeded(@Body body: LimitExceededRequest): Response<ApiResponse<Any>>

    @Multipart
    @POST("unlock-requests")
    suspend fun createUnlockRequest(
        @Part photo: MultipartBody.Part,
        @Part("message") message: RequestBody,
        @Part("tags") tags: RequestBody,
        @Part("is_emergency") isEmergency: RequestBody
    ): Response<ApiResponse<UnlockRequestDto>>

    @GET("unlock-requests/incoming")
    suspend fun getIncomingRequests(): Response<ApiResponse<List<UnlockRequestDto>>>

    @GET("unlock-requests/mine")
    suspend fun getMyRequests(@Query("period") period: String = "week"): Response<ApiResponse<List<UnlockRequestDto>>>

    @GET("usage-events/mine")
    suspend fun getMyUsageEvents(@Query("period") period: String = "week"): Response<ApiResponse<List<UsageEventDto>>>

    @POST("votes/{requestId}")
    suspend fun castVote(@Path("requestId") id: String, @Body body: CastVoteRequest): Response<ApiResponse<VoteDto>>

    @GET("friends")
    suspend fun getFriends(): Response<ApiResponse<List<FriendshipDto>>>

    @GET("friends/pending")
    suspend fun getPendingRequests(): Response<ApiResponse<List<PendingRequestDto>>>

    @POST("friends/request")
    suspend fun sendFriendRequest(@Body body: SendFriendRequest): Response<ApiResponse<Any>>

    @PATCH("friends/{friendshipId}/respond")
    suspend fun respondToFriendRequest(@Path("friendshipId") id: String, @Body body: RespondFriendRequest): Response<ApiResponse<Any>>

    @DELETE("friends/{friendshipId}")
    suspend fun removeFriend(@Path("friendshipId") id: String): Response<ApiResponse<Any>>

    @POST("friends/invite")
    suspend fun createInviteLink(): Response<ApiResponse<InviteResponse>>

    @GET("friends/invite/{token}")
    suspend fun redeemInviteLink(@Path("token") token: String): Response<ApiResponse<Any>>

    @GET("leaderboard")
    suspend fun getLeaderboard(): Response<ApiResponse<List<LeaderboardEntryDto>>>

    @POST("device/register")
    suspend fun registerDevice(@Body body: DeviceRegisterRequest): Response<ApiResponse<Any>>

    @POST("device/heartbeat")
    suspend fun sendHeartbeat(@Body body: HeartbeatRequest): Response<ApiResponse<Any>>

    @POST("device/ack")
    suspend fun ackCommand(@Body body: AckRequest): Response<ApiResponse<Any>>

    @POST("device/usage")
    suspend fun reportUsage(@Body body: UsageReportRequest): Response<ApiResponse<Any>>

    @POST("device/tamper")
    suspend fun reportTamper(@Body body: TamperEventRequest): Response<ApiResponse<Any>>

    @POST("reports")
    suspend fun submitReport(@Body body: ReportRequest): Response<ApiResponse<Any>>
}

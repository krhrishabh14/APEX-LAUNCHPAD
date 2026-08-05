package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    suspend fun queryGemini(prompt: String, systemPrompt: String? = null): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return "Note: Gemini API key is not configured in Secrets panel. Here is automated offline career guidance:\n\n" +
                   generateOfflineFallback(prompt)
        }

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            ),
            systemInstruction = systemPrompt?.let {
                GeminiContent(parts = listOf(GeminiPart(text = it)))
            }
        )

        return try {
            val response = service.generateContent(apiKey, request)
            val replyText = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
            replyText ?: "No response received from Gemini."
        } catch (e: Exception) {
            "Error reaching AI Counsellor: ${e.localizedMessage ?: "Network error"}.\n\nOffline Guidance:\n" +
                   generateOfflineFallback(prompt)
        }
    }

    private fun generateOfflineFallback(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("resume") -> "Tier 1 Resume Strategy:\n1. Use Action Verbs (Architected, Engineered, Optimized, Scaled).\n2. Quantify results (e.g., 'Reduced API latency by 40% via Redis caching').\n3. Feature 2 deep proof-of-work projects on GitHub rather than 10 superficial tutorial apps."
            lower.contains("interview") || lower.contains("mock") -> "Tier 1 Interview Tip:\nAlways start with clarification questions before writing code or system designs. Outline trade-offs (Time vs Space complexity, Consistency vs Availability) to demonstrate senior-level thinking."
            lower.contains("cold") || lower.contains("email") || lower.contains("referral") -> "Tier 1 Outreach Rule:\nNever send generic 'Please give referral' messages. Send a 3-sentence email: 1) What specific project you built that matches their tech stack, 2) Link to live demo, 3) Request a 5-minute advice call."
            else -> "Tier 1 Career Accelerator Rule:\nFocus 70% of your time on building production-grade projects with real metrics (benchmarking, testing, deployment) and 30% on LeetCode Medium problem patterns."
        }
    }
}

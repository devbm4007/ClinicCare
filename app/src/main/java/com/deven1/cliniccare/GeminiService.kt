package com.deven1.cliniccare

// 🆕 V3: AI se baat karne wala poora saman ek file mein
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

// ---- Gemini ko BHEJNE wala JSON ka dhancha ----
// Format Gemini ka tay kiya hua hai: contents → parts → text
data class GeminiRequest(val contents: List<Content>)
data class Content(val parts: List<Part>)
data class Part(val text: String)

// ---- Gemini se AANE wale JSON ka dhancha ----
data class GeminiResponse(val candidates: List<Candidate>?)
data class Candidate(val content: Content?)

// ---- Retrofit interface (OmdbApi ka AI-avatar!) ----
interface GeminiApi {
    // @POST = data BHEJ kar jawab lena (@GET sirf maangta tha — naya!)
    // @Body = poora request JSON ban kar jayega
    @POST("v1beta/models/gemini-2.0-flash:generateContent")

    suspend fun analyze(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

// ---- Service object (OmdbService jaisa singleton) ----
object GeminiService {
    private val api: GeminiApi = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(GeminiApi::class.java)

    // Aasan helper: notes do → AI ka jawab (String) lo
    suspend fun analyzeRecord(recordType: String, notes: String): String {
        val prompt = """
            Tum ek medical assistant ho. Ye ek $recordType hai:
            "$notes"
            Ise aam aadmi ki HINDI/HINGLISH mein 3-4 saral lines mein samjhao.
            Koi ilaaj ya dawai suggest MAT karo — sirf samjhao.
        """.trimIndent()

        val response = api.analyze(
            apiKey = BuildConfig.GEMINI_API_KEY,   // local.properties se!
            request = GeminiRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt))))
            )
        )
        // Jawab ke JSON mein se text nikalo (na mile to message)
        return response.candidates?.firstOrNull()
            ?.content?.parts?.firstOrNull()?.text
            ?: "AI se jawab nahi mila — dobara try karo."
    }
}
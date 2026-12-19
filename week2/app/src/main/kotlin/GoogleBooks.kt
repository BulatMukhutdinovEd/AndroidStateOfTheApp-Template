package com.stateoftheapp.shelf

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// The web service of Google Books: the address that each request starts with.
private const val BASE_URL = "https://www.googleapis.com/books/v1/"

// How Retrofit talks to Google Books: a function for each request.
interface GoogleBooksApi {

    // The books of a search: GET volumes?q=tolkien&maxResults=20
    // Home asks for the books of a subject the same way: q=subject:fantasy
    @GET("volumes")
    suspend fun volumes(
        @Query("q") query: String,
        @Query("maxResults") limit: Int,
    ): VolumesResponse

    // One book by its id: GET volumes/zyTCAlFPjgYC
    // {id} in the address is the place of the parameter with @Path("id").
    @GET("volumes/{id}")
    suspend fun volume(
        @Path("id") id: String,
    ): Volume
}

// The response of volumes, with only the keys we need. No books: the response has no key items.
@Serializable
data class VolumesResponse(
    val items: List<Volume> = emptyList(),
)

// One book of the response: its id, and an object with what we know of it.
@Serializable
data class Volume(
    val id: String,
    val volumeInfo: VolumeInfo,
)

@Serializable
data class VolumeInfo(
    // A few books of the response have no title.
    val title: String = "",
    val authors: List<String> = emptyList(),
    // "1937", "1937-09" or "1937-09-21"
    val publishedDate: String? = null,
    val imageLinks: ImageLinks? = null,
    // What the book is about. One book by its id has it as HTML: <p>, <i>, <b>.
    val description: String = "",
)

@Serializable
data class ImageLinks(
    val thumbnail: String? = null,
)

// The book of the app, made from the book of the response.
fun Volume.toBook(): Book {
    return Book(
        id = id,
        title = volumeInfo.title,
        author = volumeInfo.authors.firstOrNull() ?: "",
        year = volumeInfo.publishedDate?.take(4)?.toIntOrNull(),
        coverUrl = coverUrl(volumeInfo.imageLinks?.thumbnail),
        description = volumeInfo.description,
    )
}

// The address of a cover from its thumbnail; null: the book has no cover.
// The thumbnail is small, 128 px wide: fife=w600 asks for 600 px.
// https in place of http, and no folded page corner (edge=curl).
fun coverUrl(thumbnail: String?): String? {
    if (thumbnail == null) {
        return null
    }
    val address = thumbnail
        .replace("http://", "https://")
        .replace("&edge=curl", "")
    return "$address&fife=w600"
}

// One Retrofit for the whole app: it is costly to make.
object GoogleBooks {

    // The JSON has many more keys than our classes: skip the others.
    private val json = Json { ignoreUnknownKeys = true }

    // Each request in Logcat, with the key hidden: a key never goes to a log.
    private val logger = HttpLoggingInterceptor()
        .setLevel(HttpLoggingInterceptor.Level.BASIC)
        .apply { redactQueryParams("key") }

    private val client = OkHttpClient.Builder()
        .addInterceptor(apiKey)
        .addInterceptor(logger)
        .addInterceptor(testServerError)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val api: GoogleBooksApi by lazy {
        retrofit.create(GoogleBooksApi::class.java)
    }
}

// Google Books needs a key in each request: your key, from local.properties.
private val apiKey = Interceptor { chain ->
    val request = chain.request()
    val url = request.url.newBuilder()
        .addQueryParameter("key", BuildConfig.BOOKS_API_KEY)
        .build()
    chain.proceed(request.newBuilder().url(url).build())
}

// For the lecture: the search "error" gets the response 503 (the server is busy) from here,
// not from Google Books, so that we can see what a server error does.
private val testServerError = Interceptor { chain ->
    val request = chain.request()
    if (request.url.queryParameter("q") == "error") {
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(503)
            .message("Service Unavailable")
            .body("".toResponseBody(null))
            .build()
    } else {
        chain.proceed(request)
    }
}

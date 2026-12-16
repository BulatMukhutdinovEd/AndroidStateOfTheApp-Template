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
import retrofit2.http.Query

// The web service of Google Books: the address that each request starts with.
private const val BASE_URL = "https://www.googleapis.com/books/v1/"

// How Retrofit talks to Google Books: a function for each request.
interface GoogleBooksApi {

    // TODO(step 5): Add the function volumes for the endpoint volumes: the books of a search.
    //  It gets the text of the search for the key q and the number of books for the key maxResults.
    //  It gives a VolumesResponse.
    //  Hint: @GET("…") goes on a suspend fun, and @Query("…") on each of its parameters.
    //  The request: GET https://www.googleapis.com/books/v1/volumes?q=tolkien&maxResults=20
    //  The response, in short: { "totalItems": 579, "items": [ { "id": "CixXEAAAQBAJ", … }, … ] }
    //  Done when: the project builds.
}

// The response of volumes, with only the keys we need. No books: the response has no key items.
@Serializable
data class VolumesResponse(
    val items: List<Volume> = emptyList(),
)

// TODO(step 5): Read the object volumeInfo of each book: add the key volumeInfo to Volume.
//  Add the class VolumeInfo for it, with the keys title, authors, publishedDate and imageLinks,
//  and the class ImageLinks for imageLinks, with its key thumbnail.
//  Then write the function Volume.toBook(), which makes a Book of the app.
//  Hint: authors is a list of names. Any key of volumeInfo can be missing, even title:
//  give each a default value.
//  publishedDate is a text like "2012-11-08": take(4).toIntOrNull() gives its year.
//  coverUrl(…) below makes the address of the cover from the thumbnail.
//  A book of the response, in short:
//  {
//    "id": "CixXEAAAQBAJ",
//    "volumeInfo": {
//      "title": "The Hobbit",
//      "authors": ["J.R.R. Tolkien"],
//      "publishedDate": "2012-11-08",
//      "imageLinks": { "thumbnail": "http://books.google.com/books/content?id=CixXEAAAQBAJ&…" },
//      …
//    }
//  }
//  Done when: the project builds.

// One book of the response.
@Serializable
data class Volume(
    val id: String,
)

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

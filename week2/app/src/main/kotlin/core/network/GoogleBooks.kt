package com.stateoftheapp.shelf.core.network

import com.stateoftheapp.shelf.BuildConfig
import com.stateoftheapp.shelf.book.data.GoogleBooksApi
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

// The web service of Google Books: the address that each request starts with.
private const val BASE_URL = "https://www.googleapis.com/books/v1/"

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

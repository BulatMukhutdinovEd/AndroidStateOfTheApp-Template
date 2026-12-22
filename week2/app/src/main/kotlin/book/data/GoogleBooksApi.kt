package com.stateoftheapp.shelf.book.data

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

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
